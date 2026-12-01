package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.ranges.IntRange;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
public final class LivingCaveZoneCache {
   public static final LivingCaveZoneCache INSTANCE = new LivingCaveZoneCache();
   public static final LivingCaveZoneCache.ZoneState CAVE_ZONE;
   public static final LivingCaveZoneCache.ZoneState STILLNESS_ZONE;
   public static final List COMBINED_BOUNDARY_WALLS;
   public static final long FULL_CACHE_TTL = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final long PARTIAL_CACHE_TTL = DurationKt.toDuration(1, DurationUnit.SECONDS);

   public final List getCOMBINED_BOUNDARY_WALLS() {
      return COMBINED_BOUNDARY_WALLS;
   }

   private LivingCaveZoneCache.ZoneState getZoneState(LivingMetalZone livingMetalZone) {
      return livingMetalZone == LivingMetalZone.CAVE ? CAVE_ZONE : STILLNESS_ZONE;
   }

   public final List getZoneBoundaryWalls(LivingMetalZone livingMetalZone) {
      return this.getZoneState(livingMetalZone).getBoundaryWalls();
   }

   public final LivingMetalZone getCurrentZoneByY() {
      return MinecraftAccessor.getPlayer().getY() < 56.0 ? LivingMetalZone.STILLNESS : LivingMetalZone.CAVE;
   }

   public final boolean isPlayerStandingInZone(LivingMetalZone livingMetalZone) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = player.blockPosition();
         if (pos != null) {
            BlockPos pos2 = pos;
            Iterable intRange = new IntRange(0, 3);
            boolean flag;
            if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
               flag = false;
            } else {
               Iterator it = intRange.iterator();

               flag = false;
               while (it.hasNext()) {

                  int idx = ((IntIterator)it).nextInt();
                  if (INSTANCE.isFloorBlockInZone(pos2.below(idx), livingMetalZone)) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      }

      return false;
   }

   public final List getActiveZones() {
      if (!LivingMetalSnakeMacroFeature.INSTANCE.getStillness()) {
         return CollectionsKt.listOf(LivingMetalZone.CAVE);
      } else {
         LivingMetalZone currentZoneByY = this.getCurrentZoneByY();
         List list;
         if (LivingCaveFloorNavigator.COMPANION.isCAVEEnum(currentZoneByY.getLivingMetalZone())) {
            LivingMetalZone[] livingMetalZones = new LivingMetalZone[]{currentZoneByY, currentZoneByY.getLivingMetalZone()};
            list = CollectionsKt.listOf(livingMetalZones);
         } else {
            list = CollectionsKt.listOf(currentZoneByY);
         }

         return list;
      }
   }

   public final boolean isFloorBlockInZone(BlockPos pos, LivingMetalZone livingMetalZone) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         LivingCaveZoneCache.ZoneState zoneState = this.getZoneState(livingMetalZone);
         TimeMark lastScanTime = zoneState.getLastScanTime();
         Duration duration = lastScanTime != null ? KotlinStdlib.durationBox(KotlinStdlib.timeMarkElapsedNow(lastScanTime)) : null;
         if (duration == null
            || zoneState.getCachedLevel() != level2
            || KotlinStdlib.durationCompare(KotlinStdlib.durationUnbox(duration), zoneState.getCachedFloorBlocks().size() < 500 ? PARTIAL_CACHE_TTL : FULL_CACHE_TTL)
               > 0) {
            this.rebuildZoneFloorCache(level2, zoneState);
         }

