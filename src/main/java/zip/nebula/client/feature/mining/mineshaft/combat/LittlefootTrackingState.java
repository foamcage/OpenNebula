package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import kotlin.jvm.JvmField;

public final class LittlefootTrackingState {
   public final ArrayList entriesList = new ArrayList();
   public boolean enabled;
   public int count;
   public int secondaryCount;
   public int altCount;
   public long timestamp;
   public Integer fallbackCount;
   public Integer extraCount;
   public String text;
   public boolean secondaryEnabled;

   public final ArrayList getEntriesList() {
      return this.entriesList;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   public final int getCount() {
      return this.count;
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   public final int getSecondaryCount() {
      return this.secondaryCount;
   }

   public final void setSecondaryCount(int secondaryCount2) {
      this.secondaryCount = secondaryCount2;
   }

   public final int getAltCount() {
      return this.altCount;
   }

   public final void setAltCount(int altCount2) {
      this.altCount = altCount2;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final void setTimestamp(long timestamp2) {
      this.timestamp = timestamp2;
   }

   public final Integer getFallbackCount() {
      return this.fallbackCount;
   }

   public final void setFallbackCount(Integer fallbackCount2) {
      this.fallbackCount = fallbackCount2;
   }

   public final Integer getExtraCount() {
      return this.extraCount;
   }

   public final void setExtraCount(Integer extraCount2) {
      this.extraCount = extraCount2;
   }

   public final String getText() {
      return this.text;
   }

   public final void setText(String text2) {
      this.text = text2;
   }

   public final boolean isSecondaryEnabled() {
      return this.secondaryEnabled;
   }

   public final void setSecondaryEnabled(boolean secondaryEnabled2) {
      this.secondaryEnabled = secondaryEnabled2;
   }
}
