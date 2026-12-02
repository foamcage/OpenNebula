package zip.nebula.client.feature.mining.mineshaft.step;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.CorpseEntry;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PackedBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.block.ClearStandingSpaceTask;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftDrillHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseLootStrategy;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseFilter;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.SeenCorpse;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftLeapPlanner;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftStopWalker;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTargetPlanner;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTourStop;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftWalkPlanner;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftObjectiveKind;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunCounters;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.vein.route.TunnelOpeningPlanner;
public final class MineshaftLootStep extends AbstractMineshaftStep {
   public final Set entries;
   public final boolean enabled;
   public final Function0 callback;
   public final MineshaftNavigationHelper noLeaps;
   public final MineshaftTargetPlanner mineshaftTargetPlanner;
   public ShaftPoint entry;
   public Vec3 position;
   public final HashSet trackedSet;
   public RotationHandle secondaryEntry;
   public boolean secondaryEnabled;
   public int count;
   public Long timestamp;
   public boolean altEnabled;
   public final Runnable task;
   public Long secondaryTimestamp;
   public Double amount;
   public Long altTimestamp;
   public BlockPos blockPos;
   public String text;
   public Long fallbackTimestamp;
   public final MineshaftDrillHelper noDrillOn;
   public long extraTimestamp;
   public final MineshaftWalkPlanner mineshaftWalkPlanner;
   public final MineshaftStopWalker mineshaftStopWalker;
   public boolean fallbackEnabled;
   public boolean extraEnabled;
   public Vec3 secondaryPosition;
   public Long auxTimestamp;
   public int secondaryCount;
   public final HashSet secondaryTrackedSet;
   public MineshaftFetchKeysStep mineshaftFetchKeys;
   public final BlockPassabilityGrid altEntry;
   public Pair pair;

   public MineshaftLootStep(MineshaftRunState mineshaftRunState, Set entries2, boolean enabled2, Function0 callback2) {
      super(mineshaftRunState);
      this.entries = entries2;
      this.enabled = enabled2;
      this.callback = callback2;
      this.noLeaps = new MineshaftNavigationHelper(new MineshaftLeapPlanner(this, "Loot"));
      this.mineshaftTargetPlanner = MineshaftTargetPlanner.COMPANION.resolveMineshaftTarget(mineshaftRunState);
      this.trackedSet = new HashSet();
      this.task = ((Runnable) () -> MineshaftLootStep.updateAltEnabled(this));
      this.noDrillOn = new MineshaftDrillHelper("Loot");
      this.mineshaftWalkPlanner = new MineshaftWalkPlanner();
      this.mineshaftStopWalker = this.callback == null ? new MineshaftStopWalker(this, "Loot") : null;
      this.secondaryTrackedSet = new HashSet();
      this.altEntry = MiningPositionHelper.createBlockExclusionPredicate(((kotlin.jvm.functions.Function0) () -> MineshaftLootStep.resolveEntryAlt(this, mineshaftRunState)));
   }

