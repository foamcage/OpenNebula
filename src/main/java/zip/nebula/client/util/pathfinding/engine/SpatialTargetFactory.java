package zip.nebula.client.util.pathfinding.engine;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
public final class SpatialTargetFactory {

   public static final BlockPathTarget fromBlockPos(BlockPos pos) {
      return new BlockPathTarget(pos);
   }



   public static final EntityFollowGoal fromEntity(Entity entity) {
      return new EntityFollowGoal(entity);
   }

   public static final VecPathTarget fromVec3(Vec3 vec) {
      return new VecPathTarget(vec);
   }
}
