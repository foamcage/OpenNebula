package zip.nebula.client.feature.rift.bacte.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.rift.bacte.BacteArenaOverlayFeature;
import zip.nebula.client.feature.rift.bacte.BacteClearance;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteMoveSimulator;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterEvader;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterTracker;
import zip.nebula.client.feature.rift.bacte.BacteTickClock;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class BacteHopSimulator {

    private BacteHopSimulator() {
    }

    public static AABB buildSweptBounds(Vec3 first, Vec3 second) {
        AABB boxA = new AABB(first.x - 0.3, first.y, first.z - 0.3, first.x + 0.3, first.y + 1.8, first.z + 0.3);
        AABB boxB = new AABB(second.x - 0.3, second.y, second.z - 0.3, second.x + 0.3, second.y + 1.8, second.z + 0.3);
        return boxA.minmax(boxB);
    }

    public static boolean isSettledOnGround(PlayerPhysicsSimulator sim) {
        return sim.isEnabled() && sim.getSecondaryPosition().horizontalDistance() < 0.01;
    }

    public static BacteSlimecopterEvader.TrajectoryTrace simulateSettlingTrajectory(
        BacteSlimecopterEvader evader,
        PlayerPhysicsSimulator startSim,
        Vec3 lookTarget
    ) {
        if (isSettledOnGround(startSim)) {
            return new BacteSlimecopterEvader.TrajectoryTrace(CollectionsKt.emptyList(), startSim, null, false);
        }
        BacteSlimecopterEvader.TrajectoryTrace trace = simulateTrajectory(
            startSim,
            lookTarget,
            12,
            step -> BacteSlimecopterEvader.resolveComponent(KotlinReflectBridge.unboxInt(step)),
            sim -> BacteSlimecopterEvader.canBacteSlimecopterEvader(evader, (PlayerPhysicsSimulator) sim)
        );
        return trace.getLabel() == null && isSettledOnGround(trace.getSimPlayerState()) ? trace : null;
    }

    public static BacteSlimecopterEvader.TrajectoryTrace simulateTrajectory(
        PlayerPhysicsSimulator startSim,
        Vec3 lookTarget,
        int maxSteps,
        Function1 controlProvider,
        Function1 stopCondition
    ) {
        PlayerPhysicsSimulator sim = startSim.getPositionPrimary();
        double initialY = resolveReferenceY(sim);
        ArrayList positions = new ArrayList(maxSteps);
        boolean leftGroundOnFirstTick = false;
        float currentYaw = sim.getFactorAlt();
        for (int step = 0; step < maxSteps; step++) {
            sim.setFactor(currentYaw);
            ((WalkPathExecutor.Controls) controlProvider.invoke(step)).applyPlayerPhysicsSimulator(sim);
            sim.processTargetExtended();
            positions.add(sim.getPosition());
            if (step == 0) {
                leftGroundOnFirstTick = !sim.isEnabled();
            }
            String failureReason = checkSimFailure(sim, initialY);
            if (failureReason != null) {
                return new BacteSlimecopterEvader.TrajectoryTrace(positions, sim, failureReason, leftGroundOnFirstTick);
            }
            if (lookTarget != null) {
                currentYaw = BacteMoveSimulator.INSTANCE.collectPlayerPhysicsSimulator(currentYaw, sim, lookTarget);
            }
            if (step > 0 && (Boolean) stopCondition.invoke(sim)) {
                break;
            }
        }
        return new BacteSlimecopterEvader.TrajectoryTrace(positions, sim, null, leftGroundOnFirstTick);
    }

    private static double resolveReferenceY(PlayerPhysicsSimulator sim) {
        if (sim.isEnabled()) {
            return sim.getDistanceAlternate();
        }
        Vec3 altPos = sim.getPositionAlt();
        return altPos != null ? altPos.y : sim.getDistanceAlternate();
    }

    private static String checkSimFailure(PlayerPhysicsSimulator sim, double initialY) {
        boolean finite = Math.abs(sim.getDistanceSecondary()) <= Double.MAX_VALUE
            && Math.abs(sim.getDistanceAlternate()) <= Double.MAX_VALUE
            && Math.abs(sim.getDistanceInternal()) <= Double.MAX_VALUE;
        if (!finite) {
            return "non-finite";
        }
        if (!MinecraftAccessor.getLevel().isLoaded(BlockPos.containing(sim.getPosition()))) {
            return "unloaded";
        }
        if (sim.isStatePrimary()) {
            return "fluid";
        }
        if (initialY - sim.getDistanceAlternate() > 3.0) {
            return "drop";
        }
        return null;
    }

    public static Integer findFirstBladeArrivalTick(
        BacteSlimecopterEvader.TrajectoryTrace settledTrace,
        long currentTick,
        boolean exact
    ) {
        Vec3 restPos = settledTrace.getSimPlayerState().getPosition();
        AABB bounds = buildSweptBounds(restPos, restPos);
        for (int step = settledTrace.getItems().size(); step < 51; step++) {
            if (evaluateClearance(bounds, currentTick + (long) step + 1L, exact).getValue() < 0.1) {
                return step;
            }
        }
        return null;
    }

    public static int findBladePassTick(
        BacteSlimecopterEvader.TrajectoryTrace settledTrace,
        long currentTick,
        int arrivalOffset,
        boolean exact
    ) {
        Vec3 restPos = settledTrace.getSimPlayerState().getPosition();
        AABB bounds = buildSweptBounds(restPos, restPos);
        int limit = arrivalOffset + 20;
        for (int step = arrivalOffset + 1; step <= limit; step++) {
            if (evaluateClearance(bounds, currentTick + (long) step + 1L, exact).getValue() >= 0.1) {
                return step;
            }
        }
        return limit;
    }

    private static BacteClearance evaluateClearance(AABB bounds, long tick, boolean exact) {
        return exact
            ? BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(BacteHazardEvaluator.INSTANCE, bounds, tick, 0.0, 4, null)
            : BacteHazardEvaluator.evaluateSlimecopterClearanceDefault(BacteHazardEvaluator.INSTANCE, bounds, tick, 0.0, 4, null);
    }

    public static List buildCandidateHopSpecs(PlayerPhysicsSimulator sim, Vec3 goalTarget) {
        BacteSlimecopterEvader.HopActionSpec goalSpec = createGoalHopSpec(sim, goalTarget);
        Vec3 tangentDir = computeBladeTangentDirection(sim.getDistanceSecondary(), sim.getDistanceInternal());
        if (tangentDir == null) {
            return CollectionsKt.listOfNotNull(new BacteSlimecopterEvader.HopActionSpec[] {
                new BacteSlimecopterEvader.HopActionSpec("up", 0, 0, 0),
                goalSpec
            });
        }
        int bestIdx = findBestMoveDirectionIndex(sim.getFactorAlt(), tangentDir);
        List items = BacteSlimecopterEvader.ITEMS;
        Pair mainPair = (Pair) items.get(bestIdx);
        Pair leftPair = (Pair) items.get((bestIdx + 1) % items.size());
        Pair rightPair = (Pair) items.get((bestIdx + items.size() - 1) % items.size());
        int mainFwd = ((Number) mainPair.component1()).intValue();
        int mainStr = ((Number) mainPair.component2()).intValue();
        List specs = CollectionsKt.listOf(new BacteSlimecopterEvader.HopActionSpec[] {
            new BacteSlimecopterEvader.HopActionSpec("toward~8", mainFwd, mainStr, 8),
            new BacteSlimecopterEvader.HopActionSpec("toward~14", mainFwd, mainStr, 14),
            new BacteSlimecopterEvader.HopActionSpec(
                "toward-left~10", ((Number) leftPair.component1()).intValue(), ((Number) leftPair.component2()).intValue(), 10
            ),
            new BacteSlimecopterEvader.HopActionSpec(
                "toward-right~10", ((Number) rightPair.component1()).intValue(), ((Number) rightPair.component2()).intValue(), 10
            ),
            new BacteSlimecopterEvader.HopActionSpec("up", 0, 0, 0)
        });
        return goalSpec != null && !containsMatchingSpec(specs, goalSpec)
            ? CollectionsKt.plus(specs, goalSpec)
            : specs;
    }

    private static BacteSlimecopterEvader.HopActionSpec createGoalHopSpec(PlayerPhysicsSimulator sim, Vec3 goalTarget) {
        if (goalTarget == null) {
            return null;
        }
        double dx = goalTarget.x - sim.getDistanceSecondary();
        double dz = goalTarget.z - sim.getDistanceInternal();
        double dist = Math.hypot(dx, dz);
        if (dist < 2.0) {
            return null;
        }
        int moveIdx = findBestMoveDirectionIndex(sim.getFactorAlt(), new Vec3(dx / dist, 0.0, dz / dist));
        Pair movePair = (Pair) BacteSlimecopterEvader.ITEMS.get(moveIdx);
        return new BacteSlimecopterEvader.HopActionSpec(
            "ahead~10",
            ((Number) movePair.getFirst()).intValue(),
            ((Number) movePair.getSecond()).intValue(),
            10
        );
    }

    private static boolean containsMatchingSpec(List specs, BacteSlimecopterEvader.HopActionSpec targetSpec) {
        for (Object item : specs) {
            BacteSlimecopterEvader.HopActionSpec spec = (BacteSlimecopterEvader.HopActionSpec) item;
            if (spec.getCounter() == targetSpec.getCounter()
                && spec.getActiveCounter() == targetSpec.getActiveCounter()
                && spec.getCurrentCounter() == targetSpec.getCurrentCounter()) {
                return true;
            }
        }
        return false;
    }

    public static int findBestMoveDirectionIndex(float yawDeg, Vec3 targetDir) {
        double yawRad = Math.toRadians((double) yawDeg);
        List items = BacteSlimecopterEvader.ITEMS;
        Iterator it = CollectionsKt.getIndices(items).iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int bestIdx = ((IntIterator) it).nextInt();
        double bestDot = computeMoveAlignment((Pair) items.get(bestIdx), yawRad, targetDir);
        while (it.hasNext()) {
            int candidateIdx = ((IntIterator) it).nextInt();
            double candidateDot = computeMoveAlignment((Pair) items.get(candidateIdx), yawRad, targetDir);
            if (candidateDot > bestDot) {
                bestIdx = candidateIdx;
                bestDot = candidateDot;
            }
        }
        return bestIdx;
    }

    private static double computeMoveAlignment(Pair movePair, double yawRad, Vec3 targetDir) {
        int forward = ((Number) movePair.component1()).intValue();
        int strafe = ((Number) movePair.component2()).intValue();
        double worldX = (double) (-forward) * Math.sin(yawRad) + (double) strafe * Math.cos(yawRad);
        double worldZ = (double) forward * Math.cos(yawRad) + (double) strafe * Math.sin(yawRad);
        return (worldX * targetDir.x + worldZ * targetDir.z) / new Vec3(worldX, 0.0, worldZ).length();
    }

    public static Vec3 computeBladeTangentDirection(double x, double z) {
        Double angularVelocity = BacteSlimecopterTracker.INSTANCE.getScore();
        if (angularVelocity == null) {
            return null;
        }
        Vec3 center = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION();
        double angle = Math.atan2(z - center.z, x - center.x);
        return new Vec3(Math.sin(angle), 0.0, -Math.cos(angle)).scale(Math.signum(angularVelocity));
    }

    public static BacteSlimecopterEvader.EvaluatedHopPlan evaluateHopPlan(
        BacteSlimecopterEvader.HopActionSpec spec,
        BacteSlimecopterEvader.TrajectoryTrace hopTrace,
        BacteSlimecopterEvader.TrajectoryTrace settleTrace,
        long currentTick,
        int arrivalOffset,
        int passOffset
    ) {
        if (hopTrace.getLabel() != null || !hopTrace.isActive()) {
            return null;
        }
        int settleSteps = settleTrace.getItems().size();
        int maxWait = arrivalOffset - settleSteps;
        if (maxWait < 0) {
            return null;
        }
        long settleEndTick = currentTick + (long) settleSteps;
        List sweptBoxes = buildTrajectorySweptBoxes(hopTrace.getItems());
        Vec3 landingPos = (Vec3) CollectionsKt.last(hopTrace.getItems());
        AABB landingBox = buildSweptBounds(landingPos, landingPos);
        int minOffset = Math.max(-4, maxWait - 24);
        int[] touchCounts = computeWindowTouchCounts(sweptBoxes, landingBox, settleEndTick, currentTick + (long) passOffset + 2L, minOffset, maxWait);
        BacteSlimecopterEvader.EvaluatedHopPlan candidate = buildTimingPlan(spec, hopTrace, touchCounts, minOffset, maxWait);
        if (candidate == null) {
            return null;
        }
        long launchTick = settleEndTick + (long) candidate.getCounter();
        return isClearOfStaticHazards(sweptBoxes, landingBox, launchTick) ? candidate : null;
    }

    private static List buildTrajectorySweptBoxes(List positions) {
        Collection boxes = new ArrayList(positions.size());
        for (int i = 0; i < positions.size(); i++) {
            boxes.add(buildSweptBounds((Vec3) positions.get(i), (Vec3) positions.get(Math.max(i - 1, 0))));
        }
        return (List) boxes;
    }

    private static int[] computeWindowTouchCounts(
        List sweptBoxes,
        AABB landingBox,
        long settleEndTick,
        long horizonEndTick,
        int minOffset,
        int maxWait
    ) {
        long postLandingStart = settleEndTick + (long) minOffset + (long) sweptBoxes.size() + 1L;
        int tailLength = Math.max((int) (horizonEndTick - postLandingStart + 2L), 1);
        int[] tailTouches = new int[tailLength];
        for (int i = tailTouches.length - 2; i >= 0; i--) {
            boolean hit = BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(
                BacteHazardEvaluator.INSTANCE, landingBox, postLandingStart + (long) i, 0.0, 4, null
            ).getValue() < 0.1;
            tailTouches[i] = tailTouches[i + 1] + (hit ? 1 : 0);
        }
        int windowCount = maxWait - minOffset + 1;
        int[] totalTouches = new int[windowCount];
        for (int w = 0; w < windowCount; w++) {
            long startTick = settleEndTick + (long) minOffset + (long) w;
            int airTouches = countAirTrajectoryTouches(sweptBoxes, startTick);
            totalTouches[w] = airTouches + tailTouches[Math.min(w, ArraysKt.getLastIndex(tailTouches))];
        }
        return totalTouches;
    }

    private static int countAirTrajectoryTouches(List sweptBoxes, long startTick) {
        int touches = 0;
        for (int step = 0; step < sweptBoxes.size(); step++) {
            boolean hit = BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(
                BacteHazardEvaluator.INSTANCE, (AABB) sweptBoxes.get(step), startTick + (long) step + 1L, 0.0, 4, null
            ).getValue() < 0.1;
            if (hit) {
                touches++;
            }
        }
        return touches;
    }

    private static BacteSlimecopterEvader.EvaluatedHopPlan buildTimingPlan(
        BacteSlimecopterEvader.HopActionSpec spec,
        BacteSlimecopterEvader.TrajectoryTrace hopTrace,
        int[] touchCounts,
        int minOffset,
        int maxWait
    ) {
        IntRange cleanWindow = findContiguousValueRange(touchCounts, minOffset, 0);
        if (cleanWindow != null) {
            int midpoint = Math.max((cleanWindow.getFirst() + cleanWindow.getLast()) / 2, 0);
            int margin = Math.min(midpoint - cleanWindow.getFirst(), cleanWindow.getLast() - midpoint);
            return new BacteSlimecopterEvader.EvaluatedHopPlan(spec, hopTrace, midpoint, margin, 0);
        }
        int minTouches = findMinTouchesInNonNegativeWindow(touchCounts, minOffset, maxWait);
        IntRange bestDirtyWindow = findContiguousValueRange(touchCounts, minOffset, minTouches);
        if (bestDirtyWindow == null) {
            return null;
        }
        int midpoint = Math.max((bestDirtyWindow.getFirst() + bestDirtyWindow.getLast() + 1) / 2, 0);
        return new BacteSlimecopterEvader.EvaluatedHopPlan(spec, hopTrace, midpoint, 0, minTouches);
    }

    private static int findMinTouchesInNonNegativeWindow(int[] touchCounts, int minOffset, int maxWait) {
        Iterator it = new IntRange(Math.max(minOffset, 0), maxWait).iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int minVal = touchCounts[((IntIterator) it).nextInt() - minOffset];
        while (it.hasNext()) {
            int candidate = touchCounts[((IntIterator) it).nextInt() - minOffset];
            if (candidate < minVal) {
                minVal = candidate;
            }
        }
        return minVal;
    }

    private static IntRange findContiguousValueRange(int[] values, int baseOffset, int targetValue) {
        int maxIndex = baseOffset + ArraysKt.getLastIndex(values);
        Integer firstMatch = null;
        for (int idx = Math.max(baseOffset, 0); idx <= maxIndex; idx++) {
            if (values[idx - baseOffset] == targetValue) {
                firstMatch = idx;
                break;
            }
        }
        if (firstMatch == null) {
            return null;
        }
        int start = firstMatch;
        int end = firstMatch;
        while (start > baseOffset && values[start - 1 - baseOffset] == targetValue) {
            start--;
        }
        while (end < maxIndex && values[end + 1 - baseOffset] == targetValue) {
            end++;
        }
        return new IntRange(start, end);
    }

    private static boolean isClearOfStaticHazards(List sweptBoxes, AABB landingBox, long launchTick) {
        for (int i = 0; i < sweptBoxes.size(); i++) {
            double worldTick = BacteHazardEvaluator.INSTANCE.toWorldTickWithLatency(launchTick + (long) i + 1L);
            if (BacteHazardEvaluator.INSTANCE.evaluateStaticHazards((AABB) sweptBoxes.get(i), worldTick).getValue() < 0.1) {
                return false;
            }
        }
        double landingWorldTick = BacteHazardEvaluator.INSTANCE.toWorldTickWithLatency(launchTick + (long) sweptBoxes.size() + 1L);
        return BacteHazardEvaluator.INSTANCE.evaluateStaticHazards(landingBox, landingWorldTick).getValue() >= 0.1;
    }

    public static BacteSlimecopterEvader.EvaluatedHopPlan selectBestHopPlan(List evaluatedPlans) {
        List cleanPlans = new ArrayList();
        List directionalWidePlans = new ArrayList();
        List widePlans = new ArrayList();
        for (Object item : evaluatedPlans) {
            BacteSlimecopterEvader.EvaluatedHopPlan plan = (BacteSlimecopterEvader.EvaluatedHopPlan) item;
            if (!plan.isActive()) {
                continue;
            }
            cleanPlans.add(plan);
            if (plan.getActiveCounter() >= 2) {
                widePlans.add(plan);
                if (plan.getHopActionSpec().isActive()) {
                    directionalWidePlans.add(plan);
                }
            }
        }
        BacteSlimecopterEvader.EvaluatedHopPlan best = maxByMargin(directionalWidePlans);
        if (best != null) {
            return best;
        }
        best = maxByMargin(widePlans);
        if (best != null) {
            return best;
        }
        best = maxByMargin(cleanPlans);
        return best != null ? best : minByTouches(evaluatedPlans);
    }

    private static BacteSlimecopterEvader.EvaluatedHopPlan maxByMargin(List plans) {
        BacteSlimecopterEvader.EvaluatedHopPlan best = null;
        for (Object item : plans) {
            BacteSlimecopterEvader.EvaluatedHopPlan plan = (BacteSlimecopterEvader.EvaluatedHopPlan) item;
            if (best == null || plan.getActiveCounter() > best.getActiveCounter()) {
                best = plan;
            }
        }
        return best;
    }

    private static BacteSlimecopterEvader.EvaluatedHopPlan minByTouches(List plans) {
        BacteSlimecopterEvader.EvaluatedHopPlan best = null;
        for (Object item : plans) {
            BacteSlimecopterEvader.EvaluatedHopPlan plan = (BacteSlimecopterEvader.EvaluatedHopPlan) item;
            if (best == null || plan.getCurrentCounter() < best.getCurrentCounter()) {
                best = plan;
            }
        }
        return best;
    }

    public static Vec3 raycastClearLeechLanding(Vec3 startPos, Vec3 direction, double maxDist) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        }
        Vec3 furthest = null;
        for (double dist = 0.5; dist <= maxDist; dist += 0.5) {
            Vec3 point = startPos.add(direction.scale(dist));
            BlockPos blockPos = BlockPos.containing(point);
            if (!level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty()
                || !level.getBlockState(blockPos.above()).getCollisionShape(level, blockPos.above()).isEmpty()) {
                break;
            }
            furthest = point;
        }
        return furthest;
    }

    public static boolean isLandingClearForTicks(Vec3 pos) {
        long currentTick = BacteTickClock.INSTANCE.getClientTickCount();
        AABB bounds = buildSweptBounds(pos, pos);
        for (int offset = 1; offset <= 20; offset++) {
            double worldTick = BacteHazardEvaluator.INSTANCE.toWorldTickWithLatency(currentTick + (long) offset);
            if (BacteHazardEvaluator.INSTANCE.evaluateSlimecopterClearance(bounds, currentTick + (long) offset, worldTick).getValue() < 0.1
                || BacteHazardEvaluator.INSTANCE.evaluateStaticHazards(bounds, worldTick).getValue() < 0.1) {
                return false;
            }
        }
        return true;
    }

    public static boolean shouldImmediateMomentumJump(LocalPlayer player) {
        if (player == null || !BacteSlimecopterTracker.INSTANCE.hasDistanceHolder() || !player.onGround()) {
            return false;
        }
        long currentTick = BacteTickClock.INSTANCE.getClientTickCount();
        Vec3 velocity = player.getDeltaMovement();
        Integer enterStep = null;
        Integer exitStep = null;
        for (int step = 0; step < 17; step++) {
            Vec3 projected = player.position().add(velocity.x * (double) (step + 1), 0.0, velocity.z * (double) (step + 1));
            boolean hit = BacteHazardEvaluator.evaluateExactSlimecopterClearanceDefault(
                BacteHazardEvaluator.INSTANCE, buildSweptBounds(projected, projected), currentTick + (long) step + 1L, 0.0, 4, null
            ).getValue() < 0.1;
            if (hit && enterStep == null) {
                enterStep = step;
            }
            if (!hit && enterStep != null) {
                exitStep = step;
                break;
            }
        }
        if (enterStep == null) {
            return false;
        }
        int resolvedExit = exitStep != null ? exitStep : enterStep + 20;
        return enterStep - 2 + (resolvedExit - 8) <= 0;
    }
}
