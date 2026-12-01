package zip.nebula.client.feature.foraging;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class TreeLogClusterScanner {
   public static final TreeLogClusterScanner INSTANCE = new TreeLogClusterScanner();

   public final List resolveItemsForBlockPos(BlockPos pos, ForagingBlock foragingBlock, boolean flag, boolean flag2, Integer intVal) {
      List list = new ArrayList();
      HashSet set = new HashSet();
      LinkedList list2 = new LinkedList();
      int idx = intVal != null ? intVal : (flag2 ? this.resolveCountForForagingBlock(foragingBlock, flag) : Integer.MAX_VALUE);
      list2.add(pos);
      set.add(pos);

      while (list.size() < idx && !list2.isEmpty()) {
         BlockPos pos2 = (BlockPos)list2.pollFirst();
         if (pos2 == null) {
            break;
         }

         BlockPos pos3 = pos2;
         list.add(pos3);
         int index = pos3.getX() - 1;
         int index2 = pos3.getY() - 1;
         int index3 = pos3.getZ() - 1;
         int index4 = pos3.getX() + 1;
         int index5 = pos3.getY() + 1;
         int index6 = pos3.getZ() + 1;
         CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
         BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
             BlockState blockState = mutableBlockEntry.state;
             BlockPos pos4 = mutableBlockEntry.pos;
             if (!set.contains(pos4) && foragingBlock.matchesState(blockState)) {
                BlockPos pos5 = mutableBlockEntry.toImmutablePos();
                list2.add(pos5);
                set.add(pos5);
             }
         });
      }

      return list;
   }

   public final int resolveCountForForagingBlock(ForagingBlock foragingBlock, boolean flag) {
      double value = ForagingStatsFetcher.INSTANCE.getDistance() * (flag ? 0.5 : 1.0);
      List list = foragingBlock != null ? foragingBlock.getItems() : null;
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      List list2 = list;
      int idx;
      if (list2.isEmpty()) {
         idx = Math.min((int)value, 35);
      } else {
         Iterable iterable = list2;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            idx = 0;
         } else {
            int index = 0;

            for (Object item : iterable) {
               int index2 = ((Number)item).intValue();
               if ((double)index2 <= value) {
                  if (++index < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            idx = index;
         }
      }

      int index3 = idx;
      return 1 + index3;
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (ForagingMacroFeature.INSTANCE.getShowSweepOverlay()) {
         Object item;
         label79: {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               ItemStack mainHandItem = player.getMainHandItem();
               if (mainHandItem != null) {
                  item = mainHandItem.getItem();
                  break label79;
               }
            }

            item = null;
         }

         if (item instanceof AxeItem) {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if ((hitResult != null ? hitResult.getType() : null) == HitResult.Type.BLOCK) {
               BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
               BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(blockPos);
               Iterable all_trees = ForagingTreeRegistry.INSTANCE.getALL_TREES();
               Iterator it = all_trees.iterator();

               item = null;
               while (it.hasNext()) {
                     Object obj = it.next();
                     ForagingBlock foragingBlock = (ForagingBlock)obj;
                     if (!foragingBlock.matchesState(blockStateOrCached)) {
                        continue;
                     }

                     item = obj;
                     break;
                  }

               Object foragingBlock2 = (item);
               if (foragingBlock2 != null) {
                  for (BlockPos pos : ((Iterable<BlockPos>)(computeItems(this, blockPos, ((ForagingBlock) foragingBlock2), false, false, null, 24, null)))) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        new AABB(pos),
                        ColorUtil.withAlpha(Color.GREEN, 120),
                        ColorUtil.withAlpha(Color.GREEN, 160),
                        0.0,
                        false,
                        false,
                        56,
                        null
                     );
                  }
               }

               return;
            }

            BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
               RaycastUtil.INSTANCE,
               MinecraftAccessor.getPlayer().getEyePosition(),
               Rotation.COMPANION.getRotationAlt(),
               50.0,
               false,
               false,
               false,
               false,
               null,
               224,
               null
            );
            if (blockHitResult.getType() == HitResult.Type.BLOCK) {
               BlockPos blockPos2 = blockHitResult.getBlockPos();
               BlockState blockStateOrCached2 = WorldUtils.getBlockStateOrCached(blockPos2);
               Iterable all_trees2 = ForagingTreeRegistry.INSTANCE.getALL_TREES();
               Iterator it2 = all_trees2.iterator();

               item = null;
               while (it2.hasNext()) {

                  Object item2 = it2.next();
                  ForagingBlock foragingBlock3 = (ForagingBlock)item2;
                  if (foragingBlock3.matchesState(blockStateOrCached2)) {
                     item = item2;
                     break;
                  }
               }

               Object foragingBlock4 = (item);
               if (foragingBlock4 != null) {
                  for (BlockPos pos2 : ((Iterable<BlockPos>)(computeItems(this, blockPos2, ((ForagingBlock) foragingBlock4), true, false, null, 24, null)))) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        new AABB(pos2),
                        ColorUtil.withAlpha(Color.RED, 120),
                        ColorUtil.withAlpha(Color.RED, 160),
                        0.0,
                        false,
                        false,
                        56,
                        null
                     );
                  }
               }
            }

            return;
         }
      }
   }

   public static List computeItems(
      TreeLogClusterScanner treeLogClusterScanner, BlockPos pos, ForagingBlock foragingBlock, boolean flag, boolean flag2, Integer intVal, int idx, Object obj
   ) {
      if ((idx & 8) != 0) {
         flag2 = true;
      }

      if ((idx & 16) != 0) {
         intVal = null;
      }

      return treeLogClusterScanner.resolveItemsForBlockPos(pos, foragingBlock, flag, flag2, intVal);
   }
}
