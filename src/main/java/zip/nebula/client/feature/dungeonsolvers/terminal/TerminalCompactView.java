package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class TerminalCompactView {
   public final TerminalLayoutCalculator.Layout layout;
   public final String title;
   public final List cells;
   public final Integer hoveredSlot;
   @JvmField
   public static final int COUNTER = TerminalLayoutCalculator.Layout.COMPOSE_STABILITY;

   public TerminalCompactView(TerminalLayoutCalculator.Layout layout2, String title2, List cells2, Integer hoveredSlot2) {
      this.layout = layout2;
      this.title = title2;
      this.cells = cells2;
      this.hoveredSlot = hoveredSlot2;
   }

   public final TerminalLayoutCalculator.Layout getLayout() {
      return this.layout;
   }

   public final String getTitle() {
      return this.title;
   }

   public final List getCells() {
      return this.cells;
   }

   public final Integer getHoveredSlot() {
      return this.hoveredSlot;
   }

   @Override
   public String toString() {
      Integer hoveredSlot2 = this.hoveredSlot;
      List cells2 = this.cells;
      String title2 = this.title;
      TerminalLayoutCalculator.Layout layout2 = this.layout;
      return "TerminalCompactView(layout=" + layout2 + ", title=" + title2 + ", cells=" + cells2 + ", hoveredSlot=" + hoveredSlot2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.layout.hashCode();
      idx = idx * 31 + this.title.hashCode();
      idx = idx * 31 + this.cells.hashCode();
      return idx * 31 + (this.hoveredSlot == null ? 0 : this.hoveredSlot.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalCompactView)) {
         return false;
      } else {
         TerminalCompactView terminalCompactView = (TerminalCompactView)other;
         if (!Objects.equals(this.layout, terminalCompactView.layout)) {
            return false;
         } else if (!Objects.equals(this.title, terminalCompactView.title)) {
            return false;
         } else {
            return (Objects.equals(this.cells, terminalCompactView.cells)) && (Objects.equals(this.hoveredSlot, terminalCompactView.hoveredSlot));
         }
      }
   }
}
