package zip.nebula.client.feature.debug;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;


public final class BugReportCollector {

    public static final BugReportCollector INSTANCE = new BugReportCollector();
    public static final AtomicBoolean uploading = new AtomicBoolean();
    public static final Regex LOG_TIMESTAMP_REGEX = new Regex("^\\[(\\d{2}:\\d{2}:\\d{2})]");

    private static final int MAX_PACKET_LOG_BYTES = 32 * 1024 * 1024;
    private static final int MAX_STANDARD_LOG_BYTES = 4 * 1024 * 1024;
    private static final int MAX_STATE_DUMP_BYTES = 1024 * 1024;
    private static final int MAX_TOTAL_CONFIG_BYTES = 4 * 1024 * 1024;
    private static final long LATEST_LOG_TAIL_BYTES = 8L * 1024 * 1024;
    private static final int RECENT_LOG_WINDOW_SECONDS = 30;
    private static final long CLOCK_SKEW_TOLERANCE_SECONDS = 5L;
    private static final int COMMIT_SHORT_HASH_LEN = 7;
    private static final int UTF8_CONTINUATION_MASK = 0xC0;
    private static final int UTF8_CONTINUATION_PREFIX = 0x80;

    private BugReportCollector() {
    }

    public void submitBugReport() {
        if (!RecordingFeature.INSTANCE.getEnabled()
                || !RecordingFeature.INSTANCE.getClipOnFailsafe()
                || !RecordingFeature.INSTANCE.isActive()) {
            NebulaChatLogger.processTextPrimary("Bug reports require failsafe clipping to be enabled and recording.");
            return;
        }
        if (NebulaClient.INSTANCE.getSessionStatus() == null) {
            NebulaChatLogger.processTextPrimary("You are not connected to Nebula.");
            return;
        }
        if (!uploading.compareAndSet(false, true)) {
            NebulaChatLogger.processTextPrimary("A bug report is already being uploaded.");
            return;
        }
        FailsafeGeneralFeature.INSTANCE.updateActiveJob();
        NebulaChatLogger.processTextInternal(
                "Collecting and uploading logs, configs, and the last 30 seconds. The clip will also remain in Nebula/recordings.");
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new BugReportUploadCoroutine(null));
    }

    private String redactSensitiveText(String str) {
        if (str == null) {
            return "";
        }
        String sessionToken = NebulaClient.INSTANCE.getSessionStatus();
        if (sessionToken == null || sessionToken.isEmpty()) {
            return str;
        }
        return str.replace(sessionToken, "[REDACTED]");
    }

    public byte[] collectRecentLogBytes() {
        return this.encodeSanitizedTail(PacketDumpFormatter.INSTANCE.getLabel(), MAX_PACKET_LOG_BYTES);
    }

    private byte[] encodeSanitizedTail(String str, int maxBytes) {
        byte[] byteVals = StringsKt.encodeToByteArray(this.redactSensitiveText(str).replace("\u0000", "\\u0000"));
        int index = RangesKt.coerceAtLeast(byteVals.length - maxBytes, 0);
        while (index < byteVals.length && (byteVals[index] & UTF8_CONTINUATION_MASK) == UTF8_CONTINUATION_PREFIX) {
            index++;
        }
        return ArraysKt.copyOfRange(byteVals, index, byteVals.length);
    }

    private Object collectNearbyBlocksDump(Continuation continuation) {
        CompletableDeferred deferred = CompletableDeferredKt.CompletableDeferred(null);
        NebulaRuntime.processCompletionCallbackPrimary(new BugReportDumpers.NearbyBlocksDumper(deferred));
        return deferred.await(continuation);
    }

    private Object collectPlayerStateDump(Continuation continuation) {
        CompletableDeferred deferred = CompletableDeferredKt.CompletableDeferred(null);
        NebulaRuntime.processCompletionCallbackPrimary(new BugReportDumpers.PlayerStateDumper(deferred));
        return deferred.await(continuation);
    }

    public Object buildBugReportZip(Continuation continuation) {
        BuildBugReportZipContinuation cont = unwrapContinuation(continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        ByteArrayOutputStream baos = null;
        IntRef totalConfigBytes = null;
        ZipOutputStream zipOut = null;
        Pair<String, Pair<String, Integer>>[] logPairs = null;
        List<File> sortedConfigs = null;

        try {
            switch (cont.label) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    baos = new ByteArrayOutputStream();
                    sortedConfigs = discoverSortedConfigFiles(NebulaClient.INSTANCE.getConfigDir());
                    totalConfigBytes = new IntRef();
                    zipOut = new ZipOutputStream(baos);
                    logPairs = this.createBaseLogSpecs();
                    spillZipState(cont, baos, totalConfigBytes, zipOut, logPairs, sortedConfigs, 1);
                    Object stateObj = this.collectPlayerStateDump(cont);
                    if (stateObj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    result = stateObj;
                    // fall through
                case 1:
                    if (cont.label == 1) {
                        baos = (ByteArrayOutputStream) cont.spilledBuilder;
                        totalConfigBytes = (IntRef) cont.spilledBlocks;
                        zipOut = (ZipOutputStream) cont.spilledPlayerState;
                        logPairs = castLogPairs(cont.spilledConfig);
                        sortedConfigs = castFileList(cont.spilledExtra);
                        ResultKt.throwOnFailure(result);
                    }
                    logPairs[4] = TuplesKt.to("logs/state.log", TuplesKt.to((String) result, MAX_STATE_DUMP_BYTES));
                    spillZipState(cont, baos, totalConfigBytes, zipOut, logPairs, sortedConfigs, 2);
                    Object blocksObj = this.collectNearbyBlocksDump(cont);
                    if (blocksObj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    result = blocksObj;
                    // fall through
                case 2:
                    if (cont.label == 2) {
                        baos = (ByteArrayOutputStream) cont.spilledBuilder;
                        totalConfigBytes = (IntRef) cont.spilledBlocks;
                        zipOut = (ZipOutputStream) cont.spilledPlayerState;
                        logPairs = castLogPairs(cont.spilledConfig);
                        sortedConfigs = castFileList(cont.spilledExtra);
                        ResultKt.throwOnFailure(result);
                    }
                    logPairs[5] = TuplesKt.to("logs/blocks.log", TuplesKt.to((String) result, MAX_STATE_DUMP_BYTES));
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            return this.finalizeZipBytes(baos, zipOut, logPairs, sortedConfigs, totalConfigBytes);
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private BuildBugReportZipContinuation unwrapContinuation(Continuation continuation) {
        if (continuation instanceof BuildBugReportZipContinuation existing
                && (existing.label & Integer.MIN_VALUE) != 0) {
            existing.label -= Integer.MIN_VALUE;
            return existing;
        }
        return new BuildBugReportZipContinuation(this, continuation);
    }

    private static void spillZipState(
            BuildBugReportZipContinuation cont,
            ByteArrayOutputStream baos,
            IntRef totalConfigBytes,
            ZipOutputStream zipOut,
            Pair<String, Pair<String, Integer>>[] logPairs,
            List<File> sortedConfigs,
            int nextLabel) {
        cont.spilledBuilder = baos;
        cont.spilledBlocks = totalConfigBytes;
        cont.spilledPlayerState = zipOut;
        cont.spilledConfig = logPairs;
        cont.spilledExtra = sortedConfigs;
        cont.label = nextLabel;
    }

    @SuppressWarnings("unchecked")
    private static Pair<String, Pair<String, Integer>>[] castLogPairs(Object obj) {
        return (Pair<String, Pair<String, Integer>>[]) obj;
    }

    @SuppressWarnings("unchecked")
    private static List<File> castFileList(Object obj) {
        return (List<File>) obj;
    }

    private static List<File> discoverSortedConfigFiles(File configDir) {
        List<File> candidateDirs = new ArrayList<>();
        candidateDirs.add(configDir);
        File[] children = configDir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (Files.isDirectory(child.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                    candidateDirs.add(child);
                }
            }
        }
        List<File> regularConfigFiles = new ArrayList<>();
        for (File dir : candidateDirs) {
            File cfg = FilesKt.resolve(dir, "config.json");
            if (Files.isRegularFile(cfg.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                regularConfigFiles.add(cfg);
            }
        }
        regularConfigFiles.sort(Comparator.comparing(File::getPath));
        return regularConfigFiles;
    }

    @SuppressWarnings("unchecked")
    private Pair<String, Pair<String, Integer>>[] createBaseLogSpecs() {
        String version = NebulaClient.INSTANCE.getVERSION();
        String branch = NebulaClient.INSTANCE.getBRANCH();
        String commit = StringsKt.take(NebulaClient.INSTANCE.getCOMMIT_HASH(), COMMIT_SHORT_HASH_LEN);
        String debugText = DebugLogStore.INSTANCE.resolveText(
                DurationKt.toDuration(RECENT_LOG_WINDOW_SECONDS, DurationUnit.SECONDS));

        Pair<String, Pair<String, Integer>>[] logPairs = new Pair[6];
        logPairs[0] = TuplesKt.to(
                "logs/debug.log",
                TuplesKt.to(
                        "# NebulaClient " + version + " (" + branch + "@" + commit + ") debug log\n" + debugText,
                        MAX_STANDARD_LOG_BYTES));
        logPairs[1] = TuplesKt.to(
                "logs/packets.log",
                TuplesKt.to(PacketDumpFormatter.INSTANCE.getLabel(), MAX_PACKET_LOG_BYTES));
        logPairs[2] = TuplesKt.to(
                "logs/pathfinding.log",
                TuplesKt.to(PathfinderSessionLogger.INSTANCE.getText(), MAX_STANDARD_LOG_BYTES));
        logPairs[3] = TuplesKt.to(
                "logs/latest.log",
                TuplesKt.to(this.readLatestLogSummary(), MAX_STANDARD_LOG_BYTES));
        return logPairs;
    }

    private byte[] finalizeZipBytes(
            ByteArrayOutputStream baos,
            ZipOutputStream zipOut,
            Pair<String, Pair<String, Integer>>[] logPairs,
            List<File> sortedConfigs,
            IntRef totalConfigBytes) throws IOException {
        try (ByteArrayOutputStream managedBaos = baos;
                ZipOutputStream managedZip = zipOut) {
            Map<String, Pair<String, Integer>> logMap = MapsKt.mapOf(logPairs);
            for (Map.Entry<String, Pair<String, Integer>> entry : logMap.entrySet()) {
                Pair<String, Integer> spec = entry.getValue();
                byte[] entryBytes = this.encodeSanitizedTail(spec.component1(), spec.component2());
                managedZip.putNextEntry(new ZipEntry(entry.getKey()));
                managedZip.write(entryBytes);
                managedZip.closeEntry();
            }

            File configRoot = NebulaClient.INSTANCE.getConfigDir();
            for (File cfgFile : sortedConfigs) {
                String rawJson = FilesKt.readText(cfgFile, StandardCharsets.UTF_8);
                byte[] cfgBytes = StringsKt.encodeToByteArray(this.redactSensitiveText(rawJson));
                if (totalConfigBytes.element + cfgBytes.length > MAX_TOTAL_CONFIG_BYTES) {
                    break;
                }
                totalConfigBytes.element += cfgBytes.length;
                String relPath = FilesKt.getInvariantSeparatorsPath(FilesKt.relativeTo(cfgFile, configRoot));
                managedZip.putNextEntry(new ZipEntry("configs/" + relPath));
                managedZip.write(cfgBytes);
                managedZip.closeEntry();
            }
            managedZip.finish();
            return managedBaos.toByteArray();
        }
    }

    private String readLatestLogSummary() {
        Object outcome;
        try {
            File latestLog = FilesKt.resolve(MinecraftAccessor.getInstance().gameDirectory, "logs/latest.log");
            try (RandomAccessFile raf = new RandomAccessFile(latestLog, "r")) {
                long length = raf.length();
                long startOffset = RangesKt.coerceAtLeast(length - LATEST_LOG_TAIL_BYTES, 0L);
                raf.seek(startOffset);
                long remaining = RangesKt.coerceAtLeast(raf.length() - startOffset, 0L);
                byte[] bytes = new byte[(int) remaining];
                raf.readFully(bytes);

                String text = new String(bytes, StandardCharsets.UTF_8);
                LocalDateTime now = LocalDateTime.now();
                BooleanRef withinWindow = new BooleanRef();
                Sequence lines = StringsKt.lineSequence(text);
                if (startOffset > 0L) {
                    lines = SequencesKt.drop(lines, 1);
                }
                Sequence matched = SequencesKt.filter(
                        lines,
                        (Function1) line -> isWithinRecentLogWindow(withinWindow, now, (String) line));
                String filtered = KotlinReflectBridge.SequencesKt_joinToString$default(
                        matched, "\n", null, null, 0, null, null, 62, null);
                outcome = KotlinResultUtils.of(filtered);
            }
        } catch (Throwable t) {
            outcome = KotlinResultUtils.of(ResultKt.createFailure(t));
        }
        return KotlinResultUtils.isFailure(outcome) ? "" : (String) outcome;
    }

    private static boolean isWithinRecentLogWindow(BooleanRef withinWindow, LocalDateTime now, String line) {
        MatchResult match = KotlinStringUtils.regexFind(LOG_TIMESTAMP_REGEX, line);
        if (match == null || match.getGroupValues() == null) {
            return withinWindow.element;
        }
        String timestampText = (String) match.getGroupValues().get(1);
        if (timestampText == null) {
            return withinWindow.element;
        }
        LocalDateTime parsed = now.toLocalDate().atTime(
                LocalTime.parse(timestampText, DateTimeFormatter.ISO_LOCAL_TIME));
        if (parsed.isAfter(now.plusSeconds(CLOCK_SKEW_TOLERANCE_SECONDS))) {
            parsed = parsed.minusDays(1L);
        }
        withinWindow.element = !parsed.isBefore(now.minusSeconds(RECENT_LOG_WINDOW_SECONDS))
                && !parsed.isAfter(now.plusSeconds(CLOCK_SKEW_TOLERANCE_SECONDS));
        return withinWindow.element;
    }

    public static AtomicBoolean getUploading() {
        return uploading;
    }

    public static final class BuildBugReportZipContinuation extends ContinuationImpl {

        public Object spilledBuilder;
        public Object spilledLogs;
        public Object spilledBlocks;
        public Object spilledPlayerState;
        public Object spilledMetadata;
        public Object spilledConfig;
        public Object spilledEntry;
        public Object spilledStream;
        public Object spilledExtra;
        public int entryIndex;
        public Object result;
        public final BugReportCollector this$0;
        public int label;

        public BuildBugReportZipContinuation(BugReportCollector this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return this.this$0.buildBugReportZip(this);
        }
    }
}
