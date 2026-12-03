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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
    private static final Pattern PET_LEVEL_PATTERN = Pattern.compile("\\[Lv\\d+\\]", Pattern.CASE_INSENSITIVE);
    private static final double[] NORMAL_HEAD_Y_OFFSETS = {1.65, 1.45, 1.80, 1.25};
    private static final double[] SMALL_HEAD_Y_OFFSETS = {0.72, 0.55, 0.90};
    private static final double[] NORMAL_HAND_Y_OFFSETS = {1.05, 0.85, 1.30};
    private static final double[] SMALL_HAND_Y_OFFSETS = {0.55, 0.75};
    private static final double[][] HAND_XZ_OFFSETS = {
        {0.0, 0.0}, {0.30, 0.0}, {-0.30, 0.0}, {0.0, 0.30}, {0.0, -0.30}
    };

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

    private record DisplayedItem(ItemStack stack, EquipmentSlot slot) {
    }

    private record EmbeddedIceHit(BlockPos blockPos, Vec3 anchorPos) {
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
        List<ArmorStand> candidates = new ArrayList<>();
        List<Vec3> petNametagPositions = new ArrayList<>();

        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof ArmorStand stand) || !stand.isAlive()) {
                continue;
            }
            if (stand.hasCustomName()) {
                String cleanName = stripFormatting(stand.getCustomName().getString());
                if (PET_LEVEL_PATTERN.matcher(cleanName).find()) {
                    petNametagPositions.add(stand.position());
                }
                continue;
            }
            if (stand.isInvisible()) {
                candidates.add(stand);
            }
        }

        Map<BlockPos, FrozenTreasureTarget> byBlock = new HashMap<>();
        for (ArmorStand stand : candidates) {
            FrozenTreasureTarget candidate = evaluateArmorStand(
                level,
                player,
                eyePos,
                maxDistSq,
                stand,
                petNametagPositions
            );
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
        ArmorStand stand,
        List<Vec3> petNametagPositions
    ) {
        if (!isStationaryStand(stand) || isNearPetNametag(stand, petNametagPositions)) {
            return null;
        }
        DisplayedItem displayed = resolveDisplayedItem(stand);
        if (displayed == null || !isPlausibleFrozenTreasureStack(displayed.stack())) {
            return null;
        }
        if (stand.distanceToSqr(eyePos.x, eyePos.y, eyePos.z) > maxDistSq + 9.0) {
            return null;
        }

        EmbeddedIceHit hit = resolveEmbeddedIceBlock(level, stand, displayed.slot());
        if (hit == null) {
            return null;
        }

        double blockDistSq = eyePos.distanceToSqr(Vec3.atCenterOf(hit.blockPos()));
        if (blockDistSq > maxDistSq) {
            return null;
        }

        OcclusionResult occlusion = inspectOcclusion(level, player, eyePos, hit.blockPos());
        return new FrozenTreasureTarget(
            stand.getId(),
            hit.blockPos().immutable(),
            hit.anchorPos(),
            extractItemHint(displayed.stack()),
            occlusion.exposed(),
            occlusion.firstBlockingIce(),
            occlusion.blockingLayers(),
            blockDistSq
        );
    }

    private static boolean isStationaryStand(ArmorStand stand) {
        if (stand.getDeltaMovement().lengthSqr() > 1.0E-5) {
            return false;
        }
        return Math.abs(stand.getX() - stand.xOld) <= 1.0E-3
            && Math.abs(stand.getY() - stand.yOld) <= 1.0E-3
            && Math.abs(stand.getZ() - stand.zOld) <= 1.0E-3;
    }

    private static boolean isNearPetNametag(ArmorStand stand, List<Vec3> petNametagPositions) {
        double sx = stand.getX();
        double sy = stand.getY();
        double sz = stand.getZ();
        for (Vec3 tagPos : petNametagPositions) {
            double dx = tagPos.x - sx;
            double dz = tagPos.z - sz;
            double dy = tagPos.y - sy;
            if (dx * dx + dz * dz <= 0.85 * 0.85 && dy >= -0.6 && dy <= 2.4) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPlausibleFrozenTreasureStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (item == Items.PLAYER_HEAD
            || item == Items.ICE
            || item == Items.PACKED_ICE
            || item == Items.BLUE_ICE
            || item == Items.SNOW
            || item == Items.SNOW_BLOCK
            || item == Items.SNOWBALL
            || item == Items.PRISMARINE_SHARD
            || item == Items.PRISMARINE_CRYSTALS
            || item == Items.AMETHYST_SHARD
            || item == Items.LEATHER_CHESTPLATE
            || item == Items.COBBLESTONE
            || item == Items.NETHERRACK
            || item == Items.MAGMA_BLOCK
            || item == Items.STONE
            || item == Items.COD
            || item == Items.SALMON
            || item == Items.TROPICAL_FISH
            || item == Items.PUFFERFISH) {
            return true;
        }
        String lowerName = stripFormatting(stack.getHoverName().getString()).toLowerCase(Locale.ROOT);
        return lowerName.contains("gift")
            || lowerName.contains("glacial")
            || lowerName.contains("ice")
            || lowerName.contains("snow")
            || lowerName.contains("bait")
            || lowerName.contains("volcanic")
            || lowerName.contains("hoodie");
    }

    private static EmbeddedIceHit resolveEmbeddedIceBlock(
        ClientLevel level,
        ArmorStand stand,
        EquipmentSlot slot
    ) {
        double sx = stand.getX();
        double sy = stand.getY();
        double sz = stand.getZ();
        boolean small = stand.isSmall();

        if (slot == EquipmentSlot.HEAD) {
            double[] yOffsets = small ? SMALL_HEAD_Y_OFFSETS : NORMAL_HEAD_Y_OFFSETS;
            for (double yOff : yOffsets) {
                Vec3 anchor = new Vec3(sx, sy + yOff, sz);
                BlockPos pos = BlockPos.containing(anchor);
                if (isTreasureIce(level.getBlockState(pos))) {
                    return new EmbeddedIceHit(pos, anchor);
                }
            }
            return null;
        }

        double[] yOffsets = small ? SMALL_HAND_Y_OFFSETS : NORMAL_HAND_Y_OFFSETS;
        for (double yOff : yOffsets) {
            for (double[] xz : HAND_XZ_OFFSETS) {
                Vec3 anchor = new Vec3(sx + xz[0], sy + yOff, sz + xz[1]);
                BlockPos pos = BlockPos.containing(anchor);
                if (isTreasureIce(level.getBlockState(pos))) {
                    return new EmbeddedIceHit(pos, anchor);
                }
            }
        }
        return null;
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
            && !stand.hasCustomName()
            && isStationaryStand(stand);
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

    private static DisplayedItem resolveDisplayedItem(ArmorStand stand) {
        ItemStack head = stand.getItemBySlot(EquipmentSlot.HEAD);
        if (head != null && !head.isEmpty()) {
            return new DisplayedItem(head, EquipmentSlot.HEAD);
        }
        ItemStack main = stand.getItemBySlot(EquipmentSlot.MAINHAND);
        if (main != null && !main.isEmpty()) {
            return new DisplayedItem(main, EquipmentSlot.MAINHAND);
        }
        ItemStack off = stand.getItemBySlot(EquipmentSlot.OFFHAND);
        if (off != null && !off.isEmpty()) {
            return new DisplayedItem(off, EquipmentSlot.OFFHAND);
        }
        return null;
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
            return "Frozen Skull";
        }
        return name;
    }

    public static OcclusionResult inspectOcclusion(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        BlockPos targetPos
    ) {
        Vec3 targetCenter = Vec3.atCenterOf(targetPos);
        BlockHitResult centerHit = clipBlock(level, player, eyePos, targetCenter);
        if (centerHit.getType() == HitResult.Type.MISS || targetPos.equals(centerHit.getBlockPos())) {
            return new OcclusionResult(true, null, 0);
        }

        if (hasClearFaceLineOfSight(level, player, eyePos, targetPos, targetCenter)) {
            return new OcclusionResult(true, null, 0);
        }

        BlockPos firstBlock = centerHit.getBlockPos().immutable();
        if (!isTreasureIce(level.getBlockState(firstBlock))) {
            return new OcclusionResult(false, null, 3);
        }

        Vec3 dir = targetCenter.subtract(eyePos);
        double totalLen = dir.length();
        if (totalLen < 1.0E-4) {
            return new OcclusionResult(true, null, 0);
        }
        Vec3 unit = dir.scale(1.0 / totalLen);
        Vec3 probeStart = centerHit.getLocation().add(unit.scale(0.15));
        return traceBlockingIceLayers(level, player, targetPos, targetCenter, firstBlock, unit, probeStart);
    }

    private static boolean hasClearFaceLineOfSight(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        BlockPos targetPos,
        Vec3 targetCenter
    ) {
        for (Direction dir : Direction.values()) {
            Vec3 facePoint = targetCenter.add(
                dir.getStepX() * 0.45,
                dir.getStepY() * 0.45,
                dir.getStepZ() * 0.45
            );
            BlockHitResult hit = clipBlock(level, player, eyePos, facePoint);
            if (hit.getType() == HitResult.Type.BLOCK && targetPos.equals(hit.getBlockPos())) {
                return true;
            }
        }
        return false;
    }

    private static BlockHitResult clipBlock(ClientLevel level, LocalPlayer player, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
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
            BlockHitResult nextHit = clipBlock(level, player, probeStart, targetCenter);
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
