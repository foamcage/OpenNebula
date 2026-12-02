package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.search.PlanMix;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.rotation.core.Rotation;

public final class SearchModels {
    public static final int STATUS_FOUND = 0;
    public static final int STATUS_EXHAUSTED = 1;
    public static final int STATUS_BUDGET = 2;
    public static final int STATUS_CANCELLED = 3;
    public static final int STATUS_UNPROVEN = 4;

    public static final int MODE_WALK = 1;
    public static final int MODE_FLY = 2;
    public static final int MODE_ETHERWARP = 4;
    public static final int MODE_AOTV = 8;
    public static final int MODE_WALK_AT_END = 16;
    public static final int MODE_WARP_AT_END = 32;

    public static final int MOTION_STANDING = 0;
    public static final int MOTION_FLYING = 1;
    public static final int MOTION_FALLING = 2;

    private SearchModels() {
    }

    public record BlockPair(BlockPos from, BlockPos to) {
        public BlockPair {
            Objects.requireNonNull(from, "from");
            Objects.requireNonNull(to, "to");
        }
    }

    public record MouseGridSpec(Rotation origin, double degreesPerStep) {
        public boolean isEnabled() {
            return this.degreesPerStep > 1.0E-6 && Double.isFinite(this.degreesPerStep);
        }

        public Rotation snap(Rotation raw) {
            if (raw == null || !this.isEnabled()) {
                return raw;
            }
            float originYaw = this.origin != null ? this.origin.getYaw() : 0.0F;
            float originPitch = this.origin != null ? this.origin.getPitch() : 0.0F;
            double dYaw = wrapDegrees(raw.getYaw() - originYaw);
            double dPitch = raw.getPitch() - originPitch;
            long yawStep = Math.round(dYaw / this.degreesPerStep);
            long pitchStep = Math.round(dPitch / this.degreesPerStep);
            float snappedYaw = (float) (originYaw + yawStep * this.degreesPerStep);
            float snappedPitch = clampPitch((float) (originPitch + pitchStep * this.degreesPerStep));
            return new Rotation(snappedYaw, snappedPitch);
        }

        public Rotation stepOffset(Rotation baseSnap, int dYawSteps, int dPitchSteps) {
            if (baseSnap == null || !this.isEnabled()) {
                return baseSnap;
            }
            float yaw = (float) (baseSnap.getYaw() + dYawSteps * this.degreesPerStep);
            float pitch = clampPitch((float) (baseSnap.getPitch() + dPitchSteps * this.degreesPerStep));
            return new Rotation(yaw, pitch);
        }
    }

    public static float wrapDegrees(float deg) {
        float wrapped = deg % 360.0F;
        if (wrapped <= -180.0F) {
            wrapped += 360.0F;
        } else if (wrapped > 180.0F) {
            wrapped -= 360.0F;
        }
        return wrapped;
    }

    public static double wrapDegrees(double deg) {
        double wrapped = deg % 360.0;
        if (wrapped <= -180.0) {
            wrapped += 360.0;
        } else if (wrapped > 180.0) {
            wrapped -= 360.0;
        }
        return wrapped;
    }

    public static float clampPitch(float pitch) {
        return Math.clamp(pitch, -90.0F, 90.0F);
    }

