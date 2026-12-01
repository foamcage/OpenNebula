package zip.nebula.client.util.kotlin;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.SnapshotMutationPolicy;
import androidx.compose.runtime.SnapshotStateKt;
import java.util.function.Supplier;

/**
 * Clean Java helpers for Jetpack Compose runtime state creation and slot-table memoization.
 */
public final class ComposeStateUtils {
    private ComposeStateUtils() {}

    public static <T> MutableState<T> mutableStateOf(T value) {
        return SnapshotStateKt.mutableStateOf(value, SnapshotStateKt.structuralEqualityPolicy());
    }

    public static <T> MutableState<T> mutableStateOf(T value, SnapshotMutationPolicy<T> policy) {
        return SnapshotStateKt.mutableStateOf(value, policy);
    }

    /**
     * Remembers a lazily initialized value in the Compose slot table without keys.
     */
    @SuppressWarnings("unchecked")
    public static <T> T remember(Composer composer, Supplier<T> factory) {
        Object cached = composer.rememberedValue();
        if (cached == Composer.Companion.getEmpty()) {
            T created = factory.get();
            composer.updateRememberedValue(created);
            return created;
        }
        return (T) cached;
    }

    /**
     * Remembers a lazily initialized value in the Compose slot table, recomputing when
     * {@code invalidated} is {@code true} (e.g. {@code composer.changed(key)}).
     */
    @SuppressWarnings("unchecked")
    public static <T> T remember(Composer composer, boolean invalidated, Supplier<T> factory) {
        Object cached = composer.rememberedValue();
        if (invalidated || cached == Composer.Companion.getEmpty()) {
            T created = factory.get();
            composer.updateRememberedValue(created);
            return created;
        }
        return (T) cached;
    }

    public static <T> MutableState<T> rememberMutableState(Composer composer, T initialValue) {
        return remember(composer, () -> mutableStateOf(initialValue));
    }

    public static MutableIntState rememberMutableIntState(Composer composer, int initialValue) {
        return remember(composer, () -> SnapshotIntStateKt.mutableIntStateOf(initialValue));
    }

    public static MutableFloatState rememberMutableFloatState(Composer composer, float initialValue) {
        return remember(composer, () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(initialValue));
    }

    public static MutableLongState rememberMutableLongState(Composer composer, long initialValue) {
        return remember(composer, () -> SnapshotLongStateKt.mutableLongStateOf(initialValue));
    }
}
