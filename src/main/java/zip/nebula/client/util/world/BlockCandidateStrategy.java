package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockCandidateStrategy {
   default boolean isCandidateAllowed(BlockTargetFilter blockTargetFilter, BlockPos pos, BlockState blockState) {
      return true;
   }

   default Double computeOverrideCost(BlockTargetFilter blockTargetFilter, BlockPos pos, BlockState blockState) {
      return null;
   }

   int compareCandidates(BlockTargetFilter blockTargetFilter, BlockTargetCandidate blockTargetCandidate, BlockTargetCandidate blockTargetCandidate2);

   public static final class Neutral implements BlockCandidateStrategy {
      public static final BlockCandidateStrategy.Neutral INSTANCE = new BlockCandidateStrategy.Neutral();

      @Override
      public int compareCandidates(BlockTargetFilter blockTargetFilter, BlockTargetCandidate blockTargetCandidate, BlockTargetCandidate blockTargetCandidate2) {
         return Double.compare(blockTargetCandidate.getEffectiveCost(), blockTargetCandidate2.getEffectiveCost());
      }

      @Override
      public String toString() {
         return "Neutral";
      }

      @Override
      public int hashCode() {
         return -728585615;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof BlockCandidateStrategy.Neutral);
      }


   }
}
