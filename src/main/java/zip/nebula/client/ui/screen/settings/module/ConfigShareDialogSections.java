package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ConfigShareDialogSections {

    private ConfigShareDialogSections() {
    }

    private static boolean readBoolState(State state) {
        return (Boolean) state.getValue();
    }

    private static long readColorState(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderToggleRow(
            String title, String subtitle, boolean checked, Function1 onCheckedChange, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1944066907);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(title) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(subtitle) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(checked) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onCheckedChange) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Function2 trailingSwitch = ComposableLambdaKt.rememberComposableLambda(
                    -1832948871, true,
                    (Function2) (c, num) -> ConfigShareDialog.renderContentAlt(
                            checked, onCheckedChange, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            SettingRowContainer.renderSection(
                    title, subtitle, null, null, trailingSwitch, composer2, 24576 | (14 & index) | (112 & index), 12
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ConfigShareDialog.renderPanel(
                            title, subtitle, checked, onCheckedChange, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderDialogHeader(
            String iconName, String title, String subtitle, Function0 onClose, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1911132385);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(iconName) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(title) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(subtitle) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onClose) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Modifier bgModifier = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.88F), null, 2
            );
            Modifier rowModifier = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                    bgModifier, ComposeUnits.dp(20.0F), ComposeUnits.dp(14.0F),
                    ComposeUnits.dp(12.0F), ComposeUnits.dp(14.0F)
            );
            Horizontal rowSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(12.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    rowSpacing, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (iconName != null) {
                composer2.startReplaceGroup(-614379724);
                Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer2, 14 & index);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)),
                        ThemeColors.INSTANCE.primary(composer2, 6), composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-614167033);
                composer2.endReplaceGroup();
            }

            Modifier textColModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Vertical colSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    colSpacing, Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, textColModifier);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    title, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(18),
                    null, null, null, 0L, null, null, TextUnitKt.getSp(22), 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getTITLE_STYLE(), composer2, 24576 | (14 & (index >> 3)), 48, 129002
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    subtitle, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, TextUnitKt.getSp(16), ComposeGraphics.textOverflowEllipsis(),
                    false, 2, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2, 24576 | (14 & (index >> 6)), 25008, 108522
            );
            composer2.endNode();
            NebulaUiPrimitives.renderSectionAlt(
                    "x", "Close", onClose, null, false, false, false, 0.0F, 0.0F, composer2, 54 | (896 & (index >> 3)), 504
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ConfigShareDialog.renderPanelAlt(
                            iconName, title, subtitle, onClose, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSelectAllChip(
            boolean checked, boolean indeterminate, boolean enabled, Function0 onClick, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(1100880964);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(checked) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(indeterminate) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(enabled) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onClick) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Object rememberedInteraction = composer2.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean activeHover = readBoolState(hoveredState) && enabled;

            long bgTargetColor;
            if (activeHover) {
                composer2.startReplaceGroup(1384662967);
                bgTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1384663951);
                composer2.endReplaceGroup();
                bgTargetColor = ComposeGraphics.colorTransparent();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    bgTargetColor, null, null, null, composer2, 0, 14
            );

            long textTargetColor;
            if (activeHover) {
                composer2.startReplaceGroup(1384666479);
                textTargetColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1384667409);
                textTargetColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State textColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    textTargetColor, null, null, null, composer2, 0, 14
            );

            Modifier baseModifier = ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR());
            boolean enabledChanged = (index & 896) == 256;
            Object rememberedAlphaBlock = composer2.rememberedValue();
            if (enabledChanged || rememberedAlphaBlock == Composer.Companion.getEmpty()) {
                rememberedAlphaBlock = (Function1) (layer -> ConfigShareDialog.resolveEnabled(
                        enabled, (GraphicsLayerScope) layer
                ));
                composer2.updateRememberedValue(rememberedAlphaBlock);
            }
            PointerIcon pointerIcon = enabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
            Modifier clipped = ClipKt.clip(
                    GraphicsLayerModifierKt.graphicsLayer(baseModifier, (Function1) rememberedAlphaBlock),
                    NebulaUiPrimitives.getCORNER_SHAPE()
            );
            Modifier bgMod = ComposeGraphics.backgroundDefault(clipped, readColorState(bgColorState), null, 2);
            Modifier clickMod = ComposeInteraction.clickable(
                    bgMod, interactionSource, null, enabled, null, null, onClick, 24
            );
            Modifier chipModifier = ComposeLayout.paddingLTRB(
                    ComposeInteraction.pointerHoverIcon(clickMod, pointerIcon, false, 2),
                    ComposeUnits.dp(10.0F), 0.0F, ComposeUnits.dp(16.0F), 0.0F, 10
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, chipModifier);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Select all", null, readColorState(textColorState), null, TextUnitKt.getSp(13),
                    null, null, null, 0L, null, null, TextUnitKt.getSp(16), 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24582, 48, 129002
            );
            NebulaUiPrimitives.renderSection(
                    checked, null, null, false, indeterminate, composer2, 48 | (14 & index) | (57344 & (index << 9)), 12
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ConfigShareDialog.renderPanelExtra(
                            checked, indeterminate, enabled, onClick, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderWarningBanner(
            String message, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1339780645);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(message) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier clipped = ClipKt.clip(
                    ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), ConfigShareDialog.secondaryRoundedCornerShape
            );
            Modifier bgMod = ComposeGraphics.backgroundDefault(
                    clipped, ComposeGraphics.colorWithAlpha(ConfigShareDialog.timestamp, 0.08F), null, 2
            );
            Modifier borderMod = ComposeGraphics.border(
                    bgMod, ComposeUnits.dp(1.0F),
                    ComposeGraphics.colorWithAlpha(ConfigShareDialog.timestamp, 0.25F),
                    ConfigShareDialog.secondaryRoundedCornerShape
            );
            Modifier bannerModifier = ComposeLayout.paddingHV(
                    borderMod, ComposeUnits.dp(12.0F), ComposeUnits.dp(10.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, bannerModifier);
            Painter warningIcon = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    warningIcon, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(15.0F)),
                    ConfigShareDialog.timestamp, composer2, 3504 | Painter.$stable, 0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    message, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, TextUnitKt.getSp(16), 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576 | (14 & index), 48, 129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ConfigShareDialog.renderPanelItem(
                            message, capturedModifier, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
