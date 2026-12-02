package zip.nebula.client.feature.combat.diana;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.time.Instant;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.combat.DianaAirborneAotvHelper;
import zip.nebula.client.feature.combat.DianaBurrowParticleTracker;
import zip.nebula.client.feature.combat.DianaMacroCallbacks;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.MinosHunterCaptureHandler;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class DianaLifecycleHelper {
    private DianaLifecycleHelper() {
    }

    public static boolean checkEnablePreconditions(DianaMacroFeature macro) {
        if (!macro.shouldDianaMacro()) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "You don't have Ancestral Spade in the hotbar!");
            return false;
        }
        if (macro.getBlackHoleOnMinos() && !MinosHunterCaptureHandler.INSTANCE.isHunterCapture()) {
            return false;
        }
        float avgTps = ServerTickTracker.INSTANCE.getAverageTps();
        if (avgTps < 18.0F) {
            NebulaChatLogger.processText(
                "This server has low TPS (" + NebulaRuntime.formatText(avgTps) + ") and may cause issues with detecting burrow particles"
            );
        }
        return true;
    }

    public static boolean checkWardrobeBusy(DianaMacroFeature macro) {
        int[] slots = new int[] { macro.getAttackWardrobeSlot().intValue(), macro.getRestoreWardrobeSlot().intValue() };
        int[] swaps = macro.getLoadoutSwaps();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] > 0 && !ArraysKt.contains(swaps, i)) {
                return false;
            }
        }
        return true;
    }

    public static void clearRuntimeState(DianaMacroFeature macro) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        macro.updateDianaMacroStep();
        macro.updateDianaMacroPrimary();
        RotationController.INSTANCE.stopTask();
        FireVeilController.INSTANCE.stopTask();
        DianaMacroCallbacks.CretanBullWaitHandler.INSTANCE.updateBullWait();
        DianaAirborneAotvHelper.INSTANCE.updateAirborneAotv();
        HotbarSlotStack.INSTANCE.resetState();
    }

    public static void resetWorldState() {
        DianaMacroFeature.activeTargetPos = null;
        DianaMacroFeature.targetPos = null;
        DianaBurrowParticleTracker.INSTANCE.resetBurrowParticle();
        MinosHunterCaptureHandler.INSTANCE.resetHunterCapture();
        DianaMacroFeature.lookupCache.invalidateAll();
        DianaMacroFeature.activeLookupCache.invalidateAll();
        DianaMacroFeature.currentLookupCache.invalidateAll();
        DianaMacroFeature.primaryLookupCache.invalidateAll();
    }

    public static void dispatchIncomingPacket(Packet<?> packet) {
        if (!MacroLifecycleManager.INSTANCE.hasState()) {
            return;
        }
        if (packet instanceof ClientboundLevelParticlesPacket) {
            NebulaRuntime.processCompletionCallbackSecondary(() -> DianaMacroCallbacks.handlePacket(packet));
        } else if (packet instanceof ClientboundHurtAnimationPacket hurtPacket) {
            int entityId = hurtPacket.id();
            NebulaRuntime.processCompletionCallbackSecondary(() -> DianaMacroCallbacks.handleDianaMacroNow(entityId));
        }
    }

    public static void removeCurrentDugMob(DianaMacroFeature macro) {
        LivingEntity current = DianaMacroFeature.livingEntity;
        if (current == null) {
            return;
        }
        NebulaChatLogger.logText(macro.getMacroName(), "Removed " + current + " from dug mobs list");
        FireVeilController.INSTANCE.stopIfRunning();
        DianaMacroFeature.livingEntity = null;
        DianaMacroCallbacks.CretanBullWaitHandler.INSTANCE.updateBullWait();
        Function1 predicateFn = candidate -> DianaMacroCallbacks.isLivingEntity(current, (LivingEntity) candidate);
        DianaMacroFeature.entries.removeIf((Predicate<Object>) arg -> DianaMacroCallbacks.dispatchHandlerCallbackNow(predicateFn, arg));
    }

    public static void markCurrentBurrowFinished() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        BlockPos dugPos = DianaMacroFeature.activeTargetPos != null ? DianaMacroFeature.activeTargetPos : DianaMacroFeature.targetPos;
        if (dugPos == null) {
            return;
        }
        DianaMacroFeature.activeLookupCache.put(dugPos, Unit.INSTANCE);
        DianaMacroFeature.lookupCache.invalidate(dugPos);
        DianaMacroFeature.activeTargetPos = null;
        DianaMacroFeature.targetPos = null;
        DianaMacroFeature.currentTargetPos = null;
        DianaMacroFeature.primaryTargetPos = null;
        DianaMacroFeature.currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    }

    public static void restoreSetupIfNeeded(DianaMacroFeature macro) {
        InputController.INSTANCE.releaseAllInputs();
        if (!DianaMacroFeature.currentActive) {
            return;
        }
        int restoreSlot = macro.getRestoreWardrobeSlot().intValue();
        if (restoreSlot == 0) {
            DianaMacroFeature.currentActive = false;
        } else {
            macro.handleActionCallback(
                restoreSlot,
                1,
                (Function0) DianaMacroCallbacks::updateDianaMacroCore,
                (Function0) DianaMacroCallbacks::updateDianaMacroSecondary
            );
        }
    }

    public static boolean isActionUnlocked() {
        return !WardrobeSwapperTask.INSTANCE.isRunning()
            && !LoadoutSwapperTask.INSTANCE.isRunning()
            && !ActionLockRegistry.INSTANCE.isAnyLockActive()
            && !HotbarSwapManager.INSTANCE.isState()
            && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()
            && HotbarSlotStack.INSTANCE.getTaskQueue().isEmpty();
    }

    public static boolean isValidDianaEntity(LivingEntity entity) {
        return entity.getId() != MinecraftAccessor.getPlayer().getId()
            && entity.isAlive()
            && MobHeadTextureUtil.matchesEntityAlt(entity)
            && !entity.isInvisible()
            && Math.max(entity.getHealth(), entity.getMaxHealth()) >= 1000.0F
            && CollectionsKt.contains(DianaMacroFeature.TRACKED_SET, entity.getType())
            && (!(entity instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player) entity));
    }

    public static boolean isRecentlyDugBurrow(BlockPos pos) {
        Collection<?> keys = DianaMacroFeature.activeLookupCache.asMap().keySet();
        if (keys.isEmpty()) {
            return false;
        }
        for (Object item : keys) {
            if (((BlockPos) item).distSqr(pos) <= 9.0) {
                return true;
            }
        }
        return false;
    }

    public static boolean canEngageNearOrigin(DianaMacroFeature macro, Vec3 origin, LivingEntity entity) {
        boolean validPlayer = !(entity instanceof RemotePlayer)
            || DianaMacroFeature.entries.contains(entity)
            || entity.tickCount <= 100
            || entity.walkAnimation.position() > 0.0F
            || entity.hurtTime > 0;
        return WorldUtils.horizontalDistance(entity.position(), origin) < 10.0
            && macro.canLivingEntity(entity)
            && HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, entity, null, 1, null)
            && !MinosHunterCaptureHandler.INSTANCE.matchesLivingEntity(entity)
            && validPlayer;
    }

    public static void transitionState(DianaMacroFeature macro, DianaMacroFeature.MacroState nextState) {
        NebulaChatLogger.logText(macro.getMacroName(), DianaMacroFeature.macroState + " -> " + nextState);
        HotbarSlotStack.INSTANCE.resetState();
        if (nextState == DianaMacroFeature.MacroState.START_PREDICTION) {
            DianaMacroFeature.lastTimestamp = 0L;
        } else if (nextState == DianaMacroFeature.MacroState.DIG_BURROW && DianaMacroFeature.lastTimestamp == 0L) {
            DianaMacroFeature.lastTimestamp = System.currentTimeMillis();
        }
        DianaMacroFeature.macroState = nextState;
    }

    public static void handleParticlePacketOnMainThread(Packet<?> packet) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), DianaMacroFeature.INSTANCE)
            && !DianaMacroFeature.INSTANCE.isPaused()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
            DianaMacroFeature.INSTANCE.handleClientboundLevelParticlesPacket((ClientboundLevelParticlesPacket) packet);
        }
    }

    public static void handleHurtPacketOnMainThread(int entityId) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), DianaMacroFeature.INSTANCE)
            && !DianaMacroFeature.INSTANCE.isPaused()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
            DianaMobSpawnController.handlePlayerHurtPacket(entityId);
        }
    }
}
