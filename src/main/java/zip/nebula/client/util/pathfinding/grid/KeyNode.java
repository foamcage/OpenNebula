package zip.nebula.client.util.pathfinding.grid;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
public final class KeyNode {
   public double x;
   public double y;
   public double z;
   public List key;
   public final List region;
   public double topBound;
   public final boolean isClimbable;
   public final boolean isLiquidlike;
   public final boolean isLiquid;
   public final boolean isEdge;
   public final boolean isSneak;

   public KeyNode(
      double x2, double y2, double z2, List key2, List region2, double topBound2, boolean isClimbable2, boolean isLiquidlike2, boolean isLiquid2, boolean isEdge2, boolean isSneak2
   ) {
      this.x = x2;
      this.y = y2;
      this.z = z2;
      this.key = key2;
      this.region = region2;
      this.topBound = topBound2;
      this.isClimbable = isClimbable2;
      this.isLiquidlike = isLiquidlike2;
      this.isLiquid = isLiquid2;
      this.isEdge = isEdge2;
      this.isSneak = isSneak2;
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

   public final boolean isClimbable() {
      return this.isClimbable;
   }

   public final boolean isLiquidlike() {
      return this.isLiquidlike;
   }

   public final boolean isLiquid() {
      return this.isLiquid;
   }

   public final boolean isEdge() {
      return this.isEdge;
   }

   public final boolean isSneak() {
      return this.isSneak;
   }

   public final Vec3 createPosition() {
      return new Vec3(this.x, this.y, this.z);
   }

   public final double resolveDistance(KeyNode keyNode) {
      double value = this.x - keyNode.x;
      double value2 = this.y - keyNode.y;
      double value3 = this.z - keyNode.z;
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public final KeyNode resolvePosition(Vec3 vec) {
      return copyWithDefaults(this, vec.x, vec.y, vec.z, null, null, 0.0, false, false, false, false, false, 2040, null);
   }

   public final KeyNode copy(
      double doubleVal, double doubleVal2, double doubleVal3, List list, List list2, double doubleVal4, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5
   ) {
      return new KeyNode(doubleVal, doubleVal2, doubleVal3, list, list2, doubleVal4, flag, flag2, flag3, flag4, flag5);
   }

   public static KeyNode copyWithDefaults(
      KeyNode keyNode,
      double doubleVal,
      double doubleVal2,
      double doubleVal3,
      List list,
      List list2,
      double doubleVal4,
      boolean flag,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      int idx,
      Object obj
   ) {
      if ((idx & 1) != 0) {
         doubleVal = keyNode.x;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = keyNode.y;
      }

      if ((idx & 4) != 0) {
         doubleVal3 = keyNode.z;
      }

      if ((idx & 8) != 0) {
         list = keyNode.key;
      }

      if ((idx & 16) != 0) {
         list2 = keyNode.region;
      }

      if ((idx & 32) != 0) {
         doubleVal4 = keyNode.topBound;
      }

      if ((idx & 64) != 0) {
         flag = keyNode.isClimbable;
      }

      if ((idx & 128) != 0) {
         flag2 = keyNode.isLiquidlike;
      }

      if ((idx & 256) != 0) {
         flag3 = keyNode.isLiquid;
      }

      if ((idx & 512) != 0) {
         flag4 = keyNode.isEdge;
      }

      if ((idx & 1024) != 0) {
         flag5 = keyNode.isSneak;
      }

      return keyNode.copy(doubleVal, doubleVal2, doubleVal3, list, list2, doubleVal4, flag, flag2, flag3, flag4, flag5);
   }

   @Override
   public String toString() {
      boolean isSneak2 = this.isSneak;
      boolean isEdge2 = this.isEdge;
      boolean isLiquid2 = this.isLiquid;
      boolean isLiquidlike2 = this.isLiquidlike;
      boolean isClimbable2 = this.isClimbable;
      double topBound2 = this.topBound;
      List region2 = this.region;
      List key2 = this.key;
      double z2 = this.z;
      double y2 = this.y;
      double x2 = this.x;
      return "KeyNode(x="
         + x2
         + ", y="
         + y2
         + ", z="
         + z2
         + ", key="
         + key2
         + ", region="
         + region2
         + ", topBound="
         + topBound2
         + ", isClimbable="
         + isClimbable2
         + ", isLiquidlike="
         + isLiquidlike2
         + ", isLiquid="
         + isLiquid2
         + ", isEdge="
         + isEdge2
         + ", isSneak="
         + isSneak2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.x);
      idx = idx * 31 + Double.hashCode(this.y);
      idx = idx * 31 + Double.hashCode(this.z);
      idx = idx * 31 + this.key.hashCode();
      idx = idx * 31 + this.region.hashCode();
      idx = idx * 31 + Double.hashCode(this.topBound);
      idx = idx * 31 + Boolean.hashCode(this.isClimbable);
      idx = idx * 31 + Boolean.hashCode(this.isLiquidlike);
      idx = idx * 31 + Boolean.hashCode(this.isLiquid);
      idx = idx * 31 + Boolean.hashCode(this.isEdge);
      return idx * 31 + Boolean.hashCode(this.isSneak);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof KeyNode)) {
         return false;
      } else {
         KeyNode keyNode = (KeyNode)other;
         if (Double.compare(this.x, keyNode.x) != 0) {
            return false;
         } else if (Double.compare(this.y, keyNode.y) != 0) {
            return false;
         } else if (Double.compare(this.z, keyNode.z) != 0) {
            return false;
         } else if (!Objects.equals(this.key, keyNode.key)) {
            return false;
         } else if (!Objects.equals(this.region, keyNode.region)) {
            return false;
         } else if (Double.compare(this.topBound, keyNode.topBound) != 0) {
            return false;
         } else if (this.isClimbable != keyNode.isClimbable) {
            return false;
         } else if (this.isLiquidlike != keyNode.isLiquidlike) {
            return false;
         } else if (this.isLiquid != keyNode.isLiquid) {
            return false;
         } else {
            return !(this.isEdge != keyNode.isEdge) && (this.isSneak == keyNode.isSneak);
         }
      }
   }

}
