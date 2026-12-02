package zip.nebula.client.ui.screen.settings.proxy;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyEntryState;
import zip.nebula.client.network.proxy.ProxyListViewModel;
import zip.nebula.client.network.proxy.ProxyProtocol;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ProxyEditorCardsUi {
    private ProxyEditorCardsUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderStatusLabel(String str, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1907304233);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, longVal, null, TextUnitKt.getSp(11),
                null, null, null, 0L, null, null, TextUnitKt.getSp(14),
                0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 24576 | (14 & index) | (896 & (index << 3)), 48, 129002
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> ProxyManagerPanel.renderPanelExtra(str, longVal, idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderEmptyAddButton(ProxyListViewModel viewModel, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            boolean changed = composer.changedInstance(viewModel);
            Function0 addAction = (Function0) ComposeStateUtils.remember(
                composer,
                changed,
                () -> (Function0) (() -> {
                    viewModel.processProxy();
                    return Unit.INSTANCE;
                })
            );
            NebulaUiPrimitives.renderSection("Add proxy", addAction, null, "plus", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderNameInput(ProxyEntry proxyEntry, ProxyListViewModel viewModel, ProxyEntryState entryState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean changed = composer.changedInstance(viewModel) | composer.changed(entryState) | composer.changedInstance(proxyEntry);
            Object cached = composer.rememberedValue();
            Function1 cb;
            if (!changed && cached != Composer.Companion.getEmpty()) {
                cb = (Function1) cached;
            } else {
                cb = str -> ProxyManagerPanel.resolveProxy(viewModel, entryState, proxyEntry, (String) str);
                composer.updateRememberedValue(cb);
            }
            NebulaUiPrimitives.renderSection(
                proxyEntry.getName(), cb, ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(280.0F)),
                "Proxy name", null, false, false, null, 0, null, null, null, null, null, composer, 3456, 0, 16368
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderProtocolChips(ProxyEntry proxyEntry, ProxyListViewModel viewModel, ProxyEntryState entryState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Iterable entries = ProxyProtocol.getEntries();
            List chipList = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
            for (Object item : entries) {
                ProxyProtocol protocol = (ProxyProtocol) item;
                chipList.add(new ChipItem(protocol.name(), protocol.name()));
            }
            boolean changed = composer.changedInstance(viewModel) | composer.changed(entryState) | composer.changedInstance(proxyEntry);
            Function1 cb = (Function1) ComposeStateUtils.remember(
                composer,
                changed,
                () -> (Function1) (str -> ProxyManagerPanel.resolveProxySecondary(viewModel, entryState, proxyEntry, (String) str))
            );
            CustomScrollbarContainer.renderSection(chipList, proxyEntry.getType().name(), cb, null, composer, 0, 8);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderConnectionCard(
        ProxyEntry proxyEntry,
        ProxyListViewModel viewModel,
        ProxyEntryState entryState,
        boolean validPort,
        MutableState portState,
        ColumnScope columnScope,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            ProxyManagerPanel.renderPanelExtra(
                "Name",
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1271987387,
                    true,
                    (Function2) (composer, number) -> ProxyManagerPanel.renderContent(
                        proxyEntry, viewModel, entryState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2, 390, 2
            );
            NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer2, 0, 3);
            ProxyManagerPanel.renderPanelExtra(
                "Type",
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1281665156,
                    true,
                    (Function2) (composer, number) -> ProxyManagerPanel.renderContentSecondary(
                        proxyEntry, viewModel, entryState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2, 390, 2
            );
            NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer2, 0, 3);
            ProxyManagerPanel.renderPanelExtra(
                "Address",
                "Host name or IP, and port",
                ComposableLambdaKt.rememberComposableLambda(
                    -1224851715,
                    true,
                    (Function2) (composer, number) -> ProxyManagerPanel.renderContent(
                        proxyEntry, viewModel, entryState, validPort, portState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2, 438, 0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderUsernameInput(ProxyEntry proxyEntry, ProxyListViewModel viewModel, ProxyEntryState entryState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean changed = composer.changedInstance(viewModel) | composer.changed(entryState) | composer.changedInstance(proxyEntry);
            Object cached = composer.rememberedValue();
            Function1 cb;
            if (!changed && cached != Composer.Companion.getEmpty()) {
                cb = (Function1) cached;
            } else {
                cb = str -> ProxyManagerPanel.resolveProxyFallback(viewModel, entryState, proxyEntry, (String) str);
                composer.updateRememberedValue(cb);
            }
            NebulaUiPrimitives.renderSection(
                proxyEntry.getUsername(), cb, ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(280.0F)),
                "None", null, false, false, null, 0, null, null, null, null, null, composer, 3456, 0, 16368
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderAuthCard(
        ProxyEntry proxyEntry,
        ProxyListViewModel viewModel,
        ProxyEntryState entryState,
        MutableState showPassState,
        ColumnScope columnScope,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            ProxyManagerPanel.renderPanelExtra(
                "Username",
                "Leave empty if the proxy doesn't need a login",
                ComposableLambdaKt.rememberComposableLambda(
                    1407074222,
                    true,
                    (Function2) (composer, number) -> ProxyManagerPanel.renderContentAlt(
                        proxyEntry, viewModel, entryState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2, 438, 0
            );
            NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer2, 0, 3);
            ProxyManagerPanel.renderPanelExtra(
                "Password",
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    696672805,
                    true,
                    (Function2) (composer, number) -> ProxyManagerPanel.renderContent(
                        proxyEntry, viewModel, entryState, showPassState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2, 390, 2
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderDeleteDialogActions(
        ProxyListViewModel viewModel,
        ProxyEntryState entryState,
        MutableState dialogState,
        RowScope rowScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object cachedCancel = composer.rememberedValue();
            Function0 cancelAction;
            if (cachedCancel == Composer.Companion.getEmpty()) {
                cancelAction = () -> ProxyManagerPanel.resolveUiStateFallback(dialogState);
                composer.updateRememberedValue(cancelAction);
            } else {
                cancelAction = (Function0) cachedCancel;
            }
            NebulaUiPrimitives.renderSection("Cancel", cancelAction, null, null, ButtonStyleVariant.Ghost, false, composer, 24630, 44);

            boolean deleteChanged = composer.changedInstance(viewModel) | composer.changed(entryState);
            Object cachedDelete = composer.rememberedValue();
            Function0 deleteAction;
            if (!deleteChanged && cachedDelete != Composer.Companion.getEmpty()) {
                deleteAction = (Function0) cachedDelete;
            } else {
                deleteAction = () -> ProxyManagerPanel.resolveProxy(viewModel, entryState, dialogState);
                composer.updateRememberedValue(deleteAction);
            }
            NebulaUiPrimitives.renderSection("Delete", deleteAction, null, "trash-2", ButtonStyleVariant.Danger, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderDeleteDialogBody(ProxyEntry proxyEntry, boolean inUse, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String rawName = proxyEntry.getName();
            String label = StringsKt.isBlank(rawName) ? "Unnamed proxy" : rawName;
            String message = "\"" + label + "\" will be removed."
                + (inUse ? " Connections will go direct until you pick another proxy." : "");
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                message, null, ThemeColors.INSTANCE.onSurface(composer, 6), null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
