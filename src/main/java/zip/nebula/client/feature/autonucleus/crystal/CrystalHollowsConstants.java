package zip.nebula.client.feature.autonucleus.crystal;

import kotlin.text.Regex;
import net.minecraft.core.Vec3i;

public final class CrystalHollowsConstants {
   public static final Regex BAL_NAME_REGEX = new Regex("^\\[Lv\\d+]\\W*Bal\\b");
   public static final Vec3i JUNGLE_TEMPLE_ENTITY_OFFSET = new Vec3i(18, -35, 40);
   public static final Vec3i JUNGLE_TEMPLE_BLOCK_OFFSET = new Vec3i(54, -36, 20);

   public static final Vec3i getJUNGLE_TEMPLE_BLOCK_OFFSET() {
      return JUNGLE_TEMPLE_BLOCK_OFFSET;
   }

   public static final Vec3i getJUNGLE_TEMPLE_ENTITY_OFFSET() {
      return JUNGLE_TEMPLE_ENTITY_OFFSET;
   }

   public static final Regex getBAL_NAME_REGEX() {
      return BAL_NAME_REGEX;
   }
}
