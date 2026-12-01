package zip.nebula.client.feature.visuals.camera;

public final class MotionBlurStyle {
   public final long exposureNanos;
   public final int samples;

   public final int getSamples() {
      return this.samples;
   }

   public MotionBlurStyle(long exposureNanos2, int samples2) {
      this.exposureNanos = exposureNanos2;
      this.samples = samples2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MotionBlurStyle)) {
         return false;
      } else {
         MotionBlurStyle motionBlurStyle = (MotionBlurStyle)other;
         return !(this.exposureNanos != motionBlurStyle.exposureNanos) && (this.samples == motionBlurStyle.samples);
      }
   }

   @Override
   public String toString() {
      int samples2 = this.samples;
      long exposureNanos2 = this.exposureNanos;
      return "MotionBlurStyle(exposureNanos=" + exposureNanos2 + ", samples=" + samples2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Long.hashCode(this.exposureNanos);
      return idx * 31 + Integer.hashCode(this.samples);
   }

   public final long getExposureNanos() {
      return this.exposureNanos;
   }
}
