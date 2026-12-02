package zip.nebula.client.ui.shader;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import zip.nebula.client.feature.visuals.environment.CustomSkyFeature;
import zip.nebula.client.feature.visuals.environment.CustomSkyStyle;
import zip.nebula.client.util.render.WorldRender3D;
public final class CustomSkyRenderer {
   public static final CustomSkyRenderer INSTANCE = new CustomSkyRenderer();
   public static final int[] COUNT_ARRAY;
   public static final int[] PRIMARY_COUNT_ARRAY;
   public static final int[] SECONDARY_COUNT_ARRAY;
   public static final HashMap entryMap = new HashMap();
   public static final FrameDeltaClock clientClass = new FrameDeltaClock(0.0, 1, null);
   public static TextureTarget renderTarget;
   public static TextureTarget primaryRenderTarget;
   public static GpuBuffer gpuBuffer;
   public static CustomSkyStyle primaryClientClass;
   public static CustomSkyStyle secondaryClientClass;
   public static final float[] FACTOR_ARRAY = new float[16];
   public static final float[] PRIMARY_FACTOR_ARRAY = new float[16];
   public static final float[] SECONDARY_FACTOR_ARRAY = INSTANCE.resolveFactor();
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

   public static final Unit resolveCustomSky(GpuBuffer gpuBuffer2, TextureTarget textureTarget, RenderPass renderPass) {
      renderPass.setUniform("CustomSky", gpuBuffer2.slice());
      renderPass.bindTexture("BackgroundSampler", textureTarget.getColorTextureView(), ScreenQuadPipelineFactory.resolveGpuSampler());
      return Unit.INSTANCE;
   }

   private boolean isCount(int idx) {
      int index = idx * 5 * 5 * 3;

      for (int i = 0; i < 25; i++) {
         int index2 = index + i * 3;
         float amount = SECONDARY_FACTOR_ARRAY[index2] * vectorF.x + SECONDARY_FACTOR_ARRAY[index2 + 1] * vectorF.y + SECONDARY_FACTOR_ARRAY[index2 + 2] * vectorF.z;
         if (amount >= factor) {
            return true;
         }
      }

      return false;
   }

   private Vector3f createVector3f(int idx) {
      return new Vector3f((float)(idx >> 16 & 0xFF) / 255.0F, (float)(idx >> 8 & 0xFF) / 255.0F, (float)(idx & 0xFF) / 255.0F);
   }

   private float[] resolveFactor() {
      float[] floatVals = new float[1200];
      int idx = 0;
      Vector3f vector3f = new Vector3f();

      for (int i = 0; i < 16; i++) {
         for (int j = 0; j < 5; j++) {
            for (int k = 0; k < 5; k++) {
               float amount = ((float)(i % 4) + (float)k / 4.0F) / (float)4 * 2.0F - 1.0F;
               float amount2 = ((float)(i / 4) + (float)j / 4.0F) / (float)4 * 2.0F - 1.0F;
               vector3f.set(amount, 1.0F - Math.abs(amount) - Math.abs(amount2), amount2);
               if (vector3f.y < 0.0F) {
                  vector3f.x = (1.0F - Math.abs(amount2)) * (amount >= 0.0F ? 1.0F : -1.0F);
                  vector3f.z = (1.0F - Math.abs(amount)) * (amount2 >= 0.0F ? 1.0F : -1.0F);
               }

               vector3f.normalize();
               floatVals[idx++] = vector3f.x;
               floatVals[idx++] = vector3f.y;
               floatVals[idx++] = vector3f.z;
            }
         }
      }

      return floatVals;
   }

   public static final Unit resolveCustomSky(int idx, int index, int offset, GpuBuffer gpuBuffer2, RenderPass renderPass) {
      if (idx > 0) {
         renderPass.enableScissor(index, offset, idx, idx);
      }

      renderPass.setUniform("CustomSky", gpuBuffer2.slice());
      return Unit.INSTANCE;
   }

