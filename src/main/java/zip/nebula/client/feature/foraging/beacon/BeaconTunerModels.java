package zip.nebula.client.feature.foraging.beacon;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.foraging.BeaconTunerSolver;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;

public final class BeaconTunerModels {
    private BeaconTunerModels() {
    }

    public enum ColorOption {
        COLOR("color", 13, true),
        SPEED("speed", 5, false),
        PITCH("pitch", 3, false);

        private final String label;
        private final int optionCount;
        private final boolean wrapsAround;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        ColorOption(String label, int optionCount, boolean wrapsAround) {
            this.label = label;
            this.optionCount = optionCount;
            this.wrapsAround = wrapsAround;
        }

        public String getLabel() {
            return this.label;
        }

        public boolean wrapsAround() {
            return this.wrapsAround;
        }

        public String formatIndexLabel(Integer index) {
            if (index == null) {
                return "?";
            }
            return switch (this) {
                case COLOR -> (String) BeaconTunerSolver.getItems().get(index);
                case SPEED -> String.valueOf(index + 1);
                case PITCH -> (String) BeaconTunerSolver.getItemsPrimary().get(index);
            };
        }

        public int stepDirection(int fromIndex, int toIndex) {
            if (!this.wrapsAround) {
                return MathKt.getSign(toIndex - fromIndex);
            }
            int delta = Math.floorMod(toIndex - fromIndex, this.optionCount);
            return delta <= this.optionCount / 2 ? 1 : -1;
        }

        public Integer parseValueLabel(String rawLabel) {
            String trimmed = StringsKt.trim(rawLabel).toString();
            Integer candidate = switch (this) {
                case COLOR -> BeaconTunerSolver.getItems().indexOf(
                    KotlinStdlib.replaceChar(trimmed.toLowerCase(Locale.ROOT), ' ', '_', false, 4)
                );
                case SPEED -> {
                    Integer parsed = StringsKt.toIntOrNull(trimmed);
                    yield parsed != null ? parsed - 1 : null;
                }
                case PITCH -> findCaseInsensitiveIndex(BeaconTunerSolver.getItemsPrimary(), trimmed);
            };
            if (candidate == null || candidate < 0 || candidate >= this.optionCount) {
                return null;
            }
            return candidate;
        }

        private static int findCaseInsensitiveIndex(List<?> items, String target) {
            for (int i = 0; i < items.size(); i++) {
                if (StringsKt.equals((String) items.get(i), target, true)) {
                    return i;
                }
            }
            return -1;
        }

        public Integer singleStepDelta(int previousIndex, int newIndex) {
            int delta = Math.floorMod(newIndex - previousIndex, this.optionCount);
            if (delta == 1) {
                return 1;
            }
            if (delta == this.optionCount - 1) {
                return -1;
            }
            return null;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }

    public enum MatchOption {
        MATCH,
        PAUSE,
        WAIT,
        RESUMED,
        LOCKED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record RecordedStep(SignalChannel channel, boolean reference, long tick) {
    }

    public record RecordedNote(int pitchIndex, long tick) {
    }

    public static final class PendingClick {
        private final SignalChannel channel;
        private final ColorOption option;
        private final int slotIndex;
        private final int expectedBefore;
        private final int expectedStep;
        private final CooldownTimer timeout;

        public PendingClick(
            SignalChannel channel,
            ColorOption option,
            int slotIndex,
            int expectedBefore,
            int expectedStep
        ) {
            this.channel = channel;
            this.option = option;
            this.slotIndex = slotIndex;
            this.expectedBefore = expectedBefore;
            this.expectedStep = expectedStep;
            this.timeout = new CooldownTimer(BeaconTunerSolver.getTIMESTAMP_PRIMARY());
        }

        public SignalChannel getChannel() { return this.channel; }
        public ColorOption getOption() { return this.option; }
        public int getSlotIndex() { return this.slotIndex; }
        public int getExpectedBefore() { return this.expectedBefore; }
        public int getExpectedStep() { return this.expectedStep; }
        public CooldownTimer getTimeout() { return this.timeout; }
    }

    public static final class StepTracker {
        private int markerSlot = -1;
        private long lastStepTick = -1L;
        private int colorIndex = -1;
        private int candidateColorIndex = -1;
        private final ArrayDeque<Long> stepIntervals = new ArrayDeque<>();
        private boolean missedReadOnTick;

        public int getMarkerSlot() { return this.markerSlot; }
        public long getLastStepTick() { return this.lastStepTick; }
        public int getColorIndex() { return this.colorIndex; }
        public Long getLatestInterval() { return this.stepIntervals.lastOrNull(); }

        public Long getMedianInterval() {
            List<Long> recent = CollectionsKt.sorted(CollectionsKt.takeLast(this.stepIntervals, 3));
            return CollectionsKt.getOrNull(recent, recent.size() / 2);
        }

        public Integer inferSpeedLevel() {
            Long median = getMedianInterval();
            if (median == null || median < 10L || median >= 65L) {
                return null;
            }
            return RangesKt.coerceAtLeast((int) (6L - median / 10L), 1);
        }

        private void recordColorObservation(int observedColor, boolean isTickPoll) {
            if (this.colorIndex < 0 || observedColor == this.colorIndex) {
                this.colorIndex = observedColor;
                this.candidateColorIndex = -1;
            } else if (isTickPoll) {
                if (this.candidateColorIndex == observedColor) {
                    this.colorIndex = observedColor;
                    this.candidateColorIndex = -1;
                } else {
                    this.candidateColorIndex = observedColor;
                }
            }
        }

