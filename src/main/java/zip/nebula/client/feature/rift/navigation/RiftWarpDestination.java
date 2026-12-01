package zip.nebula.client.feature.rift.navigation;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import zip.nebula.client.event.ClientEvent;

public enum RiftWarpDestination {
   THE_INTRUDER("The Intruder", RiftZone.WizardTower),
   THE_GILLMAN("The Gill-Man", RiftZone.BlackLagoon),
   THE_BABA_YAGA("The Baba Yaga", RiftZone.Dreadfarm),
   THE_BANKSTER("The Bankster", RiftZone.VillagePlaza),
   THE_GOOEY("The Gooey", RiftZone.Colosseum),
   THE_PRINCE("The Prince", RiftZone.StillgoreChateau),
   THE_SEVENTH_SIN("The 7th Sin", RiftZone.Mountaintop);

   public final String label;
   public final RiftZone riftZone;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getLabel() {
      return this.label;
   }




   private RiftWarpDestination(String label2, RiftZone riftZone2) {
      this.label = label2;
      this.riftZone = riftZone2;
   }

   static {
   }

   public final RiftZone getRiftZone() {
      return this.riftZone;
   }
}
