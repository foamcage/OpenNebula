package zip.nebula.client.feature.dungeonutils.map;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
public final class DungeonMainPathResolver {
   public final Map entries;
   public final Map secondaryEntries;
   public final Map altEntries;
   public final Map fallbackEntries;
   public final LinkedHashSet orderedSet;
   public Integer count;
   public String text;
   public static final int secondaryCount;

   public static int resolveCount() {
      return 95;
   }

   public final DungeonMainPathResolver.Split extractText(int idx) {
      if (this.text == null && !this.orderedSet.contains(Integer.valueOf(idx)) && this.altEntries.containsKey(idx)) {
         LinkedHashSet set = new LinkedHashSet();

         Integer intVal;
         for (intVal = idx; intVal != null && !this.orderedSet.contains(intVal); intVal = (Integer)this.altEntries.get(intVal)) {
            set.add(intVal);
         }

         if (Objects.equals(intVal, this.count)) {
            return null;
         } else {
            LinkedHashSet set2 = new LinkedHashSet();
            LinkedHashSet set3 = new LinkedHashSet();
            Integer intVal2 = (Integer)this.altEntries.get(idx);
            if (intVal2 != null && !this.orderedSet.contains(intVal2)) {
               Iterator it = this.resolveSecondaryEntries(intVal2).iterator();

               while (it.hasNext()) {
                  int index = ((Number)it.next()).intValue();
                  if (index != idx && this.shouldEntries(index)) {
                     set2.add(Integer.valueOf(index));
                  }
               }
            }

            Iterable iterable = this.resolveSecondaryEntries(idx);

            for (Object item : iterable) {
               int index2 = ((Number)item).intValue();
               this.recordEntries(index2, set3);
            }

            set3.removeAll(SetsKt.plus(set, set2));
            Iterable iterable2 = SetsKt.plus(set, set2);
            Comparator entryComparator = ((java.util.Comparator) (first, second) -> DungeonMainPathResolver.compareEntryEntries(this, first, second));
            List list = CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         int cmpIdx = (entryComparator).compare(_cmpA1, _cmpB1);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            int cmpIdx3 = ((Number)_cmpA1).intValue();
            Comparable cmpComparable = cmpIdx3;
            cmpIdx3 = ((Number)_cmpB1).intValue();
            Comparable cmpComparable2 = cmpComparable;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, cmpIdx3);
         }

         return cmpIdx2;
      }));
            return new DungeonMainPathResolver.Split(set, set2, set3, list);
         }
      } else {
         return null;
      }
   }

   public final Map getFallbackEntries() {
      return this.fallbackEntries;
   }

   public final LinkedHashSet getOrderedSet() {
      return this.orderedSet;
   }

   public final String getText() {
      return this.text;
   }


   private void recordEntries(int idx, Set set) {
      if (set.add(idx) && !((DungeonMainPathResolver.Room)MapsKt.getValue(this.entries, Integer.valueOf(idx))).isTerminal()) {
         Iterable iterable = this.resolveSecondaryEntries(idx);

         for (Object item : iterable) {
            int index = ((Number)item).intValue();
            this.recordEntries(index, set);
         }
      }
   }

   private List resolveSecondaryEntries(int idx) {
      Iterable value = (Iterable)MapsKt.getValue(this.secondaryEntries, Integer.valueOf(idx));
      Collection list = new ArrayList();

      for (Object item : value) {
         int index = ((Number)item).intValue();
         Integer intVal = (Integer)this.altEntries.get(index);
         if (intVal != null && intVal == idx) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public DungeonMainPathResolver(Map entries2, Collection collection, Integer intVal, Integer intVal2, Collection collection2) {
      super();
      this.entries = entries2;
      Iterable keys = this.entries.keySet();
      LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(keys, 10)), 16));
      Map map2 = map;
      int idx = 0;

      for (Object item : keys) {
         int index = ((Number)item).intValue();
         LinkedHashSet set = new LinkedHashSet();
         map2.put(item, set);
      }

      this.secondaryEntries = map2;
      this.altEntries = new LinkedHashMap();
      this.fallbackEntries = new LinkedHashMap();
      this.orderedSet = new LinkedHashSet();
      keys = collection;

      for (Object item2 : keys) {
         Pair pair = (Pair)item2;
         idx = 0;
         int index2 = ((Number)pair.component1()).intValue();
         int index3 = ((Number)pair.component2()).intValue();
         if (index2 != index3 && this.entries.containsKey(index2) && this.entries.containsKey(index3)) {
            ((LinkedHashSet)MapsKt.getValue(this.secondaryEntries, Integer.valueOf(index2))).add(Integer.valueOf(index3));
            ((LinkedHashSet)MapsKt.getValue(this.secondaryEntries, Integer.valueOf(index3))).add(Integer.valueOf(index2));
         }
      }

      if (intVal != null && this.entries.containsKey(intVal)) {
         Pair[] pairs = new Pair[]{TuplesKt.to(intVal, null)};
         Map map3 = MapsKt.mutableMapOf(pairs);
         ArrayDeque arrayDeque = new ArrayDeque();
         arrayDeque.add(intVal);
         ArrayDeque arrayDeque2 = arrayDeque;
         boolean matched = false;

         while (!arrayDeque2.isEmpty()) {
            int index4 = ((Number)arrayDeque2.removeFirst()).intValue();
            Iterator it = ((LinkedHashSet)MapsKt.getValue(this.secondaryEntries, Integer.valueOf(index4))).iterator();

            while (it.hasNext()) {
               idx = ((Number)it.next()).intValue();
               Integer intVal3 = (Integer)map3.get(index4);
               if (intVal3 == null || idx != intVal3) {
                  if (map3.containsKey(idx)) {
                     matched = true;
                  } else {
                     map3.put(idx, index4);
                     arrayDeque2.add(idx);
                  }
               }
            }
         }

         boolean matched2 = intVal2 != null && map3.containsKey(intVal2);
         Iterable iterable = collection2;
         int index5 = 0;
         Object list = new ArrayList();
         boolean matched3 = false;

         for (Object item3 : iterable) {
            Pair pair2 = (Pair)item3;
            Integer[] intVals = new Integer[]{(Integer)pair2.getFirst(), (Integer)pair2.getSecond()};
            Iterable iterable2 = CollectionsKt.listOf(intVals);
            CollectionsKt.addAll(((Collection) list), iterable2);
         }

         Iterable iterable3 = (List)list;
         index5 = 0;
         list = new ArrayList();
         matched3 = false;

         for (Object item4 : iterable3) {
            int index6 = ((Number)item4).intValue();
            if (map3.containsKey(index6)) {
               ((Collection) list).add(item4);
            }
         }

         Set set2 = CollectionsKt.toMutableSet((List)list);
         if (matched2) {
            set2.add(intVal2);
         }

         if (matched) {
            this.text = "Room connections are ambiguous";
         } else if (set2.isEmpty()) {
            this.text = "The main path is not known yet";
         } else {
            Iterator it2 = set2.iterator();

            while (it2.hasNext()) {
               index5 = ((Number)it2.next()).intValue();

               for (Integer intVal4 = index5; intVal4 != null; intVal4 = (Integer)map3.get(intVal4)) {
                  this.orderedSet.add(intVal4);
               }
            }

            Iterable orderedSet2 = this.orderedSet;
            Collection list2 = new ArrayList();
            int index7 = 0;

            for (Object item5 : orderedSet2) {
               int index8 = ((Number)item5).intValue();
               Iterable value = (Iterable)MapsKt.getValue(this.secondaryEntries, Integer.valueOf(index8));
               int index9;
               if (value instanceof Collection && ((Collection)value).isEmpty()) {
                  index9 = 0;
               } else {
                  int index10 = 0;

                  for (Object item6 : value) {
                     int index11 = ((Number)item6).intValue();
                     if (this.orderedSet.contains(Integer.valueOf(index11))) {
                        if (++index10 < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index9 = index10;
               }

               if (index9 == 1) {
                  list2.add(item5);
               }
            }

            List list3 = (List)list2;
            if (list3.size() == 2 && list3.contains(intVal) && (!matched2 || list3.contains(intVal2))) {
               if (!matched2) {
                  Iterable iterable4 = list3;
                  list = null;
                  matched3 = false;

                  for (Object item7 : iterable4) {
                     int index12 = ((Number)item7).intValue();
                     if (intVal == null || index12 != intVal) {
                        if (matched3) {
                           throw new IllegalArgumentException("Collection contains more than one matching element.");
                        }

                        list = item7;
                        matched3 = true;
                     }
                  }

                  if (!matched3) {
                     throw new NoSuchElementException("Collection contains no element matching the predicate.");
                  }

                  this.count = (java.lang.Integer)(list);
               }

               Iterable orderedSet3 = this.orderedSet;

               for (Object item8 : orderedSet3) {
                  index7 = ((Number)item8).intValue();
                  this.altEntries.put(index7, null);
                  this.fallbackEntries.put(index7, 0);
                  arrayDeque2.add(index7);
               }

               while (!arrayDeque2.isEmpty()) {
                  index5 = ((Number)arrayDeque2.removeFirst()).intValue();
                  if (this.orderedSet.contains(Integer.valueOf(index5))
                     || !((DungeonMainPathResolver.Room)MapsKt.getValue(this.entries, Integer.valueOf(index5))).isTerminal()) {
                     Iterator it3 = ((LinkedHashSet)MapsKt.getValue(this.secondaryEntries, Integer.valueOf(index5))).iterator();

                     while (it3.hasNext()) {
                        int index13 = ((Number)it3.next()).intValue();
                        if (!this.altEntries.containsKey(index13)) {
                           this.altEntries.put(index13, index5);
                           this.fallbackEntries.put(index13, ((Number)MapsKt.getValue(this.fallbackEntries, Integer.valueOf(index5))).intValue() + 1);
                           arrayDeque2.add(index13);
                        }
                     }
                  }
               }
            } else {
               this.text = "Main path connections are ambiguous";
            }
         }
      } else {
         this.text = "The entrance is not known yet";
      }
   }

   static {
      if (resolveCount() == 0) {
      }

      secondaryCount = 8;
   }


   private boolean shouldEntries(int idx) {
      DungeonMainPathResolver.Room value = (DungeonMainPathResolver.Room)MapsKt.getValue(this.entries, Integer.valueOf(idx));
      return value.isTerminal() || value.isConnectionsKnown() && this.resolveSecondaryEntries(idx).isEmpty();
   }

   public static final class Split {
      public final Set branch;
      public final Set siblings;
      public final Set next;
      public final List orderedRooms;

      public final List getOrderedRooms() {
         return this.orderedRooms;
      }

      public final Set getBranch() {
         return this.branch;
      }

      public Split(Set branch2, Set siblings2, Set next2, List orderedRooms2) {
         this.branch = branch2;
         this.siblings = siblings2;
         this.next = next2;
         this.orderedRooms = orderedRooms2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DungeonMainPathResolver.Split)) {
            return false;
         } else {
            DungeonMainPathResolver.Split split = (DungeonMainPathResolver.Split)other;
            if (!Objects.equals(this.branch, split.branch)) {
               return false;
            } else if (!Objects.equals(this.siblings, split.siblings)) {
               return false;
            } else {
               return (Objects.equals(this.next, split.next)) && (Objects.equals(this.orderedRooms, split.orderedRooms));
            }
         }
      }

      @Override
      public String toString() {
         List orderedRooms2 = this.orderedRooms;
         Set next2 = this.next;
         Set siblings2 = this.siblings;
         Set branch2 = this.branch;
         return "Split(branch=" + branch2 + ", siblings=" + siblings2 + ", next=" + next2 + ", orderedRooms=" + orderedRooms2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.branch.hashCode();
         idx = idx * 31 + this.siblings.hashCode();
         idx = idx * 31 + this.next.hashCode();
         return idx * 31 + this.orderedRooms.hashCode();
      }

      public final Set getNext() {
         return this.next;
      }

      public final Set getSiblings() {
         return this.siblings;
      }
   }

   public static int compareEntryEntries(DungeonMainPathResolver capTarget, Object obj, Object obj2) {
      int idx = ((Number)obj2).intValue();
         Comparable comparable = (Comparable)capTarget.getFallbackEntries().get(idx);
         idx = ((Number)obj).intValue();
         Comparable comparable2 = comparable;
         return ComparisonsKt.compareValues(comparable2, (Comparable)capTarget.getFallbackEntries().get(idx));
   }

   public static final class Room {
      public final boolean terminal;
      public final boolean connectionsKnown;

      public Room(boolean terminal2, boolean connectionsKnown2) {
         this.terminal = terminal2;
         this.connectionsKnown = connectionsKnown2;
      }

      public Room(boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            flag2 = true;
         }

         this(flag, flag2);
      }

      public final boolean isTerminal() {
         return this.terminal;
      }

      public final boolean isConnectionsKnown() {
         return this.connectionsKnown;
      }

      @Override
      public String toString() {
         return "Room(terminal=" + this.terminal + ", connectionsKnown=" + this.connectionsKnown + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.terminal);
         return idx * 31 + Boolean.hashCode(this.connectionsKnown);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DungeonMainPathResolver.Room)) {
            return false;
         } else {
            DungeonMainPathResolver.Room room = (DungeonMainPathResolver.Room)other;
            return !(this.terminal != room.terminal) && (this.connectionsKnown == room.connectionsKnown);
         }
      }

      public Room() {
         this(false, false, 3, null);
      }
   }

}
