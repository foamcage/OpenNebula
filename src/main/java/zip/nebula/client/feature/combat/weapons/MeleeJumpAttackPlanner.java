package zip.nebula.client.feature.combat.weapons;

import java.util.List;
import java.util.Objects;
import java.util.SortedMap;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.weapons.melee.MeleeJumpTrajectoryHelper;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeJumpAttackPlanner {

    public static final List<Integer> items = CollectionsKt.listOf(new Integer[] { 2, 4 });
    public static final List<Integer> primaryItems = CollectionsKt.listOf(new Integer[] { 1, 4 });
    public static final List<Double> secondaryItems = CollectionsKt.listOf(new Double[] { 0.5, 0.3, 0.15, 0.03 });
    public static final double DISTANCE = Math.cos(Math.toRadians(30.0));

    public final Function1 transformCallback;
    public final Function1 primaryTransformCallback;
    public MeleeJumpTrajectoryHelper.InPlace nestedState;
    public WalkPathExecutor.Controls stateValue;
    public int count;
    public boolean enabled;
    public int primaryCount;
    public double distance;
    public String text;
    public final SortedMap<String, Integer> sortedMap;

    public MeleeJumpAttackPlanner(Function1 transformCallback2, Function1 primaryTransformCallback2) {
        this.transformCallback = transformCallback2;
        this.primaryTransformCallback = primaryTransformCallback2;
        this.distance = secondaryItems.get(0);
        this.sortedMap = MapsKt.sortedMapOf(new Pair[0]);
    }

    public static WalkPathExecutor.Controls invokeWithDefaults(
        MeleeJumpAttackPlanner planner,
        String reason,
        String details,
        int mask,
        Object defaultMarker
    ) {
        String resolvedDetails = (mask & 2) != 0 ? null : details;
        return planner.resolveText(reason, resolvedDetails);
    }

    public static final WalkPathExecutor.Controls resolveTargetAlt(
        WalkPathExecutor.Controls overrideControls,
        MeleeJumpTrajectoryHelper.InPlace profile,
        MeleeJumpAttackPlanner planner,
        int stepOffset
    ) {
        if (overrideControls != null) {
            return overrideControls;
        }
        return profile.resolveCount(planner.count + stepOffset);
    }

    public static final WalkPathExecutor.Controls resolveTarget(WalkPathExecutor.Controls controls, int stepOffset) {
        return controls;
    }

    public static final WalkPathExecutor.Controls resolveTargetPrimary(WalkPathExecutor.Controls controls, int stepOffset) {
        return controls;
    }

    public final double getDistance() {
        return this.distance;
    }

    public final boolean hasState() {
        return this.nestedState != null;
    }

    public final void processTarget() {
        this.enabled = true;
    }

    public final void resetState() {
        this.nestedState = null;
        this.stateValue = null;
        this.count = 0;
        this.enabled = false;
        this.primaryCount = 0;
        this.distance = secondaryItems.get(0);
        this.text = null;
    }

    public final WalkPathExecutor.Controls resolveTargetEntity(
        LivingEntity livingEntity,
        MobMotionTracker mobMotionTracker,
        double reach
    ) {
        MeleeJumpTrajectoryHelper.InPlace activeProfile = this.nestedState;
        if (activeProfile == null) {
            return null;
        }

        this.count++;
        if (RotationController.INSTANCE.isEnabled()) {
            this.primaryCount++;
        }

        if (!MinecraftAccessor.getPlayer().onGround() && this.count < 36) {
            if (this.count % 2 == 0 && !this.enabled) {
                this.steerMidAir(activeProfile, livingEntity, mobMotionTracker, reach - 0.1);
            }
            return this.stateValue != null ? this.stateValue : activeProfile.resolveCount(this.count);
        }

        String summary = formatLandingSummary(activeProfile);
        NebulaChatLogger.logText("Melee Combat", summary);
        this.nestedState = null;
        this.stateValue = null;
        return null;
    }

    public final WalkPathExecutor.Controls resolveTargetEntity(
        LivingEntity livingEntity, MobMotionTracker mobMotionTracker, double reach,
        boolean forceSneak, WalkPathExecutor.Controls currentControls
    ) {
        PlayerPhysicsSimulator startPose = SlayerFootworkController.COMPANION.getPosition();
        if (!this.isWithinJumpRange(startPose, livingEntity, reach)) {
            return invokeWithDefaults(this, "target out of range", null, 2, null);
        }

        boolean avoidHazards = !JumpTrajectorySimulator.INSTANCE.isWorldLevel(MinecraftAccessor.getLevel(), startPose.getBoundingBox());
        this.sortedMap.clear();
        List<MeleeJumpTrajectoryHelper.PositionEntry> validArcs = simulateFromPose(startPose, livingEntity.position(), avoidHazards);
        List<Vec3> predictedOffsets = MeleeJumpTrajectoryHelper.predictTargetOffsets(mobMotionTracker);
        double effectiveReach = reach - 0.1;
        boolean nearlyStationary = startPose.getSecondaryPosition().horizontalDistance() < 0.01;

        MeleeJumpTrajectoryHelper.StateData directPlan = this.selectBestPlan(
            validArcs, new IntRange(0, nearlyStationary ? 6 : 0), livingEntity, predictedOffsets, effectiveReach
        );
        if (directPlan != null) {
            return this.commitOrWaitJump(directPlan, livingEntity, predictedOffsets, new WalkPathExecutor.Controls(forceSneak));
        }

        if (!nearlyStationary && currentControls != null) {
            WalkPathExecutor.Controls delayed = this.tryDelayedStrideJump(
                startPose, currentControls, avoidHazards, livingEntity, predictedOffsets, effectiveReach
            );
            if (delayed != null) {
                return delayed;
            }
        }
        return this.logNoJumpAvailable(startPose, validArcs.size());
    }

    private List<MeleeJumpTrajectoryHelper.PositionEntry> simulateFromPose(
        PlayerPhysicsSimulator pose, Vec3 targetPos, boolean avoidHazards
    ) {
        List<MeleeJumpTrajectoryHelper.InPlace> profiles = MeleeJumpTrajectoryHelper.buildJumpProfiles(pose, targetPos, primaryItems);
        return MeleeJumpTrajectoryHelper.simulateValidArcs(pose, profiles, avoidHazards, this.primaryTransformCallback, this.sortedMap);
    }

    private WalkPathExecutor.Controls tryDelayedStrideJump(
        PlayerPhysicsSimulator startPose, WalkPathExecutor.Controls currentControls,
        boolean avoidHazards, LivingEntity target, List<Vec3> predictedOffsets, double effectiveReach
    ) {
        WalkPathExecutor.Controls groundStride = WalkPathExecutor.Controls.copyWithDefaults(
            currentControls, 0, 0, false, false, false, false, 59, null
        );
        for (int leadTicks : items) {
            PlayerPhysicsSimulator futurePose = MeleeJumpTrajectoryHelper.advanceGroundSteps(
                startPose, groundStride, leadTicks, avoidHazards, this.primaryTransformCallback
            );
            if (futurePose == null) {
                break;
            }
            List<MeleeJumpTrajectoryHelper.PositionEntry> futureArcs = simulateFromPose(futurePose, target.position(), avoidHazards);
            MeleeJumpTrajectoryHelper.StateData delayedState = this.selectBestPlan(
                futureArcs, new IntRange(leadTicks, leadTicks), target, predictedOffsets, effectiveReach
            );
            if (delayedState != null) {
                return this.commitOrWaitJump(delayedState, target, predictedOffsets, groundStride);
            }
        }
        return null;
    }

    private MeleeJumpTrajectoryHelper.StateData selectBestPlan(
        List<MeleeJumpTrajectoryHelper.PositionEntry> arcs,
        IntRange delayRange,
        LivingEntity target,
        List<Vec3> predictedOffsets,
        double effectiveReach
    ) {
        Pair<MeleeJumpTrajectoryHelper.StateData, Double> selected = MeleeJumpTrajectoryHelper.selectBestVisiblePlan(
            arcs,
            delayRange,
            target,
            predictedOffsets,
            effectiveReach,
            secondaryItems,
            this.transformCallback
        );
        if (selected == null) {
            return null;
        }
        this.distance = selected.getSecond();
        return selected.getFirst();
    }

    private WalkPathExecutor.Controls commitOrWaitJump(
        MeleeJumpTrajectoryHelper.StateData plan,
        LivingEntity target,
        List<Vec3> predictedOffsets,
        WalkPathExecutor.Controls waitControls
    ) {
        MeleeJumpTrajectoryHelper.InPlace profile = plan.getNestedState().getNestedState();
        Vec3 aimPoint = target.position()
            .add(predictedOffsets.get(plan.resolveCount(plan.getPrimaryCount())))
            .add(0.0, (double) target.getBbHeight() * this.distance, 0.0);
        Vec3 toTargetDir = aimPoint.subtract(MinecraftAccessor.getPlayer().getEyePosition()).normalize();
        boolean viewAligned = Rotation.COMPANION.getRotationSecondary().getPosition().dot(toTargetDir) >= DISTANCE;

        if (plan.getCount() <= 0 && viewAligned) {
            this.nestedState = profile;
            this.stateValue = null;
            this.count = 0;
            this.enabled = false;
            this.primaryCount = 0;
            this.text = null;
            double landingHorizDist = NebulaRuntime.computeDistance(
                WorldUtils.horizontalDistance(plan.getNestedState().getPosition(), target.position()),
                1
            );
            NebulaChatLogger.logText(
                "Melee Combat",
                "Jump " + profile.getText()
                    + ":" + plan.getSecondaryCount() + "t window from t" + plan.getPrimaryCount()
                    + ", " + plan.getAlternateCount() + "t in all, " + plan.getFallbackCount()
                    + "t sure, lands " + landingHorizDist + " from the target"
            );
            return profile.resolveCount(0);
        }

        String waitReason = viewAligned ? plan.getCount() + "t" : "view turning";
        this.logText(
            "wait " + profile.getText(),
            "Waiting to jump " + profile.getText() + ", " + waitReason + " (" + plan.getSecondaryCount() + "t window)"
        );
        return waitControls;
    }

    private void steerMidAir(
        MeleeJumpTrajectoryHelper.InPlace activeProfile, LivingEntity target, MobMotionTracker tracker, double effectiveReach
    ) {
        PlayerPhysicsSimulator currentPose = SlayerFootworkController.COMPANION.getPosition();
        Vec3 targetPos = target.position();
        Pair towardPair = SlayerFootworkController.COMPANION.resolvePair(
            currentPose.getFactorAlt(), targetPos.x - currentPose.getDistanceSecondary(),
            targetPos.z - currentPose.getDistanceInternal(), new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
        );
        int forward = ((Number) towardPair.component1()).intValue();
        int strafe = ((Number) towardPair.component2()).intValue();

        WalkPathExecutor.Controls currentOverride = this.stateValue;
        int baselineTicks = MeleeJumpTrajectoryHelper.countRemainingAirReachTicks(
            currentPose, this.count, target, tracker, effectiveReach, this.primaryTransformCallback,
            step -> resolveTargetAlt(currentOverride, activeProfile, this, KotlinReflectBridge.unboxInt(step))
        );

        WalkPathExecutor.Controls[] options = new WalkPathExecutor.Controls[] {
            new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null),
            new WalkPathExecutor.Controls(forward, strafe),
            new WalkPathExecutor.Controls(-forward, -strafe)
        };
        applyBestAirSteering(activeProfile, currentPose, target, tracker, effectiveReach, currentOverride, baselineTicks, options);
    }

    private void applyBestAirSteering(
        MeleeJumpTrajectoryHelper.InPlace activeProfile, PlayerPhysicsSimulator currentPose, LivingEntity target,
        MobMotionTracker tracker, double effectiveReach, WalkPathExecutor.Controls currentOverride,
        int baselineTicks, WalkPathExecutor.Controls[] options
    ) {
        WalkPathExecutor.Controls bestOption = null;
        int bestTicks = Integer.MIN_VALUE;
        for (WalkPathExecutor.Controls candidate : options) {
            if (Objects.equals(candidate, currentOverride)) {
                continue;
            }
            int reachTicks = MeleeJumpTrajectoryHelper.countRemainingAirReachTicks(
                currentPose, this.count, target, tracker, effectiveReach, this.primaryTransformCallback,
                step -> resolveTargetPrimary(candidate, KotlinReflectBridge.unboxInt(step))
            );
            if (bestOption == null || reachTicks > bestTicks) {
                bestOption = candidate;
                bestTicks = reachTicks;
            }
        }
        if (bestOption != null && bestTicks >= baselineTicks + 1) {
            this.stateValue = bestOption;
            NebulaChatLogger.logText(
                "Melee Combat",
                "Jump " + activeProfile.getText() + " steered " + bestOption.getForward() + "," + bestOption.getStrafe()
                    + " at t" + this.count + ": " + bestTicks + "t in reach, " + baselineTicks + "t without"
            );
        }
    }

    private String formatLandingSummary(MeleeJumpTrajectoryHelper.InPlace activeProfile) {
        if (this.count == 1) {
            return "Jump " + activeProfile.getText() + " didn't leave the ground";
        }
        String clickNote = this.enabled ? "clicked the target" : "no click on the target";
        return "Jump " + activeProfile.getText()
            + " over after " + this.count + "t, view on it for " + this.primaryCount + "t, " + clickNote;
    }

    private WalkPathExecutor.Controls logNoJumpAvailable(PlayerPhysicsSimulator startPose, int validArcCount) {
        Vec3 pos = startPose.getPosition();
        String reason = "no hop out of " + validArcCount + " has 2t to click in, rejected " + this.sortedMap;
        double x = NebulaRuntime.computeDistance(pos.x, 2);
        double y = NebulaRuntime.computeDistance(pos.y, 2);
        double z = NebulaRuntime.computeDistance(pos.z, 2);
        double speed = NebulaRuntime.computeDistance(startPose.getSecondaryPosition().horizontalDistance(), 2);
        return this.resolveText(reason, "at " + x + " " + y + " " + z + ", speed " + speed);
    }

    private boolean isWithinJumpRange(PlayerPhysicsSimulator startPose, LivingEntity target, double reach) {
        double maxEyePeak = startPose.getDistanceAlternate()
            + 1.62
            + MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer());
        return target.getBoundingBox().minY - maxEyePeak <= reach + 0.5
            && WorldUtils.horizontalDistance(startPose.getPosition(), target.position()) <= reach + 3.0;
    }

    private WalkPathExecutor.Controls resolveText(String reason, String details) {
        String suffix = details != null ? ", " + details : "";
        this.logText(reason, "No jump: " + reason + suffix);
        return null;
    }

    private void logText(String key, String message) {
        if (!Objects.equals(key, this.text)) {
            this.text = key;
            NebulaChatLogger.logText("Melee Combat", message);
        }
    }
}
