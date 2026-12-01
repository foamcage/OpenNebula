package zip.nebula.client.util.pathfinding.grid;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.BeaconBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.BigDripleafStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.DryVegetationBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.TallDryGrassBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.WeepingVinesBlock;
import net.minecraft.world.level.block.WeepingVinesPlantBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.io.LittleEndianByteWriter;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.MudBlock;
import net.minecraft.world.level.block.SoulSandBlock;
import net.minecraft.world.level.block.state.BlockState;
public final class BlockStateTableSerializer {
   public static final BlockStateTableSerializer INSTANCE = new BlockStateTableSerializer();
   public static final List PASSABLE_DECORATION_BLOCKS;
   public static final List CLIMBABLE_OR_SMALL_SOLID_BLOCKS;
   public static final List TALL_BARRIER_BLOCKS;
   public static final List NON_SUPPORTING_BLOCKS;
   public static final List SPECIAL_CLIMB_OR_PAD_BLOCKS;
   public static final List INTERACTABLE_BLOCKS;

   private int getStepHeightSixteenths(BlockState blockState) {
      Block block = blockState.getBlock();

      return switch ((Object) (block)) {
         case SlabBlock _ -> blockState.getValue(SlabBlock.TYPE) == SlabType.BOTTOM ? 8 : 16;
         case StairBlock _ -> blockState.getValue(StairBlock.HALF) == Half.TOP ? 16 : 8;
         case FenceGateBlock _ -> blockState.getValue(FenceGateBlock.OPEN) ? 0 : 24;
         case FenceBlock _ -> 24;
         case WallBlock _ -> 24;
         case FarmlandBlock _ -> 14;
         case SoulSandBlock _ -> 14;
         case MudBlock _ -> 14;
         case HoneyBlock _ -> 15;
         case CactusBlock _ -> 16;
         case SkullBlock _ -> 8;
         case SnowLayerBlock _ -> {
            int idx = ((Number)blockState.getValue(SnowLayerBlock.LAYERS)).intValue();
            yield idx == 8 ? 16 : (idx - 1) * 2;
         }
         case TrapDoorBlock _ -> blockState.getValue(TrapDoorBlock.OPEN) ? 0 : (blockState.getValue(TrapDoorBlock.HALF) == Half.TOP ? 16 : 3);
         case CarpetBlock _ -> 1;
         case BedBlock _ -> 9;
         case DecoratedPotBlock _ -> 16;
         case LanternBlock _ -> blockState.getValue(LanternBlock.HANGING) ? 10 : 9;
         case LilyPadBlock _ -> 1;
         case AzaleaBlock _ -> 16;
         case DirtPathBlock _ -> 16;
         case IronBarsBlock _ -> 16;
         case EndPortalFrameBlock _ -> 13;
         case LadderBlock _ -> 16;
         case VineBlock _ -> 16;
         case null, default -> {
            if (block.hasDynamicShape()) {
               yield 16;
            } else if (!blockState.getFluidState().isEmpty()) {
               yield 16;
            } else if (blockState.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
               yield 16;
            } else {
               Integer fullTopHeightSixteenths = this.getFullTopHeightSixteenths(blockState);
               int index = fullTopHeightSixteenths.intValue();
               yield (index >= 3 ? fullTopHeightSixteenths : null) != null ? index >= 3 ? fullTopHeightSixteenths : null : 0;
            }
         }
      };
   }

