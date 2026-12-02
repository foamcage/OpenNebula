package zip.nebula.client.feature.rift.bacte.model;

import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Instant;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.failsafes.detector.VelocityFailsafeFeature;
import zip.nebula.client.feature.rift.BacteFootworkDriver;
import zip.nebula.client.feature.rift.BacteMacroFeature;
import zip.nebula.client.feature.rift.bacte.BacteArenaOrbitController;
import zip.nebula.client.feature.rift.bacte.BacteArenaOverlayFeature;
import zip.nebula.client.feature.rift.bacte.BacteBlasterTracker;
import zip.nebula.client.feature.rift.bacte.BacteFightTracker;
import zip.nebula.client.feature.rift.bacte.BacteGlobowlStriker;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteSlimeAvoidance;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterEvader;
import zip.nebula.client.feature.rift.bacte.BacteTuningConfig;
import zip.nebula.client.feature.rift.navigation.RiftWeaponSelector;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BacteLeechAndStateHelper {

    private BacteLeechAndStateHelper() {
    }

    public static boolean handleEnable(BacteMacroFeature feature) {
        Integer weaponSlot = RiftWeaponSelector.resolveWeaponSelector();
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        Integer leechSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_LEECH" });
        feature.resetTransientState();
        BacteTuningConfig.INSTANCE.processTarget();
        NebulaChatLogger.logText(feature.getMacroName(), "Learned values: " + BacteTuningConfig.INSTANCE.formatText());
        BacteMacroFeature.counter = RiftWeaponSelector.resolveText(
            feature.getMacroName(), weaponSlot, selectedSlot, CollectionsKt.listOfNotNull(leechSlot)
        );
        if (feature.getUseLeech() && leechSlot == null) {
            NebulaChatLogger.processTextPrimary(
                feature.getMacroName(), "No Aspect of the Leech in the hotbar, it can't be cast as a last resort."
            );
        }
        BacteMacroFeature.active = true;
        return true;
    }

    public static void handleFullPause() {
        BacteFootworkDriver.INSTANCE.updateFootworkDriver();
        BacteGlobowlStriker.INSTANCE.updateGlobowlStrikerNow();
        FireVeilController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        InputController.INSTANCE.releaseAllInputs();
        BacteHazardEvaluator.INSTANCE.setIgnoredTargetEntity(null);
        BacteMacroFeature.nextActive = false;
        resetTrackingTimestamps();
    }

    public static void clearRuntimeState(BacteMacroFeature feature) {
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
        BacteMacroFeature.activeTargetPosition = null;
        BacteMacroFeature.count = null;
        BacteMacroFeature.activeSlime = null;
        feature.updateBacteMacroFast();
        BacteMacroFeature.currentTimestamp = null;
        BacteHazardEvaluator.INSTANCE.setFeedingMode(false);
        BacteMacroFeature.cachedActive = false;
        BacteMacroFeature.nextActive = false;
        resetTrackingTimestamps();
    }

    public static void resetTrackingTimestamps() {
        BacteMacroFeature.nextTimestamp = null;
        BacteMacroFeature.pendingTimestamp = null;
        BacteMacroFeature.cacheMap.clear();
        BacteMacroFeature.primaryTimestamp = null;
        BacteMacroFeature.cachedTimestamp = null;
    }

    public static void handlePreKeybinds(BacteMacroFeature feature) {
        long tick = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (tickPendingLeechCast(feature)) {
            return;
        }
        if (BacteFightTracker.INSTANCE.getBossPhase() == BacteFightTracker.BossPhase.BACTE
            && BacteFightTracker.INSTANCE.getFightState() == BacteFightTracker.FightState.FIGHTING) {
            BacteBlasterTracker.INSTANCE.setBacteBlaster(tick);
        } else if (!BacteCombatCoordinator.tryAttackBlockingSlime(feature, tick)
            && BacteHazardEvaluator.INSTANCE.isFeedingMode()
            && (BacteSlimecopterEvader.INSTANCE.hasSlimecopterEvaderNow() || BacteMacroFeature.cachedActive)) {
            BacteGlobowlStriker.INSTANCE.handleAimSettings(tick, BacteCombatCoordinator.resolveRotationOptions(feature));
        }
    }

    public static void handleWaitingOrbit(BacteMacroFeature feature, long tick) {
        if (!BacteArenaOrbitController.INSTANCE.shouldArenaOrbit()) {
            BacteMacroFeature.starting = "Waiting";
            feature.handleBacteMacroSafe(tick);
            return;
        }
        BacteMacroFeature.starting = "Running around the arena";
        resetFeedingAndStriker();
        BacteSlimeAvoidance.handleBacteSlimeAvoidance(
            BacteSlimeAvoidance.INSTANCE, MinecraftAccessor.getPlayer().position(), false, false, 6, null
        );
        Vec3 orbitGoal = BacteArenaOrbitController.INSTANCE.resolvePosition(tick);
        BacteCombatCoordinator.applyMoveCandidate(
            feature,
            BacteArenaOrbitController.INSTANCE.resolveBacteMoveCandidate(
                orbitGoal, BacteSlimeAvoidance.INSTANCE.resolvePositionDirect(orbitGoal)
            ),
            false
        );
    }

    public static void resetFeedingAndStriker() {
        BacteHazardEvaluator.INSTANCE.setFeedingMode(false);
        BacteMacroFeature.cachedActive = false;
        BacteGlobowlStriker.INSTANCE.updateGlobowlStriker();
        BacteCombatCoordinator.stopIgnoredCombatTarget();
    }

    public static boolean checkTargetingBossBeyondEdge() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        long tick = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        if (!BacteHazardEvaluator.INSTANCE.isTargetingBoss()
            || BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(player.getX(), player.getZ()) <= 23.3) {
            BacteMacroFeature.currentTimestamp = null;
            return BacteHazardEvaluator.INSTANCE.isTargetingBoss();
        }
        long startOutTick;
        if (BacteMacroFeature.currentTimestamp != null) {
            startOutTick = BacteMacroFeature.currentTimestamp;
        } else {
            BacteMacroFeature.currentTimestamp = tick;
            startOutTick = tick;
        }
        boolean safeWarningMargin = 12 - BacteFightTracker.INSTANCE.getActiveKillZoneWarningLevel(tick) > 4;
        if (tick - startOutTick <= 40L && safeWarningMargin) {
            return true;
        }
        NebulaChatLogger.logText(
            BacteMacroFeature.INSTANCE.getMacroName(),
            "Past the kill zone after Bacte for " + (tick - startOutTick) + "t, walking back in"
        );
        BacteMacroFeature.currentTimestamp = null;
        BacteMacroFeature.nextLastTimestamp = tick + 60L;
        BacteCombatCoordinator.stopIgnoredCombatTarget();
        return false;
    }

    public static boolean isOutsideArenaWalkInThreshold() {
        if (checkTargetingBossBeyondEdge()) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean highGround = player.onGround() && player.getY() > 70.5;
        if (BacteMacroFeature.nextActive) {
            double margin = BacteTuningConfig.INSTANCE.getFallbackNestedState().getAlternateDistance() + 0.5;
            return !BacteArenaOverlayFeature.INSTANCE.canPosition(player.position(), margin) || highGround;
        }
        return BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(player.getX(), player.getZ()) > 23.0 || highGround;
    }

    public static void walkIntoArena(BacteMacroFeature feature) {
        BacteMacroFeature.starting = "Walking into the arena";
        resetFeedingAndStriker();
        feature.updateBacteMacroFast();
        BacteFootworkDriver.INSTANCE.updateFootworkDriver();
        if (!BacteMacroFeature.nextActive || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            BacteMacroFeature.nextActive = true;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 entryTarget = BacteArenaOrbitController.INSTANCE.computePosition(player.getX(), player.getZ(), 16.0);
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(entryTarget);
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                spatialTarget,
                null,
                new PathfindingEngine.Settings(
                    () -> BacteMacroFeature.nextActive = false,
                    str -> onWalkIntoArenaFailed((String) str),
                    1.0
                ),
                null,
                10,
                null
            );
        }
    }

    private static Unit onWalkIntoArenaFailed(String reason) {
        BacteMacroFeature.nextActive = false;
        NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Walk into the arena failed: " + reason);
        return Unit.INSTANCE;
    }

    public static void tryLeechPastBlockingGlobowls(BacteMacroFeature feature, Vec3 cueVec, Slime slime, long tick) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double distToCue = Math.hypot(cueVec.x - player.getX(), cueVec.z - player.getZ());
        boolean gapInTracking = tick - BacteMacroFeature.activeLastTimestamp > 1L;
        BacteMacroFeature.activeLastTimestamp = tick;
        Integer trackedId = BacteMacroFeature.count;
        if (gapInTracking || trackedId == null || trackedId != slime.getId() || distToCue < BacteMacroFeature.threshold - 1.0) {
            BacteMacroFeature.count = slime.getId();
            BacteMacroFeature.threshold = distToCue;
            BacteMacroFeature.lastTimestamp = tick;
            return;
        }
        if (tick - BacteMacroFeature.lastTimestamp < 30L || distToCue < 3.0) {
            return;
        }
        if (!canAttemptCueLeech(feature, 80) || !CooldownTimer.hasElapsedWithDefaults(BacteMacroFeature.currentCooldownTimer, false, 1, null)) {
            return;
        }
        Integer leechSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_LEECH" });
        if (leechSlot == null) {
            return;
        }
        Vec3 leechDir = new Vec3(cueVec.x - player.getX(), 0.0, cueVec.z - player.getZ()).normalize();
        Vec3 landing = BacteSlimecopterEvader.INSTANCE.resolvePosition(player.position(), leechDir, 5.0);
        if (landing == null) {
            return;
        }
        BacteMacroFeature.currentCooldownTimer.reset();
        if (BacteArenaOrbitController.INSTANCE.canPosition(landing)
            && !BacteArenaOrbitController.INSTANCE.canPositionNow(landing)
            && Math.hypot(cueVec.x - landing.x, cueVec.z - landing.z) <= distToCue - 1.0) {
            NebulaChatLogger.logText(
                feature.getMacroName(),
                "No headway toward the cue for " + (tick - BacteMacroFeature.lastTimestamp) + "t, leeching past the Globowls"
            );
            BacteMacroFeature.lastTimestamp = tick;
            armPendingLeech(leechDir, tick, leechSlot);
        } else {
            NebulaChatLogger.logText(feature.getMacroName(), "No headway toward the cue, and the leech can't land anywhere better");
        }
    }

    public static void tryLeechLongWalkToCue(BacteMacroFeature feature, Vec3 cueVec, long tick) {
        if (BacteMacroFeature.cachedActive || !canAttemptCueLeech(feature, 130)) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double directDist = Math.hypot(cueVec.x - player.getX(), cueVec.z - player.getZ());
        Double detourDistObj = BacteSlimeAvoidance.INSTANCE.resolvePosition(cueVec);
        double walkDist = detourDistObj != null ? detourDistObj : directDist;
        if (directDist < 3.0 || (directDist < 5.5 && walkDist < directDist * 1.5)) {
            return;
        }
        Integer leechSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_LEECH" });
        if (leechSlot == null) {
            return;
        }
        Vec3 leechDir = new Vec3(cueVec.x - player.getX(), 0.0, cueVec.z - player.getZ()).normalize();
        Vec3 landing = BacteSlimecopterEvader.INSTANCE.resolvePosition(player.position(), leechDir, 5.0);
        if (landing == null) {
            return;
        }
        double remainingDist = Math.hypot(cueVec.x - landing.x, cueVec.z - landing.z);
        if (remainingDist <= directDist - 2.0
            && BacteArenaOrbitController.INSTANCE.canPosition(landing)
            && !BacteArenaOrbitController.INSTANCE.canPositionNow(landing)
            && BacteSlimecopterEvader.INSTANCE.canPosition(landing)) {
            NebulaChatLogger.logText(
                feature.getMacroName(),
                "Leeching toward the cue, " + feature.formatText(directDist) + " blocks away ("
                    + feature.formatText(walkDist) + " to walk), " + feature.formatText(remainingDist) + " left"
            );
            armPendingLeech(leechDir, tick, leechSlot);
        }
    }

    public static void tryEmergencyBladeLeech(BacteMacroFeature feature) {
        if (BacteMacroFeature.activeTargetPosition != null
            || !feature.getUseLeech()
            || !BacteFootworkDriver.INSTANCE.shouldFootworkDriver()
            || !BacteSlimecopterEvader.INSTANCE.isCurrentActive()) {
            return;
        }
        Integer bladeDueTicks = BacteSlimecopterEvader.INSTANCE.getCount();
        if (bladeDueTicks == null || bladeDueTicks > 8) {
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(BacteMacroFeature.activeCooldownTimer, false, 1, null)
            || ActionBarStatsParser.INSTANCE.getFallbackCount() < 80) {
            return;
        }
        Integer leechSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_LEECH" });
        if (leechSlot == null) {
            return;
        }
        Vec3 escapeDir = BacteSlimecopterEvader.INSTANCE.resolvePosition(5.0);
        if (escapeDir == null) {
            feature.handleTextDirect("Cornered by a blade, and no leech landing is clear");
        } else {
            NebulaChatLogger.logText(feature.getMacroName(), "Cornered by a blade in " + bladeDueTicks + "t, leeching");
            armPendingLeech(escapeDir, BacteArenaOverlayFeature.INSTANCE.getLastTimestamp(), leechSlot);
        }
    }

    private static boolean canAttemptCueLeech(BacteMacroFeature feature, int minMana) {
        return BacteMacroFeature.activeTargetPosition == null
            && feature.getUseLeech()
            && !BacteFootworkDriver.INSTANCE.shouldFootworkDriver()
            && CooldownTimer.hasElapsedWithDefaults(BacteMacroFeature.activeCooldownTimer, false, 1, null)
            && ActionBarStatsParser.INSTANCE.getFallbackCount() >= minMana;
    }

    private static void armPendingLeech(Vec3 direction, long tick, int hotbarSlot) {
        BacteMacroFeature.activeTargetPosition = direction;
        BacteMacroFeature.targetLastTimestamp = tick;
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, hotbarSlot, "bacte-leech", null, 4, null);
    }

    public static boolean tickPendingLeechCast(BacteMacroFeature feature) {
        Vec3 leechDir = BacteMacroFeature.activeTargetPosition;
        if (leechDir == null) {
            return false;
        }
        Integer leechSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_LEECH" });
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (leechSlot == null || BacteArenaOverlayFeature.INSTANCE.getLastTimestamp() - BacteMacroFeature.targetLastTimestamp > 10L) {
            NebulaChatLogger.logText(feature.getMacroName(), "Leech not cast in time, giving it up");
            BacteMacroFeature.activeTargetPosition = null;
            HotbarSlotStack.INSTANCE.applyText("bacte-leech");
            return false;
        }
        float yaw = Rotation.COMPANION.resolveRotationSecondary(player.getEyePosition().add(leechDir), player.getEyePosition()).getYaw();
        AimSettings fastAim = AimSettings.copyWithDefaults(
            BacteCombatCoordinator.resolveRotationOptions(feature), 0.0, true, false, null, null, null, 61, null
        );
        RotationHandle handle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE, new ViewAim(new Rotation(yaw, 0.0F)), fastAim, false, 4, null
        );
        if (handle.isStatePrimary() && player.getInventory().getSelectedSlot() == leechSlot) {
            FailsafeWarpDetector.INSTANCE.setCooldownTimer(1500L);
            InputController.INSTANCE.rightClick();
            BacteMacroFeature.activeCooldownTimer.reset();
            BacteMacroFeature.activeTargetPosition = null;
            HotbarSlotStack.INSTANCE.applyText("bacte-leech");
        }
        return true;
    }

    public static void handleRespawnOrLootPhase(BacteMacroFeature feature, long tick) {
        resetFeedingAndStriker();
        Long respawnTicks = BacteFightTracker.INSTANCE.getRespawnTicksRemaining(tick);
        Long killedTick = BacteFightTracker.INSTANCE.getKilledTick();
        if (killedTick != null && tick - killedTick < 60L) {
            BacteMacroFeature.starting = "Picking up the loot";
            feature.handleBacteMacroSafe(tick);
        } else if (feature.getRespawnWait() == 1 && !BacteMacroFeature.secondaryActive && respawnTicks != null && respawnTicks > 1200L) {
            BacteMacroFeature.secondaryActive = true;
            NebulaChatLogger.processText(feature.getMacroName(), "B respawns in " + respawnTicks / 20L + "s, swapping lobby.");
            feature.clearRuntimeState();
            SkyblockMacroBase.swapLobbyWithDefaults(feature, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
        } else {
            BacteMacroFeature.starting = respawnTicks != null
                ? "Waiting for B (" + RangesKt.coerceAtLeast(respawnTicks / 20L, 0L) + "s)"
                : "Waiting for B";
            feature.handleBacteMacroSafe(tick);
        }
    }

    public static void handleFeedingPhase(BacteMacroFeature feature, long tick) {
        BacteMacroFeature.secondaryActive = false;
        Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
        if (bossEntity == null) {
            feature.handleBacteMacro(tick);
            return;
        }
        feature.updateBacteMacroInternal();
        feature.updateBacteMacroActive();
        List targets = CollectionsKt.listOf(new BacteGlobowlStriker.TentacleTarget(bossEntity, "B"));
        if (!feature.canBacteMacro(tick, false) && !feature.isItems(BacteGlobowlStriker.INSTANCE.hasGlobowlStriker(), targets, tick)) {
            BacteMacroFeature.starting = "Feeding B Globowls (size " + bossEntity.getSize() + "/13)";
            if (!feature.canItems(targets, tick)) {
                feature.handleBacteMacroSafe(tick);
            }
        }
    }

    public static void handleKillZoneWarning(BacteMacroFeature feature, long tick) {
        if (tick - BacteMacroFeature.latestLastTimestamp < 20L) {
            BacteMacroFeature.latestLastTimestamp = tick;
            return;
        }
        BacteMacroFeature.latestLastTimestamp = tick;
        BacteMacroFeature.pendingActive = true;
        if (tick - BacteMacroFeature.previousLastTimestamp < 60L) {
            NebulaChatLogger.logText(feature.getMacroName(), "Kill-zone warning after a knockback, not learned from");
        } else if (BacteHazardEvaluator.INSTANCE.isTargetingBoss()) {
            NebulaChatLogger.logText(feature.getMacroName(), "Kill-zone warning chasing Bacte to the edge, not learned from");
        } else {
            Long growthEnd = BacteMacroFeature.primaryTimestamp != null
                ? BacteMacroFeature.primaryTimestamp
                : BacteFightTracker.INSTANCE.getGrowthEndTick();
            boolean nearGrowthPush = growthEnd != null && Math.abs(tick - growthEnd) <= 80L;
            if (nearGrowthPush) {
                BacteMacroFeature.targetActive = true;
            }
            BacteTuningConfig.INSTANCE.applyEnabled(nearGrowthPush);
        }
    }

    public static void onFailsafeTrigger(FailsafeTriggerEvent event) {
        if (event.getDetector() != VelocityFailsafeFeature.INSTANCE || !BacteArenaOverlayFeature.INSTANCE.isShowOverlay()) {
            return;
        }
        if (!(event.getTriggerContext() instanceof Map contextMap)) {
            return;
        }
        if (!(contextMap.get("velocityX") instanceof Number vx)
            || !(contextMap.get("velocityY") instanceof Number vy)
            || !(contextMap.get("velocityZ") instanceof Number vz)) {
            return;
        }
        double x = vx.doubleValue();
        double y = vy.doubleValue();
        double z = vz.doubleValue();
        double horiz = Math.hypot(x, z);
        boolean verticalLaunch = horiz < 0.1 && (Math.abs(y - 2.5) < 0.02 || Math.abs(y - 3.9) < 0.02);
        boolean pushKnockback = Math.abs(y - 0.65) < 0.02 && horiz >= 1.7 && horiz <= 2.1;
        if (verticalLaunch || pushKnockback) {
            event.cancel();
            BacteMacroFeature.currentTargetPosition = new Vec3(x, y, z);
        }
    }

    public static void onEntityMotionPacket(PacketProcessEvent.Pre event) {
        Packet packet = event.getPacket();
        if (!(packet instanceof ClientboundSetEntityMotionPacket motionPacket)) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || motionPacket.id() != player.getId()) {
            return;
        }
        Vec3 movement = motionPacket.movement();
        boolean isBossPushY = Math.abs(movement.y - 0.65) < 0.02;
        if (!isBossPushY && Math.hypot(movement.x, movement.z) > 0.3) {
            BacteMacroFeature.previousLastTimestamp = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        }
    }

    public static void recordFightOutcome(BacteMacroFeature feature, boolean won) {
        Instant startedAt = BacteMacroFeature.lastTriggeredAt;
        if (startedAt == null) {
            return;
        }
        BacteMacroFeature.lastTriggeredAt = null;
        BacteMacroFeature.primaryActive = false;
        BacteMacroFeature.queue.addLast(BacteMacroFeature.currentCounter - feature.getBacteMacro());
        if (BacteMacroFeature.queue.size() > 5) {
            BacteMacroFeature.queue.removeFirst();
        }
        if (won) {
            BacteMacroFeature.killsStat.applyDistance(1.0);
            double seconds = (double) KotlinStdlib.durationInWholeSeconds(KotlinStdlib.instantMinus(System.INSTANCE.now(), startedAt));
            BacteMacroFeature.killTimeStat.applyDistance(seconds);
        } else {
            BacteMacroFeature.failsStat.applyDistance(1.0);
        }
    }

    public static void tickReturnToColosseumDelay(BacteMacroFeature feature) {
        BacteMacroFeature.starting = "Getting back to the Colosseum";
        feature.updateBacteMacroFast();
        TimeMark mark = BacteMacroFeature.lastMarkedAt;
        if (mark == null) {
            ValueTimeMark boxed = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            BacteMacroFeature.lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.valueTimeMarkUnbox(boxed));
            mark = boxed;
        }
        if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(mark), BacteMacroFeature.TIMEOUT_DURATION) >= 0) {
            BacteMacroFeature.lastMarkedAt = null;
            MacroBase.returnBackAndContinueWithDefaults(feature, null, null, null, 7, null);
        }
    }

    public static void sendWarpWizardCommand() {
        BacteMacroFeature.activeCounter++;
        BacteMacroFeature.cooldownTimer.reset();
        NebulaChatLogger.valueWithDefaults("/warp wizard", false, 2, null);
    }

    public static int computeRequiredRiftTime(BacteMacroFeature feature) {
        int configuredMin = feature.getMinRiftTime().intValue();
        Integer maxRecent = (Integer) CollectionsKt.maxOrNull((Iterable<Comparable>) BacteMacroFeature.queue);
        int dynamicMin = (int) ((double) (maxRecent != null ? maxRecent : 0) * 1.3);
        return Math.max(configuredMin, dynamicMin);
    }

    public static String resolveMacroStatusText(BacteMacroFeature feature) {
        if (feature.shouldBacteMacroInternal()) {
            return "Leaving the Rift";
        }
        if (feature.isTravelling()) {
            return "Travelling to the Colosseum";
        }
        if (BacteSlimecopterEvader.INSTANCE.hasSlimecopterEvader()) {
            return "Hopping over the Slimecopter";
        }
        if (BacteFootworkDriver.INSTANCE.shouldFootworkDriver()) {
            return "Waiting to hop over the Slimecopter";
        }
        return BacteMacroFeature.starting;
    }

    public static void handleLeaveRiftText(BacteMacroFeature feature, String message) {
        NebulaChatLogger.processText(feature.getMacroName(), message);
        if (BacteFightTracker.INSTANCE.getFightState() == BacteFightTracker.FightState.FIGHTING) {
            recordFightOutcome(feature, false);
        }
        BacteMacroFeature.lastTriggeredAt = null;
        BacteMacroFeature.primaryActive = false;
        feature.clearRuntimeState();
        sendWarpWizardCommand();
    }

    public static void markFightStarted(BacteMacroFeature feature) {
        if (BacteMacroFeature.lastTriggeredAt == null) {
            BacteMacroFeature.lastTriggeredAt = System.INSTANCE.now();
            BacteMacroFeature.currentCounter = feature.getBacteMacro();
            BacteMacroFeature.primaryActive = true;
            BacteMacroFeature.pendingActive = false;
            BacteMacroFeature.currentActive = false;
        }
    }

    public static void handleBacteDown(BacteMacroFeature feature) {
        if (BacteMacroFeature.primaryActive) {
            recordFightOutcome(feature, true);
            if (!BacteMacroFeature.pendingActive) {
                BacteTuningConfig.INSTANCE.processFightWithout();
            }
        }
    }

    public static void tickLeaveRiftRetry(BacteMacroFeature feature) {
        if (!CooldownTimer.hasElapsedWithDefaults(BacteMacroFeature.cooldownTimer, false, 1, null)) {
            return;
        }
        if (BacteMacroFeature.activeCounter >= 4) {
            feature.handleTextSafe("Couldn't leave the Rift with /warp wizard.");
        } else {
            sendWarpWizardCommand();
        }
    }

    public static void handleColosseumEntryChat(ChatEvent.Receive receive) {
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() != BacteMacroFeature.INSTANCE
            || !BacteMacroFeature.INSTANCE.isTravelling()) {
            return;
        }
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (message.startsWith("You do not have enough time")) {
            BacteMacroFeature.INSTANCE.completeTravel();
            if (MacroLifecycleManager.INSTANCE.getActiveMacro() == BacteMacroFeature.INSTANCE) {
                BacteMacroFeature.INSTANCE.updateBacteMacroPass();
            }
        } else if (message.startsWith("You need to secure ")) {
            BacteMacroFeature.INSTANCE.cancelTravel();
            BacteMacroFeature.INSTANCE.handleTextSafe("A timecharm is missing to get into the Colosseum: " + message);
        }
    }
}
