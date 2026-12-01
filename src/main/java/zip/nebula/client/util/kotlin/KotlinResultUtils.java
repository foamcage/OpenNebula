package zip.nebula.client.util.kotlin;

import kotlin.ResultKt;
import kotlin.sequences.Sequence;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
/**
 * Clean Java helpers for {@code kotlin.Result}, {@code Sequence} iteration, and unchecked throw bridging.
 */
public final class KotlinResultUtils {
    private KotlinResultUtils() {}

    public static Object of(Object value) {
        return KotlinReflectBridge.Result_constructor_impl(value);
    }

    public static Object failure(Throwable error) {
        return KotlinReflectBridge.Result_constructor_impl(ResultKt.createFailure(error));
    }

    public static boolean isFailure(Object result) {
        return KotlinStdlib.resultIsFailure(result);
    }

    public static boolean isSuccess(Object result) {
        return !KotlinStdlib.resultIsFailure(result);
    }

    public static Throwable exceptionOrNull(Object result) {
        return KotlinReflectBridge.Result_exceptionOrNull_impl(result);
    }

    @SuppressWarnings("unchecked")
    public static <T> T getOrDefault(Object result, T fallback) {
        return isFailure(result) ? fallback : (T) result;
    }

    public static <T> Iterable<T> iterable(Sequence<T> sequence) {
        return sequence::iterator;
    }

    @SuppressWarnings("unchecked")
    public static <E extends Throwable> RuntimeException sneakyThrow(Throwable error) throws E {
        throw (E) error;
    }
}
