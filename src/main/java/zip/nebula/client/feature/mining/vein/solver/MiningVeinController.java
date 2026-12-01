package zip.nebula.client.feature.mining.vein.solver;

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
public final class MiningVeinController implements MiningSessionController {
   public final String label;
   public final MacroTravelSettings macroTravel;
   public final Boolean flag;
   public final Function2 function;
   public final Function2 functionPrimary;
   public final Function1 functionSecondary;
   public final Function0 functionFallback;
   public final Function2 functionExtra;
   public final SlayerFootworkController footworkTookTheKeys;
   public BlockPos blockPos;
   public PlannedBlockBreak context;
   public List items;
   public List itemsPrimary;
   public ActiveBlockAimTarget contextPrimary;
   public Pair pair;
   public boolean enabled;
   public final HashMap cacheMap;
   public final Set itemSet;
   public Vec3 vec;
   public int count;
   public boolean enabledPrimary;
   public boolean enabledSecondary;
   public boolean enabledFallback;
   public MiningNavigationGrid contextSecondary;
   public Vec3 vecPrimary;
   public boolean enabledExtra;
   public boolean enabledAux;
   public Boolean flagPrimary;
   public BlockPos blockPosPrimary;
   public Vec3 vecSecondary;
   public Long elapsedMs;
   public boolean enabledNext;
   public int tickCounter;
   public PlannedBlockBreak contextFallback;
   public Vec3 vecFallback;
   public boolean enabledAlt;
   public boolean enabledActive;
   public Job activeJob;
   public Job activeJobPrimary;
   public int tickCounterPrimary;
   public int tickCounterSecondary;
   public int countPrimary;
   public int countSecondary;
   public int countFallback;
   public int countExtra;
   public int tickCounterFallback;
   public int countAux;
   public double distance;
   public RotationHandle contextExtra;
   public BlockPos blockPosSecondary;
   public BlockState blockState;
   public Pair pairPrimary;
   public List itemsSecondary;
   public boolean enabledCached;
   public Vec3 vecExtra;
   public MiningAimEvaluator.VecHolder entryComparator;
   public double distancePrimary;
   public final KeySetView keySetView;
   public final HashMap cacheMapPrimary;
   public final com.github.benmanes.caffeine.cache.Cache cache;
   public static final int COUNT = 8;
   public static final long TIMESTAMP = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);
   public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(400, DurationUnit.MILLISECONDS);
   public static final long TIMESTAMP_SECONDARY = DurationKt.toDuration(800, DurationUnit.MILLISECONDS);

   public static final void processMiningVeinController(MiningVeinController miningVeinController, Pair pair2) {
      miningVeinController.pair = pair2;
   }

   void updateState() {
      this.resetStateSecondary();
      this.resetState();
      this.items = CollectionsKt.emptyList();
      this.elapsedMs = null;
      this.contextFallback = null;
      this.vecExtra = null;
   }

   void applyContext(ActiveBlockAimTarget activeBlockAimTarget) {
        MiningVeinTasks.applyContext(this, activeBlockAimTarget);
    }

   boolean canHandleContext(PlannedBlockBreak plannedBlockBreak, Vec3 vec2, boolean flag2) {
      Vec3 vec3 = vec2.add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(flag2 ? Pose.CROUCHING : Pose.STANDING), 0.0);
      return Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            plannedBlockBreak.getBlockPos(),
            this.getDistancePrimary(),
            vec3,
            false,
            false,
            false,
            false,
            false,
            !((BlockMiningController.MiningSettings)this.functionFallback.invoke()).isClosestRotation(),
            false,
            null,
            1784,
            null
         )
         != null;
   }

   @Override
   public void advanceMiningCycle() {
        MiningVeinTasks.advanceMiningCycle(this);
    }

   void resetState() {
      this.context = null;
      this.enabledAux = false;
      this.flagPrimary = null;
      this.tickCounterFallback = 0;
   }

   void updateStatePrimary() {
      PlannedBlockBreak nextPlannedBlock = this.getNextPlannedBlock();
      if (nextPlannedBlock != null) {
         PlannedBlockBreak plannedBlockBreak = nextPlannedBlock;
         nextPlannedBlock = this.getCurrentTargetBlock() == null ? plannedBlockBreak : null;
      } else {
         nextPlannedBlock = null;
      }

      PlannedBlockBreak plannedBlockBreak2 = nextPlannedBlock;
      if (plannedBlockBreak2 == null) {
         this.cancelActiveRotation();
      } else if (!Objects.equals(plannedBlockBreak2.getBlockPos(), this.blockPosSecondary)) {
         AimSettings aimSettings = new AimSettings(((BlockMiningController.MiningSettings)this.functionFallback.invoke()).getRotationDurationModifier());
         if (Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION, plannedBlockBreak2.getBlockPos(), 10.0, null, false, false, false, false, false, false, false, null, 2044, null
            )
            == null) {
            this.contextExtra = RotationController.invokeWithDefaults(
               RotationController.INSTANCE, new PositionAim(this.transformVec(plannedBlockBreak2.getAimPoint())), aimSettings, false, 4, null
            );
         } else {
            this.contextExtra = RotationController.invokeWithDefaults(
               RotationController.INSTANCE, new BlockAim(plannedBlockBreak2.getBlockPos(), plannedBlockBreak2.getAimPoint(), 10.0), aimSettings, false, 4, null
            );
            this.blockPosSecondary = plannedBlockBreak2.getBlockPos();
         }
      }
   }

   public static final void processMiningVeinControllerAlt(MiningVeinController miningVeinController, Vec3 vec2) {
      miningVeinController.vecPrimary = vec2;
   }

   public static final String computeLabel(MiningVeinController miningVeinController) {
      return miningVeinController.label;
   }

   public static final void processMiningVeinControllerExtra(MiningVeinController miningVeinController, boolean flag2) {
      miningVeinController.enabled = flag2;
   }

   @Override
   public boolean hasClearLineOfSight(Vec3 vec2, Vec3 vec3) {
      if (this.contextSecondary != null) {
         MiningNavigationGrid contextSecondary2 = this.contextSecondary;
         List list = VeinMiningPlanner.INSTANCE
            .findPathFromPosition(contextSecondary2, MinecraftAccessor.getPlayer().position(), VeinMiningPlanner.INSTANCE.packGridCell(vec2));
         if (list != null) {
            List list2 = list;
            this.updateState();
            this.cancelActiveRotation();
            this.pair = null;
            this.enabledExtra = true;
            this.vecExtra = vec3;
            this.itemsPrimary = list2;
            this.applyLabel("to throw the Pickobulus");
            this.countAux = this.countPrimary;
            this.distance = Double.MAX_VALUE;
            return true;
         }
      }

      return false;
   }

   List resolveItemsForContext(PlannedBlockBreak plannedBlockBreak) {
      List list;
      if (this.elapsedMs != null && plannedBlockBreak.getCreatedAtMs() == this.elapsedMs) {
         Collection candidatePoints = plannedBlockBreak.getCandidatePoints();
         Object obj;
         if (candidatePoints.isEmpty()) {
            obj = CollectionsKt.listOf(plannedBlockBreak.getStandVec());
         } else {
            obj = candidatePoints;
         }

         list = (List)obj;
      } else if (this.contextSecondary != null) {
         MiningNavigationGrid contextSecondary2 = this.contextSecondary;
         Vec3 vecSecondary2 = this.vecSecondary;
         if (this.vecSecondary == null) {
            vecSecondary2 = MinecraftAccessor.getPlayer().position();
         }

         list = VeinMiningPlanner.INSTANCE.findPathFromPosition(contextSecondary2, vecSecondary2, plannedBlockBreak.getEstimatedTicks());
      } else {
         list = null;
      }

      return list;
   }

   @Override
   public boolean isActivelyMining() {
      return this.enabledSecondary || !this.getQueuedTargets().isEmpty();
   }

   double getDistance() {
      return (double)MiningStatsFetcher.INSTANCE.getCountSecondary() / 100.0;
   }

   boolean canHandleBlockPos(BlockPos pos, Vec3 vec2) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      if (eyePosition.distanceTo(vec2) > this.getDistancePrimary()) {
         return false;
      } else {
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            eyePosition,
            Rotation.COMPANION.resolveRotationSecondary(vec2, eyePosition),
            this.getDistancePrimary(),
            false,
            false,
            false,
            false,
            null,
            248,
            null
         );
         return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
      }
   }

   public static final ActiveBlockAimTarget resolveContextForVec(
      Vec3 vec2, Vec3 vec3, double doubleVal, double doubleVal2, double doubleVal3, Set set, Function2 block, Function2 block2, List list, Function1 callback, Function1 callback2
   ) {
      return MiningVeinSiteEvaluator.INSTANCE
         .findBestStandSiteInRadius(
            vec2, vec3, doubleVal, 32.0, doubleVal2, doubleVal3, set, block, block2, list, (Function1)callback.invoke(KotlinStdlib.durationBox(TIMESTAMP)), callback2
         );
   }

   public static final void processMiningVeinControllerSecondary(MiningVeinController miningVeinController, int idx) {
      miningVeinController.countExtra = idx;
   }

   public static final Function1 computeFunction(MiningVeinController miningVeinController) {
      return miningVeinController.functionSecondary;
   }

   public static final void processMiningVeinControllerPrimary(MiningVeinController miningVeinController, boolean flag2) {
      miningVeinController.enabledPrimary = flag2;
   }

   public static final void processMiningVeinControllerPrimaryAlt(MiningVeinController miningVeinController, Pair pair2) {
      miningVeinController.pairPrimary = pair2;
   }

   @Override
   public void setPaused(boolean enabledCached2) {
      if (enabledCached2 && !this.enabledCached) {
         this.enabledExtra = true;
         this.enabled = false;
         this.pair = null;
      }

      this.enabledCached = enabledCached2;
   }

   public static final AABB transformBounds(AABB bounds, AABB bounds2) {
      return bounds2.setMinY(Math.min(bounds.minY, bounds2.minY)).setMaxY(Math.max(bounds.maxY, bounds2.maxY));
   }

   MiningAimEvaluator.VecHolder computeEntryComparator(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec2) {
      if (!Objects.equals(vec2, CollectionsKt.last(this.getQueuedTargets()))) {
         return MiningAimEvaluator.INSTANCE.resolveVecHolderForPosition(playerPhysicsSimulator, vec2, false, this.enabledNext, null, this.countPrimary, this.distancePrimary, 0.45, 0.3, 0.7, 4);
      } else {
         MiningAimEvaluator.VecHolder vecHolder;
         label77: {
            if (this.entryComparator != null) {
               MiningAimEvaluator.VecHolder entryComparator2 = this.entryComparator;
               vecHolder = Objects.equals(entryComparator2.getVec(), vec2) ? entryComparator2 : null;
               if (vecHolder != null) {
                  MiningAimEvaluator.VecHolder vecHolder2 = vecHolder;
                  vecHolder = MiningAimEvaluator.INSTANCE
                     .resolveVecHolderForPosition(playerPhysicsSimulator, vec2, true, vecHolder2.isEnabled(), vecHolder2.getCount(), this.countPrimary, this.distancePrimary, 0.45, 0.3, 0.7, 4);
                  break label77;
               }
            }

            vecHolder = null;
         }

         MiningAimEvaluator.VecHolder vecHolder3 = vecHolder;
         if (vecHolder3 != null && vecHolder3.getDistance() <= 0.3) {
            return vecHolder3;
         } else {
            MiningAimEvaluator.VecHolder vecHolder4 = MiningAimEvaluator.INSTANCE
               .resolveVecHolderForPosition(playerPhysicsSimulator, vec2, true, this.enabledNext, null, this.countPrimary, this.distancePrimary, 0.45, 0.3, 0.7, 4);
            if (!this.enabledNext && (vecHolder4 == null || !(vecHolder4.getDistance() <= 0.3) && vecHolder4.getCount() <= this.countPrimary)) {
               vecHolder = MiningAimEvaluator.INSTANCE.resolveVecHolderForPosition(playerPhysicsSimulator, vec2, true, true, null, this.countPrimary, this.distancePrimary, 0.45, 0.3, 0.7, 4);
               if (vecHolder != null) {
                  MiningAimEvaluator.VecHolder vecHolder5 = vecHolder;
                  vecHolder = vecHolder4 == null || MiningAimEvaluator.INSTANCE.canHandleVecHolder(vecHolder5, vecHolder4, 0.3) ? vecHolder5 : null;
                  if (vecHolder != null) {
                     return vecHolder;
                  }
               }

               return vecHolder4;
            } else {
               return vecHolder4;
            }
         }
      }
   }

   @Override
   public BlockPos getCurrentTargetBlock() {
      return this.blockPos;
   }

   Vec3 transformVec(Vec3 vec2) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      double value = eyePosition.y - MinecraftAccessor.getPlayer().getY();
      Vec3 vec3 = eyePosition;
      double value2 = 4.0;
      Iterable queuedTargets = this.getQueuedTargets();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(queuedTargets, 10));

      for (Object item : queuedTargets) {
         Vec3 vec4 = (Vec3)item;
         list.add(vec4.add(0.0, value, 0.0));
      }

      for (Vec3 vec5 : ((Iterable<Vec3>)(CollectionsKt.plus((List)list, vec2)))) {
         double distance2 = vec3.distanceTo(vec5);
         if (distance2 >= value2) {
            return vec3.add(vec5.subtract(vec3).scale(value2 / distance2));
         }

         value2 -= distance2;
         vec3 = vec5;
      }

      return vec3;
   }

   public static final int computeCount(MiningVeinController miningVeinController) {
      return miningVeinController.tickCounterSecondary;
   }

   public static final void processMiningVeinControllerSecondaryAlt(MiningVeinController miningVeinController, boolean flag2) {
      miningVeinController.enabledFallback = flag2;
   }

   public static final void processEnabled(boolean flag2, MiningVeinController miningVeinController, BlockPos pos) {
      if (flag2) {
         miningVeinController.cacheMap.put(pos, miningVeinController.countPrimary);
      }

      if (Objects.equals(miningVeinController.getCurrentTargetBlock(), pos)) {
         miningVeinController.blockPos = null;
      }
   }

   @Override
   public ActiveBlockAimTarget getActiveBlockTarget() {
      return this.contextPrimary;
   }

   @Override
   public boolean isAimedAtTarget(Rotation rotation) {
      return false;
   }

   public static final void processMiningVeinControllerEntry(MiningVeinController miningVeinController, Job job) {
      miningVeinController.activeJobPrimary = job;
   }

   @Override
   public PlannedBlockBreak getNextPlannedBlock() {
      return this.context;
   }

   public static final boolean matchesSeenSet(
      HashSet set, PlannedBlockBreak plannedBlockBreak, MiningVeinController miningVeinController, BlockPos pos, BlockState blockState2
   ) {
      return !set.contains(pos)
         && !Objects.equals(pos, plannedBlockBreak != null ? plannedBlockBreak.getBlockPos() : null)
         && (Boolean)miningVeinController.function.invoke(pos, blockState2)
         && miningVeinController.cache.getIfPresent(pos) == null;
   }

   void resetStatePrimary() {
        MiningVeinTasks.resetStatePrimary(this);
    }

   public static final ActiveBlockAimTarget resolveContextForVecPrimary(
      Vec3 vec2, Vec3 vec3, double doubleVal, double doubleVal2, double doubleVal3, Set set, Function2 block, Function2 block2, List list, Function1 callback, Function1 callback2
   ) {
      return MiningVeinSiteEvaluator.INSTANCE
         .findBestStandSiteInRadius(
            vec2, vec3, doubleVal, 128.0, doubleVal2, doubleVal3, set, block, block2, list, (Function1)callback.invoke(KotlinStdlib.durationBox(TIMESTAMP_SECONDARY)), callback2
         );
   }

   public static final void processMiningVeinControllerItem(MiningVeinController miningVeinController, List list) {
      miningVeinController.items = list;
   }

   void updateStateSecondary() {
      if (this.pairPrimary != null) {
         Pair pairPrimary2 = this.pairPrimary;
         Pair pair2 = !Objects.equals(pairPrimary2.getFirst(), this.getCurrentTargetBlock()) ? pairPrimary2 : null;
         if (pair2 != null) {
            Pair pair3 = pair2;
            BlockPos pos = (BlockPos)pair3.component1();
            Block block = (Block)pair3.component2();
            this.pairPrimary = null;
            if (!this.cacheMap.containsKey(pos) && Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), block)) {
               this.enabledExtra = true;
               this.updateState();
            }
         }
      }

      Iterable items2 = this.items;
      Collection list = new ArrayList();

      for (Object item : items2) {
         PlannedBlockBreak plannedBlockBreak = (PlannedBlockBreak)item;
         if (this.canHandleBlockPos(plannedBlockBreak.getBlockPos())) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      if (list2.size() != this.items.size()) {
         this.enabledExtra = true;
      }

      this.items = list2;
      PlannedBlockBreak nextPlannedBlock = this.getNextPlannedBlock();
      if (nextPlannedBlock != null) {
         PlannedBlockBreak plannedBlockBreak2 = nextPlannedBlock;
         if (!this.canHandleBlockPos(plannedBlockBreak2.getBlockPos())) {
            this.enabledExtra = true;
            if (this.enabledAux) {
               this.updateState();
            } else {
               this.resetState();
            }
         }
      }
   }

   public static final ActiveBlockAimTarget resolveContextForVecSecondary(
      Vec3 vec2, Vec3 vec3, double doubleVal, double doubleVal2, double doubleVal3, Set set, Function2 block, Function2 block2, List list, Function1 callback, Function1 callback2
   ) {
      return MiningVeinSiteEvaluator.INSTANCE
         .findBestStandSiteInRadius(
            vec2, vec3, doubleVal, 64.0, doubleVal2, doubleVal3, set, block, block2, list, (Function1)callback.invoke(KotlinStdlib.durationBox(TIMESTAMP)), callback2
         );
   }

   public final boolean isEnabledPrimary() {
      return this.enabledPrimary;
   }

   boolean canHandleBlockPos(BlockPos pos) {
      return (Boolean)this.function.invoke(pos, WorldUtils.getBlockStateOrCached(pos))
         && this.cache.getIfPresent(pos) == null
         && !this.cacheMap.containsKey(pos);
   }

   @Override
   public void blacklistBrokenBlocks(VeinBreakBatch veinBreakBatch) {
      for (BlockPos pos : ((Iterable<BlockPos>)(veinBreakBatch.getBrokenPositions()))) {
         this.cacheMap.put(pos, this.countPrimary);
      }

      this.enabledExtra = true;
   }

   public static final void processMiningVeinControllerData(MiningVeinController miningVeinController, BlockPos pos) {
      NebulaChatLogger.logText(miningVeinController.label, pos.toShortString() + " failed, skipping it for 30 s");
      miningVeinController.cache.put(pos, Unit.INSTANCE);
      if (Objects.equals(miningVeinController.getCurrentTargetBlock(), pos)) {
         miningVeinController.blockPos = null;
      }
   }

   HashSet getSeenSet() {
      Iterable iterable = SetsKt.plus(this.cacheMap.keySet(), CollectionsKt.listOfNotNull(this.getCurrentTargetBlock()));
      Collection set = new HashSet();

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         if (!MiningVeinSiteEvaluator.INSTANCE.isStandableOre(WorldUtils.getBlockStateOrCached(pos))) {
            set.add(item);
         }
      }

      return (HashSet)set;
   }

   List resolveItemsForVec(Vec3 vec2, double doubleVal) {
      AABB bounds = new AABB(vec2, vec2).inflate(doubleVal);
      Iterable values = this.cacheMapPrimary.values();
      Collection list = new ArrayList();

      for (Object item : values) {
         AABB bounds2 = (AABB)item;
         if (bounds2.intersects(bounds)) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public static final Function1 computeFunction(MiningVeinController miningVeinController, Vec3 vec2, boolean flag2, BrokenBlockTracker brokenBlockTracker, Duration duration) {
      return ((kotlin.jvm.functions.Function1) pos -> MiningVeinController.computeScore(miningVeinController, vec2, duration, flag2, brokenBlockTracker, (BlockPos) pos));
   }

   public static final Unit onMiningVeinController(MiningVeinController miningVeinController, BlockPos pos, String str) {
      NebulaChatLogger.logText(miningVeinController.label, "The way back to " + pos.toShortString() + " failed (" + str + "), looking for a vein from here");
      processMiningVeinController(miningVeinController, null, 1, null);
      return Unit.INSTANCE;
   }

   void applyBlockPos(BlockPos pos, PathfindingEngine.Settings settings) {
      if (this.macroTravel == null) {
         PathfindingEngine.handlePathfindingEngine(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), null, settings, 2, null);
      } else {
         PathfindingEngine.INSTANCE.handlePathOptions(SpatialTargetFactory.fromBlockPos(pos), this.macroTravel, settings);
      }
   }

   public static final Function2 computeFunctionPrimary(MiningVeinController miningVeinController) {
      return miningVeinController.function;
   }

   public static final void processMiningVeinControllerPrimaryExtra(MiningVeinController miningVeinController, int idx) {
      miningVeinController.count = idx;
   }

   Vec3 transformVecPrimary(Vec3 vec2) {
      int idx = 0;
      int index = 1;

      for (int i = this.getQueuedTargets().size(); index < i; idx = index++) {
         Iterable iterable = RangesKt.until(0, index);
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            label52: {
               Iterator it = iterable.iterator();

               while (it.hasNext()) {
                  int index2 = ((IntIterator)it).nextInt();
                  if (MiningAimEvaluator.INSTANCE.resolveDistanceForVec(vec2, (Vec3)this.getQueuedTargets().get(index), (Vec3)this.getQueuedTargets().get(index2)) > 0.45) {
                     matched = true;
                     break label52;
                  }
               }

               matched = false;
            }
         }

         if (matched) {
            break;
         }
      }

      return (Vec3)this.getQueuedTargets().get(idx);
   }

   void resetStateSecondary() {
      this.entryComparator = null;
      this.distancePrimary = 0.0;
      this.itemsPrimary = CollectionsKt.emptyList();
      this.blockPosPrimary = null;
      this.vecSecondary = null;
   }

   void applyEnabled(boolean flag2, String str) {
      boolean matched = flag2 && ((BlockMiningController.MiningSettings)this.functionFallback.invoke()).isSneak();
      if (matched != this.enabledNext) {
         this.enabledNext = matched;
         NebulaChatLogger.logText(this.label, (matched ? "Crouches" : "Stands up") + " for " + str);
      }
   }

   @Override
   public void cancelActiveRotation() {
      if (this.contextExtra != null) {
         this.contextExtra.processTarget();
      }

      this.contextExtra = null;
      this.blockPosSecondary = null;
   }

   void applyContextAlt(PlannedBlockBreak plannedBlockBreak) {
      this.enabledSecondary = false;
      this.contextPrimary = null;
      this.enabledAlt = false;
      this.vecFallback = null;
      this.vecPrimary = null;
      this.updateState();
      if (plannedBlockBreak != null && this.canHandleBlockPos(plannedBlockBreak.getBlockPos())) {
         this.context = plannedBlockBreak;
         this.enabledAux = true;
         this.enabledExtra = true;
         this.itemsPrimary = this.canHandleBlockPos(plannedBlockBreak.getBlockPos(), plannedBlockBreak.getAimPoint()) ? CollectionsKt.emptyList() : CollectionsKt.listOf(plannedBlockBreak.getStandVec());
         this.blockPosPrimary = plannedBlockBreak.getStandBlockPos();
         this.vecSecondary = plannedBlockBreak.getStandVec();
         this.elapsedMs = plannedBlockBreak.getEstimatedTicks();
         this.countAux = this.countPrimary;
         this.distance = Double.MAX_VALUE;
      }
   }

   @Override
   public Pair getPendingRecoveryPair() {
      return this.pair;
   }

   boolean canHandleVec(Vec3 vec2) {
      if (this.cacheMap.isEmpty()) {
         return false;
      } else {
         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            eyePosition,
            Rotation.COMPANION.resolveRotationSecondary(vec2, eyePosition),
            this.getDistancePrimary(),
            false,
            false,
            false,
            false,
            null,
            248,
            null
         );
         return blockHitResult.getType() == HitResult.Type.BLOCK && this.cacheMap.containsKey(blockHitResult.getBlockPos());
      }
   }

   public static final int computeCountPrimary(MiningVeinController miningVeinController) {
      return miningVeinController.tickCounterPrimary;
   }

   public static final boolean matchesBlockPos(BlockPos pos, BlockState blockState2) {
      return false;
   }

   void applyContextPrimary(PlannedBlockBreak plannedBlockBreak) {
      BlockPos blockPos2 = plannedBlockBreak.getBlockPos();
      boolean matched = (Boolean)this.functionExtra.invoke(blockPos2, WorldUtils.getBlockStateOrCached(blockPos2));
      if (this.getQueuedTargets().isEmpty() || matched) {
         if (!matched) {
            this.applyEnabled(
               !plannedBlockBreak.isRequiresMovement(),
               plannedBlockBreak.isPreAimEligible()
                  ? blockPos2.toShortString() + ", seen only " + (plannedBlockBreak.isRequiresMovement() ? "standing" : "crouched") + " in a stay of " + plannedBlockBreak.getPriorityRank() + " picks"
                  : "a stay of " + plannedBlockBreak.getPriorityRank() + " picks, from the dig of " + blockPos2.toShortString()
            );
            if (MinecraftAccessor.getPlayer().isCrouching() != this.enabledNext) {
               return;
            }

            int idx = this.tickCounter++;
         }

         Vec3 aimPoint = plannedBlockBreak.getAimPoint();
         Vec3 vec2 = this.canHandleBlockPos(blockPos2, aimPoint) ? aimPoint : null;
         if (vec2 == null) {
            if (!this.getQueuedTargets().isEmpty() || this.canHandleVec(plannedBlockBreak.getAimPoint())) {
               return;
            }

            if (Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION,
                  blockPos2,
                  this.getDistancePrimary(),
                  null,
                  false,
                  false,
                  false,
                  false,
                  false,
                  !((BlockMiningController.MiningSettings)this.functionFallback.invoke()).isClosestRotation(),
                  false,
                  null,
                  1788,
                  null
               )
               == null) {
               this.tickCounterFallback++;
               if (this.tickCounterFallback <= 6) {
                  return;
               }

               NebulaChatLogger.logText(this.label, blockPos2.toShortString() + " is not in reach from its spot, skipping it for 30 s");
               this.cache.put(blockPos2, Unit.INSTANCE);
               this.enabledExtra = true;
               this.resetState();
               return;
            }
         }

         this.contextExtra = null;
         this.blockPosSecondary = null;
         this.blockPos = blockPos2;
         this.blockState = WorldUtils.getBlockStateOrCached(blockPos2);
         this.resetState();
         if (!MiningVeinSiteEvaluator.INSTANCE.isStandableOre(this.blockState)) {
            this.enabledExtra = true;
         }

         BlockMiningController.MiningSettings miningSettings = (BlockMiningController.MiningSettings)this.functionFallback.invoke();
         double distancePrimary2 = this.getDistancePrimary();
         boolean enabledNext2 = this.enabledNext;
         Runnable task = () -> MiningVeinController.processEnabled(matched, this, blockPos2);
         Runnable task2 = () -> MiningVeinController.processMiningVeinControllerData(this, blockPos2);
         BlockMiningController.INSTANCE.applyBlockPos(
            blockPos2,
            BlockMiningController.MiningSettings.copyWithDefaults(
               miningSettings, matched, distancePrimary2, false, enabledNext2, false, 0.0F, false, false, 0.0, task, task2, false, vec2, null, 10740, null
            )
         );
      }
   }

   @Override
   public SlayerFootworkController getMovementState() {
      return this.footworkTookTheKeys;
   }

   public static final Boolean computeFlag(MiningVeinController miningVeinController) {
      return miningVeinController.flag;
   }

   @Override
   public List getPlannedBlockPositions() {
      BlockPos[] posArr = new BlockPos[]{this.getCurrentTargetBlock(), null};
      PlannedBlockBreak nextPlannedBlock = this.getNextPlannedBlock();
      posArr[1] = nextPlannedBlock != null ? nextPlannedBlock.getBlockPos() : null;
      Collection collection = CollectionsKt.listOfNotNull(posArr);
      Iterable items2 = this.items;
      Collection collection2 = collection;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

      for (Object item : items2) {
         PlannedBlockBreak plannedBlockBreak = (PlannedBlockBreak)item;
         list.add(plannedBlockBreak.getBlockPos());
      }

      return CollectionsKt.plus(collection2, (List)list);
   }

   public static final MiningNavigationGrid computeContext(MiningVeinController miningVeinController) {
      return miningVeinController.contextSecondary;
   }

   public static final AABB resolveBoundsForFunction(Function2 block, Object obj, Object obj2) {
      return (AABB)block.invoke(obj, obj2);
   }

   Vec3 getVec() {
      Vec3 vecSecondary2 = this.vecSecondary;
      Vec3 vec2 = !this.getQueuedTargets().isEmpty() ? vecSecondary2 : null;
      if (vec2 == null) {
         vec2 = MinecraftAccessor.getPlayer().position();
      }

      return vec2;
   }

   public static final boolean matchesMiningVeinController(MiningVeinController miningVeinController, Integer intVal) {
      return miningVeinController.countPrimary - intVal > 20;
   }

   public static final ActiveBlockAimTarget resolveContextForVecFallback(
      Vec3 vec2, Vec3 vec3, double doubleVal, double doubleVal2, double doubleVal3, Set set, Function2 block, Function2 block2, List list, Function1 callback, Function1 callback2
   ) {
      return MiningVeinSiteEvaluator.INSTANCE
         .findBestDenseClusterSite(
            vec2, vec3, doubleVal, 128.0, doubleVal2, doubleVal3, set, block, block2, list, (Function1)callback.invoke(KotlinStdlib.durationBox(TIMESTAMP_PRIMARY)), callback2
         );
   }

   void applyLabel(String str) {
      double value = this.resolveDistanceForVec(MinecraftAccessor.getPlayer().position(), this.getQueuedTargets());
      if (value > 2.0) {
         double value2 = NebulaRuntime.computeDistance(value, 1);
         this.applyLabelPrimary("a walk of " + value2 + " blocks really walked " + str);
      }
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public final int getCount() {
      return this.count;
   }

   public final Set getItemSet() {
      return this.itemSet;
   }

   List resolveItemsForContext(PlannedBlockBreak plannedBlockBreak, Vec3 vec2, List list) {
      double eyeHeight = (double)MinecraftAccessor.getPlayer()
         .getEyeHeight(((BlockMiningController.MiningSettings)this.functionFallback.invoke()).isSneak() && !plannedBlockBreak.isRequiresMovement() ? Pose.CROUCHING : Pose.STANDING);
      HashSet seenSet = this.getSeenSet();
      List list2 = this.resolveItemsForVec(vec2, 10.0 + this.getDistancePrimary());
      List list3 = CollectionsKt.plus(CollectionsKt.listOf(vec2), list);
      int idx = 0;
      Iterator it = list3.iterator();

      int index;
      index = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         Vec3 vec3 = (Vec3)obj;
         if (VeinMiningPlanner.INSTANCE.findValidAimPoint(plannedBlockBreak.getBlockPos(), vec3.add(0.0, eyeHeight, 0.0), this.getDistancePrimary(), list2, seenSet) != null) {
            index = idx;
            break;
         }

         idx++;
      }

      int index2 = index;
      return index2 < 0 ? list : CollectionsKt.take(list, index2);
   }

   public static final boolean matchesMiningVeinControllerAlt(MiningVeinController miningVeinController, BlockPos pos) {
      return !(Boolean)miningVeinController.function.invoke(pos, WorldUtils.getBlockStateOrCached(pos));
   }

   public static final void processMiningVeinControllerFallback(MiningVeinController miningVeinController, boolean flag2) {
      miningVeinController.enabledActive = flag2;
   }

   void applyContextSecondary(PlannedBlockBreak plannedBlockBreak) {
      this.enabledAux = true;
      this.tickCounterFallback = 0;
      List list = this.resolveItemsForContext(plannedBlockBreak);
      if (list == null) {
         NebulaChatLogger.logText(
            this.label,
            "No sneak path to the spot at "
               + plannedBlockBreak.getStandBlockPos().toShortString()
               + ", skipping "
               + plannedBlockBreak.getBlockPos().toShortString()
               + " for 30 s and planning again from here"
         );
         this.cache.put(plannedBlockBreak.getBlockPos(), Unit.INSTANCE);
         this.enabledExtra = true;
         this.updateState();
      } else {
         Vec3 vec2 = this.getVec();
         List list2 = this.resolveItemsForContext(plannedBlockBreak, vec2, list);
         boolean matched = list2.size() == list.size();
         if (!list2.isEmpty()) {
            Vec3 vec3 = (Vec3)CollectionsKt.last(list2);
            this.itemsPrimary = CollectionsKt.plus(this.getQueuedTargets(), list2);
            this.blockPosPrimary = matched ? plannedBlockBreak.getStandBlockPos() : BlockPos.containing(vec3.x, vec3.y - 0.01, vec3.z);
            this.vecSecondary = vec3;
            Long estimatedTicks = plannedBlockBreak.getEstimatedTicks();
            long val = estimatedTicks.longValue();
            this.elapsedMs = matched ? estimatedTicks : null;
            this.applyLabel("to " + this.blockPosPrimary.toShortString());
            this.countAux = this.countPrimary;
            this.distance = Double.MAX_VALUE;
         }
      }
   }

   public static final boolean matchesFunction(Function2 block, BlockPos pos, BlockState blockState2) {
      return (Boolean)block.invoke(pos, blockState2) && MiningVeinSiteEvaluator.INSTANCE.getBlockWeight(pos) == 1.0;
   }

   Double resolveScoreForVec(Vec3 vec2, BlockPos pos, long longVal, boolean flag2) {
      Pair pair2 = PathGeometryHelper.INSTANCE.snapToWalkableSurface(SpatialTargetFactory.fromBlockPos(pos).getTargetPosition());
      Vec3 vec3 = (Vec3)pair2.component1();
      Vec3 vec4 = (Vec3)pair2.component2();
      Vec3 first = (Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec2).getFirst();
      PathResult pathResult = PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, first, vec3, longVal, null, vec4, false, flag2, 8, null);
      if (pathResult != null) {
         List path = pathResult.getPath();
         if (path != null) {
            List list = path;
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            List list2;
            if (!it.hasNext()) {
               list2 = CollectionsKt.emptyList();
            } else {
               List list3 = new ArrayList();
               Object obj = it.next();

               while (it.hasNext()) {
                  Object item = it.next();
                  PathNode pathNode = (PathNode)item;
                  PathNode pathNode2 = (PathNode)obj;
                  list3.add(
                     new Vec3(pathNode2.getX(), pathNode2.getY(), pathNode2.getZ())
                              .distanceTo(new Vec3(pathNode.getX(), pathNode.getY(), pathNode.getZ()))
                           * 1.3
                        + RangesKt.coerceAtLeast(pathNode.getY() - pathNode2.getY(), 0.0) * 3.0
                  );
                  obj = item;
               }

               list2 = list3;
            }

            return CollectionsKt.sumOfDouble(list2) + 25.0;
         }
      }

      return null;
   }

   @Override
   public void returnToAnchor(BlockPos pos) {
      this.getMovementState().processTarget();
      this.enabledSecondary = true;
      this.applyLabelPrimary("the way back to " + pos.toShortString());
      NebulaChatLogger.logText(this.label, "Going back to " + pos.toShortString() + ", where it was mining");
      WalkSettings walkSettings = new WalkSettings(this.flag);
      Runnable task = () -> MiningVeinController.processMiningVeinController(this);
      this.applyBlockPos(
         pos,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MiningVeinController.onMiningVeinController(this, pos, (java.lang.String) str)), 2.0, walkSettings)
      );
   }

   @Override
   public Vec3 getCurrentAimPoint() {
      return this.vec;
   }

   public static final List resolveClimb(
      boolean flag2,
      Vec3 vec2,
      Vec3 vec3,
      double doubleVal,
      double doubleVal2,
      double doubleVal3,
      Set set,
      Function2 block,
      List list,
      Function1 callback,
      Function1 callback2,
      Function2 block2
   ) {
      List list2;
      if (flag2) {
         list2 = CollectionsKt.listOf(
            TuplesKt.to("climb", ((kotlin.jvm.functions.Function0) () -> MiningVeinController.resolveContextForVecPrimary(vec2, vec3, doubleVal, doubleVal2, doubleVal3, set, block2, block, list, callback, callback2)))
         );
      } else {
         Pair[] pairs = new Pair[]{
            TuplesKt.to("32", ((kotlin.jvm.functions.Function0) () -> MiningVeinController.resolveContextForVec(vec2, vec3, doubleVal, doubleVal2, doubleVal3, set, block2, block, list, callback, callback2))),
            TuplesKt.to("64", ((kotlin.jvm.functions.Function0) () -> MiningVeinController.resolveContextForVecSecondary(vec2, vec3, doubleVal, doubleVal2, doubleVal3, set, block2, block, list, callback, callback2))),
            TuplesKt.to("far", ((kotlin.jvm.functions.Function0) () -> MiningVeinController.resolveContextForVecFallback(vec2, vec3, doubleVal, doubleVal2, doubleVal3, set, block2, block, list, callback, callback2)))
         };
         list2 = CollectionsKt.listOf(pairs);
      }

      return list2;
   }

   @Override
   public void tickMining() {
      this.updateStateExtra();
      if (!this.enabledSecondary) {
         this.getMovementState().setStateValue(new WalkPathExecutor.Controls(this.enabledNext));
         this.resetStatePrimary();
      }
   }

   void updateStateFallback() {
      ClientLevel level;
      Vec3 vec2;
      Vec3 vec3;
      double value;
      double value2;
      double value3;
      Set set;
      label42: {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         level = MinecraftAccessor.getLevel();
         vec2 = player.position();
         vec3 = player.getEyePosition();
         value = (double)player.getEyeHeight(((BlockMiningController.MiningSettings)this.functionFallback.invoke()).isSneak() ? Pose.CROUCHING : Pose.STANDING);
         value2 = this.getDistancePrimary();
         value3 = this.getDistance();
         if (this.contextSecondary != null) {
            set = this.contextSecondary.getBlockedCellKeys();
            if (set != null) {
               break label42;
            }
         }

         set = SetsKt.emptySet();
      }

      Set set2 = set;
      List list = this.resolveItemsForVec(vec3, 128.0 + value2);
      this.tickCounterSecondary++;
      int tickCounterSecondary2 = this.tickCounterSecondary;
      boolean enabledFallback2 = this.enabledFallback;
      BrokenBlockTracker brokenBlockTracker = new BrokenBlockTracker();
      BlockPos currentTargetBlock = this.getCurrentTargetBlock();
      HashSet set3 = CollectionsKt.toHashSet(this.cacheMap.keySet());
      Function2 block2 = (pos, blockState) -> MiningVeinController.matchesBlockPos(currentTargetBlock, set3, this, (BlockPos) pos, (BlockState) blockState);
      Function2 block3 = (pos, blockState) -> MiningVeinController.matchesFunction(block2, (BlockPos) pos, (BlockState) blockState);
      final double captured3 = value3;
      Function2 block4 = (pos, blockState) -> MiningVeinController.matchesFunction(block2, captured3, (BlockPos) pos, (BlockState) blockState);
      Function2 block5 = (pos, blockState) -> MiningVeinController.matchesEnabled(enabledFallback2, this, brokenBlockTracker, (BlockPos) pos, (BlockState) blockState);
      final Vec3 captured4 = vec2;
      Function1 callback = duration -> MiningVeinController.computeFunction(this, captured4, enabledFallback2, brokenBlockTracker, (kotlin.time.Duration) duration);
      Iterable itemsSecondary2 = this.itemsSecondary;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(itemsSecondary2, 10));

      for (Object item : itemsSecondary2) {
         Pair pair2 = (Pair)item;
         Vec3 vec4 = (Vec3)pair2.component1();
         int idx = ((Number)pair2.component2()).intValue();
         list2.add(TuplesKt.to(vec4, 150.0 * (1.0 - (double)(this.countPrimary - idx) / 1200.0)));
      }

      itemsSecondary2 = (List)list2;
      list2 = new ArrayList();

      for (Object item2 : itemsSecondary2) {
         Pair pair3 = (Pair)item2;
         if (((Number)pair3.getSecond()).doubleValue() > 0.0) {
            list2.add(item2);
         }
      }

      List list3 = (List)list2;
      boolean enabledCached2 = this.enabledCached;
      final double captured5 = value;
      Function1 callback2 = vec -> MiningVeinController.resolveDistanceForItems(list3, enabledCached2, captured5, block2, (Vec3) vec);
      final Vec3 captured6 = vec3;
      final Vec3 captured7 = vec2;
      final double captured8 = value;
      final double captured9 = value2;
      final double captured10 = value3;
      Function1 callback3 = block -> MiningVeinController.resolveClimb(enabledFallback2, captured6, captured7, captured8, captured9, captured10, set2, block5, list, callback, callback2, (kotlin.jvm.functions.Function2) block);
      this.countFallback = this.countPrimary;
      this.activeJobPrimary = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new TopTierTask(enabledFallback2, block3, vec3, this, callback3, block4, block2, tickCounterSecondary2, level, vec2, null));
   }

   public static final void processMiningVeinControllerPrimarySecondary(MiningVeinController miningVeinController, Job job) {
      miningVeinController.activeJob = job;
   }

   public MiningVeinController(
      String str,
      MacroTravelSettings macroTravelSettings,
      Boolean boolVal,
      long longVal,
      Function2 block,
      Function2 block2,
      Function1 callback,
      Function0 action,
      Function2 block3,
      DefaultConstructorMarker defaultMarker
   ) {
      this(str, macroTravelSettings, boolVal, longVal, block, block2, callback, action, block3);
   }

   public MiningVeinController(String label2, MacroTravelSettings macroTravel2, Boolean flag2, long longVal, Function2 function2, Function2 functionPrimary2, Function1 functionSecondary2, Function0 functionFallback2, Function2 functionExtra2) {
      this.label = label2;
      this.macroTravel = macroTravel2;
      this.flag = flag2;
      this.function = function2;
      this.functionPrimary = functionPrimary2;
      this.functionSecondary = functionSecondary2;
      this.functionFallback = functionFallback2;
      this.functionExtra = functionExtra2;
      this.footworkTookTheKeys = new SlayerFootworkController(this.label);
      this.items = CollectionsKt.emptyList();
      this.itemsPrimary = CollectionsKt.emptyList();
      this.cacheMap = new HashMap();
      this.itemSet = this.cacheMap.keySet();
      this.itemsSecondary = CollectionsKt.emptyList();
      this.keySetView = ConcurrentHashMap.newKeySet();
      this.cacheMapPrimary = new HashMap();
      this.cache = Caffeine.newBuilder().expireAfterWrite(KotlinStdlib.durationInWholeMillis(longVal), TimeUnit.MILLISECONDS).build();
   }

   public MiningVeinController(
      String str,
      MacroTravelSettings macroTravelSettings,
      Boolean boolVal,
      long longVal,
      Function2 block,
      Function2 block2,
      Function1 callback,
      Function0 action,
      Function2 block3,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 256) != 0) {
         block3 = ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningVeinController.matchesBlockPos((BlockPos) pos, (BlockState) blockState));
      }

      this(str, macroTravelSettings, boolVal, longVal, block, block2, callback, action, block3, null);
   }

   public static final boolean matchesFunctionPrimary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean matchesContext(
      BrokenBlockTracker brokenBlockTracker, MiningVeinController miningVeinController, BlockPos pos, BlockState blockState2
   ) {
      return !brokenBlockTracker.isBroken(pos) && (Boolean)miningVeinController.functionPrimary.invoke(pos, blockState2);
   }

   public static final int computeCountSecondary(MiningVeinController miningVeinController) {
      return miningVeinController.countPrimary;
   }

   public static final Unit resolveTheTrip(MiningVeinController miningVeinController, ActiveBlockAimTarget activeBlockAimTarget, BlockPos pos, String str) {
      if (miningVeinController.getActiveBlockTarget() == activeBlockAimTarget) {
         NebulaChatLogger.logText(miningVeinController.label, "The trip to " + pos.toShortString() + " failed (" + str + "), planning again");
         new BrokenBlockTracker().markBroken(pos);
         processMiningVeinController(miningVeinController, null, 1, null);
      }

      return Unit.INSTANCE;
   }

   public static final boolean matchesBlockPos(
      BlockPos pos, HashSet set, MiningVeinController miningVeinController, BlockPos pos2, BlockState blockState2
   ) {
      return !Objects.equals(pos2, pos) && !set.contains(pos2) && (Boolean)miningVeinController.function.invoke(pos2, blockState2) && miningVeinController.cache.getIfPresent(pos2) == null;
   }

   boolean canHandleContext(PlannedBlockBreak plannedBlockBreak) {
      boolean matched = false;
      BlockPos currentTargetBlock = this.getCurrentTargetBlock();
      if (currentTargetBlock == null) {
         return true;
      } else {
         BlockPos pos = currentTargetBlock;
         boolean matched2;
         if (this.flagPrimary != null) {
            matched2 = this.flagPrimary;
         } else {
            label82: {
               Vec3 vec2 = this.getVec();
               List list = this.resolveItemsForContext(plannedBlockBreak);
               if (list != null) {
                  List list2 = list;
                  List list3 = this.resolveItemsForContext(plannedBlockBreak, vec2, list2);
                  if (list3 != null) {
                     List list4 = list3;
                     if (list4.isEmpty()) {
                        matched = true;
                        break label82;
                     }

                     if (this.enabledNext
                        && !(this.resolveDistanceForVec(vec2, list4) > 2.0)
                        && (!(this.getDistance() > 0.0) || plannedBlockBreak.getBlockPos().distChessboard(pos) > 1)) {
                        double eyeHeight = (double)MinecraftAccessor.getPlayer().getEyeHeight(Pose.CROUCHING);
                        Iterable iterable = list4;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           matched = true;
                           break label82;
                        }

                        for (Object item : iterable) {
                           Vec3 vec3 = (Vec3)item;
                           if (Rotation.Companion.applyWithDefaults(
                                 Rotation.COMPANION,
                                 pos,
                                 this.getDistancePrimary() - 0.3,
                                 vec3.add(0.0, eyeHeight, 0.0),
                                 false,
                                 false,
                                 false,
                                 false,
                                 true,
                                 !((BlockMiningController.MiningSettings)this.functionFallback.invoke()).isClosestRotation(),
                                 false,
                                 null,
                                 1656,
                                 null
                              )
                              == null) {
                              matched = false;
                              break label82;
                           }
                        }

                        matched = true;
                        break label82;
                     }

                     matched = false;
                     break label82;
                  }
               }

               matched = false;
            }

            boolean matched3 = matched;
            this.flagPrimary = matched3;
            matched2 = matched3;
         }

         return matched2;
      }
   }

   public static final void processMiningVeinController(MiningVeinController miningVeinController, ActiveBlockAimTarget activeBlockAimTarget, PlannedBlockBreak plannedBlockBreak) {
      if (miningVeinController.getActiveBlockTarget() == activeBlockAimTarget) {
         miningVeinController.applyContextAlt(plannedBlockBreak);
         miningVeinController.tickMining();
      }
   }

   public static final void processMiningVeinController(MiningVeinController miningVeinController) {
      processMiningVeinController(miningVeinController, null, 1, null);
      miningVeinController.tickMining();
   }

   public static final void processMiningVeinControllerState(MiningVeinController miningVeinController, MiningNavigationGrid miningNavigationGrid) {
      miningVeinController.contextSecondary = miningNavigationGrid;
   }

   public static final boolean matchesFunction(
      Function2 block, double doubleVal, BlockPos pos, BlockState blockState2
   ) {
      return (Boolean)block.invoke(pos, blockState2) && MiningVeinSiteEvaluator.INSTANCE.meetsSpreadThreshold(pos, doubleVal);
   }

   public static final List computeItems(MiningVeinController miningVeinController) {
      return miningVeinController.items;
   }

   void updateStateExtra() {
      Iterable iterable = MinecraftAccessor.getLevel().entitiesForRendering();
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Entity entity = (Entity)item;
         if (entity instanceof ArmorStand && ((ArmorStand)entity).isPickable()) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Set keys = this.cacheMapPrimary.keySet();
      iterable = list2;
      Collection set = new HashSet();
      Set set2 = keys;

      for (Object item2 : iterable) {
         Entity entity2 = (Entity)item2;
         set.add(entity2.getId());
      }

      set2.retainAll(set);

      for (Entity entity3 : ((Iterable<Entity>)(list2))) {
         final kotlin.jvm.functions.Function2 captured11 = (bounds, bounds2) -> MiningVeinController.transformBounds((AABB) bounds, (AABB) bounds2);
         this.cacheMapPrimary.merge(entity3.getId(), entity3.getBoundingBox(), ((java.util.function.BiFunction) (arg, obj) -> MiningVeinController.resolveBoundsForFunction(captured11, arg, obj)));
      }
   }

   @Override
   public List getQueuedTargets() {
      return this.itemsPrimary;
   }

   void updateStateAux() {
        MiningVeinTasks.updateStateAux(this);
    }

   public static final void processMiningVeinControllerHelper(MiningVeinController miningVeinController, ActiveBlockAimTarget activeBlockAimTarget) {
      miningVeinController.contextPrimary = activeBlockAimTarget;
   }

   public static final double resolveDistanceForItems(List list, boolean flag2, double doubleVal, Function2 block, Vec3 vec2) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Pair pair2 = (Pair)item;
         if (((Vec3)pair2.getFirst()).distanceTo(vec2) <= 14.0) {
            list2.add(item);
         }
      }

      Iterator it = ((List)list2).iterator();
      Double value;
      if (!it.hasNext()) {
         value = null;
      } else {
         Pair pair3 = (Pair)it.next();
         double value2 = ((Number)pair3.getSecond()).doubleValue();

         while (it.hasNext()) {
            Pair pair4 = (Pair)it.next();
            double value3 = ((Number)pair4.getSecond()).doubleValue();
            value2 = Math.max(value2, value3);
         }

         value = value2;
      }

      return (value != null ? value : 0.0) + (flag2 ? VeinReachEvaluator.INSTANCE.resolveDistanceForVec(vec2.add(0.0, doubleVal, 0.0), block) : 0.0);
   }

   void applyLabelPrimary(String str) {
      this.tickCounter = 0;
      this.applyEnabled(false, str);
   }

   public static void processMiningVeinController(MiningVeinController miningVeinController, PlannedBlockBreak plannedBlockBreak, int idx, Object obj) {
      if ((idx & 1) != 0) {
         plannedBlockBreak = null;
      }

      miningVeinController.applyContextAlt(plannedBlockBreak);
   }

   public static final boolean matchesEnabled(
      boolean flag2, MiningVeinController miningVeinController, BrokenBlockTracker brokenBlockTracker, BlockPos pos, BlockState blockState2
   ) {
      boolean matched;
      if (flag2) {
         Iterable keySetView2 = miningVeinController.keySetView;
         if (keySetView2 instanceof Collection && ((Collection)keySetView2).isEmpty()) {
            matched = true;
         } else {
            for (Object item : keySetView2) {
               BlockPos pos2 = (BlockPos)item;
               if (pos2.distSqr(pos) <= 36.0) {
                  return false && (Boolean)miningVeinController.functionPrimary.invoke(pos, blockState2);
               }
            }

            matched = true;
         }
      } else {
         matched = !brokenBlockTracker.isBroken(pos);
      }

      return matched && (Boolean)miningVeinController.functionPrimary.invoke(pos, blockState2);
   }

   public static final boolean matchesMiningVeinControllerPrimary(MiningVeinController miningVeinController, BlockPos pos) {
      return miningVeinController.canHandleBlockPos(pos);
   }

   public static final Double computeScore(MiningVeinController miningVeinController, Vec3 vec2, Duration duration, boolean flag2, BrokenBlockTracker brokenBlockTracker, BlockPos pos) {
      Double value = miningVeinController.resolveScoreForVec(vec2, pos, KotlinStdlib.durationUnbox(duration), flag2);
      if (value == null && flag2) {
         Collection keySetView2 = miningVeinController.keySetView;
         keySetView2.add(pos.immutable());
      } else if (value == null) {
         brokenBlockTracker.markBroken(pos);
      }

      return value;
   }

   @Override
   public boolean isWaitingForRecovery() {
      return this.enabled;
   }

   public static final void processMiningVeinControllerExtraAlt(MiningVeinController miningVeinController, boolean flag2) {
      miningVeinController.enabledAlt = flag2;
   }

   void updateStateNext() {
      if (this.getNextPlannedBlock() == null) {
         PlannedBlockBreak plannedBlockBreak = (PlannedBlockBreak)CollectionsKt.firstOrNull(this.items);
         if (plannedBlockBreak != null) {
            this.context = plannedBlockBreak;
            this.items = CollectionsKt.drop(this.items, 1);
         }
      }
   }

   double resolveDistanceForVec(Vec3 vec2, List list) {
      double value;
      if (list.isEmpty()) {
         value = 0.0;
      } else {
         value = vec2.subtract((Vec3)CollectionsKt.first(list)).horizontalDistance();
         Iterable iterable = list;
         double value2 = value;
         Iterator it = iterable.iterator();
         List list2;
         if (!it.hasNext()) {
            list2 = CollectionsKt.emptyList();
         } else {
            List list3 = new ArrayList();
            Object obj = it.next();

            while (it.hasNext()) {
               Object item = it.next();
               Vec3 vec3 = (Vec3)item;
               Vec3 vec4 = (Vec3)obj;
               list3.add(vec4.distanceTo(vec3));
               obj = item;
            }

            list2 = list3;
         }

         List list4 = list2;
         value = value2 + CollectionsKt.sumOfDouble(list4);
      }

      return value;
   }

   double getDistancePrimary() {
      return Math.min(((BlockMiningController.MiningSettings)this.functionFallback.invoke()).getReach(), 4.5);
   }

   @Override
   public void onBlockBrokenTick() {
      int tickCounterPrimary2 = this.tickCounterPrimary;
      this.tickCounterPrimary = tickCounterPrimary2 + 1;
      tickCounterPrimary2 = this.tickCounterSecondary++;
      if (this.activeJob != null) {
         KotlinStdlib.cancelJob(this.activeJob, null, 1);
      }

      if (this.activeJobPrimary != null) {
         KotlinStdlib.cancelJob(this.activeJobPrimary, null, 1);
      }

      this.activeJob = null;
      this.activeJobPrimary = null;
      this.getMovementState().processTarget();
      this.cancelActiveRotation();
      this.blockPos = null;
      this.pairPrimary = null;
      this.contextSecondary = null;
      this.enabledActive = false;
      this.cache.invalidateAll();
      this.cacheMap.clear();
      this.itemsSecondary = CollectionsKt.emptyList();
      this.enabledNext = false;
      this.tickCounter = 0;
      this.enabledCached = false;
      this.pair = null;
      this.enabled = false;
      this.countPrimary = 0;
      this.countExtra = 0;
      this.count = 0;
      this.enabledPrimary = false;
      this.enabledFallback = false;
      this.keySetView.clear();
      processMiningVeinController(this, null, 1, null);
   }

   boolean canHandleVecPrimary(Vec3 vec2) {
      PlannedBlockBreak context2 = this.getContext();
      if (context2 == null) {
         return false;
      } else {
         PlannedBlockBreak plannedBlockBreak = context2;
         boolean matched = ((BlockMiningController.MiningSettings)this.functionFallback.invoke()).isSneak() && !plannedBlockBreak.isRequiresMovement();
         return this.canHandleContext(plannedBlockBreak, MinecraftAccessor.getPlayer().position(), matched) && this.canHandleContext(plannedBlockBreak, vec2, matched);
      }
   }

   PlannedBlockBreak getContext() {
      PlannedBlockBreak nextPlannedBlock = this.getNextPlannedBlock();
      if (nextPlannedBlock != null) {
         PlannedBlockBreak plannedBlockBreak = nextPlannedBlock;
         nextPlannedBlock = this.enabledAux && (!((Boolean)(this.functionExtra.invoke(plannedBlockBreak.getBlockPos(), WorldUtils.getBlockStateOrCached(plannedBlockBreak.getBlockPos())))).booleanValue()) ? plannedBlockBreak : null;
      } else {
         nextPlannedBlock = null;
      }

      return nextPlannedBlock;
   }




   public static final class ItemsHolder {
      public final List items;
      public final MiningNavigationGrid context;
      public final Vec3 vec;
      public final Pair pair;

      public ItemsHolder(List items2, MiningNavigationGrid context2, Vec3 vec2, Pair pair2) {
         this.items = items2;
         this.context = context2;
         this.vec = vec2;
         this.pair = pair2;
      }

      public final List getItems() {
         return this.items;
      }

      public final MiningNavigationGrid getContext() {
         return this.context;
      }

      public final Vec3 getVec() {
         return this.vec;
      }

      public final Pair getPair() {
         return this.pair;
      }
   }


   public MiningVeinController(String str, MacroTravelSettings macroTravelSettings, Boolean boolVal, long longVal, kotlin.jvm.functions.Function2 block, kotlin.jvm.functions.Function2 block2, kotlin.jvm.functions.Function1 callback, kotlin.jvm.functions.Function0 action) {
      this(str, macroTravelSettings, boolVal, longVal, block, block2, callback, action, (kotlin.jvm.functions.Function2) null, 256, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
