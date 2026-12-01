package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public abstract class BlockTargetFilter implements BlockTargetSelector {
   public final double maxDistance;
   public final BlockCandidateStrategy candidateStrategy;

   public BlockTargetFilter(double maxDistance2, BlockCandidateStrategy candidateStrategy2) {
      this.maxDistance = maxDistance2;
      this.candidateStrategy = candidateStrategy2;
   }

   public final double getMaxDistance() {
      return this.maxDistance;
   }

   public final BlockCandidateStrategy getCandidateComparator() {
      return this.candidateStrategy;
   }

   @Override
   public BlockPos selectBestTarget() {
      return this.findBestBlockTarget(null);
   }

   @Override
   public BlockPos selectNextTarget(BlockPos pos) {
      return this.findBestBlockTarget(pos);
   }

   private BlockPos findBestBlockTarget(BlockPos pos) {
      BlockTargetCandidate blockTargetCandidate = null;
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      double maxDistance2 = this.maxDistance;
      List list = new ArrayList();
      Vec3 vec = eyePosition;
      int idx = (int)maxDistance2 + 1;
      int x = (int)eyePosition.x;
      int y = (int)eyePosition.y;
      int z = (int)eyePosition.z;
      double value = maxDistance2 * maxDistance2;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          boolean flag;
          label98: {
             BlockState blockState = mutableBlockEntry.state;

             BlockPos pos2 = mutableBlockEntry.pos;
             double value2 = (double)pos2.getX() + 0.5 - vec.x;
             double value3 = (double)pos2.getY() + 0.5 - vec.y;
             double value4 = (double)pos2.getZ() + 0.5 - vec.z;
             if (value2 * value2 + value3 * value3 + value4 * value4 <= value) {
                if (!Objects.equals(pos2, pos) && this.acceptsBlock(pos2, blockState)) {
                   flag = true;
                   break label98;
                }
             }

             flag = false;
          }
          if (flag) {
             list.add(mutableBlockEntry.toImmutablePos());
          }
      });

      Iterable iterable = list;

      for (Object item : iterable) {
         BlockPos pos3 = (BlockPos)item;
         BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos3);
         BlockTargetCandidate blockTargetCandidate2 = candidateWithDefaults(this, pos3, blockStateOrCached, pos, null, false, 24, null);
         if (blockTargetCandidate == null || this.candidateStrategy.compareCandidates(this, blockTargetCandidate2, blockTargetCandidate) < 0) {
            blockTargetCandidate = blockTargetCandidate2;
         }
      }

      return blockTargetCandidate != null ? blockTargetCandidate.getPos() : null;
   }

   public final BlockTargetCandidate evaluateCandidate(
      BlockPos pos, BlockState blockState, BlockPos pos2, Double doubleVal, boolean flag
   ) {
      return new BlockTargetCandidate(
         pos,
         blockState,
         this.computeBonusScore(pos, blockState),
         doubleVal != null ? doubleVal : (pos2 == null ? this.computeSemanticCost(pos, blockState) : this.computeTransitionCost(pos2, pos, blockState)),
         flag,
         this.candidateStrategy.computeOverrideCost(this, pos, blockState)
      );
   }

   public static BlockTargetCandidate candidateWithDefaults(
      BlockTargetFilter blockTargetFilter,
      BlockPos pos,
      BlockState blockState,
      BlockPos pos2,
      Double doubleVal,
      boolean flag,
      int idx,
      Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: candidate");
      } else {
         if ((idx & 4) != 0) {
            pos2 = null;
         }

         if ((idx & 8) != 0) {
            doubleVal = null;
         }

         if ((idx & 16) != 0) {
            flag = true;
         }

         return blockTargetFilter.evaluateCandidate(pos, blockState, pos2, doubleVal, flag);
      }
   }

   public final List rankCandidates(List list, Function2 block) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
         list2.add(candidateWithDefaults(this, pos, blockStateOrCached, null, (Double)block.invoke(pos, blockStateOrCached), false, 4, null));
      }

      final kotlin.jvm.functions.Function2 captured1 = (blockTargetCandidate, blockTargetCandidate2) -> BlockTargetFilter.compareWithStrategy(this, (BlockTargetCandidate) blockTargetCandidate, (BlockTargetCandidate) blockTargetCandidate2);
      iterable = CollectionsKt.sortedWith((List)list2, ((java.util.Comparator) (arg, obj) -> BlockTargetFilter.invokeComparator(captured1, arg, obj)));
      list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         BlockTargetCandidate blockTargetCandidate3 = (BlockTargetCandidate)item2;
         list2.add(blockTargetCandidate3.getPos());
      }

      return (List)list2;
   }

   public final boolean acceptsBlock(BlockPos pos, BlockState blockState) {
      return this.matchesBlock(pos, blockState) && this.candidateStrategy.isCandidateAllowed(this, pos, blockState);
   }

   public final boolean matchesBlock(BlockPos pos, BlockState blockState) {
      return this.matchesBlockState(blockState) && this.passesPredicate(pos, blockState);
   }

   public abstract boolean matchesBlockState(BlockState blockState);

   public abstract MiningBlock findMatchingRule(BlockState blockState);

   public abstract boolean passesPredicate(BlockPos pos, BlockState blockState);

   public abstract double computeSemanticCost(BlockPos pos, BlockState blockState);

   public abstract double computeTransitionCost(BlockPos pos, BlockPos pos2, BlockState blockState);

   public double computeBonusScore(BlockPos pos, BlockState blockState) {
      return 0.0;
   }

   public static final int compareWithStrategy(BlockTargetFilter blockTargetFilter, BlockTargetCandidate blockTargetCandidate, BlockTargetCandidate blockTargetCandidate2) {
      return blockTargetFilter.candidateStrategy.compareCandidates(blockTargetFilter, blockTargetCandidate, blockTargetCandidate2);
   }

   public static final int invokeComparator(Function2 block, Object obj, Object obj2) {
      return ((Number)block.invoke(obj, obj2)).intValue();
   }
}
