package zip.nebula.client.ui.font;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.text.AnnotatedString.Range;
import androidx.compose.ui.text.Placeholder;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily.Resolver;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontSynthesis;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.BaselineShift;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.text.style.TextDirection;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.unit.TextUnitType;
import com.ibm.icu.lang.UCharacter;
import com.ibm.icu.text.Bidi;
import com.ibm.icu.text.BreakIterator;
import java.awt.font.GlyphVector;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class GlyphShaper {
   public static final GlyphShaper INSTANCE = new GlyphShaper();
   public static final IntRange INDEX_RANGE = new IntRange(127995, 127999);
   public static final IntRange PRIMARY_INDEX_RANGE = new IntRange(917536, 917631);
   public static final IntRange SECONDARY_INDEX_RANGE = new IntRange(127462, 127487);

   private ShapedGlyphRun resolveText(String str, StyledTextRun styledTextRun, float[] floatVals, int[] idxs) {
      char[] chs = str.substring(styledTextRun.getStartIndex(), styledTextRun.getEndIndex()).toCharArray();
      int idx = styledTextRun.isRtl() ? 1 : 0;
      GlyphVector glyphVector = styledTextRun.getFontFace().getAwtFont().layoutGlyphVector(FontFace.COMPANION.getFontRenderContext(), chs, 0, chs.length, idx);
      int numGlyphs = glyphVector.getNumGlyphs();
      float amount = styledTextRun.getFontSizePx() / 64.0F;
      float[] glyphPositions = glyphVector.getGlyphPositions(0, numGlyphs + 1, null);
      int[] idxs2 = new int[numGlyphs];
      int[] idxs3 = new int[numGlyphs];
      float[] floatVals2 = new float[numGlyphs];
      float[] floatVals3 = new float[numGlyphs];
      int[] idxs4 = new int[chs.length];
      BreakIterator characterInstance = BreakIterator.getCharacterInstance();
      characterInstance.setText(new String(chs));
      int index = characterInstance.first();

      for (int i = characterInstance.next(); i != -1; i = characterInstance.next()) {
         int index2 = index;

         for (int j = i; index2 < j; index2++) {
            idxs4[index2] = index;
         }

         index = i;
      }

      int index3 = 0;
      int length = chs.length;

      float[] floatVals4;
      for (floatVals4 = new float[length]; index3 < length; index3++) {
         floatVals4[index3] = Float.NaN;
      }

      float[] floatVals5 = floatVals4;

      for (int k = 0; k < numGlyphs; k++) {
         idxs2[k] = glyphVector.getGlyphCode(k);
         length = idxs4[RangesKt.coerceIn(glyphVector.getGlyphCharIndex(k), 0, chs.length - 1)];
         idxs3[k] = length;
         floatVals2[k] = glyphPositions[k * 2] * amount;
         floatVals3[k] = glyphPositions[k * 2 + 1] * amount;
         if (Float.isNaN(floatVals5[length]) || floatVals2[k] < floatVals5[length]) {
            floatVals5[length] = floatVals2[k];
         }
      }

      index3 = 0;
      length = 0;

      for (int m = chs.length; length < m; length++) {
         if (!Float.isNaN(floatVals5[length])) {
            index3 = length;
         }

         idxs[styledTextRun.getStartIndex() + length] = styledTextRun.getStartIndex() + index3;
      }

      Iterable indices = ArraysKt.getIndices(chs);
      Collection list = new ArrayList();
      int index4 = 0;

      for (Object item : indices) {
         int index5 = ((Number)item).intValue();
         if (!Float.isNaN(floatVals5[index5])) {
            list.add(item);
         }
      }

      Iterable iterable = (List)list;
      List list2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         int cmpIdx = ((Number)_cmpA1).intValue();
         Comparable cmpComparable = (floatVals5)[cmpIdx];
         cmpIdx = ((Number)_cmpB1).intValue();
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, (floatVals5)[cmpIdx]);
      }));
      if (!list2.isEmpty()) {
         floatVals5[((Number)list2.get(0)).intValue()] = Math.min(floatVals5[((Number)list2.get(0)).intValue()], 0.0F);
      }

      float amount2 = glyphPositions[numGlyphs * 2] * amount;
      Iterator it = list2.iterator();
      int index6 = 0;

      while (it.hasNext()) {
         int index7 = index6++;
         index4 = ((Number)it.next()).intValue();
         float amount3 = index7 + 1 < list2.size() ? floatVals5[((Number)list2.get(index7 + 1)).intValue()] : amount2;
         floatVals[styledTextRun.getStartIndex() + index4] = amount3 - floatVals5[index4] + styledTextRun.getLetterSpacingPx();
      }

      for (int n = 0; n < numGlyphs; n++) {
         index6 = idxs3[n];
         floatVals2[n] -= floatVals5[index6];
         idxs3[n] = styledTextRun.getStartIndex() + index6;
      }

      return new ShapedGlyphRun(styledTextRun, idxs2, idxs3, floatVals2, floatVals3);
   }

   public final float resolveFactor(long longVal, float floatVal, Density density) {
      long val = ComposeTextUnitReflectBridge.TextUnit_getType_UIouoOA(longVal);
      float amount;
      if (ComposeTextUnitReflectBridge.TextUnitType_equals_impl0(val, ComposeTextUnitReflectBridge.TextUnitType$Companion_getSp_UIouoOA(TextUnitType.Companion))) {
         amount = ComposeTextUnitReflectBridge.Density_toPx__R2X_6o(density, longVal);
      } else {
         amount = ComposeTextUnitReflectBridge.TextUnitType_equals_impl0(val, ComposeTextUnitReflectBridge.TextUnitType$Companion_getEm_UIouoOA(TextUnitType.Companion))
            ? ComposeTextUnitReflectBridge.TextUnit_getValue_impl(longVal) * floatVal
            : 0.0F;
      }

      return amount;
   }

   private boolean hasCount(int idx, int index) {
      if (!UCharacter.hasBinaryProperty(idx, 58) && (index != 65039 || !UCharacter.hasBinaryProperty(idx, 64))) {
         IntRange intRange = SECONDARY_INDEX_RANGE;
         int first = intRange.getFirst();
         if (!(idx <= intRange.getLast()) || (first > idx)) {
            return false;
         }
      }

      return true;
   }

   private boolean isCount(int idx, int index) {
      if (idx != 8205 && idx != 65039 && idx != 8419) {
         IntRange intRange = INDEX_RANGE;
         int first = intRange.getFirst();
         if (!(idx <= intRange.getLast()) || (first > idx)) {
            intRange = PRIMARY_INDEX_RANGE;
            first = intRange.getFirst();
            if ((!(idx <= intRange.getLast()) || (first > idx)) && index != 8205) {
               intRange = SECONDARY_INDEX_RANGE;
               first = intRange.getFirst();
               if ((idx <= intRange.getLast()) && (first <= idx)) {
                  intRange = SECONDARY_INDEX_RANGE;
                  first = intRange.getFirst();
                  if ((index <= intRange.getLast()) && (first <= index)) {
                     return true;
                  }
               }

               return false;
            }
         }
      }

      return true;
   }

   private boolean isTimestamp(long longVal) {
      return !ComposeGraphics.colorEquals(longVal, ComposeGraphics.colorUnspecified());
   }

   private boolean isText(String str) {
      int idx = 0;

      while (idx < str.length()) {
         int index = str.codePointAt(idx);
         if (Character.getDirectionality(index) == 0) {
            return true;
         }

         idx += Character.charCount(index);
      }

      return false;
   }

   public final ShapedTextLayout resolveText(String str, TextStyle textStyle, List list, List list2, Density density, Resolver resolver) {
      SpanStyle spanStyle = textStyle.toSpanStyle();
      Iterable iterable = list;
      Collection list3 = new ArrayList();

      for (Object item : iterable) {
         Range range = (Range)item;
         if (range.getItem() instanceof SpanStyle && range.getStart() < range.getEnd()) {
            list3.add(item);
         }
      }

      List list4 = (List)list3;
      Integer[] intVals = new Integer[]{0, str.length()};
      TreeSet treeSet = SetsKt.sortedSetOf(intVals);

      for (Range range2 : ((Iterable<androidx.compose.ui.text.AnnotatedString.Range>)(list4))) {
         list3 = treeSet;
         list3.add(RangesKt.coerceIn(range2.getStart(), 0, str.length()));
         list3 = treeSet;
         list3.add(RangesKt.coerceIn(range2.getEnd(), 0, str.length()));
      }

      for (Range range3 : ((Iterable<androidx.compose.ui.text.AnnotatedString.Range>)(list2))) {
         list3 = treeSet;
         list3.add(RangesKt.coerceIn(range3.getStart(), 0, str.length()));
         list3 = treeSet;
         list3.add(RangesKt.coerceIn(range3.getEnd(), 0, str.length()));
      }

      Bidi bidi = this.resolveBidi(str, ComposeTextUnitReflectBridge.TextStyle_getTextDirection_s_7X_co(textStyle));
      if (bidi != null) {
         int idx = 1;

         for (int i = str.length(); idx < i; idx++) {
            if (bidi.getLevelAt(idx) != bidi.getLevelAt(idx - 1)) {
               Collection collection = treeSet;
               collection.add(idx);
            }
         }
      }

      int[] idxs = CollectionsKt.toIntArray(treeSet);
      ArrayList list5 = new ArrayList();
      ArrayList list6 = new ArrayList();
      int index = 0;

      for (int j = idxs.length - 1; index < j; index++) {
         int index2 = idxs[index];
         int index3 = idxs[index + 1];
         if (index2 < index3) {
            SpanStyle spanStyle2 = null;
            spanStyle2 = spanStyle;
            boolean flag = false;
            Shadow shadow = null;
            TextDecoration textDecoration = null;

            for (Range range4 : ((Iterable<androidx.compose.ui.text.AnnotatedString.Range>)(list4))) {
               if (range4.getStart() <= index2 && range4.getEnd() >= index3) {
                  spanStyle2 = spanStyle2.merge((SpanStyle)range4.getItem());
                  if (this.isTimestamp(ComposeTextUnitReflectBridge.SpanStyle_getColor_0d7_KjU((SpanStyle)range4.getItem()))
                     || ((SpanStyle)range4.getItem()).getBrush() != null) {
                     flag = true;
                  }

                  Shadow shadow2 = ((SpanStyle)range4.getItem()).getShadow();
                  if (shadow2 != null) {
                     Shadow shadow3 = shadow2;
                     shadow = shadow3;
                  }

                  TextDecoration textDecoration2 = ((SpanStyle)range4.getItem()).getTextDecoration();
                  if (textDecoration2 != null) {
                     TextDecoration textDecoration3 = textDecoration2;
                     textDecoration = textDecoration3;
                  }
               }
            }

            Iterable iterable2 = list2;
            Iterator it = iterable2.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {

               Object item2 = it.next();
               Range range5 = (Range)item2;
               if (range5.getStart() <= index2 && range5.getEnd() >= index3) {
                  obj = item2;
                  break;
               }
            }

            Placeholder placeholder = (Range)obj != null ? (Placeholder)((Range)obj).getItem() : null;
            long val = ComposeTextUnitReflectBridge.SpanStyle_getFontSize_XSAIIZE(spanStyle2);
            float amount = ComposeTextUnitReflectBridge.TextUnitType_equals_impl0(
                  ComposeTextUnitReflectBridge.TextUnit_getType_UIouoOA(val), ComposeTextUnitReflectBridge.TextUnitType$Companion_getSp_UIouoOA(TextUnitType.Companion)
               )
               ? ComposeTextUnitReflectBridge.Density_toPx__R2X_6o(density, val)
               : (
                  ComposeTextUnitReflectBridge.TextUnitType_equals_impl0(
                        ComposeTextUnitReflectBridge.TextUnit_getType_UIouoOA(val), ComposeTextUnitReflectBridge.TextUnitType$Companion_getEm_UIouoOA(TextUnitType.Companion)
                     )
                     ? ComposeTextUnitReflectBridge.TextUnit_getValue_impl(val) * ComposeTextUnitReflectBridge.Density_toPx__R2X_6o(density, TextUnitKt.getSp(14.0F))
                     : ComposeTextUnitReflectBridge.Density_toPx__R2X_6o(density, TextUnitKt.getSp(14.0F))
               );
            float amount2 = this.resolveFactor(ComposeTextUnitReflectBridge.SpanStyle_getLetterSpacing_XSAIIZE(spanStyle2), amount, density);
            obj = ComposeTextUnitReflectBridge.SpanStyle_getBaselineShift_5SSeXJ0(spanStyle2);
            float amount3;
            if (obj != null) {
               float amount4 = ComposeTextUnitReflectBridge.BaselineShift_unbox_impl((BaselineShift)obj);
               amount3 = -amount4 * amount;
            } else {
               amount3 = 0.0F;
            }

            float amount5 = amount3;
            obj = spanStyle2.getFontWeight();
            if (obj == null) {
               obj = FontWeight.Companion.getNormal();
            }

            FontWeight fontWeight = (FontWeight)obj;
            obj = ComposeTextUnitReflectBridge.SpanStyle_getFontStyle_4Lr2A7w(spanStyle2);
            int index4 = obj != null
               ? ComposeTextUnitReflectBridge.FontStyle_unbox_impl((FontStyle)obj)
               : ComposeTextUnitReflectBridge.FontStyle$Companion_getNormal___LCdwA(FontStyle.Companion);
            obj = ComposeTextUnitReflectBridge.SpanStyle_getFontSynthesis_ZQGJjVo(spanStyle2);
            int index5 = obj != null
               ? ComposeTextUnitReflectBridge.FontSynthesis_unbox_impl((FontSynthesis)obj)
               : ComposeTextUnitReflectBridge.FontSynthesis$Companion_getAll_GVVA2EU(FontSynthesis.Companion);
            FontFace value = (FontFace)ComposeTextUnitReflectBridge.FontFamily$Resolver_resolve_DPcqOEQ(resolver, spanStyle2.getFontFamily(), fontWeight, index4, index5)
               .getValue();
            boolean matched = (
                  ComposeTextUnitReflectBridge.FontSynthesis_equals_impl0(index5, ComposeTextUnitReflectBridge.FontSynthesis$Companion_getAll_GVVA2EU(FontSynthesis.Companion))
                     || ComposeTextUnitReflectBridge.FontSynthesis_equals_impl0(
                        index5, ComposeTextUnitReflectBridge.FontSynthesis$Companion_getWeight_GVVA2EU(FontSynthesis.Companion)
                     )
               )
               && fontWeight.getWeight() >= 600;
            boolean matched2 = (
                  ComposeTextUnitReflectBridge.FontSynthesis_equals_impl0(index5, ComposeTextUnitReflectBridge.FontSynthesis$Companion_getAll_GVVA2EU(FontSynthesis.Companion))
                     || ComposeTextUnitReflectBridge.FontSynthesis_equals_impl0(
                        index5, ComposeTextUnitReflectBridge.FontSynthesis$Companion_getStyle_GVVA2EU(FontSynthesis.Companion)
                     )
               )
               && ComposeTextUnitReflectBridge.FontStyle_equals_impl0(index4, ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion));
            boolean matched3 = bidi != null && (bidi.getLevelAt(index2) & 1) == 1;
            FontFace fontFace = FontFamilyLoader.INSTANCE.getFontFace();
            int index6 = index2;
            FontFace fontFace2 = null;
            int index7 = -1;
            int index8 = index2;

            while (index8 <= index3) {
               int index9 = index8 < index3 ? str.codePointAt(index8) : -1;
               int index10;
               if (index8 < index3 && index8 + Character.charCount(index9) < str.length()) {
                  int index11 = index8 + Character.charCount(index9);
                  index10 = str.codePointAt(index11);
               } else {
                  index10 = -1;
               }

               int index12 = index10;
               FontFace fontFace3 = index8 == index3
                  ? null
                  : (
                     placeholder != null
                        ? value
                        : (
                           fontFace == null || !this.hasCount(index9, index12) && (fontFace2 != fontFace || !this.isCount(index9, index7))
                              ? (!value.canCount(index9) && !Character.isISOControl(index9) ? FontFamilyLoader.INSTANCE.resolveFallback(value) : value)
                              : fontFace
                        )
                  );
               if (index8 == index3 || fontFace2 != null && fontFace3 != fontFace2) {
                  if (fontFace2 != null && index8 > index6) {
                     StyledTextRun styledTextRun = new StyledTextRun(
                        index6,
                        index8,
                        spanStyle2,
                        flag,
                        shadow,
                        textDecoration,
                        fontFace2,
                        amount,
                        amount2,
                        amount5,
                        matched && fontFace2.getCount() < 600 && !fontFace2.isPrimaryEnabled(),
                        matched2 && !fontFace2.isEnabled() && !fontFace2.getAwtFont().isItalic() && !fontFace2.isPrimaryEnabled(),
                        placeholder,
                        matched3
                     );
                     list5.add(styledTextRun);
                     if (placeholder != null) {
                        list6.add(styledTextRun);
                     }
                  }

                  index6 = index8;
               }

               fontFace2 = fontFace3;
               index7 = index9;
               if (index8 == index3) {
                  break;
               }

               index8 += Character.charCount(index9);
            }
         }
      }

      float[] floatVals = new float[str.length()];
      int[] idxs2 = new int[str.length()];
      int index13 = 0;
      int count = str.length();
      int[] idxs3 = new int[count];

      while (index13 < count) {
         idxs3[index13] = index13++;
      }

      int[] idxs4 = idxs3;
      ArrayList list7 = new ArrayList(list5.size());
      Iterator it2 = list5.iterator();
      int index14 = 0;

      while (it2.hasNext()) {
         int index15 = index14++;
         StyledTextRun styledTextRun2 = (StyledTextRun)it2.next();
         int startIndex = styledTextRun2.getStartIndex();

         for (int k = styledTextRun2.getEndIndex(); startIndex < k; startIndex++) {
            idxs2[startIndex] = index15;
         }

         if (styledTextRun2.getPlaceholder() != null) {
            float amount6 = this.resolveFactor(ComposeTextUnitReflectBridge.Placeholder_getWidth_XSAIIZE(styledTextRun2.getPlaceholder()), styledTextRun2.getFontSizePx(), density);
            floatVals[styledTextRun2.getStartIndex()] = amount6;
            int startIndex2 = styledTextRun2.getStartIndex();

            for (int m = styledTextRun2.getEndIndex(); startIndex2 < m; startIndex2++) {
               idxs4[startIndex2] = styledTextRun2.getStartIndex();
            }

            Collection collection2 = list7;
            collection2.add(new ShapedGlyphRun(styledTextRun2, new int[0], new int[0], new float[0], new float[0]));
         } else {
            Collection collection3 = list7;
            collection3.add(this.resolveText(str, styledTextRun2, floatVals, idxs4));
         }
      }

      boolean matched4 = ComposeTextUnitReflectBridge.TextDirection_equals_impl0(
            ComposeTextUnitReflectBridge.TextStyle_getTextDirection_s_7X_co(textStyle), ComposeTextUnitReflectBridge.TextDirection$Companion_getRtl_s_7X_co(TextDirection.Companion)
         )
         || ComposeTextUnitReflectBridge.TextDirection_equals_impl0(
            ComposeTextUnitReflectBridge.TextStyle_getTextDirection_s_7X_co(textStyle),
            ComposeTextUnitReflectBridge.TextDirection$Companion_getContentOrRtl_s_7X_co(TextDirection.Companion)
         );
      return new ShapedTextLayout(str, list5, list7, floatVals, idxs2, list6, idxs4, bidi, matched4);
   }

   private Bidi resolveBidi(String str, int idx) {
      char[] chs = str.toCharArray();
      boolean flag = Bidi.requiresBidi(chs, 0, chs.length)
         || ComposeTextUnitReflectBridge.TextDirection_equals_impl0(idx, ComposeTextUnitReflectBridge.TextDirection$Companion_getRtl_s_7X_co(TextDirection.Companion))
         || ComposeTextUnitReflectBridge.TextDirection_equals_impl0(idx, ComposeTextUnitReflectBridge.TextDirection$Companion_getContentOrRtl_s_7X_co(TextDirection.Companion))
            && !this.isText(str);
      if (!flag) {
         return null;
      } else {
         int index = ComposeTextUnitReflectBridge.TextDirection_equals_impl0(idx, ComposeTextUnitReflectBridge.TextDirection$Companion_getLtr_s_7X_co(TextDirection.Companion))
            ? 0
            : (
               ComposeTextUnitReflectBridge.TextDirection_equals_impl0(idx, ComposeTextUnitReflectBridge.TextDirection$Companion_getRtl_s_7X_co(TextDirection.Companion))
                  ? 1
                  : (
                     ComposeTextUnitReflectBridge.TextDirection_equals_impl0(
                           idx, ComposeTextUnitReflectBridge.TextDirection$Companion_getContentOrRtl_s_7X_co(TextDirection.Companion)
                        )
                        ? 127
                        : 126
                  )
            );
         Bidi bidi = new Bidi();
         bidi.setPara(str, (byte)index, null);
         return bidi;
      }
   }

}
