package zip.nebula.client.feature.dojo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class ControlAimPredictor {
    public static final ControlAimPredictor INSTANCE = new ControlAimPredictor();
    public static final double[] distanceArray = new double[]{
        2.95, 2.97, 2.94, 2.94, 2.94, 2.95, 2.91, 2.88, 2.88, 2.81,
        2.75, 2.44, 2.31, 2.09, 1.75, 1.66, 1.38, 1.19, 1.09, 1.03,
        1.06, 1.06, 1.06, 1.03, 1.03, 1.06, 1.16, 1.41, 1.56, 1.84,
        2.09, 2.28, 2.53, 2.69, 2.81, 2.84, 2.84, 2.88, 2.91, 2.91,
        2.91, 2.91, 2.94, 2.88, 2.97, 2.85, 2.69, 2.44, 2.25, 2.06,
        1.75, 1.53, 1.31, 0.97, 0.81, 0.59, 0.38, 0.16, 0.0, 0.0,
        0.0, 0.0, 0.03, 0.0, 0.0, 0.03, 0.0, 0.0, 0.02, 0.0,
        0.03, 0.01, 0.13, 0.38, 0.59, 0.84, 0.97, 1.28, 1.53, 1.62,
        1.88, 1.91, 1.91, 1.94, 1.94, 1.94, 1.94, 1.91, 1.93, 1.94,
        1.91, 1.85, 1.66, 1.56, 1.39, 1.12, 1.0, 1.03, 1.03, 1.01,
        1.03, 1.03, 1.03, 1.03, 1.03, 1.03, 1.03, 1.03, 1.03, 1.07,
        1.12, 1.41, 1.66, 1.72, 2.0, 2.22, 2.53, 2.75, 2.94, 2.97,
        2.97, 2.97, 2.95, 2.97, 2.91, 2.94, 2.85, 2.81, 2.79, 2.53,
        2.31, 2.09, 1.66, 1.62, 1.44, 1.25, 0.91, 0.73, 0.56, 0.22,
        0.05, 0.03, 0.03, 0.03, 0.03, 0.03, 0.13, 0.03, 0.09, 0.03,
        0.03, 0.09, 0.03, 0.02, 0.05, 0.03, 0.11, 0.0, 0.03, 0.03,
        0.02, 0.0, 0.03, 0.02, 0.06, 0.03, 0.0, 0.03, 0.02, 0.02,
        0.02, 0.02, 0.0, 0.02, 0.0, 0.02, 0.0, 0.02, 0.0, 0.0,
        0.05, 0.05, 0.19, 0.41, 0.56, 0.84, 1.09, 1.31, 1.53, 1.81,
        1.84, 1.89, 1.88, 1.88, 1.92, 1.94, 1.91, 1.91, 1.91, 1.92,
        1.91, 1.94, 1.91, 1.88, 1.94, 1.88, 1.91, 1.84, 1.75, 1.53,
        1.31, 1.06, 0.84, 0.56, 0.41, 0.12, 0.06, 0.03, 0.03, 0.05,
        0.06, 0.06, 0.06, 0.03, 0.0, 0.12, 0.12, 0.34, 0.59, 0.81,
        1.06, 1.28, 1.53, 1.75, 1.97, 2.19, 2.41, 2.75, 2.84, 2.9
    };
    public static Vec3 vec;
    public static double distance;

    public final Vec3 getVec() {
        return vec;
    }

    public final void applyBlockPos(BlockPos pos) {
        vec = Vec3.atBottomCenterOf(pos);
        distance = (double) pos.getY() - 1.0;
    }

    public final double resolveDistanceForVec(Vec3 vec2) {
        double dx = vec2.x - this.getVec().x;
        double dz = vec2.z - this.getVec().z;
        double clampedDx = RangesKt.coerceIn(dx, -15.0, 15.0);
        double clampedDz = RangesKt.coerceIn(dz, -15.0, 15.0);
        double perimeterPos;
        if (Math.abs(dx) >= Math.abs(dz)) {
            perimeterPos = dx > 0.0 ? 30.0 + clampedDz + 15.0 : 90.0 + (15.0 - clampedDz);
        } else {
            perimeterPos = dz < 0.0 ? clampedDx + 15.0 : 60.0 + (15.0 - clampedDx);
        }
        return this.transformDistancePrimary(perimeterPos);
    }

    public final double transformDistance(double doubleVal, double doubleVal2) {
        double value = this.transformDistancePrimary(doubleVal2 - doubleVal);
        return value > 60.0 ? value - 120.0 : value;
    }

    public final Vec3 resolveVecForItems(List list, double doubleVal) {
        TimestampHolder latest = (TimestampHolder) CollectionsKt.lastOrNull(list);
        if (latest == null) {
            return null;
        }
        if (this.canHandleItems(list)) {
            TimestampHolder previous = (TimestampHolder) list.get(list.size() - 2);
            return latest.getVec().lerp(previous.getVec(), 0.5).add(0.0, 2.1, 0.0);
        }
        double ticksAhead = Math.max(0.0, doubleVal - (double) latest.getTimestamp());
        double projectedDist = this.transformDistancePrimary(
            this.resolveDistanceForVec(latest.getVec()) + this.resolveDistanceForItems(list) * ticksAhead
        );
        Pair offset = this.resolvePairForDistance(projectedDist);
        double offsetX = ((Number) offset.component1()).doubleValue();
        double offsetZ = ((Number) offset.component2()).doubleValue();
        double targetY = distance + this.transformDistance(projectedDist) + this.resolveDistanceForItems(list, ticksAhead) + 2.1;
        return new Vec3(this.getVec().x + offsetX, targetY, this.getVec().z + offsetZ);
    }

    private Pair resolvePairForDistance(double doubleVal) {
        double value = this.transformDistancePrimary(doubleVal);
        if (value < 30.0) {
            return TuplesKt.to(value - 15.0, -15.0);
        }
        if (value < 60.0) {
            return TuplesKt.to(15.0, value - 45.0);
        }
        if (value < 90.0) {
            return TuplesKt.to(75.0 - value, 15.0);
        }
        return TuplesKt.to(-15.0, 105.0 - value);
    }

    private double transformDistance(double doubleVal) {
        double scaled = this.transformDistancePrimary(doubleVal) * 2.0;
        int idx = (int) Math.floor(scaled);
        double frac = scaled - (double) idx;
        double low = distanceArray[idx % distanceArray.length];
        double high = distanceArray[(idx + 1) % distanceArray.length];
        return low * (1.0 - frac) + high * frac;
    }

    private double transformDistancePrimary(double doubleVal) {
        return (doubleVal % 120.0 + 120.0) % 120.0;
    }

    private boolean canHandleItems(List list) {
        List<Double> deltas = this.computeRecentDeltas(list);
        if (deltas.size() != 3) {
            return false;
        }
        for (double delta : deltas) {
            if (!(Math.abs(delta) >= 0.05)) {
                return false;
            }
        }
        for (int i = 0; i < deltas.size() - 1; i++) {
            if (!(deltas.get(i) * deltas.get(i + 1) < 0.0)) {
                return false;
            }
        }
        return true;
    }

    private List<Double> computeRecentDeltas(List list) {
        Iterator it = CollectionsKt.takeLast(list, 4).iterator();
        if (!it.hasNext()) {
            return CollectionsKt.emptyList();
        }
        List<Double> deltas = new ArrayList<>();
        TimestampHolder previous = (TimestampHolder) it.next();
        while (it.hasNext()) {
            TimestampHolder current = (TimestampHolder) it.next();
            double delta = this.transformDistance(
                this.resolveDistanceForVec(previous.getVec()),
                this.resolveDistanceForVec(current.getVec())
            );
            deltas.add(delta);
            previous = current;
        }
        return deltas;
    }

    private double resolveDistanceForItems(List list) {
        List<Double> velocities = this.computeRecentVelocities(list);
        Double lastMoving = findLastMovingVelocity(velocities);
        if (lastMoving == null) {
            return 0.0;
        }
        double sign = Math.signum(lastMoving);
        List<Double> magnitudes = new ArrayList<>(velocities.size());
        for (double velocity : velocities) {
            magnitudes.add(Math.abs(velocity));
        }
        List<Double> sorted = CollectionsKt.sorted(magnitudes);
        return sign * sorted.get(sorted.size() / 2);
    }

    private List<Double> computeRecentVelocities(List list) {
        Iterator it = CollectionsKt.takeLast(list, 4).iterator();
        if (!it.hasNext()) {
            return CollectionsKt.emptyList();
        }
        List<Double> velocities = new ArrayList<>();
        TimestampHolder previous = (TimestampHolder) it.next();
        while (it.hasNext()) {
            TimestampHolder current = (TimestampHolder) it.next();
            double deltaDist = this.transformDistance(
                this.resolveDistanceForVec(previous.getVec()),
                this.resolveDistanceForVec(current.getVec())
            );
            velocities.add(deltaDist / (double) (current.getTimestamp() - previous.getTimestamp()));
            previous = current;
        }
        return velocities;
    }

    private static Double findLastMovingVelocity(List<Double> velocities) {
        for (int i = velocities.size() - 1; i >= 0; i--) {
            double value = velocities.get(i);
            if (Math.abs(value) > 0.01) {
                return value;
            }
        }
        return null;
    }

    private double resolveDistanceForItems(List list, double doubleVal) {
        if (list.size() < 2) {
            return 0.0;
        }
        TimestampHolder latest = (TimestampHolder) list.get(list.size() - 1);
        TimestampHolder previous = (TimestampHolder) list.get(list.size() - 2);
        double heightOffset = this.computeDistance(latest);
        if (heightOffset <= 0.25) {
            return 0.0;
        }
        double verticalVel = (heightOffset - this.computeDistance(previous))
            / (double) (latest.getTimestamp() - previous.getTimestamp());
        return RangesKt.coerceIn(heightOffset + verticalVel * doubleVal - 0.025 * doubleVal * doubleVal, 0.0, 2.7);
    }

    private double computeDistance(TimestampHolder timestampHolder) {
        return timestampHolder.getVec().y - distance - this.transformDistance(this.resolveDistanceForVec(timestampHolder.getVec()));
    }

    public record TimestampHolder(long timestamp, Vec3 vec) {
        public long getTimestamp() {
            return this.timestamp;
        }

        public Vec3 getVec() {
            return this.vec;
        }
    }
}
