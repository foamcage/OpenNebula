package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftObjectiveKind;
public final class MineshaftStopGraphPlanner {
   public final HashMap entriesMap = new HashMap();
   public final HashMap secondaryEntriesMap = new HashMap();
   public int count;

   public final int getCount() {
      return this.count;
   }

   public final void clearState() {
      int idx = this.count++;
      this.secondaryEntriesMap.clear();
   }

   public final List resolveSecondaryEntries(List list, MineshaftTourStop mineshaftTourStop) {
      ArrayList list2 = new ArrayList();
      if (mineshaftTourStop != null && !this.secondaryEntriesMap.containsKey(mineshaftTourStop.getId())) {
         list2.add(TuplesKt.to(null, mineshaftTourStop));
      }

      Iterable iterable = list;
      Collection list3 = new ArrayList();

      for (Object item : iterable) {
         MineshaftTourStop mineshaftTourStop2 = (MineshaftTourStop)item;
         if (mineshaftTourStop2.getKind() != MineshaftObjectiveKind.MOBS) {
            list3.add(item);
         }
      }

      List list4 = (List)list3;

      for (MineshaftTourStop mineshaftTourStop3 : ((Iterable<MineshaftTourStop>)(list4))) {
         for (MineshaftTourStop mineshaftTourStop4 : ((Iterable<MineshaftTourStop>)(list4))) {
            if (!Objects.equals(mineshaftTourStop4.getId(), mineshaftTourStop3.getId())) {
               HashMap map = (HashMap)this.entriesMap.get(mineshaftTourStop3.getId());
               if (!(map != null) || (!map.containsKey(mineshaftTourStop4.getId()))) {
                  list2.add(TuplesKt.to(mineshaftTourStop3, mineshaftTourStop4));
               }
            }
         }
      }

      return list2;
   }

   public final void updateEntriesMap(MineshaftTourStop mineshaftTourStop, MineshaftTourStop mineshaftTourStop2, int idx, Double doubleVal) {
      if (mineshaftTourStop != null) {
         Map entriesMap2 = this.entriesMap;
         String id = mineshaftTourStop.getId();
         Object obj = entriesMap2.get(id);
         Object item;
         if (obj == null) {
            HashMap map = new HashMap();
            entriesMap2.put(id, map);
            item = map;
         } else {
            item = obj;
         }

         entriesMap2 = (Map)item;
         entriesMap2.put(mineshaftTourStop2.getId(), doubleVal);
      } else if (idx == this.count) {
         this.secondaryEntriesMap.put(mineshaftTourStop2.getId(), doubleVal);
      }
   }

   public final boolean shouldSecondaryEntries(MineshaftTourStop mineshaftTourStop) {
      return Intrinsics.areEqual((Double)this.secondaryEntriesMap.get(mineshaftTourStop.getId()), 1.0E9);
   }

   public final MineshaftStopPlan resolveMineshaftStop(List list, ShaftPoint shaftPoint, String str) {
      Map map = this.resolveEntries(list, shaftPoint, str);
      Iterable iterable = list;
      ArrayList list2 = new ArrayList();
      ArrayList list3 = new ArrayList();

      for (Object item : iterable) {
         MineshaftTourStop mineshaftTourStop = (MineshaftTourStop)item;
         if (((Number)MapsKt.getValue(map, mineshaftTourStop.getId())).doubleValue() < 1.0E9) {
            list2.add(item);
         } else {
            list3.add(item);
         }
      }

      Pair pair = new Pair(list2, list3);
      List list4 = (List)pair.component1();
      List list5 = (List)pair.component2();
      List list6 = this.resolveItemsSecondary(list4, map);
      return new MineshaftStopPlan(list6, this.resolveItems(list6, map), list5);
   }

