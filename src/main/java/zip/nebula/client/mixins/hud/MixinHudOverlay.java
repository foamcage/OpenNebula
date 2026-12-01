package zip.nebula.client.mixins.hud;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.visuals.camera.CameraPerspectiveFeature;
import zip.nebula.client.feature.visuals.hud.CrosshairIndicatorFeature;
import zip.nebula.client.feature.visuals.hud.CustomScoreboardFeature;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;

@Mixin({Hud.class})
public class MixinHudOverlay {
   @WrapOperation(
      method = {"extractCrosshair"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"
      )}
   )
   private boolean isCameraType(CameraType cameraType, Operation operation) {
      return (Boolean)operation.call(cameraType) || CameraPerspectiveFeature.INSTANCE.isReadyPrimary();
   }

   @WrapOperation(
      method = {"extractCrosshair"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
         ordinal = 0
      )}
   )
   private void processGuiGraphics(GuiGraphicsExtractor graphics, RenderPipeline renderPipeline, Identifier identifier, int idx, int offset, int step, int cursor, Operation operation) {
      operation.call(graphics, renderPipeline, identifier, idx, offset, step, cursor);
      Integer index = CrosshairIndicatorFeature.getIndex();
      if (index != null) {
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, idx, offset, step, cursor, index);
      }
   }

   @WrapOperation(
      method = {"extractItemHotbar"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
      )}
   )
   private void processGuiGraphicsPrimary(GuiGraphicsExtractor graphics, RenderPipeline renderPipeline, Identifier identifier, int idx, int index, int offset, int step, Operation operation) {
      if (!CustomInventoryFeature.matchesGuiGraphicsExtractor(graphics, identifier)) {
         operation.call(graphics, renderPipeline, identifier, idx, index, offset, step);
      }
   }

   @WrapOperation(
      method = {"extractItemHotbar"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V"
      )}
   )
   private void processHud(Hud hud, GuiGraphicsExtractor graphics, int idx, int index, DeltaTracker deltaTracker, Player player, ItemStack stack, int offset, Operation operation) {
      operation.call(hud, graphics, idx, index - CustomInventoryFeature.getCount(), deltaTracker, player, stack, offset);
   }

   @Inject(
      method = {"extractScoreboardSidebar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopGuiGraphics(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
      if (CustomScoreboardFeature.INSTANCE.isReadySecondary()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
         shift = Shift.AFTER
      )}
   )
   private void processGuiGraphics(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
      HudOverlayRenderer.renderHudOverlay(graphics);
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("TAIL")}
   )
   private void processGuiGraphicsPrimary(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
      HudOverlayRenderer.renderWhenHudHidden(graphics);
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("TAIL")}
   )
   private void processNebula(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
      ProfilerFiller profilerFiller = Profiler.get();
      profilerFiller.push("nebula-2d");
      graphics.pose().pushMatrix();

      try {
         new Render2DEvent(graphics, graphics.guiWidth(), graphics.guiHeight(), deltaTracker.getGameTimeDeltaPartialTick(true)).postEvent();
      } finally {
         graphics.pose().popMatrix();
         graphics.nextStratum();
         profilerFiller.pop();
      }
   }

   @Inject(
      method = {"setTitle"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopDisplayComponent(Component component, CallbackInfo callbackInfo) {
      if (component != null && new OverlayTitleEvent.Title(component).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"setSubtitle"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopDisplayComponentPrimary(Component component, CallbackInfo callbackInfo) {
      if (component != null && new OverlayTitleEvent.SubTitle(component).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"setOverlayMessage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopDisplayComponent(Component component, boolean flag, CallbackInfo callbackInfo) {
      if (component != null && new OverlayTitleEvent.ActionBarTitle(component, flag).postEvent()) {
         callbackInfo.cancel();
      }
   }
}
