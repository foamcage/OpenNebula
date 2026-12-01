package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

public final class AnimationFrameClock {
   public long timestamp;
   public Long elapsedMs;

   public AnimationFrameClock(int idx, long longVal) {
      this.timestamp = longVal + (long)idx * 1000000L;
   }

   public final boolean canHandleTimestamp(long longVal) {
      return this.elapsedMs == null && longVal >= this.timestamp;
   }

   public final void applyCount(int idx, long longVal) {
      long val = (long)idx * 1000000L;
      this.timestamp += val;
      if (this.timestamp <= longVal) {
         this.timestamp = longVal + val;
      }
   }

   public final void applyEnabled(boolean flag, long longVal) {
      Long elapsedMs2 = this.elapsedMs;
      if (!flag && elapsedMs2 == null) {
         this.elapsedMs = longVal;
      } else if (flag && elapsedMs2 != null) {
         this.timestamp = this.timestamp + (longVal - elapsedMs2);
         this.elapsedMs = null;
      }
   }
}
