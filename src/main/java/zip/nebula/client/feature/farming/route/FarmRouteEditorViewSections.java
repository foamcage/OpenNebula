package zip.nebula.client.feature.farming.route;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.reflect.KFunction;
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
import zip.nebula.client.util.rotation.core.Rotation;

/** Extracted helper routines for {@link FarmRouteEditorView}. */
final class FarmRouteEditorViewSections {
    private FarmRouteEditorViewSections() {
    }

    static void renderSectionExtra(FarmEditorFeature.Node node, Composer composer2, int idx) {
        FarmRouteEditorControlsUi.renderKeysSection(node, composer2, idx);
    }

    static void renderSection(FarmSetup farmSetup2, Rotation rotation, Composer composer2, int idx) {
        FarmRouteEditorControlsUi.renderRotationSection(farmSetup2, rotation, composer2, idx);
    }

    static void renderSection(String str, boolean flag, float floatVal, Function0 action, Composer composer2, int idx, int defaultFlags) {
        FarmRouteEditorControlsUi.renderKeyToggleTile(str, flag, floatVal, action, composer2, idx, defaultFlags);
    }

    private static Pair resolveNodeActionLabelAndIcon(FarmEditorFeature.Node node) {
        if (Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
            return TuplesKt.to("Go to the Garden", "earth");
        }
        if (Objects.equals(node, FarmEditorFeature.Node.StartEntry.INSTANCE)) {
            return TuplesKt.to("Set start here", "crosshair");
        }
        if (Objects.equals(node, FarmEditorFeature.Node.AppendEntry.INSTANCE)) {
            return TuplesKt.to("Add lane change", "plus");
        }
        if (node instanceof FarmEditorFeature.Node.Lane) {
            return TuplesKt.to("Insert corner here", "plus");
        }
        if (node instanceof FarmEditorFeature.Node.NodePrimary nodePrimary) {
            return TuplesKt.to("Update node " + (nodePrimary.getIndex() + 1), "refresh-cw");
        }
        if (Objects.equals(node, FarmEditorFeature.Node.CloseLoopEntry.INSTANCE)) {
            return TuplesKt.to("Close loop here", "check");
        }
        throw new NoWhenBranchMatchedException();
    }

    private static String resolveWarpButtonLabel(boolean onWarpPoint, FarmSetup setup) {
        if (onWarpPoint) {
            return "Remove warp point";
        }
        return setup.getRewarp() != null ? "Move warp point here" : "Set warp point here";
    }

