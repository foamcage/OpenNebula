package zip.nebula.client.feature.pelthunter;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class PeltRegionTracker {
    private TrapperRegion targetRegion;
    private TrapperRegion currentSidebarRegion;
    private int waypointIndex;
    private BlockPos currentStandPos;
    private boolean awaitingLobbySwapAfterRegion;
    private final Map<BlockPos, BlockPos> lastStandByAnchor = new LinkedHashMap<>();
    private List<?> cachedSidebarLines;
    private List<?> cachedTabLines;
    private List<String> trapperTabLines = CollectionsKt.emptyList();

    public TrapperRegion getTargetRegion() {
        return this.targetRegion;
    }

    public TrapperRegion getCurrentSidebarRegion() {
        return this.currentSidebarRegion;
    }

    public boolean isAwaitingLobbySwapAfterRegion() {
        return this.awaitingLobbySwapAfterRegion;
    }

    public void clearAwaitingLobbySwap() {
        this.awaitingLobbySwapAfterRegion = false;
    }

    public void resetQuestTracking(boolean travelingToLocation) {
        this.setTargetRegion(null, travelingToLocation);
        this.waypointIndex = 0;
        this.currentStandPos = null;
        this.awaitingLobbySwapAfterRegion = false;
    }

    public void resetForNewAnimal() {
        this.waypointIndex = 0;
        this.currentStandPos = null;
        this.awaitingLobbySwapAfterRegion = false;
    }

    public void setTargetRegion(TrapperRegion region, boolean stopPathIfChanged) {
        if (this.targetRegion != region) {
            this.waypointIndex = 0;
            this.currentStandPos = null;
            this.awaitingLobbySwapAfterRegion = false;
            if (stopPathIfChanged) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
        }
        this.targetRegion = region;
    }

    public void refreshSidebarAndTabRegions(boolean travelingToLocation) {
        refreshSidebarRegion();
        refreshTabTrapperRegion(travelingToLocation);
    }

    private void refreshSidebarRegion() {
        List<?> sidebarLines = TabListStateTracker.INSTANCE.getItems();
        if (this.cachedSidebarLines == sidebarLines) {
            return;
        }
        this.cachedSidebarLines = sidebarLines;

        TrapperRegion detected = null;
        for (Object lineObj : sidebarLines) {
            String line = sanitizeAsciiAndAreaSymbol((String) lineObj);
            if (line.contains("\u23e3")) {
                detected = TrapperRegion.findInText(line);
                if (detected != null) {
                    break;
                }
            }
        }
        this.currentSidebarRegion = detected;
    }

    private void refreshTabTrapperRegion(boolean travelingToLocation) {
        List<?> tabLines = TabListManager.INSTANCE.getStrippedLines();
        if (this.cachedTabLines == tabLines) {
            return;
        }
        this.cachedTabLines = tabLines;

        TrapperRegion detected = null;
        boolean inTrapperSection = false;
        List<String> collectedLines = new ArrayList<>();
        for (Object lineObj : tabLines) {
            String line = sanitizeAsciiAndAreaSymbol((String) lineObj);
            if (line.contains("Trapper:")) {
                inTrapperSection = true;
            }
            if (inTrapperSection) {
                collectedLines.add(line);
                TrapperRegion match = TrapperRegion.findInText(line);
                if (match != null) {
                    detected = match;
                }
            }
        }

        this.trapperTabLines = collectedLines;
        if (detected != null) {
            this.setTargetRegion(detected, travelingToLocation);
        }
    }

    public List<String> getTrapperTabLines() {
        return this.trapperTabLines;
    }

    public BlockPos resolveCurrentAnchor(TrapperRegion region) {
        BlockPos resolved = region.resolveBlockPos(this.waypointIndex);
        return resolved != null ? resolved : region.getBlockPos();
    }

    public BlockPos getOrSelectStandPos(BlockPos anchor) {
        if (this.currentStandPos != null) {
            return this.currentStandPos;
        }

        List<BlockPos> validSpots = collectStandableSpotsAround(anchor);
        List<BlockPos> nonRepeatedSpots = new ArrayList<>();
        BlockPos previous = this.lastStandByAnchor.get(anchor);
        for (BlockPos candidate : validSpots) {
            if (!Objects.equals(candidate, previous)) {
                nonRepeatedSpots.add(candidate);
            }
        }

        BlockPos chosen = CollectionsKt.randomOrNull(nonRepeatedSpots, Random.Default);
        if (chosen == null) {
            chosen = CollectionsKt.randomOrNull(validSpots, Random.Default);
        }
        this.currentStandPos = chosen != null ? chosen : anchor;
        return this.currentStandPos;
    }

    private List<BlockPos> collectStandableSpotsAround(BlockPos anchor) {
        List<BlockPos> spots = new ArrayList<>();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            anchor.getX() - 3,
            anchor.getY() - 3,
            anchor.getZ() - 3,
            anchor.getX() + 3,
            anchor.getY() + 3,
            anchor.getZ() + 3,
            entry -> {
                if (isStandableEtherwarpSpot(entry.pos, entry.state, anchor)) {
                    spots.add(entry.toImmutablePos());
                }
            }
        );
        return spots;
    }

    private boolean isStandableEtherwarpSpot(BlockPos pos, BlockState state, BlockPos anchor) {
        return pos.distSqr(anchor) <= 9.0
            && state.isRedstoneConductor(MinecraftAccessor.getLevel(), pos)
            && state.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos)
            && !state.is(BlockTags.LEAVES)
            && !state.is(BlockTags.LOGS)
            && WorldUtils.getBlockStateOrCached(pos.above()).isAir()
            && WorldUtils.getBlockStateOrCached(pos.above(2)).isAir()
            && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos);
    }

    public boolean advanceAfterReachingAnchor(BlockPos anchor, TrapperRegion region, String macroName) {
        this.lastStandByAnchor.put(anchor, this.currentStandPos);
        if (region.resolveBlockPos(this.waypointIndex + 1) != null) {
            this.waypointIndex++;
            this.currentStandPos = null;
            int displayIndex = this.waypointIndex + 1;
            int total = region.getItems().size();
            NebulaChatLogger.logText(macroName, "Trying next position for " + region.getLabel() + ": " + displayIndex + "/" + total);
            return true;
        }

        this.awaitingLobbySwapAfterRegion = true;
        NebulaChatLogger.logText(macroName, "Reached last position for " + region.getLabel() + ", waiting 2 seconds before swapping lobby");
        return false;
    }

    public static Player findNearestTrevorNpc(Vec3 targetPosition) {
        AABB bounds = AABB.ofSize(targetPosition, 1.0, 3.0, 1.0);
        Sequence entities = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence players = SequencesKt.filter(
            entities,
            obj -> obj instanceof Player player && isValidNpcCandidate(player)
        );

        Iterator iterator = players.iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        Player closest = (Player) iterator.next();
        double closestDistSq = closest.getEyePosition().distanceToSqr(targetPosition);
        while (iterator.hasNext()) {
            Player candidate = (Player) iterator.next();
            double distSq = candidate.getEyePosition().distanceToSqr(targetPosition);
            if (Double.compare(closestDistSq, distSq) > 0) {
                closest = candidate;
                closestDistSq = distSq;
            }
        }
        return closest;
    }

    public static boolean isValidNpcCandidate(Player player) {
        return !Objects.equals(player, MinecraftAccessor.getPlayer()) && !MobHeadTextureUtil.matchesPlayerPrimary(player);
    }

    public static String sanitizeAsciiAndAreaSymbol(String rawText) {
        try {
            String parsed = NebulaRuntime.parseTextSecondary(rawText);
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < parsed.length(); i++) {
                char ch = parsed.charAt(i);
                if ((ch >= ' ' && ch < 127) || ch == 9187) {
                    builder.append(ch);
                }
            }
            return builder.toString();
        } catch (Throwable _sneaky) {
            throw KotlinResultUtils.sneakyThrow(_sneaky);
        }
    }
}
