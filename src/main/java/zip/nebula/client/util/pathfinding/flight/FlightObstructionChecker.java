package zip.nebula.client.util.pathfinding.flight;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.grid.LoadedChunkBlockGetter;
public final class FlightObstructionChecker {
   public final Level world;
   public final Player player;
   public BlockPos targetPos;
   public final LoadedChunkBlockGetter loadedChunkBlockGetter;
   public final Long2ObjectOpenHashMap longObjectMap;
   public final MutableBlockPos mutablePos;
   public CollisionContext collisionContext;
   public static final AABB[] boundsArray = new AABB[0];

   public final boolean canBounds(AABB bounds, Vec3 vec, boolean flag, BlockGetter blockGetter) {
      AABB bounds2 = bounds.expandTowards(vec);
      int idx = Mth.floor(bounds2.minX);
      int index = Mth.floor(bounds2.maxX - 1.0E-7);
      for (; idx <= index; idx++) {
            int index2 = Mth.floor(bounds2.minY);
            int index3 = Mth.floor(bounds2.maxY - 1.0E-7);
            for (; index2 <= index3; index2++) {
                  int index4 = Mth.floor(bounds2.minZ);
                  int index5 = Mth.floor(bounds2.maxZ - 1.0E-7);
                  for (; index4 <= index5; index4++) {
                        if (this.canBounds(
                           bounds, vec, new AABB((double)idx, (double)index2, (double)index4, (double)idx + 1.0, (double)index2 + 1.0, (double)index4 + 1.0)
                        )) {
                           BlockState blockState = blockGetter.getBlockState(new BlockPos(idx, index2, index4));
                           FluidState fluidState = blockState.getFluidState();
                           if (!fluidState.isEmpty() && !fluidState.is(FluidTags.WATER)) {
                              this.targetPos = new BlockPos(idx, index2, index4);
                              if (flag) {
                                 PathfinderSessionLogger.INSTANCE.applyText("fly live blocked: fluid=" + fluidState.getType() + ", block=" + this.targetPos);
                              }

                              return false;
                           }

                           if (BlockStateTableSerializer.INSTANCE.isHazardBlock(blockState)) {
                              this.targetPos = new BlockPos(idx, index2, index4);
                              if (flag) {
                                 PathfinderSessionLogger.INSTANCE.applyText("fly live blocked: hazard=" + blockState.getBlock() + ", block=" + this.targetPos);
                              }

                              return false;
                           }
                        }

                  }

            }

      }

      return true;
   }

   private boolean canBounds(AABB bounds, Vec3 vec, AABB bounds2) {
      DoubleRef doubleRef = new DoubleRef();
      DoubleRef doubleRef2 = new DoubleRef();
      doubleRef2.element = 1.0;
      return canDoubleRef(
            doubleRef,
            doubleRef2,
            (bounds.minX + bounds.maxX) / 2.0,
            (bounds.minX + bounds.maxX) / 2.0 + vec.x,
            bounds2.minX - (bounds.maxX - bounds.minX) / 2.0,
            bounds2.maxX + (bounds.maxX - bounds.minX) / 2.0
         )
         && canDoubleRef(
            doubleRef,
            doubleRef2,
            (bounds.minY + bounds.maxY) / 2.0,
            (bounds.minY + bounds.maxY) / 2.0 + vec.y,
            bounds2.minY - (bounds.maxY - bounds.minY) / 2.0,
            bounds2.maxY + (bounds.maxY - bounds.minY) / 2.0
         )
         && canDoubleRef(
            doubleRef,
            doubleRef2,
            (bounds.minZ + bounds.maxZ) / 2.0,
            (bounds.minZ + bounds.maxZ) / 2.0 + vec.z,
            bounds2.minZ - (bounds.maxZ - bounds.minZ) / 2.0,
            bounds2.maxZ + (bounds.maxZ - bounds.minZ) / 2.0
         );
   }

