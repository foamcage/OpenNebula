package zip.nebula.client.feature.dojo;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class ControlAimPredictor {
   public static final ControlAimPredictor INSTANCE = new ControlAimPredictor();
   public static final double[] distanceArray;
   public static Vec3 vec;
   public static double distance;

   public final Vec3 getVec() {
      return vec != null ? vec : null;
   }

   public final void applyBlockPos(BlockPos pos) {
      vec = Vec3.atBottomCenterOf(pos);
      distance = (double)pos.getY() - 1.0;
   }

   public final double resolveDistanceForVec(Vec3 vec2) {
      double value = vec2.x - this.getVec().x;
      double value2 = vec2.z - this.getVec().z;
      double value3 = RangesKt.coerceIn(value, -15.0, 15.0);
      double value4 = RangesKt.coerceIn(value2, -15.0, 15.0);
      double value5 = Math.abs(value) >= Math.abs(value2)
         ? (value > 0.0 ? 30.0 + value4 + 15.0 : 90.0 + (15.0 - value4))
         : (value2 < 0.0 ? value3 + 15.0 : 60.0 + (15.0 - value3));
      return this.transformDistancePrimary(value5);
   }

   public final double transformDistance(double doubleVal, double doubleVal2) {
      double value = this.transformDistancePrimary(doubleVal2 - doubleVal);
      return value > 60.0 ? value - 120.0 : value;
   }

   public final Vec3 resolveVecForItems(List list, double doubleVal) {
      ControlAimPredictor.TimestampHolder timestampHolder = (ControlAimPredictor.TimestampHolder)CollectionsKt.lastOrNull(list);
      if (timestampHolder == null) {
         return null;
      } else {
         ControlAimPredictor.TimestampHolder timestampHolder2 = timestampHolder;
         if (this.canHandleItems(list)) {
            return timestampHolder2.getVec().lerp(((ControlAimPredictor.TimestampHolder)list.get(list.size() - 2)).getVec(), 0.5).add(0.0, 2.1, 0.0);
         } else {
            double value = Math.max(0.0, doubleVal - (double)timestampHolder2.getTimestamp());
            double value2 = this.transformDistancePrimary(this.resolveDistanceForVec(timestampHolder2.getVec()) + this.resolveDistanceForItems(list) * value);
            Pair pair = this.resolvePairForDistance(value2);
            double value3 = ((Number)pair.component1()).doubleValue();
            double value4 = ((Number)pair.component2()).doubleValue();
            return new Vec3(
               this.getVec().x + value3, distance + this.transformDistance(value2) + this.resolveDistanceForItems(list, value) + 2.1, this.getVec().z + value4
            );
         }
      }
   }

   private Pair resolvePairForDistance(double doubleVal) {
      double value = this.transformDistancePrimary(doubleVal);
      return value < 30.0
         ? TuplesKt.to(value - 15.0, -15.0)
         : (value < 60.0 ? TuplesKt.to(15.0, value - 45.0) : (value < 90.0 ? TuplesKt.to(75.0 - value, 15.0) : TuplesKt.to(-15.0, 105.0 - value)));
   }

   private double transformDistance(double doubleVal) {
      double value = this.transformDistancePrimary(doubleVal) * (double)2;
      int idx = (int)Math.floor(value);
      double value2 = value - (double)idx;
      return distanceArray[idx % distanceArray.length] * ((double)1 - value2) + distanceArray[(idx + 1) % distanceArray.length] * value2;
   }

   private double transformDistancePrimary(double doubleVal) {
      return (doubleVal % 120.0 + 120.0) % 120.0;
   }

   private boolean canHandleItems(List list) {
      Iterable iterable = CollectionsKt.takeLast(list, 4);
      Iterator it = iterable.iterator();
      List list2;
      if (!it.hasNext()) {
         list2 = CollectionsKt.emptyList();
      } else {
         List list3 = new ArrayList();
         Object obj = it.next();

         while (it.hasNext()) {
            Object item3 = it.next();
            ControlAimPredictor.TimestampHolder timestampHolder = (ControlAimPredictor.TimestampHolder)item3;
            ControlAimPredictor.TimestampHolder timestampHolder2 = (ControlAimPredictor.TimestampHolder)obj;
            list3.add(INSTANCE.transformDistance(INSTANCE.resolveDistanceForVec(timestampHolder2.getVec()), INSTANCE.resolveDistanceForVec(timestampHolder.getVec())));
            obj = item3;
         }

         list2 = list3;
      }

      List list4 = list2;
      if (list4.size() == 3) {
         iterable = list4;
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = true;
         } else {
            label95: {
               for (Object item : iterable) {
                  double value = ((Number)item).doubleValue();
                  if (!(Math.abs(value) >= 0.05)) {
                     matched = false;
                     break label95;
                  }
               }

               matched = true;
            }
         }

         if (matched) {
            iterable = CollectionsKt.zipWithNext(list4);
            boolean matched2;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched2 = true;
            } else {
               label96: {
                  for (Object item2 : iterable) {
                     Pair pair = (Pair)item2;
                     double value2 = ((Number)pair.component1()).doubleValue();
                     double value3 = ((Number)pair.component2()).doubleValue();
                     if (!(value2 * value3 < 0.0)) {
                        matched2 = false;
                        break label96;
                     }
                  }

                  matched2 = true;
               }
            }

            if (matched2) {
               return true;
            }
         }
      }

      return false;
   }

   private double resolveDistanceForItems(List list) {
      Iterable iterable = CollectionsKt.takeLast(list, 4);
      Iterator it = iterable.iterator();
      Object list2;
      if (!it.hasNext()) {
         list2 = CollectionsKt.emptyList();
      } else {
         List list3 = new ArrayList();
         Object obj = it.next();

         while (it.hasNext()) {
            Object item2 = it.next();
            ControlAimPredictor.TimestampHolder timestampHolder = (ControlAimPredictor.TimestampHolder)item2;
            ControlAimPredictor.TimestampHolder timestampHolder2 = (ControlAimPredictor.TimestampHolder)obj;
            list3.add(
               INSTANCE.transformDistance(INSTANCE.resolveDistanceForVec(timestampHolder2.getVec()), INSTANCE.resolveDistanceForVec(timestampHolder.getVec()))
                  / (double)(timestampHolder.getTimestamp() - timestampHolder2.getTimestamp())
            );
            obj = item2;
         }

         list2 = list3;
      }

      List list4 = ((List) list2);
      ListIterator listIterator = list4.listIterator(list4.size());

      while (true) {
         if (listIterator.hasPrevious()) {
            Object item3 = listIterator.previous();
            double value = ((Number)item3).doubleValue();
            if (!(Math.abs(value) > 0.01)) {
               continue;
            }

            list2 = item3;
            break;
         }

         list2 = null;
         break;
      }

      Object value2 = (list2);
      if ((java.lang.Double)(list2) == null) {
         return 0.0;
      } else {
         double value3 = KotlinReflectBridge.unboxDouble(value2);
         double value4 = Math.signum(value3);
         Iterable iterable2 = list4;
         Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item : iterable2) {
            double value5 = ((Number)item).doubleValue();
            list5.add(Math.abs(value5));
         }

         List list6 = CollectionsKt.sorted((List)list5);
         return value4 * ((Number)list6.get(list6.size() / 2)).doubleValue();
      }
   }

   private double resolveDistanceForItems(List list, double doubleVal) {
      if (list.size() < 2) {
         return 0.0;
      } else {
         ControlAimPredictor.TimestampHolder timestampHolder = (ControlAimPredictor.TimestampHolder)list.get(list.size() - 1);
         ControlAimPredictor.TimestampHolder timestampHolder2 = (ControlAimPredictor.TimestampHolder)list.get(list.size() - 2);
         double value = this.computeDistance(timestampHolder);
         if (value <= 0.25) {
            return 0.0;
         } else {
            double value2 = (value - this.computeDistance(timestampHolder2)) / (double)(timestampHolder.getTimestamp() - timestampHolder2.getTimestamp());
            return RangesKt.coerceIn(value + value2 * doubleVal + -0.025 * doubleVal * doubleVal, 0.0, 2.7);
         }
      }
   }

   private double computeDistance(ControlAimPredictor.TimestampHolder timestampHolder) {
      return timestampHolder.getVec().y - distance - this.transformDistance(this.resolveDistanceForVec(timestampHolder.getVec()));
   }

   static {
      double[] doubleVals = new double[]{
         2.95,
         2.97,
         2.94,
         2.94,
         2.94,
         2.95,
         2.91,
         2.88,
         2.88,
         2.81,
         2.75,
         2.44,
         2.31,
         2.09,
         1.75,
         1.66,
         1.38,
         1.19,
         1.09,
         1.03,
         1.06,
         1.06,
         1.06,
         1.03,
         1.03,
         1.06,
         1.16,
         1.41,
         1.56,
         1.84,
         2.09,
         2.28,
         2.53,
         2.69,
         2.81,
         2.84,
         2.84,
         2.88,
         2.91,
         2.91,
         2.91,
         2.91,
         2.94,
         2.88,
         2.97,
         2.85,
         2.69,
         2.44,
         2.25,
         2.06,
         1.75,
         1.53,
         1.31,
         0.97,
         0.81,
         0.59,
         0.38,
         0.16,
         0.0,
         0.0,
         0.0,
         0.0,
         0.03,
         0.0,
         0.0,
         0.03,
         0.0,
         0.0,
         0.02,
         0.0,
         0.03,
         0.01,
         0.13,
         0.38,
         0.59,
         0.84,
         0.97,
         1.28,
         1.53,
         1.62,
         1.88,
         1.91,
         1.91,
         1.94,
         1.94,
         1.94,
         1.94,
         1.91,
         1.93,
         1.94,
         1.91,
         1.85,
         1.66,
         1.56,
         1.39,
         1.12,
         1.0,
         1.03,
         1.03,
         1.01,
         1.03,
         1.03,
         1.03,
         1.03,
         1.03,
         1.03,
         1.03,
         1.03,
         1.03,
         1.07,
         1.12,
         1.41,
         1.66,
         1.72,
         2.0,
         2.22,
         2.53,
         2.75,
         2.94,
         2.97,
         2.97,
         2.97,
         2.95,
         2.97,
         2.91,
         2.94,
         2.85,
         2.81,
         2.79,
         2.53,
         2.31,
         2.09,
         1.66,
         1.62,
         1.44,
         1.25,
         0.91,
         0.73,
         0.56,
         0.22,
         0.05,
         0.03,
         0.03,
         0.03,
         0.03,
         0.03,
         0.13,
         0.03,
         0.09,
         0.03,
         0.03,
         0.09,
         0.03,
         0.02,
         0.05,
         0.03,
         0.11,
         0.0,
         0.03,
         0.03,
         0.02,
         0.0,
         0.03,
         0.02,
         0.06,
         0.03,
         0.0,
         0.03,
         0.02,
         0.02,
         0.02,
         0.02,
         0.0,
         0.02,
         0.0,
         0.02,
         0.0,
         0.02,
         0.0,
         0.0,
         0.05,
         0.05,
         0.19,
         0.41,
         0.56,
         0.84,
         1.09,
         1.31,
         1.53,
         1.81,
         1.84,
         1.89,
         1.88,
         1.88,
         1.92,
         1.94,
         1.91,
         1.91,
         1.91,
         1.92,
         1.91,
         1.94,
         1.91,
         1.88,
         1.94,
         1.88,
         1.91,
         1.84,
         1.75,
         1.53,
         1.31,
         1.06,
         0.84,
         0.56,
         0.41,
         0.12,
         0.06,
         0.03,
         0.03,
         0.05,
         0.06,
         0.06,
         0.06,
         0.03,
         0.0,
         0.12,
         0.12,
         0.34,
         0.59,
         0.81,
         1.06,
         1.28,
         1.53,
         1.75,
         1.97,
         2.19,
         2.41,
         2.75,
         2.84,
         2.9
      };
      distanceArray = doubleVals;
   }

   public static final class TimestampHolder {
      public final long timestamp;
      public final Vec3 vec;

      public TimestampHolder(long timestamp2, Vec3 vec2) {
         this.timestamp = timestamp2;
         this.vec = vec2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final Vec3 getVec() {
         return this.vec;
      }
   }
}
