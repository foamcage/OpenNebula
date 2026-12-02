package zip.nebula.client.feature.qol;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.misc.FairySoulStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulDataset;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.ApproachKind;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.Phase;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.SoulKey;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRouteHelper;
import zip.nebula.client.feature.qol.fairysoul.FairySoulSkipReason;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWaypoint;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FairySoulMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final FairySoulMacroFeature INSTANCE = new FairySoulMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(FairySoulMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(FairySoulMacroFeature.class, "manaAction", "getManaAction()I", 0),
        new PropertyReference1Impl(FairySoulMacroFeature.class, "manaWait", "getManaWait()Ljava/lang/Number;", 0)
    };
    public static final Role requiredRole = Role.Beta;
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggleFairySoulMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Fairy Soul Macro",
        null,
        (Function1) boolVal -> FairySoulMacroFeature.resolveEnabled((Boolean) boolVal),
        null,
        null,
        52,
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
    public static final DropdownSetting manaActionDelegate = FeatureBase.selectorSettingWithDefaults(
        INSTANCE,
        0,
        "Out of Mana",
        "What to do when the next teleports cost more mana than you have: stand still until it refills, or walk on and teleport again later.",
        new String[] {"Wait", "Walk"},
        null,
        null,
        48,
        null
    );
    public static final SliderSetting manaWaitSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        10,
        "Mana Wait Time",
        "How long to wait or walk before trying the teleports again.",
        1,
        60,
        0,
        DurationUnit.SECONDS,
        null,
        null,
        416,
        null
    );
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Fairy Soul Stats",
            null,
            (Function0) FairySoulMacroFeature::shouldMacroReadySecondary,
            null,
            FairySoulFoundStore.HUD_COMPOSABLE_CONTENT,
            10,
            null
        )
    );
    public static final MacroTravelSettings travelMode = new MacroTravelSettings(
        INSTANCE,
        INSTANCE.getSettingCategory().resolveSettingCategory(INSTANCE.getMacroName() + " Travel"),
        Set.of(MacroTravelSettings.Mode.AOTV, MacroTravelSettings.Mode.ETHERWARP),
        Set.of(MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.FLY)
    );

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
    public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(90, DurationUnit.SECONDS);
    public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
    public static final long FALLBACK_TIMEOUT_DURATION = DurationKt.toDuration(6, DurationUnit.SECONDS);
    public static final long EXTRA_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final long AUX_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
    public static final long EXTENDED_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);
    public static final long DEFERRED_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
    public static final long PENDING_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final long CACHED_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);
    public static final long LATEST_TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);

    public static Phase entry = Phase.REQUEST;
    public static long timestamp = KotlinStdlib.monotonicMarkNow();
    public static SkyBlockProfileTracker.Stage secondaryEntry;
    public static final ArrayDeque<FairySoulWaypoint> pendingQueue = new ArrayDeque<>();
    public static FairySoulWaypoint fairySoulWaypoint;
    public static ApproachKind altEntry = ApproachKind.APPROACH;
    public static FairySoulStep fallbackEntry;
    public static int count;
    public static RotationHandle extraEntry;
    public static final HashMap<Integer, Integer> entriesMap = new HashMap<>();
    public static final HashMap<Integer, Integer> secondaryEntriesMap = new HashMap<>();
    public static Integer secondaryCount;
    public static int altCount;
    public static boolean active;
    public static final LinkedHashMap<SoulKey, FairySoulSkipReason> altEntriesMap = new LinkedHashMap<>();
    public static FairySoulDataset fairySoulDataset;
    public static final HashSet<String> trackedSet = new HashSet<>();
    public static boolean secondaryActive;
    public static final HashSet<String> secondaryTrackedSet = new HashSet<>();
    public static ValueTimeMark valueTimeMark;
    public static long TIMESTAMP = DEFERRED_TIMEOUT_DURATION;
    public static boolean altActive;
    public static ScreenSyncTracker.NamedEntry auxEntry;
    public static final CooldownTimer PREVIOUS_TIMEOUT_DURATION = new CooldownTimer(
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        null
    );
    public static int fallbackCount;

    public FairySoulMacroFeature() {
        super("Fairy Soul Macro", QolModule.INSTANCE, null, 0L, 12, null);
    }

    public final String getFairySoul() {
        return FairySoulFoundStore.formatPhaseStatus(this.isTravelling(), secondaryEntry, entry, fairySoulWaypoint);
    }

    @Override
    public void onFullPause() {
        if (fallbackEntry != null) {
            fallbackEntry.cancelStep();
        }
        fallbackEntry = null;
        if (extraEntry != null) {
            extraEntry.processTarget();
        }
        extraEntry = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (entry == Phase.GUIDE) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        valueTimeMark = null;
        Phase pausedPhase = switch (entry) {
            case GUIDE, WAITING, LIMITED -> Phase.REQUEST;
            case TRAVEL -> Phase.GO;
            case CLICK, CONFIRM -> altEntry == ApproachKind.APPROACH
                && fairySoulWaypoint != null
                && !fairySoulWaypoint.getStages().isEmpty()
                ? Phase.STAGE
                : Phase.ARRIVED;
            default -> entry;
        };
        FairySoulMacroController.transitionPhase(this, pausedPhase);
    }

    public final ArmorStand resolveArmorStand(FairySoulWaypoint waypoint) {
        return FairySoulFoundStore.findClosestSoulArmorStand(waypoint);
    }

    public static boolean applyWithDefaults(
        FairySoulMacroFeature feature,
        String failureReason,
        FairySoulSkipReason skipReason,
        int mask,
        Object superCallMarker
    ) {
        FairySoulSkipReason resolvedReason = (mask & 2) != 0 ? FairySoulSkipReason.UNREACHABLE : skipReason;
        return FairySoulMacroController.recordAttemptOrSkip(feature, failureReason, resolvedReason);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        FairySoulMacroController.onTickStart(this);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (!this.isExternallyPaused()) {
            this.resetTransientState();
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (entry == Phase.GUIDE) {
            auxEntry = inventoryOpened.getInventory();
            PREVIOUS_TIMEOUT_DURATION.reset();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (entry == Phase.STAGE && fallbackEntry != null) {
            fallbackEntry.onChatComponent(receive.getMessage());
        }
        if (entry != Phase.CLICK && entry != Phase.CONFIRM) {
            return;
        }
        String cleanMsg = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        boolean newlyFound = Objects.equals(cleanMsg, "SOUL! You found a Fairy Soul!");
        if (!newlyFound && !Objects.equals(cleanMsg, "You have already found that Fairy Soul!")) {
            return;
        }
        if (fairySoulWaypoint == null) {
            return;
        }
        FairySoulWaypoint wp = fairySoulWaypoint;
        FairySoulFoundStore.INSTANCE.recordFoundSouls(secondaryEntry.getText(), CollectionsKt.listOf(wp.getId()));
        if (newlyFound) {
            fallbackCount++;
        }
        NebulaChatLogger.logText(
            this.getMacroName(),
            "Soul " + wp.getId() + " " + (newlyFound ? "found" : "was found already")
        );
        FairySoulMacroController.clearCurrentWaypointState();
        FairySoulMacroController.transitionPhase(this, Phase.NEXT);
    }

    void travelToIsland(SkyBlockProfileTracker.Stage stage) {
        secondaryEntry = stage;
        entriesMap.clear();
        secondaryEntriesMap.clear();
        secondaryCount = null;
        NebulaChatLogger.processText(this.getMacroName(), "Going to " + stage.getSecondaryText());
        this.startIslandTravelTask(
            invokeWithDefaults(this, stage, null, 2, null),
            str -> resolveSkipping(stage, (String) str)
        );
    }

    void warpToIslandSpawn() {
        SkyBlockProfileTracker.Stage stage = secondaryEntry;
        NebulaChatLogger.processText(
            this.getMacroName(),
            "No way on from here, warping to the " + stage.getSecondaryText() + " spawn"
        );
        this.startIslandTravelTask(
            this.resolveFailedTo(stage, stage.getAltText()),
            str -> resolveTextAlt((String) str)
        );
    }

    private void startIslandTravelTask(MacroTravelTask travelTask, Function1 failureCallback) {
        MacroBase.returnBackAndContinueWithDefaults(
            this,
            travelTask,
            null,
            str -> FairySoulMacroFeature.resolveHandler(failureCallback, (String) str),
            2,
            null
        );
    }

    private static Unit resolveSkipping(SkyBlockProfileTracker.Stage stage, String reason) {
        NebulaChatLogger.processTextPrimary(
            INSTANCE.getMacroName(),
            "Skipping " + stage.getSecondaryText() + ": " + reason
        );
        trackedSet.add(stage.getText());
        secondaryEntry = null;
        return Unit.INSTANCE;
    }

    private static Unit resolveTextAlt(String message) {
        NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), message);
        return Unit.INSTANCE;
    }

    @Override
    public boolean onEnable() {
        secondaryEntry = null;
        entriesMap.clear();
        secondaryEntriesMap.clear();
        secondaryCount = null;
        altEntriesMap.clear();
        fairySoulDataset = null;
        trackedSet.clear();
        fallbackCount = 0;
        altActive = false;
        this.resetTransientState();
        FairySoulRouteHelper.warnMissingEquipment(
            this.getMacroName(),
            FairySoulMacroController.canUseAotv(),
            FairySoulMacroController.canUseEtherwarp(),
            FairySoulMacroController.hasSuperboomInInventory()
        );
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
        secondaryEntry = null;
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public void onReturned() {
        FairySoulMacroController.transitionPhase(this, Phase.REQUEST);
    }

    @Override
    public void resetTransientState() {
        if (entry == Phase.GUIDE) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        FairySoulMacroController.clearCurrentWaypointState();
        pendingQueue.clear();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        valueTimeMark = null;
        FairySoulMacroController.transitionPhase(this, Phase.REQUEST);
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return secondaryEntry != null ? invokeWithDefaults(INSTANCE, secondaryEntry, null, 2, null) : null;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return secondaryEntry != null ? AreaRequirement.COMPANION.ofIsland(secondaryEntry) : null;
    }

    public final void updatePosition(Vec3 targetPos, double arrivalRadius, Function1 callback) {
        Vec3 snapped = (Vec3) PathGeometryHelper.INSTANCE.snapToWalkableSurface(targetPos).getFirst();
        SpatialTarget vecPathTarget = new VecPathTarget(snapped);
        PathTravelModes travelModes = FairySoulRouteHelper.resolveTravelModes(
            travelMode,
            fairySoulDataset,
            fairySoulWaypoint,
            active
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            () -> FairySoulMacroFeature.updateHandler(callback),
            str -> FairySoulMacroFeature.resolveTripFailed(callback, (String) str),
            arrivalRadius,
            TIMEOUT_DURATION,
            false
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            vecPathTarget,
            travelModes,
            travelMode.resolveTarget(settings),
            null,
            8,
            null
        );
    }

    public final RunRouteAction resolveFailedTo(SkyBlockProfileTracker.Stage stage, String warpCommand) {
        return new RunRouteAction(
            new IslandRoute(stage.getSecondaryText(), stage, CollectionsKt.emptyList()),
            warpCommand
        );
    }

    public static RunRouteAction invokeWithDefaults(
        FairySoulMacroFeature feature,
        SkyBlockProfileTracker.Stage stage,
        String warpCommand,
        int mask,
        Object superCallMarker
    ) {
        String resolvedCommand = (mask & 2) != 0 ? null : warpCommand;
        return feature.resolveFailedTo(stage, resolvedCommand);
    }

    public final int getCount() {
        return FairySoulFoundStore.INSTANCE.countTotalFound();
    }

    public final int getFairySoulSecondary() {
        return fairySoulDataset != null ? fairySoulDataset.getTotal() : 0;
    }

    public final String getSecondaryEntry() {
        SkyBlockProfileTracker.Stage stage = secondaryEntry != null
            ? secondaryEntry
            : SkyBlockProfileTracker.INSTANCE.getEntry();
        return stage.getSecondaryText();
    }

    public final int getFallbackCount() {
        return fallbackCount;
    }

    public final int getAltEntries() {
        int skipped = altEntriesMap.size();
        if (fairySoulDataset != null && fairySoulDataset.getUnreachable() != null) {
            return skipped + fairySoulDataset.getUnreachable().size();
        }
        return skipped;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    int getManaAction() {
        return ((Number) manaActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    Number getManaWait() {
        return (Number) manaWaitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleFairySoulMacroSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public Role getRequiredRole() {
        return requiredRole;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    public static final boolean shouldMacroReadySecondary() {
        return INSTANCE.getShowHud();
    }

    public static final Unit resolveEnabled(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final void updateFairySoul(
        FairySoulMacroFeature feature,
        byte statusByte,
        FairySoulDataset dataset
    ) {
        FairySoulMacroController.applyIslandDataset(feature, statusByte, dataset);
    }

    public static final void updateHandler(Function1 callback) {
        callback.invoke(true);
    }

    public static final Unit resolveTripFailed(Function1 callback, String reason) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "The trip failed: " + reason);
        callback.invoke(false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback, String reason) {
        INSTANCE.unpause(MacroInterruptType.TRAVEL);
        callback.invoke(reason);
        FairySoulMacroController.transitionPhase(INSTANCE, Phase.REQUEST);
        return Unit.INSTANCE;
    }

    public static final class SuperboomTntAction extends FairySoulStep {
        public static final SuperboomTntAction.Companion COMPANION = new SuperboomTntAction.Companion(null);
        public static final List<String> items = List.of("SUPERBOOM_TNT", "INFINITE_SUPERBOOM_TNT");
        public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

        public final BlockPos blockPos;
        public final long timestamp;
        public RotationHandle entry;
        public boolean enabled;

        public SuperboomTntAction(BlockPos blockPos) {
            super(FairySoulSkipReason.ITEM);
            this.blockPos = blockPos;
            this.timestamp = KotlinStdlib.monotonicMarkNow();
        }

        @Override
        public FairySoulStep.StepStatus tickStep() {
            if (MinecraftAccessor.getLevel().getBlockState(this.blockPos).isAir()) {
                return FairySoulStep.StepStatus.DONE;
            }
            if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.timestamp), TIMEOUT_DURATION) > 0) {
                return FairySoulStep.StepStatus.RETRY;
            }
            if (this.enabled) {
                return FairySoulStep.StepStatus.RUNNING;
            }
            Integer tntSlot = SkyBlockMenuHelper.INSTANCE.findCount(items);
            if (tntSlot == null) {
                NebulaChatLogger.processTextPrimary(
                    FairySoulMacroFeature.INSTANCE.getMacroName(),
                    "Unable to find any Superboom TNT in the hotbar! Skipping this fairy soul..."
                );
                return FairySoulStep.StepStatus.SKIP;
            }
            if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != tntSlot) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, tntSlot, false, null, 6, null);
                return FairySoulStep.StepStatus.RUNNING;
            }
            if (this.entry == null) {
                this.entry = RotationController.invokeWithDefaults(
                    RotationController.INSTANCE,
                    new BlockAim(this.blockPos),
                    new AimSettings(0.0, true, false, null, null, null, 61, null),
                    false,
                    4,
                    null
                );
            }
            if (!this.entry.isStatePrimary()) {
                return FairySoulStep.StepStatus.RUNNING;
            }
            InputController.INSTANCE.rightClick();
            this.enabled = true;
            return FairySoulStep.StepStatus.RUNNING;
        }

        @Override
        public void cancelStep() {
            if (this.entry != null) {
                this.entry.processTarget();
            }
        }

        public static final List<String> getItems() {
            return items;
        }

        public static final class Companion {
            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final List<String> getItems() {
                return SuperboomTntAction.getItems();
            }
        }
    }
}
