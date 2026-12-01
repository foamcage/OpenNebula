package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.player.MinecraftAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
public final class BacteFloorClearanceCache {
   public static final BacteFloorClearanceCache INSTANCE = new BacteFloorClearanceCache();
   public static final MutableBlockPos mutablePos = new MutableBlockPos();
   public static final HashMap cacheMap = new HashMap();

   public final double resolveClearanceCache(double doubleVal, double doubleVal2, double doubleVal3) {
      Map map = cacheMap;
      BacteFloorClearanceCache.Cell cell = new BacteFloorClearanceCache.Cell((int)Math.floor(doubleVal), (int)Math.floor(doubleVal2), (int)Math.floor(doubleVal3 * (double)2));
      Object obj = map.get(cell);
      Object item3;
      if (obj == null) {
         Iterable iterable = RangesKt.until(0, 16);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         int idx = 0;
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int index = ((IntIterator)it).nextInt();
            list.add(INSTANCE.resolvePairValue(Math.floor(doubleVal) + 0.5, Math.floor(doubleVal2) + 0.5, doubleVal3, (double)(index * 2) * Math.PI / (double)16));
         }

         List list2 = (List)list;
         Iterable iterable2 = list2;
         int index2;
         if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
            index2 = 0;
         } else {
            idx = 0;

            for (Object item : iterable2) {
               Pair pair = (Pair)item;
               if (pair.getFirst() == BacteFloorClearanceCache.EdgeClearanceKind.OPEN) {
                  if (++idx < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index2 = idx;
         }

         double value = (double)index2 / 16.0;
         Iterable iterable3 = list2;
         Collection list3 = new ArrayList();

         for (Object item2 : iterable3) {
            Pair pair2 = (Pair)item2;
            if (pair2.getFirst() == BacteFloorClearanceCache.EdgeClearanceKind.DROP) {
               list3.add(item2);
            }
         }

         Iterator it2 = ((List)list3).iterator();
         if (!it2.hasNext()) {
            item3 = null;
         } else {
            Pair pair3 = (Pair)it2.next();
            double value2 = ((Number)pair3.getSecond()).doubleValue();

            while (it2.hasNext()) {
               Pair pair4 = (Pair)it2.next();
               double value3 = ((Number)pair4.getSecond()).doubleValue();
               value2 = Math.min(value2, value3);
            }

            item3 = value2;
         }

         double value4 = item3 != null ? ((Number)(item3)).doubleValue() : 5.0;
         Double value5 = 1.0 - value + Math.max(0.0, 2.0 - value4) / 2.0;
         map.put(cell, value5);
         item3 = value5;
      } else {
         item3 = (Double)obj;
      }

      return ((Number)(item3)).doubleValue();
   }

   public final void resetClearanceCache() {
      cacheMap.clear();
   }

   private Pair resolvePairValue(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      double value = Math.cos(doubleVal4);
      double value2 = Math.sin(doubleVal4);
      double value3 = doubleVal3;

      for (double value4 = 0.5; value4 <= 5.000001; value4 += 0.5) {
         double value5 = doubleVal + value * value4;
         double value6 = doubleVal2 + value2 * value4;
         if (this.canClearanceCache(value5, value3, value6)) {
            return TuplesKt.to(BacteFloorClearanceCache.EdgeClearanceKind.DROP, value4);
         }

         Double value7 = this.resolveClearanceCache(value5, value6, value3, 1.25, 1.25);
         if (value7 != null) {
            value3 = value7;
         } else {
            Double value8 = this.resolveClearanceCache(value5, value6, value3, 0.0, 2.0);
            if (value8 == null || value3 - value8 >= 2.0) {
               boolean flag = value8 == null && (this.canClearanceCacheNow(value5, value3 + 0.5, value6) || this.canClearanceCacheNow(value5, value3 + 1.5, value6));
               return TuplesKt.to(flag ? BacteFloorClearanceCache.EdgeClearanceKind.WALL : BacteFloorClearanceCache.EdgeClearanceKind.DROP, value4);
            }

            value3 = value8;
         }
      }

      return TuplesKt.to(BacteFloorClearanceCache.EdgeClearanceKind.OPEN, 5.0);
   }

   private Double resolveClearanceCache(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      int idx = (int)Math.floor(doubleVal);
      int index = (int)Math.floor(doubleVal2);
      int index2 = (int)Math.floor(doubleVal3 + doubleVal4);
      int index3 = (int)Math.floor(doubleVal3 - doubleVal5);
      for (; index2 >= index3; index2--) {
            Double value = this.resolveClearanceCacheExtra(idx, index2, index);
            if (value != null) {
               double value2 = value;
               if (!(value2 > doubleVal3 + doubleVal4 + 1.0E-6)) {
                  Double value3 = value2;
                  double value4 = value3.doubleValue();
                  return INSTANCE.resolveClearanceCacheAlt(idx, index, value4) >= 1.8 ? value3 : null;
               }
            }

                  }

      return null;
   }

   private double resolveClearanceCacheAlt(int idx, int offset, double doubleVal) {
      int index = (int)Math.floor(doubleVal);
      int index2 = (int)Math.floor(doubleVal + 1.8);
      for (; index <= index2; index++) {
            mutablePos.set(idx, index, offset);
            VoxelShape collisionShape = MinecraftAccessor.getLevel()
               .getBlockState(mutablePos)
               .getCollisionShape(MinecraftAccessor.getLevel(), mutablePos);
            if (!collisionShape.isEmpty() && !((double)index + collisionShape.max(Axis.Y) <= doubleVal + 1.0E-6)) {
               return RangesKt.coerceIn((double)index + collisionShape.min(Axis.Y) - doubleVal, 0.0, 1.8);
            }

      }

      return 1.8;
   }

   private Double resolveClearanceCacheExtra(int idx, int index, int offset) {
      mutablePos.set(idx, index, offset);
      if (!MinecraftAccessor.getLevel().isLoaded(mutablePos)) {
         return null;
      } else {
         VoxelShape collisionShape = MinecraftAccessor.getLevel()
            .getBlockState(mutablePos)
            .getCollisionShape(MinecraftAccessor.getLevel(), mutablePos);
         return collisionShape.isEmpty() ? null : (double)index + collisionShape.max(Axis.Y);
      }
   }

   private boolean canClearanceCache(double doubleVal, double doubleVal2, double doubleVal3) {
      int idx = (int)Math.floor(doubleVal);
      int index = (int)Math.floor(doubleVal3);
      Iterable intRange = new IntRange((int)Math.floor(doubleVal2) - 1, (int)Math.floor(doubleVal2));
      boolean flag;
      if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
         flag = false;
      } else {
         Iterator it = intRange.iterator();

         flag = false;
         while (it.hasNext()) {

            int index2 = ((IntIterator)it).nextInt();
            if (MinecraftAccessor.getLevel().getFluidState(mutablePos.set(idx, index2, index)).is(FluidTags.LAVA)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   private boolean canClearanceCacheNow(double doubleVal, double doubleVal2, double doubleVal3) {
      mutablePos.set((int)Math.floor(doubleVal), (int)Math.floor(doubleVal2), (int)Math.floor(doubleVal3));
      return !MinecraftAccessor.getLevel()
         .getBlockState(mutablePos)
         .getCollisionShape(MinecraftAccessor.getLevel(), mutablePos)
         .isEmpty();
   }

   public static final class Cell {
      public final int x;
      public final int z;
      public final int level;

      public Cell(int x2, int z2, int level2) {
         this.x = x2;
         this.z = z2;
         this.level = level2;
      }

      @Override
      public String toString() {
         int level2 = this.level;
         int z2 = this.z;
         int x2 = this.x;
         return "Cell(x=" + x2 + ", z=" + z2 + ", level=" + level2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.x);
         idx = idx * 31 + Integer.hashCode(this.z);
         return idx * 31 + Integer.hashCode(this.level);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BacteFloorClearanceCache.Cell)) {
            return false;
         } else {
            BacteFloorClearanceCache.Cell cell = (BacteFloorClearanceCache.Cell)other;
            if (this.x != cell.x) {
               return false;
            } else {
               return !(this.z != cell.z) && (this.level == cell.level);
            }
         }
      }
   }

   public static enum EdgeClearanceKind {
      OPEN,
      WALL,
      DROP;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
