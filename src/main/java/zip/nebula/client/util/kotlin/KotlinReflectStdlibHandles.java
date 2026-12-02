package zip.nebula.client.util.kotlin;

import java.io.File;
import java.lang.invoke.MethodHandle;
import java.nio.charset.Charset;
import java.util.List;
import kotlin.Result;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.text.HexFormat;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.time.Duration;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;

final class KotlinReflectStdlibHandles {
    private static final MethodHandle[] STDLIB_HANDLES = new MethodHandle[54];

    private KotlinReflectStdlibHandles() {
    }

    private static MethodHandle smh(int idx, boolean isStatic, String owner, String name, String desc) {
        MethodHandle h = STDLIB_HANDLES[idx];
        if (h != null) {
            return h;
        }
        h = isStatic
            ? KotlinReflectHandles.bindStatic(owner, name, desc)
            : KotlinReflectHandles.bindVirtual(owner, name, desc);
        STDLIB_HANDLES[idx] = h;
        return h;
    }

    static boolean StringsKt_startsWith$default(String p0, String p1, boolean p2, int p3, Object p4) {
        try {
            return (boolean) smh(0, true, "kotlin.text.StringsKt", "startsWith$default",
                "(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String StringsKt_replace$default(String p0, String p1, String p2, boolean p3, int p4, Object p5) {
        try {
            return (String) smh(1, true, "kotlin.text.StringsKt", "replace$default",
                "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_toLong_impl(long p0, DurationUnit p1) {
        try {
            return (long) smh(2, true, "kotlin.time.Duration", "toLong-impl",
                "(JLkotlin/time/DurationUnit;)J").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String ArraysKt_joinToString$default(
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
        try {
            return (String) smh(3, true, "kotlin.collections.ArraysKt", "joinToString$default",
                "([BLjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String HexExtensionsKt_toHexString$default(int p0, HexFormat p1, int p2, Object p3) {
        try {
            return (String) smh(4, true, "kotlin.text.HexExtensionsKt", "toHexString$default",
                "(ILkotlin/text/HexFormat;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static Object Result_unbox_impl(Result p0) {
        try {
            return smh(5, false, "kotlin.Result", "unbox-impl", "()Ljava/lang/Object;").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static boolean Result_isSuccess_impl(Object p0) {
        try {
            return (boolean) smh(6, true, "kotlin.Result", "isSuccess-impl", "(Ljava/lang/Object;)Z").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static Throwable Result_exceptionOrNull_impl(Object p0) {
        try {
            return (Throwable) smh(7, true, "kotlin.Result", "exceptionOrNull-impl",
                "(Ljava/lang/Object;)Ljava/lang/Throwable;").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static Instant Instant_minus_LRDsOJo(Instant p0, long p1) {
        try {
            return (Instant) smh(8, false, "kotlin.time.Instant", "minus-LRDsOJo",
                "(J)Lkotlin/time/Instant;").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String SequencesKt_joinToString$default(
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
        try {
            return (String) smh(9, true, "kotlin.sequences.SequencesKt", "joinToString$default",
                "(Lkotlin/sequences/Sequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static Object Result_constructor_impl(Object p0) {
        try {
            return smh(10, true, "kotlin.Result", "constructor-impl",
                "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static void ArraysKt_fill$default(Object[] p0, Object p1, int p2, int p3, int p4, Object p5) {
        try {
            smh(11, true, "kotlin.collections.ArraysKt", "fill$default",
                "([Ljava/lang/Object;Ljava/lang/Object;IIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static int[] ArraysKt_copyInto$default(int[] p0, int[] p1, int p2, int p3, int p4, int p5, Object p6) {
        try {
            return (int[]) smh(12, true, "kotlin.collections.ArraysKt", "copyInto$default",
                "([I[IIIIILjava/lang/Object;)[I").invoke(p0, p1, p2, p3, p4, p5, p6);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static void ArraysKt_fill$default_2(int[] p0, int p1, int p2, int p3, int p4, Object p5) {
        try {
            smh(13, true, "kotlin.collections.ArraysKt", "fill$default",
                "([IIIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static MatchResult Regex_find$default(Regex p0, CharSequence p1, int p2, int p3, Object p4) {
        try {
            return (MatchResult) smh(14, true, "kotlin.text.Regex", "find$default",
                "(Lkotlin/text/Regex;Ljava/lang/CharSequence;IILjava/lang/Object;)Lkotlin/text/MatchResult;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String StringsKt_substringBefore$default(String p0, String p1, String p2, int p3, Object p4) {
        try {
            return (String) smh(15, true, "kotlin.text.StringsKt", "substringBefore$default",
                "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static List StringsKt_split$default_2(CharSequence p0, char[] p1, boolean p2, int p3, int p4, Object p5) {
        try {
            return (List) smh(16, true, "kotlin.text.StringsKt", "split$default",
                "(Ljava/lang/CharSequence;[CZIILjava/lang/Object;)Ljava/util/List;")
                .invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String StringsKt_substringBefore$default_2(String p0, char p1, String p2, int p3, Object p4) {
        try {
            return (String) smh(17, true, "kotlin.text.StringsKt", "substringBefore$default",
                "(Ljava/lang/String;CLjava/lang/String;ILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static boolean StringsKt_equals$default(String p0, String p1, boolean p2, int p3, Object p4) {
        try {
            return (boolean) smh(18, true, "kotlin.text.StringsKt", "equals$default",
                "(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static List FilesKt_readLines$default(File p0, Charset p1, int p2, Object p3) {
        try {
            return (List) smh(19, true, "kotlin.io.FilesKt", "readLines$default",
                "(Ljava/io/File;Ljava/nio/charset/Charset;ILjava/lang/Object;)Ljava/util/List;")
                .invoke(p0, p1, p2, p3);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_unaryMinus_UwyO8pc(long p0) {
        try {
            return (long) smh(20, true, "kotlin.time.Duration", "unaryMinus-UwyO8pc", "(J)J").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String ArraysKt_joinToString$default_2(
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
        try {
            return (String) smh(21, true, "kotlin.collections.ArraysKt", "joinToString$default",
                "([Ljava/lang/Object;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_getInWholeMinutes_impl(long p0) {
        try {
            return (long) smh(22, true, "kotlin.time.Duration", "getInWholeMinutes-impl", "(J)J").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static boolean Duration_isPositive_impl(long p0) {
        try {
            return (boolean) smh(23, true, "kotlin.time.Duration", "isPositive-impl", "(J)Z").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(long p0, long p1) {
        try {
            return (long) smh(24, true, "kotlin.time.TimeSource$Monotonic$ValueTimeMark", "plus-LRDsOJo", "(JJ)J").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long TimeSource$Monotonic$ValueTimeMark_minus_LRDsOJo(long p0, long p1) {
        try {
            return (long) smh(25, true, "kotlin.time.TimeSource$Monotonic$ValueTimeMark", "minus-LRDsOJo", "(JJ)J").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_times_UwyO8pc(long p0, double p1) {
        try {
            return (long) smh(26, true, "kotlin.time.Duration", "times-UwyO8pc", "(JD)J").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static void ArraysKt_fill$default_3(long[] p0, long p1, int p2, int p3, int p4, Object p5) {
        try {
            smh(27, true, "kotlin.collections.ArraysKt", "fill$default", "([JJIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String ArraysKt_joinToString$default_3(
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
        try {
            return (String) smh(28, true, "kotlin.collections.ArraysKt", "joinToString$default",
                "([ILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_getInWholeNanoseconds_impl(long p0) {
        try {
            return (long) smh(29, true, "kotlin.time.Duration", "getInWholeNanoseconds-impl", "(J)J").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static Duration Duration$Companion_parseOrNull_FghU774(Duration.Companion p0, String p1) {
        try {
            return (Duration) smh(30, false, "kotlin.time.Duration$Companion", "parseOrNull-FghU774",
                "(Ljava/lang/String;)Lkotlin/time/Duration;").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static int StringsKt_indexOf$default(CharSequence p0, char p1, int p2, boolean p3, int p4, Object p5) {
        try {
            return (int) smh(31, true, "kotlin.text.StringsKt", "indexOf$default",
                "(Ljava/lang/CharSequence;CIZILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_times_UwyO8pc_2(long p0, int p1) {
        try {
            return (long) smh(32, true, "kotlin.time.Duration", "times-UwyO8pc", "(JI)J").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static int StringsKt_indexOf$default_2(CharSequence p0, String p1, int p2, boolean p3, int p4, Object p5) {
        try {
            return (int) smh(33, true, "kotlin.text.StringsKt", "indexOf$default",
                "(Ljava/lang/CharSequence;Ljava/lang/String;IZILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static Thread ThreadsKt_thread$default(
        boolean p0,
        boolean p1,
        ClassLoader p2,
        String p3,
        int p4,
        Function0 p5,
        int p6,
        Object p7
    ) {
        try {
            return (Thread) smh(34, true, "kotlin.concurrent.ThreadsKt", "thread$default",
                "(ZZLjava/lang/ClassLoader;Ljava/lang/String;ILkotlin/jvm/functions/Function0;ILjava/lang/Object;)Ljava/lang/Thread;")
                .invoke(p0, p1, p2, p3, p4, p5, p6, p7);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static boolean StringsKt_startsWith$default_2(CharSequence p0, char p1, boolean p2, int p3, Object p4) {
        try {
            return (boolean) smh(35, true, "kotlin.text.StringsKt", "startsWith$default",
                "(Ljava/lang/CharSequence;CZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static Sequence Regex_findAll$default(Regex p0, CharSequence p1, int p2, int p3, Object p4) {
        try {
            return (Sequence) smh(36, true, "kotlin.text.Regex", "findAll$default",
                "(Lkotlin/text/Regex;Ljava/lang/CharSequence;IILjava/lang/Object;)Lkotlin/sequences/Sequence;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String Duration_toString_impl_2(long p0, DurationUnit p1, int p2) {
        try {
            return (String) smh(37, true, "kotlin.time.Duration", "toString-impl",
                "(JLkotlin/time/DurationUnit;I)Ljava/lang/String;").invoke(p0, p1, p2);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static String StringsKt_substringAfterLast$default_2(String p0, char p1, String p2, int p3, Object p4) {
        try {
            return (String) smh(38, true, "kotlin.text.StringsKt", "substringAfterLast$default",
                "(Ljava/lang/String;CLjava/lang/String;ILjava/lang/Object;)Ljava/lang/String;")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static int Duration_hashCode_impl(long p0) {
        try {
            return (int) smh(39, true, "kotlin.time.Duration", "hashCode-impl", "(J)I").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static void FilesKt_appendText$default(File p0, String p1, Charset p2, int p3, Object p4) {
        try {
            smh(40, true, "kotlin.io.FilesKt", "appendText$default",
                "(Ljava/io/File;Ljava/lang/String;Ljava/nio/charset/Charset;ILjava/lang/Object;)V")
                .invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static void ArraysKt_fill$default_5(double[] p0, double p1, int p2, int p3, int p4, Object p5) {
        try {
            smh(41, true, "kotlin.collections.ArraysKt", "fill$default", "([DDIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static void ArraysKt_fill$default_6(boolean[] p0, boolean p1, int p2, int p3, int p4, Object p5) {
        try {
            smh(42, true, "kotlin.collections.ArraysKt", "fill$default", "([ZZIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static double Duration_div_LRDsOJo(long p0, long p1) {
        try {
            return (double) smh(43, true, "kotlin.time.Duration", "div-LRDsOJo", "(JJ)D").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static float[] ArraysKt_copyInto$default_2(float[] p0, float[] p1, int p2, int p3, int p4, int p5, Object p6) {
        try {
            return (float[]) smh(44, true, "kotlin.collections.ArraysKt", "copyInto$default",
                "([F[FIIIILjava/lang/Object;)[F").invoke(p0, p1, p2, p3, p4, p5, p6);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_getAbsoluteValue_UwyO8pc(long p0) {
        try {
            return (long) smh(45, true, "kotlin.time.Duration", "getAbsoluteValue-UwyO8pc", "(J)J").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static void ArraysKt_fill$default_7(float[] p0, float p1, int p2, int p3, int p4, Object p5) {
        try {
            smh(46, true, "kotlin.collections.ArraysKt", "fill$default", "([FFIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static int StringsKt_lastIndexOf$default(CharSequence p0, String p1, int p2, boolean p3, int p4, Object p5) {
        try {
            return (int) smh(47, true, "kotlin.text.StringsKt", "lastIndexOf$default",
                "(Ljava/lang/CharSequence;Ljava/lang/String;IZILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long TimeSource$Monotonic$ValueTimeMark_minus_6eNON_k(long p0, long p1) {
        try {
            return (long) smh(48, true, "kotlin.time.TimeSource$Monotonic$ValueTimeMark", "minus-6eNON_k", "(JJ)J").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static boolean StringsKt_startsWith$default_3(CharSequence p0, CharSequence p1, boolean p2, int p3, Object p4) {
        try {
            return (boolean) smh(49, true, "kotlin.text.StringsKt", "startsWith$default",
                "(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static long Duration_div_UwyO8pc(long p0, int p1) {
        try {
            return (long) smh(50, true, "kotlin.time.Duration", "div-UwyO8pc", "(JI)J").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static boolean StringsKt_endsWith$default_2(CharSequence p0, char p1, boolean p2, int p3, Object p4) {
        try {
            return (boolean) smh(51, true, "kotlin.text.StringsKt", "endsWith$default",
                "(Ljava/lang/CharSequence;CZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static int Duration_toInt_impl(long p0, DurationUnit p1) {
        try {
            return (int) smh(52, true, "kotlin.time.Duration", "toInt-impl",
                "(JLkotlin/time/DurationUnit;)I").invoke(p0, p1);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }

    static int Duration_getNanosecondsComponent_impl(long p0) {
        try {
            return (int) smh(53, true, "kotlin.time.Duration", "getNanosecondsComponent-impl", "(J)I").invoke(p0);
        } catch (Throwable t) {
            throw KotlinReflectHandles.rethrow(t);
        }
    }
}
