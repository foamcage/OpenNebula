package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlin.time.TimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.bacte.BacteArenaOrbitController;
import zip.nebula.client.feature.rift.bacte.BacteArenaOverlayFeature;
import zip.nebula.client.feature.rift.bacte.BacteFightTracker;
import zip.nebula.client.feature.rift.bacte.BacteGlobowlStriker;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteMacroHudOverlay;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterEvader;
import zip.nebula.client.feature.rift.bacte.BacteTelegraphTracker;
import zip.nebula.client.feature.rift.bacte.BacteTickClock;
import zip.nebula.client.feature.rift.bacte.BacteTuningConfig;
import zip.nebula.client.feature.rift.bacte.model.BacteCombatCoordinator;
import zip.nebula.client.feature.rift.bacte.model.BacteLeechAndStateHelper;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BacteMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final BacteMacroFeature INSTANCE = new BacteMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(BacteMacroFeature.class, "respawnWait", "getRespawnWait()I", 0),
        new PropertyReference1Impl(BacteMacroFeature.class, "minRiftTime", "getMinRiftTime()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BacteMacroFeature.class, "useLeech", "getUseLeech()Z", 0),
        new PropertyReference1Impl(BacteMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BacteMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(BacteMacroFeature.class, "captureToDebugLog", "getCaptureToDebugLog()Z", 0),
        new PropertyReference1Impl(BacteMacroFeature.class, "resetLearned", "getResetLearned()Lkotlin/jvm/functions/Function0;", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final Role role = Role.NoPermDev;
    public static final KeybindSetting toggleBacteMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Bacte Macro", null,
        (Function1) boolVal -> toggleMacro((Boolean) boolVal), null, null, 52, null
    );
    public static final DropdownSetting respawnWaitDelegate;
    public static final SliderSetting minRiftTimeSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 900, "Minimum Rift Time",
        "Rift Time needed to start a fight. Below it the macro leaves the Rift and comes back with a full timer.",
        300, 3600, 0, DurationUnit.SECONDS, null, null, 416, null
    );
    public static final ToggleSetting useLeechSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Use Aspect of the Leech",
        "Casts the Aspect of the Leech in the hotbar across a Slimecopter blade no hop clears, and past Globowls crowding the way to a strike.",
        null, null, 24, null
    );
    public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null
    );
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Stats HUD", null, null, null, 28, null
    );
    public static final ToggleSetting captureToDebugLogSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Capture to Debug Log",
        "While the macro runs, sends everything around the arena to the debug log as Bacte Capture lines, about 4 MB a minute.",
        (Function0) () -> !NebulaClient.INSTANCE.isDevUser(), null, 16, null
    );
    public static final ActionSetting resetLearnedValuesSetting = FeatureBase.buttonSettingWithDefaults(
        INSTANCE, (Function0) BacteMacroFeature::resetTuningValues, "Reset Learned Values",
        "Puts the margins the macro learned from its fights (dodges, strikes, the push) back to their defaults.",
        (Function0) BacteMacroFeature::resetState, null, null, 48, null
    );
    public static final List BACTE_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Bacte Stats", null, (Function0) INSTANCE::getShowHud,
            null, BacteMacroFeature.BacteHudSingletons.INSTANCE.getComposableContent(), 10, null
        )
    );
    public static final MacroStatsTracker.NamedEntry killsStat = INSTANCE.getSessionStats().getText("Kills");
    public static final MacroStatsTracker.NamedEntry fragmentsStat = INSTANCE.getSessionStats().getText("Fragments");
    public static final MacroStatsTracker.NamedEntry failsStat = INSTANCE.getSessionStats().getText("Fails");
    public static final MacroStatsTracker.NamedEntry killTimeStat = INSTANCE.getSessionStats().getText("Kill Time");
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
    public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
    public static final Regex NUMERIC_REGEX = new Regex("^\\+(\\d+)x Bacte Fragment");
    public static final Regex DURATION_SECONDS_REGEX = new Regex("^Slime removed \\d+s\\S* from you using (Slimecopter|Spike|Slice)!$");
    public static final List ITEMS;
    public static final AreaRequirement theColosseum = new AreaRequirement(
        "the Colosseum", (Function0) BacteArenaOverlayFeature.INSTANCE::isShowOverlay
    );
    public static final MacroTravelTask areaReturnHandler = new BacteMacroFeature.ColosseumReturnHandler();
    public static final List ACTIVE_ITEMS;
    public static int counter;
    public static boolean active;
    public static String starting = "Starting";
    public static final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(
            2.2, (Function0) () -> false, (Function0) () -> false, (Function1) entity -> entity instanceof Slime
        )
    );
    public static final CooldownTimer cooldownTimer = new CooldownTimer(ACTIVE_TIMEOUT_DURATION);
    public static final CooldownTimer activeCooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);
    public static final CooldownTimer currentCooldownTimer = new CooldownTimer(PRIMARY_TIMEOUT_DURATION);
    public static Integer count;
    public static double threshold = Double.MAX_VALUE;
    public static long lastTimestamp;
    public static long activeLastTimestamp = -1000L;
    public static Long timestamp;
    public static double activeThreshold = Double.MAX_VALUE;
    public static long currentLastTimestamp;
    public static Long activeTimestamp;
    public static long primaryLastTimestamp = -1000L;
    public static long secondaryLastTimestamp = -1000L;
    public static long cachedLastTimestamp = -1000L;
    public static int activeCounter;
    public static boolean currentActive;
    public static TimeMark lastMarkedAt;
    public static Instant lastTriggeredAt;
    public static int currentCounter;
    public static final ArrayDeque queue = new ArrayDeque();
    public static boolean primaryActive;
    public static boolean secondaryActive;
    public static Long currentTimestamp;
    public static long nextLastTimestamp = -1000L;
    public static boolean cachedActive;
    public static Slime slime;
    public static LivingEntity livingEntity;
    public static Slime activeSlime;
    public static Vec3 targetPosition;
    public static List items = CollectionsKt.emptyList();
    public static RotationHandle rotationHandle;
    public static long pendingLastTimestamp = -100L;
    public static boolean nextActive;
    public static Vec3 activeTargetPosition;
    public static long targetLastTimestamp;
    public static long latestLastTimestamp = -100L;
    public static boolean pendingActive;
    public static Long primaryTimestamp;
    public static Long secondaryTimestamp;
    public static boolean targetActive;
    public static Long cachedTimestamp;
    public static boolean latestActive;
    public static boolean previousActive;
    public static Long nextTimestamp;
    public static Long pendingTimestamp;
    public static boolean initialActive;
    public static final HashMap cacheMap = new HashMap();
    public static Vec3 currentTargetPosition;
    public static long previousLastTimestamp = -1000L;
    public static final BacteMacroFeature.AimProfile aimProfile = new BacteMacroFeature.AimProfile(1.0);
    public static final BacteMacroFeature.AimProfile activeAimProfile = new BacteMacroFeature.AimProfile(2.0);

    static {
        respawnWaitDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Respawn Wait",
            "What to do while B respawns after a kill (about 3 minutes): wait in the arena, or swap to another lobby, where B may be ready sooner.",
            new String[] { "Wait in the arena", "Swap lobby" }, null, null, 48, null
        );
        ITEMS = CollectionsKt.listOf(new Pair[] {
            TuplesKt.to(1, 0), TuplesKt.to(1, 1), TuplesKt.to(0, 1), TuplesKt.to(-1, 1),
            TuplesKt.to(-1, 0), TuplesKt.to(-1, -1), TuplesKt.to(0, -1), TuplesKt.to(1, -1)
        });
        Collection baseSubscribers = INSTANCE.getBaseEventSubscribers();
        ACTIVE_ITEMS = CollectionsKt.plus(baseSubscribers, CollectionsKt.listOf(new Object[] {
            BacteTickClock.INSTANCE, BacteFootworkDriver.INSTANCE, BacteMacroFeature.ColosseumEntryGuard.INSTANCE
        }));
    }

    public BacteMacroFeature() {
        super("Bacte Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    private static Unit toggleMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private static Unit resetTuningValues() {
        BacteTuningConfig.INSTANCE.processTargetPrimary();
        return Unit.INSTANCE;
    }

    public static final Boolean dispatchComposeContent(Function2 block, Object left, Object right) {
        return (Boolean) block.invoke(left, right);
    }

    public static final boolean isActive() {
        return active;
    }

    public static final String resetState() {
        return "Reset";
    }

    public static final Boolean canTimestamp(Long key, Boolean value) {
        return false;
    }

    public boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public boolean getUseLeech() {
        return (Boolean) useLeechSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public Number getRotationSpeed() {
        return (Number) rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public Number getMinRiftTime() {
        return (Number) minRiftTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public int getRespawnWait() {
        return ((Number) respawnWaitDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    public final MacroStatsTracker.NamedEntry getKillsStat() {
        return killsStat;
    }

    public final MacroStatsTracker.NamedEntry getFragmentsStat() {
        return fragmentsStat;
    }

    public final MacroStatsTracker.NamedEntry getFailsStat() {
        return failsStat;
    }

    public final int getBacteMacro() {
        LocalPlayer player = this.isBacteMacro() ? MinecraftAccessor.getPlayer() : null;
        return player != null ? player.experienceLevel : 0;
    }

    public final Long getBacteMacroNow() {
        Long respawnTicks = BacteFightTracker.INSTANCE.getRespawnTicksRemaining(BacteArenaOverlayFeature.INSTANCE.getLastTimestamp());
        return respawnTicks != null ? RangesKt.coerceAtLeast(respawnTicks.longValue(), 0L) / 20L : null;
    }

    public final String getLeavingThe() {
        return BacteLeechAndStateHelper.resolveMacroStatusText(this);
    }

    @Override
    public List getEventSubscribers() {
        return ACTIVE_ITEMS;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return areaReturnHandler;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return theColosseum;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleBacteMacroSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public List getFeatureSettings() {
        return BACTE_STATS;
    }

    @Override
    public boolean shouldReturnBack() {
        return BacteFightTracker.INSTANCE.getFightState() != BacteFightTracker.FightState.FIGHTING;
    }

    @Override
    public void onReturned() {
        lastMarkedAt = null;
    }

    @Override
    public boolean onEnable() {
        return BacteLeechAndStateHelper.handleEnable(this);
    }

    @Override
    public void onDisable() {
        active = false;
        this.resetTransientState();
    }

    @Override
    public boolean onDeath() {
        BacteLeechAndStateHelper.recordFightOutcome(this, false);
        this.clearRuntimeState();
        return true;
    }

    @Override
    public boolean onFailsafeResume() {
        this.clearRuntimeState();
        activeCounter = 0;
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public void onFullPause() {
        BacteLeechAndStateHelper.handleFullPause();
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        activeCounter = 0;
        currentActive = false;
        lastTriggeredAt = null;
        primaryActive = false;
        secondaryActive = false;
        lastMarkedAt = null;
    }

    @Override
    public void clearRuntimeState() {
        BacteLeechAndStateHelper.clearRuntimeState(this);
    }

    @Subscribe
    public final void onFailsafeTriggerEvent(FailsafeTriggerEvent event) {
        BacteLeechAndStateHelper.onFailsafeTrigger(event);
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        BacteLeechAndStateHelper.handlePreKeybinds(this);
    }

    @Subscribe(priority = 100)
    public final void onStart(ClientTickEvent.Start start) {
        BacteMacroTasks.onStart(this, start);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        BacteSlimecopterEvader.INSTANCE.setRenderDEvent(render3DEvent);
        if (BacteHazardEvaluator.INSTANCE.isFeedingMode() && targetPosition != null) {
            BacteGlobowlStriker.INSTANCE.handleRenderDEvent(render3DEvent, targetPosition, items);
        }
    }

    @Subscribe
    public final void onPreAlt(PacketProcessEvent.Pre pre) {
        BacteLeechAndStateHelper.onEntityMotionPacket(pre);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        BacteMacroTasks.onReceive(this, receive);
    }

    public void updateWalkingInto() {
        BacteLeechAndStateHelper.walkIntoArena(this);
    }

    public boolean isSafeSliceSector(
        BacteTelegraphTracker.SafeSliceSector sector, Vec3 safePos, double dist, boolean urgent, long tick
    ) {
        return BacteMacroTasks.isSafeSliceSector(this, sector, safePos, dist, urgent, tick);
    }

    public boolean isLivingEntity(LivingEntity entity) {
        boolean isBoss = entity == BacteFightTracker.INSTANCE.getBossEntity();
        if (isBoss && BacteArenaOverlayFeature.INSTANCE.getLastTimestamp() < nextLastTimestamp) {
            return false;
        }
        return BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(entity.getX(), entity.getZ()) <= (isBoss ? 26.3 : 22.3);
    }

    public Slime resolveSlime(LivingEntity target) {
        return BacteMacroTasks.resolveSlime(this, target);
    }

    public void updateBacteMacroNow() {
        BacteLeechAndStateHelper.handleBacteDown(this);
    }

    public void handleText(String message) {
        BacteLeechAndStateHelper.handleLeaveRiftText(this, message);
    }

    public void handleBacteMacro(long tick) {
        BacteLeechAndStateHelper.handleRespawnOrLootPhase(this, tick);
    }

    public void handleBacteMacroNow(long tick) {
        BacteCombatCoordinator.handleBacteBossPhase(this, tick);
    }

    public boolean isBacteMacro() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
    }

    public void handleLivingEntity(LivingEntity target, String statusText) {
        BacteCombatCoordinator.engageLivingEntity(this, target, statusText);
    }

    public void updateBacteMacroSafe() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    public String formatText(double val) {
        return String.format("%.2f", val);
    }

    public LivingEntity resolveLivingEntity() {
        return BacteCombatCoordinator.findNearestValidBlobbercyst(this);
    }

    public void handleBacteMacroSafe(long tick) {
        BacteLeechAndStateHelper.resetFeedingAndStriker();
        BacteCombatCoordinator.applyMoveCandidate(this, BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidate(tick), true);
    }

    public void updateBacteMacroFast() {
        slime = null;
        livingEntity = null;
        BacteArenaOrbitController.INSTANCE.setTargetPosition(null);
        this.updateBacteMacroSafe();
    }

    public boolean shouldBacteMacroDirect() {
        int riftTime = this.getBacteMacro();
        if (riftTime <= 0) {
            return false;
        }
        boolean midFight = BacteFightTracker.INSTANCE.getFightState() == BacteFightTracker.FightState.FIGHTING && primaryActive;
        return midFight ? riftTime < 120 : riftTime < BacteLeechAndStateHelper.computeRequiredRiftTime(this);
    }

    public void updateBacteMacroActive() {
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, counter, "bacte-macro", null, 4, null);
    }

    public boolean shouldBacteMacroCached() {
        return BacteLeechAndStateHelper.isOutsideArenaWalkInThreshold();
    }

    public void handleWaiting(long tick) {
        BacteLeechAndStateHelper.handleWaitingOrbit(this, tick);
    }

    public void updateBacteMacroFallback() {
        BacteLeechAndStateHelper.tryEmergencyBladeLeech(this);
    }

    public void updateBacteMacroInternal() {
        BacteLeechAndStateHelper.markFightStarted(this);
    }

    public void updateBacteMacroLocal() {
        BacteHazardEvaluator.INSTANCE.setFeedingMode(false);
        cachedActive = false;
        BacteGlobowlStriker.INSTANCE.updateGlobowlStrikerNow();
        BacteCombatCoordinator.stopIgnoredCombatTarget();
    }

    public void handleBacteMacroDirect(long tick) {
        BacteMacroTasks.handleBacteMacroDirect(this, tick);
    }

    public void handleBacteMacroFast(long tick) {
        BacteLeechAndStateHelper.handleFeedingPhase(this, tick);
    }

    public void handleBacteMacroCached(long tick) {
        BacteLeechAndStateHelper.handleKillZoneWarning(this, tick);
    }

    public boolean canItems(List targets, long tick) {
        return BacteCombatCoordinator.tryStrikeGlobowlTargets(this, targets, tick);
    }

    public void handleTextSafe(String reason) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), reason);
        DesktopNotificationService.INSTANCE.processText(this.getMacroName(), reason);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    public void updateBacteMacroHelper() {
        BacteLeechAndStateHelper.tickReturnToColosseumDelay(this);
    }

    public void updateBacteMacroPass() {
        if (currentActive) {
            this.handleTextSafe("Rift Time is still too low after refilling it.");
        } else {
            currentActive = true;
            this.handleText("Rift Time is low, leaving the Rift to refill it.");
        }
    }

    public void handleTextDirect(String message) {
        long tick = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (tick - cachedLastTimestamp >= 40L) {
            cachedLastTimestamp = tick;
            NebulaChatLogger.logText(this.getMacroName(), message);
        }
    }

    public boolean isItems(boolean hasActiveStriker, List targets, long tick) {
        return BacteCombatCoordinator.tryStepOffSpikeSquare(this, hasActiveStriker, targets, tick);
    }

    public boolean hasLivingEntity(LivingEntity entity) {
        BacteTelegraphTracker.SafeSliceSector sector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
        return sector == null || sector.canSliceSector(entity.getX(), entity.getZ(), -1.5);
    }

    public void updateBacteMacroDetail() {
        BacteLeechAndStateHelper.tickLeaveRiftRetry(this);
    }

    public boolean canBacteMacro(long tick, boolean allowDelayForStrike) {
        return BacteCombatCoordinator.tryMoveToSafeSliceSector(this, tick, allowDelayForStrike);
    }

    public boolean shouldBacteMacroInternal() {
        return activeCounter > 0 && this.isBacteMacro();
    }

    public void handleBacteMacroActive(long tick) {
        BacteMacroTasks.handleBacteMacroActive(this, tick);
    }

    public static final class AimProfile {
        public final double threshold;
        public AimSettings rotationOptions;

        public AimProfile(double threshold) {
            this.threshold = threshold;
        }

        public final AimSettings resolveRotationOptions(double baseMultiplier) {
            double modified = baseMultiplier * this.threshold;
            if (this.rotationOptions != null && this.rotationOptions.getDurationModifier() == modified) {
                return this.rotationOptions;
            }
            AimSettings created = new AimSettings(modified);
            this.rotationOptions = created;
            return created;
        }
    }

    public static final class ColosseumReturnHandler implements MacroTravelTask {
        public final RiftReturnAction theColosseum = new RiftReturnAction(
            RiftWarpDestination.THE_GOOEY, "the Colosseum",
            (Function0) BacteArenaOverlayFeature.INSTANCE::isShowOverlay
        );

        @Override
        public void start(Function0 action, Function1 callback) {
            this.theColosseum.start(action, callback);
        }

        @Override
        public void cancel() {
            this.theColosseum.cancel();
        }
    }

    public static final class ColosseumEntryGuard {
        public static final BacteMacroFeature.ColosseumEntryGuard INSTANCE = new BacteMacroFeature.ColosseumEntryGuard();

        @Subscribe
        public final void onReceive(ChatEvent.Receive receive) {
            BacteLeechAndStateHelper.handleColosseumEntryChat(receive);
        }
    }

    public static final class BacteHudSingletons {
        public static final BacteMacroFeature.BacteHudSingletons INSTANCE = new BacteMacroFeature.BacteHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1418277490,
            false,
            (Function2) (composer, number) -> BacteMacroFeature.BacteHudSingletons.renderBacteHud(
                (Composer) composer, ((Number) number).intValue()
            )
        );

        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderBacteHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                BacteMacroHudOverlay.renderBacteMacro(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
