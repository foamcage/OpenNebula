package zip.nebula.client.feature.slayer.voidgloom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.TerrainClearanceAnalyzer;

public final class VoidgloomLaserHopEvaluator {
    private VoidgloomLaserHopEvaluator() {
    }

    public static boolean isAnyLaserTouching(List<VoidgloomLaserTracker.PrimaryStateData> lasers, Vec3 pos, long tick) {
        if (lasers instanceof Collection<?> col && col.isEmpty()) {
            return false;
        }
        for (VoidgloomLaserTracker.PrimaryStateData laser : lasers) {
            if (VoidgloomLaserTracker.PrimaryStateData.invokeWithDefaults(laser, pos.x, pos.z, pos.y, tick, 0.0, 16, null)) {
                return true;
            }
        }
        return false;
    }

    public static int countTouchingTicks(
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLandingPlanner.StateSnapshot trajectory,
        int ticksToCheck
    ) {
        List<Vec3> positions = trajectory.getItems();
        if (positions.isEmpty() || ticksToCheck <= 0) {
            return 0;
        }
        int lastIdx = positions.size() - 1;
        long baseTick = ServerTickClock.INSTANCE.getTimestampAlt();
        int count = 0;
        for (int t = 0; t < ticksToCheck; t++) {
            Vec3 pos = positions.get(Math.min(t, lastIdx));
            if (isAnyLaserTouching(lasers, pos, baseTick + (long) t)) {
                count++;
            }
        }
        return count;
    }

    public static int computeCandidateHorizon(VoidgloomLandingPlanner.Candidate candidate) {
        return candidate.isJump() ? 44 : candidate.getPulse() + 12;
    }

    public static StateSnapshot projectLaserTrajectory(VoidgloomLaserTracker.PrimaryStateData laser, List<Vec3> path) {
        int n = path.size();
        double[] angles = new double[n];
        double[] radii = new double[n];
        boolean[] verticalMatch = new boolean[n];
        for (int i = 0; i < n; i++) {
            Vec3 vec = path.get(i);
            double dist = laser.computeDistance(vec.x, vec.z);
            angles[i] = laser.computeDistancePrimary(vec.x, vec.z);
            radii[i] = laser.computeDistance(dist);
            verticalMatch[i] = laser.isDistance(dist, vec.y);
        }
        return new StateSnapshot(angles, radii, verticalMatch);
    }

    public static boolean doesTrajectoryTouchLaser(
        VoidgloomLaserTracker.PrimaryStateData laser,
        StateSnapshot projection,
        long startTick
    ) {
        double[] angles = projection.getAmountArray();
        double[] radii = projection.getSecondaryAmountArray();
        boolean[] vertical = projection.getEnabledArray();
        for (int i = 0; i < angles.length; i++) {
            if (vertical[i]
                && VoidgloomLaserTracker.PrimaryStateData.invokeWithDefaults(laser, angles[i], radii[i], startTick + (long) i, 0.0, 8, null)) {
                return true;
            }
        }
        return false;
    }

    public static BossHiddenState probeLandingClearance(Vec3 pos, VoidgloomLaserTracker.PrimaryStateData refLaser) {
        double rayAngle = Math.toRadians(refLaser.computeDistancePrimary(pos.x, pos.z)) - (Math.PI / 2.0);
        TerrainClearanceAnalyzer.RayProbeResult probe = TerrainClearanceAnalyzer.INSTANCE.probeRay(pos.x, pos.z, pos.y, rayAngle, 3.0);
        boolean bossVisible = VoidgloomLandingPlanner.INSTANCE.canHandlePosition(
            pos.add(0.0, 1.62, 0.0),
            VoidgloomBossTracker.INSTANCE.getEnderMan().position()
        );
        return new BossHiddenState(
            refLaser.computeDistance(pos.x, pos.z),
            TerrainClearanceAnalyzer.INSTANCE.getFootprintHeadroom(pos.x, pos.z, pos.y, 8.0),
            probe.getDistance(),
            TerrainClearanceAnalyzer.INSTANCE.getOpennessRatio(pos.x, pos.z, pos.y),
            bossVisible
        );
    }

