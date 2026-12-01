package zip.nebula.client.util.kotlin;

import kotlin.jvm.functions.Function1;
import kotlin.text.MatchResult;
import kotlin.text.Regex;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
/**
 * Clean Java helpers for Kotlin string, regex, and {@code joinToString} default-argument utilities.
 */
public final class KotlinStringUtils {
    private KotlinStringUtils() {}

    public static boolean startsWith(String value, String prefix, boolean ignoreCase) {
        return kotlin.text.StringsKt.startsWith(value, prefix, ignoreCase);
    }

    public static boolean endsWith(String value, String suffix, boolean ignoreCase) {
        return kotlin.text.StringsKt.endsWith(value, suffix, ignoreCase);
    }

    public static boolean contains(CharSequence value, CharSequence other, boolean ignoreCase) {
        return kotlin.text.StringsKt.contains(value, other, ignoreCase);
    }

    public static String replace(String value, String oldValue, String newValue, boolean ignoreCase) {
        return kotlin.text.StringsKt.replace(value, oldValue, newValue, ignoreCase);
    }

    public static String substringBefore(String value, String delimiter) {
        return kotlin.text.StringsKt.substringBefore(value, delimiter, value);
    }

    public static String substringBefore(String value, char delimiter) {
        return kotlin.text.StringsKt.substringBefore(value, delimiter, value);
    }

    public static String substringAfter(String value, String delimiter) {
        return kotlin.text.StringsKt.substringAfter(value, delimiter, value);
    }

    public static String substringAfter(String value, char delimiter) {
        return kotlin.text.StringsKt.substringAfter(value, delimiter, value);
    }

    public static String substringBeforeLast(String value, char delimiter) {
        return kotlin.text.StringsKt.substringBeforeLast(value, delimiter, value);
    }

    public static String substringBeforeLast(String value, String delimiter) {
        return kotlin.text.StringsKt.substringBeforeLast(value, delimiter, value);
    }

    public static String substringAfterLast(String value, String delimiter) {
        return kotlin.text.StringsKt.substringAfterLast(value, delimiter, value);
    }

    public static String substringAfterLast(String value, char delimiter) {
        return kotlin.text.StringsKt.substringAfterLast(value, delimiter, value);
    }

    public static MatchResult regexFind(Regex regex, CharSequence input) {
        return KotlinReflectBridge.Regex_find$default(regex, input, 0, 2, null);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static String joinToString(Iterable<?> items, CharSequence separator) {
        return KotlinStdlib.joinToString(items, separator, null, null, 0, null, null, 62);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static String joinToString(Iterable<?> items, CharSequence separator, Function1 transform) {
        return KotlinStdlib.joinToString(items, separator, null, null, 0, null, transform, 30);
    }
}
