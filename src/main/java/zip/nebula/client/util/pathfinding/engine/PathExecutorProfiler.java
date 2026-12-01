package zip.nebula.client.util.pathfinding.engine;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.feature.debug.DebugLogStore;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
public final class PathExecutorProfiler {
   public static final PathExecutorProfiler INSTANCE = new PathExecutorProfiler();
   public static final EnumEntries ENUM_ENTRIES = PathExecutorProfiler.ExecutionStage.getEntries();
   public static final long[] timestampArray = new long[ENUM_ENTRIES.size()];
   public static final int[] ORDINAL_MAP = new int[ENUM_ENTRIES.size()];
   public static final long[] activeTimestampArray = new long[ENUM_ENTRIES.size()];
   public static final long[] currentTimestampArray = new long[ENUM_ENTRIES.size()];
   public static final long[] primaryTimestampArray = new long[100];
   public static boolean active;
   public static boolean currentActive;
   public static int counter;
   public static int activeCounter;
   public static int currentCounter;
   public static int primaryCounter;
   public static long lastTimestamp;
   public static long activeLastTimestamp;
   public static double threshold;
   public static long currentLastTimestamp;
   public static long primaryLastTimestamp;
   public static long secondaryLastTimestamp;
   public static int secondaryCounter;
   public static int cachedCounter;
   public static long cachedLastTimestamp;
   public static int nextCounter;
   public static int pendingCounter;
   public static long nextLastTimestamp;
   public static long pendingLastTimestamp;
   public static int targetCounter;
   public static long targetLastTimestamp;
   public static long latestLastTimestamp;
   public static long previousLastTimestamp;
   public static long initialLastTimestamp;
   public static long defaultLastTimestamp;
   public static long fallbackLastTimestamp;
   public static long effectiveLastTimestamp;
   public static long resolvedLastTimestamp;
   public static long trackedLastTimestamp;
   public static long updatedLastTimestamp;
   public static long filteredLastTimestamp;
   public static long computedLastTimestamp;
   public static long checkedLastTimestamp;
   public static long matchedLastTimestamp;
   public static long selectedLastTimestamp;
   public static boolean primaryActive;
   public static boolean secondaryActive;
   public static String walk = "walk";
   public static String label;
   public static final AtomicLong atomicCounter = new AtomicLong();
   public static final AtomicLong activeAtomicCounter = new AtomicLong();
   public static final AtomicLong currentAtomicCounter = new AtomicLong();
   public static String noPathExecutor = "No path executor timings yet.";
   public static String activeLabel;

   public static final CharSequence formatCharSequence(Pair pair) {
      Locale ROOT = Locale.ROOT;
      String str = "%s %.1f";
      Object[] objs = new Object[]{pair.getFirst(), ((Number)pair.getSecond()).doubleValue() / 1000000.0};
      return String.format(ROOT, str, objs);
   }

