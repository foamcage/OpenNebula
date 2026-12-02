package zip.nebula.client.ui.widget.primitive;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.PriorityListSettingWidget;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class PriorityListActiveUi {

    private PriorityListActiveUi() {
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    private static float readListHeightDp(State state) {
        return ComposeUnits.dpUnbox((Dp) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderActivePriorityList(
        List list, String[] strs, List list2, Function1 callback, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(1771852021);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, list, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(strs) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= dirtyFlag(composer2, idx, 512, list2, 256, 128);
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            float targetHeight = list.isEmpty()
                ? PriorityListSettingWidget.ROW_STEP_DP
                : ComposeUnits.dp(PriorityListSettingWidget.ROW_HEIGHT_DP * (float) list.size());
            State heightState = ComposeUiReflectBridge.AnimateAsStateKt_animateDpAsState_AjpBEmI(
                targetHeight, null, null, null, composer2, 0, 14
            );
            Modifier cardMod = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                        ComposeLayout.height(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            readListHeightDp(heightState)
                        ),
                        NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, cardMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            EnterTransition enterTransition = ComposeInteraction.fadeIn(null, 0.0F, 3);
            ExitTransition exitTransition = ComposeInteraction.fadeOut(null, 0.0F, 3);
            AnimatedVisibilityKt.AnimatedVisibility(
                list.isEmpty(),
                boxScope.align(Modifier.Companion, Alignment.Companion.getCenter()),
                enterTransition,
                exitTransition,
                null,
                EmptySelectionHint.INSTANCE.getEmptyHintContent(),
                composer2,
                200064,
                16
            );
            Modifier lazyMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean listContentChanged = ((index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(list)))
                | composer2.changedInstance(strs)
                | ((index & 896) == 256 || ((index & 512) != 0 && composer2.changedInstance(list2)))
                | ((index & 7168) == 2048);
            Object cachedListBuilder = composer2.rememberedValue();
            Function1 listBuilder;
            if (!listContentChanged && cachedListBuilder != Composer.Companion.getEmpty()) {
                listBuilder = (Function1) cachedListBuilder;
            } else {
                listBuilder = lazyListScope -> PriorityListSettingWidget.populatePriorityLazyList(
                    list, strs, list2, callback, (LazyListScope) lazyListScope
                );
                composer2.updateRememberedValue(listBuilder);
            }
            LazyDslKt.LazyColumn(
                lazyMod,
                (LazyListState) null,
                (PaddingValues) null,
                false,
                (Vertical) null,
                (Horizontal) null,
                (FlingBehavior) null,
                false,
                (OverscrollEffect) null,
                (LazyLayoutCacheWindow) null,
                listBuilder,
                composer2,
                12582918,
                0,
                894
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) ->
                PriorityListSettingWidget.recomposeActivePriorityList(
                    list, strs, list2, callback, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static Unit populatePriorityLazyList(
        List list, String[] strs, List list2, Function1 callback, LazyListScope lazyListScope
    ) {
        Function2 keyFn = (number, number2) -> PriorityListSettingWidget.extractItemKey(
            KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2)
        );
        lazyListScope.items(
            list.size(),
            new IndexedKeyAdapter(keyFn, list),
            new DefaultContentTypeAdapter(list),
            (Function4) ComposableLambdaKt.composableLambdaInstance(
                2039820996, true, new PriorityItemContent(list, strs, list2, list, callback)
            )
        );
        return Unit.INSTANCE;
    }

    public static final class IndexedKeyAdapter implements Function1 {

        public final Function2 keySelector;

        public final List items;

        public IndexedKeyAdapter(Function2 keySelector2, List items2) {
            this.keySelector = keySelector2;
            this.items = items2;
        }

        public final Object selectKey(int idx) {
            return this.keySelector.invoke(idx, this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.selectKey(((Number) obj).intValue());
        }
    }

    public static final class PriorityItemContent implements Function4 {

        public final List selectedIds;

        public final String[] optionLabels;

        public final List optionDescriptions;

        public final List visibleSelectedIds;

        public final Function1 onMutateSelection;

        public PriorityItemContent(
            List selectedIds2,
            String[] optionLabels2,
            List optionDescriptions2,
            List visibleSelectedIds2,
            Function1 onMutateSelection2
        ) {
            this.selectedIds = selectedIds2;
            this.optionLabels = optionLabels2;
            this.optionDescriptions = optionDescriptions2;
            this.visibleSelectedIds = visibleSelectedIds2;
            this.onMutateSelection = onMutateSelection2;
        }

        @Composable
        public final void renderItem(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(
                        2039820996, index, -1,
                        "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)"
                    );
                }
                int index2 = 14 & index | 112 & index;
                int optionId = ((Number) this.selectedIds.get(idx)).intValue();
                composer.startReplaceGroup(885587044);
                Modifier itemMod = ComposeLayout.height(
                    ComposeUiReflectBridge.LazyItemScope_animateItem$default(
                        lazyItemScope, Modifier.Companion, null, null, null, 7, null
                    ),
                    PriorityListSettingWidget.getROW_HEIGHT_DP()
                );
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, itemMod);
                BoxScope boxScope = BoxScopeInstance.INSTANCE;
                String label = this.optionLabels[optionId];
                String iconPath = (String) CollectionsKt.getOrNull(this.optionDescriptions, optionId);
                boolean isLast = idx == CollectionsKt.getLastIndex(this.visibleSelectedIds);
                boolean optionChanged = ((index2 & 896 ^ 384) > 256 && composer.changed(optionId))
                    || (index2 & 384) == 256;
                boolean actionDirty = composer.changed(this.onMutateSelection) | optionChanged;
                Object cachedReorder = composer.rememberedValue();
                Function1 reorderAction;
                if (!actionDirty && cachedReorder != Composer.Companion.getEmpty()) {
                    reorderAction = (Function1) cachedReorder;
                } else {
                    reorderAction = new ReorderOptionAction(this.onMutateSelection, optionId);
                    composer.updateRememberedValue(reorderAction);
                }
                Object cachedRemove = composer.rememberedValue();
                Function0 removeAction;
                if (!actionDirty && cachedRemove != Composer.Companion.getEmpty()) {
                    removeAction = (Function0) cachedRemove;
                } else {
                    removeAction = new RemoveOptionAction(this.onMutateSelection, optionId);
                    composer.updateRememberedValue(removeAction);
                }
                PriorityListSettingWidget.renderPriorityRowBridge(
                    idx, label, iconPath, isLast, reorderAction, removeAction, composer, 14 & index2 >> 3
                );
                if (idx > 0) {
                    composer.startReplaceGroup(939920192);
                    Modifier divBoxMod = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
                    MeasurePolicy divPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                    ComposeLayoutHelpers.beginLayoutNode(composer, divPolicy, divBoxMod);
                    NebulaUiPrimitives.renderSectionAlt(
                        ComposeUnits.dp(14.0F), ComposeUnits.dp(14.0F), composer, 54, 0
                    );
                    composer.endNode();
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(940117197);
                    composer.endReplaceGroup();
                }
                composer.endNode();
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
            this.renderItem(
                (LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class DefaultContentTypeAdapter implements Function1 {

        public final List items;

        public DefaultContentTypeAdapter(List items2) {
            this.items = items2;
        }

        public final Object resolveContentType(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveContentType(((Number) obj).intValue());
        }
    }

    public static final class RemoveOptionAction implements Function0 {

        public final Function1 onMutateSelection;

        public final int optionId;

        public RemoveOptionAction(Function1 onMutateSelection2, int optionId2) {
            this.onMutateSelection = onMutateSelection2;
            this.optionId = optionId2;
        }

        public final void removeOption() {
            this.onMutateSelection.invoke(new RemoveOptionMutation(this.optionId));
        }

        @Override
        public Object invoke() {
            this.removeOption();
            return Unit.INSTANCE;
        }

        public static final class RemoveOptionMutation implements Function1 {

            public final int optionId;

            public RemoveOptionMutation(int optionId2) {
                this.optionId = optionId2;
            }

            public final void applyRemoval(List list) {
                list.remove(Integer.valueOf(this.optionId));
            }

            @Override
            public Object invoke(Object obj) {
                this.applyRemoval((List) obj);
                return Unit.INSTANCE;
            }
        }
    }

    public static final class ReorderOptionAction implements Function1 {

        public final Function1 onMutateSelection;

        public final int optionId;

        public ReorderOptionAction(Function1 onMutateSelection2, int optionId2) {
            this.onMutateSelection = onMutateSelection2;
            this.optionId = optionId2;
        }

        public final void reorderByDelta(int idx) {
            this.onMutateSelection.invoke(new ShiftOptionMutation(this.optionId, idx));
        }

        @Override
        public Object invoke(Object obj) {
            this.reorderByDelta(((Number) obj).intValue());
            return Unit.INSTANCE;
        }

        public static final class ShiftOptionMutation implements Function1 {

            public final int optionId;

            public final int stepDelta;

            public ShiftOptionMutation(int optionId2, int stepDelta2) {
                this.optionId = optionId2;
                this.stepDelta = stepDelta2;
            }

            public final void applyShift(List list) {
                PriorityListSettingWidget.shiftItemOrderBridge(list, this.optionId, this.stepDelta);
            }

            @Override
            public Object invoke(Object obj) {
                this.applyShift((List) obj);
                return Unit.INSTANCE;
            }
        }
    }

    public static final class EmptySelectionHint {

        public static final EmptySelectionHint INSTANCE = new EmptySelectionHint();

        public static Function3 emptyHintContent = ComposableLambdaKt.composableLambdaInstance(
            729129175,
            false,
            (Function3) (animatedVisibilityScope, composer, number) -> renderEmptyHint(
                (AnimatedVisibilityScope) animatedVisibilityScope,
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public final Function3 getEmptyHintContent() {
            return emptyHintContent;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderEmptyHint(
            AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx
        ) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Nothing selected yet. Add options below, the first one wins.",
                    null, color, null, TextUnitKt.getSp(12), null, null, null, 0L, null, null,
                    0L, 0, false, 0, 0, null, bodyStyle, composer, 24582, 0, 131050
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
