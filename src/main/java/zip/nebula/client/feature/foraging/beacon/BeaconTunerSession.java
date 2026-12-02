package zip.nebula.client.feature.foraging.beacon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.LongRange;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.foraging.BeaconTunerSolver;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerModels.ColorOption;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerModels.MatchOption;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerModels.PendingClick;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerModels.RecordedNote;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerModels.RecordedStep;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerModels.SignalChannel;
import zip.nebula.client.feature.foraging.beacon.BeaconTunerModels.StepTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BeaconTunerSession {
    private static final Regex CURRENT_OPTION_PATTERN = new Regex("Current (color|speed|pitch): (.+)");

    private boolean active;
    private BeaconTunerSolver.FunctionHolder callbacks;
    private int containerId = -1;
    private List<SignalChannel> channels = CollectionsKt.emptyList();
    private final ArrayDeque<RecordedStep> recordedSteps = new ArrayDeque<>();
    private final ArrayDeque<RecordedNote> recordedNotes = new ArrayDeque<>();
    private long lastProcessedNoteTick = -1L;
    private PendingClick pendingClick;
    private final CooldownTimer clickCooldown = new CooldownTimer(KotlinStdlib.durationZero());
    private String menuTitle = "Tune Frequency";
    private final CooldownTimer winGraceTimer;
    private boolean wasAllLocked;
    private int consecutiveUnwonGames;
    private final HashMap<ColorOption, Integer> forwardClickButton = new HashMap<>();
    private final HashMap<ColorOption, Integer> unchangedClickStreak = new HashMap<>();
    private int loopDirection = 1;

    public BeaconTunerSession(long winGraceDuration) {
        this.winGraceTimer = new CooldownTimer(winGraceDuration);
    }

    public boolean isActive() { return this.active; }
    public int getContainerId() { return this.containerId; }

    public boolean areAllChannelsLocked() {
        if (this.channels.isEmpty()) {
            return false;
        }
        for (SignalChannel channel : this.channels) {
            if (channel.getMatchState() != MatchOption.LOCKED) {
                return false;
            }
        }
        return true;
    }

    public boolean startForMenu(String rawTitle, int menuContainerId, BeaconTunerSolver.FunctionHolder holder) {
        String title = StringsKt.trim(rawTitle).toString();
        boolean dualChannel;
        if (Objects.equals(title, "Tune Frequency")) {
            dualChannel = false;
        } else if (Objects.equals(title, "Upgrade Signal Strength")) {
            dualChannel = true;
        } else {
            return false;
        }
        resetSession();
        this.callbacks = holder;
        this.containerId = menuContainerId;
        this.menuTitle = title;
        this.channels = dualChannel
            ? CollectionsKt.listOf(new SignalChannel(false, 37), new SignalChannel(true, 46))
            : CollectionsKt.listOf(new SignalChannel(false, 46));
        this.clickCooldown.setBaseDuration(KotlinStdlib.durationUnbox((Duration) holder.getFunction().invoke()));
        this.clickCooldown.reset();
        this.active = true;
        NebulaChatLogger.logText("Beacon Tuner", "Playing " + this.menuTitle);
        return true;
    }

    public void resetSession() {
        if (!this.active) {
            return;
        }
        this.active = false;
        this.callbacks = null;
        this.containerId = -1;
        this.channels = CollectionsKt.emptyList();
        this.recordedSteps.clear();
        this.recordedNotes.clear();
        this.lastProcessedNoteTick = -1L;
        this.pendingClick = null;
        this.wasAllLocked = false;
        this.unchangedClickStreak.clear();
    }

    public void closeAndReset() {
        if (this.active) {
            resetSession();
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
    }

    public void handleTick() {
        if (!this.active) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || MinecraftAccessor.getInstance().gui.screen() == null || player.containerMenu.containerId != this.containerId) {
            handleMenuClosed();
            return;
        }
        pollMenuSlots(true);
        long serverTick = ServerTickTracker.INSTANCE.getTotalServerTicks();
        processCompletedReferenceNotes(serverTick);
        for (SignalChannel channel : this.channels) {
            advanceChannelState(channel, serverTick);
        }
        if (!checkWinTimeoutAndReopen()) {
            scheduleNextClickIfReady(serverTick);
        }
    }

    private void handleMenuClosed() {
        boolean allLocked = areAllChannelsLocked();
        Function1 onClose = this.callbacks != null ? this.callbacks.getFunctionPrimary() : null;
        NebulaChatLogger.logText("Beacon Tuner", "The menu closed" + (allLocked ? " with every signal in time" : ""));
        this.consecutiveUnwonGames = 0;
        resetSession();
        if (onClose != null) {
            onClose.invoke(allLocked);
        }
    }

    private boolean checkWinTimeoutAndReopen() {
        boolean allLocked = areAllChannelsLocked();
        if (allLocked && !this.wasAllLocked) {
            this.winGraceTimer.reset();
        }
        this.wasAllLocked = allLocked;
        if (!allLocked || !CooldownTimer.hasElapsedWithDefaults(this.winGraceTimer, false, 1, null)) {
            return false;
        }
        Function1 reopenCallback = this.callbacks != null ? this.callbacks.getFunctionSecondary() : null;
        String currentTitle = this.menuTitle;
        closeAndReset();
        this.consecutiveUnwonGames++;
        if (this.consecutiveUnwonGames > 5) {
            this.consecutiveUnwonGames = 0;
            NebulaChatLogger.processTextPrimary("Beacon Tuner", currentTitle + " stayed unwon with every signal in time 5 games in a row, giving up");
            return true;
        }
        NebulaChatLogger.processTextPrimary("Beacon Tuner", "Every signal is in time and " + currentTitle + " isn't won, opening it anew");
        if (reopenCallback != null) {
            reopenCallback.invoke(currentTitle);
        }
        return true;
    }

    public void pollMenuSlots(boolean isTickPoll) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || player.containerMenu == null) {
            return;
        }
        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != this.containerId || menu.slots.size() < 54) {
            return;
        }
        long serverTick = ServerTickTracker.INSTANCE.getTotalServerTicks();
        boolean filterByFoil = this.channels.size() > 1;
        List<Pair<Integer, Integer>> refReads = readRowForAllChannels(menu, 10, filterByFoil);
        List<Pair<Integer, Integer>> ownReads = readRowForAllChannels(menu, 28, filterByFoil);
        for (int i = 0; i < this.channels.size(); i++) {
            SignalChannel channel = this.channels.get(i);
            Pair<Integer, Integer> refPair = resolveChannelRowRead(refReads, i, channel.getReferenceTracker());
            updateStepTracker(channel, true, refPair, serverTick, isTickPoll);
            Pair<Integer, Integer> ownPair = resolveChannelRowRead(ownReads, i, channel.getOwnTracker());
            updateStepTracker(channel, false, ownPair, serverTick, isTickPoll);
            readOptionAndPauseSlots(menu, channel);
        }
    }

    private List<Pair<Integer, Integer>> readRowForAllChannels(AbstractContainerMenu menu, int rowStartSlot, boolean filterByFoil) {
        List<Pair<Integer, Integer>> result = new ArrayList<>(this.channels.size());
        for (SignalChannel channel : this.channels) {
            result.add(scanSevenSlotRow(menu, rowStartSlot, filterByFoil ? channel.isEnchanted() : null));
        }
        return result;
    }

    private Pair<Integer, Integer> resolveChannelRowRead(
        List<Pair<Integer, Integer>> reads,
        int channelIndex,
        StepTracker tracker
    ) {
        Pair<Integer, Integer> direct = reads.get(channelIndex);
        if (direct != null || tracker.getMarkerSlot() < 0) {
            return direct;
        }
        int expectedNext = nextMarkerSlot(tracker.getMarkerSlot());
        for (int j = 0; j < reads.size(); j++) {
            if (j == channelIndex || reads.get(j) == null) {
                continue;
            }
            int slotPos = reads.get(j).component1();
            if (slotPos == tracker.getMarkerSlot() || slotPos == expectedNext) {
                return TuplesKt.to(slotPos, tracker.getColorIndex());
            }
        }
        return null;
    }

    private void readOptionAndPauseSlots(AbstractContainerMenu menu, SignalChannel channel) {
        for (Entry<ColorOption, Integer> entry : channel.getOptionSlots().entrySet()) {
            ItemStack item = ((Slot) menu.slots.get(entry.getValue())).getItem();
            channel.getCurrentOptions().put(entry.getKey(), parseCurrentOptionFromLore(item, entry.getKey()));
        }
        ItemStack pauseItem = ((Slot) menu.slots.get(channel.getPauseSlot())).getItem();
        channel.setPausedFlag(parsePausedFlag(pauseItem));
    }

    private Pair<Integer, Integer> scanSevenSlotRow(AbstractContainerMenu menu, int startSlot, Boolean expectedFoil) {
        Pair<Integer, Integer> found = null;
        for (int offset = 0; offset < 7; offset++) {
            ItemStack stack = ((Slot) menu.slots.get(startSlot + offset)).getItem();
            Integer colorIdx = parsePaneColorIndex(stack);
            if (colorIdx == null) {
                continue;
            }
            if (expectedFoil != null && !Objects.equals(stack.hasFoil(), expectedFoil)) {
                continue;
            }
            if (found != null) {
                return null;
            }
            found = TuplesKt.to(offset, colorIdx);
        }
        return found;
    }

    private static Integer parsePaneColorIndex(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (!path.endsWith("_stained_glass_pane")) {
            return null;
        }
        int idx = BeaconTunerSolver.getItems().indexOf(StringsKt.removeSuffix(path, "_stained_glass_pane"));
        return idx >= 0 ? idx : null;
    }

    private static Integer parseCurrentOptionFromLore(ItemStack stack, ColorOption option) {
        for (Object item : SkyBlockItemUtils.resolveItems(stack)) {
            MatchResult match = KotlinStringUtils.regexFind(CURRENT_OPTION_PATTERN, NebulaRuntime.parseTextSecondary((String) item));
            if (match != null && Objects.equals(match.getGroupValues().get(1), option.getLabel())) {
                Integer resolved = option.parseValueLabel((String) match.getGroupValues().get(2));
                if (resolved != null) {
                    return resolved;
                }
            }
        }
        return null;
    }

    private static Boolean parsePausedFlag(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (Object item : SkyBlockItemUtils.resolveItems(stack)) {
            String plain = NebulaRuntime.parseTextSecondary((String) item);
            if (plain.contains("Currently")) {
                return !plain.toUpperCase(Locale.ROOT).contains("UNPAUSED");
            }
        }
        return Objects.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), "red_terracotta");
    }

    private void updateStepTracker(
        SignalChannel channel,
        boolean reference,
        Pair<Integer, Integer> observed,
        long serverTick,
        boolean isTickPoll
    ) {
        StepTracker tracker = reference ? channel.getReferenceTracker() : channel.getOwnTracker();
        int prevSlot = tracker.getMarkerSlot();
        Integer newSlot = observed != null ? observed.getFirst() : null;
        int newColor = observed != null ? observed.getSecond() : -1;
        int expectedNext = prevSlot < 0 ? -1 : nextMarkerSlot(prevSlot);
        if (!tracker.recordObservation(newSlot, newColor, serverTick, isTickPoll, expectedNext)) {
            return;
        }
        updateLoopDirection(prevSlot, tracker.getMarkerSlot());
        this.recordedSteps.addLast(new RecordedStep(channel, reference, serverTick));
        if (this.recordedSteps.size() > 40) {
            this.recordedSteps.removeFirst();
        }
        String kind = reference ? "reference" : "own";
        Long latestInterval = tracker.getLatestInterval();
        String suffix = latestInterval != null ? ", " + latestInterval + " ticks after its last step" : "";
        NebulaChatLogger.logText(
            "Beacon Tuner",
            channel.getDisplayName() + " " + kind + " " + prevSlot + " -> " + tracker.getMarkerSlot() + " at tick " + serverTick + suffix
        );
    }

    private int nextMarkerSlot(int slot) {
        return Math.floorMod(slot + this.loopDirection, 7);
    }

    private int directedSlotDistance(int fromSlot, int toSlot) {
        return Math.floorMod((toSlot - fromSlot) * this.loopDirection, 7);
    }

    private void updateLoopDirection(int fromSlot, int toSlot) {
        int dir = switch (Math.floorMod(toSlot - fromSlot, 7)) {
            case 1 -> 1;
            case 6 -> -1;
            default -> 0;
        };
        if (dir != 0 && dir != this.loopDirection) {
            this.loopDirection = dir;
            NebulaChatLogger.logText("Beacon Tuner", "Markers loop " + (dir == 1 ? "left to right" : "right to left"));
        }
    }

    public void recordSoundPacket(ClientboundSoundPacket packet, List<?> pitchTable) {
        SoundEvent sound = packet.getSound().value();
        if (!Objects.equals(sound.location().toString(), "minecraft:block.note_block.bass")) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        int matchedPitch = findMatchingPitchIndex(pitchTable, packet.getPitch());
        double dist = player.position().distanceTo(new Vec3(packet.getX(), packet.getY(), packet.getZ()));
        if (matchedPitch != -1 && dist <= 16.0) {
            long serverTick = ServerTickTracker.INSTANCE.getTotalServerTicks();
            this.recordedNotes.addLast(new RecordedNote(matchedPitch, serverTick));
            if (this.recordedNotes.size() > 40) {
                this.recordedNotes.removeFirst();
            }
            Object pitchName = BeaconTunerSolver.getItemsPrimary().get(matchedPitch);
            NebulaChatLogger.logText(
                "Beacon Tuner",
                pitchName + " note at tick " + serverTick + ", volume "
                    + NebulaRuntime.formatTextAlt(packet.getVolume()) + ", "
                    + NebulaRuntime.formatText(dist) + " blocks away"
            );
        } else {
            NebulaChatLogger.logText(
                "Beacon Tuner",
                "Bass note of pitch " + NebulaRuntime.formatTextAlt(packet.getPitch()) + " "
                    + NebulaRuntime.formatText(dist) + " blocks away left out"
            );
        }
    }

    private static int findMatchingPitchIndex(List<?> pitchTable, float pitch) {
        for (int i = 0; i < pitchTable.size(); i++) {
            float candidate = ((Number) pitchTable.get(i)).floatValue();
            if (Math.abs(candidate - pitch) < 0.01F) {
                return i;
            }
        }
        return -1;
    }

    private void processCompletedReferenceNotes(long serverTick) {
        long settledTick = serverTick - 2L;
        if (settledTick <= this.lastProcessedNoteTick) {
            return;
        }
        for (RecordedStep step : this.recordedSteps) {
            if (step.reference() && step.tick() > this.lastProcessedNoteTick && step.tick() <= settledTick) {
                matchReferenceStepToNote(step);
            }
        }
        this.lastProcessedNoteTick = settledTick;
    }

    private void matchReferenceStepToNote(RecordedStep targetStep) {
        LongRange window = new LongRange(targetStep.tick() - 1L, targetStep.tick() + 1L);
        List<Integer> candidatePitches = collectCandidatePitches(window);
        List<RecordedStep> simultaneousRefs = new ArrayList<>();
        if (!filterOtherSimultaneousSteps(targetStep, window, candidatePitches, simultaneousRefs)) {
            return;
        }
        SignalChannel channel = targetStep.channel();
        Integer unambiguous = CollectionsKt.singleOrNull(CollectionsKt.distinct(candidatePitches));
        Integer resolved = unambiguous;
        if (resolved == null && candidatePitches.size() == simultaneousRefs.size()) {
            int orderIdx = simultaneousRefs.indexOf(targetStep);
            if (orderIdx >= 0 && orderIdx < candidatePitches.size()) {
                resolved = candidatePitches.get(orderIdx);
            }
        }
        if (resolved == null) {
            String left = KotlinStringUtils.joinToString(candidatePitches, ", ", idx -> (CharSequence) BeaconTunerSolver.getItemsPrimary().get(((Number) idx).intValue()));
            NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + " reference step at tick " + targetStep.tick() + " left notes " + left + " to " + simultaneousRefs.size() + " steps");
            return;
        }
        channel.getHeardPitches().addLast(resolved);
        if (channel.getHeardPitches().size() > 3) {
            channel.getHeardPitches().removeFirst();
        }
        String heard = KotlinStringUtils.joinToString(candidatePitches, ", ", idx -> (CharSequence) BeaconTunerSolver.getItemsPrimary().get(((Number) idx).intValue()));
        NebulaChatLogger.logText(
            "Beacon Tuner",
            channel.getDisplayName() + " reference played " + BeaconTunerSolver.getItemsPrimary().get(resolved)
                + (unambiguous == null ? " (told apart by order)" : "") + ", heard " + heard
        );
    }

    private List<Integer> collectCandidatePitches(LongRange window) {
        List<Integer> pitches = new ArrayList<>();
        for (RecordedNote note : this.recordedNotes) {
            if (window.getFirst() <= note.tick() && note.tick() <= window.getLast()) {
                pitches.add(note.pitchIndex());
            }
        }
        return pitches;
    }

    private boolean filterOtherSimultaneousSteps(
        RecordedStep targetStep,
        LongRange window,
        List<Integer> candidatePitches,
        List<RecordedStep> simultaneousRefs
    ) {
        for (RecordedStep step : this.recordedSteps) {
            if (step.tick() < window.getFirst() || step.tick() > window.getLast()) {
                continue;
            }
            if (step == targetStep) {
                simultaneousRefs.add(step);
            } else if (step.reference()) {
                Integer known = step.channel().inferReferencePitch();
                if (known != null) {
                    candidatePitches.remove(known);
                } else {
                    simultaneousRefs.add(step);
                }
            } else {
                Integer ownPitch = step.channel().resolveOwnOption(ColorOption.PITCH);
                if (ownPitch == null) {
                    return false;
                }
                candidatePitches.remove(ownPitch);
            }
        }
        return true;
    }

    private void advanceChannelState(SignalChannel channel, long serverTick) {
        if (!channel.areAllOptionsMatched()) {
            transitionState(channel, MatchOption.MATCH);
            return;
        }
        Long refInterval = channel.getReferenceTracker().getMedianInterval();
        if (refInterval == null) {
            return;
        }
        switch (channel.getMatchState()) {
            case MATCH -> {
                if (Objects.equals(channel.getPausedFlag(), true)) {
                    transitionState(channel, MatchOption.WAIT);
                } else if (Objects.equals(channel.getPausedFlag(), false) && isAlignedWithReference(channel)) {
                    markChannelLocked(channel);
                } else {
                    transitionState(channel, MatchOption.PAUSE);
                }
            }
            case PAUSE -> {
                if (Objects.equals(channel.getPausedFlag(), true)) {
                    transitionState(channel, MatchOption.WAIT);
                }
            }
            case WAIT -> {
                if (Objects.equals(channel.getPausedFlag(), false) && this.pendingClick == null) {
                    transitionState(channel, MatchOption.PAUSE);
                }
            }
            case RESUMED -> verifyResumedChannel(channel, serverTick, refInterval);
            case LOCKED -> verifyLockedChannel(channel, serverTick, refInterval);
        }
    }

    private void verifyResumedChannel(SignalChannel channel, long serverTick, long interval) {
        if (channel.getOwnTracker().getLastStepTick() > channel.getResumeTick()) {
            if (hasSettledAfterOwnStep(channel, serverTick, interval)) {
                if (!isAlignedWithReference(channel)) {
                    NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + " isn't in step after its resume, " + formatPhaseSummary(channel));
                    transitionState(channel, MatchOption.PAUSE);
                } else {
                    markChannelLocked(channel);
                }
            }
        } else if (Objects.equals(channel.getPausedFlag(), true) && this.pendingClick == null) {
            transitionState(channel, MatchOption.WAIT);
        } else if (serverTick - channel.getResumeTick() > interval * 2L) {
            transitionState(channel, MatchOption.PAUSE);
        }
    }

    private void verifyLockedChannel(SignalChannel channel, long serverTick, long interval) {
        long ownTick = channel.getOwnTracker().getLastStepTick();
        long refTick = channel.getReferenceTracker().getLastStepTick();
        if (ownTick < 0L || refTick < 0L) {
            return;
        }
        if (ownTick <= channel.getLockedOwnTick()) {
            if (refTick > ownTick + interval / 2L && serverTick - refTick > interval / 2L + 1L) {
                NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + " didn't follow the reference, " + formatPhaseSummary(channel));
                transitionState(channel, MatchOption.PAUSE);
            }
        } else if (hasSettledAfterOwnStep(channel, serverTick, interval)) {
            channel.setLockedOwnTick(ownTick);
            if (!isAlignedWithReference(channel)) {
                NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + " fell out of step, " + formatPhaseSummary(channel));
                transitionState(channel, MatchOption.PAUSE);
            } else {
                channel.setLockedTickOffset(ownTick - refTick);
            }
        }
    }

    private boolean isAlignedWithReference(SignalChannel channel) {
        StepTracker own = channel.getOwnTracker();
        StepTracker ref = channel.getReferenceTracker();
        return own.getLastStepTick() >= 0L
            && ref.getLastStepTick() >= 0L
            && own.getMarkerSlot() == ref.getMarkerSlot()
            && Math.abs(own.getLastStepTick() - ref.getLastStepTick()) <= 2L;
    }

    private boolean hasSettledAfterOwnStep(SignalChannel channel, long serverTick, long interval) {
        long ownTick = channel.getOwnTracker().getLastStepTick();
        long refTick = channel.getReferenceTracker().getLastStepTick();
        return serverTick > ownTick + 1L
            && (refTick >= ownTick - interval / 2L || serverTick > ownTick + interval / 2L);
    }

    private void markChannelLocked(SignalChannel channel) {
        long ownTick = channel.getOwnTracker().getLastStepTick();
        channel.setLockedTickOffset(ownTick - channel.getReferenceTracker().getLastStepTick());
        channel.setLockedOwnTick(ownTick);
        transitionState(channel, MatchOption.LOCKED);
        NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + " steps in time, " + channel.getLockedTickOffset() + " ticks after the reference");
    }

    private void transitionState(SignalChannel channel, MatchOption next) {
        if (channel.getMatchState() != next) {
            NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + ": " + channel.getMatchState() + " -> " + next);
            channel.setMatchState(next);
        }
    }

    private String formatPhaseSummary(SignalChannel channel) {
        StepTracker own = channel.getOwnTracker();
        StepTracker ref = channel.getReferenceTracker();
        return "own on " + own.getMarkerSlot() + " since tick " + own.getLastStepTick()
            + ", reference on " + ref.getMarkerSlot() + " since tick " + ref.getLastStepTick();
    }

    private void scheduleNextClickIfReady(long serverTick) {
        if (this.pendingClick != null && !checkPendingClickCompletion(this.pendingClick)) {
            return;
        }
        for (SignalChannel channel : this.channels) {
            if (channel.getMatchState() == MatchOption.WAIT && shouldResumeNow(channel, serverTick)) {
                clickResumeChannel(channel, serverTick);
                return;
            }
        }
        for (SignalChannel channel : this.channels) {
            if (isApproachingResumeWindow(channel, serverTick)) {
                return;
            }
        }
        for (SignalChannel channel : this.channels) {
            if (channel.getMatchState() == MatchOption.PAUSE && canPauseNow(channel, serverTick)) {
                clickPauseChannel(channel);
                return;
            }
        }
        if (CooldownTimer.hasElapsedWithDefaults(this.clickCooldown, false, 1, null)) {
            for (SignalChannel channel : this.channels) {
                if (tryClickMismatchedOption(channel)) {
                    return;
                }
            }
        }
    }

    private boolean shouldResumeNow(SignalChannel channel, long serverTick) {
        if (this.pendingClick != null || !Objects.equals(channel.getPausedFlag(), true) || channel.getOwnTracker().getMarkerSlot() < 0) {
            return false;
        }
        StepTracker ref = channel.getReferenceTracker();
        Long interval = ref.getMedianInterval();
        if (interval == null) {
            return false;
        }
        return ref.getMarkerSlot() == channel.getOwnTracker().getMarkerSlot()
            && ref.getLastStepTick() >= 0L
            && serverTick - ref.getLastStepTick() <= Math.max(2L, interval / 4L);
    }

    private boolean isApproachingResumeWindow(SignalChannel channel, long serverTick) {
        if (channel.getMatchState() != MatchOption.WAIT) {
            return false;
        }
        StepTracker ref = channel.getReferenceTracker();
        Long interval = ref.getMedianInterval();
        if (interval == null || ref.getLastStepTick() < 0L || channel.getOwnTracker().getMarkerSlot() < 0) {
            return false;
        }
        if (directedSlotDistance(ref.getMarkerSlot(), channel.getOwnTracker().getMarkerSlot()) != 1) {
            return false;
        }
        return serverTick >= ref.getLastStepTick() + interval - 10L;
    }

    private boolean canPauseNow(SignalChannel channel, long serverTick) {
        long ownTick = channel.getOwnTracker().getLastStepTick();
        return this.pendingClick == null
            && Objects.equals(channel.getPausedFlag(), false)
            && ownTick >= 0L
            && serverTick - ownTick <= 2L;
    }

    private void clickPauseChannel(SignalChannel channel) {
        NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + " pausing, " + formatPhaseSummary(channel));
        sendSlotClick(new PendingClick(channel, null, channel.getPauseSlot(), 0, 1), 0);
    }

    private void clickResumeChannel(SignalChannel channel, long serverTick) {
        NebulaChatLogger.logText("Beacon Tuner", channel.getDisplayName() + " resuming at tick " + serverTick + ", " + formatPhaseSummary(channel));
        sendSlotClick(new PendingClick(channel, null, channel.getPauseSlot(), 1, -1), 0);
        channel.setResumeTick(serverTick);
        transitionState(channel, MatchOption.RESUMED);
    }

    private boolean tryClickMismatchedOption(SignalChannel channel) {
        for (Object item : ColorOption.getEntries()) {
            ColorOption option = (ColorOption) item;
            Integer own = channel.resolveOwnOption(option);
            Integer ref = channel.resolveReferenceOption(option);
            if (own == null || ref == null || own.equals(ref)) {
                continue;
            }
            int stepDir = option.stepDirection(own, ref);
            int forwardBtn = this.forwardClickButton.computeIfAbsent(option, k -> 0);
            int clickBtn = stepDir > 0 ? forwardBtn : 1 - forwardBtn;
            NebulaChatLogger.logText(
                "Beacon Tuner",
                channel.getDisplayName() + " " + option.getLabel() + " "
                    + option.formatIndexLabel(own) + " to " + option.formatIndexLabel(ref)
                    + ", " + (clickBtn == 0 ? "left" : "right") + " click"
            );
            int slot = ((Number) MapsKt.getValue(channel.getOptionSlots(), option)).intValue();
            sendSlotClick(new PendingClick(channel, option, slot, own, stepDir), clickBtn);
            return true;
        }
        return false;
    }

    private void sendSlotClick(PendingClick click, int button) {
        SkyBlockMenuHelper.applyWithDefaults(
            SkyBlockMenuHelper.INSTANCE,
            click.getSlotIndex(),
            button == 0 ? ClickAction.PRIMARY : ClickAction.SECONDARY,
            null,
            4,
            null
        );
        this.pendingClick = click;
        Function0 delayProvider = this.callbacks != null ? this.callbacks.getFunction() : null;
        long delay = delayProvider != null
            ? KotlinStdlib.durationUnbox((Duration) delayProvider.invoke())
            : KotlinStdlib.durationZero();
        this.clickCooldown.setBaseDuration(delay);
        this.clickCooldown.reset();
    }

    private boolean checkPendingClickCompletion(PendingClick click) {
        Integer currentVal = resolveCurrentClickTargetValue(click);
        if (currentVal != null && currentVal != click.getExpectedBefore()) {
            if (click.getOption() != null) {
                verifyClickDirection(click.getOption(), click.getExpectedBefore(), currentVal, click.getExpectedStep());
            }
            this.pendingClick = null;
            return true;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(click.getTimeout(), false, 1, null)) {
            return false;
        }
        NebulaChatLogger.logText("Beacon Tuner", click.getChannel().getDisplayName() + " click on slot " + click.getSlotIndex() + " changed nothing");
        if (click.getOption() != null) {
            recordUnchangedOptionClick(click.getOption());
        }
        this.pendingClick = null;
        return true;
    }

    private static Integer resolveCurrentClickTargetValue(PendingClick click) {
        if (click.getOption() != null) {
            return click.getChannel().getCurrentOptions().get(click.getOption());
        }
        Boolean paused = click.getChannel().getPausedFlag();
        if (paused == null) {
            return null;
        }
        return paused ? 1 : 0;
    }

    private void verifyClickDirection(ColorOption option, int before, int after, int expectedStep) {
        this.unchangedClickStreak.put(option, 0);
        Integer actualStep = option.singleStepDelta(before, after);
        if (actualStep != null && actualStep != expectedStep) {
            flipOptionClickButton(option, "moved the value the other way");
        }
    }

    private void recordUnchangedOptionClick(ColorOption option) {
        if (option.wrapsAround()) {
            return;
        }
        int streak = this.unchangedClickStreak.getOrDefault(option, 0) + 1;
        this.unchangedClickStreak.put(option, streak);
        if (streak >= 2) {
            flipOptionClickButton(option, "changed nothing twice");
        }
    }

    private void flipOptionClickButton(ColorOption option, String reason) {
        this.unchangedClickStreak.put(option, 0);
        int flipped = 1 - this.forwardClickButton.getOrDefault(option, 0);
        this.forwardClickButton.put(option, flipped);
        NebulaChatLogger.logText(
            "Beacon Tuner",
            "The " + option.getLabel() + " click " + reason + ", " + (flipped == 0 ? "left" : "right") + " clicks turn it forward now"
        );
    }
}
