package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookField;
import zip.nebula.client.network.dto.feature.WebhookMessage;
import zip.nebula.client.network.dto.feature.WebhookPlaceholder;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.network.telemetry.WebhookFieldSection;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.screen.settings.webhook.WebhookEditorControlsUi;
import zip.nebula.client.ui.screen.settings.webhook.WebhookEditorFormUi;
import zip.nebula.client.ui.screen.settings.webhook.WebhookEditorTasksAndSlots;
import zip.nebula.client.ui.screen.settings.webhook.WebhookEditorWidgetsUi;
import zip.nebula.client.ui.screen.settings.webhook.WebhookPreviewUi;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class WebhookEditorPanel {
    public static final Regex MATCH_PATTERN = new Regex("^https://(?:\\w+\\.)?discord(?:app)?\\.com/api/(?:v\\d+/)?webhooks/\\d+/[\\w-]+$");
    public static final long timestamp = ColorKt.Color(4283389020L);
    public static final List items = CollectionsKt.listOf(
        new Integer[] { 5793266, 5763719, 16705372, 15418782, 15548997, 15429383, 10181046, 1752220 }
    );

    public static final List getItems() {
        return items;
    }

    public static final void renderPanel(String str, Function1 callback, String str2, Modifier modifier, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        WebhookEditorPanelSections.renderPanel(str, callback, str2, modifier, flag, flag2, action, composer2, idx, defaultFlags);
    }

    public static final Unit renderPanel(String str, Function3 content, int idx, Composer composer, int changed) {
        renderPanelExtra(str, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Integer resolveCount(String str) {
        return WebhookEditorTasksAndSlots.parseHexColor(str);
    }

    public static final void renderPanel(RemoteEventType remoteEventType, Function1 callback, Composer composer2, int idx) {
        WebhookEditorWidgetsUi.renderPlaceholderCard(remoteEventType, callback, composer2, idx);
    }

    public static final Unit renderContent(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorPanelComponents.renderContent(webhookEditorState, columnScope, composer, idx);
    }

    public static final Integer resolveCountSecondary(String str) {
        return WebhookEditorTasksAndSlots.parseHexColor(str);
    }

    public static final Unit resolveUiState(MutableState state) {
        state.setValue(Boolean.TRUE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEventType(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState) {
        webhookEditorState.startCreatingWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Function0 action, int index, Composer composer, int changed) {
        renderPanelData(idx, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountAlt(int idx) {
        return idx;
    }

    public static final Unit resolveAccountNameSecondary(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedColorHex(str);
        return Unit.INSTANCE;
    }

    public static final void renderPanelAlt(EventBinding eventBinding, WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        WebhookPreviewUi.renderInspectorDrawer(eventBinding, webhookEditorState, composer2, idx);
    }

    public static final void renderPanelExtra(String str, Function3 content, Composer composer2, int idx) {
        WebhookEditorWidgetsUi.renderSectionCard(str, content, composer2, idx);
    }

    public static final Unit resolveCallback(Function0 action, FocusState focusState) {
        if (focusState.isFocused()) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState, int idx, WebhookField webhookField, boolean flag) {
        return WebhookEditorTasksAndSlots.updateFieldInline(webhookEditorState, idx, webhookField, flag);
    }

    public static final Unit renderContent(List list, Function1 callback, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorWidgetsUi.renderPlaceholdersColumn(list, callback, columnScope, composer, idx);
    }

    public static final Unit resolveHandler(Function1 callback, WebhookPlaceholder webhookPlaceholder) {
        callback.invoke(webhookPlaceholder.getKey());
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(Function0 action, Function0 action2, RowScope rowScope, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderDeleteDialogButtons(action, action2, rowScope, composer, idx);
    }

    public static final Unit renderContent(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderTimestampToggle(webhookEditorState, composer, idx);
    }

    public static final void renderPanelSecondary(String str, Function1 callback, Composer composer2, int idx) {
        WebhookEditorPanelComponents.renderPanelSecondary(str, callback, composer2, idx);
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState, EventBinding eventBinding, MutableState state) {
        webhookEditorState.deleteWebhook(eventBinding);
        state.setValue(Boolean.FALSE);
        return Unit.INSTANCE;
    }

    public static final void renderPanelEntry(String str, Function2 block, Composer composer2, int idx) {
        WebhookEditorWidgetsUi.renderLabeledRow(str, block, composer2, idx);
    }

    public static final Unit renderPanelExtra(RemoteEventType remoteEventType, Function1 callback, int idx, Composer composer, int changed) {
        renderPanel(remoteEventType, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final boolean canHandleUiState(MutableState state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit renderPanel(String str, Function1 callback, String str2, Modifier modifier, boolean flag, boolean flag2, Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanel(str, callback, str2, modifier, flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderPanel(WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        WebhookEditorControlsUi.renderFieldsCard(webhookEditorState, composer2, idx);
    }

    public static final Unit resolveAccountNameAlt(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedFooterText(str);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(RemoteEventType remoteEventType, boolean flag, RowScope rowScope, Composer composer, int idx) {
        return WebhookEditorControlsUi.renderDropdownRowText(remoteEventType, flag, rowScope, composer, idx);
    }

    public static final int resolveCountSecondaryAlt(int idx) {
        return idx;
    }

    public static final Unit renderContentAbove(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorControlsUi.renderContentAboveSection(webhookEditorState, columnScope, composer, idx);
    }

    public static final boolean canHandleSnakeMessage(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit resolveAccountNameFallback(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedThumbnailUrl(str);
        return Unit.INSTANCE;
    }

    public static final boolean canHandleSnakeMessageSecondary(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit renderPanelItem(WebhookEditorState webhookEditorState, int idx, Composer composer, int changed) {
        renderPanel(webhookEditorState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameExtra(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedImageUrl(str);
        return Unit.INSTANCE;
    }

    public static final boolean matchesText(String str) {
        return matchesMatchPattern(str);
    }

    public static final void renderPanelAlt(String str, String str2, Function1 callback, String str3, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        WebhookEditorWidgetsUi.renderLabeledTextField(str, str2, callback, str3, flag, flag2, action, composer2, idx, defaultFlags);
    }

    public static final boolean canHandleSnakeMessageAlt(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final boolean canHandleSnakeMessageFallback(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit renderContentAlt(EventBinding eventBinding, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderBindingPreviewSlot(eventBinding, columnScope, composer, idx);
    }

    public static final Unit renderPanelSecondary(EventBinding eventBinding, WebhookEditorState webhookEditorState, int idx, Composer composer, int changed) {
        renderPanelAlt(eventBinding, webhookEditorState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondaryAlt(WebhookEditorState webhookEditorState, int idx, Composer composer, int changed) {
        renderPanelSecondary(webhookEditorState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameEntry(WebhookEditorState webhookEditorState, EventBinding eventBinding) {
        webhookEditorState.startEditingWebhook(eventBinding);
        return Unit.INSTANCE;
    }

    public static final void renderPanelSecondaryExtra(String str, Function1 callback, Composer composer2, int idx) {
        WebhookEditorWidgetsUi.renderColorSwatches(str, callback, composer2, idx);
    }

    public static final Unit resolveAccountNameSecondary(WebhookEditorState webhookEditorState) {
        webhookEditorState.startCreatingWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameAlt(WebhookEditorState webhookEditorState) {
        webhookEditorState.cancelEditing();
        return Unit.INSTANCE;
    }

    public static final void renderPanel(String str, String str2, Function0 action, Function0 action2, Composer composer2, int idx) {
        WebhookEditorControlsUi.renderConfirmDeleteDialog(str, str2, action, action2, composer2, idx);
    }

    public static final Unit resolveAccountNameAuxiliary(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedTitle(str);
        return Unit.INSTANCE;
    }

    public static final void renderPanelAlt(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, Composer composer, int idx) {
        renderPanelSecondary(eventBinding, flag, action, action2, composer, idx);
    }

    public static final Unit renderPanelEntry(String str, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelSecondary(str, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(Function0 action, RowScope rowScope, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderNewWebhookButtonSlot(action, rowScope, composer, idx);
    }

    public static final Unit resolveAccountNameAlt(WebhookEditorState webhookEditorState, int idx, WebhookField webhookField, String str) {
        return WebhookEditorTasksAndSlots.updateFieldName(webhookEditorState, idx, webhookField, str);
    }

    public static final void renderContent(Composer composer2, int idx) {
        WebhookEditorPanelSections.renderContent(composer2, idx);
    }

    public static final Unit resolveAccountNameExtended(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedDescription(str);
        return Unit.INSTANCE;
    }

    public static final Unit removeAccountName(WebhookEditorState webhookEditorState, int idx) {
        return WebhookEditorTasksAndSlots.removeFieldAt(webhookEditorState, idx);
    }

    public static final Unit renderWebhookUrl(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorWidgetsUi.renderDestinationSection(webhookEditorState, columnScope, composer, idx);
    }

    public static final Unit renderContentSecondary(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderDraftPreviewSlot(webhookEditorState, columnScope, composer, idx);
    }

    public static final Unit resolveItems(List list, WebhookEditorState webhookEditorState, LazyListScope lazyListScope) {
        return WebhookEditorTasksAndSlots.populateWebhookLazyList(list, webhookEditorState, lazyListScope);
    }

    public static final Unit resolveAccountNameFallback(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.AUTHOR);
        return Unit.INSTANCE;
    }

    public static final long resolveTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentEntry(WebhookEditorState webhookEditorState, RowScope rowScope, Composer composer, int idx) {
        return WebhookEditorControlsUi.renderEmptyCreateButton(webhookEditorState, rowScope, composer, idx);
    }

    public static final Unit renderPanelAlt(String str, String str2, Function1 callback, String str3, boolean flag, boolean flag2, Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(str, str2, callback, str3, flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderEventType(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer2, int idx) {
        return WebhookEditorControlsUi.renderEventSectionRows(webhookEditorState, columnScope, composer2, idx);
    }

    public static final Unit resolveAccountNameDeferred(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setUsername(str);
        return Unit.INSTANCE;
    }

    public static final void renderPanelData(int idx, Function0 action, Composer composer2, int changed) {
        WebhookEditorControlsUi.renderToolbarHeader(idx, action, composer2, changed);
    }

    public static final Unit resolveAccountNameExtra(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.DESCRIPTION);
        return Unit.INSTANCE;
    }

    public static final void renderPanelSecondary(WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        WebhookEditorFormUi.renderEditorDrawer(webhookEditorState, composer2, idx);
    }

    public static final Unit resolveAccountNamePending(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setWebhookUrl(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameCached(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setContent(str);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentItem(String str, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderDialogBodyText(str, columnScope, composer, idx);
    }

    public static final Unit renderContent(List list, String str, Function1 callback, MutableState state, ColumnScope columnScope, Composer composer2, int idx) {
        return WebhookEditorControlsUi.renderEventDropdownItems(list, str, callback, state, columnScope, composer2, idx);
    }

    public static final Unit resolveHandlerAlt(Function1 callback, int idx) {
        callback.invoke(WebhookEditorTasksAndSlots.formatHexColor(Integer.valueOf(idx)));
        return Unit.INSTANCE;
    }

    public static final void renderPanelState(WebhookMessage webhookMessage, Map map, Composer composer2, int idx) {
        WebhookPreviewUi.renderMessagePreview(webhookMessage, map, composer2, idx);
    }

    public static final Unit resolveAccountNameAuxiliary(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.CONTENT);
        return Unit.INSTANCE;
    }

    public static final String resolveText(Integer intVal) {
        return WebhookEditorTasksAndSlots.formatHexColor(intVal);
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        state.setValue(Boolean.FALSE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameExtended(WebhookEditorState webhookEditorState) {
        webhookEditorState.sendTestWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameDeferred(WebhookEditorState webhookEditorState) {
        return WebhookEditorTasksAndSlots.appendBlankField(webhookEditorState);
    }

    public static final WebhookEditorState renderPanel(Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.rememberEditorState(composer);
    }

    public static final Unit renderContentSecondary(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderShowScreenshotToggle(webhookEditorState, composer, idx);
    }

    public static final Unit resolveAccountNameLatest(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedAuthorName(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback, RemoteEventType remoteEventType, MutableState state) {
        callback.invoke(remoteEventType.getId());
        state.setValue(Boolean.FALSE);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelItem(String str, Function2 block, int idx, Composer composer, int changed) {
        renderPanelEntry(str, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderEnabledToggle(webhookEditorState, composer, idx);
    }

    public static final Unit renderPanelSecondaryAlt(String str, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelSecondaryExtra(str, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNamePending(WebhookEditorState webhookEditorState) {
        webhookEditorState.cancelEditing();
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameSecondary(WebhookEditorState webhookEditorState, int idx, WebhookField webhookField, String str) {
        return WebhookEditorTasksAndSlots.updateFieldValue(webhookEditorState, idx, webhookField, str);
    }

    public static final Unit resolveAccountNameCached(WebhookEditorState webhookEditorState) {
        webhookEditorState.setSelectedWebhookId(null);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
        renderPanelSecondary(eventBinding, flag, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final boolean canHandleUiStateSecondary(MutableState state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit resolveAccountNameLatest(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.TITLE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state) {
        state.setValue(Boolean.valueOf(!canHandleUiState(state)));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentFallback(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderColorSwatchSlot(webhookEditorState, composer, idx);
    }

    public static final Unit resolveAccountNamePrevious(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.FOOTER);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, String str2, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
        renderPanel(str, str2, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final boolean matchesMatchPattern(String str) {
        return MATCH_PATTERN.matches(StringsKt.trim(str).toString());
    }

    public static final Unit resolveAccountNamePrevious(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setAvatarUrl(str);
        return Unit.INSTANCE;
    }

    public static final boolean canHandleSnakeMessageExtra(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit resolveCallbackAlt(Function0 action, boolean flag) {
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondaryAlt(EventBinding eventBinding, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorControlsUi.renderInspectorUrlText(eventBinding, columnScope, composer, idx);
    }

    public static final Unit renderContentData(WebhookEditorState webhookEditorState, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        return WebhookEditorWidgetsUi.renderSideDrawerContainer(webhookEditorState, animatedVisibilityScope, composer, idx);
    }

    public static final Unit resolveSnakeMessage(State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(KotlinReflectBridge.unboxFloat(state.getValue()));
        return Unit.INSTANCE;
    }

    public static final String resolveText() {
        return WebhookEditorTasksAndSlots.readCurrentPlayerName();
    }

    public static final Map resolveEntries(String str) {
        return WebhookEditorTasksAndSlots.buildSamplePayloadForEvent(str);
    }

    public static final Unit renderPanelData(WebhookMessage webhookMessage, Map map, int idx, Composer composer, int changed) {
        renderPanelState(webhookMessage, map, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderTitle(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer2, int idx) {
        return WebhookEditorFormUi.renderEmbedFieldsSection(webhookEditorState, columnScope, composer2, idx);
    }

    public static final Unit resolveAccountNameNext(WebhookEditorState webhookEditorState) {
        webhookEditorState.saveWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateFallback(MutableState state) {
        state.setValue(Boolean.FALSE);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        return WebhookEditorTasksAndSlots.renderEventTypeDropdownSlot(webhookEditorState, composer, idx);
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameSecondaryExtra(WebhookEditorState webhookEditorState, EventBinding eventBinding) {
        webhookEditorState.duplicateWebhook(eventBinding);
        return Unit.INSTANCE;
    }

    public static final String resolveTextSecondary(Integer intVal) {
        return WebhookEditorTasksAndSlots.formatHexColor(intVal);
    }

    public static final Unit renderWebhook(int idx, RowScope rowScope, Composer composer, int changed) {
        return WebhookEditorTasksAndSlots.renderWebhookCountBadgeSlot(idx, rowScope, composer, changed);
    }

    public static final long resolveTimestampSecondary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final String resolveTextSecondary() {
        return WebhookEditorTasksAndSlots.readCurrentPlayerName();
    }

    public static final Unit resolveAccountNameNext(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.insertPlaceholder(str);
        return Unit.INSTANCE;
    }

    public static final void renderPanelSecondary(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, Composer composer2, int idx) {
        WebhookEditorPanelSections.renderPanelSecondary(eventBinding, flag, action, action2, composer2, idx);
    }

    public static final long resolveTimestampAlt(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final class AltActionCallback implements Function0 {
        public final WebhookEditorState accountName;
        public final EventBinding eventBinding;

        public AltActionCallback(WebhookEditorState accountName2, EventBinding eventBinding2) {
            this.accountName = accountName2;
            this.eventBinding = eventBinding2;
        }

        public final void updateAccountName() {
            this.accountName.toggleWebhookEnabled(this.eventBinding);
        }

        @Override
        public Object invoke() {
            this.updateAccountName();
            return Unit.INSTANCE;
        }
    }

    public static final class AuxiliaryActionCallback implements Function0 {
        public final WebhookEditorState accountName;
        public final EventBinding eventBinding;

        public AuxiliaryActionCallback(WebhookEditorState accountName2, EventBinding eventBinding2) {
            this.accountName = accountName2;
            this.eventBinding = eventBinding2;
        }

        public final void updateAccountName() {
            this.accountName.setSelectedWebhookId(this.eventBinding.getId());
        }

        @Override
        public Object invoke() {
            this.updateAccountName();
            return Unit.INSTANCE;
        }
    }
}
