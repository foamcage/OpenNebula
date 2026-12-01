package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.event.WorldEvents.SoundPlayEvent;

@Mixin({SoundEngine.class})
public class MixinSoundEngine {
   @Inject(
      method = {"play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/sounds/SoundInstance;getAttenuation()Lnet/minecraft/client/resources/sounds/SoundInstance$Attenuation;"
      )},
      cancellable = true
   )
   private void startSoundInstance(SoundInstance soundInstance, CallbackInfoReturnable callbackInfoReturnable, @Local(name = {"instanceVolume"}) float floatVal, @Local(name = {"pitch"}) float floatVal2) {
      if (new SoundPlayEvent(soundInstance, floatVal, floatVal2).postEvent()) {
         callbackInfoReturnable.setReturnValue(PlayResult.NOT_STARTED);
      }
   }
}
