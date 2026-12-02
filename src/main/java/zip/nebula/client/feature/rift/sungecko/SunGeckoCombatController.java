package zip.nebula.client.feature.rift.sungecko;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.rift.SunGeckoMacroFeature;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;

public final class SunGeckoCombatController {

    public static final SunGeckoCombatController INSTANCE = new SunGeckoCombatController();

    public static final InputController.CpsClicker timedPosition = new InputController.CpsClicker(7, 10);

    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(4, DurationUnit.SECONDS),
        DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        null
    );

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));

    public static SunGeckoCombatController.CombatPhase combatPhase = SunGeckoCombatController.CombatPhase.WAIT;

    public static boolean active;

    public static boolean currentActive;

    public static boolean primaryActive;

    public static boolean secondaryActive;

    public static Long timestamp;

    public static double threshold = 0.9;

    public static SunGeckoCombatController.MoveTrigger moveTrigger;

    public static SunGeckoCombatController.TimedPosition activeTimedPosition;

    public static final double THRESHOLD = Math.cos(Math.toRadians(10.0));

    public static final Set TRACKED_SET;

    public static final List ITEMS;

    public static final List ACTIVE_ITEMS;

    public static final ClosedFloatingPointRange DOUBLE_RANGE = RangesKt.rangeTo(1.0, 2.4);

    public static final ClosedFloatingPointRange ACTIVE_DOUBLE_RANGE = RangesKt.rangeTo(0.0, 0.5);

    public static final ClosedFloatingPointRange CURRENT_DOUBLE_RANGE = RangesKt.rangeTo(0.0, 1.0);

    public static final ClosedFloatingPointRange PRIMARY_DOUBLE_RANGE = RangesKt.rangeTo(2.6, 3.4);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);

    static {
        SunGeckoCombatController.CombatPhase[] waypointPhases = new SunGeckoCombatController.CombatPhase[] {
            SunGeckoCombatController.CombatPhase.WAIT,
            SunGeckoCombatController.CombatPhase.LEAVE_ZONE,
            SunGeckoCombatController.CombatPhase.BRIDGE,
            SunGeckoCombatController.CombatPhase.GRAB,
            SunGeckoCombatController.CombatPhase.ZONE_GRAB
        };
        TRACKED_SET = SetsKt.setOf(waypointPhases);
        ITEMS = CollectionsKt.listOf(new Double[] { 0.15, 0.55, 0.9 });
        SunGeckoHelperFeature.ArenaBuffType[] escapeBuffTypes = new SunGeckoHelperFeature.ArenaBuffType[] {
            SunGeckoHelperFeature.ArenaBuffType.COMBO,
            SunGeckoHelperFeature.ArenaBuffType.SPEED
        };
        ACTIVE_ITEMS = CollectionsKt.listOf(escapeBuffTypes);
    }

    public static void handleSunGeckoCombatController(
        SunGeckoCombatController controller,
        SunGeckoHelperFeature.ArenaBuffOrb orb,
        SunGeckoArenaNavigator.RouteMode routeMode,
        int mask,
        Object marker
    ) {
        if ((mask & 2) != 0) {
            routeMode = SunGeckoArenaNavigator.RouteMode.SAFE;
        }
        controller.moveToGrabOrb(orb, routeMode);
    }

    public static final Unit handleGeckoCombat(int slot) {
        if (SunGeckoHelperFeature.INSTANCE.isGeckoMacro()) {
            InputController.INSTANCE.rightClick();
        }
        HotbarSlotStack.INSTANCE.processCount(slot, "sungecko-ice");
        return Unit.INSTANCE;
    }

    public static final double resolveRemotePlayer(RemotePlayer remotePlayer, BlockPos pos, double baseScore) {
        if (baseScore < 6.0 && !SunGeckoCombatHelper.hasTileAimLine(INSTANCE.resolveArenaMap(), pos, remotePlayer)) {
            return baseScore + 6.0;
        }
        return baseScore;
    }

    public final boolean hasGeckoCombat() {
        return timestamp != null;
    }

    public final void updateGeckoCombat() {
        SunGeckoArenaMap arenaMap = this.resolveArenaMap();
        if (arenaMap == null || SunGeckoHelperFeature.INSTANCE.isActive()) {
            SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
            return;
        }
        if (!HotbarSlotStack.INSTANCE.isText("sungecko")) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, SunGeckoMacroFeature.INSTANCE.getCounter(), "sungecko", null, 4, null);
        }
        RemotePlayer rawGecko = SunGeckoHelperFeature.INSTANCE.getRemotePlayer();
        RemotePlayer gecko = rawGecko != null && arenaMap.getCell().inflate(1.0).contains(rawGecko.position()) ? rawGecko : null;
        active = gecko != null && this.isInMeleeRange(gecko, active ? 0.2 : 0.6);
        currentActive = gecko != null && this.isInPressRange(gecko, currentActive ? 5.0 : 4.0);
        SunGeckoCombatHelper.refreshHolyIceSchedule();
        this.updateCombatMovement(gecko);
        secondaryActive = this.shouldLookAtWaypoint();
        boolean dashingWithLeech = this.tickLeechDash();
        if (!dashingWithLeech) {
            this.updateCombatRotation(gecko);
        }
        if (SunGeckoCombatHelper.shouldCastHolyIce(active && !dashingWithLeech)) {
            SunGeckoCombatHelper.castHolyIce();
        }
    }

    public final void updateGeckoCombatNow() {
        RemotePlayer gecko = SunGeckoHelperFeature.INSTANCE.getRemotePlayer();
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (gecko != null && hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() == gecko) {
            timedPosition.tickLeftClick();
            return;
        }
        timedPosition.reset();
    }

    public final void updateGeckoCombatSafe() {
        combatPhase = SunGeckoCombatController.CombatPhase.WAIT;
        active = false;
        currentActive = false;
        primaryActive = false;
        secondaryActive = false;
        timestamp = null;
        threshold = 0.9;
        moveTrigger = null;
        activeTimedPosition = null;
        timedPosition.reset();
        SunGeckoArenaNavigator.INSTANCE.resetNavigationState();
        HotbarSlotStack.INSTANCE.applyText("sungecko");
        RotationController.INSTANCE.stopIfRunning();
    }

    private SunGeckoArenaMap resolveArenaMap() {
        return SunGeckoHelperFeature.INSTANCE.getSunGeckoArenaMap();
    }

    private void updateCombatMovement(RemotePlayer gecko) {
        BlockPos playerNode = SunGeckoArenaNavigator.INSTANCE.getPlayerArenaNode();
        if (playerNode != null) {
            primaryActive = primaryActive
                ? !SunGeckoArenaNavigator.INSTANCE.isTileCompletelyClear(playerNode)
                : SunGeckoArenaNavigator.isTileDangerousDefault(SunGeckoArenaNavigator.INSTANCE, playerNode, 0, 2, null);
        }
        if (primaryActive) {
            if (playerNode != null) {
                combatPhase = SunGeckoCombatController.CombatPhase.LEAVE_ZONE;
                SunGeckoArenaNavigator.INSTANCE.escapeToClearTile(playerNode);
            }
            return;
        }
        if (gecko == null) {
            this.handleWaitingForGecko();
            return;
        }
        SunGeckoHelperFeature.ArenaBuffOrb comboOrb = SunGeckoCombatHelper.selectComboOrb(this.resolveArenaMap(), gecko, active);
        if (comboOrb != null) {
            handleSunGeckoCombatController(INSTANCE, comboOrb, null, 2, null);
        } else if (this.isAirborneTankPhase(gecko)) {
            this.handleTankPhase(gecko);
        } else if (currentActive) {
            this.handlePressPhase(gecko);
        } else {
            this.handleApproachPhase(gecko);
        }
    }

    private void handleWaitingForGecko() {
        combatPhase = SunGeckoCombatController.CombatPhase.WAIT;
        SunGeckoHelperFeature.ArenaBuffOrb comboOrb = SunGeckoCombatHelper.selectComboOrb(this.resolveArenaMap(), null, active);
        if (comboOrb != null) {
            this.handleBridgeToOrb(comboOrb);
            return;
        }
        Vec3 spawnTarget = SunGeckoHelperFeature.INSTANCE.getTargetPosition();
        if (spawnTarget == null) {
            SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
        } else {
            SunGeckoArenaNavigator.moveToTargetRangeDefault(SunGeckoArenaNavigator.INSTANCE, spawnTarget, DOUBLE_RANGE, null, false, null, 28, null);
        }
    }

    private void handleBridgeToOrb(SunGeckoHelperFeature.ArenaBuffOrb orb) {
        combatPhase = SunGeckoCombatController.CombatPhase.BRIDGE;
        Integer comboTicks = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
        int remaining = comboTicks != null ? comboTicks : 0;
        if (remaining > 40) {
            SunGeckoArenaNavigator.moveToTargetRangeDefault(
                SunGeckoArenaNavigator.INSTANCE, orb.getArmorStand().position(), PRIMARY_DOUBLE_RANGE, null, false, null, 28, null
            );
        } else {
            handleSunGeckoCombatController(this, orb, null, 2, null);
        }
    }

    private void moveToGrabOrb(SunGeckoHelperFeature.ArenaBuffOrb orb, SunGeckoArenaNavigator.RouteMode routeMode) {
        combatPhase = routeMode == SunGeckoArenaNavigator.RouteMode.CLEAR
            ? SunGeckoCombatController.CombatPhase.ZONE_GRAB
            : SunGeckoCombatController.CombatPhase.GRAB;
        SunGeckoArenaNavigator.moveToTargetRangeDefault(
            SunGeckoArenaNavigator.INSTANCE, orb.getArmorStand().position(), CURRENT_DOUBLE_RANGE, routeMode, false, null, 24, null
        );
    }

    private void handlePressPhase(RemotePlayer gecko) {
        boolean enteringPress = combatPhase != SunGeckoCombatController.CombatPhase.PRESS;
        combatPhase = SunGeckoCombatController.CombatPhase.PRESS;
        if (!MinecraftAccessor.getPlayer().onGround()) {
            if (enteringPress) {
                SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
            }
            return;
        }
        if (this.shouldCounterKnockbackJump()) {
            SunGeckoArenaNavigator.INSTANCE.holdForwardMovement(true, true);
        } else if (WorldUtils.horizontalDistance(gecko.position(), MinecraftAccessor.getPlayer().position()) < 0.6) {
            SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
        } else {
            SunGeckoArenaNavigator.INSTANCE.holdForwardMovement(false, !active);
        }
    }

    private boolean shouldCounterKnockbackJump() {
        Vec3 knockbackVec = SunGeckoHelperFeature.INSTANCE.getActiveTargetPosition();
        Long knockbackTick = SunGeckoHelperFeature.INSTANCE.getCurrentTimestamp();
        if (knockbackVec == null || knockbackTick == null || knockbackTick != MinecraftAccessor.getLevel().getGameTime()) {
            return false;
        }
        Vec3 horizontalVel = new Vec3(knockbackVec.x, 0.0, knockbackVec.z);
        if (horizontalVel.length() < 0.2) {
            return false;
        }
        Vec3 lookDir = Vec3.directionFromRotation(0.0F, MinecraftAccessor.getPlayer().getYRot());
        return horizontalVel.normalize().dot(lookDir) <= -0.7 && Random.Default.nextDouble() < 0.8;
    }

    private boolean isAirborneTankPhase(RemotePlayer gecko) {
        if (SunGeckoHelperFeature.INSTANCE.getEntity() != null) {
            return true;
        }
        Long airborneStart = SunGeckoHelperFeature.INSTANCE.getTimestamp();
        if (airborneStart == null) {
            return false;
        }
        return MinecraftAccessor.getLevel().getGameTime() - airborneStart < 140L && !gecko.onGround();
    }

    private void handleTankPhase(RemotePlayer gecko) {
        boolean wasZoneGrabbing = combatPhase == SunGeckoCombatController.CombatPhase.ZONE_GRAB;
        combatPhase = SunGeckoCombatController.CombatPhase.TANK;
        BlockPos geckoFloorNode = this.resolveArenaMap().resolveBlockPosAlt(gecko.position());
        if (geckoFloorNode == null) {
            this.handleApproachPhase(gecko);
            return;
        }
        boolean onGround = MinecraftAccessor.getPlayer().onGround();
        boolean canJumpHit = onGround && !active && SunGeckoCombatHelper.canReachByJumping(gecko);
        boolean checkEscapeOrb = onGround
            ? !active && !canJumpHit && SunGeckoArenaNavigator.INSTANCE.isHazardImminent(geckoFloorNode)
            : wasZoneGrabbing;
        if (checkEscapeOrb) {
            SunGeckoHelperFeature.ArenaBuffOrb escapeOrb = SunGeckoCombatHelper.selectEscapeZoneOrb(this.resolveArenaMap(), geckoFloorNode);
            if (escapeOrb != null) {
                this.moveToGrabOrb(escapeOrb, SunGeckoArenaNavigator.RouteMode.CLEAR);
                return;
            }
        }
        boolean atGeckoTile = Objects.equals(SunGeckoArenaNavigator.INSTANCE.getPlayerArenaNode(), geckoFloorNode);
        if (!atGeckoTile) {
            SunGeckoArenaNavigator.moveToTargetRangeDefault(
                SunGeckoArenaNavigator.INSTANCE,
                this.resolveArenaMap().resolvePosition(geckoFloorNode),
                ACTIVE_DOUBLE_RANGE,
                null,
                !active,
                null,
                20,
                null
            );
            if (!SunGeckoArenaNavigator.INSTANCE.getCurrentPath().isEmpty()) {
                return;
            }
        }
        boolean shouldLeechUp = atGeckoTile && onGround && !active && !canJumpHit && isComboLowForTankLeech();
        Vec3 leechDir = shouldLeechUp ? SunGeckoCombatHelper.resolveTankLeechDirection(gecko) : null;
        SunGeckoArenaNavigator.INSTANCE.stopMovement(canJumpHit, leechDir);
    }

    private static boolean isComboLowForTankLeech() {
        Integer comboTicks = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
        return comboTicks != null && new IntRange(0, 40).contains(comboTicks.intValue());
    }

    private void handleApproachPhase(RemotePlayer gecko) {
        combatPhase = SunGeckoCombatController.CombatPhase.APPROACH;
        SunGeckoArenaNavigator.moveToTargetRangeDefault(
            SunGeckoArenaNavigator.INSTANCE,
            gecko.position(),
            DOUBLE_RANGE,
            null,
            !active,
            (pos, number) -> SunGeckoCombatController.resolveRemotePlayer(gecko, (BlockPos) pos, KotlinReflectBridge.unboxDouble(number)),
            4,
            null
        );
    }

    private boolean tickLeechDash() {
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        if (activeTimedPosition != null) {
            SunGeckoCombatController.TimedPosition castRecord = activeTimedPosition;
            Long lastTeleportTick = SunGeckoHelperFeature.INSTANCE.getActiveTimestamp();
            boolean teleportConfirmed = lastTeleportTick != null && lastTeleportTick > castRecord.getLastTimestamp();
            if (!teleportConfirmed && gameTime - castRecord.getLastTimestamp() <= 20L) {
                this.aimDashDirection(castRecord.getTargetPosition());
                return true;
            }
            activeTimedPosition = null;
        }
        Vec3 dashDir = SunGeckoArenaNavigator.INSTANCE.getPendingLeechDirection();
        Integer leechSlot = SunGeckoArenaNavigator.INSTANCE.findAspectOfTheLeechSlot();
        if (dashDir == null || leechSlot == null) {
            HotbarSlotStack.INSTANCE.applyText("sungecko-leech");
            return false;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, leechSlot, "sungecko-leech", null, 4, null);
        if (KotlinStdlib.durationCompare(activeTimeoutTimer.getRemainingDuration(), TIMEOUT_DURATION) > 0) {
            return false;
        }
        if (this.aimDashDirection(dashDir).isStatePrimary()
            && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == leechSlot
            && CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
            activeTimedPosition = new SunGeckoCombatController.TimedPosition(dashDir, gameTime);
            FailsafeWarpDetector.INSTANCE.setCooldownTimer(1500L);
            InputController.INSTANCE.rightClick();
            activeTimeoutTimer.reset();
            SunGeckoArenaNavigator.INSTANCE.clearCommittedLeech();
        }
        return true;
    }

    private boolean shouldLookAtWaypoint() {
        int remainingSteps = SunGeckoArenaNavigator.INSTANCE.getRemainingSteps();
        return TRACKED_SET.contains(combatPhase) && remainingSteps > 2 && (secondaryActive || remainingSteps >= 4);
    }

    private void updateCombatRotation(RemotePlayer gecko) {
        Vec3 moveTarget = SunGeckoArenaNavigator.INSTANCE.getCurrentMoveTarget();
        if (secondaryActive && moveTarget != null) {
            this.aimAtPosition(
                moveTarget.add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0),
                SunGeckoCombatController.MoveTrigger.WAYPOINT
            );
            return;
        }
        if (gecko != null) {
            SunGeckoCombatHelper.aimAtGecko(gecko);
            return;
        }
        Vec3 spawnTarget = SunGeckoHelperFeature.INSTANCE.getTargetPosition();
        if (spawnTarget != null) {
            this.aimAtPosition(spawnTarget.add(0.0, 1.6, 0.0), SunGeckoCombatController.MoveTrigger.SPAWN);
        }
    }

    private RotationHandle aimAtPosition(Vec3 target, SunGeckoCombatController.MoveTrigger trigger) {
        RotationHandle handle = RotationController.INSTANCE.computeRotationHandle(
            new PositionAim(target, 0.5),
            SunGeckoMacroFeature.INSTANCE.getRotationOptions(),
            trigger != moveTrigger
        );
        moveTrigger = trigger;
        return handle;
    }

    private RotationHandle aimDashDirection(Vec3 direction) {
        return this.aimAtPosition(
            MinecraftAccessor.getPlayer().getEyePosition().add(direction.scale(8.0)),
            SunGeckoCombatController.MoveTrigger.DASH
        );
    }

    private boolean isInMeleeRange(RemotePlayer gecko, double rangeBuffer) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        double reach = MinecraftAccessor.getPlayer().entityInteractionRange() - rangeBuffer;
        return gecko.getBoundingBox().distanceToSqr(eyePos) <= reach * reach
            && SunGeckoCombatHelper.hasClearAimLine(eyePos, gecko, threshold);
    }

    private boolean isInPressRange(RemotePlayer gecko, double maxRange) {
        return gecko.getBoundingBox().distanceToSqr(MinecraftAccessor.getPlayer().getEyePosition()) <= maxRange * maxRange
            && SunGeckoArenaNavigator.INSTANCE.hasWalkableLineOfSight(
                MinecraftAccessor.getPlayer().position(),
                gecko.position(),
                SunGeckoArenaNavigator.RouteMode.SAFE
            );
    }

    public record TimedPosition(Vec3 targetPosition, long lastTimestamp) {
        public Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }

    public enum CombatPhase {
        WAIT,
        LEAVE_ZONE,
        BRIDGE,
        GRAB,
        ZONE_GRAB,
        TANK,
        PRESS,
        APPROACH;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum MoveTrigger {
        WAYPOINT,
        DASH,
        SPAWN;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
