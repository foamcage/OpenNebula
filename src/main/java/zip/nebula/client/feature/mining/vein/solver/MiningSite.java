package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
public final class MiningSite {
   public final int id;
   public final List anchors;
   public final List blockPositions;
   public final AABB bounds;
   @JvmField
   public static final int STABLE_MASK;

   public MiningSite(int id2, List anchors2, List blockPositions2, AABB bounds2) {
      this.id = id2;
      this.anchors = anchors2;
      this.blockPositions = blockPositions2;
      this.bounds = bounds2;
   }

   public final List getAnchors() {
      return this.anchors;
   }

   public final List getBlockPositions() {
      return this.blockPositions;
   }

   public final boolean isNearSite(BlockPos pos) {
      return this.bounds.inflate(1.0).contains((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5);
   }

   public final List findMineableBlocks(MiningVeinGraph miningVeinGraph, long longVal, Function2 block, double doubleVal, Set set, Set set2) {
      Iterable blockPositions2 = this.blockPositions;
      Collection list = new ArrayList();

      for (Object item : blockPositions2) {
         BlockPos pos = (BlockPos)item;
         if (miningVeinGraph.isBlockActiveAt(pos, longVal)
            && !set.contains(pos)
            && !set2.contains(pos)
            && (Boolean)block.invoke(pos, WorldUtils.getBlockStateOrCached(pos))
            && MiningVeinSiteEvaluator.INSTANCE.meetsSpreadThreshold(pos, doubleVal)) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public final List selectTopAnchors(Collection collection) {
      HashSet set = CollectionsKt.toHashSet(collection);
      Iterable anchors2 = this.anchors;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(anchors2, 10));

      for (Object item : anchors2) {
         VeinStandSpot veinStandSpot = (VeinStandSpot)item;
         Iterable items = veinStandSpot.getItems();
         int idx;
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            idx = 0;
         } else {
            int index = 0;

            for (Object item2 : items) {
               BlockPos pos = (BlockPos)item2;
               if (set.contains(pos)) {
                  if (++index < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            idx = index;
         }

         int index2 = idx;
         list.add(TuplesKt.to(veinStandSpot, index2));
      }

      anchors2 = (List)list;
      list = new ArrayList();

      for (Object item3 : anchors2) {
         Pair pair = (Pair)item3;
         if (((Number)pair.getSecond()).intValue() > 0) {
            list.add(item3);
         }
      }

      anchors2 = (List)list;
      List list2 = CollectionsKt.sortedWith(anchors2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpB1;
         Comparable cmpSecond = (Integer)cmpPair.getSecond();
         cmpPair = (Pair)_cmpA1;
         Comparable cmpComparable = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable, (Integer)cmpPair.getSecond());
      }));
      ArrayList list3 = new ArrayList();
      Iterator it = list2.iterator();

      while (it.hasNext()) {
         VeinStandSpot veinStandSpot2 = (VeinStandSpot)((Pair)it.next()).component1();
         if (list3.size() >= 3) {
            break;
         }

         Iterable iterable = list3;
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            label112: {
               for (Object item4 : iterable) {
                  VeinStandSpot veinStandSpot3 = (VeinStandSpot)item4;
                  if (veinStandSpot3.getVec().distanceTo(veinStandSpot2.getVec()) < 3.0) {
                     matched = true;
                     break label112;
                  }
               }

               matched = false;
            }
         }

         if (!matched) {
            list3.add(veinStandSpot2);
         }
      }

      return list3;
   }

   static {

      STABLE_MASK = 8;
   }




}
