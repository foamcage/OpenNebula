package zip.nebula.client.feature.autonucleus.crystal;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
public enum NucleusCrystalStage {
   KING_YOLKAR("King Yolkar", "Amber", CollectionsKt.listOf(NucleusWaypointRole.NPC)),
   GOBLIN_QUEENS_DEN("Goblin Queen's Den", "Amber", CollectionsKt.listOf(NucleusWaypointRole.CRYSTAL)),
   MINES_OF_DIVAN("Mines of Divan", "Jade", CollectionsKt.listOf(new NucleusWaypointRole[]{NucleusWaypointRole.KEEPER_EMERALD, NucleusWaypointRole.KEEPER_DIAMOND, NucleusWaypointRole.KEEPER_LAPIS, NucleusWaypointRole.KEEPER_GOLD})),
   JUNGLE_TEMPLE("Jungle Temple", "Amethyst", CollectionsKt.listOf(NucleusWaypointRole.NPC)),
   LOST_PRECURSOR_CITY("Lost Precursor City", "Sapphire", CollectionsKt.listOf(NucleusWaypointRole.NPC)),
   KHAZAD_DUM("Khazad-d\u00fbm", "Topaz", CollectionsKt.listOf(NucleusWaypointRole.CRYSTAL));

   public final String label;
   public final String labelPrimary;
   public final List items;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private NucleusCrystalStage(String label2, String labelPrimary2, List items2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.items = items2;
   }

   public final String getLabel() {
      return this.label;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final List getItems() {
      return this.items;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


}
