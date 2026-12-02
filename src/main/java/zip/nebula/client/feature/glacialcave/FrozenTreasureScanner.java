package zip.nebula.client.feature.glacialcave;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class FrozenTreasureScanner {
    private static final Pattern COLOR_CODE_PATTERN = Pattern.compile("\u00a7.");
    private static final int[][] NEIGHBOR_OFFSETS = buildNeighborOffsets();

    private FrozenTreasureScanner() {
    }

    public record FrozenTreasureTarget(
        int entityId,
        BlockPos blockPos,
        Vec3 anchorPos,
        String itemHint,
        boolean exposed,
        BlockPos blockingIcePos,
        int blockingLayers,
        double distanceSq
    ) {
        public double getDistance() {
            return Math.sqrt(this.distanceSq);
        }
    }

    public record OcclusionResult(
        boolean exposed,
        BlockPos firstBlockingIce,
        int blockingLayers
    ) {
    }

    private record StandSearchContext(
        ClientLevel level,
        LocalPlayer player,
        BlockPos targetPos,
        Vec3 targetCenter,
        Vec3 playerPos,
        double eyeHeight,
        double maxReachSq,
        boolean allowBlockingIce
    ) {
    }

    private static final class BestStandCandidate {
        BlockPos pos;
        double score = Double.MAX_VALUE;
    }

    private static int[][] buildNeighborOffsets() {
        List<int[]> offsets = new ArrayList<>(27);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    offsets.add(new int[]{dx, dy, dz});
                }
            }
        }
        offsets.sort(Comparator.comparingInt(a -> a[0] * a[0] + a[1] * a[1] + a[2] * a[2]));
        return offsets.toArray(new int[0][]);
    }

    public static String stripFormatting(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return COLOR_CODE_PATTERN.matcher(raw).replaceAll("").trim();
    }

    public static boolean isTreasureIce(BlockState state) {
        if (state == null) {
            return false;
        }
        return state.is(Blocks.ICE)
            || state.is(Blocks.PACKED_ICE)
            || state.is(Blocks.BLUE_ICE)
            || state.is(Blocks.FROSTED_ICE);
    }

    public static boolean isInGlacialCave() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.WINTER_ISLAND) {
            return true;
        }
        List<?> scoreboardLines = TabListStateTracker.INSTANCE.getSecondaryItems();
        if (scoreboardLines == null) {
            return false;
        }
        for (Object lineObj : scoreboardLines) {
            if (!(lineObj instanceof String line)) {
                continue;
            }
            String clean = stripFormatting(line).toLowerCase(Locale.ROOT);
            if (clean.contains("glacial cave") || clean.contains("jerry's workshop")) {
                return true;
            }
        }
        return false;
    }

    public static List<FrozenTreasureTarget> scan(double radius) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null) {
            return List.of();
        }

        double clampedRadius = Math.clamp(radius, 8.0, 80.0);
        double maxDistSq = clampedRadius * clampedRadius;
        Vec3 eyePos = player.getEyePosition();
        Map<BlockPos, FrozenTreasureTarget> byBlock = new HashMap<>();

        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof ArmorStand stand)) {
                continue;
            }
            FrozenTreasureTarget candidate = evaluateArmorStand(level, player, eyePos, maxDistSq, stand);
            if (candidate == null) {
                continue;
            }
            FrozenTreasureTarget existing = byBlock.get(candidate.blockPos());
            if (existing == null || candidate.distanceSq() < existing.distanceSq()) {
                byBlock.put(candidate.blockPos(), candidate);
            }
        }

        List<FrozenTreasureTarget> result = new ArrayList<>(byBlock.values());
        result.sort(Comparator.comparingDouble(FrozenTreasureTarget::distanceSq));
        return result;
    }

    private static FrozenTreasureTarget evaluateArmorStand(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        double maxDistSq,
        ArmorStand stand
    ) {
        if (!stand.isAlive() || !stand.isInvisible() || stand.hasCustomName()) {
            return null;
        }
        ItemStack displayed = resolveDisplayedStack(stand);
        if (displayed.isEmpty()) {
            return null;
        }
        if (stand.distanceToSqr(eyePos.x, eyePos.y, eyePos.z) > maxDistSq + 9.0) {
            return null;
        }

        double headYOffset = stand.isSmall() ? 0.75 : 1.65;
        Vec3 headAnchor = new Vec3(stand.getX(), stand.getY() + headYOffset, stand.getZ());
        Vec3 torsoAnchor = new Vec3(stand.getX(), stand.getY() + 1.0, stand.getZ());

        BlockPos icePos = resolveClosestIceBlock(level, headAnchor);
        Vec3 usedAnchor = headAnchor;
        if (icePos == null) {
            icePos = resolveClosestIceBlock(level, torsoAnchor);
            usedAnchor = torsoAnchor;
        }
        if (icePos == null) {
            return null;
        }

        double blockDistSq = eyePos.distanceToSqr(Vec3.atCenterOf(icePos));
        if (blockDistSq > maxDistSq) {
            return null;
        }

        OcclusionResult occlusion = inspectOcclusion(level, player, eyePos, icePos);
        return new FrozenTreasureTarget(
            stand.getId(),
            icePos.immutable(),
            usedAnchor,
            extractItemHint(displayed),
            occlusion.exposed(),
            occlusion.firstBlockingIce(),
            occlusion.blockingLayers(),
            blockDistSq
        );
    }

    public static boolean isTargetStillValid(ClientLevel level, FrozenTreasureTarget target) {
        if (level == null || target == null) {
            return false;
        }
        if (!isTreasureIce(level.getBlockState(target.blockPos()))) {
            return false;
        }
        Entity entity = level.getEntity(target.entityId());
        return entity instanceof ArmorStand stand
            && stand.isAlive()
            && stand.isInvisible()
            && !stand.hasCustomName();
    }

    public static BlockPos findStandPosition(
        ClientLevel level,
        LocalPlayer player,
        BlockPos targetPos,
        double mineReach
    ) {
        return findStandPosition(level, player, targetPos, mineReach, true);
    }

    public static BlockPos findStandPosition(
        ClientLevel level,
        LocalPlayer player,
        BlockPos targetPos,
        double mineReach,
        boolean allowBlockingIce
    ) {
        if (level == null || player == null || targetPos == null) {
            return null;
        }

        double eyeHeight = player.getEyeHeight(Pose.STANDING);
        if (eyeHeight <= 0.5 || !Double.isFinite(eyeHeight)) {
            eyeHeight = 1.62;
        }
        double effectiveReach = Math.clamp(mineReach - 0.15, 3.2, 4.6);
        StandSearchContext context = new StandSearchContext(
            level,
            player,
            targetPos,
            Vec3.atCenterOf(targetPos),
            player.position(),
            eyeHeight,
            effectiveReach * effectiveReach,
            allowBlockingIce
        );

        BestStandCandidate best = new BestStandCandidate();
        for (int radius = 1; radius <= 4; radius++) {
            evaluatePerimeterRing(context, radius, best);
        }
        return best.pos;
    }

    private static void evaluatePerimeterRing(StandSearchContext ctx, int radius, BestStandCandidate best) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != radius || dx * dx + dz * dz > 18) {
                    continue;
                }
                evaluateVerticalColumn(ctx, dx, dz, best);
            }
        }
    }

    private static void evaluateVerticalColumn(StandSearchContext ctx, int dx, int dz, BestStandCandidate best) {
        for (int dy = -4; dy <= 2; dy++) {
            BlockPos feet = ctx.targetPos().offset(dx, dy, dz);
            double score = scoreStandCandidate(ctx, feet);
            if (score < best.score) {
                best.score = score;
                best.pos = feet.immutable();
            }
        }
    }

    private static double scoreStandCandidate(StandSearchContext ctx, BlockPos feet) {
        double standY = resolveWalkableStandY(ctx.level(), feet);
        if (Double.isNaN(standY)) {
            return Double.MAX_VALUE;
        }

        Vec3 standEye = new Vec3(feet.getX() + 0.5, standY + ctx.eyeHeight(), feet.getZ() + 0.5);
        double reachDistSq = standEye.distanceToSqr(ctx.targetCenter());
        if (reachDistSq > ctx.maxReachSq() || reachDistSq < 1.0) {
            return Double.MAX_VALUE;
        }

        OcclusionResult occ = inspectOcclusion(ctx.level(), ctx.player(), standEye, ctx.targetPos());
        double penalty = resolveStandOcclusionPenalty(ctx, standEye, occ);
        if (!Double.isFinite(penalty)) {
            return Double.MAX_VALUE;
        }

        Vec3 playerPos = ctx.playerPos();
        double distFromPlayer = Math.sqrt(playerPos.distanceToSqr(feet.getX() + 0.5, standY, feet.getZ() + 0.5));
        double yDiffPenalty = Math.abs(standY - playerPos.y) * 2.0;
        double reachPreference = Math.abs(Math.sqrt(reachDistSq) - 2.85) * 1.5;
        return penalty + distFromPlayer + yDiffPenalty + reachPreference;
    }

    private static double resolveStandOcclusionPenalty(
        StandSearchContext ctx,
        Vec3 standEye,
        OcclusionResult occ
    ) {
        if (occ.exposed()) {
            return 0.0;
        }
        if (!ctx.allowBlockingIce() || occ.firstBlockingIce() == null || occ.blockingLayers() > 2) {
            return Double.POSITIVE_INFINITY;
        }
        if (standEye.distanceToSqr(Vec3.atCenterOf(occ.firstBlockingIce())) > ctx.maxReachSq()) {
            return Double.POSITIVE_INFINITY;
        }
        return occ.blockingLayers() == 1 ? 18.0 : 45.0;
    }

    private static double resolveWalkableStandY(ClientLevel level, BlockPos feet) {
        BlockPos below = feet.below();
        BlockPos head = feet.above();
        BlockState belowState = level.getBlockState(below);
        BlockState feetState = level.getBlockState(feet);
        BlockState headState = level.getBlockState(head);

        if (!belowState.getFluidState().isEmpty()
            || !feetState.getFluidState().isEmpty()
            || !headState.getFluidState().isEmpty()) {
            return Double.NaN;
        }
        if (belowState.is(BlockTags.FENCES) || belowState.is(BlockTags.WALLS) || belowState.is(Blocks.MAGMA_BLOCK)) {
            return Double.NaN;
        }

        VoxelShape belowShape = belowState.getCollisionShape(level, below);
        if (belowShape.isEmpty()) {
            return Double.NaN;
        }
        double floorTop = belowShape.max(Direction.Axis.Y);
        if (floorTop < 0.5 || floorTop > 1.0) {
            return Double.NaN;
        }

        double extraFeetTop = resolveSnowFeetOffset(level, feet, feetState);
        if (Double.isNaN(extraFeetTop)) {
            return Double.NaN;
        }
        if (!headState.getCollisionShape(level, head).isEmpty()) {
            return Double.NaN;
        }
        if (extraFeetTop > 0.0 && !level.getBlockState(head.above()).getCollisionShape(level, head.above()).isEmpty()) {
            return Double.NaN;
        }
        return below.getY() + floorTop + extraFeetTop;
    }

    private static double resolveSnowFeetOffset(ClientLevel level, BlockPos feet, BlockState feetState) {
        VoxelShape feetShape = feetState.getCollisionShape(level, feet);
        if (feetShape.isEmpty()) {
            return 0.0;
        }
        if (feetState.getBlock() instanceof SnowLayerBlock && feetShape.max(Direction.Axis.Y) <= 0.25) {
            return feetShape.max(Direction.Axis.Y);
        }
        return Double.NaN;
    }

    private static ItemStack resolveDisplayedStack(ArmorStand stand) {
        ItemStack head = stand.getItemBySlot(EquipmentSlot.HEAD);
        if (head != null && !head.isEmpty()) {
            return head;
        }
        ItemStack main = stand.getItemBySlot(EquipmentSlot.MAINHAND);
        if (main != null && !main.isEmpty()) {
            return main;
        }
        ItemStack off = stand.getItemBySlot(EquipmentSlot.OFFHAND);
        if (off != null && !off.isEmpty()) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    private static String extractItemHint(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "Treasure";
        }
        String name = stripFormatting(stack.getHoverName().getString());
        if (name.isEmpty()) {
            return "Treasure";
        }
        if (name.equalsIgnoreCase("Player Head") || name.equalsIgnoreCase("Head")) {
            return "Skull Loot";
        }
        return name;
    }

    private static BlockPos resolveClosestIceBlock(ClientLevel level, Vec3 anchor) {
        BlockPos base = BlockPos.containing(anchor);
        if (isTreasureIce(level.getBlockState(base))) {
            return base;
        }

        BlockPos closest = null;
        double closestDistSq = Double.MAX_VALUE;
        for (int i = 1; i < NEIGHBOR_OFFSETS.length; i++) {
            int[] off = NEIGHBOR_OFFSETS[i];
            BlockPos candidate = base.offset(off[0], off[1], off[2]);
            if (!isTreasureIce(level.getBlockState(candidate))) {
                continue;
            }
            double distSq = Vec3.atCenterOf(candidate).distanceToSqr(anchor);
            if (distSq < closestDistSq) {
                closestDistSq = distSq;
                closest = candidate;
            }
        }
        return closest;
    }

    public static OcclusionResult inspectOcclusion(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        BlockPos targetPos
    ) {
        Vec3 targetCenter = Vec3.atCenterOf(targetPos);
        BlockHitResult hit = level.clip(
            new ClipContext(eyePos, targetCenter, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player)
        );
        if (hit.getType() == HitResult.Type.MISS || targetPos.equals(hit.getBlockPos())) {
            return new OcclusionResult(true, null, 0);
        }

        BlockPos firstBlock = hit.getBlockPos().immutable();
        if (!isTreasureIce(level.getBlockState(firstBlock))) {
            return new OcclusionResult(false, null, 3);
        }

        Vec3 dir = targetCenter.subtract(eyePos);
        double totalLen = dir.length();
        if (totalLen < 1.0E-4) {
            return new OcclusionResult(true, null, 0);
        }
        Vec3 unit = dir.scale(1.0 / totalLen);
        Vec3 probeStart = hit.getLocation().add(unit.scale(0.15));
        return traceBlockingIceLayers(level, player, targetPos, targetCenter, firstBlock, unit, probeStart);
    }

    private static OcclusionResult traceBlockingIceLayers(
        ClientLevel level,
        LocalPlayer player,
        BlockPos targetPos,
        Vec3 targetCenter,
        BlockPos firstBlock,
        Vec3 unit,
        Vec3 initialProbe
    ) {
        Vec3 probeStart = initialProbe;
        int layers = 1;
        BlockPos lastIce = firstBlock;

        for (int step = 0; step < 3; step++) {
            if (probeStart.distanceToSqr(targetCenter) <= 0.16) {
                return new OcclusionResult(false, firstBlock, layers);
            }
            BlockHitResult nextHit = level.clip(
                new ClipContext(probeStart, targetCenter, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player)
            );
            if (nextHit.getType() == HitResult.Type.MISS || targetPos.equals(nextHit.getBlockPos())) {
                return new OcclusionResult(false, firstBlock, layers);
            }
            BlockPos nextPos = nextHit.getBlockPos();
            if (nextPos.equals(lastIce)) {
                probeStart = nextHit.getLocation().add(unit.scale(0.35));
                continue;
            }
            if (!isTreasureIce(level.getBlockState(nextPos))) {
                return new OcclusionResult(false, null, 3);
            }
            layers++;
            lastIce = nextPos.immutable();
            probeStart = nextHit.getLocation().add(unit.scale(0.2));
            if (layers > 2) {
                return new OcclusionResult(false, firstBlock, layers);
            }
        }
        return new OcclusionResult(false, firstBlock, layers);
    }
}
