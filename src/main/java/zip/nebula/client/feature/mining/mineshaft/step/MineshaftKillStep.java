package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.mining.block.ClearStandingSpaceTask;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatContext;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatGuard;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEntityPredicates;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobType;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftDrillHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftLeapPlanner;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftStopPlan;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftStopWalker;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTargetPlanner;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTourStop;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTourContext;
public final class MineshaftKillStep extends AbstractMineshaftStep {
   public final Integer count;
   public final Function1 handler;
   public MineshaftCombatHelper entry;
   public final MineshaftNavigationHelper noLeaps;
   public Integer secondaryCount;
   public long timestamp;
   public Vec3 position;
   public Long secondaryTimestamp;
   public boolean enabled;
   public final MineshaftDrillHelper noDrillOn;
   public final MineshaftTargetPlanner mineshaftTargetPlanner;
   public final MineshaftStopWalker mineshaftStopWalker;

   public MineshaftKillStep(MineshaftRunState mineshaftRunState, Integer count2, Function1 handler2) {
      super(mineshaftRunState);
      this.count = count2;
      this.handler = handler2;
      this.entry = this.resolveKill();
      this.noLeaps = new MineshaftNavigationHelper(null, 1, null);
      this.noDrillOn = new MineshaftDrillHelper("Kill");
      this.mineshaftTargetPlanner = MineshaftTargetPlanner.COMPANION.resolveMineshaftTarget(mineshaftRunState);
      this.mineshaftStopWalker = this.handler == null ? new MineshaftStopWalker(this, "Kill") : null;
   }

   public MineshaftKillStep(MineshaftRunState mineshaftRunState, Integer intVal, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         callback = null;
      }

