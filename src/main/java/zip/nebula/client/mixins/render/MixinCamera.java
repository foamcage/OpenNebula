package zip.nebula.client.mixins.render;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpFeature;
import zip.nebula.client.feature.visuals.camera.CameraPerspectiveFeature;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.feature.visuals.camera.FreeLookFeature;
import zip.nebula.client.util.rotation.core.Rotation;

@Mixin({Camera.class})
public abstract class MixinCamera {
   @Shadow
   private boolean detached;
   @Unique
   private boolean enabled = false;

   @Redirect(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"
      )}
   )
   private boolean isPlayer(LocalPlayer player) {
      return FreeCamFeature.INSTANCE.isReady() || player.isSpectator();
   }

   @Shadow
   protected abstract void setRotation(float floatVal, float floatVal2);

   @ModifyVariable(
      method = {"setPosition(Lnet/minecraft/world/phys/Vec3;)V"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"position"}
   )
   private Vec3 resolvePosition(Vec3 vec) {
      if (FreeCamFeature.INSTANCE.isReady()) {
         float gameTimeDeltaPartialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
         return FreeCamFeature.INSTANCE.resolveVecForRatio(gameTimeDeltaPartialTick);
      } else {
         return ZeroPingEtherwarpFeature.INSTANCE.isEtherwarpReady() ? ZeroPingEtherwarpFeature.INSTANCE.getPendingQueue() : vec;
      }
   }

   @Inject(
      method = {"alignWithEntity"},
      at = {@At("TAIL")}
   )
   private void processFactor(float floatVal, CallbackInfo callbackInfo) {
      if (FreeCamFeature.INSTANCE.isReady()) {
         this.detached = true;
      }
   }

   @ModifyArg(
      method = {"alignWithEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"
      )}
   )
   private float resolveFactor(float floatVal) {
      return CameraPerspectiveFeature.INSTANCE.transformRatio(floatVal);
   }

   @Inject(
      method = {"getMaxZoom"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processFactorAlt(float floatVal, CallbackInfoReturnable callbackInfoReturnable) {
      if (CameraPerspectiveFeature.INSTANCE.isReady()) {
         callbackInfoReturnable.setReturnValue(floatVal);
      }
   }

   @Redirect(
      method = {"tickFov"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"
      )}
   )
   private Entity resolveEntity(Minecraft mc) {
      return (Entity)(FreeCamFeature.INSTANCE.isENABLED() && !FreeCamFeature.INSTANCE.isReady() ? mc.player : mc.getCameraEntity());
   }

   @Inject(
      method = {"setRotation"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processFactor(float floatVal, float floatVal2, CallbackInfo callbackInfo) {
      if (!this.enabled) {
         Rotation rotation = null;
         if (FreeCamFeature.INSTANCE.isReady()) {
            rotation = FreeCamFeature.INSTANCE.getRotation();
         } else if (FreeLookFeature.INSTANCE.isENABLED()) {
            rotation = FreeLookFeature.INSTANCE.getRotation();
         }

         if (rotation != null) {
            callbackInfo.cancel();
            this.enabled = true;
            this.setRotation(rotation.getYaw(), rotation.getPitch());
            this.enabled = false;
         }
      }
   }
}
