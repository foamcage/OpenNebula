package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;

public final class MineshaftMobSnapshot {
   public final String text;
   public final MineshaftMobType bowman;
   public final String secondaryText;
   public final Long timestamp;
   public final Double amount;
   public final String altText;
   public final Long secondaryTimestamp;

   public MineshaftMobSnapshot(String text2, MineshaftMobType bowman2, String secondaryText2, Long timestamp2, Double amount2, String altText2, Long secondaryTimestamp2) {
      this.text = text2;
      this.bowman = bowman2;
      this.secondaryText = secondaryText2;
      this.timestamp = timestamp2;
      this.amount = amount2;
      this.altText = altText2;
      this.secondaryTimestamp = secondaryTimestamp2;
   }

   public final String getText() {
      return this.text;
   }

   public final MineshaftMobType getBowman() {
      return this.bowman;
   }

   public final String getSecondaryText() {
      return this.secondaryText;
   }

   public final Long getTimestamp() {
      return this.timestamp;
   }

   public final Double getAmount() {
      return this.amount;
   }

   public final String getAltText() {
      return this.altText;
   }

   public final Long getSecondaryTimestamp() {
      return this.secondaryTimestamp;
   }
}
