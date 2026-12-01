package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.CraftingIngredient;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.farming.WiltedBerberisHudOverlay;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
public final class WiltedBerberisMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final WiltedBerberisMacroFeature INSTANCE = new WiltedBerberisMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final KeybindSetting toggleWiltedBerberisSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Wilted Berberis", null, ((kotlin.jvm.functions.Function1) boolVal -> WiltedBerberisMacroFeature.handleBerberisMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final AreaRequirement dreadfarm = new AreaRequirement("Dreadfarm", ((kotlin.jvm.functions.Function0) () -> WiltedBerberisMacroFeature.canWiltedBerberisMacroFeature((WiltedBerberisMacroFeature) (INSTANCE))));

    public static final MacroStatsTracker.NamedEntry collectedStat = INSTANCE.getSessionStats().getText("Collected");

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List WILTED_BERBERIS_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Wilted Berberis Stats", null, ((kotlin.jvm.functions.Function0) WiltedBerberisMacroFeature::shouldBerberisMacroFast), null, WiltedBerberisMacroFeature.BerberisHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final ToggleSetting turboModeSettingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Turbo Mode", null, null, null, 28, null);

    public static final SliderSetting disableTurboModePlayerRangeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.0, "Disable Turbo Mode Player Range", null, 0.0, 20.0, 1, null, ((kotlin.jvm.functions.Function0) WiltedBerberisMacroFeature::shouldBerberisMacroNow), null, 324, null);

    public static final SliderSetting delayAfterBreakMsSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.0, "Delay After Berberis Break", null, 0.0, 500.0, 0, null, null, null, 484, null);

    public static final DropdownSetting fieldSelectionDelegate;

    public static final DropdownSetting occupiedFieldActionDelegate;

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.7, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null);

    public static final List ITEMS;

    public static final CraftingRecipe berberisFuelInjector;

    public static final Set TRACKED_SET;

    public static WiltedBerberisMacroFeature.MacroState macroState = WiltedBerberisMacroFeature.MacroState.Idle;

    public static WiltedBerberisMacroFeature.BerberisField berberisField;

    public static BlockPos targetPos;

    public static BlockPos activeTargetPos;

    public static BlockPos currentTargetPos;

    public static Vec3 targetPosition;

    public static Vec3 activeTargetPosition;

    public static Pair pairValue;

    public static Instant lastTriggeredAt;

    public static BlockPos primaryTargetPos;

    public static RotationHandle rotationHandle;

    public static RotationHandle activeRotationHandle;

    public static BlockPos secondaryTargetPos;

    public static final List ACTIVE_ITEMS = new ArrayList();

    public static int counter;

    public static boolean active;

    public static boolean currentActive;

    public static boolean primaryActive;

    public static boolean secondaryActive;

    public static boolean cachedActive;

    public static boolean nextActive;

    public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();

    public static final Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();

    public static final List CURRENT_ITEMS = new ArrayList();

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));

    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));

    public static final CooldownTimer primaryTimeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

    public static final CooldownTimer secondaryTimeoutTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));

    public static final InputController.CpsClicker isInFarmAreaRef = new InputController.CpsClicker(2, 3);

    private Number getDelayAfterBreakMs() {
        return (Number) delayAfterBreakMsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static BlockPos resolveBlockPos(WiltedBerberisMacroFeature wiltedBerberisMacroFeature, BlockPos pos, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        return wiltedBerberisMacroFeature.resolveBlockPos(pos, flag);
    }

    public static final Unit handleText(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    private void handleBerberisField(WiltedBerberisMacroFeature.BerberisField berberisField2) {
        Vec3 vec = WorldUtils.topCenterOf(berberisField2.getSeed()).add(0.0, 1.0, 0.0);
        if (this.canBerberisField(berberisField2, MinecraftAccessor.getPlayer().blockPosition())) {
            this.updateBerberisMacroFallback();
            activeRotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(vec), null, false, 6, null);
        } else {
            this.updateBerberisMacroCore();
            nextActive = true;
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(berberisField2.getSeed()), null, new PathfindingEngine.Settings(1.0, vec, false), null, 10, null);
        }
    }

    private void resetBerberisField(WiltedBerberisMacroFeature.BerberisField berberisField2) {
        this.clearRuntimeState();
        ACTIVE_ITEMS.clear();
        counter = 0;
        active = false;
        currentActive = false;
        this.updateBerberisMacroStep();
        targetPos = berberisField2.getSeed();
        berberisField = berberisField2;
        this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
    }

    private void resetBerberisMacro() {
        if (primaryActive && !active) {
            ACTIVE_ITEMS.clear();
            counter = 0;
            currentActive = false;
            active = true;
        }
    }

    private boolean collectBlockPos(BlockPos pos, BlockPos pos2) {
        Vec3 vec = WorldUtils.bottomCenterOf(pos).add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        Vec3 vec2 = WorldUtils.centerOf(pos2);
        return !(vec.distanceTo(vec2) > 4.5) && (RaycastUtil.INSTANCE.didHitBlock(RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, false, false, false, false, null, 124, null), pos2));
    }

    public static final boolean canBlockPos(BlockPos pos) {
        return !Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH) || activeLookupCache.getIfPresent(pos) != null;
    }

    private void updateBerberisMacro() {
        this.resetBerberisMacro();
        final kotlin.jvm.functions.Function1 captured1 = itemEntity -> WiltedBerberisMacroFeature.canItemEntity((ItemEntity) itemEntity);
        CURRENT_ITEMS.removeIf(((java.util.function.Predicate) arg -> WiltedBerberisMacroFeature.dispatchHandlerCallbackSafe(captured1, arg)));
        List list = CollectionsKt.toList(CURRENT_ITEMS);
        if (list.isEmpty()) {
            CURRENT_ITEMS.clear();
            DropsPickerTask.INSTANCE.stopTask();
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        } else if (!DropsPickerTask.INSTANCE.isRunning()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            DropsPickerTask.INSTANCE.processTarget(new DropsPickerTask.DropsPickerTarget(list), new DropsPickerTask.DropsPickerSettings(false, ((Runnable) () -> WiltedBerberisMacroFeature.handleItems(list))));
        }
    }

    public static final Unit collectBlockPosAlt(BlockPos pos, String str) {
        activeLookupCache.put(pos, Unit.INSTANCE);
        activeTargetPos = null;
        currentTargetPos = null;
        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        return Unit.INSTANCE;
    }

    public final MacroStatsTracker.NamedEntry getCollectedStat() {
        return collectedStat;
    }

    private List collectItems() {
        Iterable iterable = ITEMS;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            Set set = INSTANCE.collectTrackedSet(pos);
            Set set2 = !set.isEmpty() ? set : null;
            WiltedBerberisMacroFeature.BerberisField berberisField2;
            if (set2 != null) {
                Set set3 = set2;
                berberisField2 = new WiltedBerberisMacroFeature.BerberisField(pos, set3);
            } else {
                berberisField2 = null;
            }
            if (berberisField2 != null) {
                WiltedBerberisMacroFeature.BerberisField berberisField3 = berberisField2;
                list.add(berberisField3);
            }
        }
        return (List) list;
    }

    public static final void handleBlockPos(BlockPos pos) {
        INSTANCE.handleBlockPosNow(pos);
    }

    private void recordBlockPos(BlockPos pos) {
        Vec3 vec = WorldUtils.topCenterOf(pos).add(0.0, -0.8, 0.0);
        if (MinecraftAccessor.getPlayer().position().distanceTo(vec) <= 2.0) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            currentTargetPos = null;
        } else {
            BlockPos pos2 = currentTargetPos;
            if (currentTargetPos == null) {
                pos2 = this.resolveBlockPos(pos, true);
                if (pos2 == null) {
                    return;
                }
            }
            BlockPos pos3 = pos2;
            currentTargetPos = pos3;
            SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos3);
            Runnable task = WiltedBerberisMacroFeature::updateBerberisMacroCustom;
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> WiltedBerberisMacroFeature.handleTextSafe((java.lang.String) str)), 1.5, vec, false), null, 10, null);
        }
    }

    private boolean hasBerberisMacro() {
        return this.shouldBerberisMacroSafe() && activeTargetPos != null && (macroState == WiltedBerberisMacroFeature.MacroState.GoToTarget || macroState == WiltedBerberisMacroFeature.MacroState.BreakTarget);
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final Unit handleBerberisMacro(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        berberisField = null;
        ACTIVE_ITEMS.clear();
        counter = 0;
        active = false;
        currentActive = false;
        primaryActive = false;
        secondaryActive = false;
        cachedActive = false;
        lookupCache.invalidateAll();
        activeLookupCache.invalidateAll();
        primaryTimeoutTimer.reset();
        secondaryTimeoutTimer.reset();
        this.handleMacroState(WiltedBerberisMacroFeature.MacroState.Start);
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getDreadfarm();
    }

    private int getOccupiedFieldAction() {
        return ((Number) occupiedFieldActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
    }

    private Set collectTrackedSet(BlockPos pos) {
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.FARMLAND)) {
            return SetsKt.emptySet();
        } else {
            HashSet set = new HashSet();
            ArrayDeque arrayDeque = new ArrayDeque();
            arrayDeque.add(pos);
            set.add(pos);
            while (!arrayDeque.isEmpty()) {
                BlockPos pos2 = (BlockPos) arrayDeque.removeFirst();
                for (int i = -1; i < 2; i++) {
                    for (int j = -1; j < 2; j++) {
                        for (int k = -1; k < 2; k++) {
                            BlockPos pos3 = pos2.offset(i, j, k);
                            if (!set.contains(pos3) && !(WorldUtils.blockDistance(pos3, pos) > 128.0) && Objects.equals(WorldUtils.getBlockStateOrCached(pos3).getBlock(), Blocks.FARMLAND)) {
                                set.add(pos3);
                                arrayDeque.add(pos3);
                            }
                        }
                    }
                }
            }
            return set;
        }
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return dreadfarm;
    }

    private BlockPos resolveBlockPos(BlockPos pos, boolean flag) {
        BlockPos pos2 = MinecraftAccessor.getPlayer().blockPosition();
        BlockPos pos3 = flag ? pos : pos2;
        int idx = pos.getX() - 3;
        int index = pos.getX() + 3;
        int index2 = pos.getY() - 3;
        int index3 = pos.getY() + 2;
        int index4 = pos.getZ() - 3;
        int index5 = pos.getZ() + 3;
        BlockPos pos4 = null;
        double value = 0.0;
        value = Double.MAX_VALUE;
        int index6 = idx;
        int index7 = index2;
        int index8 = index4;
        int index9 = index;
        int index10 = index3;
        int index11 = index5;
        CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        final double[] bestDistBox = new double[]{ value };
        final BlockPos[] bestPosBox = new BlockPos[]{ pos4 };
        BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index6, index7, index8, index9, index10, index11, entry -> {
            BlockState blockState = entry.state;
            BlockPos pos5 = entry.pos;
            Set blocks = berberisField != null ? berberisField.getBlocks() : null;
            if (blocks != null && blocks.contains(pos5)
                    && PlayerSpatialUtil.isStandableBlockState(pos5, blockState)
                    && INSTANCE.collectBlockPos(pos5, pos)) {
                double dist = WorldUtils.blockDistance(pos5, pos3);
                if (dist < bestDistBox[0]) {
                    bestDistBox[0] = dist;
                    bestPosBox[0] = entry.toImmutablePos();
                }
            }
        });
        value = bestDistBox[0];
        pos4 = bestPosBox[0];
        return pos4;
    }

    private boolean shouldBerberisMacro() {
        String[] strs = new String[] { "Wand of Farming" };
        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
        if (intVal == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must have a Wand of Farming in your hotbar to use this macro.");
            return false;
        } else {
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.Idle);
            HotbarSlotStack.INSTANCE.processCount(intVal, "wiltedberberis-wand", ((kotlin.jvm.functions.Function0) WiltedBerberisMacroFeature::updateBerberisMacroRelaxed));
            return true;
        }
    }

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    private WiltedBerberisMacroFeature.BerberisField resolveBerberisField(List list) {
        if (list.isEmpty()) {
            return null;
        } else {
            return switch(this.getFieldSelection()) {
                case 1 ->
                    {
                        Iterable iterable = list;
                        Iterator it = iterable.iterator();
                        Object obj;
                        if (!it.hasNext()) {
                            obj = null;
                        } else {
                            Object item = it.next();
                            if (!it.hasNext()) {
                                obj = item;
                            } else {
                                WiltedBerberisMacroFeature.BerberisField berberisField2 = (WiltedBerberisMacroFeature.BerberisField) item;
                                int count = berberisField2.getBlocks().size();
                                do {
                                    Object item2 = it.next();
                                    WiltedBerberisMacroFeature.BerberisField berberisField3 = (WiltedBerberisMacroFeature.BerberisField) item2;
                                    int count2 = berberisField3.getBlocks().size();
                                    if (count > count2) {
                                        item = item2;
                                        count = count2;
                                    }
                                } while (it.hasNext());
                                obj = item;
                            }
                        }
                        yield (WiltedBerberisMacroFeature.BerberisField) obj;
                    }
                case 2 ->
                    {
                        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition().below();
                        Iterable iterable2 = list;
                        Iterator it2 = iterable2.iterator();
                        Object item3;
                        item3 = null;
                        while (it2.hasNext()) {
                            Object item4 = it2.next();
                            WiltedBerberisMacroFeature.BerberisField berberisField4 = (WiltedBerberisMacroFeature.BerberisField) item4;
                            Iterable blocks = berberisField4.getBlocks();
                            boolean flag;
                            if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                                flag = false;
                            } else {
                                Iterator it3 = blocks.iterator();
                                flag = false;
                                while (it3.hasNext()) {
                                    Object item5 = it3.next();
                                    BlockPos pos2 = (BlockPos) item5;
                                    if (pos2.getX() == pos.getX() && pos2.getZ() == pos.getZ()) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                            if (flag) {
                                item3 = item4;
                                break;
                            }
                        }
                        if (item3 != null) {
                            yield (WiltedBerberisMacroFeature.BerberisField) item3;
                        }
                        if (targetPos != null) {
                            BlockPos pos3 = targetPos;
                            Iterable iterable3 = list;
                            Iterator it4 = iterable3.iterator();
                            item3 = null;
                            while (it4.hasNext()) {
                                    Object item6 = it4.next();
                                    WiltedBerberisMacroFeature.BerberisField berberisField5 = (WiltedBerberisMacroFeature.BerberisField) item6;
                                    if (!Objects.equals(berberisField5.getSeed(), pos3)) {
                                        continue;
                                    }
                                    item3 = item6;
                                    break;
                                }
                            if (item3 != null) {
                                yield (WiltedBerberisMacroFeature.BerberisField) item3;
                            }
                        }
                        Iterable iterable4 = list;
                        Iterator it5 = iterable4.iterator();
                        if (!it5.hasNext()) {
                            item3 = null;
                        } else {
                            Object item7 = it5.next();
                            if (!it5.hasNext()) {
                                item3 = item7;
                            } else {
                                WiltedBerberisMacroFeature.BerberisField berberisField6 = (WiltedBerberisMacroFeature.BerberisField) item7;
                                double value = WorldUtils.blockDistance(berberisField6.getSeed(), MinecraftAccessor.getPlayer().blockPosition());
                                do {
                                    Object item8 = it5.next();
                                    WiltedBerberisMacroFeature.BerberisField berberisField7 = (WiltedBerberisMacroFeature.BerberisField) item8;
                                    double value2 = WorldUtils.blockDistance(berberisField7.getSeed(), MinecraftAccessor.getPlayer().blockPosition());
                                    if (Double.compare(value, value2) > 0) {
                                        item7 = item8;
                                        value = value2;
                                    }
                                } while (it5.hasNext());
                                item3 = item7;
                            }
                        }
                        yield (WiltedBerberisMacroFeature.BerberisField) item3;
                    }
                default ->
                    {
                        Iterable iterable5 = list;
                        Iterator it6 = iterable5.iterator();
                        Object item9;
                        if (!it6.hasNext()) {
                            item9 = null;
                        } else {
                            Object item10 = it6.next();
                            if (!it6.hasNext()) {
                                item9 = item10;
                            } else {
                                WiltedBerberisMacroFeature.BerberisField berberisField8 = (WiltedBerberisMacroFeature.BerberisField) item10;
                                double value3 = WorldUtils.blockDistance(berberisField8.getSeed(), MinecraftAccessor.getPlayer().blockPosition());
                                do {
                                    Object item11 = it6.next();
                                    WiltedBerberisMacroFeature.BerberisField berberisField9 = (WiltedBerberisMacroFeature.BerberisField) item11;
                                    double value4 = WorldUtils.blockDistance(berberisField9.getSeed(), MinecraftAccessor.getPlayer().blockPosition());
                                    if (Double.compare(value3, value4) > 0) {
                                        item10 = item11;
                                        value3 = value4;
                                    }
                                } while (it6.hasNext());
                                item9 = item10;
                            }
                        }
                        yield (WiltedBerberisMacroFeature.BerberisField) item9;
                    }
            };
        }
    }

    private boolean isBlockPos(BlockPos pos) {
        if (berberisField == null) {
            return false;
        } else {
            WiltedBerberisMacroFeature.BerberisField berberisField2 = berberisField;
            return this.canBerberisField(berberisField2, pos);
        }
    }

    private void updateBerberisMacroNow() {
        BlockPos pos = null;
        Block block;
        label68: {
            if (activeTargetPos != null) {
                BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(activeTargetPos);
                if (blockStateOrCached != null) {
                    block = blockStateOrCached.getBlock();
                    break label68;
                }
            }
            block = null;
        }
        if (Objects.equals(block, Blocks.DEAD_BUSH)) {
            targetPosition = null;
            currentTargetPos = null;
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.GoToTarget);
        } else if (targetPosition == null) {
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        } else {
            Vec3 vec = targetPosition;
            Vec3 vec2 = activeTargetPosition;
            if (activeTargetPosition == null) {
                vec2 = vec;
            }
            Vec3 vec3 = vec2;
            if (!(MinecraftAccessor.getPlayer().position().distanceTo(vec3) < 2.0) && !CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                label71: {
                    if (pairValue != null) {
                        Pair pair = pairValue;
                        Pair pair2 = ((Vec3) pair.getFirst()).distanceTo(vec3) <= 0.75 ? pair : null;
                        if (pair2 != null) {
                            pos = (BlockPos) pair2.getSecond();
                            if (pos != null) {
                                break label71;
                            }
                        }
                    }
                    BlockPos pos2 = this.resolveBlockPos(BlockPos.containing(vec3));
                    if (pos2 == null) {
                        targetPosition = null;
                        activeTargetPosition = null;
                        this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
                        return;
                    }
                    BlockPos pos3 = pos2;
                    pairValue = TuplesKt.to(vec3, pos3);
                    pos = pos3;
                }
                BlockPos pos4 = pos;
                SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(WorldUtils.topCenterOf(pos4));
                Runnable task = WiltedBerberisMacroFeature::updateBerberisMacroDirect;
                PathfindingEngine.handlePathfindingEngine(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> WiltedBerberisMacroFeature.handleTextDirect((java.lang.String) str)), 0.8, vec3), 2, null);
            } else {
                targetPosition = null;
                activeTargetPosition = null;
                this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
            }
        }
    }

    private void updateBerberisMacroSafe() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    public static final void updateBerberisMacroDirect() {
        targetPosition = null;
        currentTargetPos = null;
        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
    }

    private BlockPos resolveBlockPos() {
        if (primaryActive && currentActive && !ACTIVE_ITEMS.isEmpty()) {
            int count = ACTIVE_ITEMS.size();
            for (int i = 0; i < count; i++) {
                BlockPos pos = (BlockPos) ACTIVE_ITEMS.get(counter % ACTIVE_ITEMS.size());
                counter = (counter + 1) % ACTIVE_ITEMS.size();
                if (Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH) && activeLookupCache.getIfPresent(pos) == null) {
                    return pos;
                }
            }
            return null;
        } else {
            return null;
        }
    }

    public static final void updateBerberisMacroFast() {
        currentTargetPos = null;
    }

    private void handleBlockPosNow(BlockPos pos) {
        if (macroState == WiltedBerberisMacroFeature.MacroState.BreakTarget && Objects.equals(activeTargetPos, pos)) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            activeLookupCache.put(pos, Unit.INSTANCE);
            activeTargetPos = null;
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        }
    }


    public static final void handleItems(List list) {
        final kotlin.jvm.functions.Function1 captured2 = itemEntity -> WiltedBerberisMacroFeature.canItems(list, (ItemEntity) itemEntity);
        CURRENT_ITEMS.removeIf(((java.util.function.Predicate) arg -> WiltedBerberisMacroFeature.dispatchHandlerCallback(captured2, arg)));
        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
    }

    public static final Unit updateBerberisMacroCached() {
        secondaryActive = false;
        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        return Unit.INSTANCE;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        this.updateBerberisMacroMain();
        this.updateBerberisMacroHelper();
        switch(macroState) {
            case Start:
                this.updateBerberisMacroAlt();
                break;
            case SelectField:
                this.updateBerberisMacroFull();
                break;
            case FindTarget:
                this.updateBerberisMacroInternal();
                break;
            case MoveToParticle:
                this.updateBerberisMacroNow();
                break;
            case GoToTarget:
                this.updateBerberisMacroNext();
                break;
            case BreakTarget:
                this.updateBerberisMacroQuick();
                break;
            case CollectDrops:
                this.updateBerberisMacro();
                break;
            case InventoryMaintenance:
                this.updateBerberisMacroPrimary();
                break;
            case SwapLobby:
                this.updateBerberisMacroPass();
            case Idle:
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    public static final void updateBerberisMacroActive() {
        currentTargetPos = null;
        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.BreakTarget);
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private void updateBerberisMacroNext() {
        if (activeTargetPos == null) {
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        } else {
            BlockPos pos = activeTargetPos;
            if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH)) {
                this.handleBlockPosDirect(pos);
            } else {
                BlockPos pos2 = currentTargetPos;
                if (currentTargetPos == null) {
                    pos2 = resolveBlockPos(this, pos, false, 2, null);
                }
                BlockPos pos3 = pos2;
                if (pos3 == null) {
                    activeLookupCache.put(pos, Unit.INSTANCE);
                    activeTargetPos = null;
                    this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
                } else {
                    currentTargetPos = pos3;
                    if (this.collectBlockPos(MinecraftAccessor.getPlayer().blockPosition(), pos)) {
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        currentTargetPos = null;
                        if (!this.shouldBerberisMacroSafe()) {
                            this.recordBlockPos(pos);
                        }
                        this.handleMacroState(WiltedBerberisMacroFeature.MacroState.BreakTarget);
                    } else {
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos3);
                        Vec3 vec = WorldUtils.topCenterOf(pos).add(0.0, -0.8, 0.0);
                        Runnable task = WiltedBerberisMacroFeature::updateBerberisMacroActive;
                        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> WiltedBerberisMacroFeature.collectBlockPosAlt(pos, (java.lang.String) str)), vec), null, 10, null);
                    }
                }
            }
        }
    }

    private void updateBerberisMacroFallback() {
        if (nextActive) {
            nextActive = false;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    public static final boolean shouldBerberisMacroNow() {
        return !INSTANCE.getTurboModeSetting();
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd85c0} ({@code Java_zip_nebula_client_llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    @Override
    public void clearRuntimeState() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        activeTargetPos = null;
        currentTargetPos = null;
        targetPosition = null;
        activeTargetPosition = null;
        pairValue = null;
        lastTriggeredAt = null;
        primaryTargetPos = null;
        this.updateBerberisMacroSafe();
        this.updateBerberisMacroCore();
        nextActive = false;
        CURRENT_ITEMS.clear();
        isInFarmAreaRef.reset();
        DropsPickerTask.INSTANCE.stopIfRunning();
        RiftStorageDepositTask.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
    }

    private int getFieldSelection() {
        return ((Number) fieldSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
    }

    public static final boolean canItemEntity(ItemEntity itemEntity) {
        return !itemEntity.isAlive();
    }

    public static final Unit handleTextNow(String str) {
        currentTargetPos = null;
        return Unit.INSTANCE;
    }

    public static final boolean canBlockPosNow(BlockPos pos) {
        return Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH);
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleWiltedBerberisSetting;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd85c0} ({@code Java_zip_nebula_client_llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    private void updateBerberisMacroInternal() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            if (!this.shouldBerberisMacroDirect()) {
                if (berberisField == null) {
                    this.handleMacroState(WiltedBerberisMacroFeature.MacroState.SelectField);
                } else {
                    WiltedBerberisMacroFeature.BerberisField berberisField2 = berberisField;
                    if (!this.isBerberisField(berberisField2)) {
                        List list = this.filterItems(berberisField2.getBlocks());
                        if (list.isEmpty()) {
                            activeTargetPos = null;
                            if (!active) {
                                ACTIVE_ITEMS.clear();
                                counter = 0;
                                currentActive = false;
                                active = true;
                            }
                            if (targetPosition != null && !CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                                this.updateBerberisMacroSecondary();
                                this.handleMacroState(WiltedBerberisMacroFeature.MacroState.MoveToParticle);
                            } else if (!ACTIVE_ITEMS.isEmpty()) {
                                this.updateBerberisMacroSecondary();
                                this.updateBerberisMacroLocal();
                            } else if (!CURRENT_ITEMS.isEmpty()) {
                                this.updateBerberisMacroSecondary();
                                this.resetBerberisMacro();
                                this.handleMacroState(WiltedBerberisMacroFeature.MacroState.CollectDrops);
                            } else {
                                this.handleBerberisField(berberisField2);
                            }
                        } else {
                            this.updateBerberisMacroSecondary();
                            if (!active || ACTIVE_ITEMS.isEmpty() || activeTargetPos != null || targetPosition != null && !CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                                Block block;
                                label107: {
                                    if (activeTargetPos != null) {
                                        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(activeTargetPos);
                                        if (blockStateOrCached != null) {
                                            block = blockStateOrCached.getBlock();
                                            break label107;
                                        }
                                    }
                                    block = null;
                                }
                                if (Objects.equals(block, Blocks.DEAD_BUSH)) {
                                    this.handleMacroState(WiltedBerberisMacroFeature.MacroState.GoToTarget);
                                } else {
                                    BlockPos pos = this.resolveBlockPos();
                                    if (pos != null) {
                                        activeTargetPos = pos;
                                        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.GoToTarget);
                                    } else if (!CURRENT_ITEMS.isEmpty()) {
                                        this.resetBerberisMacro();
                                        this.handleMacroState(WiltedBerberisMacroFeature.MacroState.CollectDrops);
                                    } else {
                                        if (targetPosition != null && !CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                                            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.MoveToParticle);
                                        }
                                    }
                                }
                            } else {
                                this.updateBerberisMacroLocal();
                            }
                        }
                    }
                }
            }
        }
    }

    private void handleBlockPosSafe(BlockPos pos) {
        NebulaChatLogger.processTextPrimary(this.getMacroName(), "Turbo pattern recognition broke, falling back to normal mode.");
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        ACTIVE_ITEMS.clear();
        counter = 0;
        active = false;
        currentActive = false;
        activeTargetPos = pos.immutable();
        currentTargetPos = null;
        targetPosition = null;
        activeTargetPosition = null;
        pairValue = null;
        lastTriggeredAt = null;
        primaryTargetPos = null;
        this.updateBerberisMacroSafe();
        this.handleMacroState(WiltedBerberisMacroFeature.MacroState.GoToTarget);
    }

    @Subscribe
    private void onChanged(BlockUpdateEvent.Changed changed) {
        if (this.isBlockPos(changed.getPos())) {
            Block block = changed.getOldState().getBlock();
            Block block2 = changed.getNewState().getBlock();
            if (active && !Objects.equals(block, Blocks.DEAD_BUSH) && Objects.equals(block2, Blocks.DEAD_BUSH) && !ACTIVE_ITEMS.contains(changed.getPos())) {
                ACTIVE_ITEMS.add(changed.getPos().immutable());
            } else {
                BlockPos pos = activeTargetPos;
                if (pos != null && Objects.equals(changed.getPos(), pos) && Objects.equals(block, Blocks.DEAD_BUSH) && !Objects.equals(block2, Blocks.DEAD_BUSH)) {
                    primaryTargetPos = pos;
                }
            }
        }
    }

    public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd85c0} ({@code Java_zip_nebula_client_llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    private void updateBerberisMacroLocal() {
        final kotlin.jvm.functions.Function1 captured3 = pos -> WiltedBerberisMacroFeature.canBlockPos((BlockPos) pos);
        ACTIVE_ITEMS.removeIf(((java.util.function.Predicate) arg -> WiltedBerberisMacroFeature.dispatchHandlerCallbackNow(captured3, arg)));
        BlockPos pos2 = (BlockPos) CollectionsKt.firstOrNull(ACTIVE_ITEMS);
        if (pos2 != null) {
            BlockPos pos3 = pos2;
            Vec3 vec = WorldUtils.topCenterOf(pos3).add(0.0, -0.8, 0.0);
            boolean flag = this.collectBlockPos(MinecraftAccessor.getPlayer().blockPosition(), pos3);
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
            boolean matched = (blockHitResult != null ? blockHitResult.getType() : null) == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos3);
            if (!matched) {
                RotationTarget rotationTarget = flag ? new BlockAim(pos3) : new PositionAim(vec);
                RotationController.INSTANCE.computeRotationHandle(rotationTarget, new AimSettings(this.getRotationDurationMultiplier().doubleValue()), !Objects.equals(pos3, secondaryTargetPos));
                secondaryTargetPos = pos3;
            }
            if (!flag) {
                pos2 = currentTargetPos;
                if (currentTargetPos == null) {
                    pos2 = resolveBlockPos(this, pos3, false, 2, null);
                    if (pos2 == null) {
                        return;
                    }
                }
                BlockPos pos4 = pos2;
                currentTargetPos = pos4;
                SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos4);
                Runnable task = WiltedBerberisMacroFeature::updateBerberisMacroFast;
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> WiltedBerberisMacroFeature.handleTextNow((java.lang.String) str)), vec, false), null, 10, null);
            }
        }
    }

    private void updateBerberisMacroHelper() {
        if (macroState == WiltedBerberisMacroFeature.MacroState.GoToTarget || macroState == WiltedBerberisMacroFeature.MacroState.BreakTarget) {
            if (primaryTargetPos != null) {
                BlockPos pos = primaryTargetPos;
                if (!Objects.equals(activeTargetPos, pos)) {
                    primaryTargetPos = null;
                } else {
                    this.handleBlockPosDirect(pos);
                }
            }
        }
    }

    private void updateBerberisMacroStep() {
        cachedActive = false;
        primaryTimeoutTimer.reset();
    }

    private Number getDisableTurboModePlayerRange() {
        return (Number) disableTurboModePlayerRangeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean isBerberisMacro() {
        if (SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
            String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
            String[] strs = new String[] { "Dreadfarm", "West Village" };
            if (NebulaRuntime.isPayloadAlt(deferred_text, strs)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    private BlockPos resolveBlockPos(BlockPos pos) {
        BlockPos pos2 = MinecraftAccessor.getPlayer().blockPosition();
        int idx = pos.getX() - 4;
        int index = pos.getX() + 4;
        int index2 = pos.getY() - 3;
        int index3 = pos.getY() + 3;
        int index4 = pos.getZ() - 4;
        int index5 = pos.getZ() + 4;
        BlockPos pos3 = null;
        double value = 0.0;
        value = Double.MAX_VALUE;
        int index6 = idx;
        int index7 = index2;
        int index8 = index4;
        int index9 = index;
        int index10 = index3;
        int index11 = index5;
        CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        final double[] doubleValBox = new double[]{ value };
        final BlockPos[] pos3Box = new BlockPos[]{ pos3 };
        BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index6, index7, index8, index9, index10, index11, mutableBlockEntry -> {
            BlockState blockState = mutableBlockEntry.state;
            BlockPos pos4 = mutableBlockEntry.pos;
            if (PlayerSpatialUtil.isStandableBlockState(pos4, blockState)) {
                pos4 = mutableBlockEntry.pos;
                double value2 = WorldUtils.blockDistance(pos4, pos2);
                if (value2 < doubleValBox[0]) {
                    doubleValBox[0] = value2;
                    pos3Box[0] = mutableBlockEntry.toImmutablePos();
                }
            }
        });
        value = doubleValBox[0];
        pos3 = pos3Box[0];
        return pos3;
    }











    @Override
    public boolean isInCriticalAction() {
        return TRACKED_SET.contains(macroState);
    }

    @Override
    public List getFeatureSettings() {
        return WILTED_BERBERIS_STATS;
    }

    private void updateBerberisMacroPass() {
        InputController.INSTANCE.releaseAllInputs();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        if (CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutTimer, false, 1, null)) {
            String effectiveNoReturnReason = this.getEffectiveNoReturnReason();
            if (effectiveNoReturnReason != null) {
                NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Can't swap lobby. " + effectiveNoReturnReason);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
            } else {
                this.handleMacroState(WiltedBerberisMacroFeature.MacroState.Idle);
                SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
            }
        }
    }

    private boolean hasTrackedSet(Set set) {
        boolean flag = false;
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            List list = level.players();
            if (list != null) {
                Iterable iterable = list;
                boolean matched;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it = iterable.iterator();
                    matched = false;
                    while (it.hasNext()) {
                        label80: {
                            Object obj = it.next();
                            AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) obj;
                            if (!Objects.equals(abstractClientPlayer, MinecraftAccessor.getPlayer()) && MobHeadTextureUtil.matchesPlayerPrimary(abstractClientPlayer)) {
                                Iterable iterable2 = set;
                                boolean matched2;
                                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                                    matched2 = false;
                                } else {
                                    Iterator it2 = iterable2.iterator();
                                    matched2 = false;
                                    while (it2.hasNext()) {
                                        Object item = it2.next();
                                        BlockPos pos = (BlockPos) item;
                                        BlockPos pos2 = abstractClientPlayer.blockPosition();
                                        if (pos.getX() == pos2.getX() && pos.getZ() == pos2.getZ() && Math.abs(pos.getY() - pos2.getY()) <= 5) {
                                            matched2 = true;
                                            break;
                                        }
                                    }
                                }
                                if (matched2) {
                                    flag = true;
                                    break label80;
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            matched = true;
                            break;
                        }
                    }
                }
                return matched;
            }
        }
        return false;
    }

    private void updateBerberisMacroDetail() {
        this.clearRuntimeState();
        NebulaChatLogger.processTextPrimary(this.getMacroName(), "Swapping lobby to find an unoccupied Berberis field.");
        secondaryTimeoutTimer.setBaseDuration(DurationKt.toDuration(Random.Default.nextLong(1000L, 2000L), DurationUnit.MILLISECONDS));
        secondaryTimeoutTimer.reset();
        this.handleMacroState(WiltedBerberisMacroFeature.MacroState.SwapLobby);
    }

    private void handleMacroState(WiltedBerberisMacroFeature.MacroState macroState2) {
        if (macroState != macroState2) {
            NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
        }
        macroState = macroState2;
    }

    private void updateBerberisMacroCore() {
        if (activeRotationHandle != null) {
            activeRotationHandle.processTarget();
        }
        activeRotationHandle = null;
    }

    public static final boolean canWiltedBerberisMacroFeature(WiltedBerberisMacroFeature wiltedBerberisMacroFeature) {
        return wiltedBerberisMacroFeature.isBerberisMacro();
    }

    public static final Unit handleTextSafe(String str) {
        currentTargetPos = null;
        return Unit.INSTANCE;
    }

    public WiltedBerberisMacroFeature() {
        super("Wilted Berberis Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "turboModeSetting", "getTurboModeSetting()Z", 0), new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "disableTurboModePlayerRange", "getDisableTurboModePlayerRange()Ljava/lang/Number;", 0), new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "delayAfterBreakMs", "getDelayAfterBreakMs()Ljava/lang/Number;", 0), new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "fieldSelection", "getFieldSelection()I", 0), new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "occupiedFieldAction", "getOccupiedFieldAction()I", 0), new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "Nearest", "Smallest", "Enabled In" };
        fieldSelectionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Farm Land Priority", null, strs, null, null, 52, null);
        featureBase = INSTANCE;
        String[] strs2 = new String[] { "Do Nothing", "Swap Lobby", "Switch Field" };
        occupiedFieldActionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 2, "Occupied Field Action", null, strs2, null, null, 52, null);
        BlockPos[] posArr = new BlockPos[] { new BlockPos(-34, 69, -143), new BlockPos(-49, 69, -123), new BlockPos(-68, 70, -134), new BlockPos(-80, 71, -161), new BlockPos(-65, 71, -183), new BlockPos(-29, 70, -179) };
        ITEMS = CollectionsKt.listOf(posArr);
        CraftingIngredient[] craftingIngredients = new CraftingIngredient[] { null, new CraftingIngredient("Wilted Berberis", 48), null, new CraftingIngredient("Wilted Berberis", 48), new CraftingIngredient("Wilted Berberis", 48), new CraftingIngredient("Wilted Berberis", 48), new CraftingIngredient("Wilted Berberis", 48), new CraftingIngredient("Wilted Berberis", 48), new CraftingIngredient("Wilted Berberis", 48) };
        berberisFuelInjector = new CraftingRecipe("Berberis Fuel Injector", CollectionsKt.listOf(craftingIngredients));
        WiltedBerberisMacroFeature.MacroState[] macroStates = new WiltedBerberisMacroFeature.MacroState[] { WiltedBerberisMacroFeature.MacroState.FindTarget, WiltedBerberisMacroFeature.MacroState.MoveToParticle, WiltedBerberisMacroFeature.MacroState.GoToTarget, WiltedBerberisMacroFeature.MacroState.BreakTarget, WiltedBerberisMacroFeature.MacroState.CollectDrops };
        TRACKED_SET = SetsKt.setOf(macroStates);
    }

    private boolean shouldBerberisMacroSafe() {
        return primaryActive && currentActive;
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfd85c0}
     * JNI Export: {@code Java_zip_nebula_client_llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl__00024obliqa}
     * Original Class: {@code zip/nebula/client/llllIIIIIlllIlIlIIIllllIlIIIIllllIlllIIllIlIIIIIIIllIIllIIIIIlIl}
     */
    private static native void $obliqa();

    public static final boolean isClientboundTakeItemEntityPacket(ClientboundTakeItemEntityPacket clientboundTakeItemEntityPacket, ItemEntity itemEntity) {
        return itemEntity.getId() == clientboundTakeItemEntityPacket.getItemId();
    }

    private boolean shouldBerberisMacroDirect() {
        if (SkyBlockMenuHelper.INSTANCE.getCountSecondary() > 2) {
            return false;
        } else {
            this.clearRuntimeState();
            secondaryActive = false;
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.InventoryMaintenance);
            return true;
        }
    }

    private void updateBerberisMacroMain() {
        if (!this.getTurboModeSetting()) {
            primaryActive = false;
        } else {
            double value = this.getDisableTurboModePlayerRange().doubleValue();
            if (value <= 0.0) {
                primaryActive = true;
            } else {
                boolean flag;
                label83: {
                    ClientLevel level = MinecraftAccessor.getLevel();
                    if (level != null) {
                        List list = level.players();
                        if (list != null) {
                            Iterable iterable = list;
                            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                flag = false;
                            } else {
                                Iterator it = iterable.iterator();
                                flag = false;
                                while (it.hasNext()) {
                                    Object obj = it.next();
                                    AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) obj;
                                    if (!Objects.equals(abstractClientPlayer, MinecraftAccessor.getPlayer()) && MobHeadTextureUtil.matchesPlayerPrimary(abstractClientPlayer) && (double) abstractClientPlayer.distanceTo(MinecraftAccessor.getPlayer()) <= value) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                            break label83;
                        }
                    }
                    flag = false;
                }
                boolean matched = flag;
                if (matched) {
                    if (primaryActive) {
                        NebulaChatLogger.processTextPrimary(this.getMacroName(), "Disabling turbo mode while another player is nearby.");
                    }
                    primaryActive = false;
                    currentTimeoutTimer.reset();
                } else {
                    if (!primaryActive && CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null)) {
                        NebulaChatLogger.processText(this.getMacroName(), "Restoring turbo mode.");
                        primaryActive = true;
                    }
                }
            }
        }
    }

    @Subscribe
    private void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
        if (TRACKED_SET.contains(macroState)) {
            Entity entity = entityTrackEvent.getEntity();
            Object itemEntity = entity instanceof ItemEntity ? entity : null;
            if (entity instanceof ItemEntity) {
                ItemEntity itemEntity2 = ((ItemEntity) itemEntity);
                Iterable keys = lookupCache.asMap().keySet();
                Iterator it = keys.iterator();
                itemEntity = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        BlockPos pos = (BlockPos) obj;
                        if (!(WorldUtils.distanceFromCorner(pos, itemEntity2.position()) < 2.0)) {
                            continue;
                        }
                        itemEntity = obj;
                        break;
                    }
                Object pos2 = (itemEntity);
                if ((BlockPos)(itemEntity) != null) {
                    BlockPos pos3 = ((BlockPos) pos2);
                    lookupCache.invalidate(pos3);
                    Iterable iterable = CURRENT_ITEMS;
                    boolean flag;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        flag = true;
                    } else {
                        label86: {
                            for (Object item : iterable) {
                                ItemEntity itemEntity3 = (ItemEntity) item;
                                if (itemEntity3.getId() == itemEntity2.getId()) {
                                    flag = false;
                                    break label86;
                                }
                            }
                            flag = true;
                        }
                    }
                    if (flag) {
                        CURRENT_ITEMS.add(itemEntity2);
                    }
                }
            }
        }
    }

    private void updateBerberisMacroPrimary() {
        if (!secondaryActive) {
            secondaryActive = true;
            RiftStorageDepositTask.INSTANCE.handleTarget(new RiftStorageDepositTask.Target(CollectionsKt.listOf("Berberis Fuel Injector"), "Berberis Fuel Injector", berberisFuelInjector), new RiftStorageDepositTask.Settings(((kotlin.jvm.functions.Function0) WiltedBerberisMacroFeature::updateBerberisMacroCached), ((kotlin.jvm.functions.Function1) str -> WiltedBerberisMacroFeature.handleText((java.lang.String) str)), ((kotlin.jvm.functions.Function0) WiltedBerberisMacroFeature::updateBerberisMacroStrict)));
        } else {
            if (!RiftStorageDepositTask.INSTANCE.isRunning()) {
                secondaryActive = false;
                this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
            }
        }
    }

    private void updateBerberisMacroSecondary() {
        this.updateBerberisMacroCore();
        this.updateBerberisMacroFallback();
    }

    public final String getText() {
        return switch(macroState) {
            case Start ->
                "Starting";
            case SelectField ->
                "Selecting field";
            case FindTarget ->
                "Finding target";
            case MoveToParticle ->
                "Moving to hint";
            case GoToTarget ->
                "Walking to target";
            case BreakTarget ->
                "Breaking";
            case CollectDrops ->
                "Collecting drop";
            case InventoryMaintenance ->
                "Crafting";
            case SwapLobby ->
                "Swapping lobby";
            case Idle ->
                "Idle";
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public static final boolean dispatchHandlerCallbackSafe(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private void updateBerberisMacroAlt() {
        if (!this.isBerberisMacro()) {
            this.returnOrStop("Not in Dreadfarm.");
        } else {
            if (!this.shouldBerberisMacro()) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            }
        }
    }

    private boolean isBerberisField(WiltedBerberisMacroFeature.BerberisField berberisField2) {
        if (this.getOccupiedFieldAction() == 0 || !this.hasTrackedSet(berberisField2.getBlocks())) {
            this.updateBerberisMacroStep();
            return false;
        } else if (!cachedActive) {
            cachedActive = true;
            primaryTimeoutTimer.reset();
            return false;
        } else if (!CooldownTimer.hasElapsedWithDefaults(primaryTimeoutTimer, false, 1, null)) {
            return false;
        } else {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Berberis field stayed occupied for 3 seconds.");
            return switch(this.getOccupiedFieldAction()) {
                case 1 ->
                    {
                        this.updateBerberisMacroDetail();
                        yield true;
                    }
                case 2 ->
                    {
                        this.handleBerberisFieldNow(berberisField2);
                        yield true;
                    }
                default ->
                    false;
            };
        }
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final Unit handleTextDirect(String str) {
        targetPosition = null;
        currentTargetPos = null;
        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        return Unit.INSTANCE;
    }

    public static final void updateBerberisMacroCustom() {
        currentTargetPos = null;
    }

    public static final boolean isBlockPosNow(BlockPos pos) {
        return activeLookupCache.getIfPresent(pos) == null;
    }

    private List filterItems(Set set) {
        return SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(SequencesKt.map(CollectionsKt.asSequence(set), ((kotlin.jvm.functions.Function1) pos -> WiltedBerberisMacroFeature.resolveBlockPosNow((BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> WiltedBerberisMacroFeature.isBlockPosNow((BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> WiltedBerberisMacroFeature.canBlockPosNow((BlockPos) pos))));
    }

    public RiftReturnAction getDreadfarm() {
        return new RiftReturnAction(RiftWarpDestination.THE_BABA_YAGA, "Dreadfarm", ((kotlin.jvm.functions.Function0) () -> WiltedBerberisMacroFeature.canWiltedBerberisMacroFeature((WiltedBerberisMacroFeature) (this))));
    }

    public static final Unit updateBerberisMacroStrict() {
        InputController.INSTANCE.releaseAllInputs();
        NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Rift Storage is full. Warping home and stopping macro.");
        NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    private void handleBerberisFieldNow(WiltedBerberisMacroFeature.BerberisField berberisField2) {
        Iterable iterable = this.collectItems();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            WiltedBerberisMacroFeature.BerberisField berberisField3 = (WiltedBerberisMacroFeature.BerberisField) item;
            if (!Objects.equals(berberisField3.getSeed(), berberisField2.getSeed()) && !INSTANCE.hasTrackedSet(berberisField3.getBlocks())) {
                list.add(item);
            }
        }
        WiltedBerberisMacroFeature.BerberisField berberisField4 = this.resolveBerberisField((List) list);
        if (berberisField4 == null) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "No other unoccupied Berberis field is available, swapping lobby instead.");
            this.updateBerberisMacroDetail();
        } else {
            String macroName2 = this.getMacroName();
            int x = berberisField4.getSeed().getX();
            int z = berberisField4.getSeed().getZ();
            int y = berberisField4.getSeed().getY();
            int idx = x;
            NebulaChatLogger.processTextPrimary(macroName2, "Switching to the next best Berberis field at " + idx + ", " + y + ", " + z + ".");
            this.resetBerberisField(berberisField4);
        }
    }

    public static final Unit updateBerberisMacroRelaxed() {
        INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.SelectField);
        return Unit.INSTANCE;
    }

    @Subscribe
    private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        HitResult hitResult = startAttack.getHitResult();
        if (hitResult instanceof BlockHitResult) {
            BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null);
            if (Objects.equals(blockHitResult.getBlockPos(), activeTargetPos)) {
                lookupCache.put(blockHitResult.getBlockPos(), Unit.INSTANCE);
            }
        }
    }

    private void updateBerberisMacroFull() {
        List list = this.collectItems();
        if (!list.isEmpty()) {
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                WiltedBerberisMacroFeature.BerberisField berberisField2 = (WiltedBerberisMacroFeature.BerberisField) item;
                if (!INSTANCE.hasTrackedSet(berberisField2.getBlocks())) {
                    list2.add(item);
                }
            }
            WiltedBerberisMacroFeature.BerberisField berberisField3 = this.resolveBerberisField((List) list2);
            if (berberisField3 != null) {
                this.resetBerberisField(berberisField3);
            } else {
                NebulaChatLogger.processTextPrimary(this.getMacroName(), "All known Berberis fields are occupied.");
                this.updateBerberisMacroDetail();
            }
        }
    }

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        boolean hasBerberisMacro = this.hasBerberisMacro();
        if (hasBerberisMacro || macroState == WiltedBerberisMacroFeature.MacroState.FindTarget || macroState == WiltedBerberisMacroFeature.MacroState.MoveToParticle || macroState == WiltedBerberisMacroFeature.MacroState.CollectDrops) {
            if (macroState != WiltedBerberisMacroFeature.MacroState.CollectDrops || primaryActive && active) {
                Packet packet = post.getPacket();
                if (packet instanceof ClientboundLevelParticlesPacket) {
                    ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
                    if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.FIREWORK)) {
                        Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
                        BlockPos pos = BlockPos.containing(vec);
                        if (this.isBlockPos(pos)) {
                            if (activeLookupCache.getIfPresent(pos) == null) {
                                if (hasBerberisMacro) {
                                    if (Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH) && !Objects.equals(pos, activeTargetPos)) {
                                        this.handleBlockPosSafe(pos);
                                    }
                                } else if (Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH)) {
                                    this.updateBerberisMacroSecondary();
                                    if (active && !ACTIVE_ITEMS.contains(pos)) {
                                        ACTIVE_ITEMS.add(pos);
                                    }
                                    if (primaryActive && !ACTIVE_ITEMS.isEmpty()) {
                                        int idx = ACTIVE_ITEMS.indexOf(pos);
                                        if (idx != -1) {
                                            counter = idx;
                                        }
                                    }
                                    if (macroState != WiltedBerberisMacroFeature.MacroState.CollectDrops) {
                                        activeTargetPos = pos;
                                        targetPosition = null;
                                        activeTargetPosition = null;
                                    }
                                } else if (macroState != WiltedBerberisMacroFeature.MacroState.CollectDrops) {
                                    Instant instant = System.INSTANCE.now();
                                    Vec3 vec2 = targetPosition;
                                    if (vec2 == null || !(vec.distanceTo(vec2) > 3.0)) {
                                        Instant instant2 = lastTriggeredAt;
                                        targetPosition = vec;
                                        Vec3 vec3;
                                        if (vec2 != null && instant2 != null) {
                                            double value = RangesKt.coerceAtLeast(KotlinStdlib.durationToDouble(KotlinStdlib.instantMinus(instant, instant2), DurationUnit.SECONDS), 0.05);
                                            Vec3 vec4 = vec.subtract(vec2).scale(1.0 / value);
                                            vec3 = new Vec3(vec.x + vec4.x * 0.15, vec.y, vec.z + vec4.z * 0.15);
                                        } else {
                                            vec3 = vec;
                                        }
                                        activeTargetPosition = vec3;
                                        lastTriggeredAt = instant;
                                        activeTimeoutTimer.reset();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static final BlockPos resolveBlockPosNow(BlockPos pos) {
        return pos.above();
    }

    private void updateBerberisMacroQuick() {
        if (activeTargetPos == null) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            this.updateBerberisMacroSafe();
            this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
        } else {
            BlockPos pos = activeTargetPos;
            if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH)) {
                this.handleBlockPosDirect(pos);
            } else if (!this.shouldBerberisMacroDirect()) {
                this.recordBlockPos(pos);
                ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).invokePick(1.0F);
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) instanceof ArmorStand) {
                    isInFarmAreaRef.tickLeftClick();
                } else {
                    hitResult = MinecraftAccessor.getInstance().hitResult;
                    BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                    if ((blockHitResult != null ? blockHitResult.getType() : null) == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos)) {
                        lookupCache.put(pos, Unit.INSTANCE);
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                        rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos), new AimSettings(this.getRotationDurationMultiplier().doubleValue(), ((Runnable) () -> WiltedBerberisMacroFeature.handleBlockPos(pos))), false, 4, null);
                    }
                }
            }
        }
    }

    @Subscribe
    private void onPre(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        if (packet instanceof ClientboundTakeItemEntityPacket) {
            ClientboundTakeItemEntityPacket clientboundTakeItemEntityPacket = (packet instanceof ClientboundTakeItemEntityPacket ? (ClientboundTakeItemEntityPacket) packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if ((player != null) && (clientboundTakeItemEntityPacket.getPlayerId() == player.getId())) {
                final kotlin.jvm.functions.Function1 captured4 = itemEntity -> WiltedBerberisMacroFeature.isClientboundTakeItemEntityPacket(clientboundTakeItemEntityPacket, (ItemEntity) itemEntity);
                if (CURRENT_ITEMS.removeIf(((java.util.function.Predicate) arg -> WiltedBerberisMacroFeature.dispatchHandlerCallbackDirect(captured4, arg)))) {
                    collectedStat.applyDistance((double) clientboundTakeItemEntityPacket.getAmount());
                }
            }
        }
    }

    public static final boolean shouldBerberisMacroFast() {
        return INSTANCE.getShowHud();
    }

    public static final boolean canItems(List list, ItemEntity itemEntity) {
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            for (Object item : iterable) {
                ItemEntity itemEntity2 = (ItemEntity) item;
                if (itemEntity2.getId() == itemEntity.getId()) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }


    private boolean canBerberisField(WiltedBerberisMacroFeature.BerberisField berberisField2, BlockPos pos) {
        Iterable blocks = berberisField2.getBlocks();
        boolean flag;
        if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
            flag = false;
        } else {
            Iterator it = blocks.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos2 = (BlockPos) obj;
                if (pos2.getX() == pos.getX() && pos2.getZ() == pos.getZ() && Math.abs(pos2.getY() - pos.getY()) <= 4) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    private void handleBlockPosDirect(BlockPos pos) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        lookupCache.put(pos, Unit.INSTANCE);
        primaryTargetPos = null;
        this.updateBerberisMacroSafe();
        int idx = ACTIVE_ITEMS.indexOf(pos);
        if (idx != -1 && !ACTIVE_ITEMS.isEmpty()) {
            counter = (idx + 1) % ACTIVE_ITEMS.size();
            if (primaryActive) {
                currentActive = true;
                active = false;
            }
        }
        BlockPos pos2 = this.resolveBlockPos();
        if (pos2 != null) {
            activeTargetPos = pos2;
            currentTargetPos = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            INSTANCE.handleMacroState(WiltedBerberisMacroFeature.MacroState.GoToTarget);
        } else {
            activeTargetPos = null;
            currentTargetPos = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            if (!CURRENT_ITEMS.isEmpty()) {
                this.resetBerberisMacro();
                this.handleMacroState(WiltedBerberisMacroFeature.MacroState.CollectDrops);
            } else {
                timeoutTimer.setBaseDuration(DurationKt.toDuration(this.getDelayAfterBreakMs().intValue(), DurationUnit.MILLISECONDS));
                timeoutTimer.reset();
                this.handleMacroState(WiltedBerberisMacroFeature.MacroState.FindTarget);
            }
        }
    }

    public static final boolean dispatchHandlerCallbackDirect(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private boolean getTurboModeSetting() {
        return (Boolean) turboModeSettingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }



    public static enum MacroState {

        Start,
        SelectField,
        FindTarget,
        MoveToParticle,
        GoToTarget,
        BreakTarget,
        CollectDrops,
        InventoryMaintenance,
        SwapLobby,
        Idle;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class BerberisField {

        public final BlockPos seed;

        public final Set blocks;

        public BerberisField(BlockPos seed2, Set blocks2) {
            this.seed = seed2;
            this.blocks = blocks2;
        }

        public final BlockPos getSeed() {
            return this.seed;
        }

        public final Set getBlocks() {
            return this.blocks;
        }

        @Override
        public String toString() {
            return "BerberisField(seed=" + this.seed + ", blocks=" + this.blocks + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.seed.hashCode();
            return idx * 31 + this.blocks.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof WiltedBerberisMacroFeature.BerberisField)) {
                return false;
            } else {
                WiltedBerberisMacroFeature.BerberisField berberisField2 = (WiltedBerberisMacroFeature.BerberisField) other;
                return (Objects.equals(this.seed, berberisField2.seed)) && (Objects.equals(this.blocks, berberisField2.blocks));
            }
        }
    }

    

   public final static class BerberisHudSingletons {
      public static final WiltedBerberisMacroFeature.BerberisHudSingletons INSTANCE = new WiltedBerberisMacroFeature.BerberisHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(351382523, false, ((kotlin.jvm.functions.Function2) (composer, number) -> WiltedBerberisMacroFeature.BerberisHudSingletons.renderBerberisHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderBerberisHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            WiltedBerberisHudOverlay.renderWiltedBerberis(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
