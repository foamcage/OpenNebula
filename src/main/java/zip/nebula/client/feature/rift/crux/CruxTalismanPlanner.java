package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;

public final class CruxTalismanPlanner {
   public static final CruxTalismanPlanner INSTANCE = new CruxTalismanPlanner();

   public final CruxMilestoneGoal resolveCruxMilestoneGoal(CruxPlanInput cruxPlanInput) {
      if (cruxPlanInput.getRiftTime() <= 30) {
         return cruxPlanInput.canRefill()
            ? CruxMilestoneGoal.Refill.INSTANCE
            : new CruxMilestoneGoal.Stop("Rift Time is still 30s or less after coming back to the Rift.");
      } else {
         if (cruxPlanInput.isTalismanMode()) {
            CruxTalismanState talisman = cruxPlanInput.getTalisman();
            if (talisman == null) {
               return new CruxMilestoneGoal.Stop("Couldn't read the Crux Talisman.");
            }

            CruxTalismanState cruxTalismanState = talisman;
            if (!cruxTalismanState.isEnabled()) {
               CruxMilestoneGoal cruxMilestoneGoal = this.resolveCruxMilestoneGoal(cruxPlanInput, cruxTalismanState);
               if (cruxMilestoneGoal != null) {
                  return cruxMilestoneGoal;
               }
            }
         }

         return this.resolveCruxMilestoneGoalNow(cruxPlanInput);
      }
   }

   private CruxMilestoneGoal resolveCruxMilestoneGoal(CruxPlanInput cruxPlanInput, CruxTalismanState cruxTalismanState) {
      Iterable progress = cruxTalismanState.getProgress();
      Collection list = new ArrayList();

      for (Object item : progress) {
         CruxProgress cruxProgress = (CruxProgress)item;
         if (!cruxProgress.isMaxed() && cruxPlanInput.getChecked().contains(cruxProgress.getMob()) && !cruxPlanInput.getUnavailable().contains(cruxProgress.getMob())) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Object sticky = cruxPlanInput.getSticky();
      if (sticky != null) {
         Pair pair = ((Pair) sticky);
         RiftCruxMobType riftCruxMobType = (RiftCruxMobType)pair.component1();
         int idx = ((Number)pair.component2()).intValue();
         Iterable iterable = list2;

         label101: {
            for (Object item2 : iterable) {
               CruxProgress cruxProgress2 = (CruxProgress)item2;
               if (cruxProgress2.getMob() == riftCruxMobType) {
                  sticky = item2;
                  break label101;
               }
            }

            sticky = null;
         }

         Object cruxProgress3 = (sticky);
         if (cruxProgress3 != null && ((CruxProgress) cruxProgress3).getGoal() == idx && INSTANCE.matchesCruxPlanInput(cruxPlanInput, riftCruxMobType)) {
            return new CruxMilestoneGoal.Hunt(riftCruxMobType, "Talisman milestone", idx);
         }
      }

      Iterable iterable2 = list2;
      Collection list3 = new ArrayList();

      for (Object item3 : iterable2) {
         CruxProgress cruxProgress4 = (CruxProgress)item3;
         if (INSTANCE.matchesCruxPlanInput(cruxPlanInput, cruxProgress4.getMob())) {
            list3.add(item3);
         }
      }

      List list4 = (List)list3;
      Iterable iterable3 = list4;
      Comparator milestonePriorityComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         CruxProgress cmpCruxProgress = (CruxProgress)_cmpA1;
         Comparable cmpCount = cmpCruxProgress.getCount();
         cmpCruxProgress = (CruxProgress)_cmpB1;
         Comparable cmpComparable = cmpCount;
         return ComparisonsKt.compareValues(cmpComparable, cmpCruxProgress.getCount());
      });
      CruxProgress cruxProgress5 = (CruxProgress)CollectionsKt.minWithOrNull(iterable3, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (milestonePriorityComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            CruxProgress cmpCruxProgress2 = (CruxProgress)_cmpA2;
            Comparable cmpComparable2 = ((Boolean)((cruxPlanInput).getInArea().invoke(cmpCruxProgress2.getMob()))).booleanValue() ? 0 : 1;
            cmpCruxProgress2 = (CruxProgress)_cmpB2;
            Comparable cmpComparable22 = cmpComparable2;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, ((Boolean)((cruxPlanInput).getInArea().invoke(cmpCruxProgress2.getMob()))).booleanValue() ? 0 : 1);
         }

