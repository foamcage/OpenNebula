package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import java.util.Locale;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTourContext;
public final class MineshaftCombatGuard {
   public static final MineshaftCombatGuard INSTANCE = new MineshaftCombatGuard();

   public final String resolveText(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState, int idx, Integer intVal) {
      long val = intVal == null ? 3600L : 1200L;
      String str;
      if (intVal != null && MineshaftMobThreatEvaluator.INSTANCE.countTrackedThreatMobs(shaftFacts) >= intVal) {
         str = intVal + " kills reached";
      } else if (MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts) >= (double)(idx - (intVal == null ? 10 : 25))) {
         String text = "Cold reserve, projected %.1f";
         Locale ROOT = Locale.ROOT;
         Object[] objs = new Object[]{MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts)};
         str = String.format(ROOT, text, objs);
      } else {
         str = mineshaftRunState.getKillStepTicks() >= val ? "time cap of " + val / (long)20 + " s" : null;
      }

      return str;
   }

   public final boolean canHandleEntry(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
      if (mineshaftMobFact.isEnabled() && MineshaftMobThreatEvaluator.INSTANCE.isDefendableMobType(mineshaftMobFact.getKind())) {
         MineshaftTourContext mineshaftTourContext = (MineshaftTourContext)mineshaftRunState.getMobInteractionMap().get(mineshaftMobFact.getId());
         if ((!(mineshaftTourContext != null) || (!mineshaftTourContext.isPrimaryEnabled())) || MineshaftMobThreatEvaluator.INSTANCE.isEligibleToEngage(mineshaftMobFact, mineshaftRunState, shaftFacts.getTick())) {
            return true;
         }
      }

      return false;
   }

   public final boolean canHandleEntrySecondary(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
      MineshaftTourContext mineshaftTourContext = (MineshaftTourContext)mineshaftRunState.getMobInteractionMap().get(mineshaftMobFact.getId());
      if (mineshaftTourContext == null) {
         return false;
      } else {
         MineshaftTourContext mineshaftTourContext2 = mineshaftTourContext;
         ShaftPoint secondaryWaypointSpot = mineshaftTourContext2.getSecondaryWaypointSpot();
         if (secondaryWaypointSpot == null) {
            return false;
         } else {
            ShaftPoint shaftPoint = secondaryWaypointSpot;
            ShaftPoint alternateWaypointSpot = mineshaftTourContext2.getAlternateWaypointSpot();
            if (alternateWaypointSpot == null) {
               return false;
            } else {
               ShaftPoint shaftPoint2 = alternateWaypointSpot;
               return shaftFacts.getPlayer().distanceTo(shaftPoint) < 8.0 && mineshaftMobFact.getSpot().distanceTo(shaftPoint2) < 3.0;
            }
         }
      }
   }
}
