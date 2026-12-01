package zip.nebula.client.util.rotation.human;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.util.math.SplitMixRandom;

public final class HandTraits {
   public static final HandTraits.Companion COMPANION = new HandTraits.Companion(null);
   public final double speed;
   public final double precision;
   public final double overshoot;
   public final double reactionMs;
   public final double steadiness;
   public final double curve;
   public final double activity;
   public final boolean leftHanded;
   public static final HandTraits INSTANCE = new HandTraits(25.0, 85.0, 10.0, 250.0, 85.0, 35.0, 20.0, false);
   public static final HandTraits handTraits = new HandTraits(50.0, 80.0, 15.0, 210.0, 80.0, 35.0, 25.0, false);
   public static final HandTraits activeHandTraits = new HandTraits(72.0, 74.0, 22.0, 185.0, 76.0, 38.0, 30.0, false);
   public static final HandTraits currentHandTraits = new HandTraits(40.0, 95.0, 5.0, 220.0, 95.0, 30.0, 20.0, false);

   public final double getPrecision() {
      return this.precision;
   }

   public final double getReactionMs() {
      return this.reactionMs;
   }

   public final double getCurve() {
      return this.curve;
   }

   public final double getSpeed() {
      return this.speed;
   }

   public final HandProfile resolveMotorProfile(MeasuredHand measuredHand) {
      MeasuredHand measuredHand2 = measuredHand != null ? measuredHand.getMeasuredHand() : null;
      HandTraits handTraits2 = this.resolveHandTraits(measuredHand2 != null ? measuredHand2.getSpeed() : this.speed);
      double value = measuredHand2 != null ? measuredHand2.getSpeed() : handTraits2.speed;
      double value2 = measuredHand2 != null ? measuredHand2.getOvershoot() : handTraits2.overshoot;
      double value3 = handTraits2.precision / 100.0;
      double value4 = handTraits2.activity / 100.0;
      double value5 = handTraits2.reactionMs / 1000.0;
      double value6 = measuredHand2 != null ? measuredHand2.getSteadiness() : handTraits2.steadiness;
      return new HandProfile(
         COMPANION.resolveCompanionActive(value),
         COMPANION.resolveCompanionDirect(value),
         0.03,
         0.14,
         HandTraits.Companion.resolveCompanion(COMPANION, 0.04, 0.2, value2 / 100.0),
         HandTraits.Companion.resolveCompanion(COMPANION, 1.03, 1.07, value2 / 100.0),
         HandTraits.Companion.resolveCompanion(COMPANION, 1.0, 0.4, value3),
         Math.toRadians(HandTraits.Companion.resolveCompanion(COMPANION, 2.2, 0.7, value3)),
         HandTraits.Companion.resolveCompanion(COMPANION, 1.0, 0.6, value3),
         COMPANION.resolveCompanionNext(measuredHand2 != null ? measuredHand2.getCorrections() : 100.0 - handTraits2.precision),
         value5,
         value5 * 0.35,
         COMPANION.resolveCompanionNow(value6),
         HandTraits.Companion.resolveCompanion(COMPANION, 0.06, 0.02, value6 / 100.0),
         HandTraits.Companion.resolveCompanion(COMPANION, 0.12, 0.02, value6 / 100.0),
         COMPANION.resolveCompanionSafe(measuredHand2 != null ? measuredHand2.getCurve() : handTraits2.curve),
         (measuredHand2 != null ? measuredHand2.isLeftHanded() : handTraits2.leftHanded) ? -1.0 : 1.0,
         HandTraits.Companion.resolveCompanion(COMPANION, 2.2, 3.6, value / 100.0),
         HandTraits.Companion.resolveCompanion(COMPANION, 0.03, 0.25, value4)
      );
   }

   public final HandTraits copy(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, double doubleVal7, boolean flag) {
      return new HandTraits(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6, doubleVal7, flag);
   }

   public static final HandTraits getCurrentHandTraits() {
      return currentHandTraits;
   }

   public static final HandTraits getActiveHandTraits() {
      return activeHandTraits;
   }

