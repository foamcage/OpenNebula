package zip.nebula.client.feature.slayer.inferno;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.PriorityQueue;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
public final class InfernoHazardPathfinder {
   public static final InfernoHazardPathfinder INSTANCE = new InfernoHazardPathfinder();
   public static final double DISTANCE = Math.sqrt(2.0);
   public static final List items;

   public final Vec3 resolvePosition(double doubleVal, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      InfernoHazardPathfinder.PositionEntry positionEntry2 = new InfernoHazardPathfinder.PositionEntry((int)Math.floor(player.getX()), (int)Math.floor(player.getZ()), doubleVal);
      HashMap map = new HashMap();
      map.put(positionEntry2.getTimestamp(), positionEntry2);
      Pair[] pairs = new Pair[]{TuplesKt.to(positionEntry2.getTimestamp(), 0.0)};
      HashMap map2 = MapsKt.hashMapOf(pairs);
      HashMap map3 = new HashMap();
      PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpFirst = (Comparable)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getFirst());
      }));
      priorityQueue.add(TuplesKt.to(0.0, positionEntry2));
      InfernoHazardPathfinder.PositionEntry positionEntry3 = null;

      while (!priorityQueue.isEmpty()) {
         Pair pair = (Pair)priorityQueue.poll();
         double value = ((Number)pair.component1()).doubleValue();
         InfernoHazardPathfinder.PositionEntry positionEntry4 = (InfernoHazardPathfinder.PositionEntry)pair.component2();
         if (!(value > ((Number)MapsKt.getValue(map2, Long.valueOf(positionEntry4.getTimestamp()))).doubleValue())) {
            if (positionEntry4 != positionEntry2 && (Boolean)callback.invoke(positionEntry4.getPosition())) {
               positionEntry3 = positionEntry4;
               break;
            }

            for (Pair pair2 : ((Iterable<kotlin.Pair>)(items))) {
               int idx = ((Number)pair2.component1()).intValue();
               int index = ((Number)pair2.component2()).intValue();
               if (Math.abs(positionEntry4.getCount() + idx - positionEntry2.getCount()) <= 8 && Math.abs(positionEntry4.getPrimaryCount() + index - positionEntry2.getPrimaryCount()) <= 8) {
                  InfernoHazardPathfinder.PositionEntry positionEntry5 = this.resolveCount(positionEntry4.getCount() + idx, positionEntry4.getPrimaryCount() + index, positionEntry4.getDistance(), map);
                  if (positionEntry5 != null) {
                     InfernoHazardPathfinder.PositionEntry positionEntry6 = positionEntry5;
                     boolean flag = idx != 0 && index != 0;
                     if (!flag
                        || this.resolveCount(positionEntry4.getCount() + idx, positionEntry4.getPrimaryCount(), positionEntry4.getDistance(), map) != null
                           && this.resolveCount(positionEntry4.getCount(), positionEntry4.getPrimaryCount() + index, positionEntry4.getDistance(), map) != null) {
                        double value2 = value + (flag ? DISTANCE : 1.0);
                        Double value3 = (Double)map2.get(positionEntry6.getTimestamp());
                        if (!(value2 >= (value3 != null ? value3 : Double.MAX_VALUE))) {
                           map2.put(positionEntry6.getTimestamp(), value2);
                           map3.put(positionEntry6.getTimestamp(), positionEntry4);
                           priorityQueue.add(TuplesKt.to(value2, positionEntry6));
                        }
                     }
                  }
               }
            }
         }
      }

      List list = CollectionsKt.asReversed(SequencesKt.toList(SequencesKt.generateSequence(positionEntry3, ((kotlin.jvm.functions.Function1) positionEntry -> InfernoHazardPathfinder.getEntryMap(map3, positionEntry2, (InfernoHazardPathfinder.PositionEntry) positionEntry)))));
      if (list.isEmpty()) {
         return null;
      } else {
         ListIterator listIterator = list.listIterator(list.size());

         Object obj;
         while (true) {
            if (listIterator.hasPrevious()) {
               Object item = listIterator.previous();
               InfernoHazardPathfinder.PositionEntry positionEntry7 = (InfernoHazardPathfinder.PositionEntry)item;
               if (!INSTANCE.isPosition(player.position(), positionEntry7.getPosition(), map)) {
                  continue;
               }

               obj = (InfernoHazardPathfinder.PositionEntry)item;
               break;
            }

            obj = null;
            break;
         }

         if (obj != null) {
            Vec3 position = ((InfernoHazardPathfinder.PositionEntry)(obj)).getPosition();
            if (position != null) {
               return position;
            }
         }

         return ((InfernoHazardPathfinder.PositionEntry)CollectionsKt.first(list)).getPosition();
      }
   }

   private InfernoHazardPathfinder.PositionEntry resolveCount(int idx, int index, double doubleVal, HashMap map) {
      long val = this.resolveTimestamp(idx, index);
      if (map.containsKey(val)) {
         return (InfernoHazardPathfinder.PositionEntry)map.get(val);
      } else {
         Double value = InfernoMovementSimulator.findStandableFloorYDefault(InfernoMovementSimulator.INSTANCE, (double)idx + 0.5, (double)index + 0.5, doubleVal, 0.0, 8, null);
         InfernoHazardPathfinder.PositionEntry positionEntry;
         if (value != null) {
            double value2 = value.doubleValue();
            AABB bounds = new AABB((double)idx + 0.5 - 0.3, value2, (double)index + 0.5 - 0.3, (double)idx + 0.5 + 0.3, value2 + 1.8, (double)index + 0.5 + 0.3);
            double timestamp = (double)InfernoBossController.INSTANCE.getTimestamp();
            InfernoHazardPathfinder.PositionEntry positionEntry2 = new InfernoHazardPathfinder.PositionEntry(idx, index, value2);
            positionEntry = !InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds, bounds, timestamp, timestamp + (double)40, null, 16, null) ? positionEntry2 : null;
         } else {
            positionEntry = null;
         }

         InfernoHazardPathfinder.PositionEntry positionEntry3 = positionEntry;
         map.put(val, positionEntry3);
         return positionEntry3;
      }
   }

   private boolean isPosition(Vec3 vec, Vec3 vec2, HashMap map) {
      int idx = RangesKt.coerceAtLeast((int)Math.ceil(Math.hypot(vec2.x - vec.x, vec2.z - vec.z) / 0.2), 1);
      int index = 0;
      for (; index <= idx; index++) {
            double value = vec.x + (vec2.x - vec.x) * (double)index / (double)idx;
            double value2 = vec.z + (vec2.z - vec.z) * (double)index / (double)idx;
            double[] doubleVals = new double[]{value - 0.3, value + 0.3};
            double[] doubleVals2 = doubleVals;
            int index2 = 0;

            for (int i = doubleVals.length; index2 < i; index2++) {
               double value3 = doubleVals2[index2];
               double[] doubleVals3 = new double[]{value2 - 0.3, value2 + 0.3};
               double[] doubleVals4 = doubleVals3;
               int index3 = 0;

               for (int j = doubleVals3.length; index3 < j; index3++) {
                  double value4 = doubleVals4[index3];
                  if (this.resolveCount((int)Math.floor(value3), (int)Math.floor(value4), vec.y + (vec2.y - vec.y) * (double)index / (double)idx, map) == null) {
                     return false;
                  }
               }
            }

                  }

      return true;
   }

   private long resolveTimestamp(int idx, int index) {
      return (long)idx << 32 | (long)index & 4294967295L;
   }

   public static final InfernoHazardPathfinder.PositionEntry getEntryMap(HashMap map, InfernoHazardPathfinder.PositionEntry positionEntry, InfernoHazardPathfinder.PositionEntry positionEntry2) {
      InfernoHazardPathfinder.PositionEntry positionEntry3 = (InfernoHazardPathfinder.PositionEntry)map.get(positionEntry2.getTimestamp());
      if (positionEntry3 != null) {
         InfernoHazardPathfinder.PositionEntry positionEntry4 = positionEntry3;
         positionEntry3 = positionEntry4 != positionEntry ? positionEntry4 : null;
      } else {
         positionEntry3 = null;
      }

      return positionEntry3;
   }

   public static final long resolveTimestamp(InfernoHazardPathfinder infernoHazardPathfinder, int idx, int index) {
      return infernoHazardPathfinder.resolveTimestamp(idx, index);
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(1, 0),
         TuplesKt.to(-1, 0),
         TuplesKt.to(0, 1),
         TuplesKt.to(0, -1),
         TuplesKt.to(1, 1),
         TuplesKt.to(1, -1),
         TuplesKt.to(-1, 1),
         TuplesKt.to(-1, -1)
      };
      items = CollectionsKt.listOf(pairs);
   }

   public static final class PositionEntry {
      public final int count;
      public final int primaryCount;
      public final double distance;
      public final long timestamp;
      public final Vec3 position;

      public PositionEntry(int count2, int primaryCount2, double distance2) {
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.distance = distance2;
         this.timestamp = InfernoHazardPathfinder.resolveTimestamp(InfernoHazardPathfinder.INSTANCE, this.count, this.primaryCount);
         this.position = new Vec3((double)this.count + 0.5, this.distance, (double)this.primaryCount + 0.5);
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final Vec3 getPosition() {
         return this.position;
      }
   }

}
