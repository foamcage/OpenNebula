package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
public final class TerrainClearanceAnalyzer {
   public static final TerrainClearanceAnalyzer INSTANCE = new TerrainClearanceAnalyzer();
   public static final MutableBlockPos scratchPos = new MutableBlockPos();
   public static final HashMap groundHeightCache = new HashMap();
   public static final HashMap opennessCache = new HashMap();
   public static final HashMap nearestDropCache = new HashMap();
   public static final HashMap escapeClearanceCache = new HashMap();

   public final void clearCaches() {
      groundHeightCache.clear();
      opennessCache.clear();
      nearestDropCache.clear();
      escapeClearanceCache.clear();
   }

   public final void invalidateNear(BlockPos pos) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (pos.distToCenterSqr(player2.position()) <= 1600.0) {
            this.clearCaches();
         }
      }
   }

   public final Double getStandableY(double doubleVal, double doubleVal2, double doubleVal3) {
      TerrainClearanceAnalyzer.Cell cell = new TerrainClearanceAnalyzer.Cell((int)Math.floor(doubleVal), (int)Math.floor(doubleVal2), (int)Math.floor(doubleVal3 * (double)8), 0);
      Map map = groundHeightCache;
      Object obj = map.get(cell);
      Object item;
      if (obj == null) {
         item = INSTANCE.scanGroundSurfaceY(cell.getX(), cell.getZ(), doubleVal3);
         Double value = item != null ? ((java.lang.Double)(item)) : Double.NaN;
         map.put(cell, value);
         item = value;
      } else {
         item = obj;
      }

      Object item2 = item;
      double value2 = ((Number)item2).doubleValue();
      return (Double)(!Double.isNaN(value2) ? item2 : null);
   }

   public final double getOpennessRatio(double doubleVal, double doubleVal2, double doubleVal3) {
      Map map = opennessCache;
      TerrainClearanceAnalyzer.Cell cell = this.makeCellKey(doubleVal, doubleVal2, doubleVal3, 0);
      Object obj = map.get(cell);
      Object item;
      if (obj == null) {
         Iterable iterable = RangesKt.until(0, 16);
         int idx;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            idx = 0;
         } else {
            int index = 0;
            Iterator it = iterable.iterator();

            while (it.hasNext()) {
               int index2 = ((IntIterator)it).nextInt();
               if (INSTANCE.probeSector(doubleVal, doubleVal2, doubleVal3, index2, 5.0).getOutcome() == TerrainClearanceAnalyzer.RayOutcome.OPEN) {
                  if (++index < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            idx = index;
         }

         Double value = (double)idx / 16.0;
         map.put(cell, value);
         item = value;
      } else {
         item = obj;
      }

      return ((Number)item).doubleValue();
   }

   public final double getNearestDropDistance(double doubleVal, double doubleVal2, double doubleVal3) {
      Map map = nearestDropCache;
      TerrainClearanceAnalyzer.Cell cell = this.makeCellKey(doubleVal, doubleVal2, doubleVal3, 0);
      Object obj = map.get(cell);
      Object item;
      if (obj == null) {
         Iterator it = RangesKt.until(0, 16).iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         }

         int idx = ((IntIterator)it).nextInt();
         TerrainClearanceAnalyzer.RayProbeResult rayProbeResult = INSTANCE.probeSector(doubleVal, doubleVal2, doubleVal3, idx, 2.0);
         double value = rayProbeResult.getOutcome() == TerrainClearanceAnalyzer.RayOutcome.DROP ? rayProbeResult.getDistance() : 2.0;

         while (it.hasNext()) {
            int index = ((IntIterator)it).nextInt();
            TerrainClearanceAnalyzer.RayProbeResult rayProbeResult2 = INSTANCE.probeSector(doubleVal, doubleVal2, doubleVal3, index, 2.0);
            double value2 = rayProbeResult2.getOutcome() == TerrainClearanceAnalyzer.RayOutcome.DROP ? rayProbeResult2.getDistance() : 2.0;
            value = Math.min(value, value2);
         }

         Double value3 = value;
         map.put(cell, value3);
         item = value3;
      } else {
         item = obj;
      }

      return ((Number)item).doubleValue();
   }

   public final double getEscapeClearance(double doubleVal, double doubleVal2, double doubleVal3, Vec3 vec) {
      int idx = (MathKt.roundToInt(Math.atan2(doubleVal2 - vec.z, doubleVal - vec.x) / (Math.PI / 8)) % 16 + 16) % 16;
      Map map = escapeClearanceCache;
      TerrainClearanceAnalyzer.Cell cell = this.makeCellKey(doubleVal, doubleVal2, doubleVal3, idx);
      Object obj = map.get(cell);
      Object item;
      if (obj == null) {
         Iterator it = RangesKt.step(new IntRange(-2, 2), 2).iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         }

         int index = ((IntIterator)it).nextInt();
         TerrainClearanceAnalyzer.RayProbeResult rayProbeResult = INSTANCE.probeSector(doubleVal, doubleVal2, doubleVal3, idx + index, 6.0);
         double value = rayProbeResult.getOutcome() == TerrainClearanceAnalyzer.RayOutcome.OPEN ? 6.0 : RangesKt.coerceAtLeast(rayProbeResult.getDistance() - 0.5, 0.0);

         while (it.hasNext()) {
            int index2 = ((IntIterator)it).nextInt();
            TerrainClearanceAnalyzer.RayProbeResult rayProbeResult2 = INSTANCE.probeSector(doubleVal, doubleVal2, doubleVal3, idx + index2, 6.0);
            double value2 = rayProbeResult2.getOutcome() == TerrainClearanceAnalyzer.RayOutcome.OPEN ? 6.0 : RangesKt.coerceAtLeast(rayProbeResult2.getDistance() - 0.5, 0.0);
            value = Math.max(value, value2);
         }

         Double value3 = value;
         map.put(cell, value3);
         item = value3;
      } else {
         item = obj;
      }

      return ((Number)item).doubleValue();
   }

   public final double getFootprintHeadroom(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      IntRange intRange = new IntRange((int)Math.floor(doubleVal - 0.3), (int)Math.floor(doubleVal + 0.3 - 1.0E-6));
      IntRange intRange2 = new IntRange((int)Math.floor(doubleVal2 - 0.3), (int)Math.floor(doubleVal2 + 0.3 - 1.0E-6));
      Iterator it = intRange.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         int idx = ((IntIterator)it).nextInt();
         Iterator it2 = intRange2.iterator();
         if (!it2.hasNext()) {
            throw new NoSuchElementException();
         } else {
            int index = ((IntIterator)it2).nextInt();
            double value = INSTANCE.measureColumnHeadroom(idx, index, doubleVal3, doubleVal4);

            while (it2.hasNext()) {
               int index2 = ((IntIterator)it2).nextInt();
               double value2 = INSTANCE.measureColumnHeadroom(idx, index2, doubleVal3, doubleVal4);
               value = Math.min(value, value2);
            }

            double value3 = value;

            while (it.hasNext()) {
               int index3 = ((IntIterator)it).nextInt();
               Iterator it3 = intRange2.iterator();
               if (!it3.hasNext()) {
                  throw new NoSuchElementException();
               }

               int index4 = ((IntIterator)it3).nextInt();
               double value4 = INSTANCE.measureColumnHeadroom(index3, index4, doubleVal3, doubleVal4);

               while (it3.hasNext()) {
                  int index5 = ((IntIterator)it3).nextInt();
                  double value5 = INSTANCE.measureColumnHeadroom(index3, index5, doubleVal3, doubleVal4);
                  value4 = Math.min(value4, value5);
               }

               value3 = Math.min(value3, value4);
            }

            return value3;
         }
      }
   }

   public final TerrainClearanceAnalyzer.RayProbeResult probeRay(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      double value = Math.cos(doubleVal4);
      double value2 = Math.sin(doubleVal4);
      double value3 = doubleVal3;

      for (double value4 = 0.5; value4 <= doubleVal5 + 1.0E-6; value4 += 0.5) {
         double value5 = doubleVal + value * value4;
         double value6 = doubleVal2 + value2 * value4;
         Double value7 = this.findStepSurfaceY(value5, value6, value3, 1.25, 1.25);
         if (value7 != null) {
            value3 = value7;
         } else {
            Double value8 = this.findStepSurfaceY(value5, value6, value3, 0.0, 2.0);
            if (value8 == null || value3 - value8 >= 2.0) {
               return new TerrainClearanceAnalyzer.RayProbeResult(
                  value8 != null || !this.isSolidAt(value5, value3 + 0.5, value6) && !this.isSolidAt(value5, value3 + 1.5, value6)
                     ? TerrainClearanceAnalyzer.RayOutcome.DROP
                     : TerrainClearanceAnalyzer.RayOutcome.WALL,
                  value4
               );
            }

            value3 = value8;
         }
      }

      return new TerrainClearanceAnalyzer.RayProbeResult(TerrainClearanceAnalyzer.RayOutcome.OPEN, doubleVal5);
   }

   private Double findStepSurfaceY(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      int idx = (int)Math.floor(doubleVal);
      int index = (int)Math.floor(doubleVal2);
      int index2 = (int)Math.floor(doubleVal3 + doubleVal4);
      int index3 = (int)Math.floor(doubleVal3 - doubleVal5);
      for (; index2 >= index3; index2--) {
            Double blockTopY = this.getBlockTopY(idx, index2, index);
            if (blockTopY != null) {
               double value = blockTopY;
               if (!(value > doubleVal3 + doubleVal4 + 1.0E-6)) {
                  Double value2 = value;
                  double value3 = value2.doubleValue();
                  return INSTANCE.measureColumnHeadroom(idx, index, value3, 1.5) >= 1.5 ? value2 : null;
               }
            }

                  }

      return null;
   }

   private TerrainClearanceAnalyzer.RayProbeResult probeSector(double doubleVal, double doubleVal2, double doubleVal3, int idx, double doubleVal4) {
      return this.probeRay(Math.floor(doubleVal) + 0.5, Math.floor(doubleVal2) + 0.5, doubleVal3, (double)idx * (Math.PI / 8), doubleVal4);
   }

   private Double scanGroundSurfaceY(int idx, int offset, double doubleVal) {
      int index = (int)Math.floor(doubleVal + 1.0 + 1.0E-6);
      int index2 = (int)Math.floor(doubleVal) - 30;
      for (; index >= index2; index--) {
            Double blockTopY = this.getBlockTopY(idx, index, offset);
            if (blockTopY != null) {
               double value = blockTopY;
               if (value > doubleVal + 1.0 + 1.0E-6) {
                  return null;
               }

               Double value2 = value;
               double value3 = value2.doubleValue();
               return INSTANCE.measureColumnHeadroom(idx, offset, value3, 2.9) >= 2.9 ? value2 : null;
            }

                  }

      return null;
   }

   private double measureColumnHeadroom(int idx, int offset, double doubleVal, double doubleVal2) {
      int index = (int)Math.floor(doubleVal);
      int index2 = (int)Math.floor(doubleVal + doubleVal2);
      for (; index <= index2; index++) {
            scratchPos.set(idx, index, offset);
            VoxelShape collisionShape = MinecraftAccessor.getLevel()
               .getBlockState(scratchPos)
               .getCollisionShape(MinecraftAccessor.getLevel(), scratchPos);
            if (!collisionShape.isEmpty() && !((double)index + collisionShape.max(Axis.Y) <= doubleVal + 1.0E-6)) {
               return RangesKt.coerceIn((double)index + collisionShape.min(Axis.Y) - doubleVal, 0.0, doubleVal2);
            }

      }

      return doubleVal2;
   }

   private Double getBlockTopY(int idx, int index, int offset) {
      scratchPos.set(idx, index, offset);
      if (!MinecraftAccessor.getLevel().isLoaded(scratchPos)) {
         return null;
      } else {
         VoxelShape collisionShape = MinecraftAccessor.getLevel()
            .getBlockState(scratchPos)
            .getCollisionShape(MinecraftAccessor.getLevel(), scratchPos);
         return collisionShape.isEmpty() ? null : (double)index + collisionShape.max(Axis.Y);
      }
   }

   private boolean isSolidAt(double doubleVal, double doubleVal2, double doubleVal3) {
      scratchPos.set((int)Math.floor(doubleVal), (int)Math.floor(doubleVal2), (int)Math.floor(doubleVal3));
      return !MinecraftAccessor.getLevel()
         .getBlockState(scratchPos)
         .getCollisionShape(MinecraftAccessor.getLevel(), scratchPos)
         .isEmpty();
   }

   private TerrainClearanceAnalyzer.Cell makeCellKey(double doubleVal, double doubleVal2, double doubleVal3, int idx) {
      return new TerrainClearanceAnalyzer.Cell((int)Math.floor(doubleVal), (int)Math.floor(doubleVal2), (int)Math.floor(doubleVal3 * (double)2), idx);
   }

   public static enum RayOutcome {
      OPEN,
      WALL,
      DROP;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class RayProbeResult {
      public final TerrainClearanceAnalyzer.RayOutcome outcome;
      public final double distance;

      public RayProbeResult(TerrainClearanceAnalyzer.RayOutcome outcome2, double distance2) {
         this.outcome = outcome2;
         this.distance = distance2;
      }

      public final TerrainClearanceAnalyzer.RayOutcome getOutcome() {
         return this.outcome;
      }

      public final double getDistance() {
         return this.distance;
      }
   }

   public static final class Cell {
      public final int x;
      public final int z;
      public final int level;
      public final int sector;

      public Cell(int x2, int z2, int level2, int sector2) {
         this.x = x2;
         this.z = z2;
         this.level = level2;
         this.sector = sector2;
      }

      public final int getX() {
         return this.x;
      }

      public final int getZ() {
         return this.z;
      }

      @Override
      public String toString() {
         int sector2 = this.sector;
         int level2 = this.level;
         int z2 = this.z;
         int x2 = this.x;
         return "Cell(x=" + x2 + ", z=" + z2 + ", level=" + level2 + ", sector=" + sector2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.x);
         idx = idx * 31 + Integer.hashCode(this.z);
         idx = idx * 31 + Integer.hashCode(this.level);
         return idx * 31 + Integer.hashCode(this.sector);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TerrainClearanceAnalyzer.Cell)) {
            return false;
         } else {
            TerrainClearanceAnalyzer.Cell cell = (TerrainClearanceAnalyzer.Cell)other;
            if (this.x != cell.x) {
               return false;
            } else if (this.z != cell.z) {
               return false;
            } else {
               return !(this.level != cell.level) && (this.sector == cell.sector);
            }
         }
      }
   }
}
