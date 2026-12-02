package zip.nebula.client.feature.mining.powder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.sequences.Sequence;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.CachedBlockAccessor;

public final class PowderTunnelScanner {

    public static final PowderTunnelScanner INSTANCE;
    public static final List NON_MINEABLE_KEYWORDS;
    public static final Set EXPLICIT_MINEABLE_PATHS;
    public static final List STRUCTURE_BLOCK_KEYWORDS;
    public static final HashMap structureBlockCache;
    public static final HashMap mineableBlockCache;
    public static final Set HARDSTONE_ONLY_PATHS;
    public static final HashMap hardstoneOnlyCache;
    public static boolean hardstoneOnlyMode;
    public static final HashSet refusedChunkCells;
    public static final Lazy SPOT_SEARCH_RING_OFFSETS;

    static {
        INSTANCE = new PowderTunnelScanner();
        NON_MINEABLE_KEYWORDS = CollectionsKt.listOf(new String[] {
            "bedrock", "terracotta", "log", "wood", "planks", "leaves", "fence", "wall", "glass", "dirt",
            "grass_block", "podzol", "prismarine", "wool", "cobblestone", "brick", "stairs", "slab",
            "chiseled", "iron_bars", "polished", "smooth", "trapdoor", "lantern", "quartz", "concrete",
            "gold_block", "sand", "gravel", "water", "lava"
        });
        EXPLICIT_MINEABLE_PATHS = SetsKt.setOf("gray_wool");
        STRUCTURE_BLOCK_KEYWORDS = CollectionsKt.listOf(new String[] {
            "brick", "polished", "smooth", "slab", "stairs", "chiseled", "iron_bars", "trapdoor",
            "lantern", "quartz", "concrete", "gold_block", "planks", "fence", "wall", "cobblestone",
            "sand", "grass_block", "water", "lava"
        });
        structureBlockCache = new HashMap();
        mineableBlockCache = new HashMap();
        HARDSTONE_ONLY_PATHS = SetsKt.setOf(new String[] { "stone", "granite", "diorite", "andesite", "clay" });
        hardstoneOnlyCache = new HashMap();
        refusedChunkCells = new HashSet();
        SPOT_SEARCH_RING_OFFSETS = LazyKt.lazy((Function0) PowderTunnelScanner::buildSearchRingOffsets);
    }

    public static final List buildSearchRingOffsets() {
        return PowderTunnelGeometryHelper.buildSearchRingOffsets();
    }

    public static PowderTunnelScanner.SliceKind classifyTunnelSliceDefault(
        PowderTunnelScanner scanner,
        CachedBlockAccessor accessor,
        Vec3 forwardDir,
        Vec3 rightDir,
        Vec3 origin,
        int step,
        Function1 inBiomeCheck,
        StringBuilder reasonOut,
        int[] blockingCountOut,
        boolean checkStepChange,
        int mask,
        Object marker
    ) {
        StringBuilder effectiveReason = (mask & 64) != 0 ? null : reasonOut;
        int[] effectiveBlocking = (mask & 128) != 0 ? null : blockingCountOut;
        boolean effectiveCheckStep = (mask & 256) == 0 && checkStepChange;
        return scanner.classifyTunnelSlice(
            accessor, forwardDir, rightDir, origin, step, inBiomeCheck, effectiveReason, effectiveBlocking, effectiveCheckStep
        );
    }

    public static PowderTunnelScanner.TunnelCandidate findBestTunnelFromPosDefault(
        PowderTunnelScanner scanner,
        BlockPos pos,
        List recentHeadings,
        boolean checkBiome,
        Function1 inBiomeCheck,
        int mask,
        Object marker
    ) {
        boolean effectiveCheckBiome = (mask & 4) != 0 || checkBiome;
        return scanner.findBestTunnelFromPos(pos, recentHeadings, effectiveCheckBiome, inBiomeCheck);
    }

    public static PowderTunnelScanner.ForwardHazard detectHazardAheadDefault(
        PowderTunnelScanner scanner,
        Vec3 forwardDir,
        boolean checkLava,
        boolean checkDrop,
        int mask,
        Object marker
    ) {
        boolean effectiveCheckDrop = (mask & 4) != 0 || checkDrop;
        return scanner.detectHazardAhead(forwardDir, checkLava, effectiveCheckDrop);
    }

