package zip.nebula.client.feature.slayer.core;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SlayerHazardDistanceMap {
   public final int count;
   public final byte[] codeArray;
   public final int[] countArray;
   public final HashMap lookupMap;
   public final MutableBlockPos mutablePos;
   public static final Direction[] directionArray;

   private boolean matchesBlockState(BlockState blockState) {
      return blockState.getFluidState().is(FluidTags.LAVA) || blockState.getBlock() instanceof BaseFireBlock;
   }

   public final void clearState() {
      this.lookupMap.clear();
   }

   public final double resolveAmount(Vec3 vec) {
      long val = BlockPos.asLong((int)Math.floor(vec.x), (int)Math.floor(vec.y * (double)2), (int)Math.floor(vec.z));
      Map lookupMap2 = this.lookupMap;
      Long val2 = val;
      Object obj = lookupMap2.get(val2);
      Object item;
      if (obj == null) {
         Double value = this.resolveAmountSecondary(vec) + this.resolveCount(vec);
         lookupMap2.put(val2, value);
         item = value;
      } else {
         item = obj;
      }

      return ((Number)item).doubleValue();
   }

   public final void updateBlockPos(
      BlockPos pos, BlockState blockState, BlockState blockState2
   ) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         if (!Objects.equals(blockState.getCollisionShape(level2, pos), blockState2.getCollisionShape(level2, pos)) || this.matchesBlockState(blockState) != this.matchesBlockState(blockState2)) {
            int idx = Math.max(8, this.count);
            final kotlin.jvm.functions.Function1 captured1 = longVal -> SlayerHazardDistanceMap.matchesBlockPos(pos, idx, (java.lang.Long) longVal);
            this.lookupMap.keySet().removeIf(((java.util.function.Predicate) arg -> SlayerHazardDistanceMap.canHandleHandler(captured1, arg)));
         }
      }
   }

   private double resolveCount(Vec3 vec) {
      if (this.count == 0) {
         return 0.0;
      } else {
         ClientLevel level = MinecraftAccessor.getLevel();
         int idx = (int)Math.floor(vec.x);
         int index = (int)Math.floor(vec.z);
         int index2 = (int)Math.floor(vec.y);
         int index3 = this.count * this.count;
         int MAX_VALUE = Integer.MAX_VALUE;
         int index4 = -this.count;
         int count2 = this.count;
         for (; index4 <= count2; index4++) {
               int index5 = -this.count;
               int count3 = this.count;
               for (; index5 <= count3; index5++) {
                     int index6 = index4 * index4 + index5 * index5;
                     if (index6 <= index3 && index6 < MAX_VALUE) {
                        Iterable intRange = new IntRange(index2 - 2, index2);
                        boolean flag;
                        if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
                           flag = false;
                        } else {
                           Iterator it = intRange.iterator();

                           flag = false;
                           while (it.hasNext()) {

                              int index7 = ((IntIterator)it).nextInt();
                              if (this.matchesBlockState(level.getBlockState(this.mutablePos.set(idx + index4, index7, index + index5)))) {
                                 flag = true;
                                 break;
                              }
                           }
                        }

                        if (flag) {
                           MAX_VALUE = index6;
                        }
                     }

               }

         }

         return MAX_VALUE == Integer.MAX_VALUE ? 0.0 : 324.0 * (1.0 - Math.sqrt((double)MAX_VALUE) / (double)(this.count + 1));
      }
   }

   public static final boolean matchesBlockPos(BlockPos pos, int idx, Long longVal) {
      return Math.abs(BlockPos.getX(longVal) - pos.getX()) <= idx && Math.abs(BlockPos.getZ(longVal) - pos.getZ()) <= idx;
   }

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public SlayerHazardDistanceMap() {
      this(0, 1, null);
   }

   public SlayerHazardDistanceMap(int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 1) != 0) {
         idx = 0;
      }

      this(idx);
   }

   public SlayerHazardDistanceMap(int count2) {
      super();
      this.count = count2;
      this.codeArray = new byte[289];
      this.countArray = new int[this.codeArray.length];
      this.lookupMap = new HashMap();
      this.mutablePos = new MutableBlockPos();
   }

   static {
      Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
      directionArray = directions;
   }

   private boolean canHandleCount(int idx, int offset, int step, int cursor, double doubleVal) {
      ClientLevel level = MinecraftAccessor.getLevel();
      int index = cursor;
      for (; index >= step; index--) {
            this.mutablePos.set(idx, index, offset);
            VoxelShape collisionShape = level.getBlockState(this.mutablePos).getCollisionShape(level, this.mutablePos);
            if (!collisionShape.isEmpty()) {
               AABB bounds = collisionShape.bounds();
               if (!(bounds.maxY > 1.0)
                  && !(Math.abs((double)index + bounds.maxY - doubleVal) > 0.5)
                  && !(bounds.minX > 0.0)
                  && !(bounds.maxX < 1.0)
                  && !(bounds.minZ > 0.0)
                  && !(bounds.maxZ < 1.0)) {
                  for (int i = 1; i < 5; i++) {
                     this.mutablePos.setY(index + i);
                     if (!level.getBlockState(this.mutablePos).getCollisionShape(level, this.mutablePos).isEmpty()) {
                        return false;
                     }
                  }

                  return true;
               }
            }

                  }

      return false;
   }

   private double resolveAmountSecondary(Vec3 vec) {
      int idx = (int)Math.floor(vec.x) - 8;
      int index = (int)Math.floor(vec.z) - 8;
      int index2 = (int)Math.floor(vec.y - 0.51);
      int index3 = (int)Math.floor(vec.y + 0.49);
      short mask = 144;
      KotlinStdlib.fillBytes(this.codeArray, (byte)0, 0, 0, 6);
      int index4 = 0;
      int index5 = 0;
      if (this.canHandleCount(idx + 8, index + 8, index2, index3, vec.y)) {
         this.codeArray[mask] = 2;
         this.countArray[index4++] = mask;
      }

      int index6 = 0;

      while (index6 < index4) {
         int index7 = this.countArray[index6++];
         int index8 = index7 % 17;
         int index9 = index7 / 17;
         Direction[] directions = directionArray;
         int index10 = 0;

         for (int i = directions.length; index10 < i; index10++) {
            Direction direction = directions[index10];
            int index11 = index8 + direction.getStepX();
            int index12 = index9 + direction.getStepZ();
            if (((0 <= index11) && (index11 < 17)) && ((0 <= index12) && (index12 < 17))) {
               int index13 = index12 * 17 + index11;
               if (this.codeArray[index13] == 0) {
                  this.codeArray[index13] = 1;
                  if (this.canHandleCount(idx + index11, index + index12, index2, index3, vec.y)) {
                     this.codeArray[index13] = 2;
                     this.countArray[index4++] = index13;
                  }
               }
            }
         }

         if (index8 > 0
            && index8 < 16
            && index9 > 0
            && index9 < 16
            && this.codeArray[index7 - 1] == 2
            && this.codeArray[index7 + 1] == 2
            && this.codeArray[index7 - 17] == 2
            && this.codeArray[index7 + 17] == 2) {
            index5++;
         }

         if (index4 >= 81 && index5 >= 49) {
            return 0.0;
         }
      }

      return (double)(RangesKt.coerceAtLeast(81 - index4, 0) + RangesKt.coerceAtLeast(49 - index5, 0)) * 4.0;
   }

}
