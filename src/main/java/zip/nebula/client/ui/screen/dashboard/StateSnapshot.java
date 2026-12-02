package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.runtime.State;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class StateSnapshot implements PointerInputEventHandler {
    public final float factor;
    public final float secondaryFactor;
    public final List items;
    public final List secondaryItems;
    public final State snakeMessage;

    public StateSnapshot(float factor2, float secondaryFactor2, List items2, List secondaryItems2, State snakeMessage2) {
        this.factor = factor2;
        this.secondaryFactor = secondaryFactor2;
        this.items = items2;
        this.secondaryItems = secondaryItems2;
        this.snakeMessage = snakeMessage2;
    }

    @Override
    public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
        Object obj = pointerInputScope.awaitPointerEventScope(
            new ActionCallback(this.factor, this.secondaryFactor, this.items, this.secondaryItems, this.snakeMessage, null),
            continuation
        );
        return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
    }

    public static final class ActionCallback extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public Object receiver;
        public final float factor;
        public final float secondaryFactor;
        public final List items;
        public final List secondaryItems;
        public final State snakeMessage;

        public ActionCallback(
            float factor2,
            float secondaryFactor2,
            List items2,
            List secondaryItems2,
            State snakeMessage2,
            Continuation continuation
        ) {
            super(2, continuation);
            this.factor = factor2;
            this.secondaryFactor = secondaryFactor2;
            this.items = items2;
            this.secondaryItems = secondaryItems2;
            this.snakeMessage = snakeMessage2;
        }

        private static Offset extractFirstOffset(PointerEvent event) {
            PointerInputChange change = (PointerInputChange) CollectionsKt.firstOrNull(event.getChanges());
            return change != null ? ComposeUnits.offsetBox(ComposeInteraction.pointerPosition(change)) : null;
        }

        private String findHoveredMacroSlice(float angleDegrees) {
            float cumulativeAngle = 0.0F;
            int index = 0;
            for (Object item : this.items) {
                cumulativeAngle += KotlinReflectBridge.unboxFloat(item);
                if (angleDegrees < cumulativeAngle) {
                    DashboardCalendarPanel.MacroSlice slice = (DashboardCalendarPanel.MacroSlice) CollectionsKt.getOrNull(
                        this.secondaryItems,
                        index
                    );
                    return slice != null ? slice.getText() : null;
                }
                index++;
            }
            DashboardCalendarPanel.MacroSlice fallback = (DashboardCalendarPanel.MacroSlice) CollectionsKt.getOrNull(
                this.secondaryItems,
                -1
            );
            return fallback != null ? fallback.getText() : null;
        }

        private void handlePointerEvent(AwaitPointerEventScope scope, PointerEvent pointerEvent, Offset offset) {
            Function1 handler = DashboardCalendarPanel.resolveHandlerAlt(this.snakeMessage);
            int exitType = ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion);
            if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), exitType) || offset == null) {
                handler.invoke(null);
                return;
            }
            long scopeSize = ComposeUiReflectBridge.AwaitPointerEventScope_getSize_YbymL2g(scope);
            int width = (int) (scopeSize >> 32);
            int height = (int) (scopeSize & 0xFFFFFFFFL);
            float baseRadius = ((float) Math.min(width, height) - this.factor - this.secondaryFactor) / 2.0F;

            long rawOffset = ComposeUnits.offsetUnbox(offset);
            float dx = Float.intBitsToFloat((int) (rawOffset >> 32)) - (float) width / 2.0F;
            float dy = Float.intBitsToFloat((int) (rawOffset & 0xFFFFFFFFL)) - (float) height / 2.0F;
            float distance = (float) Math.sqrt((double) (dx * dx + dy * dy));

            float innerBound = baseRadius - this.factor / 2.0F;
            float outerBound = baseRadius + this.factor / 2.0F + this.secondaryFactor;
            if (distance < innerBound || distance > outerBound) {
                handler.invoke(null);
                return;
            }
            float angleDegrees = ((float) Math.toDegrees(Math.atan2((double) dy, (double) dx)) + 90.0F + 360.0F) % 360.0F;
            handler.invoke(this.findHoveredMacroSlice(angleDegrees));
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
            while (true) {
                PointerEvent pointerEvent = (PointerEvent) rawEvent;
                this.handlePointerEvent(scope, pointerEvent, extractFirstOffset(pointerEvent));
                this.receiver = scope;
                this.label = 1;
                rawEvent = ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(scope, null, this, 1, null);
                if (rawEvent == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            ActionCallback actionCallback = new ActionCallback(
                this.factor,
                this.secondaryFactor,
                this.items,
                this.secondaryItems,
                this.snakeMessage,
                continuation
            );
            actionCallback.receiver = obj;
            return actionCallback;
        }

        public final Object invokeCoroutine(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
            return ((ActionCallback) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((AwaitPointerEventScope) obj, (Continuation) obj2);
        }
    }
}
