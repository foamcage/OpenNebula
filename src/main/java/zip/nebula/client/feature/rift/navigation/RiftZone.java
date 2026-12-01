package zip.nebula.client.feature.rift.navigation;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum RiftZone {
   None(""),
   WizardTower("Wizard Tower"),
   WyldWoods("Wyld Woods"),
   BlackLagoon("Black Lagoon"),
   WestVillage("West Village"),
   Dreadfarm("Dreadfarm"),
   VillagePlaza("Village Plaza"),
   LivingCave("Living Cave"),
   LivingStillness("Living Stillness"),
   Colosseum("Colosseum"),
   StillgoreChateau("Stillgore Ch\u00e2teau"),
   Oubliette("Oubliette"),
   Mountaintop("The Mountaintop"),
   TimeChamber("Time Chamber"),
   Continuum("Continuum"),
   Otherside("Otherside"),
   Mirrorverse("Mirrorverse");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
   public static boolean enabled;


   public static void setEnabled(boolean flag) {
      enabled = flag;
   }

   public final String getLabel() {
      return this.label;
   }

   private RiftZone(String label2) {
      this.label = label2;
   }

   static {
      if (!isEnabled()) {
         setEnabled(true);
      }
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
