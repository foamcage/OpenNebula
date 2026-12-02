package zip.nebula.client.network.telemetry;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.Locale;
import java.util.Map;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class MacroStatsTracker {
    public final long timestamp;
    public final SnapshotStateMap observableMap;
    public Instant lastUpdateInstant;
    public Instant primaryLastUpdateInstant;
    public Instant secondaryLastUpdateInstant;
    public final MutableState uiState;
    public static final int COUNT;
    public static int count;

    public final Map getObservableMap() {
        return this.observableMap;
    }

    public final boolean isState() {
        Instant distantPast = Instant.Companion.getDISTANT_PAST();
        return this.lastUpdateInstant.compareTo(distantPast) > 0
            && this.primaryLastUpdateInstant.compareTo(distantPast) <= 0;
    }

    public static final long resolveTimestamp(MacroStatsTracker macroStatsTracker) {
        return macroStatsTracker.resolveTimestamp();
    }

    public final void processTarget() {
        long wholeSeconds = KotlinStdlib.durationInWholeSeconds(this.resolveTimestamp());
        this.processTimestamp(DurationKt.toDuration(wholeSeconds, DurationUnit.SECONDS));
        if (!this.isState()) {
            return;
        }

        Instant now = System.INSTANCE.now();
        long elapsed = KotlinStdlib.instantMinus(now, this.secondaryLastUpdateInstant);
        long interval = DurationKt.toDuration(
            ClientGeneralSettings.INSTANCE.getStatsInterval().intValue(),
            DurationUnit.MINUTES
        );
        if (KotlinStdlib.durationCompare(elapsed, interval) >= 0) {
            this.processTargetPrimary();
            this.secondaryLastUpdateInstant = now;
        }
    }

    public static int resolveCount() {
        return 14;
    }

    private long resolveTimestamp() {
        Instant distantPast = Instant.Companion.getDISTANT_PAST();
        if (this.primaryLastUpdateInstant.compareTo(distantPast) > 0) {
            return KotlinStdlib.instantMinus(this.primaryLastUpdateInstant, this.lastUpdateInstant);
        }
        if (this.lastUpdateInstant.compareTo(distantPast) <= 0) {
            return KotlinStdlib.durationZero();
        }
        return KotlinStdlib.instantMinus(System.INSTANCE.now(), this.lastUpdateInstant);
    }

    public final long getTimestamp() {
        State uiState2 = this.uiState;
        return KotlinStdlib.durationUnbox((Duration) uiState2.getValue());
    }

    @SuppressWarnings("unchecked")
    public final NamedEntry getText(String str) {
        Map observableMap2 = this.observableMap;
        Object existing = observableMap2.get(str);
        if (existing != null) {
            return (NamedEntry) existing;
        }
        NamedEntry created = new NamedEntry(this, str);
        observableMap2.put(str, created);
        return created;
    }

    public static int getCount() {
        return count;
    }

    public static void invokeWithDefaults(MacroStatsTracker macroStatsTracker, boolean flag, int idx, Object obj) {
        boolean effectiveFlag = (idx & 1) != 0 ? true : flag;
        macroStatsTracker.applyEnabled(effectiveFlag);
    }

    public static final CharSequence resolveCharSequence(NamedEntry namedEntry) {
        String name = namedEntry.getText();
        String rateFormatted = NebulaRuntime.formatTextExtra(namedEntry.getDistancePrimary());
        String totalFormatted = NebulaRuntime.formatTextExtra(namedEntry.getDistance());
        return "**" + name + "**: `" + totalFormatted + "` (" + rateFormatted + "/hr)";
    }

    @SuppressWarnings("unchecked")
    private void processTimestamp(long longVal) {
        this.uiState.setValue(KotlinStdlib.durationBox(longVal));
    }

    private void processTargetPrimary() {
        JsonObjectBuilder builder = new JsonObjectBuilder();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        String macroName = activeMacro != null && activeMacro.getMacroName() != null
            ? activeMacro.getMacroName()
            : "Unknown";

        JsonElementBuildersKt.put(builder, "macro", macroName);
        JsonElementBuildersKt.put(
            builder,
            "stats",
            KotlinStringUtils.joinToString(
                this.observableMap.values(),
                "\n",
                (Function1) item -> resolveCharSequence((NamedEntry) item)
            )
        );
        NebulaTelemetryClient.INSTANCE.sendTelemetryPayload("MACRO_REOCCURRING_STATS", builder.build());
    }

    public static void setCount(int idx) {
        count = idx;
    }

    public final void processTargetSecondary() {
        Instant distantPast = Instant.Companion.getDISTANT_PAST();
        this.lastUpdateInstant = distantPast;
        this.primaryLastUpdateInstant = distantPast;
        this.secondaryLastUpdateInstant = distantPast;
        this.processTimestamp(KotlinStdlib.durationZero());
        for (Object item : this.observableMap.values()) {
            ((NamedEntry) item).processTarget();
        }
    }

    public final void applyEnabled(boolean flag) {
        Instant now = System.INSTANCE.now();
        Instant distantPast = Instant.Companion.getDISTANT_PAST();
        if (this.primaryLastUpdateInstant.compareTo(distantPast) > 0) {
            long pauseDuration = KotlinStdlib.instantMinus(now, this.primaryLastUpdateInstant);
            if (flag && KotlinStdlib.durationCompare(pauseDuration, this.timestamp) > 0) {
                this.processTargetSecondary();
                this.lastUpdateInstant = now;
            } else {
                this.lastUpdateInstant = KotlinStdlib.instantPlus(this.lastUpdateInstant, pauseDuration);
                if (this.secondaryLastUpdateInstant.compareTo(distantPast) > 0) {
                    this.secondaryLastUpdateInstant = KotlinStdlib.instantPlus(
                        this.secondaryLastUpdateInstant, pauseDuration
                    );
                }
            }
            this.primaryLastUpdateInstant = distantPast;
        } else {
            this.lastUpdateInstant = now;
            this.secondaryLastUpdateInstant = now;
        }
        this.processTarget();
    }

    public final void processTargetAlternate() {
        if (this.lastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0) {
            this.primaryLastUpdateInstant = System.INSTANCE.now();
            this.processTarget();
        }
    }

    public final String getText() {
        return NebulaRuntime.resolveTextExtra(this.getTimestamp());
    }

    public MacroStatsTracker(long timestamp2) {
        this.timestamp = timestamp2;
        this.observableMap = SnapshotStateKt.mutableStateMapOf();
        Instant distantPast = Instant.Companion.getDISTANT_PAST();
        this.lastUpdateInstant = distantPast;
        this.primaryLastUpdateInstant = distantPast;
        this.secondaryLastUpdateInstant = distantPast;
        this.uiState = ComposeStateUtils.mutableStateOf(KotlinStdlib.durationBox(KotlinStdlib.durationZero()));
    }

    public MacroStatsTracker(long longVal, DefaultConstructorMarker defaultMarker) {
        this(longVal);
    }

    static {
        if (resolveCount() == 0) {
            setCount(114);
        }
        COUNT = 8;
    }

    public final class NamedEntry {
        public final String text;
        public final MutableState uiState;
        public long timestamp;
        public long primaryTimestamp;
        public int count;
        public final MacroStatsTracker this$0;

        public NamedEntry(MacroStatsTracker this0, String text2) {
            this.this$0 = this0;
            this.text = text2;
            this.uiState = ComposeStateUtils.mutableStateOf(0.0);
            this.timestamp = KotlinStdlib.durationZero();
            this.primaryTimestamp = KotlinStdlib.durationZero();
        }

        public final String getText() {
            return this.text;
        }

        public final void processTarget() {
            this.processDistance(0.0);
            this.count = 0;
            this.timestamp = MacroStatsTracker.resolveTimestamp(this.this$0);
            this.primaryTimestamp = this.timestamp;
        }

        public final Duration resolveCooldownDuration(double doubleVal) {
            double hourlyRate = this.getDistancePrimary();
            if (hourlyRate <= 0.0) {
                return null;
            }
            long clampedSinceLast = KotlinStdlib.durationUnbox((Duration) RangesKt.coerceIn(
                KotlinStdlib.durationBox(KotlinStdlib.durationMinus(this.this$0.getTimestamp(), this.primaryTimestamp)),
                KotlinStdlib.durationBox(KotlinStdlib.durationZero()),
                KotlinStdlib.durationBox(this.resolveTimestamp())
            ));
            long remaining = KotlinStdlib.durationMinus(
                DurationKt.toDuration(doubleVal / hourlyRate, DurationUnit.HOURS),
                clampedSinceLast
            );
            return (Duration) RangesKt.coerceAtLeast(
                KotlinStdlib.durationBox(remaining),
                KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            );
        }

        public final double getDistance() {
            State uiState2 = this.uiState;
            return ((Number) uiState2.getValue()).doubleValue();
        }

        private long resolveTimestamp() {
            if (this.count == 0) {
                return KotlinStdlib.durationZero();
            }
            long span = KotlinStdlib.durationMinus(this.primaryTimestamp, this.timestamp);
            return KotlinReflectBridge.Duration_div_UwyO8pc(span, this.count);
        }

        private long resolveTimestampPrimary() {
            long totalElapsed = KotlinStdlib.durationMinus(this.this$0.getTimestamp(), this.timestamp);
            if (this.count == 0) {
                return totalElapsed;
            }
            return KotlinStdlib.durationUnbox((Duration) ComparisonsKt.maxOf(
                KotlinStdlib.durationBox(KotlinStdlib.durationMinus(this.primaryTimestamp, this.timestamp)),
                KotlinStdlib.durationBox(KotlinStdlib.durationMinus(totalElapsed, this.resolveTimestamp()))
            ));
        }

        public final void applyDistance(double doubleVal) {
            this.processDistance(this.getDistance() + doubleVal);
            if (doubleVal == 0.0) {
                return;
            }
            this.count++;
            this.primaryTimestamp = MacroStatsTracker.resolveTimestamp(this.this$0);
            if (doubleVal > 0.0 && this.text != null) {
                recordPositiveStatGain(this.text, doubleVal);
            }
        }

        private static void recordPositiveStatGain(String entryLabel, double amount) {
            String lower = entryLabel.toLowerCase(Locale.ROOT);
            MacroBase active = MacroLifecycleManager.INSTANCE.getActiveMacro();
            String source = active != null ? active.getMacroName() : entryLabel;
            if (lower.contains("profit") || lower.contains("coin")) {
                LocalStatisticsStore.INSTANCE.recordProfit(source, amount);
            } else if (lower.contains("xp") || lower.contains("exp")) {
                LocalStatisticsStore.INSTANCE.recordExp(entryLabel, amount);
            }
        }

        @SuppressWarnings("unchecked")
        private void processDistance(double doubleVal) {
            this.uiState.setValue(Double.valueOf(doubleVal));
        }

        public final double getDistancePrimary() {
            double hours = KotlinStdlib.durationToDouble(this.resolveTimestampPrimary(), DurationUnit.HOURS);
            return hours > 0.0 ? this.getDistance() / hours : 0.0;
        }

        @Override
        public String toString() {
            return this.text + ": " + NebulaRuntime.formatTextExtra(this.getDistance());
        }

        public final void applyDistancePrimary(double doubleVal) {
            this.processDistance(doubleVal);
        }
    }
}
