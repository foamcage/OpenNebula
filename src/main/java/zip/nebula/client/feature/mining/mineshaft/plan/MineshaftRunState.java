package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.miningqol.core.CorpseShareState;

import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootTrackingState;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEmergencyReason;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobSnapshot;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftLootCounter;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepMetrics;
public final class MineshaftRunState {
   public final MineshaftSessionTracker corpseInventoryTracker = new MineshaftSessionTracker();
   public final HashMap corpseAttemptMap = new HashMap();
   public Integer preferredMineSlot;
   public int crystalsCollected;
   public final HashMap stepAttemptCounts = new HashMap();
   public final HashMap phaseRetryCounts = new HashMap();
   public final HashSet completedPhases = new HashSet();
   public Long lastAscensionRopeTick;
   public int ascensionRopeUses;
   public Boolean outOfAscensionRopes;
   public int leaveAttempts;
   public boolean leaveFailed;
   public long leaveFailedTick;
   public Long leaveStartTick;
   public Long emergencyLeaveStartTick;
   public Long lowHealthSinceTick;
   public MineshaftEmergencyReason exitReason;
   public List exposedThreats = CollectionsKt.emptyList();
   public boolean planReevaluated;
   public boolean planLocked;
   public final HashMap mobInteractionMap = new HashMap();
   public int lastProcessedDamageCount;
   public long defendCooldownUntilTick;
   public int defendDamageBaseline;
   public int shortcutRecoveryRetries;
   public int pathFallbackRetries;
   public int lastObservedFossilCount;
   public boolean silkEdgeSwapLogged;
   public boolean sweepDefendEligible;
   public boolean sweepDefendActive;
   public String sweepDefendBlockReason;
   public int sweepDefendCount;
   public long killStepTicks;
   public Integer activeKillTargetEntityId;
   public final HashMap killsByMobType = new HashMap();
   public final ArrayList killFailureLog = new ArrayList();
   public final LittlefootTrackingState fossilSearchState = new LittlefootTrackingState();
   public Integer activeFossilMobEntityId;
   public boolean littlefootEscapeTriggered;
   public boolean fossilCombatEngaged;
   public final ArrayList mobEngagementHistory = new ArrayList();
   public final MineshaftLootCounter fossilTracker = new MineshaftLootCounter();
   public final ArrayList navigationEventHistory = new ArrayList();
   public Long lastLeapStartTick;
   public double accumulatedSpeedDistance;
   public long speedSampleTicks;

   public final MineshaftSessionTracker getCorpseInventoryTracker() {
      return this.corpseInventoryTracker;
   }

   public final HashMap getCorpseAttemptMap() {
      return this.corpseAttemptMap;
   }

   public final Integer getPreferredMineSlot() {
      return this.preferredMineSlot;
   }

   public final void setPreferredMineSlot(Integer preferredMineSlot2) {
      this.preferredMineSlot = preferredMineSlot2;
   }

   public final int getCrystalsCollected() {
      return this.crystalsCollected;
   }

   public final void setCrystalsCollected(int crystalsCollected2) {
      this.crystalsCollected = crystalsCollected2;
   }

   public final HashMap getStepAttemptCounts() {
      return this.stepAttemptCounts;
   }

   public final HashMap getPhaseRetryCounts() {
      return this.phaseRetryCounts;
   }

   public final HashSet getCompletedPhases() {
      return this.completedPhases;
   }

   public final void setLastAscensionRopeTick(Long lastAscensionRopeTick2) {
      this.lastAscensionRopeTick = lastAscensionRopeTick2;
   }

   public final int getAscensionRopeUses() {
      return this.ascensionRopeUses;
   }

   public final void setAscensionRopeUses(int ascensionRopeUses2) {
      this.ascensionRopeUses = ascensionRopeUses2;
   }

   public final Boolean isOutOfAscensionRopes() {
      return this.outOfAscensionRopes;
   }

   public final void setOutOfAscensionRopes(Boolean outOfAscensionRopes2) {
      this.outOfAscensionRopes = outOfAscensionRopes2;
   }

   public final int getLeaveAttempts() {
      return this.leaveAttempts;
   }

   public final void setLeaveAttempts(int leaveAttempts2) {
      this.leaveAttempts = leaveAttempts2;
   }

   public final boolean isLeaveFailed() {
      return this.leaveFailed;
   }

   public final void setLeaveFailed(boolean leaveFailed2) {
      this.leaveFailed = leaveFailed2;
   }

   public final long getLeaveFailedTick() {
      return this.leaveFailedTick;
   }

   public final void setLeaveFailedTick(long leaveFailedTick2) {
      this.leaveFailedTick = leaveFailedTick2;
   }

