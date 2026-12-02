package zip.nebula.client.network.proxy;

import io.netty.channel.ConnectTimeoutException;
import io.netty.handler.proxy.ProxyConnectException;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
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
import zip.nebula.client.core.NebulaRuntime;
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

    @SuppressWarnings("unchecked")
    private void runNativeAction() {
        try {
            if (file == null || !file.isFile()) {
                return;
            }
            String raw = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            if (raw == null || raw.isBlank()) {
                return;
            }

            ProxyListData data = (ProxyListData) NebulaRuntime.getJSON()
                .decodeFromString(ProxyListData.Serializer.INSTANCE, raw);
            if (data != null) {
                entries.clear();
                if (data.getProxies() != null) {
                    entries.addAll(data.getProxies());
                }
                count = entries.isEmpty() ? 0 : Math.max(0, Math.min(data.getSelected(), entries.size() - 1));
                ENABLED = data.isEnabled() && !entries.isEmpty();
            }
        } catch (IOException | RuntimeException ex) {
            NebulaClient.LOGGER.warn("Failed to load proxies.json", ex);
        }
    }

    public final ArrayList getEntries() {
        return entries;
    }

    private ProxyTestResult resolveTimedOut(Throwable ex) {
        String reason = switch ((Object) ex) {
            case null -> "Timed out";
            case ConnectTimeoutException ignored -> "Timed out";
            case ProxyConnectException proxyEx -> {
                String message = proxyEx.getMessage() != null ? proxyEx.getMessage() : "";
                String suffix = KotlinStringUtils.substringAfterLast(message, ", ");
                yield Objects.equals(suffix, "timeout") ? "Timed out" : suffix;
            }
            default -> ex.toString();
        };
        return new ProxyTestResult(false, -1L, reason);
    }

    public final void applyCount(int idx) {
        if (idx < 0 || idx >= entries.size()) {
            return;
        }
        entries.remove(idx);
        if (idx < count) {
            count--;
        }
        if (count >= entries.size()) {
            count = RangesKt.coerceAtLeast(entries.size() - 1, 0);
        }
        this.runNativeActionPrimary();
    }

    public final ProxyEntry getProxyEntry() {
        return ENABLED && !entries.isEmpty() ? (ProxyEntry) CollectionsKt.getOrNull(entries, count) : null;
    }

    @SuppressWarnings("unchecked")
    private void runNativeActionPrimary() {
        try {
            if (file == null) {
                return;
            }
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            ProxyListData data = new ProxyListData(new ArrayList(entries), count, ENABLED);
            String encoded = NebulaRuntime.getJSON().encodeToString(ProxyListData.Serializer.INSTANCE, data);
            Files.writeString(file.toPath(), encoded, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ex) {
            NebulaClient.LOGGER.warn("Failed to save proxies.json", ex);
        }
    }

    @SuppressWarnings("unchecked")
    public final Object executeAsync(ProxyEntry proxyEntry, Continuation continuation) {
        return BuildersKt.withContext(Dispatchers.getIO(), new ProxyEntryTask(proxyEntry, null), continuation);
    }

    public final ProxyTestResult computeNativeProxyEntry(ProxyEntry proxyEntry) {
        if (proxyEntry == null || proxyEntry.getHost() == null || proxyEntry.getHost().isBlank()) {
            return new ProxyTestResult(false, -1L, "Invalid proxy host");
        }

        long start = System.currentTimeMillis();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(proxyEntry.getHost().trim(), proxyEntry.getPort()), 4000);
            long ping = Math.max(1L, System.currentTimeMillis() - start);
            return new ProxyTestResult(true, ping, "OK");
        } catch (Throwable t) {
            return this.resolveTimedOut(t);
        }
    }

    @SuppressWarnings("unchecked")
    public final void applyProxyEntry(ProxyEntry proxyEntry) {
        entries.add(proxyEntry);
        this.runNativeActionPrimary();
    }

    public final void updateStateSecondary() {
        this.runNativeActionPrimary();
    }

    public final void applyCountPrimary(int idx) {
        if (idx >= 0 && idx < entries.size()) {
            count = idx;
            this.runNativeActionPrimary();
        }
    }

    @SuppressWarnings("unchecked")
    public final void applyCount(int idx, ProxyEntry proxyEntry, boolean flag) {
        if (idx >= 0 && idx < entries.size()) {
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
            return "ProxyTestResult(success=" + this.success
                + ", ping=" + this.ping
                + ", message=" + this.message
                + ")";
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
            }
            if (!(other instanceof ProxyTestResult that)) {
                return false;
            }
            return this.success == that.success
                && this.ping == that.ping
                && Objects.equals(this.message, that.message);
        }
    }

    @Serializable
    public static final class ProxyListData {
        public static final ProxyListData.Companion COMPANION = new ProxyListData.Companion(null);
        public final List proxies;
        public final int selected;
        public final boolean enabled;
        public static final Lazy[] lazyValueArray;

        @JvmStatic
        public static final void writeSelf(
            ProxyListData proxyListData,
            CompositeEncoder compositeEncoder,
            SerialDescriptor serialDescriptor
        ) {
            Lazy[] lazys = lazyValueArray;
            compositeEncoder.encodeSerializableElement(
                serialDescriptor,
                0,
                (SerializationStrategy) lazys[0].getValue(),
                proxyListData.proxies
            );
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

        public ProxyListData(
            int idx,
            List proxies2,
            int selected2,
            boolean enabled2,
            SerializationConstructorMarker serializationMarker
        ) {
            if (7 != (7 & idx)) {
                PluginExceptionsKt.throwMissingFieldException(idx, 7, ProxyListData.Serializer.INSTANCE.getDescriptor());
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
            Lazy[] lazys = new Lazy[]{
                LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) ProxyListData::encodePayload),
                null,
                null
            };
            lazyValueArray = lazys;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ProxyListData that)) {
                return false;
            }
            return Objects.equals(this.proxies, that.proxies)
                && this.selected == that.selected
                && this.enabled == that.enabled;
        }

        @Override
        public String toString() {
            return "ProxyListData(proxies=" + this.proxies
                + ", selected=" + this.selected
                + ", enabled=" + this.enabled
                + ")";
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
                return ProxyListData.Serializer.INSTANCE;
            }
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final ProxyListData.Serializer INSTANCE = new ProxyListData.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final ProxyListData deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                boolean flag = true;
                int idx = 0;
                List list = null;
                int index = 0;
                boolean matched = false;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                Lazy[] lazyValueArray2 = ProxyListData.getLazyValueArray();
                if (compositeDecoder.decodeSequentially()) {
                    list = (List) compositeDecoder.decodeSerializableElement(
                        serialDescriptor, 0, (DeserializationStrategy) lazyValueArray2[0].getValue(), list
                    );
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
                                list = (List) compositeDecoder.decodeSerializableElement(
                                    serialDescriptor, 0, (DeserializationStrategy) lazyValueArray2[0].getValue(), list
                                );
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
                return new ProxyListData(idx, list, index, matched, null);
            }

            public final void serializeTyped(Encoder encoder, ProxyListData proxyListData) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                ProxyListData.writeSelf(proxyListData, compositeEncoder, serialDescriptor);
                compositeEncoder.endStructure(serialDescriptor);
            }

            static {
                PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.utils.proxy.ProxyManager.ProxyListData",
                    INSTANCE,
                    3
                );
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
                this.serializeTyped(encoder, (ProxyListData) obj);
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] lazyValueArray2 = ProxyListData.getLazyValueArray();
                return new KSerializer[]{
                    (KSerializer) lazyValueArray2[0].getValue(),
                    IntSerializer.INSTANCE,
                    BooleanSerializer.INSTANCE
                };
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
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            return ProxyStore.INSTANCE.computeNativeProxyEntry(this.proxyEntry);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ProxyEntryTask(this.proxyEntry, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ProxyEntryTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
