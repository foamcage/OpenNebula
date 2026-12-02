package zip.nebula.client.feature.farming;

import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.farming.visitor.VisitorRewardModel;
import zip.nebula.client.feature.farming.visitor.VisitorServiceApproachHelper;
import zip.nebula.client.feature.farming.visitor.VisitorServiceWorkflowHelper;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class VisitorServiceTask extends SubTaskBase {
    public static final VisitorServiceTask INSTANCE = new VisitorServiceTask();
    public static final List items;
    public static VisitorServiceTask.VisitorSettings visitorSettings;
    public static VisitorServiceTask.Status currentStatus = VisitorServiceTask.Status.NONE;
    public static CooldownTimer context = new CooldownTimer(DurationKt.toDuration(450, DurationUnit.MILLISECONDS));
    public static VisitorRewardModel visitorRewardModel;
    public static VisitorRewardModel.Item contextPrimary;
    public static boolean ENABLED;
    public static final CooldownTimer contextSecondary = new CooldownTimer(DurationKt.toDuration(450, DurationUnit.MILLISECONDS));
    public static boolean enabled;
    public static boolean ENABLED_PRIMARY;
    public static final CooldownTimer contextFallback = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.MINUTES));

    static {
        SubTaskBase[] listeners = new SubTaskBase[]{
            BazaarAutomationManager.INSTANCE,
            BazaarInstantSeller.INSTANCE,
            PersonalCompactorManager.INSTANCE
        };
        items = CollectionsKt.listOf(listeners);
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        this.setRunning(false);
        visitorSettings = null;
        this.applyStatus(VisitorServiceTask.Status.NONE);
        visitorRewardModel = null;
        contextPrimary = null;
        ENABLED = false;
        enabled = false;
        ENABLED_PRIMARY = false;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
        super.stopTask();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.executeNativeUnit((Unit) obj, (VisitorServiceTask.VisitorSettings) obj2);
    }

    @Override
    public List getActiveListeners() {
        return items;
    }

    public void executeNativeUnit(Unit unit, VisitorServiceTask.VisitorSettings visitorSettings2) {
        this.stopIfRunning();
        visitorSettings = visitorSettings2;
        this.setRunning(true);
        contextFallback.reset();
        visitorRewardModel = null;
        contextPrimary = null;
        ENABLED = false;
        ENABLED_PRIMARY = false;
        enabled = false;
        VisitorServiceTask.Status startStatus = VisitorServiceWorkflowHelper.buildAutoSellSources().isEmpty()
            ? VisitorServiceWorkflowHelper.resolveOpenOrTeleportStatus()
            : VisitorServiceTask.Status.SELL;
        this.applyStatus(startStatus);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        VisitorServiceWorkflowHelper.onTickStart(this);
    }

    public final VisitorRewardModel getVisitorRewardModel() {
        return visitorRewardModel;
    }

    public final String getLabel() {
        return NebulaRuntime.resolveTextAlt(currentStatus.name());
    }

    public void applyStatus(VisitorServiceTask.Status status) {
        NebulaChatLogger.logText(VisitorsMacroFeature.INSTANCE.getMacroName(), currentStatus + " -> " + status);
        currentStatus = status;
        context.reset();
    }

    public void applyLabel(String str) {
        NebulaChatLogger.processTextAlternate(VisitorsMacroFeature.INSTANCE.getMacroName(), str);
        if (visitorSettings != null) {
            Function0 callback = visitorSettings.getCallback();
            if (callback != null) {
                callback.invoke();
            }
        }
        this.stopTask();
    }

    public void applyLabelPrimary(String str) {
        NebulaChatLogger.processTextSecondary(VisitorsMacroFeature.INSTANCE.getMacroName(), str);
        if (visitorSettings != null) {
            Function0 failCallback = visitorSettings.getFailCallback();
            if (failCallback != null) {
                failCallback.invoke();
            }
        }
        this.stopTask();
    }

    public static void processVisitorServiceTask(VisitorServiceTask visitorServiceTask, String str, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = "Completed serving all visitors";
        }
        visitorServiceTask.applyLabel(str);
    }

    public static final void processVisitorServiceTask(VisitorServiceTask visitorServiceTask, String str) {
        visitorServiceTask.applyLabelPrimary(str);
    }

    public static final void processVisitorServiceTaskAlt(VisitorServiceTask visitorServiceTask, VisitorServiceTask.Status status) {
        visitorServiceTask.applyStatus(status);
    }

    public static final void setENABLED_PRIMARY(boolean flag) {
        ENABLED_PRIMARY = flag;
    }

    public static final VisitorServiceTask.Status getStatus() {
        return VisitorServiceTask.Status.OPEN_VISITOR;
    }

    public static final VisitorServiceTask.Status getStatusSecondary() {
        return VisitorServiceTask.Status.COMPLETE;
    }

    public static final void updateStateNext() {
        INSTANCE.applyStatus(VisitorServiceWorkflowHelper.resolveOpenOrTeleportStatus());
    }

    public static final Unit onBazaarFailureReason(BazaarFailureReason bazaarFailureReason) {
        INSTANCE.applyStatus(VisitorServiceWorkflowHelper.resolveOpenOrTeleportStatus());
        return Unit.INSTANCE;
    }

    public static final void handleSuccessfullyBought() {
        NebulaChatLogger.processText(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Successfully bought " + contextPrimary.getName()
        );
        contextPrimary = null;
        INSTANCE.applyStatus(VisitorServiceTask.Status.BUY_ITEMS);
        context.reset();
    }

    public static final Unit onBazaarFailureReasonPrimary(BazaarFailureReason bazaarFailureReason) {
        NebulaChatLogger.processTextSecondary(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Failed to buy " + contextPrimary.getName() + ": " + NebulaRuntime.resolveTextAlt(bazaarFailureReason.name())
        );
        if (bazaarFailureReason == BazaarFailureReason.INSUFFICIENT_COINS) {
            contextPrimary = null;
            INSTANCE.applyStatus(VisitorServiceTask.Status.IGNORE_VISITOR);
        } else {
            VisitorServiceTask.Status fallbackStatus = ENABLED
                ? VisitorServiceTask.Status.ENABLE_COMPACTORS
                : VisitorServiceTask.Status.COMPLETE;
            INSTANCE.applyStatus(fallbackStatus);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onEnabled(boolean flag, Function0 action) {
        ENABLED = !flag;
        INSTANCE.applyStatus((VisitorServiceTask.Status) action.invoke());
        return Unit.INSTANCE;
    }

    public static final boolean matchesEntity(LivingEntity livingEntity, Entity entity) {
        return Objects.equals(entity.asLivingEntity(), livingEntity);
    }

    public static final void processEntity(LivingEntity livingEntity) {
        VisitorServiceApproachHelper.attackVisitorEntity(INSTANCE, livingEntity);
    }

    public static enum Status {
        NONE,
        SELL,
        TELEPORT_BARN,
        WAITING_FOR_TP,
        DISABLE_COMPACTORS,
        OPEN_VISITOR,
        WAIT_FOR_GUI,
        FETCH_PRICES,
        WAIT_FOR_PRICES,
        BUY_ITEMS,
        ACCEPT_VISITOR,
        REFUSE_VISITOR,
        IGNORE_VISITOR,
        ENABLE_COMPACTORS,
        COMPLETE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class PriceFetchTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object coroutineSlot;
        public int label;
        public Object receiver;

        public PriceFetchTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object outcome;
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                Object rawResult;
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        long timeout = DurationKt.toDuration(20, DurationUnit.SECONDS);
                        Function2 asyncTask = new VisitorServiceTask.PriceFetchTask.AsyncTask(null);
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.coroutineSlot = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        rawResult = KotlinReflectBridge.TimeoutKt_withTimeout_KLykuaI(timeout, asyncTask, this);
                        if (rawResult == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> {
                        ResultKt.throwOnFailure(obj);
                        rawResult = obj;
                    }
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                outcome = KotlinResultUtils.of(Boolean.valueOf((Boolean) rawResult));
            } catch (Throwable ex) {
                outcome = KotlinResultUtils.of(ResultKt.createFailure(ex));
            }

            Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
            boolean success;
            if (failure == null) {
                success = (Boolean) outcome;
            } else {
                NebulaChatLogger.processTextSecondary(
                    VisitorsMacroFeature.INSTANCE.getMacroName(),
                    "Price fetch timed out or failed: " + failure.getMessage()
                );
                success = false;
            }
            NebulaRuntime.processCompletionCallbackSecondary(() -> VisitorServiceTask.PriceFetchTask.processEnabled(success));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            VisitorServiceTask.PriceFetchTask priceFetchTask = new VisitorServiceTask.PriceFetchTask(continuation);
            priceFetchTask.receiver = obj;
            return priceFetchTask;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((VisitorServiceTask.PriceFetchTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processEnabled(boolean flag) {
            VisitorServiceTask.setENABLED_PRIMARY(false);
            if (!flag) {
                NebulaChatLogger.processTextSecondary(
                    VisitorsMacroFeature.INSTANCE.getMacroName(),
                    "Failed to fetch prices for " + VisitorServiceTask.INSTANCE.getVisitorRewardModel().getName()
                );
                VisitorServiceTask.processVisitorServiceTaskAlt(
                    VisitorServiceTask.INSTANCE,
                    VisitorServiceTask.Status.IGNORE_VISITOR
                );
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;

            public AsyncTask(Continuation continuation) {
                super(2, continuation);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item;
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        VisitorRewardModel model = VisitorServiceTask.INSTANCE.getVisitorRewardModel();
                        this.label = 1;
                        item = VisitorMenuParser.INSTANCE.computeNativeVisitorRewardModel(model, this);
                        if (item == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> {
                        ResultKt.throwOnFailure(obj);
                        item = obj;
                    }
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return item;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new VisitorServiceTask.PriceFetchTask.AsyncTask(continuation);
            }

            public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((VisitorServiceTask.PriceFetchTask.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class VisitorSettings {
        public final boolean sellItemsFirst;
        public final Function0 callback;
        public final Function0 failCallback;

        public VisitorSettings() {
            this(false, null, null, 7, null);
        }

        public VisitorSettings(boolean sellItemsFirst2, Function0 callback2, Function0 failCallback2) {
            this.sellItemsFirst = sellItemsFirst2;
            this.callback = callback2;
            this.failCallback = failCallback2;
        }

        public VisitorSettings(boolean flag, Function0 action, Function0 action2, int idx, DefaultConstructorMarker defaultMarker) {
            if ((idx & 1) != 0) {
                flag = true;
            }
            if ((idx & 2) != 0) {
                action = null;
            }
            if ((idx & 4) != 0) {
                action2 = null;
            }
            this.sellItemsFirst = flag;
            this.callback = action;
            this.failCallback = action2;
        }

        public final boolean isSellItemsFirst() {
            return this.sellItemsFirst;
        }

        public final Function0 getCallback() {
            return this.callback;
        }

        public final Function0 getFailCallback() {
            return this.failCallback;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof VisitorServiceTask.VisitorSettings otherSettings)) {
                return false;
            }
            return this.sellItemsFirst == otherSettings.sellItemsFirst
                && Objects.equals(this.callback, otherSettings.callback)
                && Objects.equals(this.failCallback, otherSettings.failCallback);
        }

        @Override
        public int hashCode() {
            int hash = Boolean.hashCode(this.sellItemsFirst);
            hash = hash * 31 + (this.callback == null ? 0 : this.callback.hashCode());
            return hash * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
        }

        @Override
        public String toString() {
            return "VisitorSettings(sellItemsFirst=" + this.sellItemsFirst
                + ", callback=" + this.callback
                + ", failCallback=" + this.failCallback + ")";
        }
    }

    public static final class VisitorProfitEvaluator {
        public static final VisitorServiceTask.VisitorProfitEvaluator INSTANCE = new VisitorServiceTask.VisitorProfitEvaluator();

        public final VisitorServiceTask.VisitorProfitEvaluator.AcceptOption computeAcceptOption(VisitorRewardModel visitorRewardModel2) {
            return VisitorServiceWorkflowHelper.evaluateVisitorProfit(visitorRewardModel2);
        }

        public static enum AcceptOption {
            ACCEPT,
            REFUSE,
            IGNORE;

            public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
        }
    }
}
