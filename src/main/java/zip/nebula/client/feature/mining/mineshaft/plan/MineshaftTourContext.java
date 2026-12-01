package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public final class MineshaftTourContext {
   public ShaftPoint waypointSpot;
   public ShaftPoint primaryWaypointSpot;
   public boolean enabled;
   public Long timestamp;
   public int count;
   public long primaryTimestamp;
   public boolean primaryEnabled;
   public String text = "";
   public ShaftPoint secondaryWaypointSpot;
   public ShaftPoint alternateWaypointSpot;
   public String primaryText = "";
   public int primaryCount;

   public final ShaftPoint getWaypointSpot() {
      return this.waypointSpot;
   }

   public final void setWaypointSpot(ShaftPoint waypointSpot2) {
      this.waypointSpot = waypointSpot2;
   }

   public final ShaftPoint getPrimaryWaypointSpot() {
      return this.primaryWaypointSpot;
   }

   public final void setPrimaryWaypointSpot(ShaftPoint primaryWaypointSpot2) {
      this.primaryWaypointSpot = primaryWaypointSpot2;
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

   public final int getCount() {
      return this.count;
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   public final long getPrimaryTimestamp() {
      return this.primaryTimestamp;
   }

   public final void setPrimaryTimestamp(long primaryTimestamp2) {
      this.primaryTimestamp = primaryTimestamp2;
   }

   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   public final void setPrimaryEnabled(boolean primaryEnabled2) {
      this.primaryEnabled = primaryEnabled2;
   }

   public final String getText() {
      return this.text;
   }

   public final void setText(String text2) {
      this.text = text2;
   }

   public final ShaftPoint getSecondaryWaypointSpot() {
      return this.secondaryWaypointSpot;
   }

   public final void setSecondaryWaypointSpot(ShaftPoint secondaryWaypointSpot2) {
      this.secondaryWaypointSpot = secondaryWaypointSpot2;
   }

   public final ShaftPoint getAlternateWaypointSpot() {
      return this.alternateWaypointSpot;
   }

   public final void setAlternateWaypointSpot(ShaftPoint alternateWaypointSpot2) {
      this.alternateWaypointSpot = alternateWaypointSpot2;
   }

   public final void setPrimaryText(String primaryText2) {
      this.primaryText = primaryText2;
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final void setPrimaryCount(int primaryCount2) {
      this.primaryCount = primaryCount2;
   }
}
