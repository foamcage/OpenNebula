package zip.nebula.client.network.http;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonArrayBuilder;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonObjectBuilder;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookEmbed;
import zip.nebula.client.network.dto.feature.WebhookField;
import zip.nebula.client.network.dto.feature.WebhookMessage;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DiscordWebhookFormatter {
   public static final String resolveText(String str, Map map) {
      if (str.length() != 0 && !map.isEmpty()) {
         String text = str;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String)entry.getKey();
            String value = (String)entry.getValue();
            if (KotlinStdlib.containsChar(text, '{', false, 2)) {
               text = text.replace("{" + key + "}", value);
            }
         }

         return text;
      } else {
         return str;
      }
   }

   private static final String resolveTextAlt(String str, int idx) {
      return str.length() <= idx ? str : StringsKt.take(str, idx);
   }

   private static final WebhookField resolveTarget(WebhookField webhookField, Map map) {
      String str = resolveTextAlt(resolveText(webhookField.getName(), map), 256);
      String text = resolveTextAlt(resolveText(webhookField.getValue(), map), 1024);
      if (StringsKt.isBlank(str) && StringsKt.isBlank(text)) {
         return null;
      } else {
         CharSequence text2 = str;
         Object obj;
         if (StringsKt.isBlank(text2)) {
            obj = "\u200b";
         } else {
            obj = text2;
         }

         obj = (String)obj;
         text2 = text;
         Object item;
         if (StringsKt.isBlank(text2)) {
            String text3 = (String)obj;
            item = "\u200b";
            obj = text3;
         } else {
            item = text2;
         }

         item = (String)item;
         boolean isInline = webhookField.isInline();
         String text4 = (String)item;
         String text5 = (String)obj;
         return new WebhookField(text5, text4, isInline);
      }
   }

   public static final JsonObject resolveJsonObject(WebhookMessage webhookMessage, Map map, boolean flag) {
      JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
      String str = resolveTextAlt(resolveText(webhookMessage.getContent(), map), 2000);
      if (!StringsKt.isBlank(str)) {
         JsonElementBuildersKt.put(jsonObjectBuilder, "content", str);
      }

      if (!StringsKt.isBlank(webhookMessage.getUsername())) {
         JsonElementBuildersKt.put(jsonObjectBuilder, "username", resolveTextAlt(resolveText(webhookMessage.getUsername(), map), 80));
      }

      if (!StringsKt.isBlank(webhookMessage.getAvatarUrl())) {
         JsonElementBuildersKt.put(jsonObjectBuilder, "avatar_url", resolveText(webhookMessage.getAvatarUrl(), map));
      }

      WebhookEmbed embed = webhookMessage.getEmbed();
      if (embed != null && embed.isEmbedReady()) {
         JsonElementBuildersKt.putJsonArray(jsonObjectBuilder, "embeds", ((kotlin.jvm.functions.Function1) jsonArrayBuilder -> DiscordWebhookFormatter.resolveTarget(embed, map, flag, (kotlinx.serialization.json.JsonArrayBuilder) jsonArrayBuilder)));
      }

      return jsonObjectBuilder.build();
   }

   private static final JsonObject resolveJsonObjectAlt(WebhookEmbed webhookEmbed, Map map, boolean flag) {
      JsonObjectBuilder jsonObjectBuilder2 = new JsonObjectBuilder();
      String str = resolveTextAlt(resolveText(webhookEmbed.getTitle(), map), 256);
      String text = !StringsKt.isBlank(str) ? str : null;
      if (text != null) {
         JsonElementBuildersKt.put(jsonObjectBuilder2, "title", text);
      }

      str = resolveTextAlt(resolveText(webhookEmbed.getDescription(), map), 4096);
      text = !StringsKt.isBlank(str) ? str : null;
      if (text != null) {
         JsonElementBuildersKt.put(jsonObjectBuilder2, "description", text);
      }

      str = resolveText(webhookEmbed.getUrl(), map);
      String text2 = !StringsKt.isBlank(str) ? str : null;
      if (text2 != null) {
         String text3 = text2;
         JsonElementBuildersKt.put(jsonObjectBuilder2, "url", text3);
      }

      Integer color = webhookEmbed.getColor();
      if (color != null) {
         int idx = color.intValue();
         JsonElementBuildersKt.put(jsonObjectBuilder2, "color", idx & 16777215);
      }

      if (webhookEmbed.isTimestamp()) {
         JsonElementBuildersKt.put(jsonObjectBuilder2, "timestamp", Instant.now().toString());
      }

      text = resolveTextAlt(resolveText(webhookEmbed.getAuthorName(), map), 256);
      if (!StringsKt.isBlank(text)) {
         final java.lang.String captured1 = text;
         JsonElementBuildersKt.putJsonObject(jsonObjectBuilder2, "author", ((kotlin.jvm.functions.Function1) jsonObjectBuilder -> DiscordWebhookFormatter.resolveName(captured1, webhookEmbed, map, (kotlinx.serialization.json.JsonObjectBuilder) jsonObjectBuilder)));
      }

      str = resolveTextAlt(resolveText(webhookEmbed.getFooterText(), map), 2048);
      if (!StringsKt.isBlank(str)) {
         final java.lang.String captured2 = str;
         JsonElementBuildersKt.putJsonObject(jsonObjectBuilder2, "footer", ((kotlin.jvm.functions.Function1) jsonObjectBuilder -> DiscordWebhookFormatter.resolveText(captured2, webhookEmbed, map, (kotlinx.serialization.json.JsonObjectBuilder) jsonObjectBuilder)));
      }

      if (flag && webhookEmbed.isShowScreenshot()) {
         text2 = "attachment://screenshot.png";
      } else {
         String text4 = resolveText(webhookEmbed.getImageUrl(), map);
         text2 = !StringsKt.isBlank(text4) ? text4 : null;
      }

      String text5 = text2;
      if (text5 != null) {
         JsonElementBuildersKt.putJsonObject(jsonObjectBuilder2, "image", ((kotlin.jvm.functions.Function1) jsonObjectBuilder -> DiscordWebhookFormatter.resolveUrl(text5, (kotlinx.serialization.json.JsonObjectBuilder) jsonObjectBuilder)));
      }

      String text6 = resolveText(webhookEmbed.getThumbnailUrl(), map);
      text2 = !StringsKt.isBlank(text6) ? text6 : null;
      if (text2 != null) {
         String text7 = text2;
         JsonElementBuildersKt.putJsonObject(jsonObjectBuilder2, "thumbnail", ((kotlin.jvm.functions.Function1) jsonObjectBuilder -> DiscordWebhookFormatter.resolveUrlPrimary(text7, (kotlinx.serialization.json.JsonObjectBuilder) jsonObjectBuilder)));
      }

      List list = SequencesKt.toList(
         SequencesKt.take(SequencesKt.mapNotNull(CollectionsKt.asSequence(webhookEmbed.getFields()), ((kotlin.jvm.functions.Function1) webhookField -> DiscordWebhookFormatter.resolveLookupMap(map, (WebhookField) webhookField))), 25)
      );
      if (!list.isEmpty()) {
         JsonElementBuildersKt.putJsonArray(jsonObjectBuilder2, "fields", ((kotlin.jvm.functions.Function1) jsonArrayBuilder -> DiscordWebhookFormatter.resolveItems(list, (kotlinx.serialization.json.JsonArrayBuilder) jsonArrayBuilder)));
      }

      return jsonObjectBuilder2.build();
   }

   public static final Unit resolveTarget(WebhookEmbed webhookEmbed, Map map, boolean flag, JsonArrayBuilder jsonArrayBuilder) {
      jsonArrayBuilder.add(resolveJsonObjectAlt(webhookEmbed, map, flag));
      return Unit.INSTANCE;
   }

   public static final Unit resolveName(String str, WebhookEmbed webhookEmbed, Map map, JsonObjectBuilder jsonObjectBuilder) {
      JsonElementBuildersKt.put(jsonObjectBuilder, "name", str);
      String text = resolveText(webhookEmbed.getAuthorUrl(), map);
      String text2 = !StringsKt.isBlank(text) ? text : null;
      if (text2 != null) {
         String text3 = text2;
         JsonElementBuildersKt.put(jsonObjectBuilder, "url", text3);
      }

      text = resolveText(webhookEmbed.getAuthorIconUrl(), map);
      text2 = !StringsKt.isBlank(text) ? text : null;
      if (text2 != null) {
         String text4 = text2;
         JsonElementBuildersKt.put(jsonObjectBuilder, "icon_url", text4);
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveText(String str, WebhookEmbed webhookEmbed, Map map, JsonObjectBuilder jsonObjectBuilder) {
      JsonElementBuildersKt.put(jsonObjectBuilder, "text", str);
      String text = resolveText(webhookEmbed.getFooterIconUrl(), map);
      String text2 = !StringsKt.isBlank(text) ? text : null;
      if (text2 != null) {
         String text3 = text2;
         JsonElementBuildersKt.put(jsonObjectBuilder, "icon_url", text3);
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveUrl(String str, JsonObjectBuilder jsonObjectBuilder) {
      JsonElementBuildersKt.put(jsonObjectBuilder, "url", str);
      return Unit.INSTANCE;
   }

   public static final Unit resolveUrlPrimary(String str, JsonObjectBuilder jsonObjectBuilder) {
      JsonElementBuildersKt.put(jsonObjectBuilder, "url", str);
      return Unit.INSTANCE;
   }

   public static final WebhookField resolveLookupMap(Map map, WebhookField webhookField) {
      return resolveTarget(webhookField, map);
   }

   public static final Unit resolveItems(List list, JsonArrayBuilder jsonArrayBuilder) {

      for (WebhookField webhookField : ((Iterable<WebhookField>)(list))) {
         JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
         JsonElementBuildersKt.put(jsonObjectBuilder, "name", webhookField.getName());
         JsonElementBuildersKt.put(jsonObjectBuilder, "value", webhookField.getValue());
         JsonElementBuildersKt.put(jsonObjectBuilder, "inline", webhookField.isInline());
         jsonArrayBuilder.add(jsonObjectBuilder.build());
      }

      return Unit.INSTANCE;
   }
}
