package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.util.math.SplitMixRandom;
import zip.nebula.client.util.rotation.core.Angles;
import zip.nebula.client.util.rotation.core.MotorGoal;
import zip.nebula.client.util.rotation.core.RotationTolerance;
public final class HumanizedRotationPlanner {
   public HandProfile motorProfile;
   public final SplitMixRandom motorNoise;
   public Angles angleDelta;
   public final ArrayList entries;
   public double threshold;
   public MotorGoal motorGoal;
   public Angles activeAngleDelta;
   public double activeThreshold;
   public double currentThreshold;
   public int counter;
   public Angles currentAngleDelta;
   public double primaryThreshold;
   public double secondaryThreshold;
   public double cachedThreshold;
   public boolean active;
   public Angles primaryAngleDelta;
   public Angles secondaryAngleDelta;
   public Angles cachedAngleDelta;
   public double nextThreshold;
   public double pendingThreshold;
   public boolean currentActive;
   public double targetThreshold;
   public Angles nextAngleDelta;
   public double latestThreshold;
   public double previousThreshold;
   public double initialThreshold;
   public boolean primaryActive;
   public boolean secondaryActive;
   public MinimumJerkCurve minimumJerkCurve;
   public Angles pendingAngleDelta;
   public double defaultThreshold;
   public Angles targetAngleDelta;
   public double fallbackThreshold;
   public double effectiveThreshold;
   public double resolvedThreshold;
   public double trackedThreshold;
   public boolean cachedActive;
   public double updatedThreshold;
   public Function1 handlerCallback;
   public double filteredThreshold;
   public static final double THRESHOLD = Math.log(2.0);
   public static final double ACTIVE_THRESHOLD = Math.cos(Math.toRadians(55.0));
   public static final double CURRENT_THRESHOLD = HandProfile.COMPANION.getDefaultProfile().getTwitchChance();

   public final void resetAngles(Angles angleDelta2, double threshold2) {
      this.angleDelta = angleDelta2;
      this.entries.clear();
      this.threshold = threshold2;
      this.motorGoal = null;
      this.active = false;
      this.currentActive = false;
      this.secondaryActive = false;
      this.primaryAngleDelta = Angles.COMPANION.getZero();
      this.minimumJerkCurve = null;
      this.resolvedThreshold = 0.0;
      this.trackedThreshold = 0.0;
      this.cachedActive = false;
      this.cachedThreshold = threshold2;
      this.counter = 0;
      this.currentAngleDelta = Angles.COMPANION.getZero();
   }

   private void updateRotationPlanner() {
      this.activeAngleDelta = Angles.COMPANION.getZero();
      this.secondaryThreshold = 0.1;
   }

   private Angles resolveAngleDelta(double doubleVal, boolean flag) {
      Angles zero = Angles.COMPANION.getZero();

      for (RotationCurve rotationCurve : ((Iterable<RotationCurve>)(this.entries))) {
         if (!flag || rotationCurve.isComplete()) {
            zero = zero.plus(rotationCurve.sampleVelocity(doubleVal));
         }
      }

      return zero;
   }

   private void handleMotorGoal(MotorGoal motorGoal2, RotationTolerance rotationTolerance, double doubleVal) {
      this.nextAngleDelta = this.resolveAngleDelta(motorGoal2, rotationTolerance, this.resolveAngleDeltaAlt(doubleVal));
      double magnitude = motorGoal2.getAim().plus(this.nextAngleDelta).minus(this.angleDelta).getMagnitude();
      double value = Math.min(0.15 + 0.02 * magnitude, 0.4) * this.resolveRotationPlanner(0.85, 1.15) * motorGoal2.getSpeed();
      this.latestThreshold = this.threshold + value;
      Angles angles = this.resolveAngleDeltaAlt(motorGoal2, doubleVal).minus(this.angleDelta);
      CollectionsKt.addAll(
         this.entries, collectItems(this, angles, this.threshold, value, this.computeAngles(angles), 1.3 * this.resolveRotationPlanner(0.9, 1.1), false, 32, null)
      );
      this.previousThreshold = this.threshold + value * this.resolveRotationPlanner(0.35, 0.5);
   }

   public final double resolveHandProfile(double doubleVal, double doubleVal2, double doubleVal3, HandProfile handProfile) {
      double value = handProfile.getFittsA() + handProfile.getFittsB() * this.resolveRotationPlannerSafe(doubleVal / Math.max(doubleVal2, 0.3) + 1.0);
      double value2 = 0.08 + doubleVal * 0.0023;
      return 0.02 * doubleVal3 + Math.max(Math.max(value, value2) * doubleVal3, 0.06 * Math.min(1.0, doubleVal3));
   }

   private void handleMotorGoal(MotorGoal motorGoal2) {
      this.updatedThreshold = this.threshold + this.motorNoise.nextExponential(Math.max(this.motorProfile.getHoldRate(), 0.001));
      if (!motorGoal2.isExact() && motorGoal2.isHolds() && !(this.motorProfile.getHoldRate() <= 0.0) && !(motorGoal2.getVelocity().getMagnitude() > 0.05)) {
         Angles angleDelta2 = this.getAngleDelta();
         double value = Math.max(this.resolveRotationPlanner(0.15, 0.7), 1.5 * this.filteredThreshold);
         Angles angles;
         if (this.motorNoise.nextChance(0.5) && motorGoal2.getAim().minus(angleDelta2).getMagnitude() > 1.0E-6) {
            Angles angles2 = motorGoal2.getAim().minus(angleDelta2);
            angles = angles2.times(1.0 / angles2.getMagnitude()).rotateByRadians(this.motorNoise.nextGaussian(0.0, 0.5));
         } else {
            angles = new Angles(1.0, 0.0).rotateByRadians(this.motorNoise.nextRange(0.0, Math.PI * 2));
         }

         Angles angles3 = angles;
         Angles angles4 = angleDelta2.plus(angles3.times(value));
         if (!(angles4.minus(motorGoal2.getAim()).getMagnitude() > motorGoal2.getTolerance() * 0.8)) {
            if (this.handlerCallback != null ? (Boolean)this.handlerCallback.invoke(angles4) : true) {
               this.entries
                  .add(
                     new MinimumJerkCurve(angles3.times(value), this.threshold, this.resolveRotationPlanner(0.07, 0.15), this.resolveRotationPlanner(this.motorProfile.getSigmaMin(), this.motorProfile.getSigmaMax()), 0.0)
                  );
            }
         }
      }
   }

   public final boolean shouldRotationPlanner() {
      return !this.entries.isEmpty() || this.active;
   }

   private double resolveAngles(Angles angles, Angles angles2, MotorGoal motorGoal2) {
      return resolveAngleDelta(this, angles, angles2, motorGoal2, false, 8, null).getMagnitude();
   }

   public final boolean hasRotationPlanner() {
      return !this.entries.isEmpty() || this.minimumJerkCurve != null;
   }

   private void updateRotationPlannerNow() {
      this.primaryAngleDelta = this.primaryAngleDelta.plus(resolveAngleDelta(this, this.threshold, false, 2, null));
      this.angleDelta = this.getAngleDeltaNow();
      this.entries.clear();
   }

   public final void setHandlerCallback(Function1 handlerCallback2) {
      this.handlerCallback = handlerCallback2;
   }

   public final HandProfile getMotorProfile() {
      return this.motorProfile;
   }

