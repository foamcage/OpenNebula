package zip.nebula.client.util.world;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class PlayerSpatialUtil {
   public static final boolean isStandableBlock(BlockPos pos) {
      return isStandableBlockState(pos, WorldUtils.getBlockStateOrCached(pos));
   }

   public static final boolean isStandableBlockState(BlockPos pos, BlockState blockState) {
      VoxelShape collisionShape = blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos);
      if (collisionShape.isEmpty()) {
         return false;
      } else {
         double value = (double)pos.getY() + collisionShape.bounds().maxY;
         AABB bounds = new AABB(
            (double)pos.getX() + 0.5 - 0.3,
            value + 0.07,
            (double)pos.getZ() + 0.5 - 0.3,
            (double)pos.getX() + 0.5 + 0.3,
            value + 1.5 - 0.01,
            (double)pos.getZ() + 0.5 + 0.3
         );
         return MinecraftAccessor.getLevel().noCollision(MinecraftAccessor.getPlayer(), bounds);
      }
   }

   private static final AABB playerBoundingBoxAt(Vec3 vec) {
      return new AABB(vec.x - 0.3, vec.y, vec.z - 0.3, vec.x + 0.3, vec.y + 1.8, vec.z + 0.3);
   }

   public static final Vec3 offsetLeft(Vec3 vec, double doubleVal) {
      double value = Math.toRadians((double)(Rotation.COMPANION.resolveFactorSecondary(MinecraftAccessor.getPlayer().getYRot()) + (float)90));
      return new Vec3(vec.x + Math.sin(value) * doubleVal, vec.y, vec.z + Math.cos(value) * doubleVal);
   }

   public static Vec3 offsetLeftDefault(Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      return offsetLeft(vec, doubleVal);
   }

   public static final Vec3 offsetRight(Vec3 vec, double doubleVal) {
      double value = Math.toRadians((double)(Rotation.COMPANION.resolveFactorSecondary(MinecraftAccessor.getPlayer().getYRot()) - (float)90));
      return new Vec3(vec.x + Math.sin(value) * doubleVal, vec.y, vec.z + Math.cos(value) * doubleVal);
   }

   public static Vec3 offsetRightDefault(Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      return offsetRight(vec, doubleVal);
   }

   public static final Vec3 offsetForward(Vec3 vec, double doubleVal) {
      double value = Math.toRadians((double)Rotation.COMPANION.resolveFactorSecondary(MinecraftAccessor.getPlayer().getYRot()));
      return new Vec3(vec.x + Math.sin(value) * doubleVal, vec.y, vec.z + Math.cos(value) * doubleVal);
   }

   public static Vec3 offsetForwardDefault(Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      return offsetForward(vec, doubleVal);
   }

   public static final Vec3 offsetBackward(Vec3 vec, double doubleVal) {
      double value = Math.toRadians((double)(Rotation.COMPANION.resolveFactorSecondary(MinecraftAccessor.getPlayer().getYRot()) + (float)180));
      return new Vec3(vec.x + Math.sin(value) * doubleVal, vec.y, vec.z + Math.cos(value) * doubleVal);
   }

   public static Vec3 offsetBackwardDefault(Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 1.0;
      }

      return offsetBackward(vec, doubleVal);
   }

   public static final boolean isLeftClear(Vec3 vec, double doubleVal, float floatVal) {
      double value = Math.toRadians((double)(floatVal + (float)90));
      Vec3 vec2 = new Vec3(vec.x + Math.sin(value) * doubleVal, vec.y, vec.z + Math.cos(value) * doubleVal);
      AABB bounds = playerBoundingBoxAt(vec2);
      return MinecraftAccessor.getLevel().noCollision(MinecraftAccessor.getPlayer(), bounds);
   }

   public static final boolean isRightClear(Vec3 vec, double doubleVal, float floatVal) {
      double value = Math.toRadians((double)(floatVal - (float)90));
      Vec3 vec2 = new Vec3(vec.x + Math.sin(value) * doubleVal, vec.y, vec.z + Math.cos(value) * doubleVal);
      AABB bounds = playerBoundingBoxAt(vec2);
      return MinecraftAccessor.getLevel().noCollision(MinecraftAccessor.getPlayer(), bounds);
   }

   public static final boolean isForwardClear(Vec3 vec, double doubleVal, float floatVal) {
      double value = Math.toRadians((double)floatVal);
      Vec3 vec2 = new Vec3(vec.x + Math.sin(value) * doubleVal, vec.y, vec.z + Math.cos(value) * doubleVal);
      AABB bounds = playerBoundingBoxAt(vec2);
      return MinecraftAccessor.getLevel().noCollision(MinecraftAccessor.getPlayer(), bounds);
   }
}
