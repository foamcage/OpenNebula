package zip.nebula.client.mixins.world;

import java.util.Set;
import java.util.UUID;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.feature.visuals.overlay.CosmeticArmorTrimManager;

@Mixin({LivingEntity.class})
public class MixinLivingEntity {
   @Unique
   private static final Set itemSet = Set.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

   @Inject(
      method = {"getItemBySlot"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void processEquipmentSlot(EquipmentSlot equipmentSlot, CallbackInfoReturnable callbackInfoReturnable) {
      if (itemSet.contains(equipmentSlot)) {
         LivingEntity livingEntity = (LivingEntity)(Object)this;
         if (livingEntity instanceof AbstractClientPlayer) {
            AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)livingEntity;
            UUID uuid = abstractClientPlayer.getUUID();
            ItemStack returnValue = (ItemStack)callbackInfoReturnable.getReturnValue();
            if (returnValue != null && !returnValue.isEmpty()) {
               ItemStack stack = CosmeticArmorTrimManager.INSTANCE.applyArmorTrim(uuid, equipmentSlot, returnValue);
               if (stack != null) {
                  callbackInfoReturnable.setReturnValue(stack);
               }
            }
         }
      }
   }
}
