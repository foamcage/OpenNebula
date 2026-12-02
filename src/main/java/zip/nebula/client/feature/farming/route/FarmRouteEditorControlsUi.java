package zip.nebula.client.feature.farming.route;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.rotation.core.Rotation;

final class FarmRouteEditorControlsUi {
    private FarmRouteEditorControlsUi() {
    }

    static void renderKeysSection(FarmEditorFeature.Node node, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1058139420);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | FarmRouteEditorView.dirtyInstanceBit(composer2, node, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            FarmingInput farmingInput = FarmEditorFeature.INSTANCE.getFarmingInput();
            byte sizeDp2 = 48;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Modifier.Companion);
            short mask = 432;
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, Modifier.Companion);
            String sectionLabel = node instanceof FarmEditorFeature.Node.NodePrimary ? "Keys of this node" : "Keys of the next lane";
            MacroHudComponents.renderSectionAlt(sectionLabel, null, composer2, 0, 2);
            composer2.endNode();
            MeasurePolicy keysRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getBottom(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, keysRowPolicy, Modifier.Companion);
            MeasurePolicy wasdColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterHorizontally(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, wasdColPolicy, Modifier.Companion);
            Function0 onW = rememberInputToggle(composer2, farmingInput, () -> FarmRouteEditorView.onFarmingInput(farmingInput));
            FarmRouteEditorView.renderSection("W", farmingInput.isForward(), 0.0F, onW, composer2, 6, 4);
            MeasurePolicy asdRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getTop(), composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, asdRowPolicy, Modifier.Companion);
            Function0 onA = rememberInputToggle(composer2, farmingInput, () -> FarmRouteEditorView.onFarmingInputPrimary(farmingInput));
            FarmRouteEditorView.renderSection("A", farmingInput.isLeft(), 0.0F, onA, composer2, 6, 4);
            Function0 onS = rememberInputToggle(composer2, farmingInput, () -> FarmRouteEditorView.onFarmingInputSecondary(farmingInput));
            FarmRouteEditorView.renderSection("S", farmingInput.isBackward(), 0.0F, onS, composer2, 6, 4);
            Function0 onD = rememberInputToggle(composer2, farmingInput, () -> FarmRouteEditorView.onFarmingInputFallback(farmingInput));
            FarmRouteEditorView.renderSection("D", farmingInput.isRight(), 0.0F, onD, composer2, 6, 4);
            composer2.endNode();
            composer2.endNode();
            MeasurePolicy modColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getStart(), composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, modColPolicy, Modifier.Companion);
            MeasurePolicy sprintSneakPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getTop(), composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, sprintSneakPolicy, Modifier.Companion);
            float halfTileWidth = ComposeUnits.dp(52.0F);
            Function0 onSprint = rememberInputToggle(composer2, farmingInput, () -> FarmRouteEditorView.onFarmingInputExtra(farmingInput));
            FarmRouteEditorView.renderSection("Sprint", farmingInput.isSprint(), halfTileWidth, onSprint, composer2, 390, 0);
            Function0 onSneak = rememberInputToggle(composer2, farmingInput, () -> FarmRouteEditorView.onFarmingInputAux(farmingInput));
            FarmRouteEditorView.renderSection("Sneak", farmingInput.isSneak(), halfTileWidth, onSneak, composer2, 390, 0);
            composer2.endNode();
            Function0 onJump = rememberInputToggle(composer2, farmingInput, () -> FarmRouteEditorView.onFarmingInputNext(farmingInput));
            FarmRouteEditorView.renderSection("Jump", farmingInput.isJump(), ComposeUnits.dp(108.0F), onJump, composer2, 390, 0);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(node, idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    private static Function0 rememberInputToggle(Composer composer, FarmingInput input, Function0 factoryAction) {
        boolean changed = composer.changedInstance(input);
        Object cached = composer.rememberedValue();
        if (!changed && cached != Composer.Companion.getEmpty()) {
            return (Function0) cached;
        }
        composer.updateRememberedValue(factoryAction);
        return factoryAction;
    }

    private static FarmingRotation resolveLockedRotation(FarmSetup setup) {
        if (!setup.isSameRotation()) {
            return null;
        }
        FarmingNode firstNode = (FarmingNode) CollectionsKt.firstOrNull(setup.getNodes());
        return firstNode != null ? firstNode.getRotation() : null;
    }

    private static Rotation resolveDisplayRotation(FarmingRotation lockedRotation, Rotation fallbackRotation) {
        if (lockedRotation != null && lockedRotation.getRotation() != null) {
            return lockedRotation.getRotation();
        }
        return fallbackRotation;
    }

    private static boolean hasRotationDiverged(FarmingRotation lockedRotation, Rotation currentRotation) {
        if (lockedRotation == null) {
            return false;
        }
        float yawDiff = Rotation.COMPANION.resolveFactorAlt(currentRotation.getYaw() - lockedRotation.getYaw());
        return yawDiff > 0.5F || yawDiff < -0.5F || Math.abs(currentRotation.getPitch() - lockedRotation.getPitch()) > 0.5F;
    }

    static void renderRotationSection(FarmSetup farmSetup2, Rotation rotation, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1769808177);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | FarmRouteEditorView.dirtyInstanceBit(composer2, farmSetup2, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= FarmRouteEditorView.dirtyInstanceBit(composer2, rotation, idx, 64, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            FarmingRotation lockedRotation = resolveLockedRotation(farmSetup2);
            Rotation displayRotation = resolveDisplayRotation(lockedRotation, rotation);
            boolean diverged = hasRotationDiverged(lockedRotation, rotation);
            byte sizeDp2 = 48;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Modifier.Companion);
            short mask = 432;
            MeasurePolicy headerPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            MacroHudComponents.renderSectionAlt("Rotation", null, composer2, 6, 2);
            if (lockedRotation != null) {
                composer2.startReplaceGroup(-1647965849);
                FarmRouteEditorView.renderSectionSecondary(
                    "Every lane uses node 1's rotation", null, FarmEditorToolbarView.INSTANCE.getFunctionExtra(), composer2, 390, 2
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(452846903);
                composer2.endReplaceGroup();
            }
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            if (diverged) {
                composer2.startReplaceGroup(-1647957177);
                FarmRouteEditorView.renderSectionSecondary(
                    "You're looking elsewhere. Save where you look as the farm's rotation",
                    null,
                    FarmEditorToolbarView.INSTANCE.getFunctionAux(),
                    composer2,
                    390,
                    2
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(453146487);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            MeasurePolicy checkboxRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, checkboxRowPolicy, Modifier.Companion);
            Object rememberedInteraction = composer2.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedInteraction;
            boolean setupChanged = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(farmSetup2);
            Object cachedToggle = composer2.rememberedValue();
            Function0 toggleSameRot;
            if (!setupChanged && cachedToggle != Composer.Companion.getEmpty()) {
                toggleSameRot = (Function0) cachedToggle;
            } else {
                toggleSameRot = () -> FarmRouteEditorView.onFarmSetup(farmSetup2);
                composer2.updateRememberedValue(toggleSameRot);
            }
            Modifier clickableCheckRow = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(Modifier.Companion, interactionSource, null, false, null, null, toggleSameRot, 28),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            MeasurePolicy innerCheckPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerCheckPolicy, clickableCheckRow);
            NebulaUiPrimitives.renderSection(farmSetup2.isSameRotation(), null, null, false, false, composer2, 48, 28);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Same rotation for every lane",
                null,
                ThemeColors.INSTANCE.hudTextPrimary(composer2, 6),
                null,
                TextUnitKt.getSp(12),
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
            composer2.endNode();
            String sameRotInfo = farmSetup2.isSameRotation()
                ? "Every lane turns to node 1's rotation. Uncheck it if lanes need different rotations."
                : "Each node keeps the rotation it was placed with.";
            FarmRouteEditorView.renderSectionSecondary(sameRotInfo, null, FarmEditorToolbarView.INSTANCE.getFunctionNext(), composer2, 384, 2);
            composer2.endNode();
            MeasurePolicy dialsRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, dialsRowPolicy, Modifier.Companion);
            float yawVal = Rotation.COMPANION.resolveFactorAlt(displayRotation.getYaw());
            Object cachedYawCb = composer2.rememberedValue();
            if (cachedYawCb == Composer.Companion.getEmpty()) {
                cachedYawCb = (Function1) arg -> {
                    FarmEditorFeature.INSTANCE.applyEnabledPrimary(((Boolean) arg).booleanValue());
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cachedYawCb);
            }
            FarmRouteEditorView.renderSection(
                "Yaw", yawVal, (Function1) cachedYawCb, lockedRotation == null, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0
            );
            float pitchVal = displayRotation.getPitch();
            Object cachedPitchCb = composer2.rememberedValue();
            if (cachedPitchCb == Composer.Companion.getEmpty()) {
                cachedPitchCb = (Function1) arg -> {
                    FarmEditorFeature.INSTANCE.applyEnabled(((Boolean) arg).booleanValue());
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cachedPitchCb);
            }
            FarmRouteEditorView.renderSection(
                "Pitch", pitchVal, (Function1) cachedPitchCb, lockedRotation == null, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0
            );
            composer2.endNode();
            SkyblockCropType farmType = farmSetup2.getFarmType();
            if (lockedRotation == null && farmType != null) {
                composer2.startReplaceGroup(1061225031);
                FarmRouteEditorView.renderSectionSecondary(
                    "Look at the pitch most " + farmType.getLabel() + " farms use, keeping your yaw",
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposableLambdaKt.rememberComposableLambda(
                        -1528736848,
                        true,
                        (Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(farmType, (Composer) composer, ((Number) number).intValue()),
                        composer2,
                        54
                    ),
                    composer2,
                    432,
                    0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1461301125);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(
                    farmSetup2, rotation, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderKeyToggleTile(String str, boolean flag, float floatVal, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(556669011);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                floatVal = ComposeUnits.dp(28.0F);
            }
            Object obj = composer2.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                obj = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(obj);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) obj;
            State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long accent = ComposeGraphics.colorUnbox((Color) composer2.consume(MacroHudComponents.getCOMPOSITION_LOCAL()));
            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            long bgColor;
            if (flag) {
                composer2.startReplaceGroup(-1911979904);
                composer2.endReplaceGroup();
                float hoverAlpha = FarmRouteEditorView.matchesSnakeMessagePrimary(state) ? 0.32F : 0.24F;
                bgColor = ComposeGraphics.colorWithAlpha(accent, hoverAlpha);
            } else if (FarmRouteEditorView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(-1911977019);
                bgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1911975130);
                bgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(bgColor, null, null, null, composer2, 0, 14);
            Modifier tileMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.sizeWH(Modifier.Companion, floatVal, ComposeUnits.dp(28.0F)), shape),
                FarmRouteEditorView.computeTimestampPrimary(animatedBg),
                null,
                2
            );
            long borderColor;
            if (flag) {
                composer2.startReplaceGroup(-1911967111);
                composer2.endReplaceGroup();
                borderColor = accent;
            } else {
                composer2.startReplaceGroup(-1911966342);
                borderColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            Modifier clickableMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(ComposeGraphics.border(tileMod, ComposeUnits.dp(1.0F), borderColor, shape), interactionSource, null, false, null, null, action, 28),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, clickableMod);
            TextStyle bodyMediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long fontSize = str.length() == 1 ? TextUnitKt.getSp(13) : TextUnitKt.getSp(11);
            long textColor;
            if (flag) {
                composer2.startReplaceGroup(-928977377);
                composer2.endReplaceGroup();
                textColor = accent;
            } else {
                composer2.startReplaceGroup(-928976599);
                textColor = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, textColor, null, fontSize, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, bodyMediumStyle, composer2, 14 & index, 24576, 114666
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float capturedWidth = floatVal;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(
                    str, flag, capturedWidth, action, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
