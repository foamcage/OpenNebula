package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.Action;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.WaterBoardPlan;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.WaterFlowGate;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardSolverSupport;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardSolverSupport.WarpCandidate;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

final class WaterBoardAutoHelper {
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final double LEVER_REACH_DISTANCE = 4.5;

    private WaterBoardAutoHelper() {
    }

    static void runPreKeybinds(WaterBoardSolverFeature feature) {
        if (!canRunAutoStep(feature)) {
            return;
        }
        RoomTransform transform = WaterBoardSolverFeature.roomTransform;
        WaterBoardPlan plan = WaterBoardSolverFeature.waterBoardPlan;
        if (transform == null || plan == null || !feature.areRoomChunksLoaded(transform)) {
            return;
        }
        Action headAction = CollectionsKt.firstOrNull(plan.getItems());
        if (headAction == null) {
            return;
        }
        if (!ensureAutoControlAcquired(feature)) {
            return;
        }
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        BlockPos leverWorldPos = transform.localToWorldPos(headAction.getLever().getTargetPos());
        Vec3 standingEye = MinecraftAccessor.getPlayer().position().add(0.0, 1.62, 0.0);
        if (WaterBoardSolverSupport.raycastLeverFrom(leverWorldPos, standingEye) == null) {
            executeEtherwarpToGate(feature, headAction, CollectionsKt.getOrNull(plan.getItems(), 1), transform);
            return;
        }
        if (MovementController.INSTANCE.isMovementLocked() || MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            return;
        }
        interactWithNextLever(feature, plan, headAction, leverWorldPos);
    }

    static boolean canRunAutoStep(WaterBoardSolverFeature feature) {
        if (!isAutoReady(feature)
            || MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.overlay() != null) {
            return false;
        }
        if (WaterBoardSolverFeature.pendingAction != null
            || WaterBoardSolverFeature.pendingWarpPos != null
            || DungeonSwapQueue.INSTANCE.isEntry()
            || HotbarSwapManager.INSTANCE.isState()) {
            return false;
        }
        return !MinecraftAccessor.getInstance().gameMode.isDestroying() && !MinecraftAccessor.getPlayer().isHandsBusy();
    }

    private static boolean ensureAutoControlAcquired(WaterBoardSolverFeature feature) {
        if (WaterBoardSolverFeature.controlsLocked) {
            return true;
        }
        if (!isAtStartingSpot(feature)) {
            WaterBoardSolverFeature.readySinceTick = null;
            return false;
        }
        if (WaterBoardSolverFeature.readySinceTick == null
            || MinecraftAccessor.getPlayer().tickCount - WaterBoardSolverFeature.readySinceTick < 3) {
            return false;
        }
        WaterBoardSolverFeature.controlsLocked = true;
        WaterBoardSolverFeature.savedHotbarSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        return true;
    }

    private static void interactWithNextLever(WaterBoardSolverFeature feature, WaterBoardPlan plan, Action headAction, BlockPos leverWorldPos) {
        BlockHitResult hitResult = WaterBoardSolverSupport.raycastLeverFrom(leverWorldPos, MinecraftAccessor.getPlayer().getEyePosition());
        if (hitResult == null) {
            return;
        }
        if (feature.getAutoMode() == 0 && !verifyLegitLeverAim(feature, leverWorldPos)) {
            return;
        }
        if (plan.resolveRemainingTicks(headAction, ServerTickTracker.INSTANCE.getTotalServerTicks()) > 0L) {
            return;
        }
        WaterBoardSolverFeature.pendingAction = headAction;
        WaterBoardSolverFeature.timeoutTimer.reset();
        if (feature.getAutoMode() == 0) {
            InputController.INSTANCE.rightClick();
        } else if (!(PlayerInteractionUtil.interactBlockDefault(hitResult, null, 2, null) instanceof Success)) {
            failAutoWater("Could not interact with the next lever");
        }
    }

    private static boolean verifyLegitLeverAim(WaterBoardSolverFeature feature, BlockPos leverWorldPos) {
        if (!ensureAimed(feature, leverWorldPos, false, new BlockAim(leverWorldPos, LEVER_REACH_DISTANCE))) {
            return false;
        }
        HitResult crosshair = MinecraftAccessor.getInstance().hitResult;
        BlockHitResult blockHit = crosshair instanceof BlockHitResult bhr ? bhr : null;
        if (blockHit == null || blockHit.getType() != Type.BLOCK || !Objects.equals(blockHit.getBlockPos(), leverWorldPos)) {
            cancelRotation();
            return false;
        }
        return true;
    }

