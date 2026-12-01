package zip.nebula.client.util.math;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class SplitMixRandom {
   public long state;

   public final double nextLogNormal(double doubleVal, double doubleVal2) {
      return doubleVal * Math.exp(doubleVal2 * this.nextStandardNormal());
   }

   public final double nextGaussian(double doubleVal, double doubleVal2) {
      return doubleVal + doubleVal2 * this.nextStandardNormal();
   }

   public final double nextExponential(double doubleVal) {
      return -Math.log(1.0 - this.nextDouble()) / doubleVal;
   }

   public final double nextStandardNormal() {
      double value = 1.0 - this.nextDouble();
      double value2 = this.nextDouble();
      return Math.sqrt(-2.0 * Math.log(value)) * Math.cos((Math.PI * 2) * value2);
   }

   public final double nextDouble() {
      return (double)(this.nextLong() >>> 11) * 1.110223E-16F;
   }

   public final boolean nextChance(double doubleVal) {
      return this.nextDouble() < doubleVal;
   }

   public final double nextRange(double doubleVal, double doubleVal2) {
      return doubleVal + (doubleVal2 - doubleVal) * this.nextDouble();
   }

   public final double nextSign() {
      return this.nextLong() < 0L ? -1.0 : 1.0;
   }

   public SplitMixRandom(long state2) {
      this.state = state2;
   }

   public final long nextLong() {
      this.state += -7046029254386353131L;
      long state2 = this.state;
      state2 = (state2 ^ state2 >>> 30) * -4658895280553007687L;
      state2 = (state2 ^ state2 >>> 27) * -7723592293110705685L;
      return state2 ^ state2 >>> 31;
   }

}
