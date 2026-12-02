package zip.nebula.client.feature.farming;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CancellableContinuation;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.farming.visitor.VisitorMenuPricingHelper;
import zip.nebula.client.feature.farming.visitor.VisitorMenuScannerHelper;
import zip.nebula.client.feature.farming.visitor.VisitorOfferRequirements;
import zip.nebula.client.feature.farming.visitor.VisitorRewardModel;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class VisitorMenuParser {
    public static final VisitorMenuParser INSTANCE = new VisitorMenuParser();
    public static final Regex MATCH_PATTERN = new Regex("^(?<name>[A-Za-z'`\\s]+) x(?<amount>[0-9,.]+)$");
    public static final Regex MATCH_PATTERN_PRIMARY = new Regex("^(?:\\+(?<amount>[0-9,.]+k?) )?(?<name>.+?)(?: x(?<count>[0-9,]+))?$");
    public static final Map lookupMap = new LinkedHashMap();
    public static boolean enabled = true;
    public static boolean enabledPrimary = true;
    public static VisitorRewardModel visitorRewardModel;
    public static boolean enabledSecondary;
    public static String label;

    static {
        setLabel(null);
    }

    public static void setLabel(String str) {
        label = str;
    }

    public final void setVisitorRewardModel(VisitorRewardModel visitorRewardModel2) {
        visitorRewardModel = visitorRewardModel2;
        enabledSecondary = false;
    }

    public final Map getLookupMap() {
        return lookupMap;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final Pair parseText(String str) {
        return VisitorMenuScannerHelper.parseRewardLine(str);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        VisitorMenuScannerHelper.renderVisitorHighlights(render3DEvent);
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        VisitorMenuScannerHelper.onInventoryOpened(this, inventoryOpened);
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        if (enabledPrimary) {
            enabledPrimary = false;
            VisitorMenuScannerHelper.syncVisitorsFromTabList();
        }
        VisitorMenuScannerHelper.bindVisitorEntitiesInWorld();
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (tabListUpdateEvent.isState()) {
            enabledPrimary = true;
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        VisitorMenuPricingHelper.onChatReceive(this, receive);
    }

    public final Object computeNativeVisitorRewardModel(VisitorRewardModel model, Continuation continuation) {
        VisitorMenuParser.DistanceTask task = unwrapDistanceTask(continuation);
        Object result = task.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Map lookupMapAlt;
        List requiredItems;
        List rewardLookupKeys;
        double copperAmount;
        switch (task.coroutineLabel) {
            case 0:
                ResultKt.throwOnFailure(result);
                copperAmount = resetModelAndReadCopper(model);
                lookupMapAlt = model.getLookupMapAlt();
                if (applyCoinsOnlyFastPath(model, lookupMapAlt, copperAmount)) {
                    return Boxing.boxBoolean(true);
                }
                requiredItems = CollectionsKt.toList(model.getPrice().values());
                rewardLookupKeys = buildRewardLookupKeys(lookupMapAlt, copperAmount);
                saveDistanceTaskSpills(task, model, lookupMapAlt, requiredItems, rewardLookupKeys, copperAmount);
                result = VisitorMenuPricingHelper.requestOfferPricingRpc(extractRequiredItemNames(requiredItems), rewardLookupKeys, task);
                if (result == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                copperAmount = task.distance;
                rewardLookupKeys = (List) task.coroutineSlotFallback;
                requiredItems = (List) task.coroutineSlotSecondary;
                lookupMapAlt = (Map) task.coroutineSlotPrimary;
                model = (VisitorRewardModel) task.coroutineSlot;
                ResultKt.throwOnFailure(result);
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        boolean applied = VisitorMenuPricingHelper.applyFetchedOfferRequirements(
            model, requiredItems, rewardLookupKeys, lookupMapAlt, copperAmount, (VisitorOfferRequirements) result
        );
        return Boxing.boxBoolean(applied);
    }

    private VisitorMenuParser.DistanceTask unwrapDistanceTask(Continuation continuation) {
        if (continuation instanceof VisitorMenuParser.DistanceTask distanceTask
            && (distanceTask.coroutineLabel & Integer.MIN_VALUE) != 0) {
            distanceTask.coroutineLabel -= Integer.MIN_VALUE;
            return distanceTask;
        }
        return new VisitorMenuParser.DistanceTask(this, continuation);
    }

    private static double resetModelAndReadCopper(VisitorRewardModel model) {
        model.setDistance(Double.NaN);
        model.setLookupMap(MapsKt.emptyMap());
        Float copper = (Float) model.getAmount().get("Copper");
        return copper != null ? (double) copper.floatValue() : 0.0;
    }

    private static boolean applyCoinsOnlyFastPath(VisitorRewardModel model, Map lookupMapAlt, double copperAmount) {
        if (!model.getPrice().isEmpty() || !lookupMapAlt.isEmpty() || copperAmount > 0.0) {
            return false;
        }
        Float coinsOnly = (Float) model.getAmount().get("Coins");
        model.setDistance(coinsOnly != null ? (double) coinsOnly.floatValue() : 0.0);
        return true;
    }

    private static List buildRewardLookupKeys(Map lookupMapAlt, double copperAmount) {
        List baseRewardKeys = CollectionsKt.toList(lookupMapAlt.keySet());
        return copperAmount > 0.0 ? CollectionsKt.plus(baseRewardKeys, "Copper") : baseRewardKeys;
    }

    private static void saveDistanceTaskSpills(
        VisitorMenuParser.DistanceTask task,
        VisitorRewardModel model,
        Map lookupMapAlt,
        List requiredItems,
        List rewardLookupKeys,
        double copperAmount
    ) {
        task.coroutineSlot = model;
        task.coroutineSlotPrimary = lookupMapAlt;
        task.coroutineSlotSecondary = requiredItems;
        task.coroutineSlotFallback = rewardLookupKeys;
        task.distance = copperAmount;
        task.coroutineLabel = 1;
    }

    private static List extractRequiredItemNames(List requiredItems) {
        List names = new ArrayList(CollectionsKt.collectionSizeOrDefault(requiredItems, 10));
        for (Object itemObj : requiredItems) {
            names.add(((VisitorRewardModel.Item) itemObj).getName());
        }
        return names;
    }

    public static final class DistanceTask extends ContinuationImpl {
        public Object coroutineSlot;
        public Object coroutineSlotPrimary;
        public Object coroutineSlotSecondary;
        public Object coroutineSlotFallback;
        public double distance;
        public Object result;
        public final VisitorMenuParser this$0;
        public int coroutineLabel;

        public DistanceTask(VisitorMenuParser this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.coroutineLabel |= Integer.MIN_VALUE;
            return this.this$0.computeNativeVisitorRewardModel(null, this);
        }
    }

    public static final class RewardPricingTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object coroutineSlot;
        public int label;
        public Object receiver;
        public final VisitorRewardModel visitorRewardModel;
        public final MacroStatsTracker mACROREOCCURRINGSTATS;

        public RewardPricingTask(
            VisitorRewardModel visitorRewardModel2,
            MacroStatsTracker mACROREOCCURRINGSTATS2,
            Continuation continuation
        ) {
            super(2, continuation);
            this.visitorRewardModel = visitorRewardModel2;
            this.mACROREOCCURRINGSTATS = mACROREOCCURRINGSTATS2;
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
                        long timeout = DurationKt.toDuration(10, DurationUnit.SECONDS);
                        Function2 task = new VisitorMenuParser.RewardPricingTask.VisitorRewardModelTask(
                            this.visitorRewardModel,
                            null
                        );
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.coroutineSlot = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        rawResult = KotlinReflectBridge.TimeoutKt_withTimeout_KLykuaI(timeout, task, this);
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
            this.handlePricingOutcome(outcome);
            return Unit.INSTANCE;
        }

        private void handlePricingOutcome(Object outcome) {
            Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
            if (failure != null) {
                this.visitorRewardModel.setDistance(Double.NaN);
                this.visitorRewardModel.setLookupMap(MapsKt.emptyMap());
                NebulaChatLogger.logText(
                    VisitorsMacroFeature.INSTANCE.getMacroName(),
                    "Reward pricing failed for " + this.visitorRewardModel.getName() + ": " + failure.getMessage()
                );
            }
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> VisitorMenuParser.RewardPricingTask.processVisitorRewardModel(
                    this.visitorRewardModel,
                    this.mACROREOCCURRINGSTATS
                )
            );
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            VisitorMenuParser.RewardPricingTask rewardPricingTask = new VisitorMenuParser.RewardPricingTask(
                this.visitorRewardModel,
                this.mACROREOCCURRINGSTATS,
                continuation
            );
            rewardPricingTask.receiver = obj;
            return rewardPricingTask;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((VisitorMenuParser.RewardPricingTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processVisitorRewardModel(
            VisitorRewardModel visitorRewardModel2,
            MacroStatsTracker macroStatsTracker
        ) {
            VisitorMenuPricingHelper.recordPricedRewardStats(visitorRewardModel2, macroStatsTracker);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class VisitorRewardModelTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public final VisitorRewardModel visitorRewardModel;

            public VisitorRewardModelTask(VisitorRewardModel visitorRewardModel2, Continuation continuation) {
                super(2, continuation);
                this.visitorRewardModel = visitorRewardModel2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item;
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        this.label = 1;
                        item = VisitorMenuParser.INSTANCE.computeNativeVisitorRewardModel(this.visitorRewardModel, this);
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
                return new VisitorMenuParser.RewardPricingTask.VisitorRewardModelTask(this.visitorRewardModel, continuation);
            }

            public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((VisitorMenuParser.RewardPricingTask.VisitorRewardModelTask) this.create(scope, continuation))
                    .invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class ComposeBlock implements Function2 {
        public final CancellableContinuation cancellableContinuation;

        public ComposeBlock(CancellableContinuation cancellableContinuation2) {
            this.cancellableContinuation = cancellableContinuation2;
        }

        public final void applyCode(byte byteVal, byte[] byteVals) {
            VisitorOfferRequirements requirements = null;
            if (byteVal == 0) {
                try {
                    requirements = VisitorOfferRequirements.COMPANION.computeVisitorOfferRequirements(byteVals);
                } catch (Exception ex) {
                    NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode visitor offer requirements", ex);
                }
            }
            this.cancellableContinuation.resumeWith(KotlinResultUtils.of(requirements));
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            this.applyCode(((Number) obj).byteValue(), (byte[]) obj2);
            return Unit.INSTANCE;
        }
    }
}
