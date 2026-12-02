package zip.nebula.client.feature.autonucleus.temple;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

/**
 * Etherwarp line-of-sight setup and path action scanner extracted from {@link DiggingState}.
 */
final class DiggingEtherwarpScanner {
    private DiggingEtherwarpScanner() {
    }

    static void initializeEtherwarpView(DiggingState state) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        BlockPos targetAbove = (BlockPos) state.callback.invoke();
        BlockPos targetBlock = targetAbove != null ? targetAbove.below() : null;
        Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
        if (state.altCallback == null
                || player == null
                || targetBlock == null
                || etherwarpRange == null
                || state.travelMode == null
                || !state.travelMode.isState()) {
            return;
        }

        BlockPos playerBlock = player.blockPosition();
        Vec3 targetCenter = Vec3.atCenterOf(targetBlock);
        BlockPos hintPos = (BlockPos) state.altCallback.invoke();
        BlockPos anchorPos = hintPos != null ? hintPos : playerBlock;
        Vec3 anchorEye = Vec3.atBottomCenterOf(anchorPos).add(0.0, 1.27, 0.0);
        double excessDistance = anchorEye.distanceTo(targetCenter) - etherwarpRange + 3.0;
        Vec3 clampedOrigin = computeClampedOrigin(anchorEye, targetCenter, excessDistance);
        Vec3 playerEye = player.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, null, 1, null), 0.0);
        BlockPos searchCenter = BlockPos.containing(clampedOrigin).below();
        List<BlockPos> sortedSpots = findSortedStandableSpots(searchCenter);

        Vec3 clearViewOrigin = findClearViewOrigin(
                player, playerBlock, playerEye, targetBlock, targetCenter, etherwarpRange, sortedSpots);
        Vec3 fallbackSpot = excessDistance <= 0.0
                ? null
                : findClosestReachableSpot(playerBlock, player, sortedSpots);
        Vec3 chosenSpot = clearViewOrigin != null ? clearViewOrigin : fallbackSpot;
        Vec3 rayOrigin = chosenSpot != null ? chosenSpot.add(0.0, 1.27, 0.0) : clampedOrigin;

        state.position = rayOrigin;
        state.blockPos = targetBlock;
        state.secondaryPosition = clearViewOrigin;
        state.secondaryEntries = sampleCorridorBlocks(rayOrigin, targetCenter, targetBlock);
        int mineableCount = countMineableBlocks(state.secondaryEntries);
        state.altEnabled = clearViewOrigin == null && mineableCount > 0;
        logEtherwarpSetup(state, targetBlock, rayOrigin, clearViewOrigin, mineableCount);
    }

    private static Vec3 computeClampedOrigin(Vec3 anchorEye, Vec3 targetCenter, double excessDistance) {
        if (excessDistance <= 0.0) {
            return anchorEye;
        }
        Vec3 horizontalDirection = new Vec3(targetCenter.x - anchorEye.x, 0.0, targetCenter.z - anchorEye.z).normalize();
        return anchorEye.add(horizontalDirection.scale(excessDistance));
    }

    private static List<BlockPos> findSortedStandableSpots(BlockPos searchCenter) {
        Iterable<BlockPos> area = BlockPos.betweenClosed(
                searchCenter.offset(-3, -1, -3),
                searchCenter.offset(3, 1, 3)
        );
        List<BlockPos> standable = new ArrayList<>();
        for (BlockPos candidate : area) {
            BlockPos immutablePos = candidate.immutable();
            if (isStandableTwoHigh(immutablePos)) {
                standable.add(immutablePos);
            }
        }
        standable.sort((first, second) -> ComparisonsKt.compareValues(first.distSqr(searchCenter), second.distSqr(searchCenter)));
        return standable;
    }

    private static boolean isStandableTwoHigh(BlockPos pos) {
        return DiggingState.COMPANION.matchesBlockPosSecondary(pos.below())
                && DiggingState.COMPANION.matchesBlockPos(pos)
                && DiggingState.COMPANION.matchesBlockPos(pos.above());
    }

    private static Vec3 findClearViewOrigin(
            LocalPlayer player,
            BlockPos playerBlock,
            Vec3 playerEye,
            BlockPos targetBlock,
            Vec3 targetCenter,
            double etherwarpRange,
            List<BlockPos> sortedSpots
    ) {
        boolean canWarpFromCurrent = playerEye.distanceTo(targetCenter) < etherwarpRange - 1.0
                && Rotation.Companion.applyWithDefaults(
                        Rotation.COMPANION, targetBlock, playerEye, false, 0.0, 0.0F, 28, null) != null;
        if (canWarpFromCurrent) {
            return player.position();
        }
        for (BlockPos spot : sortedSpots) {
            if (canEtherwarpFromAllOffsets(spot, targetBlock, targetCenter, etherwarpRange)
                    && DiggingState.matchesBlockPos(playerBlock, player, spot)) {
                return Vec3.atBottomCenterOf(spot);
            }
        }
        return null;
    }

    private static boolean canEtherwarpFromAllOffsets(
            BlockPos spot,
            BlockPos targetBlock,
            Vec3 targetCenter,
            double etherwarpRange
    ) {
        for (Object item : DiggingState.fallbackItems) {
            Vec3 offset = (Vec3) item;
            Vec3 eyePos = Vec3.atBottomCenterOf(spot).add(offset).add(0.0, 1.27, 0.0);
            Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(targetCenter, eyePos);
            boolean withinRange = eyePos.distanceTo(targetCenter) < etherwarpRange - 1.0;
            if (!withinRange || !RaycastUtil.canEtherwarpToBlockDefault(
                    RaycastUtil.INSTANCE, rotation, targetBlock, eyePos, 0.0F, 8, null)) {
                return false;
            }
        }
        return true;
    }

    private static Vec3 findClosestReachableSpot(
            BlockPos playerBlock,
            LocalPlayer player,
            List<BlockPos> sortedSpots
    ) {
        int limit = Math.min(6, sortedSpots.size());
        for (int i = 0; i < limit; i++) {
            BlockPos candidate = sortedSpots.get(i);
            if (DiggingState.matchesBlockPos(playerBlock, player, candidate)) {
                return Vec3.atBottomCenterOf(candidate);
            }
        }
        return null;
    }

    private static Set<BlockPos> sampleCorridorBlocks(Vec3 rayOrigin, Vec3 targetCenter, BlockPos targetBlock) {
        int sampleSteps = (int) Math.ceil(rayOrigin.distanceTo(targetCenter) / 0.2);
        List<Pair<Vec3, Vec3>> rays = collectRaySegments(rayOrigin, targetCenter);
        Set<BlockPos> sampled = new HashSet<>();
        for (Pair<Vec3, Vec3> ray : rays) {
            addInterpolatedBlocks(sampled, ray.component1(), ray.component2(), sampleSteps);
        }
        BlockPos[] excluded = new BlockPos[]{targetBlock, BlockPos.containing(rayOrigin).below(2)};
        return SetsKt.minus(sampled, SetsKt.setOf(excluded));
    }

    private static List<Pair<Vec3, Vec3>> collectRaySegments(Vec3 rayOrigin, Vec3 targetCenter) {
        List<Pair<Vec3, Vec3>> segments = new ArrayList<>();
        for (Object item : DiggingState.secondaryItems) {
            Vec3 offset = (Vec3) item;
            segments.add(TuplesKt.to(rayOrigin.add(offset), targetCenter.add(offset)));
        }
        for (Object item : DiggingState.fallbackItems) {
            Vec3 offset = (Vec3) item;
            segments.add(TuplesKt.to(rayOrigin.add(offset), targetCenter));
        }
        return segments;
    }

    private static void addInterpolatedBlocks(Set<BlockPos> blocks, Vec3 start, Vec3 end, int steps) {
        for (int index = 0; index <= steps; index++) {
            double progress = (double) index / (double) steps;
            blocks.add(BlockPos.containing(start.lerp(end, progress)));
        }
    }

    static int countMineableBlocks(Iterable<?> positions) {
        int count = 0;
        for (Object item : positions) {
            BlockPos pos = (BlockPos) item;
            if (DiggingState.COMPANION.matchesBlockPosAlt(pos)) {
                count++;
            }
        }
        return count;
    }

    private static void logEtherwarpSetup(
            DiggingState state,
            BlockPos targetBlock,
            Vec3 rayOrigin,
            Vec3 clearViewOrigin,
            int mineableCount
    ) {
        String targetText = PowderMacroLogger.INSTANCE.resolveVarGetY(targetBlock);
        String originText = PowderMacroLogger.INSTANCE.resolveText(rayOrigin);
        String viewStatus = clearViewOrigin == null
                ? "not in view"
                : "in view from " + PowderMacroLogger.INSTANCE.resolveText(clearViewOrigin);
        int totalBlocks = state.secondaryEntries.size();
        NebulaChatLogger.logText(
                state.getStepName(),
                "Etherwarp onto " + targetText + " from " + originText + ", " + viewStatus + ", "
                        + mineableCount + " blocks of " + totalBlocks + " in its way to mine"
        );
    }

    static List<DiggingState.SecondaryPositionState> collectPendingActions(DiggingState state) {
        LinkedHashMap<BlockPos, DiggingState.SecondaryPositionState> actionMap = new LinkedHashMap<>();
        int lastIndex = CollectionsKt.getLastIndex(state.items);
        for (int idx = state.count + 1; idx <= lastIndex; idx++) {
            BlockPos fromPos = (BlockPos) state.items.get(idx - 1);
            BlockPos toPos = (BlockPos) state.items.get(idx);
            appendStepTransitionActions(actionMap, fromPos, toPos);
        }

        BlockPos finalPos = (BlockPos) CollectionsKt.last(state.items);
        appendFallbackGapAction(state, actionMap, finalPos);
        appendExtraSkipActions(state, actionMap, finalPos);
        return collectNearbyViewActions(state, actionMap);
    }

    private static void appendStepTransitionActions(
            LinkedHashMap<BlockPos, DiggingState.SecondaryPositionState> actionMap,
            BlockPos fromPos,
            BlockPos toPos
    ) {
        List<?> clearanceBlocks = DiggingState.COMPANION.resolveItems(fromPos, toPos);
        for (Object item : clearanceBlocks) {
            BlockPos candidate = (BlockPos) item;
            if (DiggingState.COMPANION.matchesBlockPosAlt(candidate)) {
                actionMap.putIfAbsent(candidate, new DiggingState.SecondaryPositionState(candidate, fromPos, false));
            }
        }

        BlockPos supportPos = toPos.below();
        if (!DiggingState.COMPANION.matchesBlockPos(supportPos)) {
            return;
        }
        if (toPos.getY() > fromPos.getY() && DiggingState.COMPANION.matchesBlockPosExtra(supportPos)) {
            BlockPos lowerSupport = supportPos.below();
            if (DiggingState.COMPANION.matchesBlockPos(lowerSupport)) {
                actionMap.putIfAbsent(lowerSupport, new DiggingState.SecondaryPositionState(lowerSupport, fromPos, true));
            }
        }
        actionMap.putIfAbsent(supportPos, new DiggingState.SecondaryPositionState(supportPos, fromPos, true));
    }

    private static void appendFallbackGapAction(
            DiggingState state,
            LinkedHashMap<BlockPos, DiggingState.SecondaryPositionState> actionMap,
            BlockPos finalPos
    ) {
        if (state.fallbackCallback == null) {
            return;
        }
        BlockPos gapPos = (BlockPos) state.fallbackCallback.invoke();
        if (gapPos == null) {
            return;
        }
        boolean mineableGap = !DiggingState.COMPANION.matchesBlockPos(gapPos)
                && !TempleSkipController.getTrackedSet().contains(gapPos)
                && DiggingState.COMPANION.matchesBlock(DiggingState.COMPANION.resolveBlockState(gapPos).getBlock());
        if (mineableGap) {
            actionMap.putIfAbsent(gapPos, new DiggingState.SecondaryPositionState(gapPos, finalPos, false));
        }
    }

    private static void appendExtraSkipActions(
            DiggingState state,
            LinkedHashMap<BlockPos, DiggingState.SecondaryPositionState> actionMap,
            BlockPos finalPos
    ) {
        if (state.extraCallback == null) {
            return;
        }
        List<?> skipStates = (List<?>) state.extraCallback.invoke();
        if (skipStates == null) {
            return;
        }
        for (Object item : skipStates) {
            TempleSkipController.PositionState skipState = (TempleSkipController.PositionState) item;
            BlockPos pos = skipState.getBlockPos();
            if (DiggingState.COMPANION.matchesBlockPos(pos) && !state.trackedSet.contains(pos)) {
                actionMap.putIfAbsent(
                        pos,
                        new DiggingState.SecondaryPositionState(pos, finalPos, true, !skipState.isEnabled())
                );
            }
        }
    }

    private static List<DiggingState.SecondaryPositionState> collectNearbyViewActions(
            DiggingState state,
            Map<BlockPos, DiggingState.SecondaryPositionState> actionMap
    ) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        BlockPos currentStepPos = (BlockPos) state.items.get(state.count);
        List<DiggingState.SecondaryPositionState> combined = new ArrayList<>();
        for (Object item : state.secondaryEntries) {
            BlockPos viewPos = (BlockPos) item;
            if (!actionMap.containsKey(viewPos)
                    && DiggingState.COMPANION.matchesBlockPosAlt(viewPos)
                    && Vec3.atCenterOf(viewPos).closerThan(eyePosition, 4.5)) {
                combined.add(new DiggingState.SecondaryPositionState(viewPos, currentStepPos, false, false, false));
            }
        }
        combined.addAll(actionMap.values());
        return combined;
    }

    static List<BlockPos> collectSurroundingVolume(BlockPos pos, List<?> horizontalCardinals) {
        List<BlockPos> surrounding = new ArrayList<>();
        surrounding.add(pos);
        surrounding.add(pos.above());
        surrounding.add(pos.above(2));
        for (Object item : horizontalCardinals) {
            Vec3i offset = (Vec3i) item;
            surrounding.add(pos.offset(offset));
            surrounding.add(pos.above().offset(offset));
        }
        return surrounding;
    }

    static boolean hasNoSolidSideOrBottomSupport(BlockPos pos) {
        for (Object obj : DiggingState.Companion.Entry.enumEntries) {
            Direction direction = (Direction) obj;
            if (direction != Direction.UP
                    && DiggingState.getCOMPANION().matchesBlockPosSecondary(pos.relative(direction))) {
                return false;
            }
        }
        return true;
    }

    static List<BlockPos> collectStepClearanceVolume(BlockPos fromPos, BlockPos toPos) {
        if (toPos.getY() > fromPos.getY()) {
            return CollectionsKt.listOf(new BlockPos[]{fromPos.above(2), toPos, toPos.above()});
        }
        if (toPos.getY() < fromPos.getY()) {
            List<BlockPos> verticalColumn = new ArrayList<>();
            for (int y = toPos.getY(); y <= fromPos.getY() + 1; y++) {
                verticalColumn.add(new BlockPos(toPos.getX(), y, toPos.getZ()));
            }
            return verticalColumn;
        }
        return CollectionsKt.listOf(new BlockPos[]{toPos, toPos.above()});
    }

    static List<Vec3> buildDirectionalRayOffsets() {
        List<Vec3> offsets = new ArrayList<>();
        offsets.add(Vec3.ZERO);
        for (Object item : DiggingState.Entry.enumEntries) {
            Direction direction = (Direction) item;
            offsets.add(new Vec3(
                    (double) direction.getStepX() * 0.35,
                    (double) direction.getStepY() * 0.35,
                    (double) direction.getStepZ() * 0.35
            ));
        }
        return offsets;
    }

    static List<Vec3> buildHorizontalStandingOffsets(List<?> cardinals) {
        List<Vec3> offsets = new ArrayList<>();
        offsets.add(Vec3.ZERO);
        for (Object item : cardinals) {
            Vec3i cardinal = (Vec3i) item;
            offsets.add(new Vec3((double) cardinal.getX() * 0.4, 0.0, (double) cardinal.getZ() * 0.4));
        }
        return offsets;
    }
}
