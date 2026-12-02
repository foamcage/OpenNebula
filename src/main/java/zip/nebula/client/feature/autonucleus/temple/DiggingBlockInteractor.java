package zip.nebula.client.feature.autonucleus.temple;

import java.util.Locale;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

/**
 * Block mining, cobblestone placement, face raycasting, and hotbar management for {@link DiggingState}.
 */
final class DiggingBlockInteractor {
    private DiggingBlockInteractor() {
    }

    @SuppressWarnings("unchecked")
    static void mineTargetBlock(DiggingState state, DiggingState.SecondaryPositionState target, int remainingCount) {
        state.nucleusTravelFallback.updateBlockPos();
        state.fallbackBlockPos = null;
        state.altCooldownTimer.reset();
        state.extraCount = 0;
        state.updateEntry();

        BlockPos targetPos = target.getBlockPos();
        if (!Objects.equals(state.extraBlockPos, targetPos)) {
            int attempts = KotlinReflectBridge.unboxInt(
                    state.altLookupMap.merge(
                            targetPos,
                            1,
                            (prev, inc) -> KotlinReflectBridge.unboxInt(prev) + KotlinReflectBridge.unboxInt(inc)
                    )
            );
            if (attempts > 6) {
                DiggingState.invokeWithDefaults(state, targetPos, "kept starting over on", false, 4, null);
                return;
            }
            String posText = PowderMacroLogger.INSTANCE.resolveVarGetY(targetPos);
            String blockName = WorldUtils.getBlockStateOrCached(targetPos).getBlock().getName().getString();
            NebulaChatLogger.logText(
                    state.getStepName(),
                    "Mining " + posText + " (" + blockName + "), " + remainingCount + " left"
            );
            state.fallbackCooldownTimer.reset();
        }

        state.extraBlockPos = targetPos;
        Integer miningSlot = MiningMacroFeature.INSTANCE.getIndex();
        if (miningSlot == null) {
            state.updateText(
                    "pickaxe or drill",
                    stack -> TempleSkipController.canHandleTempleSkipAlt(TempleSkipController.INSTANCE, (ItemStack) stack)
            );
            return;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, miningSlot, "Auto Nucleus Dig", null, 4, null);
        if (HotbarSlotStack.INSTANCE.isState()) {
            BlockMiningController.INSTANCE.applyBlockPos(
                    targetPos,
                    new BlockMiningController.MiningSettings(4.5, 0.4)
            );
        }
    }

