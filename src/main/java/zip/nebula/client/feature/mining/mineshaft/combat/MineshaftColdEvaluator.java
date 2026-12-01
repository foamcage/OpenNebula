package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanConfig;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPhase;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTriageDecision;
public final class MineshaftColdEvaluator {
   public static final MineshaftColdEvaluator INSTANCE = new MineshaftColdEvaluator();

   public final double calculateColdPerSecond(int idx, long longVal, int offset) {
      int index = Math.max(idx, (int)(longVal / 3000L));
      return ((double)1 + 0.25 * (double)index) / ((double)5 * ((double)1 + (double)offset / 100.0));
   }

   public final double estimateExitWindowColdGain(ShaftFacts shaftFacts) {
      return this.calculateColdPerSecond(shaftFacts.getVulnerabilitySteps(), shaftFacts.getAgeTicks(), shaftFacts.getColdResistance()) * (double)3 * (double)2;
   }

   public final double projectBaselineExitCold(ShaftFacts shaftFacts) {
      return (double)shaftFacts.getCold() + this.estimateExitWindowColdGain(shaftFacts) + (double)4;
   }

   public final double projectColdWithMobExposure(ShaftFacts shaftFacts, int idx) {
      return (double)shaftFacts.getCold() + this.estimateExitWindowColdGain(shaftFacts) + (double)idx;
   }

   public final MineshaftTriageDecision evaluateStayOrLeave(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState, MineshaftPlanConfig mineshaftPlanConfig, MineshaftRunPhase mineshaftRunPhase, boolean flag) {
      long tick = shaftFacts.getTick();
      if (shaftFacts.getHealthFraction() >= 0.3) {
         mineshaftRunState.setLowHealthSinceTick(null);
      } else if (mineshaftRunState.getLowHealthSinceTick() == null) {
         mineshaftRunState.setLowHealthSinceTick(tick);
      }

      if (mineshaftRunPhase == MineshaftRunPhase.LEAVING && mineshaftRunState.isOutOfAscensionRopes() == null) {
         mineshaftRunState.setOutOfAscensionRopes(shaftFacts.getRopesHotbar() + shaftFacts.getRopesInventory() == 0);
      }

      if (Objects.equals(mineshaftRunState.isOutOfAscensionRopes(), true)) {
         mineshaftRunState.setExitReason(MineshaftEmergencyReason.NO_ROPE);
         return MineshaftTriageDecision.EMERGENCY;
      } else {
         boolean matched = shaftFacts.getCold() >= 95 || mineshaftRunState.isLeaveFailed();
         boolean matched2 = mineshaftRunState.isAscensionRopeInFlight(tick, shaftFacts) && shaftFacts.getCold() < 98;
         if (mineshaftPlanConfig.isEmergencyWarp() && matched && !matched2) {
            mineshaftRunState.setExitReason(shaftFacts.getCold() >= 95 ? MineshaftEmergencyReason.COLD : MineshaftEmergencyReason.LEAVE_FAILED);
            return MineshaftTriageDecision.EMERGENCY;
         } else if (mineshaftRunState.isLittlefootEscapeTriggered()) {
            mineshaftRunState.setExitReason(MineshaftEmergencyReason.LITTLEFOOT);
            return MineshaftTriageDecision.LEAVE;
         } else {
            List unhandledColdExposingMobs = MineshaftMobThreatEvaluator.INSTANCE.getUnhandledColdExposingMobs(shaftFacts, mineshaftRunState, mineshaftRunPhase, flag);
            mineshaftRunState.setExposedThreats(unhandledColdExposingMobs);
            MineshaftEmergencyReason mineshaftEmergencyReason;
            if (this.projectBaselineExitCold(shaftFacts) >= (double)mineshaftPlanConfig.getLeaveAtCold()) {
               mineshaftEmergencyReason = MineshaftEmergencyReason.LEAVE_AT;
            } else {
               Iterable iterable = unhandledColdExposingMobs;
               int idx = 0;

               for (Object item : iterable) {
                  MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
                  int index = MineshaftMobThreatEvaluator.INSTANCE.estimateColdDamageOverWindow(mineshaftMobFact.getKind());
                  idx += index;
               }

               mineshaftEmergencyReason = this.projectColdWithMobExposure(shaftFacts, idx) >= 95.0 ? MineshaftEmergencyReason.EXPOSED : (this.isSustainedLowHealth(shaftFacts, mineshaftRunState) ? MineshaftEmergencyReason.LOW_HEALTH : null);
            }

            MineshaftEmergencyReason mineshaftEmergencyReason2 = mineshaftEmergencyReason;
            mineshaftRunState.setExitReason(mineshaftEmergencyReason2);
            return mineshaftEmergencyReason2 == null ? MineshaftTriageDecision.STAY : MineshaftTriageDecision.LEAVE;
         }
      }
   }

   public final boolean isSustainedLowHealth(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
      Long lowHealthSinceTick = mineshaftRunState.getLowHealthSinceTick();
      boolean flag;
      if (lowHealthSinceTick != null) {
         long val = lowHealthSinceTick.longValue();
         flag = shaftFacts.getTick() - val >= 60L;
      } else {
         flag = false;
      }

      return flag;
   }
}
