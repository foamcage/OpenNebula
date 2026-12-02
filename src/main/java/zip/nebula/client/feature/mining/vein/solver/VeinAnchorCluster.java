package zip.nebula.client.feature.mining.vein.solver;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class VeinAnchorCluster {
   public final int count;
   public final int countPrimary;
   public final List items;
   public final double distance;
   public final double distancePrimary;
   public final Function2 function;
   public final Function2 functionPrimary;
   public final long timestamp;

   public VeinAnchorCluster(int count2, int countPrimary2, List items2, double distance2, double distancePrimary2, Function2 function2, Function2 functionPrimary2, long timestamp2) {
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.items = items2;
      this.distance = distance2;
      this.distancePrimary = distancePrimary2;
      this.function = function2;
      this.functionPrimary = functionPrimary2;
      this.timestamp = timestamp2;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final double getDistance() {
      return this.distance;
   }

   public final double getDistancePrimary() {
      return this.distancePrimary;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final List getItems() {
      double value2 = this.distancePrimary - 0.3;
      double value3 = value2 * value2;
      int idx = (int)Math.ceil(value2 + 0.5);
      int index = (int)Math.floor(-value2 - 1.0 - this.distance);
      int index2 = (int)Math.ceil(1.0 + value2 - this.distance);
      HashMap map = new HashMap();
      LinkedHashMap map2 = new LinkedHashMap();

      for (BlockPos pos2 : ((Iterable<BlockPos>)(this.items))) {
         AABB bounds = new AABB(pos2);
         int index3 = -idx;
         for (; index3 <= idx; index3++) {
               int index4 = -idx;
               for (; index4 <= idx; index4++) {
                     for (int index5 = index; index5 <= index2; index5++) {
                           BlockPos pos3 = pos2.offset(index3, index5, index4);
                           Object vec2;
                           if (map.containsKey(pos3)) {
                              vec2 = map.get(pos3);
                           } else {
                              Vec3 vec3 = MiningVeinSiteEvaluator.INSTANCE.resolveStandFootPosition(pos3, this.function, this.functionPrimary);
                              map.put(pos3, vec3);
                              vec2 = vec3;
                           }

                           Vec3 vec4 = ((Vec3) vec2);
                           if (vec4 != null && !(bounds.distanceToSqr(vec4.add(0.0, this.distance, 0.0)) > value3)) {
                              Map map3 = map2;
                              Object obj = map3.get(pos3);
                              if (obj == null) {
                                 Object list = new ArrayList();
                                 map3.put(pos3, ((List) list));
                                 vec2 = ((list));
                              } else {
                                 vec2 = obj;
                              }

                              ((Collection)vec2).add(pos2);
                           }

                     }

                                    }

                        }
      }

      HashMap map4 = new HashMap();

      for (BlockPos pos4 : ((Iterable<BlockPos>)(map2.keySet()))) {
         Map map5 = map4;
         Long val = this.resolveTimestampForCount(pos4.getX(), pos4.getZ());
         Object item5 = map5.get(val);
         Object item6;
         if (item5 == null) {
            List list2 = new ArrayList();
            map5.put(val, list2);
            item6 = list2;
         } else {
            item6 = item5;
         }

         ((Collection)item6).add(pos4);
      }

      Function4 function4 = (pos, vec, number, number2) -> VeinAnchorCluster.resolveItemsForCacheMap(map4, this, map, (BlockPos) pos, (Vec3) vec, KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2));
      HashSet set = new HashSet();
      ArrayList list3 = new ArrayList();

      for (BlockPos pos5 : ((Iterable<BlockPos>)(map2.keySet()))) {
         if (set.add(pos5)) {
            ArrayList list4 = new ArrayList();
            ArrayDeque arrayDeque = new ArrayDeque(CollectionsKt.listOf(pos5));

            while (!arrayDeque.isEmpty()) {
               BlockPos pos6 = (BlockPos)arrayDeque.removeFirst();
               list4.add(pos6);
               Vec3 value = (Vec3)MapsKt.getValue(map, pos6);

               for (int i = -1; i < 2; i++) {
                  for (int j = -1; j < 2; j++) {
                     if ((i != 0 || j != 0)
                        && (
                           i == 0
                              || j == 0
                              || !((List)function4.invoke(pos6, value, i, 0)).isEmpty() && !((List)function4.invoke(pos6, value, 0, j)).isEmpty()
                        )) {
                        for (BlockPos pos7 : ((Iterable<BlockPos>)((List)function4.invoke(pos6, value, i, j)))) {
                           if (set.add(pos7)) {
                              arrayDeque.add(pos7);
                           }
                        }
                     }
                  }
               }
            }

            Iterable iterable = list4;
            Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               BlockPos pos8 = (BlockPos)item;
               list5.add(new VeinStandSpot(pos8, (Vec3)MapsKt.getValue(map, pos8), (List)MapsKt.getValue(map2, pos8)));
            }

            List list6 = (List)list5;
            Iterable iterable2 = list6;
            Collection set2 = new LinkedHashSet();

            for (Object item2 : iterable2) {
               VeinStandSpot veinStandSpot = (VeinStandSpot)item2;
               Iterable items2 = veinStandSpot.getItems();
               CollectionsKt.addAll(set2, items2);
            }

            List list7 = CollectionsKt.toList(set2);
            Iterable iterable3 = list6;
            Collection list8 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

            for (Object item3 : iterable3) {
               VeinStandSpot veinStandSpot2 = (VeinStandSpot)item3;
               list8.add(
                  new AABB(
                     (double)veinStandSpot2.getBlockPos().getX(),
                     (double)veinStandSpot2.getBlockPos().getY(),
                     (double)veinStandSpot2.getBlockPos().getZ(),
                     (double)veinStandSpot2.getBlockPos().getX() + 1.0,
                     (double)veinStandSpot2.getBlockPos().getY() + 3.0,
                     (double)veinStandSpot2.getBlockPos().getZ() + 1.0
                  )
               );
            }

            Collection collection = (List)list8;
            Iterable iterable4 = list7;
            Collection collection2 = collection;
            list8 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable4, 10));

            for (Object item4 : iterable4) {
               BlockPos pos9 = (BlockPos)item4;
               list8.add(new AABB(pos9));
            }

            Iterable iterable5 = CollectionsKt.plus(collection2, (List)list8);
            Iterator it = iterable5.iterator();
            if (!it.hasNext()) {
               throw new UnsupportedOperationException("Empty collection can't be reduced.");
            }

            Object item7 = it.next();

            while (it.hasNext()) {
               AABB bounds2 = (AABB)it.next();
               AABB bounds3 = (AABB)item7;
               item7 = bounds3.minmax(bounds2);
            }

            AABB bounds4 = (AABB)item7;
            list3.add(new MiningSite(this.count, list6, list7, bounds4));
         }
      }

      Iterable iterable6 = list3;
      return CollectionsKt.sortedWith(iterable6, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MiningSite cmpMiningSite = (MiningSite)_cmpB1;
         Comparable cmpCount2 = cmpMiningSite.getBlockPositions().size();
         cmpMiningSite = (MiningSite)_cmpA1;
         Comparable cmpComparable = cmpCount2;
         return ComparisonsKt.compareValues(cmpComparable, cmpMiningSite.getBlockPositions().size());
      }));
   }

   private long resolveTimestampForCount(int idx, int index) {
      return (long)idx << 32 | (long)index & 4294967295L;
   }

   public static final List resolveItemsForCacheMap(
      HashMap map, VeinAnchorCluster veinAnchorCluster, HashMap map2, BlockPos pos, Vec3 vec, int idx, int index
   ) {
      List list = (List)map.get(veinAnchorCluster.resolveTimestampForCount(pos.getX() + idx, pos.getZ() + index));
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         BlockPos pos2 = (BlockPos)item;
         if (Math.abs(((Vec3)MapsKt.getValue(map2, pos2)).y - vec.y) <= 0.6) {
            list2.add(item);
         }
      }

      return (List)list2;
   }


}
