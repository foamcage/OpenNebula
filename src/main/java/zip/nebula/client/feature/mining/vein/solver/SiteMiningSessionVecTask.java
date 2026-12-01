package zip.nebula.client.feature.mining.vein.solver;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.ActiveBlockAimTarget;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.PlannedBlockBreak;
import zip.nebula.client.feature.mining.core.MiningAimEvaluator;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.core.MiningSessionController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.OreKind;
import zip.nebula.client.feature.mining.core.OreNode;
import zip.nebula.client.feature.mining.core.PackedMiningPos;
import zip.nebula.client.feature.mining.vein.route.VeinPlanStopReason;

public final class SiteMiningSessionVecTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public Object receiver;

        public final Vec3 vec;

        public final SiteMiningSession this$0;

        public final Function2 function;

        public final List items;

        public final double distance;

        public final double distancePrimary;

        public final double distanceSecondary;

        public final Vec3 vecPrimary;

        public final BlockPos blockPos;

        public final List itemsPrimary;

        public final HashSet seenSet;

        public final double distanceFallback;

        public final MouseGcdGrid context;

        public final Double score;

        public final BlockPos blockPosPrimary;

        public final Vec3 vecSecondary;

        public final boolean enabled;

        public final boolean enabledPrimary;

        public final Function2 functionPrimary;

        public final int coroutineLabel;

        public final ClientLevel clientLevel;

        public final Function1 functionSecondary;

        public SiteMiningSessionVecTask(Vec3 vec2, SiteMiningSession this0, Function2 function2, List items2, double distance2, double distancePrimary2, double distanceSecondary2, Vec3 vecPrimary2, BlockPos blockPos2, List itemsPrimary2, HashSet seenSet2, double distanceFallback2, MouseGcdGrid context2, Double score2, BlockPos blockPosPrimary2, Vec3 vecSecondary2, boolean enabled2, boolean enabledPrimary2, Function2 functionPrimary2, int coroutineLabel2, ClientLevel clientLevel2, Function1 functionSecondary2, Continuation continuation) {
            super(2, continuation);
            this.vec = vec2;
            this.this$0 = this0;
            this.function = function2;
            this.items = items2;
            this.distance = distance2;
            this.distancePrimary = distancePrimary2;
            this.distanceSecondary = distanceSecondary2;
            this.vecPrimary = vecPrimary2;
            this.blockPos = blockPos2;
            this.itemsPrimary = itemsPrimary2;
            this.seenSet = seenSet2;
            this.distanceFallback = distanceFallback2;
            this.context = context2;
            this.score = score2;
            this.blockPosPrimary = blockPosPrimary2;
            this.vecSecondary = vecSecondary2;
            this.enabled = enabled2;
            this.enabledPrimary = enabledPrimary2;
            this.functionPrimary = functionPrimary2;
            this.coroutineLabel = coroutineLabel2;
            this.clientLevel = clientLevel2;
            this.functionSecondary = functionSecondary2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Vec3 vec2 = this.vec;
                    SiteMiningSession this0 = this.this$0;
                    Function2 function2 = this.function;
                    List items2 = this.items;
                    double distance2 = this.distance;
                    double distancePrimary2 = this.distancePrimary;
                    double distanceSecondary2 = this.distanceSecondary;
                    Vec3 vecPrimary2 = this.vecPrimary;
                    BlockPos blockPos2 = this.blockPos;
                    List itemsPrimary2 = this.itemsPrimary;
                    HashSet seenSet2 = this.seenSet;
                    double distanceFallback2 = this.distanceFallback;
                    MouseGcdGrid context2 = this.context;
                    Double score2 = this.score;
                    BlockPos blockPosPrimary2 = this.blockPosPrimary;
                    Vec3 vecSecondary2 = this.vecSecondary;
                    boolean enabled2 = this.enabled;
                    boolean enabledPrimary2 = this.enabledPrimary;
                    Function2 functionPrimary2 = this.functionPrimary;
                    int coroutineLabel2 = this.coroutineLabel;
                    Object item;
                    try {
                        MiningNavigationGrid miningNavigationGrid = VeinMiningPlanner.INSTANCE.buildStandGrid(vec2, SiteMiningSession.computeFunctionPrimary(this0), function2);
                        VeinTargetPlan veinTargetPlan = VeinBlockSelector.INSTANCE.computeVeinTargetPlan(miningNavigationGrid, items2, distance2, distancePrimary2, distanceSecondary2, vecPrimary2, blockPos2, itemsPrimary2, seenSet2, SiteMiningSession.computeFunction(this0), distanceFallback2, context2, SiteMiningSession.computeVeinLineOfSightCache(this0), score2, blockPosPrimary2, vecSecondary2, enabled2);
                        item = KotlinResultUtils.of(new SiteMiningSession.DataHolder(miningNavigationGrid, veinTargetPlan, enabledPrimary2, enabledPrimary2 ? VeinReachEvaluator.INSTANCE.resolvePairForContext(miningNavigationGrid, distance2, functionPrimary2) : null, coroutineLabel2, score2));
                    } catch (Throwable throwable) {
                        item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    Throwable ex = KotlinResultUtils.exceptionOrNull(item);
                    if (ex != null) {
                        Throwable ex2 = ex;
                        ex2.printStackTrace();
                    }
                    SiteMiningSession.DataHolder dataHolder = (SiteMiningSession.DataHolder) (KotlinResultUtils.isFailure(item) ? null : item);
                    NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> SiteMiningSessionVecTask.processClientLevel(this.clientLevel, this.functionSecondary, dataHolder)));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            SiteMiningSessionVecTask vecTask2 = new SiteMiningSessionVecTask(this.vec, this.this$0, this.function, this.items, this.distance, this.distancePrimary, this.distanceSecondary, this.vecPrimary, this.blockPos, this.itemsPrimary, this.seenSet, this.distanceFallback, this.context, this.score, this.blockPosPrimary, this.vecSecondary, this.enabled, this.enabledPrimary, this.functionPrimary, this.coroutineLabel, this.clientLevel, this.functionSecondary, continuation);
            vecTask2.receiver = obj;
            return vecTask2;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SiteMiningSessionVecTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processClientLevel(ClientLevel level2, Function1 callback, SiteMiningSession.DataHolder dataHolder) {
            if (MinecraftAccessor.getLevel() == level2) {
                callback.invoke(dataHolder);
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
