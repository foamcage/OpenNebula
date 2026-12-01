package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.Instant;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.bacte.AutonullCombatHandler;
public final class SnakePositioningSolver {
   public static final SnakePositioningSolver INSTANCE = new SnakePositioningSolver();

   public final boolean isSnakeBlock(BlockPos pos) {
      return LivingCaveSnakesFeature.INSTANCE.canBlock(WorldUtils.getBlockStateOrCached(pos).getBlock());
   }

   public final double getBlockReach() {
      return MinecraftAccessor.getPlayer().blockInteractionRange();
   }

   public final boolean canMineBlockFrom(BlockPos pos, Vec3 vec, double doubleVal) {
      return Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, pos, doubleVal, vec, true, false, false, false, false, false, false, null, 2032, null
         )
         != null;
   }

   public static boolean canMineBlockFromDefault(SnakePositioningSolver snakePositioningSolver, BlockPos pos, Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec = MinecraftAccessor.getPlayer().getEyePosition();
      }

      if ((idx & 4) != 0) {
         doubleVal = snakePositioningSolver.getBlockReach();
      }

      return snakePositioningSolver.canMineBlockFrom(pos, vec, doubleVal);
   }

   public final LivingMetalSnake selectBestSnake(Vec3 vec, java.util.UUID uuid, Function1 callback) {
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      LivingMetalZone currentZoneByY = LivingCaveZoneCache.INSTANCE.getCurrentZoneByY();
      double blockReach = this.getBlockReach();
      Instant instant = System.INSTANCE.now();
      Sequence sequence = SequencesKt.filter(
         SequencesKt.mapNotNull(
            SequencesKt.filter(
               SequencesKt.filter(CollectionsKt.asSequence(LivingCaveSnakesFeature.INSTANCE.getITEMS()), ((kotlin.jvm.functions.Function1) livingMetalSnake -> SnakePositioningSolver.isEligibleSnake(callback, (LivingMetalSnake) livingMetalSnake))),
               ((kotlin.jvm.functions.Function1) livingMetalSnake -> SnakePositioningSolver.isSnakeFresh(instant, (LivingMetalSnake) livingMetalSnake))
            ),
            ((kotlin.jvm.functions.Function1) livingMetalSnake -> SnakePositioningSolver.scoreSnakeDistance(blockReach, currentZoneByY, vec2, (LivingMetalSnake) livingMetalSnake))
         ),
         ((kotlin.jvm.functions.Function1) pair -> SnakePositioningSolver.isSnakeUncontested(uuid, (kotlin.Pair) pair))
      );
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Pair pair2 = (Pair)item;
            LivingMetalSnake livingMetalSnake2 = (LivingMetalSnake)pair2.component1();
            double value = ((Number)pair2.component2()).doubleValue();
            double value2 = value
               + (vec != null ? vec.distanceTo(WorldUtils.centerOf(livingMetalSnake2.getHead())) : 0.0)
               + (double)livingMetalSnake2.getLength() * 3.0;

            do {
               Object item2 = it.next();
               Pair pair3 = (Pair)item2;
               LivingMetalSnake livingMetalSnake3 = (LivingMetalSnake)pair3.component1();
               double value3 = ((Number)pair3.component2()).doubleValue();
               double value4 = value3
                  + (vec != null ? vec.distanceTo(WorldUtils.centerOf(livingMetalSnake3.getHead())) : 0.0)
                  + (double)livingMetalSnake3.getLength() * 3.0;
               if (Double.compare(value2, value4) > 0) {
                  item = item2;
                  value2 = value4;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      Pair pair4 = (Pair)obj;
      return pair4 != null ? (LivingMetalSnake)pair4.getFirst() : null;
   }

   private boolean isClaimedByOtherPlayer(LivingMetalSnake livingMetalSnake, java.util.UUID uuid2) {
      return VeinContestTracker.INSTANCE.findEarliestClaimOnBlocks(livingMetalSnake.getBlocks(), ((kotlin.jvm.functions.Function1) uuid -> SnakePositioningSolver.matchesExcludedUuid(uuid2, (java.util.UUID) uuid))) != null;
   }

   public final int countReachableBlocks(List list, Vec3 vec, double doubleVal) {
      Iterable iterable = list;
      int idx;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            if (INSTANCE.canMineBlockFrom(pos, vec, doubleVal)) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      return idx;
   }

   public static int countReachableBlocksDefault(SnakePositioningSolver snakePositioningSolver, List list, Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec = MinecraftAccessor.getPlayer().getEyePosition();
      }

      if ((idx & 4) != 0) {
         doubleVal = snakePositioningSolver.getBlockReach();
      }

      return snakePositioningSolver.countReachableBlocks(list, vec, doubleVal);
   }

   public final SnakePositioningSolver.StandingSpot findBestStandingSpot(List list, Function1 callback, Function1 callback2) {
      double value = this.getBlockReach() - 0.3;
      BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
      BlockPos pos2 = (BlockPos)CollectionsKt.last(list);
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      byte sizeDp = 0;

      for (Object item : iterable) {
         BlockPos pos3 = (BlockPos)item;
         list2.add(WorldUtils.centerOf(pos3));
      }

      List list3 = (List)list2;
      SnakePositioningSolver.StandingSpot standingSpot = null;
      double value2 = 0.0;
      value2 = Double.MAX_VALUE;
      BlockPos pos4 = (BlockPos)list.get(list.size() / 2);
      sizeDp = 7;
      ClientLevel level = MinecraftAccessor.getLevel();
      double eyeHeight = (double)MinecraftAccessor.getPlayer().getEyeHeight();
      LivingMetalZone currentZoneByY = LivingCaveZoneCache.INSTANCE.getCurrentZoneByY();
      Iterable items = LivingCaveSnakesFeature.INSTANCE.getITEMS();
      Collection set = new HashSet();

      for (Object item2 : items) {
         LivingMetalSnake livingMetalSnake = (LivingMetalSnake)item2;
         Iterable blocks = livingMetalSnake.getBlocks();
         CollectionsKt.addAll(set, blocks);
      }

      HashSet set2 = (HashSet)set;

      for (BlockPos pos5 : BlockPos.betweenClosed(pos4.offset(-sizeDp, -6, -sizeDp), pos4.offset(sizeDp, 2, sizeDp))) {
         BlockPos pos6 = pos5.immutable();
         if (LivingCaveZoneCache.INSTANCE.isFloorBlockInZone(pos6, currentZoneByY) && !set2.contains(pos6) && !(Boolean)callback2.invoke(pos6)) {
            BlockState blockState = level.getBlockState(pos6);
            if (!(blockState.getBlock() instanceof FenceBlock) && !LivingCaveSnakesFeature.INSTANCE.canBlock(blockState.getBlock())) {
               VoxelShape collisionShape = blockState.getCollisionShape(level, pos6);
               if (!collisionShape.isEmpty()) {
                  Vec3 vec = new Vec3((double)pos6.getX() + 0.5, (double)pos6.getY() + collisionShape.max(Axis.Y), (double)pos6.getZ() + 0.5);
                  if (!(Boolean)callback.invoke(vec) && PlayerSpatialUtil.isStandableBlock(pos6)) {
                     Vec3 vec2 = vec.add(0.0, eyeHeight, 0.0);
                     Iterable iterable2 = list3;
                     boolean flag;
                     if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                        flag = true;
                     } else {
                        label128: {
                           for (Object item3 : iterable2) {
                              Vec3 vec3 = (Vec3)item3;
                              if (vec2.distanceTo(vec3) <= value + 1.0) {
                                 flag = false;
                                 break label128;
                              }
                           }

                           flag = true;
                        }
                     }

                     if (!flag) {
                        int idx = INSTANCE.countReachableBlocks(list, vec2, value);
                        if (idx != 0) {
                           double value3 = INSTANCE.canMineBlockFrom(pos2, vec2, value) ? 1.0 : 0.0;
                           double value4 = WorldUtils.blockDistance(pos6, pos) * 0.5 - ((double)idx + value3) * 3.0;
                           if (value4 < value2) {
                              value2 = value4;
                              standingSpot = new SnakePositioningSolver.StandingSpot(pos6, idx);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return standingSpot;
   }

   public static SnakePositioningSolver.StandingSpot findBestStandingSpotDefault(SnakePositioningSolver snakePositioningSolver, List list, Function1 callback, Function1 callback2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         callback = ((kotlin.jvm.functions.Function1) vec -> SnakePositioningSolver.allowAllEyePositions((Vec3) vec));
      }

      if ((idx & 4) != 0) {
         callback2 = ((kotlin.jvm.functions.Function1) pos -> SnakePositioningSolver.allowAllStandBlocks((BlockPos) pos));
      }

      return snakePositioningSolver.findBestStandingSpot(list, callback, callback2);
   }

   public final BlockPos findSpotForTargetBlock(BlockPos pos, List list, Function1 callback, Function1 callback2, double doubleVal) {
      double value = doubleVal - 0.3;
      BlockPos pos2 = MinecraftAccessor.getPlayer().blockPosition();
      Vec3 vec = WorldUtils.centerOf(pos);
      BlockPos pos3 = null;
      double value2 = 0.0;
      value2 = Double.MAX_VALUE;
      byte sizeDp = 6;
      ClientLevel level = MinecraftAccessor.getLevel();
      double eyeHeight = (double)MinecraftAccessor.getPlayer().getEyeHeight();
      LivingMetalZone currentZoneByY = LivingCaveZoneCache.INSTANCE.getCurrentZoneByY();
      Iterable items = LivingCaveSnakesFeature.INSTANCE.getITEMS();
      Collection set = new HashSet();

      for (Object item : items) {
         LivingMetalSnake livingMetalSnake = (LivingMetalSnake)item;
         Iterable blocks = livingMetalSnake.getBlocks();
         CollectionsKt.addAll(set, blocks);
      }

      HashSet set2 = (HashSet)set;

      for (BlockPos pos4 : BlockPos.betweenClosed(pos.offset(-sizeDp, -6, -sizeDp), pos.offset(sizeDp, 2, sizeDp))) {
         BlockPos pos5 = pos4.immutable();
         if (LivingCaveZoneCache.INSTANCE.isFloorBlockInZone(pos5, currentZoneByY) && !set2.contains(pos5) && !(Boolean)callback2.invoke(pos5)) {
            BlockState blockState = level.getBlockState(pos5);
            if (!(blockState.getBlock() instanceof FenceBlock) && !LivingCaveSnakesFeature.INSTANCE.canBlock(blockState.getBlock())) {
               VoxelShape collisionShape = blockState.getCollisionShape(level, pos5);
               if (!collisionShape.isEmpty()) {
                  Vec3 vec2 = new Vec3((double)pos5.getX() + 0.5, (double)pos5.getY() + collisionShape.max(Axis.Y), (double)pos5.getZ() + 0.5);
                  if (!(Boolean)callback.invoke(vec2) && PlayerSpatialUtil.isStandableBlock(pos5)) {
                     Vec3 vec3 = vec2.add(0.0, eyeHeight, 0.0);
                     if (!(vec3.distanceTo(vec) > value + 1.0) && INSTANCE.canMineBlockFrom(pos, vec3, value)) {
                        Iterable iterable = list;
                        int idx;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           idx = 0;
                        } else {
                           int index = 0;

                           for (Object item2 : iterable) {
                              BlockPos pos6 = (BlockPos)item2;
                              if (INSTANCE.canMineBlockFrom(pos6, vec3, value)) {
                                 if (++index < 0) {
                                    CollectionsKt.throwCountOverflow();
                                 }
                              }
                           }

                           idx = index;
                        }

                        int index2 = idx;
                        double value3 = WorldUtils.blockDistance(pos5, pos2) * 2.0 - (double)index2 * 1.5;
                        if (value3 < value2) {
                           value2 = value3;
                           pos3 = pos5;
                        }
                     }
                  }
               }
            }
         }
      }

      return pos3;
   }

   public static BlockPos findSpotForTargetBlockDefault(
      SnakePositioningSolver snakePositioningSolver, BlockPos pos2, List list, Function1 callback, Function1 callback2, double doubleVal, int idx, Object obj
   ) {
      if ((idx & 2) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 4) != 0) {
         callback = ((kotlin.jvm.functions.Function1) vec -> SnakePositioningSolver.allowAllTargetEyePositions((Vec3) vec));
      }

      if ((idx & 8) != 0) {
         callback2 = ((kotlin.jvm.functions.Function1) pos -> SnakePositioningSolver.allowAllTargetStandBlocks((BlockPos) pos));
      }

      if ((idx & 16) != 0) {
         doubleVal = snakePositioningSolver.getBlockReach();
      }

      return snakePositioningSolver.findSpotForTargetBlock(pos2, list, callback, callback2, doubleVal);
   }

   public final BlockPos findCloserSpotTowardHead(BlockPos pos, BlockPos pos2, Function1 callback) {
      double value = this.getBlockReach() - 0.8;
      Vec3 vec = WorldUtils.centerOf(pos2);
      Vec3 vec2 = WorldUtils.centerOf(pos);
      double value2 = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) - 1.0;
      BlockPos pos3 = MinecraftAccessor.getPlayer().blockPosition();
      BlockPos pos4 = null;
      double value3 = 0.0;
      value3 = Double.MAX_VALUE;
      byte sizeDp = 6;
      ClientLevel level = MinecraftAccessor.getLevel();
      double eyeHeight = (double)MinecraftAccessor.getPlayer().getEyeHeight();
      LivingMetalZone currentZoneByY = LivingCaveZoneCache.INSTANCE.getCurrentZoneByY();
      Iterable items = LivingCaveSnakesFeature.INSTANCE.getITEMS();
      Collection set = new HashSet();

      for (Object item : items) {
         LivingMetalSnake livingMetalSnake = (LivingMetalSnake)item;
         Iterable blocks = livingMetalSnake.getBlocks();
         CollectionsKt.addAll(set, blocks);
      }

      HashSet set2 = (HashSet)set;

      for (BlockPos pos5 : BlockPos.betweenClosed(pos.offset(-sizeDp, -6, -sizeDp), pos.offset(sizeDp, 2, sizeDp))) {
         BlockPos pos6 = pos5.immutable();
         if (LivingCaveZoneCache.INSTANCE.isFloorBlockInZone(pos6, currentZoneByY) && !set2.contains(pos6) && !(Boolean)callback.invoke(pos6)) {
            BlockState blockState = level.getBlockState(pos6);
            if (!(blockState.getBlock() instanceof FenceBlock) && !LivingCaveSnakesFeature.INSTANCE.canBlock(blockState.getBlock())) {
               VoxelShape collisionShape = blockState.getCollisionShape(level, pos6);
               if (!collisionShape.isEmpty()) {
                  Vec3 vec3 = new Vec3((double)pos6.getX() + 0.5, (double)pos6.getY() + collisionShape.max(Axis.Y), (double)pos6.getZ() + 0.5);
                  if (true && PlayerSpatialUtil.isStandableBlock(pos6)) {
                     Vec3 vec4 = vec3.add(0.0, eyeHeight, 0.0);
                     double distance = vec4.distanceTo(vec);
                     if (!(distance > value2) && !(vec4.distanceTo(vec2) > value + 1.0) && INSTANCE.canMineBlockFrom(pos, vec4, value)) {
                        double value4 = distance + WorldUtils.blockDistance(pos6, pos3) * 0.5;
                        if (value4 < value3) {
                           value3 = value4;
                           pos4 = pos6;
                        }
                     }
                  }
               }
            }
         }
      }

      return pos4;
   }

   public final double distancePointToSegment(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      Vec3 vec4 = vec3.subtract(vec2);
      double value = vec4.lengthSqr();
      if (value == 0.0) {
         return vec.distanceTo(vec2);
      } else {
         double value2 = RangesKt.coerceIn(vec.subtract(vec2).dot(vec4) / value, 0.0, 1.0);
         return vec.distanceTo(vec2.add(vec4.scale(value2)));
      }
   }

   public final String formatSnakeSummary(List list) {
      Iterable iterable = list;
      Map map = GroupingKt.eachCount(new SnakePositioningSolver.BlockNameGrouping(iterable));
      BlockPos pos = (BlockPos)CollectionsKt.firstOrNull(list);
      return list.size() + " blocks, head " + (pos != null ? pos.toShortString() : null) + " (" + map + ")";
   }

   public static final boolean isEligibleSnake(Function1 callback, LivingMetalSnake livingMetalSnake) {
      return livingMetalSnake.getLength() >= 2 && !(Boolean)callback.invoke(livingMetalSnake);
   }

   public static final boolean isSnakeFresh(Instant instant, LivingMetalSnake livingMetalSnake) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, livingMetalSnake.getLastHeadAdvanceTime()), SnakeStepTimeout.computeStepTimeout(livingMetalSnake))
         <= 0;
   }

   public static final Pair scoreSnakeDistance(double doubleVal, LivingMetalZone livingMetalZone, Vec3 vec, LivingMetalSnake livingMetalSnake) {
      Vec3 vec2 = WorldUtils.centerOf(livingMetalSnake.getHead());
      LivingMetalZone livingMetalZone2 = LivingCaveZoneCache.INSTANCE.findReachableZoneForBlock(livingMetalSnake.getHead(), doubleVal);
      if (livingMetalZone2 == null) {
         return null;
      } else {
         LivingMetalZone livingMetalZone3 = livingMetalZone2;
         Vec3 vec3 = livingMetalZone3 == livingMetalZone ? vec : LivingCaveFloorNavigator.COMPANION.resolvePositionPrimary(livingMetalZone3);
         if (vec2.distanceTo(vec3) > 40.0) {
            return null;
         } else {
            double value = livingMetalZone3 == livingMetalZone ? 0.0 : vec.distanceTo(LivingCaveFloorNavigator.COMPANION.resolvePosition(livingMetalZone3)) + 10.0;
            return TuplesKt.to(livingMetalSnake, value + vec2.distanceTo(vec3));
         }
      }
   }

   public static final boolean isSnakeUncontested(java.util.UUID uuid, Pair pair) {
      LivingMetalSnake livingMetalSnake = (LivingMetalSnake)pair.component1();
      return !INSTANCE.isClaimedByOtherPlayer(livingMetalSnake, uuid) && AutonullCombatHandler.INSTANCE.resolveNearbyPlayerThreat(livingMetalSnake.getBlocks()) == null;
   }

   public static final boolean matchesExcludedUuid(java.util.UUID uuid, java.util.UUID uuid2) {
      return Objects.equals(uuid2, uuid);
   }

   public static final boolean allowAllEyePositions(Vec3 vec) {
      return false;
   }

   public static final boolean allowAllStandBlocks(BlockPos pos) {
      return false;
   }

   public static final boolean allowAllTargetEyePositions(Vec3 vec) {
      return false;
   }

   public static final boolean allowAllTargetStandBlocks(BlockPos pos) {
      return false;
   }

   public static final class BlockNameGrouping implements Grouping {
      public final Iterable source;

      public BlockNameGrouping(Iterable source2) {
         this.source = source2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.source.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         BlockPos pos = (BlockPos)obj;
         return WorldUtils.getBlockStateOrCached(pos).getBlock().getName().getString();
      }
   }

   public static final class StandingSpot {
      public final BlockPos position;
      public final int reachableCount;

      public StandingSpot(BlockPos position2, int reachableCount2) {
         this.position = position2;
         this.reachableCount = reachableCount2;
      }

      public final BlockPos getPosition() {
         return this.position;
      }

      public final int getReachableCount() {
         return this.reachableCount;
      }
   }
}
