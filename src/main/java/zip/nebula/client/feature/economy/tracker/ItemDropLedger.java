package zip.nebula.client.feature.economy.tracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.economy.bazaar.RecipeCompressionGraph;
public final class ItemDropLedger {
   public final Function1 transformCallback;
   public final List items;
   public final HashMap entryMap;
   public final List primaryItems;

   public static final CharSequence resolveCharSequence(long longVal, ItemDropLedger.PrimaryNamedEntry primaryNamedEntry) {
      String text = primaryNamedEntry.getText();
      long val = (longVal - primaryNamedEntry.getPrimaryTimestamp()) / (long)1000;
      long timestamp = primaryNamedEntry.getTimestamp();
      return text + " " + timestamp + " (" + val + "s)";
   }

   public static final boolean isState(ItemDropLedger.PrimaryNamedEntry primaryNamedEntry) {
      return primaryNamedEntry.getTimestamp() <= 0L;
   }

   public final void processTarget() {
      if (!this.items.isEmpty() || !this.entryMap.isEmpty() || !this.primaryItems.isEmpty()) {
         ProfitTrackerLogger.INSTANCE
            .logProfitPrimary(
               "Item ledger cleared. " + this.formatText(System.currentTimeMillis()).replace("\n", ", ")
            );
      }

      this.items.clear();
      this.entryMap.clear();
      this.primaryItems.clear();
   }

   public final void registerText(String str, int idx, long longVal) {
      RecipeCompressionGraph.Family family = (RecipeCompressionGraph.Family)this.transformCallback.invoke(str);
      this.primaryItems.add(new ItemDropLedger.PrimaryNamedEntry(str, family.getRoot(), (long)idx * family.getFactor(), longVal));
      long val = (long)idx * family.getFactor();
      String root = family.getRoot();
      long val2 = val;
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("Expecting RNG drop " + idx + "x " + str + " (" + val2 + " " + root + "), counts in 60000ms unless a gain covers it");
   }

   public static final CharSequence resolveCharSequence(Pair pair) {
      return pair.getFirst() + " " + pair.getSecond();
   }

