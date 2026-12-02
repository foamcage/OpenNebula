package zip.nebula.client.network.proxy;

import androidx.compose.runtime.internal.StabilityInferred;
import io.netty.handler.proxy.ProxyConnectException;
import java.io.File;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
public final class ProxyStore {
   public static final ProxyStore INSTANCE = new ProxyStore();
   public static final File file = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "proxies.json");
   public static boolean ENABLED;
   public static final ArrayList entries = new ArrayList();
   public static int count;
   public static final InetSocketAddress inetSocketAddress = new InetSocketAddress("1.1.1.1", 80);

   public final boolean isENABLED() {
      return ENABLED;
   }

   public final void updateState() {
      this.runNativeAction();
   }

   public final void applyEnabled(boolean flag) {
      ENABLED = flag;
      this.runNativeActionPrimary();
   }

   public final void updateStatePrimary() {
      this.runNativeActionPrimary();
   }

   private final void runNativeAction() {
      try {
         if (file == null || !file.isFile()) {
            return;
         }

         String raw = java.nio.file.Files.readString(file.toPath(), java.nio.charset.StandardCharsets.UTF_8);
         if (raw == null || raw.isBlank()) {
            return;
         }

         ProxyStore.ProxyListData data = (ProxyStore.ProxyListData)zip.nebula.client.core.NebulaRuntime.getJSON()
            .decodeFromString(ProxyStore.ProxyListData.Serializer.INSTANCE, raw);
         if (data != null) {
            entries.clear();
            if (data.getProxies() != null) {
               entries.addAll(data.getProxies());
            }

            count = entries.isEmpty() ? 0 : Math.max(0, Math.min(data.getSelected(), entries.size() - 1));
            ENABLED = data.isEnabled() && !entries.isEmpty();
         }
      } catch (Throwable t) {
         NebulaClient.LOGGER.warn("Failed to load proxies.json", t);
      }
   }

   public final ArrayList getEntries() {
      return entries;
   }

   private ProxyStore.ProxyTestResult resolveTimedOut(Throwable ex) {
      String str = switch ((Object) (ex)) {
         case null -> "Timed out";
         case io.netty.channel.ConnectTimeoutException _ -> "Timed out";
         case io.netty.handler.proxy.ProxyConnectException _ -> {
            String message = ((ProxyConnectException)ex).getMessage();
            if (message == null) {
               message = "";
            }

            String text = KotlinStringUtils.substringAfterLast(message, ", ");
            yield Objects.equals(text, "timeout") ? "Timed out" : text;
         }
         default -> ex.toString();
      };
      return new ProxyStore.ProxyTestResult(false, -1L, str);
   }

   public final void applyCount(int idx) {
      if ((0 <= idx) && (idx < entries.size())) {
         entries.remove(idx);
         if (idx < count) {
            int index = count;
            count = index + -1;
         }

         if (count >= entries.size()) {
            count = RangesKt.coerceAtLeast(entries.size() - 1, 0);
         }

         this.runNativeActionPrimary();
      }
   }

   public final ProxyEntry getProxyEntry() {
      return ENABLED && !entries.isEmpty() ? (ProxyEntry)CollectionsKt.getOrNull(entries, count) : null;
   }

   private final void runNativeActionPrimary() {
      try {
         if (file == null) {
            return;
         }

         File parent = file.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         ProxyStore.ProxyListData data = new ProxyStore.ProxyListData(new ArrayList(entries), count, ENABLED);
         String encoded = zip.nebula.client.core.NebulaRuntime.getJSON()
            .encodeToString(ProxyStore.ProxyListData.Serializer.INSTANCE, data);
         java.nio.file.Files.writeString(file.toPath(), encoded, java.nio.charset.StandardCharsets.UTF_8);
      } catch (Throwable t) {
         NebulaClient.LOGGER.warn("Failed to save proxies.json", t);
      }
   }

   public final Object executeAsync(ProxyEntry proxyEntry, Continuation continuation) {
      return BuildersKt.withContext(Dispatchers.getIO(), new ProxyStore.ProxyEntryTask(proxyEntry, null), continuation);
   }

   public final ProxyStore.ProxyTestResult computeNativeProxyEntry(ProxyEntry proxyEntry) {
      if (proxyEntry == null || proxyEntry.getHost() == null || proxyEntry.getHost().isBlank()) {
         return new ProxyStore.ProxyTestResult(false, -1L, "Invalid proxy host");
      }

      long start = System.currentTimeMillis();
      try (java.net.Socket socket = new java.net.Socket()) {
         socket.connect(new InetSocketAddress(proxyEntry.getHost().trim(), proxyEntry.getPort()), 4000);
         long ping = Math.max(1L, System.currentTimeMillis() - start);
         return new ProxyStore.ProxyTestResult(true, ping, "OK");
      } catch (Throwable t) {
         return this.resolveTimedOut(t);
      }
   }

   public final void applyProxyEntry(ProxyEntry proxyEntry) {
      entries.add(proxyEntry);
      this.runNativeActionPrimary();
   }

public final void updateStateSecondary() {
      this.runNativeActionPrimary();
   }