      this(mineshaftRunState, intVal, callback);
   }

   public final boolean isSecondaryCount() {
      return this.secondaryCount != null || this.noDrillOn.hasBlockPos();
   }

   public final Integer getSecondaryCount() {
      return this.secondaryCount;
   }

   @Override
   public Boolean canClickHitResult(HitResult hitResult) {
      Boolean boolVal = this.noDrillOn.resolveFlagForHitResult(hitResult);
      if (boolVal == null) {
         boolVal = this.mineshaftStopWalker != null ? this.mineshaftStopWalker.resolveNoDrill(hitResult) : null;
         if (boolVal == null) {
            boolVal = this.entry.resolveFlagForHitResult(hitResult);
         }
      }

      return boolVal;
   }

   @Override
   public void onChatMessage(String str) {
      this.entry.applyLabel(str);
   }

   @Override
   public void resetTask() {
      this.entry = this.resolveKill();
      this.secondaryCount = null;
   }

   private MineshaftCombatHelper resolveKill() {
      return new MineshaftCombatHelper(this.getMineshaftContext(), this.handler == null ? "Kill" : "Sweep Kill", 200.0, 1200, new MineshaftLeapPlanner(this, "Kill", ((kotlin.jvm.functions.Function0) () -> MineshaftKillStep.resolveSecondaryCount(this))));
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      long tick = shaftFactsAlt.getTick();
      MineshaftRunState mineshaftContext = this.getMineshaftContext();
      long killStepTicks = mineshaftContext.getKillStepTicks();
      mineshaftContext.setKillStepTicks(killStepTicks + 1L);
      this.getMineshaftContext().setActiveKillTargetEntityId(null);
      String str = MineshaftCombatGuard.INSTANCE.resolveText(shaftFactsAlt, this.getMineshaftContext(), EnterMineshaftsFeature.INSTANCE.getCount(), this.count);
      if (str != null) {
         return this.resolveRunning(str, shaftFactsAlt);
      } else {
         if ((this.mineshaftStopWalker != null) && (this.mineshaftStopWalker.isAltEntry())) {
            if (this.resolveEntry(this.resolveItems(shaftFactsAlt), tick) == null) {
               return this.resolveMineshaftStop(shaftFactsAlt);
            }

            this.mineshaftStopWalker.updateNoLeaps();
         }

         if (this.secondaryCount == null || this.noDrillOn.hasBlockPos()) {
            MineshaftStepOutcome mineshaftStepOutcome = this.resolveNoDrill(shaftFactsAlt);
            if (mineshaftStepOutcome != null) {
               return mineshaftStepOutcome;
            }
         }

         HashSet set = new HashSet();
         byte sizeDp = 2;

         for (int i = 0; i < sizeDp; i++) {
            MineshaftMobFact mineshaftMobFact = this.resolveSecondaryCount(shaftFactsAlt, set);
            if (mineshaftMobFact == null) {
               mineshaftMobFact = this.resolveEnabled(shaftFactsAlt, set);
               if (mineshaftMobFact == null) {
                  if (!this.enabled && this.handler == null) {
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

                     if (!flag) {
                        return this.resolveMineshaftStop(shaftFactsAlt);
                     }
                  }

                  return MineshaftStepOutcome.RUNNING;
               }
            }

            MineshaftMobFact mineshaftMobFact3 = mineshaftMobFact;
            if (!mineshaftMobFact3.isTracked() && !mineshaftMobFact3.isKilled()) {
               return this.resolveEntryAlt(mineshaftMobFact3, shaftFactsAlt);
            }

            this.updateNoLeaps();
            MineshaftCombatContext mineshaftCombatContext = this.entry.resolveContextForMobFact(mineshaftMobFact3, MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact3.getId()), tick);
            if (!Objects.equals(mineshaftCombatContext, MineshaftCombatContext.RunningSpec.INSTANCE) && !Objects.equals(mineshaftCombatContext, MineshaftCombatContext.KilledSpec.INSTANCE)) {
               set.add(mineshaftMobFact3.getId());
            }

            if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.RunningSpec.INSTANCE)) {
               if (this.entry.getApproachOption() == MineshaftCombatHelper.ApproachOption.STRIKE) {
                  this.getMineshaftContext().setActiveKillTargetEntityId(mineshaftMobFact3.getId());
               }

               return MineshaftStepOutcome.RUNNING;
            }

            if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.KilledSpec.INSTANCE)) {
               this.updateEntry(mineshaftMobFact3);
            } else if (mineshaftCombatContext instanceof MineshaftCombatContext.Failed) {
               NebulaChatLogger.logText(
                  "Mineshaft", "Kill: " + mineshaftMobFact3.getText() + ", " + ((MineshaftCombatContext.Failed)mineshaftCombatContext).getReason() + ", choosing again"
               );
               this.secondaryCount = null;
            } else {
               if (!(mineshaftCombatContext instanceof MineshaftCombatContext.AwayFail)) {
                  if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.WrongToolSpec.INSTANCE)) {
                     return this.resolveRunning("the held pickaxe can't damage Glacial mobs", shaftFactsAlt);
                  }

                  if (mineshaftCombatContext instanceof MineshaftCombatContext.NoDrill) {
                     return this.failWithReason(((MineshaftCombatContext.NoDrill)mineshaftCombatContext).getWhy());
                  }

                  throw new NoWhenBranchMatchedException();
               }

               if (ClearStandingSpaceTask.isReady()) {
                  NebulaChatLogger.logText(
                     "Mineshaft",
                     "Kill: "
                        + mineshaftMobFact3.getText()
                        + ", "
                        + ((MineshaftCombatContext.AwayFail)mineshaftCombatContext).getReason()
                        + ", but no walk starts where I stand, freeing myself first"
                  );
                  this.updateEntry();
                  return MineshaftStepOutcome.RUNNING;
               }

               if (((MineshaftCombatContext.AwayFail)mineshaftCombatContext).isUnreachable()) {
                  this.updateEntrySecondary(mineshaftMobFact3, shaftFactsAlt, ((MineshaftCombatContext.AwayFail)mineshaftCombatContext).getReason());
               } else {
                  this.updateEntryAlt(mineshaftMobFact3, shaftFactsAlt, ((MineshaftCombatContext.AwayFail)mineshaftCombatContext).getReason());
               }
            }
         }

         return MineshaftStepOutcome.RUNNING;
      }
   }

   @Override
   public void stopTask() {
      this.entry.handleMineshaftFight();
      this.noDrillOn.updateState();
      if (this.mineshaftStopWalker != null) {
         this.mineshaftStopWalker.updateNoLeaps();
      }

      this.updateNoLeaps();
      this.secondaryCount = null;
      this.getMineshaftContext().setActiveKillTargetEntityId(null);
   }

   private MineshaftMobFact resolveSecondaryCount(ShaftFacts shaftFacts, Set set) {
      if (this.secondaryCount == null) {
         return null;
      } else {
         int secondaryCount2 = this.secondaryCount;
         Iterable mobs = shaftFacts.getMobs();
         Iterator it = mobs.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
               if (mineshaftMobFact.getId() != secondaryCount2) {
                  continue;
               }

               obj = item;
               break;
            }

         obj = (MineshaftMobFact)obj;
         if ((MineshaftMobFact)obj != null) {
            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)obj;
            obj = mineshaftMobFact2.isKilled() || MineshaftCombatGuard.INSTANCE.canHandleEntry(mineshaftMobFact2, shaftFacts, this.getMineshaftContext()) ? mineshaftMobFact2 : null;
            if (obj != null) {
               MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact)obj;
               if (this.entry.getApproachOption() == MineshaftCombatHelper.ApproachOption.STRIKE && mineshaftMobFact3.isTracked()) {
                  return mineshaftMobFact3;
               }

               Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
               Iterable iterable = this.resolveItems(shaftFacts);
               Iterator it2 = iterable.iterator();

               obj = null;
               while (it2.hasNext()) {

                  Object item2 = it2.next();
                  MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact)item2;
                  if (mineshaftMobFact4.getId() != secondaryCount2
                     && !set.contains(mineshaftMobFact4.getId())
                     && MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact4, shaftFacts.getTick())
                     && mineshaftMobFact4.getReach() <= 3.0
                     && MineshaftEntityPredicates.canHandleEntity(MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact4.getId()), eyePosition)) {
                     obj = item2;
                     break;
                  }
               }

               obj = (MineshaftMobFact)obj;
               if ((MineshaftMobFact)obj == null) {
                  return mineshaftMobFact3;
               }

               MineshaftMobFact mineshaftMobFact5 = (MineshaftMobFact)obj;
               NebulaChatLogger.logText("Mineshaft", "Kill: " + mineshaftMobFact5.getText() + " in reach, switching from " + mineshaftMobFact3.getText());
               this.entry.handleLetGo();
               this.updateSecondaryCount(mineshaftMobFact5, shaftFacts, "engaged, in reach", null);
               return mineshaftMobFact5;
            }
         }

         Object item3 = null;
         this.updateEntry();
         return (MineshaftMobFact)item3;
      }
   }

   private List resolveItems(ShaftFacts shaftFacts) {
      Iterable mobs = shaftFacts.getMobs();
      Collection list = new ArrayList();

      for (Object item : mobs) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (MineshaftCombatGuard.INSTANCE.canHandleEntry(mineshaftMobFact, shaftFacts, this.getMineshaftContext())) {
            list.add(item);
         }
      }

      return (List)list;
   }

   private MineshaftMobFact resolveEnabled(ShaftFacts shaftFacts, Set set) {
      long tick = shaftFacts.getTick();
      this.enabled = false;
      Iterable iterable = this.resolveItems(shaftFacts);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (!set.contains(mineshaftMobFact.getId())) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      MineshaftMobFact mineshaftMobFact2 = this.resolveEntry(list2, tick);
      if (mineshaftMobFact2 != null) {
         this.updateSecondaryCount(mineshaftMobFact2, shaftFacts, "engaged, in reach", null);
         return mineshaftMobFact2;
      } else {
         Iterable iterable2 = list2;
         Collection list3 = new ArrayList();

         for (Object item2 : iterable2) {
            MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact)item2;
            if (!MineshaftCombatGuard.INSTANCE.canHandleEntrySecondary(mineshaftMobFact3, shaftFacts, this.getMineshaftContext())) {
               list3.add(item2);
            }
         }

         List list4 = (List)list3;
         Function1 handler2 = this.handler;
         if (handler2 != null) {
            Iterable iterable3 = list4;
            Collection list5 = new ArrayList();

            for (Object item3 : iterable3) {
               MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact)item3;
               if (MineshaftMobThreatEvaluator.INSTANCE.isEligibleToEngage(mineshaftMobFact4, this.getMineshaftContext(), tick)) {
                  list5.add(item3);
               }
            }

            MineshaftMobFact mineshaftMobFact5 = (MineshaftMobFact)handler2.invoke((List)list5);
            if (mineshaftMobFact5 != null) {
               MineshaftMobFact mineshaftMobFact6 = mineshaftMobFact5;
               this.updateSecondaryCount(mineshaftMobFact6, shaftFacts, "sweep", null);
               mineshaftMobFact5 = mineshaftMobFact6;
            } else {
               mineshaftMobFact5 = null;
            }

            return mineshaftMobFact5;
         } else if (list4.isEmpty()) {
            return null;
         } else {
            Iterable iterable4 = list4;
            ArrayList list6 = new ArrayList();
            ArrayList list7 = new ArrayList();

            for (Object item4 : iterable4) {
               MineshaftMobFact mineshaftMobFact7 = (MineshaftMobFact)item4;
               if (MineshaftMobThreatEvaluator.INSTANCE.isEligibleToEngage(mineshaftMobFact7, this.getMineshaftContext(), tick)) {
                  list6.add(item4);
               } else {
                  list7.add(item4);
               }
            }

            Pair pair = new Pair(list6, list7);
            List list8 = (List)pair.component1();
            List list9 = (List)pair.component2();
            Iterable iterable5 = list8;
            ArrayList list10 = new ArrayList();
            ArrayList list11 = new ArrayList();

            for (Object item5 : iterable5) {
               MineshaftMobFact mineshaftMobFact8 = (MineshaftMobFact)item5;
               if (MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact8, tick)) {
                  list10.add(item5);
               } else {
                  list11.add(item5);
               }
            }

            Pair pair2 = new Pair(list10, list11);
            List list12 = (List)pair2.component1();
            List list13 = (List)pair2.component2();
            Pair[] pairs = new Pair[]{TuplesKt.to("engaged", list12), TuplesKt.to("nearest by walk", list13), TuplesKt.to("tried again", list9)};

            for (Pair pair3 : CollectionsKt.listOf(pairs)) {
               String str = (String)pair3.component1();
               List list14 = (List)pair3.component2();
               if (!list14.isEmpty()) {
                  if (list14 == list13) {
                     MineshaftMobFact mineshaftMobFact9 = this.resolveMineshaftTarget(list13, shaftFacts);
                     if (mineshaftMobFact9 != null) {
                        return mineshaftMobFact9;
                     }

                     if (this.enabled) {
                        return null;
                     }
                  }

                  Pair pair4 = this.resolvePair(list14, str, shaftFacts);
                  if (pair4 != null) {
                     Pair pair5 = pair4;
                     MineshaftMobFact mineshaftMobFact10 = (MineshaftMobFact)pair5.component1();
                     double value = ((Number)pair5.component2()).doubleValue();
                     this.updateSecondaryCount(mineshaftMobFact10, shaftFacts, str, value);
                     return mineshaftMobFact10;
                  }
               }
            }

            return null;
         }
      }
   }

   private MineshaftMobFact resolveEntry(List list, long longVal) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact, longVal)
            && mineshaftMobFact.getReach() <= 3.0
            && MineshaftEntityPredicates.canHandleEntity(MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact.getId()), eyePosition)) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)item2;
            double reach = mineshaftMobFact2.getReach();

            do {
               Object item3 = it.next();
               MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact)item3;
               double reach2 = mineshaftMobFact3.getReach();
               if (Double.compare(reach, reach2) > 0) {
                  item2 = item3;
                  reach = reach2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      return (MineshaftMobFact)obj;
   }

   private MineshaftMobFact resolveMineshaftTarget(List list, ShaftFacts shaftFacts) {
      Iterable iterable = list;
      MineshaftTargetPlanner mineshaftTargetPlanner2 = this.mineshaftTargetPlanner;
      MineshaftTargetPlanner mineshaftTargetPlanner3 = this.mineshaftTargetPlanner;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         list2.add(mineshaftTargetPlanner2.resolveMob(mineshaftMobFact));
      }

      MineshaftStopPlan mineshaftStopPlan = mineshaftTargetPlanner3.resolveMineshaftStop((List)list2);
      Object mineshaftTourStop = CollectionsKt.firstOrNull(mineshaftStopPlan.getItems());
      if (mineshaftTourStop == null) {
         return null;
      } else {
         MineshaftTourStop mineshaftTourStop2 = ((MineshaftTourStop) mineshaftTourStop);
         if (((Number)CollectionsKt.first(mineshaftStopPlan.getSecondaryItems())).doubleValue() > 200.0) {
            return null;
         } else {
            Iterable iterable2 = list;
            Iterator it = iterable2.iterator();

            mineshaftTourStop = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)obj;
                  if (!Objects.equals(this.mineshaftTargetPlanner.resolveMob(mineshaftMobFact2).getId(), mineshaftTourStop2.getId())) {
                     continue;
                  }

                  mineshaftTourStop = obj;
                  break;
               }

            Object mineshaftMobFact3 = (mineshaftTourStop);
            if ((MineshaftMobFact)(mineshaftTourStop) == null) {
               return null;
            } else {
               MineshaftMobFact mineshaftMobFact4 = ((MineshaftMobFact) mineshaftMobFact3);
               this.updateSecondaryCount(mineshaftMobFact4, shaftFacts, "tour, 1 of " + mineshaftStopPlan.getItems().size(), (Double)CollectionsKt.first(mineshaftStopPlan.getSecondaryItems()));
               return mineshaftMobFact4;
            }
         }
      }
   }

   private Pair resolvePair(List list, String str, ShaftFacts shaftFacts) {
      Object obj = null;
      Iterable iterable = list;
      MineshaftCombatHelper.Companion COMPANION2 = MineshaftCombatHelper.COMPANION;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         list2.add(MineshaftVectorUtil.toVec3(mineshaftMobFact.getSpot()));
      }

      WalkPath walkPath = MineshaftCombatHelper.Companion.resolveWalkPathForContext(COMPANION2, (List)list2, 3.0F, 0, 4, null);
      if (walkPath != null && walkPath.getStop() != PathSearchStatus.NOT_READY) {
         Vec3 vec;
         label90: {
            obj = walkPath.isEnabled() ? walkPath : null;
            if (obj != null) {
               List raw = ((WalkPath)(obj)).getRaw();
               if (raw != null) {
                  PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(raw);
                  if (pathPoint != null) {
                     vec = pathPoint.getFeet();
                     break label90;
                  }
               }
            }

            vec = null;
         }

         Vec3 vec2 = vec;
         Double value;
         if (obj != null) {
            value = MineshaftCombatHelper.COMPANION.resolveDistanceForItems(((WalkPath)(obj)).getNodes());
         } else {
            value = null;
         }

         Double value2 = value;
         if (vec2 != null && value2 != null && !(value2 > 200.0)) {
            Iterable iterable2 = list;
            Iterator it = iterable2.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               Object item3 = it.next();
               if (!it.hasNext()) {
                  vec = (Vec3)item3;
               } else {
                  MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)item3;
                  double distance = MineshaftVectorUtil.toVec3(mineshaftMobFact2.getSpot()).distanceTo(vec2);

                  do {
                     Object item4 = it.next();
                     MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact)item4;
                     double distance2 = MineshaftVectorUtil.toVec3(mineshaftMobFact3.getSpot()).distanceTo(vec2);
                     if (Double.compare(distance, distance2) > 0) {
                        item3 = item4;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  vec = (Vec3)item3;
               }

               return TuplesKt.to(vec, value2);
            }
         } else {
            String text = value2 == null ? "no walk from here" : "over 200 blocks of walk from here";
            Iterable iterable3 = list;

            for (Object item2 : iterable3) {
               MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact)item2;
               this.updateEntry(mineshaftMobFact4, shaftFacts, text);
            }

            int count2 = list.size();
            NebulaChatLogger.logText("Mineshaft", "Kill: " + text + " to " + count2 + " mobs (" + str + "), until I move 8 blocks or they move 3");
            return null;
         }
      } else {
         this.enabled = true;
         return null;
      }
   }

   private MineshaftStepOutcome resolveNoDrill(ShaftFacts shaftFacts) {
      if (!this.noDrillOn.hasBlockPos() && !ClearStandingSpaceTask.isReady()) {
         return null;
      } else {
         if (!this.noDrillOn.hasBlockPos()) {
            this.entry.handleMineshaftFight();
         }

         MineshaftDrillHelper.Stuck stuck = this.noDrillOn.getStuck();
         MineshaftStepOutcome mineshaftStepOutcome;
         if (Objects.equals(stuck, MineshaftDrillHelper.Stuck.FreeEntry.INSTANCE)) {
            mineshaftStepOutcome = null;
         } else if (Objects.equals(stuck, MineshaftDrillHelper.Stuck.WorkingEntry.INSTANCE)) {
            this.entry.handleLetGo();
            this.updateNoLeaps();
            mineshaftStepOutcome = MineshaftStepOutcome.RUNNING;
         } else {
            if (!(stuck instanceof MineshaftDrillHelper.Stuck.StuckPrimary)) {
               throw new NoWhenBranchMatchedException();
            }

            mineshaftStepOutcome = this.resolveRunning("wedged, " + ((MineshaftDrillHelper.Stuck.StuckPrimary)stuck).getWhy(), shaftFacts);
         }

         return mineshaftStepOutcome;
      }
   }

   private void updateSecondaryCount(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts, String str, Double doubleVal) {
      String text2;
      String text3;
      label18: {
         this.secondaryCount = mineshaftMobFact.getId();
         this.timestamp = shaftFacts.getTick();
         this.updateNoLeaps();
         text2 = mineshaftMobFact.isTracked() ? "" : ", untracked, going to its last spot";
         if (doubleVal != null) {
            double value = doubleVal.doubleValue();
            text3 = NebulaRuntime.computeDistance(value, 1) + " blocks of walk";
            if (text3 != null) {
               break label18;
            }
         }

         text3 = NebulaRuntime.computeDistance(this.resolveAmount(mineshaftMobFact, shaftFacts), 1) + " blocks away";
      }

      String text4 = text3;
      String text = mineshaftMobFact.getText();
      NebulaChatLogger.logText("Mineshaft", "Kill: target " + text + " (" + str + "), " + text4 + text2);
   }

   private MineshaftStepOutcome resolveEntryAlt(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts) {
      long tick = shaftFacts.getTick();
      this.entry.handleLetGo();
      if (tick - this.timestamp >= 1200L) {
         this.updateEntryAlt(mineshaftMobFact, shaftFacts, "not found in 60 s");
         return MineshaftStepOutcome.RUNNING;
      } else {
         Vec3 vec = MineshaftVectorUtil.toVec3(mineshaftMobFact.getSpot());
         if (MinecraftAccessor.getPlayer().position().distanceTo(vec) <= 24.0) {
            long val;
            if (this.secondaryTimestamp != null) {
               val = this.secondaryTimestamp;
            } else {
               this.secondaryTimestamp = tick;
               val = tick;
            }

            long val2 = val;
            if (tick - val2 >= 40L) {
               this.updateEntry(mineshaftMobFact, "not seen near its last spot");
               return MineshaftStepOutcome.RUNNING;
            }
         } else {
            this.secondaryTimestamp = null;
         }

         Vec3 position2 = this.position;
         if (this.position == null) {
            Vec3 vec2 = MiningPositionHelper.findBestStandPosition(AABB.ofSize(vec.add(0.0, 0.9, 0.0), 0.6, 1.8, 0.6), false, SetsKt.emptySet());
            Double value;
            if (vec2 != null) {
               MineshaftCombatHelper.Companion COMPANION2 = MineshaftCombatHelper.COMPANION;
               value = MineshaftCombatHelper.Companion.resolveScoreForContext(COMPANION2, vec2, 0, 2, null);
            } else {
               value = null;
            }

            Double value2 = value;
            if (vec2 == null || value2 == null || value2 > 200.0) {
               this.updateEntrySecondary(mineshaftMobFact, shaftFacts, "no walk within 200 blocks to its last spot");
               return MineshaftStepOutcome.RUNNING;
            }

            this.position = vec2;
            position2 = vec2;
         }

         Vec3 vec3 = position2;
         if (this.noLeaps.resolvePhaseForVec(vec3, 2.0, null, tick) == MineshaftNavigationHelper.Phase.FAILED) {
            if (ClearStandingSpaceTask.isReady()) {
               this.updateEntry();
            } else {
               this.updateEntryAlt(mineshaftMobFact, shaftFacts, "walk failed: " + this.noLeaps.getLabel());
            }
         }

         return MineshaftStepOutcome.RUNNING;
      }
   }

   private void updateNoLeaps() {
      this.noLeaps.updateStatePrimary();
      this.position = null;
      this.secondaryTimestamp = null;
   }

   private void updateEntry() {
      this.entry.handleLetGo();
      this.updateNoLeaps();
      this.secondaryCount = null;
   }

   private void updateEntry(MineshaftMobFact mineshaftMobFact) {
      Map killsByMobType = this.getMineshaftContext().getKillsByMobType();
      MineshaftMobType kind = mineshaftMobFact.getKind();
      Integer intVal = (Integer)this.getMineshaftContext().getKillsByMobType().get(mineshaftMobFact.getKind());
      Integer intVal2 = (intVal != null ? intVal : 0) + 1;
      killsByMobType.put(kind, intVal2);
      this.secondaryCount = null;
   }

   private void updateEntry(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts, String str) {
      MineshaftTourContext orCreateMobState = this.getMineshaftContext().getOrCreateMobState(mineshaftMobFact.getId());
      orCreateMobState.setSecondaryWaypointSpot(shaftFacts.getPlayer());
      orCreateMobState.setAlternateWaypointSpot(mineshaftMobFact.getSpot());
      orCreateMobState.setPrimaryText(str);
   }

   private void updateEntrySecondary(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts, String str) {
      this.updateEntry(mineshaftMobFact, shaftFacts, str);
      MineshaftTourContext orCreateMobState = this.getMineshaftContext().getOrCreateMobState(mineshaftMobFact.getId());
      orCreateMobState.setPrimaryCount(orCreateMobState.getPrimaryCount() + 1);
      if (orCreateMobState.getPrimaryCount() >= 3) {
         orCreateMobState.setPrimaryEnabled(true);
         orCreateMobState.setText(str + ", " + orCreateMobState.getPrimaryCount() + " times");
         this.getMineshaftContext().getKillFailureLog().add(mineshaftMobFact.getText() + ": " + orCreateMobState.getText());
         String text = mineshaftMobFact.getText();
         int primaryCount = orCreateMobState.getPrimaryCount();
         String text2 = text;
         NebulaChatLogger.logText("Mineshaft", "Kill: closed " + text2 + " for the shaft, " + str + " (no walk " + primaryCount + " times)");
      } else {
         NebulaChatLogger.logText("Mineshaft", "Kill: left " + mineshaftMobFact.getText() + ", " + str + ", until I move 8 blocks or it moves 3");
      }

      this.updateEntry();
   }

   private void updateEntryAlt(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts, String str) {
      MineshaftMobThreatEvaluator.INSTANCE.recordEngageFailure(this.getMineshaftContext(), mineshaftMobFact.getId(), shaftFacts.getTick(), str);
      MineshaftTourContext orCreateMobState = this.getMineshaftContext().getOrCreateMobState(mineshaftMobFact.getId());
      if (orCreateMobState.isPrimaryEnabled() && orCreateMobState.getCount() == 2) {
         this.getMineshaftContext().getKillFailureLog().add(mineshaftMobFact.getText() + ": " + str);
      }

      String text;
      if (orCreateMobState.isPrimaryEnabled()) {
         text = mineshaftMobFact.getText();
         int count2 = orCreateMobState.getCount();
         String text2 = text;
         text = "Kill: closed " + text2 + " for the shaft, " + str + " (failure " + count2 + ")";
      } else {
         text = mineshaftMobFact.getText();
         int count3 = orCreateMobState.getCount();
         String text3 = text;
         text = "Kill: tried " + text3 + " last for 10 s, " + str + " (failure " + count3 + ")";
      }

      NebulaChatLogger.logText("Mineshaft", text);
      this.updateEntry();
   }

   private void updateEntry(MineshaftMobFact mineshaftMobFact, String str) {
      MineshaftTourContext orCreateMobState = this.getMineshaftContext().getOrCreateMobState(mineshaftMobFact.getId());
      orCreateMobState.setPrimaryEnabled(true);
      orCreateMobState.setText("lost");
      this.getMineshaftContext().getKillFailureLog().add(mineshaftMobFact.getText() + ": lost");
      NebulaChatLogger.logText("Mineshaft", "Kill: lost " + mineshaftMobFact.getText() + ", " + str);
      this.updateEntry();
   }

   private MineshaftStepOutcome resolveMineshaftStop(ShaftFacts shaftFacts) {
      List list = this.resolveItems(shaftFacts);
      if (this.mineshaftStopWalker != null) {
         MineshaftStopWalker mineshaftStopWalker2 = this.mineshaftStopWalker;
         MineshaftStopWalker mineshaftStopWalker3 = !list.isEmpty() && !mineshaftStopWalker2.isAltPosition() ? mineshaftStopWalker2 : null;
         if (mineshaftStopWalker3 != null) {
            MineshaftStopWalker mineshaftStopWalker4 = mineshaftStopWalker3;
            Iterable iterable = list;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
               list2.add(mineshaftMobFact.getSpot());
            }
            return switch (mineshaftStopWalker4.resolveEntry((List)list2)) {
               case WORKING -> MineshaftStepOutcome.RUNNING;
               case OUT -> {
                  Iterable iterable2 = list;

                  for (Object item2 : iterable2) {
                     MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)item2;
                     MineshaftTourContext mineshaftTourContext = (MineshaftTourContext)this.getMineshaftContext().getMobInteractionMap().get(mineshaftMobFact2.getId());
                     if (mineshaftTourContext != null) {
                        mineshaftTourContext.setSecondaryWaypointSpot(null);
                     }
                  }

                  yield MineshaftStepOutcome.RUNNING;
               }
               case FAILED -> this.resolveRunning(this.resolveText(shaftFacts), shaftFacts);
               default -> throw new NoWhenBranchMatchedException();
            };
         }
      }

      return this.resolveRunning(this.resolveText(shaftFacts), shaftFacts);
   }

   private String resolveText(ShaftFacts shaftFacts) {
      List list = this.resolveItemsSecondary(shaftFacts);
      return list.isEmpty() ? "no mob left" : list.size() + " mobs left, no walk reaches them from here";
   }

   private List resolveItemsSecondary(ShaftFacts shaftFacts) {
      Iterable mobs = shaftFacts.getMobs();
      Collection list = new ArrayList();

      for (Object item : mobs) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (mineshaftMobFact.isEnabled() && MineshaftMobThreatEvaluator.INSTANCE.isDefendableMobType(mineshaftMobFact.getKind())) {
            list.add(item);
         }
      }

      return (List)list;
   }

   private MineshaftStepOutcome resolveRunning(String str, ShaftFacts shaftFacts) {
      int idx = CollectionsKt.sumOfInt(this.getMineshaftContext().getKillsByMobType().values());
      double value = NebulaRuntime.computeDistance((double)this.getMineshaftContext().getKillStepTicks() / 20.0, 1);
      int count2 = this.getMineshaftContext().getKillFailureLog().size();
      this.setStatusReason(str + ", " + idx + " killed, " + count2 + " closed, " + value + " s");
      return MineshaftStepOutcome.DONE;
   }

   private double resolveAmount(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts) {
      return mineshaftMobFact.isTracked() ? mineshaftMobFact.getReach() : mineshaftMobFact.getSpot().distanceTo(shaftFacts.getPlayer());
   }

   public static final Integer resolveSecondaryCount(MineshaftKillStep mineshaftKillStep) {
      return mineshaftKillStep.secondaryCount;
   }

   


   public MineshaftKillStep(MineshaftRunState mineshaftRunState, Integer intVal) {
      this(mineshaftRunState, intVal, (kotlin.jvm.functions.Function1) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