    static void placeTargetBlock(
            DiggingState state,
            DiggingState.SecondaryPositionState target,
            DiggingState.PositionState placement
    ) {
        state.nucleusTravelFallback.updateBlockPos();
        state.fallbackBlockPos = null;
        state.altCooldownTimer.reset();
        state.updateExtraBlock();
        if (state.secondaryBlockPos != null) {
            MovementController.OverrideClientInput.setOverridesDefault(
                    MovementController.OverrideClientInput.INSTANCE,
                    false, null, null, null, null, true, null, 94, null
            );
        }

        Integer cobbleSlot = findCobblestoneHotbarSlot();
        if (cobbleSlot == null) {
            handleMissingHotbarCobblestone(state);
            return;
        }

        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, cobbleSlot, "Auto Nucleus Dig", null, 4, null);
        state.entry = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new BlockAim(placement.getBlockPos(), placement.getPosition(), 4.5),
                TempleSkipController.getEntry(),
                false,
                4,
                null
        );
        tryInteractBlockPlacement(state, target, placement);
    }

    private static Integer findCobblestoneHotbarSlot() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        for (int slot = 0; slot <= 8; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (TempleSkipController.canHandleTempleSkipAltAlt(TempleSkipController.INSTANCE, stack)) {
                return slot;
            }
        }
        return null;
    }

    private static void handleMissingHotbarCobblestone(DiggingState state) {
        if (hasMatchingInventoryItem(stack ->
                TempleSkipController.canHandleTempleSkipAltAlt(TempleSkipController.INSTANCE, stack))) {
            state.updateText(
                    "cobblestone",
                    stack -> TempleSkipController.canHandleTempleSkipAltAlt(TempleSkipController.INSTANCE, (ItemStack) stack)
            );
        } else {
            state.secondaryText = "out of cobblestone";
        }
    }

    @SuppressWarnings("unchecked")
    private static void tryInteractBlockPlacement(
            DiggingState state,
            DiggingState.SecondaryPositionState target,
            DiggingState.PositionState placement
    ) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return;
        }
        if (!Objects.equals(blockHit.getBlockPos(), placement.getBlockPos())
                || blockHit.getDirection() != placement.getDirection()
                || !HotbarSlotStack.INSTANCE.isState()
                || !state.extraCooldownTimer.hasElapsed(true)) {
            return;
        }

        BlockPos targetPos = target.getBlockPos();
        int clicks = ((Number) state.lookupMap.merge(
                targetPos,
                1,
                (prev, inc) -> KotlinReflectBridge.unboxInt(prev) + KotlinReflectBridge.unboxInt(inc)
        )).intValue();
        if (clicks > 3) {
            if (target.isAltEnabled()) {
                state.trackedSet.add(targetPos);
            } else {
                DiggingState.invokeWithDefaults(state, targetPos, "Hypixel took back the block placed at", false, 4, null);
            }
            return;
        }

        String targetText = PowderMacroLogger.INSTANCE.resolveVarGetY(targetPos);
        String faceName = placement.getDirection().name().toLowerCase(Locale.ROOT);
        String supportText = PowderMacroLogger.INSTANCE.resolveVarGetY(placement.getBlockPos());
        NebulaChatLogger.logText(
                state.getStepName(),
                "Placing " + targetText + " on the " + faceName + " of " + supportText + ", click " + clicks
        );
        PlayerInteractionUtil.interactBlockDefault(blockHit, null, 2, null);
    }

    static void moveItemToHotbar(DiggingState state, String itemName, Function1 itemMatcher) {
        if (!hasMatchingInventoryItem(stack -> (Boolean) itemMatcher.invoke(stack))) {
            state.abortStepWithReset("The temple skip takes a " + itemName + ", there's none in your inventory.");
            return;
        }
        Integer targetSlot = NucleusItemHelper.INSTANCE.resolveCount(
                stack -> TempleSkipController.INSTANCE.matchesItemStackExtra((ItemStack) stack)
        );
        if (targetSlot == null) {
            state.abortStepWithReset(
                    "No hotbar slot for the " + itemName + ", every one holds something the run needs."
            );
            return;
        }

        NebulaChatLogger.logText(state.getStepName(), "Moving the " + itemName + " to hotbar slot " + (targetSlot + 1));
        state.updateDiggingState();
        state.nucleusTravelFallback.updateBlockPos();
        state.auxEnabled = true;
        InventoryTaskManager.invokeWithDefaults(
                InventoryTaskManager.INSTANCE,
                new InventoryTaskManager.Contract.ActionEntry(itemMatcher),
                targetSlot,
                0,
                false,
                success -> DiggingState.resolveAuxEnabled(state, itemName, (Boolean) success),
                12,
                null
        );
    }

    static boolean hasMatchingInventoryItem(Function1<ItemStack, Boolean> predicate) {
        for (Object item : SkyBlockMenuHelper.INSTANCE.getItemsFallback()) {
            if (predicate.invoke((ItemStack) item)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    static DiggingState.PositionState findPlacementFace(BlockPos pos) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player.getBoundingBox().intersects(new AABB(pos))) {
            return null;
        }
        Vec3 eyePosition = player.getEyePosition();
        for (Direction direction : (Iterable<Direction>) DiggingState.Entry.enumEntries) {
            BlockPos supportPos = pos.relative(direction.getOpposite());
            if (!DiggingState.COMPANION.matchesBlockPosSecondary(supportPos)) {
                continue;
            }
            DiggingState.PositionState hitState = findHitOnSupportFace(eyePosition, supportPos, direction);
            if (hitState != null) {
                return hitState;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static DiggingState.PositionState findHitOnSupportFace(
            Vec3 eyePosition,
            BlockPos supportPos,
            Direction direction
    ) {
        Vec3 faceCenter = Vec3.atCenterOf(supportPos).add(
                (double) direction.getStepX() * 0.5,
                (double) direction.getStepY() * 0.5,
                (double) direction.getStepZ() * 0.5
        );
        for (Pair<?, ?> offsetPair : (Iterable<Pair<?, ?>>) DiggingState.extraItems) {
            double firstOffset = ((Number) offsetPair.component1()).doubleValue();
            double secondOffset = ((Number) offsetPair.component2()).doubleValue();
            Vec3 samplePoint = offsetFacePoint(faceCenter, direction, firstOffset, secondOffset);
            if (eyePosition.distanceTo(samplePoint) > 4.0) {
                continue;
            }
            BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
                    RaycastUtil.INSTANCE,
                    eyePosition,
                    Rotation.COMPANION.resolveRotationSecondary(samplePoint, eyePosition),
                    4.5,
                    false, false, false, false,
                    null,
                    248,
                    null
            );
            if (hit.getType() == HitResult.Type.BLOCK
                    && Objects.equals(hit.getBlockPos(), supportPos)
                    && hit.getDirection() == direction) {
                return new DiggingState.PositionState(supportPos, direction, samplePoint);
            }
        }
        return null;
    }

    private static Vec3 offsetFacePoint(Vec3 faceCenter, Direction direction, double first, double second) {
        return switch (direction.getAxis()) {
            case X -> faceCenter.add(0.0, first, second);
            case Y -> faceCenter.add(first, 0.0, second);
            case Z -> faceCenter.add(first, second, 0.0);
            default -> throw new NoWhenBranchMatchedException();
        };
    }
}
