package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.feature.mining.hotm.HotmPerkDetailPanel;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmSummaryCategory;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HotmOrderReviewTabUi {
    private HotmOrderReviewTabUi() {
    }

    @Composable
    public static void renderOrderReviewTab(
        HotmPlan plan,
        HotmSummaryCategory requestedCategory,
        List validationErrors,
        Function1 onSelectCategory,
        Function1 onUpdatePlan,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(1296594399);
        int dirty = computeOrderTabDirty(composer, plan, requestedCategory, validationErrors, onSelectCategory, onUpdatePlan, modifier, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 74899) != 74898, dirty & 1)) {
            if ((defaultFlags & 32) != 0) {
                modifier = Modifier.Companion;
            }
            List<HotmSummaryCategory> nonEmptyCategories = collectNonEmptyCategories(plan);
            HotmSummaryCategory activeCategory = resolveActiveCategory(nonEmptyCategories, requestedCategory);
            int activeOrdinal = activeCategory == null ? -1 : activeCategory.ordinal();
            boolean syncChanged = composer.changed(activeOrdinal) | (dirty & 112) == 32 | (dirty & 7168) == 2048;
            Object rememberedTask = composer.rememberedValue();
            if (syncChanged || rememberedTask == Composer.Companion.getEmpty()) {
                rememberedTask = new HotmTreePlannerView.HotmSummaryCategoryTask(activeCategory, requestedCategory, onSelectCategory, null);
                composer.updateRememberedValue(rememberedTask);
            }
            EffectsKt.LaunchedEffect(activeCategory, (Function2) rememberedTask, composer, 0);

            Modifier rootModifier = ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.background(composer, 6), null, 2);
            MeasurePolicy rootRowPolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer, rootRowPolicy, rootModifier);
            RowScope rootRowScope = RowScopeInstance.INSTANCE;

            Modifier sidebarModifier = ComposeLayout.paddingAll(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(280.0F)), 0.0F, 1),
                    ThemeColors.INSTANCE.surface(composer, 6),
                    null,
                    2
                ),
                ComposeUnits.dp(20.0F)
            );
            MeasurePolicy sidebarPolicy = ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer, sidebarPolicy, sidebarModifier);
            ColumnScope sidebarColScope = ColumnScopeInstance.INSTANCE;

            HotmTreePlannerView.renderSectionAlt("Plan order", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer, 6), TextUnitKt.getSp(15), null, null, 0, composer, 3078, 112);
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(2.0F)), composer, 6);
            HotmTreePlannerView.renderSectionAlt(
                "Each resource has its own priority queue. Choose one to review or reorder it.",
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                TextUnitKt.getSp(12),
                null,
                null,
                0,
                composer,
                3078,
                112
            );
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(20.0F)), composer, 6);
            NebulaUiPrimitives.renderSection("Queues", ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 0.0F, 14), composer, 54, 0);
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(8.0F)), composer, 6);

            MeasurePolicy queueListPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, queueListPolicy, Modifier.Companion);
            composer.startReplaceGroup(215862841);
            for (HotmSummaryCategory category : nonEmptyCategories) {
                int count = countEntriesInCategory(plan, category);
                boolean isSelected = category == activeCategory;
                boolean itemClickChanged = (dirty & 7168) == 2048 | composer.changed(category.ordinal());
                Object rememberedClick = composer.rememberedValue();
                if (itemClickChanged || rememberedClick == Composer.Companion.getEmpty()) {
                    rememberedClick = (Function0) (() -> HotmTreePlannerView.onFunction(onSelectCategory, category));
                    composer.updateRememberedValue(rememberedClick);
                }
                HotmTreePlannerViewComponents.renderSection(category, count, isSelected, (Function0) rememberedClick, composer, 0);
            }
            composer.endReplaceGroup();
            composer.endNode();

            SpacerKt.Spacer(ComposeLayout.columnWeight(sidebarColScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
            HotmTreePlannerViewComponents.bridgeRenderPlanSummary(plan, composer, HotmPlan.COMPOSE_STABILITY | (14 & dirty));
            composer.endNode();

            HotmTreePlannerViewComponents.bridgeRenderVerticalDivider(composer, 0);

            Modifier detailPaneModifier = ComposeLayout.paddingHV(
                ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rootRowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                ComposeUnits.dp(24.0F),
                ComposeUnits.dp(20.0F)
            );
            MeasurePolicy detailPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, detailPolicy, detailPaneModifier);
            ColumnScope detailColScope = ColumnScopeInstance.INSTANCE;

            if (activeCategory == null) {
                composer.startReplaceGroup(123886685);
                NebulaUiPrimitives.renderSectionAlt(
                    "list-ordered",
                    "Nothing to review yet",
                    "Continue building the plan to add unlocks or level targets.",
                    ComposeLayout.columnWeight(detailColScope, Modifier.Companion, 1.0F, false, 2),
                    null,
                    composer,
                    438,
                    16
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(124249633);
                long accentColor = HotmTreePlannerView.computeTimestampAlt(activeCategory);
                int queueCount = countEntriesInCategory(plan, activeCategory);
                Modifier queueHeaderModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                MeasurePolicy queueHeaderPolicy = RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer, 54);
                ComposeLayoutHelpers.beginLayoutNode(composer, queueHeaderPolicy, queueHeaderModifier);
                RowScope headerRowScope = RowScopeInstance.INSTANCE;

                Modifier badgeModifier = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(36.0F)), NebulaUiPrimitives.getCORNER_SHAPE()),
                    ComposeGraphics.colorWithAlpha(accentColor, 0.12F),
                    null,
                    2
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), badgeModifier);
                Painter listIcon = ComposeImageResources.rememberIconPainter("list-ordered", composer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(listIcon, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)), accentColor, composer, 432 | Painter.$stable, 0);
                composer.endNode();

                Modifier headerColModifier = ComposeLayout.rowWeight(headerRowScope, Modifier.Companion, 1.0F, false, 2);
                MeasurePolicy headerColPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6);
                ComposeLayoutHelpers.beginLayoutNode(composer, headerColPolicy, headerColModifier);
                HotmTreePlannerView.renderSectionAlt(activeCategory.getLabel() + " queue", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer, 6), TextUnitKt.getSp(15), null, null, 0, composer, 3072, 112);
                String queueHint = activeCategory == HotmSummaryCategory.UNLOCKS
                    ? "Top items are attempted first when tokens are available. Use the arrows to change priority."
                    : "Targets run from top to bottom as " + activeCategory.getLabel() + " Powder becomes available. Use the arrows to reorder.";
                HotmTreePlannerView.renderSectionAlt(queueHint, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(12), null, null, 0, composer, 3072, 112);
                composer.endNode();

                NebulaUiPrimitives.renderSection(queueCount + " items", accentColor, null, composer, 0, 4);
                composer.endNode();

                HotmPerkDetailPanel.renderSection(
                    plan,
                    activeCategory,
                    onUpdatePlan,
                    ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(detailColScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                    composer,
                    HotmPlan.COMPOSE_STABILITY | (14 & dirty) | (896 & (dirty >> 6)),
                    0
                );
                composer.endReplaceGroup();
            }

            String firstError = (String) CollectionsKt.firstOrNull(validationErrors);
            if (firstError == null) {
                composer.startReplaceGroup(126171942);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(126171943);
                Modifier errRowModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                MeasurePolicy errRowPolicy = RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54);
                ComposeLayoutHelpers.beginLayoutNode(composer, errRowPolicy, errRowModifier);
                Painter alertIcon = ComposeImageResources.rememberIconPainter("alert-triangle", composer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(alertIcon, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)), ThemeColors.INSTANCE.error(composer, 6), composer, 432 | Painter.$stable, 0);
                HotmTreePlannerView.renderSectionAlt(firstError, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.error(composer, 6), TextUnitKt.getSp(12), null, null, 0, composer, 3072, 112);
                composer.endNode();
                composer.endReplaceGroup();
            }
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContent(
                    plan,
                    requestedCategory,
                    validationErrors,
                    onSelectCategory,
                    onUpdatePlan,
                    capturedModifier,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    private static List<HotmSummaryCategory> collectNonEmptyCategories(HotmPlan plan) {
        List<HotmSummaryCategory> result = new ArrayList<>();
        for (Object item : HotmSummaryCategory.getEntries()) {
            HotmSummaryCategory category = (HotmSummaryCategory) item;
            if (countEntriesInCategory(plan, category) > 0) {
                result.add(category);
            }
        }
        return result;
    }

    private static int countEntriesInCategory(HotmPlan plan, HotmSummaryCategory category) {
        if (category == HotmSummaryCategory.UNLOCKS) {
            return plan.getUnlocks().size();
        }
        return plan.resolveItems(category.getHotmPowderType()).size();
    }

    private static HotmSummaryCategory resolveActiveCategory(
        List<HotmSummaryCategory> available,
        HotmSummaryCategory requested
    ) {
        if (available.contains(requested)) {
            return requested;
        }
        return (HotmSummaryCategory) CollectionsKt.firstOrNull(available);
    }

    private static int computeOrderTabDirty(
        Composer composer,
        HotmPlan plan,
        HotmSummaryCategory category,
        List validationErrors,
        Function1 onSelectCategory,
        Function1 onUpdatePlan,
        Modifier modifier,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean planChanged = (idx & 8) == 0 ? composer.changed(plan) : composer.changedInstance(plan);
            dirty |= planChanged ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(category.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            boolean listChanged = (idx & 512) == 0 ? composer.changed(validationErrors) : composer.changedInstance(validationErrors);
            dirty |= listChanged ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changedInstance(onSelectCategory) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer.changedInstance(onUpdatePlan) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((idx & 196608) == 0) {
            dirty |= composer.changed(modifier) ? 131072 : 65536;
        }
        return dirty;
    }
}
