package zip.nebula.client.feature.routes;

import com.github.benmanes.caffeine.cache.Cache;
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
    public static final Cache<Object, Object> routePayloadCache = Caffeine.newBuilder()
        .maximumSize(1L)
        .expireAfterWrite(2L, TimeUnit.MINUTES)
        .scheduler(Scheduler.systemScheduler())
        .build();
    public static Long pendingRequestId;

    public final String getCachedRoute(long requestId) {
        String cached = (String) routePayloadCache.getIfPresent(requestId);
        if (cached != null) {
            routePayloadCache.invalidate(requestId);
        }
        return cached;
    }

    public final void fetchRouteAsync(long requestId, Function1 callback) {
        Long currentPending = pendingRequestId;
        if (currentPending != null && currentPending == requestId) {
            return;
        }
        pendingRequestId = requestId;
        byte[] payload = new TelemetryPackets.TimestampPayload(requestId).getFlagByte();
        BackendRpcClient.INSTANCE.sendRpcRequest(
            (short) 8,
            payload,
            (Function2) (statusObj, bytesObj) -> onRouteFetchResponse(
                requestId,
                callback,
                ((Number) statusObj).byteValue(),
                (byte[]) bytesObj
            )
        );
    }

    public final void cacheRoutePayload(long requestId, String payload) {
        pendingRequestId = null;
        routePayloadCache.put(requestId, payload);
    }

    private static Unit onRouteFetchResponse(long requestId, Function1 callback, byte statusByte, byte[] responseBytes) {
        if (pendingRequestId == null || pendingRequestId != requestId) {
            return Unit.INSTANCE;
        }
        pendingRequestId = null;
        String decoded = statusByte == 0 ? StringsKt.decodeToString(responseBytes) : null;
        callback.invoke(decoded);
        return Unit.INSTANCE;
    }
}
