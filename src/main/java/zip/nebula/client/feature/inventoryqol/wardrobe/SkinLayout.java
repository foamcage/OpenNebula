package zip.nebula.client.feature.inventoryqol.wardrobe;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class SkinLayout {
   public final int width;
   public final int height;
   public final List cells;
   public final List labels;
   public final boolean inventory;
   public final Lazy lazyValue;
   public static final float RATIO;

   public SkinLayout(int width2, int height2, List cells2, List labels2, boolean inventory2) {
      this.width = width2;
      this.height = height2;
      this.cells = cells2;
      this.labels = labels2;
      this.inventory = inventory2;
      this.lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> SkinLayout.resolveItemsForSkinLayout(this)));
   }

   public final int getWidth() {
      return this.width;
   }

   public final int getHeight() {
      return this.height;
   }

   public final List getCells() {
      return this.cells;
   }

   public final List getLabels() {
      return this.labels;
   }

   public final boolean isInventory() {
      return this.inventory;
   }

   public final List getItems() {
      Lazy lazyValue2 = this.lazyValue;
      return (List)lazyValue2.getValue();
   }

   @Override
   public String toString() {
      boolean inventory2 = this.inventory;
      List labels2 = this.labels;
      List cells2 = this.cells;
      int height2 = this.height;
      int width2 = this.width;
      return "SkinLayout(width=" + width2 + ", height=" + height2 + ", cells=" + cells2 + ", labels=" + labels2 + ", inventory=" + inventory2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.width);
      idx = idx * 31 + Integer.hashCode(this.height);
      idx = idx * 31 + this.cells.hashCode();
      idx = idx * 31 + this.labels.hashCode();
      return idx * 31 + Boolean.hashCode(this.inventory);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SkinLayout)) {
         return false;
      } else {
         SkinLayout skinLayout = (SkinLayout)other;
         if (this.width != skinLayout.width) {
            return false;
         } else if (this.height != skinLayout.height) {
            return false;
         } else if (!Objects.equals(this.cells, skinLayout.cells)) {
            return false;
         } else {
            return (Objects.equals(this.labels, skinLayout.labels)) && (this.inventory == skinLayout.inventory);
         }
      }
   }

   private static final boolean matchesSeenSet(HashSet set, SkinCell skinCell, int idx, int index) {
      return set.contains(TuplesKt.to(skinCell.getXValue() + idx * 18, skinCell.getYValue() + index * 18));
   }

   public static final List resolveItemsForSkinLayout(SkinLayout skinLayout) {
      Iterable cells2 = skinLayout.cells;
      Collection set = new HashSet();

      for (Object item : cells2) {
         SkinCell skinCell = (SkinCell)item;
         set.add(TuplesKt.to(skinCell.getXValue(), skinCell.getYValue()));
      }

      HashSet set2 = (HashSet)set;
      cells2 = skinLayout.cells;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(cells2, 10));

      for (Object item2 : cells2) {
         SkinCell skinCell2 = (SkinCell)item2;
         boolean flag = matchesSeenSet(set2, skinCell2, -1, 0);
         boolean matched = matchesSeenSet(set2, skinCell2, 1, 0);
         boolean matched2 = matchesSeenSet(set2, skinCell2, 0, -1);
         boolean matched3 = matchesSeenSet(set2, skinCell2, 0, 1);
         float amount;
         if (!flag && !matched2) {
            amount = RATIO;
         } else {
            byte sizeDp = 0;
            amount = ComposeUnits.dp((float)sizeDp);
         }

         float amount2;
         if (!matched && !matched2) {
            amount2 = RATIO;
         } else {
            byte sizeDp2 = 0;
            amount2 = ComposeUnits.dp((float)sizeDp2);
         }

         float amount3;
         if (!matched && !matched3) {
            amount3 = RATIO;
         } else {
            byte sizeDp3 = 0;
            amount3 = ComposeUnits.dp((float)sizeDp3);
         }

         float amount4;
         if (!flag && !matched3) {
            amount4 = RATIO;
         } else {
            byte sizeDp4 = 0;
            amount4 = ComposeUnits.dp((float)sizeDp4);
         }

         list.add(ComposeGraphics.roundedCornerShapeCorners(amount, amount2, amount3, amount4));
      }

      return (List)list;
   }

   static {
      byte byteVal = 3;
      RATIO = ComposeUnits.dp((float)byteVal);
   }

}
