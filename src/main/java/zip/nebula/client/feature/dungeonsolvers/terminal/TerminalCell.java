package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.text.StringsKt;
public final class TerminalCell {
   public final String item;
   public final String name;
   public final int count;
   public final boolean completed;
   public final boolean specialGlint;
   public final boolean serverGlint;

   public TerminalCell(String item2, String name2, int count2, boolean completed2, boolean specialGlint2, boolean serverGlint2) {
      this.item = item2;
      this.name = name2;
      this.count = count2;
      this.completed = completed2;
      this.specialGlint = specialGlint2;
      this.serverGlint = serverGlint2;
   }

   public final String getItem() {
      return this.item;
   }

   public final String getName() {
      return this.name;
   }

   public final int getCount() {
      return this.count;
   }

   public final boolean isCompleted() {
      return this.completed;
   }

   public final boolean isSpecialGlint() {
      return this.specialGlint;
   }

   public final boolean isServerGlint() {
      return this.serverGlint;
   }

   public final String getPaneColor() {
      String str = StringsKt.removeSuffix(this.item, "_stained_glass_pane");
      return this.item.endsWith("_stained_glass_pane") ? str : null;
   }

   public final TerminalCell copy(String str, String str2, int idx, boolean flag, boolean flag2, boolean flag3) {
      return new TerminalCell(str, str2, idx, flag, flag2, flag3);
   }

   public static TerminalCell copyWithDefaults(
      TerminalCell terminalCell, String str, String str2, int idx, boolean flag, boolean flag2, boolean flag3, int index, Object obj
   ) {
      if ((index & 1) != 0) {
         str = terminalCell.item;
      }

      if ((index & 2) != 0) {
         str2 = terminalCell.name;
      }

      if ((index & 4) != 0) {
         idx = terminalCell.count;
      }

      if ((index & 8) != 0) {
         flag = terminalCell.completed;
      }

      if ((index & 16) != 0) {
         flag2 = terminalCell.specialGlint;
      }

      if ((index & 32) != 0) {
         flag3 = terminalCell.serverGlint;
      }

      return terminalCell.copy(str, str2, idx, flag, flag2, flag3);
   }

   @Override
   public String toString() {
      boolean serverGlint2 = this.serverGlint;
      boolean specialGlint2 = this.specialGlint;
      boolean completed2 = this.completed;
      int count2 = this.count;
      String name2 = this.name;
      String item2 = this.item;
      return "TerminalCell(item="
         + item2
         + ", name="
         + name2
         + ", count="
         + count2
         + ", completed="
         + completed2
         + ", specialGlint="
         + specialGlint2
         + ", serverGlint="
         + serverGlint2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.item.hashCode();
      idx = idx * 31 + this.name.hashCode();
      idx = idx * 31 + Integer.hashCode(this.count);
      idx = idx * 31 + Boolean.hashCode(this.completed);
      idx = idx * 31 + Boolean.hashCode(this.specialGlint);
      return idx * 31 + Boolean.hashCode(this.serverGlint);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalCell)) {
         return false;
      } else {
         TerminalCell terminalCell = (TerminalCell)other;
         if (!Objects.equals(this.item, terminalCell.item)) {
            return false;
         } else if (!Objects.equals(this.name, terminalCell.name)) {
            return false;
         } else if (this.count != terminalCell.count) {
            return false;
         } else if (this.completed != terminalCell.completed) {
            return false;
         } else {
            return !(this.specialGlint != terminalCell.specialGlint) && (this.serverGlint == terminalCell.serverGlint);
         }
      }
   }
}
