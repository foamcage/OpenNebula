package zip.nebula.client.util.pathfinding.physics;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
public final class MovementInputDriver {
   public static final MovementInputDriver.Companion COMPANION = new MovementInputDriver.Companion(null);
   public long timestamp;
   public int count;
   public float factor;
   public float primaryFactor;
   public float secondaryFactor;
   public float alternateFactor;
   public boolean enabled;
   public long primaryTimestamp;
   public boolean primaryEnabled;
   public float fallbackFactor;
   public float extendedFactor;
   public float internalFactor;
   public float directFactor;
   public float cachedFactor;
   public float resolvedFactor;
   public float checkedFactor;
   public MovementInputDriver.Intent nestedState;
   public MovementInputDriver.Intent primaryNestedState;
   public float filteredFactor;
   public MovementInputDriver.TickRotation secondaryNestedState;
   public static final int COUNT = 8;
   public static final MovementInputDriver.Style[] stateValueArray;

   public final MovementInputDriver.TickRotation computeTarget(MovementInputDriver.Intent intent, float floatVal) {
      if (!(Math.abs(intent.getYaw()) <= Float.MAX_VALUE)
         || !(Math.abs(intent.getPitch()) <= Float.MAX_VALUE)
         || !(Math.abs(intent.getYawTolerance()) <= Float.MAX_VALUE)
         || !(Math.abs(intent.getPitchTolerance()) <= Float.MAX_VALUE)
         || !(Math.abs(intent.getUrgency()) <= Float.MAX_VALUE)
         || !(Math.abs(floatVal) <= Float.MAX_VALUE)
         || !(Math.abs(intent.getDeadlineTicks()) <= Float.MAX_VALUE) && intent.getDeadlineTicks() != Float.POSITIVE_INFINITY) {
         String str = "Failed requirement.";
         throw new IllegalArgumentException(str.toString());
      } else {
         this.checkedFactor = RangesKt.coerceIn(floatVal, 0.1F, 5.0F);
         boolean flag = intent.getManeuver() != this.primaryTimestamp;
         boolean matched = intent.getContext() == MovementInputDriver.Mode.TRAVEL
            || intent.getContext() == MovementInputDriver.Mode.TURN
            || intent.getContext() == MovementInputDriver.Mode.AIRBORNE;
         if (!matched) {
            this.primaryEnabled = false;
         } else if (!this.enabled || flag) {
            boolean matched2 = this.primaryEnabled
               && Math.abs(Mth.wrapDegrees(intent.getYaw() - this.factor)) <= this.nestedState.getYawTolerance() + RangesKt.coerceAtLeast(intent.getYawTolerance(), 0.0F);
            this.primaryEnabled = matched2 || Math.abs(Mth.wrapDegrees(intent.getYaw() - this.fallbackFactor)) > 90.0F;
         }

         this.processTarget(intent, flag);
         this.nestedState = MovementInputDriver.Intent.copyWithDefaults(
            intent,
            this.factor,
            RangesKt.coerceIn(this.primaryFactor, -90.0F, 90.0F),
            RangesKt.coerceAtLeast(intent.getYawTolerance(), 0.0F),
            RangesKt.coerceAtLeast(intent.getPitchTolerance(), 0.0F),
            RangesKt.coerceIn(intent.getUrgency(), 0.5F, 2.0F),
            null,
            RangesKt.coerceAtLeast(intent.getDeadlineTicks(), 1.0F),
            0L,
            false,
            416,
            null
         );
         this.primaryNestedState = this.nestedState;
         MovementInputDriver.Limits limits = this.resolveTarget(intent);
         float amount = flag ? Math.min(0.45F, limits.getLead()) : limits.getLead();
         float amount2 = this.factor + this.secondaryFactor * amount;
         float amount3 = this.primaryFactor + this.alternateFactor * amount;
         float amount4 = Mth.wrapDegrees(amount2 - this.fallbackFactor);
         float amount5 = amount3 - this.extendedFactor;
         boolean matched3 = Math.abs(amount4) <= this.nestedState.getYawTolerance() && Math.abs(amount5) <= this.nestedState.getPitchTolerance();
         boolean matched4 = Math.hypot((double)this.internalFactor, (double)this.directFactor) < 0.5;
         if (!matched3
            || !matched4
            || !(Math.abs(this.secondaryFactor) < 0.5F)
            || !(Math.abs(this.alternateFactor) < 0.5F)
            || !matched
            || !intent.isSteering()
            || !(Math.abs(amount4) > 0.05F) && !(Math.abs(amount5) > 0.05F)) {
            if (matched3 && matched4 && Math.abs(this.secondaryFactor) < 0.5F && Math.abs(this.alternateFactor) < 0.5F) {
               this.internalFactor = 0.0F;
               this.directFactor = 0.0F;
               this.cachedFactor = 0.0F;
               this.resolvedFactor = 0.0F;
               this.filteredFactor = 0.0F;
               this.secondaryNestedState = intent.getContext() == MovementInputDriver.Mode.EXPLICIT
                  ? new MovementInputDriver.TickRotation(this.fallbackFactor, this.extendedFactor, this.factor, this.primaryFactor, false, true)
                  : MovementInputDriver.TickRotation.COMPANION.createFactor(this.fallbackFactor, this.extendedFactor);
               if (this.isState()) {
                  this.primaryEnabled = false;
               }

               return this.secondaryNestedState;
            } else {
               float amount6 = limits.getTime() * (intent.isSteering() && matched3 ? 1.35F : 1.0F);
               float amount7 = amount4 / amount6 + this.secondaryFactor * (flag ? 0.05F : 0.45F);
               float amount8 = amount5 / amount6 + this.alternateFactor * (flag ? 0.05F : 0.45F);
               if (intent.isSteering() && matched3) {
                  amount7 *= this.resolveTarget().getSteeringGain();
                  amount8 *= this.resolveTarget().getSteeringGain();
               }

               if (Math.abs(amount4) <= this.nestedState.getYawTolerance() && this.internalFactor * amount4 < 0.0F) {
                  amount7 = 0.0F;
               }

               if (Math.abs(amount5) <= this.nestedState.getPitchTolerance() && this.directFactor * amount5 < 0.0F) {
                  amount8 = 0.0F;
               }

               float amount9 = RangesKt.coerceAtMost((float)Math.sqrt((double)(limits.getAcceleration() * Math.abs(amount4))), limits.getSpeed());
               float amount10 = RangesKt.coerceAtMost((float)Math.sqrt((double)(limits.getAcceleration() * Math.abs(amount5))), limits.getSpeed());
               boolean matched5 = this.resolveFactor(amount4) == this.resolveFactor(this.internalFactor) && Math.abs(this.internalFactor) > amount9;
               boolean matched6 = this.resolveFactor(amount5) == this.resolveFactor(this.directFactor) && Math.abs(this.directFactor) > amount10;
               if (matched5) {
                  amount7 = RangesKt.coerceIn(amount7, -amount9, amount9);
               }

               if (matched6) {
                  amount8 = RangesKt.coerceIn(amount8, -amount10, amount10);
               }

               Pair pair = this.computePair(amount7, amount8, limits.getSpeed());
               Pair pair2 = this.computePair(
                  ((Number)pair.getFirst()).floatValue() - this.internalFactor, ((Number)pair.getSecond()).floatValue() - this.directFactor, limits.getAcceleration()
               );
               Pair pair3 = TuplesKt.to(
                  this.computeFactor(
                     this.internalFactor,
                     this.computeFactorPrimary(this.cachedFactor, ((Number)pair2.getFirst()).floatValue(), matched5 ? limits.getAcceleration() : limits.getJerk()),
                     ((Number)pair.getFirst()).floatValue()
                  ),
                  this.computeFactor(
                     this.directFactor,
                     this.computeFactorPrimary(this.resolvedFactor, ((Number)pair2.getSecond()).floatValue(), matched6 ? limits.getAcceleration() : limits.getJerk()),
                     ((Number)pair.getSecond()).floatValue()
                  )
               );
               float amount11 = matched ? Math.max(limits.getSpeed(), (float)Math.hypot((double)this.internalFactor, (double)this.directFactor)) : limits.getSpeed();
               Pair pair4 = this.computePair(
                  this.internalFactor + ((Number)pair3.getFirst()).floatValue(), this.directFactor + ((Number)pair3.getSecond()).floatValue(), amount11
               );
               pair4 = TuplesKt.to(pair4.getFirst(), RangesKt.coerceIn(((Number)pair4.getSecond()).floatValue(), -16.0F, 16.0F));
               pair4 = this.resolvePairAlt(pair4, Mth.wrapDegrees(this.factor - this.fallbackFactor), this.primaryFactor - this.extendedFactor, limits);
               Pair pair5 = TuplesKt.to(((Number)pair4.getFirst()).floatValue() - this.internalFactor, ((Number)pair4.getSecond()).floatValue() - this.directFactor);
               float amount12 = this.fallbackFactor + this.internalFactor + ((Number)pair5.getFirst()).floatValue() * 0.5F;
               float amount13 = this.extendedFactor + this.directFactor + ((Number)pair5.getSecond()).floatValue() * 0.5F;
               float amount14 = RangesKt.coerceIn(amount13, -90.0F, 90.0F);
               if (amount14 != amount13) {
                  pair4 = TuplesKt.to(pair4.getFirst(), 0.0F);
                  pair5 = TuplesKt.to(((Number)pair4.getFirst()).floatValue() - this.internalFactor, -this.directFactor);
               }

               this.filteredFactor = Math.max(
                  Math.abs(amount4) / Math.max(Math.abs(((Number)pair.getFirst()).floatValue()), 1.0F),
                  Math.abs(amount5) / Math.max(Math.abs(((Number)pair.getSecond()).floatValue()), 1.0F)
               );
               this.secondaryNestedState = new MovementInputDriver.TickRotation(this.fallbackFactor, this.extendedFactor, this.factor, this.primaryFactor, true, intent.getContext() == MovementInputDriver.Mode.EXPLICIT, TuplesKt.to(this.internalFactor, this.directFactor), TuplesKt.to(pair4.getFirst(), pair4.getSecond()))
                  .resolveFactor(this.nestedState.getYawTolerance(), this.nestedState.getPitchTolerance());
               this.fallbackFactor = this.secondaryNestedState.getFactor();
               this.extendedFactor = this.secondaryNestedState.getFactorPrimary();
               this.internalFactor = ((Number)pair4.getFirst()).floatValue();
               this.directFactor = ((Number)pair4.getSecond()).floatValue();
               this.cachedFactor = ((Number)pair5.getFirst()).floatValue();
               this.resolvedFactor = ((Number)pair5.getSecond()).floatValue();
               if (this.isState()) {
                  this.primaryEnabled = false;
               }

               return this.secondaryNestedState;
            }
         } else {
            Pair pair6 = TuplesKt.to(RangesKt.coerceIn(amount4 / 6.0F, -0.4F, 0.4F), RangesKt.coerceIn(amount5 / 6.0F, -0.4F, 0.4F));
            this.secondaryNestedState = MovementInputDriver.TickRotation.copyWithDefaults(
               new MovementInputDriver.TickRotation(this.fallbackFactor, this.extendedFactor, this.factor, this.primaryFactor, true, false, TuplesKt.to(this.internalFactor, this.directFactor), pair6),
               0.0F,
               0.0F,
               3,
               null
            );
            this.cachedFactor = ((Number)pair6.getFirst()).floatValue() - this.internalFactor;
            this.resolvedFactor = ((Number)pair6.getSecond()).floatValue() - this.directFactor;
            this.fallbackFactor = this.secondaryNestedState.getFactor();
            this.extendedFactor = this.secondaryNestedState.getFactorPrimary();
            this.internalFactor = ((Number)pair6.getFirst()).floatValue();
            this.directFactor = !(this.extendedFactor <= -90.0F) && !(this.extendedFactor >= 90.0F) ? ((Number)pair6.getSecond()).floatValue() : 0.0F;
            this.filteredFactor = 0.0F;
            if (this.isState()) {
               this.primaryEnabled = false;
            }

            return this.secondaryNestedState;
         }
      }
   }

