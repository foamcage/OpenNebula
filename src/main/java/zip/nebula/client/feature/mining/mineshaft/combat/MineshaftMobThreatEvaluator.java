package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPhase;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTourContext;
public final class MineshaftMobThreatEvaluator {

    public static final MineshaftMobThreatEvaluator INSTANCE = new MineshaftMobThreatEvaluator();

    public static final Set DEFENDABLE_MOB_TYPES;

    public static final Map MOB_COLD_PROFILES;

    public final boolean hasRecentlyHitPlayer(MineshaftMobFact mineshaftMobFact, long longVal) {
        Long shotTick = mineshaftMobFact.getShotTick();
        if (shotTick != null) {
            long val = shotTick;
            return longVal - val <= 100L;
        } else {
            return false;
        }
    }

    public final boolean isImmediateThreat(MineshaftMobFact mineshaftMobFact, long longVal) {
        if (!mineshaftMobFact.isTracked() || !mineshaftMobFact.isEnabled() || !DEFENDABLE_MOB_TYPES.contains(mineshaftMobFact.getKind())) {
            return false;
        } else if (this.hasRecentlyHitPlayer(mineshaftMobFact, longVal)) {
            return true;
        } else {
            return mineshaftMobFact.getKind() == MineshaftMobType.MAGE ? mineshaftMobFact.getReach() <= 10.0 && mineshaftMobFact.isClearLine() : mineshaftMobFact.getReach() <= 5.0;
        }
    }

    public final int estimateColdDamageOverWindow(MineshaftMobType mineshaftMobType) {
        MineshaftMobThreatEvaluator.DefenderDamageProfile value = (MineshaftMobThreatEvaluator.DefenderDamageProfile) MapsKt.getValue(MOB_COLD_PROFILES, mineshaftMobType);
        return value.getAttackInterval() * ((80 + value.getDamagePerHit() - 1) / value.getDamagePerHit());
    }

    public final boolean isExposingPlayerToCold(MineshaftMobFact mineshaftMobFact, long longVal) {
        if (mineshaftMobFact.isTracked() && mineshaftMobFact.isEnabled()) {
            return switch(mineshaftMobFact.getKind()) {
                case LITTLEFOOT ->
                    mineshaftMobFact.isAngered() && mineshaftMobFact.getReach() <= 12.0;
                case MAGE ->
                    mineshaftMobFact.getReach() <= 10.0 && mineshaftMobFact.isClearLine() || this.hasRecentlyHitPlayer(mineshaftMobFact, longVal);
                default ->
                    mineshaftMobFact.getReach() <= 6.0 || this.hasRecentlyHitPlayer(mineshaftMobFact, longVal);
            };
        } else {
            return false;
        }
    }

    public final List getColdExposingMobs(ShaftFacts shaftFacts) {
        Iterable mobs = shaftFacts.getMobs();
        Collection list = new ArrayList();
        for (Object item : mobs) {
            MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
            if (INSTANCE.isExposingPlayerToCold(mineshaftMobFact, shaftFacts.getTick())) {
                list.add(item);
            }
        }
        return (List) list;
    }

    public final int calculateTotalColdExposure(ShaftFacts shaftFacts) {
        Iterable coldExposingMobs = this.getColdExposingMobs(shaftFacts);
        int idx = 0;
        for (Object item : coldExposingMobs) {
            MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
            int index = INSTANCE.estimateColdDamageOverWindow(mineshaftMobFact.getKind());
            idx += index;
        }
        return idx;
    }

