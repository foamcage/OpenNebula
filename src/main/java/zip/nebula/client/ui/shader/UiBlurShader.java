package zip.nebula.client.ui.shader;

import androidx.compose.ui.geometry.Rect;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer;
import zip.nebula.client.ui.render.gpu.GpuTextureResource;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;
import zip.nebula.client.ui.render.world.OffscreenComposeSink;

public final class UiBlurShader {
    private static final int MAX_DOWNSAMPLE_FACTOR = 16;
    private static final float MAX_DOWNSAMPLE_SIGMA = 8.0F;
    private static final float MIN_BLUR_SIGMA = 0.05F;
    private static final float SIGMA_KERNEL_MULTIPLIER = 3.0F;
    private static final int MAX_KERNEL_RADIUS = 24;

    public static final UiBlurShader INSTANCE = new UiBlurShader();
    public static final Lazy<RenderPipeline> lazyValue = LazyKt.lazy(UiBlurShader::resolveUiBlur);

    private UiBlurShader() {
    }

    private int resolveBorderPadding(float maxRadius, boolean decalEdge) {
        return decalEdge ? (int) ((float) Math.ceil((double) (SIGMA_KERNEL_MULTIPLIER * maxRadius))) : 0;
    }

    public Pair<Integer, Integer> resolvePairForCount(int width, int height, float radius, boolean decalEdge) {
        int downsample = this.resolveCountForRatio(radius);
        int borderPad = this.resolveBorderPadding(radius, decalEdge);
        int outWidth = Math.max(1, (int) ((float) Math.ceil((double) (((float) width + 2.0F * (float) borderPad) / (float) downsample))));
        int outHeight = Math.max(1, (int) ((float) Math.ceil((double) (((float) height + 2.0F * (float) borderPad) / (float) downsample))));
        return TuplesKt.to(outWidth, outHeight);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static DataHolder computeDataHolder(
        UiBlurShader shader,
        GpuTextureResource sourceTexture,
        int sourceWidth,
        int sourceHeight,
        float radiusX,
        float radiusY,
        boolean decalEdge,
        int[] dirtyRect,
        GpuTextureResource targetTexture,
        boolean mirrorEdge,
        Function1 bufferConsumer,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 64) != 0) {
            dirtyRect = null;
        }
        if ((defaultMask & 128) != 0) {
            targetTexture = null;
        }
        if ((defaultMask & 256) != 0) {
            mirrorEdge = false;
        }
        if ((defaultMask & 512) != 0) {
            bufferConsumer = buffer -> {
                ComposeGpuResources.INSTANCE.registerOffscreenBuffer((ComposeOffscreenBuffer) buffer);
                return Unit.INSTANCE;
            };
        }
        return shader.resolveDataHolderForContext(
            sourceTexture,
            sourceWidth,
            sourceHeight,
            radiusX,
            radiusY,
            decalEdge,
            dirtyRect,
            targetTexture,
            mirrorEdge,
            bufferConsumer
        );
    }

    public static RenderPipeline resolveUiBlur() {
        return ComposeUiPipelines.INSTANCE.getRenderPipeline("ui_blur", "compose/ui_blur", ComposeGraphics.blendModeSrc());
    }

    public int resolveCountForRatio(float radius) {
        int factor = 1;
        while (factor < MAX_DOWNSAMPLE_FACTOR && radius / (float) factor > MAX_DOWNSAMPLE_SIGMA) {
            factor *= 2;
        }
        return factor;
    }

    private static float resolveEdgeModeCode(boolean decalEdge, boolean mirrorEdge) {
        if (decalEdge) {
            return 1.0F;
        }
        if (mirrorEdge) {
            return 2.0F;
        }
        return 0.0F;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public DataHolder resolveDataHolderForContext(
        GpuTextureResource sourceTexture,
        int sourceWidth,
        int sourceHeight,
        float radiusX,
        float radiusY,
        boolean decalEdge,
        int[] dirtyRect,
        GpuTextureResource finalTargetOverride,
        boolean mirrorEdge,
        Function1 bufferConsumer
    ) {
        float maxRadius = Math.max(radiusX, radiusY);
        int downsample = this.resolveCountForRatio(maxRadius);
        int borderPad = this.resolveBorderPadding(maxRadius, decalEdge);
        Pair<Integer, Integer> targetDims = this.resolvePairForCount(sourceWidth, sourceHeight, maxRadius, decalEdge);
        int scaledWidth = targetDims.component1();
        int scaledHeight = targetDims.component2();

        List<RatioHolder> passes = buildBlurPassSpecs(radiusX, radiusY, downsample);
        int[][] passBounds = computePassBounds(passes, dirtyRect, borderPad, downsample, scaledWidth, scaledHeight);
        float edgeModeCode = resolveEdgeModeCode(decalEdge, mirrorEdge);

        GpuTextureResource currentInput = this.executeBlurPasses(
            passes,
            passBounds,
            sourceTexture,
            sourceWidth,
            sourceHeight,
            scaledWidth,
            scaledHeight,
            downsample,
            borderPad,
            edgeModeCode,
            finalTargetOverride,
            bufferConsumer
        );
        return new DataHolder(currentInput, scaledWidth, scaledHeight, downsample, borderPad);
    }

    private static List<RatioHolder> buildBlurPassSpecs(float radiusX, float radiusY, int downsample) {
        List<RatioHolder> passes = new ArrayList<>();
        if (downsample > 1) {
            passes.add(new RatioHolder(1.0F, 0.0F, 0.0F, (float) downsample, 0));
        }

        appendAxisBlurPass(passes, radiusX, downsample, true);
        appendAxisBlurPass(passes, radiusY, downsample, false);

        if (passes.isEmpty()) {
            passes.add(new RatioHolder(0.0F, 1.0F, 0.0F, 1.0F, 0));
        }
        return passes;
    }

    private static void appendAxisBlurPass(List<RatioHolder> passes, float radius, int downsample, boolean horizontal) {
        float scaledSigma = radius / (float) downsample;
        if (scaledSigma <= MIN_BLUR_SIGMA) {
            return;
        }
        float dirX = horizontal ? 1.0F : 0.0F;
        float dirY = horizontal ? 0.0F : 1.0F;
        int kernelRadius = Math.min((int) ((float) Math.ceil((double) (SIGMA_KERNEL_MULTIPLIER * scaledSigma))), MAX_KERNEL_RADIUS);
        passes.add(new RatioHolder(0.0F, dirX, dirY, scaledSigma, kernelRadius));
    }

    private static int[][] computePassBounds(
        List<RatioHolder> passes,
        int[] dirtyRect,
        int borderPad,
        int downsample,
        int scaledWidth,
        int scaledHeight
    ) {
        int[] currentBounds;
        if (dirtyRect != null) {
            currentBounds = new int[] {
                Math.max(0, (int) ((float) Math.floor((double) ((float) (dirtyRect[0] + borderPad) / (float) downsample))) - 1),
                Math.max(0, (int) ((float) Math.floor((double) ((float) (dirtyRect[1] + borderPad) / (float) downsample))) - 1),
                Math.min(scaledWidth, (int) ((float) Math.ceil((double) ((float) (dirtyRect[2] + borderPad) / (float) downsample))) + 1),
                Math.min(scaledHeight, (int) ((float) Math.ceil((double) ((float) (dirtyRect[3] + borderPad) / (float) downsample))) + 1)
            };
        } else {
            currentBounds = new int[] {0, 0, scaledWidth, scaledHeight};
        }

        int[][] passBounds = new int[passes.size()][];
        for (int i = passes.size() - 1; i >= 0; i--) {
            RatioHolder pass = passes.get(i);
            passBounds[i] = currentBounds;
            int padX = pass.getRatioPrimary() > 0.0F ? pass.getCount() : 0;
            int padY = pass.getRatioSecondary() > 0.0F ? pass.getCount() : 0;
            currentBounds = new int[] {
                Math.max(0, currentBounds[0] - padX),
                Math.max(0, currentBounds[1] - padY),
                Math.min(scaledWidth, currentBounds[2] + padX),
                Math.min(scaledHeight, currentBounds[3] + padY)
            };
        }
        return passBounds;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private GpuTextureResource executeBlurPasses(
        List<RatioHolder> passes,
        int[][] passBounds,
        GpuTextureResource sourceTexture,
        int sourceWidth,
        int sourceHeight,
        int scaledWidth,
        int scaledHeight,
        int downsample,
        int borderPad,
        float edgeModeCode,
        GpuTextureResource finalTargetOverride,
        Function1 bufferConsumer
    ) {
        GpuTextureResource currentInput = sourceTexture;
        int currentInputWidth = sourceWidth;
        int currentInputHeight = sourceHeight;
        int lastIndex = CollectionsKt.getLastIndex(passes);

        for (int passIndex = 0; passIndex < passes.size(); passIndex++) {
            RatioHolder pass = passes.get(passIndex);
            int[] bounds = passBounds[passIndex];
            boolean firstPass = passIndex == 0;
            GpuTextureResource passOutput = passIndex == lastIndex && finalTargetOverride != null
                ? finalTargetOverride
                : ComposeGpuResources.INSTANCE.getDynamicTransforms().resolveNebulaComposeLayer(scaledWidth, scaledHeight);

            ComposeOffscreenBuffer offscreenBuffer = new ComposeOffscreenBuffer(
                passOutput,
                scaledWidth,
                scaledHeight,
                ComposeGpuResources.INSTANCE.getVertexBatch()
            );
            offscreenBuffer.setEnabled(false);

            NebulaComposeCanvas canvas = new NebulaComposeCanvas(new OffscreenComposeSink(offscreenBuffer), scaledWidth, scaledHeight);
            float coordScale = firstPass ? (float) downsample : 1.0F;
            float coordOffset = firstPass ? -((float) borderPad) : 0.0F;
            TextureBindingContent binding = new TextureBindingContent(
                currentInput.getTextureView(),
                ComposeGpuResources.INSTANCE.getGpuSamplerPrimary()
            );
            Rect quadRect = new Rect((float) bounds[0], (float) bounds[1], (float) bounds[2], (float) bounds[3]);
            float[] uniformA = new float[] {pass.getRatio(), edgeModeCode, (float) currentInputWidth, (float) currentInputHeight};
            float[] uniformB = new float[] {coordScale, coordScale, coordOffset, coordOffset};
            float[] uniformC = new float[] {
                pass.getRatioPrimary(),
                pass.getRatioSecondary(),
                pass.getRatioFallback(),
                (float) pass.getCount()
            };

            canvas.drawCustomPipelineQuad(this.getRenderPipeline(), binding, quadRect, uniformA, uniformB, uniformC);
            canvas.flushAndRestoreAll();
            bufferConsumer.invoke(offscreenBuffer);

            currentInput = passOutput;
            currentInputWidth = scaledWidth;
            currentInputHeight = scaledHeight;
        }
        return currentInput;
    }

    private RenderPipeline getRenderPipeline() {
        return lazyValue.getValue();
    }

    public static final class RatioHolder {
        public final float ratio;
        public final float ratioPrimary;
        public final float ratioSecondary;
        public final float ratioFallback;
        public final int count;

        public RatioHolder(float ratio, float ratioPrimary, float ratioSecondary, float ratioFallback, int count) {
            this.ratio = ratio;
            this.ratioPrimary = ratioPrimary;
            this.ratioSecondary = ratioSecondary;
            this.ratioFallback = ratioFallback;
            this.count = count;
        }

        public float getRatio() {
            return this.ratio;
        }

        public float getRatioPrimary() {
            return this.ratioPrimary;
        }

        public float getRatioSecondary() {
            return this.ratioSecondary;
        }

        public float getRatioFallback() {
            return this.ratioFallback;
        }

        public int getCount() {
            return this.count;
        }
    }

    public static final class DataHolder {
        public static final int COUNT = 8;

        public final GpuTextureResource context;
        public final int count;
        public final int countPrimary;
        public final int countSecondary;
        public final int countFallback;

        public DataHolder(
            GpuTextureResource context,
            int count,
            int countPrimary,
            int countSecondary,
            int countFallback
        ) {
            this.context = context;
            this.count = count;
            this.countPrimary = countPrimary;
            this.countSecondary = countSecondary;
            this.countFallback = countFallback;
        }

        public GpuTextureResource getContext() {
            return this.context;
        }

        public int getCount() {
            return this.count;
        }

        public int getCountPrimary() {
            return this.countPrimary;
        }

        public int getCountSecondary() {
            return this.countSecondary;
        }

        public int getCountFallback() {
            return this.countFallback;
        }
    }
}