   private boolean canPosition(Vec3 vec) {
      Iterable iterable = this.collectItems(vec);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         Iterator it = iterable.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            if (!this.world.isLoaded(pos) && PathfindingMapCache.INSTANCE.resolveBlockStateSerializer(pos) == null) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

   public final boolean canPositionNow(Vec3 vec) {
      Iterable iterable = this.collectItems(vec);
      Level world2 = this.world;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         Iterator it = iterable.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            if (!world2.isLoaded(pos)) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

   public final boolean computePosition(Vec3 vec, Vec3 vec2, boolean flag, boolean flag2) {
      Player player2 = this.player;
      this.targetPos = null;
      double distance = vec.distanceTo(vec2);
      int idx = RangesKt.coerceAtLeast((int)Math.ceil(distance / 0.2), 1);
      double value = Math.max((double)player2.getBbWidth(), 0.6) / 2.0;
      double value2 = Math.max((double)player2.getBbHeight(), 1.8);
      BlockGetter blockGetter = flag2 ? this.loadedChunkBlockGetter : this.world;
      Vec3 vec3 = vec;
      int index = 1;
      for (; index <= idx; index++) {
            Vec3 vec4 = vec.add(vec2.subtract(vec).scale((double)index / (double)idx));
            if (flag2 && !this.canPosition(vec4)) {
               return index > 1 || this.canPosition(vec);
            }

            if (!flag2 && !this.canPositionNow(vec4)) {
               if (flag) {
                  PathfinderSessionLogger.INSTANCE.applyText("fly live blocked: unloaded sample=" + vec4);
               }

               return false;
            }

            AABB bounds = new AABB(vec3.x - value, vec3.y, vec3.z - value, vec3.x + value, vec3.y + value2, vec3.z + value).deflate(1.0E-4);
            Vec3 vec5 = vec4.subtract(vec3);
            this.targetPos = this.resolveBlockPos(bounds, vec5, blockGetter);
            if (this.targetPos != null) {
               if (flag) {
                  BlockPos targetPos2 = this.targetPos;
                  AABB bounds2 = bounds.expandTowards(vec5);
                  BlockPos pos = targetPos2;
                  PathfinderSessionLogger.INSTANCE.applyText("fly live blocked: collision=" + pos + ", sample=" + vec4 + ", box=" + bounds2);
               }

               return false;
            }

            if (!this.canBounds(bounds, vec5, flag, blockGetter)) {
               return false;
            }

            vec3 = vec4;
                  }

      return true;
   }

   private BlockPos resolveBlockPos(AABB bounds, Vec3 vec, BlockGetter blockGetter) {
      Player player2 = this.player;
      AABB bounds2 = bounds.expandTowards(vec);
      int idx = Mth.floor(bounds2.minX);
      int index = Mth.floor(bounds2.maxX - 1.0E-7);
      for (; idx <= index; idx++) {
            int index2 = Mth.floor(bounds2.minY) - 1;
            int index3 = Mth.floor(bounds2.maxY - 1.0E-7);
            for (; index2 <= index3; index2++) {
                  int index4 = Mth.floor(bounds2.minZ);
                  int index5 = Mth.floor(bounds2.maxZ - 1.0E-7);
                  for (; index4 <= index5; index4++) {
                        BlockPos pos = new BlockPos(idx, index2, index4);
                        Iterable iterable = blockGetter.getBlockState(pos).getCollisionShape(blockGetter, pos, CollisionContext.of(player2)).toAabbs();
                        boolean flag;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           flag = false;
                        } else {
                           Iterator it = iterable.iterator();

                           flag = false;
                           while (it.hasNext()) {

                              Object obj = it.next();
                              AABB bounds3 = (AABB)obj;
                              AABB bounds4 = bounds3.move(pos);
                              if ((!(vec.y > 0.0) || !(bounds4.maxY <= bounds.minY + 0.0625)) && this.canBounds(bounds, vec, bounds4)) {
                                 flag = true;
                                 break;
                              }
                           }
                        }

                        if (flag) {
                           return pos;
                        }

                  }

            }

      }

      return null;
   }

   public final void resetObstructionChecker() {
      this.longObjectMap.clear();
      this.collisionContext = CollisionContext.of(this.player);
   }

   public static boolean canFlightObstructionChecker(FlightObstructionChecker flightObstructionChecker, AABB bounds, Vec3 vec, boolean flag, BlockGetter blockGetter, int idx, Object obj) {
      if ((idx & 8) != 0) {
         blockGetter = flightObstructionChecker.world;
      }

      return flightObstructionChecker.canBounds(bounds, vec, flag, blockGetter);
   }

   public FlightObstructionChecker(Level world2, Player player2) {
      this.world = world2;
      this.player = player2;
      this.loadedChunkBlockGetter = new LoadedChunkBlockGetter(this.world);
      this.longObjectMap = new Long2ObjectOpenHashMap();
      this.mutablePos = new MutableBlockPos();
      this.collisionContext = CollisionContext.of(this.player);
   }

   private List collectItems(Vec3 vec) {
      Player player2 = this.player;
      double value = Math.max((double)player2.getBbWidth(), 0.6) / 2.0 + 0.05;
      double value2 = Math.max((double)player2.getBbHeight(), 1.8);
      BlockPos[] posArr = new BlockPos[]{
         BlockPos.containing(vec.x - value, vec.y, vec.z - value),
         BlockPos.containing(vec.x + value, vec.y, vec.z - value),
         BlockPos.containing(vec.x - value, vec.y + value2, vec.z + value),
         BlockPos.containing(vec.x + value, vec.y + value2, vec.z + value)
      };
      return CollectionsKt.listOf(posArr);
   }

   private static final boolean canDoubleRef(DoubleRef doubleRef, DoubleRef doubleRef2, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      if (!(Math.abs(doubleVal2 - doubleVal) < 1.0E-12)) {
         double value = (doubleVal3 - doubleVal) / (doubleVal2 - doubleVal);
         double value2 = (doubleVal4 - doubleVal) / (doubleVal2 - doubleVal);
         doubleRef.element = Math.max(doubleRef.element, Math.min(value, value2));
         doubleRef2.element = Math.min(doubleRef2.element, Math.max(value, value2));
         return doubleRef.element < doubleRef2.element;
      } else {
         return doubleVal > doubleVal3 && doubleVal < doubleVal4;
      }
   }

   public final BlockPos getTargetPos() {
      return this.targetPos;
   }

   public static boolean canFlightObstructionCheckerAlt(FlightObstructionChecker flightObstructionChecker, Vec3 vec, Vec3 vec2, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = true;
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      return flightObstructionChecker.computePosition(vec, vec2, flag, flag2);
   }

   public final double resolvePosition(Vec3 vec, double doubleVal) {
      Player player2 = this.player;
      double value = Math.max((double)player2.getBbWidth(), 0.6) / 2.0 - 1.0E-4;
      double value2 = Math.max((double)player2.getBbHeight(), 1.8);
      double value3 = vec.y + value2;
      double value4 = doubleVal;
      int idx = Mth.floor(vec.x - value);
      int index = Mth.floor(vec.x + value);
      for (; idx <= index; idx++) {
            int index2 = Mth.floor(vec.y);
            int index3 = Mth.floor(value3 + doubleVal);
            for (; index2 <= index3; index2++) {
                  int index4 = Mth.floor(vec.z - value);
                  int index5 = Mth.floor(vec.z + value);
                  for (; index4 <= index5; index4++) {
                        BlockPos pos = new BlockPos(idx, index2, index4);

                        for (AABB toAabb : this.loadedChunkBlockGetter.getBlockState(pos).getCollisionShape(this.loadedChunkBlockGetter, pos, CollisionContext.of(player2)).toAabbs()) {
                           AABB bounds = toAabb.move(pos);
                           if (!(bounds.maxX <= vec.x - value)
                              && !(bounds.minX >= vec.x + value)
                              && !(bounds.maxZ <= vec.z - value)
                              && !(bounds.minZ >= vec.z + value)
                              && !(bounds.maxY <= vec.y + 0.0625)) {
                              if (bounds.minY < value3) {
                                 return 0.0;
                              }

                              value4 = Math.min(value4, bounds.minY - value3 - 0.001);
                           }
                        }

                  }

            }

      }

      return RangesKt.coerceAtLeast(value4, 0.0);
   }

   public final boolean canBounds(AABB bounds) {
      int idx = Mth.floor(bounds.minX);
      int index = Mth.floor(bounds.maxX - 1.0E-7);
      for (; idx <= index; idx++) {
            int index2 = Mth.floor(bounds.minY) - 1;
            int index3 = Mth.floor(bounds.maxY - 1.0E-7);
            for (; index2 <= index3; index2++) {
                  int index4 = Mth.floor(bounds.minZ);
                  int index5 = Mth.floor(bounds.maxZ - 1.0E-7);
                  for (; index4 <= index5; index4++) {
                        long val = BlockPos.asLong(idx, index2, index4);
                        AABB[] boundsArr = (AABB[])this.longObjectMap.get(val);
                        if (boundsArr == null) {
                           this.mutablePos.set(idx, index2, index4);
                           List list = this.world.getBlockState(this.mutablePos).getCollisionShape(this.world, this.mutablePos, this.collisionContext).toAabbs();
                           AABB[] boundsArr2;
                           if (list.isEmpty()) {
                              boundsArr2 = boundsArray;
                           } else {
                              int index6 = 0;
                              int count = list.size();

                              AABB[] boundsArr3;
                              for (boundsArr3 = new AABB[count]; index6 < count; index6++) {
                                 boundsArr3[index6] = ((AABB)list.get(index6)).move((double)idx, (double)index2, (double)index4);
                              }

                              boundsArr2 = boundsArr3;
                           }

                           boundsArr = boundsArr2;
                           this.longObjectMap.put(val, boundsArr);
                        }

                        AABB[] boundsArr4 = boundsArr;
                        int index7 = 0;

                        for (int i = boundsArr.length; index7 < i; index7++) {
                           AABB bounds2 = boundsArr4[index7];
                           if (bounds2.intersects(bounds)) {
                              return true;
                           }
                        }

                  }

            }

      }

      return false;
   }

}
