package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;

public final class BlockArea {
   public final int minX;
   public final int minY;
   public final int minZ;
   public final int maxX;
   public final int maxY;
   public final int maxZ;

   public BlockArea(int minX2, int minY2, int minZ2, int maxX2, int maxY2, int maxZ2) {
      this.minX = minX2;
      this.minY = minY2;
      this.minZ = minZ2;
      this.maxX = maxX2;
      this.maxY = maxY2;
      this.maxZ = maxZ2;
   }

   public final int getMinX() {
      return this.minX;
   }

   public final int getMinY() {
      return this.minY;
   }

   public final int getMinZ() {
      return this.minZ;
   }

   public final int getMaxX() {
      return this.maxX;
   }

   public final int getMaxY() {
      return this.maxY;
   }

   public final int getMaxZ() {
      return this.maxZ;
   }

   public final boolean contains(int idx, int index, int offset) {
      int minX2 = this.minX;
      if ((idx <= this.maxX) && (minX2 <= idx)) {
         minX2 = this.minY;
         if ((index <= this.maxY) && (minX2 <= index)) {
            minX2 = this.minZ;
            if ((offset <= this.maxZ) && (minX2 <= offset)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public String toString() {
      int maxZ2 = this.maxZ;
      int maxY2 = this.maxY;
      int maxX2 = this.maxX;
      int minZ2 = this.minZ;
      int minY2 = this.minY;
      int minX2 = this.minX;
      return "Area(minX=" + minX2 + ", minY=" + minY2 + ", minZ=" + minZ2 + ", maxX=" + maxX2 + ", maxY=" + maxY2 + ", maxZ=" + maxZ2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.minX);
      idx = idx * 31 + Integer.hashCode(this.minY);
      idx = idx * 31 + Integer.hashCode(this.minZ);
      idx = idx * 31 + Integer.hashCode(this.maxX);
      idx = idx * 31 + Integer.hashCode(this.maxY);
      return idx * 31 + Integer.hashCode(this.maxZ);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BlockArea)) {
         return false;
      } else {
         BlockArea blockArea = (BlockArea)other;
         if (this.minX != blockArea.minX) {
            return false;
         } else if (this.minY != blockArea.minY) {
            return false;
         } else if (this.minZ != blockArea.minZ) {
            return false;
         } else if (this.maxX != blockArea.maxX) {
            return false;
         } else {
            return !(this.maxY != blockArea.maxY) && (this.maxZ == blockArea.maxZ);
         }
      }
   }
}
