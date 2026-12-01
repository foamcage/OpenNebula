package zip.nebula.client.feature.mining.powder;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
public final class PowderTunnelScanner {
   public static final PowderTunnelScanner INSTANCE;
   public static final List NON_MINEABLE_KEYWORDS;
   public static final Set EXPLICIT_MINEABLE_PATHS;
   public static final List STRUCTURE_BLOCK_KEYWORDS;
   public static final HashMap structureBlockCache;
   public static final HashMap mineableBlockCache;
   public static final Set HARDSTONE_ONLY_PATHS;
   public static final HashMap hardstoneOnlyCache;
   public static boolean hardstoneOnlyMode;
   public static final HashSet refusedChunkCells;
   public static final Lazy SPOT_SEARCH_RING_OFFSETS;

   public final Double distanceToFirstObstacleAhead(Vec3 vec, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ClientLevel level = MinecraftAccessor.getLevel();
      Vec3 vec2 = player.position();
      int y = player.blockPosition().getY();
      Double value = null;
      byte sizeDp = 5;
      int idx = (int)Math.floor(vec2.x) - sizeDp;
      int index = (int)Math.floor(vec2.x) + sizeDp;
      for (; idx <= index; idx++) {
            int index2 = (int)Math.floor(vec2.z) - sizeDp;
            int index3 = (int)Math.floor(vec2.z) + sizeDp;
            for (; index2 <= index3; index2++) {
                  double value2 = (double)idx + 0.5 - vec2.x;
                  double value3 = (double)index2 + 0.5 - vec2.z;
                  double value4 = value2 * vec.x + value3 * vec.z;
                  if (!(value4 <= 0.0) && !(value4 > 4.5) && (value == null || !(value4 >= value)) && this.isColumnBlockingForwardPath(idx, index2, vec)) {
                     int index4 = y;

                     for (int i = y + 2; index4 < i; index4++) {
                        BlockPos pos = new BlockPos(idx, index4, index2);
                        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
                        if (!PowderBlockClassifier.isOpenOrWater(blockStateOrCached)
                           && !(blockStateOrCached.getBlock() instanceof ChestBlock)
                           && (!blockStateOrCached.getCollisionShape(level, pos).isEmpty() || Objects.equals(blockStateOrCached.getBlock(), Blocks.COBWEB))
                           && (!this.isMineableBlock(blockStateOrCached) || (Boolean)callback.invoke(pos) || this.isRefusedBlock(pos))) {
                           value = value4;
                           break;
                        }
                     }
                  }

            }

      }

      return value;
   }

   public static PowderTunnelScanner.SliceKind classifyTunnelSliceDefault(
      PowderTunnelScanner powderTunnelScanner,
      CachedBlockAccessor cachedBlockAccessor,
      Vec3 vec,
      Vec3 vec2,
      Vec3 vec3,
      int idx,
      Function1 callback,
      StringBuilder stringBuilder,
      int[] idxs,
      boolean flag,
      int index,
      Object obj
   ) {
      if ((index & 64) != 0) {
         stringBuilder = null;
      }

      if ((index & 128) != 0) {
         idxs = null;
      }

      if ((index & 256) != 0) {
         flag = false;
      }

      return powderTunnelScanner.classifyTunnelSlice(cachedBlockAccessor, vec, vec2, vec3, idx, callback, stringBuilder, idxs, flag);
   }


   public static final List buildSearchRingOffsets() {
      Iterable iterable = RangesKt.step(new IntRange(-24, 24), 2);
      Collection list = new ArrayList();
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         int index = idx;
         Iterable iterable2 = RangesKt.step(new IntRange(-24, 24), 2);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
         Iterator it2 = iterable2.iterator();

         while (it2.hasNext()) {
            int index2 = ((IntIterator)it2).nextInt();
            list2.add(TuplesKt.to(index, index2));
         }

         Iterable iterable3 = (List)list2;
         CollectionsKt.addAll(list, iterable3);
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         int index3 = ((Number)pair.component1()).intValue();
         int index4 = ((Number)pair.component2()).intValue();
         if (index3 * index3 + index4 * index4 <= 576) {
            list.add(item);
         }
      }

