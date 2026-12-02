package zip.nebula.client.ui.font;

import androidx.compose.ui.text.style.LineHeightStyle;
import androidx.compose.ui.text.style.LineHeightStyle.Mode;
import androidx.compose.ui.text.style.LineHeightStyle.Trim;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextIndent;
import com.ibm.icu.text.Bidi;
import com.ibm.icu.text.BidiRun;
import com.ibm.icu.text.BreakIterator;
import java.awt.font.GlyphVector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.font.NebulaPlatformParagraph.MeasuredLine;
import zip.nebula.client.ui.font.NebulaPlatformParagraph.PositionedGlyphRun;
import zip.nebula.client.ui.font.NebulaPlatformParagraph.TextSpanRange;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class NebulaParagraphLayoutEngine {
    private NebulaParagraphLayoutEngine() {
    }

    static void breakLines(NebulaPlatformParagraph paragraph, float maxWidth) {
        BreakIterator lineInstance = BreakIterator.getLineInstance();
        lineInstance.setText(paragraph.label);
        int start = 0;
        while (true) {
            int newlineIdx = KotlinReflectBridge.StringsKt_indexOf$default(
                    paragraph.label,
                    '\n',
                    start,
                    false,
                    4,
                    null
            );
            int end = newlineIdx < 0 ? paragraph.label.length() : newlineIdx;
            recordBreakSegment(paragraph, start, end, maxWidth, lineInstance);
            if (end >= paragraph.label.length()) {
                break;
            }
            MeasuredLine lastLine = (MeasuredLine) CollectionsKt.last(paragraph.entries);
            paragraph.entries.set(
                    paragraph.entries.size() - 1,
                    new MeasuredLine(lastLine.getCounter(), end + 1, lastLine.getCurrentCounter(), true)
            );
            start = end + 1;
            if (start == paragraph.label.length()) {
                paragraph.entries.add(new MeasuredLine(start, start, start, false));
                break;
            }
        }
        if (paragraph.entries.isEmpty()) {
            paragraph.entries.add(new MeasuredLine(0, 0, 0, false));
        }
        applyMaxLinesTruncation(paragraph);
    }

    private static void applyMaxLinesTruncation(NebulaPlatformParagraph paragraph) {
        int lineCount = paragraph.entries.size();
        int maxLines = paragraph.counter;
        if (maxLines < 1 || maxLines >= lineCount) {
            return;
        }
        paragraph.active = true;
        while (paragraph.entries.size() > maxLines) {
            paragraph.entries.remove(paragraph.entries.size() - 1);
        }
        if (!ComposeTextUnitReflectBridge.TextOverflow_equals_impl0(
                paragraph.activeCounter,
                ComposeGraphics.textOverflowEllipsis()
        )) {
            return;
        }
        MeasuredLine lastLine = (MeasuredLine) CollectionsKt.last(paragraph.entries);
        MeasuredLine ellipsizedLine = lastLine;
        if (!lastLine.isActive()) {
            int newlineIdx = KotlinReflectBridge.StringsKt_indexOf$default(
                    paragraph.label,
                    '\n',
                    lastLine.getCounter(),
                    false,
                    4,
                    null
            );
            int end = newlineIdx < 0 ? paragraph.label.length() : newlineIdx;
            int trimmed = paragraph.nebulaParagraphIntrinsics.resolveParagraphIntrinsics(lastLine.getCounter(), end);
            ellipsizedLine = new MeasuredLine(lastLine.getCounter(), end, trimmed, false);
        }
        ellipsizedLine.setCurrentActive(true);
        paragraph.entries.set(paragraph.entries.size() - 1, ellipsizedLine);
    }

    private static void recordBreakSegment(
            NebulaPlatformParagraph paragraph,
            int start,
            int end,
            float maxWidth,
            BreakIterator breakIterator
    ) {
        if (start == end) {
            paragraph.entries.add(new MeasuredLine(start, end, end, false));
            return;
        }
        int cursor = start;
        while (cursor < end) {
            float available = maxWidth - resolveLineIndent(paragraph, paragraph.entries.isEmpty());
            int candidate = -1;
            for (int next = breakIterator.following(cursor);
                    next != -1 && next <= end;
                    next = breakIterator.next()) {
                if (paragraph.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsSafe(cursor, next) > available) {
                    break;
                }
                candidate = next;
                if (next == end) {
                    break;
                }
            }
            int lineEnd = candidate > cursor
                    ? candidate
                    : breakByCodePoint(paragraph, cursor, end, available);
            int trimmedEnd = paragraph.nebulaParagraphIntrinsics.resolveParagraphIntrinsics(cursor, lineEnd);
            paragraph.entries.add(new MeasuredLine(cursor, lineEnd, trimmedEnd, false));
            cursor = lineEnd;
        }
    }

    private static int breakByCodePoint(NebulaPlatformParagraph paragraph, int start, int end, float maxWidth) {
        float used = 0.0F;
        int index = start;
        while (index < end) {
            int next = index + Character.charCount(paragraph.label.codePointAt(index));
            float advance = paragraph.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsNow(index, next);
            if (used + advance > maxWidth && index > start) {
                break;
            }
            used += advance;
            index = next;
        }
        return index;
    }

    static float resolveLineIndent(NebulaPlatformParagraph paragraph, boolean firstLine) {
        TextIndent textIndent = paragraph.textStyle.getTextIndent();
        if (textIndent == null) {
            return 0.0F;
        }
        long indentUnit = firstLine
                ? ComposeTextUnitReflectBridge.TextIndent_getFirstLine_XSAIIZE(textIndent)
                : ComposeTextUnitReflectBridge.TextIndent_getRestLine_XSAIIZE(textIndent);
        return GlyphShaper.INSTANCE.resolveFactor(
                indentUnit,
                paragraph.nebulaParagraphIntrinsics.getThreshold(),
                paragraph.density
        );
    }

    static float computeMaxLineWidth(NebulaPlatformParagraph paragraph, float constrainedWidth) {
        if (Math.abs(constrainedWidth) <= Float.MAX_VALUE) {
            return constrainedWidth;
        }
        if (paragraph.entries.isEmpty()) {
            return 0.0F;
        }
        float maxWidth = 0.0F;
        for (Object item : paragraph.entries) {
            MeasuredLine line = (MeasuredLine) item;
            maxWidth = Math.max(maxWidth, line.getNextThreshold() - line.getCachedThreshold());
        }
        return maxWidth;
    }

    static void computeVerticalMetrics(NebulaPlatformParagraph paragraph) {
        long lineHeightUnit = ComposeTextUnitReflectBridge.TextStyle_getLineHeight_XSAIIZE(paragraph.textStyle);
        float explicitLineHeight = ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(lineHeightUnit) == 0L
                ? Float.NaN
                : GlyphShaper.INSTANCE.resolveFactor(
                        lineHeightUnit,
                        paragraph.nebulaParagraphIntrinsics.getThreshold(),
                        paragraph.density
                );
        LineHeightStyle lineHeightStyle = paragraph.textStyle.getLineHeightStyle();
        if (lineHeightStyle == null) {
            lineHeightStyle = LineHeightStyle.Companion.getDefault();
        }
        float currentTop = 0.0F;
        int lineCount = paragraph.entries.size();
        for (int lineIdx = 0; lineIdx < lineCount; lineIdx++) {
            MeasuredLine line = (MeasuredLine) paragraph.entries.get(lineIdx);
            float[] metrics = measureLineAscentDescentLeading(paragraph, line);
            float ascent = metrics[0];
            float descent = metrics[1];
            float leading = metrics[2];
            float[] paddings = computeLinePaddings(
                    ascent,
                    descent,
                    leading,
                    explicitLineHeight,
                    lineHeightStyle,
                    lineIdx == 0,
                    lineIdx == lineCount - 1
            );
            line.setPrimaryThreshold(ascent);
            line.setSecondaryThreshold(descent);
            line.setThreshold(currentTop);
            line.setCurrentThreshold(currentTop + paddings[0] + ascent);
            line.setActiveThreshold(line.getCurrentThreshold() + descent + paddings[1]);
            currentTop = line.getActiveThreshold();
        }
        paragraph.activeThreshold = currentTop;
    }

    private static float[] measureLineAscentDescentLeading(NebulaPlatformParagraph paragraph, MeasuredLine line) {
        float ascent = 0.0F;
        float descent = 0.0F;
        float leading = 0.0F;
        boolean foundRun = false;
        int limit = RangesKt.coerceAtMost(
                Math.max(line.getCurrentCounter(), line.getCounter() + 1),
                paragraph.label.length()
        );
        for (int i = line.getCounter(); i < limit; i++) {
            int runIndex = paragraph.fontMetrics.getCharRunIndices()[i];
            StyledTextRun run = (StyledTextRun) CollectionsKt.getOrNull(paragraph.fontMetrics.getStyleRuns(), runIndex);
            if (run == null) {
                continue;
            }
            foundRun = true;
            if (run.getPlaceholder() != null) {
                float[] adjusted = applyPlaceholderMetrics(paragraph, run, ascent, descent);
                ascent = adjusted[0];
                descent = adjusted[1];
            } else {
                FontFace face = run.getFontFace();
                float sizePx = run.getFontSizePx();
                ascent = Math.max(ascent, face.getFactor() * sizePx - run.getBaselineShiftPx());
                descent = Math.max(descent, face.getPrimaryFactor() * sizePx + run.getBaselineShiftPx());
                leading = Math.max(leading, face.getSecondaryFactor() * sizePx);
            }
        }
        if (!foundRun) {
            FontFace defaultFace = paragraph.nebulaParagraphIntrinsics.getFontFace();
            float baseSize = paragraph.nebulaParagraphIntrinsics.getThreshold();
            ascent = defaultFace.getFactor() * baseSize;
            descent = defaultFace.getPrimaryFactor() * baseSize;
            leading = defaultFace.getSecondaryFactor() * baseSize;
        }
        return new float[]{ascent, descent, leading};
    }

    private static float[] applyPlaceholderMetrics(
            NebulaPlatformParagraph paragraph,
            StyledTextRun run,
            float ascent,
            float descent
    ) {
        float phHeight = GlyphShaper.INSTANCE.resolveFactor(
                ComposeTextUnitReflectBridge.Placeholder_getHeight_XSAIIZE(run.getPlaceholder()),
                run.getFontSizePx(),
                paragraph.density
        );
        int align = ComposeTextUnitReflectBridge.Placeholder_getPlaceholderVerticalAlign_J6kI3mc(run.getPlaceholder());
        var companion = androidx.compose.ui.text.PlaceholderVerticalAlign.Companion;
        if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getAboveBaseline_J6kI3mc(companion)
        )) {
            return new float[]{Math.max(ascent, phHeight), descent};
        }
        boolean isTop = ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTop_J6kI3mc(companion)
        );
        boolean isTextTop = ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextTop_J6kI3mc(companion)
        );
        if (isTop || isTextTop) {
            return new float[]{ascent, Math.max(descent, phHeight - ascent)};
        }
        boolean isBottom = ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getBottom_J6kI3mc(companion)
        );
        boolean isTextBottom = ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                align,
                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextBottom_J6kI3mc(companion)
        );
        if (isBottom || isTextBottom) {
            return new float[]{Math.max(ascent, phHeight - descent), descent};
        }
        float half = phHeight / 2.0F;
        return new float[]{Math.max(ascent, half), Math.max(descent, half)};
    }

    private static float[] computeLinePaddings(
            float ascent,
            float descent,
            float leading,
            float explicitLineHeight,
            LineHeightStyle style,
            boolean isFirstLine,
            boolean isLastLine
    ) {
        float topPad = leading / 2.0F;
        float bottomPad = leading - topPad;
        if (Float.isNaN(explicitLineHeight)) {
            return new float[]{topPad, bottomPad};
        }
        float naturalHeight = ascent + descent;
        boolean isMinimumMode = ComposeTextUnitReflectBridge.LineHeightStyle$Mode_equals_impl0(
                ComposeTextUnitReflectBridge.LineHeightStyle_getMode_lzQqcRY(style),
                ComposeTextUnitReflectBridge.LineHeightStyle$Mode$Companion_getMinimum_lzQqcRY(Mode.Companion)
        );
        float targetHeight = isMinimumMode ? Math.max(explicitLineHeight, naturalHeight) : explicitLineHeight;
        float extra = targetHeight - naturalHeight;
        float alignment = ComposeTextUnitReflectBridge.LineHeightStyle_getAlignment_PIaL0Z0(style);
        if (alignment < 0.0F) {
            topPad = naturalHeight > 0.0F ? extra * ascent / naturalHeight : extra / 2.0F;
        } else {
            topPad = extra * alignment;
        }
        bottomPad = extra - topPad;
        int trim = ComposeTextUnitReflectBridge.LineHeightStyle_getTrim_EVpEnUU(style);
        boolean trimBoth = ComposeTextUnitReflectBridge.LineHeightStyle$Trim_equals_impl0(
                trim,
                ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getBoth_EVpEnUU(Trim.Companion)
        );
        boolean trimFirstTop = ComposeTextUnitReflectBridge.LineHeightStyle$Trim_equals_impl0(
                trim,
                ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getFirstLineTop_EVpEnUU(Trim.Companion)
        );
        if (isFirstLine && (trimFirstTop || trimBoth)) {
            topPad = 0.0F;
        }
        boolean trimLastBottom = ComposeTextUnitReflectBridge.LineHeightStyle$Trim_equals_impl0(
                trim,
                ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getLastLineBottom_EVpEnUU(Trim.Companion)
        );
        if (isLastLine && (trimLastBottom || trimBoth)) {
            bottomPad = 0.0F;
        }
        return new float[]{topPad, bottomPad};
    }

    static void computeHorizontalPositions(NebulaPlatformParagraph paragraph) {
        int lineCount = paragraph.entries.size();
        for (int lineIdx = 0; lineIdx < lineCount; lineIdx++) {
            MeasuredLine line = (MeasuredLine) paragraph.entries.get(lineIdx);
            layoutLineHorizontally(paragraph, line, lineIdx, lineCount);
        }
    }

    private static void layoutLineHorizontally(
            NebulaPlatformParagraph paragraph,
            MeasuredLine line,
            int lineIdx,
            int lineCount
    ) {
        boolean isParagraphRtl = paragraph.fontMetrics.isParagraphRtl(line.getCounter());
        line.setPrimaryActive(isParagraphRtl);
        float indent = resolveLineIndent(paragraph, lineIdx == 0);
        if (line.isCurrentActive()) {
            applyEllipsisToLine(paragraph, line, indent);
        }
        int spaceCount = countJustifySpaces(paragraph, line, lineIdx, lineCount);
        float contentWidth = paragraph.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsNow(
                line.getCounter(),
                line.getPrimaryCounter()
        ) + line.getTargetThreshold();
        float remainingWidth = Math.abs(paragraph.getWidth()) <= Float.MAX_VALUE
                ? paragraph.getWidth() - indent - contentWidth
                : 0.0F;
        float spaceExtra = spaceCount > 0 && remainingWidth > 0.0F ? remainingWidth / (float) spaceCount : 0.0F;
        float alignFactor = resolveAlignmentFactor(
                ComposeTextUnitReflectBridge.TextStyle_getTextAlign_e0LSkKk(paragraph.textStyle),
                isParagraphRtl
        );
        float rtlIndent = isParagraphRtl ? 0.0F : indent;
        float alignShift = spaceCount > 0 ? 0.0F : Math.max(0.0F, remainingWidth) * alignFactor;
        float lineLeft = rtlIndent + alignShift;
        float cursorX = lineLeft;
        if (isParagraphRtl && line.getTargetThreshold() > 0.0F) {
            line.setPendingThreshold(lineLeft);
            cursorX = lineLeft + line.getTargetThreshold();
        }
        float textStartX = cursorX;
        cursorX = advanceVisualRuns(paragraph, line, cursorX, spaceExtra);
        float textEndX = cursorX;
        if (!isParagraphRtl && line.getTargetThreshold() > 0.0F) {
            line.setPendingThreshold(cursorX);
            cursorX += line.getTargetThreshold();
        }
        line.setCachedThreshold(lineLeft);
        line.setNextThreshold(cursorX);
        line.setLatestThreshold(isParagraphRtl ? textEndX : textStartX);
        line.setPreviousThreshold(isParagraphRtl ? textStartX : textEndX);
        populateTrailingCharacterBounds(paragraph, line, isParagraphRtl);
    }

    private static float advanceVisualRuns(
            NebulaPlatformParagraph paragraph,
            MeasuredLine line,
            float startX,
            float spaceExtra
    ) {
        float cursorX = startX;
        List<TextSpanRange> visualRuns = collectVisualRuns(paragraph, line.getCounter(), line.getPrimaryCounter());
        for (TextSpanRange run : visualRuns) {
            List<IntRange> clusters = collectClusters(paragraph, run.getCounter(), run.getActiveCounter());
            if (run.isActive()) {
                Collections.reverse(clusters);
            }
            for (IntRange cluster : clusters) {
                float advance = paragraph.fontMetrics.getCharAdvances()[cluster.getFirst()];
                if (paragraph.label.charAt(cluster.getFirst()) == ' ') {
                    advance += spaceExtra;
                }
                for (int idx = cluster.getFirst(); idx <= cluster.getLast(); idx++) {
                    paragraph.scaleArray[idx] = cursorX;
                    paragraph.activeScaleArray[idx] = cursorX + advance;
                }
                cursorX += advance;
            }
        }
        return cursorX;
    }

    private static void populateTrailingCharacterBounds(
            NebulaPlatformParagraph paragraph,
            MeasuredLine line,
            boolean isParagraphRtl
    ) {
        float trailingX = line.getPreviousThreshold();
        int limit = line.getMeasuredLine();
        for (int i = line.getPrimaryCounter(); i < limit; i++) {
            float prev = trailingX;
            float delta = paragraph.fontMetrics.getCharAdvances()[i];
            trailingX = isParagraphRtl ? trailingX - delta : trailingX + delta;
            paragraph.scaleArray[i] = paragraph.clampToWidth(Math.min(prev, trailingX));
            paragraph.activeScaleArray[i] = paragraph.clampToWidth(Math.max(prev, trailingX));
        }
        line.setInitialThreshold(paragraph.clampToWidth(trailingX));
        int fillStart = Math.max(line.getPrimaryCounter(), line.getMeasuredLine());
        for (int j = fillStart; j < line.getActiveCounter(); j++) {
            paragraph.scaleArray[j] = line.getInitialThreshold();
            paragraph.activeScaleArray[j] = line.getInitialThreshold();
        }
    }

    private static int countJustifySpaces(
            NebulaPlatformParagraph paragraph,
            MeasuredLine line,
            int lineIdx,
            int lineCount
    ) {
        boolean justify = ComposeTextUnitReflectBridge.TextAlign_equals_impl0(
                ComposeTextUnitReflectBridge.TextStyle_getTextAlign_e0LSkKk(paragraph.textStyle),
                ComposeTextUnitReflectBridge.TextAlign$Companion_getJustify_e0LSkKk(TextAlign.Companion)
        );
        if (!justify || line.isActive() || lineIdx >= lineCount - 1) {
            return 0;
        }
        int spaces = 0;
        for (int i = line.getCounter(); i < line.getCurrentCounter(); i++) {
            if (paragraph.label.charAt(i) == ' ') {
                spaces++;
            }
        }
        return spaces;
    }

    private static float resolveAlignmentFactor(int textAlign, boolean isParagraphRtl) {
        if (ComposeTextUnitReflectBridge.TextAlign_equals_impl0(textAlign, ComposeGraphics.textAlignLeft())) {
            return 0.0F;
        }
        if (ComposeTextUnitReflectBridge.TextAlign_equals_impl0(textAlign, ComposeGraphics.textAlignRight())) {
            return 1.0F;
        }
        if (ComposeTextUnitReflectBridge.TextAlign_equals_impl0(textAlign, ComposeGraphics.textAlignCenter())) {
            return 0.5F;
        }
        if (ComposeTextUnitReflectBridge.TextAlign_equals_impl0(textAlign, ComposeGraphics.textAlignEnd())) {
            return isParagraphRtl ? 0.0F : 1.0F;
        }
        return isParagraphRtl ? 1.0F : 0.0F;
    }

    private static void applyEllipsisToLine(NebulaPlatformParagraph paragraph, MeasuredLine line, float indent) {
        int probeIndex = RangesKt.coerceAtMost(
                RangesKt.coerceAtLeast(line.getCurrentCounter() - 1, line.getCounter()),
                paragraph.label.length() - 1
        );
        Integer runIndexObj = ArraysKt.getOrNull(paragraph.fontMetrics.getCharRunIndices(), probeIndex);
        if (runIndexObj == null) {
            return;
        }
        StyledTextRun styleRun = (StyledTextRun) CollectionsKt.getOrNull(
                paragraph.fontMetrics.getStyleRuns(),
                runIndexObj.intValue()
        );
        if (styleRun == null) {
            return;
        }
        GlyphVector glyphVector = styleRun.getFontFace()
                .getAwtFont()
                .layoutGlyphVector(
                        FontFace.COMPANION.getFontRenderContext(),
                        NebulaPlatformParagraph.LABEL.toCharArray(),
                        0,
                        NebulaPlatformParagraph.LABEL.length(),
                        0
                );
        float scale = styleRun.getFontSizePx() / 64.0F;
        int numGlyphs = glyphVector.getNumGlyphs();
        float[] glyphPositions = glyphVector.getGlyphPositions(0, numGlyphs + 1, null);
        float ellipsisWidth = glyphPositions[numGlyphs * 2] * scale;
        float maxContentWidth = Math.abs(paragraph.getWidth()) <= Float.MAX_VALUE
                ? paragraph.getWidth() - indent
                : Float.POSITIVE_INFINITY;
        int truncatedEnd = findEllipsisBreakOffset(paragraph, line, ellipsisWidth, maxContentWidth);
        line.setPrimaryCounter(truncatedEnd);
        line.setTargetThreshold(ellipsisWidth);
        line.setGlyphRun(buildEllipsisGlyphRun(styleRun, glyphVector, glyphPositions, numGlyphs, scale));
        line.setTextStyleRun(styleRun);
    }

    private static int findEllipsisBreakOffset(
            NebulaPlatformParagraph paragraph,
            MeasuredLine line,
            float ellipsisWidth,
            float maxContentWidth
    ) {
        BreakIterator charIterator = BreakIterator.getCharacterInstance();
        charIterator.setText(paragraph.label);
        int cutOffset = line.getCounter();
        float usedWidth = 0.0F;
        for (int next = charIterator.following(line.getCounter());
                next != -1 && next <= line.getCurrentCounter();
                next = charIterator.next()) {
            usedWidth += paragraph.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsNow(cutOffset, next);
            if (usedWidth + ellipsisWidth > maxContentWidth) {
                break;
            }
            cutOffset = next;
        }
        return paragraph.nebulaParagraphIntrinsics.resolveParagraphIntrinsics(line.getCounter(), cutOffset);
    }

    private static GlyphRun buildEllipsisGlyphRun(
            StyledTextRun styleRun,
            GlyphVector glyphVector,
            float[] glyphPositions,
            int numGlyphs,
            float scale
    ) {
        float[] xOffsets = new float[numGlyphs];
        int[] glyphIds = new int[numGlyphs];
        float[] yOffsets = new float[numGlyphs];
        for (int i = 0; i < numGlyphs; i++) {
            xOffsets[i] = glyphPositions[i * 2] * scale;
            glyphIds[i] = glyphVector.getGlyphCode(i);
        }
        float embolden = styleRun.isSyntheticBold() ? 0.035F : 0.0F;
        float skewX = styleRun.isSyntheticItalic() ? -0.25F : 0.0F;
        return new GlyphRun(
                styleRun.getFontFace(),
                styleRun.getFontSizePx(),
                glyphIds,
                xOffsets,
                yOffsets,
                numGlyphs,
                embolden,
                skewX
        );
    }

    private static List<IntRange> collectClusters(NebulaPlatformParagraph paragraph, int start, int end) {
        List<IntRange> clusters = new ArrayList<>();
        int[] clusterStarts = paragraph.fontMetrics.getClusterStarts();
        int cursor = start;
        while (cursor < end) {
            int next = cursor + 1;
            while (next < end && clusterStarts[next] == clusterStarts[cursor] && clusterStarts[next] != next) {
                next++;
            }
            clusters.add(RangesKt.until(cursor, next));
            cursor = next;
        }
        return clusters;
    }

    private static List<TextSpanRange> collectVisualRuns(NebulaPlatformParagraph paragraph, int start, int end) {
        if (end <= start) {
            return CollectionsKt.emptyList();
        }
        Bidi bidi = paragraph.fontMetrics.getBidi();
        if (bidi == null) {
            return CollectionsKt.listOf(new TextSpanRange(start, end, false));
        }
        Bidi lineBidi = bidi.createLineBidi(start, end);
        int runCount = lineBidi.countRuns();
        List<TextSpanRange> runs = new ArrayList<>(runCount);
        for (int i = 0; i < runCount; i++) {
            BidiRun visualRun = lineBidi.getVisualRun(i);
            runs.add(new TextSpanRange(start + visualRun.getStart(), start + visualRun.getLimit(), visualRun.isOddRun()));
        }
        return runs;
    }

    static void buildPositionedRuns(NebulaPlatformParagraph paragraph) {
        for (Object item : paragraph.entries) {
            MeasuredLine line = (MeasuredLine) item;
            ArrayList<PositionedGlyphRun> lineRuns = new ArrayList<>();
            paragraph.activeEntries.add(lineRuns);
            appendLineShapedRuns(paragraph, line, lineRuns);
            appendLineEllipsisRun(line, lineRuns);
        }
    }

    private static void appendLineShapedRuns(
            NebulaPlatformParagraph paragraph,
            MeasuredLine line,
            List<PositionedGlyphRun> lineRuns
    ) {
        for (Object runObj : paragraph.fontMetrics.getShapedRuns()) {
            ShapedGlyphRun shapedRun = (ShapedGlyphRun) runObj;
            StyledTextRun styleSpan = shapedRun.getStyleSpan();
            if (styleSpan.getEndIndex() <= line.getCounter()
                    || styleSpan.getStartIndex() >= line.getPrimaryCounter()
                    || styleSpan.getPlaceholder() != null) {
                continue;
            }
            PositionedGlyphRun positioned = buildPositionedShapedRun(paragraph, line, shapedRun, styleSpan);
            if (positioned != null) {
                lineRuns.add(positioned);
            }
        }
    }

    private static PositionedGlyphRun buildPositionedShapedRun(
            NebulaPlatformParagraph paragraph,
            MeasuredLine line,
            ShapedGlyphRun shapedRun,
            StyledTextRun styleSpan
    ) {
        int[] glyphCodes = shapedRun.getGlyphCodes();
        int[] charIndices = shapedRun.getCharIndices();
        List<Integer> matchingIndices = new ArrayList<>();
        for (int idx = 0; idx < glyphCodes.length; idx++) {
            int charIdx = charIndices[idx];
            if (charIdx >= line.getCounter() && charIdx < line.getPrimaryCounter()) {
                matchingIndices.add(idx);
            }
        }
        if (matchingIndices.isEmpty()) {
            return null;
        }
        int count = matchingIndices.size();
        float baselineY = line.getCurrentThreshold() + styleSpan.getBaselineShiftPx();
        int[] ids = new int[count];
        float[] xPos = new float[count];
        float[] yPos = new float[count];
        for (int i = 0; i < count; i++) {
            int srcIdx = matchingIndices.get(i);
            ids[i] = glyphCodes[srcIdx];
            xPos[i] = paragraph.scaleArray[charIndices[srcIdx]] + shapedRun.getXOffsets()[srcIdx];
            yPos[i] = baselineY + shapedRun.getYOffsets()[srcIdx];
        }
        float minX = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        int spanStart = Math.max(styleSpan.getStartIndex(), line.getCounter());
        int spanEnd = Math.min(styleSpan.getEndIndex(), line.getPrimaryCounter());
        for (int c = spanStart; c < spanEnd; c++) {
            minX = Math.min(minX, paragraph.scaleArray[c]);
            maxX = Math.max(maxX, paragraph.activeScaleArray[c]);
        }
        float embolden = styleSpan.isSyntheticBold() ? 0.035F : 0.0F;
        float skewX = styleSpan.isSyntheticItalic() ? -0.25F : 0.0F;
        GlyphRun glyphRun = new GlyphRun(
                styleSpan.getFontFace(),
                styleSpan.getFontSizePx(),
                ids,
                xPos,
                yPos,
                ids.length,
                embolden,
                skewX
        );
        return new PositionedGlyphRun(styleSpan, glyphRun, minX, maxX, baselineY);
    }

    private static void appendLineEllipsisRun(MeasuredLine line, List<PositionedGlyphRun> lineRuns) {
        GlyphRun glyphRun = line.getGlyphRun();
        StyledTextRun styleRun = line.getTextStyleRun();
        if (glyphRun == null || styleRun == null) {
            return;
        }
        float baselineY = line.getCurrentThreshold() + styleRun.getBaselineShiftPx();
        int glyphCount = glyphRun.getGlyphCount();
        float[] xPos = new float[glyphCount];
        float[] yPos = new float[glyphCount];
        for (int i = 0; i < glyphCount; i++) {
            xPos[i] = line.getPendingThreshold() + glyphRun.getXPositions()[i];
            yPos[i] = baselineY;
        }
        GlyphRun positionedEllipsis = new GlyphRun(
                glyphRun.getFont(),
                glyphRun.getFontSize(),
                glyphRun.getGlyphIds(),
                xPos,
                yPos,
                glyphCount,
                glyphRun.getEmboldenStrength(),
                glyphRun.getSkewX()
        );
        float startX = line.getPendingThreshold();
        float endX = startX + line.getTargetThreshold();
        lineRuns.add(new PositionedGlyphRun(styleRun, positionedEllipsis, startX, endX, baselineY));
    }
}