   public static HandProfile resolveMotorProfile(HandTraits handTraits2, MeasuredHand measuredHand, int idx, Object obj) {
      if ((idx & 1) != 0) {
         measuredHand = null;
      }

      return handTraits2.resolveMotorProfile(measuredHand);
   }

   public final HandTraits resolveHandTraits(double doubleVal) {
      double value = RangesKt.coerceAtMost(this.precision, COMPANION.resolveCompanionFast(doubleVal));
      double value2 = RangesKt.coerceAtLeast(this.overshoot, COMPANION.resolveCompanionCached(doubleVal));
      double value3 = RangesKt.coerceAtMost(this.steadiness, COMPANION.resolveCompanion(doubleVal));
      double value4 = RangesKt.coerceIn(this.reactionMs, 150.0, 320.0);
      return copyWithDefaults(this, 0.0, value, value2, value4, value3, 0.0, 0.0, false, 225, null);
   }

   public static final HandTraits getINSTANCE() {
      return INSTANCE;
   }

   public static HandTraits copyWithDefaults(HandTraits handTraits2, double doubleVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = handTraits2.speed;
      }

      return handTraits2.resolveHandTraits(doubleVal);
   }

   public HandTraits(double speed2, double precision2, double overshoot2, double reactionMs2, double steadiness2, double curve2, double activity2, boolean leftHanded2) {
      this.speed = speed2;
      this.precision = precision2;
      this.overshoot = overshoot2;
      this.reactionMs = reactionMs2;
      this.steadiness = steadiness2;
      this.curve = curve2;
      this.activity = activity2;
      this.leftHanded = leftHanded2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HandTraits)) {
         return false;
      } else {
         HandTraits handTraits2 = (HandTraits)other;
         if (Double.compare(this.speed, handTraits2.speed) != 0) {
            return false;
         } else if (Double.compare(this.precision, handTraits2.precision) != 0) {
            return false;
         } else if (Double.compare(this.overshoot, handTraits2.overshoot) != 0) {
            return false;
         } else if (Double.compare(this.reactionMs, handTraits2.reactionMs) != 0) {
            return false;
         } else if (Double.compare(this.steadiness, handTraits2.steadiness) != 0) {
            return false;
         } else if (Double.compare(this.curve, handTraits2.curve) != 0) {
            return false;
         } else {
            return !(Double.compare(this.activity, handTraits2.activity) != 0) && (this.leftHanded == handTraits2.leftHanded);
         }
      }
   }

   @Override
   public String toString() {
      boolean leftHanded2 = this.leftHanded;
      double activity2 = this.activity;
      double curve2 = this.curve;
      double steadiness2 = this.steadiness;
      double reactionMs2 = this.reactionMs;
      double overshoot2 = this.overshoot;
      double precision2 = this.precision;
      double speed2 = this.speed;
      return "HandTraits(speed="
         + speed2
         + ", precision="
         + precision2
         + ", overshoot="
         + overshoot2
         + ", reactionMs="
         + reactionMs2
         + ", steadiness="
         + steadiness2
         + ", curve="
         + curve2
         + ", activity="
         + activity2
         + ", leftHanded="
         + leftHanded2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.speed);
      idx = idx * 31 + Double.hashCode(this.precision);
      idx = idx * 31 + Double.hashCode(this.overshoot);
      idx = idx * 31 + Double.hashCode(this.reactionMs);
      idx = idx * 31 + Double.hashCode(this.steadiness);
      idx = idx * 31 + Double.hashCode(this.curve);
      idx = idx * 31 + Double.hashCode(this.activity);
      return idx * 31 + Boolean.hashCode(this.leftHanded);
   }

   public static final HandTraits getHandTraits() {
      return handTraits;
   }

   public final double getOvershoot() {
      return this.overshoot;
   }

   public final double getActivity() {
      return this.activity;
   }

   public final boolean isLeftHanded() {
      return this.leftHanded;
   }

   public final double getSteadiness() {
      return this.steadiness;
   }

   public static HandTraits copyWithDefaults(
      HandTraits handTraits2,
      double doubleVal,
      double doubleVal2,
      double doubleVal3,
      double doubleVal4,
      double doubleVal5,
      double doubleVal6,
      double doubleVal7,
      boolean flag,
      int idx,
      Object obj
   ) {
      if ((idx & 1) != 0) {
         doubleVal = handTraits2.speed;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = handTraits2.precision;
      }

      if ((idx & 4) != 0) {
         doubleVal3 = handTraits2.overshoot;
      }

      if ((idx & 8) != 0) {
         doubleVal4 = handTraits2.reactionMs;
      }

      if ((idx & 16) != 0) {
         doubleVal5 = handTraits2.steadiness;
      }

      if ((idx & 32) != 0) {
         doubleVal6 = handTraits2.curve;
      }

      if ((idx & 64) != 0) {
         doubleVal7 = handTraits2.activity;
      }

      if ((idx & 128) != 0) {
         flag = handTraits2.leftHanded;
      }

      return handTraits2.copy(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6, doubleVal7, flag);
   }

   public static final class Companion {
      public final double resolveCompanion(double doubleVal) {
         return 100.0 - 0.5 * Math.max(0.0, doubleVal - 50.0);
      }

      public final HandTraits getHandTraits() {
         return HandTraits.getHandTraits();
      }

      public final double resolveCompanionNow(double doubleVal) {
         return this.resolveCompanion(0.05, 0.02, doubleVal / 100.0);
      }

      private double resolveCompanion(double doubleVal, double doubleVal2, double doubleVal3) {
         return doubleVal + (doubleVal2 - doubleVal) * RangesKt.coerceIn(doubleVal3, 0.0, 1.0);
      }

      public final double resolveCompanionSafe(double doubleVal) {
         return this.resolveCompanion(0.03, 0.11, doubleVal / 100.0);
      }

      public final HandTraits getHandTraitsNow() {
         return HandTraits.getINSTANCE();
      }

      public final double resolveCompanionDirect(double doubleVal) {
         return this.resolveCompanion(0.08, 0.056, doubleVal / 100.0);
      }

      public final double resolveCompanionFast(double doubleVal) {
         return 100.0 - 0.7 * Math.max(0.0, doubleVal - 40.0);
      }

      public final double resolveCompanionCached(double doubleVal) {
         return 0.6 * Math.max(0.0, doubleVal - 45.0);
      }

      public final double resolveCompanionActive(double doubleVal) {
         return this.resolveCompanion(0.095, 0.065, doubleVal / 100.0);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      private static final double resolveMotorNoise(SplitMixRandom splitMixRandom, double doubleVal, double doubleVal2) {
         return RangesKt.coerceIn(splitMixRandom.nextGaussian(doubleVal, doubleVal2), 5.0, 95.0);
      }

      public final double resolveCompanionNext(double doubleVal) {
         return this.resolveCompanion(0.4, 0.8, doubleVal / 100.0);
      }

      public static final double resolveCompanion(HandTraits.Companion companion, double doubleVal, double doubleVal2, double doubleVal3) {
         return companion.resolveCompanion(doubleVal, doubleVal2, doubleVal3);
      }

      public final HandTraits getHandTraitsSafe() {
         return HandTraits.getCurrentHandTraits();
      }

      public final HandTraits resolveHandTraits(SplitMixRandom splitMixRandom) {
         return HandTraits.copyWithDefaults(
            new HandTraits(
               resolveMotorNoise(splitMixRandom, 48.0, 12.0),
               resolveMotorNoise(splitMixRandom, 80.0, 7.0),
               resolveMotorNoise(splitMixRandom, 15.0, 6.0),
               RangesKt.coerceIn(splitMixRandom.nextGaussian(215.0, 25.0), 150.0, 320.0),
               resolveMotorNoise(splitMixRandom, 80.0, 7.0),
               resolveMotorNoise(splitMixRandom, 35.0, 10.0),
               resolveMotorNoise(splitMixRandom, 25.0, 10.0),
               splitMixRandom.nextChance(0.1)
            ),
            0.0,
            1,
            null
         );
      }

      public final HandTraits getHandTraitsDirect() {
         return HandTraits.getActiveHandTraits();
      }
   }
}
