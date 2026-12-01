package zip.nebula.client.feature.miningqol.metaldetector;

import java.util.List;
import kotlin.collections.CollectionsKt;

public final class DivanScavengedTools {
   public static final List ITEMS;

   static {
      ScavengedToolSpec[] scavengedToolSpecs = new ScavengedToolSpec[]{
         new ScavengedToolSpec("Lapis Sword", "Scavenged Lapis Sword", "DWARVEN_LAPIS_SWORD"),
         new ScavengedToolSpec("Golden Hammer", "Scavenged Golden Hammer", "DWARVEN_GOLD_HAMMER"),
         new ScavengedToolSpec("Diamond Axe", "Scavenged Diamond Axe", "DWARVEN_DIAMOND_AXE"),
         new ScavengedToolSpec("Emerald Hammer", "Scavenged Emerald Hammer", "DWARVEN_EMERALD_HAMMER")
      };
      ITEMS = CollectionsKt.listOf(scavengedToolSpecs);
   }

   public static final List getITEMS() {
      return ITEMS;
   }
}
