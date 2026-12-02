package zip.nebula.client.network.http;

import java.util.Map;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;

public final class BazaarPriceDtos {
    private BazaarPriceDtos() {
    }

    public static final class Entry {
        public final BazaarPriceService.SecondaryStateSnapshot entry;

        public Entry(BazaarPriceService.SecondaryStateSnapshot entry2) {
            this.entry = entry2;
        }

        public final BazaarPriceService.SecondaryStateSnapshot getEntry() {
            return this.entry;
        }
    }

    @Serializable
    public static final class SecondaryEntry {
        public static final SecondaryEntry.Companion COMPANION = new SecondaryEntry.Companion(null);
        public final long updatedAt;
        public final Map prices;
        @JvmField
        public static final Lazy[] childSerializers;

        public final Map getPrices() {
            return this.prices;
        }

        @JvmStatic
        public static final void writeSelf(
            SecondaryEntry secondaryEntry2,
            CompositeEncoder compositeEncoder,
            SerialDescriptor serialDescriptor
        ) {
            Lazy[] lazys = childSerializers;
            compositeEncoder.encodeLongElement(serialDescriptor, 0, secondaryEntry2.updatedAt);
            compositeEncoder.encodeSerializableElement(
                serialDescriptor,
                1,
                (SerializationStrategy) lazys[1].getValue(),
                secondaryEntry2.prices
            );
        }

        public SecondaryEntry(int idx, long updatedAt2, Map prices2, SerializationConstructorMarker serializationMarker) {
            if (3 != (3 & idx)) {
                PluginExceptionsKt.throwMissingFieldException(idx, 3, SecondaryEntry.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.updatedAt = updatedAt2;
            this.prices = prices2;
        }

        public static final KSerializer createSerializer() {
            return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
        }

        public static final Lazy[] getChildSerializers() {
            return childSerializers;
        }

        static {
            Lazy[] lazys = new Lazy[]{
                null,
                LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) SecondaryEntry::createSerializer)
            };
            childSerializers = lazys;
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final SecondaryEntry.Serializer INSTANCE = new SecondaryEntry.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, SecondaryEntry secondaryEntry2) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                SecondaryEntry.writeSelf(secondaryEntry2, compositeEncoder, serialDescriptor);
                compositeEncoder.endStructure(serialDescriptor);
            }

            public final SecondaryEntry deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                boolean flag = true;
                int idx = 0;
                long val = 0L;
                Map map = null;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                Lazy[] childSerializers2 = SecondaryEntry.getChildSerializers();
                if (compositeDecoder.decodeSequentially()) {
                    val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                    idx |= 1;
                    map = (Map) compositeDecoder.decodeSerializableElement(
                        serialDescriptor,
                        1,
                        (DeserializationStrategy) childSerializers2[1].getValue(),
                        map
                    );
                    idx |= 2;
                } else {
                    while (flag) {
                        int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                        switch (index) {
                            case -1:
                                flag = false;
                                break;
                            case 0:
                                val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                                idx |= 1;
                                break;
                            case 1:
                                map = (Map) compositeDecoder.decodeSerializableElement(
                                    serialDescriptor,
                                    1,
                                    (DeserializationStrategy) childSerializers2[1].getValue(),
                                    map
                                );
                                idx |= 2;
                                break;
                            default:
                                throw new UnknownFieldException(index);
                        }
                    }
                }

