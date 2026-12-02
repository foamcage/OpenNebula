package zip.nebula.client.feature.combat.weapons.melee;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SortedMap;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeJumpTrajectoryHelper {

    private static final Comparator<StateData> STATE_SCORE_DESCENDING = (left, right) ->
        ComparisonsKt.compareValues(right.getDistance(), left.getDistance());

    private MeleeJumpTrajectoryHelper() {
    }

    public static List<InPlace> buildJumpProfiles(
        PlayerPhysicsSimulator simulator,
        Vec3 targetPos,
        List<Integer> pulseTicks
    ) {
        List footworkPairs = SlayerFootworkController.COMPANION.getItems();
        Pair nearestPair = SlayerFootworkController.COMPANION.resolvePair(
            simulator.getFactorAlt(),
            targetPos.x - simulator.getDistanceSecondary(),
            targetPos.z - simulator.getDistanceInternal(),
            new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
        );
        int centerIndex = footworkPairs.indexOf(nearestPair);
        boolean farHorizontal = WorldUtils.horizontalDistance(simulator.getPosition(), targetPos) > 1.5;

        List<InPlace> builder = CollectionsKt.createListBuilder();
        builder.add(new InPlace(0, 0, false, 0));

        int pairCount = footworkPairs.size();
        for (int delta = -1; delta < 2; delta++) {
            int wrapped = Math.floorMod(centerIndex + delta, pairCount);
            Pair pair = (Pair) footworkPairs.get(wrapped);
            int forward = ((Number) pair.component1()).intValue();
            int strafe = ((Number) pair.component2()).intValue();

            for (int pulse : pulseTicks) {
                builder.add(new InPlace(forward, strafe, false, pulse));
                if (forward > 0) {
                    builder.add(new InPlace(forward, strafe, true, pulse));
                }
            }
            if (farHorizontal && forward > 0) {
                builder.add(new InPlace(forward, strafe, true, 36));
            }
        }
        return CollectionsKt.build(builder);
    }

    public static List<PositionEntry> simulateValidArcs(
        PlayerPhysicsSimulator startPose,
        List<InPlace> profiles,
        boolean avoidHazards,
        Function1 positionAllowed,
        SortedMap<String, Integer> rejectionCounts
    ) {
        List<PositionEntry> validEntries = new ArrayList<>();
        for (InPlace profile : profiles) {
            PositionEntry entry = simulateSingleArc(startPose, profile, avoidHazards, positionAllowed, rejectionCounts);
            if (entry != null) {
                validEntries.add(entry);
            }
        }
        return validEntries;
    }

    public static PositionEntry simulateSingleArc(
        PlayerPhysicsSimulator startPose,
        InPlace profile,
        boolean avoidHazards,
        Function1 positionAllowed,
        SortedMap<String, Integer> rejectionCounts
    ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        PlayerPhysicsSimulator sim = startPose.getPositionPrimary();
        ArrayList<Vec3> eyePath = new ArrayList<>(36);

        for (int tick = 0; tick < 36; tick++) {
            profile.resolveCount(tick).applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();

            String rejection = checkArcStepRejection(tick, startPose, sim, level, avoidHazards, positionAllowed);
            if (rejection != null) {
                recordRejection(rejectionCounts, rejection);
                return null;
            }

            eyePath.add(sim.getPosition().add(0.0, sim.getFactor(), 0.0));
            if (sim.isEnabled()) {
                return new PositionEntry(profile, eyePath, sim.getPosition());
            }
        }

        recordRejection(rejectionCounts, "no landing");
        return null;
    }

    private static String checkArcStepRejection(
        int tick,
        PlayerPhysicsSimulator startPose,
        PlayerPhysicsSimulator sim,
        ClientLevel level,
        boolean avoidHazards,
        Function1 positionAllowed
    ) {
        if (tick == 0 && sim.isEnabled()) {
            return "no takeoff";
        }
        if (startPose.getDistanceAlternate() - sim.getDistanceAlternate() > 3.0) {
            return "drop";
        }
        if (!level.isLoaded(BlockPos.containing(sim.getPosition()))) {
            return "unloaded";
        }
        if (!((Boolean) positionAllowed.invoke(sim.getPosition()))) {
            return "blacklisted";
        }
        if (avoidHazards && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, sim.getBoundingBox())) {
            return "hazard";
        }
        return null;
    }

    private static void recordRejection(SortedMap<String, Integer> rejectionCounts, String reason) {
        int current = rejectionCounts.getOrDefault(reason, 0);
        rejectionCounts.put(reason, current + 1);
    }

    public static PlayerPhysicsSimulator advanceGroundSteps(
        PlayerPhysicsSimulator startPose,
        WalkPathExecutor.Controls controls,
        int ticks,
        boolean avoidHazards,
        Function1 positionAllowed
    ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        PlayerPhysicsSimulator sim = startPose.getPositionPrimary();
        for (int i = 0; i < ticks; i++) {
            controls.applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            boolean validGround = sim.isEnabled() && (Boolean) positionAllowed.invoke(sim.getPosition());
            if (!validGround || (avoidHazards && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, sim.getBoundingBox()))) {
                return null;
            }
        }
        return sim;
    }

    public static List<Vec3> predictTargetOffsets(MobMotionTracker tracker) {
        int horizon = 44;
        ArrayList<Vec3> offsets = new ArrayList<>(horizon);
        for (int tick = 0; tick < horizon; tick++) {
            offsets.add(tracker.predictDampedOffset((double) tick));
        }
        return offsets;
    }

    public static StateData evaluateJumpWindow(
        PositionEntry entry,
        int delayTicks,
        LivingEntity target,
        List<Vec3> predictedOffsets,
        double reach
    ) {
        double reachSq = reach * reach;
        AABB baseBox = target.getBoundingBox();
        int bestStart = 0;
        int bestRun = 0;
        int totalHits = 0;
        int currentRun = 0;

        List<Vec3> eyePoints = entry.getItems();
        for (int i = 0; i < eyePoints.size(); i++) {
            boolean inReach = baseBox.move(predictedOffsets.get(delayTicks + i + 1)).distanceToSqr(eyePoints.get(i)) <= reachSq;
            if (inReach) {
                totalHits++;
                currentRun++;
            } else {
                currentRun = 0;
            }
            if (currentRun > bestRun) {
                bestRun = currentRun;
                bestStart = i - currentRun + 1;
            }
        }

        if (bestRun < 2) {
            return null;
        }

        int unshiftedHits = countStaticBoxHits(baseBox, eyePoints, bestStart, bestStart + bestRun, reachSq);
        double score = (double) Math.min(bestRun, 5)
            + 0.5 * (double) Math.min(totalHits - bestRun, 4)
            + (double) Math.min(unshiftedHits, 5)
            - 0.25 * (double) delayTicks
            - 0.5 * WorldUtils.horizontalDistance(entry.getPosition(), target.position());
        return new StateData(entry, delayTicks, bestStart, bestRun, totalHits, unshiftedHits, score);
    }

    private static int countStaticBoxHits(AABB baseBox, List<Vec3> eyePoints, int startInclusive, int endExclusive, double reachSq) {
        int count = 0;
        IntIterator iterator = RangesKt.until(startInclusive, endExclusive).iterator();
        while (iterator.hasNext()) {
            int idx = iterator.nextInt();
            if (baseBox.distanceToSqr(eyePoints.get(idx)) <= reachSq) {
                if (++count < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return count;
    }

    public static Pair<StateData, Double> selectBestVisiblePlan(
        List<PositionEntry> entries,
        IntRange delayRange,
        LivingEntity target,
        List<Vec3> predictedOffsets,
        double reach,
        List<Double> heightFractions,
        Function1 losFilter
    ) {
        List<StateData> bestPerArc = new ArrayList<>();
        for (PositionEntry entry : entries) {
            StateData bestForEntry = findBestDelayForArc(entry, delayRange, target, predictedOffsets, reach);
            if (bestForEntry != null) {
                bestPerArc.add(bestForEntry);
            }
        }

        for (StateData stateData : CollectionsKt.sortedWith(bestPerArc, STATE_SCORE_DESCENDING)) {
            Double heightFraction = findBestVisibleHeightFraction(
                stateData,
                target,
                predictedOffsets,
                reach,
                heightFractions,
                losFilter
            );
            if (heightFraction != null) {
                return new Pair<>(stateData, heightFraction);
            }
        }
        return null;
    }

    private static StateData findBestDelayForArc(
        PositionEntry entry,
        IntRange delayRange,
        LivingEntity target,
        List<Vec3> predictedOffsets,
        double reach
    ) {
        StateData best = null;
        IntIterator iterator = delayRange.iterator();
        while (iterator.hasNext()) {
            int delay = iterator.nextInt();
            StateData candidate = evaluateJumpWindow(entry, delay, target, predictedOffsets, reach);
            if (candidate != null && (best == null || Double.compare(best.getDistance(), candidate.getDistance()) < 0)) {
                best = candidate;
            }
        }
        return best;
    }

    public static Double findBestVisibleHeightFraction(
        StateData stateData,
        LivingEntity target,
        List<Vec3> predictedOffsets,
        double reach,
        List<Double> heightFractions,
        Function1 losFilter
    ) {
        Double chosenFraction = null;
        int bestVisibleTicks = 1;
        int windowStart = stateData.getPrimaryCount();
        int windowEnd = windowStart + stateData.getSecondaryCount();

        for (double heightFraction : heightFractions) {
            int visibleTicks = countVisibleWindowTicks(
                stateData,
                target,
                predictedOffsets,
                reach,
                heightFraction,
                windowStart,
                windowEnd,
                losFilter
            );
            if (visibleTicks > bestVisibleTicks) {
                chosenFraction = heightFraction;
                bestVisibleTicks = visibleTicks;
            }
        }
        return chosenFraction;
    }

    private static int countVisibleWindowTicks(
        StateData stateData,
        LivingEntity target,
        List<Vec3> predictedOffsets,
        double reach,
        double heightFraction,
        int windowStart,
        int windowEnd,
        Function1 losFilter
    ) {
        int count = 0;
        IntIterator iterator = RangesKt.until(windowStart, windowEnd).iterator();
        while (iterator.hasNext()) {
            int tick = iterator.nextInt();
            AABB movedBox = target.getBoundingBox().move(predictedOffsets.get(stateData.resolveCount(tick)));
            Vec3 center = movedBox.getCenter();
            Vec3 aimPoint = new Vec3(center.x, movedBox.minY + movedBox.getYsize() * heightFraction, center.z);
            Vec3 eyePos = stateData.getNestedState().getItems().get(tick);
            if (AimPointSampler.canReachAimPointDefault(eyePos, movedBox, aimPoint, reach, target, losFilter, null, 64, null)) {
                if (++count < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return count;
    }

    public static int countRemainingAirReachTicks(
        PlayerPhysicsSimulator currentPose,
        int elapsedAirTicks,
        LivingEntity target,
        MobMotionTracker tracker,
        double reach,
        Function1 positionAllowed,
        Function1 inputAtRemainingTick
    ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        PlayerPhysicsSimulator sim = currentPose.getPositionPrimary();
        AABB baseBox = target.getBoundingBox();
        double reachSq = reach * reach;
        int reachableTicks = 0;
        int maxSteps = 36 - elapsedAirTicks;

        for (int step = 0; step < maxSteps; step++) {
            ((WalkPathExecutor.Controls) inputAtRemainingTick.invoke(step)).applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            if (!(Boolean) positionAllowed.invoke(sim.getPosition())
                || JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, sim.getBoundingBox())
                || currentPose.getDistanceAlternate() - sim.getDistanceAlternate() > 3.0) {
                return -1;
            }

            AABB predictedBox = baseBox.move(tracker.predictDampedOffset((double) step + 1.0));
            Vec3 eyePos = sim.getPosition().add(0.0, sim.getFactor(), 0.0);
            if (predictedBox.distanceToSqr(eyePos) <= reachSq) {
                reachableTicks++;
            }
            if (sim.isEnabled()) {
                break;
            }
        }
        return reachableTicks;
    }

    public record InPlace(int count, int primaryCount, boolean enabled, int secondaryCount, String text) {

        public InPlace(int count, int primaryCount, boolean enabled, int secondaryCount) {
            this(count, primaryCount, enabled, secondaryCount, buildLabel(count, primaryCount, enabled, secondaryCount));
        }

        private static String buildLabel(int forward, int strafe, boolean sprint, int pulseTicks) {
            if (pulseTicks == 0) {
                return "in place";
            }
            if (pulseTicks >= 36) {
                return "sprint " + forward + "," + strafe + " held";
            }
            String mode = sprint ? "sprint" : "walk";
            return mode + " " + forward + "," + strafe + " ~" + pulseTicks;
        }

        public String getText() {
            return this.text;
        }

        public WalkPathExecutor.Controls resolveCount(int tick) {
            boolean jump = tick == 0;
            if (tick >= this.secondaryCount) {
                return new WalkPathExecutor.Controls(0, 0, jump, false, false, false, 59, null);
            }
            return new WalkPathExecutor.Controls(this.count, this.primaryCount, jump, this.enabled);
        }
    }

    public record PositionEntry(InPlace nestedState, List<Vec3> items, Vec3 position) {

        public InPlace getNestedState() {
            return this.nestedState;
        }

        public List<Vec3> getItems() {
            return this.items;
        }

        public Vec3 getPosition() {
            return this.position;
        }
    }

    public record StateData(
        PositionEntry nestedState,
        int count,
        int primaryCount,
        int secondaryCount,
        int alternateCount,
        int fallbackCount,
        double distance,
        int extendedCount
    ) {

        public StateData(
            PositionEntry nestedState,
            int count,
            int primaryCount,
            int secondaryCount,
            int alternateCount,
            int fallbackCount,
            double distance
        ) {
            this(
                nestedState,
                count,
                primaryCount,
                secondaryCount,
                alternateCount,
                fallbackCount,
                distance,
                primaryCount + secondaryCount / 2
            );
        }

        public PositionEntry getNestedState() {
            return this.nestedState;
        }

        public int getCount() {
            return this.count;
        }

        public int getPrimaryCount() {
            return this.primaryCount;
        }

        public int getSecondaryCount() {
            return this.secondaryCount;
        }

        public int getAlternateCount() {
            return this.alternateCount;
        }

        public int getFallbackCount() {
            return this.fallbackCount;
        }

        public double getDistance() {
            return this.distance;
        }

        public int resolveCount(int offset) {
            return this.count + offset + 1;
        }
    }
}
