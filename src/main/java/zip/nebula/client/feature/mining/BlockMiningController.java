package zip.nebula.client.feature.mining;

import java.awt.Color;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.time.Clock.System;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.GuiOpenFailsafeFeature;
import zip.nebula.client.feature.mining.block.BlockMiningAimResolver;
import zip.nebula.client.feature.mining.block.BlockMiningExecutionHelper;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class BlockMiningController extends SubTaskBase {

    public static final BlockMiningController INSTANCE = new BlockMiningController();

    public static BlockPos blockPos;
    public static RotationHandle context;
    public static MiningSettings miningSettings;
    public static BlockPos blockPosPrimary;
    public static Instant startedAt;
    public static Block block;
    public static BlockPos blockPosSecondary;
    public static int tickCounter;
    public static boolean enabled;
    public static Vec3 vec;
    public static boolean enabledPrimary;
    public static boolean enabledSecondary;
    public static BlockPos blockPosFallback;
    public static boolean enabledFallback;
    public static boolean enabledExtra;
    public static float ratio = -1.0F;
    public static Instant startedAtPrimary = Instant.Companion.getDISTANT_PAST();
    public static int count;
    public static int tickCounterPrimary;
    public static int tickCounterSecondary;
    public static Instant startedAtSecondary;

    @Override
    public void startTask(Object pos, Object settings) {
        this.executeNativeBlockPos((BlockPos) pos, (MiningSettings) settings);
    }

    public void executeNativeBlockPos(BlockPos pos, MiningSettings settings) {
        this.stopIfRunning();
        if (Objects.equals(pos, blockPosSecondary)) {
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            count = 1;
        }
        blockPosSecondary = null;
        blockPos = pos;
        ratio = -1.0F;
        startedAtPrimary = System.INSTANCE.now();
        block = WorldUtils.getBlockStateOrCached(pos).getBlock();
        miningSettings = settings;
        enabled = false;
        this.setRunning(true);
    }

    public void applyBlockPos(BlockPos pos, MiningSettings settings) {
        if (this.isRunning() && Objects.equals(pos, blockPos)) {
            miningSettings = settings;
        } else {
            this.executeNativeBlockPos(pos, settings);
        }
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        if (enabledSecondary) {
            blockPosPrimary = blockPos;
            startedAt = System.INSTANCE.now();
        }
        this.setRunning(false);
        block = null;
        tickCounter = 0;
        enabled = false;
        vec = null;
        enabledPrimary = false;
        enabledSecondary = false;
        blockPosFallback = blockPos;
        count = 0;
        tickCounterPrimary = 0;
        tickCounterSecondary = 0;
        ratio = -1.0F;
        enabledExtra = false;
        miningSettings = null;
        if (context != null) {
            context.processTarget();
        }
        context = null;
        super.stopTask();
    }

    public final void updateState() {
        if (this.isRunning() || enabledFallback) {
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            BlockMiningExecutionHelper.sendAbortDestroyIfActive();
            enabledFallback = false;
        }
    }

    public final void applyEnabled(boolean clearSneakToo) {
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 124, null
        );
        if (clearSneakToo) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null
            );
        }
    }

    public static void processBlockMiningController(BlockMiningController controller, boolean clearSneakToo, int mask, Object marker) {
        controller.applyEnabled((mask & 1) != 0 || clearSneakToo);
    }

    public final void applyHitResult(HitResult hitResult) {
        this.updateState();
        if (this.isRunning()
                && hitResult instanceof BlockHitResult blockHit
                && RaycastUtil.INSTANCE.didHitBlock(blockHit, blockPos)) {
            BlockMiningExecutionHelper.failAndStop(this);
        }
    }

    public final boolean canHandleBlockPos(BlockPos pos, Vec3 targetPoint, double reach) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Rotation rotationAlt = Rotation.COMPANION.resolveRotationSecondary(targetPoint, eyePos).getRotationAlt();
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, rotationAlt, reach, false, false, false, false, null, 240, null
        );
        return RaycastUtil.INSTANCE.didHitBlock(hit, pos);
    }

    public final boolean isReadyPrimary() {
        return BlockMiningExecutionHelper.isRecentlyPacketMining();
    }

    public final boolean isEnabledFallback() {
        return enabledFallback;
    }

    public final BlockPos getBlockPos() {
        return blockPos;
    }

    public final BlockAim resolveBlockAimForBlockPos(BlockPos pos, Vec3 point, double reach, Double jitter) {
        return new BlockAim(pos, point, reach, jitter);
    }

    public static BlockAim computeBlockAim(
        BlockMiningController controller,
        BlockPos pos,
        Vec3 point,
        double reach,
        Double jitter,
        int mask,
        Object marker
    ) {
        return controller.resolveBlockAimForBlockPos(pos, point, reach, (mask & 8) != 0 ? null : jitter);
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (!this.isRunning()) {
            return;
        }
        if (count > 0) {
            count--;
        } else if (BlockMiningExecutionHelper.tickAimAndAttack(this)) {
            tickCounter++;
            enabledFallback = true;
        } else {
            tickCounter = 0;
        }
    }

    @Subscribe
    public final void onPreAlt(PacketProcessEvent.Pre pre) {
        BlockMiningAimResolver.handleCritParticle(this, pre);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning()) {
            return;
        }
        if (BlockMiningExecutionHelper.checkBlockBrokenOrStuck(this, blockPos)) {
            Runnable callback = miningSettings.getCallback();
            if (callback != null) {
                callback.run();
            }
            this.stopTask();
        }
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        BlockMiningExecutionHelper.sendAbortDestroyIfActive();
        enabledFallback = false;
        startedAtSecondary = null;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.isRunning() && vec != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                render3DEvent,
                AABB.ofSize(vec, 0.05, 0.05, 0.05),
                ColorUtil.withAlpha(Color.red, 55),
                ColorUtil.withAlpha(Color.red, 120),
                0.0,
                false,
                false,
                24,
                null
            );
        }
    }

    @Subscribe
    public final void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
        if ((this.isRunning() || enabledFallback) && MacroLifecycleManager.INSTANCE.hasState()) {
            if (failsafeTriggerEvent.getDetector() instanceof RotationFailsafeFeature
                    || failsafeTriggerEvent.getDetector() instanceof GuiOpenFailsafeFeature) {
                NebulaRuntime.processCompletionCallbackSecondary(() -> disablePacketMiningForFailsafe(failsafeTriggerEvent));
            }
        }
    }

    private static void disablePacketMiningForFailsafe(FailsafeTriggerEvent event) {
        if (!event.isCancelled() && MacroLifecycleManager.INSTANCE.hasState()) {
            NebulaChatLogger.processTextSecondary("Disabling packet mining due to failsafe.");
            INSTANCE.stopTask();
            INSTANCE.updateState();
            startedAtSecondary = System.INSTANCE.now();
        }
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        Packet<?> packet = send.getPacket();
        if (packet instanceof ServerboundPlayerActionPacket actionPacket
                && this.isRunning()
                && !send.isCancelled()
                && actionPacket.getAction() == Action.START_DESTROY_BLOCK
                && Objects.equals(actionPacket.getPos(), blockPos)) {
            enabled = true;
        }
    }

    public static final class MiningSettings {

        public static final int COUNT = 8;

        public final boolean instaMine;
        public final double reach;
        public final boolean movement;
        public final boolean sneak;
        public final boolean packetMining;
        public final float rotationDistanceThreshold;
        public final boolean forceRotation;
        public final boolean closestRotation;
        public final double rotationDurationModifier;
        public final Runnable callback;
        public final Runnable failCallback;
        public final boolean panePost;
        public final Vec3 point;
        public final Double inset;

        public MiningSettings(
            boolean instaMine,
            double reach,
            boolean movement,
            boolean sneak,
            boolean packetMining,
            float rotationDistanceThreshold,
            boolean forceRotation,
            boolean closestRotation,
            double rotationDurationModifier,
            Runnable callback,
            Runnable failCallback,
            boolean panePost,
            Vec3 point,
            Double inset
        ) {
            this.instaMine = instaMine;
            this.reach = reach;
            this.movement = movement;
            this.sneak = sneak;
            this.packetMining = packetMining;
            this.rotationDistanceThreshold = rotationDistanceThreshold;
            this.forceRotation = forceRotation;
            this.closestRotation = closestRotation;
            this.rotationDurationModifier = rotationDurationModifier;
            this.callback = callback;
            this.failCallback = failCallback;
            this.panePost = panePost;
            this.point = point;
            this.inset = inset;
        }

        public MiningSettings(
            boolean instaMine,
            double reach,
            boolean movement,
            boolean sneak,
            boolean packetMining,
            float rotationDistanceThreshold,
            boolean forceRotation,
            boolean closestRotation,
            double rotationDurationModifier,
            Runnable callback,
            Runnable failCallback,
            boolean panePost,
            Vec3 point,
            Double inset,
            int mask,
            DefaultConstructorMarker marker
        ) {
            this(
                (mask & 1) == 0 && instaMine,
                defaultDouble(reach, 4.5, mask, 2),
                (mask & 4) == 0 && movement,
                (mask & 8) == 0 && sneak,
                (mask & 16) == 0 && packetMining,
                defaultFloat(rotationDistanceThreshold, 10.0F, mask, 32),
                (mask & 64) == 0 && forceRotation,
                (mask & 128) == 0 && closestRotation,
                defaultDouble(rotationDurationModifier, 1.0, mask, 256),
                defaultObj(callback, null, mask, 512),
                defaultObj(failCallback, null, mask, 1024),
                (mask & 2048) == 0 && panePost,
                defaultObj(point, null, mask, 4096),
                defaultObj(inset, null, mask, 8192)
            );
        }

        private static double defaultDouble(double val, double fallback, int mask, int bit) {
            return (mask & bit) != 0 ? fallback : val;
        }

        private static float defaultFloat(float val, float fallback, int mask, int bit) {
            return (mask & bit) != 0 ? fallback : val;
        }

        private static boolean defaultBool(boolean val, boolean fallback, int mask, int bit) {
            return (mask & bit) != 0 ? fallback : val;
        }

        private static <T> T defaultObj(T val, T fallback, int mask, int bit) {
            return (mask & bit) != 0 ? fallback : val;
        }

        public MiningSettings() {
            this(false, 0.0, false, false, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16383, null);
        }

        public MiningSettings(Runnable callback, Runnable failCallback) {
            this(false, 0.0, false, false, false, 0.0F, false, false, 0.0, callback, failCallback, false, null, null, 14847, null);
        }

        public MiningSettings(
            double reach,
            boolean movement,
            boolean sneak,
            boolean packetMining,
            float rotationDistanceThreshold,
            boolean closestRotation,
            double rotationDurationModifier
        ) {
            this(false, reach, movement, sneak, packetMining, rotationDistanceThreshold, false, closestRotation, rotationDurationModifier, null, null, false, null, null, 15937, null);
        }

        public MiningSettings(boolean instaMine, double reach, double rotationDurationModifier, Runnable callback, Runnable failCallback) {
            this(instaMine, reach, false, false, false, 0.0F, false, false, rotationDurationModifier, callback, failCallback, false, null, null, 14588, null);
        }

        public MiningSettings(double reach, boolean closestRotation, double rotationDurationModifier, Runnable callback, Runnable failCallback) {
            this(false, reach, false, false, false, 0.0F, false, closestRotation, rotationDurationModifier, callback, failCallback, false, null, null, 14461, null);
        }

        public MiningSettings(double reach, boolean packetMining) {
            this(false, reach, false, false, packetMining, 0.0F, false, false, 0.0, null, null, false, null, null, 16365, null);
        }

        public MiningSettings(boolean closestRotation, double rotationDurationModifier, Runnable callback, Runnable failCallback) {
            this(false, 0.0, false, false, false, 0.0F, false, closestRotation, rotationDurationModifier, callback, failCallback, false, null, null, 14463, null);
        }

        public MiningSettings(double reach, double rotationDurationModifier) {
            this(false, reach, false, false, false, 0.0F, false, false, rotationDurationModifier, null, null, false, null, null, 16125, null);
        }

        public MiningSettings(double reach, double rotationDurationModifier, Runnable callback, Runnable failCallback) {
            this(false, reach, false, false, false, 0.0F, false, false, rotationDurationModifier, callback, failCallback, false, null, null, 14589, null);
        }

        public MiningSettings(double reach, boolean sneak, double rotationDurationModifier, boolean panePost) {
            this(false, reach, false, sneak, false, 0.0F, false, false, rotationDurationModifier, null, null, panePost, null, null, 14069, null);
        }

        public MiningSettings(double reach) {
            this(false, reach, false, false, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16381, null);
        }

        public final boolean isInstaMine() { return this.instaMine; }
        public final double getReach() { return this.reach; }
        public final boolean isMovement() { return this.movement; }
        public final boolean isSneak() { return this.sneak; }
        public final boolean isPacketMining() { return this.packetMining; }
        public final float getRotationDistanceThreshold() { return this.rotationDistanceThreshold; }
        public final boolean isForceRotation() { return this.forceRotation; }
        public final boolean isClosestRotation() { return this.closestRotation; }
        public final double getRotationDurationModifier() { return this.rotationDurationModifier; }
        public final Runnable getCallback() { return this.callback; }
        public final Runnable getFailCallback() { return this.failCallback; }
        public final boolean isPanePost() { return this.panePost; }
        public final Vec3 getPoint() { return this.point; }
        public final Double getInset() { return this.inset; }

        public final MiningSettings computeMiningSettings(
            boolean instaMine,
            double reach,
            boolean movement,
            boolean sneak,
            boolean packetMining,
            float rotationDistanceThreshold,
            boolean forceRotation,
            boolean closestRotation,
            double rotationDurationModifier,
            Runnable callback,
            Runnable failCallback,
            boolean panePost,
            Vec3 point,
            Double inset
        ) {
            return new MiningSettings(
                instaMine, reach, movement, sneak, packetMining, rotationDistanceThreshold,
                forceRotation, closestRotation, rotationDurationModifier, callback, failCallback, panePost, point, inset
            );
        }

        public static MiningSettings copyWithDefaults(
            MiningSettings base,
            boolean instaMine,
            double reach,
            boolean movement,
            boolean sneak,
            boolean packetMining,
            float rotationDistanceThreshold,
            boolean forceRotation,
            boolean closestRotation,
            double rotationDurationModifier,
            Runnable callback,
            Runnable failCallback,
            boolean panePost,
            Vec3 point,
            Double inset,
            int mask,
            Object marker
        ) {
            return base.computeMiningSettings(
                defaultBool(instaMine, base.instaMine, mask, 1),
                defaultDouble(reach, base.reach, mask, 2),
                defaultBool(movement, base.movement, mask, 4),
                defaultBool(sneak, base.sneak, mask, 8),
                defaultBool(packetMining, base.packetMining, mask, 16),
                defaultFloat(rotationDistanceThreshold, base.rotationDistanceThreshold, mask, 32),
                defaultBool(forceRotation, base.forceRotation, mask, 64),
                defaultBool(closestRotation, base.closestRotation, mask, 128),
                defaultDouble(rotationDurationModifier, base.rotationDurationModifier, mask, 256),
                defaultObj(callback, base.callback, mask, 512),
                defaultObj(failCallback, base.failCallback, mask, 1024),
                defaultBool(panePost, base.panePost, mask, 2048),
                defaultObj(point, base.point, mask, 4096),
                defaultObj(inset, base.inset, mask, 8192)
            );
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MiningSettings that)) {
                return false;
            }
            return this.instaMine == that.instaMine
                && Double.compare(this.reach, that.reach) == 0
                && this.movement == that.movement
                && this.sneak == that.sneak
                && this.packetMining == that.packetMining
                && Float.compare(this.rotationDistanceThreshold, that.rotationDistanceThreshold) == 0
                && this.forceRotation == that.forceRotation
                && this.closestRotation == that.closestRotation
                && Double.compare(this.rotationDurationModifier, that.rotationDurationModifier) == 0
                && Objects.equals(this.callback, that.callback)
                && Objects.equals(this.failCallback, that.failCallback)
                && this.panePost == that.panePost
                && Objects.equals(this.point, that.point)
                && Intrinsics.areEqual(this.inset, that.inset);
        }

        @Override
        public int hashCode() {
            int result = Boolean.hashCode(this.instaMine);
            result = result * 31 + Double.hashCode(this.reach);
            result = result * 31 + Boolean.hashCode(this.movement);
            result = result * 31 + Boolean.hashCode(this.sneak);
            result = result * 31 + Boolean.hashCode(this.packetMining);
            result = result * 31 + Float.hashCode(this.rotationDistanceThreshold);
            result = result * 31 + Boolean.hashCode(this.forceRotation);
            result = result * 31 + Boolean.hashCode(this.closestRotation);
            result = result * 31 + Double.hashCode(this.rotationDurationModifier);
            result = result * 31 + (this.callback == null ? 0 : this.callback.hashCode());
            result = result * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
            result = result * 31 + Boolean.hashCode(this.panePost);
            result = result * 31 + (this.point == null ? 0 : this.point.hashCode());
            return result * 31 + (this.inset == null ? 0 : this.inset.hashCode());
        }

        @Override
        public String toString() {
            return "MiningSettings(instaMine=" + this.instaMine
                + ", reach=" + this.reach
                + ", movement=" + this.movement
                + ", sneak=" + this.sneak
                + ", packetMining=" + this.packetMining
                + ", rotationDistanceThreshold=" + this.rotationDistanceThreshold
                + ", forceRotation=" + this.forceRotation
                + ", closestRotation=" + this.closestRotation
                + ", rotationDurationModifier=" + this.rotationDurationModifier
                + ", callback=" + this.callback
                + ", failCallback=" + this.failCallback
                + ", panePost=" + this.panePost
                + ", point=" + this.point
                + ", inset=" + this.inset + ")";
        }
    }
}
