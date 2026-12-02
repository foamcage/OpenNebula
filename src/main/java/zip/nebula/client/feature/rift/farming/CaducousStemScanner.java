package zip.nebula.client.feature.rift.farming;

import com.github.benmanes.caffeine.cache.Cache;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature.ConditionPredicate;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature.ItemEntityFilter;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature.StemTarget;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class CaducousStemScanner {
    private static final double SCAN_RADIUS = 60.0;
    private static final double STEM_REACH = 3.75;
    private static final double DROP_COLLECT_RADIUS = 4.0;

    private CaducousStemScanner() {
    }

    public static boolean isStemBlock(BlockState state) {
        Block block = state.getBlock();
        return Objects.equals(block, Blocks.ROSE_BUSH) || Objects.equals(block, Blocks.SUNFLOWER);
    }

    public static boolean isStemBlockAt(BlockPos pos) {
        return isStemBlock(WorldUtils.getBlockStateOrCached(pos));
    }

    public static Rotation computeStemAim(BlockPos targetPos, Vec3 eyePos) {
        return Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            targetPos,
            STEM_REACH,
            eyePos,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2040,
            null
        );
    }

    public static boolean isCrosshairOnBlock(BlockPos targetPos) {
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        return hit != null
            && hit.getType() == Type.BLOCK
            && hit instanceof BlockHitResult blockHit
            && Objects.equals(blockHit.getBlockPos(), targetPos);
    }

    public static StemTarget findNearestStemTarget(Cache<BlockPos, Unit> rejectedBasesCache) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List<BlockPos> roseBushBlocks = scanRoseBushPositions(playerPos);
        Set<BlockPos> distinctBases = new LinkedHashSet<>();
        for (BlockPos pos : roseBushBlocks) {
            BlockPos base = resolveStemBase(pos);
            if (base != null && rejectedBasesCache.getIfPresent(base) == null) {
                distinctBases.add(base);
            }
        }
        StemTarget bestTarget = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos base : distinctBases) {
            StemTarget target = buildStemTarget(base);
            if (target == null) {
                continue;
            }
            double dist = WorldUtils.distanceFromCorner(target.getBase(), playerPos);
            if (dist < bestDist) {
                bestDist = dist;
                bestTarget = target;
            }
        }
        return bestTarget;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List<BlockPos> scanRoseBushPositions(Vec3 center) {
        Function2 isRoseBush = BlockQueryUtil.isAnyBlock(new Block[]{Blocks.ROSE_BUSH});
        List<BlockPos> found = new ArrayList<>();
        int bound = (int) SCAN_RADIUS + 1;
        int cx = (int) center.x;
        int cy = (int) center.y;
        int cz = (int) center.z;
        double maxDistSq = SCAN_RADIUS * SCAN_RADIUS;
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
                double dx = entry.pos.getX() + 0.5 - center.x;
                double dy = entry.pos.getY() + 0.5 - center.y;
                double dz = entry.pos.getZ() + 0.5 - center.z;
                if (dx * dx + dy * dy + dz * dz <= maxDistSq && (Boolean) isRoseBush.invoke(entry.pos, entry.state)) {
                    found.add(entry.toImmutablePos());
                }
            }
        );
        return found;
    }

    public static BlockPos resolveStemBase(BlockPos pos) {
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.ROSE_BUSH)) {
            return null;
        }
        BlockPos below = pos.below();
        return Objects.equals(WorldUtils.getBlockStateOrCached(below).getBlock(), Blocks.ROSE_BUSH) ? below : pos;
    }

    public static StemTarget buildStemTarget(BlockPos basePos) {
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(basePos).getBlock(), Blocks.ROSE_BUSH)) {
            return null;
        }
        List<BlockPos> upperColumn = new ArrayList<>();
        for (BlockPos cursor = basePos.above(); isStemBlockAt(cursor); cursor = cursor.above()) {
            upperColumn.add(cursor);
        }
        Collections.reverse(upperColumn);
        List<BlockPos> topDownLevels = new ArrayList<>(upperColumn.size() + 1);
        topDownLevels.addAll(upperColumn);
        topDownLevels.add(basePos);
        return new StemTarget(basePos, topDownLevels, WorldUtils.centerOf(basePos).add(0.0, 1.0, 0.0));
    }

    public static Integer findHighestRemainingLevelIndex(StemTarget target) {
        List<BlockPos> levels = target.getLevelsTopDown();
        if (levels.isEmpty()) {
            return null;
        }
        int bestIndex = 0;
        int bestY = levels.get(0).getY();
        for (int i = 1; i < levels.size(); i++) {
            int y = levels.get(i).getY();
            if (y > bestY) {
                bestY = y;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    public static BlockPos findSideWalkStandPos(
        StemTarget target,
        BlockPos levelPos,
        Set<BlockPos> rejectedStandPositions
    ) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Comparator<BlockPos> comparator = (a, b) -> {
            int horizCmp = ComparisonsKt.compareValues(
                WorldUtils.horizontalBlockDistance(a, levelPos),
                WorldUtils.horizontalBlockDistance(b, levelPos)
            );
            if (horizCmp != 0) {
                return horizCmp;
            }
            return ComparisonsKt.compareValues(
                WorldUtils.distanceFromCorner(a, playerPos),
                WorldUtils.distanceFromCorner(b, playerPos)
            );
        };
        BlockPos base = target.getBase();
        BlockPos best = null;
        for (BlockPos raw : BlockPos.betweenClosed(base.offset(-3, -2, -3), base.offset(3, -1, 3))) {
            BlockPos candidate = raw.immutable();
            if (!isEligibleSideStandPos(target, levelPos, candidate, rejectedStandPositions)) {
                continue;
            }
            if (best == null || comparator.compare(candidate, best) < 0) {
                best = candidate;
            }
        }
        return best;
    }

    public static boolean isEligibleSideStandPos(
        StemTarget target,
        BlockPos levelPos,
        BlockPos standPos,
        Set<BlockPos> rejectedStandPositions
    ) {
        if (rejectedStandPositions.contains(standPos)) {
            return false;
        }
        if (WorldUtils.horizontalBlockDistance(standPos, target.getBase()) <= 1.5) {
            return false;
        }
        if (!PlayerSpatialUtil.isStandableBlock(standPos)) {
            return false;
        }
        Vec3 standEye = WorldUtils.topCenterOf(standPos).add(0.0, MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        return computeStemAim(levelPos, standEye) != null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void collectNearbyStemDrops(StemTarget target, List<ItemEntity> trackedDrops) {
        Vec3 center = target.getCenter();
        double bound = DROP_COLLECT_RADIUS + 1.0;
        AABB searchBounds = new AABB(
            center.x - bound,
            center.y - bound,
            center.z - bound,
            center.x + bound,
            center.y + bound,
            center.z + bound
        );
        Sequence rawEntities = MobHeadTextureUtil.resolveSequenceForBounds(searchBounds);
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(
                SequencesKt.filter(rawEntities, ItemEntityFilter.INSTANCE),
                new ConditionPredicate(center, DROP_COLLECT_RADIUS)
            ),
            entity -> CaducousStemMacroFeature.hasItemEntity((ItemEntity) entity)
        );
        for (Object item : KotlinResultUtils.iterable(filtered)) {
            addDropIfAbsent(trackedDrops, (ItemEntity) item);
        }
    }

    public static void addDropIfAbsent(List<ItemEntity> trackedDrops, ItemEntity drop) {
        for (ItemEntity existing : trackedDrops) {
            if (existing.getId() == drop.getId()) {
                return;
            }
        }
        trackedDrops.add(drop);
    }

    public static boolean isValidStemDrop(ItemEntity itemEntity) {
        return MinecraftAccessor.getLevel().getEntity(itemEntity.getId()) != null
            && Objects.equals(SkyBlockItemUtils.resolveText(itemEntity.getItem()), "CADUCOUS_STEM");
    }

    public static void renderStemLevels(Render3DEvent event, StemTarget target, int activeLevelIndex) {
        if (target == null) {
            return;
        }
        List<BlockPos> levels = target.getLevelsTopDown();
        for (int i = 0; i < levels.size(); i++) {
            Color color = i == activeLevelIndex ? Color.YELLOW : Color.CYAN;
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                new AABB(levels.get(i)),
                ColorUtil.withAlpha(color, 45),
                ColorUtil.withAlpha(color, 140),
                0.0,
                false,
                false,
                8,
                null
            );
        }
    }
}
