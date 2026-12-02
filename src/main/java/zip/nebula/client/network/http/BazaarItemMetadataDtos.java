package zip.nebula.client.network.http;

import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;

public final class BazaarItemMetadataDtos {
    private BazaarItemMetadataDtos() {
    }

    @Serializable
    public static final class SecondaryHelper {
        public static final SecondaryHelper.Companion COMPANION = new SecondaryHelper.Companion(null);
        public final String itemId;
        public final String itemName;
        public final String itemUuid;
        public final Long price;
        public final Long estimate;
        public final Long baseEstimate;
        public final Long componentValue;
        public final Long toPurchaseAdd;
        public final Long lbin;
        public final String lbinAuctionId;
        public final Long secondLbin;
        public final Boolean lbinExact;
        public final Double exactVolume;
        public final Double shortExactVolume;
        public final Boolean trendingDown;
        public final Boolean confident;
        public final Long pricingEvaluatedAt;

        public final String getItemId() {
            return this.itemId;
        }

        public final Long getPrice() {
            return this.price;
        }

        public final Long getEstimate() {
            return this.estimate;
        }

        public final Long getLbin() {
            return this.lbin;
        }

        public final String getLbinAuctionId() {
            return this.lbinAuctionId;
        }

        public final Double getExactVolume() {
            return this.exactVolume;
        }

        public final Boolean isConfident() {
            return this.confident;
        }

