package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftBuffItemType;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCrystalType;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction;
public final class MineshaftPlanSummary {
   public static final MineshaftPlanSummary INSTANCE = new MineshaftPlanSummary();

   public final MineshaftRunPlan resolveEntry(ShaftFacts shaftFacts, MineshaftPlanConfig mineshaftPlanConfig) {
      return this.findEntry(this.resolveEntrySecondary(shaftFacts, mineshaftPlanConfig), shaftFacts);
   }

   private MineshaftRunPlan resolveEntrySecondary(ShaftFacts shaftFacts, MineshaftPlanConfig mineshaftPlanConfig) {
      MineshaftCode code = shaftFacts.getCode();
      if (code != null) {
         MineshaftCrystalType shaftType = code.getShaftType();
         if (shaftType != null) {
            MineshaftCrystalType mineshaftCrystalType = shaftType;
            if (mineshaftCrystalType == MineshaftCrystalType.VANGUARD && !mineshaftPlanConfig.isRunVanguard()) {
               return this.resolveEntryAlt(shaftFacts, mineshaftPlanConfig);
            }

            if (mineshaftCrystalType == MineshaftCrystalType.LITTLEFOOT) {
               if (!mineshaftPlanConfig.isKillLittlefoot()) {
                  return invokeWithDefaults(this, shaftFacts, mineshaftPlanConfig, mineshaftCrystalType.getLabelPrimary(), false, 8, null);
               }

               MineshaftStepAction[] mineshaftStepActions = new MineshaftStepAction[]{
                  MineshaftStepAction.Prepare.INSTANCE,
                  invokeWithDefaults(this, shaftFacts, mineshaftPlanConfig, false, 4, null),
                  MineshaftStepAction.Littlefoot.INSTANCE,
                  MineshaftStepAction.Leave.INSTANCE
               };
               return new MineshaftRunPlan("Littlefoot", CollectionsKt.listOf(mineshaftStepActions), mineshaftCrystalType.getLabelPrimary());
            }

            Integer intVal = (Integer)mineshaftPlanConfig.getMineAtLapis().get(mineshaftCrystalType);
            int corpseTotalCount = shaftFacts.getCorpseTotalCount();
            if (intVal != null && corpseTotalCount >= intVal) {
               List listBuilder = CollectionsKt.createListBuilder();
               List list = listBuilder;
               listBuilder.add(MineshaftStepAction.Prepare.INSTANCE);
               Iterable buffs = mineshaftPlanConfig.getBuffs();

               for (Object item : buffs) {
                  MineshaftBuffItemType mineshaftBuffItemType = (MineshaftBuffItemType)item;
                  list.add(new MineshaftStepAction.Buff(mineshaftBuffItemType));
               }

               MineshaftStepAction.Loot loot = INSTANCE.resolveEntry(shaftFacts, mineshaftPlanConfig, mineshaftPlanConfig.isMineFossils());
               list.add(mineshaftPlanConfig.getKillsBeforeMining() > 0 ? new MineshaftStepAction.Sweep(loot.getTypes(), mineshaftPlanConfig.getKillsBeforeMining(), loot.isFossils()) : loot);
               list.add(MineshaftStepAction.Crystal.INSTANCE);
               if (mineshaftPlanConfig.isKillLittlefoot()) {
               }

               if (mineshaftPlanConfig.getKillsBeforeMining() > 0) {
                  list.add(new MineshaftStepAction.Kill(mineshaftPlanConfig.getKillsBeforeMining()));
               }

               list.add(MineshaftStepAction.Mine.INSTANCE);
               if (mineshaftPlanConfig.isKillLittlefoot()) {
                  list.add(MineshaftStepAction.Littlefoot.INSTANCE);
               }

               list.add(MineshaftStepAction.Leave.INSTANCE);
               List list2 = CollectionsKt.build(listBuilder);
               return new MineshaftRunPlan("Mine", list2, mineshaftCrystalType.getLabelPrimary() + ", " + corpseTotalCount + " Lapis \u2265 " + intVal);
            }

            String str = intVal == null ? mineshaftCrystalType.getLabelPrimary() + ", never mined" : mineshaftCrystalType.getLabelPrimary() + ", " + corpseTotalCount + " Lapis < " + intVal;
            if (!mineshaftPlanConfig.isClearWhenNotMining()) {
               return this.resolveEntry(shaftFacts, mineshaftPlanConfig, str, mineshaftPlanConfig.isMineFossils());
            }

            MineshaftStepAction.Littlefoot littlefoot = mineshaftPlanConfig.isKillLittlefoot() ? MineshaftStepAction.Littlefoot.INSTANCE : null;
            MineshaftStepAction[] mineshaftStepActions2 = new MineshaftStepAction[]{
               MineshaftStepAction.Prepare.INSTANCE,
               new MineshaftStepAction.Sweep(invokeWithDefaults(this, shaftFacts, mineshaftPlanConfig, false, 4, null).getTypes(), null, mineshaftPlanConfig.isMineFossils()),
               littlefoot,
               new MineshaftStepAction.Kill(null),
               MineshaftStepAction.Crystal.INSTANCE,
               MineshaftStepAction.Leave.INSTANCE
            };
            List list3 = CollectionsKt.listOfNotNull(mineshaftStepActions2);
            return new MineshaftRunPlan("Clear", list3, str);
         }
      }

      return invokeWithDefaults(this, shaftFacts, mineshaftPlanConfig, "unknown shaft", false, 8, null);
   }

