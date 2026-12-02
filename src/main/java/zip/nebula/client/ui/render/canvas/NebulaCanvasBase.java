package zip.nebula.client.ui.render.canvas;

import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PointMode;
import androidx.compose.ui.graphics.Vertices;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.ui.compose.adapter.CanvasAdapter;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.GlyphRun;
import zip.nebula.client.ui.render.world.NebulaGraphicsLayer;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;

public abstract class NebulaCanvasBase extends CanvasAdapter {
    private static final long LOWER_32_BIT_MASK = 0xFFFFFFFFL;

    private static long packOffset(float x, float y) {
        long xBits = (long) Float.floatToRawIntBits(x);
        long yBits = (long) Float.floatToRawIntBits(y);
        return ComposeUnits.offset((xBits << 32) | (yBits & LOWER_32_BIT_MASK));
    }

    @Override
    public void drawPath(Path path, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawPath(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    @Override
    public void drawArc(
        float left,
        float top,
        float right,
        float bottom,
        float startAngle,
        float sweepAngle,
        boolean useCenter,
        Paint paint
    ) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawArc(FFFFFFZLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    @Override
    public void drawArc(Rect rect, float startAngle, float sweepAngle, boolean useCenter, Paint paint) {
        super.drawArc(rect, startAngle, sweepAngle, useCenter, paint);
    }

    @Override
    public void drawRect(float left, float top, float right, float bottom, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawRect(FFFFLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    @Override
    public void drawRect(Rect rect, Paint paint) {
        super.drawRect(rect, paint);
    }

    @Override
    public void drawOval(float left, float top, float right, float bottom, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawOval(FFFFLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    @Override
    public void drawOval(Rect rect, Paint paint) {
        super.drawOval(rect, paint);
    }

    public void clipPath_mtrdD_E(Path path, int clipOp) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.clipPath-mtrdD-E(Landroidx/compose/ui/graphics/Path;I)V is abstract"
        );
    }

    public void drawRawPoints_O7TthRY(int pointMode, float[] points, Paint paint) {
        int pointCount = points.length / 2;
        int pointsMode = ComposeGraphicsReflectBridge.PointMode$Companion_getPoints_r_lszbg(PointMode.Companion);
        int linesMode = ComposeGraphicsReflectBridge.PointMode$Companion_getLines_r_lszbg(PointMode.Companion);

        if (ComposeGraphicsReflectBridge.PointMode_equals_impl0(pointMode, pointsMode)) {
            this.drawDisconnectedPoints(points, pointCount, paint);
        } else if (ComposeGraphicsReflectBridge.PointMode_equals_impl0(pointMode, linesMode)) {
            this.drawPointPairsAsLines(points, pointCount / 2, paint);
        } else {
            this.drawConnectedPolygonPoints(points, pointCount - 1, paint);
        }
    }

    private void drawDisconnectedPoints(float[] points, int pointCount, Paint paint) {
        for (int i = 0; i < pointCount; i++) {
            long pt = packOffset(points[i * 2], points[i * 2 + 1]);
            this.drawLine_Wko1d7g(pt, pt, paint);
        }
    }

    private void drawPointPairsAsLines(float[] points, int segmentCount, Paint paint) {
        for (int i = 0; i < segmentCount; i++) {
            int base = i * 4;
            long start = packOffset(points[base], points[base + 1]);
            long end = packOffset(points[base + 2], points[base + 3]);
            this.drawLine_Wko1d7g(start, end, paint);
        }
    }

    private void drawConnectedPolygonPoints(float[] points, int segmentCount, Paint paint) {
        for (int i = 0; i < segmentCount; i++) {
            int base = i * 2;
            long start = packOffset(points[base], points[base + 1]);
            long end = packOffset(points[base + 2], points[base + 3]);
            this.drawLine_Wko1d7g(start, end, paint);
        }
    }

    public void drawLine_Wko1d7g(long p1, long p2, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawLine-Wko1d7g(JJLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    public void drawCircle_9KIMszo(long center, float radius, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawCircle-9KIMszo(JFLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    public void drawImage_d_4ec7I(ImageBitmap image, long topLeftOffset, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawImage-d-4ec7I(Landroidx/compose/ui/graphics/ImageBitmap;JLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    public void drawImageRect_HPBpro0(
        ImageBitmap image,
        long srcOffset,
        long srcSize,
        long dstOffset,
        long dstSize,
        Paint paint
    ) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawImageRect-HPBpro0(Landroidx/compose/ui/graphics/ImageBitmap;JJJJLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    @SuppressWarnings("rawtypes")
    public void drawPoints_O7TthRY(int pointMode, List points, Paint paint) {
        float[] rawPoints = new float[points.size() * 2];
        int index = 0;
        for (Object item : points) {
            int current = index++;
            if (current < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            long packed = ComposeUnits.offsetUnbox((Offset) item);
            rawPoints[current * 2] = Float.intBitsToFloat((int) (packed >> 32));
            rawPoints[current * 2 + 1] = Float.intBitsToFloat((int) (packed & LOWER_32_BIT_MASK));
        }
        this.drawRawPoints_O7TthRY(pointMode, rawPoints, paint);
    }

    public void concat_58bKbWc(float[] matrix) {
        throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.concat-58bKbWc([F)V is abstract");
    }

    public void clipRect_mtrdD_E(Rect rect, int clipOp) {
        super.clipRect_mtrdD_E(rect, clipOp);
    }

    public void drawVertices_TPEHhCM(Vertices vertices, int blendMode, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawVertices-TPEHhCM(Landroidx/compose/ui/graphics/Vertices;ILandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    public void clipRect_N_I0leg(float left, float top, float right, float bottom, int clipOp) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.clipRect-N_I0leg(FFFFI)V is abstract"
        );
    }

    @Override
    public void drawRoundRect(
        float left,
        float top,
        float right,
        float bottom,
        float radiusX,
        float radiusY,
        Paint paint
    ) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawRoundRect(FFFFFFLandroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    public abstract void drawBlurredRect(Rect rect, float radius, float cornerRadiusX, float cornerRadiusY);

    public abstract void drawGlyphRun(GlyphRun glyphRun, float x, float y, Paint paint);

    @Override
    public void translate(float dx, float dy) {
        throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.translate(FF)V is abstract");
    }

    @SuppressWarnings("rawtypes")
    public abstract void drawCustomLayer(Rect bounds, Function1 callback);

    public abstract void drawGraphicsLayer(NebulaGraphicsLayer graphicsLayer);

    @Override
    public void drawArcRad(Rect rect, float startAngleRadians, float sweepAngleRadians, boolean useCenter, Paint paint) {
        super.drawArcRad(rect, startAngleRadians, sweepAngleRadians, useCenter, paint);
    }

    @Override
    public void disableZ() {
    }

    @Override
    public void enableZ() {
    }

    @Override
    public void saveLayer(Rect bounds, Paint paint) {
        throw new AbstractMethodError(
            "Method zip/nebula/client/ui/render/NebulaCanvasBase.saveLayer(Landroidx/compose/ui/geometry/Rect;Landroidx/compose/ui/graphics/Paint;)V is abstract"
        );
    }

    @Override
    public void skewRad(float sxRad, float syRad) {
        super.skewRad(sxRad, syRad);
    }

    @Override
    public void scale(float sx, float sy) {
        throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.scale(FF)V is abstract");
    }

    @Override
    public void save() {
        throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.save()V is abstract");
    }

    @Override
    public void rotate(float degrees) {
        throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.rotate(F)V is abstract");
    }

    @Override
    public void restore() {
        throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.restore()V is abstract");
    }

    @Override
    public void skew(float sx, float sy) {
        throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.skew(FF)V is abstract");
    }
}
