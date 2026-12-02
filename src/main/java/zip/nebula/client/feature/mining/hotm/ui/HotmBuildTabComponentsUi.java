package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.feature.mining.hotm.HotmPerkDetailPanel;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmSummaryCategory;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HotmBuildTabComponentsUi {
    private HotmBuildTabComponentsUi() {
    }

    @Composable
    public static void renderSummaryCategoryItem(
        HotmSummaryCategory category,
        int itemCount,
        boolean isSelected,
        Function0 onClick,
        Composer composer,
        int changed
    ) {
        composer = composer.startRestartGroup(643362201);
        int dirty = computeCategoryDirty(composer, category, itemCount, isSelected, onClick, changed);
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            long accentColor = HotmTreePlannerView.computeTimestampAlt(category);
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);

            long targetBg;
            if (isSelected) {
                composer.startReplaceGroup(-204204469);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.1F);
                composer.endReplaceGroup();
            } else if (HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(-204202484);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.05F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-204201020);
                composer.endReplaceGroup();
                targetBg = ComposeGraphics.colorTransparent();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBg,
                ComposeInteraction.tween(120, 0, null, 6),
                null,
                null,
                composer,
                48,
                12
            );

            Modifier rowModifier = ComposeLayout.paddingHV(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getCORNER_SHAPE()),
                            HotmTreePlannerViewComponents.bridgeUnboxColor(animatedBg),
                            null,
                            2
                        ),
                        interactionSource,
                        null,
                        false,
                        null,
                        null,
                        onClick,
                        28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                ComposeUnits.dp(12.0F),
                ComposeUnits.dp(9.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterVertically(), composer, 54);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(8.0F)), RoundedCornerShapeKt.getCircleShape()),
                    accentColor,
                    null,
                    2
                ),
                composer,
                0
            );

            Modifier colModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, colModifier);

            long labelColor;
            if (isSelected) {
                composer.startReplaceGroup(-1825074272);
                labelColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1825073282);
                labelColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            HotmTreePlannerView.renderSectionAlt(category.getLabel(), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), labelColor, TextUnitKt.getSp(13), null, null, 0, composer, 3072, 112);
            String kindLabel = category == HotmSummaryCategory.UNLOCKS ? "Token path" : "Powder targets";
            HotmTreePlannerView.renderSectionAlt(
                kindLabel,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F),
                TextUnitKt.getSp(11),
                null,
                null,
                0,
                composer,
                3072,
                112
            );
            composer.endNode();

            long badgeColor;
            if (isSelected) {
                composer.startReplaceGroup(-347487613);
                composer.endReplaceGroup();
                badgeColor = accentColor;
            } else {
                composer.startReplaceGroup(-347486838);
                badgeColor = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSection(String.valueOf(itemCount), badgeColor, null, composer, 0, 4);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, recomposedChanged) ->
                HotmTreePlannerView.composeContentItem(category, itemCount, isSelected, onClick, changed, (Composer) recomposer, ((Number) recomposedChanged).intValue()));
        }
    }

    @Composable
    public static void renderOptionRow(
        String title,
        String description,
        String extraNote,
        Function0 onClick,
        Function2 trailingContent,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-1397819760);
        int dirty = computeOptionRowDirty(composer, title, description, extraNote, onClick, trailingContent, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            if ((defaultFlags & 4) != 0) {
                extraNote = null;
            }
            if ((defaultFlags & 8) != 0) {
                onClick = null;
            }
            boolean hasClick = onClick != null;
            boolean clickChanged = (dirty & 7168) == 2048;
            Object rememberedClick = composer.rememberedValue();
            if (clickChanged || rememberedClick == Composer.Companion.getEmpty()) {
                final Function0 capturedClick = onClick;
                rememberedClick = (Function0) (() -> HotmTreePlannerView.onFunctionAlt(capturedClick));
                composer.updateRememberedValue(rememberedClick);
            }
            PointerIcon icon = onClick != null ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
            Modifier rowModifier = ComposeLayout.paddingHV(
                ComposeInteraction.pointerHoverIcon(
                    HotmTreePlannerViewComponents.bridgeTransformClickableRow(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        hasClick,
                        (Function0) rememberedClick,
                        composer,
                        6,
                        0
                    ),
                    icon,
                    false,
                    2
                ),
                ComposeUnits.dp(16.0F),
                ComposeUnits.dp(12.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer, 54);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier colModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, colModifier);
            HotmTreePlannerView.renderSectionAlt(title, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer, 6), TextUnitKt.getSp(13), null, null, 0, composer, 3072 | (14 & dirty), 112);
            HotmTreePlannerView.renderSectionAlt(description, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(12), null, null, 0, composer, 3072 | (14 & (dirty >> 3)), 112);
            if (extraNote != null) {
                composer.startReplaceGroup(-616445544);
                HotmTreePlannerView.renderSectionAlt(
                    extraNote,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    ThemeColors.INSTANCE.onBackground(composer, 6),
                    TextUnitKt.getSp(12),
                    ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, ComposeUnits.dp(2.0F), 0.0F, 0.0F, 13),
                    null,
                    0,
                    composer,
                    27648 | (14 & (dirty >> 6)),
                    96
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-616303316);
                composer.endReplaceGroup();
            }
            composer.endNode();
            trailingContent.invoke(composer, 14 & (dirty >> 12));
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final String capturedNote = extraNote;
            final Function0 capturedAction = onClick;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContent(title, description, capturedNote, capturedAction, trailingContent, idx, defaultFlags, (Composer) recomposer, ((Number) changed).intValue()));
        }
    }

    @Composable
    public static Unit composePerkConfigOptions(
        boolean alreadyUnlockedInPlan,
        HotmPerkId perkId,
        boolean canToggleUnlock,
        Function1 onToggleUnlock,
        boolean includeUnlock,
        boolean canAddMoreLevels,
        boolean isCorePerk,
        int previousHighestLevel,
        boolean isTargetLevelValid,
        List existingLevels,
        Integer parsedTargetLevel,
        String targetLevelText,
        Function1 onTargetTextChanged,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String unlockTitle = alreadyUnlockedInPlan ? "Unlock already queued" : "Unlock this perk first";
            String unlockDesc = resolveUnlockDescription(alreadyUnlockedInPlan, perkId);
            Function0 rowClickAction;
            if (!canToggleUnlock) {
                composer.startReplaceGroup(-1725566741);
                composer.endReplaceGroup();
                rowClickAction = null;
            } else {
                composer.startReplaceGroup(-1725604560);
                boolean toggleChanged = composer.changed(onToggleUnlock) | composer.changed(includeUnlock);
                Object rememberedToggle = composer.rememberedValue();
                if (toggleChanged || rememberedToggle == Composer.Companion.getEmpty()) {
                    rememberedToggle = (Function0) (() -> HotmTreePlannerView.onFunctionItem(onToggleUnlock, includeUnlock));
                    composer.updateRememberedValue(rememberedToggle);
                }
                rowClickAction = (Function0) rememberedToggle;
                composer.endReplaceGroup();
            }
            Function2 toggleTrailing = ComposableLambdaKt.rememberComposableLambda(
                -822357366,
                true,
                (Function2) (innerComposer, innerChanged) ->
                    HotmTreePlannerView.composeContent(
                        alreadyUnlockedInPlan,
                        includeUnlock,
                        perkId,
                        onToggleUnlock,
                        canToggleUnlock,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                composer,
                54
            );
            HotmTreePlannerViewComponents.renderSection(unlockTitle, unlockDesc, null, rowClickAction, toggleTrailing, composer, 24576, 4);

            if (canAddMoreLevels) {
                composer.startReplaceGroup(-1725221958);
                NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                String levelDesc = resolveTargetLevelDescription(isCorePerk, previousHighestLevel);
                String costPreview = isCorePerk && isTargetLevelValid
                    ? computeCoreCostPreview(perkId, existingLevels, parsedTargetLevel)
                    : null;
                Function2 inputTrailing = ComposableLambdaKt.rememberComposableLambda(
                    -810855217,
                    true,
                    (Function2) (innerComposer, innerChanged) ->
                        HotmTreePlannerView.composeContentEntry(
                            isTargetLevelValid,
                            targetLevelText,
                            onTargetTextChanged,
                            (Composer) innerComposer,
                            ((Number) innerChanged).intValue()
                        ),
                    composer,
                    54
                );
                HotmTreePlannerViewComponents.renderSection("Target level", levelDesc, costPreview, null, inputTrailing, composer, 24582, 8);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1724062992);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderInfoBanner(String title, String body, long accentColor, Composer composer, int idx, int defaultFlags) {
        composer = composer.startRestartGroup(-527899311);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(title) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(body) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= (defaultFlags & 4) == 0 && composer.changed(accentColor) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            composer.startDefaults();
            if ((idx & 1) != 0 && !composer.getDefaultsInvalid()) {
                composer.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    dirty &= -897;
                }
            } else if ((defaultFlags & 4) != 0) {
                accentColor = ThemeColors.INSTANCE.onSurface(composer, 6);
                dirty &= -897;
            }
            composer.endDefaults();

            Modifier bannerModifier = ComposeLayout.paddingHV(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()),
                        ComposeGraphics.colorWithAlpha(accentColor, 0.07F),
                        null,
                        2
                    ),
                    ComposeUnits.dp(1.0F),
                    ComposeGraphics.colorWithAlpha(accentColor, 0.22F),
                    NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                ),
                ComposeUnits.dp(16.0F),
                ComposeUnits.dp(12.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, bannerModifier);
            TextStyle titleStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long titleColor;
            if (ComposeGraphics.colorEquals(accentColor, ThemeColors.INSTANCE.onSurface(composer, 6))) {
                composer.startReplaceGroup(-929177038);
                titleColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-929176500);
                composer.endReplaceGroup();
                titleColor = accentColor;
            }
            HotmTreePlannerView.renderSectionAlt(title, titleStyle, titleColor, TextUnitKt.getSp(13), null, null, 0, composer, 3072 | (14 & dirty), 112);
            HotmTreePlannerView.renderSectionAlt(body, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(12), null, null, 0, composer, 3072 | (14 & (dirty >> 3)), 112);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long capturedAccent = accentColor;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentSecondary(title, body, capturedAccent, idx, defaultFlags, (Composer) recomposer, ((Number) changed).intValue()));
        }
    }

    public static Unit applyAddPerkToPlan(
        MutableState selectedPerkState,
        HotmPlan plan,
        MutableState draftState,
        MutableState levelInputState,
        MutableState summaryCategoryState,
        Integer targetLevel,
        boolean includeUnlock
    ) {
        HotmPerkId selectedPerk = HotmTreePlannerViewComponents.bridgeReadSelectedPerk(selectedPerkState);
        if (selectedPerk == null) {
            return Unit.INSTANCE;
        }
        HotmTreePlannerViewComponents.bridgeApplyPerkAction(plan, draftState, levelInputState, selectedPerk, targetLevel, includeUnlock);
        int lookupLevel = targetLevel != null ? targetLevel : 1;
        HotmPowderType powderType = selectedPerk.resolveHotmPowderTypeForCount(lookupLevel);
        HotmSummaryCategory resolvedCategory = resolveCategoryForPowder(powderType);
        HotmTreePlannerViewComponents.bridgeSetSummaryCategory(summaryCategoryState, resolvedCategory);
        if (selectedPerk != HotmPerkId.CORE_OF_THE_MOUNTAIN) {
            HotmTreePlannerViewComponents.bridgeSetSelectedPerk(selectedPerkState, null);
        }
        return Unit.INSTANCE;
    }

    private static HotmSummaryCategory resolveCategoryForPowder(HotmPowderType powderType) {
        if (powderType == null) {
            return HotmSummaryCategory.UNLOCKS;
        }
        for (Object item : HotmSummaryCategory.getEntries()) {
            HotmSummaryCategory category = (HotmSummaryCategory) item;
            if (category.getHotmPowderType() == powderType) {
                return category;
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    private static String resolveUnlockDescription(boolean alreadyUnlocked, HotmPerkId perkId) {
        if (alreadyUnlocked) {
            return "This perk is already included in the unlock path.";
        }
        if (perkId.getIndex() == null) {
            return "Token perks must be unlocked before the action can finish.";
        }
        return "Turn this off only if the perk is already unlocked on your profile.";
    }

    private static String resolveTargetLevelDescription(boolean isCorePerk, int previousHighestLevel) {
        if (isCorePerk) {
            return "Each target buys every level up to it. You can also insert intermediate targets before a higher one.";
        }
        if (previousHighestLevel == 0) {
            return "Choose the exact level this target should reach.";
        }
        return "The previous target is level " + previousHighestLevel + "; the next one must be higher.";
    }

    private static String computeCoreCostPreview(HotmPerkId perkId, List existingLevels, Integer targetLevel) {
        int fromLevel = 0;
        for (Object item : existingLevels) {
            int level = ((Number) item).intValue();
            if (level < targetLevel && level > fromLevel) {
                fromLevel = level;
            }
        }
        return HotmPerkDetailPanel.resolveText(perkId, fromLevel, targetLevel);
    }

    private static int computeCategoryDirty(
        Composer composer,
        HotmSummaryCategory category,
        int itemCount,
        boolean isSelected,
        Function0 onClick,
        int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changed(category.ordinal()) ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(itemCount) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(isSelected) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onClick) ? 2048 : 1024;
        }
        return dirty;
    }

    private static int computeOptionRowDirty(
        Composer composer,
        String title,
        String description,
        String extraNote,
        Function0 onClick,
        Function2 trailingContent,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(title) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(description) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((idx & 384) == 0) {
            dirty |= composer.changed(extraNote) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((idx & 3072) == 0) {
            dirty |= composer.changedInstance(onClick) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer.changedInstance(trailingContent) ? 16384 : 8192;
        }
        return dirty;
    }
}
