package zip.nebula.client.feature.rift.mining;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.rift.navigation.RiftWeaponSelector;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class LivingMetalOreScanner {
    public static final AABB CAVE_REGION_BOUNDS = new AABB(3.0, 60.0, -220.0, 50.0, 77.0, -152.0);
    public static final AABB STILLNESS_REGION_BOUNDS = new AABB(-32.0, 44.0, -224.0, 60.0, 55.0, -170.0);

    private static final double SCAN_RADIUS = 48.0;
    private static final double LOOK_AT_RANGE = 10.0;

    private LivingMetalOreScanner() {
    }

    public static BlockPos findBestOreTarget(Cache<BlockPos, Unit> rejectedOreCache) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        AABB activeRegion = STILLNESS_REGION_BOUNDS.contains(playerPos) ? STILLNESS_REGION_BOUNDS : CAVE_REGION_BOUNDS;
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        int boundRadius = (int) SCAN_RADIUS + 1;
        int centerX = (int) eyePos.x;
        int centerY = (int) eyePos.y;
        int centerZ = (int) eyePos.z;
        double maxDistSq = SCAN_RADIUS * SCAN_RADIUS;
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        double[] bestScore = {Double.MAX_VALUE};
        BlockPos[] bestPos = {null};
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            centerX - boundRadius,
            centerY - boundRadius,
            centerZ - boundRadius,
            centerX + boundRadius,
            centerY + boundRadius,
            centerZ + boundRadius,
            entry -> {
                if (!isEligibleOreBlock(entry.pos, entry.state, eyePos, maxDistSq, activeRegion, rejectedOreCache)) {
                    return;
                }
                double score = scoreOreCandidate(entry.pos);
                if (score < bestScore[0]) {
                    bestScore[0] = score;
                    bestPos[0] = entry.toImmutablePos();
                }
            }
        );
        return bestPos[0];
    }

    private static boolean isEligibleOreBlock(
        BlockPos pos,
        BlockState state,
        Vec3 eyePos,
        double maxDistSq,
        AABB regionBounds,
        Cache<BlockPos, Unit> rejectedOreCache
    ) {
        double dx = pos.getX() + 0.5 - eyePos.x;
        double dy = pos.getY() + 0.5 - eyePos.y;
        double dz = pos.getZ() + 0.5 - eyePos.z;
        if (dx * dx + dy * dy + dz * dz > maxDistSq) {
            return false;
        }
        if (!Objects.equals(state.getBlock(), Blocks.LAPIS_ORE)) {
            return false;
        }
        return rejectedOreCache.getIfPresent(pos) == null && regionBounds.contains(WorldUtils.centerOf(pos));
    }

    public static double scoreOreCandidate(BlockPos orePos) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        int yDelta = Math.abs(orePos.getY() - MinecraftAccessor.getPlayer().blockPosition().getY());
        double score = WorldUtils.centerOf(orePos).distanceTo(playerPos) + yDelta * 8.0;
        if (!hasDirectLineOfSight(orePos)) {
            score += 100.0;
        }
        return score;
    }

    public static boolean hasDirectLineOfSight(BlockPos pos) {
        BlockHitResult hit = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            WorldUtils.centerOf(pos),
            false,
            false,
            false,
            false,
            null,
            124,
            null
        );
        return hit.getType() == Type.BLOCK && Objects.equals(hit.getBlockPos(), pos);
    }

    public static BlockPos findStandPosForOre(BlockPos orePos, Cache<BlockPos, Unit> rejectedStandCache) {
        BlockPos playerBlockPos = MinecraftAccessor.getPlayer().blockPosition();
        BlockPos bestStand = null;
        double bestCost = Double.MAX_VALUE;
        for (BlockPos rawCandidate : BlockPos.betweenClosed(orePos.offset(-6, -6, -6), orePos.offset(6, 2, 6))) {
            BlockPos candidate = rawCandidate.immutable();
            if (rejectedStandCache.getIfPresent(candidate) != null) {
                continue;
            }
            if (!isValidStandSpotForOre(orePos, candidate)) {
                continue;
            }
            double cost = WorldUtils.blockDistance(candidate, playerBlockPos) * 2.0 + WorldUtils.blockDistance(candidate, orePos);
            if (cost < bestCost) {
                bestCost = cost;
                bestStand = candidate;
            }
        }
        return bestStand;
    }

    public static boolean isValidStandSpotForOre(BlockPos orePos, BlockPos standPos) {
        BlockState state = WorldUtils.getBlockStateOrCached(standPos);
        if (state.getBlock() instanceof FenceBlock) {
            return false;
        }
        VoxelShape collisionShape = state.getCollisionShape(MinecraftAccessor.getLevel(), standPos);
        double maxY = collisionShape.max(Axis.Y);
        if (maxY <= 0.0 || !PlayerSpatialUtil.isStandableBlock(standPos)) {
            return false;
        }
        Vec3 feetVec = new Vec3(standPos.getX() + 0.5, standPos.getY() + maxY, standPos.getZ() + 0.5);
        Vec3 eyeVec = feetVec.add(0.0, MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        Rotation aim = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            orePos,
            MinecraftAccessor.getPlayer().blockInteractionRange() - 0.5,
            eyeVec,
            true,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2016,
            null
        );
        return aim != null;
    }

    public static boolean isCrosshairOnBlock(BlockPos pos) {
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        return hit instanceof BlockHitResult blockHit && Objects.equals(blockHit.getBlockPos(), pos);
    }

    public static Vec3 resolveLookAtPoint(BlockPos orePos) {
        Rotation rot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            orePos,
            LOOK_AT_RANGE,
            null,
            true,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2020,
            null
        );
        if (rot == null) {
            return WorldUtils.centerOf(orePos);
        }
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            rot,
            LOOK_AT_RANGE,
            false,
            false,
            false,
            false,
            null,
            240,
            null
        );
        if (hit.getType() == Type.BLOCK && Objects.equals(hit.getBlockPos(), orePos)) {
            return hit.getLocation();
        }
        return WorldUtils.centerOf(orePos);
    }

    public static boolean isAdjacentWithinOneBlock(BlockPos a, BlockPos b) {
        return Math.abs(b.getX() - a.getX()) <= 1
            && Math.abs(b.getY() - a.getY()) <= 1
            && Math.abs(b.getZ() - a.getZ()) <= 1;
    }

    public static List<BlockPos> collectNeighboringLapisOres(BlockPos origin) {
        List<BlockPos> ores = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos neighbor = origin.offset(dx, dy, dz).immutable();
                    if (Objects.equals(WorldUtils.getBlockStateOrCached(neighbor).getBlock(), Blocks.LAPIS_ORE)) {
                        ores.add(neighbor);
                    }
                }
            }
        }
        return ores;
    }

    public static BlockPos findClosestMovedLapisOre(BlockPos previousOrePos, Cache<BlockPos, Unit> preExistingNeighbors) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos bestPos = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos candidate = previousOrePos.offset(dx, dy, dz);
                    if (preExistingNeighbors.getIfPresent(candidate) != null) {
                        continue;
                    }
                    if (!Objects.equals(WorldUtils.getBlockStateOrCached(candidate).getBlock(), Blocks.LAPIS_ORE)) {
                        continue;
                    }
                    double dist = WorldUtils.distanceFromCorner(candidate, playerPos);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestPos = candidate;
                    }
                }
            }
        }
        return bestPos;
    }

    public static Integer findHotbarPickaxeSlot() {
        var inventory = MinecraftAccessor.getPlayer().getInventory();
        if (RiftWeaponSelector.matchesItemStack(inventory.getSelectedItem())) {
            return inventory.getSelectedSlot();
        }
        for (int slot = 0; slot <= 8; slot++) {
            if (RiftWeaponSelector.matchesItemStack(inventory.getItem(slot))) {
                return slot;
            }
        }
        return null;
    }

    public static boolean hasPickaxeInInventory() {
        for (Object rawItem : SkyBlockMenuHelper.INSTANCE.getItemsFallback()) {
            if (rawItem instanceof ItemStack stack && RiftWeaponSelector.matchesItemStack(stack)) {
                return true;
            }
        }
        return false;
    }

    public static int selectSwapTargetHotbarSlot() {
        var inventory = MinecraftAccessor.getPlayer().getInventory();
        for (int slot = 0; slot <= 8; slot++) {
            if (inventory.getItem(slot).isEmpty()) {
                return slot;
            }
        }
        int selectedSlot = inventory.getSelectedSlot();
        return !SkyBlockMenuHelper.INSTANCE.canHandleCount(selectedSlot) ? selectedSlot : 7;
    }
}