    public static Rotation rotationBetween(Vec3 eye, Vec3 target) {
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horiz = Math.hypot(dx, dz);
        float yaw = (float) (-Math.toDegrees(Math.atan2(dx, dz)));
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));
        return new Rotation(wrapDegrees(yaw), clampPitch(pitch));
    }

    public static float angularDistanceDegrees(Rotation a, Rotation b) {
        if (a == null || b == null) {
            return 0.0F;
        }
        float dYaw = wrapDegrees(b.getYaw() - a.getYaw());
        float dPitch = b.getPitch() - a.getPitch();
        return (float) Math.hypot(dYaw, dPitch);
    }

    public static double distanceToRegion(SpatialRegion region, Vec3 pos) {
        if (region instanceof SpatialRegion.Box boxRegion) {
            AABB b = boxRegion.getBox();
            double dx = axisGap(pos.x, b.minX, b.maxX);
            double dy = axisGap(pos.y, b.minY, b.maxY);
            double dz = axisGap(pos.z, b.minZ, b.maxZ);
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
        if (region instanceof SpatialRegion.Sphere sphereRegion) {
            return Math.max(0.0, pos.distanceTo(sphereRegion.getCenter()) - sphereRegion.getRadius());
        }
        return region.containsPoint(pos) ? 0.0 : Double.POSITIVE_INFINITY;
    }

    private static double axisGap(double val, double min, double max) {
        if (val < min) {
            return min - val;
        }
        return val > max ? val - max : 0.0;
    }

    public static boolean isExcludedPoint(List<SpatialRegion> regions, Vec3 feetPos) {
        if (regions == null || regions.isEmpty()) {
            return false;
        }
        Vec3 bodyMid = new Vec3(feetPos.x, feetPos.y + 0.9, feetPos.z);
        for (int i = 0, n = regions.size(); i < n; i++) {
            SpatialRegion r = regions.get(i);
            if (r.containsPoint(feetPos) || r.containsPoint(bodyMid)) {
                return true;
            }
        }
        return false;
    }

    public static boolean segmentHitsRegions(List<SpatialRegion> regions, Vec3 a, Vec3 b) {
        if (regions == null || regions.isEmpty()) {
            return false;
        }
        int steps = Math.clamp((int) Math.ceil(a.distanceTo(b) * 2.0), 2, 64);
        for (int s = 0; s <= steps; s++) {
            if (isExcludedPoint(regions, a.lerp(b, (double) s / (double) steps))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isInsideAnyBox(List<AABB> boxes, Vec3 feetPos, double inflateHoriz) {
        if (boxes == null || boxes.isEmpty()) {
            return false;
        }
        for (int i = 0, n = boxes.size(); i < n; i++) {
            AABB b = boxes.get(i);
            if (feetPos.x >= b.minX - inflateHoriz
                && feetPos.x <= b.maxX + inflateHoriz
                && feetPos.y + 1.8 >= b.minY
                && feetPos.y <= b.maxY
                && feetPos.z >= b.minZ - inflateHoriz
                && feetPos.z <= b.maxZ + inflateHoriz) {
                return true;
            }
        }
        return false;
    }

    public record WalkSearchRequest(
        SearchBudget budget,
        Vec3 start,
        List<Vec3> goals,
        float radius,
        WalkCosts costs,
        boolean smooth,
        SmoothRules smoothRules,
        List<SpatialRegion> avoid
    ) {
    }

    public record WalkSearchResult(
        int statusCode,
        float cost,
        int expanded,
        List<PathPoint> smoothNodes,
        List<PathPoint> rawNodes,
        List<ParkourJump> jumps,
        float[] cumulativeTimes
    ) {
        public static WalkSearchResult empty(int statusCode, int expanded) {
            return new WalkSearchResult(
                statusCode,
                -1.0F,
                expanded,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                new float[0]
            );
        }

        public List<Float> timesAsList() {
            if (this.cumulativeTimes == null || this.cumulativeTimes.length == 0) {
                return Collections.emptyList();
            }
            List<Float> out = new ArrayList<>(this.cumulativeTimes.length);
            for (float t : this.cumulativeTimes) {
                out.add(t);
            }
            return out;
        }
    }

    public record HybridPlanRequest(
        SearchBudget budget,
        int planId,
        Vec3 start,
        boolean startFlying,
        Vec3 goal,
        float radius,
        int modesMask,
        PathTimingProfile timing,
        WalkCosts walkCosts,
        double etherwarpRange,
        double etherwarpEyeHeight,
        boolean zpew,
        int etherwarpSuccessors,
        int aotvDistance,
        double aotvEyeHeight,
        MouseGridSpec gcdGrid,
        boolean smooth,
        SmoothRules smoothRules,
        double flyMargin,
        int maxAnchors,
        List<BlockPos> avoidBlocks,
        List<EtherwarpTarget> stages,
        List<AABB> noTeleport,
        List<SpatialRegion> blacklisted,
        float takeoffRise,
        ModeWeights weights
    ) {
        public boolean hasWalk() {
            return (this.modesMask & MODE_WALK) != 0;
        }

        public boolean hasFly() {
            return (this.modesMask & MODE_FLY) != 0;
        }

        public boolean hasEtherwarp() {
            return (this.modesMask & MODE_ETHERWARP) != 0;
        }

        public boolean hasAotv() {
            return (this.modesMask & MODE_AOTV) != 0;
        }

        public boolean hasWalkAtEnd() {
            return (this.modesMask & MODE_WALK_AT_END) != 0;
        }

        public boolean hasWarpAtEnd() {
            return (this.modesMask & MODE_WARP_AT_END) != 0;
        }

        public HybridPlanRequest withStartAndGoal(
            SearchBudget nextBudget,
            Vec3 nextStart,
            boolean nextStartFlying,
            Vec3 nextGoal,
            List<BlockPos> mergedAvoid
        ) {
            return new HybridPlanRequest(
                nextBudget,
                this.planId,
                nextStart,
                nextStartFlying,
                nextGoal,
                this.radius,
                this.modesMask,
                this.timing,
                this.walkCosts,
                this.etherwarpRange,
                this.etherwarpEyeHeight,
                this.zpew,
                this.etherwarpSuccessors,
                this.aotvDistance,
                this.aotvEyeHeight,
                this.gcdGrid,
                this.smooth,
                this.smoothRules,
                this.flyMargin,
                this.maxAnchors,
                mergedAvoid,
                this.stages,
                this.noTeleport,
                this.blacklisted,
                this.takeoffRise,
                this.weights
            );
        }
    }

    public record ReplanFullRequest(
        SearchBudget budget,
        int planId,
        Vec3 from,
        int motionCode,
        int segmentIndex,
        Rotation view,
        List<BlockPos> avoidBlocks,
        List<BlockPair> refusedPairs,
        boolean fresh
    ) {
    }

    public record RetargetPosRequest(
        SearchBudget budget,
        int planId,
        Vec3 newGoal,
        Vec3 from,
        int motionCode
    ) {
    }

    public record HybridPlanResult(
        int statusCode,
        float cost,
        int expanded,
        List<PathSegment> segments,
        PlanMix mix
    ) {
        public static HybridPlanResult empty(int statusCode, int expanded) {
            return new HybridPlanResult(
                statusCode,
                -1.0F,
                expanded,
                Collections.emptyList(),
                new PlanMix(0.0F, 0.0F, 0.0F, 0.0F)
            );
        }
    }

    public static final class StoredHybridPlan {
        public final int planId;
        public volatile HybridPlanRequest baseRequest;
        public volatile HybridPlanResult lastResult;
        private final Set<BlockPos> accumulatedAvoid = new LinkedHashSet<>();
        private final Set<BlockPair> accumulatedRefused = new LinkedHashSet<>();

        public StoredHybridPlan(int planId, HybridPlanRequest baseRequest, HybridPlanResult lastResult) {
            this.planId = planId;
            this.baseRequest = baseRequest;
            this.lastResult = lastResult;
            addAllAvoid(this.accumulatedAvoid, baseRequest.avoidBlocks());
        }

        public synchronized void mergeFailures(List<BlockPos> avoid, List<BlockPair> refused, boolean fresh) {
            if (fresh) {
                this.accumulatedAvoid.clear();
                this.accumulatedRefused.clear();
                addAllAvoid(this.accumulatedAvoid, this.baseRequest.avoidBlocks());
            }
            addAllAvoid(this.accumulatedAvoid, avoid);
            if (refused != null) {
                for (BlockPair pair : refused) {
                    if (pair != null) {
                        this.accumulatedRefused.add(new BlockPair(pair.from().immutable(), pair.to().immutable()));
                    }
                }
            }
        }

        private static void addAllAvoid(Set<BlockPos> target, List<BlockPos> source) {
            if (source == null) {
                return;
            }
            for (BlockPos p : source) {
                if (p != null) {
                    target.add(p.immutable());
                }
            }
        }

        public synchronized List<BlockPos> snapshotAvoid() {
            return new ArrayList<>(this.accumulatedAvoid);
        }

        public synchronized Set<BlockPair> snapshotRefused() {
            return new LinkedHashSet<>(this.accumulatedRefused);
        }
    }

    public static final class PlanCache {
        private static final int MAX_CACHED_PLANS = 64;
        private static final Map<Integer, StoredHybridPlan> CACHE = new LinkedHashMap<>(32, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, StoredHybridPlan> eldest) {
                return this.size() > MAX_CACHED_PLANS;
            }
        };

        private PlanCache() {
        }

        public static synchronized void put(int planId, StoredHybridPlan plan) {
            if (planId > 0 && plan != null) {
                CACHE.put(planId, plan);
            }
        }

        public static synchronized StoredHybridPlan get(int planId) {
            return CACHE.get(planId);
        }

        public static synchronized void remove(int planId) {
            CACHE.remove(planId);
        }
    }
}
