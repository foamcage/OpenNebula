package zip.nebula.client.feature.fishing.mechanics;

import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.failsafes.detector.FailedRodCastFailsafe;
import zip.nebula.client.feature.fishing.AutoBaitTask;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.FishingMacroFeature.FishingGearSlot;
import zip.nebula.client.feature.fishing.FishingMacroFeature.FishingMode;
import zip.nebula.client.feature.fishing.FishingMacroFeature.MacroState;
import zip.nebula.client.feature.fishing.FishingSpawnTracker;
import zip.nebula.client.feature.fishing.FishingTargetScanner;
import zip.nebula.client.feature.fishing.PredictedHotspotOverlay;
import zip.nebula.client.feature.fishing.SeaCreatureCombatManager;
import zip.nebula.client.feature.fishing.SouthReachesRecoveryTask;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
import zip.nebula.client.feature.fishing.tasks.FishingTrashManager;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class FishingCastAndAimHelper {

    public static final List<BlockPos> WORM_LAVA_CHECK_OFFSETS = CollectionsKt.listOf(
        new BlockPos(0, 0, 1),
        new BlockPos(0, 1, 1),
        new BlockPos(0, 2, 1),
        new BlockPos(-1, 0, 0),
        new BlockPos(-1, 1, 0),
        new BlockPos(-1, 2, 0),
        new BlockPos(1, 0, 0),
        new BlockPos(1, 1, 0),
        new BlockPos(1, 2, 0),
        new BlockPos(0, 0, -1),
        new BlockPos(0, 1, -1),
        new BlockPos(0, 2, -1)
    );

    private FishingCastAndAimHelper() {}

    public static boolean checkHeatGuardOnEnable() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!macro.getHeatManagement() || HeatManagementTask.INSTANCE.getCountPrimary() < 0) {
            return true;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) > 0) {
            return true;
        }
        NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Heat Management needs an Abiphone in your inventory!");
        return false;
    }

    public static boolean tickHeatGuard() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!macro.getHeatManagement() || SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatFast()) {
            return false;
        }
        int trigger = macro.getHeatTrigger().intValue();
        if (!HeatManagementTask.INSTANCE.canHandleCount(trigger)) {
            return false;
        }
        HeatManagementTask.INSTANCE.executeNativeUnit(
            Unit.INSTANCE,
            new HeatManagementTask.Settings(trigger, macro.getHeatBottleCount().intValue())
        );
        return HeatManagementTask.INSTANCE.isRunning();
    }

    public static void tickCastStrafe(CooldownTimer timer) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || !CombatWeaponHelper.INSTANCE.isWeaponReadySecondary() || !timer.hasElapsed(true)) {
            return;
        }
        Boolean nextLeft = chooseStrafeDirection(player);
        if (nextLeft == null) {
            return;
        }
        boolean strafeLeft = nextLeft;
        FishingMacroFeature.FishingRodCastGuard.active = strafeLeft;
        FishingMacroFeature.FishingRodCastGuard.flag = strafeLeft;
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, strafeLeft, !strafeLeft, null, null, null, 115, null
        );
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(
            2, (Function0) FishingMacroFeature.FishingRodCastGuard::onStrafePhaseElapsed
        );
    }

    private static Boolean chooseStrafeDirection(LocalPlayer player) {
        Vec3 pos = player.position();
        float yaw = player.getYRot();
        boolean prevLeft = FishingMacroFeature.FishingRodCastGuard.active;
        if (!prevLeft && PlayerSpatialUtil.isLeftClear(pos, 0.3, yaw)) {
            return Boolean.TRUE;
        }
        if (prevLeft && PlayerSpatialUtil.isRightClear(pos, 0.3, yaw)) {
            return Boolean.FALSE;
        }
        if (PlayerSpatialUtil.isLeftClear(pos, 0.08, yaw)) {
            return Boolean.TRUE;
        }
        if (PlayerSpatialUtil.isRightClear(pos, 0.08, yaw)) {
            return Boolean.FALSE;
        }
        return null;
    }

    public static void clearStrafeOverride() {
        Boolean current = FishingMacroFeature.FishingRodCastGuard.flag;
        if (current == null) {
            return;
        }
        boolean strafeLeft = current;
        if (Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft(), strafeLeft)
            && Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isRight(), !strafeLeft)) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 115, null
            );
        }
        FishingMacroFeature.FishingRodCastGuard.flag = null;
    }

    public static void reverseStrafeOverride() {
        Boolean current = FishingMacroFeature.FishingRodCastGuard.flag;
        if (current == null) {
            return;
        }
        boolean strafeLeft = current;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean matchesCurrent = Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft(), strafeLeft)
            && Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isRight(), !strafeLeft);
        boolean oppositeClear = player != null && (strafeLeft
            ? PlayerSpatialUtil.isRightClear(player.position(), 0.3, player.getYRot())
            : PlayerSpatialUtil.isLeftClear(player.position(), 0.3, player.getYRot()));
        if (!matchesCurrent || !oppositeClear) {
            clearStrafeOverride();
            return;
        }
        FishingMacroFeature.FishingRodCastGuard.flag = !strafeLeft;
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, !strafeLeft, strafeLeft, null, null, null, 115, null
        );
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(
            2, (Function0) FishingMacroFeature.FishingRodCastGuard::onReturnStrafeElapsed
        );
    }

    public static Rotation randomizeAimJitter(Rotation baseRotation) {
        float yaw = baseRotation.getYaw() + Random.Default.nextFloat() * 4.0F - 2.0F;
        float pitch = RangesKt.coerceIn(baseRotation.getPitch() + Random.Default.nextFloat() * 4.0F - 2.0F, -90.0F, 90.0F);
        return new Rotation(yaw, pitch);
    }

    public static Rotation findGoldenFishRotation() {
        if (!FishingMacroFeature.INSTANCE.getCatchGoldenFish()) {
            return null;
        }
        ArmorStand stand = FishingEntityHelper.INSTANCE.findNearestGoldenFishStand();
        if (stand == null) {
            return null;
        }
        FishingMacroFeature.INSTANCE.setText("Found golden fish");
        Vec3 aimTarget = stand.position().add(0.0, 1.725, 0.0);
        float dist = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, aimTarget, null, 2, null)
            .computeDistance(Rotation.COMPANION.getRotationSecondary());
        if (dist >= 60.0F) {
            return null;
        }
        return FishingCastSimulator.INSTANCE.findRotationToEntity(
            FishingEntityHelper.INSTANCE.predictGoldenFishAimPoint(stand), stand
        );
    }

    public static boolean shouldRandomizeAimNow() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!macro.getRandomizeAim()) {
            return false;
        }
        int nextCounter = macro.getActiveCounter() + 1;
        macro.setActiveCounter(nextCounter);
        boolean shouldRandomize = Random.Default.nextInt(9) < macro.getActiveCounter();
        if (shouldRandomize) {
            macro.setActiveCounter(0);
        }
        return shouldRandomize;
    }

    public static Rotation computePondOrGoldenFishRotation(FishingMacroFeature.GoldenFishTracker tracker) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        Rotation goldenRot = tracker.getRotation();
        if (goldenRot != null) {
            FishingMacroFeature.INSTANCE.setText("Rotating to golden fish: " + goldenRot);
            return goldenRot;
        }
        int pondSel = FishingMacroFeature.INSTANCE.getPondSelection();
        if (pondSel == 1 || pondSel == 2) {
            return resolveManualPondSelectionRotation(player, currentRot, pondSel);
        }
        Rotation specialModeRot = resolveSpecialModeRotation(player);
        if (specialModeRot != null) {
            return specialModeRot;
        }
        return resolveAutomaticPondRotation(currentRot);
    }

    private static Rotation resolveManualPondSelectionRotation(LocalPlayer player, Rotation currentRot, int pondSel) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (pondSel == 1) {
            Rotation staticRot = macro.getRotation();
            if (staticRot == null) {
                macro.setRotation(currentRot);
                macro.setText("Static rotation set to " + currentRot);
                return currentRot;
            }
            return shouldRandomizeAimNow() ? randomizeAimJitter(staticRot) : currentRot;
        }
        Vec3 lookPos = macro.getTargetPosition();
        if (lookPos == null) {
            BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
                RaycastUtil.INSTANCE, player.getEyePosition(), currentRot, 30, false, true, false, false, null, 232, null
            );
            if (hit.getType() != Type.BLOCK || WorldUtils.getBlockStateOrCached(hit.getBlockPos()).getFluidState().isEmpty()) {
                return null;
            }
            Vec3 loc = hit.getLocation();
            macro.setTargetPosition(loc);
            return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, loc, null, 2, null);
        }
        if (shouldRandomizeAimNow()) {
            Rotation base = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, lookPos, null, 2, null);
            return randomizeAimJitter(base);
        }
        return currentRot;
    }

    private static Rotation resolveSpecialModeRotation(LocalPlayer player) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.isFishingMacro()
            && FishingCastSimulator.INSTANCE.intersectsAnyFluid(player.getBoundingBox())
            && PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot()) {
            Rotation playerRot = new Rotation(Rotation.COMPANION.resolveFactorAlt(player.getYRot()), player.getXRot());
            if (macro.getRandomizeAim()) {
                macro.setText("Using randomized player rotation");
                return randomizeAimJitter(playerRot);
            }
            macro.setText("Using current player rotation");
            return playerRot;
        }
        if (macro.isFishingMode(FishingMode.HOTSPOT_WORMHOLE) && !macro.isFishingMacro()) {
            Pair pair = PredictedHotspotOverlay.INSTANCE.getPairValue();
            if (pair != null) {
                Rotation hsRot = FishingCastSimulator.INSTANCE.findRotationToHotspot(
                    (Vec3) pair.getFirst(), ((Number) pair.getSecond()).floatValue()
                );
                if (hsRot != null) {
                    macro.setText("Using hotspot rotation");
                    return hsRot;
                }
            }
        }
        if (macro.isFishingMode(FishingMode.WORM)) {
            return findNearbyWormLavaRotation(player, macro);
        }
        return null;
    }

    private static Rotation findNearbyWormLavaRotation(LocalPlayer player, FishingMacroFeature macro) {
        for (BlockPos offset : WORM_LAVA_CHECK_OFFSETS) {
            BlockPos checkPos = player.blockPosition().offset(offset);
            FluidState fs = WorldUtils.getBlockStateOrCached(checkPos).getFluidState();
            if (!fs.isEmpty() && fs.is(FluidTags.LAVA)) {
                Rotation lavaRot = Rotation.Companion.invokeWithDefaultsSecondary(
                    Rotation.COMPANION, WorldUtils.centerOf(checkPos), null, 2, null
                );
                macro.setActiveTargetPos(checkPos);
                macro.setText("Lava detected at " + checkPos + ", rotating to " + lavaRot);
                return shouldRandomizeAimNow() ? randomizeAimJitter(lavaRot) : lavaRot;
            }
        }
        return null;
    }

    private static Rotation resolveAutomaticPondRotation(Rotation currentRot) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        BlockPos pondPos = macro.getActiveTargetPos();
        if (pondPos == null || WorldUtils.getBlockStateOrCached(pondPos).getFluidState().isEmpty()) {
            BlockPos foundPond = macro.isFishingMode(FishingMode.STRIDERSURFER)
                ? SouthReachesRecoveryTask.INSTANCE.getACTIVE_ANCHOR_POS()
                : FishingSpotFinder.INSTANCE.getBlockPos();
            macro.setActiveTargetPos(foundPond);
            pondPos = macro.getActiveTargetPos();
        }
        if (pondPos == null) {
            return null;
        }
        Rotation calcRot = FishingCastSimulator.INSTANCE.findRotationToPond(pondPos);
        if (calcRot == null) {
            return null;
        }
        if (calcRot.computeDistance(currentRot) <= macro.getMaximumRotationDistanceAllowed().floatValue()) {
            if (shouldRandomizeAimNow()) {
                Rotation randRot = randomizeAimJitter(currentRot);
                if (!FishingCastSimulator.INSTANCE.isCastBlockedBeforeFluid(randRot)) {
                    return randRot;
                }
            } else if (!FishingCastSimulator.INSTANCE.isCastBlockedBeforeFluid(currentRot)) {
                return currentRot;
            }
        }
        macro.setText("Using calculated rotation");
        return calcRot;
    }

    public static void tickAwaitingState(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        FishingMacroFeature.FishingRodCastGuard.INSTANCE.updateCastGuard();
        FishingMacroFeature.counter = self.getSneakWhileFishing() ? 15 : 0;
        if (FishingMacroFeature.rotationHandle != null
            && (!self.getCatchGoldenFish() || !FishingEntityHelper.INSTANCE.isBobberOnGoldenFish())) {
            self.stopActiveRotationHandle();
        }
        if (!CooldownTimer.hasElapsedWithDefaults(FishingMacroFeature.timeoutTimer, false, 1, null)) {
            return;
        }
        if (player.fishing == null && !RotationController.INSTANCE.isRunning() && player.onGround()) {
            castFishingRod(self);
        } else if (shouldSwapPetBeforeReel(self, player)) {
            FishingMacroFeature.nextActive = true;
            PetSwapperTask.INSTANCE.processTextPrimary(
                self.getPetOnReel(),
                new PetSwapperTask.PetSettings((Function0) FishingMacroFeature::updateFishingMacroOnce)
            );
        } else if (FishingTargetScanner.INSTANCE.isStateFallback()) {
            handleFishBiteDetected(self);
        } else if (FishingTargetScanner.INSTANCE.hasState() && !FishingTargetScanner.INSTANCE.isStateSecondary()) {
            handleStuckBobber(self);
        } else {
            tickGoldenFishBaitOrIdle(self, player);
        }
    }

    private static void castFishingRod(FishingMacroFeature self) {
        if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingGearSlot.ROD, true)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        if (!FailedRodCastFailsafe.INSTANCE.shouldCastFailsafe()) {
            return;
        }
        FishingMacroFeature.nextActive = false;
        FishingMacroFeature.activeLastTriggeredAt = System.INSTANCE.now();
        self.setText("Casting");
        if (rightClickThrottled(self)) {
            FailedRodCastFailsafe.INSTANCE.updateCastFailsafe();
        }
        self.setFishingMacroAlt(250L);
        FishingMacroFeature.timeoutTimer.reset();
    }

    private static boolean shouldSwapPetBeforeReel(FishingMacroFeature self, LocalPlayer player) {
        return !StringsKt.isBlank(self.getPetOnReel())
            && !FishingMacroFeature.nextActive
            && !StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getText(), self.getPetOnReel(), true)
            && player.fishing != null
            && player.fishing.isInLiquid();
    }

    private static void handleFishBiteDetected(FishingMacroFeature self) {
        FishingMacroFeature.primaryCounter = 0;
        if (self.isFishingMode(FishingMode.TROPHY) && self.getTrophyJumpOnReel()) {
            jumpAndScheduleTrophyReel(self);
        } else {
            self.executeFishingMacroNativeSafe();
            self.executeFishingMacroNativeAlt(MacroState.POSITION_CENTER, self.getRecastDelay().longValue());
        }
    }

    private static void handleStuckBobber(FishingMacroFeature self) {
        FishingMacroFeature.primaryCounter++;
        if (FishingMacroFeature.primaryCounter >= 5) {
            String msg = "Disabling after 5 anti-stuck recast attempts in a row.";
            NebulaChatLogger.processTextSecondary(self.getMacroName(), msg);
            DesktopNotificationService.INSTANCE.processText(self.getMacroName(), msg);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        self.setText("Bobber stuck, recasting");
        InputController.INSTANCE.rightClick();
        FishingMacroFeature.timeoutTimer.reset();
        self.executeFishingMacroNativeAlt(MacroState.POSITION_CENTER, self.getRecastDelay().longValue());
    }

    private static void tickGoldenFishBaitOrIdle(FishingMacroFeature self, LocalPlayer player) {
        if (self.getCatchGoldenFish() && handleGoldenFishWhileAwaiting(self, player)) {
            return;
        }
        if (AutoBaitTask.INSTANCE.shouldAutoBait()) {
            AutoBaitTask.INSTANCE.handleResult(Unit.INSTANCE, Unit.INSTANCE);
            return;
        }
        if (self.getAntiAfk()
            && FishingMacroFeature.primaryLastTriggeredAt.compareTo(System.INSTANCE.now()) < 0
            && (FishingMacroFeature.component == null || !FishingMacroFeature.component.isActive())
            && !RotationController.INSTANCE.isRunning()) {
            FishingMacroFeature.component = RotationController.invokeWithDefaults(
                RotationController.INSTANCE, 5.0F, 0.0, 0.0, null, 0.0, 30, null
            );
        }
    }

    private static boolean handleGoldenFishWhileAwaiting(FishingMacroFeature self, LocalPlayer player) {
        ArmorStand stand = FishingEntityHelper.INSTANCE.findNearestGoldenFishStand();
        if (stand == null) {
            return false;
        }
        if (FishingEntityHelper.INSTANCE.isBobberOnGoldenFish()) {
            Vec3 aimPoint = FishingEntityHelper.INSTANCE.predictGoldenFishAimPoint(stand);
            FishingMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE, new PositionAim(aimPoint, 0.4), new AimSettings(0.4), false, 4, null
            );
            return true;
        }
        if (FishingMacroFeature.GoldenFishTracker.INSTANCE.getRotation() == null) {
            return false;
        }
        if (player.fishing == null) {
            self.executeFishingMacroNativeAlt(MacroState.STARTING, self.getRecastDelay().longValue());
            return true;
        }
        double speedLimit = !player.fishing.isInWater() && !player.fishing.isInLava() ? 0.2 : 0.5;
        if (!FishingEntityHelper.INSTANCE.isMovingFasterThan(player.fishing, speedLimit)) {
            InputController.INSTANCE.rightClick();
            self.executeFishingMacroNativeAlt(MacroState.STARTING, 250L);
        }
        return true;
    }

    public static void tickStartingState(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingGearSlot.ROD, true)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        FishingMacroFeature.counter = self.getSneakWhileFishing() ? 15 : 0;
        if (RotationController.INSTANCE.isRunning()
            || (!player.onGround() && !FishingCastSimulator.INSTANCE.intersectsAnyFluid(player.getBoundingBox()))) {
            return;
        }
        boolean wormholeTarget = self.isFishingMode(FishingMode.HOTSPOT_WORMHOLE) && self.getHotspotChangerTarget() == 1;
        if (shouldAbortForHotspotOrWormhole(self, wormholeTarget)) {
            return;
        }
        Rotation targetRot = FishingMacroFeature.GoldenFishTracker.INSTANCE.computeRotationNative();
        if (targetRot == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unable to find rotation to pond!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        aimOrDeployBeforeCast(self, targetRot, wormholeTarget);
    }

    private static boolean shouldAbortForHotspotOrWormhole(FishingMacroFeature self, boolean wormholeTarget) {
        if (self.isFishingMode(FishingMode.HOTSPOT_WORMHOLE)) {
            self.adjustActiveTargetBelowAir();
            if (!wormholeTarget && (PredictedHotspotOverlay.INSTANCE.getPairValue() == null || PredictedHotspotOverlay.INSTANCE.shouldPredictedHotspotSafe())) {
                FishingMacroFeature.canFishingMacroFeature(self, null, false, 3, null);
                return true;
            }
        }
        if (!wormholeTarget) {
            return false;
        }
        Pair pair = PredictedHotspotOverlay.INSTANCE.getPairValue();
        boolean invalid = pair == null
            || (self.isFishingMacro() && !PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot())
            || (!self.isFishingMacro()
                && (WorldUtils.getBlockStateOrCached(FishingMacroFeature.activeTargetPos).getFluidState().isEmpty()
                    || WorldUtils.horizontalDistance((Vec3) pair.getFirst(), WorldUtils.centerOf(FishingMacroFeature.activeTargetPos)) > 8.0));
        if (invalid) {
            self.onHotspotMismatch();
            return true;
        }
        return false;
    }

    private static void aimOrDeployBeforeCast(FishingMacroFeature self, Rotation targetRot, boolean wormholeTarget) {
        if (self.getAntiAfk() && FishingMacroFeature.primaryLastTriggeredAt.compareTo(System.INSTANCE.now()) < 0) {
            FishingMacroFeature.primaryLastTriggeredAt = KotlinStdlib.instantPlus(
                System.INSTANCE.now(),
                DurationKt.toDuration(Random.Default.nextLong(2137L, 13337L), DurationUnit.MILLISECONDS)
            );
        }
        if (!self.shouldFishingMacroSafe() && self.getTrashRemoval() && FishingTrashManager.INSTANCE.shouldFishingTrash()) {
            Pair trashTarget = FishingTrashManager.INSTANCE.getPairValue();
            if (trashTarget != null) {
                FishingTrashDropTask.INSTANCE.handlePairValueNow(trashTarget, Unit.INSTANCE);
                return;
            }
        }
        FishingFlarePlacerTask.DeployableKind deployable = FishingFlarePlacerTask.INSTANCE.resolveDeployableKind(wormholeTarget);
        if (deployable != null) {
            FishingFlarePlacerTask.INSTANCE.handleDeployableKind(deployable, MacroState.STARTING);
            return;
        }
        AimSettings aimSettings = new AimSettings(
            0.8,
            false,
            FishingMacroFeature::updateFishingMacroNow,
            FishingMacroFeature::updateFishingMacroFast
        );
        RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(targetRot), aimSettings, false, 4, null);
    }

    public static void jumpAndScheduleTrophyReel(FishingMacroFeature self) {
        if (FishingMacroFeature.cachedActive) {
            return;
        }
        FishingMacroFeature.cachedActive = true;
        self.setText("Jumping before trophy reel");
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(1, (Function0) FishingCastAndAimHelper::releaseJumpKey);
        self.setFishingMacroAlt(300L);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, (Function0) FishingCastAndAimHelper::completeTrophyJumpReel);
    }

    public static Unit releaseJumpKey() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        return Unit.INSTANCE;
    }

    public static Unit completeTrophyJumpReel() {
        FishingMacroFeature.cachedActive = false;
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!MacroLifecycleManager.INSTANCE.hasState()
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), macro)
            || macro.isPaused()
            || macro.getMacroState() != MacroState.AWAITING) {
            return Unit.INSTANCE;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && player.fishing != null) {
            macro.executeFishingMacroNativeSafe();
            PathfindingEngine.INSTANCE.setPathfindingEngineSafe(DurationKt.toDuration(1300, DurationUnit.MILLISECONDS));
            macro.executeFishingMacroNativeAlt(MacroState.POSITION_CENTER, macro.getRecastDelay().longValue());
        }
        return Unit.INSTANCE;
    }

    public static void reelInBobber(FishingMacroFeature self) {
        if (!MacroLifecycleManager.INSTANCE.hasState()
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)
            || self.isPaused()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        FishingHook hook = player != null ? player.fishing : null;
        if (hook == null) {
            return;
        }
        FishingMacroFeature.activeTargetPosition = hook.position();
        FishingSpawnTracker.INSTANCE.setFishingSpawn(hook.getId());
        Instant now = System.INSTANCE.now();
        FishingMacroFeature.currentLastTriggeredAt = now;
        FishingMacroFeature.secondaryLastTriggeredAt = now;
        self.setText("Reeling");
        InputController.INSTANCE.rightClick();
    }

    public static boolean rightClickThrottled(FishingMacroFeature self) {
        if (!MacroLifecycleManager.INSTANCE.hasState()
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)
            || self.isPaused()) {
            return false;
        }
        long minInterval = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);
        if (KotlinStdlib.durationCompare(
            KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.secondaryLastTriggeredAt),
            minInterval
        ) < 0) {
            return false;
        }
        FishingMacroFeature.secondaryLastTriggeredAt = System.INSTANCE.now();
        InputController.INSTANCE.rightClick();
        self.setText("Right-clicking");
        return true;
    }
}
