package zip.nebula.client.feature.foraging.hud;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.random.Random;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.foraging.ForagingBlock;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.TreeLogClusterScanner;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class ForagingTargetScorer {
    private static final double NEARBY_SCAN_RADIUS = 100.0;

    private ForagingTargetScorer() {
    }

    public static ConfigurableBlockSelector createBlockSelector(ForagingMacroFeature macro, boolean galateaOrHelix) {
        double maxDistance = galateaOrHelix ? 60.0 : 50.0;
        return new ConfigurableBlockSelector(
            maxDistance,
            SetsKt.setOf(macro.getForagingBlock()),
            (Function2<BlockPos, BlockState, Boolean>) macro::canHandleBlockPos,
            (Function2<BlockPos, BlockState, Double>) (pos, state) -> ForagingMacroFeature.computeDistance(macro, pos, state),
            (Function3<BlockPos, BlockPos, BlockState, Double>) (fromPos, toPos, state) ->
                ForagingMacroFeature.computeDistance(macro, fromPos, toPos, state)
        );
    }

    public static boolean canSelectBlock(ForagingBlock foragingBlock, Cache<Object, Object> ignoredCache, BlockPos pos) {
        if (ignoredCache.getIfPresent(pos) != null) {
            return false;
        }
        if (!foragingBlock.getSecondaryItems().isEmpty() && !intersectsAnyBounds(foragingBlock.getSecondaryItems(), pos)) {
            return false;
        }
        return !intersectsAnyBounds(foragingBlock.getPrimaryItems(), pos);
    }

    private static boolean intersectsAnyBounds(Iterable<?> boundsList, BlockPos pos) {
        for (Object item : boundsList) {
            AABB bounds = (AABB) item;
            if (bounds.intersects(pos)) {
                return true;
            }
        }
        return false;
    }

    public static Pair<BlockPos, ?> selectBestTreeClusterPair(
        ForagingMacroFeature macro,
        ConfigurableBlockSelector selector
    ) {
        macro.updateStateAux();
        if (selector == null) {
            return null;
        }
        BlockPos bestPos = selector.selectBestTarget();
        if (bestPos == null) {
            return null;
        }
        List<?> clusterLogs = TreeLogClusterScanner.computeItems(
            TreeLogClusterScanner.INSTANCE,
            bestPos,
            macro.getForagingBlock(),
            false,
            false,
            null,
            16,
            null
        );
        return new Pair<>(bestPos, CollectionsKt.toMutableSet((Iterable<?>) clusterLogs));
    }

    public static List<Player> scanNearbyOtherPlayers() {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        double halfExtent = NEARBY_SCAN_RADIUS + 1.0;
        AABB bounds = new AABB(
            eyePos.x - halfExtent,
            eyePos.y - halfExtent,
            eyePos.z - halfExtent,
            eyePos.x + halfExtent,
            eyePos.y + halfExtent,
            eyePos.z + halfExtent
        );
        Sequence<?> entities = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence<?> players = SequencesKt.filter(entities, ForagingMacroFeature.ConsumerCallbackPrimary.INSTANCE);
        Sequence<?> inRange = SequencesKt.filter(
            players,
            new ForagingMacroFeature.ConsumerCallback(eyePos, NEARBY_SCAN_RADIUS)
        );
        return (List<Player>) (List<?>) SequencesKt.toList(
            SequencesKt.filter(inRange, entity -> ForagingMacroFeature.matchesPlayer((Player) entity))
        );
    }

    public static boolean isEntityWithinDistance(Entity entity, Vec3 origin, double maxDistance) {
        return entity.position().distanceTo(origin) < maxDistance;
    }

    public static double computeVerticalAndAnglePenalty(ForagingBlock foragingBlock, BlockPos pos, float rotationAngle) {
        double cost = 0.0;
        BlockState aboveState = WorldUtils.getBlockStateOrCached(pos.above());
        BlockState belowState = WorldUtils.getBlockStateOrCached(pos.below());
        if (foragingBlock.matchesState(belowState)) {
            BlockState twoBelowState = WorldUtils.getBlockStateOrCached(pos.below(2));
            if (foragingBlock.matchesState(twoBelowState)) {
                cost += 30.0;
            } else if (!twoBelowState.isAir() && !(belowState.getBlock() instanceof LeavesBlock)) {
                cost -= 15.0;
            } else {
                cost += 10.0;
            }
        } else if (!foragingBlock.matchesState(aboveState)
            && !belowState.isAir()
            && !(belowState.getBlock() instanceof LeavesBlock)) {
            cost -= 15.0;
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        cost += (double) rotationAngle / 3.0;
        cost += WorldUtils.horizontalDistance(playerPos, WorldUtils.centerOf(pos)) * 2.0;
        return cost + Math.abs(playerPos.y - (double) pos.getY()) * 1.3;
    }

    public static double scoreTransitionTarget(
        ForagingMacroFeature macro,
        BlockPos fromPos,
        BlockPos toPos,
        List<?> nearbyPlayers
    ) {
        Vec3 toCenter = WorldUtils.centerOf(toPos);
        double playerDist = MinecraftAccessor.getPlayer().position().distanceTo(toCenter);
        Rotation toRot = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, toCenter, null, 2, null);
        Rotation fromRot = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            WorldUtils.centerOf(fromPos),
            null,
            2,
            null
        );
        float rotDelta = fromRot.computeDistance(toRot);
        double score = playerDist + macro.resolveDistanceForBlockPos(toPos, rotDelta);
        if (hasPlayerWithinRadiusSqr(nearbyPlayers, toCenter, 100.0)) {
            score += 1000.0;
        }
        return score;
    }

    public static double scoreInitialTarget(ForagingMacroFeature macro, BlockPos pos, List<?> nearbyPlayers) {
        Vec3 center = WorldUtils.centerOf(pos);
        double playerDist = MinecraftAccessor.getPlayer().position().distanceTo(center);
        Rotation targetRot = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, center, null, 2, null);
        Rotation eyeRot = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            MinecraftAccessor.getPlayer().getEyePosition(),
            null,
            2,
            null
        );
        float rotDelta = eyeRot.computeDistance(targetRot);
        double score = playerDist + macro.resolveDistanceForBlockPos(pos, rotDelta) + Random.Default.nextDouble(15.0);
        int closePlayers = countPlayersWithinRadiusSqr(nearbyPlayers, center, 36.0);
        int mediumPlayers = countPlayersWithinRadiusSqr(nearbyPlayers, center, 196.0);
        return score + (double) (closePlayers * 10) + (double) (mediumPlayers * 4);
    }

    private static boolean hasPlayerWithinRadiusSqr(List<?> players, Vec3 center, double radiusSqr) {
        for (Object item : players) {
            Player player = (Player) item;
            if (player.position().distanceToSqr(center) < radiusSqr) {
                return true;
            }
        }
        return false;
    }

    private static int countPlayersWithinRadiusSqr(List<?> players, Vec3 center, double radiusSqr) {
        int count = 0;
        for (Object item : players) {
            Player player = (Player) item;
            if (player.position().distanceToSqr(center) < radiusSqr) {
                count++;
            }
        }
        return count;
    }

    public static boolean isMatchingForagingSubArea(SkyBlockProfileTracker.Stage expectedStage, String expectedForest) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != expectedStage) {
            return false;
        }
        if (expectedForest == null) {
            return true;
        }
        String currentArea = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        if (Objects.equals(currentArea, expectedForest)) {
            return true;
        }
        if (Objects.equals(currentArea, "Foraging Camp") && Objects.equals(expectedForest, "Forest")) {
            return true;
        }
        if (Objects.equals(currentArea, "Viking Longhouse") && Objects.equals(expectedForest, "Spruce Woods")) {
            return true;
        }
        if (Objects.equals(currentArea, "Trials of Fire") && Objects.equals(expectedForest, "Dark Thicket")) {
            return true;
        }
        return Objects.equals(currentArea, "Melody's Plateau") && Objects.equals(expectedForest, "Savanna Woodland");
    }
}