    public static Key buildCacheKey(
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        VoidgloomLaserTracker.PrimaryStateData dueLaser,
        VoidgloomLaserTracker.PrimaryStateData centerLaser
    ) {
        return new Key(
            MathKt.roundToLong(sim.getDistanceSecondary() * 1000.0),
            MathKt.roundToLong(sim.getDistanceAlternate() * 1000.0),
            MathKt.roundToLong(sim.getDistanceInternal() * 1000.0),
            MathKt.roundToLong(sim.getFactorAlt() * 10.0F),
            MathKt.roundToLong(gazeTarget.x * 100.0),
            MathKt.roundToLong(gazeTarget.z * 100.0),
            MathKt.roundToLong(dueLaser.getDistance() * 100.0),
            MathKt.roundToLong(dueLaser.getPrimaryDistance() * 100.0),
            MathKt.roundToLong(centerLaser.getDistance() * 100.0),
            MathKt.roundToLong(centerLaser.getPrimaryDistance() * 100.0)
        );
    }

    @SuppressWarnings("unchecked")
    public static List<AltStateSnapshot> buildEvaluatedHops(
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        VoidgloomLaserTracker.PrimaryStateData dueLaser,
        VoidgloomLaserTracker.PrimaryStateData centerLaser
    ) {
        List<VoidgloomLandingPlanner.Candidate> candidates = buildDirectionalHopCandidates(sim, dueLaser);
        List<AltStateSnapshot> results = new ArrayList<>(candidates.size());
        for (VoidgloomLandingPlanner.Candidate candidate : candidates) {
            results.add(simulateHopCandidate(sim, gazeTarget, candidate, centerLaser));
        }
        return results;
    }

    @SuppressWarnings("unchecked")
    private static List<VoidgloomLandingPlanner.Candidate> buildDirectionalHopCandidates(
        PlayerPhysicsSimulator sim,
        VoidgloomLaserTracker.PrimaryStateData dueLaser
    ) {
        List<Pair<Integer, Integer>> dirs = VoidgloomLandingPlanner.INSTANCE.getItems();
        double laserBearing = dueLaser.computeDistancePrimary(sim.getDistanceSecondary(), sim.getDistanceInternal());
        int rawIdx = MathKt.roundToInt(((double) sim.getFactorAlt() - laserBearing - 180.0) / 45.0);
        int dirCount = dirs.size();
        int mod = rawIdx % dirCount;
        int mainIdx = mod < 0 ? mod + dirCount : mod;

        Pair<Integer, Integer> mainDir = dirs.get(mainIdx);
        Pair<Integer, Integer> nextDir = dirs.get((mainIdx + 1) % dirCount);
        Pair<Integer, Integer> prevDir = dirs.get((mainIdx + dirCount - 1) % dirCount);

        return CollectionsKt.listOf(new VoidgloomLandingPlanner.Candidate[]{
            new VoidgloomLandingPlanner.Candidate(mainDir.component1(), mainDir.component2(), false, 8, true),
            new VoidgloomLandingPlanner.Candidate(mainDir.component1(), mainDir.component2(), false, 14, true),
            new VoidgloomLandingPlanner.Candidate(nextDir.component1(), nextDir.component2(), false, 10, true),
            new VoidgloomLandingPlanner.Candidate(prevDir.component1(), prevDir.component2(), false, 10, true),
            new VoidgloomLandingPlanner.Candidate(0, 0, false, 0, true)
        });
    }

    @SuppressWarnings("unchecked")
    private static AltStateSnapshot simulateHopCandidate(
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        VoidgloomLandingPlanner.Candidate candidate,
        VoidgloomLaserTracker.PrimaryStateData centerLaser
    ) {
        VoidgloomLandingPlanner.StateSnapshot snapshot = VoidgloomLandingPlanner.invokeWithDefaults(
            VoidgloomLandingPlanner.INSTANCE,
            sim,
            gazeTarget,
            44,
            tick -> candidate.resolveJump(KotlinReflectBridge.unboxInt(tick)),
            null,
            16,
            null
        );
        if (snapshot.getText() != null) {
            return new AltStateSnapshot(candidate, null, null, snapshot.getText());
        }
        List<Boolean> groundedFlags = snapshot.getSecondaryItems();
        if (groundedFlags.get(0)) {
            return new AltStateSnapshot(candidate, null, null, "no takeoff");
        }
        List<Vec3> path = snapshot.getItems();
        int landingIdx = -1;
        for (int i = 1; i < path.size(); i++) {
            if (groundedFlags.get(i)) {
                landingIdx = i;
                break;
            }
        }
        if (landingIdx == -1) {
            return new AltStateSnapshot(candidate, null, null, "no landing");
        }
        Vec3 landingPos = path.get(landingIdx);
        if (TerrainClearanceAnalyzer.INSTANCE.getNearestDropDistance(landingPos.x, landingPos.z, landingPos.y) < 1.0) {
            return new AltStateSnapshot(candidate, null, null, "edge landing");
        }
        return new AltStateSnapshot(candidate, snapshot, probeLandingClearance(landingPos, centerLaser), null);
    }

