package zip.nebula.client.feature.misc;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.misc.AlchemyBrewingCycleExecutor.BrewingStand;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class AlchemyStandWorldScanner {
    private static final double STAND_SCAN_RADIUS = 14.0;
    private static final double STAND_INTERACT_REACH = 3.5;

    public static final Set<Vec3> STAND_AIM_OFFSETS = Set.of(
        new Vec3(0.25, 0.125, 0.25),
        new Vec3(0.25, 0.125, 0.5),
        new Vec3(0.25, 0.125, 0.75),
        new Vec3(0.5, 0.125, 0.25),
        new Vec3(0.5, 0.125, 0.5),
        new Vec3(0.5, 0.125, 0.75),
        new Vec3(0.75, 0.125, 0.25),
        new Vec3(0.75, 0.125, 0.5),
        new Vec3(0.75, 0.125, 0.75)
    );

    private AlchemyStandWorldScanner() {
    }

    public static void renderTrackedBrewingStands(Render3DEvent render3DEvent, List<BrewingStand> stands) {
        for (BrewingStand stand : stands) {
            BlockPos pos = stand.getPos();
            Vec3 baseCenter = new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            String timerLabel;
            Color timerColor;
            if (stand.isBrewingActive()) {
                float remainingSec = (float) KotlinStdlib.durationInWholeMillis(stand.getRemainingBrewDuration()) / 1000.0F;
                timerLabel = String.format("(%.2f s)", remainingSec);
                float ratio = RangesKt.coerceIn(remainingSec / 20.0F, 0.0F, 1.0F);
                timerColor = Color.getHSBColor((1.0F - ratio) * 0.33F, 1.0F, 1.0F);
            } else {
                timerLabel = "Ready";
                timerColor = Color.GREEN;
            }
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, new Vec3(baseCenter.x, baseCenter.y + 1.8, baseCenter.z),
                Component.literal(timerLabel), timerColor, false, 0.75, false, 0.0F, null, 224, null
            );
            if (!stand.getPotionName().isEmpty()) {
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE, render3DEvent, new Vec3(baseCenter.x, baseCenter.y + 1.5, baseCenter.z),
                    Component.literal(stand.getPotionName()), Color.CYAN, false, 0.5, false, 0.0F, null, 224, null
                );
            }
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, new AABB(pos),
                ColorUtil.withAlpha(Color.CYAN, 30), ColorUtil.withAlpha(Color.CYAN, 80), 0.0, false, false, 56, null
            );
        }
    }

    public static List<BrewingStand> syncNearbyStandsAtPlayerY(List<BrewingStand> trackedStands) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        int playerBlockY = MinecraftAccessor.getPlayer().blockPosition().getY();
        int radius = (int) STAND_SCAN_RADIUS + 1;
        int centerX = (int) playerPos.x;
        int centerY = (int) playerPos.y;
        int centerZ = (int) playerPos.z;
        double maxDistSq = STAND_SCAN_RADIUS * STAND_SCAN_RADIUS;
        Function2 isBrewingStand = BlockQueryUtil.isAnyBlock(new Block[] {Blocks.BREWING_STAND});
        List<BlockPos> foundPositions = new ArrayList<>();
        CachedBlockAccessor blockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());

        BlockQueryUtil.forEachBlockInBox(
            blockAccessor,
            centerX - radius, centerY - radius, centerZ - radius,
            centerX + radius, centerY + radius, centerZ + radius,
            entry -> {
                BlockPos pos = entry.pos;
                BlockState state = entry.state;
                double dx = pos.getX() + 0.5 - playerPos.x;
                double dy = pos.getY() + 0.5 - playerPos.y;
                double dz = pos.getZ() + 0.5 - playerPos.z;
                if (dx * dx + dy * dy + dz * dz <= maxDistSq && (Boolean) isBrewingStand.invoke(pos, state)) {
                    foundPositions.add(entry.toImmutablePos());
                }
            }
        );

        List<BrewingStand> standsOnFloor = new ArrayList<>();
        for (BlockPos pos : foundPositions) {
            if (pos.getY() != playerBlockY) {
                continue;
            }
            BrewingStand existing = findTrackedStand(trackedStands, pos);
            if (existing == null) {
                existing = new BrewingStand(pos);
                trackedStands.add(existing);
            }
            standsOnFloor.add(existing);
        }
        return standsOnFloor;
    }

    private static BrewingStand findTrackedStand(List<BrewingStand> trackedStands, BlockPos pos) {
        for (BrewingStand stand : trackedStands) {
            if (Objects.equals(stand.getPos(), pos)) {
                return stand;
            }
        }
        return null;
    }

    public static BrewingStand selectClosestActionableStand(List<BrewingStand> stands, boolean hasBaseBottles) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BrewingStand closest = null;
        double bestDist = Double.MAX_VALUE;
        for (BrewingStand stand : stands) {
            if (stand.isBrewingActive()
                || Objects.equals(stand.getPotionName(), "\u00a7cMixed")
                || Objects.equals(stand.getPotionName(), "\u00a7cNo Ingredient")
                || (Objects.equals(stand.getPotionName(), "\u00a77Empty") && !hasBaseBottles)) {
                continue;
            }
            double horizDist = WorldUtils.horizontalDistance(WorldUtils.centerOf(stand.getPos()), playerPos);
            if (closest == null || Double.compare(horizDist, bestDist) < 0) {
                closest = stand;
                bestDist = horizDist;
            }
        }
        return closest;
    }

    public static boolean areAllTrackedStandsUnusableAndIdle(List<BrewingStand> trackedStands) {
        boolean anyBrewing = false;
        boolean allEmptyOrInvalid = true;
        for (BrewingStand stand : trackedStands) {
            if (stand.isBrewingActive()) {
                anyBrewing = true;
                allEmptyOrInvalid = false;
                break;
            }
            String label = stand.getPotionName();
            if (!Objects.equals(label, "\u00a77Empty")
                && !Objects.equals(label, "\u00a7cMixed")
                && !Objects.equals(label, "\u00a7cNo Ingredient")) {
                allEmptyOrInvalid = false;
                break;
            }
        }
        return allEmptyOrInvalid && !anyBrewing;
    }

    public static BlockPos findClosestAdjacentSupportBlock(BlockPos standPos) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos[] neighbors = new BlockPos[] {standPos.north(), standPos.south(), standPos.east(), standPos.west()};
        BlockPos closestAirSpot = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos candidate : neighbors) {
            if (!WorldUtils.getBlockStateOrCached(candidate).isAir()
                || !WorldUtils.getBlockStateOrCached(candidate.above()).isAir()
                || WorldUtils.getBlockStateOrCached(candidate.below())
                    .getCollisionShape(MinecraftAccessor.getLevel(), candidate.below())
                    .isEmpty()) {
                continue;
            }
            double dist = WorldUtils.distanceFromCorner(candidate, playerPos);
            if (closestAirSpot == null || Double.compare(dist, bestDist) < 0) {
                closestAirSpot = candidate;
                bestDist = dist;
            }
        }
        return closestAirSpot != null ? closestAirSpot.below() : null;
    }

    public static boolean canHitStandFromEye(BlockPos standPos, Vec3 hitPoint, Vec3 eyePos) {
        if (eyePos.distanceTo(hitPoint) > STAND_INTERACT_REACH) {
            return false;
        }
        BlockHitResult hitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, Rotation.COMPANION.resolveRotationSecondary(hitPoint, eyePos),
            STAND_INTERACT_REACH, false, false, false, false, null, 248, null
        );
        return hitResult.getType() == Type.BLOCK && Objects.equals(hitResult.getBlockPos(), standPos);
    }

    public static Vec3 findVisibleStandAimPoint(BlockPos standPos) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        Vec3 bestPoint = null;
        double bestDist = Double.MAX_VALUE;
        for (Vec3 offset : STAND_AIM_OFFSETS) {
            Vec3 candidate = new Vec3(
                standPos.getX() + offset.x, standPos.getY() + offset.y, standPos.getZ() + offset.z
            );
            double dist = eyePosition.distanceTo(candidate);
            if (dist <= STAND_INTERACT_REACH && dist <= bestDist && canHitStandFromEye(standPos, candidate, eyePosition)) {
                bestDist = dist;
                bestPoint = candidate;
            }
        }
        return bestPoint;
    }
}
