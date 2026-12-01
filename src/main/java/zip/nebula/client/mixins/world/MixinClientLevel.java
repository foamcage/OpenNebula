package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.visuals.environment.CustomWeatherFeature;

@Mixin({ClientLevel.class})
public class MixinClientLevel {
   @Inject(
      method = {"addDestroyBlockEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopBlockPos(BlockPos pos, BlockState blockState, CallbackInfo callbackInfo) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == FarmingMacroFeature.INSTANCE) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"addBreakingBlockEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopBlockPosAlt(BlockPos pos, Direction direction, CallbackInfo callbackInfo) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == FarmingMacroFeature.INSTANCE) {
         callbackInfo.cancel();
      }
   }

   @WrapOperation(
      method = {"tickWeatherEffects"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"
      )}
   )
   private float resolveFactor(ClientLevel level, float floatVal, Operation operation) {
      return CustomWeatherFeature.INSTANCE.isReadyPrimary() ? 0.0F : (Float)operation.call(level, floatVal);
   }
}
