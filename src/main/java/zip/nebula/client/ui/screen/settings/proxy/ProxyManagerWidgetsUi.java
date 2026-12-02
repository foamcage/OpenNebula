package zip.nebula.client.ui.screen.settings.proxy;

import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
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
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.network.proxy.ProxyEntryState;
import zip.nebula.client.network.proxy.ProxyListViewModel;
import zip.nebula.client.network.proxy.ProxyProbeState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ProxyManagerWidgetsUi {
    private ProxyManagerWidgetsUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderDialogRoot(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(442365633);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            final Composer scopeComposer = composer2;
            CoroutineScope scope = (CoroutineScope) ComposeStateUtils.remember(
                composer2,
                () -> EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, scopeComposer)
            );
            Object cachedVm = composer2.rememberedValue();
            ProxyListViewModel viewModel;
            if (cachedVm == Composer.Companion.getEmpty()) {
                viewModel = new ProxyListViewModel(scope);
                composer2.updateRememberedValue(viewModel);
            } else {
                viewModel = (ProxyListViewModel) cachedVm;
            }
            boolean vmChanged = composer2.changedInstance(viewModel);
            Object cachedEffect = composer2.rememberedValue();
            Function2 effectBlock;
            if (!vmChanged && cachedEffect != Composer.Companion.getEmpty()) {
                effectBlock = (Function2) cachedEffect;
            } else {
                effectBlock = new ProxyManagerPanel.AsyncTask(viewModel, null);
                composer2.updateRememberedValue(effectBlock);
            }
            EffectsKt.LaunchedEffect(Unit.INSTANCE, effectBlock, composer2, 6);

            Modifier sizedModifier = SizeKt.fillMaxHeight(
                SizeKt.fillMaxWidth(
                    ComposeLayout.heightIn(
                        ComposeLayout.widthIn(
                            ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(24.0F)),
                            0.0F,
                            ComposeUnits.dp(1100.0F),
                            1
                        ),
                        0.0F,
                        ComposeUnits.dp(700.0F),
                        1
                    ),
                    0.9F
                ),
                0.88F
            );
            long zeroDpBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
            long dpOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl((zeroDpBits << 32) | (zeroDpBits & 0xFFFFFFFFL));
            Shadow shadow = KotlinReflectBridge.newSynthetic(
                Shadow.class,
                "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ComposeUnits.dp(23.0F),
                ThemeColors.INSTANCE.scrim(composer2, 6),
                ComposeUnits.dp(14.0F),
                dpOffset,
                0.387F,
                0,
                32,
                null
            );
            Modifier cardModifier = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                        ShadowKt.dropShadow(sizedModifier, ProxyManagerPanel.roundedCornerShape, shadow),
                        ProxyManagerPanel.roundedCornerShape
                    ),
                    ThemeColors.INSTANCE.background(composer2, 6),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                ProxyManagerPanel.roundedCornerShape
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0),
                cardModifier
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer2.startReplaceGroup(-1273704837);
            ProxyManagerPanel.renderPanel(viewModel, action, composer2, 112 & (index << 3));
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);

            if (viewModel.getObservableList().isEmpty()) {
                composer2.startReplaceGroup(-1273626408);
                NebulaUiPrimitives.renderSectionAlt(
                    "wifi",
                    "No proxies yet",
                    "Add a SOCKS or HTTP proxy to route your connection through it.",
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                        -1726446041,
                        true,
                        (Function3) (rowScope, composer, number) -> ProxyManagerPanel.renderContent(
                            viewModel, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    25014,
                    8
                );
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1273258345);
                composer2.endReplaceGroup();
                ComposeLayoutHelpers.beginLayoutNode(
                    composer2,
                    RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0),
                    ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1)
                );
                RowScope rowScope2 = RowScopeInstance.INSTANCE;
                ProxyManagerPanel.renderPanel(
                    viewModel,
                    ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(320.0F)), 0.0F, 1),
                    composer2,
                    48,
                    0
                );
                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                        ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(1.0F)), 0.0F, 1),
                        ThemeColors.INSTANCE.divider(composer2, 6),
                        null,
                        2
                    ),
                    composer2,
                    0
                );
                ProxyEntryState selectedState = viewModel.getState();
                if (selectedState != null) {
                    composer2.startReplaceGroup(-250645053);
                    composer2.startMovableGroup(-700821441, selectedState.getIndex());
                    ProxyManagerPanel.renderPanelAlt(
                        viewModel,
                        selectedState,
                        ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
                        composer2,
                        0,
                        0
                    );
                    composer2.endMovableGroup();
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-250453566);
                    NebulaUiPrimitives.renderSectionAlt(
                        "wifi",
                        "No proxy selected",
                        "Pick a proxy on the left to edit or test it.",
                        ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2),
                        null,
                        composer2,
                        438,
                        16
                    );
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelSecondary(
                    action, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderHeaderBar(ProxyListViewModel proxyListViewModel, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(567152831);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(proxyListViewModel) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ProxyEntryState activeProxy = proxyListViewModel.getStatePrimary();
            Modifier barModifier = ComposeLayout.paddingLTRB(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(58.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.88F),
                    null,
                    2
                ),
                ComposeUnits.dp(20.0F),
                0.0F,
                ComposeUnits.dp(12.0F),
                0.0F,
                10
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                barModifier
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Painter wifiIcon = ComposeImageResources.rememberIconPainter("wifi", composer2, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                wifiIcon,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)),
                ThemeColors.INSTANCE.primary(composer2, 6),
                composer2,
                432 | Painter.$stable,
                0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Proxies",
                null,
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(20),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(24),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                composer2,
                24582,
                48,
                129002
            );
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.width(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(16.0F)), ComposeUnits.dp(1.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F),
                    null,
                    2
                ),
                composer2,
                0
            );

            ProxyProbeState activeProbe = activeProxy != null ? proxyListViewModel.getState(activeProxy) : null;
            ProxyManagerPanel.renderPanel(activeProbe, activeProxy != null, 0, composer2, 0, 4);

            String statusSummary = activeProxy != null
                ? "On \u00b7 via " + activeProxy.getStatus().getName()
                : "Off \u00b7 connecting directly";
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                statusSummary,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(13),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(16),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getSUBTITLE_STYLE(),
                composer2,
                24576,
                25008,
                108520
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Use proxy",
                null,
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24582,
                0,
                131050
            );

            boolean proxiesEnabled = proxyListViewModel.isState();
            boolean vmChanged = composer2.changedInstance(proxyListViewModel);
            Object cachedToggle = composer2.rememberedValue();
            Function1 toggleCb;
            if (!vmChanged && cachedToggle != Composer.Companion.getEmpty()) {
                toggleCb = (Function1) cachedToggle;
            } else {
                toggleCb = objVal -> {
                    proxyListViewModel.applyEnabled(((Boolean) objVal).booleanValue());
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(toggleCb);
            }
            NebulaUiPrimitives.renderSection(proxiesEnabled, toggleCb, null, !proxyListViewModel.getObservableList().isEmpty(), composer2, 0, 4);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer2, 6);
            NebulaUiPrimitives.renderSectionAlt("x", "Close", action, null, false, false, false, 0.0F, 0.0F, composer2, 54 | (896 & (index << 3)), 504);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelAlt(
                    proxyListViewModel, action, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderProxyListItem(
        ProxyEntryState proxyEntryState,
        ProxyProbeState proxyProbeState,
        boolean selected,
        boolean inUse,
        Function0 action,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(485664488);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(proxyEntryState) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyBit(composer2, idx, 64, proxyProbeState, 32, 16);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(selected) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(inUse) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            Object rememberedSource = composer2.rememberedValue();
            MutableInteractionSource interactionSource;
            if (rememberedSource == Composer.Companion.getEmpty()) {
                interactionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(interactionSource);
            } else {
                interactionSource = (MutableInteractionSource) rememberedSource;
            }
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long targetBg;
            if (selected) {
                composer2.startReplaceGroup(-1427850182);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            } else if (ProxyManagerPanel.canHandleSnakeMessage(hoveredState)) {
                composer2.startReplaceGroup(-1427848133);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1427846669);
                composer2.endReplaceGroup();
                targetBg = ComposeGraphics.colorTransparent();
            }
            State bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(targetBg, null, null, null, composer2, 0, 14);

            long targetTitleColor;
            if (selected) {
                composer2.startReplaceGroup(-1427843627);
                targetTitleColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1427842637);
                targetTitleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            State titleColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetTitleColor, null, null, null, composer2, 0, 14
            );

            Modifier rowModifier = ComposeLayout.paddingHV(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                            ),
                            ProxyManagerPanel.resolveTimestamp(bgState),
                            null,
                            2
                        ),
                        interactionSource,
                        null,
                        false,
                        null,
                        null,
                        action,
                        28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                ComposeUnits.dp(12.0F),
                ComposeUnits.dp(10.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                rowModifier
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ProxyManagerPanel.renderPanel(proxyProbeState, false, 0, composer2, 14 & (index >> 3), 6);

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer2, 6),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            String rawName = proxyEntryState.getStatus().getName();
            String displayName = StringsKt.isBlank(rawName) ? "Unnamed proxy" : rawName;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                displayName,
                null,
                ProxyManagerPanel.resolveTimestampSecondary(titleColorState),
                null,
                TextUnitKt.getSp(13),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(17),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24576,
                25008,
                108522
            );
            String hostSummary = proxyEntryState.getStatus().getHost() + ":" + proxyEntryState.getStatus().getPort()
                + " \u00b7 " + proxyEntryState.getStatus().getType().name();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                hostSummary,
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F),
                null,
                TextUnitKt.getSp(11),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(14),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576,
                25008,
                108522
            );
            composer2.endNode();

            if (inUse) {
                composer2.startReplaceGroup(-1694195364);
                NebulaUiPrimitives.renderSection("IN USE", ThemeColors.INSTANCE.primary(composer2, 6), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else if (proxyProbeState instanceof ProxyProbeState.Reachable reachable) {
                composer2.startReplaceGroup(-1694192294);
                ProxyManagerPanel.renderPanelAlt(reachable.getPing() + " ms", ProxyManagerPanel.timestamp, composer2, 48);
                composer2.endReplaceGroup();
            } else if (proxyProbeState instanceof ProxyProbeState.Unreachable) {
                composer2.startReplaceGroup(-1694189227);
                ProxyManagerPanel.renderPanelAlt("Failed", ThemeColors.INSTANCE.error(composer2, 6), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-980209162);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanel(
                    proxyEntryState, proxyProbeState, selected, inUse, action, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderStatusDot(ProxyProbeState proxyProbeState, boolean flag, int idx, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1644386963);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyBit(composer2, changed, 8, proxyProbeState, 4, 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = true;
            }
            if ((defaultFlags & 4) != 0) {
                idx = 8;
            }
            long dotColor;
            if (!flag || proxyProbeState == null || Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE)) {
                composer2.startReplaceGroup(-292087098);
                dotColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F);
                composer2.endReplaceGroup();
            } else if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
                composer2.startReplaceGroup(-292085153);
                composer2.endReplaceGroup();
                dotColor = ProxyManagerPanel.secondaryTimestamp;
            } else if (proxyProbeState instanceof ProxyProbeState.Reachable) {
                composer2.startReplaceGroup(-292083361);
                composer2.endReplaceGroup();
                dotColor = ProxyManagerPanel.timestamp;
            } else {
                composer2.startReplaceGroup(-292082055);
                dotColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            }
            State colorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                dotColor, ComposeInteraction.tween(250, 0, null, 6), null, null, composer2, 48, 12
            );

            float alpha;
            if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE) && flag) {
                composer2.startReplaceGroup(-464468929);
                InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer2, 0, 1);
                State pulseState = InfiniteTransitionKt.animateFloat(
                    infiniteTransition,
                    1.0F,
                    0.35F,
                    ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(
                        ComposeInteraction.tween(550, 0, EasingKt.getFastOutSlowInEasing(), 2),
                        RepeatMode.Reverse,
                        0L,
                        4,
                        null
                    ),
                    null,
                    composer2,
                    432 | InfiniteTransition.$stable | (InfiniteRepeatableSpec.$stable << 9),
                    8
                );
                alpha = ProxyManagerPanel.resolveFactor(pulseState);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(601182443);
                composer2.endReplaceGroup();
                alpha = 1.0F;
            }
            final float resolvedAlpha = alpha;
            boolean alphaChanged = composer2.changed(resolvedAlpha);
            Function1 layerBlock = (Function1) ComposeStateUtils.remember(
                composer2,
                alphaChanged,
                () -> (Function1) (graphicsLayerScope -> ProxyManagerPanel.resolveFactor(resolvedAlpha, (GraphicsLayerScope) graphicsLayerScope))
            );
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                        GraphicsLayerModifierKt.graphicsLayer(
                            ComposeLayout.size(Modifier.Companion, ComposeUnits.dp((float) idx)),
                            layerBlock
                        ),
                        RoundedCornerShapeKt.getCircleShape()
                    ),
                    ProxyManagerPanel.resolveTimestampAlt(colorState),
                    null,
                    2
                ),
                composer2,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean capturedFlag = flag;
            final int capturedSize = idx;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelAlt(
                    proxyProbeState, capturedFlag, capturedSize, changed, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
