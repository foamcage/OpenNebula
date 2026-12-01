package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.MutableState;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class PathfinderSessionLogger {
   public static final PathfinderSessionLogger INSTANCE = new PathfinderSessionLogger();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final File targetFile = FilesKt.resolve(PathfindingModule.INSTANCE.getConfigManager().getBaseDir(), "logs");
   public static final File primaryTargetFile = new File(targetFile, new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date()));
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static final Object payload = new Object();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(0);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(INSTANCE.getTextSecondary());

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final String getText() {
      Object obj = payload;
      synchronized (obj){} // $VF: monitorenter 

      String str;
      try {
         Instant instant = KotlinReflectBridge.Instant_minus_LRDsOJo(System.INSTANCE.now(), TIMEOUT_DURATION);
         Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(pendingQueue), ((kotlin.jvm.functions.Function1) recentPathLog -> PathfinderSessionLogger.isLastUpdateInstant(instant, (PathfinderSessionLogger.RecentPathLog) recentPathLog)));
         Map map = new LinkedHashMap();

         for (Object item : KotlinResultUtils.iterable(sequence)) {
            PathfinderSessionLogger.RecentPathLog recentPathLog2 = (PathfinderSessionLogger.RecentPathLog)item;
            String sessionId = recentPathLog2.getSessionId();
            Object item2 = map.get(sessionId);
            Object item3;
            if (item2 == null) {
               List list = new ArrayList();
               map.put(sessionId, list);
               item3 = list;
            } else {
               item3 = item2;
            }

            List list2 = (List)item3;
            list2.add(item);
         }

         str = KotlinStringUtils.joinToString(map.entrySet(), "\n\n", ((kotlin.jvm.functions.Function1) entry -> PathfinderSessionLogger.resolveCharSequenceAlt((java.util.Map.Entry) entry)));
      } finally {
         // $VF: monitorexit
      }

      return str;
   }

   // $VF: Extended synchronized range to monitorexit
   public final void processTarget() {
      Object obj = payload;
      synchronized (obj) {
         int count = INSTANCE.getCount();
         INSTANCE.processCount(count + 1);
      }
   }

   // $VF: Extended synchronized range to monitorexit
   public final void processTargetPrimary() {
      this.logTarget();
      Object obj = payload;
      synchronized (obj) {
         INSTANCE.processCount(0);
         INSTANCE.updateText(INSTANCE.getTextSecondary());
      }
   }

   public static final CharSequence getTick(Entry entry) {
      int idx = ((Number)entry.getKey()).intValue();
      List value = (List)entry.getValue();
      return "Tick "
         + idx
         + ":\n"
         + KotlinStringUtils.joinToString(value, "\n", ((kotlin.jvm.functions.Function1) recentPathLog -> PathfinderSessionLogger.resolveCharSequence((PathfinderSessionLogger.RecentPathLog) recentPathLog)));
   }

   public final File getPrimaryTargetFile() {
      return primaryTargetFile;
   }

   public static final boolean isLastUpdateInstant(Instant instant, PathfinderSessionLogger.RecentPathLog recentPathLog) {
      return recentPathLog.getTime().compareTo(instant) >= 0;
   }

   public final String getTextPrimary() {
      androidx.compose.runtime.State state = primaryUiState;
      return (String)state.getValue();
   }

   static {
      if (NebulaClient.INSTANCE.isDevUser()) {
         INSTANCE.processTargetFile(targetFile);
      }
   }

   public final void applyText(String str) {
      PathExecutorProfiler.ExecutionStage DEBUG_LOGS = PathExecutorProfiler.ExecutionStage.DEBUG_LOGS;
      long executorProfiler = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
      if (executorProfiler == Long.MIN_VALUE) {
         INSTANCE.processText(str);
      } else {
         try {
            INSTANCE.processText(str);
         } finally {
            PathExecutorProfiler.INSTANCE.handleExecutionStage(DEBUG_LOGS, executorProfiler);
         }
      }
   }

   private void processTargetFile(File file) {
      File[] files = file.listFiles();
      if (files != null) {
         File[] files2 = files;
         long val = java.lang.System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7L);
         int idx = 0;

         for (int i = files2.length; idx < i; idx++) {
            File file2 = files2[idx];
            if (file2.isDirectory() && file2.lastModified() < val) {
               FilesKt.deleteRecursively(file2);
            }
         }
      }
   }

   public final int getCount() {
      androidx.compose.runtime.State state = uiState;
      return ((Number)state.getValue()).intValue();
   }

   private void processCount(int idx) {
      MutableState state = uiState;
      Integer intVal = idx;
      state.setValue(intVal);
   }

   private void updateText(String str) {
      MutableState state = primaryUiState;
      state.setValue(str);
   }

   public static final CharSequence resolveCharSequence(PathfinderSessionLogger.RecentPathLog recentPathLog) {
      return recentPathLog.getMessage();
   }

   public static final CharSequence resolveCharSequenceAlt(Entry entry2) {
      String key = (String)entry2.getKey();
      List value = (List)entry2.getValue();
      Iterable iterable = value;
      Map map = new LinkedHashMap();

      for (Object item : iterable) {
         PathfinderSessionLogger.RecentPathLog recentPathLog = (PathfinderSessionLogger.RecentPathLog)item;
         Integer tick = recentPathLog.getTick();
         Object obj = map.get(tick);
         Object item2;
         if (obj == null) {
            List list = new ArrayList();
            map.put(tick, list);
            item2 = list;
         } else {
            item2 = obj;
         }

         List list2 = (List)item2;
         list2.add(item);
      }

      return "Session ID: "
         + key
         + "\n"
         + KotlinStringUtils.joinToString(map.entrySet(), "\n", ((kotlin.jvm.functions.Function1) entry -> PathfinderSessionLogger.getTick((java.util.Map.Entry) entry)));
   }

   // $VF: Extended synchronized range to monitorexit
   public final void logTarget() {
      if (NebulaClient.INSTANCE.isDevUser()) {
         Object pathfinderSessionLogger = payload;
         List list;
         synchronized (pathfinderSessionLogger) {
            Iterable iterable = pendingQueue;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               PathfinderSessionLogger.RecentPathLog recentPathLog = (PathfinderSessionLogger.RecentPathLog)item;
               if (Objects.equals(recentPathLog.getSessionId(), INSTANCE.getTextPrimary())) {
                  list2.add(item);
               }
            }

            List list3 = (List)list2;
            list = list3;
         }

         List list4 = list;
         if (!list4.isEmpty()) {

            try {
               pathfinderSessionLogger = this;
               if (!primaryTargetFile.exists()) {
                  primaryTargetFile.mkdirs();
               }

               String str = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
               File file = new File(primaryTargetFile, str + "-ID" + ((PathfinderSessionLogger) pathfinderSessionLogger).getTextPrimary() + ".txt");
               Charset UTF_8 = Charsets.UTF_8;
               short mask = 8192;
               Writer outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file), UTF_8);
               Closeable closeable = outputStreamWriter instanceof BufferedWriter ? (BufferedWriter)outputStreamWriter : new BufferedWriter(outputStreamWriter, mask);
               Throwable ex = null;

               try {
                  BufferedWriter bufferedWriter = (BufferedWriter)closeable;
                  Iterable iterable2 = list4;
                  int idx = 0;
                  Map map = new LinkedHashMap();

                  for (Object item2 : iterable2) {
                     PathfinderSessionLogger.RecentPathLog recentPathLog2 = (PathfinderSessionLogger.RecentPathLog)item2;
                     Integer tick = recentPathLog2.getTick();
                     Object obj = map.get(tick);
                     if (obj == null) {
                        List list5 = new ArrayList();
                        map.put(tick, list5);
                        list = list5;
                     } else {
                        list = (List)obj;
                     }

                     List list6 = list;
                     list6.add(item2);
                  }

                  for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                     idx = ((Number)entry.getKey()).intValue();
                     List value = (List)entry.getValue();
                     bufferedWriter.write("Tick " + idx + ":\n");

                     for (PathfinderSessionLogger.RecentPathLog recentPathLog3 : ((Iterable<PathfinderSessionLogger.RecentPathLog>)(value))) {
                        bufferedWriter.write(recentPathLog3.getMessage() + "\n");
                     }

                     bufferedWriter.write("\n");
                  }

               } catch (Throwable throwable) {
                  ex = throwable;
                  throw throwable;
               } finally {
                  CloseableKt.closeFinally(closeable, ex);
               }

               pathfinderSessionLogger = ((KotlinResultUtils.of(Unit.INSTANCE)));
            } catch (Throwable throwable2) {
               pathfinderSessionLogger = ((KotlinResultUtils.of(ResultKt.createFailure(throwable2))));
            }

            Throwable ex2 = KotlinResultUtils.exceptionOrNull(pathfinderSessionLogger);
            if (ex2 != null) {
               Throwable ex3 = ex2;
               NebulaChatLogger.processTextPrimary("Failed to save pathfinding logs: " + ex3.getMessage());
               ex3.printStackTrace();
            }
         }
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void processText(String str) {
      Object obj = payload;
      synchronized (obj){} // $VF: monitorenter 

      try {
         Instant instant = System.INSTANCE.now();
         pendingQueue.addLast(new PathfinderSessionLogger.RecentPathLog(instant, INSTANCE.getTextPrimary(), INSTANCE.getCount(), str));

         while (true) {
            PathfinderSessionLogger.RecentPathLog recentPathLog = (PathfinderSessionLogger.RecentPathLog)CollectionsKt.firstOrNull(pendingQueue);
            boolean flag;
            if (recentPathLog != null) {
               flag = recentPathLog.getTime()
                     .compareTo(
                        KotlinReflectBridge.Instant_minus_LRDsOJo(
                           instant, NebulaClient.INSTANCE.isDevUser() ? DurationKt.toDuration(5, DurationUnit.MINUTES) : TIMEOUT_DURATION
                        )
                     )
                  < 0;
            } else {
               flag = false;
            }

            if (!flag && pendingQueue.size() <= 20000) {
               return;
            }

            pendingQueue.removeFirst();
         }
      } finally {
         // $VF: monitorexit
      }
   }

   public final String getTextSecondary() {
      return String.valueOf(RangesKt.random(new IntRange(100000, 999999), Random.Default));
   }

   public static final class RecentPathLog {
      public final Instant time;
      public final String sessionId;
      public final int tick;
      public final String message;

      public final int getTick() {
         return this.tick;
      }

      public final String getSessionId() {
         return this.sessionId;
      }

      public final String getMessage() {
         return this.message;
      }

      public RecentPathLog(Instant time2, String sessionId2, int tick2, String message2) {
         this.time = time2;
         this.sessionId = sessionId2;
         this.tick = tick2;
         this.message = message2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathfinderSessionLogger.RecentPathLog)) {
            return false;
         } else {
            PathfinderSessionLogger.RecentPathLog recentPathLog = (PathfinderSessionLogger.RecentPathLog)other;
            if (!Objects.equals(this.time, recentPathLog.time)) {
               return false;
            } else if (!Objects.equals(this.sessionId, recentPathLog.sessionId)) {
               return false;
            } else {
               return !(this.tick != recentPathLog.tick) && (Objects.equals(this.message, recentPathLog.message));
            }
         }
      }

      @Override
      public String toString() {
         String message2 = this.message;
         int tick2 = this.tick;
         String sessionId2 = this.sessionId;
         Instant time2 = this.time;
         return "RecentPathLog(time=" + time2 + ", sessionId=" + sessionId2 + ", tick=" + tick2 + ", message=" + message2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.time.hashCode();
         idx = idx * 31 + this.sessionId.hashCode();
         idx = idx * 31 + Integer.hashCode(this.tick);
         return idx * 31 + this.message.hashCode();
      }

      public final Instant getTime() {
         return this.time;
      }
   }
}
