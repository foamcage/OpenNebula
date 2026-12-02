package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.layout.Arrangement;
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
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HotmPerkInspectorUi {
    private HotmPerkInspectorUi() {
    }

    @Composable
    public static void renderPerkInspectorPanel(
        HotmPlan plan,
        HotmPerkId selectedPerk,
        boolean includeUnlock,
        String targetLevelText,
        Function0 onClearSelection,
        Function1 onToggleUnlock,
        Function1 onTargetTextChanged,
        Function2 onAddAction,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(1175060693);
        int dirty = computeInspectorDirty(composer, plan, selectedPerk, includeUnlock, targetLevelText, onClearSelection, onToggleUnlock, onTargetTextChanged, onAddAction, modifier, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 38347923) != 38347922, dirty & 1)) {
            if ((defaultFlags & 256) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier panelModifier = ComposeLayout.paddingAll(
                ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.surface(composer, 6), null, 2),
                ComposeUnits.dp(20.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, panelModifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            composer.startReplaceGroup(1066428087);
            if (selectedPerk == null) {
                composer.startReplaceGroup(1066295902);
                MeasurePolicy emptyHeaderPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getStart(), composer, 6);
                ComposeLayoutHelpers.beginLayoutNode(composer, emptyHeaderPolicy, Modifier.Companion);
                MeasurePolicy iconTitlePolicy = RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54);
                ComposeLayoutHelpers.beginLayoutNode(composer, iconTitlePolicy, Modifier.Companion);
                Painter crosshairIcon = ComposeImageResources.rememberIconPainter("crosshair", composer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(crosshairIcon, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(15.0F)), ThemeColors.INSTANCE.primary(composer, 6), composer, 432 | Painter.$stable, 0);
                HotmTreePlannerView.renderSectionAlt("Choose a perk", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer, 6), TextUnitKt.getSp(15), null, null, 0, composer, 3078, 112);
                composer.endNode();
                HotmTreePlannerView.renderSectionAlt(
                    "Select a perk on the tree to add an unlock or level target to this plan.",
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
                composer.endNode();
                HotmTreePlannerViewComponents.bridgeRenderPlanSummary(plan, composer, HotmPlan.COMPOSE_STABILITY | (14 & dirty));
                composer.endReplaceGroup();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1067057975);
                composer.endReplaceGroup();

                Modifier headerRowModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer, 48);
                ComposeLayoutHelpers.beginLayoutNode(composer, headerRowPolicy, headerRowModifier);
                RowScope headerRowScope = RowScopeInstance.INSTANCE;

                Modifier titleColModifier = ComposeLayout.rowWeight(headerRowScope, Modifier.Companion, 1.0F, false, 2);
                MeasurePolicy titleColPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6);
                ComposeLayoutHelpers.beginLayoutNode(composer, titleColPolicy, titleColModifier);
                HotmTreePlannerView.renderSectionAlt(selectedPerk.getLabelPrimary(), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer, 6), TextUnitKt.getSp(15), null, null, 0, composer, 3072, 112);
                HotmTreePlannerView.renderSectionAlt(resolvePerkTierSubtitle(selectedPerk), NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(12), null, null, 0, composer, 3072, 112);
                composer.endNode();

                NebulaUiPrimitives.renderSectionAlt("x", "Close", onClearSelection, null, false, false, false, ComposeUnits.dp(28.0F), ComposeUnits.dp(13.0F), composer, 113246262 | (896 & (dirty >> 6)), 120);
                composer.endNode();
                NebulaUiPrimitives.renderSection(null, composer, 0, 1);

                if (selectedPerk == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                    composer.startReplaceGroup(1068011194);
                    HotmTreePlannerViewComponents.renderSectionAlt(
                        "Core progression",
                        "Level 1 is free. Levels 2\u20133 use Mithril, 4\u20137 Gemstone, and 8\u201310 Glacite. Add targets between other perks in each powder queue.",
                        0L,
                        composer,
                        54,
                        4
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1068192823);
                    composer.endReplaceGroup();
                }

                List existingLevels = plan.resolveItemsAlt(selectedPerk);
                int maxExistingLevel = resolveMaxLevel(existingLevels);
                boolean isCorePerk = selectedPerk == HotmPerkId.CORE_OF_THE_MOUNTAIN;
                Integer parsedTarget = StringsKt.toIntOrNull(targetLevelText);
                boolean isTargetValid = isTargetLevelValid(selectedPerk, isCorePerk, existingLevels, maxExistingLevel, parsedTarget);
                boolean alreadyUnlocked = plan.getUnlocks().contains(selectedPerk.getLabel());
                boolean canSubmit = selectedPerk.getIndex() == null ? !alreadyUnlocked : isTargetValid;
                boolean canToggleUnlock = !alreadyUnlocked && selectedPerk.getIndex() != null;
                boolean canAddMoreLevels = canAddMorePerkLevels(selectedPerk, isCorePerk, existingLevels, maxExistingLevel);

                Function3 optionsCardContent = ComposableLambdaKt.rememberComposableLambda(
                    -803084622,
                    true,
                    (Function3) (cardColScope, innerComposer, innerChanged) ->
                        HotmTreePlannerView.composeContent(
                            alreadyUnlocked,
                            selectedPerk,
                            canToggleUnlock,
                            onToggleUnlock,
                            includeUnlock,
                            canAddMoreLevels,
                            isCorePerk,
                            maxExistingLevel,
                            isTargetValid,
                            existingLevels,
                            parsedTarget,
                            targetLevelText,
                            onTargetTextChanged,
                            (ColumnScope) cardColScope,
                            (Composer) innerComposer,
                            ((Number) innerChanged).intValue()
                        ),
                    composer,
                    54
                );
                NebulaUiPrimitives.renderSectionExtra(null, optionsCardContent, composer, 48, 1);

                if (!canAddMoreLevels && selectedPerk.getIndex() != null) {
                    composer.startReplaceGroup(1071151618);
                    HotmTreePlannerViewComponents.renderSectionAlt(
                        "Maximum target reached",
                        "Your plan already takes " + selectedPerk.getLabelPrimary() + " to level " + selectedPerk.getIndex() + ".",
                        ThemeColors.INSTANCE.primary(composer, 6),
                        composer,
                        6,
                        0
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1071387063);
                    composer.endReplaceGroup();
                }

                SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
                if (canSubmit) {
                    composer.startReplaceGroup(1071470453);
                    boolean submitChanged = (dirty & 29360128) == 8388608
                        | composer.changed(parsedTarget)
                        | (dirty & 112) == 32
                        | composer.changed(alreadyUnlocked)
                        | (dirty & 896) == 256;
                    Object rememberedSubmit = composer.rememberedValue();
                    if (submitChanged || rememberedSubmit == Composer.Companion.getEmpty()) {
                        rememberedSubmit = (Function0) (() ->
                            HotmTreePlannerView.onFunction(onAddAction, parsedTarget, alreadyUnlocked, includeUnlock, selectedPerk));
                        composer.updateRememberedValue(rememberedSubmit);
                    }
                    NebulaUiPrimitives.renderSection("Add to plan", (Function0) rememberedSubmit, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "plus", ButtonStyleVariant.Primary, false, composer, 28038, 32);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1071877607);
                    NebulaUiPrimitives.renderSection("Choose another perk", onClearSelection, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "chevron-left", null, false, composer, 3462 | (112 & (dirty >> 9)), 48);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentAlt(
                    plan,
                    selectedPerk,
                    includeUnlock,
                    targetLevelText,
                    onClearSelection,
                    onToggleUnlock,
                    onTargetTextChanged,
                    onAddAction,
                    capturedModifier,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    private static String resolvePerkTierSubtitle(HotmPerkId perkId) {
        if (perkId == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
            return "Tier 5 \u00b7 Max 10 \u00b7 Mixed powder";
        }
        int tier = perkId.getCount();
        Integer maxLevel = perkId.getIndex();
        if (maxLevel == null) {
            return "Tier " + tier + " \u00b7 Token unlock";
        }
        HotmPowderType powderType = perkId.getHotmPowderType();
        String powderName = powderType != null ? powderType.getLabel() : null;
        return "Tier " + tier + " \u00b7 Max " + maxLevel.intValue() + " \u00b7 " + powderName + " Powder";
    }

    private static int resolveMaxLevel(List existingLevels) {
        int max = 0;
        for (Object item : existingLevels) {
            int level = ((Number) item).intValue();
            if (level > max) {
                max = level;
            }
        }
        return max;
    }

    private static boolean isTargetLevelValid(
        HotmPerkId perkId,
        boolean isCorePerk,
        List existingLevels,
        int maxExistingLevel,
        Integer parsedTarget
    ) {
        if (parsedTarget == null) {
            return false;
        }
        Integer maxAllowedObj = perkId.getIndex();
        int maxAllowed = maxAllowedObj != null ? maxAllowedObj : 0;
        int candidate = parsedTarget;
        if (candidate < 1 || candidate > maxAllowed) {
            return false;
        }
        if (isCorePerk) {
            return !existingLevels.contains(parsedTarget);
        }
        return candidate > maxExistingLevel;
    }

    private static boolean canAddMorePerkLevels(
        HotmPerkId perkId,
        boolean isCorePerk,
        List existingLevels,
        int maxExistingLevel
    ) {
        Integer maxAllowed = perkId.getIndex();
        if (maxAllowed == null) {
            return false;
        }
        if (isCorePerk) {
            return CollectionsKt.distinct(existingLevels).size() < 10;
        }
        return maxExistingLevel < maxAllowed;
    }

    private static int computeInspectorDirty(
        Composer composer,
        HotmPlan plan,
        HotmPerkId selectedPerk,
        boolean includeUnlock,
        String targetLevelText,
        Function0 onClearSelection,
        Function1 onToggleUnlock,
        Function1 onTargetTextChanged,
        Function2 onAddAction,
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
            dirty |= composer.changedInstance(onClearSelection) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            dirty |= composer.changedInstance(onToggleUnlock) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            dirty |= composer.changedInstance(onTargetTextChanged) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            dirty |= composer.changedInstance(onAddAction) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            dirty |= 100663296;
        } else if ((idx & 100663296) == 0) {
            dirty |= composer.changed(modifier) ? 67108864 : 33554432;
        }
        return dirty;
    }
}