   private Map resolveEntries(List list, ShaftPoint shaftPoint, String str) {
      Iterable iterable = list;
      int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
      Map map = new LinkedHashMap(idx);

      for (Object item : iterable) {
         MineshaftTourStop mineshaftTourStop = (MineshaftTourStop)item;
         String id = mineshaftTourStop.getId();
         Double value = (Double)this.secondaryEntriesMap.get(mineshaftTourStop.getId());
         double value2;
         if (value != null) {
            value2 = value;
         } else {
            Double value3;
            if (str != null) {
               String text = id;
               HashMap map2 = (HashMap)this.entriesMap.get(str);
               value3 = map2 != null ? (Double)map2.get(mineshaftTourStop.getId()) : null;
               id = text;
            } else {
               value3 = null;
            }

            value2 = value3 != null ? value3 : this.resolveAmount(shaftPoint, mineshaftTourStop.getSpot());
         }

         Pair pair = TuplesKt.to(id, value2);
         map.put(pair.getFirst(), pair.getSecond());
      }

      return map;
   }

   private double resolveEntriesMap(MineshaftTourStop mineshaftTourStop, MineshaftTourStop mineshaftTourStop2) {
      HashMap map = (HashMap)this.entriesMap.get(mineshaftTourStop.getId());
      if (map != null) {
         Double value = (Double)map.get(mineshaftTourStop2.getId());
         if (value != null) {
            return value;
         }
      }

      return this.resolveAmount(mineshaftTourStop.getSpot(), mineshaftTourStop2.getSpot());
   }

   private double resolveAmount(ShaftPoint shaftPoint, ShaftPoint shaftPoint2) {
      double value = shaftPoint.getX() - shaftPoint2.getX();
      double value2 = shaftPoint.getZ() - shaftPoint2.getZ();
      return Math.sqrt(value * value + value2 * value2) * 1.09 + Math.abs(shaftPoint.getY() - shaftPoint2.getY()) * 1.6;
   }

   private List resolveItems(List list, Map map) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int idx = 0;

