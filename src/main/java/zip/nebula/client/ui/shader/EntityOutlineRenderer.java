package zip.nebula.client.ui.shader;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.LeashState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Group;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import zip.nebula.client.feature.visuals.overlay.EntityOutlineCollector;
import zip.nebula.client.mixins.duck.EntityOutlineStateAccess;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.render.world.InterceptingNodeCollector;
import zip.nebula.client.ui.render.world.OutlineSubmitScope;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.render.WorldRender3D;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
public final class EntityOutlineRenderer {
   public static final EntityOutlineRenderer INSTANCE = new EntityOutlineRenderer();
   public static final RenderPipeline RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults(
      "entity_outline_merge", "entity_outline/merge", null, ((kotlin.jvm.functions.Function1) builder -> EntityOutlineRenderer.resolveBuilder((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null
   );
   public static final RenderPipeline PRIMARY_RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults(
      "entity_outline_horizontal", "entity_outline/horizontal", null, ((kotlin.jvm.functions.Function1) builder -> EntityOutlineRenderer.resolveLabelSampler((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null
   );
   public static final RenderPipeline SECONDARY_RENDER_PIPELINE = ScreenQuadPipelineFactory.valueWithDefaults(
      "entity_outline_composite", "entity_outline/composite", null, ((kotlin.jvm.functions.Function1) builder -> EntityOutlineRenderer.resolveLabelSamplerPrimary((com.mojang.blaze3d.pipeline.RenderPipeline.Builder) builder)), 4, null
   );
   public static final LinkedHashMap orderedMap = new LinkedHashMap();
   public static final EntityOutlineRenderer.VisualStyle[] nestedStateArray = new EntityOutlineRenderer.VisualStyle[256];
   public static EntityOutlineCollector outlineGroup;
   public static zip.nebula.client.ui.render.world.EntityOutlineRenderer clientClass;
   public static zip.nebula.client.ui.render.world.EntityOutlineRenderer primaryClientClass;
   public static boolean enabled;
   public static boolean primaryEnabled;
   public static TextureTarget renderTarget;
   public static TextureTarget primaryRenderTarget;
   public static TextureTarget secondaryRenderTarget;
   public static TextureTarget alternateRenderTarget;
   public static GpuBuffer gpuBuffer;
   public static GpuTextureView gpuTextureView;
   public static boolean secondaryEnabled;

   private void resetState() {
      orderedMap.clear();
      KotlinReflectBridge.ArraysKt_fill$default(nestedStateArray, null, 0, 0, 6, null);
   }

   private void processGpuBuffer(GpuBuffer gpuBuffer2, int idx, int index) {
      Iterator it = orderedMap.keySet().iterator();
      Float amount;
      if (!it.hasNext()) {
         amount = null;
      } else {
         EntityOutlineRenderer.VisualStyle visualStyle = (EntityOutlineRenderer.VisualStyle)it.next();
         float amount2 = INSTANCE.resolveFactorPrimary(visualStyle.getEffect());

         while (it.hasNext()) {
            EntityOutlineRenderer.VisualStyle visualStyle2 = (EntityOutlineRenderer.VisualStyle)it.next();
            float amount3 = INSTANCE.resolveFactorPrimary(visualStyle2.getEffect());
            amount2 = Math.max(amount2, amount3);
         }

         amount = amount2;
      }

      float amount4 = amount != null ? amount : 0.0F;
      Iterator it2 = orderedMap.keySet().iterator();
      if (!it2.hasNext()) {
         amount = null;
      } else {
         EntityOutlineRenderer.VisualStyle visualStyle3 = (EntityOutlineRenderer.VisualStyle)it2.next();
         float amount5 = INSTANCE.resolveFactor(visualStyle3.getEffect());

         while (it2.hasNext()) {
            EntityOutlineRenderer.VisualStyle visualStyle4 = (EntityOutlineRenderer.VisualStyle)it2.next();
            float amount6 = INSTANCE.resolveFactor(visualStyle4.getEffect());
            amount5 = Math.max(amount5, amount6);
         }

         amount = amount5;
      }

      float amount7 = amount != null ? amount : 0.0F;
      GpuBuffer gpuBuffer3 = gpuBuffer2;
      short mask = 8208;
      AutoCloseable autoCloseable = MemoryStack.stackPush();
      Throwable ex = null;

      try {
         MemoryStack memoryStack = (MemoryStack)autoCloseable;
         Std140Builder std140Builder = Std140Builder.onStack(memoryStack, mask);
         Std140Builder std140Builder2 = std140Builder;
         std140Builder.putVec4(1.0F / (float)idx, 1.0F / (float)index, amount4, amount7);

         for (int i = 0; i < 256; i++) {
            EntityOutlineRenderer.VisualStyle visualStyle5 = nestedStateArray[i];
            if (visualStyle5 == null) {
               std140Builder2.putVec4(0.0F, 0.0F, 0.0F, 0.0F);
            } else {
               ScreenQuadPipelineFactory.resolveStd140Builder(std140Builder2, visualStyle5.getColor(), (float)(visualStyle5.getColor() >>> 24) / 255.0F);
            }
         }

         for (int j = 0; j < 256; j++) {
            EntityOutlineEffect entityOutlineEffect = nestedStateArray[j] != null ? nestedStateArray[j].getEffect() : null;
            switch ((Object) (entityOutlineEffect)) {
               case null -> {
      std140Builder2.putVec4(0.0F, 0.0F, 0.0F, 0.0F);
               }
               case zip.nebula.client.ui.render.world.EntityOutlineEffect.Stroke _ -> {
      std140Builder2.putVec4(0.0F, ((EntityOutlineEffect.Stroke)entityOutlineEffect).getOuterThickness(), ((EntityOutlineEffect.Stroke)entityOutlineEffect).getInnerThickness(), 0.0F);
               }
               case zip.nebula.client.ui.render.world.EntityOutlineEffect.Glow _ -> {
      std140Builder2.putVec4(
                     1.0F,
                     ((EntityOutlineEffect.Glow)entityOutlineEffect).getRadius(),
                     ((EntityOutlineEffect.Glow)entityOutlineEffect).getIntensity(),
                     ((EntityOutlineEffect.Glow)entityOutlineEffect).getFalloff()
                  );
               }
               default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
         }

         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer3.slice(), std140Builder.get());
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         AutoCloseableKt.closeFinally(autoCloseable, ex);
      }
   }

   private int resolveCount(EntityOutlineStyle entityOutlineStyle) {
      EntityOutlineRenderer.VisualStyle visualStyle = new EntityOutlineRenderer.VisualStyle(entityOutlineStyle.getColor(), entityOutlineStyle.getEffect());
      Map map = orderedMap;
      Object obj = map.get(visualStyle);
      Object item;
      if (obj == null) {
         if (orderedMap.size() >= 255) {
            String str = "Entity outline renderer supports at most 255 distinct visual styles per frame";
            throw new IllegalStateException(str.toString());
         }

         int idx = orderedMap.size() + 1;
         nestedStateArray[idx] = visualStyle;
         Integer intVal = idx;
         map.put(visualStyle, intVal);
         item = intVal;
      } else {
         item = obj;
      }

      return ((Number)item).intValue();
   }

   public static final Unit resolveDepthTestedLabelSampler(TextureTarget textureTarget, TextureTarget textureTarget2, RenderPass renderPass) {
      GpuSampler gpuSampler = ScreenQuadPipelineFactory.resolveGpuSamplerPrimary();
      renderPass.bindTexture("DepthTestedLabelSampler", textureTarget.getColorTextureView(), gpuSampler);
      renderPass.bindTexture("DepthTestedDepthSampler", textureTarget.getDepthTextureView(), gpuSampler);
      renderPass.bindTexture("ThroughWallsLabelSampler", textureTarget2.getColorTextureView(), gpuSampler);
      renderPass.bindTexture("ThroughWallsDepthSampler", textureTarget2.getDepthTextureView(), gpuSampler);
      return Unit.INSTANCE;
   }

   private void processTarget() {
      if (enabled) {
         if (clientClass != null) {
            clientClass.endFrame();
         }
      }

      if (primaryEnabled) {
         if (primaryClientClass != null) {
            primaryClientClass.endFrame();
         }
      }

      enabled = false;
      primaryEnabled = false;
      this.resetState();
   }

   public static final Unit resolveOutlineGroup(EntityOutlineCollector entityOutlineCollector) {
      outlineGroup = entityOutlineCollector;
      return Unit.INSTANCE;
   }

   private void renderTarget(zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer, TextureTarget textureTarget) {
      GpuTextureView outputColorTextureOverride = RenderSystem.outputColorTextureOverride;
      GpuTextureView outputDepthTextureOverride = RenderSystem.outputDepthTextureOverride;
      RenderSystem.outputColorTextureOverride = textureTarget.getColorTextureView();
      RenderSystem.outputDepthTextureOverride = textureTarget.getDepthTextureView();

      try {
         entityOutlineRenderer.beginFrame();
      } finally {
         RenderSystem.outputColorTextureOverride = outputColorTextureOverride;
         RenderSystem.outputDepthTextureOverride = outputDepthTextureOverride;
      }
   }

   public static final Unit resolveLabelSampler(Builder builder) {
      String[] strs = new String[]{"LabelSampler"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("OutlineStyles")));
      return Unit.INSTANCE;
   }

   private void processNebulaEntity(TextureTarget textureTarget, TextureTarget textureTarget2, TextureTarget textureTarget3) {
      ScreenQuadPipelineFactory.valueWithDefaults(
         "Nebula entity outline label merge", textureTarget3.getColorTextureView(), RENDER_PIPELINE, null, ((kotlin.jvm.functions.Function1) renderPass -> EntityOutlineRenderer.resolveDepthTestedLabelSampler(textureTarget, textureTarget2, (com.mojang.blaze3d.systems.RenderPass) renderPass)), 8, null
      );
   }

   private void logGpuTextureView(GpuTextureView gpuTextureView2, TextureTarget textureTarget, GpuBuffer gpuBuffer2) {
      ScreenQuadPipelineFactory.valueWithDefaults(
         "Nebula entity outline horizontal morphology",
         textureTarget.getColorTextureView(),
         PRIMARY_RENDER_PIPELINE,
         null,
         ((kotlin.jvm.functions.Function1) renderPass -> EntityOutlineRenderer.resolveOutlineStyles(gpuBuffer2, gpuTextureView2, (com.mojang.blaze3d.systems.RenderPass) renderPass)),
         8,
         null
      );
   }

   public static final Unit resolveOutlineGroupPrimary(EntityOutlineCollector entityOutlineCollector) {
      outlineGroup = entityOutlineCollector;
      return Unit.INSTANCE;
   }

   public static final Unit resolveOutlineStyles(GpuBuffer gpuBuffer2, GpuTextureView gpuTextureView2, RenderPass renderPass) {
      renderPass.setUniform("OutlineStyles", gpuBuffer2.slice());
      renderPass.bindTexture("LabelSampler", gpuTextureView2, ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
      return Unit.INSTANCE;
   }

   @JvmStatic
   public static final void processRenderTarget(RenderTarget renderTarget2) {
      if (secondaryEnabled) {
         secondaryEnabled = false;
         if (gpuTextureView != null) {
            GpuTextureView gpuTextureView2 = gpuTextureView;
            gpuTextureView = null;
            if (alternateRenderTarget != null) {
               TextureTarget textureTarget = alternateRenderTarget;
               if (gpuBuffer != null) {
                  GpuBuffer gpuBuffer2 = gpuBuffer;
                  INSTANCE.logGpuTextureView(gpuTextureView2, textureTarget, renderTarget2, gpuBuffer2);
               }
            }
         }
      }
   }

   @JvmStatic
   public static final OutlineSubmitScope resolveEntityRenderState(EntityRenderState entityRenderState, SubmitNodeCollector submitNodeCollector) {
      EntityOutlineStyle nebulaEntityOutline = ((EntityOutlineStateAccess)entityRenderState).getNebulaEntityOutline();
      EntityOutlineCollector entityOutlineCollector = outlineGroup;
      if (nebulaEntityOutline != null && nebulaEntityOutline.getColor() >>> 24 != 0 && INSTANCE.isState(nebulaEntityOutline.getEffect())) {
         int idx = INSTANCE.resolveCount(nebulaEntityOutline);
         zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer;
         if (nebulaEntityOutline.isIgnoreDepth()) {
            primaryEnabled = true;
            entityOutlineRenderer = primaryClientClass;
            if (primaryClientClass == null) {
               zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer2 = new zip.nebula.client.ui.render.world.EntityOutlineRenderer();
               primaryClientClass = entityOutlineRenderer2;
               entityOutlineRenderer = entityOutlineRenderer2;
            }
         } else {
            enabled = true;
            entityOutlineRenderer = clientClass;
            if (clientClass == null) {
               zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer3 = new zip.nebula.client.ui.render.world.EntityOutlineRenderer();
               clientClass = entityOutlineRenderer3;
               entityOutlineRenderer = entityOutlineRenderer3;
            }
         }

         zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer4 = entityOutlineRenderer;
         EntityOutlineCollector entityOutlineCollector2 = entityOutlineRenderer4.createCollector(idx);
         outlineGroup = nebulaEntityOutline.isOutlineInvisibleModel() ? entityOutlineCollector2 : null;
         return new OutlineSubmitScope(new EntityOutlineRenderer.OutlineSubmitNodeCollector(submitNodeCollector, entityOutlineCollector2), ((kotlin.jvm.functions.Function0) () -> EntityOutlineRenderer.resolveOutlineGroup(entityOutlineCollector)));
      } else {
         outlineGroup = null;
         return new OutlineSubmitScope(submitNodeCollector, ((kotlin.jvm.functions.Function0) () -> EntityOutlineRenderer.resolveOutlineGroupPrimary(entityOutlineCollector)));
      }
   }

   @JvmStatic
   public static final void processEntityRenderState(EntityRenderState entityRenderState) {
      ((EntityOutlineStateAccess)entityRenderState).setNebulaEntityOutline(null);
   }

   @JvmStatic
   public static final void processModel(Model model, Object obj, PoseStack poseStack, RenderType renderType, int idx, int index) {
      if (outlineGroup != null) {
         outlineGroup.submitModel(model, obj, poseStack, renderType, idx, index, -1, null);
      }
   }

   @JvmStatic
   public static final void resetStatePrimary() {
      secondaryEnabled = false;
      gpuTextureView = null;
      outlineGroup = null;
      if (clientClass != null) {
         clientClass.close();
      }

      if (primaryClientClass != null) {
         primaryClientClass.close();
      }

      clientClass = null;
      primaryClientClass = null;
      INSTANCE.resetState();
      if (renderTarget != null) {
         renderTarget.destroyBuffers();
      }

      if (primaryRenderTarget != null) {
         primaryRenderTarget.destroyBuffers();
      }

      if (secondaryRenderTarget != null) {
         secondaryRenderTarget.destroyBuffers();
      }

      if (alternateRenderTarget != null) {
         alternateRenderTarget.destroyBuffers();
      }

      if (gpuBuffer != null) {
         gpuBuffer.close();
      }

      renderTarget = null;
      primaryRenderTarget = null;
      secondaryRenderTarget = null;
      alternateRenderTarget = null;
      gpuBuffer = null;
   }

   public static final Unit resolveLabelSamplerPrimary(Builder builder) {
      String[] strs = new String[]{"LabelSampler", "HorizontalSampler"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.resolveBindGroupLayout(strs, CollectionsKt.listOf("OutlineStyles")));
      builder.withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), GpuFormat.RGBA8_UNORM, 7));
      return Unit.INSTANCE;
   }

   @JvmStatic
   public static final void processEntityRenderState(EntityRenderState entityRenderState, EntityOutlineStyle entityOutlineStyle) {
      EntityOutlineEffect effect = entityOutlineStyle.getEffect();

      EntityOutlineEffect entityOutlineEffect = switch ((Object) (effect)) {
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Stroke _ -> (EntityOutlineEffect)((EntityOutlineEffect.Stroke)effect)
         .copy(
            RangesKt.coerceIn(((EntityOutlineEffect.Stroke)effect).getOuterThickness(), 0.0F, 5.0F),
            RangesKt.coerceIn(((EntityOutlineEffect.Stroke)effect).getInnerThickness(), 0.0F, 5.0F)
         );
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Glow _ -> (EntityOutlineEffect)((EntityOutlineEffect.Glow)effect)
         .copy(
            RangesKt.coerceIn(((EntityOutlineEffect.Glow)effect).getRadius(), 0.0F, 16.0F),
            RangesKt.coerceIn(((EntityOutlineEffect.Glow)effect).getIntensity(), 0.0F, 4.0F),
            RangesKt.coerceIn(((EntityOutlineEffect.Glow)effect).getFalloff(), 0.1F, 8.0F)
         );
         case null, default -> throw new NoWhenBranchMatchedException();
      };
      ((EntityOutlineStateAccess)entityRenderState).setNebulaEntityOutline(EntityOutlineStyle.copyWithDefaults(entityOutlineStyle, 0, entityOutlineEffect, false, false, 13, null));
   }

   private float resolveFactor(EntityOutlineEffect entityOutlineEffect) {
      return switch ((Object) (entityOutlineEffect)) {
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Stroke _ -> ((EntityOutlineEffect.Stroke)entityOutlineEffect).getInnerThickness();
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Glow _ -> 0.0F;
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final Unit resolveBuilder(Builder builder) {
      builder.withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.R8_UNORM, 1));
      String[] strs = new String[]{"DepthTestedLabelSampler", "DepthTestedDepthSampler", "ThroughWallsLabelSampler", "ThroughWallsDepthSampler"};
      builder.withBindGroupLayout(ScreenQuadPipelineFactory.valueWithDefaults(strs, null, 2, null));
      return Unit.INSTANCE;
   }

   private void logGpuTextureView(GpuTextureView gpuTextureView2, TextureTarget textureTarget, RenderTarget renderTarget2, GpuBuffer gpuBuffer2) {
      ScreenQuadPipelineFactory.valueWithDefaults(
         "Nebula entity outline morphology composite",
         renderTarget2.getColorTextureView(),
         SECONDARY_RENDER_PIPELINE,
         null,
         ((kotlin.jvm.functions.Function1) renderPass -> EntityOutlineRenderer.resolveOutlineStyles(gpuBuffer2, gpuTextureView2, textureTarget, (com.mojang.blaze3d.systems.RenderPass) renderPass)),
         8,
         null
      );
   }

   @JvmStatic
   public static final void processRenderTargetPrimary(RenderTarget renderTarget2) {
      secondaryEnabled = false;
      gpuTextureView = null;
      zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer = clientClass;
      zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer2 = enabled ? entityOutlineRenderer : null;
      zip.nebula.client.ui.render.world.EntityOutlineRenderer entityOutlineRenderer3 = primaryClientClass;
      entityOutlineRenderer = primaryEnabled ? entityOutlineRenderer3 : null;
      if (entityOutlineRenderer2 != null || entityOutlineRenderer != null) {
         INSTANCE.processNebulaDepth(renderTarget2.width, renderTarget2.height);
         if (renderTarget != null) {
            TextureTarget textureTarget = renderTarget;
            if (primaryRenderTarget != null) {
               TextureTarget textureTarget2 = primaryRenderTarget;
               if (secondaryRenderTarget != null) {
                  TextureTarget textureTarget3 = secondaryRenderTarget;
                  if (alternateRenderTarget != null) {
                     TextureTarget textureTarget4 = alternateRenderTarget;
                     if (gpuBuffer != null) {
                        GpuBuffer gpuBuffer2 = gpuBuffer;
                        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

                        try {
                           if (entityOutlineRenderer2 != null) {
                              commandEncoder.clearColorTexture(textureTarget.getColorTexture(), new Vector4f(0.0F));
                              textureTarget.copyDepthFrom(renderTarget2);
                              INSTANCE.renderTarget(entityOutlineRenderer2, textureTarget);
                           }

                           if (entityOutlineRenderer != null) {
                              commandEncoder.clearColorTexture(textureTarget2.getColorTexture(), new Vector4f(0.0F));
                              commandEncoder.clearDepthTexture(textureTarget2.getDepthTexture(), 0.0);
                              INSTANCE.renderTarget(entityOutlineRenderer, textureTarget2);
                           }

                           GpuTextureView gpuTextureView2;
                           if (entityOutlineRenderer2 != null && entityOutlineRenderer != null) {
                              INSTANCE.processNebulaEntity(textureTarget, textureTarget2, textureTarget3);
                              gpuTextureView2 = textureTarget3.getColorTextureView();
                           } else {
                              gpuTextureView2 = entityOutlineRenderer2 != null ? textureTarget.getColorTextureView() : textureTarget2.getColorTextureView();
                           }

                           GpuTextureView gpuTextureView3 = gpuTextureView2;
                           INSTANCE.processGpuBuffer(gpuBuffer2, renderTarget2.width, renderTarget2.height);
                           INSTANCE.logGpuTextureView(gpuTextureView3, textureTarget4, gpuBuffer2);
                           gpuTextureView = gpuTextureView3;
                           secondaryEnabled = true;
                        } finally {
                           INSTANCE.processTarget();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void processNebulaDepth(int idx, int index) {
      renderTarget = ScreenQuadPipelineFactory.createRenderTarget(renderTarget, "Nebula Depth-Tested Entity Labels", idx, index, GpuFormat.R8_UNORM, true);
      primaryRenderTarget = ScreenQuadPipelineFactory.createRenderTarget(primaryRenderTarget, "Nebula Through-Walls Entity Labels", idx, index, GpuFormat.R8_UNORM, true);
      secondaryRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(secondaryRenderTarget, "Nebula Merged Entity Labels", idx, index, GpuFormat.R8_UNORM, false, 16, null);
      alternateRenderTarget = ScreenQuadPipelineFactory.valueWithDefaults(
         alternateRenderTarget, "Nebula Entity Outline Horizontal", idx, index, GpuFormat.RGBA8_UNORM, false, 16, null
      );
      if (gpuBuffer == null) {
         gpuBuffer = ScreenQuadPipelineFactory.resolveGpuBuffer("Nebula entity outline styles", 8208);
      }
   }

   private boolean isState(EntityOutlineEffect entityOutlineEffect) {
      return switch ((Object) (entityOutlineEffect)) {
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Stroke _ -> ((EntityOutlineEffect.Stroke)entityOutlineEffect).getOuterThickness() > 0.0F || ((EntityOutlineEffect.Stroke)entityOutlineEffect).getInnerThickness() > 0.0F;
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Glow _ -> ((EntityOutlineEffect.Glow)entityOutlineEffect).getRadius() > 0.0F && ((EntityOutlineEffect.Glow)entityOutlineEffect).getIntensity() > 0.0F;
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   private float resolveFactorPrimary(EntityOutlineEffect entityOutlineEffect) {
      return switch ((Object) (entityOutlineEffect)) {
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Stroke _ -> ((EntityOutlineEffect.Stroke)entityOutlineEffect).getOuterThickness();
         case zip.nebula.client.ui.render.world.EntityOutlineEffect.Glow _ -> ((EntityOutlineEffect.Glow)entityOutlineEffect).getRadius();
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final Unit resolveOutlineStyles(GpuBuffer gpuBuffer2, GpuTextureView gpuTextureView2, TextureTarget textureTarget, RenderPass renderPass) {
      renderPass.setUniform("OutlineStyles", gpuBuffer2.slice());
      renderPass.bindTexture("LabelSampler", gpuTextureView2, ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
      renderPass.bindTexture("HorizontalSampler", textureTarget.getColorTextureView(), ScreenQuadPipelineFactory.resolveGpuSamplerPrimary());
      return Unit.INSTANCE;
   }

   public static final class VisualStyle {
      public final int color;
      public final EntityOutlineEffect effect;

      public final int getColor() {
         return this.color;
      }

      public VisualStyle(int color2, EntityOutlineEffect effect2) {
         this.color = color2;
         this.effect = effect2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EntityOutlineRenderer.VisualStyle)) {
            return false;
         } else {
            EntityOutlineRenderer.VisualStyle visualStyle = (EntityOutlineRenderer.VisualStyle)other;
            return !(this.color != visualStyle.color) && (Objects.equals(this.effect, visualStyle.effect));
         }
      }

      @Override
      public String toString() {
         return "VisualStyle(color=" + this.color + ", effect=" + this.effect + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.color);
         return idx * 31 + this.effect.hashCode();
      }

      public final EntityOutlineEffect getEffect() {
         return this.effect;
      }
   }

   public final static class OutlineSubmitNodeCollector implements SubmitNodeCollector, OrderedSubmitNodeCollector {
      public final InterceptingNodeCollector outlineCollector;
      public final SubmitNodeCollector submitNodeCollector;
      public final EntityOutlineCollector outlineGroup;

      public OutlineSubmitNodeCollector(SubmitNodeCollector submitNodeCollector2, EntityOutlineCollector outlineGroup2) {
         this.outlineCollector = new InterceptingNodeCollector(submitNodeCollector2, outlineGroup2);
         this.submitNodeCollector = submitNodeCollector2;
         this.outlineGroup = outlineGroup2;
      }

      @Override
      public OrderedSubmitNodeCollector order(int idx) {
         return new InterceptingNodeCollector(this.submitNodeCollector.order(idx), this.outlineGroup);
      }

      @Override
      public void submitShadow(PoseStack poseStack, float floatVal, List list) {
         this.outlineCollector.submitShadow(poseStack, floatVal, list);
      }

      @Override
      public void submitNameTag(PoseStack poseStack, Vec3 vec, int idx, Component component, boolean flag, int index, CameraRenderState cameraRenderState) {
         this.outlineCollector.submitNameTag(poseStack, vec, idx, component, flag, index, cameraRenderState);
      }

      @Override
      public void submitText(
         PoseStack poseStack, float floatVal, float floatVal2, FormattedCharSequence formattedCharSequence, boolean flag, DisplayMode displayMode, int idx, int index, int offset, int step
      ) {
         this.outlineCollector.submitText(poseStack, floatVal, floatVal2, formattedCharSequence, flag, displayMode, idx, index, offset, step);
      }

      @Override
      public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
         this.outlineCollector.submitFlame(poseStack, entityRenderState, quaternionf);
      }

      @Override
      public void submitLeash(PoseStack poseStack, LeashState leashState) {
         this.outlineCollector.submitLeash(poseStack, leashState);
      }

      @Override
      public void submitModel(
         Model model, Object obj, PoseStack poseStack, RenderType renderType, int idx, int index, int offset, TextureAtlasSprite textureAtlasSprite, int step, CrumblingOverlay crumblingOverlay
      ) {
         this.outlineCollector.submitModel(model, obj, poseStack, renderType, idx, index, offset, textureAtlasSprite, step, crumblingOverlay);
      }

      @Override
      public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState, int idx) {
         this.outlineCollector.submitMovingBlock(poseStack, movingBlockRenderState, idx);
      }

      @Override
      public void submitBlockModel(PoseStack poseStack, RenderType renderType, List list, int[] idxs, int idx, int index, int offset) {
         this.outlineCollector.submitBlockModel(poseStack, renderType, list, idxs, idx, index, offset);
      }

      @Override
      public void submitBreakingBlockModel(PoseStack poseStack, List list, int idx) {
         this.outlineCollector.submitBreakingBlockModel(poseStack, list, idx);
      }

      @Override
      public void submitShapeOutline(PoseStack poseStack, VoxelShape voxelShape, RenderType renderType, int idx, float floatVal, boolean flag) {
         this.outlineCollector.submitShapeOutline(poseStack, voxelShape, renderType, idx, floatVal, flag);
      }

      @Override
      public void submitItem(PoseStack poseStack, ItemDisplayContext itemDisplayContext, int idx, int index, int offset, int[] idxs, List list, FoilType foilType) {
         this.outlineCollector.submitItem(poseStack, itemDisplayContext, idx, index, offset, idxs, list, foilType);
      }

      @Override
      public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
         this.outlineCollector.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
      }

      @Override
      public void submitQuadParticleGroup(QuadParticleRenderState quadParticleRenderState) {
         this.outlineCollector.submitQuadParticleGroup(quadParticleRenderState);
      }

      @Override
      public void submitGizmoPrimitives(Group group, CameraRenderState cameraRenderState, boolean flag) {
         this.outlineCollector.submitGizmoPrimitives(group, cameraRenderState, flag);
      }
   }
}
