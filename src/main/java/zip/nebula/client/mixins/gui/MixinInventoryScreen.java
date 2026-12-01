package zip.nebula.client.mixins.gui;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;

@Mixin({InventoryScreen.class})
public class MixinInventoryScreen {
   @WrapOperation(
      method = {"extractBackground"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"
      )}
   )
   private void processGuiGraphics(
      GuiGraphicsExtractor graphics,
      RenderPipeline renderPipeline,
      Identifier identifier,
      int idx,
      int index,
      float floatVal,
      float floatVal2,
      int offset,
      int step,
      int cursor,
      int count,
      Operation operation,
      @Local(argsOnly = true,ordinal = 0) int limit,
      @Local(argsOnly = true,ordinal = 1) int bound
   ) {
      if (!CustomInventoryFeature.matchesAbstractContainerScreen((InventoryScreen)(Object)this, graphics, limit, bound)) {
         operation.call(graphics, renderPipeline, identifier, idx, index, floatVal, floatVal2, offset, step, cursor, count);
      }
   }

   @WrapWithCondition(
      method = {"extractLabels"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"
      )}
   )
   private boolean isGuiGraphics(GuiGraphicsExtractor graphics, Font font, Component component, int idx, int index, int offset, boolean flag) {
      return CustomInventoryFeature.computeInventoryOption((InventoryScreen)(Object)this) == null;
   }

   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      CustomInventoryFeature.processInventoryScreen((InventoryScreen)(Object)this);
   }
}
