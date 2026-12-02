package zip.nebula.client.feature.rift.farming;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature.BerberisField;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature.MacroState;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class BerberisEventHandlers {
    private BerberisEventHandlers() {
    }

    public static void onBlockChanged(BlockUpdateEvent.Changed changed) {
        BlockPos pos = changed.getPos();
        if (!BerberisFieldScanner.isPositionInsideField(WiltedBerberisMacroFeature.berberisField, pos)) {
            return;
        }
        Block oldBlock = changed.getOldState().getBlock();
        Block newBlock = changed.getNewState().getBlock();
        if (WiltedBerberisMacroFeature.active
            && !Objects.equals(oldBlock, Blocks.DEAD_BUSH)
            && Objects.equals(newBlock, Blocks.DEAD_BUSH)
            && !WiltedBerberisMacroFeature.ACTIVE_ITEMS.contains(pos)) {
            WiltedBerberisMacroFeature.ACTIVE_ITEMS.add(pos.immutable());
            return;
        }
        if (Objects.equals(pos, WiltedBerberisMacroFeature.activeTargetPos)
            && Objects.equals(oldBlock, Blocks.DEAD_BUSH)
            && !Objects.equals(newBlock, Blocks.DEAD_BUSH)) {
            WiltedBerberisMacroFeature.primaryTargetPos = WiltedBerberisMacroFeature.activeTargetPos;
        }
    }

    public static void onEntityTracked(EntityTrackEvent event) {
        if (!WiltedBerberisMacroFeature.TRACKED_SET.contains(WiltedBerberisMacroFeature.macroState)) {
            return;
        }
        if (!(event.getEntity() instanceof ItemEntity itemEntity)) {
            return;
        }
        BlockPos matchedPos = null;
        for (BlockPos recentBroken : WiltedBerberisMacroFeature.lookupCache.asMap().keySet()) {
            if (WorldUtils.distanceFromCorner(recentBroken, itemEntity.position()) < 2.0) {
                matchedPos = recentBroken;
                break;
            }
        }
        if (matchedPos == null) {
            return;
        }
        WiltedBerberisMacroFeature.lookupCache.invalidate(matchedPos);
        if (!BerberisFieldScanner.containsEntityById(WiltedBerberisMacroFeature.CURRENT_ITEMS, itemEntity)) {
            WiltedBerberisMacroFeature.CURRENT_ITEMS.add(itemEntity);
        }
    }

    public static void onParticlePacket(WiltedBerberisMacroFeature macro, ClientboundLevelParticlesPacket packet) {
        boolean turboBreaking = BerberisStateRunner.isTurboReplayActive()
            && WiltedBerberisMacroFeature.activeTargetPos != null
            && (WiltedBerberisMacroFeature.macroState == MacroState.GoToTarget
                || WiltedBerberisMacroFeature.macroState == MacroState.BreakTarget);
        MacroState state = WiltedBerberisMacroFeature.macroState;
        boolean listeningState = turboBreaking
            || state == MacroState.FindTarget
            || state == MacroState.MoveToParticle
            || (state == MacroState.CollectDrops && WiltedBerberisMacroFeature.primaryActive && WiltedBerberisMacroFeature.active);
        if (!listeningState || !Objects.equals(packet.getParticle().getType(), ParticleTypes.FIREWORK)) {
            return;
        }
        Vec3 particleVec = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        BlockPos particlePos = BlockPos.containing(particleVec);
        if (!BerberisFieldScanner.isPositionInsideField(WiltedBerberisMacroFeature.berberisField, particlePos)
            || WiltedBerberisMacroFeature.activeLookupCache.getIfPresent(particlePos) != null) {
            return;
        }
        handleFieldFireworkParticle(macro, particleVec, particlePos, turboBreaking);
    }

    private static void handleFieldFireworkParticle(
        WiltedBerberisMacroFeature macro,
        Vec3 particleVec,
        BlockPos particlePos,
        boolean turboBreaking
    ) {
        boolean isDeadBush = Objects.equals(WorldUtils.getBlockStateOrCached(particlePos).getBlock(), Blocks.DEAD_BUSH);
        if (turboBreaking) {
            if (isDeadBush && !Objects.equals(particlePos, WiltedBerberisMacroFeature.activeTargetPos)) {
                fallbackFromBrokenTurboPattern(macro, particlePos);
            }
            return;
        }
        if (isDeadBush) {
            macro.stopIdleFieldHoldInternal();
            if (WiltedBerberisMacroFeature.active && !WiltedBerberisMacroFeature.ACTIVE_ITEMS.contains(particlePos)) {
                WiltedBerberisMacroFeature.ACTIVE_ITEMS.add(particlePos);
            }
            if (WiltedBerberisMacroFeature.primaryActive && !WiltedBerberisMacroFeature.ACTIVE_ITEMS.isEmpty()) {
                int idx = WiltedBerberisMacroFeature.ACTIVE_ITEMS.indexOf(particlePos);
                if (idx != -1) {
                    WiltedBerberisMacroFeature.counter = idx;
                }
            }
            if (WiltedBerberisMacroFeature.macroState != MacroState.CollectDrops) {
                WiltedBerberisMacroFeature.activeTargetPos = particlePos;
                WiltedBerberisMacroFeature.targetPosition = null;
                WiltedBerberisMacroFeature.activeTargetPosition = null;
            }
            return;
        }
        if (WiltedBerberisMacroFeature.macroState != MacroState.CollectDrops) {
            updatePredictedParticleTrajectory(particleVec);
        }
    }

    private static void updatePredictedParticleTrajectory(Vec3 particleVec) {
        Vec3 prevVec = WiltedBerberisMacroFeature.targetPosition;
        if (prevVec != null && particleVec.distanceTo(prevVec) > 3.0) {
            return;
        }
        Instant now = System.INSTANCE.now();
        Instant prevTime = WiltedBerberisMacroFeature.lastTriggeredAt;
        WiltedBerberisMacroFeature.targetPosition = particleVec;
        if (prevVec != null && prevTime != null) {
            double dtSeconds = RangesKt.coerceAtLeast(
                KotlinStdlib.durationToDouble(KotlinStdlib.instantMinus(now, prevTime), DurationUnit.SECONDS),
                0.05
            );
            Vec3 velocity = particleVec.subtract(prevVec).scale(1.0 / dtSeconds);
            WiltedBerberisMacroFeature.activeTargetPosition = new Vec3(
                particleVec.x + velocity.x * 0.15,
                particleVec.y,
                particleVec.z + velocity.z * 0.15
            );
        } else {
            WiltedBerberisMacroFeature.activeTargetPosition = particleVec;
        }
        WiltedBerberisMacroFeature.lastTriggeredAt = now;
        WiltedBerberisMacroFeature.activeTimeoutTimer.reset();
    }

    private static void fallbackFromBrokenTurboPattern(WiltedBerberisMacroFeature macro, BlockPos pos) {
        NebulaChatLogger.processTextPrimary(
            macro.getMacroName(),
            "Turbo pattern recognition broke, falling back to normal mode."
        );
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        WiltedBerberisMacroFeature.ACTIVE_ITEMS.clear();
        WiltedBerberisMacroFeature.counter = 0;
        WiltedBerberisMacroFeature.active = false;
        WiltedBerberisMacroFeature.currentActive = false;
        WiltedBerberisMacroFeature.activeTargetPos = pos.immutable();
        WiltedBerberisMacroFeature.currentTargetPos = null;
        WiltedBerberisMacroFeature.targetPosition = null;
        WiltedBerberisMacroFeature.activeTargetPosition = null;
        WiltedBerberisMacroFeature.pairValue = null;
        WiltedBerberisMacroFeature.lastTriggeredAt = null;
        WiltedBerberisMacroFeature.primaryTargetPos = null;
        macro.finishBreakRotationInternal();
        macro.transitionToStateInternal(MacroState.GoToTarget);
    }

    public static void onTakeItemPacket(ClientboundTakeItemEntityPacket packet) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || packet.getPlayerId() != player.getId()) {
            return;
        }
        if (WiltedBerberisMacroFeature.CURRENT_ITEMS.removeIf(item -> item.getId() == packet.getItemId())) {
            WiltedBerberisMacroFeature.collectedStat.applyDistance(packet.getAmount());
        }
    }

    @SuppressWarnings("unchecked")
    public static boolean handleOccupiedFieldPolicy(WiltedBerberisMacroFeature macro, BerberisField field) {
        int policy = macro.getOccupiedFieldActionInternal();
        if (policy == 0 || !BerberisFieldScanner.isFieldOccupiedByOtherPlayer((Set<BlockPos>) field.getBlocks())) {
            resetOccupiedFieldTimer();
            return false;
        }
        if (!WiltedBerberisMacroFeature.cachedActive) {
            WiltedBerberisMacroFeature.cachedActive = true;
            WiltedBerberisMacroFeature.primaryTimeoutTimer.reset();
            return false;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(WiltedBerberisMacroFeature.primaryTimeoutTimer, false, 1, null)) {
            return false;
        }
        NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Berberis field stayed occupied for 3 seconds.");
        if (policy == 1) {
            enterSwapLobbyState(macro);
            return true;
        }
        if (policy == 2) {
            switchToNextUnoccupiedFieldOrSwap(macro, field);
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static void switchToNextUnoccupiedFieldOrSwap(WiltedBerberisMacroFeature macro, BerberisField occupied) {
        List<BerberisField> alternatives = new ArrayList<>();
        for (BerberisField candidate : BerberisFieldScanner.discoverFields()) {
            if (!Objects.equals(candidate.getSeed(), occupied.getSeed())
                && !BerberisFieldScanner.isFieldOccupiedByOtherPlayer((Set<BlockPos>) candidate.getBlocks())) {
                alternatives.add(candidate);
            }
        }
        BerberisField nextField = BerberisFieldScanner.selectFieldByPriority(
            alternatives,
            macro.getFieldSelectionInternal(),
            WiltedBerberisMacroFeature.targetPos
        );
        if (nextField == null) {
            NebulaChatLogger.processTextPrimary(
                macro.getMacroName(),
                "No other unoccupied Berberis field is available, swapping lobby instead."
            );
            enterSwapLobbyState(macro);
            return;
        }
        BlockPos seed = nextField.getSeed();
        NebulaChatLogger.processTextPrimary(
            macro.getMacroName(),
            "Switching to the next best Berberis field at " + seed.getX() + ", " + seed.getY() + ", " + seed.getZ() + "."
        );
        BerberisStateRunner.activateSelectedField(macro, nextField);
    }

    public static void enterSwapLobbyState(WiltedBerberisMacroFeature macro) {
        macro.clearRuntimeState();
        NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Swapping lobby to find an unoccupied Berberis field.");
        WiltedBerberisMacroFeature.secondaryTimeoutTimer.setBaseDuration(
            DurationKt.toDuration(Random.Default.nextLong(1000L, 2000L), DurationUnit.MILLISECONDS)
        );
        WiltedBerberisMacroFeature.secondaryTimeoutTimer.reset();
        macro.transitionToStateInternal(MacroState.SwapLobby);
    }

    public static void resetOccupiedFieldTimer() {
        WiltedBerberisMacroFeature.cachedActive = false;
        WiltedBerberisMacroFeature.primaryTimeoutTimer.reset();
    }
}
