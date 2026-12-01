package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class RotationTolerance {
   public static final RotationTolerance.Companion COMPANION = new RotationTolerance.Companion(null);
   public final Angles minBounds;
   public final Angles maxBounds;
   @JvmField
   public static final int STABLE_MASK = Angles.STABILITY_FLAGS | Angles.STABILITY_FLAGS;
   public static final RotationTolerance INSTANCE = new RotationTolerance(new Angles(-180.0, -180.0), new Angles(180.0, 180.0));

   public RotationTolerance(Angles minBounds2, Angles maxBounds2) {
      this.minBounds = minBounds2;
      this.maxBounds = maxBounds2;
   }

   public final Angles getMinBounds() {
      return this.minBounds;
   }

   public final Angles getMaxBounds() {
      return this.maxBounds;
   }

   public final Angles normalizedError(Angles angles, Angles angles2) {
      if (this == INSTANCE) {
         return Angles.COMPANION.getZero();
      } else {
         Angles angles3 = COMPANION.angularOffset(angles, angles2);
         if (angles3 == null) {
            return new Angles(1000.0, 1000.0);
         } else {
            Angles angles4 = angles3;
            return new Angles(
               this.normalizeComponent(angles4.getYaw(), this.minBounds.getYaw(), this.maxBounds.getYaw()),
               this.normalizeComponent(angles4.getPitch(), this.minBounds.getPitch(), this.maxBounds.getPitch())
            );
         }
      }
   }

   public final boolean isWithinTolerance(Angles angles, Angles angles2) {
      Angles angles3 = this.normalizedError(angles, angles2);
      return angles3.getYaw() <= 1.0 && angles3.getPitch() <= 1.0;
   }

   private double normalizeComponent(double doubleVal, double doubleVal2, double doubleVal3) {
      return doubleVal >= 0.0 ? doubleVal / Math.max(doubleVal3, 0.05) : doubleVal / Math.min(doubleVal2, -0.05);
   }

   public static final RotationTolerance getINSTANCE() {
      return INSTANCE;
   }

   public static final class Companion {
      public Companion() {
      }

      public final RotationTolerance getUnbounded() {
         return RotationTolerance.getINSTANCE();
      }

      public final Angles angularOffset(Angles angles, Angles angles2) {
         double value = Math.toRadians(angles.getYaw());
         double value2 = Math.toRadians(angles.getPitch());
         double value3 = Math.toRadians(angles2.getYaw());
         double value4 = Math.toRadians(angles2.getPitch());
         double value5 = -Math.sin(value3) * Math.cos(value4);
         double value6 = -Math.sin(value4);
         double value7 = Math.cos(value3) * Math.cos(value4);
         double value8 = -Math.sin(value) * Math.cos(value2) * value5 - Math.sin(value2) * value6 + Math.cos(value) * Math.cos(value2) * value7;
         if (value8 <= 1.0E-6) {
            return null;
         } else {
            double value9 = -Math.cos(value) * value5 - Math.sin(value) * value7;
            double value10 = Math.sin(value) * Math.sin(value2) * value5 - Math.cos(value2) * value6 - Math.cos(value) * Math.sin(value2) * value7;
            return new Angles(Math.toDegrees(Math.atan2(value9, value8)), Math.toDegrees(Math.atan2(value10, value8)));
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
