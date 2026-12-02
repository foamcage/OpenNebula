package zip.nebula.client.feature.dungeonsolvers.puzzle.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonsolvers.puzzle.CreeperBeamSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowBallisticsSolver;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.CreeperBeamSupport.BeamPair;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class CreeperBeamAutoShooter extends ShortbowEtherwarpSolver {
    private static final float FIRST_HIT_PITCH = 1.3968254F;
    private static final float SECOND_HIT_PITCH = 2.0F;
    private static final float SOUND_PITCH_TOLERANCE = 0.01F;

    private final DungeonRoom room;
    private final List<BlockPos> worldPlatformSpots;
    private BeamPair currentPair;
    private BlockPos firstHitPos;

    public CreeperBeamAutoShooter(DungeonRoom room, RoomTransform roomTransform) {
        this.room = room;
        List<BlockPos> spots = new ArrayList<>(CreeperBeamSupport.PLATFORM_LOCAL_SPOTS.size());
        for (BlockPos localSpot : CreeperBeamSupport.PLATFORM_LOCAL_SPOTS) {
            spots.add(roomTransform.localToWorldPos(localSpot));
        }
        this.worldPlatformSpots = spots;
    }

    @Override
    public void logDebugMessage(String message) {
        CreeperBeamSolverFeature.INSTANCE.onAutoBeamAborted(message);
    }

    @Override
    public boolean isAutoModeEnabled() {
        return CreeperBeamSolverFeature.INSTANCE.getAutoModeValue() == 0;
    }

    @Override
    public double getAimSpeed() {
        return CreeperBeamSolverFeature.INSTANCE.getRotationMultiplierValue();
    }

    @Override
    public int getSwapDelayMs() {
        return CreeperBeamSolverFeature.INSTANCE.getShotDelayMs();
    }

    @Override
    public int getShootDelayMs() {
        return CreeperBeamSolverFeature.INSTANCE.getRetryDelayMs();
    }

    @Override
    public Object getCurrentTargetKey() {
        return new Triple<>(this.currentPair, this.firstHitPos, CreeperBeamSolverFeature.INSTANCE.collectSeaLanternSet());
    }

    public void updateAutoShooter() {
        BeamPair pair = this.currentPair;
        if (pair == null) {
            return;
        }
        if (this.isPrismarine(pair.getFirst()) && this.isPrismarine(pair.getSecond())) {
            this.markCurrentPairCompleted();
        } else if (!CreeperBeamSolverFeature.getActiveItems().contains(pair)) {
            CreeperBeamSolverFeature.INSTANCE.onAutoBeamAborted("The active beam blocks are no longer available");
        }
    }

    @Override
    public boolean isTargetValid(Object targetKey) {
        BlockPos pos = (BlockPos) targetKey;
        for (BeamPair completed : CreeperBeamSolverFeature.getCompletedPairs()) {
            if (completed.containsEndpoint(pos)) {
                return true;
            }
        }
        BeamPair pair = this.currentPair;
        if (pair == null || !this.isPrismarine(pos)) {
            return false;
        }
        return this.firstHitPos != null
            || Objects.equals(WorldUtils.getLoadedBlockState(pair.otherEndpoint(pos)).getBlock(), Blocks.SEA_LANTERN);
    }

    @Override
    public void onTargetShot(Object targetKey) {
        BeamPair pair = this.currentPair;
        if (pair == null || !pair.containsEndpoint(targetKey)) {
            return;
        }
        if (this.firstHitPos == null) {
            this.firstHitPos = (BlockPos) targetKey;
        } else if (!Objects.equals(targetKey, this.firstHitPos)) {
            this.markCurrentPairCompleted();
        }
    }

    @Override
    public boolean shouldWaitBeforeShot(Set pendingSet, SolverAction.ShootAction shootAction) {
        BeamPair pair = this.currentPair;
        if (pair == null || this.firstHitPos != null) {
            return false;
        }
        Object inFlight = CollectionsKt.singleOrNull(pendingSet);
        if (!(inFlight instanceof BlockPos inFlightPos)) {
            return false;
        }
        return pair.containsEndpoint(inFlightPos)
            && Objects.equals(shootAction.getTargetKey(), pair.otherEndpoint(inFlightPos));
    }

    public void handleSoundPacket(ClientboundSoundPacket packet) {
        if (!Objects.equals(packet.getSound().value().location().toString(), "minecraft:entity.elder_guardian.hurt")) {
            return;
        }
        BeamPair pair = this.currentPair;
        if (pair == null) {
            return;
        }
        BlockPos soundPos = BlockPos.containing(packet.getX(), packet.getY(), packet.getZ());
        if (!pair.containsEndpoint(soundPos)) {
            return;
        }
        float expectedPitch = this.firstHitPos == null ? FIRST_HIT_PITCH : SECOND_HIT_PITCH;
        if (Math.abs(packet.getPitch() - expectedPitch) < SOUND_PITCH_TOLERANCE) {
            this.markTargetCompleted(soundPos);
        }
    }

    @Override
    public SolverAction selectNextTarget(Vec3 playerPos, Set excludedTargets) {
        TargetPairSelection selection = this.selectPairAndHitState(excludedTargets);
        if (selection == null) {
            return null;
        }
        BowStats bowStats = this.getHeldBowType();
        if (bowStats == null) {
            return new SolverAction.AbortAction("No shortbow in your hotbar");
        }
        Set<BlockPos> forbiddenLanterns = this.computeForbiddenLanterns(excludedTargets);
        List<BlockPos> targetBlocks = selection.alreadyHit() == null
            ? List.of(selection.pair().getFirst(), selection.pair().getSecond())
            : List.of(selection.pair().otherEndpoint(selection.alreadyHit()));

        if (this.isStandingOnAnyPlatform(playerPos)) {
            Vec3 standingEye = playerPos.add(0.0, 1.62, 0.0);
            for (BlockPos targetBlock : targetBlocks) {
                SolverAction.ShootAction shot = this.buildShootAction(standingEye, targetBlock, forbiddenLanterns, bowStats);
                if (shot != null) {
                    return shot;
                }
            }
        }
        return this.findPlatformEtherwarpAction(playerPos, targetBlocks, forbiddenLanterns, bowStats);
    }

    private record TargetPairSelection(BeamPair pair, BlockPos alreadyHit) {
    }

    private TargetPairSelection selectPairAndHitState(Set<?> excludedTargets) {
        BeamPair pair = this.currentPair;
        BlockPos hitEndpoint = this.firstHitPos;
        BeamPair fullyInFlightPair = null;
        if (pair != null) {
            Set<BlockPos> covered = new LinkedHashSet<>();
            if (hitEndpoint != null) {
                covered.add(hitEndpoint);
            }
            for (Object excluded : excludedTargets) {
                if (excluded instanceof BlockPos pos && pair.containsEndpoint(pos)) {
                    covered.add(pos);
                }
            }
            if (covered.contains(pair.getFirst()) && covered.contains(pair.getSecond())) {
                fullyInFlightPair = pair;
                pair = null;
                hitEndpoint = null;
            } else {
                hitEndpoint = CollectionsKt.firstOrNull(covered);
            }
        }
        if (pair == null) {
            pair = this.findNextFreshPair(fullyInFlightPair);
            if (pair == null) {
                return null;
            }
            if (excludedTargets.isEmpty()) {
                this.currentPair = pair;
            }
        }
        return new TargetPairSelection(pair, hitEndpoint);
    }

    private BeamPair findNextFreshPair(BeamPair skipPair) {
        Set<BeamPair> completed = CreeperBeamSolverFeature.getCompletedPairs();
        for (BeamPair candidate : CreeperBeamSolverFeature.getActiveItems()) {
            if (!completed.contains(candidate)
                && !Objects.equals(candidate, skipPair)
                && Objects.equals(WorldUtils.getLoadedBlockState(candidate.getFirst()).getBlock(), Blocks.SEA_LANTERN)
                && Objects.equals(WorldUtils.getLoadedBlockState(candidate.getSecond()).getBlock(), Blocks.SEA_LANTERN)) {
                return candidate;
            }
        }
        return null;
    }

    private Set<BlockPos> computeForbiddenLanterns(Set<?> excludedTargets) {
        Set<BlockPos> excludedBlocks = new LinkedHashSet<>();
        for (Object item : excludedTargets) {
            if (item instanceof BlockPos pos) {
                excludedBlocks.add(pos);
            }
        }
        return SetsKt.minus(CreeperBeamSolverFeature.INSTANCE.collectSeaLanternSet(), excludedBlocks);
    }

    private boolean isStandingOnAnyPlatform(Vec3 playerPos) {
        for (BlockPos spot : this.worldPlatformSpots) {
            if (ShortbowEtherwarpSolver.COMPANION.isStandingOnBlock(playerPos, spot)) {
                return true;
            }
        }
        return false;
    }

    private SolverAction findPlatformEtherwarpAction(
        Vec3 playerPos,
        List<BlockPos> targetBlocks,
        Set<BlockPos> forbiddenLanterns,
        BowStats bowStats
    ) {
        Vec3 warpEye = playerPos.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), playerPos), 0.0);
        List<BlockPos> candidateSpots = new ArrayList<>();
        for (BlockPos spot : this.worldPlatformSpots) {
            if (!ShortbowEtherwarpSolver.COMPANION.isStandingOnBlock(playerPos, spot)
                && !WorldUtils.getLoadedBlockState(spot).isAir()) {
                candidateSpots.add(spot);
            }
        }
        candidateSpots.sort(Comparator.comparingDouble(spot -> playerPos.distanceToSqr(WorldUtils.centerOf(spot))));

        for (BlockPos targetBlock : targetBlocks) {
            for (BlockPos spot : candidateSpots) {
                Vec3 spotStandingEye = WorldUtils.offsetFromCorner(spot, 0.5, 2.62, 0.5);
                if (this.resolveAimRotation(spotStandingEye, targetBlock, forbiddenLanterns, bowStats) == null) {
                    continue;
                }
                Rotation warpRotation = Rotation.Companion.applyWithDefaults(
                    Rotation.COMPANION, spot, warpEye, false, 0.0, 0.0F, 28, null
                );
                if (warpRotation != null) {
                    return new SolverAction.EtherwarpAction(spot, warpRotation);
                }
            }
        }
        return new SolverAction.AbortAction("No platform spot to etherwarp to has a clear shot");
    }

    private SolverAction.ShootAction buildShootAction(
        Vec3 eyePos,
        BlockPos targetBlock,
        Set<BlockPos> forbiddenLanterns,
        BowStats bowStats
    ) {
        Rotation aim = this.resolveAimRotation(eyePos, targetBlock, forbiddenLanterns, bowStats);
        if (aim == null) {
            return null;
        }
        double distance = eyePos.distanceTo(WorldUtils.centerOf(targetBlock));
        return new SolverAction.ShootAction(
            targetBlock,
            aim,
            distance,
            (vec, rot) -> this.canHitBlockCleanly((Vec3) vec, (Rotation) rot, targetBlock)
        );
    }

    private boolean canHitBlockCleanly(Vec3 eyePos, Rotation rotation, BlockPos targetBlock) {
        BowStats bowStats = this.getHeldBowType();
        if (bowStats == null) {
            return false;
        }
        return ShortbowBallisticsSolver.INSTANCE.canPosition(
            eyePos,
            rotation,
            bowStats,
            this.buildBallisticsQuery(targetBlock, CreeperBeamSolverFeature.INSTANCE.collectSeaLanternSet())
        );
    }

    private Rotation resolveAimRotation(
        Vec3 eyePos,
        BlockPos targetBlock,
        Set<BlockPos> forbiddenLanterns,
        BowStats bowStats
    ) {
        Vec3 center = WorldUtils.centerOf(targetBlock);
        List<Vec3> samplePoints = new ArrayList<>(CreeperBeamSupport.AIM_SAMPLE_OFFSETS.size());
        for (Vec3 offset : CreeperBeamSupport.AIM_SAMPLE_OFFSETS) {
            samplePoints.add(center.add(offset));
        }
        return ShortbowBallisticsSolver.INSTANCE.resolveRotation(
            eyePos, samplePoints, bowStats, this.buildBallisticsQuery(targetBlock, forbiddenLanterns)
        );
    }

    private ShortbowBallisticsSolver.BallisticsQuery buildBallisticsQuery(BlockPos targetBlock, Set<BlockPos> trackedLanterns) {
        AABB roomBounds = new AABB(
            (double) this.room.getGridX() - 15.0,
            MinecraftAccessor.getLevel().getMinY(),
            (double) this.room.getGridZ() - 15.0,
            (double) this.room.getGridX() + 17.0,
            (double) MinecraftAccessor.getLevel().getMaxY() + 1.0,
            (double) this.room.getGridZ() + 17.0
        );
        List<AABB> creeperBoxes = new ArrayList<>();
        for (Object obj : SequencesKt.toList(MobHeadTextureUtil.resolveSequenceForBounds(roomBounds))) {
            if (obj instanceof Creeper creeper && creeper.isAlive()) {
                creeperBoxes.add(creeper.getBoundingBox());
            }
        }
        Function1 inRoomBounds = vec -> CreeperBeamSupport.isInsideRoomBounds(this.room, (Vec3) vec);
        Function1 hitsTargetBlock = hit -> Objects.equals(((BowTrajectorySolver.MultiTargetHit) hit).getHitBlock(), targetBlock);
        Function1 hitsAnyTrackedLantern = hit -> CollectionsKt.contains(trackedLanterns, ((BowTrajectorySolver.MultiTargetHit) hit).getHitBlock());
        return new ShortbowBallisticsSolver.BallisticsQuery(creeperBoxes, inRoomBounds, hitsTargetBlock, hitsAnyTrackedLantern);
    }

    private boolean isPrismarine(BlockPos pos) {
        return Objects.equals(WorldUtils.getLoadedBlockState(pos).getBlock(), Blocks.PRISMARINE);
    }

    private void markCurrentPairCompleted() {
        if (this.currentPair != null) {
            CreeperBeamSolverFeature.getCompletedPairs().add(this.currentPair);
        }
        this.currentPair = null;
        this.firstHitPos = null;
    }
}
