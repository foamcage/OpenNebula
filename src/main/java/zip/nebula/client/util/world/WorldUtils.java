package zip.nebula.client.util.world;

import kotlin.ranges.RangesKt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.player.MinecraftAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class WorldUtils {


   public static final Vec3 bottomCenterOf(BlockPos pos) {
      return Vec3.upFromBottomCenterOf(pos, 0.0);
   }

   public static final BlockState getLoadedBlockState(BlockPos pos) {
      return MinecraftAccessor.getLevel().getBlockState(pos);
   }

   public static final double horizontalDistance(Vec3 vec, Vec3 vec2) {
      double value = vec2.x - vec.x;
      double value2 = vec2.z - vec.z;
      return Math.hypot(value, value2);
   }

   public static final double distanceFromCorner(BlockPos pos, Vec3 vec) {
      double value = vec.x - (double)pos.getX();
      double value2 = vec.y - (double)pos.getY();
      double value3 = vec.z - (double)pos.getZ();
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public static final Vec3 offsetFromCorner(BlockPos pos, double doubleVal, double doubleVal2, double doubleVal3) {
      return Vec3.atLowerCornerWithOffset(pos, doubleVal, doubleVal2, doubleVal3);
   }

   public static final double blockDistance(BlockPos pos, BlockPos pos2) {
      double value = (double)(pos2.getX() - pos.getX());
      double value2 = (double)(pos2.getY() - pos.getY());
      double value3 = (double)(pos2.getZ() - pos.getZ());
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public static final BlockState getBlockStateOrCached(BlockPos pos) {
      return !MinecraftAccessor.getLevel().isLoaded(pos) ? getCachedBlockState(pos) : getLoadedBlockState(pos);
   }

   public static final Vec3 centerOf(BlockPos pos) {
      return Vec3.upFromBottomCenterOf(pos, 0.5);
   }

   public static boolean isFlowEnabled() {
      return true;
   }

   private static final double nearestBound(double doubleVal, double doubleVal2, double doubleVal3) {
      return Math.abs(doubleVal - doubleVal2) <= Math.abs(doubleVal - doubleVal3) ? doubleVal2 : doubleVal3;
   }

   public static final Vec3 closestPointOnBlock(BlockPos pos, Vec3 vec) {
      double x = (double)pos.getX();
      double value = x + 1.0;
      double z = (double)pos.getZ();
      double value2 = z + 1.0;
      double value3 = RangesKt.coerceIn(vec.x, x, value);
      double value4 = RangesKt.coerceIn(vec.z, z, value2);
      double x2 = vec.x;
      boolean flag = !(x <= x2) || (!(x2 <= value));
      double z2 = vec.z;
      boolean matched = !(z <= z2) || (!(z2 <= value2));
      boolean matched2 = flag && matched
         ? distanceOutsideRange(vec.x, x, value) <= distanceOutsideRange(vec.z, z, value2)
         : ((flag) || ((!(matched) && (minDistanceToBounds(vec.x, x, value) <= minDistanceToBounds(vec.z, z, value2)))));
      if (matched2) {
         value3 = nearestBound(vec.x, x, value);
      } else {
         value4 = nearestBound(vec.z, z, value2);
      }

      return new Vec3(value3, (double)pos.getY(), value4);
   }

   public static final Vec3 topCenterOf(BlockPos pos) {
      return Vec3.upFromBottomCenterOf(pos, 1.0);
   }

   public static final double distanceToBlockCenter(Vec3 vec, BlockPos pos) {
      double value = (double)pos.getX() + 0.5 - vec.x;
      double value2 = (double)pos.getY() + 0.5 - vec.y;
      double value3 = (double)pos.getZ() + 0.5 - vec.z;
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   static {
   }


   public static final Vec3 lowerCornerOf(BlockPos pos) {
      return Vec3.atLowerCornerOf(pos);
   }

   public static final double distanceToBlockCorner(Vec3 vec, BlockPos pos) {
      double value = (double)pos.getX() - vec.x;
      double value2 = (double)pos.getY() - vec.y;
      double value3 = (double)pos.getZ() - vec.z;
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public static final BlockState getCachedBlockState(BlockPos pos) {
      BlockState blockState = PathfindingMapCache.INSTANCE.resolveBlockStateSerializer(pos);
      if (blockState == null) {
         blockState = Blocks.AIR.defaultBlockState();
      }

      return blockState;
   }

   private static final double distanceOutsideRange(double doubleVal, double doubleVal2, double doubleVal3) {
      return doubleVal < doubleVal2 ? doubleVal2 - doubleVal : (doubleVal > doubleVal3 ? doubleVal - doubleVal3 : 0.0);
   }

   public static final AABB boxAround(Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3) {
      return new AABB(vec.x - doubleVal, vec.y - doubleVal2, vec.z - doubleVal3, vec.x + doubleVal, vec.y + doubleVal2, vec.z + doubleVal3);
   }

   public static final double horizontalBlockDistance(BlockPos pos, BlockPos pos2) {
      int idx = pos2.getX() - pos.getX();
      int index = pos2.getZ() - pos.getZ();
      return Math.hypot((double)idx, (double)index);
   }

   public static final double distanceFromBlockCenter(BlockPos pos, Vec3 vec) {
      double value = vec.x - ((double)pos.getX() + 0.5);
      double value2 = vec.y - ((double)pos.getY() + 0.5);
      double value3 = vec.z - ((double)pos.getZ() + 0.5);
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public static final BlockPos toBlockPos(Vec3 vec) {
      return BlockPos.containing(vec);
   }

   public static final AABB cubeAround(Vec3 vec, double doubleVal) {
      return boxAround(vec, doubleVal, doubleVal, doubleVal);
   }

   private static final double minDistanceToBounds(double doubleVal, double doubleVal2, double doubleVal3) {
      return Math.min(Math.abs(doubleVal - doubleVal2), Math.abs(doubleVal - doubleVal3));
   }
}
