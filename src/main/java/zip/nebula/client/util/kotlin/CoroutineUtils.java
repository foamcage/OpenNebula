package zip.nebula.client.util.kotlin;

import java.util.concurrent.CancellationException;
import kotlin.coroutines.CoroutineContext;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CompletableJob;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.Job;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
/**
 * Clean Java helpers for {@code kotlinx.coroutines} job creation, launching, and cancellation.
 */
public final class CoroutineUtils {
    private CoroutineUtils() {}

    public static CompletableJob supervisorJob() {
        return KotlinStdlib.supervisorJob(null, 1);
    }

    public static CompletableJob supervisorJob(Job parent) {
        return kotlinx.coroutines.SupervisorKt.SupervisorJob(parent);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Job launch(CoroutineScope scope, Function2 block) {
        return KotlinReflectBridge.BuildersKt_launch$default(scope, null, null, block, 3, null);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Job launch(CoroutineScope scope, CoroutineContext context, Function2 block) {
        return KotlinReflectBridge.BuildersKt_launch$default(scope, context, null, block, 2, null);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Job launch(CoroutineScope scope, CoroutineContext context, CoroutineStart start, Function2 block) {
        return BuildersKt.launch(scope, context, start, block);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Deferred async(CoroutineScope scope, Function2 block) {
        return KotlinReflectBridge.BuildersKt_async$default(scope, null, null, block, 3, null);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Deferred async(CoroutineScope scope, CoroutineContext context, Function2 block) {
        return KotlinReflectBridge.BuildersKt_async$default(scope, context, null, block, 2, null);
    }

    public static void cancel(CoroutineScope scope) {
        KotlinStdlib.cancelScope(scope, null, 1);
    }

    public static void cancel(CoroutineScope scope, CancellationException cause) {
        kotlinx.coroutines.CoroutineScopeKt.cancel(scope, cause);
    }

    public static void cancel(CoroutineContext context) {
        KotlinStdlib.cancelContext(context, null, 1);
    }
}
