package zip.nebula.client.util.kotlin;

import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection;
import androidx.compose.ui.node.PointerInputModifierNode;
import androidx.compose.ui.platform.PlatformContext;
import androidx.compose.ui.platform.WindowInfo;
import dev.cbyrne.kdiscordipc.KDiscordIPC;
import io.ktor.client.HttpClientConfig;
import io.ktor.client.plugins.HttpClientPlugin;
import io.ktor.client.request.forms.FormBuilder;
import io.ktor.client.statement.HttpResponse;
import io.ktor.http.ContentType;
import io.ktor.http.Headers;
import io.ktor.serialization.Configuration;
import io.ktor.utils.io.ByteReadChannel;
import io.netty.util.internal.shaded.org.jctools.queues.SpscLinkedQueue;
import java.io.File;
import java.lang.invoke.MethodHandle;
import java.nio.charset.Charset;
import java.util.List;
import java.util.concurrent.CancellationException;
import kotlin.Result;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.sequences.Sequence;
import kotlin.text.HexFormat;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.time.Duration;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.channels.BufferOverflow;
import kotlinx.coroutines.channels.Channel;
import kotlinx.coroutines.channels.ReceiveChannel;
import kotlinx.coroutines.channels.SendChannel;
import kotlinx.coroutines.sync.Mutex;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonObject;

/**
 * MethodHandle bridge for external Kotlin/Compose inline-class methods ('-'),
 * external ACC_SYNTHETIC methods (*$default, access$*), and typed SAM lambda anchors.
 */
public final class KotlinReflectBridge {
    private KotlinReflectBridge() {
    }

    static MethodHandle bindStatic(String owner, String name, String desc) {
        return KotlinReflectHandles.bindStatic(owner, name, desc);
    }

    static MethodHandle bindVirtual(String owner, String name, String desc) {
        return KotlinReflectHandles.bindVirtual(owner, name, desc);
    }

    static Object invokeSpecialDynamic(String owner, String name, String desc, Object receiver, Object... args) {
        return KotlinReflectHandles.invokeSpecialDynamic(owner, name, desc, receiver, args);
    }

    static RuntimeException rethrow(Throwable t) {
        return KotlinReflectHandles.rethrow(t);
    }

    public static long unboxLong(Object value) {
        return KotlinReflectHandles.unboxLong(value);
    }

    public static float unboxFloat(Object value) {
        return KotlinReflectHandles.unboxFloat(value);
    }

    public static int unboxInt(Object value) {
        return KotlinReflectHandles.unboxInt(value);
    }

    public static double unboxDouble(Object value) {
        return KotlinReflectHandles.unboxDouble(value);
    }

    public static <T> T newSynthetic(Class<T> cls, String desc, Object... args) {
        return KotlinReflectHandles.newSynthetic(cls, desc, args);
    }

    public static boolean StringsKt_startsWith$default(String p0, String p1, boolean p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_startsWith$default(p0, p1, p2, p3, p4);
    }

    public static void JsonSupportKt_json$default(Configuration p0, Json p1, ContentType p2, int p3, Object p4) {
        KotlinReflectHandles.JsonSupportKt_json$default(p0, p1, p2, p3, p4);
    }

    public static String StringsKt_replace$default(String p0, String p1, String p2, boolean p3, int p4, Object p5) {
        return KotlinReflectStdlibHandles.StringsKt_replace$default(p0, p1, p2, p3, p4, p5);
    }

    public static long Duration_toLong_impl(long p0, DurationUnit p1) {
        return KotlinReflectStdlibHandles.Duration_toLong_impl(p0, p1);
    }

    public static String ArraysKt_joinToString$default(
        byte[] p0,
        CharSequence p1,
        CharSequence p2,
        CharSequence p3,
        int p4,
        CharSequence p5,
        Function1 p6,
        int p7,
        Object p8
    ) {
        return KotlinReflectStdlibHandles.ArraysKt_joinToString$default(p0, p1, p2, p3, p4, p5, p6, p7, p8);
    }

    public static void HttpClientConfig_install$default(HttpClientConfig p0, HttpClientPlugin p1, Function1 p2, int p3, Object p4) {
        KotlinReflectHandles.HttpClientConfig_install$default(p0, p1, p2, p3, p4);
    }

    public static String HexExtensionsKt_toHexString$default(int p0, HexFormat p1, int p2, Object p3) {
        return KotlinReflectStdlibHandles.HexExtensionsKt_toHexString$default(p0, p1, p2, p3);
    }

