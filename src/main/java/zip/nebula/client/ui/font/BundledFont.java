package zip.nebula.client.ui.font;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.ui.text.font.Font;
import androidx.compose.ui.text.font.FontLoadingStrategy;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontVariation.Settings;
import androidx.compose.ui.text.font.FontWeight;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.adapter.FontAdapter;
public final class BundledFont extends FontAdapter {
   public final String label;
   public final FontWeight fontWeight;
   public final int counter;
   public final int activeCounter;

   public final String getLabel() {
      return this.label;
   }

   public int getLoadingStrategy_PKNRLFQ() {
      return this.activeCounter;
   }

   @Override
   public Settings getVariationSettings() {
      return super.getVariationSettings();
   }

   public int getStyle___LCdwA() {
      return this.counter;
   }

   public BundledFont(String label2, FontWeight fontWeight2, int counter2) {
      this.label = label2;
      this.fontWeight = fontWeight2;
      this.counter = counter2;
      this.activeCounter = ComposeTextUnitReflectBridge.FontLoadingStrategy$Companion_getBlocking_PKNRLFQ(FontLoadingStrategy.Companion);
   }

   public BundledFont(String str, FontWeight fontWeight2, int idx, DefaultConstructorMarker defaultMarker) {
      this(str, fontWeight2, idx);
   }

   public BundledFont(String str, FontWeight fontWeight2, int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 2) != 0) {
         fontWeight2 = FontWeight.Companion.getNormal();
      }

      if ((index & 4) != 0) {
         idx = ComposeTextUnitReflectBridge.FontStyle$Companion_getNormal___LCdwA(FontStyle.Companion);
      }

      this(str, fontWeight2, idx, null);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BundledFont)) {
         return false;
      } else {
         BundledFont bundledFont = (BundledFont)other;
         if (!Objects.equals(this.label, bundledFont.label)) {
            return false;
         } else {
            return (Objects.equals(this.fontWeight, bundledFont.fontWeight)) && (ComposeTextUnitReflectBridge.FontStyle_equals_impl0(this.counter, bundledFont.counter));
         }
      }
   }

   @Override
   public String toString() {
      String label2 = this.label;
      FontWeight fontWeight2 = this.fontWeight;
      String str = ComposeTextUnitReflectBridge.FontStyle_toString_impl(this.counter);
      FontWeight fontWeight3 = fontWeight2;
      String text = label2;
      return "BundledFont(path=" + text + ", weight=" + fontWeight3 + ", style=" + str + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.label.hashCode();
      idx = idx * 31 + this.fontWeight.hashCode();
      return idx * 31 + ComposeTextUnitReflectBridge.FontStyle_hashCode_impl(this.counter);
   }

   @Override
   public FontWeight getWeight() {
      return this.fontWeight;
   }
}
