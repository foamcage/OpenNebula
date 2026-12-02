package zip.nebula.client.feature.farming;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.feature.farming.route.GardenBoundsUtil;
public final class FarmRouteValidator {
   public static final FarmRouteValidator INSTANCE = new FarmRouteValidator();

   public final List resolveItemsForFarmSetup(FarmSetup farmSetup, FarmingNode farmingNode, Integer intVal) {
      List list = new ArrayList();
      int idx = intVal != null ? intVal - 1 : farmSetup.getNodes().size();
      this.handleNode(idx + 1, farmingNode, list, true);
      if (!(0 <= idx) || (idx > farmSetup.getNodes().size())) {
         list.add("Node position must be between 1 and " + (farmSetup.getNodes().size() + 1) + ".");
         return list;
      } else {
         FarmingNode orNull = (FarmingNode)CollectionsKt.getOrNull(farmSetup.getNodes(), idx - 1);
         if (orNull != null) {
            FarmingNode farmingNode2 = orNull;
            String str = INSTANCE.computeNativeCount(idx, farmingNode2, farmingNode);
            if (str != null) {
               String text = str;
               list.add(text);
            }
         }

         orNull = (FarmingNode)CollectionsKt.getOrNull(farmSetup.getNodes(), idx);
         if (orNull != null) {
            FarmingNode farmingNode3 = orNull;
            String text2 = INSTANCE.computeNativeCount(idx + 1, farmingNode, farmingNode3);
            if (text2 != null) {
               String text3 = text2;
               list.add(text3);
            }
         }

         if (idx == farmSetup.getNodes().size()) {
            FarmingPosition rewarp = farmSetup.getRewarp();
            if (rewarp != null) {
               FarmingPosition farmingPosition = rewarp;
               String text4 = INSTANCE.computeNativeCount(idx + 1, farmingNode, INSTANCE.transformFarmingNode(farmingNode, farmingPosition));
               if (text4 != null) {
                  String text5 = text4;
                  list.add(text5);
               }
            }
         }

         return list;
      }
   }

   public final List resolveItemsForFarmSetupAlt(FarmSetup farmSetup, int idx, FarmingNode farmingNode) {
      Iterable nodes = farmSetup.getNodes();
      Object obj = null;
      Object item2 = null;
      Collection list = new ArrayList();
      int index = 0;

      for (Object item : nodes) {
         int index2 = index++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         if (index2 != idx) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      return this.resolveItemsForFarmSetup(FarmSetup.copyWithDefaults(farmSetup, (String)item2, (SkyblockCropType)obj, list2, null, false, 27, null), farmingNode, idx + 1);
   }

   public final List resolveItemsForFarmSetup(FarmSetup farmSetup, FarmingPosition farmingPosition) {
      List list;
      label18: {
         FarmingNode farmingNode = (FarmingNode)CollectionsKt.lastOrNull(farmSetup.getNodes());
         if (farmingNode != null) {
            String str = INSTANCE.computeNativeCount(
               farmSetup.getNodes().size(), farmingNode, INSTANCE.transformFarmingNode(farmingNode, farmingPosition)
            );
            if (str != null) {
               list = CollectionsKt.listOf(str);
               break label18;
            }
         }

         list = null;
      }

      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      return list;
   }

   public final FarmingRouteSnapshot computeFarmingRouteSnapshot(FarmSetup farmSetup) {
      List list = new ArrayList();
      if (farmSetup.getFarmType() == null) {
         list.add("Pick the crop this farm grows.");
      }

      if (farmSetup.getNodes().size() < 2) {
         list.add("Add at least 2 nodes: the start and the first lane change.");
      }

      Iterable nodes = farmSetup.getNodes();
      int idx = 0;

      for (Object item : nodes) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         FarmingNode farmingNode = (FarmingNode)item;
         INSTANCE.handleNode(index + 1, farmingNode, list, false);
      }

      if (farmSetup.getNodes().size() >= 2
         && farmSetup.getRewarp() == null
         && !Objects.equals(
            ((FarmingNode)CollectionsKt.last(farmSetup.getNodes())).getPos(), ((FarmingNode)CollectionsKt.first(farmSetup.getNodes())).getPos()
         )) {
         list.add("The route isn't finished. Close the loop on node 1, or set a warp point where the farm ends.");
      }

      List list2 = list.isEmpty() ? this.computeNativeFarmSetup(farmSetup, list) : CollectionsKt.emptyList();
      return new FarmingRouteSnapshot(farmSetup, list2, list);
   }