   public final boolean isMovementDriver(MovementInputDriver movementInputDriver) {
      return this.fallbackFactor == movementInputDriver.fallbackFactor
         && this.extendedFactor == movementInputDriver.extendedFactor
         && this.internalFactor == movementInputDriver.internalFactor
         && this.directFactor == movementInputDriver.directFactor
         && this.cachedFactor == movementInputDriver.cachedFactor
         && this.resolvedFactor == movementInputDriver.resolvedFactor
         && this.factor == movementInputDriver.factor
         && this.primaryFactor == movementInputDriver.primaryFactor
         && this.secondaryFactor == movementInputDriver.secondaryFactor
         && this.alternateFactor == movementInputDriver.alternateFactor
         && this.enabled == movementInputDriver.enabled
         && this.primaryTimestamp == movementInputDriver.primaryTimestamp
         && Objects.equals(this.nestedState, movementInputDriver.nestedState)
         && this.timestamp == movementInputDriver.timestamp
         && this.count == movementInputDriver.count
         && this.checkedFactor == movementInputDriver.checkedFactor
         && this.primaryEnabled == movementInputDriver.primaryEnabled;
   }

   private int resolveCount(int idx) {
      this.timestamp += -7046029254386353131L;
      long timestamp2 = this.timestamp;
      timestamp2 = (timestamp2 ^ timestamp2 >>> 30) * -4658895280553007687L;
      timestamp2 = (timestamp2 ^ timestamp2 >>> 27) * -7723592293110705685L;
      return ((int)((timestamp2 ^ timestamp2 >>> 31) >>> 33) & 2147483647) % idx;
   }

   public final MovementInputDriver.Intent getNestedState() {
      return this.nestedState;
   }

   public final MovementInputDriver.Intent getPrimaryNestedState() {
      return this.primaryNestedState;
   }

   public final float getFallbackFactor() {
      return this.fallbackFactor;
   }

