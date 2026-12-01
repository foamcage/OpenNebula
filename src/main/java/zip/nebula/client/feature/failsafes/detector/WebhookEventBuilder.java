package zip.nebula.client.feature.failsafes.detector;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.network.dto.feature.WebhookPlaceholder;
import zip.nebula.client.network.telemetry.RemoteEventType;

public final class WebhookEventBuilder {
   public final String text;
   public final String secondaryText;
   public final List items;

   public final RemoteEventType getText() {
      return new RemoteEventType(this.text, this.secondaryText, CollectionsKt.toList(this.items));
   }

   public final void recordItems(String str, String str2, String str3) {
      this.items.add(new WebhookPlaceholder(str, str2, str3));
   }

   public WebhookEventBuilder(String text2, String secondaryText2) {
      this.text = text2;
      this.secondaryText = secondaryText2;
      this.items = new ArrayList();
   }
}
