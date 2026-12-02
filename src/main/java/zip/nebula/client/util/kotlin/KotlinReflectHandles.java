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
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.WrongMethodTypeException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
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

final class KotlinReflectHandles {
    private static final MethodHandles.Lookup LOOKUP = MethodHandles.publicLookup();
    private static final ClassLoader LOADER = KotlinReflectBridge.class.getClassLoader();
    private static final ConcurrentHashMap<String, MethodHandle> CTOR_CACHE = new ConcurrentHashMap<>();
    private static final MethodHandle[] RUNTIME_HANDLES = new MethodHandle[29];

    private static final ClassValue<MethodHandle> UNBOX_LONG = createUnboxCache(long.class, "unboxLong");
    private static final ClassValue<MethodHandle> UNBOX_FLOAT = createUnboxCache(float.class, "unboxFloat");
    private static final ClassValue<MethodHandle> UNBOX_INT = createUnboxCache(int.class, "unboxInt");
    private static final ClassValue<MethodHandle> UNBOX_DOUBLE = createUnboxCache(double.class, "unboxDouble");

    private static ClassValue<MethodHandle> createUnboxCache(Class<?> primitiveType, String fallbackMethod) {
        return new ClassValue<>() {
            @Override
            protected MethodHandle computeValue(Class<?> type) {
                return resolveUnboxHandle(type, primitiveType, fallbackMethod);
            }
        };
    }

    private KotlinReflectHandles() {
    }

    static MethodHandle bindStatic(String owner, String name, String desc) {
        try {
            Class<?> cls = Class.forName(owner, false, LOADER);
            MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
            return LOOKUP.findStatic(cls, name, mt);
        } catch (Throwable t) {
            throw new ExceptionInInitializerError(t);
        }
    }

    static MethodHandle bindVirtual(String owner, String name, String desc) {
        try {
            Class<?> cls = Class.forName(owner, false, LOADER);
            MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
            return LOOKUP.findVirtual(cls, name, mt);
        } catch (Throwable t) {
            throw new ExceptionInInitializerError(t);
        }
    }

