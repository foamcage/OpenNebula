package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.misc.FairySoulStep;
public final class FairySoulClickStep extends FairySoulStep {
   public final FairySoulWaypoint soulEntry;
   public final long startTimeMark;
   public RotationHandle activeRotation;
   public static final long CLICK_TIMEOUT = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final long ROTATION_SETTLE_DELAY = DurationKt.toDuration(2, DurationUnit.SECONDS);

   public FairySoulClickStep(FairySoulWaypoint soulEntry2) {
      super(null, 1, null);
      this.soulEntry = soulEntry2;
      this.startTimeMark = KotlinStdlib.monotonicMarkNow();
   }

   @Override
   public FairySoulStep.StepStatus tickStep() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.startTimeMark), CLICK_TIMEOUT)
         > 0) {
         return FairySoulStep.StepStatus.RETRY;
      } else {
         ArmorStand armorStand = FairySoulMacroFeature.INSTANCE.resolveArmorStand(this.soulEntry);
         if (armorStand == null) {
            return FairySoulStep.StepStatus.RUNNING;
         } else {
            ArmorStand armorStand2 = armorStand;
            if (this.activeRotation == null) {
               this.activeRotation = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new EntityAim(armorStand2, player.entityInteractionRange()),
                  new AimSettings(0.0, true, false, null, null, null, 61, null),
                  false,
                  4,
                  null
               );
            }

            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, true, null, null, 111, null);
            if (player.onGround()) {
               return FairySoulStep.StepStatus.RUNNING;
            } else {
               HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
               if (Objects.equals(
                  hitResult instanceof EntityHitResult
                     ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
                     : null,
                  armorStand2
               )) {
                  InputController.INSTANCE.leftClick();
               } else if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.startTimeMark), ROTATION_SETTLE_DELAY)
                     < 0
                  || player.getDeltaMovement().y > 0.0
                  || !player.isWithinEntityInteractionRange(armorStand2, 0.0)
                  || !FairySoulAuraFeature.INSTANCE.canHandleArmorStand(armorStand2, true)) {
                  return FairySoulStep.StepStatus.RUNNING;
               }

               return FairySoulStep.StepStatus.CLICKED;
            }
         }
      }
   }

   @Override
   public void cancelStep() {
      if (this.activeRotation != null) {
         this.activeRotation.processTarget();
      }

      MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 111, null);
   }

}
