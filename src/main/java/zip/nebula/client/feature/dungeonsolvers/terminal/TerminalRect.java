package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

public final class TerminalRect {
   public final int slot;
   public final int x;
   public final int y;
   public final int size;
   @JvmField
   public static final int STABILITY_FLAGS = 0;

   public TerminalRect(int slot2, int x2, int y2, int size2) {
      this.slot = slot2;
      this.x = x2;
      this.y = y2;
      this.size = size2;
   }

   public final int getSlot() {
      return this.slot;
   }

   public final int getX() {
      return this.x;
   }

   public final int getY() {
      return this.y;
   }

   public final int getSize() {
      return this.size;
   }

   public final boolean isDistance(double doubleVal, double doubleVal2) {
      return doubleVal >= (double)this.x
         && doubleVal < (double)(this.x + this.size)
         && doubleVal2 >= (double)this.y
         && doubleVal2 < (double)(this.y + this.size);
   }

   @Override
   public String toString() {
      int size2 = this.size;
      int y2 = this.y;
      int x2 = this.x;
      int slot2 = this.slot;
      return "TerminalRect(slot=" + slot2 + ", x=" + x2 + ", y=" + y2 + ", size=" + size2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.slot);
      idx = idx * 31 + Integer.hashCode(this.x);
      idx = idx * 31 + Integer.hashCode(this.y);
      return idx * 31 + Integer.hashCode(this.size);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalRect)) {
         return false;
      } else {
         TerminalRect terminalRect = (TerminalRect)other;
         if (this.slot != terminalRect.slot) {
            return false;
         } else if (this.x != terminalRect.x) {
            return false;
         } else {
            return !(this.y != terminalRect.y) && (this.size == terminalRect.size);
         }
      }
   }
}