    public static Object Result_unbox_impl(Result p0) {
        return KotlinReflectStdlibHandles.Result_unbox_impl(p0);
    }

    public static boolean Result_isSuccess_impl(Object p0) {
        return KotlinReflectStdlibHandles.Result_isSuccess_impl(p0);
    }

    public static Throwable Result_exceptionOrNull_impl(Object p0) {
        return KotlinReflectStdlibHandles.Result_exceptionOrNull_impl(p0);
    }

    public static Job BuildersKt_launch$default(CoroutineScope p0, CoroutineContext p1, CoroutineStart p2, Function2 p3, int p4, Object p5) {
        return KotlinReflectHandles.BuildersKt_launch$default(p0, p1, p2, p3, p4, p5);
    }

    public static Instant Instant_minus_LRDsOJo(Instant p0, long p1) {
        return KotlinReflectStdlibHandles.Instant_minus_LRDsOJo(p0, p1);
    }

    public static String SequencesKt_joinToString$default(
        Sequence p0,
        CharSequence p1,
        CharSequence p2,
        CharSequence p3,
        int p4,
        CharSequence p5,
        Function1 p6,
        int p7,
        Object p8
    ) {
        return KotlinReflectStdlibHandles.SequencesKt_joinToString$default(p0, p1, p2, p3, p4, p5, p6, p7, p8);
    }

    public static Object Result_constructor_impl(Object p0) {
        return KotlinReflectStdlibHandles.Result_constructor_impl(p0);
    }

    public static void ArraysKt_fill$default(Object[] p0, Object p1, int p2, int p3, int p4, Object p5) {
        KotlinReflectStdlibHandles.ArraysKt_fill$default(p0, p1, p2, p3, p4, p5);
    }

    public static long super_PointerInputModifierNode_getTouchBoundsExpansion_RZrCHBk(PointerInputModifierNode p0) {
        return KotlinReflectHandles.super_PointerInputModifierNode_getTouchBoundsExpansion_RZrCHBk(p0);
    }

    public static int[] ArraysKt_copyInto$default(int[] p0, int[] p1, int p2, int p3, int p4, int p5, Object p6) {
        return KotlinReflectStdlibHandles.ArraysKt_copyInto$default(p0, p1, p2, p3, p4, p5, p6);
    }

    public static void ArraysKt_fill$default_2(int[] p0, int p1, int p2, int p3, int p4, Object p5) {
        KotlinReflectStdlibHandles.ArraysKt_fill$default_2(p0, p1, p2, p3, p4, p5);
    }

    public static MatchResult Regex_find$default(Regex p0, CharSequence p1, int p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.Regex_find$default(p0, p1, p2, p3, p4);
    }

    public static String StringsKt_substringBefore$default(String p0, String p1, String p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_substringBefore$default(p0, p1, p2, p3, p4);
    }

    public static List StringsKt_split$default_2(CharSequence p0, char[] p1, boolean p2, int p3, int p4, Object p5) {
        return KotlinReflectStdlibHandles.StringsKt_split$default_2(p0, p1, p2, p3, p4, p5);
    }

    public static String StringsKt_substringBefore$default_2(String p0, char p1, String p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_substringBefore$default_2(p0, p1, p2, p3, p4);
    }

    public static Object BuildersKt_runBlockingK$default(CoroutineContext p0, Function2 p1, int p2, Object p3) {
        return KotlinReflectHandles.BuildersKt_runBlockingK$default(p0, p1, p2, p3);
    }

    public static Object HttpResponseKt_bodyAsText$default(HttpResponse p0, Charset p1, Continuation p2, int p3, Object p4) {
        return KotlinReflectHandles.HttpResponseKt_bodyAsText$default(p0, p1, p2, p3, p4);
    }

    public static Deferred BuildersKt_async$default(CoroutineScope p0, CoroutineContext p1, CoroutineStart p2, Function2 p3, int p4, Object p5) {
        return KotlinReflectHandles.BuildersKt_async$default(p0, p1, p2, p3, p4, p5);
    }

    public static boolean StringsKt_equals$default(String p0, String p1, boolean p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_equals$default(p0, p1, p2, p3, p4);
    }

    public static Object DelayKt_delay_VtjQ1oo(long p0, Continuation p1) {
        return KotlinReflectHandles.DelayKt_delay_VtjQ1oo(p0, p1);
    }

    public static List FilesKt_readLines$default(File p0, Charset p1, int p2, Object p3) {
        return KotlinReflectStdlibHandles.FilesKt_readLines$default(p0, p1, p2, p3);
    }

    public static Object JsonObject_get(JsonObject p0, Object p1) {
        return KotlinReflectHandles.JsonObject_get(p0, p1);
    }