   public final String formatText(long longVal) {
      StringBuilder sb = new StringBuilder();
      sb.append("Pending inventory: ");
      CharSequence str = KotlinStdlib.joinToString(this.items, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) namedEntry -> ItemDropLedger.resolveCharSequenceAlt(longVal, (ItemDropLedger.NamedEntry) namedEntry)), 31);
      Object obj;
      if (str.length() == 0) {
         obj = "none";
      } else {
         obj = str;
      }

      String text2 = (String)obj;
      sb.append(text2).append('\n');
      sb.append("Debts: ");
      str = KotlinStdlib.joinToString(this.entryMap.entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> ItemDropLedger.getCharSequence((java.util.Map.Entry) entry)), 31);
      if (str.length() == 0) {
         obj = "none";
      } else {
         obj = str;
      }

      String text3 = (String)obj;
      sb.append(text3).append('\n');
      sb.append("RNG expectations: ");
      obj = sb;
      CharSequence formatted = KotlinStdlib.joinToString(this.primaryItems, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) primaryNamedEntry -> ItemDropLedger.resolveCharSequence(longVal, (ItemDropLedger.PrimaryNamedEntry) primaryNamedEntry)), 31);
      Object item;
      if (formatted.length() == 0) {
         item = "none";
         obj = sb;
      } else {
         item = formatted;
      }

      ((StringBuilder)obj).append((String)item);
      return sb.toString();
   }

   public static final boolean isItems(List list) {
      return list.isEmpty();
   }

   public final List resolveItems(long longVal) {
      List list = CollectionsKt.toMutableList(this.resolveItems(this.resolveItemsSecondary(longVal), longVal));
      Iterable primaryItems2 = this.primaryItems;
      Collection list2 = new ArrayList();

      for (Object item : primaryItems2) {
         ItemDropLedger.PrimaryNamedEntry primaryNamedEntry = (ItemDropLedger.PrimaryNamedEntry)item;
         if (primaryNamedEntry.getTimestamp() > 0L) {
            list2.add(item);
         }
      }

      primaryItems2 = (List)list2;
      Collection collection = list;

      for (Object item2 : primaryItems2) {
         ItemDropLedger.PrimaryNamedEntry primaryNamedEntry2 = (ItemDropLedger.PrimaryNamedEntry)item2;
         collection.add(new ItemDropLedger.Gain(primaryNamedEntry2.getText(), primaryNamedEntry2.getTimestamp()));
      }

      this.processTarget();
      return list;
   }

   private List resolveItems(List list, long longVal) {
      List list2 = new ArrayList();
      Iterable iterable = list;
      Map map = new LinkedHashMap();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         String root = ((RecipeCompressionGraph.Family)this.transformCallback.invoke(pair.getFirst())).getRoot();
         Object obj = map.get(root);
         Object item3;
         if (obj == null) {
            List list3 = new ArrayList();
            map.put(root, list3);
            item3 = list3;
         } else {
            item3 = obj;
         }

         List list4 = (List)item3;
         list4.add(item);
      }

      for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         String key = (String)entry2.getKey();
         List value = (List)entry2.getValue();
         HashMap map2 = new HashMap();

         for (Pair pair2 : ((Iterable<kotlin.Pair>)(value))) {
            String str = (String)pair2.component1();
            long val = ((Number)pair2.component2()).longValue();
            map2.merge(
               str,
               val * ((RecipeCompressionGraph.Family)this.transformCallback.invoke(str)).getFactor(),
               ((java.util.function.BiFunction) (arg, obj3) -> ItemDropLedger.resolveTimestamp(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxLong(objVal)) + (KotlinReflectBridge.unboxLong(obj2))), arg, obj3))
            );
         }

         long val2 = CollectionsKt.sumOfLong(map2.values());
         String formatted = KotlinStdlib.joinToString(map2.entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> ItemDropLedger.getCharSequencePrimary((java.util.Map.Entry) entry)), 31);
         if (val2 < 0L) {
            Map entryMap2 = this.entryMap;
            Object item4 = entryMap2.get(key);
            Object item5;
            if (item4 == null) {
               List list5 = new ArrayList();
               entryMap2.put(key, list5);
               item5 = list5;
            } else {
               item5 = item4;
            }

            Collection collection = (Collection)item5;
            collection.add(new ItemDropLedger.StateData(-val2, longVal));
            item5 = ProfitTrackerLogger.INSTANCE;
            List list6 = (List)this.entryMap.get(key);
            if (list6 == null) {
               list6 = CollectionsKt.emptyList();
            }

            Iterable iterable2 = list6;
            ProfitTrackerLogger profitTrackerLogger = (ProfitTrackerLogger)item5;
            long val3 = 0L;

            for (Object item2 : iterable2) {
               ItemDropLedger.StateData stateData2 = (ItemDropLedger.StateData)item2;
               long timestamp = stateData2.getTimestamp();
               val3 += timestamp;
            }

            profitTrackerLogger.logProfitPrimary("Family " + key + " net " + val2 + " (" + formatted + "), added as debt for 60000ms, total debt " + val3);
         }

         if (val2 == 0L) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Family " + key + " net 0 (" + formatted + "), items only moved");
         }

         if (val2 > 0L) {
            long val4 = val2;
            List list7 = (List)this.entryMap.get(key);
            if (list7 == null) {
               list7 = CollectionsKt.emptyList();
            }

            for (ItemDropLedger.StateData stateData3 : ((Iterable<ItemDropLedger.StateData>)(list7))) {
               long val5 = Math.min(stateData3.getTimestamp(), val2);
               stateData3.setTimestamp(stateData3.getTimestamp() - val5);
               val2 -= val5;
            }

            list7 = (List)this.entryMap.get(key);
            if (list7 != null) {
               CollectionsKt.removeAll(list7, ((kotlin.jvm.functions.Function1) stateData -> ItemDropLedger.isStateAlt((ItemDropLedger.StateData) stateData)));
            }

            if (val2 <= 0L) {
               ProfitTrackerLogger.INSTANCE.logProfitPrimary("Family " + key + " net +" + val4 + " (" + formatted + "), fully absorbed by debt");
            } else {
               long val6 = val2;

               for (ItemDropLedger.PrimaryNamedEntry primaryNamedEntry2 : ((Iterable<ItemDropLedger.PrimaryNamedEntry>)(this.primaryItems))) {
                  if (Objects.equals(primaryNamedEntry2.getPrimaryText(), key)) {
                     long val7 = Math.min(primaryNamedEntry2.getTimestamp(), val6);
                     primaryNamedEntry2.setTimestamp(primaryNamedEntry2.getTimestamp() - val7);
                     val6 -= val7;
                  }
               }

               CollectionsKt.removeAll(this.primaryItems, ((kotlin.jvm.functions.Function1) primaryNamedEntry -> ItemDropLedger.isState((ItemDropLedger.PrimaryNamedEntry) primaryNamedEntry)));
               Iterable entries = map2.entrySet();
               Iterator it = entries.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               }

               Object item6 = it.next();
               if (!it.hasNext()) {
                  list7 = (List)item6;
               } else {
                  Entry entry3 = (Entry)item6;
                  long val8 = ((Number)entry3.getValue()).longValue();

                  do {
                     Object item7 = it.next();
                     Entry entry4 = (Entry)item7;
                     long val9 = ((Number)entry4.getValue()).longValue();
                     if (val8 < val9) {
                        item6 = item7;
                        val8 = val9;
                     }
                  } while (it.hasNext());

                  list7 = (List)item6;
               }

               String key2 = (String)((Entry)list7).getKey();
               ItemDropLedger.Gain gain = new ItemDropLedger.Gain(key2, val2);
               long val10 = val4 - val2;
               long val11 = val2 - val6;
               String key3 = gain.getKey();
               long val12 = val11;
               long val13 = val10;
               ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                  "Family "
                     + key
                     + " net +"
                     + val4
                     + " ("
                     + formatted
                     + "), "
                     + val13
                     + " paid debt, "
                     + val12
                     + " covered RNG drops, gain "
                     + val2
                     + " root units as "
                     + key3
               );
               list2.add(gain);
            }
         }
      }

      return list2;
   }

   public static final CharSequence resolveCharSequencePrimary(Pair pair) {
      return pair.getFirst() + " " + pair.getSecond();
   }

   public ItemDropLedger(Function1 transformCallback2) {
      this.transformCallback = transformCallback2;
      this.items = new ArrayList();
      this.entryMap = new HashMap();
      this.primaryItems = new ArrayList();
   }

   public static final CharSequence getCharSequence(Entry entry) {
      String key = (String)entry.getKey();
      List value = (List)entry.getValue();
      Iterable iterable = value;
      long val = 0L;

      for (Object item : iterable) {
         ItemDropLedger.StateData stateData = (ItemDropLedger.StateData)item;
         long timestamp = stateData.getTimestamp();
         val += timestamp;
      }

      return key + " " + val;
   }

   public final List resolveItemsPrimary(long longVal) {
      List list2 = new ArrayList();
      ItemDropLedger.NamedEntry namedEntry = (ItemDropLedger.NamedEntry)CollectionsKt.firstOrNull(this.items);
      if (namedEntry != null && longVal - namedEntry.getPrimaryTimestamp() >= 40000L) {
         List list3 = this.resolveItemsSecondary(longVal - 2000L);
         ProfitTrackerLogger.INSTANCE
            .logProfitPrimary(
               "No sack message for 40000ms, settling "
                  + list3.size()
                  + " inventory change(s) alone: "
                  + KotlinStdlib.joinToString(list3, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pair -> ItemDropLedger.resolveCharSequence((kotlin.Pair) pair)), 31)
            );
         CollectionsKt.addAll(list2, this.resolveItems(list3, longVal));
      }

      Iterable primaryItems2 = this.primaryItems;
      Collection list4 = new ArrayList();

      for (Object item : primaryItems2) {
         ItemDropLedger.PrimaryNamedEntry primaryNamedEntry = (ItemDropLedger.PrimaryNamedEntry)item;
         if (longVal - primaryNamedEntry.getPrimaryTimestamp() >= 60000L) {
            list4.add(item);
         }
      }

      List list5 = (List)list4;
      CollectionsKt.removeAll(this.primaryItems, CollectionsKt.toSet(list5));

      for (ItemDropLedger.PrimaryNamedEntry primaryNamedEntry2 : ((Iterable<ItemDropLedger.PrimaryNamedEntry>)(list5))) {
         if (primaryNamedEntry2.getTimestamp() > 0L) {
            String text = primaryNamedEntry2.getText();
            String primaryText = primaryNamedEntry2.getPrimaryText();
            long timestamp = primaryNamedEntry2.getTimestamp();
            String str = text;
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("RNG drop " + str + " never showed up in inventory or sacks, counting " + timestamp + " " + primaryText);
         }
      }

      primaryItems2 = list5;
      list4 = new ArrayList();

      for (Object item2 : primaryItems2) {
         ItemDropLedger.PrimaryNamedEntry primaryNamedEntry3 = (ItemDropLedger.PrimaryNamedEntry)item2;
         if (primaryNamedEntry3.getTimestamp() > 0L) {
            list4.add(item2);
         }
      }

      primaryItems2 = (List)list4;
      Collection collection = list2;

      for (Object item3 : primaryItems2) {
         ItemDropLedger.PrimaryNamedEntry primaryNamedEntry4 = (ItemDropLedger.PrimaryNamedEntry)item3;
         collection.add(new ItemDropLedger.Gain(primaryNamedEntry4.getText(), primaryNamedEntry4.getTimestamp()));
      }

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(this.entryMap.entrySet()))) {
         String key = (String)entry.getKey();
         List value = (List)entry.getValue();
         Iterable iterable = value;
         Collection list6 = new ArrayList();

         for (Object item4 : iterable) {
            ItemDropLedger.StateData stateData = (ItemDropLedger.StateData)item4;
            if (longVal - stateData.getPrimaryTimestamp() >= 60000L) {
               list6.add(item4);
            }
         }

         List list7 = (List)list6;
         if (!list7.isEmpty()) {
            iterable = list7;
            long val = 0L;

            for (Object item5 : iterable) {
               ItemDropLedger.StateData stateData2 = (ItemDropLedger.StateData)item5;
               long timestamp2 = stateData2.getTimestamp();
               val += timestamp2;
            }

            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Debt of " + val + " " + key + " expired, later gains of it count again");
         }

         CollectionsKt.removeAll(value, CollectionsKt.toSet(list7));
      }

      CollectionsKt.removeAll(this.entryMap.values(), ((kotlin.jvm.functions.Function1) list -> ItemDropLedger.isItems((java.util.List) list)));
      return list2;
   }

   public static final CharSequence getCharSequencePrimary(Entry entry) {
      return entry.getKey() + " " + entry.getValue();
   }

   public static final CharSequence getCharSequenceSecondary(Entry entry) {
      return entry.getKey() + " " + entry.getValue();
   }

   private List resolveItemsSecondary(long longVal) {
      Iterable items2 = this.items;
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();

      for (Object item : items2) {
         ItemDropLedger.NamedEntry namedEntry = (ItemDropLedger.NamedEntry)item;
         if (namedEntry.getPrimaryTimestamp() <= longVal) {
            list.add(item);
         } else {
            list2.add(item);
         }
      }

      Pair pair = new Pair(list, list2);
      List list3 = (List)pair.component1();
      List list4 = (List)pair.component2();
      this.items.clear();
      CollectionsKt.addAll(this.items, list4);
      Iterable iterable = list3;
      Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         ItemDropLedger.NamedEntry namedEntry2 = (ItemDropLedger.NamedEntry)item2;
         list5.add(TuplesKt.to(namedEntry2.getText(), namedEntry2.getTimestamp()));
      }

      return (List)list5;
   }

   public final List resolveItemsAlt(Map map, long longVal) {
      List list = this.resolveItemsSecondary(longVal - 2000L);
      String str = KotlinStdlib.joinToString(map.entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> ItemDropLedger.getCharSequenceSecondary((java.util.Map.Entry) entry)), 31);
      int count = list.size();
      String formatted = KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pair -> ItemDropLedger.resolveCharSequencePrimary((kotlin.Pair) pair)), 31);
      int idx = count;
      String text2 = str;
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("Settling sack message " + text2 + " with " + idx + " inventory change(s): " + formatted);
      Collection collection = list;
      Collection list2 = new ArrayList(map.size());

      for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         String key = (String)entry2.getKey();
         int index = ((Number)entry2.getValue()).intValue();
         list2.add(TuplesKt.to(key, (long)index));
      }

      List list3 = CollectionsKt.plus(collection, (List)list2);
      return this.resolveItems(list3, longVal);
   }

   public static final boolean isStateAlt(ItemDropLedger.StateData stateData) {
      return stateData.getTimestamp() <= 0L;
   }

   public final void registerTextPrimary(String str, int idx, long longVal) {
      this.items.add(new ItemDropLedger.NamedEntry(str, (long)idx, longVal));
      String text2 = idx > 0 ? "+" : "";
      int count = this.items.size();
      String text3 = text2;
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("Inventory " + text3 + idx + " " + str + " (" + count + " pending)");
   }

   public static final Long resolveTimestamp(Function2 block, Object obj, Object obj2) {
      return (Long)block.invoke(obj, obj2);
   }

   public static final CharSequence resolveCharSequenceAlt(long longVal, ItemDropLedger.NamedEntry namedEntry) {
      String text = namedEntry.getText();
      long val = (longVal - namedEntry.getPrimaryTimestamp()) / (long)1000;
      long timestamp = namedEntry.getTimestamp();
      return text + " " + timestamp + " (" + val + "s)";
   }


   public static final class NamedEntry {
      public final String text;
      public final long timestamp;
      public final long primaryTimestamp;

      public NamedEntry(String text2, long timestamp2, long primaryTimestamp2) {
         this.text = text2;
         this.timestamp = timestamp2;
         this.primaryTimestamp = primaryTimestamp2;
      }

      public final String getText() {
         return this.text;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final long getPrimaryTimestamp() {
         return this.primaryTimestamp;
      }
   }

   public static final class Gain {
      public final String key;
      public final long rootUnits;

      public Gain(String key2, long rootUnits2) {
         this.key = key2;
         this.rootUnits = rootUnits2;
      }

      public final String getKey() {
         return this.key;
      }

      public final long getRootUnits() {
         return this.rootUnits;
      }

      @Override
      public String toString() {
         long rootUnits2 = this.rootUnits;
         String key2 = this.key;
         return "Gain(key=" + key2 + ", rootUnits=" + rootUnits2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.key.hashCode();
         return idx * 31 + Long.hashCode(this.rootUnits);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ItemDropLedger.Gain)) {
            return false;
         } else {
            ItemDropLedger.Gain gain = (ItemDropLedger.Gain)other;
            return (Objects.equals(this.key, gain.key)) && (this.rootUnits == gain.rootUnits);
         }
      }
   }

   public static final class StateData {
      public long timestamp;
      public final long primaryTimestamp;

      public StateData(long timestamp2, long primaryTimestamp2) {
         this.timestamp = timestamp2;
         this.primaryTimestamp = primaryTimestamp2;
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
   }


   public static final class PrimaryNamedEntry {
      public final String text;
      public final String primaryText;
      public long timestamp;
      public final long primaryTimestamp;

      public PrimaryNamedEntry(String text2, String primaryText2, long timestamp2, long primaryTimestamp2) {
         this.text = text2;
         this.primaryText = primaryText2;
         this.timestamp = timestamp2;
         this.primaryTimestamp = primaryTimestamp2;
      }

      public final String getText() {
         return this.text;
      }

      public final String getPrimaryText() {
         return this.primaryText;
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
   }
}
