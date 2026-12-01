package zip.nebula.client.util.math;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.time.Duration;
import kotlin.time.TimeSource.Monotonic;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CooldownTimer {
   public long baseDuration;
   public final long minJitter;
   public final long maxJitter;
   public long lastResetMark;
   public long currentJitter;
   public static final int STABILITY_FLAGS;

   public final long getEffectiveDuration() {
      return KotlinStdlib.durationPlus(this.baseDuration, this.currentJitter);
   }

   public final boolean hasElapsed(boolean flag) {
      boolean matched;
      if (KotlinStdlib.durationCompare(this.getElapsedDuration(), KotlinStdlib.durationPlus(this.baseDuration, this.currentJitter)) > 0) {
         if (flag) {
            this.reset();
         }

         matched = true;
      } else {
         matched = false;
      }

      return matched;
   }

   public final void shiftMarkForward(long longVal) {
      this.lastResetMark = KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(this.lastResetMark, longVal);
   }

   public final long getElapsedDuration() {
      return KotlinStdlib.valueTimeMarkElapsedNow(this.lastResetMark);
   }

   public final void rewindByDuration(long longVal) {
      this.lastResetMark = KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_minus_LRDsOJo(
         KotlinStdlib.monotonicMarkNow(), KotlinStdlib.durationMinus(this.getEffectiveDuration(), longVal)
      );
   }

   public final void reset() {
      this.lastResetMark = KotlinStdlib.monotonicMarkNow();
      if (!KotlinStdlib.durationEquals(this.minJitter, KotlinStdlib.durationZero())
         || !KotlinStdlib.durationEquals(this.maxJitter, KotlinStdlib.durationZero())) {
         this.currentJitter = KotlinStdlib.durationPlus(this.minJitter, KotlinReflectBridge.Duration_times_UwyO8pc(KotlinStdlib.durationMinus(this.maxJitter, this.minJitter), Random.Default.nextDouble()));
      }
   }

   public final long getBaseDuration() {
      return this.baseDuration;
   }


   public final void setBaseDuration(long baseDuration2) {
      this.baseDuration = baseDuration2;
   }

   public static boolean hasElapsedWithDefaults(CooldownTimer cooldownTimer, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      return cooldownTimer.hasElapsed(flag);
   }

   public final long getRemainingDuration() {
      long elapsedDuration = this.getElapsedDuration();
      return KotlinStdlib.durationCompare(elapsedDuration, this.getEffectiveDuration()) > 0
         ? KotlinStdlib.durationZero()
         : KotlinStdlib.durationMinus(this.getEffectiveDuration(), elapsedDuration);
   }

   public CooldownTimer(long longVal, long longVal2, long longVal3, DefaultConstructorMarker defaultMarker) {
      this(longVal, longVal2, longVal3);
   }

   public CooldownTimer(long longVal, long longVal2, long longVal3, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         longVal2 = KotlinStdlib.durationZero();
      }

      if ((idx & 4) != 0) {
         longVal3 = KotlinStdlib.durationZero();
      }

      this(longVal, longVal2, longVal3, null);
   }

   public CooldownTimer(long baseDuration2, long minJitter2, long maxJitter2) {
      super();
      this.baseDuration = baseDuration2;
      this.minJitter = minJitter2;
      this.maxJitter = maxJitter2;
      this.lastResetMark = KotlinStdlib.monotonicMarkNow();
      this.currentJitter = KotlinStdlib.durationZero();
   }

   static {

      STABILITY_FLAGS = 8;
   }


   public CooldownTimer(long longVal) {
      this(longVal, 0L, 0L, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CooldownTimer(long longVal, long longVal2) {
      this(longVal, 0L, longVal2, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
