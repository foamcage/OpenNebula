package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.core.CubicBezierEasing;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import kotlinx.coroutines.flow.FlowKt;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.screen.settings.module.ModuleSettingsGridComponents;
import zip.nebula.client.ui.screen.settings.module.ModuleSettingsRootContent;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.surface.SettingHeaderTag;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ModuleSettingsView {

    public static final CubicBezierEasing EASING_CURVE = new CubicBezierEasing(0.2F, 0.0F, 0.0F, 1.0F);
    public static final RoundedCornerShape CORNER_SHAPE =
            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F));

    private ModuleSettingsView() {
    }

    public static final CubicBezierEasing getEASING_CURVE() {
        return EASING_CURVE;
    }

    @Composable
    public static final void renderSection(
            String str, boolean flag, Modifier modifier, Function2 block,
            Composer composer2, int idx, int defaultFlags
    ) {
        ModuleSettingsGridComponents.renderCategoryHeader(str, flag, modifier, block, composer2, idx, defaultFlags);
    }

    @Composable
    public static final void renderSection(
            ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action,
            Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        ModuleSettingsGridComponents.renderModuleCard(
                moduleBase, flag, flag2, action, modifier, composer2, idx, defaultFlags
        );
    }

    @Composable
    public static final void renderSection(
            ModuleBase moduleBase, Modifier modifier, long longVal,
            Composer composer2, int idx, int defaultFlags
    ) {
        ModuleSettingsGridComponents.renderModuleIcon(moduleBase, modifier, longVal, composer2, idx, defaultFlags);
    }

    @Composable
    public static final void renderSectionAlt(
            List list, boolean flag, ModuleBase moduleBase, Function1 callback,
            float floatVal, Composer composer2, int idx, int defaultFlags
    ) {
        ModuleSettingsGridComponents.renderModuleGrid(
                list, flag, moduleBase, callback, floatVal, composer2, idx, defaultFlags
        );
    }

    @Composable
    public static final void renderSectionAlt(
            String str, List list, boolean flag, ModuleBase moduleBase,
            Function1 callback, Composer composer2, int idx
    ) {
        ModuleSettingsGridComponents.renderCategorySection(str, list, flag, moduleBase, callback, composer2, idx);
    }

    @Composable
    public static final void renderSection(Composer composer2, int idx) {
        ModuleSettingsRootContent.renderRootView(composer2, idx);
    }

    @Composable
    public static final long resolveTimestampForModuleBase(ModuleBase moduleBase, Composer composer, int idx) {
        Color accentColor = moduleBase.getAccentColor();
        if (accentColor == null) {
            composer.startReplaceGroup(1632364742);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1022487942);
        composer.endReplaceGroup();
        long rawAccent = ComposeGraphics.colorUnbox(accentColor);
        boolean lightBg = ComposeGraphicsReflectBridge.ColorKt_luminance_8_81llA(
                ThemeColors.INSTANCE.background(composer, 6)
        ) > 0.5F;
        return lightBg
                ? ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(rawAccent, ComposeGraphics.colorBlack(), 0.35F)
                : rawAccent;
    }

    public static final int transformCount(int idx, int index) {
        return -idx * index / 16;
    }

    public static final int transformCountPrimary(int idx, int index) {
        return idx * index / 12;
    }

    public static final void processUiState(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void processUiStateAlt(MutableState state, ModuleBase moduleBase) {
        state.setValue(moduleBase);
    }

    public static final void processUiStateFallback(MutableState state, ModuleBase moduleBase) {
        state.setValue(moduleBase);
    }

    public static final ModuleBase resolveModuleBaseForUiStatePrimary(MutableState state) {
        return (ModuleBase) state.getValue();
    }

    public static final Pair resolvePairForLazyListState(LazyListState lazyListState) {
        return TuplesKt.to(lazyListState.getFirstVisibleItemIndex(), lazyListState.getFirstVisibleItemScrollOffset());
    }

    public static final Object resolvePayloadForModuleBase(ModuleBase moduleBase) {
        return moduleBase != null;
    }

    public static final Unit onFunction(Function1 callback, ModuleBase moduleBase) {
        callback.invoke(moduleBase);
        return Unit.INSTANCE;
    }

    public static final ContentTransform computeContentTransformPrimary(
            AnimatedContentTransitionScope animatedContentTransitionScope
    ) {
        int dir = animatedContentTransitionScope.getTargetState() != null ? 1 : -1;
        return animatedContentTransitionScope.using(
                AnimatedContentKt.togetherWith(
                        EnterExitTransitionKt.slideInHorizontally(
                                ComposeInteraction.tween(380, 0, EASING_CURVE, 2),
                                number -> transformCountPrimary(dir, KotlinReflectBridge.unboxInt(number))
                        ).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(260, 60, null, 4), 0.0F, 2)),
                        EnterExitTransitionKt.slideOutHorizontally(
                                ComposeInteraction.tween(260, 0, EASING_CURVE, 2),
                                number -> transformCount(dir, KotlinReflectBridge.unboxInt(number))
                        ).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2))
                ),
                null
        );
    }

    @Composable
    public static final Unit composeContent(
            String str, List list, String str2, ModuleBase moduleBase,
            Function1 callback, LazyItemScope lazyItemScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderSectionAlt(
                    str, list, Objects.equals(str2, str), moduleBase, callback,
                    composer, ModuleBase.STABILITY_FLAGS << 9
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onLookupMap(
            Map map, String str, ModuleBase moduleBase, Function1 callback, LazyListScope lazyListScope
    ) {
        for (Entry entry : (Iterable<Entry>) map.entrySet()) {
            String key = (String) entry.getKey();
            List value = (List) entry.getValue();
            Function3 itemSlot = ComposableLambdaKt.composableLambdaInstance(
                    1872884853, true,
                    (Function3) (scope, c, num) -> composeContent(
                            key, value, str, moduleBase, callback,
                            (LazyItemScope) scope, (Composer) c, ((Number) num).intValue()
                    )
            );
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, key, null, itemSlot, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static final Unit composeContent(
            String str, LinkedHashMap map, LazyListState lazyListState,
            ModuleNavigationState moduleNavigationState, List list, MutableState state, MutableState state2,
            AnimatedContentScope animatedContentScope, ModuleBase moduleBase, Composer composer, int idx
    ) {
        return ModuleSettingsRootContent.renderAnimatedModulePane(
                str, map, lazyListState, moduleNavigationState, list, state, state2,
                animatedContentScope, moduleBase, composer, idx
        );
    }

    public static final Unit composeContent(
            ModuleBase moduleBase, Modifier modifier, long longVal,
            int idx, int index, Composer composer, int changed
    ) {
        renderSection(moduleBase, modifier, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(
            ModuleBase moduleBase, Modifier modifier, long longVal,
            int idx, int index, Composer composer, int changed
    ) {
        renderSection(moduleBase, modifier, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(
            String str, List list, boolean flag, ModuleBase moduleBase,
            Function1 callback, int idx, Composer composer, int changed
    ) {
        renderSectionAlt(str, list, flag, moduleBase, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(
            ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action,
            Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderSection(
                moduleBase, flag, flag2, action, modifier, composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(
            List list, boolean flag, ModuleBase moduleBase, Function1 callback,
            float floatVal, int idx, int index, Composer composer, int changed
    ) {
        renderSectionAlt(
                list, flag, moduleBase, callback, floatVal, composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(
            String str, boolean flag, Modifier modifier, Function2 block,
            int idx, int index, Composer composer, int changed
    ) {
        renderSection(str, flag, modifier, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(
            String str, Map map, LazyListState lazyListState, String str2, ModuleBase moduleBase,
            Function1 callback, Function2 block, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        ModuleSettingsRootContent.renderModulesBrowserOrSearch(
                str, map, lazyListState, str2, moduleBase, callback, block, modifier,
                composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final class ModuleBaseTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;
        public int label;
        public final ModuleBase moduleBase;
        public final MutableState uiState;
        public final MutableState uiStatePrimary;

        public ModuleBaseTask(
                ModuleBase moduleBase2, MutableState uiState2, MutableState uiStatePrimary2, Continuation continuation
        ) {
            super(2, continuation);
            this.moduleBase = moduleBase2;
            this.uiState = uiState2;
            this.uiStatePrimary = uiStatePrimary2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    ModuleBase previous = ModuleSettingsView.resolveModuleBaseForUiStatePrimary(this.uiState);
                    ModuleSettingsView.processUiStateFallback(this.uiState, this.moduleBase);
                    if (this.moduleBase != null || previous == null) {
                        return Unit.INSTANCE;
                    }
                    ModuleSettingsView.processUiStateAlt(this.uiStatePrimary, previous);
                    long delayMs = DurationKt.toDuration(450, DurationUnit.MILLISECONDS);
                    this.coroutineSlot = SpillingKt.nullOutSpilledVariable(previous);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(delayMs, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ModuleSettingsView.processUiStateAlt(this.uiStatePrimary, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleBaseTask(this.moduleBase, this.uiState, this.uiStatePrimary, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ModuleBaseTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;
        public Object coroutineSlotPrimary;
        public int coroutineLabel;
        public int label;
        public final ModuleNavigationState context;
        public final SettingHeaderTag contextPrimary;
        public final Map lookupMap;
        public final SuspendEditGuard contextSecondary;
        public final Function0 function;
        public final MutableState uiState;
        public final LazyListState lazyListState;

        public AsyncTask(
                ModuleNavigationState context2, SettingHeaderTag contextPrimary2, Map lookupMap2,
                SuspendEditGuard contextSecondary2, Function0 function2, MutableState uiState2,
                LazyListState lazyListState2, Continuation continuation
        ) {
            super(2, continuation);
            this.context = context2;
            this.contextPrimary = contextPrimary2;
            this.lookupMap = lookupMap2;
            this.contextSecondary = contextSecondary2;
            this.function = function2;
            this.uiState = uiState2;
            this.lazyListState = lazyListState2;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            SettingHeaderTag requestTag;
            MutableState targetState;
            int targetIdx;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    requestTag = this.context.getCategoryScrollRequest();
                    if (requestTag == null
                            || requestTag == this.contextPrimary
                            || this.context.getSelectedModule() != null) {
                        return Unit.INSTANCE;
                    }
                    Integer resolvedIdx = (Integer) this.lookupMap.get(requestTag.getText());
                    if (resolvedIdx == null) {
                        return Unit.INSTANCE;
                    }
                    targetState = this.uiState;
                    targetIdx = resolvedIdx.intValue();
                    ModuleSettingsView.processUiState(targetState, requestTag.getText());
                    Function1 scrollStep = new LazyListStateTask(this.lazyListState, targetIdx, null);
                    this.coroutineSlot = SpillingKt.nullOutSpilledVariable(requestTag);
                    this.coroutineSlotPrimary = targetState;
                    this.coroutineLabel = targetIdx;
                    this.label = 1;
                    if (this.contextSecondary.runGuarded(this.function, scrollStep, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> {
                    targetIdx = this.coroutineLabel;
                    targetState = (MutableState) this.coroutineSlotPrimary;
                    requestTag = (SettingHeaderTag) this.coroutineSlot;
                    ResultKt.throwOnFailure(obj);
                }
                case 2 -> {
                    targetState = (MutableState) this.coroutineSlotPrimary;
                    ResultKt.throwOnFailure(obj);
                    ModuleSettingsView.processUiState(targetState, null);
                    return Unit.INSTANCE;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            long holdDuration = DurationKt.toDuration(1, DurationUnit.SECONDS);
            this.coroutineSlot = SpillingKt.nullOutSpilledVariable(requestTag);
            this.coroutineSlotPrimary = targetState;
            this.coroutineLabel = targetIdx;
            this.label = 2;
            if (KotlinStdlib.delayDuration(holdDuration, this) == coroutineSuspended) {
                return coroutineSuspended;
            }
            ModuleSettingsView.processUiState(targetState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(
                    this.context, this.contextPrimary, this.lookupMap, this.contextSecondary,
                    this.function, this.uiState, this.lazyListState, continuation
            );
        }

        public static final class LazyListStateTask extends SuspendLambda implements Function1<Object, Object> {

            public int label;
            public final LazyListState lazyListState;
            public final int coroutineLabel;

            public LazyListStateTask(LazyListState lazyListState2, int coroutineLabel2, Continuation continuation) {
                super(1, continuation);
                this.lazyListState = lazyListState2;
                this.coroutineLabel = coroutineLabel2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        this.label = 1;
                        Object scrolled = ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(
                                this.lazyListState, this.coroutineLabel, 0, this, 2, null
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
                return new LazyListStateTask(this.lazyListState, this.coroutineLabel, continuation);
            }

            public final Object executeAsync(Continuation continuation) {
                return ((LazyListStateTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj) {
                return this.executeAsync((Continuation) obj);
            }
        }
    }

    public static final class OrderedMapTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;
        public int label;
        public final LinkedHashMap orderedMap;
        public final Function0 function;
        public final SuspendEditGuard context;
        public final ModuleNavigationState contextPrimary;

        public OrderedMapTask(
                LinkedHashMap orderedMap2, Function0 function2, SuspendEditGuard context2,
                ModuleNavigationState contextPrimary2, Continuation continuation
        ) {
            super(2, continuation);
            this.orderedMap = orderedMap2;
            this.function = function2;
            this.context = context2;
            this.contextPrimary = contextPrimary2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    List categoryKeys = CollectionsKt.toList(this.orderedMap.keySet());
                    Flow flow = FlowKt.drop(SnapshotStateKt.snapshotFlow(this.function), 1);
                    FlowCollector collector = new EventCollector(this.context, categoryKeys, this.contextPrimary);
                    this.coroutineSlot = SpillingKt.nullOutSpilledVariable(categoryKeys);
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

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new OrderedMapTask(this.orderedMap, this.function, this.context, this.contextPrimary, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((OrderedMapTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final class EventCollector implements FlowCollector {

            public final SuspendEditGuard context;
            public final List items;
            public final ModuleNavigationState contextPrimary;

            public EventCollector(SuspendEditGuard context2, List items2, ModuleNavigationState contextPrimary2) {
                this.context = context2;
                this.items = items2;
                this.contextPrimary = contextPrimary2;
            }

            public final Object executeAsync(Pair pair, Continuation continuation) {
                if (!this.context.consumeExternalChange(pair)) {
                    return Unit.INSTANCE;
                }
                String category = (String) CollectionsKt.getOrNull(this.items, ((Number) pair.getFirst()).intValue());
                if (category != null) {
                    this.contextPrimary.setSelectedCategory(category);
                }
                return Unit.INSTANCE;
            }

            @Override
            public Object emit(Object obj, Continuation continuation) {
                return this.executeAsync((Pair) obj, continuation);
            }
        }
    }

    public static final class LayoutMeasurePolicy extends MeasurePolicyAdapter {

        public final float ratio;

        public LayoutMeasurePolicy(float ratio2) {
            this.ratio = ratio2;
        }

        @Override
        public final MeasureResult measure_3p2s80s(MeasureScope measureScope, List list, long longVal) {
            int gapX = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp(16.0F));
            int gapY = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp(16.0F));
            int minItemWidth = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, this.ratio);
            int maxWidth = ComposeUnits.constraintsMaxWidth(longVal);
            int columns = RangesKt.coerceAtLeast((maxWidth + gapX) / (minItemWidth + gapX), 1);
            int cellWidth = (maxWidth - (columns - 1) * gapX) / columns;

            List placeables = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            long childConstraints = ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(
                    longVal, cellWidth, cellWidth, 0, 0, 12, null
            );
            for (Object item : list) {
                placeables.add(ComposeLayout.measure((Measurable) item, childConstraints));
            }
            int rowCount = (int) Math.ceil((double) placeables.size() / (double) columns);
            int totalHeight = placeables.isEmpty()
                    ? 0
                    : rowCount * ((Placeable) placeables.get(0)).getHeight() + (rowCount - 1) * gapY;
            return ComposeLayout.layout(
                    measureScope, maxWidth, totalHeight, null,
                    scope -> onItems(placeables, columns, cellWidth, gapX, gapY, (PlacementScope) scope),
                    4
            );
        }

        public static final Unit onItems(
                List list, int columns, int cellWidth, int gapX, int gapY, PlacementScope placementScope
        ) {
            int idx = 0;
            for (Object item : list) {
                int current = idx++;
                if (current < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Placeable placeable = (Placeable) item;
                int row = current / columns;
                int col = current % columns;
                int x = col * (cellWidth + gapX);
                int y = row * (placeable.getHeight() + gapY);
                ComposeUiReflectBridge.Placeable$PlacementScope_placeRelative$default(
                        placementScope, placeable, x, y, 0.0F, 4, null
                );
            }
            return Unit.INSTANCE;
        }
    }
}