         return cmpIdx2;
      }));
      if (cruxProgress5 != null) {
         return new CruxMilestoneGoal.Hunt(cruxProgress5.getMob(), "Talisman milestone", cruxProgress5.getGoal());
      } else if (!list2.isEmpty()) {
         return null;
      } else {
         CruxAccessoryTier cruxAccessoryTier = cruxTalismanState.getTier().getCruxAccessoryTier();
         if (cruxAccessoryTier == null) {
            return null;
         } else {
            CruxAccessoryTier cruxAccessoryTier2 = cruxAccessoryTier;
            RiftCruxMobType riftCruxMobType2 = cruxAccessoryTier2.getRiftCruxMobType();
            if (!cruxPlanInput.isAutoUpgrade() || !cruxPlanInput.getChecked().contains(riftCruxMobType2) || cruxPlanInput.getUnavailable().contains(riftCruxMobType2)) {
               return null;
            } else if (((Number)cruxPlanInput.getCruxCount().invoke(riftCruxMobType2)).intValue() >= cruxAccessoryTier2.getCountPrimary()) {
               return new CruxMilestoneGoal.Upgrade(cruxAccessoryTier2);
            } else {
               return this.matchesCruxPlanInput(cruxPlanInput, riftCruxMobType2) ? new CruxMilestoneGoal.Hunt(riftCruxMobType2, "Cruxes for the " + cruxAccessoryTier2.getLabel()) : null;
            }
         }
      }
   }

   private CruxMilestoneGoal resolveCruxMilestoneGoalNow(CruxPlanInput cruxPlanInput) {
      Iterable entries = RiftCruxMobType.getEntries();
      Collection list = new ArrayList();

      for (Object item : entries) {
         RiftCruxMobType riftCruxMobType = (RiftCruxMobType)item;
         if (cruxPlanInput.getChecked().contains(riftCruxMobType) && !cruxPlanInput.getUnavailable().contains(riftCruxMobType)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      if (list2.isEmpty()) {
         return new CruxMilestoneGoal.Stop("None of the checked crux mobs can be hunted.");
      } else {
         Iterable iterable = list2;
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item2 = it.next();
               RiftCruxMobType riftCruxMobType2 = (RiftCruxMobType)item2;
               if (!(Boolean)cruxPlanInput.getInArea().invoke(riftCruxMobType2)) {
                  continue;
               }

               obj = item2;
               break;
            }

         RiftCruxMobType riftCruxMobType3 = (RiftCruxMobType)obj;
         if (riftCruxMobType3 != null) {
            return new CruxMilestoneGoal.Hunt(riftCruxMobType3, "Checked mobs");
         } else {
            RiftCruxMobType current = cruxPlanInput.getCurrent();
            if (current != null) {
               RiftCruxMobType riftCruxMobType4 = list2.contains(current) && INSTANCE.matchesCruxPlanInput(cruxPlanInput, current) ? current : null;
               if (riftCruxMobType4 != null) {
                  return new CruxMilestoneGoal.Hunt(riftCruxMobType4, "Checked mobs");
               }
            }

            Iterable iterable2 = list2;
            Iterator it2 = iterable2.iterator();

            obj = null;
            while (it2.hasNext()) {
                  Object item3 = it2.next();
                  RiftCruxMobType riftCruxMobType5 = (RiftCruxMobType)item3;
                  if (!INSTANCE.matchesCruxPlanInput(cruxPlanInput, riftCruxMobType5)) {
                     continue;
                  }

                  obj = item3;
                  break;
               }

            RiftCruxMobType riftCruxMobType6 = (RiftCruxMobType)obj;
            if (riftCruxMobType6 != null) {
               return new CruxMilestoneGoal.Hunt(riftCruxMobType6, "Checked mobs");
            } else {
               return cruxPlanInput.canRefill()
                  ? CruxMilestoneGoal.Refill.INSTANCE
                  : new CruxMilestoneGoal.Stop("The checked crux mobs' areas need more Rift Time than a full timer has.");
            }
         }
      }
   }

   private boolean matchesCruxPlanInput(CruxPlanInput cruxPlanInput, RiftCruxMobType riftCruxMobType) {
      return (Boolean)cruxPlanInput.getInArea().invoke(riftCruxMobType)
         || !cruxPlanInput.getTimeLocked().contains(riftCruxMobType) && (riftCruxMobType.getCountPrimary() == 0 || cruxPlanInput.getRiftTime() >= riftCruxMobType.getCountPrimary() + 30);
   }


}
