package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.AnimationSpecKt;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import kotlinx.coroutines.flow.FlowKt;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.screen.settings.ModuleSettingsBodyUi;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.widget.surface.SettingHeaderTag;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ModuleSettingsBodyTasks {

    private ModuleSettingsBodyTasks() {
    }

    public static final class ModuleChipScrollTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int count;
        public int label;
        public final Map lookupMap;
        public final ModuleBase moduleBase;
        public final MutableState uiState;
        public final SuspendEditGuard clientClass;
        public final Function0 actionCallback;
        public final LazyListState lazyListState;
        public final float factor;

        public ModuleChipScrollTask(
                Map lookupMap2, ModuleBase moduleBase2, MutableState uiState2,
                SuspendEditGuard clientClass2, Function0 actionCallback2,
                LazyListState lazyListState2, float factor2, Continuation continuation
        ) {
            super(2, continuation);
            this.lookupMap = lookupMap2;
            this.moduleBase = moduleBase2;
            this.uiState = uiState2;
            this.clientClass = clientClass2;
            this.actionCallback = actionCallback2;
            this.lazyListState = lazyListState2;
            this.factor = factor2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    if (ModuleSettingsBodyUi.isUiStatePrimary(this.uiState)) {
                        ModuleSettingsBodyUi.processUiState(this.uiState, false);
                        return Unit.INSTANCE;
                    }
                    Integer resolvedIdx = (Integer) this.lookupMap.get(this.moduleBase.getModuleName());
                    if (resolvedIdx != null) {
                        int idx = resolvedIdx.intValue();
                        Function1 scrollTask = new ScrollActionTask(this.lazyListState, idx, this.factor, null);
                        this.count = idx;
                        this.label = 1;
                        if (this.clientClass.runGuarded(this.actionCallback, scrollTask, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleChipScrollTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleChipScrollTask(
                    this.lookupMap, this.moduleBase, this.uiState, this.clientClass,
                    this.actionCallback, this.lazyListState, this.factor, continuation
            );
        }

        public static final class ScrollActionTask extends SuspendLambda implements Function1<Object, Object> {

            public int label;
            public final LazyListState lazyListState;
            public final int count;
            public final float factor;

            public ScrollActionTask(LazyListState lazyListState2, int count2, float factor2, Continuation continuation) {
                super(1, continuation);
                this.lazyListState = lazyListState2;
                this.count = count2;
                this.factor = factor2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        this.label = 1;
                        Object scrolled = ModuleSettingsBodyUi.resolveLazyListState(
                                this.lazyListState, this.count, this.factor, this
                        );
                        if (scrolled == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> ResultKt.throwOnFailure(obj);
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            public final Object invokeSuspendBody(Continuation continuation) {
                return ((ScrollActionTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj) {
                return this.invokeSuspendBody((Continuation) obj);
            }

            @Override
            public final Continuation create(Continuation continuation) {
                return new ScrollActionTask(this.lazyListState, this.count, this.factor, continuation);
            }
        }
    }

    public static final class CategorySyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Function0 actionCallback;
        public final SuspendEditGuard clientClass;
        public final LazyListState lazyListState;
        public final List items;
        public final ModuleNavigationState primaryClientClass;

        public CategorySyncTask(
                Function0 actionCallback2, SuspendEditGuard clientClass2, LazyListState lazyListState2,
                List items2, ModuleNavigationState primaryClientClass2, Continuation continuation
        ) {
            super(2, continuation);
            this.actionCallback = actionCallback2;
            this.clientClass = clientClass2;
            this.lazyListState = lazyListState2;
            this.items = items2;
            this.primaryClientClass = primaryClientClass2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    Flow flow = FlowKt.drop(SnapshotStateKt.snapshotFlow(this.actionCallback), 1);
                    FlowCollector collector = new ScrollCollector(
                            this.clientClass, this.lazyListState, this.items, this.primaryClientClass
                    );
                    this.label = 1;
                    if (flow.collect(collector, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CategorySyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new CategorySyncTask(
                    this.actionCallback, this.clientClass, this.lazyListState,
                    this.items, this.primaryClientClass, continuation
            );
        }

        public static final class ScrollCollector implements FlowCollector {

            public final SuspendEditGuard clientClass;
            public final LazyListState lazyListState;
            public final List items;
            public final ModuleNavigationState primaryClientClass;

            public ScrollCollector(
                    SuspendEditGuard clientClass2, LazyListState lazyListState2,
                    List items2, ModuleNavigationState primaryClientClass2
            ) {
                this.clientClass = clientClass2;
                this.lazyListState = lazyListState2;
                this.items = items2;
                this.primaryClientClass = primaryClientClass2;
            }

            @Override
            public Object emit(Object obj, Continuation continuation) {
                return this.resolvePair((Pair) obj, continuation);
            }

            public final Object resolvePair(Pair pair, Continuation continuation) {
                if (this.clientClass.consumeExternalChange(pair)) {
                    ModuleSettingsChipComponents.updateSelectedCategoryFromScroll(
                            this.lazyListState, this.items, this.primaryClientClass
                    );
                }
                return Unit.INSTANCE;
            }
        }
    }

    public static final class StripEnterAnimTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Animatable animatable;

        public StripEnterAnimTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((StripEnterAnimTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    AnimationSpec spec = AnimationSpecKt.tween(520, 40, ModuleSettingsView.getEASING_CURVE());
                    this.label = 1;
                    Object animated = ComposeInteraction.animateTo(
                            this.animatable, Float.valueOf(1.0F), spec, null, null, 12, this
                    );
                    if (animated == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new StripEnterAnimTask(this.animatable, continuation);
        }
    }

    public static final class CategoryJumpScrollTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object payload;
        public int count;
        public int label;
        public final ModuleNavigationState clientClass;
        public final SettingHeaderTag primaryClientClass;
        public final LinkedHashMap orderedMap;
        public final SuspendEditGuard secondaryClientClass;
        public final Function0 actionCallback;
        public final MutableState uiState;
        public final LazyListState lazyListState;

        public CategoryJumpScrollTask(
                ModuleNavigationState clientClass2, SettingHeaderTag primaryClientClass2,
                LinkedHashMap orderedMap2, SuspendEditGuard secondaryClientClass2,
                Function0 actionCallback2, MutableState uiState2,
                LazyListState lazyListState2, Continuation continuation
        ) {
            super(2, continuation);
            this.clientClass = clientClass2;
            this.primaryClientClass = primaryClientClass2;
            this.orderedMap = orderedMap2;
            this.secondaryClientClass = secondaryClientClass2;
            this.actionCallback = actionCallback2;
            this.uiState = uiState2;
            this.lazyListState = lazyListState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            SettingHeaderTag requestTag;
            int targetIdx;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    requestTag = this.clientClass.getCategoryScrollRequest();
                    if (requestTag == null || requestTag == this.primaryClientClass) {
                        return Unit.INSTANCE;
                    }
                    Integer resolvedIdx = (Integer) this.orderedMap.get(requestTag.getText());
                    if (resolvedIdx == null) {
                        return Unit.INSTANCE;
                    }
                    targetIdx = resolvedIdx.intValue();
                    ModuleSettingsBodyUi.processUiStateAlt(this.uiState, requestTag.getText());
                    Function1 scrollStep = new JumpItemStep(this.lazyListState, targetIdx, null);
                    this.payload = SpillingKt.nullOutSpilledVariable(requestTag);
                    this.count = targetIdx;
                    this.label = 1;
                    if (this.secondaryClientClass.runGuarded(this.actionCallback, scrollStep, this)
                            == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> {
                    targetIdx = this.count;
                    requestTag = (SettingHeaderTag) this.payload;
                    ResultKt.throwOnFailure(obj);
                }
                case 2 -> {
                    ResultKt.throwOnFailure(obj);
                    ModuleSettingsBodyUi.processUiStateAlt(this.uiState, null);
                    return Unit.INSTANCE;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            long holdDuration = DurationKt.toDuration(1, DurationUnit.SECONDS);
            this.payload = SpillingKt.nullOutSpilledVariable(requestTag);
            this.count = targetIdx;
            this.label = 2;
            if (KotlinStdlib.delayDuration(holdDuration, this) == coroutineSuspended) {
                return coroutineSuspended;
            }
            ModuleSettingsBodyUi.processUiStateAlt(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new CategoryJumpScrollTask(
                    this.clientClass, this.primaryClientClass, this.orderedMap,
                    this.secondaryClientClass, this.actionCallback, this.uiState,
                    this.lazyListState, continuation
            );
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CategoryJumpScrollTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final class JumpItemStep extends SuspendLambda implements Function1<Object, Object> {

            public int label;
            public final LazyListState lazyListState;
            public final int count;

            public JumpItemStep(LazyListState lazyListState2, int count2, Continuation continuation) {
                super(1, continuation);
                this.lazyListState = lazyListState2;
                this.count = count2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        this.label = 1;
                        Object scrolled = ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(
                                this.lazyListState, this.count, 0, this, 2, null
                        );
                        if (scrolled == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> ResultKt.throwOnFailure(obj);
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Continuation continuation) {
                return new JumpItemStep(this.lazyListState, this.count, continuation);
            }

            public final Object invokeSuspendBody(Continuation continuation) {
                return ((JumpItemStep) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj) {
                return this.invokeSuspendBody((Continuation) obj);
            }
        }
    }
}
