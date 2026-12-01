package zip.nebula.client.feature.mining.core;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class MetalDetectorSample {
   public static final MetalDetectorSample.Companion COMPANION = new MetalDetectorSample.Companion(null);
   public final double distance;
   public final List samplePositions;
   public final long timestampMs;
   public final double maxSpreadFromFirst;
   public final Vec3 centroid;
   public final double boundingRadius;

   public final boolean matchesSample(MetalDetectorSample metalDetectorSample) {
      if (this.distance == metalDetectorSample.distance && this.samplePositions.size() == metalDetectorSample.samplePositions.size()) {
         Iterable indices = CollectionsKt.getIndices(this.samplePositions);
         boolean flag;
         if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
            flag = true;
         } else {
            label58: {
               Iterator it = indices.iterator();

               while (it.hasNext()) {
                  int idx = ((IntIterator)it).nextInt();
                  if (!(((Vec3)this.samplePositions.get(idx)).distanceToSqr((Vec3)metalDetectorSample.samplePositions.get(idx)) < 1.0E-4)) {
                     flag = false;
                     break label58;
                  }
               }

               flag = true;
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public final double getMaxSpreadFromFirst() {
      return this.maxSpreadFromFirst;
   }

   public final long getTimestampMs() {
      return this.timestampMs;
   }

   public final boolean isConsistentWithCandidate(BlockPos pos) {
      if (this.samplePositions.size() > 1 && Math.abs(this.centroid.distanceTo(COMPANION.treasureReferencePoint(pos)) - this.distance) > this.boundingRadius + 0.052000000000000005) {
         return false;
      } else {
         Iterable samplePositions2 = this.samplePositions;
         boolean flag;
         if (samplePositions2 instanceof Collection && ((Collection)samplePositions2).isEmpty()) {
            flag = false;
         } else {
            for (Object item : samplePositions2) {
               Vec3 vec = (Vec3)item;
               if (Math.abs(COMPANION.distanceToCandidate(vec, pos) - this.distance) <= 0.052000000000000005) {
                  return true;
               }
            }

            flag = false;
         }

         return flag;
      }
   }

   public final List getSamplePositions() {
      return this.samplePositions;
   }

   public final double getDistance() {
      return this.distance;
   }

   public MetalDetectorSample(double distance2, List samplePositions2, long timestampMs2) {
      this.distance = distance2;
      this.samplePositions = samplePositions2;
      this.timestampMs = timestampMs2;
      Iterable samplePositions3 = this.samplePositions;
      Iterator it = samplePositions3.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Vec3 vec = (Vec3)it.next();
         double distance3 = vec.distanceTo((Vec3)this.samplePositions.get(0));

         while (it.hasNext()) {
            Vec3 vec2 = (Vec3)it.next();
            double distance4 = vec2.distanceTo((Vec3)this.samplePositions.get(0));
            distance3 = Math.max(distance3, distance4);
         }

         this.maxSpreadFromFirst = distance3;
         Iterable samplePositions4 = this.samplePositions;
         double value = 0.0;

         for (Object item : samplePositions4) {
            Vec3 vec3 = (Vec3)item;
            double x = vec3.x;
            value += x;
         }

         Iterable samplePositions5 = this.samplePositions;
         double value2 = 0.0;

         for (Object item2 : samplePositions5) {
            Vec3 vec4 = (Vec3)item2;
            double y = vec4.y;
            value2 += y;
         }

         Iterable samplePositions6 = this.samplePositions;
         double value3 = 0.0;

         for (Object item3 : samplePositions6) {
            Vec3 vec5 = (Vec3)item3;
            double z = vec5.z;
            value3 += z;
         }

         this.centroid = new Vec3(value, value2, value3).scale(1.0 / (double)this.samplePositions.size());
         samplePositions3 = this.samplePositions;
         it = samplePositions3.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            vec = (Vec3)it.next();
            distance3 = vec.distanceTo(this.centroid);

            while (it.hasNext()) {
               Vec3 vec6 = (Vec3)it.next();
               double distance5 = vec6.distanceTo(this.centroid);
               distance3 = Math.max(distance3, distance5);
            }

            this.boundingRadius = distance3;
         }
      }
   }

   public final boolean isSingleSample() {
      return this.samplePositions.size() == 1;
   }

   public static final class Companion {
      public Companion() {
      }

      public final Vec3 treasureReferencePoint(BlockPos pos) {
         return new Vec3((double)pos.getX(), (double)pos.getY() + 1.0, (double)pos.getZ());
      }

      public final double distanceToCandidate(Vec3 vec, BlockPos pos) {
         return vec.distanceTo(this.treasureReferencePoint(pos));
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
