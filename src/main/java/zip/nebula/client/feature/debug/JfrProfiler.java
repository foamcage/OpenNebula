package zip.nebula.client.feature.debug;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import jdk.jfr.Configuration;
import jdk.jfr.Recording;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
public final class JfrProfiler {
   public static final JfrProfiler INSTANCE = new JfrProfiler();
   public static final String FILENAME_ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
   public static final SecretKey AES_KEY;
   public static volatile Recording activeRecording;
   public static Instant recordingStartedAt;

   public final SecretKey getAES_KEY() {
      return AES_KEY;
   }

   public final boolean isRecording() {
      return activeRecording != null;
   }

   public final File getProfilerDirectory() {
      File file = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "profiler");
      file.mkdirs();
      return file;
   }

   public final String generateRecordingFilename() {
      String activeLabel = NebulaClient.INSTANCE.getUserProfile().getActiveLabel();
      Iterable intRange = new IntRange(1, 4);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         list.add(StringsKt.random(FILENAME_ALPHABET, Random.Default));
      }

      String str = KotlinStringUtils.joinToString((List)list, "");
      return activeLabel + "-" + str + ".jfr";
   }

   public final void startRecording(JfrProfiler.ProfilerConfig profilerConfig) {
      if (activeRecording != null) {
         throw new IllegalStateException("Profiler is already running");
      }
      try {
         Recording recording = new Recording(Configuration.getConfiguration("profile"));
         recording.enable("jdk.ExecutionSample").withPeriod(profilerConfig.getCpuSampleInterval());
         recording.enable("jdk.NativeMethodSample").withPeriod(profilerConfig.getCpuSampleInterval());
         List methodFilters = profilerConfig.getMethodFilters();
         if (methodFilters != null && !methodFilters.isEmpty()) {
            String filterStr = KotlinStringUtils.joinToString(methodFilters, ";");
            recording.enable("jdk.MethodTiming").with("filter", filterStr).withPeriod(profilerConfig.getPeriodicInterval());
            recording.enable("jdk.MethodTrace").with("filter", filterStr).withThreshold(profilerConfig.getMethodTraceThreshold()).withStackTrace();
         }
         recording.enable("jdk.ObjectAllocationInNewTLAB").withStackTrace();
         recording.enable("jdk.ObjectAllocationOutsideTLAB").withStackTrace();
         recording.enable("jdk.ObjectAllocationSample").with("throttle", "off").withStackTrace();
         recording.enable("jdk.ThreadAllocationStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.AllocationRequiringGC").withStackTrace();
         recording.enable("jdk.GarbageCollection");
         recording.enable("jdk.GCPhasePause");
         recording.enable("jdk.GCPhaseParallel");
         recording.enable("jdk.GCPhaseConcurrent");
         recording.enable("jdk.GCHeapSummary");
         recording.enable("jdk.MetaspaceSummary");
         recording.enable("jdk.G1HeapSummary");
         recording.enable("jdk.GCHeapMemoryUsage").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.GCHeapMemoryPoolUsage").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.GCReferenceStatistics");
         recording.enable("jdk.OldGarbageCollection");
         recording.enable("jdk.YoungGarbageCollection");
         recording.enable("jdk.ZAllocationStall");
         recording.enable("jdk.ZRelocationSet");
         recording.enable("jdk.JavaMonitorEnter").withThreshold(profilerConfig.getLockThreshold()).withStackTrace();
         recording.enable("jdk.JavaMonitorWait").withThreshold(profilerConfig.getLockThreshold()).withStackTrace();
         recording.enable("jdk.ThreadPark").withThreshold(profilerConfig.getLockThreshold()).withStackTrace();
         recording.enable("jdk.ThreadSleep").withThreshold(profilerConfig.getLockThreshold()).withStackTrace();
         recording.enable("jdk.ThreadStart").withStackTrace();
         recording.enable("jdk.ThreadEnd");
         recording.enable("jdk.VirtualThreadStart").withStackTrace();
         recording.enable("jdk.VirtualThreadEnd");
         recording.enable("jdk.VirtualThreadPinned").withThreshold(profilerConfig.getLockThreshold()).withStackTrace();
         recording.enable("jdk.VirtualThreadSubmitFailed").withStackTrace();
         recording.enable("jdk.JavaMonitorInflate").withThreshold(profilerConfig.getLockThreshold()).withStackTrace();
         recording.enable("jdk.JavaMonitorNotify").withThreshold(profilerConfig.getLockThreshold()).withStackTrace();
         recording.enable("jdk.JavaMonitorDeflate").withThreshold(profilerConfig.getLockThreshold());
         recording.enable("jdk.JavaMonitorStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.ThreadContextSwitchRate").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.ThreadDump").withPeriod(profilerConfig.getThreadDumpInterval());
         recording.enable("jdk.ClassLoad").withThreshold(Duration.ZERO).withStackTrace();
         recording.enable("jdk.ClassDefine").withStackTrace();
         recording.enable("jdk.ClassUnload");
         recording.enable("jdk.ClassLoadingStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.ClassLoaderStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.RedefineClasses").withThreshold(Duration.ZERO).withStackTrace();
         recording.enable("jdk.RetransformClasses").withThreshold(Duration.ZERO).withStackTrace();
         recording.enable("jdk.Compilation").withThreshold(Duration.ZERO);
         recording.enable("jdk.CompilerPhase").withThreshold(Duration.ZERO);
         recording.enable("jdk.CompilationFailure");
         recording.enable("jdk.Deoptimization").withStackTrace();
         recording.enable("jdk.CompilerStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.CompilerQueueUtilization").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.CodeCacheStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.CodeCacheFull");
         recording.enable("jdk.FileRead").withThreshold(profilerConfig.getIoThreshold()).with("throttle", "off").withStackTrace();
         recording.enable("jdk.FileWrite").withThreshold(profilerConfig.getIoThreshold()).with("throttle", "off").withStackTrace();
         recording.enable("jdk.FileForce").withThreshold(profilerConfig.getIoThreshold()).withStackTrace();
         recording.enable("jdk.SocketRead").withThreshold(profilerConfig.getIoThreshold()).with("throttle", "off").withStackTrace();
         recording.enable("jdk.SocketWrite").withThreshold(profilerConfig.getIoThreshold()).with("throttle", "off").withStackTrace();
         recording.enable("jdk.NetworkUtilization").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.CPULoad").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.ThreadCPULoad").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.JavaThreadStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.PhysicalMemory").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.ResidentSetSize").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.DirectBufferStatistics").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.GCHeapConfiguration");
         recording.enable("jdk.JVMInformation");
         recording.enable("jdk.OSInformation");
         recording.enable("jdk.CPUInformation");
         recording.enable("jdk.NativeMemoryUsage").withPeriod(profilerConfig.getPeriodicInterval());
         recording.enable("jdk.NativeMemoryUsageTotal").withPeriod(profilerConfig.getPeriodicInterval());
         recording.setToDisk(true);
         recordingStartedAt = Instant.now();
         recording.start();
         activeRecording = recording;
      } catch (Throwable ex) {
         throw KotlinResultUtils.sneakyThrow(ex);
      }
   }

   public static void startRecordingDefault(JfrProfiler jfrProfiler, JfrProfiler.ProfilerConfig profilerConfig, int idx, Object obj) {
      if ((idx & 1) != 0) {
         profilerConfig = new JfrProfiler.ProfilerConfig(null, null, null, null, null, null, null, 127, null);
      }

      jfrProfiler.startRecording(profilerConfig);
   }

   public final Path stopAndSaveRecording(Path path, Function2 block) {
      Recording recording = activeRecording;
      if (recording == null) {
         throw new IllegalStateException("Profiler is not running");
      }
      Instant start = recordingStartedAt;
      try {
         recording.stop();
         Instant end = Instant.now();
         InputStream stream = recording.getStream(start, end);
         Throwable streamEx = null;
         try {
            OutputStream out = Files.newOutputStream(path, new OpenOption[0]);
            Throwable outEx = null;
            try {
               block.invoke(stream, out);
            } catch (Throwable t) {
               outEx = t;
               throw t;
            } finally {
               CloseableKt.closeFinally(out, outEx);
            }
         } catch (Throwable t) {
            streamEx = t;
            throw t;
         } finally {
            CloseableKt.closeFinally(stream, streamEx);
         }
         recording.close();
         activeRecording = null;
         recordingStartedAt = null;
         return path;
      } catch (Throwable ex) {
         throw KotlinResultUtils.sneakyThrow(ex);
      }
   }

   public final void encryptStream(InputStream inputStream, OutputStream outputStream, SecretKey secretKey) {
      try {
         Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
         cipher.init(Cipher.ENCRYPT_MODE, secretKey);
         outputStream.write(cipher.getIV());
         CipherOutputStream cipherOut = new CipherOutputStream(outputStream, cipher);
         Throwable ex = null;
         try {
            ByteStreamsKt.copyTo(inputStream, cipherOut, 8192);
         } catch (Throwable t) {
            ex = t;
            throw t;
         } finally {
            CloseableKt.closeFinally(cipherOut, ex);
         }
      } catch (Throwable ex) {
         throw KotlinResultUtils.sneakyThrow(ex);
      }
   }

   static {
      byte[] byteVals = new byte[]{
         78, 101, 98, 117, 108, 97, 74, 70, 82, 80, 114, 111, 102, 105, 108, 101, 114, 75, 101, 121, 50, 48, 50, 54, 33, 64, 35, 36, 37, 94, 38, 42
      };
      AES_KEY = new SecretKeySpec(byteVals, "AES");
   }

