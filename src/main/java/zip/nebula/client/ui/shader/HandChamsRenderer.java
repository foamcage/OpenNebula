package zip.nebula.client.ui.shader;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import zip.nebula.client.feature.visuals.camera.HandChamsFeature;
import zip.nebula.client.feature.visuals.camera.HandChamsStyle;
import zip.nebula.client.util.render.WorldRender3D;

public final class HandChamsRenderer {
   public static final HandChamsRenderer INSTANCE = new HandChamsRenderer();
   public static final Vector4f CLEAR_COLOR_VEC = new Vector4f(30000.0F, 30000.0F, 0.0F, 1.0F);
   public static final ColorTargetState COLOR_TARGET_STATE = new ColorTargetState(Optional.empty(), GpuFormat.RG16_FLOAT, 3);
   public static final RenderPipeline RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults(
      "hand_chams_coarse_seed", "hand_chams/coarse_seed", null, ((kotlin.jvm.functions.Function1) builder -> HandChamsRenderer.resolveCELL((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null
   );
   public static final RenderPipeline PRIMARY_RENDER_PIPELINE = INSTANCE.resolveHandChams("hand_chams_flood", 4.0F, ((kotlin.jvm.functions.Function1) builder -> HandChamsRenderer.resolveBuilderPrimary((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)));
   public static final RenderPipeline SECONDARY_RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults(
      "hand_chams_near_seed", "hand_chams/near_seed", null, ((kotlin.jvm.functions.Function1) builder -> HandChamsRenderer.resolveCELLPrimary((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null
   );
   public static final RenderPipeline ALTERNATE_RENDER_PIPELINE = INSTANCE.resolveHandChams("hand_chams_near_flood", 1.0F, ((kotlin.jvm.functions.Function1) builder -> HandChamsRenderer.resolveBuilder((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)));
   public static final List items;
   public static final FrameDeltaClock clientClass;
   public static TextureTarget renderTarget;
   public static TextureTarget primaryRenderTarget;
   public static TextureTarget secondaryRenderTarget;
   public static TextureTarget alternateRenderTarget;
   public static TextureTarget fallbackRenderTarget;
   public static TextureTarget extendedRenderTarget;
   public static GpuBuffer gpuBuffer;
   public static GpuBuffer primaryGpuBuffer;
   public static List primaryItems;
   public static HandChamsStyle primaryClientClass;
   public static final Vector3f vectorF;
   public static boolean enabled;
   public static float factor;
   public static float primaryFactor;
   public static double distance;
   public static double primaryDistance;

   private void processGpuBuffer(GpuBuffer gpuBuffer2, HandChamsStyle handChamsStyle, int idx, int index, float floatVal, float floatVal2, float floatVal3) {
      GpuBuffer gpuBuffer3 = gpuBuffer2;
      short mask = 176;
      AutoCloseable autoCloseable = MemoryStack.stackPush();
      Throwable ex = null;

      try {
         MemoryStack memoryStack = (MemoryStack)autoCloseable;
         Std140Builder std140Builder = Std140Builder.onStack(memoryStack, mask);
         std140Builder.putVec4((float)idx, (float)index, (float)distance, handChamsStyle.getPatternSpace() != 0 ? 1.0F : 0.0F);
         std140Builder.putVec4(factor, primaryFactor, (float)handChamsStyle.getPreset(), floatVal);
         std140Builder.putVec4(handChamsStyle.getFillOpacity(), handChamsStyle.getIntensity(), handChamsStyle.getScale(), handChamsStyle.getStarDensity());
         std140Builder.putVec4(handChamsStyle.getModelDetail(), handChamsStyle.getInnerRim(), handChamsStyle.getEffect(), floatVal2);
         std140Builder.putVec4(handChamsStyle.getThickness(), handChamsStyle.getOutlineOpacity(), handChamsStyle.getSoftness(), handChamsStyle.getGlowSize());
         std140Builder.putVec4(handChamsStyle.getGlowStrength(), (float)primaryDistance, floatVal3, handChamsStyle.isEnabled() ? 1.0F : 0.0F);
         ScreenQuadPipelineFactory.valueWithDefaults(std140Builder, handChamsStyle.getColorA(), 0.0F, 2, null);
         ScreenQuadPipelineFactory.valueWithDefaults(std140Builder, handChamsStyle.getColorB(), 0.0F, 2, null);
         ScreenQuadPipelineFactory.valueWithDefaults(std140Builder, handChamsStyle.getDeepColor(), 0.0F, 2, null);
         ScreenQuadPipelineFactory.valueWithDefaults(std140Builder, handChamsStyle.getOutlineColor(), 0.0F, 2, null);
         ScreenQuadPipelineFactory.valueWithDefaults(std140Builder, handChamsStyle.getOutlineColorPrimary(), 0.0F, 2, null);
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer3.slice(), std140Builder.get());
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         AutoCloseableKt.closeFinally(autoCloseable, ex);
      }
   }

   private RenderPipeline resolveHandChams(String str, float floatVal, Function1 callback) {
      return ScreenQuadPipelineFactory.valueWithDefaults(str, "hand_chams/flood", null, ((kotlin.jvm.functions.Function1) builder -> HandChamsRenderer.resolveSPACING(floatVal, callback, (com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null);
   }

   public static final Unit resolveSPACING(float floatVal, Function1 callback, Builder builder) {
      builder.withShaderDefine("SPACING", floatVal);
      builder.withColorTargetState(COLOR_TARGET_STATE);
      String[] strs = new String[]{"FieldSampler"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("FloodStep")));
      callback.invoke(builder);
      return Unit.INSTANCE;
   }

   private int computeCount(float floatVal) {
      int idx = (int)((float)Math.ceil((double)floatVal)) + 1;
      byte sizeDp = 2;

      while (sizeDp < idx && sizeDp < 256) {
         sizeDp *= 2;
      }

      return sizeDp / 2;
   }

   public static final Unit resolveHandChams(GpuBuffer gpuBuffer2, GpuTextureView gpuTextureView, GpuSampler gpuSampler, GpuTextureView gpuTextureView2, RenderPass renderPass) {
      renderPass.setUniform("HandChams", gpuBuffer2.slice());
      renderPass.bindTexture("DepthSampler", gpuTextureView, gpuSampler);
      renderPass.bindTexture("CoarseSampler", gpuTextureView2, gpuSampler);
      return Unit.INSTANCE;
   }

   @JvmStatic
   public static final void processMatrix4fc(Matrix4fc matrix4fc) {
      if (primaryClientClass != null && !enabled) {
         Vector4f vector4f = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F).mul(matrix4fc).mul(RenderSystem.getModelViewStack());
         vectorF.set(vector4f.x, vector4f.y, vector4f.z);
         enabled = true;
      }
   }

   @JvmStatic
   public static final void processTarget() {
      primaryClientClass = null;
      TextureTarget[] textureTargets = new TextureTarget[]{renderTarget, primaryRenderTarget, null, null, null, null};
      textureTargets[2] = secondaryRenderTarget;
      textureTargets[3] = alternateRenderTarget;
      textureTargets[4] = fallbackRenderTarget;
      textureTargets[5] = extendedRenderTarget;

      for (TextureTarget textureTarget : CollectionsKt.listOf(textureTargets)) {
         if (textureTarget != null) {
            textureTarget.destroyBuffers();
         }
      }

      if (gpuBuffer != null) {
         gpuBuffer.close();
      }

      if (primaryGpuBuffer != null) {
         primaryGpuBuffer.close();
      }

      renderTarget = null;
      primaryRenderTarget = null;
      secondaryRenderTarget = null;
      alternateRenderTarget = null;
      fallbackRenderTarget = null;
      extendedRenderTarget = null;
      gpuBuffer = null;
      primaryGpuBuffer = null;
      primaryItems = CollectionsKt.emptyList();
   }

   @JvmStatic
   public static final void processRenderTarget(RenderTarget renderTarget2) {
      enabled = false;
      HandChamsStyle handChamsStyle = HandChamsFeature.INSTANCE.getHandChamsStyle();
      if (handChamsStyle != null) {
         HandChamsStyle handChamsStyle2 = handChamsStyle;
         handChamsStyle = handChamsStyle2.isEnabledPrimary() ? handChamsStyle2 : null;
      } else {
         handChamsStyle = null;
      }

      HandChamsStyle handChamsStyle3 = handChamsStyle;
      primaryClientClass = handChamsStyle3;
      if (handChamsStyle3 != null) {
         INSTANCE.processCount(renderTarget2.width, renderTarget2.height);
         if (handChamsStyle3.getModelDetail() < 1.0F) {
            ScreenQuadPipelineFactory.renderRenderTarget(renderTarget2, renderTarget);
         }
      }
   }

   @JvmStatic
   public static final void resetRenderTarget(RenderTarget renderTarget2, Matrix4f matrix4f) {
      if (primaryClientClass != null) {
         HandChamsStyle handChamsStyle = primaryClientClass;
         primaryClientClass = null;
         if (renderTarget != null) {
            TextureTarget textureTarget = renderTarget;
            if (primaryRenderTarget != null) {
               TextureTarget textureTarget2 = primaryRenderTarget;
               if (secondaryRenderTarget != null) {
                  TextureTarget textureTarget3 = secondaryRenderTarget;
                  if (alternateRenderTarget != null) {
                     TextureTarget textureTarget4 = alternateRenderTarget;
                     if (fallbackRenderTarget != null) {
                        TextureTarget textureTarget5 = fallbackRenderTarget;
                        if (extendedRenderTarget != null) {
                           TextureTarget textureTarget6 = extendedRenderTarget;
                           if (gpuBuffer != null) {
                              GpuBuffer gpuBuffer2 = gpuBuffer;
                              int width = renderTarget2.width;
                              int height = renderTarget2.height;
                              INSTANCE.processTarget(handChamsStyle);
                              if (handChamsStyle.getPatternSpace() == 2) {
                                 INSTANCE.renderMatrix4f(matrix4f, width, height);
                              } else {
                                 INSTANCE.processMatrix4f(matrix4f, width, height);
                              }

                              float amount = (float)height / 500.0F;
                              float amount2 = Math.max(
                                 (handChamsStyle.getThickness() + handChamsStyle.getSoftness() + handChamsStyle.getGlowSize() * 4.0F) * amount + 2.0F, 16.0F * amount + 2.0F
                              );
                              float amount3 = Math.max((handChamsStyle.getThickness() + handChamsStyle.getSoftness()) * amount, Math.max(8.0F * amount, handChamsStyle.getGlowSize() * amount))
                                 + 2.0F;
                              INSTANCE.processGpuBuffer(gpuBuffer2, handChamsStyle, width, height, amount, amount2, amount3);
                              ScreenQuadPipelineFactory.renderRenderTarget(renderTarget2, textureTarget2);
                              GpuSampler gpuSampler = ScreenQuadPipelineFactory.resolveGpuSamplerPrimary();
                              GpuTextureView depthTextureView = renderTarget2.getDepthTextureView();
                              GpuTextureView colorTextureView = textureTarget3.getColorTextureView();
                              GpuTextureView colorTextureView2 = textureTarget5.getColorTextureView();
                              if (handChamsStyle.isEnabled()) {
                                 CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                                 commandEncoder.clearColorAndDepthTextures(textureTarget5.getColorTexture(), CLEAR_COLOR_VEC, textureTarget5.getDepthTexture(), 1.0);
                                 commandEncoder.clearColorTexture(textureTarget6.getColorTexture(), CLEAR_COLOR_VEC);
                                 ScreenQuadPipelineFactory.valueWithDefaults(
                                    "Nebula hand chams coarse seed", colorTextureView, RENDER_PIPELINE, null, ((kotlin.jvm.functions.Function1) renderPass -> HandChamsRenderer.resolveDepthSampler(depthTextureView, gpuSampler, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null
                                 );
                                 colorTextureView = INSTANCE.resolveGpuTextureView(textureTarget3, textureTarget4, (amount2 + (float)8) / (float)4, PRIMARY_RENDER_PIPELINE, null);
                                 final com.mojang.blaze3d.textures.GpuTextureView captured1 = colorTextureView;
                                 ScreenQuadPipelineFactory.renderText(
                                    "Nebula hand chams near seed",
                                    colorTextureView2,
                                    SECONDARY_RENDER_PIPELINE,
                                    textureTarget5.getDepthTextureView(),
                                    ((kotlin.jvm.functions.Function1) renderPass -> HandChamsRenderer.resolveHandChams(gpuBuffer2, depthTextureView, gpuSampler, captured1, (com.mojang.blaze3d.systems.RenderPass) renderPass))
                                 );
                                 colorTextureView2 = INSTANCE.resolveGpuTextureView(textureTarget5, textureTarget6, amount3 + 6.0F, ALTERNATE_RENDER_PIPELINE, textureTarget5.getDepthTextureView());
                              }

                              final com.mojang.blaze3d.textures.GpuTextureView captured2 = colorTextureView2;
                              final com.mojang.blaze3d.textures.GpuTextureView captured3 = colorTextureView;
                              ScreenQuadPipelineFactory.valueWithDefaults(
                                 "Nebula hand chams composite",
                                 renderTarget2.getColorTextureView(),
                                 (RenderPipeline)items.get(handChamsStyle.getPreset()),
                                 null,
                                 ((kotlin.jvm.functions.Function1) renderPass -> HandChamsRenderer.resolveHandChams(gpuBuffer2, textureTarget, gpuSampler, textureTarget2, depthTextureView, captured2, captured3, (com.mojang.blaze3d.systems.RenderPass) renderPass)),
                                 8,
                                 null
                              );
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static final Unit resolveFloodStep(GpuBufferSlice gpuBufferSlice, GpuTextureView gpuTextureView, GpuSampler gpuSampler, RenderPass renderPass) {
      renderPass.setUniform("FloodStep", gpuBufferSlice);
      renderPass.bindTexture("FieldSampler", gpuTextureView, gpuSampler);
      return Unit.INSTANCE;
   }

   public static final Unit resolveCELL(int idx, Builder builder) {
      builder.withShaderDefine("CELL", 4);
      builder.withShaderDefine("PRESET", idx);
      builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, 7));
      String[] strs = new String[]{"SceneSampler", "HandSampler", "DepthSampler", "FieldSampler", "CoarseSampler"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("HandChams")));
      return Unit.INSTANCE;
   }

   private void renderMatrix4f(Matrix4f matrix4f, int idx, int index) {
      Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
      float amount = matrix4f.m11() * (float)index * 0.5F;
      float amount2 = (float)Math.toRadians((double)(camera.yRot() % 36000.0F));
      float amount3 = (float)Math.toRadians((double)camera.xRot());
      factor = (float)idx * 0.5F - amount2 * amount;
      primaryFactor = (float)index * 0.5F + amount3 * amount;
   }

   public static final Unit resolveCELL(Builder builder) {
      builder.withShaderDefine("CELL", 4);
      builder.withColorTargetState(COLOR_TARGET_STATE);
      String[] strs = new String[]{"DepthSampler"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.valueWithDefaults(strs, null, 2, null));
      return Unit.INSTANCE;
   }

   public static final Unit resolveBuilder(Builder builder) {
      builder.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
      return Unit.INSTANCE;
   }

   private void renderTarget() {
      int idx = Math.max(16, RenderSystem.getDevice().getDeviceInfo().limits().minUniformOffsetAlignment());
      GpuBuffer gpuBuffer2 = ScreenQuadPipelineFactory.resolveGpuBuffer("Nebula hand chams flood steps", idx * 8);
      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
      byte sizeDp = 8;
      ArrayList list = new ArrayList(sizeDp);

      for (int i = 0; i < sizeDp; i++) {
         int index = i;
         GpuBufferSlice gpuBufferSlice = gpuBuffer2.slice((long)(i * idx), 16L);
         AutoCloseable autoCloseable = MemoryStack.stackPush();
         Throwable ex = null;

         try {
            MemoryStack memoryStack = (MemoryStack)autoCloseable;
            commandEncoder.writeToBuffer(gpuBufferSlice, Std140Builder.onStack(memoryStack, 16).putIVec4(1 << index, 0, 0, 0).get());
         } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
         } finally {
            AutoCloseableKt.closeFinally(autoCloseable, ex);
         }

         list.add(gpuBufferSlice);
      }

      primaryItems = list;
      primaryGpuBuffer = gpuBuffer2;
   }

   private void processMatrix4f(Matrix4f matrix4f, int idx, int index) {
      if (enabled) {
         Vector4f vector4f = new Vector4f(vectorF, 1.0F).mul(matrix4f);
         if (vector4f.w > 1.0E-4F) {
            factor = (vector4f.x / vector4f.w * 0.5F + 0.5F) * (float)idx;
            primaryFactor = (vector4f.y / vector4f.w * 0.5F + 0.5F) * (float)index;
         }
      }

      if (Float.isNaN(factor)) {
         factor = (float)idx * 0.5F;
         primaryFactor = (float)index * 0.5F;
      }
   }

   private void processTarget(HandChamsStyle handChamsStyle) {
      double distance2 = clientClass.getDistance();
      distance = (distance + distance2 * (double)handChamsStyle.getSpeed()) % 3600.0;
      primaryDistance = (primaryDistance + distance2 * (double)handChamsStyle.getColorFlow()) % 3600.0;
   }

   private GpuTextureView resolveGpuTextureView(TextureTarget textureTarget, TextureTarget textureTarget2, float floatVal, RenderPipeline renderPipeline, GpuTextureView gpuTextureView) {
      GpuSampler gpuSampler = ScreenQuadPipelineFactory.resolveGpuSamplerPrimary();
      TextureTarget textureTarget3 = textureTarget;
      TextureTarget textureTarget4 = textureTarget2;
      int idx = this.computeCount(floatVal);
      boolean flag = true;

      while (idx >= 1) {
         GpuTextureView colorTextureView = textureTarget3.getColorTextureView();
         GpuBufferSlice gpuBufferSlice = (GpuBufferSlice)primaryItems.get(Integer.numberOfTrailingZeros(idx));
         ScreenQuadPipelineFactory.renderText(
            "Nebula hand chams flood", textureTarget4.getColorTextureView(), renderPipeline, gpuTextureView, ((kotlin.jvm.functions.Function1) renderPass -> HandChamsRenderer.resolveFloodStep(gpuBufferSlice, colorTextureView, gpuSampler, (com.mojang.blaze3d.systems.RenderPass) renderPass))
         );
         TextureTarget textureTarget5 = textureTarget3;
         textureTarget3 = textureTarget4;
         textureTarget4 = textureTarget5;
         if (idx > 1) {
            idx /= 2;
         } else if (flag) {
            flag = false;
         } else {
            idx = 0;
         }
      }

      return textureTarget3.getColorTextureView();
   }

   private void processCount(int idx, int offset) {
      int index = (idx + 4 - 1) / 4;
      int index2 = (offset + 4 - 1) / 4;
      renderTarget = ScreenQuadPipelineFactory.valueWithDefaults(renderTarget, "Nebula Hand Chams Scene", idx, offset, GpuFormat.RGBA8_UNORM, false, 16, null);
      primaryRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(primaryRenderTarget, "Nebula Hand Chams Hand", idx, offset, GpuFormat.RGBA8_UNORM, false, 16, null);
      secondaryRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(secondaryRenderTarget, "Nebula Hand Chams Coarse A", index, index2, GpuFormat.RG16_FLOAT, false, 16, null);
      alternateRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(alternateRenderTarget, "Nebula Hand Chams Coarse B", index, index2, GpuFormat.RG16_FLOAT, false, 16, null);
      fallbackRenderTarget = ScreenQuadPipelineFactory.createRenderTarget(fallbackRenderTarget, "Nebula Hand Chams Near A", idx, offset, GpuFormat.RG16_FLOAT, true);
      extendedRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(extendedRenderTarget, "Nebula Hand Chams Near B", idx, offset, GpuFormat.RG16_FLOAT, false, 16, null);
      if (gpuBuffer == null) {
         gpuBuffer = ScreenQuadPipelineFactory.resolveGpuBuffer("Nebula hand chams parameters", 176);
      }

      if (primaryGpuBuffer == null) {
         this.renderTarget();
      }
   }

   static {
      byte byteVal = 3;
      ArrayList list = new ArrayList(byteVal);

      for (int i = 0; i < byteVal; i++) {
         final int captured4 = i;
         list.add(
            ScreenQuadPipelineFactory.valueWithDefaults(
               "hand_chams_composite_" + i, "hand_chams/composite", null, ((kotlin.jvm.functions.Function1) builder -> HandChamsRenderer.resolveCELL(captured4, (com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null
            )
         );
      }

      items = list;
      clientClass = new FrameDeltaClock(0.0, 1, null);
      primaryItems = CollectionsKt.emptyList();
      vectorF = new Vector3f();
      factor = Float.NaN;
      primaryFactor = Float.NaN;
   }

   public static final Unit resolveBuilderPrimary(Builder builder) {
      return Unit.INSTANCE;
   }

   public static final Unit resolveDepthSampler(GpuTextureView gpuTextureView, GpuSampler gpuSampler, RenderPass renderPass) {
      renderPass.bindTexture("DepthSampler", gpuTextureView, gpuSampler);
      return Unit.INSTANCE;
   }

   public static final Unit resolveHandChams(
      GpuBuffer gpuBuffer2, TextureTarget textureTarget, GpuSampler gpuSampler, TextureTarget textureTarget2, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTextureView gpuTextureView3, RenderPass renderPass
   ) {
      renderPass.setUniform("HandChams", gpuBuffer2.slice());
      renderPass.bindTexture("SceneSampler", textureTarget.getColorTextureView(), gpuSampler);
      renderPass.bindTexture("HandSampler", textureTarget2.getColorTextureView(), gpuSampler);
      renderPass.bindTexture("DepthSampler", gpuTextureView, gpuSampler);
      renderPass.bindTexture("FieldSampler", gpuTextureView2, gpuSampler);
      renderPass.bindTexture("CoarseSampler", gpuTextureView3, gpuSampler);
      return Unit.INSTANCE;
   }

   public static final Unit resolveCELLPrimary(Builder builder) {
      builder.withShaderDefine("CELL", 4);
      builder.withShaderDefine("NEAR_MARGIN", 6.0F);
      builder.withColorTargetState(COLOR_TARGET_STATE);
      builder.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN, true));
      String[] strs = new String[]{"DepthSampler", "CoarseSampler"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("HandChams")));
      return Unit.INSTANCE;
   }
}
