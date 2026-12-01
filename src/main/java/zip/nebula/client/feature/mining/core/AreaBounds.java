package zip.nebula.client.feature.mining.core;

import net.minecraft.world.phys.Vec3;

public final class AreaBounds {
   public final int minX;
   public final int maxX;
   public final int minZ;
   public final int maxZ;

   public final boolean contains(Vec3 vec, double doubleVal) {
      return vec.x >= (double)this.minX + doubleVal
         && vec.x <= (double)this.maxX - doubleVal
         && vec.z >= (double)this.minZ + doubleVal
         && vec.z <= (double)this.maxZ - doubleVal;
   }

   public final int getMaxZ() {
      return this.maxZ;
   }

   public final int getMinX() {
      return this.minX;
   }

   public final int getMinZ() {
      return this.minZ;
   }

   public AreaBounds(int minX2, int maxX2, int minZ2, int maxZ2) {
      this.minX = minX2;
      this.maxX = maxX2;
      this.minZ = minZ2;
      this.maxZ = maxZ2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AreaBounds)) {
         return false;
      } else {
         AreaBounds areaBounds = (AreaBounds)other;
         if (this.minX != areaBounds.minX) {
            return false;
         } else if (this.maxX != areaBounds.maxX) {
            return false;
         } else {
            return !(this.minZ != areaBounds.minZ) && (this.maxZ == areaBounds.maxZ);
         }
      }
   }

   @Override
   public String toString() {
      int maxZ2 = this.maxZ;
      int minZ2 = this.minZ;
      int maxX2 = this.maxX;
      int minX2 = this.minX;
      return "AreaBounds(minX=" + minX2 + ", maxX=" + maxX2 + ", minZ=" + minZ2 + ", maxZ=" + maxZ2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.minX);
      idx = idx * 31 + Integer.hashCode(this.maxX);
      idx = idx * 31 + Integer.hashCode(this.minZ);
      return idx * 31 + Integer.hashCode(this.maxZ);
   }

   public static boolean containsDefault(AreaBounds areaBounds, Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = 0.0;
      }

      return areaBounds.contains(vec, doubleVal);
   }

   public final double getCenterX() {
      return (double)(this.minX + this.maxX) / 2.0;
   }

   public final int getMaxX() {
      return this.maxX;
   }

   public final double getCenterZ() {
      return (double)(this.minZ + this.maxZ) / 2.0;
   }
}
