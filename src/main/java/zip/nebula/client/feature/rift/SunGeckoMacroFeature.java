package zip.nebula.client.feature.rift;

import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.sungecko.SunGeckoCombatController;
import zip.nebula.client.feature.rift.sungecko.SunGeckoHelperFeature;
import zip.nebula.client.feature.rift.sungecko.SunGeckoOruoController;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class SunGeckoMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final SunGeckoMacroFeature INSTANCE = new SunGeckoMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(SunGeckoMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(SunGeckoMacroFeature.class, "useHolyIce", "getUseHolyIce()Z", 0),
        new PropertyReference1Impl(SunGeckoMacroFeature.class, "minRiftTime", "getMinRiftTime()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(SunGeckoMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );

    public static final KeybindSetting toggleSunGeckoMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Sun Gecko Macro", null,
        (Function1) boolVal -> SunGeckoMacroFeature.handleGeckoMacroNow(((Boolean) boolVal).booleanValue()),
        null, null, 52, null
    );

    public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null
    );

    public static final ToggleSetting useHolyIceSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Use Holy Ice",
        "Swaps to Holy Ice for its ability when a hazard or trap can't be avoided, then back to the item you started the macro with.",
        null, null, 24, null
    );

    public static final SliderSetting minRiftTimeSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 300, "Minimum Rift Time",
        "Rift Time needed to start a fight. Below it the macro leaves the Rift and comes back with a full timer.",
        120, 900, 0, DurationUnit.SECONDS, null, null, 416, null
    );

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Stats HUD", null, null, null, 28, null
    );

    public static final List SUN_GECKO_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Sun Gecko Stats", null, (Function0) SunGeckoMacroFeature::shouldGeckoMacro,
            null, SunGeckoHelperFeature.SunGeckoHudSingletons.INSTANCE.getComposableContent(), 10, null
        )
    );

    public static final MacroStatsTracker.NamedEntry killsStat = INSTANCE.getSessionStats().getText("Kills");
    public static final MacroStatsTracker.NamedEntry failsStat = INSTANCE.getSessionStats().getText("Fails");
    public static final MacroStatsTracker.NamedEntry essenceStat = INSTANCE.getSessionStats().getText("Essence");
    public static final MacroStatsTracker.NamedEntry killTimeStat = INSTANCE.getSessionStats().getText("Kill Time");

    public static final AreaRequirement theMountaintop = new AreaRequirement(
        "The Mountaintop", (Function0) () -> SunGeckoMacroFeature.canSunGeckoMacroFeatureNow(INSTANCE)
    );

    public static final MacroTravelTask areaReturnHandler = new SunGeckoMacroFeature.VillagePlazaTravelHandler();

    public static int counter;
    public static final Set TRACKED_SET;
    public static final Set ACTIVE_TRACKED_SET;
    public static final Vec3 TARGET_POSITION = new Vec3(38.5, 89.0, 18.5);
    public static final Vec3 ACTIVE_TARGET_POSITION = new Vec3(38.5, 89.0, 16.5);
    public static final Regex DURATION_SECONDS_REGEX = new Regex("Motes: ([\\d,]+)");
    public static final Regex ACTIVE_DURATION_SECONDS_REGEX = new Regex("\\+(\\d+) Sun Gecko Essence");
    public static final List ITEMS;
    public static final List ACTIVE_ITEMS;
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        null
    );

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(1500, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(500, DurationUnit.MILLISECONDS),
        null
    );

    public static final CooldownTimer cooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);
    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));

    public static int activeCounter;
    public static Instant lastTriggeredAt;
    public static boolean active;
    public static int currentCounter;
    public static Vec3 targetPosition;
    public static double threshold;
    public static int primaryCounter;
    public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    public static boolean currentActive;
    public static boolean primaryActive;
    public static SunGeckoMacroFeature.KillTimestampEntry killTimestampEntry;
    public static final ArrayDeque queue = new ArrayDeque();

    static {
        TRACKED_SET = SetsKt.setOf(new RiftZone[] {
            RiftZone.Mountaintop, RiftZone.Otherside, RiftZone.Continuum, RiftZone.TimeChamber
        });
        ACTIVE_TRACKED_SET = SetsKt.setOf(new SunGeckoHelperFeature.GeckoModifier[] {
            SunGeckoHelperFeature.GeckoModifier.REVIVAL, SunGeckoHelperFeature.GeckoModifier.BRAND_NEW_DANCE
        });
        ITEMS = CollectionsKt.listOf(new Double[] { 1.5, 2.2 });
        ACTIVE_ITEMS = CollectionsKt.listOf(new Double[] { 0.5, 0.8, 0.2 });
        threshold = ((Number) CollectionsKt.first(ACTIVE_ITEMS)).doubleValue();
    }

    public SunGeckoMacroFeature() {
        super("Sun Gecko Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public static final boolean shouldGeckoMacro() {
        return INSTANCE.getShowHud();
    }

    public static final boolean canSunGeckoMacroFeature(SunGeckoMacroFeature sunGeckoMacroFeature) {
        return sunGeckoMacroFeature.isGeckoMacroNow();
    }

    public static final boolean canSunGeckoMacroFeatureNow(SunGeckoMacroFeature sunGeckoMacroFeature) {
        return sunGeckoMacroFeature.matchesGeckoMacro();
    }

    public static final Unit handleGeckoMacroNow(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Vec3 getACTIVE_TARGET_POSITION() {
        return ACTIVE_TARGET_POSITION;
    }

    public final MacroStatsTracker.NamedEntry getEssenceStat() {
        return essenceStat;
    }

    public final MacroStatsTracker.NamedEntry getFailsStat() {
        return failsStat;
    }

    public final MacroStatsTracker.NamedEntry getKillsStat() {
        return killsStat;
    }

    public final String getText() {
        return killsStat.getDistance() > 0.0 ? (int) (killTimeStat.getDistance() / killsStat.getDistance()) + "s" : "-";
    }

    public final AimSettings getRotationOptions() {
        return new AimSettings(this.getRotationSpeed().doubleValue());
    }

    public final int getCounter() {
        return counter;
    }

    public final boolean getUseHolyIce() {
        return (Boolean) useHolyIceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final String getLeavingThe() {
        if (this.isGeckoMacro()) {
            return "Leaving the Rift";
        }
        if (this.isTravelling()) {
            return "Travelling";
        }
        if (SunGeckoHelperFeature.INSTANCE.isGeckoMacro()) {
            return SunGeckoHelperFeature.INSTANCE.isActive() ? "Leaving the chamber" : "Fighting";
        }
        return lastTriggeredAt != null ? "Entering" : "At Oruo";
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleSunGeckoMacroSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return SUN_GECKO_STATS;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return theMountaintop;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return areaReturnHandler;
    }

    @Override
    public boolean shouldReturnBack() {
        return !SunGeckoHelperFeature.INSTANCE.isGeckoMacro();
    }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        counter = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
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
    public boolean onDeath() {
        SunGeckoOruoController.recordFightOutcome(false);
        return true;
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        primaryCounter = 0;
        activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        currentActive = false;
        killTimestampEntry = null;
        activeCounter = 0;
    }

    @Override
    public void clearRuntimeState() {
        SunGeckoCombatController.INSTANCE.updateGeckoCombatSafe();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        lastTriggeredAt = null;
        active = false;
        currentCounter = 0;
        targetPosition = null;
        primaryActive = false;
    }

    @Subscribe(priority = 169)
    public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (activeCounter > 0) {
            warpOutFailsafeEvent.cancel();
        }
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.shouldGeckoMacroNow()) {
            SunGeckoCombatController.INSTANCE.updateGeckoCombatNow();
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (primaryActive && !this.shouldGeckoMacroNow()) {
            this.onCombatFinished();
        }
        primaryActive = this.shouldGeckoMacroNow();
        boolean inTargetArea = SunGeckoHelperFeature.INSTANCE.isGeckoMacro() || this.matchesGeckoMacro();
        if (inTargetArea) {
            currentTimeoutTimer.reset();
        }
        if (SunGeckoOruoController.hasUnsupportedModifiers()) {
            this.failWithError("Revival and Brand New Dance aren't supported yet, turn them off in Oruo's Time Chamber Modifiers menu.");
        } else if (this.isGeckoMacro()) {
            SunGeckoOruoController.tickWarpOutAttempt(this);
        } else if (this.shouldGeckoMacroNow()) {
            SunGeckoCombatController.INSTANCE.updateGeckoCombat();
        } else if (inTargetArea) {
            SunGeckoOruoController.tickOruoInteraction(this);
        } else if (SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().length() > 0 && CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null)) {
            this.returnOrStop("Not at the Mountaintop.");
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        SunGeckoOruoController.handleChatReceive(this, receive);
    }

    public final boolean isEntryPending() {
        if (lastTriggeredAt == null) {
            return false;
        }
        return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), TIMEOUT_DURATION) < 0;
    }

    public final int computeRequiredRiftTime() {
        int configuredMin = this.getMinRiftTime().intValue();
        Integer maxRecentCost = (Integer) CollectionsKt.maxOrNull((Iterable<Comparable>) queue);
        int dynamicMin = (int) ((double) (maxRecentCost != null ? maxRecentCost : 0) * 1.3);
        return Math.max(configuredMin, Math.max(dynamicMin, 150));
    }

    public final void handleLowRiftTime() {
        if (currentActive) {
            this.failWithError("Rift Time is too low to fight the Sun Gecko even after refilling it.");
        } else {
            currentActive = true;
            SunGeckoOruoController.leaveRiftWithMessage(this, "Rift Time is low, leaving the Rift to refill it.");
        }
    }

    public final void failWithError(String reason) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), reason);
        DesktopNotificationService.INSTANCE.processText(this.getMacroName(), reason);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getMinRiftTime() {
        return (Number) minRiftTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private Number getRotationSpeed() {
        return (Number) rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void onCombatFinished() {
        SunGeckoCombatController.INSTANCE.updateGeckoCombatSafe();
        if (SunGeckoHelperFeature.INSTANCE.isActive()) {
            SunGeckoOruoController.recordFightOutcome(true);
        }
    }

    private boolean isGeckoMacro() {
        return activeCounter > 0 && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
    }

    private boolean shouldGeckoMacroNow() {
        return SunGeckoHelperFeature.INSTANCE.isGeckoMacro() && !SunGeckoHelperFeature.INSTANCE.isActive();
    }

    private boolean isGeckoMacroNow() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
            && RiftModule.INSTANCE.getRiftZone() == RiftZone.VillagePlaza;
    }

    private boolean matchesGeckoMacro() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
            && TRACKED_SET.contains(RiftModule.INSTANCE.getRiftZone());
    }

    public static final class ArmorStandFilter implements Function1 {
        public final Vec3 targetPosition;
        public final double threshold;

        public ArmorStandFilter(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class ActiveArmorStandFilter implements Function1 {
        public static final SunGeckoMacroFeature.ActiveArmorStandFilter INSTANCE = new SunGeckoMacroFeature.ActiveArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class ConditionPredicate implements Function1 {
        public final Vec3 targetPosition;
        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class KillTimestampEntry {
        public final Instant lastTriggeredAt;
        public final int counter;

        public KillTimestampEntry(Instant lastTriggeredAt, int counter) {
            this.lastTriggeredAt = lastTriggeredAt;
            this.counter = counter;
        }

        public final Instant getLastTriggeredAt() {
            return this.lastTriggeredAt;
        }

        public final int getCounter() {
            return this.counter;
        }
    }

    public static final class PlayerFilter implements Function1 {
        public static final SunGeckoMacroFeature.PlayerFilter INSTANCE = new SunGeckoMacroFeature.PlayerFilter();

        public final Boolean canPlayerFilter(Object obj) {
            return obj instanceof Player;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canPlayerFilter(obj);
        }
    }

    public static final class VillagePlazaTravelHandler implements MacroTravelTask {
        public final RiftReturnAction theVillagePlaza = new RiftReturnAction(
            RiftWarpDestination.THE_BANKSTER, "the Village Plaza",
            (Function0) SunGeckoMacroFeature.VillagePlazaTravelHandler::shouldPlazaTravel
        );

        public static final boolean shouldPlazaTravel() {
            return SunGeckoMacroFeature.canSunGeckoMacroFeatureNow(SunGeckoMacroFeature.INSTANCE)
                || SunGeckoMacroFeature.canSunGeckoMacroFeature(SunGeckoMacroFeature.INSTANCE);
        }

        public static final Unit handleVillagePlazaTravelHandler(
            SunGeckoMacroFeature.VillagePlazaTravelHandler handler, Function0 action, Function1 callback
        ) {
            handler.dispatchActionCallbackNow(action, callback);
            return Unit.INSTANCE;
        }

        public static final void dispatchActionCallback(Function0 action, Function1 callback) {
            if (SunGeckoMacroFeature.canSunGeckoMacroFeatureNow(SunGeckoMacroFeature.INSTANCE)) {
                action.invoke();
            } else {
                callback.invoke("The walk up from the Village Plaza ended outside The Mountaintop.");
            }
        }

        public static final Unit dispatchHandlerCallback(Function1 callback, String reason) {
            callback.invoke("Couldn't walk from the Village Plaza to Oruo: " + reason);
            return Unit.INSTANCE;
        }

        @Override
        public void start(Function0 action, Function1 callback) {
            this.theVillagePlaza.start(
                (Function0) () -> SunGeckoMacroFeature.VillagePlazaTravelHandler.handleVillagePlazaTravelHandler(this, action, callback),
                callback
            );
        }

        @Override
        public void cancel() {
            this.theVillagePlaza.cancel();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }

        private void dispatchActionCallbackNow(Function0 action, Function1 callback) {
            if (SunGeckoMacroFeature.canSunGeckoMacroFeatureNow(SunGeckoMacroFeature.INSTANCE)) {
                action.invoke();
                return;
            }
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(SunGeckoMacroFeature.getACTIVE_TARGET_POSITION());
            WalkSettings walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null);
            Runnable task = () -> SunGeckoMacroFeature.VillagePlazaTravelHandler.dispatchActionCallback(action, callback);
            Function1 errorHandler = str -> SunGeckoMacroFeature.VillagePlazaTravelHandler.dispatchHandlerCallback(callback, (String) str);
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE, spatialTarget, null,
                new PathfindingEngine.Settings(task, errorHandler, walkSettings), null, 10, null
            );
        }
    }
}
