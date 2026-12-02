package zip.nebula.client.feature.glacialcave;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.glacialcave.FrozenTreasureMacroFeature.MacroState;
import zip.nebula.client.feature.glacialcave.FrozenTreasureScanner.FrozenTreasureTarget;
import zip.nebula.client.feature.glacialcave.FrozenTreasureScanner.OcclusionResult;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;

final class FrozenTreasureStateRunner {
    private static final long COOLDOWN_AFTER_MINE_MS = 1_500L;
    private static final long COOLDOWN_ON_SKIP_MS = 6_000L;
    private static final long COOLDOWN_ON_UNREACHABLE_MS = 8_000L;
    private static final long AIM_TIMEOUT_MS = 1_800L;
    private static final long PICKAXE_ABILITY_THROTTLE_MS = 2_500L;

    private record InReachSelection(FrozenTreasureTarget target, BlockPos blockToMine) {
    }

    private record PathSelection(FrozenTreasureTarget target, BlockPos standPos) {
    }

    private final FrozenTreasureMacroFeature owner;
    private final ConcurrentHashMap<BlockPos, Long> blockCooldowns = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<BlockPos, Long> standSpotCooldowns = new ConcurrentHashMap<>();

    private volatile List<FrozenTreasureTarget> cachedTargets = Collections.emptyList();
    private volatile long lastScanMs = 0L;
    private volatile MacroState state = MacroState.IDLE;
    private volatile FrozenTreasureTarget activeTarget = null;
    private volatile BlockPos activeBlockToMine = null;
    private volatile BlockPos activeStandPos = null;
    private volatile RotationHandle rotationHandle = null;
    private volatile long stateEnteredMs = 0L;
    private volatile int recoveryTicksRemaining = 0;
    private volatile int tickCounter = 0;
    private volatile boolean pathingArrived = false;
    private volatile boolean pathingFailed = false;
    private volatile long lastAbilityClickMs = 0L;

    FrozenTreasureStateRunner(FrozenTreasureMacroFeature owner) {
        this.owner = owner;
    }

    void onEnable() {
        this.blockCooldowns.clear();
        this.standSpotCooldowns.clear();
        this.clearActiveTargetAndControls();
        this.tickCounter = 0;
        this.transitionState(MacroState.SCANNING);
    }

    void onDisable() {
        this.clearActiveTargetAndControls();
        this.transitionState(MacroState.IDLE);
    }

    void onMountJerryCrack() {
        this.blockCooldowns.clear();
        this.standSpotCooldowns.clear();
        this.lastScanMs = 0L;
        if (this.state == MacroState.COOLDOWN_RECOVERY) {
            this.recoveryTicksRemaining = 0;
            this.transitionState(MacroState.SCANNING);
        }
    }

    void onWorldChange() {
        this.blockCooldowns.clear();
        this.standSpotCooldowns.clear();
        this.cachedTargets = Collections.emptyList();
        this.lastScanMs = 0L;
        this.clearActiveTargetAndControls();
        if (this.state != MacroState.IDLE) {
            this.transitionState(MacroState.SCANNING);
        }
    }

    MacroState getActiveState() {
        return this.state;
    }

    FrozenTreasureTarget getActiveTarget() {
        return this.activeTarget;
    }

    BlockPos getActiveBlockToMine() {
        return this.activeBlockToMine;
    }

    List<FrozenTreasureTarget> getCachedTargets() {
        return this.cachedTargets;
    }

    long getLastScanMs() {
        return this.lastScanMs;
    }

    String getHudStatusText() {
        FrozenTreasureTarget target = this.activeTarget;
        return switch (this.state) {
            case MINING -> target != null
                ? String.format(Locale.ROOT, "Mining %s (%.1fm)", target.itemHint(), target.getDistance())
                : "Mining Frozen Treasure";
            case AIMING -> target != null
                ? String.format(Locale.ROOT, "Aiming at %s (%.1fm)", target.itemHint(), target.getDistance())
                : "Aiming at treasure";
            case PATHFINDING -> target != null
                ? String.format(Locale.ROOT, "Walking to treasure (%.1fm)", target.getDistance())
                : "Pathfinding to treasure";
            case COOLDOWN_RECOVERY -> "Acquiring next treasure";
            case SCANNING -> this.cachedTargets.isEmpty() ? "Scanning Glacial Cave..." : "Selecting next treasure";
            default -> "Idle";
        };
    }

