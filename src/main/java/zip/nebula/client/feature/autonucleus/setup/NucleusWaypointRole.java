package zip.nebula.client.feature.autonucleus.setup;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum NucleusWaypointRole {
   NPC("NPC"),
   CRYSTAL("Crystal"),
   CENTER("Center"),
   KEEPER_EMERALD("Keeper of Emerald"),
   KEEPER_DIAMOND("Keeper of Diamond"),
   KEEPER_LAPIS("Keeper of Lapis"),
   KEEPER_GOLD("Keeper of Gold");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private NucleusWaypointRole(String label2) {
      this.label = label2;
   }

   public final String getLabel() {
      return this.label;
   }

}
