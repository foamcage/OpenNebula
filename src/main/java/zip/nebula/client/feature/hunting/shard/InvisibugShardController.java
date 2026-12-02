package zip.nebula.client.feature.hunting.shard;

import com.github.benmanes.caffeine.cache.Cache;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.hunting.AutoLassoFeature;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.feature.hunting.InvisibugShardFeature;
import zip.nebula.client.feature.hunting.MoongladeMarshTracersFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class InvisibugShardController {

    private InvisibugShardController() {
    }

    public static List<ArmorStand> collectWorldArmorStands() {
        List<Object> allEntities = SequencesKt.toList(MobHeadTextureUtil.getSequence());
        List<ArmorStand> stands = new ArrayList<>();
        for (Object entity : allEntities) {
            if (entity instanceof ArmorStand stand) {
                stands.add(stand);
            }
        }
        return stands;
    }

    public static boolean isInvisibugStand(ArmorStand stand, Cache<Integer, Boolean> seenCache) {
        if (!MoongladeMarshTracersFeature.INSTANCE.canArmorStand(stand)) {
            return false;
        }
        if (!Objects.equals(seenCache.getIfPresent(stand.getId()), Boolean.TRUE)) {
            seenCache.put(stand.getId(), Boolean.FALSE);
        }
        return true;
    }

    public static boolean isAlreadyHandled(int entityId, Cache<Integer, Boolean> seenCache) {
        return Objects.equals(seenCache.getIfPresent(entityId), Boolean.TRUE);
    }

    public static boolean hasNearbyReelStand(List<ArmorStand> stands, LocalPlayer player) {
        for (ArmorStand stand : stands) {
            if (player.distanceToSqr(stand) <= 400.0) {
                String parsed = StringsKt.trim(
                    NebulaRuntime.parseTextSecondary(stand.getName().getString())
                ).toString();
                if (Objects.equals(parsed, "REEL")) {
                    return true;
                }
            }
        }
        return false;
    }

    public static ArmorStand findTrackedInvisibug(
        List<ArmorStand> stands,
        Integer trackedId,
        Cache<Integer, Boolean> seenCache
    ) {
        if (trackedId == null) {
            return null;
        }
        int id = trackedId.intValue();
        for (ArmorStand stand : stands) {
            if (stand.getId() == id && isInvisibugStand(stand, seenCache)) {
                return stand;
            }
        }
        return null;
    }

    public static ArmorStand findClosestUnseenInvisibug(
        List<ArmorStand> stands,
        LocalPlayer player,
        Cache<Integer, Boolean> seenCache
    ) {
        ArmorStand closest = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (ArmorStand stand : stands) {
            if (isInvisibugStand(stand, seenCache) && !isAlreadyHandled(stand.getId(), seenCache)) {
                double distSq = player.distanceToSqr(stand);
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    closest = stand;
                }
            }
        }
        return closest;
    }

    public static boolean hasClearLineToBug(Vec3 fromEye, ArmorStand bugStand) {
        double distance = fromEye.distanceTo(bugStand.position());
        BlockHitResult hit = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            fromEye,
            bugStand.position(),
            false,
            false,
            false,
            false,
            (pos, state) -> Boolean.TRUE,
            60,
            null
        );
        return hit.getType() == Type.MISS || hit.getLocation().distanceTo(fromEye) >= distance - 0.25;
    }

    public static boolean isWithinCatchRange(ArmorStand bugStand) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return (double) player.distanceTo(bugStand) < 7.0
            && hasClearLineToBug(player.getEyePosition(), bugStand);
    }

    public static List<BlockPos> findBestApproachVantages(ArmorStand bugStand, Player player) {
        BlockPos standPos = bugStand.blockPosition();
        double eyeHeight = MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player);
        Set<BlockPos> candidates = new HashSet<>();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double horiz = Math.hypot((double) dx, (double) dz);
                if (1.5 <= horiz && horiz <= 6.0) {
                    BlockPos columnHit = findVantageInColumn(standPos, dx, dz, eyeHeight, bugStand);
                    if (columnHit != null) {
                        candidates.add(columnHit);
                    }
                }
            }
        }
        Comparator<BlockPos> comparator = (first, second) -> {
            int bugDistCmp = ComparisonsKt.compareValues(
                WorldUtils.topCenterOf(first).distanceTo(bugStand.position()),
                WorldUtils.topCenterOf(second).distanceTo(bugStand.position())
            );
            if (bugDistCmp != 0) {
                return bugDistCmp;
            }
            return ComparisonsKt.compareValues(
                first.distToCenterSqr(player.position()),
                second.distToCenterSqr(player.position())
            );
        };
        return CollectionsKt.take(CollectionsKt.sortedWith(candidates, comparator), 3);
    }

    private static BlockPos findVantageInColumn(
        BlockPos standPos,
        int dx,
        int dz,
        double eyeHeight,
        ArmorStand bugStand
    ) {
        for (int dy = 1; dy > -12; dy--) {
            BlockPos candidate = standPos.offset(dx, dy, dz);
            Vec3 eyeFromCandidate = WorldUtils.topCenterOf(candidate).add(0.0, eyeHeight, 0.0);
            if (RaycastUtil.INSTANCE.isValidEtherwarpTarget(candidate)
                && hasClearLineToBug(eyeFromCandidate, bugStand)) {
                return candidate;
            }
        }
        return null;
    }

    public static BlockPos sampleUnstuckStepPos(LocalPlayer player) {
        List<BlockPos> candidates = new ArrayList<>();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            player.getBlockX() - 3,
            player.getBlockY() - 4,
            player.getBlockZ() - 3,
            player.getBlockX() + 3,
            player.getBlockY() + 2,
            player.getBlockZ() + 3,
            entry -> {
                BlockState state = entry.state;
                BlockPos pos = entry.pos;
                double distSq = WorldUtils.topCenterOf(pos).distanceToSqr(player.position());
                if (1.0 <= distSq
                    && distSq <= 9.0
                    && state.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos)
                    && WorldUtils.getBlockStateOrCached(pos.above()).isAir()
                    && WorldUtils.getBlockStateOrCached(pos.above(2)).isAir()) {
                    candidates.add(entry.toImmutablePos());
                }
            }
        );
        return CollectionsKt.randomOrNull(candidates, Random.Default);
    }

    public static BlockPos sampleSearchAnchorPos(BlockPos waypointCenter) {
        List<BlockPos> candidates = new ArrayList<>();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            waypointCenter.getX() - 10,
            waypointCenter.getY() - 3,
            waypointCenter.getZ() - 10,
            waypointCenter.getX() + 10,
            waypointCenter.getY() + 5,
            waypointCenter.getZ() + 10,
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

    public static int findClosestWaypointIndex(List<BlockPos> waypoints) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        int bestIndex = 0;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (int index = 0; index < waypoints.size(); index++) {
            double distSq = waypoints.get(index).distToCenterSqr(playerPos);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                bestIndex = index;
            }
        }
        return bestIndex;
    }

    public static BlockPos findClosestBlockPos(List<BlockPos> positions) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos best = positions.getFirst();
        double bestDistSq = best.distToCenterSqr(playerPos);
        for (int index = 1; index < positions.size(); index++) {
            BlockPos candidate = positions.get(index);
            double distSq = candidate.distToCenterSqr(playerPos);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = candidate;
            }
        }
        return best;
    }

    public static boolean tryFireOrReelLasso(
        List<ArmorStand> worldStands,
        LocalPlayer player,
        ArmorStand bugStand
    ) {
        ArmorStand activeLassoStand = findActiveLassoStand(worldStands);
        if (activeLassoStand != null) {
            Vec3 toBug = bugStand.position().subtract(player.getEyePosition());
            double bugDist = toBug.length();
            Vec3 dir = toBug.normalize();
            Vec3 toLasso = activeLassoStand.getEyePosition().subtract(player.getEyePosition());
            double projection = toLasso.dot(dir);
            double lateralError = toLasso.subtract(dir.scale(projection)).length();
            if (projection > bugDist && lateralError < 2.0) {
                InputController.INSTANCE.rightClick();
                return true;
            }
            return false;
        }
        if (MobHeadTextureUtil.matchesEntity(player, bugStand, 0.3, 10.0, Rotation.COMPANION.getRotationAlt())) {
            InputController.INSTANCE.rightClick();
            return true;
        }
        return false;
    }

    private static ArmorStand findActiveLassoStand(List<ArmorStand> worldStands) {
        for (ArmorStand stand : worldStands) {
            if (AutoLassoFeature.INSTANCE.canArmorStand(stand)) {
                return stand;
            }
        }
        return null;
    }

    public static void renderTrackedBugs(
        Render3DEvent event,
        Integer currentTargetId,
        Cache<Integer, Boolean> seenCache
    ) {
        List<ArmorStand> worldStands = collectWorldArmorStands();
        for (ArmorStand stand : worldStands) {
            if (isInvisibugStand(stand, seenCache) && !isAlreadyHandled(stand.getId(), seenCache)) {
                Color baseColor = currentTargetId != null && stand.getId() == currentTargetId.intValue()
                    ? Color.CYAN
                    : Color.RED;
                Vec3 pos = MobHeadTextureUtil.resolveVecForEntity(stand, event.getTickDelta());
                AABB box = new AABB(pos, pos).inflate(0.25);
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE,
                    event,
                    box,
                    ColorUtil.withAlpha(baseColor, 50),
                    ColorUtil.withAlpha(baseColor, 120),
                    0.0,
                    false,
                    false,
                    8,
                    null
                );
            }
        }
    }

    public static void performUnstuckStep(LocalPlayer player) {
        InvisibugShardFeature.active = false;
        BlockPos stepPos = sampleUnstuckStepPos(player);
        if (stepPos != null) {
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromBlockPos(stepPos),
                null,
                new PathfindingEngine.Settings(
                    InvisibugShardFeature::updateInvisibugShardNow,
                    (Function1) reason -> InvisibugShardFeature.handleText((String) reason)
                ),
                null,
                10,
                null
            );
        } else {
            HuntingAntiStuck.INSTANCE.updateState();
        }
    }

    public static void tickBugHuntState(
        InvisibugShardFeature self,
        List<ArmorStand> worldStands,
        LocalPlayer player,
        boolean swapLobbyOnOutOfMana,
        double rotationMultiplier
    ) {
        ArmorStand trackedBug = findTrackedInvisibug(
            worldStands,
            InvisibugShardFeature.count,
            InvisibugShardFeature.lookupCache
        );
        if (trackedBug != null) {
            InvisibugShardFeature.targetPosition = trackedBug.position();
        }
        if (trackedBug == null
            && InvisibugShardFeature.approaching != InvisibugShardFeature.MacroState.SEARCHING) {
            handleLostTrackedBug(self);
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            tickWhilePathfinding(self, worldStands, player, trackedBug, swapLobbyOnOutOfMana);
            return;
        }
        switch (InvisibugShardFeature.approaching) {
            case SEARCHING -> tickSearchingIdle(self, worldStands, player, swapLobbyOnOutOfMana);
            case APPROACHING -> tickApproachingIdle(self, trackedBug, swapLobbyOnOutOfMana);
            case CATCHING -> tickCatchingState(self, worldStands, player, trackedBug, swapLobbyOnOutOfMana, rotationMultiplier);
        }
    }

    private static void handleLostTrackedBug(InvisibugShardFeature self) {
        if (self.isFarFromTargetWhilePathing()) {
            return;
        }
        if (InvisibugShardFeature.approaching == InvisibugShardFeature.MacroState.CATCHING
            && InvisibugShardFeature.count != null) {
            int lostId = InvisibugShardFeature.count.intValue();
            InvisibugShardFeature.lookupCache.put(lostId, Boolean.TRUE);
            if (Objects.equals(InvisibugShardFeature.activeCount, InvisibugShardFeature.count)) {
                InvisibugShardFeature.activeCount = null;
            }
        }
        self.clearRuntimeState();
    }

    private static void tickWhilePathfinding(
        InvisibugShardFeature self,
        List<ArmorStand> worldStands,
        LocalPlayer player,
        ArmorStand trackedBug,
        boolean swapLobbyOnOutOfMana
    ) {
        if (InvisibugShardFeature.approaching == InvisibugShardFeature.MacroState.SEARCHING) {
            ArmorStand spotted = findClosestUnseenInvisibug(
                worldStands,
                player,
                InvisibugShardFeature.lookupCache
            );
            if (spotted != null) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                beginBugApproach(self, spotted, player, swapLobbyOnOutOfMana);
                return;
            }
            BlockPos dest = InvisibugShardFeature.queue.firstOrNull();
            if (dest == null) {
                dest = CollectionsKt.getOrNull(InvisibugShardFeature.ITEMS, InvisibugShardFeature.selectedIndex);
            }
            if (dest != null && dest.distToCenterSqr(player.position()) < 100.0) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                self.advanceSearchWaypoint(true);
                return;
            }
        }
        if (trackedBug != null && isWithinCatchRange(trackedBug)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            ensureLassoEquipped(self);
            self.enterCatchingState();
        }
    }

    private static void tickSearchingIdle(
        InvisibugShardFeature self,
        List<ArmorStand> worldStands,
        LocalPlayer player,
        boolean swapLobbyOnOutOfMana
    ) {
        ArmorStand spotted = findClosestUnseenInvisibug(worldStands, player, InvisibugShardFeature.lookupCache);
        if (spotted != null) {
            beginBugApproach(self, spotted, player, swapLobbyOnOutOfMana);
            return;
        }
        if (InvisibugShardFeature.selectedIndex == -1) {
            InvisibugShardFeature.selectedIndex = findClosestWaypointIndex(InvisibugShardFeature.ITEMS);
        }
        if (InvisibugShardFeature.queue.isEmpty()) {
            BlockPos anchor = sampleSearchAnchorPos(
                InvisibugShardFeature.ITEMS.get(InvisibugShardFeature.selectedIndex)
            );
            if (anchor == null) {
                self.advanceSearchWaypoint(false);
                return;
            }
            InvisibugShardFeature.queue.add(anchor);
        }
        if (InvisibugShardFeature.queue.first().distToCenterSqr(player.position()) < 100.0) {
            self.advanceSearchWaypoint(true);
            return;
        }
        navigateToClosestInList(
            self,
            CollectionsKt.toList(InvisibugShardFeature.queue),
            swapLobbyOnOutOfMana,
            () -> InvisibugShardFeature.handleInvisibugShardFeature(self),
            () -> InvisibugShardFeature.handleInvisibugShardFeatureNow(self)
        );
    }

    private static void tickApproachingIdle(
        InvisibugShardFeature self,
        ArmorStand trackedBug,
        boolean swapLobbyOnOutOfMana
    ) {
        if (trackedBug == null) {
            return;
        }
        if (isWithinCatchRange(trackedBug)) {
            self.enterCatchingState();
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(InvisibugShardFeature.timeoutTimer, false, 1, null)) {
            InvisibugShardFeature.lookupCache.put(trackedBug.getId(), Boolean.TRUE);
            self.clearRuntimeState();
            return;
        }
        continueBugApproach(self, trackedBug, swapLobbyOnOutOfMana);
    }

    private static void tickCatchingState(
        InvisibugShardFeature self,
        List<ArmorStand> worldStands,
        LocalPlayer player,
        ArmorStand trackedBug,
        boolean swapLobbyOnOutOfMana,
        double rotationMultiplier
    ) {
        if (trackedBug == null) {
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(InvisibugShardFeature.activeTimeoutTimer, false, 1, null)) {
            handleCatchTimeout(self, trackedBug, swapLobbyOnOutOfMana);
            return;
        }
        InvisibugShardFeature.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(
                Rotation.Companion.invokeWithDefaultsSecondary(
                    Rotation.COMPANION,
                    trackedBug.position(),
                    null,
                    2,
                    null
                )
            ),
            new AimSettings(rotationMultiplier),
            false,
            4,
            null
        );
        if (!ensureLassoEquipped(self)) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "You don't have lasso in your hotbar!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        boolean holdingLasso = SkyBlockItemUtils.resolveText(
            player.getInventory().getSelectedItem()
        ).endsWith("_LASSO");
        if (!holdingLasso
            || !CooldownTimer.hasElapsedWithDefaults(InvisibugShardFeature.currentTimeoutTimer, false, 1, null)) {
            return;
        }
        if (tryFireOrReelLasso(worldStands, player, trackedBug)) {
            InvisibugShardFeature.activeCount = trackedBug.getId();
            InvisibugShardFeature.currentTimeoutTimer.reset();
        }
    }

    private static void handleCatchTimeout(
        InvisibugShardFeature self,
        ArmorStand trackedBug,
        boolean swapLobbyOnOutOfMana
    ) {
        self.releaseRotationHandle();
        if (!InvisibugShardFeature.queue.isEmpty()) {
            InvisibugShardFeature.queue.removeFirst();
        }
        if (InvisibugShardFeature.queue.isEmpty()) {
            InvisibugShardFeature.lookupCache.put(trackedBug.getId(), Boolean.TRUE);
            if (Objects.equals(InvisibugShardFeature.activeCount, trackedBug.getId())) {
                InvisibugShardFeature.activeCount = null;
            }
            self.clearRuntimeState();
            return;
        }
        InvisibugShardFeature.timeoutTimer.reset();
        InvisibugShardFeature.approaching = InvisibugShardFeature.MacroState.APPROACHING;
        continueBugApproach(self, trackedBug, swapLobbyOnOutOfMana);
    }

    private static void beginBugApproach(
        InvisibugShardFeature self,
        ArmorStand bugStand,
        Player player,
        boolean swapLobbyOnOutOfMana
    ) {
        InvisibugShardFeature.selectedIndex = -1;
        InvisibugShardFeature.counter = 0;
        InvisibugShardFeature.count = bugStand.getId();
        InvisibugShardFeature.targetPosition = bugStand.position();
        InvisibugShardFeature.queue.clear();
        InvisibugShardFeature.queue.addAll(findBestApproachVantages(bugStand, player));
        if (InvisibugShardFeature.queue.isEmpty()) {
            InvisibugShardFeature.lookupCache.put(bugStand.getId(), Boolean.TRUE);
            return;
        }
        int seconds = self.getTravelConfig().isState() ? 8 : 30;
        InvisibugShardFeature.timeoutTimer.setBaseDuration(DurationKt.toDuration(seconds, DurationUnit.SECONDS));
        InvisibugShardFeature.timeoutTimer.reset();
        InvisibugShardFeature.approaching = InvisibugShardFeature.MacroState.APPROACHING;
        continueBugApproach(self, bugStand, swapLobbyOnOutOfMana);
    }

    private static void continueBugApproach(
        InvisibugShardFeature self,
        ArmorStand bugStand,
        boolean swapLobbyOnOutOfMana
    ) {
        if (isWithinCatchRange(bugStand)) {
            self.enterCatchingState();
            return;
        }
        BlockPos playerBlock = MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer());
        CollectionsKt.removeAll(
            InvisibugShardFeature.queue,
            pos -> InvisibugShardFeature.canBlockPos(playerBlock, (BlockPos) pos)
        );
        List<BlockPos> availableVantages = new ArrayList<>();
        for (BlockPos pos : InvisibugShardFeature.queue) {
            if (!InvisibugShardFeature.activeLookupCache.asMap().containsKey(pos)
                && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos)) {
                availableVantages.add(pos);
            }
        }
        if (availableVantages.isEmpty()) {
            InvisibugShardFeature.lookupCache.put(bugStand.getId(), Boolean.TRUE);
            self.clearRuntimeState();
            return;
        }
        navigateToClosestInList(
            self,
            availableVantages,
            swapLobbyOnOutOfMana,
            () -> InvisibugShardFeature.handleArmorStandNow(bugStand),
            InvisibugShardFeature::updateInvisibugShardSafe
        );
    }

    private static void navigateToClosestInList(
        InvisibugShardFeature self,
        List<BlockPos> candidates,
        boolean swapLobbyOnOutOfMana,
        Function0 onArrived,
        Function0 onFailed
    ) {
        BlockPos closest = findClosestBlockPos(candidates);
        PathfindingEngine.FallbackAction fallback = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(
            swapLobbyOnOutOfMana
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            () -> InvisibugShardFeature.dispatchActionCallback(onArrived),
            (Function1) reason -> InvisibugShardFeature.handleBlockPos(closest, onFailed, (String) reason),
            fallback
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(closest),
            self.getTravelConfig(),
            settings,
            null,
            8,
            null
        );
    }

    public static boolean ensureLassoEquipped(InvisibugShardFeature self) {
        if (SkyBlockItemUtils.resolveText(
            MinecraftAccessor.getPlayer().getInventory().getSelectedItem()
        ).endsWith("_LASSO")) {
            return true;
        }
        Integer lassoSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "_LASSO" });
        if (lassoSlot == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "You don't have lasso in your hotbar!");
            return false;
        }
        int slot = lassoSlot.intValue();
        if (SkyBlockItemUtils.resolveItems(
            MinecraftAccessor.getPlayer().getInventory().getItem(slot)
        ).contains("Part of a Toolkit")) {
            NebulaChatLogger.processTextSecondary(
                self.getMacroName(),
                "You must disable Shift + Right-Click ability from your lasso by removing it from the Hunting Toolkit! Skyblock Menu -> Storage -> Toolkits"
            );
            return false;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slot, "invisibugshard-lasso", null, 4, null);
        return true;
    }
}
