package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.rift.farming.BerberisEventHandlers;
import zip.nebula.client.feature.rift.farming.BerberisFieldScanner;
import zip.nebula.client.feature.rift.farming.BerberisStateRunner;
import zip.nebula.client.feature.rift.farming.WiltedBerberisHudOverlay;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class WiltedBerberisMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final WiltedBerberisMacroFeature INSTANCE = new WiltedBerberisMacroFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[]{
        new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "turboModeSetting", "getTurboModeSetting()Z", 0),
        new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "disableTurboModePlayerRange", "getDisableTurboModePlayerRange()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "delayAfterBreakMs", "getDelayAfterBreakMs()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "fieldSelection", "getFieldSelection()I", 0),
        new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "occupiedFieldAction", "getOccupiedFieldAction()I", 0),
        new PropertyReference1Impl(WiltedBerberisMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );

    public static final KeybindSetting toggleWiltedBerberisSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Wilted Berberis",
        null,
        (Function1<Object, Object>) boolVal -> WiltedBerberisMacroFeature.handleBerberisMacro((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final AreaRequirement dreadfarm = new AreaRequirement(
        "Dreadfarm",
        (Function0<Object>) () -> WiltedBerberisMacroFeature.canWiltedBerberisMacroFeature(INSTANCE)
    );

    public static final MacroStatsTracker.NamedEntry collectedStat = INSTANCE.getSessionStats().getText("Collected");

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Stats HUD",
        null,
        null,
        null,
        28,
        null
    );

    public static final List<?> WILTED_BERBERIS_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Wilted Berberis Stats",
            null,
            (Function0<Object>) WiltedBerberisMacroFeature::shouldBerberisMacroFast,
            null,
            BerberisHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );

    public static final ToggleSetting turboModeSettingSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Turbo Mode",
        null,
        null,
        null,
        28,
        null
    );

    public static final SliderSetting disableTurboModePlayerRangeSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0.0,
        "Disable Turbo Mode Player Range",
        null,
        0.0,
        20.0,
        1,
        null,
        (Function0<Object>) WiltedBerberisMacroFeature::shouldBerberisMacroNow,
        null,
        324,
        null
    );

    public static final SliderSetting delayAfterBreakMsSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0.0,
        "Delay After Berberis Break",
        null,
        0.0,
        500.0,
        0,
        null,
        null,
        null,
        484,
        null
    );

    public static final DropdownSetting fieldSelectionDelegate;
    public static final DropdownSetting occupiedFieldActionDelegate;

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0.7,
        "Rotation Duration Multiplier",
        null,
        0.1,
        3.0,
        1,
        null,
        null,
        null,
        452,
        null
    );

    public static final List<BlockPos> ITEMS;
    public static final CraftingRecipe berberisFuelInjector;
    public static final Set<MacroState> TRACKED_SET;

    public static MacroState macroState = MacroState.Idle;
    public static BerberisField berberisField;
    public static BlockPos targetPos;
    public static BlockPos activeTargetPos;
    public static BlockPos currentTargetPos;
    public static Vec3 targetPosition;
    public static Vec3 activeTargetPosition;
    public static Pair<?, ?> pairValue;
    public static Instant lastTriggeredAt;
    public static BlockPos primaryTargetPos;
    public static RotationHandle rotationHandle;
    public static RotationHandle activeRotationHandle;
    public static BlockPos secondaryTargetPos;
    public static final List<BlockPos> ACTIVE_ITEMS = new ArrayList<>();
    public static int counter;
    public static boolean active;
    public static boolean currentActive;
    public static boolean primaryActive;
    public static boolean secondaryActive;
    public static boolean cachedActive;
    public static boolean nextActive;
    public static final Cache<BlockPos, Unit> lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final Cache<BlockPos, Unit> activeLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final List<ItemEntity> CURRENT_ITEMS = new ArrayList<>();
    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    public static final CooldownTimer primaryTimeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
    public static final CooldownTimer secondaryTimeoutTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
    public static final InputController.CpsClicker isInFarmAreaRef = new InputController.CpsClicker(2, 3);

    private static final String[] ALLOWED_AREA_NAMES = {"Dreadfarm", "West Village"};

    static {
        String[] priorities = {"Nearest", "Smallest", "Enabled In"};
        fieldSelectionDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Farm Land Priority", null, priorities, null, null, 52, null);
        String[] occupiedActions = {"Do Nothing", "Swap Lobby", "Switch Field"};
        occupiedFieldActionDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 2, "Occupied Field Action", null, occupiedActions, null, null, 52, null);
        ITEMS = BerberisFieldScanner.FIELD_SEED_POSITIONS;
        berberisFuelInjector = BerberisFieldScanner.FUEL_INJECTOR_RECIPE;
        TRACKED_SET = Set.of(
            MacroState.FindTarget,
            MacroState.MoveToParticle,
            MacroState.GoToTarget,
            MacroState.BreakTarget,
            MacroState.CollectDrops
        );
    }

    public WiltedBerberisMacroFeature() {
        super("Wilted Berberis Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public static final boolean shouldBerberisMacroFast() {
        return INSTANCE.getShowHud();
    }

    public static final boolean shouldBerberisMacroNow() {
        return !INSTANCE.getTurboModeSetting();
    }

    public static final boolean canWiltedBerberisMacroFeature(WiltedBerberisMacroFeature feature) {
        return feature.isInDreadfarmArea();
    }

    public static final boolean canBlockPos(BlockPos pos) {
        return !Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.DEAD_BUSH)
            || activeLookupCache.getIfPresent(pos) != null;
    }

    public static final Unit handleBerberisMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit updateBerberisMacroRelaxed() {
        INSTANCE.transitionToStateInternal(MacroState.SelectField);
        return Unit.INSTANCE;
    }

    public static final void updateBerberisMacroDirect() {
        targetPosition = null;
        currentTargetPos = null;
        INSTANCE.transitionToStateInternal(MacroState.FindTarget);
    }

    public static final Unit handleTextDirect(String reason) {
        targetPosition = null;
        currentTargetPos = null;
        INSTANCE.transitionToStateInternal(MacroState.FindTarget);
        return Unit.INSTANCE;
    }

    public static final void updateBerberisMacroActive() {
        currentTargetPos = null;
        INSTANCE.transitionToStateInternal(MacroState.BreakTarget);
    }

    public static final Unit collectBlockPosAlt(BlockPos pos, String reason) {
        activeLookupCache.put(pos, Unit.INSTANCE);
        activeTargetPos = null;
        currentTargetPos = null;
        INSTANCE.transitionToStateInternal(MacroState.FindTarget);
        return Unit.INSTANCE;
    }

    public static final void updateBerberisMacroFast() {
        currentTargetPos = null;
    }

    public static final Unit handleTextNow(String reason) {
        currentTargetPos = null;
        return Unit.INSTANCE;
    }

    public static final void updateBerberisMacroCustom() {
        currentTargetPos = null;
    }

    public static final Unit handleTextSafe(String reason) {
        currentTargetPos = null;
        return Unit.INSTANCE;
    }

    public static final void handleBlockPos(BlockPos pos) {
        if (macroState == MacroState.BreakTarget && Objects.equals(activeTargetPos, pos)) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            activeLookupCache.put(pos, Unit.INSTANCE);
            activeTargetPos = null;
            INSTANCE.transitionToStateInternal(MacroState.FindTarget);
        }
    }

    public static final void handleItems(List<ItemEntity> pickedItems) {
        CURRENT_ITEMS.removeIf(item -> BerberisFieldScanner.containsEntityById(pickedItems, item));
        INSTANCE.transitionToStateInternal(MacroState.FindTarget);
    }

    public static final Unit updateBerberisMacroCached() {
        secondaryActive = false;
        INSTANCE.transitionToStateInternal(MacroState.FindTarget);
        return Unit.INSTANCE;
    }

    public static final Unit handleText(String error) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), error);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final Unit updateBerberisMacroStrict() {
        InputController.INSTANCE.releaseAllInputs();
        NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Rift Storage is full. Warping home and stopping macro.");
        NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleWiltedBerberisSetting;
    }

    @Override
    public List<?> getFeatureSettings() {
        return WILTED_BERBERIS_STATS;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getDreadfarm();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return dreadfarm;
    }

    @Override
    public boolean isInCriticalAction() {
        return TRACKED_SET.contains(macroState);
    }

    public RiftReturnAction getDreadfarm() {
        return new RiftReturnAction(
            RiftWarpDestination.THE_BABA_YAGA,
            "Dreadfarm",
            (Function0<Object>) () -> WiltedBerberisMacroFeature.canWiltedBerberisMacroFeature(this)
        );
    }

    public final MacroStatsTracker.NamedEntry getCollectedStat() {
        return collectedStat;
    }

    public final String getText() {
        return switch (macroState) {
            case Start -> "Starting";
            case SelectField -> "Selecting field";
            case FindTarget -> "Finding target";
            case MoveToParticle -> "Moving to hint";
            case GoToTarget -> "Walking to target";
            case BreakTarget -> "Breaking";
            case CollectDrops -> "Collecting drop";
            case InventoryMaintenance -> "Crafting";
            case SwapLobby -> "Swapping lobby";
            case Idle -> "Idle";
        };
    }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
        HotbarSlotStack.INSTANCE.resetState();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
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
        this.transitionToStateInternal(MacroState.Start);
    }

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
        this.finishBreakRotationInternal();
        this.finishIdleRotationInternal();
        nextActive = false;
        CURRENT_ITEMS.clear();
        isInFarmAreaRef.reset();
        DropsPickerTask.INSTANCE.stopIfRunning();
        RiftStorageDepositTask.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        BerberisStateRunner.updateTurboEligibility(this);
        BerberisStateRunner.reconcileReplacedTarget(this);
        switch (macroState) {
            case Start -> this.tickStartState();
            case SelectField -> BerberisStateRunner.tickSelectField(this);
            case FindTarget -> BerberisStateRunner.tickFindTarget(this);
            case MoveToParticle -> BerberisStateRunner.tickMoveToParticle(this);
            case GoToTarget -> BerberisStateRunner.tickGoToTarget(this);
            case BreakTarget -> BerberisStateRunner.tickBreakTarget(this);
            case CollectDrops -> BerberisStateRunner.tickCollectDrops(this);
            case InventoryMaintenance -> BerberisStateRunner.tickInventoryMaintenance(this);
            case SwapLobby -> BerberisStateRunner.tickSwapLobby(this);
            case Idle -> {
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickStartState() {
        if (!this.isInDreadfarmArea()) {
            this.returnOrStop("Not in Dreadfarm.");
            return;
        }
        Integer wandSlot = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(new String[]{"Wand of Farming"});
        if (wandSlot == null) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "You must have a Wand of Farming in your hotbar to use this macro."
            );
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        this.transitionToStateInternal(MacroState.Idle);
        HotbarSlotStack.INSTANCE.processCount(
            wandSlot,
            "wiltedberberis-wand",
            (Function0<Object>) WiltedBerberisMacroFeature::updateBerberisMacroRelaxed
        );
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        BerberisEventHandlers.onBlockChanged(changed);
    }

    @Subscribe
    public final void onEntityTrackEvent(EntityTrackEvent event) {
        BerberisEventHandlers.onEntityTracked(event);
    }

    @Subscribe
    public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        if (startAttack.getHitResult() instanceof BlockHitResult blockHit
            && Objects.equals(blockHit.getBlockPos(), activeTargetPos)) {
            lookupCache.put(blockHit.getBlockPos(), Unit.INSTANCE);
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Packet<?> packet = post.getPacket();
        if (packet instanceof ClientboundLevelParticlesPacket particlePacket) {
            BerberisEventHandlers.onParticlePacket(this, particlePacket);
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundTakeItemEntityPacket takePacket) {
            BerberisEventHandlers.onTakeItemPacket(takePacket);
        }
    }

    public final void finishBreakRotationInternal() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    public final void finishIdleRotationInternal() {
        if (activeRotationHandle != null) {
            activeRotationHandle.processTarget();
        }
        activeRotationHandle = null;
    }

    public final void stopIdleFieldWalkInternal() {
        if (nextActive) {
            nextActive = false;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    public final void stopIdleFieldHoldInternal() {
        this.finishIdleRotationInternal();
        this.stopIdleFieldWalkInternal();
    }

    public final void transitionToStateInternal(MacroState nextState) {
        if (macroState != nextState) {
            NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        }
        macroState = nextState;
    }

    public final boolean getTurboModeSettingInternal() {
        return this.getTurboModeSetting();
    }

    public final double getDisableTurboPlayerRangeInternal() {
        return this.getDisableTurboModePlayerRange().doubleValue();
    }

    public final int getDelayAfterBreakMsInternal() {
        return this.getDelayAfterBreakMs().intValue();
    }

    public final int getFieldSelectionInternal() {
        return this.getFieldSelection();
    }

    public final int getOccupiedFieldActionInternal() {
        return this.getOccupiedFieldAction();
    }

    public final double getRotationDurationMultiplierInternal() {
        return this.getRotationDurationMultiplier().doubleValue();
    }

    public final String getNoReturnReasonInternal() {
        return this.getEffectiveNoReturnReason();
    }

    private boolean isInDreadfarmArea() {
        if (!SkyBlockProfileTracker.INSTANCE.isAltActive()
            || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        return NebulaRuntime.isPayloadAlt(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), (Object[]) ALLOWED_AREA_NAMES);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getTurboModeSetting() {
        return (Boolean) turboModeSettingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Number getDisableTurboModePlayerRange() {
        return (Number) disableTurboModePlayerRangeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private Number getDelayAfterBreakMs() {
        return (Number) delayAfterBreakMsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private int getFieldSelection() {
        return ((Number) fieldSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
    }

    private int getOccupiedFieldAction() {
        return ((Number) occupiedFieldActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public enum MacroState {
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

        public static final EnumEntries<MacroState> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record BerberisField(BlockPos seed, Set<BlockPos> blocks) {
        public BlockPos getSeed() {
            return this.seed;
        }

        public Set<BlockPos> getBlocks() {
            return this.blocks;
        }
    }

    public static final class BerberisHudSingletons {
        public static final BerberisHudSingletons INSTANCE = new BerberisHudSingletons();

        @SuppressWarnings("rawtypes")
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            351382523,
            false,
            (Function2<Composer, Integer, Unit>) (composer, changed) ->
                BerberisHudSingletons.renderBerberisHud(composer, changed.intValue())
        );

        @SuppressWarnings("rawtypes")
        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderBerberisHud(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                WiltedBerberisHudOverlay.renderWiltedBerberis(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
