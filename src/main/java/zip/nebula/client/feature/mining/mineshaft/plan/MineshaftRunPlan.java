package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class MineshaftRunPlan {
   public final String name;
   public final List steps;
   public final String rule;

   public MineshaftRunPlan(String name2, List steps2, String rule2) {
      this.name = name2;
      this.steps = steps2;
      this.rule = rule2;
   }

   public final String getName() {
      return this.name;
   }

   public final List getSteps() {
      return this.steps;
   }

   public final String getRule() {
      return this.rule;
   }

   public final MineshaftRunPlan copy(String str, List list, String str2) {
      return new MineshaftRunPlan(str, list, str2);
   }

   public static MineshaftRunPlan copyWithDefaults(MineshaftRunPlan mineshaftRunPlan, String str, List list, String str2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = mineshaftRunPlan.name;
      }

      if ((idx & 2) != 0) {
         list = mineshaftRunPlan.steps;
      }

      if ((idx & 4) != 0) {
         str2 = mineshaftRunPlan.rule;
      }

      return mineshaftRunPlan.copy(str, list, str2);
   }

   @Override
   public String toString() {
      String rule2 = this.rule;
      List steps2 = this.steps;
      String name2 = this.name;
      return "RunPlan(name=" + name2 + ", steps=" + steps2 + ", rule=" + rule2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.steps.hashCode();
      return idx * 31 + this.rule.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MineshaftRunPlan)) {
         return false;
      } else {
         MineshaftRunPlan mineshaftRunPlan = (MineshaftRunPlan)other;
         if (!Objects.equals(this.name, mineshaftRunPlan.name)) {
            return false;
         } else {
            return (Objects.equals(this.steps, mineshaftRunPlan.steps)) && (Objects.equals(this.rule, mineshaftRunPlan.rule));
         }
      }
   }
}
