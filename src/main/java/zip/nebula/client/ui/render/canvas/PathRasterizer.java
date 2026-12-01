package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.PathFillType;
import androidx.compose.ui.graphics.Shader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.image.BoxBlurFilter;
import zip.nebula.client.ui.image.TextureAtlasAllocator;
import zip.nebula.client.ui.shader.NebulaPlatformShader;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.world.AtlasTileUpload;
import zip.nebula.client.ui.render.world.ComposeGraphicsConversions;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.render.world.PolygonContour;
import zip.nebula.client.ui.render.world.ScanlineRasterizer;
public final class PathRasterizer {

    public static final PathRasterizer INSTANCE = new PathRasterizer();

    public static final HashMap rasterBitmapCache = new HashMap();

    public static ArrayList activeEdgeBuffer = new ArrayList();

    public static ArrayList contourScratchBuffer = new ArrayList();

    public static long lastCleanupFrame = -1L;

    public static final HashMap combinedMaskCache = new HashMap();

    public final AtlasTileUpload combineClipMasks(AtlasTileUpload atlasTileUpload, AtlasTileUpload atlasTileUpload2, ComposeClipMask composeClipMask) {
        int idx = (int) ((float) Math.floor((double) composeClipMask.getFactor()));
        int index = (int) ((float) Math.floor((double) composeClipMask.getPrimaryFactor()));
        int index2 = (int) ((float) Math.ceil((double) composeClipMask.getSecondaryFactor()));
        int index3 = (int) ((float) Math.ceil((double) composeClipMask.getAlternateFactor()));
        AtlasTileUpload[] atlasTileUploads = new AtlasTileUpload[] { atlasTileUpload, atlasTileUpload2 };
        AtlasTileUpload[] atlasTileUploads2 = atlasTileUploads;
        int index4 = 0;
        for (int i = atlasTileUploads.length; index4 < i; index4++) {
            AtlasTileUpload atlasTileUpload3 = atlasTileUploads2[index4];
            if (!atlasTileUpload3.isEnabled()) {
                idx = Math.max(idx, atlasTileUpload3.getCountAlt());
                index = Math.max(index, atlasTileUpload3.getPrimaryCount());
                index2 = Math.min(index2, atlasTileUpload3.getCount());
                index3 = Math.min(index3, atlasTileUpload3.getCountPrimary());
            }
        }
        if (index2 > idx && index3 > index) {
            int index5 = Math.min(index2 - idx, 2048);
            int index6 = Math.min(index3 - index, 2048);
            PathRasterizer.CombinedKey combinedKey = new PathRasterizer.CombinedKey(atlasTileUpload.getPayload(), atlasTileUpload.isEnabled(), atlasTileUpload2.getPayload(), atlasTileUpload2.isEnabled(), atlasTileUpload2.getCountAlt() - atlasTileUpload.getCountAlt(), atlasTileUpload2.getPrimaryCount() - atlasTileUpload.getPrimaryCount(), idx - atlasTileUpload.getCountAlt(), index - atlasTileUpload.getPrimaryCount(), index5, index6);
            PathRasterizer.AlphaBitmapEntry alphaBitmapEntry = (PathRasterizer.AlphaBitmapEntry) combinedMaskCache.get(combinedKey);
            byte[] byteVals;
            if (alphaBitmapEntry != null) {
                alphaBitmapEntry.setLastUsedFrame(lastCleanupFrame);
                byteVals = alphaBitmapEntry.getBitmap().getPixels();
            } else {
                int index7 = 0;
                int index8 = index5 * index6;
                byte[] byteVals2;
                for (byteVals2 = new byte[index8]; index7 < index8; index7++) {
                    int index9 = idx + index7 % index5;
                    int index10 = index + index7 / index5;
                    byteVals2[index7] = (byte) ((atlasTileUpload.resolveCount(index9, index10) * atlasTileUpload2.resolveCount(index9, index10) + 127) / 255);
                }
                combinedMaskCache.put(combinedKey, new PathRasterizer.AlphaBitmapEntry(new PathRasterizer.RasterBitmap(byteVals2, 0, 0, index5, index6), lastCleanupFrame, lastCleanupFrame));
                byteVals = byteVals2;
            }
            byte[] byteVals3 = byteVals;
            return new AtlasTileUpload(combinedKey, byteVals3, idx, index, index5, index6, false, alphaBitmapEntry != null && alphaBitmapEntry.getByteSize() < lastCleanupFrame);
        } else {
            return null;
        }
    }

    public final ByteBuffer expandAlphaToRgbaBuffer(byte[] byteVals) {
        ByteBuffer byteBuffer = MemoryUtil.memAlloc(byteVals.length * 4);
        int idx = 0;
        for (int i = byteVals.length; idx < i; idx++) {
            byte sizeDp = byteVals[idx];
            byteBuffer.put(sizeDp).put(sizeDp).put(sizeDp).put(sizeDp);
        }
        byteBuffer.flip();
        return byteBuffer;
    }

    public static final boolean isCombinedMaskStale(long longVal, Entry entry) {
        return longVal - ((PathRasterizer.RasterMaskEntry) entry.getValue()).getLastUsedFrame() > 600L;
    }

