package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.util.world.BlockCandidateStrategy;
import zip.nebula.client.util.world.BlockTargetCandidate;
import zip.nebula.client.util.world.BlockTargetFilter;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.VeinTargetSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
public final class VeinBlockCandidateStrategy implements BlockCandidateStrategy {
   public final VeinTargetSelector veinPriorityOrder;

   public VeinBlockCandidateStrategy(VeinTargetSelector veinPriorityOrder2) {
      this.veinPriorityOrder = veinPriorityOrder2;
   }

   private Function1 createRuleLookup(BlockTargetFilter blockTargetFilter) {
      return ((kotlin.jvm.functions.Function1) pos -> VeinBlockCandidateStrategy.lookupRuleAtPos(blockTargetFilter, (BlockPos) pos));
   }

   @Override
   public boolean isCandidateAllowed(BlockTargetFilter blockTargetFilter, BlockPos pos, BlockState blockState) {
      return !(this.veinPriorityOrder.isState() && blockTargetFilter.findMatchingRule(blockState) != null) || (!this.veinPriorityOrder.isBlockPos(pos, this.createRuleLookup(blockTargetFilter)));
   }

   @Override
   public Double computeOverrideCost(BlockTargetFilter blockTargetFilter, BlockPos pos, BlockState blockState) {
      if (!this.veinPriorityOrder.isState()) {
         return null;
      } else {
         MiningBlock miningBlock = blockTargetFilter.findMatchingRule(blockState);
         if (miningBlock == null) {
            return null;
         } else {
            MiningBlock miningBlock2 = miningBlock;
            return this.veinPriorityOrder.resolveBlockPos(pos, miningBlock2, this.createRuleLookup(blockTargetFilter)).getExpectedExtraBlocks();
         }
      }
   }

   @Override
   public int compareCandidates(BlockTargetFilter blockTargetFilter, BlockTargetCandidate blockTargetCandidate, BlockTargetCandidate blockTargetCandidate2) {
      Double policyEfficiency = blockTargetCandidate.getPolicyEfficiency();
      if (policyEfficiency != null) {
         double value = policyEfficiency;
         policyEfficiency = blockTargetCandidate2.getPolicyEfficiency();
         if (policyEfficiency != null) {
            double value2 = policyEfficiency;
            int idx = Double.compare(blockTargetCandidate.getSemanticCost(), blockTargetCandidate2.getSemanticCost());
            if (idx != 0) {
               return idx;
            } else {
               int index = Double.compare(value2, value);
               return index != 0 ? index : Double.compare(blockTargetCandidate.getBaseCost(), blockTargetCandidate2.getBaseCost());
            }
         } else {
            return Double.compare(blockTargetCandidate.getEffectiveCost(), blockTargetCandidate2.getEffectiveCost());
         }
      } else {
         return Double.compare(blockTargetCandidate.getEffectiveCost(), blockTargetCandidate2.getEffectiveCost());
      }
   }

   public static final MiningBlock lookupRuleAtPos(BlockTargetFilter blockTargetFilter, BlockPos pos) {
      return blockTargetFilter.findMatchingRule(WorldUtils.getBlockStateOrCached(pos));
   }
}
