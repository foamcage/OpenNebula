package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;

public final class ArrowTrajectorySolver {
   public static final ArrowTrajectorySolver INSTANCE = new ArrowTrajectorySolver();

   public final ArrowSolution resolveArrowSolution(ArrowVector arrowVector, ArrowVector arrowVector2, double doubleVal) {
      if (arrowVector.isX() && arrowVector2.isX() && !(doubleVal <= 0.0) && Math.abs(doubleVal) <= Double.MAX_VALUE) {
         double value = arrowVector2.getX() - arrowVector.getX();
         double value2 = arrowVector2.getY() - arrowVector.getY();
         double value3 = arrowVector2.getZ() - arrowVector.getZ();
         if (value * value + value2 * value2 + value3 * value3 < 1.0E-4) {
            return null;
         } else {
            double value4 = 0.0;
            value4 = 0.01;
            double value5 = 0.0;

            for (value5 = 0.25; value5 <= 120.0 && resolveArrowVector(value, value2, value3, value5).computeDistance() > doubleVal; value5 += 0.25) {
               value4 = value5;
            }

            if (value5 > 120.0) {
               return null;
            } else {
               byte sizeDp = 24;

               for (int i = 0; i < sizeDp; i++) {
                  double value6 = (value4 + value5) / (double)2;
                  if (resolveArrowVector(value, value2, value3, value6).computeDistance() > doubleVal) {
                     value4 = value6;
                  } else {
                     value5 = value6;
                  }
               }

               double value7 = (value4 + value5) / (double)2;
               return new ArrowSolution(resolveArrowVector(value, value2, value3, value7), value7);
            }
         }
      } else {
         return null;
      }
   }

   public static ArrowSolution invokeWithDefaults(ArrowTrajectorySolver arrowTrajectorySolver, ArrowVector arrowVector, ArrowVector arrowVector2, double doubleVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = 3.0;
      }

      return arrowTrajectorySolver.resolveArrowSolution(arrowVector, arrowVector2, doubleVal);
   }

   public final ArrowSolution resolveArrowSolution(ArrowVector arrowVector, List list, double doubleVal, boolean flag) {
      if (!(Math.abs(doubleVal) <= Double.MAX_VALUE)) {
         return null;
      } else {
         Iterable iterable = list;
         Collection list2 = new ArrayList();
         int idx = 0;

         for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            ArrowVector arrowVector2 = (ArrowVector)item;
            ArrowSolution arrowSolution = invokeWithDefaults(
               INSTANCE, arrowVector, ArrowVector.copyWithDefaults(arrowVector2, 0.0, arrowVector2.getY() + (flag ? 8.0 : 0.0), 0.0, 5, null), 0.0, 4, null
            );
            arrowSolution = arrowSolution != null ? ArrowSolution.copyWithDefaults(arrowSolution, null, 0.0, index, 3, null) : null;
            if (arrowSolution != null) {
               ArrowSolution arrowSolution2 = arrowSolution;
               list2.add(arrowSolution2);
            }
         }

         iterable = (List)list2;
         Iterator it = iterable.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
               obj = item2;
            } else {
               ArrowSolution arrowSolution3 = (ArrowSolution)item2;
               double value = Math.abs(arrowSolution3.getFlightTicks() - doubleVal - (double)arrowSolution3.getPathTick());

               do {
                  Object item3 = it.next();
                  ArrowSolution arrowSolution4 = (ArrowSolution)item3;
                  double value2 = Math.abs(arrowSolution4.getFlightTicks() - doubleVal - (double)arrowSolution4.getPathTick());
                  if (Double.compare(value, value2) > 0) {
                     item2 = item3;
                     value = value2;
                  }
               } while (it.hasNext());

               obj = item2;
            }
         }

         return (ArrowSolution)obj;
      }
   }

   private static final ArrowVector resolveArrowVector(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      double value = ((double)1 - Math.pow(0.99, doubleVal4)) / 0.01;
      double value2 = -5.0 * (doubleVal4 - value);
      return new ArrowVector(doubleVal / value, (doubleVal2 - value2) / value, doubleVal3 / value);
   }
}
