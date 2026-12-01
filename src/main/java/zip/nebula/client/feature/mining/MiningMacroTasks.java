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

/** Extracted helper routines for {@link MiningMacroFeature}. */
final class MiningMacroTasks {
    private MiningMacroTasks() {}

    static BlockPos transformBlockPos(MiningMacroFeature self, BlockPos pos, Vec3 vec, BrokenBlockTracker brokenBlockTracker) {
        Object intVal;
        if (MiningMacroFeature.scorePrimary != null) {
            double value = MiningMacroFeature.scorePrimary.doubleValue();
            intVal = self.resolveCountForDistance(value);
        } else {
            intVal = null;
        }
        Integer intVal2 = ((Integer) intVal);
        int idx = MiningVeinRouteSolver.computeCount(MiningMacroFeature.contextFallback.getReach());
        int index = intVal2 != null ? Math.max(pos.getY() - idx, intVal2 - 1) : pos.getY() - idx;
        int index2 = intVal2 != null ? Math.min(pos.getY(), intVal2 + 1) : pos.getY();
        if (index > index2) {
            return null;
        } else {
            int index3 = pos.getX() - 3;
            int index4 = pos.getX() + 3;
            int index5 = pos.getZ() - 3;
            int index6 = pos.getZ() + 3;
            List list = new ArrayList();
            int index7 = index3;
            int index8 = index;
            int index9 = index5;
            int index10 = index4;
            int index11 = index2;
            int index12 = index6;
            CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index7, index8, index9, index10, index11, index12, mutableBlockEntry -> {
                BlockState blockState = mutableBlockEntry.state;
                BlockPos pos2 = mutableBlockEntry.pos;
                if (!MiningMacroFeature.seenSet.contains(pos2) && !brokenBlockTracker.isBroken(pos2) && MiningMacroFeature.INSTANCE.canHandleBlockPosPrimary(pos2, blockState) && MiningMacroFeature.INSTANCE.canHandleBlockPos(pos2, blockState) && MiningMacroFeature.INSTANCE.canHandleBlockPos(pos, pos2, blockState)) {
                    list.add(mutableBlockEntry.toImmutablePos());
                }
            });
            Iterable iterable = list;
            Iterable iterable2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            boolean cmpFlag = false;
            BlockPos cmpPos = (BlockPos) _cmpA1;
            double cmpDoubleVal = (double) cmpPos.getY() - WorldUtils.blockDistance(cmpPos, (pos)) + WorldUtils.distanceFromBlockCenter(cmpPos, (vec));
            Vec3 cmpVec2 = WorldUtils.centerOf(cmpPos);
            double cmpDoubleVal2 = 1.0;
            double cmpDoubleVal3 = cmpDoubleVal;
            int cmpIdx = 0;
            Vec3 cmpVec3 = cmpVec2;
            int cmpIdx2 = (int) cmpDoubleVal2 + 1;
            int cmpX = (int) cmpVec2.x;
            int cmpY = (int) cmpVec2.y;
            int cmpZ = (int) cmpVec2.z;
            double cmpDoubleVal4 = cmpDoubleVal2 * cmpDoubleVal2;
            int cmpIdx3 = cmpX - cmpIdx2;
            int cmpIdx4 = cmpY - cmpIdx2;
            int cmpIdx5 = cmpZ - cmpIdx2;
            int cmpIdx6 = cmpX + cmpIdx2;
            int cmpIdx7 = cmpY + cmpIdx2;
            int cmpIdx8 = cmpZ + cmpIdx2;
            CachedBlockAccessor cmpCachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            final boolean[] cmpFlagBox = new boolean[]{ cmpFlag };
            final int[] cmpIdxBox = new int[]{ cmpIdx };
            final Vec3 cmpVec3Final = cmpVec3;
            final double cmpDoubleVal4Final = cmpDoubleVal4;
            BlockQueryUtil.forEachBlockInBox(cmpCachedBlockAccessor, cmpIdx3, cmpIdx4, cmpIdx5, cmpIdx6, cmpIdx7, cmpIdx8, _c1_mutableBlockEntry -> {
                label170: {
                    BlockState cmpBlockState = _c1_mutableBlockEntry.state;

                    BlockPos cmpPos2 = _c1_mutableBlockEntry.pos;
                    double cmpDoubleVal5 = (double) cmpPos2.getX() + 0.5 - cmpVec3Final.x;
                    double cmpDoubleVal6 = (double) cmpPos2.getY() + 0.5 - cmpVec3Final.y;
                    double cmpDoubleVal7 = (double) cmpPos2.getZ() + 0.5 - cmpVec3Final.z;
                    if (cmpDoubleVal5 * cmpDoubleVal5 + cmpDoubleVal6 * cmpDoubleVal6 + cmpDoubleVal7 * cmpDoubleVal7 <= cmpDoubleVal4Final) {
                        if (!cmpBlockState.getCollisionShape(MinecraftAccessor.getLevel(), cmpPos2).isEmpty()) {
                            cmpFlagBox[0] = true;
                            break label170;
                        }
                    }
                    cmpFlagBox[0] = false;
                }
                if (cmpFlagBox[0]) {
                    cmpIdxBox[0]++;
                }
            });
            cmpFlag = cmpFlagBox[0];
            cmpIdx = cmpIdxBox[0];
            Comparable cmpComparable = cmpDoubleVal3 + (double) cmpIdx + (double) (!(WorldUtils.getBlockStateOrCached(cmpPos).getBlock() instanceof SnowLayerBlock) ? 7 : 0);
            cmpPos = (BlockPos) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            cmpDoubleVal = (double) cmpPos.getY() - WorldUtils.blockDistance(cmpPos, (pos)) + WorldUtils.distanceFromBlockCenter(cmpPos, (vec));
            cmpVec2 = WorldUtils.centerOf(cmpPos);
            cmpDoubleVal2 = 1.0;
            cmpDoubleVal3 = cmpDoubleVal;
            cmpIdx = 0;
            cmpVec3 = cmpVec2;
            cmpIdx2 = (int) cmpDoubleVal2 + 1;
            cmpX = (int) cmpVec2.x;
            cmpY = (int) cmpVec2.y;
            cmpZ = (int) cmpVec2.z;
            cmpDoubleVal4 = cmpDoubleVal2 * cmpDoubleVal2;
            cmpIdx3 = cmpX - cmpIdx2;
            cmpIdx4 = cmpY - cmpIdx2;
            cmpIdx5 = cmpZ - cmpIdx2;
            cmpIdx6 = cmpX + cmpIdx2;
            cmpIdx7 = cmpY + cmpIdx2;
            cmpIdx8 = cmpZ + cmpIdx2;
            cmpCachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            final int[] cmpIdxBox2 = new int[]{ cmpIdx };
            final Vec3 cmpVec3Final2 = cmpVec3;
            final double cmpDoubleVal4Final2 = cmpDoubleVal4;
            BlockQueryUtil.forEachBlockInBox(cmpCachedBlockAccessor, cmpIdx3, cmpIdx4, cmpIdx5, cmpIdx6, cmpIdx7, cmpIdx8, _c1_mutableBlockEntry -> {
                BlockState cmpBlockState2 = _c1_mutableBlockEntry.state;
                BlockPos cmpPos3 = _c1_mutableBlockEntry.pos;
                double cmpDx = (double) cmpPos3.getX() + 0.5 - cmpVec3Final2.x;
                double cmpDy = (double) cmpPos3.getY() + 0.5 - cmpVec3Final2.y;
                double cmpDz = (double) cmpPos3.getZ() + 0.5 - cmpVec3Final2.z;
                if (cmpDx * cmpDx + cmpDy * cmpDy + cmpDz * cmpDz <= cmpDoubleVal4Final2
                        && !cmpBlockState2.getCollisionShape(MinecraftAccessor.getLevel(), cmpPos3).isEmpty()) {
                    cmpIdxBox2[0]++;
                }
            });
            cmpIdx = cmpIdxBox2[0];
            return ComparisonsKt.compareValues(cmpComparable2, cmpDoubleVal3 + (double) cmpIdx + (double) (!(WorldUtils.getBlockStateOrCached(cmpPos).getBlock() instanceof SnowLayerBlock) ? 7 : 0));
        }));
            Iterator it = iterable2.iterator();
            intVal = null;
            while (it.hasNext()) {
                    Object obj = it.next();
                    BlockPos pos3 = (BlockPos) obj;
                    boolean matched;
                    if (MiningMacroFeature.INSTANCE.canHandleBlockPosPrimary(pos3)) {
                        matched = true;
                    } else {
                        brokenBlockTracker.markBroken(pos3);
                        matched = false;
                    }
                    if (!matched) {
                        continue;
                    }
                    intVal = obj;
                    break;
                }
            return (BlockPos)(intVal);
        }
    }

    static void onStart(MiningMacroFeature self, ClientTickEvent.Start start) {
        Object obj = null;
        if (!MineshaftHostBridgeFeature.INSTANCE.shouldEntry(self)) {
            if (MiningMacroFeature.enabled) {
                if (SkyBlockProfileTracker.INSTANCE.isAltActive()) {
                    MiningMacroFeature.enabled = false;
                    boolean flag = SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT && EnterMineshaftsFeature.INSTANCE.isMineshaftsReady();
                    MiningMacroFeature.contextExtra = flag ? SkyBlockProfileTracker.Stage.DWARVEN_MINES : SkyBlockProfileTracker.INSTANCE.getEntry();
                    MiningMacroFeature.scorePrimary = !flag && !self.getRouteMode() && self.getDynamicMode() && self.getStayOnSameY() ? MobHeadTextureUtil.resolveVecForEntity(MinecraftAccessor.getPlayer()).y : null;
                    HotbarSlotStack.INSTANCE.processCount(MiningMacroFeature.index, "mining-pickaxe", ((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.onEnabled(flag)));
                }
            } else if (MiningMacroFeature.ENABLED) {
                if (SkyBlockProfileTracker.INSTANCE.getEntry() == MiningMacroFeature.contextExtra) {
                    self.updateStateResolved();
                    if (self.getUsePickaxeAbility() && PickaxeAbilityManager.INSTANCE.isStateSecondary()) {
                        if (self.isReadySnapshot()) {
                            self.getContextSecondaryAlt().tickMining();
                        }
                    } else {
                        MineshaftCampfireTask mineshaftCampfireTask2 = MiningMacroFeature.mineshaftCampfireTask;
                        if (mineshaftCampfireTask2 != null) {
                            MiningMacroFeature.INSTANCE.applyMineshaftCampfireTask(mineshaftCampfireTask2);
                        } else {
                            GlaciteLanternPlacer.MiningDeployableEntry miningDeployableEntry = MiningMacroFeature.contextActive;
                            if (miningDeployableEntry != null) {
                                MiningMacroFeature.INSTANCE.applyContext(miningDeployableEntry);
                            } else if (!MithrilGourmandHandler.INSTANCE.isRunning() && !self.isReadyParsed()) {
                                if (!self.isReadyCurrent()) {
                                    if (!self.isReadyFormatted()) {
                                        if (!self.isReadyExtra()) {
                                            if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                                                PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                                            } else if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                                                JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                                            } else if (!self.isReadyFiltered()) {
                                                if (!self.getRouteMode()) {
                                                    self.updateStateScoped();
                                                }
                                                if (self.isReadySnapshot()) {
                                                    self.updateStateCurrent();
                                                } else {
                                                    boolean isReadyVerified = self.isReadyVerified();
                                                    if (!isReadyVerified && BlockMiningController.INSTANCE.isEnabledFallback()) {
                                                        BlockMiningController.INSTANCE.applyEnabled(!self.getSneak());
                                                        BlockMiningController.INSTANCE.updateState();
                                                    }
                                                    if (self.getRouteMode() && (MiningMacroFeature.enabledPrimary || !isReadyVerified)) {
                                                        self.updateStateInitial();
                                                    }
                                                    if (!self.getRouteMode() && self.getDynamicMode() && isReadyVerified && MiningMacroFeature.ENABLED_SECONDARY && self.canHandleBlockPosSecondary(MiningMacroFeature.contextCached.getCurrentTarget().getPos())) {
                                                        self.updateStateActive();
                                                    }
                                                    if (!self.getRouteMode() && self.getDynamicMode() && (MiningMacroFeature.ENABLED_SECONDARY || !isReadyVerified)) {
                                                        self.updateStateTracked();
                                                    }
                                                    if (isReadyVerified && !MiningMacroFeature.ENABLED_SECONDARY) {
                                                        if (MiningMacroFeature.enabledPrimary) {
                                                            if (!(RouteExecutor.INSTANCE.getWaypointNodePrimary() instanceof WalkWaypoint)) {
                                                                BlockMiningController.INSTANCE.stopIfRunning();
                                                                MiningMacroFeature.contextCached.clearTargets();
                                                                return;
                                                            }
                                                            RouteExecutor.INSTANCE.stopTask();
                                                            MiningMacroFeature.enabledPrimary = false;
                                                        }
                                                        if (!self.isReadyResolved() && !self.isReadyGrouped() && !self.isReadyDetailed()) {
                                                            if (MiningMacroFeature.index != null && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == MiningMacroFeature.index) {
                                                                MiningTargetController.Target currentTarget = MiningMacroFeature.contextCached.getCurrentTarget();
                                                                if (currentTarget != null) {
                                                                    MiningTargetController.Target target;
                                                                    RouteWaypoint routeWaypoint;
                                                                    boolean matched;
                                                                    BlockPos pos2;
                                                                    MiningTargetController miningTargetController;
                                                                    BlockMiningController.MiningSettings miningSettings;
                                                                    label225: {
                                                                        target = currentTarget;
                                                                        routeWaypoint = self.getRouteMode() ? (RouteWaypoint) CollectionsKt.getOrNull(MiningMacroFeature.miningRoute.getWaypoints(), RouteExecutor.INSTANCE.getPrimaryCount()) : null;
                                                                        obj = BlockMiningController.INSTANCE;
                                                                        pos2 = target.getPos();
                                                                        miningTargetController = MiningMacroFeature.contextCached;
                                                                        miningSettings = MiningMacroFeature.contextFallback;
                                                                        if (routeWaypoint != null) {
                                                                            Boolean allowMovement = routeWaypoint.getAllowMovement();
                                                                            if (allowMovement != null) {
                                                                                matched = allowMovement;
                                                                                break label225;
                                                                            }
                                                                        }
                                                                        matched = MiningMacroFeature.contextFallback.isMovement();
                                                                    }
                                                                    boolean matched2;
                                                                    label220: {
                                                                        if (routeWaypoint != null) {
                                                                            Boolean sneak = routeWaypoint.getSneak();
                                                                            if (sneak != null) {
                                                                                matched2 = sneak;
                                                                                break label220;
                                                                            }
                                                                        }
                                                                        matched2 = MiningMacroFeature.contextFallback.isSneak();
                                                                    }
                                                                    ((BlockMiningController)(obj)).applyBlockPos(pos2, miningTargetController.attachTargetCallbacks(BlockMiningController.MiningSettings.copyWithDefaults(miningSettings, false, 0.0, matched, matched2, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16371, null), target, ((kotlin.jvm.functions.Function1) pos -> MiningMacroFeature.onBlockPos((BlockPos) pos))));
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    static boolean isReadyAlt(MiningMacroFeature self) {
        if (PickaxeAbilityManager.INSTANCE.getState() != PickaxeAbilityManager.Mode.Pickobulus) {
            return self.getContextSecondaryAlt().getNextPlannedBlock() != null && self.isReadyDetailed();
        } else if (self.getUsePickaxeAbility() && MiningMacroFeature.index != null && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == MiningMacroFeature.index && PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, 0, 0.0, 0.0, null, 15, null)) {
            TimeMark timeMark2 = MiningMacroFeature.timeMark;
            if (MiningMacroFeature.timeMark == null) {
                ValueTimeMark valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
                MiningMacroFeature.timeMark = KotlinStdlib.valueTimeMarkBox(val);
                timeMark2 = valueTimeMark;
            }
            TimeMark timeMark3 = timeMark2;
            VeinBreakBatch veinBreakBatch = MiningMacroFeature.contextNext;
            if (veinBreakBatch == null) {
                MiningMacroFeature.tickCounter++;
                if (MiningMacroFeature.tickCounter % 3 != 0) {
                    return false;
                } else if (!self.getContextSecondaryAlt().isWaitingForRecovery() && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark3), VeinReachEvaluator.INSTANCE.getTIMESTAMP_PRIMARY()) < 0) {
                    return false;
                } else {
                    double value = self.getMinPickobulusBlocks().doubleValue() * (1.0 - 0.4 * RangesKt.coerceAtMost(KotlinReflectBridge.Duration_div_LRDsOJo(KotlinStdlib.timeMarkElapsedNow(timeMark3), VeinReachEvaluator.INSTANCE.getTIMESTAMP()), 1.0));
                    double value2;
                    if (MiningMacroFeature.indexPrimary != null) {
                        int idx = MiningMacroFeature.indexPrimary.intValue();
                        value2 = Math.min(value, (double) idx * 0.8);
                    } else {
                        value2 = value;
                    }
                    double value3 = value2;
                    VeinBreakBatch veinBreakBatch2 = VeinReachEvaluator.INSTANCE.resolveContextForVec(MinecraftAccessor.getPlayer().getEyePosition(), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> MiningMacroFeature.matchesMiningMacroFeaturePrimary((MiningMacroFeature) (self), ((BlockPos) _a0), ((BlockState) _a1))));
                    Pair pendingRecoveryPair = self.getContextSecondaryAlt().getPendingRecoveryPair();
                    Pair pair;
                    if (pendingRecoveryPair != null) {
                        Pair pair2 = pendingRecoveryPair;
                        pair = MiningMacroFeature.indexPrimary == null && (double) ((VeinBreakBatch) pair2.getSecond()).getBreakCount() >= value3 ? pair2 : null;
                    } else {
                        pair = null;
                    }
                    Pair pair3 = pair;
                    if (pair3 != null) {
                        double distance = ((Vec3) pair3.getFirst()).distanceTo(MinecraftAccessor.getPlayer().position());
                        if (distance > 0.7 && (double) ((VeinBreakBatch) pair3.getSecond()).getBreakCount() - 1.5 * distance > (double) (veinBreakBatch2 != null ? veinBreakBatch2.getBreakCount() : 0) && self.getContextSecondaryAlt().hasClearLineOfSight((Vec3) pair3.getFirst(), WorldUtils.centerOf(((VeinBreakBatch) pair3.getSecond()).getAnchorPos()))) {
                            MiningMacroFeature.indexPrimary = ((VeinBreakBatch) pair3.getSecond()).getBreakCount();
                            MiningMacroFeature.tickCounter = 2;
                            String macroName2 = self.getMacroName();
                            double value4 = NebulaRuntime.computeDistance(distance, 1);
                            String str = ((VeinBreakBatch) pair3.getSecond()).getAnchorPos().toShortString();
                            int breakCount = ((VeinBreakBatch) pair3.getSecond()).getBreakCount();
                            int index = veinBreakBatch2 != null ? veinBreakBatch2.getBreakCount() : 0;
                            int index2 = breakCount;
                            String text = str;
                            double value5 = value4;
                            NebulaChatLogger.logText(macroName2, "Walking " + value5 + " blocks to throw the Pickobulus at " + text + ": " + index2 + " blocks in its blast against " + index + " from here");
                            return false;
                        }
                    }
                    if (veinBreakBatch2 != null) {
                        VeinBreakBatch veinBreakBatch3 = (double) veinBreakBatch2.getBreakCount() >= value3 ? veinBreakBatch2 : null;
                        if (veinBreakBatch3 != null) {
                            VeinBreakBatch veinBreakBatch4 = veinBreakBatch3;
                            String macroName3 = self.getMacroName();
                            String text2 = veinBreakBatch4.getAnchorPos().toShortString();
                            int breakCount2 = veinBreakBatch4.getBreakCount();
                            double value6 = NebulaRuntime.computeDistance(value3, 0);
                            int index3 = breakCount2;
                            String text3 = text2;
                            NebulaChatLogger.logText(macroName3, "Pickobulus at " + text3 + ": " + index3 + " blocks in its blast, " + value6 + " needed");
                            self.getContextSecondaryAlt().cancelActiveRotation();
                            MiningMacroFeature.contextNext = veinBreakBatch4;
                            MiningMacroFeature.tickCounter = 0;
                            MiningMacroFeature.contextAlt = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(veinBreakBatch4.getAnchorPos(), 6.0), new AimSettings(self.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                            return true;
                        }
                    }
                    return false;
                }
            } else {
                MiningMacroFeature.tickCounter++;
                if (MiningMacroFeature.tickCounter > 30) {
                    NebulaChatLogger.logText(self.getMacroName(), "Could not get the view on " + veinBreakBatch.getAnchorPos().toShortString() + " for the Pickobulus, looking again");
                    self.updateStateDeferred();
                    return false;
                } else if (!(MiningMacroFeature.contextAlt != null) || (!MiningMacroFeature.contextAlt.isStatePrimary())) {
                    return true;
                } else {
                    MiningMacroFeature.contextNext = null;
                    MiningMacroFeature.contextAlt = null;
                    MiningMacroFeature.tickCounter = 0;
                    self.getContextSecondaryAlt().blacklistBrokenBlocks(veinBreakBatch);
                    PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, self.getBlueCheeseSwap(), ((Runnable) MiningMacroFeature::updateStateFallback), null, 4, null);
                    return true;
                }
            }
        } else {
            self.resetState();
            return false;
        }
    }

    static void updateStateScoped(MiningMacroFeature self) {
        Object obj = null;
        MiningTargetController miningTargetController = MiningMacroFeature.contextCached;
        Object currentTargetBlock = self.getContextSecondaryAlt().getCurrentTargetBlock();
        if (currentTargetBlock == null) {
            currentTargetBlock = miningTargetController.getCurrentTargetPos();
        }
        if (currentTargetBlock != null) {
            BlockPos pos = ((BlockPos) currentTargetBlock);
            MiningMacroFeature.blockPos = pos;
        }
        MiningMacroFeature.itemSetPrimary = MiningMacroFeature.contextPending.getContestedBlocks(MiningMacroFeature.blockPos);
        currentTargetBlock = miningTargetController.getCurrentTargetPos();
        if (currentTargetBlock != null) {
            BlockPos pos2 = ((BlockPos) currentTargetBlock);
            if (MiningMacroFeature.itemSetPrimary.contains(pos2)) {
                Iterable claims = MiningMacroFeature.contextPending.getClaims();
                Iterator it = claims.iterator();
                currentTargetBlock = null;
                while (it.hasNext()) {
                        Object item = it.next();
                        VeinContestTracker.VeinClaim veinClaim = (VeinContestTracker.VeinClaim) item;
                        if (!veinClaim.getBlocks().contains(pos2)) {
                            continue;
                        }
                        currentTargetBlock = item;
                        break;
                    }
                String str;
                label41: {
                    Object veinClaim2 = (currentTargetBlock);
                    obj = self.getMacroName();
                    if (veinClaim2 != null) {
                        str = ((VeinContestTracker.VeinClaim) veinClaim2).getPlayerName();
                        if (str != null) {
                            break label41;
                        }
                    }
                    str = "Another player";
                }
                NebulaChatLogger.processTextPrimary(((java.lang.String)(obj)), str + " is mining this vein, moving on.");
                miningTargetController.clearTargets();
            }
        }
    }

    static Vec3 resolveVecForEntity(MiningMacroFeature self, LivingEntity livingEntity, Vec3 vec, double doubleVal) {
        if (!self.canHandleEntity(livingEntity, vec, doubleVal)) {
            return null;
        } else {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            EntityHitResult entityHitResult = hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null;
            if ((entityHitResult != null ? entityHitResult.getEntity() : null) == livingEntity) {
                return entityHitResult.getLocation();
            } else {
                AABB boundingBox = livingEntity.getBoundingBox();
                double value = (boundingBox.minX + boundingBox.maxX) / 2.0;
                double value2 = (boundingBox.minZ + boundingBox.maxZ) / 2.0;
                double value3 = boundingBox.maxY - boundingBox.minY;
                double[] doubleVals = new double[] { 0.5, 0.75, 0.25 };
                double[] doubleVals2 = doubleVals;
                Collection list = new ArrayList(doubleVals.length);
                int idx = 0;
                for (int i = doubleVals.length; idx < i; idx++) {
                    double value4 = doubleVals2[idx];
                    list.add(new Vec3(value, boundingBox.minY + value3 * value4, value2));
                }
                List list2 = (List) list;
                Iterable iterable = list2;
                Iterator it = iterable.iterator();
                Object obj;
                obj = null;
                while (it.hasNext()) {
                        Object item = it.next();
                        Vec3 vec2 = (Vec3) item;
                        HitResult hitResult2 = RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, vec, vec2, doubleVal, doubleVal, null, false, false, null, 240, null);
                        if ((hitResult2 instanceof EntityHitResult ? (hitResult2 instanceof EntityHitResult ? (EntityHitResult) hitResult2 : null).getEntity() : null) != livingEntity) {
                            continue;
                        }
                        obj = item;
                        break;
                    }
                return (Vec3) obj;
            }
        }
    }

    static void clearRuntimeState(MiningMacroFeature self) {
        RouteExecutor.INSTANCE.stopTask();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopTask();
        AutoDrillRefuelTask.INSTANCE.stopTask();
        MithrilGourmandHandler.INSTANCE.stopTask();
        HeatManagementTask.INSTANCE.stopTask();
        if (MiningMacroFeature.contextActive != null) {
            MiningMacroFeature.contextActive.cancelAction();
        }
        MiningMacroFeature.contextActive = null;
        if (MiningMacroFeature.mineshaftCampfireTask != null) {
            MiningMacroFeature.mineshaftCampfireTask.cancelAction();
        }
        MiningMacroFeature.mineshaftCampfireTask = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        MiningMacroFeature.enabledPrimary = false;
        MiningMacroFeature.ENABLED_PRIMARY = false;
        self.updateStateSecondary();
        MiningMacroFeature.itBelongsToAnotherPlayer.processTarget();
        MiningMacroFeature.ENABLED_SECONDARY = false;
        MiningMacroFeature.BLOCK_POS = null;
        MiningMacroFeature.BLOCK_POS_PRIMARY = null;
        if (MiningMacroFeature.activeJob != null) {
            KotlinStdlib.cancelJob(MiningMacroFeature.activeJob, null, 1);
        }
        MiningMacroFeature.activeJob = null;
        self.getContextSecondaryAlt().onBlockBrokenTick();
        self.resetState();
        if (MiningMacroFeature.contextCached != null) {
            MiningMacroFeature.contextCached.resetAll();
        }
        MiningMacroFeature.itemSetPrimary = SetsKt.emptySet();
        MiningMacroFeature.blockPos = null;
        MiningMacroFeature.itemsPrimary = CollectionsKt.emptyList();
        MiningMacroFeature.ENABLED_FALLBACK = false;
        MiningMacroFeature.ENABLED_EXTRA = false;
    }

    static Iterable resolveIterableForContext(MiningTargetController miningTargetController) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        double maxDistance = miningTargetController.getBlockSelector().getMaxDistance();
        List list = new ArrayList();
        Vec3 vec = eyePosition;
        int idx = (int) maxDistance + 1;
        int x = (int) eyePosition.x;
        int y = (int) eyePosition.y;
        int z = (int) eyePosition.z;
        double value = maxDistance * maxDistance;
        int index = x - idx;
        int index2 = y - idx;
        int index3 = z - idx;
        int index4 = x + idx;
        int index5 = y + idx;
        int index6 = z + idx;
        CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
            boolean flag;
            label63: {
                BlockState blockState = mutableBlockEntry.state;

                BlockPos pos = mutableBlockEntry.pos;
                double value2 = (double) pos.getX() + 0.5 - vec.x;
                double value3 = (double) pos.getY() + 0.5 - vec.y;
                double value4 = (double) pos.getZ() + 0.5 - vec.z;
                if (value2 * value2 + value3 * value3 + value4 * value4 <= value) {
                    if (miningTargetController.getBlockSelector().matchesBlock(pos, blockState)) {
                        flag = true;
                        break label63;
                    }
                }
                flag = false;
            }
            if (flag) {
                list.add(mutableBlockEntry.toImmutablePos());
            }
        });
        return list;
    }

    static void onRender3DEvent(MiningMacroFeature self, Render3DEvent render3DEvent) {
        Iterable iterable = MiningMacroFeature.itemsPrimary;
        for (Object item : iterable) {
            Pair pair = (Pair) item;
            BlockPos pos = (BlockPos) pair.component1();
            VeinTargetSelector.Evaluation evaluation = (VeinTargetSelector.Evaluation) pair.component2();
            Color color = evaluation.isFullyUtilized() ? new Color(0, 200, 255) : (evaluation.getNeighborCount() > 0 ? new Color(255, 170, 0) : new Color(255, 50, 50));
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), new Color(color.getRed(), color.getGreen(), color.getBlue(), 35), new Color(color.getRed(), color.getGreen(), color.getBlue(), 100), 0.0, false, false, 24, null);
        }
        if (self.getMiningSpreadHeatmap() && MiningMacroFeature.contextCached != null) {
            Set trackedBlocks = MiningMacroFeature.contextCached.getTrackedBlocks();
            if (trackedBlocks != null) {
                Iterable iterable2 = trackedBlocks;
                for (Object item2 : iterable2) {
                    BlockPos pos2 = (BlockPos) item2;
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2), new Color(255, 100, 0, 65), new Color(255, 100, 0, 160), 0.0, false, false, 24, null);
                }
            }
        }
        BlockPos currentTargetBlock = self.getContextSecondaryAlt().getCurrentTargetBlock();
        if (currentTargetBlock == null) {
            currentTargetBlock = MiningMacroFeature.contextCached != null ? MiningMacroFeature.contextCached.getCurrentTargetPos() : null;
        }
        BlockPos pos3 = currentTargetBlock;
        currentTargetBlock = (BlockPos) CollectionsKt.getOrNull(self.getContextSecondaryAlt().getPlannedBlockPositions(), self.getContextSecondaryAlt().getCurrentTargetBlock() != null ? 1 : 0);
        if (currentTargetBlock == null) {
            currentTargetBlock = MiningMacroFeature.contextCached != null ? MiningMacroFeature.contextCached.getNextTargetPos() : null;
        }
        BlockPos pos4 = currentTargetBlock;
        if (pos3 != null || pos4 != null) {
            if (pos3 != null) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos3), new Color(0, 255, 30, 110), new Color(0, 255, 30, 200), 0.0, false, false, 24, null);
            }
            if (pos4 != null) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos4), new Color(0, 255, 30, 55), new Color(0, 255, 30, 120), 0.0, false, false, 24, null);
            }
        }
    }

    static String resolveCustom(MiningMacroFeature self) {
        return switch(self.getMiningTarget()) {
            case 0 ->
                "Custom";
            case 1 ->
                "Mithril (Low\u2192High)";
            case 2 ->
                "Mithril (High\u2192Low)";
            case 3 ->
                "Mithril (Titanium)";
            case 4 ->
                "Mithril (Titanium, High\u2192Low)";
            case 5 ->
                "Pure Ores";
            case 6 ->
                "Gemstones";
            case 7 ->
                "Glacite";
            case 8 ->
                "Umber";
            case 9 ->
                "Umber (Only High)";
            case 10 ->
                "Tungsten";
            case 11 ->
                "Tungsten (Only High)";
            case 12 ->
                "Umber & Tungsten";
            case 13 ->
                "Umber & Tungsten (Only High)";
            default ->
                "Unknown";
        };
    }

    static boolean isReadyFiltered(MiningMacroFeature self) {
        if (self.getKillGoblins() && !MiningMacroFeature.enabledPrimary && !MiningMacroFeature.ENABLED_SECONDARY && !self.getContextSecondaryAlt().isActivelyMining() && MiningMacroFeature.index != null && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == MiningMacroFeature.index) {
            RouteWaypoint routeWaypoint;
            GoldenGoblinCombatTask goldenGoblinCombatTask;
            boolean flag;
            MiningTargetController miningTargetController;
            label49: {
                routeWaypoint = self.getRouteMode() ? (RouteWaypoint) CollectionsKt.getOrNull(MiningMacroFeature.miningRoute.getWaypoints(), RouteExecutor.INSTANCE.getPrimaryCount()) : null;
                goldenGoblinCombatTask = MiningMacroFeature.itBelongsToAnotherPlayer;
                miningTargetController = MiningMacroFeature.contextCached;
                if (routeWaypoint != null) {
                    Boolean allowMovement = routeWaypoint.getAllowMovement();
                    if (allowMovement != null) {
                        flag = allowMovement;
                        break label49;
                    }
                }
                flag = self.getMovement();
            }
            if (routeWaypoint != null) {
                Boolean sneak = routeWaypoint.getSneak();
                if (sneak != null) {
                    return goldenGoblinCombatTask.hasGoblinTarget(miningTargetController, flag, sneak, self.getRotationDurationMultiplier().doubleValue());
                }
            }
            return goldenGoblinCombatTask.hasGoblinTarget(miningTargetController, flag, self.getSneak(), self.getRotationDurationMultiplier().doubleValue());
        } else {
            MiningMacroFeature.itBelongsToAnotherPlayer.processTarget();
            return false;
        }
    }

    static boolean isReadyExtra(MiningMacroFeature self) {
        if (MiningMacroFeature.entity == null) {
            return false;
        } else {
            LivingEntity livingEntity = MiningMacroFeature.entity;
            Vec3 vec = MiningMacroFeature.computeVec(self, livingEntity, null, 0.0, 6, null);
            if (vec == null) {
                NebulaChatLogger.logText(self.getMacroName(), "Route-blocking entity is gone");
                self.updateStateSecondary();
                return false;
            } else {
                BlockMiningController.INSTANCE.updateState();
                BlockMiningController.INSTANCE.applyEnabled(!self.getSneak());
                double value = MiningMacroFeature.score != null ? MiningMacroFeature.score : RangesKt.coerceIn((vec.y - livingEntity.getBoundingBox().minY) / (double) livingEntity.getBbHeight(), 0.0, 1.0);
                MiningMacroFeature.score = value;
                MiningMacroFeature.contextAux = RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(livingEntity, value, MinecraftAccessor.getPlayer().entityInteractionRange()), new AimSettings(self.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) == livingEntity) {
                    if (!MiningMacroFeature.enabledSecondary) {
                        InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyAttack);
                    }
                    MiningMacroFeature.enabledSecondary = !MiningMacroFeature.enabledSecondary;
                } else {
                    MiningMacroFeature.enabledSecondary = false;
                }
                return true;
            }
        }
    }

    static void updateStateTracked(MiningMacroFeature self) {
        if (!MiningMacroFeature.ENABLED_SECONDARY) {
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            BlockMiningController.INSTANCE.updateState();
        }
        MiningMacroFeature.ENABLED_SECONDARY = true;
        MiningMacroFeature.cachePrimary.invalidateAll();
        boolean flag;
        if (MiningMacroFeature.BLOCK_POS_PRIMARY != null) {
            BlockPos pos = MiningMacroFeature.BLOCK_POS_PRIMARY;
            flag = MiningMacroFeature.itemSetPrimary.contains(pos);
        } else {
            flag = false;
        }
        if (flag) {
            NebulaChatLogger.logText(self.getMacroName(), "Dynamic target " + MiningMacroFeature.BLOCK_POS_PRIMARY + " is in a claimed vein, searching again");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MiningMacroFeature.BLOCK_POS = null;
            MiningMacroFeature.BLOCK_POS_PRIMARY = null;
        }
        if (MiningMacroFeature.BLOCK_POS == null) {
            if (MiningMacroFeature.activeJob == null) {
                MiningMacroFeature.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new MiningMacroRunningDynamicTask(null));
            }
        } else {
            self.updateStateNext();
            self.updateStateLocal();
        }
    }

    static void updateState() {
        if (MiningMacroFeature.ENABLED_PRIMARY) {
            NebulaChatLogger.processTextSecondary(MiningMacroFeature.INSTANCE.getMacroName(), "Failed execute route!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(MiningMacroFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
        } else {
            LivingEntity entity2 = MiningMacroFeature.INSTANCE.getEntity();
            if (entity2 != null) {
                NebulaChatLogger.logText(MiningMacroFeature.INSTANCE.getMacroName(), "Clearing entity blocking route");
                MiningMacroFeature.INSTANCE.updateStateSecondary();
                MiningMacroFeature.entity = entity2;
            } else {
                NebulaChatLogger.logText(MiningMacroFeature.INSTANCE.getMacroName(), "Cleaning up blocks");
                MiningMacroFeature.cache.invalidateAll();
                MiningMacroFeature.seenSet.clear();
                MiningMacroFeature.cachePrimary.invalidateAll();
                MiningMacroFeature.cachePrimary.cleanUp();
            }
            MiningMacroFeature.ENABLED_PRIMARY = true;
            RouteExecutor.INSTANCE.isState();
            MiningMacroFeature.enabledPrimary = false;
            MiningMacroFeature.contextCached.clearTargets();
        }
    }

    static Unit onEnabledPrimary(boolean flag) {
        if (flag && MinecraftAccessor.getInstance().gui.screen() == null) {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (!(hitResult instanceof BlockHitResult)) {
                return Unit.INSTANCE;
            } else {
                BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null);
                BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(blockHitResult.getBlockPos());
                Block block = blockStateOrCached.getBlock();
                String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
                if (MiningMacroFeature.INSTANCE.getCustomTargets().contains(path)) {
                    NebulaChatLogger.processText(path + " is already in the custom targets list.");
                    return Unit.INSTANCE;
                } else {
                    MiningMacroFeature.INSTANCE.setCustomTargets(CollectionsKt.plus(MiningMacroFeature.INSTANCE.getCustomTargets(), path));
                    NebulaChatLogger.processTextInternal("Added " + path + " to custom targets list.");
                    return Unit.INSTANCE;
                }
            }
        } else {
            return Unit.INSTANCE;
        }
    }

    static void updateStateCurrent(MiningMacroFeature self) {
        self.getContextSecondaryAlt().setPaused(self.getUsePickaxeAbility() && PickaxeAbilityManager.INSTANCE.getState() == PickaxeAbilityManager.Mode.Pickobulus && PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, 0, 0.0, 0.0, null, 15, null));
        if (self.getContextSecondaryAlt().isActivelyMining() && self.isReadySummary()) {
            self.getContextSecondaryAlt().tickMining();
        } else {
            if (!self.getContextSecondaryAlt().isActivelyMining()) {
                if (self.isReadyResolved() || self.isReadyGrouped()) {
                    return;
                }
                if (self.getContextSecondaryAlt().getCurrentTargetBlock() == null && (self.isReadyAlt() || self.isReadyShared())) {
                    self.getContextSecondaryAlt().tickMining();
                    return;
                }
            }
            if (MiningMacroFeature.index != null && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == MiningMacroFeature.index) {
                self.getContextSecondaryAlt().advanceMiningCycle();
            } else {
                self.getContextSecondaryAlt().tickMining();
            }
        }
    }

    static boolean isReadyFormatted(MiningMacroFeature self) {
        if (self.getColdManagement() && MiningStatsFetcher.INSTANCE.getCountPrimary() >= self.getColdThreshold().intValue()) {
            if (self.getUseCampfire() && MineshaftCampfireTask.COMPANION.isReady()) {
                if (self.isReadySnapshot() && self.getContextSecondaryAlt().isActivelyMining()) {
                    return false;
                }
                MineshaftCampfireTask mineshaftCampfireTask2 = MineshaftCampfireTask.COMPANION.resolvePortableCampfire(((kotlin.jvm.functions.Function1) (_a0) -> MiningMacroFeature.matchesMiningMacroFeatureAlt((MiningMacroFeature) (self), ((BlockState) _a0))));
                if (mineshaftCampfireTask2 != null) {
                    self.updateStateExtra();
                    MiningMacroFeature.mineshaftCampfireTask = mineshaftCampfireTask2;
                    self.applyMineshaftCampfireTask(mineshaftCampfireTask2);
                    return true;
                }
                NebulaChatLogger.logText(self.getMacroName(), "No block to put the Portable Campfire on, warping instead");
            }
            self.updateStatePending();
            return true;
        } else {
            return false;
        }
    }

    static boolean isReadySummary(MiningMacroFeature self) {
        Vec3 currentAimPoint = self.getContextSecondaryAlt().getCurrentAimPoint();
        if (currentAimPoint == null) {
            return false;
        } else {
            Vec3 vec = currentAimPoint;
            if (self.getPlaceDeployable()) {
                int miningTarget = self.getMiningTarget();
                if (((6 <= miningTarget) && (miningTarget < 14)) && GlaciteLanternPlacer.INSTANCE.getLabel() == null) {
                    Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                    GlaciteLanternPlacer.MiningDeployableEntry miningDeployableEntry = GlaciteLanternPlacer.computeMiningDeployableEntry(GlaciteLanternPlacer.INSTANCE, Rotation.COMPANION.resolveRotationSecondary(eyePosition.add(vec), eyePosition).getYaw(), null, 2, null);
                    if (miningDeployableEntry == null) {
                        return false;
                    }
                    MiningMacroFeature.contextActive = miningDeployableEntry;
                    return true;
                }
            }
            return false;
        }
    }

    static LivingEntity getEntity(MiningMacroFeature self) {
        RouteWaypoint waypointNodePrimary = RouteExecutor.INSTANCE.getWaypointNodePrimary();
        if (waypointNodePrimary == null) {
            return null;
        } else {
            RouteWaypoint routeWaypoint = waypointNodePrimary;
            double value = MinecraftAccessor.getPlayer().entityInteractionRange();
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            HitResult hitResult = RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, eyePosition, WorldUtils.centerOf(routeWaypoint.getPos()), value, value, null, false, false, null, 240, null);
            EntityHitResult entityHitResult = hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null;
            Entity entity2 = entityHitResult != null ? entityHitResult.getEntity() : null;
            LivingEntity livingEntity = entity2 instanceof LivingEntity ? (LivingEntity) entity2 : null;
            if (!(entity2 instanceof LivingEntity)) {
                return null;
            } else {
                LivingEntity livingEntity2 = livingEntity;
                return MiningMacroFeature.INSTANCE.canHandleEntity(livingEntity2, eyePosition, value) ? livingEntity2 : null;
            }
        }
    }

    static void updateStatePrimary() {
        label44: {
            if (MiningMacroFeature.INSTANCE.getSkipWaypointsWithoutAnchors()) {
                int anchorBlocksMode = MiningMacroFeature.INSTANCE.getAnchorBlocksMode();
                if ((!(0 <= anchorBlocksMode) || (anchorBlocksMode >= 2)) && MiningMacroFeature.miningRoute.resolveItems(RouteExecutor.INSTANCE.getPrimaryCount()).isEmpty()) {
                    break label44;
                }
            }
            if (!MiningMacroFeature.INSTANCE.getDontMineOnItemPlaceWaypoint() || !(CollectionsKt.getOrNull(MiningMacroFeature.miningRoute.getWaypoints(), RouteExecutor.INSTANCE.getCount()) instanceof ItemPlaceWaypoint)) {
                MiningMacroFeature.enabledPrimary = false;
            }
        }
        MiningMacroFeature.ENABLED_PRIMARY = false;
        MiningMacroFeature.cache.invalidateAll();
        MiningMacroFeature.contextCached.clearTargets();
    }

    static boolean isReadyGrouped(MiningMacroFeature self) {
        if (!self.getHeatManagement()) {
            return false;
        } else if (!HeatManagementTask.INSTANCE.canHandleCount(self.getHeatTrigger().intValue())) {
            return false;
        } else {
            MiningMacroFeature.ENABLED = false;
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            BlockMiningController.INSTANCE.stopTask();
            RouteExecutor.INSTANCE.stopTask();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            HeatManagementTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, new HeatManagementTask.Settings(self.getHeatTrigger().intValue(), self.getHeatBottleCount().intValue(), ((Runnable) MiningMacroFeature::updateStateFinal)));
            return true;
        }
    }

    static void applyMineshaftCampfireTask(MiningMacroFeature self, MineshaftCampfireTask mineshaftCampfireTask2) {
        if (self.isReadySnapshot()) {
            self.getContextSecondaryAlt().tickMining();
        }
        AbstractHeldItemAction.ActionResult actionResult = mineshaftCampfireTask2.stepAction();
        if (!Objects.equals(actionResult, AbstractHeldItemAction.ActionResult.Working.INSTANCE)) {
            MiningMacroFeature.mineshaftCampfireTask = null;
            if (!(actionResult instanceof AbstractHeldItemAction.ActionResult.Failed)) {
                NebulaChatLogger.logText(self.getMacroName(), "Warmed up at the Portable Campfire");
            } else {
                NebulaChatLogger.logText(self.getMacroName(), "Warping instead of the Portable Campfire: " + ((AbstractHeldItemAction.ActionResult.Failed) actionResult).getWhy());
                self.updateStatePending();
            }
        }
    }

    static boolean canHandleBlockPosPrimary(MiningMacroFeature self, BlockPos pos, BlockState blockState) {
        if (!blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty()) {
            if (MiningMacroFeature.itemSetSecondary.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT())) {
                Block block = blockState.getBlock();
                Block[] blocks = new Block[] { Blocks.SNOW, Blocks.SNOW_BLOCK };
                if (!NebulaRuntime.isPayloadAlt(block, blocks)) {
                    return false;
                }
            }
            if (WorldUtils.getBlockStateOrCached(pos.above()).getCollisionShape(MinecraftAccessor.getLevel(), pos.above()).isEmpty() && WorldUtils.getBlockStateOrCached(pos.above(2)).getCollisionShape(MinecraftAccessor.getLevel(), pos.above(2)).isEmpty() && WorldUtils.getBlockStateOrCached(pos.above(3)).getCollisionShape(MinecraftAccessor.getLevel(), pos.above(3)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    static boolean isReadyShared(MiningMacroFeature self) {
        if (self.getPlaceDeployable()) {
            int miningTarget = self.getMiningTarget();
            if (((6 <= miningTarget) && (miningTarget < 14)) && self.getContextSecondaryAlt().getNextPlannedBlock() != null && GlaciteLanternPlacer.INSTANCE.getLabel() == null) {
                GlaciteLanternPlacer.MiningDeployableEntry miningDeployableEntry = GlaciteLanternPlacer.computeMiningDeployableEntry(GlaciteLanternPlacer.INSTANCE, null, ((kotlin.jvm.functions.Function1) rotation -> MiningMacroFeature.matchesRotation((Rotation) rotation)), 1, null);
                if (miningDeployableEntry == null) {
                    return false;
                }
                MiningMacroFeature.contextActive = miningDeployableEntry;
                self.getContextSecondaryAlt().cancelActiveRotation();
                return true;
            }
        }
        return false;
    }

    static boolean isReadyResolved(MiningMacroFeature self) {
        if (!self.getAutoRefuel()) {
            return false;
        } else if (!AutoDrillRefuelTask.INSTANCE.canHandleCount(self.getFuelThreshold().intValue())) {
            return false;
        } else {
            MiningMacroFeature.ENABLED = false;
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            BlockMiningController.INSTANCE.stopTask();
            RouteExecutor.INSTANCE.stopTask();
            AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, self.resolveContextForTask(((Runnable) MiningMacroFeature::updateStateShared)));
            return true;
        }
    }
}
