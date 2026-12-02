package zip.nebula.client.ui.screen.settings.proxy;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.input.PasswordVisualTransformation;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyEntryState;
import zip.nebula.client.network.proxy.ProxyListViewModel;
import zip.nebula.client.network.proxy.ProxyProbeState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ProxyFormSectionsUi {
    private ProxyFormSectionsUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderLabeledSettingRow(String str, String str2, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(440581388);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                str2 = null;
            }
            Modifier rowModifier = ComposeLayout.paddingHV(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(20.0F),
                ComposeUnits.dp(12.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                rowModifier
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer2, 6),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str,
                null,
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(13),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(17),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24576 | (14 & index),
                48,
                129002
            );
            if (str2 != null) {
                composer2.startReplaceGroup(-1213596456);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str2,
                    null,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F),
                    null,
                    TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null,
                    TextUnitKt.getSp(15),
                    0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2,
                    24576 | (14 & (index >> 3)),
                    48,
                    129002
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1213332708);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            block.invoke(composer2, 14 & (index >> 6));
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final String capturedSub = str2;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelSecondary(
                    str, capturedSub, block, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static Pair resolveProbeTextPair(ProxyProbeState proxyProbeState) {
        if (Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE)) {
            return TuplesKt.to("Not tested", "Run a test to check the proxy is reachable.");
        }
        if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
            return TuplesKt.to("Testing...", "Connecting to 1.1.1.1:80 through the proxy.");
        }
        if (proxyProbeState instanceof ProxyProbeState.Reachable reachable) {
            return TuplesKt.to("Reachable \u00b7 " + reachable.getPing() + " ms", "Connected to 1.1.1.1:80 through the proxy.");
        }
        if (proxyProbeState instanceof ProxyProbeState.Unreachable unreachable) {
            return TuplesKt.to("Unreachable", unreachable.getReason());
        }
        throw new NoWhenBranchMatchedException();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderHealthCard(ProxyProbeState proxyProbeState, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1383689323);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, proxyProbeState, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Pair pair = resolveProbeTextPair(proxyProbeState);
            String title = (String) pair.component1();
            String subtitle = (String) pair.component2();
            long titleColor;
            if (proxyProbeState instanceof ProxyProbeState.Reachable) {
                composer2.startReplaceGroup(1714441057);
                composer2.endReplaceGroup();
                titleColor = ProxyManagerPanel.timestamp;
            } else if (proxyProbeState instanceof ProxyProbeState.Unreachable) {
                composer2.startReplaceGroup(1714443195);
                titleColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else if (Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
                composer2.startReplaceGroup(1714444545);
                composer2.endReplaceGroup();
                titleColor = ProxyManagerPanel.secondaryTimestamp;
            } else {
                if (!Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE)) {
                    composer2.startReplaceGroup(1714439499);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
                composer2.startReplaceGroup(1714446464);
                titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            State colorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                titleColor, null, null, null, composer2, 0, 14
            );
            NebulaUiPrimitives.renderSectionExtra(
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    1621114876,
                    true,
                    (Function3) (columnScope, composer, number) -> ProxyManagerPanel.renderContent(
                        proxyProbeState, action, title, subtitle, colorState,
                        (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48,
                1
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelSecondary(
                    proxyProbeState, action, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderAddressInputs(
        ProxyEntry proxyEntry,
        ProxyListViewModel proxyListViewModel,
        ProxyEntryState proxyEntryState,
        boolean validPort,
        MutableState portState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getTop(), composer, 6),
                Modifier.Companion
            );
            String host = proxyEntry.getHost();
            boolean hostChanged = composer.changedInstance(proxyListViewModel)
                | composer.changed(proxyEntryState)
                | composer.changedInstance(proxyEntry);
            Object cachedHost = composer.rememberedValue();
            Function1 hostCb;
            if (!hostChanged && cachedHost != Composer.Companion.getEmpty()) {
                hostCb = (Function1) cachedHost;
            } else {
                hostCb = str -> ProxyManagerPanel.resolveProxyAlt(proxyListViewModel, proxyEntryState, proxyEntry, (String) str);
                composer.updateRememberedValue(hostCb);
            }
            NebulaUiPrimitives.renderSection(
                host,
                hostCb,
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(196.0F)),
                "127.0.0.1",
                null, false, false, null, 0, null, null, null, null, null,
                composer, 3456, 0, 16368
            );

            String portText = ProxyManagerPanel.resolveTextAlt(portState);
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(
                KeyboardOptions.class,
                "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                0,
                null,
                ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion),
                0, null, null, null, 123, null
            );
            boolean portChanged = composer.changedInstance(proxyListViewModel)
                | composer.changed(proxyEntryState)
                | composer.changedInstance(proxyEntry);
            Object cachedPort = composer.rememberedValue();
            Function1 portCb;
            if (!portChanged && cachedPort != Composer.Companion.getEmpty()) {
                portCb = (Function1) cachedPort;
            } else {
                portCb = str -> ProxyManagerPanel.resolveUiState(portState, proxyListViewModel, proxyEntryState, proxyEntry, (String) str);
                composer.updateRememberedValue(portCb);
            }
            NebulaUiPrimitives.renderSection(
                portText,
                portCb,
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(76.0F)),
                "Port",
                null, false, !validPort, null, 0, keyboardOptions, null, null, null, null,
                composer, 805309824, 0, 15792
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderPasswordInput(
        ProxyEntry proxyEntry,
        ProxyListViewModel proxyListViewModel,
        ProxyEntryState proxyEntryState,
        MutableState showPasswordState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), composer, 54),
                Modifier.Companion
            );
            boolean showing = ProxyManagerPanel.canHandleUiStateSecondary(showPasswordState);
            VisualTransformation visualTransformation = showing
                ? VisualTransformation.Companion.getNone()
                : KotlinReflectBridge.newSynthetic(
                    PasswordVisualTransformation.class,
                    "(CILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                    '\u0000', 1, null
                );
            boolean passChanged = composer.changedInstance(proxyListViewModel)
                | composer.changed(proxyEntryState)
                | composer.changedInstance(proxyEntry);
            Object cachedPass = composer.rememberedValue();
            Function1 passCb;
            if (!passChanged && cachedPass != Composer.Companion.getEmpty()) {
                passCb = (Function1) cachedPass;
            } else {
                passCb = str -> ProxyManagerPanel.resolveProxyExtra(proxyListViewModel, proxyEntryState, proxyEntry, (String) str);
                composer.updateRememberedValue(passCb);
            }
            NebulaUiPrimitives.renderSection(
                proxyEntry.getPassword(),
                passCb,
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(244.0F)),
                "None",
                null, false, false, null, 0, null, visualTransformation, null, null, null,
                composer, 3456, 0, 15344
            );

            String eyeIcon = ProxyManagerPanel.canHandleUiStateSecondary(showPasswordState) ? "eye-off" : "eye";
            String eyeTooltip = ProxyManagerPanel.canHandleUiStateSecondary(showPasswordState) ? "Hide password" : "Show password";
            Object cachedToggle = composer.rememberedValue();
            Function0 toggleAction;
            if (cachedToggle == Composer.Companion.getEmpty()) {
                toggleAction = () -> ProxyManagerPanel.resolveUiState(showPasswordState);
                composer.updateRememberedValue(toggleAction);
            } else {
                toggleAction = (Function0) cachedToggle;
            }
            NebulaUiPrimitives.renderSectionAlt(eyeIcon, eyeTooltip, toggleAction, null, false, false, false, 0.0F, 0.0F, composer, 384, 504);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderHealthCardBody(
        ProxyProbeState proxyProbeState,
        Function0 action,
        String str,
        String str2,
        State state,
        ColumnScope columnScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier rowMod = ComposeLayout.paddingHV(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(20.0F),
                ComposeUnits.dp(14.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer, 54),
                rowMod
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ProxyManagerPanel.renderPanel(proxyProbeState, false, 10, composer, 384, 2);

            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str,
                null,
                ProxyManagerPanel.resolveTimestampFallback(state),
                null,
                TextUnitKt.getSp(13),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(17),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer,
                24576,
                48,
                129002
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str2,
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.8F),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(15),
                ComposeGraphics.textOverflowEllipsis(),
                false, 2, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                24576,
                25008,
                108522
            );
            composer.endNode();

            boolean canTest = !Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE);
            NebulaUiPrimitives.renderSection("Test", action, null, "refresh-cw", null, canTest, composer, 3078, 20);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static String resolveTooltipProbeLabel(ProxyProbeState proxyProbeState) {
        if (Objects.equals(proxyProbeState, ProxyProbeState.Unknown.INSTANCE)
            || Objects.equals(proxyProbeState, ProxyProbeState.Testing.INSTANCE)) {
            return "Testing...";
        }
        if (proxyProbeState instanceof ProxyProbeState.Reachable reachable) {
            return reachable.getPing() + " ms";
        }
        if (proxyProbeState instanceof ProxyProbeState.Unreachable unreachable) {
            return unreachable.getReason();
        }
        throw new NoWhenBranchMatchedException();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderMultiplayerTooltip(
        ProxyEntry proxyEntry,
        float strokePx,
        float radiusPx,
        MutableState probeStateHolder,
        AnimatedVisibilityScope animatedVisibilityScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String probeText = resolveTooltipProbeLabel(ProxyManagerPanel.resolveEntry(probeStateHolder));
            String fullText;
            if (proxyEntry != null) {
                fullText = proxyEntry.getHost() + ":" + proxyEntry.getPort() + " \u00b7 " + proxyEntry.getType().name() + " \u00b7 " + probeText;
            } else {
                fullText = "Connecting directly";
            }
            Modifier tooltipModifier = ComposeLayout.paddingHV(
                ProxyManagerPanel.renderModifier(
                    Modifier.Companion,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer, 6), 0.95F),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.22F),
                    strokePx,
                    radiusPx
                ),
                ComposeUnits.dp(5.0F),
                ComposeUnits.dp(2.0F)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                fullText,
                tooltipModifier,
                ThemeColors.INSTANCE.onSurface(composer, 6),
                null,
                TextUnitKt.getSp(6),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(8),
                0, false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                24576,
                24624,
                112616
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
