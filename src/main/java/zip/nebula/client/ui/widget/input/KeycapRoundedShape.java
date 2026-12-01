package zip.nebula.client.ui.widget.input;

import androidx.compose.ui.geometry.RoundRect;
import androidx.compose.ui.graphics.Outline;
import androidx.compose.ui.graphics.Outline.Rounded;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.LayoutDirection;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.adapter.ShapeAdapter;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class KeycapRoundedShape extends ShapeAdapter {
   public final float threshold;
   public final float activeThreshold;
   public final float currentThreshold;
   public final float primaryThreshold;

   public Outline createOutline_Pq9zytI(long longVal, LayoutDirection layoutDirection, Density density) {
      int idx = (int)(longVal >> 32);
      float amount = Float.intBitsToFloat(idx);
      idx = (int)(longVal & 4294967295L);
      float amount2 = Float.intBitsToFloat(idx);
      float pxValue = ComposeUnits.densityToPx(density, this.threshold);
      long val = (long)Float.floatToRawIntBits(pxValue);
      long val2 = (long)Float.floatToRawIntBits(pxValue);
      long val3 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
      pxValue = ComposeUnits.densityToPx(density, this.activeThreshold);
      val = (long)Float.floatToRawIntBits(pxValue);
      val2 = (long)Float.floatToRawIntBits(pxValue);
      long val4 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
      pxValue = ComposeUnits.densityToPx(density, this.currentThreshold);
      val = (long)Float.floatToRawIntBits(pxValue);
      val2 = (long)Float.floatToRawIntBits(pxValue);
      long val5 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
      pxValue = ComposeUnits.densityToPx(density, this.primaryThreshold);
      val = (long)Float.floatToRawIntBits(pxValue);
      val2 = (long)Float.floatToRawIntBits(pxValue);
      return new Rounded(
         KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", 0.0F, 0.0F, amount, amount2, val3, val4, val5, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), null)
      );
   }

   public KeycapRoundedShape(float floatVal, float floatVal2, float floatVal3, float floatVal4, DefaultConstructorMarker defaultMarker) {
      this(floatVal, floatVal2, floatVal3, floatVal4);
   }

   public KeycapRoundedShape(float threshold2, float activeThreshold2, float currentThreshold2, float primaryThreshold2) {
      this.threshold = threshold2;
      this.activeThreshold = activeThreshold2;
      this.currentThreshold = currentThreshold2;
      this.primaryThreshold = primaryThreshold2;
   }
}
