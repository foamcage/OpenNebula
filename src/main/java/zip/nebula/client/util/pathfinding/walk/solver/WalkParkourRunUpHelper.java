package zip.nebula.client.util.pathfinding.walk.solver;

import java.util.ArrayList;
import java.util.List;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.AlternatePositionEntry;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkPathCandidate;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutorHelpers;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutorSolver;
import zip.nebula.client.util.pathfinding.walk.WalkPathModels;
import zip.nebula.client.util.pathfinding.walk.WalkPathParkour;
import zip.nebula.client.util.pathfinding.walk.WalkPathPlanStep;

/** Parkour hop-run search, run-up placement, and jump look-yaw helpers for {@link WalkPathExecutor}. */
public final class WalkParkourRunUpHelper {
    private WalkParkourRunUpHelper() {}

    public static boolean hasCountSecondary(WalkPathExecutor self, int idx) {
        RouteJump routeJump = findHopJumpEndingAt(self, idx);
        if (routeJump == null) {
            return false;
        }
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        if (!canRunHopSearch(self, sim, idx)) {
            return false;
        }
        List<WalkPathParkour> candidates = buildHopCandidates(self, sim, routeJump);
        Boolean searchResult = evaluateHopCandidates(self, idx, candidates);
        if (searchResult != null) {
            return searchResult;
        }
        if (self.currentCount >= candidates.size()) {
            self.walkConfig.recordText(
                "PARKOUR_HOP_RUN none of " + candidates.size() + " run-ups from "
                    + sim.getPosition() + " (view " + sim.getFactorAlt() + ") makes the jump"
            );
            self.currentCount = 0;
            self.pendingCount = -1;
            return false;
        }
        stepHopSearchWaitTick(self, sim, routeJump, idx, candidates.size());
        return true;
    }

    private static RouteJump findHopJumpEndingAt(WalkPathExecutor self, int idx) {
        RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
        if (routeJump == null || routeJump.getJump().getHops() <= 0) {
            return null;
        }
        return routeJump;
    }

    private static boolean canRunHopSearch(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        return self.pendingCount == idx
            && sim.isEnabled()
            && !sim.isStatePrimary()
            && !(sim.getSecondaryPosition().horizontalDistanceSqr() >= 4.0E-4);
    }

    private static List<WalkPathParkour> buildHopCandidates(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        RouteJump routeJump
    ) {
        int[] turnOffsets = routeJump.getJump().getTurnAt() >= 0
            ? ArraysKt.plus(new int[]{0}, WalkPathExecutor.EXTENDED_COUNT_ARRAY)
            : new int[]{0};
        List<?> hopTicks = WalkPathExecutorSolver.resolveItems(self, sim, routeJump.getJump());
        List<WalkPathParkour> result = new ArrayList<>();
        for (float factor : WalkPathExecutor.SECONDARY_FACTOR_ARRAY) {
            for (Object item : hopTicks) {
                appendTurnCandidates(result, turnOffsets, factor, ((Number) item).intValue());
            }
        }
        return result;
    }

    private static void appendTurnCandidates(
        List<WalkPathParkour> out,
        int[] turnOffsets,
        float factor,
        int hopTick
    ) {
        for (int turnOffset : turnOffsets) {
            out.add(createHopParkour(turnOffset, factor, hopTick));
        }
    }

    private static WalkPathParkour createHopParkour(int turnOffset, float factor, int hopTick) {
        WalkPathParkour base = new WalkPathParkour(true, true, turnOffset, true, factor);
        return WalkPathParkour.copyWithDefaults(
            base,
            null,
            0.0F,
            0,
            hopTick + base.getCountAlt(),
            null,
            false,
            false,
            false,
            0,
            null,
            false,
            0,
            false,
            false,
            false,
            false,
            false,
            false,
            0,
            false,
            0,
            0,
            0.0F,
            0,
            false,
            0.0F,
            67108855,
            null
        );
    }

