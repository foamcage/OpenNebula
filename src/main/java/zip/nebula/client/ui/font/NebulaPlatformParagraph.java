package zip.nebula.client.ui.font;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.graphics.drawscope.DrawStyle;
import androidx.compose.ui.text.AnnotatedString.Range;
import androidx.compose.ui.text.Placeholder;
import androidx.compose.ui.text.PlaceholderVerticalAlign;
import androidx.compose.ui.text.PlatformParagraph;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.TextGranularity;
import androidx.compose.ui.text.TextInclusionStrategy;
import androidx.compose.ui.text.TextRange;
import androidx.compose.ui.text.TextRangeKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.LineHeightStyle;
import androidx.compose.ui.text.style.LineHeightStyle.Trim;
import androidx.compose.ui.text.style.ResolvedTextDirection;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.text.style.TextIndent;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import com.ibm.icu.text.Bidi;
import com.ibm.icu.text.BidiRun;
import com.ibm.icu.text.BreakIterator;
import java.awt.font.GlyphVector;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PlatformParagraphAdapter;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.canvas.NebulaPath;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class NebulaPlatformParagraph extends PlatformParagraphAdapter {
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
   public static final String LABEL;

   private float resolvePlatformParagraph(float floatVal) {
      return Math.abs(this.getWidth()) <= Float.MAX_VALUE ? RangesKt.coerceIn(floatVal, 0.0F, this.getWidth()) : floatVal;
   }

   private void handleCanvas(Canvas canvas, long longVal, androidx.compose.ui.graphics.Brush brush, float floatVal, Shadow shadow, TextDecoration textDecoration, int idx) {
      if (canvas instanceof NebulaCanvasBase) {
         NebulaCanvasBase nebulaCanvasBase = (canvas instanceof NebulaCanvasBase ? (NebulaCanvasBase)canvas : null);
         float width = this.getWidth();
         float height = this.getHeight();
         int index = 0;
         long val = (long)Float.floatToRawIntBits(width);
         long val2 = (long)Float.floatToRawIntBits(height);
         long val3 = ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L);
         Iterator it = this.activeEntries.iterator();
         int index2 = 0;

         while (it.hasNext()) {
            index = index2++;
            ArrayList list = (ArrayList)it.next();
            NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)this.entries.get(index);

            for (NebulaPlatformParagraph.PositionedGlyphRun positionedGlyphRun : ((Iterable<NebulaPlatformParagraph.PositionedGlyphRun>)(list))) {
               SpanStyle spanStyle = positionedGlyphRun.getTextStyleRun().getSpanStyle();
               if (!ComposeGraphics.colorEquals(ComposeTextUnitReflectBridge.SpanStyle_getBackground_0d7_KjU(spanStyle), ComposeGraphics.colorUnspecified())
                  && ComposeGraphics.colorAlpha(ComposeTextUnitReflectBridge.SpanStyle_getBackground_0d7_KjU(spanStyle)) > 0.0F) {
                  this.handleNebulaPaint(this.nebulaPaint);
                  this.nebulaPaint.setColor_8_81llA(ComposeTextUnitReflectBridge.SpanStyle_getBackground_0d7_KjU(spanStyle));
                  nebulaCanvasBase.drawRect(positionedGlyphRun.getThreshold(), measuredLine.getThreshold(), positionedGlyphRun.getActiveThreshold(), measuredLine.getActiveThreshold(), this.nebulaPaint);
               }

               Shadow shadow2 = positionedGlyphRun.getTextStyleRun().getShadow();
               if (shadow2 == null) {
                  shadow2 = shadow;
                  if (shadow == null) {
                     shadow2 = spanStyle.getShadow();
                  }
               }

               Shadow shadow3 = shadow2;
               if (shadow3 != null && ComposeGraphics.colorAlpha(ComposeGraphicsReflectBridge.Shadow_getColor_0d7_KjU_2(shadow3)) > 0.0F) {
                  this.handleNebulaPaint(this.nebulaPaint);
                  this.nebulaPaint.setColor_8_81llA(ComposeGraphicsReflectBridge.Shadow_getColor_0d7_KjU_2(shadow3));
                  this.nebulaPaint.setBlendMode_s9anfk8(idx);
                  if (shadow3.getBlurRadius() > 0.0F) {
                     this.nebulaPaint.setStrokeStyle(new NebulaBlurFilter(shadow3.getBlurRadius()));
                  }

                  GlyphRun glyphRun = positionedGlyphRun.getGlyphRun();
                  long val4 = ComposeGraphicsReflectBridge.Shadow_getOffset_F1C5BW0(shadow3);
                  int index3 = (int)(val4 >> 32);
                  float amount = Float.intBitsToFloat(index3);
                  val4 = ComposeGraphicsReflectBridge.Shadow_getOffset_F1C5BW0(shadow3);
                  index3 = (int)(val4 & 4294967295L);
                  nebulaCanvasBase.drawGlyphRun(glyphRun, amount, Float.intBitsToFloat(index3), this.nebulaPaint);
               }

               this.handleTextStyleRun(positionedGlyphRun.getTextStyleRun(), longVal, brush, floatVal, val3, idx);
               nebulaCanvasBase.drawGlyphRun(positionedGlyphRun.getGlyphRun(), 0.0F, 0.0F, this.nebulaPaint);
               TextDecoration textDecoration2 = positionedGlyphRun.getTextStyleRun().getTextDecoration();
               if (textDecoration2 == null) {
                  textDecoration2 = textDecoration;
                  if (textDecoration == null) {
                     textDecoration2 = spanStyle.getTextDecoration();
                  }
               }

               TextDecoration textDecoration3 = textDecoration2;
               if (textDecoration3 != null) {
                  this.handleNebulaCanvasBase(nebulaCanvasBase, positionedGlyphRun, textDecoration3);
               }
            }
         }
      }
   }

   @Override
   public Rect getBoundingBox(int idx) {
      int index = RangesKt.coerceIn(idx, 0, Math.max(this.label.length() - 1, 0));
      NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)this.entries.get(this.getLineForOffset(index));
      return this.label.length() == 0
         ? new Rect(measuredLine.getLatestThreshold(), measuredLine.getThreshold(), measuredLine.getLatestThreshold(), measuredLine.getActiveThreshold())
         : new Rect(this.scaleArray[index], measuredLine.getThreshold(), this.activeScaleArray[index], measuredLine.getActiveThreshold());
   }

   @Override
   public int getLineCount() {
      return this.entries.size();
   }

   @Override
   public float getHorizontalPosition(int idx, boolean flag) {
      return this.resolvePlatformParagraph(idx, flag);
   }

   private void handleTextStyleRun(StyledTextRun styledTextRun, long longVal, androidx.compose.ui.graphics.Brush brush, float floatVal, long longVal2, int idx) {
      this.handleNebulaPaint(this.nebulaPaint);
      this.nebulaPaint.setBlendMode_s9anfk8(idx);
      SpanStyle spanStyle = styledTextRun.getSpanStyle();
      androidx.compose.ui.graphics.Brush brush2 = styledTextRun.hasExplicitSpanColor() ? spanStyle.getBrush() : null;
      long val = styledTextRun.hasExplicitSpanColor()
         ? ComposeTextUnitReflectBridge.SpanStyle_getColor_0d7_KjU(spanStyle)
         : ComposeGraphics.colorUnspecified();
      if (brush2 != null) {
         ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(brush2, longVal2, this.nebulaPaint, Float.isNaN(spanStyle.getAlpha()) ? 1.0F : spanStyle.getAlpha());
      } else if (!ComposeGraphics.colorEquals(val, ComposeGraphics.colorUnspecified())) {
         this.nebulaPaint.setColor_8_81llA(val);
      } else if (brush != null) {
         ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(brush, longVal2, this.nebulaPaint, Float.isNaN(floatVal) ? 1.0F : floatVal);
      } else if (!ComposeGraphics.colorEquals(longVal, ComposeGraphics.colorUnspecified())) {
         this.nebulaPaint.setColor_8_81llA(longVal);
      } else if (spanStyle.getBrush() != null) {
         ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(spanStyle.getBrush(), longVal2, this.nebulaPaint, Float.isNaN(spanStyle.getAlpha()) ? 1.0F : spanStyle.getAlpha());
      } else if (!ComposeGraphics.colorEquals(ComposeTextUnitReflectBridge.SpanStyle_getColor_0d7_KjU(spanStyle), ComposeGraphics.colorUnspecified())) {
         this.nebulaPaint.setColor_8_81llA(ComposeTextUnitReflectBridge.SpanStyle_getColor_0d7_KjU(spanStyle));
      } else {
         this.nebulaPaint.setColor_8_81llA(ComposeGraphics.colorBlack());
      }
   }

   private void handleNebulaCanvasBase(NebulaCanvasBase nebulaCanvasBase, NebulaPlatformParagraph.PositionedGlyphRun positionedGlyphRun, TextDecoration textDecoration) {
      FontFace fontFace = positionedGlyphRun.getTextStyleRun().getFontFace();
      float fontSizePx = positionedGlyphRun.getTextStyleRun().getFontSizePx();
      if (textDecoration.contains(TextDecoration.Companion.getUnderline())) {
         float amount = positionedGlyphRun.getCurrentThreshold() + fontFace.getAlternateFactor() * fontSizePx;
         nebulaCanvasBase.drawRect(positionedGlyphRun.getThreshold(), amount, positionedGlyphRun.getActiveThreshold(), amount + fontFace.getFallbackFactor() * fontSizePx, this.nebulaPaint);
      }

      if (textDecoration.contains(TextDecoration.Companion.getLineThrough())) {
         float amount2 = positionedGlyphRun.getCurrentThreshold() + fontFace.getExtendedFactor() * fontSizePx;
         nebulaCanvasBase.drawRect(positionedGlyphRun.getThreshold(), amount2, positionedGlyphRun.getActiveThreshold(), amount2 + fontFace.getInternalFactor() * fontSizePx, this.nebulaPaint);
      }
   }

   private void updatePlatformParagraph() {
      for (NebulaPlatformParagraph.MeasuredLine measuredLine : ((Iterable<NebulaPlatformParagraph.MeasuredLine>)(this.entries))) {
         ArrayList list = new ArrayList();
         this.activeEntries.add(list);

         for (ShapedGlyphRun shapedGlyphRun : ((Iterable<ShapedGlyphRun>)(this.fontMetrics.getShapedRuns()))) {
            StyledTextRun styleSpan = shapedGlyphRun.getStyleSpan();
            if (styleSpan.getEndIndex() > measuredLine.getCounter() && styleSpan.getStartIndex() < measuredLine.getPrimaryCounter() && styleSpan.getPlaceholder() == null) {
               ArrayList list2 = new ArrayList();
               int idx = 0;

               for (int i = shapedGlyphRun.getGlyphCodes().length; idx < i; idx++) {
                  int index = shapedGlyphRun.getCharIndices()[idx];
                  if (index >= measuredLine.getCounter() && index < measuredLine.getPrimaryCounter()) {
                     list2.add(idx);
                  }
               }

               if (!list2.isEmpty()) {
                  float amount = measuredLine.getCurrentThreshold() + styleSpan.getBaselineShiftPx();
                  int index2 = 0;
                  int count = list2.size();

                  int[] idxs;
                  for (idxs = new int[count]; index2 < count; index2++) {
                     idxs[index2] = shapedGlyphRun.getGlyphCodes()[((Number)list2.get(index2)).intValue()];
                  }

                  count = 0;
                  int count2 = list2.size();

                  float[] floatVals;
                  for (floatVals = new float[count2]; count < count2; count++) {
                     floatVals[count] = this.scaleArray[shapedGlyphRun.getCharIndices()[((Number)list2.get(count)).intValue()]]
                        + shapedGlyphRun.getXOffsets()[((Number)list2.get(count)).intValue()];
                  }

                  int index3 = 0;
                  int count3 = list2.size();

                  float[] floatVals2;
                  for (floatVals2 = new float[count3]; index3 < count3; index3++) {
                     floatVals2[index3] = amount + shapedGlyphRun.getYOffsets()[((Number)list2.get(index3)).intValue()];
                  }

                  float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;
                  float NEGATIVE_INFINITY = Float.NEGATIVE_INFINITY;
                  int index4 = Math.max(styleSpan.getStartIndex(), measuredLine.getCounter());

                  for (int j = Math.min(styleSpan.getEndIndex(), measuredLine.getPrimaryCounter()); index4 < j; index4++) {
                     POSITIVE_INFINITY = Math.min(POSITIVE_INFINITY, this.scaleArray[index4]);
                     NEGATIVE_INFINITY = Math.max(NEGATIVE_INFINITY, this.activeScaleArray[index4]);
                  }

                  list.add(
                     new NebulaPlatformParagraph.PositionedGlyphRun(
                        styleSpan,
                        new GlyphRun(
                           styleSpan.getFontFace(),
                           styleSpan.getFontSizePx(),
                           idxs,
                           floatVals,
                           floatVals2,
                           idxs.length,
                           styleSpan.isSyntheticBold() ? 0.035F : 0.0F,
                           styleSpan.isSyntheticItalic() ? -0.25F : 0.0F
                        ),
                        POSITIVE_INFINITY,
                        NEGATIVE_INFINITY,
                        amount
                     )
                  );
               }
            }
         }

         GlyphRun glyphRun = measuredLine.getGlyphRun();
         StyledTextRun textStyleRun = measuredLine.getTextStyleRun();
         if (glyphRun != null && textStyleRun != null) {
            float amount2 = measuredLine.getCurrentThreshold() + textStyleRun.getBaselineShiftPx();
            int index5 = 0;
            int glyphCount = glyphRun.getGlyphCount();

            float[] floatVals3;
            for (floatVals3 = new float[glyphCount]; index5 < glyphCount; index5++) {
               floatVals3[index5] = measuredLine.getPendingThreshold() + glyphRun.getXPositions()[index5];
            }

            Collection collection = list;
            FontFace font = glyphRun.getFont();
            float fontSize = glyphRun.getFontSize();
            int[] glyphIds = glyphRun.getGlyphIds();
            glyphCount = 0;
            int glyphCount2 = glyphRun.getGlyphCount();
            float[] floatVals4 = new float[glyphCount2];
            int[] idxs2 = glyphIds;
            float amount3 = fontSize;

            FontFace fontFace;
            for (fontFace = font; glyphCount < glyphCount2; glyphCount++) {
               floatVals4[glyphCount] = amount2;
            }

            int glyphCount3 = glyphRun.getGlyphCount();
            float skewX = glyphRun.getSkewX();
            float emboldenStrength = glyphRun.getEmboldenStrength();
            int index6 = glyphCount3;
            GlyphRun glyphRun2 = new GlyphRun(fontFace, amount3, idxs2, floatVals3, floatVals4, index6, emboldenStrength, skewX);
            float amount4 = measuredLine.getPendingThreshold() + measuredLine.getTargetThreshold();
            float pendingThreshold = measuredLine.getPendingThreshold();
            GlyphRun glyphRun3 = glyphRun2;
            collection.add(new NebulaPlatformParagraph.PositionedGlyphRun(textStyleRun, glyphRun3, pendingThreshold, amount4, amount2));
         }
      }
   }

   private int resolvePlatformParagraph(int idx, int offset, float floatVal) {
      float amount = 0.0F;
      int index = idx;

      while (index < offset) {
         int index2 = index + Character.charCount(this.label.codePointAt(index));
         float amount2 = this.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsNow(index, index2);
         if (amount + amount2 > floatVal && index > idx) {
            break;
         }

         amount += amount2;
         index = index2;
      }

      return index;
   }

   private float resolvePlatformParagraphAlt(boolean flag) {
      TextIndent textIndent = this.textStyle.getTextIndent();
      if (textIndent == null) {
         return 0.0F;
      } else {
         TextIndent textIndent2 = textIndent;
         return GlyphShaper.INSTANCE
            .resolveFactor(
               flag ? ComposeTextUnitReflectBridge.TextIndent_getFirstLine_XSAIIZE(textIndent2) : ComposeTextUnitReflectBridge.TextIndent_getRestLine_XSAIIZE(textIndent2),
               this.nebulaParagraphIntrinsics.getThreshold(),
               this.density
            );
      }
   }

   private void handleNebulaPaint(NebulaPaint nebulaPaint2) {
      nebulaPaint2.setColor_8_81llA(ComposeGraphics.colorBlack());
      nebulaPaint2.setBlendMode_s9anfk8(ComposeGraphics.blendModeSrcOver());
      nebulaPaint2.setShader(null);
      nebulaPaint2.setColorFilter(null);
      nebulaPaint2.setStyle_k9PVt8s(ComposeGraphicsReflectBridge.PaintingStyle$Companion_getFill_TiuSbCo(PaintingStyle.Companion));
      nebulaPaint2.setStrokeStyle(null);
   }

   private float resolvePlatformParagraph(int idx, boolean flag) {
      int index = RangesKt.coerceIn(idx, 0, this.label.length());
      NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)this.entries.get(this.getLineForOffset(index));
      if (index > measuredLine.getPrimaryCounter()) {
         if (index < measuredLine.getMeasuredLine()) {
            return measuredLine.isPrimaryActive() ? this.activeScaleArray[index] : this.scaleArray[index];
         } else {
            return measuredLine.getInitialThreshold();
         }
      } else if (measuredLine.getPrimaryCounter() == measuredLine.getCounter()) {
         return measuredLine.getLatestThreshold();
      } else if (index == measuredLine.getPrimaryCounter()) {
         int index2 = measuredLine.getPrimaryCounter() - 1;
         if (!flag && this.fontMetrics.isCharRtl(index2) != measuredLine.isPrimaryActive()) {
            return this.fontMetrics.isCharRtl(index2) ? this.scaleArray[index2] : this.activeScaleArray[index2];
         } else {
            return measuredLine.getPreviousThreshold();
         }
      } else {
         float amount = this.fontMetrics.isCharRtl(index) ? this.activeScaleArray[index] : this.scaleArray[index];
         if (index == measuredLine.getCounter() && this.fontMetrics.isCharRtl(index) != measuredLine.isPrimaryActive()) {
            return flag ? measuredLine.getLatestThreshold() : amount;
         } else if (index > measuredLine.getCounter() && this.fontMetrics.isCharRtl(index) != this.fontMetrics.isCharRtl(index - 1)) {
            int index3 = index - 1;
            float amount2 = this.fontMetrics.isCharRtl(index3) ? this.scaleArray[index3] : this.activeScaleArray[index3];
            boolean matched = this.fontMetrics.isCharRtl(index3) == measuredLine.isPrimaryActive();
            return flag == matched ? amount2 : amount;
         } else {
            return amount;
         }
      }
   }

   @Override
   public float getLineWidth(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getNextThreshold() - ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getCachedThreshold();
   }

   private void handleMeasuredLine(NebulaPlatformParagraph.MeasuredLine measuredLine, float floatVal) {
      Integer orNull = ArraysKt.getOrNull(
         this.fontMetrics.getCharRunIndices(), RangesKt.coerceAtMost(RangesKt.coerceAtLeast(measuredLine.getCurrentCounter() - 1, measuredLine.getCounter()), this.label.length() - 1)
      );
      if (orNull != null) {
         int idx = orNull.intValue();
         StyledTextRun orNull2 = (StyledTextRun)CollectionsKt.getOrNull(this.fontMetrics.getStyleRuns(), idx);
         if (orNull2 != null) {
            StyledTextRun styledTextRun = orNull2;
            GlyphVector glyphVector = styledTextRun.getFontFace()
               .getAwtFont()
               .layoutGlyphVector(FontFace.COMPANION.getFontRenderContext(), LABEL.toCharArray(), 0, LABEL.length(), 0);
            float amount = styledTextRun.getFontSizePx() / 64.0F;
            idx = glyphVector.getNumGlyphs();
            float[] glyphPositions = glyphVector.getGlyphPositions(0, idx + 1, null);
            float amount2 = glyphPositions[idx * 2] * amount;
            float amount3 = Math.abs(this.getWidth()) <= Float.MAX_VALUE ? this.getWidth() - floatVal : Float.POSITIVE_INFINITY;
            BreakIterator characterInstance = BreakIterator.getCharacterInstance();
            characterInstance.setText(this.label);
            int counter2 = measuredLine.getCounter();
            float amount4 = 0.0F;

            for (int i = characterInstance.following(measuredLine.getCounter()); i != -1 && i <= measuredLine.getCurrentCounter(); i = characterInstance.next()) {
               amount4 += this.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsNow(counter2, i);
               if (amount4 + amount2 > amount3) {
                  break;
               }

               counter2 = i;
            }

            counter2 = this.nebulaParagraphIntrinsics.resolveParagraphIntrinsics(measuredLine.getCounter(), counter2);
            measuredLine.setPrimaryCounter(counter2);
            measuredLine.setTargetThreshold(amount2);
            int index = 0;

            float[] floatVals;
            for (floatVals = new float[idx]; index < idx; index++) {
               floatVals[index] = glyphPositions[index * 2] * amount;
            }

            FontFace fontFace = styledTextRun.getFontFace();
            float fontSizePx = styledTextRun.getFontSizePx();
            index = 0;
            int[] idxs = new int[idx];
            float amount5 = fontSizePx;

            FontFace fontFace2;
            for (fontFace2 = fontFace; index < idx; index++) {
               idxs[index] = glyphVector.getGlyphCode(index);
            }

            float[] floatVals2 = new float[idx];
            float amount6 = styledTextRun.isSyntheticBold() ? 0.035F : 0.0F;
            float amount7 = styledTextRun.isSyntheticItalic() ? -0.25F : 0.0F;
            float amount8 = amount6;
            float[] floatVals3 = floatVals2;
            measuredLine.setGlyphRun(new GlyphRun(fontFace2, amount5, idxs, floatVals, floatVals3, idx, amount8, amount7));
            measuredLine.setTextStyleRun(styledTextRun);
            return;
         }
      }
   }

   private void recordBreakIterator(int idx, int offset, float floatVal, BreakIterator breakIterator) {
      int index = idx;
      if (idx == offset) {
         this.entries.add(new NebulaPlatformParagraph.MeasuredLine(idx, offset, offset, false));
      } else {
         while (index < offset) {
            float amount = floatVal - this.resolvePlatformParagraphAlt(this.entries.isEmpty());
            int index2 = -1;

            for (int i = breakIterator.following(index); i != -1 && i <= offset && !(this.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsSafe(index, i) > amount); i = breakIterator.next()) {
               index2 = i;
               if (i == offset) {
                  break;
               }
            }

            int index3 = index2 > index ? index2 : this.resolvePlatformParagraph(index, offset, amount);
            this.entries.add(new NebulaPlatformParagraph.MeasuredLine(index, index3, this.nebulaParagraphIntrinsics.resolveParagraphIntrinsics(index, index3), false));
            index = index3;
         }
      }
   }

   private void handlePlatformParagraph(float floatVal) {
      BreakIterator lineInstance = BreakIterator.getLineInstance();
      lineInstance.setText(this.label);
      int idx = 0;

      while (true) {
         int index = KotlinReflectBridge.StringsKt_indexOf$default(this.label, '\n', idx, false, 4, null);
         int index2 = index < 0 ? this.label.length() : index;
         this.recordBreakIterator(idx, index2, floatVal, lineInstance);
         if (index2 >= this.label.length()) {
            break;
         }

         NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)CollectionsKt.last(this.entries);
         this.entries.set(this.entries.size() - 1, new NebulaPlatformParagraph.MeasuredLine(measuredLine.getCounter(), index2 + 1, measuredLine.getCurrentCounter(), true));
         idx = index2 + 1;
         if (idx == this.label.length()) {
            this.entries.add(new NebulaPlatformParagraph.MeasuredLine(idx, idx, idx, false));
            break;
         }
      }

      if (this.entries.isEmpty()) {
         this.entries.add(new NebulaPlatformParagraph.MeasuredLine(0, 0, 0, false));
      }

      int count = this.entries.size();
      int counter2 = this.counter;
      if ((1 <= counter2) && (counter2 < count)) {
         this.active = true;

         while (this.entries.size() > this.counter) {
            this.entries.remove(this.entries.size() - 1);
         }

         if (ComposeTextUnitReflectBridge.TextOverflow_equals_impl0(this.activeCounter, ComposeGraphics.textOverflowEllipsis())) {
            NebulaPlatformParagraph.MeasuredLine measuredLine2 = (NebulaPlatformParagraph.MeasuredLine)CollectionsKt.last(this.entries);
            NebulaPlatformParagraph.MeasuredLine measuredLine3;
            if (measuredLine2.isActive()) {
               measuredLine3 = measuredLine2;
            } else {
               int index3 = KotlinReflectBridge.StringsKt_indexOf$default(this.label, '\n', measuredLine2.getCounter(), false, 4, null);
               int index4 = index3 < 0 ? this.label.length() : index3;
               measuredLine3 = new NebulaPlatformParagraph.MeasuredLine(measuredLine2.getCounter(), index4, this.nebulaParagraphIntrinsics.resolveParagraphIntrinsics(measuredLine2.getCounter(), index4), false);
            }

            NebulaPlatformParagraph.MeasuredLine measuredLine4 = measuredLine3;
            measuredLine4.setCurrentActive(true);
            this.entries.set(this.entries.size() - 1, measuredLine4);
         }
      }
   }

   @Override
   public float getLineTop(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getThreshold();
   }

   @Override
   public int getLineEnd(int idx, boolean flag) {
      NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx);
      return flag ? measuredLine.getCurrentCounter() : (measuredLine.isCurrentActive() ? measuredLine.getCurrentCounter() : measuredLine.getActiveCounter());
   }

   @Override
   public float getLastBaseline() {
      return ((NebulaPlatformParagraph.MeasuredLine)CollectionsKt.last(this.entries)).getCurrentThreshold();
   }

   @Override
   public float getFirstBaseline() {
      return ((NebulaPlatformParagraph.MeasuredLine)CollectionsKt.first(this.entries)).getCurrentThreshold();
   }

   public int getOffsetForPosition_k_4lQ0M(long longVal) {
      boolean flag = false;
      int idx = (int)(longVal & 4294967295L);
      NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)this.entries.get(this.getLineForVerticalPosition(Float.intBitsToFloat(idx)));
      int index = !measuredLine.isActive() && measuredLine != CollectionsKt.last(this.entries) ? measuredLine.getPrimaryCounter() : measuredLine.getMeasuredLine();
      if (index == measuredLine.getCounter()) {
         return measuredLine.getCounter();
      } else {
         int counter2 = measuredLine.getCounter();
         float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;

         for (int i = measuredLine.getCounter(); i < index; i = this.resolvePlatformParagraphAlt(i, index)) {
            int index2 = (int)(longVal >> 32);
            float amount;
            if (Float.intBitsToFloat(index2) < this.scaleArray[i]) {
               amount = this.scaleArray[i];
               index2 = (int)(longVal >> 32);
               amount -= Float.intBitsToFloat(index2);
            } else {
               index2 = (int)(longVal >> 32);
               if (Float.intBitsToFloat(index2) > this.activeScaleArray[i]) {
                  index2 = (int)(longVal >> 32);
                  amount = Float.intBitsToFloat(index2) - this.activeScaleArray[i];
               } else {
                  amount = 0.0F;
               }
            }

            float amount2 = amount;
            if (amount2 < POSITIVE_INFINITY) {
               POSITIVE_INFINITY = amount2;
               counter2 = i;
            }
         }

         float amount3 = (this.scaleArray[counter2] + this.activeScaleArray[counter2]) / 2.0F;
         int index3 = (int)(longVal >> 32);
         boolean matched = Float.intBitsToFloat(index3) < amount3;
         flag = this.fontMetrics.isCharRtl(counter2) ? !matched : matched;
         return flag ? counter2 : this.resolvePlatformParagraphAlt(counter2, index);
      }
   }

   @Override
   public List getPlaceholderRects() {
      Iterable items = this.nebulaParagraphIntrinsics.getItems();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

      for (Object item : items) {
         Range range = (Range)item;
         Iterable entries2 = this.entries;
         Iterator it = entries2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item2 = it.next();
            NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)item2;
            if (range.getStart() >= measuredLine.getCounter() && range.getStart() < Math.max(measuredLine.getPrimaryCounter(), measuredLine.getCounter() + 1)) {
               obj = item2;
               break;
            }
         }

         obj = (NebulaPlatformParagraph.MeasuredLine)obj;
         if ((NebulaPlatformParagraph.MeasuredLine)obj == null) {
            obj = null;
         } else {
            NebulaPlatformParagraph.MeasuredLine measuredLine2 = (NebulaPlatformParagraph.MeasuredLine)obj;
            if (range.getStart() >= measuredLine2.getPrimaryCounter()) {
               obj = null;
            } else {
               Iterable placeholderRuns = this.fontMetrics.getPlaceholderRuns();
               Iterator it2 = placeholderRuns.iterator();

               obj = null;
               while (it2.hasNext()) {
                     Object item3 = it2.next();
                     StyledTextRun styledTextRun = (StyledTextRun)item3;
                     if (styledTextRun.getStartIndex() != range.getStart()) {
                        continue;
                     }

                     obj = item3;
                     break;
                  }

               obj = (StyledTextRun)obj;
               if ((StyledTextRun)obj == null) {
                  obj = null;
               } else {
                  StyledTextRun styledTextRun2 = (StyledTextRun)obj;
                  float amount = GlyphShaper.INSTANCE
                     .resolveFactor(ComposeTextUnitReflectBridge.Placeholder_getWidth_XSAIIZE((Placeholder)range.getItem()), styledTextRun2.getFontSizePx(), this.density);
                  float amount2 = GlyphShaper.INSTANCE
                     .resolveFactor(ComposeTextUnitReflectBridge.Placeholder_getHeight_XSAIIZE((Placeholder)range.getItem()), styledTextRun2.getFontSizePx(), this.density);
                  float amount3 = this.scaleArray[range.getStart()];
                  int idx = ComposeTextUnitReflectBridge.Placeholder_getPlaceholderVerticalAlign_J6kI3mc((Placeholder)range.getItem());
                  float amount4 = ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                        idx, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getAboveBaseline_J6kI3mc(PlaceholderVerticalAlign.Companion)
                     )
                     ? measuredLine2.getCurrentThreshold() - amount2
                     : (
                        ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                              idx, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTop_J6kI3mc(PlaceholderVerticalAlign.Companion)
                           )
                           ? measuredLine2.getCurrentThreshold() - measuredLine2.getPrimaryThreshold()
                           : (
                              ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                                    idx, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getBottom_J6kI3mc(PlaceholderVerticalAlign.Companion)
                                 )
                                 ? measuredLine2.getCurrentThreshold() + measuredLine2.getSecondaryThreshold() - amount2
                                 : (
                                    ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                                          idx, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextTop_J6kI3mc(PlaceholderVerticalAlign.Companion)
                                       )
                                       ? measuredLine2.getCurrentThreshold() - styledTextRun2.getFontFace().getFactor() * styledTextRun2.getFontSizePx()
                                       : (
                                          ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                                                idx,
                                                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextBottom_J6kI3mc(PlaceholderVerticalAlign.Companion)
                                             )
                                             ? measuredLine2.getCurrentThreshold() + styledTextRun2.getFontFace().getPrimaryFactor() * styledTextRun2.getFontSizePx() - amount2
                                             : (
                                                ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                                                      idx,
                                                      ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextCenter_J6kI3mc(
                                                         PlaceholderVerticalAlign.Companion
                                                      )
                                                   )
                                                   ? measuredLine2.getCurrentThreshold()
                                                      + (styledTextRun2.getFontFace().getPrimaryFactor() - styledTextRun2.getFontFace().getFactor()) * styledTextRun2.getFontSizePx() / 2.0F
                                                      - amount2 / 2.0F
                                                   : measuredLine2.getCurrentThreshold() + (measuredLine2.getSecondaryThreshold() - measuredLine2.getPrimaryThreshold()) / 2.0F - amount2 / 2.0F
                                             )
                                       )
                                 )
                           )
                     );
                  obj = new Rect(amount3, amount4, amount3 + amount, amount4 + amount2);
               }
            }
         }

         list.add(obj);
      }

      return (List)list;
   }

   @Override
   public float getLineLeft(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getCachedThreshold();
   }

   @Override
   public float getLineRight(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getNextThreshold();
   }

   public void paint_RPmYEkk(Canvas canvas, long longVal, Shadow shadow, TextDecoration textDecoration) {
      this.paint_LG529CI(canvas, longVal, shadow, textDecoration, null, ComposeGraphics.blendModeSrcOver());
   }

   public long getWordBoundary__jx7JFs(int idx) {
      BreakIterator wordInstance = BreakIterator.getWordInstance();
      wordInstance.setText(this.label);
      int index = RangesKt.coerceIn(idx, 0, this.label.length());
      int index2 = wordInstance.isBoundary(index) ? index : RangesKt.coerceAtLeast(wordInstance.preceding(index), 0);
      int index3 = wordInstance.following(index);
      int index4 = index3 == -1 ? this.label.length() : index3;
      return TextRangeKt.TextRange(index2, index4);
   }

   @Override
   public boolean isLineEllipsized(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).isCurrentActive();
   }

   @Override
   public ResolvedTextDirection getParagraphDirection(int idx) {
      return this.fontMetrics.isParagraphRtl(idx) ? ResolvedTextDirection.Rtl : ResolvedTextDirection.Ltr;
   }

   @Override
   public float getLineDescent(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getSecondaryThreshold();
   }

   @Override
   public Path getPathForRange(int idx, int offset) {
      NebulaPath nebulaPath = new NebulaPath();
      if (idx >= offset) {
         return nebulaPath;
      } else {
         for (NebulaPlatformParagraph.MeasuredLine measuredLine : ((Iterable<NebulaPlatformParagraph.MeasuredLine>)(this.entries))) {
            int index = Math.max(idx, measuredLine.getCounter());
            int index2 = Math.min(offset, measuredLine.getMeasuredLine());
            if (index < index2) {
               Iterable iterable = RangesKt.until(index, index2);
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
               Iterator it = iterable.iterator();

               while (it.hasNext()) {
                  int index3 = ((IntIterator)it).nextInt();
                  list.add(TuplesKt.to(this.scaleArray[index3], this.activeScaleArray[index3]));
               }

               iterable = (List)list;
               List list2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpFirst = (Float)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, (Float)cmpPair.getFirst());
      }));
               float amount = KotlinReflectBridge.unboxFloat(((Pair)list2.get(0)).getFirst());
               float amount2 = KotlinReflectBridge.unboxFloat(((Pair)list2.get(0)).getSecond());

               for (Pair pair : ((Iterable<kotlin.Pair>)(CollectionsKt.drop(list2, 1)))) {
                  float amount3 = KotlinReflectBridge.unboxFloat(pair.component1());
                  float amount4 = KotlinReflectBridge.unboxFloat(pair.component2());
                  if (amount3 > amount2 + 0.01F) {
                     nebulaPath.addRect(new Rect(amount, measuredLine.getThreshold(), amount2, measuredLine.getActiveThreshold()));
                     amount = amount3;
                  }

                  amount2 = Math.max(amount2, amount4);
               }

               nebulaPath.addRect(new Rect(amount, measuredLine.getThreshold(), amount2, measuredLine.getActiveThreshold()));
            }
         }

         return nebulaPath;
      }
   }

   @Override
   public float getLineBaseline(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getCurrentThreshold();
   }

   public void paint_hn5TExg(Canvas canvas, androidx.compose.ui.graphics.Brush brush, float floatVal, Shadow shadow, TextDecoration textDecoration, DrawStyle drawStyle, int idx) {
      this.handleCanvas(canvas, ComposeGraphics.colorUnspecified(), brush, floatVal, shadow, textDecoration, idx);
   }

   @Override
   public int getLineForVerticalPosition(float floatVal) {
      int idx = 0;

      for (int i = this.entries.size(); idx < i; idx++) {
         if (floatVal < ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getActiveThreshold()) {
            return idx;
         }
      }

      return this.entries.size() - 1;
   }

   @Override
   public int getLineForOffset(int idx) {
      int index = 0;

      for (int i = this.entries.size(); index < i; index++) {
         if (idx < ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(index)).getActiveCounter()) {
            return index;
         }
      }

      return this.entries.size() - 1;
   }

   @Override
   public float getLineAscent(int idx) {
      return -((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getPrimaryThreshold();
   }

   @Override
   public int getLineStart(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getCounter();
   }

   @Override
   public float getLineBottom(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getActiveThreshold();
   }

   @Override
   public ResolvedTextDirection getBidiRunDirection(int idx) {
      int index = RangesKt.coerceIn(idx, 0, Math.max(this.label.length() - 1, 0));
      return this.label.length() == 0
         ? this.getParagraphDirection(0)
         : (this.fontMetrics.isCharRtl(index) ? ResolvedTextDirection.Rtl : ResolvedTextDirection.Ltr);
   }

   @Override
   public Rect getCursorRect(int idx) {
      int index = RangesKt.coerceIn(idx, 0, this.label.length());
      NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)this.entries.get(this.getLineForOffset(index));
      float amount = this.resolvePlatformParagraph(index, true);
      return new Rect(amount, measuredLine.getThreshold(), amount, measuredLine.getActiveThreshold());
   }

   public void fillBoundingBoxes_8ffj60Q(long longVal, float[] floatVals, int idx) {
      int index = idx;
      int index2 = ComposeTextUnitReflectBridge.TextRange_getMin_impl(longVal);

      for (int i = ComposeTextUnitReflectBridge.TextRange_getMax_impl(longVal); index2 < i; index2++) {
         Rect boundingBox = this.getBoundingBox(index2);
         floatVals[index++] = boundingBox.getLeft();
         floatVals[index++] = boundingBox.getTop();
         floatVals[index++] = boundingBox.getRight();
         floatVals[index++] = boundingBox.getBottom();
      }
   }

   public long getRangeForRect_8_6BmAI(Rect rect, int idx, TextInclusionStrategy textInclusionStrategy) {
      int index = -1;
      int index2 = -1;
      int index3 = 0;

      for (int i = this.label.length(); index3 < i; index3++) {
         if (textInclusionStrategy.isIncluded(this.getBoundingBox(index3), rect)) {
            if (index < 0) {
               index = index3;
            }

            index2 = index3 + 1;
         }
      }

      if (index < 0) {
         return ComposeTextUnitReflectBridge.TextRange$Companion_getZero_d9O1mEE(TextRange.Companion);
      } else {
         if (ComposeTextUnitReflectBridge.TextGranularity_equals_impl0(idx, ComposeTextUnitReflectBridge.TextGranularity$Companion_getWord_DRrd7Zo(TextGranularity.Companion))) {
            index = ComposeTextUnitReflectBridge.TextRange_getStart_impl(this.getWordBoundary__jx7JFs(index));
            index2 = ComposeTextUnitReflectBridge.TextRange_getEnd_impl(this.getWordBoundary__jx7JFs(index2 - 1));
         }

         return TextRangeKt.TextRange(index, index2);
      }
   }

   public void paint_LG529CI(Canvas canvas, long longVal, Shadow shadow, TextDecoration textDecoration, DrawStyle drawStyle, int idx) {
      this.handleCanvas(canvas, longVal, null, Float.NaN, shadow, textDecoration, idx);
   }

   @Override
   public boolean getDidExceedMaxLines() {
      return this.active;
   }

   @Override
   public float getMaxIntrinsicWidth() {
      return this.nebulaParagraphIntrinsics.getMaxIntrinsicWidth();
   }

   @Override
   public float getMinIntrinsicWidth() {
      return this.nebulaParagraphIntrinsics.getMinIntrinsicWidth();
   }

   public NebulaPlatformParagraph(NebulaParagraphIntrinsics nebulaParagraphIntrinsics2, int counter2, int activeCounter2, long longVal) {
      this.nebulaParagraphIntrinsics = nebulaParagraphIntrinsics2;
      this.counter = counter2;
      this.activeCounter = activeCounter2;
      this.label = this.nebulaParagraphIntrinsics.getLabel();
      this.fontMetrics = this.nebulaParagraphIntrinsics.getFontMetrics();
      this.textStyle = this.nebulaParagraphIntrinsics.getTextStyle();
      this.density = this.nebulaParagraphIntrinsics.getDensity();
      this.entries = new ArrayList();
      this.scaleArray = new float[this.label.length()];
      this.activeScaleArray = new float[this.label.length()];
      this.activeEntries = new ArrayList();
      float amount = ComposeTextUnitReflectBridge.Constraints_getHasBoundedWidth_impl(longVal)
         ? (float)ComposeUnits.constraintsMaxWidth(longVal)
         : Float.POSITIVE_INFINITY;
      this.handlePlatformParagraph(amount);
      NebulaPlatformParagraph nebulaPlatformParagraph = this;
      float amount2;
      if (Math.abs(amount) <= Float.MAX_VALUE) {
         amount2 = amount;
      } else {
         Iterable entries2 = this.entries;
         Iterator it = entries2.iterator();
         Float amount3;
         if (!it.hasNext()) {
            amount3 = null;
         } else {
            NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)it.next();
            float amount4 = measuredLine.getNextThreshold() - measuredLine.getCachedThreshold();

            while (it.hasNext()) {
               NebulaPlatformParagraph.MeasuredLine measuredLine2 = (NebulaPlatformParagraph.MeasuredLine)it.next();
               float amount5 = measuredLine2.getNextThreshold() - measuredLine2.getCachedThreshold();
               amount4 = Math.max(amount4, amount5);
            }

            amount3 = amount4;
         }

         nebulaPlatformParagraph = this;
         amount2 = amount3 != null ? amount3 : 0.0F;
      }

      nebulaPlatformParagraph.threshold = amount2;
      this.updatePlatformParagraphNow();
      this.updatePlatformParagraphSafe();
      this.updatePlatformParagraph();
      this.nebulaPaint = new NebulaPaint();
   }

   public NebulaPlatformParagraph(NebulaParagraphIntrinsics nebulaParagraphIntrinsics2, int idx, int index, long longVal, DefaultConstructorMarker defaultMarker) {
      this(nebulaParagraphIntrinsics2, idx, index, longVal);
   }

   static {
      short shortVal = 8230;
      LABEL = String.valueOf((char)shortVal);
   }

   private List collectItems(int idx, int offset) {
      ArrayList list = new ArrayList();
      int index = idx;

      while (index < offset) {
         int index2 = index + 1;

         while (index2 < offset && this.fontMetrics.getClusterStarts()[index2] == this.fontMetrics.getClusterStarts()[index] && this.fontMetrics.getClusterStarts()[index2] != index2) {
            index2++;
         }

         list.add(RangesKt.until(index, index2));
         index = index2;
      }

      return list;
   }

   private void updatePlatformParagraphNow() {
      long val = ComposeTextUnitReflectBridge.TextStyle_getLineHeight_XSAIIZE(this.textStyle);
      int idx = 0;
      float amount = ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(val) == 0L
         ? Float.NaN
         : GlyphShaper.INSTANCE.resolveFactor(val, this.nebulaParagraphIntrinsics.getThreshold(), this.density);
      LineHeightStyle lineHeightStyle = this.textStyle.getLineHeightStyle();
      if (lineHeightStyle == null) {
         lineHeightStyle = LineHeightStyle.Companion.getDefault();
      }

      LineHeightStyle lineHeightStyle2 = lineHeightStyle;
      float amount2 = 0.0F;
      Iterator it = this.entries.iterator();
      idx = 0;

      while (it.hasNext()) {
         int index = idx++;
         NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)it.next();
         float amount3 = 0.0F;
         float amount4 = 0.0F;
         float amount5 = 0.0F;
         boolean flag = false;
         int index2 = RangesKt.coerceAtMost(Math.max(measuredLine.getCurrentCounter(), measuredLine.getCounter() + 1), this.label.length());

         for (int i = measuredLine.getCounter(); i < index2; i++) {
            StyledTextRun orNull = (StyledTextRun)CollectionsKt.getOrNull(this.fontMetrics.getStyleRuns(), this.fontMetrics.getCharRunIndices()[i]);
            if (orNull != null) {
               StyledTextRun styledTextRun = orNull;
               flag = true;
               if (styledTextRun.getPlaceholder() != null) {
                  float amount6 = GlyphShaper.INSTANCE
                     .resolveFactor(ComposeTextUnitReflectBridge.Placeholder_getHeight_XSAIIZE(styledTextRun.getPlaceholder()), styledTextRun.getFontSizePx(), this.density);
                  int index3 = ComposeTextUnitReflectBridge.Placeholder_getPlaceholderVerticalAlign_J6kI3mc(styledTextRun.getPlaceholder());
                  if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                     index3, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getAboveBaseline_J6kI3mc(PlaceholderVerticalAlign.Companion)
                  )) {
                     amount3 = Math.max(amount3, amount6);
                  } else if (ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                        index3, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTop_J6kI3mc(PlaceholderVerticalAlign.Companion)
                     )
                     || ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                        index3, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextTop_J6kI3mc(PlaceholderVerticalAlign.Companion)
                     )) {
                     amount4 = Math.max(amount4, amount6 - amount3);
                  } else if (!ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                        index3, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getBottom_J6kI3mc(PlaceholderVerticalAlign.Companion)
                     )
                     && !ComposeTextUnitReflectBridge.PlaceholderVerticalAlign_equals_impl0(
                        index3, ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextBottom_J6kI3mc(PlaceholderVerticalAlign.Companion)
                     )) {
                     float amount7 = amount6 / 2.0F;
                     amount3 = Math.max(amount3, amount7);
                     amount4 = Math.max(amount4, amount7);
                  } else {
                     amount3 = Math.max(amount3, amount6 - amount4);
                  }
               } else {
                  amount3 = Math.max(amount3, styledTextRun.getFontFace().getFactor() * styledTextRun.getFontSizePx() - styledTextRun.getBaselineShiftPx());
                  amount4 = Math.max(amount4, styledTextRun.getFontFace().getPrimaryFactor() * styledTextRun.getFontSizePx() + styledTextRun.getBaselineShiftPx());
                  amount5 = Math.max(amount5, styledTextRun.getFontFace().getSecondaryFactor() * styledTextRun.getFontSizePx());
               }
            }
         }

         if (!flag) {
            FontFace fontFace = this.nebulaParagraphIntrinsics.getFontFace();
            amount3 = fontFace.getFactor() * this.nebulaParagraphIntrinsics.getThreshold();
            amount4 = fontFace.getPrimaryFactor() * this.nebulaParagraphIntrinsics.getThreshold();
            amount5 = fontFace.getSecondaryFactor() * this.nebulaParagraphIntrinsics.getThreshold();
         }

         float amount8 = amount5 / 2.0F;
         float amount9 = amount5 - amount5 / 2.0F;
         if (!Float.isNaN(amount)) {
            float amount10 = amount3 + amount4;
            float amount11 = ComposeTextUnitReflectBridge.LineHeightStyle$Mode_equals_impl0(
                  ComposeTextUnitReflectBridge.LineHeightStyle_getMode_lzQqcRY(lineHeightStyle2),
                  ComposeTextUnitReflectBridge.LineHeightStyle$Mode$Companion_getMinimum_lzQqcRY(androidx.compose.ui.text.style.LineHeightStyle.Mode.Companion)
               )
               ? Math.max(amount, amount10)
               : amount;
            float amount12 = amount11 - amount10;
            float amount13 = ComposeTextUnitReflectBridge.LineHeightStyle_getAlignment_PIaL0Z0(lineHeightStyle2);
            amount8 = amount13 < 0.0F ? (amount10 > 0.0F ? amount12 * amount3 / amount10 : amount12 / 2.0F) : amount12 * amount13;
            amount9 = amount12 - amount8;
            int index4 = ComposeTextUnitReflectBridge.LineHeightStyle_getTrim_EVpEnUU(lineHeightStyle2);
            if (index == 0
               && (
                  ComposeTextUnitReflectBridge.LineHeightStyle$Trim_equals_impl0(
                        index4, ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getFirstLineTop_EVpEnUU(Trim.Companion)
                     )
                     || ComposeTextUnitReflectBridge.LineHeightStyle$Trim_equals_impl0(
                        index4, ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getBoth_EVpEnUU(Trim.Companion)
                     )
               )) {
               amount8 = 0.0F;
            }

            if (index == this.entries.size() - 1
               && (
                  ComposeTextUnitReflectBridge.LineHeightStyle$Trim_equals_impl0(
                        index4, ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getLastLineBottom_EVpEnUU(Trim.Companion)
                     )
                     || ComposeTextUnitReflectBridge.LineHeightStyle$Trim_equals_impl0(
                        index4, ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getBoth_EVpEnUU(Trim.Companion)
                     )
               )) {
               amount9 = 0.0F;
            }
         }

         measuredLine.setPrimaryThreshold(amount3);
         measuredLine.setSecondaryThreshold(amount4);
         measuredLine.setThreshold(amount2);
         measuredLine.setCurrentThreshold(amount2 + amount8 + amount3);
         measuredLine.setActiveThreshold(measuredLine.getCurrentThreshold() + amount4 + amount9);
         amount2 = measuredLine.getActiveThreshold();
      }

      this.activeThreshold = amount2;
   }

   private void updatePlatformParagraphSafe() {
      Iterator it = this.entries.iterator();
      int idx = 0;

      while (it.hasNext()) {
         int index = idx++;
         NebulaPlatformParagraph.MeasuredLine measuredLine = (NebulaPlatformParagraph.MeasuredLine)it.next();
         boolean isParagraphRtl = this.fontMetrics.isParagraphRtl(measuredLine.getCounter());
         measuredLine.setPrimaryActive(isParagraphRtl);
         float amount = this.resolvePlatformParagraphAlt(index == 0);
         if (measuredLine.isCurrentActive()) {
            this.handleMeasuredLine(measuredLine, amount);
         }

         boolean flag = ComposeTextUnitReflectBridge.TextAlign_equals_impl0(
               ComposeTextUnitReflectBridge.TextStyle_getTextAlign_e0LSkKk(this.textStyle), ComposeTextUnitReflectBridge.TextAlign$Companion_getJustify_e0LSkKk(TextAlign.Companion)
            )
            && !measuredLine.isActive()
            && index < this.entries.size() - 1;
         int index2;
         if (!flag) {
            index2 = 0;
         } else {
            Iterable iterable = RangesKt.until(measuredLine.getCounter(), measuredLine.getCurrentCounter());
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               index2 = 0;
            } else {
               int index3 = 0;
               Iterator it2 = iterable.iterator();

               while (it2.hasNext()) {
                  int index4 = ((IntIterator)it2).nextInt();
                  if (this.label.charAt(index4) == ' ') {
                     if (++index3 < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index2 = index3;
            }
         }

         int index5 = index2;
         float amount2 = this.nebulaParagraphIntrinsics.resolveParagraphIntrinsicsNow(measuredLine.getCounter(), measuredLine.getPrimaryCounter()) + measuredLine.getTargetThreshold();
         float amount3 = Math.abs(this.getWidth()) <= Float.MAX_VALUE ? this.getWidth() - amount - amount2 : 0.0F;
         float amount4 = index5 > 0 && amount3 > 0.0F ? amount3 / (float)index5 : 0.0F;
         int index6 = ComposeTextUnitReflectBridge.TextStyle_getTextAlign_e0LSkKk(this.textStyle);
         float amount5 = ComposeTextUnitReflectBridge.TextAlign_equals_impl0(index6, ComposeGraphics.textAlignLeft())
            ? 0.0F
            : (
               ComposeTextUnitReflectBridge.TextAlign_equals_impl0(index6, ComposeGraphics.textAlignRight())
                  ? 1.0F
                  : (
                     ComposeTextUnitReflectBridge.TextAlign_equals_impl0(index6, ComposeGraphics.textAlignCenter())
                        ? 0.5F
                        : (
                           ComposeTextUnitReflectBridge.TextAlign_equals_impl0(index6, ComposeGraphics.textAlignEnd())
                              ? (isParagraphRtl ? 0.0F : 1.0F)
                              : (isParagraphRtl ? 1.0F : 0.0F)
                        )
                  )
            );
         float amount6 = (isParagraphRtl ? 0.0F : amount) + (index5 > 0 ? 0.0F : Math.max(0.0F, amount3) * amount5);
         float amount7 = amount6;
         if (isParagraphRtl && measuredLine.getTargetThreshold() > 0.0F) {
            measuredLine.setPendingThreshold(amount6);
            amount7 = amount6 + measuredLine.getTargetThreshold();
         }

         float amount8 = amount7;

         for (NebulaPlatformParagraph.TextSpanRange textSpanRange : ((Iterable<NebulaPlatformParagraph.TextSpanRange>)(this.collectItemsNow(measuredLine.getCounter(), measuredLine.getPrimaryCounter())))) {
            List list = this.collectItems(textSpanRange.getCounter(), textSpanRange.getActiveCounter());
            if (textSpanRange.isActive()) {
               CollectionsKt.reverse(list);
            }

            for (IntRange intRange : ((Iterable<kotlin.ranges.IntRange>)(list))) {
               float amount9 = this.fontMetrics.getCharAdvances()[intRange.getFirst()];
               if (this.label.charAt(intRange.getFirst()) == ' ') {
                  amount9 += amount4;
               }

               int first = intRange.getFirst();
               int last = intRange.getLast();
               for (; first <= last; first++) {
                     this.scaleArray[first] = amount7;
                     this.activeScaleArray[first] = amount7 + amount9;
               }

               amount7 += amount9;
            }
         }

         float amount10 = amount7;
         if (!isParagraphRtl && measuredLine.getTargetThreshold() > 0.0F) {
            measuredLine.setPendingThreshold(amount7);
            amount7 += measuredLine.getTargetThreshold();
         }

         measuredLine.setCachedThreshold(amount6);
         measuredLine.setNextThreshold(amount7);
         measuredLine.setLatestThreshold(isParagraphRtl ? amount10 : amount8);
         measuredLine.setPreviousThreshold(isParagraphRtl ? amount8 : amount10);
         float previousThreshold = measuredLine.getPreviousThreshold();
         int primaryCounter = measuredLine.getPrimaryCounter();

         for (int i = measuredLine.getMeasuredLine(); primaryCounter < i; primaryCounter++) {
            float amount11 = previousThreshold;
            previousThreshold = isParagraphRtl ? previousThreshold - this.fontMetrics.getCharAdvances()[primaryCounter] : previousThreshold + this.fontMetrics.getCharAdvances()[primaryCounter];
            this.scaleArray[primaryCounter] = this.resolvePlatformParagraph(Math.min(amount11, previousThreshold));
            this.activeScaleArray[primaryCounter] = this.resolvePlatformParagraph(Math.max(amount11, previousThreshold));
         }

         measuredLine.setInitialThreshold(this.resolvePlatformParagraph(previousThreshold));
         primaryCounter = Math.max(measuredLine.getPrimaryCounter(), measuredLine.getMeasuredLine());

         for (int j = measuredLine.getActiveCounter(); primaryCounter < j; primaryCounter++) {
            this.scaleArray[primaryCounter] = measuredLine.getInitialThreshold();
            this.activeScaleArray[primaryCounter] = measuredLine.getInitialThreshold();
         }
      }
   }

   private List collectItemsNow(int idx, int offset) {
      if (offset <= idx) {
         return CollectionsKt.emptyList();
      } else {
         Bidi bidi = this.fontMetrics.getBidi();
         if (bidi == null) {
            return CollectionsKt.listOf(new NebulaPlatformParagraph.TextSpanRange(idx, offset, false));
         } else {
            Bidi bidi2 = bidi;
            Bidi bidi3 = bidi2.createLineBidi(idx, offset);
            int index = bidi3.countRuns();
            ArrayList list = new ArrayList(index);

            for (int i = 0; i < index; i++) {
               BidiRun visualRun = bidi3.getVisualRun(i);
               list.add(new NebulaPlatformParagraph.TextSpanRange(idx + visualRun.getStart(), idx + visualRun.getLimit(), visualRun.isOddRun()));
            }

            return list;
         }
      }
   }

   private int resolvePlatformParagraphAlt(int idx, int offset) {
      int index = idx + 1;

      while (index < offset && this.fontMetrics.getClusterStarts()[index] == idx) {
         index++;
      }

      return index;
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
   public float getLineHeight(int idx) {
      return ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getActiveThreshold() - ((NebulaPlatformParagraph.MeasuredLine)this.entries.get(idx)).getThreshold();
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

      public final boolean isActive() {
         return this.active;
      }

      public final float getNextThreshold() {
         return this.nextThreshold;
      }

      public final void setCurrentThreshold(float currentThreshold2) {
         this.currentThreshold = currentThreshold2;
      }

      public final void setPrimaryCounter(int primaryCounter2) {
         this.primaryCounter = primaryCounter2;
      }

      public final void setSecondaryThreshold(float secondaryThreshold2) {
         this.secondaryThreshold = secondaryThreshold2;
      }

      public final void setActiveThreshold(float activeThreshold2) {
         this.activeThreshold = activeThreshold2;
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

      public final void setPendingThreshold(float pendingThreshold2) {
         this.pendingThreshold = pendingThreshold2;
      }

      public final float getSecondaryThreshold() {
         return this.secondaryThreshold;
      }

      public final float getTargetThreshold() {
         return this.targetThreshold;
      }

      public final void setNextThreshold(float nextThreshold2) {
         this.nextThreshold = nextThreshold2;
      }

      public final void setInitialThreshold(float initialThreshold2) {
         this.initialThreshold = initialThreshold2;
      }

      public final void setPrimaryThreshold(float primaryThreshold2) {
         this.primaryThreshold = primaryThreshold2;
      }

      public final void setPrimaryActive(boolean primaryActive2) {
         this.primaryActive = primaryActive2;
      }

      public final void setLatestThreshold(float latestThreshold2) {
         this.latestThreshold = latestThreshold2;
      }

      public final int getCurrentCounter() {
         return this.currentCounter;
      }

      public final void setCachedThreshold(float cachedThreshold2) {
         this.cachedThreshold = cachedThreshold2;
      }

      public final boolean isPrimaryActive() {
         return this.primaryActive;
      }

      public final float getPendingThreshold() {
         return this.pendingThreshold;
      }

      public final int getMeasuredLine() {
         return this.currentActive ? this.primaryCounter : (this.active ? this.activeCounter - 1 : this.activeCounter);
      }

      public final float getPreviousThreshold() {
         return this.previousThreshold;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final void setCurrentActive(boolean currentActive2) {
         this.currentActive = currentActive2;
      }

      public final void setPreviousThreshold(float previousThreshold2) {
         this.previousThreshold = previousThreshold2;
      }

      public final float getLatestThreshold() {
         return this.latestThreshold;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public MeasuredLine(int counter2, int activeCounter2, int currentCounter2, boolean active2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.currentCounter = currentCounter2;
         this.active = active2;
         this.primaryCounter = this.currentCounter;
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

      public final void setThreshold(float threshold2) {
         this.threshold = threshold2;
      }

      public final StyledTextRun getTextStyleRun() {
         return this.textStyleRun;
      }

      public final void setTargetThreshold(float targetThreshold2) {
         this.targetThreshold = targetThreshold2;
      }

      public final void setGlyphRun(GlyphRun glyphRun2) {
         this.glyphRun = glyphRun2;
      }

      public final void setTextStyleRun(StyledTextRun textStyleRun2) {
         this.textStyleRun = textStyleRun2;
      }

      public final float getCachedThreshold() {
         return this.cachedThreshold;
      }
   }


   public static final class TextSpanRange {
      public final int counter;
      public final int activeCounter;
      public final boolean active;

      public final int getCounter() {
         return this.counter;
      }

      public TextSpanRange(int counter2, int activeCounter2, boolean active2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.active = active2;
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

      public final float getThreshold() {
         return this.threshold;
      }

      public final float getCurrentThreshold() {
         return this.currentThreshold;
      }

      public PositionedGlyphRun(StyledTextRun textStyleRun2, GlyphRun glyphRun2, float threshold2, float activeThreshold2, float currentThreshold2) {
         this.textStyleRun = textStyleRun2;
         this.glyphRun = glyphRun2;
         this.threshold = threshold2;
         this.activeThreshold = activeThreshold2;
         this.currentThreshold = currentThreshold2;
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
