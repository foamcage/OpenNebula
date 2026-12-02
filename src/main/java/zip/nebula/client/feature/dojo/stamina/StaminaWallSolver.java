package zip.nebula.client.feature.dojo.stamina;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.feature.dojo.DataHolderFallback;
import zip.nebula.client.feature.dojo.StaminaChallengeFeature;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Hole;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Opening;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Pass;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.TimestampHolder;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Window;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class StaminaWallSolver {
    private StaminaWallSolver() {
    }

    public static Window computeWindow(StaminaChallengeFeature self, DataHolderFallback wall, double playerPos) {
        int dir = self.computeCount(wall);
        int enterCol;
        int leaveCol;
        if (dir > 0) {
            enterCol = Mth.floor(playerPos - 1.0 - 0.3) + 1;
            leaveCol = Mth.ceil(playerPos + 0.3) - 1;
            if (wall.getCountPrimary() > leaveCol) {
                return null;
            }
        } else {
            enterCol = Mth.ceil(playerPos + 0.3) - 1;
            leaveCol = Mth.floor(playerPos - 1.0 - 0.3) + 1;
            if (wall.getCountPrimary() < leaveCol) {
                return null;
            }
        }
        Double score = wall.getScore();
        double ticksPerBlock = score != null ? score : StaminaChallengeFeature.distance;
        int stepsToEnter = Math.max(0, (enterCol - wall.getCountPrimary()) * dir);
        int stepsToLeave = (leaveCol - wall.getCountPrimary()) * dir + 1;
        long enterTick = wall.getTimestamp() + MathKt.roundToLong((double) stepsToEnter * ticksPerBlock);
        long leaveTick = wall.getTimestamp() + MathKt.roundToLong((double) stepsToLeave * ticksPerBlock);
        return new Window(enterTick, leaveTick);
    }

    public static List<IntRange> computeOpenRowRanges(StaminaChallengeFeature self, DataHolderFallback wall, int col) {
        List<IntRange> openRanges = new ArrayList<>();
        int startRow = -1;
        for (int row = 0; row < 11; row++) {
            boolean isOpen = row < 10 && !isWallCellSolid(self, wall, col, row);
            if (isOpen && startRow < 0) {
                startRow = row;
            }
            if (!isOpen && startRow >= 0) {
                openRanges.add(new IntRange(startRow, row == 10 ? 64 : row - 1));
                startRow = -1;
            }
        }
        return openRanges;
    }

    public static boolean isWallCellSolid(StaminaChallengeFeature self, DataHolderFallback wall, int col, int row) {
        Map lookupMap = wall.getLookupMap();
        if (lookupMap != null) {
            boolean[] flags = (boolean[]) lookupMap.get(col);
            return flags != null && Objects.equals(ArraysKt.getOrNull(flags, row), true);
        }
        return self.canHandleDataHolderFallback(wall, col, row);
    }

    public static void cacheWallColumns(StaminaChallengeFeature self, DataHolderFallback wall) {
        IntRange colRange = self.resolveIntRangeForOption(wall.getOption());
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(colRange, 10)), 16);
        Map<Integer, boolean[]> columnMap = new LinkedHashMap<>(capacity);
        Iterator it = colRange.iterator();
        while (it.hasNext()) {
            int col = ((IntIterator) it).nextInt();
            boolean[] rows = new boolean[10];
            for (int row = 0; row < 10; row++) {
                rows[row] = self.canHandleDataHolderFallback(wall, col, row);
            }
            columnMap.put(col, rows);
        }
        wall.setLookupMap(columnMap);
    }

    public static Opening computeOpening(StaminaChallengeFeature self, DataHolderFallback wall, int col) {
        List<IntRange> ranges = computeOpenRowRanges(self, wall, col);
        if (hasStandingClearance(ranges)) {
            return null;
        }
        IntRange jumpable = findJumpableRange(ranges);
        return jumpable != null ? new Opening(jumpable.getFirst(), jumpable.getLast()) : null;
    }

    public static boolean canPassColumn(StaminaChallengeFeature self, DataHolderFallback wall, int col) {
        List<IntRange> ranges = computeOpenRowRanges(self, wall, col);
        return hasStandingClearance(ranges) || findJumpableRange(ranges) != null;
    }

    private static boolean hasStandingClearance(List<IntRange> ranges) {
        for (IntRange range : ranges) {
            if (range.getFirst() == 0 && range.getLast() >= 1) {
                return true;
            }
        }
        return false;
    }

    private static IntRange findJumpableRange(List<IntRange> ranges) {
        Comparable maxHeightObj = CollectionsKt.maxOrNull((Iterable<Comparable>) StaminaChallengeFeature.itemsSecondary);
        double maxJumpHeight = maxHeightObj != null ? (Double) maxHeightObj : 0.0;
        for (IntRange range : ranges) {
            double height = (double) (range.getLast() + 1 - range.getFirst());
            if (range.getFirst() >= 1 && (double) range.getFirst() <= maxJumpHeight && height >= 1.5) {
                return range;
            }
        }
        return null;
    }

    public static List<Hole> extractWallHoles(StaminaChallengeFeature self, LocalPlayer player, DataHolderFallback wall) {
        List<Hole> holes = new ArrayList<>();
        Integer startCol = null;
        Opening currentOpening = null;
        IntRange colRange = self.resolveIntRangeForOption(wall.getOption());
        int lastCol = colRange.getLast();
        for (int col = colRange.getFirst(); col <= lastCol + 1; col++) {
            boolean passable = col <= lastCol
                && self.canHandlePlayerAlt(player, wall.getOption(), col)
                && canPassColumn(self, wall, col);
            Opening colOpening = passable ? computeOpening(self, wall, col) : null;
            if (startCol != null && (!passable || !Objects.equals(colOpening, currentOpening))) {
                holes.add(new Hole(RangesKt.until(startCol, col), currentOpening));
                startCol = null;
            }
            if (passable && startCol == null) {
                startCol = col;
                currentOpening = colOpening;
            }
        }
        return holes;
    }

    public static AABB computeHoleBounds(StaminaChallengeFeature self, DataHolderFallback wall, Hole hole) {
        Opening opening = hole.getOpening();
        IntRange rowRange = opening != null
            ? new IntRange(opening.getBottom(), Math.min(opening.getTop(), opening.getBottom() + 3))
            : new IntRange(0, 1);
        double minY = (double) (StaminaChallengeFeature.count + rowRange.getFirst());
        double maxY = (double) (StaminaChallengeFeature.count + rowRange.getLast() + 1);
        double minCol = (double) hole.getColumns().getFirst();
        double maxCol = (double) hole.getColumns().getLast() + 1.0;
        double wallPos = (double) wall.getCountPrimary();
        if (wall.getOption() == StaminaChallengeFeature.Option.X) {
            return new AABB(wallPos, minY, minCol, wallPos + 1.0, maxY, maxCol);
        }
        return new AABB(minCol, minY, wallPos, maxCol, maxY, wallPos + 1.0);
    }

    public static Pass selectBestPass(
        StaminaChallengeFeature self,
        LocalPlayer player,
        DataHolderFallback wall,
        Window window,
        DataHolderFallback nextWall
    ) {
        double playerAcross = self.resolveDistanceForPlayer(player, wall.getOption());
        double ticksUntilWall = Math.max(0.0, (double) window.getEnter() - (double) StaminaChallengeFeature.timestamp - self.getDistancePrimary());
        List<Hole> holes = extractWallHoles(self, player, wall);
        if (holes.isEmpty()) {
            return null;
        }
        List<Double> nextCenters = collectStandingCenters(self, player, nextWall);
        Comparator comparator = ComparisonsKt.compareBy(new Function1[]{
            hole -> !canReachHoleInTime(self, player, wall, ticksUntilWall, ((Hole) hole).getDistance()),
            hole -> ((Hole) hole).getOpening() != null,
            hole -> -computeOpeningSpan((Hole) hole),
            hole -> -CollectionsKt.count(((Hole) hole).getColumns()),
            hole -> computeHoleTravelScore(nextCenters, playerAcross, ((Hole) hole).getDistance())
        });
        Hole bestHole = (Hole) CollectionsKt.minWithOrThrow(holes, comparator);
        return new Pass(wall, bestHole, window);
    }

    private static List<Double> collectStandingCenters(StaminaChallengeFeature self, LocalPlayer player, DataHolderFallback nextWall) {
        List<Double> nextCenters = new ArrayList<>();
        if (nextWall == null) {
            return nextCenters;
        }
        for (Hole nextHole : extractWallHoles(self, player, nextWall)) {
            if (nextHole.getOpening() != null) {
                nextCenters.add(nextHole.getDistance());
            }
        }
        return nextCenters;
    }

    private static boolean canReachHoleInTime(
        StaminaChallengeFeature self,
        LocalPlayer player,
        DataHolderFallback wall,
        double ticksUntilWall,
        double holeCenter
    ) {
        return self.resolveDistanceForPlayer(player, wall.getOption().getOption(), holeCenter, 0.2) + 6.0 <= ticksUntilWall;
    }

    private static int computeOpeningSpan(Hole hole) {
        Opening opening = hole.getOpening();
        return opening != null ? opening.getTop() - opening.getBottom() : 0;
    }

    public static double computeHoleTravelScore(List<Double> nextCenters, double playerPos, double holeCenter) {
        double distFromPlayer = Math.abs(holeCenter - playerPos);
        Double nearestNext = null;
        for (double nextCenter : nextCenters) {
            double gap = Math.abs(nextCenter - holeCenter);
            nearestNext = nearestNext == null ? gap : Math.min(nearestNext, gap);
        }
        return distFromPlayer + (nearestNext != null ? nearestNext : 0.0) / 2.0;
    }

    public static Pass resolvePassForOption(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Option option) {
        List<Pair<DataHolderFallback, Window>> candidates = collectSortedWallWindows(self, player, option);
        if (candidates.isEmpty()) {
            StaminaChallengeFeature.cacheMap.remove(option);
            return null;
        }
        Pair<DataHolderFallback, Window> chosenPair = pickTargetWallWindow(self, player, option, candidates);
        DataHolderFallback chosenWall = chosenPair.component1();
        Window chosenWindow = chosenPair.component2();
        DataHolderFallback followUpWall = findCloseFollowUpWall(candidates, chosenPair, chosenWindow);
        Pass cachedReusable = tryReuseCachedPass(self, option, chosenWall, chosenWindow);
        Pass resolvedPass = cachedReusable != null
            ? cachedReusable
            : selectBestPass(self, player, chosenWall, chosenWindow, followUpWall);
        if (cachedReusable == null) {
            logNewWallPlanIfChanged(self, player, option, chosenWall, chosenWindow, resolvedPass);
        }
        if (resolvedPass == null) {
            StaminaChallengeFeature.cacheMap.remove(option);
        } else {
            StaminaChallengeFeature.cacheMap.put(option, resolvedPass);
        }
        return resolvedPass;
    }

    private static List<Pair<DataHolderFallback, Window>> collectSortedWallWindows(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option
    ) {
        List<Pair<DataHolderFallback, Window>> pairs = new ArrayList<>();
        for (Object item : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) item;
            if (wall.getOption() != option || self.computeCount(wall) == 0 || wall.isEnabledPrimary()) {
                continue;
            }
            Window window = self.resolveWindowForPlayer(player, wall);
            if (window != null) {
                pairs.add(TuplesKt.to(wall, window));
            }
        }
        pairs.sort((a, b) -> ComparisonsKt.compareValues(a.getSecond().getEnter(), b.getSecond().getEnter()));
        return pairs;
    }

    private static Pair<DataHolderFallback, Window> pickTargetWallWindow(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option,
        List<Pair<DataHolderFallback, Window>> candidates
    ) {
        Pair<DataHolderFallback, Window> firstPair = candidates.get(0);
        Pass cachedPass = (Pass) StaminaChallengeFeature.cacheMap.get(option);
        if (cachedPass == null) {
            return firstPair;
        }
        for (Pair<DataHolderFallback, Window> pair : candidates) {
            if (pair.getFirst() != cachedPass.getWall()) {
                continue;
            }
            boolean oppositeDir = self.computeCount(pair.getFirst()) == -self.computeCount(firstPair.getFirst());
            boolean closeToHole = Math.abs(cachedPass.getDistance() - self.resolveDistanceForPlayer(player, option)) <= 1.2;
            return pair != firstPair && oppositeDir && closeToHole ? pair : firstPair;
        }
        return firstPair;
    }

    private static DataHolderFallback findCloseFollowUpWall(
        List<Pair<DataHolderFallback, Window>> candidates,
        Pair<DataHolderFallback, Window> chosenPair,
        Window chosenWindow
    ) {
        for (Pair<DataHolderFallback, Window> candidate : candidates) {
            if (candidate != chosenPair && candidate.getSecond().getEnter() - chosenWindow.getLeave() <= 40L) {
                return candidate.getFirst();
            }
        }
        return null;
    }

    private static Pass tryReuseCachedPass(
        StaminaChallengeFeature self,
        StaminaChallengeFeature.Option option,
        DataHolderFallback chosenWall,
        Window chosenWindow
    ) {
        Pass cached = (Pass) StaminaChallengeFeature.cacheMap.get(option);
        if (cached == null || cached.getWall() != chosenWall) {
            return null;
        }
        Iterator it = cached.getHole().getColumns().iterator();
        while (it.hasNext()) {
            int col = ((IntIterator) it).nextInt();
            if (!canPassColumn(self, chosenWall, col) || !Objects.equals(computeOpening(self, chosenWall, col), cached.getOpening())) {
                return null;
            }
        }
        return Pass.copyWithDefaults(cached, null, null, chosenWindow, 3, null);
    }

    private static void logNewWallPlanIfChanged(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option,
        DataHolderFallback wall,
        Window window,
        Pass pass
    ) {
        String planDesc = formatPassPlan(self, option, pass);
        String cacheKey = wall.getCount() + " " + planDesc;
        if (Objects.equals(StaminaChallengeFeature.cacheMapPrimary.get(option), cacheKey)) {
            return;
        }
        StaminaChallengeFeature.cacheMapPrimary.put(option, cacheKey);
        long ticksUntilEnter = window.getEnter() - StaminaChallengeFeature.timestamp;
        long durationTicks = window.getLeave() - window.getEnter();
        String displayPlan = planDesc != null ? planDesc : "no way through anywhere";
        String playerCoord = self.resolveLabelForDistance(self.resolveDistanceForPlayer(player, option));
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Wall " + wall.getCount() + " at " + option.getLabel() + " " + wall.getCountPrimary()
                + " covers the player in " + ticksUntilEnter + " ticks for " + durationTicks
                + ": " + displayPlan + ", the player at " + playerCoord
        );
    }

    private static String formatPassPlan(StaminaChallengeFeature self, StaminaChallengeFeature.Option option, Pass pass) {
        if (pass == null) {
            return null;
        }
        Opening opening = pass.getOpening();
        String action = opening == null
            ? "standing"
            : "jumping through rows " + opening.getBottom() + ".." + opening.getTop();
        return action + " at " + option.getLabelPrimary() + " " + self.resolveLabelForDistance(pass.getDistance());
    }

    public static TimestampHolder computeBlockingTimestamp(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option,
        double targetCoord
    ) {
        int moveDir = (int) Math.signum(targetCoord - self.resolveDistanceForPlayerSecondary(player, option));
        TimestampHolder latest = null;
        for (Object item : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) item;
            if (!StaminaChallengeFeature.matchesOption(option, player, targetCoord, wall)) {
                continue;
            }
            TimestampHolder candidate = StaminaChallengeFeature.computeTimestampHolder(moveDir, player, targetCoord, wall);
            if (candidate != null && (latest == null || latest.getTimestamp() < candidate.getTimestamp())) {
                latest = candidate;
            }
        }
        return latest;
    }

    public static boolean blocksPlayerPath(
        StaminaChallengeFeature self,
        LocalPlayer player,
        DataHolderFallback wall,
        double targetCoord
    ) {
        double currentCoord = self.resolveDistanceForPlayerSecondary(player, wall.getOption());
        double wallCoord = (double) wall.getCountPrimary();
        if (wallCoord + 1.0 <= Math.min(currentCoord, targetCoord) - 0.3 || wallCoord >= Math.max(currentCoord, targetCoord) + 0.3) {
            return false;
        }
        double playerAcross = self.resolveDistanceForPlayer(player, wall.getOption());
        int minCol = Mth.floor(playerAcross - 0.3);
        int maxCol = Mth.floor(playerAcross + 0.3 - 1.0E-6);
        for (int col = minCol; col <= maxCol; col++) {
            if (!hasStandingClearance(computeOpenRowRanges(self, wall, col))) {
                return true;
            }
        }
        return false;
    }
}
