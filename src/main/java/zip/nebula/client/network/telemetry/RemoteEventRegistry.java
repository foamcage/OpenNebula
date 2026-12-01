package zip.nebula.client.network.telemetry;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import zip.nebula.client.network.dto.feature.WebhookPlaceholder;

public final class RemoteEventRegistry {
   public static final RemoteEventRegistry INSTANCE = new RemoteEventRegistry();
   public static final List COMMON_PLACEHOLDERS;
   public static final ConcurrentHashMap registeredEvents = new ConcurrentHashMap();

   public final RemoteEventType findById(String str) {
      return (RemoteEventType)registeredEvents.get(str);
   }

   public final String getDisplayName(String str) {
      RemoteEventType remoteEventType = this.findById(str);
      if (remoteEventType != null) {
         String displayName = remoteEventType.getDisplayName();
         if (displayName != null) {
            return displayName;
         }
      }

      return str;
   }

   public final List getAllSorted() {
      Iterable values = registeredEvents.values();
      return CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         RemoteEventType cmpRemoteEventType = (RemoteEventType)_cmpA1;
         Comparable cmpComparable = cmpRemoteEventType.getDisplayName().toLowerCase(Locale.ROOT);
         cmpRemoteEventType = (RemoteEventType)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpRemoteEventType.getDisplayName().toLowerCase(Locale.ROOT));
      }));
   }

   public final List getCOMMON_PLACEHOLDERS() {
      return COMMON_PLACEHOLDERS;
   }

   public final RemoteEventType register(RemoteEventType remoteEventType) {
      registeredEvents.put(remoteEventType.getId(), remoteEventType);
      return remoteEventType;
   }

   static {
      WebhookPlaceholder[] webhookPlaceholders = new WebhookPlaceholder[]{
         new WebhookPlaceholder("accountName", "The Minecraft account name in use", "Notch"),
         new WebhookPlaceholder("eventType", "The display name of the event that fired", "Failsafe Triggered")
      };
      COMMON_PLACEHOLDERS = CollectionsKt.listOf(webhookPlaceholders);
   }

}
