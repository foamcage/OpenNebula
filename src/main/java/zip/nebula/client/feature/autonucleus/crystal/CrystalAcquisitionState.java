package zip.nebula.client.feature.autonucleus.crystal;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum CrystalAcquisitionState {
   NOT_FOUND,
   FOUND,
   PLACED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
