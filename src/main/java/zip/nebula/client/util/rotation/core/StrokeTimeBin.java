package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;

public final class StrokeTimeBin {
   public final int bin;
   public final int count;
   public final double difficulty;
   public final double median;

   public StrokeTimeBin(int bin2, int count2, double difficulty2, double median2) {
      this.bin = bin2;
      this.count = count2;
      this.difficulty = difficulty2;
      this.median = median2;
   }

   public final int getBin() {
      return this.bin;
   }

   public final int getCount() {
      return this.count;
   }

   public final double getDifficulty() {
      return this.difficulty;
   }

   public final double getMedian() {
      return this.median;
   }

   public final int getCountComponent() {
      return this.count;
   }

   public final double getDifficultyComponent() {
      return this.difficulty;
   }

   public final double getMedianComponent() {
      return this.median;
   }

   @Override
   public String toString() {
      double median2 = this.median;
      double difficulty2 = this.difficulty;
      int count2 = this.count;
      int bin2 = this.bin;
      return "StrokeTime(bin=" + bin2 + ", count=" + count2 + ", difficulty=" + difficulty2 + ", median=" + median2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.bin);
      idx = idx * 31 + Integer.hashCode(this.count);
      idx = idx * 31 + Double.hashCode(this.difficulty);
      return idx * 31 + Double.hashCode(this.median);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof StrokeTimeBin)) {
         return false;
      } else {
         StrokeTimeBin strokeTimeBin = (StrokeTimeBin)other;
         if (this.bin != strokeTimeBin.bin) {
            return false;
         } else if (this.count != strokeTimeBin.count) {
            return false;
         } else {
            return !(Double.compare(this.difficulty, strokeTimeBin.difficulty) != 0) && (Double.compare(this.median, strokeTimeBin.median) == 0);
         }
      }
   }
}
