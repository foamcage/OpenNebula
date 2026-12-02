package zip.nebula.client.feature.dojo.stamina;

import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dojo.DataHolderFallback;
import zip.nebula.client.feature.dojo.StaminaChallengeFeature;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Opening;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Pass;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;

public final class StaminaArenaNavigator {
    private StaminaArenaNavigator() {
    }

    public static boolean detectArena(StaminaChallengeFeature self, LocalPlayer player) {
        if (!player.onGround()) {
            return false;
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        BlockPos bestCenter = findNearestCenterBrick(level, player.blockPosition());
        if (bestCenter == null) {
            return false;
        }
        StaminaChallengeFeature.blockPos = bestCenter;
        StaminaChallengeFeature.count = bestCenter.getY() + 1;
        int minX = bestCenter.getX();
        int maxX = bestCenter.getX();
        int minZ = bestCenter.getZ();
        int maxZ = bestCenter.getZ();
        while (minX > bestCenter.getX() - 20 && self.canHandleCount(minX - 1, bestCenter.getY(), bestCenter.getZ())) {
            minX--;
        }
        while (maxX < bestCenter.getX() + 20 && self.canHandleCount(maxX + 1, bestCenter.getY(), bestCenter.getZ())) {
            maxX++;
        }
        while (minZ > bestCenter.getZ() - 20 && self.canHandleCount(bestCenter.getX(), bestCenter.getY(), minZ - 1)) {
            minZ--;
        }
        while (maxZ < bestCenter.getZ() + 20 && self.canHandleCount(bestCenter.getX(), bestCenter.getY(), maxZ + 1)) {
            maxZ++;
        }
        StaminaChallengeFeature.intRange = new IntRange(minX, maxX);
        StaminaChallengeFeature.intRangePrimary = new IntRange(minZ, maxZ);
        return true;
    }

    private static BlockPos findNearestCenterBrick(ClientLevel level, BlockPos playerPos) {
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int idx = 0; idx < 21 * 21 * 11; idx++) {
            int dx = idx / (21 * 11) - 10;
            int dz = (idx / 11) % 21 - 10;
            int dy = idx % 11 - 5;
            StaminaChallengeFeature.mutableBlockPos.set(playerPos.getX() + dx, playerPos.getY() + dy, playerPos.getZ() + dz);
            if (!level.getBlockState(StaminaChallengeFeature.mutableBlockPos).is(Blocks.CHISELED_STONE_BRICKS)) {
                continue;
            }
            double distSq = StaminaChallengeFeature.mutableBlockPos.distSqr(playerPos);
            if (distSq < bestDistSq) {
                best = StaminaChallengeFeature.mutableBlockPos.immutable();
                bestDistSq = distSq;
            }
        }
        return best;
    }

    public static void floodFillPlatform(StaminaChallengeFeature self, BlockPos pos) {
        BlockPos center = StaminaChallengeFeature.blockPos;
        ArrayDeque frontier = new ArrayDeque(CollectionsKt.listOf(Long.valueOf(self.resolveTimestampForCount(pos.getX(), pos.getZ()))));
        while (!frontier.isEmpty()) {
            long key = ((Number) frontier.removeFirst()).longValue();
            int x = self.resolveCountForTimestampPrimary(key);
            int z = self.resolveCountForTimestamp(key);
            if (!StaminaChallengeFeature.seenSet.contains(key)
                && Math.abs(x - center.getX()) <= 15
                && Math.abs(z - center.getZ()) <= 15
                && self.canHandleCount(x, z)) {
                StaminaChallengeFeature.seenSet.add(key);
                frontier.add(self.resolveTimestampForCount(x + 1, z));
                frontier.add(self.resolveTimestampForCount(x - 1, z));
                frontier.add(self.resolveTimestampForCount(x, z + 1));
                frontier.add(self.resolveTimestampForCount(x, z - 1));
            }
        }
    }

    public static void movePlayerByStep(LocalPlayer player, int stepX, int stepZ, boolean sneak) {
        double yawRad = Math.toRadians((double) player.getYRot());
        double forward = (double) (-stepX) * Math.sin(yawRad) + (double) stepZ * Math.cos(yawRad);
        double strafe = (double) stepX * Math.cos(yawRad) + (double) stepZ * Math.sin(yawRad);
        MovementController.OverrideClientInput.INSTANCE.setOverrides(
            forward > 0.5, forward < -0.5, strafe > 0.5, strafe < -0.5, false, sneak, false
        );
    }

    public static void movePlayerToTarget(
        StaminaChallengeFeature self,
        LocalPlayer player,
        double targetX,
        double targetZ,
        boolean tightX,
        boolean tightZ
    ) {
        StaminaChallengeFeature.enabledFallback = true;
        boolean onGround = player.onGround();
        double tolX = tightX ? 0.08 : 0.5;
        double tolZ = tightZ ? 0.08 : 0.5;
        double errX = Math.abs(targetX - player.getX());
        double errZ = Math.abs(targetZ - player.getZ());
        boolean withinOtherAxis = (tightX || errX <= tolX) && (tightZ || errZ <= tolZ);
        boolean needsMicroSneak = (tightX && tolX <= errX && errX <= 0.6) || (tightZ && tolZ <= errZ && errZ <= 0.6);
        int moveX = onGround ? self.resolveCountForDistance(targetX, player.getX(), player.getDeltaMovement().x, tolX) : 0;
        int moveZ = onGround ? self.resolveCountForDistance(targetZ, player.getZ(), player.getDeltaMovement().z, tolZ) : 0;
        self.applyPlayer(player, moveX, moveZ, onGround && withinOtherAxis && needsMicroSneak && errX <= 0.6 && errZ <= 0.6);
    }

