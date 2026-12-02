package zip.nebula.client.feature.farming;

import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.CachedBlockAccessor;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.farming.macro.FarmGridSpot;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRotation;
public final class GardenRouteAutoMapper {
   public static final GardenRouteAutoMapper INSTANCE = new GardenRouteAutoMapper();

   public final GardenRouteAutoMapper.ItemsHolder computeNativeFarmSetup(FarmSetup farmSetup) {
      List nodes = farmSetup.getNodes();
      FarmingNode lastNode = (FarmingNode)CollectionsKt.lastOrNull(nodes);
      if (lastNode == null) {
         return new GardenRouteAutoMapper.ItemsHolder(CollectionsKt.emptyList(), null, null);
      }

      GardenRouteAutoMapper.GardenPlotScanner scanner = new GardenRouteAutoMapper.GardenPlotScanner();
      FarmGridSpot currentSpot = scanner.computeFarmGridSpot(lastNode.getPos());
      if (currentSpot == null) {
         return new GardenRouteAutoMapper.ItemsHolder(CollectionsKt.emptyList(), null, lastNode.getPos().getBlockPos());
      }

      FarmingRotation baseRotation = farmSetup.isSameRotation()
         ? ((FarmingNode)CollectionsKt.first(nodes)).getRotation()
         : lastNode.getRotation();
      GardenRouteAutoMapper.FarmingRotationHolder rotHolder = new GardenRouteAutoMapper.FarmingRotationHolder(
         baseRotation, lastNode.getInput()
      );
      GardenRouteAutoMapper.GardenPlotScannerHolder scannerHolder = new GardenRouteAutoMapper.GardenPlotScannerHolder(
         scanner, rotHolder.isEnabled(), this.resolveItemSetForFarmSetup(farmSetup)
      );

      List matchingDirs = new ArrayList();
      Vec3 inputVec = rotHolder.resolveVecForFarmingInput(lastNode.getInput());
      for (Direction dir : Direction.Plane.HORIZONTAL) {
         if (inputVec.dot(this.resolveVecForDirection(dir)) > 0.3) {
            matchingDirs.add(dir);
         }
      }

      Iterator dirIt = matchingDirs.iterator();
      if (!dirIt.hasNext()) {
         return new GardenRouteAutoMapper.ItemsHolder(CollectionsKt.emptyList(), null, currentSpot.getBlockPos());
      }

      Direction laneDir = (Direction)dirIt.next();
      if (dirIt.hasNext()) {
         int bestDist = this.resolveCountForFarmGridSpot(scannerHolder.transformFarmGridSpot(currentSpot, laneDir, false), currentSpot);
         do {
            Direction candidate = (Direction)dirIt.next();
            int candDist = this.resolveCountForFarmGridSpot(scannerHolder.transformFarmGridSpot(currentSpot, candidate, false), currentSpot);
            if (bestDist < candDist) {
               laneDir = candidate;
               bestDist = candDist;
            }
         } while (dirIt.hasNext());
      }

      Direction turnDir = (Direction)CollectionsKt.singleOrNull(CollectionsKt.minus(matchingDirs, laneDir));
      List generatedNodes = new ArrayList();

      while (generatedNodes.size() < 300) {
         FarmGridSpot laneEnd = GardenRouteAutoMapper.GardenPlotScannerHolder.computeFarmGridSpot(
            scannerHolder, currentSpot, laneDir, false, 4, null
         );
         if (Objects.equals(laneEnd, currentSpot)) {
            return new GardenRouteAutoMapper.ItemsHolder(generatedNodes, null, currentSpot.getBlockPos());
         }

         Direction oppositeDir = laneDir.getOpposite();
         if (laneEnd.getYValue() - currentSpot.getYValue() < -0.6 && scannerHolder.canHandleFarmGridSpot(laneEnd, oppositeDir, 1)) {
            generatedNodes.add(rotHolder.computeFarmingNode(laneEnd, oppositeDir, turnDir));
            currentSpot = laneEnd;
            laneDir = oppositeDir;
            continue;
         }

         List candidateTurns = turnDir != null
            ? CollectionsKt.listOf(turnDir)
            : CollectionsKt.listOf(new Direction[]{laneDir.getClockWise(), laneDir.getCounterClockWise()});
         List validTurns = new ArrayList();
         for (Object obj : candidateTurns) {
            Direction candTurn = (Direction)obj;
            FarmGridSpot nextLaneStart = scannerHolder.transformFarmGridSpotAlt(laneEnd, candTurn, oppositeDir);
            if (nextLaneStart != null) {
               validTurns.add(TuplesKt.to(candTurn, nextLaneStart));
            }
         }

         if (validTurns.isEmpty()) {
            return new GardenRouteAutoMapper.ItemsHolder(generatedNodes, FarmRouteUtils.toRoutePos(laneEnd.getBlockPos()), null);
         }

         Pair chosen = (Pair)CollectionsKt.singleOrNull(validTurns);
         if (chosen == null) {
            return new GardenRouteAutoMapper.ItemsHolder(generatedNodes, null, laneEnd.getBlockPos());
         }

         Direction chosenTurn = (Direction)chosen.component1();
         FarmGridSpot nextSpot = (FarmGridSpot)chosen.component2();
         generatedNodes.add(rotHolder.computeFarmingNode(laneEnd, chosenTurn, laneDir));
         generatedNodes.add(rotHolder.computeFarmingNode(nextSpot, oppositeDir, chosenTurn));
         currentSpot = nextSpot;
         laneDir = oppositeDir;
         turnDir = chosenTurn;
      }

      return new GardenRouteAutoMapper.ItemsHolder(generatedNodes, null, currentSpot.getBlockPos());
   }