         return zoneState.getCachedFloorBlocks().contains(pos);
      }
   }

   public final LivingMetalZone findReachableZoneForBlock(BlockPos pos, double doubleVal) {
      Iterable activeZones = this.getActiveZones();
      Iterator it = activeZones.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            LivingMetalZone livingMetalZone = (LivingMetalZone)item;
            if (!INSTANCE.isBlockReachableFromZone(pos, doubleVal, livingMetalZone)) {
               continue;
            }

            obj = item;
            break;
         }

      return (LivingMetalZone)obj;
   }

   public final boolean isBlockReachableFromZone(BlockPos pos, double doubleVal, LivingMetalZone livingMetalZone) {
      AABB bounds = new AABB(pos);
      int idx = (int)Math.ceil(doubleVal) + 1;
      BlockPos pos2 = pos.offset(-idx, -idx - 2, -idx);

      for (BlockPos pos3 : BlockPos.betweenClosed(pos2, pos.offset(idx, idx, idx))) {
         if (this.isFloorBlockInZone(pos3, livingMetalZone)) {
            Vec3 vec = new Vec3((double)pos3.getX() + 0.5, (double)pos3.getY() + 1.0 + 1.62, (double)pos3.getZ() + 0.5);
            if (bounds.distanceToSqr(vec) <= doubleVal * doubleVal) {
               return true;
            }
         }
      }

      return false;
   }

   private void rebuildZoneFloorCache(Level level, LivingCaveZoneCache.ZoneState zoneState) {
      long val = KotlinStdlib.monotonicMarkNow();
      HashSet set = new HashSet();
      ArrayDeque arrayDeque = new ArrayDeque();

      for (BlockPos pos : ((Iterable<BlockPos>)(zoneState.getSeedPositions()))) {
         if (this.getWalkableSurfaceY(level, pos) != null && set.add(pos)) {
            arrayDeque.add(pos);
         }
      }

      while (!arrayDeque.isEmpty() && set.size() < 20000) {
         BlockPos pos2 = (BlockPos)arrayDeque.removeFirst();
         Double walkableSurfaceY = this.getWalkableSurfaceY(level, pos2);
         if (walkableSurfaceY != null) {
            double value = walkableSurfaceY;

            for (Direction direction : Plane.HORIZONTAL) {
               BlockPos pos3 = this.findStepNeighbor(level, pos2, value, direction);
               if (pos3 != null) {
                  BlockPos pos4 = pos3;
                  if (this.isInsideZoneBounds(zoneState, pos4) && set.add(pos4)) {
                     arrayDeque.add(pos4);
                  }
               }
            }
         }
      }

      if (set.size() != zoneState.getCachedFloorBlocks().size()) {
         String macroName = LivingMetalSnakeMacroFeature.INSTANCE.getMacroName();
         String label = zoneState.getZone().getLabel();
         int count = set.size();
         long val2 = KotlinStdlib.durationInWholeMillis(KotlinStdlib.valueTimeMarkElapsedNow(val));
         int idx = count;
         NebulaChatLogger.logText(macroName, label + " floor: " + idx + " blocks in " + val2 + " ms");
      }

      zoneState.setCachedFloorBlocks(set);
      zoneState.setLastScanTime(
         KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow())
      );
      zoneState.setCachedLevel(level);
   }

   private BlockPos findStepNeighbor(Level level, BlockPos pos, double doubleVal, Direction direction) {
      BlockPos pos2 = pos.relative(direction).above();
      if (!this.isPassableHeadroom(level, pos2)) {
         Double walkableSurfaceY = this.getWalkableSurfaceY(level, pos2);
         if (walkableSurfaceY != null) {
            double value = walkableSurfaceY;
            if (value - doubleVal > 1.25) {
               return null;
            } else {
               return value - doubleVal > 0.6 && !this.isPassableHeadroom(level, pos.above(3)) ? null : pos2;
            }
         } else {
            return null;
         }
      } else if (!this.isPassableHeadroom(level, pos2.above())) {
         return null;
      } else {
         for (int i = 1; i < 6; i++) {
            BlockPos pos3 = pos2.below(i);
            if (!this.isPassableHeadroom(level, pos3)) {
               return INSTANCE.getWalkableSurfaceY(level, pos3) != null ? pos3 : null;
            }
         }

         return null;
      }
   }

   private Double getWalkableSurfaceY(Level level, BlockPos pos) {
      BlockState blockState = level.getBlockState(pos);
      if (!(blockState.getBlock() instanceof FenceBlock) && !(blockState.getBlock() instanceof WallBlock) && !LivingCaveSnakesFeature.INSTANCE.canBlock(blockState.getBlock())) {
         VoxelShape collisionShape = blockState.getCollisionShape(level, pos);
         if (collisionShape.isEmpty()) {
            return null;
         } else {
            double value = collisionShape.max(Axis.Y);
            return !(value > 1.0) && this.isPassableHeadroom(level, pos.above()) && this.isPassableHeadroom(level, pos.above(2)) ? (double)pos.getY() + value : null;
         }
      } else {
         return null;
      }
   }

   private boolean isPassableHeadroom(Level level, BlockPos pos) {
      BlockState blockState = level.getBlockState(pos);
      return LivingCaveSnakesFeature.INSTANCE.canBlock(blockState.getBlock()) || blockState.getCollisionShape(level, pos).isEmpty();
   }

   private boolean isInsideZoneBounds(LivingCaveZoneCache.ZoneState zoneState, BlockPos pos) {
      return zoneState.getBounds().contains((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5);
   }

   private List buildOutsideExclusionWalls(AABB bounds) {
      SpatialRegion.Box[] boxs = new SpatialRegion.Box[]{
         new SpatialRegion.Box(new AABB(-3.0E7, -3.0E7, -3.0E7, bounds.minX, 3.0E7, 3.0E7)),
         new SpatialRegion.Box(new AABB(bounds.maxX, -3.0E7, -3.0E7, 3.0E7, 3.0E7, 3.0E7)),
         new SpatialRegion.Box(new AABB(bounds.minX, -3.0E7, -3.0E7, bounds.maxX, bounds.minY, 3.0E7)),
         new SpatialRegion.Box(new AABB(bounds.minX, bounds.maxY, -3.0E7, bounds.maxX, 3.0E7, 3.0E7)),
         new SpatialRegion.Box(new AABB(bounds.minX, bounds.minY, -3.0E7, bounds.maxX, bounds.maxY, bounds.minZ)),
         new SpatialRegion.Box(new AABB(bounds.minX, bounds.minY, bounds.maxZ, bounds.maxX, bounds.maxY, 3.0E7))
      };
      return CollectionsKt.listOf(boxs);
   }

   public static final List accessBuildOutsideExclusionWalls(LivingCaveZoneCache livingCaveZoneCache, AABB bounds) {
      return livingCaveZoneCache.buildOutsideExclusionWalls(bounds);
   }

   static {
      LivingMetalZone CAVE = LivingMetalZone.CAVE;
      AABB bounds = new AABB(-10.0, 60.0, -222.0, 52.0, 79.0, -146.0);
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(12, 70, -157), new BlockPos(25, 70, -168), new BlockPos(45, 60, -202)
      };
      CAVE_ZONE = new LivingCaveZoneCache.ZoneState(CAVE, bounds, CollectionsKt.listOf(posArr));
      CAVE = LivingMetalZone.STILLNESS;
      bounds = new AABB(-33.0, 43.0, -225.0, 61.0, 56.0, -170.0);
      posArr = new BlockPos[]{
         new BlockPos(14, 46, -197), new BlockPos(-16, 44, -205), new BlockPos(58, 45, -193)
      };
      STILLNESS_ZONE = new LivingCaveZoneCache.ZoneState(CAVE, bounds, CollectionsKt.listOf(posArr));
      COMBINED_BOUNDARY_WALLS = INSTANCE.buildOutsideExclusionWalls(CAVE_ZONE.getBounds().minmax(STILLNESS_ZONE.getBounds()));
   }

   public static final class ZoneState {
      public final LivingMetalZone zone;
      public final AABB bounds;
      public final List seedPositions;
      public final List boundaryWalls;
      public Set cachedFloorBlocks;
      public TimeMark lastScanTime;
      public Level cachedLevel;

      public ZoneState(LivingMetalZone zone2, AABB bounds2, List seedPositions2) {
         this.zone = zone2;
         this.bounds = bounds2;
         this.seedPositions = seedPositions2;
         this.boundaryWalls = LivingCaveZoneCache.accessBuildOutsideExclusionWalls(LivingCaveZoneCache.INSTANCE, this.bounds);
         this.cachedFloorBlocks = SetsKt.emptySet();
      }

      public final LivingMetalZone getZone() {
         return this.zone;
      }

      public final AABB getBounds() {
         return this.bounds;
      }

      public final List getSeedPositions() {
         return this.seedPositions;
      }

      public final List getBoundaryWalls() {
         return this.boundaryWalls;
      }

      public final Set getCachedFloorBlocks() {
         return this.cachedFloorBlocks;
      }

      public final void setCachedFloorBlocks(Set cachedFloorBlocks2) {
         this.cachedFloorBlocks = cachedFloorBlocks2;
      }

      public final TimeMark getLastScanTime() {
         return this.lastScanTime;
      }

      public final void setLastScanTime(TimeMark lastScanTime2) {
         this.lastScanTime = lastScanTime2;
      }

      public final Level getCachedLevel() {
         return this.cachedLevel;
      }

      public final void setCachedLevel(Level cachedLevel2) {
         this.cachedLevel = cachedLevel2;
      }
   }
}
