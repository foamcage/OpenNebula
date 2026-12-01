package zip.nebula.client.network.telemetry;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import zip.nebula.client.network.dto.feature.WebhookPlaceholder;
public final class RemoteEventType {
   public final String id;
   public final String displayName;
   public final List placeholders;
   public static final int COMPOSE_STABILITY = 8;

   public final List getAllPlaceholders() {
      return CollectionsKt.plus(RemoteEventRegistry.INSTANCE.getCOMMON_PLACEHOLDERS(), this.placeholders);
   }

   public final String getDisplayName() {
      return this.displayName;
   }

   public final String getId() {
      return this.id;
   }

   public final Map buildSamplePayload(String str) {
      Map mapBuilder = MapsKt.createMapBuilder();
      Map map = mapBuilder;
      mapBuilder.put("accountName", str);
      mapBuilder.put("eventType", this.displayName);

      for (WebhookPlaceholder webhookPlaceholder : ((Iterable<WebhookPlaceholder>)(this.placeholders))) {
         map.put(webhookPlaceholder.getKey(), webhookPlaceholder.getExample());
      }

      return MapsKt.build(mapBuilder);
   }

   public RemoteEventType(String id2, String displayName2, List placeholders2) {
      this.id = id2;
      this.displayName = displayName2;
      this.placeholders = placeholders2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RemoteEventType)) {
         return false;
      } else {
         RemoteEventType remoteEventType = (RemoteEventType)other;
         if (!Objects.equals(this.id, remoteEventType.id)) {
            return false;
         } else {
            return (Objects.equals(this.displayName, remoteEventType.displayName)) && (Objects.equals(this.placeholders, remoteEventType.placeholders));
         }
      }
   }

   @Override
   public String toString() {
      List placeholders2 = this.placeholders;
      String displayName2 = this.displayName;
      String id2 = this.id;
      return "RemoteEventType(id=" + id2 + ", displayName=" + displayName2 + ", placeholders=" + placeholders2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.displayName.hashCode();
      return idx * 31 + this.placeholders.hashCode();
   }
}