    static Object invokeSpecialDynamic(String owner, String name, String desc, Object receiver, Object... args) {
        try {
            Class<?> ownerCls = Class.forName(owner, false, LOADER);
            MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
            Class<?> specialCaller = resolveSpecialCaller(receiver.getClass(), ownerCls);
            MethodHandles.Lookup priv = MethodHandles.privateLookupIn(specialCaller, MethodHandles.lookup());
            MethodHandle mh = priv.findSpecial(ownerCls, name, mt, specialCaller);
            Object[] full = new Object[args.length + 1];
            full[0] = receiver;
            System.arraycopy(args, 0, full, 1, args.length);
            return mh.invokeWithArguments(full);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    private static Class<?> resolveSpecialCaller(Class<?> receiverClass, Class<?> ownerCls) {
        if (!ownerCls.isInterface()) {
            return receiverClass;
        }
        for (Class<?> c = receiverClass; c != null; c = c.getSuperclass()) {
            if (declaresDirectInterface(c, ownerCls)) {
                return c;
            }
        }
        return receiverClass;
    }

    private static boolean declaresDirectInterface(Class<?> candidate, Class<?> targetInterface) {
        for (Class<?> iface : candidate.getInterfaces()) {
            if (iface == targetInterface) {
                return true;
            }
        }
        return false;
    }

    static RuntimeException rethrow(Throwable t) {
        if (t instanceof RuntimeException re) {
            return re;
        }
        if (t instanceof Error err) {
            throw err;
        }
        return new RuntimeException(t);
    }

    private static MethodHandle resolveUnboxHandle(Class<?> cls, Class<?> targetPrimitive, String fallbackName) {
        try {
            Method m = findUnboxImplMethod(cls);
            MethodHandle mh = MethodHandles.lookup().unreflect(m);
            MethodType targetType = MethodType.methodType(targetPrimitive, Object.class);
            if (mh.type().returnType().isPrimitive()) {
                try {
                    return mh.asType(targetType);
                } catch (WrongMethodTypeException ex) {
                    return buildBoxedUnboxFallback(mh, targetType, fallbackName);
                }
            }
            return buildBoxedUnboxFallback(mh, targetType, fallbackName);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findUnboxImplMethod(Class<?> cls) throws NoSuchMethodException {
        try {
            return cls.getMethod("unbox-impl");
        } catch (NoSuchMethodException ex) {
            Method declared = cls.getDeclaredMethod("unbox-impl");
            declared.setAccessible(true);
            return declared;
        }
    }

    private static MethodHandle buildBoxedUnboxFallback(MethodHandle mh, MethodType targetType, String fallbackName)
        throws NoSuchMethodException, IllegalAccessException {
        MethodHandle boxed = mh.asType(MethodType.methodType(Object.class, Object.class));
        MethodHandle fallback = MethodHandles.lookup().findStatic(KotlinReflectBridge.class, fallbackName, targetType);
        return MethodHandles.filterReturnValue(boxed, fallback);
    }

    static long unboxLong(Object value) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        if (value == null) {
            throw new NullPointerException("Cannot unbox null to long");
        }
        MethodHandle mh = UNBOX_LONG.get(value.getClass());
        if (mh != null) {
            try {
                return (long) mh.invokeExact(value);
            } catch (Throwable t) {
                throw rethrow(t);
            }
        }
        throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to long");
    }

    static float unboxFloat(Object value) {
        if (value instanceof Number n) {
            return n.floatValue();
        }
        if (value == null) {
            throw new NullPointerException("Cannot unbox null to float");
        }
        MethodHandle mh = UNBOX_FLOAT.get(value.getClass());
        if (mh != null) {
            try {
                return (float) mh.invokeExact(value);
            } catch (Throwable t) {
                throw rethrow(t);
            }
        }
        throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to float");
    }

    static int unboxInt(Object value) {
        if (value instanceof Number n) {
            return n.intValue();
        }
        if (value == null) {
            throw new NullPointerException("Cannot unbox null to int");
        }
        MethodHandle mh = UNBOX_INT.get(value.getClass());
        if (mh != null) {
            try {
                return (int) mh.invokeExact(value);
            } catch (Throwable t) {
                throw rethrow(t);
            }
        }
        throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to int");
    }

    static double unboxDouble(Object value) {
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        if (value == null) {
            throw new NullPointerException("Cannot unbox null to double");
        }
        MethodHandle mh = UNBOX_DOUBLE.get(value.getClass());
        if (mh != null) {
            try {
                return (double) mh.invokeExact(value);
            } catch (Throwable t) {
                throw rethrow(t);
            }
        }
        throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to double");
    }

    @SuppressWarnings("unchecked")
    static <T> T newSynthetic(Class<T> cls, String desc, Object... args) {
        try {
            String key = cls.getName() + desc;
            MethodHandle mh = CTOR_CACHE.computeIfAbsent(key, k -> findConstructorOrNull(cls, desc));
            if (mh == null || !matchesArgs(mh.type(), args)) {
                mh = resolveMatchingConstructor(cls, args);
            }
            return (T) mh.invokeWithArguments(args);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    private static MethodHandle findConstructorOrNull(Class<?> cls, String desc) {
        try {
            MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
            return LOOKUP.findConstructor(cls, mt);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean matchesArgs(MethodType mt, Object[] args) {
        if (mt.parameterCount() != args.length) {
            return false;
        }
        for (int i = 0; i < args.length; i++) {
            if (!isArgCompatible(mt.parameterType(i), args[i])) {
                return false;
            }
        }
        return true;
    }

    private static boolean matchesParamArray(Class<?>[] paramTypes, Object[] args) {
        if (paramTypes.length != args.length) {
            return false;
        }
        for (int i = 0; i < paramTypes.length; i++) {
            if (!isArgCompatible(paramTypes[i], args[i])) {
                return false;
            }
        }
        return true;
    }

    private static boolean isArgCompatible(Class<?> paramType, Object arg) {
        if (arg == null) {
            return !paramType.isPrimitive();
        }
        return boxType(paramType).isInstance(arg);
    }

    private static Class<?> boxType(Class<?> c) {
        if (!c.isPrimitive()) {
            return c;
        }
        if (c == int.class) {
            return Integer.class;
        }
        if (c == long.class) {
            return Long.class;
        }
        if (c == float.class) {
            return Float.class;
        }
        if (c == double.class) {
            return Double.class;
        }
        if (c == boolean.class) {
            return Boolean.class;
        }
        if (c == byte.class) {
            return Byte.class;
        }
        if (c == short.class) {
            return Short.class;
        }
        if (c == char.class) {
            return Character.class;
        }
        return c;
    }

    private static MethodHandle resolveMatchingConstructor(Class<?> cls, Object[] args) throws Throwable {
        StringBuilder sb = new StringBuilder(cls.getName()).append("#(");
        for (Object a : args) {
            sb.append(a == null ? "null" : a.getClass().getName()).append(',');
        }
        String key = sb.append(')').toString();
        MethodHandle cached = CTOR_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
            if (matchesParamArray(ctor.getParameterTypes(), args)) {
                ctor.setAccessible(true);
                MethodHandle mh = MethodHandles.lookup().unreflectConstructor(ctor);
                CTOR_CACHE.putIfAbsent(key, mh);
                return mh;
            }
        }
        throw new NoSuchMethodException("No matching synthetic constructor on " + cls.getName() + " for " + key);
    }

    private static MethodHandle rmh(int idx, boolean isStatic, String owner, String name, String desc) {
        MethodHandle h = RUNTIME_HANDLES[idx];
        if (h != null) {
            return h;
        }
        h = isStatic ? bindStatic(owner, name, desc) : bindVirtual(owner, name, desc);
        RUNTIME_HANDLES[idx] = h;
        return h;
    }

    static void JsonSupportKt_json$default(Configuration p0, Json p1, ContentType p2, int p3, Object p4) {
        try {
            rmh(0, true, "io.ktor.serialization.kotlinx.json.JsonSupportKt", "json$default",
                "(Lio/ktor/serialization/Configuration;Lkotlinx/serialization/json/Json;Lio/ktor/http/ContentType;ILjava/lang/Object;)V")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static void HttpClientConfig_install$default(HttpClientConfig p0, HttpClientPlugin p1, Function1 p2, int p3, Object p4) {
        try {
            rmh(1, true, "io.ktor.client.HttpClientConfig", "install$default",
                "(Lio/ktor/client/HttpClientConfig;Lio/ktor/client/plugins/HttpClientPlugin;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)V")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Job BuildersKt_launch$default(CoroutineScope p0, CoroutineContext p1, CoroutineStart p2, Function2 p3, int p4, Object p5) {
        try {
            return (Job) rmh(2, true, "kotlinx.coroutines.BuildersKt", "launch$default",
                "(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;")
                .invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object BuildersKt_runBlockingK$default(CoroutineContext p0, Function2 p1, int p2, Object p3) {
        try {
            return rmh(3, true, "kotlinx.coroutines.BuildersKt", "runBlockingK$default",
                "(Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Ljava/lang/Object;")
                .invoke(p0, p1, p2, p3);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object HttpResponseKt_bodyAsText$default(HttpResponse p0, Charset p1, Continuation p2, int p3, Object p4) {
        try {
            return rmh(4, true, "io.ktor.client.statement.HttpResponseKt", "bodyAsText$default",
                "(Lio/ktor/client/statement/HttpResponse;Ljava/nio/charset/Charset;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Deferred BuildersKt_async$default(CoroutineScope p0, CoroutineContext p1, CoroutineStart p2, Function2 p3, int p4, Object p5) {
        try {
            return (Deferred) rmh(5, true, "kotlinx.coroutines.BuildersKt", "async$default",
                "(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Deferred;")
                .invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object DelayKt_delay_VtjQ1oo(long p0, Continuation p1) {
        try {
            return rmh(6, true, "kotlinx.coroutines.DelayKt", "delay-VtjQ1oo",
                "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;").invoke(p0, p1);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object JsonObject_get(JsonObject p0, Object p1) {
        try {
            return rmh(7, false, "kotlinx.serialization.json.JsonObject", "get",
                "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static void FormBuilder_append$default(FormBuilder p0, String p1, String p2, Headers p3, int p4, Object p5) {
        try {
            rmh(8, true, "io.ktor.client.request.forms.FormBuilder", "append$default",
                "(Lio/ktor/client/request/forms/FormBuilder;Ljava/lang/String;Ljava/lang/String;Lio/ktor/http/Headers;ILjava/lang/Object;)V")
                .invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static CompletableDeferred CompletableDeferredKt_CompletableDeferred$default(Job p0, int p1, Object p2) {
        try {
            return (CompletableDeferred) rmh(9, true, "kotlinx.coroutines.CompletableDeferredKt", "CompletableDeferred$default",
                "(Lkotlinx/coroutines/Job;ILjava/lang/Object;)Lkotlinx/coroutines/CompletableDeferred;")
                .invoke(p0, p1, p2);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object TimeoutKt_withTimeout_KLykuaI(long p0, Function2 p1, Continuation p2) {
        try {
            return rmh(10, true, "kotlinx.coroutines.TimeoutKt", "withTimeout-KLykuaI",
                "(JLkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")
                .invoke(p0, p1, p2);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static CoroutineDispatcher CoroutineDispatcher_limitedParallelism$default(CoroutineDispatcher p0, int p1, String p2, int p3, Object p4) {
        try {
            return (CoroutineDispatcher) rmh(11, true, "kotlinx.coroutines.CoroutineDispatcher", "limitedParallelism$default",
                "(Lkotlinx/coroutines/CoroutineDispatcher;ILjava/lang/String;ILjava/lang/Object;)Lkotlinx/coroutines/CoroutineDispatcher;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static SerialDescriptor SerialDescriptorsKt_buildClassSerialDescriptor$default(String p0, SerialDescriptor[] p1, Function1 p2, int p3, Object p4) {
        try {
            return (SerialDescriptor) rmh(12, true, "kotlinx.serialization.descriptors.SerialDescriptorsKt", "buildClassSerialDescriptor$default",
                "(Ljava/lang/String;[Lkotlinx/serialization/descriptors/SerialDescriptor;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Lkotlinx/serialization/descriptors/SerialDescriptor;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Mutex MutexKt_Mutex$default(boolean p0, int p1, Object p2) {
        try {
            return (Mutex) rmh(13, true, "kotlinx.coroutines.sync.MutexKt", "Mutex$default",
                "(ZILjava/lang/Object;)Lkotlinx/coroutines/sync/Mutex;").invoke(p0, p1, p2);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object KDiscordIPC_connect$default(KDiscordIPC p0, int p1, Continuation p2, int p3, Object p4) {
        try {
            return rmh(14, true, "dev.cbyrne.kdiscordipc.KDiscordIPC", "connect$default",
                "(Ldev/cbyrne/kdiscordipc/KDiscordIPC;ILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object SpscLinkedQueue_poll(SpscLinkedQueue p0) {
        try {
            return rmh(15, false, "io.netty.util.internal.shaded.org.jctools.queues.SpscLinkedQueue", "poll",
                "()Ljava/lang/Object;").invoke(p0);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static boolean SendChannel_close$default(SendChannel p0, Throwable p1, int p2, Object p3) {
        try {
            return (boolean) rmh(16, true, "kotlinx.coroutines.channels.SendChannel", "close$default",
                "(Lkotlinx/coroutines/channels/SendChannel;Ljava/lang/Throwable;ILjava/lang/Object;)Z")
                .invoke(p0, p1, p2, p3);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Channel ChannelKt_Channel$default(int p0, BufferOverflow p1, Function1 p2, int p3, Object p4) {
        try {
            return (Channel) rmh(17, true, "kotlinx.coroutines.channels.ChannelKt", "Channel$default",
                "(ILkotlinx/coroutines/channels/BufferOverflow;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Lkotlinx/coroutines/channels/Channel;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static void ReceiveChannel_cancel$default(ReceiveChannel p0, CancellationException p1, int p2, Object p3) {
        try {
            rmh(18, true, "kotlinx.coroutines.channels.ReceiveChannel", "cancel$default",
                "(Lkotlinx/coroutines/channels/ReceiveChannel;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V")
                .invoke(p0, p1, p2, p3);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object Channel_tryReceive_PtdJZtk(Channel p0) {
        try {
            return rmh(19, false, "kotlinx.coroutines.channels.Channel", "tryReceive-PtdJZtk",
                "()Ljava/lang/Object;").invoke(p0);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object ChannelResult_getOrNull_impl(Object p0) {
        try {
            return rmh(20, true, "kotlinx.coroutines.channels.ChannelResult", "getOrNull-impl",
                "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static boolean ChannelResult_isClosed_impl(Object p0) {
        try {
            return (boolean) rmh(21, true, "kotlinx.coroutines.channels.ChannelResult", "isClosed-impl",
                "(Ljava/lang/Object;)Z").invoke(p0);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Throwable ChannelResult_exceptionOrNull_impl(Object p0) {
        try {
            return (Throwable) rmh(22, true, "kotlinx.coroutines.channels.ChannelResult", "exceptionOrNull-impl",
                "(Ljava/lang/Object;)Ljava/lang/Throwable;").invoke(p0);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object ByteReadChannelOperationsKt_readFully$default(ByteReadChannel p0, byte[] p1, int p2, int p3, Continuation p4, int p5, Object p6) {
        try {
            return rmh(23, true, "io.ktor.utils.io.ByteReadChannelOperationsKt", "readFully$default",
                "(Lio/ktor/utils/io/ByteReadChannel;[BIILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;")
                .invoke(p0, p1, p2, p3, p4, p5, p6);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object ByteReadChannelOperationsKt_readAvailable$default(ByteReadChannel p0, byte[] p1, int p2, int p3, Continuation p4, int p5, Object p6) {
        try {
            return rmh(24, true, "io.ktor.utils.io.ByteReadChannelOperationsKt", "readAvailable$default",
                "(Lio/ktor/utils/io/ByteReadChannel;[BIILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;")
                .invoke(p0, p1, p2, p3, p4, p5, p6);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static Object Channel_trySend_JP2dKIU(Channel p0, Object p1) {
        try {
            return rmh(25, false, "kotlinx.coroutines.channels.Channel", "trySend-JP2dKIU",
                "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1);
        } catch (Throwable t) {
            throw rethrow(t);
        }
    }

    static long super_PointerInputModifierNode_getTouchBoundsExpansion_RZrCHBk(PointerInputModifierNode p0) {
        return (Long) invokeSpecialDynamic("androidx.compose.ui.node.PointerInputModifierNode", "getTouchBoundsExpansion-RZrCHBk", "()J", p0);
    }

    static long super_PlatformContext_convertLocalToScreenPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertLocalToScreenPosition-MK-Hz9U", "(J)J", p0, p1);
    }

    static long super_PlatformContext_convertLocalToWindowPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertLocalToWindowPosition-MK-Hz9U", "(J)J", p0, p1);
    }

    static long super_PlatformContext_convertScreenToLocalPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertScreenToLocalPosition-MK-Hz9U", "(J)J", p0, p1);
    }

    static long super_PlatformContext_convertWindowToLocalPosition_MK_Hz9U(PlatformContext p0, long p1) {
        return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertWindowToLocalPosition-MK-Hz9U", "(J)J", p0, p1);
    }

    static long super_WindowInfo_getContainerDpSize_MYxV2XQ(WindowInfo p0) {
        return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.WindowInfo", "getContainerDpSize-MYxV2XQ", "()J", p0);
    }

    static void super_Canvas_clipRect_mtrdD_E(Canvas p0, Rect p1, int p2) {
        invokeSpecialDynamic("androidx.compose.ui.graphics.Canvas", "clipRect-mtrdD-E", "(Landroidx/compose/ui/geometry/Rect;I)V", p0, p1, p2);
    }

    static long super_NestedScrollConnection_onPreScroll_OzD1aCk(NestedScrollConnection p0, long p1, int p2) {
        return (Long) invokeSpecialDynamic("androidx.compose.ui.input.nestedscroll.NestedScrollConnection", "onPreScroll-OzD1aCk", "(JI)J", p0, p1, p2);
    }

    static Object super_NestedScrollConnection_onPreFling_QWom1Mo(NestedScrollConnection p0, long p1, Continuation p2) {
        return invokeSpecialDynamic("androidx.compose.ui.input.nestedscroll.NestedScrollConnection", "onPreFling-QWom1Mo", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", p0, p1, p2);
    }
}
