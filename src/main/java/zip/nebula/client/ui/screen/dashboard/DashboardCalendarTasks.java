package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.http.NebulaDashboardApiClient;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;

final class DashboardCalendarTasks {
    private DashboardCalendarTasks() {
    }

    static final class SliceHoverBatchTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public Object receiver;
        public final Map entries;
        public final String text;

        SliceHoverBatchTask(Map entries2, String text2, Continuation continuation) {
            super(2, continuation);
            this.entries = entries2;
            this.text = text2;
        }

        @Override
        @SuppressWarnings("unchecked")
        public final Object invokeSuspend(Object obj) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Iterable<Entry> rawEntries = (Iterable<Entry>) this.entries.entrySet();
                    for (Entry entry : rawEntries) {
                        String key = (String) entry.getKey();
                        Animatable animatable = (Animatable) entry.getValue();
                        CoroutineUtils.launch(scope, new SingleSliceAnimTask(animatable, key, this.text, null));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            SliceHoverBatchTask task = new SliceHoverBatchTask(this.entries, this.text, continuation);
            task.receiver = obj;
            return task;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SliceHoverBatchTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        static final class SingleSliceAnimTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public final Animatable animatable;
            public final String text;
            public final String secondaryText;

            SingleSliceAnimTask(Animatable animatable2, String text2, String secondaryText2, Continuation continuation) {
                super(2, continuation);
                this.animatable = animatable2;
                this.text = text2;
                this.secondaryText = secondaryText2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Float target = Float.valueOf(Objects.equals(this.text, this.secondaryText) ? 1.0F : 0.0F);
                        AnimationSpec spec = ComposeInteraction.tween(180, 0, null, 6);
                        this.label = 1;
                        if (ComposeInteraction.animateTo(this.animatable, target, spec, null, null, 12, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new SingleSliceAnimTask(this.animatable, this.text, this.secondaryText, continuation);
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((SingleSliceAnimTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }

    static final class ChartRevealTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final Animatable animatable;

        ChartRevealTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    AnimationSpec spec = ComposeInteraction.tween(700, 0, EasingKt.getFastOutSlowInEasing(), 2);
                    this.label = 1;
                    if (ComposeInteraction.animateTo(this.animatable, Float.valueOf(1.0F), spec, null, null, 12, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ChartRevealTask(this.animatable, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ChartRevealTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    static final class DashboardFetchTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public int label;
        public final MutableState uiState;
        public final MutableIntState mutableIntState;
        public final MutableState secondaryUiState;

        DashboardFetchTask(MutableState uiState2, MutableIntState mutableIntState2, MutableState secondaryUiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.mutableIntState = mutableIntState2;
            this.secondaryUiState = secondaryUiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            MutableState targetState;
            Object fetched;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    DashboardCalendarPanel.updateUiState(this.uiState, true);
                    targetState = this.secondaryUiState;
                    boolean forceRefresh = DashboardCalendarPanel.resolveCount(this.mutableIntState) > 0;
                    this.state = targetState;
                    this.label = 1;
                    fetched = NebulaDashboardApiClient.INSTANCE.executeAsyncExtra(forceRefresh, this);
                    if (fetched == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    targetState = (MutableState) this.state;
                    ResultKt.throwOnFailure(obj);
                    fetched = obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            DashboardCalendarPanel.updateUiStateEntry(targetState, (ProfileDashboardData) fetched);
            DashboardCalendarPanel.updateUiState(this.uiState, false);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DashboardFetchTask(this.uiState, this.mutableIntState, this.secondaryUiState, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DashboardFetchTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    static final class DonutDimTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final Animatable animatable;
        public final String text;

        DonutDimTask(Animatable animatable2, String text2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
            this.text = text2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Float target = Float.valueOf(this.text != null ? 1.0F : 0.0F);
                    AnimationSpec spec = ComposeInteraction.tween(180, 0, null, 6);
                    this.label = 1;
                    if (ComposeInteraction.animateTo(this.animatable, target, spec, null, null, 12, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DonutDimTask(this.animatable, this.text, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DonutDimTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    static final class ChartHoverPointerHandler implements PointerInputEventHandler {
        public final MutableState uiState;

        ChartHoverPointerHandler(MutableState uiState2) {
            this.uiState = uiState2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new LoopTask(this.uiState, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        static final class LoopTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public Object receiver;
            public final MutableState uiState;

            LoopTask(MutableState uiState2, Continuation continuation) {
                super(2, continuation);
                this.uiState = uiState2;
            }

            private static Float extractFirstPointerX(PointerEvent event) {
                PointerInputChange change = (PointerInputChange) CollectionsKt.firstOrNull(event.getChanges());
                if (change == null) {
                    return null;
                }
                long pos = ComposeInteraction.pointerPosition(change);
                return Float.valueOf(Float.intBitsToFloat((int) (pos >> 32)));
            }

            private void applyPointerEvent(PointerEvent event) {
                int eventType = ComposeInteraction.pointerEventType(event);
                int enterType = ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion);
                int moveType = ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion);
                int exitType = ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion);
                if (ComposeInteraction.pointerEventTypeEquals(eventType, enterType)
                    || ComposeInteraction.pointerEventTypeEquals(eventType, moveType)) {
                    DashboardCalendarPanel.updateUiStateExtra(this.uiState, extractFirstPointerX(event));
                } else if (ComposeInteraction.pointerEventTypeEquals(eventType, exitType)) {
                    DashboardCalendarPanel.updateUiStateExtra(this.uiState, null);
                }
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope scope = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object rawEvent;
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        this.receiver = scope;
                        this.label = 1;
                        rawEvent = ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(scope, null, this, 1, null);
                        if (rawEvent == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        rawEvent = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    this.applyPointerEvent((PointerEvent) rawEvent);
                    this.receiver = scope;
                    this.label = 1;
                    rawEvent = ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(scope, null, this, 1, null);
                } while (rawEvent != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                LoopTask task = new LoopTask(this.uiState, continuation);
                task.receiver = obj;
                return task;
            }

            public final Object invokeCoroutine(AwaitPointerEventScope scope, Continuation continuation) {
                return ((LoopTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    static final class SliceHoverNotifyTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final State snakeMessage;
        public final State secondarySnakeMessage;

        SliceHoverNotifyTask(State snakeMessage2, State secondarySnakeMessage2, Continuation continuation) {
            super(2, continuation);
            this.snakeMessage = snakeMessage2;
            this.secondarySnakeMessage = secondarySnakeMessage2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    DashboardCalendarPanel.resolveHandlerFallback(this.snakeMessage)
                        .invoke(Boolean.valueOf(DashboardCalendarPanel.canHandleSnakeMessage(this.secondarySnakeMessage)));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SliceHoverNotifyTask(this.snakeMessage, this.secondarySnakeMessage, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SliceHoverNotifyTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    static final class DonutRevealTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final Animatable animatable;

        DonutRevealTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    AnimationSpec spec = ComposeInteraction.tween(800, 0, EasingKt.getFastOutSlowInEasing(), 2);
                    this.label = 1;
                    if (ComposeInteraction.animateTo(this.animatable, Float.valueOf(1.0F), spec, null, null, 12, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DonutRevealTask(this.animatable, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DonutRevealTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
