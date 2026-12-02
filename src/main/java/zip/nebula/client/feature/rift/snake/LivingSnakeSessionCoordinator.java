package zip.nebula.client.feature.rift.snake;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature.LivingCaveTravelHandler;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature.PartnerConfigBinding;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature.SnakeDuoRole;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature.SnakeMacroMode;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
import zip.nebula.client.feature.rift.bacte.AutonullCombatHandler;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class LivingSnakeSessionCoordinator {
    public static final long PARTNER_GRACE_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
    public static final long PARTNER_SOLO_BUSY_TIMEOUT = DurationKt.toDuration(60, DurationUnit.SECONDS);

    private LivingSnakeSessionCoordinator() {
    }

    public static boolean validateEnableRequirements(LivingMetalSnakeMacroFeature macro, String pickaxeId, boolean hasPungi) {
        boolean duoMode = macro.isSnakeMacro();
        SnakeDuoRole role = macro.getSnakeDuoRole();
        if ((!duoMode || role == SnakeDuoRole.MINER) && pickaxeId == null) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "You need a Rift pickaxe in your inventory.");
            return false;
        }
        if ((!duoMode || role == SnakeDuoRole.SLEEPER) && !hasPungi) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "You need a Frozen Water Pungi in your inventory.");
            return false;
        }
        if (!duoMode && !LivingSnakeTools.INSTANCE.hasText(pickaxeId)) {
            NebulaChatLogger.processTextSecondary(
                macro.getMacroName(),
                "The Anti-Sentient Pickaxe breaks heads too slowly to play alone. Use a Self-Recursive Pickaxe, or play Duo."
            );
            return false;
        }
        return true;
    }

    public static List<PartnerConfigBinding> collectMissingHotbarBindings(
        LivingMetalSnakeMacroFeature macro,
        boolean canFallbackSolo
    ) {
        List<PartnerConfigBinding> bindings = new ArrayList<>();
        String pickaxeId = LivingSnakeTools.INSTANCE.getText();
        if (pickaxeId != null && !LivingSnakeTools.INSTANCE.canText(pickaxeId)) {
            boolean required = !macro.isSnakeMacro() || macro.getSnakeDuoRole() == SnakeDuoRole.MINER;
            bindings.add(new PartnerConfigBinding(
                "Rift pickaxe",
                required,
                stack -> Objects.equals(SkyBlockItemUtils.resolveText((ItemStack) stack), pickaxeId)
            ));
        }
        if (LivingSnakeTools.INSTANCE.shouldSnakeTools() && LivingSnakeTools.INSTANCE.getSnakeTools() == null) {
            boolean required = !macro.isSnakeMacro() || macro.getSnakeDuoRole() == SnakeDuoRole.SLEEPER;
            bindings.add(new PartnerConfigBinding(
                "Frozen Water Pungi",
                required,
                stack -> LivingSnakeTools.INSTANCE.canItemStack((ItemStack) stack)
            ));
        }
        if (!canFallbackSolo) {
            bindings.removeIf(binding -> !binding.isActive());
        }
        return bindings;
    }

    public static List<Integer> findFreeHotbarSlots() {
        List<Integer> freeSlots = new ArrayList<>();
        var inventory = MinecraftAccessor.getPlayer().getInventory();
        for (int slot = 0; slot <= 7; slot++) {
            if (inventory.getItem(slot).isEmpty()) {
                freeSlots.add(slot);
            }
        }
        return freeSlots;
    }

    public static void dispatchHotbarPreparation(
        LivingMetalSnakeMacroFeature macro,
        List<PartnerConfigBinding> bindings,
        List<Integer> freeSlots,
        boolean[] soloCapableFlag,
        Runnable onReadyCallback
    ) {
        List<PartnerConfigBinding> requiredOnly = new ArrayList<>();
        for (PartnerConfigBinding binding : bindings) {
            if (binding.isActive()) {
                requiredOnly.add(binding);
            }
        }
        if (freeSlots.size() < requiredOnly.size()) {
            String missingNames = joinBindingLabels(requiredOnly);
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Free a hotbar slot for the " + missingNames + ".");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        List<PartnerConfigBinding> prioritized = CollectionsKt.take(
            CollectionsKt.sortedWith(bindings, (Comparator<PartnerConfigBinding>) (a, b) -> ComparisonsKt.compareValues(b.isActive(), a.isActive())),
            freeSlots.size()
        );
        List<PartnerConfigBinding> dropped = CollectionsKt.minus(bindings, CollectionsKt.toSet(prioritized));
        if (!dropped.isEmpty()) {
            soloCapableFlag[0] = false;
            NebulaChatLogger.processTextPrimary(
                macro.getMacroName(),
                "No free hotbar slot for the " + joinBindingLabels(dropped) + ", so you won't go on alone when your partner is gone."
            );
        }
        if (prioritized.isEmpty()) {
            onReadyCallback.run();
            return;
        }
        scheduleHotbarMoves(prioritized, freeSlots, soloCapableFlag);
    }

    private static void scheduleHotbarMoves(
        List<PartnerConfigBinding> prioritized,
        List<Integer> freeSlots,
        boolean[] soloCapableFlag
    ) {
        LivingMetalSnakeMacroFeature.INSTANCE.enterPreparingState();
        IntRef remaining = new IntRef();
        remaining.element = prioritized.size();
        for (int i = 0; i < prioritized.size(); i++) {
            PartnerConfigBinding binding = prioritized.get(i);
            int targetSlot = freeSlots.get(i);
            InventoryTaskManager.invokeWithDefaults(
                InventoryTaskManager.INSTANCE,
                new InventoryTaskManager.Contract.ActionEntry(binding.getHandlerCallback()),
                targetSlot,
                0,
                false,
                (Function1<Object, Object>) ok -> {
                    LivingMetalSnakeMacroFeature.handlePartnerConfigBinding(binding, remaining, (Boolean) ok);
                    soloCapableFlag[0] = LivingMetalSnakeMacroFeature.active;
                    return Unit.INSTANCE;
                },
                12,
                null
            );
        }
    }

    private static String joinBindingLabels(List<PartnerConfigBinding> bindings) {
        return KotlinStringUtils.joinToString(
            bindings,
            " and ",
            (Function1<Object, CharSequence>) b -> ((PartnerConfigBinding) b).getLabel()
        );
    }

    public static void tickWorkingSession(LivingMetalSnakeMacroFeature macro, int partnerTimeoutMinutes) {
        pollHeartInventoryCount(macro);
        if (macro.isSnakeMacro() && checkConflictingPartnerRole(macro)) {
            return;
        }
        if (AutonullCombatHandler.INSTANCE.isAutonullCombat()) {
            if (LivingMetalSnakeMacroFeature.livingSnakeStrategy != null) {
                stopStrategyAndInputs();
            }
            return;
        }
        SnakeMacroMode desiredMode = resolveDesiredMacroMode(macro);
        boolean canSwitch = LivingMetalSnakeMacroFeature.livingSnakeStrategy == null
            || !LivingMetalSnakeMacroFeature.livingSnakeStrategy.hasActiveSnake()
            || LivingMetalSnakeMacroFeature.soloForNow == SnakeMacroMode.DUO;
        if (desiredMode != LivingMetalSnakeMacroFeature.soloForNow && canSwitch) {
            switchMacroMode(macro, desiredMode);
        }
        if (LivingMetalSnakeMacroFeature.soloForNow == SnakeMacroMode.WAIT) {
            checkMissingPartnerTimeout(macro, partnerTimeoutMinutes);
            return;
        }
        if (LivingMetalSnakeMacroFeature.livingSnakeStrategy == null) {
            LivingMetalSnakeMacroFeature.livingSnakeStrategy = createStrategy(
                LivingMetalSnakeMacroFeature.soloForNow,
                macro.getSnakeDuoRole(),
                null
            );
            if (LivingMetalSnakeMacroFeature.livingSnakeStrategy == null) {
                return;
            }
        }
        LivingMetalSnakeMacroFeature.livingSnakeStrategy.tick();
    }

    private static void pollHeartInventoryCount(LivingMetalSnakeMacroFeature macro) {
        int carriedHearts = LivingSnakeTools.INSTANCE.getSnakeToolsSafe();
        int previous = LivingMetalSnakeMacroFeature.selectedIndex;
        if (previous >= 0 && previous < carriedHearts) {
            int delta = carriedHearts - previous;
            LivingMetalSnakeMacroFeature.heartsStat.applyDistance(delta);
            NebulaChatLogger.logText(macro.getMacroName(), "+" + delta + " Living Metal Heart (" + carriedHearts + " carried)");
            if (LivingMetalSnakeMacroFeature.livingSnakeStrategy != null) {
                LivingMetalSnakeMacroFeature.livingSnakeStrategy.onMetalHeartCollected();
            }
        }
        LivingMetalSnakeMacroFeature.selectedIndex = carriedHearts;
    }

    private static SnakeMacroMode resolveDesiredMacroMode(LivingMetalSnakeMacroFeature macro) {
        if (!macro.isSnakeMacro()) {
            return SnakeMacroMode.SOLO;
        }
        SnakeMessage partnerState = SnakeDuoLinkClient.INSTANCE.getUiState();
        if (partnerState != null && isPartnerReadyInSameCave(macro, partnerState)) {
            return resolveModeWithReadyPartner(partnerState);
        }
        LivingMetalSnakeMacroFeature.currentLastMarkedAt = null;
        LivingMetalSnakeMacroFeature.lastMarkedAt = ensureMarkedNow(LivingMetalSnakeMacroFeature.lastMarkedAt);
        boolean withinGrace = !SnakeDuoLinkClient.INSTANCE.isPrimaryActive()
            && KotlinStdlib.durationCompare(
                KotlinStdlib.timeMarkElapsedNow(LivingMetalSnakeMacroFeature.lastMarkedAt),
                PARTNER_GRACE_DURATION
            ) < 0;
        if (withinGrace) {
            return LivingMetalSnakeMacroFeature.soloForNow;
        }
        return LivingMetalSnakeMacroFeature.active ? SnakeMacroMode.SOLO : SnakeMacroMode.WAIT;
    }

    private static SnakeMacroMode resolveModeWithReadyPartner(SnakeMessage partnerState) {
        LivingMetalSnakeMacroFeature.lastMarkedAt = null;
        if (!Objects.equals(partnerState.getMode(), SnakeMacroMode.SOLO.getLabel()) || !partnerState.isBusy()) {
            LivingMetalSnakeMacroFeature.currentLastMarkedAt = null;
            return SnakeMacroMode.DUO;
        }
        LivingSnakeStrategy currentStrategy = LivingMetalSnakeMacroFeature.livingSnakeStrategy;
        if (LivingMetalSnakeMacroFeature.soloForNow == SnakeMacroMode.SOLO
            && currentStrategy != null
            && currentStrategy.hasActiveSnake()) {
            return SnakeMacroMode.SOLO;
        }
        LivingMetalSnakeMacroFeature.currentLastMarkedAt = ensureMarkedNow(LivingMetalSnakeMacroFeature.currentLastMarkedAt);
        boolean busyExpired = KotlinStdlib.durationCompare(
            KotlinStdlib.timeMarkElapsedNow(LivingMetalSnakeMacroFeature.currentLastMarkedAt),
            PARTNER_SOLO_BUSY_TIMEOUT
        ) >= 0;
        return busyExpired && LivingMetalSnakeMacroFeature.active ? SnakeMacroMode.SOLO : SnakeMacroMode.WAIT;
    }

    private static void switchMacroMode(LivingMetalSnakeMacroFeature macro, SnakeMacroMode nextMode) {
        LivingMetalSnakeTracker takeover = resolveTakeoverSnake(nextMode);
        String partnerLabel = SnakeDuoLinkClient.INSTANCE.getLabel();
        String suffix = takeover != null ? ", taking over the snake at " + takeover.getBlockPos().toShortString() : "";
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Mode " + LivingMetalSnakeMacroFeature.soloForNow.getLabel() + " -> " + nextMode.getLabel() + suffix
        );
        logModeTransitionChat(macro, nextMode, partnerLabel);
        if (LivingMetalSnakeMacroFeature.livingSnakeStrategy != null) {
            LivingMetalSnakeMacroFeature.livingSnakeStrategy.reset();
        }
        LivingMetalSnakeMacroFeature.soloForNow = nextMode;
        LivingMetalSnakeMacroFeature.activeLastMarkedAt = null;
        LivingMetalSnakeMacroFeature.livingSnakeStrategy = createStrategy(nextMode, macro.getSnakeDuoRole(), takeover);
    }

    private static LivingMetalSnakeTracker resolveTakeoverSnake(SnakeMacroMode nextMode) {
        LivingSnakeStrategy strategy = LivingMetalSnakeMacroFeature.livingSnakeStrategy;
        if (strategy == null || LivingMetalSnakeMacroFeature.soloForNow != SnakeMacroMode.DUO || nextMode != SnakeMacroMode.SOLO) {
            return null;
        }
        return strategy.getActiveSnake();
    }

    private static void logModeTransitionChat(
        LivingMetalSnakeMacroFeature macro,
        SnakeMacroMode nextMode,
        String partnerLabel
    ) {
        if (nextMode == SnakeMacroMode.DUO) {
            NebulaChatLogger.processTextAlternate(
                macro.getMacroName(),
                "Working with " + partnerLabel + " as the " + macro.getSnakeDuoRole().getActiveLabel() + "."
            );
        } else if (nextMode == SnakeMacroMode.SOLO && macro.isSnakeMacro()) {
            NebulaChatLogger.processTextPrimary(
                macro.getMacroName(),
                partnerLabel + " can't work with you right now, going on alone."
            );
        } else if (nextMode == SnakeMacroMode.WAIT && LivingMetalSnakeMacroFeature.lastMarkedAt != null) {
            NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Waiting for " + partnerLabel + ".");
        }
    }

    private static void checkMissingPartnerTimeout(LivingMetalSnakeMacroFeature macro, int timeoutMinutes) {
        if (LivingMetalSnakeMacroFeature.lastMarkedAt == null) {
            LivingMetalSnakeMacroFeature.activeLastMarkedAt = null;
            return;
        }
        LivingMetalSnakeMacroFeature.activeLastMarkedAt = ensureMarkedNow(LivingMetalSnakeMacroFeature.activeLastMarkedAt);
        long limit = DurationKt.toDuration(timeoutMinutes, DurationUnit.MINUTES);
        if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(LivingMetalSnakeMacroFeature.activeLastMarkedAt), limit) >= 0) {
            NebulaChatLogger.processTextSecondary(
                macro.getMacroName(),
                SnakeDuoLinkClient.INSTANCE.getLabel() + " didn't come back within " + timeoutMinutes + " min, and you can't go on alone."
            );
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.AUTOMATION);
        }
    }

    public static void stopStrategyAndInputs() {
        if (LivingMetalSnakeMacroFeature.livingSnakeStrategy != null) {
            LivingMetalSnakeMacroFeature.livingSnakeStrategy.reset();
        }
        LivingMetalSnakeMacroFeature.livingSnakeStrategy = null;
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
    }

    public static void renderActiveSnake(Render3DEvent event, Color headColor, Color bodyColor) {
        LivingSnakeStrategy strategy = LivingMetalSnakeMacroFeature.livingSnakeStrategy;
        if (strategy == null) {
            return;
        }
        LivingMetalSnakeTracker tracker = strategy.getActiveSnake();
        if (tracker == null) {
            return;
        }
        for (Object rawPos : tracker.getItems()) {
            BlockPos pos = (BlockPos) rawPos;
            Color color = Objects.equals(pos, tracker.getBlockPos()) ? headColor : bodyColor;
            WorldRender3D.INSTANCE.handleRenderDEvent(
                event,
                new AABB(pos),
                ColorUtil.withAlpha(color, 30),
                ColorUtil.withAlpha(color, 170),
                2.0,
                false,
                false
            );
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void startLivingCaveTravel(LivingCaveTravelHandler handler, Function0 action, Function1 callback) {
        if (LivingMetalSnakeMacroFeature.INSTANCE.shouldSnakeMacroFast()) {
            action.invoke();
            return;
        }
        boolean inStillnessZone = RiftModule.INSTANCE.getRiftZone() == RiftZone.LivingStillness;
        boolean onStillnessFloor = LivingCaveZoneCache.INSTANCE.isPlayerStandingInZone(LivingMetalZone.STILLNESS);
        if (!inStillnessZone && !onStillnessFloor) {
            handler.riftTravelHelper.start(action, callback);
            return;
        }
        NebulaChatLogger.logText(
            LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(),
            "In the Living Stillness (scoreboard area \""
                + RiftModule.INSTANCE.getRiftZone().getLabel()
                + "\", on its floor "
                + onStillnessFloor
                + "), climbing out by the launch pad"
        );
        handler.active = true;
        TickSchedulerUtils.repeatWhile(
            TickScheduler.COMPANION.getPreTickScheduler(),
            (Function0<Boolean>) () -> LivingCaveTravelHandler.canLivingCaveTravelHandler(handler),
            (Function0<Object>) () -> LivingCaveTravelHandler.handleLivingCaveTravelHandler(handler, action, callback)
        );
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Unit tickLivingCaveTravel(LivingCaveTravelHandler handler, Function0 action, Function1 callback) {
        switch (handler.livingCaveHelper.resolveCAVEEnum(LivingMetalZone.CAVE)) {
            case GOING -> {
            }
            case THERE -> {
                handler.active = false;
                action.invoke();
            }
            case FAILED -> {
                handler.active = false;
                callback.invoke("Couldn't get up from the Living Stillness");
            }
            default -> throw new NoWhenBranchMatchedException();
        }
        return Unit.INSTANCE;
    }

    public static boolean checkConflictingPartnerRole(LivingMetalSnakeMacroFeature macro) {
        SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
        if (uiState == null || !SnakeDuoLinkClient.INSTANCE.hasLinkClient()) {
            return false;
        }
        SnakeDuoRole ownRole = macro.getSnakeDuoRole();
        if (!Objects.equals(uiState.getRole(), ownRole.getLabel())) {
            return false;
        }
        NebulaChatLogger.processTextSecondary(
            macro.getMacroName(),
            "You and " + SnakeDuoLinkClient.INSTANCE.getLabel()
                + " are both the " + ownRole.getActiveLabel()
                + ". One of you has to be the " + ownRole.getSnakeDuoRole().getActiveLabel() + "."
        );
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
        return true;
    }

    public static boolean isPartnerReadyInSameCave(LivingMetalSnakeMacroFeature macro, SnakeMessage message) {
        if (!SnakeDuoLinkClient.INSTANCE.hasLinkClient() || !message.isReady() || !message.isInCave()) {
            return false;
        }
        String expectedPartnerRole = macro.getSnakeDuoRole().getSnakeDuoRole().getLabel();
        if (!Objects.equals(message.getRole(), expectedPartnerRole)) {
            return false;
        }
        String server = message.getServer();
        return !server.isEmpty() && Objects.equals(server, SkyBlockProfileTracker.INSTANCE.getTEXT());
    }

    public static TimeMark ensureMarkedNow(TimeMark existing) {
        if (existing != null) {
            return existing;
        }
        ValueTimeMark mark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        return KotlinStdlib.valueTimeMarkBox(KotlinStdlib.valueTimeMarkUnbox(mark));
    }

    public static SnakeMessage buildUiState(
        LivingMetalSnakeMacroFeature macro,
        SnakeMacroMode currentMode,
        LivingSnakeStrategy strategy
    ) {
        boolean inDuo = currentMode == SnakeMacroMode.DUO;
        SnakeSleeperStrategy sleeper = inDuo && strategy instanceof SnakeSleeperStrategy s ? s : null;
        SnakeMinerStrategy miner = inDuo && strategy instanceof SnakeMinerStrategy m ? m : null;
        List<?> calmedBlocks = extractSleeperSnakeBlocks(sleeper);
        List<Integer> targetPosCoords = extractBlockCoords(miner != null ? miner.getBlockPosNow() : null);
        List<Integer> miningPosCoords = extractBlockCoords(miner != null ? miner.getBlockPos() : null);
        return new SnakeMessage(
            "state",
            macro.getSnakeDuoRole().getLabel(),
            SkyBlockProfileTracker.INSTANCE.getTEXT(),
            SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT,
            macro.shouldSnakeMacroFast(),
            macro.shouldSnakeMacroCached(),
            currentMode.getLabel(),
            strategy != null && strategy.hasActiveSnake(),
            sleeper != null && sleeper.isActive(),
            calmedBlocks,
            miner != null && miner.isCurrentActive(),
            targetPosCoords,
            miningPosCoords
        );
    }

    private static List<?> extractSleeperSnakeBlocks(SnakeSleeperStrategy sleeper) {
        if (sleeper == null) {
            return Collections.emptyList();
        }
        LivingMetalSnakeTracker tracker = sleeper.getActiveSnake();
        if (tracker == null || tracker.getItems() == null) {
            return Collections.emptyList();
        }
        List<?> resolved = SnakeMessage.COMPANION.resolveItems(tracker.getItems());
        return resolved != null ? resolved : Collections.emptyList();
    }

    private static List<Integer> extractBlockCoords(BlockPos pos) {
        if (pos == null) {
            return Collections.emptyList();
        }
        return List.of(pos.getX(), pos.getY(), pos.getZ());
    }

    public static LivingSnakeStrategy createStrategy(
        SnakeMacroMode mode,
        SnakeDuoRole role,
        LivingMetalSnakeTracker takeoverTracker
    ) {
        return switch (mode) {
            case DUO -> role == SnakeDuoRole.MINER ? new SnakeMinerStrategy() : new SnakeSleeperStrategy();
            case SOLO -> new SnakeSoloStrategy(takeoverTracker);
            case WAIT -> null;
        };
    }
}
