package zip.nebula.client.network.telemetry;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.Map;
import kotlin.Unit;
import kotlin.comparisons.ComparisonsKt;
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
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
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
      return this.lastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0 && this.primaryLastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0;
   }

   public static final long resolveTimestamp(MacroStatsTracker macroStatsTracker) {
      return macroStatsTracker.resolveTimestamp();
   }

   public final void processTarget() {
      this.processTimestamp(DurationKt.toDuration(KotlinStdlib.durationInWholeSeconds(this.resolveTimestamp()), DurationUnit.SECONDS));
      if (this.lastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0 && this.primaryLastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0) {
         Instant instant = System.INSTANCE.now();
         if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, this.secondaryLastUpdateInstant), DurationKt.toDuration(ClientGeneralSettings.INSTANCE.getStatsInterval().intValue(), DurationUnit.MINUTES))
            >= 0) {
            this.processTargetPrimary();
            this.secondaryLastUpdateInstant = instant;
         }
      }
   }

   public static int resolveCount() {
      return 14;
   }

   private long resolveTimestamp() {
      return this.primaryLastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0
         ? KotlinStdlib.instantMinus(this.primaryLastUpdateInstant, this.lastUpdateInstant)
         : (
            this.lastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0
               ? KotlinStdlib.durationZero()
               : KotlinStdlib.instantMinus(System.INSTANCE.now(), this.lastUpdateInstant)
         );
   }

   public final long getTimestamp() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return KotlinStdlib.durationUnbox((Duration)uiState2.getValue());
   }

   public final MacroStatsTracker.NamedEntry getText(String str) {
      Map observableMap2 = this.observableMap;
      Object obj = observableMap2.get(str);
      Object item;
      if (obj == null) {
         MacroStatsTracker.NamedEntry namedEntry = new MacroStatsTracker.NamedEntry(this, str);
         observableMap2.put(str, namedEntry);
         item = namedEntry;
      } else {
         item = obj;
      }

      return (MacroStatsTracker.NamedEntry)item;
   }

   public static int getCount() {
      return count;
   }

   public static void invokeWithDefaults(MacroStatsTracker macroStatsTracker, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      macroStatsTracker.applyEnabled(flag);
   }

   public static final CharSequence resolveCharSequence(MacroStatsTracker.NamedEntry namedEntry) {
      String text = namedEntry.getText();
      String str = NebulaRuntime.formatTextExtra(namedEntry.getDistancePrimary());
      String text2 = NebulaRuntime.formatTextExtra(namedEntry.getDistance());
      String text3 = text;
      return "**" + text3 + "**: `" + text2 + "` (" + str + "/hr)";
   }

   private void processTimestamp(long longVal) {
      MutableState uiState2 = this.uiState;
      Duration duration = KotlinStdlib.durationBox(longVal);
      uiState2.setValue(duration);
   }

   private void processTargetPrimary() {
      JsonObjectBuilder jsonObjectBuilder;
      NebulaTelemetryClient nebulaTelemetryClient;
      String str;
      String text2;
      label15: {
         jsonObjectBuilder = new JsonObjectBuilder();
         str = "MACRO_REOCCURRING_STATS";
         nebulaTelemetryClient = NebulaTelemetryClient.INSTANCE;
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            text2 = activeMacro.getMacroName();
            if (text2 != null) {
               break label15;
            }
         }

         text2 = "Unknown";
      }

      JsonElementBuildersKt.put(jsonObjectBuilder, "macro", text2);
      JsonElementBuildersKt.put(
         jsonObjectBuilder,
         "stats",
         KotlinStringUtils.joinToString(this.observableMap.values(), "\n", ((kotlin.jvm.functions.Function1) namedEntry -> MacroStatsTracker.resolveCharSequence((MacroStatsTracker.NamedEntry) namedEntry)))
      );
      nebulaTelemetryClient.sendTelemetryPayload(str, jsonObjectBuilder.build());
   }

   public static void setCount(int idx) {
      count = idx;
   }

   public final void processTargetSecondary() {
      this.lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      this.primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      this.secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      this.processTimestamp(KotlinStdlib.durationZero());
      Iterable values = this.observableMap.values();

      for (Object item : values) {
         MacroStatsTracker.NamedEntry namedEntry = (MacroStatsTracker.NamedEntry)item;
         namedEntry.processTarget();
      }
   }

   public final void applyEnabled(boolean flag) {
      Instant instant = System.INSTANCE.now();
      if (this.primaryLastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0) {
         long val = KotlinStdlib.instantMinus(instant, this.primaryLastUpdateInstant);
         if (flag && KotlinStdlib.durationCompare(val, this.timestamp) > 0) {
            this.processTargetSecondary();
            this.lastUpdateInstant = instant;
         } else {
            this.lastUpdateInstant = KotlinStdlib.instantPlus(this.lastUpdateInstant, val);
            if (this.secondaryLastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0) {
               this.secondaryLastUpdateInstant = KotlinStdlib.instantPlus(this.secondaryLastUpdateInstant, val);
            }
         }

         this.primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      } else {
         this.lastUpdateInstant = instant;
         this.secondaryLastUpdateInstant = instant;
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
      this.lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      this.primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      this.secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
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
         double distancePrimary = this.getDistancePrimary();
         if (distancePrimary <= 0.0) {
            return null;
         } else {
            long val = KotlinStdlib.durationUnbox((Duration)RangesKt.coerceIn(
                  KotlinStdlib.durationBox(KotlinStdlib.durationMinus(this.this$0.getTimestamp(), this.primaryTimestamp)),
                  KotlinStdlib.durationBox(KotlinStdlib.durationZero()),
                  KotlinStdlib.durationBox(this.resolveTimestamp())
               ));
            return (Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(KotlinStdlib.durationMinus(DurationKt.toDuration(doubleVal / distancePrimary, DurationUnit.HOURS), val)),
               KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            );
         }
      }

      public final double getDistance() {
         androidx.compose.runtime.State uiState2 = this.uiState;
         return ((Number)uiState2.getValue()).doubleValue();
      }

      private long resolveTimestamp() {
         return this.count == 0
            ? KotlinStdlib.durationZero()
            : KotlinReflectBridge.Duration_div_UwyO8pc(KotlinStdlib.durationMinus(this.primaryTimestamp, this.timestamp), this.count);
      }

      private long resolveTimestampPrimary() {
         long val = KotlinStdlib.durationMinus(this.this$0.getTimestamp(), this.timestamp);
         return this.count == 0
            ? val
            : KotlinStdlib.durationUnbox((Duration)ComparisonsKt.maxOf(
                  KotlinStdlib.durationBox(KotlinStdlib.durationMinus(this.primaryTimestamp, this.timestamp)),
                  KotlinStdlib.durationBox(KotlinStdlib.durationMinus(val, this.resolveTimestamp()))
               ));
      }

      public final void applyDistance(double doubleVal) {
         this.processDistance(this.getDistance() + doubleVal);
         if (doubleVal != 0.0) {
            int idx = this.count++;
            this.primaryTimestamp = MacroStatsTracker.resolveTimestamp(this.this$0);
            if (doubleVal > 0.0 && this.text != null) {
               String lower = this.text.toLowerCase(java.util.Locale.ROOT);
               MacroBase active = MacroLifecycleManager.INSTANCE.getActiveMacro();
               String source = active != null ? active.getMacroName() : this.text;
               if (lower.contains("profit") || lower.contains("coin")) {
                  LocalStatisticsStore.INSTANCE.recordProfit(source, doubleVal);
               } else if (lower.contains("xp") || lower.contains("exp")) {
                  LocalStatisticsStore.INSTANCE.recordExp(this.text, doubleVal);
               }
            }
         }
      }

      private void processDistance(double doubleVal) {
         MutableState uiState2 = this.uiState;
         Double value = doubleVal;
         uiState2.setValue(value);
      }

      public final double getDistancePrimary() {
         double value = KotlinStdlib.durationToDouble(this.resolveTimestampPrimary(), DurationUnit.HOURS);
         return value > 0.0 ? this.getDistance() / value : 0.0;
      }

      public NamedEntry(MacroStatsTracker this0, String text2) {
         this.this$0 = this0;
         this.text = text2;
         this.uiState = ComposeStateUtils.mutableStateOf(0.0);
         this.timestamp = KotlinStdlib.durationZero();
         this.primaryTimestamp = KotlinStdlib.durationZero();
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
