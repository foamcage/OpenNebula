package zip.nebula.client.util.rotation.core;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.RotationSampler;
public final class RotationSettings {
   public final double durationModifier;
   public final boolean isEntity;
   public final boolean critical;
   public final RotationTargetKind debugTargetType;
   public final RotationSampler path;
   public final Runnable onFailed;
   public final Runnable callback;

   public final Runnable getCallback() {
      return this.callback;
   }

   public static RotationSettings copyWithDefaults(
      RotationSettings rotationSettings,
      double doubleVal,
      boolean flag,
      boolean flag2,
      RotationTargetKind rotationTargetKind,
      RotationSampler rotationSampler,
      Runnable task,
      Runnable task2,
      int idx,
      Object obj
   ) {
      if ((idx & 1) != 0) {
         doubleVal = rotationSettings.durationModifier;
      }

      if ((idx & 2) != 0) {
         flag = rotationSettings.isEntity;
      }

      if ((idx & 4) != 0) {
         flag2 = rotationSettings.critical;
      }

      if ((idx & 8) != 0) {
         rotationTargetKind = rotationSettings.debugTargetType;
      }

      if ((idx & 16) != 0) {
         rotationSampler = rotationSettings.path;
      }

      if ((idx & 32) != 0) {
         task = rotationSettings.onFailed;
      }

      if ((idx & 64) != 0) {
         task2 = rotationSettings.callback;
      }

      return rotationSettings.copy(doubleVal, flag, flag2, rotationTargetKind, rotationSampler, task, task2);
   }

   public final double getDurationModifier() {
      return this.durationModifier;
   }

   public final RotationSettings copy(double doubleVal, boolean flag, boolean flag2, RotationTargetKind rotationTargetKind, RotationSampler rotationSampler, Runnable task, Runnable task2) {
      return new RotationSettings(doubleVal, flag, flag2, rotationTargetKind, rotationSampler, task, task2);
   }

   public final Runnable getOnFailed() {
      return this.onFailed;
   }

   public final boolean isCritical() {
      return this.critical;
   }

   public final RotationSampler getPath() {
      return this.path;
   }

   public RotationSettings(double durationModifier2, boolean isEntity2, boolean critical2, RotationTargetKind debugTargetType2, RotationSampler path2, Runnable onFailed2, Runnable callback2) {
      this.durationModifier = durationModifier2;
      this.isEntity = isEntity2;
      this.critical = critical2;
      this.debugTargetType = debugTargetType2;
      this.path = path2;
      this.onFailed = onFailed2;
      this.callback = callback2;
   }

   public RotationSettings() {
      this(0.0, false, false, null, null, null, null, 127, null);
   }

   public RotationSettings(
      double doubleVal,
      boolean flag,
      boolean flag2,
      RotationTargetKind rotationTargetKind,
      RotationSampler rotationSampler,
      Runnable task,
      Runnable task2,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      if ((idx & 2) != 0) {
         flag = false;
      }

      if ((idx & 4) != 0) {
         flag2 = false;
      }

      if ((idx & 8) != 0) {
         rotationTargetKind = RotationTargetKind.ROTATION;
      }

      if ((idx & 16) != 0) {
         rotationSampler = null;
      }

      if ((idx & 32) != 0) {
         task = null;
      }

      if ((idx & 64) != 0) {
         task2 = null;
      }

      this(doubleVal, flag, flag2, rotationTargetKind, rotationSampler, task, task2);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RotationSettings)) {
         return false;
      } else {
         RotationSettings rotationSettings = (RotationSettings)other;
         if (Double.compare(this.durationModifier, rotationSettings.durationModifier) != 0) {
            return false;
         } else if (this.isEntity != rotationSettings.isEntity) {
            return false;
         } else if (this.critical != rotationSettings.critical) {
            return false;
         } else if (this.debugTargetType != rotationSettings.debugTargetType) {
            return false;
         } else if (!Objects.equals(this.path, rotationSettings.path)) {
            return false;
         } else {
            return (Objects.equals(this.onFailed, rotationSettings.onFailed)) && (Objects.equals(this.callback, rotationSettings.callback));
         }
      }
   }

   @Override
   public String toString() {
      Runnable callback2 = this.callback;
      Runnable onFailed2 = this.onFailed;
      RotationSampler path2 = this.path;
      RotationTargetKind debugTargetType2 = this.debugTargetType;
      boolean critical2 = this.critical;
      boolean isEntity2 = this.isEntity;
      double durationModifier2 = this.durationModifier;
      return "RotationSettings(durationModifier="
         + durationModifier2
         + ", isEntity="
         + isEntity2
         + ", critical="
         + critical2
         + ", debugTargetType="
         + debugTargetType2
         + ", path="
         + path2
         + ", onFailed="
         + onFailed2
         + ", callback="
         + callback2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.durationModifier);
      idx = idx * 31 + Boolean.hashCode(this.isEntity);
      idx = idx * 31 + Boolean.hashCode(this.critical);
      idx = idx * 31 + this.debugTargetType.hashCode();
      idx = idx * 31 + (this.path == null ? 0 : this.path.hashCode());
      idx = idx * 31 + (this.onFailed == null ? 0 : this.onFailed.hashCode());
      return idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
   }

   public final boolean isEntity() {
      return this.isEntity;
   }

   public final RotationTargetKind getDebugTargetType() {
      return this.debugTargetType;
   }

   public RotationSettings(double doubleVal, boolean flag) {
      this(doubleVal, flag, false, (RotationTargetKind) null, (RotationSampler) null, (Runnable) null, (Runnable) null, 124, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RotationSettings(double doubleVal) {
      this(doubleVal, false, false, (RotationTargetKind) null, (RotationSampler) null, (Runnable) null, (Runnable) null, 126, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RotationSettings(boolean flag) {
      this(0.0, flag, false, (RotationTargetKind) null, (RotationSampler) null, (Runnable) null, (Runnable) null, 125, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RotationSettings(RotationSampler rotationSampler) {
      this(0.0, false, false, (RotationTargetKind) null, rotationSampler, (Runnable) null, (Runnable) null, 111, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
