package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatContext;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEntityPredicates;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobType;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTourContext;
public final class MineshaftDefendStep extends AbstractMineshaftStep {
   public final String text;
   public MineshaftCombatHelper entry;
   public Integer count;
   public int secondaryCount;
   public boolean enabled;
   public int altCount;
   public String secondaryText;
   public static final List items;
   public static final Set entries;

   public MineshaftDefendStep(MineshaftRunState mineshaftRunState, String text2) {
      super(mineshaftRunState);
      this.text = text2;
      this.entry = new MineshaftCombatHelper(mineshaftRunState, this.text, 8.0, 160);
      this.secondaryText = "";
   }

   public MineshaftDefendStep(MineshaftRunState mineshaftRunState, String str, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         str = "Defend";
      }

      this(mineshaftRunState, str);
   }

   public final int getAltCount() {
      return this.altCount;
   }

   public final String getSecondaryText() {
      return this.secondaryText;
   }

   @Override
   public Boolean canClickHitResult(HitResult hitResult) {
      return this.entry.resolveFlagForHitResult(hitResult);
   }

   @Override
   public void onChatMessage(String str) {
      this.entry.applyLabel(str);
   }

   @Override
   public void resetTask() {
      this.entry = new MineshaftCombatHelper(this.getMineshaftContext(), this.text, 8.0, 160);
      this.count = null;
      this.secondaryText = "";
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      long tick = shaftFactsAlt.getTick();
      HashSet set = new HashSet();
      byte sizeDp = 2;

      for (int i = 0; i < sizeDp; i++) {
         MineshaftMobFact mineshaftMobFact = this.resolveCount(shaftFactsAlt, set);
         if (mineshaftMobFact == null) {
            mineshaftMobFact = this.resolveEntry(shaftFactsAlt, set);
            if (mineshaftMobFact == null) {
               Iterable iterable = this.resolveItems(shaftFactsAlt);
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it = iterable.iterator();

                  flag = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)obj;
                     if (set.contains(mineshaftMobFact2.getId())) {
                        flag = true;
                        break;
                     }
                  }
               }

               return flag ? MineshaftStepOutcome.RUNNING : this.completeWithReason("no engaged mob left");
            }
         }

         MineshaftMobFact mineshaftMobFact3 = mineshaftMobFact;
         this.enabled = this.enabled || MineshaftMobThreatEvaluator.INSTANCE.hasRecentHitOrRecordedAggro(mineshaftMobFact3, this.getMineshaftContext(), tick);
         this.entry.setDistance(this.enabled ? 40.0 : 8.0);
         this.entry.setCount(this.enabled ? 300 : 160);
         MineshaftCombatContext mineshaftCombatContext = this.entry.resolveContextForMobFact(mineshaftMobFact3, MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact3.getId()), tick);
         if (!Objects.equals(mineshaftCombatContext, MineshaftCombatContext.RunningSpec.INSTANCE) && !Objects.equals(mineshaftCombatContext, MineshaftCombatContext.KilledSpec.INSTANCE)) {
            set.add(mineshaftMobFact3.getId());
         }

         if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.RunningSpec.INSTANCE)) {
            return MineshaftStepOutcome.RUNNING;
         }

         if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.KilledSpec.INSTANCE)) {
            int idx = this.altCount++;
            this.count = null;
         } else if (mineshaftCombatContext instanceof MineshaftCombatContext.Failed) {
            this.updateMineshaft(mineshaftMobFact3.getText() + ", " + ((MineshaftCombatContext.Failed)mineshaftCombatContext).getReason() + ", choosing again");
         } else {
            if (!(mineshaftCombatContext instanceof MineshaftCombatContext.AwayFail)) {
               if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.WrongToolSpec.INSTANCE)) {
                  return this.failWithReason("wrong tool");
               }

               if (mineshaftCombatContext instanceof MineshaftCombatContext.NoDrill) {
                  return this.failWithReason(((MineshaftCombatContext.NoDrill)mineshaftCombatContext).getWhy());
               }

               throw new NoWhenBranchMatchedException();
            }

            MineshaftMobThreatEvaluator.INSTANCE.recordEngageFailure(this.getMineshaftContext(), mineshaftMobFact3.getId(), tick, ((MineshaftCombatContext.AwayFail)mineshaftCombatContext).getReason());
            MineshaftTourContext orCreateMobState = this.getMineshaftContext().getOrCreateMobState(mineshaftMobFact3.getId());
            String str;
            if (orCreateMobState.isPrimaryEnabled()) {
               str = mineshaftMobFact3.getText();
               String reason = ((MineshaftCombatContext.AwayFail)mineshaftCombatContext).getReason();
               int count2 = orCreateMobState.getCount();
               String text2 = reason;
               String text3 = str;
               str = "gave up " + text3 + " for the shaft, " + text2 + " (failure " + count2 + ")";
            } else {
               str = mineshaftMobFact3.getText();
               String reason2 = ((MineshaftCombatContext.AwayFail)mineshaftCombatContext).getReason();
               int count3 = orCreateMobState.getCount();
               String text4 = reason2;
               String text5 = str;
               str = "left " + text5 + " for 10 s, " + text4 + " (failure " + count3 + ")";
            }

            this.updateMineshaft(str);
         }
      }

      return MineshaftStepOutcome.RUNNING;
   }

   @Override
   public void stopTask() {
      this.entry.handleMineshaftFight();
      this.count = null;
   }

   private MineshaftMobFact resolveCount(ShaftFacts shaftFacts, Set set) {
      if (this.count == null) {
         return null;
      } else {
         int count2 = this.count;
         Iterable mobs = shaftFacts.getMobs();
         Iterator it = mobs.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
               if (mineshaftMobFact.getId() != count2) {
                  continue;
               }

               obj = item;
               break;
            }

         obj = (MineshaftMobFact)obj;
         if ((MineshaftMobFact)obj == null) {
            Object item2 = null;
            this.updateMineshaft("#" + count2 + " left (untracked)");
            return (MineshaftMobFact)item2;
         } else {
            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)obj;
            this.secondaryCount = MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact2, shaftFacts.getTick()) ? 0 : this.secondaryCount + 1;
            if (this.secondaryCount >= 40) {
               Object item3 = null;
               this.updateMineshaft(mineshaftMobFact2.getText() + " left (out of range)");
               return (MineshaftMobFact)item3;
            } else if (this.entry.getApproachOption() == MineshaftCombatHelper.ApproachOption.STRIKE) {
               return mineshaftMobFact2;
            } else {
               Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
               Iterable iterable = this.resolveItems(shaftFacts);
               Iterator it2 = iterable.iterator();

               obj = null;
               while (it2.hasNext()) {

                  Object item4 = it2.next();
                  MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact)item4;
                  if (mineshaftMobFact3.getId() != count2
                     && !set.contains(mineshaftMobFact3.getId())
                     && mineshaftMobFact3.getReach() <= 3.0
                     && MineshaftEntityPredicates.canHandleEntity(MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact3.getId()), eyePosition)) {
                     obj = item4;
                     break;
                  }
               }

               obj = (MineshaftMobFact)obj;
               if ((MineshaftMobFact)obj == null) {
                  return mineshaftMobFact2;
               } else {
                  MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact)obj;
                  NebulaChatLogger.logText("Mineshaft", "Defend: " + mineshaftMobFact4.getText() + " in reach, switching from " + mineshaftMobFact2.getText());
                  this.entry.handleLetGo();
                  this.updateCount(mineshaftMobFact4, shaftFacts);
                  return mineshaftMobFact4;
               }
            }
         }
      }
   }

   private List resolveItems(ShaftFacts shaftFacts) {
      Iterable mobs = shaftFacts.getMobs();
      Collection list = new ArrayList();

      for (Object item : mobs) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (MineshaftMobThreatEvaluator.INSTANCE.shouldDefendAgainstMob(mineshaftMobFact, this.getMineshaftContext(), shaftFacts.getTick())) {
            list.add(item);
         }
      }

      return (List)list;
   }

   private MineshaftMobFact resolveEntry(ShaftFacts shaftFacts, Set set) {
      long tick = shaftFacts.getTick();
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Iterable iterable = this.resolveItems(shaftFacts);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (!set.contains(mineshaftMobFact.getId())) {
            list.add(item);
         }
      }

      Iterable iterable2 = (List)list;
      Comparator altEntryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MineshaftMobFact cmpMineshaftMobFact = (MineshaftMobFact)_cmpA1;
         Comparable cmpComparable = cmpMineshaftMobFact.getReach() <= 3.0
               && MineshaftEntityPredicates.canHandleEntity(MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(cmpMineshaftMobFact.getId()), (eyePosition))
            ? 0
            : (
               MineshaftDefendStep.getEntries().contains(cmpMineshaftMobFact.getKind()) && cmpMineshaftMobFact.getReach() <= 5.0
                  ? 1
                  : (!MineshaftMobThreatEvaluator.INSTANCE.hasRecentlyHitPlayer(cmpMineshaftMobFact, (tick)) && cmpMineshaftMobFact.getKind() != MineshaftMobType.MAGE ? 3 : 2)
            );
         cmpMineshaftMobFact = (MineshaftMobFact)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2,
            cmpMineshaftMobFact.getReach() <= 3.0 && MineshaftEntityPredicates.canHandleEntity(MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(cmpMineshaftMobFact.getId()), (eyePosition))
               ? 0
               : (
                  MineshaftDefendStep.getEntries().contains(cmpMineshaftMobFact.getKind()) && cmpMineshaftMobFact.getReach() <= 5.0
                     ? 1
                     : (!MineshaftMobThreatEvaluator.INSTANCE.hasRecentlyHitPlayer(cmpMineshaftMobFact, (tick)) && cmpMineshaftMobFact.getKind() != MineshaftMobType.MAGE ? 3 : 2)
               )
         );
      });
      Comparator entryComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (altEntryComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            MineshaftMobFact cmpMineshaftMobFact2 = (MineshaftMobFact)_cmpA2;
            Comparable cmpComparable3 = MineshaftDefendStep.getItems().indexOf(cmpMineshaftMobFact2.getKind());
            cmpMineshaftMobFact2 = (MineshaftMobFact)_cmpB2;
            Comparable cmpComparable22 = cmpComparable3;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, MineshaftDefendStep.getItems().indexOf(cmpMineshaftMobFact2.getKind()));
         }

         return cmpIdx2;
      });
      MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)CollectionsKt.minWithOrNull(iterable2, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         int cmpIdx3 = (entryComparator).compare(_cmpA3, _cmpB3);
         int cmpIdx22;
         if (cmpIdx3 != 0) {
            cmpIdx22 = cmpIdx3;
         } else {
            MineshaftMobFact cmpMineshaftMobFact3 = (MineshaftMobFact)_cmpA3;
            Comparable cmpReach = cmpMineshaftMobFact3.getReach();
            cmpMineshaftMobFact3 = (MineshaftMobFact)_cmpB3;
            Comparable cmpComparable4 = cmpReach;
            cmpIdx22 = ComparisonsKt.compareValues(cmpComparable4, cmpMineshaftMobFact3.getReach());
         }

         return cmpIdx22;
      }));
      if (mineshaftMobFact2 == null) {
         return null;
      } else {
         MineshaftMobFact mineshaftMobFact3 = mineshaftMobFact2;
         this.updateCount(mineshaftMobFact3, shaftFacts);
         return mineshaftMobFact3;
      }
   }

   private void updateCount(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts) {
      this.count = mineshaftMobFact.getId();
      this.secondaryText = mineshaftMobFact.getText();
      this.secondaryCount = 0;
      this.enabled = MineshaftMobThreatEvaluator.INSTANCE.hasRecentHitOrRecordedAggro(mineshaftMobFact, this.getMineshaftContext(), shaftFacts.getTick());
   }

   private void updateMineshaft(String str) {
      NebulaChatLogger.logText("Mineshaft", "Defend: " + str);
      this.entry.handleLetGo();
      this.count = null;
   }

   public static final Set getEntries() {
      return entries;
   }

   public static final List getItems() {
      return items;
   }

   static {
      MineshaftMobType[] mineshaftMobTypes = new MineshaftMobType[]{MineshaftMobType.MUTT, MineshaftMobType.CAVER, MineshaftMobType.BOWMAN, MineshaftMobType.MAGE};
      items = CollectionsKt.listOf(mineshaftMobTypes);
      mineshaftMobTypes = new MineshaftMobType[]{MineshaftMobType.MUTT, MineshaftMobType.CAVER};
      entries = SetsKt.setOf(mineshaftMobTypes);
   }





   public MineshaftDefendStep(MineshaftRunState mineshaftRunState) {
      this(mineshaftRunState, (String) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
