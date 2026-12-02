package zip.nebula.client.feature.fishing;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ReceiveMessageEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.fishing.FishingMacroFeature.FishingMode;
import zip.nebula.client.feature.fishing.FishingMacroFeature.MacroState;
import zip.nebula.client.feature.fishing.mechanics.FishingCastAndAimHelper;
import zip.nebula.client.feature.fishing.mechanics.FishingSettingsPredicates;
import zip.nebula.client.feature.fishing.mechanics.FishingSpotFinder;
import zip.nebula.client.feature.fishing.mechanics.WaterSubmergeRecoveryTask;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.fishing.tasks.FishingLifecycleHelper;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

final class FishingMacroHelpers {

    private FishingMacroHelpers() {}

    static void updateFishingMacroAgain(FishingMacroFeature self) {
        FishingCastAndAimHelper.tickAwaitingState(self);
    }

    static void updateFishingMacroQuick(FishingMacroFeature self) {
        FishingCastAndAimHelper.tickStartingState(self);
    }

    static void updateFishingMacroPass(FishingMacroFeature self) {
        FishingLifecycleHelper.tickFindingHotspot(self);
    }

    static Unit handleText(String reason) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.getMacroState() != MacroState.COME_BACK) {
            return Unit.INSTANCE;
        }
        if (Objects.equals(reason, "Not enough mana")) {
            NebulaChatLogger.processText(
                macro.getMacroName(),
                "Not enough mana, waiting " + macro.getNotEnoughManaRetryDelay().intValue() + "s..."
            );
            macro.setFishingMacroAlt(macro.getNotEnoughManaRetryDelay().longValue() * 1000L);
            return Unit.INSTANCE;
        }
        NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Unable to pathfind back to fishing spot.");
        macro.executeFishingMacroNativeAlt(MacroState.POSITION_CENTER, 250L);
        return Unit.INSTANCE;
    }

    static Unit updateFishingMacroPrimary() {
        return FishingCastAndAimHelper.completeTrophyJumpReel();
    }

    static boolean shouldFishingMacroMain(FishingMacroFeature self) {
        return FishingCastAndAimHelper.rightClickThrottled(self);
    }

    static WarpRoute resolveWarpRoute(FishingMacroFeature self) {
        String altText = FishingMacroFeature.conditionPredicate.getAltText();
        if (altText.isEmpty()) {
            return null;
        }
        return new WarpRoute(
            "Fishing Macro Return Back",
            altText,
            FishingMacroFeature.conditionPredicate,
            CollectionsKt.emptyList()
        );
    }

    static void updateFishingMacroSafe(FishingMacroFeature self) {
        if (WardrobeSwapperTask.INSTANCE.isRunning() || LoadoutSwapperTask.INSTANCE.isRunning()) {
            return;
        }
        if (!FishingMacroFeature.currentActive) {
            self.executeFishingMacroNativeAlt(MacroState.POSITION_CENTER, 250L);
            return;
        }
        if (FishingFlarePlacerTask.INSTANCE.shouldFlarePlacerNow()) {
            FishingFlarePlacerTask.INSTANCE.handleDeployableKind(
                FishingFlarePlacerTask.DeployableKind.POWER_ORB, MacroState.ATTACKING
            );
            return;
        }
        FishingMacroFeature.handleFishingMacroFeature(self, MacroState.ATTACKING, null, 2, null);
    }

    static void onReceiveAlt(FishingMacroFeature self, PacketEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRIMSON_ISLE
            || !self.isFishingMode(FishingMode.TROPHY)) {
            return;
        }
        Packet packet = receive.getPacket();
        if (!(packet instanceof ClientboundLevelParticlesPacket particles)) {
            return;
        }
        if (Objects.equals(particles.getParticle().getType(), ParticleTypes.CLOUD)
            && particles.getCount() == 15
            && particles.getMaxSpeed() == 0.05F) {
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> FishingMacroFeature.handleClientboundLevelParticlesPacket(particles)
            );
        }
    }

    static void handleArrivedAt(boolean checkHotspot) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        macro.setText("Arrived at fishing spot");
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        RotationController.INSTANCE.stopTask();
        if (checkHotspot && !PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot()) {
            macro.onHotspotMismatch();
        } else {
            FishingMacroFeature.handleFishingMacroFeature(macro, MacroState.STARTING, null, 2, null);
        }
    }

    static boolean canFishingMacroFeature(
        FishingMacroFeature macro,
        Vec3 vec,
        boolean resetFroggles,
        int mask,
        Object marker
    ) {
        Vec3 resolvedVec = (mask & 1) != 0 ? null : vec;
        boolean resolvedReset = (mask & 2) != 0 || resetFroggles;
        return macro.checkFishingMacroNative(resolvedVec, resolvedReset);
    }

    static boolean isLivingEntity(FishingMacroFeature self, LivingEntity target, CombatStrategy strategy) {
        if (self.getWeaponType() == 1 && SeaCreatureCombatManager.INSTANCE.canLivingEntityNow(target)) {
            return true;
        }
        double range = strategy instanceof MeleeCombatStrategy
            ? SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getSelectedItem())
            : 10.0;
        HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, target.getEyePosition(), null, 2, null),
            range,
            range,
            null,
            false,
            false,
            null,
            240,
            null
        );
        Entity hitEntity = hitResult instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
        return MobHeadTextureUtil.matchesEntityAlt(target, hitEntity);
    }

    static void handleRotation(Rotation aimRotation, BlockPos targetPos) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.getMacroState() != MacroState.DODGING_THUNDER) {
            return;
        }
        if (aimRotation == null
            || RaycastUtil.canEtherwarpToBlockDefault(
                RaycastUtil.INSTANCE, Rotation.COMPANION.getRotationSecondary(), targetPos, null, 0.0F, 12, null
            )) {
            macro.shouldFishingMacroMain();
            macro.setFishingMacroAlt(250L);
        }
    }

    static void updateFishingMacroStrict(FishingMacroFeature self) {
        BlockPos pos = FishingMacroFeature.activeTargetPos;
        if (pos == null || Objects.equals(pos, FishingMacroFeature.targetPos)) {
            return;
        }
        if (WorldUtils.getBlockStateOrCached(pos).isAir()
            && !WorldUtils.getBlockStateOrCached(pos.below()).getFluidState().isEmpty()) {
            FishingMacroFeature.activeTargetPos = pos.below();
        }
    }

    static void handleLivingEntity(LivingEntity target) {
        if (MobHeadTextureUtil.matchesEntity(target)) {
            SeaCreatureCombatManager.INSTANCE.handleLivingEntity(target, DurationKt.toDuration(30, DurationUnit.SECONDS));
        } else {
            SeaCreatureCombatManager.INSTANCE.removeLivingEntity(target);
        }
    }

    static Unit handleTextNow(String error) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.getMacroState() == MacroState.POSITION_CENTER) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Unable to reach the fishing spot: " + error);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.AUTOMATION);
        }
        return Unit.INSTANCE;
    }

    static Unit updateProfit() {
        return FishingSettingsPredicates.updateProfit();
    }

    static void updateFishingMacroAlt() {
        if (CooldownTimer.hasElapsedWithDefaults(FishingMacroFeature.cooldownTimer, false, 1, null)) {
            FishingMacroFeature.timeoutTimer.reset();
            FishingMacroFeature.INSTANCE.shouldFishingMacroMain();
            FishingMacroFeature.INSTANCE.setText("Tapping target");
        }
    }

    static void onFailsafeAlertEvent(FishingMacroFeature self, FailsafeAlertEvent event) {
        if (!event.isCancelled() && event.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
            NebulaChatLogger.logText("Failsafe triggered, going back to the fishing spot soon...");
            FishingMacroFeature.handleFishingMacroFeature(self, MacroState.POSITION_CENTER, null, 2, null);
        }
    }

    static void updateFishingMacroFast() {
        if (FishingMacroFeature.INSTANCE.getMacroState() == MacroState.STARTING) {
            FishingMacroFeature.currentCounter = 0;
            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, MacroState.AWAITING, null, 2, null);
        }
    }

    static void handleFishingMacroFeature(
        FishingMacroFeature macro,
        MacroState state,
        Long delayMs,
        int mask,
        Object marker
    ) {
        macro.executeFishingMacroNativeAlt(state, (mask & 2) != 0 ? null : delayMs);
    }

    static String getTextNow(FishingMacroFeature self) {
        CharSequence lower = self.getMacroState().name().toLowerCase(Locale.getDefault());
        return KotlinStringUtils.joinToString(
            KotlinStdlib.splitStrings(lower, new String[]{"_"}, false, 0, 6),
            " ",
            str -> FishingMacroFeature.formatCharSequence((String) str)
        );
    }

    static void handleLivingEntity(boolean useAbility, boolean lootShare, boolean returnToSpot, LivingEntity target) {
        if (!SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatCached()
            && (!useAbility || !lootShare)
            && !returnToSpot) {
            SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
            SeaCreatureCombatManager.INSTANCE.setLivingEntityNow(target);
        }
    }

    static boolean onFailsafeResume(FishingMacroFeature self) {
        if (self.isFishingMode(FishingMode.HOTSPOT_WORMHOLE)) {
            FishingMacroFeature.activeTargetPos = null;
            FishingMacroFeature.targetPos = null;
        }
        return true;
    }

    static void onDisable(FishingMacroFeature self) {
        self.resetTransientState();
        PredictedHotspotOverlay.INSTANCE.updatePredictedHotspot();
    }

    static void onReturned(FishingMacroFeature self) {
        FishingLifecycleHelper.onReturned(self);
    }

    static void resetTransientState(FishingMacroFeature self) {
        FishingLifecycleHelper.resetTransientState(self);
    }

    static boolean isBusy(FishingMacroFeature self) {
        return FishingLifecycleHelper.isBusy(self, self.getLoadoutSwaps());
    }

    static boolean onEnable(FishingMacroFeature self) {
        return FishingLifecycleHelper.onEnable(self);
    }

    static void executeFishingMacroNative(FishingMacroFeature self, PredictedHotspotOverlay.RadarSignalPacket signal) {
        FishingLifecycleHelper.handleHotspotPredictionResult(self, signal);
    }

    static void executeFishingMacroNative(
        FishingMacroFeature self,
        FishingHotspotPredictor.PredictionResult.Found found,
        PredictedHotspotOverlay.RadarSignalPacket signal
    ) {
        FishingLifecycleHelper.applyFoundHotspot(self, found, signal);
    }

    static void executeFishingMacroNative(FishingMacroFeature self) {
        FishingLifecycleHelper.onHotspotMismatch(self);
    }

    static void onReceiveMessageEvent(FishingMacroFeature self, ReceiveMessageEvent event) {
        FishingLifecycleHelper.onReceiveMessageEvent(self, event);
    }

    static void onPlayerDeathFailsafeEvent(FishingMacroFeature self, PlayerDeathFailsafeEvent event) {
        FishingLifecycleHelper.onPlayerDeathFailsafeEvent(self, event);
    }

    static void executeFishingMacroNativeAlt(FishingMacroFeature self, MacroState newState, Long delayMs) {
        FishingLifecycleHelper.transitionMacroState(self, newState, delayMs, FishingMacroFeature::formatCharSequenceAlt);
    }

    static void executeFishingMacroNativeNow(FishingMacroFeature self) {
        FishingCastAndAimHelper.jumpAndScheduleTrophyReel(self);
    }

    static void executeFishingMacroNativeSafe(FishingMacroFeature self) {
        FishingCastAndAimHelper.reelInBobber(self);
    }

    static boolean checkFishingMacroNative(FishingMacroFeature self, Vec3 vec, boolean resetFroggles) {
        return FishingLifecycleHelper.scheduleNextHotspotSearch(self, vec, resetFroggles);
    }

    static BlockPos getFallDownBlockPos(FishingMacroFeature self) {
        if (Intrinsics.areEqual(self.getFallDownPosX(), 0.0)
            && Intrinsics.areEqual(self.getFallDownPosY(), 0.0)
            && Intrinsics.areEqual(self.getFallDownPosZ(), 0.0)) {
            return null;
        }
        return BlockPos.containing(
            self.getFallDownPosX().doubleValue(),
            self.getFallDownPosY().doubleValue(),
            self.getFallDownPosZ().doubleValue()
        );
    }

    static String getModeDisplayName(FishingMacroFeature self) {
        if (self.isFishingMode(FishingMode.HOTSPOT_WORMHOLE)) {
            return "Hotspot/Wormhole";
        }
        return NebulaRuntime.resolveTextAlt(((FishingMode) FishingMode.getEntries().get(self.getFishingType())).name());
    }

    static void handleBlockPos(FishingMacroFeature self, BlockPos pos, PathfindingEngine.Settings settings) {
        if (FishingSpotFinder.INSTANCE.isSpotFinder()) {
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), null, settings, null, 10, null
            );
        } else {
            PathfindingEngine.handlePathfindingEngineExtra(
                PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), self.getTravelConfig(), settings, null, 8, null
            );
        }
    }

    static boolean isInCriticalAction(FishingMacroFeature self) {
        Set<MacroState> criticalStates = SetsKt.setOf(
            MacroState.STARTING, MacroState.AWAITING, MacroState.WAITING_FOR_ENTITY, MacroState.TAPPING_WITH_ROD
        );
        return criticalStates.contains(self.getMacroState())
            && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.BACKWATER_BAYOU
            && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.LOTUS_ATOLL
            && !self.isFishingMode(FishingMode.HOTSPOT_WORMHOLE)
            && !AutoBaitTask.INSTANCE.isRunning()
            && !AutoLotusEaterTask.INSTANCE.isRunning()
            && !AutoRainTask.INSTANCE.isRunning()
            && !FishingTrashDropTask.INSTANCE.isRunning()
            && !PetSwapperTask.INSTANCE.isRunning()
            && !WaterSubmergeRecoveryTask.INSTANCE.isRunning();
    }
}
