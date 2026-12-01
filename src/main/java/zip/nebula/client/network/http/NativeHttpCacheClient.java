package zip.nebula.client.network.http;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import dev.obliqa.ObliqaBootstrapGuard;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.qol.fairysoul.FairySoulDataset;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.util.io.BinaryCodec;

public final class NativeHttpCacheClient {
   public static final NativeHttpCacheClient INSTANCE = new NativeHttpCacheClient();
   public static final com.github.benmanes.caffeine.cache.Cache RESPONSE_CACHE = Caffeine.newBuilder()
      .maximumSize(4L)
      .expireAfterWrite(2L, TimeUnit.MINUTES)
      .scheduler(Scheduler.systemScheduler())
      .build();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb2780} ({@code Java_zip_nebula_client_lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII}
    * @jniSymbol {@code IllIIlIlIlIIllIlIIlllIIIllIIlIllIIllIIIIlIlIIIllllIllIlllIIIllII}
    */
   public final native void executeRequestAsync(NativeHttpCacheClient.FairySoulRouteRequest fairySoulRouteRequest, Function2 block);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb2780} ({@code Java_zip_nebula_client_lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII}
    * @jniSymbol {@code llIlIIlIIIIIlIlIlIIllIllIllIIlIIIIIIIIIIllllIllIIlIIlIIIIlllllll}
    */
   private final native String computeCacheKey(NativeHttpCacheClient.FairySoulRouteRequest fairySoulRouteRequest);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb2780} ({@code Java_zip_nebula_client_lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII}
    * @jniSymbol {@code lllIIlIIlllIlIIIllIIllllIllIllIlIIIllIllIllIllllIIIIIlllllllllII}
    */
   private final native FairySoulDataset decodeResponse(byte[] byteVals);

   private static final Unit handleNativeCallback(String str, Function2 block, byte byteVal, byte[] byteVals) {
      FairySoulDataset fairySoulDataset = byteVal == 0 ? INSTANCE.decodeResponse(byteVals) : null;
      if (fairySoulDataset != null) {
         RESPONSE_CACHE.put(str, fairySoulDataset);
      }

      block.invoke(byteVal, fairySoulDataset);
      return Unit.INSTANCE;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfb2780}
    * JNI Export: {@code Java_zip_nebula_client_lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII}
    */
   private static native void $obliqa();

   public final static class FairySoulRouteRequest {
      public final String island;
      public final int startX;
      public final int startY;
      public final int startZ;
      public final int etherwarpRange;
      public final boolean allowEtherwarp;
      public final int maxSouls;
      public final List enabledIslands;
      public final Map collectedSoulsByIsland;

      public FairySoulRouteRequest(String island2, int startX2, int startY2, int startZ2, int etherwarpRange2, boolean allowEtherwarp2, int maxSouls2, List enabledIslands2, Map collectedSoulsByIsland2) {
         super();
         this.island = island2;
         this.startX = startX2;
         this.startY = startY2;
         this.startZ = startZ2;
         this.etherwarpRange = etherwarpRange2;
         this.allowEtherwarp = allowEtherwarp2;
         this.maxSouls = maxSouls2;
         this.enabledIslands = enabledIslands2;
         this.collectedSoulsByIsland = collectedSoulsByIsland2;
      }

      public final String getIsland() {
         return this.island;
      }

      public final int getStartX() {
         return this.startX;
      }

      public final int getStartY() {
         return this.startY;
      }

      public final int getStartZ() {
         return this.startZ;
      }

      public final int getEtherwarpRange() {
         return this.etherwarpRange;
      }

      public final boolean isAllowEtherwarp() {
         return this.allowEtherwarp;
      }

      public final int getMaxSouls() {
         return this.maxSouls;
      }

      public final List getEnabledIslands() {
         return this.enabledIslands;
      }

      public final byte[] encodeBinary() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         ByteArrayOutputStream byteArrayOutputStream2 = byteArrayOutputStream;
         BinaryCodec.writeString(byteArrayOutputStream, this.island);
         BinaryCodec.writeInt(byteArrayOutputStream, this.startX);
         BinaryCodec.writeInt(byteArrayOutputStream, this.startY);
         BinaryCodec.writeInt(byteArrayOutputStream, this.startZ);
         BinaryCodec.writeInt(byteArrayOutputStream, this.etherwarpRange);
         BinaryCodec.writeBoolean(byteArrayOutputStream, this.allowEtherwarp);
         BinaryCodec.writeInt(byteArrayOutputStream, this.maxSouls);
         BinaryPacketCodec.processByteArrayOutputStream(byteArrayOutputStream, this.enabledIslands);
         BinaryCodec.writeInt(byteArrayOutputStream, this.collectedSoulsByIsland.size());
         Map collectedSoulsByIsland2 = this.collectedSoulsByIsland;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(collectedSoulsByIsland2.entrySet()))) {
            String key = (String)entry.getKey();
            List value = (List)entry.getValue();
            BinaryCodec.writeString(byteArrayOutputStream2, key);
            BinaryCodec.writeInt(byteArrayOutputStream2, value.size());
            Iterable iterable = value;

            for (Object item : iterable) {
               int idx = ((Number)item).intValue();
               BinaryCodec.writeInt(byteArrayOutputStream2, idx);
            }
         }

         return byteArrayOutputStream.toByteArray();
      }

      static {
      }



   }
}
