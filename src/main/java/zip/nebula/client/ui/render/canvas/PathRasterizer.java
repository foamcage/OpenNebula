package zip.nebula.client.ui.render.canvas;

import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.PathFillType;
import androidx.compose.ui.graphics.Shader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.image.BoxBlurFilter;
import zip.nebula.client.ui.image.TextureAtlasAllocator;
import zip.nebula.client.ui.render.canvas.PathRasterCacheModels.AlphaBitmapEntry;
import zip.nebula.client.ui.render.canvas.PathRasterCacheModels.CombinedKey;
import zip.nebula.client.ui.render.canvas.PathRasterCacheModels.RasterBitmap;
import zip.nebula.client.ui.render.canvas.PathRasterCacheModels.RasterKey;
import zip.nebula.client.ui.render.canvas.PathRasterCacheModels.RasterMaskEntry;
import zip.nebula.client.ui.render.canvas.PathRasterCacheModels.StrokeSpec;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.world.AtlasTileUpload;
import zip.nebula.client.ui.render.world.ComposeGraphicsConversions;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.render.world.PolygonContour;
import zip.nebula.client.ui.render.world.ScanlineRasterizer;
import zip.nebula.client.ui.shader.NebulaPlatformShader;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;

public final class PathRasterizer {
    public static final PathRasterizer INSTANCE = new PathRasterizer();

    private static final int MAX_RASTER_DIMENSION = 2048;
    private static final float LARGE_PATH_CLIP_THRESHOLD = 1024.0F;
    private static final long STALE_ENTRY_FRAME_TTL = 600L;
    private static final long PERIODIC_EVICTION_INTERVAL_FRAMES = 120L;
    private static final int ALPHA_CHANNEL_MAX = 255;
    private static final int ALPHA_ROUNDING_BIAS = 127;
    private static final int RGBA_BYTES_PER_PIXEL = 4;

    private static final int MATRIX_SCALE_X = 0;
    private static final int MATRIX_SKEW_Y = 1;
    private static final int MATRIX_PERSPECTIVE_X = 3;
    private static final int MATRIX_SKEW_X = 4;
    private static final int MATRIX_SCALE_Y = 5;
    private static final int MATRIX_PERSPECTIVE_Y = 7;
    private static final int MATRIX_TRANSLATE_X = 12;
    private static final int MATRIX_TRANSLATE_Y = 13;
    private static final int MATRIX_PERSPECTIVE_W = 15;

    private static final float SUBPIXEL_SNAP_STEPS = 8.0F;
    private static final float BLUR_SIGMA_PAD_MULTIPLIER = 3.0F;
    private static final float RASTER_BOUNDS_PAD = 1.0F;
    private static final float FLATTEN_TOLERANCE = 0.2F;
    private static final float MIN_MATRIX_SCALE = 0.001F;
    private static final float HAIRLINE_STROKE_WIDTH = 1.0F;
    private static final int BOUNDING_BOX_CORNERS = 4;
    private static final int SEGMENT_POINT_COUNT = 4;

    public static final HashMap<RasterKey, RasterMaskEntry> rasterBitmapCache = new HashMap<>();
    public static ArrayList<RasterKey> activeEdgeBuffer = new ArrayList<>();
    public static ArrayList<RasterKey> contourScratchBuffer = new ArrayList<>();
    public static long lastCleanupFrame = -1L;
    public static final HashMap<Object, AlphaBitmapEntry> combinedMaskCache = new HashMap<>();

    private PathRasterizer() {
    }

