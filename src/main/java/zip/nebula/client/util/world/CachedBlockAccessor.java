package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunkSection;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class CachedBlockAccessor {
   public final Level level;
   public int cachedChunkX;
   public int cachedChunkZ;
   public int cachedSectionY;
   public LevelChunkSection cachedSection;
   public PathfindingMapCache.CompactSectionPalette cachedSnapshotSection;
   public final MutableBlockPos scratchPos;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public CachedBlockAccessor(Level level2) {
      this.level = level2;
      this.cachedChunkX = Integer.MIN_VALUE;
      this.cachedChunkZ = Integer.MIN_VALUE;
      this.cachedSectionY = Integer.MIN_VALUE;
      this.scratchPos = new MutableBlockPos();
   }

   public final BlockState getBlockState(int idx, int offset, int step) {
      if (offset >= this.level.getMinY() && offset <= this.level.getMaxY()) {
         int index = idx >> 4;
         int index2 = step >> 4;
         int index3 = offset >> 4;
         if (index != this.cachedChunkX || index2 != this.cachedChunkZ || index3 != this.cachedSectionY) {
            this.cachedChunkX = index;
            this.cachedChunkZ = index2;
            this.cachedSectionY = index3;
            int sectionIndexFromSectionY = this.level.getSectionIndexFromSectionY(index3);
            this.scratchPos.set(idx, offset, step);
            if (this.level.isLoaded(this.scratchPos)) {
               this.cachedSection = this.level.getChunk(index, index2).getSection(sectionIndexFromSectionY);
               this.cachedSnapshotSection = null;
            } else {
               this.cachedSection = null;
               this.cachedSnapshotSection = PathfindingMapCache.INSTANCE.resolveCompactSectionPalette(index, index2, index3);
            }
         }

         LevelChunkSection cachedSection2 = this.cachedSection;
         if (cachedSection2 != null) {
            return cachedSection2.getBlockState(idx & 15, offset & 15, step & 15);
         } else {
            if (this.cachedSnapshotSection != null) {
               BlockState blockState = this.cachedSnapshotSection.resolveBlockStateSerializer(idx, offset, step);
               if (blockState != null) {
                  return blockState;
               }
            }

            return Blocks.AIR.defaultBlockState();
         }
      } else {
         return Blocks.AIR.defaultBlockState();
      }
   }
}
