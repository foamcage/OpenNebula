package zip.nebula.client.feature.economy.bazaar;

import java.util.List;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.item.ItemStack;
public final class NpcSellTarget {
   public final List itemNames;
   public final Function1 alsoSell;

   public final List getItemNames() {
      return this.itemNames;
   }

   public NpcSellTarget(List itemNames2, Function1 alsoSell2) {
      this.itemNames = itemNames2;
      this.alsoSell = alsoSell2;
   }

   public NpcSellTarget(List list, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         callback = ((kotlin.jvm.functions.Function1) stack -> NpcSellTarget.defaultAlsoSellPredicate((ItemStack) stack));
      }

      this(list, callback);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof NpcSellTarget)) {
         return false;
      } else {
         NpcSellTarget npcSellTarget = (NpcSellTarget)other;
         return (Objects.equals(this.itemNames, npcSellTarget.itemNames)) && (Objects.equals(this.alsoSell, npcSellTarget.alsoSell));
      }
   }

   @Override
   public String toString() {
      return "NPCSellTarget(itemNames=" + this.itemNames + ", alsoSell=" + this.alsoSell + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.itemNames.hashCode();
      return idx * 31 + this.alsoSell.hashCode();
   }

   public final Function1 getAlsoSell() {
      return this.alsoSell;
   }

   public static final boolean defaultAlsoSellPredicate(ItemStack stack) {
      return false;
   }

   public NpcSellTarget(java.util.List list) {
      this(list, (kotlin.jvm.functions.Function1) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