    @SuppressWarnings("unchecked")
    public static SecondaryStateSnapshot findBestHopOverWall(
        VoidgloomLandingPlanner.StateSnapshot settleSnapshot,
        List<AltStateSnapshot> candidateHops,
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLaserTracker.PrimaryStateData dueLaser,
        double timeToWall,
        SlayerVoidgloomLaserTracker.Stage distanceStage,
        VoidgloomLandingPlanner.Candidate preferredCandidate
    ) {
        long nowTick = ServerTickClock.INSTANCE.getTimestampAlt();
        List<Vec3> settleItems = settleSnapshot.getItems();
        for (int i = 0; i < settleItems.size(); i++) {
            if (isAnyLaserTouching(lasers, settleItems.get(i), nowTick + (long) i)) {
                return null;
            }
        }
        PlayerPhysicsSimulator settledSim = settleSnapshot.getPosition();
        long baseTick = nowTick + (long) settleItems.size();
        int maxWait = (int) Math.floor(timeToWall);

        List<SecondaryStateSnapshot> validHops = new ArrayList<>();
        for (AltStateSnapshot hop : candidateHops) {
            SecondaryStateSnapshot windowed = evaluateHopWindow(hop, lasers, dueLaser, settledSim, baseTick, maxWait);
            if (windowed != null) {
                validHops.add(windowed);
            }
        }
        return selectBestWindowedHop(validHops, distanceStage, preferredCandidate);
    }

    @SuppressWarnings("unchecked")
    private static SecondaryStateSnapshot evaluateHopWindow(
        AltStateSnapshot hop,
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLaserTracker.PrimaryStateData dueLaser,
        PlayerPhysicsSimulator settledSim,
        long baseTick,
        int maxWait
    ) {
        VoidgloomLandingPlanner.StateSnapshot trajectory = hop.getSecondaryEntry();
        BossHiddenState clearance = hop.getAltEntry();
        if (trajectory == null || trajectory.getItems() == null || clearance == null) {
            return null;
        }
        List<Vec3> path = trajectory.getItems();
        Vec3 endPos = CollectionsKt.last(path);
        List<StateSnapshot> projections = new ArrayList<>(lasers.size());
        for (VoidgloomLaserTracker.PrimaryStateData laser : lasers) {
            projections.add(projectLaserTrajectory(laser, path));
        }

        Integer windowStart = null;
        int windowEnd = 0;
        for (int offset = -20; offset <= maxWait; offset++) {
            long startTick = baseTick + (long) offset;
            boolean clearsWall = dueLaser.isDistance(
                settledSim.getDistanceSecondary(),
                settledSim.getDistanceInternal(),
                startTick,
                endPos.x,
                endPos.z,
                startTick + (long) path.size() - 1L
            ) && isClearOfAllLasers(lasers, projections, startTick);

            if (clearsWall) {
                if (windowStart == null) {
                    windowStart = offset;
                }
                windowEnd = offset;
            } else if (windowStart != null) {
                if (windowEnd >= 0) {
                    break;
                }
                windowStart = null;
            }
        }
        if (windowStart == null) {
            return null;
        }
        int chosenWait = Math.max((windowStart + windowEnd) / 2, 0);
        int margin = Math.min(chosenWait - windowStart, windowEnd - chosenWait);
        return new SecondaryStateSnapshot(hop, clearance, chosenWait, margin);
    }

    private static boolean isClearOfAllLasers(
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        List<StateSnapshot> projections,
        long startTick
    ) {
        for (int i = 0; i < lasers.size(); i++) {
            if (doesTrajectoryTouchLaser(lasers.get(i), projections.get(i), startTick)) {
                return false;
            }
        }
        return true;
    }

    private static SecondaryStateSnapshot selectBestWindowedHop(
        List<SecondaryStateSnapshot> validHops,
        SlayerVoidgloomLaserTracker.Stage distanceStage,
        VoidgloomLandingPlanner.Candidate preferredCandidate
    ) {
        SecondaryStateSnapshot bestIdle = pickHighestScore(validHops, true, distanceStage, preferredCandidate);
        if (bestIdle != null) {
            return bestIdle;
        }
        SecondaryStateSnapshot bestMoving = pickHighestScore(validHops, false, distanceStage, preferredCandidate);
        if (bestMoving != null) {
            return bestMoving;
        }
        SecondaryStateSnapshot bestMargin = null;
        for (SecondaryStateSnapshot hop : validHops) {
            if (bestMargin == null || hop.getSecondaryCount() > bestMargin.getSecondaryCount()) {
                bestMargin = hop;
            }
        }
        return bestMargin;
    }

