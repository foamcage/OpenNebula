package zip.nebula.client.feature.slayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoDodgeController;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.MovePlan;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.MovePriority;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.SpotGoal;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapBatch;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapCandidate;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapGuard;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TimedInput;
import zip.nebula.client.feature.slayer.inferno.InfernoMovementSimulator;
import zip.nebula.client.feature.slayer.inferno.InfernoPlanExecutor;
import zip.nebula.client.feature.slayer.inferno.InfernoTapPlanner;
import zip.nebula.client.feature.slayer.inferno.InfernoWaitController;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class InfernoMover {

    public static final InfernoMover INSTANCE = new InfernoMover();
    public static final IntRange REACH_TAP_TICKS = new IntRange(1, 4);
    public static final IntRange DODGE_TAP_TICKS = new IntRange(1, 3);
    public static final LongRange SETTLE_COOLDOWN_TICKS = new LongRange(3L, 6L);
    public static final ClosedFloatingPointRange<Double> DEMON_RING_RANGE = RangesKt.rangeTo(2.0, 4.0);
    public static final ClosedFloatingPointRange<Double> FORWARD_BAND_RANGE = RangesKt.rangeTo(1.0, 2.1);
    public static final LongRange DEMON_REACTION_TICKS = new LongRange(5L, 20L);
    public static final LongRange PIT_REACTION_TICKS = new LongRange(4L, 8L);
    public static final List<Double> PIT_CARDINAL_RADII = CollectionsKt.listOf(3.0, 2.6);
    public static final List<Pair<Double, Double>> PIT_DIAGONAL_OFFSETS = CollectionsKt.listOf(
        TuplesKt.to(1.4, 1.4),
        TuplesKt.to(-1.4, 1.4),
        TuplesKt.to(-1.4, -1.4),
        TuplesKt.to(1.4, -1.4)
    );
    public static final List<Double> BURN_ESCAPE_RADII = CollectionsKt.listOf(1.5, 2.5);
    public static final Map<InfernoBossController.QuaziiKind, Pair<Double, Double>> DEMON_HITBOX_SIZES = MapsKt.mapOf(
        TuplesKt.to(InfernoBossController.QuaziiKind.QUAZII, TuplesKt.to(0.7, 2.4)),
        TuplesKt.to(InfernoBossController.QuaziiKind.TYPHOEUS, TuplesKt.to(0.6, 1.95))
    );
    public static final WalkPathExecutor.Controls INPUT_BACK = new WalkPathExecutor.Controls(-1);
    public static final WalkPathExecutor.Controls INPUT_LEFT = new WalkPathExecutor.Controls(0, 1, false, false, false, false, 61, null);
    public static final WalkPathExecutor.Controls INPUT_RIGHT = new WalkPathExecutor.Controls(0, -1, false, false, false, false, 61, null);
    public static final WalkPathExecutor.Controls INPUT_FORWARD_LEFT = new WalkPathExecutor.Controls(1, 1);
    public static final WalkPathExecutor.Controls INPUT_FORWARD_RIGHT = new WalkPathExecutor.Controls(1, -1);
    public static final List<WalkPathExecutor.Controls> LATERAL_AND_BACK_INPUTS = CollectionsKt.listOf(
        INPUT_LEFT, INPUT_RIGHT, INPUT_BACK
    );
    public static final List<WalkPathExecutor.Controls> RETREAT_INPUTS = CollectionsKt.listOf(
        INPUT_BACK,
        new WalkPathExecutor.Controls(-1, 1),
        new WalkPathExecutor.Controls(-1, -1),
        INPUT_LEFT,
        INPUT_RIGHT
    );
    public static final List<WalkPathExecutor.Controls> SNEAK_APPROACH_INPUTS;
    public static final WalkPathExecutor.Controls INPUT_JUMP = new WalkPathExecutor.Controls(0, 0, true, false, false, false, 59, null);

    public static MovePlan activePlan;
    public static WalkPathExecutor.Controls lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
    public static final HashMap<MovePriority, Long> modeCooldowns = new HashMap<>();
    public static final HashMap<MovePriority, String> lastFailureLogs = new HashMap<>();
    public static int trackedFocusEntityId = -1;
    public static long focusChangedTick;
    public static long firstFacedFocusTick = -1L;
    public static int outOfReachTicks;
    public static int softReachTicks;
    public static int airborneTargetTicks;
    public static double targetHoverOffset;
    public static double targetHeightAboveFloor;
    public static int tooCloseTicks;
    public static long nextJumpAttackTick;
    public static double lastGroundedY = Double.NaN;
    public static BlockPos currentPitBlock;
    public static long pitEvadeAtTick;
    public static Map<?, ?> lastDemonPositions;
    public static long spotReadyTick = -1L;
    public static long cachedSpotGoalTick = -1L;
    public static SpotGoal cachedSpotGoal;
    public static long reachStalledSinceTick = -1L;
    public static final ArrayDeque<Double> recentFocusDistances = new ArrayDeque<>();
    public static boolean tankingCurrentBeam;
    public static float prevPlayerYaw = Float.NaN;
    public static float prevPlayerPitch;
    public static double cameraTurnSpeed;

    static {
        List<WalkPathExecutor.Controls> base = CollectionsKt.plus(
            CollectionsKt.listOf(new WalkPathExecutor.Controls(1), INPUT_FORWARD_LEFT, INPUT_FORWARD_RIGHT),
            LATERAL_AND_BACK_INPUTS
        );
        List<WalkPathExecutor.Controls> sneakList = new ArrayList<>(base.size());
        for (WalkPathExecutor.Controls controls : base) {
            sneakList.add(WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, true, false, false, 55, null));
        }
        SNEAK_APPROACH_INPUTS = sneakList;
    }

    public final WalkPathExecutor.Controls tickAndComputeInput() {
        return InfernoMoverTasks.tickAndComputeInput(this);
    }

    public final void reset() {
        activePlan = null;
        lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        modeCooldowns.clear();
        lastFailureLogs.clear();
        trackedFocusEntityId = -1;
        focusChangedTick = 0L;
        firstFacedFocusTick = -1L;
        outOfReachTicks = 0;
        softReachTicks = 0;
        airborneTargetTicks = 0;
        tooCloseTicks = 0;
        targetHoverOffset = 0.0;
        nextJumpAttackTick = 0L;
        currentPitBlock = null;
        pitEvadeAtTick = 0L;
        lastDemonPositions = null;
        spotReadyTick = -1L;
        cachedSpotGoalTick = -1L;
        cachedSpotGoal = null;
        reachStalledSinceTick = -1L;
        recentFocusDistances.clear();
        tankingCurrentBeam = false;
        prevPlayerYaw = Float.NaN;
        cameraTurnSpeed = 0.0;
        InfernoWaitController.INSTANCE.updateSecondaryEntry();
    }

    public final void updatePitTracking() {
        BlockPos pos = InfernoHazardTracker.INSTANCE.resolveBlockPos(MinecraftAccessor.getPlayer().getBoundingBox());
        if (!Objects.equals(pos, currentPitBlock)) {
            currentPitBlock = pos;
            pitEvadeAtTick = InfernoBossController.INSTANCE.getTimestamp() + RangesKt.random(PIT_REACTION_TICKS, Random.Default);
        }
    }

    public final Vec3 findSafeMeleeStandSpot(LivingEntity target) {
        return InfernoMoverTasks.findSafeMeleeStandSpot(this, target);
    }

    public final boolean isReachStalled() {
        return activePlan == null
            && reachStalledSinceTick >= 0L
            && InfernoBossController.INSTANCE.getTimestamp() - reachStalledSinceTick >= 30L
            && !this.isFocusApproaching();
    }

    public final boolean isFocusStagnant() {
        return !this.isFocusApproaching() && InfernoBossController.INSTANCE.getTimestamp() - focusChangedTick >= 20L;
    }

    public final boolean canHitInIdealRange(LivingEntity target) {
        return distanceToEntityBoxDefault(this, target, null, 2, null) <= 3.0
            && this.hasLineOfSightToEntity(MinecraftAccessor.getPlayer().getEyePosition(), target);
    }

    public final boolean isWithinMeleeRange(Vec3 vec) {
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (focus == null) {
            return true;
        }
        return this.distanceToEntityBox(focus, vec.add(0.0, 1.62, 0.0)) <= 3.0;
    }

    public final boolean isAirborneOutsideLiquid() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return !player.onGround() && !player.isInLiquid();
    }

    public final boolean hasUrgentHazard() {
        for (MovePriority priority : MovePriority.getEntries()) {
            if (priority.isUrgent() && this.shouldTriggerPriority(priority)) {
                return true;
            }
        }
        return false;
    }

    public final boolean isEntityInHazard(LivingEntity entity) {
        return entity.isInLava() || InfernoHazardTracker.INSTANCE.resolveBlockPos(entity.getBoundingBox()) != null;
    }

    public final boolean isSpotReady() {
        return spotReadyTick >= 0L && InfernoBossController.INSTANCE.getTimestamp() >= spotReadyTick;
    }

    public final boolean checkDemonSpotSafety(Vec3 vec, AABB hitbox, Vec3 quaziiPos) {
        return InfernoMoverTasks.checkDemonSpotSafety(this, vec, hitbox, quaziiPos);
    }

    public final boolean allowsBeamTanking(MovePriority priority) {
        return priority == MovePriority.REACH || !InfernoSlayerFeature.INSTANCE.getDodgeBeam();
    }

    public final boolean canTankOutcome(MovePriority priority, InfernoMovementSimulator.SimulationOutcome outcome) {
        return switch (priority) {
            case PIT -> outcome.isAvoidableHazard();
            case BURN -> Objects.equals(outcome.getFailureReason(), "beam");
            default -> false;
        };
    }

    public final boolean shouldSprint() {
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (focus == null) {
            return true;
        }
        return distanceToEntityBoxDefault(this, focus, null, 2, null) > 6.0;
    }

    public final WalkPathExecutor.Controls createForwardInput() {
        return new WalkPathExecutor.Controls(1, this.shouldSprint());
    }

    public final List<WalkPathExecutor.Controls> getForwardTapInputs() {
        return CollectionsKt.listOf(this.createForwardInput(), INPUT_FORWARD_LEFT, INPUT_FORWARD_RIGHT);
    }

    public final WalkPathExecutor.Controls computeIdleInput() {
        WalkPathExecutor.Controls neutral = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        lastOutputInput = lastOutputInput.getForward() > 0
            ? neutral.resolvePlayerPhysicsSimulator(SlayerFootworkController.COMPANION.getPosition())
            : neutral;
        return lastOutputInput;
    }

    public final boolean activatePlan(MovePlan movePlan, Vec3 target, String description) {
        if (activePlan != null) {
            this.endPlan(activePlan, "preempted by " + movePlan.getPriority());
        }
        activePlan = movePlan;
        lastFailureLogs.remove(movePlan.getPriority());
        if (movePlan.getPriority() == MovePriority.REACH) {
            reachStalledSinceTick = -1L;
        }
        double rx = NebulaRuntime.computeDistance(target.x, 1);
        double rz = NebulaRuntime.computeDistance(target.z, 1);
        String orbSuffix = PowerOrbAreaTracker.INSTANCE.formatText(target);
        NebulaChatLogger.logText("Inferno Mover", movePlan.getPriority() + " to " + rx + ", " + rz + " (" + description + orbSuffix + ")");
        return true;
    }

    public final void endPlan(MovePlan movePlan, String reason) {
        if (activePlan != movePlan) {
            return;
        }
        activePlan = null;
        NebulaChatLogger.logText("Inferno Mover", movePlan.getPriority() + " ended: " + reason);
        if (movePlan.getPriority() == MovePriority.HOP) {
            InfernoWaitController.INSTANCE.updateSecondaryEntry();
        }
    }

    public final void dropPlanWithCooldown(MovePlan movePlan, String reason) {
        modeCooldowns.put(
            movePlan.getPriority(),
            InfernoBossController.INSTANCE.getTimestamp() + this.getModeCooldownTicks(movePlan.getPriority())
        );
        this.endPlan(movePlan, "dropped (" + reason + ")");
    }

    public final boolean commitTapPlan(MovePriority priority, TapCandidate candidate, String description, TapGuard guard) {
        if (candidate.isCrossedBeam()) {
            this.markTankingBeam();
        }
        MovePlan plan = new MovePlan(priority, candidate.getTimedInput(), guard);
        String beamNote = candidate.isCrossedBeam() ? ", through the beam" : "";
        return this.activatePlan(plan, candidate.getEndPosition(), candidate.getTimedInput() + ", " + description + beamNote);
    }

    public final boolean recordTapFailure(MovePriority priority, TapBatch batch) {
        modeCooldowns.put(priority, InfernoBossController.INSTANCE.getTimestamp() + this.getModeCooldownTicks(priority));
        if (priority == MovePriority.REACH && reachStalledSinceTick < 0L) {
            reachStalledSinceTick = InfernoBossController.INSTANCE.getTimestamp();
        }
        List<String> allReasons = new ArrayList<>(batch.getFailures());
        int candidateCount = batch.getCandidates().size();
        for (int i = 0; i < candidateCount; i++) {
            allReasons.add("goal");
        }
        this.logUniqueFailure(priority, "tap", InfernoTapPlanner.summarizeCounts(allReasons));
        return false;
    }

    public final void logUniqueFailure(MovePriority priority, String kind, String detail) {
        if (!Objects.equals(lastFailureLogs.get(priority), detail)) {
            lastFailureLogs.put(priority, detail);
            NebulaChatLogger.logText("Inferno Mover", priority + ": no " + kind + " (" + detail + ")");
        }
    }

    public final void markTankingBeam() {
        if (!tankingCurrentBeam) {
            tankingCurrentBeam = true;
            NebulaChatLogger.logText("Inferno Mover", "BEAM: tanking the rest of this sweep");
        }
    }

    public final long getModeCooldownTicks(MovePriority priority) {
        return priority != MovePriority.BEAM && priority != MovePriority.HOP ? 4L : 2L;
    }

    public final boolean isModeOffCooldown(MovePriority priority) {
        Long readyAt = modeCooldowns.get(priority);
        return (readyAt != null ? readyAt : 0L) <= InfernoBossController.INSTANCE.getTimestamp();
    }

    public final boolean shouldTriggerPriority(MovePriority priority) {
        if (!priority.isUrgent() && InfernoSlayerFeature.INSTANCE.getEntry() != null) {
            return false;
        }
        return switch (priority) {
            case PIT -> currentPitBlock != null
                && (InfernoBossController.INSTANCE.getTimestamp() >= pitEvadeAtTick || this.isPitImminent());
            case BURN -> this.isStandingInFireOrLava();
            case BEAM -> !tankingCurrentBeam
                && !BlazeSlayerInfernoSkipper.INSTANCE.isEnabledPrimary()
                && this.isBeamIncomingSoon(true);
            case HOP -> !BlazeSlayerInfernoSkipper.INSTANCE.isEnabledPrimary()
                && this.isBeamIncomingSoon(false)
                && !InfernoHazardTracker.INSTANCE.isState();
            case BACK -> InfernoPlanExecutor.findTooCloseEntity(tooCloseTicks) != null;
            case SPOT -> {
                SpotGoal goal = this.getCachedSpotGoal();
                yield goal != null && !goal.holds(MinecraftAccessor.getPlayer().position());
            }
            case REACH -> !BlazeSlayerInfernoSkipper.INSTANCE.hasVecHolder()
                && InfernoBossController.INSTANCE.getSecondaryEntries().isEmpty()
                && ((outOfReachTicks >= 2 && (this.isRecentlyFacedFocus() || this.isFocusStationaryOrReceding() || outOfReachTicks >= 30))
                    || softReachTicks >= 8);
        };
    }

    public final boolean executePriorityPlanner(MovePriority priority) {
        return switch (priority) {
            case PIT -> InfernoPlanExecutor.planWalkToBestSpot(this, priority, InfernoTapPlanner.collectPitEscapeSpots(this));
            case BURN -> InfernoPlanExecutor.planWalkToBestSpot(
                this,
                priority,
                InfernoTapPlanner.sortEscapeSpots(this, InfernoTapPlanner.collectBurnEscapeSpots(this), vec -> 0)
            );
            case BEAM -> this.planBeamDodge();
            case HOP -> this.planHopOverBeam();
            case BACK -> InfernoMoverTasks.planBackoffMove(this);
            case SPOT -> InfernoMoverTasks.planSpotPositioning(this);
            case REACH -> InfernoMoverTasks.planReachMove(this);
        };
    }

    private boolean planBeamDodge() {
        List<WalkPathExecutor.Controls> controls = CollectionsKt.listOf(
            INPUT_LEFT, INPUT_RIGHT, INPUT_BACK, this.createForwardInput()
        );
        TapBatch batch = InfernoTapPlanner.evaluateTapBatch(
            this, MovePriority.BEAM, InfernoTapPlanner.buildTimedInputs(controls, DODGE_TAP_TICKS, true)
        );
        TapCandidate best = InfernoTapPlanner.selectBestCandidate(
            batch,
            candidate -> true,
            this::keepsTarget,
            this::outsideOrbDistance
        );
        if (best == null) {
            return this.recordTapFailure(MovePriority.BEAM, batch);
        }
        return this.commitTapPlan(MovePriority.BEAM, best, "clear of the beam", null);
    }

    private boolean planHopOverBeam() {
        InfernoWaitController.MarginState margin = InfernoWaitController.INSTANCE.resolveTimestamp(this.getLookAnchorPosition());
        if (margin == null || !margin.isSecondaryEnabled()) {
            modeCooldowns.put(MovePriority.HOP, InfernoBossController.INSTANCE.getTimestamp() + this.getModeCooldownTicks(MovePriority.HOP));
            return false;
        }
        return this.activatePlan(new MovePlan(MovePriority.HOP), margin.getPosition(), margin.getText());
    }

    public final SpotGoal getCachedSpotGoal() {
        long now = InfernoBossController.INSTANCE.getTimestamp();
        if (cachedSpotGoalTick >= 0L && now - cachedSpotGoalTick < 5L) {
            return cachedSpotGoal;
        }
        cachedSpotGoalTick = now;
        cachedSpotGoal = InfernoTapPlanner.computeNativeSpotGoal(this, true);
        return cachedSpotGoal;
    }

    public final Vec3 getLookAnchorPosition() {
        Vec3 skipVec = BlazeSlayerInfernoSkipper.INSTANCE.getVec();
        if (skipVec != null) {
            return skipVec;
        }
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (focus != null && focus.getBoundingBox() != null) {
            return focus.getBoundingBox().getCenter();
        }
        return InfernoDodgeController.INSTANCE.getPosition();
    }

    public final Vec3 getPrimaryReferencePosition() {
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        if (focus != null) {
            Entity root = focus.getRootVehicle();
            if (root != null && root.position() != null) {
                return root.position();
            }
        }
        Vec3 predicted = InfernoBossController.INSTANCE.getSecondaryEntries().get(InfernoBossController.INSTANCE.getSecondaryCount());
        if (predicted != null) {
            return predicted;
        }
        Vec3 bossPos = InfernoBossController.INSTANCE.getPosition();
        return bossPos != null ? bossPos : MinecraftAccessor.getPlayer().position();
    }

    public final double getReferenceGroundY() {
        return !Double.isNaN(lastGroundedY) ? lastGroundedY : MinecraftAccessor.getPlayer().getY();
    }

    public final boolean isStandingInFireOrLava() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return InfernoHazardTracker.INSTANCE.isBoundingBox(player.getBoundingBox())
            || player.isInLava()
            || MinecraftAccessor.getLevel().getBlockState(BlockPos.containing(player.position())).getBlock() instanceof BaseFireBlock;
    }

    public final boolean isPitImminent() {
        AABB box = MinecraftAccessor.getPlayer().getBoundingBox();
        double timestamp = (double) InfernoBossController.INSTANCE.getTimestamp();
        return InfernoHazardTracker.invokeWithDefaults(
            InfernoHazardTracker.INSTANCE, box, box, timestamp, timestamp + 1.0, null, false, 48, null
        );
    }

    public final boolean isBeamIncomingSoon(boolean includeCurrentSweep) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return InfernoSlayerFeature.INSTANCE.getDodgeBeam()
            && player.onGround()
            && this.ticksUntilBeamHit(player.getBoundingBox(), 6, includeCurrentSweep) <= 6;
    }

    public final int ticksUntilBeamHit(AABB bounds, int maxHorizon, boolean includeCurrentSweep) {
        for (int tick = 1; tick <= maxHorizon; tick++) {
            if (InfernoHazardTracker.INSTANCE.isBoundingBox(bounds, bounds, tick, includeCurrentSweep)) {
                return tick;
            }
        }
        return maxHorizon + 1;
    }

    public final boolean isFacingEntity(LivingEntity entity) {
        float targetYaw = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION, entity.getBoundingBox().getCenter(), null, 2, null
        ).getYaw();
        return Math.abs(Mth.wrapDegrees(targetYaw - MinecraftAccessor.getPlayer().getYRot())) <= 25.0F;
    }

    public final boolean isRecentlyFacedFocus() {
        return firstFacedFocusTick < 0L || InfernoBossController.INSTANCE.getTimestamp() - firstFacedFocusTick < 10L;
    }

    public final boolean isFocusApproaching() {
        if (recentFocusDistances.size() != 6) {
            return false;
        }
        return (recentFocusDistances.first() - recentFocusDistances.last()) / 5.0 > 0.05;
    }

    public final boolean isFocusStationaryOrReceding() {
        return recentFocusDistances.size() == 6 && !this.isFocusApproaching();
    }

    public final boolean isTargetAirborneLong() {
        return airborneTargetTicks > 15;
    }

    public final boolean isTargetInReachFromPlayer(LivingEntity entity) {
        return this.isInReachWithSight(entity, MinecraftAccessor.getPlayer().position());
    }

    public final boolean isInReachWithSight(LivingEntity entity, Vec3 footPos) {
        Vec3 eyePos = footPos.add(0.0, 1.62, 0.0);
        return this.distanceToEntityBox(entity, eyePos) <= 4.5 && this.hasLineOfSightToEntity(eyePos, entity);
    }

    public final boolean hasLineOfSightToEntity(Vec3 eyePos, LivingEntity entity) {
        return this.hasMeleeSightToBox(eyePos, entity.getBoundingBox());
    }

    public final boolean hasMeleeSightToBox(Vec3 eyePos, AABB box) {
        Vec3 dir = box.getCenter().subtract(eyePos).normalize();
        return AimPointSampler.findBestVisiblePointDefault(box, eyePos, 4.5, dir, null, null, 48, null) != null;
    }

    public final boolean hasExtendedSightToBox(Vec3 eyePos, AABB bounds) {
        Vec3 center = bounds.getCenter();
        Vec3[] points = new Vec3[]{
            center,
            new Vec3(center.x, bounds.maxY - 0.2, center.z),
            new Vec3(center.x, bounds.minY + 0.2, center.z)
        };
        for (Vec3 point : points) {
            if (AimPointSampler.canReachAimPointDefault(eyePos, bounds, point, 8.0, null, null, null, 112, null)) {
                return true;
            }
        }
        return false;
    }

    public final boolean isDiagonalBlockAlignment(Vec3 first, Vec3 second) {
        return Math.abs(first.x - second.x) < 1.2 && (first.x < second.x) == (first.z < second.z);
    }

    public final double distanceToEntityBox(LivingEntity entity, Vec3 point) {
        return Math.sqrt(entity.getBoundingBox().distanceToSqr(point));
    }

    public final double keepsTarget(TapCandidate candidate) {
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        return (focus != null && this.isInReachWithSight(focus, candidate.getEndPosition())) ? 0.0 : 1.0;
    }

    public final double outsideOrbDistance(TapCandidate candidate) {
        return PowerOrbAreaTracker.INSTANCE.resolveDistance(candidate.getEndPosition());
    }

    public final String formatTargetTelemetry(LivingEntity entity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double up = NebulaRuntime.computeDistance(targetHeightAboveFloor, 1);
        double dy = NebulaRuntime.computeDistance(entity.getY() - player.getY(), 1);
        double flat = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(player.position(), entity.position()), 1);
        double speed = NebulaRuntime.computeDistance(Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z), 2);
        return "up " + up + ", dy " + dy + ", flat " + flat + ", v " + speed;
    }

    public static double distanceToEntityBoxDefault(InfernoMover mover, LivingEntity entity, Vec3 eyePos, int mask, Object marker) {
        Vec3 resolvedPos = (mask & 2) != 0 ? MinecraftAccessor.getPlayer().getEyePosition() : eyePos;
        return mover.distanceToEntityBox(entity, resolvedPos);
    }

    public static int ticksUntilBeamHitDefault(InfernoMover mover, AABB bounds, int maxHorizon, boolean includeCurrent, int mask, Object marker) {
        boolean resolvedFlag = (mask & 4) != 0 || includeCurrent;
        return mover.ticksUntilBeamHit(bounds, maxHorizon, resolvedFlag);
    }

    public static Vec3 resolveSpotAtDefault(InfernoMover mover, double x, double z, double yOffset, int mask, Object marker) {
        double resolvedOffset = (mask & 4) != 0 ? 0.0 : yOffset;
        return InfernoPlanExecutor.resolveSpotAt(mover, x, z, resolvedOffset);
    }

    public static boolean commitTapPlanDefault(
        InfernoMover mover,
        MovePriority priority,
        TapCandidate candidate,
        String desc,
        TapGuard guard,
        int mask,
        Object marker
    ) {
        TapGuard resolvedGuard = (mask & 8) != 0 ? null : guard;
        return mover.commitTapPlan(priority, candidate, desc, resolvedGuard);
    }

    public static List<TimedInput> buildTimedInputsDefault(
        InfernoMover mover,
        List<WalkPathExecutor.Controls> controls,
        IntRange range,
        boolean groupByTicks,
        int mask,
        Object marker
    ) {
        boolean resolvedGroup = (mask & 4) == 0 && groupByTicks;
        return InfernoTapPlanner.buildTimedInputs(controls, range, resolvedGroup);
    }

    public static boolean isBeamIncomingSoonDefault(InfernoMover mover, boolean includeCurrent, int mask, Object marker) {
        boolean resolvedInclude = (mask & 1) != 0 || includeCurrent;
        return mover.isBeamIncomingSoon(resolvedInclude);
    }

    public static TapCandidate selectBestCandidateDefault(
        InfernoMover mover,
        TapBatch batch,
        Function1<TapCandidate, Boolean> filter,
        Function1<TapCandidate, ? extends Comparable<?>> primaryScore,
        Function1<TapCandidate, ? extends Comparable<?>> secondaryScore,
        int mask,
        Object marker
    ) {
        Function1<TapCandidate, ? extends Comparable<?>> resolvedPrimary = (mask & 2) != 0 ? candidate -> 0.0 : primaryScore;
        Function1<TapCandidate, ? extends Comparable<?>> resolvedSecondary = (mask & 4) != 0 ? candidate -> 0.0 : secondaryScore;
        return InfernoTapPlanner.selectBestCandidate(batch, filter, resolvedPrimary, resolvedSecondary);
    }
}
