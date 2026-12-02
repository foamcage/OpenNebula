package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.rift.mining.TimiteChainRunner;
import zip.nebula.client.feature.rift.mining.TimiteCraftingHelper;
import zip.nebula.client.feature.rift.mining.TimiteVeinScanner;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.snake.TimiteHudOverlay;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TimiteMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final TimiteMacroFeature INSTANCE = new TimiteMacroFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[]{
        new PropertyReference1Impl(TimiteMacroFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(TimiteMacroFeature.class, "agingType", "getAgingType()I", 0),
        new PropertyReference1Impl(TimiteMacroFeature.class, "maxChainSize", "getMaxChainSize()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TimiteMacroFeature.class, "renderAgingChain", "getRenderAgingChain()Z", 0),
        new PropertyReference1Impl(TimiteMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TimiteMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );

    public static final KeybindSetting toggleTimiteMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Timite Macro",
        null,
        (Function1<Object, Object>) boolVal -> TimiteMacroFeature.handleTimiteMacro((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final AreaRequirement theMountaintop = new AreaRequirement(
        "The Mountaintop",
        (Function0<Object>) () -> TimiteMacroFeature.canTimiteMacroFeature(INSTANCE)
    );

    public static final DropdownSetting modeDelegate;
    public static final DropdownSetting agingTypeDelegate;

    public static final SliderSetting maxChainSizeSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        6,
        "Max Aging Chain Size",
        "Maximum amount of connected blocks to age before mining them.",
        1,
        12,
        0,
        null,
        (Function0<Object>) TimiteMacroFeature::shouldTimiteMacroNow,
        null,
        320,
        null
    );

    public static final ToggleSetting renderAgingChainSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Render Aging Chain",
        null,
        (Function0<Object>) TimiteMacroFeature::shouldTimiteMacro,
        null,
        20,
        null
    );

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

    public static final List<?> ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Timite Stats",
            null,
            (Function0<Object>) TimiteMacroFeature::shouldTimiteMacroFast,
            null,
            TimiteHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );

    public static final MacroStatsTracker.NamedEntry youngiteStat = INSTANCE.getSessionStats().getText("Youngite");
    public static final MacroStatsTracker.NamedEntry timiteStat = INSTANCE.getSessionStats().getText("Timite");
    public static final MacroStatsTracker.NamedEntry obsoliteStat = INSTANCE.getSessionStats().getText("Obsolite");
    public static final MacroStatsTracker.NamedEntry highliteStat = INSTANCE.getSessionStats().getText("Highlite");
    public static final MacroStatsTracker.NamedEntry discriteStat = INSTANCE.getSessionStats().getText("Discrite");

    public static final Lazy<List<Vein>> lazyValue = LazyKt.lazy(TimiteMacroFeature::collectItems);

    public static MacroState macroState = MacroState.Start;
    public static Vein vein;
    public static BlockPos targetPos;
    public static BlockPos activeTargetPos;
    public static RotationHandle rotationHandle;
    public static final List<BlockPos> ACTIVE_ITEMS = new ArrayList<>();
    public static int counter;
    public static int selectedIndex = -1;
    public static int activeSelectedIndex = -1;
    public static int activeCounter;
    public static boolean active;
    public static boolean currentActive;
    public static final Map<String, Integer> ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final Cache<BlockPos, Unit> lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final Cache<BlockPos, Integer> activeLookupCache = Caffeine.newBuilder().expireAfterWrite(6L, TimeUnit.SECONDS).build();
    public static final Cache<BlockPos, Unit> currentLookupCache = Caffeine.newBuilder().expireAfterWrite(8L, TimeUnit.SECONDS).build();
    public static final Cache<BlockPos, Unit> primaryLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final List<Pair<String, MacroStatsTracker.NamedEntry>> PRIMARY_ITEMS;

    private static final String TOOL_SLOT_TAG = "timitemacro-tool";

    static {
        String[] oreTypes = {"Youngite", "Timite", "Obsolite", "Highlite (Auto Craft)", "Discrite (Auto Craft)"};
        modeDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Ore Type", null, oreTypes, null, null, 52, null);
        String[] agingTypes = {"One-by-One", "Full Vein"};
        agingTypeDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Aging Type", null, agingTypes, null, null, 52, null);
        PRIMARY_ITEMS = List.of(
            TuplesKt.to("YOUNGITE", youngiteStat),
            TuplesKt.to("TIMITE", timiteStat),
            TuplesKt.to("OBSOLITE", obsoliteStat),
            TuplesKt.to("HIGHLITE", highliteStat),
            TuplesKt.to("DISCRITE", discriteStat)
        );
    }

    public TimiteMacroFeature() {
        super("Timite Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public static final List<Vein> collectItems() {
        return TimiteVeinScanner.createInitialVeins();
    }

    public static final boolean shouldTimiteMacro() {
        return INSTANCE.getAgingType() != 1;
    }

    public static final boolean shouldTimiteMacroNow() {
        return INSTANCE.getAgingType() != 1;
    }

    public static final boolean shouldTimiteMacroFast() {
        return INSTANCE.getShowHud();
    }

    public static final boolean canTimiteMacroFeature(TimiteMacroFeature feature) {
        return feature.isAtMountaintopInternal();
    }

    public static final Unit handleTimiteMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final void handleBlockPos(BlockPos pos) {
        if (macroState == MacroState.RecolorTarget && Objects.equals(activeTargetPos, pos)) {
            TimiteChainRunner.abortRecolorOnTarget(INSTANCE, pos);
        }
    }

    public static final void updateTimiteMacroFast() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        TimiteChainRunner.advanceTarget(INSTANCE);
    }

    public static final Unit collectBlockPos(BlockPos pos, String reason) {
        currentLookupCache.put(pos, Unit.INSTANCE);
        targetPos = null;
        TimiteChainRunner.selectStandSpotForCurrentVein(INSTANCE);
        return Unit.INSTANCE;
    }

    public static final void recordBlockPos(BlockPos pos) {
        TimiteChainRunner.onMiningFailed(INSTANCE, pos);
    }

    public static final void handleBlockPosNow(BlockPos pos) {
        TimiteChainRunner.onBlockMined(INSTANCE, pos);
    }

    public static final Unit updateTimiteMacroCached() {
        currentActive = false;
        INSTANCE.transitionToStateInternal(MacroState.SelectVein);
        return Unit.INSTANCE;
    }

    public static final Unit updateTimiteMacroActive() {
        NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Rift Storage is full. Warping home and stopping macro.");
        NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final Unit handleText(String errorMessage) {
        TimiteChainRunner.failMacroWithMessage(INSTANCE, errorMessage);
        return Unit.INSTANCE;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleTimiteMacroSetting;
    }

    @Override
    public List<?> getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getTheMountaintop();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return theMountaintop;
    }

    public RiftReturnAction getTheMountaintop() {
        return new RiftReturnAction(
            RiftWarpDestination.THE_SEVENTH_SIN,
            "The Mountaintop",
            (Function0<Object>) () -> TimiteMacroFeature.canTimiteMacroFeature(this)
        );
    }

    public final MacroStatsTracker.NamedEntry getYoungiteStat() {
        return youngiteStat;
    }

    public final MacroStatsTracker.NamedEntry getTimiteStat() {
        return timiteStat;
    }

    public final MacroStatsTracker.NamedEntry getObsoliteStat() {
        return obsoliteStat;
    }

    public final MacroStatsTracker.NamedEntry getMacroState() {
        return switch (this.getMode()) {
            case 0 -> youngiteStat;
            case 1 -> timiteStat;
            case 2 -> obsoliteStat;
            case 3 -> highliteStat;
            default -> discriteStat;
        };
    }

    public final boolean shouldTimiteMacroDirect() {
        return this.getMode() >= 3;
    }

    public final float getTimiteMacro() {
        return TimiteCraftingHelper.computeCraftingProgress(this.getMode());
    }

    public final String getText() {
        return switch (macroState) {
            case Start -> "Starting";
            case SelectVein -> "Selecting vein";
            case WalkToStand -> "Walking";
            case RecolorTarget -> "Changing ore";
            case MineTarget -> "Mining";
            case InventoryMaintenance -> "Crafting / storing";
        };
    }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        ENTRIES_BY_KEY.clear();
        for (Pair<String, MacroStatsTracker.NamedEntry> entry : PRIMARY_ITEMS) {
            String itemId = entry.getFirst();
            int count = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, itemId, false, 2, null);
            ENTRIES_BY_KEY.put(itemId, count);
        }
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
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
        RiftStorageDepositTask.INSTANCE.stopIfRunning();
        this.transitionToStateInternal(MacroState.Start);
        lookupCache.invalidateAll();
        activeLookupCache.invalidateAll();
        currentLookupCache.invalidateAll();
        primaryLookupCache.invalidateAll();
        vein = null;
        selectedIndex = -1;
        activeSelectedIndex = -1;
        currentActive = false;
    }

    @Override
    public void clearRuntimeState() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.finishActiveRotationInternal();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
        HotbarSlotStack.INSTANCE.applyText(TOOL_SLOT_TAG);
        targetPos = null;
        activeTargetPos = null;
        ACTIVE_ITEMS.clear();
        counter = 0;
        activeCounter = 0;
        active = false;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        TimiteChainRunner.updateItemCollectionStats(PRIMARY_ITEMS, ENTRIES_BY_KEY);
        if (TimiteChainRunner.shouldAbandonWalkForContestedVein(this)) {
            return;
        }
        switch (macroState) {
            case Start -> this.tickStartState();
            case SelectVein -> TimiteChainRunner.tickSelectVeinState(this);
            case WalkToStand -> TimiteChainRunner.tickWalkToStandState(this);
            case RecolorTarget -> TimiteChainRunner.tickRecolorTargetState(this);
            case MineTarget -> TimiteChainRunner.tickMineTargetState(this);
            case InventoryMaintenance -> TimiteChainRunner.tickInventoryMaintenanceState(this);
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickStartState() {
        if (!this.isAtMountaintopInternal()) {
            this.returnOrStop("Not at the Mountaintop.");
            return;
        }
        if (!TimiteChainRunner.verifyHotbarToolsAndBegin(this)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        TimiteChainRunner.onBlockChanged(this, changed);
    }

    @Subscribe
    public final void onAutoItemUseEvent(AutoItemUseEvent event) {
        if (event.getSource() != AutoItemUseEvent.Source.AUTO_TUBA) {
            return;
        }
        if (macroState == MacroState.RecolorTarget || macroState == MacroState.MineTarget || !ACTIVE_ITEMS.isEmpty()) {
            event.cancel();
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        if (!this.getRenderAgingChain() || ACTIVE_ITEMS.isEmpty()) {
            return;
        }
        TimiteCraftingHelper.renderAgingChain(
            event,
            ACTIVE_ITEMS,
            counter,
            activeTargetPos,
            macroState == MacroState.MineTarget
        );
    }

    public final int getModeInternal() {
        return this.getMode();
    }

    public final int getAgingTypeInternal() {
        return this.getAgingType();
    }

    public final int getMaxChainSizeInternal() {
        return this.getMaxChainSize().intValue();
    }

    public final double getRotationDurationMultiplierInternal() {
        return this.getRotationDurationMultiplier().doubleValue();
    }

    public final boolean isAtMountaintopInternal() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        return RiftModule.INSTANCE.getRiftZone() == RiftZone.Mountaintop
            || Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "The Mountaintop");
    }

    public final boolean equipToolSlotInternal(int slot) {
        if (!HotbarSlotStack.INSTANCE.isCount(slot, TOOL_SLOT_TAG)) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slot, TOOL_SLOT_TAG, null, 4, null);
        }
        return !HotbarSwapManager.INSTANCE.isState()
            && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == slot;
    }

    public final void finishActiveRotationInternal() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    public final void transitionToStateInternal(MacroState nextState) {
        if (macroState != nextState) {
            NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        }
        macroState = nextState;
    }

    private int getMode() {
        return ((Number) modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private int getAgingType() {
        return ((Number) agingTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    private Number getMaxChainSize() {
        return (Number) maxChainSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getRenderAgingChain() {
        return (Boolean) renderAgingChainSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public enum MacroState {
        Start,
        SelectVein,
        WalkToStand,
        RecolorTarget,
        MineTarget,
        InventoryMaintenance;

        public static final EnumEntries<MacroState> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class Vein {
        public final BlockPos seed;
        public final Set<BlockPos> blocks;

        public Vein(BlockPos seed, Set<BlockPos> blocks) {
            this.seed = seed;
            this.blocks = blocks;
        }

        @SuppressWarnings("unchecked")
        public Vein(BlockPos pos, Set<?> set, int mask, DefaultConstructorMarker defaultMarker) {
            this(pos, (mask & 2) != 0 ? new LinkedHashSet<>() : (Set<BlockPos>) set);
        }

        public Vein(BlockPos pos) {
            this(pos, null, 2, null);
        }

        public final BlockPos getSeed() {
            return this.seed;
        }

        public final Set<BlockPos> getBlocks() {
            return this.blocks;
        }

        @Override
        public String toString() {
            return "Vein(seed=" + this.seed + ", blocks=" + this.blocks + ")";
        }

        @Override
        public int hashCode() {
            return this.seed.hashCode() * 31 + this.blocks.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Vein otherVein)) {
                return false;
            }
            return Objects.equals(this.seed, otherVein.seed) && Objects.equals(this.blocks, otherVein.blocks);
        }
    }

    public static final class TimiteHudSingletons {
        public static final TimiteHudSingletons INSTANCE = new TimiteHudSingletons();

        @SuppressWarnings("rawtypes")
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -323888613,
            false,
            (Function2<Composer, Integer, Unit>) (composer, changed) -> TimiteHudSingletons.renderTimiteHud(composer, changed.intValue())
        );

        @SuppressWarnings("rawtypes")
        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderTimiteHud(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                TimiteHudOverlay.renderTimite(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