    void onClientTick() {
        if (this.state == MacroState.IDLE) {
            return;
        }
        Minecraft mc = MinecraftAccessor.getInstance();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (mc == null || player == null || level == null) {
            this.clearActiveTargetAndControls();
            return;
        }
        if (mc.gui.screen() != null) {
            this.releaseAttackKey(mc);
            return;
        }
        if (this.owner.isOnlyInGlacialCave() && !FrozenTreasureScanner.isInGlacialCave()) {
            this.clearActiveTargetAndControls();
            this.cachedTargets = Collections.emptyList();
            this.transitionState(MacroState.SCANNING);
            return;
        }

        this.tickCounter++;
        long now = System.currentTimeMillis();
        this.pruneExpiredCooldowns(now);
        this.refreshTargetScanIfNeeded(now);

        if (this.owner.isAutoSelectPickaxe() && this.state != MacroState.PATHFINDING) {
            this.ensurePickaxeEquipped(player);
        }

        switch (this.state) {
            case SCANNING -> this.tickScanning(level, player, now);
            case PATHFINDING -> this.tickPathfinding(level, player, now);
            case AIMING -> this.tickAiming(mc, level, player, now);
            case MINING -> this.tickMining(mc, level, player, now);
            case COOLDOWN_RECOVERY -> this.tickRecovery();
            default -> {
            }
        }
    }

    private void refreshTargetScanIfNeeded(long now) {
        if (this.state == MacroState.SCANNING || this.tickCounter % 4 == 0 || now - this.lastScanMs >= 250L) {
            this.cachedTargets = FrozenTreasureScanner.scan(this.owner.getSearchRadius());
            this.lastScanMs = now;
        }
    }

    private void tickScanning(ClientLevel level, LocalPlayer player, long now) {
        double mineReach = this.owner.getMineReach();
        boolean breakBlocking = this.owner.isBreakBlockingIce();
        InReachSelection inReach = this.selectInReachTarget(level, player, mineReach, breakBlocking, now);
        if (inReach != null) {
            this.activeTarget = inReach.target();
            this.activeBlockToMine = inReach.blockToMine();
            this.activeStandPos = null;
            this.startAimingAt(inReach.blockToMine());
            this.transitionState(MacroState.AIMING);
            return;
        }
        if (!this.owner.isPathfindToTreasures()) {
            return;
        }

        PathSelection pathChoice = this.selectBestPathTarget(level, player, mineReach, breakBlocking, now);
        if (pathChoice != null) {
            this.activeTarget = pathChoice.target();
            this.activeBlockToMine = pathChoice.target().blockPos();
            this.activeStandPos = pathChoice.standPos();
            this.pathingArrived = false;
            this.pathingFailed = false;
            this.startPathfindingTo(pathChoice.standPos(), pathChoice.target().blockPos());
            this.transitionState(MacroState.PATHFINDING);
        }
    }

    private InReachSelection selectInReachTarget(
        ClientLevel level,
        LocalPlayer player,
        double mineReach,
        boolean breakBlocking,
        long now
    ) {
        Vec3 eyePos = player.getEyePosition();
        FrozenTreasureTarget bestTarget = null;
        BlockPos bestBlock = null;
        double bestScore = Double.MAX_VALUE;

        for (FrozenTreasureTarget candidate : this.cachedTargets) {
            if (this.isOnCooldown(candidate.blockPos(), now) || !FrozenTreasureScanner.isTargetStillValid(level, candidate)) {
                continue;
            }
            BlockPos blockToMine = this.resolveMineableBlockInReach(level, player, eyePos, candidate, mineReach, breakBlocking);
            if (blockToMine == null) {
                continue;
            }
            double tunnelPenalty = blockToMine.equals(candidate.blockPos()) ? 0.0 : 4.0;
            double score = eyePos.distanceToSqr(Vec3.atCenterOf(blockToMine)) + tunnelPenalty;
            if (score < bestScore) {
                bestScore = score;
                bestTarget = candidate;
                bestBlock = blockToMine;
            }
        }
        return bestTarget != null ? new InReachSelection(bestTarget, bestBlock) : null;
    }