    public static long Duration_unaryMinus_UwyO8pc(long p0) {
        return KotlinReflectStdlibHandles.Duration_unaryMinus_UwyO8pc(p0);
    }

    public static String ArraysKt_joinToString$default_2(
        Object[] p0,
        CharSequence p1,
        CharSequence p2,
        CharSequence p3,
        int p4,
        CharSequence p5,
        Function1 p6,
        int p7,
        Object p8
    ) {
        return KotlinReflectStdlibHandles.ArraysKt_joinToString$default_2(p0, p1, p2, p3, p4, p5, p6, p7, p8);
    }

    public static long Duration_getInWholeMinutes_impl(long p0) {
        return KotlinReflectStdlibHandles.Duration_getInWholeMinutes_impl(p0);
    }

    public static boolean Duration_isPositive_impl(long p0) {
        return KotlinReflectStdlibHandles.Duration_isPositive_impl(p0);
    }

    public static long TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(long p0, long p1) {
        return KotlinReflectStdlibHandles.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(p0, p1);
    }

    public static long TimeSource$Monotonic$ValueTimeMark_minus_LRDsOJo(long p0, long p1) {
        return KotlinReflectStdlibHandles.TimeSource$Monotonic$ValueTimeMark_minus_LRDsOJo(p0, p1);
    }

    public static long Duration_times_UwyO8pc(long p0, double p1) {
        return KotlinReflectStdlibHandles.Duration_times_UwyO8pc(p0, p1);
    }

    public static void ArraysKt_fill$default_3(long[] p0, long p1, int p2, int p3, int p4, Object p5) {
        KotlinReflectStdlibHandles.ArraysKt_fill$default_3(p0, p1, p2, p3, p4, p5);
    }

    public static String ArraysKt_joinToString$default_3(
        int[] p0,
        CharSequence p1,
        CharSequence p2,
        CharSequence p3,
        int p4,
        CharSequence p5,
        Function1 p6,
        int p7,
        Object p8
    ) {
        return KotlinReflectStdlibHandles.ArraysKt_joinToString$default_3(p0, p1, p2, p3, p4, p5, p6, p7, p8);
    }

    public static void FormBuilder_append$default(FormBuilder p0, String p1, String p2, Headers p3, int p4, Object p5) {
        KotlinReflectHandles.FormBuilder_append$default(p0, p1, p2, p3, p4, p5);
    }

    public static long Duration_getInWholeNanoseconds_impl(long p0) {
        return KotlinReflectStdlibHandles.Duration_getInWholeNanoseconds_impl(p0);
    }

    public static Duration Duration$Companion_parseOrNull_FghU774(Duration.Companion p0, String p1) {
        return KotlinReflectStdlibHandles.Duration$Companion_parseOrNull_FghU774(p0, p1);
    }

    public static CompletableDeferred CompletableDeferredKt_CompletableDeferred$default(Job p0, int p1, Object p2) {
        return KotlinReflectHandles.CompletableDeferredKt_CompletableDeferred$default(p0, p1, p2);
    }

    public static int StringsKt_indexOf$default(CharSequence p0, char p1, int p2, boolean p3, int p4, Object p5) {
        return KotlinReflectStdlibHandles.StringsKt_indexOf$default(p0, p1, p2, p3, p4, p5);
    }

    public static long Duration_times_UwyO8pc_2(long p0, int p1) {
        return KotlinReflectStdlibHandles.Duration_times_UwyO8pc_2(p0, p1);
    }

    public static Object TimeoutKt_withTimeout_KLykuaI(long p0, Function2 p1, Continuation p2) {
        return KotlinReflectHandles.TimeoutKt_withTimeout_KLykuaI(p0, p1, p2);
    }

    public static int StringsKt_indexOf$default_2(CharSequence p0, String p1, int p2, boolean p3, int p4, Object p5) {
        return KotlinReflectStdlibHandles.StringsKt_indexOf$default_2(p0, p1, p2, p3, p4, p5);
    }

