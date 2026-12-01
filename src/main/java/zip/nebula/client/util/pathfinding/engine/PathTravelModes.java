package zip.nebula.client.util.pathfinding.engine;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class PathTravelModes {
   public final boolean walk;
   public final boolean fly;
   public final boolean etherwarp;
   public final boolean aotv;
   public final boolean walkAtEnd;
   public final boolean warpAtEnd;
   public final int bitmask;

   public final boolean isWalkOnly() {
      return this.walk && !this.fly && !this.etherwarp && !this.aotv && !this.warpAtEnd;
   }

   public final boolean isEtherwarp() {
      return this.etherwarp;
   }

   public final boolean isAotv() {
      return this.aotv;
   }

   public final boolean isWalk() {
      return this.walk;
   }

   public static PathTravelModes copyWithDefaults(
      PathTravelModes pathTravelModes, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         flag = pathTravelModes.walk;
      }

      if ((idx & 2) != 0) {
         flag2 = pathTravelModes.fly;
      }

      if ((idx & 4) != 0) {
         flag3 = pathTravelModes.etherwarp;
      }

      if ((idx & 8) != 0) {
         flag4 = pathTravelModes.aotv;
      }

      if ((idx & 16) != 0) {
         flag5 = pathTravelModes.walkAtEnd;
      }

      if ((idx & 32) != 0) {
         flag6 = pathTravelModes.warpAtEnd;
      }

      return pathTravelModes.copy(flag, flag2, flag3, flag4, flag5, flag6);
   }

   public PathTravelModes() {
      this(false, false, false, false, false, false, 63, null);
   }

   public PathTravelModes(boolean walk2, boolean fly2, boolean etherwarp2, boolean aotv2, boolean walkAtEnd2, boolean warpAtEnd2) {
      this.walk = walk2;
      this.fly = fly2;
      this.etherwarp = etherwarp2;
      this.aotv = aotv2;
      this.walkAtEnd = walkAtEnd2;
      this.warpAtEnd = warpAtEnd2;
      this.bitmask = (this.walk ? 1 : 0)
         | (this.fly ? 2 : 0)
         | (this.etherwarp ? 4 : 0)
         | (this.aotv ? 8 : 0)
         | (this.walkAtEnd ? 16 : 0)
         | (this.warpAtEnd ? 32 : 0);
   }

   public PathTravelModes(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      if ((idx & 2) != 0) {
         flag2 = false;
      }

      if ((idx & 4) != 0) {
         flag3 = false;
      }

      if ((idx & 8) != 0) {
         flag4 = false;
      }

      if ((idx & 16) != 0) {
         flag5 = false;
      }

      if ((idx & 32) != 0) {
         flag6 = false;
      }

      this(flag, flag2, flag3, flag4, flag5, flag6);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PathTravelModes)) {
         return false;
      } else {
         PathTravelModes pathTravelModes = (PathTravelModes)other;
         if (this.walk != pathTravelModes.walk) {
            return false;
         } else if (this.fly != pathTravelModes.fly) {
            return false;
         } else if (this.etherwarp != pathTravelModes.etherwarp) {
            return false;
         } else if (this.aotv != pathTravelModes.aotv) {
            return false;
         } else {
            return !(this.walkAtEnd != pathTravelModes.walkAtEnd) && (this.warpAtEnd == pathTravelModes.warpAtEnd);
         }
      }
   }

   @Override
   public String toString() {
      boolean warpAtEnd2 = this.warpAtEnd;
      boolean walkAtEnd2 = this.walkAtEnd;
      boolean aotv2 = this.aotv;
      boolean etherwarp2 = this.etherwarp;
      boolean fly2 = this.fly;
      boolean walk2 = this.walk;
      return "Modes(walk=" + walk2 + ", fly=" + fly2 + ", etherwarp=" + etherwarp2 + ", aotv=" + aotv2 + ", walkAtEnd=" + walkAtEnd2 + ", warpAtEnd=" + warpAtEnd2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.walk);
      idx = idx * 31 + Boolean.hashCode(this.fly);
      idx = idx * 31 + Boolean.hashCode(this.etherwarp);
      idx = idx * 31 + Boolean.hashCode(this.aotv);
      idx = idx * 31 + Boolean.hashCode(this.walkAtEnd);
      return idx * 31 + Boolean.hashCode(this.warpAtEnd);
   }

   public final boolean isWarpAtEnd() {
      return this.warpAtEnd;
   }

   public final boolean isFly() {
      return this.fly;
   }

   public final int getBitmask() {
      return this.bitmask;
   }

   public final boolean isWalkAtEnd() {
      return this.walkAtEnd;
   }

   public final PathTravelModes copy(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6) {
      return new PathTravelModes(flag, flag2, flag3, flag4, flag5, flag6);
   }

   public PathTravelModes(boolean flag, boolean flag2) {
      this(flag, false, flag2, false, false, false, 58, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public PathTravelModes(boolean flag) {
      this(false, false, false, flag, false, false, 55, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public PathTravelModes(boolean flag, boolean flag2, boolean flag3) {
      this(flag, false, false, flag2, flag3, false, 38, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public PathTravelModes(boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      this(flag, false, flag2, flag3, flag4, false, 34, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