   private void handleMotorGoal(MotorGoal motorGoal2, double doubleVal) {
      Angles angles = this.resolveAngleDelta(motorGoal2);
      boolean flag = motorGoal2.getVelocity().getMagnitude() <= 3.0;
      if (!flag) {
         this.nextThreshold = this.threshold;
      }

      if (this.minimumJerkCurve != null && this.hasMotorGoal(motorGoal2)) {
         this.minimumJerkCurve = null;
         this.primaryActive = false;
      }

      MinimumJerkCurve minimumJerkCurve2 = this.minimumJerkCurve;
      if (minimumJerkCurve2 != null) {
         double value = this.threshold - minimumJerkCurve2.getThreshold();
         Angles angles2 = this.targetAngleDelta.times(0.06 * (1.0 - Math.exp(-value / 0.06)));
         Angles angles3 = this.pendingAngleDelta.plus(angles2);
         if (this.resolveAngles(angles3, angles, motorGoal2) > this.defaultThreshold * 1.5 + 10.0) {
            this.handleMotorGoalSafe(motorGoal2);
            this.handleMotorGoal(motorGoal2, 0.0);
            return;
         }

         Angles angles4 = this.angleDelta.plus(resolveAngleDelta(this, this.angleDelta, angles, motorGoal2, false, 8, null));
         Angles angles5 = angles3.plus(angles4.minus(angles3).times(minimumJerkCurve2.evaluateProgress(this.threshold)));
         if (doubleVal > 0.0) {
            this.primaryAngleDelta = angles5.minus(this.angleDelta).times(1.0 / doubleVal);
         }

         this.angleDelta = angles5;
         if (minimumJerkCurve2.isFinished(this.threshold)) {
            this.minimumJerkCurve = null;
            if (this.primaryActive && flag) {
               this.updateRotationPlannerFast();
               return;
            }

            this.primaryActive = false;
         }
      } else if (flag && !this.hasMotorGoalNow(motorGoal2)) {
         this.handleMotorGoalSafe(motorGoal2);
         this.primaryActive = true;
      } else if (doubleVal > 0.0) {
         this.computeMotorGoal(motorGoal2, angles, doubleVal);
         if (!this.hasMotorGoalNow(motorGoal2) && this.resolveAngles(this.getAngleDeltaNow(), angles, motorGoal2) > 12.0) {
            this.handleMotorGoalSafe(motorGoal2);
         } else if (flag && this.shouldRotationPlannerNow() && this.threshold - this.nextThreshold >= this.pendingThreshold) {
            this.handleMotorGoalExtra(motorGoal2, angles);
            return;
         }
      }

      double value2 = Angles.COMPANION.angularDistance(this.getAngleDeltaNow(), angles);
      this.cachedActive = this.minimumJerkCurve == null && (this.hasMotorGoalNow(motorGoal2) || value2 <= Math.min(this.resolveMotorGoal(motorGoal2), 1.5));
   }

   private boolean hasMotorGoal(MotorGoal motorGoal2) {
      RotationTolerance slack = motorGoal2.getSlack();
      if (slack != null) {
         Angles angles = slack.normalizedError(motorGoal2.getAim(), this.getAngleDeltaNow());
         if (angles != null) {
            Angles angles2 = angles;
            return Math.max(angles2.getYaw(), angles2.getPitch()) <= 0.6;
         }
      }

      return false;
   }

   public final void updateRotationPlannerSafe() {
      if (this.active) {
         this.updateRotationPlannerFast();
      }

      this.cachedThreshold = Math.max(this.cachedThreshold, this.threshold + this.motorNoise.nextLogNormal(this.motorProfile.getReactionTime(), 0.15));
      this.currentThreshold = Math.max(this.currentThreshold, this.cachedThreshold);
      this.cachedActive = false;
   }

   private void handleMotorGoalNow(MotorGoal motorGoal2) {
      Angles angleDeltaNow = this.getAngleDeltaNow();
      this.primaryAngleDelta = resolveAngleDelta(this, this.threshold, false, 2, null);
      this.cachedAngleDelta = motorGoal2.getOwnVelocity();
      this.secondaryAngleDelta = Angles.COMPANION.getZero();
      this.nextThreshold = this.threshold;
      this.pendingThreshold = this.resolveRotationPlanner(0.25, 0.5) * motorGoal2.getSpeed();
      this.angleDelta = angleDeltaNow;
      this.entries.clear();
      this.active = true;
      this.currentActive = false;
      this.initialThreshold = Double.NaN;
      this.primaryActive = false;
      this.cachedActive = false;
      if (!this.hasMotorGoalNow(motorGoal2) && this.resolveAngles(angleDeltaNow, this.resolveAngleDelta(motorGoal2), motorGoal2) > 6.0) {
         this.handleMotorGoalSafe(motorGoal2);
      }
   }

   private double resolveRotationPlanner() {
      return RangesKt.coerceIn(this.motorNoise.nextLogNormal(0.6, 0.5), 0.2, 1.8);
   }

   private void handleMotorGoalNow(MotorGoal motorGoal2, RotationTolerance rotationTolerance, double doubleVal) {
      this.previousThreshold = this.threshold + this.resolveRotationPlanner(0.03, 0.06);
      if (!this.isAngles(this.resolveAngleDeltaAlt(motorGoal2, doubleVal).minus(this.getAngleDelta()))) {
         Angles angles = motorGoal2.getAim().plus(this.resolveAngleDeltaAlt(doubleVal).times(Math.max(this.latestThreshold - this.threshold, 0.0)));
         Angles angles2 = rotationTolerance.normalizedError(angles, this.getAngleDelta());
         if (!(Math.max(angles2.getYaw(), angles2.getPitch()) <= 0.8)) {
            this.updateRotationPlannerNow();
            this.handleMotorGoal(motorGoal2, rotationTolerance, doubleVal);
         }
      }
   }

   private boolean isAngles(Angles angles) {
      MinimumJerkCurve minimumJerkCurve2 = this.resolveMinimumJerkCurve();
      if (minimumJerkCurve2 == null) {
         return false;
      } else {
         MinimumJerkCurve minimumJerkCurve3 = minimumJerkCurve2;
         double value = minimumJerkCurve3.evaluateProgress(this.threshold);
         if (value > 0.98) {
            return false;
         } else {
            double value2 = 1.0 - value;
            if (angles.getMagnitude() / value2 > 0.5 * minimumJerkCurve3.getTargetDelta().getMagnitude()) {
               return false;
            } else {
               this.entries.add(new HumanizedRotationPlanner.TruncatedTurnCurve(minimumJerkCurve3, angles, value));
               this.currentThreshold = Math.max(minimumJerkCurve3.resolveJerkCurve(value + value2 * this.resolveRotationPlanner(0.55, 0.7)), this.threshold + 0.02);
               return true;
            }
         }
      }
   }

   private void computeMotorGoal(MotorGoal motorGoal2, Angles angles, double doubleVal) {
      double value = Math.exp(-1.5 * doubleVal);
      double value2 = Math.sqrt(1.0 - value * value);
      this.fallbackThreshold = this.fallbackThreshold * value + value2 * this.motorNoise.nextStandardNormal();
      this.effectiveThreshold = this.effectiveThreshold * value + value2 * this.motorNoise.nextStandardNormal();
      double value3 = RangesKt.coerceAtMost(
         (Math.PI * 2)
            * this.motorProfile.getFollowFrequency()
            * RangesKt.coerceIn(1.0 + 0.15 * this.fallbackThreshold, 0.6, 1.4)
            / RangesKt.coerceAtLeast(motorGoal2.getSpeed(), 0.05),
         200.0
      );
      RotationTolerance slack = motorGoal2.getSlack();
      if (slack != null) {
         this.handleMotorGoal(motorGoal2, slack, angles, value3, doubleVal);
      } else {
         if (!this.entries.isEmpty()) {
            this.updateRotationPlannerNow();
         }

         double value4 = RangesKt.coerceIn(0.96 + 0.04 * this.effectiveThreshold, 0.8, 1.05);
         double yaw = motorGoal2.getVelocity().getYaw();
         double value5 = this.resolveRotationPlannerNow(motorGoal2.getAim().getPitch());
         double value6 = this.resolveRotationPlannerNow(this.angleDelta.getPitch());
         Angles angles2 = new Angles(yaw * Math.min(value5, value6), motorGoal2.getVelocity().getPitch()).times(value4);
         int idx = RangesKt.coerceAtLeast((int)Math.ceil(doubleVal / 0.004), 1);
         double value7 = doubleVal / (double)idx;

         for (int i = 0; i < idx; i++) {
            Angles angles3 = this.resolveAngleDelta(this.angleDelta, angles, motorGoal2, true);
            Angles angles4 = angles3.times(value3 * value3).plus(angles2.minus(this.primaryAngleDelta).times(2.0 * value3));
            this.primaryAngleDelta = this.primaryAngleDelta.plus(angles4.times(value7));
            this.angleDelta = this.angleDelta.plus(this.primaryAngleDelta.times(value7));
         }
      }
   }

