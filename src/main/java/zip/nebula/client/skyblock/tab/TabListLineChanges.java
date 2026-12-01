package zip.nebula.client.skyblock.tab;

import java.util.List;
import java.util.Objects;
public final class TabListLineChanges {
   public final List changed;
   public final List removed;
   public final boolean orderChanged;

   public final List getRemoved() {
      return this.removed;
   }

   public final boolean isOrderChanged() {
      return this.orderChanged;
   }

   public final List getChanged() {
      return this.changed;
   }

   public TabListLineChanges(List changed2, List removed2, boolean orderChanged2) {
      this.changed = changed2;
      this.removed = removed2;
      this.orderChanged = orderChanged2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TabListLineChanges)) {
         return false;
      } else {
         TabListLineChanges tabListLineChanges = (TabListLineChanges)other;
         if (!Objects.equals(this.changed, tabListLineChanges.changed)) {
            return false;
         } else {
            return (Objects.equals(this.removed, tabListLineChanges.removed)) && (this.orderChanged == tabListLineChanges.orderChanged);
         }
      }
   }

   @Override
   public String toString() {
      boolean orderChanged2 = this.orderChanged;
      List removed2 = this.removed;
      List changed2 = this.changed;
      return "LineChanges(changed=" + changed2 + ", removed=" + removed2 + ", orderChanged=" + orderChanged2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.changed.hashCode();
      idx = idx * 31 + this.removed.hashCode();
      return idx * 31 + Boolean.hashCode(this.orderChanged);
   }
}