      for (Object item : iterable) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         MineshaftTourStop mineshaftTourStop = (MineshaftTourStop)item;
         list2.add(
            index == 0 ? ((Number)MapsKt.getValue(map, mineshaftTourStop.getId())).doubleValue() : this.resolveEntriesMap((MineshaftTourStop)list.get(index - 1), mineshaftTourStop)
         );
      }

      return (List)list2;
   }

   private List resolveItemsSecondary(List list, Map map) {
      if (list.size() > 13) {
         return this.collectItems(this.resolveItemsAltAlt(list, map), map);
      } else if (list.size() <= 1) {
         return list;
      } else {
         int idx = 0;
         int count2 = list.size();

         double[][] doubleValsArr;
         for (doubleValsArr = new double[count2][]; idx < count2; idx++) {
            int index = idx;
            int index2 = 0;
            int count3 = list.size();

            double[] doubleVals;
            for (doubleVals = new double[count3]; index2 < count3; index2++) {
               doubleVals[index2] = index == index2 ? 0.0 : this.resolveEntriesMap((MineshaftTourStop)list.get(index), (MineshaftTourStop)list.get(index2));
            }

            doubleValsArr[idx] = doubleVals;
         }

         double[] startCosts = new double[list.size()];
         for (idx = 0; idx < startCosts.length; idx++) {
            startCosts[idx] = ((Number)MapsKt.getValue(map, ((MineshaftTourStop)list.get(idx)).getId())).doubleValue();
         }

         Iterable iterable = this.resolveItemsAlt(doubleValsArr, startCosts);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            int index3 = ((Number)item).intValue();
            list2.add((MineshaftTourStop)list.get(index3));
         }

         return (List)list2;
      }
   }

   private List resolveItemsAlt(double[][] doubleValsArr, double[] doubleVals) {
      int length = doubleVals.length;
      int idx = 1 << length;
      int index = 0;

      double[][] doubleValsArr2;
      for (doubleValsArr2 = new double[idx][]; index < idx; index++) {
         int index2 = 0;

         double[] doubleVals2;
         for (doubleVals2 = new double[length]; index2 < length; index2++) {
            doubleVals2[index2] = Double.MAX_VALUE;
         }

         doubleValsArr2[index] = doubleVals2;
      }

      double[][] doubleValsArr3 = doubleValsArr2;
      int index3 = 0;

      int[][] idxsArr;
      for (idxsArr = new int[idx][]; index3 < idx; index3++) {
         int index4 = 0;

         int[] idxs;
         for (idxs = new int[length]; index4 < length; index4++) {
            idxs[index4] = -1;
         }

         idxsArr[index3] = idxs;
      }

      int[][] idxsArr2 = idxsArr;

      for (int i = 0; i < length; i++) {
         doubleValsArr3[1 << i][i] = doubleVals[i];
      }

      for (int j = 1; j < idx; j++) {
         for (int k = 0; k < length; k++) {
            double value = doubleValsArr3[j][k];
            if (value != Double.MAX_VALUE && (j & 1 << k) != 0) {
               for (int m = 0; m < length; m++) {
                  if ((j & 1 << m) == 0) {
                     int index5 = j | 1 << m;
                     double value2 = value + doubleValsArr[k][m];
                     if (value2 < doubleValsArr3[index5][m]) {
                        doubleValsArr3[index5][m] = value2;
                        idxsArr2[index5][m] = k;
                     }
                  }
               }
            }
         }
      }

      Iterable iterable = RangesKt.until(0, length);
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         int index6 = ((IntIterator)it).nextInt();
         int index7;
         if (!it.hasNext()) {
            index7 = index6;
         } else {
            int index8 = 0;
            double value3 = doubleValsArr3[idx - 1][index6];

            do {
               index8 = ((IntIterator)it).nextInt();
               double value4 = doubleValsArr3[idx - 1][index8];
               if (Double.compare(value3, value4) > 0) {
                  index6 = index8;
                  value3 = value4;
               }
            } while (it.hasNext());

            index7 = index6;
         }

         int index9 = index7;
         int index10 = idx - 1;
         ArrayList list = new ArrayList();

         while (index9 >= 0) {
            list.add(index9);
            int index11 = idxsArr2[index10][index9];
            index10 ^= 1 << index9;
            index9 = index11;
         }

         return CollectionsKt.reversed(list);
      }
   }

   private List resolveItemsAltAlt(List list, Map map) {
      Set set = CollectionsKt.toMutableSet(list);
      ArrayList list2 = new ArrayList();
      MineshaftTourStop mineshaftTourStop = null;

      while (!set.isEmpty()) {
         MineshaftTourStop mineshaftTourStop2 = mineshaftTourStop;
         Iterable iterable = set;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         }

         Object obj = it.next();
         Object item;
         if (!it.hasNext()) {
            item = obj;
         } else {
            MineshaftTourStop mineshaftTourStop3 = (MineshaftTourStop)obj;
            double value = mineshaftTourStop == null ? ((Number)MapsKt.getValue(map, mineshaftTourStop3.getId())).doubleValue() : this.resolveEntriesMap(mineshaftTourStop, mineshaftTourStop3);

            do {
               mineshaftTourStop3 = (MineshaftTourStop)it.next();
               MineshaftTourStop mineshaftTourStop4 = mineshaftTourStop3;
               double value2 = mineshaftTourStop2 == null ? ((Number)MapsKt.getValue(map, mineshaftTourStop4.getId())).doubleValue() : this.resolveEntriesMap(mineshaftTourStop2, mineshaftTourStop4);
               if (Double.compare(value, value2) > 0) {
                  obj = mineshaftTourStop3;
                  value = value2;
               }
            } while (it.hasNext());

            item = obj;
         }

         MineshaftTourStop mineshaftTourStop5 = (MineshaftTourStop)item;
         list2.add(mineshaftTourStop5);
         set.remove(mineshaftTourStop5);
         mineshaftTourStop = mineshaftTourStop5;
      }

      return list2;
   }

   private List collectItems(List list, Map map) {
      List list2 = list;
      boolean flag = true;

      while (flag) {
         flag = false;
         int idx = 0;

         for (int i = list2.size() - 1; idx < i; idx++) {
            int index = idx + 1;

            for (int j = list2.size(); index < j; index++) {
               List list3 = CollectionsKt.plus(
                  CollectionsKt.plus(list2.subList(0, idx), CollectionsKt.reversed(list2.subList(idx, index + 1))), list2.subList(index + 1, list2.size())
               );
               if (CollectionsKt.sumOfDouble(this.resolveItems(list3, map)) + 1.0E-9 < CollectionsKt.sumOfDouble(this.resolveItems(list2, map))) {
                  list2 = list3;
                  flag = true;
               }
            }
         }
      }

      return list2;
   }

}