   private boolean isMotorGoal(MotorGoal motorGoal2, RotationTolerance rotationTolerance) {
      if (rotationTolerance == RotationTolerance.COMPANION.getUnbounded()) {
         this.currentActive = false;
         return false;
      } else {
         double value = this.secondaryAngleDelta.getYaw()
            * Math.cos(Math.toRadians(motorGoal2.getAim().getPitch()))
            / Math.max(rotationTolerance.getMaxBounds().getYaw() - rotationTolerance.getMinBounds().getYaw(), 0.1);
         double value2 = this.secondaryAngleDelta.getPitch() / Math.max(rotationTolerance.getMaxBounds().getPitch() - rotationTolerance.getMinBounds().getPitch(), 0.1);
         if (Math.hypot(value, value2) * (this.currentActive ? 0.42 : 0.3) > 1.0) {
            if (!this.currentActive) {
               this.initialThreshold = Double.NaN;
            }

            this.currentActive = true;
            this.targetThreshold = this.threshold;
         } else if (this.threshold - this.targetThreshold >= 0.35) {
            this.currentActive = false;
         }

         return this.currentActive;
      }
   }

   public final void handleMotorGoalAlt(MotorGoal motorGoal2, boolean flag) {
      boolean matched = motorGoal2 == null && this.motorGoal != null;
      this.motorGoal = motorGoal2;
      if (motorGoal2 == null) {
         this.cachedActive = false;
         if (matched) {
            this.updateRotationPlannerDirect();
         }
      } else if (flag) {
         Double value = this.shouldRotationPlanner() ? this.resolveMotorGoalNow(motorGoal2) : null;
         this.counter = 0;
         this.currentAngleDelta = Angles.COMPANION.getZero();
         this.secondaryThreshold = 1.0;
         this.cachedActive = false;
         this.activeThreshold = this.resolveRotationPlanner();
         this.activeAngleDelta = motorGoal2.isExact() ? Angles.COMPANION.getZero() : this.resolveAngleDeltaNowAlt(motorGoal2);
         double value2 = value != null ? value : RangesKt.coerceAtMost(this.motorNoise.nextLogNormal(0.02, 0.5), 0.08) * motorGoal2.getSpeed();
         this.currentThreshold = Math.max(this.threshold + value2, this.cachedThreshold);
      }
   }

