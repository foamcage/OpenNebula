package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;

import net.minecraft.core.BlockPos;
public final class VeinBreakBatch {
   public final BlockPos anchorPos;
   public final List brokenPositions;
   public final int breakCount;

   public VeinBreakBatch(BlockPos anchorPos2, List brokenPositions2) {
      this.anchorPos = anchorPos2;
      this.brokenPositions = brokenPositions2;
      this.breakCount = this.brokenPositions.size();
   }

   public final BlockPos getAnchorPos() {
      return this.anchorPos;
   }

   public final List getBrokenPositions() {
      return this.brokenPositions;
   }

   public final int getBreakCount() {
      return this.breakCount;
   }
}
