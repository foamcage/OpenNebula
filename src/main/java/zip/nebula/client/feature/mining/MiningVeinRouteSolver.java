package zip.nebula.client.feature.mining;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
    public static final List items = CollectionsKt.listOf(32.0, 40.0, 48.0, 64.0, 80.0, 96.0, 112.0, 128.0);

    public static final List getItems() {
        return items;
    }

    public static final int computeCount(double reach) {
        return (int) Math.floor(Math.min(reach, 3.0) + 2.62);
    }

    public static final Object solveVeinRouteAsync(
        Vec3 eyePos,
        List radii,
        BlockTargetFilter blockTargetFilter,
        Function2 extraPredicate,
        Function2 rankingScorer,
        Function3 standPositionResolver,
        Continuation continuation
    ) {
        Level level = MinecraftAccessor.getLevel();
        if (level == null || blockTargetFilter == null) {
            return null;
        }
        BrokenBlockTracker brokenBlockTracker = new BrokenBlockTracker();
        Set<BlockPos> checkedPositions = new HashSet<>();

        for (Object item : radii) {
            JobKt.ensureActive(continuation.getContext());
            double radius = ((Number) item).doubleValue();
            List<BlockPos> candidates = collectCandidatesWithinRadius(
                level,
                eyePos,
                radius,
                checkedPositions,
                blockTargetFilter,
                extraPredicate
            );
            if (candidates.isEmpty()) {
                continue;
            }
            List<?> ranked = blockTargetFilter.rankCandidates(candidates, rankingScorer);
            for (Object candidateObj : ranked) {
                JobKt.ensureActive(continuation.getContext());
                BlockPos targetPos = (BlockPos) candidateObj;
                checkedPositions.add(targetPos);
                BlockPos standPos = (BlockPos) standPositionResolver.invoke(targetPos, eyePos, brokenBlockTracker);
                if (standPos != null) {
                    return TuplesKt.to(standPos, targetPos);
                }
            }
        }
        return null;
    }

    private static List<BlockPos> collectCandidatesWithinRadius(
        Level level,
        Vec3 eyePos,
        double radius,
        Set<BlockPos> checkedPositions,
        BlockTargetFilter blockTargetFilter,
        Function2 extraPredicate
    ) {
        List<BlockPos> candidates = new ArrayList<>();
        int intRadius = (int) radius + 1;
        int centerX = (int) eyePos.x;
        int centerY = (int) eyePos.y;
        int centerZ = (int) eyePos.z;
        double radiusSq = radius * radius;
        CachedBlockAccessor accessor = new CachedBlockAccessor(level);

        BlockQueryUtil.forEachBlockInBox(
            accessor,
            centerX - intRadius,
            centerY - intRadius,
            centerZ - intRadius,
            centerX + intRadius,
            centerY + intRadius,
            centerZ + intRadius,
            entry -> {
                BlockState state = entry.state;
                BlockPos pos = entry.pos;
                double dx = (double) pos.getX() + 0.5 - eyePos.x;
                double dy = (double) pos.getY() + 0.5 - eyePos.y;
                double dz = (double) pos.getZ() + 0.5 - eyePos.z;
                if (dx * dx + dy * dy + dz * dz <= radiusSq
                    && !checkedPositions.contains(pos)
                    && blockTargetFilter.matchesBlockState(state)
                    && blockTargetFilter.getCandidateComparator().isCandidateAllowed(blockTargetFilter, pos, state)
                    && Boolean.TRUE.equals(extraPredicate.invoke(pos, state))) {
                    candidates.add(entry.toImmutablePos());
                }
            }
        );
        return candidates;
    }
}
