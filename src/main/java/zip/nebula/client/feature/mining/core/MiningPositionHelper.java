package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.BoundingBoxD;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.pathfinding.grid.BlockShapeCache;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.grid.PathNodeGrid;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PackedBlockPos;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.mining.block.ClearStandingSpaceTask;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseLootStrategy;
import zip.nebula.client.feature.mining.vein.route.TunnelOpeningPlanner;
public final class MiningPositionHelper {
   public static final BlockShapeCache BLOCK_CLASSIFIER = new BlockShapeCache();
   public static final MutableBlockPos SCRATCH_BLOCK_POS = new MutableBlockPos();
   public static final PathNodeGrid WORLD_BLOCK_SAMPLER = MiningPositionHelper::sampleBlockType;

   public static final PathNodeGrid getWORLD_BLOCK_SAMPLER() {
      return WORLD_BLOCK_SAMPLER;
   }

   public static final boolean isUnbreakableOrFluid(BlockState blockState, BlockPos pos) {
      return !blockState.getFluidState().isEmpty() || blockState.getDestroySpeed(MinecraftAccessor.getLevel(), pos) < 0.0F;
   }

   public static final BlockPassabilityGrid createBlockExclusionPredicate(Function0 action) {
      return ((BlockPassabilityGrid) (arg, idx, index) -> MiningPositionHelper.isBlockProtected(action, arg, idx, index));
   }

   public static final Vec3 findBestStandPosition(AABB bounds, boolean flag, Set set) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      List list = collectCandidateStandPositions(bounds, set);
      Iterable iterable = list;
      LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
      Map map2 = map;

      for (Object item : iterable) {
         Vec3 vec = (Vec3)item;
         Vec3 effectiveEyePosition = getEffectiveEyePosition(vec);
         map2.put(item, effectiveEyePosition);
      }

      Map map3 = map2;
      Iterable iterable2 = list;
      Collection list2 = new ArrayList();

      for (Object item2 : iterable2) {
         Vec3 vec2 = (Vec3)item2;
         if (distanceToBox(bounds, (Vec3)MapsKt.getValue(map3, vec2)) <= 2.7) {
            list2.add(item2);
         }
      }

      List list3 = (List)list2;
      Iterable iterable3 = list3;
      Collection list4 = new ArrayList();

      for (Object item3 : iterable3) {
         Vec3 vec3 = (Vec3)item3;
         if (isWithinInteractionReachDefault(bounds, (Vec3)MapsKt.getValue(map3, vec3), 0.0, 4, null)) {
            list4.add(item3);
         }
      }

      List list5 = (List)list4;
      Collection collection = list5;
      Object obj;
      if (collection.isEmpty()) {
         obj = list3;
      } else {
         obj = collection;
      }

      Collection collection2 = (Collection)obj;
      if (collection2.isEmpty()) {
         obj = flag ? CollectionsKt.emptyList() : list;
      } else {
         obj = collection2;
      }

      List list6 = (List)obj;
      Iterable iterable4 = list6;
      Collection list7 = new ArrayList();

      for (Object item4 : iterable4) {
         Vec3 vec4 = (Vec3)item4;
         if (isSafeStandingSpot(vec4)) {
            list7.add(item4);
         }
      }

      Collection collection3 = (List)list7;
      if (collection3.isEmpty()) {
         obj = list6;
      } else {
         obj = collection3;
      }

