package zip.nebula.client.util.pathfinding.walk;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.engine.StaticSpatialTarget;
public final class WalkProgress {
   public int pathIndex;
   public int lookIndex;
   public final StaticSpatialTarget pathTarget;
   public final long rotationSeed;

   public WalkProgress(int pathIndex2, int lookIndex2, StaticSpatialTarget pathTarget2, long rotationSeed2) {
      this.pathIndex = pathIndex2;
      this.lookIndex = lookIndex2;
      this.pathTarget = pathTarget2;
      this.rotationSeed = rotationSeed2;
   }

   public WalkProgress(int idx, int lookIndex, StaticSpatialTarget staticSpatialTarget, long longVal, int defaultMask, DefaultConstructorMarker defaultMarker) {
      if ((defaultMask & 1) != 0) {
         idx = 0;
      }

      if ((defaultMask & 2) != 0) {
         lookIndex = 0;
      }

      if ((defaultMask & 8) != 0) {
         longVal = System.nanoTime();
      }

      this(idx, lookIndex, staticSpatialTarget, longVal);
   }

   public final int getPathIndex() {
      return this.pathIndex;
   }

   public final void setPathIndex(int pathIndex2) {
      this.pathIndex = pathIndex2;
   }

   public final int getLookIndex() {
      return this.lookIndex;
   }

   public final void setLookIndex(int lookIndex2) {
      this.lookIndex = lookIndex2;
   }

   public final StaticSpatialTarget getPathTarget() {
      return this.pathTarget;
   }

   public final long getRotationSeed() {
      return this.rotationSeed;
   }

   public final WalkProgress copy(int idx, int lookIndex, StaticSpatialTarget staticSpatialTarget, long longVal) {
      return new WalkProgress(idx, lookIndex, staticSpatialTarget, longVal);
   }

   public static WalkProgress copyWithDefaults(WalkProgress walkProgress, int idx, int lookIndex, StaticSpatialTarget staticSpatialTarget, long longVal, int defaultMask, Object obj) {
      if ((defaultMask & 1) != 0) {
         idx = walkProgress.pathIndex;
      }

      if ((defaultMask & 2) != 0) {
         lookIndex = walkProgress.lookIndex;
      }

      if ((defaultMask & 4) != 0) {
         staticSpatialTarget = walkProgress.pathTarget;
      }

      if ((defaultMask & 8) != 0) {
         longVal = walkProgress.rotationSeed;
      }

      return walkProgress.copy(idx, lookIndex, staticSpatialTarget, longVal);
   }

   @Override
   public String toString() {
      long rotationSeed2 = this.rotationSeed;
      StaticSpatialTarget pathTarget2 = this.pathTarget;
      int lookIndex2 = this.lookIndex;
      int pathIndex2 = this.pathIndex;
      return "WalkProgress(pathIndex=" + pathIndex2 + ", lookIndex=" + lookIndex2 + ", pathTarget=" + pathTarget2 + ", rotationSeed=" + rotationSeed2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.pathIndex);
      idx = idx * 31 + Integer.hashCode(this.lookIndex);
      idx = idx * 31 + (this.pathTarget == null ? 0 : this.pathTarget.hashCode());
      return idx * 31 + Long.hashCode(this.rotationSeed);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WalkProgress)) {
         return false;
      } else {
         WalkProgress walkProgress = (WalkProgress)other;
         if (this.pathIndex != walkProgress.pathIndex) {
            return false;
         } else if (this.lookIndex != walkProgress.lookIndex) {
            return false;
         } else {
            return (Objects.equals(this.pathTarget, walkProgress.pathTarget)) && (this.rotationSeed == walkProgress.rotationSeed);
         }
      }
   }

   public WalkProgress(StaticSpatialTarget staticSpatialTarget) {
      this(0, 0, staticSpatialTarget, 0L, 11, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
