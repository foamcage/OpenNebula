package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.util.List;
import java.util.Objects;
public final class TerminalBoard {
   public final String title;
   public final List cells;
   public final FloorSevenTerminalType terminalType;
   public static final int STABILITY = 8;

   public final List getCells() {
      return this.cells;
   }

   public static TerminalBoard copyWithDefaults(TerminalBoard terminalBoard, String str, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = terminalBoard.title;
      }

      if ((idx & 2) != 0) {
         list = terminalBoard.cells;
      }

      return terminalBoard.copy(str, list);
   }

   public TerminalBoard(String title2, List cells2) {
      this.title = title2;
      this.cells = cells2;
      this.terminalType = FloorSevenTerminalType.Companion.computeFloorSevenTerminalType(this.title);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalBoard)) {
         return false;
      } else {
         TerminalBoard terminalBoard = (TerminalBoard)other;
         return (Objects.equals(this.title, terminalBoard.title)) && (Objects.equals(this.cells, terminalBoard.cells));
      }
   }

   @Override
   public String toString() {
      return "TerminalBoard(title=" + this.title + ", cells=" + this.cells + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.title.hashCode();
      return idx * 31 + this.cells.hashCode();
   }

   public final String getTitle() {
      return this.title;
   }

   public final FloorSevenTerminalType getTerminalType() {
      return this.terminalType;
   }

   public final TerminalBoard copy(String str, List list) {
      return new TerminalBoard(str, list);
   }
}
