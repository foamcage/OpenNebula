package zip.nebula.client.feature.rift.farming;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature.BerberisField;
import zip.nebula.client.skyblock.item.CraftingIngredient;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class BerberisFieldScanner {
    public static final List<BlockPos> FIELD_SEED_POSITIONS = List.of(
        new BlockPos(-34, 69, -143),
        new BlockPos(-49, 69, -123),
        new BlockPos(-68, 70, -134),
        new BlockPos(-80, 71, -161),
        new BlockPos(-65, 71, -183),
        new BlockPos(-29, 70, -179)
    );

    public static final CraftingRecipe FUEL_INJECTOR_RECIPE = new CraftingRecipe(
        "Berberis Fuel Injector",
        Arrays.asList(
            null,
            new CraftingIngredient("Wilted Berberis", 48),
            null,
            new CraftingIngredient("Wilted Berberis", 48),
            new CraftingIngredient("Wilted Berberis", 48),
            new CraftingIngredient("Wilted Berberis", 48),
            new CraftingIngredient("Wilted Berberis", 48),
            new CraftingIngredient("Wilted Berberis", 48),
            new CraftingIngredient("Wilted Berberis", 48)
        )
    );

    private static final double MAX_FIELD_RADIUS = 128.0;
    private static final double BUSH_HIT_RANGE = 4.5;

    private BerberisFieldScanner() {
    }

    public static List<BerberisField> discoverFields() {
        List<BerberisField> fields = new ArrayList<>();
        for (BlockPos seed : FIELD_SEED_POSITIONS) {
            Set<BlockPos> farmland = floodFillFarmland(seed);
            if (!farmland.isEmpty()) {
                fields.add(new BerberisField(seed, farmland));
            }
        }
        return fields;
    }

    public static Set<BlockPos> floodFillFarmland(BlockPos seed) {
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(seed).getBlock(), Blocks.FARMLAND)) {
            return Collections.emptySet();
        }
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(seed);
        queue.add(seed);
        while (!queue.isEmpty()) {
            BlockPos current = queue.removeFirst();
            enqueueNeighborFarmland(seed, current, visited, queue);
        }
        return visited;
    }

    private static void enqueueNeighborFarmland(
        BlockPos seed,
        BlockPos center,
        Set<BlockPos> visited,
        ArrayDeque<BlockPos> queue
    ) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos neighbor = center.offset(dx, dy, dz);
                    if (visited.contains(neighbor) || WorldUtils.blockDistance(neighbor, seed) > MAX_FIELD_RADIUS) {
                        continue;
                    }
                    if (Objects.equals(WorldUtils.getBlockStateOrCached(neighbor).getBlock(), Blocks.FARMLAND)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }
    }

    public static BerberisField selectFieldByPriority(
        List<BerberisField> candidates,
        int selectionMode,
        BlockPos previousSeed
    ) {
        if (candidates.isEmpty()) {
            return null;
        }
        return switch (selectionMode) {
            case 1 -> selectSmallestField(candidates);
            case 2 -> selectStandingOrPreviousOrNearest(candidates, previousSeed);
            default -> selectNearestField(candidates);
        };
    }

    private static BerberisField selectSmallestField(List<BerberisField> candidates) {
        BerberisField smallest = candidates.get(0);
        int smallestSize = smallest.getBlocks().size();
        for (int i = 1; i < candidates.size(); i++) {
            BerberisField field = candidates.get(i);
            int size = field.getBlocks().size();
            if (size < smallestSize) {
                smallest = field;
                smallestSize = size;
            }
        }
        return smallest;
    }

    @SuppressWarnings("unchecked")
    private static BerberisField selectStandingOrPreviousOrNearest(
        List<BerberisField> candidates,
        BlockPos previousSeed
    ) {
        BlockPos belowFeet = MinecraftAccessor.getPlayer().blockPosition().below();
        for (BerberisField field : candidates) {
            if (containsColumn((Set<BlockPos>) field.getBlocks(), belowFeet.getX(), belowFeet.getZ())) {
                return field;
            }
        }
        if (previousSeed != null) {
            for (BerberisField field : candidates) {
                if (Objects.equals(field.getSeed(), previousSeed)) {
                    return field;
                }
            }
        }
        return selectNearestField(candidates);
    }

    private static boolean containsColumn(Set<BlockPos> blocks, int x, int z) {
        for (BlockPos pos : blocks) {
            if (pos.getX() == x && pos.getZ() == z) {
                return true;
            }
        }
        return false;
    }

    private static BerberisField selectNearestField(List<BerberisField> candidates) {
        BlockPos playerPos = MinecraftAccessor.getPlayer().blockPosition();
        BerberisField nearest = candidates.get(0);
        double nearestDist = WorldUtils.blockDistance(nearest.getSeed(), playerPos);
        for (int i = 1; i < candidates.size(); i++) {
            BerberisField field = candidates.get(i);
            double dist = WorldUtils.blockDistance(field.getSeed(), playerPos);
            if (dist < nearestDist) {
                nearest = field;
                nearestDist = dist;
            }
        }
        return nearest;
    }

    public static boolean isFieldOccupiedByOtherPlayer(Set<BlockPos> fieldBlocks) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null || level.players() == null || fieldBlocks.isEmpty()) {
            return false;
        }
        var self = MinecraftAccessor.getPlayer();
        for (AbstractClientPlayer player : level.players()) {
            if (Objects.equals(player, self) || !MobHeadTextureUtil.matchesPlayerPrimary(player)) {
                continue;
            }
            if (isBlockNearFieldColumn(fieldBlocks, player.blockPosition(), 5)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isOtherPlayerWithinRange(double maxDistance) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null || level.players() == null) {
            return false;
        }
        var self = MinecraftAccessor.getPlayer();
        for (AbstractClientPlayer player : level.players()) {
            if (!Objects.equals(player, self)
                && MobHeadTextureUtil.matchesPlayerPrimary(player)
                && player.distanceTo(self) <= maxDistance) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public static boolean isPositionInsideField(BerberisField field, BlockPos pos) {
        if (field == null) {
            return false;
        }
        return isBlockNearFieldColumn((Set<BlockPos>) field.getBlocks(), pos, 4);
    }

    private static boolean isBlockNearFieldColumn(Set<BlockPos> fieldBlocks, BlockPos target, int maxVerticalDelta) {
        for (BlockPos block : fieldBlocks) {
            if (block.getX() == target.getX()
                && block.getZ() == target.getZ()
                && Math.abs(block.getY() - target.getY()) <= maxVerticalDelta) {
                return true;
            }
        }
        return false;
    }

    public static List<BlockPos> collectActiveBushPositions(
        Set<BlockPos> farmlandBlocks,
        Cache<BlockPos, Unit> rejectedCache
    ) {
        List<BlockPos> bushes = new ArrayList<>();
        for (BlockPos farmland : farmlandBlocks) {
            BlockPos cropPos = farmland.above();
            if (rejectedCache.getIfPresent(cropPos) != null) {
                continue;
            }
            if (Objects.equals(WorldUtils.getBlockStateOrCached(cropPos).getBlock(), Blocks.DEAD_BUSH)) {
                bushes.add(cropPos);
            }
        }
        return bushes;
    }

    public static boolean canHitBushFromFeet(BlockPos feetPos, BlockPos bushPos) {
        Vec3 eye = WorldUtils.bottomCenterOf(feetPos).add(0.0, MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        Vec3 bushCenter = WorldUtils.centerOf(bushPos);
        if (eye.distanceTo(bushCenter) > BUSH_HIT_RANGE) {
            return false;
        }
        BlockHitResult ray = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            eye,
            bushCenter,
            false,
            false,
            false,
            false,
            null,
            124,
            null
        );
        return RaycastUtil.INSTANCE.didHitBlock(ray, bushPos);
    }

    @SuppressWarnings("unchecked")
    public static BlockPos findFieldStandSpotForBush(
        BerberisField field,
        BlockPos bushPos,
        boolean preferCloseToBush
    ) {
        if (field == null) {
            return null;
        }
        Set<BlockPos> fieldBlocks = (Set<BlockPos>) field.getBlocks();
        BlockPos referencePos = preferCloseToBush ? bushPos : MinecraftAccessor.getPlayer().blockPosition();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        double[] bestDist = {Double.MAX_VALUE};
        BlockPos[] bestStand = {null};
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            bushPos.getX() - 3,
            bushPos.getY() - 3,
            bushPos.getZ() - 3,
            bushPos.getX() + 3,
            bushPos.getY() + 2,
            bushPos.getZ() + 3,
            entry -> {
                if (!fieldBlocks.contains(entry.pos)) {
                    return;
                }
                if (!PlayerSpatialUtil.isStandableBlockState(entry.pos, entry.state)) {
                    return;
                }
                if (!canHitBushFromFeet(entry.pos, bushPos)) {
                    return;
                }
                double dist = WorldUtils.blockDistance(entry.pos, referencePos);
                if (dist < bestDist[0]) {
                    bestDist[0] = dist;
                    bestStand[0] = entry.toImmutablePos();
                }
            }
        );
        return bestStand[0];
    }

    public static BlockPos findNearestStandableAroundHint(BlockPos center) {
        BlockPos playerPos = MinecraftAccessor.getPlayer().blockPosition();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        double[] bestDist = {Double.MAX_VALUE};
        BlockPos[] bestPos = {null};
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            center.getX() - 4,
            center.getY() - 3,
            center.getZ() - 4,
            center.getX() + 4,
            center.getY() + 3,
            center.getZ() + 4,
            entry -> {
                if (!PlayerSpatialUtil.isStandableBlockState(entry.pos, entry.state)) {
                    return;
                }
                double dist = WorldUtils.blockDistance(entry.pos, playerPos);
                if (dist < bestDist[0]) {
                    bestDist[0] = dist;
                    bestPos[0] = entry.toImmutablePos();
                }
            }
        );
        return bestPos[0];
    }

    public static boolean isCrosshairOnBlock(BlockPos pos) {
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        return hit instanceof BlockHitResult blockHit
            && blockHit.getType() == Type.BLOCK
            && Objects.equals(blockHit.getBlockPos(), pos);
    }

    public static boolean isCrosshairOnArmorStand() {
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        return hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof ArmorStand;
    }

    public static boolean containsEntityById(List<ItemEntity> entities, ItemEntity candidate) {
        for (ItemEntity item : entities) {
            if (item.getId() == candidate.getId()) {
                return true;
            }
        }
        return false;
    }
}
