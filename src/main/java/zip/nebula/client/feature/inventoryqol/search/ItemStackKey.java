package zip.nebula.client.feature.inventoryqol.search;

import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.item.ItemStack;

public final class ItemStackKey {
   public static final ItemStackKey.Companion COMPANION = new ItemStackKey.Companion(null);
   public final ItemStack templateStack;
   public final int componentsHash;
   public final int maxStackSize;

   public final ItemStack getTemplateStack() {
      return this.templateStack;
   }

   public final int getMaxStackSize() {
      return this.maxStackSize;
   }

   public ItemStackKey(ItemStack stack, int idx, DefaultConstructorMarker defaultMarker) {
      this(stack, idx);
   }

   public ItemStackKey(ItemStack templateStack2, int componentsHash2) {
      this.templateStack = templateStack2;
      this.componentsHash = componentsHash2;
      this.maxStackSize = this.templateStack.getMaxStackSize();
   }

   @Override
   public boolean equals(Object other) {
      return other instanceof ItemStackKey
         && this.componentsHash == ((ItemStackKey)other).componentsHash
         && ItemStack.isSameItemSameComponents(this.templateStack, ((ItemStackKey)other).templateStack);
   }

   @Override
   public int hashCode() {
      return this.componentsHash;
   }

   public static final class Companion {
      public Companion() {
      }

      public final ItemStackKey of(ItemStack stack) {
         return new ItemStackKey(stack.copyWithCount(1), ItemStack.hashItemAndComponents(stack), null);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
