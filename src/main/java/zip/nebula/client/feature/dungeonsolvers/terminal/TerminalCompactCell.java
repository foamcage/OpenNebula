package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class TerminalCompactCell {
   public final TerminalRect rect;
   public final Integer color;
   public final String label;
   public final boolean showItem;
   @JvmField
   public static final int COUNTER = TerminalRect.STABILITY_FLAGS;

   public TerminalCompactCell(TerminalRect rect2, Integer color2, String label2, boolean showItem2) {
      this.rect = rect2;
      this.color = color2;
      this.label = label2;
      this.showItem = showItem2;
   }

   public final TerminalRect getRect() {
      return this.rect;
   }

   public final Integer getColor() {
      return this.color;
   }

   public final String getLabel() {
      return this.label;
   }

   public final boolean isShowItem() {
      return this.showItem;
   }

   @Override
   public String toString() {
      boolean showItem2 = this.showItem;
      String label2 = this.label;
      Integer color2 = this.color;
      TerminalRect rect2 = this.rect;
      return "TerminalCompactCell(rect=" + rect2 + ", color=" + color2 + ", label=" + label2 + ", showItem=" + showItem2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.rect.hashCode();
      idx = idx * 31 + (this.color == null ? 0 : this.color.hashCode());
      idx = idx * 31 + (this.label == null ? 0 : this.label.hashCode());
      return idx * 31 + Boolean.hashCode(this.showItem);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalCompactCell)) {
         return false;
      } else {
         TerminalCompactCell terminalCompactCell = (TerminalCompactCell)other;
         if (!Objects.equals(this.rect, terminalCompactCell.rect)) {
            return false;
         } else if (!Objects.equals(this.color, terminalCompactCell.color)) {
            return false;
         } else {
            return (Objects.equals(this.label, terminalCompactCell.label)) && (this.showItem == terminalCompactCell.showItem);
         }
      }
   }
}
