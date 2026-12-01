package zip.nebula.client.ui.shader;

import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.render.WorldRender3D;

public final class FrameDeltaClock {
   public final double distance;
   public long timestamp;

   public final double getDistance() {
      long nowNanos = System.nanoTime();
      double value = this.timestamp == 0L ? 0.0 : Math.min((double)(nowNanos - this.timestamp) / 1.0E9, this.distance);
      this.timestamp = nowNanos;
      return value;
   }

   public FrameDeltaClock() {
      this(0.0, 1, null);
   }

   public FrameDeltaClock(double doubleVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         doubleVal = 0.1;
      }

      this(doubleVal);
   }

   public FrameDeltaClock(double distance2) {
      super();
      this.distance = distance2;
   }
}
