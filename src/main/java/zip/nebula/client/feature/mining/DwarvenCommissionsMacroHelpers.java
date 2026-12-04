package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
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
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.jvm.internal.Reflection;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.CombatTargetFinder;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.DwarvenCommissionsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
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
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
import zip.nebula.client.feature.mining.commissions.DwarvenCommissionsHud;
import zip.nebula.client.feature.mining.commissions.DwarvenMineLocations;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinBlockCandidateStrategy;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;

/** Extracted helper routines for {@link DwarvenCommissionsMacroFeature}. */
final class DwarvenCommissionsMacroHelpers {
    private DwarvenCommissionsMacroHelpers() {}

    static void processTargetAlternate(DwarvenCommissionsMacroFeature self) {
        if (MinecraftAccessor.getInstance().gui.screen() != null && MinecraftAccessor.getInstance().gui.screen() instanceof ContainerScreen) {
            int idx = DwarvenCommissionsMacroFeature.internalCount;
            DwarvenCommissionsMacroFeature.internalCount = idx + -1;
            if (idx <= 0) {
                ContainerScreen containerScreen = (ContainerScreen) MinecraftAccessor.getInstance().gui.screen();
                ChestMenu menu = (ChestMenu) containerScreen.getMenu();
                List list = menu.slots.subList(11, 16);
                List list2 = new ArrayList();
                for (Slot slot : ((Iterable<Slot>)(list))) {
                    if (!slot.hasItem()) {
                        return;
                    }
                    ItemStack itemStack = slot.getItem();
                    if (itemStack.is(Items.WRITABLE_BOOK)) {
                        Iterable iterable = SkyBlockItemUtils.resolveItems(itemStack);
                        boolean flag = false;
                        Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                        int index = 0;
                        for (Object item : iterable) {
                            String str = (String) item;
                            list3.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
                        }
                        List list4 = (List) list3;
                        List list5 = CollectionsKt.reversed(list4);
                        Iterable iterable2 = list5;
                        boolean matched;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            matched = ((0) != 0);
                        } else {
                            Iterator it = iterable2.iterator();
                            matched = ((0) != 0);
                            while (it.hasNext()) {
                                Object obj = it.next();
                                String text = (String) obj;
                                if (Objects.equals(text, "COMPLETED")) {
                                    matched = ((1) != 0);
                                    break;
                                }
                            }
                        }
                        flag = (boolean) matched;
                        Iterable iterable3 = list5;
                        index = 0;
                        Collection list6 = new ArrayList();
                        for (Object item2 : iterable3) {
                            String text2 = (String) item2;
                            if (text2.contains("HOTM Exp")) {
                                list6.add(item2);
                            }
                        }
                        Iterable iterable4 = (List) list6;
                        index = 0;
                        for (Object item3 : iterable4) {
                            String text3 = (String) item3;
                            int index2 = Integer.parseInt(StringsKt.removePrefix(StringsKt.removePrefix(KotlinStringUtils.substringBefore(text3, " HOTM Exp"), "- "), "+"));
                            index += index2;
                        }
                        if (flag) {
                            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, menu, slot.index, 0, null, 6, null);
                            DwarvenCommissionsMacroFeature.internalCount = 10;
                            DwarvenCommissionsMacroFeature.primaryNestedState.applyDistance(1.0);
                            DwarvenCommissionsMacroFeature.secondaryNestedState.applyDistance((double) index);
                            return;
                        }
                        Iterator it2 = list5.iterator();
                        while (true) {
                            Pair pair;
                            if (it2.hasNext()) {
                                String text4 = (String) it2.next();
                                List list7 = DwarvenCommissionsMacroFeature.items;
                                int index3 = 0;
                                int matchedIdx = -1;
                                Iterator it3 = list7.iterator();
                                while (it3.hasNext()) {
                                    Object item4 = it3.next();
                                    Regex regex = (Regex) item4;
                                    if (regex.matches(text4)) {
                                        matchedIdx = index3;
                                        break;
                                    }
                                    index3++;
                                }
                                Pair pair2 = matchedIdx != -1 ? TuplesKt.to(matchedIdx, text4) : null;
                                if (pair2 == null) {
                                    continue;
                                }
                                pair = pair2;
                            } else {
                                pair = null;
                            }
                            if (pair != null) {
                                Pair pair3 = pair;
                                int index5 = ((Number) pair3.component1()).intValue();
                                String text5 = (String) pair3.component2();
                                String text6 = ((0 <= index5) && (index5 < 2)) ? (String) ((Regex) DwarvenCommissionsMacroFeature.items.get(index5)).matchEntire(text5).getGroupValues().get(1) : "";
                                list2.add(TuplesKt.to(index5, TuplesKt.to(text6, index)));
                            }
                            break;
                        }
                    }
                }
                Iterator it4 = list2.iterator();
                Comparable comparable;
                if (!it4.hasNext()) {
                    comparable = null;
                } else {
                    Pair pair4 = (Pair) it4.next();
                    Comparable comparable2 = ((Number) pair4.getFirst()).intValue();
                    while (it4.hasNext()) {
                        Pair pair5 = (Pair) it4.next();
                        Comparable comparable3 = ((Number) pair5.getFirst()).intValue();
                        if (comparable2.compareTo(comparable3) > 0) {
                            comparable2 = comparable3;
                        }
                    }
                    comparable = comparable2;
                }
                Integer intVal = (Integer) comparable;
                if ((Integer) comparable != null) {
                    int index6 = intVal;
                    if (index6 > 7) {
                        NebulaChatLogger.processTextSecondary(self.getMacroName(), "Oops! It looks like none of the active commission types have been implemented yet. Please report this bug to Nebula developers!");
                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    } else {
                        self.parseDwarvenCommissionList(list2);
                        MinecraftAccessor.getPlayer().closeContainer();
                        if (DwarvenCommissionsMacroFeature.primaryIndex != null) {
                            int index7 = DwarvenCommissionsMacroFeature.primaryIndex.intValue();
                            HotbarSlotStack.INSTANCE.processCount(index7, "dwarvencommissions-drill");
                        }
                        DwarvenCommissionsMacroFeature.cooldownTimer.reset();
                        DwarvenCommissionsMacroFeature.alternateCount = -1;
                        self.processTargetSource();
                    }
                } else {
                    NebulaChatLogger.processTextSecondary(self.getMacroName(), "Failed to parse commissions!");
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                }
            }
        } else {
            NebulaChatLogger.processTextPrimary(self.getMacroName(), "Expectedly closed commissions menu!");
            self.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
        }
    }

    static void processTargetPrevious(DwarvenCommissionsMacroFeature self) {
        Object obj = null;
        int idx = DwarvenCommissionsMacroFeature.primaryCount;
        List list;
        if ((0 <= idx) && (idx < 2)) {
            list = self.getItems(DwarvenCommissionsMacroFeature.currentMiningArea);
            if (list == null) {
                String macroName2 = self.getMacroName();
                String text = self.getText(DwarvenCommissionsMacroFeature.currentMiningArea);
                if (text == null) {
                    text = "Unknown mining area: " + DwarvenCommissionsMacroFeature.currentMiningArea;
                }
                NebulaChatLogger.processTextSecondary(macroName2, text);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
        } else if ((2 <= idx) && (idx < 6)) {
            list = CollectionsKt.listOf(DwarvenCommissionsMacroFeature.primaryItems.get(DwarvenCommissionsMacroFeature.primaryCount != 5 ? DwarvenCommissionsMacroFeature.primaryCount - 2 : 0));
        } else if (((6 <= idx) && (idx < 8)) && self.getPickTitaniumSpot() && DwarvenCommissionsMacroFeature.enabled) {
            list = self.resolveItems();
            if (list == null) {
                String macroName3 = self.getMacroName();
                Iterable keys = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
                String text2 = macroName3;
                Iterator it = keys.iterator();
                do {
                    if (!it.hasNext()) {
                        obj = null;
                        break;
                    }
                    String text3 = (String) it.next();
                    obj = self.getText(text3);
                } while (obj == null);
                if (obj == null) {
                    throw new NoSuchElementException("No element of the collection was transformed to a non-null value.");
                }
                NebulaChatLogger.processTextSecondary(text2, ((java.lang.String)(obj)));
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
        } else {
            if (!(6 <= idx) || (idx >= 8)) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unhandled commission type: " + DwarvenCommissionsMacroFeature.primaryCount);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            DwarvenCommissionsMacroFeature dwarvenCommissionsMacroFeature = self;
            CharSequence text4 = DwarvenCommissionsMacroFeature.currentMiningArea;
            Object item;
            if (text4.length() == 0) {
                DwarvenCommissionsMacroFeature.currentMiningArea = (String) CollectionsKt.random(DwarvenMineLocations.getAREA_WAYPOINTS().keySet(), Random.Default);
                item = DwarvenCommissionsMacroFeature.currentMiningArea;
                dwarvenCommissionsMacroFeature = self;
            } else {
                item = text4;
            }
            list = dwarvenCommissionsMacroFeature.getItems((String) item);
            if (list == null) {
                String macroName4 = self.getMacroName();
                item = self.getText(DwarvenCommissionsMacroFeature.currentMiningArea);
                if (item == null) {
                    item = "Unknown mining area: " + DwarvenCommissionsMacroFeature.currentMiningArea;
                }
                NebulaChatLogger.processTextSecondary(macroName4, (String) item);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
        }
        List list2 = list;
        if (DwarvenCommissionsMacroFeature.alternateCount == -1) {
            DwarvenCommissionsMacroFeature.alternateCount = 0;
            DwarvenCommissionsMacroFeature.directItems = null;
        }
        idx = DwarvenCommissionsMacroFeature.primaryCount;
        if (!(2 <= idx) || (idx >= 6)) {
            BlockPos orNull = (BlockPos) CollectionsKt.getOrNull(self.resolveItemsPrimary(list2), DwarvenCommissionsMacroFeature.alternateCount);
            if (orNull != null) {
                BlockPos pos = orNull;
                self.processBlockPos(pos);
            }
            if (DwarvenCommissionsMacroFeature.alternateCount >= list2.size()) {
                NebulaChatLogger.processTextPrimary(self.getMacroName(), "Out of spots, swapping lobby...");
                DwarvenCommissionsMacroFeature.alternateCount = 0;
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                SkyblockMacroBase.swapLobbyWithDefaults(self, null, null, null, 7, null);
                return;
            }
        } else {
            boolean flag = switch(DwarvenCommissionsMacroFeature.primaryCount) {
                case 2, 5 ->
                    DwarvenCommissionsMacroFeature.boundingBox.contains(MinecraftAccessor.getPlayer().getEyePosition());
                case 3 ->
                    DwarvenCommissionsMacroFeature.primaryBoundingBox.contains(MinecraftAccessor.getPlayer().getEyePosition());
                default ->
                    false;
            };
            if (flag) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                self.tickDwarvenCommissionState();
                self.updateState(DwarvenCommissionsMacroFeature.Mode.DoCommission);
                return;
            }
        }
        BlockPos pos2 = (BlockPos) self.resolveItemsPrimary(list2).get(DwarvenCommissionsMacroFeature.alternateCount);
        int index = DwarvenCommissionsMacroFeature.primaryCount;
        DwarvenCommissionsMacroFeature.blockPos = (!(2 <= index) || (index >= 6)) ? pos2 : null;
        PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos2), self.getTravelConfig(), new PathfindingEngine.Settings(((Runnable) DwarvenCommissionsMacroFeature::processTargetFallback), ((kotlin.jvm.functions.Function1) str -> DwarvenCommissionsMacroFeature.findText((java.lang.String) str))), null, 8, null);
    }

    static void onStart(DwarvenCommissionsMacroFeature self, ClientTickEvent.Start start) {
        self.processTargetExtended();
        if (!MithrilGourmandHandler.INSTANCE.isRunning()) {
            boolean flag = self.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.Start && !DwarvenCommissionsMacroFeature.fallbackEnabled || self.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.GoToCommission || self.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.DoCommission;
            if (flag && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && MithrilGourmandHandler.INSTANCE.canHandleMithrilGourmandEntry(DwarvenCommissionsMacroFeature.nestedState)) {
                self.processTargetPrimary();
            } else {
                switch(self.resolveTargetExtended()) {
                    case Start:
                        self.resetDwarvenCommissionState();
                        break;
                    case OpenCommissions:
                        self.processTargetDirect();
                        break;
                    case CheckOutCommissions:
                        self.processTargetAlternate();
                    case UpgradeHotm:
                    case Idle:
                        break;
                    case GoToCommission:
                        self.processTargetCurrent();
                        break;
                    case DoCommission:
                        self.processTargetFinal();
                        break;
                    case KillSentry:
                        self.processTargetInternal();
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
    }

    static boolean matchDwarvenCommissionSlot(int idx, String area) {
        return idx >= 0 && idx <= 7 && (idx >= 2 || (area != null && !area.isEmpty()));
    }

    static void parseDwarvenCommissionList(DwarvenCommissionsMacroFeature self, List list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<String> activeNames = new ArrayList<>();
        int bestType = Integer.MAX_VALUE;
        String bestArea = "";
        int bestExp = Integer.MIN_VALUE;

        for (Object item : list) {
            if (!(item instanceof Pair<?, ?> outer)) {
                continue;
            }
            int typeIdx = ((Number) outer.getFirst()).intValue();
            Pair<?, ?> inner = (Pair<?, ?>) outer.getSecond();
            String area = inner != null && inner.getFirst() != null ? inner.getFirst().toString() : "";
            int exp = inner != null && inner.getSecond() instanceof Number n ? n.intValue() : 0;
            if (matchDwarvenCommissionSlot(typeIdx, area)) {
                activeNames.add(self.resolveMithril(typeIdx, area));
                if (typeIdx < bestType || (typeIdx == bestType && exp > bestExp)) {
                    bestType = typeIdx;
                    bestArea = typeIdx < 2 ? area : "";
                    bestExp = exp;
                }
            }
        }

        DwarvenCommissionsMacroFeature.internalItems = activeNames;
        if (bestType <= 7) {
            DwarvenCommissionsMacroFeature.primaryCount = bestType;
            DwarvenCommissionsMacroFeature.currentMiningArea = bestArea;
            DwarvenCommissionsMacroFeature.enabled = (bestType == 1 || bestType == 7);
            DwarvenCommissionsMacroFeature.uiState.setValue(self.resolveMithril(bestType, bestArea));
            DwarvenCommissionsMacroFeature.primaryUiState.setValue(0.0F);
        }
    }

    static void tickDwarvenCommissionState(DwarvenCommissionsMacroFeature self) {
        int idx = DwarvenCommissionsMacroFeature.primaryCount;
        boolean isMiningCommission = (idx >= 0 && idx < 2) || (idx >= 6 && idx < 8);
        if (isMiningCommission) {
            VeinTargetSelector veinSelector = new VeinTargetSelector(
                () -> self.getOptimizeMiningSpread(),
                DwarvenCommissionsMacroFeature::resolveCount
            );
            VeinBlockCandidateStrategy candidateStrategy = new VeinBlockCandidateStrategy(veinSelector);
            Function2<BlockPos, BlockState, Boolean> predicate = (pos, state) ->
                DwarvenCommissionsMacroFeature.isDwarvenCommissionsMacroFeature(self, pos, state);
            double reach = self.getReach().doubleValue();
            ConfigurableBlockSelector selector = DwarvenCommissionsMacroFeature.enabled
                ? MiningTargetProfiles.INSTANCE.createMithrilFastestWithTitaniumProfile(reach, null, predicate, false, candidateStrategy)
                : MiningTargetProfiles.createMithrilFastestProfileDefault(
                    MiningTargetProfiles.INSTANCE, reach, null, predicate, false, candidateStrategy, null, 40, null
                );
            DwarvenCommissionsMacroFeature.alternateClientClass = selector;
            DwarvenCommissionsMacroFeature.goblinTarget = new MiningTargetController(selector, veinSelector);
            DwarvenCommissionsMacroFeature.alternateNestedState = new BlockMiningController.MiningSettings(
                reach,
                self.getMovement(),
                self.getSneak(),
                self.getPacketMining(),
                self.getRotationDistanceThreshold().floatValue(),
                self.getSelectClosestRotations(),
                self.getMinerRotationDurationMultiplier().doubleValue()
            );
            HotbarSlotStack.INSTANCE.applyText("dwarvencommissions-weapon");
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, DwarvenCommissionsMacroFeature.count, "dwarvencommissions-pickaxe", null, 4, null);
        } else if (idx >= 2 && idx < 6) {
            DwarvenCommissionsMacroFeature.alternateClientClass = null;
            DwarvenCommissionsMacroFeature.goblinTarget = null;
            if (idx >= 3 && idx < 5) {
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, self.getWeaponSlot().intValue() - 1, "dwarvencommissions-weapon", null, 4, null);
            } else {
                HotbarSlotStack.INSTANCE.applyText("dwarvencommissions-weapon");
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, DwarvenCommissionsMacroFeature.count, "dwarvencommissions-pickaxe", null, 4, null);
            }
        }
    }

    static void resetDwarvenCommissionState(DwarvenCommissionsMacroFeature self) {
        if (DwarvenCommissionsMacroFeature.fallbackEnabled) {
            if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
                || !SkyBlockProfileTracker.INSTANCE.isAltActive()
                || !PathfindingMapCache.INSTANCE.isActive()) {
                return;
            }
            if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "You must be in the Dwarven Mines to start this macro!");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            self.updateState(DwarvenCommissionsMacroFeature.Mode.Idle);
            HotbarSlotStack.INSTANCE.processCount(
                DwarvenCommissionsMacroFeature.count,
                "dwarvencommissions-pickaxe",
                DwarvenCommissionsMacroFeature::resolveTargetDirect
            );
            return;
        }
        List tabComms = self.resolveItemsPrimary();
        if (tabComms == null || tabComms.isEmpty()) {
            self.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
            return;
        }
        List<Pair<Integer, Pair<String, Integer>>> parsed = new ArrayList<>();
        for (Object entryObj : tabComms) {
            if (!(entryObj instanceof Pair<?, ?> entry)) {
                continue;
            }
            String commName = entry.getFirst() != null ? entry.getFirst().toString().trim() : "";
            String progress = entry.getSecond() != null ? entry.getSecond().toString().trim() : "";
            if (Objects.equals(progress, "COMPLETE")) {
                self.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
                return;
            }
            int matchedIdx = -1;
            List regexList = DwarvenCommissionsMacroFeature.items;
            for (int i = 0; i < regexList.size(); i++) {
                Regex regex = (Regex) regexList.get(i);
                if (regex.matches(commName)) {
                    matchedIdx = i;
                    break;
                }
            }
            if (matchedIdx >= 0 && matchedIdx <= 7) {
                String area = "";
                if (matchedIdx < 2) {
                    MatchResult match = ((Regex) regexList.get(matchedIdx)).matchEntire(commName);
                    if (match != null && match.getGroupValues().size() > 1) {
                        area = match.getGroupValues().get(1);
                    }
                }
                parsed.add(TuplesKt.to(matchedIdx, TuplesKt.to(area, 0)));
            }
        }
        if (parsed.isEmpty()) {
            self.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
            return;
        }
        self.parseDwarvenCommissionList(parsed);
        self.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
    }
}