    public static final boolean testCombinedMaskEviction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final Unit drawRasterizedTextureQuad(NebulaComposeCanvas nebulaComposeCanvas, ObjectRef objectRef, float floatVal, float floatVal2, int idx, int index, NebulaPaint nebulaPaint) {
        nebulaComposeCanvas.drawTransientMask((TextureAtlasAllocator.GpuTextureHolderHolder) objectRef.element, floatVal, floatVal2, floatVal + (float) idx, floatVal2 + (float) index, nebulaPaint);
        return Unit.INSTANCE;
    }

    public static final boolean isBitmapEntryStale(long longVal, Entry entry) {
        return longVal - ((PathRasterizer.AlphaBitmapEntry) entry.getValue()).getLastUsedFrame() > 600L;
    }

    private void evictStaleCaches() {
        long timestamp = ComposeGpuResources.INSTANCE.getTimestamp();
        if (timestamp != lastCleanupFrame) {
            lastCleanupFrame = timestamp;
            for (PathRasterizer.RasterKey rasterKey : ((Iterable<PathRasterizer.RasterKey>)(activeEdgeBuffer))) {
                PathRasterizer.RasterMaskEntry rasterMaskEntry = (PathRasterizer.RasterMaskEntry) rasterBitmapCache.get(rasterKey);
                if ((rasterMaskEntry != null ? rasterMaskEntry.getAlphaBytes() : null) != null) {
                    rasterBitmapCache.remove(rasterKey);
                }
            }
            activeEdgeBuffer = contourScratchBuffer;
            contourScratchBuffer = new ArrayList();
            final kotlin.jvm.functions.Function1 captured1 = entry -> PathRasterizer.isBitmapBudgetExceeded(timestamp, (java.util.Map.Entry) entry);
            combinedMaskCache.entrySet().removeIf(((java.util.function.Predicate) arg -> PathRasterizer.testBitmapEviction(captured1, arg)));
            if (timestamp % (long) 120 == 0L) {
                final kotlin.jvm.functions.Function1 captured2 = entry -> PathRasterizer.isCombinedMaskStale(timestamp, (java.util.Map.Entry) entry);
                rasterBitmapCache.entrySet().removeIf(((java.util.function.Predicate) arg -> PathRasterizer.testBudgetEviction(captured2, arg)));
                final kotlin.jvm.functions.Function1 captured3 = entry -> PathRasterizer.isBitmapEntryStale(timestamp, (java.util.Map.Entry) entry);
                combinedMaskCache.entrySet().removeIf(((java.util.function.Predicate) arg -> PathRasterizer.testCombinedMaskEviction(captured3, arg)));
            }
        }
    }

