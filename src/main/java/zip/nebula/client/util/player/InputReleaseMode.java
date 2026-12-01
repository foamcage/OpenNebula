package zip.nebula.client.util.player;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum InputReleaseMode {
   SOFT,
   RELEASE_CLICKS,
   FULL;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
