package zip.nebula.client.skyblock.area;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum SkyblockRealm {
   OVERWORLD,
   RIFT;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
