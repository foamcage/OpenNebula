package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
public final class SurfaceInfo {
   public final BlockPos block;
   public final double top;
   public final int flags;
   public final Vec3 feet;

   public SurfaceInfo(BlockPos block2, double top2, int flags2, Vec3 feet2) {
      this.block = block2;
      this.top = top2;
      this.flags = flags2;
      this.feet = feet2;
   }

   public final BlockPos getBlock() {
      return this.block;
   }

   public final double getTop() {
      return this.top;
   }

   public final int getFlags() {
      return this.flags;
   }

   public final Vec3 getFeet() {
      return this.feet;
   }

   @Override
   public String toString() {
      Vec3 feet2 = this.feet;
      int flags2 = this.flags;
      double top2 = this.top;
      BlockPos block2 = this.block;
      return "SurfaceInfo(block=" + block2 + ", top=" + top2 + ", flags=" + flags2 + ", feet=" + feet2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.block.hashCode();
      idx = idx * 31 + Double.hashCode(this.top);
      idx = idx * 31 + Integer.hashCode(this.flags);
      return idx * 31 + this.feet.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SurfaceInfo)) {
         return false;
      } else {
         SurfaceInfo surfaceInfo = (SurfaceInfo)other;
         if (!Objects.equals(this.block, surfaceInfo.block)) {
            return false;
         } else if (Double.compare(this.top, surfaceInfo.top) != 0) {
            return false;
         } else {
            return !(this.flags != surfaceInfo.flags) && (Objects.equals(this.feet, surfaceInfo.feet));
         }
      }
   }
}