    public AtlasTileUpload combineClipMasks(
        AtlasTileUpload firstMask,
        AtlasTileUpload secondMask,
        ComposeClipMask clipBounds
    ) {
        int left = (int) ((float) Math.floor((double) clipBounds.getFactor()));
        int top = (int) ((float) Math.floor((double) clipBounds.getPrimaryFactor()));
        int right = (int) ((float) Math.ceil((double) clipBounds.getSecondaryFactor()));
        int bottom = (int) ((float) Math.ceil((double) clipBounds.getAlternateFactor()));

        AtlasTileUpload[] masks = new AtlasTileUpload[] {firstMask, secondMask};
        for (AtlasTileUpload mask : masks) {
            if (!mask.isEnabled()) {
                left = Math.max(left, mask.getCountAlt());
                top = Math.max(top, mask.getPrimaryCount());
                right = Math.min(right, mask.getCount());
                bottom = Math.min(bottom, mask.getCountPrimary());
            }
        }
        if (right <= left || bottom <= top) {
            return null;
        }

        int width = Math.min(right - left, MAX_RASTER_DIMENSION);
        int height = Math.min(bottom - top, MAX_RASTER_DIMENSION);
        CombinedKey combinedKey = new CombinedKey(
            firstMask.getPayload(),
            firstMask.isEnabled(),
            secondMask.getPayload(),
            secondMask.isEnabled(),
            secondMask.getCountAlt() - firstMask.getCountAlt(),
            secondMask.getPrimaryCount() - firstMask.getPrimaryCount(),
            left - firstMask.getCountAlt(),
            top - firstMask.getPrimaryCount(),
            width,
            height
        );

        AlphaBitmapEntry cached = combinedMaskCache.get(combinedKey);
        byte[] combinedPixels;
        if (cached != null) {
            cached.setLastUsedFrame(lastCleanupFrame);
            combinedPixels = cached.getBitmap().pixels();
        } else {
            combinedPixels = multiplyMaskPixels(firstMask, secondMask, left, top, width, height);
            RasterBitmap bitmap = new RasterBitmap(combinedPixels, 0, 0, width, height);
            combinedMaskCache.put(combinedKey, new AlphaBitmapEntry(bitmap, lastCleanupFrame, lastCleanupFrame));
        }
        boolean reusedAcrossFrames = cached != null && cached.getCreatedFrame() < lastCleanupFrame;
        return new AtlasTileUpload(combinedKey, combinedPixels, left, top, width, height, false, reusedAcrossFrames);
    }

    private static byte[] multiplyMaskPixels(
        AtlasTileUpload firstMask,
        AtlasTileUpload secondMask,
        int left,
        int top,
        int width,
        int height
    ) {
        int totalPixels = width * height;
        byte[] combined = new byte[totalPixels];
        for (int i = 0; i < totalPixels; i++) {
            int x = left + i % width;
            int y = top + i / width;
            int product = firstMask.resolveCount(x, y) * secondMask.resolveCount(x, y);
            combined[i] = (byte) ((product + ALPHA_ROUNDING_BIAS) / ALPHA_CHANNEL_MAX);
        }
        return combined;
    }

    public ByteBuffer expandAlphaToRgbaBuffer(byte[] alphaPixels) {
        ByteBuffer buffer = MemoryUtil.memAlloc(alphaPixels.length * RGBA_BYTES_PER_PIXEL);
        for (byte alpha : alphaPixels) {
            buffer.put(alpha).put(alpha).put(alpha).put(alpha);
        }
        buffer.flip();
        return buffer;
    }

    public static boolean isCombinedMaskStale(long currentFrame, Map.Entry<RasterKey, RasterMaskEntry> entry) {
        return currentFrame - entry.getValue().getLastUsedFrame() > STALE_ENTRY_FRAME_TTL;
    }

    public static boolean isBitmapEntryStale(long currentFrame, Map.Entry<Object, AlphaBitmapEntry> entry) {
        return currentFrame - entry.getValue().getLastUsedFrame() > STALE_ENTRY_FRAME_TTL;
    }

    public static boolean isBitmapBudgetExceeded(long currentFrame, Map.Entry<Object, AlphaBitmapEntry> entry) {
        AlphaBitmapEntry value = entry.getValue();
        return value.getLastUsedFrame() < currentFrame - 1L && value.getCreatedFrame() == value.getLastUsedFrame();
    }

