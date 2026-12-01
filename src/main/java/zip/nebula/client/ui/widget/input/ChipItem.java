package zip.nebula.client.ui.widget.input;

import java.util.Objects;
public final class ChipItem {
   public final String id;
   public final String label;
   public static final int STABILITY_FLAGS = 0;

   public final String getId() {
      return this.id;
   }

   public ChipItem(String id2, String label2) {
      this.id = id2;
      this.label = label2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ChipItem)) {
         return false;
      } else {
         ChipItem chipItem = (ChipItem)other;
         return (Objects.equals(this.id, chipItem.id)) && (Objects.equals(this.label, chipItem.label));
      }
   }

   @Override
   public String toString() {
      return "ChipItem(id=" + this.id + ", label=" + this.label + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      return idx * 31 + this.label.hashCode();
   }

   public final String getLabel() {
      return this.label;
   }
}
