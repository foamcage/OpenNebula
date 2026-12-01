package zip.nebula.client.feature.dungeonutils.brush;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.Vec3i;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class DungeonBrushSelection {
   public static final DungeonBrushSelection INSTANCE = new DungeonBrushSelection();
   public static boolean active;
   public static BlockState blockStateSerializer = Blocks.GLASS.defaultBlockState();
   public static BlockPos blockPos;

   public final void setActive(boolean flag) {
      active = flag;
   }

   @Subscribe
   public final void onPickBlock(ClickInteractionEvent.PickBlock pickBlock) {
      if (active && pickBlock.getHitResult().getType() == HitResult.Type.BLOCK) {
         HitResult hitResult = pickBlock.getHitResult();
         if (hitResult instanceof BlockHitResult) {
            BlockPos blockPos2 = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null).getBlockPos();
            if (blockPos2 != null) {
               BlockPos pos = blockPos2;
               BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
               Block block = loadedBlockState.getBlock();
               if (Objects.equals(block, Blocks.AIR)) {
                  return;
               }

               INSTANCE.updateBlockState(block, loadedBlockState);
               pickBlock.cancel();
            }
         }
      }
   }

   @Subscribe
   public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (active && startUseItem.getHitResult().getType() == HitResult.Type.BLOCK) {
         HitResult hitResult = startUseItem.getHitResult();
         if (hitResult instanceof BlockHitResult) {
            BlockPos blockPos2 = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null).getBlockPos();
            if (blockPos2 != null) {
               BlockPos pos = blockPos2;
               Vec3i unitVec3i = ((BlockHitResult)startUseItem.getHitResult()).getDirection().getUnitVec3i();
               if (INSTANCE.shouldBlockPos(false, pos.offset(unitVec3i))) {
                  startUseItem.cancel();
               }
            }
         }
      }
   }

   public final boolean isActive() {
      return active;
   }

   public final void updateBlockState(Block block, BlockState blockState) {
      blockStateSerializer = blockState == null ? block.defaultBlockState() : block.withPropertiesOf(blockState);
      NebulaChatLogger.processTextSecondary("Selected brush block " + block.getName().getString());
   }

   @Subscribe
   public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      if (active && startAttack.getHitResult().getType() == HitResult.Type.BLOCK) {
         HitResult hitResult = startAttack.getHitResult();
         if (hitResult instanceof BlockHitResult) {
            BlockPos blockPos2 = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null).getBlockPos();
            if (blockPos2 != null) {
               BlockPos pos = blockPos2;
               if (INSTANCE.shouldBlockPos(true, pos)) {
                  startAttack.cancel();
               }
            }
         }
      }
   }

   private boolean shouldBlockPos(boolean flag, BlockPos pos) {
      blockPos = pos;
      Object companion = BrushFeature.INSTANCE.resolveEntry(pos);
      if (companion == null) {
         return false;
      } else {
         BrushFeature.Companion companion2 = ((BrushFeature.Companion) companion);
         GhostBlockAction ghostBlockAction;
         if (flag) {
            Map blockOverrides = companion2.getBlockOverrides();
            boolean matched;
            if (blockOverrides.isEmpty()) {
               matched = false;
            } else {
               Iterator it = blockOverrides.entrySet().iterator();

               matched = false;
               while (it.hasNext()) {

                  Entry entry = (Entry)it.next();
                  if (((Set)entry.getValue()).remove(companion2.getOriginPos())) {
                     matched = true;
                     break;
                  }
               }
            }

            ghostBlockAction = matched ? GhostBlockAction.RemoveCustomBlock : GhostBlockAction.AddGhostBlock;
         } else {
            Set set = (Set)companion2.getBlockOverrides().get(Blocks.AIR.defaultBlockState());
            ghostBlockAction = set != null && set.remove(companion2.getOriginPos()) && !MinecraftAccessor.getPlayer().isShiftKeyDown()
               ? GhostBlockAction.RemoveGhostBlock
               : GhostBlockAction.PlaceCustomBlock;
         }

         GhostBlockAction ghostBlockAction2 = ghostBlockAction;

         return switch (ghostBlockAction2) {
            case PlaceCustomBlock -> {
               BlockState stateForPlacement = blockStateSerializer.getBlock()
                  .getStateForPlacement(
                     new BlockPlaceContext(
                        MinecraftAccessor.getPlayer(),
                        InteractionHand.MAIN_HAND,
                        MinecraftAccessor.getPlayer().getInventory().getSelectedItem(),
                        (BlockHitResult)MinecraftAccessor.getInstance().hitResult
                     )
                  );
               if (stateForPlacement == null) {
                  stateForPlacement = blockStateSerializer;
               }

               BlockState blockState = stateForPlacement;
               Map blockOverrides2 = companion2.getBlockOverrides();
               BlockState blockState2 = companion2.transformBlockState(blockState);
               Object obj = blockOverrides2.get(blockState2);
               if (obj == null) {
                  Object set2 = new LinkedHashSet();
                  blockOverrides2.put(blockState2, ((Set) set2));
                  companion = ((set2));
               } else {
                  companion = obj;
               }

               ((Set)companion).add(companion2.getOriginPos());
               MinecraftAccessor.getLevel().setBlock(pos, blockState, 0, 0);
               yield true;
            }
            case RemoveCustomBlock -> {
               MinecraftAccessor.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), 0, 0);
               yield true;
            }
            case AddGhostBlock -> {
               Map blockOverrides3 = companion2.getBlockOverrides();
               BlockState blockState3 = Blocks.AIR.defaultBlockState();
               Object item = blockOverrides3.get(blockState3);
               if (item == null) {
                  Object set3 = new LinkedHashSet();
                  blockOverrides3.put(blockState3, ((Set) set3));
                  companion = ((set3));
               } else {
                  companion = item;
               }

               ((Set)companion).add(companion2.getOriginPos());
               MinecraftAccessor.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), 0, 0);
               yield true;
            }
            case RemoveGhostBlock -> false;
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

    public static enum GhostBlockAction {
       PlaceCustomBlock,
       RemoveCustomBlock,
       AddGhostBlock,
       RemoveGhostBlock;

       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
