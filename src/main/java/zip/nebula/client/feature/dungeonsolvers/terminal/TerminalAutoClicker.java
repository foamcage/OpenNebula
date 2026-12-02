package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.ContainerInput;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.misc.duel.MelodyState;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class TerminalAutoClicker {
    public final List<Skip> generation = new ArrayList<>();
    public final Map<Integer, Long> slot = new LinkedHashMap<>();
    public final CooldownTimer tick = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
    public boolean active;

    public final void handleTerminalSession(TerminalStateTracker terminalStateTracker, TerminalSolution terminalSolution) {
        MelodyState melody = terminalSolution.getMelody();
        if (melody != null) {
            int row = melody.getRow();
            CollectionsKt.removeAll(
                this.slot.keySet(),
                (Function1) number -> TerminalAutoClicker.canAutoClicker(row, KotlinReflectBridge.unboxInt(number))
            );
        }
    }

    public final boolean isActive() {
        return this.active;
    }

    public static final boolean canEntry(long nowMs, Map.Entry entry) {
        return nowMs - ((Number) entry.getValue()).longValue() >= TerminalSolverFeature.INSTANCE.getTimeout().longValue();
    }

    public final void handleTerminalSession(
        TerminalStateTracker terminalStateTracker,
        TerminalAction terminalAction,
        ContainerInput containerInput
    ) {
        if (!this.isTerminalSession(terminalStateTracker) || TerminalSolverFeature.INSTANCE.matchesTerminalSession(terminalStateTracker)) {
            return;
        }
        if (containerInput != ContainerInput.PICKUP
            && containerInput != ContainerInput.CLONE
            && containerInput != ContainerInput.THROW) {
            return;
        }

        TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
        if (!terminalSolution.isValid() || !terminalSolution.getBoardSlots().contains(terminalAction.getSlot())) {
            return;
        }

        int button = terminalAction.getButton();
        if (button < 0 || button >= 3) {
            return;
        }

        boolean validAction = TerminalPuzzleSolver.INSTANCE.canFloorSevenTerminalType(
            terminalStateTracker.getTerminalType(),
            terminalSolution,
            terminalAction
        );
        boolean allowWrongClick = !TerminalSolverFeature.INSTANCE.getBlockWrong()
            && terminalStateTracker.getTerminalType() != FloorSevenTerminalType.RUBIX;
        if (!validAction && !allowWrongClick) {
            return;
        }

        boolean alreadyPending = hasPendingClickOnSlot(terminalStateTracker, terminalAction.getSlot());
        if (alreadyPending && (!TerminalSolverFeature.INSTANCE.getPrediction() || !validAction)) {
            return;
        }

        if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY
            && !isValidMelodyButtonSlot(terminalStateTracker.getServerBoard(), terminalAction.getSlot())) {
            return;
        }

        this.canTerminalSession(terminalStateTracker, terminalAction, validAction);
    }

    private static boolean hasPendingClickOnSlot(TerminalStateTracker tracker, int targetSlot) {
        for (Object item : tracker.getPendingClicksSnapshot()) {
            TerminalStateTracker.Pending pending = (TerminalStateTracker.Pending) item;
            if (pending.getAction().getSlot() == targetSlot) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidMelodyButtonSlot(TerminalBoard serverBoard, int targetSlot) {
        int maxRow = TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(serverBoard);
        for (int row = 1; row <= maxRow; row++) {
            if (row * 9 + 7 == targetSlot) {
                return true;
            }
        }
        return false;
    }

    private static int manhattanSlotDistance(int fromSlot, int toSlot) {
        return Math.abs(toSlot / 9 - fromSlot / 9) + Math.abs(toSlot % 9 - fromSlot % 9);
    }

    public static void handleTerminalAutoClicker(
        TerminalAutoClicker terminalAutoClicker,
        TerminalStateTracker terminalStateTracker,
        TerminalAction terminalAction,
        ContainerInput containerInput,
        int mask,
        Object marker
    ) {
        ContainerInput resolvedInput = (mask & 4) != 0 ? ContainerInput.PICKUP : containerInput;
        terminalAutoClicker.handleTerminalSession(terminalStateTracker, terminalAction, resolvedInput);
    }

    public final void setTerminalSession(TerminalStateTracker terminalStateTracker) {
        long nowMs = TerminalSolverFeature.INSTANCE.getTerminalSolver();
        CollectionsKt.removeAll(
            this.slot.entrySet(),
            (Function1) entry -> TerminalAutoClicker.canEntry(nowMs, (Map.Entry) entry)
        );
        if (!TerminalSolverFeature.INSTANCE.matchesTerminalSession(terminalStateTracker)
            || !this.isTerminalSession(terminalStateTracker)) {
            this.generation.clear();
            return;
        }

        TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
        if (!terminalSolution.isValid()) {
            this.generation.clear();
            return;
        }

        if (this.processQueuedMelodySkips(terminalStateTracker)) {
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(this.tick, false, 1, null)) {
            return;
        }
        if (!TerminalSolverFeature.INSTANCE.getPrediction() && !terminalStateTracker.getPendingClicksSnapshot().isEmpty()) {
            return;
        }

        if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
            this.tryClickMelody(terminalStateTracker, terminalSolution);
        } else {
            this.tryClickStandardTerminal(terminalStateTracker, terminalSolution);
        }
    }

    private boolean processQueuedMelodySkips(TerminalStateTracker tracker) {
        if (this.generation.isEmpty()) {
            return false;
        }
        long currentTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
        List<Skip> readySkips = new ArrayList<>();
        for (Skip skip : this.generation) {
            if (skip.tick() <= currentTicks) {
                readySkips.add(skip);
            }
        }

        this.generation.removeAll(CollectionsKt.toSet(readySkips));
        Skip singleReady = (Skip) CollectionsKt.singleOrNull(readySkips);
        if (singleReady != null
            && singleReady.tick() == currentTicks
            && singleReady.generation() == tracker.getOpenedAtMs()) {
            this.canTerminalSession(tracker, new TerminalAction(singleReady.slot()), false);
        }
        return !this.generation.isEmpty() || !readySkips.isEmpty();
    }

    private void tryClickMelody(TerminalStateTracker tracker, TerminalSolution solution) {
        MelodyState melody = solution.getMelody();
        if (melody == null || !melody.isState() || this.slot.containsKey(melody.getCount())) {
            return;
        }
        if (!this.canTerminalSession(tracker, new TerminalAction(melody.getCount()), false)) {
            return;
        }

        int skipMode = TerminalSolverFeature.INSTANCE.getMelodySkip();
        if (skipMode == 0
            || (melody.getRow() == 1 && !TerminalSolverFeature.INSTANCE.getMelodySkipFirst())
            || !ServerTickTracker.INSTANCE.hasReceivedPing()) {
            return;
        }
        if (skipMode == 1 && melody.getTarget() != 1 && melody.getTarget() != 5) {
            return;
        }

        long baseTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
        for (int row = melody.getRow() + 1; row <= melody.getRows(); row++) {
            this.generation.add(new Skip(tracker.getOpenedAtMs(), row * 9 + 7, baseTicks + row - melody.getRow()));
        }
    }

    private void tryClickStandardTerminal(TerminalStateTracker tracker, TerminalSolution solution) {
        List<Integer> candidateSlots = CollectionsKt.toList(solution.getClicks().keySet());
        if (candidateSlots.isEmpty()) {
            return;
        }

        Integer lastClicked = tracker.getLastClickedSlot();
        int referenceSlot = lastClicked != null ? lastClicked : candidateSlots.get(0);
        Integer chosenSlot = selectNextSlot(tracker.getTerminalType(), candidateSlots, referenceSlot);
        if (chosenSlot == null) {
            return;
        }

        int clickValue = ((Number) MapsKt.getValue(solution.getClicks(), chosenSlot)).intValue();
        int button = clickValue < 0 ? 1 : 0;
        this.canTerminalSession(tracker, new TerminalAction(chosenSlot, button), true);
    }

    private static Integer selectNextSlot(FloorSevenTerminalType type, List<Integer> candidateSlots, int referenceSlot) {
        if (type == FloorSevenTerminalType.NUMBERS) {
            return (Integer) CollectionsKt.firstOrNull(candidateSlots);
        }
        return switch (TerminalSolverFeature.INSTANCE.getOrder()) {
            case 1 -> findExtremeDistanceSlot(candidateSlots, referenceSlot, true);
            case 2 -> findExtremeDistanceSlot(candidateSlots, referenceSlot, false);
            case 3 -> (Integer) CollectionsKt.randomOrNull(candidateSlots, Random.Default);
            default -> (Integer) CollectionsKt.firstOrNull(candidateSlots);
        };
    }

    private static Integer findExtremeDistanceSlot(List<Integer> candidateSlots, int referenceSlot, boolean nearest) {
        Integer bestSlot = null;
        int bestDistance = 0;
        for (Integer slot : candidateSlots) {
            int distance = manhattanSlotDistance(referenceSlot, slot);
            if (bestSlot == null || (nearest ? distance < bestDistance : distance > bestDistance)) {
                bestSlot = slot;
                bestDistance = distance;
            }
        }
        return bestSlot;
    }

    private boolean isTerminalSession(TerminalStateTracker terminalStateTracker) {
        if (TerminalSolverFeature.INSTANCE.getTerminalSession() != terminalStateTracker || terminalStateTracker.isCompleted()) {
            return false;
        }
        boolean checkFirstDelay = terminalStateTracker.getTerminalType() != FloorSevenTerminalType.MELODY
            || TerminalSolverFeature.INSTANCE.getMelodyFirstDelay();
        long elapsedMs = TerminalSolverFeature.INSTANCE.getTerminalSolver() - terminalStateTracker.getInitialDelayMs();
        if (checkFirstDelay && elapsedMs < TerminalSolverFeature.INSTANCE.getFirstDelay().longValue()) {
            return false;
        }
        if (!TerminalSolverFeature.INSTANCE.getTickGate()) {
            return true;
        }
        long elapsedTicks = ServerTickTracker.INSTANCE.getTotalServerTicks() - terminalStateTracker.getClickDelayMs();
        return ServerTickTracker.INSTANCE.hasReceivedPing()
            && elapsedTicks >= TerminalSolverFeature.INSTANCE.getFirstTicks().longValue()
            && !ServerTickTracker.INSTANCE.isLaggingOverMs(250L);
    }

    private boolean canTerminalSession(TerminalStateTracker terminalStateTracker, TerminalAction terminalAction, boolean predict) {
        if (!this.isTerminalSession(terminalStateTracker)) {
            return false;
        }
        int cellCount = terminalStateTracker.getServerBoard().getCells().size();
        int targetSlot = terminalAction.getSlot();
        if (targetSlot < 0 || targetSlot >= cellCount) {
            return false;
        }
        if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY && this.slot.containsKey(targetSlot)) {
            return false;
        }

        long nowMs = TerminalSolverFeature.INSTANCE.getTerminalSolver();
        TerminalCell predictedCell = (TerminalCell) terminalStateTracker.getPredictedBoard().getCells().get(targetSlot);
        boolean useMiddleClick = (TerminalSolverFeature.INSTANCE.matchesTerminalSession(terminalStateTracker)
                || TerminalSolverFeature.INSTANCE.getMiddleClicks())
            && (terminalStateTracker.getTerminalType() != FloorSevenTerminalType.RUBIX || terminalAction.getButton() != 1);
        int clickButton = useMiddleClick ? 2 : terminalAction.getButton();

        this.active = true;
        try {
            SkyBlockMenuHelper.INSTANCE.updateCount(
                targetSlot,
                clickButton,
                clickButton == 2 ? ContainerInput.CLONE : ContainerInput.PICKUP
            );
        } finally {
            this.active = false;
        }

        terminalStateTracker.recordClickSent(terminalAction, nowMs);
        if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
            this.slot.put(targetSlot, nowMs);
        } else if (predict) {
            TerminalCell nextCell = TerminalPuzzleSolver.INSTANCE.resolveTerminalCell(
                terminalStateTracker.getTerminalType(),
                predictedCell,
                terminalAction
            );
            terminalStateTracker.queuePendingClick(terminalAction, nextCell, nowMs);
        }

        if (TerminalHudFeature.INSTANCE.getClickSound()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5F, 1.5F);
            }
        }

        long delayMs = computeNextClickDelayMs(terminalStateTracker.getTerminalType());
        this.tick.setBaseDuration(DurationKt.toDuration(delayMs, DurationUnit.MILLISECONDS));
        this.tick.reset();
        return true;
    }

    private static long computeNextClickDelayMs(FloorSevenTerminalType terminalType) {
        if (terminalType == FloorSevenTerminalType.MELODY) {
            return TerminalSolverFeature.INSTANCE.getMelodyDelay().longValue();
        }
        if (TerminalSolverFeature.INSTANCE.getRandomDelay()) {
            long min = (long) TerminalSolverFeature.INSTANCE.getDelayRange().getMin();
            long max = RangesKt.coerceAtLeast((long) TerminalSolverFeature.INSTANCE.getDelayRange().getMax(), min);
            return Random.Default.nextLong(min, max + 1L);
        }
        return TerminalSolverFeature.INSTANCE.getClickDelay().longValue();
    }

    public static final boolean canAutoClicker(int row, int slotIndex) {
        return slotIndex / 9 < row;
    }

    public final void resetAutoClicker() {
        this.generation.clear();
        this.slot.clear();
        this.tick.setBaseDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
        this.tick.reset();
    }

    public record Skip(long generation, int slot, long tick) {
        public long getGeneration() {
            return this.generation;
        }

        public int getSlot() {
            return this.slot;
        }

        public long getTick() {
            return this.tick;
        }
    }
}
