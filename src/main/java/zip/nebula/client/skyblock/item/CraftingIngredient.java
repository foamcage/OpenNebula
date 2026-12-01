package zip.nebula.client.skyblock.item;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class CraftingIngredient {
   public final String itemName;
   public final int count;

   public final int getCount() {
      return this.count;
   }

   public final int component2() {
      return this.count;
   }

   public final String getItemName() {
      return this.itemName;
   }

   public final String component22() {
      return this.itemName;
   }

   public CraftingIngredient(String itemName2, int count2) {
      this.itemName = itemName2;
      this.count = count2;
   }

   public CraftingIngredient(String str, int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 2) != 0) {
         idx = 1;
      }

      this(str, idx);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CraftingIngredient)) {
         return false;
      } else {
         CraftingIngredient craftingIngredient = (CraftingIngredient)other;
         return (Objects.equals(this.itemName, craftingIngredient.itemName)) && (this.count == craftingIngredient.count);
      }
   }

   @Override
   public String toString() {
      return "CraftingIngredient(itemName=" + this.itemName + ", count=" + this.count + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.itemName.hashCode();
      return idx * 31 + Integer.hashCode(this.count);
   }

   public CraftingIngredient(String str) {
      this(str, 0, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
