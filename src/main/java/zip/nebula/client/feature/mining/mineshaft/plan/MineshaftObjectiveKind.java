package zip.nebula.client.feature.mining.mineshaft.plan;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftObjectiveKind {
   CORPSE,
   FOSSILS,
   MOBS;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
