package zip.nebula.client.ui.widget.input;

import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import zip.nebula.client.config.setting.KeybindEntry;

public enum KeybindFilterMode {
   All("All"),
   Bound("Bound"),
   Unbound("Unbound");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getLabel() {
      return this.label;
   }

   private KeybindFilterMode(String label2) {
      this.label = label2;
   }


   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final boolean canHandleContext(KeybindEntry keybindEntry) {
      return switch (this) {
         case All -> true;
         case Bound -> !keybindEntry.getBoundKey().isState();
         case Unbound -> keybindEntry.getBoundKey().isState();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   
}
