package zip.nebula.client.feature.mining.vein.route;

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
import java.util.PriorityQueue;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.util.math.BoundingBoxD;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.pathfinding.grid.PathNodeGrid;
import zip.nebula.client.util.world.BlockPosCodec;
import zip.nebula.client.util.world.PackedBlockPos;
import zip.nebula.client.feature.mining.block.MiningBlockShapeParser;
public final class TunnelOpeningPlanner {
   public static final TunnelOpeningPlanner INSTANCE = new TunnelOpeningPlanner();
   public static final int[][] CARDINAL_OFFSETS;
   public static final int[] VERTICAL_DELTAS;

   public final TunnelOpeningPlanner.TunnelResult searchMinimalOpening(
      PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid, Collection collection, Collection collection2, PackedBlockPos packedBlockPos, int idx
   ) {
      Iterable iterable = collection2;
      Collection set = new HashSet();

      for (Object item : iterable) {
         PackedBlockPos packedBlockPos2 = (PackedBlockPos)item;
         set.add(packedBlockPos2.getPackedCoord());
      }

      HashSet set2 = (HashSet)set;
      iterable = collection;
      boolean flag;
      if (((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            PackedBlockPos packedBlockPos3 = (PackedBlockPos)obj;
            if (set2.contains(packedBlockPos3.getPackedCoord())) {
               flag = true;
               break;
            }
         }
      }

      if (flag) {
         return TunnelOpeningPlanner.NotNeeded.INSTANCE;
      } else {
         HashMap map = new HashMap();
         HashMap map2 = new HashMap();
         HashMap map3 = new HashMap();
         HashMap map4 = new HashMap();
         HashMap map5 = new HashMap();
         Comparator nodeCostComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         TunnelOpeningPlanner.SearchNode cmpSearchNode = (TunnelOpeningPlanner.SearchNode)_cmpA1;
         Comparable cmpCost = cmpSearchNode.getCost();
         cmpSearchNode = (TunnelOpeningPlanner.SearchNode)_cmpB1;
         Comparable cmpComparable = cmpCost;
         return ComparisonsKt.compareValues(cmpComparable, cmpSearchNode.getCost());
      });
         nodeCostComparator = new TunnelOpeningPlanner.NodeXComparator(nodeCostComparator);
         nodeCostComparator = new TunnelOpeningPlanner.NodeYComparator(nodeCostComparator);
         PriorityQueue priorityQueue = new PriorityQueue(new TunnelOpeningPlanner.NodeZComparator(nodeCostComparator));

         for (PackedBlockPos packedBlockPos4 : ((Iterable<PackedBlockPos>)(collection))) {
            if (isWithinSearchWindow(packedBlockPos, packedBlockPos4.getBlockX(), packedBlockPos4.getBlockY(), packedBlockPos4.getBlockZ())
               && this.isFullTopSupport(pathNodeGrid.getNodeState(packedBlockPos4.getBlockX(), packedBlockPos4.getBlockY() - 1, packedBlockPos4.getBlockZ()))) {
               map2.put(packedBlockPos4.getPackedCoord(), 0);
               map3.put(packedBlockPos4.getPackedCoord(), 0);
               priorityQueue.add(new TunnelOpeningPlanner.SearchNode(0, packedBlockPos4.getBlockX(), packedBlockPos4.getBlockY(), packedBlockPos4.getBlockZ()));
            }
         }

         Long val = null;

         while (!priorityQueue.isEmpty()) {
            TunnelOpeningPlanner.SearchNode searchNode = (TunnelOpeningPlanner.SearchNode)priorityQueue.poll();
            long val2 = BlockPosCodec.INSTANCE.resolveTimestamp(searchNode.getX(), searchNode.getY(), searchNode.getZ());
            Integer intVal = (Integer)map2.get(val2);
            if ((intVal != null ? intVal : Integer.MAX_VALUE) >= searchNode.getCost()) {
               if (set2.contains(val2)) {
                  val = val2;
                  break;
               }

               int[][] idxsArr = CARDINAL_OFFSETS;
               int index = 0;

               for (int i = ((Object[])idxsArr).length; index < i; index++) {
                  int[] idxs = idxsArr[index];
                  int[] idxs2 = VERTICAL_DELTAS;
                  int index2 = 0;

                  for (int j = idxs2.length; index2 < j; index2++) {
                     int index3 = idxs2[index2];
                     int index4 = searchNode.getX() + idxs[0];
                     int index5 = searchNode.getY() + index3;
                     int index6 = searchNode.getZ() + idxs[1];
                     long val3 = BlockPosCodec.INSTANCE.resolveTimestamp(index4, index5, index6);
                     if (isWithinSearchWindow(packedBlockPos, index4, index5, index6)) {
                        PathBlockInfo nodeState = pathNodeGrid.getNodeState(index4, index5 - 1, index6);
                        if (this.isFullTopSupport(nodeState) || set2.contains(val3) && !nodeState.isClimbable()) {
                           ArrayList list = new ArrayList(6);
                           if (index3 < 0) {
                              int index7 = searchNode.getY() + 1;
                              for (; index7 >= index5; index7--) {
                                    list.add(new PackedBlockPos(index4, index7, index6));
                                                                  }
                           } else {
                              list.add(new PackedBlockPos(index4, index5, index6));
                              list.add(new PackedBlockPos(index4, index5 + 1, index6));
                              if (index3 == 1) {
                                 list.add(new PackedBlockPos(searchNode.getX(), searchNode.getY() + 2, searchNode.getZ()));
                              }
                           }

                           ArrayList list2 = new ArrayList(list.size());
                           boolean matched = false;

                           for (PackedBlockPos packedBlockPos5 : ((Iterable<PackedBlockPos>)(list))) {
                              switch (classifyBlockCached(map, blockPassabilityGrid, pathNodeGrid, packedBlockPos5.getBlockX(), packedBlockPos5.getBlockY(), packedBlockPos5.getBlockZ())) {
                                 case 1:
                                    if (!list2.contains(packedBlockPos5)) {
                                       list2.add(packedBlockPos5);
                                    }
                                    break;
                                 case 2:
                                    matched = true;
                              }
                           }

                           if (!matched) {
                              int index8 = ((Number)MapsKt.getValue(map3, Long.valueOf(val2))).intValue() + list2.size();
                              if (index8 <= idx) {
                                 int index9 = searchNode.getCost() + 1 + 100 * list2.size();
                                 Integer intVal2 = (Integer)map2.get(val3);
                                 if (index9 < (intVal2 != null ? intVal2 : Integer.MAX_VALUE)) {
                                    map2.put(val3, index9);
                                    map3.put(val3, index8);
                                    map4.put(val3, val2);
                                    map5.put(val3, list2);
                                    priorityQueue.add(new TunnelOpeningPlanner.SearchNode(index9, index4, index5, index6));
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (val == null) {
            return TunnelOpeningPlanner.NoWay.INSTANCE;
         } else {
            long val4 = val;
            ArrayList list3 = new ArrayList();
            long val5 = val4;

            while (true) {
               Long val6 = (Long)map4.get(val5);
               if (val6 == null) {
                  CollectionsKt.reverse(list3);
                  return new TunnelOpeningPlanner.Opening(BlockPosCodec.INSTANCE.createTimestamp(val5), list3);
               }

               long val7 = val6;
               list3.add(new TunnelOpeningPlanner.Step(BlockPosCodec.INSTANCE.createTimestamp(val5), (List)MapsKt.getValue(map5, Long.valueOf(val5))));
               val5 = val7;
            }
         }
      }
   }

   public final TunnelOpeningPlanner.TunnelResult planOpeningToTargets(
      PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid, double doubleVal, double doubleVal2, double doubleVal3, PackedBlockPos packedBlockPos2, List list, int idx
   ) {
      Iterable iterable = list;
      Collection set = new HashSet();

      for (Object item : iterable) {
         PackedBlockPos packedBlockPos3 = (PackedBlockPos)item;
         set.add(packedBlockPos3.getPackedCoord());
      }

      HashSet set2 = (HashSet)set;
      return this.planAndVerifyOpening(pathNodeGrid, blockPassabilityGrid, doubleVal, doubleVal2, doubleVal3, packedBlockPos2, list, idx, false, ((kotlin.jvm.functions.Function1) packedBlockPos -> TunnelOpeningPlanner.isTargetReached(set2, (PackedBlockPos) packedBlockPos)));
   }

   public final TunnelOpeningPlanner.TunnelResult planOpeningNearPoints(
      PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid, double doubleVal, double doubleVal2, double doubleVal3, List list, int idx, int index
   ) {
      PackedBlockPos packedBlockPos2 = new PackedBlockPos((int)Math.floor(doubleVal), (int)Math.floor(doubleVal2 + 0.001), (int)Math.floor(doubleVal3));
      return this.planAndVerifyOpening(pathNodeGrid, blockPassabilityGrid, doubleVal, doubleVal2, doubleVal3, packedBlockPos2, CollectionsKt.emptyList(), index, true, ((kotlin.jvm.functions.Function1) packedBlockPos -> TunnelOpeningPlanner.isWithinTargetRadius(list, idx, (PackedBlockPos) packedBlockPos)));
   }

   private TunnelOpeningPlanner.TunnelResult planAndVerifyOpening(
      PathNodeGrid pathNodeGrid,
      BlockPassabilityGrid blockPassabilityGrid,
      double doubleVal,
      double doubleVal2,
      double doubleVal3,
      PackedBlockPos packedBlockPos,
      List list,
      int idx,
      boolean flag,
      Function1 callback
   ) {
      MiningWalkabilityGraph miningWalkabilityGraph = new MiningWalkabilityGraph(pathNodeGrid);
      miningWalkabilityGraph.rebuildAllSlices();
      Long val = miningWalkabilityGraph.findNearestStandableNode(doubleVal, doubleVal2, doubleVal3);
      if (val == null) {
         return TunnelOpeningPlanner.NoWay.INSTANCE;
      } else {
         long val2 = val;
         Iterable reachableNodes = miningWalkabilityGraph.analyzeReachability(val2).getReachableNodes();
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(reachableNodes, 10));

         for (Object item : reachableNodes) {
            long val3 = ((Number)item).longValue();
            list2.add(INSTANCE.toStandableBlockPos(pathNodeGrid, val3));
         }

         reachableNodes = (List)list2;
         list2 = new ArrayList();

         for (Object item2 : reachableNodes) {
            PackedBlockPos packedBlockPos2 = (PackedBlockPos)item2;
            if (isPosWithinSearchWindow(packedBlockPos, packedBlockPos2)) {
               list2.add(item2);
            }
         }

         List list3 = (List)list2;
         HashMap map = new HashMap();
         Iterator it = miningWalkabilityGraph.getStandableHeightsView().keySet().iterator();

         while (it.hasNext()) {
            long val4 = ((Number)it.next()).longValue();
            long[] neighbors = miningWalkabilityGraph.getNeighbors(val4);
            int index = 0;

            for (int i = neighbors.length; index < i; index++) {
               long val5 = neighbors[index];
               Map map2 = map;
               Long val6 = val5;
               Object obj = map2.get(val6);
               Object item7;
               if (obj == null) {
                  List list4 = new ArrayList();
                  map2.put(val6, list4);
                  item7 = list4;
               } else {
                  item7 = obj;
               }

               Collection collection = (Collection)item7;
               val6 = val4;
               collection.add(val6);
            }
         }

         Iterable keys = miningWalkabilityGraph.getStandableHeightsView().keySet();
         list2 = new HashSet();

         for (Object item3 : keys) {
            long val7 = ((Number)item3).longValue();
            if ((Boolean)callback.invoke(INSTANCE.toStandableBlockPos(pathNodeGrid, val7))) {
               list2.add(item3);
            }
         }

         HashSet set = (HashSet)list2;
         ArrayDeque arrayDeque = new ArrayDeque(set);

         while (!arrayDeque.isEmpty()) {
            List list5 = (List)map.get(arrayDeque.removeFirst());
            if (list5 == null) {
               list5 = CollectionsKt.emptyList();
            }

            Iterator it2 = list5.iterator();

            while (it2.hasNext()) {
               long val8 = ((Number)it2.next()).longValue();
               if (set.add(val8)) {
                  arrayDeque.addLast(val8);
               }
            }
         }

         Collection collection2 = list;
         Iterable iterable = set;
         Collection collection3 = collection2;
         Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item4 : iterable) {
            long val9 = ((Number)item4).longValue();
            list6.add(INSTANCE.toStandableBlockPos(pathNodeGrid, val9));
         }

         Iterable iterable2 = (List)list6;
         list6 = new ArrayList();

         for (Object item5 : iterable2) {
            PackedBlockPos packedBlockPos3 = (PackedBlockPos)item5;
            if (isPosWithinSearchWindow(packedBlockPos, packedBlockPos3)) {
               list6.add(item5);
            }
         }

         List list7 = CollectionsKt.plus(collection3, (List)list6);
         TunnelOpeningPlanner.TunnelResult tunnelResult = this.searchMinimalOpening(pathNodeGrid, blockPassabilityGrid, list3, list7, packedBlockPos, idx);
         if (flag && tunnelResult instanceof TunnelOpeningPlanner.Opening && !this.verifyOpeningReachability(pathNodeGrid, (TunnelOpeningPlanner.Opening)tunnelResult, doubleVal, doubleVal2, doubleVal3, callback)) {
            Iterable iterable3 = set;
            list6 = new HashSet();

            for (Object item6 : iterable3) {
               long val10 = ((Number)item6).longValue();
               PackedBlockPos packedBlockPos4 = INSTANCE.toStandableBlockPos(pathNodeGrid, val10);
               list6.add(BlockPosCodec.INSTANCE.resolveTimestamp(packedBlockPos4.getBlockX(), packedBlockPos4.getBlockY() - 1, packedBlockPos4.getBlockZ()));
            }

            HashSet set2 = (HashSet)list6;
            TunnelOpeningPlanner.TunnelResult tunnelResult2 = this.searchMinimalOpening(pathNodeGrid, ((BlockPassabilityGrid) (arg, offset, step) -> TunnelOpeningPlanner.isProtectedOrUnbreakable(set2, blockPassabilityGrid, arg, offset, step)), list3, list7, packedBlockPos, idx);
            return tunnelResult2 instanceof TunnelOpeningPlanner.Opening && this.verifyOpeningReachability(pathNodeGrid, (TunnelOpeningPlanner.Opening)tunnelResult2, doubleVal, doubleVal2, doubleVal3, callback)
               ? tunnelResult2
               : TunnelOpeningPlanner.NoWay.INSTANCE;
         } else {
            return tunnelResult;
         }
      }
   }

   private boolean verifyOpeningReachability(PathNodeGrid pathNodeGrid, TunnelOpeningPlanner.Opening opening, double doubleVal, double doubleVal2, double doubleVal3, Function1 callback) {
      Iterable distinctBlocks = opening.getDistinctBlocks();
      Collection set = new HashSet();

      for (Object item : distinctBlocks) {
         PackedBlockPos packedBlockPos = (PackedBlockPos)item;
         set.add(packedBlockPos.getPackedCoord());
      }

      HashSet set2 = (HashSet)set;
      PathNodeGrid pathNodeGrid2 = (arg, idx, index) -> TunnelOpeningPlanner.getSimulatedBlockShape(set2, pathNodeGrid, arg, idx, index);
      MiningWalkabilityGraph miningWalkabilityGraph = new MiningWalkabilityGraph(pathNodeGrid2);
      miningWalkabilityGraph.rebuildAllSlices();
      Long val = miningWalkabilityGraph.findNearestStandableNode(doubleVal, doubleVal2, doubleVal3);
      if (val == null) {
         return false;
      } else {
         long val2 = val;
         Iterable reachableNodes = miningWalkabilityGraph.analyzeReachability(val2).getReachableNodes();
         boolean flag;
         if (reachableNodes instanceof Collection && ((Collection)reachableNodes).isEmpty()) {
            flag = false;
         } else {
            Iterator it = reachableNodes.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               long val3 = ((Number)obj).longValue();
               if ((Boolean)callback.invoke(INSTANCE.toStandableBlockPos(pathNodeGrid2, val3))) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }
   }

   private PackedBlockPos toStandableBlockPos(PathNodeGrid pathNodeGrid, long longVal) {
      PackedBlockPos packedBlockPos = BlockPosCodec.INSTANCE.createTimestamp(longVal);
      return pathNodeGrid.getNodeState(packedBlockPos.getBlockX(), packedBlockPos.getBlockY(), packedBlockPos.getBlockZ()).isClimbable()
         ? packedBlockPos
         : new PackedBlockPos(packedBlockPos.getBlockX(), packedBlockPos.getBlockY() + 1, packedBlockPos.getBlockZ());
   }

   public final List collectHeadroomObstacles(PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid, double doubleVal, double doubleVal2, double doubleVal3) {
      int idx = (int)Math.floor(doubleVal);
      int index = (int)Math.floor(doubleVal3);
      int index2 = (int)Math.floor(doubleVal2 + 0.001);
      PathBlockInfo nodeState = pathNodeGrid.getNodeState(idx, index2, index);
      boolean flag = !pathNodeGrid.getNodeState(idx, index2 - 1, index).isClimbable() || !nodeState.isClimbable() && (double)index2 + nodeState.getMinY() <= doubleVal2 + 0.001;
      if (flag) {
         List list = this.collectColumnObstacles(pathNodeGrid, blockPassabilityGrid, idx, index, index2, doubleVal2);
         List list2 = !list.isEmpty() ? list : null;
         if (list2 != null) {
            return list2;
         }
      }

      ArrayList list3 = new ArrayList();
      int index3 = (int)Math.floor(doubleVal - 0.3 + 0.001);
      int index4 = (int)Math.floor(doubleVal + 0.3 - 0.001);
      for (; index3 <= index4; index3++) {
            int index5 = (int)Math.floor(doubleVal3 - 0.3 + 0.001);
            int index6 = (int)Math.floor(doubleVal3 + 0.3 - 0.001);
            for (; index5 <= index6; index5++) {
                  list3.add(new PackedBlockPos(index3, 0, index5));
            }

      }

      List list4 = list3;
      if (list4.size() > 1) {
         CollectionsKt.sortWith(list4, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         PackedBlockPos cmpPackedBlockPos = (PackedBlockPos)_cmpA2;
         Comparable cmpComparable = cmpPackedBlockPos.getBlockX() == (idx) && cmpPackedBlockPos.getBlockZ() == (index) ? 0 : 1;
         cmpPackedBlockPos = (PackedBlockPos)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpPackedBlockPos.getBlockX() == (idx) && cmpPackedBlockPos.getBlockZ() == (index) ? 0 : 1);
      }));
      }

      for (PackedBlockPos packedBlockPos : ((Iterable<PackedBlockPos>)(list3))) {
         Integer intVal = this.findColumnFloorY(pathNodeGrid, packedBlockPos.getBlockX(), packedBlockPos.getBlockZ(), doubleVal, doubleVal2, doubleVal3);
         if (intVal != null) {
            int index7 = intVal;
            List list5 = this.collectColumnObstacles(pathNodeGrid, blockPassabilityGrid, packedBlockPos.getBlockX(), packedBlockPos.getBlockZ(), index7 + 1, doubleVal2);
            List list6 = !list5.isEmpty() ? list5 : null;
            if (list6 != null) {
               return list6;
            }
         }
      }

      return CollectionsKt.emptyList();
   }

   private List collectColumnObstacles(PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid, int idx, int offset, int step, double doubleVal) {
      ArrayList list = new ArrayList();
      int index = step;
      int index2 = (int)Math.floor(doubleVal + 1.8 - 0.001);
      for (; index <= index2; index++) {
            Iterable outlineBoxes = pathNodeGrid.getNodeState(idx, index, offset).getOutlineBoxes();
            boolean flag;
            if (outlineBoxes instanceof Collection && ((Collection)outlineBoxes).isEmpty()) {
               flag = false;
            } else {
               Iterator it = outlineBoxes.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  BoundingBoxD boundingBoxD = (BoundingBoxD)obj;
                  if ((double)index + boundingBoxD.getMinY() < doubleVal + 1.8 - 0.001 && (double)index + boundingBoxD.getMaxY() > doubleVal + 0.001) {
                     flag = true;
                     break;
                  }
               }
            }

            boolean matched = flag;
            if (matched && !blockPassabilityGrid.isPassable(idx, index, offset)) {
               list.add(new PackedBlockPos(idx, index, offset));
            }

                  }

      return list;
   }

   private Integer findColumnFloorY(PathNodeGrid pathNodeGrid, int idx, int offset, double doubleVal, double doubleVal2, double doubleVal3) {
      int index = (int)Math.floor(doubleVal2 + 0.001);
      int index2 = index;
      int index3 = index - 1;
      for (; index2 >= index3; index2--) {
            Iterable outlineBoxes = pathNodeGrid.getNodeState(idx, index2, offset).getOutlineBoxes();
            boolean flag;
            if (outlineBoxes instanceof Collection && ((Collection)outlineBoxes).isEmpty()) {
               flag = false;
            } else {
               Iterator it = outlineBoxes.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  BoundingBoxD boundingBoxD = (BoundingBoxD)obj;
                  if (Math.abs((double)index2 + boundingBoxD.getMaxY() - doubleVal2) < 0.001
                     && (double)idx + boundingBoxD.getMinX() < doubleVal + 0.3
                     && (double)idx + boundingBoxD.getMaxX() > doubleVal - 0.3
                     && (double)offset + boundingBoxD.getMinZ() < doubleVal3 + 0.3
                     && (double)offset + boundingBoxD.getMaxZ() > doubleVal3 - 0.3) {
                     flag = true;
                     break;
                  }
               }
            }

            boolean matched = flag;
            if (matched) {
               return index2;
            }

                  }

      return null;
   }

   public final boolean isSafeToBreakStep(PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid, PackedBlockPos packedBlockPos, Collection collection) {
      if (!this.isBlockBreakable(pathNodeGrid, blockPassabilityGrid, packedBlockPos)) {
         return false;
      } else {
         Iterable iterable = collection;
         boolean flag;
         if (((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               PackedBlockPos packedBlockPos2 = (PackedBlockPos)obj;
               if (Math.abs(packedBlockPos2.getBlockY() - packedBlockPos.getBlockY()) <= 1
                  && Math.abs(packedBlockPos2.getBlockX() - packedBlockPos.getBlockX()) <= 2
                  && Math.abs(packedBlockPos2.getBlockZ() - packedBlockPos.getBlockZ()) <= 2
                  && INSTANCE.isBlockBreakable(pathNodeGrid, blockPassabilityGrid, packedBlockPos2)
                  && !INSTANCE.isFullTopSupport(pathNodeGrid.getNodeState(packedBlockPos2.getBlockX(), packedBlockPos2.getBlockY() - 1, packedBlockPos2.getBlockZ()))) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }
   }

   private boolean isBlockBreakable(PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid, PackedBlockPos packedBlockPos) {
      PathBlockInfo nodeState = pathNodeGrid.getNodeState(packedBlockPos.getBlockX(), packedBlockPos.getBlockY(), packedBlockPos.getBlockZ());
      return nodeState.isLiquid() && nodeState.getBlockId() == null && !blockPassabilityGrid.isPassable(packedBlockPos.getBlockX(), packedBlockPos.getBlockY(), packedBlockPos.getBlockZ());
   }

   public final boolean isFullTopSupport(PathBlockInfo pathBlockInfo) {
      if (pathBlockInfo.getMinY() <= 1.001) {
         Iterable outlineBoxes = pathBlockInfo.getOutlineBoxes();
         boolean flag;
         if (outlineBoxes instanceof Collection && ((Collection)outlineBoxes).isEmpty()) {
            flag = false;
         } else {
            Iterator it = outlineBoxes.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               BoundingBoxD boundingBoxD = (BoundingBoxD)obj;
               if (boundingBoxD.getMinX() <= 0.001
                  && boundingBoxD.getMinZ() <= 0.001
                  && boundingBoxD.getMaxX() >= 0.999
                  && boundingBoxD.getMaxZ() >= 0.999
                  && boundingBoxD.getMaxY() >= 0.999) {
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

   private static final int classifyBlockCached(HashMap map, BlockPassabilityGrid blockPassabilityGrid, PathNodeGrid pathNodeGrid, int idx, int index, int offset) {
      Map map2 = map;
      Long val = BlockPosCodec.INSTANCE.resolveTimestamp(idx, index, offset);
      Object obj = map2.get(val);
      Object item;
      if (obj == null) {
         Integer intVal = blockPassabilityGrid.isPassable(idx, index, offset) ? 2 : (pathNodeGrid.getNodeState(idx, index, offset).isClimbable() ? 0 : 1);
         map2.put(val, intVal);
         item = intVal;
      } else {
         item = obj;
      }

      return ((Number)item).intValue();
   }

   private static final boolean isWithinSearchWindow(PackedBlockPos packedBlockPos, int idx, int index, int offset) {
      return Math.abs(idx - packedBlockPos.getBlockX()) <= 18 && Math.abs(offset - packedBlockPos.getBlockZ()) <= 18 && Math.abs(index - packedBlockPos.getBlockY()) <= 14;
   }

   private static final boolean isPosWithinSearchWindow(PackedBlockPos packedBlockPos, PackedBlockPos packedBlockPos2) {
      return Math.abs(packedBlockPos2.getBlockX() - packedBlockPos.getBlockX()) <= 18
         && Math.abs(packedBlockPos2.getBlockZ() - packedBlockPos.getBlockZ()) <= 18
         && Math.abs(packedBlockPos2.getBlockY() - packedBlockPos.getBlockY()) <= 14;
   }

   public static final boolean isTargetReached(HashSet set, PackedBlockPos packedBlockPos) {
      return set.contains(packedBlockPos.getPackedCoord());
   }

   public static final boolean isWithinTargetRadius(List list, int idx, PackedBlockPos packedBlockPos) {
      Iterable iterable = list;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         for (Object item : iterable) {
            PackedBlockPos packedBlockPos2 = (PackedBlockPos)item;
            if ((packedBlockPos2.getBlockX() - packedBlockPos.getBlockX()) * (packedBlockPos2.getBlockX() - packedBlockPos.getBlockX())
                  + (packedBlockPos2.getBlockY() - packedBlockPos.getBlockY()) * (packedBlockPos2.getBlockY() - packedBlockPos.getBlockY())
                  + (packedBlockPos2.getBlockZ() - packedBlockPos.getBlockZ()) * (packedBlockPos2.getBlockZ() - packedBlockPos.getBlockZ())
               <= idx * idx) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }

   public static final boolean isProtectedOrUnbreakable(HashSet set, BlockPassabilityGrid blockPassabilityGrid, int idx, int index, int offset) {
      return set.contains(BlockPosCodec.INSTANCE.resolveTimestamp(idx, index, offset)) || blockPassabilityGrid.isPassable(idx, index, offset);
   }

   public static final PathBlockInfo getSimulatedBlockShape(HashSet set, PathNodeGrid pathNodeGrid, int idx, int index, int offset) {
      return set.contains(BlockPosCodec.INSTANCE.resolveTimestamp(idx, index, offset))
         ? MiningBlockShapeParser.INSTANCE.getEMPTY_SHAPE()
         : pathNodeGrid.getNodeState(idx, index, offset);
   }

   static {
      int[][] idxsArr = new int[4][];
      int[] idxs = new int[]{1, 0};
      idxsArr[0] = idxs;
      idxs = new int[]{-1, 0};
      idxsArr[1] = idxs;
      idxs = new int[]{0, 1};
      idxsArr[2] = idxs;
      idxs = new int[]{0, -1};
      idxsArr[3] = idxs;
      CARDINAL_OFFSETS = idxsArr;
      int[] idxs2 = new int[]{0, 1, -1, -2, -3};
      VERTICAL_DELTAS = idxs2;
   }

   public static final class SearchNode {
      public final int cost;
      public final int x;
      public final int y;
      public final int z;

      public SearchNode(int cost2, int x2, int y2, int z2) {
         this.cost = cost2;
         this.x = x2;
         this.y = y2;
         this.z = z2;
      }

      public final int getCost() {
         return this.cost;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      public final int getZ() {
         return this.z;
      }
   }


   public static final class NodeZComparator implements Comparator {
      public final Comparator delegate;

      public NodeZComparator(Comparator delegate2) {
         this.delegate = delegate2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.delegate.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            TunnelOpeningPlanner.SearchNode searchNode = (TunnelOpeningPlanner.SearchNode)obj;
            Comparable z = searchNode.getZ();
            searchNode = (TunnelOpeningPlanner.SearchNode)obj2;
            Comparable comparable = z;
            index = ComparisonsKt.compareValues(comparable, searchNode.getZ());
         }

         return index;
      }
   }

   public static final class NotNeeded implements TunnelOpeningPlanner.TunnelResult {
      public static final TunnelOpeningPlanner.NotNeeded INSTANCE = new TunnelOpeningPlanner.NotNeeded();

      @Override
      public String toString() {
         return "NotNeeded";
      }

      @Override
      public int hashCode() {
         return 1418081807;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof TunnelOpeningPlanner.NotNeeded);
      }
   }

   public static final class NodeXComparator implements Comparator {
      public final Comparator delegate;

      public NodeXComparator(Comparator delegate2) {
         this.delegate = delegate2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.delegate.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            TunnelOpeningPlanner.SearchNode searchNode = (TunnelOpeningPlanner.SearchNode)obj;
            Comparable x = searchNode.getX();
            searchNode = (TunnelOpeningPlanner.SearchNode)obj2;
            Comparable comparable = x;
            index = ComparisonsKt.compareValues(comparable, searchNode.getX());
         }

         return index;
      }
   }

   public static final class NoWay implements TunnelOpeningPlanner.TunnelResult {
      public static final TunnelOpeningPlanner.NoWay INSTANCE = new TunnelOpeningPlanner.NoWay();

      @Override
      public String toString() {
         return "NoWay";
      }

      @Override
      public int hashCode() {
         return 300633749;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof TunnelOpeningPlanner.NoWay);
      }
   }

   public static final class Opening implements TunnelOpeningPlanner.TunnelResult {
      public final PackedBlockPos from;
      public final List steps;
      public final List distinctBlocks;

      public Opening(PackedBlockPos from2, List steps2) {
         super();
         this.from = from2;
         this.steps = steps2;
         Iterable steps3 = this.steps;
         Collection list = new ArrayList();

         for (Object item : steps3) {
            TunnelOpeningPlanner.Step step = (TunnelOpeningPlanner.Step)item;
            Iterable blocks = step.getBlocks();
            CollectionsKt.addAll(list, blocks);
         }

         this.distinctBlocks = CollectionsKt.distinct((List)list);
      }

      public final PackedBlockPos getFrom() {
         return this.from;
      }

      public final List getSteps() {
         return this.steps;
      }

      public final List getDistinctBlocks() {
         return this.distinctBlocks;
      }

      @Override
      public String toString() {
         return "Opening(from=" + this.from + ", steps=" + this.steps + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.from.hashCode();
         return idx * 31 + this.steps.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TunnelOpeningPlanner.Opening)) {
            return false;
         } else {
            TunnelOpeningPlanner.Opening opening = (TunnelOpeningPlanner.Opening)other;
            return (Objects.equals(this.from, opening.from)) && (Objects.equals(this.steps, opening.steps));
         }
      }
   }

   public interface TunnelResult {
   }

   public static final class NodeYComparator implements Comparator {
      public final Comparator delegate;

      public NodeYComparator(Comparator delegate2) {
         this.delegate = delegate2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.delegate.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            TunnelOpeningPlanner.SearchNode searchNode = (TunnelOpeningPlanner.SearchNode)obj;
            Comparable y = searchNode.getY();
            searchNode = (TunnelOpeningPlanner.SearchNode)obj2;
            Comparable comparable = y;
            index = ComparisonsKt.compareValues(comparable, searchNode.getY());
         }

         return index;
      }
   }

   public static final class Step {
      public final PackedBlockPos feet;
      public final List blocks;

      public Step(PackedBlockPos feet2, List blocks2) {
         this.feet = feet2;
         this.blocks = blocks2;
      }

      public final PackedBlockPos getFeet() {
         return this.feet;
      }

      public final List getBlocks() {
         return this.blocks;
      }

      @Override
      public String toString() {
         return "Step(feet=" + this.feet + ", blocks=" + this.blocks + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.feet.hashCode();
         return idx * 31 + this.blocks.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TunnelOpeningPlanner.Step)) {
            return false;
         } else {
            TunnelOpeningPlanner.Step step = (TunnelOpeningPlanner.Step)other;
            return (Objects.equals(this.feet, step.feet)) && (Objects.equals(this.blocks, step.blocks));
         }
      }
   }

}
