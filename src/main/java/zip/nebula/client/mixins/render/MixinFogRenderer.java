package zip.nebula.client.mixins.render;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.feature.visuals.overlay.AntiDebuffFeature;

@Mixin({FogRenderer.class})
public class MixinFogRenderer {
   @Inject(
      method = {"setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lnet/minecraft/client/renderer/fog/FogData;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void startWorldCamera(Camera camera, int idx, DeltaTracker deltaTracker, float floatVal, ClientLevel level, CallbackInfoReturnable callbackInfoReturnable) {
      if (AntiDebuffFeature.INSTANCE.getHideFog()) {
         FogData fogData = new FogData();
         fogData.environmentalStart = Float.MAX_VALUE;
         fogData.environmentalEnd = Float.MAX_VALUE;
         fogData.renderDistanceStart = Float.MAX_VALUE;
         fogData.renderDistanceEnd = Float.MAX_VALUE;
         fogData.skyEnd = Float.MAX_VALUE;
         fogData.cloudEnd = Float.MAX_VALUE;
         callbackInfoReturnable.setReturnValue(fogData);
      }
   }
}
