package zip.nebula.client.feature.debug;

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
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KType;
import kotlin.reflect.KTypeProjection;
import kotlin.text.StringsKt;
import kotlin.time.Clock;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;


public final class BugReportUploadCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

    private static final int MAX_REPLAY_UPLOAD_BYTES = 50 * 1024 * 1024;
    private static final int RECENT_MACRO_WINDOW_MINUTES = 5;
    private static final long UPLOAD_TIMEOUT_MS = 120_000L;
    private static final String BUG_REPORTS_ENDPOINT = "https://api.nebulaclient.net/bug-reports";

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

    public BugReportUploadCoroutine(Continuation continuation) {
        super(2, continuation);
    }

    @Override
    public Object invokeSuspend(Object param1) {
        CoroutineScope scope = (CoroutineScope) this.receiver;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Object outcome;
        try {
            outcome = this.runUploadStateMachine(scope, param1, coroutineSuspended);
            if (outcome == coroutineSuspended) {
                return coroutineSuspended;
            }
        } catch (Throwable throwable) {
            outcome = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }

        finishUpload(outcome);
        return Unit.INSTANCE;
    }

    private Object runUploadStateMachine(CoroutineScope scope, Object param1, Object coroutineSuspended) {
        byte[] clipBytes = null;
        HttpClient httpClient = null;
        String uploadUrl = null;
        FormBuilder formBuilder = null;

        switch (this.label) {
            case 0:
                ResultKt.throwOnFailure(param1);
                clipBytes = loadValidatedReplayClip();
                httpClient = NebulaRuntime.getHTTP_CLIENT();
                uploadUrl = BUG_REPORTS_ENDPOINT;
                formBuilder = createFormWithRecentMacro();
                this.spillBeforeZipBuild(scope, clipBytes, httpClient, uploadUrl, formBuilder);
                Object zipObj = BugReportCollector.INSTANCE.buildBugReportZip(this);
                if (zipObj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                param1 = zipObj;
                // fall through
            case 1:
                if (this.label == 1) {
                    formBuilder = (FormBuilder) this.spilledResponse;
                    uploadUrl = (String) this.spilledMultipart;
                    httpClient = (HttpClient) this.spilledHttpClient;
                    clipBytes = (byte[]) this.spilledArchive;
                    scope = (CoroutineScope) this.spilledScope;
                    ResultKt.throwOnFailure(param1);
                }
                HttpStatement statement = this.prepareUploadStatement(
                        scope, httpClient, uploadUrl, formBuilder, clipBytes, (byte[]) param1);
                Object execObj = statement.execute(this);
                if (execObj == coroutineSuspended) {
                    return coroutineSuspended;
                }
                param1 = execObj;
                // fall through
            case 2:
                if (this.label == 2) {
                    scope = (CoroutineScope) this.spilledScope;
                    ResultKt.throwOnFailure(param1);
                }
                return this.handleHttpResponse(scope, (HttpResponse) param1, coroutineSuspended);
            case 3:
                ResultKt.throwOnFailure(param1);
                return completeSuccessResponse(param1);
            case 4:
                return this.completeErrorResponse(param1);
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
    }

    private void spillBeforeZipBuild(
            CoroutineScope scope,
            byte[] clipBytes,
            HttpClient httpClient,
            String uploadUrl,
            FormBuilder formBuilder) {
        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
        this.spilledScope = scope;
        this.spilledArchive = clipBytes;
        this.spilledHttpClient = httpClient;
        this.spilledMultipart = uploadUrl;
        this.spilledResponse = formBuilder;
        this.label = 1;
    }

    private HttpStatement prepareUploadStatement(
            CoroutineScope scope,
            HttpClient httpClient,
            String uploadUrl,
            FormBuilder formBuilder,
            byte[] clipBytes,
            byte[] logsZip) {
        appendBinaryPart(formBuilder, "logs", logsZip, "application/zip", "logs-and-configs.zip");
        appendBinaryPart(formBuilder, "clip", clipBytes, "video/mp4", "clip.mp4");

        FormPart[] parts = (FormPart[]) ((Collection) formBuilder.build()).toArray(new FormPart[0]);
        List multipartData = FormDslKt.formData((FormPart[]) Arrays.copyOf(parts, parts.length));
        HttpRequestBuilder requestBuilder = buildMultipartRequest(uploadUrl, multipartData);

        this.clearSpilledSlots();
        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
        this.spilledScope = scope;
        this.spilledArchive = SpillingKt.nullOutSpilledVariable(clipBytes);
        this.spilledHttpClient = SpillingKt.nullOutSpilledVariable(httpClient);
        this.spilledMultipart = SpillingKt.nullOutSpilledVariable(uploadUrl);
        this.spilledResponse = SpillingKt.nullOutSpilledVariable(multipartData);
        this.spilledTemp = SpillingKt.nullOutSpilledVariable(requestBuilder);
        this.label = 2;
        return new HttpStatement(requestBuilder, httpClient);
    }

    private Object handleHttpResponse(CoroutineScope scope, HttpResponse response, Object coroutineSuspended) {
        if (HttpStatusCodeKt.isSuccess(response.getStatus())) {
            this.clearSpilledSlots();
            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
            this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
            this.spilledArchive = SpillingKt.nullOutSpilledVariable(response);
            this.label = 3;
            Object bodyObj = response.getCall().bodyNullable(createStringMapTypeInfo(), this);
            if (bodyObj == coroutineSuspended) {
                return coroutineSuspended;
            }
            return completeSuccessResponse(bodyObj);
        }

        if (Objects.equals(response.getStatus(), HttpStatusCode.Companion.getTooManyRequests())) {
            return KotlinResultUtils.of("Bug report limit reached (3 per 10 minutes, 5 per hour).");
        }

        int statusCode = response.getStatus().getValue();
        String errorMessage = null;
        try {
            this.clearSpilledSlots();
            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
            this.spilledScope = SpillingKt.nullOutSpilledVariable(scope);
            this.spilledArchive = response;
            this.stateFlags = statusCode;
            this.label = 4;
            Object errBody = response.getCall().bodyNullable(createStringMapTypeInfo(), this);
            if (errBody == coroutineSuspended) {
                return coroutineSuspended;
            }
            errorMessage = extractErrorField(errBody);
        } catch (CancellationException cancellation) {
            throw cancellation;
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to parse bug report error payload", ex);
        }
        throw createUploadFailedException(statusCode, errorMessage, response);
    }

    private Object completeErrorResponse(Object param1) {
        int statusCode = this.stateFlags;
        HttpResponse response = (HttpResponse) this.spilledArchive;
        String errorMessage = null;
        try {
            ResultKt.throwOnFailure(param1);
            errorMessage = extractErrorField(param1);
        } catch (CancellationException cancellation) {
            throw cancellation;
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to read resumed bug report error payload", ex);
        }
        throw createUploadFailedException(statusCode, errorMessage, response);
    }

    private void clearSpilledSlots() {
        this.spilledBody = null;
        this.spilledHeaders = null;
        this.spilledUrl = null;
        this.spilledReportId = null;
        this.spilledFailure = null;
        this.spilledTemp = null;
    }

    private static byte[] loadValidatedReplayClip() {
        byte[] clipBytes = RecordingFeature.INSTANCE.encodeReplayBuffer();
        if (clipBytes == null) {
            throw new IllegalStateException("Unable to save the replay.");
        }
        if (clipBytes.length > MAX_REPLAY_UPLOAD_BYTES) {
            throw new IllegalArgumentException("The replay is too large to upload.");
        }
        return clipBytes;
    }

    private static FormBuilder createFormWithRecentMacro() {
        FormBuilder formBuilder = new FormBuilder();
        MacroBase recentMacro = resolveRecentMacro();
        if (recentMacro != null) {
            KotlinReflectBridge.FormBuilder_append$default(
                    formBuilder, "lastMacro", recentMacro.getMacroName(), null, 4, null);
        }
        return formBuilder;
    }

    private static MacroBase resolveRecentMacro() {
        MacroBase active = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (active != null) {
            return active;
        }
        MacroBase previous = MacroLifecycleManager.INSTANCE.getPrimaryActiveMacro();
        if (previous == null) {
            return null;
        }
        long elapsed = KotlinStdlib.instantMinus(
                Clock.System.INSTANCE.now(),
                MacroLifecycleManager.INSTANCE.getPrimaryLastUpdateInstant());
        long window = DurationKt.toDuration(RECENT_MACRO_WINDOW_MINUTES, DurationUnit.MINUTES);
        return KotlinStdlib.durationCompare(elapsed, window) <= 0 ? previous : null;
    }

    private static void appendBinaryPart(
            FormBuilder formBuilder,
            String key,
            byte[] payload,
            String contentType,
            String fileName) {
        HeadersBuilder headers = new HeadersBuilder();
        headers.append("Content-Type", contentType);
        headers.append("Content-Disposition", "filename=\"" + fileName + "\"");
        formBuilder.append(key, payload, headers.build());
    }

    private static HttpRequestBuilder buildMultipartRequest(String uploadUrl, List multipartData) {
        HttpRequestBuilder builder = new HttpRequestBuilder();
        builder.setMethod(HttpMethod.Post);
        String boundary = UUID.randomUUID().toString();
        MultiPartFormDataContent body = new MultiPartFormDataContent(
                multipartData,
                boundary,
                ContentType.MultiPart.INSTANCE.getFormData().withParameter("boundary", boundary));
        builder.setBody(body);
        if (body instanceof OutgoingContent) {
            builder.setBodyType(null);
        } else {
            KType kType = resolveKotlinTypeSafely(() -> Reflection.typeOf(MultiPartFormDataContent.class));
            builder.setBodyType(new TypeInfo(
                    Reflection.getOrCreateKotlinClass(MultiPartFormDataContent.class), false, kType));
        }
        HttpRequestKt.url(builder, uploadUrl);
        UtilsKt.bearerAuth(builder, NebulaClient.INSTANCE.getSessionStatus());
        HttpTimeoutKt.timeout(
                builder,
                (Function1) config -> configureUploadTimeout((HttpTimeoutConfig) config));
        return builder;
    }

    private static TypeInfo createStringMapTypeInfo() {
        KType mapType = resolveKotlinTypeSafely(() -> Reflection.typeOf(
                Map.class,
                KTypeProjection.invariant(Reflection.typeOf(String.class)),
                KTypeProjection.invariant(Reflection.typeOf(String.class))));
        return new TypeInfo(Reflection.getOrCreateKotlinClass(Map.class), false, mapType);
    }

    private static KType resolveKotlinTypeSafely(java.util.function.Supplier<KType> supplier) {
        try {
            return supplier.get();
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Unable to resolve KType metadata", ex);
            return null;
        }
    }

    private static Object completeSuccessResponse(Object bodyObj) {
        if (bodyObj == null) {
            throw new NullPointerException(
                    "null cannot be cast to non-null type kotlin.collections.Map<kotlin.String, kotlin.String>");
        }
        String reportId = (String) ((Map) bodyObj).get("id");
        if (reportId == null) {
            throw new IllegalStateException("Server did not return a bug report ID.");
        }
        NebulaRuntime.processCompletionCallbackSecondary(() -> copyUrlToClipboard(reportId));
        return KotlinResultUtils.of(
                "Bug report uploaded successfully. If you want to add a message to it, create a bug report on Discord and include this ID (copied to clipboard): "
                        + reportId);
    }

    private static String extractErrorField(Object bodyObj) {
        if (bodyObj == null) {
            throw new NullPointerException(
                    "null cannot be cast to non-null type kotlin.collections.Map<kotlin.String, kotlin.String>");
        }
        return (String) ((Map) bodyObj).get("error");
    }

    private static IllegalStateException createUploadFailedException(
            int statusCode,
            String errorMessage,
            HttpResponse response) {
        String detail = (errorMessage != null && !StringsKt.isBlank(errorMessage))
                ? errorMessage
                : response.getStatus().getDescription();
        return new IllegalStateException("Upload failed (" + statusCode + "): " + detail);
    }

    private static void finishUpload(Object outcome) {
        if (KotlinResultUtils.isSuccess(outcome)) {
            String successMessage = (String) outcome;
            NebulaRuntime.processCompletionCallbackSecondary(() -> notifyUploadSuccess(successMessage));
        }
        Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
        if (failure != null) {
            NebulaRuntime.processCompletionCallbackSecondary(() -> notifyUploadError(failure));
        }
        BugReportCollector.getUploading().set(false);
    }

    @Override
    public Continuation create(Object obj, Continuation continuation) {
        BugReportUploadCoroutine coroutine = new BugReportUploadCoroutine(continuation);
        coroutine.receiver = obj;
        return coroutine;
    }

    public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
        return ((BugReportUploadCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    public static Unit configureUploadTimeout(HttpTimeoutConfig httpTimeoutConfig) {
        httpTimeoutConfig.setRequestTimeoutMillis(UPLOAD_TIMEOUT_MS);
        return Unit.INSTANCE;
    }

    public static void copyUrlToClipboard(String str) {
        MinecraftAccessor.getInstance().keyboardHandler.setClipboard(str);
    }

    public static void notifyUploadSuccess(String str) {
        NebulaChatLogger.processTextInternal(str);
    }

    public static void notifyUploadError(Throwable ex) {
        String message = ex.getMessage();
        NebulaChatLogger.processTextPrimary(message != null ? message : "Failed to upload bug report.");
    }

    @Override
    public Object invoke(Object obj, Object obj2) {
        return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
    }
}