   public final Long getLeaveStartTick() {
      return this.leaveStartTick;
   }

   public final void setLeaveStartTick(Long leaveStartTick2) {
      this.leaveStartTick = leaveStartTick2;
   }

   public final Long getEmergencyLeaveStartTick() {
      return this.emergencyLeaveStartTick;
   }

   public final void setEmergencyLeaveStartTick(Long emergencyLeaveStartTick2) {
      this.emergencyLeaveStartTick = emergencyLeaveStartTick2;
   }

   public final Long getLowHealthSinceTick() {
      return this.lowHealthSinceTick;
   }

   public final void setLowHealthSinceTick(Long lowHealthSinceTick2) {
      this.lowHealthSinceTick = lowHealthSinceTick2;
   }

   public final MineshaftEmergencyReason getExitReason() {
      return this.exitReason;
   }

   public final void setExitReason(MineshaftEmergencyReason exitReason2) {
      this.exitReason = exitReason2;
   }

   public final List getExposedThreats() {
      return this.exposedThreats;
   }

   public final void setExposedThreats(List exposedThreats2) {
      this.exposedThreats = exposedThreats2;
   }

   public final boolean isPlanReevaluated() {
      return this.planReevaluated;
   }

   public final void setPlanReevaluated(boolean planReevaluated2) {
      this.planReevaluated = planReevaluated2;
   }

   public final boolean isPlanLocked() {
      return this.planLocked;
   }

   public final void setPlanLocked(boolean planLocked2) {
      this.planLocked = planLocked2;
   }

   public final HashMap getMobInteractionMap() {
      return this.mobInteractionMap;
   }

   public final int getLastProcessedDamageCount() {
      return this.lastProcessedDamageCount;
   }

   public final void setLastProcessedDamageCount(int lastProcessedDamageCount2) {
      this.lastProcessedDamageCount = lastProcessedDamageCount2;
   }

   public final long getDefendCooldownUntilTick() {
      return this.defendCooldownUntilTick;
   }

   public final void setDefendCooldownUntilTick(long defendCooldownUntilTick2) {
      this.defendCooldownUntilTick = defendCooldownUntilTick2;
   }

   public final int getDefendDamageBaseline() {
      return this.defendDamageBaseline;
   }

   public final void setDefendDamageBaseline(int defendDamageBaseline2) {
      this.defendDamageBaseline = defendDamageBaseline2;
   }

   public final int getShortcutRecoveryRetries() {
      return this.shortcutRecoveryRetries;
   }

   public final void setShortcutRecoveryRetries(int shortcutRecoveryRetries2) {
      this.shortcutRecoveryRetries = shortcutRecoveryRetries2;
   }

   public final int getPathFallbackRetries() {
      return this.pathFallbackRetries;
   }

   public final void setPathFallbackRetries(int pathFallbackRetries2) {
      this.pathFallbackRetries = pathFallbackRetries2;
   }

   public final int getLastObservedFossilCount() {
      return this.lastObservedFossilCount;
   }

   public final void setLastObservedFossilCount(int lastObservedFossilCount2) {
      this.lastObservedFossilCount = lastObservedFossilCount2;
   }

   public final boolean isSilkEdgeSwapLogged() {
      return this.silkEdgeSwapLogged;
   }

   public final void setSilkEdgeSwapLogged(boolean silkEdgeSwapLogged2) {
      this.silkEdgeSwapLogged = silkEdgeSwapLogged2;
   }

   public final boolean isSweepDefendEligible() {
      return this.sweepDefendEligible;
   }

   public final void setSweepDefendEligible(boolean sweepDefendEligible2) {
      this.sweepDefendEligible = sweepDefendEligible2;
   }

   public final boolean isSweepDefendActive() {
      return this.sweepDefendActive;
   }

   public final void setSweepDefendActive(boolean sweepDefendActive2) {
      this.sweepDefendActive = sweepDefendActive2;
   }

   public final String getSweepDefendBlockReason() {
      return this.sweepDefendBlockReason;
   }

   public final void setSweepDefendBlockReason(String sweepDefendBlockReason2) {
      this.sweepDefendBlockReason = sweepDefendBlockReason2;
   }

   public final int getSweepDefendCount() {
      return this.sweepDefendCount;
   }

   public final void setSweepDefendCount(int sweepDefendCount2) {
      this.sweepDefendCount = sweepDefendCount2;
   }

   public final long getKillStepTicks() {
      return this.killStepTicks;
   }

   public final void setKillStepTicks(long killStepTicks2) {
      this.killStepTicks = killStepTicks2;
   }

   public final Integer getActiveKillTargetEntityId() {
      return this.activeKillTargetEntityId;
   }

