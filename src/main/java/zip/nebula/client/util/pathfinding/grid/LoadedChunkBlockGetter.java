package zip.nebula.client.util.pathfinding.grid;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
public final class LoadedChunkBlockGetter implements BlockGetter {
   public final Level world;

   public LoadedChunkBlockGetter(Level world2) {
      this.world = world2;
   }

   @Override
   public BlockState getBlockState(BlockPos pos) {
      if (this.world.isOutsideBuildHeight(pos)) {
         return Blocks.AIR.defaultBlockState();
      } else if (this.world.isLoaded(pos)) {
         return this.world.getBlockState(pos);
      } else {
         BlockState blockState = PathfindingMapCache.INSTANCE.resolveBlockStateSerializer(pos);
         if (blockState == null) {
            blockState = Blocks.AIR.defaultBlockState();
         }

         return blockState;
      }
   }

   @Override
   public FluidState getFluidState(BlockPos pos) {
      return this.getBlockState(pos).getFluidState();
   }

   @Override
   public BlockEntity getBlockEntity(BlockPos pos) {
      return this.world.isLoaded(pos) ? this.world.getBlockEntity(pos) : null;
   }

   @Override
   public int getHeight() {
      return this.world.getHeight();
   }

   @Override
   public int getMinY() {
      return this.world.getMinY();
   }
}
