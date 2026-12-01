package zip.nebula.client.feature.carnival;

import androidx.compose.runtime.internal.StabilityInferred;

public final class FruitDiggingRecommendation {
   public final int row;
   public final int col;
   public final FruitDiggingTileType dowsingMode;
   public final double bombProbability;
   public final double rumProbability;
   public final double expectedValue;
   public final int sampleCount;

   public FruitDiggingRecommendation(int row2, int col2, FruitDiggingTileType dowsingMode2, double bombProbability2, double rumProbability2, double expectedValue2, int sampleCount2) {
      this.row = row2;
      this.col = col2;
      this.dowsingMode = dowsingMode2;
      this.bombProbability = bombProbability2;
      this.rumProbability = rumProbability2;
      this.expectedValue = expectedValue2;
      this.sampleCount = sampleCount2;
   }

   public final int getRow() {
      return this.row;
   }

   public final int getCol() {
      return this.col;
   }

   public final FruitDiggingTileType getDowsingMode() {
      return this.dowsingMode;
   }

   public final double getBombProbability() {
      return this.bombProbability;
   }

   public final double getRumProbability() {
      return this.rumProbability;
   }

   public final double getExpectedValue() {
      return this.expectedValue;
   }

   public final int getSampleCount() {
      return this.sampleCount;
   }
}
