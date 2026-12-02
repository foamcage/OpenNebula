package zip.nebula.client.util.pathfinding.hyperlane.search;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneBlockEntry;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class WalkPathSmoother {
    private WalkPathSmoother() {
    }

    public static float[] computeCumulativeTimes(
        List<PathPoint> rawNodes,
        List<ParkourJump> jumps,
        WalkCosts costs,
        HyperlaneWorldState world
    ) {
        if (rawNodes == null || rawNodes.isEmpty()) {
            return new float[0];
        }
        int n = rawNodes.size();
        float[] times = new float[n];
        times[0] = 0.0F;

        float sprintSpeed = ParkourSimulator.resolveSprintSpeed(costs);
        float sneakSpeedCfg = world != null ? world.getTuningFloat("walk.sneak_speed", 0.23F) : 0.23F;
        float sneakSpeed = Math.max(0.06F, sprintSpeed * Math.min(1.0F, sneakSpeedCfg / 0.39F));
        float liquidStep = costs != null && costs.getLiquidStep() > 0.02F ? costs.getLiquidStep() : 0.14F;
        float stepHeight = costs != null ? costs.stepHeight : 0.6F;

        int jumpCursor = 0;
        int jumpCount = jumps != null ? jumps.size() : 0;
        for (int i = 1; i < n; i++) {
            while (jumpCursor < jumpCount && jumps.get(jumpCursor).getLanding() < i) {
                jumpCursor++;
            }
            ParkourJump matchedJump = (jumpCursor < jumpCount && jumps.get(jumpCursor).getLanding() == i)
                ? jumps.get(jumpCursor)
                : null;
            float delta = matchedJump != null
                ? computeJumpDeltaTicks(matchedJump)
                : computeWalkStepDeltaTicks(rawNodes.get(i - 1), rawNodes.get(i), sprintSpeed, sneakSpeed, liquidStep, stepHeight);
            times[i] = times[i - 1] + delta;
        }
        return times;
    }

    private static float computeJumpDeltaTicks(ParkourJump jump) {
        float settleTicks = jump.isStops() ? 3.0F : 1.0F;
        return Math.max(1, jump.getAirTicks()) + settleTicks;
    }

    private static float computeWalkStepDeltaTicks(
        PathPoint prev,
        PathPoint cur,
        float sprintSpeed,
        float sneakSpeed,
        float liquidStep,
        float stepHeight
    ) {
        Vec3 a = prev.getFeet();
        Vec3 b = cur.getFeet();
        double dy = b.y - a.y;
        double horiz = Math.hypot(b.x - a.x, b.z - a.z);

        float effSpeed = sprintSpeed;
        if (cur.isStateAlternate() || (cur.features & 0x10) != 0) {
            effSpeed = sneakSpeed;
        } else if (cur.isState() || cur.isStatePrimary()) {
            effSpeed = Math.max(0.08F, sprintSpeed * Math.min(1.0F, liquidStep));
        } else if (cur.isStateSecondary()) {
            effSpeed = 0.15F;
        }

        float horizTicks = (float) (horiz / Math.max(0.05F, effSpeed));
        float vertTicks = 0.0F;
        if (cur.isStateSecondary()) {
            vertTicks = (float) (Math.abs(dy) / 0.15);
        } else if (dy > stepHeight + 0.05) {
            vertTicks = 5.5F + (float) Math.max(0.0, (dy - 1.0) * 3.0);
        } else if (dy < -0.65) {
            vertTicks = (float) Math.sqrt((-dy) * 2.0 / 0.08) * 0.65F;
        }
        return Math.max(0.25F, Math.max(horizTicks, vertTicks));
    }

    public static List<PathPoint> smoothPath(
        List<PathPoint> rawNodes,
        List<ParkourJump> jumps,
        boolean smoothEnabled,
        SmoothRules rules,
        WalkCosts costs,
        List<SpatialRegion> avoidRegions,
        HyperlaneWorldState world
    ) {
        if (rawNodes == null || rawNodes.isEmpty()) {
            return List.of();
        }
        int n = rawNodes.size();
        if (!smoothEnabled || n <= 2 || world == null) {
            return new ArrayList<>(rawNodes);
        }

        float maxStep = costs != null ? Math.max(0.6F, costs.stepHeight) : 0.6F;
        boolean[] mandatory = buildMandatoryBarriers(rawNodes, jumps, maxStep);
        List<PathPoint> smoothed = new ArrayList<>(n);
        int idx = 0;
        smoothed.add(rawNodes.get(0));

        while (idx < n - 1) {
            if (mandatory[idx] && idx + 1 < n && isJumpPair(jumps, idx + 1)) {
                idx++;
                smoothed.add(rawNodes.get(idx));
                continue;
            }
            int barrier = idx + 1;
            while (barrier < n - 1 && !mandatory[barrier]) {
                barrier++;
            }
            appendStringPulledSpan(rawNodes, smoothed, idx, barrier, rules, costs, avoidRegions, maxStep, world);
            idx = barrier;
        }
        return smoothed;
    }

    private static boolean[] buildMandatoryBarriers(
        List<PathPoint> rawNodes,
        List<ParkourJump> jumps,
        float maxStep
    ) {
        int n = rawNodes.size();
        boolean[] mandatory = new boolean[n];
        mandatory[0] = true;
        mandatory[n - 1] = true;

        if (jumps != null) {
            for (ParkourJump jump : jumps) {
                int landIdx = jump.getLanding();
                if (landIdx >= 1 && landIdx < n) {
                    mandatory[landIdx - 1] = true;
                    mandatory[landIdx] = true;
                }
            }
        }
        for (int i = 1; i < n - 1; i++) {
            PathPoint prev = rawNodes.get(i - 1);
            PathPoint cur = rawNodes.get(i);
            PathPoint next = rawNodes.get(i + 1);
            if (cur.isState() != prev.isState()
                || cur.isStateSecondary() != prev.isStateSecondary()
                || cur.isStateAlternate() != prev.isStateAlternate()
                || cur.isStateSecondary()
                || cur.isState()
                || Math.abs(cur.getFeet().y - prev.getFeet().y) > maxStep + 0.05
                || Math.abs(next.getFeet().y - cur.getFeet().y) > maxStep + 0.05) {
                mandatory[i] = true;
            }
        }
        return mandatory;
    }

    private static void appendStringPulledSpan(
        List<PathPoint> rawNodes,
        List<PathPoint> smoothed,
        int startIdx,
        int barrier,
        SmoothRules rules,
        WalkCosts costs,
        List<SpatialRegion> avoidRegions,
        float maxStep,
        HyperlaneWorldState world
    ) {
        int cur = startIdx;
        while (cur < barrier) {
            int bestNext = cur + 1;
            int maxLookahead = Math.min(barrier, cur + 32);
            for (int cand = maxLookahead; cand > cur + 1; cand--) {
                if (canShortcut(rawNodes, cur, cand, rules, costs, avoidRegions, maxStep, world)) {
                    bestNext = cand;
                    break;
                }
            }
            cur = bestNext;
            smoothed.add(rawNodes.get(cur));
        }
    }

    private static boolean isJumpPair(List<ParkourJump> jumps, int landingIdx) {
        if (jumps == null || jumps.isEmpty()) {
            return false;
        }
        for (int i = 0, n = jumps.size(); i < n; i++) {
            if (jumps.get(i).getLanding() == landingIdx) {
                return true;
            }
        }
        return false;
    }

    private static boolean canShortcut(
        List<PathPoint> rawNodes,
        int i,
        int j,
        SmoothRules rules,
        WalkCosts costs,
        List<SpatialRegion> avoidRegions,
        float maxStep,
        HyperlaneWorldState world
    ) {
        PathPoint a = rawNodes.get(i);
        PathPoint b = rawNodes.get(j);
        Vec3 fa = a.getFeet();
        Vec3 fb = b.getFeet();

        if (Math.abs(fb.y - fa.y) > maxStep + 0.08) {
            return false;
        }
        if (a.isState() || b.isState() || a.isStateSecondary() || b.isStateSecondary()
            || a.isStateAlternate() || b.isStateAlternate()) {
            return false;
        }
        if (violatesSmoothRules(fa, fb, rules, world) || SearchModels.segmentHitsRegions(avoidRegions, fa, fb)) {
            return false;
        }
        NativePathfinderBridge.LineCheck check = world.checkDirectLine(fa, fb);
        if (check != null && (!check.isExists() || check.hasBigYChange() || check.hasLiquid())) {
            return false;
        }
        return world.hasDirectLineOfWalk(fa, fb, costs);
    }

    private static boolean violatesSmoothRules(Vec3 fa, Vec3 fb, SmoothRules rules, HyperlaneWorldState world) {
        if (rules == null) {
            return false;
        }
        List<?> noShortcut = rules.getNoShortcut();
        if (noShortcut != null && !noShortcut.isEmpty()) {
            for (Object boxObj : noShortcut) {
                AABB box = ((AABB) boxObj).inflate(0.32, 0.05, 0.32);
                if (segmentIntersectsBox(fa, fb, box)) {
                    return true;
                }
            }
        }
        return rules.isSlimeGuard() && segmentCrossesSlime(fa, fb, world);
    }

    private static boolean segmentIntersectsBox(Vec3 a, Vec3 b, AABB box) {
        return box.contains(a) || box.contains(b) || box.clip(a, b).isPresent();
    }

    private static boolean segmentCrossesSlime(Vec3 a, Vec3 b, HyperlaneWorldState world) {
        int samples = Math.clamp((int) Math.ceil(a.distanceTo(b) * 2.0), 2, 48);
        for (int s = 0; s <= samples; s++) {
            Vec3 p = a.lerp(b, (double) s / (double) samples);
            HyperlaneBlockEntry entry = world.getBlockEntryAt(
                (int) Math.floor(p.x),
                (int) Math.floor(p.y - 0.05),
                (int) Math.floor(p.z)
            );
            if (entry.isSlime()) {
                return true;
            }
        }
        return false;
    }
}
