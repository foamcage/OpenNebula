package zip.nebula.client.feature.combat.diana;

import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.combat.DianaBurrowParticleTracker;
import zip.nebula.client.feature.combat.DianaEchoPredictor;
import zip.nebula.client.feature.combat.DianaMacroCallbacks;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class DianaBurrowDigController {
    private DianaBurrowDigController() {
    }

    public static DianaMacroFeature.BurrowType resolveBurrowType(ClientboundLevelParticlesPacket packet) {
        if (packet.getMaxSpeed() != 0.01F || packet.getYDist() != 0.1F) {
            return null;
        }
        Object particleType = packet.getParticle().getType();
        if (Objects.equals(particleType, ParticleTypes.ENCHANTED_HIT.getType())
            && packet.getCount() == 4
            && packet.getXDist() == 0.5F
            && packet.getZDist() == 0.5F) {
            return DianaMacroFeature.BurrowType.START;
        }
        if (Objects.equals(particleType, ParticleTypes.CRIT.getType())
            && packet.getCount() == 3
            && packet.getXDist() == 0.5F
            && packet.getZDist() == 0.5F) {
            return DianaMacroFeature.BurrowType.MOB;
        }
        if (Objects.equals(particleType, ParticleTypes.DRIPPING_LAVA.getType())
            && packet.getCount() == 2
            && packet.getXDist() == 0.35F
            && packet.getZDist() == 0.35F) {
            return DianaMacroFeature.BurrowType.TREASURE;
        }
        return null;
    }

    public static BlockPos resolveSmokeBurrowPos(DianaMacroFeature macro, ClientboundLevelParticlesPacket packet) {
        boolean isLargeSmoke = Objects.equals(packet.getParticle().getType(), ParticleTypes.LARGE_SMOKE.getType())
            && packet.getCount() == 1
            && packet.getMaxSpeed() == 0.01F
            && packet.getXDist() == 0.0F
            && packet.getYDist() == 0.0F
            && packet.getZDist() == 0.0F;
        return isLargeSmoke ? macro.resolveBlockPos(packet) : null;
    }

    public static boolean canStandAndSeeBurrow(Vec3 targetVec, BlockPos burrowPos, BlockPos standPos) {
        if (!WorldUtils.getBlockStateOrCached(standPos).isRedstoneConductor(MinecraftAccessor.getLevel(), standPos)) {
            return false;
        }
        if (!WorldUtils.getBlockStateOrCached(standPos.above()).getCollisionShape(MinecraftAccessor.getLevel(), standPos.above()).isEmpty()) {
            return false;
        }
        if (!WorldUtils.getBlockStateOrCached(standPos.above(2)).getCollisionShape(MinecraftAccessor.getLevel(), standPos.above(2)).isEmpty()) {
            return false;
        }
        if (DianaMacroFeature.secondaryLookupCache.getIfPresent(standPos) != null) {
            return false;
        }
        Vec3 eyePos = WorldUtils.topCenterOf(standPos).add(0.0, 1.62, 0.0);
        Rotation lookRot = Rotation.COMPANION.resolveRotationSecondary(targetVec, eyePos);
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, lookRot, 3.0, false, false, false, false, null, 240, null
        );
        return Objects.equals(hit.getBlockPos(), burrowPos);
    }

    public static void prefireAtBurrow(DianaMacroFeature macro, BlockPos pos) {
        if (macro.shouldDianaMacroNow()) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, macro.getWeaponSlot().intValue() - 1, false, null, 6, null);
        }
        double yOffset = macro.getPrefire() == 2 ? 1.0 : 0.0;
        Vec3 aimPoint = WorldUtils.centerOf(pos).add(0.0, yOffset, 0.0);
        Rotation targetRot = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, aimPoint, null, 2, null);
        DianaMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(targetRot),
            new AimSettings(macro.getRotationDurationMultiplier().doubleValue()),
            false,
            4,
            null
        );
        DianaMacroFeature.cooldownTimer.rewindByDuration(DurationKt.toDuration(1, DurationUnit.SECONDS));
        NebulaChatLogger.logText(macro.getMacroName(), "Prefiring at mob burrow " + pos);
    }

    public static void tickWarping(DianaMacroFeature macro) {
        if (!CooldownTimer.hasElapsedWithDefaults(DianaMacroFeature.cooldownTimer, false, 1, null)) {
            return;
        }
        DianaMacroFeature.Warp activeWarp = DianaMacroFeature.warp;
        boolean arrived = activeWarp == null
            || (WorldUtils.distanceToBlockCorner(MinecraftAccessor.getPlayer().position(), activeWarp.getPos()) <= 5.0
                && MinecraftAccessor.getLevel().isLoaded(activeWarp.getPos()));
        if (arrived) {
            if (!MinecraftAccessor.getPlayer().onGround()) {
                return;
            }
            if (macro.resolveBlockPosNow() != null) {
                macro.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
                NebulaChatLogger.logText(macro.getMacroName(), "Using existing burrow position after warp");
            } else {
                macro.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
                NebulaChatLogger.logText(macro.getMacroName(), "Starting prediction after warp");
            }
            return;
        }
        long elapsed = KotlinStdlib.instantMinus(System.INSTANCE.now(), DianaMacroFeature.primaryLastTriggeredAt);
        if (KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(3, DurationUnit.SECONDS)) >= 0) {
            NebulaChatLogger.logText(macro.getMacroName(), "Warp was not confirmed, retrying...");
            DianaMacroFeature.primaryLastTriggeredAt = System.INSTANCE.now();
            NebulaChatLogger.valueWithDefaults("/warp " + activeWarp.getCommand(), false, 2, null);
        }
    }

    public static void tickWaitPrediction(DianaMacroFeature macro) {
        if (DianaBurrowParticleTracker.INSTANCE.hasBurrowParticle()) {
            RotationController.INSTANCE.stopTask();
            macro.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
            return;
        }
        long sincePredictStart = KotlinStdlib.instantMinus(System.INSTANCE.now(), DianaMacroFeature.activeLastTriggeredAt);
        if (KotlinStdlib.durationCompare(sincePredictStart, DurationKt.toDuration(3, DurationUnit.SECONDS)) > 0) {
            int accepted = DianaEchoPredictor.INSTANCE.getITEMS().size();
            NebulaChatLogger.logText(macro.getMacroName(), "Prediction timed out with " + accepted + " trail particles accepted");
            macro.resetTransientState();
            DianaMacroFeature.activeCooldownTimer.reset();
            return;
        }
        if (DianaMacroFeature.activeTargetPos != null || (!macro.getFollowBurrowChain() && macro.resolveBlockPos() != null)) {
            RotationController.INSTANCE.stopTask();
            macro.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
            return;
        }
        long sinceEcho = KotlinStdlib.instantMinus(System.INSTANCE.now(), DianaEchoPredictor.INSTANCE.getActiveLastTriggeredAt());
        if (DianaMacroFeature.targetPos == null) {
            if (KotlinStdlib.durationCompare(sinceEcho, DurationKt.toDuration(500, DurationUnit.MILLISECONDS)) > 0
                && macro.shouldDianaMacroNow()
                && DianaMacroFeature.activeCooldownTimer.hasElapsed(true)) {
                int accepted = DianaEchoPredictor.INSTANCE.getITEMS().size();
                NebulaChatLogger.logText(
                    macro.getMacroName(),
                    "Particle trail ended without a burrow guess (" + accepted + " trail particles accepted), using spade again..."
                );
                DianaEchoPredictor.INSTANCE.resetEchoPredictor();
                InputController.INSTANCE.rightClick();
                DianaMacroFeature.cooldownTimer.reset();
            }
            return;
        }
        if (DianaEchoPredictor.INSTANCE.getITEMS().size() >= 4
            || KotlinStdlib.durationCompare(sinceEcho, DurationKt.toDuration(700, DurationUnit.MILLISECONDS)) > 0) {
            RotationController.INSTANCE.stopTask();
            macro.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        }
    }

    public static void tickDigBurrow(DianaMacroFeature macro) {
        DianaMacroFeature.currentTargetPos = null;
        if (redirectIfAlreadyDug(macro)) {
            return;
        }
        BlockPos burrowPos = macro.resolveBlockPosNow();
        if (burrowPos == null) {
            macro.updateDianaMacroStep();
            DianaMacroFeature.activeTargetPos = null;
            DianaMacroFeature.targetPos = null;
            macro.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
            return;
        }
        if (checkDigTimeouts(macro, burrowPos)) {
            return;
        }
        if (needsPreDigWardrobeSwap(macro, burrowPos)) {
            if (macro.shouldDianaMacroNow()) {
                DianaMacroFeature.primaryTargetPos = burrowPos;
                InputController.INSTANCE.releaseAllInputs();
                macro.handleActionCallback(
                    macro.getAttackWardrobeSlot().intValue(),
                    0,
                    (Function0) DianaMacroCallbacks::updateDianaMacroActive,
                    (Function0) DianaMacroCallbacks::updateDianaMacroLocal
                );
            }
            return;
        }
        aimAndClickBurrow(macro, burrowPos);
    }

    private static boolean redirectIfAlreadyDug(DianaMacroFeature macro) {
        BlockPos activePos = DianaMacroFeature.activeTargetPos;
        if (activePos == null || DianaMacroFeature.activeLookupCache.getIfPresent(activePos) == null) {
            return false;
        }
        BlockPos nextTracked = DianaBurrowParticleTracker.INSTANCE.getBlockPos();
        if (nextTracked == null) {
            return false;
        }
        DianaMacroFeature.activeTargetPos = nextTracked;
        DianaMacroFeature.targetPos = nextTracked;
        DianaMacroFeature.lastTimestamp = 0L;
        macro.updateDianaMacroStep();
        macro.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        return true;
    }

    private static boolean checkDigTimeouts(DianaMacroFeature macro, BlockPos burrowPos) {
        long elapsedMs = java.lang.System.currentTimeMillis() - DianaMacroFeature.lastTimestamp;
        if (elapsedMs > 10000L) {
            NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Digging timed out, swapping lobby...");
            macro.updateDianaMacroDetail();
            return true;
        }
        if (DianaMacroFeature.lookupCache.getIfPresent(burrowPos) == null && elapsedMs > 3500L) {
            NebulaChatLogger.logText(macro.getMacroName(), "Predicted burrow was not confirmed, predicting again...");
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            macro.updateDianaMacroStep();
            DianaMacroFeature.activeTargetPos = null;
            DianaMacroFeature.targetPos = null;
            DianaMacroFeature.primaryTargetPos = null;
            DianaBurrowParticleTracker.INSTANCE.resetBurrowParticle();
            macro.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
            DianaMacroFeature.cooldownTimer.reset();
            return true;
        }
        return false;
    }

    private static boolean needsPreDigWardrobeSwap(DianaMacroFeature macro, BlockPos burrowPos) {
        return !macro.getSwapWardrobeDuringFight()
            && DianaMacroFeature.lookupCache.getIfPresent(burrowPos) == DianaMacroFeature.BurrowType.MOB
            && !Objects.equals(DianaMacroFeature.primaryTargetPos, burrowPos)
            && macro.getAttackWardrobeSlot().intValue() != 0;
    }

    private static void aimAndClickBurrow(DianaMacroFeature macro, BlockPos burrowPos) {
        Integer spadeSlotObj = SkyBlockMenuHelper.INSTANCE.findCount(DianaMacroFeature.ACTIVE_ITEMS);
        if (spadeSlotObj == null) {
            return;
        }
        int spadeSlot = spadeSlotObj;
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != spadeSlot && macro.shouldDianaMacroNow()) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, spadeSlot, false, null, 6, null);
        }
        boolean readyToDig = !WorldUtils.getBlockStateOrCached(burrowPos).isAir()
            || KotlinStdlib.durationCompare(DianaMacroFeature.currentCooldownTimer.getElapsedDuration(), DurationKt.toDuration(1, DurationUnit.SECONDS)) >= 0;
        if (!readyToDig) {
            return;
        }
        Rotation aimRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, burrowPos, 3.0, null, false, false, false, false, false, true, false, null, 1772, null
        );
        if (aimRot == null) {
            repositionFromBlockedSpot(macro, "Burrow " + burrowPos + " is out of reach, walking closer");
            return;
        }
        executeBurrowHitOrRotate(macro, burrowPos, spadeSlot, aimRot);
    }

    private static void executeBurrowHitOrRotate(DianaMacroFeature macro, BlockPos burrowPos, int spadeSlot, Rotation aimRot) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Zombie && isRayOnBurrow(burrowPos)) {
            if (MinecraftAccessor.getInstance().missTime == 0 && DianaMacroFeature.currentCooldownTimer.hasElapsed(true)) {
                InputController.INSTANCE.leftClick();
            }
            return;
        }
        if (Rotation.COMPANION.getRotationSecondary().computeDistance(aimRot) < 3.0F && hitResult instanceof EntityHitResult) {
            repositionFromBlockedSpot(macro, "An entity is blocking burrow " + burrowPos + ", moving to another spot");
            return;
        }
        BlockPos targetedBlock = hitResult instanceof BlockHitResult blockHit ? blockHit.getBlockPos() : null;
        if (!Objects.equals(targetedBlock, burrowPos)) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            DianaMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new BlockAim(burrowPos, 3.0),
                new AimSettings(0.7, () -> DianaMacroCallbacks.handleBlockPosNow(burrowPos)),
                false,
                4,
                null
            );
            return;
        }
        if (MinecraftAccessor.getInstance().missTime > 0
            || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != spadeSlot
            || !CooldownTimer.hasElapsedWithDefaults(DianaMacroFeature.currentCooldownTimer, false, 1, null)) {
            return;
        }
        if (DianaMacroFeature.currentLookupCache.getIfPresent(burrowPos) == null) {
            DianaMacroFeature.lastTriggeredAt = KotlinReflectBridge.Instant_minus_LRDsOJo(
                System.INSTANCE.now(), DianaMacroFeature.currentCooldownTimer.getElapsedDuration()
            );
        }
        DianaMacroFeature.currentCooldownTimer.reset();
        InputController.INSTANCE.leftClick();
        macro.executeDianaMacroNative(burrowPos);
    }

    private static boolean isRayOnBurrow(BlockPos burrowPos) {
        BlockHitResult blockHit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.COMPANION.getRotationSecondary(),
            3.0,
            false,
            false,
            false,
            false,
            null,
            248,
            null
        );
        return Objects.equals(blockHit.getBlockPos(), burrowPos);
    }

    private static void repositionFromBlockedSpot(DianaMacroFeature macro, String logMessage) {
        NebulaChatLogger.logText(macro.getMacroName(), logMessage);
        DianaMacroFeature.secondaryLookupCache.put(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), Unit.INSTANCE);
        macro.updateDianaMacroStep();
        macro.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
    }

    public static Unit onPathfindFailed(DianaMacroFeature macro, BlockPos pos) {
        if (!MinecraftAccessor.getPlayer().onGround() && !MinecraftAccessor.getPlayer().isInLiquid()) {
            return Unit.INSTANCE;
        }
        DianaMacroFeature.secondaryLookupCache.put(DianaMacroFeature.currentTargetPos, Unit.INSTANCE);
        DianaMacroFeature.counter++;
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Pathfinding to " + DianaMacroFeature.currentTargetPos + " for burrow " + pos + " failed (" + DianaMacroFeature.counter + "/5)"
        );
        if (DianaMacroFeature.counter >= 5) {
            DianaMacroFeature.counter = 0;
            NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Pathfinding failed too many times, swapping lobby...");
            macro.updateDianaMacroDetail();
        } else {
            macro.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
        }
        return Unit.INSTANCE;
    }

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final BlockPos targetPos;

        public AsyncFetchCoroutine(BlockPos targetPos, Continuation continuation) {
            super(2, continuation);
            this.targetPos = targetPos;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (MacroLifecycleManager.INSTANCE.getActiveMacro() == DianaMacroFeature.INSTANCE
                && DianaMacroFeature.INSTANCE.getMacroState() == DianaMacroFeature.MacroState.DIG_BURROW) {
                DianaMacroCallbacks.handleDianaMacroFeature(DianaMacroFeature.INSTANCE, this.targetPos);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncFetchCoroutine(this.targetPos, continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((AsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
