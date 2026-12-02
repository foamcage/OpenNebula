package zip.nebula.client.feature.mining;

import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import zip.nebula.client.feature.mining.hotm.HotmMilestone;
import zip.nebula.client.feature.mining.hotm.HotmPerkAction;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderBalances;
import zip.nebula.client.feature.mining.hotm.HotmPowderCost;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmSnapshot;

public final class HotmUpgradeExecutor {
    public static final HotmUpgradeExecutor INSTANCE = new HotmUpgradeExecutor();

    public final boolean executeHotmUpgradeBatch(
        HotmPlan hotmPlan,
        HotmSnapshot hotmSnapshot,
        HotmPowderBalances hotmPowderBalances,
        int minLevels
    ) {
        if (!this.isUnknown(hotmPlan, hotmSnapshot)) {
            return true;
        }
        int remainingLevels = this.countRemainingUpgradeLevels(hotmPlan, hotmSnapshot);
        int requiredLevels = RangesKt.coerceAtLeast(
            Math.min(RangesKt.coerceAtLeast(minLevels, 1), remainingLevels),
            1
        );
        HotmSnapshot simSnapshot = hotmSnapshot;
        HotmPowderBalances simBalances = hotmPowderBalances;
        int totalLevels = 0;

        for (int step = 0; step < 512; step++) {
            HotmPerkAction action = this.selectNextHotmUpgrade(hotmPlan, simSnapshot, simBalances);
            if (action == null) {
                return false;
            }
            if (action instanceof HotmPerkAction.Unlock) {
                return true;
            }
            if (action instanceof HotmPerkAction.Upgrade upgrade) {
                if (upgrade.getStatType() == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                    return true;
                }
                totalLevels += upgrade.getLevelsToBuy();
                if (totalLevels >= requiredLevels) {
                    return true;
                }
                simBalances = simBalances.computeHotmPowderBalances(upgrade.getPowder(), upgrade.getCost());
                Map<String, Integer> updatedLevels = MapsKt.plus(
                    simSnapshot.getLevels(),
                    TuplesKt.to(upgrade.getStatType().getLabel(), upgrade.getOldLevel() + upgrade.getLevelsToBuy())
                );
                simSnapshot = HotmSnapshot.copyWithDefaults(
                    simSnapshot, 0, 0, null, null, updatedLevels, null, false, false, null, 495, null
                );
            }
        }
        return false;
    }

    public static boolean invokeWithDefaults(
        HotmUpgradeExecutor executor,
        HotmPlan hotmPlan,
        HotmSnapshot hotmSnapshot,
        HotmPowderBalances hotmPowderBalances,
        int minLevels,
        int mask,
        Object obj
    ) {
        int effectiveMinLevels = (mask & 8) != 0 ? 1 : minLevels;
        return executor.executeHotmUpgradeBatch(hotmPlan, hotmSnapshot, hotmPowderBalances, effectiveMinLevels);
    }

    public final boolean isUnknown(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
        return hotmSnapshot.isTokensKnown() && this.resolveIndex(hotmPlan, hotmSnapshot) == null;
    }

    public final Integer resolveIndex(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
        int maxPlannedTier = findMaxPlannedTier(hotmPlan);
        int boundedMaxTier = hotmSnapshot.isTierKnown()
            ? Math.min(maxPlannedTier, hotmSnapshot.getHotmTier())
            : maxPlannedTier;
        for (int tier = 1; tier <= boundedMaxTier; tier++) {
            if (!hotmSnapshot.getScannedTiers().contains(tier)) {
                return tier;
            }
        }
        return null;
    }