    private PathSelection selectBestPathTarget(
        ClientLevel level,
        LocalPlayer player,
        double mineReach,
        boolean breakBlocking,
        long now
    ) {
        Vec3 playerPos = player.position();
        FrozenTreasureTarget bestTarget = null;
        BlockPos bestStand = null;
        double bestScore = Double.MAX_VALUE;

        for (FrozenTreasureTarget candidate : this.cachedTargets) {
            if (this.isOnCooldown(candidate.blockPos(), now) || !FrozenTreasureScanner.isTargetStillValid(level, candidate)) {
                continue;
            }
            BlockPos standPos = FrozenTreasureScanner.findStandPosition(
                level,
                player,
                candidate.blockPos(),
                mineReach,
                breakBlocking
            );
            if (standPos == null || this.isStandSpotOnCooldown(standPos, now)) {
                this.putOnCooldown(candidate.blockPos(), COOLDOWN_ON_UNREACHABLE_MS, now);
                continue;
            }
            double dx = standPos.getX() + 0.5 - playerPos.x;
            double dz = standPos.getZ() + 0.5 - playerPos.z;
            double dy = Math.abs(standPos.getY() - playerPos.y);
            double buriedPenalty = candidate.exposed() ? 0.0 : 3.0;
            double score = Math.hypot(dx, dz) + dy * 2.5 + buriedPenalty;
            if (score < bestScore) {
                bestScore = score;
                bestTarget = candidate;
                bestStand = standPos;
            }
        }
        return bestTarget != null ? new PathSelection(bestTarget, bestStand) : null;
    }

    private void tickPathfinding(ClientLevel level, LocalPlayer player, long now) {
        FrozenTreasureTarget target = this.activeTarget;
        if (target == null || !FrozenTreasureScanner.isTargetStillValid(level, target)) {
            this.stopPathfinding();
            this.resetActiveSelection();
            this.transitionState(MacroState.SCANNING);
            return;
        }

        double mineReach = this.owner.getMineReach();
        boolean breakBlocking = this.owner.isBreakBlockingIce();
        Vec3 eyePos = player.getEyePosition();

        BlockPos mineableNow = this.resolveMineableBlockInReach(level, player, eyePos, target, mineReach - 0.1, breakBlocking);
        if (mineableNow != null) {
            this.stopPathfinding();
            this.activeBlockToMine = mineableNow;
            this.activeStandPos = null;
            this.startAimingAt(mineableNow);
            this.transitionState(MacroState.AIMING);
            return;
        }
        if (this.pathingArrived) {
            this.handlePathArrived(level, player, eyePos, target, mineReach, breakBlocking, now);
            return;
        }
        if (this.hasPathfindingStalledOrTimedOut(now)) {
            this.abortUnreachablePathTarget(target, now);
        }
    }

    private void handlePathArrived(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        FrozenTreasureTarget target,
        double mineReach,
        boolean breakBlocking,
        long now
    ) {
        this.stopPathfinding();
        BlockPos refreshedBlock = this.resolveMineableBlockInReach(level, player, eyePos, target, mineReach, breakBlocking);
        if (refreshedBlock != null) {
            this.activeBlockToMine = refreshedBlock;
            this.activeStandPos = null;
            this.startAimingAt(refreshedBlock);
            this.transitionState(MacroState.AIMING);
            return;
        }
        this.abortUnreachablePathTarget(target, now);
    }

    private boolean hasPathfindingStalledOrTimedOut(long now) {
        long elapsed = now - this.stateEnteredMs;
        if (this.pathingFailed || elapsed > this.owner.getWalkTimeoutMs()) {
            return true;
        }
        boolean engineIdle = !PathfindingEngine.INSTANCE.hasPathfindingEngine()
            && !PathfindingEngine.INSTANCE.shouldPathfindingEngineDirect()
            && !PathfindingEngine.INSTANCE.shouldPathfindingEngineFast();
        return elapsed > 1_250L && engineIdle;
    }

    private void abortUnreachablePathTarget(FrozenTreasureTarget target, long now) {
        this.stopPathfinding();
        this.putOnCooldown(target.blockPos(), COOLDOWN_ON_UNREACHABLE_MS, now);
        if (this.activeStandPos != null) {
            this.standSpotCooldowns.put(this.activeStandPos.immutable(), now + COOLDOWN_ON_UNREACHABLE_MS);
        }
        this.resetActiveSelection();
        this.transitionState(MacroState.SCANNING);
    }

