package zip.nebula.client.util.pathfinding.etherwarp;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.core.BlockPos;
public final class EtherwarpWaypoint {
   public final BlockPos target;
   public final float yaw;
   public final float pitch;
   public final int depth;

   public EtherwarpWaypoint(BlockPos target2, float yaw2, float pitch2, int depth2) {
      this.target = target2;
      this.yaw = yaw2;
      this.pitch = pitch2;
      this.depth = depth2;
   }

   public final BlockPos getTarget() {
      return this.target;
   }

   @Override
   public String toString() {
      int depth2 = this.depth;
      float pitch2 = this.pitch;
      float yaw2 = this.yaw;
      BlockPos target2 = this.target;
      return "EtherwarpWaypoint(target=" + target2 + ", yaw=" + yaw2 + ", pitch=" + pitch2 + ", depth=" + depth2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.target.hashCode();
      idx = idx * 31 + Float.hashCode(this.yaw);
      idx = idx * 31 + Float.hashCode(this.pitch);
      return idx * 31 + Integer.hashCode(this.depth);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EtherwarpWaypoint)) {
         return false;
      } else {
         EtherwarpWaypoint etherwarpWaypoint = (EtherwarpWaypoint)other;
         if (!Objects.equals(this.target, etherwarpWaypoint.target)) {
            return false;
         } else if (Float.compare(this.yaw, etherwarpWaypoint.yaw) != 0) {
            return false;
         } else {
            return !(Float.compare(this.pitch, etherwarpWaypoint.pitch) != 0) && (this.depth == etherwarpWaypoint.depth);
         }
      }
   }
}