   public final void setActiveKillTargetEntityId(Integer activeKillTargetEntityId2) {
      this.activeKillTargetEntityId = activeKillTargetEntityId2;
   }

   public final HashMap getKillsByMobType() {
      return this.killsByMobType;
   }

   public final ArrayList getKillFailureLog() {
      return this.killFailureLog;
   }

   public final LittlefootTrackingState getFossilSearchState() {
      return this.fossilSearchState;
   }

   public final Integer getActiveFossilMobEntityId() {
      return this.activeFossilMobEntityId;
   }

   public final void setActiveFossilMobEntityId(Integer activeFossilMobEntityId2) {
      this.activeFossilMobEntityId = activeFossilMobEntityId2;
   }

   public final boolean isLittlefootEscapeTriggered() {
      return this.littlefootEscapeTriggered;
   }

   public final void setLittlefootEscapeTriggered(boolean littlefootEscapeTriggered2) {
      this.littlefootEscapeTriggered = littlefootEscapeTriggered2;
   }

   public final boolean isFossilCombatEngaged() {
      return this.fossilCombatEngaged;
   }

   public final void setFossilCombatEngaged(boolean fossilCombatEngaged2) {
      this.fossilCombatEngaged = fossilCombatEngaged2;
   }

   public final ArrayList getMobEngagementHistory() {
      return this.mobEngagementHistory;
   }

   public final MineshaftLootCounter getFossilTracker() {
      return this.fossilTracker;
   }

   public final ArrayList getNavigationEventHistory() {
      return this.navigationEventHistory;
   }

   public final Long getLastLeapStartTick() {
      return this.lastLeapStartTick;
   }

   public final void setLastLeapStartTick(Long lastLeapStartTick2) {
      this.lastLeapStartTick = lastLeapStartTick2;
   }

   public final double getAccumulatedSpeedDistance() {
      return this.accumulatedSpeedDistance;
   }

   public final void setAccumulatedSpeedDistance(double accumulatedSpeedDistance2) {
      this.accumulatedSpeedDistance = accumulatedSpeedDistance2;
   }

   public final long getSpeedSampleTicks() {
      return this.speedSampleTicks;
   }

   public final void setSpeedSampleTicks(long speedSampleTicks2) {
      this.speedSampleTicks = speedSampleTicks2;
   }

   public final double getAverageBlocksPerSecond(double doubleVal) {
      return this.speedSampleTicks >= 60L ? this.accumulatedSpeedDistance / (double)this.speedSampleTicks * 20.0 : doubleVal;
   }

   public final MineshaftRunCounters getOrCreateCorpseAttempt(ShaftPoint shaftPoint) {
      Map corpseAttemptMap2 = this.corpseAttemptMap;
      Object obj = corpseAttemptMap2.get(shaftPoint);
      Object item;
      if (obj == null) {
         MineshaftRunCounters mineshaftRunCounters = new MineshaftRunCounters();
         corpseAttemptMap2.put(shaftPoint, mineshaftRunCounters);
         item = mineshaftRunCounters;
      } else {
         item = obj;
      }

      return (MineshaftRunCounters)item;
   }

   public final MineshaftTourContext getOrCreateMobState(int idx) {
      Map mobInteractionMap2 = this.mobInteractionMap;
      Integer intVal = idx;
      Object obj = mobInteractionMap2.get(intVal);
      Object item;
      if (obj == null) {
         MineshaftTourContext mineshaftTourContext = new MineshaftTourContext();
         mobInteractionMap2.put(intVal, mineshaftTourContext);
         item = mineshaftTourContext;
      } else {
         item = obj;
      }

      return (MineshaftTourContext)item;
   }

   public final void recordMobEngagement(MineshaftMobSnapshot mineshaftMobSnapshot) {
      if (this.mobEngagementHistory.size() < 80) {
         this.mobEngagementHistory.add(mineshaftMobSnapshot);
      }
   }

   public final void recordNavigationEvent(MineshaftStepMetrics mineshaftStepMetrics) {
      if (this.navigationEventHistory.size() < 40) {
         this.navigationEventHistory.add(mineshaftStepMetrics);
      }
   }

   public final boolean isAscensionRopeInFlight(long longVal, ShaftFacts shaftFacts) {
      if (this.lastAscensionRopeTick != null) {
         long lastAscensionRopeTick2 = this.lastAscensionRopeTick;
         return (longVal - lastAscensionRopeTick2 < 60L) || (shaftFacts.getTransfer() == CorpseShareState.SENDING && shaftFacts.getTransferTick() >= lastAscensionRopeTick2 && longVal - lastAscensionRopeTick2 < 600L);
      } else {
         return false;
      }
   }

}
