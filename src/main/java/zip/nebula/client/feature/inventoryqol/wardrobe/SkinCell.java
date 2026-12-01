package zip.nebula.client.feature.inventoryqol.wardrobe;

import androidx.compose.runtime.internal.StabilityInferred;

public final class SkinCell {
   public final int index;
   public final int xValue;
   public final int yValue;
   public final int tint;

   public SkinCell(int index2, int xValue2, int yValue2, int tint2) {
      this.index = index2;
      this.xValue = xValue2;
      this.yValue = yValue2;
      this.tint = tint2;
   }

   public final int getIndex() {
      return this.index;
   }

   public final int getXValue() {
      return this.xValue;
   }

   public final int getYValue() {
      return this.yValue;
   }

   public final int getTint() {
      return this.tint;
   }

   @Override
   public String toString() {
      int tint2 = this.tint;
      int yValue2 = this.yValue;
      int xValue2 = this.xValue;
      int index2 = this.index;
      return "SkinCell(index=" + index2 + ", x=" + xValue2 + ", y=" + yValue2 + ", tint=" + tint2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.index);
      idx = idx * 31 + Integer.hashCode(this.xValue);
      idx = idx * 31 + Integer.hashCode(this.yValue);
      return idx * 31 + Integer.hashCode(this.tint);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SkinCell)) {
         return false;
      } else {
         SkinCell skinCell = (SkinCell)other;
         if (this.index != skinCell.index) {
            return false;
         } else if (this.xValue != skinCell.xValue) {
            return false;
         } else {
            return !(this.yValue != skinCell.yValue) && (this.tint == skinCell.tint);
         }
      }
   }
}
