package zip.nebula.client.feature.miningqol.metaldetector;

import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;

public final class MetalDetectorMacroTask extends SubTaskBase {

    public static final MetalDetectorMacroTask INSTANCE = new MetalDetectorMacroTask();
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);
    public static final Regex DETECTOR_FOUND_REGEX = new Regex("^You found (.+) with your Metal Detector!$");

    public static Settings settings;
    public static DetectorPhase stashingTools = DetectorPhase.SCAN;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(80, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.SECONDS));
    public static final CooldownTimer cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(900, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer primaryTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(150, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer secondaryTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer cachedTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer nextTimeoutTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
    public static final CooldownTimer pendingTimeoutTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
    public static final CooldownTimer targetTimeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

    public static int selectedIndex = -1;
    public static MetalDetectorSample detectorReading;
    public static int counter;
    public static boolean active;
    public static int activeCounter;
    public static BlockPos targetPos;
    public static RotationHandle rotationHandle;
    public static String label;
    public static String activeLabel;
    public static boolean currentActive;

    public static final Unit updateDetectorMacro() {
        currentActive = true;
        return Unit.INSTANCE;
    }

    public static final Unit handleTextNow(String errorText) {
        activeLabel = errorText;
        return Unit.INSTANCE;
    }

    public static final void updateDetectorMacroNow() {
        if (stashingTools == DetectorPhase.CLAIM) {
            INSTANCE.retryTravelAfterFailedClaims();
        }
    }

    @Override
    public void startTask(Object unitArg, Object settingsArg) {
        handleResult((Unit) unitArg, (Settings) settingsArg);
    }

    public void handleResult(Unit unit, Settings nextSettings) {
        stopIfRunning();
        settings = nextSettings;
        setRunning(true);
        selectedIndex = -1;
        active = false;
        activeCounter = 0;
        targetPos = null;
        label = null;
        counter = 0;
        transitionPhase(DetectorPhase.SCAN);
        cooldownTimer.reset();
        pendingTimeoutTimer.reset();
        nextTimeoutTimer.reset();
    }

    public void handleResultNow(Unit unit, Settings nextSettings) {
        if (!isRunning()) {
            handleResult(unit, nextSettings);
        } else {
            settings = nextSettings;
        }
    }

    @Override
    public void stopTask() {
        if (!isRunning()) {
            return;
        }
        setRunning(false);
        settings = null;
        DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorSafe();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        releaseRotationHandle();
        BackpackStorageTask.INSTANCE.stopIfRunning();
        HotbarSlotStack.INSTANCE.applyText("metal-detector-macro");
        targetPos = null;
        super.stopTask();
    }

    public final String getText() {
        return switch (stashingTools) {
            case SCAN -> formatScanStatusText();
            case TRAVEL -> DivanTreasureNavigator.INSTANCE.isTreasureNavigator() ? "Etherwarping" : "Going to chest";
            case CLAIM -> "Claiming";
            case STASH -> "Stashing tools";
            case CLAIMED -> "Claimed";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    private static String formatScanStatusText() {
        MetalDetectorSolver.TriangulationEstimate estimate = MetalDetectorSolver.INSTANCE.getTriangulationEstimate();
        if (estimate.getEstimateConfidence() == MetalDetectorSolver.EstimateConfidence.AMBIGUOUS) {
            return "Narrowing down (" + estimate.getCounter() + " spots)";
        }
        return "Scanning";
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!isRunning()) {
            return;
        }
        targetPos = null;
        boolean tickDue = stashingTools == DetectorPhase.CLAIM || timeoutTimer.hasElapsed(true);
        if (!tickDue || MinecraftAccessor.getInstance().gui.screen() != null) {
            return;
        }
        if (label != null) {
            completeChestClaim(label);
            return;
        }
        if (!verifyPreconditionsAndEquipDetector()) {
            return;
        }
        switch (stashingTools) {
            case SCAN -> MetalDetectorStepHelper.tickScanPhase(this);
            case TRAVEL -> MetalDetectorStepHelper.tickTravelPhase(this);
            case CLAIM -> MetalDetectorStepHelper.tickClaimPhase(this);
            case CLAIMED -> tickPostClaimPhase();
            case STASH -> MetalDetectorStepHelper.tickStashPhase(this);
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickPostClaimPhase() {
        if (!CooldownTimer.hasElapsedWithDefaults(cachedTimeoutTimer, false, 1, null)) {
            return;
        }
        if (MetalDetectorStepHelper.shouldStashToolsNow()) {
            MetalDetectorStepHelper.startToolStash(this);
        } else {
            transitionPhase(DetectorPhase.SCAN);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!isRunning()) {
            return;
        }
        String trimmed = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        MatchResult match = DETECTOR_FOUND_REGEX.matchEntire(trimmed);
        if (match != null) {
            label = match.getGroupValues().get(1);
        }
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (targetPos == null) {
            return;
        }
        BlockPos punchPos = targetPos;
        targetPos = null;
        double blockReach = MinecraftAccessor.getPlayer().blockInteractionRange();
        double pickRange = Math.max(blockReach, MinecraftAccessor.getPlayer().entityInteractionRange());
        HitResult hitResult = MinecraftAccessor.getPlayer().pick(pickRange, 1.0F, false);
        if (hitResult instanceof BlockHitResult blockHit
            && blockHit.getType() == HitResult.Type.BLOCK
            && Objects.equals(blockHit.getBlockPos(), punchPos)
            && blockHit.getLocation().closerThan(MinecraftAccessor.getPlayer().getEyePosition(), blockReach)) {
            PlayerInteractionUtil.startDestroyBlock(blockHit);
        }
    }

    private boolean verifyPreconditionsAndEquipDetector() {
        if (MetalDetectorSolver.INSTANCE.isMetalDetector()) {
            nextTimeoutTimer.reset();
        } else if (CooldownTimer.hasElapsedWithDefaults(nextTimeoutTimer, false, 1, null)) {
            return failWithReason("Left the Mines of Divan");
        }
        if (stashingTools == DetectorPhase.STASH) {
            cooldownTimer.reset();
        }
        if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            return failWithReason("No chest claimed in " + KotlinStdlib.durationInWholeSeconds(TIMEOUT_DURATION) + "s");
        }
        if (!PathfindingMapCache.INSTANCE.isActive()) {
            return false;
        }
        if (!isHoldingDetectorSlot() || !Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mines of Divan")) {
            pendingTimeoutTimer.reset();
        }
        MetalDetectorSample latestReading = MetalDetectorSolver.INSTANCE.getDetectorReading();
        if (latestReading != null && latestReading != detectorReading) {
            detectorReading = latestReading;
            pendingTimeoutTimer.reset();
            counter = 0;
        }
        return ensureDetectorEquippedInHotbar();
    }

    private boolean ensureDetectorEquippedInHotbar() {
        Integer detectorSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "DWARVEN_METAL_DETECTOR" });
        if (detectorSlot == null) {
            return failWithReason("Metal Detector is no longer in the hotbar");
        }
        boolean needsSlotPush = detectorSlot != selectedIndex
            || !HotbarSlotStack.INSTANCE.isText("metal-detector-macro")
            || (!isCurrentlyMovingOrWarping() && !HotbarSlotStack.INSTANCE.isTextPrimary("metal-detector-macro"));
        if (needsSlotPush) {
            selectedIndex = detectorSlot;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, detectorSlot, "metal-detector-macro", null, 4, null);
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private void completeChestClaim(String lootDescription) {
        label = null;
        if (settings != null && settings.getOnClaimCallback() != null) {
            double secondsTaken = (double) KotlinStdlib.durationInWholeMillis(cooldownTimer.getElapsedDuration()) / 1000.0;
            ((Function2<Object, Object, Object>) settings.getOnClaimCallback()).invoke(lootDescription, secondsTaken);
        }
        DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorSafe();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        activeCounter = 0;
        cooldownTimer.reset();
        cachedTimeoutTimer.reset();
        transitionPhase(DetectorPhase.CLAIMED);
    }

    @SuppressWarnings("unchecked")
    boolean failWithReason(String reason) {
        Function1<Object, Object> failCb = settings != null
            ? (Function1<Object, Object>) settings.getFailCallback()
            : null;
        stopTask();
        if (failCb != null) {
            failCb.invoke(reason);
        }
        return false;
    }

    void retryTravelAfterFailedClaims() {
        RotationController.INSTANCE.stopIfRunning();
        releaseRotationHandle();
        DivanTreasureNavigator.INSTANCE.updateTreasureNavigator();
        transitionPhase(DetectorPhase.TRAVEL);
    }

    void transitionPhase(DetectorPhase nextPhase) {
        if (nextPhase == DetectorPhase.SCAN && stashingTools != DetectorPhase.SCAN) {
            pendingTimeoutTimer.reset();
        }
        if (nextPhase == DetectorPhase.CLAIM && stashingTools != DetectorPhase.CLAIM) {
            primaryTimeoutTimer.reset();
        }
        stashingTools = nextPhase;
        activeTimeoutTimer.reset();
    }

    void releaseRotationHandle() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    BlockPos resolveEstimatedChestPos() {
        MetalDetectorSolver.TriangulationEstimate estimate = MetalDetectorSolver.INSTANCE.getTriangulationEstimate();
        return estimate.isTriangulationEstimate() ? estimate.getTargetPos() : null;
    }

    boolean isCurrentlyMovingOrWarping() {
        return PathfindingEngine.INSTANCE.hasPathfindingEngine() || EtherwarpExecutorTask.INSTANCE.isRunning();
    }

    boolean isHoldingDetectorSlot() {
        return selectedIndex >= 0
            && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == selectedIndex
            && !HotbarSwapManager.INSTANCE.isState();
    }

    public record Settings(
        MacroTravelSettings travel,
        double rotationSpeed,
        List<?> stash,
        Function2<?, ?, ?> onClaimCallback,
        Function1<?, ?> failCallback
    ) {

        public static final int COUNTER = MacroTravelSettings.COUNT;

        public Settings(
            MacroTravelSettings travel,
            double rotationSpeed,
            List<?> stash,
            Function2<?, ?, ?> onClaimCallback,
            Function1<?, ?> failCallback,
            int defaultsMask,
            DefaultConstructorMarker defaultMarker
        ) {
            if ((defaultsMask & 4) != 0) {
                stash = CollectionsKt.emptyList();
            }
            if ((defaultsMask & 8) != 0) {
                onClaimCallback = (Function2<Object, Object, Unit>) (loot, seconds) ->
                    handleText((String) loot, KotlinReflectBridge.unboxDouble(seconds));
            }
            this(travel, rotationSpeed, stash, onClaimCallback, failCallback);
        }

        public Settings(MacroTravelSettings travel, double rotationSpeed, Function1<?, ?> failCallback) {
            this(travel, rotationSpeed, null, null, failCallback, 12, null);
        }

        public static Unit handleText(String loot, double seconds) {
            return Unit.INSTANCE;
        }

        public MacroTravelSettings getTravel() {
            return this.travel;
        }

        public double getRotationSpeed() {
            return this.rotationSpeed;
        }

        public List<?> getStash() {
            return this.stash;
        }

        public Function2<?, ?, ?> getOnClaimCallback() {
            return this.onClaimCallback;
        }

        public Function1<?, ?> getFailCallback() {
            return this.failCallback;
        }
    }

    public enum DetectorPhase {
        SCAN,
        TRAVEL,
        CLAIM,
        CLAIMED,
        STASH;

        public static final EnumEntries<DetectorPhase> ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