   private void processPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
      this.computeFactor(playerPhysicsSimulator.getFactorAlt(), playerPhysicsSimulator.getPrimaryFactor());
   }

   private Pair computePair(float floatVal, float floatVal2, float floatVal3) {
      float amount = (float)Math.hypot((double)floatVal, (double)floatVal2);
      return !(amount <= floatVal3) && !(amount < 1.0E-6F) ? TuplesKt.to(floatVal * floatVal3 / amount, floatVal2 * floatVal3 / amount) : TuplesKt.to(floatVal, floatVal2);
   }

   public final float getFilteredFactor() {
      return this.filteredFactor;
   }

   private static final boolean isEnabled(
      boolean flag, Pair pair, float floatVal, MovementInputDriver movementInputDriver, float floatVal2, MovementInputDriver.Limits limits, Pair pair2
   ) {
      Pair pair3 = computePair(floatVal, movementInputDriver, floatVal2, limits, pair2);
      return flag
         ? ((Number)pair3.getFirst()).floatValue() <= 0.0F
            && ((Number)pair3.getSecond()).floatValue() <= Math.max(((Number)pair.getSecond()).floatValue(), 0.0F)
         : ((Number)pair3.getSecond()).floatValue() <= 0.0F
            && ((Number)pair3.getFirst()).floatValue() <= Math.max(((Number)pair.getFirst()).floatValue(), 0.0F);
   }

   private static final Pair computePair(float floatVal, MovementInputDriver movementInputDriver, float floatVal2, MovementInputDriver.Limits limits, Pair pair) {
      boolean flag = Math.abs(floatVal) > movementInputDriver.nestedState.getYawTolerance() && movementInputDriver.internalFactor * floatVal >= 0.0F && ((Number)pair.getFirst()).floatValue() * floatVal < 0.0F;
      boolean matched = Math.abs(floatVal2) > movementInputDriver.nestedState.getPitchTolerance() && movementInputDriver.directFactor * floatVal2 >= 0.0F && ((Number)pair.getSecond()).floatValue() * floatVal2 < 0.0F;
      float amount = 0.0F;
      amount = ((Number)pair.getFirst()).floatValue();
      float amount2 = 0.0F;
      amount2 = ((Number)pair.getSecond()).floatValue();
      float amount3 = 0.0F;
      amount3 = amount - movementInputDriver.internalFactor;
      float amount4 = 0.0F;
      amount4 = amount2 - movementInputDriver.directFactor;
      float amount5 = 0.0F;
      amount5 = (movementInputDriver.internalFactor + amount) * 0.5F;
      float amount6 = 0.0F;
      amount6 = (movementInputDriver.directFactor + amount2) * 0.5F;
      byte sizeDp = 12;

      for (int i = 0; i < sizeDp; i++) {
         if (Math.hypot((double)amount, (double)amount2) < 1.0E-4) {
            return TuplesKt.to(
               flag ? Float.POSITIVE_INFINITY : computeFactor(movementInputDriver, floatVal, movementInputDriver.nestedState.getYawTolerance(), movementInputDriver.internalFactor, amount5),
               matched ? Float.POSITIVE_INFINITY : computeFactor(movementInputDriver, floatVal2, movementInputDriver.nestedState.getPitchTolerance(), movementInputDriver.directFactor, amount6)
            );
         }

         Pair pair2 = resolvePair(movementInputDriver, limits, amount, amount2, amount3, amount4);
         amount5 += (amount + ((Number)pair2.getFirst()).floatValue()) * 0.5F;
         amount6 += (amount2 + ((Number)pair2.getSecond()).floatValue()) * 0.5F;
         amount3 = ((Number)pair2.getFirst()).floatValue() - amount;
         amount4 = ((Number)pair2.getSecond()).floatValue() - amount2;
         amount = ((Number)pair2.getFirst()).floatValue();
         amount2 = ((Number)pair2.getSecond()).floatValue();
      }

      return TuplesKt.to(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY);
   }

   private float resolveFactor(float floatVal) {
      return floatVal > 0.0F ? 1.0F : (floatVal < 0.0F ? -1.0F : 0.0F);
   }

   private static final Pair resolvePair(boolean flag, Pair pair, Pair pair2, float floatVal) {
      return flag
         ? TuplesKt.to(
            ((Number)pair.getFirst()).floatValue() + (((Number)pair2.getFirst()).floatValue() - ((Number)pair.getFirst()).floatValue()) * floatVal, pair.getSecond()
         )
         : TuplesKt.to(
            pair.getFirst(),
            ((Number)pair.getSecond()).floatValue() + (((Number)pair2.getSecond()).floatValue() - ((Number)pair.getSecond()).floatValue()) * floatVal
         );
   }

   public final void processTarget() {
      this.internalFactor = 0.0F;
      this.directFactor = 0.0F;
      this.cachedFactor = 0.0F;
      this.resolvedFactor = 0.0F;
      this.filteredFactor = 0.0F;
      this.secondaryNestedState = MovementInputDriver.TickRotation.COMPANION.createFactor(this.fallbackFactor, this.extendedFactor);
   }

   private MovementInputDriver.Limits resolveTarget(MovementInputDriver.Intent intent) {
      MovementInputDriver.Mode mode = this.primaryEnabled ? MovementInputDriver.Mode.TURN : intent.getContext();

      float amount = switch (mode) {
         case EXPLICIT -> 0.55F;
         case TURN -> 0.75F;
         case SWIM -> 0.9F;
         case AIRBORNE -> 1.0F;
         case TRAVEL -> 1.1F;
         default -> throw new NoWhenBranchMatchedException();
      };

      float amount2 = switch (mode) {
         case EXPLICIT, TURN -> 15.5F;
         case SWIM -> 14.0F;
         case AIRBORNE -> 13.0F;
         case TRAVEL -> 12.5F;
         default -> throw new NoWhenBranchMatchedException();
      };
      float amount3 = Math.abs(intent.getDeadlineTicks()) <= Float.MAX_VALUE
         ? RangesKt.coerceIn(this.resolveTarget().getTimeConstant() * amount / RangesKt.coerceAtLeast(intent.getDeadlineTicks(), 1.0F), 1.0F, 1.5F)
         : 1.0F;
      float amount4 = this.primaryEnabled ? Math.max(intent.getUrgency(), 1.15F) : intent.getUrgency();
      float amount5 = RangesKt.coerceIn(amount4 * amount3 / this.checkedFactor, 0.5F, 2.0F);
      return new MovementInputDriver.Limits(
         RangesKt.coerceIn(Math.min(amount2, this.resolveTarget().getAcceleration()) * amount5, 4.0F, 16.0F),
         RangesKt.coerceIn(this.resolveTarget().getJerk() * amount5, 3.0F, 16.0F),
         RangesKt.coerceIn(this.resolveTarget().getSpeed() * amount5, 10.0F, 32.0F),
         this.resolveTarget().getLeadTicks() * (intent.getContext() == MovementInputDriver.Mode.SWIM ? 0.7F : 1.0F),
         RangesKt.coerceAtLeast(this.resolveTarget().getTimeConstant() * amount / amount5, 1.2F)
      );
   }

   public final boolean isState() {
      return Math.abs(Mth.wrapDegrees(this.nestedState.getYaw() - this.fallbackFactor)) <= this.nestedState.getYawTolerance()
         && Math.abs(this.nestedState.getPitch() - this.extendedFactor) <= this.nestedState.getPitchTolerance()
         && Math.hypot((double)this.internalFactor, (double)this.directFactor) < 0.5;
   }

   public final MovementInputDriver.TickRotation resolvePlayerPhysicsSimulator(
      PlayerPhysicsSimulator playerPhysicsSimulator, PathfindingEngine.Settings settings, Vec3 vec, Vec3 vec2, boolean flag, MovementInputDriver.Intent intent
   ) {
      if (flag && !settings.getWalk().isNoRotations()) {
         this.processPlayerPhysicsSimulator(playerPhysicsSimulator);
         PathRotationSettings rotationSettings = settings.getWalk().getRotationSettings();
         if (rotationSettings == null) {
            rotationSettings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null);
         }

         PathRotationSettings rotationSettings2 = rotationSettings;
         MovementInputDriver.Intent intent2 = intent;
         if (intent == null) {
            if (vec2 != null) {
               intent2 = COMPANION.computePlayerPhysicsSimulator(playerPhysicsSimulator, vec2, this.fallbackFactor);
            } else {
               double value = vec.x - playerPhysicsSimulator.getDistanceSecondary();
               double value2 = vec.z - playerPhysicsSimulator.getDistanceInternal();
               double value3 = Math.hypot(value, value2);
               float amount = value3 < 1.0E-6 ? this.fallbackFactor : (float)Math.toDegrees(Math.atan2(-value, value2));
               float amount2 = playerPhysicsSimulator.isStatePrimary()
                  ? (float)Math.toDegrees(-Math.atan2(vec.y - playerPhysicsSimulator.getDistanceAlternate(), value3))
                  : (float)Math.toDegrees(-Math.atan2(vec.y - playerPhysicsSimulator.getDistanceAlternate(), Math.max(value3, 8.0)));
               intent2 = playerPhysicsSimulator.isStatePrimary()
                  ? new MovementInputDriver.Intent(amount, amount2, 1.5F, 0.75F, 1.25F, MovementInputDriver.Mode.SWIM)
                  : new MovementInputDriver.Intent(amount, amount2);
            }
         }

         MovementInputDriver.Intent intent3 = intent2;
         this.computeTarget(intent3, (float)rotationSettings2.getRotationDurationScale());
         return this.secondaryNestedState;
      } else {
         this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, false);
         if (!settings.getWalk().isNoRotations() && intent != null) {
            this.primaryNestedState = intent;
         }

         return this.secondaryNestedState;
      }
   }

   public final MovementInputDriver.SecondaryMode getState() {
      return this.isState()
         ? MovementInputDriver.SecondaryMode.HOLD
         : (this.nestedState.isSteering() ? MovementInputDriver.SecondaryMode.STEER : MovementInputDriver.SecondaryMode.TURN);
   }

   private MovementInputDriver.Style resolveTarget() {
      return stateValueArray[this.count];
   }

   private Pair resolvePairAlt(Pair pair, float floatVal, float floatVal2, MovementInputDriver.Limits limits) {
      Pair pair2 = this.computePair(
         ((Number)pair.getFirst()).floatValue() - this.internalFactor, ((Number)pair.getSecond()).floatValue() - this.directFactor, limits.getAcceleration()
      );
      Pair pair3 = TuplesKt.to(this.internalFactor + ((Number)pair2.getFirst()).floatValue(), this.directFactor + ((Number)pair2.getSecond()).floatValue());
      Pair pair4 = computePair(floatVal, this, floatVal2, limits, pair3);
      if (((Number)pair4.getFirst()).floatValue() <= 0.0F && ((Number)pair4.getSecond()).floatValue() <= 0.0F) {
         return pair3;
      } else {
         Pair pair5 = resolvePair(this, limits, this.internalFactor, this.directFactor, this.cachedFactor, this.resolvedFactor);
         Pair pair6 = computePair(floatVal, this, floatVal2, limits, pair5);
         Pair pair7 = pair5;
         if (((Number)pair6.getFirst()).floatValue() <= 0.0F) {
            pair7 = resolvePair(pair3, pair6, floatVal, this, floatVal2, limits, pair5, true);
         }

         if (((Number)pair6.getSecond()).floatValue() <= 0.0F) {
            pair7 = resolvePair(pair3, pair6, floatVal, this, floatVal2, limits, pair7, false);
         }

         return pair7;
      }
   }

   public MovementInputDriver(float floatVal, float floatVal2, long longVal) {
      this(floatVal, floatVal2, longVal, 0);
      this.count = this.resolveCount(stateValueArray.length);
   }

   public MovementInputDriver(float factor2, float primaryFactor2, long timestamp2, int count2) {
      this.timestamp = timestamp2;
      this.count = count2;
      this.factor = factor2;
      this.primaryFactor = primaryFactor2;
      this.primaryTimestamp = Long.MIN_VALUE;
      this.fallbackFactor = factor2;
      this.extendedFactor = RangesKt.coerceIn(primaryFactor2, -90.0F, 90.0F);
      this.checkedFactor = 1.0F;
      this.nestedState = new MovementInputDriver.Intent(factor2, this.extendedFactor);
      this.primaryNestedState = this.nestedState;
      this.secondaryNestedState = MovementInputDriver.TickRotation.COMPANION.createFactor(factor2, this.extendedFactor);
   }

   static {
      MovementInputDriver.Style[] styles = new MovementInputDriver.Style[]{
         new MovementInputDriver.Style(3.0F, 0.85F, 14.0F, 8.0F, 30.0F, 0.3F),
         new MovementInputDriver.Style(3.4F, 1.05F, 12.5F, 7.0F, 28.0F, 0.35F),
         new MovementInputDriver.Style(2.7F, 0.7F, 15.0F, 10.0F, 32.0F, 0.28F),
         new MovementInputDriver.Style(3.8F, 1.2F, 11.5F, 6.0F, 26.0F, 0.4F)
      };
      stateValueArray = styles;
   }

   private static final float computeFactor(MovementInputDriver movementInputDriver, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      return Math.abs(floatVal) <= floatVal2
         ? Math.abs(floatVal4 - floatVal) - floatVal2 - 1.0E-4F
         : (floatVal3 * floatVal < 0.0F ? -1.0F : floatVal4 * movementInputDriver.resolveFactor(floatVal) - Math.abs(floatVal) - 1.0E-4F);
   }

   private float computeFactor(float floatVal, float floatVal2, float floatVal3) {
      float amount = floatVal3 - floatVal;
      return amount * floatVal2 < 0.0F ? 0.0F : (Math.abs(floatVal2) > Math.abs(amount) ? amount : floatVal2);
   }

   public final MovementInputDriver.PrimaryMode computeFactor(float floatVal, float floatVal2) {
      if (Math.abs(Mth.wrapDegrees(floatVal - this.fallbackFactor)) <= 0.01F && Math.abs(floatVal2 - this.extendedFactor) <= 0.01F) {
         if (Math.abs(floatVal - this.fallbackFactor) > 180.0F) {
            this.secondaryNestedState = MovementInputDriver.TickRotation.COMPANION.createFactor(floatVal, floatVal2);
         }

         this.fallbackFactor = floatVal;
         this.extendedFactor = RangesKt.coerceIn(floatVal2, -90.0F, 90.0F);
         return MovementInputDriver.PrimaryMode.EXACT;
      } else if (this.secondaryNestedState.isActive() && this.secondaryNestedState.isFactor(floatVal, floatVal2, COMPANION.getFactorPrimary())) {
         this.fallbackFactor = floatVal;
         this.extendedFactor = RangesKt.coerceIn(floatVal2, -90.0F, 90.0F);
         return MovementInputDriver.PrimaryMode.ADOPTED;
      } else {
         this.processFactor(floatVal, floatVal2);
         return MovementInputDriver.PrimaryMode.SYNCED;
      }
   }

   public final MovementInputDriver.TickRotation getSecondaryNestedState() {
      return this.secondaryNestedState;
   }

   public final float getExtendedFactor() {
      return this.extendedFactor;
   }

   public final MovementInputDriver getMovementDriver() {
      MovementInputDriver movementInputDriver = new MovementInputDriver(this.fallbackFactor, this.extendedFactor, this.timestamp, this.count);
      movementInputDriver.factor = this.factor;
      movementInputDriver.primaryFactor = this.primaryFactor;
      movementInputDriver.secondaryFactor = this.secondaryFactor;
      movementInputDriver.alternateFactor = this.alternateFactor;
      movementInputDriver.enabled = this.enabled;
      movementInputDriver.primaryTimestamp = this.primaryTimestamp;
      movementInputDriver.primaryEnabled = this.primaryEnabled;
      movementInputDriver.checkedFactor = this.checkedFactor;
      movementInputDriver.nestedState = this.nestedState;
      movementInputDriver.internalFactor = this.internalFactor;
      movementInputDriver.directFactor = this.directFactor;
      movementInputDriver.cachedFactor = this.cachedFactor;
      movementInputDriver.resolvedFactor = this.resolvedFactor;
      movementInputDriver.secondaryNestedState = this.secondaryNestedState;
      movementInputDriver.filteredFactor = this.filteredFactor;
      movementInputDriver.primaryNestedState = this.primaryNestedState;
      return movementInputDriver;
   }

   private float computeFactorPrimary(float floatVal, float floatVal2, float floatVal3) {
      return floatVal2 > floatVal ? Math.min(floatVal2, floatVal + floatVal3) : Math.max(floatVal2, floatVal - floatVal3);
   }

   private void processTarget(MovementInputDriver.Intent intent, boolean flag) {
      float amount = Mth.wrapDegrees(intent.getYaw());
      float amount2 = RangesKt.coerceIn(intent.getPitch(), -90.0F, 90.0F);
      if (this.enabled && !flag) {
         float amount3 = Mth.wrapDegrees(amount - this.factor);
         float amount4 = amount2 - this.primaryFactor;
         float amount5 = 0.35F;
         this.secondaryFactor = RangesKt.coerceIn(this.secondaryFactor * (1.0F - amount5) + amount3 * amount5, -32.0F, 32.0F);
         this.alternateFactor = RangesKt.coerceIn(this.alternateFactor * (1.0F - amount5) + amount4 * amount5, -32.0F, 32.0F);
         this.factor = amount;
         this.primaryFactor = amount2;
      } else {
         this.factor = amount;
         this.primaryFactor = amount2;
         this.secondaryFactor = 0.0F;
         this.alternateFactor = 0.0F;
         this.enabled = true;
      }

      this.primaryTimestamp = intent.getManeuver();
   }

   public final MovementInputDriver.TickRotation resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, boolean flag) {
      if (!flag) {
         this.processFactor(playerPhysicsSimulator.getFactorAlt(), playerPhysicsSimulator.getPrimaryFactor());
         return this.secondaryNestedState;
      } else {
         this.processPlayerPhysicsSimulator(playerPhysicsSimulator);
         this.computeTarget(this.nestedState, this.checkedFactor);
         return this.secondaryNestedState;
      }
   }

   public final void processTargetPrimary() {
      this.primaryFactor = this.extendedFactor;
      this.secondaryFactor = 0.0F;
      this.alternateFactor = 0.0F;
      this.enabled = false;
      this.primaryTimestamp = Long.MIN_VALUE;
      this.nestedState = new MovementInputDriver.Intent(this.fallbackFactor, this.extendedFactor, this.nestedState.getYawTolerance(), this.nestedState.getPitchTolerance());
   }

   public final void processFactor(float fallbackFactor2, float floatVal) {
      this.fallbackFactor = fallbackFactor2;
      this.extendedFactor = RangesKt.coerceIn(floatVal, -90.0F, 90.0F);
      this.internalFactor = 0.0F;
      this.directFactor = 0.0F;
      this.cachedFactor = 0.0F;
      this.resolvedFactor = 0.0F;
      this.factor = fallbackFactor2;
      this.primaryFactor = this.extendedFactor;
      this.secondaryFactor = 0.0F;
      this.alternateFactor = 0.0F;
      this.enabled = false;
      this.primaryTimestamp = Long.MIN_VALUE;
      this.primaryEnabled = false;
      this.nestedState = new MovementInputDriver.Intent(fallbackFactor2, this.extendedFactor);
      this.primaryNestedState = this.nestedState;
      this.filteredFactor = 0.0F;
      this.secondaryNestedState = MovementInputDriver.TickRotation.COMPANION.createFactor(fallbackFactor2, this.extendedFactor);
   }

   public static MovementInputDriver.TickRotation invokeWithDefaults(MovementInputDriver movementInputDriver, MovementInputDriver.Intent intent, float floatVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         floatVal = 1.0F;
      }

      return movementInputDriver.computeTarget(intent, floatVal);
   }

   private static final Pair resolvePair(
      Pair pair, Pair pair2, float floatVal, MovementInputDriver movementInputDriver, float floatVal2, MovementInputDriver.Limits limits, Pair pair3, boolean flag
   ) {
      if (isEnabled(flag, pair2, floatVal, movementInputDriver, floatVal2, limits, resolvePair(flag, pair3, pair, 1.0F))) {
         return resolvePair(flag, pair3, pair, 1.0F);
      } else {
         float amount = 0.0F;
         float amount2 = 0.0F;
         amount2 = 1.0F;
         byte sizeDp = 8;

         for (int i = 0; i < sizeDp; i++) {
            float amount3 = (amount + amount2) * 0.5F;
            if (isEnabled(flag, pair2, floatVal, movementInputDriver, floatVal2, limits, resolvePair(flag, pair3, pair, amount3))) {
               amount = amount3;
            } else {
               amount2 = amount3;
            }
         }

         return resolvePair(flag, pair3, pair, amount);
      }
   }

   private static final Pair resolvePair(MovementInputDriver movementInputDriver, MovementInputDriver.Limits limits, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      Pair pair = movementInputDriver.computePair(-floatVal, -floatVal2, limits.getAcceleration());
      Pair pair2 = movementInputDriver.computePair(
         movementInputDriver.computeFactorPrimary(floatVal3, ((Number)pair.getFirst()).floatValue(), limits.getAcceleration()),
         movementInputDriver.computeFactorPrimary(floatVal4, ((Number)pair.getSecond()).floatValue(), limits.getAcceleration()),
         limits.getAcceleration()
      );
      float amount = Math.max(limits.getSpeed(), (float)Math.hypot((double)floatVal, (double)floatVal2));
      Pair pair3 = movementInputDriver.computePair(floatVal + ((Number)pair2.getFirst()).floatValue(), floatVal2 + ((Number)pair2.getSecond()).floatValue(), amount);
      return TuplesKt.to(pair3.getFirst(), RangesKt.coerceIn(((Number)pair3.getSecond()).floatValue(), -16.0F, 16.0F));
   }

   public static final class Limits {
      public final float acceleration;
      public final float jerk;
      public final float speed;
      public final float lead;
      public final float time;

      public Limits(float acceleration2, float jerk2, float speed2, float lead2, float time2) {
         this.acceleration = acceleration2;
         this.jerk = jerk2;
         this.speed = speed2;
         this.lead = lead2;
         this.time = time2;
      }

      public final float getAcceleration() {
         return this.acceleration;
      }

      public final float getJerk() {
         return this.jerk;
      }

      public final float getSpeed() {
         return this.speed;
      }

      public final float getLead() {
         return this.lead;
      }

      public final float getTime() {
         return this.time;
      }

      @Override
      public String toString() {
         float time2 = this.time;
         float lead2 = this.lead;
         float speed2 = this.speed;
         float jerk2 = this.jerk;
         float acceleration2 = this.acceleration;
         return "Limits(acceleration=" + acceleration2 + ", jerk=" + jerk2 + ", speed=" + speed2 + ", lead=" + lead2 + ", time=" + time2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.acceleration);
         idx = idx * 31 + Float.hashCode(this.jerk);
         idx = idx * 31 + Float.hashCode(this.speed);
         idx = idx * 31 + Float.hashCode(this.lead);
         return idx * 31 + Float.hashCode(this.time);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementInputDriver.Limits)) {
            return false;
         } else {
            MovementInputDriver.Limits limits = (MovementInputDriver.Limits)other;
            if (Float.compare(this.acceleration, limits.acceleration) != 0) {
               return false;
            } else if (Float.compare(this.jerk, limits.jerk) != 0) {
               return false;
            } else if (Float.compare(this.speed, limits.speed) != 0) {
               return false;
            } else {
               return !(Float.compare(this.lead, limits.lead) != 0) && (Float.compare(this.time, limits.time) == 0);
            }
         }
      }
   }

   public static final class Style {
      public final float timeConstant;
      public final float leadTicks;
      public final float acceleration;
      public final float jerk;
      public final float speed;
      public final float steeringGain;

      public Style(float timeConstant2, float leadTicks2, float acceleration2, float jerk2, float speed2, float steeringGain2) {
         this.timeConstant = timeConstant2;
         this.leadTicks = leadTicks2;
         this.acceleration = acceleration2;
         this.jerk = jerk2;
         this.speed = speed2;
         this.steeringGain = steeringGain2;
      }

      public final float getTimeConstant() {
         return this.timeConstant;
      }

      public final float getLeadTicks() {
         return this.leadTicks;
      }

      public final float getAcceleration() {
         return this.acceleration;
      }

      public final float getJerk() {
         return this.jerk;
      }

      public final float getSpeed() {
         return this.speed;
      }

      public final float getSteeringGain() {
         return this.steeringGain;
      }

      @Override
      public String toString() {
         float steeringGain2 = this.steeringGain;
         float speed2 = this.speed;
         float jerk2 = this.jerk;
         float acceleration2 = this.acceleration;
         float leadTicks2 = this.leadTicks;
         float timeConstant2 = this.timeConstant;
         return "Style(timeConstant="
            + timeConstant2
            + ", leadTicks="
            + leadTicks2
            + ", acceleration="
            + acceleration2
            + ", jerk="
            + jerk2
            + ", speed="
            + speed2
            + ", steeringGain="
            + steeringGain2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.timeConstant);
         idx = idx * 31 + Float.hashCode(this.leadTicks);
         idx = idx * 31 + Float.hashCode(this.acceleration);
         idx = idx * 31 + Float.hashCode(this.jerk);
         idx = idx * 31 + Float.hashCode(this.speed);
         return idx * 31 + Float.hashCode(this.steeringGain);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementInputDriver.Style)) {
            return false;
         } else {
            MovementInputDriver.Style style = (MovementInputDriver.Style)other;
            if (Float.compare(this.timeConstant, style.timeConstant) != 0) {
               return false;
            } else if (Float.compare(this.leadTicks, style.leadTicks) != 0) {
               return false;
            } else if (Float.compare(this.acceleration, style.acceleration) != 0) {
               return false;
            } else if (Float.compare(this.jerk, style.jerk) != 0) {
               return false;
            } else {
               return !(Float.compare(this.speed, style.speed) != 0) && (Float.compare(this.steeringGain, style.steeringGain) == 0);
            }
         }
      }
   }

   public static final class Angles {
      public final float yaw;
      public final float pitch;

      public Angles(float yaw2, float pitch2) {
         this.yaw = yaw2;
         this.pitch = pitch2;
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final float getPitch() {
         return this.pitch;
      }

      @Override
      public String toString() {
         return "Angles(yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.yaw);
         return idx * 31 + Float.hashCode(this.pitch);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementInputDriver.Angles)) {
            return false;
         } else {
            MovementInputDriver.Angles angles = (MovementInputDriver.Angles)other;
            return !(Float.compare(this.yaw, angles.yaw) != 0) && (Float.compare(this.pitch, angles.pitch) == 0);
         }
      }
   }

   public static final class Intent {
      public final float yaw;
      public final float pitch;
      public final float yawTolerance;
      public final float pitchTolerance;
      public final float urgency;
      public final MovementInputDriver.Mode context;
      public final float deadlineTicks;
      public final long maneuver;
      public final boolean steering;

      public Intent(float yaw2, float pitch2, float yawTolerance2, float pitchTolerance2, float urgency2, MovementInputDriver.Mode context2, float deadlineTicks2, long maneuver2, boolean steering2) {
         this.yaw = yaw2;
         this.pitch = pitch2;
         this.yawTolerance = yawTolerance2;
         this.pitchTolerance = pitchTolerance2;
         this.urgency = urgency2;
         this.context = context2;
         this.deadlineTicks = deadlineTicks2;
         this.maneuver = maneuver2;
         this.steering = steering2;
      }

      public Intent(
         float floatVal,
         float floatVal2,
         float floatVal3,
         float floatVal4,
         float floatVal5,
         MovementInputDriver.Mode mode,
         float floatVal6,
         long longVal,
         boolean flag,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 4) != 0) {
            floatVal3 = 5.0F;
         }

         if ((idx & 8) != 0) {
            floatVal4 = 4.0F;
         }

         if ((idx & 16) != 0) {
            floatVal5 = 1.0F;
         }

         if ((idx & 32) != 0) {
            mode = MovementInputDriver.Mode.TRAVEL;
         }

         if ((idx & 64) != 0) {
            floatVal6 = Float.POSITIVE_INFINITY;
         }

         if ((idx & 128) != 0) {
            longVal = 0L;
         }

         if ((idx & 256) != 0) {
            flag = false;
         }

         this(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, mode, floatVal6, longVal, flag);
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final float getPitch() {
         return this.pitch;
      }

      public final float getYawTolerance() {
         return this.yawTolerance;
      }

      public final float getPitchTolerance() {
         return this.pitchTolerance;
      }

      public final float getUrgency() {
         return this.urgency;
      }

      public final MovementInputDriver.Mode getContext() {
         return this.context;
      }

      public final float getDeadlineTicks() {
         return this.deadlineTicks;
      }

      public final long getManeuver() {
         return this.maneuver;
      }

      public final boolean isSteering() {
         return this.steering;
      }

      public final MovementInputDriver.Intent createFactor(
         float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, MovementInputDriver.Mode mode, float floatVal6, long longVal, boolean flag
      ) {
         return new MovementInputDriver.Intent(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, mode, floatVal6, longVal, flag);
      }

      public static MovementInputDriver.Intent copyWithDefaults(
         MovementInputDriver.Intent intent,
         float floatVal,
         float floatVal2,
         float floatVal3,
         float floatVal4,
         float floatVal5,
         MovementInputDriver.Mode mode,
         float floatVal6,
         long longVal,
         boolean flag,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            floatVal = intent.yaw;
         }

         if ((idx & 2) != 0) {
            floatVal2 = intent.pitch;
         }

         if ((idx & 4) != 0) {
            floatVal3 = intent.yawTolerance;
         }

         if ((idx & 8) != 0) {
            floatVal4 = intent.pitchTolerance;
         }

         if ((idx & 16) != 0) {
            floatVal5 = intent.urgency;
         }

         if ((idx & 32) != 0) {
            mode = intent.context;
         }

         if ((idx & 64) != 0) {
            floatVal6 = intent.deadlineTicks;
         }

         if ((idx & 128) != 0) {
            longVal = intent.maneuver;
         }

         if ((idx & 256) != 0) {
            flag = intent.steering;
         }

         return intent.createFactor(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, mode, floatVal6, longVal, flag);
      }

      @Override
      public String toString() {
         boolean steering2 = this.steering;
         long maneuver2 = this.maneuver;
         float deadlineTicks2 = this.deadlineTicks;
         MovementInputDriver.Mode context2 = this.context;
         float urgency2 = this.urgency;
         float pitchTolerance2 = this.pitchTolerance;
         float yawTolerance2 = this.yawTolerance;
         float pitch2 = this.pitch;
         float yaw2 = this.yaw;
         return "Intent(yaw="
            + yaw2
            + ", pitch="
            + pitch2
            + ", yawTolerance="
            + yawTolerance2
            + ", pitchTolerance="
            + pitchTolerance2
            + ", urgency="
            + urgency2
            + ", context="
            + context2
            + ", deadlineTicks="
            + deadlineTicks2
            + ", maneuver="
            + maneuver2
            + ", steering="
            + steering2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.yaw);
         idx = idx * 31 + Float.hashCode(this.pitch);
         idx = idx * 31 + Float.hashCode(this.yawTolerance);
         idx = idx * 31 + Float.hashCode(this.pitchTolerance);
         idx = idx * 31 + Float.hashCode(this.urgency);
         idx = idx * 31 + this.context.hashCode();
         idx = idx * 31 + Float.hashCode(this.deadlineTicks);
         idx = idx * 31 + Long.hashCode(this.maneuver);
         return idx * 31 + Boolean.hashCode(this.steering);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementInputDriver.Intent)) {
            return false;
         } else {
            MovementInputDriver.Intent intent = (MovementInputDriver.Intent)other;
            if (Float.compare(this.yaw, intent.yaw) != 0) {
               return false;
            } else if (Float.compare(this.pitch, intent.pitch) != 0) {
               return false;
            } else if (Float.compare(this.yawTolerance, intent.yawTolerance) != 0) {
               return false;
            } else if (Float.compare(this.pitchTolerance, intent.pitchTolerance) != 0) {
               return false;
            } else if (Float.compare(this.urgency, intent.urgency) != 0) {
               return false;
            } else if (this.context != intent.context) {
               return false;
            } else if (Float.compare(this.deadlineTicks, intent.deadlineTicks) != 0) {
               return false;
            } else {
               return !(this.maneuver != intent.maneuver) && (this.steering == intent.steering);
            }
         }
      }
   
      public Intent(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, MovementInputDriver.Mode mode, long longVal, boolean flag) {
         this(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, mode, 0.0F, longVal, flag, 64, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Intent(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, MovementInputDriver.Mode mode) {
         this(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, mode, 0.0F, 0L, false, 448, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Intent(float floatVal, float floatVal2) {
         this(floatVal, floatVal2, 0.0F, 0.0F, 0.0F, (MovementInputDriver.Mode) null, 0.0F, 0L, false, 508, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Intent(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
         this(floatVal, floatVal2, floatVal3, floatVal4, 0.0F, (MovementInputDriver.Mode) null, 0.0F, 0L, false, 496, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Intent(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, MovementInputDriver.Mode mode, float floatVal6) {
         this(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, mode, floatVal6, 0L, false, 384, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   

   public static enum Mode {
      TRAVEL,
      TURN,
      AIRBORNE,
      SWIM,
      EXPLICIT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Companion {
      public Companion() {
      }

      public final float getFactor() {
         return (float)MouseGcdGrid.COMPANION.getDegreesPerStep();
      }

      public final float getFactorPrimary() {
         return this.getFactor() * 2.0F + 0.01F;
      }

      public final MovementInputDriver.Intent computePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, float floatVal) {
         double value = vec.x - playerPhysicsSimulator.getDistanceSecondary();
         double value2 = vec.z - playerPhysicsSimulator.getDistanceInternal();
         double value3 = Math.hypot(value, value2);
         return new MovementInputDriver.Intent(value3 < 1.0E-6 ? floatVal : (float)Math.toDegrees(Math.atan2(-value, value2)), (float)Math.toDegrees(-Math.atan2(vec.y - playerPhysicsSimulator.getDistanceAlternate() - (double)playerPhysicsSimulator.getFactor(), value3)), 0.35F, 0.35F, 1.15F, MovementInputDriver.Mode.EXPLICIT);
      }

      public static MovementInputDriver.Intent invokeWithDefaults(MovementInputDriver.Companion companion, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, float floatVal, int idx, Object obj) {
         if ((idx & 4) != 0) {
            floatVal = playerPhysicsSimulator.getFactorAlt();
         }

         return companion.computePlayerPhysicsSimulator(playerPhysicsSimulator, vec, floatVal);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static enum PrimaryMode {
      EXACT,
      ADOPTED,
      SYNCED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum SecondaryMode {
      HOLD,
      STEER,
      TURN;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class TickRotation {
      public static final MovementInputDriver.TickRotation.Companion COMPANION = new MovementInputDriver.TickRotation.Companion(null);
      public final float startYaw;
      public final float startPitch;
      public final float targetYaw;
      public final float targetPitch;
      public final boolean active;
      public final boolean lookingAtTarget;
      public final Pair startVelocity;
      public final Pair endVelocity;
      public final MovementInputDriver.Angles end;

      public TickRotation(float startYaw2, float startPitch2, float targetYaw2, float targetPitch2, boolean active2, boolean lookingAtTarget2, Pair startVelocity2, Pair endVelocity2, MovementInputDriver.Angles end2) {
         this.startYaw = startYaw2;
         this.startPitch = startPitch2;
         this.targetYaw = targetYaw2;
         this.targetPitch = targetPitch2;
         this.active = active2;
         this.lookingAtTarget = lookingAtTarget2;
         this.startVelocity = startVelocity2;
         this.endVelocity = endVelocity2;
         this.end = end2;
      }

      public TickRotation(
         float floatVal,
         float floatVal2,
         float floatVal3,
         float floatVal4,
         boolean flag,
         boolean flag2,
         Pair pair,
         Pair pair2,
         MovementInputDriver.Angles angles,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 64) != 0) {
            pair = null;
         }

         if ((idx & 128) != 0) {
            pair2 = null;
         }

         if ((idx & 256) != 0) {
            angles = null;
         }

         this(floatVal, floatVal2, floatVal3, floatVal4, flag, flag2, pair, pair2, angles);
      }

      public final float getStartYaw() {
         return this.startYaw;
      }

      public final float getTargetYaw() {
         return this.targetYaw;
      }

      public final float getTargetPitch() {
         return this.targetPitch;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final boolean isLookingAtTarget() {
         return this.lookingAtTarget;
      }

      public final float getFactor() {
         return this.resolveFactor(1.0F).getYaw();
      }

      public final float getFactorPrimary() {
         return this.resolveFactor(1.0F).getPitch();
      }

      public final MovementInputDriver.Angles resolveFactor(float floatVal) {
         if (this.active && !(floatVal <= 0.0F)) {
            float amount = RangesKt.coerceIn(floatVal, 0.0F, 1.0F);
            MovementInputDriver.Angles angles = this.resolveFactorPrimary(amount);
            if (this.end == null) {
               return new MovementInputDriver.Angles(angles.getYaw(), RangesKt.coerceIn(angles.getPitch(), -90.0F, 90.0F));
            } else {
               MovementInputDriver.Angles end2 = this.end;
               if (amount >= 1.0F) {
                  return end2;
               } else {
                  MovementInputDriver.Angles angles2 = this.resolveFactorPrimary(1.0F);
                  return new MovementInputDriver.Angles(
                     angles.getYaw() + (end2.getYaw() - angles2.getYaw()) * amount,
                     RangesKt.coerceIn(angles.getPitch() + (end2.getPitch() - angles2.getPitch()) * amount, -90.0F, 90.0F)
                  );
               }
            }
         } else {
            return new MovementInputDriver.Angles(this.startYaw, this.startPitch);
         }
      }

      private MovementInputDriver.Angles resolveFactorPrimary(float floatVal) {
         Pair startVelocity2 = this.startVelocity;
         if (this.startVelocity == null) {
            startVelocity2 = TuplesKt.to(0.0F, 0.0F);
         }

         Pair pair = startVelocity2;
         startVelocity2 = this.endVelocity;
         if (this.endVelocity == null) {
            startVelocity2 = pair;
         }

         Pair pair2 = startVelocity2;
         return new MovementInputDriver.Angles(
            this.startYaw
               + ((Number)pair.getFirst()).floatValue() * floatVal
               + (((Number)pair2.getFirst()).floatValue() - ((Number)pair.getFirst()).floatValue()) * floatVal * floatVal * 0.5F,
            this.startPitch
               + ((Number)pair.getSecond()).floatValue() * floatVal
               + (((Number)pair2.getSecond()).floatValue() - ((Number)pair.getSecond()).floatValue()) * floatVal * floatVal * 0.5F
         );
      }

      public final MovementInputDriver.TickRotation resolveFactor(float floatVal, float floatVal2) {
         if (!this.active) {
            return this;
         } else {
            MouseGcdGrid mouseGcdGrid = MouseGcdGrid.COMPANION.forRotation(new Rotation(this.startYaw, this.startPitch));
            if (mouseGcdGrid == null) {
               return this;
            } else {
               MouseGcdGrid mouseGcdGrid2 = mouseGcdGrid;
               MovementInputDriver.Angles angles = this.resolveFactor(1.0F);
               float amount = angles.getYaw() - this.startYaw;
               float amount2 = angles.getPitch() - this.startPitch;
               int idx = MathKt.roundToInt(mouseGcdGrid2.yawToStep(angles.getYaw()));
               int index = MathKt.roundToInt(mouseGcdGrid2.pitchToStep(angles.getPitch()));
               float amount3 = Mth.wrapDegrees(this.targetYaw - this.startYaw);
               float amount4 = this.targetPitch - this.startPitch;
               if (idx == 0 && Math.abs(amount3) > floatVal && amount * amount3 > 0.0F) {
                  idx = amount3 > 0.0F ? 1 : -1;
               }

               if (index == 0 && Math.abs(amount4) > floatVal2 && amount2 * amount4 > 0.0F) {
                  index = amount4 > 0.0F ? 1 : -1;
               }

               Rotation rotation = mouseGcdGrid2.rotationAtStep(idx, RangesKt.coerceIn(index, mouseGcdGrid2.getPitchStepRange()));
               return copyWithDefaults(
                  this, 0.0F, 0.0F, 0.0F, 0.0F, false, false, null, null, new MovementInputDriver.Angles(rotation.getYaw(), rotation.getPitch()), 255, null
               );
            }
         }
      }

      public static MovementInputDriver.TickRotation copyWithDefaults(MovementInputDriver.TickRotation tickRotation, float floatVal, float floatVal2, int idx, Object obj) {
         if ((idx & 1) != 0) {
            floatVal = Float.POSITIVE_INFINITY;
         }

         if ((idx & 2) != 0) {
            floatVal2 = Float.POSITIVE_INFINITY;
         }

         return tickRotation.resolveFactor(floatVal, floatVal2);
      }

      public final boolean isFactor(float floatVal, float floatVal2, float floatVal3) {
         float amount = this.startYaw + Mth.wrapDegrees(floatVal - this.startYaw);
         List list;
         if (!this.active) {
            list = CollectionsKt.listOf(new MovementInputDriver.Angles(this.startYaw, this.startPitch));
         } else {
            Pair startVelocity2 = this.startVelocity;
            if (this.startVelocity == null) {
               startVelocity2 = TuplesKt.to(0.0F, 0.0F);
            }

            Pair pair = startVelocity2;
            Pair endVelocity2 = this.endVelocity;
            if (this.endVelocity == null) {
               endVelocity2 = pair;
            }

            Pair pair2 = endVelocity2;
            MovementInputDriver.Angles angles = this.resolveFactorPrimary(1.0F);
            Float[] floatVals = new Float[]{0.0F, 1.0F};
            List list2 = CollectionsKt.mutableListOf(floatVals);
            list = list2;
            float amount2 = ((Number)pair.getFirst()).floatValue();
            float amount3 = ((Number)pair2.getFirst()).floatValue();
            float amount4;
            if (this.end != null) {
               MovementInputDriver.Angles end2 = this.end;
               float amount5 = amount3;
               float amount6 = amount2;
               float amount7 = end2.getYaw() - angles.getYaw();
               list = list2;
               amount2 = amount6;
               amount3 = amount5;
               amount4 = amount7;
            } else {
               amount4 = 0.0F;
            }

            processItems(list, amount2, amount3, amount4);
            list = list2;
            amount2 = ((Number)pair.getSecond()).floatValue();
            amount3 = ((Number)pair2.getSecond()).floatValue();
            if (this.end != null) {
               MovementInputDriver.Angles end3 = this.end;
               float amount8 = amount3;
               float amount9 = amount2;
               float amount10 = end3.getPitch() - angles.getPitch();
               list = list2;
               amount2 = amount9;
               amount3 = amount8;
               amount4 = amount10;
            } else {
               amount4 = 0.0F;
            }

            processItems(list, amount2, amount3, amount4);
            Iterable iterable = list2;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               float amount11 = ((Number)item).floatValue();
               list3.add(this.resolveFactor(amount11));
            }

            list = (List)list3;
         }

         List list4 = list;
         Iterable iterable2 = list4;
         Iterator it = iterable2.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            MovementInputDriver.Angles angles2 = (MovementInputDriver.Angles)it.next();
            float yaw = angles2.getYaw();

            while (it.hasNext()) {
               MovementInputDriver.Angles angles3 = (MovementInputDriver.Angles)it.next();
               float yaw2 = angles3.getYaw();
               yaw = Math.min(yaw, yaw2);
            }

            if (amount >= yaw - floatVal3) {
               iterable2 = list4;
               it = iterable2.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               }

               angles2 = (MovementInputDriver.Angles)it.next();
               float yaw3 = angles2.getYaw();

               while (it.hasNext()) {
                  MovementInputDriver.Angles angles4 = (MovementInputDriver.Angles)it.next();
                  float yaw4 = angles4.getYaw();
                  yaw3 = Math.max(yaw3, yaw4);
               }

               if (amount <= yaw3 + floatVal3) {
                  iterable2 = list4;
                  it = iterable2.iterator();
                  if (!it.hasNext()) {
                     throw new NoSuchElementException();
                  }

                  angles2 = (MovementInputDriver.Angles)it.next();
                  float pitch = angles2.getPitch();

                  while (it.hasNext()) {
                     MovementInputDriver.Angles angles5 = (MovementInputDriver.Angles)it.next();
                     float pitch2 = angles5.getPitch();
                     pitch = Math.min(pitch, pitch2);
                  }

                  if (floatVal2 >= pitch - floatVal3) {
                     iterable2 = list4;
                     it = iterable2.iterator();
                     if (!it.hasNext()) {
                        throw new NoSuchElementException();
                     }

                     angles2 = (MovementInputDriver.Angles)it.next();
                     float pitch3 = angles2.getPitch();

                     while (it.hasNext()) {
                        MovementInputDriver.Angles angles6 = (MovementInputDriver.Angles)it.next();
                        float pitch4 = angles6.getPitch();
                        pitch3 = Math.max(pitch3, pitch4);
                     }

                     if (floatVal2 <= pitch3 + floatVal3) {
                        return true;
                     }
                  }
               }
            }

            return false;
         }
      }

      public final MovementInputDriver.TickRotation createFactor(
         float floatVal, float floatVal2, float floatVal3, float floatVal4, boolean flag, boolean flag2, Pair pair, Pair pair2, MovementInputDriver.Angles angles
      ) {
         return new MovementInputDriver.TickRotation(floatVal, floatVal2, floatVal3, floatVal4, flag, flag2, pair, pair2, angles);
      }

      public static MovementInputDriver.TickRotation copyWithDefaults(
         MovementInputDriver.TickRotation tickRotation,
         float floatVal,
         float floatVal2,
         float floatVal3,
         float floatVal4,
         boolean flag,
         boolean flag2,
         Pair pair,
         Pair pair2,
         MovementInputDriver.Angles angles,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            floatVal = tickRotation.startYaw;
         }

         if ((idx & 2) != 0) {
            floatVal2 = tickRotation.startPitch;
         }

         if ((idx & 4) != 0) {
            floatVal3 = tickRotation.targetYaw;
         }

         if ((idx & 8) != 0) {
            floatVal4 = tickRotation.targetPitch;
         }

         if ((idx & 16) != 0) {
            flag = tickRotation.active;
         }

         if ((idx & 32) != 0) {
            flag2 = tickRotation.lookingAtTarget;
         }

         if ((idx & 64) != 0) {
            pair = tickRotation.startVelocity;
         }

         if ((idx & 128) != 0) {
            pair2 = tickRotation.endVelocity;
         }

         if ((idx & 256) != 0) {
            angles = tickRotation.end;
         }

         return tickRotation.createFactor(floatVal, floatVal2, floatVal3, floatVal4, flag, flag2, pair, pair2, angles);
      }

      @Override
      public String toString() {
         MovementInputDriver.Angles end2 = this.end;
         Pair endVelocity2 = this.endVelocity;
         Pair startVelocity2 = this.startVelocity;
         boolean lookingAtTarget2 = this.lookingAtTarget;
         boolean active2 = this.active;
         float targetPitch2 = this.targetPitch;
         float targetYaw2 = this.targetYaw;
         float startPitch2 = this.startPitch;
         float startYaw2 = this.startYaw;
         return "TickRotation(startYaw="
            + startYaw2
            + ", startPitch="
            + startPitch2
            + ", targetYaw="
            + targetYaw2
            + ", targetPitch="
            + targetPitch2
            + ", active="
            + active2
            + ", lookingAtTarget="
            + lookingAtTarget2
            + ", startVelocity="
            + startVelocity2
            + ", endVelocity="
            + endVelocity2
            + ", end="
            + end2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.startYaw);
         idx = idx * 31 + Float.hashCode(this.startPitch);
         idx = idx * 31 + Float.hashCode(this.targetYaw);
         idx = idx * 31 + Float.hashCode(this.targetPitch);
         idx = idx * 31 + Boolean.hashCode(this.active);
         idx = idx * 31 + Boolean.hashCode(this.lookingAtTarget);
         idx = idx * 31 + (this.startVelocity == null ? 0 : this.startVelocity.hashCode());
         idx = idx * 31 + (this.endVelocity == null ? 0 : this.endVelocity.hashCode());
         return idx * 31 + (this.end == null ? 0 : this.end.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementInputDriver.TickRotation)) {
            return false;
         } else {
            MovementInputDriver.TickRotation tickRotation = (MovementInputDriver.TickRotation)other;
            if (Float.compare(this.startYaw, tickRotation.startYaw) != 0) {
               return false;
            } else if (Float.compare(this.startPitch, tickRotation.startPitch) != 0) {
               return false;
            } else if (Float.compare(this.targetYaw, tickRotation.targetYaw) != 0) {
               return false;
            } else if (Float.compare(this.targetPitch, tickRotation.targetPitch) != 0) {
               return false;
            } else if (this.active != tickRotation.active) {
               return false;
            } else if (this.lookingAtTarget != tickRotation.lookingAtTarget) {
               return false;
            } else if (!Objects.equals(this.startVelocity, tickRotation.startVelocity)) {
               return false;
            } else {
               return (Objects.equals(this.endVelocity, tickRotation.endVelocity)) && (Objects.equals(this.end, tickRotation.end));
            }
         }
      }

      private static final void processItems(List list, float floatVal, float floatVal2, float floatVal3) {
         float amount = floatVal - floatVal2;
         if (amount != 0.0F) {
            Float amount2 = (floatVal + floatVal3) / amount;
            float amount3 = amount2.floatValue();
            if ((amount3 > 0.0F && amount3 < 1.0F ? amount2 : null) != null) {
               amount3 = (amount3 > 0.0F && amount3 < 1.0F ? amount2 : null).floatValue();
               list.add(amount3);
            }
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final MovementInputDriver.TickRotation createFactor(float floatVal, float floatVal2) {
            return new MovementInputDriver.TickRotation(floatVal, floatVal2, floatVal, floatVal2, false, false);
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   
      public TickRotation(float floatVal, float floatVal2, float floatVal3, float floatVal4, boolean flag, boolean flag2) {
         this(floatVal, floatVal2, floatVal3, floatVal4, flag, flag2, (kotlin.Pair) null, (kotlin.Pair) null, (MovementInputDriver.Angles) null, 448, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public TickRotation(float floatVal, float floatVal2, float floatVal3, float floatVal4, boolean flag, boolean flag2, kotlin.Pair pair, kotlin.Pair pair2) {
         this(floatVal, floatVal2, floatVal3, floatVal4, flag, flag2, pair, pair2, (MovementInputDriver.Angles) null, 256, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
