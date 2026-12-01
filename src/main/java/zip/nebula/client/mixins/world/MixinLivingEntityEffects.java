package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.WorldEvents.EntityDeathEvent;
import zip.nebula.client.event.WorldEvents.MobEffectUpdateEvent;
import zip.nebula.client.feature.visuals.camera.ItemAnimationsFeature;

@Mixin({LivingEntity.class})
public abstract class MixinLivingEntityEffects extends Entity {
   public MixinLivingEntityEffects(EntityType entityType, Level level2) {
      super(entityType, level2);
   }

   @Inject(
      method = {"forceAddEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopMobEffectInstance(MobEffectInstance mobEffectInstance, Entity entity, CallbackInfo callbackInfo) {
      if (new MobEffectUpdateEvent.Added(mobEffectInstance, entity).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @ModifyExpressionValue(
      method = {"getCurrentSwingDuration"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/effect/MobEffectUtil;hasDigSpeed(Lnet/minecraft/world/entity/LivingEntity;)Z"
      ), @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"
      )},
      require = 2
   )
   private boolean isEnabled(boolean flag) {
      return !(this.isState() && ItemAnimationsFeature.INSTANCE.isReady()) && (flag);
   }

   @ModifyExpressionValue(
      method = {"getCurrentSwingDuration"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/component/SwingAnimation;duration()I"
      )}
   )
   private int resolveCount(int idx) {
      if (this.isState()) {
         double distance = ItemAnimationsFeature.INSTANCE.getDistance();
         if (distance <= 0.0) {
            return idx;
         } else {
            int index = (int)Math.round((double)idx / distance);
            return Math.clamp((long)index, 1, 60);
         }
      } else {
         return idx;
      }
   }

   @Unique
   private boolean isState() {
      return ItemAnimationsFeature.INSTANCE.isReadySecondary() && ((Object)this) instanceof LocalPlayer;
   }

   @Inject(
      method = {"die"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/damagesource/CombatTracker;recheckStatus()V"
      )}
   )
   private void processDamageSource(DamageSource damageSource, CallbackInfo callbackInfo) {
      new EntityDeathEvent((LivingEntity)(Object)this).postEvent();
   }
}
