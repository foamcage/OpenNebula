package zip.nebula.client.ui.font;

import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.text.AnnotatedString.Range;
import androidx.compose.ui.text.Placeholder;
import androidx.compose.ui.text.PlaceholderVerticalAlign;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.TextGranularity;
import androidx.compose.ui.text.TextInclusionStrategy;
import androidx.compose.ui.text.TextRange;
import androidx.compose.ui.text.TextRangeKt;
import androidx.compose.ui.text.style.TextDecoration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.NebulaPlatformParagraph.MeasuredLine;
import zip.nebula.client.ui.font.NebulaPlatformParagraph.PositionedGlyphRun;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.canvas.NebulaPath;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class NebulaParagraphPainter {
    private NebulaParagraphPainter() {
    }

    static void paintParagraph(
            NebulaPlatformParagraph paragraph,
            Canvas canvas,
            long color,
            Brush brush,
            float alpha,
            Shadow shadow,
            TextDecoration textDecoration,
            int blendMode
    ) {
        if (!(canvas instanceof NebulaCanvasBase nebulaCanvas)) {
            return;
        }
        long rawWidth = (long) Float.floatToRawIntBits(paragraph.getWidth());
        long rawHeight = (long) Float.floatToRawIntBits(paragraph.getHeight());
        long brushSize = ComposeUnits.sizeRaw(rawWidth << 32 | rawHeight & 0xFFFFFFFFL);
        for (int lineIdx = 0; lineIdx < paragraph.activeEntries.size(); lineIdx++) {
            ArrayList<?> runs = (ArrayList<?>) paragraph.activeEntries.get(lineIdx);
            MeasuredLine line = (MeasuredLine) paragraph.entries.get(lineIdx);
            for (Object runObj : runs) {
                PositionedGlyphRun run = (PositionedGlyphRun) runObj;
                paintPositionedRun(
                        paragraph,
                        nebulaCanvas,
                        line,
                        run,
                        color,
                        brush,
                        alpha,
                        brushSize,
                        shadow,
                        textDecoration,
                        blendMode
                );
            }
        }
    }

    private static void paintPositionedRun(
            NebulaPlatformParagraph paragraph,
            NebulaCanvasBase canvas,
            MeasuredLine line,
            PositionedGlyphRun run,
            long fallbackColor,
            Brush fallbackBrush,
            float fallbackAlpha,
            long brushSize,
            Shadow fallbackShadow,
            TextDecoration fallbackDecoration,
            int blendMode
    ) {
        SpanStyle spanStyle = run.getTextStyleRun().getSpanStyle();
        long bgColor = ComposeTextUnitReflectBridge.SpanStyle_getBackground_0d7_KjU(spanStyle);
        if (!ComposeGraphics.colorEquals(bgColor, ComposeGraphics.colorUnspecified())
                && ComposeGraphics.colorAlpha(bgColor) > 0.0F) {
            resetPaint(paragraph.nebulaPaint);
            paragraph.nebulaPaint.setColor_8_81llA(bgColor);
            canvas.drawRect(
                    run.getThreshold(),
                    line.getThreshold(),
                    run.getActiveThreshold(),
                    line.getActiveThreshold(),
                    paragraph.nebulaPaint
            );
        }
        Shadow effectiveShadow = resolveEffectiveShadow(run, spanStyle, fallbackShadow);
        if (effectiveShadow != null) {
            paintRunShadow(paragraph, canvas, run, effectiveShadow, blendMode);
        }
        configureRunForegroundPaint(
                paragraph.nebulaPaint,
                run.getTextStyleRun(),
                fallbackColor,
                fallbackBrush,
                fallbackAlpha,
                brushSize,
                blendMode
        );
        canvas.drawGlyphRun(run.getGlyphRun(), 0.0F, 0.0F, paragraph.nebulaPaint);
        TextDecoration effectiveDecoration = resolveEffectiveDecoration(run, spanStyle, fallbackDecoration);
        if (effectiveDecoration != null) {
            paintTextDecoration(canvas, run, effectiveDecoration, paragraph.nebulaPaint);
        }
    }

    private static Shadow resolveEffectiveShadow(PositionedGlyphRun run, SpanStyle spanStyle, Shadow fallbackShadow) {
        Shadow shadow = run.getTextStyleRun().getShadow();
        if (shadow != null) {
            return shadow;
        }
        return fallbackShadow != null ? fallbackShadow : spanStyle.getShadow();
    }

    private static TextDecoration resolveEffectiveDecoration(
            PositionedGlyphRun run,
            SpanStyle spanStyle,
            TextDecoration fallbackDecoration
    ) {
        TextDecoration decoration = run.getTextStyleRun().getTextDecoration();
        if (decoration != null) {
            return decoration;
        }
        return fallbackDecoration != null ? fallbackDecoration : spanStyle.getTextDecoration();
    }

    private static void paintRunShadow(
            NebulaPlatformParagraph paragraph,
            NebulaCanvasBase canvas,
            PositionedGlyphRun run,
            Shadow shadow,
            int blendMode
    ) {
        long shadowColor = ComposeGraphicsReflectBridge.Shadow_getColor_0d7_KjU_2(shadow);
        if (ComposeGraphics.colorAlpha(shadowColor) <= 0.0F) {
            return;
        }
        resetPaint(paragraph.nebulaPaint);
        paragraph.nebulaPaint.setColor_8_81llA(shadowColor);
        paragraph.nebulaPaint.setBlendMode_s9anfk8(blendMode);
        if (shadow.getBlurRadius() > 0.0F) {
            paragraph.nebulaPaint.setStrokeStyle(new NebulaBlurFilter(shadow.getBlurRadius()));
        }
        long offset = ComposeGraphicsReflectBridge.Shadow_getOffset_F1C5BW0(shadow);
        float offsetX = Float.intBitsToFloat((int) (offset >> 32));
        float offsetY = Float.intBitsToFloat((int) (offset & 0xFFFFFFFFL));
        canvas.drawGlyphRun(run.getGlyphRun(), offsetX, offsetY, paragraph.nebulaPaint);
    }

    private static void configureRunForegroundPaint(
            NebulaPaint paint,
            StyledTextRun styledRun,
            long fallbackColor,
            Brush fallbackBrush,
            float fallbackAlpha,
            long brushSize,
            int blendMode
    ) {
        resetPaint(paint);
        paint.setBlendMode_s9anfk8(blendMode);
        SpanStyle spanStyle = styledRun.getSpanStyle();
        Brush explicitBrush = styledRun.hasExplicitSpanColor() ? spanStyle.getBrush() : null;
        long explicitColor = styledRun.hasExplicitSpanColor()
                ? ComposeTextUnitReflectBridge.SpanStyle_getColor_0d7_KjU(spanStyle)
                : ComposeGraphics.colorUnspecified();
        float spanAlpha = Float.isNaN(spanStyle.getAlpha()) ? 1.0F : spanStyle.getAlpha();
        if (explicitBrush != null) {
            ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(explicitBrush, brushSize, paint, spanAlpha);
        } else if (!ComposeGraphics.colorEquals(explicitColor, ComposeGraphics.colorUnspecified())) {
            paint.setColor_8_81llA(explicitColor);
        } else if (fallbackBrush != null) {
            float resolvedAlpha = Float.isNaN(fallbackAlpha) ? 1.0F : fallbackAlpha;
            ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(fallbackBrush, brushSize, paint, resolvedAlpha);
        } else if (!ComposeGraphics.colorEquals(fallbackColor, ComposeGraphics.colorUnspecified())) {
            paint.setColor_8_81llA(fallbackColor);
        } else if (spanStyle.getBrush() != null) {
            ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(spanStyle.getBrush(), brushSize, paint, spanAlpha);
        } else {
            long styleColor = ComposeTextUnitReflectBridge.SpanStyle_getColor_0d7_KjU(spanStyle);
            long resolvedColor = ComposeGraphics.colorEquals(styleColor, ComposeGraphics.colorUnspecified())
                    ? ComposeGraphics.colorBlack()
                    : styleColor;
            paint.setColor_8_81llA(resolvedColor);
        }
    }

    private static void paintTextDecoration(
            NebulaCanvasBase canvas,
            PositionedGlyphRun run,
            TextDecoration decoration,
            NebulaPaint paint
    ) {
        FontFace face = run.getTextStyleRun().getFontFace();
        float fontSizePx = run.getTextStyleRun().getFontSizePx();
        if (decoration.contains(TextDecoration.Companion.getUnderline())) {
            float top = run.getCurrentThreshold() + face.getAlternateFactor() * fontSizePx;
            float bottom = top + face.getFallbackFactor() * fontSizePx;
            canvas.drawRect(run.getThreshold(), top, run.getActiveThreshold(), bottom, paint);
        }
        if (decoration.contains(TextDecoration.Companion.getLineThrough())) {
            float top = run.getCurrentThreshold() + face.getExtendedFactor() * fontSizePx;
            float bottom = top + face.getInternalFactor() * fontSizePx;
            canvas.drawRect(run.getThreshold(), top, run.getActiveThreshold(), bottom, paint);
        }
    }

    private static void resetPaint(NebulaPaint paint) {
        paint.setColor_8_81llA(ComposeGraphics.colorBlack());
        paint.setBlendMode_s9anfk8(ComposeGraphics.blendModeSrcOver());
        paint.setShader(null);
        paint.setColorFilter(null);
        paint.setStyle_k9PVt8s(ComposeGraphicsReflectBridge.PaintingStyle$Companion_getFill_TiuSbCo(PaintingStyle.Companion));
        paint.setStrokeStyle(null);
    }

    static float resolveHorizontalPosition(NebulaPlatformParagraph paragraph, int offset, boolean usePrimaryDirection) {
        int index = RangesKt.coerceIn(offset, 0, paragraph.label.length());
        MeasuredLine line = (MeasuredLine) paragraph.entries.get(paragraph.getLineForOffset(index));
        if (index > line.getPrimaryCounter()) {
            if (index < line.getMeasuredLine()) {
                return line.isPrimaryActive() ? paragraph.activeScaleArray[index] : paragraph.scaleArray[index];
            }
            return line.getInitialThreshold();
        }
        if (line.getPrimaryCounter() == line.getCounter()) {
            return line.getLatestThreshold();
        }
        if (index == line.getPrimaryCounter()) {
            int prev = line.getPrimaryCounter() - 1;
            if (!usePrimaryDirection && paragraph.fontMetrics.isCharRtl(prev) != line.isPrimaryActive()) {
                return paragraph.fontMetrics.isCharRtl(prev)
                        ? paragraph.scaleArray[prev]
                        : paragraph.activeScaleArray[prev];
            }
            return line.getPreviousThreshold();
        }
        float currentEdge = paragraph.fontMetrics.isCharRtl(index)
                ? paragraph.activeScaleArray[index]
                : paragraph.scaleArray[index];
        if (index == line.getCounter() && paragraph.fontMetrics.isCharRtl(index) != line.isPrimaryActive()) {
            return usePrimaryDirection ? line.getLatestThreshold() : currentEdge;
        }
        if (index > line.getCounter()
                && paragraph.fontMetrics.isCharRtl(index) != paragraph.fontMetrics.isCharRtl(index - 1)) {
            int prev = index - 1;
            float prevEdge = paragraph.fontMetrics.isCharRtl(prev)
                    ? paragraph.scaleArray[prev]
                    : paragraph.activeScaleArray[prev];
            boolean prevMatchesLine = paragraph.fontMetrics.isCharRtl(prev) == line.isPrimaryActive();
            return usePrimaryDirection == prevMatchesLine ? prevEdge : currentEdge;
        }
        return currentEdge;
    }

    static int getOffsetForPosition(NebulaPlatformParagraph paragraph, long position) {
        float y = Float.intBitsToFloat((int) (position & 0xFFFFFFFFL));
        float x = Float.intBitsToFloat((int) (position >> 32));
        MeasuredLine line = (MeasuredLine) paragraph.entries.get(paragraph.getLineForVerticalPosition(y));
        int limit = !line.isActive() && line != CollectionsKt.last(paragraph.entries)
                ? line.getPrimaryCounter()
                : line.getMeasuredLine();
        if (limit == line.getCounter()) {
            return line.getCounter();
        }
        int bestCluster = line.getCounter();
        float bestDistance = Float.POSITIVE_INFINITY;
        for (int i = line.getCounter(); i < limit; i = paragraph.nextClusterOffset(i, limit)) {
            float distance;
            if (x < paragraph.scaleArray[i]) {
                distance = paragraph.scaleArray[i] - x;
            } else if (x > paragraph.activeScaleArray[i]) {
                distance = x - paragraph.activeScaleArray[i];
            } else {
                distance = 0.0F;
            }
            if (distance < bestDistance) {
                bestDistance = distance;
                bestCluster = i;
            }
        }
        float midpoint = (paragraph.scaleArray[bestCluster] + paragraph.activeScaleArray[bestCluster]) / 2.0F;
        boolean beforeMidpoint = x < midpoint;
        boolean pickCurrent = paragraph.fontMetrics.isCharRtl(bestCluster) ? !beforeMidpoint : beforeMidpoint;
        return pickCurrent ? bestCluster : paragraph.nextClusterOffset(bestCluster, limit);
    }

    static List<Rect> computePlaceholderRects(NebulaPlatformParagraph paragraph) {
        Iterable<?> items = paragraph.nebulaParagraphIntrinsics.getItems();
        List<Rect> rects = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            Range<?> range = (Range<?>) item;
            rects.add(computeSinglePlaceholderRect(paragraph, range));
        }
        return rects;
    }

    private static Rect computeSinglePlaceholderRect(NebulaPlatformParagraph paragraph, Range<?> range) {
        MeasuredLine matchingLine = findPlaceholderLine(paragraph, range.getStart());
        if (matchingLine == null || range.getStart() >= matchingLine.getPrimaryCounter()) {
            return null;
        }
        StyledTextRun placeholderRun = findPlaceholderRun(paragraph, range.getStart());
        if (placeholderRun == null) {
            return null;
        }
        Placeholder placeholder = (Placeholder) range.getItem();
        float width = GlyphShaper.INSTANCE.resolveFactor(
                ComposeTextUnitReflectBridge.Placeholder_getWidth_XSAIIZE(placeholder),
                placeholderRun.getFontSizePx(),
                paragraph.density
        );
        float height = GlyphShaper.INSTANCE.resolveFactor(
                ComposeTextUnitReflectBridge.Placeholder_getHeight_XSAIIZE(placeholder),
                placeholderRun.getFontSizePx(),
                paragraph.density
        );
        float left = paragraph.scaleArray[range.getStart()];
        int align = ComposeTextUnitReflectBridge.Placeholder_getPlaceholderVerticalAlign_J6kI3mc(placeholder);
        float top = resolvePlaceholderTop(matchingLine, placeholderRun, height, align);
        return new Rect(left, top, left + width, top + height);
    }

    private static MeasuredLine findPlaceholderLine(NebulaPlatformParagraph paragraph, int startOffset) {
        for (Object item : paragraph.entries) {
            MeasuredLine line = (MeasuredLine) item;
            int lineLimit = Math.max(line.getPrimaryCounter(), line.getCounter() + 1);
            if (startOffset >= line.getCounter() && startOffset < lineLimit) {
                return line;
            }
        }
        return null;
    }

    private static StyledTextRun findPlaceholderRun(NebulaPlatformParagraph paragraph, int startOffset) {
        for (Object item : paragraph.fontMetrics.getPlaceholderRuns()) {
            StyledTextRun run = (StyledTextRun) item;
            if (run.getStartIndex() == startOffset) {
                return run;
            }
        }
        return null;
    }

    private static float resolvePlaceholderTop(
            MeasuredLine line,
            StyledTextRun run,
            float height,
            int align
    ) {
        var companion = PlaceholderVerticalAlign.Companion;
        float baseline = line.getCurrentThreshold();
        if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getAboveBaseline_J6kI3mc(companion)
        )) {
            return baseline - height;
        }
        if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTop_J6kI3mc(companion)
        )) {
            return baseline - line.getPrimaryThreshold();
        }
        if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getBottom_J6kI3mc(companion)
        )) {
            return baseline + line.getSecondaryThreshold() - height;
        }
        FontFace face = run.getFontFace();
        float fontSizePx = run.getFontSizePx();
        if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextTop_J6kI3mc(companion)
        )) {
            return baseline - face.getFactor() * fontSizePx;
        }
        if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextBottom_J6kI3mc(companion)
        )) {
            return baseline + face.getPrimaryFactor() * fontSizePx - height;
        }
        if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextCenter_J6kI3mc(companion)
        )) {
            return baseline + (face.getPrimaryFactor() - face.getFactor()) * fontSizePx / 2.0F - height / 2.0F;
        }
        return baseline + (line.getSecondaryThreshold() - line.getPrimaryThreshold()) / 2.0F - height / 2.0F;
    }

    static Path computePathForRange(NebulaPlatformParagraph paragraph, int start, int end) {
        NebulaPath path = new NebulaPath();
        if (start >= end) {
            return path;
        }
        for (Object item : paragraph.entries) {
            MeasuredLine line = (MeasuredLine) item;
            int segStart = Math.max(start, line.getCounter());
            int segEnd = Math.min(end, line.getMeasuredLine());
            if (segStart < segEnd) {
                appendLineSelectionRects(paragraph, path, line, segStart, segEnd);
            }
        }
        return path;
    }

    private static void appendLineSelectionRects(
            NebulaPlatformParagraph paragraph,
            NebulaPath path,
            MeasuredLine line,
            int segStart,
            int segEnd
    ) {
        List<Pair<Float, Float>> spans = new ArrayList<>(segEnd - segStart);
        for (int i = segStart; i < segEnd; i++) {
            spans.add(TuplesKt.to(paragraph.scaleArray[i], paragraph.activeScaleArray[i]));
        }
        List<Pair<Float, Float>> sorted = CollectionsKt.sortedWith(
                spans,
                (Comparator<Pair<Float, Float>>) (a, b) -> ComparisonsKt.compareValues(a.getFirst(), b.getFirst())
        );
        float left = KotlinReflectBridge.unboxFloat(sorted.get(0).getFirst());
        float right = KotlinReflectBridge.unboxFloat(sorted.get(0).getSecond());
        for (int i = 1; i < sorted.size(); i++) {
            Pair<Float, Float> pair = sorted.get(i);
            float nextLeft = KotlinReflectBridge.unboxFloat(pair.component1());
            float nextRight = KotlinReflectBridge.unboxFloat(pair.component2());
            if (nextLeft > right + 0.01F) {
                path.addRect(new Rect(left, line.getThreshold(), right, line.getActiveThreshold()));
                left = nextLeft;
            }
            right = Math.max(right, nextRight);
        }
        path.addRect(new Rect(left, line.getThreshold(), right, line.getActiveThreshold()));
    }

    static long computeRangeForRect(
            NebulaPlatformParagraph paragraph,
            Rect rect,
            int granularity,
            TextInclusionStrategy inclusionStrategy
    ) {
        int minOffset = -1;
        int maxOffset = -1;
        for (int i = 0; i < paragraph.label.length(); i++) {
            if (inclusionStrategy.isIncluded(paragraph.getBoundingBox(i), rect)) {
                if (minOffset < 0) {
                    minOffset = i;
                }
                maxOffset = i + 1;
            }
        }
        if (minOffset < 0) {
            return ComposeTextUnitReflectBridge.TextRange$Companion_getZero_d9O1mEE(TextRange.Companion);
        }
        boolean isWordGranularity = ComposeTextUnitReflectBridge.TextGranularity_equals_impl0(
                granularity,
                ComposeTextUnitReflectBridge.TextGranularity$Companion_getWord_DRrd7Zo(TextGranularity.Companion)
        );
        if (isWordGranularity) {
            minOffset = ComposeTextUnitReflectBridge.TextRange_getStart_impl(
                    paragraph.getWordBoundary__jx7JFs(minOffset)
            );
            maxOffset = ComposeTextUnitReflectBridge.TextRange_getEnd_impl(
                    paragraph.getWordBoundary__jx7JFs(maxOffset - 1)
            );
        }
        return TextRangeKt.TextRange(minOffset, maxOffset);
    }
}
