package zip.nebula.client.feature.mining.vein.solver;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
public final class VeinReachEvaluator {
   public static final VeinReachEvaluator INSTANCE = new VeinReachEvaluator();
   public static final long TIMESTAMP = DurationKt.toDuration(20, DurationUnit.SECONDS);
   public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(1, DurationUnit.SECONDS);

   public final long getTIMESTAMP() {
      return TIMESTAMP;
   }

   public final long getTIMESTAMP_PRIMARY() {
      return TIMESTAMP_PRIMARY;
   }

   private VeinReachEvaluator.ItemsHolder resolveItemsHolderForVec(Vec3 vec, double doubleVal, Function2 block) {
      HashMap map = new HashMap();
      List list = new ArrayList();
      Vec3 vec2 = vec;
      int idx = (int)doubleVal + 1;
      int x = (int)vec.x;
      int y = (int)vec.y;
      int z = (int)vec.z;
      double value = doubleVal * doubleVal;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          BlockState blockState = mutableBlockEntry.state;
          BlockPos pos = mutableBlockEntry.pos;
          double value2 = (double)pos.getX() + 0.5 - vec2.x;
          double value3 = (double)pos.getY() + 0.5 - vec2.y;
          double value4 = (double)pos.getZ() + 0.5 - vec2.z;
          if (value2 * value2 + value3 * value3 + value4 * value4 <= value && (Boolean)block.invoke(pos, blockState)) {
             list.add(mutableBlockEntry.toImmutablePos());
          }
      });

      for (BlockPos pos2 : ((Iterable<BlockPos>)(list))) {
         double blockWeight = MiningVeinSiteEvaluator.INSTANCE.getBlockWeight(pos2);

         for (BlockPos pos3 : BlockPos.betweenClosed(pos2.offset(-2, -2, -2), pos2.offset(3, 3, 3))) {
            BlockPos pos4 = pos3.immutable();
            map.merge(pos4, blockWeight, ((java.util.function.BiFunction) (arg, obj) -> VeinReachEvaluator.resolveScoreForFunction(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxDouble(objVal)) + (KotlinReflectBridge.unboxDouble(obj2))), arg, obj)));
         }
      }

      return new VeinReachEvaluator.ItemsHolder(list, map);
   }

   private Sequence resolveSequenceForItemsHolder(VeinReachEvaluator.ItemsHolder itemsHolder) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return SequencesKt.emptySequence();
      } else {
         ClientLevel level2 = level;
         Function1 callback = pos -> VeinReachEvaluator.matchesClientLevel(level2, (BlockPos) pos);
         Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(itemsHolder.getLookupMap().entrySet()), ((kotlin.jvm.functions.Function1) entry -> VeinReachEvaluator.matchesClientLevel(level2, callback, (java.util.Map.Entry) entry)));
         return SequencesKt.map(SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Entry cmpEntry = (Entry)_cmpB1;
         Comparable cmpValue = (Double)cmpEntry.getValue();
         cmpEntry = (Entry)_cmpA1;
         Comparable cmpComparable = cmpValue;
         return ComparisonsKt.compareValues(cmpComparable, (Double)cmpEntry.getValue());
      })), ((kotlin.jvm.functions.Function1) entry -> VeinReachEvaluator.resolveBlockPosForEntry((java.util.Map.Entry) entry)));
      }
   }

   public final VeinBreakBatch resolveContextForVec(Vec3 vec, Function2 block) {
      VeinReachEvaluator.ItemsHolder itemsHolder = this.resolveItemsHolderForVec(vec, 10.0, block);
      Sequence sequence = SequencesKt.take(this.resolveSequenceForItemsHolder(itemsHolder), 40);
      Iterator it = sequence.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            BlockPos pos = (BlockPos)item;
            if (Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, pos, 6.0, vec, false, false, false, false, false, false, false, null, 2040, null
               )
               == null) {
               continue;
            }

            obj = (VeinBreakBatch)item;
            break;
         }

      obj = (BlockPos)obj;
      if ((BlockPos)obj != null) {
         BlockPos pos2 = (BlockPos)obj;
         obj = itemsHolder.resolveContextForBlockPos(pos2);
      } else {
         obj = null;
      }

      return ((VeinBreakBatch)(obj));
   }

   public final double resolveDistanceForVec(Vec3 vec, Function2 block) {
      VeinBreakBatch veinBreakBatch = this.resolveContextForVec(vec, block);
      return 4.0 * (double)RangesKt.coerceAtLeast(40 - (veinBreakBatch != null ? veinBreakBatch.getBreakCount() : 0), 0);
   }

   public final Pair resolvePairForContext(MiningNavigationGrid miningNavigationGrid, double doubleVal, Function2 block) {
      Vec3 value = (Vec3)MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(miningNavigationGrid.getOriginCellKey()));
      VeinReachEvaluator.ItemsHolder itemsHolder = this.resolveItemsHolderForVec(value.add(0.0, doubleVal, 0.0), 16.0, block);
      Sequence sequence = SequencesKt.mapNotNull(SequencesKt.take(this.resolveSequenceForItemsHolder(itemsHolder), 12), ((kotlin.jvm.functions.Function1) pos -> VeinReachEvaluator.resolvePairForContext(miningNavigationGrid, doubleVal, value, itemsHolder, (BlockPos) pos)));
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Pair pair = (Pair)item;
            Vec3 vec = (Vec3)pair.component1();
            VeinBreakBatch veinBreakBatch = (VeinBreakBatch)pair.component2();
            double value2 = (double)veinBreakBatch.getBreakCount() - 1.5 * vec.distanceTo(value);

            do {
               Object item2 = it.next();
               Pair pair2 = (Pair)item2;
               Vec3 vec2 = (Vec3)pair2.component1();
               VeinBreakBatch veinBreakBatch2 = (VeinBreakBatch)pair2.component2();
               double value3 = (double)veinBreakBatch2.getBreakCount() - 1.5 * vec2.distanceTo(value);
               if (Double.compare(value2, value3) < 0) {
                  item = item2;
                  value2 = value3;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (Pair)obj;
   }

   public static final Double resolveScoreForFunction(Function2 block, Object obj, Object obj2) {
      return (Double)block.invoke(obj, obj2);
   }

   public static final boolean matchesClientLevel(ClientLevel level, BlockPos pos) {
      return !Block.isShapeFullBlock(WorldUtils.getBlockStateOrCached(pos).getCollisionShape(level, pos));
   }

   public static final boolean matchesClientLevel(ClientLevel level, Function1 callback, Entry entry) {
      BlockPos key = (BlockPos)entry.getKey();
      if (!WorldUtils.getBlockStateOrCached(key).getCollisionShape(level, key).isEmpty()) {
         Iterable entries = VeinReachEvaluator.EntriesHolder.entries;
         boolean flag;
         if (entries instanceof Collection && ((Collection)entries).isEmpty()) {
            flag = false;
         } else {
            Iterator it = entries.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               Direction direction = (Direction)obj;
               if ((Boolean)callback.invoke(key.relative(direction))) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final BlockPos resolveBlockPosForEntry(Entry entry) {
      return (BlockPos)entry.getKey();
   }

   public static final boolean matchesDistance(double doubleVal, Vec3 vec, Vec3 vec2) {
      return vec2.add(0.0, doubleVal, 0.0).distanceTo(vec) <= 6.0;
   }

   public static final Pair resolvePairForContext(MiningNavigationGrid miningNavigationGrid, double doubleVal, Vec3 vec2, VeinReachEvaluator.ItemsHolder itemsHolder, BlockPos pos) {
      Vec3 vec3 = WorldUtils.centerOf(pos);
      Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(miningNavigationGrid.getStandPositions().values()), ((kotlin.jvm.functions.Function1) vec -> VeinReachEvaluator.matchesDistance(doubleVal, vec3, (Vec3) vec)));
      sequence = SequencesKt.take(SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Vec3 cmpVec2 = (Vec3)_cmpA2;
         Comparable cmpComparable = cmpVec2.distanceTo((vec2));
         cmpVec2 = (Vec3)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpVec2.distanceTo((vec2)));
      })), 30);
      Iterator it = sequence.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            Vec3 vec4 = (Vec3)item;
            if (Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, pos, 6.0, vec4.add(0.0, doubleVal, 0.0), false, false, false, false, true, false, false, null, 1912, null
               )
               == null) {
               continue;
            }

            obj = (Pair)item;
            break;
         }

      Vec3 vec5 = (Vec3)obj;
      if (vec5 != null) {
         obj = TuplesKt.to(vec5, itemsHolder.resolveContextForBlockPos(pos));
      } else {
         obj = null;
      }

      return ((kotlin.Pair)(obj));
   }

   public static final class EntriesHolder {
      public static final EnumEntries entries = EnumEntriesKt.enumEntries(Direction.values());
   }



   public static final class ItemsHolder {
      public final List items;
      public final Map lookupMap;

      public ItemsHolder(List items2, Map lookupMap2) {
         this.items = items2;
         this.lookupMap = lookupMap2;
      }

      public final Map getLookupMap() {
         return this.lookupMap;
      }

      public final VeinBreakBatch resolveContextForBlockPos(BlockPos pos) {
         Iterable items2 = this.items;
         Collection list = new ArrayList();

         for (Object item : items2) {
            boolean flag;
            label54: {
               BlockPos pos2 = (BlockPos)item;
               int idx = pos2.getX() - pos.getX();
               if ((-3 <= idx) && (idx < 3)) {
                  idx = pos2.getY() - pos.getY();
                  if ((-3 <= idx) && (idx < 3)) {
                     idx = pos2.getZ() - pos.getZ();
                     if ((-3 <= idx) && (idx < 3)) {
                        flag = true;
                        break label54;
                     }
                  }
               }

               flag = false;
            }

            if (flag) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         return new VeinBreakBatch(pos, list2);
      }
   }

}
