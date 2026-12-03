package zip.nebula.client.feature.glacialcave;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.BlockItem;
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
import zip.nebula.client.util.world.RaycastUtil;

public final class FrozenTreasureScanner {
    private static final Pattern COLOR_CODE_PATTERN = Pattern.compile("\u00a7.");
    private static final Pattern PET_LEVEL_PATTERN = Pattern.compile("\\[Lv\\d+\\]", Pattern.CASE_INSENSITIVE);
    private static final double[] EMBEDDED_Y_NUDGES = {0.0, 0.15, -0.15};
    private static final double[][] EMBEDDED_XZ_NUDGES = {
        {0.15, 0.0},
        {-0.15, 0.0},
        {0.0, 0.15},
        {0.0, -0.15}
    };

    public static final String[] TREASURE_FILTER_OPTIONS = {
        "White Gift",
        "Green Gift",
        "Red Gift",
        "Party Gift",
        "Ice Bait",
        "Frozen Bait",
        "Glowy Chum Bait",
        "Glacial Talisman",
        "Glacial Fragment",
        "Einary's Red Hoodie",
        "Ice / Packed Ice",
        "Snow",
        "Other / Unknown"
    };

    public static final int[] DEFAULT_TREASURE_FILTER_INDICES = {
        0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12
    };

    public static int classifyTreasureFilterIndex(String itemHint) {
        if (itemHint == null || itemHint.isEmpty()) {
            return 12;
        }
        String lower = itemHint.toLowerCase(Locale.ROOT);
        if (lower.contains("white gift")) {
            return 0;
        }
        if (lower.contains("green gift")) {
            return 1;
        }
        if (lower.contains("red gift")) {
            return 2;
        }
        if (lower.contains("party gift")) {
            return 3;
        }
        if (lower.contains("ice bait")) {
            return 4;
        }
        if (lower.contains("frozen bait")) {
            return 5;
        }
        if (lower.contains("glowy chum") || lower.contains("cod") || lower.contains("salmon")
            || lower.contains("tropical fish") || lower.contains("pufferfish")) {
            return 6;
        }
        if (lower.contains("glacial talisman")) {
            return 7;
        }
        if (lower.contains("glacial fragment") || lower.contains("amethyst") || lower.contains("prismarine")) {
            return 8;
        }
        if (lower.contains("hoodie") || lower.contains("leather tunic") || lower.contains("leather chestplate")) {
            return 9;
        }
        if (lower.contains("ice")) {
            return 10;
        }
        if (lower.contains("snow")) {
            return 11;
        }
        return 12;
    }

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
        boolean allowBlockingIce,
        Set<BlockPos> excludedStandSpots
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

