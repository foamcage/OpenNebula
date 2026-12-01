package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class MotorGoal {
   public final Angles aim;
   public final Angles velocity;
   public final double width;
   public final double tolerance;
   public final boolean exact;
   public final double speed;
   public final boolean holds;
   public final RotationTolerance slack;
   public final Angles viewVelocity;
   public final Angles ownVelocity;
   public final boolean passing;
   @JvmField
   public static final int COUNTER = Angles.STABILITY_FLAGS
      | Angles.STABILITY_FLAGS
      | Angles.STABILITY_FLAGS
      | Angles.STABILITY_FLAGS
      | Angles.STABILITY_FLAGS
      | Angles.STABILITY_FLAGS;

   public MotorGoal(
      Angles aim2,
      Angles velocity2,
      double width2,
      double tolerance2,
      boolean exact2,
      double speed2,
      boolean holds2,
      RotationTolerance slack2,
      Angles viewVelocity2,
      Angles ownVelocity2,
      boolean passing2
   ) {
      this.aim = aim2;
      this.velocity = velocity2;
      this.width = width2;
      this.tolerance = tolerance2;
      this.exact = exact2;
      this.speed = speed2;
      this.holds = holds2;
      this.slack = slack2;
      this.viewVelocity = viewVelocity2;
      this.ownVelocity = ownVelocity2;
      this.passing = passing2;
   }

   public MotorGoal(
      Angles angles,
      Angles angles2,
      double doubleVal,
      double doubleVal2,
      boolean flag,
      double doubleVal3,
      boolean flag2,
      RotationTolerance rotationTolerance,
      Angles angles3,
      Angles angles4,
      boolean flag3,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 2) != 0) {
         angles2 = Angles.COMPANION.getZero();
      }

      if ((idx & 32) != 0) {
         doubleVal3 = 1.0;
      }

      if ((idx & 64) != 0) {
         flag2 = true;
      }

      if ((idx & 128) != 0) {
         rotationTolerance = null;
      }

      if ((idx & 256) != 0) {
         angles3 = null;
      }

      if ((idx & 512) != 0) {
         angles4 = Angles.COMPANION.getZero();
      }

      if ((idx & 1024) != 0) {
         flag3 = false;
      }

      this(angles, angles2, doubleVal, doubleVal2, flag, doubleVal3, flag2, rotationTolerance, angles3, angles4, flag3);
   }

   public final Angles getAim() {
      return this.aim;
   }

   public final Angles getVelocity() {
      return this.velocity;
   }

   public final double getWidth() {
      return this.width;
   }

   public final double getTolerance() {
      return this.tolerance;
   }

   public final boolean isExact() {
      return this.exact;
   }

   public final double getSpeed() {
      return this.speed;
   }

   public final boolean isHolds() {
      return this.holds;
   }

   public final RotationTolerance getSlack() {
      return this.slack;
   }

   public final Angles getViewVelocity() {
      return this.viewVelocity;
   }

   public final Angles getOwnVelocity() {
      return this.ownVelocity;
   }

   public final boolean isPassing() {
      return this.passing;
   }

   @Override
   public String toString() {
      boolean passing2 = this.passing;
      Angles ownVelocity2 = this.ownVelocity;
      Angles viewVelocity2 = this.viewVelocity;
      RotationTolerance slack2 = this.slack;
      boolean holds2 = this.holds;
      double speed2 = this.speed;
      boolean exact2 = this.exact;
      double tolerance2 = this.tolerance;
      double width2 = this.width;
      Angles velocity2 = this.velocity;
      Angles aim2 = this.aim;
      return "MotorGoal(aim="
         + aim2
         + ", velocity="
         + velocity2
         + ", width="
         + width2
         + ", tolerance="
         + tolerance2
         + ", exact="
         + exact2
         + ", speed="
         + speed2
         + ", holds="
         + holds2
         + ", slack="
         + slack2
         + ", viewVelocity="
         + viewVelocity2
         + ", ownVelocity="
         + ownVelocity2
         + ", passing="
         + passing2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.aim.hashCode();
      idx = idx * 31 + this.velocity.hashCode();
      idx = idx * 31 + Double.hashCode(this.width);
      idx = idx * 31 + Double.hashCode(this.tolerance);
      idx = idx * 31 + Boolean.hashCode(this.exact);
      idx = idx * 31 + Double.hashCode(this.speed);
      idx = idx * 31 + Boolean.hashCode(this.holds);
      idx = idx * 31 + (this.slack == null ? 0 : this.slack.hashCode());
      idx = idx * 31 + (this.viewVelocity == null ? 0 : this.viewVelocity.hashCode());
      idx = idx * 31 + this.ownVelocity.hashCode();
      return idx * 31 + Boolean.hashCode(this.passing);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MotorGoal)) {
         return false;
      } else {
         MotorGoal motorGoal = (MotorGoal)other;
         if (!Objects.equals(this.aim, motorGoal.aim)) {
            return false;
         } else if (!Objects.equals(this.velocity, motorGoal.velocity)) {
            return false;
         } else if (Double.compare(this.width, motorGoal.width) != 0) {
            return false;
         } else if (Double.compare(this.tolerance, motorGoal.tolerance) != 0) {
            return false;
         } else if (this.exact != motorGoal.exact) {
            return false;
         } else if (Double.compare(this.speed, motorGoal.speed) != 0) {
            return false;
         } else if (this.holds != motorGoal.holds) {
            return false;
         } else if (!Objects.equals(this.slack, motorGoal.slack)) {
            return false;
         } else if (!Objects.equals(this.viewVelocity, motorGoal.viewVelocity)) {
            return false;
         } else {
            return (Objects.equals(this.ownVelocity, motorGoal.ownVelocity)) && (this.passing == motorGoal.passing);
         }
      }
   }

   public MotorGoal(Angles angles, double doubleVal, double doubleVal2, boolean flag, boolean flag2) {
      this(angles, (Angles) null, doubleVal, doubleVal2, flag, 0.0, flag2, (RotationTolerance) null, (Angles) null, (Angles) null, false, 1954, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
