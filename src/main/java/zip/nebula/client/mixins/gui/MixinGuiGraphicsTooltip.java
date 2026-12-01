package zip.nebula.client.mixins.gui;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.feature.inventoryqol.search.HoveredSlotTracker;
import zip.nebula.client.feature.qol.misc.ResourcePackSpooferFeature;

@Mixin({GuiGraphicsExtractor.class})
public class MixinGuiGraphicsTooltip {
   @Shadow
   @Nullable
   private Runnable deferredTooltip;

   @WrapMethod(
      method = {"tooltip"}
   )
   private void processAwtFont(Font font, List list, int idx, int index, ClientTooltipPositioner clientTooltipPositioner, @Nullable Identifier identifier, Operation operation) {
      Identifier identifier2 = ResourcePackSpooferFeature.INSTANCE.getRejectAndSpoof() && identifier != null && identifier.getNamespace().equals("hypixel_skyblock") ? null : identifier;
      operation.call(font, list, idx, index, clientTooltipPositioner, identifier2);
   }

   @WrapMethod(
      method = {"setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"}
   )
   private void processAwtFont(Font font, ItemStack stack, int idx, int index, Operation operation) {
      HoveredSlotTracker.INSTANCE.applyItemStack(stack, ((Runnable) () -> MixinGuiGraphicsTooltip.processOperation(operation, font, stack, idx, index)));
   }

   @Inject(
      method = {"setTooltipForNextFrameInternal"},
      at = {@At("HEAD")}
   )
   private void processAwtFont(Font font, List list, int idx, int index, ClientTooltipPositioner clientTooltipPositioner, @Nullable Identifier identifier, boolean flag, CallbackInfo callbackInfo) {
      if (!list.isEmpty() && (this.deferredTooltip == null || flag)) {
         HoveredSlotTracker.INSTANCE.updateState();
      }
   }

   @Inject(
      method = {"extractDeferredElements"},
      at = {@At("HEAD")}
   )
   private void processCount(int idx, int index, float floatVal, CallbackInfo callbackInfo) {
      HoveredSlotTracker.INSTANCE.applyEnabled(this.deferredTooltip != null);
   }

   private static void processOperation(Operation operation, Font font, ItemStack stack, int idx, int index) {
      operation.call(font, stack, idx, index);
   }
}
