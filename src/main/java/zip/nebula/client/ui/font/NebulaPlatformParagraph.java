package zip.nebula.client.ui.font;

import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.graphics.drawscope.DrawStyle;
import androidx.compose.ui.text.TextInclusionStrategy;
import androidx.compose.ui.text.TextRangeKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.ResolvedTextDirection;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.unit.Density;
import com.ibm.icu.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PlatformParagraphAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;

public final class NebulaPlatformParagraph extends PlatformParagraphAdapter {
    public static final String LABEL = String.valueOf((char) 8230);

    public final NebulaParagraphIntrinsics nebulaParagraphIntrinsics;
    public final int counter;
    public final int activeCounter;
    public final String label;
    public final ShapedTextLayout fontMetrics;
    public final TextStyle textStyle;
    public final Density density;
    public final ArrayList entries;
    public final float[] scaleArray;
    public final float[] activeScaleArray;
    public final ArrayList activeEntries;
    public float threshold;
    public float activeThreshold;
    public boolean active;
    public final NebulaPaint nebulaPaint;

    public NebulaPlatformParagraph(
            NebulaParagraphIntrinsics intrinsics,
            int maxLines,
            int overflow,
            long constraints
    ) {
        this.nebulaParagraphIntrinsics = intrinsics;
        this.counter = maxLines;
        this.activeCounter = overflow;
        this.label = this.nebulaParagraphIntrinsics.getLabel();
        this.fontMetrics = this.nebulaParagraphIntrinsics.getFontMetrics();
        this.textStyle = this.nebulaParagraphIntrinsics.getTextStyle();
        this.density = this.nebulaParagraphIntrinsics.getDensity();
        this.entries = new ArrayList();
        this.scaleArray = new float[this.label.length()];
        this.activeScaleArray = new float[this.label.length()];
        this.activeEntries = new ArrayList();
        float constrainedWidth = ComposeTextUnitReflectBridge.Constraints_getHasBoundedWidth_impl(constraints)
                ? (float) ComposeUnits.constraintsMaxWidth(constraints)
                : Float.POSITIVE_INFINITY;
        NebulaParagraphLayoutEngine.breakLines(this, constrainedWidth);
        this.threshold = NebulaParagraphLayoutEngine.computeMaxLineWidth(this, constrainedWidth);
        NebulaParagraphLayoutEngine.computeVerticalMetrics(this);
        NebulaParagraphLayoutEngine.computeHorizontalPositions(this);
        NebulaParagraphLayoutEngine.buildPositionedRuns(this);
        this.nebulaPaint = new NebulaPaint();
    }

    public NebulaPlatformParagraph(
            NebulaParagraphIntrinsics intrinsics,
            int maxLines,
            int overflow,
            long constraints,
            DefaultConstructorMarker defaultMarker
    ) {
        this(intrinsics, maxLines, overflow, constraints);
    }

    float clampToWidth(float value) {
        return Math.abs(this.getWidth()) <= Float.MAX_VALUE
                ? RangesKt.coerceIn(value, 0.0F, this.getWidth())
                : value;
    }

    int nextClusterOffset(int idx, int limit) {
        int next = idx + 1;
        while (next < limit && this.fontMetrics.getClusterStarts()[next] == idx) {
            next++;
        }
        return next;
    }

    @Override
    public float getWidth() {
        return this.threshold;
    }

    @Override
    public float getHeight() {
        return this.activeThreshold;
    }

    @Override
    public float getMaxIntrinsicWidth() {
        return this.nebulaParagraphIntrinsics.getMaxIntrinsicWidth();
    }

    @Override
    public float getMinIntrinsicWidth() {
        return this.nebulaParagraphIntrinsics.getMinIntrinsicWidth();
    }

    @Override
    public boolean getDidExceedMaxLines() {
        return this.active;
    }

    @Override
    public int getLineCount() {
        return this.entries.size();
    }

    @Override
    public float getFirstBaseline() {
        return ((MeasuredLine) CollectionsKt.first(this.entries)).getCurrentThreshold();
    }

    @Override
    public float getLastBaseline() {
        return ((MeasuredLine) CollectionsKt.last(this.entries)).getCurrentThreshold();
    }

