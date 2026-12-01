package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import zip.nebula.client.feature.mining.BlockMiningController;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class BlockTargetCandidate {
   public final BlockPos pos;
   public final BlockState state;
   public final double semanticCost;
   public final double baseCost;
   public final boolean includeSemanticInNeutralCost;
   public final Double policyEfficiency;

   public BlockTargetCandidate(
      BlockPos pos2, BlockState state2, double semanticCost2, double baseCost2, boolean includeSemanticInNeutralCost2, Double policyEfficiency2
   ) {
      this.pos = pos2;
      this.state = state2;
      this.semanticCost = semanticCost2;
      this.baseCost = baseCost2;
      this.includeSemanticInNeutralCost = includeSemanticInNeutralCost2;
      this.policyEfficiency = policyEfficiency2;
   }

   public final BlockPos getPos() {
      return this.pos;
   }

   public final double getSemanticCost() {
      return this.semanticCost;
   }

   public final double getBaseCost() {
      return this.baseCost;
   }

   public final Double getPolicyEfficiency() {
      return this.policyEfficiency;
   }

   public final double getEffectiveCost() {
      return this.includeSemanticInNeutralCost ? this.semanticCost + this.baseCost : this.baseCost;
   }

   @Override
   public String toString() {
      Double policyEfficiency2 = this.policyEfficiency;
      boolean includeSemanticInNeutralCost2 = this.includeSemanticInNeutralCost;
      double baseCost2 = this.baseCost;
      double semanticCost2 = this.semanticCost;
      BlockState state2 = this.state;
      BlockPos pos2 = this.pos;
      return "BlockTargetCandidate(pos="
         + pos2
         + ", state="
         + state2
         + ", semanticCost="
         + semanticCost2
         + ", baseCost="
         + baseCost2
         + ", includeSemanticInNeutralCost="
         + includeSemanticInNeutralCost2
         + ", policyEfficiency="
         + policyEfficiency2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      idx = idx * 31 + this.state.hashCode();
      idx = idx * 31 + Double.hashCode(this.semanticCost);
      idx = idx * 31 + Double.hashCode(this.baseCost);
      idx = idx * 31 + Boolean.hashCode(this.includeSemanticInNeutralCost);
      return idx * 31 + (this.policyEfficiency == null ? 0 : this.policyEfficiency.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BlockTargetCandidate)) {
         return false;
      } else {
         BlockTargetCandidate blockTargetCandidate = (BlockTargetCandidate)other;
         if (!Objects.equals(this.pos, blockTargetCandidate.pos)) {
            return false;
         } else if (!Objects.equals(this.state, blockTargetCandidate.state)) {
            return false;
         } else if (Double.compare(this.semanticCost, blockTargetCandidate.semanticCost) != 0) {
            return false;
         } else if (Double.compare(this.baseCost, blockTargetCandidate.baseCost) != 0) {
            return false;
         } else {
            return !(this.includeSemanticInNeutralCost != blockTargetCandidate.includeSemanticInNeutralCost) && (Intrinsics.areEqual(this.policyEfficiency, blockTargetCandidate.policyEfficiency));
         }
      }
   }
}