    private void evictStaleCaches() {
        long currentFrame = ComposeGpuResources.INSTANCE.getTimestamp();
        if (currentFrame == lastCleanupFrame) {
            return;
        }
        lastCleanupFrame = currentFrame;
        for (RasterKey key : activeEdgeBuffer) {
            RasterMaskEntry entry = rasterBitmapCache.get(key);
            if (entry != null && entry.getAlphaBytes() != null) {
                rasterBitmapCache.remove(key);
            }
        }
        activeEdgeBuffer = contourScratchBuffer;
        contourScratchBuffer = new ArrayList<>();

        combinedMaskCache.entrySet().removeIf(entry -> isBitmapBudgetExceeded(currentFrame, entry));
        if (currentFrame % PERIODIC_EVICTION_INTERVAL_FRAMES == 0L) {
            rasterBitmapCache.entrySet().removeIf(entry -> isCombinedMaskStale(currentFrame, entry));
            combinedMaskCache.entrySet().removeIf(entry -> isBitmapEntryStale(currentFrame, entry));
        }
    }

    public void drawRasterizedPath(NebulaComposeCanvas canvas, NebulaPath path, NebulaPaint paint) {
        if (path.isEmpty()) {
            return;
        }
        this.evictStaleCaches();
        float[] matrix = canvas.copyTransformMatrix();
        float baseX = this.floorTranslationComponent(matrix, MATRIX_TRANSLATE_X);
        float baseY = this.floorTranslationComponent(matrix, MATRIX_TRANSLATE_Y);
        StrokeSpec strokeSpec = resolveStrokeSpec(paint);
        float maxScale = computeMaxMatrixScale(matrix);
        NebulaBlurFilter blurFilter = paint.getStrokeStyle();
        float blurRadius = (blurFilter != null ? blurFilter.getRadius() : 0.0F) * maxScale;
        float strokePadding = strokeSpec != null
            ? Math.max(strokeSpec.width() * maxScale, HAIRLINE_STROKE_WIDTH) * Math.max(strokeSpec.miter(), HAIRLINE_STROKE_WIDTH)
            : 0.0F;

        RasterKey rasterKey = this.buildRasterKey(
            path,
            matrix,
            baseX,
            baseY,
            strokeSpec,
            blurRadius,
            canvas.getClipBounds(),
            strokePadding
        );

        ObjectRef<TextureAtlasAllocator.GpuTextureHolderHolder> textureHolderRef = new ObjectRef<>();
        int[] quadBounds = this.resolveOrUploadRasterMask(rasterKey, path, matrix, textureHolderRef);
        if (quadBounds == null) {
            return;
        }

        float drawX = baseX + (float) quadBounds[0];
        float drawY = baseY + (float) quadBounds[1];
        int drawWidth = quadBounds[2];
        int drawHeight = quadBounds[3];
        NebulaPaint effectivePaint = resolveTransformedShaderPaint(paint, matrix);
        canvas.withIdentityMatrix(() -> drawRasterizedTextureQuad(
            canvas,
            textureHolderRef,
            drawX,
            drawY,
            drawWidth,
            drawHeight,
            effectivePaint
        ));
    }

    private int[] resolveOrUploadRasterMask(
        RasterKey rasterKey,
        NebulaPath path,
        float[] matrix,
        ObjectRef<TextureAtlasAllocator.GpuTextureHolderHolder> textureHolderRef
    ) {
        TextureAtlasAllocator allocator = ComposeGpuResources.INSTANCE.getTransientItem();
        RasterMaskEntry cachedEntry = rasterBitmapCache.get(rasterKey);
        textureHolderRef.element = allocator.computeGpuTextureHolderHolder(rasterKey);

        if (cachedEntry != null && textureHolderRef.element == null) {
            byte[] alphaBytes = cachedEntry.getAlphaBytes();
            if (alphaBytes != null) {
                textureHolderRef.element = allocator.computeGpuTextureHolderHolderPrimary(
                    rasterKey,
                    cachedEntry.getWidth(),
                    cachedEntry.getHeight(),
                    this.expandAlphaToRgbaBuffer(alphaBytes)
                );
                cachedEntry.setAlphaBytes(null);
            } else {
                rasterBitmapCache.remove(rasterKey);
                cachedEntry = null;
            }
        }

        if (cachedEntry != null && textureHolderRef.element != null) {
            cachedEntry.setLastUsedFrame(lastCleanupFrame);
            return new int[] {
                cachedEntry.getLeft(),
                cachedEntry.getTop(),
                cachedEntry.getWidth(),
                cachedEntry.getHeight()
            };
        }

        RasterBitmap rasterBitmap = this.rasterizeToAlphaBitmap(rasterKey, path, matrix);
        if (rasterBitmap == null) {
            return null;
        }
        textureHolderRef.element = allocator.computeGpuTextureHolderHolder(
            rasterKey,
            rasterBitmap.width(),
            rasterBitmap.height(),
            this.expandAlphaToRgbaBuffer(rasterBitmap.pixels())
        );
        rasterBitmapCache.put(
            rasterKey,
            new RasterMaskEntry(
                rasterBitmap.originX(),
                rasterBitmap.originY(),
                rasterBitmap.width(),
                rasterBitmap.height(),
                rasterBitmap.pixels(),
                lastCleanupFrame
            )
        );
        contourScratchBuffer.add(rasterKey);
        return new int[] {
            rasterBitmap.originX(),
            rasterBitmap.originY(),
            rasterBitmap.width(),
            rasterBitmap.height()
        };
    }

