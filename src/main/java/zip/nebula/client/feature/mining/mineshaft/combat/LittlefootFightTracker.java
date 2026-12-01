package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import kotlin.jvm.JvmField;

public final class LittlefootFightTracker {
   public Long timestamp;
   public Long secondaryTimestamp;
   public Double amount;
   public Double secondaryAmount;
   public Long altTimestamp;
   public final ArrayList entriesList = new ArrayList();
   public double altAmount = 1.0;
   public String text;

   public final Long getTimestamp() {
      return this.timestamp;
   }

   public final void setTimestamp(Long timestamp2) {
      this.timestamp = timestamp2;
   }

   public final Long getSecondaryTimestamp() {
      return this.secondaryTimestamp;
   }

   public final void setSecondaryTimestamp(Long secondaryTimestamp2) {
      this.secondaryTimestamp = secondaryTimestamp2;
   }

   public final Double getAmount() {
      return this.amount;
   }

   public final void setAmount(Double amount2) {
      this.amount = amount2;
   }

   public final Double getSecondaryAmount() {
      return this.secondaryAmount;
   }

   public final void setSecondaryAmount(Double secondaryAmount2) {
      this.secondaryAmount = secondaryAmount2;
   }

   public final Long getAltTimestamp() {
      return this.altTimestamp;
   }

   public final void setAltTimestamp(Long altTimestamp2) {
      this.altTimestamp = altTimestamp2;
   }

   public final ArrayList getEntriesList() {
      return this.entriesList;
   }

   public final double getAltAmount() {
      return this.altAmount;
   }

   public final void setAltAmount(double altAmount2) {
      this.altAmount = altAmount2;
   }

   public final String getText() {
      return this.text;
   }

   public final void setText(String text2) {
      this.text = text2;
   }
}