   public final FarmingRouteLane computeFarmingRouteLane(FarmingRouteSnapshot farmingRouteSnapshot, Vec3 vec) {
      Iterable lanes = farmingRouteSnapshot.getLanes();
      Collection list = new ArrayList();

      for (Object item : lanes) {
         FarmingRouteLane farmingRouteLane = (FarmingRouteLane)item;
         if (farmingRouteLane.resolveDistanceForVecSecondary(vec) <= 1.35) {
            list.add(item);
         }
      }

      lanes = (List)list;
      Iterator it = lanes.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item4 = it.next();
         if (!it.hasNext()) {
            obj = item4;
         } else {
            FarmingRouteLane farmingRouteLane2 = (FarmingRouteLane)item4;
            double value = farmingRouteLane2.resolveDistanceForVecSecondary(vec);

            do {
               Object item5 = it.next();
               FarmingRouteLane farmingRouteLane3 = (FarmingRouteLane)item5;
               double value2 = farmingRouteLane3.resolveDistanceForVecSecondary(vec);
               if (Double.compare(value, value2) > 0) {
                  item4 = item5;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item4;
         }
      }

      if (obj == null) {
         BlockPos pos = BlockPos.containing(vec.x, vec.y - 0.05, vec.z);
         Iterable lanes2 = farmingRouteSnapshot.getLanes();
         Collection list2 = new ArrayList();

         for (Object item2 : lanes2) {
            FarmingRouteLane farmingRouteLane4 = (FarmingRouteLane)item2;
            if (farmingRouteLane4.getLaneBlocks().contains(pos)) {
               list2.add(item2);
            }
         }

         Iterable iterable = (List)list2;
         Iterator it2 = iterable.iterator();
         if (!it2.hasNext()) {
            obj = null;
         } else {
            Object item6 = it2.next();
            if (!it2.hasNext()) {
               obj = item6;
            } else {
               FarmingRouteLane farmingRouteLane5 = (FarmingRouteLane)item6;
               double value3 = farmingRouteLane5.resolveDistanceForVecPrimary(vec);

               do {
                  Object item7 = it2.next();
                  FarmingRouteLane farmingRouteLane6 = (FarmingRouteLane)item7;
                  double value4 = farmingRouteLane6.resolveDistanceForVecPrimary(vec);
                  if (Double.compare(value3, value4) > 0) {
                     item6 = item7;
                     value3 = value4;
                  }
               } while (it2.hasNext());

               obj = item6;
            }
         }

         if (obj == null) {
            Iterable lanes3 = farmingRouteSnapshot.getLanes();
            Collection list3 = new ArrayList();

            for (Object item3 : lanes3) {
               FarmingRouteLane farmingRouteLane7 = (FarmingRouteLane)item3;
               if (farmingRouteLane7.resolveDistanceForVecPrimary(vec) <= 0.87) {
                  list3.add(item3);
               }
            }

            Iterable iterable2 = (List)list3;
            Iterator it3 = iterable2.iterator();
            if (!it3.hasNext()) {
               obj = null;
            } else {
               Object item8 = it3.next();
               if (!it3.hasNext()) {
                  obj = item8;
               } else {
                  FarmingRouteLane farmingRouteLane8 = (FarmingRouteLane)item8;
                  double value5 = farmingRouteLane8.resolveDistanceForVecPrimary(vec);

                  do {
                     Object item9 = it3.next();
                     FarmingRouteLane farmingRouteLane9 = (FarmingRouteLane)item9;
                     double value6 = farmingRouteLane9.resolveDistanceForVecPrimary(vec);
                     if (Double.compare(value5, value6) > 0) {
                        item8 = item9;
                        value5 = value6;
                     }
                  } while (it3.hasNext());

                  obj = item8;
               }
            }

         }
      }

      return ((FarmingRouteLane)(obj));
   }

   public final double computeDistance(FarmingRouteSnapshot farmingRouteSnapshot, Vec3 vec) {
      Iterator it = farmingRouteSnapshot.getLanes().iterator();
      Double value;
      if (!it.hasNext()) {
         value = null;
      } else {
         FarmingRouteLane farmingRouteLane = (FarmingRouteLane)it.next();
         double value2 = farmingRouteLane.resolveDistanceForVecSecondary(vec);

         while (it.hasNext()) {
            FarmingRouteLane farmingRouteLane2 = (FarmingRouteLane)it.next();
            double value3 = farmingRouteLane2.resolveDistanceForVecSecondary(vec);
            value2 = Math.min(value2, value3);
         }

         value = value2;
      }

      return value != null ? value : Double.MAX_VALUE;
   }

   public final boolean canHandleFarmingRouteSnapshot(FarmingRouteSnapshot farmingRouteSnapshot, Vec3 vec, double doubleVal) {
      return this.computeDistance(farmingRouteSnapshot, vec) <= doubleVal;
   }

   public static boolean matchesFarmRouteValidator(FarmRouteValidator farmRouteValidator, FarmingRouteSnapshot farmingRouteSnapshot, Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = 2.0;
      }

      return farmRouteValidator.canHandleFarmingRouteSnapshot(farmingRouteSnapshot, vec, doubleVal);
   }

