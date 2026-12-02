package zip.nebula.client.feature.slayer.inferno;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
import zip.nebula.client.feature.slayer.InfernoMover;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class InfernoWaitController {

    public static final InfernoWaitController INSTANCE = new InfernoWaitController();
    public static final WalkPathExecutor.Controls entry = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
    public static final Color color = ColorUtil.withAlpha(Color.GREEN, 60);
    public static final Color secondaryColor = ColorUtil.withAlpha(Color.GREEN, 200);

    public static Hop secondaryEntry;
    public static long timestamp;
    public static Hop altEntry;
    public static MarginState fallbackEntry;
    public static long TIMESTAMP = -1L;
    public static List<Vec3> items;
    public static String text;

    public final WalkPathExecutor.Controls getEntry() {
        return entry;
    }

    public final boolean isSecondaryEntry() {
        return secondaryEntry != null;
    }

    public final MarginState resolveTimestamp(Vec3 lookAnchor) {
        long now = InfernoBossController.INSTANCE.getTimestamp();
        if (TIMESTAMP != now) {
            TIMESTAMP = now;
            fallbackEntry = this.resolveEntry(lookAnchor);
        }
        return fallbackEntry;
    }

    public final WalkPathExecutor.Controls resolveSecondaryEntry(Vec3 lookAnchor) {
        Hop activeHop = secondaryEntry;
        if (activeHop != null) {
            int elapsed = (int) (InfernoBossController.INSTANCE.getTimestamp() - timestamp);
            if (this.canHandleEntry(activeHop, elapsed)) {
                return activeHop.resolveRun(elapsed);
            }
            secondaryEntry = null;
            return null;
        }
        MarginState marginState = this.resolveTimestamp(lookAnchor);
        if (marginState == null) {
            return null;
        }
        altEntry = marginState.getEntry();
        items = marginState.getItems();
        if (marginState.getCount() > 0) {
            this.updateText(
                "wait " + marginState.getEntry(),
                "waiting " + marginState.getCount() + "t to " + marginState.getEntry() + " (" + marginState.getText() + ")"
            );
            return entry;
        }
        secondaryEntry = marginState.getEntry();
        timestamp = InfernoBossController.INSTANCE.getTimestamp();
        this.updateText("hop " + timestamp, marginState.getEntry() + " (" + marginState.getText() + ")");
        return marginState.getEntry().resolveRun(0);
    }

    public final void setItems(Render3DEvent render3DEvent) {
        List<Vec3> path = items;
        if (path == null) {
            return;
        }
        WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, path, secondaryColor, 2.0, false);
        WorldRender3D.INSTANCE.handleRenderDEvent(
            render3DEvent,
            WorldUtils.boxAround(CollectionsKt.last(path), 0.3, 0.0, 0.3),
            color,
            secondaryColor,
            1.5,
            false,
            false
        );
    }

    public final void updateSecondaryEntry() {
        secondaryEntry = null;
        altEntry = null;
        fallbackEntry = null;
        TIMESTAMP = -1L;
        items = null;
        text = null;
    }

    private boolean canHandleEntry(Hop hop, int elapsed) {
        boolean onGround = MinecraftAccessor.getPlayer().onGround();
        if (elapsed == hop.getRun() + 1 && onGround) {
            NebulaChatLogger.logText("Inferno Hop", hop + " didn't leave the ground");
            return false;
        }
        return elapsed <= hop.getRun() || (elapsed <= 30 && !onGround);
    }

    private MarginState resolveEntry(Vec3 lookAnchor) {
        if (InfernoHazardTracker.INSTANCE.getValue() == null) {
            return null;
        }
        InfernoMovementSimulator.CustomTraceResult settleTrace = this.traceSettle(
            SlayerFootworkController.COMPANION.getPosition(), lookAnchor
        );
        if (settleTrace == null) {
            return null;
        }
        int settleTicks = settleTrace.getPathPoints().size();
        AABB settledBox = settleTrace.getFinalState().getBoundingBox();
        Integer firstBeamHit = findFirstBeamHit(settledBox, settleTicks, 16);
        if (firstBeamHit == null) {
            return null;
        }
        int beamClear = findBeamClearTick(settledBox, firstBeamHit);
        List<Hop> candidateHops = this.resolveItems(settleTrace.getFinalState());
        List<MarginState> evaluated = evaluateHopCandidates(candidateHops, settleTrace, lookAnchor, firstBeamHit, beamClear);
        MarginState chosen = selectBestMarginState(evaluated);
        if (chosen == null) {
            this.updateText("none", "no hop of " + candidateHops.size() + " for the beam in " + firstBeamHit + "t");
            return null;
        }
        return new MarginState(
            chosen.getEntry(),
            chosen.getItems(),
            settleTicks + chosen.getCount(),
            chosen.getSecondaryCount(),
            chosen.getAltCount(),
            chosen.isEnabled()
        );
    }

    private static Integer findFirstBeamHit(AABB box, int fromTick, int toTick) {
        for (int tick = fromTick; tick <= toTick; tick++) {
            if (InfernoHazardTracker.INSTANCE.isBoundingBox(box, box, tick + 1)) {
                return tick;
            }
        }
        return null;
    }

    private static int findBeamClearTick(AABB box, int firstHit) {
        for (int tick = firstHit + 1; tick <= firstHit + 30; tick++) {
            if (!InfernoHazardTracker.INSTANCE.isBoundingBox(box, box, tick + 1)) {
                return tick;
            }
        }
        return firstHit + 30;
    }

    private List<MarginState> evaluateHopCandidates(
        List<Hop> hops,
        InfernoMovementSimulator.CustomTraceResult settleTrace,
        Vec3 lookAnchor,
        int firstBeamHit,
        int beamClear
    ) {
        List<MarginState> evaluated = new ArrayList<>();
        for (Hop hop : hops) {
            InfernoMovementSimulator.CustomTraceResult hopTrace = this.traceHop(settleTrace.getFinalState(), lookAnchor, hop);
            MarginState state = this.evaluateSingleHop(hop, hopTrace, settleTrace, firstBeamHit, beamClear);
            if (state != null) {
                evaluated.add(state);
            }
        }
        return evaluated;
    }

    private MarginState selectBestMarginState(List<MarginState> allStates) {
        List<MarginState> zeroTouch = new ArrayList<>();
        List<MarginState> goodMargin = new ArrayList<>();
        List<MarginState> inReach = new ArrayList<>();
        for (MarginState state : allStates) {
            if (state.isSecondaryEnabled()) {
                zeroTouch.add(state);
                if (state.getSecondaryCount() >= 2) {
                    goodMargin.add(state);
                    if (state.isEnabled()) {
                        inReach.add(state);
                    }
                }
            }
        }
        MarginState best = this.pickHighestMargin(inReach);
        if (best != null) {
            return best;
        }
        best = this.pickHighestMargin(goodMargin);
        if (best != null) {
            return best;
        }
        best = this.pickHighestMargin(zeroTouch);
        if (best != null) {
            return best;
        }
        return pickLowestTouch(allStates);
    }

    private MarginState pickHighestMargin(List<MarginState> states) {
        MarginState best = null;
        int bestScore = Integer.MIN_VALUE;
        for (MarginState state : states) {
            int score = this.resolveAltEntry(state);
            if (best == null || bestScore < score) {
                best = state;
                bestScore = score;
            }
        }
        return best;
    }

    private static MarginState pickLowestTouch(List<MarginState> states) {
        MarginState best = null;
        int lowestTouch = Integer.MAX_VALUE;
        for (MarginState state : states) {
            int touch = state.getAltCount();
            if (best == null || lowestTouch > touch) {
                best = state;
                lowestTouch = touch;
            }
        }
        return best;
    }

    private int resolveAltEntry(MarginState marginState) {
        return marginState.getSecondaryCount() + (Objects.equals(marginState.getEntry(), altEntry) ? 1 : 0);
    }

    private InfernoMovementSimulator.CustomTraceResult traceSettle(PlayerPhysicsSimulator simulator, Vec3 lookAnchor) {
        if (this.canHandlePosition(simulator)) {
            return new InfernoMovementSimulator.CustomTraceResult(CollectionsKt.emptyList(), simulator, null);
        }
        InfernoMovementSimulator.CustomTraceResult result = InfernoMovementSimulator.INSTANCE.simulateCustomPath(
            simulator,
            lookAnchor,
            12,
            step -> resolveEntryAlt(KotlinReflectBridge.unboxInt(step)),
            (sim, step) -> canHandlePosition((PlayerPhysicsSimulator) sim, KotlinReflectBridge.unboxInt(step))
        );
        return (result.getFailureReason() == null && this.canHandlePosition(result.getFinalState())) ? result : null;
    }

    private boolean canHandlePosition(PlayerPhysicsSimulator simulator) {
        return simulator.isEnabled() && simulator.getSecondaryPosition().horizontalDistance() < 0.01;
    }

    private InfernoMovementSimulator.CustomTraceResult traceHop(PlayerPhysicsSimulator simulator, Vec3 lookAnchor, Hop hop) {
        return InfernoMovementSimulator.INSTANCE.simulateCustomPath(
            simulator,
            lookAnchor,
            30,
            step -> hop.resolveRun(KotlinReflectBridge.unboxInt(step)),
            (sim, step) -> canHandleEntry(hop, (PlayerPhysicsSimulator) sim, KotlinReflectBridge.unboxInt(step))
        );
    }

    private List<Hop> resolveItems(PlayerPhysicsSimulator simulator) {
        Hop standingHop = new Hop(0, 0, 0, 0);
        Vec3 beamDir = InfernoHazardTracker.INSTANCE.resolvePosition(
            simulator.getDistanceSecondary(), simulator.getDistanceInternal()
        );
        if (beamDir == null) {
            return CollectionsKt.listOf(standingHop);
        }
        double angleDeg = Math.toDegrees(Math.atan2(beamDir.z, beamDir.x));
        Pair<Integer, Integer> center = this.resolveDirectionControls(simulator, angleDeg);
        Pair<Integer, Integer> plus45 = this.resolveDirectionControls(simulator, angleDeg + 45.0);
        Pair<Integer, Integer> minus45 = this.resolveDirectionControls(simulator, angleDeg - 45.0);
        return CollectionsKt.listOf(
            new Hop(center.component1(), center.component2(), 0, 8),
            new Hop(center.component1(), center.component2(), 0, 14),
            new Hop(center.component1(), center.component2(), 3, 14),
            new Hop(plus45.component1(), plus45.component2(), 0, 10),
            new Hop(plus45.component1(), plus45.component2(), 3, 10),
            new Hop(minus45.component1(), minus45.component2(), 0, 10),
            new Hop(minus45.component1(), minus45.component2(), 3, 10),
            standingHop
        );
    }

    private Pair<Integer, Integer> resolveDirectionControls(PlayerPhysicsSimulator simulator, double angleDeg) {
        double rad = Math.toRadians(angleDeg);
        return SlayerFootworkController.COMPANION.resolvePair(
            simulator.getFactorAlt(), Math.cos(rad), Math.sin(rad), entry
        );
    }

    private MarginState evaluateSingleHop(
        Hop hop,
        InfernoMovementSimulator.CustomTraceResult hopTrace,
        InfernoMovementSimulator.CustomTraceResult settleTrace,
        int firstBeamHit,
        int beamClear
    ) {
        int settleTicks = settleTrace.getPathPoints().size();
        int beamRelIdx = firstBeamHit - settleTicks;
        Vec3 startPos = settleTrace.getFinalState().getPosition();
        Vec3 launchPoint = (Vec3) CollectionsKt.getOrNull(hopTrace.getPathPoints(), hop.getRun());
        boolean leftGround = launchPoint != null && launchPoint.y > startPos.y + 0.1;
        if (hopTrace.getFailureReason() != null || !leftGround || !hopTrace.getFinalState().isEnabled() || beamRelIdx < 0) {
            return null;
        }
        List<AABB> boxes = buildTrajectoryBoxes(settleTrace.getFinalState().getBoundingBox(), startPos, hopTrace.getPathPoints());
        int[] touchCounts = computeWindowTouchCounts(boxes, settleTicks, hopTrace.getPathPoints().size(), beamRelIdx, beamClear);
        return buildMarginStateFromTouches(hop, hopTrace.getPathPoints(), boxes, settleTicks, touchCounts);
    }

    private static List<AABB> buildTrajectoryBoxes(AABB startBox, Vec3 startPos, List<Vec3> pathPoints) {
        List<AABB> boxes = new ArrayList<>(pathPoints.size() + 1);
        boxes.add(startBox);
        for (Vec3 point : pathPoints) {
            boxes.add(startBox.move(point.subtract(startPos)));
        }
        return boxes;
    }

    private static int[] computeWindowTouchCounts(
        List<AABB> boxes,
        int settleTicks,
        int hopSteps,
        int beamRelIdx,
        int beamClear
    ) {
        AABB landingBox = CollectionsKt.last(boxes);
        int postStartTick = settleTicks - 10 + hopSteps + 1;
        int postEndTick = beamClear + 3;
        int postLen = Math.max(postEndTick - postStartTick + 1, 0);
        boolean[] postBeamHits = new boolean[postLen];
        for (int i = 0; i < postLen; i++) {
            postBeamHits[i] = InfernoHazardTracker.INSTANCE.isBoundingBox(landingBox, landingBox, postStartTick + i);
        }

        int windowCount = beamRelIdx + 11;
        int[] touchCounts = new int[windowCount];
        for (int w = 0; w < windowCount; w++) {
            int baseTick = settleTicks + w - 10;
            int airHits = countAirBeamHits(boxes, hopSteps, baseTick);
            int landHits = countPostLandingHits(postBeamHits, w);
            touchCounts[w] = airHits + landHits;
        }
        return touchCounts;
    }

    private static int countAirBeamHits(List<AABB> boxes, int hopSteps, int baseTick) {
        int hits = 0;
        for (int step = 0; step < hopSteps; step++) {
            if (InfernoHazardTracker.INSTANCE.isBoundingBox(boxes.get(step), boxes.get(step + 1), baseTick + step + 1)) {
                hits++;
            }
        }
        return hits;
    }

    private static int countPostLandingHits(boolean[] postBeamHits, int fromIdx) {
        int hits = 0;
        for (int i = fromIdx; i < postBeamHits.length; i++) {
            if (postBeamHits[i]) {
                hits++;
            }
        }
        return hits;
    }

    private MarginState buildMarginStateFromTouches(
        Hop hop,
        List<Vec3> pathPoints,
        List<AABB> boxes,
        int settleTicks,
        int[] touchCounts
    ) {
        IntRange zeroRange = this.findMatchingWindowRange(touchCounts, 0);
        int minTouch = ((Number) CollectionsKt.minOrThrow(ArraysKt.drop(touchCounts, 10))).intValue();
        IntRange activeRange = zeroRange != null ? zeroRange : this.findMatchingWindowRange(touchCounts, minTouch);
        if (activeRange == null) {
            return null;
        }
        int waitTicks = Math.max((activeRange.getFirst() + activeRange.getLast() + 1) / 2, 0);
        if (!this.isTrajectoryHazardFree(boxes, settleTicks + waitTicks)) {
            return null;
        }
        int margin = zeroRange != null ? Math.min(waitTicks - activeRange.getFirst(), activeRange.getLast() - waitTicks) : 0;
        int touch = zeroRange != null ? 0 : minTouch;
        boolean landsInReach = InfernoMover.INSTANCE.isWithinMeleeRange(CollectionsKt.last(pathPoints));
        return new MarginState(hop, pathPoints, waitTicks, margin, touch, landsInReach);
    }

    private IntRange findMatchingWindowRange(int[] touchCounts, int targetTouches) {
        int matchIdx = -1;
        for (int i = 10; i < touchCounts.length; i++) {
            if (touchCounts[i] == targetTouches) {
                matchIdx = i;
                break;
            }
        }
        if (matchIdx < 0) {
            return null;
        }
        int left = matchIdx;
        int right = matchIdx;
        while (left > 0 && touchCounts[left - 1] == targetTouches) {
            left--;
        }
        while (right < touchCounts.length - 1 && touchCounts[right + 1] == targetTouches) {
            right++;
        }
        return new IntRange(left - 10, right - 10);
    }

    private boolean isTrajectoryHazardFree(List<AABB> boxes, int launchOffset) {
        long launchTick = InfernoBossController.INSTANCE.getTimestamp() + (long) launchOffset;
        AABB startBox = boxes.get(0);
        for (int i = 0; i < boxes.size() - 1; i++) {
            double stepTick = (double) (launchTick + (long) i + 1L);
            if (InfernoHazardTracker.INSTANCE.isBoundingBox(boxes.get(i), boxes.get(i + 1), stepTick, stepTick + 1.0, startBox)) {
                return false;
            }
        }
        AABB landingBox = CollectionsKt.last(boxes);
        double landTick = (double) (launchTick + (long) boxes.size());
        return !InfernoMovementSimulator.INSTANCE.isOverFluidEdge(landingBox)
            && !InfernoHazardTracker.invokeWithDefaults(
                InfernoHazardTracker.INSTANCE, landingBox, landingBox, landTick, landTick + 40.0, null, 16, null
            );
    }

    private void updateText(String key, String message) {
        if (!Objects.equals(key, text)) {
            text = key;
            NebulaChatLogger.logText("Inferno Hop", message);
        }
    }

    public static final WalkPathExecutor.Controls resolveEntryAlt(int idx) {
        return entry;
    }

    public static final boolean canHandlePosition(PlayerPhysicsSimulator simulator, int idx) {
        return INSTANCE.canHandlePosition(simulator);
    }

    public static final boolean canHandleEntry(Hop hop, PlayerPhysicsSimulator simulator, int idx) {
        return idx > hop.getRun() && simulator.isEnabled();
    }

    public record Hop(int forward, int strafe, int run, int pulse) {

        public int getRun() {
            return this.run;
        }

        public WalkPathExecutor.Controls resolveRun(int elapsed) {
            boolean jumpNow = elapsed == this.run;
            boolean hasDirection = this.forward != 0 || this.strafe != 0;
            if (hasDirection && elapsed < this.run + this.pulse) {
                return new WalkPathExecutor.Controls(this.forward, this.strafe, jumpNow, false, false, false, 56, null);
            }
            return new WalkPathExecutor.Controls(0, 0, jumpNow, false, false, false, 59, null);
        }

        @Override
        public String toString() {
            return "Hop(forward=" + this.forward + ", strafe=" + this.strafe + ", run=" + this.run + ", pulse=" + this.pulse + ")";
        }
    }

    public static final class MarginState {

        private final Hop entry;
        private final List<Vec3> items;
        private final int count;
        private final int secondaryCount;
        private final int altCount;
        private final boolean enabled;
        private final Vec3 position;
        private final boolean secondaryEnabled;
        private final String text;

        public MarginState(Hop entry, List<Vec3> items, int count, int secondaryCount, int altCount, boolean enabled) {
            this.entry = entry;
            this.items = items;
            this.count = count;
            this.secondaryCount = secondaryCount;
            this.altCount = altCount;
            this.enabled = enabled;
            this.position = CollectionsKt.last(this.items);
            this.secondaryEnabled = this.altCount == 0;
            String marginNote = this.secondaryEnabled ? "margin " + this.secondaryCount + "t" : "best, touching " + this.altCount + "t";
            String reachNote = this.enabled ? "lands in reach" : "lands out of reach";
            this.text = marginNote + ", " + reachNote;
        }

        public Hop getEntry() {
            return this.entry;
        }

        public List<Vec3> getItems() {
            return this.items;
        }

        public int getCount() {
            return this.count;
        }

        public int getSecondaryCount() {
            return this.secondaryCount;
        }

        public int getAltCount() {
            return this.altCount;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public Vec3 getPosition() {
            return this.position;
        }

        public boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }

        public String getText() {
            return this.text;
        }
    }
}