    private static Boolean evaluateHopCandidates(
        WalkPathExecutor self,
        int idx,
        List<WalkPathParkour> candidates
    ) {
        int evaluated = 0;
        while (self.currentCount < candidates.size() && (evaluated == 0 || !WalkPathExecutorHelpers.isStateSecondary(self))) {
            WalkPathParkour parkour = candidates.get(self.currentCount++);
            evaluated++;
            AlternatePositionEntry entry = new AlternatePositionEntry(
                self, parkour, idx, parkour.getPrimaryCount() + 1, 0, 8, null
            );
            WalkPathCandidate candidate = WalkPathExecutor.invokeWithDefaults(self, entry, null, 2, null);
            if (candidate != null && !candidate.isBlocked() && candidate.getEndIndex() > idx) {
                Vec3 end = ((WalkPathPlanStep) CollectionsKt.last(candidate.getSteps())).getEnd();
                self.walkConfig.recordText(
                    "PARKOUR_HOP_RUN " + parkour.formatText() + " lands at " + end
                        + ", " + (self.currentCount - 1) + " forecast before it"
                );
                self.currentCount = 0;
                WalkPathExecutorSolver.resetState(self, candidate);
                return WalkPathExecutorHelpers.isStateExtended(self);
            }
        }
        return null;
    }

    private static void stepHopSearchWaitTick(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        RouteJump routeJump,
        int idx,
        int candidateCount
    ) {
        self.primaryText = "hop run search (" + self.currentCount + " of " + candidateCount + ")";
        WalkPathExecutor.invokeWithDefaults(
            self,
            self.movementDriver,
            sim,
            idx,
            null,
            false,
            null,
            false,
            null,
            routeJump.getJump().getYaw(),
            0,
            null,
            1784,
            null
        );
        self.stateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        self.stateValue.applyPlayerPhysicsSimulator(sim);
        WalkPathExecutorHelpers.stepPhysics(self, sim);
        WalkPathExecutor.invokeWithDefaultsAlt(self, sim, null, 2, null);
        self.primaryPosition = sim.getPosition();
        self.fallbackCount = 0;
        self.directCount = 0;
        self.extendedCount = 0;
    }

    public static void processRunUp(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        RouteJump routeJump,
        int idx
    ) {
        double runway = routeJump.getJump().getRunway();
        if (runway < 0.25) {
            return;
        }
        double yawRad = Math.toRadians(routeJump.getJump().getYaw());
        Vec3 dir = new Vec3(-Math.sin(yawRad), 0.0, Math.cos(yawRad));
        Vec3 delta = routeJump.getJump().getTakeoff().subtract(sim.getPosition()).multiply(1.0, 0.0, 1.0);
        double ahead = delta.dot(dir);
        double lateral = Math.abs(delta.x * dir.z - delta.z * dir.x);
        Vec3 rawStart = routeJump.getJump().getTakeoff().subtract(dir.scale(runway));
        Vec3 baseStart = new Vec3(rawStart.x, sim.getDistanceAlternate(), rawStart.z);
        double backoff = findStandableBackoff(self, baseStart, dir);
        Vec3 startPos = baseStart.subtract(dir.scale(backoff));
        boolean offLine = lateral > 1.0;
        boolean needsRunUp = offLine || (!(ahead > runway + 1.0) && !(runway - ahead < 0.25));
        if (!needsRunUp) {
            return;
        }
        if ((offLine || ahead < -1.0) && !WalkPathExecutorSolver.isPosition(self, sim.getPosition(), startPos)) {
            self.walkConfig.recordText(
                "PARKOUR_RUN_UP none: no straight walk to " + startPos + " from=" + sim.getPosition()
                    + " ahead=" + ahead + " lateral=" + lateral + " runway=" + runway
            );
            return;
        }
        commitRunUpStart(self, sim, routeJump, idx, startPos, ahead, runway, lateral, offLine);
    }

    private static double findStandableBackoff(WalkPathExecutor self, Vec3 baseStart, Vec3 dir) {
        double candidate = 0.5;
        while (WalkPathExecutor.isDistance(candidate)) {
            if (isBackoffSegmentStandable(self, baseStart, dir, candidate)) {
                return candidate;
            }
            candidate = WalkPathExecutor.resolveValue(candidate);
        }
        return 0.0;
    }

    private static boolean isBackoffSegmentStandable(
        WalkPathExecutor self,
        Vec3 baseStart,
        Vec3 dir,
        double distance
    ) {
        for (int step = 0; step <= 4; step++) {
            Vec3 sample = baseStart.subtract(dir.scale(distance * step / 4.0));
            if (!WalkPathExecutorSolver.isPosition(self, sample)) {
                return false;
            }
        }
        return true;
    }

