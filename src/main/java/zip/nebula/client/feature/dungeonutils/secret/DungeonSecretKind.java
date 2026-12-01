package zip.nebula.client.feature.dungeonutils.secret;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum DungeonSecretKind {
   CHEST,
   ITEM,
   BAT,
   WITHER_ESSENCE,
   REDSTONE_KEY;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
