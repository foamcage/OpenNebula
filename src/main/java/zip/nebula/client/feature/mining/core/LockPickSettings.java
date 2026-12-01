package zip.nebula.client.feature.mining.core;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class LockPickSettings {
   public final double rotationDurationModifier;
   public final boolean sneak;
   public final Runnable callback;
   public final Runnable failCallback;
   public final Runnable unreachableCallback;

   public final boolean isSneak() {
      return this.sneak;
   }

   public LockPickSettings() {
      this(0.0, false, null, null, null, 31, null);
   }

   public LockPickSettings(double rotationDurationModifier2, boolean sneak2, Runnable callback2, Runnable failCallback2, Runnable unreachableCallback2) {
      this.rotationDurationModifier = rotationDurationModifier2;
      this.sneak = sneak2;
      this.callback = callback2;
      this.failCallback = failCallback2;
      this.unreachableCallback = unreachableCallback2;
   }

   public LockPickSettings(double doubleVal, boolean flag, Runnable task, Runnable task2, Runnable task3, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      if ((idx & 2) != 0) {
         flag = false;
      }

      if ((idx & 4) != 0) {
         task = null;
      }

      if ((idx & 8) != 0) {
         task2 = null;
      }

      if ((idx & 16) != 0) {
         task3 = null;
      }

      this(doubleVal, flag, task, task2, task3);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LockPickSettings)) {
         return false;
      } else {
         LockPickSettings lockPickSettings = (LockPickSettings)other;
         if (Double.compare(this.rotationDurationModifier, lockPickSettings.rotationDurationModifier) != 0) {
            return false;
         } else if (this.sneak != lockPickSettings.sneak) {
            return false;
         } else if (!Objects.equals(this.callback, lockPickSettings.callback)) {
            return false;
         } else {
            return (Objects.equals(this.failCallback, lockPickSettings.failCallback)) && (Objects.equals(this.unreachableCallback, lockPickSettings.unreachableCallback));
         }
      }
   }

   @Override
   public String toString() {
      Runnable unreachableCallback2 = this.unreachableCallback;
      Runnable failCallback2 = this.failCallback;
      Runnable callback2 = this.callback;
      boolean sneak2 = this.sneak;
      double rotationDurationModifier2 = this.rotationDurationModifier;
      return "LockPickSettings(rotationDurationModifier="
         + rotationDurationModifier2
         + ", sneak="
         + sneak2
         + ", callback="
         + callback2
         + ", failCallback="
         + failCallback2
         + ", unreachableCallback="
         + unreachableCallback2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.rotationDurationModifier);
      idx = idx * 31 + Boolean.hashCode(this.sneak);
      idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
      idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      return idx * 31 + (this.unreachableCallback == null ? 0 : this.unreachableCallback.hashCode());
   }

   public final Runnable getCallback() {
      return this.callback;
   }

   public final Runnable getFailCallback() {
      return this.failCallback;
   }

   public final Runnable getUnreachableCallback() {
      return this.unreachableCallback;
   }

   public final double getRotationDurationModifier() {
      return this.rotationDurationModifier;
   }
}
