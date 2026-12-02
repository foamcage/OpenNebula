package zip.nebula.client.feature.mining.mineshaft.nav;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftLootCounter;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionState;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.BlockArea;
import zip.nebula.client.util.world.BlockPosCodec;
import zip.nebula.client.util.world.CachedBlockAccessor;

@SuppressWarnings({"rawtypes", "unchecked"})
final class MineshaftLeapSimulationHelper {

    private static final MutableBlockPos SCRATCH_BLOCK_POS = new MutableBlockPos();

    private MineshaftLeapSimulationHelper() {
    }

    static PlayerPhysicsSimulator createPlayerSimulator() {
        PlayerPhysicsSimulator sim = new PlayerPhysicsSimulator(
                MinecraftAccessor.getLevel(),
                MinecraftAccessor.getPlayer());
        sim.applyPlayer(MinecraftAccessor.getPlayer());
        MineshaftLeapPlanner.Companion.processContext(MineshaftLeapPlanner.COMPANION, sim);
        return sim;
    }

    static MineshaftPathScore simulateFromPlayer(
            double yaw,
            double verticalVelocity,
            boolean jumpBeforeLeap,
            int startOffset) {
        return simulateWithSteps(
                createPlayerSimulator(),
                yaw,
                verticalVelocity,
                jumpBeforeLeap,
                3,
                startOffset);
    }

    static MineshaftPathScore simulateWithSteps(
            PlayerPhysicsSimulator sim,
            double yaw,
            double verticalVelocity,
            boolean jumpBeforeLeap,
            int stepCount,
            int startOffset) {
        Iterator it = MineshaftGeometryHelper.INSTANCE.resolveItems(jumpBeforeLeap, stepCount).iterator();
        int index = 0;
        while (it.hasNext()) {
            int currentIdx = index++;
            boolean jumping = (Boolean) it.next();
            if (currentIdx >= startOffset) {
                sim.setExtendedEnabled(jumping);
                sim.processTargetExtended();
                if (isInvalidSimulatorState(sim) || (currentIdx == 0 && !sim.isEnabled())) {
                    return null;
                }
            }
        }
        sim.setExtendedEnabled(false);
        ShaftPoint velocityVec = MineshaftGeometryHelper.INSTANCE.createWaypointSpot(yaw, verticalVelocity);
        sim.setSecondaryPosition(MineshaftVectorUtil.toVec3(velocityVec));
        return simulateLandingArc(sim);
    }

    static MineshaftPathScore simulateLandingArc(PlayerPhysicsSimulator sim) {
        double peakY = sim.getDistanceAlternate();
        int firstGroundTick = 0;
        ShaftPoint firstGroundPoint = null;
        boolean stayedNearLanding = true;
        int settleTick = 100;
        for (int tick = 1; tick < 101; tick++) {
            sim.processTargetExtended();
            peakY = Math.max(peakY, sim.getDistanceAlternate());
            if (isInvalidSimulatorState(sim)) {
                return null;
            }
            if (firstGroundPoint == null && sim.isEnabled()) {
                firstGroundTick = tick;
                firstGroundPoint = new ShaftPoint(
                        sim.getDistanceSecondary(),
                        sim.getDistanceAlternate(),
                        sim.getDistanceInternal());
            } else if (firstGroundPoint != null
                    && (!sim.isEnabled() || Math.abs(sim.getDistanceAlternate() - firstGroundPoint.getY()) > 0.6)) {
                stayedNearLanding = false;
            }
            if (firstGroundPoint != null && sim.getSecondaryPosition().horizontalDistanceSqr() < 9.0E-6) {
                settleTick = tick;
                break;
            }
        }
        if (firstGroundPoint == null) {
            return null;
        }
        ShaftPoint finalPoint = new ShaftPoint(
                sim.getDistanceSecondary(),
                sim.getDistanceAlternate(),
                sim.getDistanceInternal());
        return new MineshaftPathScore(
                finalPoint,
                firstGroundTick,
                peakY - sim.getDistanceAlternate(),
                settleTick,
                stayedNearLanding,
                firstGroundPoint);
    }

    private static boolean isInvalidSimulatorState(PlayerPhysicsSimulator sim) {
        return sim.getActiveEnabledComponent()
                || sim.isStateSecondary()
                || !MinecraftAccessor.getLevel().hasChunkAt(BlockPos.containing(sim.getPosition()));
    }