   private MineshaftRunPlan resolveEntry(ShaftFacts shaftFacts, MineshaftPlanConfig mineshaftPlanConfig, String str, boolean flag) {
      MineshaftStepAction[] mineshaftStepActions = new MineshaftStepAction[]{
         MineshaftStepAction.Prepare.INSTANCE, this.resolveEntry(shaftFacts, mineshaftPlanConfig, flag), MineshaftStepAction.Crystal.INSTANCE, null, null
      };
      byte sizeDp = 3;
      String text = "Loot";
      boolean isKillLittlefoot = mineshaftPlanConfig.isKillLittlefoot();
      mineshaftStepActions[sizeDp] = isKillLittlefoot ? MineshaftStepAction.Littlefoot.INSTANCE : null;
      mineshaftStepActions[4] = MineshaftStepAction.Leave.INSTANCE;
      List list = CollectionsKt.listOfNotNull(mineshaftStepActions);
      return new MineshaftRunPlan(text, list, str);
   }

   public static MineshaftRunPlan invokeWithDefaults(
      MineshaftPlanSummary mineshaftPlanSummary, ShaftFacts shaftFacts, MineshaftPlanConfig mineshaftPlanConfig, String str, boolean flag, int idx, Object obj
   ) {
      if ((idx & 8) != 0) {
         flag = false;
      }

      return mineshaftPlanSummary.resolveEntry(shaftFacts, mineshaftPlanConfig, str, flag);
   }

   private MineshaftStepAction.Loot resolveEntry(ShaftFacts shaftFacts, MineshaftPlanConfig mineshaftPlanConfig, boolean flag) {
      MineshaftCode code = shaftFacts.getCode();
      MineshaftCrystalType mineshaftCrystalType = code != null ? code.getShaftType() : null;
      Set set = SetsKt.createSetBuilder();
      set.add(FrozenCorpseTier.LAPIS);
      if (mineshaftCrystalType != null && mineshaftPlanConfig.getKeyCorpseFamilies().contains(mineshaftCrystalType)) {
         Iterable keys = MineshaftCorpseKeySelector.INSTANCE.getLookupMap().keySet();
         Collection list = new ArrayList();

         for (Object item : keys) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier)item;
            if (MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFactsSecondary(shaftFacts, frozenCorpseTier)) {
               list.add(item);
            }
         }

