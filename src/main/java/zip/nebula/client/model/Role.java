package zip.nebula.client.model;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum Role {
   User,
   Customer,
   Pro,
   Premium,
   Beta,
   Alpha,
   NoPermDev,
   Admin,
   Dev;

   public static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return $ENTRIES;
   }

}
