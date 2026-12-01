package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Set;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.mining.block.MiningBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public class BlockSetTargetFilter extends BlockTargetFilter {
   public final Set allowedBlocks;
   public final Function2 blockPredicate;
   public final Function2 semanticCostFn;
   public final Function3 transitionCostFn;

   public BlockSetTargetFilter(double doubleVal, Set allowedBlocks2, Function2 blockPredicate2, Function2 semanticCostFn2, Function3 transitionCostFn2, BlockCandidateStrategy blockCandidateStrategy) {
      super(doubleVal, blockCandidateStrategy);
      this.allowedBlocks = allowedBlocks2;
      this.blockPredicate = blockPredicate2;
      this.semanticCostFn = semanticCostFn2;
      this.transitionCostFn = transitionCostFn2;
   }

   public BlockSetTargetFilter(
      double doubleVal, Set set, Function2 block, Function2 block2, Function3 content, BlockCandidateStrategy blockCandidateStrategy, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 4) != 0) {
         block = ((kotlin.jvm.functions.Function2) (pos, blockState) -> BlockSetTargetFilter.defaultAcceptBlock((BlockPos) pos, (BlockState) blockState));
      }

      if ((idx & 32) != 0) {
         blockCandidateStrategy = BlockCandidateStrategy.Neutral.INSTANCE;
      }

      this(doubleVal, set, block, block2, content, blockCandidateStrategy);
   }

   @Override
   public boolean matchesBlockState(BlockState blockState) {
      return this.allowedBlocks.contains(blockState.getBlock());
   }

   @Override
   public MiningBlock findMatchingRule(BlockState blockState) {
      return null;
   }

   @Override
   public boolean passesPredicate(BlockPos pos, BlockState blockState) {
      return (Boolean)this.blockPredicate.invoke(pos, blockState);
   }

   @Override
   public double computeSemanticCost(BlockPos pos, BlockState blockState) {
      return ((Number)this.semanticCostFn.invoke(pos, blockState)).doubleValue();
   }

   @Override
   public double computeTransitionCost(BlockPos pos, BlockPos pos2, BlockState blockState) {
      return ((Number)this.transitionCostFn.invoke(pos, pos2, blockState)).doubleValue();
   }

   public static final boolean defaultAcceptBlock(BlockPos pos, BlockState blockState) {
      return true;
   }
}
