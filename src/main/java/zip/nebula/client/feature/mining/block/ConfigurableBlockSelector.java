package zip.nebula.client.feature.mining.block;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.world.BlockCandidateStrategy;
import zip.nebula.client.util.world.BlockStateRule;
import zip.nebula.client.util.world.BlockTargetFilter;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public class ConfigurableBlockSelector extends BlockTargetFilter {
   public final Set blockMatchers;
   public final Function2 positionFilter;
   public final Function2 primaryCostFunction;
   public final Function3 transitionCostFunction;
   public final Function2 bonusScoreFunction;

   public ConfigurableBlockSelector(double doubleVal, Set blockMatchers2, Function2 positionFilter2, Function2 primaryCostFunction2, Function3 transitionCostFunction2, Function2 bonusScoreFunction2, BlockCandidateStrategy blockCandidateStrategy) {
      super(doubleVal, blockCandidateStrategy);
      this.blockMatchers = blockMatchers2;
      this.positionFilter = positionFilter2;
      this.primaryCostFunction = primaryCostFunction2;
      this.transitionCostFunction = transitionCostFunction2;
      this.bonusScoreFunction = bonusScoreFunction2;
   }

   public ConfigurableBlockSelector(
      double doubleVal,
      Set set,
      Function2 block,
      Function2 block2,
      Function3 content,
      Function2 block3,
      BlockCandidateStrategy blockCandidateStrategy,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 4) != 0) {
         block = ((kotlin.jvm.functions.Function2) (pos, blockState) -> ConfigurableBlockSelector.defaultPositionFilter((BlockPos) pos, (BlockState) blockState));
      }

      if ((idx & 32) != 0) {
         block3 = ((kotlin.jvm.functions.Function2) (pos, blockState) -> ConfigurableBlockSelector.defaultBonusScore((BlockPos) pos, (BlockState) blockState));
      }

      if ((idx & 64) != 0) {
         blockCandidateStrategy = BlockCandidateStrategy.Neutral.INSTANCE;
      }

      this(doubleVal, set, block, block2, content, block3, blockCandidateStrategy);
   }

   public final Set getBlockRules() {
      return this.blockMatchers;
   }

   @Override
   public boolean matchesBlockState(BlockState blockState) {
      Iterable blockMatchers2 = this.blockMatchers;
      boolean flag;
      if (blockMatchers2 instanceof Collection && ((Collection)blockMatchers2).isEmpty()) {
         flag = false;
      } else {
         Iterator it = blockMatchers2.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockStateRule blockStateRule = (BlockStateRule)obj;
            if (blockStateRule.matchesState(blockState)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   @Override
   public MiningBlock findMatchingRule(BlockState blockState) {
      Iterable blockMatchers2 = this.blockMatchers;
      Iterator it = blockMatchers2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            BlockStateRule blockStateRule = (BlockStateRule)item;
            if (!blockStateRule.matchesState(blockState)) {
               continue;
            }

            obj = item;
            break;
         }

      Object item2 = obj;
      return item2 instanceof MiningBlock ? (MiningBlock)item2 : null;
   }

   @Override
   public boolean passesPredicate(BlockPos pos, BlockState blockState) {
      return (Boolean)this.positionFilter.invoke(pos, blockState);
   }

   @Override
   public double computeSemanticCost(BlockPos pos, BlockState blockState) {
      return ((Number)this.primaryCostFunction.invoke(pos, blockState)).doubleValue();
   }

   @Override
   public double computeTransitionCost(BlockPos pos, BlockPos pos2, BlockState blockState) {
      return ((Number)this.transitionCostFunction.invoke(pos, pos2, blockState)).doubleValue();
   }

   @Override
   public double computeBonusScore(BlockPos pos, BlockState blockState) {
      return ((Number)this.bonusScoreFunction.invoke(pos, blockState)).doubleValue();
   }

   public static final boolean defaultPositionFilter(BlockPos pos, BlockState blockState) {
      return true;
   }

   public static final double defaultBonusScore(BlockPos pos, BlockState blockState) {
      return 0.0;
   }

   public ConfigurableBlockSelector(double doubleVal, java.util.Set set, kotlin.jvm.functions.Function2 block, kotlin.jvm.functions.Function2 block2, kotlin.jvm.functions.Function3 content) {
      this(doubleVal, set, block, block2, content, (kotlin.jvm.functions.Function2) null, (BlockCandidateStrategy) null, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
