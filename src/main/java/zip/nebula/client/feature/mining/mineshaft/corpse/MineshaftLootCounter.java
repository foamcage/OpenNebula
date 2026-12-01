package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import zip.nebula.client.util.world.PackedBlockPos;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionState;
public final class MineshaftLootCounter {
   public int count;
   public int primaryCount;
   public long timestamp;
   public long primaryTimestamp;
   public String text;
   public final ArrayList entries = new ArrayList();
   public MineshaftSessionState clientClass;
   public final HashSet seenSet = new HashSet();
   public final HashMap entryMap = new HashMap();
   public final ArrayDeque pendingQueue = new ArrayDeque();

   public final int getCount() {
      return this.count;
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final void setPrimaryCount(int primaryCount2) {
      this.primaryCount = primaryCount2;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final void setTimestamp(long timestamp2) {
      this.timestamp = timestamp2;
   }

   public final long getPrimaryTimestamp() {
      return this.primaryTimestamp;
   }

   public final void setPrimaryTimestamp(long primaryTimestamp2) {
      this.primaryTimestamp = primaryTimestamp2;
   }

   public final String getText() {
      return this.text;
   }

   public final void setText(String text2) {
      this.text = text2;
   }

   public final ArrayList getEntries() {
      return this.entries;
   }

   public final MineshaftSessionState getClientClass() {
      return this.clientClass;
   }

   public final void setClientClass(MineshaftSessionState clientClass2) {
      this.clientClass = clientClass2;
   }

   public final HashSet getSeenSet() {
      return this.seenSet;
   }

   public final HashMap getEntryMap() {
      return this.entryMap;
   }

   public final String resolveFossils(boolean flag) {
      String[] strs = new String[2];
      String str = this.primaryCount + " fossils";
      byte sizeDp = 0;
      boolean matched = this.primaryCount > 0 || !flag;
      strs[sizeDp] = matched ? str : null;
      str = this.count + " gems";
      sizeDp = 1;
      strs[sizeDp] = flag ? str : null;
      return KotlinStdlib.joinToString(CollectionsKt.listOfNotNull(strs), null, null, null, 0, null, null, 63);
   }

   public final void applyCount(int idx) {
      this.pendingQueue.addLast(idx);

      while (this.pendingQueue.size() > 30) {
         this.pendingQueue.removeFirst();
      }
   }

   public final int getCountAlt() {
      if (this.pendingQueue.isEmpty()) {
         return 20;
      } else {
         List list = CollectionsKt.sorted(this.pendingQueue);
         return ((Number)list.get(list.size() / 2)).intValue();
      }
   }

   public final Integer resolveIndex(List list, double doubleVal) {
      if (list.isEmpty()) {
         return null;
      } else {
         List list2 = CollectionsKt.sorted(list);
         return (Integer)list2.get((int)((double)(list2.size() - 1) * doubleVal));
      }
   }
}