                compositeDecoder.endStructure(serialDescriptor);
                return new SecondaryEntry(idx, val, map, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] childSerializers2 = SecondaryEntry.getChildSerializers();
                return new KSerializer[]{LongSerializer.INSTANCE, (KSerializer) childSerializers2[1].getValue()};
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (SecondaryEntry) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }

            static {
                PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.LowestBinResponse",
                    INSTANCE,
                    2
                );
                pluginGeneratedSerialDescriptor.addElement("updatedAt", false);
                pluginGeneratedSerialDescriptor.addElement("prices", false);
                DESCRIPTOR = pluginGeneratedSerialDescriptor;
            }
        }

        public static final class Companion {
            public Companion() {
            }

            public final KSerializer createSerializer() {
                return SecondaryEntry.Serializer.INSTANCE;
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }
        }
    }

    @Serializable
    public static final class AltEntry {
        public static final AltEntry.Companion COMPANION = new AltEntry.Companion(null);
        public final long updatedAt;
        public final Map products;
        @JvmField
        public static final Lazy[] childSerializers;

        public final Map getProducts() {
            return this.products;
        }

        @JvmStatic
        public static final void writeSelf(
            AltEntry altEntry,
            CompositeEncoder compositeEncoder,
            SerialDescriptor serialDescriptor
        ) {
            Lazy[] lazys = childSerializers;
            compositeEncoder.encodeLongElement(serialDescriptor, 0, altEntry.updatedAt);
            compositeEncoder.encodeSerializableElement(
                serialDescriptor,
                1,
                (SerializationStrategy) lazys[1].getValue(),
                altEntry.products
            );
        }

        public AltEntry(int idx, long updatedAt2, Map products2, SerializationConstructorMarker serializationMarker) {
            if (3 != (3 & idx)) {
                PluginExceptionsKt.throwMissingFieldException(idx, 3, AltEntry.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.updatedAt = updatedAt2;
            this.products = products2;
        }

        public static final KSerializer createSerializer() {
            return new LinkedHashMapSerializer(StringSerializer.INSTANCE, BazaarPriceService.Helper.Serializer.INSTANCE);
        }

        public static final Lazy[] getChildSerializers() {
            return childSerializers;
        }

        static {
            Lazy[] lazys = new Lazy[]{
                null,
                LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) AltEntry::createSerializer)
            };
            childSerializers = lazys;
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final AltEntry.Serializer INSTANCE = new AltEntry.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, AltEntry altEntry) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                AltEntry.writeSelf(altEntry, compositeEncoder, serialDescriptor);
                compositeEncoder.endStructure(serialDescriptor);
            }

            public final AltEntry deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                boolean flag = true;
                int idx = 0;
                long val = 0L;
                Map map = null;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                Lazy[] childSerializers2 = AltEntry.getChildSerializers();
                if (compositeDecoder.decodeSequentially()) {
                    val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                    idx |= 1;
                    map = (Map) compositeDecoder.decodeSerializableElement(
                        serialDescriptor,
                        1,
                        (DeserializationStrategy) childSerializers2[1].getValue(),
                        map
                    );
                    idx |= 2;
                } else {
                    while (flag) {
                        int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                        switch (index) {
                            case -1:
                                flag = false;
                                break;
                            case 0:
                                val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                                idx |= 1;
                                break;
                            case 1:
                                map = (Map) compositeDecoder.decodeSerializableElement(
                                    serialDescriptor,
                                    1,
                                    (DeserializationStrategy) childSerializers2[1].getValue(),
                                    map
                                );
                                idx |= 2;
                                break;
                            default:
                                throw new UnknownFieldException(index);
                        }
                    }
                }

                compositeDecoder.endStructure(serialDescriptor);
                return new AltEntry(idx, val, map, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] childSerializers2 = AltEntry.getChildSerializers();
                return new KSerializer[]{LongSerializer.INSTANCE, (KSerializer) childSerializers2[1].getValue()};
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (AltEntry) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }

            static {
                PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.BazaarResponse",
                    INSTANCE,
                    2
                );
                pluginGeneratedSerialDescriptor.addElement("updatedAt", false);
                pluginGeneratedSerialDescriptor.addElement("products", false);
                DESCRIPTOR = pluginGeneratedSerialDescriptor;
            }
        }

        public static final class Companion {
            public Companion() {
            }

            public final KSerializer createSerializer() {
                return AltEntry.Serializer.INSTANCE;
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }
        }
    }
}
