package zip.nebula.client.feature.mining.vein.solver;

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

public final class MiningVeinVecTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final Vec3 vec;
      public final MiningVeinController this$0;
      public final Function2 function;
      public final double distance;
      public final double distancePrimary;
      public final Function2 functionPrimary;
      public final double distanceSecondary;
      public final Vec3 vecPrimary;
      public final Vec3 vecSecondary;
      public final double distanceFallback;
      public final boolean enabled;
      public final int coroutineLabel;
      public final double distanceExtra;
      public final HashSet seenSet;
      public final List items;
      public final boolean enabledPrimary;
      public final boolean enabledSecondary;
      public final int coroutineLabelPrimary;
      public final ClientLevel clientLevel;
      public final BlockPos blockPos;
      public final Block block;

      public MiningVeinVecTask(
         Vec3 vec2,
         MiningVeinController this0,
         Function2 function2,
         double distance2,
         double distancePrimary2,
         Function2 functionPrimary2,
         double distanceSecondary2,
         Vec3 vecPrimary2,
         Vec3 vecSecondary2,
         double distanceFallback2,
         boolean enabled2,
         int coroutineLabel2,
         double distanceExtra2,
         HashSet seenSet2,
         List items2,
         boolean enabledPrimary2,
         boolean enabledSecondary2,
         int coroutineLabelPrimary2,
         ClientLevel clientLevel2,
         BlockPos blockPos2,
         Block block2,
         Continuation continuation
      ) {
         super(2, continuation);
         this.vec = vec2;
         this.this$0 = this0;
         this.function = function2;
         this.distance = distance2;
         this.distancePrimary = distancePrimary2;
         this.functionPrimary = functionPrimary2;
         this.distanceSecondary = distanceSecondary2;
         this.vecPrimary = vecPrimary2;
         this.vecSecondary = vecSecondary2;
         this.distanceFallback = distanceFallback2;
         this.enabled = enabled2;
         this.coroutineLabel = coroutineLabel2;
         this.distanceExtra = distanceExtra2;
         this.seenSet = seenSet2;
         this.items = items2;
         this.enabledPrimary = enabledPrimary2;
         this.enabledSecondary = enabledSecondary2;
         this.coroutineLabelPrimary = coroutineLabelPrimary2;
         this.clientLevel = clientLevel2;
         this.blockPos = blockPos2;
         this.block = block2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Vec3 vec2 = this.vec;
               MiningVeinController this0 = this.this$0;
               Function2 function2 = this.function;
               double distance2 = this.distance;
               double distancePrimary2 = this.distancePrimary;
               Function2 functionPrimary2 = this.functionPrimary;
               double distanceSecondary2 = this.distanceSecondary;
               Vec3 vecPrimary2 = this.vecPrimary;
               Vec3 vecSecondary2 = this.vecSecondary;
               double distanceFallback2 = this.distanceFallback;
               boolean enabled2 = this.enabled;
               int coroutineLabel2 = this.coroutineLabel;
               double distanceExtra2 = this.distanceExtra;
               HashSet seenSet2 = this.seenSet;
               List items2 = this.items;
               boolean enabledPrimary2 = this.enabledPrimary;
               boolean enabledSecondary2 = this.enabledSecondary;

               Object item2;
               try {
                  MiningNavigationGrid miningNavigationGrid = VeinMiningPlanner.INSTANCE.buildStandGrid(vec2, MiningVeinController.computeFunctionPrimary(this0), function2);
                  Vec3 vec3 = vec2.add(0.0, distance2, 0.0);
                  double value = 10.0 + distancePrimary2 + 1.0;
                  List list = new ArrayList();
                  Vec3 vec4 = vec3;
                  int idx = (int)value + 1;
                  int x = (int)vec3.x;
                  int y = (int)vec3.y;
                  int z = (int)vec3.z;
                  double value2 = value * value;
                  int index = x - idx;
                  int index2 = y - idx;
                  int index3 = z - idx;
                  int index4 = x + idx;
                  int index5 = y + idx;
                  int index6 = z + idx;
                  CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                  BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                      BlockState blockState2 = mutableBlockEntry.state;
                      BlockPos pos = mutableBlockEntry.pos;
                      double value3 = (double)pos.getX() + 0.5 - vec4.x;
                      double value4 = (double)pos.getY() + 0.5 - vec4.y;
                      double value5 = (double)pos.getZ() + 0.5 - vec4.z;
                      if (value3 * value3 + value4 * value4 + value5 * value5 <= value2 && (Boolean)functionPrimary2.invoke(pos, blockState2)) {
                         list.add(mutableBlockEntry.toImmutablePos());
                      }
                  });

                  Iterable iterable = list;
                  Collection list2 = new ArrayList();

                  for (Object item : iterable) {
                     BlockPos pos2 = (BlockPos)item;
                     if (enabledSecondary2 || MiningVeinSiteEvaluator.INSTANCE.meetsSpreadThreshold(pos2, distanceSecondary2)) {
                        list2.add(item);
                     }
                  }

                  List list3 = (List)list2;
                  MiningRoutePlan miningRoutePlan = VeinMiningPlanner.INSTANCE.planVeinSequence(
                     miningNavigationGrid, list3, distance2, distancePrimary2, distanceSecondary2, vecPrimary2, vecSecondary2, distanceFallback2, enabled2, coroutineLabel2, distanceExtra2, seenSet2, items2, MiningVeinController.computeFunction(this0)
                  );
                  item2 = KotlinResultUtils.of(new MiningVeinController.ItemsHolder(
                        miningRoutePlan.getSteps(), miningNavigationGrid, miningRoutePlan.getFallbackAnchor(), enabledPrimary2 ? VeinReachEvaluator.INSTANCE.resolvePairForContext(miningNavigationGrid, distance2, functionPrimary2) : null
                     ));
               } catch (Throwable throwable) {
                  item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }

               Throwable ex = KotlinResultUtils.exceptionOrNull(item2);
               if (ex != null) {
                  Throwable ex2 = ex;
                  ex2.printStackTrace();
               }

               MiningVeinController.ItemsHolder itemsHolder = (MiningVeinController.ItemsHolder)(KotlinResultUtils.isFailure(item2) ? null : item2);
               NebulaRuntime.processCompletionCallbackSecondary(
                  ((Runnable) () -> MiningVeinVecTask.processCount(this.coroutineLabelPrimary, this.this$0, this.clientLevel, this.blockPos, itemsHolder, this.enabledPrimary, this.block))
               );
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         MiningVeinVecTask vecTask = new MiningVeinVecTask(
            this.vec,
            this.this$0,
            this.function,
            this.distance,
            this.distancePrimary,
            this.functionPrimary,
            this.distanceSecondary,
            this.vecPrimary,
            this.vecSecondary,
            this.distanceFallback,
            this.enabled,
            this.coroutineLabel,
            this.distanceExtra,
            this.seenSet,
            this.items,
            this.enabledPrimary,
            this.enabledSecondary,
            this.coroutineLabelPrimary,
            this.clientLevel,
            this.blockPos,
            this.block,
            continuation
         );
         vecTask.receiver = obj;
         return vecTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((MiningVeinVecTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processCount(
         int idx, MiningVeinController miningVeinController, ClientLevel level, BlockPos pos, MiningVeinController.ItemsHolder itemsHolder, boolean flag2, Block block2
      ) {
      Object obj = null;
      boolean matched = false;
      List list = null;
         if (idx == MiningVeinController.computeCountPrimary(miningVeinController) && MinecraftAccessor.getLevel() == level) {
            MiningVeinController.processMiningVeinControllerPrimarySecondary(miningVeinController, null);
            MiningVeinController miningVeinController2 = miningVeinController;
            Pair pair2;
            if (pos != null) {
               pair2 = TuplesKt.to(pos, block2);
               miningVeinController2 = miningVeinController;
            } else {
               pair2 = null;
            }

            label96: {
               MiningVeinController.processMiningVeinControllerPrimaryAlt(miningVeinController2, pair2);
               if (itemsHolder != null) {
                  obj = itemsHolder.getContext();
                  if (obj != null) {
                     break label96;
                  }
               }

               obj = MiningVeinController.computeContext(miningVeinController);
            }

            MiningVeinController.processMiningVeinControllerState(miningVeinController, ((MiningNavigationGrid)(obj)));
            if (itemsHolder != null) {
               MiningVeinController.processMiningVeinControllerAlt(miningVeinController, itemsHolder.getVec());
            }

            if (itemsHolder != null && flag2) {
               MiningVeinController.processMiningVeinController(miningVeinController, itemsHolder.getPair());
               MiningVeinController.processMiningVeinControllerExtra(miningVeinController, true);
            }

            label88: {
               miningVeinController2 = miningVeinController;
               if (itemsHolder != null) {
                  List items2 = itemsHolder.getItems();
                  if (items2 != null) {
                     Iterable iterable = items2;
                     Collection list2 = new ArrayList();

                     for (Object item : iterable) {
                        label77: {
                           PlannedBlockBreak plannedBlockBreak = (PlannedBlockBreak)item;
                           if (!Objects.equals(plannedBlockBreak.getBlockPos(), miningVeinController.getCurrentTargetBlock())) {
                              BlockPos blockPos2 = plannedBlockBreak.getBlockPos();
                              PlannedBlockBreak nextPlannedBlock = miningVeinController.getNextPlannedBlock();
                              if (!Objects.equals(blockPos2, nextPlannedBlock != null ? nextPlannedBlock.getBlockPos() : null)
                                 && MiningVeinController.matchesMiningVeinControllerPrimary(miningVeinController, plannedBlockBreak.getBlockPos())) {
                                 matched = true;
                                 break label77;
                              }
                           }

                           matched = false;
                        }

                        if (matched) {
                           list2.add(item);
                        }
                     }

                     list = (List)list2;
                     miningVeinController2 = miningVeinController;
                     break label88;
                  }
               }

               list = CollectionsKt.emptyList();
            }

            MiningVeinController.processMiningVeinControllerItem(miningVeinController2, list);
            MiningVeinController.processMiningVeinControllerExtraAlt(miningVeinController, miningVeinController.getNextPlannedBlock() == null && MiningVeinController.computeItems(miningVeinController).isEmpty());
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
