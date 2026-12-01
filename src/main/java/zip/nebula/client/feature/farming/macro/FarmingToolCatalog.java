package zip.nebula.client.feature.farming.macro;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class FarmingToolCatalog {
   public static final FarmingToolCatalog INSTANCE = new FarmingToolCatalog();
   public static final List items;
   public static final List secondaryItems;

   private List resolveTheoreticalHoe(String str) {
      String[] strs = new String[]{"THEORETICAL_HOE_" + str + "_3", "THEORETICAL_HOE_" + str + "_2", "THEORETICAL_HOE_" + str + "_1"};
      return CollectionsKt.listOf(strs);
   }

   private List resolveDicer(String str) {
      String[] strs = new String[]{str + "_DICER_3", str + "_DICER_2", str + "_DICER"};
      return CollectionsKt.listOf(strs);
   }

   private List resolveItems(SkyblockCropType skyblockCropType) {
      return switch (skyblockCropType) {
         case COCOA_BEANS -> {
            String[] strs = new String[]{"COCO_CHOPPER_3", "COCO_CHOPPER_2", "COCO_CHOPPER"};
            yield CollectionsKt.listOf(strs);
         }
         case CACTUS -> {
            String[] strs2 = new String[]{"CACTUS_KNIFE_3", "CACTUS_KNIFE_2", "CACTUS_KNIFE"};
            yield CollectionsKt.listOf(strs2);
         }
         case MUSHROOM -> {
            String[] strs3 = new String[]{"FUNGI_CUTTER_3", "FUNGI_CUTTER_2", "FUNGI_CUTTER", "DAEDALUS_AXE", "STARRED_DAEDALUS_AXE"};
            yield CollectionsKt.listOf(strs3);
         }
         case WHEAT -> this.resolveTheoreticalHoe("WHEAT");
         case CARROT -> this.resolveTheoreticalHoe("CARROT");
         case POTATO -> this.resolveTheoreticalHoe("POTATO");
         case NETHER_WART -> this.resolveTheoreticalHoe("WARTS");
         case SUGAR_CANE -> this.resolveTheoreticalHoe("CANE");
         case MELON -> this.resolveDicer("MELON");
         case PUMPKIN -> this.resolveDicer("PUMPKIN");
         case SUNFLOWER -> this.resolveTheoreticalHoe("SUNFLOWER");
         case MOONFLOWER -> this.resolveTheoreticalHoe("MOONFLOWER");
         case WILD_ROSE -> this.resolveTheoreticalHoe("WILD_ROSE");
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private List resolveItemsSecondary(SkyblockCropType skyblockCropType) {
      return CollectionsKt.plus(this.resolveItems(skyblockCropType), switch (skyblockCropType) {
         case COCOA_BEANS, MELON, PUMPKIN -> secondaryItems;
         default -> items;
      });
   }

   public final boolean canHandleWheat(SkyblockCropType skyblockCropType) {
      Integer intVal = SkyBlockMenuHelper.INSTANCE.findCount(this.resolveItemsSecondary(skyblockCropType));
      if (intVal != null) {
         int idx = intVal;
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "farming-tool", null, 4, null);
         return true;
      } else {
         return false;
      }
   }

   public final boolean canHandleWheatSecondary(SkyblockCropType skyblockCropType) {
      Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      boolean flag;
      if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
         flag = false;
      } else {
         Iterator it = itemsFallback.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack = (ItemStack)obj;
            if (NebulaRuntime.isCharSequenceAlt(SkyBlockItemUtils.resolveText(stack), INSTANCE.resolveItemsSecondary(skyblockCropType), true)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public final void updateWheat(SkyblockCropType skyblockCropType, Function1 callback) {
      Iterable intRange = new IntRange(0, 7);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!MinecraftAccessor.getPlayer().getInventory().getItem(idx).isEmpty()) {
               continue;
            }

            obj = (Integer)item;
            break;
         }

      int index;
      if (obj != null) {
         index = ((Number)(obj)).intValue();
      } else {
         Integer selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
         int index2 = selectedSlot.intValue();
         index = (index2 != 8 ? selectedSlot : null) != null ? index2 != 8 ? selectedSlot : null : 0;
      }

      int index3 = index;
      InventoryTaskManager.invokeWithDefaults(
         InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ById(this.resolveItemsSecondary(skyblockCropType)), index3, 0, false, callback, 12, null
      );
   }

   public final SkyblockCropType resolveWheat(ItemStack stack) {
      Iterable entries = SkyblockCropType.getEntries();
      Object obj = null;
      boolean flag = false;
      Iterator it = entries.iterator();

      Object item;
      while (true) {
         if (!it.hasNext()) {
            item = !flag ? null : obj;
            break;
         }

         Object item2 = it.next();
         SkyblockCropType skyblockCropType = (SkyblockCropType)item2;
         if (NebulaRuntime.isCharSequenceAlt(SkyBlockItemUtils.resolveText(stack), INSTANCE.resolveItems(skyblockCropType), true)) {
            if (flag) {
               item = null;
               break;
            }

            obj = item2;
            flag = true;
         }
      }

      return (SkyblockCropType)item;
   }

   public final boolean isFarmingTool() {
      if (!HotbarSlotStack.INSTANCE.isTextPrimary("farming-tool")) {
         Iterable entries = SkyblockCropType.getEntries();
         Collection list = new ArrayList();

         for (Object item : entries) {
            SkyblockCropType skyblockCropType = (SkyblockCropType)item;
            Iterable iterable = this.resolveItemsSecondary(skyblockCropType);
            CollectionsKt.addAll(list, iterable);
         }

         Integer intVal = SkyBlockMenuHelper.INSTANCE.findCount((List)list);
         if (intVal == null) {
            return false;
         }

         int idx = intVal;
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "farming-tool", null, 4, null);
      }

      return HotbarSlotStack.INSTANCE.isTextPrimary("farming-tool")
         && HotbarSlotStack.INSTANCE.isCount(MinecraftAccessor.getPlayer().getInventory().getSelectedSlot());
   }

   static {
      String[] strs = new String[]{
         "ADVANCED_GARDENING_HOE",
         "BASIC_GARDENING_HOE",
         "PROMISING_HOE",
         "ROOKIE_HOE",
         "DIAMOND_HOE",
         "IRON_HOE",
         "GOLD_HOE",
         "STONE_HOE",
         "WOOD_HOE",
         "BINGHOE"
      };
      items = CollectionsKt.listOf(strs);
      strs = new String[]{"ADVANCED_GARDENING_AXE", "BASIC_GARDENING_AXE"};
      secondaryItems = CollectionsKt.listOf(strs);
   }

   
}
