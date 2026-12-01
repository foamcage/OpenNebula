package zip.nebula.client.feature.inventoryqol.search;

import net.minecraft.world.item.ItemStack;

public final class HoveredSlotTracker {
   public static final HoveredSlotTracker INSTANCE = new HoveredSlotTracker();
   public static ItemStack itemStack = ItemStack.EMPTY;
   public static ItemStack itemStackPrimary;
   public static ItemStack itemStackSecondary;

   public final void applyItemStack(ItemStack stack, Runnable task) {
      ItemStack stack2 = itemStackPrimary;
      itemStackPrimary = stack;

      try {
         task.run();
      } finally {
         itemStackPrimary = stack2;
      }
   }

   public final ItemStack getItemStack() {
      return itemStack;
   }

   public final void updateState() {
      itemStackSecondary = itemStackPrimary;
   }

   public final void applyEnabled(boolean flag) {
      ItemStack stack;
      if (flag) {
         stack = itemStackSecondary;
         if (itemStackSecondary == null) {
            stack = ItemStack.EMPTY;
         }
      } else {
         stack = ItemStack.EMPTY;
      }

      itemStack = stack;
      itemStackSecondary = null;
   }
}
