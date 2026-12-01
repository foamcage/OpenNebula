package zip.nebula.client.mixins.world;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.visuals.environment.CustomWeatherFeature;
import zip.nebula.client.feature.visuals.environment.DisableWeatherFeature;

@Mixin({Level.class})
public abstract class MixinLevel {
   @Shadow
   public abstract BlockState getBlockState(BlockPos pos);

   @Inject(
      method = {"setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z"},
      at = {@At("HEAD")}
   )
   private void processBlockPos(BlockPos pos, BlockState blockState, int idx, int index, CallbackInfoReturnable callbackInfoReturnable) {
      if ((idx & 4) == 0) {
         BlockState blockState2 = this.getBlockState(pos);
         if (!blockState2.equals(blockState)) {
            if (((Object)this) instanceof ClientLevel) {
               ClientLevel level = (ClientLevel)(Object)this;
               new BlockUpdateEvent.Changed(level, pos, blockState2, blockState).postEvent();
            }
         }
      }
   }

   @Inject(
      method = {"getRainLevel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processFactor(float floatVal, CallbackInfoReturnable callbackInfoReturnable) {
      if (((Object)this) instanceof ClientLevel) {
         if (CustomWeatherFeature.INSTANCE.isReadyPrimary()) {
            callbackInfoReturnable.setReturnValue(CustomWeatherFeature.INSTANCE.getRatio());
         } else if (DisableWeatherFeature.INSTANCE.getEnabled()) {
            callbackInfoReturnable.setReturnValue(0.0F);
         }
      }
   }

   @Inject(
      method = {"getThunderLevel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processFactorPrimary(float floatVal, CallbackInfoReturnable callbackInfoReturnable) {
      if (((Object)this) instanceof ClientLevel && CustomWeatherFeature.INSTANCE.isReadyPrimary()) {
         callbackInfoReturnable.setReturnValue(0.0F);
      }
   }
}
