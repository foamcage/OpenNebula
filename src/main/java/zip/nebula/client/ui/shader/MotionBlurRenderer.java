package zip.nebula.client.ui.shader;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.JvmStatic;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.lwjgl.system.MemoryStack;
import zip.nebula.client.feature.visuals.camera.MotionBlurFeature;
import zip.nebula.client.feature.visuals.camera.MotionBlurStyle;
import zip.nebula.client.util.render.WorldRender3D;

public final class MotionBlurRenderer {

    public static final MotionBlurRenderer INSTANCE = new MotionBlurRenderer();

    public static final ColorTargetState COLOR_TARGET_STATE = new ColorTargetState(Optional.empty(), GpuFormat.RGBA16_FLOAT, 15);

    public static final ColorTargetState PRIMARY_COLOR_TARGET_STATE = new ColorTargetState(Optional.empty(), GpuFormat.RG16_FLOAT, 3);

    public static final RenderPipeline RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults("motion_blur_velocity", "motion_blur/velocity", null, ((kotlin.jvm.functions.Function1) builder -> MotionBlurRenderer.resolveDepthSampler((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null);

    public static final List items;

    public static final RenderPipeline PRIMARY_RENDER_PIPELINE;

    public static final RenderPipeline SECONDARY_RENDER_PIPELINE;

    public static final MotionBlurRenderer.StateData[] nestedStateArray;

    public static int count;

    public static int primaryCount;

    public static final Matrix4f matrixF;

    public static final Quaternionf quaternionf;

    public static double distance;

    public static double primaryDistance;

    public static double secondaryDistance;

    public static final Matrix4f primaryMatrixF;

    public static final Matrix4f secondaryMatrixF;

    public static final Matrix4f alternateMatrixF;

    public static final Matrix4f fallbackMatrixF;

    public static TextureTarget renderTarget;

    public static TextureTarget primaryRenderTarget;

    public static TextureTarget secondaryRenderTarget;

    public static TextureTarget alternateRenderTarget;

    public static TextureTarget fallbackRenderTarget;

    public static GpuBuffer gpuBuffer;

    public static final Unit resolveAXIS(int idx, Builder builder) {
        builder.withShaderDefine("AXIS", idx);
        builder.withColorTargetState(PRIMARY_COLOR_TARGET_STATE);
        String[] strs = new String[] { "VelocitySampler" };
        builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("MotionBlur")));
        return Unit.INSTANCE;
    }

    private void processCount(int idx, int offset, int step) {
        int index = (idx + step - 1) / step;
        int index2 = (offset + step - 1) / step;
        renderTarget = ScreenQuadPipelineFactory.valueWithDefaults(renderTarget, "Nebula Motion Blur Scene", idx, offset, GpuFormat.RGBA8_UNORM, false, 16, null);
        primaryRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(primaryRenderTarget, "Nebula Motion Blur Velocity", idx, offset, GpuFormat.RGBA16_FLOAT, false, 16, null);
        secondaryRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(secondaryRenderTarget, "Nebula Motion Blur Tile Rows", index, offset, GpuFormat.RG16_FLOAT, false, 16, null);
        alternateRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(alternateRenderTarget, "Nebula Motion Blur Tiles", index, index2, GpuFormat.RG16_FLOAT, false, 16, null);
        fallbackRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(fallbackRenderTarget, "Nebula Motion Blur Neighbors", index, index2, GpuFormat.RG16_FLOAT, false, 16, null);
        if (gpuBuffer == null) {
            gpuBuffer = ScreenQuadPipelineFactory.resolveGpuBuffer("Nebula motion blur parameters", 240);
        }
    }

    public static final Unit resolveBuilder(Builder builder) {
        builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, 7));
        String[] strs = new String[] { "SceneSampler", "VelocitySampler", "NeighborSampler" };
        builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("MotionBlur")));
        return Unit.INSTANCE;
    }

    public static final Unit resolveMotionBlur(GpuBuffer gpuBuffer2, TextureTarget textureTarget, GpuSampler gpuSampler, RenderPass renderPass) {
        renderPass.setUniform("MotionBlur", gpuBuffer2.slice());
        renderPass.bindTexture("VelocitySampler", textureTarget.getColorTextureView(), gpuSampler);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTileSampler(Builder builder) {
        builder.withColorTargetState(PRIMARY_COLOR_TARGET_STATE);
        String[] strs = new String[] { "TileSampler" };
        builder.withBindGroupLayout(ScreenQuadPipelineFactory.valueWithDefaults(strs, null, 2, null));
        return Unit.INSTANCE;
    }

    @JvmStatic
    public static final void processTarget() {
        primaryCount = 0;
        TextureTarget[] textureTargets = new TextureTarget[] { renderTarget, primaryRenderTarget, secondaryRenderTarget, null, null };
        textureTargets[3] = alternateRenderTarget;
        textureTargets[4] = fallbackRenderTarget;
        for (TextureTarget textureTarget : CollectionsKt.listOf(textureTargets)) {
            if (textureTarget != null) {
                textureTarget.destroyBuffers();
            }
        }
        if (gpuBuffer != null) {
            gpuBuffer.close();
        }
        renderTarget = null;
        primaryRenderTarget = null;
        secondaryRenderTarget = null;
        alternateRenderTarget = null;
        fallbackRenderTarget = null;
        gpuBuffer = null;
    }

    @JvmStatic
    public static final void processRenderTarget(RenderTarget renderTarget2, CameraRenderState cameraRenderState, Matrix4fc matrix4fc, Matrix4fc matrix4fc2) {
        MotionBlurStyle motionBlurStyle = MotionBlurFeature.INSTANCE.getMotionBlurStyle();
        if (motionBlurStyle == null) {
            primaryCount = 0;
        } else {
            long nowNanos = System.nanoTime();
            INSTANCE.processTimestamp(nowNanos, cameraRenderState, matrix4fc2);
            if (INSTANCE.isTimestamp(nowNanos - motionBlurStyle.getExposureNanos())) {
                MotionBlurRenderer.StateData stateData = nestedStateArray[count];
                if (!INSTANCE.isState(stateData)) {
                    int width = renderTarget2.width;
                    int height = renderTarget2.height;
                    int idx = Math.max(1, (int) ((float) Math.ceil((double) ((float) height * 0.08F))));
                    INSTANCE.processCount(width, height, idx);
                    TextureTarget textureTarget = renderTarget;
                    TextureTarget textureTarget2 = primaryRenderTarget;
                    TextureTarget textureTarget3 = secondaryRenderTarget;
                    TextureTarget textureTarget4 = alternateRenderTarget;
                    TextureTarget textureTarget5 = fallbackRenderTarget;
                    GpuBuffer gpuBuffer2 = gpuBuffer;
                    primaryMatrixF.set(stateData.getMatrixF()).mul(matrix4fc2);
                    secondaryMatrixF.set(matrixF).mul(fallbackMatrixF.rotation(quaternionf));
                    alternateMatrixF.set(matrix4fc).mul(matrix4fc2).invert();
                    INSTANCE.renderGpuBuffer(gpuBuffer2, motionBlurStyle, stateData, width, height, idx);
                    ScreenQuadPipelineFactory.renderRenderTarget(renderTarget2, textureTarget);
                    GpuSampler gpuSampler = ScreenQuadPipelineFactory.resolveGpuSamplerPrimary();
                    ScreenQuadPipelineFactory.valueWithDefaults("Nebula motion blur velocity", textureTarget2.getColorTextureView(), RENDER_PIPELINE, null, ((kotlin.jvm.functions.Function1) renderPass -> MotionBlurRenderer.resolveMotionBlurAlt(gpuBuffer2, renderTarget2, gpuSampler, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null);
                    ScreenQuadPipelineFactory.valueWithDefaults("Nebula motion blur tile rows", textureTarget3.getColorTextureView(), (RenderPipeline) items.get(0), null, ((kotlin.jvm.functions.Function1) renderPass -> MotionBlurRenderer.resolveMotionBlur(gpuBuffer2, textureTarget2, gpuSampler, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null);
                    ScreenQuadPipelineFactory.valueWithDefaults("Nebula motion blur tiles", textureTarget4.getColorTextureView(), (RenderPipeline) items.get(1), null, ((kotlin.jvm.functions.Function1) renderPass -> MotionBlurRenderer.resolveMotionBlurPrimary(gpuBuffer2, textureTarget3, gpuSampler, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null);
                    ScreenQuadPipelineFactory.valueWithDefaults("Nebula motion blur neighbors", textureTarget5.getColorTextureView(), PRIMARY_RENDER_PIPELINE, null, ((kotlin.jvm.functions.Function1) renderPass -> MotionBlurRenderer.resolveTileSampler(textureTarget4, gpuSampler, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null);
                    ScreenQuadPipelineFactory.valueWithDefaults("Nebula motion blur gather", renderTarget2.getColorTextureView(), SECONDARY_RENDER_PIPELINE, null, ((kotlin.jvm.functions.Function1) renderPass -> MotionBlurRenderer.resolveMotionBlur(gpuBuffer2, textureTarget, textureTarget2, gpuSampler, textureTarget5, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null);
                }
            }
        }
    }

    private boolean isState(MotionBlurRenderer.StateData stateData) {
        return 1.0F - Math.abs(stateData.getQuaternionf().dot(quaternionf)) < 1.0E-7F && stateData.getMatrixF().equals(matrixF, 1.0E-6F) && Math.abs(stateData.getDistance() - distance) < 1.0E-5 && Math.abs(stateData.getPrimaryDistance() - primaryDistance) < 1.0E-5 && Math.abs(stateData.getSecondaryDistance() - secondaryDistance) < 1.0E-5;
    }

    public static final Unit resolveMotionBlur(GpuBuffer gpuBuffer2, TextureTarget textureTarget, TextureTarget textureTarget2, GpuSampler gpuSampler, TextureTarget textureTarget3, RenderPass renderPass) {
        renderPass.setUniform("MotionBlur", gpuBuffer2.slice());
        renderPass.bindTexture("SceneSampler", textureTarget.getColorTextureView(), ScreenQuadPipelineFactory.resolveGpuSampler());
        renderPass.bindTexture("VelocitySampler", textureTarget2.getColorTextureView(), gpuSampler);
        renderPass.bindTexture("NeighborSampler", textureTarget3.getColorTextureView(), gpuSampler);
        return Unit.INSTANCE;
    }

    private void processTimestamp(long longVal, CameraRenderState cameraRenderState, Matrix4fc matrix4fc) {
        if (primaryCount > 0 && longVal - nestedStateArray[count].getTimestamp() > 250000000L) {
            primaryCount = 0;
        }
        count = (count + 1) % 256;
        MotionBlurRenderer.StateData stateData = nestedStateArray[count];
        stateData.setTimestamp(longVal);
        stateData.getMatrixF().set(cameraRenderState.projectionMatrix);
        matrix4fc.getNormalizedRotation(stateData.getQuaternionf());
        stateData.setDistance(cameraRenderState.pos.x);
        stateData.setPrimaryDistance(cameraRenderState.pos.y);
        stateData.setSecondaryDistance(cameraRenderState.pos.z);
        if (primaryCount < 256) {
            int idx = primaryCount++;
        }
    }

    private void renderGpuBuffer(GpuBuffer gpuBuffer2, MotionBlurStyle motionBlurStyle, MotionBlurRenderer.StateData stateData, int idx, int index, int offset) {
        boolean isZZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
        GpuBuffer gpuBuffer3 = gpuBuffer2;
        short mask = 240;
        AutoCloseable autoCloseable = MemoryStack.stackPush();
        Throwable ex = null;
        try {
            MemoryStack memoryStack = (MemoryStack) autoCloseable;
            Std140Builder std140Builder = Std140Builder.onStack(memoryStack, mask);
            std140Builder.putVec4((float) idx, (float) index, isZZeroToOne ? 1.0F : 0.0F, (float) offset);
            std140Builder.putMat4f(alternateMatrixF);
            std140Builder.putMat4f(primaryMatrixF);
            std140Builder.putMat4f(secondaryMatrixF);
            std140Builder.putVec4((float) (stateData.getDistance() - distance), (float) (stateData.getPrimaryDistance() - primaryDistance), (float) (stateData.getSecondaryDistance() - secondaryDistance), (float) offset);
            std140Builder.putVec4((float) motionBlurStyle.getSamples(), 1.0F, 0.0F, 0.0F);
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer3.slice(), std140Builder.get());
        } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
        } finally {
            AutoCloseableKt.closeFinally(autoCloseable, ex);
        }
    }

    static {
        MotionBlurRenderer.StateData[] stateDatas = null;
        int idx = 2;
        ArrayList list = new ArrayList(idx);
        for (int i = 0; i < idx; i++) {
            final int captured1 = i;
            list.add(ScreenQuadPipelineFactory.valueWithDefaults("motion_blur_tile_max_" + i, "motion_blur/tile_max", null, ((kotlin.jvm.functions.Function1) builder -> MotionBlurRenderer.resolveAXIS(captured1, (com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null));
        }
        items = list;
        PRIMARY_RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults("motion_blur_neighbor_max", "motion_blur/neighbor_max", null, ((kotlin.jvm.functions.Function1) builder -> MotionBlurRenderer.resolveTileSampler((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null);
        SECONDARY_RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults("motion_blur_gather", "motion_blur/gather", null, ((kotlin.jvm.functions.Function1) builder -> MotionBlurRenderer.resolveBuilder((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null);
        idx = 0;
        for (stateDatas = new MotionBlurRenderer.StateData[256]; idx < 256; idx++) {
            stateDatas[idx] = new MotionBlurRenderer.StateData();
        }
        nestedStateArray = stateDatas;
        matrixF = new Matrix4f();
        quaternionf = new Quaternionf();
        primaryMatrixF = new Matrix4f();
        secondaryMatrixF = new Matrix4f();
        alternateMatrixF = new Matrix4f();
        fallbackMatrixF = new Matrix4f();
    }

    private boolean isTimestamp(long longVal) {
        if (primaryCount < 2) {
            return false;
        } else {
            MotionBlurRenderer.StateData stateData = nestedStateArray[count];
            int idx = 1;
            for (int i = primaryCount; idx < i; idx++) {
                MotionBlurRenderer.StateData stateData2 = nestedStateArray[(count - idx + 256) % 256];
                if (stateData2.getTimestamp() <= longVal) {
                    float amount = (float) ((double) (longVal - stateData2.getTimestamp()) / (double) Math.max(1L, stateData.getTimestamp() - stateData2.getTimestamp()));
                    stateData2.getMatrixF().lerp(stateData.getMatrixF(), amount, matrixF);
                    stateData2.getQuaternionf().slerp(stateData.getQuaternionf(), amount, quaternionf);
                    distance = stateData2.getDistance() + (stateData.getDistance() - stateData2.getDistance()) * (double) amount;
                    primaryDistance = stateData2.getPrimaryDistance() + (stateData.getPrimaryDistance() - stateData2.getPrimaryDistance()) * (double) amount;
                    secondaryDistance = stateData2.getSecondaryDistance() + (stateData.getSecondaryDistance() - stateData2.getSecondaryDistance()) * (double) amount;
                    return true;
                }
                stateData = stateData2;
            }
            matrixF.set(stateData.getMatrixF());
            quaternionf.set(stateData.getQuaternionf());
            distance = stateData.getDistance();
            primaryDistance = stateData.getPrimaryDistance();
            secondaryDistance = stateData.getSecondaryDistance();
            return true;
        }
    }

    public static final Unit resolveTileSampler(TextureTarget textureTarget, GpuSampler gpuSampler, RenderPass renderPass) {
        renderPass.bindTexture("TileSampler", textureTarget.getColorTextureView(), gpuSampler);
        return Unit.INSTANCE;
    }

    public static final Unit resolveMotionBlurAlt(GpuBuffer gpuBuffer2, RenderTarget renderTarget2, GpuSampler gpuSampler, RenderPass renderPass) {
        renderPass.setUniform("MotionBlur", gpuBuffer2.slice());
        renderPass.bindTexture("DepthSampler", renderTarget2.getDepthTextureView(), gpuSampler);
        return Unit.INSTANCE;
    }

    public static final Unit resolveMotionBlurPrimary(GpuBuffer gpuBuffer2, TextureTarget textureTarget, GpuSampler gpuSampler, RenderPass renderPass) {
        renderPass.setUniform("MotionBlur", gpuBuffer2.slice());
        renderPass.bindTexture("VelocitySampler", textureTarget.getColorTextureView(), gpuSampler);
        return Unit.INSTANCE;
    }

    public static final Unit resolveDepthSampler(Builder builder) {
        builder.withColorTargetState(COLOR_TARGET_STATE);
        String[] strs = new String[] { "DepthSampler" };
        builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("MotionBlur")));
        return Unit.INSTANCE;
    }

    public static final class StateData {

        public long timestamp;

        public final Matrix4f matrixF = new Matrix4f();

        public final Quaternionf quaternionf = new Quaternionf();

        public double distance;

        public double primaryDistance;

        public double secondaryDistance;

        public final double getPrimaryDistance() {
            return this.primaryDistance;
        }

        public final void setTimestamp(long timestamp2) {
            this.timestamp = timestamp2;
        }

        public final Quaternionf getQuaternionf() {
            return this.quaternionf;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final double getSecondaryDistance() {
            return this.secondaryDistance;
        }

        public final Matrix4f getMatrixF() {
            return this.matrixF;
        }

        public final void setPrimaryDistance(double primaryDistance2) {
            this.primaryDistance = primaryDistance2;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final void setDistance(double distance2) {
            this.distance = distance2;
        }

        public final void setSecondaryDistance(double secondaryDistance2) {
            this.secondaryDistance = secondaryDistance2;
        }
    }
}