         set.addAll((List)list);
      }

      Set set2 = SetsKt.build(set);
      return new MineshaftStepAction.Loot(set2, flag);
   }

   public static MineshaftStepAction.Loot invokeWithDefaults(
      MineshaftPlanSummary mineshaftPlanSummary, ShaftFacts shaftFacts, MineshaftPlanConfig mineshaftPlanConfig, boolean flag, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      return mineshaftPlanSummary.resolveEntry(shaftFacts, mineshaftPlanConfig, flag);
   }

   private MineshaftRunPlan resolveEntryAlt(ShaftFacts shaftFacts, MineshaftPlanConfig mineshaftPlanConfig) {
      String labelPrimary = MineshaftCrystalType.VANGUARD.getLabelPrimary();
      if (mineshaftPlanConfig.getKeyCorpseFamilies().contains(MineshaftCrystalType.VANGUARD) && MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFactsSecondary(shaftFacts, FrozenCorpseTier.VANGUARD)) {
         MineshaftStepAction[] mineshaftStepActions = new MineshaftStepAction[]{
            MineshaftStepAction.Prepare.INSTANCE,
            new MineshaftStepAction.Loot(SetsKt.setOf(FrozenCorpseTier.VANGUARD)),
            MineshaftStepAction.Stop.INSTANCE
         };
         return new MineshaftRunPlan("Alert", CollectionsKt.listOf(mineshaftStepActions), labelPrimary + ", opened with a Skeleton Key");
      } else {
         MineshaftStepAction[] mineshaftStepActions2 = new MineshaftStepAction[]{MineshaftStepAction.Prepare.INSTANCE, MineshaftStepAction.Stop.INSTANCE};
         return new MineshaftRunPlan("Alert", CollectionsKt.listOf(mineshaftStepActions2), labelPrimary);
      }
   }

   private MineshaftRunPlan findEntry(MineshaftRunPlan mineshaftRunPlan, ShaftFacts shaftFacts) {
      Iterator it = mineshaftRunPlan.getSteps().iterator();

      Set set;
      while (true) {
         if (it.hasNext()) {
            label69: {
               MineshaftStepAction mineshaftStepAction = (MineshaftStepAction)it.next();
               MineshaftStepAction.Loot loot = mineshaftStepAction instanceof MineshaftStepAction.Loot ? (MineshaftStepAction.Loot)mineshaftStepAction : null;
               if (mineshaftStepAction instanceof MineshaftStepAction.Loot) {
                  set = loot.getTypes();
                  if (set != null) {
                     break label69;
                  }
               }

               set = mineshaftStepAction instanceof MineshaftStepAction.Sweep
                  ? (mineshaftStepAction instanceof MineshaftStepAction.Sweep ? (MineshaftStepAction.Sweep)mineshaftStepAction : null).getTypes()
                  : null;
            }

            Set set2 = set;
            if (set2 == null) {
               continue;
            }

            set = set2;
            break;
         }

         set = null;
         break;
      }

      if (set == null) {
         return mineshaftRunPlan;
      } else {
         Set set3 = set;
         Iterable iterable = set3;
         Collection list = new ArrayList();

         for (Object item : iterable) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier)item;
            if (MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFactsPrimary(shaftFacts, frozenCorpseTier)) {
               list.add(item);
            }
         }

         Set set4 = CollectionsKt.toSet((List)list);
         if (!set4.isEmpty() && Objects.equals(CollectionsKt.firstOrNull(mineshaftRunPlan.getSteps()), MineshaftStepAction.Prepare.INSTANCE)) {
            MineshaftStepAction[] mineshaftStepActions = new MineshaftStepAction[]{MineshaftStepAction.Prepare.INSTANCE, new MineshaftStepAction.Keys(set4)};
            return MineshaftRunPlan.copyWithDefaults(
               mineshaftRunPlan, null, CollectionsKt.plus(CollectionsKt.listOf(mineshaftStepActions), CollectionsKt.drop(mineshaftRunPlan.getSteps(), 1)), null, 5, null
            );
         } else {
            return mineshaftRunPlan;
         }
      }
   }
}