    private static SecondaryStateSnapshot pickHighestScore(
        List<SecondaryStateSnapshot> hops,
        boolean requireIdle,
        SlayerVoidgloomLaserTracker.Stage distanceStage,
        VoidgloomLandingPlanner.Candidate preferredCandidate
    ) {
        SecondaryStateSnapshot best = null;
        double bestScore = -Double.MAX_VALUE;
        for (SecondaryStateSnapshot hop : hops) {
            if (hop.getSecondaryCount() < 2 || hop.getEntry().getEntry().isEnabled() != requireIdle) {
                continue;
            }
            double stickyBonus = Objects.equals(hop.getEntry().getEntry(), preferredCandidate) ? 1.0 : 0.0;
            double score = (double) hop.getSecondaryCount()
                - hop.getSecondaryEntry().resolveAmount(distanceStage.getAmount())
                + stickyBonus;
            if (best == null || score > bestScore) {
                best = hop;
                bestScore = score;
            }
        }
        return best;
    }

    @SuppressWarnings("unchecked")
    public static FallbackStateSnapshot evaluateFallbackMove(
        SlayerVoidgloomLaserTracker tracker,
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLaserTracker.PrimaryStateData centerLaser,
        VoidgloomLandingPlanner.Candidate candidate,
        SlayerVoidgloomLaserTracker.SecondaryStage stage,
        SlayerVoidgloomLaserTracker.Stage distanceStage,
        VoidgloomLandingPlanner.Candidate preferredCandidate
    ) {
        boolean stationMode = stage == SlayerVoidgloomLaserTracker.SecondaryStage.STATION;
        int horizon = computeCandidateHorizon(candidate);
        VoidgloomLandingPlanner.StateSnapshot snapshot = VoidgloomLandingPlanner.INSTANCE.resolveEntry(
            sim,
            gazeTarget,
            horizon,
            tick -> candidate.resolveJump(KotlinReflectBridge.unboxInt(tick)),
            phys -> SlayerVoidgloomLaserTracker.canHandleVoidgloomLaser(tracker, (PlayerPhysicsSimulator) phys)
        );
        if (snapshot.getText() != null) {
            return null;
        }
        int checkTicks = stationMode ? snapshot.getItems().size() : horizon;
        int touchTicks = countTouchingTicks(lasers, snapshot, checkTicks);
        Vec3 endPos = (Vec3) CollectionsKt.last(snapshot.getItems());
        long endTick = ServerTickClock.INSTANCE.getTimestampAlt() + (long) snapshot.getItems().size() - 1L;
        double minClearance = computeMinLaserClearance(lasers, endPos, endTick);
        double minStationThreshold = distanceStage == SlayerVoidgloomLaserTracker.Stage.CLOSE ? Double.MAX_VALUE : 20.0;
        if (stationMode && candidate.isEnabled() && minClearance < minStationThreshold) {
            return null;
        }
        BossHiddenState clearance = probeLandingClearance(endPos, centerLaser);
        double cost = scoreFallbackCost(
            candidate, touchTicks, minClearance, endPos, centerLaser, clearance, stage, distanceStage, stationMode, preferredCandidate
        );
        return new FallbackStateSnapshot(candidate, cost, touchTicks, clearance);
    }

    private static double computeMinLaserClearance(List<VoidgloomLaserTracker.PrimaryStateData> lasers, Vec3 pos, long tick) {
        double minVal = Double.MAX_VALUE;
        for (VoidgloomLaserTracker.PrimaryStateData laser : lasers) {
            double clearance = laser.resolveDistance(pos.x, pos.z, pos.y, tick) - Math.max(0.0, laser.getCachedDistance() - (double) tick);
            minVal = Math.min(minVal, clearance);
        }
        return minVal;
    }

