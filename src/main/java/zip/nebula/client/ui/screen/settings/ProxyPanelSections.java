package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyEntryState;
import zip.nebula.client.network.proxy.ProxyListViewModel;
import zip.nebula.client.network.proxy.ProxyProbeState;
import zip.nebula.client.network.proxy.ProxyStore;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

/** Extracted helper routines for {@link ProxyManagerPanel}. */
final class ProxyPanelSections {
    private ProxyPanelSections() {
    }

    private static String resolveActiveBadgeText(ProxyEntry proxyEntry) {
        if (proxyEntry != null) {
            String name = proxyEntry.getName();
            if (name != null) {
                return StringsKt.isBlank(name) ? "Unnamed proxy" : name;
            }
        }
        return "Off";
    }

    private static boolean isAnyProxyTesting(ProxyListViewModel viewModel) {
        Iterable list = viewModel.getObservableList();
        if (list instanceof Collection collection && collection.isEmpty()) {
            return false;
        }
        for (Object item : list) {
            ProxyEntryState entryState = (ProxyEntryState) item;
            if (Objects.equals(viewModel.getState(entryState), ProxyProbeState.Testing.INSTANCE)) {
                return true;
            }
        }
        return false;
    }

    static void renderPanelAlt(
        ProxyListViewModel proxyListViewModel,
        ProxyEntryState proxyEntryState,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1882455947);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(proxyListViewModel) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(proxyEntryState) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            ProxyEntry status = proxyEntryState.getStatus();
            ProxyProbeState probeState = proxyListViewModel.getState(proxyEntryState);
            boolean inUse = proxyListViewModel.getStatePrimary() == proxyEntryState;
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);

            Object cachedDeleteOpen = composer2.rememberedValue();
            MutableState deleteDialogState;
            if (cachedDeleteOpen == Composer.Companion.getEmpty()) {
                deleteDialogState = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(deleteDialogState);
            } else {
                deleteDialogState = (MutableState) cachedDeleteOpen;
            }

            Object cachedShowPass = composer2.rememberedValue();
            MutableState showPasswordState;
            if (cachedShowPass == Composer.Companion.getEmpty()) {
                showPasswordState = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(showPasswordState);
            } else {
                showPasswordState = (MutableState) cachedShowPass;
            }

            MutableState portTextState = (MutableState) ComposeStateUtils.remember(
                composer2,
                () -> ComposeStateUtils.mutableStateOf(String.valueOf(status.getPort()))
            );
            Integer parsedPort = StringsKt.toIntOrNull(ProxyManagerPanel.resolveTextAlt(portTextState));
            boolean validPort = parsedPort != null && parsedPort.intValue() >= 1 && parsedPort.intValue() < 65536;

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                modifier
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0),
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1)
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier scrollColModifier = ComposeLayout.paddingHV(
                ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14),
                ComposeUnits.dp(28.0F),
                ComposeUnits.dp(24.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getStart(), composer2, 6),
                scrollColModifier
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                Modifier.Companion
            );
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            String rawName = status.getName();
            String displayName = StringsKt.isBlank(rawName) ? "Unnamed proxy" : rawName;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                displayName,
                rowScope2.weight(Modifier.Companion, 1.0F, false),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(20),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(26),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                composer2,
                24576,
                25008,
                108520
            );
            NebulaUiPrimitives.renderSection(status.getType().name(), ThemeColors.INSTANCE.onSurface(composer2, 6), null, composer2, 0, 4);
            if (inUse) {
                composer2.startReplaceGroup(-537688855);
                NebulaUiPrimitives.renderSection("IN USE", ThemeColors.INSTANCE.primary(composer2, 6), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(511560809);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                status.getHost() + ":" + status.getPort(),
                null,
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getMONO_STYLE(),
                composer2,
                24576,
                0,
                131050
            );

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(8.0F)), composer2, 6);
            NebulaUiPrimitives.renderSection(
                "Connection",
                ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 0.0F, 14),
                composer2, 54, 0
            );
            final boolean capturedValidPort = validPort;
            NebulaUiPrimitives.renderSectionExtra(
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1712219082,
                    true,
                    (Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderName(
                        status, proxyListViewModel, proxyEntryState, capturedValidPort, portTextState,
                        (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2, 48, 1
            );

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(8.0F)), composer2, 6);
            NebulaUiPrimitives.renderSection(
                "Authentication",
                ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 0.0F, 14),
                composer2, 54, 0
            );
            NebulaUiPrimitives.renderSectionExtra(
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -748789665,
                    true,
                    (Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderUsername(
                        status, proxyListViewModel, proxyEntryState, showPasswordState,
                        (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2, 48, 1
            );

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(8.0F)), composer2, 6);
            NebulaUiPrimitives.renderSection(
                "Health",
                ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 0.0F, 14),
                composer2, 54, 0
            );
            boolean probeMatched = composer2.changedInstance(proxyListViewModel) | ((index & 112) == 32);
            Object cachedProbeAction = composer2.rememberedValue();
            Function0 testProxyAction;
            if (!probeMatched && cachedProbeAction != Composer.Companion.getEmpty()) {
                testProxyAction = (Function0) cachedProbeAction;
            } else {
                testProxyAction = () -> ProxyManagerPanel.resolveProxySecondary(proxyListViewModel, proxyEntryState);
                composer2.updateRememberedValue(testProxyAction);
            }
            ProxyManagerPanel.renderPanelExtra(probeState, testProxyAction, composer2, 0);
            composer2.endNode();

            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 6, 30);
            composer2.endNode();

            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            Modifier bottomBarMod = ComposeLayout.paddingHV(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(28.0F),
                ComposeUnits.dp(14.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                bottomBarMod
            );
            RowScope rowScope3 = RowScopeInstance.INSTANCE;

            Object cachedOpenDelete = composer2.rememberedValue();
            Function0 openDeleteAction;
            if (cachedOpenDelete == Composer.Companion.getEmpty()) {
                openDeleteAction = () -> ProxyManagerPanel.resolveUiStateSecondary(deleteDialogState);
                composer2.updateRememberedValue(openDeleteAction);
            } else {
                openDeleteAction = (Function0) cachedOpenDelete;
            }
            NebulaUiPrimitives.renderSection("Delete", openDeleteAction, null, "trash-2", ButtonStyleVariant.Danger, false, composer2, 27702, 36);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope3, Modifier.Companion, 1.0F, false, 2), composer2, 0);

            if (inUse) {
                composer2.startReplaceGroup(1383742694);
                boolean stopChanged = composer2.changedInstance(proxyListViewModel);
                Object cachedStop = composer2.rememberedValue();
                Function0 stopAction;
                if (!stopChanged && cachedStop != Composer.Companion.getEmpty()) {
                    stopAction = (Function0) cachedStop;
                } else {
                    stopAction = () -> ProxyManagerPanel.resolveProxy(proxyListViewModel);
                    composer2.updateRememberedValue(stopAction);
                }
                NebulaUiPrimitives.renderSection("Stop using", stopAction, null, "power", null, false, composer2, 3078, 52);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1383909784);
                boolean canActivate = validPort && !StringsKt.isBlank(status.getHost());
                boolean useChanged = composer2.changedInstance(proxyListViewModel) | ((index & 112) == 32);
                Object cachedUse = composer2.rememberedValue();
                Function0 useAction;
                if (!useChanged && cachedUse != Composer.Companion.getEmpty()) {
                    useAction = (Function0) cachedUse;
                } else {
                    useAction = () -> ProxyManagerPanel.resolveProxyAlt(proxyListViewModel, proxyEntryState);
                    composer2.updateRememberedValue(useAction);
                }
                NebulaUiPrimitives.renderSection("Use this proxy", useAction, null, "check", ButtonStyleVariant.Primary, canActivate, composer2, 27654, 4);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();

            if (ProxyManagerPanel.canHandleUiState(deleteDialogState)) {
                composer2.startReplaceGroup(-1866495765);
                Object cachedCloseDelete = composer2.rememberedValue();
                Function0 closeDeleteAction;
                if (cachedCloseDelete == Composer.Companion.getEmpty()) {
                    closeDeleteAction = () -> ProxyManagerPanel.resolveUiStateAlt(deleteDialogState);
                    composer2.updateRememberedValue(closeDeleteAction);
                } else {
                    closeDeleteAction = (Function0) cachedCloseDelete;
                }
                NebulaUiPrimitives.renderSection(
                    "Delete proxy?",
                    closeDeleteAction,
                    null,
                    null,
                    ComposeUnits.dp(380.0F),
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                        -1695737518,
                        true,
                        (Function3) (rowScope, composer, number) -> ProxyManagerPanel.renderContentAlt(
                            proxyListViewModel, proxyEntryState, deleteDialogState,
                            (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    ComposableLambdaKt.rememberComposableLambda(
                        -350757303,
                        true,
                        (Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderContentExtra(
                            status, inUse, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    14180406,
                    44
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1865442509);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelExtra(
                    proxyListViewModel, proxyEntryState, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderPanelSecondary(Function0 action, float floatVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(318640901);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            Object cachedEntry = composer2.rememberedValue();
            ProxyEntry activeEntry;
            if (cachedEntry == Composer.Companion.getEmpty()) {
                activeEntry = ProxyStore.INSTANCE.getProxyEntry();
                composer2.updateRememberedValue(activeEntry);
            } else {
                activeEntry = (ProxyEntry) cachedEntry;
            }

            MutableState probeStateHolder = (MutableState) ComposeStateUtils.remember(
                composer2,
                () -> ComposeStateUtils.mutableStateOf(ProxyProbeState.Unknown.INSTANCE)
            );
            boolean entryChanged = composer2.changedInstance(activeEntry);
            Object cachedEffect = composer2.rememberedValue();
            Function2 effectBlock;
            if (!entryChanged && cachedEffect != Composer.Companion.getEmpty()) {
                effectBlock = (Function2) cachedEffect;
            } else {
                effectBlock = new ProxyManagerPanel.SecondaryAsyncTask(activeEntry, probeStateHolder, null);
                composer2.updateRememberedValue(effectBlock);
            }
            EffectsKt.LaunchedEffect(activeEntry, effectBlock, composer2, ProxyEntry.COMPOSE_STABILITY);

            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2,
                InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            float bgAlpha = ProxyManagerPanel.canHandleSnakeMessageSecondary(hoveredState) ? 0.92F : 0.8F;
            State bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), bgAlpha),
                null, null, null, composer2, 0, 14
            );

            long targetBorder;
            if (ProxyManagerPanel.canHandleSnakeMessageSecondary(hoveredState)) {
                composer2.startReplaceGroup(1271256247);
                targetBorder = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1271257656);
                targetBorder = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.22F);
                composer2.endReplaceGroup();
            }
            State borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBorder, null, null, null, composer2, 0, 14
            );

            long statusTargetColor;
            if (activeEntry == null) {
                composer2.startReplaceGroup(1271262135);
                statusTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
            } else if (ProxyManagerPanel.resolveEntry(probeStateHolder) instanceof ProxyProbeState.Reachable) {
                composer2.startReplaceGroup(1271264241);
                composer2.endReplaceGroup();
                statusTargetColor = ProxyManagerPanel.timestamp;
            } else if (ProxyManagerPanel.resolveEntry(probeStateHolder) instanceof ProxyProbeState.Unreachable) {
                composer2.startReplaceGroup(1271266603);
                statusTargetColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1271267473);
                composer2.endReplaceGroup();
                statusTargetColor = ProxyManagerPanel.secondaryTimestamp;
            }
            State statusColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                statusTargetColor, ComposeInteraction.tween(250, 0, null, 6), null, null, composer2, 48, 12
            );

            float strokePx = (float) RangesKt.coerceAtLeast(MathKt.roundToInt(floatVal), 1);
            float radiusPx = (float) MathKt.roundToInt(6.0F * floatVal);

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                modifier
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier pillModifier = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ProxyManagerPanel.renderModifier(
                            ComposeLayout.widthIn(
                                ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(20.0F)),
                                0.0F,
                                ComposeUnits.dp(110.0F),
                                1
                            ),
                            ProxyManagerPanel.resolveTimestampExtra(bgState),
                            ProxyManagerPanel.resolveTimestampAuxiliary(borderState),
                            strokePx,
                            radiusPx
                        ),
                        interactionSource,
                        null, false, null, null, action, 28
                    ),
                    PointerIcon.Companion.getHand(),
                    false, 2
                ),
                ComposeUnits.dp(7.0F),
                0.0F,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                pillModifier
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Proxy",
                null,
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(7),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(9),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24582,
                48,
                129002
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                resolveActiveBadgeText(activeEntry),
                null,
                ProxyManagerPanel.resolveTimestampExtended(statusColorState),
                null,
                TextUnitKt.getSp(7),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(9),
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24576,
                25008,
                108522
            );
            composer2.endNode();

            Modifier alignedMod = boxScope.align(Modifier.Companion, Alignment.Companion.getTopEnd());
            Object cachedLayout = composer2.rememberedValue();
            Function3 layoutBlock;
            if (cachedLayout == Composer.Companion.getEmpty()) {
                layoutBlock = (measureScope, measurable, constraints) -> ProxyManagerPanel.resolveMeasureResult(
                    (MeasureScope) measureScope, (Measurable) measurable, (Constraints) constraints
                );
                composer2.updateRememberedValue(layoutBlock);
            } else {
                layoutBlock = (Function3) cachedLayout;
            }
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                LayoutModifierKt.layout(alignedMod, layoutBlock)
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                ProxyManagerPanel.canHandleSnakeMessageSecondary(hoveredState),
                null,
                ComposeInteraction.fadeIn(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2),
                ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2),
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    1902349161,
                    true,
                    (Function3) (animatedVisibilityScope, composer, number) -> ProxyManagerPanel.renderContentAlt(
                        activeEntry, strokePx, radiusPx, probeStateHolder,
                        (AnimatedVisibilityScope) animatedVisibilityScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                200064,
                18
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelEntry(
                    action, floatVal, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderPanel(ProxyListViewModel proxyListViewModel, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(592548723);
        int index3 = idx;
        if ((idx & 6) == 0) {
            index3 = idx | (composer2.changedInstance(proxyListViewModel) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index3 |= 48;
        } else if ((idx & 48) == 0) {
            index3 |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index3 & 19) != 18, index3 & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            boolean anyTesting = isAnyProxyTesting(proxyListViewModel);
            Modifier sidebarMod = ComposeGraphics.backgroundDefault(
                modifier,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.35F),
                null,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0),
                sidebarMod
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            Modifier topRowMod = ComposeLayout.paddingLTRB(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(56.0F)),
                ComposeUnits.dp(20.0F),
                0.0F,
                ComposeUnits.dp(12.0F),
                0.0F,
                10
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                topRowMod
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            NebulaUiPrimitives.renderSectionAlt(proxyListViewModel.getObservableList().size(), "proxy", "proxies", composer2, 432, 0);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);

            boolean vmChangedTestAll = composer2.changedInstance(proxyListViewModel);
            KFunction testAllRef = (KFunction) ComposeStateUtils.remember(
                composer2,
                vmChangedTestAll,
                () -> new ProxyManagerPanel.TestAllRef(proxyListViewModel)
            );
            NebulaUiPrimitives.renderSectionAlt("refresh-cw", "Test all proxies", (Function0) testAllRef, null, !anyTesting, false, false, 0.0F, 0.0F, composer2, 54, 488);

            boolean vmChangedAdd = composer2.changedInstance(proxyListViewModel);
            KFunction addRef = (KFunction) ComposeStateUtils.remember(
                composer2,
                vmChangedAdd,
                () -> new ProxyManagerPanel.AddRef(proxyListViewModel)
            );
            NebulaUiPrimitives.renderSection("Add", (Function0) addRef, null, "plus", ButtonStyleVariant.Primary, false, composer2, 27654, 36);
            composer2.endNode();

            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1)
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier listColMod = ComposeLayout.paddingHV(
                ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14),
                ComposeUnits.dp(10.0F),
                ComposeUnits.dp(10.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer2, 6),
                listColMod
            );
            composer2.startReplaceGroup(-944729342);
            for (Object item : proxyListViewModel.getObservableList()) {
                ProxyEntryState entryState = (ProxyEntryState) item;
                composer2.startMovableGroup(-637891072, entryState.getIndex());
                ProxyProbeState probeState = proxyListViewModel.getState(entryState);
                Integer selectedIdx = proxyListViewModel.getIndex();
                boolean selected = selectedIdx != null && entryState.getIndex() == selectedIdx.intValue();
                boolean inUse = proxyListViewModel.getStatePrimary() == entryState;
                boolean itemChanged = composer2.changedInstance(proxyListViewModel) | composer2.changed(entryState);
                Object cachedSelect = composer2.rememberedValue();
                Function0 selectAction;
                if (!itemChanged && cachedSelect != Composer.Companion.getEmpty()) {
                    selectAction = (Function0) cachedSelect;
                } else {
                    selectAction = () -> ProxyManagerPanel.resolveProxy(proxyListViewModel, entryState);
                    composer2.updateRememberedValue(selectAction);
                }
                ProxyManagerPanel.renderPanel(entryState, probeState, selected, inUse, selectAction, composer2, 0);
                composer2.endMovableGroup();
            }
            composer2.endReplaceGroup();
            composer2.endNode();

            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp(2.0F), composer2, 196614, 14);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelEntry(
                    proxyListViewModel, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
