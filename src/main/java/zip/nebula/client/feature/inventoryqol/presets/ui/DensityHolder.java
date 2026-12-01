package zip.nebula.client.feature.inventoryqol.presets.ui;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.RecacheButtonWidget;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeCacheModel;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;

public final class DensityHolder implements PointerInputEventHandler {

        public final Density density;

        public final CoroutineScope scope;

        public final LazyListState lazyListState;

        public DensityHolder(Density density2, CoroutineScope scope2, LazyListState lazyListState2) {
            this.density = density2;
            this.scope = scope2;
            this.lazyListState = lazyListState2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new DensityHolder.DensityTask(this.density, this.scope, this.lazyListState, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class DensityTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final Density density;

            public final CoroutineScope scope;

            public final LazyListState lazyListState;

            public DensityTask(Density density2, CoroutineScope scope2, LazyListState lazyListState2, Continuation continuation) {
                super(2, continuation);
                this.density = density2;
                this.scope = scope2;
                this.lazyListState = lazyListState2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Initial = PointerEventPass.Initial;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item = receiver2.awaitPointerEvent(Initial, continuation);
                        if (item == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion))) {
                        item = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                        if (item != null) {
                            PointerInputChange pointerInputChange = (PointerInputChange) item;
                            long val = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(pointerInputChange);
                            int idx = (int) (val & 4294967295L);
                            float amount = Float.intBitsToFloat(idx);
                            val = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(pointerInputChange);
                            idx = (int) (val >> 32);
                            float amount2 = amount + Float.intBitsToFloat(idx);
                            if (amount2 != 0.0F) {
                                pointerInputChange.consume();
                                Density density2 = this.density;
                                byte sizeDp = 50;
                                float pxValue = ComposeUnits.densityToPx(density2, ComposeUnits.dp((float) sizeDp));
                                float amount3 = amount2 * pxValue;
                                CoroutineUtils.launch(this.scope, new DensityHolder.DensityTask.RatioTask(amount3, this.lazyListState, null));
                            }
                        }
                    }
                    PointerEventPass Initial2 = PointerEventPass.Initial;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item = receiver2.awaitPointerEvent(Initial2, continuation2);
                } while (item != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                DensityHolder.DensityTask densityTask = new DensityHolder.DensityTask(this.density, this.scope, this.lazyListState, continuation);
                densityTask.receiver = obj;
                return densityTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((DensityHolder.DensityTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }

            public static final class RatioTask extends SuspendLambda implements Function2<Object, Object, Object> {

                public Object coroutineSlot;

                public int label;

                public final float ratio;

                public final LazyListState lazyListState;

                public RatioTask(float ratio2, LazyListState lazyListState2, Continuation continuation) {
                    super(2, continuation);
                    this.ratio = ratio2;
                    this.lazyListState = lazyListState2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            FloatRef floatRef = new FloatRef();
                            float ratio2 = this.ratio;
                            AnimationSpec animationSpec = ComposeInteraction.tween(150, 0, null, 6);
                            Function2 block = (number, number2) -> DensityHolder.DensityTask.RatioTask.onLazyListState(this.lazyListState, floatRef, ((java.lang.Number) number).floatValue(), ((java.lang.Number) number2).floatValue());
                            Continuation continuation = this;
                            this.coroutineSlot = SpillingKt.nullOutSpilledVariable(floatRef);
                            this.label = 1;
                            if (ComposeUiReflectBridge.SuspendAnimationKt_animate$default(0.0F, ratio2, 0.0F, animationSpec, block, continuation, 4, null) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            FloatRef coroutineSlot2 = (FloatRef) this.coroutineSlot;
                            ResultKt.throwOnFailure(obj);
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return Unit.INSTANCE;
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new DensityHolder.DensityTask.RatioTask(this.ratio, this.lazyListState, continuation);
                }

                public final Object launchCoroutine(CoroutineScope scope2, Continuation continuation) {
                    return ((DensityHolder.DensityTask.RatioTask) this.create(scope2, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                public static final Unit onLazyListState(LazyListState lazyListState2, FloatRef floatRef, float floatVal, float floatVal2) {
                    lazyListState2.dispatchRawDelta(floatVal - floatRef.element);
                    floatRef.element = floatVal;
                    return Unit.INSTANCE;
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }
        }
    }