    private static void commitRunUpStart(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        RouteJump routeJump,
        int idx,
        Vec3 startPos,
        double ahead,
        double runway,
        double lateral,
        boolean offLine
    ) {
        self.previousCount = self.nextCount == idx ? self.previousCount + 1 : 1;
        self.nextCount = idx;
        if (self.previousCount > 2) {
            List<KeyNode> items = self.walkConfig.getItems();
            self.pair = TuplesKt.to(
                WalkPathExecutorHelpers.createBlockPos(self, items.get(routeJump.getLaunch())),
                WalkPathExecutorHelpers.createBlockPos(self, items.get(idx))
            );
            self.secondaryEnabled = true;
            self.walkConfig.recordText("PARKOUR_RUN_UP refused " + self.pair + " after 2 back-ups at " + sim.getPosition());
            return;
        }
        self.secondaryStateValue = new WalkPathModels.PrimaryPositionEntry(
            routeJump, idx, startPos, 0, false, 0.0, offLine, 56, null
        );
        self.pendingQueue.clear();
        self.secondaryNestedState = WalkPathExecutorHelpers.createDefaultParkour();
        self.walkConfig.recordText(
            "PARKOUR_RUN_UP start=" + startPos + " from=" + sim.getPosition()
                + " ahead=" + ahead + " runway=" + runway
                + " lateral=" + lateral + " yaw=" + routeJump.getJump().getYaw()
        );
    }

    public static boolean isCountPrimary(WalkPathExecutor self, int idx) {
        WalkPathModels.PrimaryPositionEntry entry = self.secondaryStateValue;
        if (entry == null) {
            return false;
        }
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        Vec3 toTarget = entry.getPosition().subtract(sim.getPosition()).multiply(1.0, 0.0, 1.0);
        Vec3 leadTarget = toTarget.subtract(sim.getSecondaryPosition().multiply(1.0, 0.0, 1.0).scale(2.2));
        boolean there = isAtRunUpTarget(entry, leadTarget);
        double stopSq = entry.isEnabled() ? 1.0E-8 : 4.0E-4;
        boolean stopped = sim.getSecondaryPosition().horizontalDistanceSqr() < stopSq;
        boolean aligned = !entry.isEnabled()
            || Math.abs(Mth.wrapDegrees(sim.getFactorAlt() - entry.getClientClass().getJump().getYaw())) <= 0.25F;
        int tickLimit = entry.isEnabled() ? 200 : 40;
        boolean shouldStep = idx == entry.getCount()
            && sim.isEnabled()
            && !sim.isStatePrimary()
            && entry.getPrimaryCount() < tickLimit
            && (!there || !stopped || !aligned);
        if (!shouldStep) {
            return finishRunUp(self, sim, entry, idx, toTarget, there, stopped, aligned);
        }
        stepRunUpAlignment(self, sim, entry, idx, toTarget, leadTarget, there);
        return true;
    }

    private static boolean isAtRunUpTarget(WalkPathModels.PrimaryPositionEntry entry, Vec3 leadTarget) {
        if (entry.isEnabled()) {
            return leadTarget.horizontalDistance() < 0.045;
        }
        double yawRad = Math.toRadians(entry.getClientClass().getJump().getYaw());
        double forward = leadTarget.x * -Math.sin(yawRad) + leadTarget.z * Math.cos(yawRad);
        if (forward < -0.12) {
            return false;
        }
        if (!entry.isPrimaryEnabled()) {
            return true;
        }
        return Math.abs(leadTarget.x * Math.cos(yawRad) + leadTarget.z * Math.sin(yawRad)) < 0.3;
    }

    private static void stepRunUpAlignment(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        WalkPathModels.PrimaryPositionEntry entry,
        int idx,
        Vec3 toTarget,
        Vec3 leadTarget,
        boolean there
    ) {
        entry.setPrimaryCount(entry.getPrimaryCount() + 1);
        self.primaryText = "run-up to " + entry.getPosition();
        if (entry.isEnabled() && Double.isNaN(entry.getDistance())) {
            double stepDist = WalkPathExecutorHelpers.resolveStepDisplacement(
                self, sim, entry.getClientClass().getJump().getYaw(), new WalkPathExecutor.Controls(1)
            ).horizontalDistance();
            entry.setDistance(stepDist);
        }
        double snapRadius = entry.isEnabled() ? Math.max(0.25, 2.0 * entry.getDistance() + 0.045) : 0.0;
        boolean nearlyStill = sim.getSecondaryPosition().horizontalDistanceSqr() <= 1.0E-6;
        WalkPathModels.PositionEntry snapEntry = entry.isEnabled() && !there && nearlyStill && toTarget.horizontalDistance() < snapRadius
            ? WalkPathExecutorSolver.resolvePlayerPhysicsSimulator(self, sim, entry, toTarget)
            : null;
        Float targetYaw = snapEntry != null ? snapEntry.getFactor() : null;
        WalkPathExecutor.invokeWithDefaults(
            self, self.movementDriver, sim, idx, null, false, null, false, null, targetYaw, 0, null, 1784, null
        );
        WalkPathExecutor.Controls rawControls = computeRunUpControls(
            self, sim, entry, toTarget, leadTarget, there, nearlyStill, snapRadius, snapEntry
        );
        self.stateValue = rawControls.resolvePlayerPhysicsSimulatorPrimary(sim).resolvePlayerPhysicsSimulator(sim);
        self.stateValue.applyPlayerPhysicsSimulator(sim);
        WalkPathExecutorHelpers.stepPhysics(self, sim);
        WalkPathExecutor.invokeWithDefaultsAlt(self, sim, null, 2, null);
        self.primaryPosition = sim.getPosition();
        self.fallbackCount = 0;
        self.directCount = 0;
        self.extendedCount = 0;
    }