        @JvmStatic
        public static final void writeSelf(
            SecondaryHelper secondaryHelper,
            CompositeEncoder compositeEncoder,
            SerialDescriptor serialDescriptor
        ) {
            compositeEncoder.encodeStringElement(serialDescriptor, 0, secondaryHelper.itemId);
            compositeEncoder.encodeStringElement(serialDescriptor, 1, secondaryHelper.itemName);
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2) || secondaryHelper.itemUuid != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 2, StringSerializer.INSTANCE, secondaryHelper.itemUuid
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3) || secondaryHelper.price != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 3, LongSerializer.INSTANCE, secondaryHelper.price
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4) || secondaryHelper.estimate != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 4, LongSerializer.INSTANCE, secondaryHelper.estimate
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5) || secondaryHelper.baseEstimate != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 5, LongSerializer.INSTANCE, secondaryHelper.baseEstimate
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6) || secondaryHelper.componentValue != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 6, LongSerializer.INSTANCE, secondaryHelper.componentValue
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7) || secondaryHelper.toPurchaseAdd != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 7, LongSerializer.INSTANCE, secondaryHelper.toPurchaseAdd
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8) || secondaryHelper.lbin != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 8, LongSerializer.INSTANCE, secondaryHelper.lbin
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9) || secondaryHelper.lbinAuctionId != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 9, StringSerializer.INSTANCE, secondaryHelper.lbinAuctionId
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10) || secondaryHelper.secondLbin != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 10, LongSerializer.INSTANCE, secondaryHelper.secondLbin
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 11) || secondaryHelper.lbinExact != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 11, BooleanSerializer.INSTANCE, secondaryHelper.lbinExact
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 12) || secondaryHelper.exactVolume != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 12, DoubleSerializer.INSTANCE, secondaryHelper.exactVolume
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 13) || secondaryHelper.shortExactVolume != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 13, DoubleSerializer.INSTANCE, secondaryHelper.shortExactVolume
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 14) || secondaryHelper.trendingDown != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 14, BooleanSerializer.INSTANCE, secondaryHelper.trendingDown
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 15) || secondaryHelper.confident != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 15, BooleanSerializer.INSTANCE, secondaryHelper.confident
                );
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 16) || secondaryHelper.pricingEvaluatedAt != null) {
                compositeEncoder.encodeNullableSerializableElement(
                    serialDescriptor, 16, LongSerializer.INSTANCE, secondaryHelper.pricingEvaluatedAt
                );
            }
        }

        public SecondaryHelper(
            int idx,
            String itemId2,
            String itemName2,
            String str,
            Long longVal,
            Long longVal2,
            Long longVal3,
            Long longVal4,
            Long longVal5,
            Long longVal6,
            String str2,
            Long longVal7,
            Boolean boolVal,
            Double doubleVal,
            Double doubleVal2,
            Boolean boolVal2,
            Boolean boolVal3,
            Long longVal8,
            SerializationConstructorMarker serializationMarker
        ) {
            if (3 != (3 & idx)) {
                PluginExceptionsKt.throwMissingFieldException(idx, 3, SecondaryHelper.Serializer.INSTANCE.getDescriptor());
            }

            super();
            this.itemId = itemId2;
            this.itemName = itemName2;
            this.itemUuid = (idx & 4) == 0 ? null : str;
            this.price = (idx & 8) == 0 ? null : longVal;
            this.estimate = (idx & 16) == 0 ? null : longVal2;
            this.baseEstimate = (idx & 32) == 0 ? null : longVal3;
            this.componentValue = (idx & 64) == 0 ? null : longVal4;
            this.toPurchaseAdd = (idx & 128) == 0 ? null : longVal5;
            this.lbin = (idx & 256) == 0 ? null : longVal6;
            this.lbinAuctionId = (idx & 512) == 0 ? null : str2;
            this.secondLbin = (idx & 1024) == 0 ? null : longVal7;
            this.lbinExact = (idx & 2048) == 0 ? null : boolVal;
            this.exactVolume = (idx & 4096) == 0 ? null : doubleVal;
            this.shortExactVolume = (idx & 8192) == 0 ? null : doubleVal2;
            this.trendingDown = (idx & 16384) == 0 ? null : boolVal2;
            this.confident = (idx & 32768) == 0 ? null : boolVal3;
            this.pricingEvaluatedAt = (idx & 65536) == 0 ? null : longVal8;
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final SecondaryHelper.Serializer INSTANCE = new SecondaryHelper.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, SecondaryHelper secondaryHelper) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                SecondaryHelper.writeSelf(secondaryHelper, compositeEncoder, serialDescriptor);
                compositeEncoder.endStructure(serialDescriptor);
            }

            public final SecondaryHelper deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                boolean flag = true;
                int idx = 0;
                String str = null;
                String text2 = null;
                String text3 = null;
                Long val = null;
                Long val2 = null;
                Long val3 = null;
                Long val4 = null;
                Long val5 = null;
                Long val6 = null;
                String text4 = null;
                Long val7 = null;
                Boolean boolVal = null;
                Double value = null;
                Double value2 = null;
                Boolean boolVal2 = null;
                Boolean boolVal3 = null;
                Long val8 = null;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                if (compositeDecoder.decodeSequentially()) {
                    str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                    idx |= 1;
                    text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                    idx |= 2;
                    text3 = (String) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text3);
                    idx |= 4;
                    val = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, val);
                    idx |= 8;
                    val2 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, val2);
                    idx |= 16;
                    val3 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, val3);
                    idx |= 32;
                    val4 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val4);
                    idx |= 64;
                    val5 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, LongSerializer.INSTANCE, val5);
                    idx |= 128;
                    val6 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 8, LongSerializer.INSTANCE, val6);
                    idx |= 256;
                    text4 = (String) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 9, StringSerializer.INSTANCE, text4);
                    idx |= 512;
                    val7 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 10, LongSerializer.INSTANCE, val7);
                    idx |= 1024;
                    boolVal = (Boolean) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 11, BooleanSerializer.INSTANCE, boolVal);
                    idx |= 2048;
                    value = (Double) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 12, DoubleSerializer.INSTANCE, value);
                    idx |= 4096;
                    value2 = (Double) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 13, DoubleSerializer.INSTANCE, value2);
                    idx |= 8192;
                    boolVal2 = (Boolean) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 14, BooleanSerializer.INSTANCE, boolVal2);
                    idx |= 16384;
                    boolVal3 = (Boolean) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, BooleanSerializer.INSTANCE, boolVal3);
                    idx |= 32768;
                    val8 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 16, LongSerializer.INSTANCE, val8);
                    idx |= 65536;
                } else {
                    while (flag) {
                        int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                        switch (index) {
                            case -1:
                                flag = false;
                                break;
                            case 0:
                                str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                                idx |= 1;
                                break;
                            case 1:
                                text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                                idx |= 2;
                                break;
                            case 2:
                                text3 = (String) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text3);
                                idx |= 4;
                                break;
                            case 3:
                                val = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, val);
                                idx |= 8;
                                break;
                            case 4:
                                val2 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, LongSerializer.INSTANCE, val2);
                                idx |= 16;
                                break;
                            case 5:
                                val3 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, val3);
                                idx |= 32;
                                break;
                            case 6:
                                val4 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val4);
                                idx |= 64;
                                break;
                            case 7:
                                val5 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, LongSerializer.INSTANCE, val5);
                                idx |= 128;
                                break;
                            case 8:
                                val6 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 8, LongSerializer.INSTANCE, val6);
                                idx |= 256;
                                break;
                            case 9:
                                text4 = (String) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 9, StringSerializer.INSTANCE, text4);
                                idx |= 512;
                                break;
                            case 10:
                                val7 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 10, LongSerializer.INSTANCE, val7);
                                idx |= 1024;
                                break;
                            case 11:
                                boolVal = (Boolean) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 11, BooleanSerializer.INSTANCE, boolVal);
                                idx |= 2048;
                                break;
                            case 12:
                                value = (Double) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 12, DoubleSerializer.INSTANCE, value);
                                idx |= 4096;
                                break;
                            case 13:
                                value2 = (Double) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 13, DoubleSerializer.INSTANCE, value2);
                                idx |= 8192;
                                break;
                            case 14:
                                boolVal2 = (Boolean) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 14, BooleanSerializer.INSTANCE, boolVal2);
                                idx |= 16384;
                                break;
                            case 15:
                                boolVal3 = (Boolean) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, BooleanSerializer.INSTANCE, boolVal3);
                                idx |= 32768;
                                break;
                            case 16:
                                val8 = (Long) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 16, LongSerializer.INSTANCE, val8);
                                idx |= 65536;
                                break;
                            default:
                                throw new UnknownFieldException(index);
                        }
                    }
                }

                compositeDecoder.endStructure(serialDescriptor);
                return new SecondaryHelper(
                    idx, str, text2, text3, val, val2, val3, val4, val5, val6, text4, val7,
                    boolVal, value, value2, boolVal2, boolVal3, val8, null
                );
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                return new KSerializer[]{
                    StringSerializer.INSTANCE,
                    StringSerializer.INSTANCE,
                    BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(BooleanSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE)
                };
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (SecondaryHelper) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }

            static {
                PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.utils.minecraft.skyblock.prices.ItemPrices.ItemMarketDataResponse",
                    INSTANCE,
                    17
                );
                pluginGeneratedSerialDescriptor.addElement("itemId", false);
                pluginGeneratedSerialDescriptor.addElement("itemName", false);
                pluginGeneratedSerialDescriptor.addElement("itemUuid", true);
                pluginGeneratedSerialDescriptor.addElement("price", true);
                pluginGeneratedSerialDescriptor.addElement("estimate", true);
                pluginGeneratedSerialDescriptor.addElement("baseEstimate", true);
                pluginGeneratedSerialDescriptor.addElement("componentValue", true);
                pluginGeneratedSerialDescriptor.addElement("toPurchaseAdd", true);
                pluginGeneratedSerialDescriptor.addElement("lbin", true);
                pluginGeneratedSerialDescriptor.addElement("lbinAuctionId", true);
                pluginGeneratedSerialDescriptor.addElement("secondLbin", true);
                pluginGeneratedSerialDescriptor.addElement("lbinExact", true);
                pluginGeneratedSerialDescriptor.addElement("exactVolume", true);
                pluginGeneratedSerialDescriptor.addElement("shortExactVolume", true);
                pluginGeneratedSerialDescriptor.addElement("trendingDown", true);
                pluginGeneratedSerialDescriptor.addElement("confident", true);
                pluginGeneratedSerialDescriptor.addElement("pricingEvaluatedAt", true);
                DESCRIPTOR = pluginGeneratedSerialDescriptor;
            }
        }

        public static final class Companion {
            public Companion() {
            }

            public final KSerializer createSerializer() {
                return SecondaryHelper.Serializer.INSTANCE;
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }
        }
    }
}
