package zip.nebula.client.feature.mining.vein.solver;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.FastCancelException;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.grid.PathNode;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.ActiveBlockAimTarget;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.PlannedBlockBreak;
import zip.nebula.client.feature.mining.core.MiningAimEvaluator;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.core.MiningSessionController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.vein.route.MiningRoutePlan;

/** Extracted helper routines for {@link MiningVeinController}. */
final class MiningVeinTasks {
    private MiningVeinTasks() {}

    static void advanceMiningCycle(MiningVeinController self) {
      int countPrimary2 = self.countPrimary;
      self.countPrimary = countPrimary2 + 1;
      self.updateStateExtra();
      final kotlin.jvm.functions.Function1 captured1 = pos -> MiningVeinController.matchesMiningVeinControllerAlt(self, (BlockPos) pos);
      self.cacheMap.keySet().removeIf(((java.util.function.Predicate) arg -> MiningVeinController.matchesFunction(captured1, arg)));
      final kotlin.jvm.functions.Function1 captured2 = intVal -> MiningVeinController.matchesMiningVeinController(self, (java.lang.Integer) intVal);
      if (self.cacheMap.values().removeIf(((java.util.function.Predicate) arg -> MiningVeinController.matchesFunctionPrimary(captured2, arg)))) {
         self.enabledExtra = true;
      }

      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      if (!self.enabledSecondary) {
         boolean matched;
         if (self.vecFallback != null) {
            Vec3 vecFallback2 = self.vecFallback;
            matched = vecFallback2.distanceTo(vec2) > 8.0;
         } else {
            matched = false;
         }

         if (matched) {
            int idx = self.tickCounterPrimary++;
            idx = self.tickCounterSecondary++;
            self.activeJob = null;
            self.activeJobPrimary = null;
            self.contextSecondary = null;
            MiningVeinController.processMiningVeinController(self, null, 1, null);
         }
      }

      boolean enabledSecondary2 = self.enabledSecondary;
      self.vecFallback = !enabledSecondary2 ? vec2 : null;
      if (self.enabledSecondary) {
         if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            String str;
            String text;
            label185: {
               str = self.label;
               ActiveBlockAimTarget activeBlockTarget = self.getActiveBlockTarget();
               if (activeBlockTarget != null) {
                  BlockPos blockPos2 = activeBlockTarget.getBlockPos();
                  if (blockPos2 != null) {
                     text = blockPos2.toShortString();
                     if (text != null) {
                        break label185;
                     }
                  }
               }

               text = "where it was mining";
            }

            NebulaChatLogger.logText(str, "The trip to " + text + " ended without arriving, planning again");
            MiningVeinController.processMiningVeinController(self, null, 1, null);
         }
      } else {
         self.getMovementState().setStateValue(new WalkPathExecutor.Controls(self.enabledNext));
         if (self.activeJob != null && self.countPrimary - self.countSecondary > 40) {
            NebulaChatLogger.logText(self.label, "Planning this vein took over 2 s, planning again");
            int index = self.tickCounterPrimary++;
            self.activeJob = null;
         }

         if (self.activeJobPrimary != null && self.countPrimary - self.countFallback > 240) {
            NebulaChatLogger.logText(self.label, "Planning the next vein took over 12 s, planning again");
            int index2 = self.tickCounterSecondary++;
            self.activeJobPrimary = null;
         }

         BlockPos currentTargetBlock = self.getCurrentTargetBlock();
         if (currentTargetBlock != null) {
            BlockPos pos2 = currentTargetBlock;
            BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos2);
            if (!BlockMiningController.INSTANCE.isRunning()
               || !Objects.equals(BlockMiningController.INSTANCE.getBlockPos(), pos2)
               || !Objects.equals(blockStateOrCached.getBlock(), self.blockState != null ? self.blockState.getBlock() : null)) {
               self.blockPos = null;
            } else if (Objects.equals(blockStateOrCached, self.blockState) && !(Boolean)self.function.invoke(pos2, blockStateOrCached)) {
               NebulaChatLogger.logText(self.label, pos2.toShortString() + " is in another player's vein now, next block");
               BlockMiningController.INSTANCE.updateState();
               BlockMiningController.INSTANCE.stopTask();
               self.blockPos = null;
            }
         }

