package zip.nebula.client.feature.miningqol;

import com.mojang.blaze3d.platform.InputConstants;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.qol.misc.AutoJoinFeature;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class LobbySwapperFeature extends MacroBase implements FeatureBase {

    public static final LobbySwapperFeature INSTANCE = new LobbySwapperFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[] {
        new PropertyReference1Impl(LobbySwapperFeature.class, "dayThreshold", "getDayThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(LobbySwapperFeature.class, "extraDelay", "getExtraDelay()Ljava/lang/Number;", 0)
    };

    public static final boolean ACTIVE = false;

    public static final SettingCategory lobbySwapperCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        MiningQolModule.INSTANCE.getConfigManager(),
        "Lobby Swapper",
        null,
        2,
        null
    );

    public static final boolean CURRENT_ACTIVE = false;

    public static final KeybindSetting lobbySwapperKeybindSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputConstants.UNKNOWN,
        "Lobby Swapper Keybind",
        null,
        boolVal -> handleLobbySwapper((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final SliderSetting dayThresholdSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        5,
        "Max Lobby Day",
        "If the current Nucleus lobby's day counter is greater than this, swap to a fresher lobby.",
        0,
        20,
        0,
        null,
        null,
        null,
        448,
        null
    );

    public static final SliderSetting extraDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0.0,
        "Additional Delay (s)",
        "Extra wait between warp steps (zero is preferred)",
        0.0,
        5.0,
        1,
        null,
        null,
        null,
        448,
        null
    );

    public LobbySwapperFeature() {
        super("Lobby Swapper", MiningQolModule.INSTANCE, null, 0L, 12, null);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return lobbySwapperCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return lobbySwapperKeybindSetting;
    }

    @Override
    public boolean shouldAllowMovementKeys() {
        return ACTIVE;
    }

    @Override
    public boolean shouldReturnBack() {
        return CURRENT_ACTIVE;
    }

    private Number getDayThreshold() {
        return (Number) dayThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private Number getExtraDelay() {
        return (Number) extraDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final Unit handleLobbySwapper(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Override
    public boolean onEnable() {
        if (MinecraftAccessor.getPlayer() != null && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            startLobbySwapStep();
            return true;
        }
        NebulaChatLogger.processTextSecondary(getMacroName(), "You must be on Hypixel SkyBlock.");
        return false;
    }

    @Override
    public void onDisable() {
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String stripped = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (stripped.contains("You haven't unlocked this fast travel destination!")) {
            stopWithError("You haven't unlocked the Nucleus warp destination!");
        }
    }

    private void startLobbySwapStep() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            warpToPrivateIsland(() -> {
                warpToNucleus();
                return Unit.INSTANCE;
            });
            return;
        }
        warpToNucleus();
    }

    private void warpToPrivateIsland(Function0<Unit> onArrived) {
        executeWarpWithRetries("/is", SkyBlockProfileTracker.Stage.PRIVATE_ISLAND, "Failed to warp to private island!", onArrived, 1, false);
    }

    private void warpToNucleus() {
        executeWarpWithRetries(
            "/warp nucleus",
            SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS,
            "Failed to warp to nucleus!",
            () -> {
                evaluateNucleusLobbyDay();
                return Unit.INSTANCE;
            },
            1,
            false
        );
    }

    private void evaluateNucleusLobbyDay() {
        Long currentDay = readWorldDayCounter();
        if (currentDay == null) {
            stopWithError("Could not read world day counter.");
            return;
        }
        long maxDay = getDayThreshold().longValue();
        if (currentDay <= maxDay) {
            NebulaChatLogger.processTextAlternate(getMacroName(), "Found lobby on day " + currentDay + " (threshold " + maxDay + ").");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        NebulaChatLogger.processText(getMacroName(), "Lobby on day " + currentDay + " > " + maxDay + ", retrying.");
        warpToPrivateIsland(() -> {
            startLobbySwapStep();
            return Unit.INSTANCE;
        });
    }

    private static Long readWorldDayCounter() {
        ClientLevel level = MinecraftAccessor.getLevel();
        return level != null ? level.getOverworldClockTime() / 24000L : null;
    }

    private void executeWarpWithRetries(
        String command,
        SkyBlockProfileTracker.Stage expectedStage,
        String failureMessage,
        Function0<Unit> onArrived,
        int attempt,
        boolean rejoiningDone
    ) {
        NebulaChatLogger.valueWithDefaults(command, false, 2, null);
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            () -> isInTargetStage(expectedStage),
            DurationKt.toDuration(12, DurationUnit.SECONDS),
            () -> onWarpTimedOut(attempt, command, expectedStage, failureMessage, onArrived, rejoiningDone),
            () -> invokeAfterConfiguredDelay(onArrived)
        );
    }

    private Unit onWarpTimedOut(
        int attempt,
        String command,
        SkyBlockProfileTracker.Stage expectedStage,
        String failureMessage,
        Function0<Unit> onArrived,
        boolean rejoiningDone
    ) {
        if (attempt < 2) {
            NebulaChatLogger.processTextPrimary(getMacroName(), "Warp timed out, retrying...");
            executeWarpWithRetries(command, expectedStage, failureMessage, onArrived, attempt + 1, rejoiningDone);
            return Unit.INSTANCE;
        }
        if (!rejoiningDone) {
            rejoinSkyBlockViaMainLobby(() -> resumeAfterSkyBlockRejoin(expectedStage, onArrived, command, failureMessage));
            return Unit.INSTANCE;
        }
        stopWithError(failureMessage);
        return Unit.INSTANCE;
    }

    private Unit resumeAfterSkyBlockRejoin(
        SkyBlockProfileTracker.Stage expectedStage,
        Function0<Unit> onArrived,
        String command,
        String failureMessage
    ) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == expectedStage && SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
            onArrived.invoke();
        } else {
            executeWarpWithRetries(command, expectedStage, failureMessage, onArrived, 1, true);
        }
        return Unit.INSTANCE;
    }

    private void rejoinSkyBlockViaMainLobby(Function0<Unit> onRejoined) {
        NebulaChatLogger.processTextPrimary(getMacroName(), "Warp timed out twice, rejoining SkyBlock...");
        NebulaChatLogger.valueWithDefaults("/lobby", false, 2, null);
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            LobbySwapperFeature::isInHypixelLobby,
            DurationKt.toDuration(15, DurationUnit.SECONDS),
            () -> {
                stopWithError("Failed to reach the main lobby!");
                return Unit.INSTANCE;
            },
            () -> sendPlaySkyBlockAndWait(onRejoined)
        );
    }

    private Unit sendPlaySkyBlockAndWait(Function0<Unit> onRejoined) {
        if (!AutoJoinFeature.INSTANCE.getSkyblockEnabled() && MinecraftAccessor.getInstance().gui.screen() == null) {
            NebulaChatLogger.valueWithDefaults("/play skyblock", false, 2, null);
        }
        CooldownTimer retryPlayTimer = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            () -> pollSkyBlockRejoinReady(retryPlayTimer),
            DurationKt.toDuration(25, DurationUnit.SECONDS),
            () -> {
                stopWithError("Failed to rejoin SkyBlock!");
                return Unit.INSTANCE;
            },
            () -> invokeAfterConfiguredDelay(onRejoined)
        );
        return Unit.INSTANCE;
    }

    private static boolean pollSkyBlockRejoinReady(CooldownTimer retryPlayTimer) {
        SkyBlockProfileTracker tracker = SkyBlockProfileTracker.INSTANCE;
        if (!AutoJoinFeature.INSTANCE.getSkyblockEnabled()
            && !tracker.isSecondaryActive()
            && MinecraftAccessor.getInstance().gui.screen() == null
            && retryPlayTimer.hasElapsed(true)) {
            NebulaChatLogger.valueWithDefaults("/play skyblock", false, 2, null);
        }
        return tracker.isSecondaryActive() && tracker.isAltActive() && tracker.isFallbackActive();
    }

    private Unit invokeAfterConfiguredDelay(Function0<Unit> action) {
        long extraDelayDuration = DurationKt.toDuration(getExtraDelay().doubleValue(), DurationUnit.SECONDS);
        if (KotlinStdlib.durationCompare(extraDelayDuration, KotlinStdlib.durationZero()) <= 0) {
            action.invoke();
            return Unit.INSTANCE;
        }
        int delayTicks = RangesKt.coerceAtLeast((int) (KotlinStdlib.durationInWholeMillis(extraDelayDuration) / 50L), 1);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(delayTicks, action);
        return Unit.INSTANCE;
    }

    private static boolean isInTargetStage(SkyBlockProfileTracker.Stage stage) {
        SkyBlockProfileTracker tracker = SkyBlockProfileTracker.INSTANCE;
        return tracker.isSecondaryActive()
            && tracker.isAltActive()
            && tracker.getEntry() == stage
            && tracker.isFallbackActive();
    }

    private static boolean isInHypixelLobby() {
        SkyBlockProfileTracker tracker = SkyBlockProfileTracker.INSTANCE;
        return tracker.isActive() && !tracker.isSecondaryActive() && tracker.isAltActive();
    }

    private void stopWithError(String errorMessage) {
        NebulaChatLogger.processTextSecondary(getMacroName(), errorMessage);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }
}
