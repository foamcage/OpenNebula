package zip.nebula.client.network.telemetry;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.NativeImage;
import dev.obliqa.ObliqaBootstrapGuard;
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
import io.ktor.http.Headers;
import io.ktor.http.Headers.Companion;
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
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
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
import zip.nebula.client.event.ModerationEvents.BanEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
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
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NebulaTelemetryClient {

    public static final NebulaTelemetryClient INSTANCE;

    public static final com.github.benmanes.caffeine.cache.Cache cache;

    public static final Regex PATTERN;

    public static boolean active;

    private static final void renderDeferredResult(CompletableDeferred completableDeferred) {
        Screenshot.takeScreenshot(MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget(), 1, ((java.util.function.Consumer) nativeImage -> NebulaTelemetryClient.updateDeferredResult(completableDeferred, (com.mojang.blaze3d.platform.NativeImage) nativeImage)));
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code IlIllIIlIllIIlIlllllllIllllllIIlIlIllIllllIllIIlIIIIIlIIIllIIIlI}
    */
    public final native MacroBase resolveMacroByName(String str);

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code IIlIIlIlllIIlllIllIlIlllIIlIIllIIIlIlIIllIIIlIIlIIIIIllIIllllllI}
    */
    public final native Map collectMacroStatusMap();


    public static boolean isActive() {
        return active;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code IlllIIllIlIlIllIlIIlIIIIlllIIIIIlIIIlIllllIlIlIIIIllIIlIlIIlIlIl}
    */
    private final native Object submitBanReportAsync(String str, String str2, String str3, String str4, SkyBlockProfileTracker.Stage stage, Continuation continuation);

    public final com.github.benmanes.caffeine.cache.Cache getCache() {
        return cache;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code IlIIIllllIIIIIIlIllIllllllllIlllIIlllIIIlIIIIIIIIllIIlllIlIlllll}
    */
    private final native void uploadTelemetryAttachment(String str, String str2, ContentType contentType, byte[] byteVals);

    public static final Object executeAsync(NebulaTelemetryClient nebulaTelemetryClient, String str, String str2, String str3, String str4, SkyBlockProfileTracker.Stage stage, Continuation continuation) {
        return nebulaTelemetryClient.submitBanReportAsync(str, str2, str3, str4, stage, continuation);
    }

    @Subscribe
    private void onReceive(PacketEvent.Receive receive) {
        if (receive.getPacket() instanceof ClientboundDisconnectPacket) {
            String str = NebulaRuntime.parseTextSecondary(((ClientboundDisconnectPacket) receive.getPacket()).reason().getString());
            if (str.contains("You are temporarily banned for") && str.contains("Find out more: https://www.hypixel.net/appeal") && str.contains("9d")) {
                CharSequence text2 = str;
                String[] strs = new String[] { "23h 59m 59s", "23h 59m 58s", "23h 59m 57s", "23h 59m 56s" };
                if (NebulaRuntime.valueWithDefaults(text2, strs, false, 2, null)) {
                    MatchResult match = KotlinStringUtils.regexFind(PATTERN, NebulaRuntime.parseTextSecondary(str));
                    if (match == null) {
                        return;
                    }
                    MatchResult match2 = match;
                    MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match2.getGroups(), "reason");
                    if (matchGroup == null) {
                        return;
                    }
                    String value = matchGroup.getValue();
                    if (value == null) {
                        return;
                    }
                    String text3 = value;
                    MatchGroup matchGroup2 = RegexExtensionsJDK8Kt.get(match2.getGroups(), "duration");
                    if (matchGroup2 == null) {
                        return;
                    }
                    String value2 = matchGroup2.getValue();
                    if (value2 == null) {
                        return;
                    }
                    String text4 = value2;
                    MatchGroup matchGroup3 = RegexExtensionsJDK8Kt.get(match2.getGroups(), "banid");
                    if (matchGroup3 == null) {
                        return;
                    }
                    String value3 = matchGroup3.getValue();
                    if (value3 == null) {
                        return;
                    }
                    String text5 = value3;
                    new BanEvent.Received(str, text3, text4, text5).postEvent();
                }
            }
        }
    }

    @Subscribe
    private void onReceived(BanEvent.Received received) {
        SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new NebulaTelemetryClient.AsyncTask(received, entry, null));
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code lIlIlIIIIIlllIIlIllIIIIlIIIIllllIllllllIIIIIlIlllIlIIIIlIIlIIIIl}
    */
    private final native List collectActiveMacroNames();

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code lIIlllIllIIIlllllIlIIIIIlIIllllllllIIIllIlIIlIIllIIIllIIIlIlllIl}
    */
    public final native void sendTelemetryPayload(String str, JsonObject jsonObj);

    public final void updateText(String str, String str2) {
        StringBuilder sb = new StringBuilder();
        sb.append(str + " - ");
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
                Vec3 vec2 = vec;
                sb.append("player position: " + vec2 + ", ");
            }
        }
        player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Rotation rotation = Rotation.COMPANION.resolveRotationAlt(player);
            if (rotation != null) {
                Rotation rotation2 = rotation;
                sb.append("player rotation: " + rotation2 + ", ");
            }
        }
        sb.append(str2);
        String text2 = sb.toString();
        cache.put(System.currentTimeMillis(), text2);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code IlllllIlIIIIlIlllIIIIIIIIIIIIlIIIlIlIlllIlllllllIIlIllIlllIllIll}
    */
    public final native void dispatchWebhookAttachment(byte[] byteVals, String str, Map map);

    public static void setActive(boolean flag) {
        active = flag;
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        if (!isActive()) {
            setActive(true);
        }
        INSTANCE = new NebulaTelemetryClient();
        cache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build();
        PATTERN = new Regex("You are temporarily banned for (?<duration>[\\ddhms ]+) from this server!\\n\\nReason: (?<reason>[\\w ]+\\.)\\nFind out more: https:\\/\\/www.hypixel.net\\/appeal\\n\\nBan ID: #(?<banid>\\w{8})\\nSharing your Ban ID may affect the processing of your appeal!");
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfd24d0}
     * JNI Export: {@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa}
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     */
    private static native void $obliqa();

    public static final void updateDeferredResult(CompletableDeferred completableDeferred, NativeImage nativeImage) {
        completableDeferred.complete(nativeImage);
    }

    @Subscribe
    private void onPre(MinecraftTickEvent.Pre pre) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            if (macroBase.getParentModule().getRequiredRole().compareTo(Role.Premium) <= 0) {
                if (KotlinStdlib.instantPlus(MacroLifecycleManager.INSTANCE.getSecondaryLastUpdateInstant(), DurationKt.toDuration(5, DurationUnit.MINUTES)).compareTo(kotlin.time.Clock.System.INSTANCE.now()) < 0) {
                    MacroLifecycleManager.INSTANCE.setSecondaryLastUpdateInstant(kotlin.time.Clock.System.INSTANCE.now());
                    BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new MacroPingPacket(macroBase.getMacroName(), LootValueTracker.INSTANCE.getDistance(), SkillXpTracker.INSTANCE.getDistance()));
                    BackendConnectionManager.INSTANCE.dispatchIncomingPacket(RequestMacroTimeWarningPacket.INSTANCE);
                }
            }
        }
    }

    @Subscribe
    private void onReceiveAlt(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new ChatHistoryPacket(str));
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code IIlIlIlIIlIIlIIIIllIIllIllIlIIIlIlIllIIlIIIIlIlllIIIlIlIIllIlIIl}
    */
    public final native Object sendHeartbeatAsync(Continuation continuation);

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd24d0} ({@code Java_zip_nebula_client_lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIlllIlIllllllIlIIIlIIllIIllIIllllllIIIIIlIlIllIIlIllIlIlIII}
     * @jniSymbol {@code lIIIlIlllllIllllIlIIlllllllIllIIIIlIllIlIIlIlIIIlllIIlIlIlIIlIlI}
    */
    private final native List collectRegisteredMacroNames();

    public static final class MetadataTask extends SuspendLambda implements Function2<Object, Object, Object> {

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
            Object item = null;
            Object item2 = null;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    HttpClient http_client = NebulaRuntime.getHTTP_CLIENT();
                    String str = "https://api.nebulaclient.net/bans/failsafe";
                    List items2 = this.items;
                    byte[] codeArray2 = this.codeArray;
                    boolean flag = false;
                    FormBuilder formBuilder = new FormBuilder();
                    boolean matched = false;
                    Json Default = Json.Default;
                    boolean matched2 = false;
                    Default.getSerializersModule();
                    KotlinReflectBridge.FormBuilder_append$default(formBuilder, "metadata", Default.encodeToString(new ArrayListSerializer(StringSerializer.INSTANCE), items2), null, 4, null);
                    try {
                        item = KotlinResultUtils.of(BugReportCollector.INSTANCE.collectRecentLogBytes());
                    } catch (Throwable throwable) {
                        item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    byte[] byteVals = (byte[]) (KotlinResultUtils.isFailure(item) ? null : item);
                    if (byteVals != null) {
                        byte[] byteVals2 = byteVals;
                        HeadersBuilder headersBuilder = KotlinReflectBridge.newSynthetic(HeadersBuilder.class, "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 1, null);
                        String text2 = "logs";
                        headersBuilder.append("Content-Type", "text/plain; charset=utf-8");
                        headersBuilder.append("Content-Disposition", "filename=\"packets.log\"");
                        formBuilder.append(text2, byteVals2, headersBuilder.build());
                    }
                    Companion Companion = Headers.Companion;
                    boolean matched3 = false;
                    HeadersBuilder headersBuilder2 = KotlinReflectBridge.newSynthetic(HeadersBuilder.class, "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 1, null);
                    String text3 = "video";
                    boolean matched4 = false;
                    headersBuilder2.append("Content-Type", "video/mp4");
                    headersBuilder2.append("Content-Disposition", "filename=\"failsafe.mp4\"");
                    Unit unit = Unit.INSTANCE;
                    formBuilder.append(text3, codeArray2, headersBuilder2.build());
                    Collection collection = formBuilder.build();
                    boolean matched5 = false;
                    FormPart[] formParts = (FormPart[]) collection.toArray(new FormPart[0]);
                    items2 = FormDslKt.formData((FormPart[]) Arrays.copyOf((Object[]) formParts, formParts.length));
                    boolean matched6 = false;
                    boolean matched7 = false;
                    boolean matched8 = false;
                    HttpRequestBuilder httpRequestBuilder = new HttpRequestBuilder();
                    matched4 = false;
                    httpRequestBuilder.setMethod(HttpMethod.Post);
                    MultiPartFormDataContent multiPartFormDataContent = KotlinReflectBridge.newSynthetic(MultiPartFormDataContent.class, "(Ljava/util/List;Ljava/lang/String;Lio/ktor/http/ContentType;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", items2, null, null, 6, null);
                    boolean matched9 = false;
                    if (multiPartFormDataContent instanceof OutgoingContent) {
                        httpRequestBuilder.setBody(multiPartFormDataContent);
                        httpRequestBuilder.setBodyType(null);
                    } else {
                        httpRequestBuilder.setBody(multiPartFormDataContent);
                        KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(MultiPartFormDataContent.class);
                        KClass kClass = orCreateKotlinClass;
                        try {
                            item2 = Reflection.typeOf(MultiPartFormDataContent.class);
                        } catch (Throwable throwable2) {
                            item2 = null;
                        }
                        httpRequestBuilder.setBodyType(new TypeInfo(kClass, false, (kotlin.reflect.KType) item2));
                    }
                    boolean matched10 = false;
                    HttpRequestKt.url(httpRequestBuilder, str);
                    boolean matched11 = false;
                    UtilsKt.bearerAuth(httpRequestBuilder, NebulaClient.INSTANCE.getSessionStatus());
                    HttpTimeoutKt.timeout(httpRequestBuilder, ((kotlin.jvm.functions.Function1) httpTimeoutConfig -> NebulaTelemetryClient.MetadataTask.resolveHttpTimeout((io.ktor.client.plugins.HttpTimeoutConfig) httpTimeoutConfig)));
                    boolean matched12 = false;
                    HttpStatement httpStatement = new HttpStatement(httpRequestBuilder, http_client);
                    Continuation continuation = this;
                    this.state = SpillingKt.nullOutSpilledVariable(http_client);
                    this.secondaryState = SpillingKt.nullOutSpilledVariable(str);
                    this.altState = SpillingKt.nullOutSpilledVariable(items2);
                    this.fallbackState = SpillingKt.nullOutSpilledVariable(http_client);
                    this.extraState = SpillingKt.nullOutSpilledVariable(items2);
                    this.auxState = SpillingKt.nullOutSpilledVariable(http_client);
                    this.extendedState = SpillingKt.nullOutSpilledVariable(http_client);
                    this.deferredState = SpillingKt.nullOutSpilledVariable(httpRequestBuilder);
                    this.label = 1;
                    if (httpStatement.execute(continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    boolean matched13 = false;
                    boolean matched14 = false;
                    boolean matched15 = false;
                    boolean matched16 = false;
                    HttpRequestBuilder deferredState2 = (HttpRequestBuilder) this.deferredState;
                    HttpClient extendedState2 = (HttpClient) this.extendedState;
                    HttpClient auxState2 = (HttpClient) this.auxState;
                    List extraState2 = (List) this.extraState;
                    HttpClient fallbackState2 = (HttpClient) this.fallbackState;
                    List altState2 = (List) this.altState;
                    String secondaryState2 = (String) this.secondaryState;
                    HttpClient state2 = (HttpClient) this.state;
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new NebulaTelemetryClient.MetadataTask(this.items, this.codeArray, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((NebulaTelemetryClient.MetadataTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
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

        public VineflowerDecompilationTask(String text2, String secondaryText2, ContentType contentType2, byte[] codeArray2, Continuation continuation) {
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
                        HttpClient client = NebulaRuntime.getHTTP_CLIENT();
                        String url = "https://api.nebulaclient.net/bans/" + this.text + "/" + this.secondaryText;
                        HttpRequestBuilder req = new HttpRequestBuilder();
                        req.setMethod(HttpMethod.Post);
                        HttpRequestKt.url(req, url);
                        UtilsKt.bearerAuth(req, NebulaClient.INSTANCE.getSessionStatus());
                        HttpMessagePropertiesKt.contentType(req, this.contentType);
                        if (this.codeArray == null) {
                            req.setBody(NullBody.INSTANCE);
                            KType kType;
                            try {
                                kType = Reflection.typeOf(byte[].class);
                            } catch (Throwable ignored) {
                                kType = null;
                            }
                            req.setBodyType(new TypeInfo(Reflection.getOrCreateKotlinClass(byte[].class), false, kType));
                        } else {
                            req.setBody(this.codeArray);
                            KType kType;
                            try {
                                kType = Reflection.typeOf(byte[].class);
                            } catch (Throwable ignored) {
                                kType = null;
                            }
                            req.setBodyType(new TypeInfo(Reflection.getOrCreateKotlinClass(byte[].class), false, kType));
                        }
                        HttpTimeoutKt.timeout(req, cfg -> NebulaTelemetryClient.VineflowerDecompilationTask.resolveHttpTimeout((HttpTimeoutConfig) cfg));
                        req.setMethod(HttpMethod.Post);

                        this.receiver = scope;
                        this.state = this.text;
                        this.secondaryState = this.secondaryText;
                        this.altState = this.contentType;
                        this.fallbackState = this.codeArray;
                        this.count = maxAttempts;
                        this.secondaryCount = attempt;
                        this.altCount = attempt;
                        this.fallbackCount = 1;
                        Object res = new HttpStatement(req, client).execute(this);
                        if (res == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        response = (HttpResponse) res;
                    }
                    status = response.getStatus();
                } catch (Throwable ignored) {
                    status = null;
                }

                if (status != null && HttpStatusCodeKt.isSuccess(status)) {
                    return Unit.INSTANCE;
                }

                if (attempt < 4) {
                    this.receiver = scope;
                    this.state = this.text;
                    this.secondaryState = this.secondaryText;
                    this.altState = this.contentType;
                    this.fallbackState = this.codeArray;
                    this.extraState = null;
                    this.auxState = null;
                    this.extendedState = null;
                    this.deferredState = null;
                    this.pendingState = null;
                    this.cachedState = null;
                    this.latestState = null;
                    this.previousState = null;
                    this.count = maxAttempts;
                    this.secondaryCount = attempt;
                    this.altCount = attempt;
                    this.fallbackCount = 2;
                    if (DelayKt.delay(1000L, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                attempt++;
            }

            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            NebulaTelemetryClient.VineflowerDecompilationTask vineflowerDecompilationTask = new NebulaTelemetryClient.VineflowerDecompilationTask(this.text, this.secondaryText, this.contentType, this.codeArray, continuation);
            vineflowerDecompilationTask.receiver = obj;
            return vineflowerDecompilationTask;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((NebulaTelemetryClient.VineflowerDecompilationTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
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

        public AsyncTask(BanEvent.Received entry2, SkyBlockProfileTracker.Stage secondaryEntry2, Continuation continuation) {
            super(2, continuation);
            this.entry = entry2;
            this.secondaryEntry = secondaryEntry2;
        }

        // $VF: Handled exception range with multiple entry points by splitting it
        // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
        @Override
        public final Object invokeSuspend(Object obj) {
            Throwable ex;
            label36: {
                CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        CoroutineScope scope = receiver2;
                        BanEvent.Received entry2 = this.entry;
                        SkyBlockProfileTracker.Stage secondaryEntry2 = this.secondaryEntry;
                        try {
                            String rawReason = entry2.getRawReason();
                            String reason = entry2.getReason();
                            String duration = entry2.getDuration();
                            String banId = entry2.getBanId();
                            this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.state = SpillingKt.nullOutSpilledVariable(scope);
                            this.label = 1;
                            ex = (Throwable) NebulaTelemetryClient.executeAsync(NebulaTelemetryClient.INSTANCE, rawReason, reason, duration, banId, secondaryEntry2, this);
                        } catch (Throwable throwable) {
                            ex = throwable;
                            break label36;
                        }
                        if (ex == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        boolean flag = false;
                        CoroutineScope state2 = (CoroutineScope) this.state;
                        try {
                            ResultKt.throwOnFailure(obj);
                            break;
                        } catch (Throwable throwable2) {
                            ex = throwable2;
                            break label36;
                        }
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                try {
                    Object item = KotlinResultUtils.of(Unit.INSTANCE);
                    return Unit.INSTANCE;
                } catch (Throwable throwable3) {
                    ex = throwable3;
                }
            }
            Throwable ex2 = ex;
            Object item2 = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            NebulaTelemetryClient.AsyncTask asyncTask = new NebulaTelemetryClient.AsyncTask(this.entry, this.secondaryEntry, continuation);
            asyncTask.receiver = obj;
            return asyncTask;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((NebulaTelemetryClient.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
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
}
