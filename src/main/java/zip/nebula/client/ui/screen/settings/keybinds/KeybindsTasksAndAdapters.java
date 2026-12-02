package zip.nebula.client.ui.screen.settings.keybinds;

import androidx.compose.foundation.gestures.DragGestureDetectorKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.screen.settings.KeybindEditorState;
import zip.nebula.client.ui.screen.settings.KeybindsManagerScreen;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.KeybindDisplayFormatter;

public final class KeybindsTasksAndAdapters {

    private KeybindsTasksAndAdapters() {
    }

    public static final class DragStartAction implements Function1 {
        public final Function2 composableContent;
        public final KeybindEntry clientClass;

        public DragStartAction(Function2 composableContent2, KeybindEntry clientClass2) {
            this.composableContent = composableContent2;
            this.clientClass = clientClass2;
        }

        public final void applyTimestamp(long longVal) {
            this.composableContent.invoke(this.clientClass, ComposeUnits.offsetBox(longVal));
        }

        @Override
        public Object invoke(Object obj) {
            this.applyTimestamp(ComposeUnits.offsetUnbox((Offset) obj));
            return Unit.INSTANCE;
        }
    }

    public static final class ItemContentTypeMapper implements Function1 {
        public final Function1 transformCallback;
        public final List items;

        public ItemContentTypeMapper(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class ItemKeyMapper implements Function1 {
        public final Function1 transformCallback;
        public final List items;

        public ItemKeyMapper(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class ClearConflictTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableState uiState;

        public ClearConflictTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            KeybindsManagerScreen.processUiStateAlt(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ClearConflictTask(this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ClearConflictTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class EntryDragHandler implements PointerInputEventHandler {
        public final MutableState uiState;
        public final State stateHolder;
        public final State primaryStateHolder;
        public final State secondaryStateHolder;
        public final State alternateStateHolder;

        public EntryDragHandler(
                MutableState uiState2, State stateHolder2, State primaryStateHolder2,
                State secondaryStateHolder2, State alternateStateHolder2
        ) {
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
            this.primaryStateHolder = primaryStateHolder2;
            this.secondaryStateHolder = secondaryStateHolder2;
            this.alternateStateHolder = alternateStateHolder2;
        }

        public static final Unit onDragStart(MutableState state, State state2, Offset offset) {
            LayoutCoordinates coords = (LayoutCoordinates) state.getValue();
            if (coords != null) {
                long winOffset = ComposeUiReflectBridge.LayoutCoordinates_localToWindow_MK_Hz9U(
                        coords, ComposeUnits.offsetUnbox(offset)
                );
                KeybindsManagerScreen.resolveTransformCallbackPrimary(state2).invoke(ComposeUnits.offsetBox(winOffset));
            }
            return Unit.INSTANCE;
        }

        public static final Unit onDragCancel(State state) {
            KeybindsManagerScreen.resolveActionCallbackPrimary(state).invoke();
            return Unit.INSTANCE;
        }

        public static final Unit onDragEnd(State state) {
            KeybindsManagerScreen.resolveActionCallback(state).invoke();
            return Unit.INSTANCE;
        }

        public static final Unit onDragMove(
                MutableState state, State state2, PointerInputChange change, Offset offset
        ) {
            change.consume();
            LayoutCoordinates coords = (LayoutCoordinates) state.getValue();
            if (coords != null) {
                long winOffset = ComposeUiReflectBridge.LayoutCoordinates_localToWindow_MK_Hz9U(
                        coords, ComposeInteraction.pointerPosition(change)
                );
                KeybindsManagerScreen.resolveTransformCallback(state2).invoke(ComposeUnits.offsetBox(winOffset));
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Object invoke(PointerInputScope scope, Continuation continuation) {
            Object obj = DragGestureDetectorKt.detectDragGestures(
                    scope,
                    offset -> onDragStart(this.uiState, this.stateHolder, (Offset) offset),
                    () -> onDragEnd(this.primaryStateHolder),
                    () -> onDragCancel(this.secondaryStateHolder),
                    (change, offset) -> onDragMove(
                            this.uiState, this.alternateStateHolder, (PointerInputChange) change, (Offset) offset
                    ),
                    continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }

    public static final class NullContentType implements Function1 {
        public static final NullContentType INSTANCE = new NullContentType();

        @Override
        public Object invoke(Object obj) {
            return null;
        }
    }

    public static final class AssignKeybindRef extends FunctionReferenceImpl implements Function2 {
        public AssignKeybindRef(Object obj) {
            super(
                    2, obj, KeybindEditorState.class, "assign",
                    "assign(Lzip/nebula/client/config/setting/KeybindEntry;Lzip/nebula/client/config/setting/Keybind;)Lzip/nebula/client/config/setting/ConflictInfo;",
                    0
            );
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((KeybindEditorState) this.receiver).assignKeybind((KeybindEntry) obj, (Keybind) obj2);
        }
    }

    public static final class SelectEntryAction implements Function0 {
        public final Function1 transformCallback;
        public final KeybindEntry clientClass;

        public SelectEntryAction(Function1 transformCallback2, KeybindEntry clientClass2) {
            this.transformCallback = transformCallback2;
            this.clientClass = clientClass2;
        }

        @Override
        public Object invoke() {
            this.transformCallback.invoke(this.clientClass);
            return Unit.INSTANCE;
        }
    }

    public static final class FlashKeyClearTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableState uiState;

        public FlashKeyClearTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    if (KeybindsManagerScreen.resolveKeySecondary(this.uiState) == null) {
                        return Unit.INSTANCE;
                    }
                    long delayMs = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(delayMs, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            KeybindsManagerScreen.processUiState(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((FlashKeyClearTask) this.create((CoroutineScope) obj, (Continuation) obj2))
                    .invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new FlashKeyClearTask(this.uiState, continuation);
        }
    }

    public static final class LazyEntryItemSlot implements Function4 {
        public final List items;
        public final String text;
        public final String primaryText;
        public final Function1 transformCallback;
        public final Function2 composableContent;
        public final Function1 primaryTransformCallback;
        public final Function0 actionCallback;
        public final Function0 primaryActionCallback;

        public LazyEntryItemSlot(
                List items2, String text2, String primaryText2, Function1 transformCallback2,
                Function2 composableContent2, Function1 primaryTransformCallback2,
                Function0 actionCallback2, Function0 primaryActionCallback2
        ) {
            this.items = items2;
            this.text = text2;
            this.primaryText = primaryText2;
            this.transformCallback = transformCallback2;
            this.composableContent = composableContent2;
            this.primaryTransformCallback = primaryTransformCallback2;
            this.actionCallback = actionCallback2;
            this.primaryActionCallback = primaryActionCallback2;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            KeybindsItemComponents.renderLazyEntrySlot(
                    this.items, this.text, this.primaryText, this.transformCallback,
                    this.composableContent, this.primaryTransformCallback,
                    this.actionCallback, this.primaryActionCallback,
                    lazyItemScope, idx, composer, changed
            );
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderSection(
                    (LazyItemScope) obj, ((Number) obj2).intValue(),
                    (Composer) obj3, ((Number) obj4).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class ModifierPollTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public Object receiver;
        public final boolean enabled;
        public final MutableIntState counterState;

        public ModifierPollTask(boolean enabled2, MutableIntState counterState2, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled2;
            this.counterState = counterState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    KeybindsManagerScreen.processCounterState(this.counterState, 0);
                }
                case 1 -> {
                    ResultKt.throwOnFailure(obj);
                    KeybindsManagerScreen.processCounterState(
                            this.counterState, KeybindDisplayFormatter.INSTANCE.getCount()
                    );
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (this.enabled && CoroutineScopeKt.isActive(scope)) {
                Function1 frameCallback = number -> onFrame(KotlinReflectBridge.unboxLong(number));
                this.receiver = scope;
                this.label = 1;
                if (MonotonicFrameClockKt.withFrameNanos(frameCallback, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                KeybindsManagerScreen.processCounterState(
                        this.counterState, KeybindDisplayFormatter.INSTANCE.getCount()
                );
            }
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ModifierPollTask) this.create((CoroutineScope) obj, (Continuation) obj2))
                    .invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            ModifierPollTask task = new ModifierPollTask(this.enabled, this.counterState, continuation);
            task.receiver = obj;
            return task;
        }

        public static final Unit onFrame(long longVal) {
            return Unit.INSTANCE;
        }
    }

    public static final class OpenEntrySettingsRef extends FunctionReferenceImpl implements Function1 {
        public final NavController clientClass;
        public final ModuleNavigationState primaryClientClass;

        public OpenEntrySettingsRef(NavController clientClass2, ModuleNavigationState primaryClientClass2) {
            super(
                    1, Kotlin.class, "openSettings",
                    "BoundKeybindsScreen$openSettings(Lzip/nebula/client/ui/compose/NavController;Lzip/nebula/client/ui/screen/ModuleNavigationState;Lzip/nebula/client/config/setting/KeybindEntry;)V",
                    0
            );
            this.clientClass = clientClass2;
            this.primaryClientClass = primaryClientClass2;
        }

        @Override
        public Object invoke(Object obj) {
            KeybindsManagerScreen.processTarget(this.clientClass, this.primaryClientClass, (KeybindEntry) obj);
            return Unit.INSTANCE;
        }
    }

    public static final class ValidationErrorClearTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableState uiState;

        public ValidationErrorClearTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    if (KeybindsManagerScreen.resolveUiStateSecondary(this.uiState) == null) {
                        return Unit.INSTANCE;
                    }
                    long displayTime = DurationKt.toDuration(6, DurationUnit.SECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(displayTime, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            KeybindsManagerScreen.processUiStateExtra(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ValidationErrorClearTask) this.create((CoroutineScope) obj, (Continuation) obj2))
                    .invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ValidationErrorClearTask(this.uiState, continuation);
        }
    }
}