    public final int countTrackedThreatMobs(ShaftFacts shaftFacts) {
        Iterable mobs = shaftFacts.getMobs();
        int idx;
        if (mobs instanceof Collection && ((Collection) mobs).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : mobs) {
                MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
                if (mineshaftMobFact.isKilled()) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        return idx;
    }

    public final boolean isDefendableMobType(MineshaftMobType mineshaftMobType) {
        return DEFENDABLE_MOB_TYPES.contains(mineshaftMobType);
    }

    public final boolean hasRecentHitOrRecordedAggro(MineshaftMobFact mineshaftMobFact, MineshaftRunState mineshaftRunState, long longVal) {
        boolean flag = false;
        Long shotTick = mineshaftMobFact.getShotTick();
        boolean matched;
        if (shotTick != null) {
            long val = shotTick.longValue();
            matched = longVal - val <= 100L;
        } else {
            matched = false;
        }
        if (!matched) {
            label47: {
                MineshaftTourContext mineshaftTourContext = (MineshaftTourContext) mineshaftRunState.getMobInteractionMap().get(mineshaftMobFact.getId());
                if (mineshaftTourContext != null) {
                    shotTick = mineshaftTourContext.getTimestamp();
                    if (shotTick != null) {
                        long val2 = shotTick.longValue();
                        flag = longVal - val2 <= 100L;
                        break label47;
                    }
                }
                flag = false;
            }
            if (!flag) {
                return false;
            }
        }
        return true;
    }

    public final boolean isEligibleToEngage(MineshaftMobFact mineshaftMobFact, MineshaftRunState mineshaftRunState, long longVal) {
        if (mineshaftMobFact.getReach() <= 3.0 && mineshaftMobFact.isClearLine()) {
            return true;
        } else {
            MineshaftTourContext mineshaftTourContext = (MineshaftTourContext) mineshaftRunState.getMobInteractionMap().get(mineshaftMobFact.getId());
            if (mineshaftTourContext == null) {
                return true;
            } else {
                MineshaftTourContext mineshaftTourContext2 = mineshaftTourContext;
                return (this.hasRecentHitOrRecordedAggro(mineshaftMobFact, mineshaftRunState, longVal) && !mineshaftTourContext2.isPrimaryEnabled()) || (!mineshaftTourContext2.isPrimaryEnabled() && mineshaftTourContext2.getPrimaryTimestamp() <= longVal);
            }
        }
    }

    public final boolean shouldDefendAgainstMob(MineshaftMobFact mineshaftMobFact, MineshaftRunState mineshaftRunState, long longVal) {
        if (this.isImmediateThreat(mineshaftMobFact, longVal) && this.isEligibleToEngage(mineshaftMobFact, mineshaftRunState, longVal) && mineshaftMobFact.getReach() <= 11.0) {
            MineshaftTourContext mineshaftTourContext = (MineshaftTourContext) mineshaftRunState.getMobInteractionMap().get(mineshaftMobFact.getId());
            if (!(mineshaftTourContext != null) || (!mineshaftTourContext.isEnabled())) {
                return true;
            }
        }
        return false;
    }

    public final boolean hasAnyDefendableThreat(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
        Iterable mobs = shaftFacts.getMobs();
        boolean flag;
        if (mobs instanceof Collection && ((Collection) mobs).isEmpty()) {
            flag = false;
        } else {
            Iterator it = mobs.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) obj;
                if (INSTANCE.shouldDefendAgainstMob(mineshaftMobFact, mineshaftRunState, shaftFacts.getTick())) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public final void recordIncomingMobHit(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
        if (shaftFacts.getMobHits() > mineshaftRunState.getLastProcessedDamageCount()) {
            mineshaftRunState.setLastProcessedDamageCount(shaftFacts.getMobHits());
            Iterable mobs = shaftFacts.getMobs();
            Iterator it = mobs.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item = it.next();
                MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
                int id = mineshaftMobFact.getId();
                Integer lastHitMob = shaftFacts.getLastHitMob();
                if (lastHitMob != null && id == lastHitMob) {
                    obj = item;
                    break;
                }
            }
            obj = (MineshaftMobFact) obj;
            if ((MineshaftMobFact) obj != null) {
                MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) obj;
                MineshaftTourContext orCreateMobState = mineshaftRunState.getOrCreateMobState(mineshaftMobFact2.getId());
                Long lastHitTick = shaftFacts.getLastHitTick();
                if (lastHitTick == null) {
                    lastHitTick = shaftFacts.getTick();
                }
                orCreateMobState.setTimestamp(lastHitTick);
                if (!(mineshaftMobFact2.getReach() > 3.0)) {
                    orCreateMobState.setPrimaryEnabled(false);
                    orCreateMobState.setPrimaryTimestamp(0L);
                }
            }
        }
    }

    public final void recordEngageFailure(MineshaftRunState mineshaftRunState, int idx, long longVal, String str) {
        MineshaftTourContext orCreateMobState = mineshaftRunState.getOrCreateMobState(idx);
        int count = orCreateMobState.getCount();
        orCreateMobState.setCount(count + 1);
        orCreateMobState.setText(str);
        orCreateMobState.setPrimaryTimestamp(longVal + 200L);
        orCreateMobState.setPrimaryEnabled(orCreateMobState.getCount() >= 2);
    }