public static final class ProfilerConfig {
      public final Duration cpuSampleInterval;
      public final Duration lockThreshold;
      public final Duration ioThreshold;
      public final Duration periodicInterval;
      public final Duration threadDumpInterval;
      public final Duration methodTraceThreshold;
      public final List methodFilters;
      @JvmField
      public static final int STABLE_MASK = 8;

      public ProfilerConfig(Duration cpuSampleInterval2, Duration lockThreshold2, Duration ioThreshold2, Duration periodicInterval2, Duration threadDumpInterval2, Duration methodTraceThreshold2, List methodFilters2) {
         this.cpuSampleInterval = cpuSampleInterval2;
         this.lockThreshold = lockThreshold2;
         this.ioThreshold = ioThreshold2;
         this.periodicInterval = periodicInterval2;
         this.threadDumpInterval = threadDumpInterval2;
         this.methodTraceThreshold = methodTraceThreshold2;
         this.methodFilters = methodFilters2;
      }

      public ProfilerConfig(
         Duration duration, Duration duration2, Duration duration3, Duration duration4, Duration duration5, Duration duration6, List list, int idx, DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            duration = Duration.ofMillis(2L);
         }

         if ((idx & 2) != 0) {
            duration2 = Duration.ofMillis(1L);
         }

         if ((idx & 4) != 0) {
            duration3 = Duration.ofMillis(1L);
         }

