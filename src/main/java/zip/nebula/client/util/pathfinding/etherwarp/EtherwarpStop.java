package zip.nebula.client.util.pathfinding.etherwarp;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.core.BlockPos;
public final class EtherwarpStop {
   public final BlockPos target;
   public final boolean landable;
   public final boolean steady;

   public EtherwarpStop(BlockPos target2, boolean landable2, boolean steady2) {
      this.target = target2;
      this.landable = landable2;
      this.steady = steady2;
   }

   public final BlockPos getTarget() {
      return this.target;
   }

   public final boolean isLandable() {
      return this.landable;
   }

   public final boolean isSteady() {
      return this.steady;
   }

   @Override
   public String toString() {
      boolean steady2 = this.steady;
      boolean landable2 = this.landable;
      BlockPos target2 = this.target;
      return "EtherwarpStop(target=" + target2 + ", landable=" + landable2 + ", steady=" + steady2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.target.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.landable);
      return idx * 31 + Boolean.hashCode(this.steady);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EtherwarpStop)) {
         return false;
      } else {
         EtherwarpStop etherwarpStop = (EtherwarpStop)other;
         if (!Objects.equals(this.target, etherwarpStop.target)) {
            return false;
         } else {
            return !(this.landable != etherwarpStop.landable) && (this.steady == etherwarpStop.steady);
         }
      }
   }
}
