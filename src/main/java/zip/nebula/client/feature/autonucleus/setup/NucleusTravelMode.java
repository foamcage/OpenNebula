package zip.nebula.client.feature.autonucleus.setup;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum NucleusTravelMode {
   NUCLEUS,
   DIRECT;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
