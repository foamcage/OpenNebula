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
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPlanSharingCodec;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.hotm.HotmPlannerTab;
import zip.nebula.client.feature.mining.hotm.HotmPresetPlanType;
import zip.nebula.client.feature.mining.hotm.HotmSavedPlan;
import zip.nebula.client.feature.mining.hotm.HotmSummaryCategory;
import zip.nebula.client.feature.mining.hotm.HotmTransferMode;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewSections;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class HotmPlannerRootSectionUi {
    private HotmPlannerRootSectionUi() {
    }

    @Composable
    public static void renderPlannerModalRoot(
        HotmPlannerConfig initialConfig,
        Function1 onSave,
        Function1 onImportMerge,
        Function0 onClose,
        Composer composer,
        int idx
    ) {
        composer = composer.startRestartGroup(-98850793);
        int dirty = computeRootDirty(composer, initialConfig, onSave, onImportMerge, onClose, idx);
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            Object rememberedPersisted = composer.rememberedValue();
            if (rememberedPersisted == Composer.Companion.getEmpty()) {
                rememberedPersisted = ComposeStateUtils.mutableStateOf(initialConfig.getHotmPlannerAlt());
                composer.updateRememberedValue(rememberedPersisted);
            }
            MutableState persistedConfigState = (MutableState) rememberedPersisted;
            MutableState draftConfigState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(initialConfig.getHotmPlannerAlt()));
            MutableState activeTabState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(HotmPlannerTab.LIBRARY));
            MutableState summaryCategoryState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(HotmSummaryCategory.MITHRIL));
            MutableFloatState zoomState = (MutableFloatState) ComposeStateUtils.remember(composer, () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(1.0F));
            MutableState includeUnlockState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(true));
            MutableState selectedPerkState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState levelInputState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf("10"));
            MutableState isRenamingState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(false));

            Object rememberedRenameText = composer.rememberedValue();
            if (rememberedRenameText == Composer.Companion.getEmpty()) {
                rememberedRenameText = ComposeStateUtils.mutableStateOf(HotmTreePlannerViewComponents.bridgeReadDraftConfig(draftConfigState).getText());
                composer.updateRememberedValue(rememberedRenameText);
            }
            MutableState renameTextState = (MutableState) rememberedRenameText;
            MutableState confirmDeleteState = (MutableState) ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(false));

            Object rememberedTransferMode = composer.rememberedValue();
            if (rememberedTransferMode == Composer.Companion.getEmpty()) {
                rememberedTransferMode = ComposeStateUtils.mutableStateOf(null);
                composer.updateRememberedValue(rememberedTransferMode);
            }
            MutableState transferModeState = (MutableState) rememberedTransferMode;

            Object rememberedImportedPlans = composer.rememberedValue();
            if (rememberedImportedPlans == Composer.Companion.getEmpty()) {
                rememberedImportedPlans = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
                composer.updateRememberedValue(rememberedImportedPlans);
            }
            MutableState importedPlansState = (MutableState) rememberedImportedPlans;

            HotmPlannerConfig draftConfig = HotmTreePlannerViewComponents.bridgeReadDraftConfig(draftConfigState);
            HotmPlan activePlan = draftConfig.getHotmPlan();
            int plannedActionCount = HotmTreePlannerView.resolveCountForHotmPlan(activePlan);
            List validationErrors = activePlan.getItems();
            boolean canSaveAll = areAllPlansValid(draftConfig);
            Boolean hasTransferDialog = Boolean.valueOf(HotmTreePlannerViewComponents.bridgeReadTransferMode(transferModeState) != null);

            Object rememberedDisposable = composer.rememberedValue();
            if (rememberedDisposable == Composer.Companion.getEmpty()) {
                rememberedDisposable = (Function1) (scope ->
                    HotmTreePlannerView.computeDisposableEffectResult(transferModeState, (DisposableEffectScope) scope));
                composer.updateRememberedValue(rememberedDisposable);
            }
            EffectsKt.DisposableEffect(hasTransferDialog, (Function1) rememberedDisposable, composer, 48);

            Modifier backdropModifier = ComposeLayout.paddingHV(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(40.0F), ComposeUnits.dp(28.0F));
            ComposeLayoutHelpers.beginLayoutNode(composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), backdropModifier);

            Modifier modalModifier = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                        ComposeLayout.fillMaxSize(ComposeLayout.widthIn(Modifier.Companion, 0.0F, ComposeUnits.dp(1540.0F), 1), 0.0F, 1),
                        NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                    ),
                    ThemeColors.INSTANCE.surface(composer, 6),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer, 6),
                NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0), modalModifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            Modifier topBarModifier = ComposeLayout.paddingLTRB(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(58.0F)),
                ComposeUnits.dp(20.0F),
                0.0F,
                ComposeUnits.dp(12.0F),
                0.0F,
                10
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54), topBarModifier);
            RowScope topRowScope = RowScopeInstance.INSTANCE;

            Modifier brandRowModifier = ComposeLayout.rowWeight(topRowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeLayoutHelpers.beginLayoutNode(composer, RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer, 54), brandRowModifier);
            RowScope brandRowScope = RowScopeInstance.INSTANCE;

            Painter treeIcon = ComposeImageResources.rememberIconPainter("tree", composer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(treeIcon, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)), ThemeColors.INSTANCE.primary(composer, 6), composer, 432 | Painter.$stable, 0);
            HotmTreePlannerView.renderSectionAlt("Auto HOTM Upgrader", NebulaTypography.INSTANCE.getTITLE_STYLE(), ThemeColors.INSTANCE.onBackground(composer, 6), TextUnitKt.getSp(20), null, null, 1, composer, 1575942, 48);
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.width(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(16.0F)), ComposeUnits.dp(1.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.4F),
                    null,
                    2
                ),
                composer,
                0
            );
            String topBarHint = HotmTreePlannerViewComponents.bridgeReadTab(activeTabState) == HotmPlannerTab.LIBRARY
                ? "Choose a plan for the macro to follow."
                : "Build the upgrade path in the order you want it followed.";
            HotmTreePlannerView.renderSectionAlt(topBarHint, NebulaTypography.INSTANCE.getSUBTITLE_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(13), ComposeLayout.rowWeight(brandRowScope, Modifier.Companion, 1.0F, false, 2), null, 1, composer, 1575936, 32);
            composer.endNode();

            Object rememberedExport = composer.rememberedValue();
            if (rememberedExport == Composer.Companion.getEmpty()) {
                rememberedExport = (Function0) (() -> HotmTreePlannerView.onUiStateFallback(transferModeState));
                composer.updateRememberedValue(rememberedExport);
            }
            NebulaUiPrimitives.renderSection("Export", (Function0) rememberedExport, null, "arrow-up", null, false, composer, 3126, 52);

            Object rememberedImport = composer.rememberedValue();
            if (rememberedImport == Composer.Companion.getEmpty()) {
                rememberedImport = (Function0) (() -> HotmTreePlannerView.onUiStateSecondary(importedPlansState, transferModeState));
                composer.updateRememberedValue(rememberedImport);
            }
            NebulaUiPrimitives.renderSection("Import", (Function0) rememberedImport, null, "arrow-down", null, false, composer, 3126, 52);

            boolean saveChanged = (dirty & 112) == 32 | (dirty & 7168) == 2048;
            Object rememberedSave = composer.rememberedValue();
            if (saveChanged || rememberedSave == Composer.Companion.getEmpty()) {
                rememberedSave = (Function0) (() -> HotmTreePlannerView.onFunction(onSave, onClose, draftConfigState));
                composer.updateRememberedValue(rememberedSave);
            }
            NebulaUiPrimitives.renderSection("Save", (Function0) rememberedSave, null, "check", ButtonStyleVariant.Primary, canSaveAll, composer, 27654, 4);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
            NebulaUiPrimitives.renderSectionAlt("x", "Close without saving", onClose, null, false, false, false, 0.0F, 0.0F, composer, 54 | (896 & (dirty >> 3)), 504);
            composer.endNode();
            NebulaUiPrimitives.renderSection(null, composer, 0, 1);

            if (HotmTreePlannerViewComponents.bridgeReadTab(activeTabState) == HotmPlannerTab.LIBRARY) {
                composer.startReplaceGroup(1388867977);
                HotmPlannerConfig currentDraft = HotmTreePlannerViewComponents.bridgeReadDraftConfig(draftConfigState);
                Function1 onUsePreset = (Function1) ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (preset -> HotmTreePlannerView.onUiStateAlt(draftConfigState, selectedPerkState, isRenamingState, confirmDeleteState, renameTextState, (HotmPresetPlanType) preset))
                );
                Function1 onEditPreset = (Function1) ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (preset -> HotmTreePlannerView.onUiStateExtra(draftConfigState, selectedPerkState, isRenamingState, confirmDeleteState, renameTextState, activeTabState, (HotmPresetPlanType) preset))
                );
                Function1 onUseCustom = (Function1) ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (planId -> HotmTreePlannerView.onUiStateExtra(draftConfigState, selectedPerkState, isRenamingState, confirmDeleteState, renameTextState, (String) planId))
                );
                Function1 onEditCustom = (Function1) ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (planId -> HotmTreePlannerView.onUiState(draftConfigState, selectedPerkState, isRenamingState, confirmDeleteState, renameTextState, activeTabState, (String) planId))
                );
                Function0 onCreateNew = (Function0) ComposeStateUtils.remember(
                    composer,
                    () -> (Function0) (() -> HotmTreePlannerView.onUiStatePrimary(draftConfigState, selectedPerkState, isRenamingState, confirmDeleteState, renameTextState, activeTabState))
                );
                HotmTreePlannerViewComponents.renderSection(
                    currentDraft,
                    onUsePreset,
                    onEditPreset,
                    onUseCustom,
                    onEditCustom,
                    onCreateNew,
                    ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                    composer,
                    224688 | HotmPlannerConfig.COMPOSE_STABILITY,
                    0
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1389779253);
                Modifier subBarModifier = ComposeLayout.paddingHVDefault(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(60.0F)),
                    ComposeUnits.dp(16.0F),
                    0.0F,
                    2
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54), subBarModifier);
                RowScope subRowScope = RowScopeInstance.INSTANCE;

                Object rememberedBackToPlans = composer.rememberedValue();
                if (rememberedBackToPlans == Composer.Companion.getEmpty()) {
                    rememberedBackToPlans = (Function0) (() -> HotmTreePlannerView.onUiState(selectedPerkState, isRenamingState, confirmDeleteState, activeTabState));
                    composer.updateRememberedValue(rememberedBackToPlans);
                }
                NebulaUiPrimitives.renderSection("Plans", (Function0) rememberedBackToPlans, null, "chevron-left", ButtonStyleVariant.Ghost, false, composer, 27702, 36);

                Modifier nameColModifier = ComposeLayout.paddingLTRB(ComposeLayout.rowWeight(subRowScope, Modifier.Companion, 1.0F, false, 2), ComposeUnits.dp(4.0F), 0.0F, 0.0F, 0.0F, 14);
                ComposeLayoutHelpers.beginLayoutNode(composer, ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6), nameColModifier);

                if (HotmTreePlannerViewComponents.bridgeReadBoolean(isRenamingState)) {
                    composer.startReplaceGroup(228799693);
                    String currentRenameText = HotmTreePlannerViewComponents.bridgeReadString(renameTextState);
                    Object rememberedOnRenameInput = composer.rememberedValue();
                    if (rememberedOnRenameInput == Composer.Companion.getEmpty()) {
                        rememberedOnRenameInput = (Function1) (newName -> HotmTreePlannerView.onUiStatePrimary(renameTextState, (String) newName));
                        composer.updateRememberedValue(rememberedOnRenameInput);
                    }
                    Modifier renameFieldModifier = ComposeLayout.fillMaxWidth(ComposeLayout.widthIn(Modifier.Companion, 0.0F, ComposeUnits.dp(300.0F), 1), 0.0F, 1);
                    Object rememberedOnRenameSubmit = composer.rememberedValue();
                    if (rememberedOnRenameSubmit == Composer.Companion.getEmpty()) {
                        rememberedOnRenameSubmit = (Function0) (() -> HotmTreePlannerView.onUiStatePrimary(renameTextState, draftConfigState, isRenamingState));
                        composer.updateRememberedValue(rememberedOnRenameSubmit);
                    }
                    NebulaUiPrimitives.renderSection(
                        currentRenameText,
                        (Function1) rememberedOnRenameInput,
                        renameFieldModifier,
                        "Plan name",
                        null,
                        false,
                        false,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                        0,
                        null,
                        null,
                        null,
                        null,
                        (Function0) rememberedOnRenameSubmit,
                        composer,
                        3504,
                        3072,
                        8048
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(229306450);
                    HotmTreePlannerView.renderSectionAlt(
                        HotmTreePlannerViewComponents.bridgeReadDraftConfig(draftConfigState).getText(),
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                        ThemeColors.INSTANCE.onBackground(composer, 6),
                        TextUnitKt.getSp(15),
                        null,
                        null,
                        1,
                        composer,
                        1575936,
                        48
                    );
                    composer.endReplaceGroup();
                }

                HotmPlannerConfig latestDraft = HotmTreePlannerViewComponents.bridgeReadDraftConfig(draftConfigState);
                String statusSubtitle = resolveSubheaderSubtitle(validationErrors, latestDraft, plannedActionCount);
                TextStyle statusStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                long statusColor;
                if (!validationErrors.isEmpty()) {
                    composer.startReplaceGroup(1947084855);
                    statusColor = ThemeColors.INSTANCE.error(composer, 6);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1947085630);
                    statusColor = ThemeColors.INSTANCE.onSurface(composer, 6);
                    composer.endReplaceGroup();
                }
                HotmTreePlannerView.renderSectionAlt(statusSubtitle, statusStyle, statusColor, TextUnitKt.getSp(12), null, null, 1, composer, 1575936, 48);
                composer.endNode();

                if (latestDraft.getPreset() == HotmPresetPlanType.CUSTOM) {
                    composer.startReplaceGroup(112970034);
                    if (HotmTreePlannerViewComponents.bridgeReadBoolean(isRenamingState)) {
                        composer.startReplaceGroup(112999639);
                        boolean canFinishRename = !StringsKt.isBlank(HotmTreePlannerViewComponents.bridgeReadString(renameTextState));
                        Object rememberedDoneRename = composer.rememberedValue();
                        if (rememberedDoneRename == Composer.Companion.getEmpty()) {
                            rememberedDoneRename = (Function0) (() -> HotmTreePlannerView.onUiState(renameTextState, draftConfigState, isRenamingState));
                            composer.updateRememberedValue(rememberedDoneRename);
                        }
                        NebulaUiPrimitives.renderSection("Done", (Function0) rememberedDoneRename, null, "check", ButtonStyleVariant.Primary, canFinishRename, composer, 27702, 4);
                        composer.endReplaceGroup();
                    } else {
                        composer.startReplaceGroup(113390270);
                        Object rememberedStartRename = composer.rememberedValue();
                        if (rememberedStartRename == Composer.Companion.getEmpty()) {
                            rememberedStartRename = (Function0) (() -> HotmTreePlannerView.onUiStatePrimary(draftConfigState, renameTextState, isRenamingState, confirmDeleteState));
                            composer.updateRememberedValue(rememberedStartRename);
                        }
                        NebulaUiPrimitives.renderSection("Rename", (Function0) rememberedStartRename, null, "pencil", null, false, composer, 3126, 52);

                        String deleteLabel = HotmTreePlannerViewComponents.bridgeReadBoolean(confirmDeleteState) ? "Confirm" : "Delete";
                        Object rememberedDelete = composer.rememberedValue();
                        if (rememberedDelete == Composer.Companion.getEmpty()) {
                            rememberedDelete = (Function0) (() -> HotmTreePlannerView.onUiState(confirmDeleteState, draftConfigState, selectedPerkState, isRenamingState, renameTextState, activeTabState));
                            composer.updateRememberedValue(rememberedDelete);
                        }
                        NebulaUiPrimitives.renderSection(deleteLabel, (Function0) rememberedDelete, null, "trash-2", ButtonStyleVariant.Danger, false, composer, 27696, 36);
                        composer.endReplaceGroup();
                    }
                    composer.endReplaceGroup();
                } else if (latestDraft.isConfigReady()) {
                    composer.startReplaceGroup(114574408);
                    Object rememberedResetPreset = composer.rememberedValue();
                    if (rememberedResetPreset == Composer.Companion.getEmpty()) {
                        rememberedResetPreset = (Function0) (() -> HotmTreePlannerView.onUiState(draftConfigState, selectedPerkState, isRenamingState, confirmDeleteState, renameTextState));
                        composer.updateRememberedValue(rememberedResetPreset);
                    }
                    NebulaUiPrimitives.renderSection("Reset preset", (Function0) rememberedResetPreset, null, "refresh-cw", null, false, composer, 3126, 52);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(114727207);
                    composer.endReplaceGroup();
                }

                if (!HotmTreePlannerViewComponents.bridgeReadBoolean(isRenamingState)) {
                    composer.startReplaceGroup(114787874);
                    if (HotmTreePlannerViewComponents.bridgeReadTab(activeTabState) == HotmPlannerTab.ORDER) {
                        composer.startReplaceGroup(114826903);
                        SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
                        Object rememberedContinue = composer.rememberedValue();
                        if (rememberedContinue == Composer.Companion.getEmpty()) {
                            rememberedContinue = (Function0) (() -> HotmTreePlannerView.onUiStateNext(activeTabState));
                            composer.updateRememberedValue(rememberedContinue);
                        }
                        NebulaUiPrimitives.renderSection("Continue building", (Function0) rememberedContinue, null, "tree", null, false, composer, 3126, 52);
                        composer.endReplaceGroup();
                    } else if (plannedActionCount > 0) {
                        composer.startReplaceGroup(115065882);
                        SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
                        Object rememberedReview = composer.rememberedValue();
                        if (rememberedReview == Composer.Companion.getEmpty()) {
                            rememberedReview = (Function0) (() -> HotmTreePlannerView.onUiStatePrimaryAlt(selectedPerkState, activeTabState));
                            composer.updateRememberedValue(rememberedReview);
                        }
                        NebulaUiPrimitives.renderSection("Review plan", (Function0) rememberedReview, null, "list-ordered", null, false, composer, 3126, 52);
                        composer.endReplaceGroup();
                    } else {
                        composer.startReplaceGroup(115508903);
                        composer.endReplaceGroup();
                    }
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(115530727);
                    composer.endReplaceGroup();
                }
                composer.endNode();
                NebulaUiPrimitives.renderSection(null, composer, 0, 1);

                if (HotmTreePlannerViewComponents.bridgeReadTab(activeTabState) == HotmPlannerTab.BUILD) {
                    composer.startReplaceGroup(1394796727);
                    HotmPerkId selectedPerk = HotmTreePlannerViewComponents.bridgeReadSelectedPerk(selectedPerkState);
                    boolean includeUnlock = HotmTreePlannerViewComponents.bridgeReadBoolean(includeUnlockState);
                    String levelInput = HotmTreePlannerViewComponents.bridgeReadString(levelInputState);
                    float zoomFactor = HotmTreePlannerViewComponents.bridgeReadFloat(zoomState);

                    Object rememberedOnZoom = composer.rememberedValue();
                    if (rememberedOnZoom == Composer.Companion.getEmpty()) {
                        rememberedOnZoom = (Function1) (newZoom -> HotmTreePlannerView.onProgressState(zoomState, KotlinReflectBridge.unboxFloat(newZoom)));
                        composer.updateRememberedValue(rememberedOnZoom);
                    }
                    boolean activePlanChanged = composer.changedInstance(activePlan);
                    Function1 onSelectPerk = (Function1) ComposeStateUtils.remember(
                        composer,
                        activePlanChanged,
                        () -> (Function1) (perkId -> HotmTreePlannerView.onHotmPlan(activePlan, selectedPerkState, includeUnlockState, levelInputState, (HotmPerkId) perkId))
                    );
                    Function0 onClearPerk = (Function0) ComposeStateUtils.remember(composer, () -> (Function0) (() -> HotmTreePlannerView.onUiStateAux(selectedPerkState)));
                    Function1 onToggleUnlock = (Function1) ComposeStateUtils.remember(
                        composer,
                        () -> (Function1) (flagObj -> HotmTreePlannerView.onUiStateAlt(includeUnlockState, ((Boolean) flagObj).booleanValue()))
                    );
                    Function1 onLevelText = (Function1) ComposeStateUtils.remember(
                        composer,
                        () -> (Function1) (rawText -> HotmTreePlannerView.onUiState(levelInputState, (String) rawText))
                    );
                    Function2 onAddAction = (Function2) ComposeStateUtils.remember(
                        composer,
                        activePlanChanged,
                        () -> (Function2) ((targetLevel, shouldUnlock) ->
                            HotmTreePlannerView.onUiStateAlt(selectedPerkState, activePlan, draftConfigState, levelInputState, summaryCategoryState, (Integer) targetLevel, ((Boolean) shouldUnlock).booleanValue()))
                    );
                    HotmTreePlannerViewComponents.renderSection(
                        activePlan,
                        selectedPerk,
                        includeUnlock,
                        levelInput,
                        zoomFactor,
                        (Function1) rememberedOnZoom,
                        onSelectPerk,
                        onClearPerk,
                        onToggleUnlock,
                        onLevelText,
                        onAddAction,
                        ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                        composer,
                        918749184 | HotmPlan.COMPOSE_STABILITY,
                        0,
                        0
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1396313619);
                    HotmSummaryCategory selectedCategory = HotmTreePlannerViewComponents.bridgeReadCategory(summaryCategoryState);
                    Object rememberedCategoryCb = composer.rememberedValue();
                    if (rememberedCategoryCb == Composer.Companion.getEmpty()) {
                        rememberedCategoryCb = (Function1) (cat -> HotmTreePlannerView.onUiStateExtra(summaryCategoryState, (HotmSummaryCategory) cat));
                        composer.updateRememberedValue(rememberedCategoryCb);
                    }
                    Function1 setPlanRef = (Function1) ComposeStateUtils.remember(composer, () -> new HotmTreePlannerView.SetPlanRef(draftConfigState));
                    HotmTreePlannerViewSections.renderSectionAlt(
                        activePlan,
                        selectedCategory,
                        validationErrors,
                        (Function1) rememberedCategoryCb,
                        setPlanRef,
                        ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                        composer,
                        27648 | HotmPlan.COMPOSE_STABILITY,
                        0
                    );
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
            composer.endNode();

            HotmTransferMode transferMode = HotmTreePlannerViewComponents.bridgeReadTransferMode(transferModeState);
            switch (transferMode) {
                case null -> {
                    composer.startReplaceGroup(2003716867);
                    composer.endReplaceGroup();
                }
                case EXPORT -> {
                    composer.startReplaceGroup(-905201105);
                    HotmPlannerConfig exportConfig = HotmTreePlannerViewComponents.bridgeReadDraftConfig(draftConfigState);
                    Object rememberedCloseExport = composer.rememberedValue();
                    if (rememberedCloseExport == Composer.Companion.getEmpty()) {
                        rememberedCloseExport = (Function0) (() -> HotmTreePlannerView.onUiStateExtra(transferModeState));
                        composer.updateRememberedValue(rememberedCloseExport);
                    }
                    HotmPlanSharingCodec.renderSection(exportConfig, (Function0) rememberedCloseExport, composer, 48 | HotmPlannerConfig.COMPOSE_STABILITY);
                    composer.endReplaceGroup();
                }
                case IMPORT -> {
                    composer.startReplaceGroup(-905198234);
                    List importedList = HotmTreePlannerViewComponents.bridgeReadImportedPlans(importedPlansState);
                    boolean importCbChanged = (dirty & 896) == 256;
                    Object rememberedImportRef = composer.rememberedValue();
                    if (importCbChanged || rememberedImportRef == Composer.Companion.getEmpty()) {
                        KFunction importRef = new HotmTreePlannerView.ImportPlansRef(
                            onImportMerge,
                            draftConfigState,
                            persistedConfigState,
                            selectedPerkState,
                            isRenamingState,
                            confirmDeleteState,
                            renameTextState,
                            activeTabState
                        );
                        composer.updateRememberedValue(importRef);
                        rememberedImportRef = importRef;
                    }
                    Object rememberedCloseImport = composer.rememberedValue();
                    if (rememberedCloseImport == Composer.Companion.getEmpty()) {
                        rememberedCloseImport = (Function0) (() -> HotmTreePlannerView.onUiStateSecondary(transferModeState));
                        composer.updateRememberedValue(rememberedCloseImport);
                    }
                    HotmPlanSharingCodec.renderSection(importedList, (Function1) rememberedImportRef, (Function0) rememberedCloseImport, composer, 384);
                    composer.endReplaceGroup();
                }
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentState(initialConfig, onSave, onImportMerge, onClose, idx, (Composer) recomposer, ((Number) changed).intValue()));
        }
    }

    private static boolean areAllPlansValid(HotmPlannerConfig config) {
        for (Object item : config.getPresetOverrides().values()) {
            HotmPlan overridePlan = (HotmPlan) item;
            if (!overridePlan.getItems().isEmpty()) {
                return false;
            }
        }
        for (Object item : config.getCustomPlans()) {
            HotmSavedPlan savedPlan = (HotmSavedPlan) item;
            if (!savedPlan.getPlan().getItems().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static String resolveSubheaderSubtitle(List validationErrors, HotmPlannerConfig config, int actionCount) {
        if (!validationErrors.isEmpty()) {
            return (String) CollectionsKt.first(validationErrors);
        }
        if (config.getPreset() == HotmPresetPlanType.CUSTOM) {
            return actionCount + " planned actions \u00b7 Custom plan";
        }
        if (config.isConfigReady()) {
            return actionCount + " planned actions \u00b7 Modified preset";
        }
        return actionCount + " planned actions \u00b7 Built-in preset";
    }

    private static int computeRootDirty(
        Composer composer,
        HotmPlannerConfig initialConfig,
        Function1 onSave,
        Function1 onImportMerge,
        Function0 onClose,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean configChanged = (idx & 8) == 0 ? composer.changed(initialConfig) : composer.changedInstance(initialConfig);
            dirty |= configChanged ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changedInstance(onSave) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changedInstance(onImportMerge) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changedInstance(onClose) ? 2048 : 1024;
        }
        return dirty;
    }
}
