package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Size;
import androidx.compose.ui.graphics.Outline;
import androidx.compose.ui.graphics.Outline.Generic;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathOperation;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.LayoutDirection;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.adapter.ShapeAdapter;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class KeycapNotchedShape extends ShapeAdapter {
   public final float threshold;
   public final float activeThreshold;
   public long lastTimestamp;
   public float currentThreshold;
   public Outline outline;

   public KeycapNotchedShape(float threshold2, float activeThreshold2) {
      this.threshold = threshold2;
      this.activeThreshold = activeThreshold2;
      this.lastTimestamp = ComposeUnits.sizeUnspecified();
   }

   public Outline createOutline_Pq9zytI(long longVal, LayoutDirection layoutDirection, Density density) {
      Outline outline2 = this.outline;
      if (outline2 != null && ComposeTextUnitReflectBridge.Size_equals_impl0(longVal, this.lastTimestamp) && density.getDensity() == this.currentThreshold) {
         return outline2;
      } else {
         Outline outline3 = this.resolveOutline(longVal, density);
         this.lastTimestamp = longVal;
         this.currentThreshold = density.getDensity();
         this.outline = outline3;
         return outline3;
      }
   }

   private Outline resolveOutline(long longVal, Density density) {
      float pxValue = ComposeUnits.densityToPx(density, this.threshold);
      float pxValue2 = ComposeUnits.densityToPx(density, this.activeThreshold);
      long val = (long)Float.floatToRawIntBits(pxValue2);
      long val2 = (long)Float.floatToRawIntBits(pxValue2);
      long val3 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
      int idx = (int)(longVal & 4294967295L);
      pxValue2 = Float.intBitsToFloat(idx) - pxValue;
      Path path = Path_nonAndroidKt.Path();
      int index = (int)(longVal >> 32);
      int index2 = 0;
      ComposeGraphicsReflectBridge.Path_addRoundRect$default(
         path, ComposeTextUnitReflectBridge.RoundRectKt_RoundRect_gG7oq9Y(0.0F, 0.0F, Float.intBitsToFloat(index), pxValue2, val3), null, 2, null
      );
      Path path2 = Path_nonAndroidKt.Path();
      float amount = pxValue * 0.25F;
      index2 = (int)(longVal >> 32);
      float amount2 = Float.intBitsToFloat(index2);
      index2 = (int)(longVal & 4294967295L);
      ComposeGraphicsReflectBridge.Path_addRoundRect$default(
         path2, ComposeTextUnitReflectBridge.RoundRectKt_RoundRect_gG7oq9Y(amount, 0.0F, amount2, Float.intBitsToFloat(index2), val3), null, 2, null
      );
      return new Generic(
         ComposeGraphicsReflectBridge.Path$Companion_combine_xh6zSI8(
            Path.Companion, ComposeGraphicsReflectBridge.PathOperation$Companion_getUnion_b3I0S0c(PathOperation.Companion), path, path2
         )
      );
   }

   public KeycapNotchedShape(float floatVal, float floatVal2, DefaultConstructorMarker defaultMarker) {
      this(floatVal, floatVal2);
   }
}
