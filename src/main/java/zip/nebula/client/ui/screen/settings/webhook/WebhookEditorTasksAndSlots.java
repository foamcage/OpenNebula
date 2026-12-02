package zip.nebula.client.ui.screen.settings.webhook;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookField;
import zip.nebula.client.network.dto.feature.WebhookMessage;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.WebhookEditorPanel;
import zip.nebula.client.ui.screen.settings.WebhookEditorState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class WebhookEditorTasksAndSlots {

    private WebhookEditorTasksAndSlots() {
    }

    public static Integer parseHexColor(String str) {
        String trimmed = StringsKt.removePrefix(StringsKt.trim(str).toString(), "#");
        return trimmed.length() != 6 ? null : StringsKt.toIntOrNull(trimmed, 16);
    }

    public static String formatHexColor(Integer intVal) {
        return intVal != null ? String.format("#%06X", Integer.valueOf(intVal.intValue() & 0xFFFFFF)) : "";
    }

    public static String readCurrentPlayerName() {
        try {
            return MinecraftAccessor.getInstance().getUser().getName();
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to read current player name for webhook sample payload", ex);
            return "Player";
        }
    }

    public static Map buildSamplePayloadForEvent(String eventTypeId) {
        RemoteEventType remoteEventType = RemoteEventRegistry.INSTANCE.findById(eventTypeId);
        if (remoteEventType != null) {
            Map map = remoteEventType.buildSamplePayload(readCurrentPlayerName());
            if (map != null) {
                return map;
            }
        }
        return MapsKt.mapOf(new Pair[] {
            TuplesKt.to("accountName", readCurrentPlayerName()),
            TuplesKt.to("eventType", RemoteEventRegistry.INSTANCE.getDisplayName(eventTypeId))
        });
    }

    public static WebhookEditorState rememberEditorState(Composer composer) {
        WebhookEditorState state = (WebhookEditorState) ComposeStateUtils.remember(composer, WebhookEditorState::new);
        boolean changed = composer.changedInstance(state);
        Function2 effect = (Function2) ComposeStateUtils.remember(composer, changed, () -> new RefreshPollTask(state, null));
        EffectsKt.LaunchedEffect(Unit.INSTANCE, effect, composer, 6);
        return state;
    }

    public static Unit populateWebhookLazyList(List list, WebhookEditorState webhookEditorState, LazyListScope lazyListScope) {
        Function1 keySelector = eventBinding -> ((EventBinding) eventBinding).getId();
        lazyListScope.items(
            list.size(),
            new ItemKeyCallback(keySelector, list),
            new ItemContentTypeCallback(NullContentTypeCallback.INSTANCE, list),
            (Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new LazyWebhookSlotCallback(list, webhookEditorState))
        );
        return Unit.INSTANCE;
    }

    public static Unit updateFieldInline(WebhookEditorState state, int idx, WebhookField field, boolean inline) {
        List list = CollectionsKt.toMutableList(state.getEmbedFields());
        list.set(idx, WebhookField.copyWithDefaults(field, null, null, inline, 3, null));
        state.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static Unit updateFieldName(WebhookEditorState state, int idx, WebhookField field, String name) {
        List list = CollectionsKt.toMutableList(state.getEmbedFields());
        list.set(idx, WebhookField.copyWithDefaults(field, name, null, false, 6, null));
        state.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static Unit updateFieldValue(WebhookEditorState state, int idx, WebhookField field, String value) {
        List list = CollectionsKt.toMutableList(state.getEmbedFields());
        list.set(idx, WebhookField.copyWithDefaults(field, null, value, false, 5, null));
        state.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static Unit removeFieldAt(WebhookEditorState state, int idx) {
        List list = CollectionsKt.toMutableList(state.getEmbedFields());
        list.remove(idx);
        state.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static Unit appendBlankField(WebhookEditorState state) {
        state.setEmbedFields(CollectionsKt.plus(state.getEmbedFields(), new WebhookField(null, null, false, 7, null)));
        return Unit.INSTANCE;
    }

    public static Unit renderDeleteDialogButtons(Function0 onCancel, Function0 onDelete, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            NebulaUiPrimitives.renderSection("Cancel", onCancel, null, null, ButtonStyleVariant.Ghost, false, composer, 24582, 44);
            NebulaUiPrimitives.renderSection("Delete", onDelete, null, "trash-2", ButtonStyleVariant.Danger, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderTimestampToggle(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean enabled = webhookEditorState.isEmbedTimestampEnabled();
            boolean changed = composer.changedInstance(webhookEditorState);
            Function1 cb = (Function1) ComposeStateUtils.remember(
                composer, changed, () -> (Function1) (boolVal -> {
                    webhookEditorState.setEmbedTimestampEnabled(((Boolean) boolVal).booleanValue());
                    return Unit.INSTANCE;
                })
            );
            NebulaUiPrimitives.renderSection(enabled, cb, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderShowScreenshotToggle(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean showScreenshot = webhookEditorState.isEmbedShowScreenshot();
            boolean changed = composer.changedInstance(webhookEditorState);
            Function1 cb = (Function1) ComposeStateUtils.remember(
                composer, changed, () -> (Function1) (boolVal -> {
                    webhookEditorState.setEmbedShowScreenshot(((Boolean) boolVal).booleanValue());
                    return Unit.INSTANCE;
                })
            );
            NebulaUiPrimitives.renderSection(showScreenshot, cb, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderEnabledToggle(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean enabled = webhookEditorState.isEnabled();
            boolean changed = composer.changedInstance(webhookEditorState);
            Function1 cb = (Function1) ComposeStateUtils.remember(
                composer, changed, () -> (Function1) (boolVal -> {
                    webhookEditorState.setEnabled(((Boolean) boolVal).booleanValue());
                    return Unit.INSTANCE;
                })
            );
            NebulaUiPrimitives.renderSection(enabled, cb, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderColorSwatchSlot(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String embedColorHex = webhookEditorState.getEmbedColorHex();
            boolean changed = composer.changedInstance(webhookEditorState);
            Function1 cb = (Function1) ComposeStateUtils.remember(
                composer, changed, () -> (Function1) (str -> WebhookEditorPanel.resolveAccountNameSecondary(webhookEditorState, (String) str))
            );
            WebhookEditorPanel.renderPanelSecondaryExtra(embedColorHex, cb, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderEventTypeDropdownSlot(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String eventType = webhookEditorState.getEventType();
            boolean changed = composer.changedInstance(webhookEditorState);
            Function1 cb = (Function1) ComposeStateUtils.remember(
                composer, changed, () -> (Function1) (str -> WebhookEditorPanel.resolveAccountName(webhookEditorState, (String) str))
            );
            WebhookEditorPanel.renderPanelSecondary(eventType, cb, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderDialogBodyText(String str, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, ThemeColors.INSTANCE.onSurface(composer, 6), null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderBindingPreviewSlot(EventBinding eventBinding, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            WebhookEditorPanel.renderPanelState(
                eventBinding.getMessage(), buildSamplePayloadForEvent(eventBinding.getEventType()), composer, WebhookMessage.COMPOSE_STABILITY
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderDraftPreviewSlot(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            WebhookEditorPanel.renderPanelState(
                webhookEditorState.buildWebhookMessage(), buildSamplePayloadForEvent(webhookEditorState.getEventType()), composer, WebhookMessage.COMPOSE_STABILITY
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderNewWebhookButtonSlot(Function0 action, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            NebulaUiPrimitives.renderSection("New webhook", action, null, "plus", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderWebhookCountBadgeSlot(int idx, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionAlt(idx, "webhook", null, composer, 48, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class LazyWebhookSlotCallback implements Function4 {
        public final List items;
        public final WebhookEditorState accountName;

        public LazyWebhookSlotCallback(List items2, WebhookEditorState accountName2) {
            this.items = items2;
            this.accountName = accountName2;
        }

        @Composable
        public final void renderCnLazy(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            WebhookEditorControlsUi.renderWebhookLazyItem(this.items, this.accountName, lazyItemScope, idx, composer, changed);
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderCnLazy((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class ItemContentTypeCallback implements Function1 {
        public final Function1 handler;
        public final List items;

        public ItemContentTypeCallback(Function1 handler2, List items2) {
            this.handler = handler2;
            this.items = items2;
        }

        @Override
        public Object invoke(Object obj) {
            return this.handler.invoke(this.items.get(((Number) obj).intValue()));
        }
    }

    public static final class ItemKeyCallback implements Function1 {
        public final Function1 handler;
        public final List items;

        public ItemKeyCallback(Function1 handler2, List items2) {
            this.handler = handler2;
            this.items = items2;
        }

        @Override
        public Object invoke(Object obj) {
            return this.handler.invoke(this.items.get(((Number) obj).intValue()));
        }
    }

    public static final class NullContentTypeCallback implements Function1 {
        public static final NullContentTypeCallback INSTANCE = new NullContentTypeCallback();

        @Override
        public Object invoke(Object obj) {
            return null;
        }
    }

    public static final class RefreshPollTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final WebhookEditorState accountName;

        public RefreshPollTask(WebhookEditorState accountName2, Continuation continuation) {
            super(2, continuation);
            this.accountName = accountName2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> ResultKt.throwOnFailure(obj);
                case 1 -> {
                    ResultKt.throwOnFailure(obj);
                    if (!this.accountName.isEditing()) {
                        this.accountName.refreshWebhooks();
                    }
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                this.label = 1;
                if (DelayKt.delay(500L, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                if (!this.accountName.isEditing()) {
                    this.accountName.refreshWebhooks();
                }
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RefreshPollTask(this.accountName, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((RefreshPollTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
