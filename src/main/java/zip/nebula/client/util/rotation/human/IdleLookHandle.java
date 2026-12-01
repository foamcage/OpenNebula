package zip.nebula.client.util.rotation.human;

import kotlin.jvm.internal.DefaultConstructorMarker;

import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
public final class IdleLookHandle {
   public final Rotation anchorRotation;
   public final float maxAngle;
   public final double baseRate;
   public final double burstScale;
   public final double speedScale;
   public final double startedAtSeconds;
   public boolean initialized;

   public final boolean isActive() {
      return RotationController.INSTANCE.isState(this);
   }

   public final Rotation getAnchorRotation() {
      return this.anchorRotation;
   }

   public final double getStartedAtSeconds() {
      return this.startedAtSeconds;
   }

   public final void setInitialized(boolean initialized2) {
      this.initialized = initialized2;
   }

   public IdleLookHandle(Rotation anchorRotation2, float maxAngle2, double baseRate2, double burstScale2, double speedScale2, double startedAtSeconds2) {
      this.anchorRotation = anchorRotation2;
      this.maxAngle = maxAngle2;
      this.baseRate = baseRate2;
      this.burstScale = burstScale2;
      this.speedScale = speedScale2;
      this.startedAtSeconds = startedAtSeconds2;
   }

   public final double getEffectiveRate(double doubleVal) {
      return this.baseRate * (1.0 + this.burstScale * Math.exp(-(doubleVal - this.startedAtSeconds) / 3.0));
   }

   public final boolean isInitialized() {
      return this.initialized;
   }

   public final double getBaseRate() {
      return this.baseRate;
   }

   public final double getSpeedScale() {
      return this.speedScale;
   }

   public final void stop() {
      RotationController.INSTANCE.applyTarget(this);
   }

   public final float getMaxAngle() {
      return this.maxAngle;
   }

}
