package zip.nebula.client.feature.routes;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;

public final class RemoteRouteFetcher {
   public static final RemoteRouteFetcher INSTANCE = new RemoteRouteFetcher();
   public static final com.github.benmanes.caffeine.cache.Cache routePayloadCache = Caffeine.newBuilder()
      .maximumSize(1L)
      .expireAfterWrite(2L, TimeUnit.MINUTES)
      .scheduler(Scheduler.systemScheduler())
      .build();
   public static Long pendingRequestId;

   public final String getCachedRoute(long longVal) {
      return "";
   }

   public final void fetchRouteAsync(long longVal, Function1 callback) {
   }

   public final void cacheRoutePayload(long longVal, String str) {
   }

   private static final Unit onRouteFetchResponse(long longVal, Function1 callback, byte byteVal, byte[] byteVals) {
      if (pendingRequestId != null && pendingRequestId == longVal) {
         pendingRequestId = null;
         callback.invoke(byteVal == 0 ? StringsKt.decodeToString(byteVals) : null);
         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

}
