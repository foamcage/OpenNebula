package zip.nebula.client.feature.debug;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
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
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.AnnotatedString.Builder;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.GenericFontFamily;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.hud.layout.HudResizeState;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class DebugLogsHudWidget {

    public static final float FACTOR;

    public static final float PRIMARY_FACTOR;

    public static final float SECONDARY_FACTOR;

    public static final float ALTERNATE_FACTOR;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1909940641);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CompositionLocal local_hud_resize_state = HudResizeLayout.getLOCAL_HUD_RESIZE_STATE();
            Object obj = composer2.consume(local_hud_resize_state);
            HudResizeState hudResizeState = (HudResizeState) obj;
            float amount = FACTOR;
            float extraWidth = hudResizeState.getExtraWidth();
            float amount2 = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(ComposeUnits.dpBox(ComposeUnits.dp(amount + extraWidth + 0.0F)), ComposeUnits.dpBox(SECONDARY_FACTOR)));
            float amount3 = PRIMARY_FACTOR;
            float extraHeight = hudResizeState.getExtraHeight();
            amount = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtLeast(ComposeUnits.dpBox(ComposeUnits.dp(amount3 + extraHeight + 0.0F)), ComposeUnits.dpBox(ALTERNATE_FACTOR)));
            final float captured1 = amount;
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(1024866057, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DebugLogsHudWidget.renderContent(amount2, captured1, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DebugLogsHudWidget.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-414949041);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            int index2 = 0;
            final Composer scopeComposer = composer2;
            Object remembered = ComposeStateUtils.remember(composer2, () -> EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, scopeComposer));
            CoroutineScope scope2 = (CoroutineScope) remembered;
            List list = DebugLogStore.INSTANCE.getObservableList().toList();
            int count = list.size();
            remembered = (DebugLogEntry) CollectionsKt.lastOrNull(list);
            Long val = remembered != null ? ((DebugLogEntry) remembered).getId() : null;
            remembered = val;
            boolean flag = composer2.changed(count) | composer2.changed(lazyListState) | composer2.changedInstance(list);
            boolean matched = false;
            Object cachedValue = composer2.rememberedValue();
            index2 = 0;
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                item = new DebugLogsHudWidget.AsyncTask(count, lazyListState, list, null);
                remembered = val;
                Function2 block = (Function2) item;
                composer2.updateRememberedValue(block);
                item = block;
            }
            EffectsKt.LaunchedEffect(remembered, (Function2) item, composer2, 0);
            index2 = 14 & index;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index3 = 6 | 112 & index2 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (count == 0) {
                composer2.startReplaceGroup(598033460);
                Modifier modifier3 = boxScope.align(Modifier.Companion, Alignment.Companion.getCenter());
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp = TextUnitKt.getSp(11);
                long color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("No debug logs yet", modifier3, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131048);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(598320241);
                remembered = resolveModifier(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), lazyListState, count, scope2);
                item = lazyListState;
                byte sizeDp = 4;
                boolean matched2 = false;
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp), 7, null);
                boolean matched3 = false;
                sizeDp = 2;
                matched2 = false;
                Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
                Object item2 = null;
                Object item3 = null;
                boolean matched4 = false;
                Object item4 = null;
                Object item5 = null;
                matched2 = composer2.changedInstance(list);
                Object cachedValue2 = composer2.rememberedValue();
                Object item6;
                if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                    item6 = cachedValue2;
                } else {
                    Object item7 = null;
                    Object item8 = null;
                    boolean matched5 = false;
                    Object item9 = null;
                    Object item10 = null;
                    Vertical vertical2 = vertical;
                    boolean matched6 = false;
                    PaddingValues paddingValues2 = paddingValues;
                    Modifier modifier4 = (Modifier) remembered;
                    Function1 callback = lazyListScope -> DebugLogsHudWidget.resolveItems(list, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                    remembered = modifier4;
                    item = lazyListState;
                    paddingValues = paddingValues2;
                    matched3 = matched6;
                    vertical = vertical2;
                    item2 = item10;
                    item3 = item9;
                    matched4 = matched5;
                    item4 = item8;
                    item5 = item7;
                    composer2.updateRememberedValue(callback);
                    item6 = callback;
                }
                LazyDslKt.LazyColumn((Modifier) remembered, (LazyListState) item, paddingValues, matched3, vertical, (Horizontal) item2, (FlingBehavior) item3, matched4, (OverscrollEffect) item4, (LazyLayoutCacheWindow) item5, (Function1) item6, composer2, 24960, 0, 1000);
                sizeDp = 4;
                matched2 = false;
                ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, ComposeUnits.dp((float) sizeDp), 0.0F, null, composer2, 24576 | 14 & index3, 54);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DebugLogsHudWidget.renderContentAlt(captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final Modifier resolveModifier(Modifier modifier, LazyListState lazyListState, int idx, CoroutineScope scope) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, idx, new DebugLogsHudWidget.PointerInputHandler(idx, lazyListState, scope));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(DebugLogEntry debugLogEntry, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1212500795);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(debugLogEntry) : composer2.changedInstance(debugLogEntry)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Builder builder = KotlinReflectBridge.newSynthetic(Builder.class, "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 1, null);
            Builder builder2 = builder;
            SpanStyle spanStyle = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.hudTextMuted(composer2, 6), 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, null, 65534, null);
            int index2 = builder.pushStyle(spanStyle);
            try {
                builder2.append(debugLogEntry.getTimestamp());
                String source = debugLogEntry.getSource();
                if (source != null) {
                    String str = source;
                    builder2.append(" [" + str + "]");
                }
                builder2.append(" ");
            } finally {
                builder.pop(index2);
            }
            builder2 = builder;
            spanStyle = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.hudTextPrimary(composer2, 6), 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, null, 65534, null);
            index2 = builder.pushStyle(spanStyle);
            try {
                builder2.append(debugLogEntry.getMessage());
            } finally {
                builder.pop(index2);
            }
            AnnotatedString annotatedString = builder.toAnnotatedString();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(10);
            long sp2 = TextUnitKt.getSp(13);
            GenericFontFamily monospace = FontFamily.Companion.getMonospace();
            ComposeUiReflectBridge.TextKt_Text_Z58ophY(annotatedString, modifier, 0L, null, sp, null, null, monospace, 0L, null, null, sp2, 0, true, 0, 0, null, null, body_style, composer2, 24624, 3120, 251756);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DebugLogsHudWidget.renderContent(debugLogEntry, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(float floatVal, float floatVal2, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            MacroHudComponents.renderSection(ComposeLayout.sizeWH(Modifier.Companion, floatVal, floatVal2), 0.0F, 0.0F, DebugLogsHudWidget.DebugLogHeaderComposable.INSTANCE.getComposableLambda(), composer, 3072, 6);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(List list, LazyListScope lazyListScope) {
        Function1 callback = DebugLogsHudWidget.GetId.INSTANCE;
        Function1 callback2 = DebugLogsHudWidget.Holder.INSTANCE;
        lazyListScope.items(list.size(), callback != null ? new DebugLogsHudWidget.PrimaryActionEntry(callback, list) : null, new DebugLogsHudWidget.ActionEntry(callback2, list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new DebugLogsHudWidget.AndroidxCompose(list)))));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(DebugLogEntry debugLogEntry, int idx, Composer composer, int changed) {
        renderSection(debugLogEntry, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void renderSectionPrimary(Modifier modifier, Composer composer, int idx, int defaultFlags) {
        renderSection(modifier, composer, idx, defaultFlags);
    }

    public static final void renderSectionPrimary(DebugLogEntry debugLogEntry, Composer composer, int idx) {
        renderSection(debugLogEntry, composer, idx);
    }

    static {
        short shortVal = 500;
        FACTOR = ComposeUnits.dp((float) shortVal);
        shortVal = 220;
        PRIMARY_FACTOR = ComposeUnits.dp((float) shortVal);
        shortVal = 180;
        SECONDARY_FACTOR = ComposeUnits.dp((float) shortVal);
        byte byteVal = 80;
        ALTERNATE_FACTOR = ComposeUnits.dp((float) byteVal);
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public ActionEntry(Function1 transformCallback2, List items2) {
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

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public AndroidxCompose(List items2) {
            this.items = items2;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object obj = this.items.get(idx);
                int index2 = 14 & index;
                DebugLogEntry debugLogEntry = (DebugLogEntry) obj;
                composer.startReplaceGroup(-1866303991);
                DebugLogsHudWidget.renderSectionPrimary(debugLogEntry, composer, DebugLogEntry.COUNT | 14 & index2 >> 3);
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderSection((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class GetId extends PropertyReference1Impl {

        public static final DebugLogsHudWidget.GetId INSTANCE = new DebugLogsHudWidget.GetId();

        public GetId() {
            super(DebugLogEntry.class, "id", "getId()J", 0);
        }

        @Override
        public Object get(Object obj) {
            return ((DebugLogEntry) obj).getId();
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public PrimaryActionEntry(Function1 transformCallback2, List items2) {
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

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final int count;

        public final LazyListState lazyListState;

        public final List items;

        public AsyncTask(int count2, LazyListState lazyListState2, List items2, Continuation continuation) {
            super(2, continuation);
            this.count = count2;
            this.lazyListState = lazyListState2;
            this.items = items2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.count <= 0) {
                        return Unit.INSTANCE;
                    }
                    Function1 callback = number -> DebugLogsHudWidget.AsyncTask.resolveTimestamp(((java.lang.Number) number).longValue());
                    Continuation continuation = this;
                    this.label = 1;
                    if (MonotonicFrameClockKt.withFrameNanos(callback, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 2:
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            LazyListState lazyListState2 = this.lazyListState;
            int lastIndex = CollectionsKt.getLastIndex(this.items);
            Continuation continuation2 = this;
            this.label = 2;
            return ComposeUiReflectBridge.LazyListState_scrollToItem$default(lazyListState2, lastIndex, 0, continuation2, 2, null) == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DebugLogsHudWidget.AsyncTask(this.count, this.lazyListState, this.items, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((DebugLogsHudWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit resolveTimestamp(long longVal) {
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class Holder implements Function1 {

        public static final DebugLogsHudWidget.Holder INSTANCE = new DebugLogsHudWidget.Holder();

        public final Void resolveVoid(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoid(obj);
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final int count;

        public final LazyListState lazyListState;

        public final CoroutineScope coroutineScope;

        public PointerInputHandler(int count2, LazyListState lazyListState2, CoroutineScope coroutineScope2) {
            this.count = count2;
            this.lazyListState = lazyListState2;
            this.coroutineScope = coroutineScope2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new DebugLogsHudWidget.PointerInputHandler.PointerGestureTask(this.count, this.lazyListState, this.coroutineScope, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class PointerGestureTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final int count;

            public final LazyListState lazyListState;

            public final CoroutineScope coroutineScope;

            public PointerGestureTask(int count2, LazyListState lazyListState2, CoroutineScope coroutineScope2, Continuation continuation) {
                super(2, continuation);
                this.count = count2;
                this.lazyListState = lazyListState2;
                this.coroutineScope = coroutineScope2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item2;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Initial = PointerEventPass.Initial;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item2 = receiver2.awaitPointerEvent(Initial, continuation);
                        if (item2 == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item2 = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item2;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion)) && this.count != 0) {
                        item2 = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                        float amount;
                        if (item2 != null) {
                            long val = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0((PointerInputChange) item2);
                            int idx = (int) (val & 4294967295L);
                            amount = Float.intBitsToFloat(idx);
                        } else {
                            amount = 0.0F;
                        }
                        float amount2 = amount;
                        if (amount2 != 0.0F) {
                            int index = amount2 > 0.0F ? 1 : -1;
                            int index2 = RangesKt.coerceIn(this.lazyListState.getFirstVisibleItemIndex() + index * 5, 0, this.count - 1);
                            Iterable changes = pointerEvent.getChanges();
                            for (Object item : changes) {
                                PointerInputChange pointerInputChange = (PointerInputChange) item;
                                pointerInputChange.consume();
                            }
                            CoroutineUtils.launch(this.coroutineScope, new DebugLogsHudWidget.PointerInputHandler.PointerGestureTask.AsyncTask(this.lazyListState, index2, null));
                        }
                    }
                    PointerEventPass Initial2 = PointerEventPass.Initial;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item2 = receiver2.awaitPointerEvent(Initial2, continuation2);
                } while (item2 != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                DebugLogsHudWidget.PointerInputHandler.PointerGestureTask pointerGestureTask = new DebugLogsHudWidget.PointerInputHandler.PointerGestureTask(this.count, this.lazyListState, this.coroutineScope, continuation);
                pointerGestureTask.receiver = obj;
                return pointerGestureTask;
            }

            public final Object invokeSuspendBody(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((DebugLogsHudWidget.PointerInputHandler.PointerGestureTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeSuspendBody((AwaitPointerEventScope) obj, (Continuation) obj2);
            }

            public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public final LazyListState lazyListState;

                public final int count;

                public AsyncTask(LazyListState lazyListState2, int count2, Continuation continuation) {
                    super(2, continuation);
                    this.lazyListState = lazyListState2;
                    this.count = count2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            LazyListState lazyListState2 = this.lazyListState;
                            int count2 = this.count;
                            Continuation continuation = this;
                            this.label = 1;
                            if (ComposeUiReflectBridge.LazyListState_scrollToItem$default(lazyListState2, count2, 0, continuation, 2, null) == coroutineSuspended) {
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
                    return new DebugLogsHudWidget.PointerInputHandler.PointerGestureTask.AsyncTask(this.lazyListState, this.count, continuation);
                }

                public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
                    return ((DebugLogsHudWidget.PointerInputHandler.PointerGestureTask.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
                }
            }
        }
    }

   public final static class DebugLogHeaderComposable {
      public static final DebugLogsHudWidget.DebugLogHeaderComposable INSTANCE = new DebugLogsHudWidget.DebugLogHeaderComposable();
      public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(184466901, false, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DebugLogsHudWidget.DebugLogHeaderComposable.renderContent((androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableLambda() {
         return composableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(BoxScope boxScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 24;
            modifier3 = ComposeLayout.height(modifier3, ComposeUnits.dp((float)sizeDp2));
            sizeDp2 = 8;
            Modifier modifier4 = ComposeLayout.paddingHVDefault(modifier3, ComposeUnits.dp((float)sizeDp2), 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = spaceBetween;
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier4);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(12);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "Debug Logs", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24582, 0, 131050
            );
            String str = String.valueOf(DebugLogStore.INSTANCE.getObservableList().size());
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp2 = TextUnitKt.getSp(10);
            long color2 = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str, null, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050
            );
            composer.endNode();
            modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 8;
            DebugLogsHudWidget.renderSectionPrimary(
               ComposeLayout.paddingHVDefault(modifier3, ComposeUnits.dp((float)sizeDp3), 0.0F, 2), composer, 6, 0
            );
            composer.endNode();
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
