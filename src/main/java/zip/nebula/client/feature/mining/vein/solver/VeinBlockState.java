package zip.nebula.client.feature.mining.vein.solver;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum VeinBlockState {
   LIVE,
   GONE,
   UNKNOWN;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
