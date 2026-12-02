package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Locale;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.SpotlightEntry;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class MacroDashboardWidgetsUi {

    private MacroDashboardWidgetsUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSearchHeader(String str, Function1 callback, FocusRequester focusRequester, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1685708648);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(focusRequester) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier headerMod = ComposeLayout.paddingHVDefault(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(56.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.88F),
                    null,
                    2
                ),
                ComposeUnits.dp(18.0F),
                0.0F,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                headerMod
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Painter searchPainter = ComposeImageResources.rememberIconPainter("search", composer2, 6);
            long iconColor;
            if (str.length() > 0) {
                composer2.startReplaceGroup(442481481);
                iconColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(442482926);
                iconColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                searchPainter, "Search", ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)), iconColor, composer2, 432 | Painter.$stable, 0
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            if (str.length() == 0) {
                composer2.startReplaceGroup(-6595095);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Search keybinds and macros...",
                    null,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F),
                    null,
                    TextUnitKt.getSp(15),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2,
                    24582,
                    0,
                    131050
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-6343840);
                composer2.endReplaceGroup();
            }
            Modifier inputMod = FocusRequesterModifierKt.focusRequester(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), focusRequester);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                TextUnitKt.getSp(15),
                null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L,
                null, null, null, 0, 0, null, 16777212, null
            );
            SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null
            );
            BasicTextFieldKt.BasicTextField(
                str, callback, inputMod, false, false, textStyle, null, null, true, 0, 0, null, null, null, cursorBrush, null,
                composer2, 100663296 | (14 & index) | (112 & index), 0, 48856
            );
            composer2.endNode();

            AnimatedVisibilityKt.AnimatedVisibility(
                rowScope,
                str.length() > 0,
                null,
                ComposeInteraction.fadeIn(null, 0.0F, 3),
                ComposeInteraction.fadeOut(null, 0.0F, 3),
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    -285777964,
                    true,
                    (Function3) (animatedVisibilityScope, composer, number) -> MacroDashboardPanel.renderContent(
                        callback, (AnimatedVisibilityScope) animatedVisibilityScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1600518,
                18
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelAlt(
                    str, callback, focusRequester, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderEmptyState(String str, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1529458553);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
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
            Modifier colMod = ComposeLayout.paddingHVDefault(
                ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), 0.0F, ComposeUnits.dp(40.0F), 1
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterHorizontally(), composer2, 54),
                colMod
            );
            Painter icon = ComposeImageResources.rememberIconPainter(str.length() == 0 ? "keyboard" : "search", composer2, 0);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                icon,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(32.0F)),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F),
                composer2,
                432 | Painter.$stable,
                0
            );
            String heading = str.length() == 0 ? "Nothing to show" : "No keybinds match \"" + str + "\"";
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                heading, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(14),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 0, 131050
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Try another keyword, or press / to switch views.",
                null,
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24582,
                0,
                131050
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelExtra(
                    str, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSectionHeader(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-232791264);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier mod = ComposeLayout.paddingLTRB(
                Modifier.Companion, ComposeUnits.dp(10.0F), ComposeUnits.dp(10.0F), 0.0F, ComposeUnits.dp(6.0F), 4
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str.toUpperCase(Locale.ROOT),
                mod,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                null,
                TextUnitKt.getSp(11),
                null,
                FontWeight.Companion.getBold(),
                null,
                TextUnitKt.getSp(1),
                null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                102260784,
                0,
                130728
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelExtra(str, idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderSpotlightRow(SpotlightEntry spotlightEntry, boolean selected, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2000005669);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, spotlightEntry, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(selected) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object cachedSource = composer2.rememberedValue();
            MutableInteractionSource interactionSource;
            if (cachedSource == Composer.Companion.getEmpty()) {
                interactionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(interactionSource);
            } else {
                interactionSource = (MutableInteractionSource) cachedSource;
            }
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long targetBg;
            if (selected) {
                composer2.startReplaceGroup(2139912493);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            } else if (MacroDashboardPanel.canHandleSnakeMessageSecondary(hoveredState) && spotlightEntry.hasState()) {
                composer2.startReplaceGroup(2139915278);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2139916742);
                composer2.endReplaceGroup();
                targetBg = ComposeGraphics.colorTransparent();
            }
            State bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBg, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12
            );

            long targetTitleColor;
            if (selected) {
                composer2.startReplaceGroup(2139922280);
                targetTitleColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2139923270);
                targetTitleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            State titleColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetTitleColor, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12
            );

            String description = spotlightEntry.hasState() ? spotlightEntry.getDescription() : "No action attached";
            Modifier baseRowMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), MacroDashboardPanel.secondaryRoundedCornerShape),
                MacroDashboardPanel.resolveTimestampSecondary(bgState),
                null,
                2
            );
            boolean entryChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(spotlightEntry));
            Object cachedLayer = composer2.rememberedValue();
            Function1 layerBlock;
            if (!entryChanged && cachedLayer != Composer.Companion.getEmpty()) {
                layerBlock = (Function1) cachedLayer;
            } else {
                layerBlock = graphicsLayerScope -> MacroDashboardPanel.resolveEntry(spotlightEntry, (GraphicsLayerScope) graphicsLayerScope);
                composer2.updateRememberedValue(layerBlock);
            }

            PointerIcon hoverIcon = spotlightEntry.hasState() ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
            Modifier rowMod = ComposeLayout.paddingHV(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        GraphicsLayerModifierKt.graphicsLayer(baseRowMod, layerBlock),
                        interactionSource,
                        null,
                        spotlightEntry.hasState(),
                        null,
                        null,
                        action,
                        24
                    ),
                    hoverIcon,
                    false,
                    2
                ),
                ComposeUnits.dp(10.0F),
                ComposeUnits.dp(8.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                rowMod
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier keycapMod = ComposeLayout.height(
                ComposeLayout.widthIn(Modifier.Companion, ComposeUnits.dp(36.0F), 0.0F, 2),
                ComposeUnits.dp(30.0F)
            );
            MacroDashboardPanel.renderPanel(keycapMod, spotlightEntry.getKeyText(), null, spotlightEntry.isUnboundKey(), composer2, 6, 4);

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer2, 6),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                spotlightEntry.getName(),
                null,
                MacroDashboardPanel.resolveTimestampAlt(titleColorState),
                null,
                TextUnitKt.getSp(13),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(18),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24576,
                25008,
                108522
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                description,
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(16),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576,
                25008,
                108522
            );
            composer2.endNode();

            if (spotlightEntry.isCurrentMacro()) {
                composer2.startReplaceGroup(-11599643);
                MacroDashboardPanel.renderPanelAlt(null, composer2, 0, 1);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-11532342);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    spotlightEntry.getModuleName(),
                    ComposeLayout.widthIn(Modifier.Companion, 0.0F, ComposeUnits.dp(150.0F), 1),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F),
                    null,
                    TextUnitKt.getSp(11),
                    null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(),
                    false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2,
                    24624,
                    24960,
                    110568
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelSecondary(
                    spotlightEntry, selected, action, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderRunningBadge(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-314505095);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition("RunningMacroPulse", composer2, 6, 0);
            State pulseState = InfiniteTransitionKt.animateFloat(
                infiniteTransition,
                0.45F,
                1.0F,
                ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(
                    ComposeInteraction.tween(900, 0, null, 6), RepeatMode.Reverse, 0L, 4, null
                ),
                "RunningMacroAlpha",
                composer2,
                25008 | InfiniteTransition.$stable | (InfiniteRepeatableSpec.$stable << 9),
                0
            );
            Modifier badgeMod = ComposeLayout.paddingHV(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(modifier, RoundedCornerShapeKt.getCircleShape()),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.12F),
                    null,
                    2
                ),
                ComposeUnits.dp(8.0F),
                ComposeUnits.dp(2.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                badgeMod
            );
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(6.0F)), RoundedCornerShapeKt.getCircleShape()),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), MacroDashboardPanel.resolveFactor(pulseState)),
                    null,
                    2
                ),
                composer2,
                0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Running",
                null,
                ThemeColors.INSTANCE.primary(composer2, 6),
                null,
                TextUnitKt.getSp(11),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(14),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24582,
                48,
                129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelEntry(
                    capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderKeycap(Modifier modifier, String str, Painter painter, boolean unbound, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardFooterUi.renderKeycap(modifier, str, painter, unbound, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderFooterLegend(Composer composer2, int idx) {
        MacroDashboardFooterUi.renderFooterLegend(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderShortcutHint(String str, List list, List list2, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardFooterUi.renderShortcutHint(str, list, list2, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderDivider(Composer composer2, int idx) {
        MacroDashboardFooterUi.renderDivider(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit renderClearSearchButton(Function1 callback, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object cachedSource = composer.rememberedValue();
            MutableInteractionSource interactionSource;
            if (cachedSource == Composer.Companion.getEmpty()) {
                interactionSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(interactionSource);
            } else {
                interactionSource = (MutableInteractionSource) cachedSource;
            }
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            long hoverColor;
            if (MacroDashboardPanel.canHandleSnakeMessage(hoveredState)) {
                composer.startReplaceGroup(245291815);
                hoverColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.08F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(245292799);
                composer.endReplaceGroup();
                hoverColor = ComposeGraphics.colorTransparent();
            }
            State bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                hoverColor, null, null, null, composer, 0, 14
            );

            boolean cbChanged = composer.changed(callback);
            Object cachedClear = composer.rememberedValue();
            Function0 clearAction;
            if (!cbChanged && cachedClear != Composer.Companion.getEmpty()) {
                clearAction = (Function0) cachedClear;
            } else {
                clearAction = () -> MacroDashboardPanel.resolveHandler(callback);
                composer.updateRememberedValue(clearAction);
            }

            Modifier btnMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(28.0F)),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                        ),
                        MacroDashboardPanel.resolveTimestamp(bgState),
                        null,
                        2
                    ),
                    interactionSource,
                    null, false, null, null, clearAction, 28
                ),
                PointerIcon.Companion.getHand(),
                false, 2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false),
                btnMod
            );
            Painter xIcon = ComposeImageResources.rememberIconPainter("x", composer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                xIcon,
                "Clear",
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                composer,
                432 | Painter.$stable,
                0
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