    public final HotmPerkAction selectNextHotmUpgrade(
        HotmPlan hotmPlan,
        HotmSnapshot hotmSnapshot,
        HotmPowderBalances hotmPowderBalances
    ) {
        HotmPerkAction unlockAction = this.findNextUnlockAction(hotmPlan, hotmSnapshot);
        if (unlockAction != null) {
            return unlockAction;
        }
        for (HotmPowderType powderType : HotmPowderType.values()) {
            long availablePowder = hotmPowderBalances.computeTimestamp(powderType);
            HotmPerkAction upgradeAction = this.findNextPowderUpgrade(
                hotmPlan,
                hotmSnapshot,
                powderType,
                availablePowder
            );
            if (upgradeAction != null) {
                return upgradeAction;
            }
        }
        return null;
    }

    public final boolean isMININGSPEEDEnum(HotmPerkId hotmPerkId, HotmSnapshot hotmSnapshot) {
        if (hotmPerkId == HotmPerkId.MINING_SPEED || hotmPerkId == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
            return true;
        }
        for (HotmPerkId candidate : HotmPerkId.values()) {
            if (hotmSnapshot.isPerkUnlocked(candidate) && hotmPerkId.canHandleHotmPerkId(candidate)) {
                return true;
            }
        }
        return false;
    }

    public static final Sequence resolveSequence(HotmPlan hotmPlan, HotmPowderType hotmPowderType) {
        return SequencesKt.map(
            CollectionsKt.asSequence(hotmPlan.resolveItems(hotmPowderType)),
            HotmUpgradeExecutor.PerkId.INSTANCE
        );
    }

    private int countRemainingUpgradeLevels(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
        int totalRemaining = 0;
        for (HotmPowderType powderType : HotmPowderType.values()) {
            totalRemaining += countRemainingLevelsForPowder(hotmPlan, hotmSnapshot, powderType);
        }
        return totalRemaining;
    }

    private static int countRemainingLevelsForPowder(
        HotmPlan hotmPlan,
        HotmSnapshot hotmSnapshot,
        HotmPowderType powderType
    ) {
        Map<HotmPerkId, Integer> simulatedLevels = new LinkedHashMap<>();
        int powderRemaining = 0;
        for (Object item : hotmPlan.resolveItems(powderType)) {
            HotmMilestone milestone = (HotmMilestone) item;
            HotmPerkId perk = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(milestone.getPerkId());
            if (perk == null || !hotmSnapshot.isPerkUnlocked(perk)) {
                continue;
            }
            if (perk == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                HotmPowderCost coreUpgrade = hotmSnapshot.getCoreUpgrade();
                HotmPowderType corePowder = coreUpgrade != null ? coreUpgrade.getPowder() : null;
                if (corePowder == powderType
                    && hotmSnapshot.getPerkLevel(HotmPerkId.CORE_OF_THE_MOUNTAIN) < milestone.getTargetLevel()) {
                    break;
                }
                continue;
            }
            Integer tracked = simulatedLevels.get(perk);
            int baseLevel = tracked != null ? tracked : RangesKt.coerceAtLeast(hotmSnapshot.getPerkLevel(perk), 1);
            if (milestone.getTargetLevel() > baseLevel) {
                powderRemaining += milestone.getTargetLevel() - baseLevel;
                simulatedLevels.put(perk, milestone.getTargetLevel());
            }
        }
        return powderRemaining;
    }

    private static int findMaxPlannedTier(HotmPlan hotmPlan) {
        int maxTier = 0;
        for (Object unlockObj : hotmPlan.getUnlocks()) {
            HotmPerkId perk = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary((String) unlockObj);
            if (perk != null) {
                maxTier = Math.max(maxTier, perk.getCount());
            }
        }
        for (HotmPowderType powderType : HotmPowderType.values()) {
            for (Object item : hotmPlan.resolveItems(powderType)) {
                HotmMilestone milestone = (HotmMilestone) item;
                HotmPerkId perk = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(milestone.getPerkId());
                if (perk != null) {
                    maxTier = Math.max(maxTier, perk.getCount());
                }
            }
        }
        return maxTier;
    }

