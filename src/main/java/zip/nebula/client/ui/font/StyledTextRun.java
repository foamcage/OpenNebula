package zip.nebula.client.ui.font;

import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.text.Placeholder;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.style.TextDecoration;

public final class StyledTextRun {
   public final int startIndex;
   public final int endIndex;
   public final SpanStyle spanStyle;
   public final boolean hasExplicitSpanColor;
   public final Shadow shadow;
   public final TextDecoration textDecoration;
   public final FontFace fontFace;
   public final float fontSizePx;
   public final float letterSpacingPx;
   public final float baselineShiftPx;
   public final boolean syntheticBold;
   public final boolean syntheticItalic;
   public final Placeholder placeholder;
   public final boolean isRtl;

   public final Placeholder getPlaceholder() {
      return this.placeholder;
   }

   public final boolean isSyntheticItalic() {
      return this.syntheticItalic;
   }

   public final TextDecoration getTextDecoration() {
      return this.textDecoration;
   }

   public final boolean isSyntheticBold() {
      return this.syntheticBold;
   }

   public final float getBaselineShiftPx() {
      return this.baselineShiftPx;
   }

   public final float getLetterSpacingPx() {
      return this.letterSpacingPx;
   }

   public final Shadow getShadow() {
      return this.shadow;
   }

   public final int getEndIndex() {
      return this.endIndex;
   }

   public final SpanStyle getSpanStyle() {
      return this.spanStyle;
   }

   public final float getFontSizePx() {
      return this.fontSizePx;
   }

   public final boolean hasExplicitSpanColor() {
      return this.hasExplicitSpanColor;
   }

   public StyledTextRun(
      int startIndex2,
      int endIndex2,
      SpanStyle spanStyle2,
      boolean hasExplicitSpanColor2,
      Shadow shadow2,
      TextDecoration textDecoration2,
      FontFace fontFace2,
      float fontSizePx2,
      float letterSpacingPx2,
      float baselineShiftPx2,
      boolean syntheticBold2,
      boolean syntheticItalic2,
      Placeholder placeholder2,
      boolean isRtl2
   ) {
      this.startIndex = startIndex2;
      this.endIndex = endIndex2;
      this.spanStyle = spanStyle2;
      this.hasExplicitSpanColor = hasExplicitSpanColor2;
      this.shadow = shadow2;
      this.textDecoration = textDecoration2;
      this.fontFace = fontFace2;
      this.fontSizePx = fontSizePx2;
      this.letterSpacingPx = letterSpacingPx2;
      this.baselineShiftPx = baselineShiftPx2;
      this.syntheticBold = syntheticBold2;
      this.syntheticItalic = syntheticItalic2;
      this.placeholder = placeholder2;
      this.isRtl = isRtl2;
   }

   public final boolean isRtl() {
      return this.isRtl;
   }

   public final int getStartIndex() {
      return this.startIndex;
   }

   public final FontFace getFontFace() {
      return this.fontFace;
   }
}
