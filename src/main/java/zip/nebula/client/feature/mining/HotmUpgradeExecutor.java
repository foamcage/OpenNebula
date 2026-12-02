package zip.nebula.client.feature.mining;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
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
      HotmPlan hotmPlan, HotmSnapshot hotmSnapshot, HotmPowderBalances hotmPowderBalances, int idx
   ) {
      if (!this.isUnknown(hotmPlan, hotmSnapshot)) {
         return true;
      }
      int remainingLevels = this.resolveCount(hotmPlan, hotmSnapshot);
      int requiredLevels = RangesKt.coerceAtLeast(Math.min(RangesKt.coerceAtLeast(idx, 1), remainingLevels), 1);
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
            Map updatedLevels = MapsKt.plus(
               simSnapshot.getLevels(),
               TuplesKt.to(upgrade.getStatType().getLabel(), upgrade.getOldLevel() + upgrade.getLevelsToBuy())
            );
            simSnapshot = HotmSnapshot.copyWithDefaults(simSnapshot, 0, 0, null, null, updatedLevels, null, false, false, null, 495, null);
         }
      }

      return false;
   }

   public static boolean invokeWithDefaults(
      HotmUpgradeExecutor hotmUpgradeExecutor, HotmPlan hotmPlan, HotmSnapshot hotmSnapshot, HotmPowderBalances hotmPowderBalances, int idx, int index, Object obj
   ) {
      if ((index & 8) != 0) {
         idx = 1;
      }

      return hotmUpgradeExecutor.executeHotmUpgradeBatch(hotmPlan, hotmSnapshot, hotmPowderBalances, idx);
   }

   private int resolveCount(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
      HotmPerkId CORE_OF_THE_MOUNTAIN = HotmPerkId.CORE_OF_THE_MOUNTAIN;
      Iterable entries = HotmPowderType.getEntries();
      int idx = 0;

      for (Object item : entries) {
         HotmPowderType hotmPowderType = (HotmPowderType)item;
         Map map = new LinkedHashMap();
         int index = 0;

         for (HotmMilestone hotmMilestone : ((Iterable<HotmMilestone>)(hotmPlan.resolveItems(hotmPowderType)))) {
            HotmPerkId hotmPerkId = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(hotmMilestone.getPerkId());
            if (hotmPerkId != null) {
               HotmPerkId hotmPerkId2 = hotmPerkId;
               if (hotmSnapshot.isPerkUnlocked(hotmPerkId2)) {
                  if (hotmPerkId2 == CORE_OF_THE_MOUNTAIN) {
                     HotmPowderCost coreUpgrade = hotmSnapshot.getCoreUpgrade();
                     if ((coreUpgrade != null ? coreUpgrade.getPowder() : null) == hotmPowderType && hotmSnapshot.getPerkLevel(CORE_OF_THE_MOUNTAIN) < hotmMilestone.getTargetLevel()) {
                        break;
                     }
                  } else {
                     Integer intVal = (Integer)map.get(hotmPerkId2);
                     int index2 = intVal != null ? intVal : RangesKt.coerceAtLeast(hotmSnapshot.getPerkLevel(hotmPerkId2), 1);
                     if (hotmMilestone.getTargetLevel() > index2) {
                        index += hotmMilestone.getTargetLevel() - index2;
                        map.put(hotmPerkId2, hotmMilestone.getTargetLevel());
                     }
                  }
               }
            }
         }

         idx += index;
      }

      return idx;
   }

   public final boolean isUnknown(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
      return hotmSnapshot.isTokensKnown() && this.resolveIndex(hotmPlan, hotmSnapshot) == null;
   }

   public final Integer resolveIndex(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
      Sequence sequence = SequencesKt.plus(
         CollectionsKt.asSequence(hotmPlan.getUnlocks()),
         SequencesKt.flatMap(CollectionsKt.asSequence(HotmPowderType.getEntries()), ((kotlin.jvm.functions.Function1) hotmPowderType -> HotmUpgradeExecutor.resolveSequence(hotmPlan, (HotmPowderType) hotmPowderType)))
      );
      Iterator it = SequencesKt.mapNotNull(sequence, ((kotlin.jvm.functions.Function1) (_a0) -> ((HotmPerkId.CompanionHandler)(HotmPerkId.Companion)).resolveHotmPerkIdForLabelPrimary(((java.lang.String) _a0)))).iterator();
      Comparable comparable;
      if (!it.hasNext()) {
         comparable = null;
      } else {
         HotmPerkId hotmPerkId = (HotmPerkId)it.next();
         Comparable count = hotmPerkId.getCount();

         while (it.hasNext()) {
            HotmPerkId hotmPerkId2 = (HotmPerkId)it.next();
            Comparable count2 = hotmPerkId2.getCount();
            if (count.compareTo(count2) < 0) {
               count = count2;
            }
         }

         comparable = count;
      }

      int idx = (Integer)comparable != null ? (Integer)comparable : 0;
      int index = hotmSnapshot.isTierKnown() ? Math.min(idx, hotmSnapshot.getHotmTier()) : idx;
      Iterable intRange = new IntRange(1, index);
      Iterator it2 = intRange.iterator();

      comparable = null;
      while (it2.hasNext()) {
            Object obj = it2.next();
            int index2 = ((Number)obj).intValue();
            if (hotmSnapshot.getScannedTiers().contains(index2)) {
               continue;
            }

            comparable = (Comparable)obj;
            break;
         }

      return (Integer)comparable;
   }

   public final HotmPerkAction selectNextHotmUpgrade(
      HotmPlan hotmPlan, HotmSnapshot hotmSnapshot, HotmPowderBalances hotmPowderBalances
   ) {
      Sequence unlockPerks = SequencesKt.mapNotNull(
         CollectionsKt.asSequence(hotmPlan.getUnlocks()),
         id -> HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary((String)id)
      );
      Iterator unlockIt = unlockPerks.iterator();
      while (unlockIt.hasNext()) {
         HotmPerkId perk = (HotmPerkId)unlockIt.next();
         if (!hotmSnapshot.isPerkUnlocked(perk)
            && hotmSnapshot.getAvailableTokens() >= perk.getCountFallback()
            && hotmSnapshot.getUnlockable().contains(perk.getLabel())
            && this.isMININGSPEEDEnum(perk, hotmSnapshot)) {
            return new HotmPerkAction.Unlock(perk, hotmSnapshot.getAvailableTokens());
         }
      }

      if (hotmPlan.getUnlocks().contains(HotmPerkId.CORE_OF_THE_MOUNTAIN.getLabel())
         && !hotmSnapshot.isPerkUnlocked(HotmPerkId.CORE_OF_THE_MOUNTAIN)
         && hotmSnapshot.getUnlockable().contains(HotmPerkId.CORE_OF_THE_MOUNTAIN.getLabel())) {
         return new HotmPerkAction.Unlock(HotmPerkId.CORE_OF_THE_MOUNTAIN, hotmSnapshot.getAvailableTokens());
      }

      for (Object powderEntry : HotmPowderType.getEntries()) {
         HotmPowderType powderType = (HotmPowderType)powderEntry;
         long availablePowder = hotmPowderBalances.computeTimestamp(powderType);
         for (HotmMilestone milestone : (Iterable<HotmMilestone>)hotmPlan.resolveItems(powderType)) {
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
               if (coreUpgrade != null && coreUpgrade.getPowder() == powderType) {
                  if (availablePowder >= coreUpgrade.getAmount()) {
                     return new HotmPerkAction.Upgrade(HotmPerkId.CORE_OF_THE_MOUNTAIN, currentLevel, 1, coreUpgrade.getAmount(), powderType);
                  }
                  break;
               }
               continue;
            }
            int effectiveLevel = RangesKt.coerceAtLeast(currentLevel, 1);
            Integer maxLevel = perk.getIndex();
            if (maxLevel != null) {
               targetLevel = Math.min(targetLevel, maxLevel);
            }
            if (effectiveLevel >= targetLevel) {
               continue;
            }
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
            break;
         }
      }

      return null;
   }

   public final boolean isMININGSPEEDEnum(HotmPerkId hotmPerkId, HotmSnapshot hotmSnapshot) {
      if (hotmPerkId != HotmPerkId.MINING_SPEED && hotmPerkId != HotmPerkId.CORE_OF_THE_MOUNTAIN) {
         Iterable entries = HotmPerkId.getEntries();
         boolean flag;
         if (entries instanceof Collection && ((Collection)entries).isEmpty()) {
            flag = false;
         } else {
            Iterator it = entries.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               HotmPerkId hotmPerkId2 = (HotmPerkId)obj;
               if (hotmSnapshot.isPerkUnlocked(hotmPerkId2) && hotmPerkId.canHandleHotmPerkId(hotmPerkId2)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      } else {
         return true;
      }
   }

   public static final Sequence resolveSequence(HotmPlan hotmPlan, HotmPowderType hotmPowderType) {
      return SequencesKt.map(CollectionsKt.asSequence(hotmPlan.resolveItems(hotmPowderType)), HotmUpgradeExecutor.PerkId.INSTANCE);
   }

public static final class PerkId extends PropertyReference1Impl {
      public static final HotmUpgradeExecutor.PerkId INSTANCE = new HotmUpgradeExecutor.PerkId();

      public PerkId() {
         super(HotmMilestone.class, "perkId", "getPerkId()Ljava/lang/String;", 0);
      }

      @Override
      public Object get(Object obj) {
         return ((HotmMilestone)obj).getPerkId();
      }
   }
}