      Iterable iterable5 = (Iterable)obj;
      Iterator it = iterable5.iterator();
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item5 = it.next();
         if (!it.hasNext()) {
            obj = item5;
         } else {
            Vec3 vec5 = (Vec3)item5;
            double distance = vec5.distanceTo(player.position());

            do {
               Object item6 = it.next();
               Vec3 vec6 = (Vec3)item6;
               double distance2 = vec6.distanceTo(player.position());
               if (Double.compare(distance, distance2) > 0) {
                  item5 = item6;
                  distance = distance2;
               }
            } while (it.hasNext());

            obj = item5;
         }
      }

      return (Vec3)obj;
   }

   public static final boolean isSafeStandingSpot(Vec3 vec) {
      return MiningPositionHelper.FloorHeightLookup.INSTANCE.isState(WORLD_BLOCK_SAMPLER, (int)Math.floor(vec.x), (int)Math.floor(vec.z), vec.y);
   }

   public static final CorpseLootStrategy planApproachToTarget(AABB bounds, Set set, BlockPassabilityGrid blockPassabilityGrid, double doubleVal) {
      Vec3 bottomCenter = getBottomCenter(bounds);
      Iterable iterable = collectCandidateStandPositions(bounds, set);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Vec3 vec = (Vec3)item;
         if (vec.distanceTo(bottomCenter) + 0.4 <= 5.5) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable iterable2 = list2;
      LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16));
      Map map2 = map;

      for (Object item2 : iterable2) {
         Vec3 vec2 = (Vec3)item2;
         Vec3 effectiveEyePosition = getEffectiveEyePosition(vec2);
         map2.put(item2, effectiveEyePosition);
      }

      Map map3 = map2;
      Iterable iterable3 = list2;
      Collection list3 = new ArrayList();

      for (Object item3 : iterable3) {
         Vec3 vec3 = (Vec3)item3;
         if (distanceToBox(bounds, (Vec3)MapsKt.getValue(map3, vec3)) <= 2.7) {
            list3.add(item3);
         }
      }

      List list4 = (List)list3;
      if (list4.isEmpty()) {
         return CorpseLootStrategy.Helper.INSTANCE;
      } else {
         Iterable iterable4 = list4;
         Collection list5 = new ArrayList();

         for (Object item4 : iterable4) {
            Vec3 vec4 = (Vec3)item4;
            if (isWithinInteractionReachDefault(bounds, (Vec3)MapsKt.getValue(map3, vec4), 0.0, 4, null) && canReachTargetDefault(bounds, vec4, 0.4, doubleVal, false, 16, null)) {
               list5.add(item4);
            }
         }

         List list6 = (List)list5;
         List list7 = CollectionsKt.minus(list4, CollectionsKt.toSet(list6));
         Iterable iterable5 = list7;
         LinkedHashMap map4 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable5, 10)), 16));
         Map map5 = map4;

         for (Object item5 : iterable5) {
            Vec3 vec5 = (Vec3)item5;
            BlockPos pos = findObstructingBlock(bounds, vec5, (Vec3)MapsKt.getValue(map3, vec5), doubleVal, false);
            if (pos != null) {
               BlockPos pos2 = pos;
               pos = canSafelyBreakObstruction(pos2, vec5, getPlayerBoundingBoxAt(vec5), false, blockPassabilityGrid) ? pos2 : null;
            } else {
               pos = null;
            }

            BlockPos pos3 = pos;
            map5.put(item5, pos3);
         }

         Map map6 = map5;
         Iterable iterable6 = list7;
         Collection list8 = new ArrayList();

         for (Object item6 : iterable6) {
            Vec3 vec6 = (Vec3)item6;
            if (map6.get(vec6) != null) {
               list8.add(item6);
            }
         }

         List list9 = (List)list8;
         Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
         List[] lists = new List[]{list6, list9, CollectionsKt.minus(list7, CollectionsKt.toSet(list9))};

         for (List list10 : CollectionsKt.listOf(lists)) {
            Iterable iterable7 = list10;
            ArrayList list11 = new ArrayList();
            ArrayList list12 = new ArrayList();

            for (Object item7 : iterable7) {
               Vec3 vec7 = (Vec3)item7;
               if (isSafeStandingSpot(vec7)) {
                  list11.add(item7);
               } else {
                  list12.add(item7);
               }
            }

            Pair pair = new Pair(list11, list12);
            List list13 = (List)pair.component1();
            List list14 = (List)pair.component2();
            List[] lists2 = new List[]{list13, list14};

            for (List list15 : CollectionsKt.listOf(lists2)) {
               if (!list15.isEmpty()) {
                  Iterable iterable8 = list15;
                  MineshaftCombatHelper.Companion COMPANION = MineshaftCombatHelper.COMPANION;
                  Collection list16 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable8, 10));

                  for (Object item8 : iterable8) {
                     Vec3 vec8 = (Vec3)item8;
                     list16.add((Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec8).getFirst());
                  }

                  List list17 = (List)list16;
                  Object walkPath = MineshaftCombatHelper.Companion.resolveWalkPathForContext(COMPANION, snappedStartPos, list17, 0.0F, 0, 12, null);
                  if (walkPath != null) {
                     WalkPath walkPath2 = ((WalkPath) walkPath);
                     if (walkPath2.isEnabled()) {
                        PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(walkPath2.getRaw());
                        if (pathPoint != null) {
                           BlockPos block = pathPoint.getBlock();
                           if (block != null) {
                              BlockPos pos4 = block;
                              Iterable iterable9 = list15;
                              Iterator it = iterable9.iterator();

                              while (true) {
                                 if (it.hasNext()) {
                                    Object obj = it.next();
                                    Vec3 vec9 = (Vec3)obj;
                                    SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(vec9);
                                    if (!Objects.equals(surfaceInfo != null ? surfaceInfo.getBlock() : null, pos4)) {
                                       continue;
                                    }

                                    walkPath = obj;
                                 } else {
                                    walkPath = null;
                                 }

                                 Object vec10 = (walkPath);
                                 if (vec10 != null) {
                                    return new CorpseLootStrategy.At(((Vec3) vec10), (BlockPos)map6.get(vec10));
                                 }
                                 break;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         Iterable iterable10 = list4;
         MineshaftCombatHelper.Companion COMPANION2 = MineshaftCombatHelper.COMPANION;
         Collection list18 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable10, 10));

         for (Object item9 : iterable10) {
            Vec3 vec11 = (Vec3)item9;
            list18.add((Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec11).getFirst());
         }

         List list19 = (List)list18;
         WalkPath walkPath3 = MineshaftCombatHelper.Companion.resolveWalkPathForContext(COMPANION2, snappedStartPos, list19, 0.0F, 0, 12, null);
         return new CorpseLootStrategy.Unreachable(list4, walkPath3);
      }
   }

   public static CorpseLootStrategy planApproachToTargetDefault(AABB bounds, Set set, BlockPassabilityGrid blockPassabilityGrid, double doubleVal, int idx, Object obj) {
      if ((idx & 8) != 0) {
         doubleVal = getDefaultAimHeight(bounds);
      }

      return planApproachToTarget(bounds, set, blockPassabilityGrid, doubleVal);
   }

   public static final boolean canReachTarget(AABB bounds, Vec3 vec, double doubleVal, double doubleVal2, boolean flag) {
      double value = vec.distanceTo(getBottomCenter(bounds)) + doubleVal;
      return value <= 2.9 || value <= 5.5 && hasClearLineOfSight(bounds, vec, doubleVal2, flag);
   }

   public static boolean canReachTargetDefault(AABB bounds, Vec3 vec, double doubleVal, double doubleVal2, boolean flag, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = 0.0;
      }

      if ((idx & 8) != 0) {
         doubleVal2 = getDefaultAimHeight(bounds);
      }

      if ((idx & 16) != 0) {
         flag = false;
      }

      return canReachTarget(bounds, vec, doubleVal, doubleVal2, flag);
   }

   public static final BlockPos findObstructingBlock(AABB bounds, Vec3 vec, Vec3 vec2, double doubleVal, boolean flag) {
      BlockHitResult blockHitResult = canReachTargetDefault(bounds, vec, 0.0, doubleVal, flag, 4, null)
         ? RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec2, bounds.getCenter(), false, false, false, false, null, 124, null)
         : raycastToTarget(bounds, vec, doubleVal, flag);
      BlockPos blockPos = blockHitResult.getBlockPos();
      return blockHitResult.getType() == HitResult.Type.BLOCK ? blockPos : null;
   }

   public static final boolean canSafelyBreakObstruction(BlockPos pos, Vec3 vec, AABB bounds, boolean flag, BlockPassabilityGrid blockPassabilityGrid) {
      Set set = ClearStandingSpaceTask.resolveItemSetForBounds(bounds);
      if (!set.contains(pos)
         && !Objects.equals(pos, BlockPos.containing(getEyePosition(vec, flag)))
         && !blockPassabilityGrid.isPassable(pos.getX(), pos.getY(), pos.getZ())) {
         PathNodeGrid pathNodeGrid = WORLD_BLOCK_SAMPLER;
         PackedBlockPos packedBlockPos = new PackedBlockPos(pos.getX(), pos.getY(), pos.getZ());
         Iterable iterable = set;
         PackedBlockPos packedBlockPos2 = packedBlockPos;
         PathNodeGrid pathNodeGrid2 = pathNodeGrid;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlockPos pos2 = (BlockPos)item;
            list.add(new PackedBlockPos(pos2.getX(), pos2.getY(), pos2.getZ()));
         }

         List list2 = (List)list;
         return !TunnelOpeningPlanner.INSTANCE.isSafeToBreakStep(pathNodeGrid2, blockPassabilityGrid, packedBlockPos2, list2);
      } else {
         return false;
      }
   }

   public static final boolean hasClearLineOfSight(AABB bounds, Vec3 vec, double doubleVal, boolean flag) {
      return raycastToTarget(bounds, vec, doubleVal, flag).getType() == HitResult.Type.MISS;
   }

   public static final BlockHitResult raycastToTarget(AABB bounds, Vec3 vec, double doubleVal, boolean flag) {
      return RaycastUtil.raycastBlockDefault(
         RaycastUtil.INSTANCE, getEyePosition(vec, flag), getBottomCenter(bounds).add(0.0, doubleVal, 0.0), false, false, false, false, null, 124, null
      );
   }

   public static final Vec3 getEyePosition(Vec3 vec, boolean flag) {
      return vec.add(0.0, flag ? 1.54 : 1.62, 0.0);
   }

   public static final Vec3 getBottomCenter(AABB bounds) {
      return new Vec3(bounds.getCenter().x, bounds.minY, bounds.getCenter().z);
   }

   public static final double getDefaultAimHeight(AABB bounds) {
      return bounds.getYsize() * 0.9;
   }

   public static final Vec3 getEffectiveEyePosition(Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      float amount = MinecraftAccessor.getLevel().noCollision(player, getPlayerBoundingBoxAt(vec)) ? player.getEyeHeight() : player.getEyeHeight(Pose.CROUCHING);
      return vec.add(0.0, (double)amount, 0.0);
   }

   public static final AABB getPlayerBoundingBoxAt(Vec3 vec) {
      return new AABB(vec.x - 0.3, vec.y, vec.z - 0.3, vec.x + 0.3, vec.y + 1.8, vec.z + 0.3);
   }

   public static final boolean isWithinInteractionReach(AABB bounds, Vec3 vec, double doubleVal) {
      return AimPointSampler.findBestVisiblePointDefault(bounds, vec, doubleVal, bounds.getCenter().subtract(vec).normalize(), null, null, 48, null) != null;
   }

   public static boolean isWithinInteractionReachDefault(AABB bounds, Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = 2.7;
      }

      return isWithinInteractionReach(bounds, vec, doubleVal);
   }

   public static final double distanceToBox(AABB bounds, Vec3 vec) {
      return Math.sqrt(bounds.distanceToSqr(vec));
   }

   private static final List collectCandidateStandPositions(AABB bounds, Set set) {
      ClientLevel level = MinecraftAccessor.getLevel();
      Vec3 center = bounds.getCenter();
      double value = 6.0;
      List list = new ArrayList();
      Vec3 vec = center;
      int idx = (int)value + 1;
      int x = (int)center.x;
      int y = (int)center.y;
      int z = (int)center.z;
      double value2 = value * value;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          boolean matched;
          label102: {
             BlockState blockState = mutableBlockEntry.state;

             BlockPos pos = mutableBlockEntry.pos;
             double value3 = (double)pos.getX() + 0.5 - vec.x;
             double value4 = (double)pos.getY() + 0.5 - vec.y;
             double value5 = (double)pos.getZ() + 0.5 - vec.z;
             if (value3 * value3 + value4 * value4 + value5 * value5 <= value2) {
                if (level.isLoaded(pos) && !blockState.getCollisionShape(level, pos).isEmpty()) {
                   matched = true;
                   break label102;
                }
             }

             matched = false;
          }
          if (matched) {
             list.add(mutableBlockEntry.toImmutablePos());
          }
      });

      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         BlockPos pos2 = (BlockPos)item;
         Vec3 vec2 = PathGeometryHelper.findGroundBelowDefault(PathGeometryHelper.INSTANCE, WorldUtils.topCenterOf(pos2), 0, 2, null);
         if (vec2 != null) {
            Vec3 vec3 = vec2;
            list2.add(vec3);
         }
      }

      Iterable iterable2 = (List)list2;
      Collection list3 = new ArrayList();

      for (Object item2 : iterable2) {
         Vec3 vec4 = (Vec3)item2;
         if (!set.contains(BlockPos.containing(vec4))) {
            list3.add(item2);
         }
      }

      return (List)list3;
   }

   public static final PathBlockInfo sampleBlockType(int idx, int index, int offset) {
      return BLOCK_CLASSIFIER.getOrParseShape(MinecraftAccessor.getLevel().getBlockState(SCRATCH_BLOCK_POS.set(idx, index, offset)));
   }

   public static final boolean isBlockProtected(Function0 action, int idx, int index, int offset) {
      BlockPos pos = new BlockPos(idx, index, offset);
      Set set = (Set)action.invoke();
      return ((set != null) && (set.contains(pos.asLong()))) || isUnbreakableOrFluid(MinecraftAccessor.getLevel().getBlockState(pos), pos);
   }

   public final static class FloorHeightLookup {
      public static final MiningPositionHelper.FloorHeightLookup INSTANCE = new MiningPositionHelper.FloorHeightLookup();

      public final Integer computeIndex(PathNodeGrid pathNodeGrid, int idx, int offset, double doubleVal) {
         int index = (int)Math.floor(doubleVal - 0.01);
         int index2 = index;
         int index3 = index - 1;
         for (; index2 >= index3; index2--) {
               PathBlockInfo nodeState = pathNodeGrid.getNodeState(idx, index2, offset);
               if (!nodeState.isClimbable() && Math.abs((double)index2 + nodeState.getMinY() - doubleVal) < 0.001) {
                  return index2;
               }

                        }

         return null;
      }

      public final boolean isState(PathNodeGrid pathNodeGrid, int idx, int offset, double doubleVal) {
         Integer intVal = this.computeIndex(pathNodeGrid, idx, offset, doubleVal);
         if (intVal == null) {
            return false;
         } else {
            int index = intVal;
            PathBlockInfo nodeState = pathNodeGrid.getNodeState(idx, index, offset);
            if (nodeState.getBlockId() == null && !nodeState.isSolid()) {
               Iterable outlineBoxes = nodeState.getOutlineBoxes();
               boolean flag;
               if (outlineBoxes instanceof Collection && ((Collection)outlineBoxes).isEmpty()) {
                  flag = true;
               } else {
                  Iterator it = outlineBoxes.iterator();

                  flag = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     BoundingBoxD boundingBoxD = (BoundingBoxD)obj;
                     if (INSTANCE.isBoundsBox(boundingBoxD)) {
                        flag = false;
                        break;
                     }
                  }
               }

               if (!flag) {
                  return nodeState.getMinY() >= 0.999 || pathNodeGrid.getNodeState(idx, index - 1, offset).getBlockId() == null;
               }
            }

            return false;
         }
      }

      private boolean isBoundsBox(BoundingBoxD boundingBoxD) {
         return boundingBoxD.getMinX() <= 0.201 && boundingBoxD.getMaxX() >= 0.799 && boundingBoxD.getMinZ() <= 0.201 && boundingBoxD.getMaxZ() >= 0.799;
      }
   }
}
