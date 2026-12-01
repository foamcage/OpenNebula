package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanDecision;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction;
public final class StepActivity implements MineshaftPlanDecision {
   public final int index;
   public final MineshaftStepAction step;

   public StepActivity(int index2, MineshaftStepAction step2) {
      this.index = index2;
      this.step = step2;
   }

   public final int getIndex() {
      return this.index;
   }

   public final MineshaftStepAction getStep() {
      return this.step;
   }

   @Override
   public String toString() {
      return "StepActivity(index=" + this.index + ", step=" + this.step + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.index);
      return idx * 31 + this.step.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof StepActivity)) {
         return false;
      } else {
         StepActivity stepActivity = (StepActivity)other;
         return !(this.index != stepActivity.index) && (Objects.equals(this.step, stepActivity.step));
      }
   }
}
