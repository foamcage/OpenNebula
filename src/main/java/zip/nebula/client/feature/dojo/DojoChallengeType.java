package zip.nebula.client.feature.dojo;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import zip.nebula.client.event.ClientEvent;

public enum DojoChallengeType {
   None,
   Force,
   Stamina,
   Mastery,
   Discipline,
   Swiftness,
   Control,
   Tenacity;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   static {
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


}
