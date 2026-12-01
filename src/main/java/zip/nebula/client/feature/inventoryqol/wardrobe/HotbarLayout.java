package zip.nebula.client.feature.inventoryqol.wardrobe;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
public final class HotbarLayout {
   public final List tints;
   public final HotbarLayout.Direction offhand;
   public final int offhandTint;
   public final List keys;
   public final float opacity;
   public final boolean blur;

   public HotbarLayout(List tints2, HotbarLayout.Direction offhand2, int offhandTint2, List keys2, float opacity2, boolean blur2) {
      this.tints = tints2;
      this.offhand = offhand2;
      this.offhandTint = offhandTint2;
      this.keys = keys2;
      this.opacity = opacity2;
      this.blur = blur2;
   }

   public final List getTints() {
      return this.tints;
   }

   public final HotbarLayout.Direction getOffhand() {
      return this.offhand;
   }

   public final int getOffhandTint() {
      return this.offhandTint;
   }

   public final List getKeys() {
      return this.keys;
   }

   public final float getOpacity() {
      return this.opacity;
   }

   public final boolean isBlur() {
      return this.blur;
   }

   @Override
   public String toString() {
      boolean blur2 = this.blur;
      float opacity2 = this.opacity;
      List keys2 = this.keys;
      int offhandTint2 = this.offhandTint;
      HotbarLayout.Direction offhand2 = this.offhand;
      List tints2 = this.tints;
      return "HotbarLayout(tints=" + tints2 + ", offhand=" + offhand2 + ", offhandTint=" + offhandTint2 + ", keys=" + keys2 + ", opacity=" + opacity2 + ", blur=" + blur2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.tints.hashCode();
      idx = idx * 31 + (this.offhand == null ? 0 : this.offhand.hashCode());
      idx = idx * 31 + Integer.hashCode(this.offhandTint);
      idx = idx * 31 + this.keys.hashCode();
      idx = idx * 31 + Float.hashCode(this.opacity);
      return idx * 31 + Boolean.hashCode(this.blur);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotbarLayout)) {
         return false;
      } else {
         HotbarLayout hotbarLayout = (HotbarLayout)other;
         if (!Objects.equals(this.tints, hotbarLayout.tints)) {
            return false;
         } else if (this.offhand != hotbarLayout.offhand) {
            return false;
         } else if (this.offhandTint != hotbarLayout.offhandTint) {
            return false;
         } else if (!Objects.equals(this.keys, hotbarLayout.keys)) {
            return false;
         } else {
            return !(Float.compare(this.opacity, hotbarLayout.opacity) != 0) && (this.blur == hotbarLayout.blur);
         }
      }
   }

   public static enum Direction {
      LEFT,
      RIGHT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
