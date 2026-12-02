package zip.nebula.client.ui.widget.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.PriorityListSettingState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.ui.widget.primitive.PriorityListActiveUi;
import zip.nebula.client.ui.widget.primitive.PriorityListRowUi;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class PriorityListSettingWidget {

    public static final float ROW_HEIGHT_DP;

    public static final float ROW_STEP_DP;

    public static final RoundedCornerShape CARD_CORNER_SHAPE;

    static {
        ROW_HEIGHT_DP = ComposeUnits.dp(48.0F);
        ROW_STEP_DP = ComposeUnits.dp(56.0F);
        CARD_CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
    }

    public static final float getROW_HEIGHT_DP() {
        return ROW_HEIGHT_DP;
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPrioritySetting(
        PriorityListSettingState priorityListSettingState,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(2086710145);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, priorityListSettingState, 4, 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            State state = priorityListSettingState.observeAsState(
                composer2, PriorityListSettingState.COMPOSE_STABILITY | 14 & index
            );
            String[] optionLabels = priorityListSettingState.getOptionLabels();
            List optionIcons = priorityListSettingState.getOptionIcons();
            List list = ArraysKt.toList(readSelectedIds(state));
            MutableState expandedState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(false)
            );
            boolean settingChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changed(priorityListSettingState));
            Function1 mutateCallback = (Function1) ComposeStateUtils.remember(
                composer2,
                settingChanged,
                () -> (Function1) (callback -> mutateSelection(priorityListSettingState, (Function1) callback))
            );
            String name = priorityListSettingState.getSetting().getName();
            String description = priorityListSettingState.getSetting().getDescription();
            boolean expanded = isExpanded(expandedState);
            RouteDropdownMenu.renderPanel(
                name,
                description,
                expanded,
                ComposableLambdaKt.rememberComposableLambda(
                    312418914,
                    true,
                    (Function2) (composer, number) -> renderHeaderTrailing(
                        list, optionLabels, expandedState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    548588737,
                    true,
                    (Function2) (composer, number) -> renderExpandedContent(
                        list, optionLabels, optionIcons, mutateCallback,
                        (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                modifier,
                composer2,
                27648 | 458752 & index << 12,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier captured1 = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposePrioritySetting(
                priorityListSettingState, captured1, idx, defaultFlags,
                (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static void shiftItemOrder(List list, int optionId, int offset) {
        int index = list.indexOf(optionId);
        if (index < 0) {
            return;
        }
        int targetIndex = index + offset;
        if (targetIndex >= 0 && targetIndex < list.size()) {
            list.add(targetIndex, list.remove(index));
        }
    }

    private static int[] readSelectedIds(State state) {
        return (int[]) state.getValue();
    }

    private static boolean isExpanded(MutableState state) {
        return (Boolean) state.getValue();
    }

    private static void setExpanded(MutableState state, boolean expanded) {
        state.setValue(expanded);
    }

    public static final Unit mutateSelection(PriorityListSettingState priorityListSettingState, Function1 callback) {
        List list = ArraysKt.toMutableList((int[]) priorityListSettingState.getSetting().getValue());
        callback.invoke(list);
        priorityListSettingState.updateValue(CollectionsKt.toIntArray(list));
        return Unit.INSTANCE;
    }

    public static final CharSequence formatRankedOption(String[] strs, IndexedValue indexed) {
        int idx = indexed.component1();
        int optionId = ((Number) indexed.component2()).intValue();
        return (idx + 1) + ". " + strs[optionId];
    }

    public static final Unit toggleExpanded(MutableState state) {
        setExpanded(state, !isExpanded(state));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderHeaderTrailing(
        List list, String[] strs, MutableState state, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String countLabel = list.size() + " / " + strs.length;
            boolean hasItems = !list.isEmpty();
            Iterable indexedItems = CollectionsKt.withIndex(list);
            boolean labelsChanged = composer.changedInstance(strs);
            Object cachedFormatter = composer.rememberedValue();
            Function1 formatter;
            if (!labelsChanged && cachedFormatter != Composer.Companion.getEmpty()) {
                formatter = (Function1) cachedFormatter;
            } else {
                formatter = indexed -> formatRankedOption(strs, (IndexedValue) indexed);
                composer.updateRememberedValue(formatter);
            }
            String joined = KotlinStringUtils.joinToString(indexedItems, ", ", formatter);
            String summaryText = joined.isEmpty() ? "None selected" : joined;
            Function0 toggleAction = (Function0) ComposeStateUtils.remember(
                composer, () -> (Function0) (() -> toggleExpanded(state))
            );
            RouteDropdownMenu.renderPanelAlt(
                countLabel, hasItems, summaryText, list.isEmpty(), isExpanded(state), toggleAction, 0.0F,
                composer, 196608, 64
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit clearSelectedList(List list) {
        list.clear();
        return Unit.INSTANCE;
    }

    public static final Unit onClearAllClicked(Function1 callback) {
        callback.invoke((Function1) list -> clearSelectedList((List) list));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderExpandedBody(
        List list, String[] strs, List list2, Function1 callback, ColumnScope columnScope, Composer composer2, int idx
    ) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(columnScope) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            short mask = 384;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getCenterVertically(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            NebulaUiPrimitives.renderSection(
                "Priority", ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0
            );
            boolean callbackChanged = composer2.changed(callback);
            Object cachedClear = composer2.rememberedValue();
            Function0 clearAction;
            if (!callbackChanged && cachedClear != Composer.Companion.getEmpty()) {
                clearAction = (Function0) cachedClear;
            } else {
                clearAction = () -> onClearAllClicked(callback);
                composer2.updateRememberedValue(clearAction);
            }
            RouteDropdownMenu.renderPanel("Clear", "trash-2", !list.isEmpty(), clearAction, true, composer2, 24630, 0);
            composer2.endNode();
            PriorityListActiveUi.renderActivePriorityList(list, strs, list2, callback, composer2, 0);
            EnterTransition enterAvail = ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(
                null, null, false, null, 15, null
            ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3));
            ExitTransition exitAvail = ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(
                null, null, false, null, 15, null
            ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3));
            AnimatedVisibilityKt.AnimatedVisibility(
                columnScope,
                list.size() < strs.length,
                null,
                enterAvail,
                exitAvail,
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    1431547107,
                    true,
                    (Function3) (visScope, composer, number) -> PriorityListRowUi.renderAvailableSection(
                        strs, list, list2, callback,
                        (AnimatedVisibilityScope) visScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1600512 | 14 & index,
                18
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderExpandedContent(
        List list, String[] strs, List list2, Function1 callback, Composer composer2, int idx
    ) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            RouteDropdownMenu.renderPanel(
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    1272448699,
                    true,
                    (Function3) (columnScope, composer, number) -> renderExpandedBody(
                        list, strs, list2, callback,
                        (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48,
                1
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit recomposePrioritySetting(
        PriorityListSettingState priorityListSettingState, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderPrioritySetting(
            priorityListSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Object extractItemKey(int idx, int optionId) {
        return optionId;
    }

    public static final Unit populatePriorityLazyList(
        List list, String[] strs, List list2, Function1 callback, LazyListScope lazyListScope
    ) {
        return PriorityListActiveUi.populatePriorityLazyList(list, strs, list2, callback, lazyListScope);
    }

    public static final Unit recomposeActivePriorityList(
        List list, String[] strs, List list2, Function1 callback, int idx, Composer composer, int changed
    ) {
        PriorityListActiveUi.renderActivePriorityList(
            list, strs, list2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final void renderPriorityRowBridge(
        int idx, String str, String str2, boolean flag, Function1 callback, Function0 action, Composer composer, int changed
    ) {
        PriorityListRowUi.renderPriorityRow(idx, str, str2, flag, callback, action, composer, changed);
    }

    public static final void shiftItemOrderBridge(List list, int idx, int index) {
        shiftItemOrder(list, idx, index);
    }
}
