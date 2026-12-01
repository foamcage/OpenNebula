package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;

import zip.nebula.client.util.rotation.human.MouseSampleWindow;
import zip.nebula.client.util.rotation.human.RotationSample;
public final class RotationMetricsFormatter {
   public static final RotationMetricsFormatter INSTANCE = new RotationMetricsFormatter();

   public final List resolveItems(List list) {
      MouseSampleWindow mouseSampleWindow = new MouseSampleWindow();
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         RotationSample rotationSample = (RotationSample)item;
         Movement movement = mouseSampleWindow.resolveMouseSample(rotationSample);
         if (movement != null) {
            Movement movement2 = movement;
            list2.add(movement2);
         }
      }

      return (List)list2;
   }

   public final Movement resolveCollection(Collection collection, List list) {
      double distance = ((RotationMetricsFormatter.StateData)CollectionsKt.first(list)).getDistance();
      double distance2 = ((RotationMetricsFormatter.StateData)CollectionsKt.last(list)).getDistance();
      Iterable iterable = collection;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         RotationSample rotationSample = (RotationSample)item;
         if (rotationSample.getTimestamp() >= distance - 0.02 && rotationSample.getTimestamp() <= distance2) {
            list2.add(item);
         }
      }

      List list3 = (List)list2;
      if (list3.size() < 2) {
         return null;
      } else {
         RotationSample rotationSample2 = (RotationSample)CollectionsKt.first(list3);
         Angles angles = new Angles(
            ((RotationSample)CollectionsKt.last(list3)).getYaw() - rotationSample2.getYaw(),
            ((RotationSample)CollectionsKt.last(list3)).getPitch() - rotationSample2.getPitch()
         );
         double magnitude = angles.getMagnitude();
         if (magnitude < 1.0) {
            return null;
         } else {
            double value = angles.getYaw() / magnitude;
            double value2 = angles.getPitch() / magnitude;
            double value3 = 0.0;
            double value4 = magnitude;
            double value5 = 0.0;
            int idx = 0;

            for (int i = list3.size(); idx < i; idx++) {
               double value6 = ((RotationSample)list3.get(idx)).getYaw() - rotationSample2.getYaw();
               double value7 = ((RotationSample)list3.get(idx)).getPitch() - rotationSample2.getPitch();
               value4 = Math.max(value4, value6 * value + value7 * value2);
               double value8 = value7 * value - value6 * value2;
               if (Math.abs(value8) > Math.abs(value5)) {
                  value5 = value8;
               }

               if (idx > 0) {
                  value3 += Math.hypot(
                     ((RotationSample)list3.get(idx)).getYaw() - ((RotationSample)list3.get(idx - 1)).getYaw(),
                     ((RotationSample)list3.get(idx)).getPitch() - ((RotationSample)list3.get(idx - 1)).getPitch()
                  );
               }
            }

            Iterable iterable2 = list;
            Iterator it = iterable2.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               Object list4 = it.next();
               Object obj;
               if (!it.hasNext()) {
                  obj = list4;
               } else {
                  Object stateData = (list4);
                  double primaryDistance = ((RotationMetricsFormatter.StateData) stateData).getPrimaryDistance();

                  do {
                     Object item5 = it.next();
                     RotationMetricsFormatter.StateData stateData2 = (RotationMetricsFormatter.StateData)item5;
                     double primaryDistance2 = stateData2.getPrimaryDistance();
                     if (Double.compare(primaryDistance, primaryDistance2) < 0) {
                        list4 = item5;
                        primaryDistance = primaryDistance2;
                     }
                  } while (it.hasNext());

                  obj = list4;
               }

               RotationMetricsFormatter.StateData stateData3 = (RotationMetricsFormatter.StateData)obj;
               List list5 = this.resolveItems(list, stateData3.getPrimaryDistance());
               Iterable iterable3 = list5;
               Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

               for (Object item2 : iterable3) {
                  double value9 = ((Number)item2).doubleValue();
                  Iterable iterable4 = list3;
                  Iterator it2 = iterable4.iterator();
                  if (!it2.hasNext()) {
                     throw new NoSuchElementException();
                  }

                  Object item6 = it2.next();
                  if (!it2.hasNext()) {
                     obj = item6;
                  } else {
                     RotationSample rotationSample3 = (RotationSample)item6;
                     double value10 = Math.abs(rotationSample3.getTimestamp() - value9);

                     do {
                        Object item7 = it2.next();
                        RotationSample rotationSample4 = (RotationSample)item7;
                        double value11 = Math.abs(rotationSample4.getTimestamp() - value9);
                        if (Double.compare(value10, value11) > 0) {
                           item6 = item7;
                           value10 = value11;
                        }
                     } while (it2.hasNext());

                     obj = item6;
                  }

                  list6.add((RotationSample)obj);
               }

               List list7 = CollectionsKt.plus((List)list6, CollectionsKt.last(list3));
               RotationSample rotationSample5 = null;
               rotationSample5 = rotationSample2;
               Iterable iterable5 = list7;
               Collection list8 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));
               int index = 0;

               for (Object item3 : iterable5) {
                  RotationSample rotationSample6 = (RotationSample)item3;
                  Angles angles2 = new Angles(rotationSample6.getYaw() - rotationSample5.getYaw(), rotationSample6.getPitch() - rotationSample5.getPitch());
                  rotationSample5 = rotationSample6;
                  list8.add(angles2);
               }

               list4 = list8;
               double value12 = Math.max(distance2 - distance, 0.001);
               double value13 = value3 > 0.0 ? magnitude / value3 : 1.0;
               double primaryDistance3 = stateData3.getPrimaryDistance();
               double value14 = (stateData3.getDistance() - distance) / value12;
               int count = ((List) list4).size();
               Iterable iterable6 = list3;
               int index2 = count;
               double value15 = value14;
               double value16 = primaryDistance3;
               double value17 = value13;
               int index3;
               if (iterable6 instanceof Collection && ((Collection)iterable6).isEmpty()) {
                  index3 = 0;
               } else {
                  index = 0;

                  for (Object item4 : iterable6) {
                     RotationSample rotationSample7 = (RotationSample)item4;
                     if (rotationSample7.isSynthetic()) {
                        if (++index < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index3 = index;
               }

               int index4 = index3;
               boolean flag = index4 * 2 > list3.size();
               double pitch = rotationSample2.getPitch();
               double value18 = value4 - magnitude;
               double value19 = pitch;
               boolean matched = flag;
               return new Movement(value12, magnitude, value17, value16, value15, index2, matched, angles, value19, value18, value5, ((List) list4));
            }
         }
      }
   }

   private List resolveItems(List list, double doubleVal) {
      int idx = 0;
      double value = 0.0;
      double MAX_VALUE = Double.MAX_VALUE;
      double value2 = 0.0;
      ArrayList list2 = new ArrayList();
      int index = 1;

      for (int i = list.size() - 1; index < i; index++) {
         double primaryDistance = ((RotationMetricsFormatter.StateData)list.get(index)).getPrimaryDistance();
         if (primaryDistance < MAX_VALUE) {
            MAX_VALUE = primaryDistance;
            value2 = ((RotationMetricsFormatter.StateData)list.get(index)).getDistance();
         }

         if (!(primaryDistance < doubleVal * 0.15)
            && !(primaryDistance < ((RotationMetricsFormatter.StateData)list.get(index - 1)).getPrimaryDistance())
            && !(primaryDistance < ((RotationMetricsFormatter.StateData)list.get(index + 1)).getPrimaryDistance())) {
            if (idx != 0 && !(MAX_VALUE < 0.7 * Math.min(value, primaryDistance))) {
               value = Math.max(value, primaryDistance);
            } else {
               if (idx > 0) {
                  list2.add(value2);
               }

               idx++;
               value = primaryDistance;
               MAX_VALUE = Double.MAX_VALUE;
            }
         }
      }

      return list2;
   }

   public final List resolveNoMovements(List list) {
      if (list.isEmpty()) {
         return CollectionsKt.listOf("No movements");
      } else {
         Iterable iterable = list;
         int idx;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            idx = 0;
         } else {
            int index = 0;

            for (Object item : iterable) {
               Movement movement2 = (Movement)item;
               if (movement2.getSubmovements() == 1) {
                  if (++index < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            idx = index;
         }

         int index2 = idx * 100 / list.size();
         String[] strs = new String[5];
         String str = "Movements: " + list.size() + ", avg amplitude %.1f\u00b0";
         Object[] objs = new Object[]{resolveDistance(list, ((kotlin.jvm.functions.Function1) movement -> RotationMetricsFormatter.resolveDistance((Movement) movement)))};
         strs[0] = String.format(str, objs);
         String text = "Duration: avg %.0f ms";
         objs = new Object[]{resolveDistance(list, ((kotlin.jvm.functions.Function1) movement -> RotationMetricsFormatter.resolveDistancePrimary((Movement) movement))) * 1000.0};
         strs[1] = String.format(text, objs);
         String text2 = "Peak speed: avg %.0f\u00b0/s at %.0f%% of the movement";
         objs = new Object[]{
            resolveDistance(list, ((kotlin.jvm.functions.Function1) movement -> RotationMetricsFormatter.resolveDistanceSecondary((Movement) movement))), resolveDistance(list, ((kotlin.jvm.functions.Function1) movement -> RotationMetricsFormatter.resolveDistanceAlternate((Movement) movement))) * 100.0
         };
         strs[2] = String.format(text2, objs);
         String text3 = "Path efficiency: avg %.3f";
         objs = new Object[]{resolveDistance(list, ((kotlin.jvm.functions.Function1) movement -> RotationMetricsFormatter.resolveDistanceFallback((Movement) movement)))};
         strs[3] = String.format(text3, objs);
         String text4 = "Submovements: avg %.2f (%d%% single stroke)";
         objs = new Object[]{resolveDistance(list, ((kotlin.jvm.functions.Function1) movement -> RotationMetricsFormatter.resolveDistanceExtended((Movement) movement))), index2};
         strs[4] = String.format(text4, objs);
         return CollectionsKt.listOf(strs);
      }
   }

   private static final double resolveDistance(List list, Function1 callback) {
      Iterable iterable = list;
      double value = 0.0;

      for (Object item : iterable) {
         value += ((Number)callback.invoke(item)).doubleValue();
      }

      return value / (double)list.size();
   }

   public static final double resolveDistance(Movement movement) {
      return movement.getAmplitude();
   }

   public static final double resolveDistancePrimary(Movement movement) {
      return movement.getDuration();
   }

   public static final double resolveDistanceSecondary(Movement movement) {
      return movement.getPeakSpeed();
   }

   public static final double resolveDistanceAlternate(Movement movement) {
      return movement.getPeakAt();
   }

   public static final double resolveDistanceFallback(Movement movement) {
      return movement.getEfficiency();
   }

   public static final double resolveDistanceExtended(Movement movement) {
      return (double)movement.getSubmovements();
   }

   public static final class StateData {
      public final double distance;
      public final double primaryDistance;

      public StateData(double distance2, double primaryDistance2) {
         this.distance = distance2;
         this.primaryDistance = primaryDistance2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }
   }
}