   private void handleExecutorProfiler(long longVal, long longVal2) {
      Iterable indices = CollectionsKt.getIndices(ENUM_ENTRIES);
      Collection list = new ArrayList();

      for (Object item : indices) {
         int idx = ((Number)item).intValue();
         if (currentTimestampArray[idx] > 0L) {
            list.add(item);
         }
      }

      indices = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));

      for (Object item2 : indices) {
         int index = ((Number)item2).intValue();
         list.add(TuplesKt.to(((PathExecutorProfiler.ExecutionStage)ENUM_ENTRIES.get(index)).getLabel(), currentTimestampArray[index]));
      }

      Collection collection = (List)list;
      indices = CollectionsKt.listOf(TuplesKt.to("search", primaryLastTimestamp));
      Collection collection2 = collection;
      list = new ArrayList();

      for (Object item3 : indices) {
         Pair pair2 = (Pair)item3;
         if (((Number)pair2.getSecond()).longValue() > 0L) {
            list.add(item3);
         }
      }

      indices = CollectionsKt.plus(collection2, (List)list);
      String str = KotlinStdlib.joinToString(CollectionsKt.sortedWith(indices, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpB1;
         Comparable cmpSecond = (Long)cmpPair.getSecond();
         cmpPair = (Pair)_cmpA1;
         Comparable cmpComparable = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable, (Long)cmpPair.getSecond());
      })), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pair -> PathExecutorProfiler.formatCharSequence((kotlin.Pair) pair)), 31);
      PathExecutorProfiler pathExecutorProfiler = this;
      Locale ROOT = Locale.ROOT;
      String text = "slow tick %.1f ms: %s, other %.1f, %s";
      Object[] objs = new Object[4];
      objs[0] = (double)longVal / 1000000.0;
      Object[] objs2 = objs;
      byte sizeDp = 1;
      CharSequence text2 = str;
      Object obj;
      if (text2.length() == 0) {
         byte sizeDp2 = 1;
         String text3 = "nothing measured";
         pathExecutorProfiler = this;
         objs2 = objs;
         sizeDp = sizeDp2;
         obj = text3;
      } else {
         obj = text2;
      }

      objs2[sizeDp] = obj;
      objs[2] = (double)longVal2 / 1000000.0;
      objs[3] = this.formatNone(walk, label);
      pathExecutorProfiler.handleText(String.format(ROOT, text, objs), true);
   }

   private void handleText(String str, boolean flag) {
      long nowMs = System.currentTimeMillis();
      if (flag) {
         if (nowMs - selectedLastTimestamp < 2000L) {
            return;
         }

         selectedLastTimestamp = nowMs;
      }

      activeLabel = str;
      this.handlePathPerf(str);
   }

   private void handleExecutorProfiler(long longVal) {
      initialLastTimestamp = longVal;
      if (previousLastTimestamp != 0L) {
         latestLastTimestamp = latestLastTimestamp + (longVal - previousLastTimestamp);
         previousLastTimestamp = 0L;
      }

      if (active) {
         Pair pair = this.resolvePairValue();
         long val = ((Number)pair.component1()).longValue();
         long val2 = ((Number)pair.component2()).longValue();
         effectiveLastTimestamp = val;
         resolvedLastTimestamp = val2;
      }
   }

   public final void updateExecutorProfiler() {
      if (this.shouldExecutorProfilerNow() && MinecraftAccessor.getInstance().isSameThread()) {
         this.updateExecutorProfilerNow();
         this.handleExecutorProfilerNow(System.nanoTime());
         KotlinReflectBridge.ArraysKt_fill$default_3(currentTimestampArray, 0L, 0, 0, 6, null);
         primaryLastTimestamp = 0L;
         secondaryLastTimestamp = 0L;
         currentActive = true;
      }
   }

   private void updateExecutorProfilerNow() {
      if (!primaryActive) {
         this.updateExecutorProfilerFast();
      }

      primaryActive = true;
   }

   private static final double resolveExecutionStage(PathExecutorProfiler.ExecutionStage executionStage) {
      return (double)timestampArray[executionStage.ordinal()] / 1000000.0 / (double)activeCounter;
   }

   private void handleText(String str) {
      if (active && (activeCounter != 0 || this.shouldExecutorProfilerSafe())) {
         long nowNanos = System.nanoTime();
         if (previousLastTimestamp != 0L) {
            latestLastTimestamp = latestLastTimestamp + (nowNanos - previousLastTimestamp);
            previousLastTimestamp = nowNanos;
         }

         Pair pair = initialLastTimestamp != 0L ? TuplesKt.to(effectiveLastTimestamp, resolvedLastTimestamp) : this.resolvePairValue();
         long val = ((Number)pair.component1()).longValue();
         long val2 = ((Number)pair.component2()).longValue();
         Runtime runtime = Runtime.getRuntime();
         long val3 = (runtime.totalMemory() - runtime.freeMemory()) / (long)1048576;
         long val4 = runtime.maxMemory() / (long)1048576;
         StringBuilder sb = new StringBuilder();
         StringBuilder stringBuilder = sb;
         Locale ROOT = Locale.ROOT;
         String text = "%s, %d ticks in %.1fs, %s";
         Object[] objs = new Object[]{str, activeCounter, (double)latestLastTimestamp / 1.0E9, INSTANCE.formatNone(walk, label)};
         sb.append(String.format(ROOT, text, objs));
         if (activeCounter > 0) {
            long[] longVals = Arrays.copyOf(primaryTimestampArray, activeCounter);
            ArraysKt.sort(longVals);
            Locale ROOT2 = Locale.ROOT;
            String text2 = " | tick avg %.2f p95 %.2f max %.2f ms";
            Object[] objs2 = new Object[]{
               ArraysKt.average(longVals) / 1000000.0, (double)longVals[(activeCounter - 1) * 95 / 100] / 1000000.0, (double)ArraysKt.last(longVals) / 1000000.0
            };
            sb.append(String.format(ROOT2, text2, objs2));
            sb.append(" | per tick ms:");
            Iterable iterable = ENUM_ENTRIES;
            Collection list = new ArrayList();

            for (Object item : iterable) {
               PathExecutorProfiler.ExecutionStage executionStage = (PathExecutorProfiler.ExecutionStage)item;
               if (executionStage.isActive() && executionStage != PathExecutorProfiler.ExecutionStage.DEBUG_LOGS) {
                  list.add(item);
               }
            }

            for (PathExecutorProfiler.ExecutionStage executionStage2 : ((Iterable<PathExecutorProfiler.ExecutionStage>)((List)list))) {
               Locale ROOT3 = Locale.ROOT;
               String text3 = " %s %.3f";
               Object[] objs3 = new Object[]{executionStage2.getLabel(), resolveExecutionStage(executionStage2)};
               stringBuilder.append(String.format(ROOT3, text3, objs3));
            }

            Locale ROOT4 = Locale.ROOT;
            String text4 = " other %.3f";
            objs2 = new Object[]{(double)currentLastTimestamp / 1000000.0 / (double)activeCounter};
            stringBuilder.append(String.format(ROOT4, text4, objs2));
            if (currentCounter > 0) {
               Locale ROOT5 = Locale.ROOT;
               String text5 = " | prediction max %.2f ms, over budget (%.1f ms) %d%%, %.0f sim ticks/plan";
               objs2 = new Object[]{
                  resolveExecutionStageNow(PathExecutorProfiler.ExecutionStage.PLANNING),
                  threshold,
                  primaryCounter * 100 / currentCounter,
                  (double)lastTimestamp / (double)currentCounter
               };
               stringBuilder.append(String.format(ROOT5, text5, objs2));
            }

            if (activeLastTimestamp > 0L) {
               Locale ROOT6 = Locale.ROOT;
               String text6 = ", %.0f replayed/plan";
               objs2 = new Object[]{(double)activeLastTimestamp / (double)currentCounter};
               stringBuilder.append(String.format(ROOT6, text6, objs2));
            }

            Locale ROOT7 = Locale.ROOT;
            String text7 = " | logs %.1f lines/tick %.3f ms/tick";
            objs2 = new Object[]{(double)secondaryCounter / (double)activeCounter, resolveExecutionStage(PathExecutorProfiler.ExecutionStage.DEBUG_LOGS)};
            stringBuilder.append(String.format(ROOT7, text7, objs2));
         }

         if (cachedCounter > 0) {
            ROOT = Locale.ROOT;
            text = ", %d lines between ticks %.1f ms";
            objs = new Object[]{cachedCounter, (double)cachedLastTimestamp / 1000000.0};
            stringBuilder.append(String.format(ROOT, text, objs));
         }

         if (matchedLastTimestamp > 0L) {
            ROOT = Locale.ROOT;
            text = ", log list updates %d %.1f ms";
            objs = new Object[]{matchedLastTimestamp, (double)checkedLastTimestamp / 1000000.0};
            stringBuilder.append(String.format(ROOT, text, objs));
         }

         PathExecutorProfiler.ExecutionStage[] executionStages = new PathExecutorProfiler.ExecutionStage[]{PathExecutorProfiler.ExecutionStage.START, PathExecutorProfiler.ExecutionStage.RECALCULATION, PathExecutorProfiler.ExecutionStage.FLY_SEARCH};

         for (PathExecutorProfiler.ExecutionStage executionStage3 : CollectionsKt.listOf(executionStages)) {
            int idx = ORDINAL_MAP[executionStage3.ordinal()];
            if (idx > 0) {
               Locale ROOT8 = Locale.ROOT;
               String text8 = " | %s %dx avg %.1f max %.1f ms";
               Object[] objs4 = new Object[]{
                  executionStage3.getLabel(), idx, (double)timestampArray[executionStage3.ordinal()] / 1000000.0 / (double)idx, resolveExecutionStageNow(executionStage3)
               };
               stringBuilder.append(String.format(ROOT8, text8, objs4));
            }
         }

         if (nextCounter > 0) {
            stringBuilder.append(" | failed searches " + nextCounter);
         }

         if (pendingCounter > 0) {
            ROOT = Locale.ROOT;
            text = " | frames %d avg %.1f ms (%.0f fps) max %.1f ms, %d over %.0f ms";
            objs = new Object[]{
               pendingCounter,
               (double)nextLastTimestamp / 1000000.0 / (double)pendingCounter,
               1.0E9 * (double)pendingCounter / (double)nextLastTimestamp,
               (double)pendingLastTimestamp / 1000000.0,
               targetCounter,
               50.0
            };
            stringBuilder.append(String.format(ROOT, text, objs));
            ROOT = Locale.ROOT;
            text = ", per frame ms: render %.3f view %.3f hud %.3f";
            objs = new Object[]{
               (double)timestampArray[PathExecutorProfiler.ExecutionStage.RENDER.ordinal()] / 1000000.0 / (double)pendingCounter,
               (double)timestampArray[PathExecutorProfiler.ExecutionStage.CAMERA.ordinal()] / 1000000.0 / (double)pendingCounter,
               (double)computedLastTimestamp / 1000000.0 / (double)pendingCounter
            };
            stringBuilder.append(String.format(ROOT, text, objs));
         }

         long val5 = activeAtomicCounter.get();
         if (val5 > 0L) {
            Locale ROOT9 = Locale.ROOT;
            String text9 = " | cache ingest %dx %.1f ms max %.1f ms";
            Object[] objs5 = new Object[]{val5, (double)atomicCounter.get() / 1000000.0, (double)currentAtomicCounter.get() / 1000000.0};
            stringBuilder.append(String.format(ROOT9, text9, objs5));
         }

         Locale ROOT10 = Locale.ROOT;
         String text10 = " | gc %dx %d ms, heap %d/%d MB";
         Object[] objs6 = new Object[]{val - defaultLastTimestamp, val2 - fallbackLastTimestamp, val3, val4};
         stringBuilder.append(String.format(ROOT10, text10, objs6));
         String text11 = sb.toString();
         noPathExecutor = text11;
         this.handlePathPerf(text11);
         this.updateExecutorProfilerFast();
      } else {
         this.updateExecutorProfilerFast();
      }
   }

   private void handlePathPerf(String str) {
      DebugLogStore.INSTANCE.resetDebug("PathPerf", str);
   }

   public final void handleExecutorProfiler(long longVal, long longVal2, int idx, double doubleVal) {
      if (this.shouldExecutorProfilerNow() && MinecraftAccessor.getInstance().isSameThread()) {
         currentActive = false;
         if (!FlightSegmentExecutor.INSTANCE.isRunning()) {
            KotlinReflectBridge.ArraysKt_fill$default_3(currentTimestampArray, 0L, 0, 0, 6, null);
         } else {
            boolean flag = currentTimestampArray[PathExecutorProfiler.ExecutionStage.PLANNING.ordinal()] > 0L;
            handlePathExecutorProfiler(this, longVal, "fly", doubleVal, flag, (double)longVal2 / 1000000.0 > doubleVal, idx, 0, 64, null);
         }
      }
   }

   private String formatNone(String str, String str2) {
      String text = str2;
      if (str2 == null) {
         text = "none";
      }

      return "executor " + str + ", macro " + text;
   }

   public final void updateExecutorProfilerSafe() {
      if (this.shouldExecutorProfilerNow() && MinecraftAccessor.getInstance().isSameThread()) {
         currentActive = false;
         KotlinReflectBridge.ArraysKt_fill$default_3(currentTimestampArray, 0L, 0, 0, 6, null);
         this.handleExecutorProfiler(System.nanoTime());
      }
   }

   private Pair resolvePairValue() {
      long val = 0L;
      long val2 = 0L;

      for (GarbageCollectorMXBean getGarbageCollectorMXBean : ManagementFactory.getGarbageCollectorMXBeans()) {
         if (!getGarbageCollectorMXBean.getName().endsWith("Cycles")) {
            val += RangesKt.coerceAtLeast(getGarbageCollectorMXBean.getCollectionCount(), 0L);
            val2 += RangesKt.coerceAtLeast(getGarbageCollectorMXBean.getCollectionTime(), 0L);
         }
      }

      return TuplesKt.to(val, val2);
   }

   public final String getActiveLabel() {
      return activeLabel;
   }

   private void handleExecutorProfilerAlt(int idx, long longVal) {
      long[] longVals = timestampArray;
      longVals[idx] += longVal;
      int[] idxs = ORDINAL_MAP;
      int index = idxs[idx]++;
      if (longVal > activeTimestampArray[idx]) {
         activeTimestampArray[idx] = longVal;
      }
   }

   private boolean shouldExecutorProfiler() {
      return MovementPathExecutor.INSTANCE.isRunning() || FlightSegmentExecutor.INSTANCE.isRunning();
   }

   public final String getNoPathExecutor() {
      return noPathExecutor;
   }

   public final void handleExecutionStage(PathExecutorProfiler.ExecutionStage executionStage, long longVal, int idx, int offset, boolean flag) {
      if (this.shouldExecutorProfilerNow() && MinecraftAccessor.getInstance().isSameThread()) {
         this.updateExecutorProfilerNow();
         long nowNanos = System.nanoTime();
         if (this.shouldExecutorProfiler()) {
            this.handleExecutorProfilerNow(nowNanos);
         }

         if (!active) {
            walk = "walk";
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            label = activeMacro != null ? activeMacro.getMacroName() : null;
         }

         this.updateExecutorProfilerDirect();
         this.handleExecutorProfilerAlt(executionStage.ordinal(), longVal);
         if (currentActive && counter == 0) {
            primaryLastTimestamp += longVal;
         }

         if (!this.shouldExecutorProfiler() && initialLastTimestamp == 0L) {
            this.handleExecutorProfiler(nowNanos);
         }

         if (flag) {
            int index = nextCounter++;
         }

         if (flag || !((double)longVal / 1000000.0 < 20.0)) {
            MacroBase activeMacro2 = MacroLifecycleManager.INSTANCE.getActiveMacro();
            String str = this.formatNone("walk", activeMacro2 != null ? activeMacro2.getMacroName() : null);
            Locale ROOT = Locale.ROOT;
            String text = "%s %s: %.1f ms, %d keynodes, %d path nodes, %s";
            Object[] objs = new Object[]{flag ? "failed" : "slow", executionStage.getLabel(), (double)longVal / 1000000.0, idx, offset, str};
            this.handleText(String.format(ROOT, text, objs), !flag);
         }
      }
   }

   private void handleExecutorProfilerNow(long longVal) {
      if (initialLastTimestamp != 0L) {
         initialLastTimestamp = 0L;
         if (active) {
            previousLastTimestamp = longVal;
            Pair pair = this.resolvePairValue();
            long val = ((Number)pair.component1()).longValue();
            long val2 = ((Number)pair.component2()).longValue();
            defaultLastTimestamp = defaultLastTimestamp + (val - effectiveLastTimestamp);
            fallbackLastTimestamp = fallbackLastTimestamp + (val2 - resolvedLastTimestamp);
         }
      }
   }

   @Subscribe
   public final void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
      long nowNanos = System.nanoTime();
      if (!this.shouldExecutorProfilerNow()) {
         primaryActive = false;
         targetLastTimestamp = 0L;
      } else {
         this.updateExecutorProfilerNow();
         long totalRenderTimeNanos = HudOverlayRenderer.INSTANCE.getTotalRenderTimeNanos();
         long timestamp = DebugLogStore.INSTANCE.getTimestamp();
         long primaryTimestamp = DebugLogStore.INSTANCE.getPrimaryTimestamp();
         boolean flag = this.shouldExecutorProfiler() && active;
         if (flag) {
            computedLastTimestamp = computedLastTimestamp + (totalRenderTimeNanos - trackedLastTimestamp);
            checkedLastTimestamp = checkedLastTimestamp + (timestamp - updatedLastTimestamp);
            matchedLastTimestamp = matchedLastTimestamp + (primaryTimestamp - filteredLastTimestamp);
         }

         trackedLastTimestamp = totalRenderTimeNanos;
         updatedLastTimestamp = timestamp;
         filteredLastTimestamp = primaryTimestamp;
         if (!this.shouldExecutorProfiler()) {
            targetLastTimestamp = 0L;
            if (active && initialLastTimestamp == 0L) {
               this.handleExecutorProfiler(nowNanos);
            }

            if (initialLastTimestamp != 0L && nowNanos - initialLastTimestamp > 1000000000L) {

               try {
                  if (activeCounter < 10 && !INSTANCE.shouldExecutorProfilerSafe()) {
                     INSTANCE.updateExecutorProfilerFast();
                  } else {
                     INSTANCE.handleText("stopped");
                  }
               } catch (Throwable throwable) {
                  this.updateExecutorProfilerFast();
                  if (!secondaryActive) {
                     secondaryActive = true;
                     NebulaClient.INSTANCE.getLOGGER().error("[PathPerf] timing report failed", throwable);
                  }
               }
            }
         } else {
            this.handleExecutorProfilerNow(nowNanos);
            if (flag && targetLastTimestamp != 0L) {
               long val = nowNanos - targetLastTimestamp;
               int idx = pendingCounter++;
               nextLastTimestamp += val;
               if (val > pendingLastTimestamp) {
                  pendingLastTimestamp = val;
               }

               if ((double)val / 1000000.0 >= 50.0) {
                  idx = targetCounter++;
               }
            }

            targetLastTimestamp = nowNanos;
         }
      }
   }

   private static final double resolveExecutionStageNow(PathExecutorProfiler.ExecutionStage executionStage) {
      return (double)activeTimestampArray[executionStage.ordinal()] / 1000000.0;
   }

   public final boolean shouldExecutorProfilerNow() {
      return PathfindingSettingsFeature.INSTANCE.getPerformanceLogging();
   }

   private boolean shouldExecutorProfilerSafe() {
      return nextCounter > 0
         || ORDINAL_MAP[PathExecutorProfiler.ExecutionStage.START.ordinal()] > 0
         || ORDINAL_MAP[PathExecutorProfiler.ExecutionStage.RECALCULATION.ordinal()] > 0
         || ORDINAL_MAP[PathExecutorProfiler.ExecutionStage.FLY_SEARCH.ordinal()] > 0;
   }

   public final long getExecutorProfiler() {
      if (this.shouldExecutorProfilerNow() && MinecraftAccessor.getInstance().isSameThread()) {
         int idx = counter++;
         return System.nanoTime();
      } else {
         return Long.MIN_VALUE;
      }
   }

   public final void handleWalkPathExecutor(long longVal, WalkPathExecutor walkPathExecutor) {
      if (this.shouldExecutorProfilerNow() && MinecraftAccessor.getInstance().isSameThread()) {
         currentActive = false;
         if (!MovementPathExecutor.INSTANCE.isRunning()) {
            KotlinReflectBridge.ArraysKt_fill$default_3(currentTimestampArray, 0L, 0, 0, 6, null);
         } else {
            boolean flag = currentTimestampArray[PathExecutorProfiler.ExecutionStage.PLANNING.ordinal()] > 0L;
            this.handleText(
               longVal,
               "walk",
               PathfindingSettingsFeature.INSTANCE.getPredictionBudget().doubleValue(),
               flag,
               walkPathExecutor.isPrimaryEnabled(),
               walkPathExecutor.getCount(),
               walkPathExecutor.getPrimaryCount() + walkPathExecutor.getSecondaryCount() + walkPathExecutor.getAlternateCount()
            );
         }
      }
   }

   private void updateExecutorProfilerDirect() {
      if (!active) {
         active = true;
         latestLastTimestamp = 0L;
         previousLastTimestamp = this.shouldExecutorProfiler() ? System.nanoTime() : 0L;
         Pair pair = this.resolvePairValue();
         long val = ((Number)pair.component1()).longValue();
         long val2 = ((Number)pair.component2()).longValue();
         defaultLastTimestamp = val;
         fallbackLastTimestamp = val2;
         atomicCounter.set(0L);
         activeAtomicCounter.set(0L);
         currentAtomicCounter.set(0L);
      }
   }

   public final void handleExecutionStage(PathExecutorProfiler.ExecutionStage executionStage, long longVal) {
      long val = System.nanoTime() - longVal;
      int idx = counter;
      counter = idx + -1;
      if (this.shouldExecutorProfilerNow()) {
         this.handleExecutionStage(executionStage, val, counter > 0);
      }
   }

   private void updateExecutorProfilerFast() {
      active = false;
      activeCounter = 0;
      currentCounter = 0;
      primaryCounter = 0;
      lastTimestamp = 0L;
      activeLastTimestamp = 0L;
      currentLastTimestamp = 0L;
      secondaryCounter = 0;
      cachedCounter = 0;
      cachedLastTimestamp = 0L;
      nextCounter = 0;
      pendingCounter = 0;
      nextLastTimestamp = 0L;
      pendingLastTimestamp = 0L;
      targetCounter = 0;
      latestLastTimestamp = 0L;
      previousLastTimestamp = 0L;
      initialLastTimestamp = 0L;
      computedLastTimestamp = 0L;
      checkedLastTimestamp = 0L;
      matchedLastTimestamp = 0L;
      KotlinReflectBridge.ArraysKt_fill$default_3(timestampArray, 0L, 0, 0, 6, null);
      KotlinReflectBridge.ArraysKt_fill$default_2(ORDINAL_MAP, 0, 0, 0, 6, null);
      KotlinReflectBridge.ArraysKt_fill$default_3(activeTimestampArray, 0L, 0, 0, 6, null);
   }

   private void handleExecutionStage(PathExecutorProfiler.ExecutionStage executionStage, long longVal, boolean flag) {
      if (this.shouldExecutorProfiler()) {
         int idx = executionStage.ordinal();
         if (!executionStage.isActive()) {
            if (active) {
               this.handleExecutorProfilerAlt(idx, longVal);
            }
         } else {
            if (currentActive) {
               long[] longVals = currentTimestampArray;
               longVals[idx] += longVal;
               if (executionStage == PathExecutorProfiler.ExecutionStage.DEBUG_LOGS) {
                  int index = secondaryCounter++;
                  if (!flag) {
                     secondaryLastTimestamp += longVal;
                  }
               }
            } else if (executionStage == PathExecutorProfiler.ExecutionStage.DEBUG_LOGS) {
               int index2 = cachedCounter++;
               cachedLastTimestamp += longVal;
            }
         }
      }
   }

   private void handleText(long longVal, String str, double doubleVal, boolean flag, boolean flag2, int idx, int offset) {

      try {
         long val = System.nanoTime() - longVal;
         INSTANCE.updateExecutorProfilerDirect();
         primaryTimestampArray[activeCounter] = val;
         activeCounter++;
         threshold = doubleVal;
         walk = str;
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         label = activeMacro != null ? activeMacro.getMacroName() : null;
         if (flag) {
            currentCounter++;
            if (flag2) {
               primaryCounter++;
            }

            lastTimestamp += (long)idx;
            activeLastTimestamp += (long)offset;
         }

         long val2 = primaryLastTimestamp + secondaryLastTimestamp;
         int index = 0;

         for (int i = ENUM_ENTRIES.size(); index < i; index++) {
            if (currentTimestampArray[index] > 0L) {
               INSTANCE.handleExecutorProfilerAlt(index, currentTimestampArray[index]);
               if (ENUM_ENTRIES.get(index) != PathExecutorProfiler.ExecutionStage.DEBUG_LOGS) {
                  val2 += currentTimestampArray[index];
               }
            }
         }

         long val3 = RangesKt.coerceAtLeast(val - val2, 0L);
         currentLastTimestamp += val3;
         if ((double)val / 1000000.0 >= 20.0) {
            INSTANCE.handleExecutorProfiler(val, val3);
         }

         KotlinReflectBridge.ArraysKt_fill$default_3(currentTimestampArray, 0L, 0, 0, 6, null);
         if (activeCounter >= 100) {
            INSTANCE.handleText("window");
            INSTANCE.updateExecutorProfilerDirect();
         }
      } catch (Throwable throwable) {
         this.updateExecutorProfilerFast();
         if (!secondaryActive) {
            secondaryActive = true;
            NebulaClient.INSTANCE.getLOGGER().error("[PathPerf] timing report failed", throwable);
         }
      }
   }

   public static void handlePathExecutorProfiler(PathExecutorProfiler pathExecutorProfiler, long longVal, String str, double doubleVal, boolean flag, boolean flag2, int idx, int index, int offset, Object obj) {
      if ((offset & 64) != 0) {
         index = 0;
      }

      pathExecutorProfiler.handleText(longVal, str, doubleVal, flag, flag2, idx, index);
   }

   public static enum ExecutionStage {
      GROUND("ground", true),
      NODE_CHECK("node", true),
      ADVANCE("advance", true),
      REJOIN("rejoin", true),
      PLANNING("plan", true),
      OUTPUT("output", true),
      DEBUG_LOGS("logs", true),
      RENDER("render", false),
      CAMERA("view", false),
      START("start", false),
      RECALCULATION("recalc", false),
      FLY_SEARCH("fly search", false);

      public final String label;
      public final boolean active;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      public final String getLabel() {
         return this.label;
      }

      public final boolean isActive() {
         return this.active;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      private ExecutionStage(String label2, boolean active2) {
         this.label = label2;
         this.active = active2;
      }
   }

}
