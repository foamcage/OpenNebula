package zip.nebula.client.feature.slayer.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum SlayerQuestStage {
   None,
   Started,
   BossSpawning,
   BossSpawned,
   BossSlain;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
