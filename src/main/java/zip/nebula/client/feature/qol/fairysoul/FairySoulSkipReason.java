package zip.nebula.client.feature.qol.fairysoul;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum FairySoulSkipReason {
   AOTV("missing AOTV"),
   ETHERWARP("missing etherwarp"),
   ITEM("missing item"),
   UNREACHABLE("unreachable"),
   UNCONFIRMED("unconfirmed"),
   MANA("out of mana"),
   TOLL("toll unpaid");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private FairySoulSkipReason(String label2) {
      this.label = label2;
   }

   public final String getLabel() {
      return this.label;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
