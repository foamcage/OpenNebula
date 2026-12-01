package zip.nebula.client.mixins.gui;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.InventoryEvents.ContainerSlotRenderEvent;
import zip.nebula.client.event.InventoryEvents.ContainerTooltipEvent;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.InputEvents.ScreenMouseClickedEvent;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.search.HoveredSlotTracker;
import zip.nebula.client.feature.inventoryqol.search.InventorySearchFeature;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;

@Mixin({AbstractContainerScreen.class})
public class MixinAbstractContainerScreen {
   @Inject(
      method = {"keyPressed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processKeyEvent(KeyEvent keyEvent, CallbackInfoReturnable callbackInfoReturnable) {
      AbstractContainerScreen abstractContainerScreen = (AbstractContainerScreen)(Object)this;
      if (ContainerOverlayRegistry.handleKeyPressed(abstractContainerScreen, keyEvent)) {
         callbackInfoReturnable.setReturnValue(true);
      } else {
         if (new ContainerKeyEvent(abstractContainerScreen, keyEvent).postEvent()) {
            callbackInfoReturnable.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"extractSlot"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processGuiGraphics(GuiGraphicsExtractor graphics, Slot slot, int idx, int index, CallbackInfo callbackInfo) {
      AbstractContainerScreen abstractContainerScreen = (AbstractContainerScreen)(Object)this;
      ContainerComposeOverlay containerComposeOverlay = ContainerOverlayRegistry.findActiveOverlay(abstractContainerScreen);
      if ((containerComposeOverlay == null || !containerComposeOverlay.isContainerSlot(slot)) && !CustomInventoryFeature.matchesAbstractContainerScreen(abstractContainerScreen, slot)) {
         if (new ContainerSlotRenderEvent(abstractContainerScreen, slot).postEvent()) {
            callbackInfo.cancel();
         }
      } else {
         callbackInfo.cancel();
      }
   }

   @WrapWithCondition(
      method = {"extractSlot"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"
      )}
   )
   private boolean isGuiGraphics(GuiGraphicsExtractor graphics, int idx, int index, int offset, int step, int cursor) {
      return CustomInventoryFeature.computeInventoryOption((AbstractContainerScreen)(Object)this) == null;
   }

   @Inject(
      method = {"extractSlotHighlightBack", "extractSlotHighlightFront"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopGuiGraphics(GuiGraphicsExtractor graphics, CallbackInfo callbackInfo) {
      if (CustomInventoryFeature.computeInventoryOption((AbstractContainerScreen)(Object)this) != null) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"getHoveredSlot"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void processDistance(double doubleVal, double doubleVal2, CallbackInfoReturnable callbackInfoReturnable) {
      Slot returnValue = (Slot)callbackInfoReturnable.getReturnValue();
      if (returnValue != null) {
         ContainerComposeOverlay containerComposeOverlay = ContainerOverlayRegistry.findActiveOverlay((AbstractContainerScreen)(Object)this);
         if (containerComposeOverlay != null && containerComposeOverlay.isContainerSlot(returnValue)) {
            callbackInfoReturnable.setReturnValue(null);
         }
      }
   }

   @WrapWithCondition(
      method = {"extractLabels"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V",
         ordinal = 0
      )}
   )
   private boolean isGuiGraphics(GuiGraphicsExtractor graphics, Font font, Component component, int idx, int index, int offset, boolean flag) {
      AbstractContainerScreen abstractContainerScreen = (AbstractContainerScreen)(Object)this;
      return ContainerOverlayRegistry.findActiveOverlay(abstractContainerScreen) == null && CustomInventoryFeature.computeInventoryOption(abstractContainerScreen) == null;
   }

   @WrapWithCondition(
      method = {"extractLabels"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V",
         ordinal = 1
      )}
   )
   private boolean isGuiGraphicsPrimary(GuiGraphicsExtractor graphics, Font font, Component component, int idx, int index, int offset, boolean flag) {
      return CustomInventoryFeature.computeInventoryOption((AbstractContainerScreen)(Object)this) == null;
   }

   @Inject(
      method = {"extractCarriedItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processGuiGraphics(GuiGraphicsExtractor graphics, int idx, int index, CallbackInfo callbackInfo) {
      AbstractContainerScreen abstractContainerScreen = (AbstractContainerScreen)(Object)this;
      ContainerComposeOverlay containerComposeOverlay = ContainerOverlayRegistry.findActiveOverlay(abstractContainerScreen);
      if (containerComposeOverlay != null && containerComposeOverlay.shouldHideSlotItem(abstractContainerScreen.getMenu().getCarried())) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"extractSlots"},
      at = {@At("TAIL")}
   )
   private void processGuiGraphicsPrimary(GuiGraphicsExtractor graphics, int idx, int index, CallbackInfo callbackInfo) {
      CustomInventoryFeature.processAbstractContainerScreen((AbstractContainerScreen)(Object)this, graphics);
      InventorySearchFeature.processAbstractContainerScreen((AbstractContainerScreen)(Object)this, graphics);
   }

   @Inject(
      method = {"extractTooltip"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processGuiGraphicsSecondary(GuiGraphicsExtractor graphics, int idx, int index, CallbackInfo callbackInfo) {
      CustomInventoryFeature.processAbstractContainerScreen((AbstractContainerScreen)(Object)this, graphics, idx, index);
      if (new ContainerTooltipEvent((AbstractContainerScreen)(Object)this).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @WrapOperation(
      method = {"extractTooltip"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;)V"
      )}
   )
   private void processGuiGraphics(
      GuiGraphicsExtractor graphics, Font font, List list, Optional optional, int idx, int index, @Nullable Identifier identifier, Operation operation, @Local ItemStack stack
   ) {
      HoveredSlotTracker.INSTANCE.applyItemStack(stack, ((Runnable) () -> MixinAbstractContainerScreen.processOperation(operation, graphics, font, list, optional, idx, index, identifier)));
   }

   @Inject(
      method = {"extractContents"},
      at = {@At("TAIL")}
   )
   private void processGuiGraphicsAlt(GuiGraphicsExtractor graphics, int idx, int index, float floatVal, CallbackInfo callbackInfo) {
      ContainerOverlayRegistry.renderOverlays((AbstractContainerScreen)(Object)this, graphics);
      new RenderScreenEvent((Screen)(Object)this, graphics, idx, index, floatVal).postEvent();
   }

   @Inject(
      method = {"slotClicked"},
      at = {@At("HEAD")}
   )
   private void processSlot(Slot slot, int idx, int index, ContainerInput containerInput, CallbackInfo callbackInfo) {
      CustomInventoryFeature.processAbstractContainerScreenAlt((AbstractContainerScreen)(Object)this, slot, index, containerInput);
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processMouseButtonEvent(MouseButtonEvent mouseButtonEvent, boolean flag, CallbackInfoReturnable callbackInfoReturnable) {
      if (CustomInventoryFeature.matchesAbstractContainerScreenExtra((AbstractContainerScreen)(Object)this, mouseButtonEvent)) {
         callbackInfoReturnable.setReturnValue(true);
      } else if (ContainerOverlayRegistry.handleMouseClicked((AbstractContainerScreen)(Object)this, mouseButtonEvent)) {
         callbackInfoReturnable.setReturnValue(true);
      } else {
         if (new ScreenMouseClickedEvent((Screen)(Object)this, mouseButtonEvent, flag).postEvent()) {
            callbackInfoReturnable.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"mouseReleased"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processMouseButtonEvent(MouseButtonEvent mouseButtonEvent, CallbackInfoReturnable callbackInfoReturnable) {
      if (ContainerOverlayRegistry.handleMouseReleased((AbstractContainerScreen)(Object)this, mouseButtonEvent)) {
         callbackInfoReturnable.setReturnValue(true);
      }
   }

   @Inject(
      method = {"mouseDragged"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processMouseButtonEvent(MouseButtonEvent mouseButtonEvent, double doubleVal, double doubleVal2, CallbackInfoReturnable callbackInfoReturnable) {
      if (ContainerOverlayRegistry.handleMouseDragged((AbstractContainerScreen)(Object)this, mouseButtonEvent)) {
         callbackInfoReturnable.setReturnValue(true);
      }
   }

   @Inject(
      method = {"mouseScrolled"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processDistance(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, CallbackInfoReturnable callbackInfoReturnable) {
      if (ContainerOverlayRegistry.handleMouseScrolled((AbstractContainerScreen)(Object)this, doubleVal, doubleVal2, doubleVal3, doubleVal4)) {
         callbackInfoReturnable.setReturnValue(true);
      }
   }

   private static void processOperation(Operation operation, GuiGraphicsExtractor graphics, Font font, List list, Optional optional, int idx, int index, Identifier identifier) {
      operation.call(graphics, font, list, optional, idx, index, identifier);
   }
}