   @JvmStatic
   public static final void processMatrix4fc(Matrix4fc matrix4fc, Matrix4fc matrix4fc2) {
      new Matrix4f(matrix4fc).mul(matrix4fc2).invert(matrixF);
      new Matrix4f(matrix4fc2).invert().transformDirection(vectorF.set(0.0F, 0.0F, -1.0F)).normalize();
      Vector4f column = matrixF.getColumn(3, new Vector4f());
      Vector4f column2 = matrixF.getColumn(2, new Vector4f());
      Vector3f vector3f = new Vector3f(column2.x * column.w - column.x * column2.w, column2.y * column.w - column.y * column2.w, column2.z * column.w - column.z * column2.w);
      fallbackFactor = vector3f.dot(vectorF) >= 0.0F ? 1.0F : -1.0F;
      int idx = RangesKt.coerceAtLeast(Minecraft.getInstance().getWindow().getHeight(), 1);
      alternateFactor = 2.0F / (matrix4fc.m11() * (float)idx);
      float amount = (float)Math.atan((double)((float)Math.sqrt((double)(1.0F / (matrix4fc.m00() * matrix4fc.m00()) + 1.0F / (matrix4fc.m11() * matrix4fc.m11())))));
      factor = (float)Math.cos((double)(amount + 0.25F));
   }

   private void processCount(int idx, boolean flag) {
      if (gpuBuffer == null) {
         gpuBuffer = ScreenQuadPipelineFactory.resolveGpuBuffer("Nebula custom sky parameters", 320);
      }

      if (!(renderTarget != null) || (renderTarget.width != idx)) {
         secondaryClientClass = null;
      }

      renderTarget = ScreenQuadPipelineFactory.valueWithDefaults(renderTarget, "Nebula Custom Sky Background", idx, idx, GpuFormat.RGBA16_FLOAT, false, 16, null);
      if (flag) {
         if (!(primaryRenderTarget != null) || (primaryRenderTarget.width != idx)) {
            secondaryClientClass = null;
         }

         primaryRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(primaryRenderTarget, "Nebula Custom Sky Clouds", idx, idx, GpuFormat.RGBA16_FLOAT, false, 16, null);
      }
   }