         if ((idx & 8) != 0) {
            duration4 = Duration.ofSeconds(1L);
         }

         if ((idx & 16) != 0) {
            duration5 = Duration.ofSeconds(10L);
         }

         if ((idx & 32) != 0) {
            duration6 = Duration.ofMillis(1L);
         }

         if ((idx & 64) != 0) {
            String[] strs = new String[]{
               "net.minecraft.client.Minecraft::runTick",
               "net.minecraft.client.Minecraft::tick",
               "net.minecraft.client.Minecraft::renderFrame",
               "java.util.concurrent.FutureTask::run",
               "java.util.concurrent.FutureTask::runAndReset",
               "java.util.concurrent.ForkJoinTask::doExec",
               "kotlinx.coroutines.DispatchedTask::run",
               "kotlinx.coroutines.scheduling.CoroutineScheduler::runSafely",
               "zip.nebula.client.event.ClientEventBus::postEvent",
               "zip.nebula.client.ui.screen.ComposeScreen::extractRenderState",
               "zip.nebula.client.util.pathfinding.PathfindingMapCache::handleClientLevel",
               "zip.nebula.client.util.pathfinding.PathfindingMapCache::resolveCompactSectionPalette",
               "zip.nebula.client.util.pathfinding.NativePathfinderBridge::findWalkPath",
               "zip.nebula.client.util.pathfinding.NativePathfinderBridge::computeHybridPlan",
               "zip.nebula.client.util.pathfinding.NativePathfinderBridge::hasDirectLineOfWalk",
               "zip.nebula.client.util.pathfinding.NativePathfinderBridge::uploadChunkBatch",
               "zip.nebula.client.util.pathfinding.NativePathfinderBridge::pushBlockUpdates"
            };
            list = CollectionsKt.listOf(strs);
         }