    @Override
    public float getLineTop(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).getThreshold();
    }

    @Override
    public float getLineBottom(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).getActiveThreshold();
    }

    @Override
    public float getLineHeight(int lineIndex) {
        MeasuredLine line = (MeasuredLine) this.entries.get(lineIndex);
        return line.getActiveThreshold() - line.getThreshold();
    }

    @Override
    public float getLineLeft(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).getCachedThreshold();
    }

    @Override
    public float getLineRight(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).getNextThreshold();
    }

    @Override
    public float getLineWidth(int lineIndex) {
        MeasuredLine line = (MeasuredLine) this.entries.get(lineIndex);
        return line.getNextThreshold() - line.getCachedThreshold();
    }

    @Override
    public float getLineAscent(int lineIndex) {
        return -((MeasuredLine) this.entries.get(lineIndex)).getPrimaryThreshold();
    }

    @Override
    public float getLineDescent(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).getSecondaryThreshold();
    }

    @Override
    public float getLineBaseline(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).getCurrentThreshold();
    }

    @Override
    public int getLineStart(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).getCounter();
    }

    @Override
    public int getLineEnd(int lineIndex, boolean visibleEnd) {
        MeasuredLine line = (MeasuredLine) this.entries.get(lineIndex);
        if (visibleEnd || line.isCurrentActive()) {
            return line.getCurrentCounter();
        }
        return line.getActiveCounter();
    }

    @Override
    public boolean isLineEllipsized(int lineIndex) {
        return ((MeasuredLine) this.entries.get(lineIndex)).isCurrentActive();
    }

    @Override
    public int getLineForVerticalPosition(float vertical) {
        for (int i = 0; i < this.entries.size(); i++) {
            if (vertical < ((MeasuredLine) this.entries.get(i)).getActiveThreshold()) {
                return i;
            }
        }
        return this.entries.size() - 1;
    }

    @Override
    public int getLineForOffset(int offset) {
        for (int i = 0; i < this.entries.size(); i++) {
            if (offset < ((MeasuredLine) this.entries.get(i)).getActiveCounter()) {
                return i;
            }
        }
        return this.entries.size() - 1;
    }

    @Override
    public float getHorizontalPosition(int offset, boolean usePrimaryDirection) {
        return NebulaParagraphPainter.resolveHorizontalPosition(this, offset, usePrimaryDirection);
    }

    @Override
    public ResolvedTextDirection getParagraphDirection(int offset) {
        return this.fontMetrics.isParagraphRtl(offset) ? ResolvedTextDirection.Rtl : ResolvedTextDirection.Ltr;
    }

    @Override
    public ResolvedTextDirection getBidiRunDirection(int offset) {
        if (this.label.isEmpty()) {
            return this.getParagraphDirection(0);
        }
        int clamped = RangesKt.coerceIn(offset, 0, Math.max(this.label.length() - 1, 0));
        return this.fontMetrics.isCharRtl(clamped) ? ResolvedTextDirection.Rtl : ResolvedTextDirection.Ltr;
    }

    @Override
    public Rect getBoundingBox(int offset) {
        int clamped = RangesKt.coerceIn(offset, 0, Math.max(this.label.length() - 1, 0));
        MeasuredLine line = (MeasuredLine) this.entries.get(this.getLineForOffset(clamped));
        if (this.label.isEmpty()) {
            return new Rect(
                    line.getLatestThreshold(),
                    line.getThreshold(),
                    line.getLatestThreshold(),
                    line.getActiveThreshold()
            );
        }
        return new Rect(
                this.scaleArray[clamped],
                line.getThreshold(),
                this.activeScaleArray[clamped],
                line.getActiveThreshold()
        );
    }

    @Override
    public Rect getCursorRect(int offset) {
        int clamped = RangesKt.coerceIn(offset, 0, this.label.length());
        MeasuredLine line = (MeasuredLine) this.entries.get(this.getLineForOffset(clamped));
        float x = NebulaParagraphPainter.resolveHorizontalPosition(this, clamped, true);
        return new Rect(x, line.getThreshold(), x, line.getActiveThreshold());
    }

    public void fillBoundingBoxes_8ffj60Q(long range, float[] array, int arrayStart) {
        int outIdx = arrayStart;
        int min = ComposeTextUnitReflectBridge.TextRange_getMin_impl(range);
        int max = ComposeTextUnitReflectBridge.TextRange_getMax_impl(range);
        for (int i = min; i < max; i++) {
            Rect box = this.getBoundingBox(i);
            array[outIdx++] = box.getLeft();
            array[outIdx++] = box.getTop();
            array[outIdx++] = box.getRight();
            array[outIdx++] = box.getBottom();
        }
    }

    public long getRangeForRect_8_6BmAI(Rect rect, int granularity, TextInclusionStrategy inclusionStrategy) {
        return NebulaParagraphPainter.computeRangeForRect(this, rect, granularity, inclusionStrategy);
    }

    public int getOffsetForPosition_k_4lQ0M(long position) {
        return NebulaParagraphPainter.getOffsetForPosition(this, position);
    }

    public long getWordBoundary__jx7JFs(int offset) {
        BreakIterator wordInstance = BreakIterator.getWordInstance();
        wordInstance.setText(this.label);
        int clamped = RangesKt.coerceIn(offset, 0, this.label.length());
        int start = wordInstance.isBoundary(clamped)
                ? clamped
                : RangesKt.coerceAtLeast(wordInstance.preceding(clamped), 0);
        int following = wordInstance.following(clamped);
        int end = following == -1 ? this.label.length() : following;
        return TextRangeKt.TextRange(start, end);
    }

    @Override
    public Path getPathForRange(int start, int end) {
        return NebulaParagraphPainter.computePathForRange(this, start, end);
    }

    @Override
    public List getPlaceholderRects() {
        return NebulaParagraphPainter.computePlaceholderRects(this);
    }

    public void paint_RPmYEkk(Canvas canvas, long color, Shadow shadow, TextDecoration textDecoration) {
        this.paint_LG529CI(canvas, color, shadow, textDecoration, null, ComposeGraphics.blendModeSrcOver());
    }

    public void paint_LG529CI(
            Canvas canvas,
            long color,
            Shadow shadow,
            TextDecoration textDecoration,
            DrawStyle drawStyle,
            int blendMode
    ) {
        NebulaParagraphPainter.paintParagraph(
                this,
                canvas,
                color,
                null,
                Float.NaN,
                shadow,
                textDecoration,
                blendMode
        );
    }

    public void paint_hn5TExg(
            Canvas canvas,
            Brush brush,
            float alpha,
            Shadow shadow,
            TextDecoration textDecoration,
            DrawStyle drawStyle,
            int blendMode
    ) {
        NebulaParagraphPainter.paintParagraph(
                this,
                canvas,
                ComposeGraphics.colorUnspecified(),
                brush,
                alpha,
                shadow,
                textDecoration,
                blendMode
        );
    }

    public static final class MeasuredLine {
        public final int counter;
        public final int activeCounter;
        public final int currentCounter;
        public final boolean active;
        public float threshold;
        public float activeThreshold;
        public float currentThreshold;
        public float primaryThreshold;
        public float secondaryThreshold;
        public float cachedThreshold;
        public float nextThreshold;
        public boolean currentActive;
        public GlyphRun glyphRun;
        public StyledTextRun textStyleRun;
        public float pendingThreshold;
        public float targetThreshold;
        public boolean primaryActive;
        public float latestThreshold;
        public float previousThreshold;
        public int primaryCounter;
        public float initialThreshold;

        public MeasuredLine(int counter, int activeCounter, int currentCounter, boolean active) {
            this.counter = counter;
            this.activeCounter = activeCounter;
            this.currentCounter = currentCounter;
            this.active = active;
            this.primaryCounter = this.currentCounter;
        }

        public final boolean isActive() {
            return this.active;
        }

        public final float getNextThreshold() {
            return this.nextThreshold;
        }

        public final void setCurrentThreshold(float value) {
            this.currentThreshold = value;
        }

        public final void setPrimaryCounter(int value) {
            this.primaryCounter = value;
        }

        public final void setSecondaryThreshold(float value) {
            this.secondaryThreshold = value;
        }

        public final void setActiveThreshold(float value) {
            this.activeThreshold = value;
        }

        public final GlyphRun getGlyphRun() {
            return this.glyphRun;
        }

        public final boolean isCurrentActive() {
            return this.currentActive;
        }

        public final float getThreshold() {
            return this.threshold;
        }

        public final void setPendingThreshold(float value) {
            this.pendingThreshold = value;
        }

        public final float getSecondaryThreshold() {
            return this.secondaryThreshold;
        }

        public final float getTargetThreshold() {
            return this.targetThreshold;
        }

        public final void setNextThreshold(float value) {
            this.nextThreshold = value;
        }

        public final void setInitialThreshold(float value) {
            this.initialThreshold = value;
        }

        public final void setPrimaryThreshold(float value) {
            this.primaryThreshold = value;
        }

        public final void setPrimaryActive(boolean value) {
            this.primaryActive = value;
        }

        public final void setLatestThreshold(float value) {
            this.latestThreshold = value;
        }

        public final int getCurrentCounter() {
            return this.currentCounter;
        }

        public final void setCachedThreshold(float value) {
            this.cachedThreshold = value;
        }

        public final boolean isPrimaryActive() {
            return this.primaryActive;
        }

        public final float getPendingThreshold() {
            return this.pendingThreshold;
        }

        public final int getMeasuredLine() {
            if (this.currentActive) {
                return this.primaryCounter;
            }
            return this.active ? this.activeCounter - 1 : this.activeCounter;
        }

        public final float getPreviousThreshold() {
            return this.previousThreshold;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final void setCurrentActive(boolean value) {
            this.currentActive = value;
        }

        public final void setPreviousThreshold(float value) {
            this.previousThreshold = value;
        }

        public final float getLatestThreshold() {
            return this.latestThreshold;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final float getActiveThreshold() {
            return this.activeThreshold;
        }

        public final float getPrimaryThreshold() {
            return this.primaryThreshold;
        }

        public final float getInitialThreshold() {
            return this.initialThreshold;
        }

        public final float getCurrentThreshold() {
            return this.currentThreshold;
        }

        public final int getPrimaryCounter() {
            return this.primaryCounter;
        }

        public final void setThreshold(float value) {
            this.threshold = value;
        }

        public final StyledTextRun getTextStyleRun() {
            return this.textStyleRun;
        }

        public final void setTargetThreshold(float value) {
            this.targetThreshold = value;
        }

        public final void setGlyphRun(GlyphRun value) {
            this.glyphRun = value;
        }

        public final void setTextStyleRun(StyledTextRun value) {
            this.textStyleRun = value;
        }

        public final float getCachedThreshold() {
            return this.cachedThreshold;
        }
    }

    public static final class TextSpanRange {
        public final int counter;
        public final int activeCounter;
        public final boolean active;

        public TextSpanRange(int counter, int activeCounter, boolean active) {
            this.counter = counter;
            this.activeCounter = activeCounter;
            this.active = active;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final boolean isActive() {
            return this.active;
        }
    }

    public static final class PositionedGlyphRun {
        public final StyledTextRun textStyleRun;
        public final GlyphRun glyphRun;
        public final float threshold;
        public final float activeThreshold;
        public final float currentThreshold;

        public PositionedGlyphRun(
                StyledTextRun textStyleRun,
                GlyphRun glyphRun,
                float threshold,
                float activeThreshold,
                float currentThreshold
        ) {
            this.textStyleRun = textStyleRun;
            this.glyphRun = glyphRun;
            this.threshold = threshold;
            this.activeThreshold = activeThreshold;
            this.currentThreshold = currentThreshold;
        }

        public final float getThreshold() {
            return this.threshold;
        }

        public final float getCurrentThreshold() {
            return this.currentThreshold;
        }

        public final StyledTextRun getTextStyleRun() {
            return this.textStyleRun;
        }

        public final GlyphRun getGlyphRun() {
            return this.glyphRun;
        }

        public final float getActiveThreshold() {
            return this.activeThreshold;
        }
    }
}
