package zip.nebula.client.util.pathfinding.flight;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
public final class FlightSplineRoute {
   public static final FlightSplineRoute.Companion COMPANION = new FlightSplineRoute.Companion(null);
   public final List distance;
   public final double[] segment;
   public final List point;
   public final double[][] factorArray;
   public final FlightSplineRoute.Stop[] stopArray;

   public FlightSplineRoute(List list, boolean flag) {
      double[][] doubleValsArr = null;
      FlightSplineRoute.Stop[] stops = null;
      Iterable iterable = list;
      ArrayList list2 = new ArrayList();
      ArrayList list3 = list2;

      for (Object item : iterable) {
         Vec3 vec = (Vec3)item;
         if (list3.isEmpty() || ((Vec3)CollectionsKt.last(list3)).distanceToSqr(vec) > 1.0E-12) {
            list3.add(vec);
         }

      }

      this.distance = list3;
      if (this.distance.isEmpty()) {
         String str = "A flight route needs at least one point";
         throw new IllegalArgumentException(str.toString());
      } else {
         double[] doubleVals = new double[this.distance.size()];
         double[] doubleVals2 = doubleVals;
         int idx = 1;

         for (int i = this.distance.size(); idx < i; idx++) {
            doubleVals2[idx] = doubleVals2[idx - 1] + ((Vec3)this.distance.get(idx - 1)).distanceTo((Vec3)this.distance.get(idx));
         }

         this.segment = doubleVals;
         iterable = RangesKt.until(0, Math.max(0, this.distance.size() - 1));
         Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         int index = 0;
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int index2 = ((IntIterator)it).nextInt();
            double horizDist = ((Vec3)this.distance.get(index2 + 1)).subtract((Vec3)this.distance.get(index2)).horizontalDistance();
            double value = Math.abs(((Vec3)this.distance.get(index2 + 1)).y - ((Vec3)this.distance.get(index2)).y);
            list4.add(
               horizDist < 0.3 && value >= 0.5
                  ? FlightSplineRoute.SlopeProfile.VERTICAL
                  : (
                     horizDist < 0.75 && value >= 0.5 && value >= 3.0 * horizDist
                        ? FlightSplineRoute.SlopeProfile.VERTICAL
                        : (
                           horizDist < 0.3
                              ? FlightSplineRoute.SlopeProfile.LEVEL
                              : (!(value > 0.34 * horizDist) || flag && index2 == 0 ? FlightSplineRoute.SlopeProfile.LEVEL : FlightSplineRoute.SlopeProfile.STEEP)
                        )
                  )
            );
         }

         this.point = (List)list4;
         int index3 = 0;

         for (doubleValsArr = new double[3][]; index3 < 3; index3++) {
            doubleValsArr[index3] = this.resolveFactorArray(index3);
         }

         this.factorArray = doubleValsArr;
         int index4 = 0;
         int index5 = Math.max(1, this.point.size());

         for (stops = new FlightSplineRoute.Stop[index5]; index4 < index5; index4++) {
            stops[index4] = new FlightSplineRoute.Stop(this.getPosition(), this.getSplineRoute(), null);
         }

         FlightSplineRoute.Stop[] stops2 = stops;
         FlightSplineRoute.Stop stop = new FlightSplineRoute.Stop(this.getPosition(), this.getSplineRoute(), null);
         index = this.point.size() + -1;
         if (0 <= index) {
            do {
               int index6 = index--;
               stops2[index6] = stop;
               if (this.point.get(index6) == FlightSplineRoute.SlopeProfile.VERTICAL) {
                  stop = new FlightSplineRoute.Stop(this.resolvePosition(index6), this.segment[index6], index6);
               }
            } while (0 <= index);
         }

         this.stopArray = stops;
      }
   }

   public FlightSplineRoute(List list, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      this(list, flag);
   }

   public final List getDistance() {
      return this.distance;
   }

   public final double getSplineRoute() {
      return ArraysKt.last(this.segment);
   }

   public final Vec3 getPosition() {
      return (Vec3)CollectionsKt.last(this.distance);
   }

   public final int getSplineRouteNow() {
      return Math.max(0, this.distance.size() - 2);
   }

   public final FlightSplineRoute.SlopeProfile resolveSlopeProfile(int idx) {
      List point2 = this.point;
      int index = RangesKt.coerceIn(idx, 0, this.getSplineRouteNow());
      Object obj;
      if ((0 <= index) && (index < point2.size())) {
         obj = point2.get(index);
      } else {
         obj = FlightSplineRoute.SlopeProfile.LEVEL;
      }

      return (FlightSplineRoute.SlopeProfile)obj;
   }

   public final boolean isSplineRoute(int idx, int index) {
      return index == 0 && this.resolveSlopeProfile(idx) == FlightSplineRoute.SlopeProfile.LEVEL;
   }

   public final double resolveSplineRoute(double doubleVal, int idx) {
      double[] doubleVals = this.factorArray[RangesKt.coerceIn(idx, 0, 2)];
      return doubleVals[RangesKt.coerceIn((int)(RangesKt.coerceIn(doubleVal, 0.0, this.getSplineRoute()) / 0.1), ArraysKt.getIndices(doubleVals))];
   }

   public static double resolveFlightSplineRoute(FlightSplineRoute flightSplineRoute, double doubleVal, int idx, int index, Object obj) {
      if ((index & 2) != 0) {
         idx = 0;
      }

      return flightSplineRoute.resolveSplineRoute(doubleVal, idx);
   }

   private double[] resolveFactorArray(int idx) {
      int index = (int)(this.getSplineRoute() / 0.1) + 2;

      double value = switch (idx) {
         case 0 -> 1.09;
         case 1 -> 0.55;
         default -> 0.3;
      };
      int index2 = 0;

      double[] doubleVals;
      for (doubleVals = new double[index]; index2 < index; index2++) {
         doubleVals[index2] = value;
      }

      double[] doubleVals2 = doubleVals;
      index2 = 0;

      for (int i = this.point.size(); index2 < i; index2++) {
         if (this.point.get(index2) == FlightSplineRoute.SlopeProfile.STEEP) {
            double horizDist = ((Vec3)this.distance.get(index2 + 1)).subtract((Vec3)this.distance.get(index2)).horizontalDistance();
            double value2 = Math.abs(((Vec3)this.distance.get(index2 + 1)).y - ((Vec3)this.distance.get(index2)).y) / horizDist;
            this.handleFactorArray(doubleVals2, this.segment[index2], this.segment[index2 + 1], Math.min(value, Math.min(0.55, Math.max(0.08, 0.34 / value2))));
         }
      }

      index2 = 1;

      for (int j = this.distance.size() - 1; index2 < j; index2++) {
         Vec3 vec = ((Vec3)this.distance.get(index2)).subtract((Vec3)this.distance.get(index2 - 1)).multiply(1.0, 0.0, 1.0);
         Vec3 vec2 = ((Vec3)this.distance.get(index2 + 1)).subtract((Vec3)this.distance.get(index2)).multiply(1.0, 0.0, 1.0);
         if (!(vec.length() < 0.3) && !(vec2.length() < 0.3)) {
            double value3 = this.resolvePosition(vec, vec2);
            Vec3 vec3 = this.resolvePositionNow(this.segment[index2] - 2.0).multiply(1.0, 0.0, 1.0);
            Vec3 vec4 = this.resolvePositionNow(this.segment[index2] + 2.0).multiply(1.0, 0.0, 1.0);
            double value4 = vec3.lengthSqr() > 1.0E-8 && vec4.lengthSqr() > 1.0E-8 ? this.resolvePosition(vec3, vec4) : value3;

            double value5 = COMPANION.resolveCompanion(Math.max(value3, value4)) * switch (idx) {
               case 0 -> 1.0;
               case 1 -> 0.6;
               default -> 0.3;
            };
            this.handleFactorArray(doubleVals2, this.segment[index2] - 1.0, this.segment[index2] + 1.0, Math.max(value5, 0.08));
         }
      }

      for (int k = index - 2; -1 < k; k--) {
         doubleVals2[k] = Math.min(doubleVals2[k], doubleVals2[k + 1] + 0.009);
      }

      return doubleVals2;
   }

   private double resolvePosition(Vec3 vec, Vec3 vec2) {
      return Math.acos(RangesKt.coerceIn(vec.dot(vec2) / (vec.length() * vec2.length()), -1.0, 1.0));
   }

   private void handleFactorArray(double[] doubleVals, double doubleVal, double doubleVal2, double doubleVal3) {
      int idx = RangesKt.coerceIn((int)(doubleVal / 0.1), ArraysKt.getIndices(doubleVals));
      int index = RangesKt.coerceIn((int)(doubleVal2 / 0.1), ArraysKt.getIndices(doubleVals));
      for (int index2 = idx; index2 <= index; index2++) {
            doubleVals[index2] = Math.min(doubleVals[index2], doubleVal3);
      }
   }

   private FlightSplineRoute.Projection resolveProjection(Vec3 vec, int idx, int offset) {
      if (this.distance.size() == 1) {
         return new FlightSplineRoute.Projection(0.0, 0, (Vec3)this.distance.get(0));
      } else {
         FlightSplineRoute.Projection projection = null;
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
         int index = RangesKt.coerceIn(idx, 0, this.getSplineRouteNow());
         int index2 = RangesKt.coerceIn(offset, 0, this.getSplineRouteNow());
         for (; index <= index2; index++) {
               Vec3 vec2 = (Vec3)this.distance.get(index);
               Vec3 vec3 = ((Vec3)this.distance.get(index + 1)).subtract(vec2);
               double value = vec3.lengthSqr();
               double value2 = value < 1.0E-12 ? 0.0 : RangesKt.coerceIn(vec.subtract(vec2).dot(vec3) / value, 0.0, 1.0);
               Vec3 vec4 = vec2.add(vec3.scale(value2));
               double distSq = vec4.distanceToSqr(vec);
               if (distSq <= POSITIVE_INFINITY + 1.0E-9) {
                  POSITIVE_INFINITY = distSq;
                  projection = new FlightSplineRoute.Projection(this.segment[index] + value2 * Math.sqrt(value), index, vec4);
               }

         }

         if (projection == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         } else {
            return projection;
         }
      }
   }

   public final FlightSplineRoute.Projection resolveProjection(Vec3 vec) {
      return this.resolveProjection(vec, 0, this.getSplineRouteNow());
   }

   public final FlightSplineRoute.Projection resolveProjection(Vec3 vec, Vec3 vec2, double doubleVal, int idx) {
      if (this.distance.size() == 1) {
         return new FlightSplineRoute.Projection(0.0, 0, (Vec3)this.distance.get(0));
      } else {
         FlightSplineRoute.Projection projection = this.resolveProjection(vec, idx - 1, idx + 3);
         FlightSplineRoute.Projection projection2 = projection.getPoint().distanceTo(vec) <= 2.0 ? projection : this.resolveProjection(vec, 0, this.getSplineRouteNow());
         if (this.point.get(projection2.getSegment()) != FlightSplineRoute.SlopeProfile.VERTICAL || this.computePosition(projection2.getSegment(), vec, vec2, doubleVal)) {
            return projection2;
         } else if (projection2.getSegment() == 0) {
            return new FlightSplineRoute.Projection(0.0, 0, (Vec3)this.distance.get(0));
         } else {
            FlightSplineRoute.Projection projection3 = this.resolveProjection(vec, 0, projection2.getSegment() - 1);
            return FlightSplineRoute.Projection.copyWithDefaults(projection3, Math.min(projection3.getDistance(), this.segment[projection2.getSegment()]), 0, null, 6, null);
         }
      }
   }

   public final Vec3 resolvePosition(int idx) {
      int index = RangesKt.coerceIn(idx, 0, this.getSplineRouteNow());
      return new Vec3(((Vec3)this.distance.get(index + 1)).x, ((Vec3)this.distance.get(index)).y, ((Vec3)this.distance.get(index + 1)).z);
   }

   public final int resolveSplineRoute(int idx) {
      int index = RangesKt.coerceIn(idx, 0, this.getSplineRouteNow());
      boolean flag = ((Vec3)this.distance.get(index + 1)).y >= ((Vec3)this.distance.get(index)).y;

      while (
         index < this.getSplineRouteNow()
            && this.point.get(index + 1) == FlightSplineRoute.SlopeProfile.VERTICAL
            && ((Vec3)this.distance.get(index + 2)).y >= ((Vec3)this.distance.get(index + 1)).y == flag
            && ((Vec3)this.distance.get(index + 2)).subtract((Vec3)this.distance.get(index + 1)).horizontalDistance() < 0.3
      ) {
         index++;
      }

      return index;
   }

   public final boolean computePosition(int idx, Vec3 vec, Vec3 vec2, double doubleVal) {
      Vec3 vec3 = this.resolvePosition(idx);
      return doubleVal < 0.05 && Math.hypot(vec2.x - vec3.x, vec2.z - vec3.z) <= 0.15 && Math.hypot(vec.x - vec3.x, vec.z - vec3.z) <= 0.2;
   }

   public final double resolvePositionAlt(Vec3 vec, int idx) {
      return this.resolveSplineRouteNow(this.resolvePositionNow(vec, idx));
   }

   public final double resolvePositionNow(Vec3 vec, int idx) {
      if (this.distance.size() == 1) {
         return 0.0;
      } else {
         int index = RangesKt.coerceIn(idx, 0, this.getSplineRouteNow());
         Vec3 vec2 = (Vec3)this.distance.get(index);
         Vec3 vec3 = ((Vec3)this.distance.get(index + 1)).subtract(vec2).multiply(1.0, 0.0, 1.0);
         double value = vec3.lengthSqr();
         double value2 = value < 1.0E-12 ? 1.0 : RangesKt.coerceIn(vec.subtract(vec2).multiply(1.0, 0.0, 1.0).dot(vec3) / value, 0.0, 1.0);
         return this.segment[index] + value2 * (this.segment[index + 1] - this.segment[index]);
      }
   }

   public final FlightSplineRoute.Projection resolveProjectionNow(Vec3 vec, Vec3 vec2, double doubleVal, int idx) {
      if (this.distance.size() == 1) {
         return new FlightSplineRoute.Projection(0.0, 0, (Vec3)this.distance.get(0));
      } else {
         int index = RangesKt.coerceIn(idx, 0, this.getSplineRouteNow());
         if (this.point.get(index) == FlightSplineRoute.SlopeProfile.VERTICAL) {
            double y = ((Vec3)this.distance.get(index)).y;
            double y2 = ((Vec3)this.distance.get(index + 1)).y;
            boolean flag = y2 >= y;
            boolean matched = flag ? vec.y >= y2 - 0.05 && vec2.y >= y2 : vec.y <= y2 + 0.4 + 0.05 && vec2.y <= y2 + 0.4;
            if (matched && index != this.getSplineRouteNow()) {
               FlightSplineRoute.Projection projection = this.resolveProjection(vec, vec2, doubleVal, index + 1, index + 1);
               return FlightSplineRoute.Projection.copyWithDefaults(projection, Math.max(projection.getDistance(), this.segment[index + 1]), 0, null, 6, null);
            } else {
               double value = Math.abs(y2 - y) < 1.0E-9 ? 1.0 : RangesKt.coerceIn((vec.y - y) / (y2 - y), 0.0, 0.999);
               double value2 = matched ? this.getSplineRoute() : this.segment[index] + value * (this.segment[index + 1] - this.segment[index]);
               return new FlightSplineRoute.Projection(value2, index, this.resolvePositionAlt(value2));
            }
         } else {
            return this.resolveProjection(vec, vec2, doubleVal, index, index > 0 && this.point.get(index - 1) == FlightSplineRoute.SlopeProfile.VERTICAL ? index : index - 1);
         }
      }
   }

   private FlightSplineRoute.Projection resolveProjection(Vec3 vec, Vec3 vec2, double doubleVal, int idx, int offset) {
      FlightSplineRoute.Projection projection = this.resolveProjection(vec, idx, idx + 3);
      FlightSplineRoute.Projection projection2;
      if (offset < idx) {
         FlightSplineRoute.Projection projection3 = this.resolveProjection(vec, offset, idx - 1);
         projection2 = projection3.getPoint().distanceTo(vec) + 1.0 < projection.getPoint().distanceTo(vec) ? projection3 : null;
         if (projection2 == null) {
            projection2 = projection;
         }
      } else {
         projection2 = projection;
      }

      FlightSplineRoute.Projection projection4 = projection2;
      int index = idx + 1;
      int index2 = Math.min(this.getSplineRouteNow(), idx + 3);
      for (; index <= index2; index++) {
            if (this.point.get(index) == FlightSplineRoute.SlopeProfile.VERTICAL) {
               if (index == idx + 1 && this.computePosition(index, vec, vec2, doubleVal)) {
                  return this.resolveProjection(vec, index, index);
               }

               if (projection4.getSegment() < index) {
                  return projection4;
               }

               FlightSplineRoute.Projection projection5 = this.resolveProjection(vec, offset, index - 1);
               return FlightSplineRoute.Projection.copyWithDefaults(projection5, Math.min(projection5.getDistance(), this.segment[index]), 0, null, 6, null);
            }

      }

      return projection4;
   }

   public final FlightSplineRoute.Stop resolveStop(int idx) {
      return this.stopArray[RangesKt.coerceIn(idx, ArraysKt.getIndices(this.stopArray))];
   }

   public final int resolveSplineRouteAlt(double doubleVal) {
      if (this.distance.size() == 1) {
         return 0;
      } else {
         double value = RangesKt.coerceIn(doubleVal, 0.0, this.getSplineRoute());
         int idx = 0;

         while (idx < this.getSplineRouteNow() && this.segment[idx + 1] <= value) {
            idx++;
         }

         return idx;
      }
   }

   public final Vec3 resolvePositionAlt(double doubleVal) {
      if (this.distance.size() == 1) {
         return (Vec3)this.distance.get(0);
      } else {
         double value = RangesKt.coerceIn(doubleVal, 0.0, this.getSplineRoute());
         int idx = this.resolveSplineRouteAlt(value);
         double value2 = this.segment[idx + 1] - this.segment[idx];
         return value2 < 1.0E-9
            ? (Vec3)this.distance.get(idx + 1)
            : ((Vec3)this.distance.get(idx))
               .add(((Vec3)this.distance.get(idx + 1)).subtract((Vec3)this.distance.get(idx)).scale((value - this.segment[idx]) / value2));
      }
   }

   public final double resolveSplineRouteNow(double doubleVal) {
      return this.resolvePositionAlt(doubleVal).y;
   }

   public final Vec3 resolvePositionNow(double doubleVal) {
      if (this.distance.size() == 1) {
         return Vec3.ZERO;
      } else {
         int idx = this.resolveSplineRouteAlt(doubleVal);

         while (idx < this.getSplineRouteNow() && ((Vec3)this.distance.get(idx + 1)).distanceToSqr((Vec3)this.distance.get(idx)) < 1.0E-12) {
            idx++;
         }

         Vec3 vec = ((Vec3)this.distance.get(idx + 1)).subtract((Vec3)this.distance.get(idx));
         return vec.lengthSqr() < 1.0E-12 ? Vec3.ZERO : vec.normalize();
      }
   }

   public final double resolveSplineRouteNowAlt(int idx) {
      return this.segment[RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.distance))];
   }

   public final double resolveSplineRouteAlt(double doubleVal, double doubleVal2) {
      double value = RangesKt.coerceIn(doubleVal, 0.0, this.getSplineRoute());
      double value2 = RangesKt.coerceIn(doubleVal2, value, this.getSplineRoute());
      double value3 = Math.max(this.resolveSplineRouteNow(value), this.resolveSplineRouteNow(value2));
      int idx = 0;

      for (int i = this.distance.size(); idx < i; idx++) {
         if (this.segment[idx] > value && this.segment[idx] < value2) {
            value3 = Math.max(value3, ((Vec3)this.distance.get(idx)).y);
         }
      }

      return value3;
   }

   public final Vec3 resolvePosition(Vec3 vec, double doubleVal, double doubleVal2) {
      double value = Math.min(doubleVal, this.getSplineRoute());

      while (true) {
         Vec3 vec2 = this.resolvePositionAlt(value);
         if (Math.hypot(vec2.x - vec.x, vec2.z - vec.z) >= doubleVal2) {
            return vec2;
         }

         if (value >= this.getSplineRoute()) {
            return null;
         }

         value = Math.min(this.getSplineRoute(), value + 0.5);
      }
   }

   public static enum SlopeProfile {
      LEVEL,
      STEEP,
      VERTICAL;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Projection {
      public final double distance;
      public final int segment;
      public final Vec3 point;

      public Projection(double distance2, int segment2, Vec3 point2) {
         this.distance = distance2;
         this.segment = segment2;
         this.point = point2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final int getSegment() {
         return this.segment;
      }

      public final Vec3 getPoint() {
         return this.point;
      }

      public final FlightSplineRoute.Projection resolveProjection(double doubleVal, int idx, Vec3 vec) {
         return new FlightSplineRoute.Projection(doubleVal, idx, vec);
      }

      public static FlightSplineRoute.Projection copyWithDefaults(FlightSplineRoute.Projection projection, double doubleVal, int idx, Vec3 vec, int index, Object obj) {
         if ((index & 1) != 0) {
            doubleVal = projection.distance;
         }

         if ((index & 2) != 0) {
            idx = projection.segment;
         }

         if ((index & 4) != 0) {
            vec = projection.point;
         }

         return projection.resolveProjection(doubleVal, idx, vec);
      }

      @Override
      public String toString() {
         Vec3 point2 = this.point;
         int segment2 = this.segment;
         double distance2 = this.distance;
         return "Projection(distance=" + distance2 + ", segment=" + segment2 + ", point=" + point2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.distance);
         idx = idx * 31 + Integer.hashCode(this.segment);
         return idx * 31 + this.point.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightSplineRoute.Projection)) {
            return false;
         } else {
            FlightSplineRoute.Projection projection = (FlightSplineRoute.Projection)other;
            if (Double.compare(this.distance, projection.distance) != 0) {
               return false;
            } else {
               return !(this.segment != projection.segment) && (Objects.equals(this.point, projection.point));
            }
         }
      }
   }

   public static final class Stop {
      public final Vec3 point;
      public final double distance;
      public final Integer shaft;

      public Stop(Vec3 point2, double distance2, Integer shaft2) {
         this.point = point2;
         this.distance = distance2;
         this.shaft = shaft2;
      }

      public final Vec3 getPoint() {
         return this.point;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final Integer getShaft() {
         return this.shaft;
      }

      @Override
      public String toString() {
         Integer shaft2 = this.shaft;
         double distance2 = this.distance;
         Vec3 point2 = this.point;
         return "Stop(point=" + point2 + ", distance=" + distance2 + ", shaft=" + shaft2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.point.hashCode();
         idx = idx * 31 + Double.hashCode(this.distance);
         return idx * 31 + (this.shaft == null ? 0 : this.shaft.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightSplineRoute.Stop)) {
            return false;
         } else {
            FlightSplineRoute.Stop stop = (FlightSplineRoute.Stop)other;
            if (!Objects.equals(this.point, stop.point)) {
               return false;
            } else {
               return !(Double.compare(this.distance, stop.distance) != 0) && (Objects.equals(this.shaft, stop.shaft));
            }
         }
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final double resolveCompanion(double doubleVal) {
         return doubleVal < 0.001 ? 1.09 : RangesKt.coerceIn(0.35 * Math.pow(0.7071 / Math.sin(doubleVal / 2.0), 0.87), 0.25, 1.09);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public FlightSplineRoute(java.util.List list) {
      this(list, false, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
