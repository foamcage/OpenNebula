package zip.nebula.client.util.math;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
public interface SpatialRegion {
   SpatialRegion.Factory FACTORY = SpatialRegion.Factory.INSTANCE;

   boolean containsPoint(Vec3 vec);

   default boolean containsBlock(BlockPos pos) {
      return this.containsPoint(Vec3.atBottomCenterOf(pos));
   }

   public static final class Sphere implements SpatialRegion {
      public final Vec3 center;
      public final double radius;

      @Override
      public boolean containsPoint(Vec3 vec) {
         return vec.distanceToSqr(this.center) <= this.radius * this.radius;
      }

      public final Vec3 getCenter() {
         return this.center;
      }


      public Sphere(Vec3 center2, double radius2) {
         this.center = center2;
         this.radius = radius2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SpatialRegion.Sphere)) {
            return false;
         } else {
            SpatialRegion.Sphere sphere = (SpatialRegion.Sphere)other;
            return (Objects.equals(this.center, sphere.center)) && (Double.compare(this.radius, sphere.radius) == 0);
         }
      }

      @Override
      public String toString() {
         double radius2 = this.radius;
         Vec3 center2 = this.center;
         return "Sphere(center=" + center2 + ", radius=" + radius2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.center.hashCode();
         return idx * 31 + Double.hashCode(this.radius);
      }

      public final double getRadius() {
         return this.radius;
      }
   }

   public static final class Box implements SpatialRegion {
      public final AABB box;

      @Override
      public boolean containsPoint(Vec3 vec) {
         return this.box.contains(vec);
      }


      public final AABB getBox() {
         return this.box;
      }

      public Box(AABB box2) {
         this.box = box2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SpatialRegion.Box)) {
            return false;
         } else {
            SpatialRegion.Box box2 = (SpatialRegion.Box)other;
            return Objects.equals(this.box, box2.box);
         }
      }

      @Override
      public String toString() {
         return "Box(box=" + this.box + ")";
      }

      @Override
      public int hashCode() {
         return this.box.hashCode();
      }
   }

   public static final class Factory {
      public static final SpatialRegion.Factory INSTANCE = new SpatialRegion.Factory();
      public static final Set SUPPORTED_ISLANDS;
      public static final Lazy DEFAULT_EXCLUSION_REGIONS = LazyKt.lazy(((kotlin.jvm.functions.Function0) SpatialRegion.Factory::buildDefaultExclusionRegions));

      public final SpatialRegion sphereAroundBlock(BlockPos pos, double doubleVal) {
         return new SpatialRegion.Sphere(Vec3.atCenterOf(pos), doubleVal);
      }

      public final SpatialRegion boxBetweenBlocks(BlockPos pos, BlockPos pos2) {
         return new SpatialRegion.Box(AABB.encapsulatingFullBlocks(pos, pos2));
      }

      public final List getActiveExclusionRegions() {
         SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
         if (!SUPPORTED_ISLANDS.contains(entry)) {
            return CollectionsKt.emptyList();
         } else {
            WorldCachingHudFeature.ChunkBounds chunkBounds = (WorldCachingHudFeature.ChunkBounds)WorldCachingHudFeature.INSTANCE.getENTRIES_BY_KEY().get(entry);
            if (chunkBounds == null) {
               return CollectionsKt.emptyList();
            } else {
               WorldCachingHudFeature.ChunkBounds chunkBounds2 = chunkBounds;
               double value = (double)chunkBounds2.getMinChunkX() * 16.0;
               double value2 = (double)chunkBounds2.getMinChunkZ() * 16.0;
               double value3 = (double)(chunkBounds2.getMaxChunkX() + 1) * 16.0;
               double value4 = (double)(chunkBounds2.getMaxChunkZ() + 1) * 16.0;
               SpatialRegion.Box[] boxs = new SpatialRegion.Box[]{
                  new SpatialRegion.Box(new AABB(-3.0E7, -3.0E7, -3.0E7, value, 3.0E7, 3.0E7)),
                  new SpatialRegion.Box(new AABB(value3, -3.0E7, -3.0E7, 3.0E7, 3.0E7, 3.0E7)),
                  new SpatialRegion.Box(new AABB(value, -3.0E7, -3.0E7, value3, 3.0E7, value2)),
                  new SpatialRegion.Box(new AABB(value, -3.0E7, value4, value3, 3.0E7, 3.0E7))
               };
               return CollectionsKt.listOf(boxs);
            }
         }
      }

      private List getDefaultExclusionRegions() {
         Lazy lazy = DEFAULT_EXCLUSION_REGIONS;
         return (List)lazy.getValue();
      }

      public static final List buildDefaultExclusionRegions() {
         SpatialRegion[] spatialRegions = new SpatialRegion[]{
            INSTANCE.boxBetweenBlocks(new BlockPos(-741, 101, 81), new BlockPos(-738, 102, 84)),
            INSTANCE.boxBetweenBlocks(new BlockPos(-730, 99, 89), new BlockPos(-727, 100, 90)),
            INSTANCE.boxBetweenBlocks(new BlockPos(-722, 96, 135), new BlockPos(-719, 97, 136)),
            INSTANCE.boxBetweenBlocks(new BlockPos(-539, 107, -31), new BlockPos(-538, 109, -28)),
            INSTANCE.boxBetweenBlocks(new BlockPos(-490, 115, -42), new BlockPos(-489, 117, -39)),
            INSTANCE.boxBetweenBlocks(new BlockPos(-463, 121, -30), new BlockPos(-461, 122, -28))
         };
         return CollectionsKt.listOf(spatialRegions);
      }

      static {
         SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[]{SkyBlockProfileTracker.Stage.GALATEA, SkyBlockProfileTracker.Stage.TORRHUS_CANYON};
         SUPPORTED_ISLANDS = SetsKt.setOf(stages);
      }

      public final List getIslandExclusionRegions() {
         return SUPPORTED_ISLANDS.contains(SkyBlockProfileTracker.INSTANCE.getEntry()) ? this.getDefaultExclusionRegions() : CollectionsKt.emptyList();
      }
   }
}