        public boolean recordObservation(
            Integer observedSlot,
            int observedColor,
            long serverTick,
            boolean isTickPoll,
            int expectedNextSlot
        ) {
            if (observedSlot == null) {
                if (isTickPoll) {
                    this.missedReadOnTick = true;
                }
                return false;
            }
            recordColorObservation(observedColor, isTickPoll);
            Long median = getMedianInterval();
            boolean recoveredFromMiss = this.missedReadOnTick
                && observedSlot == expectedNextSlot
                && this.lastStepTick >= 0L
                && median != null
                && serverTick - this.lastStepTick <= median * 3L / 2L;
            boolean validTransition = this.markerSlot >= 0 && (!this.missedReadOnTick || recoveredFromMiss);
            this.missedReadOnTick = false;
            if (observedSlot == this.markerSlot) {
                return false;
            }
            if (validTransition && this.lastStepTick >= 0L && !recoveredFromMiss) {
                this.stepIntervals.addLast(serverTick - this.lastStepTick);
                if (this.stepIntervals.size() > 5) {
                    this.stepIntervals.removeFirst();
                }
            }
            this.markerSlot = observedSlot;
            this.lastStepTick = validTransition ? serverTick : -1L;
            return validTransition;
        }
    }

    public static final class SignalChannel {
        private final boolean enchanted;
        private final String displayName;
        private final Map<ColorOption, Integer> optionSlots;
        private final int pauseSlot;
        private final StepTracker referenceTracker = new StepTracker();
        private final StepTracker ownTracker = new StepTracker();
        private final HashMap<ColorOption, Integer> currentOptions = new HashMap<>();
        private Boolean pausedFlag;
        private final ArrayDeque<Integer> heardPitches = new ArrayDeque<>();
        private MatchOption matchState = MatchOption.MATCH;
        private long resumeTick = -1L;
        private long lockedOwnTick = -1L;
        private long lockedTickOffset;

        public SignalChannel(boolean enchanted, int baseSlot) {
            this.enchanted = enchanted;
            this.displayName = enchanted ? "Enchanted" : "Normal";
            this.optionSlots = MapsKt.mapOf(
                new Pair<>(ColorOption.COLOR, baseSlot),
                new Pair<>(ColorOption.SPEED, baseSlot + 2),
                new Pair<>(ColorOption.PITCH, baseSlot + 4)
            );
            this.pauseSlot = baseSlot + 6;
        }

        public boolean isEnchanted() { return this.enchanted; }
        public String getDisplayName() { return this.displayName; }
        public Map<ColorOption, Integer> getOptionSlots() { return this.optionSlots; }
        public int getPauseSlot() { return this.pauseSlot; }
        public StepTracker getReferenceTracker() { return this.referenceTracker; }
        public StepTracker getOwnTracker() { return this.ownTracker; }
        public HashMap<ColorOption, Integer> getCurrentOptions() { return this.currentOptions; }
        public Boolean getPausedFlag() { return this.pausedFlag; }
        public void setPausedFlag(Boolean pausedFlag) { this.pausedFlag = pausedFlag; }
        public ArrayDeque<Integer> getHeardPitches() { return this.heardPitches; }
        public MatchOption getMatchState() { return this.matchState; }
        public void setMatchState(MatchOption matchState) { this.matchState = matchState; }
        public long getResumeTick() { return this.resumeTick; }
        public void setResumeTick(long resumeTick) { this.resumeTick = resumeTick; }
        public long getLockedOwnTick() { return this.lockedOwnTick; }
        public void setLockedOwnTick(long lockedOwnTick) { this.lockedOwnTick = lockedOwnTick; }
        public long getLockedTickOffset() { return this.lockedTickOffset; }
        public void setLockedTickOffset(long lockedTickOffset) { this.lockedTickOffset = lockedTickOffset; }

        public Integer inferReferencePitch() {
            if (this.heardPitches.isEmpty()) {
                return null;
            }
            Map<Integer, Integer> counts = new HashMap<>();
            List<Integer> reversed = CollectionsKt.reversed(this.heardPitches);
            for (Integer pitch : reversed) {
                counts.merge(pitch, 1, Integer::sum);
            }
            Integer bestPitch = null;
            int bestCount = -1;
            for (Integer pitch : reversed) {
                int c = counts.getOrDefault(pitch, 0);
                if (c > bestCount) {
                    bestCount = c;
                    bestPitch = pitch;
                }
            }
            return bestPitch;
        }

        public Integer resolveReferenceOption(ColorOption option) {
            return switch (option) {
                case COLOR -> this.referenceTracker.getColorIndex() >= 0 ? this.referenceTracker.getColorIndex() : null;
                case SPEED -> {
                    Integer speed = this.referenceTracker.inferSpeedLevel();
                    yield speed != null ? speed - 1 : null;
                }
                case PITCH -> inferReferencePitch();
            };
        }

        public Integer resolveOwnOption(ColorOption option) {
            Integer cached = this.currentOptions.get(option);
            if (cached != null) {
                return cached;
            }
            if (option == ColorOption.COLOR && this.ownTracker.getColorIndex() >= 0) {
                return this.ownTracker.getColorIndex();
            }
            return null;
        }

        public boolean areAllOptionsMatched() {
            for (Object item : ColorOption.getEntries()) {
                ColorOption option = (ColorOption) item;
                Integer own = resolveOwnOption(option);
                Integer ref = resolveReferenceOption(option);
                if (own == null || !own.equals(ref)) {
                    return false;
                }
            }
            return true;
        }
    }
}
