package zip.nebula.client.core;

import com.mojang.blaze3d.platform.NativeImage;
import io.ktor.client.HttpClient;
import io.ktor.client.HttpClientConfig;
import io.ktor.client.HttpClientKt;
import io.ktor.client.engine.okhttp.OkHttp;
import io.ktor.client.engine.okhttp.OkHttpConfig;
import io.ktor.client.plugins.HttpTimeoutConfig;
import io.ktor.client.plugins.HttpTimeoutKt;
import io.ktor.client.plugins.UserAgentConfig;
import io.ktor.client.plugins.UserAgentKt;
import io.ktor.client.plugins.cache.HttpCache;
import io.ktor.client.plugins.compression.ContentEncodingConfig;
import io.ktor.client.plugins.compression.ContentEncodingKt;
import io.ktor.client.plugins.contentnegotiation.ContentNegotiationConfig;
import io.ktor.client.plugins.contentnegotiation.ContentNegotiationKt;
import io.ktor.client.plugins.websocket.WebSockets;
import java.awt.Color;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.text.NumberFormat;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.math.MathKt;
import kotlin.text.CharsKt;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineName;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import kotlinx.serialization.cbor.Cbor;
import kotlinx.serialization.cbor.CborBuilder;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonBuilder;
import kotlinx.serialization.modules.SerializersModuleBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.phys.Vec3;
import okhttp3.CertificatePinner;
import okhttp3.OkHttpClient.Builder;
import org.slf4j.Logger;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.network.dto.telemetry.UuidSerializer;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.JsonUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NebulaRuntime {

    public static final Json JSON;

    public static final Cbor CBOR;

    public static final CoroutineScope CLIENT_SCOPE;

    public static final HttpClient HTTP_CLIENT;

    public static final X509Certificate TRUSTED_CERTIFICATE;

    public static final Regex MATCH_PATTERN;

    public static final Regex PRIMARY_MATCH_PATTERN;

    public static final Regex SECONDARY_MATCH_PATTERN;

    public static final NumberFormat numberFormat;

    public static final Integer index;


    static {
      try {
        Object obj = null;
        JSON = JsonUtils.json(((kotlin.jvm.functions.Function1) jsonBuilder -> NebulaRuntime.encodeJsonBuilder((kotlinx.serialization.json.JsonBuilder) jsonBuilder)));
        CBOR = JsonUtils.cbor(((kotlin.jvm.functions.Function1) cborBuilder -> NebulaRuntime.encodeCborBuilder((kotlinx.serialization.cbor.CborBuilder) cborBuilder)));
        CLIENT_SCOPE = CoroutineScopeKt.CoroutineScope(Dispatchers.getIO().plus(CoroutineUtils.supervisorJob()).plus(new CoroutineName("NebulaClient")));
        HttpClient httpClient = HttpClientKt.HttpClient(OkHttp.INSTANCE, ((kotlin.jvm.functions.Function1) httpConfig -> NebulaRuntime.resolveHttpClientConfig((io.ktor.client.HttpClientConfig) httpConfig)));
        short shortVal = 0;
        ShutdownHookManager.INSTANCE.registerFinalHook(new NebulaRuntime.CoroutineTask(httpClient, null));
        HTTP_CLIENT = httpClient;
        String str = "-----BEGIN CERTIFICATE-----\nMIIDizCCAzGgAwIBAgIRAJw6px3ytwQtDiqhWWAwWd0wCgYIKoZIzj0EAwIwOzEL\nMAkGA1UEBhMCVVMxHjAcBgNVBAoTFUdvb2dsZSBUcnVzdCBTZXJ2aWNlczEMMAoG\nA1UEAxMDV0UxMB4XDTI2MTAwODEzMjk1NloXDTI3MDEwNjE0Mjk0NlowGzEZMBcG\nA1UEAxMQbmVidWxhY2xpZW50Lm5ldDBZMBMGByqGSM49AgEGCCqGSM49AwEHA0IA\nBCFdaAMkN2V38lHDAnm8/l8VexHEGjgNLoLSMz5Z4LLFHlR+nkQfuqzl9PoqXofd\nmgYYxZlKJowTNiQ1WcmLaiCjggI0MIICMDAOBgNVHQ8BAf8EBAMCB4AwEwYDVR0l\nBAwwCgYIKwYBBQUHAwEwDAYDVR0TAQH/BAIwADAdBgNVHQ4EFgQUwdk2juJ4yQKv\nNHW0avyWkZOBjPgwHwYDVR0jBBgwFoAUkHeSNWfE/6jMqeZ72YB5e8yT+TgwNQYI\nKwYBBQUHAQEEKTAnMCUGCCsGAQUFBzAChhlodHRwOi8vaS5wa2kuZ29vZy93ZTEu\nY3J0MC8GA1UdEQQoMCaCEG5lYnVsYWNsaWVudC5uZXSCEioubmVidWxhY2xpZW50\nLm5ldDATBgNVHSAEDDAKMAgGBmeBDAECATA2BgNVHR8ELzAtMCugKaAnhiVodHRw\nOi8vYy5wa2kuZ29vZy93ZTEvVE5ONGFjTU9ZUDguY3JsMIIBBAYKKwYBBAHWeQIE\nAgSB9QSB8gDwAHYARMK9DOkUDmSlyUoBkwpaobs1lw4A7hEWiWgqHETXtWYAAAGh\nG+u+bAAABAMARzBFAiAVw2hsSXD78Wc6Dy/8vNJCszKD3t+UYOy8wayiaKQ6qgIh\nANJ8O0BosnW7qRR1PUAgZdSJhFJKltaMEHWX08xzF4i1AHYAHJ9oLOn68EVpUPgb\nloqH3dsyENhM5siy44JSSsTPWZ8AAAGhG+u+SQAABAMARzBFAiEAsOqc0I9EP06M\neVbkPKsDdrUBt5Sl+JJK94DctdWJovUCIBDTSzZuzwmyymjTFn+c5xZxg5mYMdxt\nTGF0CjxNwZSRMAoGCCqGSM49BAMCA0gAMEUCICPklaIxbqxKuoNCZdw2zEILKpKt\nN2iejCNVD8+mlaKrAiEAocWYf6DXsKeoqXCsOh0VrQhd7BxnrNixOnrVHK8CmeM=\n-----END CERTIFICATE-----";
        Charset UTF_8 = Charsets.UTF_8;
        InputStream byteArrayInputStream = new ByteArrayInputStream(str.getBytes(UTF_8));
        shortVal = 8192;
        BufferedInputStream bufferedInputStream = byteArrayInputStream instanceof BufferedInputStream ? (BufferedInputStream) byteArrayInputStream : new BufferedInputStream(byteArrayInputStream, shortVal);
        TRUSTED_CERTIFICATE = (X509Certificate) CertificateFactory.getInstance("X509").generateCertificate(bufferedInputStream);
        MATCH_PATTERN = new Regex("(?i)\u00a7[\\dA-FK-ORPG#/]");
        PRIMARY_MATCH_PATTERN = new Regex("\u00a7.|[^ -\u007f\u00fb]");
        SECONDARY_MATCH_PATTERN = new Regex("-?\\d+(\\.\\d+)?");
        numberFormat = NumberFormat.getInstance();
        try {
            str = System.getProperty("os.name").toLowerCase(Locale.ROOT);
            if (str.startsWith("win")) {
                obj = 1;
            } else if (str.startsWith("mac")) {
                obj = 2;
            } else if (str.contains("nix") || str.contains("nux") || str.contains("aix")) {
                obj = 3;
            } else {
                obj = null;
            }
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to determine OS type", ex);
            obj = null;
        }
        index = ((java.lang.Integer)(obj));
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final Cbor getCBOR() {
        return CBOR;
    }

    public static final CoroutineScope getCLIENT_SCOPE() {
        return CLIENT_SCOPE;
    }

    public static final HttpClient getHTTP_CLIENT() {
        return HTTP_CLIENT;
    }

    public static final void processCompletionCallback(Runnable task) {
        NebulaRuntime.TickTaskQueue.INSTANCE.enqueueTask(task);
    }

    public static final void resetText(String str, Throwable ex) {
        if (str != null || ex != null) {
            if (MinecraftAccessor.getPlayer() != null) {
                String text = str;
                if (str != null) {
                    String text2;
                    label27: {
                        if (ex != null) {
                            text2 = "\n" + ex;
                            text = str;
                            if (text2 != null) {
                                break label27;
                            }
                        }
                        text2 = "";
                    }
                    String text3 = text2;
                    String text4 = text;
                    text = "Unexpected error: " + text4 + text3;
                    Object obj = null;
                    short mask = 252;
                    Object item = null;
                    Object item2 = null;
                    Object item3 = null;
                    Object item4 = null;
                    Object item5 = null;
                    Object item6 = null;
                    Color red = Color.red;
                    String text5 = text;
                    NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(new ChatComponentBuilder(text5, red, (Boolean) item6, (Boolean) item5, (ClickEvent) item4, (HoverEvent) item3, (String) item2, (DynamicTextEffect) item, mask, (DefaultConstructorMarker) obj), null, 1, null));
                } else {
                    NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(new ChatComponentBuilder(String.valueOf(ex), Color.red), null, 1, null));
                }
            }
            Logger logger = NebulaClient.INSTANCE.getLOGGER();
            String text6 = str;
            if (str == null) {
                text6 = "";
            }
            logger.error(text6, ex);
        }
    }

    public static void valueWithDefaults(String str, Throwable ex, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = null;
        }
        if ((idx & 2) != 0) {
            ex = null;
        }
        resetText(str, ex);
    }

    public static final String resolveText(double doubleVal) {
        return resolveTextSecondaryAlt(doubleVal);
    }

    public static final Json getJSON() {
        return JSON;
    }

    public static final Unit encodeCborBuilder(CborBuilder cborBuilder) {
        cborBuilder.setIgnoreUnknownKeys(true);
        cborBuilder.setEncodeDefaults(true);
        SerializersModuleBuilder serializersModuleBuilder = new SerializersModuleBuilder();
        serializersModuleBuilder.contextual(Reflection.getOrCreateKotlinClass(java.util.UUID.class), UuidSerializer.INSTANCE);
        cborBuilder.setSerializersModule(serializersModuleBuilder.build());
        return Unit.INSTANCE;
    }

    public static final boolean isCharSequence(CharSequence str, CharSequence[] strs, boolean flag) {
        return isCharSequenceAlt(str, ArraysKt.toList(strs), flag);
    }

    public static final String formatText(double doubleVal) {
        String str = "%.2f";
        Object[] objs = new Object[] { doubleVal };
        return String.format(str, objs);
    }

    public static final Unit resolveContentNegotiationConfig(ContentNegotiationConfig contentNegotiationConfig) {
        KotlinReflectBridge.JsonSupportKt_json$default(contentNegotiationConfig, JSON, null, 2, null);
        return Unit.INSTANCE;
    }

    public static final String resolveTextAlt(String str2) {
        CharSequence text = str2.toLowerCase(Locale.ROOT);
        String[] strs = new String[] { "_", " " };
        return KotlinStringUtils.joinToString(KotlinStdlib.splitStrings(text, strs, false, 0, 6), " ", ((kotlin.jvm.functions.Function1) str -> NebulaRuntime.formatCharSequenceAlt((java.lang.String) str)));
    }

    public static final String parseText(String str) {
        CharSequence text = str;
        Regex regex = new Regex("(?<=[a-z])(?=[A-Z])");
        String text2 = " ";
        String text3 = regex.replace(text, text2);
        String text4;
        if (text3.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = text3.charAt(0);
            StringBuilder stringBuilder = sb;
            StringBuilder stringBuilder2 = stringBuilder.append(CharsKt.titlecase(ch));
            byte sizeDp = 1;
            text4 = stringBuilder2.append(text3.substring(sizeDp)).toString();
        } else {
            text4 = text3;
        }
        return text4;
    }

    public static final String parseTextPrimary(String str) {
        CharSequence text = str;
        Regex regex = PRIMARY_MATCH_PATTERN;
        String text2 = "";
        return regex.replace(text, text2);
    }

    public static final boolean isCharSequenceAlt(CharSequence str, List list, boolean flag) {
        Iterable iterable = list;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            Iterator it = iterable.iterator();
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                CharSequence text = (CharSequence) obj;
                if (!Objects.equals(text, "") && StringsKt.contains(str, text, flag)) {
                    matched = true;
                    break;
                }
            }
        }
        return matched;
    }

    public static final Double resolveValue(String str) {
        String text = str.toLowerCase(Locale.ROOT).replace(",", "");
        double value;
        if (text.endsWith("k")) {
            text = StringsKt.dropLast(text, 1);
            value = 1000.0;
        } else if (text.endsWith("m")) {
            text = StringsKt.dropLast(text, 1);
            value = 1000000.0;
        } else if (text.endsWith("b")) {
            text = StringsKt.dropLast(text, 1);
            value = 1.0E9;
        } else {
            value = 1.0;
        }
        double value2 = value;
        Double parsedDouble = StringsKt.toDoubleOrNull(text);
        if (parsedDouble != null) {
            double value3 = parsedDouble.doubleValue();
            parsedDouble = value3 * value2;
        } else {
            parsedDouble = null;
        }
        return parsedDouble;
    }

    public static final String computeText(double doubleVal) {
        double value = Math.abs(doubleVal);
        Pair pair;
        if (value >= 1.0E9) {
            pair = TuplesKt.to(1.0E9, "B");
        } else if (value >= 1000000.0) {
            pair = TuplesKt.to(1000000.0, "M");
        } else {
            if (!(value >= 1000.0)) {
                return resolveTextSecondaryAlt(doubleVal);
            }
            pair = TuplesKt.to(1000.0, "k");
        }
        Pair pair2 = pair;
        double value2 = ((Number) pair2.component1()).doubleValue();
        String str = (String) pair2.component2();
        double value3 = doubleVal / value2;
        double value4 = Math.rint(value3 * (double) 100) / 100.0;
        return resolveTextSecondaryAlt(value4) + str;
    }

    public static final void processGui(Gui gui, Screen screen) {
        processCompletionCallbackPrimary(((Runnable) () -> NebulaRuntime.openGui(gui, screen)));
    }

    public static final void processCompletionCallbackPrimary(Runnable task) {
        MinecraftAccessor.getInstance().schedule(task);
    }

    public static final void processCompletionCallbackSecondary(Runnable task) {
        MinecraftAccessor.getInstance().execute(task);
    }

    public static final double computeDistance(double doubleVal, int idx) {
        if (!(Math.abs(doubleVal) <= Double.MAX_VALUE)) {
            return doubleVal;
        } else {
            double value = Math.pow(10.0, (double) idx);
            return (double) MathKt.roundToInt(doubleVal * value) / value;
        }
    }

    public static final long resolveTimestamp(long longVal) {
        return KotlinReflectBridge.Duration_toLong_impl(longVal, DurationUnit.MILLISECONDS);
    }

    public static boolean valueWithDefaults(CharSequence str, CharSequence[] strs, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        return isCharSequence(str, strs, flag);
    }

    public static final String formatTextAlt(float floatVal) {
        String str = "%.2f";
        Object[] objs = new Object[] { floatVal };
        return String.format(str, objs);
    }

    public static final String formatTextExtra(Number number) {
        return numberFormat.format(number);
    }

    public static final String formatTextSecondary(byte[] byteVals) {
        return KotlinReflectBridge.ArraysKt_joinToString$default(byteVals, "", null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> NebulaRuntime.formatCharSequence(((java.lang.Number) number).byteValue())), 30, null);
    }

    public static final String resolveTextExtra(long longVal) {
        double value = KotlinStdlib.durationToDouble(longVal, DurationUnit.MILLISECONDS);
        double value2 = value / (double) 1000 % (double) 60;
        double value3 = value / (double) '\uea60' % (double) 60;
        double value4 = value / (double) 3600000 % (double) 24;
        if (value3 < 1.0 && value4 < 1.0) {
            return MathKt.roundToInt(value2) + "s";
        } else {
            return value4 < 1.0 ? (int) value3 + "m " + (int) value2 + "s" : (int) value4 + "h " + (int) value3 + "m " + (int) value2 + "s";
        }
    }

    public static final Unit encodeJsonBuilder(JsonBuilder jsonBuilder) {
        jsonBuilder.setPrettyPrint(true);
        jsonBuilder.setIgnoreUnknownKeys(true);
        jsonBuilder.setEncodeDefaults(true);
        SerializersModuleBuilder serializersModuleBuilder = new SerializersModuleBuilder();
        serializersModuleBuilder.contextual(Reflection.getOrCreateKotlinClass(java.util.UUID.class), UuidSerializer.INSTANCE);
        jsonBuilder.setSerializersModule(serializersModuleBuilder.build());
        jsonBuilder.setClassDiscriminator("type");
        return Unit.INSTANCE;
    }

    public static final String resolveTextPrimary(long longVal) {
        return resolveTextPrimaryAlt((double) longVal);
    }

    public static final Unit resolveNebulaClient(UserAgentConfig userAgentConfig) {
        userAgentConfig.setAgent("NebulaClient/" + NebulaClient.INSTANCE.getVERSION());
        return Unit.INSTANCE;
    }

    public static final byte[] resolveSHA(byte[] byteVals) {
      try {
        return MessageDigest.getInstance("SHA-256").digest(byteVals);
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final CharSequence formatCharSequence(byte byteVal) {
        String str = "%02x";
        Object[] objs = new Object[] { byteVal };
        return String.format(str, objs);
    }

    public static final void openGui(Gui gui, Screen screen) {
        gui.setScreen(screen);
    }

    public static final String parseTextSecondary(String str) {
        CharSequence text = str;
        Regex regex = MATCH_PATTERN;
        String text2 = "";
        return regex.replace(text, text2);
    }

    public static final Integer getIndex() {
        return index;
    }

    public static final Unit resolveContentEncodingConfig(ContentEncodingConfig contentEncodingConfig) {
        contentEncodingConfig.deflate(1.0F);
        contentEncodingConfig.gzip(0.9F);
        return Unit.INSTANCE;
    }

    public static final Identifier resolveNebula(String str) {
        return Identifier.fromNamespaceAndPath("nebula", str);
    }

    public static final String resolveTextSecondary(int idx) {
        return resolveTextPrimaryAlt((double) idx);
    }

    public static final String resolveTextEntry(Vec3 vec) {
        String str = "%.2f, %.2f, %.2f";
        Object[] objs = new Object[] { vec.x, vec.y, vec.z };
        return String.format(str, objs);
    }

    public static final Unit resolveHttpTimeoutConfig(HttpTimeoutConfig httpTimeoutConfig) {
        httpTimeoutConfig.setConnectTimeoutMillis(10000L);
        httpTimeoutConfig.setRequestTimeoutMillis(30000L);
        return Unit.INSTANCE;
    }

    public static final Unit resolveBuilder(Builder builder) {
        builder.followRedirects(true);
        builder.pingInterval(Duration.ofSeconds(20L));
        okhttp3.CertificatePinner.Builder builder2 = new okhttp3.CertificatePinner.Builder();
        String[] strs = new String[] { CertificatePinner.Companion.pin(TRUSTED_CERTIFICATE) };
        builder.certificatePinner(builder2.add("**.nebulaclient.net", strs).build());
        return Unit.INSTANCE;
    }

    public static final Unit resolveHttpClientConfig(HttpClientConfig httpConfig) {
        httpConfig.install(ContentNegotiationKt.getContentNegotiation(), ((kotlin.jvm.functions.Function1) contentNegotiationConfig -> NebulaRuntime.resolveContentNegotiationConfig((io.ktor.client.plugins.contentnegotiation.ContentNegotiationConfig) contentNegotiationConfig)));
        httpConfig.install(UserAgentKt.getUserAgent(), ((kotlin.jvm.functions.Function1) userAgentConfig -> NebulaRuntime.resolveNebulaClient((io.ktor.client.plugins.UserAgentConfig) userAgentConfig)));
        KotlinReflectBridge.HttpClientConfig_install$default(httpConfig, HttpCache.Companion, null, 2, null);
        httpConfig.install(ContentEncodingKt.getContentEncoding(), ((kotlin.jvm.functions.Function1) contentEncodingConfig -> NebulaRuntime.resolveContentEncodingConfig((io.ktor.client.plugins.compression.ContentEncodingConfig) contentEncodingConfig)));
        httpConfig.install(HttpTimeoutKt.getHttpTimeout(), ((kotlin.jvm.functions.Function1) httpTimeoutConfig -> NebulaRuntime.resolveHttpTimeoutConfig((io.ktor.client.plugins.HttpTimeoutConfig) httpTimeoutConfig)));
        KotlinReflectBridge.HttpClientConfig_install$default(httpConfig, WebSockets.Plugin, null, 2, null);
        httpConfig.engine(((kotlin.jvm.functions.Function1) okHttpConfig -> NebulaRuntime.resolveOkHttpConfig((io.ktor.client.engine.okhttp.OkHttpConfig) okHttpConfig)));
        return Unit.INSTANCE;
    }


    public static final String resolveScreenshot(NativeImage nativeImage) {
      try {
        Path path = Files.createTempFile("screenshot_", ".png");
        String str;
        try {
            nativeImage.writeToFile(path);
            byte[] byteVals = Files.readAllBytes(path);
            str = Base64.getEncoder().encodeToString(byteVals);
        } finally {
            Files.deleteIfExists(path);
        }
        return str;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final byte[] resolveFlagByte(Identifier identifier) {
      try {
        Resource orNull = (Resource) OptionalsKt.getOrNull(MinecraftAccessor.getInstance().getResourceManager().getResource(identifier));
        if (orNull == null) {
            throw new FileNotFoundException("Resource not found: " + identifier);
        } else {
            return orNull.open().readAllBytes();
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final float computeFactor(float floatVal, int idx) {
        if (!(Math.abs(floatVal) <= Float.MAX_VALUE)) {
            return floatVal;
        } else {
            float amount = (float) Math.pow((double) 10.0F, (double) idx);
            return (float) MathKt.roundToInt(floatVal * amount) / amount;
        }
    }

    public static final CharSequence formatCharSequenceAlt(String str) {
        String text;
        if (str.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = str.charAt(0);
            StringBuilder stringBuilder = sb;
            byte sizeDp = 0;
            StringBuilder stringBuilder2 = stringBuilder.append(CharsKt.titlecase(ch));
            sizeDp = 1;
            text = stringBuilder2.append(str.substring(sizeDp)).toString();
        } else {
            text = str;
        }
        return text;
    }

    public static final boolean isPayload(Object obj, List list) {
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object item = it.next();
                if (Objects.equals(item, obj)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public static final Unit resolveOkHttpConfig(OkHttpConfig okHttpConfig) {
        okHttpConfig.config(((kotlin.jvm.functions.Function1) builder -> NebulaRuntime.resolveBuilder((okhttp3.OkHttpClient.Builder) builder)));
        return Unit.INSTANCE;
    }

    public static boolean valueWithDefaultsAlt(CharSequence str, List list, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        return isCharSequenceAlt(str, list, flag);
    }

    public static final boolean isPayloadAlt(Object obj, Object... objs) {
        return isPayload(obj, ArraysKt.toList(objs));
    }

    private static final String resolveTextPrimaryAlt(double doubleVal) {
        double value = doubleVal / (double) 1000 % (double) 60;
        double value2 = doubleVal / (double) '\uea60' % (double) 60;
        double value3 = doubleVal / (double) 3600000;
        if (value2 < 1.0 && value3 < 1.0) {
            return computeDistance(value, 1) + "s";
        } else if (value3 < 1.0) {
            return (int) value2 + "m " + (int) value + "s";
        } else {
            return value3 > 10000.0 ? "N\\A" : (int) value3 + "h " + (int) value2 + "m " + (int) value + "s";
        }
    }

    private static final String resolveTextSecondaryAlt(double doubleVal) {
        return doubleVal == (double) ((long) doubleVal) ? String.valueOf((long) doubleVal) : new BigDecimal(String.valueOf(doubleVal)).stripTrailingZeros().toPlainString();
    }


    public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {

        public int label;

        public final HttpClient httpClient;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    CoroutineUtils.cancel(NebulaRuntime.getCLIENT_SCOPE());
                    this.httpClient.close();
                    CoroutineUtils.cancel(this.httpClient.getCoroutineContext());
                    Job job = JobKt.getJob(this.httpClient.getCoroutineContext());
                    Continuation continuation = this;
                    this.label = 1;
                    if (job.join(continuation) == coroutineSuspended) {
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

        @Override
        public Object invoke(Object obj) {
            return this.invokeSuspendBody((Continuation) obj);
        }

        public CoroutineTask(HttpClient httpClient2, Continuation continuation) {
            super(1, continuation);
            this.httpClient = httpClient2;
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new NebulaRuntime.CoroutineTask(this.httpClient, continuation);
        }

        public final Object invokeSuspendBody(Continuation continuation) {
            return ((NebulaRuntime.CoroutineTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

   public final static class TickTaskQueue {
      public static final NebulaRuntime.TickTaskQueue INSTANCE = new NebulaRuntime.TickTaskQueue();
      public static final ConcurrentLinkedQueue pendingTasks = new ConcurrentLinkedQueue();

      @Subscribe
      public final void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
         while (!pendingTasks.isEmpty()) {
            Runnable task = (Runnable)pendingTasks.poll();
            if (task != null) {
               task.run();
            }
         }
      }

      public final void enqueueTask(Runnable task) {
         pendingTasks.add(task);
      }
   }
}
