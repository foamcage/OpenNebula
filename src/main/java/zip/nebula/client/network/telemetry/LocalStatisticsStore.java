package zip.nebula.client.network.telemetry;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.io.FilesKt;
import kotlinx.datetime.LocalDate;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.network.dto.feature.ChangelogResponse;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.network.http.NebulaDashboardApiClient;

/**
 * Local file-backed dashboard statistics, leaderboard, and changelog store.
 * Persists all macro runtime, starts, failsafes, XP, profit, and daily calendar activity
 * to {@code <gameDir>/Nebula/stats.json}.
 */
public final class LocalStatisticsStore {
   public static final LocalStatisticsStore INSTANCE = new LocalStatisticsStore();

   private final Object lock = new Object();
   private final Map<String, Long> timeMacroed = new LinkedHashMap<>();
   private long totalTimeMacroed = 0L;
   private final Map<String, Integer> macroStarts = new LinkedHashMap<>();
   private int totalMacroStarts = 0;
   private final Map<String, Integer> failsafes = new LinkedHashMap<>();
   private int totalFailsafes = 0;
   private final Map<String, Double> expGained = new LinkedHashMap<>();
   private double totalExpGained = 0.0;
   private final Map<String, Double> profit = new LinkedHashMap<>();
   private double totalProfit = 0.0;
   private final Map<LocalDate, Map<String, Long>> dailyTimeMacroed = new LinkedHashMap<>();

   private volatile boolean loaded = false;
   private String activeMacroName = null;
   private long activeSegmentStartMs = 0L;
   private int tickAccumulator = 0;
   private volatile File overrideStatsFile = null;

   private LocalStatisticsStore() {}

   public void setOverrideStatsFileForTesting(File file) {
      synchronized (this.lock) {
         this.overrideStatsFile = file;
         this.loaded = false;
         this.resetInMemory();
      }
   }

