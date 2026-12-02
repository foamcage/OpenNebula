package zip.nebula.client.feature.hunting.shard;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
import zip.nebula.client.feature.hunting.HideonShardFeature;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.feature.miningqol.metaldetector.DivanTreasureNavigator;
import zip.nebula.client.mixins.world.MixinShulker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpPathConfig;
import zip.nebula.client.util.pathfinding.settings.WarpSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class HideonShardStateController {

    private HideonShardStateController() {
    }

    public record DecodedRoute(Map<BlockPos, BlockPos> spots, List<BlockPos> searchWaypoints) {
    }

    public static DecodedRoute decodeRoutePayload(String jsonPayload) {
        HideonShardFeature.SerializedAnchorList anchorList;
        try {
            anchorList = (HideonShardFeature.SerializedAnchorList) NebulaRuntime.getJSON().decodeFromString(
                HideonShardFeature.SerializedAnchorList.COMPANION.getSerializer(),
                jsonPayload
            );
        } catch (IllegalArgumentException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode Hideon route payload", ex);
            return null;
        }
        if (anchorList.getSearch().isEmpty()) {
            return null;
        }
        List<?> rawSpots = anchorList.getSpots();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(rawSpots.size()), 16);
        Map<BlockPos, BlockPos> spotMap = new LinkedHashMap<>(capacity);
        for (Object item : rawSpots) {
            List<?> coords = (List<?>) item;
            BlockPos spotPos = new BlockPos(
                ((Number) coords.get(0)).intValue(),
                ((Number) coords.get(1)).intValue(),
                ((Number) coords.get(2)).intValue()
            );
            BlockPos retreatPos = new BlockPos(
                ((Number) coords.get(3)).intValue(),
                ((Number) coords.get(4)).intValue(),
                ((Number) coords.get(5)).intValue()
            );
            spotMap.put(spotPos, retreatPos);
        }
        List<?> rawSearch = anchorList.getSearch();
        List<BlockPos> searchList = new ArrayList<>(rawSearch.size());
        for (Object item : rawSearch) {
            List<?> coords = (List<?>) item;
            searchList.add(
                new BlockPos(
                    ((Number) coords.get(0)).intValue(),
                    ((Number) coords.get(1)).intValue(),
                    ((Number) coords.get(2)).intValue()
                )
            );
        }
        return new DecodedRoute(spotMap, searchList);
    }

    public static List<Shulker> collectAliveShulkers() {
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), HideonShardFeature.ShulkerFilter.INSTANCE),
            shulker -> HideonShardFeature.canShulker((Shulker) shulker)
        );
        return SequencesKt.toList(filtered);
    }

    public static Entry<BlockPos, BlockPos> findClosestActiveSpot(
        Map<BlockPos, BlockPos> spotMap,
        Set<BlockPos> ignoredSpots,
        List<Shulker> shulkers,
        LocalPlayer player
    ) {
        Entry<BlockPos, BlockPos> bestEntry = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (Entry<BlockPos, BlockPos> candidate : spotMap.entrySet()) {
            BlockPos spotKey = candidate.getKey();
            if (!ignoredSpots.contains(spotKey) && findShulkerAtSpot(shulkers, spotKey) != null) {
                double distSq = player.distanceToSqr(WorldUtils.centerOf(spotKey));
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestEntry = candidate;
                }
            }
        }
        return bestEntry;
    }

    public static Shulker findShulkerAtSpot(List<Shulker> shulkers, BlockPos spotKey) {
        for (Shulker shulker : shulkers) {
            if (shulker.blockPosition().distSqr(spotKey) <= 4.0) {
                return shulker;
            }
        }
        return null;
    }

    public static int findClosestSearchIndex(List<BlockPos> waypoints, LocalPlayer player) {
        int bestIndex = 0;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (int index = 0; index < waypoints.size(); index++) {
            double distSq = waypoints.get(index).distToCenterSqr(player.position());
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                bestIndex = index;
            }
        }
        return bestIndex;
    }

    public static BlockPos sampleSearchEtherwarpAnchor(BlockPos waypoint) {
        List<BlockPos> candidates = new ArrayList<>();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            waypoint.getX() - 10,
            waypoint.getY() - 3,
            waypoint.getZ() - 10,
            waypoint.getX() + 10,
            waypoint.getY() + 5,
            waypoint.getZ() + 10,
            entry -> {
                BlockState state = entry.state;
                BlockPos pos = entry.pos;
                if (state.isRedstoneConductor(MinecraftAccessor.getLevel(), pos)
                    && state.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos)
                    && !state.is(BlockTags.LEAVES)
                    && !state.is(BlockTags.LOGS)
                    && WorldUtils.getBlockStateOrCached(pos.above()).isAir()
                    && WorldUtils.getBlockStateOrCached(pos.above(2)).isAir()
                    && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos)) {
                    candidates.add(entry.toImmutablePos());
                }
            }
        );
        return CollectionsKt.randomOrNull(candidates, Random.Default);
    }

    public static void tickSearchingState(HideonShardFeature feature, LocalPlayer player) {
        List<Shulker> shulkers = collectAliveShulkers();
        Entry<BlockPos, BlockPos> activeSpot = findClosestActiveSpot(
            HideonShardFeature.entriesByKey,
            HideonShardFeature.TRACKED_SET,
            shulkers,
            player
        );
        if (activeSpot != null) {
            engageDiscoveredSpot(feature, shulkers, activeSpot);
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        tickSearchRoam(feature, player);
    }

    private static void engageDiscoveredSpot(
        HideonShardFeature feature,
        List<Shulker> shulkers,
        Entry<BlockPos, BlockPos> spotEntry
    ) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        Shulker matchedShulker = findShulkerAtSpot(shulkers, spotEntry.getKey());
        if (matchedShulker == null) {
            return;
        }
        HideonShardFeature.shulker = matchedShulker;
        HideonShardFeature.entry = spotEntry;
        HideonShardFeature.selectedIndex = -1;
        HideonShardFeature.counter = 0;
        HideonShardFeature.activeTargetPos = null;
        feature.transitionToState(HideonShardFeature.MacroState.APPROACHING);
        HideonShardFeature.handleHideonShardFeature(feature, spotEntry, false, 2, null);
    }

    private static void tickSearchRoam(HideonShardFeature feature, LocalPlayer player) {
        List<BlockPos> waypoints = HideonShardFeature.items;
        if (HideonShardFeature.selectedIndex < 0 || HideonShardFeature.selectedIndex >= waypoints.size()) {
            HideonShardFeature.selectedIndex = findClosestSearchIndex(waypoints, player);
            NebulaChatLogger.logText(feature.getMacroName(), "Searching for " + feature.getHideonleaf());
        }
        if (HideonShardFeature.activeTargetPos == null) {
            BlockPos sampled = sampleSearchEtherwarpAnchor(waypoints.get(HideonShardFeature.selectedIndex));
            if (sampled == null) {
                feature.advanceRoamWaypoint(false);
                return;
            }
            HideonShardFeature.activeTargetPos = sampled;
        }
        BlockPos roamPos = HideonShardFeature.activeTargetPos;
        if (roamPos.distToCenterSqr(player.position()) < 100.0) {
            HideonShardFeature.handleHideonShardFeature(feature, false, 1, null);
            return;
        }
        PathfindingEngine.FallbackAction fallback = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(
            feature.isSwapLobbyOnOutOfMana()
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            HideonShardFeature::updateHideonShardCached,
            (Function1) reason -> HideonShardFeature.handleText((String) reason),
            fallback
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(roamPos),
            feature.getTravelConfig(),
            settings,
            null,
            8,
            null
        );
    }

    public static void tickApproachingState(HideonShardFeature feature, LocalPlayer player) {
        Entry<BlockPos, BlockPos> currentEntry = HideonShardFeature.entry;
        if (currentEntry == null) {
            feature.transitionToState(HideonShardFeature.MacroState.SEARCHING);
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngineFast()) {
            Shulker currentShulker = HideonShardFeature.shulker;
            if (currentShulker != null && (double) player.distanceTo(currentShulker) < 5.0) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
                feature.equipFishingNetIfPresent();
                NebulaChatLogger.logText(feature.getMacroName(), "Shulker within 5 blocks, cancelling etherwarp");
            }
            return;
        }
        if (isStandingAtSpot(player, currentEntry.getKey())) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            HideonShardFeature.timeoutTimer.reset();
            HideonShardFeature.activeTimeoutTimer.reset();
            Integer attemptsBoxed = HideonShardFeature.ENTRIES_BY_KEY.get(currentEntry.getKey());
            int attemptIndex = attemptsBoxed != null ? attemptsBoxed.intValue() : 0;
            HideonShardFeature.timeoutTimer.setBaseDuration(feature.resolveWaitDurationForAttempt(attemptIndex));
            feature.transitionToState(HideonShardFeature.MacroState.WAITING);
            return;
        }
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            HideonShardFeature.handleHideonShardFeature(feature, currentEntry, false, 2, null);
        }
    }

    public static boolean isStandingAtSpot(LocalPlayer player, BlockPos spotPos) {
        BlockPos playerBlock = player.blockPosition();
        return playerBlock.getX() == spotPos.getX()
            && playerBlock.getZ() == spotPos.getZ()
            && Math.abs(playerBlock.getY() - spotPos.getY()) <= 2;
    }

    public static void tickWaitingState(HideonShardFeature feature, LocalPlayer player) {
        Entry<BlockPos, BlockPos> currentEntry = HideonShardFeature.entry;
        if (currentEntry == null) {
            feature.transitionToState(HideonShardFeature.MacroState.SEARCHING);
            return;
        }
        Integer prevAttempts = HideonShardFeature.ENTRIES_BY_KEY.get(currentEntry.getKey());
        if ((prevAttempts != null ? prevAttempts.intValue() : 0) >= 3) {
            abandonSpotAfterMaxAttempts(feature, currentEntry);
            return;
        }
        Shulker currentShulker = HideonShardFeature.shulker;
        if (currentShulker == null || !currentShulker.isAlive()) {
            feature.clearRuntimeState();
            feature.transitionToState(HideonShardFeature.MacroState.SEARCHING);
            return;
        }
        if (player.getDeltaMovement().distanceTo(Vec3.ZERO) > 0.1
            && !isStandingAtSpot(player, currentEntry.getKey())) {
            HideonShardFeature.timeoutTimer.reset();
            return;
        }
        if (!isReadyToRetreat(feature, currentShulker)) {
            return;
        }
        beginRetreat(feature, currentEntry, currentShulker);
    }

    private static boolean isReadyToRetreat(HideonShardFeature feature, Shulker currentShulker) {
        if (feature.getWaitActionMode() == 1) {
            boolean isClosed = currentShulker instanceof MixinShulker mixinShulker
                && mixinShulker.nebulaClient$isClosed();
            return !isClosed
                || CooldownTimer.hasElapsedWithDefaults(HideonShardFeature.activeTimeoutTimer, false, 1, null);
        }
        return CooldownTimer.hasElapsedWithDefaults(HideonShardFeature.timeoutTimer, false, 1, null);
    }

    private static void abandonSpotAfterMaxAttempts(
        HideonShardFeature feature,
        Entry<BlockPos, BlockPos> currentEntry
    ) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Too many retreat attempts, ignoring " + currentEntry.getKey()
        );
        HideonShardFeature.TRACKED_SET.add(currentEntry.getKey());
        HideonShardFeature.entry = null;
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(WorldUtils.centerOf(currentEntry.getValue())),
            null,
            new PathfindingEngine.Settings(
                HideonShardFeature::updateHideonShardNow,
                (Function1) reason -> HideonShardFeature.handleTextNow((String) reason)
            ),
            null,
            10,
            null
        );
        feature.transitionToState(HideonShardFeature.MacroState.SEARCHING);
    }

    private static void beginRetreat(
        HideonShardFeature feature,
        Entry<BlockPos, BlockPos> currentEntry,
        Shulker currentShulker
    ) {
        int attemptNumber = HideonShardFeature.ENTRIES_BY_KEY.merge(currentEntry.getKey(), 1, Integer::sum);
        feature.transitionToState(HideonShardFeature.MacroState.RETREATING);
        NebulaChatLogger.logText(feature.getMacroName(), "Retreating (attempt #" + attemptNumber + ")");
        SpatialTarget retreatTarget = SpatialTargetFactory.fromBlockPos(currentEntry.getValue());
        Vec3 lookPos = currentShulker != null ? currentShulker.getEyePosition() : null;
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            retreatTarget,
            null,
            new PathfindingEngine.Settings(
                HideonShardFeature::updateHideonShardSafe,
                (Function1) reason -> HideonShardFeature.collectEntry(currentEntry, (String) reason),
                lookPos
            ),
            null,
            10,
            null
        );
    }

    public static void tickCombatState(HideonShardFeature feature, LocalPlayer player) {
        Shulker currentShulker = HideonShardFeature.shulker;
        boolean shulkerInactive = currentShulker == null
            || !currentShulker.isAlive()
            || ((MixinShulker) currentShulker).nebulaClient$isClosed();
        if (CooldownTimer.hasElapsedWithDefaults(HideonShardFeature.timeoutTimer, false, 1, null)
            && shulkerInactive) {
            NebulaChatLogger.logText(feature.getMacroName(), "Shulker is dead or closed, searching...");
            feature.releaseRotationHandle();
            HideonShardFeature.shulker = null;
            feature.transitionToState(HideonShardFeature.MacroState.SEARCHING);
            return;
        }
        if (currentShulker == null) {
            return;
        }
        Vec3 shulkerEye = currentShulker.getEyePosition();
        ShulkerBullet closestBullet = findClosestIncomingBullet(player, player.getEyePosition(), shulkerEye);
        boolean switchedBullet = closestBullet != HideonShardFeature.shulkerBullet;
        HideonShardFeature.shulkerBullet = closestBullet;
        if (closestBullet == null) {
            feature.releaseRotationHandle();
            return;
        }
        aimAndReflectBullet(feature, player, currentShulker, shulkerEye, closestBullet, switchedBullet);
    }

    private static ShulkerBullet findClosestIncomingBullet(
        LocalPlayer player,
        Vec3 playerEye,
        Vec3 shulkerEye
    ) {
        Sequence bullets = SequencesKt.filter(
            SequencesKt.filter(
                SequencesKt.filter(
                    MobHeadTextureUtil.getSequence(),
                    HideonShardFeature.ShulkerBulletFilter.INSTANCE
                ),
                bullet -> HideonShardFeature.computeLocalPlayer(player, (ShulkerBullet) bullet)
            ),
            bullet -> HideonShardFeature.computePosition(playerEye, shulkerEye, (ShulkerBullet) bullet)
        );
        ShulkerBullet closest = null;
        float bestDist = Float.POSITIVE_INFINITY;
        for (Object item : SequencesKt.toList(bullets)) {
            ShulkerBullet bullet = (ShulkerBullet) item;
            float dist = player.distanceTo(bullet);
            if (dist < bestDist) {
                bestDist = dist;
                closest = bullet;
            }
        }
        return closest;
    }

    private static void aimAndReflectBullet(
        HideonShardFeature feature,
        LocalPlayer player,
        Shulker currentShulker,
        Vec3 shulkerEye,
        ShulkerBullet bullet,
        boolean switchedBullet
    ) {
        int aimMode = feature.getAimPositionMode();
        RotationTarget aimTarget = buildCombatAimTarget(aimMode, currentShulker, shulkerEye, bullet);
        HideonShardFeature.rotationHandle = RotationController.INSTANCE.computeRotationHandle(
            aimTarget,
            new AimSettings(0.5),
            switchedBullet && aimMode == 0
        );
        if (shulkerEye.distanceTo(bullet.position()) > feature.getMinBulletDistance()
            && MobHeadTextureUtil.matchesEntity(player, bullet, 1.0, 5.0, null, 8, null)) {
            if (SkyBlockItemUtils.resolveText(player.getInventory().getSelectedItem()).contains("FISHING_NET")) {
                HideonShardFeature.activeComponent.tickRightClick();
            } else {
                HideonShardFeature.activeComponent.tickLeftClick();
            }
        }
    }

    private static RotationTarget buildCombatAimTarget(
        int aimMode,
        Shulker shulker,
        Vec3 shulkerEye,
        ShulkerBullet bullet
    ) {
        Vec3 vel = bullet.getDeltaMovement();
        return switch (aimMode) {
            case 0 -> new ExactAim(
                Rotation.Companion.invokeWithDefaultsSecondary(
                    Rotation.COMPANION,
                    bullet.position().add(vel.x * 2.0, vel.y * 2.0, vel.z * 2.0),
                    null,
                    2,
                    null
                )
            );
            case 1 -> new EntityAim(
                shulker,
                RangesKt.coerceIn((shulkerEye.y - shulker.getY()) / (double) shulker.getBbHeight(), 0.0, 1.0)
            );
            default -> new ExactAim(
                Rotation.Companion.invokeWithDefaultsSecondary(
                    Rotation.COMPANION,
                    shulkerEye.add(0.0, 1.0, 0.0),
                    null,
                    2,
                    null
                )
            );
        };
    }

    public static boolean tryEtherwarpNearSpot(
        HideonShardFeature feature,
        BlockPos spotPos,
        Function1<String, ?> onEtherwarpFailed,
        Runnable onEtherwarpArrived
    ) {
        BlockPos below = spotPos.below();
        List<BlockPos> validTargets = new ArrayList<>();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            for (int dy = -1; dy <= 1; dy++) {
                BlockPos candidate = below.relative(dir).offset(0, dy, 0);
                if (RaycastUtil.INSTANCE.isValidEtherwarpTarget(candidate)) {
                    validTargets.add(candidate);
                }
            }
        }
        if (validTargets.isEmpty()) {
            return false;
        }
        HideonShardFeature.targetPos = spotPos;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        DungeonRouteSegmentProvider goal = new DivanTreasureNavigator.DivanChestPathGoal(validTargets);
        EtherwarpPathConfig config = new EtherwarpPathConfig(
            MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()),
            0.0,
            0.0,
            false,
            14,
            null
        );
        WarpSettings warpSettings = feature.getTravelConfig().resolveTargetAlt(
            new WarpSettings(
                null,
                false,
                false,
                onEtherwarpArrived,
                onEtherwarpFailed,
                null,
                false,
                0L,
                false,
                null,
                999,
                null
            )
        );
        PathfindingEngine.handlePathfindingEngine(
            PathfindingEngine.INSTANCE,
            goal,
            config,
            warpSettings,
            null,
            8,
            null
        );
        return true;
    }

    public static void renderSpotAndBulletHighlights(
        Render3DEvent event,
        Entry<BlockPos, BlockPos> activeSpot,
        ShulkerBullet activeBullet
    ) {
        if (activeSpot != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                new AABB(activeSpot.getKey()),
                ColorUtil.withAlpha(Color.MAGENTA, 50),
                ColorUtil.withAlpha(Color.MAGENTA, 120),
                0.0,
                false,
                false,
                8,
                null
            );
        }
        if (activeBullet != null && !activeBullet.isRemoved()) {
            AABB bulletBounds = MobHeadTextureUtil.resolveBoundsForEntity(activeBullet, event.getTickDelta());
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                bulletBounds,
                ColorUtil.withAlpha(Color.RED, 50),
                ColorUtil.withAlpha(Color.RED, 120),
                0.0,
                false,
                false,
                8,
                null
            );
        }
    }
}
