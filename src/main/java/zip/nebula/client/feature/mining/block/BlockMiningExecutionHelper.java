package zip.nebula.client.feature.mining.block;

import java.util.Objects;
import java.util.SortedSet;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class BlockMiningExecutionHelper {

    private BlockMiningExecutionHelper() {
    }

    public static void sendAbortDestroyIfActive() {
        if (!BlockMiningController.enabledSecondary) {
            return;
        }
        ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
        if (connection != null) {
            connection.send(new ServerboundPlayerActionPacket(
                Action.ABORT_DESTROY_BLOCK, BlockMiningController.blockPos, Direction.DOWN
            ));
        }
        BlockMiningController.enabledSecondary = false;
    }

    public static boolean isRecentlyPacketMining() {
        if (BlockMiningController.enabledSecondary) {
            return true;
        }
        if (BlockMiningController.blockPosPrimary == null || BlockMiningController.startedAt == null) {
            return false;
        }
        BlockState state = WorldUtils.getBlockStateOrCached(BlockMiningController.blockPosPrimary);
        if (state == null) {
            return false;
        }
        long elapsed = KotlinStdlib.instantMinus(System.INSTANCE.now(), BlockMiningController.startedAt);
        if (!state.isAir()
                && !Objects.equals(state.getBlock(), Blocks.BEDROCK)
                && KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(3, DurationUnit.SECONDS)) <= 0) {
            return true;
        }
        BlockMiningController.blockPosPrimary = null;
        BlockMiningController.startedAt = null;
        return false;
    }

    public static boolean checkBlockBrokenOrStuck(BlockMiningController owner, BlockPos pos) {
        if (BlockMiningController.miningSettings.isInstaMine() && BlockMiningController.enabled) {
            return true;
        }
        BlockState state = WorldUtils.getBlockStateOrCached(pos);
        if (state.isAir() || !Objects.equals(state.getBlock(), BlockMiningController.block)) {
            if (!state.isAir()) {
                BlockMiningController.blockPosSecondary = pos;
            }
            return true;
        }
        if (BlockMiningController.miningSettings.isMovement() && BlockMiningController.tickCounter > 0 && !isTargetStillReachable(pos)) {
            NebulaChatLogger.logText("Target no longer reachable (movement drift)");
            sendAbortDestroyIfActive();
            failAndStop(owner);
            return false;
        }
        updateDestructionProgressAndRestartIfStuck(pos);
        return false;
    }

    private static boolean isTargetStillReachable(BlockPos pos) {
        return Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            pos,
            BlockMiningController.miningSettings.getReach(),
            null,
            BlockMiningController.miningSettings.isClosestRotation(),
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2020,
            null
        ) != null;
    }

    private static void updateDestructionProgressAndRestartIfStuck(BlockPos pos) {
        SortedSet<?> progressSet = (SortedSet<?>) MinecraftAccessor.getLevel().destructionProgress().get(pos.asLong());
        BlockDestructionProgress latest = progressSet != null
            ? (BlockDestructionProgress) CollectionsKt.lastOrNull(progressSet)
            : null;
        float progress = latest != null ? (float) latest.getProgress() : -1.0F;
        if (progress != BlockMiningController.ratio) {
            BlockMiningController.ratio = progress;
            BlockMiningController.startedAtPrimary = System.INSTANCE.now();
            return;
        }
        long stuckDuration = KotlinStdlib.instantMinus(System.INSTANCE.now(), BlockMiningController.startedAtPrimary);
        if (BlockMiningController.tickCounter <= 10
                || KotlinStdlib.durationCompare(stuckDuration, DurationKt.toDuration(3, DurationUnit.SECONDS)) <= 0) {
            return;
        }
        NebulaChatLogger.logText("Mining stuck, restarting");
        if (!isPacketMiningAllowed()) {
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            sendAbortDestroyIfActive();
        }
        BlockMiningController.tickCounter = 0;
        BlockMiningController.ratio = -1.0F;
        BlockMiningController.startedAtPrimary = System.INSTANCE.now();
        BlockMiningController.count = 5;
    }

    public static boolean tickAimAndAttack(BlockMiningController owner) {
        Rotation targetRotation = BlockMiningAimResolver.refreshAndResolveTargetRotation(owner);
        if (targetRotation == null) {
            NebulaChatLogger.logText("No rotation found");
            failAndStop(owner);
            return true;
        }
        if (!doesRotationHitTarget(targetRotation, BlockMiningController.miningSettings.getReach())) {
            NebulaChatLogger.logText("Can't reach");
            failAndStop(owner);
            return true;
        }
        if (handleTrackableMobInCrosshair(owner)) {
            return false;
        }
        boolean usePacketMining = isPacketMiningAllowed();
        if (!usePacketMining && handleOutOfReachEntityBlocking(owner)) {
            return true;
        }
        clearStaleFallbackBlock();
        boolean crosshairOnBlock = isCrosshairOnTargetOrFallback();
        BlockMiningController.context = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            owner.resolveBlockAimForBlockPos(
                BlockMiningController.blockPos,
                BlockMiningController.vec,
                BlockMiningController.miningSettings.getReach(),
                BlockMiningController.enabledPrimary ? 0.05 : null
            ),
            new AimSettings(BlockMiningController.miningSettings.getRotationDurationModifier()),
            false,
            4,
            null
        );
        boolean attacking = usePacketMining
            ? stepPacketMining(targetRotation)
            : setAttackKeyPressed(crosshairOnBlock);
        return stepMovementAndPostChecks(owner, targetRotation, attacking);
    }

    private static boolean doesRotationHitTarget(Rotation rotation, double reach) {
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            rotation,
            reach,
            false,
            false,
            false,
            false,
            null,
            240,
            null
        );
        return RaycastUtil.INSTANCE.didHitBlock(hit, BlockMiningController.blockPos);
    }

    private static boolean isPacketMiningAllowed() {
        if (!BlockMiningController.miningSettings.isPacketMining()) {
            return false;
        }
        Instant disabledAt = BlockMiningController.startedAtSecondary;
        if (disabledAt == null) {
            return true;
        }
        long elapsed = KotlinStdlib.instantMinus(System.INSTANCE.now(), disabledAt);
        return KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(30, DurationUnit.SECONDS)) >= 0;
    }

    private static boolean handleTrackableMobInCrosshair(BlockMiningController owner) {
        if (!(MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult entityHit)) {
            return false;
        }
        Entity entity = entityHit.getEntity();
        if (!(entity instanceof LivingEntity living)
                || !HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, living, null, 1, null)) {
            return false;
        }
        NebulaChatLogger.logText("Entity on the way");
        owner.updateState();
        if (!BlockMiningController.enabledExtra) {
            InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
        BlockMiningController.enabledExtra = !BlockMiningController.enabledExtra;
        return true;
    }

    private static boolean handleOutOfReachEntityBlocking(BlockMiningController owner) {
        if (BlockMiningAimResolver.isRayBlockedByOutOfReachEntity() && !BlockMiningAimResolver.tryFindUnblockedCorner()) {
            BlockMiningController.tickCounterSecondary++;
            if (BlockMiningController.tickCounterSecondary >= 5) {
                NebulaChatLogger.logText("Entity out of reach in the way, skipping block");
                owner.updateState();
                failAndStop(owner);
                return true;
            }
        } else {
            BlockMiningController.tickCounterSecondary = 0;
        }
        return false;
    }

    private static void clearStaleFallbackBlock() {
        if (BlockMiningController.blockPosFallback == null) {
            return;
        }
        BlockState fallbackState = WorldUtils.getBlockStateOrCached(BlockMiningController.blockPosFallback);
        if (fallbackState.isAir() || Objects.equals(fallbackState.getBlock(), Blocks.BEDROCK)) {
            BlockMiningController.blockPosFallback = null;
        }
    }

    private static boolean isCrosshairOnTargetOrFallback() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return false;
        }
        if (RaycastUtil.INSTANCE.didHitBlock(blockHit, BlockMiningController.blockPos)) {
            return true;
        }
        return BlockMiningController.blockPosFallback != null
            && RaycastUtil.INSTANCE.didHitBlock(blockHit, BlockMiningController.blockPosFallback);
    }

    private static boolean stepPacketMining(Rotation rotation) {
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            rotation,
            RangesKt.coerceAtMost(BlockMiningController.miningSettings.getReach(), 4.5),
            false,
            false,
            false,
            false,
            null,
            248,
            null
        );
        if (!BlockMiningController.enabledSecondary
                && (hit.getType() != HitResult.Type.BLOCK
                    || !RaycastUtil.INSTANCE.didHitBlock(hit, BlockMiningController.blockPos))) {
            return false;
        }
        if (BlockMiningController.enabledSecondary) {
            BlockPos effectPos = hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : BlockMiningController.blockPos;
            MinecraftAccessor.getLevel().addBreakingBlockEffect(effectPos, hit.getDirection());
            MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
            return true;
        }
        float rotDist = Rotation.COMPANION.getRotationSecondary().computeDistance(rotation);
        if (rotDist > BlockMiningController.miningSettings.getRotationDistanceThreshold()) {
            return false;
        }
        BlockPredictionHelper.sendPredictedAction(
            MinecraftAccessor.getLevel(),
            seq -> new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, hit.getBlockPos(), hit.getDirection(), seq)
        );
        MinecraftAccessor.getLevel().addBreakingBlockEffect(hit.getBlockPos(), hit.getDirection());
        MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
        BlockMiningController.enabledSecondary = true;
        return true;
    }

    private static boolean setAttackKeyPressed(boolean press) {
        var keyAttack = MinecraftAccessor.getInstance().options.keyAttack;
        if (press) {
            var gameMode = MinecraftAccessor.getInstance().gameMode;
            if (keyAttack.isDown()
                    && BlockMiningController.tickCounter >= 2
                    && gameMode != null
                    && !gameMode.isDestroying()) {
                InputController.INSTANCE.resetKey(keyAttack);
            }
            InputController.INSTANCE.pressKey(keyAttack);
            return true;
        }
        InputController.INSTANCE.resetKey(keyAttack);
        return false;
    }

    private static boolean stepMovementAndPostChecks(
        BlockMiningController owner,
        Rotation targetRotation,
        boolean attacking
    ) {
        Boolean moving = BlockMiningController.miningSettings.isMovement() ? applyDistanceMovement(owner) : Boolean.FALSE;
        if (moving == null) {
            return false;
        }
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE,
            null,
            null,
            null,
            null,
            null,
            BlockMiningController.miningSettings.isSneak(),
            null,
            95,
            null
        );
        boolean targetOutOfRange = !moving && !doesRotationHitTarget(targetRotation, 4.5);
        boolean crosshairStalled = !moving && !attacking && !RotationController.INSTANCE.isRunning();
        if (targetOutOfRange || crosshairStalled) {
            BlockMiningController.tickCounterPrimary++;
            if (targetOutOfRange) {
                NebulaChatLogger.logText("Changing corner because can't reach");
                if (BlockMiningController.tickCounterPrimary >= 40) {
                    NebulaChatLogger.logText("Target unreachable for too long");
                    failAndStop(owner);
                    return true;
                }
                BlockMiningController.vec = null;
                BlockMiningController.enabledPrimary = false;
            } else if (BlockMiningController.tickCounterPrimary >= 24) {
                NebulaChatLogger.logText("Crosshair failed to lock onto target block");
                failAndStop(owner);
                return true;
            } else if (BlockMiningController.tickCounterPrimary % 6 == 0) {
                NebulaChatLogger.logText("Re-sampling aim point because crosshair missed target");
                BlockMiningController.vec = null;
                BlockMiningController.enabledPrimary = false;
            }
        } else {
            BlockMiningController.tickCounterPrimary = 0;
        }

        if (moving && MinecraftAccessor.getPlayer().horizontalCollision && handleCollisionUnreachable(owner)) {
            return true;
        }
        return attacking;
    }

    private static boolean handleCollisionUnreachable(BlockMiningController owner) {
        if (!isTargetStillReachable(BlockMiningController.blockPos)) {
            NebulaChatLogger.logText("Target unreachable after collision");
            sendAbortDestroyIfActive();
            failAndStop(owner);
            return true;
        }
        double reach = BlockMiningController.miningSettings.getReach();
        if (BlockMiningController.vec != null
                && !owner.canHandleBlockPos(BlockMiningController.blockPos, BlockMiningController.vec, reach)) {
            NebulaChatLogger.logText("Changing corner after collision");
            BlockMiningController.vec = null;
            BlockMiningController.enabledPrimary = false;
        }
        return false;
    }

    private static Boolean applyDistanceMovement(BlockMiningController owner) {
        double distance = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(BlockMiningController.vec);
        double maxReach = RangesKt.coerceAtMost(BlockMiningController.miningSettings.getReach(), 4.5);
        boolean moving = false;
        if (distance > maxReach - 0.2) {
            moving = canStepSafely(true);
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, moving, false, null, null, null, null, null, 124, null
            );
        } else if (distance < 1.0) {
            moving = canStepSafely(false);
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, false, moving, null, null, null, null, null, 124, null
            );
        } else {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, false, false, null, null, null, null, null, 124, null
            );
        }
        if (!moving && distance > maxReach) {
            NebulaChatLogger.logText("Can't reach");
            failAndStop(owner);
            return null;
        }
        return moving;
    }

    private static boolean canStepSafely(boolean forward) {
        PlayerPhysicsSimulator sim = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
        sim.applyPlayer(MinecraftAccessor.getPlayer());
        sim.setFactor(Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION, BlockMiningController.vec, null, 2, null
        ).getYaw());
        sim.setInternalEnabled(!BlockMiningController.miningSettings.isSneak());
        sim.setDirectEnabled(BlockMiningController.miningSettings.isSneak());
        sim.setExtendedEnabled(false);
        float impulse = forward ? 0.3F : -0.3F;

        for (int step = 0; step < 2; step++) {
            sim.setSecondaryFactor(impulse);
            sim.setAlternateFactor(0.0F);
            sim.processTargetExtended();
            if (sim.getPosition().distanceTo(sim.getPrimaryPosition()) <= 0.01) {
                return false;
            }
            if (!sim.isEnabled() || sim.isPrimaryEnabled()) {
                return false;
            }
        }
        return true;
    }

    public static void failAndStop(BlockMiningController owner) {
        Runnable failCallback = BlockMiningController.miningSettings.getFailCallback();
        if (failCallback != null) {
            failCallback.run();
        }
        owner.stopTask();
    }
}
