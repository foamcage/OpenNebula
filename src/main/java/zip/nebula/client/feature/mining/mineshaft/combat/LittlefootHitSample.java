package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;

public final class LittlefootHitSample {
   public final String text;
   public final double amount;
   public final double secondaryAmount;
   public final double altAmount;

   public LittlefootHitSample(String text2, double amount2, double secondaryAmount2, double altAmount2) {
      this.text = text2;
      this.amount = amount2;
      this.secondaryAmount = secondaryAmount2;
      this.altAmount = altAmount2;
   }

   public final String getText() {
      return this.text;
   }

   public final double getAmount() {
      return this.amount;
   }

   public final double getSecondaryAmount() {
      return this.secondaryAmount;
   }

   public final double getAltAmount() {
      return this.altAmount;
   }
}
