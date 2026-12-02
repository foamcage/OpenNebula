package zip.nebula.client.feature.dojo.tenacity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dojo.TenacityChallengeFeature;
import zip.nebula.client.feature.dojo.TenacityChallengeFeature.VecHolder;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TenacityDodgePlanner {
    private TenacityDodgePlanner() {
    }

    public static Pair<Map<Long, Double>, Map<Long, Long>> computePlatformPaths(TenacityChallengeFeature self, long startKey) {
        HashMap<Long, Double> distMap = new HashMap<>();
        HashMap<Long, Long> prevMap = new HashMap<>();
        PriorityQueue<Pair<Double, Long>> pq = new PriorityQueue<>(
            (a, b) -> ComparisonsKt.compareValues(a.getFirst(), b.getFirst())
        );
        distMap.put(startKey, 0.0);
        pq.add(TuplesKt.to(0.0, startKey));
        while (!pq.isEmpty()) {
            Pair<Double, Long> current = pq.poll();
            double curDist = current.component1();
            long curKey = current.component2();
            if (curDist <= distMap.get(curKey)) {
                int x = self.resolveCountForTimestampPrimary(curKey);
                int z = self.resolveCountForTimestamp(curKey);
                expandWalkNeighbors(self, distMap, prevMap, pq, curKey, curDist, x, z);
                expandJumpNeighbors(self, distMap, prevMap, pq, curKey, curDist, x, z);
            }
        }
        return TuplesKt.to(distMap, prevMap);
    }

    private static void expandWalkNeighbors(
        TenacityChallengeFeature self,
        HashMap<Long, Double> distMap,
        HashMap<Long, Long> prevMap,
        PriorityQueue<Pair<Double, Long>> pq,
        long curKey,
        double curDist,
        int x,
        int z
    ) {
        for (Object obj : TenacityChallengeFeature.itemsAux) {
            Pair offset = (Pair) obj;
            int dx = ((Number) offset.component1()).intValue();
            int dz = ((Number) offset.component2()).intValue();
            long nextKey = self.resolveTimestampForCount(x + dx, z + dz);
            boolean cornerClear = dx == 0
                || dz == 0
                || (TenacityChallengeFeature.seenSetPrimary.contains(self.resolveTimestampForCount(x + dx, z))
                    && TenacityChallengeFeature.seenSetPrimary.contains(self.resolveTimestampForCount(x, z + dz)));
            if (cornerClear && TenacityChallengeFeature.seenSetPrimary.contains(nextKey)) {
                relaxEdge(distMap, prevMap, pq, nextKey, curKey, curDist + 1.0);
            }
        }
    }

    private static void expandJumpNeighbors(
        TenacityChallengeFeature self,
        HashMap<Long, Double> distMap,
        HashMap<Long, Long> prevMap,
        PriorityQueue<Pair<Double, Long>> pq,
        long curKey,
        double curDist,
        int x,
        int z
    ) {
        for (Object obj : TenacityChallengeFeature.itemsExtra) {
            Pair offset = (Pair) obj;
            int dx = ((Number) offset.component1()).intValue();
            int dz = ((Number) offset.component2()).intValue();
            expandJumpDirection(self, distMap, prevMap, pq, curKey, curDist, x, z, dx, dz);
        }
    }

    private static void expandJumpDirection(
        TenacityChallengeFeature self,
        HashMap<Long, Double> distMap,
        HashMap<Long, Long> prevMap,
        PriorityQueue<Pair<Double, Long>> pq,
        long curKey,
        double curDist,
        int x,
        int z,
        int dx,
        int dz
    ) {
        for (int gap = 1; gap < 3; gap++) {
            long gapKey = self.resolveTimestampForCount(x + dx * gap, z + dz * gap);
            if (!TenacityChallengeFeature.seenSet.contains(gapKey)
                || TenacityChallengeFeature.seenSetPrimary.contains(gapKey)) {
                break;
            }
            long landKey = self.resolveTimestampForCount(x + dx * (gap + 1), z + dz * (gap + 1));
            if (TenacityChallengeFeature.seenSetPrimary.contains(landKey)) {
                relaxEdge(distMap, prevMap, pq, landKey, curKey, curDist + (double) gap + 2.5);
            }
        }
    }

    public static void relaxEdge(
        HashMap<Long, Double> distMap,
        HashMap<Long, Long> prevMap,
        PriorityQueue<Pair<Double, Long>> pq,
        long targetKey,
        long fromKey,
        double newCost
    ) {
        Double existing = distMap.get(targetKey);
        if (!(newCost >= (existing != null ? existing : Double.MAX_VALUE))) {
            distMap.put(targetKey, newCost);
            prevMap.put(targetKey, fromKey);
            pq.add(TuplesKt.to(newCost, targetKey));
        }
    }

    public static List<Long> reconstructPath(long destKey, Map prevMap) {
        List<Long> path = new ArrayList<>();
        Long cur = destKey;
        while (cur != null) {
            path.add(cur);
            cur = (Long) prevMap.get(cur);
        }
        return CollectionsKt.asReversedMutable(path);
    }

    public static Vec3 computeLapTarget(TenacityChallengeFeature self, LocalPlayer player) {
        BlockPos center = TenacityChallengeFeature.blockPos;
        double centerX = (double) center.getX() + 0.5;
        double centerZ = (double) center.getZ() + 0.5;
        boolean outsideCore = Math.hypot(player.getX() - centerX, player.getZ() - centerZ) >= 2.5;
        double angle;
        if (outsideCore) {
            angle = Math.atan2(player.getZ() - centerZ, player.getX() - centerX);
        } else {
            angle = TenacityChallengeFeature.score != null ? TenacityChallengeFeature.score : 0.0;
        }
        Double prevAngle = TenacityChallengeFeature.score;
        if (outsideCore && prevAngle != null) {
            TenacityChallengeFeature.queue.addLast(
                Mth.wrapDegrees(Math.toDegrees(angle - prevAngle)) * (double) TenacityChallengeFeature.countFallback
            );
            if (TenacityChallengeFeature.queue.size() > 100) {
                TenacityChallengeFeature.queue.removeFirst();
            }
        }
        TenacityChallengeFeature.score = angle;
        if (TenacityChallengeFeature.queue.size() >= 100 && CollectionsKt.sumOfDouble(TenacityChallengeFeature.queue) < 20.0) {
            TenacityChallengeFeature.countFallback = -TenacityChallengeFeature.countFallback;
            TenacityChallengeFeature.queue.clear();
            NebulaChatLogger.logText(
                "Dojo Tenacity",
                "Turning round on tick " + TenacityChallengeFeature.timestamp
                    + " at " + self.resolveLabelForDistance(player.getX())
                    + "," + self.resolveLabelForDistance(player.getZ()) + ", the lap got stuck"
            );
        }
        double radius = 5.0 + Math.sin((double) (TenacityChallengeFeature.timestamp * 2L) * Math.PI / 400.0);
        double targetAngle = angle + (double) TenacityChallengeFeature.countFallback * Math.toRadians(40.0);
        return new Vec3(centerX + radius * Math.cos(targetAngle), 0.0, centerZ + radius * Math.sin(targetAngle));
    }

    public static Function1 buildPathInterpolator(List list) {
        double[] cumulativeDist = new double[list.size()];
        for (int i = 1; i < list.size(); i++) {
            Vec3 cur = (Vec3) list.get(i);
            Vec3 prev = (Vec3) list.get(i - 1);
            cumulativeDist[i] = cumulativeDist[i - 1] + Math.hypot(cur.x - prev.x, cur.z - prev.z);
        }
        return number -> TenacityChallengeFeature.resolveVecForItems(list, cumulativeDist, KotlinReflectBridge.unboxInt(number));
    }

    public static Vec3 interpolateTrajectoryPoint(List list, double[] cumulativeDist, int halfTickIndex) {
        double desiredDist = RangesKt.coerceAtLeast((double) halfTickIndex / 2.0 - 3.0, 0.0) * 0.26;
        int idx = 1;
        while (idx < list.size() && cumulativeDist[idx] < desiredDist) {
            idx++;
        }
        if (idx >= list.size()) {
            return (Vec3) CollectionsKt.last(list);
        }
        double segLen = cumulativeDist[idx] - cumulativeDist[idx - 1];
        double frac = segLen > 0.0 ? (desiredDist - cumulativeDist[idx - 1]) / segLen : 1.0;
        Vec3 prev = (Vec3) list.get(idx - 1);
        Vec3 cur = (Vec3) list.get(idx);
        return prev.add(cur.subtract(prev).scale(frac));
    }

    public static Pair<Double, Double> fitLinearTrend(
        ArrayDeque history,
        double varianceT,
        double meanT,
        Function1 extractor
    ) {
        double sumVal = 0.0;
        for (Object item : history) {
            Pair sample = (Pair) item;
            sumVal += ((Number) extractor.invoke(sample.getSecond())).doubleValue();
        }
        double meanVal = sumVal / (double) history.size();
        double cov = 0.0;
        for (Object item : history) {
            Pair sample = (Pair) item;
            double dt = ((Number) sample.getFirst()).doubleValue() - meanT;
            double dv = ((Number) extractor.invoke(sample.getSecond())).doubleValue() - meanVal;
            cov += dt * dv;
        }
        double slope = cov / varianceT;
        return TuplesKt.to(meanVal + slope * ((double) TenacityChallengeFeature.timestamp - meanT), slope);
    }

    public static int countMissingBlocksNear(TenacityChallengeFeature self, Vec3 pos) {
        int cx = Mth.floor(pos.x);
        int cz = Mth.floor(pos.z);
        int missing = 0;
        for (int idx = 0; idx < 49; idx++) {
            int dx = idx / 7 - 3;
            int dz = idx % 7 - 3;
            if (Math.hypot((double) dx, (double) dz) <= 3.0
                && !TenacityChallengeFeature.seenSetPrimary.contains(self.resolveTimestampForCount(cx + dx, cz + dz))) {
                missing++;
            }
        }
        return missing;
    }

    public static double scoreHoleProximity(TenacityChallengeFeature self, long blockKey) {
        double penalty = 0.0;
        int cx = self.resolveCountForTimestampPrimary(blockKey);
        int cz = self.resolveCountForTimestamp(blockKey);
        for (int idx = 0; idx < 49; idx++) {
            int dx = idx / 7 - 3;
            int dz = idx % 7 - 3;
            if ((dx != 0 || dz != 0)
                && !TenacityChallengeFeature.seenSetPrimary.contains(self.resolveTimestampForCount(cx + dx, cz + dz))) {
                penalty += holeRingPenalty(Math.max(Math.abs(dx), Math.abs(dz)));
            }
        }
        return penalty;
    }

    private static double holeRingPenalty(int ring) {
        return switch (ring) {
            case 1 -> 4.0;
            case 2 -> 2.0;
            default -> 1.0;
        };
    }

    public static double scoreGhastProximity(TenacityChallengeFeature self, Vec3[] trajectory) {
        double totalPenalty = 0.0;
        for (Object obj : TenacityChallengeFeature.cacheMapPrimary.values()) {
            VecHolder ghast = (VecHolder) obj;
            Long nextShot = self.resolveElapsedMsForVecHolder(ghast);
            if (nextShot == null) {
                Vec3 endPos = ArraysKt.last(trajectory);
                totalPenalty += Math.max(0.0, 13.0 - Math.hypot(endPos.x - ghast.getVec().x, endPos.z - ghast.getVec().z));
                continue;
            }
            long ticksUntilShot = nextShot - TenacityChallengeFeature.timestamp;
            if (ticksUntilShot <= 45L) {
                double minDist = computeMinGhastDistInWindow(trajectory, ghast.getVec(), ticksUntilShot);
                totalPenalty += Math.max(0.0, 13.0 - minDist) * 2.0;
            }
        }
        return totalPenalty;
    }

    private static double computeMinGhastDistInWindow(Vec3[] trajectory, Vec3 ghastPos, long ticksUntilShot) {
        double minDist = Double.MAX_VALUE;
        for (long t = ticksUntilShot - 5L; t <= ticksUntilShot + 5L; t++) {
            Vec3 sample = trajectory[RangesKt.coerceIn((int) (t * 2L), 0, trajectory.length - 1)];
            minDist = Math.min(minDist, Math.hypot(sample.x - ghastPos.x, sample.z - ghastPos.z));
        }
        return minDist;
    }

    public static void executeGroundDodge(TenacityChallengeFeature self, LocalPlayer player) {
        if (TenacityChallengeFeature.elapsedMs == null) {
            self.updateStatePrimary();
            return;
        }
        long destKey = TenacityChallengeFeature.elapsedMs;
        long curKey = self.resolveTimestampForCount(Mth.floor(player.getX()), Mth.floor(player.getZ()));
        if (TenacityChallengeFeature.enabledSecondary && (curKey == destKey || !TenacityChallengeFeature.seenSetPrimary.contains(curKey))) {
            self.applyPlayerAlt(player, destKey);
            return;
        }
        int pathIdx = TenacityChallengeFeature.itemsFallback.indexOf(curKey);
        long nextStepKey = resolveNextStepKey(curKey, destKey, pathIdx);
        if (pathIdx >= 0 && self.canHandleTimestamp(curKey, nextStepKey)) {
            self.applyPlayerAlt(player, curKey, nextStepKey);
            return;
        }
        double destX = (double) self.resolveCountForTimestampPrimary(destKey) + 0.5;
        double destZ = (double) self.resolveCountForTimestamp(destKey) + 0.5;
        boolean farFromDest = Math.hypot(destX - player.getX(), destZ - player.getZ()) > 1.2;
        if (farFromDest) {
            int lookIdx = Math.min(Math.max(pathIdx, 0) + 2, TenacityChallengeFeature.itemsFallback.size() - 1);
            Long lookAheadObj = (Long) CollectionsKt.getOrNull(TenacityChallengeFeature.itemsFallback, lookIdx);
            long lookKey = lookAheadObj != null ? lookAheadObj : nextStepKey;
            self.applyPlayer(
                player,
                (double) self.resolveCountForTimestampPrimary(lookKey) + 0.5,
                (double) self.resolveCountForTimestamp(lookKey) + 0.5
            );
        }
        self.applyPlayer(
            player,
            (double) self.resolveCountForTimestampPrimary(nextStepKey) + 0.5,
            (double) self.resolveCountForTimestamp(nextStepKey) + 0.5,
            0.25,
            farFromDest
        );
    }

    private static long resolveNextStepKey(long curKey, long destKey, int pathIdx) {
        if (pathIdx >= 0 && pathIdx + 1 < TenacityChallengeFeature.itemsFallback.size()) {
            return ((Number) TenacityChallengeFeature.itemsFallback.get(pathIdx + 1)).longValue();
        }
        for (Object item : TenacityChallengeFeature.itemsFallback) {
            long candidate = ((Number) item).longValue();
            if (candidate != curKey) {
                return candidate;
            }
        }
        return destKey;
    }

    public static void executeGapJump(TenacityChallengeFeature self, LocalPlayer player, long fromKey, long toKey) {
        double toX = (double) self.resolveCountForTimestampPrimary(toKey) + 0.5;
        double toZ = (double) self.resolveCountForTimestamp(toKey) + 0.5;
        self.applyPlayer(player, toX, toZ);
        float desiredYaw = (float) Math.toDegrees(Math.atan2(-(toX - player.getX()), toZ - player.getZ()));
        double fromX = (double) self.resolveCountForTimestampPrimary(fromKey) + 0.5;
        double fromZ = (double) self.resolveCountForTimestamp(fromKey) + 0.5;
        if (Math.abs(Mth.wrapDegrees(player.getYRot() - desiredYaw)) > 25.0F) {
            TenacityChallengeFeature.processTenacityChallengeFeature(self, player, fromX, fromZ, 0.25, false, 16, null);
            return;
        }
        int fromBx = self.resolveCountForTimestampPrimary(fromKey);
        int fromBz = self.resolveCountForTimestamp(fromKey);
        int toBx = self.resolveCountForTimestampPrimary(toKey);
        int toBz = self.resolveCountForTimestamp(toKey);
        double dirX = (double) MathKt.getSign(toBx - fromBx);
        double dirZ = (double) MathKt.getSign(toBz - fromBz);
        boolean readyToJump = (player.getX() - fromX) * dirX + (player.getZ() - fromZ) * dirZ >= 0.25;
        if (readyToJump && (TenacityChallengeFeature.elapsedMsPrimary == null || TenacityChallengeFeature.elapsedMsPrimary != toKey)) {
            TenacityChallengeFeature.elapsedMsPrimary = toKey;
            double speedAlong = player.getDeltaMovement().x * dirX + player.getDeltaMovement().z * dirZ;
            NebulaChatLogger.logText(
                "Dojo Tenacity",
                "Jumping on tick " + TenacityChallengeFeature.timestamp
                    + " from " + fromBx + "," + fromBz + " to " + toBx + "," + toBz
                    + " at " + self.resolveLabelForDistance(player.getX())
                    + "," + self.resolveLabelForDistance(player.getZ())
                    + ", " + self.resolveLabelForDistance(speedAlong) + " a tick"
            );
        }
        self.applyEnabled(readyToJump);
    }

    public static void stepOffIntoLava(TenacityChallengeFeature self, LocalPlayer player, long edgeKey) {
        int bx = self.resolveCountForTimestampPrimary(edgeKey);
        int bz = self.resolveCountForTimestamp(edgeKey);
        List<Pair> openSides = new ArrayList<>();
        int sumDx = 0;
        int sumDz = 0;
        for (Object item : TenacityChallengeFeature.itemsExtra) {
            Pair offset = (Pair) item;
            int dx = ((Number) offset.component1()).intValue();
            int dz = ((Number) offset.component2()).intValue();
            if (!TenacityChallengeFeature.seenSet.contains(self.resolveTimestampForCount(bx + dx, bz + dz))) {
                openSides.add(offset);
                sumDx += dx;
                sumDz += dz;
            }
        }
        Vec3 rawDir = resolveExitDirection(openSides, sumDx, sumDz, bx, bz).normalize();
        TenacityChallengeFeature.processTenacityChallengeFeature(
            self,
            player,
            (double) bx + 0.5 + rawDir.x * 1.5,
            (double) bz + 0.5 + rawDir.z * 1.5,
            0.0,
            false,
            16,
            null
        );
    }

    private static Vec3 resolveExitDirection(List<Pair> openSides, int sumDx, int sumDz, int bx, int bz) {
        Vec3 summed = new Vec3((double) sumDx, 0.0, (double) sumDz);
        if (summed.lengthSqr() > 0.0) {
            return summed;
        }
        if (!openSides.isEmpty()) {
            Pair first = openSides.get(0);
            return new Vec3(
                (double) ((Number) first.getFirst()).intValue(),
                0.0,
                (double) ((Number) first.getSecond()).intValue()
            );
        }
        BlockPos center = TenacityChallengeFeature.blockPos;
        return new Vec3((double) (bx - center.getX()), 0.0, (double) (bz - center.getZ()));
    }

    public static void steerAirborneLanding(TenacityChallengeFeature self, LocalPlayer player) {
        if (TenacityChallengeFeature.elapsedMsPrimary == null) {
            return;
        }
        long targetKey = TenacityChallengeFeature.elapsedMsPrimary;
        double simX = player.getX();
        double simY = player.getY();
        double simZ = player.getZ();
        double vx = player.getDeltaMovement().x;
        double vy = player.getDeltaMovement().y;
        double vz = player.getDeltaMovement().z;
        double floorTop = (double) TenacityChallengeFeature.count + 1.0;
        for (int i = 0; i < 40 && (!(vy < 0.0) || !(simY <= floorTop)); i++) {
            simX += vx;
            simY += vy;
            simZ += vz;
            vx *= 0.91;
            vz *= 0.91;
            vy = (vy - 0.08) * 0.98;
        }
        double errX = (double) self.resolveCountForTimestampPrimary(targetKey) + 0.5 - simX;
        double errZ = (double) self.resolveCountForTimestamp(targetKey) + 0.5 - simZ;
        TenacityChallengeFeature.enabledFallback = true;
        int moveX = Math.abs(errX) > 0.25 ? (int) Math.signum(errX) : 0;
        int moveZ = Math.abs(errZ) > 0.25 ? (int) Math.signum(errZ) : 0;
        self.applyPlayer(player, moveX, moveZ, false);
    }

    public static void aimTowardsPoint(LocalPlayer player, double targetX, double targetZ) {
        float desiredYaw = (float) Math.toDegrees(Math.atan2(-(targetX - player.getX()), targetZ - player.getZ()));
        Float prevYaw = TenacityChallengeFeature.factor;
        boolean needsRefresh = prevYaw == null
            || !(Math.abs(Mth.wrapDegrees(prevYaw - desiredYaw)) <= 20.0F)
            || TenacityChallengeFeature.timestamp - TenacityChallengeFeature.timestampPrimary >= 5L;
        if (!needsRefresh) {
            return;
        }
        boolean offTarget = !(Math.abs(Mth.wrapDegrees(player.getYRot() - desiredYaw)) <= 10.0F)
            || !(Math.abs(player.getXRot() - 20.0F) <= 10.0F);
        if (offTarget) {
            TenacityChallengeFeature.factor = desiredYaw;
            TenacityChallengeFeature.timestampPrimary = TenacityChallengeFeature.timestamp;
            RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new ExactAim(new Rotation(desiredYaw, 20.0F)),
                new AimSettings(false),
                false,
                4,
                null
            );
        }
    }

    public static void movePlayerByStep(LocalPlayer player, int stepX, int stepZ, boolean sprintForward) {
        double yawRad = Math.toRadians((double) player.getYRot());
        double forward = (double) (-stepX) * Math.sin(yawRad) + (double) stepZ * Math.cos(yawRad);
        double strafe = (double) stepX * Math.cos(yawRad) + (double) stepZ * Math.sin(yawRad);
        MovementController.OverrideClientInput.INSTANCE.setOverrides(
            forward > 0.5, forward < -0.5, strafe > 0.5, strafe < -0.5, false, false, sprintForward && forward > 0.5
        );
    }

    public static void logJumpLanding(TenacityChallengeFeature self, LocalPlayer player) {
        if (TenacityChallengeFeature.elapsedMsPrimary == null) {
            return;
        }
        long jumpedTarget = TenacityChallengeFeature.elapsedMsPrimary;
        TenacityChallengeFeature.elapsedMsPrimary = null;
        long landedKey = self.resolveTimestampForCount(Mth.floor(player.getX()), Mth.floor(player.getZ()));
        String status = landedKey == jumpedTarget ? "on" : "off";
        NebulaChatLogger.logText(
            "Dojo Tenacity",
            "Landed on tick " + TenacityChallengeFeature.timestamp
                + " at " + self.resolveLabelForDistance(player.getX())
                + "," + self.resolveLabelForDistance(player.getZ())
                + ", " + status + " the block jumped to"
        );
    }
}