    private static void executeEtherwarpToGate(WaterBoardSolverFeature feature, Action currentAction, Action nextAction, RoomTransform transform) {
        if (!ensureEtherwarpSelected()) {
            return;
        }
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null
        );
        if (!MovementController.INSTANCE.isMovementLocked() || !MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 eyePos = player.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, null, 1, null), 0.0);
        WarpCandidate candidate = WaterBoardSolverSupport.findBestEtherwarpSpot(
            currentAction, nextAction, transform, eyePos, player.position()
        );
        if (candidate == null) {
            failAutoWater("Cannot etherwarp to an access block for the next lever");
            return;
        }
        if (feature.getAutoMode() == 0 && !verifyLegitEtherwarpAim(feature, candidate, eyePos)) {
            return;
        }
        WaterBoardSolverFeature.pendingWarpPos = candidate.blockPos();
        WaterBoardSolverFeature.timeoutTimer.reset();
        if (feature.getAutoMode() == 0) {
            InputController.INSTANCE.rightClick();
        } else {
            ((MixinMultiPlayerGameMode) MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
            BlockPredictionHelper.sendPredictedAction(
                MinecraftAccessor.getLevel(),
                (PredictiveAction) seq -> WaterBoardSolverFeature.createUseItemPacket(candidate.rotation(), seq)
            );
        }
    }

    private static boolean ensureEtherwarpSelected() {
        ItemStack selected = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
        if (isEtherwarpItem(selected)) {
            return true;
        }
        for (int slot = 0; slot < HOTBAR_SLOT_COUNT; slot++) {
            if (isEtherwarpItem(MinecraftAccessor.getPlayer().getInventory().getItem(slot))) {
                DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, slot, null, 2, null);
                return false;
            }
        }
        failAutoWater("No etherwarp AOTV or AOTE in your hotbar");
        return false;
    }

    private static boolean verifyLegitEtherwarpAim(WaterBoardSolverFeature feature, WarpCandidate candidate, Vec3 eyePos) {
        if (!ensureAimed(feature, candidate.blockPos(), true, new ExactAim(candidate.rotation()))) {
            return false;
        }
        if (!RaycastUtil.canEtherwarpToBlockDefault(
            RaycastUtil.INSTANCE, Rotation.COMPANION.getRotationSecondary(), candidate.blockPos(), eyePos, 0.0F, 8, null
        )) {
            cancelRotation();
            return false;
        }
        HitResult crosshair = MinecraftAccessor.getInstance().hitResult;
        if (crosshair instanceof BlockHitResult blockHit && blockHit.getType() == Type.BLOCK) {
            BlockState hitBlockState = WorldUtils.getLoadedBlockState(blockHit.getBlockPos());
            if (hitBlockState.getBlock() instanceof LeverBlock || Objects.equals(hitBlockState.getBlock(), Blocks.CHEST)) {
                failAutoWater("An interactable block is in the way of the etherwarp");
                return false;
            }
        }
        return true;
    }

    static boolean isAtStartingSpot(WaterBoardSolverFeature feature) {
        RoomTransform transform = WaterBoardSolverFeature.roomTransform;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (transform == null || player == null) {
            return false;
        }
        int expectedY = transform.localToWorldPos(WaterFlowGate.WATER.getTargetPos()).above().getY();
        if (!player.onGround() || player.blockPosition().getY() != expectedY || !feature.areRoomChunksLoaded(transform)) {
            return false;
        }
        Vec3 eyePos = player.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, null, 1, null), 0.0);
        for (WaterFlowGate gate : WaterFlowGate.values()) {
            BlockPos gatePos = transform.localToWorldPos(gate.getTargetPos());
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, gatePos, eyePos, false, 0.0, 0.0F, 28, null) == null) {
                return false;
            }
        }
        return true;
    }

    static boolean isAutoReady(WaterBoardSolverFeature feature) {
        DungeonRoom room = WaterBoardSolverFeature.currentRoom;
        if (!feature.getAuto()
            || WaterBoardSolverFeature.waterBoardRunner.isActive()
            || WaterBoardSolverFeature.errorMessage != null
            || room == null
            || feature.resolveActiveWaterBoardRoom() != room) {
            return false;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        RoomTransform currentTransform = nameInfo != null ? nameInfo.getRoomTransform() : null;
        if (!Objects.equals(currentTransform, WaterBoardSolverFeature.roomTransform)) {
            return false;
        }
        WaterBoardPlan plan = WaterBoardSolverFeature.waterBoardPlan;
        return plan != null && !plan.isActive() && !plan.getItems().isEmpty();
    }

    private static boolean isEtherwarpItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String itemId = SkyBlockItemUtils.resolveText(stack);
        if (!Objects.equals(itemId, "ASPECT_OF_THE_VOID") && !Objects.equals(itemId, "ASPECT_OF_THE_END")) {
            return false;
        }
        CompoundTag tag = SkyBlockItemUtils.resolveCompoundTag(stack);
        return tag != null && tag.getIntOr("ethermerge", 0) == 1;
    }

    private static boolean ensureAimed(WaterBoardSolverFeature feature, BlockPos targetPos, boolean isWarp, RotationTarget rotationTarget) {
        if (!Objects.equals(WaterBoardSolverFeature.activeRotationPos, targetPos) || WaterBoardSolverFeature.activeRotationIsWarp != isWarp) {
            cancelRotation();
            WaterBoardSolverFeature.activeRotationPos = targetPos;
            WaterBoardSolverFeature.activeRotationIsWarp = isWarp;
        }
        if (WaterBoardSolverFeature.rotationCompleted) {
            return true;
        }
        if (RotationController.INSTANCE.isRunning()) {
            return false;
        }
        int epoch = WaterBoardSolverFeature.rotationEpoch;
        WaterBoardSolverFeature.rotationInFlight = true;
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            rotationTarget,
            new AimSettings(
                feature.getRotationDurationMultiplier().doubleValue() * 0.3,
                false,
                () -> WaterBoardSolverFeature.onRotationCancelled(epoch),
                () -> WaterBoardSolverFeature.onRotationCompleted(epoch)
            ),
            false,
            4,
            null
        );
        return false;
    }

    static void cancelRotation() {
        if (WaterBoardSolverFeature.rotationInFlight) {
            RotationController.INSTANCE.stopTask();
        }
        WaterBoardSolverFeature.rotationInFlight = false;
        WaterBoardSolverFeature.activeRotationPos = null;
        WaterBoardSolverFeature.rotationCompleted = false;
        WaterBoardSolverFeature.rotationEpoch++;
    }

    static void failAutoWater(String reason) {
        WaterBoardSolverFeature.waterBoardRunner.handleWaterBoardPlan(
            WaterBoardSolverFeature.waterBoardPlan, WaterBoardSolverFeature.pendingAction != null
        );
        String detail = WaterBoardSolverFeature.waterBoardRunner.isActive()
            ? reason + ". The board is out of sync and can't be retried this dungeon."
            : reason + ". Toggle Auto Water to retry.";
        if (WaterBoardSolverFeature.errorMessage == null) {
            NebulaChatLogger.processTextSecondary("Auto Water", detail);
        }
        WaterBoardSolverFeature.errorMessage = detail;
        WaterBoardSolverFeature.pendingAction = null;
        WaterBoardSolverFeature.pendingWarpPos = null;
        releaseControls(true);
    }

    static void abortAutoRun() {
        WaterBoardSolverFeature.waterBoardRunner.handleWaterBoardPlan(
            WaterBoardSolverFeature.waterBoardPlan, WaterBoardSolverFeature.pendingAction != null
        );
        releaseControls(true);
        if (!WaterBoardSolverFeature.waterBoardRunner.isActive()) {
            WaterBoardSolverFeature.errorMessage = null;
        }
    }

    static void resetRoomState() {
        WaterBoardSolverFeature.waterBoardRunner.handleWaterBoardPlan(
            WaterBoardSolverFeature.waterBoardPlan, WaterBoardSolverFeature.pendingAction != null
        );
        releaseControls(true);
        WaterBoardSolverFeature.pendingAction = null;
        WaterBoardSolverFeature.pendingWarpPos = null;
        if (!WaterBoardSolverFeature.waterBoardRunner.isActive()) {
            WaterBoardSolverFeature.errorMessage = null;
        }
        WaterBoardSolverFeature.currentRoom = null;
        WaterBoardSolverFeature.roomTransform = null;
        WaterBoardSolverFeature.waterBoardPlan = null;
        WaterBoardSolverFeature.leverPosMap = MapsKt.emptyMap();
        WaterBoardSolverFeature.poweredLevers.clear();
    }

    static void releaseControls(boolean restoreSlot) {
        WaterBoardSolverFeature.readySinceTick = null;
        try {
            cancelRotation();
        } finally {
            if (WaterBoardSolverFeature.controlsLocked) {
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                WaterBoardSolverFeature.controlsLocked = false;
            }
        }
        Integer slot = WaterBoardSolverFeature.savedHotbarSlot;
        WaterBoardSolverFeature.savedHotbarSlot = null;
        if (restoreSlot
            && slot != null
            && MinecraftAccessor.getPlayer() != null
            && (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != slot || DungeonSwapQueue.INSTANCE.isEntry())) {
            DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, slot, null, 2, null);
        }
    }
}
