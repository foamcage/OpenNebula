package zip.nebula.client.ui.render.canvas;

import androidx.compose.ui.graphics.StrokeJoin;
import java.util.ArrayList;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.render.world.PolygonContour;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class PathStrokeTessellator {
    public static final PathStrokeTessellator INSTANCE = new PathStrokeTessellator();

    private static final double MIN_ARC_STEP_RADIANS = 0.001;
    private static final int MIN_CIRCLE_SEGMENTS = 8;
    private static final int MAX_CIRCLE_SEGMENTS = 128;
    private static final int MAX_ROUND_JOIN_SEGMENTS = 64;
    private static final float COLLINEAR_EPSILON = 1.0E-6F;

    private PathStrokeTessellator() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public List<PolygonContour> tessellateStroke(
        List contours,
        float strokeWidth,
        int strokeCap,
        int strokeJoin,
        float miterLimit,
        float tolerance
    ) {
        float halfWidth = strokeWidth / 2.0F;
        List<PolygonContour> output = new ArrayList<>();
        if (halfWidth <= 0.0F) {
            return output;
        }

        for (Object item : contours) {
            PolygonContour contour = (PolygonContour) item;
            this.tessellateSingleContour(output, contour, halfWidth, strokeCap, strokeJoin, miterLimit, tolerance);
        }
        return output;
    }

    private void tessellateSingleContour(
        List<PolygonContour> output,
        PolygonContour contour,
        float halfWidth,
        int strokeCap,
        int strokeJoin,
        float miterLimit,
        float tolerance
    ) {
        Pair<float[], float[]> deduped = this.deduplicateVertices(contour);
        float[] xs = deduped.component1();
        float[] ys = deduped.component2();
        int count = xs.length;
        if (count == 0) {
            return;
        }
        if (count == 1) {
            this.tessellateDegeneratePoint(output, xs[0], ys[0], halfWidth, strokeCap, tolerance);
            return;
        }

        boolean closed = contour.isEnabled();
        int segmentCount = closed ? count : count - 1;
        for (int i = 0; i < segmentCount; i++) {
            int next = (i + 1) % count;
            output.add(this.buildSegmentQuad(xs[i], ys[i], xs[next], ys[next], halfWidth));
        }

        IntRange joinRange = closed ? RangesKt.until(0, count) : RangesKt.until(1, count - 1);
        for (int idx = joinRange.getFirst(), last = joinRange.getLast(); idx <= last; idx++) {
            int prev = (idx - 1 + count) % count;
            int next = (idx + 1) % count;
            this.appendStrokeJoin(
                output,
                xs[prev],
                ys[prev],
                xs[idx],
                ys[idx],
                xs[next],
                ys[next],
                halfWidth,
                strokeJoin,
                miterLimit,
                tolerance
            );
        }

        if (!closed) {
            this.appendStrokeCap(output, xs[1], ys[1], xs[0], ys[0], halfWidth, strokeCap, tolerance);
            this.appendStrokeCap(output, xs[count - 2], ys[count - 2], xs[count - 1], ys[count - 1], halfWidth, strokeCap, tolerance);
        }
    }

    private void tessellateDegeneratePoint(
        List<PolygonContour> output,
        float x,
        float y,
        float halfWidth,
        int strokeCap,
        float tolerance
    ) {
        if (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap, ComposeGraphics.strokeCapRound())) {
            output.add(this.buildCirclePolygon(x, y, halfWidth, tolerance));
        } else if (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap, ComposeGraphics.strokeCapSquare())) {
            float[] quadX = new float[] {x - halfWidth, x + halfWidth, x + halfWidth, x - halfWidth};
            float[] quadY = new float[] {y - halfWidth, y - halfWidth, y + halfWidth, y + halfWidth};
            output.add(this.createCcwPolygon(quadX, quadY));
        }
    }

    private PolygonContour buildSegmentQuad(float x0, float y0, float x1, float y1, float halfWidth) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float len = (float) Math.sqrt((double) (dx * dx + dy * dy));
        float nx = -dy / len * halfWidth;
        float ny = dx / len * halfWidth;
        float[] xs = new float[] {x0 + nx, x1 + nx, x1 - nx, x0 - nx};
        float[] ys = new float[] {y0 + ny, y1 + ny, y1 - ny, y0 - ny};
        return this.createCcwPolygon(xs, ys);
    }

    private float computeArcAngleStep(float radius, float tolerance) {
        double cosHalf = RangesKt.coerceIn(1.0 - (double) (tolerance / radius), -1.0, 1.0);
        return (float) RangesKt.coerceAtLeast(2.0 * Math.acos(cosHalf), MIN_ARC_STEP_RADIANS);
    }

    private PolygonContour buildCirclePolygon(float cx, float cy, float radius, float tolerance) {
        int segments = RangesKt.coerceIn(
            (int) Math.ceil((Math.PI * 2.0) / (double) this.computeArcAngleStep(radius, tolerance)),
            MIN_CIRCLE_SEGMENTS,
            MAX_CIRCLE_SEGMENTS
        );
        float[] xs = new float[segments];
        float[] ys = new float[segments];
        for (int i = 0; i < segments; i++) {
            double angle = (Math.PI * 2.0) * (double) i / (double) segments;
            xs[i] = cx + radius * (float) Math.cos(angle);
            ys[i] = cy + radius * (float) Math.sin(angle);
        }
        return this.createCcwPolygon(xs, ys);
    }

    private void appendStrokeJoin(
        List<PolygonContour> output,
        float prevX,
        float prevY,
        float jointX,
        float jointY,
        float nextX,
        float nextY,
        float halfWidth,
        int strokeJoin,
        float miterLimit,
        float tolerance
    ) {
        float dx1 = jointX - prevX;
        float dy1 = jointY - prevY;
        float dx2 = nextX - jointX;
        float dy2 = nextY - jointY;
        float len1 = (float) Math.sqrt((double) (dx1 * dx1 + dy1 * dy1));
        float len2 = (float) Math.sqrt((double) (dx2 * dx2 + dy2 * dy2));
        if (len1 == 0.0F || len2 == 0.0F) {
            return;
        }

        float cross = dx1 * dy2 - dy1 * dx2;
        if (Math.abs(cross) <= COLLINEAR_EPSILON * len1 * len2 && dx1 * dx2 + dy1 * dy2 > 0.0F) {
            return;
        }

        float turnSign = cross > 0.0F ? -1.0F : 1.0F;
        float n1x = -dy1 / len1 * halfWidth * turnSign;
        float n1y = dx1 / len1 * halfWidth * turnSign;
        float n2x = -dy2 / len2 * halfWidth * turnSign;
        float n2y = dx2 / len2 * halfWidth * turnSign;

        if (ComposeGraphicsReflectBridge.StrokeJoin_equals_impl0(strokeJoin, ComposeGraphics.strokeJoinRound())) {
            this.appendRoundJoin(output, jointX, jointY, n1x, n1y, n2x, n2y, halfWidth, tolerance);
        } else {
            this.appendMiterOrBevelJoin(output, jointX, jointY, n1x, n1y, n2x, n2y, halfWidth, strokeJoin, miterLimit);
        }
    }

    private void appendRoundJoin(
        List<PolygonContour> output,
        float jointX,
        float jointY,
        float n1x,
        float n1y,
        float n2x,
        float n2y,
        float halfWidth,
        float tolerance
    ) {
        float startAngle = (float) Math.atan2((double) n1y, (double) n1x);
        float sweepAngle = (float) Math.atan2((double) n2y, (double) n2x) - startAngle;
        if ((double) sweepAngle > Math.PI) {
            sweepAngle -= (float) (Math.PI * 2.0);
        }
        if ((double) sweepAngle < -Math.PI) {
            sweepAngle += (float) (Math.PI * 2.0);
        }

        int steps = RangesKt.coerceIn(
            (int) ((float) Math.ceil((double) (Math.abs(sweepAngle) / this.computeArcAngleStep(halfWidth, tolerance)))),
            1,
            MAX_ROUND_JOIN_SEGMENTS
        );
        float[] xs = new float[steps + 2];
        float[] ys = new float[steps + 2];
        xs[0] = jointX;
        ys[0] = jointY;
        for (int i = 0; i <= steps; i++) {
            float angle = startAngle + sweepAngle * (float) i / (float) steps;
            xs[i + 1] = jointX + halfWidth * (float) Math.cos((double) angle);
            ys[i + 1] = jointY + halfWidth * (float) Math.sin((double) angle);
        }
        output.add(this.createCcwPolygon(xs, ys));
    }

    private void appendMiterOrBevelJoin(
        List<PolygonContour> output,
        float jointX,
        float jointY,
        float n1x,
        float n1y,
        float n2x,
        float n2y,
        float halfWidth,
        int strokeJoin,
        float miterLimit
    ) {
        int miterJoin = ComposeGraphicsReflectBridge.StrokeJoin$Companion_getMiter_LxFBmk8(StrokeJoin.Companion);
        if (ComposeGraphicsReflectBridge.StrokeJoin_equals_impl0(strokeJoin, miterJoin)) {
            float sumX = n1x + n2x;
            float sumY = n1y + n2y;
            float sumLen = (float) Math.sqrt((double) (sumX * sumX + sumY * sumY));
            if (sumLen > 0.0F) {
                float cosHalf = sumLen / (2.0F * halfWidth);
                if (cosHalf > 0.0F && 1.0F / cosHalf <= miterLimit) {
                    float scale = halfWidth / cosHalf / sumLen;
                    float[] xs = new float[] {jointX, jointX + n1x, jointX + sumX * scale, jointX + n2x};
                    float[] ys = new float[] {jointY, jointY + n1y, jointY + sumY * scale, jointY + n2y};
                    output.add(this.createCcwPolygon(xs, ys));
                    return;
                }
            }
        }

        float[] bevelX = new float[] {jointX, jointX + n1x, jointX + n2x};
        float[] bevelY = new float[] {jointY, jointY + n1y, jointY + n2y};
        output.add(this.createCcwPolygon(bevelX, bevelY));
    }

    private void appendStrokeCap(
        List<PolygonContour> output,
        float prevX,
        float prevY,
        float endX,
        float endY,
        float halfWidth,
        int strokeCap,
        float tolerance
    ) {
        if (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap, ComposeGraphics.strokeCapRound())) {
            output.add(this.buildCirclePolygon(endX, endY, halfWidth, tolerance));
            return;
        }
        if (!ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap, ComposeGraphics.strokeCapSquare())) {
            return;
        }

        float dx = endX - prevX;
        float dy = endY - prevY;
        float len = (float) Math.sqrt((double) (dx * dx + dy * dy));
        if (len == 0.0F) {
            return;
        }
        float tx = dx / len * halfWidth;
        float ty = dy / len * halfWidth;
        float[] xs = new float[] {endX - ty, endX - ty + tx, endX + ty + tx, endX + ty};
        float[] ys = new float[] {endY + tx, endY + tx + ty, endY - tx + ty, endY - tx};
        output.add(this.createCcwPolygon(xs, ys));
    }

    private Pair<float[], float[]> deduplicateVertices(PolygonContour contour) {
        int count = contour.getCount();
        List<Float> xs = new ArrayList<>(count);
        List<Float> ys = new ArrayList<>(count);
        float[] rawX = contour.getFactorArray();
        float[] rawY = contour.getPrimaryFactorArray();

        for (int i = 0; i < count; i++) {
            float x = rawX[i];
            float y = rawY[i];
            if (xs.isEmpty()
                || KotlinReflectBridge.unboxFloat(CollectionsKt.last(xs)) != x
                || KotlinReflectBridge.unboxFloat(CollectionsKt.last(ys)) != y) {
                xs.add(x);
                ys.add(y);
            }
        }

        if (contour.isEnabled()
            && xs.size() > 1
            && KotlinReflectBridge.unboxFloat(CollectionsKt.first(xs)) == KotlinReflectBridge.unboxFloat(CollectionsKt.last(xs))
            && KotlinReflectBridge.unboxFloat(CollectionsKt.first(ys)) == KotlinReflectBridge.unboxFloat(CollectionsKt.last(ys))) {
            xs.remove(xs.size() - 1);
            ys.remove(ys.size() - 1);
        }
        return TuplesKt.to(CollectionsKt.toFloatArray(xs), CollectionsKt.toFloatArray(ys));
    }

    private PolygonContour createCcwPolygon(float[] xs, float[] ys) {
        float signedArea2 = 0.0F;
        int n = xs.length;
        for (int i = 0; i < n; i++) {
            int next = (i + 1) % n;
            signedArea2 += xs[i] * ys[next] - xs[next] * ys[i];
        }
        if (signedArea2 < 0.0F) {
            ArraysKt.reverse(xs);
            ArraysKt.reverse(ys);
        }
        return new PolygonContour(xs, ys, n, true);
    }
}
