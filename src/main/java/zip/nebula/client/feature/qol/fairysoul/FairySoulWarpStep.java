package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.misc.FairySoulStep;
public final class FairySoulWarpStep extends FairySoulStep {
   public final FairySoulWaypoint soulEntry;
   public final boolean etherwarpRequired;
   public final boolean sneakBeforeWarp;
   public FairySoulWarpStep.FairySoulApproachStep warpTask;
   public final long startTimeMark;
   public RotationHandle activeRotation;
   public static final long WARP_TIMEOUT = DurationKt.toDuration(8, DurationUnit.SECONDS);

   public FairySoulWarpStep(FairySoulWaypoint soulEntry2, boolean etherwarpRequired2, boolean sneakBeforeWarp2) {
      super(null, 1, null);
      this.soulEntry = soulEntry2;
      this.etherwarpRequired = etherwarpRequired2;
      this.sneakBeforeWarp = sneakBeforeWarp2;
      FairySoulWarpStep fairySoulWarpStep = this;
      List approach = this.soulEntry.getApproach();
      FairySoulWarpStep.FairySoulApproachStep fairySoulApproachStep;
      if (approach != null) {
         List list = approach;
         fairySoulApproachStep = new FairySoulWarpStep.FairySoulApproachStep(new Vec3(((Number)list.get(0)).doubleValue() + 0.5, (double)((Number)list.get(1)).intValue(), ((Number)list.get(2)).doubleValue() + 0.5));
         fairySoulWarpStep = this;
      } else {
         fairySoulApproachStep = null;
      }

      fairySoulWarpStep.warpTask = fairySoulApproachStep;
      this.startTimeMark = KotlinStdlib.monotonicMarkNow();
   }

   @Override
   public FairySoulStep.StepStatus tickStep() {
      switch ((this.warpTask != null ? this.warpTask.tickStep() : null)) {
         
         
         case DONE:
            if (!MinecraftAccessor.getPlayer().onGround()) {
               return FairySoulStep.StepStatus.RUNNING;
            }
         case null:
            if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.startTimeMark), WARP_TIMEOUT)
               > 0) {
               return FairySoulStep.StepStatus.RETRY;
            } else {
               if (this.etherwarpRequired) {
                  MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
               }

               if (this.etherwarpRequired && !MinecraftAccessor.getPlayer().isCrouching()) {
                  return FairySoulStep.StepStatus.RUNNING;
               } else {
                  ArmorStand armorStand = FairySoulMacroFeature.INSTANCE.resolveArmorStand(this.soulEntry);
                  if (armorStand == null) {
                     return FairySoulStep.StepStatus.RUNNING;
                  } else {
                     ArmorStand armorStand2 = armorStand;
                     if (!MinecraftAccessor.getPlayer().isWithinEntityInteractionRange(armorStand2, 0.0)) {
                        return FairySoulStep.StepStatus.RETRY;
                     } else {
                        RotationHandle activeRotation2 = this.activeRotation;
                        if (this.activeRotation == null) {
                           RotationHandle rotationHandle = RotationController.invokeWithDefaults(
                              RotationController.INSTANCE,
                              new PositionAim(armorStand2.getBoundingBox().getCenter(), 0.3),
                              new AimSettings(0.0, true, false, null, null, null, 61, null),
                              false,
                              4,
                              null
                           );
                           this.activeRotation = rotationHandle;
                           activeRotation2 = rotationHandle;
                        }

                        RotationHandle rotationHandle2 = activeRotation2;
                        if (rotationHandle2.isStatePrimary() && FairySoulAuraFeature.INSTANCE.canHandleArmorStand(armorStand2, this.sneakBeforeWarp)) {
                           return FairySoulStep.StepStatus.CLICKED;
                        }

                        return FairySoulStep.StepStatus.RUNNING;
                     }
                  }
               }
            }
         case RETRY:
            return FairySoulStep.StepStatus.RETRY;
         default:
            return FairySoulStep.StepStatus.RUNNING;
      }
   }

   @Override
   public void cancelStep() {
      if (this.warpTask != null) {
         this.warpTask.cancelStep();
      }

      if (this.etherwarpRequired) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
      }

      if (this.activeRotation != null) {
         this.activeRotation.processTarget();
      }
   }

   


   public final static class FairySoulApproachStep extends FairySoulStep {
      public final Vec3 targetPosition;
      public final boolean useShiftClick;
      public final FairySoulWaypoint pathStep;
      public final long startedAtMark;
      public Vec3 lastAimPoint;
      public int clickAttempts;
      public static final long CLICK_COOLDOWN_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

      public FairySoulApproachStep(Vec3 targetPosition2, boolean useShiftClick2, FairySoulWaypoint pathStep2) {
         super(null, 1, null);
         this.targetPosition = targetPosition2;
         this.useShiftClick = useShiftClick2;
         this.pathStep = pathStep2;
         this.startedAtMark = KotlinStdlib.monotonicMarkNow();
      }

      public FairySoulApproachStep(Vec3 vec, boolean flag, FairySoulWaypoint fairySoulWaypoint, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            fairySoulWaypoint = null;
         }

         this(vec, flag, fairySoulWaypoint);
      }

      @Override
      public FairySoulStep.StepStatus tickStep() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         double distance = new Vec3(this.targetPosition.x, player.getY(), this.targetPosition.z).distanceTo(player.position());
         if (distance < 0.1) {
            return FairySoulStep.StepStatus.DONE;
         } else {
            if (player.onGround() && this.pathStep != null) {
               ArmorStand armorStand = FairySoulMacroFeature.INSTANCE.resolveArmorStand(this.pathStep);
               boolean flag;
               if (armorStand == null) {
                  flag = false;
               } else {
                  ArmorStand armorStand2 = armorStand;
                  flag = player.isWithinEntityInteractionRange(armorStand2, 0.0) && player.hasLineOfSight(armorStand2);
               }

               if (flag) {
                  return FairySoulStep.StepStatus.DONE;
               }
            }

            FairySoulWarpStep.FairySoulApproachStep fairySoulApproachStep = this;
            boolean matched;
            if (this.lastAimPoint != null) {
               Vec3 lastAimPoint2 = this.lastAimPoint;
               boolean matched2 = lastAimPoint2.distanceToSqr(player.position()) < 2.5E-5;
               fairySoulApproachStep = this;
               matched = matched2;
            } else {
               matched = false;
            }

            fairySoulApproachStep.clickAttempts = matched ? this.clickAttempts + 1 : 0;
            this.lastAimPoint = player.position();
            if (this.useShiftClick
               && KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.startedAtMark), CLICK_COOLDOWN_DURATION)
                  > 0
               && this.clickAttempts >= 5) {
               return FairySoulStep.StepStatus.DONE;
            } else if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.startedAtMark), TIMEOUT_DURATION)
               > 0) {
               return FairySoulStep.StepStatus.RETRY;
            } else {
               MovementController.moveAlongYawDefault(
                  MovementController.INSTANCE,
                  Rotation.COMPANION.resolveRotationSecondary(this.targetPosition, player.position()).getYaw(),
                  player.getYRot(),
                  false,
                  this.useShiftClick || distance < 1.0,
                  false,
                  4,
                  null
               );
               return FairySoulStep.StepStatus.RUNNING;
            }
         }
      }

      @Override
      public void cancelStep() {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      }

   
      public FairySoulApproachStep(Vec3 vec) {
         this(vec, false, (FairySoulWaypoint) null, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
