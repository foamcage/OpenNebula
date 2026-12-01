package zip.nebula.client.feature.inventoryqol.wardrobe;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class SkinLabel {
   public final int xValue;
   public final int yValue;
   public final List runs;

   public SkinLabel(int xValue2, int yValue2, List runs2) {
      this.xValue = xValue2;
      this.yValue = yValue2;
      this.runs = runs2;
   }

   public final int getXValue() {
      return this.xValue;
   }

   public final int getYValue() {
      return this.yValue;
   }

   public final List getRuns() {
      return this.runs;
   }

   @Override
   public String toString() {
      List runs2 = this.runs;
      int yValue2 = this.yValue;
      int xValue2 = this.xValue;
      return "SkinLabel(x=" + xValue2 + ", y=" + yValue2 + ", runs=" + runs2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.xValue);
      idx = idx * 31 + Integer.hashCode(this.yValue);
      return idx * 31 + this.runs.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SkinLabel)) {
         return false;
      } else {
         SkinLabel skinLabel = (SkinLabel)other;
         if (this.xValue != skinLabel.xValue) {
            return false;
         } else {
            return !(this.yValue != skinLabel.yValue) && (Objects.equals(this.runs, skinLabel.runs));
         }
      }
   }
}