   private Set resolveItemSetForFarmSetup(FarmSetup farmSetup) {
      Iterable iterable = CollectionsKt.zipWithNext(farmSetup.getNodes());
      Collection set = new LinkedHashSet();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         FarmingNode farmingNode = (FarmingNode)pair.component1();
         FarmingNode farmingNode2 = (FarmingNode)pair.component2();
         Iterable iterable2 = BlockPos.betweenClosed(
            farmingNode.getPos().getBlockPos(), farmingNode2.getPos().getBlockPos().atY(farmingNode.getPos().getY())
         );
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            BlockPos pos = (BlockPos)item2;
            list.add(pos.immutable());
         }

         Iterable iterable3 = (List)list;
         CollectionsKt.addAll(set, iterable3);
      }

      return (Set)set;
   }

   private int resolveCountForFarmGridSpot(FarmGridSpot farmGridSpot, FarmGridSpot farmGridSpot2) {
      return Math.abs(farmGridSpot.getXValue() - farmGridSpot2.getXValue()) + Math.abs(farmGridSpot.getZValue() - farmGridSpot2.getZValue());
   }

   private Vec3 resolveVecForDirection(Direction direction) {
      return Vec3.atLowerCornerOf(direction.getUnitVec3i());
   }

   public static final Vec3 computeVec(GardenRouteAutoMapper gardenRouteAutoMapper, Direction direction) {
      return gardenRouteAutoMapper.resolveVecForDirection(direction);
   }

public static enum DirectionAlt {
      FORWARD(1.0, 0.0),
      BACKWARD(-1.0, 0.0),
      LEFT(0.0, -1.0),
      RIGHT(0.0, 1.0);

      public final double distance;
      public final double distancePrimary;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private DirectionAlt(double distance2, double distancePrimary2) {
         this.distance = distance2;
         this.distancePrimary = distancePrimary2;
      }

      public final Vec3 resolveVecForDistance(double doubleVal) {
         return new Vec3(-Math.sin(doubleVal) * this.distance - Math.cos(doubleVal) * this.distancePrimary, 0.0, Math.cos(doubleVal) * this.distance - Math.sin(doubleVal) * this.distancePrimary);
      }

