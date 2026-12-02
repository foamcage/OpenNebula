package zip.nebula.client.feature.miningqol.metaldetector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;
import zip.nebula.client.feature.miningqol.core.TriStateAnswer;

public final class MetalDetectorTriangulator {

    public static final MetalDetectorTriangulator INSTANCE = new MetalDetectorTriangulator();

    private static final int MAX_SHELL_CANDIDATES = 250000;
    private static final int MAX_REPORTED_COLUMNS = 64;
    private static final double DISTANCE_QUANTIZATION_EPSILON = 0.052000000000000005;

    public static int resolveMetalDetectorTriangulator(
        MetalDetectorTriangulator triangulator,
        List<?> samples,
        BlockPos pos,
        int maxMismatches,
        int defaultsMask,
        Object defaultMarker
    ) {
        int limit = (defaultsMask & 4) != 0 ? Integer.MAX_VALUE : maxMismatches;
        return triangulator.resolveItems(samples, pos, limit);
    }

    public final int resolveItems(List<?> samples, BlockPos pos, int maxMismatches) {
        int mismatches = 0;
        for (Object rawSample : samples) {
            MetalDetectorSample sample = (MetalDetectorSample) rawSample;
            if (!sample.isConsistentWithCandidate(pos) && ++mismatches >= maxMismatches) {
                break;
            }
        }
        return mismatches;
    }

    @SuppressWarnings("unchecked")
    public final MetalDetectorSolver.TriangulationEstimate resolveComponent(
        List<?> rawSamples,
        SearchBounds searchBounds,
        Collection<?> knownChests,
        Collection<?> observedWorldChests,
        Function1<?, ?> viabilityCallback
    ) {
        if (rawSamples.isEmpty()) {
            return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
        }
        List<MetalDetectorSample> samples = (List<MetalDetectorSample>) rawSamples;
        List<MetalDetectorSample> anchorSamples = selectLowSpreadAnchorSamples(samples);
        if (anchorSamples.isEmpty()) {
            return evaluateKnownChestsFallback(samples, (Collection<BlockPos>) knownChests);
        }
        Set<BlockPos> shellCandidates = collectSphereShellCandidates(anchorSamples, searchBounds);
        if (shellCandidates.size() > MAX_SHELL_CANDIDATES) {
            return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
        }
        Function1<BlockPos, TriStateAnswer> blockClassifier = (Function1<BlockPos, TriStateAnswer>) viabilityCallback;
        Set<BlockPos> feasibleCandidates = filterNonBlockedCandidates(shellCandidates, blockClassifier);
        if (feasibleCandidates.isEmpty()) {
            return null;
        }
        return rankAndClassifyCandidates(
            samples,
            anchorSamples.size(),
            feasibleCandidates,
            (Collection<BlockPos>) knownChests,
            (Collection<BlockPos>) observedWorldChests,
            blockClassifier
        );
    }

    private MetalDetectorSolver.TriangulationEstimate rankAndClassifyCandidates(
        List<MetalDetectorSample> samples,
        int anchorCount,
        Set<BlockPos> feasibleCandidates,
        Collection<BlockPos> knownChests,
        Collection<BlockPos> observedWorldChests,
        Function1<BlockPos, TriStateAnswer> blockClassifier
    ) {
        List<MetalDetectorSample> sortedSamples = new ArrayList<>(samples);
        sortedSamples.sort(Comparator.comparingDouble(MetalDetectorSample::getMaxSpreadFromFirst));
        Map<BlockPos, Integer> mismatchesByPos = scoreCandidateMismatches(sortedSamples, feasibleCandidates);
        int minMismatches = CollectionsKt.minOrThrow(mismatchesByPos.values());
        BlockPos confirmedWorldChest = findConfirmedObservedChest(samples, observedWorldChests, mismatchesByPos);
        if (confirmedWorldChest != null) {
            return new MetalDetectorSolver.TriangulationEstimate(
                MetalDetectorSolver.EstimateConfidence.CONFIRMED,
                confirmedWorldChest,
                CollectionsKt.listOf(confirmedWorldChest),
                1,
                minMismatches
            );
        }
        Map<Long, List<BlockPos>> bestByColumn = new LinkedHashMap<>();
        Map<Long, Integer> minMismatchByColumn = new HashMap<>();
        groupCandidatesByColumn(mismatchesByPos, minMismatches, bestByColumn, minMismatchByColumn);
        List<BlockPos> representatives = selectColumnRepresentatives(bestByColumn.values(), knownChests, blockClassifier);
        if (bestByColumn.size() == 1) {
            MetalDetectorSolver.TriangulationEstimate singleColumn = classifySingleBestColumn(
                bestByColumn,
                minMismatchByColumn,
                representatives,
                minMismatches,
                anchorCount
            );
            if (singleColumn != null) {
                return singleColumn;
            }
        }
        BlockPos uniqueKnownChest = findUniqueConsistentChest(samples, knownChests);
        if (uniqueKnownChest != null) {
            return new MetalDetectorSolver.TriangulationEstimate(
                MetalDetectorSolver.EstimateConfidence.LIKELY,
                uniqueKnownChest,
                representatives,
                bestByColumn.size(),
                minMismatches
            );
        }
        return new MetalDetectorSolver.TriangulationEstimate(
            MetalDetectorSolver.EstimateConfidence.AMBIGUOUS,
            null,
            representatives,
            bestByColumn.size(),
            minMismatches
        );
    }