public final void applyCountPrimary(int idx) {
      if ((0 <= idx) && (idx < entries.size())) {
         count = idx;
         this.runNativeActionPrimary();
      }
   }

   public final void applyCount(int idx, ProxyEntry proxyEntry, boolean flag) {
      if ((0 <= idx) && (idx < entries.size())) {
         entries.set(idx, proxyEntry);
         if (flag) {
            this.runNativeActionPrimary();
         }
      }
   }

   public final int getCount() {
      return count;
   }

   public static final class ProxyTestResult {
      public final boolean success;
      public final long ping;
      public final String message;

      public ProxyTestResult(boolean success2, long ping2, String message2) {
         this.success = success2;
         this.ping = ping2;
         this.message = message2;
      }

      public final boolean isSuccess() {
         return this.success;
      }

      public final long getPing() {
         return this.ping;
      }

      public final String getMessage() {
         return this.message;
      }

      @Override
      public String toString() {
         String message2 = this.message;
         long ping2 = this.ping;
         boolean success2 = this.success;
         return "ProxyTestResult(success=" + success2 + ", ping=" + ping2 + ", message=" + message2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.success);
         idx = idx * 31 + Long.hashCode(this.ping);
         return idx * 31 + this.message.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ProxyStore.ProxyTestResult)) {
            return false;
         } else {
            ProxyStore.ProxyTestResult proxyTestResult = (ProxyStore.ProxyTestResult)other;
            if (this.success != proxyTestResult.success) {
               return false;
            } else {
               return !(this.ping != proxyTestResult.ping) && (Objects.equals(this.message, proxyTestResult.message));
            }
         }
      }
   }

   @Serializable
   public static final class ProxyListData {
      public static final ProxyStore.ProxyListData.Companion COMPANION = new ProxyStore.ProxyListData.Companion(null);
      public final List proxies;
      public final int selected;
      public final boolean enabled;
      public static final Lazy[] lazyValueArray;

      @JvmStatic
      public static final void writeSelf(ProxyStore.ProxyListData proxyListData, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = lazyValueArray;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), proxyListData.proxies);
         compositeEncoder.encodeIntElement(serialDescriptor, 1, proxyListData.selected);
         compositeEncoder.encodeBooleanElement(serialDescriptor, 2, proxyListData.enabled);
      }

      public final List getProxies() {
         return this.proxies;
      }

      public static final KSerializer encodePayload() {
         return new ArrayListSerializer(ProxyEntry.Serializer.INSTANCE);
      }

      public final int getSelected() {
         return this.selected;
      }

      public static final Lazy[] getLazyValueArray() {
         return lazyValueArray;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public ProxyListData(int idx, List proxies2, int selected2, boolean enabled2, SerializationConstructorMarker serializationMarker) {
         if (7 != (7 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 7, ProxyStore.ProxyListData.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.proxies = proxies2;
         this.selected = selected2;
         this.enabled = enabled2;
      }

      public ProxyListData(List proxies2, int selected2, boolean enabled2) {
         super();
         this.proxies = proxies2;
         this.selected = selected2;
         this.enabled = enabled2;
      }

      static {
         Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ProxyStore.ProxyListData::encodePayload)), null, null};
         lazyValueArray = lazys;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ProxyStore.ProxyListData)) {
            return false;
         } else {
            ProxyStore.ProxyListData proxyListData = (ProxyStore.ProxyListData)other;
            if (!Objects.equals(this.proxies, proxyListData.proxies)) {
               return false;
            } else {
               return !(this.selected != proxyListData.selected) && (this.enabled == proxyListData.enabled);
            }
         }
      }

      @Override
      public String toString() {
         boolean enabled2 = this.enabled;
         int selected2 = this.selected;
         List proxies2 = this.proxies;
         return "ProxyListData(proxies=" + proxies2 + ", selected=" + selected2 + ", enabled=" + enabled2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.proxies.hashCode();
         idx = idx * 31 + Integer.hashCode(this.selected);
         return idx * 31 + Boolean.hashCode(this.enabled);
      }

      public static final class Companion {
         public Companion() {
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public final KSerializer getKSerializer() {
            return ProxyStore.ProxyListData.Serializer.INSTANCE;
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final ProxyStore.ProxyListData.Serializer INSTANCE = new ProxyStore.ProxyListData.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final ProxyStore.ProxyListData deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            List list = null;
            int index = 0;
            boolean matched = false;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] lazyValueArray2 = ProxyStore.ProxyListData.getLazyValueArray();
            if (compositeDecoder.decodeSequentially()) {
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), list);
               idx |= 1;
               index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
               idx |= 2;
               matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
               idx |= 4;
            } else {
               while (flag) {
                  int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index2) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), list);
                        idx |= 1;
                        break;
                     case 1:
                        index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     case 2:
                        matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
                        idx |= 4;
                        break;
                     default:
                        throw new UnknownFieldException(index2);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new ProxyStore.ProxyListData(idx, list, index, matched, null);
         }

         public final void serializeTyped(Encoder encoder, ProxyStore.ProxyListData proxyListData) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            ProxyStore.ProxyListData.writeSelf(proxyListData, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.utils.proxy.ProxyManager.ProxyListData", INSTANCE, 3);
            pluginGeneratedSerialDescriptor.addElement("proxies", false);
            pluginGeneratedSerialDescriptor.addElement("selected", false);
            pluginGeneratedSerialDescriptor.addElement("enabled", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (ProxyStore.ProxyListData)obj);
         }


         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] lazyValueArray2 = ProxyStore.ProxyListData.getLazyValueArray();
            return new KSerializer[]{(KSerializer)lazyValueArray2[0].getValue(), IntSerializer.INSTANCE, BooleanSerializer.INSTANCE};
         }
      }
   }

   public static final class ProxyEntryTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final ProxyEntry proxyEntry;

      public ProxyEntryTask(ProxyEntry proxyEntry2, Continuation continuation) {
         super(2, continuation);
         this.proxyEntry = proxyEntry2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               return ProxyStore.INSTANCE.computeNativeProxyEntry(this.proxyEntry);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ProxyStore.ProxyEntryTask(this.proxyEntry, continuation);
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((ProxyStore.ProxyEntryTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
