package zip.nebula.client.feature.miningqol;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.random.Random;
import zip.nebula.client.feature.miningqol.fossil.FossilShape;
import zip.nebula.client.feature.miningqol.fossil.FossilTile;
import zip.nebula.client.feature.miningqol.fossil.FossilTransform;

final class FossilExcavatorSolver {

    private static final int BOARD_WIDTH = 9;
    private static final int BOARD_HEIGHT = 6;
    private static final int BOARD_SLOT_COUNT = 54;

    private static final Set<FossilTile> SHORT_OPENER_TILES = SetsKt.setOf(
        new FossilTile(4, 2),
        new FossilTile(5, 3),
        new FossilTile(3, 2),
        new FossilTile(7, 2),
        new FossilTile(1, 3),
        new FossilTile(3, 4),
        new FossilTile(5, 1),
        new FossilTile(4, 3)
    );

    private static final Set<FossilTile> FULL_OPENER_TILES = SetsKt.setOf(
        new FossilTile(4, 2),
        new FossilTile(5, 4),
        new FossilTile(3, 3),
        new FossilTile(5, 2),
        new FossilTile(3, 1),
        new FossilTile(7, 3),
        new FossilTile(1, 2),
        new FossilTile(3, 4)
    );

    private FossilExcavatorSolver() {
    }

    static Integer selectNextDigSlot(
        FossilExcavatorFeature feature,
        Set<Integer> fossilSlots,
        Set<Integer> dirtSlots,
        Set<Integer> highlightDirtSlots,
        Set<FossilTile> pendingTiles,
        String progressHint
    ) {
        if (feature.isFocusFossilsEnabled()) {
            return selectFocusFossilSlot(fossilSlots, dirtSlots, highlightDirtSlots, pendingTiles, progressHint);
        }
        return selectAvoidFossilSlot(fossilSlots, dirtSlots, highlightDirtSlots, pendingTiles, progressHint);
    }

    private static Integer selectFocusFossilSlot(
        Set<Integer> fossilSlots,
        Set<Integer> dirtSlots,
        Set<Integer> highlightDirtSlots,
        Set<FossilTile> pendingTiles,
        String progressHint
    ) {
        List<Integer> unclickedHighlights = new ArrayList<>();
        for (int slot : highlightDirtSlots) {
            if (!FossilExcavatorFeature.ENTRIES_BY_KEY.containsKey(slot)) {
                unclickedHighlights.add(slot);
            }
        }
        Integer highlightPick = CollectionsKt.randomOrNull(unclickedHighlights, Random.Default);
        if (highlightPick != null) {
            return highlightPick;
        }
        Integer solvedSlot = solveBestFossilSlot(fossilSlots, dirtSlots, pendingTiles, progressHint);
        if (solvedSlot != null) {
            return solvedSlot;
        }
        if (!FossilExcavatorFeature.active && !FossilExcavatorFeature.currentActive) {
            return null;
        }
        List<Integer> unclickedDirt = new ArrayList<>();
        for (int slot : dirtSlots) {
            if (!FossilExcavatorFeature.ENTRIES_BY_KEY.containsKey(slot)) {
                unclickedDirt.add(slot);
            }
        }
        return CollectionsKt.randomOrNull(unclickedDirt, Random.Default);
    }

    private static Integer solveBestFossilSlot(
        Set<Integer> fossilSlots,
        Set<Integer> dirtSlots,
        Set<FossilTile> pendingTiles,
        String progressHint
    ) {
        Set<FossilTile> uncoveredEmptyTiles = collectUncoveredEmptyTiles(fossilSlots, dirtSlots);
        Set<FossilTile> fossilTiles = toFossilTiles(fossilSlots);
        Set<FossilTile> openerSet = selectOpenerTileSet();
        if (fossilTiles.isEmpty() && openerSet.containsAll(uncoveredEmptyTiles)) {
            if (uncoveredEmptyTiles.size() >= openerSet.size()) {
                FossilExcavatorFeature.active = true;
                return null;
            }
            for (FossilTile opener : openerSet) {
                if (!uncoveredEmptyTiles.contains(opener) && !pendingTiles.contains(opener)) {
                    return opener.getFossilTile();
                }
            }
        }
        FossilExcavatorFeature.ExcavatorBoardState boardState = evaluateBoardState(
            uncoveredEmptyTiles,
            fossilTiles,
            pendingTiles,
            progressHint
        );
        FossilTile highestHitTile = findHighestFrequencyTile(boardState.getEntriesByKey());
        if (highestHitTile != null) {
            return highestHitTile.getFossilTile();
        }
        if (pendingTiles.isEmpty()) {
            if (!fossilSlots.isEmpty()) {
                FossilExcavatorFeature.currentActive = true;
            } else {
                FossilExcavatorFeature.active = true;
            }
        }
        return null;
    }

