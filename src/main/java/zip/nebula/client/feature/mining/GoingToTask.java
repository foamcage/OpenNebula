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

public final class GoingToTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public Object receiver;

        public final Collection collection;

        public final Vec3 position;

        public final Vec3 primaryPosition;

        public final int count;

        public GoingToTask(Collection collection2, Vec3 position2, Vec3 primaryPosition2, int count2, Continuation continuation) {
            super(2, continuation);
            this.collection = collection2;
            this.position = position2;
            this.primaryPosition = primaryPosition2;
            this.count = count2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            int idx = 0;
            int index = 0;
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    boolean flag = false;
                    ObjectRef objectRef = new ObjectRef();
                    Iterable collection2 = this.collection;
                    Vec3 position2 = this.position;
                    boolean matched = false;
                    Iterator it = collection2.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        Object item = it.next();
                        Object item2;
                        if (!it.hasNext()) {
                            item2 = (PathResult) item;
                        } else {
                            label75: {
                                Entry entry = (Entry) item;
                                item2 = PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, position2, WorldUtils.topCenterOf((BlockPos) entry.getValue()), DurationKt.toDuration(50, DurationUnit.MILLISECONDS), null, null, false, false, 88, null);
                                if (item2 != null) {
                                    List keynodes = ((PathResult)(item2)).getKeynodes();
                                    if (keynodes != null) {
                                        idx = keynodes.size();
                                        break label75;
                                    }
                                }
                                flag = true;
                                idx = 0;
                            }
                            int index2 = idx;
                            do {
                                Object item3;
                                label67: {
                                    item3 = it.next();
                                    Entry entry2 = (Entry) item3;
                                    item2 = PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, position2, WorldUtils.topCenterOf((BlockPos) entry2.getValue()), DurationKt.toDuration(50, DurationUnit.MILLISECONDS), null, null, false, false, 88, null);
                                    if (item2 != null) {
                                        List keynodes2 = ((PathResult)(item2)).getKeynodes();
                                        if (keynodes2 != null) {
                                            index = keynodes2.size();
                                            break label67;
                                        }
                                    }
                                    flag = true;
                                    index = 0;
                                }
                                int index3 = index;
                                if (index2 > index3) {
                                    item = item3;
                                    index2 = index3;
                                }
                            } while (it.hasNext());
                            item2 = (PathResult) item;
                        }
                        objectRef.element = item2;
                        if (flag) {
                            collection2 = this.collection;
                            position2 = this.primaryPosition;
                            matched = false;
                            it = collection2.iterator();
                            if (!it.hasNext()) {
                                throw new NoSuchElementException();
                            }
                            item = it.next();
                            if (!it.hasNext()) {
                                item2 = (PathResult) item;
                            } else {
                                Entry entry3 = (Entry) item;
                                double value = WorldUtils.distanceFromCorner((BlockPos) entry3.getValue(), position2);
                                do {
                                    Object item4 = it.next();
                                    Entry entry4 = (Entry) item4;
                                    double value2 = WorldUtils.distanceFromCorner((BlockPos) entry4.getValue(), position2);
                                    if (Double.compare(value, value2) > 0) {
                                        item = item4;
                                        value = value2;
                                    }
                                } while (it.hasNext());
                                item2 = (PathResult) item;
                            }
                            objectRef.element = item2;
                        }
                        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> GoingToTask.processCount(this.count, objectRef)));
                        return Unit.INSTANCE;
                    }
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            GoingToTask goingToTask = new GoingToTask(this.collection, this.position, this.primaryPosition, this.count, continuation);
            goingToTask.receiver = obj;
            return goingToTask;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((GoingToTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processCount(int idx, ObjectRef objectRef) {
            if (idx == DwarvenCommissionsMacroFeature.getExtendedCount()) {
                DwarvenCommissionsMacroFeature.setSecondaryEnabled(false);
                DwarvenCommissionsMacroFeature.setSelectedEmissaryName((String) ((Entry) objectRef.element).getKey());
                NebulaChatLogger.processText(DwarvenCommissionsMacroFeature.INSTANCE.getMacroName(), "Going to emissary " + DwarvenCommissionsMacroFeature.getPrimaryFlowSentinel() + "...");
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }
