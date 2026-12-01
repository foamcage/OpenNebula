package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;

public final class MineshaftSessionTracker {
   public Map entries = MapsKt.emptyMap();
   public Map secondaryEntries = MapsKt.emptyMap();
   public final HashMap entriesMap = new HashMap();
   public final HashMap secondaryEntriesMap = new HashMap();
   public final HashSet trackedSet = new HashSet();
   public final LinkedHashSet secondaryTrackedSet = new LinkedHashSet();
   public final LinkedHashMap altEntriesMap = new LinkedHashMap();
   public final LinkedHashMap fallbackEntriesMap = new LinkedHashMap();
   public final ArrayList entriesList = new ArrayList();
   public String text;
   public int count;
   public int secondaryCount;
   public final HashSet altTrackedSet = new HashSet();
   public long timestamp;

   public final Map getEntries() {
      return this.entries;
   }

   public final void setEntries(Map entries2) {
      this.entries = entries2;
   }

   public final Map getSecondaryEntries() {
      return this.secondaryEntries;
   }

   public final void setSecondaryEntries(Map secondaryEntries2) {
      this.secondaryEntries = secondaryEntries2;
   }

   public final HashMap getEntriesMap() {
      return this.entriesMap;
   }

   public final HashMap getSecondaryEntriesMap() {
      return this.secondaryEntriesMap;
   }

   public final HashSet getTrackedSet() {
      return this.trackedSet;
   }

   public final LinkedHashSet getSecondaryTrackedSet() {
      return this.secondaryTrackedSet;
   }

   public final LinkedHashMap getAltEntriesMap() {
      return this.altEntriesMap;
   }

   public final LinkedHashMap getFallbackEntriesMap() {
      return this.fallbackEntriesMap;
   }

   public final ArrayList getEntriesList() {
      return this.entriesList;
   }

   public final String getText() {
      return this.text;
   }

   public final void setText(String text2) {
      this.text = text2;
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

   public final HashSet getAltTrackedSet() {
      return this.altTrackedSet;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final void setTimestamp(long timestamp2) {
      this.timestamp = timestamp2;
   }
}
