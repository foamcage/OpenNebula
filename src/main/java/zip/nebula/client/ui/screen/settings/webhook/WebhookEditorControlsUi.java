package zip.nebula.client.ui.screen.settings.webhook;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.WebhookEditorPanel;
import zip.nebula.client.ui.screen.settings.WebhookEditorState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class WebhookEditorControlsUi {
    private WebhookEditorControlsUi() {
    }

    public static void renderFieldsCard(WebhookEditorState state, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1104307980);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(state) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            WebhookEditorPanel.renderPanelExtra(
                "Fields (" + state.getEmbedFields().size() + "/25)",
                ComposableLambdaKt.rememberComposableLambda(
                    -579522253,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContent(
                        state, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelItem(
                    state, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static Unit renderDropdownRowText(RemoteEventType remoteEventType, boolean selected, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            long textColor;
            if (selected) {
                composer.startReplaceGroup(1201792072);
                textColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1201793062);
                textColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                remoteEventType.getDisplayName(), null, textColor, null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderContentAboveSection(WebhookEditorState state, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String content = state.getContent();
            boolean changedCb = composer.changedInstance(state);
            Object cachedCb = composer.rememberedValue();
            Function1 cb;
            if (!changedCb && cachedCb != Composer.Companion.getEmpty()) {
                cb = (Function1) cachedCb;
            } else {
                cb = str -> WebhookEditorPanel.resolveAccountNameCached(state, (String) str);
                composer.updateRememberedValue(cb);
            }
            boolean changedFocus = composer.changedInstance(state);
            Object cachedFocus = composer.rememberedValue();
            Function0 focusAction;
            if (!changedFocus && cachedFocus != Composer.Companion.getEmpty()) {
                focusAction = (Function0) cachedFocus;
            } else {
                focusAction = () -> WebhookEditorPanel.resolveAccountNameAuxiliary(state);
                composer.updateRememberedValue(focusAction);
            }
            WebhookEditorPanel.renderPanelAlt("Content (above embed)", content, cb, "Optional plain message", false, false, focusAction, composer, 27654, 32);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderConfirmDeleteDialog(String title, String body, Function0 onDismiss, Function0 onConfirm, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1714224819);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(title) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(body) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(onDismiss) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onConfirm) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            NebulaUiPrimitives.renderSection(
                title,
                onDismiss,
                null,
                null,
                ComposeUnits.dp(380.0F),
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    672433263,
                    true,
                    (Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentAlt(
                        onDismiss, onConfirm, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    -1583001576,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentItem(
                        body, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                14180352 | (14 & index) | (112 & (index >> 3)),
                44
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(
                    title, body, onDismiss, onConfirm, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static void renderToolbarHeader(int count, Function0 onCreate, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(774335195);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(count) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changedInstance(onCreate) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            NebulaUiPrimitives.renderSectionExtra(
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1222512490,
                    true,
                    (Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderWebhook(
                        count, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    1262551221,
                    true,
                    (Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentExtra(
                        onCreate, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                432,
                1
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(
                    count, onCreate, changed, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static Unit renderEventSectionRows(WebhookEditorState state, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            WebhookEditorPanel.renderPanelEntry(
                "Event Type",
                ComposableLambdaKt.rememberComposableLambda(
                    -1419389897,
                    true,
                    (Function2) (composer, number) -> WebhookEditorPanel.renderContentExtra(state, (Composer) composer, ((Number) number).intValue()),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            WebhookEditorPanel.renderPanelEntry(
                "Enabled",
                ComposableLambdaKt.rememberComposableLambda(
                    1319910240,
                    true,
                    (Function2) (composer, number) -> WebhookEditorPanel.renderContentAlt(state, (Composer) composer, ((Number) number).intValue()),
                    composer2,
                    54
                ),
                composer2,
                54
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderEventDropdownItems(List list, String selectedId, Function1 callback, MutableState menuState, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            for (Object item : list) {
                RemoteEventType remoteEventType = (RemoteEventType) item;
                boolean selected = Objects.equals(remoteEventType.getId(), selectedId);
                boolean matched = composer2.changed(callback) | composer2.changedInstance(remoteEventType);
                Function0 selectAction = (Function0) ComposeStateUtils.remember(
                    composer2,
                    matched,
                    () -> (Function0) (() -> WebhookEditorPanel.resolveHandler(callback, remoteEventType, menuState))
                );
                NebulaDropdownMenu.renderSection(
                    selectAction,
                    null,
                    selected,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                        -61319205,
                        true,
                        (Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentExtra(
                            remoteEventType, selected, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    24576,
                    10
                );
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderInspectorUrlText(EventBinding eventBinding, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String rawUrl = eventBinding.getWebhookUrl();
            String displayUrl = StringsKt.isBlank(rawUrl) ? "(none)" : rawUrl;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                displayUrl, null, ThemeColors.INSTANCE.onSurface(composer, 6), null, TextUnitKt.getSp(11),
                null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(),
                false, 2, 0, null, NebulaTypography.INSTANCE.getMONO_STYLE(), composer, 24576, 24960, 110570
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderEmptyCreateButton(WebhookEditorState state, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            boolean changed = composer.changedInstance(state);
            Object cached = composer.rememberedValue();
            Function0 createAction;
            if (!changed && cached != Composer.Companion.getEmpty()) {
                createAction = (Function0) cached;
            } else {
                createAction = () -> WebhookEditorPanel.resolveAccountNameSecondary(state);
                composer.updateRememberedValue(createAction);
            }
            NebulaUiPrimitives.renderSection("New webhook", createAction, null, "plus", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderWebhookLazyItem(List items, WebhookEditorState accountName, LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer.changed(idx) ? 32 : 16;
        }
        if (composer.shouldExecute((index & 147) != 146, index & 1)) {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
            }
            EventBinding eventBinding = (EventBinding) items.get(idx);
            int index2 = 14 & index;
            composer.startReplaceGroup(831930122);
            boolean selected = Objects.equals(accountName.getSelectedWebhookId(), eventBinding.getId());
            boolean bindingChanged = ((index2 & 112 ^ 48) > 32 && composer.changedInstance(eventBinding)) || (index2 & 48) == 32;
            boolean selectMatched = composer.changedInstance(accountName) | bindingChanged;
            Object cachedSelect = composer.rememberedValue();
            Function0 selectAction;
            if (!selectMatched && cachedSelect != Composer.Companion.getEmpty()) {
                selectAction = (Function0) cachedSelect;
            } else {
                selectAction = new WebhookEditorPanel.AuxiliaryActionCallback(accountName, eventBinding);
                composer.updateRememberedValue(selectAction);
            }
            boolean toggleMatched = composer.changedInstance(accountName)
                | (((index2 & 112 ^ 48) > 32 && composer.changedInstance(eventBinding)) || (index2 & 48) == 32);
            Function0 toggleAction = (Function0) ComposeStateUtils.remember(
                composer,
                toggleMatched,
                () -> new WebhookEditorPanel.AltActionCallback(accountName, eventBinding)
            );
            WebhookEditorPanel.renderPanelAlt(eventBinding, selected, selectAction, toggleAction, composer, EventBinding.count | (14 & (index2 >> 3)));
            composer.endReplaceGroup();
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        } else {
            composer.skipToGroupEnd();
        }
    }
}
