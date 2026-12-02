package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewSections;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class HotmBuildTabLayoutUi {
    private HotmBuildTabLayoutUi() {
    }

    @Composable
    public static Unit composeResponsiveBuildBody(
        HotmPerkId selectedPerk,
        HotmPlan plan,
        float zoomFactor,
        Function1 onZoomChanged,
        Function1 onSelectPerk,
        boolean includeUnlock,
        String targetLevelText,
        Function0 onClearSelection,
        Function1 onToggleUnlock,
        Function1 onTargetTextChanged,
        Function2 onAddAction,
        BoxWithConstraintsScope constraintsScope,
        Composer composer,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(constraintsScope) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            float maxWidth = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(constraintsScope);
            boolean isWide = ComposeUnits.dpCompare(maxWidth, ComposeUnits.dp(1100.0F)) >= 0;
            if (isWide) {
                composer.startReplaceGroup(1726802435);
                Modifier rowModifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer, 0);
                ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
                RowScope rowScope = RowScopeInstance.INSTANCE;

                boolean wheelChanged = composer.changed(onZoomChanged) | composer.changed(zoomFactor);
                Object rememberedWheel = composer.rememberedValue();
                if (wheelChanged || rememberedWheel == Composer.Companion.getEmpty()) {
                    rememberedWheel = (Function1) (delta ->
                        HotmTreePlannerView.onFunctionPrimary(onZoomChanged, zoomFactor, KotlinReflectBridge.unboxInt(delta)));
                    composer.updateRememberedValue(rememberedWheel);
                }
                Modifier treePaneModifier = ComposeLayout.paddingAll(
                    ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                    ComposeUnits.dp(20.0F)
                );
                HotmTreePlannerViewComponents.renderSection(plan, selectedPerk, zoomFactor, (Function1) rememberedWheel, treePaneModifier, onSelectPerk, composer, HotmPlan.COMPOSE_STABILITY, 0);
                HotmTreePlannerViewComponents.bridgeRenderVerticalDivider(composer, 0);
                Modifier inspectorModifier = ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(380.0F)), 0.0F, 1);
                HotmTreePlannerViewSections.processHotmPlan(
                    plan,
                    selectedPerk,
                    includeUnlock,
                    targetLevelText,
                    onClearSelection,
                    onToggleUnlock,
                    onTargetTextChanged,
                    onAddAction,
                    inspectorModifier,
                    composer,
                    100663296 | HotmPlan.COMPOSE_STABILITY,
                    0
                );
                composer.endNode();
                composer.endReplaceGroup();
            } else if (selectedPerk == null) {
                composer.startReplaceGroup(1727960719);
                boolean wheelChanged = composer.changed(onZoomChanged) | composer.changed(zoomFactor);
                Object rememberedWheel = composer.rememberedValue();
                if (wheelChanged || rememberedWheel == Composer.Companion.getEmpty()) {
                    rememberedWheel = (Function1) (delta ->
                        HotmTreePlannerView.onFunctionAlt(onZoomChanged, zoomFactor, KotlinReflectBridge.unboxInt(delta)));
                    composer.updateRememberedValue(rememberedWheel);
                }
                Modifier fullTreeModifier = ComposeLayout.paddingAll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(20.0F));
                HotmTreePlannerViewComponents.renderSection(plan, null, zoomFactor, (Function1) rememberedWheel, fullTreeModifier, onSelectPerk, composer, 24624 | HotmPlan.COMPOSE_STABILITY, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1728378475);
                HotmTreePlannerViewSections.processHotmPlan(
                    plan,
                    selectedPerk,
                    includeUnlock,
                    targetLevelText,
                    onClearSelection,
                    onToggleUnlock,
                    onTargetTextChanged,
                    onAddAction,
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    composer,
                    100663296 | HotmPlan.COMPOSE_STABILITY,
                    0
                );
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static Unit composeBuildTabLayout(
        HotmPerkId selectedPerk,
        float zoomFactor,
        Function1 onZoomChanged,
        Function0 onClearSelection,
        int plannedActionCount,
        HotmPlan plan,
        Function1 onSelectPerk,
        boolean includeUnlock,
        String targetLevelText,
        Function1 onToggleUnlock,
        Function1 onTargetTextChanged,
        Function2 onAddAction,
        BoxWithConstraintsScope constraintsScope,
        Composer composer,
        int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changed(constraintsScope) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            float maxWidth = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(constraintsScope);
            boolean showTreeToolbar = ComposeUnits.dpCompare(maxWidth, ComposeUnits.dp(1100.0F)) >= 0 || selectedPerk == null;

            Modifier rootModifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, rootModifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            Modifier headerModifier = ComposeLayout.paddingHVDefault(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(64.0F)),
                ComposeUnits.dp(20.0F),
                0.0F,
                2
            );
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer, 48);
            ComposeLayoutHelpers.beginLayoutNode(composer, headerRowPolicy, headerModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier titleColModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy titleColPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, titleColPolicy, titleColModifier);
            HotmTreePlannerView.renderSectionAlt("Build your path", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer, 6), TextUnitKt.getSp(15), null, null, 0, composer, 3078, 112);
            String headerSubtitle = plannedActionCount == 0
                ? "Choose a perk, then set how the upgrader should handle it."
                : plannedActionCount + " planned actions \u00b7 choose another perk to continue.";
            HotmTreePlannerView.renderSectionAlt(headerSubtitle, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(12), null, null, 0, composer, 3072, 112);
            composer.endNode();

            if (!showTreeToolbar) {
                composer.startReplaceGroup(602273614);
                NebulaUiPrimitives.renderSection("Back to tree", onClearSelection, null, "chevron-left", ButtonStyleVariant.Ghost, false, composer, 27654, 36);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(601634952);
                HotmTreePlannerView.renderSectionAlt(
                    "Drag empty space to pan \u00b7 scroll to zoom",
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F),
                    TextUnitKt.getSp(12),
                    null,
                    null,
                    0,
                    composer,
                    3078,
                    112
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);
                boolean zoomChanged = composer.changed(onZoomChanged) | composer.changed(zoomFactor);
                Object rememberedZoomOut = composer.rememberedValue();
                if (zoomChanged || rememberedZoomOut == Composer.Companion.getEmpty()) {
                    rememberedZoomOut = (Function0) (() -> HotmTreePlannerView.onFunctionAlt(onZoomChanged, zoomFactor));
                    composer.updateRememberedValue(rememberedZoomOut);
                }
                Function0 resetZoom = (Function0) ComposeStateUtils.remember(
                    composer,
                    composer.changed(onZoomChanged),
                    () -> (Function0) (() -> HotmTreePlannerView.onFunction(onZoomChanged))
                );
                Function0 zoomIn = (Function0) ComposeStateUtils.remember(
                    composer,
                    zoomChanged,
                    () -> (Function0) (() -> HotmTreePlannerView.onFunctionPrimary(onZoomChanged, zoomFactor))
                );
                HotmTreePlannerViewComponents.renderSectionSecondary(zoomFactor, (Function0) rememberedZoomOut, resetZoom, zoomIn, composer, 0);
                composer.endReplaceGroup();
            }
            composer.endNode();
            NebulaUiPrimitives.renderSection(null, composer, 0, 1);

            Function3 bodyLambda = (Function3) ComposableLambdaKt.rememberComposableLambda(
                -761159432,
                true,
                (Function3) (innerScope, innerComposer, innerChanged) ->
                    HotmTreePlannerView.composeContent(
                        selectedPerk,
                        plan,
                        zoomFactor,
                        onZoomChanged,
                        onSelectPerk,
                        includeUnlock,
                        targetLevelText,
                        onClearSelection,
                        onToggleUnlock,
                        onTargetTextChanged,
                        onAddAction,
                        (BoxWithConstraintsScope) innerScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                composer,
                54
            );
            BoxWithConstraintsKt.BoxWithConstraints(
                ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                null,
                false,
                bodyLambda,
                composer,
                3072,
                6
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderBuildTabRoot(
        HotmPlan plan,
        HotmPerkId selectedPerk,
        boolean includeUnlock,
        String targetLevelText,
        float zoomFactor,
        Function1 onZoomChanged,
        Function1 onSelectPerk,
        Function0 onClearSelection,
        Function1 onToggleUnlock,
        Function1 onTargetTextChanged,
        Function2 onAddAction,
        Modifier modifier,
        Composer composer,
        int idx,
        int changed,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-40776490);
        int dirty1 = computeBuildRootDirty1(composer, plan, selectedPerk, includeUnlock, targetLevelText, zoomFactor, onZoomChanged, onSelectPerk, onClearSelection, onToggleUnlock, onTargetTextChanged, idx);
        int dirty2 = computeBuildRootDirty2(composer, onAddAction, modifier, changed, defaultFlags);
        if (composer.shouldExecute((dirty1 & 306783379) != 306783378 || (dirty2 & 19) != 18, dirty1 & 1)) {
            if ((defaultFlags & 2048) != 0) {
                modifier = Modifier.Companion;
            }
            int actionCount = HotmTreePlannerView.resolveCountForHotmPlan(plan);
            Function3 contentLambda = (Function3) ComposableLambdaKt.rememberComposableLambda(
                -952734932,
                true,
                (Function3) (constraintsScope, innerComposer, innerChanged) ->
                    HotmTreePlannerView.composeContent(
                        selectedPerk,
                        zoomFactor,
                        onZoomChanged,
                        onClearSelection,
                        actionCount,
                        plan,
                        onSelectPerk,
                        includeUnlock,
                        targetLevelText,
                        onToggleUnlock,
                        onTargetTextChanged,
                        onAddAction,
                        (BoxWithConstraintsScope) constraintsScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                composer,
                54
            );
            BoxWithConstraintsKt.BoxWithConstraints(
                ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.background(composer, 6), null, 2),
                null,
                false,
                contentLambda,
                composer,
                3072,
                6
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, recomposedChanged) ->
                HotmTreePlannerView.composeContent(
                    plan,
                    selectedPerk,
                    includeUnlock,
                    targetLevelText,
                    zoomFactor,
                    onZoomChanged,
                    onSelectPerk,
                    onClearSelection,
                    onToggleUnlock,
                    onTargetTextChanged,
                    onAddAction,
                    capturedModifier,
                    idx,
                    changed,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) recomposedChanged).intValue()
                ));
        }
    }

    private static int computeBuildRootDirty1(
        Composer composer,
        HotmPlan plan,
        HotmPerkId selectedPerk,
        boolean includeUnlock,
        String targetLevelText,
        float zoomFactor,
        Function1 onZoomChanged,
        Function1 onSelectPerk,
        Function0 onClearSelection,
        Function1 onToggleUnlock,
        Function1 onTargetTextChanged,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean planChanged = (idx & 8) == 0 ? composer.changed(plan) : composer.changedInstance(plan);
            dirty |= planChanged ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            int perkOrd = selectedPerk == null ? -1 : selectedPerk.ordinal();
            dirty |= composer.changed(perkOrd) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changed(includeUnlock) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changed(targetLevelText) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer.changed(zoomFactor) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            dirty |= composer.changedInstance(onZoomChanged) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            dirty |= composer.changedInstance(onSelectPerk) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            dirty |= composer.changedInstance(onClearSelection) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            dirty |= composer.changedInstance(onToggleUnlock) ? 67108864 : 33554432;
        }
        if ((idx & 805306368) == 0) {
            dirty |= composer.changedInstance(onTargetTextChanged) ? 536870912 : 268435456;
        }
        return dirty;
    }

    private static int computeBuildRootDirty2(Composer composer, Function2 onAddAction, Modifier modifier, int changed, int defaultFlags) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changedInstance(onAddAction) ? 4 : 2;
        }
        if ((defaultFlags & 2048) != 0) {
            dirty |= 48;
        } else if ((changed & 48) == 0) {
            dirty |= composer.changed(modifier) ? 32 : 16;
        }
        return dirty;
    }
}
