package zip.nebula.client.feature.combat.weapons;

import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.ballistics.BowBallisticSolver;
import zip.nebula.client.feature.combat.weapons.ballistics.BowExecutionHelper;
import zip.nebula.client.feature.combat.weapons.ballistics.BowMotionTrackerMath;
import zip.nebula.client.feature.combat.weapons.ballistics.BowStandSpotPlanner;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public class BowWeaponHandler extends CombatStrategy {

    public static final BowWeaponHandler.Companion COMPANION = new BowWeaponHandler.Companion(null);
    public static final double[] FALLBACK_HEIGHT_FRACTIONS = new double[] { 0.9, 0.75, 0.6, 0.45, 0.3, 0.15 };
    public static final double[] FALLBACK_LATERAL_FRACTIONS = new double[] { 0.0, -0.35, 0.35 };
    public static final double[] JUMP_ARC_HEIGHTS = BowMotionTrackerMath.JUMP_ARC_HEIGHTS;
    public static final int JUMP_ARC_PEAK_TICK = BowMotionTrackerMath.JUMP_ARC_PEAK_TICK;

    public final BowWeaponHandler.BowWeaponSettings settings;
    public final InputController.CpsClicker clickScheduler;
    public boolean alternateToLeftClick;
    public boolean holdingUseKey;
    public int holdUseTicks;
    public int releaseGraceTicks;
    public BowWeaponHandler.TargetMotionTracker motionTracker;
    public Vec3 desiredAimOffset;
    public Vec3 smoothedAimOffset;
    public int aimOffsetHoldTicks;
    public int offsetRescanCooldown;
    public BowWeaponHandler.ShotSolution cachedSolution;
    public int ticksWithoutShot;
    public int maxNoShotGraceTicks;
    public boolean standingInPosition;
    public int keepAimingTicks;
    public EntityFollowGoal entityPathTarget;
    public Vec3 cachedStandSpot;
    public LivingEntity cachedStandTarget;
    public int cachedStandTick;
    public List blacklistedAreas;
    public int collisionTicks;
    public boolean usingPathfinder;
    public boolean wasMovingMode;
    public String lastMoveDebugKey;
    public String lastFireDebugKey;

    public BowWeaponHandler() {
        this(null, 1, null);
    }

    public BowWeaponHandler(BowWeaponHandler.BowWeaponSettings settings2) {
        this.settings = settings2;
        this.clickScheduler = new InputController.CpsClicker(9, 12);
        this.maxNoShotGraceTicks = 5;
        this.cachedStandTick = Integer.MIN_VALUE;
        this.blacklistedAreas = CollectionsKt.emptyList();
        this.usingPathfinder = true;
    }

    public BowWeaponHandler(BowWeaponHandler.BowWeaponSettings bowWeaponSettings, int idx, DefaultConstructorMarker defaultMarker) {
        this((idx & 1) != 0
            ? new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
            : bowWeaponSettings
        );
    }

    public static final BowWeaponHandler.Companion getCOMPANION() {
        return COMPANION;
    }

    public static final double[] getJUMP_ARC_HEIGHTS() {
        return JUMP_ARC_HEIGHTS;
    }

    public static final int getJUMP_ARC_PEAK_TICK() {
        return JUMP_ARC_PEAK_TICK;
    }

    public static void releaseUseKeyDefault(BowWeaponHandler handler, boolean immediate, int mask, Object marker) {
        if (marker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: releaseUse");
        }
        BowWeaponHandlerTasks.releaseUseKey(handler, (mask & 1) == 0 && immediate);
    }

    public static final Unit onPathFailed(
        BowWeaponHandler handler, PathfindingEngine.Settings pathSettings, FireVeilController.CombatSettings combatSettings, String reason
    ) {
        return BowWeaponHandlerTasks.onPathFailed(handler, pathSettings, combatSettings, reason);
    }

    public static final Vec3 predictTargetPoint(BowWeaponHandler.TargetMotionTracker tracker, double lead, Vec3 offset, double flight) {
        return tracker.predictPosition(lead + flight).add(offset);
    }

    public static final boolean testTrackedArrowLanding(
        BowWeaponHandler handler, BowWeaponHandler.TargetMotionTracker tracker, double lead, double deflation, Vec3 origin, Vec3 vel, int delay
    ) {
        return BowBallisticSolver.landsOnTrackedTarget(handler, origin, vel, tracker, lead + (double) delay, deflation);
    }

    public static final String formatWaitingLog() {
        return "Waiting for the next click";
    }

    public static final String formatFiringLog() {
        return "Firing";
    }

    public static final String formatNoSpotLog() {
        return "No standing spot has a shot at the target, failing";
    }

    public static final String formatUnsureLog(BowWeaponHandler.TargetMotionTracker tracker) {
        return "Holding fire: the target's way just changed by " + NebulaRuntime.formatText(tracker.getVelocityJitter()) + " blocks a tick";
    }

    public static final String formatMissLog(BowWeaponHandler.ShotSolution shot, boolean useRight, Rotation rightRot, Rotation leftRot) {
        return BowExecutionHelper.formatMissLog(shot, useRight, rightRot, leftRot);
    }

    public static final String formatMoveStateLog(
        BowWeaponHandler.ShotSolution shot, boolean orbBlocked, double dist, BowWeaponHandler handler, boolean sneaking
    ) {
        return BowWeaponHandlerTasks.formatMoveStateLog(shot, orbBlocked, dist, handler, sneaking);
    }

    public static boolean landsOnBoxDefault(
        BowWeaponHandler handler, Vec3 origin, Vec3 vel, AABB bounds, double deflation, int mask, Object marker
    ) {
        if (marker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: landsOn");
        }
        return BowBallisticSolver.landsOnBox(handler, origin, vel, bounds, (mask & 8) != 0 ? 0.0 : deflation);
    }

    public static boolean landsOnTrackedDefault(
        BowWeaponHandler handler, Vec3 origin, Vec3 vel, BowWeaponHandler.TargetMotionTracker tracker, double lead, double deflation, int mask, Object marker
    ) {
        if (marker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: lands");
        }
        return BowBallisticSolver.landsOnTrackedTarget(handler, origin, vel, tracker, lead, (mask & 16) != 0 ? 0.0 : deflation);
    }

    public static boolean arrowsLandDefault(
        BowWeaponHandler handler, Rotation rot, BowWeaponHandler.TargetMotionTracker tracker, String weaponId, boolean spread, int mask, Object marker
    ) {
        if (marker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: arrowsLand");
        }
        return BowBallisticSolver.checkArrowsLand(handler, rot, tracker, weaponId, (mask & 8) != 0 || spread);
    }

    public static final void onPathArrived(Function0 action, PathfindingEngine.Settings settings2) {
        action.invoke();
        Runnable callback = settings2.getCallback();
        if (callback != null) {
            callback.run();
        }
    }

    public static final Unit clearPathfinderFlag(BowWeaponHandler handler) {
        handler.usingPathfinder = false;
        return Unit.INSTANCE;
    }

    public static final Double stepRangeRing(double step, double current) {
        return current + step;
    }

    public static final Vec3 resolveCachedStandSpot(BowWeaponHandler handler, Vec3 fallbackSpot, LivingEntity entity) {
        Vec3 cached = BowWeaponHandlerTasks.getCachedStandSpot(handler, entity);
        return cached != null ? cached : fallbackSpot;
    }

    public static final AABB predictDeflatedBox(BowWeaponHandler.TargetMotionTracker tracker, double lead, double deflation, int tick) {
        return tracker.getBoundingBoxAt(tracker.predictPosition(lead + (double) tick)).deflate(deflation);
    }

    public static final Vec3 constantTargetPoint(Vec3 point, double flightTicks) {
        return point;
    }

    public static final boolean testStaticArrowLanding(
        BowWeaponHandler handler, AABB bounds, double deflation, Vec3 origin, Vec3 vel, int delay
    ) {
        return BowBallisticSolver.landsOnBox(handler, origin, vel, bounds, deflation);
    }

    public static final boolean isWithinMaxRange(BowWeaponHandler handler, double radius) {
        return radius <= handler.settings.getWeaponRange() + 0.01;
    }

    public static final AABB deflateTargetBox(AABB bounds, double deflation, int flightTick) {
        return bounds.deflate(deflation);
    }

    public final BowWeaponHandler.BowWeaponSettings getAimProfile() {
        return this.settings;
    }

    public final Vec3 computeEntityAimPoint(LivingEntity livingEntity) {
        return BowStandSpotPlanner.computeEntityAimPoint(this, livingEntity);
    }

    public final boolean isShotClear(Rotation rotation, BowWeaponHandler.TargetMotionTracker tracker, String weaponId) {
        double speed = BowStats.COMPANION.resolveBowStatsForLabel(weaponId).getSpeed();
        double approxFlight = BowTrajectorySolver.arrowSpawnOriginDefault(BowTrajectorySolver.INSTANCE, null, 1, null)
            .distanceTo(tracker.getInterpolatedPos()) / speed;
        return !BowExecutionHelper.isMotionTooUncertain(this, tracker, BowBallisticSolver.computeLeadTicks(tracker) + approxFlight)
            && BowBallisticSolver.checkArrowsLand(this, rotation, tracker, weaponId, false);
    }

    public final boolean hasClearShotToBox(Vec3 eyeOrigin, Rotation rotation, AABB bounds, String weaponId) {
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyeOrigin);
        BowStats bowStats = BowStats.COMPANION.resolveBowStatsForLabel(weaponId);
        double deflation = BowBallisticSolver.computeInaccuracyDeflation(
            this, bounds.getXsize(), spawnOrigin.distanceTo(bounds.getBottomCenter()), bowStats.getScatter()
        );
        return BowWeaponHandlerTasks.testMultiArrowSpread(
            this, spawnOrigin, rotation, bowStats,
            (origin, vel, delay) -> testStaticArrowLanding(this, bounds, deflation, (Vec3) origin, (Vec3) vel, KotlinReflectBridge.unboxInt(delay))
        );
    }

    @Override
    public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        BowStandSpotPlanner.beginEngagement(this, combatTarget, combatSettings);
    }

    @Override
    public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        return BowStandSpotPlanner.tickEngagement(this, combatTarget, combatSettings);
    }

    @Override
    public void resetStrategy() {
        BowExecutionHelper.resetBowStrategy(this);
    }

    public final String resolveHeldWeaponId() {
        return SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
    }

    public final boolean checkCurrentAimHits(LivingEntity entity, Rotation rotation) {
        return arrowsLandDefault(this, rotation, obtainMotionTracker(entity), resolveHeldWeaponId(), false, 8, null);
    }

    public final BowWeaponHandler.TargetMotionTracker obtainMotionTracker(LivingEntity entity) {
        return BowWeaponHandlerTasks.getOrCreateMotionTracker(this, entity);
    }

    public final Vec3 sampleAimOffset(LivingEntity entity) {
        return BowWeaponHandlerTasks.rollAimOffset(this, entity);
    }

    public final List buildFallbackOffsets(LivingEntity entity, Vec3 referenceOffset) {
        return BowWeaponHandlerTasks.generateFallbackOffsets(this, entity, referenceOffset);
    }

    public final boolean checkExplosiveSplashLine(Vec3 previousPoint, AABB bounds, Vec3 targetOrigin, double maxRadius) {
        return BowWeaponHandlerTasks.hasExplosiveSplashLine(this, previousPoint, bounds, targetOrigin, maxRadius);
    }

    public final boolean evaluateMultiArrowSpread(Vec3 origin, Rotation rotation, BowStats bowStats, Function3 callback) {
        return BowWeaponHandlerTasks.testMultiArrowSpread(this, origin, rotation, bowStats, callback);
    }

    public final boolean checkAdjacentStandableNeighbor(Vec3 pos) {
        return BowWeaponHandlerTasks.hasAdjacentStandableNeighbor(this, pos);
    }

    public final boolean checkFullBoxVisibility(Vec3 eyePos, AABB bounds) {
        return BowWeaponHandlerTasks.hasFullBoxVisibility(this, eyePos, bounds);
    }

    public final boolean checkDirectEyeLine(LivingEntity entity) {
        return BowWeaponHandlerTasks.hasDirectEyeLine(this, entity);
    }

    public final Vec3 obtainCachedStandSpot(LivingEntity entity) {
        return BowWeaponHandlerTasks.getCachedStandSpot(this, entity);
    }

    public final PathfindingEngine.Settings createPathOptions(
        FireVeilController.CombatSettings combatSettings, double radius, boolean sneak, boolean aim, Function0 onArrive
    ) {
        return BowWeaponHandlerTasks.buildPathOptions(this, combatSettings, radius, sneak, aim, onArrive);
    }

    public static final class TargetMotionTracker {

        public final LivingEntity entity;
        public final boolean disableLead;
        public final boolean assumeFlying;
        public final ArrayDeque positionHistory;
        public int lastUpdateTick;
        public int airborneTicks;
        public double lastGroundY;
        public boolean ascending;
        public int ticksSinceMove;
        public int updateIntervalTicks;
        public double velocityJitter;
        public Vec3 estimatedVelocity;

        public TargetMotionTracker(LivingEntity entity2, boolean disableLead2, boolean assumeFlying2) {
            this.entity = entity2;
            this.disableLead = disableLead2;
            this.assumeFlying = assumeFlying2;
            this.positionHistory = new ArrayDeque();
            this.lastUpdateTick = Integer.MIN_VALUE;
            this.lastGroundY = this.entity.getY();
            this.updateIntervalTicks = 3;
            this.estimatedVelocity = Vec3.ZERO;
        }

        public TargetMotionTracker(LivingEntity entity, boolean disableLeadFlag, boolean assumeFlyingFlag, int mask, DefaultConstructorMarker marker) {
            this(entity, (mask & 2) == 0 && disableLeadFlag, (mask & 4) == 0 && assumeFlyingFlag);
        }

        public TargetMotionTracker(LivingEntity entity) {
            this(entity, false, false, 6, null);
        }

        public TargetMotionTracker(LivingEntity entity, boolean disableLeadFlag) {
            this(entity, disableLeadFlag, false, 4, null);
        }

        public final LivingEntity getEntity() {
            return this.entity;
        }

        public final int getTicksSinceMove() {
            return this.ticksSinceMove;
        }

        public final int getUpdateIntervalTicks() {
            return this.updateIntervalTicks;
        }

        public final double getVelocityJitter() {
            return this.velocityJitter;
        }

        public final Vec3 getEstimatedVelocity() {
            return this.estimatedVelocity;
        }

        public final Vec3 getInterpolatedPos() {
            return this.entity.getInterpolation().position();
        }

        public final boolean isFlyingOrNoGravity() {
            return this.assumeFlying || this.entity.isNoGravity() || this.airborneTicks > 20;
        }

        public final void update(int tick) {
            BowMotionTrackerMath.updateTracker(this, tick);
        }

        public final Vec3 predictPosition(double ticksAhead) {
            return BowMotionTrackerMath.predictPosition(this, ticksAhead);
        }

        public final AABB getBoundingBoxAt(Vec3 pos) {
            return this.entity.getBoundingBox().move(pos.subtract(this.entity.position()));
        }
    }

    public enum AimBodyPart {
        AUTO,
        HEAD,
        CHEST,
        FEET;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record ShotSolution(
        int tick,
        LivingEntity entity,
        Rotation solvedRotation,
        Rotation directRotation,
        boolean willHit,
        Vec3 aimOffset,
        Vec3 worldAimPoint,
        double aimToleranceRadius,
        double flightTicks,
        double leadTicks,
        boolean snapRotation
    ) {

        public int getTick() {
            return this.tick;
        }

        public LivingEntity getEntity() {
            return this.entity;
        }

        public Rotation getSolvedRotation() {
            return this.solvedRotation;
        }

        public Rotation getDirectRotation() {
            return this.directRotation;
        }

        public boolean isWillHit() {
            return this.willHit;
        }

        public Vec3 getAimOffset() {
            return this.aimOffset;
        }

        public Vec3 getWorldAimPoint() {
            return this.worldAimPoint;
        }

        public double getAimToleranceRadius() {
            return this.aimToleranceRadius;
        }

        public double getFlightTicks() {
            return this.flightTicks;
        }

        public double getLeadTicks() {
            return this.leadTicks;
        }

        public boolean isSnapRotation() {
            return this.snapRotation;
        }
    }

    public static final class BowWeaponSettings {

        public final double weaponRange;
        public final double minRange;
        public final Function0 useRightClick;
        public final boolean holdRightClick;
        public final Function0 useLeftClick;
        public final BowWeaponHandler.AimBodyPart bodyPartToAim;
        public final boolean dontCountLos;
        public final boolean explosiveArrows;
        public final boolean pointBlank;
        public final boolean preferFullVisibility;
        public final Function0 shouldSneak;
        public final boolean leadTarget;

        public BowWeaponSettings() {
            this(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null);
        }

        public BowWeaponSettings(
            double weaponRange, double minRange, Function0 useRightClick, boolean holdRightClick,
            Function0 useLeftClick, BowWeaponHandler.AimBodyPart bodyPartToAim, boolean dontCountLos,
            boolean explosiveArrows, boolean pointBlank, boolean preferFullVisibility, Function0 shouldSneak, boolean leadTarget
        ) {
            this.weaponRange = weaponRange;
            this.minRange = minRange;
            this.useRightClick = useRightClick;
            this.holdRightClick = holdRightClick;
            this.useLeftClick = useLeftClick;
            this.bodyPartToAim = bodyPartToAim;
            this.dontCountLos = dontCountLos;
            this.explosiveArrows = explosiveArrows;
            this.pointBlank = pointBlank;
            this.preferFullVisibility = preferFullVisibility;
            this.shouldSneak = shouldSneak;
            this.leadTarget = leadTarget;
        }

        public BowWeaponSettings(
            double weaponRangeVal, double minRangeVal, Function0 rightClickFn, boolean holdRightFlag,
            Function0 leftClickFn, BowWeaponHandler.AimBodyPart bodyPart, boolean dontCountLosFlag,
            boolean explosiveFlag, boolean pointBlankFlag, boolean preferVisFlag, Function0 shouldSneakFn,
            boolean leadFlag, int mask, DefaultConstructorMarker defaultMarker
        ) {
            this(
                resolveDouble(mask, 1, weaponRangeVal, 15.0),
                resolveDouble(mask, 2, minRangeVal, 5.0),
                resolveFn(mask, 4, rightClickFn, BowWeaponSettings::defaultUseRightClick),
                (mask & 8) == 0 && holdRightFlag,
                resolveFn(mask, 16, leftClickFn, BowWeaponSettings::defaultShouldSneak),
                resolvePart(mask, 32, bodyPart),
                (mask & 64) == 0 && dontCountLosFlag,
                (mask & 128) == 0 && explosiveFlag,
                (mask & 256) == 0 && pointBlankFlag,
                (mask & 512) == 0 && preferVisFlag,
                resolveFn(mask, 1024, shouldSneakFn, BowWeaponSettings::defaultUseLeftClick),
                (mask & 2048) != 0 || leadFlag
            );
        }

        public BowWeaponSettings(Function0 rightClickFn, Function0 leftClickFn) {
            this(0.0, 0.0, rightClickFn, false, leftClickFn, null, false, false, false, false, null, false, 4075, null);
        }

        public BowWeaponSettings(
            Function0 rightClickFn, Function0 leftClickFn, BowWeaponHandler.AimBodyPart bodyPart, Function0 shouldSneakFn, boolean leadFlag
        ) {
            this(0.0, 0.0, rightClickFn, false, leftClickFn, bodyPart, false, false, false, false, shouldSneakFn, leadFlag, 971, null);
        }

        public BowWeaponSettings(double weaponRangeVal, double minRangeVal, boolean holdRightFlag) {
            this(weaponRangeVal, minRangeVal, null, holdRightFlag, null, null, false, false, false, false, null, false, 4084, null);
        }

        public BowWeaponSettings(Function0 shouldSneakFn) {
            this(0.0, 0.0, null, false, null, null, false, false, false, false, shouldSneakFn, false, 3071, null);
        }

        public BowWeaponSettings(boolean explosiveFlag) {
            this(0.0, 0.0, null, false, null, null, false, explosiveFlag, false, false, null, false, 3967, null);
        }

        public BowWeaponSettings(
            double minRangeVal, Function0 rightClickFn, Function0 leftClickFn, BowWeaponHandler.AimBodyPart bodyPart, boolean dontCountLosFlag, boolean preferVisFlag
        ) {
            this(0.0, minRangeVal, rightClickFn, false, leftClickFn, bodyPart, dontCountLosFlag, false, false, preferVisFlag, null, false, 3465, null);
        }

        public BowWeaponSettings(double weaponRangeVal, Function0 rightClickFn, Function0 leftClickFn, boolean dontCountLosFlag) {
            this(weaponRangeVal, 0.0, rightClickFn, false, leftClickFn, null, dontCountLosFlag, false, false, false, null, false, 4010, null);
        }

        private static double resolveDouble(int mask, int bit, double given, double fallback) {
            return (mask & bit) != 0 ? fallback : given;
        }

        private static Function0 resolveFn(int mask, int bit, Function0 given, Function0 fallback) {
            return (mask & bit) != 0 ? fallback : given;
        }

        private static BowWeaponHandler.AimBodyPart resolvePart(int mask, int bit, BowWeaponHandler.AimBodyPart given) {
            return (mask & bit) != 0 ? BowWeaponHandler.AimBodyPart.AUTO : given;
        }

        private static boolean resolveBool(int mask, int bit, boolean given, boolean fallback) {
            return (mask & bit) != 0 ? fallback : given;
        }

        public static final boolean defaultUseLeftClick() {
            return false;
        }

        public static final boolean defaultUseRightClick() {
            return true;
        }

        public static final boolean defaultShouldSneak() {
            return false;
        }

        public static BowWeaponHandler.BowWeaponSettings copyWithDefaults(
            BowWeaponHandler.BowWeaponSettings base, double weaponRangeVal, double minRangeVal,
            Function0 rightClickFn, boolean holdRightFlag, Function0 leftClickFn, BowWeaponHandler.AimBodyPart bodyPart,
            boolean dontCountLosFlag, boolean explosiveFlag, boolean pointBlankFlag, boolean preferVisFlag,
            Function0 shouldSneakFn, boolean leadFlag, int mask, Object defaultMarker
        ) {
            return base.copy(
                resolveDouble(mask, 1, weaponRangeVal, base.weaponRange),
                resolveDouble(mask, 2, minRangeVal, base.minRange),
                resolveFn(mask, 4, rightClickFn, base.useRightClick),
                resolveBool(mask, 8, holdRightFlag, base.holdRightClick),
                resolveFn(mask, 16, leftClickFn, base.useLeftClick),
                (mask & 32) != 0 ? base.bodyPartToAim : bodyPart,
                resolveBool(mask, 64, dontCountLosFlag, base.dontCountLos),
                resolveBool(mask, 128, explosiveFlag, base.explosiveArrows),
                resolveBool(mask, 256, pointBlankFlag, base.pointBlank),
                resolveBool(mask, 512, preferVisFlag, base.preferFullVisibility),
                resolveFn(mask, 1024, shouldSneakFn, base.shouldSneak),
                resolveBool(mask, 2048, leadFlag, base.leadTarget)
            );
        }

        public final BowWeaponHandler.BowWeaponSettings copy(
            double weaponRangeVal, double minRangeVal, Function0 rightClickFn, boolean holdRightFlag,
            Function0 leftClickFn, BowWeaponHandler.AimBodyPart bodyPart, boolean dontCountLosFlag,
            boolean explosiveFlag, boolean pointBlankFlag, boolean preferVisFlag, Function0 shouldSneakFn, boolean leadFlag
        ) {
            return new BowWeaponHandler.BowWeaponSettings(
                weaponRangeVal, minRangeVal, rightClickFn, holdRightFlag, leftClickFn, bodyPart,
                dontCountLosFlag, explosiveFlag, pointBlankFlag, preferVisFlag, shouldSneakFn, leadFlag
            );
        }

        public final double getWeaponRange() {
            return this.weaponRange;
        }

        public final double getMinRange() {
            return this.minRange;
        }

        public final Function0 getUseRightClick() {
            return this.useRightClick;
        }

        public final boolean isHoldRightClick() {
            return this.holdRightClick;
        }

        public final Function0 getUseLeftClick() {
            return this.useLeftClick;
        }

        public final BowWeaponHandler.AimBodyPart getBodyPartToAim() {
            return this.bodyPartToAim;
        }

        public final boolean isDontCountLos() {
            return this.dontCountLos;
        }

        public final boolean isExplosiveArrows() {
            return this.explosiveArrows;
        }

        public final boolean isPointBlank() {
            return this.pointBlank;
        }

        public final boolean isPreferFullVisibility() {
            return this.preferFullVisibility;
        }

        public final Function0 getShouldSneak() {
            return this.shouldSneak;
        }

        public final boolean isLeadTarget() {
            return this.leadTarget;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof BowWeaponHandler.BowWeaponSettings that)) {
                return false;
            }
            return Double.compare(this.weaponRange, that.weaponRange) == 0
                && Double.compare(this.minRange, that.minRange) == 0
                && Objects.equals(this.useRightClick, that.useRightClick)
                && this.holdRightClick == that.holdRightClick
                && Objects.equals(this.useLeftClick, that.useLeftClick)
                && this.bodyPartToAim == that.bodyPartToAim
                && this.dontCountLos == that.dontCountLos
                && this.explosiveArrows == that.explosiveArrows
                && this.pointBlank == that.pointBlank
                && this.preferFullVisibility == that.preferFullVisibility
                && Objects.equals(this.shouldSneak, that.shouldSneak)
                && this.leadTarget == that.leadTarget;
        }

        @Override
        public int hashCode() {
            int hash = Double.hashCode(this.weaponRange);
            hash = hash * 31 + Double.hashCode(this.minRange);
            hash = hash * 31 + this.useRightClick.hashCode();
            hash = hash * 31 + Boolean.hashCode(this.holdRightClick);
            hash = hash * 31 + this.useLeftClick.hashCode();
            hash = hash * 31 + this.bodyPartToAim.hashCode();
            hash = hash * 31 + Boolean.hashCode(this.dontCountLos);
            hash = hash * 31 + Boolean.hashCode(this.explosiveArrows);
            hash = hash * 31 + Boolean.hashCode(this.pointBlank);
            hash = hash * 31 + Boolean.hashCode(this.preferFullVisibility);
            hash = hash * 31 + this.shouldSneak.hashCode();
            return hash * 31 + Boolean.hashCode(this.leadTarget);
        }

        @Override
        public String toString() {
            return "BowWeaponSettings(weaponRange=" + this.weaponRange
                + ", minRange=" + this.minRange
                + ", useRightClick=" + this.useRightClick
                + ", holdRightClick=" + this.holdRightClick
                + ", useLeftClick=" + this.useLeftClick
                + ", bodyPartToAim=" + this.bodyPartToAim
                + ", dontCountLOS=" + this.dontCountLos
                + ", explosiveArrows=" + this.explosiveArrows
                + ", pointBlank=" + this.pointBlank
                + ", preferFullVisibility=" + this.preferFullVisibility
                + ", shouldSneak=" + this.shouldSneak
                + ", leadTarget=" + this.leadTarget + ")";
        }
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final Double findJumpArcTick(double deltaY, boolean ascending) {
            return BowMotionTrackerMath.findJumpArcTick(deltaY, ascending);
        }

        public final double[] getJumpArcHeights() {
            return BowWeaponHandler.getJUMP_ARC_HEIGHTS();
        }

        public final double sampleJumpArcHeight(double tick) {
            return BowMotionTrackerMath.sampleJumpArcHeight(tick);
        }

        public final int getJumpArcPeakTick() {
            return BowWeaponHandler.getJUMP_ARC_PEAK_TICK();
        }
    }
}
