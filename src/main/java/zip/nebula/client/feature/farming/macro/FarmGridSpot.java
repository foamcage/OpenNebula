package zip.nebula.client.feature.farming.macro;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import net.minecraft.core.BlockPos;
public final class FarmGridSpot {
   public final int xValue;
   public final int zValue;
   public final double yValue;
   public final BlockPos blockPos;

   public FarmGridSpot(int xValue2, int zValue2, double yValue2) {
      this.xValue = xValue2;
      this.zValue = zValue2;
      this.yValue = yValue2;
      this.blockPos = new BlockPos(this.xValue, (int)Math.ceil(this.yValue) - 1, this.zValue);
   }

   public final int getXValue() {
      return this.xValue;
   }

   public final int getZValue() {
      return this.zValue;
   }

   public final double getYValue() {
      return this.yValue;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final boolean canHandleFarmGridSpot(FarmGridSpot farmGridSpot) {
      return Math.abs(this.yValue - farmGridSpot.yValue) <= 0.6;
   }

   @Override
   public String toString() {
      double yValue2 = this.yValue;
      int zValue2 = this.zValue;
      int xValue2 = this.xValue;
      return "Spot(x=" + xValue2 + ", z=" + zValue2 + ", y=" + yValue2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.xValue);
      idx = idx * 31 + Integer.hashCode(this.zValue);
      return idx * 31 + Double.hashCode(this.yValue);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmGridSpot)) {
         return false;
      } else {
         FarmGridSpot farmGridSpot = (FarmGridSpot)other;
         if (this.xValue != farmGridSpot.xValue) {
            return false;
         } else {
            return !(this.zValue != farmGridSpot.zValue) && (Double.compare(this.yValue, farmGridSpot.yValue) == 0);
         }
      }
   }
}
