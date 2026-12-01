package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.misc.FairySoulStep;
public final class FairySoulRotateStep extends FairySoulStep {
   public final float targetYaw;
   public final long startTimeMark;
   public final RotationHandle activeRotation;
   public BlockPos lastBlockPos;
   public boolean rotationDone;
   public static final long ROTATE_TIMEOUT = DurationKt.toDuration(4, DurationUnit.SECONDS);

   public FairySoulRotateStep(float targetYaw2) {
      super(null, 1, null);
      this.targetYaw = targetYaw2;
      this.startTimeMark = KotlinStdlib.monotonicMarkNow();
      this.activeRotation = RotationController.invokeWithDefaults(
         RotationController.INSTANCE,
         new ViewAim(new Rotation(this.targetYaw, MinecraftAccessor.getPlayer().getXRot())),
         null,
         false,
         6,
         null
      );
   }

   @Override
   public FairySoulStep.StepStatus tickStep() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.startTimeMark), ROTATE_TIMEOUT)
         > 0) {
         return FairySoulStep.StepStatus.RETRY;
      } else {
         BlockPos lastBlockPos2 = this.lastBlockPos;
         if (lastBlockPos2 == null) {
            if (!this.activeRotation.isState()) {
               return FairySoulStep.StepStatus.RUNNING;
            } else {
               this.lastBlockPos = player.blockPosition();
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, true, null, null, null, true, null, true, 46, null);
               return FairySoulStep.StepStatus.RUNNING;
            }
         } else if (!player.onGround()) {
            this.rotationDone = true;
            return FairySoulStep.StepStatus.RUNNING;
         } else if (this.rotationDone && !Objects.equals(player.blockPosition(), lastBlockPos2)) {
            return player.blockPosition().getY() >= lastBlockPos2.getY() ? FairySoulStep.StepStatus.DONE : FairySoulStep.StepStatus.RETRY;
         } else {
            return FairySoulStep.StepStatus.RUNNING;
         }
      }
   }

   @Override
   public void cancelStep() {
      this.activeRotation.processTarget();
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
   }

}
