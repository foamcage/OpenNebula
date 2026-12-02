package zip.nebula.client.feature.hunting.shard;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.hunting.AntMacroFeature;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.StaticSpatialTarget;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class AntMacroController {

    public static final String ANT_TEXTURE_HASH =
        "88a51208885548fbbe08271148db3691f59e275a8d723be094b44d34ccfd9c85";
    public static final String QUEEN_ANT_TEXTURE_HASH =
        "321fcf90d9090de8fd720cb2817a4dfdc2283e828fd44f8bfdc7ff9a8505cc";

    private AntMacroController() {
    }

    public static boolean matchesSkullTexture(ArmorStand stand, String textureHash) {
        String encoded = MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null);
        if (encoded == null) {
            return false;
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(encoded);
            String payload = new String(decoded, StandardCharsets.UTF_8);
            return StringsKt.contains(payload, textureHash, false);
        } catch (IllegalArgumentException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode Ant skull texture Base64", ex);
            return false;
        }
    }

    public static boolean isAntOrQueenStand(ArmorStand stand) {
        return stand.isAlive()
            && !stand.isRemoved()
            && (matchesSkullTexture(stand, ANT_TEXTURE_HASH)
                || matchesSkullTexture(stand, QUEEN_ANT_TEXTURE_HASH));
    }

    public static boolean isBlockingPlayer(Entity entity) {
        return entity instanceof RemotePlayer && !MobHeadTextureUtil.matchesPlayerPrimary((Player) entity);
    }

    public static boolean isCrosshairOnBlockingPlayer() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult instanceof EntityHitResult entityHit) {
            Entity entity = entityHit.getEntity();
            return entity != null && isBlockingPlayer(entity);
        }
        return false;
    }

    public static boolean isLineBlockedByOtherPlayer(Vec3 fromEye, Vec3 targetPos) {
        double maxCheck = Math.min(
            fromEye.distanceTo(targetPos),
            MinecraftAccessor.getPlayer().entityInteractionRange()
        );
        Vec3 rayEnd = fromEye.add(targetPos.subtract(fromEye).normalize().scale(maxCheck));
        Sequence entities = MobHeadTextureUtil.resolveSequenceForBounds(new AABB(fromEye, rayEnd).inflate(1.0));
        Iterator iterator = entities.iterator();
        while (iterator.hasNext()) {
            Entity entity = (Entity) iterator.next();
            AABB expanded = entity.getBoundingBox().inflate((double) entity.getPickRadius());
            if (isBlockingPlayer(entity)
                && (expanded.contains(fromEye) || expanded.clip(fromEye, rayEnd).isPresent())) {
                return true;
            }
        }
        return false;
    }

    public static Integer findBreakingPowerSixSlot() {
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        int selected = inventory.getSelectedSlot();
        if (hasBreakingPowerSix(inventory.getItem(selected))) {
            return Integer.valueOf(selected);
        }
        for (int slot = 0; slot <= 7; slot++) {
            if (hasBreakingPowerSix(inventory.getItem(slot))) {
                return Integer.valueOf(slot);
            }
        }
        return null;
    }

    public static boolean hasBreakingPowerSix(ItemStack stack) {
        return SkyBlockItemUtils.resolveCount(stack) >= 6;
    }

    public static String readCurrentScreenTitle() {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (screen == null) {
            return null;
        }
        Component title = screen.getTitle();
        return title != null ? NebulaRuntime.parseTextSecondary(title.getString()) : null;
    }

    public static List<ArmorStand> collectActiveAntStands() {
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), AntMacroFeature.ArmorStandFilter.INSTANCE),
            stand -> isAntOrQueenStand((ArmorStand) stand)
        );
        return SequencesKt.toList(filtered);
    }

    public static boolean hasWorkerAntsNearQueen(List<ArmorStand> allAnts, ArmorStand queenStand) {
        for (ArmorStand candidate : allAnts) {
            if (matchesSkullTexture(candidate, ANT_TEXTURE_HASH)
                && candidate.distanceToSqr(queenStand) <= 25.0) {
                return true;
            }
        }
        return false;
    }

    public static List<ArmorStand> filterEligibleTargets(
        List<ArmorStand> allAnts,
        LocalPlayer player,
        ArmorStand protectedQueen,
        Map<ArmorStand, CooldownTimer> skippedStands
    ) {
        List<ArmorStand> eligible = new ArrayList<>();
        for (ArmorStand candidate : allAnts) {
            if (candidate.tickCount < 5 || skippedStands.containsKey(candidate)) {
                continue;
            }
            boolean inScope = protectedQueen != null
                ? matchesSkullTexture(candidate, ANT_TEXTURE_HASH)
                    && candidate.distanceToSqr(protectedQueen) <= 25.0
                : candidate.distanceToSqr(player) <= 1024.0;
            if (inScope) {
                eligible.add(candidate);
            }
        }
        return eligible;
    }

    public static ArmorStand findCloserVisibleOverride(
        List<ArmorStand> eligible,
        LocalPlayer player,
        ArmorStand currentTarget
    ) {
        if (currentTarget == null) {
            return null;
        }
        Integer vacuumSlot = PestVacuumController.INSTANCE.getINFINIVACUUM();
        if (vacuumSlot == null) {
            return null;
        }
        double vacuumRange = resolveEffectiveVacuumRange(player.getInventory().getItem(vacuumSlot.intValue()));
        if (eyeDistanceToAnt(player, currentTarget) <= vacuumRange + 3.0) {
            return null;
        }
        ArmorStand closest = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (ArmorStand candidate : eligible) {
            if (candidate != currentTarget
                && eyeDistanceToAnt(player, candidate) < vacuumRange
                && player.hasLineOfSight(candidate)) {
                double distSq = candidate.distanceToSqr(player);
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    closest = candidate;
                }
            }
        }
        return closest;
    }

    public static ArmorStand selectClusteredAntTarget(
        List<ArmorStand> eligible,
        List<ArmorStand> allAnts,
        LocalPlayer player
    ) {
        Comparator<ArmorStand> comparator = (first, second) -> {
            int neighborCmp = ComparisonsKt.compareValues(
                countNearbyAnts(second, allAnts),
                countNearbyAnts(first, allAnts)
            );
            if (neighborCmp != 0) {
                return neighborCmp;
            }
            return ComparisonsKt.compareValues(first.distanceToSqr(player), second.distanceToSqr(player));
        };
        return CollectionsKt.minWithOrNull(eligible, comparator);
    }

    private static int countNearbyAnts(ArmorStand target, List<ArmorStand> allAnts) {
        int count = 0;
        for (ArmorStand other : allAnts) {
            if (other != target && other.distanceToSqr(target) <= 4.0) {
                count++;
            }
        }
        return count;
    }

    public static boolean hasAnyAntInRange(List<ArmorStand> allAnts, LocalPlayer player) {
        for (ArmorStand ant : allAnts) {
            if (ant.distanceToSqr(player) <= 1024.0) {
                return true;
            }
        }
        return false;
    }

    public static boolean isServerExperiencingLag() {
        if (LagDetectorFeature.INSTANCE.isUiState()
            || ServerTickTracker.INSTANCE.isLaggingOverMs(300L)
            || ServerPingTracker.INSTANCE.getDistancePrimary() > 500.0) {
            return true;
        }
        float tps = ServerTickTracker.INSTANCE.getAverageTps();
        return 2.0F <= tps && tps <= 16.0F;
    }

    public static double resolveEffectiveVacuumRange(ItemStack vacuumStack) {
        return PestVacuumController.INSTANCE.resolveDistance(vacuumStack) - 2.0;
    }

    public static double eyeDistanceToAnt(LocalPlayer player, ArmorStand antStand) {
        return player.getEyePosition().distanceTo(antStand.position().add(0.0, 0.5, 0.0));
    }

    public static void tickVacuumingAnt(
        AntMacroFeature feature,
        LocalPlayer player,
        ArmorStand antStand,
        int vacuumSlot
    ) {
        double maxRange = resolveEffectiveVacuumRange(player.getInventory().getItem(vacuumSlot));
        double engageRadius = RangesKt.coerceAtMost(RangesKt.coerceIn(maxRange / 2.0, 3.0, 7.0), maxRange);
        Vec3 aimCenter = antStand.position().add(0.0, 0.5, 0.0);
        double eyeDist = eyeDistanceToAnt(player, antStand);
        boolean lineBlocked = isLineBlockedByOtherPlayer(player.getEyePosition(), aimCenter);
        boolean crosshairBlocked = isCrosshairOnBlockingPlayer();
        if (eyeDist < maxRange && !lineBlocked && !crosshairBlocked) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
        } else {
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        }
        if (eyeDist >= maxRange) {
            AntMacroFeature.active = true;
        }
        if (eyeDist < engageRadius) {
            AntMacroFeature.active = false;
        }
        updateVacuumAim(aimCenter, eyeDist);
        if (!AntMacroFeature.active && !lineBlocked) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            return;
        }
        navigateAroundAnt(feature, player, antStand, aimCenter, engageRadius, eyeDist);
    }

    private static void updateVacuumAim(Vec3 aimCenter, double eyeDist) {
        if (AntMacroFeature.active && eyeDist > 7.0) {
            RotationHandle handle = RotationController.INSTANCE.getRotationHandle();
            if (handle != null && handle.getClientInterface() instanceof PositionAim) {
                handle.processTarget();
            }
            return;
        }
        Rotation desired = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            aimCenter,
            null,
            2,
            null
        );
        if (Rotation.COMPANION.getRotationSecondary().computeDistance(desired) >= 15.0F) {
            RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new PositionAim(aimCenter, 0.5),
                new AimSettings(0.7, false),
                false,
                4,
                null
            );
        }
    }

    private static void navigateAroundAnt(
        AntMacroFeature feature,
        LocalPlayer player,
        ArmorStand antStand,
        Vec3 aimCenter,
        double engageRadius,
        double eyeDist
    ) {
        Vec3 standSpot = findBestVacuumStandPosition(player, antStand, engageRadius);
        if (standSpot == null) {
            feature.skipAntTemporarily(antStand, "No safe vacuum position near the Ant.");
            return;
        }
        SpatialTarget goal = resolveReusableVacuumGoal(player, standSpot, aimCenter, engageRadius);
        WalkSettings walkSettings = new WalkSettings(eyeDist <= 7.0);
        PathfindingEngine.handlePathfindingEngine(
            PathfindingEngine.INSTANCE,
            goal,
            null,
            new PathfindingEngine.Settings(
                reason -> AntMacroFeature.handleArmorStand(antStand, (String) reason),
                0.4,
                walkSettings
            ),
            2,
            null
        );
    }

    private static SpatialTarget resolveReusableVacuumGoal(
        LocalPlayer player,
        Vec3 standSpot,
        Vec3 aimCenter,
        double engageRadius
    ) {
        StaticSpatialTarget currentGoal = MovementPathExecutor.INSTANCE.getPathGoal();
        if (currentGoal != null && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            Vec3 goalPos = currentGoal.getTargetPosition();
            boolean reusable = goalPos.distanceTo(standSpot) <= 1.0
                && goalPos.add(0.0, (double) player.getEyeHeight(), 0.0).distanceTo(aimCenter)
                    < engageRadius - 0.5
                && PathGeometryHelper.INSTANCE.hasStandingClearance(goalPos);
            if (reusable) {
                return currentGoal;
            }
        }
        return SpatialTargetFactory.fromVec3(standSpot);
    }

    public static Vec3 findBestVacuumStandPosition(
        LocalPlayer player,
        ArmorStand antStand,
        double engageRadius
    ) {
        double[] radii = new double[] { engageRadius - 1.0, engageRadius / 2.0 };
        Vec3 bestPos = null;
        double bestScore = Double.POSITIVE_INFINITY;
        for (double radius : radii) {
            for (int step = 0; step < 24; step++) {
                Vec3 candidate = sampleVacuumRingPoint(antStand, radius, player, step);
                if (candidate != null && isValidVacuumStandPoint(player, antStand, engageRadius, candidate)) {
                    double score = candidate.distanceTo(player.position())
                        + Math.abs(candidate.y - player.getY()) * 2.5;
                    if (score < bestScore) {
                        bestScore = score;
                        bestPos = candidate;
                    }
                }
            }
        }
        return bestPos;
    }

    public static Vec3 sampleVacuumRingPoint(
        ArmorStand antStand,
        double radius,
        LocalPlayer player,
        int angleIndex
    ) {
        double angle = (Math.PI * 2.0) * (double) angleIndex / 24.0;
        Vec3 horiz = antStand.position().add(radius * Math.cos(angle), 0.0, radius * Math.sin(angle));
        if (!MinecraftAccessor.getLevel().isLoaded(WorldUtils.toBlockPos(horiz))) {
            return null;
        }
        Vec3 ground = PathGeometryHelper.INSTANCE.findGroundBelow(horiz.add(0.0, 1.0, 0.0), 4);
        if (ground != null) {
            return ground;
        }
        boolean buoyant = !WorldUtils.getBlockStateOrCached(WorldUtils.toBlockPos(horiz))
            .getFluidState()
            .isEmpty()
            && MinecraftAccessor.getLevel().noCollision(
                player,
                player.getBoundingBox().move(horiz.subtract(player.position())).inflate(0.03, 0.0, 0.03)
            );
        return buoyant ? horiz : null;
    }

    public static boolean isValidVacuumStandPoint(
        LocalPlayer player,
        ArmorStand antStand,
        double engageRadius,
        Vec3 standPos
    ) {
        Vec3 eyePos = standPos.add(0.0, (double) player.getEyeHeight(), 0.0);
        Vec3 aimCenter = antStand.position().add(0.0, 0.5, 0.0);
        return eyePos.distanceTo(aimCenter) < engageRadius - 0.5
            && !isLineBlockedByOtherPlayer(eyePos, aimCenter);
    }

    public static List<BlockPos> scanNearbyAnthills(Vec3 playerPos, double radius) {
        List<BlockPos> result = new ArrayList<>();
        int bound = (int) radius + 1;
        int cx = (int) playerPos.x;
        int cy = (int) playerPos.y;
        int cz = (int) playerPos.z;
        double radiusSq = radius * radius;
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            cx - bound,
            cy - bound,
            cz - bound,
            cx + bound,
            cy + bound,
            cz + bound,
            entry -> {
                BlockPos pos = entry.pos;
                double dx = (double) pos.getX() + 0.5 - playerPos.x;
                double dy = (double) pos.getY() + 0.5 - playerPos.y;
                double dz = (double) pos.getZ() + 0.5 - playerPos.z;
                if (dx * dx + dy * dy + dz * dz <= radiusSq
                    && Objects.equals(entry.state.getBlock(), Blocks.POINTED_DRIPSTONE)
                    && MinecraftAccessor.getLevel().isLoaded(pos)) {
                    result.add(entry.toImmutablePos());
                }
            }
        );
        return result;
    }

    public static BlockPos findClosestUnskippedAnthill(
        List<BlockPos> anthills,
        Vec3 playerPos,
        Map<BlockPos, CooldownTimer> skippedAnthills
    ) {
        BlockPos best = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (BlockPos pos : anthills) {
            if (!skippedAnthills.containsKey(pos)) {
                double distSq = pos.distToCenterSqr(playerPos);
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    best = pos;
                }
            }
        }
        return best;
    }

    public static Vec3 findClosestAnthillMiningSpot(BlockPos anthillPos, LocalPlayer player) {
        Vec3 center = WorldUtils.centerOf(anthillPos);
        double reach = 4.5;
        int bound = (int) reach + 1;
        int cx = (int) center.x;
        int cy = (int) center.y;
        int cz = (int) center.z;
        double reachSq = reach * reach;
        List<BlockPos> solidBlocks = new ArrayList<>();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            cx - bound,
            cy - bound,
            cz - bound,
            cx + bound,
            cy + bound,
            cz + bound,
            entry -> {
                BlockState state = entry.state;
                BlockPos pos = entry.pos;
                double dx = (double) pos.getX() + 0.5 - center.x;
                double dy = (double) pos.getY() + 0.5 - center.y;
                double dz = (double) pos.getZ() + 0.5 - center.z;
                if (dx * dx + dy * dy + dz * dz <= reachSq
                    && MinecraftAccessor.getLevel().isLoaded(pos)
                    && !state.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty()) {
                    solidBlocks.add(entry.toImmutablePos());
                }
            }
        );
        Vec3 bestStand = null;
        double bestDist = Double.POSITIVE_INFINITY;
        for (BlockPos block : solidBlocks) {
            Vec3 ground = PathGeometryHelper.findGroundBelowDefault(
                PathGeometryHelper.INSTANCE,
                WorldUtils.topCenterOf(block),
                0,
                2,
                null
            );
            if (ground != null && canSeeAnthillFrom(anthillPos, player, ground)) {
                double dist = ground.distanceTo(player.position());
                if (dist < bestDist) {
                    bestDist = dist;
                    bestStand = ground;
                }
            }
        }
        return bestStand;
    }

    public static boolean canSeeAnthillFrom(BlockPos anthillPos, LocalPlayer player, Vec3 standPos) {
        Vec3 eyeFromStand = standPos.add(0.0, (double) player.getEyeHeight(), 0.0);
        return Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            anthillPos,
            4.0,
            eyeFromStand,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2024,
            null
        ) != null;
    }

    public static String resolveMacroStatusText(
        AntMacroFeature feature,
        CooldownTimer postMineTimer,
        ArmorStand protectedQueen,
        ArmorStand currentAnt,
        boolean approachingAnt,
        int toolSlot,
        BlockPos anthillPos
    ) {
        if (feature.isPaused()) {
            return "Paused";
        }
        if (postMineTimer != null) {
            return "Waiting for Ants";
        }
        if (protectedQueen != null) {
            return "Clearing Queen's Ants";
        }
        if (currentAnt != null && matchesSkullTexture(currentAnt, QUEEN_ANT_TEXTURE_HASH)) {
            return approachingAnt ? "Approaching Queen Ant" : "Vacuuming Queen Ant";
        }
        if (approachingAnt) {
            return "Approaching Ant";
        }
        if (currentAnt != null) {
            return "Vacuuming Ant";
        }
        if (toolSlot == -1) {
            return "Waiting for Ants";
        }
        if (BlockMiningController.INSTANCE.isRunning()) {
            return "Mining Anthill";
        }
        return anthillPos != null ? "Approaching Anthill" : "Searching";
    }

    public static void tickActiveAntCheck(AntMacroFeature feature, LocalPlayer player) {
        ArmorStand current = AntMacroFeature.armorStand;
        if (current == null) {
            return;
        }
        if (current.isAlive() && !current.isRemoved() && MobHeadTextureUtil.matchesEntityAlt(current)) {
            if (current.distanceToSqr(player) > 1024.0) {
                boolean nearQueen = AntMacroFeature.activeArmorStand != null
                    && current.distanceToSqr(AntMacroFeature.activeArmorStand) <= 64.0;
                if (!nearQueen) {
                    feature.clearRuntimeState();
                }
            }
            return;
        }
        if (MinecraftAccessor.getInstance().options.keyUse.isDown()
            && current.level() == MinecraftAccessor.getLevel()
            && current.distanceToSqr(player) <= 1024.0) {
            AntMacroFeature.antsKilledStat.applyDistance(1.0);
            if (matchesSkullTexture(current, QUEEN_ANT_TEXTURE_HASH)) {
                AntMacroFeature.queensKilledStat.applyDistance(1.0);
            }
        }
        feature.clearRuntimeState();
    }

    public static void validateProtectedQueen(LocalPlayer player) {
        ArmorStand queen = AntMacroFeature.activeArmorStand;
        if (queen == null) {
            return;
        }
        boolean invalid = !queen.isAlive()
            || queen.isRemoved()
            || !MobHeadTextureUtil.matchesEntityAlt(queen)
            || queen.level() != MinecraftAccessor.getLevel()
            || queen.distanceToSqr(player) > 1024.0;
        if (invalid) {
            AntMacroFeature.activeArmorStand = null;
        }
    }

    public static void reconcileProtectedQueenGuards(AntMacroFeature feature, List<ArmorStand> allAnts) {
        ArmorStand queen = AntMacroFeature.activeArmorStand;
        if (queen == null) {
            return;
        }
        if (!hasWorkerAntsNearQueen(allAnts, queen)) {
            AntMacroFeature.activeArmorStand = null;
            feature.clearRuntimeState();
            if (!AntMacroFeature.ENTRIES_BY_KEY.containsKey(queen)) {
                AntMacroFeature.armorStand = queen;
            }
            return;
        }
        if (AntMacroFeature.armorStand != null && AntMacroFeature.armorStand.distanceToSqr(queen) > 25.0) {
            feature.clearRuntimeState();
        }
    }

    public static void dispatchMineOrWalk(AntMacroFeature feature, LocalPlayer player, BlockPos anthillPos) {
        Rotation directAim = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            anthillPos,
            4.5,
            null,
            false, false, false, false, false, false, false,
            null,
            2028,
            null
        );
        if (directAim != null) {
            feature.stopAllControllers();
            BlockMiningController.INSTANCE.executeNativeBlockPos(
                anthillPos,
                new BlockMiningController.MiningSettings(
                    AntMacroFeature::updateAntMacroDirect,
                    () -> AntMacroFeature.handleBlockPos(anthillPos)
                )
            );
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        Vec3 miningSpot = findClosestAnthillMiningSpot(anthillPos, player);
        if (miningSpot == null) {
            feature.skipOrFinishAnthill(anthillPos, "No reachable mining position for the anthill.");
            return;
        }
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(miningSpot),
            null,
            new PathfindingEngine.Settings(
                () -> AntMacroFeature.handleBlockPosNow(anthillPos),
                (Function1) reason -> AntMacroFeature.handleBlockPos(anthillPos, (String) reason),
                0.4
            ),
            null,
            10,
            null
        );
    }

    public static void recordCharmChat(String message) {
        MatchResult match = AntMacroFeature.DURATION_SECONDS_REGEX.matchEntire(message);
        if (match == null) {
            return;
        }
        Integer count = StringsKt.toIntOrNull(match.getGroupValues().get(2));
        if (count == null) {
            return;
        }
        MacroStatsTracker.NamedEntry stat = Objects.equals(match.getGroupValues().get(1), "Queen Ant")
            ? AntMacroFeature.queenAntShardsStat
            : AntMacroFeature.antShardsStat;
        stat.applyDistance((double) count.intValue());
    }
}