    private HotmPerkAction findNextUnlockAction(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
        for (Object item : hotmPlan.getUnlocks()) {
            String perkId = (String) item;
            HotmPerkId perk = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(perkId);
            if (perk != null
                && !hotmSnapshot.isPerkUnlocked(perk)
                && hotmSnapshot.getAvailableTokens() >= perk.getCountFallback()
                && hotmSnapshot.getUnlockable().contains(perk.getLabel())
                && this.isMININGSPEEDEnum(perk, hotmSnapshot)) {
                return new HotmPerkAction.Unlock(perk, hotmSnapshot.getAvailableTokens());
            }
        }
        String coreLabel = HotmPerkId.CORE_OF_THE_MOUNTAIN.getLabel();
        if (hotmPlan.getUnlocks().contains(coreLabel)
            && !hotmSnapshot.isPerkUnlocked(HotmPerkId.CORE_OF_THE_MOUNTAIN)
            && hotmSnapshot.getUnlockable().contains(coreLabel)) {
            return new HotmPerkAction.Unlock(HotmPerkId.CORE_OF_THE_MOUNTAIN, hotmSnapshot.getAvailableTokens());
        }
        return null;
    }

    private HotmPerkAction findNextPowderUpgrade(
        HotmPlan hotmPlan,
        HotmSnapshot hotmSnapshot,
        HotmPowderType powderType,
        long availablePowder
    ) {
        for (Object item : hotmPlan.resolveItems(powderType)) {
            HotmMilestone milestone = (HotmMilestone) item;
            HotmPerkId perk = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(milestone.getPerkId());
            if (perk == null || !hotmSnapshot.isPerkUnlocked(perk)) {
                continue;
            }
            int currentLevel = hotmSnapshot.getPerkLevel(perk);
            int targetLevel = milestone.getTargetLevel();
            if (currentLevel >= targetLevel) {
                continue;
            }
            if (perk == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                HotmPowderCost coreUpgrade = hotmSnapshot.getCoreUpgrade();
                if (coreUpgrade == null || coreUpgrade.getPowder() != powderType) {
                    continue;
                }
                if (availablePowder >= coreUpgrade.getAmount()) {
                    return new HotmPerkAction.Upgrade(
                        HotmPerkId.CORE_OF_THE_MOUNTAIN,
                        currentLevel,
                        1,
                        coreUpgrade.getAmount(),
                        powderType
                    );
                }
                return null;
            }
            int effectiveLevel = RangesKt.coerceAtLeast(currentLevel, 1);
            Integer maxLevel = perk.getIndex();
            int clampedTarget = maxLevel != null ? Math.min(targetLevel, maxLevel) : targetLevel;
            if (effectiveLevel >= clampedTarget) {
                continue;
            }
            return buildStandardPerkUpgrade(perk, effectiveLevel, clampedTarget, availablePowder, powderType);
        }
        return null;
    }

    private static HotmPerkAction buildStandardPerkUpgrade(
        HotmPerkId perk,
        int effectiveLevel,
        int targetLevel,
        long availablePowder,
        HotmPowderType powderType
    ) {
        if (targetLevel - effectiveLevel >= 10) {
            long tenCost = perk.resolveTimestampForCount(effectiveLevel, effectiveLevel + 10);
            if (availablePowder >= tenCost) {
                return new HotmPerkAction.Upgrade(perk, effectiveLevel, 10, tenCost, powderType);
            }
        }
        long singleCost = perk.resolveTimestampForCount(effectiveLevel);
        if (availablePowder >= singleCost) {
            return new HotmPerkAction.Upgrade(perk, effectiveLevel, 1, singleCost, powderType);
        }
        return null;
    }

    public static final class PerkId extends PropertyReference1Impl {
        public static final HotmUpgradeExecutor.PerkId INSTANCE = new HotmUpgradeExecutor.PerkId();

        public PerkId() {
            super(HotmMilestone.class, "perkId", "getPerkId()Ljava/lang/String;", 0);
        }

        @Override
        public Object get(Object obj) {
            return ((HotmMilestone) obj).getPerkId();
        }
    }
}
