package zip.nebula.client.feature.mining.vein.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class VeinReachEvaluator {

    public static final VeinReachEvaluator INSTANCE = new VeinReachEvaluator();
    public static final long TIMESTAMP = DurationKt.toDuration(20, DurationUnit.SECONDS);
    public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(1, DurationUnit.SECONDS);

    public final long getTIMESTAMP() {
        return TIMESTAMP;
    }

    public final long getTIMESTAMP_PRIMARY() {
        return TIMESTAMP_PRIMARY;
    }

    private ItemsHolder resolveItemsHolderForVec(Vec3 center, double radius, Function2 oreFilter) {
        Map<BlockPos, Double> lookupMap = new HashMap<>();
        List<BlockPos> matchingOres = new ArrayList<>();
        int bound = (int) radius + 1;
        int cx = (int) center.x;
        int cy = (int) center.y;
        int cz = (int) center.z;
        double radiusSq = radius * radius;
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());

        BlockQueryUtil.forEachBlockInBox(
            accessor, cx - bound, cy - bound, cz - bound, cx + bound, cy + bound, cz + bound,
            entry -> {
                BlockPos pos = entry.pos;
                double dx = (double) pos.getX() + 0.5 - center.x;
                double dy = (double) pos.getY() + 0.5 - center.y;
                double dz = (double) pos.getZ() + 0.5 - center.z;
                if (dx * dx + dy * dy + dz * dz <= radiusSq && Boolean.TRUE.equals(oreFilter.invoke(pos, entry.state))) {
                    matchingOres.add(entry.toImmutablePos());
                }
            }
        );

        for (BlockPos orePos : matchingOres) {
            double weight = MiningVeinSiteEvaluator.INSTANCE.getBlockWeight(orePos);
            for (BlockPos candidate : BlockPos.betweenClosed(orePos.offset(-2, -2, -2), orePos.offset(3, 3, 3))) {
                lookupMap.merge(candidate.immutable(), weight, Double::sum);
            }
        }
        return new ItemsHolder(matchingOres, lookupMap);
    }

    private Sequence<BlockPos> resolveSequenceForItemsHolder(ItemsHolder itemsHolder) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return SequencesKt.emptySequence();
        }
        Function1<BlockPos, Boolean> nonFullCheck = pos -> matchesClientLevel(level, pos);
        @SuppressWarnings("unchecked")
        Sequence<Entry<BlockPos, Double>> entries = CollectionsKt.asSequence(itemsHolder.getLookupMap().entrySet());
        Sequence<Entry<BlockPos, Double>> exposed = SequencesKt.filter(
            entries,
            entry -> matchesClientLevel(level, nonFullCheck, entry)
        );
        Comparator<Entry<BlockPos, Double>> byDescendingWeight = (a, b) -> ComparisonsKt.compareValues(
            b.getValue(), a.getValue()
        );
        return SequencesKt.map(
            SequencesKt.sortedWith(exposed, byDescendingWeight),
            VeinReachEvaluator::resolveBlockPosForEntry
        );
    }

    public final VeinBreakBatch resolveContextForVec(Vec3 eyePos, Function2 oreFilter) {
        ItemsHolder itemsHolder = this.resolveItemsHolderForVec(eyePos, 10.0, oreFilter);
        Iterator<BlockPos> it = SequencesKt.take(this.resolveSequenceForItemsHolder(itemsHolder), 40).iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            Rotation rot = Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, pos, 6.0, eyePos,
                false, false, false, false, false, false, false, null, 2040, null
            );
            if (rot != null) {
                return itemsHolder.resolveContextForBlockPos(pos);
            }
        }
        return null;
    }

    public final double resolveDistanceForVec(Vec3 eyePos, Function2 oreFilter) {
        VeinBreakBatch batch = this.resolveContextForVec(eyePos, oreFilter);
        int broken = batch != null ? batch.getBreakCount() : 0;
        return 4.0 * (double) RangesKt.coerceAtLeast(40 - broken, 0);
    }

    public final Pair resolvePairForContext(MiningNavigationGrid grid, double eyeHeight, Function2 oreFilter) {
        Vec3 originFeet = (Vec3) MapsKt.getValue(grid.getStandPositions(), grid.getOriginCellKey());
        ItemsHolder itemsHolder = this.resolveItemsHolderForVec(originFeet.add(0.0, eyeHeight, 0.0), 16.0, oreFilter);
        Sequence<Pair<Vec3, VeinBreakBatch>> candidates = SequencesKt.mapNotNull(
            SequencesKt.take(this.resolveSequenceForItemsHolder(itemsHolder), 12),
            pos -> resolvePairForContext(grid, eyeHeight, originFeet, itemsHolder, pos)
        );

        Iterator<Pair<Vec3, VeinBreakBatch>> it = candidates.iterator();
        Pair<Vec3, VeinBreakBatch> best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        while (it.hasNext()) {
            Pair<Vec3, VeinBreakBatch> current = it.next();
            double score = (double) current.component2().getBreakCount() - 1.5 * current.component1().distanceTo(originFeet);
            if (best == null || Double.compare(bestScore, score) < 0) {
                best = current;
                bestScore = score;
            }
        }
        return best;
    }

    public static final Double resolveScoreForFunction(Function2 block, Object a, Object b) {
        return (Double) block.invoke(a, b);
    }

    public static final boolean matchesClientLevel(ClientLevel level, BlockPos pos) {
        return !Block.isShapeFullBlock(WorldUtils.getBlockStateOrCached(pos).getCollisionShape(level, pos));
    }

    public static final boolean matchesClientLevel(ClientLevel level, Function1 nonFullCheck, Entry entry) {
        BlockPos pos = (BlockPos) entry.getKey();
        if (WorldUtils.getBlockStateOrCached(pos).getCollisionShape(level, pos).isEmpty()) {
            return false;
        }
        for (Object rawDir : EntriesHolder.entries) {
            Direction direction = (Direction) rawDir;
            if (Boolean.TRUE.equals(nonFullCheck.invoke(pos.relative(direction)))) {
                return true;
            }
        }
        return false;
    }

    public static final BlockPos resolveBlockPosForEntry(Entry entry) {
        return (BlockPos) entry.getKey();
    }

    public static final boolean matchesDistance(double eyeHeight, Vec3 targetCenter, Vec3 standFeet) {
        return standFeet.add(0.0, eyeHeight, 0.0).distanceTo(targetCenter) <= 6.0;
    }

    public static final Pair resolvePairForContext(
        MiningNavigationGrid grid,
        double eyeHeight,
        Vec3 originFeet,
        ItemsHolder itemsHolder,
        BlockPos pos
    ) {
        Vec3 targetCenter = WorldUtils.centerOf(pos);
        @SuppressWarnings("unchecked")
        Sequence<Vec3> standSeq = CollectionsKt.asSequence(grid.getStandPositions().values());
        Sequence<Vec3> withinReach = SequencesKt.filter(
            standSeq,
            feet -> matchesDistance(eyeHeight, targetCenter, feet)
        );
        Comparator<Vec3> byDistToOrigin = (a, b) -> ComparisonsKt.compareValues(
            a.distanceTo(originFeet), b.distanceTo(originFeet)
        );
        Iterator<Vec3> it = SequencesKt.take(SequencesKt.sortedWith(withinReach, byDistToOrigin), 30).iterator();
        while (it.hasNext()) {
            Vec3 standFeet = it.next();
            Rotation rot = Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, pos, 6.0, standFeet.add(0.0, eyeHeight, 0.0),
                false, false, false, false, true, false, false, null, 1912, null
            );
            if (rot != null) {
                return TuplesKt.to(standFeet, itemsHolder.resolveContextForBlockPos(pos));
            }
        }
        return null;
    }

    public static final class EntriesHolder {

        public static final EnumEntries entries = EnumEntriesKt.enumEntries(Direction.values());
    }

    public record ItemsHolder(List items, Map lookupMap) {

        public Map getLookupMap() {
            return this.lookupMap;
        }

        public VeinBreakBatch resolveContextForBlockPos(BlockPos anchorPos) {
            List<BlockPos> affected = new ArrayList<>();
            for (Object raw : this.items) {
                BlockPos pos = (BlockPos) raw;
                int dx = pos.getX() - anchorPos.getX();
                int dy = pos.getY() - anchorPos.getY();
                int dz = pos.getZ() - anchorPos.getZ();
                if (dx >= -3 && dx < 3 && dy >= -3 && dy < 3 && dz >= -3 && dz < 3) {
                    affected.add(pos);
                }
            }
            return new VeinBreakBatch(anchorPos, affected);
        }
    }
}