   private List collectItems(Angles angles, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, boolean flag) {
      int idx = doubleVal4 <= 1.1 ? 1 : MathKt.roundToInt(1.0 + (doubleVal4 - 1.0) * 3.0 * this.resolveRotationPlanner(0.85, 1.15));
      if (idx == 1) {
         return CollectionsKt.listOf(
            new MinimumJerkCurve(angles, doubleVal, doubleVal2, this.resolveRotationPlanner(this.motorProfile.getSigmaMin(), this.motorProfile.getSigmaMax()), doubleVal3, true, flag)
         );
      } else {
         double value = doubleVal2 / ((double)(idx - 1) + 2.6);
         int index = 0;

         double[] doubleVals;
         for (doubleVals = new double[idx]; index < idx; index++) {
            doubleVals[index] = this.resolveRotationPlanner(0.6, 1.4);
         }

         double[] doubleVals2 = doubleVals;
         double value2 = ArraysKt.sum(doubleVals);
         Angles angles2 = null;
         angles2 = angles;
         ArrayList list = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            double value3 = doubleVals2[i] / value2;
            Angles angles3 = i == idx - 1 ? angles2 : angles.times(value3).rotateByRadians(this.motorNoise.nextGaussian(0.0, 0.04));
            angles2 = angles2.minus(angles3);
            list.add(
               new MinimumJerkCurve(angles3, doubleVal + (double)i * value, value * 2.6, this.resolveRotationPlanner(this.motorProfile.getSigmaMin(), this.motorProfile.getSigmaMax()), doubleVal3 * value3, true)
            );
         }

         return list;
      }
   }

   public static double resolveHumanizedRotationPlanner(HumanizedRotationPlanner humanizedRotationPlanner, double doubleVal, double doubleVal2, double doubleVal3, HandProfile handProfile, int idx, Object obj) {
      if ((idx & 8) != 0) {
         handProfile = humanizedRotationPlanner.motorProfile;
      }

      return humanizedRotationPlanner.resolveHandProfile(doubleVal, doubleVal2, doubleVal3, handProfile);
   }

   private boolean hasMotorGoalNow(MotorGoal motorGoal2) {
      RotationTolerance slack = motorGoal2.getSlack();
      return (slack != null) && (slack.isWithinTolerance(motorGoal2.getAim(), this.getAngleDeltaNow()));
   }

   private double resolveRotationPlanner(double doubleVal) {
      double value = RangesKt.coerceIn((doubleVal - 0.6) / 0.4, 0.0, 1.0);
      return value * value * (3.0 - 2.0 * value);
   }

   public final boolean isActive() {
      return this.active;
   }

   public static List collectItems(
      HumanizedRotationPlanner humanizedRotationPlanner, Angles angles, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, boolean flag, int idx, Object obj
   ) {
      if ((idx & 32) != 0) {
         flag = true;
      }

      return humanizedRotationPlanner.collectItems(angles, doubleVal, doubleVal2, doubleVal3, doubleVal4, flag);
   }

   private void handleMotorGoal(MotorGoal motorGoal2, RotationTolerance rotationTolerance, Angles angles, double doubleVal, double doubleVal2, double doubleVal3) {
      double value = RangesKt.coerceIn(0.96 + 0.08 * this.effectiveThreshold, 0.75, 1.1);
      Angles viewVelocity = motorGoal2.getViewVelocity();
      if (viewVelocity == null) {
         viewVelocity = motorGoal2.getVelocity();
      }

      Angles angles2 = viewVelocity;
      Angles angles3 = new Angles(
         (this.cachedAngleDelta.getYaw() + this.secondaryAngleDelta.getYaw() * value) * doubleVal, this.cachedAngleDelta.getPitch() + this.secondaryAngleDelta.getPitch() * value
      );
      Angles angles4 = new Angles(angles2.getYaw() * doubleVal, angles2.getPitch());
      double value2 = 2.0 / (doubleVal2 * 1.8);
      double value3 = 1.0;
      double value4 = Math.min(value2, value3);
      int idx = RangesKt.coerceAtLeast((int)Math.ceil(doubleVal3 / 0.004), 1);
      double value5 = doubleVal3 / (double)idx;

      for (int i = 0; i < idx; i++) {
         Angles angles5 = rotationTolerance.normalizedError(motorGoal2.getAim(), this.angleDelta);
         Angles angles6 = rotationTolerance.normalizedError(
            motorGoal2.getAim().plus(angles4.times(0.08)), this.angleDelta.plus(this.primaryAngleDelta.times(0.08))
         );
         double value6 = Math.max(angles5.getYaw(), angles6.getYaw());
         double value7 = Math.max(angles5.getPitch(), angles6.getPitch());
         Angles angles7 = this.resolveAngleDelta(this.angleDelta, angles, motorGoal2, true);
         Angles angles8 = new Angles(
            angles7.getYaw() * (value4 + (1.0 - value4) * this.resolveRotationPlannerDirect(value6)), angles7.getPitch() * (value4 + (1.0 - value4) * this.resolveRotationPlannerDirect(value7))
         );
         double value8 = this.resolveRotationPlanner(value6);
         double value9 = this.resolveRotationPlanner(value7);
         Angles angles9 = new Angles(
            angles3.getYaw() + (angles4.getYaw() - angles3.getYaw()) * value8,
            angles3.getPitch() + (angles4.getPitch() - angles3.getPitch()) * value9
         );
         Angles angles10 = angles8.times(doubleVal2 * doubleVal2).plus(angles9.minus(this.primaryAngleDelta).times(2.0 * doubleVal2));
         this.primaryAngleDelta = this.primaryAngleDelta.plus(angles10.times(value5));
         this.angleDelta = this.angleDelta.plus(this.primaryAngleDelta.times(value5));
      }
   }

   private Angles resolveAngleDelta(MotorGoal motorGoal2) {
      return motorGoal2.getAim().plus(this.activeAngleDelta.times(0.15));
   }

   private void handleMotorGoalSafe(MotorGoal motorGoal2) {
      if (!this.entries.isEmpty()) {
         this.updateRotationPlannerNow();
      }

      this.initialThreshold = Double.NaN;
      double value = this.resolveAngles(this.angleDelta, this.resolveAngleDelta(motorGoal2), motorGoal2);
      double value2 = Math.max(motorGoal2.getWidth(), 0.3);
      double value3 = this.motorProfile.getFittsA() + this.motorProfile.getFittsB() * this.resolveRotationPlannerSafe(value / value2 + 1.0);
      double value4 = 0.08 + value * 0.0023;
      double value5 = Math.max(Math.max(value3, value4) * this.motorNoise.nextLogNormal(1.0, 0.1) * motorGoal2.getSpeed(), 0.06 * Math.min(1.0, motorGoal2.getSpeed()));
      this.minimumJerkCurve = new MinimumJerkCurve(new Angles(1.0, 0.0), this.threshold, value5, this.resolveRotationPlanner(this.motorProfile.getSigmaMin(), this.motorProfile.getSigmaMax()), 0.0);
      this.pendingAngleDelta = this.angleDelta;
      this.defaultThreshold = value;
      this.targetAngleDelta = this.primaryAngleDelta;
   }

   private void computeRotationPlanner(double doubleVal) {
      if (!(doubleVal <= 0.0)) {
         double value = Math.exp(-12.0 * doubleVal);
         double value2 = Math.sqrt(1.0 - value * value);
         this.resolvedThreshold = this.resolvedThreshold * value + value2 * this.motorNoise.nextStandardNormal();
         this.trackedThreshold = this.trackedThreshold * value + value2 * this.motorNoise.nextStandardNormal();
         Angles angles = this.resolveAngleDelta(this.threshold, true).plus(this.primaryAngleDelta.times(0.5));
         double magnitude = angles.getMagnitude();
         if (!(magnitude < 0.05)) {
            Angles angles2 = angles.times(1.0 / magnitude);
            Angles angles3 = new Angles(-angles2.getPitch(), angles2.getYaw());
            Angles angles4 = angles2.times(this.resolvedThreshold * this.motorProfile.getMotorNoise())
               .plus(angles3.times(this.trackedThreshold * this.motorProfile.getLateralNoise()))
               .times(magnitude * doubleVal * this.activeThreshold);
            this.angleDelta = this.angleDelta.plus(angles4);
            if (this.minimumJerkCurve != null) {
               this.pendingAngleDelta = this.pendingAngleDelta.plus(angles4);
            }
         }
      }
   }

   private void handleMotorGoalNow(MotorGoal motorGoal2, double doubleVal) {
      Angles angleDeltaNow = this.getAngleDeltaNow();
      Angles angleDeltaSafe = this.getAngleDeltaSafe();
      this.handleMotorGoalSafe(motorGoal2, doubleVal);
      this.handleMotorGoal(motorGoal2, doubleVal);
      if (this.active && !(doubleVal <= 0.0) && this.entries.isEmpty()) {
         Angles angles = this.angleDelta.minus(angleDeltaNow).times(1.0 / doubleVal);
         Angles angles2 = angles.minus(angleDeltaSafe);
         double value = 35000.0 * doubleVal;
         if (angles2.getMagnitude() > value) {
            this.primaryAngleDelta = angleDeltaSafe.plus(angles2.times(value / angles2.getMagnitude()));
            this.angleDelta = angleDeltaNow.plus(this.primaryAngleDelta.times(doubleVal));
         }
      }
   }

   private double computeAngles(Angles angles) {
      double value = Math.atan2(angles.getPitch(), angles.getYaw());
      double value2 = Math.cos(value);
      double value3 = Math.abs(Math.sin(value));
      double value4 = this.motorProfile.getHandedness() * 0.8 * value2;
      double value5 = 0.5 + 0.8 * value3 - 0.15 * Math.abs(value2);
      double value6 = angles.getMagnitude() * this.motorProfile.getCurvature() * (value4 + this.motorNoise.nextGaussian(0.0, 0.6)) * value5 * this.activeThreshold;
      if (this.motorNoise.nextChance(0.3 * this.activeThreshold)) {
         value6 *= this.resolveRotationPlanner(2.0, 3.5);
      }

      double value7 = Math.min(angles.getMagnitude() * 0.08, 6.0);
      return RangesKt.coerceIn(value6, -value7, value7);
   }

   private void handleMotorGoal(MotorGoal motorGoal2, Angles angles, Angles angles2, Angles angles3) {
      double value = Angles.COMPANION.angularDistance(angles, angles2);
      boolean flag = this.counter > 0 && !motorGoal2.isExact() && value > 12.0;
      boolean matched = this.counter == 0 || flag;
      if (flag) {
         this.activeThreshold = this.resolveRotationPlanner();
      }

      boolean matched2 = motorGoal2.isExact() && (this.counter >= 4 || angles3.getMagnitude() < 3.0 * this.filteredThreshold);
      double value2 = RangesKt.coerceIn(motorGoal2.getWidth(), 3.5, 5.0);
      double value3 = matched2
         ? this.resolveRotationPlanner(0.08, 0.16)
         : (this.motorProfile.getFittsA() + this.motorProfile.getFittsB() * this.resolveRotationPlannerSafe(angles3.getMagnitude() / value2 + 1.0))
            * this.motorNoise.nextLogNormal(1.0, 0.12);
      if (!matched && !matched2) {
         value3 = RangesKt.coerceIn(value3, 0.15, 0.3);
      }

      value3 = Math.max(value3 * motorGoal2.getSpeed(), 0.06 * Math.min(1.0, motorGoal2.getSpeed()));
      boolean matched3 = matched && !matched2 && this.motorNoise.nextChance(this.motorProfile.getOvershootChance() * this.activeThreshold);
      boolean matched4 = matched3 || !matched2 && this.motorNoise.nextChance(this.motorProfile.getVisibleCorrection() * this.activeThreshold);
      double value4 = matched2
         ? 1.0
         : (
            matched3
               ? this.resolveRotationPlanner(1.01, this.motorProfile.getOvershootReach())
               : (matched4 && matched ? this.resolveRotationPlanner(0.85, 0.93) : (matched ? this.resolveRotationPlanner(0.93, 0.985) : this.resolveRotationPlanner(0.95, 1.01)))
         );
      double value5 = !matched2 && !matched4 ? this.motorNoise.nextStandardNormal() * this.motorProfile.getDirectionError() * this.activeThreshold * (matched ? 1.0 : 0.6) : 0.0;
      Angles angles4 = angles3.rotateByRadians(value5).times(value4);
      Angles angles5 = angles4.minus(angles3);
      double value6 = matched3 ? 0.6 : (matched4 ? RangesKt.coerceIn(angles3.getMagnitude() * 0.12, 3.0, 8.0) : 3.0);
      if (angles5.getMagnitude() > value6) {
         angles4 = angles3.plus(angles5.times(value6 / angles5.getMagnitude()));
      }

      double value7 = this.counter == 0 ? 0.0 : this.motorNoise.nextLogNormal(this.motorProfile.getCorrectionLatency(), 0.25) * Math.min(1.0, motorGoal2.getSpeed());
      double value8 = this.threshold + value7;
      double value9 = matched2 ? 0.0 : this.computeAngles(angles4) * (matched ? 1.0 : 0.3);
      CollectionsKt.addAll(this.entries, this.collectItems(angles4, value8, value3, value9, matched2 ? 1.0 : motorGoal2.getSpeed(), !matched2));
      this.currentAngleDelta = matched4 ? angles4.minus(angles3) : Angles.COMPANION.getZero();
      this.primaryThreshold = this.resolveRotationPlanner(0.75, 0.9);
      if (matched && !matched2) {
         this.handleAngles(angles4, value8, value3);
      }

      int idx = this.counter++;
      this.currentThreshold = Math.max(value8 + value3 * this.resolveRotationPlanner(0.35, 0.5), this.threshold + 0.02);
   }

   private double resolveRotationPlannerNow() {
      Iterator it = this.entries.iterator();
      Double value;
      if (!it.hasNext()) {
         value = null;
      } else {
         RotationCurve rotationCurve = (RotationCurve)it.next();
         double duration = rotationCurve.getDuration();

         while (it.hasNext()) {
            RotationCurve rotationCurve2 = (RotationCurve)it.next();
            double duration2 = rotationCurve2.getDuration();
            duration = Math.max(duration, duration2);
         }

         value = duration;
      }

      return value != null ? value : this.threshold;
   }

   private MinimumJerkCurve resolveMinimumJerkCurve() {
      Iterable entries2 = this.entries;
      Collection list = new ArrayList();

      for (Object item : entries2) {
         if (item instanceof MinimumJerkCurve) {
            list.add(item);
         }
      }

      entries2 = (List)list;
      list = new ArrayList();

      for (Object item2 : entries2) {
         MinimumJerkCurve minimumJerkCurve2 = (MinimumJerkCurve)item2;
         if (minimumJerkCurve2.isActive()) {
            list.add(item2);
         }
      }

      entries2 = (List)list;
      Iterator it = entries2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item3 = it.next();
         if (!it.hasNext()) {
            obj = item3;
         } else {
            MinimumJerkCurve minimumJerkCurve3 = (MinimumJerkCurve)item3;
            double threshold2 = minimumJerkCurve3.getThreshold();

            do {
               Object item4 = it.next();
               MinimumJerkCurve minimumJerkCurve4 = (MinimumJerkCurve)item4;
               double threshold3 = minimumJerkCurve4.getThreshold();
               if (Double.compare(threshold2, threshold3) < 0) {
                  item3 = item4;
                  threshold2 = threshold3;
               }
            } while (it.hasNext());

            obj = item3;
         }
      }

      return (MinimumJerkCurve)obj;
   }

   public final void setAngles(Angles angles) {
      this.angleDelta = this.angleDelta.plus(angles);
      this.pendingAngleDelta = this.pendingAngleDelta.plus(angles);
   }

   public final void handleAngles(Angles angles, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      if (!(angles.getMagnitude() <= 0.0)) {
         CollectionsKt.addAll(this.entries, collectItems(this, angles, this.threshold + doubleVal2, Math.max(doubleVal, 0.06) * doubleVal4, doubleVal3, doubleVal4, false, 32, null));
      }
   }

   public final void updateRotationPlannerDirect() {
      this.updateRotationPlannerActive();
      this.motorGoal = null;
      this.cachedActive = false;
      this.secondaryActive = false;
   }

   public final Angles getAngleDelta() {
      Angles angleDelta2 = this.angleDelta;

      for (RotationCurve rotationCurve : ((Iterable<RotationCurve>)(this.entries))) {
         angleDelta2 = angleDelta2.plus(rotationCurve.getTargetDelta());
      }

      return angleDelta2;
   }

   private boolean shouldRotationPlannerNow() {
      return this.entries.isEmpty() && this.primaryAngleDelta.getMagnitude() <= 3.0 && this.secondaryAngleDelta.getMagnitude() <= 3.0;
   }

   private Angles resolveAngleDeltaAlt(double doubleVal) {
      return new Angles(this.secondaryAngleDelta.getYaw() * doubleVal, this.secondaryAngleDelta.getPitch());
   }

   private void updateRotationPlannerFast() {
      this.active = false;
      this.primaryActive = false;
      this.minimumJerkCurve = null;
      double magnitude = this.primaryAngleDelta.getMagnitude();
      if (magnitude > 0.05) {
         this.entries.add(new HumanizedRotationPlanner.ExponentialTurnCurve(this.primaryAngleDelta, this.threshold, Math.min(0.06, magnitude / 5000.0)));
      }

      this.primaryAngleDelta = Angles.COMPANION.getZero();
      this.counter = Math.max(this.counter, 1);
      this.currentThreshold = this.threshold;
   }

   public final void setMotorProfile(HandProfile motorProfile2) {
      this.motorProfile = motorProfile2;
   }

   private double resolveRotationPlanner(double doubleVal, double doubleVal2) {
      return this.motorNoise.nextRange(doubleVal, doubleVal2);
   }

   private Angles resolveAngleDelta(MotorGoal motorGoal2, RotationTolerance rotationTolerance, Angles angles) {
      double value = Math.max(Math.cos(Math.toRadians(motorGoal2.getAim().getPitch())), 0.3);
      double value2 = angles.getYaw() * value;
      double pitch = angles.getPitch();
      double value3 = Math.hypot(value2, pitch);
      double value4 = value3 > 0.05 ? this.resolveRotationPlanner(0.2, 0.45) / value3 : 0.0;
      double value5 = RangesKt.coerceIn(value2 * value4 + this.motorNoise.nextGaussian(0.0, 0.12), -0.6, 0.6);
      double value6 = RangesKt.coerceIn(pitch * value4 + this.motorNoise.nextGaussian(0.0, 0.12), -0.6, 0.6);
      return new Angles(
         this.resolveRotationPlanner(value5, rotationTolerance.getMinBounds().getYaw(), rotationTolerance.getMaxBounds().getYaw()) / value,
         this.resolveRotationPlanner(value6, rotationTolerance.getMinBounds().getPitch(), rotationTolerance.getMaxBounds().getPitch())
      );
   }

   public HumanizedRotationPlanner(HandProfile handProfile, long longVal) {
      this(handProfile, new SplitMixRandom(longVal));
   }

   public HumanizedRotationPlanner(HandProfile motorProfile2, SplitMixRandom motorNoise2) {
      this.motorProfile = motorProfile2;
      this.motorNoise = motorNoise2;
      this.angleDelta = Angles.COMPANION.getZero();
      this.entries = new ArrayList();
      this.activeAngleDelta = Angles.COMPANION.getZero();
      this.activeThreshold = 1.0;
      this.currentAngleDelta = Angles.COMPANION.getZero();
      this.primaryThreshold = 0.8;
      this.secondaryThreshold = 1.0;
      this.primaryAngleDelta = Angles.COMPANION.getZero();
      this.secondaryAngleDelta = Angles.COMPANION.getZero();
      this.cachedAngleDelta = Angles.COMPANION.getZero();
      this.nextAngleDelta = Angles.COMPANION.getZero();
      this.initialThreshold = Double.NaN;
      this.pendingAngleDelta = Angles.COMPANION.getZero();
      this.targetAngleDelta = Angles.COMPANION.getZero();
      this.filteredThreshold = 0.15;
   }

   public HumanizedRotationPlanner(HandProfile handProfile, long longVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         longVal = System.nanoTime();
      }

      this(handProfile, longVal);
   }

   public final void setRotationPlanner(double doubleVal) {
      double value = RangesKt.coerceIn(doubleVal - this.threshold, 0.0, 0.1);
      this.threshold = Math.max(this.threshold, doubleVal);
      MotorGoal motorGoal2 = this.motorGoal;
      if (motorGoal2 != null) {
         this.handleMotorGoalDirect(motorGoal2);
      }

      if (motorGoal2 != null && !this.secondaryActive && !this.active && motorGoal2.getVelocity().getMagnitude() > 8.0 && this.threshold >= this.cachedThreshold) {
         this.handleMotorGoalNow(motorGoal2);
      }

      if (this.active && motorGoal2 != null) {
         this.handleMotorGoalNow(motorGoal2, value);
      }

      this.computeRotationPlanner(value);
      Iterator it = this.entries.iterator();

      while (it.hasNext()) {
         RotationCurve rotationCurve = (RotationCurve)it.next();
         if (rotationCurve.isFinished(this.threshold)) {
            this.angleDelta = this.angleDelta.plus(rotationCurve.getTargetDelta());
            it.remove();
         }
      }

      if (motorGoal2 != null && !this.active && !this.secondaryActive) {
         if (this.threshold >= this.currentThreshold) {
            this.handleMotorGoalFast(motorGoal2);
         }

         if (this.cachedActive && this.entries.isEmpty() && this.threshold >= this.updatedThreshold) {
            this.handleMotorGoal(motorGoal2);
         }
      }
   }

   public final boolean isCachedActive() {
      return this.cachedActive;
   }

   private void handleMotorGoalNow(MotorGoal motorGoal2, Angles angles, Angles angles2, Angles angles3) {
      this.handleMotorGoal(motorGoal2, angles, angles2, angles3);
      this.activeAngleDelta = this.activeAngleDelta.times(0.5);
   }

   public final Angles getAngleDeltaNow() {
      return this.resolveAngleDeltaNow(this.threshold);
   }

   private boolean computeMotorGoal(MotorGoal motorGoal2, Angles angles) {
      this.updateRotationPlanner();
      return Math.hypot(angles.getYaw() - motorGoal2.getAim().getYaw(), angles.getPitch() - motorGoal2.getAim().getPitch()) > this.resolveMotorGoal(motorGoal2);
   }

   public final void updateRotationPlannerCached() {
      if (!this.active && !this.hasRotationPlanner() && this.motorGoal != null) {
         this.updateRotationPlanner();
         this.cachedActive = false;
         this.currentThreshold = Math.min(this.currentThreshold, this.threshold);
      }
   }

   public final Angles getAngleDeltaSafe() {
      return resolveAngleDelta(this, this.threshold, false, 2, null).plus(this.primaryAngleDelta);
   }

   public final void setFilteredThreshold(double filteredThreshold2) {
      this.filteredThreshold = filteredThreshold2;
   }

   public final void setAnglesNow(Angles angles) {
      double magnitude = angles.getMagnitude();
      if (magnitude > 0.05) {
         this.entries.add(new HumanizedRotationPlanner.ExponentialTurnCurve(angles, this.threshold, Math.min(0.06, magnitude / 5000.0)));
      }
   }

   public static void handleHumanizedRotationPlanner(
      HumanizedRotationPlanner humanizedRotationPlanner, Angles angles, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         doubleVal2 = 0.0;
      }

      if ((idx & 8) != 0) {
         doubleVal3 = 0.0;
      }

      if ((idx & 16) != 0) {
         doubleVal4 = 1.0;
      }

      humanizedRotationPlanner.handleAngles(angles, doubleVal, doubleVal2, doubleVal3, doubleVal4);
   }

   public final Angles resolveAngleDeltaNow(double doubleVal) {
      Angles angleDelta2 = this.angleDelta;

      for (RotationCurve rotationCurve : ((Iterable<RotationCurve>)(this.entries))) {
         angleDelta2 = angleDelta2.plus(rotationCurve.sampleOffset(doubleVal));
      }

      return angleDelta2;
   }

   private double resolveMotorGoal(MotorGoal motorGoal2) {
      return Math.min(motorGoal2.getTolerance() * this.motorProfile.getAcceptFraction(), 4.0) * this.secondaryThreshold;
   }

   private Angles resolveAngleDeltaNowAlt(MotorGoal motorGoal2) {
      double value = motorGoal2.getWidth() / 4.133 * this.motorProfile.getEndpointSpread() * 0.6;
      double value2 = this.resolveMotorGoal(motorGoal2) * 0.5;
      return new Angles(
         RangesKt.coerceIn(this.motorNoise.nextGaussian(0.0, value), -value2, value2), RangesKt.coerceIn(this.motorNoise.nextGaussian(0.0, value), -value2, value2)
      );
   }

   private void handleMotorGoal(MotorGoal motorGoal2, RotationTolerance rotationTolerance, Angles angles, double doubleVal, double doubleVal2) {
      double pitch = this.getAngleDeltaNow().getPitch();
      double value = motorGoal2.getViewVelocity() != null
         ? this.resolveRotationPlannerNow(pitch)
         : Math.min(this.resolveRotationPlannerNow(motorGoal2.getAim().getPitch()), this.resolveRotationPlannerNow(pitch));
      if (!this.isMotorGoal(motorGoal2, rotationTolerance)) {
         this.handleMotorGoalAlt(motorGoal2, rotationTolerance, value, doubleVal2);
      } else {
         if (!this.entries.isEmpty()) {
            this.updateRotationPlannerNow();
         }

         this.handleMotorGoal(motorGoal2, rotationTolerance, angles, value, doubleVal, doubleVal2);
      }
   }

   private double resolveRotationPlannerNow(double doubleVal) {
      return RangesKt.coerceIn(Math.cos(Math.toRadians(doubleVal)) / ACTIVE_THRESHOLD, 0.0, 1.0);
   }

   private Angles resolveAngleDeltaAlt(MotorGoal motorGoal2, double doubleVal) {
      return motorGoal2.getAim().plus(this.resolveAngleDeltaAlt(doubleVal).times(Math.max(this.latestThreshold - this.threshold, 0.0))).plus(this.nextAngleDelta);
   }

   private double resolveRotationPlanner(double doubleVal, double doubleVal2, double doubleVal3) {
      return doubleVal * (doubleVal >= 0.0 ? doubleVal3 : -doubleVal2);
   }

   private void handleMotorGoalAlt(MotorGoal motorGoal2, RotationTolerance rotationTolerance, double doubleVal, double doubleVal2) {
      Angles angles = new Angles(this.cachedAngleDelta.getYaw() * doubleVal, this.cachedAngleDelta.getPitch());
      Angles angles2 = this.primaryAngleDelta.minus(angles);
      double value = 5000.0 * doubleVal2;
      this.primaryAngleDelta = angles.plus(
         angles2.getMagnitude() > value ? angles2.times(1.0 - value / angles2.getMagnitude()) : Angles.COMPANION.getZero()
      );
      this.angleDelta = this.angleDelta.plus(this.primaryAngleDelta.times(doubleVal2));
      if (!this.entries.isEmpty()) {
         if (this.threshold >= this.previousThreshold) {
            this.handleMotorGoalNow(motorGoal2, rotationTolerance, doubleVal);
         }
      } else {
         if (Double.isNaN(this.initialThreshold)) {
            Angles angles3 = rotationTolerance.normalizedError(motorGoal2.getAim(), this.angleDelta);
            Angles angles4 = rotationTolerance.normalizedError(
               motorGoal2.getAim().plus(motorGoal2.getVelocity().times(0.12)), this.angleDelta.plus(this.primaryAngleDelta.times(0.12))
            );
            if (Math.max(Math.max(angles3.getYaw(), angles3.getPitch()), Math.max(angles4.getYaw(), angles4.getPitch())) <= 0.8) {
               return;
            }

            this.initialThreshold = this.threshold + this.motorNoise.nextLogNormal(this.motorProfile.getCorrectionLatency(), 0.25) * Math.min(1.0, motorGoal2.getSpeed());
         }

         if (!(this.threshold < this.initialThreshold)) {
            this.initialThreshold = Double.NaN;
            this.handleMotorGoal(motorGoal2, rotationTolerance, doubleVal);
         }
      }
   }

   private Angles resolveAngleDelta(Angles angles, Angles angles2, MotorGoal motorGoal2, boolean flag) {
      Angles angles3 = angles2.minus(angles);
      if (motorGoal2.isExact()) {
         return angles3;
      } else {
         double pitch = angles3.getPitch();
         if (angles.getPitch() * angles2.getPitch() > 0.0 && Math.abs(angles.getPitch()) > 45.0) {
            double value = RangesKt.coerceIn((Math.abs(angles3.getYaw()) - 60.0) / 60.0, 0.0, 1.0);
            pitch += (Math.signum(angles.getPitch()) * 90.0 - angles.getPitch() - angles3.getPitch()) * value;
         }

         return !flag
            ? new Angles(angles3.getYaw(), pitch)
            : new Angles(
               angles3.getYaw() * RangesKt.coerceAtLeast(Math.min(this.resolveRotationPlannerNow(angles.getPitch()), this.resolveRotationPlannerNow(angles2.getPitch())), 0.15), pitch
            );
      }
   }

   private void handleMotorGoalSafe(MotorGoal motorGoal2, double doubleVal) {
      if (!(doubleVal <= 0.0)) {
         Angles ownVelocity = motorGoal2.getOwnVelocity();
         this.cachedAngleDelta = this.cachedAngleDelta.plus(ownVelocity.minus(this.cachedAngleDelta).times(1.0 - Math.exp(-doubleVal / 0.02)));
         Angles secondaryAngleDelta2 = this.secondaryAngleDelta;
         Angles viewVelocity = motorGoal2.getViewVelocity();
         if (viewVelocity == null) {
            viewVelocity = motorGoal2.getVelocity();
         }

         this.secondaryAngleDelta = secondaryAngleDelta2.plus(viewVelocity.minus(ownVelocity).minus(this.secondaryAngleDelta).times(1.0 - Math.exp(-doubleVal / 0.1)));
      }
   }

   private void updateRotationPlannerActive() {
      Angles angleDeltaSafe = this.getAngleDeltaSafe();
      this.angleDelta = this.getAngleDeltaNow();
      this.entries.clear();
      this.active = false;
      this.primaryActive = false;
      this.minimumJerkCurve = null;
      this.primaryAngleDelta = Angles.COMPANION.getZero();
      this.currentAngleDelta = Angles.COMPANION.getZero();
      double magnitude = angleDeltaSafe.getMagnitude();
      if (magnitude > 0.05) {
         this.entries.add(new HumanizedRotationPlanner.ExponentialTurnCurve(angleDeltaSafe, this.threshold, Math.min(0.06, magnitude / 5000.0)));
      }
   }

   private void handleMotorGoalDirect(MotorGoal motorGoal2) {
      if (motorGoal2.isPassing() != this.secondaryActive) {
         this.secondaryActive = motorGoal2.isPassing();
         this.cachedActive = false;
         if (this.secondaryActive) {
            this.updateRotationPlannerActive();
         } else {
            this.cachedThreshold = Math.max(this.cachedThreshold, this.threshold + RangesKt.coerceAtMost(this.motorNoise.nextLogNormal(0.02, 0.5), 0.08) * motorGoal2.getSpeed());
            this.currentThreshold = this.cachedThreshold;
         }
      }
   }

   private void handleAngles(Angles angles, double doubleVal, double doubleVal2) {
      double magnitude = angles.getMagnitude();
      double value = RangesKt.coerceIn((magnitude - 20.0) / 60.0, 0.0, 1.0);
      double value2 = 0.6 * value * this.activeThreshold * RangesKt.coerceIn(this.motorProfile.getTwitchChance() / CURRENT_THRESHOLD, 0.5, 2.0);
      if (this.motorNoise.nextChance(value2)) {
         double value3 = Math.min(magnitude * this.resolveRotationPlanner(0.01, 0.03), 2.5);
         Angles angles2 = new Angles(-angles.getPitch(), angles.getYaw()).times(this.motorNoise.nextSign() / magnitude);
         Angles angles3 = angles.times(this.motorNoise.nextGaussian(0.0, 0.2) / magnitude);
         this.entries
            .add(
               new MinimumJerkCurve(angles2.plus(angles3).times(value3), doubleVal + doubleVal2 * this.resolveRotationPlanner(0.1, 0.35), doubleVal2 * this.resolveRotationPlanner(0.2, 0.35), 0.1, 0.0)
            );
      }
   }

   private double resolveRotationPlannerSafe(double doubleVal) {
      return Math.log(doubleVal) / THRESHOLD;
   }

   private void handleMotorGoalExtra(MotorGoal motorGoal2, Angles angles) {
      this.updateRotationPlannerFast();
      Angles angles2 = angles.minus(this.getAngleDelta());
      double magnitude = angles2.getMagnitude();
      if (!(magnitude <= 0.5)) {
         double value = Math.min(0.22 + 0.03 * magnitude, 0.7) * this.resolveRotationPlanner(0.85, 1.2) * motorGoal2.getSpeed();
         CollectionsKt.addAll(
            this.entries, collectItems(this, angles2, this.threshold, value, this.computeAngles(angles2), 1.6 * this.resolveRotationPlanner(0.9, 1.1), false, 32, null)
         );
      }
   }

   public static Angles resolveAngleDelta(
      HumanizedRotationPlanner humanizedRotationPlanner, Angles angles, Angles angles2, MotorGoal motorGoal2, boolean flag, int idx, Object obj
   ) {
      if ((idx & 8) != 0) {
         flag = false;
      }

      return humanizedRotationPlanner.resolveAngleDelta(angles, angles2, motorGoal2, flag);
   }

   private double resolveRotationPlannerDirect(double doubleVal) {
      return doubleVal <= 0.6 ? 0.0 : (doubleVal - 0.6) / doubleVal;
   }

   public static Angles resolveAngleDelta(HumanizedRotationPlanner humanizedRotationPlanner, double doubleVal, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      return humanizedRotationPlanner.resolveAngleDelta(doubleVal, flag);
   }

   private void handleMotorGoalFast(MotorGoal motorGoal2) {
      if (this.threshold < this.cachedThreshold) {
         this.currentThreshold = this.cachedThreshold;
      } else {
         Angles aim = motorGoal2.getAim();
         Angles angleDelta2 = this.getAngleDelta();
         Angles angles = aim.minus(angleDelta2);
         boolean flag = motorGoal2.isExact()
            ? Math.abs(angles.getYaw()) <= motorGoal2.getTolerance() && Math.abs(angles.getPitch()) <= motorGoal2.getTolerance()
            : Angles.COMPANION.angularDistance(angleDelta2, aim) <= this.resolveMotorGoal(motorGoal2)
               && ((this.handlerCallback != null ? (Boolean)this.handlerCallback.invoke(angleDelta2) : true) || !this.computeMotorGoal(motorGoal2, angleDelta2));
         if (flag) {
            if (!this.cachedActive) {
               this.updatedThreshold = this.threshold + this.motorNoise.nextExponential(Math.max(this.motorProfile.getHoldRate(), 0.001));
            }

            this.cachedActive = this.entries.isEmpty();
            this.currentAngleDelta = Angles.COMPANION.getZero();
            this.currentThreshold = this.cachedActive
               ? this.threshold + this.resolveRotationPlanner(0.04, 0.09)
               : Math.min(this.threshold + this.resolveRotationPlanner(0.03, 0.06), this.resolveRotationPlannerNow());
         } else {
            this.cachedActive = false;
            Angles angles2 = aim.plus(this.activeAngleDelta);
            Angles angles3 = angles2.minus(angleDelta2);
            Angles currentAngleDelta2 = this.currentAngleDelta;
            if (Objects.equals(currentAngleDelta2, Angles.COMPANION.getZero())) {
               if (!this.isAngles(angles3)) {
                  this.handleMotorGoalNow(motorGoal2, angleDelta2, angles2, angles3);
               }
            } else {
               MinimumJerkCurve minimumJerkCurve2 = this.resolveMinimumJerkCurve();
               if (minimumJerkCurve2 != null && minimumJerkCurve2.evaluateProgress(this.threshold) < this.primaryThreshold) {
                  this.isAngles(angles3.plus(currentAngleDelta2));
                  this.currentThreshold = Math.min(Math.max(this.currentThreshold, this.threshold + 0.02), minimumJerkCurve2.resolveJerkCurve(this.primaryThreshold));
               } else {
                  this.currentAngleDelta = Angles.COMPANION.getZero();
                  this.isAngles(angles3.plus(currentAngleDelta2));
                  Angles angleDelta3 = this.getAngleDelta();
                  this.handleMotorGoalNow(motorGoal2, angleDelta3, angles2, angles2.minus(angleDelta3));
               }
            }
         }
      }
   }

   private double resolveMotorGoalNow(MotorGoal motorGoal2) {
      Angles angleDeltaSafe = this.getAngleDeltaSafe();
      double magnitude = this.getAngleDelta().minus(this.getAngleDeltaNow()).getMagnitude();
      this.angleDelta = this.getAngleDeltaNow();
      this.entries.clear();
      this.active = false;
      this.primaryActive = false;
      this.minimumJerkCurve = null;
      this.primaryAngleDelta = Angles.COMPANION.getZero();
      double magnitude2 = angleDeltaSafe.getMagnitude();
      if (magnitude2 <= 0.05) {
         return 0.0;
      } else {
         double value = RangesKt.coerceIn(magnitude / magnitude2, 0.012, 0.05);
         this.entries.add(new HumanizedRotationPlanner.ExponentialTurnCurve(angleDeltaSafe, this.threshold, value));
         Angles angles = motorGoal2.getAim().minus(this.getAngleDelta());
         if (angles.getMagnitude() <= 0.0) {
            return value;
         } else {
            double value2 = (angleDeltaSafe.getYaw() * angles.getYaw() + angleDeltaSafe.getPitch() * angles.getPitch()) / (magnitude2 * angles.getMagnitude());
            return value * (0.6 - 0.4 * value2) * this.resolveRotationPlanner(0.8, 1.2);
         }
      }
   }


   public final static class ExponentialTurnCurve implements RotationCurve {
      public final double threshold;
      public final double activeThreshold;
      public final Angles angleDelta;
      public final double currentThreshold;
      public static final double SCALE_FACTOR = 1.0 - Math.exp(-4.0);

      public ExponentialTurnCurve(Angles angles, double threshold2, double activeThreshold2) {
         this.threshold = threshold2;
         this.activeThreshold = activeThreshold2;
         this.angleDelta = angles.times(this.activeThreshold * SCALE_FACTOR);
         this.currentThreshold = this.threshold + 4.0 * this.activeThreshold;
      }

      @Override
      public Angles getTargetDelta() {
         return this.angleDelta;
      }

      @Override
      public double getDuration() {
         return this.currentThreshold;
      }

      @Override
      public double evaluateProgress(double doubleVal) {
         if (doubleVal <= this.threshold) {
            return 0.0;
         } else {
            return doubleVal >= this.getDuration() ? 1.0 : (1.0 - Math.exp(-(doubleVal - this.threshold) / this.activeThreshold)) / SCALE_FACTOR;
         }
      }

      @Override
      public double evaluateVelocity(double doubleVal) {
         return !(doubleVal < this.threshold) && !(doubleVal >= this.getDuration()) ? Math.exp(-(doubleVal - this.threshold) / this.activeThreshold) / (this.activeThreshold * SCALE_FACTOR) : 0.0;
      }





   }

   public final static class TruncatedTurnCurve implements RotationCurve {
      public final MinimumJerkCurve minimumJerkCurve;
      public final Angles angleDelta;
      public final double threshold;
      public final double activeThreshold;

      public TruncatedTurnCurve(MinimumJerkCurve minimumJerkCurve2, Angles angleDelta2, double threshold2) {
         this.minimumJerkCurve = minimumJerkCurve2;
         this.angleDelta = angleDelta2;
         this.threshold = threshold2;
         this.activeThreshold = this.minimumJerkCurve.getDuration();
      }

      @Override
      public Angles getTargetDelta() {
         return this.angleDelta;
      }

      @Override
      public double getDuration() {
         return this.activeThreshold;
      }

      @Override
      public double evaluateProgress(double doubleVal) {
         return RangesKt.coerceIn((this.minimumJerkCurve.evaluateProgress(doubleVal) - this.threshold) / (1.0 - this.threshold), 0.0, 1.0);
      }

      @Override
      public double evaluateVelocity(double doubleVal) {
         return this.minimumJerkCurve.evaluateProgress(doubleVal) <= this.threshold ? 0.0 : this.minimumJerkCurve.evaluateVelocity(doubleVal) / (1.0 - this.threshold);
      }

      @Override
      public boolean isComplete() {
         return this.minimumJerkCurve.isComplete();
      }



   }

   public HumanizedRotationPlanner(HandProfile handProfile) {
      this(handProfile, 0L, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

    public static final class MinimumJerkCurve implements RotationCurve {
       public static final MinimumJerkCurve.Companion COMPANION = new MinimumJerkCurve.Companion(null);
       public final Angles angleDelta;
       public final double threshold;
       public final double activeThreshold;
       public final double currentThreshold;
       public final double primaryThreshold;
       public final boolean active;
       public final boolean currentActive;
       public final double secondaryThreshold;
       public final double cachedThreshold;
       public final double nextThreshold;
       public final double pendingThreshold;
       public final Angles activeAngleDelta;

       public MinimumJerkCurve(Angles angleDelta2, double threshold2, double activeThreshold2, double currentThreshold2, double primaryThreshold2, boolean active2, boolean currentActive2) {
          this.angleDelta = angleDelta2;
          this.threshold = threshold2;
          this.activeThreshold = activeThreshold2;
          this.currentThreshold = currentThreshold2;
          this.primaryThreshold = primaryThreshold2;
          this.active = active2;
          this.currentActive = currentActive2;
          this.secondaryThreshold = this.threshold + this.activeThreshold;
          this.cachedThreshold = this.activeThreshold / (2.0 * Math.sinh(2.5758293035489 * this.currentThreshold));
          this.nextThreshold = this.threshold - this.cachedThreshold * Math.exp(-2.5758293035489 * this.currentThreshold);
          this.pendingThreshold = Math.log(this.cachedThreshold);
          double magnitude = this.getTargetDelta().getMagnitude();
          this.activeAngleDelta = magnitude > 0.0
             ? new Angles(-this.getTargetDelta().getPitch() / magnitude, this.getTargetDelta().getYaw() / magnitude)
             : Angles.COMPANION.getZero();
       }

       public MinimumJerkCurve(
          Angles angles, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker
       ) {
          if ((idx & 32) != 0) {
             flag = false;
          }

          if ((idx & 64) != 0) {
             flag2 = true;
          }

          this(angles, doubleVal, doubleVal2, doubleVal3, doubleVal4, flag, flag2);
       }

       @Override
       public Angles getTargetDelta() {
          return this.angleDelta;
       }

       public final double getThreshold() {
          return this.threshold;
       }

       public final boolean isActive() {
          return this.active;
       }

       @Override
       public boolean isComplete() {
          return this.currentActive;
       }

       @Override
       public double getDuration() {
          return this.secondaryThreshold;
       }

       @Override
       public double evaluateProgress(double doubleVal) {
          if (doubleVal <= this.threshold) {
             return 0.0;
          } else if (doubleVal >= this.getDuration()) {
             return 1.0;
          } else {
             double value = (Math.log(doubleVal - this.nextThreshold) - this.pendingThreshold) / this.currentThreshold;
             return RangesKt.coerceIn((COMPANION.resolveCompanionNow(value) - 0.005) / 0.99, 0.0, 1.0);
          }
       }

       @Override
       public double evaluateVelocity(double doubleVal) {
          if (!(doubleVal <= this.threshold) && !(doubleVal >= this.getDuration())) {
             double value = doubleVal - this.nextThreshold;
             double value2 = (Math.log(value) - this.pendingThreshold) / this.currentThreshold;
             return Math.exp(-0.5 * value2 * value2) / (Math.sqrt(Math.PI * 2) * this.currentThreshold * value) / 0.99;
          } else {
             return 0.0;
          }
       }

       @Override
       public Angles sampleOffset(double doubleVal) {
          double value = this.evaluateProgress(doubleVal);
          return value >= 1.0
             ? this.getTargetDelta()
             : this.getTargetDelta().times(value).plus(this.activeAngleDelta.times(this.primaryThreshold * COMPANION.resolveCompanion(value)));
       }

       public final double resolveJerkCurve(double doubleVal) {
          if (doubleVal <= 0.0) {
             return this.threshold;
          } else if (doubleVal >= 1.0) {
             return this.getDuration();
          } else {
             double value = 0.0;
             value = this.threshold;
             double value2 = 0.0;
             value2 = this.getDuration();
             byte sizeDp = 40;

             for (int i = 0; i < sizeDp; i++) {
                double value3 = (value + value2) * 0.5;
                if (this.evaluateProgress(value3) < doubleVal) {
                   value = value3;
                } else {
                   value2 = value3;
                }
             }

             return value2;
          }
       }



       public static final class Companion {
          public Companion() {
          }

          public final double resolveCompanion(double doubleVal) {
             if (!(doubleVal <= 0.0) && !(doubleVal >= 1.0)) {
                double value = 1.0 - doubleVal;
                return doubleVal * doubleVal * value * value * value / 0.03456;
             } else {
                return 0.0;
             }
          }

          public final double resolveCompanionNow(double doubleVal) {
             return 0.5 * (1.0 + this.resolveCompanionSafe(doubleVal / Math.sqrt(2.0)));
          }

          public final double resolveCompanionSafe(double doubleVal) {
             double value = 1.0 / (1.0 + 0.3275911 * Math.abs(doubleVal));
             double value2 = value * (0.254829592 + value * (-0.284496736 + value * (1.421413741 + value * (-1.453152027 + value * 1.061405429))));
             double value3 = 1.0 - value2 * Math.exp(-doubleVal * doubleVal);
             return doubleVal >= 0.0 ? value3 : -value3;
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }

       public MinimumJerkCurve(Angles angles, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
          this(angles, doubleVal, doubleVal2, doubleVal3, doubleVal4, false, false, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }

       public MinimumJerkCurve(Angles angles, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, boolean flag) {
          this(angles, doubleVal, doubleVal2, doubleVal3, doubleVal4, flag, false, 64, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }
    }
}
