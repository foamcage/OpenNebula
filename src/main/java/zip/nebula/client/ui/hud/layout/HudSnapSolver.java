package zip.nebula.client.ui.hud.layout;

import androidx.compose.ui.geometry.Rect;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.AlignmentAnchor;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class HudSnapSolver {

    public static final HudSnapSolver INSTANCE = new HudSnapSolver();

    public final SnapResult computeSnap(
        Rect rect,
        List peerRects,
        long canvasSize,
        float thresholdPx,
        float spacingPx,
        Set horizontalAnchors,
        Set verticalAnchors
    ) {
        float canvasW = Float.intBitsToFloat((int) (canvasSize >> 32));
        float canvasH = Float.intBitsToFloat((int) (canvasSize & 0xFFFFFFFFL));
        List<AxisBounds> xPeers = new ArrayList<>(peerRects.size());
        for (Object item : peerRects) {
            Rect peer = (Rect) item;
            boolean yOverlap = this.rangesOverlapWithMargin(
                rect.getTop(), rect.getBottom(), peer.getTop(), peer.getBottom(), thresholdPx
            );
            xPeers.add(new AxisBounds(peer.getLeft(), peer.getRight(), yOverlap));
        }
        Pair xSnap = this.solveAxisSnap(
            rect.getLeft(), rect.getRight(), canvasW, horizontalAnchors, xPeers, thresholdPx, spacingPx
        );
        List<AxisBounds> yPeers = new ArrayList<>(peerRects.size());
        for (Object item2 : peerRects) {
            Rect peer2 = (Rect) item2;
            boolean xOverlap = this.rangesOverlapWithMargin(
                rect.getLeft(), rect.getRight(), peer2.getLeft(), peer2.getRight(), thresholdPx
            );
            yPeers.add(new AxisBounds(peer2.getTop(), peer2.getBottom(), xOverlap));
        }
        Pair ySnap = this.solveAxisSnap(
            rect.getTop(), rect.getBottom(), canvasH, verticalAnchors, yPeers, thresholdPx, spacingPx
        );
        float dx = KotlinReflectBridge.unboxFloat(xSnap.getFirst());
        float dy = KotlinReflectBridge.unboxFloat(ySnap.getFirst());
        long rawX = (long) Float.floatToRawIntBits(dx);
        long rawY = (long) Float.floatToRawIntBits(dy);
        return new SnapResult(
            ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL),
            (List) xSnap.getSecond(),
            (List) ySnap.getSecond(),
            null
        );
    }

    private Pair solveAxisSnap(
        float startEdge,
        float endEdge,
        float axisLength,
        Set anchors,
        List<AxisBounds> peerBounds,
        float thresholdPx,
        float spacingPx
    ) {
        List<SnapCandidate> candidates = this.collectSnapCandidates(
            startEdge, endEdge, axisLength, anchors, peerBounds, spacingPx
        );
        SnapCandidate closest = this.findClosestCandidate(candidates);
        if (closest == null || Math.abs(closest.getTarget() - closest.getEdge()) > thresholdPx) {
            return TuplesKt.to(0.0F, CollectionsKt.emptyList());
        }
        float delta = closest.getTarget() - closest.getEdge();
        List<Float> activeGuides = this.collectAlignedGuides(candidates, delta);
        return TuplesKt.to(delta, activeGuides);
    }

    private List<SnapCandidate> collectSnapCandidates(
        float startEdge,
        float endEdge,
        float axisLength,
        Set anchors,
        List<AxisBounds> peerBounds,
        float spacingPx
    ) {
        float centerEdge = (startEdge + endEdge) / 2.0F;
        List<Float> centerTargets = new ArrayList<>(peerBounds.size() + 1);
        centerTargets.add(axisLength / 2.0F);
        for (AxisBounds peer : peerBounds) {
            centerTargets.add(peer.getCenter());
        }
        List<SnapCandidate> candidates = new ArrayList<>();
        if (anchors.contains(AlignmentAnchor.Start)) {
            this.appendEdgeCandidates(candidates, startEdge, 0.0F, centerTargets, peerBounds, spacingPx, true);
        }
        if (anchors.contains(AlignmentAnchor.End)) {
            this.appendEdgeCandidates(candidates, endEdge, axisLength, centerTargets, peerBounds, spacingPx, false);
        }
        if (anchors.contains(AlignmentAnchor.Center)) {
            candidates.add(new SnapCandidate(centerEdge, axisLength / 2.0F));
            for (AxisBounds peer : peerBounds) {
                candidates.add(new SnapCandidate(centerEdge, peer.getCenter()));
            }
        }
        return candidates;
    }

    private void appendEdgeCandidates(
        List<SnapCandidate> out,
        float edgePos,
        float boundaryTarget,
        List<Float> centerTargets,
        List<AxisBounds> peerBounds,
        float spacingPx,
        boolean isStartAnchor
    ) {
        out.add(new SnapCandidate(edgePos, boundaryTarget));
        for (float centerTarget : centerTargets) {
            out.add(new SnapCandidate(edgePos, centerTarget));
        }
        for (AxisBounds peer : peerBounds) {
            float directTarget = isStartAnchor ? peer.getStart() : peer.getEnd();
            out.add(new SnapCandidate(edgePos, directTarget));
            if (peer.isOverlapping()) {
                float spacedTarget = isStartAnchor ? peer.getEnd() + spacingPx : peer.getStart() - spacingPx;
                out.add(new SnapCandidate(edgePos, spacedTarget));
            }
        }
    }

    private SnapCandidate findClosestCandidate(List<SnapCandidate> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        SnapCandidate best = candidates.get(0);
        float minDistance = Math.abs(best.getTarget() - best.getEdge());
        for (int i = 1; i < candidates.size(); i++) {
            SnapCandidate candidate = candidates.get(i);
            float distance = Math.abs(candidate.getTarget() - candidate.getEdge());
            if (Float.compare(minDistance, distance) > 0) {
                minDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private List<Float> collectAlignedGuides(List<SnapCandidate> candidates, float delta) {
        List<Float> guides = new ArrayList<>();
        for (SnapCandidate candidate : candidates) {
            if (Math.abs(candidate.getTarget() - (candidate.getEdge() + delta)) < 0.5F) {
                guides.add(candidate.getTarget());
            }
        }
        return CollectionsKt.distinct(guides);
    }

    private boolean rangesOverlapWithMargin(float aStart, float aEnd, float bStart, float bEnd, float margin) {
        return aStart < bEnd + margin && bStart < aEnd + margin;
    }

    public static final class SnapCandidate {

        public final float edge;

        public final float target;

        public SnapCandidate(float edge2, float target2) {
            this.edge = edge2;
            this.target = target2;
        }

        public final float getEdge() {
            return this.edge;
        }

        public final float getTarget() {
            return this.target;
        }
    }

    public static final class AxisBounds {

        public final float start;

        public final float end;

        public final boolean overlapping;

        public AxisBounds(float start2, float end2, boolean overlapping2) {
            this.start = start2;
            this.end = end2;
            this.overlapping = overlapping2;
        }

        public final float getStart() {
            return this.start;
        }

        public final float getEnd() {
            return this.end;
        }

        public final boolean isOverlapping() {
            return this.overlapping;
        }

        public final float getCenter() {
            return (this.start + this.end) / 2.0F;
        }
    }
}
