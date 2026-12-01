package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.misc.FairySoulStep;
public final class FairySoulWalkStep extends FairySoulStep {
   public final BlockPos targetPos;
   public final double arrivalRadius;
   public FairySoulStep.StepStatus stepOutcome;

   public FairySoulWalkStep(BlockPos targetPos2, double arrivalRadius2) {
      super(null, 1, null);
      this.targetPos = targetPos2;
      this.arrivalRadius = arrivalRadius2;
   }

   @Override
   public FairySoulStep.StepStatus tickStep() {
      if (this.stepOutcome == null) {
         this.stepOutcome = FairySoulStep.StepStatus.RUNNING;
         FairySoulMacroFeature.INSTANCE.updatePosition(Vec3.atBottomCenterOf(this.targetPos), this.arrivalRadius, ((kotlin.jvm.functions.Function1) boolVal -> FairySoulWalkStep.onWalkComplete(this, ((java.lang.Boolean) boolVal).booleanValue())));
      }

      return this.stepOutcome;
   }

   @Override
   public void cancelStep() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
   }

   public static final Unit onWalkComplete(FairySoulWalkStep fairySoulWalkStep, boolean flag) {
      fairySoulWalkStep.stepOutcome = flag ? FairySoulStep.StepStatus.DONE : FairySoulStep.StepStatus.RETRY;
      return Unit.INSTANCE;
   }
}
