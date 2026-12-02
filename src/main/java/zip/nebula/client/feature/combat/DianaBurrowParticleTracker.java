package zip.nebula.client.feature.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class DianaBurrowParticleTracker {
    public static final DianaBurrowParticleTracker INSTANCE = new DianaBurrowParticleTracker();
    public static final Set<Vec3> TRACKED_SET = new LinkedHashSet<>();
    public static BlockPos targetPos;
    public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    public static BlockPos activeTargetPos;
    public static boolean active;

    public final void resetBlockPos(BlockPos pos) {
        if (!Objects.equals(targetPos, pos)) {
            active = false;
        }
        TRACKED_SET.clear();
        targetPos = pos;
        activeTargetPos = null;
        lastTriggeredAt = System.INSTANCE.now();
    }

    public final void resetBurrowParticle() {
        TRACKED_SET.clear();
        targetPos = null;
        activeTargetPos = null;
        active = false;
        lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    }

    public final void updateBurrowParticle() {
        active = true;
    }

    public final BlockPos getBlockPos() {
        if (!active || activeTargetPos == null) {
            return null;
        }
        BlockPos resolved = activeTargetPos;
        activeTargetPos = null;
        active = false;
        return resolved;
    }

    public final boolean hasBurrowParticle() {
        return active && activeTargetPos != null;
    }

    public final void setClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket packet) {
        long sinceReset = KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt);
        if (KotlinStdlib.durationCompare(sinceReset, DurationKt.toDuration(2, DurationUnit.SECONDS)) > 0) {
            return;
        }
        if (!Objects.equals(packet.getParticle().getType(), ParticleTypes.DUST)
            || packet.getCount() != 0
            || packet.getMaxSpeed() != 1.0F) {
            return;
        }
        IntRange distanceRange = resolveColorDistanceRange(packet);
        if (distanceRange == null) {
            return;
        }
        Vec3 particlePos = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        if (particlePos.distanceTo(WorldUtils.centerOf(targetPos)) > 6.0) {
            return;
        }
        TRACKED_SET.add(particlePos);
        List<Vec3> arrowChain = this.collectItems();
        if (arrowChain != null) {
            this.executeBurrowParticleNative(arrowChain, distanceRange);
        }
    }

    private static IntRange resolveColorDistanceRange(ClientboundLevelParticlesPacket packet) {
        if (packet.getXDist() == 0.0F && packet.getYDist() == 128.0F && packet.getZDist() == 0.0F) {
            return new IntRange(0, 117);
        }
        if (packet.getXDist() == 255.0F && packet.getYDist() == 255.0F && packet.getZDist() == 0.0F) {
            return new IntRange(112, 282);
        }
        if (packet.getXDist() == 255.0F && packet.getYDist() == 0.0F && packet.getZDist() == 0.0F) {
            return new IntRange(281, 600);
        }
        return null;
    }

    private void executeBurrowParticleNative(List<Vec3> chain, IntRange distanceRange) {
        Vec3 origin = CollectionsKt.first(chain).add(0.0, -1.5, 0.0);
        Vec3 dir = CollectionsKt.last(chain).subtract(origin.add(0.0, 1.5, 0.0)).normalize();
        if (!Objects.equals(BlockPos.containing(origin), targetPos)) {
            return;
        }
        int minStep = Math.max(4, distanceRange.getFirst() * 4);
        int maxStep = distanceRange.getLast() * 4;
        Sequence<BlockPos> candidates = SequencesKt.filter(
            SequencesKt.distinct(
                SequencesKt.map(
                    CollectionsKt.asSequence(new IntRange(minStep, maxStep)),
                    step -> collectBlockPos(origin, dir, ((Number) step).intValue())
                )
            ),
            DianaBurrowParticleTracker::canBlockPos
        );
        Map<Long, List<Pair<BlockPos, Double>>> buckets = groupByAngleScore(origin, dir, candidates);
        Map.Entry<Long, List<Pair<BlockPos, Double>>> bestBucket = selectLowestScoreBucket(buckets);
        if (bestBucket == null) {
            return;
        }
        Pair<BlockPos, Double> single = CollectionsKt.singleOrNull(bestBucket.getValue());
        if (single == null) {
            return;
        }
        activeTargetPos = single.getFirst();
        NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Found arrow burrow guess at " + activeTargetPos);
        TRACKED_SET.clear();
        lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    }

    private static Map<Long, List<Pair<BlockPos, Double>>> groupByAngleScore(
        Vec3 origin,
        Vec3 dir,
        Sequence<BlockPos> candidates
    ) {
        Map<Long, List<Pair<BlockPos, Double>>> buckets = new LinkedHashMap<>();
        Iterator<BlockPos> it = candidates.iterator();
        while (it.hasNext()) {
            Pair<BlockPos, Double> scored = resolvePairValue(origin, dir, it.next());
            long bucketKey = (long) Math.rint(scored.getSecond() * 100.0);
            buckets.computeIfAbsent(bucketKey, k -> new ArrayList<>()).add(scored);
        }
        return buckets;
    }

    private static Map.Entry<Long, List<Pair<BlockPos, Double>>> selectLowestScoreBucket(
        Map<Long, List<Pair<BlockPos, Double>>> buckets
    ) {
        Map.Entry<Long, List<Pair<BlockPos, Double>>> best = null;
        for (Map.Entry<Long, List<Pair<BlockPos, Double>>> entry : buckets.entrySet()) {
            if (best == null || entry.getKey() < best.getKey()) {
                best = entry;
            }
        }
        return best;
    }

    private List<Vec3> collectItems() {
        for (Vec3 seed : TRACKED_SET) {
            List<Vec3> chain = CollectionsKt.mutableListOf(seed);
            Set<Vec3> visited = SetsKt.mutableSetOf(seed);
            while (chain.size() < 20) {
                Vec3 next = findClosestCollinearNext(visited, chain);
                if (next == null) {
                    break;
                }
                chain.add(next);
                visited.add(next);
            }
            if (chain.size() == 20) {
                return chain;
            }
        }
        return null;
    }

    private static Vec3 findClosestCollinearNext(Set<Vec3> visited, List<Vec3> chain) {
        Vec3 tail = CollectionsKt.last(chain);
        Vec3 best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (Vec3 candidate : TRACKED_SET) {
            if (!computeTrackedSet(visited, chain, candidate) || !isItems(chain, candidate)) {
                continue;
            }
            double distSq = candidate.distanceToSqr(tail);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = candidate;
            }
        }
        return best;
    }

    private static BlockPos collectBlockPos(Vec3 origin, Vec3 dir, int step) {
        return BlockPos.containing(origin.add(dir.scale((double) step / 4.0)));
    }

    private static boolean canBlockPos(BlockPos pos) {
        return !Objects.equals(pos, targetPos)
            && Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.GRASS_BLOCK)
            && WorldUtils.getBlockStateOrCached(pos.above()).isAir()
            && WorldUtils.getBlockStateOrCached(pos.above(2)).isAir();
    }

    private static Pair<BlockPos, Double> resolvePairValue(Vec3 origin, Vec3 dir, BlockPos pos) {
        Vec3 offset = WorldUtils.centerOf(pos).subtract(origin);
        double perpScore = offset.subtract(dir.scale(offset.dot(dir))).length() * 500000.0 / offset.length();
        return TuplesKt.to(pos, perpScore);
    }

    public static final boolean computeTrackedSet(Set set, List list, Vec3 vec) {
        return !set.contains(vec) && vec.distanceTo((Vec3) CollectionsKt.last(list)) <= 0.12;
    }

    public static final boolean isItems(List list, Vec3 vec) {
        if (list.size() == 1) {
            return true;
        }
        Vec3 first = (Vec3) CollectionsKt.first(list);
        Vec3 initialStep = ((Vec3) list.get(1)).subtract(first);
        return initialStep.cross(vec.subtract(first)).lengthSqr() < 1.0E-6;
    }
}
