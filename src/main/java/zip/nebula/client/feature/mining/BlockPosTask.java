package zip.nebula.client.feature.mining;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.SkyBlockEvents.PickaxeAbilityEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockTargetFilter;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.Direction;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
import zip.nebula.client.feature.mining.commissions.GlaciteLanternPlacer;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.AbstractHeldItemAction;
import zip.nebula.client.feature.mining.core.MiningSessionController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.core.PristineDropTracker;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftCampfireTask;
import zip.nebula.client.feature.mining.vein.solver.MiningVeinController;
import zip.nebula.client.feature.mining.vein.solver.SiteMiningSession;
import zip.nebula.client.feature.mining.vein.solver.VeinBreakBatch;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.feature.mining.vein.solver.VeinReachEvaluator;

public final class BlockPosTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;

        public Object coroutineSlotPrimary;

        public Object coroutineSlotSecondary;

        public Object coroutineSlotFallback;

        public int label;

        public Object receiver;

        public final BlockPos blockPos;

        public final BlockPos blockPosPrimary;

        public BlockPosTask(BlockPos blockPos2, BlockPos blockPosPrimary2, Continuation continuation) {
            super(2, continuation);
            this.blockPos = blockPos2;
            this.blockPosPrimary = blockPosPrimary2;
        }

        // $VF: Handled exception range with multiple entry points by splitting it
        // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
        @Override
        public final Object invokeSuspend(Object obj) {
            Object item;
            label58: {
                Object ex;
                label57: {
                    label62: {
                        CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                        BlockPos pos;
                        BlockPos pos2;
                        switch(this.label) {
                            case 0:
                                ResultKt.throwOnFailure(obj);
                                CoroutineScope scope = receiver2;
                                pos = this.blockPos;
                                pos2 = this.blockPosPrimary;
                                try {
                                    item = scope;
                                    this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                                    this.coroutineSlot = pos;
                                    this.coroutineSlotPrimary = pos2;
                                    this.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(scope);
                                    this.label = 1;
                                    ex = MiningMacroFeature.executeAsync(MiningMacroFeature.INSTANCE, pos, this);
                                } catch (Throwable throwable) {
                                    ex = throwable;
                                    break label57;
                                }
                                if (ex == coroutineSuspended) {
                                    return coroutineSuspended;
                                }
                                break;
                            case 1:
                                boolean flag = false;
                                item = (CoroutineScope) this.coroutineSlotSecondary;
                                pos2 = (BlockPos) this.coroutineSlotPrimary;
                                pos = (BlockPos) this.coroutineSlot;
                                try {
                                    ResultKt.throwOnFailure(obj);
                                    ex = obj;
                                    break;
                                } catch (Throwable throwable2) {
                                    ex = throwable2;
                                    break label57;
                                }
                            case 2:
                                boolean matched = false;
                                boolean matched2 = false;
                                CompletableDeferred coroutineSlotFallback2 = (CompletableDeferred) this.coroutineSlotFallback;
                                BlockPosTask coroutineSlotSecondary2 = (BlockPosTask) this.coroutineSlotSecondary;
                                Pair coroutineSlotPrimary2 = (Pair) this.coroutineSlotPrimary;
                                item = (CoroutineScope) this.coroutineSlot;
                                try {
                                    ResultKt.throwOnFailure(obj);
                                    break label62;
                                } catch (Throwable throwable3) {
                                    ex = throwable3;
                                    break label57;
                                }
                            default:
                                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        try {
                            Object pair = (ex);
                            CompletableDeferred completableDeferred = KotlinReflectBridge.CompletableDeferredKt_CompletableDeferred$default(null, 1, null);
                            NebulaRuntime.processCompletionCallbackPrimary(new BlockPosTask.CompletableDeferredHolder(completableDeferred, pos2, pos, ((Pair) pair)));
                            this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.coroutineSlot = SpillingKt.nullOutSpilledVariable(item);
                            this.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(pair);
                            this.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(this);
                            this.coroutineSlotFallback = SpillingKt.nullOutSpilledVariable(completableDeferred);
                            this.label = 2;
                            ex = completableDeferred.await(this);
                        } catch (Throwable throwable4) {
                            ex = throwable4;
                            break label57;
                        }
                        if (ex == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    try {
                        item = KotlinResultUtils.of(Unit.INSTANCE);
                        break label58;
                    } catch (Throwable throwable5) {
                        ex = throwable5;
                    }
                }
                Throwable ex2 = ((Throwable) ex);
                item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            }
            Throwable ex3 = KotlinResultUtils.exceptionOrNull(item);
            if (ex3 != null) {
                Throwable ex4 = ex3;
                ex4.printStackTrace();
                MiningMacroFeature.setActiveJob(null);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            BlockPosTask blockPosTask = new BlockPosTask(this.blockPos, this.blockPosPrimary, continuation);
            blockPosTask.receiver = obj;
            return blockPosTask;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((BlockPosTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class CompletableDeferredHolder implements Runnable {

            public final CompletableDeferred completableDeferred;

            public final BlockPos blockPos;

            public final BlockPos blockPosPrimary;

            public final Pair pair;

            public CompletableDeferredHolder(CompletableDeferred completableDeferred2, BlockPos blockPos2, BlockPos blockPosPrimary2, Pair pair2) {
                this.completableDeferred = completableDeferred2;
                this.blockPos = blockPos2;
                this.blockPosPrimary = blockPosPrimary2;
                this.pair = pair2;
            }

            @Override
            public final void run() {
                CompletableDeferred completableDeferred2 = this.completableDeferred;
                if (MiningMacroFeature.getActiveJob() != null) {
                    MiningMacroFeature.setActiveJob(null);
                }
                completableDeferred2.complete(Unit.INSTANCE);
            }
        }
    }
