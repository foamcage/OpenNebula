package zip.nebula.client.feature.dojo.stamina;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.dojo.DataHolderFallback;
import zip.nebula.client.feature.dojo.StaminaChallengeFeature;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolderSecondary;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Hole;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Opening;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Pass;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class StaminaWallTracker {
    private StaminaWallTracker() {
    }

    public static void scanArenaWalls(StaminaChallengeFeature self, LocalPlayer player) {
        BlockPos center = StaminaChallengeFeature.blockPos;
        Map<Integer, Integer> xCounts = new HashMap<>();
        Map<Integer, Integer> zCounts = new HashMap<>();
        for (int x = center.getX() - 15; x <= center.getX() + 15; x++) {
            scanWallRowAtX(self, center.getZ(), x, xCounts, zCounts);
        }
        self.applyOption(StaminaChallengeFeature.Option.X, extractWallPositions(xCounts));
        self.applyOption(StaminaChallengeFeature.Option.Z, extractWallPositions(zCounts));
        for (Object obj : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) obj;
            if (wall.getLookupMap() == null && StaminaChallengeFeature.timestamp - wall.getTimestamp() >= 3L) {
                self.applyDataHolderFallbackPrimary(wall);
            }
        }
        self.applyPlayerPrimary(player);
    }

    private static void scanWallRowAtX(
        StaminaChallengeFeature self,
        int centerZ,
        int x,
        Map<Integer, Integer> xCounts,
        Map<Integer, Integer> zCounts
    ) {
        for (int z = centerZ - 15; z <= centerZ + 15; z++) {
            if (hasWallBlockInColumn(self, x, z)) {
                xCounts.merge(x, 1, Integer::sum);
                zCounts.merge(z, 1, Integer::sum);
            }
        }
    }

    private static boolean hasWallBlockInColumn(StaminaChallengeFeature self, int x, int z) {
        for (int dy = 0; dy < 3; dy++) {
            if (self.canHandleCount(x, StaminaChallengeFeature.count + dy, z)) {
                return true;
            }
        }
        return false;
    }

    private static Set<Integer> extractWallPositions(Map<Integer, Integer> counts) {
        Map<Integer, Integer> filtered = new LinkedHashMap<>();
        for (Entry<Integer, Integer> entry : counts.entrySet()) {
            if (entry.getValue() >= 13) {
                filtered.put(entry.getKey(), entry.getValue());
            }
        }
        return filtered.keySet();
    }

    public static void updateOptionWalls(StaminaChallengeFeature self, StaminaChallengeFeature.Option option, Set detectedSet) {
        Set<Integer> matchedPositions = new HashSet<>();
        List<DataHolderFallback> existingForOption = collectWallsForOption(option);
        for (DataHolderFallback wall : existingForOption) {
            updateTrackedWall(self, option, detectedSet, matchedPositions, wall);
        }
        Set<Integer> trailingPositions = collectRecentTrailingPositions(option);
        Iterator it = SetsKt.minus(SetsKt.minus(detectedSet, matchedPositions), trailingPositions).iterator();
        while (it.hasNext()) {
            int pos = ((Number) it.next()).intValue();
            int wallId = StaminaChallengeFeature.tickCounter++;
            DataHolderFallback created = new DataHolderFallback(wallId, option, pos, StaminaChallengeFeature.timestamp);
            StaminaChallengeFeature.entries.add(created);
            self.applyDataHolderFallbackSecondary(created);
        }
        self.applyOption(option);
    }

    private static void updateTrackedWall(
        StaminaChallengeFeature self,
        StaminaChallengeFeature.Option option,
        Set detectedSet,
        Set<Integer> matchedPositions,
        DataHolderFallback wall
    ) {
        Integer nextPos = self.computeIndex(wall, detectedSet);
        if (nextPos == null) {
            wall.setCountExtra(wall.getCountExtra() + 1);
            if (wall.getCountExtra() > 3) {
                self.applyDataHolderFallback(wall);
            }
            return;
        }
        if (wall.getCountExtra() > 0) {
            NebulaChatLogger.logText(
                "Dojo Stamina",
                "Wall " + wall.getCount() + " back at " + option.getLabel() + " " + nextPos
                    + " on tick " + StaminaChallengeFeature.timestamp + " after " + wall.getCountExtra() + " ticks unseen"
            );
            wall.setCountExtra(0);
        }
        matchedPositions.add(nextPos);
        if (nextPos != wall.getCountPrimary()) {
            self.applyDataHolderFallback(wall, nextPos);
        }
    }

    private static List<DataHolderFallback> collectWallsForOption(StaminaChallengeFeature.Option option) {
        List<DataHolderFallback> result = new ArrayList<>();
        for (Object item : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) item;
            if (wall.getOption() == option) {
                result.add(wall);
            }
        }
        return result;
    }

    private static Set<Integer> collectRecentTrailingPositions(StaminaChallengeFeature.Option option) {
        Set<Integer> trailing = new HashSet<>();
        for (Object item : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) item;
            if (wall.getOption() == option
                && wall.getCountSecondary() != 0
                && StaminaChallengeFeature.timestamp - wall.getTimestamp() <= 5L) {
                trailing.add(wall.getCountPrimary() - wall.getCountSecondary());
            }
        }
        return trailing;
    }

    public static void mergeDuplicateWalls(StaminaChallengeFeature.Option option) {
        Map<Integer, List<DataHolderFallback>> byPosition = new LinkedHashMap<>();
        for (DataHolderFallback wall : collectWallsForOption(option)) {
            byPosition.computeIfAbsent(wall.getCountPrimary(), k -> new ArrayList<>()).add(wall);
        }
        for (List<DataHolderFallback> group : byPosition.values()) {
            if (group.size() >= 2) {
                mergeWallGroup(option, group);
            }
        }
    }

    private static void mergeWallGroup(StaminaChallengeFeature.Option option, List<DataHolderFallback> group) {
        DataHolderFallback primary = findOldestMovingWall(group);
        if (primary == null) {
            return;
        }
        for (DataHolderFallback other : group) {
            if (other != primary && (other.getCountSecondary() == 0 || other.getCountSecondary() == primary.getCountSecondary())) {
                StaminaChallengeFeature.entries.remove(other);
                StaminaChallengeFeature.cacheMap.values().removeIf(pass -> StaminaChallengeFeature.matchesDataHolderFallback(other, (Pass) pass));
                NebulaChatLogger.logText(
                    "Dojo Stamina",
                    "Wall " + other.getCount() + " merged into wall " + primary.getCount()
                        + " at " + option.getLabel() + " " + primary.getCountPrimary()
                        + " on tick " + StaminaChallengeFeature.timestamp
                );
            }
        }
    }

    private static DataHolderFallback findOldestMovingWall(List<DataHolderFallback> group) {
        DataHolderFallback best = null;
        for (DataHolderFallback wall : group) {
            if (wall.getCountSecondary() != 0 && (best == null || wall.getCount() < best.getCount())) {
                best = wall;
            }
        }
        return best;
    }

    public static Integer findNextWallPosition(DataHolderFallback wall, Set detectedSet) {
        Double score = wall.getScore();
        boolean dueToStep = score != null
            && (double) (StaminaChallengeFeature.timestamp - wall.getTimestamp()) >= score * 0.75;
        List<Integer> offsets = buildSearchOffsets(wall.getCountSecondary(), dueToStep);
        for (int offset : offsets) {
            int candidate = wall.getCountPrimary() + offset;
            if (detectedSet.contains(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static List<Integer> buildSearchOffsets(int dir, boolean dueToStep) {
        List<Integer> offsets = new ArrayList<>();
        if (dir == 0) {
            offsets.add(0);
            for (int step = 1; step <= 3; step++) {
                offsets.add(step);
                offsets.add(-step);
            }
            return offsets;
        }
        if (dueToStep) {
            offsets.add(dir);
            offsets.add(0);
            offsets.add(2 * dir);
            offsets.add(3 * dir);
        } else {
            offsets.add(0);
            offsets.add(dir);
            offsets.add(2 * dir);
            offsets.add(3 * dir);
        }
        return offsets;
    }

    public static void recordWallStep(StaminaChallengeFeature self, DataHolderFallback wall, int newPos) {
        int delta = newPos - wall.getCountPrimary();
        if (wall.getCountSecondary() == 0) {
            wall.setCountSecondary(MathKt.getSign(delta));
        }
        wall.setCountPrimary(newPos);
        wall.setTimestamp(StaminaChallengeFeature.timestamp);
        wall.setCountFallback(wall.getCountFallback() + 1);
        wall.getQueue().addLast(TuplesKt.to(StaminaChallengeFeature.timestamp, newPos));
        if (wall.getQueue().size() > 5) {
            wall.getQueue().removeFirst();
        }
        Double score = wall.getScore();
        if (score != null) {
            StaminaChallengeFeature.distance = score;
        }
        String signPrefix = delta > 0 ? "+" : "";
        String speedDesc = score != null ? self.resolveLabelForDistance(score) + " ticks a block" : "not timed yet";
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Wall " + wall.getCount() + " at " + wall.getOption().getLabel() + " " + newPos
                + " (" + signPrefix + delta + ") on tick " + StaminaChallengeFeature.timestamp + ", " + speedDesc
        );
    }

    public static void removeWall(StaminaChallengeFeature self, DataHolderFallback wall) {
        StaminaChallengeFeature.entries.remove(wall);
        StaminaChallengeFeature.cacheMap.values().removeIf(pass -> StaminaChallengeFeature.matchesDataHolderFallbackPrimary(wall, (Pass) pass));
        Double score = wall.getScore();
        String speedDesc = score != null ? self.resolveLabelForDistance(score) + " ticks a block" : "never timed";
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Wall " + wall.getCount() + " gone at " + wall.getOption().getLabel() + " " + wall.getCountPrimary()
                + " after " + wall.getCountFallback() + " steps, " + speedDesc
        );
    }

    public static void logWallSeen(StaminaChallengeFeature self, DataHolderFallback wall) {
        IntRange colRange = self.resolveIntRangeForOption(wall.getOption());
        String grid = KotlinStringUtils.joinToString(
            RangesKt.until(0, 10),
            " ",
            number -> StaminaChallengeFeature.resolveTextForIntRange(colRange, wall, KotlinReflectBridge.unboxInt(number))
        );
        List<String> blockTypes = new ArrayList<>();
        Iterator colIt = colRange.iterator();
        while (colIt.hasNext()) {
            int col = ((IntIterator) colIt).nextInt();
            collectColumnBlockTypes(self, wall, col, blockTypes);
        }
        List<String> distinctBlocks = CollectionsKt.distinct(blockTypes);
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Wall " + wall.getCount() + " seen at " + wall.getOption().getLabel() + " " + wall.getCountPrimary()
                + " on tick " + StaminaChallengeFeature.timestamp + ", " + distinctBlocks + ", "
                + wall.getOption().getLabelPrimary() + " " + colRange.getFirst() + ".." + colRange.getLast() + ": " + grid
        );
    }

    private static void collectColumnBlockTypes(
        StaminaChallengeFeature self,
        DataHolderFallback wall,
        int col,
        List<String> blockTypes
    ) {
        for (int row = 0; row < 10; row++) {
            String blockName = self.computeLabel(wall, col, row);
            if (blockName != null) {
                blockTypes.add(blockName);
            }
        }
    }

    public static void trackPlayerWallOverlap(StaminaChallengeFeature self, LocalPlayer player) {
        double relY = player.getY() - (double) StaminaChallengeFeature.count;
        for (Object obj : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) obj;
            if (!wall.isEnabledPrimary() && self.computeCount(wall) != 0) {
                updateSingleWallOverlap(self, player, wall, relY);
            }
        }
    }

    private static void updateSingleWallOverlap(
        StaminaChallengeFeature self,
        LocalPlayer player,
        DataHolderFallback wall,
        double relY
    ) {
        double playerAlong = self.resolveDistanceForPlayerSecondary(player, wall.getOption());
        boolean overlapping = (double) wall.getCountPrimary() < playerAlong + 0.3
            && (double) (wall.getCountPrimary() + 1) > playerAlong - 0.3;
        if (overlapping) {
            if (!wall.isEnabled()) {
                wall.setEnabled(true);
                int col = Mth.floor(self.resolveDistanceForPlayer(player, wall.getOption()));
                NebulaChatLogger.logText(
                    "Dojo Stamina",
                    "Wall " + wall.getCount() + " covers the player on tick " + StaminaChallengeFeature.timestamp
                        + " at " + self.resolveLabelForDistance(player.getX()) + ","
                        + self.resolveLabelForDistance(relY) + " up,"
                        + self.resolveLabelForDistance(player.getZ()) + ", "
                        + wall.getOption().getLabelPrimary() + " column " + col
                );
            }
            wall.setDistance(Math.min(wall.getDistance(), relY));
            wall.setDistancePrimary(Math.max(wall.getDistancePrimary(), relY));
            if (wall.getLabel() == null) {
                wall.setLabel(self.resolveLabelForPlayerPrimary(player, wall));
            }
            if (wall.getLabelPrimary() == null && Mth.floor(playerAlong) == wall.getCountPrimary()) {
                wall.setLabelPrimary(self.resolveLabelForPlayer(player, wall));
            }
            return;
        }
        if (wall.isEnabled()) {
            wall.setEnabledPrimary(true);
            if (wall.getLabel() == null) {
                StaminaChallengeFeature.tickCounterPrimary++;
            } else {
                StaminaChallengeFeature.tickCounterSecondary++;
            }
            String boxStatus = wall.getLabel() != null ? "touched " + wall.getLabel() : "clear";
            String feetStatus = wall.getLabelPrimary() != null ? "touched " + wall.getLabelPrimary() : "clear";
            NebulaChatLogger.logText(
                "Dojo Stamina",
                "Wall " + wall.getCount() + " went past on tick " + StaminaChallengeFeature.timestamp
                    + " with the feet " + self.resolveLabelForDistance(wall.getDistance())
                    + ".." + self.resolveLabelForDistance(wall.getDistancePrimary())
                    + " up: box " + boxStatus + ", feet blocks " + feetStatus
            );
        }
    }

    public static String describeTouchedFeetRow(StaminaChallengeFeature self, LocalPlayer player, DataHolderFallback wall) {
        int col = Mth.floor(self.resolveDistanceForPlayer(player, wall.getOption()));
        int baseRow = Mth.floor(player.getY() - (double) StaminaChallengeFeature.count);
        int[] candidateRows = new int[]{baseRow, baseRow + 1};
        for (int row : candidateRows) {
            if (row >= 0 && StaminaWallSolver.isWallCellSolid(self, wall, col, row)) {
                return "row " + row + " in " + wall.getOption().getLabelPrimary() + " column " + col;
            }
        }
        return null;
    }

    public static List<Pair<AABB, Boolean>> buildRenderHoleList(StaminaChallengeFeature self, LocalPlayer player) {
        List<Pair<AABB, Boolean>> renderItems = new ArrayList<>();
        for (Object obj : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) obj;
            if (wall.isEnabledPrimary() || self.computeCount(wall) == 0 || self.resolveWindowForPlayer(player, wall) == null) {
                continue;
            }
            appendWallRenderHoles(self, player, wall, renderItems);
        }
        return renderItems;
    }

    private static void appendWallRenderHoles(
        StaminaChallengeFeature self,
        LocalPlayer player,
        DataHolderFallback wall,
        List<Pair<AABB, Boolean>> renderItems
    ) {
        for (Hole hole : StaminaWallSolver.extractWallHoles(self, player, wall)) {
            AABB bounds = self.computeBounds(wall, hole);
            renderItems.add(TuplesKt.to(bounds, isChosenHole(wall, hole)));
        }
    }

    private static boolean isChosenHole(DataHolderFallback wall, Hole hole) {
        for (Object val : StaminaChallengeFeature.cacheMap.values()) {
            Pass pass = (Pass) val;
            if (pass.getWall() == wall && Objects.equals(pass.getHole(), hole)) {
                return true;
            }
        }
        return false;
    }

    public static void renderPlan(StaminaChallengeFeature self, Render3DEvent event) {
        if (!StaminaChallengeFeature.enabled || !self.getShowPlan() || StaminaChallengeFeature.blockPos == null) {
            return;
        }
        for (Object obj : StaminaChallengeFeature.itemsPrimary) {
            Pair pair = (Pair) obj;
            AABB bounds = (AABB) pair.component1();
            boolean chosen = (Boolean) pair.component2();
            if (chosen) {
                WorldRender3D.INSTANCE.handleRenderDEvent(
                    event, bounds.inflate(0.02), StaminaChallengeFeature.TINT_COLOR, StaminaChallengeFeature.TINT_COLOR_PRIMARY, 2.0, false, false
                );
            } else {
                WorldRender3D.INSTANCE.handleRenderDEvent(
                    event, bounds.inflate(0.02), StaminaChallengeFeature.TINT_COLOR_SECONDARY, StaminaChallengeFeature.TINT_COLOR_FALLBACK, 1.0, false, false
                );
            }
        }
        DataHolderSecondary plan = StaminaChallengeFeature.dataHolderSecondary;
        if (plan == null) {
            return;
        }
        renderPlanMarker(self, event, plan);
    }

    private static void renderPlanMarker(StaminaChallengeFeature self, Render3DEvent event, DataHolderSecondary plan) {
        Pair pair = plan.getPair();
        double waitX = ((Number) pair.component1()).doubleValue();
        double waitZ = ((Number) pair.component2()).doubleValue();
        double floorY = (double) StaminaChallengeFeature.count;
        AABB markerBounds = new AABB(waitX - 0.3, floorY, waitZ - 0.3, waitX + 0.3, floorY + 0.05, waitZ + 0.3);
        WorldRender3D.INSTANCE.handleRenderDEvent(
            event, markerBounds, StaminaChallengeFeature.TINT_COLOR_EXTRA, StaminaChallengeFeature.TINT_COLOR_AUX, 2.0, false, false
        );
        Pass activePass = plan.getPass();
        if (activePass != null) {
            Vec3 center = self.computeBounds(activePass.getWall(), activePass.getHole()).getCenter();
            WorldRender3D.INSTANCE.handleRenderDEventExtra(
                event, new Vec3(waitX, floorY + 1.0, waitZ), center, StaminaChallengeFeature.TINT_COLOR_AUX, 2.0, false
            );
        }
        Pass labelPass = plan.getPassPrimary();
        if (labelPass != null) {
            Opening opening = labelPass.getOpening();
            String action = opening != null ? "jump rows " + opening.getBottom() + "-" + opening.getTop() : "stand";
            Vec3 labelPos = new Vec3(waitX, floorY + 2.3, waitZ);
            long ticksLeft = labelPass.getWindow().getEnter() - StaminaChallengeFeature.timestamp;
            Component label = Component.literal("Wall " + labelPass.getWall().getCount() + ": " + action + " in " + ticksLeft + "t");
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, event, labelPos, label, StaminaChallengeFeature.TINT_COLOR_AUX, false, 0.0, false, 0.0F, null, 240, null
            );
        }
    }

    public static void resetSession(StaminaChallengeFeature self, String reason) {
        String durationSec = self.resolveLabelForDistance((double) StaminaChallengeFeature.timestamp / 20.0);
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Stamina over after " + durationSec + " s, " + reason + ": "
                + StaminaChallengeFeature.tickCounterPrimary + " walls passed clear, "
                + StaminaChallengeFeature.tickCounterSecondary + " touched"
        );
        if (!StaminaChallengeFeature.queue.isEmpty()) {
            NebulaChatLogger.logText("Dojo Stamina", "Last moves: " + KotlinStringUtils.joinToString(StaminaChallengeFeature.queue, " | "));
        }
        StaminaChallengeFeature.queue.clear();
        self.updateState();
        StaminaChallengeFeature.enabled = false;
        StaminaChallengeFeature.blockPos = null;
        StaminaChallengeFeature.seenSet.clear();
        StaminaChallengeFeature.entries.clear();
        StaminaChallengeFeature.cacheMap.clear();
        StaminaChallengeFeature.cacheMapPrimary.clear();
        StaminaChallengeFeature.cacheMapSecondary.clear();
        StaminaChallengeFeature.dataHolderSecondary = null;
        StaminaChallengeFeature.itemsPrimary = CollectionsKt.emptyList();
        StaminaChallengeFeature.tickCounter = 1;
        StaminaChallengeFeature.distance = 10.0;
        StaminaChallengeFeature.factor = null;
        StaminaChallengeFeature.rotation = null;
        StaminaChallengeFeature.timestampPrimary = Long.MIN_VALUE;
        StaminaChallengeFeature.itemsSecondary = CollectionsKt.emptyList();
        StaminaChallengeFeature.distancePrimary = 0.0;
        StaminaChallengeFeature.dataHolderPrimary = null;
        StaminaChallengeFeature.enabledExtra = false;
        StaminaChallengeFeature.launch = null;
        StaminaChallengeFeature.countSecondary = 0;
        StaminaChallengeFeature.countFallback = -1;
        StaminaChallengeFeature.countExtra = -1;
        StaminaChallengeFeature.tickCounterPrimary = 0;
        StaminaChallengeFeature.tickCounterSecondary = 0;
        StaminaChallengeFeature.enabledSecondary = false;
    }
}
