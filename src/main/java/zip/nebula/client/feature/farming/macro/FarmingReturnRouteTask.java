package zip.nebula.client.feature.farming.macro;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.routes.engine.RunRouteAction;

public final class FarmingReturnRouteTask implements MacroTravelTask {
    private final RunRouteAction routeAction = new RunRouteAction(FarmingMacroFeature.INSTANCE.getTargetLocation());
    private boolean cancelled;

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void start(Function0 onSuccess, Function1 onFailure) {
        this.routeAction.start((Function0) () -> this.awaitOverlayReady(onFailure, onSuccess), onFailure);
    }

    @Override
    public void cancel() {
        this.cancelled = true;
        this.routeAction.cancel();
    }

    private static boolean isOverlayReady() {
        return (Boolean) FarmingMacroFeature.INSTANCE.getOverlayHud().getPredicate().invoke();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Unit notifyTimeout(Function1 onFailure) {
        if (!this.cancelled) {
            onFailure.invoke("Unable to find your farms");
        }
        return Unit.INSTANCE;
    }

    @SuppressWarnings("rawtypes")
    private Unit notifyReady(Function0 onSuccess) {
        if (!this.cancelled) {
            onSuccess.invoke();
        }
        return Unit.INSTANCE;
    }

    @SuppressWarnings("rawtypes")
    private Unit awaitOverlayReady(Function1 onFailure, Function0 onSuccess) {
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            (Function0) FarmingReturnRouteTask::isOverlayReady,
            DurationKt.toDuration(30, DurationUnit.SECONDS),
            (Function0) () -> this.notifyTimeout(onFailure),
            (Function0) () -> this.notifyReady(onSuccess)
        );
        return Unit.INSTANCE;
    }
}
