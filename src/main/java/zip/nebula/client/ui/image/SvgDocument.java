package zip.nebula.client.ui.image;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.render.canvas.NebulaPath;
import zip.nebula.client.ui.render.canvas.PathFlattener;
import zip.nebula.client.ui.render.canvas.PathStrokeTessellator;
import zip.nebula.client.ui.render.world.PolygonContour;
import zip.nebula.client.ui.render.world.ScanlineRasterizer;

public final class SvgDocument {
    public static final SvgDocument.Companion COMPANION = new SvgDocument.Companion(null);

    private static final float BASE_FLATTEN_TOLERANCE = 0.03F;
    private static final float CHANNEL_SCALE = 255.0F;
    private static final float ROUNDING_BIAS = 0.5F;

    public final float width;
    public final float height;
    public final float[] viewBox;
    public final List<ShapeLayer> layers;

    public SvgDocument(float width, float height, float[] viewBox, List<ShapeLayer> layers, DefaultConstructorMarker defaultMarker) {
        this(width, height, viewBox, layers);
    }

    public SvgDocument(float width, float height, float[] viewBox, List<ShapeLayer> layers) {
        this.width = width;
        this.height = height;
        this.viewBox = viewBox;
        this.layers = layers;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public int[] rasterizeToArgb(int targetWidth, int targetHeight) {
        int pixelCount = targetWidth * targetHeight;
        float[] premulRed = new float[pixelCount];
        float[] premulGreen = new float[pixelCount];
        float[] premulBlue = new float[pixelCount];
        float[] premulAlpha = new float[pixelCount];

        float scaleX = (float) targetWidth / this.viewBox[2];
        float scaleY = (float) targetHeight / this.viewBox[3];
        float maxScale = Math.max(scaleX, scaleY);
        float flattenTolerance = BASE_FLATTEN_TOLERANCE / maxScale;

        for (ShapeLayer layer : this.layers) {
            this.rasterizeLayer(
                layer,
                targetWidth,
                targetHeight,
                pixelCount,
                scaleX,
                scaleY,
                flattenTolerance,
                premulRed,
                premulGreen,
                premulBlue,
                premulAlpha
            );
        }

        return packPremultipliedChannelsToArgb(pixelCount, premulRed, premulGreen, premulBlue, premulAlpha);
    }

    private void rasterizeLayer(
        ShapeLayer layer,
        int targetWidth,
        int targetHeight,
        int pixelCount,
        float scaleX,
        float scaleY,
        float flattenTolerance,
        float[] premulRed,
        float[] premulGreen,
        float[] premulBlue,
        float[] premulAlpha
    ) {
        List<PolygonContour> flattened = PathFlattener.flattenWithDefaults(
            PathFlattener.INSTANCE,
            layer.getPath(),
            flattenTolerance,
            null,
            4,
            null
        );

        Integer fillColor = layer.getFillColor();
        if (fillColor != null) {
            List<PolygonContour> viewportFill = transformPolygonsToViewport(this, scaleX, scaleY, flattened);
            compositePolygons(
                targetWidth,
                targetHeight,
                pixelCount,
                premulRed,
                premulGreen,
                premulBlue,
                premulAlpha,
                viewportFill,
                fillColor,
                layer.isEvenOddFill()
            );
        }

        Integer strokeColor = layer.getStrokeColor();
        if (strokeColor != null && layer.getStrokeWidth() > 0.0F) {
            List<PolygonContour> strokeContours = PathStrokeTessellator.INSTANCE.tessellateStroke(
                flattened,
                layer.getStrokeWidth(),
                layer.getStrokeCap(),
                layer.getStrokeJoin(),
                layer.getStrokeMiterLimit(),
                flattenTolerance
            );
            List<PolygonContour> viewportStroke = transformPolygonsToViewport(this, scaleX, scaleY, strokeContours);
            compositePolygons(
                targetWidth,
                targetHeight,
                pixelCount,
                premulRed,
                premulGreen,
                premulBlue,
                premulAlpha,
                viewportStroke,
                strokeColor,
                false
            );
        }
    }

    private static int[] packPremultipliedChannelsToArgb(
        int pixelCount,
        float[] premulRed,
        float[] premulGreen,
        float[] premulBlue,
        float[] premulAlpha
    ) {
        int[] argbPixels = new int[pixelCount];
        for (int i = 0; i < pixelCount; i++) {
            float alpha = premulAlpha[i];
            if (alpha <= 0.0F) {
                argbPixels[i] = 0;
                continue;
            }
            int a = RangesKt.coerceIn((int) (alpha * CHANNEL_SCALE + ROUNDING_BIAS), 0, 255);
            int r = RangesKt.coerceIn((int) (premulRed[i] / alpha * CHANNEL_SCALE + ROUNDING_BIAS), 0, 255);
            int g = RangesKt.coerceIn((int) (premulGreen[i] / alpha * CHANNEL_SCALE + ROUNDING_BIAS), 0, 255);
            int b = RangesKt.coerceIn((int) (premulBlue[i] / alpha * CHANNEL_SCALE + ROUNDING_BIAS), 0, 255);
            argbPixels[i] = (a << 24) | (r << 16) | (g << 8) | b;
        }
        return argbPixels;
    }

    private static void compositePolygons(
        int width,
        int height,
        int pixelCount,
        float[] premulRed,
        float[] premulGreen,
        float[] premulBlue,
        float[] premulAlpha,
        List<PolygonContour> contours,
        int argbColor,
        boolean evenOddFill
    ) {
        if (contours.isEmpty()) {
            return;
        }
        byte[] mask = ScanlineRasterizer.INSTANCE.resolveFlagByte(contours, width, height, 0.0F, 0.0F, evenOddFill);
        float colorAlpha = (float) ((argbColor >>> 24) & 0xFF) / CHANNEL_SCALE;
        float srcRed = (float) ((argbColor >>> 16) & 0xFF) / CHANNEL_SCALE * colorAlpha;
        float srcGreen = (float) ((argbColor >>> 8) & 0xFF) / CHANNEL_SCALE * colorAlpha;
        float srcBlue = (float) (argbColor & 0xFF) / CHANNEL_SCALE * colorAlpha;

        for (int i = 0; i < pixelCount; i++) {
            float coverage = (float) (mask[i] & 0xFF) / CHANNEL_SCALE;
            if (coverage != 0.0F) {
                float invSrcAlpha = 1.0F - colorAlpha * coverage;
                premulRed[i] = srcRed * coverage + premulRed[i] * invSrcAlpha;
                premulGreen[i] = srcGreen * coverage + premulGreen[i] * invSrcAlpha;
                premulBlue[i] = srcBlue * coverage + premulBlue[i] * invSrcAlpha;
                premulAlpha[i] = colorAlpha * coverage + premulAlpha[i] * invSrcAlpha;
            }
        }
    }

    private static List<PolygonContour> transformPolygonsToViewport(
        SvgDocument document,
        float scaleX,
        float scaleY,
        List<PolygonContour> contours
    ) {
        List<PolygonContour> transformed = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(contours, 10));
        for (PolygonContour contour : contours) {
            int count = contour.getCount();
            float[] srcX = contour.getFactorArray();
            float[] srcY = contour.getPrimaryFactorArray();
            float[] dstX = new float[count];
            float[] dstY = new float[count];
            for (int i = 0; i < count; i++) {
                dstX[i] = (srcX[i] - document.viewBox[0]) * scaleX;
                dstY[i] = (srcY[i] - document.viewBox[1]) * scaleY;
            }
            transformed.add(new PolygonContour(dstX, dstY, count, contour.isEnabled()));
        }
        return transformed;
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public SvgDocument parse(byte[] svgBytes) {
            return SvgDomStyleParser.INSTANCE.parseDocument(svgBytes);
        }
    }

