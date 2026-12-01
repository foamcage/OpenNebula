package zip.nebula.client.ui.screen.settings;

import androidx.compose.runtime.MutableState;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookEmbed;
import zip.nebula.client.network.dto.feature.WebhookMessage;
import zip.nebula.client.network.http.WebhookRateLimitClient;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.network.telemetry.RemoteEventStore;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.network.telemetry.WebhookFieldSection;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class WebhookEditorState {
   public final MutableState webhooksState = ComposeStateUtils.mutableStateOf(RemoteEventStore.INSTANCE.getRules());
   public final MutableState selectedWebhookIdState = ComposeStateUtils.mutableStateOf(null);
   public final MutableState editingState = ComposeStateUtils.mutableStateOf(false);
   public final MutableState creatingNewState = ComposeStateUtils.mutableStateOf(false);
   public String editingWebhookId;
   public final MutableState enabledState = ComposeStateUtils.mutableStateOf(true);
   public final MutableState eventTypeState = ComposeStateUtils.mutableStateOf("");
   public final MutableState webhookUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState contentState = ComposeStateUtils.mutableStateOf("");
   public final MutableState avatarUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState usernameState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedTitleState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedDescriptionState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedColorHexState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedTimestampState = ComposeStateUtils.mutableStateOf(false);
   public final MutableState embedAuthorNameState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedAuthorIconUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedAuthorUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedFooterTextState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedFooterIconUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedImageUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedThumbnailUrlState = ComposeStateUtils.mutableStateOf("");
   public final MutableState embedShowScreenshotState = ComposeStateUtils.mutableStateOf(false);
   public final MutableState embedFieldsState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
   public final MutableState focusedPlaceholderTargetState = ComposeStateUtils.mutableStateOf(WebhookFieldSection.NONE);
   public final MutableState validationErrorState = ComposeStateUtils.mutableStateOf(null);

   public final WebhookFieldSection getFocusedPlaceholderTarget() {
      androidx.compose.runtime.State focusedPlaceholderTargetState2 = this.focusedPlaceholderTargetState;
      return (WebhookFieldSection)focusedPlaceholderTargetState2.getValue();
   }

   public final String getSelectedWebhookId() {
      androidx.compose.runtime.State selectedWebhookIdState2 = this.selectedWebhookIdState;
      return (String)selectedWebhookIdState2.getValue();
   }

   public final void startEditingWebhook(EventBinding eventBinding) {
      this.editingWebhookId = eventBinding.getId();
      this.setCreatingNew(false);
      this.setEditing(true);
      this.setEnabled(eventBinding.isEnabled());
      this.setEventType(eventBinding.getEventType());
      this.setWebhookUrl(eventBinding.getWebhookUrl());
      WebhookMessage message = eventBinding.getMessage();
      this.setContent(message.getContent());
      this.setAvatarUrl(message.getUsername());
      this.setUsername(message.getAvatarUrl());
      WebhookEmbed embed = message.getEmbed();
      if (embed == null) {
         embed = new WebhookEmbed(null, null, null, null, false, null, null, null, null, null, null, null, false, null, 16383, null);
      }

      WebhookEmbed webhookEmbed = embed;
      this.setEmbedTitle(webhookEmbed.getTitle());
      this.setEmbedDescription(webhookEmbed.getDescription());
      this.setEmbedUrl(webhookEmbed.getUrl());
      this.setEmbedColorHex(WebhookEditorPanel.resolveText(webhookEmbed.getColor()));
      this.setEmbedTimestampEnabled(webhookEmbed.isTimestamp());
      this.setEmbedAuthorName(webhookEmbed.getAuthorName());
      this.setEmbedAuthorIconUrl(webhookEmbed.getAuthorUrl());
      this.setEmbedAuthorUrl(webhookEmbed.getAuthorIconUrl());
      this.setEmbedFooterText(webhookEmbed.getFooterText());
      this.setEmbedFooterIconUrl(webhookEmbed.getFooterIconUrl());
      this.setEmbedImageUrl(webhookEmbed.getImageUrl());
      this.setEmbedThumbnailUrl(webhookEmbed.getThumbnailUrl());
      this.setEmbedShowScreenshot(webhookEmbed.isShowScreenshot());
      this.setEmbedFields(webhookEmbed.getFields());
      this.setFocusedPlaceholderTarget(WebhookFieldSection.NONE);
      this.setValidationError(null);
   }

   public final void setEmbedAuthorUrl(String str) {
      MutableState embedAuthorUrlState2 = this.embedAuthorUrlState;
      embedAuthorUrlState2.setValue(str);
   }

   public final void setEnabled(boolean flag) {
      MutableState enabledState2 = this.enabledState;
      Boolean boolVal = flag;
      enabledState2.setValue(boolVal);
   }

   public final void deleteWebhook(EventBinding eventBinding) {
      RemoteEventStore.INSTANCE.removeRule(eventBinding.getId());
      if (Objects.equals(this.getSelectedWebhookId(), eventBinding.getId())) {
         this.setSelectedWebhookId(null);
      }

      this.refreshWebhooks();
   }

   public final String getValidationError() {
      androidx.compose.runtime.State validationErrorState2 = this.validationErrorState;
      return (String)validationErrorState2.getValue();
   }

   public final String getEmbedAuthorIconUrl() {
      androidx.compose.runtime.State embedAuthorIconUrlState2 = this.embedAuthorIconUrlState;
      return (String)embedAuthorIconUrlState2.getValue();
   }

   public final void sendTestWebhook() {
      this.setValidationError(null);
      if (!WebhookEditorPanel.matchesText(this.getWebhookUrl())) {
         this.setValidationError("Enter a valid Discord webhook URL");
      } else {
         Map map;
         label14: {
            RemoteEventType remoteEventType = RemoteEventRegistry.INSTANCE.findById(this.getEventType());
            if (remoteEventType != null) {
               map = remoteEventType.buildSamplePayload(WebhookEditorPanel.resolveTextSecondary());
               if (map != null) {
                  break label14;
               }
            }

            Pair[] pairs = new Pair[]{TuplesKt.to("accountName", WebhookEditorPanel.resolveTextSecondary()), TuplesKt.to("eventType", this.getEventType())};
            map = MapsKt.mapOf(pairs);
         }

         Map map2 = map;
         EventBinding eventBinding = new EventBinding("test", true, this.getEventType(), StringsKt.trim(this.getWebhookUrl()).toString(), this.buildWebhookMessage());
         WebhookRateLimitClient.INSTANCE.enqueueWebhookPayload(eventBinding, map2, true);
      }
   }

   public final void setEmbedUrl(String str) {
      MutableState embedUrlState2 = this.embedUrlState;
      embedUrlState2.setValue(str);
   }

   public final void setEmbedImageUrl(String str) {
      MutableState embedImageUrlState2 = this.embedImageUrlState;
      embedImageUrlState2.setValue(str);
   }

   public final void duplicateWebhook(EventBinding eventBinding) {
      EventBinding eventBinding2 = EventBinding.copyWithDefaults(eventBinding, java.util.UUID.randomUUID().toString(), false, null, null, null, 30, null);
      RemoteEventStore.INSTANCE.addRule(eventBinding2);
      this.refreshWebhooks();
      this.setSelectedWebhookId(eventBinding2.getId());
   }

   public final EventBinding getSelectedWebhook() {
      Iterable webhooks = this.getWebhooks();
      Iterator it = webhooks.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            EventBinding eventBinding = (EventBinding)item;
            if (!Objects.equals(eventBinding.getId(), this.getSelectedWebhookId())) {
               continue;
            }

            obj = item;
            break;
         }

      return (EventBinding)obj;
   }

   public final void insertPlaceholder(String str) {
      String text = "{" + str + "}";
      switch (this.getFocusedPlaceholderTarget()) {
         case CONTENT:
            this.setContent(this.getContent() + text);
            break;
         case TITLE:
            this.setEmbedTitle(this.getEmbedTitle() + text);
            break;
         case FOOTER:
            this.setEmbedFooterText(this.getEmbedFooterText() + text);
            break;
         case AUTHOR:
            this.setEmbedAuthorName(this.getEmbedAuthorName() + text);
            break;
         case DESCRIPTION:
         case NONE:
            this.setEmbedDescription(this.getEmbedDescription() + text);
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   public final void setEmbedFields(List list) {
      MutableState embedFieldsState2 = this.embedFieldsState;
      embedFieldsState2.setValue(list);
   }

   public final void setEmbedFooterText(String str) {
      MutableState embedFooterTextState2 = this.embedFooterTextState;
      embedFooterTextState2.setValue(str);
   }

   public final String getEmbedFooterIconUrl() {
      androidx.compose.runtime.State embedFooterIconUrlState2 = this.embedFooterIconUrlState;
      return (String)embedFooterIconUrlState2.getValue();
   }

   public final String getEmbedFooterText() {
      androidx.compose.runtime.State embedFooterTextState2 = this.embedFooterTextState;
      return (String)embedFooterTextState2.getValue();
   }

   public final String getEmbedAuthorUrl() {
      androidx.compose.runtime.State embedAuthorUrlState2 = this.embedAuthorUrlState;
      return (String)embedAuthorUrlState2.getValue();
   }

   public final boolean saveWebhook() {
      this.setValidationError(null);
      if (StringsKt.isBlank(this.getEventType())) {
         this.setValidationError("Select an event type");
         return false;
      } else if (!WebhookEditorPanel.matchesText(this.getWebhookUrl())) {
         this.setValidationError("Enter a valid Discord webhook URL");
         return false;
      } else {
         WebhookMessage webhookMessage = this.buildWebhookMessage();
         if (StringsKt.isBlank(this.getContent())) {
            WebhookEmbed embed = webhookMessage.getEmbed();
            if (!(embed != null) || (!embed.isEmbedReady())) {
               this.setValidationError("Add some content or embed text");
               return false;
            }
         }

         EventBinding eventBinding = null;
         String editingWebhookId2 = this.editingWebhookId;
         if (this.editingWebhookId == null) {
            editingWebhookId2 = java.util.UUID.randomUUID().toString();
         }

         eventBinding = new EventBinding(
            editingWebhookId2, this.isEnabled(), this.getEventType(), StringsKt.trim(this.getWebhookUrl()).toString(), webhookMessage
         );
         EventBinding eventBinding2 = eventBinding;
         RemoteEventStore.INSTANCE.upsertRule(eventBinding2);
         this.refreshWebhooks();
         this.setEditing(false);
         this.setCreatingNew(false);
         this.setSelectedWebhookId(eventBinding2.getId());
         return true;
      }
   }

   public final String getEmbedTitle() {
      androidx.compose.runtime.State embedTitleState2 = this.embedTitleState;
      return (String)embedTitleState2.getValue();
   }

   public final WebhookMessage buildWebhookMessage() {
      return new WebhookMessage(
         this.getContent(),
         this.getAvatarUrl(),
         this.getUsername(),
         new WebhookEmbed(
            this.getEmbedTitle(),
            this.getEmbedDescription(),
            this.getEmbedUrl(),
            WebhookEditorPanel.resolveCount(this.getEmbedColorHex()),
            this.isEmbedTimestampEnabled(),
            this.getEmbedAuthorName(),
            this.getEmbedAuthorIconUrl(),
            this.getEmbedAuthorUrl(),
            this.getEmbedFooterText(),
            this.getEmbedFooterIconUrl(),
            this.getEmbedImageUrl(),
            this.getEmbedThumbnailUrl(),
            this.isEmbedShowScreenshot(),
            this.getEmbedFields()
         )
      );
   }

   public final List getEmbedFields() {
      androidx.compose.runtime.State embedFieldsState2 = this.embedFieldsState;
      return (List)embedFieldsState2.getValue();
   }

   public final void setSelectedWebhookId(String str) {
      MutableState selectedWebhookIdState2 = this.selectedWebhookIdState;
      selectedWebhookIdState2.setValue(str);
   }

   public final void startCreatingWebhook() {
      RemoteEventType remoteEventType;
      String str;
      label19: {
         remoteEventType = (RemoteEventType)CollectionsKt.firstOrNull(RemoteEventRegistry.INSTANCE.getAllSorted());
         this.editingWebhookId = null;
         this.setCreatingNew(true);
         this.setEditing(true);
         this.setEnabled(true);
         if (remoteEventType != null) {
            str = remoteEventType.getId();
            if (str != null) {
               break label19;
            }
         }

         str = "";
      }

      label14: {
         this.setEventType(str);
         this.setWebhookUrl("");
         this.setContent("");
         this.setAvatarUrl("");
         this.setUsername("");
         if (remoteEventType != null) {
            str = remoteEventType.getDisplayName();
            if (str != null) {
               break label14;
            }
         }

         str = "";
      }

      this.setEmbedTitle(str);
      this.setEmbedDescription("Triggered by {accountName}");
      this.setEmbedUrl("");
      this.setEmbedColorHex(WebhookEditorPanel.resolveText((Integer)CollectionsKt.first(WebhookEditorPanel.getItems())));
      this.setEmbedTimestampEnabled(true);
      this.setEmbedAuthorName("");
      this.setEmbedAuthorIconUrl("");
      this.setEmbedAuthorUrl("");
      this.setEmbedFooterText("Nebula");
      this.setEmbedFooterIconUrl("");
      this.setEmbedImageUrl("");
      this.setEmbedThumbnailUrl("");
      this.setEmbedShowScreenshot(false);
      this.setEmbedFields(CollectionsKt.emptyList());
      this.setFocusedPlaceholderTarget(WebhookFieldSection.NONE);
      this.setValidationError(null);
      this.setSelectedWebhookId(null);
   }

   public final String getEventType() {
      androidx.compose.runtime.State eventTypeState2 = this.eventTypeState;
      return (String)eventTypeState2.getValue();
   }

   public final void refreshWebhooks() {
      this.setWebhooks(RemoteEventStore.INSTANCE.getRules());
      if (this.getSelectedWebhookId() != null) {
         Iterable webhooks = this.getWebhooks();
         boolean flag;
         if (webhooks instanceof Collection && ((Collection)webhooks).isEmpty()) {
            flag = true;
         } else {
            Iterator it = webhooks.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               EventBinding eventBinding = (EventBinding)obj;
               if (Objects.equals(eventBinding.getId(), this.getSelectedWebhookId())) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            this.setSelectedWebhookId(null);
         }
      }
   }

   public final List getWebhooks() {
      androidx.compose.runtime.State webhooksState2 = this.webhooksState;
      return (List)webhooksState2.getValue();
   }

   public final String getEmbedDescription() {
      androidx.compose.runtime.State embedDescriptionState2 = this.embedDescriptionState;
      return (String)embedDescriptionState2.getValue();
   }

   public final void setContent(String str) {
      MutableState contentState2 = this.contentState;
      contentState2.setValue(str);
   }

   public final void setEmbedAuthorIconUrl(String str) {
      MutableState embedAuthorIconUrlState2 = this.embedAuthorIconUrlState;
      embedAuthorIconUrlState2.setValue(str);
   }

   public final void setEventType(String str) {
      MutableState eventTypeState2 = this.eventTypeState;
      eventTypeState2.setValue(str);
   }

   public final boolean isCreatingNew() {
      androidx.compose.runtime.State creatingNewState2 = this.creatingNewState;
      return (Boolean)creatingNewState2.getValue();
   }

   public final void toggleWebhookEnabled(EventBinding eventBinding) {
      RemoteEventStore.INSTANCE.setRuleEnabled(eventBinding.getId(), !eventBinding.isEnabled());
      this.refreshWebhooks();
   }

   public final void cancelEditing() {
      this.setEditing(false);
      this.setCreatingNew(false);
      this.setValidationError(null);
      this.setSelectedWebhookId(this.editingWebhookId);
   }

   public final void setWebhookUrl(String str) {
      MutableState webhookUrlState2 = this.webhookUrlState;
      webhookUrlState2.setValue(str);
   }

   public final String getEmbedUrl() {
      androidx.compose.runtime.State embedUrlState2 = this.embedUrlState;
      return (String)embedUrlState2.getValue();
   }

   public final void setCreatingNew(boolean flag) {
      MutableState creatingNewState2 = this.creatingNewState;
      Boolean boolVal = flag;
      creatingNewState2.setValue(boolVal);
   }

   public final String getEmbedAuthorName() {
      androidx.compose.runtime.State embedAuthorNameState2 = this.embedAuthorNameState;
      return (String)embedAuthorNameState2.getValue();
   }

   public final void setValidationError(String str) {
      MutableState validationErrorState2 = this.validationErrorState;
      validationErrorState2.setValue(str);
   }

   public final boolean isEmbedTimestampEnabled() {
      androidx.compose.runtime.State embedTimestampState2 = this.embedTimestampState;
      return (Boolean)embedTimestampState2.getValue();
   }

   public final void setEmbedDescription(String str) {
      MutableState embedDescriptionState2 = this.embedDescriptionState;
      embedDescriptionState2.setValue(str);
   }

   public final void setUsername(String str) {
      MutableState usernameState2 = this.usernameState;
      usernameState2.setValue(str);
   }

   public final void setEmbedTimestampEnabled(boolean flag) {
      MutableState embedTimestampState2 = this.embedTimestampState;
      Boolean boolVal = flag;
      embedTimestampState2.setValue(boolVal);
   }

   public final boolean isEnabled() {
      androidx.compose.runtime.State enabledState2 = this.enabledState;
      return (Boolean)enabledState2.getValue();
   }

   public final String getWebhookUrl() {
      androidx.compose.runtime.State webhookUrlState2 = this.webhookUrlState;
      return (String)webhookUrlState2.getValue();
   }

   public final void setEmbedAuthorName(String str) {
      MutableState embedAuthorNameState2 = this.embedAuthorNameState;
      embedAuthorNameState2.setValue(str);
   }

   public final String getEmbedImageUrl() {
      androidx.compose.runtime.State embedImageUrlState2 = this.embedImageUrlState;
      return (String)embedImageUrlState2.getValue();
   }

   public final void setEmbedColorHex(String str) {
      MutableState embedColorHexState2 = this.embedColorHexState;
      embedColorHexState2.setValue(str);
   }

   public final String getEmbedColorHex() {
      androidx.compose.runtime.State embedColorHexState2 = this.embedColorHexState;
      return (String)embedColorHexState2.getValue();
   }

   public final String getEmbedThumbnailUrl() {
      androidx.compose.runtime.State embedThumbnailUrlState2 = this.embedThumbnailUrlState;
      return (String)embedThumbnailUrlState2.getValue();
   }

   public final void setEditing(boolean flag) {
      MutableState editingState2 = this.editingState;
      Boolean boolVal = flag;
      editingState2.setValue(boolVal);
   }

   public final String getAvatarUrl() {
      androidx.compose.runtime.State avatarUrlState2 = this.avatarUrlState;
      return (String)avatarUrlState2.getValue();
   }

   public final void setEmbedShowScreenshot(boolean flag) {
      MutableState embedShowScreenshotState2 = this.embedShowScreenshotState;
      Boolean boolVal = flag;
      embedShowScreenshotState2.setValue(boolVal);
   }

   public final void setAvatarUrl(String str) {
      MutableState avatarUrlState2 = this.avatarUrlState;
      avatarUrlState2.setValue(str);
   }

   private void setWebhooks(List list) {
      MutableState webhooksState2 = this.webhooksState;
      webhooksState2.setValue(list);
   }

   public final void setEmbedThumbnailUrl(String str) {
      MutableState embedThumbnailUrlState2 = this.embedThumbnailUrlState;
      embedThumbnailUrlState2.setValue(str);
   }

   public final void setEmbedTitle(String str) {
      MutableState embedTitleState2 = this.embedTitleState;
      embedTitleState2.setValue(str);
   }

   public final boolean isEmbedShowScreenshot() {
      androidx.compose.runtime.State embedShowScreenshotState2 = this.embedShowScreenshotState;
      return (Boolean)embedShowScreenshotState2.getValue();
   }

   public final void setEmbedFooterIconUrl(String str) {
      MutableState embedFooterIconUrlState2 = this.embedFooterIconUrlState;
      embedFooterIconUrlState2.setValue(str);
   }

   public final String getUsername() {
      androidx.compose.runtime.State usernameState2 = this.usernameState;
      return (String)usernameState2.getValue();
   }

   public final void setFocusedPlaceholderTarget(WebhookFieldSection webhookFieldSection) {
      MutableState focusedPlaceholderTargetState2 = this.focusedPlaceholderTargetState;
      focusedPlaceholderTargetState2.setValue(webhookFieldSection);
   }

   public final String getContent() {
      androidx.compose.runtime.State contentState2 = this.contentState;
      return (String)contentState2.getValue();
   }

   public final boolean isEditing() {
      androidx.compose.runtime.State editingState2 = this.editingState;
      return (Boolean)editingState2.getValue();
   }

   
}
