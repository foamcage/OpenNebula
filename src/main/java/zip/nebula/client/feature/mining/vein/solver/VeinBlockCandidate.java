package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import net.minecraft.core.BlockPos;
public final class VeinBlockCandidate {
   public final BlockPos blockPos;
   public final boolean enabled;
   public final boolean enabledPrimary;

   public VeinBlockCandidate(BlockPos blockPos2, boolean enabled2, boolean enabledPrimary2) {
      this.blockPos = blockPos2;
      this.enabled = enabled2;
      this.enabledPrimary = enabledPrimary2;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final boolean isEnabledPrimary() {
      return this.enabledPrimary;
   }
}
