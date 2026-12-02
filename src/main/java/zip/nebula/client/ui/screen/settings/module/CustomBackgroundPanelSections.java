package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.CustomBackgroundManager;
import zip.nebula.client.ui.screen.settings.CustomBackgroundSettingsUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class CustomBackgroundPanelSections {

    private CustomBackgroundPanelSections() {
    }

    private static boolean readBooleanState(State state) {
        return (Boolean) state.getValue();
    }

    private static String readStringState(State state) {
        return (String) state.getValue();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderOverlayPanel(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(876711233);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Object rememberedEnabled = composer2.rememberedValue();
            if (rememberedEnabled == Composer.Companion.getEmpty()) {
                rememberedEnabled = new BooleanSettingState(ClientGeneralSettings.INSTANCE.getCustomBackgroundEnabled());
                composer2.updateRememberedValue(rememberedEnabled);
            }
            BooleanSettingState enabledSetting = (BooleanSettingState) rememberedEnabled;
            StringSettingState sourceSetting = (StringSettingState) ComposeStateUtils.remember(
                    composer2, () -> new StringSettingState(ClientGeneralSettings.INSTANCE.getCustomBackgroundSource2())
            );
            BooleanSettingState blurSetting = (BooleanSettingState) ComposeStateUtils.remember(
                    composer2, () -> new BooleanSettingState(ClientGeneralSettings.INSTANCE.getCustomBackgroundBlur())
            );
            DurationSettingDescriptor dimDescriptor = (DurationSettingDescriptor) ComposeStateUtils.remember(
                    composer2, () -> new DurationSettingDescriptor(ClientGeneralSettings.INSTANCE.getCustomBackgroundDim2())
            );
            State enabledState = enabledSetting.observeAsState(composer2, BooleanSettingState.COMPOSE_STABILITY);
            State sourceState = sourceSetting.observeAsState(composer2, StringSettingState.COMPOSE_STABILITY);
            State blurState = blurSetting.observeAsState(composer2, BooleanSettingState.COMPOSE_STABILITY);
            FocusManager focusManager = (FocusManager) composer2.consume(CompositionLocalsKt.getLocalFocusManager());

            Object rememberedDraft = composer2.rememberedValue();
            if (rememberedDraft == Composer.Companion.getEmpty()) {
                rememberedDraft = ComposeStateUtils.mutableStateOf(readStringState(sourceState));
                composer2.updateRememberedValue(rememberedDraft);
            }
            MutableState draftState = (MutableState) rememberedDraft;
            String currentSource = readStringState(sourceState);
            boolean sourceStateChanged = composer2.changed(sourceState);
            Object rememberedSyncTask = composer2.rememberedValue();
            if (sourceStateChanged || rememberedSyncTask == Composer.Companion.getEmpty()) {
                rememberedSyncTask = new CustomBackgroundSettingsUi.AsyncTask(sourceState, draftState, null);
                composer2.updateRememberedValue(rememberedSyncTask);
            }
            EffectsKt.LaunchedEffect(currentSource, (Function2) rememberedSyncTask, composer2, 0);

            boolean sourceMatchesSaved = Objects.equals(
                    StringsKt.trim(readStringState(draftState)).toString(), readStringState(sourceState)
            );
            Modifier cardModifier = buildPanelCardModifier(composer2);
            MeasurePolicy outerColumnPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerColumnPolicy, cardModifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            Modifier headerModifier = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(16.0F), ComposeUnits.dp(14.0F), ComposeUnits.dp(14.0F), ComposeUnits.dp(12.0F)
            );
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, headerModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier titleColModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy titleColPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, titleColPolicy, titleColModifier);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Custom Background", null, ThemeColors.INSTANCE.onBackground(composer2, 6), null,
                    TextUnitKt.getSp(14), null, null, null, 0L, null, null, TextUnitKt.getSp(18),
                    0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24582, 48, 129002
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Replace the animated menu background with your own image or GIF.", null,
                    ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(11), null, null, null,
                    0L, null, null, TextUnitKt.getSp(14), 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24582, 48, 129002
            );
            composer2.endNode();

            boolean isEnabled = readBooleanState(enabledState);
            boolean enabledSettingChanged = composer2.changedInstance(enabledSetting);
            Function1 toggleCallback = (Function1) ComposeStateUtils.remember(
                    composer2, enabledSettingChanged,
                    () -> (Function1) (boolVal -> CustomBackgroundSettingsUi.resolveTarget(
                            enabledSetting, ((Boolean) boolVal).booleanValue()
                    ))
            );
            NebulaUiPrimitives.renderSection(isEnabled, toggleCallback, null, false, composer2, 0, 12);
            composer2.endNode();

            Function3 expandedContent = ComposableLambdaKt.rememberComposableLambda(
                    1214572815, true,
                    (Function3) (scope, c, num) -> renderExpandedControls(
                            sourceState, sourceSetting, focusManager, sourceMatchesSaved, draftState,
                            blurSetting, blurState, dimDescriptor,
                            (AnimatedVisibilityScope) scope, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                    columnScope, readBooleanState(enabledState), null,
                    ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(
                            null, Alignment.Companion.getTop(), false, null, 13, null
                    ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                    ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(
                            null, Alignment.Companion.getTop(), false, null, 13, null
                    ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                    null, expandedContent, composer2, 1600518, 18
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> CustomBackgroundSettingsUi.renderContent(
                            idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    private static Modifier buildPanelCardModifier(Composer composer) {
        Modifier base = ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(360.0F));
        long offsetXBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
        long offsetYBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(4.0F));
        long dpOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(
                (offsetXBits << 32) | (offsetYBits & 0xFFFFFFFFL)
        );
        Shadow dropShadow = KotlinReflectBridge.newSynthetic(
                Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ComposeUnits.dp(20.0F), ThemeColors.INSTANCE.scrim(composer, 6), ComposeUnits.dp(4.0F),
                dpOffset, 0.35F, 0, 32, null
        );
        Modifier shadowed = ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                        ShadowKt.dropShadow(base, CustomBackgroundSettingsUi.CORNER_SHAPE, dropShadow),
                        CustomBackgroundSettingsUi.CORNER_SHAPE
                ),
                ThemeColors.INSTANCE.background(composer, 6), null, 2
        );
        Modifier bordered = ComposeGraphics.border(
                shadowed, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.divider(composer, 6),
                CustomBackgroundSettingsUi.CORNER_SHAPE
        );
        MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer, InteractionSourceKt::MutableInteractionSource
        );
        Object noopClick = composer.rememberedValue();
        if (noopClick == Composer.Companion.getEmpty()) {
            noopClick = (Function0) CustomBackgroundSettingsUi::resolveTarget;
            composer.updateRememberedValue(noopClick);
        }
        return ComposeInteraction.clickable(
                bordered, interactionSource, null, false, null, null, (Function0) noopClick, 28
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderExpandedControls(
            State sourceState, StringSettingState sourceSetting, FocusManager focusManager,
            boolean sourceMatchesSaved, MutableState draftState, BooleanSettingState blurSetting,
            State blurState, DurationSettingDescriptor dimDescriptor,
            AnimatedVisibilityScope animatedVisibilityScope, Composer composer2, int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            MeasurePolicy rootPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rootPolicy, Modifier.Companion);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);

            Modifier sourcePad = ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(16.0F));
            MeasurePolicy sourceSectionPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, sourceSectionPolicy, sourcePad);
            MeasurePolicy innerSourcePolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerSourcePolicy, Modifier.Companion);
            renderSourceInputRow(sourceState, sourceSetting, focusManager, sourceMatchesSaved, draftState, composer2);
            renderOpenFolderRow(composer2);
            CustomBackgroundStatusUi.renderStatusSection(CustomBackgroundManager.INSTANCE.getStatePrimary(), composer2, 0);
            composer2.endNode();
            composer2.endNode();

            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            Function2 blurToggleSlot = ComposableLambdaKt.rememberComposableLambda(
                    -523119939, true,
                    (Function2) (c, num) -> CustomBackgroundSettingsUi.renderContent(
                            blurSetting, blurState, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            CustomBackgroundStatusUi.renderSettingRow("Blur", "Soften the image behind menus", blurToggleSlot, composer2, 438);
            NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer2, 54, 0);

            Modifier dimPadding = ComposeLayout.paddingHV(
                    Modifier.Companion, ComposeUnits.dp(16.0F), ComposeUnits.dp(10.0F)
            );
            MeasurePolicy dimColPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, dimColPolicy, dimPadding);
            CustomBackgroundStatusUi.renderSettingTextColumn("Dim", "Darken the image for readability", null, composer2, 54, 4);
            NumberInputWidget.renderSection(
                    dimDescriptor, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    composer2, 48 | DurationSettingDescriptor.STABILITY_FLAGS, 0
            );
            composer2.endNode();
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(4.0F)), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    private static void renderSourceInputRow(
            State sourceState, StringSettingState sourceSetting, FocusManager focusManager,
            boolean sourceMatchesSaved, MutableState draftState, Composer composer2
    ) {
        MeasurePolicy inputRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer2, inputRowPolicy, Modifier.Companion);
        RowScope rowScope = RowScopeInstance.INSTANCE;
        String draftText = readStringState(draftState);
        Modifier inputModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);

        Object rememberedOnChange = composer2.rememberedValue();
        if (rememberedOnChange == Composer.Companion.getEmpty()) {
            rememberedOnChange = (Function1) (str -> CustomBackgroundSettingsUi.resolveUiState(draftState, (String) str));
            composer2.updateRememberedValue(rememberedOnChange);
        }
        boolean submitChanged = composer2.changed(sourceState)
                | composer2.changedInstance(sourceSetting)
                | composer2.changedInstance(focusManager);
        Object rememberedOnSubmit = composer2.rememberedValue();
        if (submitChanged || rememberedOnSubmit == Composer.Companion.getEmpty()) {
            KFunction submitRef = new CustomBackgroundSettingsUi.ApplySourceRef2(
                    sourceSetting, focusManager, draftState, sourceState
            );
            composer2.updateRememberedValue(submitRef);
            rememberedOnSubmit = submitRef;
        }
        NebulaUiPrimitives.renderSection(
                draftText, (Function1) rememberedOnChange, inputModifier, "Image URL or file path", "image",
                false, false, null, 0, null, null, null, null, (Function0) rememberedOnSubmit, composer2, 27696, 0, 8160
        );

        String actionIcon = sourceMatchesSaved ? "refresh-cw" : "check";
        String actionTooltip = sourceMatchesSaved ? "Reload background" : "Apply source";
        boolean hasNonBlankDraft = !StringsKt.isBlank(readStringState(draftState));
        boolean buttonChanged = composer2.changed(sourceState)
                | composer2.changedInstance(sourceSetting)
                | composer2.changedInstance(focusManager);
        Object rememberedApplyClick = composer2.rememberedValue();
        if (buttonChanged || rememberedApplyClick == Composer.Companion.getEmpty()) {
            rememberedApplyClick = new CustomBackgroundSettingsUi.ApplySourceRef(
                    sourceSetting, focusManager, draftState, sourceState
            );
            composer2.updateRememberedValue(rememberedApplyClick);
        }
        NebulaUiPrimitives.renderSectionAlt(
                actionIcon, actionTooltip, (Function0) rememberedApplyClick, null,
                hasNonBlankDraft, false, !sourceMatchesSaved, 0.0F, 0.0F, composer2, 0, 424
        );
        composer2.endNode();
    }

    @Composable
    private static void renderOpenFolderRow(Composer composer2) {
        MeasurePolicy folderRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer2, folderRowPolicy, Modifier.Companion);
        RowScope rowScope = RowScopeInstance.INSTANCE;
        Modifier hintModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
        long hintColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "A URL, an absolute path, or a file in .minecraft/Nebula.", hintModifier, hintColor, null,
                TextUnitKt.getSp(11), null, null, null, 0L, null, null, TextUnitKt.getSp(14),
                0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24582, 48, 129000
        );
        Object openFolderAction = composer2.rememberedValue();
        if (openFolderAction == Composer.Companion.getEmpty()) {
            openFolderAction = (Function0) CustomBackgroundSettingsUi::resolveTargetPrimary;
            composer2.updateRememberedValue(openFolderAction);
        }
        NebulaUiPrimitives.renderSection(
                "Open folder", (Function0) openFolderAction, null, "folder-open",
                ButtonStyleVariant.Ghost, false, composer2, 27702, 36
        );
        composer2.endNode();
    }
}
