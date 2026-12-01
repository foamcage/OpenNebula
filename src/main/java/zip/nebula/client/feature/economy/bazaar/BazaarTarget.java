package zip.nebula.client.feature.economy.bazaar;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class BazaarTarget {
   public final String itemName;
   public final BazaarOrderSide type;
   public final Integer amount;

   public final BazaarOrderSide getType() {
      return this.type;
   }

   public final String getItemName() {
      return this.itemName;
   }

   public final Integer getAmount() {
      return this.amount;
   }

   public BazaarTarget(String itemName2, BazaarOrderSide type2, Integer amount2) {
      this.itemName = itemName2;
      this.type = type2;
      this.amount = amount2;
   }

   public BazaarTarget(String str, BazaarOrderSide bazaarOrderSide, Integer intVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         intVal = 1;
      }

      this(str, bazaarOrderSide, intVal);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BazaarTarget)) {
         return false;
      } else {
         BazaarTarget bazaarTarget = (BazaarTarget)other;
         if (!Objects.equals(this.itemName, bazaarTarget.itemName)) {
            return false;
         } else {
            return !(this.type != bazaarTarget.type) && (Objects.equals(this.amount, bazaarTarget.amount));
         }
      }
   }

   @Override
   public String toString() {
      Integer amount2 = this.amount;
      BazaarOrderSide type2 = this.type;
      String itemName2 = this.itemName;
      return "BazaarTarget(itemName=" + itemName2 + ", type=" + type2 + ", amount=" + amount2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.itemName.hashCode();
      idx = idx * 31 + this.type.hashCode();
      return idx * 31 + (this.amount == null ? 0 : this.amount.hashCode());
   }
}