    public static final String formatInvalidStartLog(BlockPos pos, boolean inNucleus) {
        String reason = inNucleus ? "in the Nucleus" : "outside the area";
        return "Stone around " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + ": " + reason + ", not a start";
    }

    public static final String formatTooFewMineableLog(BlockPos pos, IntRef countRef) {
        return "Stone around " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + ": "
            + countRef.element + " of 50 blocks mineable, fewer than 6";
    }

    public static final String identityStoneAroundLog(String str) { return str; }
    public static final String identityFloorLog(String str) { return str; }

    public static final CharSequence formatCrossSectionCell(
        double centerX,
        double rightX,
        double centerZ,
        double rightZ,
        CachedBlockAccessor accessor,
        int baseY,
        int yOffset,
        int edgeStep,
        int cursor
    ) {
        return PowderTunnelProbeHelper.formatCrossSectionCell(
            centerX, rightX, centerZ, rightZ, accessor, baseY, yOffset, edgeStep, cursor
        );
    }

    public final Double distanceToFirstObstacleAhead(Vec3 forwardDir, Function1 isBlockedCallback) {
        return PowderTunnelGeometryHelper.distanceToFirstObstacleAhead(this, forwardDir, isBlockedCallback);
    }

    PowderTunnelScanner.SliceKind classifyTunnelSlice(
        CachedBlockAccessor accessor,
        Vec3 forwardDir,
        Vec3 rightDir,
        Vec3 origin,
        int step,
        Function1 inBiomeCheck,
        StringBuilder reasonOut,
        int[] blockingCountOut,
        boolean checkStepChange
    ) {
        return PowderTunnelScannerTasks.classifyTunnelSlice(
            this, accessor, forwardDir, rightDir, origin, step, inBiomeCheck, reasonOut, blockingCountOut, checkStepChange
        );
    }

    boolean isColumnBlockingForwardPath(int bx, int bz, Vec3 forwardDir) {
        return PowderTunnelGeometryHelper.isColumnBlockingForwardPath(bx, bz, forwardDir);
    }

    boolean isStructureBlock(BlockState blockState) {
        return PowderTunnelGeometryHelper.isStructureBlock(this, blockState);
    }

    public final PowderTunnelScanner.MiningSpot findNearestMiningSpot(BlockPos pos, Function1 isAvailable, Function1 inBiomeCheck) {
        return PowderTunnelScannerTasks.findNearestMiningSpot(this, pos, isAvailable, inBiomeCheck);
    }

    public final List collectTunnelFaceBlocks(Vec3 forwardDir, double tunnelWidth, Vec3 laneOrigin) {
        return PowderTunnelGeometryHelper.collectTunnelFaceBlocks(this, forwardDir, tunnelWidth, laneOrigin);
    }

    boolean isStepUpHalfBlock(BlockState blockState, int bx, int by, int bz) {
        VoxelShape shape = blockState.getCollisionShape(MinecraftAccessor.getLevel(), new BlockPos(bx, by, bz));
        return !shape.isEmpty() && shape.max(Axis.Y) <= 0.5;
    }

    public final void markServerRefusedBlock(BlockPos pos) {
        refusedChunkCells.add(this.packRefusedCellKey(pos.getX(), pos.getY(), pos.getZ()));
    }

    boolean isStandableMiningSpot(CachedBlockAccessor accessor, BlockPos pos) {
        return PowderTunnelGeometryHelper.isStandableMiningSpot(accessor, pos);
    }

    public final double measureLocalMineableDensity(BlockPos pos, Function1 inBiomeCheck) {
        return PowderTunnelGeometryHelper.measureLocalMineableDensity(this, pos, inBiomeCheck);
    }