    private static Integer selectAvoidFossilSlot(
        Set<Integer> fossilSlots,
        Set<Integer> dirtSlots,
        Set<Integer> highlightDirtSlots,
        Set<FossilTile> pendingTiles,
        String progressHint
    ) {
        Set<FossilTile> fossilTiles = toFossilTiles(fossilSlots);
        Set<FossilTile> uncoveredEmptyTiles = collectUncoveredEmptyTiles(fossilSlots, dirtSlots);
        FossilExcavatorFeature.ExcavatorBoardState boardState = evaluateBoardState(
            uncoveredEmptyTiles,
            fossilTiles,
            pendingTiles,
            progressHint
        );
        if (boardState.getCounter() == 0 && fossilTiles.isEmpty()) {
            FossilExcavatorFeature.active = true;
        }
        List<Integer> safeDirtCandidates = new ArrayList<>();
        for (int slot : dirtSlots) {
            FossilTile tile = new FossilTile(slot);
            if (!pendingTiles.contains(tile) && !boardState.getTrackedSet().contains(tile)) {
                safeDirtCandidates.add(slot);
            }
        }
        Integer bestSlot = null;
        int bestPenalty = Integer.MAX_VALUE;
        for (int slot : CollectionsKt.shuffled(safeDirtCandidates)) {
            Integer hits = boardState.getEntriesByKey().get(new FossilTile(slot));
            int hitCount = hits != null ? hits : 0;
            int nonHighlightPenalty = highlightDirtSlots.contains(slot) ? 0 : 1;
            int penalty = hitCount * 2 + nonHighlightPenalty;
            if (penalty < bestPenalty) {
                bestPenalty = penalty;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    static FossilExcavatorFeature.ExcavatorBoardState evaluateBoardState(
        Set<FossilTile> uncoveredEmptyTiles,
        Set<FossilTile> knownFossilTiles,
        Set<FossilTile> pendingTiles,
        String progressHint
    ) {
        int validPlacementCount = 0;
        Map<FossilTile, Integer> tileHitFrequency = new LinkedHashMap<>();
        Set<FossilTile> completionTiles = new LinkedHashSet<>();
        List<FossilPattern> candidatePatterns = progressHint == null
            ? FossilPattern.getEntries()
            : FossilPattern.findByProgressPercent(progressHint);
        for (int offsetX = 0; offsetX < BOARD_WIDTH; offsetX++) {
            for (int offsetY = 0; offsetY < BOARD_HEIGHT; offsetY++) {
                validPlacementCount += accumulatePlacementsAtOffset(
                    offsetX,
                    offsetY,
                    candidatePatterns,
                    uncoveredEmptyTiles,
                    knownFossilTiles,
                    pendingTiles,
                    tileHitFrequency,
                    completionTiles
                );
            }
        }
        return new FossilExcavatorFeature.ExcavatorBoardState(validPlacementCount, tileHitFrequency, completionTiles);
    }

    private static int accumulatePlacementsAtOffset(
        int offsetX,
        int offsetY,
        List<FossilPattern> patterns,
        Set<FossilTile> uncoveredEmptyTiles,
        Set<FossilTile> knownFossilTiles,
        Set<FossilTile> pendingTiles,
        Map<FossilTile, Integer> tileHitFrequency,
        Set<FossilTile> completionTiles
    ) {
        int matchedCount = 0;
        for (FossilPattern pattern : patterns) {
            for (Object rawTransform : pattern.getTransforms()) {
                FossilTransform transform = (FossilTransform) rawTransform;
                FossilShape transformed = (FossilShape) transform.getHandlerCallback().invoke(pattern.getShape());
                FossilShape shifted = transformed.resolveFossilShape(offsetX, offsetY);
                if (!isPlacementConsistent(shifted, uncoveredEmptyTiles, knownFossilTiles)) {
                    continue;
                }
                matchedCount++;
                recordCandidateTiles(shifted, knownFossilTiles, pendingTiles, tileHitFrequency, completionTiles);
            }
        }
        return matchedCount;
    }

    private static void recordCandidateTiles(
        FossilShape shiftedShape,
        Set<FossilTile> knownFossilTiles,
        Set<FossilTile> pendingTiles,
        Map<FossilTile, Integer> tileHitFrequency,
        Set<FossilTile> completionTiles
    ) {
        List<FossilTile> unrevealedShapeTiles = new ArrayList<>();
        for (Object rawTile : shiftedShape.getTiles()) {
            FossilTile tile = (FossilTile) rawTile;
            if (!knownFossilTiles.contains(tile) && !pendingTiles.contains(tile)) {
                unrevealedShapeTiles.add(tile);
            }
        }
        for (FossilTile tile : unrevealedShapeTiles) {
            tileHitFrequency.merge(tile, 1, Integer::sum);
        }
        if (unrevealedShapeTiles.size() == 1) {
            completionTiles.add(unrevealedShapeTiles.getFirst());
        }
    }

    private static boolean isPlacementConsistent(
        FossilShape shape,
        Set<FossilTile> uncoveredEmptyTiles,
        Set<FossilTile> knownFossilTiles
    ) {
        for (Object rawTile : shape.getTiles()) {
            FossilTile tile = (FossilTile) rawTile;
            if (!isInBoundsAndNotEmpty(tile, uncoveredEmptyTiles)) {
                return false;
            }
        }
        return shape.getTiles().containsAll(knownFossilTiles);
    }

    private static boolean isInBoundsAndNotEmpty(FossilTile tile, Set<FossilTile> uncoveredEmptyTiles) {
        return !uncoveredEmptyTiles.contains(tile)
            && tile.getX() >= 0
            && tile.getY() >= 0
            && tile.getX() < BOARD_WIDTH
            && tile.getY() < BOARD_HEIGHT;
    }

    private static FossilTile findHighestFrequencyTile(Map<FossilTile, Integer> frequencies) {
        FossilTile bestTile = null;
        int bestScore = Integer.MIN_VALUE;
        for (Map.Entry<FossilTile, Integer> entry : frequencies.entrySet()) {
            if (entry.getValue() > bestScore) {
                bestScore = entry.getValue();
                bestTile = entry.getKey();
            }
        }
        return bestTile;
    }

    private static Set<FossilTile> collectUncoveredEmptyTiles(Set<Integer> fossilSlots, Set<Integer> dirtSlots) {
        Set<FossilTile> uncovered = new LinkedHashSet<>();
        for (int slot = 0; slot < BOARD_SLOT_COUNT; slot++) {
            if (!fossilSlots.contains(slot) && !dirtSlots.contains(slot)) {
                uncovered.add(new FossilTile(slot));
            }
        }
        return uncovered;
    }

    static Set<FossilTile> toFossilTiles(Set<Integer> slots) {
        Set<FossilTile> tiles = new LinkedHashSet<>(slots.size());
        for (int slot : slots) {
            tiles.add(new FossilTile(slot));
        }
        return tiles;
    }

    private static Set<FossilTile> selectOpenerTileSet() {
        return FossilExcavatorFeature.selectedIndex < 18 ? SHORT_OPENER_TILES : FULL_OPENER_TILES;
    }

    enum FossilPattern {
        TUSK(
            "Tusk",
            8,
            "12.5%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 2), new FossilTile(0, 3), new FossilTile(0, 4), new FossilTile(1, 1),
                new FossilTile(2, 0), new FossilTile(3, 1), new FossilTile(3, 3), new FossilTile(4, 2)
            )),
            FossilTransform.getEntries()
        ),
        WEBBED(
            "Webbed",
            10,
            "10%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 2), new FossilTile(1, 1), new FossilTile(2, 0), new FossilTile(3, 0),
                new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(3, 3), new FossilTile(4, 0),
                new FossilTile(5, 1), new FossilTile(6, 2)
            )),
            CollectionsKt.listOf(FossilTransform.ROTATE_0, FossilTransform.FLIP_ROTATE_0)
        ),
        CLUB(
            "Club",
            11,
            "9.1%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 2), new FossilTile(0, 3), new FossilTile(1, 2), new FossilTile(1, 3),
                new FossilTile(2, 1), new FossilTile(3, 0), new FossilTile(4, 0), new FossilTile(5, 0),
                new FossilTile(6, 0), new FossilTile(6, 2), new FossilTile(7, 1)
            )),
            CollectionsKt.listOf(
                FossilTransform.ROTATE_0,
                FossilTransform.ROTATE_180,
                FossilTransform.FLIP_ROTATE_0,
                FossilTransform.FLIP_ROTATE_180
            )
        ),
        SPINE(
            "Spine",
            12,
            "8.3%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 2), new FossilTile(1, 1), new FossilTile(1, 2), new FossilTile(2, 0),
                new FossilTile(2, 1), new FossilTile(2, 2), new FossilTile(3, 0), new FossilTile(3, 1),
                new FossilTile(3, 2), new FossilTile(4, 1), new FossilTile(4, 2), new FossilTile(5, 2)
            )),
            FossilTransform.Companion.getItems()
        ),
        CLAW(
            "Claw",
            13,
            "7.7%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 3), new FossilTile(1, 2), new FossilTile(1, 4), new FossilTile(2, 1),
                new FossilTile(2, 3), new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(3, 4),
                new FossilTile(4, 0), new FossilTile(4, 1), new FossilTile(4, 2), new FossilTile(4, 3),
                new FossilTile(5, 1)
            )),
            FossilTransform.getEntries()
        ),
        FOOTPRINT(
            "Footprint",
            13,
            "7.7%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 2), new FossilTile(1, 1), new FossilTile(1, 2), new FossilTile(1, 3),
                new FossilTile(2, 1), new FossilTile(2, 2), new FossilTile(2, 3), new FossilTile(3, 0),
                new FossilTile(3, 2), new FossilTile(3, 4), new FossilTile(4, 0), new FossilTile(4, 2),
                new FossilTile(4, 4)
            )),
            FossilTransform.Companion.getItems()
        ),
        HELIX(
            "Helix",
            14,
            "7.1%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 0), new FossilTile(0, 1), new FossilTile(0, 2), new FossilTile(0, 4),
                new FossilTile(1, 0), new FossilTile(1, 2), new FossilTile(1, 4), new FossilTile(2, 0),
                new FossilTile(2, 4), new FossilTile(3, 0), new FossilTile(3, 1), new FossilTile(3, 2),
                new FossilTile(3, 3), new FossilTile(3, 4)
            )),
            FossilTransform.getEntries()
        ),
        UGLY(
            "Ugly",
            16,
            "6.2%",
            new FossilShape(CollectionsKt.listOf(
                new FossilTile(0, 1), new FossilTile(1, 0), new FossilTile(1, 1), new FossilTile(1, 2),
                new FossilTile(2, 0), new FossilTile(2, 1), new FossilTile(2, 2), new FossilTile(2, 3),
                new FossilTile(3, 0), new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(3, 3),
                new FossilTile(4, 0), new FossilTile(4, 1), new FossilTile(4, 2), new FossilTile(5, 1)
            )),
            FossilTransform.Companion.getItems()
        );

        private static final EnumEntries<FossilPattern> ENTRIES = EnumEntriesKt.enumEntries(values());

        private final String label;
        private final int tileCount;
        private final String progressPercent;
        private final FossilShape shape;
        private final List<?> transforms;

        FossilPattern(String label, int tileCount, String progressPercent, FossilShape shape, List<?> transforms) {
            this.label = label;
            this.tileCount = tileCount;
            this.progressPercent = progressPercent;
            this.shape = shape;
            this.transforms = transforms;
        }

        public String getLabel() {
            return this.label;
        }

        public int getTileCount() {
            return this.tileCount;
        }

        public String getProgressPercent() {
            return this.progressPercent;
        }

        public FossilShape getShape() {
            return this.shape;
        }

        public List<?> getTransforms() {
            return this.transforms;
        }

        public static EnumEntries<FossilPattern> getEntries() {
            return ENTRIES;
        }

        public static List<FossilPattern> findByProgressPercent(String progress) {
            List<FossilPattern> matches = new ArrayList<>();
            for (FossilPattern pattern : ENTRIES) {
                if (Objects.equals(pattern.progressPercent, progress)) {
                    matches.add(pattern);
                }
            }
            return matches;
        }
    }
}