    public static long super_PlatformContext_convertLocalToScreenPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return KotlinReflectHandles.super_PlatformContext_convertLocalToScreenPosition_MK_Hz9U(p0, p1);
    }

    public static long super_PlatformContext_convertLocalToWindowPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return KotlinReflectHandles.super_PlatformContext_convertLocalToWindowPosition_MK_Hz9U(p0, p1);
    }

    public static long super_PlatformContext_convertScreenToLocalPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return KotlinReflectHandles.super_PlatformContext_convertScreenToLocalPosition_MK_Hz9U(p0, p1);
    }

    public static long super_PlatformContext_convertWindowToLocalPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return KotlinReflectHandles.super_PlatformContext_convertWindowToLocalPosition_MK_Hz9U(p0, p1);
    }

    public static CoroutineDispatcher CoroutineDispatcher_limitedParallelism$default(
        CoroutineDispatcher p0,
        int p1,
        String p2,
        int p3,
        Object p4
    ) {
        return KotlinReflectHandles.CoroutineDispatcher_limitedParallelism$default(p0, p1, p2, p3, p4);
    }

    public static Thread ThreadsKt_thread$default(
        boolean p0,
        boolean p1,
        ClassLoader p2,
        String p3,
        int p4,
        Function0 p5,
        int p6,
        Object p7
    ) {
        return KotlinReflectStdlibHandles.ThreadsKt_thread$default(p0, p1, p2, p3, p4, p5, p6, p7);
    }

    public static SerialDescriptor SerialDescriptorsKt_buildClassSerialDescriptor$default(
        String p0,
        SerialDescriptor[] p1,
        Function1 p2,
        int p3,
        Object p4
    ) {
        return KotlinReflectHandles.SerialDescriptorsKt_buildClassSerialDescriptor$default(p0, p1, p2, p3, p4);
    }

    public static boolean StringsKt_startsWith$default_2(CharSequence p0, char p1, boolean p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_startsWith$default_2(p0, p1, p2, p3, p4);
    }

    public static Sequence Regex_findAll$default(Regex p0, CharSequence p1, int p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.Regex_findAll$default(p0, p1, p2, p3, p4);
    }

    public static String Duration_toString_impl_2(long p0, DurationUnit p1, int p2) {
        return KotlinReflectStdlibHandles.Duration_toString_impl_2(p0, p1, p2);
    }

    public static long super_WindowInfo_getContainerDpSize_MYxV2XQ(WindowInfo p0) {
        return KotlinReflectHandles.super_WindowInfo_getContainerDpSize_MYxV2XQ(p0);
    }

    public static String StringsKt_substringAfterLast$default_2(String p0, char p1, String p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_substringAfterLast$default_2(p0, p1, p2, p3, p4);
    }

    public static int Duration_hashCode_impl(long p0) {
        return KotlinReflectStdlibHandles.Duration_hashCode_impl(p0);
    }

    public static void FilesKt_appendText$default(File p0, String p1, Charset p2, int p3, Object p4) {
        KotlinReflectStdlibHandles.FilesKt_appendText$default(p0, p1, p2, p3, p4);
    }

    public static void ArraysKt_fill$default_5(double[] p0, double p1, int p2, int p3, int p4, Object p5) {
        KotlinReflectStdlibHandles.ArraysKt_fill$default_5(p0, p1, p2, p3, p4, p5);
    }

    public static void ArraysKt_fill$default_6(boolean[] p0, boolean p1, int p2, int p3, int p4, Object p5) {
        KotlinReflectStdlibHandles.ArraysKt_fill$default_6(p0, p1, p2, p3, p4, p5);
    }

    public static double Duration_div_LRDsOJo(long p0, long p1) {
        return KotlinReflectStdlibHandles.Duration_div_LRDsOJo(p0, p1);
    }

    public static float[] ArraysKt_copyInto$default_2(float[] p0, float[] p1, int p2, int p3, int p4, int p5, Object p6) {
        return KotlinReflectStdlibHandles.ArraysKt_copyInto$default_2(p0, p1, p2, p3, p4, p5, p6);
    }

    public static long Duration_getAbsoluteValue_UwyO8pc(long p0) {
        return KotlinReflectStdlibHandles.Duration_getAbsoluteValue_UwyO8pc(p0);
    }

    public static void super_Canvas_clipRect_mtrdD_E(Canvas p0, Rect p1, int p2) {
        KotlinReflectHandles.super_Canvas_clipRect_mtrdD_E(p0, p1, p2);
    }

    public static Mutex MutexKt_Mutex$default(boolean p0, int p1, Object p2) {
        return KotlinReflectHandles.MutexKt_Mutex$default(p0, p1, p2);
    }

    public static Object KDiscordIPC_connect$default(KDiscordIPC p0, int p1, Continuation p2, int p3, Object p4) {
        return KotlinReflectHandles.KDiscordIPC_connect$default(p0, p1, p2, p3, p4);
    }

    public static void ArraysKt_fill$default_7(float[] p0, float p1, int p2, int p3, int p4, Object p5) {
        KotlinReflectStdlibHandles.ArraysKt_fill$default_7(p0, p1, p2, p3, p4, p5);
    }

    public static Object SpscLinkedQueue_poll(SpscLinkedQueue p0) {
        return KotlinReflectHandles.SpscLinkedQueue_poll(p0);
    }

    public static boolean SendChannel_close$default(SendChannel p0, Throwable p1, int p2, Object p3) {
        return KotlinReflectHandles.SendChannel_close$default(p0, p1, p2, p3);
    }

    public static Channel ChannelKt_Channel$default(int p0, BufferOverflow p1, Function1 p2, int p3, Object p4) {
        return KotlinReflectHandles.ChannelKt_Channel$default(p0, p1, p2, p3, p4);
    }

    public static void ReceiveChannel_cancel$default(ReceiveChannel p0, CancellationException p1, int p2, Object p3) {
        KotlinReflectHandles.ReceiveChannel_cancel$default(p0, p1, p2, p3);
    }

    public static Object Channel_tryReceive_PtdJZtk(Channel p0) {
        return KotlinReflectHandles.Channel_tryReceive_PtdJZtk(p0);
    }

    public static Object ChannelResult_getOrNull_impl(Object p0) {
        return KotlinReflectHandles.ChannelResult_getOrNull_impl(p0);
    }

    public static boolean ChannelResult_isClosed_impl(Object p0) {
        return KotlinReflectHandles.ChannelResult_isClosed_impl(p0);
    }

    public static Throwable ChannelResult_exceptionOrNull_impl(Object p0) {
        return KotlinReflectHandles.ChannelResult_exceptionOrNull_impl(p0);
    }

    public static int StringsKt_lastIndexOf$default(CharSequence p0, String p1, int p2, boolean p3, int p4, Object p5) {
        return KotlinReflectStdlibHandles.StringsKt_lastIndexOf$default(p0, p1, p2, p3, p4, p5);
    }

    public static Object ByteReadChannelOperationsKt_readFully$default(
        ByteReadChannel p0,
        byte[] p1,
        int p2,
        int p3,
        Continuation p4,
        int p5,
        Object p6
    ) {
        return KotlinReflectHandles.ByteReadChannelOperationsKt_readFully$default(p0, p1, p2, p3, p4, p5, p6);
    }

    public static Object ByteReadChannelOperationsKt_readAvailable$default(
        ByteReadChannel p0,
        byte[] p1,
        int p2,
        int p3,
        Continuation p4,
        int p5,
        Object p6
    ) {
        return KotlinReflectHandles.ByteReadChannelOperationsKt_readAvailable$default(p0, p1, p2, p3, p4, p5, p6);
    }

    public static long TimeSource$Monotonic$ValueTimeMark_minus_6eNON_k(long p0, long p1) {
        return KotlinReflectStdlibHandles.TimeSource$Monotonic$ValueTimeMark_minus_6eNON_k(p0, p1);
    }

    public static boolean StringsKt_startsWith$default_3(CharSequence p0, CharSequence p1, boolean p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_startsWith$default_3(p0, p1, p2, p3, p4);
    }

    public static long Duration_div_UwyO8pc(long p0, int p1) {
        return KotlinReflectStdlibHandles.Duration_div_UwyO8pc(p0, p1);
    }

    public static boolean StringsKt_endsWith$default_2(CharSequence p0, char p1, boolean p2, int p3, Object p4) {
        return KotlinReflectStdlibHandles.StringsKt_endsWith$default_2(p0, p1, p2, p3, p4);
    }

    public static int Duration_toInt_impl(long p0, DurationUnit p1) {
        return KotlinReflectStdlibHandles.Duration_toInt_impl(p0, p1);
    }

    public static long super_NestedScrollConnection_onPreScroll_OzD1aCk(NestedScrollConnection p0, long p1, int p2) {
        return KotlinReflectHandles.super_NestedScrollConnection_onPreScroll_OzD1aCk(p0, p1, p2);
    }

    public static Object super_NestedScrollConnection_onPreFling_QWom1Mo(NestedScrollConnection p0, long p1, Continuation p2) {
        return KotlinReflectHandles.super_NestedScrollConnection_onPreFling_QWom1Mo(p0, p1, p2);
    }

    public static int Duration_getNanosecondsComponent_impl(long p0) {
        return KotlinReflectStdlibHandles.Duration_getNanosecondsComponent_impl(p0);
    }

    public static Object Channel_trySend_JP2dKIU(Channel p0, Object p1) {
        return KotlinReflectHandles.Channel_trySend_JP2dKIU(p0, p1);
    }
}
