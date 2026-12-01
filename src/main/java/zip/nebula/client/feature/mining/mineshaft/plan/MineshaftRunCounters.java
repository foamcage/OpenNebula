package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.HashSet;
import kotlin.jvm.JvmField;

public final class MineshaftRunCounters {
   public int count;
   public int secondaryCount;
   public int altCount;
   public int fallbackCount;
   public int extraCount;
   public int auxCount;
   public boolean enabled;
   public Long timestamp;
   public final HashSet trackedSet = new HashSet();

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

   public final int getFallbackCount() {
      return this.fallbackCount;
   }

   public final void setFallbackCount(int fallbackCount2) {
      this.fallbackCount = fallbackCount2;
   }

   public final int getExtraCount() {
      return this.extraCount;
   }

   public final void setExtraCount(int extraCount2) {
      this.extraCount = extraCount2;
   }

   public final int getAuxCount() {
      return this.auxCount;
   }

   public final void setAuxCount(int auxCount2) {
      this.auxCount = auxCount2;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   public final Long getTimestamp() {
      return this.timestamp;
   }

   public final void setTimestamp(Long timestamp2) {
      this.timestamp = timestamp2;
   }

   public final HashSet getTrackedSet() {
      return this.trackedSet;
   }
}
