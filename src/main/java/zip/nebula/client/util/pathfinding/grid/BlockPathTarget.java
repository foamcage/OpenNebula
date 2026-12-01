package zip.nebula.client.util.pathfinding.grid;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.engine.StaticSpatialTarget;
public final class BlockPathTarget implements StaticSpatialTarget {
   public final BlockPos blockPos;
   public final Vec3 centerPosition;

   @Override
   public Vec3 getTargetPosition() {
      return this.centerPosition;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public BlockPathTarget(BlockPos blockPos2) {
      this.blockPos = blockPos2;
      this.centerPosition = WorldUtils.topCenterOf(this.blockPos);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BlockPathTarget)) {
         return false;
      } else {
         BlockPathTarget blockPathTarget = (BlockPathTarget)other;
         return Objects.equals(this.blockPos, blockPathTarget.blockPos);
      }
   }

   @Override
   public String toString() {
      return "BlockPathTarget(blockPos=" + this.blockPos + ")";
   }

   @Override
   public int hashCode() {
      return this.blockPos.hashCode();
   }
}
