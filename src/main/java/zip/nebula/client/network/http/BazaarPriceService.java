package zip.nebula.client.network.http;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.coroutines.Continuation;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;

public final class BazaarPriceService {
    public static final BazaarPriceService INSTANCE;
    public static final StateSnapshot entry;
    public static final StateSnapshot secondaryEntry;
    public static final Cache cache;

    public final boolean isEntry() {
        return entry.getState() != null && secondaryEntry.getState() != null;
    }

    public final Helper resolveEntry(String str) {
        Map state = (Map) entry.getState();
        return state != null ? (Helper) state.get(str) : null;
    }

    public final Long resolveSecondaryEntry(String str) {
        Map state = (Map) secondaryEntry.getState();
        if (state == null) {
            return null;
        }
        Long val = (Long) state.get(str);
        return val != null && val.longValue() > 0L ? val : null;
    }

    public final Double resolveAmount(String str) {
        SkyBlockItemApiClient.INSTANCE.updateActiveSecondary();
        SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveEntries(str);
        if (apiItem == null) {
            return null;
        }
        Double npcSellPrice = apiItem.getNpcSellPrice();
        return npcSellPrice.doubleValue() > 0.0 ? npcSellPrice : null;
    }

    public final void updateEntry() {
        entry.getState();
        secondaryEntry.getState();
    }

    public final Object executeAsync(Continuation continuation) {
        return BazaarPriceFetcher.executeBazaarAsync(this, continuation);
    }

    public final Object executeAsyncSecondary(Continuation continuation) {
        return BazaarPriceFetcher.executeLowestBinAsync(this, continuation);
    }

    public final Object executeAsyncAlt(Continuation continuation) {
        return BazaarPriceFetcher.executeBothAsync(continuation);
    }

    public final Object executeAsync(List list, Continuation continuation) {
        return BazaarPriceFetcher.executeBatchAsync(this, list, continuation);
    }

    public static final Object executeAsync(
        BazaarPriceService bazaarPriceService,
        List list,
        Continuation continuation
    ) {
        return BazaarPriceFetcher.fetchItemPricesAsync(bazaarPriceService, list, continuation);
    }

    static {
        INSTANCE = new BazaarPriceService();
        entry = new StateSnapshot("bazaar", new BazaarPriceServiceHttpTask(null));
        secondaryEntry = new StateSnapshot("lowest BIN", new SecondaryHttpTask(null));
        cache = Caffeine.newBuilder().expireAfterWrite(Duration.ofMillis(60000L)).maximumSize(2000L).build();
    }

    @Serializable
    public static final class Helper {
        public final double buyPrice;
        public final double sellPrice;

        public final double getBuyPrice() {
            return this.buyPrice;
        }

        public final double getSellPrice() {
            return this.sellPrice;
        }

        @JvmStatic
        public static final void writeSelf(
            Helper helper,
            CompositeEncoder compositeEncoder,
            SerialDescriptor serialDescriptor
        ) {
            compositeEncoder.encodeDoubleElement(serialDescriptor, 0, helper.buyPrice);
            compositeEncoder.encodeDoubleElement(serialDescriptor, 1, helper.sellPrice);
        }

        public Helper(int idx, double buyPrice2, double sellPrice2, SerializationConstructorMarker serializationMarker) {
            if (3 != (3 & idx)) {
                PluginExceptionsKt.throwMissingFieldException(idx, 3, Helper.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.buyPrice = buyPrice2;
            this.sellPrice = sellPrice2;
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final Helper.Serializer INSTANCE = new Helper.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, Helper helper) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                Helper.writeSelf(helper, compositeEncoder, serialDescriptor);
                compositeEncoder.endStructure(serialDescriptor);
            }

            public final Helper deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                boolean flag = true;
                int idx = 0;
                double value = 0.0;
                double value2 = 0.0;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                if (compositeDecoder.decodeSequentially()) {
                    value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
                    idx |= 1;
                    value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                    idx |= 2;
                } else {
                    while (flag) {
                        int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                        switch (index) {
                            case -1:
                                flag = false;
                                break;
                            case 0:
                                value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
                                idx |= 1;
                                break;
                            case 1:
                                value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                                idx |= 2;
                                break;
                            default:
                                throw new UnknownFieldException(index);
                        }
                    }
                }

                compositeDecoder.endStructure(serialDescriptor);
                return new Helper(idx, value, value2, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                return new KSerializer[]{DoubleSerializer.INSTANCE, DoubleSerializer.INSTANCE};
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (Helper) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }

            static {
                PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.BazaarPrice",
                    INSTANCE,
                    2
                );
                pluginGeneratedSerialDescriptor.addElement("buyPrice", false);
                pluginGeneratedSerialDescriptor.addElement("sellPrice", false);
                DESCRIPTOR = pluginGeneratedSerialDescriptor;
            }
        }
    }

    public static final class SecondaryStateSnapshot {
        public final String text;
        public final Long timestamp;
        public final Long secondaryTimestamp;
        public final Long altTimestamp;
        public final Double amount;
        public final Boolean flag;
        public final String secondaryText;
        @JvmField
        public static final int COMPOSE_STABILITY = 0;

        public SecondaryStateSnapshot(
            String text2,
            Long timestamp2,
            Long secondaryTimestamp2,
            Long altTimestamp2,
            Double amount2,
            Boolean flag2,
            String secondaryText2
        ) {
            this.text = text2;
            this.timestamp = timestamp2;
            this.secondaryTimestamp = secondaryTimestamp2;
            this.altTimestamp = altTimestamp2;
            this.amount = amount2;
            this.flag = flag2;
            this.secondaryText = secondaryText2;
        }

        public final Long getTimestamp() {
            return this.timestamp;
        }

        public final Long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final Long getAltTimestamp() {
            return this.altTimestamp;
        }

        public final Double getAmount() {
            return this.amount;
        }

        public final Boolean isFlag() {
            return this.flag;
        }

        public final String getSecondaryText() {
            return this.secondaryText;
        }
    }
}
