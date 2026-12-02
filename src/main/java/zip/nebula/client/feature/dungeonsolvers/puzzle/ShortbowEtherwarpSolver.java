package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public abstract class ShortbowEtherwarpSolver {
    public static final Companion COMPANION = new Companion(null);
    public static final int STABILITY = 8;
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int MAX_SHOT_ATTEMPTS = 3;
    private static final float ROTATION_DRIFT_THRESHOLD = 0.25F;

    public final LinkedHashMap<Object, CooldownTimer> pendingShots;
    public BlockPos pendingWarpBlock;
    public final HashMap<Object, Integer> shotAttempts;
    public final CooldownTimer shotCooldown;
    public final CooldownTimer warpTimeout;
    public CachedPlan cachedPlan;
    public Integer savedHotbarSlot;
    public boolean controlsActive;
    public Object rotationTargetKey;
    public Rotation rotationAngles;
    public boolean rotationInFlight;
    public boolean rotationCompleted;
    public int rotationEpoch;

    public ShortbowEtherwarpSolver() {
        this.pendingShots = new LinkedHashMap<>();
        this.shotAttempts = new HashMap<>();
        this.shotCooldown = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
        this.warpTimeout = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    }

    private void executeEtherwarp(SolverAction.EtherwarpAction etherwarpAction) {
        if (!this.ensureHotbarItemSelected(stack -> isEtherwarpItemPredicate((ItemStack) stack))) {
            return;
        }
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null
        );
        if (!MovementController.INSTANCE.isMovementLocked() || !MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            return;
        }
        if (this.isAutoModeEnabled()
            && !this.ensureAimedAt(new WarpKey(etherwarpAction.getTargetBlock()), etherwarpAction.getAimRotation())) {
            return;
        }
        Rotation rotation = this.isAutoModeEnabled() ? Rotation.COMPANION.getRotationSecondary() : etherwarpAction.getAimRotation();
        Vec3 eyePos = MinecraftAccessor.getPlayer()
            .position()
            .add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), null, 1, null), 0.0);
        if (!RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, rotation, etherwarpAction.getTargetBlock(), eyePos, 0.0F, 8, null)) {
            this.cachedPlan = null;
            this.cancelRotation();
            return;
        }
        this.pendingWarpBlock = etherwarpAction.getTargetBlock();
        this.warpTimeout.reset();
        this.triggerUseItem(rotation);
    }

    public final void saveOriginalHotbarSlot() {
        if (this.savedHotbarSlot == null) {
            this.savedHotbarSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        }
        this.controlsActive = true;
        BlockPos warpTarget = this.pendingWarpBlock;
        if (warpTarget != null) {
            this.preAimNextAction(this.resolveAction(WorldUtils.offsetFromCorner(warpTarget, 0.5, 1.0, 0.5), SetsKt.emptySet()));
            return;
        }
        if (this.pendingShots.isEmpty()) {
            this.dispatchIdleAction();
            return;
        }
        Set<Object> inFlightKeys = CollectionsKt.toSet(this.pendingShots.keySet());
        SolverAction nextAction = this.resolveAction(MinecraftAccessor.getPlayer().position(), inFlightKeys);
        if (nextAction instanceof SolverAction.ShootAction shootAction && this.shouldWaitBeforeShot(inFlightKeys, shootAction)) {
            this.executeShoot(shootAction);
        } else {
            this.preAimNextAction(nextAction);
        }
    }

    private void dispatchIdleAction() {
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        SolverAction solverAction = this.resolveAction(MinecraftAccessor.getPlayer().position(), SetsKt.emptySet());
        switch (solverAction) {
            case null -> this.cancelRotation();
            case SolverAction.ShootAction shootAction -> this.executeShoot(shootAction);
            case SolverAction.EtherwarpAction etherwarpAction -> this.executeEtherwarp(etherwarpAction);
            case SolverAction.AbortAction abortAction -> this.logDebugMessage(abortAction.getReason());
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    public abstract void logDebugMessage(String message);

    private void triggerUseItem(Rotation rotation) {
        if (this.isAutoModeEnabled()) {
            InputController.INSTANCE.rightClick();
        } else {
            COMPANION.sendUseItemPacket(rotation);
        }
    }

    public static final Integer invokeMergeCounter(Function2 block, Object left, Object right) {
        return (Integer) block.invoke(left, right);
    }

    public abstract boolean isTargetValid(Object targetKey);

    public static final boolean isShortbowPredicate(ItemStack stack) {
        return COMPANION.isShortbow(stack);
    }

    private void executeShoot(SolverAction.ShootAction shootAction) {
        if (!this.ensureHotbarItemSelected(stack -> isShortbowPredicate((ItemStack) stack))) {
            return;
        }
        if (!MinecraftAccessor.getPlayer().onGround()
            || MovementController.INSTANCE.isMovementLocked()
            || MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            return;
        }
        this.shotCooldown.setBaseDuration(DurationKt.toDuration(this.getSwapDelayMs(), DurationUnit.MILLISECONDS));
        if (!CooldownTimer.hasElapsedWithDefaults(this.shotCooldown, false, 1, null)) {
            return;
        }
        if (this.isAutoModeEnabled() && !this.ensureAimedAt(shootAction.getTargetKey(), shootAction.getAimRotation())) {
            return;
        }
        Rotation rotation = this.isAutoModeEnabled() ? Rotation.COMPANION.getRotationSecondary() : shootAction.getAimRotation();
        if (!(Boolean) shootAction.getLineOfSightCheck().invoke(MinecraftAccessor.getPlayer().getEyePosition(), rotation)) {
            this.cachedPlan = null;
            this.cancelRotation();
            return;
        }
        double travelTimeoutMs = shootAction.getDistance() / 2.5 * 50.0 + (double) this.getShootDelayMs();
        CooldownTimer hitTimeout = new CooldownTimer(DurationKt.toDuration(travelTimeoutMs, DurationUnit.MILLISECONDS));
        this.pendingShots.put(shootAction.getTargetKey(), hitTimeout);
        this.shotAttempts.merge(shootAction.getTargetKey(), 1, Integer::sum);
        this.cachedPlan = null;
        this.shotCooldown.reset();
        this.triggerUseItem(rotation);
    }

    public abstract boolean isAutoModeEnabled();

    public final void clearExpiredTarget() {
        if (this.pendingWarpBlock != null && CooldownTimer.hasElapsedWithDefaults(this.warpTimeout, false, 1, null)) {
            this.logDebugMessage("No etherwarp confirmation within two seconds");
            return;
        }
        for (Entry<Object, CooldownTimer> entry : CollectionsKt.toList(this.pendingShots.entrySet())) {
            Object key = entry.getKey();
            CooldownTimer timer = entry.getValue();
            if (this.isTargetValid(key)) {
                this.markTargetCompleted(key);
                continue;
            }
            if (!CooldownTimer.hasElapsedWithDefaults(timer, false, 1, null)) {
                continue;
            }
            Integer attempts = this.shotAttempts.get(key);
            if ((attempts != null ? attempts : 0) >= MAX_SHOT_ATTEMPTS) {
                this.logDebugMessage("No hit confirmation after 3 shots");
                return;
            }
            this.pendingShots.remove(key);
            this.cachedPlan = null;
        }
    }

    public final void markTargetCompleted(Object targetKey) {
        if (this.pendingShots.remove(targetKey) != null) {
            this.shotAttempts.remove(targetKey);
            this.cachedPlan = null;
            this.onTargetShot(targetKey);
        }
    }

    private void preAimNextAction(SolverAction solverAction) {
        if (!this.isAutoModeEnabled()) {
            return;
        }
        switch (solverAction) {
            case SolverAction.ShootAction shootAction ->
                this.ensureAimedAt(shootAction.getTargetKey(), shootAction.getAimRotation());
            case SolverAction.EtherwarpAction etherwarpAction ->
                this.ensureAimedAt(new WarpKey(etherwarpAction.getTargetBlock()), etherwarpAction.getAimRotation());
            case null, default -> {
            }
        }
    }

    public static void releaseControlsDefault(ShortbowEtherwarpSolver solver, boolean restoreSlot, int mask, Object marker) {
        if (marker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: releaseControls");
        }
        if ((mask & 1) != 0) {
            restoreSlot = true;
        }
        solver.resetSolver(restoreSlot);
    }

    public static final void onRotationComplete(int epoch, ShortbowEtherwarpSolver solver) {
        if (epoch == solver.rotationEpoch) {
            solver.rotationCompleted = true;
            solver.rotationInFlight = false;
        }
    }

    public abstract double getAimSpeed();

    public abstract SolverAction selectNextTarget(Vec3 playerPos, Set excludedTargets);

    private void cancelRotation() {
        if (this.rotationInFlight) {
            RotationController.INSTANCE.stopTask();
        }
        this.rotationInFlight = false;
        this.rotationTargetKey = null;
        this.rotationAngles = null;
        this.rotationCompleted = false;
        this.rotationEpoch++;
    }

    public final BowStats getHeldBowType() {
        ItemStack mainHandItem = MinecraftAccessor.getPlayer().getMainHandItem();
        ItemStack bowStack = COMPANION.isShortbow(mainHandItem) ? mainHandItem : this.findHotbarShortbow();
        if (bowStack == null) {
            return null;
        }
        return BowStats.COMPANION.resolveBowStatsForLabel(SkyBlockItemUtils.resolveText(bowStack));
    }

    private ItemStack findHotbarShortbow() {
        for (int slot = 0; slot < HOTBAR_SLOT_COUNT; slot++) {
            ItemStack stack = MinecraftAccessor.getPlayer().getInventory().getItem(slot);
            if (COMPANION.isShortbow(stack)) {
                return stack;
            }
        }
        return null;
    }

    public abstract Object getCurrentTargetKey();

    public abstract int getShootDelayMs();

    public static final boolean isEtherwarpItemPredicate(ItemStack stack) {
        return COMPANION.isEtherwarpWeapon(stack);
    }

    public abstract int getSwapDelayMs();

    public final void validateCurrentAim() {
        BlockPos warpTarget = this.pendingWarpBlock;
        if (warpTarget == null) {
            return;
        }
        if (!Objects.equals(MinecraftAccessor.getPlayer().blockPosition(), warpTarget.above())) {
            this.logDebugMessage("Etherwarp landed at an unexpected position");
        } else {
            this.pendingWarpBlock = null;
            this.cachedPlan = null;
        }
    }

    private boolean ensureAimedAt(Object targetKey, Rotation rotation) {
        if (!Objects.equals(this.rotationTargetKey, targetKey)) {
            this.cancelRotation();
            this.rotationTargetKey = targetKey;
        } else if (this.rotationAngles != null && this.rotationAngles.computeDistance(rotation) > ROTATION_DRIFT_THRESHOLD) {
            this.rotationAngles = rotation;
            this.rotationCompleted = false;
            this.rotationEpoch++;
        }
        if (this.rotationAngles == null) {
            this.rotationAngles = rotation;
        }
        Rotation targetRotation = this.rotationAngles;
        if (this.rotationCompleted) {
            return true;
        }
        if (RotationController.INSTANCE.isRunning() && !this.rotationInFlight) {
            return false;
        }
        int currentEpoch = this.rotationEpoch;
        this.rotationInFlight = true;
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(targetRotation),
            new AimSettings(
                this.getAimSpeed() * 0.3,
                false,
                () -> onRotationCancelled(currentEpoch, this),
                () -> onRotationComplete(currentEpoch, this)
            ),
            false,
            4,
            null
        );
        return false;
    }

    public final void resetSolver(boolean restoreSlot) {
        this.cancelRotation();
        if (this.controlsActive) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            this.controlsActive = false;
        }
        Integer originalSlot = this.savedHotbarSlot;
        this.savedHotbarSlot = null;
        if (restoreSlot
            && originalSlot != null
            && MinecraftAccessor.getPlayer() != null
            && (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != originalSlot || DungeonSwapQueue.INSTANCE.isEntry())) {
            DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, originalSlot, null, 2, null);
        }
    }

    public void onTargetShot(Object targetKey) {
    }

    private SolverAction resolveAction(Vec3 playerPos, Set excludedTargets) {
        BlockPos playerBlock = BlockPos.containing(playerPos);
        Object currentState = this.getCurrentTargetKey();
        CachedPlan existingPlan = this.cachedPlan;
        if (existingPlan != null
            && Objects.equals(existingPlan.getPlayerBlock(), playerBlock)
            && Objects.equals(existingPlan.getExcludedTargets(), excludedTargets)
            && Objects.equals(existingPlan.getSolverState(), currentState)) {
            return existingPlan.getAction();
        }
        SolverAction nextAction = this.selectNextTarget(playerPos, excludedTargets);
        this.cachedPlan = new CachedPlan(playerBlock, excludedTargets, currentState, nextAction);
        return nextAction;
    }

    private boolean ensureHotbarItemSelected(Function1 predicate) {
        if ((Boolean) predicate.invoke(MinecraftAccessor.getPlayer().getInventory().getSelectedItem())) {
            return true;
        }
        for (int slot = 0; slot < HOTBAR_SLOT_COUNT; slot++) {
            if ((Boolean) predicate.invoke(MinecraftAccessor.getPlayer().getInventory().getItem(slot))) {
                DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, slot, null, 2, null);
                return false;
            }
        }
        this.logDebugMessage("You need a shortbow and an etherwarp AOTV or AOTE in your hotbar");
        return false;
    }

    public static final void onRotationCancelled(int epoch, ShortbowEtherwarpSolver solver) {
        if (epoch == solver.rotationEpoch) {
            solver.rotationInFlight = false;
            solver.cancelRotation();
        }
    }

    public boolean shouldWaitBeforeShot(Set pendingSet, SolverAction.ShootAction shootAction) {
        return false;
    }

    public record CachedPlan(BlockPos playerBlock, Set excludedTargets, Object solverState, SolverAction action) {
        public BlockPos getPlayerBlock() {
            return this.playerBlock;
        }

        public Set getExcludedTargets() {
            return this.excludedTargets;
        }

        public Object getSolverState() {
            return this.solverState;
        }

        public SolverAction getAction() {
            return this.action;
        }
    }

    public interface SolverAction {
        public record EtherwarpAction(BlockPos targetBlock, Rotation aimRotation) implements SolverAction {
            @JvmField
            public static final int STABILITY = 8;

            public BlockPos getTargetBlock() {
                return this.targetBlock;
            }

            public Rotation getAimRotation() {
                return this.aimRotation;
            }
        }

        public record ShootAction(
            Object targetKey,
            Rotation aimRotation,
            double distance,
            Function2 lineOfSightCheck
        ) implements SolverAction {
            @JvmField
            public static final int STABILITY = 8;

            public Object getTargetKey() {
                return this.targetKey;
            }

            public Rotation getAimRotation() {
                return this.aimRotation;
            }

            public double getDistance() {
                return this.distance;
            }

            public Function2 getLineOfSightCheck() {
                return this.lineOfSightCheck;
            }
        }

        public record AbortAction(String reason) implements SolverAction {
            public String getReason() {
                return this.reason;
            }
        }
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final boolean isStandingOnBlock(Vec3 pos, BlockPos blockPos) {
            return Objects.equals(BlockPos.containing(pos), blockPos.above())
                && Math.abs(pos.y - ((double) blockPos.getY() + 1.0)) < 0.05;
        }

        public final void sendUseItemPacket(Rotation rotation) {
            ((MixinMultiPlayerGameMode) MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
            BlockPredictionHelper.sendPredictedAction(
                MinecraftAccessor.getLevel(),
                (PredictiveAction) seq -> createUseItemPacket(rotation, seq)
            );
        }

        public final boolean isShortbow(ItemStack stack) {
            if (stack.isEmpty()) {
                return false;
            }
            String itemId = SkyBlockItemUtils.resolveText(stack);
            if (Objects.equals(itemId, "TERMINATOR") || Objects.equals(itemId, "JUJU_SHORTBOW")) {
                return true;
            }
            for (Object lineObj : SkyBlockItemUtils.resolveItems(stack)) {
                if (NebulaRuntime.parseTextSecondary((String) lineObj).contains("Shortbow")) {
                    return true;
                }
            }
            return false;
        }

        public final boolean isEtherwarpWeapon(ItemStack stack) {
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

        public static final Packet createUseItemPacket(Rotation rotation, int sequence) {
            return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, sequence, rotation.getYaw(), rotation.getPitch());
        }
    }

    public record WarpKey(BlockPos spot) {
    }
}