    public final boolean isBlockInForwardCorridor(BlockPos pos, Vec3 forwardDir) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        int dy = pos.getY() - player.blockPosition().getY();
        return dy >= 0 && dy < 2 && this.isColumnBlockingForwardPath(pos.getX(), pos.getZ(), forwardDir);
    }

    public final PowderTunnelScanner.TunnelProbe probeTunnelAhead(double headingYaw, Function1 inBiomeCheck) {
        return PowderTunnelProbeHelper.probeTunnelAhead(this, headingYaw, inBiomeCheck);
    }

    List getSearchRingOffsets() {
        return (List) SPOT_SEARCH_RING_OFFSETS.getValue();
    }

    public final boolean isHardstoneOrOre(BlockState blockState) {
        return PowderTunnelGeometryHelper.isHardstoneOrOre(this, blockState);
    }

    boolean isInRefusedCell(int bx, int by, int bz) {
        return !refusedChunkCells.isEmpty() && refusedChunkCells.contains(this.packRefusedCellKey(bx, by, bz));
    }

    public final List findIntersectingBodyObstacles(Vec3 moveDir) {
        return PowderTunnelGeometryHelper.findIntersectingBodyObstacles(this, moveDir);
    }

    public final List renderTunnelAsciiPreview(Vec3 forwardDir, double tunnelWidth, Vec3 laneOrigin) {
        return PowderTunnelProbeHelper.renderTunnelAsciiPreview(forwardDir, tunnelWidth, laneOrigin);
    }

    String getBlockPath(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    public final void setHardstoneOnlyMode(boolean flag) {
        hardstoneOnlyMode = flag;
    }

    BlockPos findDigDownTarget(CachedBlockAccessor accessor, BlockPos pos) {
        return PowderTunnelGeometryHelper.findDigDownTarget(this, accessor, pos);
    }

    public final PowderTunnelScanner.TunnelCandidate findBestTunnelFromPos(
        BlockPos pos, List recentHeadings, boolean checkBiome, Function1 inBiomeCheck
    ) {
        return PowderTunnelScannerTasks.findBestTunnelFromPos(this, pos, recentHeadings, checkBiome, inBiomeCheck);
    }

    long packRefusedCellKey(int bx, int by, int bz) {
        return BlockPos.asLong(Math.floorDiv(bx, 4), Math.floorDiv(by, 4), Math.floorDiv(bz, 4));
    }

    public final PowderTunnelScanner.ForwardHazard detectHazardAhead(Vec3 forwardDir, boolean checkLava, boolean checkDrop) {
        return PowderTunnelScannerTasks.detectHazardAhead(this, forwardDir, checkLava, checkDrop);
    }

    Sequence yawOffsetSequence() {
        return PowderTunnelProbeHelper.yawOffsetSequence();
    }

    public final PowderTunnelScanner.TunnelCandidate scanBestTunnelHeading(
        double baseYaw, List recentHeadings, Function1 penaltyLookup, Function1 inBiomeCheck
    ) {
        return PowderTunnelProbeHelper.scanBestTunnelHeading(this, baseYaw, recentHeadings, penaltyLookup, inBiomeCheck);
    }

    public final boolean isRefusedBlock(BlockPos pos) {
        return this.isInRefusedCell(pos.getX(), pos.getY(), pos.getZ());
    }

    boolean hasRefusedCellNearby(int bx, int bz, int minY, int maxY) {
        return PowderTunnelGeometryHelper.hasRefusedCellNearby(bx, bz, minY, maxY);
    }

    public final BlockPos findNearestChestAhead(Vec3 forwardDir, double maxRange) {
        return PowderTunnelGeometryHelper.findNearestChestAhead(this, forwardDir, maxRange);
    }

    void logTunnelScanResults(
        Vec3 origin, double baseYaw, List debugEntries, PowderTunnelScanner.TunnelCandidate bestCandidate, String note
    ) {
        PowderTunnelProbeHelper.logTunnelScanResults(origin, baseYaw, debugEntries, bestCandidate, note);
    }

    Double axisEntryTime(double delta, double dirComponent, double halfExtent) {
        return PowderTunnelGeometryHelper.axisEntryTime(delta, dirComponent, halfExtent);
    }

    public final void clearRefusedCells() {
        refusedChunkCells.clear();
    }

    PowderTunnelScanner.TunnelCandidate measureTunnelHeading(
        CachedBlockAccessor accessor, double headingYaw, Vec3 origin, Function1 inBiomeCheck, StringBuilder traceOut
    ) {
        return PowderTunnelProbeHelper.measureTunnelHeading(this, accessor, headingYaw, origin, inBiomeCheck, traceOut);
    }

    boolean collidesWithBox(BlockState blockState, Level level, BlockPos pos, AABB bounds) {
        return PowderTunnelGeometryHelper.collidesWithBox(blockState, level, pos, bounds);
    }

    boolean isVoidDropColumn(CachedBlockAccessor accessor, int bx, int baseY, int bz) {
        return PowderTunnelGeometryHelper.isVoidDropColumn(accessor, bx, baseY, bz);
    }

    public final boolean isColumnTraversable(int bx, int baseY, int bz, Function1 canMine) {
        return PowderTunnelGeometryHelper.isColumnTraversable(this, bx, baseY, bz, canMine);
    }

    public final boolean isMineableBlock(BlockState blockState) {
        return PowderTunnelGeometryHelper.isMineableBlock(this, blockState);
    }

    public final Vec3 yawToHorizontalDirection(double yaw) {
        return new Rotation(yaw, 0.0).getPosition();
    }

    public final BlockPos findDigDownFloorBlock(Double headingYaw) {
        return PowderTunnelScannerTasks.findDigDownFloorBlock(this, headingYaw);
    }

    public final PowderTunnelScanner.StepDirection detectStepChangeAhead(Vec3 forwardDir) {
        return PowderTunnelScannerTasks.detectStepChangeAhead(this, forwardDir);
    }

    public final double directionToYaw(double dx, double dz) {
        return Math.toDegrees(Math.atan2(-dx, dz));
    }

    public record FaceBlock(BlockPos pos, double along) {

        public BlockPos getPos() {
            return this.pos;
        }

        public double getAlong() {
            return this.along;
        }
    }

    public record TunnelCandidate(double yaw, int gap, int depth) {

        public double getYaw() {
            return this.yaw;
        }

        public int getGap() {
            return this.gap;
        }

        public int getDepth() {
            return this.depth;
        }

        @Override
        public String toString() {
            return PowderMacroLogger.INSTANCE.resolveTextAlt(this.yaw) + " (gap " + this.gap + ", depth " + this.depth + ")";
        }
    }

    public static final class TunnelProbe {

        public final double yaw;
        public final int gap;
        public final int stoneDepth;
        public final String stopReason;
        public final boolean hitStructure;
        public final Integer stopDistance;
        public final int blockingBlockCount;
        public final int openRunAfterStop;
        public final boolean hitVoid;

        public TunnelProbe(
            double yaw,
            int gap,
            int stoneDepth,
            String stopReason,
            boolean hitStructure,
            Integer stopDistance,
            int blockingBlockCount,
            int openRunAfterStop,
            boolean hitVoid
        ) {
            this.yaw = yaw;
            this.gap = gap;
            this.stoneDepth = stoneDepth;
            this.stopReason = stopReason;
            this.hitStructure = hitStructure;
            this.stopDistance = stopDistance;
            this.blockingBlockCount = blockingBlockCount;
            this.openRunAfterStop = openRunAfterStop;
            this.hitVoid = hitVoid;
        }

        public TunnelProbe(
            double yaw,
            int gap,
            int stoneDepth,
            String stopReason,
            boolean hitStructure,
            Integer stopDistance,
            int blockingBlockCount,
            int openRunAfterStop,
            boolean hitVoid,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(
                yaw,
                gap,
                stoneDepth,
                stopReason,
                (mask & 16) == 0 && hitStructure,
                maskStopDistance(mask, stopDistance),
                maskInt(mask, 64, blockingBlockCount),
                maskInt(mask, 128, openRunAfterStop),
                (mask & 256) == 0 && hitVoid
            );
        }

        private static Integer maskStopDistance(int mask, Integer stopDistance) {
            return (mask & 32) != 0 ? null : stopDistance;
        }

        private static int maskInt(int mask, int bit, int value) {
            return (mask & bit) != 0 ? 0 : value;
        }

        public TunnelProbe(double yaw, int gap, int stoneDepth, String stopReason) {
            this(yaw, gap, stoneDepth, stopReason, false, null, 0, 0, false, 496, null);
        }

        public final double getYaw() { return this.yaw; }
        public final String getStopReason() { return this.stopReason; }
        public final boolean isHitStructure() { return this.hitStructure; }
        public final Integer getStopDistance() { return this.stopDistance; }
        public final int getBlockingBlockCount() { return this.blockingBlockCount; }
        public final int getOpenRunAfterStop() { return this.openRunAfterStop; }
        public final boolean isHitVoid() { return this.hitVoid; }
        public final int getTotalReach() { return this.gap + this.stoneDepth; }
        public final boolean isClear() { return this.stopReason == null; }

        @Override
        public String toString() {
            String heading = PowderMacroLogger.INSTANCE.resolveTextAlt(this.yaw);
            String status = this.isClear() ? "clear for 14 blocks" : String.valueOf(this.stopReason);
            return heading + ": " + status + " (gap " + this.gap + ", stone " + this.stoneDepth + ")";
        }

        @Override
        public int hashCode() {
            int hash = Double.hashCode(this.yaw);
            hash = hash * 31 + Integer.hashCode(this.gap);
            hash = hash * 31 + Integer.hashCode(this.stoneDepth);
            hash = hash * 31 + (this.stopReason == null ? 0 : this.stopReason.hashCode());
            hash = hash * 31 + Boolean.hashCode(this.hitStructure);
            hash = hash * 31 + (this.stopDistance == null ? 0 : this.stopDistance.hashCode());
            hash = hash * 31 + Integer.hashCode(this.blockingBlockCount);
            hash = hash * 31 + Integer.hashCode(this.openRunAfterStop);
            return hash * 31 + Boolean.hashCode(this.hitVoid);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof TunnelProbe probe)) {
                return false;
            }
            return Double.compare(this.yaw, probe.yaw) == 0
                && this.gap == probe.gap
                && this.stoneDepth == probe.stoneDepth
                && Objects.equals(this.stopReason, probe.stopReason)
                && this.hitStructure == probe.hitStructure
                && Objects.equals(this.stopDistance, probe.stopDistance)
                && this.blockingBlockCount == probe.blockingBlockCount
                && this.openRunAfterStop == probe.openRunAfterStop
                && this.hitVoid == probe.hitVoid;
        }
    }

    public enum StepDirection {
        UP,
        DOWN;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum SliceKind {
        STONE('S'),
        OPEN('O'),
        BLOCKED('B'),
        VOID('V');

        public final char symbol;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        SliceKind(char symbol) {
            this.symbol = symbol;
        }

        public final char getSymbol() { return this.symbol; }
        public final boolean isOpenOrVoid() { return this == OPEN || this == VOID; }
    }

    public static final class MiningSpot {

        public final BlockPos feet;
        public final TunnelCandidate tunnel;
        public final boolean dig;

        public MiningSpot(BlockPos feet, TunnelCandidate tunnel, boolean dig) {
            this.feet = feet;
            this.tunnel = tunnel;
            this.dig = dig;
        }

        public final BlockPos getFeet() { return this.feet; }
        public final TunnelCandidate getTunnel() { return this.tunnel; }
        public final boolean isDig() { return this.dig; }

        @Override
        public String toString() {
            return "MiningSpot(feet=" + this.feet + ", tunnel=" + this.tunnel + ", dig=" + this.dig + ")";
        }

        @Override
        public int hashCode() {
            int hash = this.feet.hashCode();
            hash = hash * 31 + this.tunnel.hashCode();
            return hash * 31 + Boolean.hashCode(this.dig);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MiningSpot spot)) {
                return false;
            }
            return Objects.equals(this.feet, spot.feet)
                && Objects.equals(this.tunnel, spot.tunnel)
                && this.dig == spot.dig;
        }
    }

    public enum ForwardHazard {
        LAVA("Lava"),
        DROP("A drop");

        public final String label;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        ForwardHazard(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return this.label;
        }
    }
}
