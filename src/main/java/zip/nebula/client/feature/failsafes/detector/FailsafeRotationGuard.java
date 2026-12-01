package zip.nebula.client.feature.failsafes.detector;

import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

import zip.nebula.client.feature.failsafes.FailsafeReactionEngine;
public final class FailsafeRotationGuard {
   public static final FailsafeRotationGuard INSTANCE = new FailsafeRotationGuard();
   public static Rotation rotation = Rotation.COMPANION.getRotation();
   public static Rotation secondaryRotation;

   public final void updateSecondaryRotation() {
      secondaryRotation = null;
   }

   public final void setRotation(Rotation rotation2) {
      if (FailsafeReactionEngine.INSTANCE.isActive()) {
         this.updateSecondaryRotation();
      } else {
         rotation = Rotation.COMPANION.getRotationSecondary();
         Rotation rotation3 = rotation.resolveRotationSecondary(rotation2);
         secondaryRotation = rotation.resolveRotationAlt(rotation3);
      }
   }

   @Subscribe(
      priority = 1000
   )
   public final void onPre(MinecraftTickEvent.Pre pre) {
      if (FailsafeReactionEngine.INSTANCE.isActive()) {
         secondaryRotation = null;
      }

      if (secondaryRotation != null) {
         if (MinecraftAccessor.getPlayer() == null) {
            secondaryRotation = null;
         } else {
            Rotation rotationAlt = secondaryRotation.getRotationAlt();
            MinecraftAccessor.getPlayer().setYRot(rotationAlt.getYaw());
            MinecraftAccessor.getPlayer().setXRot(rotationAlt.getPitch());
            secondaryRotation = null;
         }
      }
   }

   @Subscribe
   public final void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
      if (FailsafeReactionEngine.INSTANCE.isActive()) {
         secondaryRotation = null;
      }

      if (secondaryRotation != null && MinecraftAccessor.getPlayer() != null) {
         float amount = RangesKt.coerceIn(MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true), 0.0F, 1.0F);
         Rotation rotationAlt = rotation.resolveRotation(secondaryRotation, amount).getRotationAlt();
         MinecraftAccessor.getPlayer().setYRot(rotationAlt.getYaw());
         MinecraftAccessor.getPlayer().setXRot(rotationAlt.getPitch());
      }
   }
}