   private final List computeNativeFarmSetup(FarmSetup farmSetup, List list) {
      List nodes;
      if (farmSetup.isSameRotation()) {
         zip.nebula.client.feature.farming.route.FarmingRotation firstRotation = ((FarmingNode)CollectionsKt.first(farmSetup.getNodes())).getRotation();
         Iterable rawNodes = farmSetup.getNodes();
         Collection mappedNodes = new ArrayList(CollectionsKt.collectionSizeOrDefault(rawNodes, 10));

         for (Object item : rawNodes) {
            mappedNodes.add(FarmingNode.copyWithDefaults((FarmingNode)item, null, firstRotation, null, 5, null));
         }

         nodes = (List)mappedNodes;
      } else {
         nodes = farmSetup.getNodes();
      }

      Iterable pairs = CollectionsKt.zipWithNext(nodes);
      Collection lanes = new ArrayList(CollectionsKt.collectionSizeOrDefault(pairs, 10));
      int idx = 0;

      for (Object item : pairs) {
         int currentIdx = idx++;
         if (currentIdx < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         kotlin.Pair pair = (kotlin.Pair)item;
         lanes.add(
            computeFarmingRouteLane(
               INSTANCE, currentIdx + 1, (FarmingNode)pair.component1(), (FarmingNode)pair.component2(), list, null, 16, null
            )
         );
      }

      FarmingPosition rewarp = farmSetup.getRewarp();
      FarmingRouteLane rewarpLane = null;
      if (rewarp != null && !nodes.isEmpty()) {
         FarmingNode lastNode = (FarmingNode)CollectionsKt.last(nodes);
         if (!Objects.equals(lastNode.getPos(), rewarp)) {
            rewarpLane = this.computeFarmingRouteLane(
               nodes.size(), lastNode, this.transformFarmingNode(lastNode, rewarp), list, FarmSegmentType.REWARP
            );
         }
      }

      return CollectionsKt.plus((List)lanes, CollectionsKt.listOfNotNull(rewarpLane));
   }

   private FarmingRouteLane computeFarmingRouteLane(int idx, FarmingNode farmingNode, FarmingNode farmingNode2, List list, FarmSegmentType farmSegmentType) {
      String str = this.computeNativeCount(idx, farmingNode, farmingNode2);
      if (str != null) {
         list.add(str);
      }

      Vec3 vec = WorldUtils.topCenterOf(farmingNode.getPos().getBlockPos());
      Vec3 vec2 = WorldUtils.topCenterOf(farmingNode2.getPos().getBlockPos());
      return new FarmingRouteLane(idx, farmingNode, farmingNode2, vec, vec2, farmSegmentType, FarmRouteUtils.sampleFootprintBlocks(vec, vec2, 0.42));
   }

   public static FarmingRouteLane computeFarmingRouteLane(
      FarmRouteValidator farmRouteValidator, int idx, FarmingNode farmingNode, FarmingNode farmingNode2, List list, FarmSegmentType farmSegmentType, int index, Object obj
   ) {
      if ((index & 16) != 0) {
         farmSegmentType = FarmRouteUtils.classifySegment(farmingNode, farmingNode2);
      }

      return farmRouteValidator.computeFarmingRouteLane(idx, farmingNode, farmingNode2, list, farmSegmentType);
   }

   private FarmingNode transformFarmingNode(FarmingNode farmingNode, FarmingPosition farmingPosition) {
      return new FarmingNode(farmingPosition, farmingNode.getRotation(), farmingNode.getInput());
   }

   private void handleNode(int idx, FarmingNode farmingNode, List list, boolean flag) {
      if (!farmingNode.getRotation().isRotationReady()) {
         list.add("Node " + idx + " has an invalid rotation.");
      }

      if (!farmingNode.getInput().isInputReadySecondary()) {
         list.add("Node " + idx + " needs at least one key, without opposite keys (" + farmingNode.getInput().getText() + ").");
      }

      if (flag && MinecraftAccessor.getLevel() != null && !GardenBoundsUtil.matchesBlockPos(farmingNode.getPos().getBlockPos())) {
         Collection collection = list;
         int x = farmingNode.getPos().getX();
         int z = farmingNode.getPos().getZ();
         int y = farmingNode.getPos().getY();
         int index = x;
         collection.add("You can't stand on node " + idx + " at " + index + ", " + y + ", " + z + ".");
      }
   }

   private final String computeNativeCount(int idx, FarmingNode farmingNode, FarmingNode farmingNode2) {
      FarmingPosition pos1 = farmingNode.getPos();
      FarmingPosition pos2 = farmingNode2.getPos();
      if (Objects.equals(pos1, pos2)) {
         return "Lane " + idx + " starts and ends on the same block.";
      } else if (pos2.getY() > pos1.getY()) {
         return "Lane " + idx + " goes up. Lanes can only stay level or drop down.";
      } else if (pos2.getY() < pos1.getY()) {
         return pos1.getX() != pos2.getX() && pos1.getZ() != pos2.getZ()
            ? "Lane " + idx + " drops down diagonally. Keep the same X or Z while dropping."
            : null;
      } else {
         return pos1.getX() != pos2.getX() && pos1.getZ() != pos2.getZ()
            ? "Lane " + idx + " is diagonal. Add a lane change at the corner."
            : null;
      }
   }

}