    static MineshaftSessionState getOrBuildVoxelGrid(MineshaftLootCounter lootCounter, long budgetNanos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        MineshaftCode code = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getCode();
        if (code == null && lootCounter.getClientClass() == null) {
            return null;
        }
        MineshaftSessionState sessionState = lootCounter.getClientClass();
        if (sessionState == null) {
            sessionState = initializeSessionState(level, lootCounter);
        }
        if (sessionState.isState()) {
            return sessionState;
        }
        MineshaftSessionState targetState = sessionState;
        CachedBlockAccessor accessor = new CachedBlockAccessor(level);
        Function3 classifier = (x, y, z) -> classifyBlockVoxel(
                targetState,
                accessor,
                KotlinReflectBridge.unboxInt(x),
                KotlinReflectBridge.unboxInt(y),
                KotlinReflectBridge.unboxInt(z));
        targetState.isTimestamp(budgetNanos, classifier);
        return targetState;
    }

    private static MineshaftSessionState initializeSessionState(
            ClientLevel level,
            MineshaftLootCounter lootCounter) {
        MineshaftSessionState created = new MineshaftSessionState();
        lootCounter.setClientClass(created);
        BlockArea area = MineshaftBounds.INSTANCE.getPADDED_AREA();
        int minChunkX = area.getMinX() >> 4;
        int maxChunkX = area.getMaxX() >> 4;
        int minChunkZ = area.getMinZ() >> 4;
        int maxChunkZ = area.getMaxZ() >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    lootCounter.getSeenSet().add(BlockPosCodec.INSTANCE.resolveTimestamp(cx, 0, cz));
                }
            }
        }
        return created;
    }

    private static PathBlockInfo classifyBlockVoxel(
            MineshaftSessionState sessionState,
            CachedBlockAccessor accessor,
            int x,
            int y,
            int z) {
        return sessionState.getFossilScanner().getOrParseShape(accessor.getBlockState(x, y, z));
    }

    static void syncNextLoadedChunk(MineshaftLootCounter lootCounter) {
        MineshaftSessionState sessionState = lootCounter.getClientClass();
        if (sessionState == null || lootCounter.getSeenSet().isEmpty()) {
            return;
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        Long loadedKey = findFirstLoadedChunkKey(level, lootCounter.getSeenSet());
        if (loadedKey == null) {
            return;
        }
        lootCounter.getSeenSet().remove(loadedKey.longValue());
        syncLoadedChunkBlocks(level, sessionState, loadedKey);
    }

    private static Long findFirstLoadedChunkKey(ClientLevel level, Iterable seenSet) {
        for (Object obj : seenSet) {
            long encoded = ((Number) obj).longValue();
            int chunkX = BlockPosCodec.INSTANCE.resolveCount(encoded);
            int chunkZ = BlockPosCodec.INSTANCE.resolveCountSecondary(encoded);
            if (level.hasChunk(chunkX, chunkZ)) {
                return encoded;
            }
        }
        return null;
    }

    private static void syncLoadedChunkBlocks(
            ClientLevel level,
            MineshaftSessionState sessionState,
            long encodedChunk) {
        BlockArea area = MineshaftBounds.INSTANCE.getPADDED_AREA();
        int chunkBaseX = BlockPosCodec.INSTANCE.resolveCount(encodedChunk) * 16;
        int chunkBaseZ = BlockPosCodec.INSTANCE.resolveCountSecondary(encodedChunk) * 16;
        int startX = Math.max(area.getMinX(), chunkBaseX);
        int endX = Math.min(area.getMaxX(), chunkBaseX + 15);
        int startZ = Math.max(area.getMinZ(), chunkBaseZ);
        int endZ = Math.min(area.getMaxZ(), chunkBaseZ + 15);
        for (int x = startX; x <= endX; x++) {
            for (int z = startZ; z <= endZ; z++) {
                syncVerticalColumn(level, sessionState, x, z, area.getMinY(), area.getMaxY());
            }
        }
    }

    private static void syncVerticalColumn(
            ClientLevel level,
            MineshaftSessionState sessionState,
            int x,
            int z,
            int minY,
            int maxY) {
        for (int y = minY; y <= maxY; y++) {
            BlockState blockState = level.getBlockState(SCRATCH_BLOCK_POS.set(x, y, z));
            PathBlockInfo parsed = sessionState.getFossilScanner().getOrParseShape(blockState);
            if (parsed != sessionState.getMineshaftMap().getNodeState(x, y, z)) {
                sessionState.processCount(x, y, z, blockState);
            }
        }
    }

    static final class PhysicsEvaluator implements MineshaftPathEvaluator {

        private final PlayerPhysicsSimulator baseSimulator;

        PhysicsEvaluator() {
            PlayerPhysicsSimulator sim = new PlayerPhysicsSimulator(
                    MinecraftAccessor.getLevel(),
                    MinecraftAccessor.getPlayer());
            sim.applyPlayer(MinecraftAccessor.getPlayer());
            this.baseSimulator = sim;
        }

        @Override
        public MineshaftPathScore evaluatePath(
                ShaftPoint launchSpot,
                double yaw,
                double verticalVelocity,
                boolean jumpBeforeLeap,
                int stepCount) {
            PlayerPhysicsSimulator copy = this.baseSimulator.getPositionPrimary();
            MineshaftLeapPlanner.Companion.processContext(MineshaftLeapPlanner.COMPANION, copy);
            copy.applyPosition(MineshaftVectorUtil.toVec3(launchSpot));
            copy.setSecondaryPosition(new Vec3(0.0, -0.0784, 0.0));
            copy.setEnabled(true);
            return simulateWithSteps(copy, yaw, verticalVelocity, jumpBeforeLeap, stepCount, 0);
        }
    }

    static final class RouteTravelTimeTable {

        final List waypoints;
        final double[] cumulativeWalkDistance;
        final double[] cumulativeClimbDistance;
        final double[] cumulativeDropDistance;

        RouteTravelTimeTable(List waypoints2, List climbFlags) {
            this.waypoints = waypoints2;
            int size = this.waypoints.size();
            this.cumulativeWalkDistance = new double[size];
            this.cumulativeClimbDistance = new double[size];
            this.cumulativeDropDistance = new double[size];
            for (int idx = 1; idx < size; idx++) {
                ShaftPoint prev = (ShaftPoint) this.waypoints.get(idx - 1);
                ShaftPoint curr = (ShaftPoint) this.waypoints.get(idx);
                double horizDist = prev.horizontalDistanceTo(curr);
                double deltaY = curr.getY() - prev.getY();
                boolean climbing = ((Boolean) climbFlags.get(idx - 1) || (Boolean) climbFlags.get(idx))
                        && Math.abs(deltaY) > horizDist;
                double stepWalk = climbing ? horizDist : prev.distanceTo(curr);
                this.cumulativeWalkDistance[idx] = this.cumulativeWalkDistance[idx - 1] + stepWalk;
                this.cumulativeClimbDistance[idx] = this.cumulativeClimbDistance[idx - 1]
                        + (climbing && deltaY > 0.0 ? deltaY : 0.0);
                this.cumulativeDropDistance[idx] = this.cumulativeDropDistance[idx - 1]
                        + (climbing && deltaY < 0.0 ? -deltaY : 0.0);
            }
        }

        double estimateRemainingSeconds(double walkSpeedBps, ShaftPoint currentPos) {
            if (this.waypoints.isEmpty()) {
                return 0.0;
            }
            int index = currentPos != null ? this.findNearestWaypointIndex(currentPos) : 0;
            int lastIndex = CollectionsKt.getLastIndex(this.waypoints);
            return (this.cumulativeWalkDistance[lastIndex] - this.cumulativeWalkDistance[index]) / walkSpeedBps
                    + (this.cumulativeClimbDistance[lastIndex] - this.cumulativeClimbDistance[index]) / 2.35
                    + (this.cumulativeDropDistance[lastIndex] - this.cumulativeDropDistance[index]) / 3.0;
        }

        double getCumulativeWalkDistanceAt(ShaftPoint currentPos) {
            return this.waypoints.isEmpty() ? 0.0 : this.cumulativeWalkDistance[this.findNearestWaypointIndex(currentPos)];
        }

        private int findNearestWaypointIndex(ShaftPoint target) {
            Iterator it = CollectionsKt.getIndices(this.waypoints).iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            int bestIdx = ((IntIterator) it).nextInt();
            double bestDist = ((ShaftPoint) this.waypoints.get(bestIdx)).distanceTo(target);
            while (it.hasNext()) {
                int candidateIdx = ((IntIterator) it).nextInt();
                double candidateDist = ((ShaftPoint) this.waypoints.get(candidateIdx)).distanceTo(target);
                if (Double.compare(bestDist, candidateDist) > 0) {
                    bestIdx = candidateIdx;
                    bestDist = candidateDist;
                }
            }
            return bestIdx;
        }
    }
}
