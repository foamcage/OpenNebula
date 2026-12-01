package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class TerminalAction {
   public final int slot;
   public final int button;

   public TerminalAction(int slot2, int button2) {
      this.slot = slot2;
      this.button = button2;
   }

   public TerminalAction(int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 2) != 0) {
         index = 0;
      }

      this(idx, index);
   }

   public final int getSlot() {
      return this.slot;
   }

   public final int getButton() {
      return this.button;
   }

   @Override
   public String toString() {
      return "TerminalAction(slot=" + this.slot + ", button=" + this.button + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.slot);
      return idx * 31 + Integer.hashCode(this.button);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalAction)) {
         return false;
      } else {
         TerminalAction terminalAction = (TerminalAction)other;
         return !(this.slot != terminalAction.slot) && (this.button == terminalAction.button);
      }
   }

   public TerminalAction(int idx) {
      this(idx, 0, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
