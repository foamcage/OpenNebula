package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.core.BlockPos;
public final class ZoneSpot {
   public final BlockPos pos;
   public final WaypointDiscoverySource source;
   public final boolean isVerified;

   public ZoneSpot(BlockPos pos2, WaypointDiscoverySource source2) {
      this.pos = pos2;
      this.source = source2;
      this.isVerified = this.source != WaypointDiscoverySource.SCANNER;
   }

   public final BlockPos getPos() {
      return this.pos;
   }

   public final WaypointDiscoverySource getSource() {
      return this.source;
   }

   public final boolean isVerified() {
      return this.isVerified;
   }

   @Override
   public String toString() {
      return "Spot(pos=" + this.pos + ", source=" + this.source + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      return idx * 31 + this.source.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ZoneSpot)) {
         return false;
      } else {
         ZoneSpot zoneSpot = (ZoneSpot)other;
         return (Objects.equals(this.pos, zoneSpot.pos)) && (this.source == zoneSpot.source);
      }
   }
}
