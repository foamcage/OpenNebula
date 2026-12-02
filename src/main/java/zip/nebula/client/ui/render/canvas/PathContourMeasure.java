package zip.nebula.client.ui.render.canvas;

import java.util.Arrays;
import kotlin.Pair;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class PathContourMeasure {
    public static final Companion COMPANION = new Companion(null);

    private static final byte VERB_MOVE = 0;
    private static final byte VERB_LINE = 1;
    private static final byte VERB_QUADRATIC = 2;
    private static final byte VERB_CUBIC = 3;

    public final float[] points;
    public final float[] cumulativeLengths;
    public final int[] segmentPointIndices;
    public final byte[] segmentTypes;
    public final float[] segmentEndTs;
    public final int segmentCount;
    public final float totalLength;
    public final boolean closed;

    public PathContourMeasure(
        float[] points,
        float[] cumulativeLengths,
        int[] segmentPointIndices,
        byte[] segmentTypes,
        float[] segmentEndTs,
        int segmentCount,
        float totalLength,
        boolean closed
    ) {
        this.points = points;
        this.cumulativeLengths = cumulativeLengths;
        this.segmentPointIndices = segmentPointIndices;
        this.segmentTypes = segmentTypes;
        this.segmentEndTs = segmentEndTs;
        this.segmentCount = segmentCount;
        this.totalLength = totalLength;
        this.closed = closed;
    }

    public PathContourMeasure(
        float[] points,
        float[] cumulativeLengths,
        int[] segmentPointIndices,
        byte[] segmentTypes,
        float[] segmentEndTs,
        int segmentCount,
        float totalLength,
        boolean closed,
        DefaultConstructorMarker defaultMarker
    ) {
        this(points, cumulativeLengths, segmentPointIndices, segmentTypes, segmentEndTs, segmentCount, totalLength, closed);
    }

    public float getTotalLength() {
        return this.totalLength;
    }

    public boolean isClosed() {
        return this.closed;
    }

    private int findSegmentIndex(float distance) {
        int low = 0;
        int high = this.segmentCount - 1;
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (this.cumulativeLengths[mid] < distance) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    private float interpolateSegmentT(int segIdx, float distance) {
        float tStart = 0.0F;
        float prevLength = 0.0F;
        if (segIdx > 0) {
            prevLength = this.cumulativeLengths[segIdx - 1];
            if (this.segmentPointIndices[segIdx - 1] == this.segmentPointIndices[segIdx]) {
                tStart = this.segmentEndTs[segIdx - 1];
            }
        }
        float segLength = this.cumulativeLengths[segIdx] - prevLength;
        if (segLength <= 0.0F) {
            return this.segmentEndTs[segIdx];
        }
        return tStart + (this.segmentEndTs[segIdx] - tStart) * (distance - prevLength) / segLength;
    }

    public boolean samplePositionAndTangent(float distance, float[] outPosAndTan) {
        if (this.segmentCount == 0) {
            return false;
        }
        float clampedDistance = RangesKt.coerceIn(distance, 0.0F, this.totalLength);
        int segIdx = this.findSegmentIndex(clampedDistance);
        float t = this.interpolateSegmentT(segIdx, clampedDistance);
        this.evaluateSegmentPointAndDerivative(this.segmentPointIndices[segIdx], this.segmentTypes[segIdx], t, outPosAndTan);

        float dx = outPosAndTan[2];
        float dy = outPosAndTan[3];
        float norm = (float) Math.sqrt((double) (dx * dx + dy * dy));
        if (norm > 0.0F) {
            outPosAndTan[2] = dx / norm;
            outPosAndTan[3] = dy / norm;
        }
        return true;
    }

    public boolean extractSegment(float startDistance, float stopDistance, NebulaPath dstPath, boolean startWithMoveTo) {
        float clampedStart = Math.max(startDistance, 0.0F);
        float clampedStop = Math.min(stopDistance, this.totalLength);
        if (clampedStart > clampedStop || this.segmentCount == 0) {
            return false;
        }

        int startSeg = this.findSegmentIndex(clampedStart);
        float startT = this.interpolateSegmentT(startSeg, clampedStart);
        int endSeg = this.findSegmentIndex(clampedStop);
        float endT = this.interpolateSegmentT(endSeg, clampedStop);

        if (startWithMoveTo) {
            float[] sample = new float[4];
            this.evaluateSegmentPointAndDerivative(this.segmentPointIndices[startSeg], this.segmentTypes[startSeg], startT, sample);
            dstPath.moveTo(sample[0], sample[1]);
        }

        if (this.segmentPointIndices[startSeg] == this.segmentPointIndices[endSeg]) {
            this.appendTrimmedSegment(this.segmentPointIndices[startSeg], this.segmentTypes[startSeg], startT, endT, dstPath);
            return true;
        }

        int currentSeg = startSeg;
        float currentStartT = startT;
        do {
            this.appendTrimmedSegment(this.segmentPointIndices[currentSeg], this.segmentTypes[currentSeg], currentStartT, 1.0F, dstPath);
            int pointIdx = this.segmentPointIndices[currentSeg];
            while (this.segmentPointIndices[currentSeg] == pointIdx) {
                currentSeg++;
            }
            currentStartT = 0.0F;
        } while (this.segmentPointIndices[currentSeg] < this.segmentPointIndices[endSeg]);

        this.appendTrimmedSegment(this.segmentPointIndices[currentSeg], this.segmentTypes[currentSeg], 0.0F, endT, dstPath);
        return true;
    }

    private void appendTrimmedSegment(int pointIndex, byte segType, float t0, float t1, NebulaPath dstPath) {
        if (t0 == t1) {
            @SuppressWarnings("rawtypes")
            Pair lastPt = dstPath.getPairValue();
            if (lastPt != null) {
                dstPath.lineTo(
                    KotlinReflectBridge.unboxFloat(lastPt.component1()),
                    KotlinReflectBridge.unboxFloat(lastPt.component2())
                );
            }
            return;
        }

        int base = pointIndex * 2;
        if (segType == VERB_LINE) {
            this.appendTrimmedLine(base, t1, dstPath);
        } else if (segType == VERB_QUADRATIC) {
            this.appendTrimmedQuadratic(base, t0, t1, dstPath);
        } else {
            this.appendTrimmedCubic(base, t0, t1, dstPath);
        }
    }

    private void appendTrimmedLine(int base, float t1, NebulaPath dstPath) {
        if (t1 == 1.0F) {
            dstPath.lineTo(this.points[base + 2], this.points[base + 3]);
            return;
        }
        float endX = this.points[base] + (this.points[base + 2] - this.points[base]) * t1;
        float endY = this.points[base + 1] + (this.points[base + 3] - this.points[base + 1]) * t1;
        dstPath.lineTo(endX, endY);
    }

    private void appendTrimmedQuadratic(int base, float t0, float t1, NebulaPath dstPath) {
        float[] pts = this.points;
        float ctrlX = Companion.accessBlossomQuadratic(COMPANION, pts[base], pts[base + 2], pts[base + 4], t0, t1);
        float ctrlY = Companion.accessBlossomQuadratic(COMPANION, pts[base + 1], pts[base + 3], pts[base + 5], t0, t1);
        float endX = t1 == 1.0F
            ? pts[base + 4]
            : Companion.accessBlossomQuadratic(COMPANION, pts[base], pts[base + 2], pts[base + 4], t1, t1);
        float endY = t1 == 1.0F
            ? pts[base + 5]
            : Companion.accessBlossomQuadratic(COMPANION, pts[base + 1], pts[base + 3], pts[base + 5], t1, t1);
        dstPath.quadraticTo(ctrlX, ctrlY, endX, endY);
    }

    private void appendTrimmedCubic(int base, float t0, float t1, NebulaPath dstPath) {
        float[] pts = this.points;
        float c1x = Companion.accessBlossomCubic(COMPANION, pts[base], pts[base + 2], pts[base + 4], pts[base + 6], t0, t0, t1);
        float c1y = Companion.accessBlossomCubic(COMPANION, pts[base + 1], pts[base + 3], pts[base + 5], pts[base + 7], t0, t0, t1);
        float c2x = Companion.accessBlossomCubic(COMPANION, pts[base], pts[base + 2], pts[base + 4], pts[base + 6], t0, t1, t1);
        float c2y = Companion.accessBlossomCubic(COMPANION, pts[base + 1], pts[base + 3], pts[base + 5], pts[base + 7], t0, t1, t1);
        float endX = t1 == 1.0F
            ? pts[base + 6]
            : Companion.accessBlossomCubic(COMPANION, pts[base], pts[base + 2], pts[base + 4], pts[base + 6], t1, t1, t1);
        float endY = t1 == 1.0F
            ? pts[base + 7]
            : Companion.accessBlossomCubic(COMPANION, pts[base + 1], pts[base + 3], pts[base + 5], pts[base + 7], t1, t1, t1);
        dstPath.cubicTo(c1x, c1y, c2x, c2y, endX, endY);
    }

    private void evaluateSegmentPointAndDerivative(int pointIndex, byte segType, float t, float[] out) {
        int base = pointIndex * 2;
        if (segType == VERB_LINE) {
            out[0] = this.points[base] + (this.points[base + 2] - this.points[base]) * t;
            out[1] = this.points[base + 1] + (this.points[base + 3] - this.points[base + 1]) * t;
            out[2] = this.points[base + 2] - this.points[base];
            out[3] = this.points[base + 3] - this.points[base + 1];
        } else if (segType == VERB_QUADRATIC) {
            this.evaluateQuadraticPointAndDerivative(base, t, out);
        } else {
            this.evaluateCubicPointAndDerivative(base, t, out);
        }
    }

    private void evaluateQuadraticPointAndDerivative(int base, float t, float[] out) {
        float[] pts = this.points;
        float invT = 1.0F - t;
        out[0] = invT * invT * pts[base] + 2.0F * invT * t * pts[base + 2] + t * t * pts[base + 4];
        out[1] = invT * invT * pts[base + 1] + 2.0F * invT * t * pts[base + 3] + t * t * pts[base + 5];
        float dx = invT * (pts[base + 2] - pts[base]) + t * (pts[base + 4] - pts[base + 2]);
        float dy = invT * (pts[base + 3] - pts[base + 1]) + t * (pts[base + 5] - pts[base + 3]);
        if (dx == 0.0F && dy == 0.0F) {
            dx = pts[base + 4] - pts[base];
            dy = pts[base + 5] - pts[base + 1];
        }
        out[2] = dx;
        out[3] = dy;
    }

    private void evaluateCubicPointAndDerivative(int base, float t, float[] out) {
        float[] pts = this.points;
        float invT = 1.0F - t;
        float w0 = invT * invT * invT;
        float w1 = 3.0F * invT * invT * t;
        float w2 = 3.0F * invT * t * t;
        float w3 = t * t * t;
        out[0] = w0 * pts[base] + w1 * pts[base + 2] + w2 * pts[base + 4] + w3 * pts[base + 6];
        out[1] = w0 * pts[base + 1] + w1 * pts[base + 3] + w2 * pts[base + 5] + w3 * pts[base + 7];

        float dx = invT * invT * (pts[base + 2] - pts[base])
            + 2.0F * invT * t * (pts[base + 4] - pts[base + 2])
            + t * t * (pts[base + 6] - pts[base + 4]);
        float dy = invT * invT * (pts[base + 3] - pts[base + 1])
            + 2.0F * invT * t * (pts[base + 5] - pts[base + 3])
            + t * t * (pts[base + 7] - pts[base + 5]);

        if (dx == 0.0F && dy == 0.0F) {
            int fallbackOffset = t < 0.5F ? 0 : 2;
            dx = pts[base + fallbackOffset + 4] - pts[base + fallbackOffset];
            dy = pts[base + fallbackOffset + 5] - pts[base + fallbackOffset + 1];
            if (dx == 0.0F && dy == 0.0F) {
                dx = pts[base + 6] - pts[base];
                dy = pts[base + 7] - pts[base + 1];
            }
        }
        out[2] = dx;
        out[3] = dy;
    }

    public static final class ContourBuilder {
        private static final float DEFAULT_FLATNESS_TOLERANCE = 0.05F;
        private static final float MIN_PARAM_DELTA = 9.536743E-7F;

        public final NebulaPath sourcePath;
        public final boolean forceClosed;
        public final double flatnessTolerance;
        public int verbCursor;
        public int pointCursor;
        public float[] pointBuffer;
        public int pointCount;
        public float[] lengthBuffer;
        public int[] segmentPointIndexBuffer;
        public byte[] segmentTypeBuffer;
        public float[] segmentEndTBuffer;
        public int segmentCount;
        public double accumulatedLength;

        public ContourBuilder(NebulaPath sourcePath, boolean forceClosed, float flatnessTolerance) {
            this.sourcePath = sourcePath;
            this.forceClosed = forceClosed;
            this.flatnessTolerance = (double) flatnessTolerance;
            this.pointBuffer = new float[32];
            this.lengthBuffer = new float[16];
            this.segmentPointIndexBuffer = new int[16];
            this.segmentTypeBuffer = new byte[16];
            this.segmentEndTBuffer = new float[16];
        }

        public ContourBuilder(
            NebulaPath sourcePath,
            boolean forceClosed,
            float flatnessTolerance,
            int defaultMask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(sourcePath, forceClosed, (defaultMask & 4) != 0 ? DEFAULT_FLATNESS_TOLERANCE : flatnessTolerance);
        }

        public ContourBuilder(NebulaPath sourcePath, boolean forceClosed) {
            this(sourcePath, forceClosed, 0.0F, 4, null);
        }

        public PathContourMeasure nextContour() {
            while (this.verbCursor < this.sourcePath.getCounter()) {
                PathContourMeasure contour = this.buildCurrentContour();
                if (contour != null) {
                    return contour;
                }
            }
            return null;
        }

        private PathContourMeasure buildCurrentContour() {
            this.pointCount = 0;
            this.segmentCount = 0;
            this.accumulatedLength = 0.0;

            VerbWalkState state = new VerbWalkState(this.forceClosed);
            byte[] verbs = this.sourcePath.getRect();
            float[] coords = this.sourcePath.getScaleArray();

            while (this.verbCursor < this.sourcePath.getCounter()) {
                byte verb = verbs[this.verbCursor];
                if (verb == VERB_MOVE && state.started) {
                    break;
                }
                this.verbCursor++;
                this.consumeVerb(verb, coords, state);
            }

            if (this.segmentCount == 0) {
                return null;
            }
            if (state.closed) {
                this.closeContourSegment(state.lastPointIndex);
            }

            return new PathContourMeasure(
                Arrays.copyOf(this.pointBuffer, this.pointCount * 2),
                Arrays.copyOf(this.lengthBuffer, this.segmentCount),
                Arrays.copyOf(this.segmentPointIndexBuffer, this.segmentCount),
                Arrays.copyOf(this.segmentTypeBuffer, this.segmentCount),
                Arrays.copyOf(this.segmentEndTBuffer, this.segmentCount),
                this.segmentCount,
                (float) this.accumulatedLength,
                state.closed,
                null
            );
        }

        private void consumeVerb(byte verb, float[] coords, VerbWalkState state) {
            switch (verb) {
                case VERB_MOVE -> {
                    state.currentX = coords[this.pointCursor * 2];
                    state.currentY = coords[this.pointCursor * 2 + 1];
                    this.pointCursor++;
                    this.appendPoint(state.currentX, state.currentY);
                    state.lastPointIndex = 0;
                    state.started = true;
                }
                case VERB_LINE -> this.consumeLineVerb(coords, state);
                case VERB_QUADRATIC -> this.consumeQuadraticVerb(coords, state);
                case VERB_CUBIC -> this.consumeCubicVerb(coords, state);
                default -> state.closed = true;
            }
        }

        private void consumeLineVerb(float[] coords, VerbWalkState state) {
            float targetX = coords[this.pointCursor * 2];
            float targetY = coords[this.pointCursor * 2 + 1];
            this.pointCursor++;
            double prevLen = this.accumulatedLength;
            this.measureLineSegment(state.currentX, state.currentY, targetX, targetY, state.lastPointIndex);
            if (this.accumulatedLength > prevLen) {
                this.appendPoint(targetX, targetY);
                state.lastPointIndex++;
            }
            state.currentX = targetX;
            state.currentY = targetY;
        }

        private void consumeQuadraticVerb(float[] coords, VerbWalkState state) {
            int base = this.pointCursor * 2;
            double[] quad = new double[] {
                state.currentX, state.currentY,
                coords[base], coords[base + 1],
                coords[base + 2], coords[base + 3]
            };
            double prevLen = this.accumulatedLength;
            this.subdivideQuadratic(quad, 0.0, 1.0, state.lastPointIndex);
            if (this.accumulatedLength > prevLen) {
                this.appendPoint(coords[base], coords[base + 1]);
                this.appendPoint(coords[base + 2], coords[base + 3]);
                state.lastPointIndex += 2;
            }
            state.currentX = coords[base + 2];
            state.currentY = coords[base + 3];
            this.pointCursor += 2;
        }

        private void consumeCubicVerb(float[] coords, VerbWalkState state) {
            int base = this.pointCursor * 2;
            double[] cubic = new double[] {
                state.currentX, state.currentY,
                coords[base], coords[base + 1],
                coords[base + 2], coords[base + 3],
                coords[base + 4], coords[base + 5]
            };
            double prevLen = this.accumulatedLength;
            this.subdivideCubic(cubic, 0.0, 1.0, state.lastPointIndex);
            if (this.accumulatedLength > prevLen) {
                for (int i = 0; i < 3; i++) {
                    this.appendPoint(coords[(this.pointCursor + i) * 2], coords[(this.pointCursor + i) * 2 + 1]);
                }
                state.lastPointIndex += 3;
            }
            state.currentX = coords[base + 4];
            state.currentY = coords[base + 5];
            this.pointCursor += 3;
        }

        private void closeContourSegment(int lastPointIndex) {
            double prevLen = this.accumulatedLength;
            float startX = this.pointBuffer[0];
            float startY = this.pointBuffer[1];
            this.measureLineSegment(
                this.pointBuffer[lastPointIndex * 2],
                this.pointBuffer[lastPointIndex * 2 + 1],
                startX,
                startY,
                lastPointIndex
            );
            if (this.accumulatedLength > prevLen) {
                this.appendPoint(startX, startY);
            }
        }

        private void appendPoint(float x, float y) {
            if (this.pointCount * 2 + 2 > this.pointBuffer.length) {
                this.pointBuffer = Arrays.copyOf(this.pointBuffer, this.pointBuffer.length * 2);
            }
            this.pointBuffer[this.pointCount * 2] = x;
            this.pointBuffer[this.pointCount * 2 + 1] = y;
            this.pointCount++;
        }

        private void recordSegment(int pointIndex, byte segType, double endT) {
            if (this.segmentCount == this.lengthBuffer.length) {
                int newCap = this.segmentCount * 2;
                this.lengthBuffer = Arrays.copyOf(this.lengthBuffer, newCap);
                this.segmentPointIndexBuffer = Arrays.copyOf(this.segmentPointIndexBuffer, newCap);
                this.segmentTypeBuffer = Arrays.copyOf(this.segmentTypeBuffer, newCap);
                this.segmentEndTBuffer = Arrays.copyOf(this.segmentEndTBuffer, newCap);
            }
            this.lengthBuffer[this.segmentCount] = (float) this.accumulatedLength;
            this.segmentPointIndexBuffer[this.segmentCount] = pointIndex;
            this.segmentTypeBuffer[this.segmentCount] = segType;
            this.segmentEndTBuffer[this.segmentCount] = (float) endT;
            this.segmentCount++;
        }

        private void measureLineSegment(float x0, float y0, float x1, float y1, int pointIndex) {
            double dx = (double) (x1 - x0);
            double dy = (double) (y1 - y0);
            double prevLen = this.accumulatedLength;
            this.accumulatedLength += Math.sqrt(dx * dx + dy * dy);
            if (this.accumulatedLength > prevLen) {
                this.recordSegment(pointIndex, VERB_LINE, 1.0);
            }
        }

        private void subdivideQuadratic(double[] pts, double t0, double t1, int pointIndex) {
            double devX = pts[2] / 2.0 - (pts[0] + pts[4]) / 4.0;
            double devY = pts[3] / 2.0 - (pts[1] + pts[5]) / 4.0;
            if (t1 - t0 > MIN_PARAM_DELTA && Math.max(Math.abs(devX), Math.abs(devY)) > this.flatnessTolerance) {
                double midT = (t0 + t1) / 2.0;
                double q0x = (pts[0] + pts[2]) / 2.0;
                double q0y = (pts[1] + pts[3]) / 2.0;
                double q1x = (pts[2] + pts[4]) / 2.0;
                double q1y = (pts[3] + pts[5]) / 2.0;
                double midX = (q0x + q1x) / 2.0;
                double midY = (q0y + q1y) / 2.0;
                this.subdivideQuadratic(new double[] {pts[0], pts[1], q0x, q0y, midX, midY}, t0, midT, pointIndex);
                this.subdivideQuadratic(new double[] {midX, midY, q1x, q1y, pts[4], pts[5]}, midT, t1, pointIndex);
                return;
            }

            double prevLen = this.accumulatedLength;
            this.accumulatedLength += this.hypotLength(pts[4] - pts[0], pts[5] - pts[1]);
            if (this.accumulatedLength > prevLen) {
                this.recordSegment(pointIndex, VERB_QUADRATIC, t1);
            }
        }

        private void subdivideCubic(double[] pts, double t0, double t1, int pointIndex) {
            if (t1 - t0 > MIN_PARAM_DELTA && this.isCubicExceedingTolerance(pts)) {
                double midT = (t0 + t1) / 2.0;
                double l1x = (pts[0] + pts[2]) / 2.0;
                double l1y = (pts[1] + pts[3]) / 2.0;
                double mx = (pts[2] + pts[4]) / 2.0;
                double my = (pts[3] + pts[5]) / 2.0;
                double r2x = (pts[4] + pts[6]) / 2.0;
                double r2y = (pts[5] + pts[7]) / 2.0;
                double l2x = (l1x + mx) / 2.0;
                double l2y = (l1y + my) / 2.0;
                double r1x = (mx + r2x) / 2.0;
                double r1y = (my + r2y) / 2.0;
                double midX = (l2x + r1x) / 2.0;
                double midY = (l2y + r1y) / 2.0;
                this.subdivideCubic(new double[] {pts[0], pts[1], l1x, l1y, l2x, l2y, midX, midY}, t0, midT, pointIndex);
                this.subdivideCubic(new double[] {midX, midY, r1x, r1y, r2x, r2y, pts[6], pts[7]}, midT, t1, pointIndex);
                return;
            }

            double prevLen = this.accumulatedLength;
            this.accumulatedLength += this.hypotLength(pts[6] - pts[0], pts[7] - pts[1]);
            if (this.accumulatedLength > prevLen) {
                this.recordSegment(pointIndex, VERB_CUBIC, t1);
            }
        }

        private boolean isCubicExceedingTolerance(double[] pts) {
            double oneThirdX = pts[0] + (pts[6] - pts[0]) / 3.0;
            double oneThirdY = pts[1] + (pts[7] - pts[1]) / 3.0;
            double twoThirdX = pts[0] + (pts[6] - pts[0]) * 2.0 / 3.0;
            double twoThirdY = pts[1] + (pts[7] - pts[1]) * 2.0 / 3.0;
            return Math.max(Math.abs(pts[2] - oneThirdX), Math.abs(pts[3] - oneThirdY)) > this.flatnessTolerance
                || Math.max(Math.abs(pts[4] - twoThirdX), Math.abs(pts[5] - twoThirdY)) > this.flatnessTolerance;
        }

        private double hypotLength(double dx, double dy) {
            return Math.sqrt(dx * dx + dy * dy);
        }

        private static final class VerbWalkState {
            boolean closed;
            boolean started;
            float currentX;
            float currentY;
            int lastPointIndex = -1;

            VerbWalkState(boolean forceClosed) {
                this.closed = forceClosed;
            }
        }
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        private float blossomQuadratic(float p0, float p1, float p2, float u, float v) {
            float a = p0 + (p1 - p0) * u;
            float b = p1 + (p2 - p1) * u;
            return a + (b - a) * v;
        }

        private float blossomCubic(float p0, float p1, float p2, float p3, float u, float v, float w) {
            float a0 = p0 + (p1 - p0) * u;
            float a1 = p1 + (p2 - p1) * u;
            float a2 = p2 + (p3 - p2) * u;
            float b0 = a0 + (a1 - a0) * v;
            float b1 = a1 + (a2 - a1) * v;
            return b0 + (b1 - b0) * w;
        }

        public static float accessBlossomQuadratic(Companion companion, float p0, float p1, float p2, float u, float v) {
            return companion.blossomQuadratic(p0, p1, p2, u, v);
        }

        public static float accessBlossomCubic(
            Companion companion,
            float p0,
            float p1,
            float p2,
            float p3,
            float u,
            float v,
            float w
        ) {
            return companion.blossomCubic(p0, p1, p2, p3, u, v, w);
        }
    }
}
