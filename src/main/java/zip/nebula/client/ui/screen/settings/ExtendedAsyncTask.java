package zip.nebula.client.ui.screen.settings;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.SpringSpec;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.ScrollExtensionsKt;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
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
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.SettingChangeTracker;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.ui.widget.core.SettingWidgetFactory;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class ExtendedAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public float factor;

        public float primaryFactor;

        public float secondaryFactor;

        public float alternateFactor;

        public float fallbackFactor;

        public int label;

        public Object receiver;

        public final Pair pair;

        public final Animatable animatable;

        public final Animatable primaryAnimatable;

        public final Density density;

        public final ScrollState scrollState;

        public final MutableState uiState;

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ExtendedAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope scope;
            Object item;
            float amount;
            float amount2;
            label53: {
                label52: {
                    scope = (CoroutineScope) this.receiver;
                    item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            if (this.pair == null) {
                                return Unit.INSTANCE;
                            }
                            Pair pair2 = this.pair;
                            amount = KotlinReflectBridge.unboxFloat(pair2.component1());
                            amount2 = KotlinReflectBridge.unboxFloat(pair2.component2());
                            if (ModuleSettingsListUi.isUiStatePrimary(this.uiState)) {
                                SpringSpec springSpec = ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.8F, 400.0F, null, 4, null);
                                CoroutineUtils.launch(scope, new ExtendedAsyncTask.AsyncTask(this.animatable, amount, springSpec, null));
                                CoroutineUtils.launch(scope, new ExtendedAsyncTask.PrimaryAsyncTask(this.primaryAnimatable, amount2, springSpec, null));
                                break label53;
                            }
                            Animatable animatable2 = this.animatable;
                            Float amount3 = Float.valueOf(amount);
                            Continuation continuation = this;
                            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                            this.factor = amount;
                            this.primaryFactor = amount2;
                            this.label = 1;
                            if (animatable2.snapTo(amount3, continuation) == item) {
                                return item;
                            }
                            break;
                        case 1:
                            amount2 = this.primaryFactor;
                            amount = this.factor;
                            ResultKt.throwOnFailure(obj);
                            break;
                        case 2:
                            amount2 = this.primaryFactor;
                            amount = this.factor;
                            ResultKt.throwOnFailure(obj);
                            break label52;
                        case 3:
                            float fallbackFactor2 = this.fallbackFactor;
                            float alternateFactor2 = this.alternateFactor;
                            float secondaryFactor2 = this.secondaryFactor;
                            amount2 = this.primaryFactor;
                            amount = this.factor;
                            ResultKt.throwOnFailure(obj);
                            return Unit.INSTANCE;
                        case 4:
                            float fallbackFactor3 = this.fallbackFactor;
                            float alternateFactor3 = this.alternateFactor;
                            float secondaryFactor3 = this.secondaryFactor;
                            amount2 = this.primaryFactor;
                            amount = this.factor;
                            ResultKt.throwOnFailure(obj);
                            return Unit.INSTANCE;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    Animatable primaryAnimatable2 = this.primaryAnimatable;
                    Float amount4 = Float.valueOf(amount2);
                    Continuation continuation2 = this;
                    this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                    this.factor = amount;
                    this.primaryFactor = amount2;
                    this.label = 2;
                    if (primaryAnimatable2.snapTo(amount4, continuation2) == item) {
                        return item;
                    }
                }
                ModuleSettingsListUi.processUiStateExtra(this.uiState, true);
            }
            Density density2 = this.density;
            byte sizeDp = 24;
            float pxValue = ComposeUnits.densityToPx(density2, ComposeUnits.dp((float) sizeDp));
            float value = (float) this.scrollState.getValue();
            float amount5 = value + (float) this.scrollState.getViewportSize();
            if (amount - pxValue < value) {
                ScrollState scrollState2 = this.scrollState;
                int idx = RangesKt.coerceAtLeast(MathKt.roundToInt(amount - pxValue), 0);
                Continuation continuation3 = this;
                this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                this.factor = amount;
                this.primaryFactor = amount2;
                this.secondaryFactor = pxValue;
                this.alternateFactor = value;
                this.fallbackFactor = amount5;
                this.label = 3;
                if (ComposeUiReflectBridge.ScrollState_animateScrollTo$default(scrollState2, idx, null, continuation3, 2, null) == item) {
                    return item;
                }
            } else if (amount + amount2 + pxValue > amount5) {
                ScrollState scrollState3 = this.scrollState;
                int index = MathKt.roundToInt(amount + amount2 + pxValue - (float) this.scrollState.getViewportSize());
                Continuation continuation4 = this;
                this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                this.factor = amount;
                this.primaryFactor = amount2;
                this.secondaryFactor = pxValue;
                this.alternateFactor = value;
                this.fallbackFactor = amount5;
                this.label = 4;
                if (ComposeUiReflectBridge.ScrollState_animateScrollTo$default(scrollState3, index, null, continuation4, 2, null) == item) {
                    return item;
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public ExtendedAsyncTask(Pair pair2, Animatable animatable2, Animatable primaryAnimatable2, Density density2, ScrollState scrollState2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.pair = pair2;
            this.animatable = animatable2;
            this.primaryAnimatable = primaryAnimatable2;
            this.density = density2;
            this.scrollState = scrollState2;
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            ExtendedAsyncTask extendedAsyncTask = new ExtendedAsyncTask(this.pair, this.animatable, this.primaryAnimatable, this.density, this.scrollState, this.uiState, continuation);
            extendedAsyncTask.receiver = obj;
            return extendedAsyncTask;
        }

        public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public final Animatable animatable;

            public final float factor;

            public final SpringSpec springSpec;

            public AsyncTask(Animatable animatable2, float factor2, SpringSpec springSpec2, Continuation continuation) {
                super(2, continuation);
                this.animatable = animatable2;
                this.factor = factor2;
                this.springSpec = springSpec2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Animatable animatable2 = this.animatable;
                        Float amount = Float.valueOf(this.factor);
                        AnimationSpec springSpec2 = this.springSpec;
                        Continuation continuation = this;
                        this.label = 1;
                        if (ComposeInteraction.animateTo(animatable2, amount, springSpec2, null, null, 12, continuation) == coroutineSuspended) {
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
                return new ExtendedAsyncTask.AsyncTask(this.animatable, this.factor, this.springSpec, continuation);
            }

            public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
                return ((ExtendedAsyncTask.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
            }
        }

        public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public final Animatable animatable;

            public final float factor;

            public final SpringSpec springSpec;

            public PrimaryAsyncTask(Animatable animatable2, float factor2, SpringSpec springSpec2, Continuation continuation) {
                super(2, continuation);
                this.animatable = animatable2;
                this.factor = factor2;
                this.springSpec = springSpec2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Animatable animatable2 = this.animatable;
                        Float amount = Float.valueOf(this.factor);
                        AnimationSpec springSpec2 = this.springSpec;
                        Continuation continuation = this;
                        this.label = 1;
                        if (ComposeInteraction.animateTo(animatable2, amount, springSpec2, null, null, 12, continuation) == coroutineSuspended) {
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
                return new ExtendedAsyncTask.PrimaryAsyncTask(this.animatable, this.factor, this.springSpec, continuation);
            }

            public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
                return ((ExtendedAsyncTask.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }
