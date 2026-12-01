package zip.nebula.client.feature.mining.powder;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
public final class PowderChestGeometry {
   public static final PowderChestGeometry INSTANCE = new PowderChestGeometry();
   public static final long SHORT_PATH_BUDGET = DurationKt.toDuration(30, DurationUnit.MILLISECONDS);
   public static final List CHEST_SAMPLE_OFFSETS;

   public final boolean isWithinChestSightRange(BlockPos pos, Vec3 vec) {
      return vec.distanceTo(WorldUtils.centerOf(pos)) <= 3.0;
   }

   public static boolean isWithinChestSightRangeDefault(PowderChestGeometry powderChestGeometry, BlockPos pos, Vec3 vec, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec = MinecraftAccessor.getPlayer().getEyePosition();
      }

      return powderChestGeometry.isWithinChestSightRange(pos, vec);
   }

   public final Double estimateWalkDistance(Vec3 vec) {
      if (Objects.equals(BlockPos.containing(vec), MinecraftAccessor.getPlayer().blockPosition())) {
         return 0.0;
      } else {
         Pair pair = PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec);
         Vec3 vec2 = (Vec3)pair.component1();
         Vec3 vec3 = (Vec3)pair.component2();
         PathResult pathResult = PathfindingEngine.resolveWalkRoute(
            PathfindingEngine.INSTANCE, PathGeometryHelper.INSTANCE.getSnappedStartPos(), vec2, SHORT_PATH_BUDGET, null, vec3, false, false, 72, null
         );
         if (pathResult != null) {
            List keynodes = pathResult.getKeynodes();
            if (keynodes != null) {
               List list = keynodes;
               Iterable iterable = list;
               Iterator it = iterable.iterator();
               List list2;
               if (!it.hasNext()) {
                  list2 = CollectionsKt.emptyList();
               } else {
                  List list3 = new ArrayList();
                  Object obj = it.next();

                  while (it.hasNext()) {
                     Object item = it.next();
                     KeyNode keyNode = (KeyNode)item;
                     KeyNode keyNode2 = (KeyNode)obj;
                     list3.add(keyNode2.resolveDistance(keyNode));
                     obj = item;
                  }

                  list2 = list3;
               }

               return CollectionsKt.sumOfDouble(list2);
            }
         }

         return null;
      }
   }

   public final boolean isWalkTooDetoured(double doubleVal, Vec3 vec) {
      return doubleVal > MinecraftAccessor.getPlayer().position().distanceTo(vec) * 1.5 + 5.0;
   }

   public final Pair findVisiblePointsAndBlocker(BlockPos pos) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      double value = MinecraftAccessor.getPlayer().blockInteractionRange();
      BlockPos pos2 = null;
      ArrayList list = new ArrayList();

      for (Vec3 vec : ((Iterable<Vec3>)(CHEST_SAMPLE_OFFSETS))) {
         Vec3 vec2 = new Vec3((double)pos.getX() + vec.x, (double)pos.getY() + vec.y, (double)pos.getZ() + vec.z);
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, vec2, false, false, false, false, null, 124, null);
         if (blockHitResult.getType() == HitResult.Type.BLOCK) {
            if (Objects.equals(blockHitResult.getBlockPos(), pos)) {
               if (eyePosition.distanceTo(vec2) <= value && RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, eyePosition, vec2, null, 4, null) == null) {
                  list.add(vec2);
               }
            } else if (pos2 == null
               && PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(blockHitResult.getBlockPos()))
               && eyePosition.distanceTo(WorldUtils.centerOf(blockHitResult.getBlockPos())) <= value) {
               pos2 = blockHitResult.getBlockPos();
            }
         }
      }

      return TuplesKt.to(list, pos2);
   }

   public final Vec3 pickWeightedAimPoint(List list) {
      if (list.size() <= 1) {
         return (Vec3)CollectionsKt.firstOrNull(list);
      } else {
         Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         int idx = 0;

         for (Object item : iterable) {
            Vec3 vec = (Vec3)item;
            Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null);
            double value = Math.hypot(
               (double)Rotation.COMPANION.resolveFactorAlt(rotation.getYaw() - rotationSecondary.getYaw()), (double)(rotation.getPitch() - rotationSecondary.getPitch())
            );
            list2.add(1.0 / (1.0 + value / 10.0));
         }

         List list3 = (List)list2;
         double value2 = Random.Default.nextDouble(CollectionsKt.sumOfDouble(list3));
         Iterator it = list3.iterator();
         int index = 0;

         while (it.hasNext()) {
            idx = index++;
            double value3 = ((Number)it.next()).doubleValue();
            value2 -= value3;
            if (value2 <= 0.0) {
               return (Vec3)list.get(idx);
            }
         }

         return (Vec3)CollectionsKt.last(list);
      }
   }

   public final BlockPos findNearestStandSpot(BlockPos pos, Vec3 vec) {
      double value = MinecraftAccessor.getPlayer().getEyePosition().y - MinecraftAccessor.getPlayer().getY();
      Iterable HORIZONTAL = Plane.HORIZONTAL;
      Collection list = new ArrayList();

      for (Object item : HORIZONTAL) {
         Direction direction = (Direction)item;
         Iterable iterable = RangesKt.downTo(0, -3);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list2.add(pos.relative(direction).offset(0, idx, 0));
         }

         Iterable iterable2 = (List)list2;
         CollectionsKt.addAll(list, iterable2);
      }

      HORIZONTAL = (List)list;
      list = new ArrayList();

      for (Object item2 : HORIZONTAL) {
         BlockPos pos2 = (BlockPos)item2;
         if (INSTANCE.isStandableSpot(pos2) && INSTANCE.isWithinChestSightRange(pos, WorldUtils.bottomCenterOf(pos2).add(0.0, value, 0.0))) {
            list.add(item2);
         }
      }

      HORIZONTAL = (List)list;
      Iterator it2 = HORIZONTAL.iterator();
      Object obj;
      if (!it2.hasNext()) {
         obj = null;
      } else {
         list = (Collection)it2.next();
         if (!it2.hasNext()) {
            obj = list;
         } else {
            BlockPos pos3 = (BlockPos)list;
            double distance = WorldUtils.centerOf(pos3).distanceTo(vec);

            do {
               Object item3 = it2.next();
               BlockPos pos4 = (BlockPos)item3;
               double distance2 = WorldUtils.centerOf(pos4).distanceTo(vec);
               if (Double.compare(distance, distance2) > 0) {
                  list = (Collection)item3;
                  distance = distance2;
               }
            } while (it2.hasNext());

            obj = list;
         }
      }

      BlockPos pos5 = ((BlockPos)(obj));
      if (pos5 != null) {
         return pos5;
      } else {
         double value2 = vec.x - (double)pos.getX() - 0.5;
         double value3 = vec.z - (double)pos.getZ() - 0.5;
         if (Math.abs(value2) > Math.abs(value3)) {
            BlockPos pos6 = pos.offset(value2 > 0.0 ? 1 : -1, 0, 0);
            obj = pos6;
         } else {
            BlockPos pos7 = pos.offset(0, 0, value3 > 0.0 ? 1 : -1);
            obj = pos7;
         }

         return ((BlockPos)(obj));
      }
   }

   public final List findRankedClearableSpots(BlockPos pos, Vec3 vec, double doubleVal) {
      double value = MinecraftAccessor.getPlayer().getEyePosition().y - MinecraftAccessor.getPlayer().getY();
      Vec3 vec2 = WorldUtils.centerOf(pos);
      byte sizeDp = 4;
      Iterable iterable = BlockPos.betweenClosed(pos.offset(-sizeDp, -4, -sizeDp), pos.offset(sizeDp, 1, sizeDp));
      Collection list = new ArrayList();

      for (Object item : iterable) {
         BlockPos pos2 = (BlockPos)item;
         BlockPos pos3 = pos2.immutable();
         Vec3 vec3 = WorldUtils.bottomCenterOf(pos3).add(0.0, value, 0.0);
         Pair pair2;
         if (!(vec3.distanceTo(vec2) > doubleVal) && INSTANCE.isStandableSpot(pos3)) {
            Integer intVal = INSTANCE.countMineableLineBlockers(vec3, pos);
            if (intVal != null) {
               int idx = intVal;
               pair2 = TuplesKt.to(pos3, idx);
            } else {
               pair2 = null;
            }
         } else {
            pair2 = null;
         }

         if (pair2 != null) {
            Pair pair3 = pair2;
            list.add(pair3);
         }
      }

      Iterable iterable2 = (List)list;
      Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) pair -> PowderChestGeometry.extractBlockerCountKey((kotlin.Pair) pair)), ((kotlin.jvm.functions.Function1) pair -> PowderChestGeometry.extractDistanceKey(vec, (kotlin.Pair) pair))};
      return CollectionsKt.sortedWith(iterable2, ComparisonsKt.compareBy(callbacks));
   }

   private Integer countMineableLineBlockers(Vec3 vec, BlockPos pos) {
      Vec3 vec2 = WorldUtils.centerOf(pos);
      int idx = (int)(vec.distanceTo(vec2) / 0.1);
      HashSet set = new HashSet();
      int index = 0;
      for (; index <= idx; index++) {
            BlockPos pos2 = BlockPos.containing(vec.lerp(vec2, (double)index / (double)RangesKt.coerceAtLeast(idx, 1)));
            if (!Objects.equals(pos2, pos) && !set.contains(pos2)) {
               BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos2);
               if (!PowderBlockClassifier.isOpenOrWater(blockStateOrCached)) {
                  if (!PowderTunnelScanner.INSTANCE.isMineableBlock(blockStateOrCached)) {
                     return null;
                  }

                  set.add(pos2);
               }
            }

                  }

      return set.size();
   }

   public final boolean isStandableSpot(BlockPos pos) {
      return !PowderBlockClassifier.isOpenOrWater(WorldUtils.getBlockStateOrCached(pos.below()))
         && PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.bottomCenterOf(pos));
   }

   public static final Comparable extractBlockerCountKey(Pair pair) {
      return (Comparable)pair.getSecond();
   }

   public static final Comparable extractDistanceKey(Vec3 vec, Pair pair) {
      return WorldUtils.bottomCenterOf((BlockPos)pair.getFirst()).distanceTo(vec);
   }

   static {
      Vec3[] vecs = new Vec3[]{
         new Vec3(0.5, 0.5, 0.5),
         new Vec3(0.5, 0.75, 0.5),
         new Vec3(0.5, 0.25, 0.5),
         new Vec3(0.2, 0.5, 0.5),
         new Vec3(0.8, 0.5, 0.5),
         new Vec3(0.5, 0.5, 0.2),
         new Vec3(0.5, 0.5, 0.8),
         new Vec3(0.2, 0.75, 0.2),
         new Vec3(0.8, 0.75, 0.2),
         new Vec3(0.2, 0.75, 0.8),
         new Vec3(0.8, 0.75, 0.8)
      };
      CHEST_SAMPLE_OFFSETS = CollectionsKt.listOf(vecs);
   }
}
