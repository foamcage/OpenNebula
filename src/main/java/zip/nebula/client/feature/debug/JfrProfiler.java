package zip.nebula.client.feature.debug;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import jdk.jfr.Configuration;
import jdk.jfr.Recording;
import kotlin.collections.CollectionsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.text.StringsKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;


public final class JfrProfiler {

    public static final JfrProfiler INSTANCE = new JfrProfiler();
    public static final String FILENAME_ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    public static final SecretKey AES_KEY;
    public static volatile Recording activeRecording;
    public static Instant recordingStartedAt;

    private static final int RANDOM_SUFFIX_LENGTH = 4;
    private static final int STREAM_COPY_BUFFER_BYTES = 8192;

    static {
        byte[] keyBytes = new byte[]{
            78, 101, 98, 117, 108, 97, 74, 70, 82, 80, 114, 111, 102, 105, 108, 101,
            114, 75, 101, 121, 50, 48, 50, 54, 33, 64, 35, 36, 37, 94, 38, 42
        };
        AES_KEY = new SecretKeySpec(keyBytes, "AES");
    }

    private JfrProfiler() {
    }

    public SecretKey getAES_KEY() {
        return AES_KEY;
    }

    public boolean isRecording() {
        return activeRecording != null;
    }

    public File getProfilerDirectory() {
        File file = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "profiler");
        file.mkdirs();
        return file;
    }

    public String generateRecordingFilename() {
        String activeLabel = NebulaClient.INSTANCE.getUserProfile().getActiveLabel();
        List<Character> chars = new ArrayList<>(RANDOM_SUFFIX_LENGTH);
        for (int i = 0; i < RANDOM_SUFFIX_LENGTH; i++) {
            chars.add(StringsKt.random(FILENAME_ALPHABET, Random.Default));
        }
        return activeLabel + "-" + KotlinStringUtils.joinToString(chars, "") + ".jfr";
    }

    public void startRecording(ProfilerConfig profilerConfig) {
        if (activeRecording != null) {
            throw new IllegalStateException("Profiler is already running");
        }
        try {
            Recording recording = new Recording(Configuration.getConfiguration("profile"));
            enableCpuAndMethodEvents(recording, profilerConfig);
            enableMemoryAndGcEvents(recording, profilerConfig);
            enableThreadAndLockEvents(recording, profilerConfig);
            enableClassAndCompilerEvents(recording, profilerConfig);
            enableIoAndSystemEvents(recording, profilerConfig);
            recording.setToDisk(true);
            recordingStartedAt = Instant.now();
            recording.start();
            activeRecording = recording;
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private static void enableCpuAndMethodEvents(Recording recording, ProfilerConfig cfg) {
        recording.enable("jdk.ExecutionSample").withPeriod(cfg.getCpuSampleInterval());
        recording.enable("jdk.NativeMethodSample").withPeriod(cfg.getCpuSampleInterval());
        List methodFilters = cfg.getMethodFilters();
        if (methodFilters != null && !methodFilters.isEmpty()) {
            String filterStr = KotlinStringUtils.joinToString(methodFilters, ";");
            recording.enable("jdk.MethodTiming").with("filter", filterStr).withPeriod(cfg.getPeriodicInterval());
            recording.enable("jdk.MethodTrace")
                    .with("filter", filterStr)
                    .withThreshold(cfg.getMethodTraceThreshold())
                    .withStackTrace();
        }
    }

    private static void enableMemoryAndGcEvents(Recording recording, ProfilerConfig cfg) {
        Duration periodic = cfg.getPeriodicInterval();
        recording.enable("jdk.ObjectAllocationInNewTLAB").withStackTrace();
        recording.enable("jdk.ObjectAllocationOutsideTLAB").withStackTrace();
        recording.enable("jdk.ObjectAllocationSample").with("throttle", "off").withStackTrace();
        recording.enable("jdk.ThreadAllocationStatistics").withPeriod(periodic);
        recording.enable("jdk.AllocationRequiringGC").withStackTrace();
        recording.enable("jdk.GarbageCollection");
        recording.enable("jdk.GCPhasePause");
        recording.enable("jdk.GCPhaseParallel");
        recording.enable("jdk.GCPhaseConcurrent");
        recording.enable("jdk.GCHeapSummary");
        recording.enable("jdk.MetaspaceSummary");
        recording.enable("jdk.G1HeapSummary");
        recording.enable("jdk.GCHeapMemoryUsage").withPeriod(periodic);
        recording.enable("jdk.GCHeapMemoryPoolUsage").withPeriod(periodic);
        recording.enable("jdk.GCReferenceStatistics");
        recording.enable("jdk.OldGarbageCollection");
        recording.enable("jdk.YoungGarbageCollection");
        recording.enable("jdk.ZAllocationStall");
        recording.enable("jdk.ZRelocationSet");
    }

    private static void enableThreadAndLockEvents(Recording recording, ProfilerConfig cfg) {
        Duration lockThreshold = cfg.getLockThreshold();
        Duration periodic = cfg.getPeriodicInterval();
        recording.enable("jdk.JavaMonitorEnter").withThreshold(lockThreshold).withStackTrace();
        recording.enable("jdk.JavaMonitorWait").withThreshold(lockThreshold).withStackTrace();
        recording.enable("jdk.ThreadPark").withThreshold(lockThreshold).withStackTrace();
        recording.enable("jdk.ThreadSleep").withThreshold(lockThreshold).withStackTrace();
        recording.enable("jdk.ThreadStart").withStackTrace();
        recording.enable("jdk.ThreadEnd");
        recording.enable("jdk.VirtualThreadStart").withStackTrace();
        recording.enable("jdk.VirtualThreadEnd");
        recording.enable("jdk.VirtualThreadPinned").withThreshold(lockThreshold).withStackTrace();
        recording.enable("jdk.VirtualThreadSubmitFailed").withStackTrace();
        recording.enable("jdk.JavaMonitorInflate").withThreshold(lockThreshold).withStackTrace();
        recording.enable("jdk.JavaMonitorNotify").withThreshold(lockThreshold).withStackTrace();
        recording.enable("jdk.JavaMonitorDeflate").withThreshold(lockThreshold);
        recording.enable("jdk.JavaMonitorStatistics").withPeriod(periodic);
        recording.enable("jdk.ThreadContextSwitchRate").withPeriod(periodic);
        recording.enable("jdk.ThreadDump").withPeriod(cfg.getThreadDumpInterval());
    }

    private static void enableClassAndCompilerEvents(Recording recording, ProfilerConfig cfg) {
        Duration periodic = cfg.getPeriodicInterval();
        recording.enable("jdk.ClassLoad").withThreshold(Duration.ZERO).withStackTrace();
        recording.enable("jdk.ClassDefine").withStackTrace();
        recording.enable("jdk.ClassUnload");
        recording.enable("jdk.ClassLoadingStatistics").withPeriod(periodic);
        recording.enable("jdk.ClassLoaderStatistics").withPeriod(periodic);
        recording.enable("jdk.RedefineClasses").withThreshold(Duration.ZERO).withStackTrace();
        recording.enable("jdk.RetransformClasses").withThreshold(Duration.ZERO).withStackTrace();
        recording.enable("jdk.Compilation").withThreshold(Duration.ZERO);
        recording.enable("jdk.CompilerPhase").withThreshold(Duration.ZERO);
        recording.enable("jdk.CompilationFailure");
        recording.enable("jdk.Deoptimization").withStackTrace();
        recording.enable("jdk.CompilerStatistics").withPeriod(periodic);
        recording.enable("jdk.CompilerQueueUtilization").withPeriod(periodic);
        recording.enable("jdk.CodeCacheStatistics").withPeriod(periodic);
        recording.enable("jdk.CodeCacheFull");
    }

    private static void enableIoAndSystemEvents(Recording recording, ProfilerConfig cfg) {
        Duration ioThreshold = cfg.getIoThreshold();
        Duration periodic = cfg.getPeriodicInterval();
        recording.enable("jdk.FileRead").withThreshold(ioThreshold).with("throttle", "off").withStackTrace();
        recording.enable("jdk.FileWrite").withThreshold(ioThreshold).with("throttle", "off").withStackTrace();
        recording.enable("jdk.FileForce").withThreshold(ioThreshold).withStackTrace();
        recording.enable("jdk.SocketRead").withThreshold(ioThreshold).with("throttle", "off").withStackTrace();
        recording.enable("jdk.SocketWrite").withThreshold(ioThreshold).with("throttle", "off").withStackTrace();
        recording.enable("jdk.NetworkUtilization").withPeriod(periodic);
        recording.enable("jdk.CPULoad").withPeriod(periodic);
        recording.enable("jdk.ThreadCPULoad").withPeriod(periodic);
        recording.enable("jdk.JavaThreadStatistics").withPeriod(periodic);
        recording.enable("jdk.PhysicalMemory").withPeriod(periodic);
        recording.enable("jdk.ResidentSetSize").withPeriod(periodic);
        recording.enable("jdk.DirectBufferStatistics").withPeriod(periodic);
        recording.enable("jdk.GCHeapConfiguration");
        recording.enable("jdk.JVMInformation");
        recording.enable("jdk.OSInformation");
        recording.enable("jdk.CPUInformation");
        recording.enable("jdk.NativeMemoryUsage").withPeriod(periodic);
        recording.enable("jdk.NativeMemoryUsageTotal").withPeriod(periodic);
    }

    public static void startRecordingDefault(JfrProfiler jfrProfiler, ProfilerConfig profilerConfig, int idx, Object obj) {
        if ((idx & 1) != 0) {
            profilerConfig = new ProfilerConfig(null, null, null, null, null, null, null, 127, null);
        }
        jfrProfiler.startRecording(profilerConfig);
    }

    public Path stopAndSaveRecording(Path path, Function2 block) {
        Recording recording = activeRecording;
        if (recording == null) {
            throw new IllegalStateException("Profiler is not running");
        }
        Instant start = recordingStartedAt;
        try {
            recording.stop();
            Instant end = Instant.now();
            try (InputStream stream = recording.getStream(start, end);
                    OutputStream out = Files.newOutputStream(path)) {
                block.invoke(stream, out);
            }
            recording.close();
            activeRecording = null;
            recordingStartedAt = null;
            return path;
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    public void encryptStream(InputStream inputStream, OutputStream outputStream, SecretKey secretKey) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            outputStream.write(cipher.getIV());
            try (CipherOutputStream cipherOut = new CipherOutputStream(outputStream, cipher)) {
                ByteStreamsKt.copyTo(inputStream, cipherOut, STREAM_COPY_BUFFER_BYTES);
            }
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    public static final class ProfilerConfig {

        private static final List<String> DEFAULT_METHOD_FILTERS = CollectionsKt.listOf(new String[]{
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
        });

        @JvmField
        public static final int STABLE_MASK = 8;

        public final Duration cpuSampleInterval;
        public final Duration lockThreshold;
        public final Duration ioThreshold;
        public final Duration periodicInterval;
        public final Duration threadDumpInterval;
        public final Duration methodTraceThreshold;
        public final List methodFilters;

        public ProfilerConfig(
                Duration cpuSampleInterval,
                Duration lockThreshold,
                Duration ioThreshold,
                Duration periodicInterval,
                Duration threadDumpInterval,
                Duration methodTraceThreshold,
                List methodFilters) {
            this.cpuSampleInterval = cpuSampleInterval;
            this.lockThreshold = lockThreshold;
            this.ioThreshold = ioThreshold;
            this.periodicInterval = periodicInterval;
            this.threadDumpInterval = threadDumpInterval;
            this.methodTraceThreshold = methodTraceThreshold;
            this.methodFilters = methodFilters;
        }

        public ProfilerConfig(
                Duration cpuSample,
                Duration lockThresh,
                Duration ioThresh,
                Duration periodic,
                Duration threadDump,
                Duration traceThresh,
                List filters,
                int mask,
                DefaultConstructorMarker marker) {
            this(
                    (mask & 1) != 0 ? Duration.ofMillis(2L) : cpuSample,
                    (mask & 2) != 0 ? Duration.ofMillis(1L) : lockThresh,
                    (mask & 4) != 0 ? Duration.ofMillis(1L) : ioThresh,
                    (mask & 8) != 0 ? Duration.ofSeconds(1L) : periodic,
                    (mask & 16) != 0 ? Duration.ofSeconds(10L) : threadDump,
                    (mask & 32) != 0 ? Duration.ofMillis(1L) : traceThresh,
                    (mask & 64) != 0 ? DEFAULT_METHOD_FILTERS : filters);
        }

        public ProfilerConfig() {
            this(null, null, null, null, null, null, null, 127, null);
        }

        public Duration getCpuSampleInterval() {
            return this.cpuSampleInterval;
        }

        public Duration getLockThreshold() {
            return this.lockThreshold;
        }

        public Duration getIoThreshold() {
            return this.ioThreshold;
        }

        public Duration getPeriodicInterval() {
            return this.periodicInterval;
        }

        public Duration getThreadDumpInterval() {
            return this.threadDumpInterval;
        }

        public Duration getMethodTraceThreshold() {
            return this.methodTraceThreshold;
        }

        public List getMethodFilters() {
            return this.methodFilters;
        }

        @Override
        public String toString() {
            return "ProfilerConfig(cpuSampleInterval=" + this.cpuSampleInterval
                    + ", lockThreshold=" + this.lockThreshold
                    + ", ioThreshold=" + this.ioThreshold
                    + ", periodicInterval=" + this.periodicInterval
                    + ", threadDumpInterval=" + this.threadDumpInterval
                    + ", methodTraceThreshold=" + this.methodTraceThreshold
                    + ", methodFilters=" + this.methodFilters + ")";
        }

        @Override
        public int hashCode() {
            return Objects.hash(
                    this.cpuSampleInterval,
                    this.lockThreshold,
                    this.ioThreshold,
                    this.periodicInterval,
                    this.threadDumpInterval,
                    this.methodTraceThreshold,
                    this.methodFilters);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ProfilerConfig that)) {
                return false;
            }
            return Objects.equals(this.cpuSampleInterval, that.cpuSampleInterval)
                    && Objects.equals(this.lockThreshold, that.lockThreshold)
                    && Objects.equals(this.ioThreshold, that.ioThreshold)
                    && Objects.equals(this.periodicInterval, that.periodicInterval)
                    && Objects.equals(this.threadDumpInterval, that.threadDumpInterval)
                    && Objects.equals(this.methodTraceThreshold, that.methodTraceThreshold)
                    && Objects.equals(this.methodFilters, that.methodFilters);
        }
    }
}
