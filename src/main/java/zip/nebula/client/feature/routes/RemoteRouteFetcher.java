package zip.nebula.client.feature.routes;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import dev.obliqa.ObliqaBootstrapGuard;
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

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf87950} ({@code Java_zip_nebula_client_IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl}
    * @jniSymbol {@code IIIIlIllIIlIIlIlIIllllIIIlllIIIlIIllllIllIlIlIllIlllIllllIIlllll}
    */
   public final native String getCachedRoute(long longVal);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf87950} ({@code Java_zip_nebula_client_IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl}
    * @jniSymbol {@code lIlIIIIIlIIIlIIIlIIllIIIIlIlllIllIllIIIIIIIlIIIllllIIIIIllIlllIl}
    */
   public final native void fetchRouteAsync(long longVal, Function1 callback);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf87950} ({@code Java_zip_nebula_client_IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl}
    * @jniSymbol {@code lIlIIIlIIlIlIIIIIIlIIllllIlllIlIIIIlIlIlllIlIIIllIIllIlIlIIlllII}
    */
   public final native void cacheRoutePayload(long longVal, String str);

   private static final Unit onRouteFetchResponse(long longVal, Function1 callback, byte byteVal, byte[] byteVals) {
      if (pendingRequestId != null && pendingRequestId == longVal) {
         pendingRequestId = null;
         callback.invoke(byteVal == 0 ? StringsKt.decodeToString(byteVals) : null);
         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf87950}
    * JNI Export: {@code Java_zip_nebula_client_IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIlIIIIIIIlIIIlIIIllllIllllIIlIlIIlllIlllllllllIIlllllIIIIlIlIl}
    */
   private static native void $obliqa();
}
