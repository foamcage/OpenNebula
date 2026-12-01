package zip.nebula.client.mixins.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;

import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
@Mixin({ContainerScreen.class})
public class MixinContainerScreen {
   @WrapOperation(
      method = {"extractBackground"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V",
         ordinal = 0
      )}
   )
   private void processGuiGraphics(
      GuiGraphicsExtractor graphics,
      RenderPipeline renderPipeline,
      Identifier identifier,
      int idx,
      int offset,
      float floatVal,
      float floatVal2,
      int step,
      int cursor,
      int count,
      int limit,
      Operation operation
   ) {
      ContainerScreen containerScreen = (ContainerScreen)(Object)this;
      if (CustomInventoryFeature.computeInventoryOption(containerScreen) == null) {
         AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor)containerScreen;
         int index = abstractContainerScreenAccessor.nebulaClient$getLeftPos();
         int index2 = abstractContainerScreenAccessor.nebulaClient$getTopPos();
         if (ContainerOverlayRegistry.findActiveOverlay(containerScreen) == null) {
            operation.call(graphics, renderPipeline, identifier, index, index2, floatVal, floatVal2, step, cursor, count, limit);
         } else {
            byte sizeDp = 4;
            operation.call(graphics, renderPipeline, identifier, index, index2 + cursor - sizeDp, floatVal, floatVal2, step, Integer.valueOf(sizeDp), count, limit);
         }
      }
   }

   @WrapOperation(
      method = {"extractBackground"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V",
         ordinal = 1
      )}
   )
   private void processGuiGraphicsPrimary(
      GuiGraphicsExtractor graphics,
      RenderPipeline renderPipeline,
      Identifier identifier,
      int idx,
      int offset,
      float floatVal,
      float floatVal2,
      int step,
      int cursor,
      int count,
      int limit,
      Operation operation
   ) {
      ContainerScreen containerScreen = (ContainerScreen)(Object)this;
      if (!CustomInventoryFeature.matchesAbstractContainerScreenAlt(containerScreen, graphics)) {
         AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor)containerScreen;
         int index = abstractContainerScreenAccessor.nebulaClient$getTopPos() + abstractContainerScreenAccessor.nebulaClient$getImageHeight() - 97;
         operation.call(graphics, renderPipeline, identifier, abstractContainerScreenAccessor.nebulaClient$getLeftPos(), index, floatVal, floatVal2, step, cursor, count, limit);
      }
   }
}
