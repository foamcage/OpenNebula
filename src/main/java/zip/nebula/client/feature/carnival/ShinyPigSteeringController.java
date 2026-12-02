package zip.nebula.client.feature.carnival;

import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;

public final class ShinyPigSteeringController {
    public static final String ORB_TEXTURE_LABEL =
        "ewogICJ0aW1lc3RhbXAiIDogMTYxODYwNjA5MDE0OSwKICAicHJvZmlsZUlkIiA6ICJhYTZhNDA5NjU4YTk0MDIwYmU3OGQwN2JkMzVlNTg5MyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiejE0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzgyY2RlMDY4ZTk5YTRmOThjMzFmODdiNGNjMDZiZTE0YjIyOWFjYTRmNzI4MWE0MTZjN2UyZjU1MzIyM2RiNzQiCiAgICB9CiAgfQp9";

    private ShinyPigSteeringController() {
    }

    public static Integer findShinyOrbHotbarSlot() {
        for (int slot = 0; slot <= 8; slot++) {
            String itemId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(slot));
            if (Objects.equals(itemId, "SHINY_ORB")) {
                return slot;
            }
        }
        return null;
    }

    public static void renderHighlights(ShinyPigMacroFeature feature, Render3DEvent event, Vec3 targetOrbPos) {
        float tickDelta = event.getTickDelta();
        Pig nearestPig = ShinyPigMacroFeature.findNearestPigWithDefaults(feature, null, 1, null);
        if (nearestPig != null) {
            AABB pigBox = MobHeadTextureUtil.resolveBoundsForEntity(nearestPig, tickDelta);
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, event, pigBox, ColorUtil.withAlpha(Color.PINK, 32), ColorUtil.withAlpha(Color.PINK, 64), 0.0, false, false, 56, null
            );
        }
        ArmorStand nearestOrb = ShinyPigMacroFeature.findNearestOrbWithDefaults(feature, null, false, 3, null);
        if (nearestOrb != null) {
            AABB orbBox = MobHeadTextureUtil.resolveBoundsForEntity(nearestOrb, tickDelta).inflate(0.3);
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, event, orbBox, ColorUtil.withAlpha(Color.ORANGE, 32), ColorUtil.withAlpha(Color.ORANGE, 64), 0.0, false, false, 56, null
            );
        }
        if (targetOrbPos != null) {
            Pig orbPig = findNearestClaimedPig(targetOrbPos);
            if (orbPig != null) {
                AABB redBox = MobHeadTextureUtil.resolveBoundsForEntity(orbPig, tickDelta);
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE, event, redBox, ColorUtil.withAlpha(Color.RED, 32), ColorUtil.withAlpha(Color.RED, 64), 0.0, false, false, 56, null
                );
            }
        }
    }

    public static boolean checkCatchingStall(Pig catchingPig, CooldownTimer claimTimeout) {
        if (catchingPig == null) {
            ShinyPigMacroFeature.lastStuckCheck = null;
            claimTimeout.reset();
            return false;
        }
        Pair<Vec3, Vec3> currentPositions = TuplesKt.to(MinecraftAccessor.getPlayer().position(), catchingPig.position());
        Pair previousPositions = ShinyPigMacroFeature.lastStuckCheck;
        if (previousPositions == null
                || WorldUtils.horizontalDistance(currentPositions.getFirst(), (Vec3) previousPositions.getFirst()) > 0.3
                || WorldUtils.horizontalDistance(currentPositions.getSecond(), (Vec3) previousPositions.getSecond()) > 0.3) {
            ShinyPigMacroFeature.lastStuckCheck = currentPositions;
            claimTimeout.reset();
            return false;
        }
        return CooldownTimer.hasElapsedWithDefaults(claimTimeout, false, 1, null);
    }

    public static String extractStandDisplayName(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        if (customName == null) {
            return null;
        }
        String text = customName.getString();
        if (text == null) {
            return null;
        }
        String parsed = NebulaRuntime.parseTextSecondary(text);
        return parsed != null ? StringsKt.trim(parsed).toString() : null;
    }

    public static boolean isPlayerNearEntity(Entity entity) {
        List<String> playerNames = MobHeadTextureUtil.resolveItemsForPlayer(MinecraftAccessor.getPlayer());
        if (playerNames.isEmpty()) {
            return false;
        }
        Iterator stands = MobHeadTextureUtil.resolveSequenceForEntity(entity).iterator();
        while (stands.hasNext()) {
            ArmorStand stand = (ArmorStand) stands.next();
            Component customName = stand.getCustomName();
            String raw = customName != null ? customName.getString() : null;
            String parsed = raw != null ? NebulaRuntime.parseTextSecondary(raw) : null;
            if (parsed != null && containsAnySubstring(parsed, playerNames)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAnySubstring(String text, Collection<String> candidates) {
        for (String candidate : candidates) {
            if (text.contains(candidate)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPigOutsideExclusion(Pig pig, AABB exclusionBox) {
        if (exclusionBox.contains(pig.position())) {
            return false;
        }
        BlockPos basePos = pig.blockPosition();
        if (isHeadroomBlocked(basePos.above()) || isHeadroomBlocked(basePos.above(2))) {
            return false;
        }
        for (int dx = -3; dx < 4; dx++) {
            for (int dz = -3; dz < 4; dz++) {
                for (int dy = 2; dy > -11; dy--) {
                    if (!WorldUtils.getBlockStateOrCached(basePos.offset(dx, dy, dz)).getFluidState().isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean isHeadroomBlocked(BlockPos pos) {
        BlockState state = WorldUtils.getBlockStateOrCached(pos);
        return !state.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty() || !state.getFluidState().isEmpty();
    }

    public static boolean isCandidatePig(Pig pig, Set<Integer> ignoredPigIds) {
        return pig.isAlive()
            && MobHeadTextureUtil.matchesEntityAlt(pig)
            && !ignoredPigIds.contains(pig.getId())
            && isPlayerNearEntity(pig);
    }

    public static boolean isShinyPigEntity(Pig pig, Set<Integer> ignoredPigIds, AABB exclusionBox) {
        return pig.isAlive()
            && MobHeadTextureUtil.matchesEntityAlt(pig)
            && MobHeadTextureUtil.resolveDistanceForEntityPrimary(pig) > 5.0E8
            && !ignoredPigIds.contains(pig.getId())
            && !isPlayerNearEntity(pig)
            && isPigOutsideExclusion(pig, exclusionBox);
    }

    public static boolean isOwnedOrUnclaimedPig(Pig pig) {
        List<String> standNames = SequencesKt.toList(
            SequencesKt.mapNotNull(
                MobHeadTextureUtil.resolveSequenceForEntity(pig),
                (Function1) stand -> extractStandDisplayName((ArmorStand) stand)
            )
        );
        List<String> selfNames = MobHeadTextureUtil.resolveItemsForPlayer(MinecraftAccessor.getPlayer());
        for (String standName : standNames) {
            if (containsAnySubstring(standName, selfNames)) {
                return true;
            }
        }
        return !isClaimedByNearbyRemotePlayer(pig.position(), standNames);
    }

    private static boolean isClaimedByNearbyRemotePlayer(Vec3 pigPos, List<String> standNames) {
        if (standNames.isEmpty()) {
            return false;
        }
        double radius = 5.0;
        AABB bounds = new AABB(
            pigPos.x - radius - 1.0, pigPos.y - radius - 1.0, pigPos.z - radius - 1.0,
            pigPos.x + radius + 1.0, pigPos.y + radius + 1.0, pigPos.z + radius + 1.0
        );
        Sequence players = SequencesKt.filter(
            SequencesKt.filter(
                SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), LootDropPredicate.INSTANCE),
                new NearbyEntityRadiusPredicate(pigPos, radius)
            ),
            (Function1) player -> ShinyPigMacroFeature.isRealPlayer((RemotePlayer) player)
        );
        Iterator iterator = players.iterator();
        while (iterator.hasNext()) {
            RemotePlayer otherPlayer = (RemotePlayer) iterator.next();
            String otherName = otherPlayer.getName().getString();
            for (String standName : standNames) {
                if (standName.contains(otherName)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static Pig findNearestClaimedPig(Vec3 origin) {
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), PigEntityPredicate.INSTANCE),
            (Function1) pig -> ShinyPigMacroFeature.isCandidatePig((Pig) pig)
        );
        Iterator iterator = filtered.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        Pig closest = (Pig) iterator.next();
        double closestDistSq = closest.position().distanceToSqr(origin);
        while (iterator.hasNext()) {
            Pig candidate = (Pig) iterator.next();
            double distSq = candidate.position().distanceToSqr(origin);
            if (Double.compare(closestDistSq, distSq) > 0) {
                closest = candidate;
                closestDistSq = distSq;
            }
        }
        return closest;
    }

    public static Pig findNearestUnclaimedPig() {
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), TargetPigPredicate.INSTANCE),
            (Function1) pig -> ShinyPigMacroFeature.isShinyPigEntity((Pig) pig)
        );
        Iterator iterator = filtered.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        Pig closest = (Pig) iterator.next();
        double closestDistSq = MinecraftAccessor.getPlayer().distanceToSqr(closest);
        while (iterator.hasNext()) {
            Pig candidate = (Pig) iterator.next();
            double distSq = MinecraftAccessor.getPlayer().distanceToSqr(candidate);
            if (Double.compare(closestDistSq, distSq) > 0) {
                closest = candidate;
                closestDistSq = distSq;
            }
        }
        return closest;
    }

    public static boolean matchesOrbTexture(ArmorStand stand) {
        return MobHeadTextureUtil.matchesEntityAlt(stand)
            && Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null), ORB_TEXTURE_LABEL);
    }

    public static boolean matchesShinyOrbStand(boolean requirePlayerOwner, ArmorStand armorStand) {
        return matchesOrbTexture(armorStand) && (!requirePlayerOwner || isPlayerNearEntity(armorStand));
    }

    public static ArmorStand findNearestOrbStand(Vec3 origin, boolean requirePlayerOwner) {
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), OrbStandPredicate.INSTANCE),
            (Function1) stand -> ShinyPigMacroFeature.matchesShinyOrbStand(requirePlayerOwner, (ArmorStand) stand)
        );
        Iterator iterator = filtered.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        ArmorStand closest = (ArmorStand) iterator.next();
        double closestDist = closest.position().distanceTo(origin);
        while (iterator.hasNext()) {
            ArmorStand candidate = (ArmorStand) iterator.next();
            double dist = candidate.position().distanceTo(origin);
            if (Double.compare(closestDist, dist) > 0) {
                closest = candidate;
                closestDist = dist;
            }
        }
        return closest;
    }

    public static String extractOrbPromptLabel(ArmorStand orbStand) {
        ArmorStand promptStand = MobHeadTextureUtil.resolveArmorStandForEntity(orbStand);
        return promptStand != null ? extractStandDisplayName(promptStand) : null;
    }

    public static Vec3 clampToNavigableSpot(Vec3 pos, double referenceY, double maxVerticalDelta) {
        SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(pos);
        if (surfaceInfo == null) {
            return null;
        }
        Vec3 snapped = new Vec3(surfaceInfo.getBlock().getX() + 0.5, surfaceInfo.getTop(), surfaceInfo.getBlock().getZ() + 0.5);
        return Math.abs(snapped.y - referenceY) <= maxVerticalDelta ? snapped : null;
    }

    public static Vec3 pushOutsideExclusionBox(Vec3 pos, AABB exclusionBox) {
        if (!exclusionBox.contains(pos)) {
            return pos;
        }
        Vec3 center = exclusionBox.getCenter();
        Vec3 offset = pos.subtract(center);
        Vec3 dirSource = offset.x * offset.x + offset.z * offset.z < 0.01
            ? MinecraftAccessor.getPlayer().position().subtract(center)
            : offset;
        Vec3 unitHoriz = new Vec3(dirSource.x, 0.0, dirSource.z).normalize();
        return MobHeadTextureUtil.transformVec(new Vec3(center.x + unitHoriz.x * 4.5, pos.y, center.z + unitHoriz.z * 4.5));
    }

    public static boolean isBehindPigTowardOrb(Vec3 candidate, Pig pig, Vec3 pushDir) {
        Vec3 fromPig = new Vec3(candidate.x - pig.getX(), 0.0, candidate.z - pig.getZ());
        return fromPig.lengthSqr() > 16.0
            || WorldUtils.horizontalDistance(candidate, MinecraftAccessor.getPlayer().position()) < 1.0
            || fromPig.dot(pushDir) <= -0.2;
    }

    public static Vec3 computeRoutePushVector(Pig pig, Vec3 orbPos) {
        Vec3 startPos = clampToNavigableSpot(pig.position(), pig.getY(), 2.0);
        Vec3 endPos = clampToNavigableSpot(orbPos, orbPos.y, 3.0);
        if (startPos == null || endPos == null) {
            return null;
        }
        PathResult pathResult = PathfindingEngine.resolveWalkRoute(
            PathfindingEngine.INSTANCE, startPos, endPos, DurationKt.toDuration(50, DurationUnit.MILLISECONDS), null, null, false, false, 120, null
        );
        KeyNode targetNode = selectLookaheadKeyNode(pathResult != null ? pathResult.getKeynodes() : null, pig.position());
        Vec3 nodePos = targetNode != null ? targetNode.createPosition() : null;
        Vec3 rawDir = nodePos != null ? nodePos.subtract(pig.position()) : orbPos.subtract(pig.position());
        return new Vec3(rawDir.x, 0.0, rawDir.z);
    }

    private static KeyNode selectLookaheadKeyNode(List<KeyNode> keynodes, Vec3 pigPos) {
        if (keynodes == null || keynodes.isEmpty()) {
            return null;
        }
        for (KeyNode node : CollectionsKt.drop(keynodes, 1)) {
            if (WorldUtils.horizontalDistance(node.createPosition(), pigPos) >= 3.0) {
                return node;
            }
        }
        return CollectionsKt.lastOrNull(keynodes);
    }

    public static void steerPigTowardOrb(Pig pig, Vec3 pushDir, AABB exclusionBox) {
        Vec3 normalizedDir = pushDir != null ? pushDir.normalize() : null;
        Vec3 behindSpot = null;
        if (normalizedDir != null) {
            Vec3 candidateSpot = pushOutsideExclusionBox(pig.position().subtract(normalizedDir.scale(2.4)), exclusionBox);
            behindSpot = clampToNavigableSpot(candidateSpot, pig.getY(), 2.0);
        }

        boolean stuckAtPig = ShinyPigMacroFeature.failedPigPos != null
            && ShinyPigMacroFeature.failedPigPos.distanceTo(pig.position()) < 0.2;
        Vec3 approachTarget = stuckAtPig || behindSpot == null ? pig.position() : behindSpot;
        boolean closeToPig = approachTarget.distanceToSqr(pig.position()) < 0.01;

        if (ShinyPigMacroFeature.failedPigPos != null && ShinyPigMacroFeature.failedPigPos.distanceTo(approachTarget) <= 0.6) {
            return;
        }

        ShinyPigMacroFeature.failedPigPos = approachTarget;
        SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(approachTarget);
        WalkSettings walkSettings = new WalkSettings(
            (Function1) vec -> ShinyPigMacroFeature.isValidApproachPoint(closeToPig, normalizedDir, pig, (Vec3) vec)
        );
        PathfindingEngine.handlePathfindingEngine(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(
                (Function1) str -> ShinyPigMacroFeature.onApproachFailed(pig, (String) str), 0.45, pig.getEyePosition(), walkSettings
            ),
            2,
            null
        );
    }

    public static final class PigEntityPredicate implements Function1 {
        public static final PigEntityPredicate INSTANCE = new PigEntityPredicate();

        public final Boolean isPigEntity(Object obj) {
            return obj instanceof Pig;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isPigEntity(obj);
        }
    }

    public static final class OrbStandPredicate implements Function1 {
        public static final OrbStandPredicate INSTANCE = new OrbStandPredicate();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class TargetPigPredicate implements Function1 {
        public static final TargetPigPredicate INSTANCE = new TargetPigPredicate();

        public final Boolean isPigEntity(Object obj) {
            return obj instanceof Pig;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isPigEntity(obj);
        }
    }

    public static final class NearbyEntityRadiusPredicate implements Function1 {
        public final Vec3 center;
        public final double maxDistance;

        public NearbyEntityRadiusPredicate(Vec3 center, double maxDistance) {
            this.center = center;
            this.maxDistance = maxDistance;
        }

        public final Boolean isWithinRadius(Entity entity) {
            return entity.position().distanceTo(this.center) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isWithinRadius((Entity) obj);
        }
    }

    public static final class LootDropPredicate implements Function1 {
        public static final LootDropPredicate INSTANCE = new LootDropPredicate();

        public final Boolean isRemotePlayer(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isRemotePlayer(obj);
        }
    }
}
