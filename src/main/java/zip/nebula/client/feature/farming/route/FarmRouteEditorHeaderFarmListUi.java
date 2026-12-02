package zip.nebula.client.feature.farming.route;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class FarmRouteEditorHeaderFarmListUi {
    private FarmRouteEditorHeaderFarmListUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderHeaderSection(
        FarmSetup primaryFarmSetup, String label, boolean enabled, Function0 action, Composer primaryComposer, int changed
    ) {
        primaryComposer = primaryComposer.startRestartGroup(1929061688);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | FarmRouteEditorView.dirtyInstanceBit(primaryComposer, primaryFarmSetup, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(label) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(enabled) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changedInstance(action) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            Object entry = primaryComposer.consume(MacroHudComponents.getCOMPOSITION_LOCAL());
            long color = ComposeGraphics.colorUnbox((Color) entry);
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String tooltip = enabled ? "Back to the editor" : "Switch farm, create or delete one";
            FarmRouteEditorView.renderSectionSecondary(
                tooltip,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ComposableLambdaKt.rememberComposableLambda(
                    486606054,
                    true,
                    (Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(
                        enabled, action, primaryFarmSetup, label, color, (Composer) composer, ((Number) number).intValue()
                    ),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                384,
                0
            );
            FarmRouteEditorView.renderSectionSecondary("Undo the last change", null, FarmEditorToolbarView.INSTANCE.getFunction(), primaryComposer, 390, 2);
            FarmRouteEditorView.renderSectionSecondary("Close the editor", null, FarmEditorToolbarView.INSTANCE.getFunctionPrimary(), primaryComposer, 390, 2);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(
                    primaryFarmSetup, label, enabled, action, changed, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composeHeaderDropdownWrapper(
        boolean enabled, Function0 action, FarmSetup primaryFarmSetup, String label, long colorValue, Composer primaryComposer, int changed
    ) {
        if (primaryComposer.shouldExecute((changed & 3) != 2, changed & 1)) {
            FarmRouteEditorView.renderSectionAlt(
                enabled,
                action,
                ComposableLambdaKt.rememberComposableLambda(
                    1476579099,
                    true,
                    (Function3) (rowScope, composer, number) -> FarmRouteEditorView.composeContent(
                        primaryFarmSetup, enabled, label, colorValue, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                384
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composeHeaderRowContent(
        FarmSetup primaryFarmSetup, boolean enabled, String label, long colorValue, RowScope rowScope, Composer composer, int changed
    ) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            FarmRouteEditorView.renderSectionAlt(primaryFarmSetup.getFarmType(), ComposeUnits.dp(22.0F), composer, 48);
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            MacroHudComponents.renderSectionAlt("Farm Editor", null, composer, 6, 2);
            TextStyle bodyMediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, null, colorValue, null, TextUnitKt.getSp(14), null, null, null, 0L, null, null, TextUnitKt.getSp(16), ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null, bodyMediumStyle, composer, 24576, 25008, 108522
            );
            composer.endNode();
            String chevronIcon = enabled ? "chevron-up" : "chevron-down";
            Painter painter = ComposeImageResources.rememberIconPainter(chevronIcon, composer, 0);
            long color = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)), color, composer, 432 | Painter.$stable, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderFarmListSection(
        FarmSetup primaryFarmSetup, List list, String label, Function0 action, Composer primaryComposer, int changed
    ) {
        primaryComposer = primaryComposer.startRestartGroup(-59038013);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | FarmRouteEditorView.dirtyInstanceBit(primaryComposer, primaryFarmSetup, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= FarmRouteEditorView.dirtyInstanceBit(primaryComposer, list, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(label) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changedInstance(action) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            MutableState state = ComposeStateUtils.rememberMutableState(primaryComposer, null);
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), primaryComposer, 6);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Modifier.Companion);
            MacroHudComponents.renderSectionAlt("Farms", ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp(4.0F), 7), primaryComposer, 54, 0);
            primaryComposer.startReplaceGroup(565352800);
            for (Object item : list) {
                FarmSetup secondaryFarmSetup = (FarmSetup) item;
                boolean matched = Objects.equals(secondaryFarmSetup.getName(), primaryFarmSetup.getName());
                boolean hasChanged = primaryComposer.changedInstance(secondaryFarmSetup) | (index & 7168) == 2048;
                Function0 onSelectFarm = ComposeStateUtils.remember(
                    primaryComposer, hasChanged, () -> (Function0) () -> FarmRouteEditorView.onFarmSetup(secondaryFarmSetup, action)
                );
                FarmRouteEditorView.renderSectionAlt(
                    matched,
                    onSelectFarm,
                    ComposableLambdaKt.rememberComposableLambda(
                        1755343870,
                        true,
                        (Function3) (rowScope, composer, number) -> FarmRouteEditorView.composeContentAlt(
                            secondaryFarmSetup, matched, label, action, state, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                        ),
                        primaryComposer,
                        54
                    ),
                    primaryComposer,
                    384
                );
            }
            primaryComposer.endReplaceGroup();
            boolean newFarmChanged = (index & 7168) == 2048;
            Function0 primaryAction = ComposeStateUtils.remember(primaryComposer, newFarmChanged, () -> (Function0) () -> FarmRouteEditorView.onFunction(action));
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            NebulaUiPrimitives.renderSection(
                "New farm", primaryAction, ComposeLayout.paddingLTRB(modifier, 0.0F, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 13), "plus", ButtonStyleVariant.Ghost, false, primaryComposer, 28038, 32
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(
                    primaryFarmSetup, list, label, action, changed, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composeCopyFarmButton(FarmSetup primaryFarmSetup, Function0 action, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String copyTooltip = "Copy " + primaryFarmSetup.getName();
            boolean copyChanged = composer.changedInstance(primaryFarmSetup) | composer.changed(action);
            Function0 onCopy = ComposeStateUtils.remember(
                composer, copyChanged, () -> (Function0) () -> FarmRouteEditorView.onFarmSetupPrimary(primaryFarmSetup, action)
            );
            NebulaUiPrimitives.renderSectionAlt(
                "copy", copyTooltip, onCopy, null, false, false, false, ComposeUnits.dp(24.0F), ComposeUnits.dp(13.0F), composer, 113246214, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composeFarmRowContent(
        FarmSetup primaryFarmSetup, boolean enabled, String label, Function0 action, MutableState state, RowScope rowScope, Composer primaryComposer, int primaryChanged
    ) {
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (primaryComposer.changed(rowScope) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            FarmRouteEditorView.renderSectionAlt(primaryFarmSetup.getFarmType(), ComposeUnits.dp(16.0F), primaryComposer, 48);
            long colorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(-1036680027);
                colorValue = ComposeGraphics.colorUnbox((Color) primaryComposer.consume(MacroHudComponents.getCOMPOSITION_LOCAL()));
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-1036679220);
                colorValue = ThemeColors.INSTANCE.hudTextPrimary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                primaryFarmSetup.getName(),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                colorValue,
                null,
                TextUnitKt.getSp(12),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                ComposeGraphics.textOverflowEllipsis(),
                false,
                1,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                primaryComposer,
                24576,
                24960,
                110568
            );
            if (Objects.equals(primaryFarmSetup.getName(), label)) {
                primaryComposer.startReplaceGroup(-1036672208);
                NebulaUiPrimitives.renderSection("Spawn", ThemeColors.INSTANCE.hudTextSecondary(primaryComposer, 6), null, primaryComposer, 6, 4);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-2072019324);
                primaryComposer.endReplaceGroup();
            }
            if (!FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(primaryFarmSetup).isState()) {
                primaryComposer.startReplaceGroup(-1036668662);
                NebulaUiPrimitives.renderSection("Unfinished", ColorKt.Color(4293240139L), null, primaryComposer, 54, 4);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-2071915164);
                primaryComposer.endReplaceGroup();
            }
            FarmRouteEditorView.renderSectionSecondary(
                "Copy this farm's route somewhere else",
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    805772816,
                    true,
                    (Function2) (composer, number) -> FarmRouteEditorView.composeContent(
                        primaryFarmSetup, action, (Composer) composer, ((Number) number).intValue()
                    ),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                390,
                2
            );
            if (Objects.equals(FarmRouteEditorView.resolveLabelForUiState(state), primaryFarmSetup.getName())) {
                primaryComposer.startReplaceGroup(-1036655602);
                boolean matched = primaryComposer.changedInstance(primaryFarmSetup);
                Function0 onConfirmDelete = ComposeStateUtils.remember(
                    primaryComposer, matched, () -> (Function0) () -> FarmRouteEditorView.onFarmSetupAlt(primaryFarmSetup, state)
                );
                NebulaUiPrimitives.renderSection(
                    "Delete?", onConfirmDelete, ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(24.0F)), null, ButtonStyleVariant.Danger, false, primaryComposer, 24966, 40
                );
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-2071326908);
                String deleteTooltip = "Delete " + primaryFarmSetup.getName();
                boolean changed = primaryComposer.changedInstance(primaryFarmSetup);
                Function0 onRequestDelete = ComposeStateUtils.remember(
                    primaryComposer, changed, () -> (Function0) () -> FarmRouteEditorView.onFarmSetupPrimaryAlt(primaryFarmSetup, state)
                );
                NebulaUiPrimitives.renderSectionAlt(
                    "trash-2", deleteTooltip, onRequestDelete, null, false, true, false, ComposeUnits.dp(24.0F), ComposeUnits.dp(13.0F), primaryComposer, 113442822, 88
                );
                primaryComposer.endReplaceGroup();
            }
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderCopyModeSection(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1628849885);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            int count = FarmEditorFeature.INSTANCE.getUiStateActive().size();
            byte sizeDp = 48;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getStart(), primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Modifier.Companion);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Walk to where the copy should start. The ghost follows you, with node 1 under your feet.",
                null,
                ThemeColors.INSTANCE.hudTextSecondary(primaryComposer, 6),
                null,
                TextUnitKt.getSp(12),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(16),
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                primaryComposer,
                24582,
                48,
                129002
            );
            if (count > 0) {
                primaryComposer.startReplaceGroup(278105497);
                short mask = 432;
                MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 14 & mask >> 3 | 112 & mask >> 3
                );
                ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowMeasurePolicy, Modifier.Companion);
                Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", primaryComposer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)), ColorKt.Color(4293240139L), primaryComposer, 3504 | Painter.$stable, 0
                );
                String noun = count == 1 ? "node lands" : "nodes land";
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    count + " " + noun + " where you can't stand.",
                    null,
                    ColorKt.Color(4293240139L),
                    null,
                    TextUnitKt.getSp(11),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    primaryComposer,
                    24960,
                    0,
                    131050
                );
                primaryComposer.endNode();
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(278618671);
                primaryComposer.endReplaceGroup();
            }
            MeasurePolicy flipRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, flipRowPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            FarmRouteEditorView.renderSectionSecondary(
                "Mirror the copy left to right as you look at it. Yaw and A/D follow.",
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                FarmEditorToolbarView.INSTANCE.getFunctionSecondary(),
                primaryComposer,
                390,
                0
            );
            FarmRouteEditorView.renderSectionSecondary(
                "Mirror the copy front to back as you look at it. Yaw and A/D follow.",
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                FarmEditorToolbarView.INSTANCE.getFunctionFallback(),
                primaryComposer,
                390,
                0
            );
            primaryComposer.endNode();
            MeasurePolicy actionRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, actionRowPolicy, Modifier.Companion);
            Function0 placeCopyAction = ComposeStateUtils.remember(primaryComposer, () -> (Function0) () -> {
                FarmEditorFeature.INSTANCE.updateStateFallback();
                return Unit.INSTANCE;
            });
            NebulaUiPrimitives.renderSection(
                "Place copy here", placeCopyAction, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), "check", ButtonStyleVariant.Primary, false, primaryComposer, 27654, 32
            );
            Function0 cancelCopyAction = ComposeStateUtils.remember(primaryComposer, () -> (Function0) () -> {
                FarmEditorFeature.INSTANCE.updateStateNext();
                return Unit.INSTANCE;
            });
            NebulaUiPrimitives.renderSection("Cancel", cancelCopyAction, null, "x", ButtonStyleVariant.Ghost, false, primaryComposer, 27654, 36);
            primaryComposer.endNode();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(changed, (Composer) composer, ((Number) number).intValue())
            );
        }
    }
}
