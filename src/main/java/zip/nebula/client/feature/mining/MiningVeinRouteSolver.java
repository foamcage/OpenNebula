package zip.nebula.client.feature.mining;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlinx.coroutines.JobKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.BlockTargetFilter;
import zip.nebula.client.util.world.CachedBlockAccessor;

public final class MiningVeinRouteSolver {
   public static final List items;

   public static final List getItems() {
      return items;
   }

   public static final int computeCount(double doubleVal) {
      return (int)Math.floor(Math.min(doubleVal, 3.0) + 2.62);
   }

   public static final Object solveVeinRouteAsync(
      Vec3 vec, List list, BlockTargetFilter blockTargetFilter, Function2 block, Function2 block2, Function3 content, Continuation continuation
   ) {
      Level level = MinecraftAccessor.getLevel();
      if (level == null || blockTargetFilter == null) {
         return null;
      }
      BrokenBlockTracker brokenBlockTracker = new BrokenBlockTracker();
      HashSet<BlockPos> checkedPositions = new HashSet<>();
      for (Object item : list) {
         JobKt.ensureActive(continuation.getContext());
         double radius = ((Number)item).doubleValue();
         List<BlockPos> candidates = new ArrayList<>();
         int intRadius = (int)radius + 1;
         int cx = (int)vec.x;
         int cy = (int)vec.y;
         int cz = (int)vec.z;
         double radiusSq = radius * radius;
         CachedBlockAccessor accessor = new CachedBlockAccessor(level);
         BlockQueryUtil.forEachBlockInBox(
            accessor,
            cx - intRadius,
            cy - intRadius,
            cz - intRadius,
            cx + intRadius,
            cy + intRadius,
            cz + intRadius,
            entry -> {
               BlockState state = entry.state;
               BlockPos pos = entry.pos;
               double dx = (double)pos.getX() + 0.5 - vec.x;
               double dy = (double)pos.getY() + 0.5 - vec.y;
               double dz = (double)pos.getZ() + 0.5 - vec.z;
               if (dx * dx + dy * dy + dz * dz <= radiusSq
                  && !checkedPositions.contains(pos)
                  && blockTargetFilter.matchesBlockState(state)
                  && blockTargetFilter.getCandidateComparator().isCandidateAllowed(blockTargetFilter, pos, state)
                  && Boolean.TRUE.equals(block.invoke(pos, state))) {
                  candidates.add(entry.toImmutablePos());
               }
            }
         );
         if (!candidates.isEmpty()) {
            List ranked = blockTargetFilter.rankCandidates(candidates, block2);
            for (Object candidateObj : ranked) {
               JobKt.ensureActive(continuation.getContext());
               BlockPos targetPos = (BlockPos)candidateObj;
               checkedPositions.add(targetPos);
               BlockPos standPos = (BlockPos)content.invoke(targetPos, vec, brokenBlockTracker);
               if (standPos != null) {
                  return TuplesKt.to(standPos, targetPos);
               }
            }
         }
      }
      return null;
   }

   static {
      Double[] doubleVals = new Double[]{32.0, 40.0, 48.0, 64.0, 80.0, 96.0, 112.0, 128.0};
      items = CollectionsKt.listOf(doubleVals);
   }

}
