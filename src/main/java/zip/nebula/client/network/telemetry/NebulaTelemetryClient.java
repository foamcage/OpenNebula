package zip.nebula.client.network.telemetry;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.NativeImage;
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
import io.ktor.http.HttpMessagePropertiesKt;
import io.ktor.http.HttpMethod;
import io.ktor.http.HttpStatusCode;
import io.ktor.http.HttpStatusCodeKt;
import io.ktor.http.content.NullBody;
import io.ktor.http.content.OutgoingContent;
import io.ktor.util.reflect.TypeInfo;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlin.time.Clock;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonObject;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.ModerationEvents.BanEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.debug.BugReportCollector;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.model.Role;
import zip.nebula.client.network.packet.IrcAndChatPackets.ChatHistoryPacket;
import zip.nebula.client.network.packet.MacroControlPackets.MacroPingPacket;
import zip.nebula.client.network.packet.MacroControlPackets.RequestMacroTimeWarningPacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class NebulaTelemetryClient {
    private static final String[] BAN_TIME_MARKERS = new String[]{
        "23h 59m 59s",
        "23h 59m 58s",
        "23h 59m 57s",
        "23h 59m 56s"
    };

    public static final NebulaTelemetryClient INSTANCE;
    public static final Cache cache;
    public static final Regex PATTERN;
    public static boolean active;

    private static void renderDeferredResult(CompletableDeferred completableDeferred) {
        Screenshot.takeScreenshot(
            MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget(),
            1,
            (Consumer<NativeImage>) nativeImage -> updateDeferredResult(completableDeferred, nativeImage)
        );
    }

    public final MacroBase resolveMacroByName(String str) {
        return null;
    }

    public final Map collectMacroStatusMap() {
        return Collections.emptyMap();
    }

    public static boolean isActive() {
        return active;
    }

    private Object submitBanReportAsync(
        String str,
        String str2,
        String str3,
        String str4,
        SkyBlockProfileTracker.Stage stage,
        Continuation continuation
    ) {
        return null;
    }

    public final Cache getCache() {
        return cache;
    }

    private void uploadTelemetryAttachment(String str, String str2, ContentType contentType, byte[] byteVals) {
    }

    public static final Object executeAsync(
        NebulaTelemetryClient nebulaTelemetryClient,
        String str,
        String str2,
        String str3,
        String str4,
        SkyBlockProfileTracker.Stage stage,
        Continuation continuation
    ) {
        return nebulaTelemetryClient.submitBanReportAsync(str, str2, str3, str4, stage, continuation);
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (!(receive.getPacket() instanceof ClientboundDisconnectPacket disconnectPacket)) {
            return;
        }
        String rawReason = NebulaRuntime.parseTextSecondary(disconnectPacket.reason().getString());
        if (!isMatchingTemporaryBanDisconnect(rawReason)) {
            return;
        }

        MatchResult match = KotlinStringUtils.regexFind(PATTERN, NebulaRuntime.parseTextSecondary(rawReason));
        if (match == null) {
            return;
        }
        String reason = extractNamedGroupValue(match, "reason");
        String duration = extractNamedGroupValue(match, "duration");
        String banId = extractNamedGroupValue(match, "banid");
        if (reason != null && duration != null && banId != null) {
            new BanEvent.Received(rawReason, reason, duration, banId).postEvent();
        }
    }

    private static boolean isMatchingTemporaryBanDisconnect(String text) {
        if (!text.contains("You are temporarily banned for")
            || !text.contains("Find out more: https://www.hypixel.net/appeal")
            || !text.contains("9d")) {
            return false;
        }
        return NebulaRuntime.valueWithDefaults(text, BAN_TIME_MARKERS, false, 2, null);
    }

    private static String extractNamedGroupValue(MatchResult match, String groupName) {
        MatchGroup group = RegexExtensionsJDK8Kt.get(match.getGroups(), groupName);
        return group != null ? group.getValue() : null;
    }

    @Subscribe
    public final void onReceived(BanEvent.Received received) {
        SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new AsyncTask(received, entry, null));
    }

    private List collectActiveMacroNames() {
        return Collections.emptyList();
    }

    public final void sendTelemetryPayload(String str, JsonObject jsonObj) {
        LocalStatisticsStore.INSTANCE.recordTelemetryPayload(str, jsonObj);
    }

    @SuppressWarnings("unchecked")
    public final void updateText(String str, String str2) {
        StringBuilder sb = new StringBuilder();
        sb.append(str).append(" - ");
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Vec3 pos = player.position();
            if (pos != null) {
                sb.append("player position: ").append(pos).append(", ");
            }
            Rotation rotation = Rotation.COMPANION.resolveRotationAlt(player);
            if (rotation != null) {
                sb.append("player rotation: ").append(rotation).append(", ");
            }
        }
        sb.append(str2);
        cache.put(System.currentTimeMillis(), sb.toString());
    }

    public final void dispatchWebhookAttachment(byte[] byteVals, String str, Map map) {
    }

    public static void setActive(boolean flag) {
        active = flag;
    }

    static {
        if (!isActive()) {
            setActive(true);
        }
        INSTANCE = new NebulaTelemetryClient();
        cache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build();
        PATTERN = new Regex(
            "You are temporarily banned for (?<duration>[\\ddhms ]+) from this server!\\n\\n"
                + "Reason: (?<reason>[\\w ]+\\.)\\n"
                + "Find out more: https:\\/\\/www.hypixel.net\\/appeal\\n\\n"
                + "Ban ID: #(?<banid>\\w{8})\\n"
                + "Sharing your Ban ID may affect the processing of your appeal!"
        );
    }

    public static final void updateDeferredResult(CompletableDeferred completableDeferred, NativeImage nativeImage) {
        completableDeferred.complete(nativeImage);
    }

    @Subscribe
    public final void onPre(MinecraftTickEvent.Pre pre) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return;
        }
        if (activeMacro.getParentModule().getRequiredRole().compareTo(Role.Premium) > 0) {
            return;
        }
        long fiveMinutes = DurationKt.toDuration(5, DurationUnit.MINUTES);
        if (KotlinStdlib.instantPlus(MacroLifecycleManager.INSTANCE.getSecondaryLastUpdateInstant(), fiveMinutes)
            .compareTo(Clock.System.INSTANCE.now()) < 0) {
            MacroLifecycleManager.INSTANCE.setSecondaryLastUpdateInstant(Clock.System.INSTANCE.now());
            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(
                new MacroPingPacket(
                    activeMacro.getMacroName(),
                    LootValueTracker.INSTANCE.getDistance(),
                    SkillXpTracker.INSTANCE.getDistance()
                )
            );
            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(RequestMacroTimeWarningPacket.INSTANCE);
        }
    }

    @Subscribe
    public final void onReceiveAlt(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new ChatHistoryPacket(str));
    }

    public final Object sendHeartbeatAsync(Continuation continuation) {
        return null;
    }

    private List collectRegisteredMacroNames() {
        return Collections.emptyList();
    }

    public static final class MetadataTask extends SuspendLambda implements Function2<Object, Object, Object> {
        private static final String FAILSAFE_UPLOAD_URL = "https://api.nebulaclient.net/bans/failsafe";

        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object extendedState;
        public Object deferredState;
        public int label;
        public final List items;
        public final byte[] codeArray;

        public MetadataTask(List items2, byte[] codeArray2, Continuation continuation) {
            super(2, continuation);
            this.items = items2;
            this.codeArray = codeArray2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    HttpClient httpClient = NebulaRuntime.getHTTP_CLIENT();
                    List formPartsList = buildFormParts(this.items, this.codeArray);
                    HttpRequestBuilder requestBuilder = buildMultipartRequest(formPartsList);
                    HttpStatement statement = new HttpStatement(requestBuilder, httpClient);
                    this.state = SpillingKt.nullOutSpilledVariable(httpClient);
                    this.secondaryState = SpillingKt.nullOutSpilledVariable(FAILSAFE_UPLOAD_URL);
                    this.altState = SpillingKt.nullOutSpilledVariable(formPartsList);
                    this.fallbackState = SpillingKt.nullOutSpilledVariable(httpClient);
                    this.extraState = SpillingKt.nullOutSpilledVariable(formPartsList);
                    this.auxState = SpillingKt.nullOutSpilledVariable(httpClient);
                    this.extendedState = SpillingKt.nullOutSpilledVariable(httpClient);
                    this.deferredState = SpillingKt.nullOutSpilledVariable(requestBuilder);
                    this.label = 1;
                    if (statement.execute(this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @SuppressWarnings("unchecked")
        private static List buildFormParts(List metadataItems, byte[] videoBytes) {
            FormBuilder formBuilder = new FormBuilder();
            Json json = Json.Default;
            json.getSerializersModule();
            KotlinReflectBridge.FormBuilder_append$default(
                formBuilder,
                "metadata",
                json.encodeToString(new ArrayListSerializer(StringSerializer.INSTANCE), metadataItems),
                null,
                4,
                null
            );

            byte[] logBytes = collectRecentLogsSafely();
            if (logBytes != null) {
                HeadersBuilder logHeaders = newHeadersBuilder();
                logHeaders.append("Content-Type", "text/plain; charset=utf-8");
                logHeaders.append("Content-Disposition", "filename=\"packets.log\"");
                formBuilder.append("logs", logBytes, logHeaders.build());
            }

            HeadersBuilder videoHeaders = newHeadersBuilder();
            videoHeaders.append("Content-Type", "video/mp4");
            videoHeaders.append("Content-Disposition", "filename=\"failsafe.mp4\"");
            formBuilder.append("video", videoBytes, videoHeaders.build());

            Collection collection = formBuilder.build();
            FormPart[] parts = (FormPart[]) collection.toArray(new FormPart[0]);
            return FormDslKt.formData(Arrays.copyOf(parts, parts.length));
        }

        private static byte[] collectRecentLogsSafely() {
            Object resultObj;
            try {
                resultObj = KotlinResultUtils.of(BugReportCollector.INSTANCE.collectRecentLogBytes());
            } catch (Throwable ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed to collect recent logs for telemetry", ex);
                resultObj = KotlinResultUtils.of(ResultKt.createFailure(ex));
            }
            return KotlinResultUtils.isFailure(resultObj) ? null : (byte[]) resultObj;
        }

        private static HeadersBuilder newHeadersBuilder() {
            return KotlinReflectBridge.newSynthetic(
                HeadersBuilder.class,
                "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                0,
                1,
                null
            );
        }

        private static HttpRequestBuilder buildMultipartRequest(List formPartsList) {
            HttpRequestBuilder req = new HttpRequestBuilder();
            req.setMethod(HttpMethod.Post);
            MultiPartFormDataContent content = KotlinReflectBridge.newSynthetic(
                MultiPartFormDataContent.class,
                "(Ljava/util/List;Ljava/lang/String;Lio/ktor/http/ContentType;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                formPartsList,
                null,
                null,
                6,
                null
            );
            req.setBody(content);
            if (content instanceof OutgoingContent) {
                req.setBodyType(null);
            } else {
                req.setBodyType(resolveTypeInfoSafely(MultiPartFormDataContent.class));
            }
            HttpRequestKt.url(req, FAILSAFE_UPLOAD_URL);
            UtilsKt.bearerAuth(req, NebulaClient.INSTANCE.getSessionStatus());
            HttpTimeoutKt.timeout(req, cfg -> resolveHttpTimeout((HttpTimeoutConfig) cfg));
            return req;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MetadataTask(this.items, this.codeArray, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MetadataTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit resolveHttpTimeout(HttpTimeoutConfig httpTimeoutConfig) {
            httpTimeoutConfig.setRequestTimeoutMillis(120000L);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class VineflowerDecompilationTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object extendedState;
        public Object deferredState;
        public Object pendingState;
        public Object cachedState;
        public Object latestState;
        public Object previousState;
        public int count;
        public int secondaryCount;
        public int altCount;
        public int fallbackCount;
        public Object receiver;
        public final String text;
        public final String secondaryText;
        public final ContentType contentType;
        public final byte[] codeArray;

        public VineflowerDecompilationTask(
            String text2,
            String secondaryText2,
            ContentType contentType2,
            byte[] codeArray2,
            Continuation continuation
        ) {
            super(2, continuation);
            this.text = text2;
            this.secondaryText = secondaryText2;
            this.contentType = contentType2;
            this.codeArray = codeArray2;
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int maxAttempts;
            int attempt;
            int resumeLabel = this.fallbackCount;

            switch (resumeLabel) {
                case 0:
                    ResultKt.throwOnFailure(param1);
                    maxAttempts = 5;
                    attempt = 0;
                    break;
                case 1:
                    attempt = this.secondaryCount;
                    maxAttempts = this.count;
                    break;
                case 2:
                    attempt = this.secondaryCount;
                    maxAttempts = this.count;
                    ResultKt.throwOnFailure(param1);
                    attempt++;
                    resumeLabel = 0;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            while (attempt < maxAttempts) {
                HttpStatusCode status = null;
                try {
                    HttpResponse response;
                    if (resumeLabel == 1) {
                        resumeLabel = 0;
                        ResultKt.throwOnFailure(param1);
                        response = (HttpResponse) param1;
                    } else {
                        HttpStatement statement = buildUploadStatement(
                            this.text, this.secondaryText, this.contentType, this.codeArray
                        );
                        saveAttemptState(scope, maxAttempts, attempt, 1);
                        Object res = statement.execute(this);
                        if (res == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        response = (HttpResponse) res;
                    }
                    status = response.getStatus();
                } catch (Throwable ex) {
                    NebulaClient.INSTANCE.getLOGGER().debug("Ban attachment upload attempt failed", ex);
                    status = null;
                }

                if (status != null && HttpStatusCodeKt.isSuccess(status)) {
                    return Unit.INSTANCE;
                }
                if (attempt < 4) {
                    clearSpilledSlots();
                    saveAttemptState(scope, maxAttempts, attempt, 2);
                    if (DelayKt.delay(1000L, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                attempt++;
            }
            return Unit.INSTANCE;
        }

        private void saveAttemptState(CoroutineScope scope, int maxAttempts, int attempt, int nextLabel) {
            this.receiver = scope;
            this.state = this.text;
            this.secondaryState = this.secondaryText;
            this.altState = this.contentType;
            this.fallbackState = this.codeArray;
            this.count = maxAttempts;
            this.secondaryCount = attempt;
            this.altCount = attempt;
            this.fallbackCount = nextLabel;
        }

        private void clearSpilledSlots() {
            this.extraState = null;
            this.auxState = null;
            this.extendedState = null;
            this.deferredState = null;
            this.pendingState = null;
            this.cachedState = null;
            this.latestState = null;
            this.previousState = null;
        }

        private static HttpStatement buildUploadStatement(
            String banId,
            String attachmentName,
            ContentType contentType,
            byte[] payload
        ) {
            HttpClient client = NebulaRuntime.getHTTP_CLIENT();
            String url = "https://api.nebulaclient.net/bans/" + banId + "/" + attachmentName;
            HttpRequestBuilder req = new HttpRequestBuilder();
            req.setMethod(HttpMethod.Post);
            HttpRequestKt.url(req, url);
            UtilsKt.bearerAuth(req, NebulaClient.INSTANCE.getSessionStatus());
            HttpMessagePropertiesKt.contentType(req, contentType);
            req.setBody(payload == null ? NullBody.INSTANCE : payload);
            req.setBodyType(resolveTypeInfoSafely(byte[].class));
            HttpTimeoutKt.timeout(req, cfg -> resolveHttpTimeout((HttpTimeoutConfig) cfg));
            req.setMethod(HttpMethod.Post);
            return new HttpStatement(req, client);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            VineflowerDecompilationTask task = new VineflowerDecompilationTask(
                this.text, this.secondaryText, this.contentType, this.codeArray, continuation
            );
            task.receiver = obj;
            return task;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((VineflowerDecompilationTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit resolveHttpTimeout(HttpTimeoutConfig httpTimeoutConfig) {
            httpTimeoutConfig.setRequestTimeoutMillis(120000L);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public int label;
        public Object receiver;
        public final BanEvent.Received entry;
        public final SkyBlockProfileTracker.Stage secondaryEntry;

        public AsyncTask(
            BanEvent.Received entry2,
            SkyBlockProfileTracker.Stage secondaryEntry2,
            Continuation continuation
        ) {
            super(2, continuation);
            this.entry = entry2;
            this.secondaryEntry = secondaryEntry2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.state = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.label = 1;
                        Object res = NebulaTelemetryClient.executeAsync(
                            NebulaTelemetryClient.INSTANCE,
                            this.entry.getRawReason(),
                            this.entry.getReason(),
                            this.entry.getDuration(),
                            this.entry.getBanId(),
                            this.secondaryEntry,
                            this
                        );
                        if (res == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                KotlinResultUtils.of(Unit.INSTANCE);
            } catch (Throwable ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed to submit ban telemetry report", ex);
                KotlinResultUtils.of(ResultKt.createFailure(ex));
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            AsyncTask asyncTask = new AsyncTask(this.entry, this.secondaryEntry, continuation);
            asyncTask.receiver = obj;
            return asyncTask;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object result;
        public final NebulaTelemetryClient this$0;
        public int count;

        public AsyncContinuation(NebulaTelemetryClient this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.sendHeartbeatAsync(this);
        }
    }

    public static final class SecondaryAsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object result;
        public final NebulaTelemetryClient this$0;
        public int count;

        public SecondaryAsyncContinuation(NebulaTelemetryClient this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return NebulaTelemetryClient.executeAsync(this.this$0, null, null, null, null, null, this);
        }
    }

    private static <T> TypeInfo resolveTypeInfoSafely(Class<T> clazz) {
        KClass kClass = Reflection.getOrCreateKotlinClass(clazz);
        KType kType;
        try {
            kType = Reflection.typeOf(clazz);
        } catch (Throwable ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to resolve Kotlin KType for {}", clazz.getName(), ex);
            kType = null;
        }
        return new TypeInfo(kClass, false, kType);
    }
}
