package zip.nebula.client.feature.slayer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.slayer.inferno.InfernoBeamScanner;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.BeamAngleSample;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.BeamSectorSnapshot;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.BeamTimingProfile;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.PitCellSnapshot;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.UnownedBeamSnapshot;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.WaveOriginSnapshot;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class InfernoHazardTracker {

    public static final InfernoHazardTracker INSTANCE = new InfernoHazardTracker();
    public static final IntRange INDEX_RANGE = new IntRange(1, 2);
    public static final Block DYED_TERRACOTTA_BLOCK = Blocks.DYED_TERRACOTTA.red();
    public static final Block PRIMARY_DYED_TERRACOTTA_BLOCK = Blocks.DYED_TERRACOTTA.black();
    public static final List<Pair<Integer, Integer>> items = CollectionsKt.listOf(
        TuplesKt.to(1, 0),
        TuplesKt.to(-1, 0),
        TuplesKt.to(0, 1),
        TuplesKt.to(0, -1)
    );
    public static final List<Pair<Integer, Integer>> primaryItems = CollectionsKt.plus(
        CollectionsKt.listOf(TuplesKt.to(0, 0)), items
    );
    public static final List<Pair<Integer, Integer>> secondaryItems = CollectionsKt.listOf(
        TuplesKt.to(-3, -3),
        TuplesKt.to(-3, 3),
        TuplesKt.to(3, -3),
        TuplesKt.to(3, 3)
    );
    public static final Color accentColor = ColorUtil.withAlpha(Color.RED, 200);
    public static final Color primaryAccentColor = ColorUtil.withAlpha(Color.ORANGE, 200);
    public static final Color secondaryAccentColor = ColorUtil.withAlpha(Color.GRAY, 200);
    public static final BeamTimingProfile nestedState = new BeamTimingProfile(5, 7, 8, 22);
    public static final BeamTimingProfile primaryNestedState = new BeamTimingProfile(39, 44, 45, 70);

    public static final HashMap<Long, PitCellSnapshot> entryMap = new HashMap<>();
    public static final HashMap<Long, PitCellSnapshot> primaryEntryMap = new HashMap<>();
    public static final ArrayList<Pair<BlockPos, Long>> entries = new ArrayList<>();
    public static final ArrayList<Pair<BlockPos, Long>> primaryEntries = new ArrayList<>();
    public static final ArrayList<WaveOriginSnapshot> secondaryEntries = new ArrayList<>();
    public static final ArrayDeque<BeamAngleSample> pendingQueue = new ArrayDeque<>();

    public static int count;
    public static LivingEntity targetEntity;
    public static double distance;
    public static double primaryDistance;
    public static double secondaryDistance;
    public static boolean enabled;
    public static List<UnownedBeamSnapshot> alternateItems = CollectionsKt.emptyList();
    public static long timestamp = -1L;
    public static long primaryTimestamp = -1L;
    public static BeamTimingProfile secondaryNestedState = nestedState;
    public static BeamAngleSample alternateNestedState;
    public static BeamAngleSample fallbackNestedState;
    public static List<Double> fallbackItems = CollectionsKt.emptyList();
    public static boolean primaryEnabled;
    public static long secondaryTimestamp;
    public static long alternateTimestamp = -1L;
    public static long fallbackTimestamp = -1L;
    public static double alternateDistance;
    public static Double value;
    public static double fallbackDistance = 2.9;

    public final boolean isState() {
        return fallbackTimestamp >= 0L;
    }

    public final Double getValue() {
        return value;
    }

    private double resolvePingTicks() {
        Double pingMs = ServerPingTracker.INSTANCE.getDistancePrimary();
        double validPing = (pingMs != null && pingMs > 0.0) ? pingMs : 170.0;
        return validPing / 50.0;
    }

    public final void processBlockPos(BlockPos pos, BlockState oldState, BlockState newState) {
        long now = InfernoBossController.INSTANCE.getTimestamp();
        long key = packCellKey(pos.getX(), pos.getZ());
        if (Objects.equals(newState.getBlock(), DYED_TERRACOTTA_BLOCK)) {
            if (!oldState.isAir()) {
                entries.add(TuplesKt.to(pos.immutable(), now));
            }
            return;
        }
        if (newState.getBlock() instanceof BaseFireBlock) {
            handleFireIgnited(pos, key, now);
            return;
        }
        if (oldState.getBlock() instanceof BaseFireBlock) {
            PitCellSnapshot fireEntry = primaryEntryMap.get(key);
            if (fireEntry != null && fireEntry.getBlockPos() != null && fireEntry.getBlockPos().getY() == pos.getY() - 1) {
                primaryEntryMap.remove(key);
            }
            return;
        }
        if (Objects.equals(oldState.getBlock(), PRIMARY_DYED_TERRACOTTA_BLOCK)
            && !Objects.equals(newState.getBlock(), PRIMARY_DYED_TERRACOTTA_BLOCK)) {
            PitCellSnapshot pitCell = entryMap.get(key);
            if (pitCell != null && !pitCell.isPrimaryEnabled() && pitCell.getBlockPos().getY() == pos.getY()) {
                this.ignitePitCell(key, pitCell, now);
            }
        }
    }

    private void handleFireIgnited(BlockPos firePos, long key, long now) {
        PitCellSnapshot pitCell = entryMap.get(key);
        if (pitCell != null && !pitCell.isPrimaryEnabled() && pitCell.getBlockPos().getY() == firePos.getY() - 1) {
            this.ignitePitCell(key, pitCell, now);
            return;
        }
        primaryEntryMap.put(
            key,
            new PitCellSnapshot(firePos.below().immutable(), (double) now, (double) (now + 65L), true, false)
        );
    }

    private void ignitePitCell(long key, PitCellSnapshot existing, long now) {
        if (existing.isEnabled()) {
            return;
        }
        entryMap.put(
            key,
            new PitCellSnapshot(
                existing.getBlockPos(),
                (double) now - this.resolvePingTicks() - 1.0,
                (double) (now + 55L),
                true,
                false
            )
        );
        count++;
    }

    public final void applyDamageQuazii(String message) {
        if (!message.contains("true damage from Quazii's beam")) {
            return;
        }
        alternateTimestamp = InfernoBossController.INSTANCE.getTimestamp();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        String stance = (player != null && player.onGround()) ? "on the ground" : "in the air";
        Double heightRel = player != null ? NebulaRuntime.computeDistance(player.getY() - distance, 2) : null;
        NebulaChatLogger.logText(
            "Inferno Hazards",
            "Hit by the beam " + stance + " with the feet " + heightRel + " over its floor, ignoring it for 25t"
        );
    }

    public final void processTarget() {
        secondaryTimestamp = InfernoBossController.INSTANCE.getTimestamp();
        alternateDistance = this.resolvePingTicks() + 2.4;
        entryMap.values().removeIf(cell -> cell.getPrimaryDistance() < (double) secondaryTimestamp);
        primaryEntryMap.values().removeIf(cell -> cell.getPrimaryDistance() < (double) secondaryTimestamp);
        secondaryEntries.removeIf(origin -> secondaryTimestamp - origin.getTimestamp() > 30L);
        this.processPendingTerracottaCells();
        if (count > 0) {
            NebulaChatLogger.logText("Inferno Hazards", count + " pit cells ignited");
        }
        count = 0;
        int tier = SlayerQuestTracker.INSTANCE.getCount();
        if (tier < INDEX_RANGE.getFirst() || tier > INDEX_RANGE.getLast()) {
            InfernoBeamScanner.updateOwnedBeam();
            InfernoBeamScanner.updateUnownedBeams();
        }
    }

    public final void applyWorldRenderer(Render3DEvent render3DEvent) {
        InfernoBeamScanner.renderBeams(render3DEvent);
    }

    private List<BeamSectorSnapshot> collectBeamSectors(int tickOffset) {
        double horizon = (double) tickOffset + alternateDistance;
        return CollectionsKt.plus(
            InfernoBeamScanner.resolveOwnedBeamSectors(horizon),
            InfernoBeamScanner.resolveUnownedBeamSectors(horizon)
        );
    }

    public final boolean isBoundingBox(AABB bounds, AABB bounds2, int tickOffset, boolean includeOppositeSweep) {
        if (alternateTimestamp >= 0L && secondaryTimestamp + (long) tickOffset < alternateTimestamp + 25L) {
            return false;
        }
        AABB union = bounds.minmax(bounds2);
        double maxFootY = Math.max(bounds.minY, bounds2.minY);
        double margin = 0.1 + 0.08 * Math.min((double) tickOffset + alternateDistance, 8.0);
        for (BeamSectorSnapshot sector : this.collectBeamSectors(tickOffset)) {
            if ((includeOppositeSweep || !sector.isEnabled())
                && maxFootY > sector.getSecondaryDistance() - 1.8
                && union.minY < sector.getSecondaryDistance() + 2.3
                && InfernoBeamScanner.computeSectorClearance(union, sector, margin) < 0.4) {
                return true;
            }
        }
        return false;
    }

    public static boolean invokeWithDefaults(
        InfernoHazardTracker tracker,
        AABB bounds,
        AABB bounds2,
        int tickOffset,
        boolean includeOppositeSweep,
        int mask,
        Object marker
    ) {
        boolean resolvedFlag = (mask & 8) != 0 || includeOppositeSweep;
        return tracker.isBoundingBox(bounds, bounds2, tickOffset, resolvedFlag);
    }

    public final boolean isBoundingBox(AABB bounds, AABB bounds2, int tickOffset) {
        if (alternateTimestamp >= 0L && secondaryTimestamp + (long) tickOffset < alternateTimestamp + 25L) {
            return false;
        }
        AABB union = bounds.minmax(bounds2);
        double maxFootY = Math.max(bounds.minY, bounds2.minY);
        for (BeamSectorSnapshot sector : this.collectBeamSectors(tickOffset)) {
            if (maxFootY > sector.getSecondaryDistance() - 1.8
                && union.minY < sector.getSecondaryDistance() + 0.75
                && InfernoBeamScanner.computeSectorClearance(union, sector, 0.1) < 0.1) {
                return true;
            }
        }
        return false;
    }

    public final Vec3 resolvePosition(double x, double z) {
        LivingEntity quazii = targetEntity;
        if (quazii == null || value == null) {
            return null;
        }
        double angle = Math.atan2(z - quazii.getZ(), x - quazii.getX());
        return new Vec3(Math.sin(angle), 0.0, -Math.cos(angle));
    }

    public final boolean isBoundingBox(AABB bounds, AABB bounds2, double startTick, double endTick, AABB safeStartBounds) {
        return this.isBoundingBox(bounds, bounds2, startTick, endTick, safeStartBounds, false)
            || this.isBoundingBoxPrimary(bounds, bounds2, startTick, endTick, safeStartBounds, false);
    }

    public static boolean invokeWithDefaults(
        InfernoHazardTracker tracker,
        AABB bounds,
        AABB bounds2,
        double startTick,
        double endTick,
        AABB safeStartBounds,
        int mask,
        Object marker
    ) {
        AABB resolvedSafe = (mask & 16) != 0 ? null : safeStartBounds;
        return tracker.isBoundingBox(bounds, bounds2, startTick, endTick, resolvedSafe);
    }

    public final boolean isBoundingBox(
        AABB bounds,
        AABB bounds2,
        double startTick,
        double endTick,
        AABB safeStartBounds,
        boolean ignoreAlreadyActive
    ) {
        return this.intersectsCellMap(entryMap, bounds, bounds2, startTick, endTick, safeStartBounds, ignoreAlreadyActive);
    }

    public static boolean invokeWithDefaults(
        InfernoHazardTracker tracker,
        AABB bounds,
        AABB bounds2,
        double startTick,
        double endTick,
        AABB safeStartBounds,
        boolean ignoreAlreadyActive,
        int mask,
        Object marker
    ) {
        AABB resolvedSafe = (mask & 16) != 0 ? null : safeStartBounds;
        boolean resolvedIgnore = (mask & 32) == 0 && ignoreAlreadyActive;
        return tracker.isBoundingBox(bounds, bounds2, startTick, endTick, resolvedSafe, resolvedIgnore);
    }

    public final boolean isBoundingBoxPrimary(
        AABB bounds,
        AABB bounds2,
        double startTick,
        double endTick,
        AABB safeStartBounds,
        boolean ignoreAlreadyActive
    ) {
        return this.intersectsCellMap(primaryEntryMap, bounds, bounds2, startTick, endTick, safeStartBounds, ignoreAlreadyActive);
    }

    public static boolean invokeWithDefaultsPrimary(
        InfernoHazardTracker tracker,
        AABB bounds,
        AABB bounds2,
        double startTick,
        double endTick,
        AABB safeStartBounds,
        boolean ignoreAlreadyActive,
        int mask,
        Object marker
    ) {
        AABB resolvedSafe = (mask & 16) != 0 ? null : safeStartBounds;
        boolean resolvedIgnore = (mask & 32) == 0 && ignoreAlreadyActive;
        return tracker.isBoundingBoxPrimary(bounds, bounds2, startTick, endTick, resolvedSafe, resolvedIgnore);
    }

    public final BlockPos resolveBlockPos(AABB bounds) {
        for (PitCellSnapshot cell : this.collectOverlappingCells(bounds, entryMap)) {
            if (!cell.isPrimaryEnabled() && cell.getPrimaryDistance() > (double) secondaryTimestamp) {
                return cell.getBlockPos();
            }
        }
        return null;
    }

    public final boolean isBoundingBox(AABB bounds) {
        for (PitCellSnapshot cell : this.collectOverlappingCells(bounds, primaryEntryMap)) {
            if (cell.getDistance() <= (double) secondaryTimestamp && cell.getPrimaryDistance() > (double) secondaryTimestamp) {
                return true;
            }
        }
        return false;
    }

    public final BlockPos resolveBlockPos(int x, int z) {
        for (Pair<Integer, Integer> offset : primaryItems) {
            int cx = x + offset.component1();
            int cz = z + offset.component2();
            if (this.isActiveConfirmedPitCell(cx, cz) && this.countActiveNeighborCells(cx, cz) >= 2) {
                PitCellSnapshot cell = entryMap.get(packCellKey(cx, cz));
                return cell != null ? cell.getBlockPos() : null;
            }
        }
        return null;
    }

    private int countActiveNeighborCells(int x, int z) {
        int neighbors = 0;
        for (Pair<Integer, Integer> dir : items) {
            if (this.isActiveConfirmedPitCell(x + dir.component1(), z + dir.component2())) {
                neighbors++;
            }
        }
        return neighbors;
    }

    private boolean isActiveConfirmedPitCell(int x, int z) {
        PitCellSnapshot cell = entryMap.get(packCellKey(x, z));
        return cell != null && !cell.isPrimaryEnabled() && cell.getPrimaryDistance() > (double) secondaryTimestamp;
    }

    public final List<SpatialRegion.Box> resolveItems(int horizonTicks, Vec3 excludePoint) {
        List<PitCellSnapshot> combined = CollectionsKt.plus(entryMap.values(), primaryEntryMap.values());
        List<SpatialRegion.Box> regions = new ArrayList<>();
        double cutoff = (double) (secondaryTimestamp + (long) horizonTicks);
        for (PitCellSnapshot cell : combined) {
            if (cell.getPrimaryDistance() <= (double) secondaryTimestamp || cell.getDistance() >= cutoff) {
                continue;
            }
            double yPad = cell.isPrimaryEnabled() ? 1.5 : 0.0;
            BlockPos pos = cell.getBlockPos();
            AABB box = new AABB(
                (double) pos.getX() - 0.3,
                (double) pos.getY() + 0.4 - yPad,
                (double) pos.getZ() - 0.3,
                (double) (pos.getX() + 1) + 0.3,
                (double) pos.getY() + 2.0 + yPad,
                (double) (pos.getZ() + 1) + 0.3
            );
            if (!box.contains(excludePoint)) {
                regions.add(new SpatialRegion.Box(box));
            }
        }
        return regions;
    }

    public final void resetState() {
        entryMap.clear();
        primaryEntryMap.clear();
        entries.clear();
        primaryEntries.clear();
        secondaryEntries.clear();
        count = 0;
        alternateTimestamp = -1L;
        alternateItems = CollectionsKt.emptyList();
        this.resetBeamTracking();
    }

    public final void resetBeamTracking() {
        targetEntity = null;
        enabled = false;
        timestamp = -1L;
        primaryTimestamp = -1L;
        secondaryNestedState = nestedState;
        pendingQueue.clear();
        alternateNestedState = null;
        fallbackNestedState = null;
        fallbackItems = CollectionsKt.emptyList();
        primaryEnabled = false;
        value = null;
        fallbackDistance = 2.9;
        fallbackTimestamp = -1L;
    }

    private boolean intersectsCellMap(
        Map<Long, PitCellSnapshot> map,
        AABB bounds,
        AABB bounds2,
        double startTick,
        double endTick,
        AABB safeStartBounds,
        boolean ignoreAlreadyActive
    ) {
        AABB union = bounds.minmax(bounds2);
        double maxFootY = Math.max(bounds.minY, bounds2.minY);
        int minX = (int) Math.floor(union.minX);
        int maxX = (int) Math.floor(union.maxX - 1.0E-6);
        int minZ = (int) Math.floor(union.minZ);
        int maxZ = (int) Math.floor(union.maxZ - 1.0E-6);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean skipActive = ignoreAlreadyActive || isCellInsideXZ(safeStartBounds, x, z);
                PitCellSnapshot cell = map.get(packCellKey(x, z));
                if (this.cellOverlapsWindow(cell, skipActive, maxFootY, union.minY, startTick, endTick)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isCellInsideXZ(AABB bounds, int x, int z) {
        if (bounds == null) {
            return false;
        }
        int minX = (int) Math.floor(bounds.minX);
        int maxX = (int) Math.floor(bounds.maxX - 1.0E-6);
        int minZ = (int) Math.floor(bounds.minZ);
        int maxZ = (int) Math.floor(bounds.maxZ - 1.0E-6);
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    private boolean cellOverlapsWindow(
        PitCellSnapshot cell,
        boolean skipAlreadyActive,
        double maxFootY,
        double minFootY,
        double startTick,
        double endTick
    ) {
        if (cell == null) {
            return false;
        }
        if (skipAlreadyActive && cell.getDistance() <= (double) secondaryTimestamp) {
            return false;
        }
        if (endTick <= cell.getDistance() || startTick >= cell.getPrimaryDistance()) {
            return false;
        }
        double yPad = cell.isPrimaryEnabled() ? 1.5 : 0.0;
        double baseY = (double) cell.getBlockPos().getY();
        return maxFootY >= baseY + 0.4 - yPad && minFootY < baseY + 2.0 + yPad;
    }

    private List<PitCellSnapshot> collectOverlappingCells(AABB bounds, Map<Long, PitCellSnapshot> map) {
        List<PitCellSnapshot> result = new ArrayList<>();
        int minX = (int) Math.floor(bounds.minX);
        int maxX = (int) Math.floor(bounds.maxX - 1.0E-6);
        int minZ = (int) Math.floor(bounds.minZ);
        int maxZ = (int) Math.floor(bounds.maxZ - 1.0E-6);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                PitCellSnapshot cell = map.get(packCellKey(x, z));
                if (cell != null) {
                    double baseY = (double) cell.getBlockPos().getY();
                    if (bounds.minY >= baseY + 0.4 && bounds.minY < baseY + 2.0) {
                        result.add(cell);
                    }
                }
            }
        }
        return result;
    }

    private void processPendingTerracottaCells() {
        List<Pair<BlockPos, Long>> fresh = new ArrayList<>();
        for (Pair<BlockPos, Long> pair : entries) {
            if (secondaryTimestamp - pair.getSecond() <= 95L) {
                fresh.add(pair);
            }
        }
        entries.clear();
        for (Pair<BlockPos, Long> pair : fresh) {
            BlockPos pos = pair.component1();
            long seenTick = pair.component2();
            entryMap.put(
                packCellKey(pos.getX(), pos.getZ()),
                new PitCellSnapshot(pos, (double) (seenTick + 19L), (double) (seenTick + 95L), false, false)
            );
        }
        primaryEntries.addAll(fresh);
        primaryEntries.removeIf(pair -> secondaryTimestamp - pair.getSecond() > 3L);

        Set<Long> recentKeys = new HashSet<>(primaryEntries.size());
        for (Pair<BlockPos, Long> pair : primaryEntries) {
            recentKeys.add(packCellKey(pair.getFirst().getX(), pair.getFirst().getZ()));
        }
        for (Pair<BlockPos, Long> pair : primaryEntries) {
            BlockPos pos = pair.component1();
            if (countMatchingNeighbors(pos, recentKeys) >= 2 && !this.isNearRecordedWave(pos)) {
                this.recordWaveCornerCells(pos, pair.component2());
            }
        }
    }

    private static int countMatchingNeighbors(BlockPos pos, Set<Long> recentKeys) {
        int matches = 0;
        for (Pair<Integer, Integer> dir : items) {
            if (recentKeys.contains(packCellKey(pos.getX() + dir.component1(), pos.getZ() + dir.component2()))) {
                matches++;
            }
        }
        return matches;
    }

    private boolean isNearRecordedWave(BlockPos pos) {
        List<Pair<Integer, Integer>> checkOffsets = CollectionsKt.plus(CollectionsKt.listOf(TuplesKt.to(0, 0)), secondaryItems);
        for (WaveOriginSnapshot origin : secondaryEntries) {
            for (Pair<Integer, Integer> offset : checkOffsets) {
                if (Math.abs(pos.getX() - origin.getBlockPos().getX() - offset.component1()) <= 2
                    && Math.abs(pos.getZ() - origin.getBlockPos().getZ() - offset.component2()) <= 2) {
                    return true;
                }
            }
        }
        return false;
    }

    private void recordWaveCornerCells(BlockPos center, long seenTick) {
        secondaryEntries.add(new WaveOriginSnapshot(center, seenTick));
        for (Pair<Integer, Integer> corner : secondaryItems) {
            for (Pair<Integer, Integer> cross : primaryItems) {
                int x = center.getX() + corner.component1() + cross.component1();
                int z = center.getZ() + corner.component2() + cross.component2();
                long key = packCellKey(x, z);
                PitCellSnapshot existing = entryMap.get(key);
                if (existing == null || existing.isPrimaryEnabled()) {
                    entryMap.put(
                        key,
                        new PitCellSnapshot(
                            new BlockPos(x, center.getY(), z),
                            (double) (seenTick + 23L),
                            (double) (seenTick + 105L),
                            false,
                            true
                        )
                    );
                }
            }
        }
        NebulaChatLogger.logText(
            "Inferno Hazards",
            "Wave at " + center.toShortString() + ": " + (secondaryItems.size() * primaryItems.size()) + " corner cells predicted"
        );
    }

    public static long packCellKey(int x, int z) {
        return ((long) x << 32) | ((long) z & 0xFFFFFFFFL);
    }
}