    public static final class PathDataParser {
        public static final PathDataParser INSTANCE = new PathDataParser();

        private PathDataParser() {
        }

        public NebulaPath parsePathData(String rawPath) {
            return SvgPathDataParser.INSTANCE.parsePathData(rawPath);
        }
    }

    public static final class ShapeLayer {
        public final NebulaPath path;
        public final Integer fillColor;
        public final boolean evenOddFill;
        public final Integer strokeColor;
        public final float strokeWidth;
        public final int strokeCap;
        public final int strokeJoin;
        public final float strokeMiterLimit;

        public ShapeLayer(
            NebulaPath path,
            Integer fillColor,
            boolean evenOddFill,
            Integer strokeColor,
            float strokeWidth,
            int strokeCap,
            int strokeJoin,
            float strokeMiterLimit,
            DefaultConstructorMarker defaultMarker
        ) {
            this(path, fillColor, evenOddFill, strokeColor, strokeWidth, strokeCap, strokeJoin, strokeMiterLimit);
        }

        public ShapeLayer(
            NebulaPath path,
            Integer fillColor,
            boolean evenOddFill,
            Integer strokeColor,
            float strokeWidth,
            int strokeCap,
            int strokeJoin,
            float strokeMiterLimit
        ) {
            this.path = path;
            this.fillColor = fillColor;
            this.evenOddFill = evenOddFill;
            this.strokeColor = strokeColor;
            this.strokeWidth = strokeWidth;
            this.strokeCap = strokeCap;
            this.strokeJoin = strokeJoin;
            this.strokeMiterLimit = strokeMiterLimit;
        }

        public NebulaPath getPath() {
            return this.path;
        }

        public Integer getFillColor() {
            return this.fillColor;
        }

        public boolean isEvenOddFill() {
            return this.evenOddFill;
        }

        public Integer getStrokeColor() {
            return this.strokeColor;
        }

        public float getStrokeWidth() {
            return this.strokeWidth;
        }

        public int getStrokeCap() {
            return this.strokeCap;
        }

        public int getStrokeJoin() {
            return this.strokeJoin;
        }

        public float getStrokeMiterLimit() {
            return this.strokeMiterLimit;
        }
    }
}