         this(duration, duration2, duration3, duration4, duration5, duration6, list);
      }

      public final Duration getCpuSampleInterval() {
         return this.cpuSampleInterval;
      }

      public final Duration getLockThreshold() {
         return this.lockThreshold;
      }

      public final Duration getIoThreshold() {
         return this.ioThreshold;
      }

      public final Duration getPeriodicInterval() {
         return this.periodicInterval;
      }

      public final Duration getThreadDumpInterval() {
         return this.threadDumpInterval;
      }

      public final Duration getMethodTraceThreshold() {
         return this.methodTraceThreshold;
      }

      public final List getMethodFilters() {
         return this.methodFilters;
      }

      @Override
      public String toString() {
         List methodFilters2 = this.methodFilters;
         Duration methodTraceThreshold2 = this.methodTraceThreshold;
         Duration threadDumpInterval2 = this.threadDumpInterval;
         Duration periodicInterval2 = this.periodicInterval;
         Duration ioThreshold2 = this.ioThreshold;
         Duration lockThreshold2 = this.lockThreshold;
         Duration cpuSampleInterval2 = this.cpuSampleInterval;
         return "ProfilerConfig(cpuSampleInterval="
            + cpuSampleInterval2
            + ", lockThreshold="
            + lockThreshold2
            + ", ioThreshold="
            + ioThreshold2
            + ", periodicInterval="
            + periodicInterval2
            + ", threadDumpInterval="
            + threadDumpInterval2
            + ", methodTraceThreshold="
            + methodTraceThreshold2
            + ", methodFilters="
            + methodFilters2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.cpuSampleInterval.hashCode();
         idx = idx * 31 + this.lockThreshold.hashCode();
         idx = idx * 31 + this.ioThreshold.hashCode();
         idx = idx * 31 + this.periodicInterval.hashCode();
         idx = idx * 31 + this.threadDumpInterval.hashCode();
         idx = idx * 31 + this.methodTraceThreshold.hashCode();
         return idx * 31 + this.methodFilters.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof JfrProfiler.ProfilerConfig)) {
            return false;
         } else {
            JfrProfiler.ProfilerConfig profilerConfig = (JfrProfiler.ProfilerConfig)other;
            if (!Objects.equals(this.cpuSampleInterval, profilerConfig.cpuSampleInterval)) {
               return false;
            } else if (!Objects.equals(this.lockThreshold, profilerConfig.lockThreshold)) {
               return false;
            } else if (!Objects.equals(this.ioThreshold, profilerConfig.ioThreshold)) {
               return false;
            } else if (!Objects.equals(this.periodicInterval, profilerConfig.periodicInterval)) {
               return false;
            } else if (!Objects.equals(this.threadDumpInterval, profilerConfig.threadDumpInterval)) {
               return false;
            } else {
               return (Objects.equals(this.methodTraceThreshold, profilerConfig.methodTraceThreshold)) && (Objects.equals(this.methodFilters, profilerConfig.methodFilters));
            }
         }
      }

      public ProfilerConfig() {
         this(null, null, null, null, null, null, null, 127, null);
      }
   }
}