        EmbeddedIceHit hit = resolveEmbeddedIceBlock(level, stand, displayed.slot(), displayed.stack());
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
            || lowerName.contains("fragment")
            || lowerName.contains("ice")
            || lowerName.contains("snow")
            || lowerName.contains("bait")
            || lowerName.contains("volcanic")
            || lowerName.contains("hoodie");
    }

    private static EmbeddedIceHit resolveEmbeddedIceBlock(
        ClientLevel level,
        ArmorStand stand,
        EquipmentSlot slot,
        ItemStack stack
    ) {
        Vec3 exactAnchor = computeRenderedItemAnchor(stand, slot, stack);
        for (double dy : EMBEDDED_Y_NUDGES) {
            Vec3 probe = exactAnchor.add(0.0, dy, 0.0);
            BlockPos pos = BlockPos.containing(probe);
            if (isTreasureIce(level.getBlockState(pos))) {
                return new EmbeddedIceHit(pos, probe);
            }
        }
        BlockPos closestPos = null;
        Vec3 closestProbe = null;
        double closestDistSq = Double.MAX_VALUE;
        for (double[] xz : EMBEDDED_XZ_NUDGES) {
            Vec3 probe = exactAnchor.add(xz[0], 0.0, xz[1]);
            BlockPos pos = BlockPos.containing(probe);
            if (isTreasureIce(level.getBlockState(pos))) {
                double distSq = exactAnchor.distanceToSqr(Vec3.atCenterOf(pos));
                if (distSq < closestDistSq) {
                    closestDistSq = distSq;
                    closestPos = pos;
                    closestProbe = probe;
                }
            }
        }
        return closestPos != null ? new EmbeddedIceHit(closestPos, closestProbe) : null;
    }

    private static Vec3 computeRenderedItemAnchor(ArmorStand stand, EquipmentSlot slot, ItemStack stack) {
        boolean small = stand.isSmall();
        double yawRad = Math.toRadians(stand.getYRot());
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);
        double leftX = Math.cos(yawRad);
        double leftZ = Math.sin(yawRad);

        double pivotX;
        double pivotY;
        double pivotZ = 0.0;
        double localX;
        double localY;
        double localZ;
        Rotations pose;

        if (slot == EquipmentSlot.HEAD) {
            pose = stand.getHeadPose();
            // Vanilla ArmorStandModel + HumanoidModel.BABY_TRANSFORMER (head scale 0.75, yHeadOffset 16px).
            // Non-BlockItem items (e.g., minecraft:paper Glacial Fragment, fish, shards) inherit item/generated
            // display.head translation [0, 13, 7] applied inside CustomHeadLayer's scale(0.625, -0.625, -0.625).
            double headScale = small ? 0.75 : 1.0;
            boolean isBlockItem = stack != null && stack.getItem() instanceof BlockItem;
            pivotX = 0.0;
            pivotY = small ? (17.0 / 32.0) : (1.0 / 16.0);
            localX = 0.0;
            if (isBlockItem) {
                localY = (-4.0 / 16.0) * headScale;
                localZ = 0.0;
            } else {
                localY = ((-4.0 / 16.0) - 0.625 * (13.0 / 16.0)) * headScale;
                localZ = (0.625 * (7.0 / 16.0)) * headScale;
            }
        } else {
            boolean isRight = slot == EquipmentSlot.MAINHAND;
            pose = isRight ? stand.getRightArmPose() : stand.getLeftArmPose();
            double armSign = isRight ? -1.0 : 1.0;
            // Vanilla ArmorStandModel arm pivot + ItemInHandLayer (XP(-90) * YP(180) * translate)
            // + item/generated thirdperson_righthand display translation ([0, +3, +1] in 1/16 blocks).
            if (small) {
                pivotX = armSign * (2.5 / 16.0);
                pivotY = 13.0 / 16.0;
                localX = armSign * (0.5 / 16.0);
                localY = 4.5 / 16.0;
                localZ = -2.5 / 16.0;
            } else {
                pivotX = armSign * (5.0 / 16.0);
                pivotY = 2.0 / 16.0;
                localX = armSign * (1.0 / 16.0);
                localY = 9.0 / 16.0;
                localZ = -5.0 / 16.0;
            }
        }

        // Exact Minecraft ModelPart.translateAndRotate order: Rz(zRot) * Ry(yRot) * Rx(xRot).
        double rx = Math.toRadians(pose.x());
        double ry = Math.toRadians(pose.y());
        double rz = Math.toRadians(pose.z());
        double cosX = Math.cos(rx);
        double sinX = Math.sin(rx);
        double cosY = Math.cos(ry);
        double sinY = Math.sin(ry);
        double cosZ = Math.cos(rz);
        double sinZ = Math.sin(rz);

        double x1 = localX;
        double y1 = localY * cosX - localZ * sinX;
        double z1 = localY * sinX + localZ * cosX;

        double x2 = x1 * cosY + z1 * sinY;
        double y2 = y1;
        double z2 = -x1 * sinY + z1 * cosY;

        double mx = pivotX + (x2 * cosZ - y2 * sinZ);
        double my = pivotY + (x2 * sinZ + y2 * cosZ);
        double mz = pivotZ + z2;

        // Convert model space (+X left, +Y down from y+1.501, -Z forward) to world coordinates.
        return new Vec3(
            stand.getX() + leftX * mx + fwdX * (-mz),
            stand.getY() + (1.501 - my),
            stand.getZ() + leftZ * mx + fwdZ * (-mz)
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
        if (!(entity instanceof ArmorStand stand)
            || !stand.isAlive()
            || stand.isRemoved()
            || !stand.isInvisible()
            || stand.hasCustomName()
            || !isStationaryStand(stand)) {
            return false;
        }
        DisplayedItem displayed = resolveDisplayedItem(stand);
        if (displayed == null || !isPlausibleFrozenTreasureStack(displayed.stack())) {
            return false;
        }
        return stand.position().distanceToSqr(target.anchorPos()) <= 9.0;
    }

    public static boolean isStandStillAlive(ClientLevel level, int entityId) {
        if (level == null) {
            return false;
        }
        Entity entity = level.getEntity(entityId);
        if (!(entity instanceof ArmorStand stand)
            || !stand.isAlive()
            || stand.isRemoved()
            || !stand.isInvisible()
            || stand.hasCustomName()) {
            return false;
        }
        DisplayedItem displayed = resolveDisplayedItem(stand);
        return displayed != null && isPlausibleFrozenTreasureStack(displayed.stack());
    }

    public static String describeTargetEntity(ClientLevel level, FrozenTreasureTarget target) {
        if (level == null || target == null) {
            return "null";
        }
        Entity entity = level.getEntity(target.entityId());
        if (!(entity instanceof ArmorStand stand)) {
            return String.format(Locale.ROOT, "id=%d(gone) hint=%s block=%s", target.entityId(), target.itemHint(), target.blockPos().toShortString());
        }
        DisplayedItem displayed = resolveDisplayedItem(stand);
        String slotName = displayed != null ? displayed.slot().name() : "NONE";
        String itemId = displayed != null ? displayed.stack().getItem().toString() : "EMPTY";
        Rotations pose = displayed != null && displayed.slot() == EquipmentSlot.HEAD
            ? stand.getHeadPose()
            : (displayed != null && displayed.slot() == EquipmentSlot.OFFHAND ? stand.getLeftArmPose() : stand.getRightArmPose());
        return String.format(
            Locale.ROOT,
            "id=%d hint=%s item=%s slot=%s small=%b stand=(%.2f,%.2f,%.2f) yaw=%.1f pose=(%.1f,%.1f,%.1f) anchor=(%.2f,%.2f,%.2f) block=%s(%s)",
            target.entityId(),
            target.itemHint(),
            itemId,
            slotName,
            stand.isSmall(),
            stand.getX(),
            stand.getY(),
            stand.getZ(),
            stand.getYRot(),
            pose.x(),
            pose.y(),
            pose.z(),
            target.anchorPos().x,
            target.anchorPos().y,
            target.anchorPos().z,
            target.blockPos().toShortString(),
            level.getBlockState(target.blockPos()).getBlock().getName().getString()
        );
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
        return findStandPosition(level, player, targetPos, mineReach, allowBlockingIce, null);
    }

    public static BlockPos findStandPosition(
        ClientLevel level,
        LocalPlayer player,
        BlockPos targetPos,
        double mineReach,
        boolean allowBlockingIce,
        Set<BlockPos> excludedStandSpots
    ) {
        if (level == null || player == null || targetPos == null) {
            return null;
        }

        double eyeHeight = player.getEyeHeight(Pose.STANDING);
        if (eyeHeight <= 0.5 || !Double.isFinite(eyeHeight)) {
            eyeHeight = 1.62;
        }
        double effectiveReach = Math.clamp(mineReach - 0.12, 1.5, 4.35);
        StandSearchContext context = new StandSearchContext(
            level,
            player,
            targetPos,
            Vec3.atCenterOf(targetPos),
            player.position(),
            eyeHeight,
            effectiveReach * effectiveReach,
            allowBlockingIce,
            excludedStandSpots
        );

        BestStandCandidate best = new BestStandCandidate();
        int maxRadius = (int) Math.ceil(effectiveReach);
        for (int radius = 1; radius <= maxRadius; radius++) {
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
        if (ctx.excludedStandSpots() != null && ctx.excludedStandSpots().contains(feet)) {
            return Double.MAX_VALUE;
        }
        double standY = resolveWalkableStandY(ctx.level(), feet);
        if (Double.isNaN(standY)) {
            return Double.MAX_VALUE;
        }

        Vec3 standEye = new Vec3(feet.getX() + 0.5, standY + ctx.eyeHeight(), feet.getZ() + 0.5);
        double reachDistSq = distanceSqToBlockBounds(standEye, ctx.targetPos());
        if (reachDistSq > ctx.maxReachSq() || standEye.distanceToSqr(ctx.targetCenter()) < 0.85) {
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
        double reachDist = Math.sqrt(reachDistSq);
        double maxReach = Math.sqrt(ctx.maxReachSq());
        double comfortableReach = Math.max(1.5, maxReach - 0.35);
        double edgeReachPenalty = reachDist > comfortableReach ? (reachDist - comfortableReach) * 14.0 : 0.0;
        double preferredReach = Math.min(1.75, comfortableReach);
        double reachPreference = Math.abs(reachDist - preferredReach) * 1.5 + edgeReachPenalty;
        double ceilingPenalty = ctx.level().getBlockState(feet.above(2)).getCollisionShape(ctx.level(), feet.above(2)).isEmpty()
            ? 0.0
            : 2.5;
        return penalty + distFromPlayer + yDiffPenalty + reachPreference + ceilingPenalty;
    }

    public static double distanceSqToBlockBounds(Vec3 eyePos, BlockPos pos) {
        double cx = Math.clamp(eyePos.x, pos.getX(), pos.getX() + 1.0);
        double cy = Math.clamp(eyePos.y, pos.getY(), pos.getY() + 1.0);
        double cz = Math.clamp(eyePos.z, pos.getZ(), pos.getZ() + 1.0);
        double dx = eyePos.x - cx;
        double dy = eyePos.y - cy;
        double dz = eyePos.z - cz;
        return dx * dx + dy * dy + dz * dz;
    }

    private static double resolveStandOcclusionPenalty(
        StandSearchContext ctx,
        Vec3 standEye,
        OcclusionResult occ
    ) {
        if (occ.exposed()) {
            double effectiveReach = Math.sqrt(ctx.maxReachSq());
            if (!hasVisiblePointInReach(ctx.level(), ctx.player(), standEye, ctx.targetPos(), effectiveReach)) {
                return Double.POSITIVE_INFINITY;
            }
            return 0.0;
        }
        if (!ctx.allowBlockingIce() || occ.firstBlockingIce() == null || occ.blockingLayers() > 2) {
            return Double.POSITIVE_INFINITY;
        }
        double effectiveReach = Math.sqrt(ctx.maxReachSq());
        if (!hasVisiblePointInReach(ctx.level(), ctx.player(), standEye, occ.firstBlockingIce(), effectiveReach)) {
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
        if (!isTreasureIce(level.getBlockState(firstBlock)) || firstBlock.distSqr(targetPos) > 4.0) {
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

    public static Vec3 findBestVisibleFacePoint(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        BlockPos targetPos,
        double reach
    ) {
        if (level == null || player == null || eyePos == null || targetPos == null || reach <= 0.0) {
            return null;
        }
        double reachSq = reach * reach;
        if (distanceSqToBlockBounds(eyePos, targetPos) > reachSq) {
            return null;
        }
        Vec3 center = Vec3.atCenterOf(targetPos);
        Vec3 bestPoint = null;
        double bestDistSq = Double.MAX_VALUE;

        // First pass: prefer dead-center points on faces facing the player (zero side bias).
        for (Direction dir : Direction.values()) {
            Vec3 faceCenter = center.add(dir.getStepX() * 0.48, dir.getStepY() * 0.48, dir.getStepZ() * 0.48);
            Vec3 hitLoc = resolveClearHitPoint(level, player, eyePos, targetPos, faceCenter, reachSq);
            if (hitLoc != null) {
                double distSq = eyePos.distanceToSqr(hitLoc);
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestPoint = hitLoc;
                }
            }
        }
        if (bestPoint != null) {
            return bestPoint;
        }

        // Second pass: inset face points (+/- 0.22), then near-edge sliver points (+/- 0.36) for pillar-occluded blocks.
        for (double offset : new double[]{0.22, 0.36}) {
            for (Direction dir : Direction.values()) {
                Vec3 faceCenter = center.add(dir.getStepX() * 0.48, dir.getStepY() * 0.48, dir.getStepZ() * 0.48);
                for (double a : new double[]{-offset, 0.0, offset}) {
                    for (double b : new double[]{-offset, 0.0, offset}) {
                        if (a == 0.0 && b == 0.0) {
                            continue;
                        }
                        Vec3 sample = switch (dir.getAxis()) {
                            case Y -> faceCenter.add(a, 0.0, b);
                            case X -> faceCenter.add(0.0, a, b);
                            case Z -> faceCenter.add(a, b, 0.0);
                        };
                        Vec3 hitLoc = resolveClearHitPoint(level, player, eyePos, targetPos, sample, reachSq);
                        if (hitLoc != null) {
                            double distSq = eyePos.distanceToSqr(hitLoc);
                            if (distSq < bestDistSq) {
                                bestDistSq = distSq;
                                bestPoint = hitLoc;
                            }
                        }
                    }
                }
            }
            if (bestPoint != null) {
                return bestPoint;
            }
        }
        return null;
    }

    private static Vec3 resolveClearHitPoint(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        BlockPos targetPos,
        Vec3 sample,
        double reachSq
    ) {
        BlockHitResult hit = clipBlock(level, player, eyePos, sample);
        if (hit.getType() != HitResult.Type.BLOCK || !targetPos.equals(hit.getBlockPos())) {
            return null;
        }
        Vec3 hitLoc = hit.getLocation();
        if (eyePos.distanceToSqr(hitLoc) > reachSq) {
            return null;
        }
        if (RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, eyePos, hitLoc, null, 4, null) != null) {
            return null;
        }
        return hitLoc;
    }

    public static boolean hasVisiblePointInReach(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        BlockPos targetPos,
        double reach
    ) {
        if (level == null || player == null || eyePos == null || targetPos == null || reach <= 0.0) {
            return false;
        }
        double reachSq = reach * reach;
        if (distanceSqToBlockBounds(eyePos, targetPos) > reachSq) {
            return false;
        }
        Vec3 center = Vec3.atCenterOf(targetPos);
        if (hitsTargetWithinReach(level, player, eyePos, targetPos, center, reachSq)) {
            return true;
        }
        for (Direction dir : Direction.values()) {
            double nx = dir.getStepX() * 0.48;
            double ny = dir.getStepY() * 0.48;
            double nz = dir.getStepZ() * 0.48;
            Vec3 faceCenter = center.add(nx, ny, nz);
            if (hitsTargetWithinReach(level, player, eyePos, targetPos, faceCenter, reachSq)) {
                return true;
            }
            for (double offset : new double[]{0.24, 0.36}) {
                for (double a : new double[]{-offset, 0.0, offset}) {
                    for (double b : new double[]{-offset, 0.0, offset}) {
                        if (a == 0.0 && b == 0.0) {
                            continue;
                        }
                        Vec3 sample = switch (dir.getAxis()) {
                            case Y -> faceCenter.add(a, 0.0, b);
                            case X -> faceCenter.add(0.0, a, b);
                            case Z -> faceCenter.add(a, b, 0.0);
                        };
                        if (hitsTargetWithinReach(level, player, eyePos, targetPos, sample, reachSq)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean hitsTargetWithinReach(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        BlockPos targetPos,
        Vec3 sample,
        double reachSq
    ) {
        BlockHitResult hit = clipBlock(level, player, eyePos, sample);
        return hit.getType() == HitResult.Type.BLOCK
            && targetPos.equals(hit.getBlockPos())
            && eyePos.distanceToSqr(hit.getLocation()) <= reachSq;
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
                dir.getStepX() * 0.48,
                dir.getStepY() * 0.48,
                dir.getStepZ() * 0.48
            );
            BlockHitResult hit = clipBlock(level, player, eyePos, facePoint);
            if (hit.getType() == HitResult.Type.BLOCK && targetPos.equals(hit.getBlockPos())) {
                return true;
            }
        }
        for (double offset : new double[]{0.24, 0.36}) {
            for (Direction dir : Direction.values()) {
                Vec3 faceCenter = targetCenter.add(
                    dir.getStepX() * 0.48,
                    dir.getStepY() * 0.48,
                    dir.getStepZ() * 0.48
                );
                for (double a : new double[]{-offset, 0.0, offset}) {
                    for (double b : new double[]{-offset, 0.0, offset}) {
                        if (a == 0.0 && b == 0.0) {
                            continue;
                        }
                        Vec3 sample = switch (dir.getAxis()) {
                            case Y -> faceCenter.add(a, 0.0, b);
                            case X -> faceCenter.add(0.0, a, b);
                            case Z -> faceCenter.add(a, b, 0.0);
                        };
                        BlockHitResult hit = clipBlock(level, player, eyePos, sample);
                        if (hit.getType() == HitResult.Type.BLOCK && targetPos.equals(hit.getBlockPos())) {
                            return true;
                        }
                    }
                }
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