    private static double scoreFallbackCost(
        VoidgloomLandingPlanner.Candidate candidate,
        int touchTicks,
        double minClearance,
        Vec3 endPos,
        VoidgloomLaserTracker.PrimaryStateData centerLaser,
        BossHiddenState clearance,
        SlayerVoidgloomLaserTracker.SecondaryStage stage,
        SlayerVoidgloomLaserTracker.Stage distanceStage,
        boolean stationMode,
        VoidgloomLandingPlanner.Candidate preferredCandidate
    ) {
        double dropBelowLaser = centerLaser.getSecondaryDistance() - endPos.y;
        double cost = 100.0 * (double) touchTicks
            + 10.0 * Math.max(0.0, distanceStage.getSecondaryAmount() - clearance.getAmount())
            + Math.max(0.0, stage.getAmount() - minClearance)
            + clearance.resolveAmount(distanceStage.getAmount());
        if (dropBelowLaser > 0.25) {
            cost += 5.0 * dropBelowLaser;
        }
        if (TerrainClearanceAnalyzer.INSTANCE.getNearestDropDistance(endPos.x, endPos.z, endPos.y) < 1.0) {
            cost += 50.0;
        }
        if (Objects.equals(candidate, preferredCandidate)) {
            cost -= 1.0;
        }
        if (stationMode && !candidate.isEnabled() && distanceStage != SlayerVoidgloomLaserTracker.Stage.CLOSE) {
            cost -= 2.0;
        }
        return cost;
    }

    public record Key(
        long x, long y, long z, long yaw, long gazeX, long gazeZ, long laserX, long laserZ, long centreX, long centreZ
    ) {
    }

    public record StateSnapshot(double[] amountArray, double[] secondaryAmountArray, boolean[] enabledArray) {
        public double[] getAmountArray() { return this.amountArray; }
        public double[] getSecondaryAmountArray() { return this.secondaryAmountArray; }
        public boolean[] getEnabledArray() { return this.enabledArray; }
    }

    public static final class BossHiddenState {
        public final double amount;
        public final double secondaryAmount;
        public final double altAmount;
        public final double fallbackAmount;
        public final boolean enabled;
        public final double extraAmount;

        public BossHiddenState(double amount, double secondaryAmount, double altAmount, double fallbackAmount, boolean enabled) {
            this.amount = amount;
            this.secondaryAmount = secondaryAmount;
            this.altAmount = altAmount;
            this.fallbackAmount = fallbackAmount;
            this.enabled = enabled;
            this.extraAmount = 3.0 * Math.max(0.0, 8.0 - this.secondaryAmount)
                + 1.5 * Math.max(0.0, 3.0 - this.altAmount)
                + 6.0 * (1.0 - this.fallbackAmount);
        }

        public double getAmount() {
            return this.amount;
        }

        public double resolveAmount(double targetRadius) {
            return Math.abs(this.amount - targetRadius) + this.extraAmount + (this.enabled ? 0.0 : 30.0);
        }

        @Override
        public String toString() {
            double r = NebulaRuntime.computeDistance(this.amount, 1);
            double ceiling = NebulaRuntime.computeDistance(this.secondaryAmount, 1);
            double lane = NebulaRuntime.computeDistance(this.altAmount, 1);
            double open = NebulaRuntime.computeDistance(this.fallbackAmount, 2);
            String hiddenSuffix = this.enabled ? "" : ", boss hidden";
            return "r " + r + ", ceiling " + ceiling + ", lane " + lane + ", open " + open + hiddenSuffix;
        }
    }

    public record SecondaryStateSnapshot(AltStateSnapshot entry, BossHiddenState secondaryEntry, int count, int secondaryCount) {
        public AltStateSnapshot getEntry() { return this.entry; }
        public BossHiddenState getSecondaryEntry() { return this.secondaryEntry; }
        public int getCount() { return this.count; }
        public int getSecondaryCount() { return this.secondaryCount; }
    }

    public record AltStateSnapshot(
        VoidgloomLandingPlanner.Candidate entry,
        VoidgloomLandingPlanner.StateSnapshot secondaryEntry,
        BossHiddenState altEntry,
        String text
    ) {
        public VoidgloomLandingPlanner.Candidate getEntry() { return this.entry; }
        public VoidgloomLandingPlanner.StateSnapshot getSecondaryEntry() { return this.secondaryEntry; }
        public BossHiddenState getAltEntry() { return this.altEntry; }
    }

    public record FallbackStateSnapshot(
        VoidgloomLandingPlanner.Candidate entry,
        double amount,
        int count,
        BossHiddenState secondaryEntry
    ) {
        public VoidgloomLandingPlanner.Candidate getEntry() { return this.entry; }
        public double getAmount() { return this.amount; }
        public int getCount() { return this.count; }
        public BossHiddenState getSecondaryEntry() { return this.secondaryEntry; }
    }
}