      iterable = (List)list;
      return CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         int cmpIdx = ((Number)cmpPair.component1()).intValue();
         int cmpIdx2 = ((Number)cmpPair.component2()).intValue();
         Comparable cmpComparable = cmpIdx * cmpIdx + cmpIdx2 * cmpIdx2;
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         cmpIdx = ((Number)cmpPair.component1()).intValue();
         cmpIdx2 = ((Number)cmpPair.component2()).intValue();
         return ComparisonsKt.compareValues(cmpComparable2, cmpIdx * cmpIdx + cmpIdx2 * cmpIdx2);
      }));
   }

   public static final String formatInvalidStartLog(BlockPos pos, boolean flag) {
      return "Stone around " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + ": " + (flag ? "in the Nucleus" : "outside the area") + ", not a start";
   }

   PowderTunnelScanner.SliceKind classifyTunnelSlice(
      CachedBlockAccessor cachedBlockAccessor, Vec3 vec, Vec3 vec2, Vec3 vec3, int idx, Function1 callback, StringBuilder stringBuilder, int[] idxs, boolean flag
   ) {
        return PowderTunnelScannerTasks.classifyTunnelSlice(this, cachedBlockAccessor, vec, vec2, vec3, idx, callback, stringBuilder, idxs, flag);
    }

   boolean isColumnBlockingForwardPath(int idx, int index, Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      double value = (double)idx + 0.5 - player.getX();
      double value2 = (double)index + 0.5 - player.getZ();
      if (Math.abs(-value * vec.z + value2 * vec.x) > 0.8) {
         return false;
      } else {
         double value3 = 0.5 + (double)player.getBbWidth() / 2.0;
         Double value4 = this.axisEntryTime(value, vec.x, value3);
         if (value4 != null) {
            double value5 = value4;
            value4 = this.axisEntryTime(value2, vec.z, value3);
            if (value4 != null) {
               double value6 = value4;
               double value7 = value5 >= value6 ? vec.z * vec.z : vec.x * vec.x;
               return value7 < 0.7;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   boolean isStructureBlock(BlockState blockState) {
      if (PowderBlockClassifier.isOpenOrWater(blockState)) {
         return false;
      } else {
         Map map = structureBlockCache;
         Block block = blockState.getBlock();
         Object obj = map.get(block);
         Object item;
         if (obj == null) {
            String blockPath = INSTANCE.getBlockPath(blockState.getBlock());
            Iterable iterable = STRUCTURE_BLOCK_KEYWORDS;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object item2 = it.next();
                  String str = (String)item2;
                  if (blockPath.contains(str)) {
                     flag = true;
                     break;
                  }
               }
            }

            Boolean boolVal = flag;
            map.put(block, boolVal);
            item = boolVal;
         } else {
            item = obj;
         }

         return (Boolean)item;
      }
   }

   public final PowderTunnelScanner.MiningSpot findNearestMiningSpot(BlockPos pos, Function1 callback, Function1 callback2) {
        return PowderTunnelScannerTasks.findNearestMiningSpot(this, pos, callback, callback2);
    }

   public static final String formatTooFewMineableLog(BlockPos pos, IntRef intRef) {
      return "Stone around " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + ": " + intRef.element + " of 50 blocks mineable, fewer than 6";
   }

   public final List collectTunnelFaceBlocks(Vec3 vec, double doubleVal, Vec3 vec2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      Vec3 vec3 = player.position();
      int y = player.blockPosition().getY();
      double value = doubleVal / 2.0;
      double value2 = -vec.z;
      double x = vec.x;
      double value3 = 4.5 + value + 1.0;
      ArrayList list = new ArrayList();
      int idx = (int)Math.floor(vec3.x - value3);
      int index = (int)Math.floor(vec3.x + value3);
      for (; idx <= index; idx++) {
            int index2 = (int)Math.floor(vec3.z - value3);
            int index3 = (int)Math.floor(vec3.z + value3);
            for (; index2 <= index3; index2++) {
                  double value4 = (double)idx + 0.5 - vec3.x;
                  double value5 = (double)index2 + 0.5 - vec3.z;
                  double value6 = value4 * vec.x + value5 * vec.z;
                  if (!(value6 <= 0.0)
                     && !(value6 > 4.5)
                     && !(Math.abs(((double)idx + 0.5 - vec2.x) * value2 + ((double)index2 + 0.5 - vec2.z) * x) > value)
                     && (!(value6 < 1.0) || !(Math.abs(value4 * value2 + value5 * x) > 0.8))) {
                     int index4 = y;

                     for (int i = y + 3; index4 < i; index4++) {
                        if (this.isMineableBlock(cachedBlockAccessor.getBlockState(idx, index4, index2))) {
                           list.add(new PowderTunnelScanner.FaceBlock(new BlockPos(idx, index4, index2), value6));
                        }
                     }
                  }

            }

      }

      List list2 = list;
      if (list2.size() > 1) {
         CollectionsKt.sortWith(list2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         PowderTunnelScanner.FaceBlock cmpFaceBlock = (PowderTunnelScanner.FaceBlock)_cmpA2;
         Comparable cmpAlong = cmpFaceBlock.getAlong();
         cmpFaceBlock = (PowderTunnelScanner.FaceBlock)_cmpB2;
         Comparable cmpComparable = cmpAlong;
         return ComparisonsKt.compareValues(cmpComparable, cmpFaceBlock.getAlong());
      }));
      }

      return list;
   }

   boolean isStepUpHalfBlock(BlockState blockState, int idx, int index, int offset) {
      VoxelShape collisionShape = blockState.getCollisionShape(MinecraftAccessor.getLevel(), new BlockPos(idx, index, offset));
      return !collisionShape.isEmpty() && collisionShape.max(Axis.Y) <= 0.5;
   }

   public final void markServerRefusedBlock(BlockPos pos) {
      refusedChunkCells.add(this.packRefusedCellKey(pos.getX(), pos.getY(), pos.getZ()));
   }

   boolean isStandableMiningSpot(CachedBlockAccessor cachedBlockAccessor, BlockPos pos) {
      BlockState blockState = cachedBlockAccessor.getBlockState(pos.getX(), pos.getY() - 1, pos.getZ());
      if (PowderBlockClassifier.isSolidNonWeb(blockState) && !PowderBlockClassifier.isLava(blockState)) {
         BlockPos pos2 = pos.below();
         VoxelShape collisionShape = blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos2);
         return (!collisionShape.isEmpty() && !(collisionShape.max(Axis.Y) < 1.0)) && (PowderBlockClassifier.isOpenOrWater(cachedBlockAccessor.getBlockState(pos.getX(), pos.getY(), pos.getZ()))
               && PowderBlockClassifier.isOpenOrWater(cachedBlockAccessor.getBlockState(pos.getX(), pos.getY() + 1, pos.getZ())));
      } else {
         return false;
      }
   }

   public final double measureLocalMineableDensity(BlockPos pos, Function1 callback) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      int idx = 0;
      int index = 0;

      for (int i = -8; i < 9; i++) {
         for (int j = -8; j < 9; j++) {
            if (i * i + j * j <= 64) {
               int index2 = pos.getX() + i;
               int index3 = pos.getZ() + j;
               if ((Boolean)callback.invoke(new Vec3((double)index2 + 0.5, (double)pos.getY(), (double)index3 + 0.5))) {
                  for (int k = 0; k < 2; k++) {
                     index++;
                     if (this.isMineableBlock(cachedBlockAccessor.getBlockState(index2, pos.getY() + k, index3)) && !this.isInRefusedCell(index2, pos.getY() + k, index3)) {
                        idx++;
                     }
                  }
               }
            }
         }
      }

      return index == 0 ? 0.0 : (double)idx / (double)index;
   }

   public static final String identityStoneAroundLog(String str) {
      return str;
   }

   public final boolean isBlockInForwardCorridor(BlockPos pos, Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      int idx = pos.getY() - player.blockPosition().getY();
      return !((!(0 <= idx) || (idx >= 2))) && (this.isColumnBlockingForwardPath(pos.getX(), pos.getZ(), vec));
   }

   public static final CharSequence formatCrossSectionCell(
      double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, CachedBlockAccessor cachedBlockAccessor, int idx, int offset, int step, int cursor
   ) {
      int index = (int)Math.floor(doubleVal + doubleVal2 * (double)cursor);
      int index2 = (int)Math.floor(doubleVal3 + doubleVal4 * (double)cursor);
      BlockState blockState = cachedBlockAccessor.getBlockState(index, idx + offset, index2);
      int index3 = PowderBlockClassifier.isOpenOrWater(blockState)
         ? 46
         : (PowderBlockClassifier.isLava(blockState) ? 76 : (blockState.getBlock() instanceof ChestBlock ? 67 : (INSTANCE.isMineableBlock(blockState) ? 83 : 88)));
      return Math.abs(cursor) == step ? "[" + index3 + "]" : String.valueOf((char)index3);
   }

   public final PowderTunnelScanner.TunnelProbe probeTunnelAhead(double doubleVal, Function1 callback) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      Vec3 vec2 = this.yawToHorizontalDirection(doubleVal);
      Vec3 vec3 = new Vec3(-vec2.z, 0.0, vec2.x);
      int idx = -1;
      int index = 0;
      int[] idxs = new int[1];

      for (int i = 1; i < 15; i++) {
         StringBuilder sb = new StringBuilder();
         PowderTunnelScanner.SliceKind sliceKind = classifyTunnelSliceDefault(this, cachedBlockAccessor, vec2, vec3, vec, i, callback, sb, idxs, false, 256, null);
         if (sliceKind == PowderTunnelScanner.SliceKind.STONE) {
            if (idx < 0) {
               idx = i - 1;
            }

            index++;
         } else if (idx >= 0 || sliceKind != PowderTunnelScanner.SliceKind.OPEN || i > 8) {
            String str = switch (sliceKind) {
               case OPEN -> "open space";
               case VOID -> "void (" + sb + ")";
               default -> "blocked (" + sb + ")";
            };
            boolean flag = sliceKind == PowderTunnelScanner.SliceKind.BLOCKED && KotlinReflectBridge.StringsKt_startsWith$default_3(sb, "structure", false, 2, null);
            int index2;
            if (sliceKind.isOpenOrVoid()) {
               Iterable iterable = RangesKt.until(i, i + 14);
               ArrayList list = new ArrayList();

               for (Object item : iterable) {
                  int index3 = ((Number)item).intValue();
                  if (!classifyTunnelSliceDefault(INSTANCE, cachedBlockAccessor, vec2, vec3, vec, index3, callback, null, null, false, 448, null).isOpenOrVoid()) {
                     break;
                  }

                  list.add(item);
               }

               index2 = list.size();
            } else {
               index2 = 0;
            }

            int index4 = index2;
            return new PowderTunnelScanner.TunnelProbe(
               doubleVal, idx < 0 ? i - 1 : idx, index, str + " " + i + " blocks ahead", flag, i, idxs[0], index4, sliceKind == PowderTunnelScanner.SliceKind.VOID
            );
         }
      }

      return new PowderTunnelScanner.TunnelProbe(doubleVal, RangesKt.coerceAtLeast(idx, 0), index, null);
   }

   List getSearchRingOffsets() {
      Lazy lazy = SPOT_SEARCH_RING_OFFSETS;
      return (List)lazy.getValue();
   }

   public final boolean isHardstoneOrOre(BlockState blockState) {
      boolean flag = false;
      if (!PowderBlockClassifier.isOpenOrWater(blockState) && !PowderBlockClassifier.isLava(blockState) && !(blockState.getBlock() instanceof ChestBlock)) {
         Map map = hardstoneOnlyCache;
         Block block = blockState.getBlock();
         Object obj = map.get(block);
         Object item;
         if (obj == null) {
            label61: {
               label73: {
                  String blockPath = INSTANCE.getBlockPath(blockState.getBlock());
                  if (HARDSTONE_ONLY_PATHS.contains(blockPath) || blockPath.endsWith("_ore")) {
                     if (EXPLICIT_MINEABLE_PATHS.contains(blockPath)) {
                        break label73;
                     }

                     Iterable iterable = NON_MINEABLE_KEYWORDS;
                     boolean matched;
                     if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                        matched = true;
                     } else {
                        Iterator it = iterable.iterator();

                        matched = true;
                        while (it.hasNext()) {

                           Object item2 = it.next();
                           String str = (String)item2;
                           if (blockPath.contains(str)) {
                              matched = false;
                              break;
                           }
                        }
                     }

                     if (matched) {
                        break label73;
                     }
                  }

                  flag = false;
                  break label61;
               }

               flag = true;
            }

            Boolean boolVal = flag;
            map.put(block, boolVal);
            item = boolVal;
         } else {
            item = obj;
         }

         return (Boolean)item;
      } else {
         return false;
      }
   }

   public static PowderTunnelScanner.TunnelCandidate findBestTunnelFromPosDefault(
      PowderTunnelScanner powderTunnelScanner, BlockPos pos, List list, boolean flag, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         flag = true;
      }

      return powderTunnelScanner.findBestTunnelFromPos(pos, list, flag, callback);
   }

   boolean isInRefusedCell(int idx, int index, int offset) {
      return !refusedChunkCells.isEmpty() && refusedChunkCells.contains(this.packRefusedCellKey(idx, index, offset));
   }

   public static final String identityFloorLog(String str) {
      return str;
   }

   public final List findIntersectingBodyObstacles(Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ClientLevel level = MinecraftAccessor.getLevel();
      AABB bounds = player.getBoundingBox().expandTowards(vec.x * 0.5, 0.0, vec.z * 0.5);
      int y = player.blockPosition().getY();
      Vec3 eyePosition = player.getEyePosition();
      Iterable iterable = BlockPos.betweenClosed(
         (int)Math.floor(bounds.minX), y, (int)Math.floor(bounds.minZ), (int)Math.floor(bounds.maxX - 1.0E-7), y + 1, (int)Math.floor(bounds.maxZ - 1.0E-7)
      );
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         list.add(pos.immutable());
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item2 : iterable) {
         BlockPos pos2 = (BlockPos)item2;
         if (INSTANCE.collidesWithBox(WorldUtils.getBlockStateOrCached(pos2), level, pos2, bounds)) {
            list.add(item2);
         }
      }

      iterable = (List)list;
      return CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         BlockPos cmpPos = (BlockPos)_cmpA3;
         Comparable cmpComparable = WorldUtils.centerOf(cmpPos).distanceToSqr((eyePosition));
         cmpPos = (BlockPos)_cmpB3;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos).distanceToSqr((eyePosition)));
      }));
   }


   public final List renderTunnelAsciiPreview(Vec3 vec, double doubleVal, Vec3 vec2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      Vec3 vec3 = player.position();
      int y = player.blockPosition().getY();
      double value = -vec.z;
      double x = vec.x;
      int idx = (int)(doubleVal / 2.0) + 1;
      double value2 = (vec3.x - vec2.x) * vec.x + (vec3.z - vec2.z) * vec.z;
      ArrayList list = new ArrayList();

      for (int i = 1; i < 6; i++) {
         double value3 = vec2.x + vec.x * (value2 + (double)i);
         double value4 = vec2.z + vec.z * (value2 + (double)i);
         Iterable iterable = RangesKt.downTo(2, 0);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int index = ((IntIterator)it).nextInt();
            list2.add(
               KotlinStringUtils.joinToString(new IntRange(-idx, idx), "", ((kotlin.jvm.functions.Function1) number -> PowderTunnelScanner.formatCrossSectionCell(value3, value, value4, x, cachedBlockAccessor, y, index, idx, ((java.lang.Number) number).intValue())))
            );
         }

         List list3 = (List)list2;
         list.add("  " + i + " out: " + KotlinStringUtils.joinToString(list3, " / "));
      }

      return list;
   }

   String getBlockPath(Block block) {
      return BuiltInRegistries.BLOCK.getKey(block).getPath();
   }

   public final void setHardstoneOnlyMode(boolean flag) {
      hardstoneOnlyMode = flag;
   }

   public static PowderTunnelScanner.ForwardHazard detectHazardAheadDefault(PowderTunnelScanner powderTunnelScanner, Vec3 vec, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag2 = true;
      }

      return powderTunnelScanner.detectHazardAhead(vec, flag, flag2);
   }

   BlockPos findDigDownTarget(CachedBlockAccessor cachedBlockAccessor, BlockPos pos) {
      int idx = pos.getY() - 1;
      int index = pos.getY() - 5 - 1;
      if (this.isMineableBlock(cachedBlockAccessor.getBlockState(pos.getX(), idx, pos.getZ())) && !this.isInRefusedCell(pos.getX(), idx, pos.getZ())) {
         int index2 = idx - 1;
         for (; index2 >= index; index2--) {
               BlockState blockState = cachedBlockAccessor.getBlockState(pos.getX(), index2, pos.getZ());
               if (!PowderBlockClassifier.isSolidNonWeb(blockState) || PowderBlockClassifier.isLava(blockState)) {
                  return null;
               }

                        }

         return this.hasRefusedCellNearby(pos.getX(), pos.getZ(), index, idx) ? null : pos.below(5);
      } else {
         return null;
      }
   }

   public final PowderTunnelScanner.TunnelCandidate findBestTunnelFromPos(BlockPos pos, List list, boolean flag, Function1 callback) {
        return PowderTunnelScannerTasks.findBestTunnelFromPos(this, pos, list, flag, callback);
    }

   long packRefusedCellKey(int idx, int index, int offset) {
      return BlockPos.asLong(Math.floorDiv(idx, 4), Math.floorDiv(index, 4), Math.floorDiv(offset, 4));
   }

   public final PowderTunnelScanner.ForwardHazard detectHazardAhead(Vec3 vec, boolean flag, boolean flag2) {
        return PowderTunnelScannerTasks.detectHazardAhead(this, vec, flag, flag2);
    }

   Sequence yawOffsetSequence() {
      return SequencesKt.sequence(new PowderTunnelScanner.YawOffsetSequenceBuilder(null));
   }

   public final PowderTunnelScanner.TunnelCandidate scanBestTunnelHeading(double doubleVal, List list, Function1 callback, Function1 callback2) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      PowderTunnelScanner.TunnelCandidate tunnelCandidate = null;
      double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;
      ArrayList list2 = PowderMacroLogger.INSTANCE.isENABLED() ? new ArrayList() : null;
      Iterator it = this.yawOffsetSequence().iterator();

      while (it.hasNext()) {
         double value = ((Number)it.next()).doubleValue();
         Iterable iterable = list;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            label144: {
               for (Object item : iterable) {
                  double value2 = ((Number)item).doubleValue();
                  if (Math.abs(Rotation.COMPANION.resolveFactorAlt((float)(doubleVal + value - value2))) < 30.0F) {
                     flag = true;
                     break label144;
                  }
               }

               flag = false;
            }
         }

         if (!flag) {
            StringBuilder stringBuilder;
            if (list2 != null) {
               stringBuilder = new StringBuilder();
            } else {
               stringBuilder = null;
            }

            StringBuilder stringBuilder2 = stringBuilder;
            PowderTunnelScanner.TunnelCandidate tunnelCandidate2 = this.measureTunnelHeading(cachedBlockAccessor, doubleVal + value, vec, callback2, stringBuilder2);
            double value3 = tunnelCandidate2 != null ? ((Number)callback.invoke(tunnelCandidate2.getYaw())).doubleValue() : 0.0;
            ArrayList list3 = list2;
            if (list2 != null) {
               String str;
               int idx;
               StringBuilder stringBuilder3;
               String text;
               label122: {
                  str = value >= 0.0 ? "+" : "";
                  idx = (int)value;
                  stringBuilder3 = stringBuilder2;
                  if (tunnelCandidate2 != null) {
                     int index = idx;
                     String text2 = str;
                     String text3 = tunnelCandidate2.getGap() + "/" + tunnelCandidate2.getDepth() + (value3 > 0.0 ? " mined -" + (int)value3 : "");
                     list3 = list2;
                     str = text2;
                     idx = index;
                     stringBuilder3 = stringBuilder2;
                     text = text3;
                     if (text3 != null) {
                        break label122;
                     }
                  }

                  text = "-";
               }

               list3.add(str + idx + ":" + stringBuilder3 + "=" + text);
            }

            if (tunnelCandidate2 != null) {
               if (tunnelCandidate2.getDepth() >= 15 && tunnelCandidate2.getGap() == 0 && value3 == 0.0) {
                  this.logTunnelScanResults(vec, doubleVal, list2, tunnelCandidate2, "unbeatable, scan ended early");
                  return tunnelCandidate2;
               }

               double value4 = (double)tunnelCandidate2.getDepth() - value3;
               if (tunnelCandidate == null || value4 > NEGATIVE_INFINITY || value4 == NEGATIVE_INFINITY && tunnelCandidate2.getGap() < tunnelCandidate.getGap()) {
                  tunnelCandidate = tunnelCandidate2;
                  NEGATIVE_INFINITY = value4;
               }
            }
         }
      }

      this.logTunnelScanResults(vec, doubleVal, list2, tunnelCandidate, null);
      return tunnelCandidate;
   }

   static {
      INSTANCE = new PowderTunnelScanner();
      String[] strs = new String[]{
         "bedrock",
         "terracotta",
         "log",
         "wood",
         "planks",
         "leaves",
         "fence",
         "wall",
         "glass",
         "dirt",
         "grass_block",
         "podzol",
         "prismarine",
         "wool",
         "cobblestone",
         "brick",
         "stairs",
         "slab",
         "chiseled",
         "iron_bars",
         "polished",
         "smooth",
         "trapdoor",
         "lantern",
         "quartz",
         "concrete",
         "gold_block",
         "sand",
         "gravel",
         "water",
         "lava"
      };
      NON_MINEABLE_KEYWORDS = CollectionsKt.listOf(strs);
      EXPLICIT_MINEABLE_PATHS = SetsKt.setOf("gray_wool");
      strs = new String[]{
         "brick",
         "polished",
         "smooth",
         "slab",
         "stairs",
         "chiseled",
         "iron_bars",
         "trapdoor",
         "lantern",
         "quartz",
         "concrete",
         "gold_block",
         "planks",
         "fence",
         "wall",
         "cobblestone",
         "sand",
         "grass_block",
         "water",
         "lava"
      };
      STRUCTURE_BLOCK_KEYWORDS = CollectionsKt.listOf(strs);
      structureBlockCache = new HashMap();
      mineableBlockCache = new HashMap();
      strs = new String[]{"stone", "granite", "diorite", "andesite", "clay"};
      HARDSTONE_ONLY_PATHS = SetsKt.setOf(strs);
      hardstoneOnlyCache = new HashMap();
      refusedChunkCells = new HashSet();
      SPOT_SEARCH_RING_OFFSETS = LazyKt.lazy(((kotlin.jvm.functions.Function0) PowderTunnelScanner::buildSearchRingOffsets));
   }

   public final boolean isRefusedBlock(BlockPos pos) {
      return this.isInRefusedCell(pos.getX(), pos.getY(), pos.getZ());
   }

   boolean hasRefusedCellNearby(int idx, int offset, int step, int cursor) {
      if (refusedChunkCells.isEmpty()) {
         return false;
      } else {
         int index = Math.floorDiv(idx - 8, 4);
         int index2 = Math.floorDiv(idx + 8, 4);
         for (; index <= index2; index++) {
               int index3 = Math.floorDiv(step, 4);
               int index4 = Math.floorDiv(cursor, 4);
               for (; index3 <= index4; index3++) {
                     int index5 = Math.floorDiv(offset - 8, 4);
                     int index6 = Math.floorDiv(offset + 8, 4);
                     for (; index5 <= index6; index5++) {
                           if (refusedChunkCells.contains(BlockPos.asLong(index, index3, index5))) {
                              return true;
                           }

                     }

               }

         }

         return false;
      }
   }

   public final BlockPos findNearestChestAhead(Vec3 vec, double doubleVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ClientLevel level = MinecraftAccessor.getLevel();
      Vec3 vec2 = player.position();
      int y = player.blockPosition().getY();
      int idx = (int)Math.ceil(doubleVal) + 1;
      BlockPos pos = null;
      double value = doubleVal;
      int index = (int)Math.floor(vec2.x) - idx;
      int index2 = (int)Math.floor(vec2.x) + idx;
      for (; index <= index2; index++) {
            int index3 = (int)Math.floor(vec2.z) - idx;
            int index4 = (int)Math.floor(vec2.z) + idx;
            for (; index3 <= index4; index3++) {
                  double value2 = ((double)index + 0.5 - vec2.x) * vec.x + ((double)index3 + 0.5 - vec2.z) * vec.z;
                  if (!(value2 <= 0.0) && !(value2 > value) && this.isColumnBlockingForwardPath(index, index3, vec)) {
                     int index5 = y;

                     for (int i = y + 2; index5 < i; index5++) {
                        BlockPos pos2 = new BlockPos(index, index5, index3);
                        if (level.getBlockState(pos2).getBlock() instanceof ChestBlock) {
                           pos = pos2;
                           value = value2;
                           break;
                        }
                     }
                  }

            }

      }

      return pos;
   }

   void logTunnelScanResults(Vec3 vec, double doubleVal, List list, PowderTunnelScanner.TunnelCandidate tunnelCandidate, String str) {
      if (list != null) {
         if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String text = "Powder Macro";
            String text2 = PowderMacroLogger.INSTANCE.resolveText(vec);
            String text3 = PowderMacroLogger.INSTANCE.resolveTextAlt(doubleVal);
            int count = list.size();
            Object obj = tunnelCandidate;
            if (tunnelCandidate == null) {
               obj = "none";
            }

            String text4;
            label34: {
               if (str != null) {
                  Object item = obj;
                  int idx = count;
                  String text5 = text3;
                  String text6 = text2;
                  String text7 = ", " + str;
                  text2 = text6;
                  text3 = text5;
                  count = idx;
                  obj = item;
                  text4 = text7;
                  if (text7 != null) {
                     break label34;
                  }
               }

               text4 = "";
            }

            String text8 = text4;
            Object item2 = obj;
            int index = count;
            String text9 = text3;
            String text10 = text2;
            NebulaChatLogger.logText(text, "Tunnel scan from " + text10 + " around " + text9 + ": " + index + " headings probed, best " + item2 + text8);
         }

         for (List list2 : ((Iterable<java.util.List>)(CollectionsKt.chunked(list, 6)))) {
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
               String text11 = "Powder Macro";
               NebulaChatLogger.logText(
                  text11, "  " + KotlinStringUtils.joinToString(list2, "  ")
               );
            }
         }
      }
   }

   Double axisEntryTime(double doubleVal, double doubleVal2, double doubleVal3) {
      if (Math.abs(doubleVal) < doubleVal3) {
         return 0.0;
      } else {
         return doubleVal * doubleVal2 <= 0.0 ? null : (Math.abs(doubleVal) - doubleVal3) / Math.abs(doubleVal2);
      }
   }

   public final void clearRefusedCells() {
      refusedChunkCells.clear();
   }

   PowderTunnelScanner.TunnelCandidate measureTunnelHeading(CachedBlockAccessor cachedBlockAccessor, double doubleVal, Vec3 vec, Function1 callback, StringBuilder stringBuilder) {
      Vec3 vec2 = this.yawToHorizontalDirection(doubleVal);
      Vec3 vec3 = new Vec3(-vec2.z, 0.0, vec2.x);
      int idx = -1;
      int index = 0;

      for (int i = 1; i < 24; i++) {
         StringBuilder stringBuilder2;
         if (stringBuilder != null) {
            stringBuilder2 = new StringBuilder();
         } else {
            stringBuilder2 = null;
         }

         StringBuilder stringBuilder3 = stringBuilder2;
         PowderTunnelScanner.SliceKind sliceKind = classifyTunnelSliceDefault(this, cachedBlockAccessor, vec2, vec3, vec, i, callback, stringBuilder3, null, true, 128, null);
         if (stringBuilder != null) {
            stringBuilder.append(sliceKind.getSymbol());
         }

         if ((sliceKind == PowderTunnelScanner.SliceKind.BLOCKED || sliceKind == PowderTunnelScanner.SliceKind.VOID) && stringBuilder != null) {
            stringBuilder2 = stringBuilder.append('(');
            if (stringBuilder2 != null) {
               stringBuilder2 = stringBuilder2.append(stringBuilder3);
               if (stringBuilder2 != null) {
                  stringBuilder2.append(')');
               }
            }
         }

         if (sliceKind == PowderTunnelScanner.SliceKind.STONE) {
            if (idx < 0) {
               idx = i - 1;
            }

            if (++index >= 15) {
               break;
            }
         } else if (idx >= 0 || sliceKind != PowderTunnelScanner.SliceKind.OPEN || i > 8) {
            break;
         }
      }

      return index >= 6 ? new PowderTunnelScanner.TunnelCandidate(doubleVal, idx, index) : null;
   }

   boolean collidesWithBox(BlockState blockState, Level level, BlockPos pos, AABB bounds) {
      if (PowderBlockClassifier.isOpenOrWater(blockState)) {
         return false;
      } else if (Objects.equals(blockState.getBlock(), Blocks.COBWEB)) {
         return true;
      } else {
         VoxelShape collisionShape = blockState.getCollisionShape(level, pos);
         if (collisionShape.isEmpty()) {
            return false;
         } else {
            Iterable iterable = collisionShape.toAabbs();
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  AABB bounds2 = (AABB)obj;
                  if (bounds2.move(pos).intersects(bounds)) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      }
   }

   boolean isVoidDropColumn(CachedBlockAccessor cachedBlockAccessor, int idx, int offset, int step) {
      Iterable iterable = RangesKt.until(0, 2);
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = true;
      } else {
         Iterator it = iterable.iterator();

         matched = true;
         while (it.hasNext()) {

            int index = ((IntIterator)it).nextInt();
            if (!PowderBlockClassifier.isOpenOrWater(cachedBlockAccessor.getBlockState(idx, offset + index, step))) {
               matched = false;
               break;
            }
         }
      }

      if (matched) {
         iterable = new IntRange(1, 4);
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = true;
         } else {
            Iterator it2 = iterable.iterator();

            matched = true;
            while (it2.hasNext()) {

               int index2 = ((IntIterator)it2).nextInt();
               if (!cachedBlockAccessor.getBlockState(idx, offset - index2, step).isAir()) {
                  matched = false;
                  break;
               }
            }
         }

         if (matched) {
            return true;
         }
      }

      return false;
   }

   public final boolean isColumnTraversable(int idx, int offset, int step, Function1 callback) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());

      for (int i = 0; i < 2; i++) {
         BlockState blockState = cachedBlockAccessor.getBlockState(idx, offset + i, step);
         if (PowderBlockClassifier.isLava(blockState)) {
            return false;
         }

         if (!PowderBlockClassifier.isOpenOrWater(blockState)
            && (!this.isMineableBlock(blockState) || !(Boolean)callback.invoke(new BlockPos(idx, offset + i, step)))) {
            return false;
         }
      }

      Iterable intRange = new IntRange(1, 2);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         list.add(cachedBlockAccessor.getBlockState(idx, offset - index, step));
      }

      intRange = (List)list;
      Iterator it2 = intRange.iterator();

      Object obj;
      obj = null;
      while (it2.hasNext()) {
            Object item = it2.next();
            BlockState blockState2 = (BlockState)item;
            if (PowderBlockClassifier.isOpenOrWater(blockState2)) {
               continue;
            }

            obj = item;
            break;
         }

      BlockState blockState3 = (BlockState)obj;
      return blockState3 != null && !PowderBlockClassifier.isLava(blockState3);
   }

   public final boolean isMineableBlock(BlockState blockState) {
      boolean flag = false;
      if (!PowderBlockClassifier.isOpenOrWater(blockState) && !PowderBlockClassifier.isLava(blockState) && !(blockState.getBlock() instanceof ChestBlock)) {
         Map map = mineableBlockCache;
         Block block = blockState.getBlock();
         Object obj = map.get(block);
         Object item;
         if (obj == null) {
            label64: {
               String blockPath = INSTANCE.getBlockPath(blockState.getBlock());
               if (!EXPLICIT_MINEABLE_PATHS.contains(blockPath)) {
                  Iterable iterable = NON_MINEABLE_KEYWORDS;
                  boolean matched;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     matched = true;
                  } else {
                     Iterator it = iterable.iterator();

                     matched = true;
                     while (it.hasNext()) {

                        Object item2 = it.next();
                        String str = (String)item2;
                        if (blockPath.contains(str)) {
                           matched = false;
                           break;
                        }
                     }
                  }

                  if (!matched) {
                     flag = false;
                     break label64;
                  }
               }

               flag = true;
            }

            Boolean boolVal = flag;
            map.put(block, boolVal);
            item = boolVal;
         } else {
            item = obj;
         }

         boolean matched2 = (Boolean)item;
         return matched2 && (!hardstoneOnlyMode || this.isHardstoneOrOre(blockState));
      } else {
         return false;
      }
   }

   public final Vec3 yawToHorizontalDirection(double doubleVal) {
      return new Rotation(doubleVal, 0.0).getPosition();
   }

   public final BlockPos findDigDownFloorBlock(Double doubleVal) {
        return PowderTunnelScannerTasks.findDigDownFloorBlock(this, doubleVal);
    }

   public final PowderTunnelScanner.StepDirection detectStepChangeAhead(Vec3 vec) {
        return PowderTunnelScannerTasks.detectStepChangeAhead(this, vec);
    }

   public final double directionToYaw(double doubleVal, double doubleVal2) {
      return Math.toDegrees(Math.atan2(-doubleVal, doubleVal2));
   }

   public static final class YawOffsetSequenceBuilder extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
      public double currentOffset;
      public int label;
      public Object receiver;

      public YawOffsetSequenceBuilder(Continuation continuation) {
         super(2, continuation);
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         SequenceScope receiver2 = (SequenceScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         double value;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Double value2 = Double.valueOf(0.0);
               Continuation continuation = this;
               this.receiver = receiver2;
               this.label = 1;
               if (receiver2.yield(value2, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }

               value = 5.0;
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               value = 5.0;
               break;
            case 2:
               value = this.currentOffset;
               ResultKt.throwOnFailure(obj);
               Double value3 = Double.valueOf(-value);
               Continuation continuation2 = this;
               this.receiver = receiver2;
               this.currentOffset = value;
               this.label = 3;
               if (receiver2.yield(value3, continuation2) == coroutineSuspended) {
                  return coroutineSuspended;
               }

               value += 5.0;
               break;
            case 3:
               value = this.currentOffset;
               ResultKt.throwOnFailure(obj);
               value += 5.0;
               break;
            case 4:
               value = this.currentOffset;
               ResultKt.throwOnFailure(obj);
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (value < 180.0) {
            Double value4 = Double.valueOf(value);
            Continuation continuation3 = this;
            this.receiver = receiver2;
            this.currentOffset = value;
            this.label = 2;
            if (receiver2.yield(value4, continuation3) == coroutineSuspended) {
               return coroutineSuspended;
            }

            value4 = Double.valueOf(-value);
            continuation3 = this;
            this.receiver = receiver2;
            this.currentOffset = value;
            this.label = 3;
            if (receiver2.yield(value4, continuation3) == coroutineSuspended) {
               return coroutineSuspended;
            }

            value += 5.0;
         }

         Double value5 = Double.valueOf(180.0);
         Continuation continuation4 = this;
         this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
         this.currentOffset = value;
         this.label = 4;
         return receiver2.yield(value5, continuation4) == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         PowderTunnelScanner.YawOffsetSequenceBuilder yawOffsetSequenceBuilder = new PowderTunnelScanner.YawOffsetSequenceBuilder(continuation);
         yawOffsetSequenceBuilder.receiver = obj;
         return yawOffsetSequenceBuilder;
      }

      public final Object emitYawOffsets(SequenceScope sequenceScope, Continuation continuation) {
         return ((PowderTunnelScanner.YawOffsetSequenceBuilder)this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.emitYawOffsets((SequenceScope)obj, (Continuation)obj2);
      }
   }

   public static final class FaceBlock {
      public final BlockPos pos;
      public final double along;

      public FaceBlock(BlockPos pos2, double along2) {
         this.pos = pos2;
         this.along = along2;
      }

      public final BlockPos getPos() {
         return this.pos;
      }

      public final double getAlong() {
         return this.along;
      }

      @Override
      public String toString() {
         double along2 = this.along;
         BlockPos pos2 = this.pos;
         return "FaceBlock(pos=" + pos2 + ", along=" + along2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.pos.hashCode();
         return idx * 31 + Double.hashCode(this.along);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PowderTunnelScanner.FaceBlock)) {
            return false;
         } else {
            PowderTunnelScanner.FaceBlock faceBlock = (PowderTunnelScanner.FaceBlock)other;
            return (Objects.equals(this.pos, faceBlock.pos)) && (Double.compare(this.along, faceBlock.along) == 0);
         }
      }
   }

   

   public static final class TunnelProbe {
      public final double yaw;
      public final int gap;
      public final int stoneDepth;
      public final String stopReason;
      public final boolean hitStructure;
      public final Integer stopDistance;
      public final int blockingBlockCount;
      public final int openRunAfterStop;
      public final boolean hitVoid;

      public TunnelProbe(double yaw2, int gap2, int stoneDepth2, String stopReason2, boolean hitStructure2, Integer stopDistance2, int blockingBlockCount2, int openRunAfterStop2, boolean hitVoid2) {
         this.yaw = yaw2;
         this.gap = gap2;
         this.stoneDepth = stoneDepth2;
         this.stopReason = stopReason2;
         this.hitStructure = hitStructure2;
         this.stopDistance = stopDistance2;
         this.blockingBlockCount = blockingBlockCount2;
         this.openRunAfterStop = openRunAfterStop2;
         this.hitVoid = hitVoid2;
      }

      public TunnelProbe(
         double doubleVal, int idx, int index, String str, boolean flag, Integer intVal, int offset, int step, boolean flag2, int cursor, DefaultConstructorMarker defaultMarker
      ) {
         if ((cursor & 16) != 0) {
            flag = false;
         }

         if ((cursor & 32) != 0) {
            intVal = null;
         }

         if ((cursor & 64) != 0) {
            offset = 0;
         }

         if ((cursor & 128) != 0) {
            step = 0;
         }

         if ((cursor & 256) != 0) {
            flag2 = false;
         }

         this(doubleVal, idx, index, str, flag, intVal, offset, step, flag2);
      }

      public final double getYaw() {
         return this.yaw;
      }

      public final String getStopReason() {
         return this.stopReason;
      }

      public final boolean isHitStructure() {
         return this.hitStructure;
      }

      public final Integer getStopDistance() {
         return this.stopDistance;
      }

      public final int getBlockingBlockCount() {
         return this.blockingBlockCount;
      }

      public final int getOpenRunAfterStop() {
         return this.openRunAfterStop;
      }

      public final boolean isHitVoid() {
         return this.hitVoid;
      }

      public final int getTotalReach() {
         return this.gap + this.stoneDepth;
      }

      public final boolean isClear() {
         return this.stopReason == null;
      }

      @Override
      public String toString() {
         String str = PowderMacroLogger.INSTANCE.resolveTextAlt(this.yaw);
         String text = this.isClear() ? "clear for 14 blocks" : String.valueOf(this.stopReason);
         int stoneDepth2 = this.stoneDepth;
         int gap2 = this.gap;
         String text2 = text;
         return str + ": " + text2 + " (gap " + gap2 + ", stone " + stoneDepth2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.yaw);
         idx = idx * 31 + Integer.hashCode(this.gap);
         idx = idx * 31 + Integer.hashCode(this.stoneDepth);
         idx = idx * 31 + (this.stopReason == null ? 0 : this.stopReason.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.hitStructure);
         idx = idx * 31 + (this.stopDistance == null ? 0 : this.stopDistance.hashCode());
         idx = idx * 31 + Integer.hashCode(this.blockingBlockCount);
         idx = idx * 31 + Integer.hashCode(this.openRunAfterStop);
         return idx * 31 + Boolean.hashCode(this.hitVoid);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PowderTunnelScanner.TunnelProbe)) {
            return false;
         } else {
            PowderTunnelScanner.TunnelProbe tunnelProbe = (PowderTunnelScanner.TunnelProbe)other;
            if (Double.compare(this.yaw, tunnelProbe.yaw) != 0) {
               return false;
            } else if (this.gap != tunnelProbe.gap) {
               return false;
            } else if (this.stoneDepth != tunnelProbe.stoneDepth) {
               return false;
            } else if (!Objects.equals(this.stopReason, tunnelProbe.stopReason)) {
               return false;
            } else if (this.hitStructure != tunnelProbe.hitStructure) {
               return false;
            } else if (!Objects.equals(this.stopDistance, tunnelProbe.stopDistance)) {
               return false;
            } else if (this.blockingBlockCount != tunnelProbe.blockingBlockCount) {
               return false;
            } else {
               return !(this.openRunAfterStop != tunnelProbe.openRunAfterStop) && (this.hitVoid == tunnelProbe.hitVoid);
            }
         }
      }
   
      public TunnelProbe(double doubleVal, int idx, int index, String str) {
         this(doubleVal, idx, index, str, false, (Integer) null, 0, 0, false, 496, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   public static final class TunnelCandidate {
      public final double yaw;
      public final int gap;
      public final int depth;

      public TunnelCandidate(double yaw2, int gap2, int depth2) {
         this.yaw = yaw2;
         this.gap = gap2;
         this.depth = depth2;
      }

      public final double getYaw() {
         return this.yaw;
      }

      public final int getGap() {
         return this.gap;
      }

      public final int getDepth() {
         return this.depth;
      }

      @Override
      public String toString() {
         return PowderMacroLogger.INSTANCE.resolveTextAlt(this.yaw) + " (gap " + this.gap + ", depth " + this.depth + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.yaw);
         idx = idx * 31 + Integer.hashCode(this.gap);
         return idx * 31 + Integer.hashCode(this.depth);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PowderTunnelScanner.TunnelCandidate)) {
            return false;
         } else {
            PowderTunnelScanner.TunnelCandidate tunnelCandidate = (PowderTunnelScanner.TunnelCandidate)other;
            if (Double.compare(this.yaw, tunnelCandidate.yaw) != 0) {
               return false;
            } else {
               return !(this.gap != tunnelCandidate.gap) && (this.depth == tunnelCandidate.depth);
            }
         }
      }
   }

   public static enum StepDirection {
      UP,
      DOWN;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum SliceKind {
      STONE('S'),
      OPEN('O'),
      BLOCKED('B'),
      VOID('V');

      public final char symbol;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private SliceKind(char symbol2) {
         this.symbol = symbol2;
      }

      public final char getSymbol() {
         return this.symbol;
      }

      public final boolean isOpenOrVoid() {
         return this == OPEN || this == VOID;
      }

   }


   public static final class MiningSpot {
      public final BlockPos feet;
      public final PowderTunnelScanner.TunnelCandidate tunnel;
      public final boolean dig;

      public MiningSpot(BlockPos feet2, PowderTunnelScanner.TunnelCandidate tunnel2, boolean dig2) {
         this.feet = feet2;
         this.tunnel = tunnel2;
         this.dig = dig2;
      }

      public final BlockPos getFeet() {
         return this.feet;
      }

      public final PowderTunnelScanner.TunnelCandidate getTunnel() {
         return this.tunnel;
      }

      public final boolean isDig() {
         return this.dig;
      }

      @Override
      public String toString() {
         boolean dig2 = this.dig;
         PowderTunnelScanner.TunnelCandidate tunnel2 = this.tunnel;
         BlockPos feet2 = this.feet;
         return "MiningSpot(feet=" + feet2 + ", tunnel=" + tunnel2 + ", dig=" + dig2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.feet.hashCode();
         idx = idx * 31 + this.tunnel.hashCode();
         return idx * 31 + Boolean.hashCode(this.dig);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PowderTunnelScanner.MiningSpot)) {
            return false;
         } else {
            PowderTunnelScanner.MiningSpot miningSpot = (PowderTunnelScanner.MiningSpot)other;
            if (!Objects.equals(this.feet, miningSpot.feet)) {
               return false;
            } else {
               return (Objects.equals(this.tunnel, miningSpot.tunnel)) && (this.dig == miningSpot.dig);
            }
         }
      }
   }

   public static enum ForwardHazard {
      LAVA("Lava"),
      DROP("A drop");

      public final String label;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private ForwardHazard(String label2) {
         this.label = label2;
      }

      @Override
      public String toString() {
         return this.label;
      }

   }



}
