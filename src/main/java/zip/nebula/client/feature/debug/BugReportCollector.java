package zip.nebula.client.feature.debug;

import androidx.compose.runtime.internal.StabilityInferred;
import io.ktor.client.HttpClient;
import io.ktor.client.plugins.HttpTimeoutConfig;
import io.ktor.client.plugins.HttpTimeoutKt;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.request.forms.FormBuilder;
import io.ktor.client.request.forms.FormDslKt;
import io.ktor.client.request.forms.FormPart;
import io.ktor.client.request.forms.MultiPartFormDataContent;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.ContentType;
import io.ktor.http.HeadersBuilder;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCode;
import io.ktor.http.HttpStatusCodeKt;
import io.ktor.http.content.OutgoingContent;
import io.ktor.util.reflect.TypeInfo;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KType;
import kotlin.reflect.KTypeProjection;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.core.CombatDebugCommand;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.BlockQueryUtil;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BugReportCollector {

    public static final BugReportCollector INSTANCE = new BugReportCollector();

    public static final AtomicBoolean uploading = new AtomicBoolean();

    public static final Regex LOG_TIMESTAMP_REGEX = new Regex("^\\[(\\d{2}:\\d{2}:\\d{2})]");

    public final void submitBugReport() {
        if (!RecordingFeature.INSTANCE.getEnabled()
                || !RecordingFeature.INSTANCE.getClipOnFailsafe()
                || !RecordingFeature.INSTANCE.isActive()) {
            NebulaChatLogger.processTextPrimary("Bug reports require failsafe clipping to be enabled and recording.");
            return;
        }
        String sessionToken = NebulaClient.INSTANCE.getSessionStatus();
        if (sessionToken == null) {
            NebulaChatLogger.processTextPrimary("You are not connected to Nebula.");
            return;
        }
        if (!uploading.compareAndSet(false, true)) {
            NebulaChatLogger.processTextPrimary("A bug report is already being uploaded.");
            return;
        }
        FailsafeGeneralFeature.INSTANCE.updateActiveJob();
        NebulaChatLogger.processTextInternal("Collecting and uploading logs, configs, and the last 30 seconds. The clip will also remain in Nebula/recordings.");
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new BugReportCollector.UploadBugReportCoroutine(null));
    }

    private final String redactSensitiveText(String str) {
        if (str == null) {
            return "";
        }
        String sessionToken = NebulaClient.INSTANCE.getSessionStatus();
        if (sessionToken == null || sessionToken.isEmpty()) {
            return str;
        }
        return str.replace(sessionToken, "[REDACTED]");
    }

    public final byte[] collectRecentLogBytes() {
        return this.encodeSanitizedTail(PacketDumpFormatter.INSTANCE.getLabel(), 33554432);
    }

    private byte[] encodeSanitizedTail(String str, int idx) {
        byte[] byteVals = StringsKt.encodeToByteArray(this.redactSensitiveText(str).replace("\u0000", "\\u0000"));
        int index = RangesKt.coerceAtLeast(byteVals.length - idx, 0);
        while (index < byteVals.length && (byteVals[index] & 192) == 128) {
            index++;
        }
        return ArraysKt.copyOfRange(byteVals, index, byteVals.length);
    }

    private final Object collectNearbyBlocksDump(Continuation continuation) {
        CompletableDeferred deferred = CompletableDeferredKt.CompletableDeferred(null);
        NebulaRuntime.processCompletionCallbackPrimary(new BugReportCollector.NearbyBlocksDumper(deferred));
        return deferred.await(continuation);
    }

    private final Object collectPlayerStateDump(Continuation continuation) {
        CompletableDeferred deferred = CompletableDeferredKt.CompletableDeferred(null);
        NebulaRuntime.processCompletionCallbackPrimary(new BugReportCollector.PlayerStateDumper(deferred));
        return deferred.await(continuation);
    }

    public final Object buildBugReportZip(Continuation continuation) {
        BugReportCollector.BuildBugReportZipContinuation cont;
        if (continuation instanceof BugReportCollector.BuildBugReportZipContinuation existing
                && (existing.label & Integer.MIN_VALUE) != 0) {
            existing.label -= Integer.MIN_VALUE;
            cont = existing;
        } else {
            cont = new BugReportCollector.BuildBugReportZipContinuation(this, continuation);
        }

        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        ByteArrayOutputStream baos;
        IntRef totalConfigBytes;
        ZipOutputStream zipOut;
        Pair[] logPairs;
        List<File> sortedConfigs;

        try {
            switch (cont.label) {
                case 0: {
                    ResultKt.throwOnFailure(result);
                    baos = new ByteArrayOutputStream();
                    File configDir = NebulaClient.INSTANCE.getConfigDir();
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
                    sortedConfigs = regularConfigFiles;
                    totalConfigBytes = new IntRef();
                    zipOut = new ZipOutputStream(baos);

                    String version = NebulaClient.INSTANCE.getVERSION();
                    String branch = NebulaClient.INSTANCE.getBRANCH();
                    String commit = StringsKt.take(NebulaClient.INSTANCE.getCOMMIT_HASH(), 7);
                    String debugText = DebugLogStore.INSTANCE.resolveText(DurationKt.toDuration(30, DurationUnit.SECONDS));

                    logPairs = new Pair[6];
                    logPairs[0] = TuplesKt.to(
                            "logs/debug.log",
                            TuplesKt.to("# NebulaClient " + version + " (" + branch + "@" + commit + ") debug log\n" + debugText, 4194304));
                    logPairs[1] = TuplesKt.to("logs/packets.log", TuplesKt.to(PacketDumpFormatter.INSTANCE.getLabel(), 33554432));
                    logPairs[2] = TuplesKt.to("logs/pathfinding.log", TuplesKt.to(PathfinderSessionLogger.INSTANCE.getText(), 4194304));
                    logPairs[3] = TuplesKt.to("logs/latest.log", TuplesKt.to(this.readLatestLogSummary(), 4194304));

                    cont.spilledBuilder = baos;
                    cont.spilledBlocks = totalConfigBytes;
                    cont.spilledPlayerState = zipOut;
                    cont.spilledConfig = logPairs;
                    cont.spilledExtra = sortedConfigs;
                    cont.label = 1;
                    Object stateObj = this.collectPlayerStateDump(cont);
                    if (stateObj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    result = stateObj;
                    // fall through
                }
                case 1: {
                    if (cont.label == 1) {
                        baos = (ByteArrayOutputStream) cont.spilledBuilder;
                        totalConfigBytes = (IntRef) cont.spilledBlocks;
                        zipOut = (ZipOutputStream) cont.spilledPlayerState;
                        logPairs = (Pair[]) cont.spilledConfig;
                        sortedConfigs = (List<File>) cont.spilledExtra;
                        ResultKt.throwOnFailure(result);
                    } else {
                        throw new IllegalStateException("Unreachable");
                    }
                    logPairs[4] = TuplesKt.to("logs/state.log", TuplesKt.to((String) result, 1048576));

                    cont.spilledBuilder = baos;
                    cont.spilledBlocks = totalConfigBytes;
                    cont.spilledPlayerState = zipOut;
                    cont.spilledConfig = logPairs;
                    cont.spilledExtra = sortedConfigs;
                    cont.label = 2;
                    Object blocksObj = this.collectNearbyBlocksDump(cont);
                    if (blocksObj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    result = blocksObj;
                    // fall through
                }
                case 2: {
                    if (cont.label == 2) {
                        baos = (ByteArrayOutputStream) cont.spilledBuilder;
                        totalConfigBytes = (IntRef) cont.spilledBlocks;
                        zipOut = (ZipOutputStream) cont.spilledPlayerState;
                        logPairs = (Pair[]) cont.spilledConfig;
                        sortedConfigs = (List<File>) cont.spilledExtra;
                        ResultKt.throwOnFailure(result);
                    } else {
                        throw new IllegalStateException("Unreachable");
                    }
                    logPairs[5] = TuplesKt.to("logs/blocks.log", TuplesKt.to((String) result, 1048576));
                    break;
                }
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Throwable zipEx = null;
            try {
                Map<String, Pair<String, Integer>> logMap = MapsKt.mapOf(logPairs);
                for (Map.Entry<String, Pair<String, Integer>> entry : logMap.entrySet()) {
                    Pair<String, Integer> spec = entry.getValue();
                    byte[] entryBytes = this.encodeSanitizedTail(spec.component1(), spec.component2().intValue());
                    zipOut.putNextEntry(new ZipEntry(entry.getKey()));
                    zipOut.write(entryBytes);
                    zipOut.closeEntry();
                }

                File configRoot = NebulaClient.INSTANCE.getConfigDir();
                for (File cfgFile : sortedConfigs) {
                    String rawJson = FilesKt.readText(cfgFile, StandardCharsets.UTF_8);
                    byte[] cfgBytes = StringsKt.encodeToByteArray(this.redactSensitiveText(rawJson));
                    if (totalConfigBytes.element + cfgBytes.length > 4194304) {
                        break;
                    }
                    totalConfigBytes.element += cfgBytes.length;
                    String relPath = FilesKt.getInvariantSeparatorsPath(FilesKt.relativeTo(cfgFile, configRoot));
                    zipOut.putNextEntry(new ZipEntry("configs/" + relPath));
                    zipOut.write(cfgBytes);
                    zipOut.closeEntry();
                }
            } catch (Throwable t) {
                zipEx = t;
                throw t;
            } finally {
                CloseableKt.closeFinally(zipOut, zipEx);
            }

            Throwable baosEx = null;
            try {
                return baos.toByteArray();
            } catch (Throwable t) {
                baosEx = t;
                throw t;
            } finally {
                CloseableKt.closeFinally(baos, baosEx);
            }
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private final String readLatestLogSummary() {
        Object outcome;
        try {
            File latestLog = FilesKt.resolve(MinecraftAccessor.getInstance().gameDirectory, "logs/latest.log");
            RandomAccessFile raf = new RandomAccessFile(latestLog, "r");
            Throwable rafEx = null;
            String filtered;
            try {
                long length = raf.length();
                long startOffset = RangesKt.coerceAtLeast(length - 8388608L, 0L);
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
                        (Function1) line -> BugReportCollector.isWithinRecentLogWindow(withinWindow, now, (String) line));
                filtered = KotlinReflectBridge.SequencesKt_joinToString$default(matched, "\n", null, null, 0, null, null, 62, null);
            } catch (Throwable t) {
                rafEx = t;
                throw t;
            } finally {
                CloseableKt.closeFinally(raf, rafEx);
            }
            outcome = KotlinResultUtils.of(filtered);
        } catch (Throwable t) {
            outcome = KotlinResultUtils.of(ResultKt.createFailure(t));
        }
        return KotlinResultUtils.isFailure(outcome) ? "" : (String) outcome;
    }

    private static final boolean isWithinRecentLogWindow(BooleanRef booleanRef, LocalDateTime localDateTime, String str) {
        MatchResult match = KotlinStringUtils.regexFind(LOG_TIMESTAMP_REGEX, str);
        if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
                String text = (String) groups.get(1);
                if (text != null) {
                    String text2 = text;
                    LocalDateTime localDateTime2 = localDateTime.toLocalDate().atTime(LocalTime.parse(text2, DateTimeFormatter.ISO_LOCAL_TIME));
                    if (localDateTime2.compareTo(localDateTime.plusSeconds(5L)) > 0) {
                        localDateTime2 = localDateTime2.minusDays(1L);
                    }
                    booleanRef.element = localDateTime2.compareTo(localDateTime.minusSeconds(30L)) >= 0 && localDateTime2.compareTo(localDateTime.plusSeconds(5L)) <= 0;
                }
            }
        }
        return booleanRef.element;
    }

    public static final AtomicBoolean getUploading() {
        return uploading;
    }

public static final class NearbyBlocksDumper implements Runnable {

        public final CompletableDeferred resultDeferred;

        public NearbyBlocksDumper(CompletableDeferred resultDeferred2) {
            this.resultDeferred = resultDeferred2;
        }

        @Override
        public final void run() {
            CompletableDeferred resultDeferred2 = this.resultDeferred;
            Object player = MinecraftAccessor.getPlayer();
            Object str;
            if (player == null) {
                str = "";
            } else {
                LocalPlayer player2 = ((LocalPlayer) player);
                if (MinecraftAccessor.getLevel() == null) {
                    str = "";
                } else {
                    Object obj;
                    try {
                        StringBuilder sb = new StringBuilder();
                        StringBuilder stringBuilder = sb;
                        BlockPos pos = player2.blockPosition();
                        int x = pos.getX();
                        int z = pos.getZ();
                        int y = pos.getY();
                        int idx = x;
                        sb.append("Player block: " + idx + " " + y + " " + z + " (air omitted)").append('\n');
                        int index = pos.getX() - 10;
                        int index2 = pos.getY() - 10;
                        int index3 = pos.getZ() - 10;
                        int index4 = pos.getX() + 9;
                        int index5 = pos.getY() + 19;
                        int index6 = pos.getZ() + 9;
                        CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                        final int[] xBox = new int[]{ x };
                        BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                            BlockState blockState = mutableBlockEntry.state;
                            if (!blockState.isAir()) {
                                BlockPos pos2 = mutableBlockEntry.getPos();
                                BlockState state = mutableBlockEntry.getState();
                                xBox[0] = pos2.getX();
                                int z2 = pos2.getZ();
                                int y2 = pos2.getY();
                                stringBuilder.append(xBox[0] + " " + y2 + " " + z2 + ": " + state).append('\n');
                            }
                        });
                        x = xBox[0];
                        obj = KotlinResultUtils.of(sb.toString());
                    } catch (Throwable throwable) {
                        obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
                    if (ex == null) {
                        player = obj;
                    } else {
                        obj = ex;
                        player = (("Failed to dump nearby blocks: " + obj));
                    }
                    str = (player);
                }
            }
            resultDeferred2.complete(((String) str));
        }
    }

    public static final class PlayerStateDumper implements Runnable {

        public final CompletableDeferred resultDeferred;

        public PlayerStateDumper(CompletableDeferred resultDeferred2) {
            this.resultDeferred = resultDeferred2;
        }

        @Override
        public final void run() {
            ChestMenu chestMenu = null;
            Object obj = null;
            CompletableDeferred resultDeferred2 = this.resultDeferred;
            Object player = MinecraftAccessor.getPlayer();
            Object str;
            if (player == null) {
                str = "";
            } else {
                LocalPlayer player2 = ((LocalPlayer) player);
                Object item3;
                try {
                    StringBuilder sb = new StringBuilder();
                    StringBuilder stringBuilder = sb;
                    double attributeValue = player2.getAttributeValue(Attributes.MOVEMENT_SPEED);
                    String text5 = NebulaRuntime.resolveTextEntry(player2.getDeltaMovement());
                    boolean isSprinting = player2.isSprinting();
                    double value = attributeValue;
                    sb.append("Minecraft speed: " + value + ", sprinting=" + isSprinting + ", velocity=" + text5).append('\n');
                    sb.append("Hypixel speed: " + ActionBarStatsParser.INSTANCE.getCount()).append('\n');
                    sb.append('\n');
                    sb.append("===== Inventory =====").append('\n');
                    Iterable intRange = new IntRange(0, 40);
                    Inventory inventory = player2.getInventory();
                    String text6 = "Inventory";
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
                    Iterator it = intRange.iterator();
                    while (it.hasNext()) {
                        int idx = ((IntIterator) it).nextInt();
                        list.add(inventory.getItem(idx));
                    }
                    List list2 = (List) list;
                    sb.append(InventoryDumperFeature.INSTANCE.transformLabel(text6, list2)).append('\n');
                    AbstractContainerMenu containerMenu = player2.containerMenu;
                    ChestMenu chestMenu2 = containerMenu instanceof ChestMenu ? (ChestMenu) containerMenu : null;
                    if (containerMenu instanceof ChestMenu) {
                        String text7;
                        label97: {
                            chestMenu = chestMenu2;
                            sb.append("===== Container =====").append('\n');
                            obj = InventoryDumperFeature.INSTANCE;
                            Screen screen = MinecraftAccessor.getInstance().gui.screen();
                            if (screen != null) {
                                Component title = screen.getTitle();
                                if (title != null) {
                                    text7 = title.getString();
                                    break label97;
                                }
                            }
                            text7 = null;
                        }
                        if (text7 == null) {
                            text7 = "";
                        }
                        sb.append(((InventoryDumperFeature)(obj)).transformLabel(text7, CollectionsKt.toList(chestMenu.getContainer()))).append('\n');
                    }
                    sb.append("===== Nearby entities =====").append('\n');
                    String text = CombatDebugCommand.INSTANCE.getText();
                    if (text == null) {
                        text = "None within 5 blocks.";
                    }
                    sb.append(text).append('\n');
                    sb.append('\n');
                    sb.append("===== Scoreboard =====").append('\n');
                    TabListStateTracker.Sidebar nestedState = TabListStateTracker.INSTANCE.getNestedState();
                    if (nestedState != null) {
                        Component title2 = nestedState.getTitle();
                        if (title2 != null) {
                            String text2 = title2.getString();
                            if (text2 != null) {
                                String text8 = NebulaRuntime.parseTextSecondary(text2);
                                if (text8 != null) {
                                    String text9 = text8;
                                    sb.append(text9).append('\n');
                                }
                            }
                        }
                    }
                    Iterable secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
                    for (Object item : secondaryItems) {
                        String text10 = (String) item;
                        stringBuilder.append(text10).append('\n');
                    }
                    stringBuilder.append('\n');
                    stringBuilder.append("===== Tab list =====").append('\n');
                    Component currentHeader = TabListManager.INSTANCE.getCurrentHeader();
                    if (currentHeader != null) {
                        String text3 = currentHeader.getString();
                        if (text3 != null) {
                            String text11 = NebulaRuntime.parseTextSecondary(text3);
                            if (text11 != null) {
                                String text12 = text11;
                                stringBuilder.append("Header: " + text12).append('\n');
                            }
                        }
                    }
                    secondaryItems = TabListManager.INSTANCE.getStrippedLines();
                    for (Object item2 : secondaryItems) {
                        String text13 = (String) item2;
                        stringBuilder.append(text13).append('\n');
                    }
                    Component currentFooter = TabListManager.INSTANCE.getCurrentFooter();
                    if (currentFooter != null) {
                        String text4 = currentFooter.getString();
                        if (text4 != null) {
                            String text14 = NebulaRuntime.parseTextSecondary(text4);
                            if (text14 != null) {
                                String text15 = text14;
                                stringBuilder.append("Footer: " + text15);
                            }
                        }
                    }
                    item3 = KotlinResultUtils.of(sb.toString());
                } catch (Throwable throwable) {
                    item3 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                }
                Throwable ex = KotlinResultUtils.exceptionOrNull(item3);
                if (ex == null) {
                    player = item3;
                } else {
                    item3 = ex;
                    player = (("Failed to dump the player state: " + item3));
                }
                str = (player);
            }
            resultDeferred2.complete(((String) str));
        }
    }

    public static final class UploadBugReportCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object spilledScope;

        public Object spilledArchive;

        public Object spilledHttpClient;

        public Object spilledMultipart;

        public Object spilledResponse;

        public Object spilledBody;

        public Object spilledHeaders;

        public Object spilledUrl;

        public Object spilledReportId;

        public Object spilledFailure;

        public Object spilledTemp;

        public int stateFlags;

        public int label;

        public Object receiver;

        public UploadBugReportCoroutine(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object outcome;
            try {
                byte[] clipBytes = null;
                HttpClient httpClient = null;
                String uploadUrl = null;
                FormBuilder formBuilder = null;
                HttpResponse response = null;
                int statusCode = 0;

                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(param1);
                        clipBytes = RecordingFeature.INSTANCE.encodeReplayBuffer();
                        if (clipBytes == null) {
                            throw new IllegalStateException("Unable to save the replay.");
                        }
                        if (clipBytes.length > 52428800) {
                            throw new IllegalArgumentException("The replay is too large to upload.");
                        }
                        httpClient = NebulaRuntime.getHTTP_CLIENT();
                        uploadUrl = "https://api.nebulaclient.net/bug-reports";
                        formBuilder = new FormBuilder();
                        MacroBase recentMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                        if (recentMacro == null) {
                            MacroBase previousMacro = MacroLifecycleManager.INSTANCE.getPrimaryActiveMacro();
                            if (previousMacro != null) {
                                long elapsed = KotlinStdlib.instantMinus(Clock.System.INSTANCE.now(), MacroLifecycleManager.INSTANCE.getPrimaryLastUpdateInstant());
                                if (KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(5, DurationUnit.MINUTES)) <= 0) {
                                    recentMacro = previousMacro;
                                }
                            }
                        }
                        if (recentMacro != null) {
                            KotlinReflectBridge.FormBuilder_append$default(formBuilder, "lastMacro", recentMacro.getMacroName(), null, 4, null);
                        }
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.spilledScope = scope;
                        this.spilledArchive = clipBytes;
                        this.spilledHttpClient = httpClient;
                        this.spilledMultipart = uploadUrl;
                        this.spilledResponse = formBuilder;
                        this.label = 1;
                        Object zipObj = BugReportCollector.INSTANCE.buildBugReportZip(this);
                        if (zipObj == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        param1 = zipObj;
                        // fall through into stage 1 completion
                    case 1: {
                        if (this.label == 1) {
                            formBuilder = (FormBuilder) this.spilledResponse;
                            uploadUrl = (String) this.spilledMultipart;
                            httpClient = (HttpClient) this.spilledHttpClient;
                            clipBytes = (byte[]) this.spilledArchive;
                            scope = (CoroutineScope) this.spilledScope;
                            ResultKt.throwOnFailure(param1);
                        }
                        byte[] logsZip = (byte[]) param1;
                        HeadersBuilder logsHeaders = new HeadersBuilder();
                        logsHeaders.append("Content-Type", "application/zip");
                        logsHeaders.append("Content-Disposition", "filename=\"logs-and-configs.zip\"");
                        formBuilder.append("logs", logsZip, logsHeaders.build());

                        HeadersBuilder clipHeaders = new HeadersBuilder();
                        clipHeaders.append("Content-Type", "video/mp4");
                        clipHeaders.append("Content-Disposition", "filename=\"clip.mp4\"");
                        formBuilder.append("clip", clipBytes, clipHeaders.build());

                        FormPart[] parts = (FormPart[]) ((Collection) formBuilder.build()).toArray(new FormPart[0]);
                        List multipartData = FormDslKt.formData((FormPart[]) Arrays.copyOf(parts, parts.length));

                        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
                        requestBuilder.setMethod(HttpMethod.Post);
                        String boundary = UUID.randomUUID().toString();
                        MultiPartFormDataContent multipartBody = new MultiPartFormDataContent(
                                multipartData,
                                boundary,
                                ContentType.MultiPart.INSTANCE.getFormData().withParameter("boundary", boundary));
                        requestBuilder.setBody(multipartBody);
                        if (multipartBody instanceof OutgoingContent) {
                            requestBuilder.setBodyType(null);
                        } else {
                            KType kType;
                            try {
                                kType = Reflection.typeOf(MultiPartFormDataContent.class);
                            } catch (Throwable ignored) {
                                kType = null;
                            }
                            requestBuilder.setBodyType(new TypeInfo(Reflection.getOrCreateKotlinClass(MultiPartFormDataContent.class), false, kType));
                        }
                        HttpRequestKt.url(requestBuilder, uploadUrl);
                        UtilsKt.bearerAuth(requestBuilder, NebulaClient.INSTANCE.getSessionStatus());
                        HttpTimeoutKt.timeout(requestBuilder, (Function1) config -> BugReportCollector.UploadBugReportCoroutine.configureUploadTimeout((HttpTimeoutConfig) config));

                        HttpStatement statement = new HttpStatement(requestBuilder, httpClient);
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.spilledScope = scope;
                        this.spilledArchive = SpillingKt.nullOutSpilledVariable(clipBytes);
                        this.spilledHttpClient = SpillingKt.nullOutSpilledVariable(httpClient);
                        this.spilledMultipart = SpillingKt.nullOutSpilledVariable(uploadUrl);
                        this.spilledResponse = SpillingKt.nullOutSpilledVariable(multipartData);
                        this.spilledBody = null;
                        this.spilledHeaders = null;
                        this.spilledUrl = null;
                        this.spilledReportId = null;
                        this.spilledFailure = null;
                        this.spilledTemp = SpillingKt.nullOutSpilledVariable(requestBuilder);
                        this.label = 2;
                        Object execObj = statement.execute(this);
                        if (execObj == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        param1 = execObj;
                        // fall through into stage 2 completion
                    }
                    case 2: {
                        if (this.label == 2) {
                            scope = (CoroutineScope) this.spilledScope;
                            ResultKt.throwOnFailure(param1);
                        }
                        response = (HttpResponse) param1;
                        if (HttpStatusCodeKt.isSuccess(response.getStatus())) {
                            KType mapType;
                            try {
                                mapType = Reflection.typeOf(
                                        Map.class,
                                        KTypeProjection.invariant(Reflection.typeOf(String.class)),
                                        KTypeProjection.invariant(Reflection.typeOf(String.class)));
                            } catch (Throwable ignored) {
                                mapType = null;
                            }
                            TypeInfo typeInfo = new TypeInfo(Reflection.getOrCreateKotlinClass(Map.class), false, mapType);
                            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                            this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
                            this.spilledArchive = SpillingKt.nullOutSpilledVariable(response);
                            this.spilledHttpClient = null;
                            this.spilledMultipart = null;
                            this.spilledResponse = null;
                            this.spilledBody = null;
                            this.spilledHeaders = null;
                            this.spilledUrl = null;
                            this.spilledReportId = null;
                            this.spilledFailure = null;
                            this.spilledTemp = null;
                            this.label = 3;
                            Object bodyObj = response.getCall().bodyNullable(typeInfo, this);
                            if (bodyObj == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            param1 = bodyObj;
                            // process stage 3 directly
                            if (param1 == null) {
                                throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.Map<kotlin.String, kotlin.String>");
                            }
                            String reportId = (String) ((Map) param1).get("id");
                            if (reportId == null) {
                                throw new IllegalStateException("Server did not return a bug report ID.");
                            }
                            NebulaRuntime.processCompletionCallbackSecondary(() -> BugReportCollector.UploadBugReportCoroutine.copyUrlToClipboard(reportId));
                            outcome = KotlinResultUtils.of("Bug report uploaded successfully. If you want to add a message to it, create a bug report on Discord and include this ID (copied to clipboard): " + reportId);
                            break;
                        }
                        if (Objects.equals(response.getStatus(), HttpStatusCode.Companion.getTooManyRequests())) {
                            outcome = KotlinResultUtils.of("Bug report limit reached (3 per 10 minutes, 5 per hour).");
                            break;
                        }
                        statusCode = response.getStatus().getValue();
                        String errorMessage = null;
                        try {
                            KType mapType;
                            try {
                                mapType = Reflection.typeOf(
                                        Map.class,
                                        KTypeProjection.invariant(Reflection.typeOf(String.class)),
                                        KTypeProjection.invariant(Reflection.typeOf(String.class)));
                            } catch (Throwable ignored) {
                                mapType = null;
                            }
                            TypeInfo typeInfo = new TypeInfo(Reflection.getOrCreateKotlinClass(Map.class), false, mapType);
                            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                            this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
                            this.spilledArchive = response;
                            this.spilledHttpClient = null;
                            this.spilledMultipart = null;
                            this.spilledResponse = null;
                            this.spilledBody = null;
                            this.spilledHeaders = null;
                            this.spilledUrl = null;
                            this.spilledReportId = null;
                            this.spilledFailure = null;
                            this.spilledTemp = null;
                            this.stateFlags = statusCode;
                            this.label = 4;
                            Object errBody = response.getCall().bodyNullable(typeInfo, this);
                            if (errBody == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            if (errBody == null) {
                                throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.Map<kotlin.String, kotlin.String>");
                            }
                            errorMessage = (String) ((Map) errBody).get("error");
                        } catch (Throwable ignored) {
                            errorMessage = null;
                        }
                        String detail = (errorMessage != null && !StringsKt.isBlank(errorMessage))
                                ? errorMessage
                                : response.getStatus().getDescription();
                        throw new IllegalStateException("Upload failed (" + statusCode + "): " + detail);
                    }
                    case 3: {
                        ResultKt.throwOnFailure(param1);
                        if (param1 == null) {
                            throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.Map<kotlin.String, kotlin.String>");
                        }
                        String reportId = (String) ((Map) param1).get("id");
                        if (reportId == null) {
                            throw new IllegalStateException("Server did not return a bug report ID.");
                        }
                        NebulaRuntime.processCompletionCallbackSecondary(() -> BugReportCollector.UploadBugReportCoroutine.copyUrlToClipboard(reportId));
                        outcome = KotlinResultUtils.of("Bug report uploaded successfully. If you want to add a message to it, create a bug report on Discord and include this ID (copied to clipboard): " + reportId);
                        break;
                    }
                    case 4: {
                        statusCode = this.stateFlags;
                        response = (HttpResponse) this.spilledArchive;
                        String errorMessage = null;
                        try {
                            ResultKt.throwOnFailure(param1);
                            if (param1 == null) {
                                throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.Map<kotlin.String, kotlin.String>");
                            }
                            errorMessage = (String) ((Map) param1).get("error");
                        } catch (Throwable ignored) {
                            errorMessage = null;
                        }
                        String detail = (errorMessage != null && !StringsKt.isBlank(errorMessage))
                                ? errorMessage
                                : response.getStatus().getDescription();
                        throw new IllegalStateException("Upload failed (" + statusCode + "): " + detail);
                    }
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            } catch (Throwable throwable) {
                outcome = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            if (KotlinResultUtils.isSuccess(outcome)) {
                String successMessage = (String) outcome;
                NebulaRuntime.processCompletionCallbackSecondary(() -> BugReportCollector.UploadBugReportCoroutine.notifyUploadSuccess(successMessage));
            }
            Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
            if (failure != null) {
                NebulaRuntime.processCompletionCallbackSecondary(() -> BugReportCollector.UploadBugReportCoroutine.notifyUploadError(failure));
            }
            BugReportCollector.getUploading().set(false);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            BugReportCollector.UploadBugReportCoroutine uploadBugReportCoroutine = new BugReportCollector.UploadBugReportCoroutine(continuation);
            uploadBugReportCoroutine.receiver = obj;
            return uploadBugReportCoroutine;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((BugReportCollector.UploadBugReportCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit configureUploadTimeout(HttpTimeoutConfig httpTimeoutConfig) {
            httpTimeoutConfig.setRequestTimeoutMillis(120000L);
            return Unit.INSTANCE;
        }

        public static final void copyUrlToClipboard(String str) {
            MinecraftAccessor.getInstance().keyboardHandler.setClipboard(str);
        }

        public static final void notifyUploadSuccess(String str) {
            NebulaChatLogger.processTextInternal(str);
        }

        public static final void notifyUploadError(Throwable ex) {
            String message = ex.getMessage();
            if (message == null) {
                message = "Failed to upload bug report.";
            }
            NebulaChatLogger.processTextPrimary(message);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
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
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return this.this$0.buildBugReportZip(this);
        }
    }
}