         Vec3 vecExtra2 = self.vecExtra;
         if (vecExtra2 != null) {
            self.resetStatePrimary();
            if (self.getQueuedTargets().isEmpty()) {
               self.vecExtra = null;
            } else {
               self.contextExtra = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new PositionAim(self.transformVec(vecExtra2)),
                  new AimSettings(((BlockMiningController.MiningSettings)self.functionFallback.invoke()).getRotationDurationModifier()),
                  false,
                  4,
                  null
               );
            }
         } else {
            self.updateStateSecondary();
            self.updateStateNext();
            PlannedBlockBreak nextPlannedBlock = self.getNextPlannedBlock();
            if (nextPlannedBlock != null) {
               PlannedBlockBreak plannedBlockBreak = nextPlannedBlock;
               if (!self.enabledAux && self.canHandleContext(plannedBlockBreak)) {
                  self.applyContextSecondary(plannedBlockBreak);
               }
            }

            self.resetStatePrimary();
            PlannedBlockBreak nextPlannedBlock2 = self.getNextPlannedBlock();
            if (nextPlannedBlock2 != null) {
               PlannedBlockBreak plannedBlockBreak2 = nextPlannedBlock2;
               if (self.getCurrentTargetBlock() == null) {
                  self.applyContextPrimary(plannedBlockBreak2);
               }
            }

            self.updateStateNext();
            if (self.activeJob == null
               && !self.enabledAlt
               && (self.enabledExtra || self.getNextPlannedBlock() == null || self.items.isEmpty() && self.contextFallback != self.getNextPlannedBlock())) {
               self.updateStateAux();
            }

            self.updateStatePrimary();
            if (self.enabledAlt) {
               if (self.getCurrentTargetBlock() == null) {
                  BlockMiningController.INSTANCE.updateState();
               }

               ActiveBlockAimTarget activeBlockTarget2 = self.getActiveBlockTarget();
               if (activeBlockTarget2 == null) {
                  if (self.activeJobPrimary == null && self.countPrimary >= self.countExtra) {
                     self.updateStateFallback();
                  }
               } else {
                  if (self.getCurrentTargetBlock() == null && self.getQueuedTargets().isEmpty()) {
                     self.applyContext(activeBlockTarget2);
                  }
               }
            }
         }
      }
   }

    static void resetStatePrimary(MiningVeinController self) {
      Pair pair2 = null;
      Object obj = null;
      if (!self.getQueuedTargets().isEmpty()) {
         Vec3 vec2 = MinecraftAccessor.getPlayer().position();
         Iterable indices = CollectionsKt.getIndices(CollectionsKt.take(self.getQueuedTargets(), 8));
         Iterable queuedTargets = self.getQueuedTargets();
         Iterator it = indices.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            int idx = ((IntIterator)it).nextInt();
            int index;
            if (!it.hasNext()) {
               index = idx;
            } else {
               int index2 = 0;
               double horizDist = vec2.subtract((Vec3)self.getQueuedTargets().get(idx)).horizontalDistance();

               do {
                  index2 = ((IntIterator)it).nextInt();
                  double horizDist2 = vec2.subtract((Vec3)self.getQueuedTargets().get(index2)).horizontalDistance();
                  if (Double.compare(horizDist, horizDist2) > 0) {
                     idx = index2;
                     horizDist = horizDist2;
                  }
               } while (it.hasNext());

               index = idx;
            }

            int index3 = index;
            self.itemsPrimary = CollectionsKt.drop(queuedTargets, index3);

            while (
               self.getQueuedTargets().size() > 1
                  && (
                     vec2.subtract((Vec3)self.getQueuedTargets().get(0)).horizontalDistance() < 0.45
                        || vec2.subtract((Vec3)self.getQueuedTargets().get(1)).horizontalDistance()
                           < ((Vec3)self.getQueuedTargets().get(0)).subtract((Vec3)self.getQueuedTargets().get(1)).horizontalDistance()
                  )
            ) {
               self.itemsPrimary = CollectionsKt.drop(self.getQueuedTargets(), 1);
            }

            double value = self.resolveDistanceForVec(vec2, self.getQueuedTargets());
            if (value < self.distance - 0.05) {
               self.distance = value;
               self.countAux = self.countPrimary;
            }

            if (self.countPrimary - self.countAux > 12) {
               String label2 = self.label;
               String str = self.blockPosPrimary != null ? self.blockPosPrimary.toShortString() : null;
               double value2 = NebulaRuntime.computeDistance(value, 1);
               String text = str;
               NebulaChatLogger.logText(label2, "The walk to " + text + " stalled " + value2 + " away, leaving that spot out for 15 s");
               if (self.blockPosPrimary != null) {
                  BlockPos blockPosPrimary2 = self.blockPosPrimary;
                  new BrokenBlockTracker().markBroken(blockPosPrimary2);
               }

               self.enabledExtra = true;
               self.updateState();
            } else {
               PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
               Vec3 position2 = MiningAimEvaluator.INSTANCE.transformPosition(position, self.enabledNext, false, 4, 0.7).getPosition();
               if (self.canHandleVecPrimary(position2)) {
                  self.resetStateSecondary();
               } else {
                  Vec3 vec3 = self.transformVecPrimary(vec2);
                  MiningAimEvaluator.VecHolder vecHolder = self.computeEntryComparator(position, vec3);
                  if (vecHolder == null) {
                     Object item = CollectionsKt.first(self.getQueuedTargets());
                     Vec3 vec4 = (Vec3)item;
                     Vec3 vec5 = (Vec3)(!Objects.equals(vec4, vec3) ? item : null);
                     if (vec5 != null) {
                        vec4 = vec5;
                        vecHolder = self.computeEntryComparator(position, vec4);
                     } else {
                        vecHolder = null;
                     }
                  }

                  MiningAimEvaluator.VecHolder vecHolder2;
                  label146: {
                     vecHolder2 = vecHolder;
                     self.entryComparator = vecHolder2;
                     if (vecHolder2 != null) {
                        MiningAimEvaluator.VecHolder vecHolder3 = self.countPrimary < vecHolder2.getCount() ? vecHolder2 : null;
                        if (vecHolder3 != null) {
                           MiningAimEvaluator.VecHolder vecHolder4 = vecHolder3;
                           pair2 = MiningAimEvaluator.INSTANCE.resolvePairForPosition(position, vecHolder4.getVec(), self.distancePrimary, vecHolder4.isEnabled());
                           break label146;
                        }
                     }

                     pair2 = null;
                  }

                  Pair pair3 = pair2;
                  if (pair3 != null) {
                     self.distancePrimary = ((Number)pair3.getSecond()).doubleValue();
                  }

                  WalkPathExecutor.Controls controls;
                  label180: {
                     obj = self.getMovementState();
                     if (pair3 != null) {
                        controls = (WalkPathExecutor.Controls)pair3.getFirst();
                        if (controls != null) {
                           break label180;
                        }
                     }

                     controls = new WalkPathExecutor.Controls(vecHolder2 != null ? vecHolder2.isEnabled() : self.enabledNext);
                  }

                  ((SlayerFootworkController)(obj)).setStateValue(controls);
                  Vec3 vec6 = (Vec3)CollectionsKt.last(self.getQueuedTargets());
                  if (vecHolder2 != null || Objects.equals(vec3, vec6)) {
                     if (vecHolder2 == null || Objects.equals(vecHolder2.getVec(), vec6) && self.countPrimary >= vecHolder2.getCount()) {
                        if (self.getCurrentTargetBlock() != null || self.getContext() == null) {
                           self.resetStateSecondary();
                        }
                     }
                  }
               }
            }
         }
      }
   }

    static void applyContext(MiningVeinController self, ActiveBlockAimTarget activeBlockAimTarget) {
      PlannedBlockBreak plannedBlockBreak = null;
      BlockPos blockPos2 = activeBlockAimTarget.getBlockPos();
      Iterable samplePoints = activeBlockAimTarget.getSamplePoints();
      boolean matched = false;
      int idx;
      if (samplePoints instanceof Collection && ((Collection)samplePoints).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : samplePoints) {
            BlockPos pos = (BlockPos)item;
            if (self.canHandleBlockPos(pos)) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      if (idx * 2 < activeBlockAimTarget.getSamplePoints().size()) {
         NebulaChatLogger.logText(self.label, "The vein at " + blockPos2.toShortString() + " is gone (most of its ore taken), planning again");
         MiningVeinController.processMiningVeinController(self, null, 1, null);
      } else {
         self.getMovementState().processTarget();
         self.cancelActiveRotation();
         BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
         BlockMiningController.INSTANCE.updateState();
         self.itemsSecondary = CollectionsKt.takeLast(
            CollectionsKt.plus(self.itemsSecondary, TuplesKt.to(MinecraftAccessor.getPlayer().position(), self.countPrimary)), 8
         );
         self.enabledSecondary = true;
         self.applyLabelPrimary("the trip to " + blockPos2.toShortString());
         Vec3 vec2 = activeBlockAimTarget.getFaceNormal().subtract(MinecraftAccessor.getPlayer().getEyePosition()).normalize();
         matched = activeBlockAimTarget.getSamplePoints().size() < 3;
         Vec3 vec3 = matched ? activeBlockAimTarget.getAimPoint().add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(Pose.STANDING), 0.0) : activeBlockAimTarget.getFaceNormal();
         Vec3 vec4 = vec3;
         List list = self.resolveItemsForVec(vec3, self.getDistancePrimary());
         Iterable samplePoints2 = activeBlockAimTarget.getSamplePoints();
         Collection list2 = new ArrayList();

         for (Object item2 : samplePoints2) {
            BlockPos pos2 = (BlockPos)item2;
            if (self.canHandleBlockPos(pos2)) {
               list2.add(item2);
            }
         }

         samplePoints2 = (List)list2;
         Iterator it = CollectionsKt.sortedWith(samplePoints2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable = WorldUtils.centerOf(cmpPos).subtract((vec3)).normalize().dot((vec2));
         cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos).subtract((vec3)).normalize().dot((vec2)));
      })).iterator();

         plannedBlockBreak = null;
         while (it.hasNext()) {
               BlockPos pos3 = (BlockPos)it.next();
               Vec3 vec5 = VeinMiningPlanner.findValidAimPointDefault(VeinMiningPlanner.INSTANCE, pos3, vec4, self.getDistancePrimary(), list, null, 16, null);
               PlannedBlockBreak plannedBlockBreak2;
               if (vec5 != null) {
                  Vec3 vec6 = vec5;
                  plannedBlockBreak2 = new PlannedBlockBreak(
                     pos3,
                     vec6,
                     matched,
                     blockPos2,
                     activeBlockAimTarget.getAimPoint(),
                     vec4,
                     VeinMiningPlanner.INSTANCE.packGridCell(activeBlockAimTarget.getAimPoint()),
                     VeinMiningPlanner.INSTANCE.packGridCell(activeBlockAimTarget.getAimPoint()),
                     CollectionsKt.emptyList(),
                     activeBlockAimTarget.getSamplePoints().size(),
                     false
                  );
               } else {
                  plannedBlockBreak2 = null;
               }

               PlannedBlockBreak plannedBlockBreak3 = plannedBlockBreak2;
               if (plannedBlockBreak3 == null) {
                  continue;
               }

               plannedBlockBreak = plannedBlockBreak3;
               break;
            }

         PlannedBlockBreak plannedBlockBreak4 = plannedBlockBreak;
         MiningVeinController miningVeinController = self;
         BlockPos pos4 = blockPos2;
         Vec3 vec7;
         if (plannedBlockBreak4 != null) {
            Vec3 vec8 = plannedBlockBreak4.getAimPoint()
               .add(WorldUtils.centerOf(plannedBlockBreak4.getBlockPos()).subtract(plannedBlockBreak4.getAimPoint()).normalize().scale(0.05));
            miningVeinController = self;
            pos4 = blockPos2;
            vec7 = vec8;
         } else {
            vec7 = null;
         }

         Vec3 vec9 = vec7;
         PathfindingEngine.SneakPolicy NEVER = PathfindingEngine.SneakPolicy.NEVER;
         Boolean matched2 = self.flag;
         PathRotationSettings rotationSettings = new PathRotationSettings(6.0, 0.0, 0.0, 0.0, 1.8, 0.0, true, 46, null);
         WalkSettings walkSettings = new WalkSettings(rotationSettings, NEVER, matched2);
         Runnable task = () -> MiningVeinController.processMiningVeinController(self, activeBlockAimTarget, plannedBlockBreak4);
         miningVeinController.applyBlockPos(
            pos4,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MiningVeinController.resolveTheTrip(self, activeBlockAimTarget, blockPos2, (java.lang.String) str)), 0.5, vec9, false, walkSettings)
         );
      }
   }

    static void updateStateAux(MiningVeinController self) {
      BlockPos pos2 = null;
      LocalPlayer player;
      ClientLevel level;
      PlannedBlockBreak plannedBlockBreak;
      BlockPos pos3;
      Block block;
      Vec3 vec2;
      label62: {
         player = MinecraftAccessor.getPlayer();
         level = MinecraftAccessor.getLevel();
         plannedBlockBreak = self.getNextPlannedBlock();
         pos3 = self.getCurrentTargetBlock();
         block = self.blockState != null ? self.blockState.getBlock() : null;
         if (plannedBlockBreak != null) {
            vec2 = plannedBlockBreak.getStandVec();
            if (vec2 != null) {
               break label62;
            }
         }

         vec2 = self.vecSecondary;
         if (self.vecSecondary == null) {
            vec2 = player.position();
         }
      }

      Vec3 vec3;
      double value;
      double value2;
      double value3;
      double value4;
      label56: {
         vec3 = vec2;
         value = (double)player.getEyeHeight(((BlockMiningController.MiningSettings)self.functionFallback.invoke()).isSneak() ? Pose.CROUCHING : Pose.STANDING);
         value2 = self.getDistancePrimary();
         value3 = self.getDistance();
         value4 = RangesKt.coerceAtLeast((double)player.getEyeHeight(Pose.STANDING) - value, 0.0);
         if (plannedBlockBreak != null) {
            pos2 = plannedBlockBreak.getBlockPos();
            if (pos2 != null) {
               break label56;
            }
         }

         pos2 = pos3;
      }

      label51: {
         if (pos2 != null) {
            vec2 = WorldUtils.centerOf(pos2);
            if (vec2 != null) {
               vec2 = vec2.subtract(vec3.add(0.0, value, 0.0));
               if (vec2 != null) {
                  vec2 = vec2.normalize();
                  if (vec2 != null) {
                     break label51;
                  }
               }
            }
         }

         vec2 = Rotation.COMPANION.getRotationSecondary().getPosition();
      }

      Vec3 vec4 = vec2;
      boolean enabledActive2 = self.enabledActive;
      Vec3 vecPrimary2 = self.vecPrimary;
      self.tickCounterPrimary++;
      int tickCounterPrimary2 = self.tickCounterPrimary;
      boolean enabledCached2 = self.enabledCached;
      boolean enabledNext2 = self.enabledNext;
      int tickCounter2 = self.tickCounter;
      double attributeValue = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
      BrokenBlockTracker brokenBlockTracker = new BrokenBlockTracker();
      HashSet set = CollectionsKt.toHashSet(self.cacheMap.keySet());
      if (pos3 != null) {
         set.add(pos3);
      }

      HashSet seenSet = self.getSeenSet();
      List list = self.resolveItemsForVec(vec3.add(0.0, value, 0.0), 10.0 + value2 + 1.0);
      final PlannedBlockBreak captured12 = plannedBlockBreak;
      Function2 block2 = (pos, blockState) -> MiningVeinController.matchesSeenSet(set, captured12, self, (BlockPos) pos, (BlockState) blockState);
      Function2 block3 = (pos, blockState) -> MiningVeinController.matchesContext(brokenBlockTracker, self, (BlockPos) pos, (BlockState) blockState);
      self.enabledExtra = false;
      self.contextFallback = plannedBlockBreak;
      self.countSecondary = self.countPrimary;
      self.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new MiningVeinVecTask(
            vec3, self, block3, value, value2, block2, value3, vec4, vecPrimary2, value4, enabledNext2, tickCounter2, attributeValue, seenSet, list, enabledCached2, enabledActive2, tickCounterPrimary2, level, pos3, block, null
         ));
   }
}
