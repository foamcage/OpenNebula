package zip.nebula.client.feature.pelthunter;

import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class PeltStateCoordinator {
    private static final long MILLIS_PER_MINUTE = 60_000L;

    private final PeltHunterFeature feature;
    private final PeltRegionTracker regionTracker;
    private final PeltCombatController combatController;
    private int questAttemptCount;
    private boolean readyToReturnOnIdle;

    public PeltStateCoordinator(
        PeltHunterFeature feature,
        PeltRegionTracker regionTracker,
        PeltCombatController combatController
    ) {
        this.feature = feature;
        this.regionTracker = regionTracker;
        this.combatController = combatController;
    }

    public void resetQuestAttemptCount() {
        this.questAttemptCount = 0;
    }

    public void tickMacro() {
        if (this.feature.isPaused()
            || MinecraftAccessor.getInstance().gui.screen() != null
            || !CooldownTimer.hasElapsedWithDefaults(PeltHunterFeature.timeoutTimer, false, 1, null)
            || !SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
            return;
        }

        String openMenuTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (openMenuTitle != null && openMenuTitle.contains("Moby")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        if (hasLobbySwapTimedOut()) {
            PeltWarpController.INSTANCE.executePeltWarpNative();
            return;
        }

        switch (PeltHunterFeature.macroState) {
            case IDLE -> tickIdle();
            case WARP_TO_DESERT -> executeFastTravel("/warp desert");
            case WARP_TO_GLOWING_MUSHROOM_CAVE -> executeFastTravel("/warp glowing");
            case TRAVEL_TO_TARGET -> tickTravelToTarget();
            case TRAVEL_TO_LOCATION -> tickTravelToLocation();
            case ATTACKING -> tickAttacking();
            case GOING_BACK -> tickGoingBack();
            case GO_TO_TRAPPER -> tickGoToTrapper();
            case CALL_TRAPPER -> tickCallTrapper();
            case GET_QUEST -> tickGetQuest();
        }
    }

    private boolean hasLobbySwapTimedOut() {
        return this.feature.isSwapLobbyOnTimeoutEnabled()
            && PeltHunterFeature.lastTimestamp > 0L
            && !PeltWarpController.INSTANCE.isActive()
            && System.currentTimeMillis() - PeltHunterFeature.lastTimestamp > this.feature.getSwapLobbyTimeoutMinutes() * MILLIS_PER_MINUTE;
    }

    private void transitionState(PeltHunterFeature.MacroState nextState) {
        if (nextState != PeltHunterFeature.macroState) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            FireVeilController.INSTANCE.stopIfRunning();
            RotationController.INSTANCE.stopIfRunning();
            this.regionTracker.clearAwaitingLobbySwap();
        }
        NebulaChatLogger.logText(this.feature.getMacroName(), "State: " + PeltHunterFeature.macroState + " -> " + nextState.name());
        PeltHunterFeature.macroState = nextState;
        long delay = nextState == PeltHunterFeature.MacroState.ATTACKING
            ? DurationKt.toDuration(70, DurationUnit.MILLISECONDS)
            : DurationKt.toDuration(250, DurationUnit.MILLISECONDS);
        PeltHunterFeature.timeoutTimer.rewindByDuration(delay);
    }

    private boolean tryTransitionToAttack() {
        int weaponSlotIndex = this.feature.getWeaponSlotIndex();
        if (!this.combatController.canAttackCurrentAnimal(PeltHunterFeature.macroState, weaponSlotIndex)) {
            return false;
        }
        if (PeltHunterFeature.macroState != PeltHunterFeature.MacroState.ATTACKING) {
            transitionState(PeltHunterFeature.MacroState.ATTACKING);
        }
        return true;
    }

    private void tickIdle() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
            NebulaChatLogger.processTextSecondary(this.feature.getMacroName(), "Not on Farming Island!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this.feature, MacroLifecycleManager.Mode.ERROR);
            return;
        }

        this.regionTracker.refreshSidebarAndTabRegions(false);
        if (tryTransitionToAttack()) {
            return;
        }
        if (this.regionTracker.getTargetRegion() != null) {
            routeToTargetRegion();
        } else if (this.readyToReturnOnIdle) {
            transitionState(PeltHunterFeature.MacroState.GOING_BACK);
        }
    }

    private void executeFastTravel(String command) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        this.feature.setPrimaryActive(true);
        NebulaChatLogger.processTextAlt(command, true);
        PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(5, DurationUnit.SECONDS));
    }

    private void tickTravelToTarget() {
        if (tryTransitionToAttack()) {
            return;
        }
        this.regionTracker.refreshSidebarAndTabRegions(false);
        if (!isMacroActiveInState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET)) {
            return;
        }

        EntityFollowGoal followGoal = this.combatController.getEntityFollowGoal();
        if (followGoal == null) {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
            return;
        }

        startMacroPath(
            followGoal,
            reason -> {
                onTargetPathFailed((String) reason);
                return Unit.INSTANCE;
            },
            () -> onTargetPathCompleted(followGoal)
        );
    }

    private Unit onTargetPathCompleted(EntityFollowGoal followGoal) {
        this.combatController.resetTargetPathFailures();
        if (PeltEspFeature.INSTANCE.getAnimal() != null && !((Animal) followGoal.getEntity()).isRemoved()) {
            tryTransitionToAttack();
        } else {
            this.combatController.clearEntityFollowGoal();
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
        }
        return Unit.INSTANCE;
    }

    private void onTargetPathFailed(String reason) {
        int failures = this.combatController.incrementTargetPathFailures();
        NebulaChatLogger.logText(this.feature.getMacroName(), "Target path failed (" + failures + "/40): " + reason);
        if (failures >= 40) {
            handleRecoverableFailure("Failed to pathfind to the animal too many times! " + reason);
        } else {
            PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
        }
    }

    private void tickTravelToLocation() {
        if (tryTransitionToAttack()) {
            return;
        }
        Animal spotted = PeltEspFeature.INSTANCE.getAnimal();
        if (spotted != null && spotted.isAlive() && !spotted.isRemoved()) {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
            return;
        }

        this.regionTracker.refreshSidebarAndTabRegions(true);
        if (!isMacroActiveInState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION)) {
            return;
        }

        TrapperRegion region = this.regionTracker.getTargetRegion();
        if (region == null) {
            return;
        }
        if (this.regionTracker.isAwaitingLobbySwapAfterRegion()) {
            PeltWarpController.INSTANCE.executePeltWarpNative();
            return;
        }

        BlockPos anchor = this.regionTracker.resolveCurrentAnchor(region);
        BlockPos standPos = this.regionTracker.getOrSelectStandPos(anchor);
        startMacroPath(
            SpatialTargetFactory.fromBlockPos(standPos),
            this::onDestinationPathFailed,
            () -> {
                if (!this.regionTracker.advanceAfterReachingAnchor(anchor, region, this.feature.getMacroName())) {
                    PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(2, DurationUnit.SECONDS));
                }
                return Unit.INSTANCE;
            }
        );
    }

    private void tickAttacking() {
        Animal animal = PeltEspFeature.INSTANCE.getAnimal();
        if (animal == null || (animal.isRemoved() && animal.getRemovalReason() != RemovalReason.KILLED)) {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
            return;
        }

        if (!animal.isAlive()) {
            if (animal.getRemovalReason() == RemovalReason.KILLED) {
                this.regionTracker.refreshSidebarAndTabRegions(false);
                NebulaChatLogger.processTextPrimary(this.feature.getMacroName(), "Lost the entity!");
                FireVeilController.INSTANCE.stopIfRunning();
                transitionState(PeltHunterFeature.MacroState.GOING_BACK);
                PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
            }
            return;
        }

        if (!tryTransitionToAttack()) {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
            return;
        }

        int desiredSlot = this.feature.getWeaponSlotIndex();
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != desiredSlot) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, desiredSlot, "pelthunter-weapon", null, 4, null);
            PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(100, DurationUnit.MILLISECONDS));
            return;
        }

        this.combatController.startEngagement(
            animal,
            () -> FireVeilController.INSTANCE.stopTask(),
            this::onCombatEngagementFailed,
            this::onCombatPathFailed
        );
    }

    private void onCombatEngagementFailed() {
        FireVeilController.INSTANCE.stopTask();
        NebulaChatLogger.processTextSecondary(this.feature.getMacroName(), "Failed to kill the entity!");
        transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
        this.questAttemptCount++;
    }

    private void onCombatPathFailed() {
        int failures = this.combatController.incrementCombatPathFailures();
        FireVeilController.INSTANCE.stopTask();
        transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
        NebulaChatLogger.logText(this.feature.getMacroName(), "Combat path failed (" + failures + ")");
        if (failures >= 20) {
            this.combatController.resetCombatPathFailures();
            NebulaChatLogger.processTextPrimary(this.feature.getMacroName(), "Too many path failures, swapping lobby");
            PeltWarpController.INSTANCE.executePeltWarpNative();
            return;
        }
        startMacroPath(
            this.combatController.getEntityFollowGoal(),
            reason -> {
                onTargetPathFailed((String) reason);
                return Unit.INSTANCE;
            },
            () -> Unit.INSTANCE
        );
    }

    private void tickGoingBack() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        FireVeilController.INSTANCE.stopTask();

        switch (this.feature.getTrapperInteractionMode()) {
            case 0 -> transitionState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
            case 2 -> {
                transitionState(PeltHunterFeature.MacroState.CALL_TRAPPER);
                tickCallTrapper();
            }
            default -> {
                if (!this.feature.getTrapperWarpUnlocked()) {
                    fallbackWalkToTrevor("Trapper warp is not unlocked");
                    return;
                }
                if (MinecraftAccessor.getPlayer().position().distanceTo(PeltHunterFeature.TARGET_POSITION) < 12.0) {
                    transitionState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
                    return;
                }
                this.feature.setPrimaryActive(true);
                NebulaChatLogger.processTextAlt("/warp trapper", true);
                PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(3, DurationUnit.SECONDS));
            }
        }
    }

    private void tickGoToTrapper() {
        if (MinecraftAccessor.getPlayer().getEyePosition().distanceTo(PeltHunterFeature.TARGET_POSITION) < 3.0) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            transitionState(PeltHunterFeature.MacroState.GET_QUEST);
            return;
        }
        startMacroPath(SpatialTargetFactory.fromBlockPos(PeltHunterFeature.ANCHOR_POS), this::onDestinationPathFailed, () -> Unit.INSTANCE);
        NebulaChatLogger.logText(this.feature.getMacroName(), "Going to trapper");
    }

    private void tickCallTrapper() {
        if (this.feature.getTrapperInteractionMode() != 2) {
            transitionState(PeltHunterFeature.MacroState.GOING_BACK);
            return;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"ABIPHONE"}) == null) {
            fallbackWalkToTrevor("No Abiphone in the hotbar");
            return;
        }
        NebulaChatLogger.processTextAlt("/call trevor", true);
        PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(3, DurationUnit.SECONDS));
    }

    private void tickGetQuest() {
        if (this.questAttemptCount > 3) {
            stopMacroAfterQuestFailure();
            return;
        }
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        if (MinecraftAccessor.getPlayer().getEyePosition().distanceTo(PeltHunterFeature.TARGET_POSITION) >= 3.0) {
            retryWalkToTrapper();
            return;
        }

        Player trevorNpc = PeltRegionTracker.findNearestTrevorNpc(PeltHunterFeature.TARGET_POSITION);
        RotationTarget aimTarget = trevorNpc != null
            ? new EntityAim(trevorNpc, 0.85, MinecraftAccessor.getPlayer().entityInteractionRange())
            : new PositionAim(PeltHunterFeature.TARGET_POSITION);
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            aimTarget,
            new AimSettings(
                0.5,
                true,
                false,
                () -> {
                    if (PeltHunterFeature.macroState == PeltHunterFeature.MacroState.GET_QUEST) {
                        retryWalkToTrapper();
                    }
                },
                this::interactWithTrevorNpc
            ),
            false,
            4,
            null
        );
    }

    private void stopMacroAfterQuestFailure() {
        String reason = "Failed to get the quest, stopping the macro.";
        NebulaChatLogger.processTextSecondary(this.feature.getMacroName(), reason);
        if (this.feature.shouldSendFailureNotifications() && !MinecraftAccessor.getInstance().isWindowActive()) {
            DesktopNotificationService.INSTANCE.processText(this.feature.getMacroName(), reason);
            JsonObjectBuilder payload = new JsonObjectBuilder();
            JsonElementBuildersKt.put(payload, "reason", reason);
            NebulaTelemetryClient.INSTANCE.sendTelemetryPayload("PELT_MACRO_FAILURE", payload.build());
        }
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this.feature, MacroLifecycleManager.Mode.ERROR);
    }

    private void interactWithTrevorNpc() {
        if (this.feature.getPeltHunter() != null) {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            Entity hitEntity = hitResult instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
            if (hitEntity instanceof RemotePlayer hitPlayer && MobHeadTextureUtil.matchesPlayerPrimary(hitPlayer)) {
                NebulaChatLogger.processTextPrimary(this.feature.getMacroName(), "Entity in front while getting quest, swapping lobby.");
                PeltWarpController.INSTANCE.executePeltWarpNative();
                return;
            }
        }
        InputController.INSTANCE.leftClick();
        PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(2500, DurationUnit.MILLISECONDS));
        this.questAttemptCount = 0;
    }

    private void retryWalkToTrapper() {
        transitionState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
        this.questAttemptCount++;
        PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
    }

    public void startMacroPath(SpatialTarget target, Function1 onError, Function0 onComplete) {
        PeltHunterFeature.MacroState expectedState = PeltHunterFeature.macroState;
        long timeout = DurationKt.toDuration(5, DurationUnit.SECONDS);
        Runnable completionTask = () -> {
            if (isMacroActiveInState(expectedState)) {
                onComplete.invoke();
            }
        };
        Function1 failureHandler = reason -> {
            if (isMacroActiveInState(expectedState)) {
                onError.invoke(reason);
            }
            return Unit.INSTANCE;
        };
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            target,
            this.feature.getTravelConfig(),
            new PathfindingEngine.Settings(completionTask, failureHandler, timeout),
            null,
            8,
            null
        );
    }

    public boolean isMacroActiveInState(PeltHunterFeature.MacroState expectedState) {
        return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this.feature)
            && PeltHunterFeature.macroState == expectedState
            && !this.feature.isPaused()
            && !PeltWarpController.INSTANCE.isActive();
    }

    private Unit onDestinationPathFailed(Object reason) {
        handleRecoverableFailure("Failed to reach the destination: " + reason);
        return Unit.INSTANCE;
    }

    private void handleRecoverableFailure(String reason) {
        NebulaChatLogger.processTextSecondary(this.feature.getMacroName(), reason);
        if (this.feature.shouldSendFailureNotifications() && !MinecraftAccessor.getInstance().isWindowActive()) {
            DesktopNotificationService.INSTANCE.processText(this.feature.getMacroName(), reason);
        }
        if (this.feature.getTargetFailureActionMode() == 0) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this.feature, MacroLifecycleManager.Mode.ERROR);
        } else {
            PeltWarpController.INSTANCE.executePeltWarpNative();
        }
    }

    private void fallbackWalkToTrevor(String reason) {
        NebulaChatLogger.processTextPrimary(this.feature.getMacroName(), reason + ", walking to Trevor.");
        this.feature.setTrapperInteractionMode(0);
        this.feature.setPrimaryActive(false);
        transitionState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
    }

    public void handleChatReceive(ChatEvent.Receive receive) {
        if (MinecraftAccessor.getPlayer() == null || MinecraftAccessor.getLevel() == null) {
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
            return;
        }

        String rawText = receive.getMessage().getString();
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(rawText)).toString();
        if (PeltHunterFeature.macroState == PeltHunterFeature.MacroState.CALL_TRAPPER && handleCallTrapperChat(message)) {
            return;
        }
        if (message.startsWith("[NPC] Trevor: You can find your")) {
            startNewAnimalHunt(message, rawText);
        }
        if (message.startsWith("[NPC] Trevor: You already have a mob spawned")) {
            this.regionTracker.refreshSidebarAndTabRegions(PeltHunterFeature.macroState == PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
            advanceToTargetOrLocation();
            return;
        }
        if (message.startsWith("[NPC] Trevor: Try coming back in")) {
            waitForTrapperCooldown(message);
            this.questAttemptCount = 0;
            return;
        }
        if (message.startsWith("The animal sent you flying!") && handleAnimalKnockback()) {
            return;
        }
        handleWarpFeedbackChat(message);
    }

    private boolean handleCallTrapperChat(String message) {
        if (Objects.equals(message, "Unknown Abiphone Contact!")
            || Objects.equals(message, "You have not added this Contact to your Abiphone!")) {
            fallbackWalkToTrevor("Trevor is not an available Abiphone contact");
            return true;
        }
        if (message.startsWith("\u2706 RING...") || message.startsWith("[NPC] Trevor:")) {
            PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(10, DurationUnit.SECONDS));
        }
        return false;
    }

    private void startNewAnimalHunt(String strippedMessage, String rawMessage) {
        this.readyToReturnOnIdle = false;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        FireVeilController.INSTANCE.stopTask();
        this.combatController.resetCountersAndGoal();
        this.regionTracker.resetForNewAnimal();
        this.questAttemptCount = 0;
        if (this.feature.isSwapLobbyOnTimeoutEnabled()) {
            this.feature.setLastTimestamp(System.currentTimeMillis());
        }

        TrapperRegion matchedRegion = TrapperRegion.findInText(strippedMessage);
        if (matchedRegion != null) {
            this.regionTracker.setTargetRegion(matchedRegion, PeltHunterFeature.macroState == PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
            NebulaChatLogger.logText(this.feature.getMacroName(), "Found location: " + matchedRegion.getLabel());
        }

        for (PeltRarity rarity : (Iterable<PeltRarity>) PeltRarity.getEntries()) {
            if (rawMessage.contains(rarity.getLabel() + "\u00a7l" + rarity.name())) {
                PeltEspFeature.peltRarity = rarity;
                NebulaChatLogger.logText(this.feature.getMacroName(), "Found " + rarity.name() + " animal");
                break;
            }
        }
        routeToTargetRegion();
    }

    private void routeToTargetRegion() {
        TrapperRegion target = this.regionTracker.getTargetRegion();
        TrapperRegion current = this.regionTracker.getCurrentSidebarRegion();
        if (target == TrapperRegion.DESERT_SETTLEMENT && current != TrapperRegion.DESERT_SETTLEMENT && this.feature.getDesertWarpUnlocked()) {
            warpToDesertOrFallback();
            return;
        }
        if (target == TrapperRegion.GLOWING_MUSHROOM_CAVE && current != TrapperRegion.GLOWING_MUSHROOM_CAVE) {
            warpToGlowingCaveOrFallback();
            return;
        }
        if (target == TrapperRegion.OASIS && current != TrapperRegion.DESERT_SETTLEMENT && current != TrapperRegion.OASIS) {
            warpToDesertOrFallback();
            return;
        }
        advanceToTargetOrLocation();
    }

    private void warpToDesertOrFallback() {
        if (this.feature.getDesertWarpUnlocked()) {
            transitionState(PeltHunterFeature.MacroState.WARP_TO_DESERT);
        } else {
            advanceToTargetOrLocation();
        }
    }

    private void warpToGlowingCaveOrFallback() {
        if (this.feature.getGlowingMushroomCaveWarpUnlocked()) {
            transitionState(PeltHunterFeature.MacroState.WARP_TO_GLOWING_MUSHROOM_CAVE);
        } else {
            advanceToTargetOrLocation();
        }
    }

    private void advanceToTargetOrLocation() {
        if (PeltEspFeature.INSTANCE.getAnimal() != null) {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
        } else if (this.regionTracker.getTargetRegion() != null) {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
        }
    }

    private void waitForTrapperCooldown(String message) {
        try {
            int rawSeconds = Integer.parseInt(new Regex("[^0-9]").replace(message, ""));
            int subtract = PeltHunterFeature.macroState == PeltHunterFeature.MacroState.CALL_TRAPPER ? 2 : 0;
            int adjustedSeconds = RangesKt.coerceAtLeast(rawSeconds - subtract, 0);
            transitionState(PeltHunterFeature.MacroState.GOING_BACK);
            PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(adjustedSeconds, DurationUnit.SECONDS));
            NebulaChatLogger.logText(this.feature.getMacroName(), "Waiting for " + adjustedSeconds + " seconds");
        } catch (NumberFormatException ex) {
            NebulaChatLogger.processTextPrimary(this.feature.getMacroName(), "Failed to parse time, I'll just wait 10 seconds...");
            PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(10, DurationUnit.SECONDS));
        }
    }

    private boolean handleAnimalKnockback() {
        if (this.combatController.incrementKnockbackCount() > this.feature.getMaxHuntingAttemptsCount()) {
            handleRecoverableFailure("You were knocked by the animal too many times!");
            return true;
        }
        return false;
    }

    private void handleWarpFeedbackChat(String message) {
        boolean isWarping = message.startsWith("Warping...");
        boolean notUnlocked = message.startsWith("You haven't unlocked this fast travel destination!");
        if (!isWarping && !notUnlocked) {
            return;
        }

        switch (PeltHunterFeature.macroState) {
            case GOING_BACK -> {
                if (isWarping) {
                    this.feature.setPrimaryActive(false);
                    transitionState(PeltHunterFeature.MacroState.GO_TO_TRAPPER);
                    PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
                } else {
                    this.feature.setTrapperWarpUnlocked(false);
                    fallbackWalkToTrevor("Trapper warp is not unlocked");
                }
            }
            case WARP_TO_DESERT -> {
                if (isWarping) {
                    completeHuntingWarp();
                } else {
                    warpToDesertOrFallback();
                }
            }
            case WARP_TO_GLOWING_MUSHROOM_CAVE -> {
                if (isWarping) {
                    completeHuntingWarp();
                } else {
                    this.feature.setGlowingMushroomCaveWarpUnlocked(false);
                    warpToGlowingCaveOrFallback();
                }
            }
            default -> {
            }
        }
    }

    private void completeHuntingWarp() {
        this.feature.setPrimaryActive(false);
        if (PeltEspFeature.INSTANCE.getAnimal() != null) {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_TARGET);
        } else {
            transitionState(PeltHunterFeature.MacroState.TRAVEL_TO_LOCATION);
        }
        PeltHunterFeature.timeoutTimer.rewindByDuration(DurationKt.toDuration(1337, DurationUnit.MILLISECONDS));
    }
}