    static void renderSection(FarmSetup farmSetup2, FarmEditorFeature.Node node, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1022567239);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | FarmRouteEditorView.dirtyInstanceBit(composer2, farmSetup2, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= FarmRouteEditorView.dirtyInstanceBit(composer2, node, idx, 64, 32, 16);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            boolean isInputReadySecondary = FarmEditorFeature.INSTANCE.getFarmingInput().isInputReadySecondary();
            Pair pair = resolveNodeActionLabelAndIcon(node);
            String actionLabel = (String) pair.component1();
            String actionIcon = (String) pair.component2();
            boolean matched = !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)
                && (Objects.equals(node, FarmEditorFeature.Node.CloseLoopEntry.INSTANCE) || isInputReadySecondary);
            byte sizeDp2 = 48;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Modifier.Companion);
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Object obj = composer2.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                obj = (Function0) () -> {
                    FarmEditorFeature.INSTANCE.updateStateSecondary();
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(obj);
            }
            NebulaUiPrimitives.renderSection(
                actionLabel, (Function0) obj, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), actionIcon, ButtonStyleVariant.Primary, matched, composer2, 24576, 0
            );
            if (!(node instanceof FarmEditorFeature.Node.NodePrimary nodePrimary)) {
                composer2.startReplaceGroup(-1712974399);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-332355437);
                String removeTooltip = "Remove node " + (nodePrimary.getIndex() + 1);
                boolean nodeChanged = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(node);
                Object cachedRemove = composer2.rememberedValue();
                Function0 removeAction;
                if (!nodeChanged && cachedRemove != Composer.Companion.getEmpty()) {
                    removeAction = (Function0) cachedRemove;
                } else {
                    removeAction = () -> FarmRouteEditorView.onFunctionTask(node);
                    composer2.updateRememberedValue(removeAction);
                }
                NebulaUiPrimitives.renderSectionAlt("trash-2", removeTooltip, removeAction, null, false, true, false, 0.0F, 0.0F, composer2, 196614, 472);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            if (!farmSetup2.getNodes().isEmpty()
                && farmSetup2.getRewarp() == null
                && !farmSetup2.isSetupReady()
                && !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
                composer2.startReplaceGroup(-941328859);
                Object cachedAuto = composer2.rememberedValue();
                if (cachedAuto == Composer.Companion.getEmpty()) {
                    cachedAuto = (Function0) () -> {
                        FarmEditorFeature.INSTANCE.updateStateAux();
                        return Unit.INSTANCE;
                    };
                    composer2.updateRememberedValue(cachedAuto);
                }
                NebulaUiPrimitives.renderSection(
                    "Auto-detect the rest", (Function0) cachedAuto, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "modules/route", null, false, composer2, 3462, 48
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(883676389);
                composer2.endReplaceGroup();
            }
            if (farmSetup2.getNodes().size() >= 2 && !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
                composer2.startReplaceGroup(883748960);
                String warpLabel = resolveWarpButtonLabel(flag, farmSetup2);
                Object cachedWarp = composer2.rememberedValue();
                if (cachedWarp == Composer.Companion.getEmpty()) {
                    cachedWarp = (Function0) () -> {
                        FarmEditorFeature.INSTANCE.updateState();
                        return Unit.INSTANCE;
                    };
                    composer2.updateRememberedValue(cachedWarp);
                }
                ButtonStyleVariant warpStyle = flag ? ButtonStyleVariant.Danger : ButtonStyleVariant.Secondary;
                NebulaUiPrimitives.renderSection(
                    warpLabel, (Function0) cachedWarp, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "milestone", warpStyle, false, composer2, 3456, 32
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(884153541);
                composer2.endReplaceGroup();
            }
            if (!matched && !Objects.equals(node, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
                composer2.startReplaceGroup(884215820);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Pick at least one key first.",
                    null,
                    ThemeColors.INSTANCE.hudTextMuted(composer2, 6),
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
                    composer2,
                    24582,
                    0,
                    131050
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(884332101);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContent(
                    farmSetup2, node, flag, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static String resolveHeaderTitle(FarmEditorFeature.FarmCopy farmCopy, FarmSetup setup) {
        if (farmCopy != null) {
            return "Copying '" + farmCopy.getSource().getName() + "'";
        }
        return setup.getName();
    }

    static Unit composeContent(
        boolean flag,
        FarmSetup farmSetup2,
        boolean flag2,
        FarmEditorFeature.Guide guide,
        FarmEditorFeature.Node node,
        BoxScope boxScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(12.0F));
            byte sizeDp3 = 54;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getStart(), composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Object obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                obj = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(obj);
            }
            final MutableState dropdownState = (MutableState) obj;
            FarmEditorFeature.FarmCopy farmCopy = flag ? null : FarmEditorFeature.INSTANCE.getUiStateNext();
            String headerTitle = resolveHeaderTitle(farmCopy, farmSetup2);
            boolean isExpanded = FarmRouteEditorView.matchesUiState(dropdownState);
            Object cachedToggle = composer.rememberedValue();
            if (cachedToggle == Composer.Companion.getEmpty()) {
                cachedToggle = (Function0) () -> FarmRouteEditorView.onUiState(dropdownState);
                composer.updateRememberedValue(cachedToggle);
            }
            FarmRouteEditorView.renderSection(farmSetup2, headerTitle, isExpanded, (Function0) cachedToggle, composer, 3072 | FarmSetup.COMPOSE_STABILITY);
            if (farmCopy != null) {
                composer.startReplaceGroup(211072152);
                FarmRouteEditorView.renderSectionPrimary(composer, 0);
                composer.endReplaceGroup();
            } else if (FarmRouteEditorView.matchesUiState(dropdownState) && flag2) {
                composer.startReplaceGroup(211074333);
                List items = FarmingRouteStore.INSTANCE.getItems();
                FarmSetup spawnSetup = FarmingRouteStore.INSTANCE.getFarmSetup();
                String spawnName = spawnSetup != null ? spawnSetup.getName() : null;
                Object cachedClose = composer.rememberedValue();
                if (cachedClose == Composer.Companion.getEmpty()) {
                    cachedClose = (Function0) () -> FarmRouteEditorView.onUiStatePrimary(dropdownState);
                    composer.updateRememberedValue(cachedClose);
                }
                FarmRouteEditorView.renderSectionAlt(farmSetup2, items, spawnName, (Function0) cachedClose, composer, 3072 | FarmSetup.COMPOSE_STABILITY);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2046470958);
                FarmRouteEditorView.renderSection(guide.getSteps(), composer, 0);
                long guideColor;
                if (guide.isReady()) {
                    composer.startReplaceGroup(211088697);
                    guideColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(211089723);
                    guideColor = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
                    composer.endReplaceGroup();
                }
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    guide.getText(),
                    null,
                    guideColor,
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
                    composer,
                    24576,
                    48,
                    129002
                );
                FarmRouteEditorView.renderSectionAlt(farmSetup2, composer, FarmSetup.COMPOSE_STABILITY);
                Rotation targetRotation = flag ? new Rotation(90.0F, -58.5F) : Rotation.COMPANION.getRotationSecondary();
                FarmRouteEditorView.renderSection(farmSetup2, targetRotation, composer, FarmSetup.COMPOSE_STABILITY | Rotation.COMPOSE_STABILITY << 3);
                FarmRouteEditorView.renderSectionExtra(node, composer, 0);
                FarmRouteEditorView.renderSectionPrimary(node, composer, 0);
                FarmRouteEditorView.renderSection(farmSetup2, node, !flag && FarmEditorFeature.INSTANCE.isReadyNext(), composer, FarmSetup.COMPOSE_STABILITY);
                if (guide.isReady() && !flag) {
                    composer.startReplaceGroup(211102890);
                    Object cachedStart = composer.rememberedValue();
                    if (cachedStart == Composer.Companion.getEmpty()) {
                        KFunction startMacroRef = new FarmRouteEditorView.StartMacroRef(FarmEditorFeature.INSTANCE);
                        composer.updateRememberedValue(startMacroRef);
                        cachedStart = startMacroRef;
                    }
                    NebulaUiPrimitives.renderSection(
                        "Start macro", (Function0) cachedStart, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "power", ButtonStyleVariant.Primary, false, composer, 28038, 32
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2045622953);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
            if (!flag2) {
                composer.startReplaceGroup(211108533);
                FarmRouteEditorView.renderSectionSecondary(composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2045560457);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static int findFirstIncompleteStepIndex(List steps) {
        int index = 0;
        for (Object item : steps) {
            FarmEditorFeature.Step step = (FarmEditorFeature.Step) item;
            if (!step.isDone()) {
                return index;
            }
            index++;
        }
        return -1;
    }

    static void renderSection(List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-515649152);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | FarmRouteEditorView.dirtyInstanceBit(composer2, list, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            long accent = ComposeGraphics.colorUnbox((Color) composer2.consume(MacroHudComponents.getCOMPOSITION_LOCAL()));
            int activeStepIndex = findFirstIncompleteStepIndex(list);
            short mask = 384;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(1273713348);
            int stepCounter = 0;
            for (Object item2 : list) {
                int stepIdx = stepCounter++;
                if (stepIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                FarmEditorFeature.Step step = (FarmEditorFeature.Step) item2;
                if (stepIdx > 0) {
                    composer2.startReplaceGroup(1828935466);
                    Modifier lineMod = ComposeLayout.height(
                        ComposeLayout.paddingHVDefault(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), ComposeUnits.dp(4.0F), 0.0F, 2),
                        ComposeUnits.dp(1.0F)
                    );
                    long lineColor;
                    if (step.isDone()) {
                        composer2.startReplaceGroup(1828938229);
                        composer2.endReplaceGroup();
                        lineColor = accent;
                    } else {
                        composer2.startReplaceGroup(1828938998);
                        lineColor = ThemeColors.INSTANCE.divider(composer2, 6);
                        composer2.endReplaceGroup();
                    }
                    BoxKt.Box(ComposeGraphics.backgroundDefault(lineMod, lineColor, null, 2), composer2, 0);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(862542803);
                    composer2.endReplaceGroup();
                }
                short mask2 = 432;
                MeasurePolicy itemRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, itemRowPolicy, Modifier.Companion);
                long circleFill = step.isDone() ? accent : ComposeGraphics.colorTransparent();
                Modifier circleBase = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)), RoundedCornerShapeKt.getCircleShape()),
                    circleFill,
                    null,
                    2
                );
                long circleBorder;
                if (!step.isDone() && stepIdx != activeStepIndex) {
                    composer2.startReplaceGroup(-1738977729);
                    circleBorder = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1738978503);
                    composer2.endReplaceGroup();
                    circleBorder = accent;
                }
                Modifier circleMod = ComposeGraphics.border(circleBase, ComposeUnits.dp(1.5F), circleBorder, RoundedCornerShapeKt.getCircleShape());
                ComposeLayoutHelpers.beginLayoutNode(composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), circleMod);
                if (step.isDone()) {
                    composer2.startReplaceGroup(-1580458111);
                    Painter painter = ComposeImageResources.rememberIconPainter("check", composer2, 6);
                    ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F)), ThemeColors.INSTANCE.onPrimary(composer2, 6), composer2, 432 | Painter.$stable, 0
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1580358167);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                TextStyle bodyMediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long textColor;
                if (!step.isDone() && stepIdx != activeStepIndex) {
                    composer2.startReplaceGroup(-1738962913);
                    textColor = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1738963935);
                    textColor = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                    composer2.endReplaceGroup();
                }
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    step.getName(), null, textColor, null, TextUnitKt.getSp(10), null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, bodyMediumStyle, composer2, 24576, 24576, 114666
                );
                composer2.endNode();
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(list, idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }
}
