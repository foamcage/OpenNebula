package zip.nebula.client.feature.routes;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.network.packet.TelemetryPackets;
import zip.nebula.client.network.ws.BackendRpcClient;

public final class RemoteRouteFetcher {
   public static final RemoteRouteFetcher INSTANCE = new RemoteRouteFetcher();
   public static final com.github.benmanes.caffeine.cache.Cache routePayloadCache = Caffeine.newBuilder()
      .maximumSize(1L)
      .expireAfterWrite(2L, TimeUnit.MINUTES)
      .scheduler(Scheduler.systemScheduler())
      .build();
   public static Long pendingRequestId;

   public final String getCachedRoute(long longVal) {
      String cached = (String)routePayloadCache.getIfPresent(Long.valueOf(longVal));
      if (cached != null) {
         routePayloadCache.invalidate(Long.valueOf(longVal));
      }
      return cached;
   }

   public final void fetchRouteAsync(long longVal, Function1 callback) {
      Long currentPending = pendingRequestId;
      if (currentPending != null && currentPending.longValue() == longVal) {
         return;
      }
      pendingRequestId = Long.valueOf(longVal);
      byte[] payload = new TelemetryPackets.TimestampPayload(longVal).getFlagByte();
      BackendRpcClient.INSTANCE.sendRpcRequest(
         (short)8,
         payload,
         (Function2)(statusObj, bytesObj) -> RemoteRouteFetcher.onRouteFetchResponse(longVal, callback, ((Number)statusObj).byteValue(), (byte[])bytesObj)
      );
   }

   public final void cacheRoutePayload(long longVal, String str) {
      pendingRequestId = null;
      routePayloadCache.put(Long.valueOf(longVal), str);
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