    private static WalkPathExecutor.Controls computeRunUpControls(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        WalkPathModels.PrimaryPositionEntry entry,
        Vec3 toTarget,
        Vec3 leadTarget,
        boolean there,
        boolean nearlyStill,
        double snapRadius,
        WalkPathModels.PositionEntry snapEntry
    ) {
        if (snapEntry != null) {
            Vec3 stepPos = WalkPathExecutorHelpers.resolveStepDisplacement(
                self, sim, sim.getFactorAlt(), snapEntry.getStateValue()
            );
            if (stepPos.distanceTo(snapEntry.getPosition()) <= 0.015) {
                return WalkPathExecutor.Controls.copyWithDefaults(
                    snapEntry.getStateValue(), 0, 0, false, true, false, false, 55, null
                );
            }
            return new WalkPathExecutor.Controls(true);
        }
        if (there) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        }
        float relYaw = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-leadTarget.x, leadTarget.z)) - sim.getFactorAlt());
        double sectorAngle = (int) ((float) Math.floor((relYaw + 22.5F) / 45.0F)) * Math.PI / 4.0;
        WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(
            RangesKt.coerceIn(MathKt.roundToInt(Math.cos(sectorAngle)), -1, 1),
            -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(sectorAngle)), -1, 1)
        );
        PlayerPhysicsSimulator probe = sim.getPositionPrimary();
        controls.applyPlayerPhysicsSimulator(probe);
        WalkPathExecutorHelpers.stepPhysics(self, probe);
        if (!probe.isEnabled() || (entry.isEnabled() && toTarget.horizontalDistance() < Math.max(0.6, 2.0 * snapRadius))) {
            controls = WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, true, false, false, 55, null);
        }
        if (entry.isEnabled() && toTarget.horizontalDistance() < snapRadius && !nearlyStill) {
            return new WalkPathExecutor.Controls(true);
        }
        return controls;
    }

    private static boolean finishRunUp(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        WalkPathModels.PrimaryPositionEntry entry,
        int idx,
        Vec3 toTarget,
        boolean there,
        boolean stopped,
        boolean aligned
    ) {
        String suffix = "";
        if (entry.isEnabled()) {
            float viewDiff = Mth.wrapDegrees(sim.getFactorAlt() - entry.getClientClass().getJump().getYaw());
            suffix = " exact, " + toTarget.horizontalDistance() + " off, view " + viewDiff + " off";
        }
        self.walkConfig.recordText(
            "PARKOUR_RUN_UP end at=" + sim.getPosition() + " ticks=" + entry.getPrimaryCount()
                + " there=" + there + " index=" + idx + "/" + entry.getCount()
                + " onGround=" + sim.isEnabled() + suffix
        );
        if (entry.isEnabled() && idx == entry.getCount() && there && stopped && aligned) {
            self.pendingCount = idx;
        }
        self.secondaryStateValue = null;
        return false;
    }

    public static void placeHopRunUp(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        RouteJump routeJump = findHopJumpEndingAt(self, idx);
        if (routeJump == null) {
            return;
        }
        boolean ready = self.secondaryStateValue == null
            && self.pendingCount != idx
            && self.detailedCount <= 0
            && sim.isEnabled()
            && !sim.isStatePrimary();
        if (!ready || !WalkPathExecutorHelpers.canPlaceRunUp(self, sim, routeJump.getJump(), 4.5)) {
            return;
        }
        self.previousCount = self.nextCount == idx ? self.previousCount + 1 : 1;
        self.nextCount = idx;
        if (self.previousCount > 2) {
            List<KeyNode> items = self.walkConfig.getItems();
            self.pair = TuplesKt.to(
                WalkPathExecutorHelpers.createBlockPos(self, items.get(routeJump.getLaunch())),
                WalkPathExecutorHelpers.createBlockPos(self, items.get(idx))
            );
            self.secondaryEnabled = true;
            self.walkConfig.recordText("PARKOUR_RUN_UP refused " + self.pair + " after 2 placements at " + sim.getPosition());
            return;
        }
        double yawRad = Math.toRadians(routeJump.getJump().getYaw());
        double runway = routeJump.getJump().getRunway();
        Vec3 takeoff = routeJump.getJump().getTakeoff();
        Vec3 startPos = new Vec3(
            takeoff.x + Math.sin(yawRad) * runway,
            sim.getDistanceAlternate(),
            takeoff.z - Math.cos(yawRad) * runway
        );
        self.secondaryStateValue = new WalkPathModels.PrimaryPositionEntry(routeJump, idx, startPos, true);
        self.pendingQueue.clear();
        self.secondaryNestedState = WalkPathExecutorHelpers.createDefaultParkour();
        self.walkConfig.recordText(
            "PARKOUR_RUN_UP place start=" + startPos + " from=" + sim.getPosition()
                + " runway=" + runway + " hops=" + routeJump.getJump().getHops()
                + " yaw=" + routeJump.getJump().getYaw()
        );
    }

    public static Float resolveFactor(WalkPathExecutor self, int idx, int index, int nextIndex) {
        if (idx >= CollectionsKt.getLastIndex(self.walkConfig.getItems())) {
            return null;
        }
        Vec3 anchor = resolveSegmentAnchor(self, idx);
        RouteJump nextJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
        if (nextJump != null && nextJump.getLaunch() == idx) {
            return resolveDirectLaunchYaw(self, nextJump, anchor, index, nextIndex);
        }
        Vec3 segDir = self.secondaryClientClass.horizontalSegmentDirection(idx + 1);
        if (segDir == null) {
            return null;
        }
        float segYaw = (float) Math.toDegrees(Math.atan2(-segDir.x, segDir.z));
        RouteJump fallbackJump = WalkPathExecutorSolver.resolveCountFallback(self, idx + 1);
        if (fallbackJump != null) {
            return resolveFallbackJumpYaw(self, fallbackJump, idx, index, nextIndex, segYaw);
        }
        return segDir.length() >= 1.5 ? segYaw : null;
    }

    private static Vec3 resolveSegmentAnchor(WalkPathExecutor self, int idx) {
        RouteJump landingJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
        if (landingJump != null) {
            ParkourJump jump = landingJump.getJump();
            if (jump != null && jump.getLandingFeet() != null) {
                return jump.getLandingFeet();
            }
        }
        return self.secondaryClientClass.waypointAt(idx);
    }

    private static Float resolveDirectLaunchYaw(
        WalkPathExecutor self,
        RouteJump launchJump,
        Vec3 anchor,
        int index,
        int nextIndex
    ) {
        if (index != 2) {
            return launchJump.getJump().getYaw();
        }
        Float customYaw = WalkPathExecutorHelpers.resolveJumpLookYaw(self, launchJump, anchor, nextIndex);
        if (customYaw != null) {
            return customYaw;
        }
        Vec3 toTakeoff = launchJump.getJump().getTakeoff().subtract(anchor);
        if (toTakeoff.horizontalDistance() < 1.5) {
            return launchJump.getJump().getYaw();
        }
        return (float) Math.toDegrees(Math.atan2(-toTakeoff.x, toTakeoff.z));
    }

    private static Float resolveFallbackJumpYaw(
        WalkPathExecutor self,
        RouteJump fallbackJump,
        int idx,
        int index,
        int nextIndex,
        float segYaw
    ) {
        if (index == 2) {
            Vec3 waypoint = self.secondaryClientClass.waypointAt(idx + 1);
            Float customYaw = WalkPathExecutorHelpers.resolveJumpLookYaw(self, fallbackJump, waypoint, nextIndex);
            if (customYaw != null) {
                return customYaw;
            }
        }
        float maxDelta = WalkPathExecutorHelpers.isSimpleJump(self, fallbackJump.getJump()) ? 12.0F : 180.0F;
        float jumpYaw = fallbackJump.getJump().getYaw();
        return jumpYaw + RangesKt.coerceIn(Mth.wrapDegrees(segYaw - jumpYaw), -maxDelta, maxDelta);
    }
}
