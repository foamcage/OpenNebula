package zip.nebula.client.ui.font;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.ui.text.ParagraphIntrinsics;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontFamily.Resolver;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontSynthesis;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Density;
import com.ibm.icu.text.BreakIterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.text.CharsKt;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaParagraphIntrinsics implements ParagraphIntrinsics {
   public final String label;
   public final TextStyle textStyle;
   public final List items;
   public final Density density;
   public final Resolver resolver;
   public final ShapedTextLayout fontMetrics;
   public final FontFace fontFace;
   public float threshold;
   public final Lazy lazyValue;
   public final Lazy activeLazyValue;
   public static final int COUNTER = FontFace.STABILITY_FLAGS | ShapedTextLayout.STABLE_MASK;

   public static final float resolveNebulaParagraphIntrinsics(NebulaParagraphIntrinsics nebulaParagraphIntrinsics) {
      float amount = 0.0F;
      int idx = 0;

      while (idx <= nebulaParagraphIntrinsics.label.length()) {
         int index = KotlinReflectBridge.StringsKt_indexOf$default(nebulaParagraphIntrinsics.label, '\n', idx, false, 4, null);
         int index2 = index < 0 ? nebulaParagraphIntrinsics.label.length() : index;
         amount = Math.max(amount, nebulaParagraphIntrinsics.resolveParagraphIntrinsicsNow(idx, index2));
         idx = index2 + 1;
      }

      return amount;
   }

   public final float getThreshold() {
      return this.threshold;
   }

   public static final float resolveNebulaParagraphIntrinsicsNow(NebulaParagraphIntrinsics nebulaParagraphIntrinsics) {
      BreakIterator lineInstance = BreakIterator.getLineInstance();
      lineInstance.setText(nebulaParagraphIntrinsics.label);
      float amount = 0.0F;
      int idx = lineInstance.first();

      for (int i = lineInstance.next(); i != -1; i = lineInstance.next()) {
         amount = Math.max(amount, nebulaParagraphIntrinsics.resolveParagraphIntrinsicsSafe(idx, i));
         idx = i;
      }

      return amount;
   }

   public final String getLabel() {
      return this.label;
   }

   public final TextStyle getTextStyle() {
      return this.textStyle;
   }

   public final ShapedTextLayout getFontMetrics() {
      return this.fontMetrics;
   }

   public final int resolveParagraphIntrinsics(int idx, int offset) {
      int index = offset;

      while (index > idx && CharsKt.isWhitespace(this.label.charAt(index - 1))) {
         index--;
      }

      return index;
   }

   public final float resolveParagraphIntrinsicsNow(int idx, int index) {
      float amount = 0.0F;

      for (int i = idx; i < index; i++) {
         amount += this.fontMetrics.getCharAdvances()[i];
      }

      return amount;
   }

   public final float resolveParagraphIntrinsicsSafe(int idx, int index) {
      return this.resolveParagraphIntrinsicsNow(idx, this.resolveParagraphIntrinsics(idx, index));
   }


   @Override
   public float getMaxIntrinsicWidth() {
      Lazy lazyValue2 = this.lazyValue;
      return KotlinReflectBridge.unboxFloat(lazyValue2.getValue());
   }

   @Override
   public float getMinIntrinsicWidth() {
      Lazy activeLazyValue2 = this.activeLazyValue;
      return KotlinReflectBridge.unboxFloat(activeLazyValue2.getValue());
   }

   public NebulaParagraphIntrinsics(String label2, TextStyle textStyle2, List items2, Density density2, Resolver resolver2, List list) {
      this.label = label2;
      this.textStyle = textStyle2;
      this.items = items2;
      this.density = density2;
      this.resolver = resolver2;
      this.fontMetrics = GlyphShaper.INSTANCE.resolveText(this.label, this.textStyle, list, this.items, this.density, this.resolver);
      Resolver resolver3 = this.resolver;
      FontFamily fontFamily = this.textStyle.getFontFamily();
      FontWeight fontWeight = this.textStyle.getFontWeight();
      if (fontWeight == null) {
         fontWeight = FontWeight.Companion.getNormal();
      }

      FontStyle fontStyle = ComposeTextUnitReflectBridge.TextStyle_getFontStyle_4Lr2A7w(this.textStyle);
      int idx = fontStyle != null
         ? ComposeTextUnitReflectBridge.FontStyle_unbox_impl(fontStyle)
         : ComposeTextUnitReflectBridge.FontStyle$Companion_getNormal___LCdwA(FontStyle.Companion);
      FontSynthesis fontSynthesis = ComposeTextUnitReflectBridge.TextStyle_getFontSynthesis_ZQGJjVo(this.textStyle);
      Object value = ComposeTextUnitReflectBridge.FontFamily$Resolver_resolve_DPcqOEQ(
            resolver3,
            fontFamily,
            fontWeight,
            idx,
            fontSynthesis != null
               ? ComposeTextUnitReflectBridge.FontSynthesis_unbox_impl(fontSynthesis)
               : ComposeTextUnitReflectBridge.FontSynthesis$Companion_getAll_GVVA2EU(FontSynthesis.Companion)
         )
         .getValue();
      this.fontFace = (FontFace)value;
      NebulaParagraphIntrinsics nebulaParagraphIntrinsics = this;
      float amount;
      if (ComposeTextUnitReflectBridge.TextUnit_isSp_impl(ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(this.textStyle))) {
         Density density3 = this.density;
         float amount2 = ComposeTextUnitReflectBridge.Density_toPx__R2X_6o(density3, ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(this.textStyle));
         nebulaParagraphIntrinsics = this;
         amount = amount2;
      } else {
         amount = 14.0F * this.density.getDensity() * this.density.getFontScale();
      }

      nebulaParagraphIntrinsics.threshold = amount;
      this.lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> NebulaParagraphIntrinsics.resolveNebulaParagraphIntrinsics(this)));
      this.activeLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> NebulaParagraphIntrinsics.resolveNebulaParagraphIntrinsicsNow(this)));
   }

   public final Density getDensity() {
      return this.density;
   }

   public final FontFace getFontFace() {
      return this.fontFace;
   }

   public final List getItems() {
      return this.items;
   }
}
