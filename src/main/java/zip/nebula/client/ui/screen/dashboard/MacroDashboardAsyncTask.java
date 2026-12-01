package zip.nebula.client.ui.screen.dashboard;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.gestures.ScrollableState;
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
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListLayoutInfo;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.reflect.KFunction;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.core.SpotlightEntry;
import zip.nebula.client.ui.screen.core.SpotlightIndexBuilder;

public final class MacroDashboardAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int count;

        public int secondaryCount;

        public int altCount;

        public int fallbackCount;

        public int extraCount;

        public int auxCount;

        public int extendedCount;

        public int deferredCount;

        public Object state;

        public Object secondaryState;

        public Object altState;

        public Object fallbackState;

        public int label;

        public final Integer pendingCount;

        public final List items;

        public final boolean enabled;

        public final int cachedCount;

        public final LazyListState lazyListState;

        public MacroDashboardAsyncTask(Integer pendingCount2, List items2, boolean enabled2, int cachedCount2, LazyListState lazyListState2, Continuation continuation) {
            super(2, continuation);
            this.pendingCount = pendingCount2;
            this.items = items2;
            this.enabled = enabled2;
            this.cachedCount = cachedCount2;
            this.lazyListState = lazyListState2;
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int idx;
            int index;
            int index2;
            LazyListState lazyListState2;
            int index3;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Integer pendingCount2 = this.pendingCount;
                    if (pendingCount2 == null) {
                        return Unit.INSTANCE;
                    }
                    List items2 = this.items;
                    int index4 = pendingCount2.intValue();
                    boolean flag = false;
                    Integer intVal = ((0 <= index4) && (index4 < items2.size())) ? pendingCount2 : null;
                    if (intVal == null) {
                        return Unit.INSTANCE;
                    }
                    idx = intVal;
                    index = MacroDashboardPanel.resolveCountSecondary(this.enabled, this.cachedCount, idx);
                    index2 = 3;
                    lazyListState2 = this.lazyListState;
                    index3 = 0;
                    if (index3 >= index2) {
                        return Unit.INSTANCE;
                    }
                    break;
                case 1:
                    boolean matched = false;
                    int extraCount2 = this.extraCount;
                    index3 = this.fallbackCount;
                    index2 = this.altCount;
                    index = this.secondaryCount;
                    idx = this.count;
                    List altState2 = (List) this.altState;
                    LazyListLayoutInfo secondaryState2 = (LazyListLayoutInfo) this.secondaryState;
                    lazyListState2 = (LazyListState) this.state;
                    ResultKt.throwOnFailure(obj);
                    if (++index3 >= index2) {
                        return Unit.INSTANCE;
                    }
                    break;
                case 2:
                    boolean matched2 = false;
                    int deferredCount2 = this.deferredCount;
                    int extendedCount2 = this.extendedCount;
                    int auxCount2 = this.auxCount;
                    int extraCount3 = this.extraCount;
                    index3 = this.fallbackCount;
                    index2 = this.altCount;
                    index = this.secondaryCount;
                    idx = this.count;
                    LazyListItemInfo fallbackState2 = (LazyListItemInfo) this.fallbackState;
                    List altState3 = (List) this.altState;
                    LazyListLayoutInfo secondaryState3 = (LazyListLayoutInfo) this.secondaryState;
                    lazyListState2 = (LazyListState) this.state;
                    ResultKt.throwOnFailure(obj);
                    Function1 callback = number -> MacroDashboardAsyncTask.resolveTimestampSecondary(((java.lang.Number) number).longValue());
                    this.state = lazyListState2;
                    this.secondaryState = SpillingKt.nullOutSpilledVariable(secondaryState3);
                    this.altState = SpillingKt.nullOutSpilledVariable(altState3);
                    this.fallbackState = SpillingKt.nullOutSpilledVariable(fallbackState2);
                    this.count = idx;
                    this.secondaryCount = index;
                    this.altCount = index2;
                    this.fallbackCount = index3;
                    this.extraCount = extraCount3;
                    this.auxCount = auxCount2;
                    this.extendedCount = extendedCount2;
                    this.deferredCount = deferredCount2;
                    this.label = 3;
                    if (MonotonicFrameClockKt.withFrameNanos(callback, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    if (++index3 >= index2) {
                        return Unit.INSTANCE;
                    }
                    break;
                case 3:
                    boolean matched3 = false;
                    int deferredCount3 = this.deferredCount;
                    int extendedCount3 = this.extendedCount;
                    int auxCount3 = this.auxCount;
                    int extraCount4 = this.extraCount;
                    index3 = this.fallbackCount;
                    index2 = this.altCount;
                    index = this.secondaryCount;
                    idx = this.count;
                    LazyListItemInfo fallbackState3 = (LazyListItemInfo) this.fallbackState;
                    List altState4 = (List) this.altState;
                    LazyListLayoutInfo secondaryState4 = (LazyListLayoutInfo) this.secondaryState;
                    lazyListState2 = (LazyListState) this.state;
                    ResultKt.throwOnFailure(obj);
                    if (++index3 >= index2) {
                        return Unit.INSTANCE;
                    }
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                LazyListLayoutInfo layoutInfo = lazyListState2.getLayoutInfo();
                List visibleItemsInfo = layoutInfo.getVisibleItemsInfo();
                if (visibleItemsInfo.isEmpty()) {
                    ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState2, index, 0, 2, null);
                    Function1 callback2 = number -> MacroDashboardAsyncTask.resolveTimestamp(((java.lang.Number) number).longValue());
                    this.state = lazyListState2;
                    this.secondaryState = SpillingKt.nullOutSpilledVariable(layoutInfo);
                    this.altState = SpillingKt.nullOutSpilledVariable(visibleItemsInfo);
                    this.fallbackState = null;
                    this.count = idx;
                    this.secondaryCount = index;
                    this.altCount = index2;
                    this.fallbackCount = index3;
                    this.extraCount = index3;
                    this.label = 1;
                    if (MonotonicFrameClockKt.withFrameNanos(callback2, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    if (++index3 >= index2) {
                        return Unit.INSTANCE;
                    }
                } else {
                    int index5 = layoutInfo.getViewportStartOffset() + layoutInfo.getBeforeContentPadding();
                    int index6 = layoutInfo.getViewportEndOffset() - layoutInfo.getAfterContentPadding();
                    Iterable iterable = visibleItemsInfo;
                    Iterator it = iterable.iterator();
                    Object item;
                    item = null;
                    while (it.hasNext()) {
                            Object item2 = it.next();
                            LazyListItemInfo lazyListItemInfo = (LazyListItemInfo) item2;
                            if (lazyListItemInfo.getIndex() != index) {
                                continue;
                            }
                            item = item2;
                            break;
                        }
                    LazyListItemInfo lazyListItemInfo2 = (LazyListItemInfo) item;
                    int index7;
                    if (lazyListItemInfo2 != null && lazyListItemInfo2.getOffset() < index5) {
                        index7 = lazyListItemInfo2.getOffset() - index5;
                    } else if (lazyListItemInfo2 != null) {
                        if (lazyListItemInfo2.getOffset() + lazyListItemInfo2.getSize() > index6) {
                            index7 = lazyListItemInfo2.getOffset() + lazyListItemInfo2.getSize() - index6;
                        } else if (lazyListItemInfo2 != null) {
                            index7 = 0;
                        } else if (index < ((LazyListItemInfo) CollectionsKt.first(visibleItemsInfo)).getIndex()) {
                            LazyListItemInfo lazyListItemInfo3 = (LazyListItemInfo) CollectionsKt.first(visibleItemsInfo);
                            int index8 = lazyListItemInfo3.getIndex() - index;
                            index7 = lazyListItemInfo3.getOffset() - index8 * (lazyListItemInfo3.getSize() + layoutInfo.getMainAxisItemSpacing()) - index5;
                        } else {
                            LazyListItemInfo lazyListItemInfo4 = (LazyListItemInfo) CollectionsKt.last(visibleItemsInfo);
                            int index9 = index - lazyListItemInfo4.getIndex();
                            index7 = lazyListItemInfo4.getOffset() + lazyListItemInfo4.getSize() + index9 * (lazyListItemInfo4.getSize() + layoutInfo.getMainAxisItemSpacing()) - index6;
                        }
                    } else if (lazyListItemInfo2 != null) {
                        index7 = 0;
                    } else if (index < ((LazyListItemInfo) CollectionsKt.first(visibleItemsInfo)).getIndex()) {
                        LazyListItemInfo lazyListItemInfo5 = (LazyListItemInfo) CollectionsKt.first(visibleItemsInfo);
                        int index10 = lazyListItemInfo5.getIndex() - index;
                        index7 = lazyListItemInfo5.getOffset() - index10 * (lazyListItemInfo5.getSize() + layoutInfo.getMainAxisItemSpacing()) - index5;
                    } else {
                        LazyListItemInfo lazyListItemInfo6 = (LazyListItemInfo) CollectionsKt.last(visibleItemsInfo);
                        int index11 = index - lazyListItemInfo6.getIndex();
                        index7 = lazyListItemInfo6.getOffset() + lazyListItemInfo6.getSize() + index11 * (lazyListItemInfo6.getSize() + layoutInfo.getMainAxisItemSpacing()) - index6;
                    }
                    int index12 = index7;
                    if (index12 == 0) {
                        return Unit.INSTANCE;
                    }
                    item = lazyListState2;
                    float amount = (float) index12;
                    this.state = lazyListState2;
                    this.secondaryState = SpillingKt.nullOutSpilledVariable(layoutInfo);
                    this.altState = SpillingKt.nullOutSpilledVariable(visibleItemsInfo);
                    this.fallbackState = SpillingKt.nullOutSpilledVariable(lazyListItemInfo2);
                    this.count = idx;
                    this.secondaryCount = index;
                    this.altCount = index2;
                    this.fallbackCount = index3;
                    this.extraCount = index3;
                    this.auxCount = index5;
                    this.extendedCount = index6;
                    this.deferredCount = index12;
                    this.label = 2;
                    if (ComposeUiReflectBridge.ScrollExtensionsKt_animateScrollBy$default((ScrollableState) item, amount, null, this, 2, null) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    item = ((kotlin.jvm.functions.Function1) number -> MacroDashboardAsyncTask.resolveTimestampSecondary(((java.lang.Number) number).longValue()));
                    this.state = lazyListState2;
                    this.secondaryState = SpillingKt.nullOutSpilledVariable(layoutInfo);
                    this.altState = SpillingKt.nullOutSpilledVariable(visibleItemsInfo);
                    this.fallbackState = SpillingKt.nullOutSpilledVariable(lazyListItemInfo2);
                    this.count = idx;
                    this.secondaryCount = index;
                    this.altCount = index2;
                    this.fallbackCount = index3;
                    this.extraCount = index3;
                    this.auxCount = index5;
                    this.extendedCount = index6;
                    this.deferredCount = index12;
                    this.label = 3;
                    if (MonotonicFrameClockKt.withFrameNanos((Function1) item, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    if (++index3 >= index2) {
                        return Unit.INSTANCE;
                    }
                }
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MacroDashboardAsyncTask(this.pendingCount, this.items, this.enabled, this.cachedCount, this.lazyListState, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MacroDashboardAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit resolveTimestamp(long longVal) {
            return Unit.INSTANCE;
        }

        public static final Unit resolveTimestampSecondary(long longVal) {
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
