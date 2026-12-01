package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zip.nebula.client.feature.qol.misc.ResourcePackSpooferFeature;

@Mixin({ItemModelResolver.class})
public class MixinItemModelResolver {
   @WrapOperation(
      method = {"appendItemLayers", "shouldPlaySwapAnimation", "swapAnimationScale"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
      )}
   )
   private Object resolveItemStack(ItemStack stack, DataComponentType dataComponentType, Operation operation) {
      Identifier identifier = (Identifier)operation.call(stack, dataComponentType);
      return ResourcePackSpooferFeature.INSTANCE.resolveHypixelSkyblock(stack, identifier);
   }
}
