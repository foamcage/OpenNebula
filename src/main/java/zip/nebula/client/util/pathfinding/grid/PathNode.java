package zip.nebula.client.util.pathfinding.grid;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class PathNode {
   public final double x;
   public final double y;
   public final double z;
   public final List key;
   public final double topBound;
   public final boolean isEdge;
   public final boolean isLiquid;
   public final boolean isClimbable;

   public PathNode(double x2, double y2, double z2, List key2, double topBound2, boolean isEdge2, boolean isLiquid2, boolean isClimbable2) {
      this.x = x2;
      this.y = y2;
      this.z = z2;
      this.key = key2;
      this.topBound = topBound2;
      this.isEdge = isEdge2;
      this.isLiquid = isLiquid2;
      this.isClimbable = isClimbable2;
   }

   public final double getX() {
      return this.x;
   }

   public final double getY() {
      return this.y;
   }

   public final double getZ() {
      return this.z;
   }

   public final List getKey() {
      return this.key;
   }

   public final double getTopBound() {
      return this.topBound;
   }

   public final boolean isLiquid() {
      return this.isLiquid;
   }

   public final boolean isClimbable() {
      return this.isClimbable;
   }

   @Override
   public String toString() {
      boolean isClimbable2 = this.isClimbable;
      boolean isLiquid2 = this.isLiquid;
      boolean isEdge2 = this.isEdge;
      double topBound2 = this.topBound;
      List key2 = this.key;
      double z2 = this.z;
      double y2 = this.y;
      double x2 = this.x;
      return "PathNode(x="
         + x2
         + ", y="
         + y2
         + ", z="
         + z2
         + ", key="
         + key2
         + ", topBound="
         + topBound2
         + ", isEdge="
         + isEdge2
         + ", isLiquid="
         + isLiquid2
         + ", isClimbable="
         + isClimbable2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.x);
      idx = idx * 31 + Double.hashCode(this.y);
      idx = idx * 31 + Double.hashCode(this.z);
      idx = idx * 31 + this.key.hashCode();
      idx = idx * 31 + Double.hashCode(this.topBound);
      idx = idx * 31 + Boolean.hashCode(this.isEdge);
      idx = idx * 31 + Boolean.hashCode(this.isLiquid);
      return idx * 31 + Boolean.hashCode(this.isClimbable);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PathNode)) {
         return false;
      } else {
         PathNode pathNode = (PathNode)other;
         if (Double.compare(this.x, pathNode.x) != 0) {
            return false;
         } else if (Double.compare(this.y, pathNode.y) != 0) {
            return false;
         } else if (Double.compare(this.z, pathNode.z) != 0) {
            return false;
         } else if (!Objects.equals(this.key, pathNode.key)) {
            return false;
         } else if (Double.compare(this.topBound, pathNode.topBound) != 0) {
            return false;
         } else if (this.isEdge != pathNode.isEdge) {
            return false;
         } else {
            return !(this.isLiquid != pathNode.isLiquid) && (this.isClimbable == pathNode.isClimbable);
         }
      }
   }
}
