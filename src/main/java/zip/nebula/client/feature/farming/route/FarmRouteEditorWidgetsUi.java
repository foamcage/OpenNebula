package zip.nebula.client.feature.farming.route;

import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.AlphaKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.LineHeightStyle;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.Locale;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class FarmRouteEditorWidgetsUi {
    private FarmRouteEditorWidgetsUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderCropSelectorSection(FarmSetup primaryFarmSetup, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-182716835);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | FarmRouteEditorView.dirtyInstanceBit(primaryComposer, primaryFarmSetup, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            MutableState state = ComposeStateUtils.rememberMutableState(primaryComposer, null);
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), primaryComposer, 6);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Modifier.Companion);
            Modifier headerHeight = ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(18.0F));
            MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowMeasurePolicy, headerHeight);
            MacroHudComponents.renderSectionAlt("Crop", null, primaryComposer, 6, 2);
            SkyblockCropType activeCrop = FarmRouteEditorView.computeSkyblockCropType(state);
            if (activeCrop == null) {
                activeCrop = primaryFarmSetup.getFarmType();
            }
            String text = activeCrop != null && activeCrop.getLabel() != null ? activeCrop.getLabel() : "Not set";
            long colorValue;
            if (FarmRouteEditorView.computeSkyblockCropType(state) == null && primaryFarmSetup.getFarmType() == null) {
                primaryComposer.startReplaceGroup(-1414534508);
                primaryComposer.endReplaceGroup();
                colorValue = ColorKt.Color(4293240139L);
            } else {
                primaryComposer.startReplaceGroup(-1414535151);
                colorValue = ThemeColors.INSTANCE.hudTextPrimary(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                text, null, colorValue, null, TextUnitKt.getSp(11), null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), primaryComposer, 24576, 0, 131050
            );
            if (FarmEditorFeature.INSTANCE.isUiStateExtra() && FarmRouteEditorView.computeSkyblockCropType(state) == null && primaryFarmSetup.getFarmType() != null) {
                primaryComposer.startReplaceGroup(-1414530669);
                CompositionLocal compositionLocal = MacroHudComponents.getCOMPOSITION_LOCAL();
                Object entry = primaryComposer.consume(compositionLocal);
                NebulaUiPrimitives.renderSection("From tool", ComposeGraphics.colorUnbox((Color) entry), null, primaryComposer, 6, 4);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-900731649);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
            FlowLayoutKt.FlowRow(
                null,
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                null,
                0,
                0,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    1593258402,
                    true,
                    (Function3) (flowRowScope, composer, number) -> FarmRouteEditorView.composeContent(
                        primaryFarmSetup, state, (FlowRowScope) flowRowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                1573296,
                57
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(primaryFarmSetup, changed, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composeCropFlowGrid(
        FarmSetup primaryFarmSetup, MutableState state, FlowRowScope flowRowScope, Composer composer, int primaryChanged
    ) {
        if (composer.shouldExecute((primaryChanged & 17) != 16, primaryChanged & 1)) {
            for (Object item : SkyblockCropType.getEntries()) {
                SkyblockCropType skyblockCropType = (SkyblockCropType) item;
                boolean enabled = skyblockCropType == primaryFarmSetup.getFarmType();
                boolean changed = composer.changed(skyblockCropType.ordinal());
                Function1 onHoverCrop = ComposeStateUtils.remember(
                    composer,
                    changed,
                    () -> (Function1) entry -> FarmRouteEditorView.onSkyblockCropType(skyblockCropType, state, ((Boolean) entry).booleanValue())
                );
                Function0 onSelectCrop = ComposeStateUtils.remember(
                    composer,
                    composer.changed(skyblockCropType.ordinal()),
                    () -> (Function0) () -> FarmRouteEditorView.onSkyblockCropType(skyblockCropType)
                );
                FarmRouteEditorView.renderSectionExtra(skyblockCropType, enabled, onHoverCrop, onSelectCrop, composer, 0);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderCropTileSection(
        SkyblockCropType skyblockCropType, boolean enabled, Function1 callback, Function0 action, Composer primaryComposer, int changed
    ) {
        primaryComposer = primaryComposer.startRestartGroup(1357810724);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(skyblockCropType.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(enabled) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(callback) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changedInstance(action) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            MutableInteractionSource interactionSource = ComposeStateUtils.remember(primaryComposer, InteractionSourceKt::MutableInteractionSource);
            State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            boolean matched = (index & 896) == 256 | primaryComposer.changed(state);
            Function2 hoverEffect = ComposeStateUtils.remember(primaryComposer, matched, () -> new FarmRouteEditorView.FunctionTask(callback, state, null));
            EffectsKt.LaunchedEffect(FarmRouteEditorView.matchesSnakeMessage(state), hoverEffect, primaryComposer, 0);
            long primaryColor = ComposeGraphics.colorUnbox((Color) primaryComposer.consume(MacroHudComponents.getCOMPOSITION_LOCAL()));
            RoundedCornerShape tileShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            long colorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(-813937545);
                primaryComposer.endReplaceGroup();
                colorValue = ComposeGraphics.colorWithAlpha(primaryColor, 0.22F);
            } else if (FarmRouteEditorView.matchesSnakeMessage(state)) {
                primaryComposer.startReplaceGroup(-813935466);
                colorValue = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.1F);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-813933577);
                colorValue = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.04F);
                primaryComposer.endReplaceGroup();
            }
            State animatedColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(colorValue, null, null, null, primaryComposer, 0, 14);
            Modifier tileBase = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(26.0F)), tileShape),
                FarmRouteEditorView.computeTimestamp(animatedColorState),
                null,
                2
            );
            long borderColor = enabled ? primaryColor : ComposeGraphics.colorTransparent();
            Modifier tileModifier = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(ComposeGraphics.border(tileBase, ComposeUnits.dp(1.0F), borderColor, tileShape), interactionSource, null, false, null, null, action, 28),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, tileModifier);
            FarmRouteEditorView.renderSectionAlt(skyblockCropType, ComposeUnits.dp(18.0F), primaryComposer, 48 | 14 & index);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentEntry(
                    skyblockCropType, enabled, callback, action, changed, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderRotationDialSection(
        String label, float dimension, Function1 callback, boolean enabled, Modifier modifier, Composer primaryComposer, int changed, int defaultFlags
    ) {
        primaryComposer = primaryComposer.startRestartGroup(-1640966938);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(dimension) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(callback) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(enabled) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((changed & 24576) == 0) {
            index |= primaryComposer.changed(modifier) ? 16384 : 8192;
        }
        if (primaryComposer.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            LineHeightStyle lineHeightStyle = KotlinReflectBridge.newSynthetic(
                LineHeightStyle.class,
                "(FILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ComposeTextUnitReflectBridge.LineHeightStyle$Alignment$Companion_getCenter_PIaL0Z0(LineHeightStyle.Alignment.Companion),
                ComposeTextUnitReflectBridge.LineHeightStyle$Trim$Companion_getBoth_EVpEnUU(LineHeightStyle.Trim.Companion),
                null
            );
            String lockedTooltip = "Locked to node 1's rotation";
            Modifier boxModifier = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp(36.0F)), roundedCornerShape),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.04F),
                null,
                2
            );
            boxModifier = ComposeGraphics.border(boxModifier, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.divider(primaryComposer, 6), roundedCornerShape);
            Modifier paddedRow = ComposeLayout.paddingHVDefault(boxModifier, ComposeUnits.dp(2.0F), 0.0F, 2);
            short mask = 384;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), primaryComposer, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, paddedRow);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String prevTooltip = enabled ? "Turn to the previous " + label.toLowerCase(Locale.ROOT) + " preset" : lockedTooltip;
            FarmRouteEditorView.renderSectionSecondary(
                prevTooltip,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -388498312,
                    true,
                    (Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(label, callback, enabled, (Composer) composer, ((Number) number).intValue()),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                384,
                2
            );
            Modifier centerColMod = AlphaKt.alpha(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), enabled ? 1.0F : 0.45F);
            short primaryMask = 432;
            MeasurePolicy columnMeasurePolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)), Alignment.Companion.getCenterHorizontally(), primaryComposer, 14 & primaryMask >> 3 | 112 & primaryMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, columnMeasurePolicy, centerColMod);
            TextStyle headerStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, lineHeightStyle, 0, 0, null, 15728639, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label.toUpperCase(Locale.ROOT), null, ThemeColors.INSTANCE.hudTextMuted(primaryComposer, 6), null, TextUnitKt.getSp(9), null, FontWeight.Companion.getBold(), null, TextUnitKt.getSp(0.5), null, null, TextUnitKt.getSp(9), 0, false, 1, 0, null, headerStyle, primaryComposer, 102260736, 24624, 112298
            );
            String formattedValue = String.format("%.1f", (float) MathKt.roundToInt(dimension * 10.0F) / 10.0F);
            TextStyle monoStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getMONO_STYLE(), 0L, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, lineHeightStyle, 0, 0, null, 15728639, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                formattedValue, null, ThemeColors.INSTANCE.hudTextPrimary(primaryComposer, 6), null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, TextUnitKt.getSp(12), 0, false, 1, 0, null, monoStyle, primaryComposer, 24576, 24624, 112618
            );
            primaryComposer.endNode();
            String nextTooltip = enabled ? "Turn to the next " + label.toLowerCase(Locale.ROOT) + " preset" : lockedTooltip;
            FarmRouteEditorView.renderSectionSecondary(
                nextTooltip,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -372526161,
                    true,
                    (Function2) (composer, number) -> FarmRouteEditorView.composeContentPrimary(label, callback, enabled, (Composer) composer, ((Number) number).intValue()),
                    primaryComposer,
                    54
                ),
                primaryComposer,
                384,
                2
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier secondaryModifier = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContent(
                    label, dimension, callback, enabled, secondaryModifier, changed, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static String resolveNodeHintLabel(FarmEditorFeature.Node node) {
        if (node instanceof FarmEditorFeature.Node.NodePrimary nodePrimary) {
            return "You're on node " + (nodePrimary.getIndex() + 1) + ". You can change its keys and press Update, or delete it.";
        }
        if (node instanceof FarmEditorFeature.Node.Lane lane) {
            return "You're between nodes " + (lane.getAfter() + 1) + " and " + (lane.getAfter() + 2) + ". Add a corner here if a turn is missing.";
        }
        if (Objects.equals(node, FarmEditorFeature.Node.CloseLoopEntry.INSTANCE)) {
            return "You're on the start. Close the loop if the farm ends here without warping.";
        }
        return null;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderNodeHintSection(FarmEditorFeature.Node node, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1209445193);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | FarmRouteEditorView.dirtyInstanceBit(primaryComposer, node, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            String label = resolveNodeHintLabel(node);
            if (label == null) {
                ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(
                        (Function2) (composer, number) -> FarmRouteEditorView.composeContentPrimary(node, changed, (Composer) composer, ((Number) number).intValue())
                    );
                }
                return;
            }
            Modifier cardBase = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.05F),
                null,
                2
            );
            Modifier cardPadded = ComposeLayout.paddingHV(cardBase, ComposeUnits.dp(10.0F), ComposeUnits.dp(8.0F));
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, cardPadded);
            Painter painter = ComposeImageResources.rememberIconPainter("crosshair", primaryComposer, 6);
            long accentColor = ComposeGraphics.colorUnbox((Color) primaryComposer.consume(MacroHudComponents.getCOMPOSITION_LOCAL()));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)), accentColor, primaryComposer, 432 | Painter.$stable, 0);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, null, ThemeColors.INSTANCE.hudTextSecondary(primaryComposer, 6), null, TextUnitKt.getSp(11), null, null, null, 0L, null, null, TextUnitKt.getSp(14), 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(), primaryComposer, 24576, 48, 129002
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope recomposeScope = primaryComposer.endRestartGroup();
        if (recomposeScope != null) {
            recomposeScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondaryAlt(node, changed, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderChatHintSection(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-2126198328);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Modifier.Companion);
            Painter painter = ComposeImageResources.rememberIconPainter("keyboard", primaryComposer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)), ThemeColors.INSTANCE.hudTextMuted(primaryComposer, 6), primaryComposer, 432 | Painter.$stable, 0
            );
            String label = "Press " + FarmEditorFeature.INSTANCE.getLabel() + " to open the chat and use this panel.";
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, null, ThemeColors.INSTANCE.hudTextMuted(primaryComposer, 6), null, TextUnitKt.getSp(11), null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(), primaryComposer, 24576, 0, 131050
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentFallback(changed, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static void renderClickableRow(boolean enabled, Function0 action, Function3 content, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-89523541);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(enabled) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changedInstance(action) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(content) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            MutableInteractionSource interactionSource = ComposeStateUtils.remember(primaryComposer, InteractionSourceKt::MutableInteractionSource);
            State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            Modifier rowBase = ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.roundedCornerShape(ComposeUnits.dp(7.0F)));
            long colorValue;
            if (enabled) {
                primaryComposer.startReplaceGroup(-132759106);
                colorValue = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox((Color) primaryComposer.consume(MacroHudComponents.getCOMPOSITION_LOCAL())), 0.14F);
                primaryComposer.endReplaceGroup();
            } else if (FarmRouteEditorView.matchesSnakeMessageSecondary(state)) {
                primaryComposer.startReplaceGroup(-132756770);
                colorValue = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.08F);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-132755050);
                primaryComposer.endReplaceGroup();
                colorValue = ComposeGraphics.colorTransparent();
            }
            Modifier rowClickable = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(rowBase, colorValue, null, 2), interactionSource, null, false, null, null, action, 28),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            Modifier modifier = ComposeLayout.paddingHV(rowClickable, ComposeUnits.dp(8.0F), ComposeUnits.dp(4.0F));
            int count = 432 | 7168 & index << 3;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 14 & count >> 3 | 112 & count >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, modifier);
            content.invoke(RowScopeInstance.INSTANCE, primaryComposer, 6 | 112 & count >> 6);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentAlt(enabled, action, content, changed, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderCropIcon(SkyblockCropType skyblockCropType, float dimension, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(2013928422);
        int index = changed;
        if ((changed & 6) == 0) {
            int ordinal = skyblockCropType == null ? -1 : skyblockCropType.ordinal();
            index = changed | (primaryComposer.changed(ordinal) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= primaryComposer.changed(dimension) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            String iconPath = skyblockCropType != null && skyblockCropType.getLabelPrimary() != null
                ? skyblockCropType.getLabelPrimary()
                : "golden_hoe.png";
            Painter painter = ComposeImageResources.rememberImagePainter(
                iconPath, ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion), primaryComposer, 0, 0
            );
            String text = skyblockCropType != null ? skyblockCropType.getLabel() : null;
            Modifier modifier = ComposeLayout.size(Modifier.Companion, dimension);
            ImageKt.Image(painter, text, ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F))), null, null, 0.0F, null, primaryComposer, Painter.$stable, 120);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentSecondary(skyblockCropType, dimension, changed, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static void renderTooltipWrapper(String label, Modifier modifier, Function2 block, Composer primaryComposer, int changed, int defaultFlags) {
        primaryComposer = primaryComposer.startRestartGroup(839997805);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(label) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((changed & 48) == 0) {
            index |= primaryComposer.changed(modifier) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changedInstance(block) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            MutableInteractionSource interactionSource = ComposeStateUtils.remember(primaryComposer, InteractionSourceKt::MutableInteractionSource);
            State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
            Modifier primaryModifier = ComposeInteraction.hoverable(modifier, interactionSource, false, 2);
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, primaryModifier);
            block.invoke(primaryComposer, 14 & index >> 6);
            if (FarmRouteEditorView.matchesSnakeMessageFallback(state) && FarmEditorFeature.INSTANCE.isReadyPrimary()) {
                primaryComposer.startReplaceGroup(30341774);
                Popup_skikoKt.Popup(
                    FarmRouteEditorView.FarmPopupPositioner.INSTANCE,
                    null,
                    null,
                    (Function2) ComposableLambdaKt.rememberComposableLambda(
                        1915879182,
                        true,
                        (Function2) (composer, number) -> FarmRouteEditorView.composeContentExtra(label, (Composer) composer, ((Number) number).intValue()),
                        primaryComposer,
                        54
                    ),
                    primaryComposer,
                    3078,
                    6
                );
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(941186011);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier secondaryModifier = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> FarmRouteEditorView.composeContentItem(
                    label, secondaryModifier, block, changed, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composePitchPresetButton(SkyblockCropType skyblockCropType, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String label = skyblockCropType.getLabel() + " pitch: " + FarmRouteEditorView.resolveLabelForRatio(skyblockCropType.getRatio());
            int ordinal = skyblockCropType == null ? -1 : skyblockCropType.ordinal();
            Function0 remembered = ComposeStateUtils.remember(
                composer, composer.changed(ordinal), () -> (Function0) () -> FarmRouteEditorView.onSkyblockCropTypePrimary(skyblockCropType)
            );
            NebulaUiPrimitives.renderSection(
                label, remembered, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "crosshair", ButtonStyleVariant.Ghost, false, composer, 28032, 32
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composeDialStepButton(String icon, String tooltip, Function1 callback, boolean forward, boolean enabled, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            Function0 onStep = ComposeStateUtils.remember(
                composer,
                composer.changed(callback),
                () -> (Function0) () -> (forward ? FarmRouteEditorView.onFunctionPrimary(callback) : FarmRouteEditorView.onFunctionAlt(callback))
            );
            NebulaUiPrimitives.renderSectionAlt(
                icon, tooltip, onStep, null, enabled, false, false, ComposeUnits.dp(28.0F), ComposeUnits.dp(13.0F), composer, 113246214, 104
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composeTooltipPopup(String label, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            Modifier popupMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(Modifier.Companion, shape),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer, 6), 0.95F),
                null,
                2
            );
            popupMod = ComposeGraphics.border(popupMod, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.hudBorder(composer, 6), shape);
            popupMod = ComposeLayout.paddingHV(popupMod, ComposeUnits.dp(8.0F), ComposeUnits.dp(4.0F));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, popupMod, ThemeColors.INSTANCE.hudTextPrimary(composer, 6), null, TextUnitKt.getSp(11), null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131048
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
