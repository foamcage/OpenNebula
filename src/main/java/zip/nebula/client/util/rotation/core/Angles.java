package zip.nebula.client.util.rotation.core;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.event.ClientEvent;

public final class Angles {
   public static final Angles.Companion COMPANION = new Angles.Companion(null);
   public final double yaw;
   public final double pitch;
   public final double magnitude;
   public static final int STABILITY_FLAGS = 0;
   public static final Angles INSTANCE = new Angles(0.0, 0.0);


   public final double getYaw() {
      return this.yaw;
   }

   public final Angles rotateByRadians(double doubleVal) {
      double value = Math.cos(doubleVal);
      double value2 = Math.sin(doubleVal);
      return new Angles(this.yaw * value - this.pitch * value2, this.yaw * value2 + this.pitch * value);
   }

   public static final Angles getINSTANCE() {
      return INSTANCE;
   }

   public final Angles minus(Angles angles) {
      return new Angles(this.yaw - angles.yaw, this.pitch - angles.pitch);
   }

   public final Angles plus(Angles angles) {
      return new Angles(this.yaw + angles.yaw, this.pitch + angles.pitch);
   }

   public final double getMagnitude() {
      return this.magnitude;
   }

   public Angles(double yaw2, double pitch2) {
      this.yaw = yaw2;
      this.pitch = pitch2;
      this.magnitude = Math.hypot(this.yaw, this.pitch);
   }

   static {
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof Angles)) {
         return false;
      } else {
         Angles angles = (Angles)other;
         return !(Double.compare(this.yaw, angles.yaw) != 0) && (Double.compare(this.pitch, angles.pitch) == 0);
      }
   }

   @Override
   public String toString() {
      double pitch2 = this.pitch;
      double yaw2 = this.yaw;
      return "Angles(yaw=" + yaw2 + ", pitch=" + pitch2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.yaw);
      return idx * 31 + Double.hashCode(this.pitch);
   }


   public final Angles times(double doubleVal) {
      return new Angles(this.yaw * doubleVal, this.pitch * doubleVal);
   }

   public final double getPitch() {
      return this.pitch;
   }

   public static final class Companion {
      public final double angularDistance(Angles angles, Angles angles2) {
         double value = Math.toRadians(angles.getYaw());
         double value2 = Math.toRadians(angles.getPitch());
         double value3 = Math.toRadians(angles2.getYaw());
         double value4 = Math.toRadians(angles2.getPitch());
         double value5 = Math.cos(value2) * Math.cos(value4) * Math.cos(value - value3) + Math.sin(value2) * Math.sin(value4);
         return Math.toDegrees(Math.acos(RangesKt.coerceIn(value5, -1.0, 1.0)));
      }

      public final Angles getZero() {
         return Angles.getINSTANCE();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
