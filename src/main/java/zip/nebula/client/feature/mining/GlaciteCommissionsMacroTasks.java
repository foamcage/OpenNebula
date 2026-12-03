package zip.nebula.client.feature.mining;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.GlaciteCommissionsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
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
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.Direction;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
import zip.nebula.client.feature.mining.commissions.GlaciteCommissionsHud;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;

/** Extracted helper routines for {@link GlaciteCommissionsMacroFeature}. */
final class GlaciteCommissionsMacroTasks {
    private GlaciteCommissionsMacroTasks() {}

    static void resetStatePrimary(GlaciteCommissionsMacroFeature self) {
        RouteWaypoint routeWaypoint = null;
        Object obj = null;
        self.processTargetDirect();
        if (!self.getUsePickaxeAbility() || !PickaxeAbilityManager.INSTANCE.isStateSecondary()) {
            if (CooldownTimer.hasElapsedWithDefaults(GlaciteCommissionsMacroFeature.cooldownTimer, false, 1, null)) {
                Iterable iterable = self.resolveItemsPrimary();
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = iterable.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object item = it.next();
                        Pair pair = (Pair) item;
                        if (Objects.equals(pair.getSecond(), "COMPLETE")) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (flag) {
                    NebulaChatLogger.processTextInternal("Commission complete!");
                    self.clearRuntimeState();
                    GlaciteCommissionsMacroFeature.cooldownTimer.reset();
                    GlaciteCommissionsMacroFeature.items = null;
                    GlaciteCommissionsMacroFeature.alternateCount = -1;
                    if (MiningStatsFetcher.INSTANCE.getCountPrimary() >= self.getColdThreshold().intValue()) {
                        self.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
                        self.processActionCallbackPrimary(((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetChecked));
                    } else {
                        self.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
                    }
                    return;
                }
            }
            if (self.isHiddenInRoutesMode()) {
                GlaciteCommissionsMacroFeature.extendedCount++;
                if (GlaciteCommissionsMacroFeature.extendedCount >= 5) {
                    NebulaChatLogger.processTextPrimary(self.getMacroName(), "Stuck inside a block! Warping to camp to escape...");
                    self.clearRuntimeState();
                    GlaciteCommissionsMacroFeature.extendedCount = 0;
                    self.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
                    self.processActionCallbackPrimary(((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetCompact));
                }
            } else {
                GlaciteCommissionsMacroFeature.extendedCount = 0;
                if (!self.hasValidTargetEntity()) {
                    if (!self.hasStatePrimary()) {
                        if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                            PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                        } else if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                            JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                        } else if (!self.hasPendingCorpseOrCommission()) {
                            if (!self.getRoutesMode()) {
                                self.resetStateSecondary();
                            }
                            boolean hasAvailableGlaciteRoute = self.hasAvailableGlaciteRoute();
                            if (!hasAvailableGlaciteRoute && BlockMiningController.INSTANCE.isEnabledFallback()) {
                                boolean matched = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
                                BlockMiningController.INSTANCE.applyEnabled(!matched);
                                BlockMiningController.INSTANCE.updateState();
                            }
                            if (self.getRoutesMode() && GlaciteCommissionsMacroFeature.routeData != null && (GlaciteCommissionsMacroFeature.secondaryEnabled || !hasAvailableGlaciteRoute)) {
                                self.processTargetInternal();
                            }
                            if (!self.getRoutesMode() && hasAvailableGlaciteRoute && GlaciteCommissionsMacroFeature.extendedEnabled && self.isGlacite(GlaciteCommissionsMacroFeature.goblinTarget.getCurrentTarget().getPos())) {
                                self.logTarget();
                            }
                            if (!self.getRoutesMode() && (GlaciteCommissionsMacroFeature.extendedEnabled || !hasAvailableGlaciteRoute)) {
                                self.processTargetAlternate();
                            }
                            if (hasAvailableGlaciteRoute && !GlaciteCommissionsMacroFeature.extendedEnabled) {
                                if (GlaciteCommissionsMacroFeature.secondaryEnabled) {
                                    if (!(RouteExecutor.INSTANCE.getWaypointNodePrimary() instanceof WalkWaypoint)) {
                                        BlockMiningController.INSTANCE.stopIfRunning();
                                        return;
                                    }
                                    RouteExecutor.INSTANCE.stopTask();
                                    GlaciteCommissionsMacroFeature.secondaryEnabled = false;
                                }
                                if (!self.needsAutoDrillRefuel()) {
                                    if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == GlaciteCommissionsMacroFeature.count) {
                                        if (self.getUsePickaxeAbility() && PickaxeAbilityManager.INSTANCE.isCount(self.getMinPickobulusBlocks().intValue(), self.getMinManaPercent().doubleValue() / 100.0, (GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getReach() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getReach()).doubleValue(), ((kotlin.jvm.functions.Function1) blockState -> GlaciteCommissionsMacroFeature.isBlockStatePrimary((BlockState) blockState)))) {
                                            PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, self.getBlueCheeseSwap(), ((Runnable) GlaciteCommissionsMacroFeature::processTargetFallback), null, 4, null);
                                        } else {
                                            MiningTargetController.Target currentTarget = GlaciteCommissionsMacroFeature.goblinTarget.getCurrentTarget();
                                            if (currentTarget != null) {
                                                MiningTargetController.Target target;
                                                target = currentTarget;
                                                label194: if (self.getRoutesMode()) {
                                                    if (GlaciteCommissionsMacroFeature.routeData != null) {
                                                        List waypoints = GlaciteCommissionsMacroFeature.routeData.getWaypoints();
                                                        if (waypoints != null) {
                                                            routeWaypoint = (RouteWaypoint) CollectionsKt.getOrNull(waypoints, RouteExecutor.INSTANCE.getPrimaryCount());
                                                            break label194;
                                                        }
                                                    }
                                                    routeWaypoint = null;
                                                } else {
                                                    routeWaypoint = null;
                                                }
                                                RouteWaypoint routeWaypoint2;
                                                boolean matched2;
                                                BlockPos pos2;
                                                MiningTargetController miningTargetController;
                                                BlockMiningController.MiningSettings miningSettings;
                                                label188: {
                                                    routeWaypoint2 = routeWaypoint;
                                                    obj = BlockMiningController.INSTANCE;
                                                    pos2 = target.getPos();
                                                    miningTargetController = GlaciteCommissionsMacroFeature.goblinTarget;
                                                    miningSettings = GlaciteCommissionsMacroFeature.secondaryNestedState;
                                                    if (miningSettings == null) {
                                                        miningSettings = GlaciteCommissionsMacroFeature.buildActiveMiningSettings();
                                                        GlaciteCommissionsMacroFeature.secondaryNestedState = miningSettings;
                                                    }
                                                    if (routeWaypoint2 != null) {
                                                        Boolean allowMovement = routeWaypoint2.getAllowMovement();
                                                        if (allowMovement != null) {
                                                            matched2 = allowMovement;
                                                            break label188;
                                                        }
                                                    }
                                                    matched2 = miningSettings.isMovement();
                                                }
                                                boolean matched3;
                                                label183: {
                                                    if (routeWaypoint2 != null) {
                                                        Boolean sneak = routeWaypoint2.getSneak();
                                                        if (sneak != null) {
                                                            matched3 = sneak;
                                                            break label183;
                                                        }
                                                    }
                                                    matched3 = miningSettings.isSneak();
                                                }
                                                ((BlockMiningController)(obj)).applyBlockPos(pos2, miningTargetController.attachTargetCallbacks(BlockMiningController.MiningSettings.copyWithDefaults(miningSettings, false, 0.0, matched2, matched3, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16371, null), target, ((kotlin.jvm.functions.Function1) pos -> GlaciteCommissionsMacroFeature.resolveBlockPos((BlockPos) pos))));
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

    static BlockPos resolveBlockPos(GlaciteCommissionsMacroFeature self, BlockPos pos, Vec3 vec, BrokenBlockTracker brokenBlockTracker) {
        int idx = MiningVeinRouteSolver.computeCount(GlaciteCommissionsMacroFeature.secondaryNestedState.getReach());
        int index = pos.getX() - 3;
        int index2 = pos.getX() + 3;
        int index3 = pos.getY() - idx;
        int y = pos.getY();
        int index4 = pos.getZ() - 3;
        int index5 = pos.getZ() + 3;
        List list = new ArrayList();
        int index6 = index;
        int index7 = index3;
        int index8 = index4;
        int index9 = index2;
        int index10 = y;
        int index11 = index5;
        CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index6, index7, index8, index9, index10, index11, mutableBlockEntry -> {
            BlockState blockState = mutableBlockEntry.state;
            BlockPos pos2 = mutableBlockEntry.pos;
            if (!GlaciteCommissionsMacroFeature.seenSet.contains(pos2) && !brokenBlockTracker.isBroken(pos2) && GlaciteCommissionsMacroFeature.INSTANCE.isBlockPosPrimary(pos2, blockState) && GlaciteCommissionsMacroFeature.INSTANCE.isBlockPos(pos, pos2, blockState)) {
                list.add(mutableBlockEntry.toImmutablePos());
            }
        });
        Iterable iterable = list;
        Iterable iterable2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            boolean cmpFlag = false;
            BlockPos cmpPos = (BlockPos) _cmpA1;
            double cmpDoubleVal = (double) cmpPos.getY() - WorldUtils.blockDistance(cmpPos, (pos)) + WorldUtils.distanceFromBlockCenter(cmpPos, (vec));
            Vec3 cmpVec = WorldUtils.centerOf(cmpPos);
            double cmpDoubleVal2 = 1.8;
            double cmpDoubleVal3 = cmpDoubleVal;
            int cmpIdx = 0;
            Vec3 cmpVec2 = cmpVec;
            int cmpIdx2 = (int) cmpDoubleVal2 + 1;
            int cmpX = (int) cmpVec.x;
            int cmpY = (int) cmpVec.y;
            int cmpZ = (int) cmpVec.z;
            double cmpDoubleVal4 = cmpDoubleVal2 * cmpDoubleVal2;
            int cmpIdx3 = cmpX - cmpIdx2;
            int cmpIdx4 = cmpY - cmpIdx2;
            int cmpIdx5 = cmpZ - cmpIdx2;
            int cmpIdx6 = cmpX + cmpIdx2;
            int cmpIdx7 = cmpY + cmpIdx2;
            int cmpIdx8 = cmpZ + cmpIdx2;
            CachedBlockAccessor cmpCachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            int cmpIdx9 = cmpIdx3 >> 4;
            int cmpIdx10 = cmpIdx6 >> 4;
            int cmpIdx11 = cmpIdx5 >> 4;
            int cmpIdx12 = cmpIdx8 >> 4;
            int cmpIdx13 = cmpIdx4 >> 4;
            int cmpIdx14 = cmpIdx7 >> 4;
            int cmpIdx15 = cmpIdx13;
            final boolean[] cmpFlagBox = new boolean[]{ cmpFlag };
            final int[] cmpIdxBox = new int[]{ cmpIdx };
            final zip.nebula.client.util.world.CachedBlockAccessor cmpCachedBlockAccessorFinal = cmpCachedBlockAccessor;
            final Vec3 cmpVec2Final = cmpVec2;
            final double cmpDoubleVal4Final = cmpDoubleVal4;
            BlockQueryUtil.forEachBlockInBox(cmpCachedBlockAccessor, cmpIdx3, cmpIdx4, cmpIdx5, cmpIdx6, cmpIdx7, cmpIdx8, _c1_mutableBlockEntry -> {
                label156: {
                    BlockState cmpBlockState = _c1_mutableBlockEntry.state;

                    BlockPos cmpPos2 = _c1_mutableBlockEntry.pos;
                    double cmpDoubleVal5 = (double) cmpPos2.getX() + 0.5 - cmpVec2Final.x;
                    double cmpDoubleVal6 = (double) cmpPos2.getY() + 0.5 - cmpVec2Final.y;
                    double cmpDoubleVal7 = (double) cmpPos2.getZ() + 0.5 - cmpVec2Final.z;
                    if (cmpDoubleVal5 * cmpDoubleVal5 + cmpDoubleVal6 * cmpDoubleVal6 + cmpDoubleVal7 * cmpDoubleVal7 <= cmpDoubleVal4Final) {
                        if (!cmpBlockState.getCollisionShape(MinecraftAccessor.getLevel(), cmpPos2).isEmpty()) {
                            cmpFlagBox[0] = true;
                            break label156;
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
            Comparable cmpComparable = cmpDoubleVal3 + (double) cmpIdx;
            cmpPos = (BlockPos) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            cmpDoubleVal = (double) cmpPos.getY() - WorldUtils.blockDistance(cmpPos, (pos)) + WorldUtils.distanceFromBlockCenter(cmpPos, (vec));
            cmpVec = WorldUtils.centerOf(cmpPos);
            cmpDoubleVal2 = 1.8;
            cmpDoubleVal3 = cmpDoubleVal;
            cmpIdx = 0;
            cmpVec2 = cmpVec;
            cmpIdx2 = (int) cmpDoubleVal2 + 1;
            cmpX = (int) cmpVec.x;
            cmpY = (int) cmpVec.y;
            cmpZ = (int) cmpVec.z;
            cmpDoubleVal4 = cmpDoubleVal2 * cmpDoubleVal2;
            cmpIdx3 = cmpX - cmpIdx2;
            cmpIdx4 = cmpY - cmpIdx2;
            cmpIdx5 = cmpZ - cmpIdx2;
            cmpIdx6 = cmpX + cmpIdx2;
            cmpIdx7 = cmpY + cmpIdx2;
            cmpIdx8 = cmpZ + cmpIdx2;
            cmpCachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            final int[] cmpIdxBox2 = new int[]{ cmpIdx };
            final Vec3 cmpVec2Final2 = cmpVec2;
            final double cmpDoubleVal4Final2 = cmpDoubleVal4;
            BlockQueryUtil.forEachBlockInBox(cmpCachedBlockAccessor, cmpIdx3, cmpIdx4, cmpIdx5, cmpIdx6, cmpIdx7, cmpIdx8, _c1_mutableBlockEntry -> {
                BlockState cmpBlockState2 = _c1_mutableBlockEntry.state;
                BlockPos cmpPos3 = _c1_mutableBlockEntry.pos;
                double cmpDx = (double) cmpPos3.getX() + 0.5 - cmpVec2Final2.x;
                double cmpDy = (double) cmpPos3.getY() + 0.5 - cmpVec2Final2.y;
                double cmpDz = (double) cmpPos3.getZ() + 0.5 - cmpVec2Final2.z;
                if (cmpDx * cmpDx + cmpDy * cmpDy + cmpDz * cmpDz <= cmpDoubleVal4Final2
                        && !cmpBlockState2.getCollisionShape(MinecraftAccessor.getLevel(), cmpPos3).isEmpty()) {
                    cmpIdxBox2[0]++;
                }
            });
            cmpIdx = cmpIdxBox2[0];
            return ComparisonsKt.compareValues(cmpComparable2, cmpDoubleVal3 + (double) cmpIdx);
        }));
        Iterator it = iterable2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                BlockPos pos3 = (BlockPos) item;
                boolean matched;
                if (GlaciteCommissionsMacroFeature.INSTANCE.isBlockPos(pos3)) {
                    matched = true;
                } else {
                    brokenBlockTracker.markBroken(pos3);
                    matched = false;
                }
                if (!matched) {
                    continue;
                }
                obj = item;
                break;
            }
        return (BlockPos) obj;
    }

    static boolean isHoldingValidMiningTool(GlaciteCommissionsMacroFeature self) {
        int idx;
        if (NebulaRuntime.valueWithDefaultsAlt(NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getInventory().getSelectedItem().getHoverName().getString()), GlaciteCommissionsMacroFeature.optimizeMiningSpreadSetting, false, 2, null)) {
            idx = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        } else {
            Integer intVal = SkyBlockMenuHelper.INSTANCE.findCountSecondary(GlaciteCommissionsMacroFeature.optimizeMiningSpreadSetting);
            if (intVal == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "No pickaxe found in hotbar!");
                return false;
            }
            idx = intVal;
        }
        GlaciteCommissionsMacroFeature.count = idx;
        Integer intVal2;
        if (self.getAutoRodSwap()) {
            Iterable intRange = new IntRange(0, 8);
            Iterator it = intRange.iterator();
            intVal2 = null;
            while (it.hasNext()) {
                Object obj = it.next();
                int index = ((Number) obj).intValue();
                if (MinecraftAccessor.getPlayer().getInventory().getItem(index).getItem() instanceof FishingRodItem) {
                    intVal2 = (Integer) obj;
                    break;
                }
            }
            if (intVal2 == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Auto Rod Swap requires a fishing rod in your hotbar!");
                return false;
            }
        } else {
            intVal2 = null;
        }
        GlaciteCommissionsMacroFeature.index = intVal2;
        if (self.getAutoDrillSwap()) {
            String[] strs = new String[] { "Drill" };
            intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
            if (intVal2 == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Auto Drill Swap requires a drill in your hotbar!");
                return false;
            }
        } else {
            intVal2 = null;
        }
        GlaciteCommissionsMacroFeature.primaryIndex = intVal2;
        String[] strs2 = new String[] { "ROYAL_PIGEON" };
        intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCount(strs2);
        if (intVal2 == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "No royal pigeon found in hotbar!");
            return false;
        } else {
            GlaciteCommissionsMacroFeature.secondaryIndex = intVal2;
            GlaciteCommissionsMacroFeature.secondaryNestedState = GlaciteCommissionsMacroFeature.buildActiveMiningSettings();
            return true;
        }
    }

    static void resetStateSecondary(GlaciteCommissionsMacroFeature self) {
        Object obj = null;
        if (GlaciteCommissionsMacroFeature.goblinTarget != null) {
            MiningTargetController miningTargetController = GlaciteCommissionsMacroFeature.goblinTarget;
            Object currentTargetPos = miningTargetController.getCurrentTargetPos();
            if (currentTargetPos != null) {
                BlockPos pos = ((BlockPos) currentTargetPos);
                GlaciteCommissionsMacroFeature.secondaryBlockPos = pos;
            }
            GlaciteCommissionsMacroFeature.primaryItemSet = GlaciteCommissionsMacroFeature.alternateClientClass.getContestedBlocks(GlaciteCommissionsMacroFeature.secondaryBlockPos);
            currentTargetPos = miningTargetController.getCurrentTargetPos();
            if (currentTargetPos != null) {
                BlockPos pos2 = ((BlockPos) currentTargetPos);
                if (GlaciteCommissionsMacroFeature.primaryItemSet.contains(pos2)) {
                    Iterable claims = GlaciteCommissionsMacroFeature.alternateClientClass.getClaims();
                    Iterator it = claims.iterator();
                    currentTargetPos = null;
                    while (it.hasNext()) {
                            Object item = it.next();
                            VeinContestTracker.VeinClaim veinClaim = (VeinContestTracker.VeinClaim) item;
                            if (!veinClaim.getBlocks().contains(pos2)) {
                                continue;
                            }
                            currentTargetPos = item;
                            break;
                        }
                    String str;
                    label43: {
                        Object veinClaim2 = (currentTargetPos);
                        obj = self.getMacroName();
                        if (veinClaim2 != null) {
                            str = ((VeinContestTracker.VeinClaim) veinClaim2).getPlayerName();
                            if (str != null) {
                                break label43;
                            }
                        }
                        str = "Another player";
                    }
                    NebulaChatLogger.processTextPrimary(((java.lang.String)(obj)), str + " is mining this vein, moving on.");
                    miningTargetController.clearTargets();
                }
            }
        }
    }

    static void processTargetChecked(GlaciteCommissionsMacroFeature self) {
        RouteOptionSetting routeOptionSetting = (RouteOptionSetting) GlaciteCommissionsMacroFeature.primaryLookupMap.get(GlaciteCommissionsMacroFeature.currentGemstoneType);
        if (routeOptionSetting == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unknown gemstone type: " + GlaciteCommissionsMacroFeature.currentGemstoneType);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
        } else {
            RouteOptionSetting routeOptionSetting2 = routeOptionSetting;
            NamedSettingOption value2 = (NamedSettingOption) routeOptionSetting2.getValue();
            if (value2 == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Commission route \"" + routeOptionSetting2.getSelectedOptionName() + "\" not found");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            } else {
                NamedSettingOption namedSettingOption = value2;
                RouteBase routeBase;
                switch ((Object) (namedSettingOption)) {
                   case zip.nebula.client.feature.routes.engine.RouteBase _ -> {
      routeBase = (RouteBase) namedSettingOption;
                   }
                   case zip.nebula.client.feature.routes.engine.MultiRoute _ -> {
      if (GlaciteCommissionsMacroFeature.alternateCount == -1) {
                            GlaciteCommissionsMacroFeature.alternateCount = 0;
                        }
      self.processBlockPos(((RouteWaypoint) CollectionsKt.last(((RouteBase) ((MultiRoute) namedSettingOption).getRoutes().get(GlaciteCommissionsMacroFeature.alternateCount)).getWaypoints())).getPos());
      if (GlaciteCommissionsMacroFeature.alternateCount >= ((MultiRoute) namedSettingOption).getRoutes().size()) {
                            NebulaChatLogger.processTextPrimary(self.getMacroName(), "Out of spots, swapping lobby...");
                            GlaciteCommissionsMacroFeature.alternateCount = 0;
                            RouteExecutor.INSTANCE.stopTask();
                            SkyblockMacroBase.swapLobbyWithDefaults(self, null, null, null, 7, null);
                            return;
                        }
      routeBase = (RouteBase) ((MultiRoute) namedSettingOption).getRoutes().get(GlaciteCommissionsMacroFeature.alternateCount);
                   }
                   case null, default -> {
      throw new NoWhenBranchMatchedException();
                   }
                }
                RouteBase routeBase2 = routeBase;
                GlaciteCommissionsMacroFeature.currentRouteDisplayName = KotlinStringUtils.substringAfterLast(routeBase2.getDisplayName(), "/");
                NamedSettingOption namedSettingOption2 = routeBase2;
                RotationSettings rotationSettings = new RotationSettings(self.getRotationDurationMultiplier().doubleValue());
                EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings = new EtherwarpExecutorTask.EtherwarpSettings(rotationSettings, false);
                Runnable task = GlaciteCommissionsMacroFeature::processTargetExtended;
                Runnable task2 = GlaciteCommissionsMacroFeature::logFailedTo;
                RouteExecutor.INSTANCE.processTargetPrimary(namedSettingOption2, new RouteExecutor.RouteExecutorSettings(true, true, etherwarpSettings, task, task2));
            }
        }
    }

    static boolean hasPendingCorpseOrCommission(GlaciteCommissionsMacroFeature self) {
        boolean flag = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getKillGoblins() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getKillGoblins();
        if (flag && !GlaciteCommissionsMacroFeature.secondaryEnabled && !GlaciteCommissionsMacroFeature.extendedEnabled && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == GlaciteCommissionsMacroFeature.count) {
            RouteWaypoint routeWaypoint;
            label78: if (self.getRoutesMode()) {
                if (GlaciteCommissionsMacroFeature.routeData != null) {
                    List waypoints = GlaciteCommissionsMacroFeature.routeData.getWaypoints();
                    if (waypoints != null) {
                        routeWaypoint = (RouteWaypoint) CollectionsKt.getOrNull(waypoints, RouteExecutor.INSTANCE.getPrimaryCount());
                        break label78;
                    }
                }
                routeWaypoint = null;
            } else {
                routeWaypoint = null;
            }
            RouteWaypoint routeWaypoint2;
            boolean matched;
            Number number;
            boolean matched2;
            label71: {
                routeWaypoint2 = routeWaypoint;
                boolean matched3 = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getMovement() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getMovement();
                matched = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
                number = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getMinerRotationDurationMultiplier() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getMinerRotationDurationMultiplier();
                if (routeWaypoint2 != null) {
                    Boolean allowMovement = routeWaypoint2.getAllowMovement();
                    if (allowMovement != null) {
                        matched2 = allowMovement;
                        break label71;
                    }
                }
                matched2 = matched3;
            }
            if (routeWaypoint2 != null) {
                Boolean sneak = routeWaypoint2.getSneak();
                if (sneak != null) {
                    return GlaciteCommissionsMacroFeature.itBelongsToAnotherPlayer.hasGoblinTarget(GlaciteCommissionsMacroFeature.goblinTarget, matched2, sneak, number.doubleValue());
                }
            }
            return GlaciteCommissionsMacroFeature.itBelongsToAnotherPlayer.hasGoblinTarget(GlaciteCommissionsMacroFeature.goblinTarget, matched2, matched, number.doubleValue());
        } else {
            GlaciteCommissionsMacroFeature.itBelongsToAnotherPlayer.processTarget();
            return false;
        }
    }

    static Vec3 resolvePosition(GlaciteCommissionsMacroFeature self, LivingEntity livingEntity, Vec3 vec, double doubleVal) {
        if (!self.isTargetEntity(livingEntity, vec, doubleVal)) {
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

    static Iterable resolveIterable(MiningTargetController miningTargetController) {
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

    static void processTargetSecondary(GlaciteCommissionsMacroFeature self) {
        if (self.getTextPrimary().length() == 0) {
            self.processFactor(0.0F);
        } else {
            List list = self.resolveItemsPrimary();
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    Pair pair = (Pair) item;
                    if (!Objects.equals(pair.getFirst(), GlaciteCommissionsMacroFeature.INSTANCE.getTextPrimary())) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            Pair pair2 = (Pair) obj;
            float amount;
            if (pair2 == null) {
                amount = self.getFactor();
            } else if (Objects.equals(pair2.getSecond(), "COMPLETE")) {
                amount = 1.0F;
            } else if (((String) pair2.getSecond()).endsWith("%")) {
                Float amount2 = StringsKt.toFloatOrNull(StringsKt.removeSuffix((String) pair2.getSecond(), "%"));
                amount = amount2 != null ? amount2 / 100.0F : 0.0F;
            } else {
                amount = 0.0F;
            }
            self.processFactor(amount);
        }
    }

    static String getText(GlaciteCommissionsMacroFeature self) {
        String fightingPrimal = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
        if (fightingPrimal == null) {
            fightingPrimal = JerryHandlerFeature.INSTANCE.getKillingJerry();
            if (fightingPrimal == null) {
                switch(self.resolveTargetDetailed()) {
                    case Start:
                        fightingPrimal = "Starting...";
                        break;
                    case OpenCommissions:
                        fightingPrimal = "Opening commissions";
                        break;
                    case CheckOutCommissions:
                        fightingPrimal = "Checking commissions";
                        break;
                    case UpgradeHotm:
                        fightingPrimal = "Upgrading HOTM";
                        break;
                    case GoToCommission:
                        fightingPrimal = "Traveling to area";
                        break;
                    case DoCommission:
                        fightingPrimal = "Mining";
                        break;
                    case Idle:
                        fightingPrimal = "Idle";
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
        return fightingPrimal;
    }

    static void processTargetAlternate(GlaciteCommissionsMacroFeature self) {
        if (!GlaciteCommissionsMacroFeature.extendedEnabled) {
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            BlockMiningController.INSTANCE.updateState();
            if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Dwarven Base Camp") && MinecraftAccessor.getPlayer().getZ() < 221.0) {
                self.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
                PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(new BlockPos(0, 120, 227)), self.getTravelConfig(), new PathfindingEngine.Settings(((Runnable) GlaciteCommissionsMacroFeature::processTargetPrimary), ((kotlin.jvm.functions.Function1) str -> GlaciteCommissionsMacroFeature.findFailedTo((java.lang.String) str))), null, 8, null);
                return;
            }
        }
        GlaciteCommissionsMacroFeature.extendedEnabled = true;
        GlaciteCommissionsMacroFeature.primaryEntryCache.invalidateAll();
        boolean flag;
        if (GlaciteCommissionsMacroFeature.primaryBlockPos != null) {
            BlockPos pos = GlaciteCommissionsMacroFeature.primaryBlockPos;
            flag = GlaciteCommissionsMacroFeature.primaryItemSet.contains(pos);
        } else {
            flag = false;
        }
        if (flag) {
            NebulaChatLogger.logText(self.getMacroName(), "Dynamic target " + GlaciteCommissionsMacroFeature.primaryBlockPos + " is in a claimed vein, searching again");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            GlaciteCommissionsMacroFeature.blockPos = null;
            GlaciteCommissionsMacroFeature.primaryBlockPos = null;
        }
        if (GlaciteCommissionsMacroFeature.blockPos == null) {
            if (GlaciteCommissionsMacroFeature.activeJob == null) {
                GlaciteCommissionsMacroFeature.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new RunningDynamicTask(null));
            }
        } else {
            self.resetState();
            self.processTargetBounded();
        }
    }

    static List resolveItemsPrimary(GlaciteCommissionsMacroFeature self) {
        List strippedLines = TabListManager.INSTANCE.getStrippedLines();
        if (GlaciteCommissionsMacroFeature.secondaryItems == strippedLines) {
            return GlaciteCommissionsMacroFeature.alternateItems;
        } else {
            GlaciteCommissionsMacroFeature.secondaryItems = strippedLines;
            LinkedList list = new LinkedList();
            boolean flag = false;
            Iterable iterable = strippedLines;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String str = (String) item;
                list2.add(StringsKt.trim(str).toString());
            }
            for (String text : ((Iterable<java.lang.String>)((List) list2))) {
                if (flag) {
                    if (text.length() == 0) {
                        break;
                    }
                    Pair pair = self.resolvePair(text);
                    if (pair != null) {
                        Pair pair2 = pair;
                        list.add(pair2);
                    }
                } else if (text.contains("Commissions:")) {
                    flag = true;
                }
            }
            GlaciteCommissionsMacroFeature.alternateItems = list;
            return GlaciteCommissionsMacroFeature.alternateItems;
        }
    }

    static void onRender3DEvent(GlaciteCommissionsMacroFeature self, Render3DEvent render3DEvent) {
        Iterable iterable = GlaciteCommissionsMacroFeature.primaryItems;
        for (Object item : iterable) {
            Pair pair = (Pair) item;
            BlockPos pos = (BlockPos) pair.component1();
            VeinTargetSelector.Evaluation evaluation = (VeinTargetSelector.Evaluation) pair.component2();
            Color color = evaluation.isFullyUtilized() ? new Color(0, 200, 255) : (evaluation.getNeighborCount() > 0 ? new Color(255, 170, 0) : new Color(255, 50, 50));
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), new Color(color.getRed(), color.getGreen(), color.getBlue(), 35), new Color(color.getRed(), color.getGreen(), color.getBlue(), 100), 0.0, false, false, 24, null);
        }
        if (GlaciteCommissionsMacroFeature.primaryCount == 1 && GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getMiningSpreadHeatmap() && GlaciteCommissionsMacroFeature.goblinTarget != null) {
            Set trackedBlocks = GlaciteCommissionsMacroFeature.goblinTarget.getTrackedBlocks();
            if (trackedBlocks != null) {
                Iterable iterable2 = trackedBlocks;
                for (Object item2 : iterable2) {
                    BlockPos pos2 = (BlockPos) item2;
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2), new Color(255, 100, 0, 65), new Color(255, 100, 0, 160), 0.0, false, false, 24, null);
                }
            }
        }
        BlockPos pos3 = GlaciteCommissionsMacroFeature.goblinTarget != null ? GlaciteCommissionsMacroFeature.goblinTarget.getCurrentTargetPos() : null;
        BlockPos pos4 = GlaciteCommissionsMacroFeature.goblinTarget != null ? GlaciteCommissionsMacroFeature.goblinTarget.getNextTargetPos() : null;
        if (pos3 != null || pos4 != null) {
            if (pos3 != null) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos3), new Color(0, 255, 30, 110), new Color(0, 255, 30, 200), 0.0, false, false, 24, null);
            }
            if (pos4 != null) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos4), new Color(0, 255, 30, 55), new Color(0, 255, 30, 120), 0.0, false, false, 24, null);
            }
        }
    }

    static void clearRuntimeState(GlaciteCommissionsMacroFeature self) {
        RouteExecutor.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopTask();
        AutoDrillRefuelTask.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
        GlaciteCommissionsMacroFeature.itBelongsToAnotherPlayer.processTarget();
        if (GlaciteCommissionsMacroFeature.goblinTarget != null) {
            GlaciteCommissionsMacroFeature.goblinTarget.resetAll();
        }
        GlaciteCommissionsMacroFeature.primaryItems = CollectionsKt.emptyList();
        GlaciteCommissionsMacroFeature.secondaryEnabled = false;
        GlaciteCommissionsMacroFeature.alternateEnabled = false;
        self.processTargetFiltered();
        GlaciteCommissionsMacroFeature.extendedEnabled = false;
        GlaciteCommissionsMacroFeature.blockPos = null;
        GlaciteCommissionsMacroFeature.primaryBlockPos = null;
        if (GlaciteCommissionsMacroFeature.activeJob != null) {
            KotlinStdlib.cancelJob(GlaciteCommissionsMacroFeature.activeJob, null, 1);
        }
        GlaciteCommissionsMacroFeature.activeJob = null;
        GlaciteCommissionsMacroFeature.primaryItemSet = SetsKt.emptySet();
        GlaciteCommissionsMacroFeature.secondaryBlockPos = null;
        GlaciteCommissionsMacroFeature.entryCache.invalidateAll();
        GlaciteCommissionsMacroFeature.seenSet.clear();
        GlaciteCommissionsMacroFeature.primaryEntryCache.invalidateAll();
    }

    static boolean hasValidTargetEntity(GlaciteCommissionsMacroFeature self) {
        if (GlaciteCommissionsMacroFeature.targetEntity == null) {
            return false;
        } else {
            LivingEntity livingEntity = GlaciteCommissionsMacroFeature.targetEntity;
            Vec3 vec = GlaciteCommissionsMacroFeature.valueWithDefaults(self, livingEntity, null, 0.0, 6, null);
            if (vec == null) {
                NebulaChatLogger.logText(self.getMacroName(), "Route-blocking entity is gone");
                self.processTargetFiltered();
                return false;
            } else {
                boolean flag = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
                BlockMiningController.INSTANCE.updateState();
                BlockMiningController.INSTANCE.applyEnabled(!flag);
                double value = GlaciteCommissionsMacroFeature.value != null ? GlaciteCommissionsMacroFeature.value : RangesKt.coerceIn((vec.y - livingEntity.getBoundingBox().minY) / (double) livingEntity.getBbHeight(), 0.0, 1.0);
                GlaciteCommissionsMacroFeature.value = value;
                GlaciteCommissionsMacroFeature.rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(livingEntity, value, MinecraftAccessor.getPlayer().entityInteractionRange()), new AimSettings(self.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) == livingEntity) {
                    if (!GlaciteCommissionsMacroFeature.fallbackEnabled) {
                        InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyAttack);
                    }
                    GlaciteCommissionsMacroFeature.fallbackEnabled = !GlaciteCommissionsMacroFeature.fallbackEnabled;
                } else {
                    GlaciteCommissionsMacroFeature.fallbackEnabled = false;
                }
                return true;
            }
        }
    }

    static Pair resolvePair(GlaciteCommissionsMacroFeature self, String str) {
        CharSequence text = str;
        String[] strs = new String[] { ":" };
        List list = KotlinStdlib.splitStrings(text, strs, false, 2, 2);
        if (list.size() != 2) {
            return null;
        } else {
            String text2 = StringsKt.trim((String) list.get(0)).toString();
            String text3 = StringsKt.trim((String) list.get(1)).toString();
            String text4;
            if (StringsKt.equals(text3, "DONE", true)) {
                text4 = "COMPLETE";
            } else {
                if (!text3.endsWith("%")) {
                    return null;
                }
                text4 = text3;
            }
            String text5 = text4;
            return new Pair(text2, text5);
        }
    }

    static boolean isBlockState(BlockState blockState) {
        Iterable itemSet2 = MiningBlockPresets.Ruby.INSTANCE.getItemSet();
        boolean flag;
        if (itemSet2 instanceof Collection && ((Collection) itemSet2).isEmpty()) {
            flag = false;
        } else {
            Iterator it = itemSet2.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                MiningBlock miningBlock = (MiningBlock) obj;
                if (miningBlock.matchesState(blockState)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    static void logFailedExecute() {
        if (GlaciteCommissionsMacroFeature.alternateEnabled) {
            NebulaChatLogger.processTextSecondary(GlaciteCommissionsMacroFeature.INSTANCE.getMacroName(), "Failed execute route!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(GlaciteCommissionsMacroFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
        } else {
            LivingEntity livingEntity = GlaciteCommissionsMacroFeature.INSTANCE.resolveTargetEntity();
            if (livingEntity != null) {
                NebulaChatLogger.logText(GlaciteCommissionsMacroFeature.INSTANCE.getMacroName(), "Clearing entity blocking route");
                GlaciteCommissionsMacroFeature.INSTANCE.processTargetFiltered();
                GlaciteCommissionsMacroFeature.targetEntity = livingEntity;
            } else {
                NebulaChatLogger.logText(GlaciteCommissionsMacroFeature.INSTANCE.getMacroName(), "Cleaning up blocks");
                GlaciteCommissionsMacroFeature.entryCache.invalidateAll();
                GlaciteCommissionsMacroFeature.seenSet.clear();
                GlaciteCommissionsMacroFeature.primaryEntryCache.invalidateAll();
                GlaciteCommissionsMacroFeature.primaryEntryCache.cleanUp();
            }
            GlaciteCommissionsMacroFeature.alternateEnabled = true;
            GlaciteCommissionsMacroFeature.secondaryEnabled = false;
            GlaciteCommissionsMacroFeature.goblinTarget.clearTargets();
        }
    }

    static boolean isBlockStatePrimary(BlockState blockState) {
        Iterable blockRules = GlaciteCommissionsMacroFeature.secondaryClientClass.getBlockRules();
        boolean flag;
        if (blockRules instanceof Collection && ((Collection) blockRules).isEmpty()) {
            flag = false;
        } else {
            Iterator it = blockRules.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                MiningBlock miningBlock = (MiningBlock) obj;
                if (miningBlock.matchesState(blockState)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    static boolean hasAvailableGlaciteRoute(GlaciteCommissionsMacroFeature self) {
        List list;
        if (self.getRoutesMode() && self.resolveCount() == 2) {
            RouteBase routeBase = GlaciteCommissionsMacroFeature.routeData;
            list = routeBase instanceof MiningRoute ? (routeBase instanceof MiningRoute ? (MiningRoute) routeBase : null).resolveItems(RouteExecutor.INSTANCE.getPrimaryCount()) : null;
            if (list == null) {
                list = CollectionsKt.emptyList();
            }
        } else {
            list = null;
        }
        List list2 = list;
        boolean flag = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getPreselectNextTarget() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getPreselectNextTarget();
        if (GlaciteCommissionsMacroFeature.goblinTarget.acquireTarget(flag, list2) != null) {
            return true;
        } else {
            NebulaChatLogger.logText(self.getMacroName(), "No block target found");
            return false;
        }
    }

    static LivingEntity resolveTargetEntity(GlaciteCommissionsMacroFeature self) {
        RouteWaypoint waypointNodePrimary = RouteExecutor.INSTANCE.getWaypointNodePrimary();
        if (waypointNodePrimary == null) {
            return null;
        } else {
            RouteWaypoint routeWaypoint = waypointNodePrimary;
            double value = MinecraftAccessor.getPlayer().entityInteractionRange();
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            HitResult hitResult = RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, eyePosition, WorldUtils.centerOf(routeWaypoint.getPos()), value, value, null, false, false, null, 240, null);
            EntityHitResult entityHitResult = hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null;
            Entity entity = entityHitResult != null ? entityHitResult.getEntity() : null;
            LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity) entity : null;
            if (!(entity instanceof LivingEntity)) {
                return null;
            } else {
                LivingEntity livingEntity2 = livingEntity;
                return GlaciteCommissionsMacroFeature.INSTANCE.isTargetEntity(livingEntity2, eyePosition, value) ? livingEntity2 : null;
            }
        }
    }

    static void resetTransientState(GlaciteCommissionsMacroFeature self) {
        self.clearRuntimeState();
        self.updateState(GlaciteCommissionsMacroFeature.Mode.Start);
        GlaciteCommissionsMacroFeature.enabled = false;
        GlaciteCommissionsMacroFeature.primaryEnabled = false;
        GlaciteCommissionsMacroFeature.primaryCount = -1;
        GlaciteCommissionsMacroFeature.currentGemstoneType = "";
        GlaciteCommissionsMacroFeature.secondaryCount = 0;
        self.updateText("");
        self.processFactor(0.0F);
        GlaciteCommissionsMacroFeature.items = null;
        GlaciteCommissionsMacroFeature.alternateCount = -1;
        GlaciteCommissionsMacroFeature.fallbackCount = 0;
        RouteExecutor.INSTANCE.processTarget();
        GlaciteCommissionsMacroFeature.routeData = null;
        GlaciteCommissionsMacroFeature.extendedCount = 0;
        GlaciteCommissionsMacroFeature.itBelongsToAnotherPlayer.resetState();
    }

    static void onReceiveExtra(GlaciteCommissionsMacroFeature self, ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        GlaciteCommissionsMacroFeature.itBelongsToAnotherPlayer.applyText(str);
        if (!self.getAutoRefuel() && AutoDrillRefuelTask.INSTANCE.canHandleLabel(str)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
        } else if (str.startsWith("You need a tool with a Breaking Power of")) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
        } else if (Objects.equals(str, "MINESHAFT! A Mineshaft portal spawned nearby!")) {
            NebulaChatLogger.processTextAlternate(self.getMacroName(), "Found mineshaft!");
            DesktopNotificationService.INSTANCE.processText(self.getMacroName(), "Found mineshaft!");
            JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
            String text = "MINESHAFT_SPAWN";
            NebulaTelemetryClient.INSTANCE.sendTelemetryPayload(text, jsonObjectBuilder.build());
            if (self.getDisableOnMineshaft()) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            }
        }
    }

    static Unit resolveTargetFallback() {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        GlaciteCommissionsMacroFeature.Mode mode;
        if (screen instanceof ContainerScreen && Objects.equals(NebulaRuntime.parseTextSecondary(((ContainerScreen) screen).getTitle().getString()), "Commissions")) {
            HotbarSlotStack.INSTANCE.processCount(GlaciteCommissionsMacroFeature.secondaryIndex, "glacitecommissions-pigeon");
            GlaciteCommissionsMacroFeature.fallbackCount = 10;
            mode = GlaciteCommissionsMacroFeature.Mode.CheckOutCommissions;
        } else {
            if (screen instanceof AbstractContainerScreen) {
                MinecraftAccessor.getPlayer().closeContainer();
            } else {
                MinecraftAccessor.getInstance().gui.setScreen(null);
            }
            mode = GlaciteCommissionsMacroFeature.Mode.OpenCommissions;
        }
        GlaciteCommissionsMacroFeature.INSTANCE.updateState(mode);
        return Unit.INSTANCE;
    }

    static Unit resolveTargetExtended() {
        if (GlaciteCommissionsMacroFeature.INSTANCE.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.DoCommission && CooldownTimer.hasElapsedWithDefaults(GlaciteCommissionsMacroFeature.cooldownTimer, false, 1, null)) {
            NebulaChatLogger.processTextInternal("Commission complete!");
            GlaciteCommissionsMacroFeature.INSTANCE.clearRuntimeState();
            GlaciteCommissionsMacroFeature.cooldownTimer.reset();
            GlaciteCommissionsMacroFeature.items = null;
            GlaciteCommissionsMacroFeature.alternateCount = -1;
            if (MiningStatsFetcher.INSTANCE.getCountPrimary() >= GlaciteCommissionsMacroFeature.INSTANCE.getColdThreshold().intValue()) {
                GlaciteCommissionsMacroFeature.INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
                GlaciteCommissionsMacroFeature.INSTANCE.processActionCallbackPrimary(((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetPrimary));
            } else {
                GlaciteCommissionsMacroFeature.INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
            }
            return Unit.INSTANCE;
        } else {
            return Unit.INSTANCE;
        }
    }

    static boolean isBlockPos(GlaciteCommissionsMacroFeature self, BlockPos pos, BlockState blockState) {
        if (GlaciteCommissionsMacroFeature.entryCache.getIfPresent(pos) == null) {
            double value = (double) pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
            if (((-4.0 <= value) && (value <= 3.0)) && (GlaciteCommissionsMacroFeature.routeData != null && GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getAnchorBlocksMode() == 2 || Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getReach().doubleValue(), null, false, false, false, false, false, false, false, null, 2044, null) != null) && self.isBlockPosPrimary(pos) && !GlaciteCommissionsMacroFeature.primaryItemSet.contains(pos)) {
                if (!GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getMovement()) {
                    return true;
                }
                Double value2 = GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getReach().doubleValue();
                double value3 = value2.doubleValue();
                boolean flag = GlaciteCommissionsMacroFeature.routeData != null && GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getAnchorBlocksMode() == 2;
                if (MiningBlockScorer.isBlockReachableCached(pos, !flag ? value2 : null, GlaciteCommissionsMacroFeature.primaryEntryCache)) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean isBlockPosSecondary(GlaciteCommissionsMacroFeature self, BlockPos pos, BlockState blockState) {
        if (GlaciteCommissionsMacroFeature.entryCache.getIfPresent(pos) == null) {
            double value = (double) pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
            if (((-4.0 <= value) && (value <= 3.0)) && (GlaciteCommissionsMacroFeature.routeData != null && GlaciteCommissionsMacroFeature.Companion.INSTANCE.getAnchorBlocksMode() == 2 || Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, GlaciteCommissionsMacroFeature.Companion.INSTANCE.getReach().doubleValue(), null, false, false, false, false, false, false, false, null, 2044, null) != null) && self.isBlockPosPrimary(pos) && !GlaciteCommissionsMacroFeature.primaryItemSet.contains(pos)) {
                if (!GlaciteCommissionsMacroFeature.Companion.INSTANCE.getMovement()) {
                    return true;
                }
                Double value2 = GlaciteCommissionsMacroFeature.Companion.INSTANCE.getReach().doubleValue();
                double value3 = value2.doubleValue();
                boolean flag = GlaciteCommissionsMacroFeature.routeData != null && GlaciteCommissionsMacroFeature.Companion.INSTANCE.getAnchorBlocksMode() == 2;
                if (MiningBlockScorer.isBlockReachableCached(pos, !flag ? value2 : null, GlaciteCommissionsMacroFeature.primaryEntryCache)) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean needsAutoDrillRefuel(GlaciteCommissionsMacroFeature self) {
        if (!self.getAutoRefuel()) {
            return false;
        } else if (!AutoDrillRefuelTask.INSTANCE.canHandleCount(self.getFuelThreshold().intValue())) {
            return false;
        } else {
            GlaciteCommissionsMacroFeature.Mode mode = self.resolveTargetDetailed();
            self.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            BlockMiningController.INSTANCE.stopTask();
            RouteExecutor.INSTANCE.stopTask();
            AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, new AutoDrillRefuelTask.Settings(self.getFuelType() == 0 ? "" : AutoDrillRefuelTask.INSTANCE.getLabelArray()[self.getFuelType() - 1], self.getAutoBuyFuel(), GlaciteCommissionsMacroFeature.count, ((Runnable) () -> GlaciteCommissionsMacroFeature.logSettingState(mode))));
            return true;
        }
    }

    static void processTargetInternal(GlaciteCommissionsMacroFeature self) {
        boolean flag = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
        if (!GlaciteCommissionsMacroFeature.secondaryEnabled) {
            BlockMiningController.INSTANCE.applyEnabled(!flag);
            BlockMiningController.INSTANCE.updateState();
        }
        GlaciteCommissionsMacroFeature.secondaryEnabled = true;
        GlaciteCommissionsMacroFeature.primaryEntryCache.invalidateAll();
        boolean matched = GlaciteCommissionsMacroFeature.primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getUseWalkingRotations() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getUseWalkingRotations();
        NamedSettingOption namedSettingOption = GlaciteCommissionsMacroFeature.routeData;
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(self.resolvePosition(), false, new WalkSettings(null, false, self.resolveTargetNormalized(), false, false, !matched, null, null, false, 0.0, null, 2011, null));
        RotationSettings rotationSettings = new RotationSettings(self.getRotationDurationMultiplier().doubleValue());
        int idx = self.resolveCount();
        RouteExecutor.INSTANCE.processTargetPrimary(namedSettingOption, new RouteExecutor.RouteExecutorSettings(true, true, true, true, settings, new EtherwarpExecutorTask.EtherwarpSettings(rotationSettings, flag, ((0 <= idx) && (idx < 2)) || (GlaciteCommissionsMacroFeature.primaryCount == 0 ? !GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSkipWaypointsWithoutAnchors() : !GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSkipWaypointsWithoutAnchors()) || !(GlaciteCommissionsMacroFeature.routeData instanceof MiningRoute) || !((MiningRoute) GlaciteCommissionsMacroFeature.routeData).resolveItems(RouteExecutor.INSTANCE.getCount()).isEmpty(), false, false, null, false, null, null, null, null, null, null, null, null, 32760, null), ((Runnable) GlaciteCommissionsMacroFeature::processTarget), ((Runnable) GlaciteCommissionsMacroFeature::logFailedExecute)));
    }
}
