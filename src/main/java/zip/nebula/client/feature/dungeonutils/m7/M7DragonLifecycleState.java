package zip.nebula.client.feature.dungeonutils.m7;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum M7DragonLifecycleState {
   SPAWNING,
   ALIVE,
   DEAD,
   UNLOADED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