   @JvmStatic
   public static final int resolveCount(int idx) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         DimensionType dimensionType = level.dimensionType();
         if (dimensionType != null) {
            Skybox skybox2 = dimensionType.skybox();
            if (skybox2 != null) {
               Skybox skybox3 = skybox2;
               CustomSkyStyle customSkyStyle = CustomSkyFeature.INSTANCE.computeCustomSkyStyle(skybox3);
               if (customSkyStyle == null) {
                  return idx;
               }

               CustomSkyStyle customSkyStyle2 = customSkyStyle;
               if (skybox != skybox3) {
                  return idx;
               }

               List colors = customSkyStyle2.getColors();

               Vector3f vector3f = switch (skybox3) {
                  case OVERWORLD -> {
                     Vector3f vector3f2 = INSTANCE.createVector3f(((Number)colors.get(3)).intValue())
                        .lerp(INSTANCE.createVector3f(((Number)colors.get(1)).intValue()), extendedFactor);
                     float amount = RangesKt.coerceAtLeast(new Vector3f(vectorF.x, 0.0F, vectorF.z).length(), 1.0E-5F);
                     float amount2 = 0.5F + 0.5F * (vectorF.x / amount) * (cachedFactor >= 0.0F ? 1.0F : -1.0F);
                     float amount3 = 0.3F + 0.7F * amount2 * amount2;
                     vector3f2.lerp(INSTANCE.createVector3f(((Number)colors.get(4)).intValue()), RangesKt.coerceIn(internalFactor * amount3 * 0.85F, 0.0F, 1.0F));
                     float amount4 = INSTANCE.resolveFactor(vector3f2) * 0.85F;
                     yield vector3f2.lerp(new Vector3f(amount4), directFactor * 0.65F).mul(1.0F - directFactor * 0.35F);
                  }
                  case END -> INSTANCE.createVector3f(KotlinReflectBridge.unboxInt(colors.get(1)));
                  case NONE -> INSTANCE.createVector3f(KotlinReflectBridge.unboxInt(colors.get(4)))
                  .mul(0.3F)
                  .add(INSTANCE.createVector3f(((Number)colors.get(1)).intValue()))
                  .lerp(INSTANCE.createVector3f(((Number)colors.get(1)).intValue()), customSkyStyle2.getHaze() * 0.7F);
                  default -> throw new NoWhenBranchMatchedException();
               };
               vector3f.mul(customSkyStyle2.getBrightness());
               float amount5 = INSTANCE.resolveFactor(vector3f);
               vector3f.set(
                  amount5 + (vector3f.x - amount5) * customSkyStyle2.getSaturation(), amount5 + (vector3f.y - amount5) * customSkyStyle2.getSaturation(), amount5 + (vector3f.z - amount5) * customSkyStyle2.getSaturation()
               );
               int index = (int)(RangesKt.coerceIn(vector3f.x, 0.0F, 1.0F) * 255.0F);
               int index2 = (int)(RangesKt.coerceIn(vector3f.y, 0.0F, 1.0F) * 255.0F);
               int index3 = (int)(RangesKt.coerceIn(vector3f.z, 0.0F, 1.0F) * 255.0F);
               return 0xFF000000 | index << 16 | index2 << 8 | index3;
            }
         }
      }

      return idx;
   }

   @JvmStatic
   public static final void resetState() {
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

   private float resolveFactor(float floatVal, float floatVal2, float floatVal3) {
      float amount = RangesKt.coerceIn((floatVal3 - floatVal) / (floatVal2 - floatVal), 0.0F, 1.0F);
      return amount * amount * (3.0F - 2.0F * amount);
   }

   @JvmStatic
   public static final boolean hasState() {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         DimensionType dimensionType = level.dimensionType();
         if (dimensionType != null) {
            Skybox skybox2 = dimensionType.skybox();
            if (skybox2 != null) {
               Skybox skybox3 = skybox2;
               return CustomSkyFeature.INSTANCE.computeCustomSkyStyle(skybox3) != null;
            }
         }
      }

      return false;
   }

   @JvmStatic
   public static final boolean hasSkybox(Skybox skybox2) {
      primaryClientClass = CustomSkyFeature.INSTANCE.computeCustomSkyStyle(skybox2);
      return primaryClientClass != null;
   }

   static {
      int[] idxs = new int[]{512, 1024, 1536};
      COUNT_ARRAY = idxs;
      idxs = new int[]{4, 2, 2};
      PRIMARY_COUNT_ARRAY = idxs;
      idxs = new int[]{10, 16, 24};
      SECONDARY_COUNT_ARRAY = idxs;
   }

   private float resolveFactor(Vector3f vector3f) {
      return vector3f.x * 0.299F + vector3f.y * 0.587F + vector3f.z * 0.114F;
   }

   @JvmStatic
   public static final void processRenderTarget(RenderTarget renderTarget2, SkyRenderState skyRenderState, SkyRenderer skyRenderer) {
      if (primaryClientClass != null) {
         CustomSkyStyle customSkyStyle = primaryClientClass;
         boolean flag = customSkyStyle.getSkybox() == Skybox.OVERWORLD;
         INSTANCE.processTarget(customSkyStyle);
         float amount = -((float)Math.sin((double)skyRenderState.sunAngle));
         float amount2 = (float)Math.cos((double)skyRenderState.sunAngle);
         float amount3 = flag ? INSTANCE.resolveFactor(-0.22F, 0.12F, amount2) : 1.0F;
         float amount4 = flag ? (float)Math.exp((double)(-(amount2 / 0.22F) * (amount2 / 0.22F))) : 0.0F;
         float amount5 = flag ? 1.0F - skyRenderState.rainBrightness : 0.0F;
         float amount6 = skyRenderState.starAngle + (float) (Math.PI / 2);
         skybox = customSkyStyle.getSkybox();
         extendedFactor = amount3;
         internalFactor = amount4;
         directFactor = amount5;
         cachedFactor = amount;
         int idx = RangesKt.coerceIn(customSkyStyle.getQuality(), ArraysKt.getIndices(COUNT_ARRAY));
         int index = COUNT_ARRAY[idx];
         INSTANCE.processCount(index, customSkyStyle.hasCloudLayer());
         if (renderTarget != null) {
            TextureTarget textureTarget = renderTarget;
            if (gpuBuffer != null) {
               GpuBuffer gpuBuffer2 = gpuBuffer;
               boolean matched = customSkyStyle.getSkybox() == Skybox.END;
               Vector3f vector3f = matched ? INSTANCE.computeVector3f(skyRenderState) : new Vector3f(0.0F, 1.0F, 0.0F);
               float amount7 = matched ? skyRenderState.endFlashIntensity : 0.0F;
               float amount8 = (float)distance * (matched ? 0.004F : 0.005F);
               float moonAngle = skyRenderState.moonAngle;
               GpuBuffer gpuBuffer3 = gpuBuffer2;
               short mask = 320;
               AutoCloseable autoCloseable = MemoryStack.stackPush();
               Throwable ex = null;

               try {
                  MemoryStack memoryStack = (MemoryStack)autoCloseable;
                  Std140Builder std140Builder = Std140Builder.onStack(memoryStack, mask);
                  Std140Builder std140Builder2 = std140Builder;
                  std140Builder.putVec4((float)renderTarget2.width, (float)renderTarget2.height, (float)distance, 0.0F);
                  std140Builder.putVec4(amount3, amount4, amount >= 0.0F ? 1.0F : -1.0F, amount5);
                  std140Builder.putVec4(amount, amount2, 0.0F, (float)customSkyStyle.getSunAndMoon());
                  std140Builder.putVec4(-((float)Math.sin((double)moonAngle)), (float)Math.cos((double)moonAngle), 0.0F, fallbackFactor);
                  std140Builder.putVec4((float)Math.cos((double)amount6), (float)Math.sin((double)amount6), (float)Math.cos((double)amount8), (float)Math.sin((double)amount8));
                  std140Builder.putVec4(customSkyStyle.getStars(), customSkyStyle.getFeature(), customSkyStyle.getEffect(), customSkyStyle.getClouds());
                  std140Builder.putVec4(customSkyStyle.getHaze(), customSkyStyle.getFlash(), customSkyStyle.getBrightness(), customSkyStyle.getSaturation());
                  std140Builder.putVec4(vector3f.x, vector3f.y, vector3f.z, amount7);
                  std140Builder.putVec4((float)primaryDistance, (float)index, alternateFactor, (float)SECONDARY_COUNT_ARRAY[idx]);
                  Iterator it = customSkyStyle.getColors().iterator();

                  while (it.hasNext()) {
                     int index2 = ((Number)it.next()).intValue();
                     ScreenQuadPipelineFactory.valueWithDefaults(std140Builder2, index2, 0.0F, 2, null);
                  }

                  std140Builder2.putMat4f(matrixF);
                  RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer3.slice(), std140Builder.get());
               } catch (Throwable throwable) {
                  ex = throwable;
                  throw throwable;
               } finally {
                  AutoCloseableKt.closeFinally(autoCloseable, ex);
               }

               Map map = entryMap;
               Integer preset = customSkyStyle.getPreset();
               Object cachedSky = map.get(preset);
               Object obj;
               if (cachedSky == null) {
                  CustomSkyRenderer.CustomSky customSky = new CustomSkyRenderer.CustomSky(customSkyStyle.getPreset());
                  map.put(preset, customSky);
                  obj = customSky;
               } else {
                  obj = cachedSky;
               }

               CustomSkyRenderer.CustomSky customSky2 = (CustomSkyRenderer.CustomSky)obj;
               boolean matched2 = !Objects.equals(customSkyStyle, secondaryClientClass)
                  || Float.isNaN(primaryFactor)
                  || Math.abs(amount6 - primaryFactor) > 0.02F
                  || Math.abs(amount3 - secondaryFactor) > 0.05F;
               secondaryClientClass = customSkyStyle;
               primaryFactor = amount6;
               secondaryFactor = amount3;
               TextureTarget textureTarget2 = primaryRenderTarget;
               TextureTarget textureTarget3 = customSkyStyle.hasCloudLayer() ? textureTarget2 : null;
               INSTANCE.processRenderTarget(textureTarget, textureTarget3, customSky2, gpuBuffer2, index, matched2, PRIMARY_COUNT_ARRAY[idx]);
               ScreenQuadPipelineFactory.valueWithDefaults(
                  "Nebula custom sky", renderTarget2.getColorTextureView(), customSky2.getSecondaryRenderPipeline(), null, ((kotlin.jvm.functions.Function1) renderPass -> CustomSkyRenderer.resolveCustomSky(gpuBuffer2, textureTarget, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null
               );
               if (flag && customSkyStyle.getSunAndMoon() == 0) {
                  skyRenderer.renderSunMoonAndStars(new PoseStack(), skyRenderState.sunAngle, skyRenderState.moonAngle, skyRenderState.starAngle, skyRenderState.moonPhase, skyRenderState.rainBrightness, 0.0F);
               }

               if (textureTarget3 != null) {
                  ScreenQuadPipelineFactory.valueWithDefaults(
                     "Nebula custom sky clouds",
                     renderTarget2.getColorTextureView(),
                     customSky2.getAlternateRenderPipeline(),
                     null,
                     ((kotlin.jvm.functions.Function1) renderPass -> CustomSkyRenderer.resolveCustomSkyPrimary(gpuBuffer2, textureTarget3, (com.mojang.blaze3d.systems.RenderPass) renderPass)),
                     8,
                     null
                  );
               }
            }
         }
      }
   }

   private void processNebulaCustom(TextureTarget textureTarget, RenderPipeline renderPipeline, GpuBuffer gpuBuffer2, int idx, int index, int offset) {
      ScreenQuadPipelineFactory.valueWithDefaults(
         "Nebula custom sky cache", textureTarget.getColorTextureView(), renderPipeline, null, ((kotlin.jvm.functions.Function1) renderPass -> CustomSkyRenderer.resolveCustomSky(offset, idx, index, gpuBuffer2, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null
      );
   }

   private void processRenderTarget(TextureTarget textureTarget, TextureTarget textureTarget2, CustomSkyRenderer.CustomSky customSky, GpuBuffer gpuBuffer2, int idx, boolean flag, int offset) {
      if (flag) {
         for (int i = 0; i < 16; i++) {
            FACTOR_ARRAY[i] = 0.016666668F * (float)i / (float)16;
         }

         this.processNebulaCustom(textureTarget, customSky.getRenderPipeline(), gpuBuffer2, 0, 0, 0);
         if (textureTarget2 != null) {
            this.processNebulaCustom(textureTarget2, customSky.getPrimaryRenderPipeline(), gpuBuffer2, 0, 0, 0);
         }
      } else {
         for (int j = 0; j < 16; j++) {
            float[] floatVals = FACTOR_ARRAY;
            floatVals[j] += (float)secondaryDistance;
            PRIMARY_FACTOR_ARRAY[j] = FACTOR_ARRAY[j] / (this.isCount(j) ? 0.016666668F : 0.5F);
         }

         int index = idx / 4;

         for (int k = 0; k < offset; k++) {
            int index2 = 0;

            for (int m = 1; m < 16; m++) {
               if (PRIMARY_FACTOR_ARRAY[m] > PRIMARY_FACTOR_ARRAY[index2]) {
                  index2 = m;
               }
            }

            if (PRIMARY_FACTOR_ARRAY[index2] < 1.0F) {
               return;
            }

            PRIMARY_FACTOR_ARRAY[index2] = 0.0F;
            FACTOR_ARRAY[index2] = 0.0F;
            int index3 = index2 % 4 * index;
            int index4 = index2 / 4 * index;
            this.processNebulaCustom(textureTarget, customSky.getRenderPipeline(), gpuBuffer2, index3, index4, index);
            if (textureTarget2 != null) {
               this.processNebulaCustom(textureTarget2, customSky.getPrimaryRenderPipeline(), gpuBuffer2, index3, index4, index);
            }
         }
      }
   }

   public static final Unit resolveCustomSkyPrimary(GpuBuffer gpuBuffer2, TextureTarget textureTarget, RenderPass renderPass) {
      renderPass.setUniform("CustomSky", gpuBuffer2.slice());
      renderPass.bindTexture("CloudSampler", textureTarget.getColorTextureView(), ScreenQuadPipelineFactory.resolveGpuSampler());
      return Unit.INSTANCE;
   }

   private void processTarget(CustomSkyStyle customSkyStyle) {
      secondaryDistance = clientClass.getDistance();
      distance = (distance + secondaryDistance * (double)customSkyStyle.getMotionSpeed()) % 3600.0;
      primaryDistance = (primaryDistance + secondaryDistance) % 3600.0;
   }

   private Vector3f computeVector3f(SkyRenderState skyRenderState) {
      Matrix4f matrix4f = new Matrix4f()
         .rotateY((float)Math.toRadians(180.0 - (double)skyRenderState.endFlashYAngle))
         .rotateX((float)Math.toRadians(-90.0 - (double)skyRenderState.endFlashXAngle));
      return matrix4f.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
   }

   

   public static final class CustomSky {
      public final RenderPipeline renderPipeline;
      public final RenderPipeline primaryRenderPipeline;
      public final RenderPipeline secondaryRenderPipeline;
      public final RenderPipeline alternateRenderPipeline;

      public CustomSky(int idx) {
         this.renderPipeline = this.resolveCustomSky("custom_sky_cache_background_" + idx, idx, false);
         this.primaryRenderPipeline = this.resolveCustomSky("custom_sky_cache_clouds_" + idx, idx, true);
         this.secondaryRenderPipeline = ScreenQuadPipelineFactory.resolveRenderPipeline(
            "custom_sky_composite_" + idx, "custom_sky/composite", "custom_sky/view", ((kotlin.jvm.functions.Function1) builder -> CustomSkyRenderer.CustomSky.resolvePRESET(idx, (com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder))
         );
         this.alternateRenderPipeline = ScreenQuadPipelineFactory.resolveRenderPipeline(
            "custom_sky_foreground_" + idx, "custom_sky/foreground", "custom_sky/view", ((kotlin.jvm.functions.Function1) builder -> CustomSkyRenderer.CustomSky.resolvePRESETPrimary(idx, (com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder))
         );
      }

      public final RenderPipeline getRenderPipeline() {
         return this.renderPipeline;
      }

      public final RenderPipeline getPrimaryRenderPipeline() {
         return this.primaryRenderPipeline;
      }

      public final RenderPipeline getSecondaryRenderPipeline() {
         return this.secondaryRenderPipeline;
      }

      public final RenderPipeline getAlternateRenderPipeline() {
         return this.alternateRenderPipeline;
      }

      private RenderPipeline resolveCustomSky(String str, int idx, boolean flag) {
         return ScreenQuadPipelineFactory.valueWithDefaults(str, "custom_sky/cache", null, ((kotlin.jvm.functions.Function1) builder -> CustomSkyRenderer.CustomSky.resolvePRESET(idx, flag, (com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null);
      }

      public static final Unit resolvePRESET(int idx, Builder builder) {
         builder.withShaderDefine("PRESET", idx);
         builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, 7));
         String[] strs = new String[]{"BackgroundSampler"};
         builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("CustomSky")));
         return Unit.INSTANCE;
      }

      public static final Unit resolvePRESETPrimary(int idx, Builder builder) {
         builder.withShaderDefine("PRESET", idx);
         builder.withColorTargetState(
            new ColorTargetState(
               Optional.of(new BlendFunction(BlendFactor.ONE, BlendFactor.SRC_ALPHA, BlendFactor.ZERO, BlendFactor.ONE)), GpuFormat.RGBA8_UNORM, 7
            )
         );
         String[] strs = new String[]{"CloudSampler"};
         builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("CustomSky")));
         return Unit.INSTANCE;
      }

      public static final Unit resolvePRESET(int idx, boolean flag, Builder builder) {
         builder.withShaderDefine("PRESET", idx);
         if (flag) {
            builder.withShaderDefine("CLOUD_LAYER");
         }

         builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA16_FLOAT, 15));
         builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(new String[0], CollectionsKt.listOf("CustomSky")));
         return Unit.INSTANCE;
      }
   }
}
