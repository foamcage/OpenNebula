package zip.nebula.client.feature.farming.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import java.util.Set;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
public final class FarmingRouteLane {
   public final int index;
   public final FarmingNode from;
   public final FarmingNode to;
   public final Vec3 start;
   public final Vec3 end;
   public final FarmSegmentType kind;
   public final Set laneBlocks;

   public FarmingRouteLane(int index2, FarmingNode from2, FarmingNode to2, Vec3 start2, Vec3 end2, FarmSegmentType kind2, Set laneBlocks2) {
      this.index = index2;
      this.from = from2;
      this.to = to2;
      this.start = start2;
      this.end = end2;
      this.kind = kind2;
      this.laneBlocks = laneBlocks2;
   }

   public final int getIndex() {
      return this.index;
   }

   public final FarmingNode getFrom() {
      return this.from;
   }

   public final FarmingNode getTo() {
      return this.to;
   }

   public final Vec3 getStart() {
      return this.start;
   }

   public final Vec3 getEnd() {
      return this.end;
   }

   public final FarmSegmentType getKind() {
      return this.kind;
   }

   public final Set getLaneBlocks() {
      return this.laneBlocks;
   }

   public final double resolveDistanceForVec(Vec3 vec) {
      Vec3 vec2 = this.end.subtract(this.start);
      double value = vec2.lengthSqr();
      return value <= 1.0E-6 ? 0.0 : vec.subtract(this.start).dot(vec2) / value;
   }

   public final double resolveDistanceForVecPrimary(Vec3 vec) {
      return vec.distanceTo(this.start.lerp(this.end, RangesKt.coerceIn(this.resolveDistanceForVec(vec), 0.0, 1.0)));
   }

   public final double resolveDistanceForVecSecondary(Vec3 vec) {
      double value = this.end.x - this.start.x;
      double value2 = this.end.z - this.start.z;
      double value3 = value * value + value2 * value2;
      double value4 = value3 <= 1.0E-6 ? 0.0 : RangesKt.coerceIn(((vec.x - this.start.x) * value + (vec.z - this.start.z) * value2) / value3, 0.0, 1.0);
      double value5 = vec.x - (this.start.x + value * value4);
      double value6 = value5 * value5;
      value5 = vec.z - (this.start.z + value2 * value4);
      double value7 = value6;
      double value8 = value5 * value5;
      double value9 = Math.sqrt(value7 + value8);
      return value9 + Math.abs(vec.y - ((double)this.from.getPos().getY() + 1.0)) * 0.75;
   }

   @Override
   public String toString() {
      Set laneBlocks2 = this.laneBlocks;
      FarmSegmentType kind2 = this.kind;
      Vec3 end2 = this.end;
      Vec3 start2 = this.start;
      FarmingNode to2 = this.to;
      FarmingNode from2 = this.from;
      int index2 = this.index;
      return "FarmingRouteLane(index="
         + index2
         + ", from="
         + from2
         + ", to="
         + to2
         + ", start="
         + start2
         + ", end="
         + end2
         + ", kind="
         + kind2
         + ", laneBlocks="
         + laneBlocks2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.index);
      idx = idx * 31 + this.from.hashCode();
      idx = idx * 31 + this.to.hashCode();
      idx = idx * 31 + this.start.hashCode();
      idx = idx * 31 + this.end.hashCode();
      idx = idx * 31 + this.kind.hashCode();
      return idx * 31 + this.laneBlocks.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmingRouteLane)) {
         return false;
      } else {
         FarmingRouteLane farmingRouteLane = (FarmingRouteLane)other;
         if (this.index != farmingRouteLane.index) {
            return false;
         } else if (!Objects.equals(this.from, farmingRouteLane.from)) {
            return false;
         } else if (!Objects.equals(this.to, farmingRouteLane.to)) {
            return false;
         } else if (!Objects.equals(this.start, farmingRouteLane.start)) {
            return false;
         } else if (!Objects.equals(this.end, farmingRouteLane.end)) {
            return false;
         } else {
            return !(this.kind != farmingRouteLane.kind) && (Objects.equals(this.laneBlocks, farmingRouteLane.laneBlocks));
         }
      }
   }
}
