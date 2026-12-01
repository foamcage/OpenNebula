package zip.nebula.client.ui.theme;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum SeasonalThemePreset {
   Default,
   Halloween,
   Christmas,
   Custom;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
