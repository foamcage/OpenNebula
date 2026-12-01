package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;

import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatRole;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanDecision;
public final class InterruptActivity implements MineshaftPlanDecision {
   public final MineshaftCombatRole kind;

   public InterruptActivity(MineshaftCombatRole kind2) {
      this.kind = kind2;
   }

   public final MineshaftCombatRole getKind() {
      return this.kind;
   }

   @Override
   public String toString() {
      return "InterruptActivity(kind=" + this.kind + ")";
   }

   @Override
   public int hashCode() {
      return this.kind.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof InterruptActivity)) {
         return false;
      } else {
         InterruptActivity interruptActivity = (InterruptActivity)other;
         return this.kind == interruptActivity.kind;
      }
   }
}