      public final boolean canHandleFarmingInput(FarmingInput farmingInput) {
         return switch (this) {
            case FORWARD -> farmingInput.isForward();
            case BACKWARD -> farmingInput.isBackward();
            case LEFT -> farmingInput.isLeft();
            case RIGHT -> farmingInput.isRight();
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      public final FarmingInput transformFarmingInput(FarmingInput farmingInput) {
         return FarmingInput.copyWithDefaults(farmingInput, this == FORWARD, this == BACKWARD, this == LEFT, this == RIGHT, false, false, false, 112, null);
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }


      
   }

   public static final class ItemsHolder {
      public final List items;
      public final FarmingPosition farmingPosition;
      public final BlockPos blockPos;

      public ItemsHolder(List items2, FarmingPosition farmingPosition2, BlockPos blockPos2) {
         this.items = items2;
         this.farmingPosition = farmingPosition2;
         this.blockPos = blockPos2;
      }

      public final List getItems() {
         return this.items;
      }

      public final FarmingPosition getFarmingPosition() {
         return this.farmingPosition;
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }
   }

   public static final class GardenPlotScannerHolder {
      public final GardenPlotScanner gardenPlotScanner;
      public final boolean enabled;
      public final Set itemSet;

      public GardenPlotScannerHolder(GardenPlotScanner gardenPlotScanner2, boolean enabled2, Set itemSet2) {
         this.gardenPlotScanner = gardenPlotScanner2;
         this.enabled = enabled2;
         this.itemSet = itemSet2;
      }

      public final FarmGridSpot transformFarmGridSpot(FarmGridSpot farmGridSpot, Direction direction, boolean flag) {
         ObjectRef objectRef = new ObjectRef();
         objectRef.element = farmGridSpot;
         short mask = 512;
         int idx = 0;

         for (; idx < mask; idx++) {
            FarmGridSpot farmGridSpot2 = this.gardenPlotScanner.transformFarmGridSpot((FarmGridSpot)objectRef.element, direction);
            if (farmGridSpot2 == null) {
               break;
            }

            FarmGridSpot farmGridSpot3 = farmGridSpot2;
            if (flag) {
               this.itemSet.add(farmGridSpot3.getBlockPos());
            }

            if (farmGridSpot3 == null) {
               break;
            }

            objectRef.element = farmGridSpot3;
         }

         return (FarmGridSpot)objectRef.element;
      }

      public static FarmGridSpot computeFarmGridSpot(
         GardenRouteAutoMapper.GardenPlotScannerHolder gardenPlotScannerHolder, FarmGridSpot farmGridSpot, Direction direction, boolean flag, int idx, Object obj
      ) {
         if ((idx & 4) != 0) {
            flag = true;
         }

         return gardenPlotScannerHolder.transformFarmGridSpot(farmGridSpot, direction, flag);
      }

      public final FarmGridSpot transformFarmGridSpotAlt(FarmGridSpot farmGridSpot, Direction direction, Direction direction2) {
         Object obj = null;
         obj = farmGridSpot;
         short mask = 512;
         int idx = 0;

         for (; idx < mask; idx++) {
            FarmGridSpot farmGridSpot2 = this.gardenPlotScanner.transformFarmGridSpot((FarmGridSpot)obj, direction);
            if (farmGridSpot2 == null) {
               break;
            }

            FarmGridSpot farmGridSpot3 = farmGridSpot2;
            farmGridSpot2 = farmGridSpot3.canHandleFarmGridSpot((FarmGridSpot)obj) ? farmGridSpot3 : null;
            if (farmGridSpot2 == null) {
               break;
            }

            FarmGridSpot farmGridSpot4 = farmGridSpot2;
            obj = farmGridSpot4;
            if (!this.enabled && this.canHandleFarmGridSpot(farmGridSpot4, direction2, 4)) {
               return farmGridSpot4;
            }
         }
         if (idx >= mask) {
            return null;
         }

         return (FarmGridSpot)(this.enabled && !Objects.equals(obj, farmGridSpot) && this.canHandleFarmGridSpot((FarmGridSpot)obj, direction2, 1) ? obj : null);
      }

      public final boolean canHandleFarmGridSpot(FarmGridSpot farmGridSpot, Direction direction, int idx) {
         ObjectRef objectRef = new ObjectRef();
         objectRef.element = farmGridSpot;
         int index = 0;

         for (; index < idx; index++) {
            FarmGridSpot farmGridSpot2 = this.gardenPlotScanner.transformFarmGridSpot((FarmGridSpot)objectRef.element, direction);
            if (farmGridSpot2 == null) {
               return false;
            }

            FarmGridSpot farmGridSpot3 = farmGridSpot2;
            farmGridSpot2 = Boolean.valueOf(farmGridSpot3.canHandleFarmGridSpot((FarmGridSpot)objectRef.element) && !this.itemSet.contains(farmGridSpot3.getBlockPos())) ? farmGridSpot3 : null;
            if (farmGridSpot2 == null) {
               return false;
            }

            objectRef.element = farmGridSpot2;
         }

         return true;
      }
   }

   public static final class FarmingRotationHolder {
      public final FarmingRotation farmingRotation;
      public final FarmingInput farmingInput;
      public final double distance;
      public final boolean enabled;

      public FarmingRotationHolder(FarmingRotation farmingRotation2, FarmingInput farmingInput2) {
         super();
         this.farmingRotation = farmingRotation2;
         this.farmingInput = farmingInput2;
         this.distance = Math.toRadians((double)this.farmingRotation.getYaw());
         this.enabled = Math.abs(
               Rotation.COMPANION
                  .resolveFactorAlt(this.farmingRotation.getYaw() - Rotation.COMPANION.resolveFactorSecondary(this.farmingRotation.getYaw()))
            )
            > 20.0F;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final Vec3 resolveVecForFarmingInput(FarmingInput farmingInput2) {
         Iterable entries = GardenRouteAutoMapper.DirectionAlt.getEntries();
         Collection list = new ArrayList();

         for (Object item : entries) {
            GardenRouteAutoMapper.DirectionAlt directionAlt = (GardenRouteAutoMapper.DirectionAlt)item;
            if (directionAlt.canHandleFarmingInput(farmingInput2)) {
               list.add(item);
            }
         }

         entries = (List)list;
         Vec3 ZERO = Vec3.ZERO;
         Vec3 vec = ZERO;

         for (Object item2 : entries) {
            GardenRouteAutoMapper.DirectionAlt directionAlt2 = (GardenRouteAutoMapper.DirectionAlt)item2;
            vec = vec.add(directionAlt2.resolveVecForDistance(this.distance));
         }

         return vec;
      }

      public final FarmingNode computeFarmingNode(FarmGridSpot farmGridSpot, Direction direction, Direction direction2) {
         Iterable entries = GardenRouteAutoMapper.DirectionAlt.getEntries();
         Iterator it = entries.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Object obj = it.next();
            Object item;
            if (!it.hasNext()) {
               item = obj;
            } else {
               GardenRouteAutoMapper.DirectionAlt directionAlt = (GardenRouteAutoMapper.DirectionAlt)obj;
               double value = directionAlt.resolveVecForDistance(this.distance).dot(GardenRouteAutoMapper.computeVec(GardenRouteAutoMapper.INSTANCE, direction))
                  + (
                     this.enabled && direction2 != null
                        ? directionAlt.resolveVecForDistance(this.distance).dot(GardenRouteAutoMapper.computeVec(GardenRouteAutoMapper.INSTANCE, direction2)) / (double)2
                        : 0.0
                  );

               do {
                  directionAlt = (GardenRouteAutoMapper.DirectionAlt)it.next();
                  GardenRouteAutoMapper.DirectionAlt directionAlt2 = directionAlt;
                  double value2 = directionAlt2.resolveVecForDistance(this.distance).dot(GardenRouteAutoMapper.computeVec(GardenRouteAutoMapper.INSTANCE, direction))
                     + (
                        this.enabled && direction2 != null
                           ? directionAlt2.resolveVecForDistance(this.distance).dot(GardenRouteAutoMapper.computeVec(GardenRouteAutoMapper.INSTANCE, direction2)) / (double)2
                           : 0.0
                     );
                  if (Double.compare(value, value2) < 0) {
                     obj = directionAlt;
                     value = value2;
                  }
               } while (it.hasNext());

               item = obj;
            }

            GardenRouteAutoMapper.DirectionAlt directionAlt3 = (GardenRouteAutoMapper.DirectionAlt)item;
            return new FarmingNode(FarmRouteUtils.toRoutePos(farmGridSpot.getBlockPos()), this.farmingRotation, directionAlt3.transformFarmingInput(this.farmingInput));
         }
      }
   }

    public static final class GardenPlotScanner {
       public final CachedBlockAccessor context = new CachedBlockAccessor(MinecraftAccessor.getLevel());
       @JvmField
       public static final int COUNT = CachedBlockAccessor.COMPOSE_STABILITY;
       public static final Set itemSet;

       public final FarmGridSpot computeFarmGridSpot(FarmingPosition farmingPosition) {
          Double value = this.resolveScoreForCount(farmingPosition.getX(), farmingPosition.getY(), farmingPosition.getZ(), (double)farmingPosition.getY() + 1.0);
          FarmGridSpot farmGridSpot;
          if (value != null) {
             double value2 = value.doubleValue();
             farmGridSpot = new FarmGridSpot(farmingPosition.getX(), farmingPosition.getZ(), value2);
          } else {
             farmGridSpot = null;
          }

          return farmGridSpot;
       }

       public final FarmGridSpot transformFarmGridSpot(FarmGridSpot farmGridSpot, Direction direction) {
          int idx = farmGridSpot.getXValue() + direction.getStepX();
          int index = farmGridSpot.getZValue() + direction.getStepZ();
          Iterator it = RangesKt.downTo((int)Math.floor(farmGridSpot.getYValue() + 0.6), (int)Math.floor(farmGridSpot.getYValue()) - 12).iterator();

          Double value;
          value = null;
          while (it.hasNext()) {
                int index2 = ((IntIterator)it).nextInt();
                Double value2 = this.resolveScoreForCount(idx, index2, index, farmGridSpot.getYValue() + 0.6);
                if (value2 == null) {
                   continue;
                }

                value = value2;
                break;
             }

          if (value != null) {
             double value3 = value;
             if (!this.canHandleCount(idx, index, Math.max(value3, farmGridSpot.getYValue()))) {
                return null;
             } else {
                FarmGridSpot farmGridSpot2 = new FarmGridSpot(idx, index, value3);
                return !itemSet.contains(this.context.getBlockState(idx, farmGridSpot2.getBlockPos().getY(), index).getBlock()) ? farmGridSpot2 : null;
             }
          } else {
             return null;
          }
       }

       private Double resolveScoreForCount(int idx, int index, int offset, double doubleVal) {
          Iterable iterable = this.resolveItemsForCount(idx, index, offset);
          Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

          for (Object item : iterable) {
             AABB bounds = (AABB)item;
             list.add(bounds.maxY);
          }

          iterable = (List)list;
          list = new ArrayList();

          for (Object item2 : iterable) {
             double value = ((Number)item2).doubleValue();
             if (value <= doubleVal + 1.0E-4) {
                list.add(item2);
             }
          }

          return ((java.lang.Double)(CollectionsKt.maxOrNull(((Iterable<Comparable>)((List)list)))));
       }

       private boolean canHandleCount(int idx, int offset, double doubleVal) {
          Iterable intRange = new IntRange((int)Math.floor(doubleVal), (int)Math.floor(doubleVal + 1.8));
          boolean flag;
          if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
             flag = true;
          } else {
             Iterator it = intRange.iterator();

             while (true) {
                if (!it.hasNext()) {
                   flag = true;
                   break;
                }

                int index = ((IntIterator)it).nextInt();
                Iterable iterable = this.resolveItemsForCount(idx, index, offset);
                if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                   flag = false;
                } else {
                   Iterator it2 = iterable.iterator();

                   flag = false;
                   while (it2.hasNext()) {

                      Object obj = it2.next();
                      AABB bounds = (AABB)obj;
                      if (bounds.minY < doubleVal + 1.8 - 1.0E-4 && bounds.maxY > doubleVal + 1.0E-4) {
                         flag = true;
                         break;
                      }
                   }
                }

                if (flag) {
                   flag = false;
                   break;
                }
             }
          }

          return flag;
       }

       private List resolveItemsForCount(int idx, int index, int offset) {
          BlockPos pos = new BlockPos(idx, index, offset);
          Iterable iterable = this.context.getBlockState(idx, index, offset).getCollisionShape(MinecraftAccessor.getLevel(), pos).toAabbs();
          Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

          for (Object item : iterable) {
             AABB bounds = (AABB)item;
             list.add(bounds.move(pos));
          }

          iterable = (List)list;
          list = new ArrayList();

          for (Object item2 : iterable) {
             AABB bounds2 = (AABB)item2;
             if (bounds2.maxX > (double)idx + 0.2
                && bounds2.minX < (double)(idx + 1) - 0.2
                && bounds2.maxZ > (double)offset + 0.2
                && bounds2.minZ < (double)(offset + 1) - 0.2) {
                list.add(item2);
             }
          }

          return (List)list;
       }

       static {
          Block[] blocks = new Block[]{Blocks.MELON, Blocks.PUMPKIN, Blocks.CARVED_PUMPKIN, Blocks.CACTUS};
          itemSet = SetsKt.setOf(blocks);
       }

    }
}
