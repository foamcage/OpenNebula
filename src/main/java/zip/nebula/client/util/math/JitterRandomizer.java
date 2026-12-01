package zip.nebula.client.util.math;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;

public final class JitterRandomizer {
   public SplitMixRandom rng = new SplitMixRandom(System.nanoTime());
   public int lastSampleTick = Integer.MIN_VALUE;
   public double signedBias;
   public long sessionSeed;

   public final long getSessionSeed() {
      return this.sessionSeed;
   }

   public final double getSignedBias() {
      return this.signedBias;
   }

   public final void reseed() {
      this.rng = new SplitMixRandom(System.nanoTime());
      this.signedBias = this.rng.nextRange(-1.0, 1.0);
      this.sessionSeed = this.rng.nextLong();
      this.lastSampleTick = Integer.MIN_VALUE;
   }

   public JitterRandomizer() {
      this.reseed();
   }

   public final int nextIntInRange(IntRange intRange) {
      return intRange.getFirst() + (int)(this.rng.nextDouble() * (double)(intRange.getLast() - intRange.getFirst() + 1));
   }

}