    public final void drawRasterizedPath(NebulaComposeCanvas nebulaComposeCanvas, NebulaPath nebulaPath, NebulaPaint nebulaPaint) {
        NebulaPaint nebulaPaint2 = null;
        if (!nebulaPath.isEmpty()) {
            this.evictStaleCaches();
            float[] floatVals = nebulaComposeCanvas.copyTransformMatrix();
            float amount = this.floorTranslationComponent(floatVals, 12);
            float amount2 = this.floorTranslationComponent(floatVals, 13);
            PathRasterizer.StrokeSpec strokeSpec = ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)) ? new PathRasterizer.StrokeSpec(nebulaPaint.getStrokeWidth(), nebulaPaint.getStrokeCap_KaPHkGw(), nebulaPaint.getStrokeJoin_LxFBmk8(), nebulaPaint.getStrokeMiterLimit(), null) : null;
            float amount3 = Math.max((float) Math.hypot((double) floatVals[0], (double) floatVals[1]), (float) Math.hypot((double) floatVals[4], (double) floatVals[5]));
            NebulaBlurFilter strokeStyle = nebulaPaint.getStrokeStyle();
            float amount4 = (strokeStyle != null ? strokeStyle.getRadius() : 0.0F) * amount3;
            float[] clipBounds = nebulaComposeCanvas.getClipBounds();
            float amount5 = strokeSpec != null ? Math.max(strokeSpec.getWidth() * amount3, 1.0F) * Math.max(strokeSpec.getMiter(), 1.0F) : 0.0F;
            PathRasterizer.RasterKey rasterKey = this.buildRasterKey(nebulaPath, floatVals, amount, amount2, strokeSpec, amount4, clipBounds, amount5);
            TextureAtlasAllocator transientItem = ComposeGpuResources.INSTANCE.getTransientItem();
            PathRasterizer.RasterMaskEntry rasterMaskEntry = (PathRasterizer.RasterMaskEntry) rasterBitmapCache.get(rasterKey);
            ObjectRef objectRef = new ObjectRef();
            objectRef.element = transientItem.computeGpuTextureHolderHolder(rasterKey);
            if (rasterMaskEntry != null && objectRef.element == null) {
                byte[] alphaBytes = rasterMaskEntry.getAlphaBytes();
                if (alphaBytes != null) {
                    objectRef.element = transientItem.computeGpuTextureHolderHolderPrimary(rasterKey, rasterMaskEntry.getWidth(), rasterMaskEntry.getHeight(), this.expandAlphaToRgbaBuffer(alphaBytes));
                    rasterMaskEntry.setAlphaBytes(null);
                } else {
                    rasterBitmapCache.remove(rasterKey);
                    rasterMaskEntry = null;
                }
            }
            float amount6 = 0.0F;
            float amount7 = 0.0F;
            int idx = 0;
            int index = 0;
            if (rasterMaskEntry != null && objectRef.element != null) {
                rasterMaskEntry.setLastUsedFrame(lastCleanupFrame);
                amount6 = amount + (float) rasterMaskEntry.getLeft();
                amount7 = amount2 + (float) rasterMaskEntry.getTop();
                idx = rasterMaskEntry.getWidth();
                index = rasterMaskEntry.getHeight();
            } else {
                PathRasterizer.RasterBitmap rasterBitmap = this.rasterizeToAlphaBitmap(rasterKey, nebulaPath, floatVals);
                if (rasterBitmap == null) {
                    return;
                }
                PathRasterizer.RasterBitmap rasterBitmap2 = rasterBitmap;
                objectRef.element = transientItem.computeGpuTextureHolderHolder(rasterKey, rasterBitmap2.getWidth(), rasterBitmap2.getHeight(), this.expandAlphaToRgbaBuffer(rasterBitmap2.getPixels()));
                rasterBitmapCache.put(rasterKey, new PathRasterizer.RasterMaskEntry(rasterBitmap2.getOriginX(), rasterBitmap2.getOriginY(), rasterBitmap2.getWidth(), rasterBitmap2.getHeight(), rasterBitmap2.getPixels(), lastCleanupFrame));
                contourScratchBuffer.add(rasterKey);
                amount6 = amount + (float) rasterBitmap2.getOriginX();
                amount7 = amount2 + (float) rasterBitmap2.getOriginY();
                idx = rasterBitmap2.getWidth();
                index = rasterBitmap2.getHeight();
            }
            label44: {
                Shader shader = nebulaPaint.getShader();
                if (shader != null) {
                    Shader shader2 = shader;
                    NebulaPaint nebulaPaint3 = nebulaPaint.getNebulaPaint();
                    nebulaPaint3.setShader(new Shader(new NebulaPlatformShader.TransformedShader(ComposeGraphicsConversions.asNebulaShader(shader2), ComposeGraphicsReflectBridge.Matrix_constructor_impl(Arrays.copyOf(floatVals, floatVals.length)), null)));
                    nebulaPaint2 = nebulaPaint3;
                    if (nebulaPaint3 != null) {
                        break label44;
                    }
                }
                nebulaPaint2 = nebulaPaint;
            }
            NebulaPaint nebulaPaint4 = nebulaPaint2;
            final float captured4 = amount6;
            final float captured5 = amount7;
            final int captured6 = idx;
            final int captured7 = index;
            nebulaComposeCanvas.withIdentityMatrix(((kotlin.jvm.functions.Function0) () -> PathRasterizer.drawRasterizedTextureQuad(nebulaComposeCanvas, objectRef, captured4, captured5, captured6, captured7, nebulaPaint4)));
        }
    }

    public static final boolean testBitmapEviction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private static final void transformCurvePoints(float[] floatVals, PathRasterizer.RasterKey rasterKey, float[] floatVals2, int idx) {
        for (int i = 0; i < idx; i++) {
            float amount = floatVals2[i * 2];
            float amount2 = floatVals2[i * 2 + 1];
            float amount3 = floatVals[3] * amount + floatVals[7] * amount2 + floatVals[15];
            floatVals2[i * 2] = (floatVals[0] * amount + floatVals[4] * amount2 + rasterKey.getFractionX()) / amount3;
            floatVals2[i * 2 + 1] = (floatVals[1] * amount + floatVals[5] * amount2 + rasterKey.getFractionY()) / amount3;
        }
    }

    private float floorTranslationComponent(float[] floatVals, int idx) {
        return this.hasPerspectiveTransform(floatVals) ? 0.0F : (float) Math.floor((double) floatVals[idx]);
    }

    private PathRasterizer.RasterKey buildRasterKey(NebulaPath nebulaPath, float[] floatVals, float floatVal, float floatVal2, PathRasterizer.StrokeSpec strokeSpec, float floatVal3, float[] floatVals2, float floatVal4) {
        boolean hasPerspectiveTransform = this.hasPerspectiveTransform(floatVals);
        float amount = hasPerspectiveTransform ? floatVals[12] : (float) Math.floor((double) ((floatVals[12] - floatVal) * 8.0F)) / 8.0F;
        float amount2 = hasPerspectiveTransform ? floatVals[13] : (float) Math.floor((double) ((floatVals[13] - floatVal2) * 8.0F)) / 8.0F;
        float amount3 = (float) Math.ceil((double) (3.0F * floatVal3)) + floatVal4 + 1.0F;
        Rect bounds = nebulaPath.getBounds();
        float[] floatVals3 = new float[4];
        float[] floatVals4 = new float[4];
        for (int i = 0; i < 4; i++) {
            float amount4 = i % 2 == 0 ? bounds.getLeft() : bounds.getRight();
            float amount5 = i < 2 ? bounds.getTop() : bounds.getBottom();
            float amount6 = floatVals[3] * amount4 + floatVals[7] * amount5 + floatVals[15];
            floatVals3[i] = (floatVals[0] * amount4 + floatVals[4] * amount5 + amount) / amount6;
            floatVals4[i] = (floatVals[1] * amount4 + floatVals[5] * amount5 + amount2) / amount6;
        }
        boolean flag = ArraysKt.maxOrThrow(floatVals3) - ArraysKt.minOrThrow(floatVals3) + 2.0F * amount3 > 1024.0F || ArraysKt.maxOrThrow(floatVals4) - ArraysKt.minOrThrow(floatVals4) + 2.0F * amount3 > 1024.0F;
        int idx = (int) ((float) Math.ceil((double) (3.0F * floatVal3)));
        return new PathRasterizer.RasterKey(nebulaPath.getComponent(), floatVals[0], floatVals[1], floatVals[4], floatVals[5], floatVals[3], floatVals[7], floatVals[15], amount, amount2, strokeSpec, ComposeGraphicsReflectBridge.PathFillType_equals_impl0(nebulaPath.getFillType_Rg_k1Os(), ComposeGraphicsReflectBridge.PathFillType$Companion_getEvenOdd_Rg_k1Os(PathFillType.Companion)) && strokeSpec == null, floatVal3, flag ? (int) ((float) Math.floor((double) (floatVals2[0] - floatVal))) - idx : 0, flag ? (int) ((float) Math.floor((double) (floatVals2[1] - floatVal2))) - idx : 0, flag ? (int) ((float) Math.ceil((double) (floatVals2[2] - floatVal))) + idx : 0, flag ? (int) ((float) Math.ceil((double) (floatVals2[3] - floatVal2))) + idx : 0);
    }

    private PathRasterizer.RasterBitmap rasterizeToAlphaBitmap(PathRasterizer.RasterKey rasterKey, NebulaPath nebulaPath, float[] floatVals) {
        PathRasterizer.StrokeSpec stroke = rasterKey.getStroke();
        List list;
        if (stroke != null) {
            float amount = RangesKt.coerceAtLeast(Math.max((float) Math.hypot((double) floatVals[0], (double) floatVals[1]), (float) Math.hypot((double) floatVals[4], (double) floatVals[5])), 0.001F);
            if (stroke.getWidth() <= 0.0F) {
                List list2 = PathFlattener.INSTANCE.flatten(nebulaPath, 0.2F, ((kotlin.jvm.functions.Function1) arg -> PathRasterizer.transformQuadSegment(floatVals, rasterKey, ((float[]) arg))));
                list = PathStrokeTessellator.INSTANCE.tessellateStroke(list2, 1.0F, stroke.getCap(), stroke.getJoin(), stroke.getMiter(), 0.2F);
            } else {
                List list3 = PathFlattener.flattenWithDefaults(PathFlattener.INSTANCE, nebulaPath, 0.2F / amount, null, 4, null);
                Iterable iterable = PathStrokeTessellator.INSTANCE.tessellateStroke(list3, stroke.getWidth(), stroke.getCap(), stroke.getJoin(), stroke.getMiter(), 0.2F / amount);
                Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    PolygonContour polygonContour = (PolygonContour) item;
                    int idx = 0;
                    int index = polygonContour.getCount() * 2;
                    float[] floatVals2;
                    for (floatVals2 = new float[index]; idx < index; idx++) {
                        floatVals2[idx] = idx % 2 == 0 ? polygonContour.getFactorArray()[idx / 2] : polygonContour.getPrimaryFactorArray()[idx / 2];
                    }
                    float[] floatVals3 = floatVals2;
                    transformCurvePoints(floatVals, rasterKey, floatVals2, polygonContour.getCount());
                    idx = 0;
                    index = polygonContour.getCount();
                    for (floatVals2 = new float[index]; idx < index; idx++) {
                        floatVals2[idx] = floatVals3[idx * 2];
                    }
                    idx = 0;
                    index = polygonContour.getCount();
                    for (floatVals2 = new float[index]; idx < index; idx++) {
                        floatVals2[idx] = floatVals3[idx * 2 + 1];
                    }
                    int count = polygonContour.getCount();
                    boolean flag = true;
                    int index2 = count;
                    list4.add(new PolygonContour(floatVals2, floatVals2, index2, flag));
                }
                list = (List) list4;
            }
        } else {
            list = PathFlattener.INSTANCE.flatten(nebulaPath, 0.2F, ((kotlin.jvm.functions.Function1) arg -> PathRasterizer.transformCubicSegment(floatVals, rasterKey, ((float[]) arg))));
        }
        List list5 = list;
        if (list5.isEmpty()) {
            return null;
        } else {
            float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;
            float POSITIVE_INFINITY2 = Float.POSITIVE_INFINITY;
            float NEGATIVE_INFINITY = Float.NEGATIVE_INFINITY;
            float NEGATIVE_INFINITY2 = Float.NEGATIVE_INFINITY;
            for (PolygonContour polygonContour2 : ((Iterable<PolygonContour>)(list5))) {
                int index3 = 0;
                for (int i = polygonContour2.getCount(); index3 < i; index3++) {
                    POSITIVE_INFINITY = Math.min(POSITIVE_INFINITY, polygonContour2.getFactorArray()[index3]);
                    NEGATIVE_INFINITY = Math.max(NEGATIVE_INFINITY, polygonContour2.getFactorArray()[index3]);
                    POSITIVE_INFINITY2 = Math.min(POSITIVE_INFINITY2, polygonContour2.getPrimaryFactorArray()[index3]);
                    NEGATIVE_INFINITY2 = Math.max(NEGATIVE_INFINITY2, polygonContour2.getPrimaryFactorArray()[index3]);
                }
            }
            float amount2 = (float) Math.ceil((double) (3.0F * rasterKey.getBlurRadius()));
            POSITIVE_INFINITY -= amount2;
            POSITIVE_INFINITY2 -= amount2;
            NEGATIVE_INFINITY += amount2;
            NEGATIVE_INFINITY2 += amount2;
            if (rasterKey.hasValidClip()) {
                POSITIVE_INFINITY = Math.max(POSITIVE_INFINITY, (float) rasterKey.getClipLeft());
                POSITIVE_INFINITY2 = Math.max(POSITIVE_INFINITY2, (float) rasterKey.getClipTop());
                NEGATIVE_INFINITY = Math.min(NEGATIVE_INFINITY, (float) rasterKey.getClipRight());
                NEGATIVE_INFINITY2 = Math.min(NEGATIVE_INFINITY2, (float) rasterKey.getClipBottom());
                if (NEGATIVE_INFINITY <= POSITIVE_INFINITY || NEGATIVE_INFINITY2 <= POSITIVE_INFINITY2) {
                    return null;
                }
            }
            int index4 = (int) ((float) Math.floor((double) POSITIVE_INFINITY));
            int index5 = (int) ((float) Math.floor((double) POSITIVE_INFINITY2));
            int index6 = RangesKt.coerceAtLeast((int) ((float) Math.ceil((double) NEGATIVE_INFINITY)) - index4, 1);
            int index7 = RangesKt.coerceAtLeast((int) ((float) Math.ceil((double) NEGATIVE_INFINITY2)) - index5, 1);
            if (index6 <= 2048 && index7 <= 2048) {
                byte[] byteVals = ScanlineRasterizer.INSTANCE.resolveFlagByte(list5, index6, index7, (float) index4, (float) index5, rasterKey.isEvenOdd());
                if (rasterKey.getBlurRadius() > 0.0F) {
                    BoxBlurFilter.INSTANCE.blurInPlace(byteVals, index6, index7, rasterKey.getBlurRadius());
                }
                return new PathRasterizer.RasterBitmap(byteVals, index4, index5, index6, index7);
            } else {
                return null;
            }
        }
    }

    public static final Unit transformCubicSegment(float[] floatVals, PathRasterizer.RasterKey rasterKey, float[] floatVals2) {
        transformCurvePoints(floatVals, rasterKey, floatVals2, 4);
        return Unit.INSTANCE;
    }

    private boolean hasPerspectiveTransform(float[] floatVals) {
        return floatVals[3] != 0.0F || floatVals[7] != 0.0F || floatVals[15] != 1.0F;
    }

    public static final boolean isBitmapBudgetExceeded(long longVal, Entry entry) {
        PathRasterizer.AlphaBitmapEntry value = (PathRasterizer.AlphaBitmapEntry) entry.getValue();
        return value.getLastUsedFrame() < longVal - 1L && value.getByteSize() == value.getLastUsedFrame();
    }

    public static final Unit transformQuadSegment(float[] floatVals, PathRasterizer.RasterKey rasterKey, float[] floatVals2) {
        transformCurvePoints(floatVals, rasterKey, floatVals2, 4);
        return Unit.INSTANCE;
    }

    public static final boolean testBudgetEviction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final AtlasTileUpload rasterizeClipMask(NebulaPath nebulaPath, float[] floatVals, ComposeClipMask composeClipMask, boolean flag) {
        if (nebulaPath.isEmpty()) {
            return null;
        } else {
            this.evictStaleCaches();
            float amount = this.floorTranslationComponent(floatVals, 12);
            float amount2 = this.floorTranslationComponent(floatVals, 13);
            float[] floatVals2 = new float[] { composeClipMask.getFactor(), composeClipMask.getPrimaryFactor(), composeClipMask.getSecondaryFactor(), composeClipMask.getAlternateFactor() };
            PathRasterizer.RasterKey rasterKey = this.buildRasterKey(nebulaPath, floatVals, amount, amount2, null, 0.0F, floatVals2, 0.0F);
            PathRasterizer.AlphaBitmapEntry alphaBitmapEntry = (PathRasterizer.AlphaBitmapEntry) combinedMaskCache.get(rasterKey);
            Object obj = null;
            boolean matched = false;
            if (alphaBitmapEntry != null) {
                alphaBitmapEntry.setLastUsedFrame(lastCleanupFrame);
                obj = alphaBitmapEntry.getBitmap();
                matched = alphaBitmapEntry.getByteSize() < lastCleanupFrame;
            } else {
                PathRasterizer.RasterBitmap rasterBitmap = this.rasterizeToAlphaBitmap(rasterKey, nebulaPath, floatVals);
                if (rasterBitmap == null) {
                    return null;
                }
                obj = rasterBitmap;
                combinedMaskCache.put(rasterKey, new PathRasterizer.AlphaBitmapEntry((PathRasterizer.RasterBitmap) obj, lastCleanupFrame, lastCleanupFrame));
            }
            return new AtlasTileUpload(rasterKey, ((PathRasterizer.RasterBitmap) obj).getPixels(), (int) amount + ((PathRasterizer.RasterBitmap) obj).getOriginX(), (int) amount2 + ((PathRasterizer.RasterBitmap) obj).getOriginY(), ((PathRasterizer.RasterBitmap) obj).getWidth(), ((PathRasterizer.RasterBitmap) obj).getHeight(), flag, matched);
        }
    }

    public static final class RasterMaskEntry {

        public final int left;

        public final int top;

        public final int width;

        public final int height;

        public byte[] alphaBytes;

        public long lastUsedFrame;

        public final void setAlphaBytes(byte[] alphaBytes2) {
            this.alphaBytes = alphaBytes2;
        }

        public final int getTop() {
            return this.top;
        }

        public final int getHeight() {
            return this.height;
        }

        public RasterMaskEntry(int left2, int top2, int width2, int height2, byte[] alphaBytes2, long lastUsedFrame2) {
            this.left = left2;
            this.top = top2;
            this.width = width2;
            this.height = height2;
            this.alphaBytes = alphaBytes2;
            this.lastUsedFrame = lastUsedFrame2;
        }

        public final byte[] getAlphaBytes() {
            return this.alphaBytes;
        }

        public final long getLastUsedFrame() {
            return this.lastUsedFrame;
        }

        public final int getLeft() {
            return this.left;
        }

        public final void setLastUsedFrame(long lastUsedFrame2) {
            this.lastUsedFrame = lastUsedFrame2;
        }

        public final int getWidth() {
            return this.width;
        }
    }

    public static final class StrokeSpec {

        public final float width;

        public final int cap;

        public final int join;

        public final float miter;

        public final float getWidth() {
            return this.width;
        }

        public final float getMiter() {
            return this.miter;
        }

        public final int getJoin() {
            return this.join;
        }

        public StrokeSpec(float width2, int cap2, int join2, float miter2) {
            this.width = width2;
            this.cap = cap2;
            this.join = join2;
            this.miter = miter2;
        }

        public StrokeSpec(float floatVal, int idx, int index, float floatVal2, DefaultConstructorMarker defaultMarker) {
            this(floatVal, idx, index, floatVal2);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof PathRasterizer.StrokeSpec)) {
                return false;
            } else {
                PathRasterizer.StrokeSpec strokeSpec = (PathRasterizer.StrokeSpec) other;
                if (Float.compare(this.width, strokeSpec.width) != 0) {
                    return false;
                } else if (!ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(this.cap, strokeSpec.cap)) {
                    return false;
                } else {
                    return (ComposeGraphicsReflectBridge.StrokeJoin_equals_impl0(this.join, strokeSpec.join)) && (Float.compare(this.miter, strokeSpec.miter) == 0);
                }
            }
        }

        @Override
        public String toString() {
            float width2 = this.width;
            String str = ComposeGraphicsReflectBridge.StrokeCap_toString_impl(this.cap);
            String text = ComposeGraphicsReflectBridge.StrokeJoin_toString_impl(this.join);
            float miter2 = this.miter;
            String text2 = text;
            String text3 = str;
            float amount = width2;
            return "StrokeSpec(width=" + amount + ", cap=" + text3 + ", join=" + text2 + ", miter=" + miter2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Float.hashCode(this.width);
            idx = idx * 31 + ComposeGraphicsReflectBridge.StrokeCap_hashCode_impl(this.cap);
            idx = idx * 31 + ComposeGraphicsReflectBridge.StrokeJoin_hashCode_impl(this.join);
            return idx * 31 + Float.hashCode(this.miter);
        }

        public final int getCap() {
            return this.cap;
        }
    }

    public static final class AlphaBitmapEntry {

        public final PathRasterizer.RasterBitmap bitmap;

        public final long byteSize;

        public long lastUsedFrame;

        public AlphaBitmapEntry(PathRasterizer.RasterBitmap bitmap2, long byteSize2, long lastUsedFrame2) {
            this.bitmap = bitmap2;
            this.byteSize = byteSize2;
            this.lastUsedFrame = lastUsedFrame2;
        }

        public final long getByteSize() {
            return this.byteSize;
        }

        public final long getLastUsedFrame() {
            return this.lastUsedFrame;
        }

        public final void setLastUsedFrame(long lastUsedFrame2) {
            this.lastUsedFrame = lastUsedFrame2;
        }

        public final PathRasterizer.RasterBitmap getBitmap() {
            return this.bitmap;
        }
    }

    public static final class CombinedKey {

        public final Object first;

        public final boolean firstInverted;

        public final Object second;

        public final boolean secondInverted;

        public final int dx;

        public final int dy;

        public final int left;

        public final int top;

        public final int width;

        public final int height;

        public CombinedKey(Object first2, boolean firstInverted2, Object second2, boolean secondInverted2, int dx2, int dy2, int left2, int top2, int width2, int height2) {
            this.first = first2;
            this.firstInverted = firstInverted2;
            this.second = second2;
            this.secondInverted = secondInverted2;
            this.dx = dx2;
            this.dy = dy2;
            this.left = left2;
            this.top = top2;
            this.width = width2;
            this.height = height2;
        }

        @Override
        public String toString() {
            int height2 = this.height;
            int width2 = this.width;
            int top2 = this.top;
            int left2 = this.left;
            int dy2 = this.dy;
            int dx2 = this.dx;
            boolean secondInverted2 = this.secondInverted;
            Object second2 = this.second;
            boolean firstInverted2 = this.firstInverted;
            Object first2 = this.first;
            return "CombinedKey(first=" + first2 + ", firstInverted=" + firstInverted2 + ", second=" + second2 + ", secondInverted=" + secondInverted2 + ", dx=" + dx2 + ", dy=" + dy2 + ", left=" + left2 + ", top=" + top2 + ", width=" + width2 + ", height=" + height2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.first.hashCode();
            idx = idx * 31 + Boolean.hashCode(this.firstInverted);
            idx = idx * 31 + this.second.hashCode();
            idx = idx * 31 + Boolean.hashCode(this.secondInverted);
            idx = idx * 31 + Integer.hashCode(this.dx);
            idx = idx * 31 + Integer.hashCode(this.dy);
            idx = idx * 31 + Integer.hashCode(this.left);
            idx = idx * 31 + Integer.hashCode(this.top);
            idx = idx * 31 + Integer.hashCode(this.width);
            return idx * 31 + Integer.hashCode(this.height);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof PathRasterizer.CombinedKey)) {
                return false;
            } else {
                PathRasterizer.CombinedKey combinedKey = (PathRasterizer.CombinedKey) other;
                if (!Objects.equals(this.first, combinedKey.first)) {
                    return false;
                } else if (this.firstInverted != combinedKey.firstInverted) {
                    return false;
                } else if (!Objects.equals(this.second, combinedKey.second)) {
                    return false;
                } else if (this.secondInverted != combinedKey.secondInverted) {
                    return false;
                } else if (this.dx != combinedKey.dx) {
                    return false;
                } else if (this.dy != combinedKey.dy) {
                    return false;
                } else if (this.left != combinedKey.left) {
                    return false;
                } else if (this.top != combinedKey.top) {
                    return false;
                } else {
                    return !(this.width != combinedKey.width) && (this.height == combinedKey.height);
                }
            }
        }
    }

    public static final class RasterKey {

        public final PathGeometryKey content;

        public final float scaleX;

        public final float skewY;

        public final float skewX;

        public final float scaleY;

        public final float perspectiveX;

        public final float perspectiveY;

        public final float perspectiveW;

        public final float fractionX;

        public final float fractionY;

        public final PathRasterizer.StrokeSpec stroke;

        public final boolean evenOdd;

        public final float blurRadius;

        public final int clipLeft;

        public final int clipTop;

        public final int clipRight;

        public final int clipBottom;

        public final float getBlurRadius() {
            return this.blurRadius;
        }

        public final PathRasterizer.StrokeSpec getStroke() {
            return this.stroke;
        }

        public final boolean hasValidClip() {
            return this.clipRight > this.clipLeft;
        }

        public final int getClipLeft() {
            return this.clipLeft;
        }

        public final int getClipTop() {
            return this.clipTop;
        }

        public final float getFractionX() {
            return this.fractionX;
        }

        public RasterKey(PathGeometryKey content2, float scaleX2, float skewY2, float skewX2, float scaleY2, float perspectiveX2, float perspectiveY2, float perspectiveW2, float fractionX2, float fractionY2, PathRasterizer.StrokeSpec stroke2, boolean evenOdd2, float blurRadius2, int clipLeft2, int clipTop2, int clipRight2, int clipBottom2) {
            this.content = content2;
            this.scaleX = scaleX2;
            this.skewY = skewY2;
            this.skewX = skewX2;
            this.scaleY = scaleY2;
            this.perspectiveX = perspectiveX2;
            this.perspectiveY = perspectiveY2;
            this.perspectiveW = perspectiveW2;
            this.fractionX = fractionX2;
            this.fractionY = fractionY2;
            this.stroke = stroke2;
            this.evenOdd = evenOdd2;
            this.blurRadius = blurRadius2;
            this.clipLeft = clipLeft2;
            this.clipTop = clipTop2;
            this.clipRight = clipRight2;
            this.clipBottom = clipBottom2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof PathRasterizer.RasterKey)) {
                return false;
            } else {
                PathRasterizer.RasterKey rasterKey = (PathRasterizer.RasterKey) other;
                if (!Objects.equals(this.content, rasterKey.content)) {
                    return false;
                } else if (Float.compare(this.scaleX, rasterKey.scaleX) != 0) {
                    return false;
                } else if (Float.compare(this.skewY, rasterKey.skewY) != 0) {
                    return false;
                } else if (Float.compare(this.skewX, rasterKey.skewX) != 0) {
                    return false;
                } else if (Float.compare(this.scaleY, rasterKey.scaleY) != 0) {
                    return false;
                } else if (Float.compare(this.perspectiveX, rasterKey.perspectiveX) != 0) {
                    return false;
                } else if (Float.compare(this.perspectiveY, rasterKey.perspectiveY) != 0) {
                    return false;
                } else if (Float.compare(this.perspectiveW, rasterKey.perspectiveW) != 0) {
                    return false;
                } else if (Float.compare(this.fractionX, rasterKey.fractionX) != 0) {
                    return false;
                } else if (Float.compare(this.fractionY, rasterKey.fractionY) != 0) {
                    return false;
                } else if (!Objects.equals(this.stroke, rasterKey.stroke)) {
                    return false;
                } else if (this.evenOdd != rasterKey.evenOdd) {
                    return false;
                } else if (Float.compare(this.blurRadius, rasterKey.blurRadius) != 0) {
                    return false;
                } else if (this.clipLeft != rasterKey.clipLeft) {
                    return false;
                } else if (this.clipTop != rasterKey.clipTop) {
                    return false;
                } else {
                    return !(this.clipRight != rasterKey.clipRight) && (this.clipBottom == rasterKey.clipBottom);
                }
            }
        }

        @Override
        public String toString() {
            int clipBottom2 = this.clipBottom;
            int clipRight2 = this.clipRight;
            int clipTop2 = this.clipTop;
            int clipLeft2 = this.clipLeft;
            float blurRadius2 = this.blurRadius;
            boolean evenOdd2 = this.evenOdd;
            PathRasterizer.StrokeSpec stroke2 = this.stroke;
            float fractionY2 = this.fractionY;
            float fractionX2 = this.fractionX;
            float perspectiveW2 = this.perspectiveW;
            float perspectiveY2 = this.perspectiveY;
            float perspectiveX2 = this.perspectiveX;
            float scaleY2 = this.scaleY;
            float skewX2 = this.skewX;
            float skewY2 = this.skewY;
            float scaleX2 = this.scaleX;
            PathGeometryKey content2 = this.content;
            return "Key(content=" + content2 + ", a=" + scaleX2 + ", b=" + skewY2 + ", c=" + skewX2 + ", d=" + scaleY2 + ", perspectiveX=" + perspectiveX2 + ", perspectiveY=" + perspectiveY2 + ", perspectiveW=" + perspectiveW2 + ", fractionX=" + fractionX2 + ", fractionY=" + fractionY2 + ", stroke=" + stroke2 + ", evenOdd=" + evenOdd2 + ", blur=" + blurRadius2 + ", cutLeft=" + clipLeft2 + ", cutTop=" + clipTop2 + ", cutRight=" + clipRight2 + ", cutBottom=" + clipBottom2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.content.hashCode();
            idx = idx * 31 + Float.hashCode(this.scaleX);
            idx = idx * 31 + Float.hashCode(this.skewY);
            idx = idx * 31 + Float.hashCode(this.skewX);
            idx = idx * 31 + Float.hashCode(this.scaleY);
            idx = idx * 31 + Float.hashCode(this.perspectiveX);
            idx = idx * 31 + Float.hashCode(this.perspectiveY);
            idx = idx * 31 + Float.hashCode(this.perspectiveW);
            idx = idx * 31 + Float.hashCode(this.fractionX);
            idx = idx * 31 + Float.hashCode(this.fractionY);
            idx = idx * 31 + (this.stroke == null ? 0 : this.stroke.hashCode());
            idx = idx * 31 + Boolean.hashCode(this.evenOdd);
            idx = idx * 31 + Float.hashCode(this.blurRadius);
            idx = idx * 31 + Integer.hashCode(this.clipLeft);
            idx = idx * 31 + Integer.hashCode(this.clipTop);
            idx = idx * 31 + Integer.hashCode(this.clipRight);
            return idx * 31 + Integer.hashCode(this.clipBottom);
        }

        public final int getClipBottom() {
            return this.clipBottom;
        }

        public final boolean isEvenOdd() {
            return this.evenOdd;
        }

        public final float getFractionY() {
            return this.fractionY;
        }

        public final int getClipRight() {
            return this.clipRight;
        }
    }

    public static final class RasterBitmap {

        public final byte[] pixels;

        public final int originX;

        public final int originY;

        public final int width;

        public final int height;

        public final int getOriginX() {
            return this.originX;
        }

        public final int getOriginY() {
            return this.originY;
        }

        public final byte[] getPixels() {
            return this.pixels;
        }

        public final int getWidth() {
            return this.width;
        }

        public RasterBitmap(byte[] pixels2, int originX2, int originY2, int width2, int height2) {
            this.pixels = pixels2;
            this.originX = originX2;
            this.originY = originY2;
            this.width = width2;
            this.height = height2;
        }

        public final int getHeight() {
            return this.height;
        }
    }
}
