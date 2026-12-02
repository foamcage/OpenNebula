package zip.nebula.client.feature.dungeonsolvers.terminal.solver;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.dungeonsolvers.terminal.FloorSevenTerminalType;
import zip.nebula.client.feature.dungeonsolvers.terminal.MelodyPlayer;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalPuzzleSolver;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalSolution;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalStateTracker;
import zip.nebula.client.feature.misc.duel.MelodyState;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class TerminalMelodyTracker {
    private static final Set<String> COMPLETION_TOKENS = SetsKt.setOf(new String[]{"3/3", "4/4", "100%"});

    private final MutableState mutableState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
    private final Regex progressRegex = new Regex("(?<!\\d)([0-4]/[34]|(?:100|[0-9]{1,2})%)(?!\\d)");

    public void reset() {
        this.setItems(CollectionsKt.emptyList());
    }

    public MelodyPlayer resolveTerminalProgress(String playerName, String message, long nowMs) {
        MelodyPlayer existing = this.findActivePlayer(playerName, nowMs);
        MatchResult match = KotlinStringUtils.regexFind(this.progressRegex, message);
        String matchedToken = match != null ? match.getValue() : null;

        boolean mentionsMelody = StringsKt.contains(message, "melody", true);
        boolean pureProgressReply = existing != null
            && matchedToken != null
            && Objects.equals(StringsKt.trim(message).toString(), matchedToken);
        if (!mentionsMelody && !pureProgressReply) {
            return null;
        }
        if (existing != null && Objects.equals(existing.getProgress(), "100%") && matchedToken != null) {
            return existing;
        }

        boolean completed = CollectionsKt.contains(COMPLETION_TOKENS, matchedToken);
        String displayProgress;
        if (completed) {
            displayProgress = "100%";
        } else if (matchedToken != null) {
            displayProgress = matchedToken;
        } else {
            displayProgress = "Opened";
        }

        long expiresAt = nowMs + (completed ? 2000L : 20000L);
        return this.upsertPlayer(new MelodyPlayer(playerName, displayProgress, expiresAt));
    }

    public void pruneExpired(long nowMs) {
        List<MelodyPlayer> active = new ArrayList<>();
        for (MelodyPlayer player : this.getItems()) {
            if (player.getExpiresAt() > nowMs) {
                active.add(player);
            }
        }
        this.setItems(active);
    }

    public void markCompleted(String playerName, long nowMs) {
        MelodyPlayer existing = this.findActivePlayer(playerName, nowMs);
        if (existing != null && !Objects.equals(existing.getProgress(), "100%")) {
            this.upsertPlayer(MelodyPlayer.copyWithDefaults(existing, null, "100%", nowMs + 2000L, 1, null));
        }
    }

    private MelodyPlayer findActivePlayer(String playerName, long nowMs) {
        for (MelodyPlayer player : this.getItems()) {
            if (StringsKt.equals(player.getName(), playerName, true) && player.getExpiresAt() > nowMs) {
                return player;
            }
        }
        return null;
    }

    private MelodyPlayer upsertPlayer(MelodyPlayer updated) {
        List<MelodyPlayer> retained = new ArrayList<>();
        for (MelodyPlayer existing : this.getItems()) {
            if (!StringsKt.equals(existing.getName(), updated.getName(), true)) {
                retained.add(existing);
            }
        }
        this.setItems(CollectionsKt.plus(retained, updated));
        return updated;
    }

    private void setItems(List<MelodyPlayer> items) {
        this.mutableState.setValue(items);
    }

    @SuppressWarnings("unchecked")
    public List<MelodyPlayer> getItems() {
        State state = this.mutableState;
        return (List<MelodyPlayer>) state.getValue();
    }

    public record MelodyProgressStep(int current, int total) {
    }

    public static final class TimingTracker {
        private long openedAtMs = -1L;
        private int totalRows;
        private int reportedRow;
        private long expiresAtMs;

        public boolean onSessionOpened(TerminalStateTracker tracker, long nowMs) {
            if (tracker.getOpenedAtMs() == this.openedAtMs) {
                return false;
            }
            this.reset();
            if (tracker.getTerminalType() != FloorSevenTerminalType.MELODY) {
                return false;
            }
            this.openedAtMs = tracker.getOpenedAtMs();
            this.totalRows = TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(tracker.getServerBoard());
            this.expiresAtMs = nowMs + 20000L;
            return true;
        }

        public MelodyProgressStep resolveStep(TerminalStateTracker tracker, TerminalSolution solution, long nowMs) {
            if (tracker.getOpenedAtMs() != this.openedAtMs || !solution.isValid()) {
                return null;
            }
            this.expiresAtMs = nowMs + 20000L;
            if (solution.isSolved()) {
                return this.resolveCompletion(nowMs, tracker.getOpenedAtMs());
            }
            MelodyState melody = solution.getMelody();
            if (melody == null) {
                return null;
            }
            int completedRows = melody.getRow() - 1;
            if (completedRows <= this.reportedRow) {
                return null;
            }
            this.reportedRow = completedRows;
            return new MelodyProgressStep(completedRows, this.totalRows);
        }

        public MelodyProgressStep resolveCurrentCompletion(long nowMs) {
            return this.resolveCompletion(nowMs, this.openedAtMs);
        }

        public MelodyProgressStep resolveCompletion(long nowMs, long targetOpenedAtMs) {
            if (this.openedAtMs != targetOpenedAtMs) {
                return null;
            }
            if (this.totalRows >= 3 && this.totalRows < 5 && this.reportedRow < this.totalRows && nowMs < this.expiresAtMs) {
                this.reportedRow = this.totalRows;
                return new MelodyProgressStep(this.totalRows, this.totalRows);
            }
            return null;
        }

        public void reset() {
            this.openedAtMs = -1L;
            this.totalRows = 0;
            this.reportedRow = 0;
            this.expiresAtMs = 0L;
        }
    }
}