    public static boolean aimTowardsRotation(StaminaChallengeFeature self, LocalPlayer player, Rotation desiredRot) {
        Rotation prev = StaminaChallengeFeature.rotation;
        boolean changed = prev == null
            || Math.abs(Mth.wrapDegrees(prev.getYaw() - desiredRot.getYaw())) > 0.5F
            || Math.abs(prev.getPitch() - desiredRot.getPitch()) > 2.0F;
        if (changed || StaminaChallengeFeature.timestamp - StaminaChallengeFeature.timestampPrimary >= 40L) {
            StaminaChallengeFeature.rotation = desiredRot;
            StaminaChallengeFeature.timestampPrimary = StaminaChallengeFeature.timestamp;
            RotationController.invokeWithDefaults(
                RotationController.INSTANCE, new ExactAim(desiredRot), new AimSettings(false), false, 4, null
            );
        }
        if (Math.abs(Mth.wrapDegrees(player.getYRot() - desiredRot.getYaw())) <= 3.0F) {
            return true;
        }
        self.updateState();
        return false;
    }

    public static boolean aimTowardsYaw(StaminaChallengeFeature self, LocalPlayer player, float desiredYaw) {
        if (Math.abs(Mth.wrapDegrees(player.getYRot() - desiredYaw)) <= 3.0F) {
            return true;
        }
        self.updateState();
        if (!Intrinsics.areEqual(StaminaChallengeFeature.factor, desiredYaw)
            || StaminaChallengeFeature.timestamp - StaminaChallengeFeature.timestampPrimary >= 40L) {
            StaminaChallengeFeature.factor = desiredYaw;
            StaminaChallengeFeature.timestampPrimary = StaminaChallengeFeature.timestamp;
            RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new ExactAim(new Rotation(desiredYaw, player.getXRot())),
                new AimSettings(false),
                false,
                4,
                null
            );
        }
        return false;
    }

    public static boolean sprintTowardsFarTarget(StaminaChallengeFeature self, LocalPlayer player, double targetX, double targetZ) {
        double dx = targetX - player.getX();
        double dz = targetZ - player.getZ();
        if (Math.hypot(dx, dz) <= 1.2) {
            return false;
        }
        Rotation moveRot = new Rotation((float) Math.toDegrees(Math.atan2(-dx, dz)), player.getXRot());
        if (!self.canHandlePlayer(player, moveRot)) {
            return true;
        }
        StaminaChallengeFeature.enabledFallback = true;
        self.applyEnabled(false, false, true);
        return true;
    }

    public static Rotation computeWallAimRotation(LocalPlayer player, Pass pass, int dir, Opening opening) {
        DataHolderFallback wall = pass.getWall();
        double wallPlane = (dir < 0 ? (double) wall.getCountPrimary() + 1.0 : (double) wall.getCountPrimary()) - (double) dir * 2.0;
        double aimY = (double) StaminaChallengeFeature.count
            + (double) (opening.getBottom() + Math.min(opening.getTop() + 1, opening.getBottom() + 3)) / 2.0;
        double aimX = wall.getOption() == StaminaChallengeFeature.Option.X ? wallPlane : pass.getDistance();
        double aimZ = wall.getOption() == StaminaChallengeFeature.Option.X ? pass.getDistance() : wallPlane;
        Vec3 eye = player.getEyePosition();
        double dx = aimX - eye.x;
        double dz = aimZ - eye.z;
        return new Rotation(
            (float) Math.toDegrees(Math.atan2(-dx, dz)),
            (float) (-Math.toDegrees(Math.atan2(aimY - eye.y, Math.hypot(dx, dz))))
        );
    }

    public static String describeTouchedBox(StaminaChallengeFeature self, LocalPlayer player, DataHolderFallback wall) {
        double across = self.resolveDistanceForPlayer(player, wall.getOption());
        double relY = player.getY() - (double) StaminaChallengeFeature.count;
        double height = player.isCrouching() ? 1.5 : 1.8;
        int minCol = Mth.floor(across - 0.3);
        int maxCol = Mth.floor(across + 0.3 - 1.0E-6);
        int minRow = Math.max(0, Mth.floor(relY));
        int maxRow = Mth.floor(relY + height - 1.0E-6);
        for (int col = minCol; col <= maxCol; col++) {
            int hitRow = findSolidRowInColumn(self, wall, col, minRow, maxRow);
            if (hitRow >= 0) {
                return wall.getOption().getLabelPrimary() + " column " + col + " row " + hitRow
                    + " with the feet " + self.resolveLabelForDistance(relY)
                    + " up and " + self.resolveLabelForDistance(across) + " across";
            }
        }
        return null;
    }

    private static int findSolidRowInColumn(
        StaminaChallengeFeature self,
        DataHolderFallback wall,
        int col,
        int minRow,
        int maxRow
    ) {
        for (int row = minRow; row <= maxRow; row++) {
            if (self.canHandleDataHolderFallbackPrimary(wall, col, row)) {
                return row;
            }
        }
        return -1;
    }
}
