package zip.nebula.client.feature.autonucleus.crystal;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.core.Vec3i;

import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
public enum CrystalPedestalType {
   EMERALD(new Vec3i(-3, 0, 33), NucleusWaypointRole.KEEPER_EMERALD),
   DIAMOND(new Vec3i(33, 0, 3), NucleusWaypointRole.KEEPER_DIAMOND),
   LAPIS(new Vec3i(-33, 0, -3), NucleusWaypointRole.KEEPER_LAPIS),
   GOLD(new Vec3i(3, 0, -33), NucleusWaypointRole.KEEPER_GOLD);

   public final Vec3i offset;
   public final NucleusWaypointRole npc;
   public final String text;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CrystalPedestalType(Vec3i offset2, NucleusWaypointRole npc2) {
      this.offset = offset2;
      this.npc = npc2;
      this.text = this.npc.getLabel();
   }

   public final Vec3i getOffset() {
      return this.offset;
   }

   public final NucleusWaypointRole getNpc() {
      return this.npc;
   }

   public final String getText() {
      return this.text;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
