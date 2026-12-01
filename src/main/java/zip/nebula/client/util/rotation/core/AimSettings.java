package zip.nebula.client.util.rotation.core;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class AimSettings {
   public final double durationModifier;
   public final boolean critical;
   public final boolean hold;
   public final RotationTargetKind debugTargetType;
   public final Runnable onFailed;
   public final Runnable onSettled;
   public static final int COMPOSE_STABILITY;
   public static int guardToken;

   public static int getGuardSeed() {
      return 0;
   }

   public final Runnable getOnFailed() {
      return this.onFailed;
   }

   public final double getDurationModifier() {
      return this.durationModifier;
   }

   public static AimSettings copyWithDefaults(
      AimSettings aimSettings, double doubleVal, boolean flag, boolean flag2, RotationTargetKind rotationTargetKind, Runnable task, Runnable task2, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         doubleVal = aimSettings.durationModifier;
      }

      if ((idx & 2) != 0) {
         flag = aimSettings.critical;
      }

      if ((idx & 4) != 0) {
         flag2 = aimSettings.hold;
      }

      if ((idx & 8) != 0) {
         rotationTargetKind = aimSettings.debugTargetType;
      }

      if ((idx & 16) != 0) {
         task = aimSettings.onFailed;
      }

      if ((idx & 32) != 0) {
         task2 = aimSettings.onSettled;
      }

      return aimSettings.copy(doubleVal, flag, flag2, rotationTargetKind, task, task2);
   }

   public AimSettings() {
      this(0.0, false, false, null, null, null, 63, null);
   }

   public AimSettings(double durationModifier2, boolean critical2, boolean hold2, RotationTargetKind debugTargetType2, Runnable onFailed2, Runnable onSettled2) {
      this.durationModifier = durationModifier2;
      this.critical = critical2;
      this.hold = hold2;
      this.debugTargetType = debugTargetType2;
      this.onFailed = onFailed2;
      this.onSettled = onSettled2;
   }

   public AimSettings(double doubleVal, boolean flag, boolean flag2, RotationTargetKind rotationTargetKind, Runnable task, Runnable task2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      if ((idx & 2) != 0) {
         flag = false;
      }

      if ((idx & 4) != 0) {
         flag2 = true;
      }

      if ((idx & 8) != 0) {
         rotationTargetKind = RotationTargetKind.ROTATION;
      }

      if ((idx & 16) != 0) {
         task = null;
      }

      if ((idx & 32) != 0) {
         task2 = null;
      }

      this(doubleVal, flag, flag2, rotationTargetKind, task, task2);
   }

   static {
      if (getGuardToken() == 0) {
         setGuardToken(112);
      }

      COMPOSE_STABILITY = 8;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AimSettings)) {
         return false;
      } else {
         AimSettings aimSettings = (AimSettings)other;
         if (Double.compare(this.durationModifier, aimSettings.durationModifier) != 0) {
            return false;
         } else if (this.critical != aimSettings.critical) {
            return false;
         } else if (this.hold != aimSettings.hold) {
            return false;
         } else if (this.debugTargetType != aimSettings.debugTargetType) {
            return false;
         } else {
            return (Objects.equals(this.onFailed, aimSettings.onFailed)) && (Objects.equals(this.onSettled, aimSettings.onSettled));
         }
      }
   }

   @Override
   public String toString() {
      Runnable onSettled2 = this.onSettled;
      Runnable onFailed2 = this.onFailed;
      RotationTargetKind debugTargetType2 = this.debugTargetType;
      boolean hold2 = this.hold;
      boolean critical2 = this.critical;
      double durationModifier2 = this.durationModifier;
      return "AimSettings(durationModifier="
         + durationModifier2
         + ", critical="
         + critical2
         + ", hold="
         + hold2
         + ", debugTargetType="
         + debugTargetType2
         + ", onFailed="
         + onFailed2
         + ", onSettled="
         + onSettled2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.durationModifier);
      idx = idx * 31 + Boolean.hashCode(this.critical);
      idx = idx * 31 + Boolean.hashCode(this.hold);
      idx = idx * 31 + this.debugTargetType.hashCode();
      idx = idx * 31 + (this.onFailed == null ? 0 : this.onFailed.hashCode());
      return idx * 31 + (this.onSettled == null ? 0 : this.onSettled.hashCode());
   }

   public final boolean isCritical() {
      return this.critical;
   }

   public final AimSettings copy(double doubleVal, boolean flag, boolean flag2, RotationTargetKind rotationTargetKind, Runnable task, Runnable task2) {
      return new AimSettings(doubleVal, flag, flag2, rotationTargetKind, task, task2);
   }

   public final Runnable getOnSettled() {
      return this.onSettled;
   }

   public final RotationTargetKind getDebugTargetType() {
      return this.debugTargetType;
   }

   public static void setGuardToken(int idx) {
      guardToken = idx;
   }

   public final boolean isHold() {
      return this.hold;
   }

   public static int getGuardToken() {
      return guardToken;
   }

   public AimSettings(boolean flag, boolean flag2, Runnable task) {
      this(0.0, flag, flag2, (RotationTargetKind) null, task, (Runnable) null, 41, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal) {
      this(doubleVal, false, false, (RotationTargetKind) null, (Runnable) null, (Runnable) null, 62, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(boolean flag, Runnable task, Runnable task2) {
      this(0.0, false, flag, (RotationTargetKind) null, task, task2, 11, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, boolean flag) {
      this(doubleVal, false, flag, (RotationTargetKind) null, (Runnable) null, (Runnable) null, 58, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, boolean flag, Runnable task) {
      this(doubleVal, false, flag, (RotationTargetKind) null, task, (Runnable) null, 42, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, Runnable task) {
      this(doubleVal, false, false, (RotationTargetKind) null, task, (Runnable) null, 46, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, boolean flag, boolean flag2, Runnable task) {
      this(doubleVal, flag, flag2, (RotationTargetKind) null, task, (Runnable) null, 40, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(boolean flag) {
      this(0.0, false, flag, (RotationTargetKind) null, (Runnable) null, (Runnable) null, 59, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, boolean flag, Runnable task, Runnable task2) {
      this(doubleVal, false, flag, (RotationTargetKind) null, task, task2, 10, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(boolean flag, boolean flag2, Runnable task, Runnable task2) {
      this(0.0, flag, flag2, (RotationTargetKind) null, task, task2, 9, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, boolean flag, boolean flag2, Runnable task, Runnable task2) {
      this(doubleVal, flag, flag2, (RotationTargetKind) null, task, task2, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(boolean flag, Runnable task) {
      this(0.0, flag, false, (RotationTargetKind) null, task, (Runnable) null, 45, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, boolean flag, boolean flag2) {
      this(doubleVal, flag, flag2, (RotationTargetKind) null, (Runnable) null, (Runnable) null, 56, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(Runnable task) {
      this(0.0, false, false, (RotationTargetKind) null, task, (Runnable) null, 47, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, RotationTargetKind rotationTargetKind) {
      this(doubleVal, false, false, rotationTargetKind, (Runnable) null, (Runnable) null, 54, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AimSettings(double doubleVal, boolean flag, RotationTargetKind rotationTargetKind, Runnable task, Runnable task2) {
      this(doubleVal, false, flag, rotationTargetKind, task, task2, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
