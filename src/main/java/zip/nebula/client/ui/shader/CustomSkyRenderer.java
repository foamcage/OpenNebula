package zip.nebula.client.ui.shader;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import zip.nebula.client.feature.visuals.environment.CustomSkyFeature;
import zip.nebula.client.feature.visuals.environment.CustomSkyStyle;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class CustomSkyRenderer {
    private static final int UNIFORM_BUFFER_SIZE = 320;
    private static final int TILE_GRID_SIDE = 4;
    private static final int TILE_COUNT = TILE_GRID_SIDE * TILE_GRID_SIDE;
    private static final int SAMPLES_PER_TILE_AXIS = 5;
    private static final int SAMPLES_PER_TILE = SAMPLES_PER_TILE_AXIS * SAMPLES_PER_TILE_AXIS;
    private static final float VISIBLE_TILE_REFRESH_INTERVAL = 0.016666668F;
    private static final float CULLED_TILE_REFRESH_INTERVAL = 0.5F;
    private static final double TIME_WRAP_SECONDS = 3600.0;

    public static final CustomSkyRenderer INSTANCE = new CustomSkyRenderer();
    public static final int[] COUNT_ARRAY = new int[] {512, 1024, 1536};
    public static final int[] PRIMARY_COUNT_ARRAY = new int[] {4, 2, 2};
    public static final int[] SECONDARY_COUNT_ARRAY = new int[] {10, 16, 24};
    public static final HashMap<Integer, CustomSky> entryMap = new HashMap<>();
    public static final FrameDeltaClock clientClass = new FrameDeltaClock(0.0, 1, null);
    public static TextureTarget renderTarget;
    public static TextureTarget primaryRenderTarget;
    public static GpuBuffer gpuBuffer;
    public static CustomSkyStyle primaryClientClass;
    public static CustomSkyStyle secondaryClientClass;
    public static final float[] FACTOR_ARRAY = new float[TILE_COUNT];
    public static final float[] PRIMARY_FACTOR_ARRAY = new float[TILE_COUNT];
    public static final float[] SECONDARY_FACTOR_ARRAY = INSTANCE.buildTileSampleDirections();
    public static float factor = -1.0F;
    public static float primaryFactor = Float.NaN;
    public static float secondaryFactor = Float.NaN;
    public static final Matrix4f matrixF = new Matrix4f();
    public static final Vector3f vectorF = new Vector3f(0.0F, 0.0F, -1.0F);
    public static float alternateFactor = 0.002F;
    public static float fallbackFactor = 1.0F;
    public static double distance;
    public static double primaryDistance;
    public static double secondaryDistance;
    public static Skybox skybox;
    public static float extendedFactor = 1.0F;
    public static float internalFactor;
    public static float directFactor;
    public static float cachedFactor;

    private CustomSkyRenderer() {
    }

    public static Unit resolveCustomSky(GpuBuffer uniformBuffer, TextureTarget backgroundTarget, RenderPass renderPass) {
        renderPass.setUniform("CustomSky", uniformBuffer.slice());
        renderPass.bindTexture("BackgroundSampler", backgroundTarget.getColorTextureView(), ScreenQuadPipelineFactory.resolveGpuSampler());
        return Unit.INSTANCE;
    }

    public static Unit resolveCustomSkyPrimary(GpuBuffer uniformBuffer, TextureTarget cloudTarget, RenderPass renderPass) {
        renderPass.setUniform("CustomSky", uniformBuffer.slice());
        renderPass.bindTexture("CloudSampler", cloudTarget.getColorTextureView(), ScreenQuadPipelineFactory.resolveGpuSampler());
        return Unit.INSTANCE;
    }

    public static Unit resolveCustomSky(int scissorSize, int scissorX, int scissorY, GpuBuffer uniformBuffer, RenderPass renderPass) {
        if (scissorSize > 0) {
            renderPass.enableScissor(scissorX, scissorY, scissorSize, scissorSize);
        }
        renderPass.setUniform("CustomSky", uniformBuffer.slice());
        return Unit.INSTANCE;
    }

    private boolean isTileVisible(int tileIndex) {
        int baseOffset = tileIndex * SAMPLES_PER_TILE * 3;
        for (int i = 0; i < SAMPLES_PER_TILE; i++) {
            int idx = baseOffset + i * 3;
            float dot = SECONDARY_FACTOR_ARRAY[idx] * vectorF.x
                + SECONDARY_FACTOR_ARRAY[idx + 1] * vectorF.y
                + SECONDARY_FACTOR_ARRAY[idx + 2] * vectorF.z;
            if (dot >= factor) {
                return true;
            }
        }
        return false;
    }

    private Vector3f rgbToVector(int argb) {
        return new Vector3f(
            (float) ((argb >> 16) & 0xFF) / 255.0F,
            (float) ((argb >> 8) & 0xFF) / 255.0F,
            (float) (argb & 0xFF) / 255.0F
        );
    }

    private float[] buildTileSampleDirections() {
        float[] directions = new float[TILE_COUNT * SAMPLES_PER_TILE * 3];
        int cursor = 0;
        Vector3f sample = new Vector3f();

        for (int tile = 0; tile < TILE_COUNT; tile++) {
            for (int row = 0; row < SAMPLES_PER_TILE_AXIS; row++) {
                for (int col = 0; col < SAMPLES_PER_TILE_AXIS; col++) {
                    float u = ((float) (tile % TILE_GRID_SIDE) + (float) col / 4.0F) / 4.0F * 2.0F - 1.0F;
                    float v = ((float) (tile / TILE_GRID_SIDE) + (float) row / 4.0F) / 4.0F * 2.0F - 1.0F;
                    sample.set(u, 1.0F - Math.abs(u) - Math.abs(v), v);
                    if (sample.y < 0.0F) {
                        float signU = u >= 0.0F ? 1.0F : -1.0F;
                        float signV = v >= 0.0F ? 1.0F : -1.0F;
                        sample.x = (1.0F - Math.abs(v)) * signU;
                        sample.z = (1.0F - Math.abs(u)) * signV;
                    }
                    sample.normalize();
                    directions[cursor++] = sample.x;
                    directions[cursor++] = sample.y;
                    directions[cursor++] = sample.z;
                }
            }
        }
        return directions;
    }

    @JvmStatic
    public static void processMatrix4fc(Matrix4fc projectionMatrix, Matrix4fc viewMatrix) {
        new Matrix4f(projectionMatrix).mul(viewMatrix).invert(matrixF);
        new Matrix4f(viewMatrix).invert().transformDirection(vectorF.set(0.0F, 0.0F, -1.0F)).normalize();

        Vector4f col3 = matrixF.getColumn(3, new Vector4f());
        Vector4f col2 = matrixF.getColumn(2, new Vector4f());
        Vector3f forward = new Vector3f(
            col2.x * col3.w - col3.x * col2.w,
            col2.y * col3.w - col3.y * col2.w,
            col2.z * col3.w - col3.z * col2.w
        );
        fallbackFactor = forward.dot(vectorF) >= 0.0F ? 1.0F : -1.0F;

        int windowHeight = RangesKt.coerceAtLeast(Minecraft.getInstance().getWindow().getHeight(), 1);
        alternateFactor = 2.0F / (projectionMatrix.m11() * (float) windowHeight);
        float halfFovDiag = (float) Math.atan(
            (double) ((float) Math.sqrt(
                (double) (1.0F / (projectionMatrix.m00() * projectionMatrix.m00())
                    + 1.0F / (projectionMatrix.m11() * projectionMatrix.m11()))
            ))
        );
        factor = (float) Math.cos((double) (halfFovDiag + 0.25F));
    }

    private void ensureTargetsAllocated(int resolution, boolean hasClouds) {
        if (gpuBuffer == null) {
            gpuBuffer = ScreenQuadPipelineFactory.resolveGpuBuffer("Nebula custom sky parameters", UNIFORM_BUFFER_SIZE);
        }
        if (renderTarget == null || renderTarget.width != resolution) {
            secondaryClientClass = null;
        }
        renderTarget = ScreenQuadPipelineFactory.valueWithDefaults(
            renderTarget,
            "Nebula Custom Sky Background",
            resolution,
            resolution,
            GpuFormat.RGBA16_FLOAT,
            false,
            16,
            null
        );
        if (hasClouds) {
            if (primaryRenderTarget == null || primaryRenderTarget.width != resolution) {
                secondaryClientClass = null;
            }
            primaryRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(
                primaryRenderTarget,
                "Nebula Custom Sky Clouds",
                resolution,
                resolution,
                GpuFormat.RGBA16_FLOAT,
                false,
                16,
                null
            );
        }
    }

    @JvmStatic
    public static int resolveCount(int fallbackFogColor) {
        Skybox levelSkybox = getCurrentLevelSkybox();
        if (levelSkybox == null || skybox != levelSkybox) {
            return fallbackFogColor;
        }
        CustomSkyStyle style = CustomSkyFeature.INSTANCE.computeCustomSkyStyle(levelSkybox);
        if (style == null) {
            return fallbackFogColor;
        }

        List<?> colors = style.getColors();
        Vector3f fogRgb = computeBaseFogColor(levelSkybox, style, colors);
        fogRgb.mul(style.getBrightness());
        float luma = INSTANCE.computeLuminance(fogRgb);
        float saturation = style.getSaturation();
        fogRgb.set(
            luma + (fogRgb.x - luma) * saturation,
            luma + (fogRgb.y - luma) * saturation,
            luma + (fogRgb.z - luma) * saturation
        );

        int r = (int) (RangesKt.coerceIn(fogRgb.x, 0.0F, 1.0F) * 255.0F);
        int g = (int) (RangesKt.coerceIn(fogRgb.y, 0.0F, 1.0F) * 255.0F);
        int b = (int) (RangesKt.coerceIn(fogRgb.z, 0.0F, 1.0F) * 255.0F);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static Vector3f computeBaseFogColor(Skybox levelSkybox, CustomSkyStyle style, List<?> colors) {
        return switch (levelSkybox) {
            case OVERWORLD -> {
                Vector3f color = INSTANCE.rgbToVector(((Number) colors.get(3)).intValue())
                    .lerp(INSTANCE.rgbToVector(((Number) colors.get(1)).intValue()), extendedFactor);
                float horizLen = RangesKt.coerceAtLeast(new Vector3f(vectorF.x, 0.0F, vectorF.z).length(), 1.0E-5F);
                float sunSign = cachedFactor >= 0.0F ? 1.0F : -1.0F;
                float horizonFacing = 0.5F + 0.5F * (vectorF.x / horizLen) * sunSign;
                float twilightWeight = 0.3F + 0.7F * horizonFacing * horizonFacing;
                color.lerp(
                    INSTANCE.rgbToVector(((Number) colors.get(4)).intValue()),
                    RangesKt.coerceIn(internalFactor * twilightWeight * 0.85F, 0.0F, 1.0F)
                );
                float mutedLuma = INSTANCE.computeLuminance(color) * 0.85F;
                yield color.lerp(new Vector3f(mutedLuma), directFactor * 0.65F).mul(1.0F - directFactor * 0.35F);
            }
            case END -> INSTANCE.rgbToVector(KotlinReflectBridge.unboxInt(colors.get(1)));
            case NONE -> INSTANCE.rgbToVector(KotlinReflectBridge.unboxInt(colors.get(4)))
                .mul(0.3F)
                .add(INSTANCE.rgbToVector(((Number) colors.get(1)).intValue()))
                .lerp(INSTANCE.rgbToVector(((Number) colors.get(1)).intValue()), style.getHaze() * 0.7F);
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    private static Skybox getCurrentLevelSkybox() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        DimensionType dimensionType = level.dimensionType();
        return dimensionType != null ? dimensionType.skybox() : null;
    }

    @JvmStatic
    public static void resetState() {
        primaryClientClass = null;
        secondaryClientClass = null;
        if (renderTarget != null) {
            renderTarget.destroyBuffers();
        }
        if (primaryRenderTarget != null) {
            primaryRenderTarget.destroyBuffers();
        }
        if (gpuBuffer != null) {
            gpuBuffer.close();
        }
        renderTarget = null;
        primaryRenderTarget = null;
        gpuBuffer = null;
    }

    private float smoothStep(float edge0, float edge1, float value) {
        float t = RangesKt.coerceIn((value - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    @JvmStatic
    public static boolean hasState() {
        Skybox levelSkybox = getCurrentLevelSkybox();
        return levelSkybox != null && CustomSkyFeature.INSTANCE.computeCustomSkyStyle(levelSkybox) != null;
    }

    @JvmStatic
    public static boolean hasSkybox(Skybox targetSkybox) {
        primaryClientClass = CustomSkyFeature.INSTANCE.computeCustomSkyStyle(targetSkybox);
        return primaryClientClass != null;
    }

    private float computeLuminance(Vector3f rgb) {
        return rgb.x * 0.299F + rgb.y * 0.587F + rgb.z * 0.114F;
    }

    @JvmStatic
    public static void processRenderTarget(
        RenderTarget outputTarget,
        SkyRenderState skyRenderState,
        SkyRenderer vanillaSkyRenderer
    ) {
        CustomSkyStyle style = primaryClientClass;
        if (style == null) {
            return;
        }

        boolean overworld = style.getSkybox() == Skybox.OVERWORLD;
        INSTANCE.advanceSkyClock(style);

        float sunX = -((float) Math.sin((double) skyRenderState.sunAngle));
        float sunY = (float) Math.cos((double) skyRenderState.sunAngle);
        float dayFactor = overworld ? INSTANCE.smoothStep(-0.22F, 0.12F, sunY) : 1.0F;
        float twilightFactor = overworld ? (float) Math.exp((double) (-(sunY / 0.22F) * (sunY / 0.22F))) : 0.0F;
        float rainFactor = overworld ? 1.0F - skyRenderState.rainBrightness : 0.0F;
        float starRotation = skyRenderState.starAngle + (float) (Math.PI / 2.0);

        skybox = style.getSkybox();
        extendedFactor = dayFactor;
        internalFactor = twilightFactor;
        directFactor = rainFactor;
        cachedFactor = sunX;

        int qualityIdx = RangesKt.coerceIn(style.getQuality(), ArraysKt.getIndices(COUNT_ARRAY));
        int cacheResolution = COUNT_ARRAY[qualityIdx];
        INSTANCE.ensureTargetsAllocated(cacheResolution, style.hasCloudLayer());

        TextureTarget backgroundTarget = renderTarget;
        GpuBuffer uniformBuffer = gpuBuffer;
        if (backgroundTarget == null || uniformBuffer == null) {
            return;
        }

        INSTANCE.writeSkyUniformBuffer(
            uniformBuffer,
            outputTarget,
            skyRenderState,
            style,
            sunX,
            sunY,
            dayFactor,
            twilightFactor,
            rainFactor,
            starRotation,
            cacheResolution,
            qualityIdx
        );

        CustomSky pipelines = entryMap.computeIfAbsent(style.getPreset(), CustomSky::new);
        boolean fullCacheInvalidated = !Objects.equals(style, secondaryClientClass)
            || Float.isNaN(primaryFactor)
            || Math.abs(starRotation - primaryFactor) > 0.02F
            || Math.abs(dayFactor - secondaryFactor) > 0.05F;
        secondaryClientClass = style;
        primaryFactor = starRotation;
        secondaryFactor = dayFactor;

        TextureTarget cloudTarget = style.hasCloudLayer() ? primaryRenderTarget : null;
        INSTANCE.updateSkyCacheTiles(
            backgroundTarget,
            cloudTarget,
            pipelines,
            uniformBuffer,
            cacheResolution,
            fullCacheInvalidated,
            PRIMARY_COUNT_ARRAY[qualityIdx]
        );
        compositeSkyLayers(
            outputTarget,
            skyRenderState,
            vanillaSkyRenderer,
            style,
            overworld,
            pipelines,
            uniformBuffer,
            backgroundTarget,
            cloudTarget
        );
    }

    private void writeSkyUniformBuffer(
        GpuBuffer uniformBuffer,
        RenderTarget outputTarget,
        SkyRenderState skyRenderState,
        CustomSkyStyle style,
        float sunX,
        float sunY,
        float dayFactor,
        float twilightFactor,
        float rainFactor,
        float starRotation,
        int cacheResolution,
        int qualityIdx
    ) {
        boolean endSkybox = style.getSkybox() == Skybox.END;
        Vector3f flashDir = endSkybox ? this.computeEndFlashDirection(skyRenderState) : new Vector3f(0.0F, 1.0F, 0.0F);
        float flashIntensity = endSkybox ? skyRenderState.endFlashIntensity : 0.0F;
        float driftRate = endSkybox ? 0.004F : 0.005F;
        float driftAngle = (float) distance * driftRate;
        float moonAngle = skyRenderState.moonAngle;
        float sunSign = sunX >= 0.0F ? 1.0F : -1.0F;

        AutoCloseable stackHandle = MemoryStack.stackPush();
        Throwable failure = null;
        try {
            MemoryStack stack = (MemoryStack) stackHandle;
            Std140Builder builder = Std140Builder.onStack(stack, UNIFORM_BUFFER_SIZE);
            builder.putVec4((float) outputTarget.width, (float) outputTarget.height, (float) distance, 0.0F);
            builder.putVec4(dayFactor, twilightFactor, sunSign, rainFactor);
            builder.putVec4(sunX, sunY, 0.0F, (float) style.getSunAndMoon());
            builder.putVec4(-((float) Math.sin((double) moonAngle)), (float) Math.cos((double) moonAngle), 0.0F, fallbackFactor);
            builder.putVec4(
                (float) Math.cos((double) starRotation),
                (float) Math.sin((double) starRotation),
                (float) Math.cos((double) driftAngle),
                (float) Math.sin((double) driftAngle)
            );
            builder.putVec4(style.getStars(), style.getFeature(), style.getEffect(), style.getClouds());
            builder.putVec4(style.getHaze(), style.getFlash(), style.getBrightness(), style.getSaturation());
            builder.putVec4(flashDir.x, flashDir.y, flashDir.z, flashIntensity);
            builder.putVec4((float) primaryDistance, (float) cacheResolution, alternateFactor, (float) SECONDARY_COUNT_ARRAY[qualityIdx]);
            for (Object colorObj : style.getColors()) {
                ScreenQuadPipelineFactory.valueWithDefaults(builder, ((Number) colorObj).intValue(), 0.0F, 2, null);
            }
            builder.putMat4f(matrixF);
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(uniformBuffer.slice(), builder.get());
        } catch (Throwable ex) {
            failure = ex;
            throw ex;
        } finally {
            AutoCloseableKt.closeFinally(stackHandle, failure);
        }
    }

    private static void compositeSkyLayers(
        RenderTarget outputTarget,
        SkyRenderState skyRenderState,
        SkyRenderer vanillaSkyRenderer,
        CustomSkyStyle style,
        boolean overworld,
        CustomSky pipelines,
        GpuBuffer uniformBuffer,
        TextureTarget backgroundTarget,
        TextureTarget cloudTarget
    ) {
        ScreenQuadPipelineFactory.valueWithDefaults(
            "Nebula custom sky",
            outputTarget.getColorTextureView(),
            pipelines.getSecondaryRenderPipeline(),
            null,
            renderPass -> resolveCustomSky(uniformBuffer, backgroundTarget, (RenderPass) renderPass),
            8,
            null
        );
        if (overworld && style.getSunAndMoon() == 0) {
            vanillaSkyRenderer.renderSunMoonAndStars(
                new PoseStack(),
                skyRenderState.sunAngle,
                skyRenderState.moonAngle,
                skyRenderState.starAngle,
                skyRenderState.moonPhase,
                skyRenderState.rainBrightness,
                0.0F
            );
        }
        if (cloudTarget != null) {
            ScreenQuadPipelineFactory.valueWithDefaults(
                "Nebula custom sky clouds",
                outputTarget.getColorTextureView(),
                pipelines.getAlternateRenderPipeline(),
                null,
                renderPass -> resolveCustomSkyPrimary(uniformBuffer, cloudTarget, (RenderPass) renderPass),
                8,
                null
            );
        }
    }

    private void renderCacheTilePass(
        TextureTarget target,
        RenderPipeline pipeline,
        GpuBuffer uniformBuffer,
        int scissorX,
        int scissorY,
        int scissorSize
    ) {
        ScreenQuadPipelineFactory.valueWithDefaults(
            "Nebula custom sky cache",
            target.getColorTextureView(),
            pipeline,
            null,
            renderPass -> resolveCustomSky(scissorSize, scissorX, scissorY, uniformBuffer, (RenderPass) renderPass),
            8,
            null
        );
    }

    private void updateSkyCacheTiles(
        TextureTarget backgroundTarget,
        TextureTarget cloudTarget,
        CustomSky pipelines,
        GpuBuffer uniformBuffer,
        int cacheResolution,
        boolean fullRefresh,
        int maxTilesPerFrame
    ) {
        if (fullRefresh) {
            for (int i = 0; i < TILE_COUNT; i++) {
                FACTOR_ARRAY[i] = VISIBLE_TILE_REFRESH_INTERVAL * (float) i / (float) TILE_COUNT;
            }
            this.renderCacheTilePass(backgroundTarget, pipelines.getRenderPipeline(), uniformBuffer, 0, 0, 0);
            if (cloudTarget != null) {
                this.renderCacheTilePass(cloudTarget, pipelines.getPrimaryRenderPipeline(), uniformBuffer, 0, 0, 0);
            }
            return;
        }

        for (int i = 0; i < TILE_COUNT; i++) {
            FACTOR_ARRAY[i] += (float) secondaryDistance;
            float interval = this.isTileVisible(i) ? VISIBLE_TILE_REFRESH_INTERVAL : CULLED_TILE_REFRESH_INTERVAL;
            PRIMARY_FACTOR_ARRAY[i] = FACTOR_ARRAY[i] / interval;
        }

        int tileSize = cacheResolution / TILE_GRID_SIDE;
        for (int pass = 0; pass < maxTilesPerFrame; pass++) {
            int stalestTile = findMostStaleTileIndex();
            if (PRIMARY_FACTOR_ARRAY[stalestTile] < 1.0F) {
                return;
            }
            PRIMARY_FACTOR_ARRAY[stalestTile] = 0.0F;
            FACTOR_ARRAY[stalestTile] = 0.0F;
            int tileX = (stalestTile % TILE_GRID_SIDE) * tileSize;
            int tileY = (stalestTile / TILE_GRID_SIDE) * tileSize;
            this.renderCacheTilePass(backgroundTarget, pipelines.getRenderPipeline(), uniformBuffer, tileX, tileY, tileSize);
            if (cloudTarget != null) {
                this.renderCacheTilePass(cloudTarget, pipelines.getPrimaryRenderPipeline(), uniformBuffer, tileX, tileY, tileSize);
            }
        }
    }

    private static int findMostStaleTileIndex() {
        int bestIndex = 0;
        for (int i = 1; i < TILE_COUNT; i++) {
            if (PRIMARY_FACTOR_ARRAY[i] > PRIMARY_FACTOR_ARRAY[bestIndex]) {
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    private void advanceSkyClock(CustomSkyStyle style) {
        secondaryDistance = clientClass.getDistance();
        distance = (distance + secondaryDistance * (double) style.getMotionSpeed()) % TIME_WRAP_SECONDS;
        primaryDistance = (primaryDistance + secondaryDistance) % TIME_WRAP_SECONDS;
    }

    private Vector3f computeEndFlashDirection(SkyRenderState skyRenderState) {
        Matrix4f rotation = new Matrix4f()
            .rotateY((float) Math.toRadians(180.0 - (double) skyRenderState.endFlashYAngle))
            .rotateX((float) Math.toRadians(-90.0 - (double) skyRenderState.endFlashXAngle));
        return rotation.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
    }

    public static final class CustomSky {
        public final RenderPipeline renderPipeline;
        public final RenderPipeline primaryRenderPipeline;
        public final RenderPipeline secondaryRenderPipeline;
        public final RenderPipeline alternateRenderPipeline;

        public CustomSky(int presetId) {
            this.renderPipeline = this.createCachePipeline("custom_sky_cache_background_" + presetId, presetId, false);
            this.primaryRenderPipeline = this.createCachePipeline("custom_sky_cache_clouds_" + presetId, presetId, true);
            this.secondaryRenderPipeline = ScreenQuadPipelineFactory.resolveRenderPipeline(
                "custom_sky_composite_" + presetId,
                "custom_sky/composite",
                "custom_sky/view",
                builder -> resolvePRESET(presetId, (Builder) builder)
            );
            this.alternateRenderPipeline = ScreenQuadPipelineFactory.resolveRenderPipeline(
                "custom_sky_foreground_" + presetId,
                "custom_sky/foreground",
                "custom_sky/view",
                builder -> resolvePRESETPrimary(presetId, (Builder) builder)
            );
        }

        public RenderPipeline getRenderPipeline() {
            return this.renderPipeline;
        }

        public RenderPipeline getPrimaryRenderPipeline() {
            return this.primaryRenderPipeline;
        }

        public RenderPipeline getSecondaryRenderPipeline() {
            return this.secondaryRenderPipeline;
        }

        public RenderPipeline getAlternateRenderPipeline() {
            return this.alternateRenderPipeline;
        }

        private RenderPipeline createCachePipeline(String name, int presetId, boolean cloudLayer) {
            return ScreenQuadPipelineFactory.valueWithDefaults(
                name,
                "custom_sky/cache",
                null,
                builder -> resolvePRESET(presetId, cloudLayer, (Builder) builder),
                4,
                null
            );
        }

        public static Unit resolvePRESET(int presetId, Builder builder) {
            builder.withShaderDefine("PRESET", presetId);
            builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, 7));
            builder.withBindGroupLayout(
                ScreenQuadPipelineFactory.resolveBindGroupLayout(new String[] {"BackgroundSampler"}, CollectionsKt.listOf("CustomSky"))
            );
            return Unit.INSTANCE;
        }

        public static Unit resolvePRESETPrimary(int presetId, Builder builder) {
            builder.withShaderDefine("PRESET", presetId);
            BlendFunction cloudBlend = new BlendFunction(
                BlendFactor.ONE,
                BlendFactor.SRC_ALPHA,
                BlendFactor.ZERO,
                BlendFactor.ONE
            );
            builder.withColorTargetState(new ColorTargetState(Optional.of(cloudBlend), GpuFormat.RGBA8_UNORM, 7));
            builder.withBindGroupLayout(
                ScreenQuadPipelineFactory.resolveBindGroupLayout(new String[] {"CloudSampler"}, CollectionsKt.listOf("CustomSky"))
            );
            return Unit.INSTANCE;
        }

        public static Unit resolvePRESET(int presetId, boolean cloudLayer, Builder builder) {
            builder.withShaderDefine("PRESET", presetId);
            if (cloudLayer) {
                builder.withShaderDefine("CLOUD_LAYER");
            }
            builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA16_FLOAT, 15));
            builder.withBindGroupLayout(
                ScreenQuadPipelineFactory.resolveBindGroupLayout(new String[0], CollectionsKt.listOf("CustomSky"))
            );
            return Unit.INSTANCE;
        }
    }
}