   public MineshaftLootStep(MineshaftRunState mineshaftRunState, Set set, boolean flag, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 8) != 0) {
         action = null;
      }

      this(mineshaftRunState, set, flag, action);
   }

   @Override
   public Boolean canClickHitResult(HitResult hitResult) {
      if (this.pair != null) {
         MineshaftDrillStep second = (MineshaftDrillStep)this.pair.getSecond();
         if (second != null) {
            Boolean boolVal = second.canClickHitResult(hitResult);
            if (boolVal != null) {
               return boolVal;
            }
         }
      }

      Boolean boolVal2 = this.noDrillOn.resolveFlagForHitResult(hitResult);
      if (boolVal2 == null) {
         boolVal2 = this.mineshaftStopWalker != null ? this.mineshaftStopWalker.resolveNoDrill(hitResult) : null;
      }

      return boolVal2;
   }

   @Override
   public void resetTask() {
      this.secondaryEnabled = false;
      this.timestamp = null;
      this.altEnabled = false;
      this.fallbackTimestamp = null;
      this.altTimestamp = null;
      this.blockPos = null;
      this.text = null;
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      long tick = shaftFactsAlt.getTick();
      this.updateEntry();
      MineshaftFetchKeysStep mineshaftFetchKeys2 = this.mineshaftFetchKeys;
      if (mineshaftFetchKeys2 != null) {
         return this.resolveMineshaftFetch(mineshaftFetchKeys2);
      } else if (this.noDrillOn.hasBlockPos()) {
         return this.resolveNoDrill();
      } else {
         String text2 = this.text;
         if (text2 != null) {
            return this.skipWithReason(text2);
         } else {
            if (this.blockPos != null) {
               BlockPos blockPos2 = this.blockPos;
               if (MinecraftAccessor.getPlayer().blockPosition().distManhattan(blockPos2) > 1) {
                  this.blockPos = null;
               }
            }

            this.processMineshaftLoot();
            this.processEntry(shaftFactsAlt);
            List list = MineshaftCorpseFilter.resolveItems(this.entries, this.getMineshaftContext(), shaftFactsAlt);
            MineshaftTourStop mineshaftTourStop = this.callback == null ? this.resolveLoot(list) : (MineshaftTourStop)this.callback.invoke();
            MineshaftStepOutcome mineshaftStepOutcome = this.resolveMineshaftStop(list, mineshaftTourStop);
            if (mineshaftStepOutcome != null) {
               return mineshaftStepOutcome;
            } else {
               CorpseEntry corpseEntry = this.resolveEntry(list, mineshaftTourStop);
               if (corpseEntry == null && (mineshaftTourStop != null ? mineshaftTourStop.getKind() : null) == MineshaftObjectiveKind.FOSSILS) {
                  return this.resolvePair(mineshaftTourStop);
               } else {
                  this.updatePair();
                  if (corpseEntry != null) {
                     return this.resolveRunning(corpseEntry, tick);
                  } else if (!list.isEmpty()) {
                     return MineshaftStepOutcome.RUNNING;
                  } else {
                     ShaftPoint shaftPoint = this.resolveEntriesSecondary(shaftFactsAlt);
                     if (shaftPoint != null) {
                        return this.resolveRunningAlt(shaftPoint, tick);
                     } else {
                        MineshaftFetchKeysStep mineshaftFetchKeysStep = this.resolveEntries(shaftFactsAlt);
                        if (mineshaftFetchKeysStep != null) {
                           return this.resolveMineshaftFetch(mineshaftFetchKeysStep);
                        } else {
                           return MineshaftStepOutcome.DONE;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void stopTask() {
      this.updatePair();
      if (this.mineshaftFetchKeys != null) {
         this.mineshaftFetchKeys.stopTask();
      }

      this.mineshaftFetchKeys = null;
      this.updateNoLeapsSecondary();
      this.mineshaftWalkPlanner.updateActiveJob();
      this.noDrillOn.updateState();
      if (this.mineshaftStopWalker != null) {
         this.mineshaftStopWalker.updateNoLeaps();
      }
   }

   private CorpseEntry resolveEntry(List list, MineshaftTourStop mineshaftTourStop) {
      if (list.isEmpty()) {
         return null;
      } else {
         Iterable iterable = list;
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            CorpseEntry corpseEntry = (CorpseEntry)item;
            if (Objects.equals(corpseEntry.getGridCell(), this.entry) && (this.secondaryEnabled || this.secondaryTimestamp != null || this.mineshaftWalkPlanner.isAltEntry())) {
               obj = item;
               break;
            }
         }

         obj = (CorpseEntry)obj;
         if ((CorpseEntry)obj == null) {
            obj = this.mineshaftTargetPlanner.resolveEntry(list, mineshaftTourStop);
            if (obj == null) {
               return null;
            }
         }

         CorpseEntry corpseEntry2 = (CorpseEntry)obj;
         this.updateEntry(corpseEntry2.getGridCell(), "the " + corpseEntry2.getCorpseType().getLabel() + " corpse");
         return corpseEntry2;
      }
   }

   private MineshaftTourStop resolveLoot(List list) {
      return this.mineshaftTargetPlanner.resolveSecondaryEntries(this.resolveMineshaftTarget(list), "Loot");
   }

   private List resolveMineshaftTarget(List list) {
      Iterable iterable = list;
      MineshaftTargetPlanner mineshaftTargetPlanner2 = this.mineshaftTargetPlanner;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         CorpseEntry corpseEntry = (CorpseEntry)item;
         list2.add(mineshaftTargetPlanner2.resolveCorpse(corpseEntry));
      }

      return CollectionsKt.plus((List)list2, this.enabled ? this.mineshaftTargetPlanner.getItems() : CollectionsKt.emptyList());
   }

   private MineshaftStepOutcome resolveMineshaftStop(List list, MineshaftTourStop mineshaftTourStop) {
      if (this.mineshaftStopWalker == null) {
         return null;
      } else {
         MineshaftStopWalker mineshaftStopWalker2 = this.mineshaftStopWalker;
         if (mineshaftTourStop != null && !this.mineshaftTargetPlanner.isEnabled() && !mineshaftStopWalker2.isAltPosition()) {
            this.updatePair();
            this.updateNoLeapsSecondary();
            Iterable iterable = this.resolveMineshaftTarget(list);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               MineshaftTourStop mineshaftTourStop2 = (MineshaftTourStop)item;
               list2.add(mineshaftTourStop2.getSpot());
            }
            return switch (MineshaftLootStep.StateSnapshot.stateIndices[mineshaftStopWalker2.resolveEntry((List)list2).ordinal()]) {
               case 1 -> MineshaftStepOutcome.RUNNING;
               case 2 -> {
                  this.mineshaftTargetPlanner.updateEntry();
                  yield MineshaftStepOutcome.RUNNING;
               }
               case 3 -> null;
               default -> throw new NoWhenBranchMatchedException();
            };
         } else {
            if (mineshaftStopWalker2.isAltEntry()) {
               mineshaftStopWalker2.updateNoLeaps();
            }

            return null;
         }
      }
   }

   private MineshaftStepOutcome resolvePair(MineshaftTourStop mineshaftTourStop) {
      MineshaftDrillStep mineshaftDrillStep;
      label29: {
         if (this.pair != null) {
            Pair pair2 = this.pair;
            Pair pair3 = Objects.equals(pair2.getFirst(), mineshaftTourStop.getId()) ? pair2 : null;
            if (pair3 != null) {
               mineshaftDrillStep = (MineshaftDrillStep)pair3.getSecond();
               if (mineshaftDrillStep != null) {
                  break label29;
               }
            }
         }

         MineshaftDrillStep mineshaftDrillStep2 = new MineshaftDrillStep(this.getMineshaftContext(), this.mineshaftTargetPlanner.resolveItems(mineshaftTourStop));
         this.updatePair();
         this.updateEntrySecondary();
         mineshaftDrillStep2.resetTask();
         this.pair = TuplesKt.to(mineshaftTourStop.getId(), mineshaftDrillStep2);
         NebulaChatLogger.logText("Mineshaft", "Loot: mining " + this.mineshaftTargetPlanner.resolveFossils(mineshaftTourStop));
         mineshaftDrillStep = mineshaftDrillStep2;
      }

      MineshaftDrillStep mineshaftDrillStep3 = mineshaftDrillStep;
      if (mineshaftDrillStep3.tickTask() == MineshaftStepOutcome.RUNNING) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         this.updatePair();
         this.mineshaftTargetPlanner.setItems(mineshaftTourStop);
         NebulaChatLogger.logText("Mineshaft", "Loot: left " + this.mineshaftTargetPlanner.resolveFossils(mineshaftTourStop) + ", " + mineshaftDrillStep3.getStatusReason());
         return MineshaftStepOutcome.RUNNING;
      }
   }

   private void updatePair() {
      if (this.pair != null) {
         MineshaftDrillStep second = (MineshaftDrillStep)this.pair.getSecond();
         if (second != null) {
            second.stopTask();
         }
      }

      this.pair = null;
   }

   private void updateEntry() {
      if (this.entry != null) {
         ShaftPoint entry2 = this.entry;
         if (this.secondaryTimestamp != null) {
            Iterable items = MineshaftCorpseDetector.INSTANCE.getItems();
            Iterator it = items.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  CorpseEntry corpseEntry = (CorpseEntry)item;
                  if (!Objects.equals(corpseEntry.getGridCell(), entry2)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            obj = (CorpseEntry)obj;
            if ((CorpseEntry)obj != null) {
               CorpseEntry corpseEntry2 = (CorpseEntry)obj;
               if (corpseEntry2.isLooted()
                  && MineshaftCorpseKeySelector.INSTANCE.getLookupMap().containsKey(corpseEntry2.getCorpseType())
                  && this.getMineshaftContext().getCorpseInventoryTracker().getTrackedSet().add(entry2)) {
                  this.getMineshaftContext().getCorpseInventoryTracker().getSecondaryEntriesMap().merge(corpseEntry2.getCorpseType(), 1, ((java.util.function.BiFunction) (arg, obj3) -> MineshaftLootStep.resolveCount(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj3)));
               }
            }
         }
      }
   }

   private void processEntry(ShaftFacts shaftFacts) {

      for (FrozenCorpseTier frozenCorpseTier : ((Iterable<FrozenCorpseTier>)(this.entries))) {
         if (!MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFacts(shaftFacts, frozenCorpseTier) && shaftFacts.countCorpsesOfType(frozenCorpseTier) != 0 && this.secondaryTrackedSet.add(frozenCorpseTier)) {
            String str = MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFactsPrimary(shaftFacts, frozenCorpseTier) && !this.getMineshaftContext().getCorpseInventoryTracker().getFallbackEntriesMap().containsKey(frozenCorpseTier)
               ? ", taken from storage once only key corpses are left"
               : "";
            String label = frozenCorpseTier.getLabel();
            Object obj = MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(frozenCorpseTier);
            String text2 = label;
            NebulaChatLogger.logText("Mineshaft", "Loot: the " + text2 + " corpses wait, no " + obj + " in the inventory" + str);
         }
      }
   }

   private MineshaftFetchKeysStep resolveEntries(ShaftFacts shaftFacts) {
      Iterable entries2 = this.entries;
      Collection list = new ArrayList();

      for (Object item : entries2) {
         FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier)item;
         if (!MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFacts(shaftFacts, frozenCorpseTier)
            && MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFactsPrimary(shaftFacts, frozenCorpseTier)
            && !this.getMineshaftContext().getCorpseInventoryTracker().getFallbackEntriesMap().containsKey(frozenCorpseTier)) {
            list.add(item);
         }
      }

      Set set = CollectionsKt.toSet((List)list);
      if (set.isEmpty()) {
         return null;
      } else {
         this.updateNoLeapsSecondary();
         MineshaftFetchKeysStep mineshaftFetchKeysStep = new MineshaftFetchKeysStep(this.getMineshaftContext(), set, "Loot");
         mineshaftFetchKeysStep.resetTask();
         this.mineshaftFetchKeys = mineshaftFetchKeysStep;
         return mineshaftFetchKeysStep;
      }
   }

   private MineshaftStepOutcome resolveMineshaftFetch(MineshaftFetchKeysStep mineshaftFetchKeysStep) {
      if (mineshaftFetchKeysStep.tickTask() == MineshaftStepOutcome.RUNNING) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         this.mineshaftFetchKeys = null;
         this.secondaryTrackedSet.clear();
         return MineshaftStepOutcome.RUNNING;
      }
   }

   private ShaftPoint resolveEntriesSecondary(ShaftFacts shaftFacts) {
      Iterable entries2 = this.entries;
      int idx = 0;
      Collection list = new ArrayList();

      for (Object item : entries2) {
         FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier)item;
         if (MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFacts(shaftFacts, frozenCorpseTier)) {
            list.add(item);
         }
      }

      entries2 = (List)list;
      idx = 0;

      for (Object item2 : entries2) {
         FrozenCorpseTier frozenCorpseTier2 = (FrozenCorpseTier)item2;
         byte sizeDp = 0;
         Iterable tabCorpses = shaftFacts.getTabCorpses();
         int index;
         if (tabCorpses instanceof Collection && ((Collection)tabCorpses).isEmpty()) {
            index = 0;
         } else {
            int index2 = 0;

            for (Object item3 : tabCorpses) {
               TabCorpse tabCorpse = (TabCorpse)item3;
               if (tabCorpse.getType() == frozenCorpseTier2) {
                  if (++index2 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index = index2;
         }

         tabCorpses = shaftFacts.getCorpses();
         int index3 = index;
         if (tabCorpses instanceof Collection && ((Collection)tabCorpses).isEmpty()) {
            index = 0;
         } else {
            int index4 = 0;

            for (Object item4 : tabCorpses) {
               SeenCorpse seenCorpse = (SeenCorpse)item4;
               if (seenCorpse.getType() == frozenCorpseTier2) {
                  if (++index4 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index = index4;
         }

         int index5 = index;
         int index6 = index3 - index5;
         int index7 = Math.max(sizeDp, index6);
         idx += index7;
      }

      if (idx <= 0) {
         return null;
      } else {
         List candidateSpots = shaftFacts.getCandidateSpots();
         Iterable iterable = candidateSpots;
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item5 = it.next();
               ShaftPoint shaftPoint = (ShaftPoint)item5;
               if (!Objects.equals(shaftPoint, this.entry)) {
                  continue;
               }

               obj = item5;
               break;
            }

         obj = (ShaftPoint)obj;
         if ((ShaftPoint)obj == null) {
            Iterable iterable2 = candidateSpots;
            Iterator it2 = iterable2.iterator();
            if (!it2.hasNext()) {
               obj = null;
            } else {
               Object item6 = it2.next();
               if (!it2.hasNext()) {
                  obj = item6;
               } else {
                  ShaftPoint shaftPoint2 = (ShaftPoint)item6;
                  double distance = shaftPoint2.distanceTo(shaftFacts.getPlayer());

                  do {
                     Object item7 = it2.next();
                     ShaftPoint shaftPoint3 = (ShaftPoint)item7;
                     double distance2 = shaftPoint3.distanceTo(shaftFacts.getPlayer());
                     if (Double.compare(distance, distance2) > 0) {
                        item6 = item7;
                        distance = distance2;
                     }
                  } while (it2.hasNext());

                  obj = item6;
               }
            }

            obj = (ShaftPoint)obj;
            if ((ShaftPoint)obj == null) {
               return null;
            }
         }

         ShaftPoint shaftPoint4 = (ShaftPoint)obj;
         this.updateEntry(shaftPoint4, "the corpse spot");
         return shaftPoint4;
      }
   }

   private void updateEntry(ShaftPoint shaftPoint, String str) {
      if (!Objects.equals(shaftPoint, this.entry)) {
         this.updateNoLeapsSecondary();
         if (this.entry != null) {
            ShaftPoint entry2 = this.entry;
            this.getMineshaftContext().getOrCreateCorpseAttempt(entry2).setTimestamp(null);
         }

         this.entry = shaftPoint;
         this.position = null;
         this.trackedSet.clear();
         this.secondaryTimestamp = null;
         this.extraTimestamp = 0L;
         this.mineshaftWalkPlanner.updateActiveJob();
         this.extraEnabled = false;
         this.auxTimestamp = null;
         this.getMineshaftContext().getOrCreateCorpseAttempt(shaftPoint);
         NebulaChatLogger.logText("Mineshaft", "Loot: going to " + str + " at " + this.resolveText(shaftPoint));
      }
   }

   private MineshaftStepOutcome resolveRunning(CorpseEntry corpseEntry, long longVal) {
      AABB bounds = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      MineshaftRunCounters orCreateCorpseAttempt = this.getMineshaftContext().getOrCreateCorpseAttempt(corpseEntry.getGridCell());
      ArmorStand armorStand = corpseEntry.getArmorStand();
      if (armorStand != null) {
         ArmorStand armorStand2 = armorStand;
         armorStand = !armorStand2.isRemoved() ? armorStand2 : null;
      } else {
         armorStand = null;
      }

      ArmorStand armorStand3;
      label158: {
         armorStand3 = armorStand;
         if (armorStand3 != null) {
            bounds = armorStand3.getBoundingBox();
            if (bounds != null) {
               break label158;
            }
         }

         bounds = this.resolveBounds(corpseEntry.getPosition());
      }

      AABB bounds2 = bounds;
      this.amount = armorStand3 != null ? (double)armorStand3.getEyeHeight() : null;
      Vec3 eyePosition = player.getEyePosition();
      if (this.secondaryEnabled) {
         if (armorStand3 != null && MiningPositionHelper.distanceToBox(bounds2, eyePosition) <= player.entityInteractionRange()) {
            return this.resolveRunning(armorStand3, bounds2, orCreateCorpseAttempt, longVal);
         }

         this.updateNoLeapsSecondary();
         int secondaryCount2 = orCreateCorpseAttempt.getSecondaryCount();
         orCreateCorpseAttempt.setSecondaryCount(secondaryCount2 + 1);
      }

      if (armorStand3 != null
         && player.onGround()
         && !this.trackedSet.contains(player.blockPosition())
         && MiningPositionHelper.distanceToBox(bounds2, eyePosition) <= 2.7
         && MiningPositionHelper.isWithinInteractionReachDefault(bounds2, eyePosition, 0.0, 4, null)
         && this.canHandleBounds(bounds2)) {
         this.updateNoLeaps();
         return this.resolveRunning(armorStand3, bounds2, orCreateCorpseAttempt, longVal);
      } else if (longVal < this.extraTimestamp) {
         return MineshaftStepOutcome.RUNNING;
      } else if (this.position == null && this.blockPos == null && ClearStandingSpaceTask.isReady()) {
         return this.resolveAltTimestamp(orCreateCorpseAttempt, longVal);
      } else {
         this.altTimestamp = null;
         if (this.position == null && this.mineshaftWalkPlanner.isAltEntry() && !this.extraEnabled) {
            return this.resolveMineshaftWalk(corpseEntry, orCreateCorpseAttempt, longVal, null);
         } else {
            this.extraEnabled = false;
            Vec3 position2 = this.position;
            if (this.position == null) {
               CorpseLootStrategy corpseLootStrategy = MiningPositionHelper.planApproachToTarget(bounds2, this.trackedSet, this.altEntry, this.resolveAmount(bounds2));
               if (!(corpseLootStrategy instanceof CorpseLootStrategy.At)) {
                  if (corpseLootStrategy instanceof CorpseLootStrategy.Unreachable) {
                     return this.resolveMineshaftWalk(corpseEntry, orCreateCorpseAttempt, longVal, (CorpseLootStrategy.Unreachable)corpseLootStrategy);
                  }

                  if (Objects.equals(corpseLootStrategy, CorpseLootStrategy.Helper.INSTANCE)) {
                     return this.resolveMineshaft(corpseEntry.getGridCell(), "no cell within reach of it");
                  }

                  throw new NoWhenBranchMatchedException();
               }

               position2 = this.resolveMineshaftWalk((CorpseLootStrategy.At)corpseLootStrategy);
            }

            Vec3 vec = position2;
            switch (MineshaftLootStep.StateSnapshot.secondaryStateIndices[this.noLeaps.resolvePhaseForVec(vec, 0.4, bounds2.getCenter(), longVal).ordinal()]) {
               case 1:
                  break;
               case 2:
                  this.updateBlockPos(orCreateCorpseAttempt, vec, this.noLeaps.getLabel(), longVal);
                  break;
               case 3:
                  if (armorStand3 != null) {
                     if (!(MiningPositionHelper.distanceToBox(bounds2, player.getEyePosition()) > player.entityInteractionRange())) {
                        this.updateNoLeaps();
                        if (!this.canHandleBounds(bounds2) || !MiningPositionHelper.isWithinInteractionReach(bounds2, player.getEyePosition(), player.entityInteractionRange())) {
                           MineshaftStepOutcome mineshaftStepOutcome = this.resolveNoDrill(bounds2, orCreateCorpseAttempt);
                           if (mineshaftStepOutcome != null) {
                              return mineshaftStepOutcome;
                           }
                        }

                        return this.resolveRunning(armorStand3, bounds2, orCreateCorpseAttempt, longVal);
                     }

                     this.updateBlockPos(orCreateCorpseAttempt, vec, "it ended out of reach", longVal);
                  }
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            if (armorStand3 == null) {
               this.computeDistance(corpseEntry.getPosition(), orCreateCorpseAttempt, longVal);
            } else {
               this.fallbackTimestamp = null;
            }

            return MineshaftStepOutcome.RUNNING;
         }
      }
   }

   private void updateNoLeaps() {
      this.noLeaps.updateStatePrimary();
      this.secondaryEnabled = true;
      this.count = 0;
      this.timestamp = null;
      this.altEnabled = false;
   }

   private Vec3 resolveMineshaftWalk(CorpseLootStrategy.At at) {
      this.mineshaftWalkPlanner.updateActiveJob();
      this.position = at.getCell();
      BlockPos blocker = at.getBlocker();
      if (blocker != null) {
         BlockPos pos = blocker;
         String str = BlockPos.containing(at.getCell()).toShortString();
         String text2 = MinecraftAccessor.getLevel().getBlockState(pos).getBlock().getName().getString();
         String text3 = pos.toShortString();
         String text4 = text2;
         String text5 = str;
         NebulaChatLogger.logText("Mineshaft", "Loot: standing at " + text5 + " to break " + text4 + " at " + text3 + " in front of the corpse");
      }

      return at.getCell();
   }

   private boolean canHandleBounds(AABB bounds) {
      return MiningPositionHelper.canReachTargetDefault(
         bounds, MinecraftAccessor.getPlayer().position(), 0.0, this.resolveAmount(bounds), MinecraftAccessor.getPlayer().isShiftKeyDown(), 4, null
      );
   }

   private double resolveAmount(AABB bounds) {
      return this.amount != null ? this.amount : MiningPositionHelper.getDefaultAimHeight(bounds);
   }

   private MineshaftStepOutcome resolveMineshaftWalk(CorpseEntry corpseEntry, MineshaftRunCounters mineshaftRunCounters, long longVal, CorpseLootStrategy.Unreachable unreachable) {
      if (!this.mineshaftWalkPlanner.isAltEntry()) {
         if (unreachable == null) {
            return MineshaftStepOutcome.RUNNING;
         }

         List cells = unreachable.getCells();
         if (cells == null) {
            return MineshaftStepOutcome.RUNNING;
         }

         List list = cells;
         int idx = 32 - mineshaftRunCounters.getExtraCount();
         if (idx <= 0) {
            return this.resolveMineshaft(corpseEntry.getGridCell(), "32 blocks broken and still no way");
         }

         if (mineshaftRunCounters.getAuxCount() >= 12) {
            return this.resolveMineshaft(corpseEntry.getGridCell(), "12 plans and still no way");
         }

         int auxCount = mineshaftRunCounters.getAuxCount();
         mineshaftRunCounters.setAuxCount(auxCount + 1);
         this.mineshaftWalkPlanner.updateBlockPos(BlockPos.containing(corpseEntry.getPosition()), list, idx, mineshaftRunCounters.getTrackedSet());
         this.secondaryPosition = null;
         NebulaChatLogger.logText(
            "Mineshaft",
            "Loot: no cell a walk reaches near the corpse at " + this.resolveText(corpseEntry.getGridCell()) + ", planning a way (" + list.size() + " cells in reach)"
         );
      }

      MineshaftWalkPlanner.Contract contract = this.mineshaftWalkPlanner.resolveExtraEntry(this.auxTimestamp);
      MineshaftStepOutcome mineshaftStepOutcome;
      if (Objects.equals(contract, MineshaftWalkPlanner.Contract.WaitSpec.INSTANCE)) {
         mineshaftStepOutcome = MineshaftStepOutcome.RUNNING;
      } else if (contract instanceof MineshaftWalkPlanner.Contract.Mine) {
         this.noLeaps.updateStatePrimary();
         this.secondaryPosition = null;
         mineshaftStepOutcome = this.resolveNoDrill(((MineshaftWalkPlanner.Contract.Mine)contract).getBlock(), mineshaftRunCounters, true, null);
      } else if (contract instanceof MineshaftWalkPlanner.Contract.Walk) {
         mineshaftStepOutcome = this.resolveRunning(((MineshaftWalkPlanner.Contract.Walk)contract).getFeet(), mineshaftRunCounters, longVal);
      } else if (Objects.equals(contract, MineshaftWalkPlanner.Contract.UsedSpec.INSTANCE)) {
         this.mineshaftWalkPlanner.updateActiveJob();
         mineshaftStepOutcome = MineshaftStepOutcome.RUNNING;
      } else {
         if (!(contract instanceof MineshaftWalkPlanner.Contract.Stop)) {
            throw new NoWhenBranchMatchedException();
         }

         mineshaftStepOutcome = this.resolveMineshaft(corpseEntry.getGridCell(), ((MineshaftWalkPlanner.Contract.Stop)contract).getWhy());
      }

      return mineshaftStepOutcome;
   }

   private MineshaftStepOutcome resolveRunning(Vec3 vec, MineshaftRunCounters mineshaftRunCounters, long longVal) {
      switch (MineshaftLootStep.StateSnapshot.secondaryStateIndices[this.noLeaps.resolvePhaseForVec(vec, 0.4, null, longVal).ordinal()]) {
         case 1:
            break;
         case 2:
            this.mineshaftWalkPlanner.updateActiveJob();
            this.updateBlockPos(mineshaftRunCounters, vec, this.noLeaps.getLabel(), longVal);
            break;
         case 3:
            if (Objects.equals(this.secondaryPosition, vec)) {
               this.mineshaftWalkPlanner.updateActiveJob();
               this.updateBlockPos(mineshaftRunCounters, vec, "the way's next block is out of reach from its cell", longVal);
            } else {
               this.secondaryPosition = vec;
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      return MineshaftStepOutcome.RUNNING;
   }

   private MineshaftStepOutcome resolveAltTimestamp(MineshaftRunCounters mineshaftRunCounters, long longVal) {
      long val;
      if (this.altTimestamp != null) {
         val = this.altTimestamp;
      } else {
         this.altTimestamp = longVal;
         val = longVal;
      }

      long val2 = val;
      if (!ClearStandingSpaceTask.isReadyPrimary() && longVal - val2 < 20L) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         this.altTimestamp = null;
         BlockPos pos = mineshaftRunCounters.getExtraCount() < 32 ? ClearStandingSpaceTask.resolveBlockPosForContext(MiningPositionHelper.getWORLD_BLOCK_SAMPLER(), this.altEntry) : null;
         if (pos != null) {
            return this.resolveNoDrill(pos, mineshaftRunCounters, true, ClearStandingSpaceTask.transformLabel("Loot", pos));
         } else {
            BlockPos pos2 = MinecraftAccessor.getPlayer().blockPosition();
            this.blockPos = pos2;
            String str = mineshaftRunCounters.getExtraCount() >= 32 ? "32 blocks broken" : "nothing to break";
            NebulaChatLogger.logText("Mineshaft", "Loot: wedged at " + pos2.toShortString() + ", " + str + ", walking from here anyway");
            return MineshaftStepOutcome.RUNNING;
         }
      }
   }

   private MineshaftStepOutcome resolveRunning(ArmorStand armorStand, AABB bounds, MineshaftRunCounters mineshaftRunCounters, long longVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      RotationHandle rotationHandle = RotationController.invokeWithDefaults(
         RotationController.INSTANCE,
         new EntityAim(armorStand, player.entityInteractionRange()),
         new AimSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, this.task, null, 44, null),
         false,
         4,
         null
      );
      this.secondaryEntry = rotationHandle;
      Long secondaryTimestamp2 = this.secondaryTimestamp;
      if (secondaryTimestamp2 != null) {
         return longVal - secondaryTimestamp2 >= 10L ? this.resolveRunning(mineshaftRunCounters) : MineshaftStepOutcome.RUNNING;
      } else {
         boolean flag = this.canHandleBounds(bounds);
         boolean matched = !flag || this.altEnabled || !MiningPositionHelper.isWithinInteractionReach(bounds, player.getEyePosition(), player.entityInteractionRange());
         this.timestamp = matched ? this.timestamp != null ? this.timestamp : longVal : null;
         Long timestamp2 = this.timestamp;
         if (timestamp2 != null && (ClearStandingSpaceTask.isReadyPrimary() || longVal - timestamp2 >= 20L)) {
            MineshaftStepOutcome mineshaftStepOutcome = this.resolveNoDrill(bounds, mineshaftRunCounters);
            if (mineshaftStepOutcome != null) {
               return mineshaftStepOutcome;
            }
         }

         if (rotationHandle.isState() && flag) {
            this.scheduleWaitCondition(false, ((kotlin.jvm.functions.Function1) hitResult -> MineshaftLootStep.canHandleArmorStand(armorStand, (HitResult) hitResult)), ((kotlin.jvm.functions.Function0) () -> MineshaftLootStep.resolveSecondaryTimestamp(this, longVal)));
         }

         if (InteractionChecks.isNoScreenOpen()) {
            this.count++;
            if (this.count >= 80) {
               return this.resolveRunning(mineshaftRunCounters);
            }
         }

         return MineshaftStepOutcome.RUNNING;
      }
   }

   private MineshaftStepOutcome resolveNoDrill(AABB bounds, MineshaftRunCounters mineshaftRunCounters) {
      if (this.noDrillOn.isReady()) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         BlockPos pos = MiningPositionHelper.findObstructingBlock(
            bounds, player.position(), player.getEyePosition(), this.resolveAmount(bounds), player.isShiftKeyDown()
         );
         if (pos == null) {
            return null;
         } else {
            BlockPos pos2 = pos;
            if (!MiningPositionHelper.canSafelyBreakObstruction(pos2, player.position(), player.getBoundingBox(), player.isShiftKeyDown(), this.altEntry)) {
               return this.resolveRunning(mineshaftRunCounters);
            } else {
               BlockState blockState = MinecraftAccessor.getLevel().getBlockState(pos2);
               long val = pos2.asLong();
               Long timestamp2 = mineshaftRunCounters.getTimestamp();
               boolean flag = timestamp2 != null && val == timestamp2;
               if (!flag && mineshaftRunCounters.getFallbackCount() >= 6) {
                  return this.resolveMineshaft(this.entry, "6 blocks uncovered");
               } else {
                  if (!flag) {
                     int fallbackCount = mineshaftRunCounters.getFallbackCount();
                     mineshaftRunCounters.setFallbackCount(fallbackCount + 1);
                  }

                  String text2 = blockState.getBlock().getName().getString();
                  String str = pos2.toShortString();
                  int fallbackCount2 = mineshaftRunCounters.getFallbackCount();
                  String text3 = str;
                  String text4 = text2;
                  return this.resolveNoDrill(pos2, mineshaftRunCounters, false, "Loot: breaking " + text4 + " at " + text3 + " in front of the corpse (uncover " + fallbackCount2 + ")");
               }
            }
         }
      }
   }

   private MineshaftStepOutcome resolveNoDrill(BlockPos pos, MineshaftRunCounters mineshaftRunCounters, boolean flag, String str) {
      if (this.noDrillOn.isReady()) {
         return MineshaftStepOutcome.RUNNING;
      } else {
         Iterable iterable = ClearStandingSpaceTask.resolveItemSetForBounds(null, 1, null);
         boolean matched = false;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlockPos pos2 = (BlockPos)item;
            list.add(new PackedBlockPos(pos2.getX(), pos2.getY(), pos2.getZ()));
         }

         List list2 = (List)list;
         if (TunnelOpeningPlanner.INSTANCE
            .isSafeToBreakStep(MiningPositionHelper.getWORLD_BLOCK_SAMPLER(), this.altEntry, new PackedBlockPos(pos.getX(), pos.getY(), pos.getZ()), list2)) {
            return flag ? this.resolveAuxTimestamp(pos, mineshaftRunCounters) : this.resolveRunning(mineshaftRunCounters);
         } else {
            Integer preferredMineSlot = this.getMineshaftContext().getPreferredMineSlot();
            if (preferredMineSlot != null) {
               int idx = preferredMineSlot;
               this.noLeaps.updateStatePrimary();
               if (this.secondaryEntry != null) {
                  this.secondaryEntry.processTarget();
               }

               this.secondaryEntry = null;
               this.cancelWaitCondition();
               long val = pos.asLong();
               Long timestamp2 = mineshaftRunCounters.getTimestamp();
               matched = timestamp2 != null && val == timestamp2;
               if (flag && !matched) {
                  int extraCount = mineshaftRunCounters.getExtraCount();
                  mineshaftRunCounters.setExtraCount(extraCount + 1);
               }

               mineshaftRunCounters.setTimestamp(pos.asLong());
               this.secondaryCount = MinecraftAccessor.getPlayer().getBlockY();
               this.fallbackEnabled = flag;
               this.noDrillOn.applyBlockPos(pos, idx);
               String text2 = str;
               if (str == null) {
                  text2 = "Loot: breaking "
                     + MinecraftAccessor.getLevel().getBlockState(pos).getBlock().getName().getString()
                     + " at "
                     + pos.toShortString()
                     + " to open the way";
               }

               NebulaChatLogger.logText("Mineshaft", text2);
               return this.resolveNoDrill();
            } else {
               return this.resolveMineshaft(this.entry, "no drill on the hotbar");
            }
         }
      }
   }

   private MineshaftStepOutcome resolveNoDrill() {
      BlockPos blockPos2 = this.noDrillOn.getBlockPos();
      MineshaftRunCounters orCreateCorpseAttempt = this.getMineshaftContext().getOrCreateCorpseAttempt(this.entry);
      switch (MineshaftLootStep.StateSnapshot.altStateIndices[this.noDrillOn.getWorkingOption().ordinal()]) {
         case 1:
            return MineshaftStepOutcome.RUNNING;
         case 2:
            orCreateCorpseAttempt.setTimestamp(null);
            this.auxTimestamp = null;
            this.count = 0;
            this.timestamp = null;
            this.altEnabled = false;
            if (this.fallbackEnabled) {
               this.mineshaftWalkPlanner.setMineshaftGrid(blockPos2);
               this.position = null;
               this.extraEnabled = true;
               if (MinecraftAccessor.getPlayer().getBlockY() != this.secondaryCount) {
                  this.mineshaftWalkPlanner.updateActiveJob();
               }
            }

            return MineshaftStepOutcome.RUNNING;
         case 3:
            orCreateCorpseAttempt.getTrackedSet().add(blockPos2.asLong());
            orCreateCorpseAttempt.setTimestamp(null);
            this.auxTimestamp = null;
            if (this.fallbackEnabled) {
               this.mineshaftWalkPlanner.updateActiveJob();
               return MineshaftStepOutcome.RUNNING;
            }

            return this.resolveRunning(orCreateCorpseAttempt);
         case 4:
            if (this.fallbackEnabled) {
               return this.resolveAuxTimestamp(blockPos2, orCreateCorpseAttempt);
            }

            int secondaryCount2 = orCreateCorpseAttempt.getSecondaryCount();
            orCreateCorpseAttempt.setSecondaryCount(secondaryCount2 + 1);
            this.updateNoLeapsSecondary();
            return MineshaftStepOutcome.RUNNING;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private MineshaftStepOutcome resolveAuxTimestamp(BlockPos pos, MineshaftRunCounters mineshaftRunCounters) {
      Long auxTimestamp2 = this.auxTimestamp;
      long val = pos.asLong();
      if (auxTimestamp2 != null && auxTimestamp2 == val) {
         this.auxTimestamp = null;
         mineshaftRunCounters.setTimestamp(null);
         mineshaftRunCounters.getTrackedSet().add(pos.asLong());
         this.mineshaftWalkPlanner.updateActiveJob();
         return MineshaftStepOutcome.RUNNING;
      } else {
         this.auxTimestamp = pos.asLong();
         return MineshaftStepOutcome.RUNNING;
      }
   }

   private MineshaftStepOutcome resolveRunning(MineshaftRunCounters mineshaftRunCounters) {
      int altCount = mineshaftRunCounters.getAltCount();
      mineshaftRunCounters.setAltCount(altCount + 1);
      this.trackedSet.add(MinecraftAccessor.getPlayer().blockPosition());
      if (this.position != null) {
         Vec3 position2 = this.position;
         this.trackedSet.add(BlockPos.containing(position2));
      }

      this.position = null;
      this.updateNoLeapsSecondary();
      return MineshaftStepOutcome.RUNNING;
   }

   private void updateBlockPos(MineshaftRunCounters mineshaftRunCounters, Vec3 vec, String str, long longVal) {
      BlockPos blockPos2 = this.blockPos;
      if (blockPos2 != null && MinecraftAccessor.getPlayer().blockPosition().distManhattan(blockPos2) <= 1) {
         this.noLeaps.updateStatePrimary();
         this.text = "wedged at " + blockPos2.toShortString() + ", nothing frees me (the walk from there failed, " + str + ")";
      } else {
         int count2 = mineshaftRunCounters.getCount();
         mineshaftRunCounters.setCount(count2 + 1);
         this.trackedSet.add(BlockPos.containing(vec));
         this.position = null;
         this.noLeaps.updateStatePrimary();
         this.extraTimestamp = longVal + 20L;
      }
   }

   private void computeDistance(Vec3 vec, MineshaftRunCounters mineshaftRunCounters, long longVal) {
      if (MinecraftAccessor.getPlayer().position().distanceTo(vec) > 12.0) {
         this.fallbackTimestamp = null;
      } else {
         long val;
         if (this.fallbackTimestamp != null) {
            val = this.fallbackTimestamp;
         } else {
            this.fallbackTimestamp = longVal;
            val = longVal;
         }

         long val2 = val;
         if (longVal - val2 >= 40L) {
            this.fallbackTimestamp = longVal;
            int count2 = mineshaftRunCounters.getCount();
            mineshaftRunCounters.setCount(count2 + 1);
         }
      }
   }

   private MineshaftStepOutcome resolveRunningAlt(ShaftPoint shaftPoint, long longVal) {
      MineshaftRunCounters orCreateCorpseAttempt = this.getMineshaftContext().getOrCreateCorpseAttempt(shaftPoint);
      if (orCreateCorpseAttempt.getCount() >= 3) {
         return this.resolveRunningExtra(shaftPoint, "3 walks failed");
      } else {
         Vec3 vec = MineshaftVectorUtil.toVec3(shaftPoint);
         AABB bounds = this.resolveBounds(vec);
         this.amount = null;
         if (longVal >= this.extraTimestamp) {
            if (this.position == null && this.blockPos == null && ClearStandingSpaceTask.isReady()) {
               return this.resolveAltTimestamp(orCreateCorpseAttempt, longVal);
            }

            this.altTimestamp = null;
            Vec3 position2 = this.position;
            if (this.position == null) {
               CorpseLootStrategy corpseLootStrategy = MiningPositionHelper.planApproachToTargetDefault(bounds, this.trackedSet, this.altEntry, 0.0, 8, null);
               if (corpseLootStrategy instanceof CorpseLootStrategy.At) {
                  position2 = this.resolveMineshaftWalk((CorpseLootStrategy.At)corpseLootStrategy);
               } else if (corpseLootStrategy instanceof CorpseLootStrategy.Unreachable) {
                  WalkPath walk = ((CorpseLootStrategy.Unreachable)corpseLootStrategy).getWalk();
                  if (walk == null) {
                     return this.resolveRunningExtra(shaftPoint, "no cell near it a walk reaches");
                  }

                  List raw = walk.getRaw();
                  if (raw == null) {
                     return this.resolveRunningExtra(shaftPoint, "no cell near it a walk reaches");
                  }

                  PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(raw);
                  if (pathPoint == null) {
                     return this.resolveRunningExtra(shaftPoint, "no cell near it a walk reaches");
                  }

                  position2 = pathPoint.getFeet();
                  if (position2 == null) {
                     return this.resolveRunningExtra(shaftPoint, "no cell near it a walk reaches");
                  }

                  Vec3 vec2 = position2;
                  position2 = vec2.distanceTo(vec) <= 12.0 ? vec2 : null;
                  if (position2 == null) {
                     return this.resolveRunningExtra(shaftPoint, "no cell near it a walk reaches");
                  }

                  Vec3 vec3 = position2;
                  this.position = vec3;
                  position2 = vec3;
               } else {
                  if (!Objects.equals(corpseLootStrategy, CorpseLootStrategy.Helper.INSTANCE)) {
                     throw new NoWhenBranchMatchedException();
                  }

                  position2 = MiningPositionHelper.findBestStandPosition(bounds, false, this.trackedSet);
                  if (position2 == null) {
                     return this.resolveRunningExtra(shaftPoint, "no cell to stand on near it");
                  }

                  Vec3 vec4 = position2;
                  this.position = vec4;
                  position2 = vec4;
               }
            }

            Vec3 vec5 = position2;
            if (this.noLeaps.resolvePhaseForVec(vec5, 0.4, bounds.getCenter(), longVal) == MineshaftNavigationHelper.Phase.FAILED) {
               this.updateBlockPos(orCreateCorpseAttempt, vec5, this.noLeaps.getLabel(), longVal);
            }
         }

         if (MinecraftAccessor.getPlayer().position().distanceTo(vec) > 12.0) {
            this.fallbackTimestamp = null;
            return MineshaftStepOutcome.RUNNING;
         } else {
            long val;
            if (this.fallbackTimestamp != null) {
               val = this.fallbackTimestamp;
            } else {
               this.fallbackTimestamp = longVal;
               val = longVal;
            }

            long val2 = val;
            return longVal - val2 >= 40L ? this.resolveRunningExtra(shaftPoint, "no corpse showed up there") : MineshaftStepOutcome.RUNNING;
         }
      }
   }

   private void processMineshaftLoot() {

      for (CorpseEntry corpseEntry : ((Iterable<CorpseEntry>)(MineshaftCorpseDetector.INSTANCE.getItems()))) {
         if (this.entries.contains(corpseEntry.getCorpseType()) && !corpseEntry.isLooted()) {
            MineshaftRunCounters mineshaftRunCounters = (MineshaftRunCounters)this.getMineshaftContext().getCorpseAttemptMap().get(corpseEntry.getGridCell());
            if (mineshaftRunCounters == null) {
               if (!corpseEntry.isKeyRefused()) {
                  continue;
               }

               mineshaftRunCounters = this.getMineshaftContext().getOrCreateCorpseAttempt(corpseEntry.getGridCell());
            }

            MineshaftRunCounters mineshaftRunCounters2 = mineshaftRunCounters;
            if (!mineshaftRunCounters2.isEnabled()) {
               String str;
               if (corpseEntry.isKeyRefused()) {
                  str = "the key was refused";
               } else if (mineshaftRunCounters2.getCount() >= 3) {
                  str = "3 walks failed";
               } else if (mineshaftRunCounters2.getSecondaryCount() >= 8) {
                  str = "8 returns to its cell";
               } else {
                  if (mineshaftRunCounters2.getAltCount() < 6) {
                     continue;
                  }

                  str = "6 cells tried";
               }

               String text2 = str;
               this.resolveMineshaft(corpseEntry.getGridCell(), text2);
            }
         }
      }
   }

   private MineshaftStepOutcome resolveMineshaft(ShaftPoint shaftPoint, String str) {
      this.getMineshaftContext().getOrCreateCorpseAttempt(shaftPoint).setEnabled(true);
      NebulaChatLogger.logText("Mineshaft", "Loot: gave up on the corpse at " + this.resolveText(shaftPoint) + ", " + str);
      if (Objects.equals(shaftPoint, this.entry)) {
         this.updateEntrySecondary();
      }

      return MineshaftStepOutcome.RUNNING;
   }

   private MineshaftStepOutcome resolveRunningExtra(ShaftPoint shaftPoint, String str) {
      MineshaftCorpseDetector.INSTANCE.handleMineshaft(shaftPoint, str);
      this.updateEntrySecondary();
      return MineshaftStepOutcome.RUNNING;
   }

   private void updateEntrySecondary() {
      this.updateNoLeapsSecondary();
      this.entry = null;
   }

   private void updateNoLeapsSecondary() {
      this.cancelWaitCondition();
      this.noLeaps.updateStatePrimary();
      if (this.secondaryEntry != null) {
         this.secondaryEntry.processTarget();
      }

      this.secondaryEntry = null;
      this.secondaryEnabled = false;
      this.secondaryTimestamp = null;
      this.timestamp = null;
      this.altEnabled = false;
      this.fallbackTimestamp = null;
   }

   private AABB resolveBounds(Vec3 vec) {
      return EntityTypes.ARMOR_STAND.getDimensions().makeBoundingBox(vec);
   }

   private String resolveText(ShaftPoint shaftPoint) {
      if (shaftPoint != null) {
         String str = BlockPos.containing(shaftPoint.getX(), shaftPoint.getY(), shaftPoint.getZ()).toShortString();
         if (str != null) {
            return str;
         }
      }

      return "?";
   }

   public static final void updateAltEnabled(MineshaftLootStep mineshaftLootStep) {
      mineshaftLootStep.altEnabled = true;
   }

   public static final Set resolveEntryAlt(MineshaftLootStep mineshaftLootStep, MineshaftRunState mineshaftRunState) {
      if (mineshaftLootStep.entry != null) {
         ShaftPoint entry2 = mineshaftLootStep.entry;
         MineshaftRunCounters mineshaftRunCounters = (MineshaftRunCounters)mineshaftRunState.getCorpseAttemptMap().get(entry2);
         if (mineshaftRunCounters != null) {
            return mineshaftRunCounters.getTrackedSet();
         }
      }

      return (Set)null;
   }

   public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public static final boolean canHandleArmorStand(ArmorStand armorStand, HitResult hitResult) {
      return (
            hitResult instanceof EntityHitResult
               ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
               : null
         )
         == armorStand;
   }

   public static final Unit resolveSecondaryTimestamp(MineshaftLootStep mineshaftLootStep, long longVal) {
      mineshaftLootStep.secondaryTimestamp = longVal;
      mineshaftLootStep.count = 0;
      return Unit.INSTANCE;
   }

   public static final class StateSnapshot {
      public static final int[] stateIndices;
      public static final int[] secondaryStateIndices;
      public static final int[] altStateIndices;

      static {
         int[] idxs = new int[MineshaftStopWalker.Outcome.values().length];

         try {
            idxs[MineshaftStopWalker.Outcome.WORKING.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[MineshaftStopWalker.Outcome.OUT.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[MineshaftStopWalker.Outcome.FAILED.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         stateIndices = idxs;
         idxs = new int[MineshaftNavigationHelper.Phase.values().length];

         try {
            idxs[MineshaftNavigationHelper.Phase.WALKING.ordinal()] = 1;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[MineshaftNavigationHelper.Phase.FAILED.ordinal()] = 2;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[MineshaftNavigationHelper.Phase.ARRIVED.ordinal()] = 3;
         } catch (NoSuchFieldError ex6) {
         }

         secondaryStateIndices = idxs;
         idxs = new int[MineshaftDrillHelper.WorkingOption.values().length];

         try {
            idxs[MineshaftDrillHelper.WorkingOption.WORKING.ordinal()] = 1;
         } catch (NoSuchFieldError ex7) {
         }

         try {
            idxs[MineshaftDrillHelper.WorkingOption.BROKEN.ordinal()] = 2;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[MineshaftDrillHelper.WorkingOption.CAPPED.ordinal()] = 3;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[MineshaftDrillHelper.WorkingOption.MISSED.ordinal()] = 4;
         } catch (NoSuchFieldError ex10) {
         }

         altStateIndices = idxs;
      }
   }



   public MineshaftLootStep(MineshaftRunState mineshaftRunState, java.util.Set set, boolean flag) {
      this(mineshaftRunState, set, flag, (kotlin.jvm.functions.Function0) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