    private void tickAiming(Minecraft mc, ClientLevel level, LocalPlayer player, long now) {
        FrozenTreasureTarget target = this.activeTarget;
        BlockPos mineBlock = this.activeBlockToMine;
        if (target == null
            || mineBlock == null
            || !FrozenTreasureScanner.isTargetStillValid(level, target)
            || !FrozenTreasureScanner.isTreasureIce(level.getBlockState(mineBlock))) {
            this.cancelRotation();
            this.resetActiveSelection();
            this.transitionState(MacroState.SCANNING);
            return;
        }

        double maxReach = this.owner.getMineReach() + 0.25;
        if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(mineBlock)) > maxReach * maxReach) {
            this.cancelRotation();
            this.transitionState(MacroState.SCANNING);
            return;
        }

        if (this.rotationHandle == null || !this.rotationHandle.isStateSecondary()) {
            this.startAimingAt(mineBlock);
        }

        boolean settled = this.rotationHandle != null && this.rotationHandle.isState();
        if (isCrosshairOnBlock(mc, mineBlock) || (settled && now - this.stateEnteredMs >= 120L)) {
            InputController.INSTANCE.pressKey(mc.options.keyAttack);
            this.transitionState(MacroState.MINING);
            return;
        }

        if (now - this.stateEnteredMs > AIM_TIMEOUT_MS) {
            this.cancelRotation();
            this.putOnCooldown(target.blockPos(), COOLDOWN_ON_SKIP_MS, now);
            this.resetActiveSelection();
            this.transitionState(MacroState.SCANNING);
        }
    }

    private void tickMining(Minecraft mc, ClientLevel level, LocalPlayer player, long now) {
        FrozenTreasureTarget target = this.activeTarget;
        BlockPos mineBlock = this.activeBlockToMine;
        if (target == null || mineBlock == null) {
            this.releaseAttackKey(mc);
            this.cancelRotation();
            this.transitionState(MacroState.SCANNING);
            return;
        }
        if (!FrozenTreasureScanner.isTargetStillValid(level, target)) {
            this.finishMinedOrTimedOutTarget(mc, target.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
            return;
        }
        if (!FrozenTreasureScanner.isTreasureIce(level.getBlockState(mineBlock))) {
            this.handleBrokenBlockingLayer(mc, level, player, target);
            return;
        }

        double maxReach = this.owner.getMineReach() + 0.3;
        if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(mineBlock)) > maxReach * maxReach) {
            this.releaseAttackKey(mc);
            this.cancelRotation();
            this.transitionState(MacroState.SCANNING);
            return;
        }
        if (now - this.stateEnteredMs > this.owner.getMineTimeoutMs()) {
            this.finishMinedOrTimedOutTarget(mc, target.blockPos(), COOLDOWN_ON_SKIP_MS, now);
            return;
        }

        InputController.INSTANCE.pressKey(mc.options.keyAttack);
        this.triggerPickaxeAbilityIfReady(now);
    }

    private void finishMinedOrTimedOutTarget(Minecraft mc, BlockPos targetPos, long cooldownMs, long now) {
        this.releaseAttackKey(mc);
        this.cancelRotation();
        this.putOnCooldown(targetPos, cooldownMs, now);
        this.resetActiveSelection();
        this.recoveryTicksRemaining = 2;
        this.transitionState(MacroState.COOLDOWN_RECOVERY);
    }

    private void handleBrokenBlockingLayer(
        Minecraft mc,
        ClientLevel level,
        LocalPlayer player,
        FrozenTreasureTarget target
    ) {
        this.releaseAttackKey(mc);
        this.cancelRotation();
        BlockPos nextBlock = this.resolveMineableBlockInReach(
            level,
            player,
            player.getEyePosition(),
            target,
            this.owner.getMineReach(),
            this.owner.isBreakBlockingIce()
        );
        if (nextBlock != null) {
            this.activeBlockToMine = nextBlock;
            this.startAimingAt(nextBlock);
            this.transitionState(MacroState.AIMING);
            return;
        }
        this.resetActiveSelection();
        this.transitionState(MacroState.SCANNING);
    }

    private void triggerPickaxeAbilityIfReady(long now) {
        if (!this.owner.isUsePickaxeAbility()) {
            return;
        }
        if (now - this.lastAbilityClickMs < PICKAXE_ABILITY_THROTTLE_MS) {
            return;
        }
        if (!PickaxeAbilityManager.INSTANCE.isStateSecondary()) {
            this.lastAbilityClickMs = now;
            InputController.INSTANCE.rightClick();
        }
    }

    private void tickRecovery() {
        if (this.recoveryTicksRemaining > 0) {
            this.recoveryTicksRemaining--;
            return;
        }
        this.transitionState(MacroState.SCANNING);
    }

    private BlockPos resolveMineableBlockInReach(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        FrozenTreasureTarget target,
        double mineReach,
        boolean breakBlockingIce
    ) {
        double reachSq = mineReach * mineReach;
        if (eyePos.distanceToSqr(Vec3.atCenterOf(target.blockPos())) > reachSq) {
            return null;
        }
        OcclusionResult occ = FrozenTreasureScanner.inspectOcclusion(level, player, eyePos, target.blockPos());
        if (occ.exposed()) {
            return target.blockPos();
        }
        if (!breakBlockingIce || occ.firstBlockingIce() == null || occ.blockingLayers() > 2) {
            return null;
        }
        BlockPos blocking = occ.firstBlockingIce();
        if (!FrozenTreasureScanner.isTreasureIce(level.getBlockState(blocking))) {
            return null;
        }
        return eyePos.distanceToSqr(Vec3.atCenterOf(blocking)) <= reachSq ? blocking : null;
    }

    private void startPathfindingTo(BlockPos standPos, BlockPos treasurePos) {
        this.stopPathfinding();
        try {
            Vec3 targetCenter = WorldUtils.centerOf(treasurePos);
            Runnable onArrive = () -> this.pathingArrived = true;
            Function1 onFail = reason -> {
                this.pathingFailed = true;
                return Unit.INSTANCE;
            };
            PathfindingEngine.Settings baseSettings = new PathfindingEngine.Settings(onArrive, onFail, 1.0, targetCenter);
            PathfindingEngine.Settings settings = PathfindingEngine.Settings.copyWithDefaults(
                baseSettings,
                null,
                null,
                null,
                0.0,
                null,
                null,
                0.0,
                false,
                0L,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                65535,
                null
            );
            PathfindingEngine.INSTANCE.handlePathOptions(
                SpatialTargetFactory.fromBlockPos(standPos),
                this.owner.getTravelConfig(),
                settings
            );
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to start Frozen Treasure pathfinding", ex);
            this.pathingFailed = true;
        }
    }

    private void stopPathfinding() {
        try {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to stop Frozen Treasure pathfinding", ex);
        }
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
    }

    private void startAimingAt(BlockPos pos) {
        this.cancelRotation();
        double reach = this.owner.getMineReach();
        double speedMod = Math.clamp(this.owner.getRotationSpeedMultiplier(), 0.3, 2.5);
        this.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos, null, reach, null, false, false, 58, null),
            new AimSettings(speedMod, true, true, null, null, null, 56, null),
            false,
            4,
            null
        );
    }

    private void cancelRotation() {
        RotationHandle handle = this.rotationHandle;
        this.rotationHandle = null;
        if (handle == null) {
            return;
        }
        try {
            handle.processTarget();
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to cancel Frozen Treasure rotation", ex);
        }
    }

    void clearActiveTargetAndControls() {
        Minecraft mc = MinecraftAccessor.getInstance();
        if (mc != null) {
            this.releaseAttackKey(mc);
        }
        InputController.INSTANCE.releaseAllInputs();
        this.stopPathfinding();
        this.cancelRotation();
        this.resetActiveSelection();
        this.pathingArrived = false;
        this.pathingFailed = false;
    }

    private void resetActiveSelection() {
        this.activeTarget = null;
        this.activeBlockToMine = null;
        this.activeStandPos = null;
    }

    private void releaseAttackKey(Minecraft mc) {
        if (mc != null && mc.options != null) {
            InputController.INSTANCE.releaseKey(mc.options.keyAttack);
        }
    }

    private void transitionState(MacroState nextState) {
        this.state = nextState;
        this.stateEnteredMs = System.currentTimeMillis();
    }

    private boolean isOnCooldown(BlockPos pos, long now) {
        Long expiresAt = this.blockCooldowns.get(pos);
        return expiresAt != null && expiresAt > now;
    }

    private void putOnCooldown(BlockPos pos, long durationMs, long now) {
        if (pos != null) {
            this.blockCooldowns.put(pos.immutable(), now + durationMs);
        }
    }

    private boolean isStandSpotOnCooldown(BlockPos pos, long now) {
        Long expiresAt = this.standSpotCooldowns.get(pos);
        return expiresAt != null && expiresAt > now;
    }

    private void pruneExpiredCooldowns(long now) {
        if (!this.blockCooldowns.isEmpty()) {
            this.blockCooldowns.entrySet().removeIf(entry -> entry.getValue() <= now);
        }
        if (!this.standSpotCooldowns.isEmpty()) {
            this.standSpotCooldowns.entrySet().removeIf(entry -> entry.getValue() <= now);
        }
    }

    private static boolean isCrosshairOnBlock(Minecraft mc, BlockPos targetPos) {
        HitResult hit = mc.hitResult;
        return hit instanceof BlockHitResult bhr && targetPos.equals(bhr.getBlockPos());
    }

    private void ensurePickaxeEquipped(LocalPlayer player) {
        int bestSlot = FrozenTreasureMacroFeature.findBestPickaxeSlot(player);
        if (bestSlot >= 0 && player.getInventory().getSelectedSlot() != bestSlot) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, bestSlot, false, null, 6, null);
        }
    }
}
