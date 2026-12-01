package zip.nebula.client.util.pathfinding.etherwarp;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
public final class EtherwarpPathConfig {
   public final BlockPos startBlock;
   public final double maxRange;
   public final double timeout;
   public final boolean useZpew;

   public final double getTimeout() {
      return this.timeout;
   }

   public EtherwarpPathConfig(BlockPos startBlock2, double maxRange2, double timeout2, boolean useZpew2) {
      this.startBlock = startBlock2;
      this.maxRange = maxRange2;
      this.timeout = timeout2;
      this.useZpew = useZpew2;
   }

   public EtherwarpPathConfig(BlockPos pos, double doubleVal, double doubleVal2, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
         doubleVal = etherwarpRange != null ? etherwarpRange : 61.0;
      }

      if ((idx & 4) != 0) {
         doubleVal2 = 2.0;
      }

      if ((idx & 8) != 0) {
         flag = false;
      }

      this(pos, doubleVal, doubleVal2, flag);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EtherwarpPathConfig)) {
         return false;
      } else {
         EtherwarpPathConfig etherwarpPathConfig = (EtherwarpPathConfig)other;
         if (!Objects.equals(this.startBlock, etherwarpPathConfig.startBlock)) {
            return false;
         } else if (Double.compare(this.maxRange, etherwarpPathConfig.maxRange) != 0) {
            return false;
         } else {
            return !(Double.compare(this.timeout, etherwarpPathConfig.timeout) != 0) && (this.useZpew == etherwarpPathConfig.useZpew);
         }
      }
   }

   @Override
   public String toString() {
      boolean useZpew2 = this.useZpew;
      double timeout2 = this.timeout;
      double maxRange2 = this.maxRange;
      BlockPos startBlock2 = this.startBlock;
      return "EtherwarpPathConfig(startBlock=" + startBlock2 + ", maxRange=" + maxRange2 + ", timeout=" + timeout2 + ", useZpew=" + useZpew2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.startBlock.hashCode();
      idx = idx * 31 + Double.hashCode(this.maxRange);
      idx = idx * 31 + Double.hashCode(this.timeout);
      return idx * 31 + Boolean.hashCode(this.useZpew);
   }

   public EtherwarpPathConfig(BlockPos pos) {
      this(pos, 0.0, 0.0, false, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