    private Map<BlockPos, Integer> scoreCandidateMismatches(
        List<MetalDetectorSample> sortedSamples,
        Set<BlockPos> feasibleCandidates
    ) {
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(feasibleCandidates.size()), 16);
        Map<BlockPos, Integer> scores = new LinkedHashMap<>(capacity);
        for (BlockPos candidate : feasibleCandidates) {
            scores.put(candidate, resolveItems(sortedSamples, candidate, 4));
        }
        return scores;
    }

    private BlockPos findConfirmedObservedChest(
        List<MetalDetectorSample> samples,
        Collection<BlockPos> observedWorldChests,
        Map<BlockPos, Integer> mismatchesByPos
    ) {
        for (BlockPos chestPos : observedWorldChests) {
            Integer cachedMismatch = mismatchesByPos.get(chestPos);
            int mismatches = cachedMismatch != null ? cachedMismatch : resolveItems(samples, chestPos, Integer.MAX_VALUE);
            if (mismatches == 0 || (mismatches == 1 && samples.size() >= 4)) {
                return chestPos;
            }
        }
        return null;
    }

    private static void groupCandidatesByColumn(
        Map<BlockPos, Integer> mismatchesByPos,
        int minMismatches,
        Map<Long, List<BlockPos>> bestByColumn,
        Map<Long, Integer> minMismatchByColumn
    ) {
        for (Map.Entry<BlockPos, Integer> entry : mismatchesByPos.entrySet()) {
            BlockPos pos = entry.getKey();
            int mismatches = entry.getValue();
            long columnKey = ((long) pos.getX() << 32) | ((long) pos.getZ() & 0xFFFFFFFFL);
            minMismatchByColumn.merge(columnKey, mismatches, Math::min);
            if (mismatches == minMismatches) {
                bestByColumn.computeIfAbsent(columnKey, ignored -> new ArrayList<>()).add(pos);
            }
        }
    }

    private List<BlockPos> selectColumnRepresentatives(
        Collection<List<BlockPos>> columnGroups,
        Collection<BlockPos> knownChests,
        Function1<BlockPos, TriStateAnswer> blockClassifier
    ) {
        List<BlockPos> chosen = new ArrayList<>(columnGroups.size());
        for (List<BlockPos> columnPositions : columnGroups) {
            chosen.add(pickRepresentativeInColumn(columnPositions, knownChests, blockClassifier));
        }
        return CollectionsKt.take(chosen, MAX_REPORTED_COLUMNS);
    }

    private static MetalDetectorSolver.TriangulationEstimate classifySingleBestColumn(
        Map<Long, List<BlockPos>> bestByColumn,
        Map<Long, Integer> minMismatchByColumn,
        List<BlockPos> representatives,
        int minMismatches,
        int anchorCount
    ) {
        long winnerColumn = bestByColumn.keySet().iterator().next();
        int runnerUpMismatch = Integer.MAX_VALUE;
        for (Map.Entry<Long, Integer> entry : minMismatchByColumn.entrySet()) {
            if (entry.getKey() != winnerColumn) {
                runnerUpMismatch = Math.min(runnerUpMismatch, entry.getValue());
            }
        }
        BlockPos bestTarget = representatives.getFirst();
        if (runnerUpMismatch >= minMismatches + 2 && minMismatches + 1 <= anchorCount - 1) {
            return new MetalDetectorSolver.TriangulationEstimate(
                MetalDetectorSolver.EstimateConfidence.CONFIRMED,
                bestTarget,
                representatives,
                1,
                minMismatches
            );
        }
        if (minMismatches == 0) {
            return new MetalDetectorSolver.TriangulationEstimate(
                MetalDetectorSolver.EstimateConfidence.LIKELY,
                bestTarget,
                representatives,
                1,
                minMismatches
            );
        }
        return null;
    }

    private BlockPos findUniqueConsistentChest(List<MetalDetectorSample> samples, Collection<BlockPos> knownChests) {
        BlockPos uniqueMatch = null;
        for (BlockPos chestPos : knownChests) {
            if (resolveItems(samples, chestPos, 1) == 0) {
                if (uniqueMatch != null) {
                    return null;
                }
                uniqueMatch = chestPos;
            }
        }
        return uniqueMatch;
    }

    private MetalDetectorSolver.TriangulationEstimate evaluateKnownChestsFallback(
        List<MetalDetectorSample> samples,
        Collection<BlockPos> knownChests
    ) {
        List<BlockPos> matching = new ArrayList<>();
        for (BlockPos chestPos : knownChests) {
            if (resolveItems(samples, chestPos, 1) == 0) {
                matching.add(chestPos);
            }
        }
        if (matching.size() == 1) {
            return new MetalDetectorSolver.TriangulationEstimate(
                MetalDetectorSolver.EstimateConfidence.LIKELY,
                matching.getFirst(),
                matching,
                1
            );
        }
        return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
    }

    private static List<MetalDetectorSample> selectLowSpreadAnchorSamples(List<MetalDetectorSample> samples) {
        List<MetalDetectorSample> lowSpread = new ArrayList<>();
        for (MetalDetectorSample sample : samples) {
            if (sample.getMaxSpreadFromFirst() <= 4.0) {
                lowSpread.add(sample);
            }
        }
        lowSpread.sort(
            Comparator.comparingDouble(MetalDetectorSample::getMaxSpreadFromFirst)
                .thenComparing(Comparator.comparingLong(MetalDetectorSample::getTimestampMs).reversed())
        );
        List<MetalDetectorSample> distinctAnchors = new ArrayList<>(3);
        for (MetalDetectorSample candidate : lowSpread) {
            if (distinctAnchors.size() >= 3) {
                break;
            }
            if (!matchesAnyExisting(distinctAnchors, candidate)) {
                distinctAnchors.add(candidate);
            }
        }
        return distinctAnchors;
    }

    private static boolean matchesAnyExisting(List<MetalDetectorSample> existing, MetalDetectorSample candidate) {
        for (MetalDetectorSample sample : existing) {
            if (candidate.matchesSample(sample)) {
                return true;
            }
        }
        return false;
    }

    private Set<BlockPos> collectSphereShellCandidates(List<MetalDetectorSample> anchors, SearchBounds bounds) {
        Set<BlockPos> candidates = new HashSet<>();
        for (MetalDetectorSample sample : anchors) {
            appendShellForSample(sample, bounds, candidates);
        }
        return candidates;
    }

    private void appendShellForSample(MetalDetectorSample sample, SearchBounds bounds, Set<BlockPos> candidates) {
        Vec3 origin = (Vec3) sample.getSamplePositions().get(0);
        double outerRadius = sample.getDistance() + DISTANCE_QUANTIZATION_EPSILON + sample.getMaxSpreadFromFirst();
        double innerRadius = RangesKt.coerceAtLeast(
            sample.getDistance() - DISTANCE_QUANTIZATION_EPSILON - sample.getMaxSpreadFromFirst(),
            0.0
        );
        for (int y = bounds.getCounter(); y <= bounds.getActiveCounter(); y++) {
            double dy = (double) y + 1.0 - origin.y;
            double outerHorizSq = outerRadius * outerRadius - dy * dy;
            if (outerHorizSq < 0.0) {
                continue;
            }
            double outerHoriz = Math.sqrt(outerHorizSq);
            int minX = Math.max(bounds.getCurrentCounter(), (int) Math.ceil(origin.x - outerHoriz));
            int maxX = Math.min(bounds.getPrimaryCounter(), (int) Math.floor(origin.x + outerHoriz));
            for (int x = minX; x <= maxX; x++) {
                double dx = (double) x - origin.x;
                double outerZSq = outerHorizSq - dx * dx;
                if (outerZSq < 0.0) {
                    continue;
                }
                double outerDz = Math.sqrt(outerZSq);
                double innerDz = Math.sqrt(Math.max(0.0, innerRadius * innerRadius - dy * dy - dx * dx));
                appendZIntervalCandidates(sample, x, y, origin.z - outerDz, origin.z - innerDz, bounds, candidates);
                appendZIntervalCandidates(sample, x, y, origin.z + innerDz, origin.z + outerDz, bounds, candidates);
            }
        }
    }

    private void appendZIntervalCandidates(
        MetalDetectorSample sample,
        int x,
        int y,
        double rawMinZ,
        double rawMaxZ,
        SearchBounds bounds,
        Set<BlockPos> candidates
    ) {
        int minZ = Math.max(bounds.getSecondaryCounter(), (int) Math.ceil(rawMinZ));
        int maxZ = Math.min(bounds.getCachedCounter(), (int) Math.floor(rawMaxZ));
        for (int z = minZ; z <= maxZ; z++) {
            BlockPos pos = new BlockPos(x, y, z);
            if (sample.isConsistentWithCandidate(pos)) {
                candidates.add(pos);
            }
        }
    }

    private static Set<BlockPos> filterNonBlockedCandidates(
        Set<BlockPos> shellCandidates,
        Function1<BlockPos, TriStateAnswer> blockClassifier
    ) {
        Set<BlockPos> viable = new HashSet<>();
        for (BlockPos pos : shellCandidates) {
            if (blockClassifier.invoke(pos) != TriStateAnswer.NO) {
                viable.add(pos);
            }
        }
        return viable.isEmpty() ? shellCandidates : viable;
    }

    private BlockPos pickRepresentativeInColumn(
        List<BlockPos> columnPositions,
        Collection<BlockPos> knownChests,
        Function1<BlockPos, TriStateAnswer> blockClassifier
    ) {
        if (columnPositions.isEmpty()) {
            throw new NoSuchElementException("Empty candidate column");
        }
        if (columnPositions.size() == 1) {
            return columnPositions.getFirst();
        }
        for (BlockPos pos : columnPositions) {
            if (knownChests.contains(pos)) {
                return pos;
            }
        }
        List<BlockPos> solidMatches = new ArrayList<>();
        for (BlockPos pos : columnPositions) {
            if (blockClassifier.invoke(pos) == TriStateAnswer.YES) {
                solidMatches.add(pos);
            }
        }
        if (solidMatches.size() == 1) {
            return solidMatches.getFirst();
        }
        BlockPos highest = columnPositions.getFirst();
        for (int idx = 1; idx < columnPositions.size(); idx++) {
            BlockPos candidate = columnPositions.get(idx);
            if (candidate.getY() > highest.getY()) {
                highest = candidate;
            }
        }
        return highest;
    }

    public static final class SearchBounds {

        public static final Companion COMPANION = new Companion(null);

        public static final SearchBounds INSTANCE = new SearchBounds(
            40,
            100,
            -1073741824,
            1073741823,
            -1073741824,
            1073741823
        );

        public final int counter;
        public final int activeCounter;
        public final int currentCounter;
        public final int primaryCounter;
        public final int secondaryCounter;
        public final int cachedCounter;

        public SearchBounds(
            int counter,
            int activeCounter,
            int currentCounter,
            int primaryCounter,
            int secondaryCounter,
            int cachedCounter
        ) {
            this.counter = counter;
            this.activeCounter = activeCounter;
            this.currentCounter = currentCounter;
            this.primaryCounter = primaryCounter;
            this.secondaryCounter = secondaryCounter;
            this.cachedCounter = cachedCounter;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final int getCurrentCounter() {
            return this.currentCounter;
        }

        public final int getPrimaryCounter() {
            return this.primaryCounter;
        }

        public final int getSecondaryCounter() {
            return this.secondaryCounter;
        }

        public final int getCachedCounter() {
            return this.cachedCounter;
        }

        public static final SearchBounds getINSTANCE() {
            return INSTANCE;
        }

        public static final class Companion {

            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final SearchBounds getSearchBounds() {
                return SearchBounds.getINSTANCE();
            }
        }
    }
}
