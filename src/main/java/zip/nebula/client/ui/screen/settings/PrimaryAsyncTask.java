package zip.nebula.client.ui.screen.settings;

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

public final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int count;

        public int label;

        public final String text;

        public final MutableState uiState;

        public final androidx.compose.runtime.State stateHolder;

        public final SuspendEditGuard clientClass;

        public final LazyListState lazyListState;

        public PrimaryAsyncTask(String text2, MutableState uiState2, androidx.compose.runtime.State stateHolder2, SuspendEditGuard clientClass2, LazyListState lazyListState2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
            this.clientClass = clientClass2;
            this.lazyListState = lazyListState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            label32: {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        ModuleSettingsListUi.processUiStateSecondary(this.uiState, this.text);
                        Integer intVal = (Integer) ModuleSettingsListUi.resolveStateHolder(this.stateHolder).getGroupStartIndices().get(this.text);
                        if (intVal != null) {
                            Integer intVal2 = intVal;
                            SuspendEditGuard clientClass2 = this.clientClass;
                            LazyListState lazyListState2 = this.lazyListState;
                            int idx = intVal2.intValue();
                            Function0 action = new Function0() {

                                public final LazyListState listState = lazyListState2;

                                @Override
                                public final Object invoke() {
                                    return ModuleSettingsListUi.resolveLazyListState(this.listState);
                                }
                            };
                            Function1 coroutineTask = new PrimaryAsyncTask.CoroutineTask(lazyListState2, idx, null);
                            this.count = idx;
                            this.label = 1;
                            if (clientClass2.runGuarded(action, coroutineTask, this) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                        }
                        break;
                    case 1:
                        boolean flag = false;
                        int count2 = this.count;
                        ResultKt.throwOnFailure(obj);
                        break;
                    case 2:
                        ResultKt.throwOnFailure(obj);
                        break label32;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                long val = DurationKt.toDuration(1, DurationUnit.SECONDS);
                Continuation continuation = this;
                this.label = 2;
                if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            ModuleSettingsListUi.processUiStateSecondary(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PrimaryAsyncTask(this.text, this.uiState, this.stateHolder, this.clientClass, this.lazyListState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {

            public Object payload;

            public int label;

            public final LazyListState lazyListState;

            public final int count;

            public CoroutineTask(LazyListState lazyListState2, int count2, Continuation continuation) {
                super(1, continuation);
                this.lazyListState = lazyListState2;
                this.count = count2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Iterable visibleItemsInfo = this.lazyListState.getLayoutInfo().getVisibleItemsInfo();
                        int count2 = this.count;
                        boolean flag = false;
                        Object item2;
                        label38: {
                            for (Object item : visibleItemsInfo) {
                                LazyListItemInfo lazyListItemInfo = (LazyListItemInfo) item;
                                if (lazyListItemInfo.getIndex() == count2) {
                                    item2 = item;
                                    break label38;
                                }
                            }
                            item2 = null;
                        }
                        LazyListItemInfo lazyListItemInfo2 = (LazyListItemInfo) item2;
                        if (lazyListItemInfo2 != null) {
                            item2 = this.lazyListState;
                            float offset = (float) lazyListItemInfo2.getOffset();
                            AnimationSpec animationSpec = ComposeInteraction.tween(450, 0, ModuleSettingsView.getEASING_CURVE(), 2);
                            Continuation continuation = this;
                            this.payload = SpillingKt.nullOutSpilledVariable(lazyListItemInfo2);
                            this.label = 1;
                            if (ScrollExtensionsKt.animateScrollBy((ScrollableState) item2, offset, animationSpec, continuation) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                        } else {
                            item2 = this.lazyListState;
                            int count3 = this.count;
                            Continuation continuation2 = this;
                            this.payload = SpillingKt.nullOutSpilledVariable(lazyListItemInfo2);
                            this.label = 2;
                            if (ComposeUiReflectBridge.LazyListState_animateScrollToItem$default((LazyListState) item2, count3, 0, continuation2, 2, null) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                        }
                        break;
                    case 1:
                        LazyListItemInfo payload2 = (LazyListItemInfo) this.payload;
                        ResultKt.throwOnFailure(obj);
                        break;
                    case 2:
                        LazyListItemInfo payload3 = (LazyListItemInfo) this.payload;
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Continuation continuation) {
                return new PrimaryAsyncTask.CoroutineTask(this.lazyListState, this.count, continuation);
            }

            public final Object invokeSuspendBody(Continuation continuation) {
                return ((PrimaryAsyncTask.CoroutineTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj) {
                return this.invokeSuspendBody((Continuation) obj);
            }
        }
    }
