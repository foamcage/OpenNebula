package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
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
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.mining.hotm.HotmPresetPlanType;
import zip.nebula.client.feature.mining.hotm.HotmSavedPlan;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HotmPlanWidgetsUi {
    private HotmPlanWidgetsUi() {
    }

    @Composable
    public static void renderPlanLibraryCard(
        String title,
        String description,
        String summaryText,
        boolean isInUse,
        boolean isModified,
        boolean needsAttention,
        String iconName,
        Function0 onUsePlan,
        Function0 onEditPlan,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(622857457);
        int dirty = computeLibraryCardDirty(composer, title, description, summaryText, isInUse, isModified, needsAttention, iconName, onUsePlan, onEditPlan, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 38347923) != 38347922, dirty & 1)) {
            if ((defaultFlags & 16) != 0) {
                isModified = false;
            }
            if ((defaultFlags & 32) != 0) {
                needsAttention = false;
            }
            Modifier baseCard = ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(152.0F)),
                    NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                ),
                ThemeColors.INSTANCE.surface(composer, 6),
                null,
                2
            );
            long tintOverlay;
            if (isInUse) {
                composer.startReplaceGroup(1565577315);
                tintOverlay = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.1F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1565578268);
                composer.endReplaceGroup();
                tintOverlay = ComposeGraphics.colorTransparent();
            }
            long borderColor;
            if (isInUse) {
                composer.startReplaceGroup(1565580803);
                borderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.5F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1565581944);
                borderColor = ThemeColors.INSTANCE.divider(composer, 6);
                composer.endReplaceGroup();
            }
            Modifier cardModifier = ComposeLayout.paddingAll(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(baseCard, tintOverlay, null, 2),
                    ComposeUnits.dp(1.0F),
                    borderColor,
                    NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                ),
                ComposeUnits.dp(16.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, cardModifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            Modifier topRowModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy topRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, topRowPolicy, topRowModifier);
            RowScope topRowScope = RowScopeInstance.INSTANCE;

            Modifier iconBadge = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(30.0F)), NebulaUiPrimitives.getCORNER_SHAPE()),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.12F),
                null,
                2
            );
            MeasurePolicy badgePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, badgePolicy, iconBadge);
            Painter iconPainter = ComposeImageResources.rememberIconPainter(iconName, composer, 14 & (dirty >> 18));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                iconPainter,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(15.0F)),
                ThemeColors.INSTANCE.primary(composer, 6),
                composer,
                432 | Painter.$stable,
                0
            );
            composer.endNode();

            long titleColor;
            if (isInUse) {
                composer.startReplaceGroup(-1901120520);
                titleColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1901119530);
                titleColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            HotmTreePlannerView.renderSectionAlt(
                title,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                titleColor,
                TextUnitKt.getSp(14),
                ComposeLayout.rowWeight(topRowScope, Modifier.Companion, 1.0F, false, 2),
                null,
                1,
                composer,
                1575936 | (14 & dirty),
                32
            );

            if (needsAttention) {
                composer.startReplaceGroup(-1901113923);
                NebulaUiPrimitives.renderSection("Needs attention", ThemeColors.INSTANCE.error(composer, 6), null, composer, 6, 4);
                composer.endReplaceGroup();
            } else if (isModified) {
                composer.startReplaceGroup(-1901111395);
                NebulaUiPrimitives.renderSection("Modified", ThemeColors.INSTANCE.primary(composer, 6), null, composer, 6, 4);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1195150839);
                composer.endReplaceGroup();
            }
            composer.endNode();

            HotmTreePlannerView.renderSectionAlt(
                description,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                TextUnitKt.getSp(12),
                null,
                null,
                2,
                composer,
                1575936 | (14 & (dirty >> 3)),
                48
            );
            SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer, 0);

            Modifier footerRowModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy footerRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, footerRowPolicy, footerRowModifier);
            RowScope footerRowScope = RowScopeInstance.INSTANCE;

            Painter listIcon = ComposeImageResources.rememberIconPainter("list-ordered", composer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                listIcon,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                composer,
                432 | Painter.$stable,
                0
            );
            HotmTreePlannerView.renderSectionAlt(
                summaryText,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                TextUnitKt.getSp(12),
                ComposeLayout.rowWeight(footerRowScope, Modifier.Companion, 1.0F, false, 2),
                null,
                1,
                composer,
                1575936 | (14 & (dirty >> 6)),
                32
            );

            if (isInUse) {
                composer.startReplaceGroup(-1347854509);
                Modifier inUseModifier = ComposeLayout.paddingHVDefault(
                    ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR()),
                    ComposeUnits.dp(8.0F),
                    0.0F,
                    2
                );
                MeasurePolicy inUsePolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, inUsePolicy, inUseModifier);
                Painter checkIcon = ComposeImageResources.rememberIconPainter("check", composer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    checkIcon,
                    null,
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                    ThemeColors.INSTANCE.primary(composer, 6),
                    composer,
                    432 | Painter.$stable,
                    0
                );
                HotmTreePlannerView.renderSectionAlt(
                    "In use",
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    ThemeColors.INSTANCE.primary(composer, 6),
                    TextUnitKt.getSp(13),
                    null,
                    null,
                    0,
                    composer,
                    3078,
                    112
                );
                composer.endNode();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1347340374);
                NebulaUiPrimitives.renderSection(
                    "Use plan",
                    onUsePlan,
                    null,
                    null,
                    ButtonStyleVariant.Primary,
                    false,
                    composer,
                    24582 | (112 & (dirty >> 18)),
                    44
                );
                composer.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSection("Edit", onEditPlan, null, "pencil", null, false, composer, 3078 | (112 & (dirty >> 21)), 52);
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean capturedModified = isModified;
            final boolean capturedAttention = needsAttention;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContent(
                    title,
                    description,
                    summaryText,
                    isInUse,
                    capturedModified,
                    capturedAttention,
                    iconName,
                    onUsePlan,
                    onEditPlan,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    @Composable
    public static void renderPlanSettingWidget(
        HotmPlanSettingState settingState,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-536200310);
        int dirty = computeSettingWidgetDirty(composer, settingState, modifier, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            State observedConfigState = settingState.observeAsState(composer, HotmPlanSettingState.COMPOSE_STABILITY | (14 & dirty));
            Object rememberedExpanded = composer.rememberedValue();
            if (rememberedExpanded == Composer.Companion.getEmpty()) {
                rememberedExpanded = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedExpanded);
            }
            MutableState expandedState = (MutableState) rememberedExpanded;

            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);

            List<HotmTreePlannerView.HotmPlanChoice> allChoices = buildPlanChoices(observedConfigState);
            boolean isExpanded = HotmTreePlannerViewComponents.bridgeReadBoolean(expandedState);
            boolean isHovered = HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState);
            long targetBg;
            if (!isExpanded && !isHovered) {
                composer.startReplaceGroup(107598301);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.05F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(107596892);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F);
                composer.endReplaceGroup();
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
            float chevronRotation = isExpanded ? 180.0F : 0.0F;
            State animatedRotation = AnimateAsStateKt.animateFloatAsState(
                chevronRotation,
                ComposeInteraction.tween(120, 0, null, 6),
                0.0F,
                null,
                null,
                composer,
                48,
                28
            );

            Modifier outerRowModifier = ComposeLayout.width(modifier, ComposeUnits.dp(320.0F));
            MeasurePolicy outerRowPolicy = RowKt.rowMeasurePolicy(
                ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(
                    Arrangement.INSTANCE,
                    ComposeUnits.dp(8.0F),
                    Alignment.Companion.getEnd()
                ),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, outerRowPolicy, outerRowModifier);

            Modifier selectorBoxModifier = ComposeLayout.width(Modifier.Companion, HotmTreePlannerView.RATIO);
            MeasurePolicy selectorBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, selectorBoxPolicy, selectorBoxModifier);

            Object rememberedToggleDropdown = composer.rememberedValue();
            if (rememberedToggleDropdown == Composer.Companion.getEmpty()) {
                rememberedToggleDropdown = (Function0) (() -> HotmTreePlannerView.onUiStatePrimary(expandedState));
                composer.updateRememberedValue(rememberedToggleDropdown);
            }
            Modifier triggerModifier = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getFACTOR()),
                                NebulaUiPrimitives.getCORNER_SHAPE()
                            ),
                            HotmTreePlannerViewComponents.bridgeUnboxColor(animatedBg),
                            null,
                            2
                        ),
                        interactionSource,
                        null,
                        false,
                        null,
                        null,
                        (Function0) rememberedToggleDropdown,
                        28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                ComposeUnits.dp(12.0F),
                0.0F,
                2
            );
            MeasurePolicy triggerRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, triggerRowPolicy, triggerModifier);
            RowScope triggerRowScope = RowScopeInstance.INSTANCE;

            HotmTreePlannerView.renderSectionAlt(
                HotmTreePlannerViewComponents.bridgeReadObservedConfig(observedConfigState).getText(),
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer, 6),
                TextUnitKt.getSp(13),
                ComposeLayout.rowWeight(triggerRowScope, Modifier.Companion, 1.0F, false, 2),
                null,
                1,
                composer,
                1575936,
                32
            );
            Painter chevronPainter = ComposeImageResources.rememberIconPainter("chevron-down", composer, 6);
            boolean rotationChanged = composer.changed(animatedRotation);
            Object rememberedRotationLayer = composer.rememberedValue();
            if (rotationChanged || rememberedRotationLayer == Composer.Companion.getEmpty()) {
                rememberedRotationLayer = (Function1) (layerScope ->
                    HotmTreePlannerView.onSnakeMessage(animatedRotation, (GraphicsLayerScope) layerScope));
                composer.updateRememberedValue(rememberedRotationLayer);
            }
            Modifier chevronModifier = GraphicsLayerModifierKt.graphicsLayer(
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F)),
                (Function1) rememberedRotationLayer
            );
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                chevronPainter,
                "Choose HOTM plan",
                chevronModifier,
                ThemeColors.INSTANCE.onSurface(composer, 6),
                composer,
                48 | Painter.$stable,
                0
            );
            composer.endNode();

            boolean menuOpen = HotmTreePlannerViewComponents.bridgeReadBoolean(expandedState);
            Object rememberedDismiss = composer.rememberedValue();
            if (rememberedDismiss == Composer.Companion.getEmpty()) {
                rememberedDismiss = (Function0) (() -> HotmTreePlannerView.onUiState(expandedState));
                composer.updateRememberedValue(rememberedDismiss);
            }
            Function3 menuItemsLambda = ComposableLambdaKt.rememberComposableLambda(
                -1905183059,
                true,
                (Function3) (colScope, innerComposer, innerChanged) ->
                    HotmTreePlannerView.composeContentExtra(
                        allChoices,
                        settingState,
                        observedConfigState,
                        expandedState,
                        (ColumnScope) colScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                composer,
                54
            );
            NebulaDropdownMenu.renderSection(
                menuOpen,
                (Function0) rememberedDismiss,
                HotmTreePlannerView.RATIO,
                0.0F,
                0L,
                null,
                null,
                menuItemsLambda,
                composer,
                12583344,
                120
            );
            composer.endNode();

            boolean openChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changedInstance(settingState));
            Object rememberedOpenPlanner = composer.rememberedValue();
            if (openChanged || rememberedOpenPlanner == Composer.Companion.getEmpty()) {
                rememberedOpenPlanner = (Function0) (() -> HotmTreePlannerView.onContext(settingState));
                composer.updateRememberedValue(rememberedOpenPlanner);
            }
            NebulaUiPrimitives.renderSection("Open Planner", (Function0) rememberedOpenPlanner, null, null, null, false, composer, 6, 60);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContent(
                    settingState,
                    capturedModifier,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    @Composable
    public static void renderStyledText(
        String text,
        TextStyle style,
        long color,
        long fontSize,
        Modifier modifier,
        TextAlign textAlign,
        int maxLines,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-58722367);
        int dirty = computeStyledTextDirty(composer, text, style, color, fontSize, modifier, textAlign, maxLines, changed, defaultFlags);
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 32) != 0) {
                textAlign = null;
            }
            if ((defaultFlags & 64) != 0) {
                maxLines = Integer.MAX_VALUE;
            }
            ComposeTextUnitReflectBridge.TextUnitKt_checkArithmetic__R2X_6o(fontSize);
            long lineHeight = TextUnitKt.pack(
                ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(fontSize),
                ComposeTextUnitReflectBridge.TextUnit_getValue_impl(fontSize) * 1.3F
            );
            int overflow = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                text,
                modifier,
                color,
                null,
                fontSize,
                null,
                null,
                null,
                0L,
                null,
                textAlign,
                lineHeight,
                overflow,
                false,
                maxLines,
                0,
                null,
                style,
                composer,
                (14 & dirty) | (112 & (dirty >> 9)) | (896 & dirty) | (57344 & (dirty << 3)),
                384 | (14 & (dirty >> 15)) | (57344 & (dirty >> 6)) | (29360128 & (dirty << 18)),
                107496
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            final TextAlign capturedAlign = textAlign;
            final int capturedMaxLines = maxLines;
            scopeUpdateScope.updateScope((Function2) (recomposer, recomposedChanged) ->
                HotmTreePlannerView.composeContentAlt(
                    text,
                    style,
                    color,
                    fontSize,
                    capturedModifier,
                    capturedAlign,
                    capturedMaxLines,
                    changed,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) recomposedChanged).intValue()
                ));
        }
    }

    private static List<HotmTreePlannerView.HotmPlanChoice> buildPlanChoices(State observedConfigState) {
        List<HotmTreePlannerView.HotmPlanChoice> presetChoices = new ArrayList<>(
            CollectionsKt.collectionSizeOrDefault(HotmTreePlannerView.items, 10)
        );
        for (Object item : HotmTreePlannerView.items) {
            HotmPresetPlanType preset = (HotmPresetPlanType) item;
            presetChoices.add(new HotmTreePlannerView.HotmPlanChoice(preset.getLabel(), preset));
        }
        List customPlans = HotmTreePlannerViewComponents.bridgeReadObservedConfig(observedConfigState).getCustomPlans();
        List<HotmTreePlannerView.HotmPlanChoice> customChoices = new ArrayList<>(
            CollectionsKt.collectionSizeOrDefault(customPlans, 10)
        );
        for (Object item : customPlans) {
            HotmSavedPlan saved = (HotmSavedPlan) item;
            customChoices.add(new HotmTreePlannerView.HotmPlanChoice(saved.getName(), HotmPresetPlanType.CUSTOM, saved.getId()));
        }
        return CollectionsKt.plus(presetChoices, customChoices);
    }

    private static int computeLibraryCardDirty(
        Composer composer,
        String title,
        String description,
        String summaryText,
        boolean isInUse,
        boolean isModified,
        boolean needsAttention,
        String iconName,
        Function0 onUsePlan,
        Function0 onEditPlan,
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
        if ((idx & 384) == 0) {
            dirty |= composer.changed(summaryText) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changed(isInUse) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((idx & 24576) == 0) {
            dirty |= composer.changed(isModified) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((idx & 196608) == 0) {
            dirty |= composer.changed(needsAttention) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            dirty |= composer.changed(iconName) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            dirty |= composer.changedInstance(onUsePlan) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            dirty |= composer.changedInstance(onEditPlan) ? 67108864 : 33554432;
        }
        return dirty;
    }

    private static int computeSettingWidgetDirty(
        Composer composer,
        HotmPlanSettingState settingState,
        Modifier modifier,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean stateChanged = (idx & 8) == 0 ? composer.changed(settingState) : composer.changedInstance(settingState);
            dirty |= stateChanged ? 4 : 2;
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((idx & 48) == 0) {
            dirty |= composer.changed(modifier) ? 32 : 16;
        }
        return dirty;
    }

    private static int computeStyledTextDirty(
        Composer composer,
        String text,
        TextStyle style,
        long color,
        long fontSize,
        Modifier modifier,
        TextAlign textAlign,
        int maxLines,
        int changed,
        int defaultFlags
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changed(text) ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(style) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(color) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changed(fontSize) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((changed & 24576) == 0) {
            dirty |= composer.changed(modifier) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((changed & 196608) == 0) {
            dirty |= composer.changed(textAlign) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((changed & 1572864) == 0) {
            dirty |= composer.changed(maxLines) ? 1048576 : 524288;
        }
        return dirty;
    }
}
