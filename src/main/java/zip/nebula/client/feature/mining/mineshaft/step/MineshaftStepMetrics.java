package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public final class MineshaftStepMetrics {
   public final String text;
   public final ShaftPoint entry;
   public final double amount;
   public final double secondaryAmount;
   public final boolean enabled;
   public final Long timestamp;
   public final Double altAmount;
   public final ShaftPoint secondaryEntry;
   public final ShaftPoint altEntry;
   public final Double fallbackAmount;
   public final Double extraAmount;
   public final String secondaryText;
   @JvmField
   public static final int count = ShaftPoint.STABILITY_FLAGS | ShaftPoint.STABILITY_FLAGS | ShaftPoint.STABILITY_FLAGS;

   public MineshaftStepMetrics(
      String text2,
      ShaftPoint entry2,
      double amount2,
      double secondaryAmount2,
      boolean enabled2,
      Long timestamp2,
      Double altAmount2,
      ShaftPoint secondaryEntry2,
      ShaftPoint altEntry2,
      Double fallbackAmount2,
      Double extraAmount2,
      String secondaryText2
   ) {
      this.text = text2;
      this.entry = entry2;
      this.amount = amount2;
      this.secondaryAmount = secondaryAmount2;
      this.enabled = enabled2;
      this.timestamp = timestamp2;
      this.altAmount = altAmount2;
      this.secondaryEntry = secondaryEntry2;
      this.altEntry = altEntry2;
      this.fallbackAmount = fallbackAmount2;
      this.extraAmount = extraAmount2;
      this.secondaryText = secondaryText2;
   }

   public final String getText() {
      return this.text;
   }

   public final ShaftPoint getEntry() {
      return this.entry;
   }

   public final double getAmount() {
      return this.amount;
   }

   public final double getSecondaryAmount() {
      return this.secondaryAmount;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final Long getTimestamp() {
      return this.timestamp;
   }

   public final Double getAltAmount() {
      return this.altAmount;
   }

   public final ShaftPoint getSecondaryEntry() {
      return this.secondaryEntry;
   }

   public final ShaftPoint getAltEntry() {
      return this.altEntry;
   }

   public final Double getFallbackAmount() {
      return this.fallbackAmount;
   }

   public final Double getExtraAmount() {
      return this.extraAmount;
   }

   public final String getSecondaryText() {
      return this.secondaryText;
   }
}