   private Triple getOffsetProfile(BlockState blockState) {
      if (!blockState.hasOffsetFunction()) {
         return new Triple(0, 0.0F, 0.0F);
      } else {
         Block block = blockState.getBlock();
         BlockPos[] posArr = new BlockPos[]{
            new BlockPos(1, 0, 7), new BlockPos(13, 0, 2), new BlockPos(-5, 0, 9)
         };
         Iterable iterable = CollectionsKt.listOf(posArr);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            label56: {
               for (Object item : iterable) {
                  BlockPos pos = (BlockPos)item;
                  if (blockState.getOffset(pos).y != 0.0) {
                     flag = true;
                     break label56;
                  }
               }

               flag = false;
            }
         }

         boolean matched = flag;
         return new Triple(matched ? 2 : 1, block.getMaxHorizontalOffset(), block.getMaxVerticalOffset());
      }
   }

   private int getFullTopHeightSixteenths(BlockState blockState) {
      if (!blockState.getBlock().hasDynamicShape() && this.hasFullTopFace(blockState)) {
         VoxelShape collisionShape = blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         return RangesKt.coerceIn(MathKt.roundToInt(collisionShape.max(Axis.Y) * 16.0), 0, 16);
      } else {
         return 0;
      }
   }

   private int getWalkabilityClass(BlockState blockState) {
      if (blockState.isAir()) {
         return 0;
      } else {
         Block block = blockState.getBlock();
         if (block instanceof CarpetBlock) {
            return 0;
         } else {
            if (block instanceof AzaleaBlock || block instanceof HopperBlock || block instanceof LilyPadBlock || block instanceof BedBlock || block instanceof DecoratedPotBlock || block instanceof HoneyBlock) {
      return 1;
            } else {
      if (block instanceof TrapDoorBlock && !(Boolean)blockState.getValue(TrapDoorBlock.OPEN)) {
                     return 1;
                  } else if (block instanceof LadderBlock || block instanceof VineBlock) {
                     return 2;
                  } else if (block instanceof SnowLayerBlock) {
                     return ((Number)blockState.getValue(SnowLayerBlock.LAYERS)).intValue() > 2 ? 1 : 0;
                  } else if (block instanceof CropBlock
                     || block instanceof StemBlock
                     || block instanceof NetherWartBlock
                     || block instanceof SugarCaneBlock
                     || block instanceof SweetBerryBushBlock
                     || Objects.equals(block, Blocks.COBWEB)
                     || Objects.equals(block, Blocks.BAMBOO_SAPLING)) {
                     return 0;
                  } else if (!blockState.getFluidState().isEmpty()) {
                     VoxelShape collisionShape = blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                     return collisionShape.isEmpty() ? 2 : 1;
                  } else if (!blockState.isPathfindable(PathComputationType.LAND)) {
                     return 1;
                  } else {
                     return this.getFullTopHeightSixteenths(blockState) >= 3 ? 1 : 0;
                  }
            }
         }
      }
   }

   public final boolean isSolidStandable(BlockState blockState) {
      return this.getWalkabilityClass(blockState) == 1 && this.getStepHeightSixteenths(blockState) > 0;
   }

   public static final Unit writeCollisionBox(LittleEndianByteWriter littleEndianByteWriter, AABB bounds) {
      littleEndianByteWriter.resolveBoundingBox(bounds);
      return Unit.INSTANCE;
   }

   public final boolean isInteractableBlock(BlockState blockState) {
      return this.matchesAnyBlockClass(blockState.getBlock(), INTERACTABLE_BLOCKS);
   }

   private boolean hasFullTopFace(BlockState blockState) {
      if (blockState.getBlock().hasDynamicShape()) {
         return true;
      } else {
         VoxelShape collisionShape = blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         return !collisionShape.isEmpty()
            && !Shapes.joinIsNotEmpty(Shapes.block(), collisionShape.move(0.0, 1.0 - collisionShape.max(Axis.Y), 0.0).getFaceShape(Direction.UP), BooleanOp.ONLY_FIRST);
      }
   }

   private List extractCollisionBoxes(BlockState blockState) {
      if (blockState.getBlock().hasDynamicShape()) {
         return CollectionsKt.listOf(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
      } else {

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         VoxelShape voxelShape = Shapes.empty();
         VoxelShape voxelShape2 = (VoxelShape)(KotlinResultUtils.isFailure(obj) ? voxelShape : obj);
         if (voxelShape2.isEmpty()) {
            return CollectionsKt.emptyList();
         } else {
            Vec3 vec = blockState.hasOffsetFunction() ? blockState.getOffset(BlockPos.ZERO) : null;
            Iterable iterable = voxelShape2.toAabbs();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               AABB bounds = (AABB)item;
               list.add(vec != null ? bounds.move(-vec.x, -vec.y, -vec.z) : bounds);
            }

            return (List)list;
         }
      }
   }

   public final byte[] serializeBlockStateTable() {
      LinkedHashMap map = new LinkedHashMap();
      map.put(CollectionsKt.emptyList(), 0);
      map.put(CollectionsKt.listOf(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)), 1);
      ArrayList list = new ArrayList(Block.BLOCK_STATE_REGISTRY.size());
      int idx = 0;

      for (int i = Block.BLOCK_STATE_REGISTRY.size(); idx < i; idx++) {
         BlockState blockState = (BlockState)Block.BLOCK_STATE_REGISTRY.byId(idx);
         if (blockState == null) {
            blockState = Blocks.AIR.defaultBlockState();
         }

         list.add(blockState);
      }

      LittleEndianByteWriter littleEndianByteWriter2 = new LittleEndianByteWriter(1048576);
      littleEndianByteWriter2.resolveCount(list.size());

      for (BlockState blockState2 : ((Iterable<BlockState>)(list))) {
         List list2 = this.extractCollisionBoxes(blockState2);
         Map map2 = map;
         Object obj = map2.get(list2);
         Object item;
         if (obj == null) {
            Integer count = map.size();
            map2.put(list2, count);
            item = count;
         } else {
            item = obj;
         }

         int index = ((Number)item).intValue();
         littleEndianByteWriter2.resolveCount(this.computeBlockFlags(blockState2));
         littleEndianByteWriter2.resolveCountPrimary(this.getWalkabilityClass(blockState2));
         littleEndianByteWriter2.resolveCountPrimary(this.getStepHeightSixteenths(blockState2));
         littleEndianByteWriter2.resolveCount(index);
         littleEndianByteWriter2.resolveCountPrimary(this.encodeStairMetadata(blockState2));
         littleEndianByteWriter2.resolveFactor(blockState2.getFluidState().isEmpty() ? 0.0F : blockState2.getFluidState().getOwnHeight());
         Triple offsetProfile = this.getOffsetProfile(blockState2);
         int index2 = ((Number)offsetProfile.component1()).intValue();
         float amount = ((Number)offsetProfile.component2()).floatValue();
         float amount2 = ((Number)offsetProfile.component3()).floatValue();
         littleEndianByteWriter2.resolveCountPrimary(index2);
         littleEndianByteWriter2.resolveFactor(amount);
         littleEndianByteWriter2.resolveFactor(amount2);
         Block block = blockState2.getBlock();
         littleEndianByteWriter2.resolveFactor(block.getFriction());
         littleEndianByteWriter2.resolveFactor(block.getSpeedFactor());
         littleEndianByteWriter2.resolveFactor(block.getJumpFactor());
         littleEndianByteWriter2.resolveFactor(block.getBounceRestitution());
         littleEndianByteWriter2.resolveText(blockState2.toString());
      }

      littleEndianByteWriter2.resolveCountSecondary(Block.getId(Blocks.AIR.defaultBlockState()));
      LittleEndianByteWriter littleEndianByteWriter3 = new LittleEndianByteWriter(1048576);
      littleEndianByteWriter3.resolveCount(map.size());

      for (List list3 : ((Iterable<java.util.List>)(map.keySet()))) {
         littleEndianByteWriter3.resolveCollection(list3, ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, bounds) -> BlockStateTableSerializer.writeCollisionBox((LittleEndianByteWriter) littleEndianByteWriter, (AABB) bounds)));
      }

      return ArraysKt.plus(littleEndianByteWriter3.getFlagByte(), littleEndianByteWriter2.getFlagByte());
   }

   static {
      Class[] classVals = new Class[]{
         LightBlock.class,
         ButtonBlock.class,
         SkullBlock.class,
         DoublePlantBlock.class,
         WallSkullBlock.class,
         LadderBlock.class,
         SaplingBlock.class,
         FlowerBlock.class,
         StemBlock.class,
         CropBlock.class,
         RailBlock.class,
         BubbleColumnBlock.class,
         CocoaBlock.class,
         TripWireBlock.class,
         TripWireHookBlock.class,
         FireBlock.class,
         AirBlock.class,
         TorchBlock.class,
         FlowerPotBlock.class,
         TallFlowerBlock.class,
         TallDryGrassBlock.class,
         BushBlock.class,
         SeagrassBlock.class,
         TallSeagrassBlock.class,
         SugarCaneBlock.class,
         LiquidBlock.class,
         MushroomBlock.class,
         PistonHeadBlock.class,
         WebBlock.class,
         TallGrassBlock.class,
         DryVegetationBlock.class,
         SmallDripleafBlock.class,
         LeverBlock.class,
         NetherWartBlock.class,
         NetherPortalBlock.class,
         RedStoneWireBlock.class,
         ComparatorBlock.class,
         RedstoneTorchBlock.class,
         RepeaterBlock.class,
         VineBlock.class,
         FlowerBedBlock.class,
         LeafLitterBlock.class,
         BigDripleafStemBlock.class,
         WeepingVinesBlock.class,
         WeepingVinesPlantBlock.class,
         CandleBlock.class
      };
      PASSABLE_DECORATION_BLOCKS = CollectionsKt.listOf(classVals);
      classVals = new Class[]{LadderBlock.class, SkullBlock.class, FlowerPotBlock.class};
      CLIMBABLE_OR_SMALL_SOLID_BLOCKS = CollectionsKt.listOf(classVals);
      classVals = new Class[]{FenceBlock.class, FenceGateBlock.class, WallBlock.class};
      TALL_BARRIER_BLOCKS = CollectionsKt.listOf(classVals);
      classVals = new Class[]{
         AirBlock.class,
         BaseFireBlock.class,
         LiquidBlock.class,
         CarpetBlock.class,
         RedStoneWireBlock.class,
         MushroomBlock.class,
         NetherWartBlock.class,
         TripWireBlock.class,
         ButtonBlock.class,
         BaseRailBlock.class
      };
      NON_SUPPORTING_BLOCKS = CollectionsKt.listOf(classVals);
      classVals = new Class[]{LadderBlock.class, VineBlock.class, LilyPadBlock.class};
      SPECIAL_CLIMB_OR_PAD_BLOCKS = CollectionsKt.listOf(classVals);
      classVals = new Class[]{
         ChestBlock.class,
         BarrelBlock.class,
         AbstractFurnaceBlock.class,
         HopperBlock.class,
         DispenserBlock.class,
         ShulkerBoxBlock.class,
         EnderChestBlock.class,
         BrewingStandBlock.class,
         CraftingTableBlock.class,
         AnvilBlock.class,
         EnchantingTableBlock.class,
         LoomBlock.class,
         GrindstoneBlock.class,
         StonecutterBlock.class,
         CartographyTableBlock.class,
         SmithingTableBlock.class,
         BeaconBlock.class,
         LecternBlock.class,
         DoorBlock.class,
         TrapDoorBlock.class,
         FenceGateBlock.class,
         ButtonBlock.class,
         LeverBlock.class,
         BedBlock.class,
         NoteBlock.class,
         DiodeBlock.class,
         DaylightDetectorBlock.class,
         CakeBlock.class,
         AbstractCauldronBlock.class,
         FlowerPotBlock.class,
         SignBlock.class,
         JukeboxBlock.class,
         RespawnAnchorBlock.class,
         BellBlock.class,
         ComposterBlock.class,
         CommandBlock.class,
         StructureBlock.class,
         CampfireBlock.class
      };
      INTERACTABLE_BLOCKS = CollectionsKt.listOf(classVals);
   }

   public final boolean isHazardBlock(BlockState blockState) {
      Block block = blockState.getBlock();
      return block instanceof CactusBlock
         || block instanceof BaseFireBlock
         || block instanceof MagmaBlock
         || block instanceof SweetBerryBushBlock
         || block instanceof PointedDripstoneBlock
         || Objects.equals(block, Blocks.WITHER_ROSE)
         || Objects.equals(block, Blocks.POWDER_SNOW)
         || Objects.equals(block, Blocks.COBWEB)
         || block instanceof CampfireBlock && (Boolean)blockState.getValue(CampfireBlock.LIT);
   }

   private boolean matchesAnyBlockClass(Block block, List list) {
      Iterable iterable = list;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            Class classVal = (Class)obj;
            if (classVal.isInstance(block)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   private int computeBlockFlags(BlockState blockState) {
      Block block = blockState.getBlock();
      FluidState fluidState = blockState.getFluidState();
      int idx = 0;
      if (blockState.isAir()) {
         idx |= 1;
      }

      if (fluidState.is(FluidTags.WATER)) {
         idx |= 2;
      }

      if (fluidState.is(FluidTags.LAVA)) {
         idx = idx | 4 | 4096 | 8388608;
      }

      if (blockState.is(BlockTags.CLIMBABLE)) {
         idx |= 8;
      }

      if (block instanceof BubbleColumnBlock) {
         idx |= blockState.getValue(BubbleColumnBlock.DRAG_DOWN) ? 32 : 16;
      }

      if (block instanceof FenceBlock || block instanceof WallBlock || block instanceof FenceGateBlock) {
         idx |= 64;
      }
      if (block instanceof CarpetBlock) {
         idx |= 128;
      }
      if (block instanceof SnowLayerBlock) {
         idx |= 256;
      }
      if (block instanceof StairBlock) {
         idx |= 512;
      }
      if (block instanceof TrapDoorBlock) {
         idx |= 1024;
      }
      if (block instanceof LilyPadBlock) {
         idx |= 2048;
      }
      if (this.isHazardBlock(blockState)) {
         idx |= 4096;
      }
      if (this.isDamageHazardBlock(blockState)) {
         idx |= 8388608;
      }
      if (this.hasFullTopFace(blockState)) {
         idx |= 8192;
      }
      if (block.hasDynamicShape()) {
         idx |= 16384;
      }
      if (this.matchesAnyBlockClass(block, PASSABLE_DECORATION_BLOCKS)) {
         idx |= 32768;
      }
      if (this.matchesAnyBlockClass(block, CLIMBABLE_OR_SMALL_SOLID_BLOCKS)) {
         idx |= 65536;
      }
      if (this.matchesAnyBlockClass(block, TALL_BARRIER_BLOCKS)) {
         idx |= 131072;
      }
      if (this.matchesAnyBlockClass(block, NON_SUPPORTING_BLOCKS)) {
         idx |= 262144;
      }
      if (block instanceof SlabBlock && blockState.getValue(SlabBlock.TYPE) != SlabType.DOUBLE) {
         idx |= 524288;
      }
      if (this.matchesAnyBlockClass(block, SPECIAL_CLIMB_OR_PAD_BLOCKS)) {
         idx |= 1048576;
      }
      if (this.matchesAnyBlockClass(block, INTERACTABLE_BLOCKS)) {
         idx |= 2097152;
      }
      if (Objects.equals(block, Blocks.SLIME_BLOCK)) {
         idx |= 4194304;
      }
      if (Objects.equals(block, Blocks.HONEY_BLOCK)) {
         idx |= 16777216;
      }
      return idx;
   }

   public final boolean isDamageHazardBlock(BlockState blockState) {
      Block block = blockState.getBlock();
      return block instanceof CactusBlock
         || block instanceof BaseFireBlock
         || block instanceof MagmaBlock
         || block instanceof SweetBerryBushBlock
         || Objects.equals(block, Blocks.POWDER_SNOW)
         || block instanceof CampfireBlock && (Boolean)blockState.getValue(CampfireBlock.LIT);
   }

   private int encodeStairMetadata(BlockState blockState) {
      if (!(blockState.getBlock() instanceof StairBlock)) {
         return 0;
      } else {
         byte sizeDp = switch (((Direction)blockState.getValue(StairBlock.FACING))) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
         };

         byte sizeDp2 = switch (((StairsShape)blockState.getValue(StairBlock.SHAPE))) {
            case STRAIGHT -> 0;
            case INNER_LEFT -> 1;
            case INNER_RIGHT -> 2;
            case OUTER_LEFT -> 3;
            case OUTER_RIGHT -> 4;
            default -> throw new NoWhenBranchMatchedException();
         };
         int idx = blockState.getValue(StairBlock.HALF) == Half.BOTTOM ? 2 : 0;
         return 1 | idx | sizeDp << 2 | sizeDp2 << 4;
      }
   }

}
