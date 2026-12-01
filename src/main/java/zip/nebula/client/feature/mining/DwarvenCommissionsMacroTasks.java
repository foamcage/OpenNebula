package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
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
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;

/** Extracted helper routines for {@link DwarvenCommissionsMacroFeature}. */
final class DwarvenCommissionsMacroTasks {
    private DwarvenCommissionsMacroTasks() {}

    static void processTargetExtended(DwarvenCommissionsMacroFeature self) {
        Object obj = null;
        if (DwarvenCommissionsMacroFeature.internalItems.isEmpty()) {
            self.processFactor(0.0F);
        } else {
            List list = self.resolveItemsPrimary();
            Iterable iterable = DwarvenCommissionsMacroFeature.internalItems;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                String str = (String) item;
                Iterable iterable2 = list;
                boolean flag;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    flag = true;
                } else {
                    Iterator it = iterable2.iterator();
                    flag = true;
                    while (it.hasNext()) {
                        Object item2 = it.next();
                        Pair pair = (Pair) item2;
                        if (Objects.equals(pair.getFirst(), str) && Objects.equals(pair.getSecond(), "COMPLETE")) {
                            flag = false;
                            break;
                        }
                    }
                }
                if (flag) {
                    list2.add(item);
                }
            }
            List list3 = (List) list2;
            Iterable iterable3 = list3;
            boolean matched;
            if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                matched = false;
            } else {
                Iterator it2 = iterable3.iterator();
                matched = false;
                while (it2.hasNext()) {
                    Object item3 = it2.next();
                    String text = (String) item3;
                    if (text.contains("Titanium")) {
                        matched = true;
                        break;
                    }
                }
            }
            boolean matched2 = matched;
            if (DwarvenCommissionsMacroFeature.enabled && !matched2 && DwarvenCommissionsMacroFeature.alternateCount > 0) {
                DwarvenCommissionsMacroFeature.alternateCount = 0;
            }
            DwarvenCommissionsMacroFeature.enabled = matched2;
            if (!list3.isEmpty()) {
                self.updateText(KotlinStringUtils.joinToString(list3, " + "));
            }
            String text2 = (String) CollectionsKt.firstOrNull(list3);
            if (text2 == null) {
                text2 = (String) CollectionsKt.first(DwarvenCommissionsMacroFeature.internalItems);
            }
            String text3 = text2;
            Iterable iterable4 = list;
            Iterator it3 = iterable4.iterator();
            obj = null;
            while (it3.hasNext()) {
                    Object item4 = it3.next();
                    Pair pair2 = (Pair) item4;
                    if (!Objects.equals(pair2.getFirst(), text3)) {
                        continue;
                    }
                    obj = item4;
                    break;
                }
            Pair pair3 = (Pair) obj;
            float amount;
            if (pair3 == null) {
                amount = self.getFactor();
            } else if (Objects.equals(pair3.getSecond(), "COMPLETE")) {
                amount = 1.0F;
            } else if (((String) pair3.getSecond()).endsWith("%")) {
                Float amount2 = StringsKt.toFloatOrNull(StringsKt.removeSuffix((String) pair3.getSecond(), "%"));
                amount = amount2 != null ? amount2 / 100.0F : 0.0F;
            } else {
                amount = 0.0F;
            }
            self.processFactor(amount);
        }
    }

    static void processTarget(DwarvenCommissionsMacroFeature self) {
        int idx = DwarvenCommissionsMacroFeature.primaryCount;
        RouteOptionSetting routeOptionSetting;
        if ((0 <= idx) && (idx < 2)) {
            routeOptionSetting = (RouteOptionSetting) DwarvenCommissionsMacroFeature.alternateLookupMap.get(DwarvenCommissionsMacroFeature.currentMiningArea);
            if (routeOptionSetting == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unknown mining area: " + DwarvenCommissionsMacroFeature.currentMiningArea);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
        } else if ((2 <= idx) && (idx < 6)) {
            routeOptionSetting = (RouteOptionSetting) DwarvenCommissionsMacroFeature.fallbackItems.get(DwarvenCommissionsMacroFeature.primaryCount != 5 ? DwarvenCommissionsMacroFeature.primaryCount - 2 : 0);
        } else {
            if (!(6 <= idx) || (idx >= 8)) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unhandled commission type: " + DwarvenCommissionsMacroFeature.primaryCount);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            Map map = DwarvenCommissionsMacroFeature.alternateLookupMap;
            CharSequence str = DwarvenCommissionsMacroFeature.currentMiningArea;
            Object obj;
            if (str.length() == 0) {
                Map map2 = map;
                DwarvenCommissionsMacroFeature.currentMiningArea = (String) CollectionsKt.random(DwarvenMineLocations.getAREA_WAYPOINTS().keySet(), Random.Default);
                obj = DwarvenCommissionsMacroFeature.currentMiningArea;
                map = map2;
            } else {
                obj = str;
            }
            routeOptionSetting = (RouteOptionSetting) map.get(obj);
            if (routeOptionSetting == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unknown mining area: " + DwarvenCommissionsMacroFeature.currentMiningArea);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
        }
        RouteOptionSetting routeOptionSetting2 = routeOptionSetting;
        NamedSettingOption value = (NamedSettingOption) routeOptionSetting2.getValue();
        if (value == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Commission route \"" + routeOptionSetting2.getSelectedOptionName() + "\" not found");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
        } else {
            NamedSettingOption namedSettingOption = value;
            RouteBase routeBase;
            switch ((Object) (namedSettingOption)) {
               case zip.nebula.client.feature.routes.engine.RouteBase _ -> {
      RouteBase routeBase2 = (RouteBase) namedSettingOption;
      boolean flag = false;
      DwarvenCommissionsMacroFeature.blockPos = null;
      routeBase = (RouteBase) namedSettingOption;
               }
               case zip.nebula.client.feature.routes.engine.MultiRoute _ -> {
      if (DwarvenCommissionsMacroFeature.alternateCount == -1) {
                        DwarvenCommissionsMacroFeature.alternateCount = 0;
                    }
      int index = DwarvenCommissionsMacroFeature.primaryCount;
      if (!(2 <= index) || (index >= 6)) {
                        self.processBlockPos(((RouteWaypoint) CollectionsKt.last(((RouteBase) ((MultiRoute) namedSettingOption).getRoutes().get(DwarvenCommissionsMacroFeature.alternateCount)).getWaypoints())).getPos());
                        if (DwarvenCommissionsMacroFeature.alternateCount >= ((MultiRoute) namedSettingOption).getRoutes().size()) {
                            NebulaChatLogger.processTextPrimary(self.getMacroName(), "Out of spots, swapping lobby...");
                            DwarvenCommissionsMacroFeature.alternateCount = 0;
                            RouteExecutor.INSTANCE.stopTask();
                            SkyblockMacroBase.swapLobbyWithDefaults(self, null, null, null, 7, null);
                            return;
                        }
                    }
      Object item = ((MultiRoute) namedSettingOption).getRoutes().get(DwarvenCommissionsMacroFeature.alternateCount);
      RouteBase routeBase3 = (RouteBase) item;
      boolean matched = false;
      BlockPos pos = ((RouteWaypoint) CollectionsKt.last(routeBase3.getWaypoints())).getPos();
      boolean matched2 = false;
      int index2 = DwarvenCommissionsMacroFeature.primaryCount;
      DwarvenCommissionsMacroFeature.blockPos = (!(2 <= index2) || (index2 >= 6)) ? pos : null;
      routeBase = (RouteBase) item;
               }
               case null, default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
            RouteBase routeBase4 = routeBase;
            NamedSettingOption namedSettingOption2 = routeBase4;
            RotationSettings rotationSettings = new RotationSettings(self.getRotationDurationMultiplier().doubleValue());
            EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings = new EtherwarpExecutorTask.EtherwarpSettings(rotationSettings, false);
            Runnable task = DwarvenCommissionsMacroFeature::processTargetCached;
            Runnable task2 = DwarvenCommissionsMacroFeature::logFailedTo;
            RouteExecutor.INSTANCE.processTargetPrimary(namedSettingOption2, new RouteExecutor.RouteExecutorSettings(true, true, etherwarpSettings, task, task2));
        }
    }

    static void processTargetChecked(DwarvenCommissionsMacroFeature self) {
        if (DwarvenCommissionsMacroFeature.selectedEmissaryName == null) {
            if (self.getUseGlobalEmissary()) {
                DwarvenCommissionsMacroFeature.selectedEmissaryName = (String) CollectionsKt.toList(DwarvenCommissionsMacroFeature.lookupMap.keySet()).get(self.getGlobalEmissaryName());
                NamedSettingOption globalEmissaryRoute = self.getGlobalEmissaryRoute();
                if (globalEmissaryRoute == null) {
                    NebulaChatLogger.processTextSecondary(self.getMacroName(), "Global emissary route not found");
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    return;
                }
                DwarvenCommissionsMacroFeature.clientInterface = globalEmissaryRoute;
            } else {
                int idx = DwarvenCommissionsMacroFeature.primaryCount;
                Pair pair;
                if ((2 <= idx) && (idx < 6)) {
                    idx = DwarvenCommissionsMacroFeature.primaryCount != 5 ? DwarvenCommissionsMacroFeature.primaryCount - 2 : 0;
                    pair = (Pair) DwarvenCommissionsMacroFeature.extendedItems.get(idx);
                } else {
                    pair = (Pair) DwarvenCommissionsMacroFeature.fallbackLookupMap.get(DwarvenCommissionsMacroFeature.currentMiningArea);
                }
                Pair pair2 = pair;
                DropdownSetting dropdownSetting = (DropdownSetting) pair2.component1();
                RouteOptionSetting routeOptionSetting = (RouteOptionSetting) pair2.component2();
                DwarvenCommissionsMacroFeature.selectedEmissaryName = (String) CollectionsKt.toList(DwarvenCommissionsMacroFeature.lookupMap.keySet()).get(((Number) dropdownSetting.getValue()).intValue());
                NamedSettingOption value = (NamedSettingOption) routeOptionSetting.getValue();
                if (value == null) {
                    NebulaChatLogger.processTextSecondary(self.getMacroName(), "Emissary route \"" + routeOptionSetting.getSelectedOptionName() + "\" for " + DwarvenCommissionsMacroFeature.selectedEmissaryName + " not found");
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    return;
                }
                DwarvenCommissionsMacroFeature.clientInterface = value;
            }
            NebulaChatLogger.processText(self.getMacroName(), "Going to emissary " + DwarvenCommissionsMacroFeature.selectedEmissaryName + "...");
        }
        BlockPos pos = (BlockPos) DwarvenCommissionsMacroFeature.lookupMap.get(DwarvenCommissionsMacroFeature.selectedEmissaryName);
        Iterable iterable = MinecraftAccessor.getLevel().players();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) item;
            if (!MobHeadTextureUtil.matchesPlayerPrimary(abstractClientPlayer) && abstractClientPlayer.isAlive() && WorldUtils.blockDistance(abstractClientPlayer.blockPosition(), pos) < 3.0 && WorldUtils.horizontalBlockDistance(abstractClientPlayer.blockPosition(), pos) < 2.0) {
                list.add(item);
            }
        }
        iterable = (List) list;
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = (RouteExecutor) item2;
            } else {
                AbstractClientPlayer abstractClientPlayer2 = (AbstractClientPlayer) item2;
                double distance = abstractClientPlayer2.position().distanceTo(MinecraftAccessor.getPlayer().position());
                do {
                    Object item3 = it.next();
                    AbstractClientPlayer abstractClientPlayer3 = (AbstractClientPlayer) item3;
                    double distance2 = abstractClientPlayer3.position().distanceTo(MinecraftAccessor.getPlayer().position());
                    if (Double.compare(distance, distance2) > 0) {
                        item2 = item3;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = (RouteExecutor) item2;
            }
        }
        AbstractClientPlayer abstractClientPlayer4 = (AbstractClientPlayer) obj;
        if (abstractClientPlayer4 != null) {
            ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).invokePick(1.0F);
            if (MinecraftAccessor.getInstance().hitResult != null && MinecraftAccessor.getInstance().hitResult.getType() == Type.ENTITY && Objects.equals(((EntityHitResult) MinecraftAccessor.getInstance().hitResult).getEntity(), abstractClientPlayer4)) {
                self.processActionCallback(((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetSecondary), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetResolved));
                return;
            }
            if (DwarvenCommissionsMacroFeature.alternateEnabled) {
                self.processTargetEntity(abstractClientPlayer4);
                return;
            }
        }
        self.resetState();
        obj = RouteExecutor.INSTANCE;
        NamedSettingOption namedSettingOption = DwarvenCommissionsMacroFeature.clientInterface;
        EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings = new EtherwarpExecutorTask.EtherwarpSettings(new RotationSettings(self.getRotationDurationMultiplier().doubleValue(), false, false, null, null, null, null, 126, null));
        Runnable task = DwarvenCommissionsMacroFeature::processTargetTarget;
        Runnable task2 = DwarvenCommissionsMacroFeature::logFailedToPrimary;
        ((RouteExecutor)(obj)).processTargetPrimary(namedSettingOption, new RouteExecutor.RouteExecutorSettings(true, etherwarpSettings, task, task2));
    }

    static boolean hasActiveMiningCommission(DwarvenCommissionsMacroFeature self) {
        Iterable iterable = MinecraftAccessor.getLevel().players();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            boolean matched;
            label83: {
                AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) item;
                if (!MobHeadTextureUtil.matchesPlayerPrimary(abstractClientPlayer) && abstractClientPlayer.isAlive() && abstractClientPlayer.onGround() && abstractClientPlayer.position().distanceTo(MinecraftAccessor.getInstance().player.position()) < 3.0) {
                    label77: {
                        ArmorStand armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(abstractClientPlayer);
                        if (armorStand != null) {
                            Component customName = armorStand.getCustomName();
                            if (customName != null) {
                                String text = customName.getString();
                                if (text != null) {
                                    String str = NebulaRuntime.parseTextSecondary(text);
                                    if (str != null) {
                                        matched = str.contains("Star Sentry");
                                        break label77;
                                    }
                                }
                            }
                        }
                        matched = false;
                    }
                    if (matched) {
                        matched = true;
                        break label83;
                    }
                }
                matched = false;
            }
            if (matched) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        if (list2.isEmpty()) {
            return false;
        } else {
            NebulaChatLogger.processTextPrimary(self.getMacroName(), "Detected Star Sentry nearby! Trying to kill it...");
            self.clearRuntimeState();
            iterable = list2;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Object obj = it.next();
                Object item2;
                if (!it.hasNext()) {
                    item2 = obj;
                } else {
                    AbstractClientPlayer abstractClientPlayer2 = (AbstractClientPlayer) obj;
                    float distance = abstractClientPlayer2.distanceTo(MinecraftAccessor.getPlayer());
                    do {
                        Object item3 = it.next();
                        AbstractClientPlayer abstractClientPlayer3 = (AbstractClientPlayer) item3;
                        float distance2 = abstractClientPlayer3.distanceTo(MinecraftAccessor.getPlayer());
                        if (Float.compare(distance, distance2) > 0) {
                            obj = item3;
                            distance = distance2;
                        }
                    } while (it.hasNext());
                    item2 = obj;
                }
                DwarvenCommissionsMacroFeature.primaryTargetEntity = (LivingEntity) item2;
                self.updateState(DwarvenCommissionsMacroFeature.Mode.KillSentry);
                return true;
            }
        }
    }

    static List resolveItems(DwarvenCommissionsMacroFeature self, List list) {
        boolean flag = Objects.equals(DwarvenCommissionsMacroFeature.directItems, list);
        if (!flag || DwarvenCommissionsMacroFeature.fallbackCount != DwarvenCommissionsMacroFeature.alternateCount || !DwarvenCommissionsMacroFeature.primaryEnabled && CooldownTimer.hasElapsedWithDefaults(DwarvenCommissionsMacroFeature.primaryCooldownTimer, false, 1, null)) {
            List list2 = flag ? DwarvenCommissionsMacroFeature.cachedItems : list;
            BlockPos pos = flag && DwarvenCommissionsMacroFeature.fallbackCount == DwarvenCommissionsMacroFeature.alternateCount ? (BlockPos) CollectionsKt.getOrNull(list2, DwarvenCommissionsMacroFeature.alternateCount) : null;
            Iterable iterable = CollectionsKt.drop(list2, DwarvenCommissionsMacroFeature.alternateCount);
            LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
            Map map2 = map;
            for (Object item : iterable) {
                BlockPos pos2 = (BlockPos) item;
                Integer intVal = self.resolveIndex(pos2);
                map2.put(item, intVal);
            }
            Iterable keys = map2.keySet();
            List list3 = CollectionsKt.sortedWith(keys, new DwarvenCommissionsMacroFeature.EntryComparator(map2));
            DwarvenCommissionsMacroFeature.cachedItems = CollectionsKt.plus(CollectionsKt.take(list2, DwarvenCommissionsMacroFeature.alternateCount), list3);
            DwarvenCommissionsMacroFeature.directItems = list;
            DwarvenCommissionsMacroFeature.fallbackCount = DwarvenCommissionsMacroFeature.alternateCount;
            DwarvenCommissionsMacroFeature.primaryCooldownTimer.reset();
            Object pos3 = CollectionsKt.firstOrNull(list3);
            if (pos3 == null) {
                return DwarvenCommissionsMacroFeature.cachedItems;
            } else {
                BlockPos pos4 = ((BlockPos) pos3);
                DwarvenCommissionsMacroFeature.primaryEnabled = map2.get(pos4) != null;
                if (Objects.equals(pos4, pos)) {
                    return DwarvenCommissionsMacroFeature.cachedItems;
                } else {
                    int idx = DwarvenCommissionsMacroFeature.primaryCount;
                    if ((6 <= idx) && (idx < 8)) {
                        Iterable keys2 = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
                        label81: {
                            for (Object item2 : keys2) {
                                String str = (String) item2;
                                List items2 = DwarvenCommissionsMacroFeature.INSTANCE.getItems(str);
                                if ((items2 != null) && (items2.contains(pos4))) {
                                    pos3 = item2;
                                    break label81;
                                }
                            }
                            pos3 = null;
                        }
                        Object text = (pos3);
                        if ((java.lang.String)(pos3) != null) {
                            String text2 = ((String) text);
                            DwarvenCommissionsMacroFeature.currentMiningArea = text2;
                        }
                    }
                    String macroName2 = self.getMacroName();
                    String text3 = pos4.toShortString();
                    String text4 = DwarvenCommissionsMacroFeature.currentMiningArea;
                    Object obj = (Integer) map2.get(pos4);
                    if (obj == null) {
                        obj = "not loaded";
                    }
                    Object item3 = obj;
                    String text5 = text4;
                    String text6 = text3;
                    NebulaChatLogger.logText(macroName2, "Titanium spot " + text6 + " in " + text5 + ": " + item3);
                    return DwarvenCommissionsMacroFeature.cachedItems;
                }
            }
        } else {
            return DwarvenCommissionsMacroFeature.cachedItems;
        }
    }

    static void processTargetBounded(DwarvenCommissionsMacroFeature self) {
        if (self.hasStateSecondary()) {
            Vec3 vec = MinecraftAccessor.getPlayer().position();
            BlockPos pos = (BlockPos) DwarvenCommissionsMacroFeature.lookupMap.get(DwarvenCommissionsMacroFeature.selectedEmissaryName);
            Iterable iterable = MinecraftAccessor.getLevel().players();
            Collection list = new ArrayList();
            for (Object item : iterable) {
                AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) item;
                if (!MobHeadTextureUtil.matchesPlayerPrimary(abstractClientPlayer) && abstractClientPlayer.isAlive() && WorldUtils.blockDistance(abstractClientPlayer.blockPosition(), pos) < 3.0 && WorldUtils.horizontalBlockDistance(abstractClientPlayer.blockPosition(), pos) < 2.0) {
                    list.add(item);
                }
            }
            iterable = (List) list;
            Iterator it = iterable.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item2 = it.next();
                if (!it.hasNext()) {
                    obj = item2;
                } else {
                    AbstractClientPlayer abstractClientPlayer2 = (AbstractClientPlayer) item2;
                    double distance = abstractClientPlayer2.position().distanceTo(vec);
                    do {
                        Object item3 = it.next();
                        AbstractClientPlayer abstractClientPlayer3 = (AbstractClientPlayer) item3;
                        double distance2 = abstractClientPlayer3.position().distanceTo(vec);
                        if (Double.compare(distance, distance2) > 0) {
                            item2 = item3;
                            distance = distance2;
                        }
                    } while (it.hasNext());
                    obj = item2;
                }
            }
            AbstractClientPlayer abstractClientPlayer4 = (AbstractClientPlayer) obj;
            if (abstractClientPlayer4 != null) {
                ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).invokePick(1.0F);
                if (MinecraftAccessor.getInstance().hitResult != null && MinecraftAccessor.getInstance().hitResult.getType() == Type.ENTITY && Objects.equals(((EntityHitResult) MinecraftAccessor.getInstance().hitResult).getEntity(), abstractClientPlayer4)) {
                    self.processActionCallback(((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetCached), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetFiltered));
                    return;
                }
                if (DwarvenCommissionsMacroFeature.alternateEnabled) {
                    self.processTargetEntity(abstractClientPlayer4);
                    return;
                }
            }
            self.resetState();
            BlockPathTarget blockPathTarget = SpatialTargetFactory.fromBlockPos((BlockPos) DwarvenCommissionsMacroFeature.primaryLookupMap.get(DwarvenCommissionsMacroFeature.selectedEmissaryName));
            obj = PathfindingEngine.INSTANCE;
            SpatialTarget spatialTarget = blockPathTarget;
            MacroTravelSettings travelConfig2 = self.getTravelConfig();
            Vec3 vec2 = abstractClientPlayer4 != null ? abstractClientPlayer4.getEyePosition() : null;
            Runnable task = DwarvenCommissionsMacroFeature::processTargetCompact;
            PathfindingEngine.handlePathfindingEngineExtra((PathfindingEngine) obj, spatialTarget, travelConfig2, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> DwarvenCommissionsMacroFeature.findFailedTo((java.lang.String) str)), 0.5, vec2), null, 8, null);
        }
    }

    static boolean hasPendingCommissionTarget(DwarvenCommissionsMacroFeature self) {
        int idx;
        if (NebulaRuntime.valueWithDefaultsAlt(NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getInventory().getSelectedItem().getHoverName().getString()), DwarvenCommissionsMacroFeature.secondaryItems, false, 2, null)) {
            idx = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        } else {
            Integer intVal = SkyBlockMenuHelper.INSTANCE.findCountSecondary(DwarvenCommissionsMacroFeature.secondaryItems);
            if (intVal == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "No pickaxe found in hotbar!");
                return false;
            }
            idx = intVal;
        }
        DwarvenCommissionsMacroFeature.count = idx;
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
        DwarvenCommissionsMacroFeature.index = intVal2;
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
        DwarvenCommissionsMacroFeature.primaryIndex = intVal2;
        String[] strs2 = new String[] { "ROYAL_PIGEON" };
        DwarvenCommissionsMacroFeature.secondaryIndex = SkyBlockMenuHelper.INSTANCE.resolveCount(strs2);
        DwarvenCommissionsMacroFeature.alternateNestedState = new BlockMiningController.MiningSettings(self.getReach().doubleValue(), self.getMovement(), self.getSneak(), self.getPacketMining(), self.getRotationDistanceThreshold().floatValue(), self.getSelectClosestRotations(), self.getMinerRotationDurationMultiplier().doubleValue());
        DwarvenCommissionsMacroFeature.gbERSb = new MeleeCombatStrategy(null, 1, null);
        DwarvenCommissionsMacroFeature.fallbackNestedState = new FireVeilController.CombatSettings(DwarvenCommissionsMacroFeature.gbERSb, self.getOneTapMode(), self.getUseAotvAbility(), new RotationSettings(self.getCombatRotationDurationMultiplier().doubleValue(), true, false, null, null, null, null, 124, null));
        return true;
    }

    static void processTargetInitial(DwarvenCommissionsMacroFeature self) {
        self.processTargetSecondary();
        if (!self.isCommissionReadyForClaim()) {
            if (!self.getUsePickaxeAbility() || !PickaxeAbilityManager.INSTANCE.isStateSecondary()) {
                if (!self.hasState()) {
                    if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                        PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                    } else if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                        JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                    } else if (!self.shouldSwitchToGoblinWeapon()) {
                        if (self.getUsePickaxeAbility()) {
                            PickaxeAbilityManager pickaxeAbilityManager = PickaxeAbilityManager.INSTANCE;
                            int idx = self.getMinPickobulusBlocks().intValue();
                            double value = 0.0;
                            double value2 = self.getReach().doubleValue();
                            Function1 callback;
                            if (DwarvenCommissionsMacroFeature.alternateClientClass != null) {
                                ConfigurableBlockSelector configurableBlockSelector = DwarvenCommissionsMacroFeature.alternateClientClass;
                                double value3 = value2;
                                double value4 = 0.0;
                                int index = idx;
                                PickaxeAbilityManager pickaxeAbilityManager2 = pickaxeAbilityManager;
                                Function1 callback2 = blockState -> DwarvenCommissionsMacroFeature.isState(configurableBlockSelector, (BlockState) blockState);
                                pickaxeAbilityManager = pickaxeAbilityManager2;
                                idx = index;
                                value = value4;
                                value2 = value3;
                                callback = callback2;
                            } else {
                                callback = null;
                            }
                            if (PickaxeAbilityManager.invokeWithDefaults(pickaxeAbilityManager, idx, value, value2, callback, 2, null)) {
                                PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, self.getBlueCheeseSwap(), ((Runnable) DwarvenCommissionsMacroFeature::processTargetActive), null, 4, null);
                                return;
                            }
                        }
                        MiningTargetController.Target target = MiningTargetController.acquireTargetDefault(DwarvenCommissionsMacroFeature.goblinTarget, self.getPreselectNextTarget(), null, 2, null);
                        if (target == null) {
                            NebulaChatLogger.logText(self.getMacroName(), "No block target found");
                            if (BlockMiningController.INSTANCE.isEnabledFallback()) {
                                BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
                                BlockMiningController.INSTANCE.updateState();
                            }
                        } else {
                            MiningTargetController.Target target2 = target;
                            if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == DwarvenCommissionsMacroFeature.count) {
                                BlockMiningController.INSTANCE.applyBlockPos(target2.getPos(), DwarvenCommissionsMacroFeature.goblinTarget.attachTargetCallbacks(DwarvenCommissionsMacroFeature.alternateNestedState, target2, ((kotlin.jvm.functions.Function1) pos -> DwarvenCommissionsMacroFeature.resolveBlockPos((BlockPos) pos))));
                            }
                        }
                    }
                }
            }
        }
    }

    static boolean isStateRemote(DwarvenCommissionsMacroFeature self) {
        if (DwarvenCommissionsMacroFeature.secondaryIndex == null && DwarvenCommissionsMacroFeature.internalItems.size() > 1) {
            List list = self.resolveItemsPrimary();
            Iterable iterable = list;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Pair pair = (Pair) obj;
                    if (Objects.equals(pair.getSecond(), "COMPLETE") && !DwarvenCommissionsMacroFeature.internalItems.contains(pair.getFirst())) {
                        flag = true;
                        break;
                    }
                }
            }
            boolean matched = flag;
            Iterable iterable2 = list;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                flag = false;
            } else {
                Iterator it2 = iterable2.iterator();
                flag = false;
                while (it2.hasNext()) {
                    Object item = it2.next();
                    Pair pair2 = (Pair) item;
                    if (!Objects.equals(pair2.getSecond(), "COMPLETE") && DwarvenCommissionsMacroFeature.internalItems.contains(pair2.getFirst())) {
                        flag = true;
                        break;
                    }
                }
            }
            boolean matched2 = flag;
            return matched || !matched2;
        } else {
            return true;
        }
    }

    static Integer resolveIndex(DwarvenCommissionsMacroFeature self, BlockPos pos) {
        int idx = self.getTitaniumCountRadius().intValue();
        BlockPos[] posArr = new BlockPos[] { pos, pos.offset(-idx, 0, -idx), null, null, null };
        posArr[2] = pos.offset(idx, 0, -idx);
        posArr[3] = pos.offset(-idx, 0, idx);
        posArr[4] = pos.offset(idx, 0, idx);
        List list = CollectionsKt.listOf(posArr);
        Iterable iterable = list;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = ((0) != 0);
        } else {
            label85: {
                for (Object item : iterable) {
                    BlockPos pos2 = (BlockPos) item;
                    if (!MinecraftAccessor.getLevel().isLoaded(pos2)) {
                        matched = ((1) != 0);
                        break label85;
                    }
                }
                matched = ((0) != 0);
            }
        }
        if (matched) {
            return null;
        } else {
            Iterable iterable2 = BlockPos.betweenClosed(pos.offset(-idx, -idx, -idx), pos.offset(idx, idx, idx));
            int titaniumCount = 0;
            if (!(iterable2 instanceof Collection && ((Collection) iterable2).isEmpty())) {
                for (Object item2 : iterable2) {
                    BlockPos pos3 = (BlockPos) item2;
                    if (pos3.distSqr(pos) <= (double) (idx * idx) && MiningBlockPresets.HighMithril.INSTANCE.getTitaniumPreset().matchesState(MinecraftAccessor.getLevel().getBlockState(pos3))) {
                        if (++titaniumCount < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
            }
            return titaniumCount;
        }
    }

    static void processTargetFinal(DwarvenCommissionsMacroFeature self) {
        if (CooldownTimer.hasElapsedWithDefaults(DwarvenCommissionsMacroFeature.cooldownTimer, false, 1, null)) {
            Iterable iterable = self.resolveItemsPrimary();
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Pair pair = (Pair) obj;
                    if (Objects.equals(pair.getSecond(), "COMPLETE")) {
                        flag = true;
                        break;
                    }
                }
            }
            if (flag && self.isStateRemote()) {
                self.processCommissionComplete();
                return;
            }
        }
        int idx = DwarvenCommissionsMacroFeature.primaryCount;
        if ((!(0 <= idx) || (idx >= 2)) && (!(6 <= idx) || (idx >= 8))) {
            if ((2 <= idx) && (idx < 6)) {
                self.processTargetPending();
            }
        } else {
            if (self.hasActiveMiningCommission()) {
                return;
            }
            if (self.canRunCommissionCycle()) {
                return;
            }
            self.processTargetInitial();
        }
    }

    static String getTextPrimary(DwarvenCommissionsMacroFeature self) {
        String fightingPrimal = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
        if (fightingPrimal == null) {
            fightingPrimal = JerryHandlerFeature.INSTANCE.getKillingJerry();
            if (fightingPrimal == null) {
                fightingPrimal = MithrilGourmandHandler.INSTANCE.getLabel();
                if (fightingPrimal == null) {
                    switch(self.resolveTargetExtended()) {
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
                            int idx = DwarvenCommissionsMacroFeature.primaryCount;
                            fightingPrimal = ((2 <= idx) && (idx < 6)) ? "Fighting mobs" : "Mining";
                            break;
                        case KillSentry:
                            fightingPrimal = "Killing Star Sentry";
                            break;
                        case Idle:
                            fightingPrimal = "Idle";
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
            }
        }
        return fightingPrimal;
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

    static String getText(DwarvenCommissionsMacroFeature self, String str) {
        Object pair = DwarvenCommissionsMacroFeature.secondaryLookupMap.get(str);
        if (pair == null) {
            return null;
        } else {
            Pair pair2 = ((Pair) pair);
            ToggleSetting toggleSetting = (ToggleSetting) pair2.component1();
            StringListSetting stringListSetting = (StringListSetting) pair2.component2();
            if (!(Boolean) toggleSetting.getValue()) {
                return null;
            } else if (((List) stringListSetting.getValue()).isEmpty()) {
                return "Custom " + str + " Spots is on, but no spots are listed";
            } else {
                Iterable value = (Iterable) stringListSetting.getValue();
                Iterator it = value.iterator();
                pair = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        String text = (String) obj;
                        if (DwarvenCommissionsMacroFeature.INSTANCE.resolveBlockPosAlt(text) != null) {
                            continue;
                        }
                        pair = obj;
                        break;
                    }
                Object text2 = (pair);
                if ((java.lang.String)(pair) == null) {
                    return null;
                } else {
                    String text3 = ((String) text2);
                    return "Invalid " + str + " spot \"" + text3 + "\", write it as X, Y, Z";
                }
            }
        }
    }

    static void processTargetPending(DwarvenCommissionsMacroFeature self) {
        final kotlin.jvm.functions.Function1 captured1 = entry -> DwarvenCommissionsMacroFeature.isEntry((java.util.Map.Entry) entry);
        DwarvenCommissionsMacroFeature.entryMap.entrySet().removeIf(((java.util.function.Predicate) arg -> DwarvenCommissionsMacroFeature.isTransformCallback(captured1, arg)));
        final kotlin.jvm.functions.Function1 captured2 = entry -> DwarvenCommissionsMacroFeature.isEntryPrimary((java.util.Map.Entry) entry);
        DwarvenCommissionsMacroFeature.primaryEntryMap.entrySet().removeIf(((java.util.function.Predicate) arg -> DwarvenCommissionsMacroFeature.isTransformCallbackPrimary(captured2, arg)));
        if (DwarvenCommissionsMacroFeature.targetEntity == null) {
            if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                return;
            }
            if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                return;
            }
            self.processTargetEntitySecondary(DwarvenCommissionsMacroFeature.primaryClientInterface.findBestEntity(DwarvenCommissionsMacroFeature.fallbackNestedState.getWeapon()));
            if (DwarvenCommissionsMacroFeature.targetEntity == null) {
                if (!FireVeilController.INSTANCE.isRunning()) {
                    self.processTargetResolved();
                }
                return;
            }
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            NebulaChatLogger.logText(self.getMacroName(), "Found target " + DwarvenCommissionsMacroFeature.targetEntity.getName().getString() + " " + DwarvenCommissionsMacroFeature.targetEntity.position());
        } else {
            LivingEntity livingEntity = DwarvenCommissionsMacroFeature.primaryClientInterface.resolveAttackEntity(DwarvenCommissionsMacroFeature.targetEntity, DwarvenCommissionsMacroFeature.fallbackNestedState.getWeapon());
            if (livingEntity != null) {
                NebulaChatLogger.logText(self.getMacroName(), "New target changed");
                self.processTargetEntitySecondary(livingEntity);
                FireVeilController.INSTANCE.stopTask();
            }
        }
        if (DwarvenCommissionsMacroFeature.targetEntity != null) {
            LivingEntity livingEntity2 = DwarvenCommissionsMacroFeature.targetEntity;
            FireVeilController.INSTANCE.updateFB(DwarvenCommissionsMacroFeature.jFXB, FireVeilController.CombatSettings.copyWithDefaults(DwarvenCommissionsMacroFeature.fallbackNestedState, null, false, false, false, false, false, false, null, null, null, null, ((Runnable) () -> DwarvenCommissionsMacroFeature.processTargetEntityPrimary(livingEntity2)), ((Runnable) () -> DwarvenCommissionsMacroFeature.registerTargetEntity(livingEntity2)), ((Runnable) () -> DwarvenCommissionsMacroFeature.registerFailedTo(livingEntity2)), null, null, null, 116735, null));
        }
    }

    static List getItems(DwarvenCommissionsMacroFeature self, String str) {
        Pair pair = (Pair) DwarvenCommissionsMacroFeature.secondaryLookupMap.get(str);
        if (pair == null) {
            return null;
        } else {
            Pair pair2 = pair;
            ToggleSetting toggleSetting = (ToggleSetting) pair2.component1();
            StringListSetting stringListSetting = (StringListSetting) pair2.component2();
            if (!(Boolean) toggleSetting.getValue()) {
                return (List) DwarvenMineLocations.getAREA_WAYPOINTS().get(str);
            } else {
                Iterable value = (Iterable) stringListSetting.getValue();
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(value, 10));
                for (Object item : value) {
                    String text = (String) item;
                    BlockPos pos = DwarvenCommissionsMacroFeature.INSTANCE.resolveBlockPosAlt(text);
                    if (pos == null) {
                        return null;
                    }
                    list.add(pos);
                }
                Collection collection = (List) list;
                Collection collection2;
                if (collection.isEmpty()) {
                    collection2 = null;
                } else {
                    collection2 = collection;
                }
                return (List) collection2;
            }
        }
    }

    static List resolveItemsPrimary(DwarvenCommissionsMacroFeature self) {
        List strippedLines = TabListManager.INSTANCE.getStrippedLines();
        if (DwarvenCommissionsMacroFeature.checkedItems == strippedLines) {
            return DwarvenCommissionsMacroFeature.filteredItems;
        } else {
            DwarvenCommissionsMacroFeature.checkedItems = strippedLines;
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
            DwarvenCommissionsMacroFeature.filteredItems = list;
            return DwarvenCommissionsMacroFeature.filteredItems;
        }
    }

    static void onRender3DEvent(DwarvenCommissionsMacroFeature self, Render3DEvent render3DEvent) {
        Iterable iterable = DwarvenCommissionsMacroFeature.resolvedItems;
        for (Object item : iterable) {
            Pair pair = (Pair) item;
            BlockPos pos = (BlockPos) pair.component1();
            VeinTargetSelector.Evaluation evaluation = (VeinTargetSelector.Evaluation) pair.component2();
            Color color = evaluation.isFullyUtilized() ? new Color(0, 200, 255) : (evaluation.getNeighborCount() > 0 ? new Color(255, 170, 0) : new Color(255, 50, 50));
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), new Color(color.getRed(), color.getGreen(), color.getBlue(), 35), new Color(color.getRed(), color.getGreen(), color.getBlue(), 100), 0.0, false, false, 24, null);
        }
        if (self.getMiningSpreadHeatmap() && DwarvenCommissionsMacroFeature.goblinTarget != null) {
            Set trackedBlocks = DwarvenCommissionsMacroFeature.goblinTarget.getTrackedBlocks();
            if (trackedBlocks != null) {
                Iterable iterable2 = trackedBlocks;
                for (Object item2 : iterable2) {
                    BlockPos pos2 = (BlockPos) item2;
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2), new Color(255, 100, 0, 65), new Color(255, 100, 0, 160), 0.0, false, false, 24, null);
                }
            }
        }
        BlockPos pos3 = DwarvenCommissionsMacroFeature.goblinTarget != null ? DwarvenCommissionsMacroFeature.goblinTarget.getCurrentTargetPos() : null;
        BlockPos pos4 = DwarvenCommissionsMacroFeature.goblinTarget != null ? DwarvenCommissionsMacroFeature.goblinTarget.getNextTargetPos() : null;
        if (pos3 != null || pos4 != null) {
            if (pos3 != null) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos3), new Color(0, 255, 30, 110), new Color(0, 255, 30, 200), 0.0, false, false, 24, null);
            }
            if (pos4 != null) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos4), new Color(0, 255, 30, 55), new Color(0, 255, 30, 120), 0.0, false, false, 24, null);
            }
        }
    }

    static void processTargetResolved(DwarvenCommissionsMacroFeature self) {
        if (!DwarvenCommissionsMacroFeature.pendingQueue.isEmpty()) {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Vec3 vec = player.position();
                    if (vec != null) {
                        Vec3 vec2 = vec;
                        Iterable iterable = DwarvenCommissionsMacroFeature.pendingQueue;
                        Collection list = new ArrayList();
                        for (Object item : iterable) {
                            Vec3 vec3 = (Vec3) item;
                            if (vec2.distanceTo(vec3) > 20.0) {
                                list.add(item);
                            }
                        }
                        List list2 = (List) list;
                        Vec3 vec4 = (Vec3) CollectionsKt.randomOrNull(list2, Random.Default);
                        if (vec4 == null) {
                            vec4 = (Vec3) CollectionsKt.random(DwarvenCommissionsMacroFeature.pendingQueue, Random.Default);
                        }
                        Vec3 vec5 = vec4;
                        NebulaChatLogger.logText(self.getMacroName(), "Wandering to " + vec5);
                        PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec5), self.getTravelConfig(), new PathfindingEngine.Settings(2.0), null, 8, null);
                        return;
                    }
                }
            }
        }
    }

    static void processTargetEntityPrimary(LivingEntity livingEntity) {
        Vec3 vec = livingEntity.position();
        Iterable iterable = DwarvenCommissionsMacroFeature.pendingQueue;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            label48: {
                for (Object item : iterable) {
                    Vec3 vec2 = (Vec3) item;
                    if (vec2.distanceTo(vec) <= 3.0) {
                        flag = false;
                        break label48;
                    }
                }
                flag = true;
            }
        }
        if (flag) {
            if (DwarvenCommissionsMacroFeature.pendingQueue.size() >= 50) {
                DwarvenCommissionsMacroFeature.pendingQueue.removeFirst();
            }
            DwarvenCommissionsMacroFeature.pendingQueue.add(vec);
        }
        Map map = DwarvenCommissionsMacroFeature.entryMap;
        CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
        map.put(livingEntity, cooldownTimer2);
        DwarvenCommissionsMacroFeature.INSTANCE.clearRuntimeState();
    }

    static void onReceive(DwarvenCommissionsMacroFeature self, ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if ((self.getAutoRefuel() || !AutoDrillRefuelTask.INSTANCE.canHandleLabel(str)) && !str.startsWith("You need a tool with a Breaking Power of")) {
            DwarvenCommissionsMacroFeature.itBelongsToAnotherPlayer.applyText(str);
            if (self.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.DoCommission) {
                if (!str.contains(":")) {
                    if (str.contains("This goblin does not") && DwarvenCommissionsMacroFeature.targetEntity != null) {
                        Map map = DwarvenCommissionsMacroFeature.entryMap;
                        LivingEntity livingEntity = DwarvenCommissionsMacroFeature.targetEntity;
                        CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.SECONDS));
                        map.put(livingEntity, cooldownTimer2);
                        self.processTargetEntitySecondary(null);
                    } else if (str.contains("is currently Hunting this monster") && DwarvenCommissionsMacroFeature.targetEntity != null) {
                        Map map2 = DwarvenCommissionsMacroFeature.entryMap;
                        LivingEntity livingEntity2 = DwarvenCommissionsMacroFeature.targetEntity;
                        CooldownTimer cooldownTimer3 = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.SECONDS));
                        map2.put(livingEntity2, cooldownTimer3);
                        self.processTargetEntitySecondary(null);
                    } else if (str.endsWith("Commission Complete! Visit the King to claim your rewards!")) {
                        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetBounded));
                    }
                }
            }
        } else {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
        }
    }

    static void resetTransientState(DwarvenCommissionsMacroFeature self) {
        self.clearRuntimeState();
        self.updateState(DwarvenCommissionsMacroFeature.Mode.Start);
        RouteExecutor.INSTANCE.processTarget();
        DwarvenCommissionsMacroFeature.primaryCount = -1;
        DwarvenCommissionsMacroFeature.currentMiningArea = "";
        DwarvenCommissionsMacroFeature.internalItems = CollectionsKt.emptyList();
        DwarvenCommissionsMacroFeature.enabled = false;
        DwarvenCommissionsMacroFeature.secondaryCount = 0;
        self.updateText("");
        self.processFactor(0.0F);
        DwarvenCommissionsMacroFeature.alternateCount = -1;
        DwarvenCommissionsMacroFeature.selectedEmissaryName = null;
        DwarvenCommissionsMacroFeature.secondaryEnabled = false;
        int idx = DwarvenCommissionsMacroFeature.extendedCount++;
        DwarvenCommissionsMacroFeature.clientInterface = null;
        DwarvenCommissionsMacroFeature.alternateEnabled = false;
        DwarvenCommissionsMacroFeature.internalCount = 0;
        DwarvenCommissionsMacroFeature.entryMap.clear();
        DwarvenCommissionsMacroFeature.primaryEntryMap.clear();
        DwarvenCommissionsMacroFeature.pendingQueue.clear();
        DwarvenCommissionsMacroFeature.itBelongsToAnotherPlayer.resetState();
    }

    static boolean isState(ConfigurableBlockSelector configurableBlockSelector, BlockState blockState) {
        Iterable blockRules = configurableBlockSelector.getBlockRules();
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

    static boolean isBlockState(BlockState blockState) {
        Iterable pureRedstonePreset = MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset();
        boolean flag;
        if (pureRedstonePreset instanceof Collection && ((Collection) pureRedstonePreset).isEmpty()) {
            flag = false;
        } else {
            Iterator it = pureRedstonePreset.iterator();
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

    static Pair resolvePair(DwarvenCommissionsMacroFeature self, String str) {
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

    static void clearRuntimeState(DwarvenCommissionsMacroFeature self) {
        RouteExecutor.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopTask();
        AutoDrillRefuelTask.INSTANCE.stopTask();
        MithrilGourmandHandler.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
        DwarvenCommissionsMacroFeature.itBelongsToAnotherPlayer.processTarget();
        if (DwarvenCommissionsMacroFeature.goblinTarget != null) {
            DwarvenCommissionsMacroFeature.goblinTarget.resetAll();
        }
        DwarvenCommissionsMacroFeature.resolvedItems = CollectionsKt.emptyList();
        DwarvenCommissionsMacroFeature.entryCache.invalidateAll();
        DwarvenCommissionsMacroFeature.primaryEntryCache.invalidateAll();
        FireVeilController.INSTANCE.stopTask();
        self.processTargetEntitySecondary(null);
        DwarvenCommissionsMacroFeature.primaryTargetEntity = null;
        self.resetState();
    }

    static String resolveMithril(DwarvenCommissionsMacroFeature self, int idx, String str) {
        return switch(idx) {
            case 0 ->
                str + " Mithril";
            case 1 ->
                str + " Titanium";
            case 2 ->
                "Glacite Walker Slayer";
            case 3 ->
                "Goblin Slayer";
            case 4 ->
                "Treasure Hoarder Puncher";
            case 5 ->
                "Mines Slayer";
            case 6 ->
                "Mithril Miner";
            case 7 ->
                "Titanium Miner";
            default ->
                "Unknown";
        };
    }

    static boolean canRunCommissionCycle(DwarvenCommissionsMacroFeature self) {
        if (DwarvenCommissionsMacroFeature.blockPos == null) {
            return false;
        } else {
            BlockPos pos = DwarvenCommissionsMacroFeature.blockPos;
            VeinContestTracker.VeinClaim earliestClaimNearBlockDefault = VeinClaimCache.getEarliestClaimNearBlockDefault(DwarvenCommissionsMacroFeature.secondaryClientClass, pos, 0.0, 2, null);
            if (earliestClaimNearBlockDefault != null) {
                VeinContestTracker.VeinClaim veinClaim = earliestClaimNearBlockDefault;
                earliestClaimNearBlockDefault = veinClaim.isConfirmed() ? veinClaim : null;
                if (earliestClaimNearBlockDefault != null) {
                    VeinContestTracker.VeinClaim veinClaim2 = earliestClaimNearBlockDefault;
                    NebulaChatLogger.processTextPrimary(self.getMacroName(), veinClaim2.getPlayerName() + " is mining at this spot, going to a different one...");
                    self.clearRuntimeState();
                    int idx = DwarvenCommissionsMacroFeature.alternateCount++;
                    self.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
                    return true;
                }
            }
            return false;
        }
    }

    static Unit resolveActionCallbackPrimary(Function0 action) {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        DwarvenCommissionsMacroFeature.Mode mode;
        if (DwarvenCommissionsMacroFeature.INSTANCE.isParentScreen(screen)) {
            if (action != null) {
                action.invoke();
            }
            DwarvenCommissionsMacroFeature.internalCount = 10;
            mode = DwarvenCommissionsMacroFeature.Mode.CheckOutCommissions;
        } else {
            if (screen instanceof AbstractContainerScreen) {
                MinecraftAccessor.getPlayer().closeContainer();
            } else {
                MinecraftAccessor.getInstance().gui.setScreen(null);
            }
            mode = DwarvenCommissionsMacroFeature.Mode.OpenCommissions;
        }
        DwarvenCommissionsMacroFeature.INSTANCE.updateState(mode);
        return Unit.INSTANCE;
    }

    static boolean shouldReturnBack(DwarvenCommissionsMacroFeature self) {
        boolean flag;
        if (MithrilGourmandHandler.INSTANCE.isRunning()) {
            flag = MithrilGourmandHandler.INSTANCE.isReadyPrimary();
        } else {
            label40: if (self.resolveTargetExtended() != DwarvenCommissionsMacroFeature.Mode.GoToCommission) {
                if (self.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.DoCommission) {
                    int idx = DwarvenCommissionsMacroFeature.primaryCount;
                    if ((!(2 <= idx) || (idx >= 6)) && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && !MiningStatsFetcher.INSTANCE.isEnabledAux()) {
                        break label40;
                    }
                }
                return false;
            }
            flag = true;
        }
        return flag;
    }

    static boolean isCommissionReadyForClaim(DwarvenCommissionsMacroFeature self) {
        if (!self.getAutoRefuel()) {
            return false;
        } else if (!AutoDrillRefuelTask.INSTANCE.canHandleCount(self.getFuelThreshold().intValue())) {
            return false;
        } else {
            DwarvenCommissionsMacroFeature.Mode mode = self.resolveTargetExtended();
            self.updateState(DwarvenCommissionsMacroFeature.Mode.Idle);
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            BlockMiningController.INSTANCE.stopTask();
            RouteExecutor.INSTANCE.stopTask();
            AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, self.createCompletionCallback(((Runnable) () -> DwarvenCommissionsMacroFeature.logSettingState(mode))));
            return true;
        }
    }

    static boolean hasStateSecondary(DwarvenCommissionsMacroFeature self) {
        if (DwarvenCommissionsMacroFeature.selectedEmissaryName != null) {
            return true;
        } else if (DwarvenCommissionsMacroFeature.secondaryEnabled) {
            return false;
        } else {
            DwarvenCommissionsMacroFeature.secondaryEnabled = true;
            int idx = DwarvenCommissionsMacroFeature.extendedCount;
            Vec3 vec = MinecraftAccessor.getPlayer().position();
            Collection collection = !self.getReachedMilestone() ? CollectionsKt.take(DwarvenCommissionsMacroFeature.lookupMap.entrySet(), 1) : DwarvenCommissionsMacroFeature.lookupMap.entrySet();
            Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new GoingToTask(collection, snappedStartPos, vec, idx, null));
            return false;
        }
    }
}