    private static StrokeSpec resolveStrokeSpec(NebulaPaint paint) {
        int strokeStyle = ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion);
        if (!ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(paint.getStyle_TiuSbCo(), strokeStyle)) {
            return null;
        }
        return new StrokeSpec(
            paint.getStrokeWidth(),
            paint.getStrokeCap_KaPHkGw(),
            paint.getStrokeJoin_LxFBmk8(),
            paint.getStrokeMiterLimit()
        );
    }

    private static NebulaPaint resolveTransformedShaderPaint(NebulaPaint paint, float[] matrix) {
        Shader shader = paint.getShader();
        if (shader == null) {
            return paint;
        }
        NebulaPaint derivedPaint = paint.getNebulaPaint();
        derivedPaint.setShader(new Shader(new NebulaPlatformShader.TransformedShader(
            ComposeGraphicsConversions.asNebulaShader(shader),
            ComposeGraphicsReflectBridge.Matrix_constructor_impl(Arrays.copyOf(matrix, matrix.length)),
            null
        )));
        return derivedPaint;
    }

    public static Unit drawRasterizedTextureQuad(
        NebulaComposeCanvas canvas,
        ObjectRef<TextureAtlasAllocator.GpuTextureHolderHolder> textureHolderRef,
        float left,
        float top,
        int width,
        int height,
        NebulaPaint paint
    ) {
        canvas.drawTransientMask(
            textureHolderRef.element,
            left,
            top,
            left + (float) width,
            top + (float) height,
            paint
        );
        return Unit.INSTANCE;
    }

    private static float computeMaxMatrixScale(float[] matrix) {
        float scaleX = (float) Math.hypot((double) matrix[MATRIX_SCALE_X], (double) matrix[MATRIX_SKEW_Y]);
        float scaleY = (float) Math.hypot((double) matrix[MATRIX_SKEW_X], (double) matrix[MATRIX_SCALE_Y]);
        return Math.max(scaleX, scaleY);
    }

    private static void transformCurvePoints(float[] matrix, RasterKey rasterKey, float[] interleavedPoints, int pointCount) {
        for (int i = 0; i < pointCount; i++) {
            float x = interleavedPoints[i * 2];
            float y = interleavedPoints[i * 2 + 1];
            float w = matrix[MATRIX_PERSPECTIVE_X] * x + matrix[MATRIX_PERSPECTIVE_Y] * y + matrix[MATRIX_PERSPECTIVE_W];
            interleavedPoints[i * 2] = (matrix[MATRIX_SCALE_X] * x + matrix[MATRIX_SKEW_X] * y + rasterKey.fractionX()) / w;
            interleavedPoints[i * 2 + 1] = (matrix[MATRIX_SKEW_Y] * x + matrix[MATRIX_SCALE_Y] * y + rasterKey.fractionY()) / w;
        }
    }

    private float floorTranslationComponent(float[] matrix, int index) {
        return this.hasPerspectiveTransform(matrix) ? 0.0F : (float) Math.floor((double) matrix[index]);
    }

    private RasterKey buildRasterKey(
        NebulaPath path,
        float[] matrix,
        float baseX,
        float baseY,
        StrokeSpec strokeSpec,
        float blurRadius,
        float[] clipBounds,
        float strokePadding
    ) {
        boolean perspective = this.hasPerspectiveTransform(matrix);
        float fractionX = perspective
            ? matrix[MATRIX_TRANSLATE_X]
            : (float) Math.floor((double) ((matrix[MATRIX_TRANSLATE_X] - baseX) * SUBPIXEL_SNAP_STEPS)) / SUBPIXEL_SNAP_STEPS;
        float fractionY = perspective
            ? matrix[MATRIX_TRANSLATE_Y]
            : (float) Math.floor((double) ((matrix[MATRIX_TRANSLATE_Y] - baseY) * SUBPIXEL_SNAP_STEPS)) / SUBPIXEL_SNAP_STEPS;

        float totalPad = (float) Math.ceil((double) (BLUR_SIGMA_PAD_MULTIPLIER * blurRadius)) + strokePadding + RASTER_BOUNDS_PAD;
        boolean requiresClip = exceedsUnclippedThreshold(path.getBounds(), matrix, fractionX, fractionY, totalPad);

        int blurPadPx = (int) ((float) Math.ceil((double) (BLUR_SIGMA_PAD_MULTIPLIER * blurRadius)));
        int clipLeft = requiresClip ? (int) ((float) Math.floor((double) (clipBounds[0] - baseX))) - blurPadPx : 0;
        int clipTop = requiresClip ? (int) ((float) Math.floor((double) (clipBounds[1] - baseY))) - blurPadPx : 0;
        int clipRight = requiresClip ? (int) ((float) Math.ceil((double) (clipBounds[2] - baseX))) + blurPadPx : 0;
        int clipBottom = requiresClip ? (int) ((float) Math.ceil((double) (clipBounds[3] - baseY))) + blurPadPx : 0;

        int evenOddType = ComposeGraphicsReflectBridge.PathFillType$Companion_getEvenOdd_Rg_k1Os(PathFillType.Companion);
        boolean evenOdd = strokeSpec == null
            && ComposeGraphicsReflectBridge.PathFillType_equals_impl0(path.getFillType_Rg_k1Os(), evenOddType);

        return new RasterKey(
            path.getComponent(),
            matrix[MATRIX_SCALE_X],
            matrix[MATRIX_SKEW_Y],
            matrix[MATRIX_SKEW_X],
            matrix[MATRIX_SCALE_Y],
            matrix[MATRIX_PERSPECTIVE_X],
            matrix[MATRIX_PERSPECTIVE_Y],
            matrix[MATRIX_PERSPECTIVE_W],
            fractionX,
            fractionY,
            strokeSpec,
            evenOdd,
            blurRadius,
            clipLeft,
            clipTop,
            clipRight,
            clipBottom
        );
    }

    private static boolean exceedsUnclippedThreshold(
        Rect bounds,
        float[] matrix,
        float fractionX,
        float fractionY,
        float totalPad
    ) {
        float[] cornerX = new float[BOUNDING_BOX_CORNERS];
        float[] cornerY = new float[BOUNDING_BOX_CORNERS];
        for (int i = 0; i < BOUNDING_BOX_CORNERS; i++) {
            float bx = i % 2 == 0 ? bounds.getLeft() : bounds.getRight();
            float by = i < 2 ? bounds.getTop() : bounds.getBottom();
            float w = matrix[MATRIX_PERSPECTIVE_X] * bx + matrix[MATRIX_PERSPECTIVE_Y] * by + matrix[MATRIX_PERSPECTIVE_W];
            cornerX[i] = (matrix[MATRIX_SCALE_X] * bx + matrix[MATRIX_SKEW_X] * by + fractionX) / w;
            cornerY[i] = (matrix[MATRIX_SKEW_Y] * bx + matrix[MATRIX_SCALE_Y] * by + fractionY) / w;
        }
        float spanX = ArraysKt.maxOrThrow(cornerX) - ArraysKt.minOrThrow(cornerX) + 2.0F * totalPad;
        float spanY = ArraysKt.maxOrThrow(cornerY) - ArraysKt.minOrThrow(cornerY) + 2.0F * totalPad;
        return spanX > LARGE_PATH_CLIP_THRESHOLD || spanY > LARGE_PATH_CLIP_THRESHOLD;
    }

    private RasterBitmap rasterizeToAlphaBitmap(RasterKey rasterKey, NebulaPath path, float[] matrix) {
        List<PolygonContour> contours = this.buildTransformedContours(rasterKey, path, matrix);
        if (contours.isEmpty()) {
            return null;
        }
        int[] bounds = computeRasterPixelBounds(contours, rasterKey);
        if (bounds == null) {
            return null;
        }
        int originX = bounds[0];
        int originY = bounds[1];
        int width = bounds[2];
        int height = bounds[3];
        if (width > MAX_RASTER_DIMENSION || height > MAX_RASTER_DIMENSION) {
            return null;
        }

        byte[] alphaBytes = ScanlineRasterizer.INSTANCE.resolveFlagByte(
            contours,
            width,
            height,
            (float) originX,
            (float) originY,
            rasterKey.evenOdd()
        );
        if (rasterKey.blurRadius() > 0.0F) {
            BoxBlurFilter.INSTANCE.blurInPlace(alphaBytes, width, height, rasterKey.blurRadius());
        }
        return new RasterBitmap(alphaBytes, originX, originY, width, height);
    }

    private List<PolygonContour> buildTransformedContours(RasterKey rasterKey, NebulaPath path, float[] matrix) {
        StrokeSpec stroke = rasterKey.stroke();
        if (stroke == null) {
            return PathFlattener.INSTANCE.flatten(
                path,
                FLATTEN_TOLERANCE,
                segment -> transformCubicSegment(matrix, rasterKey, (float[]) segment)
            );
        }

        float scale = RangesKt.coerceAtLeast(computeMaxMatrixScale(matrix), MIN_MATRIX_SCALE);
        if (stroke.width() <= 0.0F) {
            List<PolygonContour> hairline = PathFlattener.INSTANCE.flatten(
                path,
                FLATTEN_TOLERANCE,
                segment -> transformQuadSegment(matrix, rasterKey, (float[]) segment)
            );
            return PathStrokeTessellator.INSTANCE.tessellateStroke(
                hairline,
                HAIRLINE_STROKE_WIDTH,
                stroke.cap(),
                stroke.join(),
                stroke.miter(),
                FLATTEN_TOLERANCE
            );
        }

        float localTolerance = FLATTEN_TOLERANCE / scale;
        List<PolygonContour> localContours = PathFlattener.flattenWithDefaults(
            PathFlattener.INSTANCE,
            path,
            localTolerance,
            null,
            4,
            null
        );
        List<PolygonContour> strokedContours = PathStrokeTessellator.INSTANCE.tessellateStroke(
            localContours,
            stroke.width(),
            stroke.cap(),
            stroke.join(),
            stroke.miter(),
            localTolerance
        );
        return transformStrokedContours(strokedContours, matrix, rasterKey);
    }

    private static List<PolygonContour> transformStrokedContours(
        List<PolygonContour> strokedContours,
        float[] matrix,
        RasterKey rasterKey
    ) {
        List<PolygonContour> transformed = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(strokedContours, 10));
        for (PolygonContour contour : strokedContours) {
            int count = contour.getCount();
            float[] srcX = contour.getFactorArray();
            float[] srcY = contour.getPrimaryFactorArray();
            float[] interleaved = new float[count * 2];
            for (int i = 0; i < count; i++) {
                interleaved[i * 2] = srcX[i];
                interleaved[i * 2 + 1] = srcY[i];
            }
            transformCurvePoints(matrix, rasterKey, interleaved, count);
            float[] dstX = new float[count];
            float[] dstY = new float[count];
            for (int i = 0; i < count; i++) {
                dstX[i] = interleaved[i * 2];
                dstY[i] = interleaved[i * 2 + 1];
            }
            transformed.add(new PolygonContour(dstX, dstY, count, true));
        }
        return transformed;
    }

    private static int[] computeRasterPixelBounds(List<PolygonContour> contours, RasterKey rasterKey) {
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        for (PolygonContour contour : contours) {
            float[] xs = contour.getFactorArray();
            float[] ys = contour.getPrimaryFactorArray();
            int count = contour.getCount();
            for (int i = 0; i < count; i++) {
                minX = Math.min(minX, xs[i]);
                maxX = Math.max(maxX, xs[i]);
                minY = Math.min(minY, ys[i]);
                maxY = Math.max(maxY, ys[i]);
            }
        }

        float blurPad = (float) Math.ceil((double) (BLUR_SIGMA_PAD_MULTIPLIER * rasterKey.blurRadius()));
        minX -= blurPad;
        minY -= blurPad;
        maxX += blurPad;
        maxY += blurPad;

        if (rasterKey.hasValidClip()) {
            minX = Math.max(minX, (float) rasterKey.clipLeft());
            minY = Math.max(minY, (float) rasterKey.clipTop());
            maxX = Math.min(maxX, (float) rasterKey.clipRight());
            maxY = Math.min(maxY, (float) rasterKey.clipBottom());
            if (maxX <= minX || maxY <= minY) {
                return null;
            }
        }

        int originX = (int) ((float) Math.floor((double) minX));
        int originY = (int) ((float) Math.floor((double) minY));
        int width = RangesKt.coerceAtLeast((int) ((float) Math.ceil((double) maxX)) - originX, 1);
        int height = RangesKt.coerceAtLeast((int) ((float) Math.ceil((double) maxY)) - originY, 1);
        return new int[] {originX, originY, width, height};
    }

    public static Unit transformCubicSegment(float[] matrix, RasterKey rasterKey, float[] segmentPoints) {
        transformCurvePoints(matrix, rasterKey, segmentPoints, SEGMENT_POINT_COUNT);
        return Unit.INSTANCE;
    }

    public static Unit transformQuadSegment(float[] matrix, RasterKey rasterKey, float[] segmentPoints) {
        transformCurvePoints(matrix, rasterKey, segmentPoints, SEGMENT_POINT_COUNT);
        return Unit.INSTANCE;
    }

    private boolean hasPerspectiveTransform(float[] matrix) {
        return matrix[MATRIX_PERSPECTIVE_X] != 0.0F
            || matrix[MATRIX_PERSPECTIVE_Y] != 0.0F
            || matrix[MATRIX_PERSPECTIVE_W] != 1.0F;
    }

    public AtlasTileUpload rasterizeClipMask(
        NebulaPath path,
        float[] matrix,
        ComposeClipMask clipBounds,
        boolean inverted
    ) {
        if (path.isEmpty()) {
            return null;
        }
        this.evictStaleCaches();
        float baseX = this.floorTranslationComponent(matrix, MATRIX_TRANSLATE_X);
        float baseY = this.floorTranslationComponent(matrix, MATRIX_TRANSLATE_Y);
        float[] rawClip = new float[] {
            clipBounds.getFactor(),
            clipBounds.getPrimaryFactor(),
            clipBounds.getSecondaryFactor(),
            clipBounds.getAlternateFactor()
        };

        RasterKey rasterKey = this.buildRasterKey(path, matrix, baseX, baseY, null, 0.0F, rawClip, 0.0F);
        AlphaBitmapEntry cachedEntry = combinedMaskCache.get(rasterKey);
        RasterBitmap bitmap;
        boolean reusedAcrossFrames = false;
        if (cachedEntry != null) {
            cachedEntry.setLastUsedFrame(lastCleanupFrame);
            bitmap = cachedEntry.getBitmap();
            reusedAcrossFrames = cachedEntry.getCreatedFrame() < lastCleanupFrame;
        } else {
            bitmap = this.rasterizeToAlphaBitmap(rasterKey, path, matrix);
            if (bitmap == null) {
                return null;
            }
            combinedMaskCache.put(rasterKey, new AlphaBitmapEntry(bitmap, lastCleanupFrame, lastCleanupFrame));
        }

        return new AtlasTileUpload(
            rasterKey,
            bitmap.pixels(),
            (int) baseX + bitmap.originX(),
            (int) baseY + bitmap.originY(),
            bitmap.width(),
            bitmap.height(),
            inverted,
            reusedAcrossFrames
        );
    }
}