   private File resolveStatsFile() {
      File override = this.overrideStatsFile;
      if (override != null) {
         return override;
      }
      return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "stats.json");
   }

   private File resolveChangelogsFile() {
      File override = this.overrideStatsFile;
      if (override != null && override.getParentFile() != null) {
         return new File(override.getParentFile(), "changelogs.json");
      }
      return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "changelogs.json");
   }

   private void resetInMemory() {
      this.timeMacroed.clear();
      this.totalTimeMacroed = 0L;
      this.macroStarts.clear();
      this.totalMacroStarts = 0;
      this.failsafes.clear();
      this.totalFailsafes = 0;
      this.expGained.clear();
      this.totalExpGained = 0.0;
      this.profit.clear();
      this.totalProfit = 0.0;
      this.dailyTimeMacroed.clear();
      this.activeMacroName = null;
      this.activeSegmentStartMs = 0L;
      this.tickAccumulator = 0;
   }

   public void load() {
      synchronized (this.lock) {
         this.loaded = true;
         File file = this.resolveStatsFile();
         if (file == null) {
            return;
         }

         if (!file.isFile()) {
            this.saveLocked();
            return;
         }

         try {
            String raw = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            if (raw == null || raw.isBlank()) {
               this.saveLocked();
               return;
            }

            Json json = NebulaRuntime.getJSON();
            Statistics stats = (Statistics) json.decodeFromString(Statistics.Serializer.INSTANCE, raw);
            if (stats != null) {
               this.applyLoadedStatisticsLocked(stats);
            }
         } catch (Throwable t) {
            NebulaClient.LOGGER.warn("Failed to load local stats from {}, initializing defaults", file, t);
            this.saveLocked();
         }
      }
   }

   @SuppressWarnings("unchecked")
   private void applyLoadedStatisticsLocked(Statistics stats) {
      this.timeMacroed.clear();
      if (stats.timeMacroed != null) {
         for (Map.Entry<?, ?> e : ((Map<?, ?>) stats.timeMacroed).entrySet()) {
            if (e.getKey() != null && e.getValue() instanceof Number n) {
               this.timeMacroed.put(e.getKey().toString(), n.longValue());
            }
         }
      }
      this.totalTimeMacroed = stats.totalTimeMacroed;
      if (this.totalTimeMacroed <= 0L && !this.timeMacroed.isEmpty()) {
         long sum = 0L;
         for (Long v : this.timeMacroed.values()) {
            sum += v;
         }
         this.totalTimeMacroed = sum;
      }

      this.macroStarts.clear();
      if (stats.macroStarts != null) {
         for (Map.Entry<?, ?> e : ((Map<?, ?>) stats.macroStarts).entrySet()) {
            if (e.getKey() != null && e.getValue() instanceof Number n) {
               this.macroStarts.put(e.getKey().toString(), n.intValue());
            }
         }
      }
      this.totalMacroStarts = stats.totalMacroStarts;

      this.failsafes.clear();
      if (stats.failsafes != null) {
         for (Map.Entry<?, ?> e : ((Map<?, ?>) stats.failsafes).entrySet()) {
            if (e.getKey() != null && e.getValue() instanceof Number n) {
               this.failsafes.put(e.getKey().toString(), n.intValue());
            }
         }
      }
      this.totalFailsafes = stats.totalFailsafes;

      this.expGained.clear();
      if (stats.expGained != null) {
         for (Map.Entry<?, ?> e : ((Map<?, ?>) stats.expGained).entrySet()) {
            if (e.getKey() != null && e.getValue() instanceof Number n) {
               this.expGained.put(e.getKey().toString(), n.doubleValue());
            }
         }
      }
      this.totalExpGained = stats.totalExpGained;

      this.profit.clear();
      if (stats.profit != null) {
         for (Map.Entry<?, ?> e : ((Map<?, ?>) stats.profit).entrySet()) {
            if (e.getKey() != null && e.getValue() instanceof Number n) {
               this.profit.put(e.getKey().toString(), n.doubleValue());
            }
         }
      }
      this.totalProfit = stats.totalProfit;

      this.dailyTimeMacroed.clear();
      if (stats.dailyTimeMacroed != null) {
         for (Map.Entry<?, ?> e : ((Map<?, ?>) stats.dailyTimeMacroed).entrySet()) {
            if (e.getKey() instanceof LocalDate date && e.getValue() instanceof Map<?, ?> inner) {
               Map<String, Long> copy = new LinkedHashMap<>();
               for (Map.Entry<?, ?> ie : inner.entrySet()) {
                  if (ie.getKey() != null && ie.getValue() instanceof Number n) {
                     copy.put(ie.getKey().toString(), n.longValue());
                  }
               }
               this.dailyTimeMacroed.put(date, copy);
            }
         }
      }
   }

   private void ensureLoadedLocked() {
      if (!this.loaded) {
         this.load();
      }
   }

   public boolean save() {
      synchronized (this.lock) {
         this.flushActiveRuntimeLocked();
         return this.saveLocked();
      }
   }

   private boolean saveLocked() {
      File file = this.resolveStatsFile();
      if (file == null) {
         return false;
      }

      try {
         Path target = file.toPath();
         Path parent = target.getParent();
         if (parent != null) {
            Files.createDirectories(parent);
         }

         Statistics snapshot = this.buildSnapshotLocked(false);
         String encoded = NebulaRuntime.getJSON().encodeToString(Statistics.Serializer.INSTANCE, snapshot);
         Path temp = target.resolveSibling(file.getName() + ".tmp");
         Files.writeString(temp, encoded, StandardCharsets.UTF_8);
         try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (Throwable ignored) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
         }
         return true;
      } catch (Throwable t) {
         NebulaClient.LOGGER.warn("Failed to save local stats to {}", file, t);
         return false;
      }
   }

   private static LocalDate todayLocalDate() {
      java.time.LocalDate now = java.time.LocalDate.now(ZoneId.systemDefault());
      return new LocalDate(now.getYear(), now.getMonthValue(), now.getDayOfMonth());
   }

   private void flushActiveRuntimeLocked() {
      if (this.activeMacroName != null && this.activeSegmentStartMs > 0L) {
         long now = System.currentTimeMillis();
         long delta = now - this.activeSegmentStartMs;
         if (delta > 0L) {
            this.addMacroTimeLocked(this.activeMacroName, delta);
         }
         this.activeSegmentStartMs = now;
      }
   }

   private void addMacroTimeLocked(String macroName, long durationMs) {
      if (macroName == null || macroName.isBlank() || durationMs <= 0L) {
         return;
      }
      this.timeMacroed.merge(macroName, durationMs, Long::sum);
      this.totalTimeMacroed += durationMs;

      LocalDate today = todayLocalDate();
      Map<String, Long> dayMap = this.dailyTimeMacroed.computeIfAbsent(today, k -> new LinkedHashMap<>());
      dayMap.merge(macroName, durationMs, Long::sum);
   }

   public void recordMacroStart(String macroName) {
      if (macroName == null || macroName.isBlank()) {
         return;
      }
      synchronized (this.lock) {
         this.ensureLoadedLocked();
         this.macroStarts.merge(macroName, 1, Integer::sum);
         this.totalMacroStarts++;
         this.activeMacroName = macroName;
         this.activeSegmentStartMs = System.currentTimeMillis();
         this.saveLocked();
      }
   }

   public void recordMacroTime(String macroName, long durationMs) {
      if (macroName == null || macroName.isBlank() || durationMs <= 0L) {
         return;
      }
      synchronized (this.lock) {
         this.ensureLoadedLocked();
         this.addMacroTimeLocked(macroName, durationMs);
         this.saveLocked();
      }
   }

   public void recordFailsafe(String failsafeName) {
      String key = (failsafeName == null || failsafeName.isBlank()) ? "Unknown" : failsafeName.trim();
      synchronized (this.lock) {
         this.ensureLoadedLocked();
         this.failsafes.merge(key, 1, Integer::sum);
         this.totalFailsafes++;
         this.saveLocked();
      }
   }

   public void recordExp(String skillOrMacro, double amount) {
      if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0.0) {
         return;
      }
      String key = (skillOrMacro == null || skillOrMacro.isBlank()) ? "General" : skillOrMacro.trim();
      synchronized (this.lock) {
         this.ensureLoadedLocked();
         this.expGained.merge(key, amount, Double::sum);
         this.totalExpGained += amount;
         this.saveLocked();
      }
   }

   public void recordProfit(String source, double amount) {
      if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0.0) {
         return;
      }
      String key = (source == null || source.isBlank()) ? "General" : source.trim();
      synchronized (this.lock) {
         this.ensureLoadedLocked();
         this.profit.merge(key, amount, Double::sum);
         this.totalProfit += amount;
         this.saveLocked();
      }
   }

   public void recordTelemetryPayload(String eventType, JsonObject payload) {
      if (eventType == null || payload == null) {
         return;
      }
      String upper = eventType.toUpperCase(Locale.ROOT);
      if (upper.contains("FAILSAFE")) {
         String name = readStringField(payload, "failsafe", readStringField(payload, "reason", "Failsafe"));
         this.recordFailsafe(name);
      }
      double exp = readDoubleField(payload, "exp", readDoubleField(payload, "expGained", 0.0));
      if (exp > 0.0) {
         String source = readStringField(payload, "macro", readStringField(payload, "skill", "General"));
         this.recordExp(source, exp);
      }
      double coins = readDoubleField(payload, "profit", readDoubleField(payload, "coins", 0.0));
      if (coins > 0.0) {
         String source = readStringField(payload, "macro", "General");
         this.recordProfit(source, coins);
      }
   }

   private static String readStringField(JsonObject obj, String key, String fallback) {
      try {
         JsonElement el = obj.get(key);
         if (el instanceof JsonPrimitive p) {
            String content = p.getContent();
            if (content != null && !content.isBlank()) {
               return content;
            }
         }
      } catch (Throwable ignored) {
      }
      return fallback;
   }

   private static double readDoubleField(JsonObject obj, String key, double fallback) {
      try {
         JsonElement el = obj.get(key);
         if (el instanceof JsonPrimitive p) {
            Double parsed = JsonElementKt.getDoubleOrNull(p);
            if (parsed != null) {
               return parsed;
            }
         }
      } catch (Throwable ignored) {
      }
      return fallback;
   }

   public void flushAndSaveOnShutdown() {
      synchronized (this.lock) {
         if (!this.loaded) {
            return;
         }
         this.flushActiveRuntimeLocked();
         this.activeMacroName = null;
         this.activeSegmentStartMs = 0L;
         this.saveLocked();
      }
   }

   public Statistics getSnapshot() {
      synchronized (this.lock) {
         this.ensureLoadedLocked();
         return this.buildSnapshotLocked(true);
      }
   }

   private Statistics buildSnapshotLocked(boolean includeLiveActive) {
      Map<String, Long> timeCopy = new LinkedHashMap<>(this.timeMacroed);
      long totalTimeCopy = this.totalTimeMacroed;
      Map<LocalDate, Map<String, Long>> dailyCopy = new LinkedHashMap<>();
      for (Map.Entry<LocalDate, Map<String, Long>> e : this.dailyTimeMacroed.entrySet()) {
         dailyCopy.put(e.getKey(), new LinkedHashMap<>(e.getValue()));
      }

      if (includeLiveActive && this.activeMacroName != null && this.activeSegmentStartMs > 0L) {
         long delta = System.currentTimeMillis() - this.activeSegmentStartMs;
         if (delta > 0L) {
            timeCopy.merge(this.activeMacroName, delta, Long::sum);
            totalTimeCopy += delta;
            LocalDate today = todayLocalDate();
            Map<String, Long> dayMap = dailyCopy.computeIfAbsent(today, k -> new LinkedHashMap<>());
            dayMap.merge(this.activeMacroName, delta, Long::sum);
         }
      }

      return new Statistics(
         timeCopy,
         totalTimeCopy,
         new LinkedHashMap<>(this.macroStarts),
         this.totalMacroStarts,
         new LinkedHashMap<>(this.failsafes),
         this.totalFailsafes,
         new LinkedHashMap<>(this.expGained),
         this.totalExpGained,
         new LinkedHashMap<>(this.profit),
         this.totalProfit,
         dailyCopy
      );
   }

   public ProfileLeaderboardSummary getLeaderboardSummary() {
      Statistics stats = this.getSnapshot();
      return new ProfileLeaderboardSummary(1, 1, stats.getTotalTimeMacroed(), stats.getTimeMacroed(), false);
   }

   public List<ProfileChangelog> getChangelogs() {
      try {
         File file = this.resolveChangelogsFile();
         if (file != null && file.isFile()) {
            String raw = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            if (raw != null && !raw.isBlank()) {
               List<?> responses = (List<?>) NebulaRuntime.getJSON()
                  .decodeFromString(new ArrayListSerializer(ChangelogResponse.COMPANION.createSerializer()), raw);
               List<ProfileChangelog> out = new ArrayList<>();
               for (Object item : responses) {
                  if (item instanceof ChangelogResponse cr && NebulaDashboardApiClient.canHandleChangelogResponse(cr)) {
                     out.add(NebulaDashboardApiClient.resolveEntry(cr));
                  }
               }
               if (!out.isEmpty()) {
                  return out;
               }
            }
         }
      } catch (Throwable t) {
         NebulaClient.LOGGER.warn("Failed to read local changelogs.json; using built-in notes", t);
      }

      List<ProfileChangelog> defaults = new ArrayList<>();
      defaults.add(
         new ProfileChangelog(
            "opennebula-2.5.10-local",
            NebulaClient.VERSION,
            "OpenNebula " + NebulaClient.VERSION,
            "Standalone open-source release with local persistence",
            "### What's New\n"
               + "- **Local Dashboard & Stats**: Macro time, starts, failsafes, XP, profit, and the 30-day activity calendar are tracked and persisted locally in `Nebula/stats.json`.\n"
               + "- **Full Settings & Config Persistence**: Client and module configs save cleanly to JSON inside `.minecraft/Nebula/`.\n"
               + "- **SVG Icon & Compose UI Fixes**: Fixed SVG contour rasterization, Compose state recomposition casts, and dropdown popups.\n"
               + "- **Standalone Local Profile**: Runs completely locally with full `DEV` access and zero external auth dependencies.",
            "2026-12-01T00:00:00Z"
         )
      );
      return Collections.unmodifiableList(defaults);
   }

   @Subscribe
   public final void onMacroStarted(MacroLifecycleEvent.Started event) {
      if (event == null || event.getMacro() == null) {
         return;
      }
      this.recordMacroStart(event.getMacro().getMacroName());
   }

   @Subscribe
   public final void onMacroResumed(MacroLifecycleEvent.Resumed event) {
      if (event == null || event.getMacro() == null) {
         return;
      }
      String name = event.getMacro().getMacroName();
      synchronized (this.lock) {
         this.ensureLoadedLocked();
         if (this.activeMacroName != null && !this.activeMacroName.equals(name)) {
            this.flushActiveRuntimeLocked();
         }
         this.activeMacroName = name;
         this.activeSegmentStartMs = System.currentTimeMillis();
      }
   }

   @Subscribe
   public final void onMacroStopped(MacroLifecycleEvent.Stopped event) {
      synchronized (this.lock) {
         if (!this.loaded) {
            this.ensureLoadedLocked();
         }
         this.flushActiveRuntimeLocked();
         this.activeMacroName = null;
         this.activeSegmentStartMs = 0L;
         this.saveLocked();
      }
   }

   @Subscribe
   public final void onFailsafeTriggered(FailsafeTriggerEvent event) {
      if (event == null) {
         return;
      }
      String name = event.getDetector() != null ? event.getDetector().getFailsafeName() : "Failsafe";
      this.recordFailsafe(name);
   }

   @Subscribe
   public final void onFailsafeAlert(FailsafeAlertEvent event) {
      if (event == null) {
         return;
      }
      if (event.getReason() != null && !event.getReason().isBlank()) {
         this.recordFailsafe(event.getReason());
      }
   }

   @Subscribe
   public final void onClientTick(ClientTickEvent.Start event) {
      if (this.activeMacroName == null) {
         return;
      }
      if (++this.tickAccumulator >= 600) {
         this.tickAccumulator = 0;
         synchronized (this.lock) {
            if (this.activeMacroName != null) {
               this.flushActiveRuntimeLocked();
               this.saveLocked();
            }
         }
      }
   }
}