    public final boolean canBeHandledByDefend(MineshaftMobFact mineshaftMobFact, MineshaftRunState mineshaftRunState, long longVal) {
        if (this.isDefendableMobType(mineshaftMobFact.getKind()) && this.isEligibleToEngage(mineshaftMobFact, mineshaftRunState, longVal) && mineshaftMobFact.getReach() <= 11.0) {
            MineshaftTourContext mineshaftTourContext = (MineshaftTourContext) mineshaftRunState.getMobInteractionMap().get(mineshaftMobFact.getId());
            if (!(mineshaftTourContext != null) || (!mineshaftTourContext.isEnabled())) {
                return true;
            }
        }
        return false;
    }

    public final List getUnhandledColdExposingMobs(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState, MineshaftRunPhase mineshaftRunPhase, boolean flag) {
        List coldExposingMobs = this.getColdExposingMobs(shaftFacts);
        if (mineshaftRunPhase == MineshaftRunPhase.RUNNING && !mineshaftRunState.getCompletedPhases().contains(MineshaftCombatRole.DEFEND)) {
            if (!flag || mineshaftRunState.isSweepDefendEligible() && !mineshaftRunState.isSweepDefendActive()) {
                Iterable iterable = coldExposingMobs;
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    int idx;
                    label77: {
                        label76: {
                            MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
                            if (!INSTANCE.canBeHandledByDefend(mineshaftMobFact, mineshaftRunState, shaftFacts.getTick())) {
                                idx = mineshaftMobFact.getId();
                                Integer activeKillTargetEntityId = mineshaftRunState.getActiveKillTargetEntityId();
                                if (activeKillTargetEntityId == null) {
                                    break label76;
                                }
                                if (idx != activeKillTargetEntityId) {
                                    break label76;
                                }
                            }
                            idx = 0;
                            break label77;
                        }
                        idx = 1;
                    }
                    if (((idx) != 0)) {
                        list.add(item);
                    }
                }
                return (List) list;
            } else {
                Iterable iterable2 = coldExposingMobs;
                Collection list2 = new ArrayList();
                for (Object item2 : iterable2) {
                    int index;
                    label64: {
                        label106: {
                            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) item2;
                            index = mineshaftMobFact2.getId();
                            Integer activeKillTargetEntityId2 = mineshaftRunState.getActiveKillTargetEntityId();
                            if (activeKillTargetEntityId2 == null || index != activeKillTargetEntityId2) {
                                index = mineshaftMobFact2.getId();
                                activeKillTargetEntityId2 = mineshaftRunState.getActiveFossilMobEntityId();
                                if (activeKillTargetEntityId2 == null) {
                                    break label106;
                                }
                                if (index != activeKillTargetEntityId2) {
                                    break label106;
                                }
                            }
                            index = 0;
                            break label64;
                        }
                        index = 1;
                    }
                    if (((index) != 0)) {
                        list2.add(item2);
                    }
                }
                return (List) list2;
            }
        } else {
            return coldExposingMobs;
        }
    }

    static {
        MineshaftMobType[] mineshaftMobTypes = new MineshaftMobType[] { MineshaftMobType.BOWMAN, MineshaftMobType.CAVER, MineshaftMobType.MUTT, MineshaftMobType.MAGE };
        DEFENDABLE_MOB_TYPES = SetsKt.setOf(mineshaftMobTypes);
        Pair[] pairs = new Pair[] { TuplesKt.to(MineshaftMobType.MUTT, new MineshaftMobThreatEvaluator.DefenderDamageProfile(2, 13)), TuplesKt.to(MineshaftMobType.CAVER, new MineshaftMobThreatEvaluator.DefenderDamageProfile(2, 13)), TuplesKt.to(MineshaftMobType.MAGE, new MineshaftMobThreatEvaluator.DefenderDamageProfile(1, 24)), TuplesKt.to(MineshaftMobType.BOWMAN, new MineshaftMobThreatEvaluator.DefenderDamageProfile(1, 13)), TuplesKt.to(MineshaftMobType.LITTLEFOOT, new MineshaftMobThreatEvaluator.DefenderDamageProfile(5, 38)), TuplesKt.to(MineshaftMobType.UNKNOWN, new MineshaftMobThreatEvaluator.DefenderDamageProfile(2, 13)) };
        MOB_COLD_PROFILES = MapsKt.mapOf(pairs);
    }

    

   public final static class DefenderDamageProfile {
      public final int attackInterval;
      public final int damagePerHit;

      public DefenderDamageProfile(int attackInterval2, int damagePerHit2) {
         this.attackInterval = attackInterval2;
         this.damagePerHit = damagePerHit2;
      }

      public final int getAttackInterval() {
         return this.attackInterval;
      }

      public final int getDamagePerHit() {
         return this.damagePerHit;
      }
   }
}
