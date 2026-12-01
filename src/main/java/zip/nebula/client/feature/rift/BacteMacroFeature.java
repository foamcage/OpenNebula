package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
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
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.failsafes.detector.VelocityFailsafeFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.bacte.BacteArenaGeometry;
import zip.nebula.client.feature.rift.bacte.BacteArenaOrbitController;
import zip.nebula.client.feature.rift.bacte.BacteArenaOverlayFeature;
import zip.nebula.client.feature.rift.bacte.BacteBlasterTracker;
import zip.nebula.client.feature.rift.bacte.BacteFightTracker;
import zip.nebula.client.feature.rift.bacte.BacteFloorClearanceCache;
import zip.nebula.client.feature.rift.bacte.BacteGlobowlStriker;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteMacroHudOverlay;
import zip.nebula.client.feature.rift.bacte.BacteMoveCandidate;
import zip.nebula.client.feature.rift.bacte.BacteMovementPlanner;
import zip.nebula.client.feature.rift.bacte.BacteSafetyScorer;
import zip.nebula.client.feature.rift.bacte.BacteSlimeAvoidance;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterEvader;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterTracker;
import zip.nebula.client.feature.rift.bacte.BacteTelegraphTracker;
import zip.nebula.client.feature.rift.bacte.BacteTickClock;
import zip.nebula.client.feature.rift.bacte.BacteTuningConfig;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
public final class BacteMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final BacteMacroFeature INSTANCE = new BacteMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final Role role = Role.NoPermDev;

    public static final KeybindSetting toggleBacteMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Bacte Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> BacteMacroFeature.handleBacteMacroAlt(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final DropdownSetting respawnWaitDelegate;

    public static final SliderSetting minRiftTimeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 900, "Minimum Rift Time", "Rift Time needed to start a fight. Below it the macro leaves the Rift and comes back with a full timer.", 300, 3600, 0, DurationUnit.SECONDS, null, null, 416, null);

    public static final ToggleSetting useLeechSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Use Aspect of the Leech", "Casts the Aspect of the Leech in the hotbar across a Slimecopter blade no hop clears, and past Globowls crowding the way to a strike.", null, null, 24, null);

    public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final ToggleSetting captureToDebugLogSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Capture to Debug Log", "While the macro runs, sends everything around the arena to the debug log as Bacte Capture lines, about 4 MB a minute.", ((kotlin.jvm.functions.Function0) BacteMacroFeature::shouldBacteMacroActive), null, 16, null);

    public static final ActionSetting resetLearnedValuesSetting = FeatureBase.buttonSettingWithDefaults(INSTANCE, ((kotlin.jvm.functions.Function0) BacteMacroFeature::updateBacteMacroNext), "Reset Learned Values", "Puts the margins the macro learned from its fights (dodges, strikes, the push) back to their defaults.", ((kotlin.jvm.functions.Function0) BacteMacroFeature::resetState), null, null, 48, null);

    public static final List BACTE_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Bacte Stats", null, ((kotlin.jvm.functions.Function0) BacteMacroFeature::shouldBacteMacroNext), null, BacteMacroFeature.BacteHudSingletons.INSTANCE.getComposableContent(), 10, null));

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

    public static final AreaRequirement theColosseum = new AreaRequirement("the Colosseum", ((kotlin.jvm.functions.Function0) BacteMacroFeature::shouldBacteMacroNow));

    public static final MacroTravelTask areaReturnHandler = new BacteMacroFeature.ColosseumReturnHandler();

    public static final List ACTIVE_ITEMS;

    public static int counter;

    public static boolean active;

    public static String starting = "Starting";

    public static final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(2.2, ((kotlin.jvm.functions.Function0) BacteMacroFeature::shouldBacteMacroFast), ((kotlin.jvm.functions.Function0) BacteMacroFeature::shouldBacteMacroSafe), ((kotlin.jvm.functions.Function1) entity -> BacteMacroFeature.canEntity((Entity) entity))));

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

    public static final boolean canEntity(Entity entity) {
        return entity instanceof Slime;
    }

    boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    boolean shouldBacteMacro() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (BacteHazardEvaluator.INSTANCE.isTargetingBoss() && !(BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(player.getX(), player.getZ()) <= 23.3)) {
            long val;
            if (currentTimestamp != null) {
                val = currentTimestamp;
            } else {
                currentTimestamp = lastTimestamp2;
                val = lastTimestamp2;
            }
            long val2 = val;
            boolean flag = 12 - BacteFightTracker.INSTANCE.getActiveKillZoneWarningLevel(lastTimestamp2) > 4;
            if (lastTimestamp2 - val2 <= 40L && flag) {
                return true;
            } else {
                NebulaChatLogger.logText(this.getMacroName(), "Past the kill zone after Bacte for " + (lastTimestamp2 - val2) + "t, walking back in");
                currentTimestamp = null;
                nextLastTimestamp = lastTimestamp2 + 60L;
                this.updateBacteMacroCached();
                return false;
            }
        } else {
            currentTimestamp = null;
            return BacteHazardEvaluator.INSTANCE.isTargetingBoss();
        }
    }

    void updateWalkingInto() {
        starting = "Walking into the arena";
        this.updateBacteMacro();
        this.updateBacteMacroFast();
        BacteFootworkDriver.INSTANCE.updateFootworkDriver();
        if (!nextActive || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            nextActive = true;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 vec = BacteArenaOrbitController.INSTANCE.computePosition(player.getX(), player.getZ(), 16.0);
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec);
            Runnable task = BacteMacroFeature::updateBacteMacroStep;
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> BacteMacroFeature.handleTextNow((java.lang.String) str)), 1.0), null, 10, null);
        }
    }

    public final MacroStatsTracker.NamedEntry getKillsStat() {
        return killsStat;
    }

    boolean isSafeSliceSector(BacteTelegraphTracker.SafeSliceSector safeSliceSector, Vec3 vec, double doubleVal, boolean flag, long longVal) {
        return BacteMacroTasks.isSafeSliceSector(this, safeSliceSector, vec, doubleVal, flag, longVal);
    }

    void updateBacteMacro() {
        this.handleBacteMacroSafeAlt(false);
        cachedActive = false;
        BacteGlobowlStriker.INSTANCE.updateGlobowlStriker();
        this.updateBacteMacroCached();
    }

    boolean isLivingEntity(LivingEntity livingEntity2) {
        boolean flag = livingEntity2 == BacteFightTracker.INSTANCE.getBossEntity();
        if (flag && BacteArenaOverlayFeature.INSTANCE.getLastTimestamp() < nextLastTimestamp) {
            return false;
        } else {
            double value = flag ? 26.3 : 22.3;
            return BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(livingEntity2.getX(), livingEntity2.getZ()) <= value;
        }
    }

    public final int getBacteMacro() {
        int idx;
        if (this.isBacteMacro()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            idx = player != null ? player.experienceLevel : 0;
        } else {
            idx = 0;
        }
        return idx;
    }

    Slime resolveSlime(LivingEntity livingEntity2) {
        return BacteMacroTasks.resolveSlime(this, livingEntity2);
    }

    void updateBacteMacroNow() {
        if (primaryActive) {
            this.handleBacteMacroNowAlt(true);
            if (!pendingActive) {
                BacteTuningConfig.INSTANCE.processFightWithout();
            }
        }
    }

    public final MacroStatsTracker.NamedEntry getFragmentsStat() {
        return fragmentsStat;
    }

    public static final boolean shouldBacteMacroNow() {
        return BacteArenaOverlayFeature.INSTANCE.isShowOverlay();
    }

    boolean getUseLeech() {
        return (Boolean) useLeechSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public List getEventSubscribers() {
        return ACTIVE_ITEMS;
    }

    @Override
    public void onFullPause() {
        BacteFootworkDriver.INSTANCE.updateFootworkDriver();
        BacteGlobowlStriker.INSTANCE.updateGlobowlStrikerNow();
        FireVeilController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        InputController.INSTANCE.releaseAllInputs();
        BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(null);
        nextActive = false;
        this.resetBacteMacro();
    }

    List collectItems() {
        double value = this.resolveBacteMacroNow() + 40.0;
        byte sizeDp = 24;
        ArrayList list = new ArrayList(sizeDp);
        for (int i = 0; i < sizeDp; i++) {
            double value2 = (Math.PI * 2) * (double) i / (double) 24;
            list.add(new SpatialRegion.Sphere(new Vec3(BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x + Math.cos(value2) * value, 68.0, BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z + Math.sin(value2) * value), 40.0));
        }
        return list;
    }

    @Override
    public boolean onFailsafeResume() {
        this.clearRuntimeState();
        activeCounter = 0;
        return true;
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
    public MacroTravelTask createReturnRoute() {
        return areaReturnHandler;
    }

    void handleText(String str) {
        NebulaChatLogger.processText(this.getMacroName(), str);
        if (BacteFightTracker.INSTANCE.getFightState() == BacteFightTracker.FightState.FIGHTING) {
            this.handleBacteMacroNowAlt(false);
        }
        lastTriggeredAt = null;
        primaryActive = false;
        this.clearRuntimeState();
        this.sendCommandBacteMacro();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return theColosseum;
    }

    void handlePosition(Vec3 vec, Slime slime2, long longVal) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double value = Math.hypot(vec.x - player.getX(), vec.z - player.getZ());
        boolean flag = longVal - activeLastTimestamp > 1L;
        activeLastTimestamp = longVal;
        if (!flag) {
            Integer intVal = count;
            int id = slime2.getId();
            if (intVal != null && intVal == id && !(value < threshold - 1.0)) {
                if (longVal - lastTimestamp >= 30L && !(value < 3.0)) {
                    if (activeTargetPosition == null && this.getUseLeech() && !BacteFootworkDriver.INSTANCE.shouldFootworkDriver() && CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null) && CooldownTimer.hasElapsedWithDefaults(currentCooldownTimer, false, 1, null)) {
                        if (ActionBarStatsParser.INSTANCE.getFallbackCount() < 80) {
                            return;
                        }
                        String[] strs = new String[] { "ASPECT_OF_THE_LEECH" };
                        intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                        if (intVal != null) {
                            id = intVal;
                            Vec3 vec2 = new Vec3(vec.x - player.getX(), 0.0, vec.z - player.getZ()).normalize();
                            Vec3 vec3 = BacteSlimecopterEvader.INSTANCE.resolvePosition(player.position(), vec2, 5.0);
                            if (vec3 == null) {
                                return;
                            }
                            Vec3 vec4 = vec3;
                            currentCooldownTimer.reset();
                            if (BacteArenaOrbitController.INSTANCE.canPosition(vec4) && !BacteArenaOrbitController.INSTANCE.canPositionNow(vec4) && !(Math.hypot(vec.x - vec4.x, vec.z - vec4.z) > value - 1.0)) {
                                NebulaChatLogger.logText(this.getMacroName(), "No headway toward the cue for " + (longVal - lastTimestamp) + "t, leeching past the Globowls");
                                lastTimestamp = longVal;
                                activeTargetPosition = vec2;
                                targetLastTimestamp = longVal;
                                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, id, "bacte-leech", null, 4, null);
                                return;
                            }
                            NebulaChatLogger.logText(this.getMacroName(), "No headway toward the cue, and the leech can't land anywhere better");
                            return;
                        }
                        return;
                    }
                    return;
                }
                return;
            }
        }
        count = slime2.getId();
        threshold = value;
        lastTimestamp = longVal;
    }

    void handlePosition(Vec3 vec, long longVal) {
        if (activeTargetPosition == null && this.getUseLeech() && !cachedActive && !BacteFootworkDriver.INSTANCE.shouldFootworkDriver()) {
            if (CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null) && ActionBarStatsParser.INSTANCE.getFallbackCount() >= 130) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                double value = Math.hypot(vec.x - player.getX(), vec.z - player.getZ());
                Double value2 = BacteSlimeAvoidance.INSTANCE.resolvePosition(vec);
                double value3 = value2 != null ? value2 : value;
                if (!(value < 5.5) || !(value < 3.0) && !(value3 < value * 1.5)) {
                    String[] strs = new String[] { "ASPECT_OF_THE_LEECH" };
                    Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                    if (intVal != null) {
                        int idx = intVal;
                        Vec3 vec2 = new Vec3(vec.x - player.getX(), 0.0, vec.z - player.getZ()).normalize();
                        Vec3 vec3 = BacteSlimecopterEvader.INSTANCE.resolvePosition(player.position(), vec2, 5.0);
                        if (vec3 != null) {
                            Vec3 vec4 = vec3;
                            double value4 = Math.hypot(vec.x - vec4.x, vec.z - vec4.z);
                            if (!(value4 > value - 2.0) && BacteArenaOrbitController.INSTANCE.canPosition(vec4) && !BacteArenaOrbitController.INSTANCE.canPositionNow(vec4) && BacteSlimecopterEvader.INSTANCE.canPosition(vec4)) {
                                String macroName2 = this.getMacroName();
                                String str = this.formatText(value);
                                String text = this.formatText(value3);
                                String text2 = this.formatText(value4);
                                String text3 = text;
                                String text4 = str;
                                NebulaChatLogger.logText(macroName2, "Leeching toward the cue, " + text4 + " blocks away (" + text3 + " to walk), " + text2 + " left");
                                activeTargetPosition = vec2;
                                targetLastTimestamp = longVal;
                                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "bacte-leech", null, 4, null);
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean canBacteMacroFeature(BacteMacroFeature bacteMacroFeature, long longVal, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        return bacteMacroFeature.canBacteMacro(longVal, flag);
    }

    List collectItems(long longVal) {
        double value = 1.0;
        Iterable items2 = BacteTelegraphTracker.INSTANCE.getItems();
        Collection list = new ArrayList();
        for (Object item : items2) {
            BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = (BacteTelegraphTracker.SpikeSquareGrid) item;
            if ((double) (longVal - spikeSquareGrid.getLastTimestamp()) >= (double) 41 - BacteTuningConfig.INSTANCE.getSecondaryNestedState().getAlternateDistance() - (double) 40 && longVal - spikeSquareGrid.getLastTimestamp() <= 80L) {
                list.add(item);
            }
        }
        items2 = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
        for (Object item2 : items2) {
            BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid2 = (BacteTelegraphTracker.SpikeSquareGrid) item2;
            list.add(new SpatialRegion.Box(new AABB((double) spikeSquareGrid2.getCounter() - value, 67.0, (double) spikeSquareGrid2.getActiveCounter() - value, (double) spikeSquareGrid2.getCurrentCounter() + 1.0 + value, 71.0, (double) spikeSquareGrid2.getPrimaryCounter() + 1.0 + value)));
        }
        return (List) list;
    }

    public static final boolean shouldBacteMacroSafe() {
        return false;
    }

    void handleBacteMacro(long longVal) {
        this.updateBacteMacro();
        Long respawnTicksRemaining = BacteFightTracker.INSTANCE.getRespawnTicksRemaining(longVal);
        Long killedTick = BacteFightTracker.INSTANCE.getKilledTick();
        if (killedTick != null && longVal - killedTick < 60L) {
            starting = "Picking up the loot";
            this.handleBacteMacroSafe(longVal);
        } else if (this.getRespawnWait() == 1 && !secondaryActive && respawnTicksRemaining != null && respawnTicksRemaining > 1200L) {
            secondaryActive = true;
            NebulaChatLogger.processText(this.getMacroName(), "B respawns in " + respawnTicksRemaining / (long) 20 + "s, swapping lobby.");
            this.clearRuntimeState();
            SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
        } else {
            String str;
            label35: {
                if (respawnTicksRemaining != null) {
                    long val = respawnTicksRemaining.longValue();
                    str = "Waiting for B (" + RangesKt.coerceAtLeast(val / (long) 20, 0L) + "s)";
                    if (str != null) {
                        break label35;
                    }
                }
                str = "Waiting for B";
            }
            starting = str;
            this.handleBacteMacroSafe(longVal);
        }
    }

    boolean isBacteMacro(long longVal) {
        if (slime == null) {
            return false;
        } else {
            Slime slime2 = slime;
            if (livingEntity == null) {
                return false;
            } else {
                LivingEntity livingEntity2 = livingEntity;
                rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(this.resolvePosition(slime2, livingEntity2)), this.resolveRotationOptions(), false, 4, null);
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) != slime2) {
                    return true;
                } else {
                    if (longVal - pendingLastTimestamp >= 10L) {
                        Long lastHitTick = BacteFightTracker.INSTANCE.getLastHitTick(slime2.getId());
                        boolean flag;
                        if (lastHitTick != null) {
                            long val = lastHitTick.longValue();
                            flag = longVal - val < 10L;
                        } else {
                            flag = false;
                        }
                        if (!flag) {
                            pendingLastTimestamp = longVal;
                            InputController.INSTANCE.leftClick();
                            return true;
                        }
                    }
                    return true;
                }
            }
        }
    }


    void handleBacteMacroNow(long longVal) {
        this.handleBacteMacroSafeAlt(false);
        BacteGlobowlStriker.INSTANCE.updateGlobowlStriker();
        Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
        if ((BacteFightTracker.INSTANCE.isBossVulnerable() || BacteFightTracker.INSTANCE.isBossShrinking()) && bossEntity != null && this.isLivingEntity(bossEntity)) {
            starting = BacteFightTracker.INSTANCE.isBossVulnerable() ? "Hitting the vulnerable Bacte" : "Closing in on the shrinking Bacte";
            BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(bossEntity);
            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(bossEntity), this.resolveAimProfile(true));
        } else {
            this.updateBacteMacroCached();
            starting = BacteBlasterTracker.INSTANCE.isCurrentActive() ? "Blaster empty, waiting" : "Blasting the tentacles";
            BacteBlasterTracker.INSTANCE.canAimSettings(longVal, this.resolveRotationOptions());
            LocalPlayer player = MinecraftAccessor.getPlayer();
            BacteFootworkDriver.INSTANCE.setComponent(this.resolveComponent(BacteArenaOrbitController.INSTANCE.resolvePositionAlt(BacteArenaOrbitController.INSTANCE.computePosition(player.getX(), player.getZ(), 8.0))));
        }
    }

    boolean isBacteMacro() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
    }

    void handleLivingEntity(LivingEntity livingEntity2, String str) {
        starting = str;
        this.handleBacteMacroSafeAlt(false);
        BacteGlobowlStriker.INSTANCE.updateGlobowlStriker();
        BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(livingEntity2);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 center = livingEntity2.getBoundingBox().getCenter();
        boolean flag = BacteFootworkDriver.INSTANCE.canPosition(center);
        boolean matched = livingEntity2.getBoundingBox().distanceToSqr(player.getEyePosition()) > 36.0;
        Slime slime2 = !flag && livingEntity2 != BacteFightTracker.INSTANCE.getBossEntity() ? this.resolveSlime(livingEntity2) : null;
        activeSlime = slime2;
        if (slime2 != null) {
            starting = "Hitting Globowls out of the way to the Blobbercyst";
            slime = slime2;
            livingEntity = livingEntity2;
            BacteArenaOrbitController.INSTANCE.setTargetPosition(this.resolvePosition(slime2, livingEntity2));
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        boolean matched2 = livingEntity2.getBoundingBox().distanceToSqr(player.getEyePosition()) <= 20.25;
        if (flag) {
            BacteFootworkDriver.INSTANCE.setPosition(center);
        } else if (matched) {
            BacteSlimeAvoidance.handleBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, player.position(), false, false, 6, null);
            BacteFootworkDriver.handleBacteFootworkDriver(BacteFootworkDriver.INSTANCE, BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateAlt(livingEntity2, BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(BacteSlimeAvoidance.INSTANCE.resolvePositionSafe(livingEntity2.position()))), false, 2, null);
        } else {
            BacteFootworkDriver.INSTANCE.handleBacteMoveCandidate(livingEntity2 == BacteFightTracker.INSTANCE.getBossEntity() ? BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateAlt(livingEntity2) : BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateNow(livingEntity2), !matched2);
        }
        if (slime2 != null) {
            this.updateBacteMacroCached();
            BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(livingEntity2);
        } else if (!matched) {
            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity2), this.resolveAimProfile(false));
        } else {
            this.updateBacteMacroCached();
            BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(livingEntity2);
            if (slime == null) {
                RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(center, 0.5), this.resolveRotationOptions(), false, 4, null);
            }
        }
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfde360} ({@code Java_zip_nebula_client_lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    void updateBacteMacroSafe() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    @Override
    public void clearRuntimeState() {
        BacteFootworkDriver.INSTANCE.updateFootworkDriver();
        BacteGlobowlStriker.INSTANCE.updateGlobowlStriker();
        BacteBlasterTracker.INSTANCE.updateBacteBlaster();
        FireVeilController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        InputController.INSTANCE.releaseAllInputs();
        HotbarSlotStack.INSTANCE.applyText("bacte-macro");
        HotbarSlotStack.INSTANCE.applyText("bacte-leech");
        BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(null);
        activeTargetPosition = null;
        count = null;
        activeSlime = null;
        this.updateBacteMacroFast();
        currentTimestamp = null;
        this.handleBacteMacroSafeAlt(false);
        cachedActive = false;
        nextActive = false;
        this.resetBacteMacro();
    }

    String formatText(double doubleVal) {
        String str = "%.2f";
        Object[] objs = new Object[] { doubleVal };
        return String.format(str, objs);
    }

    public static final Boolean dispatchComposeContent(Function2 block, Object obj, Object obj2) {
        return (Boolean) block.invoke(obj, obj2);
    }

    WalkPathExecutor.Controls resolveComponent(Vec3 vec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double value = vec.x - player.getX();
        double value2 = vec.z - player.getZ();
        if (Math.hypot(value, value2) < 2.0) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        } else {
            double value3 = Math.toRadians((double) player.getYRot());
            Iterable iterable = ITEMS;
            int idx = 0;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Object obj = it.next();
                Object item;
                if (!it.hasNext()) {
                    item = obj;
                } else {
                    Pair pair = (Pair) obj;
                    int index = ((Number) pair.component1()).intValue();
                    int index2 = ((Number) pair.component2()).intValue();
                    double value4 = (double) (-index) * Math.sin(value3) + (double) index2 * Math.cos(value3);
                    double value5 = (double) index * Math.cos(value3) + (double) index2 * Math.sin(value3);
                    double value6 = (value4 * value + value5 * value2) / Math.hypot(value4, value5);
                    do {
                        Object item2 = it.next();
                        pair = (Pair) item2;
                        index = ((Number) pair.component1()).intValue();
                        index2 = ((Number) pair.component2()).intValue();
                        value4 = (double) (-index) * Math.sin(value3) + (double) index2 * Math.cos(value3);
                        value5 = (double) index * Math.cos(value3) + (double) index2 * Math.sin(value3);
                        double value7 = (value4 * value + value5 * value2) / Math.hypot(value4, value5);
                        if (Double.compare(value6, value7) < 0) {
                            obj = item2;
                            value6 = value7;
                        }
                    } while (it.hasNext());
                    item = obj;
                }
                Pair pair2 = (Pair) item;
                int index3 = ((Number) pair2.component1()).intValue();
                idx = ((Number) pair2.component2()).intValue();
                return new WalkPathExecutor.Controls(index3, idx);
            }
        }
    }

    void updateBacteMacroDirect() {
        activeTargetPosition = null;
        HotbarSlotStack.INSTANCE.applyText("bacte-leech");
    }

    public static final Unit handleTextNow(String str) {
        nextActive = false;
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Walk into the arena failed: " + str);
        return Unit.INSTANCE;
    }

    public final MacroStatsTracker.NamedEntry getFailsStat() {
        return failsStat;
    }

    @Subscribe
    void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
        if (failsafeTriggerEvent.getDetector() == VelocityFailsafeFeature.INSTANCE && BacteArenaOverlayFeature.INSTANCE.isShowOverlay()) {
            Object triggerContext = failsafeTriggerEvent.getTriggerContext();
            if (triggerContext instanceof Map) {
                Map map = (triggerContext instanceof Map ? (Map) triggerContext : null);
                Object obj = map.get("velocityX");
                Number number = obj instanceof Number ? (Number) obj : null;
                if (obj instanceof Number) {
                    double value = number.doubleValue();
                    Object item = map.get("velocityY");
                    Number number2 = item instanceof Number ? (Number) item : null;
                    if (item instanceof Number) {
                        double value2 = number2.doubleValue();
                        Object item2 = map.get("velocityZ");
                        Number number3 = item2 instanceof Number ? (Number) item2 : null;
                        if (item2 instanceof Number) {
                            double value3 = number3.doubleValue();
                            if (this.computeBacteMacro(value, value2, value3)) {
                                failsafeTriggerEvent.cancel();
                                currentTargetPosition = new Vec3(value, value2, value3);
                            }
                        }
                    }
                }
            }
        }
    }

    Number getRotationSpeed() {
        return (Number) rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    @Override
    public boolean shouldReturnBack() {
        return BacteFightTracker.INSTANCE.getFightState() != BacteFightTracker.FightState.FIGHTING;
    }

    LivingEntity resolveLivingEntity() {
        Iterable blobbercysts = BacteFightTracker.INSTANCE.getBlobbercysts();
        Collection list = new ArrayList();
        for (Object item : blobbercysts) {
            RemotePlayer remotePlayer = (RemotePlayer) item;
            if (INSTANCE.isLivingEntity(remotePlayer) && INSTANCE.hasLivingEntity(remotePlayer)) {
                list.add(item);
            }
        }
        blobbercysts = (List) list;
        Iterator it = blobbercysts.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                RemotePlayer remotePlayer2 = (RemotePlayer) item2;
                float distance = remotePlayer2.distanceTo(MinecraftAccessor.getPlayer());
                do {
                    Object item3 = it.next();
                    RemotePlayer remotePlayer3 = (RemotePlayer) item3;
                    float distance2 = remotePlayer3.distanceTo(MinecraftAccessor.getPlayer());
                    if (Float.compare(distance, distance2) > 0) {
                        item2 = item3;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        return (LivingEntity) obj;
    }

    int resolveBacteMacro() {
        int idx = this.getMinRiftTime().intValue();
        Object intVal = (CollectionsKt.maxOrNull(((Iterable<Comparable>)(queue))));
        int index = (int) ((double) (intVal != null ? intVal : 0) * 1.3);
        return Math.max(idx, index);
    }

    @Override
    public void onReturned() {
        lastMarkedAt = null;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleBacteMacroSetting;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfde360} ({@code Java_zip_nebula_client_lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    void handleBacteMacroSafe(long longVal) {
        this.updateBacteMacro();
        handleBacteMacroFeature(this, BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidate(longVal), false, 2, null);
    }

    void updateBacteMacroFast() {
        slime = null;
        livingEntity = null;
        BacteArenaOrbitController.INSTANCE.setTargetPosition(null);
        this.updateBacteMacroSafe();
    }

    public static final boolean isActive() {
        return active;
    }

    boolean shouldBacteMacroDirect() {
        int bacteMacro = this.getBacteMacro();
        if (bacteMacro <= 0) {
            return false;
        } else {
            boolean flag = BacteFightTracker.INSTANCE.getFightState() == BacteFightTracker.FightState.FIGHTING && primaryActive;
            return flag ? bacteMacro < 120 : bacteMacro < this.resolveBacteMacro();
        }
    }

    @Subscribe
    void onPre(HandleKeybindsEvent.Pre pre) {
        long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (!this.isBacteMacroNow()) {
            if (BacteFightTracker.INSTANCE.getBossPhase() == BacteFightTracker.BossPhase.BACTE && BacteFightTracker.INSTANCE.getFightState() == BacteFightTracker.FightState.FIGHTING) {
                BacteBlasterTracker.INSTANCE.setBacteBlaster(lastTimestamp2);
            } else if (!this.isBacteMacro(lastTimestamp2)) {
                if (this.shouldBacteMacroFallback() && (BacteSlimecopterEvader.INSTANCE.hasSlimecopterEvaderNow() || cachedActive)) {
                    BacteGlobowlStriker.INSTANCE.handleAimSettings(lastTimestamp2, this.resolveRotationOptions());
                }
            }
        }
    }

    void updateBacteMacroCached() {
        BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(null);
        if (FireVeilController.INSTANCE.isRunning()) {
            FireVeilController.INSTANCE.stopTask();
        }
    }

    public static final Unit handleBacteMacroAlt(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }


    Number getMinRiftTime() {
        return (Number) minRiftTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final boolean shouldBacteMacroFast() {
        return false;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfde360} ({@code Java_zip_nebula_client_lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    void updateBacteMacroActive() {
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, counter, "bacte-macro", null, 4, null);
    }

    @Subscribe(priority = 100)
    void onStart(ClientTickEvent.Start start) {
        BacteMacroTasks.onStart(this, start);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    boolean shouldBacteMacroCached() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (this.shouldBacteMacro()) {
            return false;
        } else {
            return nextActive ? !BacteArenaOverlayFeature.INSTANCE.canPosition(player.position(), BacteTuningConfig.INSTANCE.getFallbackNestedState().getAlternateDistance() + 0.5) || player.onGround() && player.getY() > 70.5 : BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(player.getX(), player.getZ()) > 23.0 || player.onGround() && player.getY() > 70.5;
        }
    }





    @Override
    public Role getRequiredRole() {
        return role;
    }




    public static void handleBacteMacroFeature(BacteMacroFeature bacteMacroFeature, BacteMoveCandidate bacteMoveCandidate, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        bacteMacroFeature.handleBacteMoveCandidate(bacteMoveCandidate, flag);
    }


    void handleWaiting(long longVal) {
        if (!BacteArenaOrbitController.INSTANCE.shouldArenaOrbit()) {
            starting = "Waiting";
            this.handleBacteMacroSafe(longVal);
        } else {
            starting = "Running around the arena";
            this.updateBacteMacro();
            BacteSlimeAvoidance.handleBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, MinecraftAccessor.getPlayer().position(), false, false, 6, null);
            Vec3 vec = BacteArenaOrbitController.INSTANCE.resolvePosition(longVal);
            handleBacteMacroFeature(this, BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidate(vec, BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(vec)), false, 2, null);
        }
    }


    @Override
    public List getFeatureSettings() {
        return BACTE_STATS;
    }

    public static final Unit updateBacteMacroNext() {
        BacteTuningConfig.INSTANCE.processTargetPrimary();
        return Unit.INSTANCE;
    }

    void updateBacteMacroFallback() {
        if (activeTargetPosition == null && this.getUseLeech() && BacteFootworkDriver.INSTANCE.shouldFootworkDriver() && BacteSlimecopterEvader.INSTANCE.isCurrentActive()) {
            Integer count2 = BacteSlimecopterEvader.INSTANCE.getCount();
            if (count2 != null) {
                int idx = count2;
                if (idx <= 8 && CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null) && ActionBarStatsParser.INSTANCE.getFallbackCount() >= 80) {
                    String[] strs = new String[] { "ASPECT_OF_THE_LEECH" };
                    count2 = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                    if (count2 != null) {
                        int index = count2;
                        Vec3 vec = BacteSlimecopterEvader.INSTANCE.resolvePosition(5.0);
                        if (vec == null) {
                            this.handleTextDirect("Cornered by a blade, and no leech landing is clear");
                        } else {
                            Vec3 vec2 = vec;
                            NebulaChatLogger.logText(this.getMacroName(), "Cornered by a blade in " + idx + "t, leeching");
                            activeTargetPosition = vec2;
                            targetLastTimestamp = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
                            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, index, "bacte-leech", null, 4, null);
                        }
                    }
                }
            }
        }
    }

    void updateBacteMacroInternal() {
        if (lastTriggeredAt == null) {
            lastTriggeredAt = System.INSTANCE.now();
            currentCounter = this.getBacteMacro();
            primaryActive = true;
            pendingActive = false;
            currentActive = false;
        }
    }

    void handleBacteMacroNowAlt(boolean flag) {
        if (lastTriggeredAt != null) {
            Instant instant = lastTriggeredAt;
            lastTriggeredAt = null;
            primaryActive = false;
            queue.addLast(currentCounter - this.getBacteMacro());
            if (queue.size() > 5) {
                queue.removeFirst();
            }
            if (flag) {
                killsStat.applyDistance(1.0);
                killTimeStat.applyDistance((double) KotlinStdlib.durationInWholeSeconds(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant)));
            } else {
                failsStat.applyDistance(1.0);
            }
        }
    }

    void resetBacteMacro() {
        nextTimestamp = null;
        pendingTimestamp = null;
        cacheMap.clear();
        primaryTimestamp = null;
        cachedTimestamp = null;
    }

    @Subscribe
    void onRender3DEvent(Render3DEvent render3DEvent) {
        BacteSlimecopterEvader.INSTANCE.setRenderDEvent(render3DEvent);
        Vec3 vec = targetPosition;
        if (this.shouldBacteMacroFallback() && vec != null) {
            BacteGlobowlStriker.INSTANCE.handleRenderDEvent(render3DEvent, vec, items);
        }
    }

    public static final boolean shouldBacteMacroActive() {
        return !NebulaClient.INSTANCE.isDevUser();
    }

    void updateBacteMacroLocal() {
        this.handleBacteMacroSafeAlt(false);
        cachedActive = false;
        BacteGlobowlStriker.INSTANCE.updateGlobowlStrikerNow();
        this.updateBacteMacroCached();
    }

    void handleBacteMoveCandidate(BacteMoveCandidate bacteMoveCandidate, boolean flag) {
        BacteFootworkDriver.INSTANCE.setBacteMoveCandidate(bacteMoveCandidate);
        if (slime == null) {
            AimSettings aimSettings = flag ? this.resolveRotationOptionsNow() : this.resolveRotationOptions();
            Vec3 targetPosition2 = bacteMoveCandidate.getTargetPosition();
            if (targetPosition2 != null) {
                Vec3 vec = targetPosition2;
                RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(vec, 0.5), aimSettings, false, 4, null);
            }
        }
    }

    public static final boolean shouldBacteMacroNext() {
        return INSTANCE.getShowHud();
    }

    public static final void handleBacteMacroFeature(BacteMacroFeature bacteMacroFeature, String str) {
        bacteMacroFeature.handleTextSafe(str);
    }

    public BacteMacroFeature() {
        super("Bacte Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(BacteMacroFeature.class, "respawnWait", "getRespawnWait()I", 0), new PropertyReference1Impl(BacteMacroFeature.class, "minRiftTime", "getMinRiftTime()Ljava/lang/Number;", 0), new PropertyReference1Impl(BacteMacroFeature.class, "useLeech", "getUseLeech()Z", 0), new PropertyReference1Impl(BacteMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0), new PropertyReference1Impl(BacteMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(BacteMacroFeature.class, "captureToDebugLog", "getCaptureToDebugLog()Z", 0), new PropertyReference1Impl(BacteMacroFeature.class, "resetLearned", "getResetLearned()Lkotlin/jvm/functions/Function0;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "Wait in the arena", "Swap lobby" };
        respawnWaitDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Respawn Wait", "What to do while B respawns after a kill (about 3 minutes): wait in the arena, or swap to another lobby, where B may be ready sooner.", strs, null, null, 48, null);
        Pair[] pairs = new Pair[] { TuplesKt.to(1, 0), TuplesKt.to(1, 1), TuplesKt.to(0, 1), TuplesKt.to(-1, 1), TuplesKt.to(-1, 0), TuplesKt.to(-1, -1), TuplesKt.to(0, -1), TuplesKt.to(1, -1) };
        ITEMS = CollectionsKt.listOf(pairs);
        Collection eventSubscribers2 = INSTANCE.getEventSubscribers();
        Object[] objs = new Object[] { BacteTickClock.INSTANCE, BacteFootworkDriver.INSTANCE, BacteMacroFeature.ColosseumEntryGuard.INSTANCE };
        ACTIVE_ITEMS = CollectionsKt.plus(eventSubscribers2, CollectionsKt.listOf(objs));
    }

    List collectItemsNow() {
        BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
        if (safeSliceSector == null) {
            return CollectionsKt.emptyList();
        } else {
            BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = safeSliceSector;
            Vec3 target_position = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION();
            double value = 66.0;
            double value2 = 74.0;
            double value3 = 60.0;
            double value4 = 0.8;
            List listBuilder = CollectionsKt.createListBuilder();
            if (safeSliceSector2.getThreshold() > target_position.x - value3) {
                listBuilder.add(new AABB(target_position.x - value3, value, target_position.z - value3, safeSliceSector2.getThreshold() + value4, value2, target_position.z + value3));
            }
            if (safeSliceSector2.getCurrentThreshold() < target_position.x + value3) {
                listBuilder.add(new AABB(safeSliceSector2.getCurrentThreshold() - value4, value, target_position.z - value3, target_position.x + value3, value2, target_position.z + value3));
            }
            if (safeSliceSector2.getActiveThreshold() > target_position.z - value3) {
                listBuilder.add(new AABB(target_position.x - value3, value, target_position.z - value3, target_position.x + value3, value2, safeSliceSector2.getActiveThreshold() + value4));
            }
            if (safeSliceSector2.getPrimaryThreshold() < target_position.z + value3) {
                listBuilder.add(new AABB(target_position.x - value3, value, safeSliceSector2.getPrimaryThreshold() - value4, target_position.x + value3, value2, target_position.z + value3));
            }
            Iterable iterable = CollectionsKt.build(listBuilder);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                AABB bounds = (AABB) item;
                list.add(new SpatialRegion.Box(bounds));
            }
            return (List) list;
        }
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfde360}
     * JNI Export: {@code Java_zip_nebula_client_lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll__00024obliqa}
     * Original Class: {@code zip/nebula/client/lllllllIlIIIllIlIIIlIIlIIIlIlIIllIIlIIllIlIIlllIllIlllIIIlIlllll}
     */
    private static native void $obliqa();

    boolean isBacteMacroNow() {
        if (activeTargetPosition == null) {
            return false;
        } else {
            Vec3 vec = activeTargetPosition;
            String[] strs = new String[] { "ASPECT_OF_THE_LEECH" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (intVal != null && BacteArenaOverlayFeature.INSTANCE.getLastTimestamp() - targetLastTimestamp <= 10L) {
                float yaw = Rotation.COMPANION.resolveRotationSecondary(player.getEyePosition().add(vec), player.getEyePosition()).getYaw();
                RotationHandle rotationHandle2 = RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(new Rotation(yaw, 0.0F)), AimSettings.copyWithDefaults(this.resolveRotationOptions(), 0.0, true, false, null, null, null, 61, null), false, 4, null);
                if (rotationHandle2.isStatePrimary() && player.getInventory().getSelectedSlot() == intVal) {
                    FailsafeWarpDetector.INSTANCE.setCooldownTimer(1500L);
                    InputController.INSTANCE.rightClick();
                    activeCooldownTimer.reset();
                    this.updateBacteMacroDirect();
                    return true;
                } else {
                    return true;
                }
            } else {
                NebulaChatLogger.logText(this.getMacroName(), "Leech not cast in time, giving it up");
                this.updateBacteMacroDirect();
                return false;
            }
        }
    }

    @Override
    public boolean onDeath() {
        this.handleBacteMacroNowAlt(false);
        this.clearRuntimeState();
        return true;
    }

    public final String getLeavingThe() {
        return this.shouldBacteMacroInternal() ? "Leaving the Rift" : (this.isTravelling() ? "Travelling to the Colosseum" : (BacteSlimecopterEvader.INSTANCE.hasSlimecopterEvader() ? "Hopping over the Slimecopter" : (BacteFootworkDriver.INSTANCE.shouldFootworkDriver() ? "Waiting to hop over the Slimecopter" : starting)));
    }

    @Subscribe
    void onPreAlt(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        if (packet instanceof ClientboundSetEntityMotionPacket) {
            ClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket = (packet instanceof ClientboundSetEntityMotionPacket ? (ClientboundSetEntityMotionPacket) packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if ((player != null) && (clientboundSetEntityMotionPacket.id() == player.getId())) {
                Vec3 vec = clientboundSetEntityMotionPacket.movement();
                boolean flag = Math.abs(vec.y - 0.65) < 0.02;
                if (!flag && Math.hypot(vec.x, vec.z) > 0.3) {
                    previousLastTimestamp = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
                }
            }
        }
    }

    void handleBacteMacroDirect(long longVal) {
        BacteMacroTasks.handleBacteMacroDirect(this, longVal);
    }

    void handleBacteMacroFast(long longVal) {
        secondaryActive = false;
        Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
        if (bossEntity == null) {
            this.handleBacteMacro(longVal);
        } else {
            Slime slime2 = bossEntity;
            this.updateBacteMacroInternal();
            this.updateBacteMacroActive();
            List list = CollectionsKt.listOf(new BacteGlobowlStriker.TentacleTarget(slime2, "B"));
            if (!canBacteMacroFeature(this, longVal, false, 2, null) && !this.isItems(BacteGlobowlStriker.INSTANCE.hasGlobowlStriker(), list, longVal)) {
                starting = "Feeding B Globowls (size " + slime2.getSize() + "/13)";
                if (!this.canItems(list, longVal)) {
                    this.handleBacteMacroSafe(longVal);
                }
            }
        }
    }

    public static final void handleBacteMacroFeature(BacteMacroFeature bacteMacroFeature) {
        bacteMacroFeature.updateBacteMacroPass();
    }

    @Subscribe
    void onReceive(ChatEvent.Receive receive) {
        BacteMacroTasks.onReceive(this, receive);
    }

    double resolveBacteMacroNow() {
        return 23.3 - BacteHazardEvaluator.INSTANCE.getArenaEdgeMargin();
    }

    void handleBacteMacroCached(long longVal) {
        if (longVal - latestLastTimestamp < 20L) {
            latestLastTimestamp = longVal;
        } else {
            latestLastTimestamp = longVal;
            pendingActive = true;
            if (longVal - previousLastTimestamp < 60L) {
                NebulaChatLogger.logText(this.getMacroName(), "Kill-zone warning after a knockback, not learned from");
            } else if (BacteHazardEvaluator.INSTANCE.isTargetingBoss()) {
                NebulaChatLogger.logText(this.getMacroName(), "Kill-zone warning chasing Bacte to the edge, not learned from");
            } else {
                Long val = primaryTimestamp;
                if (primaryTimestamp == null) {
                    val = BacteFightTracker.INSTANCE.getGrowthEndTick();
                }
                Long val2 = val;
                boolean flag = val2 != null && Math.abs(longVal - val2) <= 80L;
                if (flag) {
                    targetActive = true;
                }
                BacteTuningConfig.INSTANCE.applyEnabled(flag);
            }
        }
    }

    boolean computeBacteMacro(double doubleVal, double doubleVal2, double doubleVal3) {
        double value = Math.hypot(doubleVal, doubleVal3);
        boolean flag = value < 0.1 && (Math.abs(doubleVal2 - 2.5) < 0.02 || Math.abs(doubleVal2 - 3.9) < 0.02);
        boolean matched = Math.abs(doubleVal2 - 0.65) < 0.02 && ((1.7 <= value) && (value <= 2.1));
        return flag || matched;
    }

    boolean canItems(List list, long longVal) {
        this.handleBacteMacroSafeAlt(true);
        cachedActive = false;
        BacteSlimeAvoidance.handleBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, MinecraftAccessor.getPlayer().position(), !BacteArenaOrbitController.INSTANCE.isActive(), false, 4, null);
        Vec3 vec = BacteGlobowlStriker.INSTANCE.resolvePosition(list, longVal);
        Slime slime2 = BacteGlobowlStriker.INSTANCE.getSlime();
        if (vec != null && slime2 != null) {
            this.updateBacteMacroCached();
            Vec3 vec2 = BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(vec);
            targetPosition = vec;
            List list2 = BacteSlimeAvoidance.INSTANCE.collectItems(vec);
            if (list2 == null) {
                list2 = CollectionsKt.emptyList();
            }
            items = list2;
            cachedActive = BacteGlobowlStriker.INSTANCE.isGlobowlStriker(longVal);
            BacteFootworkDriver.INSTANCE.setBacteMoveCandidateNow(BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidate(vec, vec2, slime2, BacteGlobowlStriker.INSTANCE.resolvePositionAlt(vec, vec2)));
            this.handlePosition(vec, longVal);
            this.handlePosition(vec, slime2, longVal);
            return true;
        } else {
            this.handleBacteMacroSafeAlt(false);
            return false;
        }
    }

    FireVeilController.CombatSettings resolveAimProfile(boolean flag) {
        return new FireVeilController.CombatSettings(combatHelper, !flag, new RotationSettings(this.getRotationSpeed().doubleValue(), true, false, null, null, null, null, 124, null), flag ? CollectionsKt.plus(CollectionsKt.plus(this.collectItems(BacteArenaOverlayFeature.INSTANCE.getLastTimestamp()), this.collectItems()), this.collectItemsNow()) : CollectionsKt.emptyList(), ((Runnable) BacteMacroFeature::updateBacteMacroCore));
    }

    void handleTextSafe(String str) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
        DesktopNotificationService.INSTANCE.processText(this.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    void updateBacteMacroHelper() {
        starting = "Getting back to the Colosseum";
        this.updateBacteMacroFast();
        TimeMark timeMark = lastMarkedAt;
        if (lastMarkedAt == null) {
            ValueTimeMark valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
            lastMarkedAt = KotlinStdlib.valueTimeMarkBox(val);
            timeMark = valueTimeMark;
        }
        TimeMark timeMark2 = timeMark;
        if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), TIMEOUT_DURATION) >= 0) {
            lastMarkedAt = null;
            MacroBase.returnBackAndContinueWithDefaults(this, null, null, null, 7, null);
        }
    }

    public static final void updateBacteMacroStep() {
        nextActive = false;
    }

    void updateBacteMacroPass() {
        if (currentActive) {
            this.handleTextSafe("Rift Time is still too low after refilling it.");
        } else {
            currentActive = true;
            this.handleText("Rift Time is low, leaving the Rift to refill it.");
        }
    }

    public final Long getBacteMacroNow() {
        Long respawnTicksRemaining = BacteFightTracker.INSTANCE.getRespawnTicksRemaining(BacteArenaOverlayFeature.INSTANCE.getLastTimestamp());
        return respawnTicksRemaining != null ? RangesKt.coerceAtLeast(respawnTicksRemaining.longValue(), 0L) / (long) 20 : null;
    }

    Vec3 resolvePosition(Slime slime2, LivingEntity livingEntity2) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        AABB boundingBox = slime2.getBoundingBox();
        double value = livingEntity2.getX() - eyePosition.x;
        double value2 = livingEntity2.getZ() - eyePosition.z;
        double value3 = Math.hypot(value, value2);
        double value4 = ((slime2.getX() - eyePosition.x) * value + (slime2.getZ() - eyePosition.z) * value2) / value3;
        double value5 = RangesKt.coerceIn(eyePosition.x + value / value3 * value4, boundingBox.minX + 0.15, boundingBox.maxX - 0.15);
        double value6 = RangesKt.coerceIn(eyePosition.z + value2 / value3 * value4, boundingBox.minZ + 0.15, boundingBox.maxZ - 0.15);
        return new Vec3(value5, (boundingBox.minY + boundingBox.maxY) / 2.0, value6);
    }

    AimSettings resolveRotationOptions() {
        return aimProfile.resolveRotationOptions(this.getRotationSpeed().doubleValue());
    }

    void handleTextDirect(String str) {
        long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (lastTimestamp2 - cachedLastTimestamp >= 40L) {
            cachedLastTimestamp = lastTimestamp2;
            NebulaChatLogger.logText(this.getMacroName(), str);
        }
    }

    boolean isItems(boolean flag, List list, long longVal) {
        BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = BacteArenaOrbitController.INSTANCE.resolveComponent(flag);
        if (spikeSquareGrid == null) {
            return false;
        } else {
            BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid2 = spikeSquareGrid;
            starting = "Stepping off a spike square";
            this.updateBacteMacroLocal();
            BacteSlimeAvoidance.handleBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, MinecraftAccessor.getPlayer().position(), !BacteArenaOrbitController.INSTANCE.isActive(), false, 4, null);
            Vec3 position = BacteGlobowlStriker.INSTANCE.getPosition();
            if (position == null) {
                List list2 = !list.isEmpty() ? list : null;
                if (list2 != null) {
                    List list3 = list2;
                    position = BacteGlobowlStriker.INSTANCE.resolvePosition(list3, longVal);
                } else {
                    position = null;
                }
            }
            Vec3 vec = position;
            Vec3 vec2 = BacteArenaOrbitController.INSTANCE.resolvePosition(spikeSquareGrid2, vec);
            this.handleBacteMoveCandidate(BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateAlt(spikeSquareGrid2, vec2, BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(vec2), vec != null), false);
            return true;
        }
    }

    AimSettings resolveRotationOptionsNow() {
        return activeAimProfile.resolveRotationOptions(this.getRotationSpeed().doubleValue());
    }

    boolean hasLivingEntity(LivingEntity livingEntity2) {
        BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
        return !(safeSliceSector != null) || (safeSliceSector.canSliceSector(livingEntity2.getX(), livingEntity2.getZ(), -1.5));
    }

    void handleBacteMacroSafeAlt(boolean flag) {
        BacteHazardEvaluator.INSTANCE.setFeedingMode(flag);
    }

    void updateBacteMacroDetail() {
        if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            if (activeCounter >= 4) {
                this.handleTextSafe("Couldn't leave the Rift with /warp wizard.");
            } else {
                this.sendCommandBacteMacro();
            }
        }
    }

    boolean canBacteMacro(long longVal, boolean flag) {
        BacteArenaOrbitController.INSTANCE.setActive(false);
        BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
        Vec3 position = BacteArenaOrbitController.INSTANCE.getPosition();
        if (safeSliceSector != null && position != null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            double value = Math.hypot(position.x - player.getX(), position.z - player.getZ());
            BacteSlimeAvoidance.handleBacteSlimeAvoidance(BacteSlimeAvoidance.INSTANCE, player.position(), false, false, 4, null);
            double value2 = BacteSlimeAvoidance.INSTANCE.resolvePositionNow(position) / 0.25;
            double value3 = (double) (safeSliceSector.getActiveLastTimestamp() - longVal) - BacteSlimecopterTracker.INSTANCE.getDistance();
            if (flag && value3 > value2 + (double) 25) {
                BacteArenaOrbitController.INSTANCE.setActive(true);
                return false;
            } else {
                starting = "Getting into the safe area of the slice";
                this.updateBacteMacroLocal();
                boolean matched = value3 < value2 + (double) 15;
                boolean isSafeSliceSector = this.isSafeSliceSector(safeSliceSector, position, value, matched, longVal);
                BacteHazardEvaluator.INSTANCE.setIgnoreSlimecopterAndMinions(matched && !isSafeSliceSector);
                if (BacteHazardEvaluator.INSTANCE.isIgnoreSlimecopterAndMinions()) {
                    Long val = activeTimestamp;
                    long lastTimestamp2 = safeSliceSector.getLastTimestamp();
                    if (val == null || val != lastTimestamp2) {
                        activeTimestamp = safeSliceSector.getLastTimestamp();
                        NebulaChatLogger.logText(this.getMacroName(), "The slice cuts in " + (int) value3 + "t, " + (int) value2 + "t around the slimes and no leech, going through the Globowls");
                    }
                    BacteSlimeAvoidance.INSTANCE.resetPosition(player.position(), false, true);
                }
                this.handleBacteMoveCandidate(BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidateNow(position, BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(position)), false);
                return true;
            }
        } else {
            return false;
        }
    }

    boolean shouldBacteMacroFallback() {
        return BacteHazardEvaluator.INSTANCE.isFeedingMode();
    }

    void sendCommandBacteMacro() {
        int idx = activeCounter++;
        cooldownTimer.reset();
        NebulaChatLogger.valueWithDefaults("/warp wizard", false, 2, null);
    }

    public static final String resetState() {
        return "Reset";
    }

    boolean shouldBacteMacroInternal() {
        return activeCounter > 0 && this.isBacteMacro();
    }

    int getRespawnWait() {
        return ((Number) respawnWaitDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }


    public static final void updateBacteMacroCore() {
        long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (lastTimestamp2 - secondaryLastTimestamp >= 40L) {
            secondaryLastTimestamp = lastTimestamp2;
            NebulaChatLogger.logText(INSTANCE.getMacroName(), "Combat gave up on the target");
        }
    }

    public static final Boolean canTimestamp(Long longVal, Boolean boolVal) {
        return false;
    }

    void handleBacteMacroActive(long longVal) {
        BacteMacroTasks.handleBacteMacroActive(this, longVal);
    }

    public static final class AimProfile {

        public final double threshold;

        public AimSettings rotationOptions;

        public final AimSettings resolveRotationOptions(double doubleVal) {
            double value = doubleVal * this.threshold;
            if (this.rotationOptions != null) {
                AimSettings rotationOptions2 = this.rotationOptions;
                AimSettings aimSettings = rotationOptions2.getDurationModifier() == value ? rotationOptions2 : null;
                if (aimSettings != null) {
                    return aimSettings;
                }
            }
            AimSettings aimSettings2 = new AimSettings(value);
            this.rotationOptions = aimSettings2;
            return aimSettings2;
        }

        public AimProfile(double threshold2) {
            this.threshold = threshold2;
        }
    }

    public static final class ColosseumReturnHandler implements MacroTravelTask {

        public final RiftReturnAction theColosseum = new RiftReturnAction(RiftWarpDestination.THE_GOOEY, "the Colosseum", ((kotlin.jvm.functions.Function0) BacteMacroFeature.ColosseumReturnHandler::shouldColosseumReturn));

        @Override
        public void start(Function0 action, Function1 callback) {
            this.theColosseum.start(action, callback);
        }

        public static final boolean shouldColosseumReturn() {
            return BacteArenaOverlayFeature.INSTANCE.isShowOverlay();
        }

        @Override
        public void cancel() {
            this.theColosseum.cancel();
        }
    }

    

    public static final class ColosseumEntryGuard {

        public static final BacteMacroFeature.ColosseumEntryGuard INSTANCE = new BacteMacroFeature.ColosseumEntryGuard();

        @Subscribe
        private void onReceive(ChatEvent.Receive receive) {
            if (MacroLifecycleManager.INSTANCE.getActiveMacro() == BacteMacroFeature.INSTANCE && BacteMacroFeature.INSTANCE.isTravelling()) {
                String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
                if (str.startsWith("You do not have enough time")) {
                    BacteMacroFeature.INSTANCE.completeTravel();
                    if (MacroLifecycleManager.INSTANCE.getActiveMacro() == BacteMacroFeature.INSTANCE) {
                        BacteMacroFeature.handleBacteMacroFeature(BacteMacroFeature.INSTANCE);
                    }
                } else if (str.startsWith("You need to secure ")) {
                    BacteMacroFeature.INSTANCE.cancelTravel();
                    BacteMacroFeature.handleBacteMacroFeature(BacteMacroFeature.INSTANCE, "A timecharm is missing to get into the Colosseum: " + str);
                }
            }
        }
    }

   public final static class BacteHudSingletons {
      public static final BacteMacroFeature.BacteHudSingletons INSTANCE = new BacteMacroFeature.BacteHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1418277490, false, ((kotlin.jvm.functions.Function2) (composer, number) -> BacteMacroFeature.BacteHudSingletons.renderBacteHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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
