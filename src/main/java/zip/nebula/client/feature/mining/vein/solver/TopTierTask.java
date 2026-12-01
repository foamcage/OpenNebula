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

public final class TopTierTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final boolean enabled;
      public final Function2 function;
      public final Vec3 vec;
      public final MiningVeinController this$0;
      public final Function1 functionPrimary;
      public final Function2 functionSecondary;
      public final Function2 functionFallback;
      public final int coroutineLabel;
      public final ClientLevel clientLevel;
      public final Vec3 vecPrimary;

      public TopTierTask(
         boolean enabled2,
         Function2 function2,
         Vec3 vec2,
         MiningVeinController this0,
         Function1 functionPrimary2,
         Function2 functionSecondary2,
         Function2 functionFallback2,
         int coroutineLabel2,
         ClientLevel clientLevel2,
         Vec3 vecPrimary2,
         Continuation continuation
      ) {
         super(2, continuation);
         this.enabled = enabled2;
         this.function = function2;
         this.vec = vec2;
         this.this$0 = this0;
         this.functionPrimary = functionPrimary2;
         this.functionSecondary = functionSecondary2;
         this.functionFallback = functionFallback2;
         this.coroutineLabel = coroutineLabel2;
         this.clientLevel = clientLevel2;
         this.vecPrimary = vecPrimary2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
      Pair pair2 = null;
      Object item2 = null;
      Object item3 = null;
      Object item4 = null;
      boolean matched = false;
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long nowNanos = System.nanoTime();
               Function3 content = (str, block, boolVal) -> TopTierTask.resolveItemsForScope(receiver2, this.functionPrimary, (java.lang.String) str, (kotlin.jvm.functions.Function2) block, ((java.lang.Boolean) boolVal).booleanValue());
               List list = this.enabled ? CollectionsKt.emptyList() : (List)content.invoke("top tier", this.function, Boolean.valueOf(false));
               Iterable iterable = list;
               boolean matched2 = false;
               Collection list2 = new ArrayList();
               boolean matched3 = false;

               for (Object item : iterable) {
                  Pair pair3 = (Pair)item;
                  if (((ActiveBlockAimTarget)pair3.getSecond()).getAngleDelta() <= 250.0) {
                     list2.add(item);
                  }
               }

               List list3 = (List)list2;
               Collection collection = list3;
               Function2 functionSecondary2 = this.functionSecondary;
               Object item5;
               if (collection.isEmpty()) {
                  item5 = CollectionsKt.plus(list, (Iterable)content.invoke("anchor", functionSecondary2, Boolean.valueOf(true)));
               } else {
                  item5 = collection;
               }

               List list4 = (List)item5;
               Collection collection2 = list4;
               Function2 functionFallback2 = this.functionFallback;
               if (collection2.isEmpty()) {
                  matched3 = false;
                  item5 = (List)content.invoke("every block", functionFallback2, Boolean.valueOf(true));
               } else {
                  item5 = collection2;
               }

               List list5 = (List)item5;
               boolean matched4 = list4.isEmpty() && !list5.isEmpty();
               Iterable iterable2 = list5;
               boolean matched5 = false;
               Iterator it = iterable2.iterator();
               if (!it.hasNext()) {
                  item5 = null;
               } else {
                  Object item6 = it.next();
                  if (!it.hasNext()) {
                     item5 = item6;
                  } else {
                     Pair pair4 = (Pair)item6;
                     double angleDelta = ((ActiveBlockAimTarget)pair4.getSecond()).getAngleDelta();

                     do {
                        Object item7 = it.next();
                        Pair pair5 = (Pair)item7;
                        double angleDelta2 = ((ActiveBlockAimTarget)pair5.getSecond()).getAngleDelta();
                        if (Double.compare(angleDelta, angleDelta2) > 0) {
                           item6 = item7;
                           angleDelta = angleDelta2;
                        }
                     } while (it.hasNext());

                     item5 = item6;
                  }
               }

               label161: {
                  pair2 = (Pair)item5;
                  item2 = pair2 != null ? (ActiveBlockAimTarget)pair2.getSecond() : null;
                  item3 = KotlinStdlib.joinToString(list5, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pair -> TopTierTask.resolveTextForPair((kotlin.Pair) pair)), 31);
                  item4 = (double)(System.nanoTime() - nowNanos) / 1.0E9;
                  if (item2 == null) {
                     Vec3 vec2 = this.vec;
                     double value = 128.0;
                     Function2 block2 = MiningVeinController.computeFunctionPrimary(this.this$0);
                     BlockPos pos = null;
                     Vec3 vec3 = vec2;
                     int idx = (int)value + 1;
                     int x = (int)vec2.x;
                     int y = (int)vec2.y;
                     int z = (int)vec2.z;
                     double value2 = value * value;
                     int index = x - idx;
                     int index2 = y - idx;
                     int index3 = z - idx;
                     int index4 = x + idx;
                     int index5 = y + idx;
                     int index6 = z + idx;
                     CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                     final BlockPos[] posBox = new BlockPos[]{ pos };
                     BlockQueryUtil.forEachBlockInBoxWhile(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                         BlockState blockState2 = mutableBlockEntry.state;
                         BlockPos pos2 = mutableBlockEntry.pos;
                         double value3 = (double)pos2.getX() + 0.5 - vec3.x;
                         double value4 = (double)pos2.getY() + 0.5 - vec3.y;
                         double value5 = (double)pos2.getZ() + 0.5 - vec3.z;
                         if (value3 * value3 + value4 * value4 + value5 * value5 <= value2 && (Boolean)block2.invoke(pos2, blockState2)) {
                            posBox[0] = mutableBlockEntry.toImmutablePos();
                            return false;
                         }
                         return true;
                     });
                     pos = posBox[0];

                     if (pos == null) {
                        matched = true;
                        break label161;
                     }
                  }

                  matched = false;
               }

               boolean matched6 = matched;
               final ActiveBlockAimTarget captured13 = ((ActiveBlockAimTarget)(item2));
               final kotlin.Pair captured14 = pair2;
               final java.lang.String captured15 = ((java.lang.String)(item3));
               final double captured16 = ((Number)(item4)).doubleValue();
               NebulaRuntime.processCompletionCallbackSecondary(
                  ((Runnable) () -> TopTierTask.processCount(this.coroutineLabel, this.this$0, this.clientLevel, matched6, matched4, captured13, this.enabled, this.vecPrimary, captured14, captured15, captured16))
               );
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         TopTierTask topTierTask = new TopTierTask(
            this.enabled, this.function, this.vec, this.this$0, this.functionPrimary, this.functionSecondary, this.functionFallback, this.coroutineLabel, this.clientLevel, this.vecPrimary, continuation
         );
         topTierTask.receiver = obj;
         return topTierTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((TopTierTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final Pair resolvePairForLabel(String str, Pair pair2) {
         String text = (String)pair2.component1();
         Function0 action = (Function0)pair2.component2();
         ActiveBlockAimTarget activeBlockAimTarget = (ActiveBlockAimTarget)action.invoke();
         Pair pair3;
         if (activeBlockAimTarget != null) {
            ActiveBlockAimTarget activeBlockAimTarget2 = activeBlockAimTarget;
            pair3 = TuplesKt.to(str + " " + text, activeBlockAimTarget2);
         } else {
            pair3 = null;
         }

         return pair3;
      }

      public static final List resolveItemsForScope(CoroutineScope scope, Function1 callback, String str, Function2 block, boolean flag2) {
         Object obj;
         try {
            Sequence sequence = SequencesKt.mapNotNull(CollectionsKt.asSequence((Iterable)callback.invoke(block)), ((kotlin.jvm.functions.Function1) pair -> TopTierTask.resolvePairForLabel(str, (kotlin.Pair) pair)));
            obj = KotlinResultUtils.of(flag2 ? SequencesKt.toList(sequence) : SequencesKt.toList(SequencesKt.take(sequence, 1)));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            ((Throwable) obj).printStackTrace();
         }

         List list = (List)(KotlinResultUtils.isFailure(obj) ? null : obj);
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         return list;
      }

      public static final CharSequence resolveTextForPair(Pair pair2) {
         return pair2.getFirst() + " " + NebulaRuntime.computeDistance(((ActiveBlockAimTarget)pair2.getSecond()).getAngleDelta(), 0);
      }

      public static final void processCount(
         int idx,
         MiningVeinController miningVeinController,
         ClientLevel level,
         boolean flag2,
         boolean flag3,
         ActiveBlockAimTarget activeBlockAimTarget,
         boolean flag4,
         Vec3 vec2,
         Pair pair2,
         String str,
         double doubleVal
      ) {
         if (idx == MiningVeinController.computeCount(miningVeinController) && MinecraftAccessor.getLevel() == level) {
            MiningVeinController.processMiningVeinControllerEntry(miningVeinController, null);
            MiningVeinController.processMiningVeinControllerPrimary(miningVeinController, flag2);
            MiningVeinController.processMiningVeinControllerFallback(miningVeinController, flag3);
            if (flag2) {
               MiningVeinController.processMiningVeinControllerSecondaryAlt(miningVeinController, false);
               int count2 = miningVeinController.getCount();
               MiningVeinController.processMiningVeinControllerPrimaryExtra(miningVeinController, count2 + 1);
               MiningVeinController.processMiningVeinControllerSecondary(miningVeinController, MiningVeinController.computeCountSecondary(miningVeinController) + 30);
               MiningVeinController.processMiningVeinControllerExtraAlt(miningVeinController, false);
               NebulaChatLogger.logText(MiningVeinController.computeLabel(miningVeinController), "Nothing to mine within 128 blocks");
            } else {
               MiningVeinController.processMiningVeinControllerHelper(miningVeinController, activeBlockAimTarget);
               if (activeBlockAimTarget == null && !flag4) {
                  Boolean boolVal = MiningVeinController.computeFlag(miningVeinController);
                  if (boolVal != null ? boolVal : PathfindingSettingsFeature.INSTANCE.getParkour()) {
                     MiningVeinController.processMiningVeinControllerSecondaryAlt(miningVeinController, true);
                     MiningVeinController.processMiningVeinControllerExtraAlt(miningVeinController, false);
                     MiningVeinController.processMiningVeinControllerSecondary(miningVeinController, MiningVeinController.computeCountSecondary(miningVeinController));
                     NebulaChatLogger.logText(MiningVeinController.computeLabel(miningVeinController), "No vein found by walking, searching again with parkour");
                     return;
                  }
               }

               MiningVeinController.processMiningVeinControllerSecondaryAlt(miningVeinController, false);
               if (activeBlockAimTarget == null) {
                  int count3 = miningVeinController.getCount();
                  MiningVeinController.processMiningVeinControllerPrimaryExtra(miningVeinController, count3 + 1);
                  MiningVeinController.processMiningVeinControllerSecondary(miningVeinController, MiningVeinController.computeCountSecondary(miningVeinController) + 30);
                  MiningVeinController.processMiningVeinControllerExtraAlt(miningVeinController, false);
                  NebulaChatLogger.logText(MiningVeinController.computeLabel(miningVeinController), "No vein found, searching again in 1.5 s");
               } else {
                  MiningVeinController.processMiningVeinControllerPrimaryExtra(miningVeinController, 0);
                  String text = MiningVeinController.computeLabel(miningVeinController);
                  String text2 = activeBlockAimTarget.getBlockPos().toShortString();
                  int count4 = activeBlockAimTarget.getSamplePoints().size();
                  double value = NebulaRuntime.computeDistance(activeBlockAimTarget.getAimPoint().distanceTo(vec2), 1);
                  double value2 = NebulaRuntime.computeDistance(activeBlockAimTarget.getDistanceSq(), 0);
                  Object first = pair2.getFirst();
                  double value3 = NebulaRuntime.computeDistance(doubleVal, 2);
                  String text3 = flag3 ? ", this visit may mine leftover blocks" : "";
                  double value4 = value3;
                  Object obj = first;
                  double value5 = value2;
                  double value6 = value;
                  int index = count4;
                  String text4 = text2;
                  NebulaChatLogger.logText(
                     text,
                     "Next vein at "
                        + text4
                        + ": "
                        + index
                        + " blocks to aim at, "
                        + value6
                        + " away in a straight line, a walk of about "
                        + value5
                        + " ticks, found by the "
                        + obj
                        + " search (costs: "
                        + str
                        + "), planned in "
                        + value4
                        + " s"
                        + text3
                  );
               }
            }
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
