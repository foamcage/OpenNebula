package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;

public final class RotationSample {
   public final double timestamp;
   public final double yaw;
   public final double pitch;
   public final boolean synthetic;

   public RotationSample(double timestamp2, double yaw2, double pitch2, boolean synthetic2) {
      this.timestamp = timestamp2;
      this.yaw = yaw2;
      this.pitch = pitch2;
      this.synthetic = synthetic2;
   }

   public final double getTimestamp() {
      return this.timestamp;
   }

   public final double getYaw() {
      return this.yaw;
   }

   public final double getPitch() {
      return this.pitch;
   }

   public final boolean isSynthetic() {
      return this.synthetic;
   }
}
