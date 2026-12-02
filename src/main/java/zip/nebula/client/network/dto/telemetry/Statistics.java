package zip.nebula.client.network.dto.telemetry;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.datetime.serializers.LocalDateSerializer;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;

@Serializable
public final class Statistics {
    public static final Statistics.CompanionAlt Companion = new Statistics.CompanionAlt(null);
    public final Map timeMacroed;
    public final long totalTimeMacroed;
    public final Map macroStarts;
    public final int totalMacroStarts;
    public final Map failsafes;
    public final int totalFailsafes;
    public final Map expGained;
    public final double totalExpGained;
    public final Map profit;
    public final double totalProfit;
    public final Map dailyTimeMacroed;
    public static final Lazy[] $childSerializers;

    public static final KSerializer _childSerializers$_anonymous_$0() {
        return new LinkedHashMapSerializer(StringSerializer.INSTANCE, IntSerializer.INSTANCE);
    }

    public static final Lazy[] childSerializers() {
        return $childSerializers;
    }

    public static final KSerializer _childSerializers$_anonymous_() {
        return new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE);
    }

    public static final KSerializer _childSerializers$_anonymous_$4() {
        return new LinkedHashMapSerializer(
            LocalDateSerializer.INSTANCE,
            new LinkedHashMapSerializer(StringSerializer.INSTANCE, LongSerializer.INSTANCE)
        );
    }

    public static final KSerializer _childSerializers$_anonymous_$3() {
        return new LinkedHashMapSerializer(StringSerializer.INSTANCE, DoubleSerializer.INSTANCE);
    }

    public static final KSerializer _childSerializers$_anonymous_$2() {
        return new LinkedHashMapSerializer(StringSerializer.INSTANCE, DoubleSerializer.INSTANCE);
    }

    public static final KSerializer _childSerializers$_anonymous_$1() {
        return new LinkedHashMapSerializer(StringSerializer.INSTANCE, IntSerializer.INSTANCE);
    }

    @JvmStatic
    public static final void write$Self$zip_nebula_protocol(
        Statistics statistics,
        CompositeEncoder compositeEncoder,
        SerialDescriptor serialDescriptor
    ) {
        Lazy[] lazys = $childSerializers;
        compositeEncoder.encodeSerializableElement(
            serialDescriptor, 0, (SerializationStrategy) lazys[0].getValue(), statistics.timeMacroed
        );
        compositeEncoder.encodeLongElement(serialDescriptor, 1, statistics.totalTimeMacroed);
        compositeEncoder.encodeSerializableElement(
            serialDescriptor, 2, (SerializationStrategy) lazys[2].getValue(), statistics.macroStarts
        );
        compositeEncoder.encodeIntElement(serialDescriptor, 3, statistics.totalMacroStarts);
        compositeEncoder.encodeSerializableElement(
            serialDescriptor, 4, (SerializationStrategy) lazys[4].getValue(), statistics.failsafes
        );
        compositeEncoder.encodeIntElement(serialDescriptor, 5, statistics.totalFailsafes);
        compositeEncoder.encodeSerializableElement(
            serialDescriptor, 6, (SerializationStrategy) lazys[6].getValue(), statistics.expGained
        );
        compositeEncoder.encodeDoubleElement(serialDescriptor, 7, statistics.totalExpGained);
        compositeEncoder.encodeSerializableElement(
            serialDescriptor, 8, (SerializationStrategy) lazys[8].getValue(), statistics.profit
        );
        compositeEncoder.encodeDoubleElement(serialDescriptor, 9, statistics.totalProfit);
        compositeEncoder.encodeSerializableElement(
            serialDescriptor, 10, (SerializationStrategy) lazys[10].getValue(), statistics.dailyTimeMacroed
        );
    }

    public final Map getTimeMacroed() {
        return this.timeMacroed;
    }

    public final double getTotalProfit() {
        return this.totalProfit;
    }

    public final long getTotalTimeMacroed() {
        return this.totalTimeMacroed;
    }

    public final int getTotalFailsafes() {
        return this.totalFailsafes;
    }

    public final Map getDailyTimeMacroed() {
        return this.dailyTimeMacroed;
    }

    public final int getTotalMacroStarts() {
        return this.totalMacroStarts;
    }

    public final double getTotalExpGained() {
        return this.totalExpGained;
    }

    public Statistics(
        Map timeMacroed2,
        long totalTimeMacroed2,
        Map macroStarts2,
        int totalMacroStarts2,
        Map failsafes2,
        int totalFailsafes2,
        Map expGained2,
        double totalExpGained2,
        Map profit2,
        double totalProfit2,
        Map dailyTimeMacroed2
    ) {
        this.timeMacroed = timeMacroed2 != null ? timeMacroed2 : new LinkedHashMap();
        this.totalTimeMacroed = totalTimeMacroed2;
        this.macroStarts = macroStarts2 != null ? macroStarts2 : new LinkedHashMap();
        this.totalMacroStarts = totalMacroStarts2;
        this.failsafes = failsafes2 != null ? failsafes2 : new LinkedHashMap();
        this.totalFailsafes = totalFailsafes2;
        this.expGained = expGained2 != null ? expGained2 : new LinkedHashMap();
        this.totalExpGained = totalExpGained2;
        this.profit = profit2 != null ? profit2 : new LinkedHashMap();
        this.totalProfit = totalProfit2;
        this.dailyTimeMacroed = dailyTimeMacroed2 != null ? dailyTimeMacroed2 : new LinkedHashMap();
    }

    public static Statistics empty() {
        return new Statistics(
            new LinkedHashMap(),
            0L,
            new LinkedHashMap(),
            0,
            new LinkedHashMap(),
            0,
            new LinkedHashMap(),
            0.0,
            new LinkedHashMap(),
            0.0,
            new LinkedHashMap()
        );
    }

    public Statistics(
        int idx,
        Map timeMacroed2,
        long totalTimeMacroed2,
        Map macroStarts2,
        int totalMacroStarts2,
        Map failsafes2,
        int totalFailsafes2,
        Map expGained2,
        double totalExpGained2,
        Map profit2,
        double totalProfit2,
        Map dailyTimeMacroed2,
        SerializationConstructorMarker serializationMarker
    ) {
        super();
        this.timeMacroed = timeMacroed2 != null ? timeMacroed2 : new LinkedHashMap();
        this.totalTimeMacroed = totalTimeMacroed2;
        this.macroStarts = macroStarts2 != null ? macroStarts2 : new LinkedHashMap();
        this.totalMacroStarts = totalMacroStarts2;
        this.failsafes = failsafes2 != null ? failsafes2 : new LinkedHashMap();
        this.totalFailsafes = totalFailsafes2;
        this.expGained = expGained2 != null ? expGained2 : new LinkedHashMap();
        this.totalExpGained = totalExpGained2;
        this.profit = profit2 != null ? profit2 : new LinkedHashMap();
        this.totalProfit = totalProfit2;
        this.dailyTimeMacroed = dailyTimeMacroed2 != null ? dailyTimeMacroed2 : new LinkedHashMap();
    }

    static {
        Lazy[] lazys = new Lazy[]{
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) Statistics::_childSerializers$_anonymous_),
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) Statistics::_childSerializers$_anonymous_$0),
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) Statistics::_childSerializers$_anonymous_$1),
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) Statistics::_childSerializers$_anonymous_$2),
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) Statistics::_childSerializers$_anonymous_$3),
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) Statistics::_childSerializers$_anonymous_$4)
        };
        $childSerializers = lazys;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Statistics that)) {
            return false;
        }
        return Objects.equals(this.timeMacroed, that.timeMacroed)
            && this.totalTimeMacroed == that.totalTimeMacroed
            && Objects.equals(this.macroStarts, that.macroStarts)
            && this.totalMacroStarts == that.totalMacroStarts
            && Objects.equals(this.failsafes, that.failsafes)
            && this.totalFailsafes == that.totalFailsafes
            && Objects.equals(this.expGained, that.expGained)
            && Double.compare(this.totalExpGained, that.totalExpGained) == 0
            && Objects.equals(this.profit, that.profit)
            && Double.compare(this.totalProfit, that.totalProfit) == 0
            && Objects.equals(this.dailyTimeMacroed, that.dailyTimeMacroed);
    }

    @Override
    public String toString() {
        return "Statistics(timeMacroed=" + this.timeMacroed
            + ", totalTimeMacroed=" + this.totalTimeMacroed
            + ", macroStarts=" + this.macroStarts
            + ", totalMacroStarts=" + this.totalMacroStarts
            + ", failsafes=" + this.failsafes
            + ", totalFailsafes=" + this.totalFailsafes
            + ", expGained=" + this.expGained
            + ", totalExpGained=" + this.totalExpGained
            + ", profit=" + this.profit
            + ", totalProfit=" + this.totalProfit
            + ", dailyTimeMacroed=" + this.dailyTimeMacroed
            + ")";
    }

    @Override
    public int hashCode() {
        int idx = this.timeMacroed.hashCode();
        idx = idx * 31 + Long.hashCode(this.totalTimeMacroed);
        idx = idx * 31 + this.macroStarts.hashCode();
        idx = idx * 31 + Integer.hashCode(this.totalMacroStarts);
        idx = idx * 31 + this.failsafes.hashCode();
        idx = idx * 31 + Integer.hashCode(this.totalFailsafes);
        idx = idx * 31 + this.expGained.hashCode();
        idx = idx * 31 + Double.hashCode(this.totalExpGained);
        idx = idx * 31 + this.profit.hashCode();
        idx = idx * 31 + Double.hashCode(this.totalProfit);
        return idx * 31 + this.dailyTimeMacroed.hashCode();
    }

    public static final class CompanionAlt {
        public CompanionAlt() {
        }

        public CompanionAlt(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final KSerializer serializer() {
            return Statistics.Serializer.INSTANCE;
        }
    }

    @Deprecated(
        message = "This synthesized declaration should not be used directly",
        level = DeprecationLevel.HIDDEN
    )
    public static final class Serializer implements GeneratedSerializer {
        public static final Statistics.Serializer INSTANCE = new Statistics.Serializer();
        public static final SerialDescriptor descriptor;

        static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                "zip.nebula.client.Statistics",
                INSTANCE,
                11
            );
            pluginGeneratedSerialDescriptor.addElement("timeMacroed", false);
            pluginGeneratedSerialDescriptor.addElement("totalTimeMacroed", false);
            pluginGeneratedSerialDescriptor.addElement("macroStarts", false);
            pluginGeneratedSerialDescriptor.addElement("totalMacroStarts", false);
            pluginGeneratedSerialDescriptor.addElement("failsafes", false);
            pluginGeneratedSerialDescriptor.addElement("totalFailsafes", false);
            pluginGeneratedSerialDescriptor.addElement("expGained", false);
            pluginGeneratedSerialDescriptor.addElement("totalExpGained", false);
            pluginGeneratedSerialDescriptor.addElement("profit", false);
            pluginGeneratedSerialDescriptor.addElement("totalProfit", false);
            pluginGeneratedSerialDescriptor.addElement("dailyTimeMacroed", false);
            descriptor = pluginGeneratedSerialDescriptor;
        }

        @Override
        public final SerialDescriptor getDescriptor() {
            return descriptor;
        }

        public final Statistics deserialize(Decoder decoder) {
            SerialDescriptor serialDescriptor = descriptor;
            boolean flag = true;
            int idx = 0;
            Map map = null;
            long val = 0L;
            Map map2 = null;
            int index = 0;
            Map map3 = null;
            int index2 = 0;
            Map map4 = null;
            double value = 0.0;
            Map map5 = null;
            double value2 = 0.0;
            Map map6 = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] lazys = Statistics.childSerializers();
            if (compositeDecoder.decodeSequentially()) {
                map = (Map) compositeDecoder.decodeSerializableElement(
                    serialDescriptor, 0, (DeserializationStrategy) lazys[0].getValue(), map
                );
                idx |= 1;
                val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
                idx |= 2;
                map2 = (Map) compositeDecoder.decodeSerializableElement(
                    serialDescriptor, 2, (DeserializationStrategy) lazys[2].getValue(), map2
                );
                idx |= 4;
                index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                idx |= 8;
                map3 = (Map) compositeDecoder.decodeSerializableElement(
                    serialDescriptor, 4, (DeserializationStrategy) lazys[4].getValue(), map3
                );
                idx |= 16;
                index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
                idx |= 32;
                map4 = (Map) compositeDecoder.decodeSerializableElement(
                    serialDescriptor, 6, (DeserializationStrategy) lazys[6].getValue(), map4
                );
                idx |= 64;
                value = compositeDecoder.decodeDoubleElement(serialDescriptor, 7);
                idx |= 128;
                map5 = (Map) compositeDecoder.decodeSerializableElement(
                    serialDescriptor, 8, (DeserializationStrategy) lazys[8].getValue(), map5
                );
                idx |= 256;
                value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 9);
                idx |= 512;
                map6 = (Map) compositeDecoder.decodeSerializableElement(
                    serialDescriptor, 10, (DeserializationStrategy) lazys[10].getValue(), map6
                );
                idx |= 1024;
            } else {
                while (flag) {
                    int index3 = compositeDecoder.decodeElementIndex(serialDescriptor);
                    switch (index3) {
                        case -1:
                            flag = false;
                            break;
                        case 0:
                            map = (Map) compositeDecoder.decodeSerializableElement(
                                serialDescriptor, 0, (DeserializationStrategy) lazys[0].getValue(), map
                            );
                            idx |= 1;
                            break;
                        case 1:
                            val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
                            idx |= 2;
                            break;
                        case 2:
                            map2 = (Map) compositeDecoder.decodeSerializableElement(
                                serialDescriptor, 2, (DeserializationStrategy) lazys[2].getValue(), map2
                            );
                            idx |= 4;
                            break;
                        case 3:
                            index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                            idx |= 8;
                            break;
                        case 4:
                            map3 = (Map) compositeDecoder.decodeSerializableElement(
                                serialDescriptor, 4, (DeserializationStrategy) lazys[4].getValue(), map3
                            );
                            idx |= 16;
                            break;
                        case 5:
                            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
                            idx |= 32;
                            break;
                        case 6:
                            map4 = (Map) compositeDecoder.decodeSerializableElement(
                                serialDescriptor, 6, (DeserializationStrategy) lazys[6].getValue(), map4
                            );
                            idx |= 64;
                            break;
                        case 7:
                            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 7);
                            idx |= 128;
                            break;
                        case 8:
                            map5 = (Map) compositeDecoder.decodeSerializableElement(
                                serialDescriptor, 8, (DeserializationStrategy) lazys[8].getValue(), map5
                            );
                            idx |= 256;
                            break;
                        case 9:
                            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 9);
                            idx |= 512;
                            break;
                        case 10:
                            map6 = (Map) compositeDecoder.decodeSerializableElement(
                                serialDescriptor, 10, (DeserializationStrategy) lazys[10].getValue(), map6
                            );
                            idx |= 1024;
                            break;
                        default:
                            throw new UnknownFieldException(index3);
                    }
                }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new Statistics(idx, map, val, map2, index, map3, index2, map4, value, map5, value2, map6, null);
        }

        @Override
        public void serialize(Encoder encoder, Object obj) {
            this.serialize(encoder, (Statistics) obj);
        }

        public final void serialize(Encoder encoder, Statistics statistics) {
            SerialDescriptor serialDescriptor = descriptor;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            Statistics.write$Self$zip_nebula_protocol(statistics, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
        }

        @Override
        public final KSerializer[] childSerializers() {
            Lazy[] lazys = Statistics.childSerializers();
            return new KSerializer[]{
                (KSerializer) lazys[0].getValue(),
                LongSerializer.INSTANCE,
                (KSerializer) lazys[2].getValue(),
                IntSerializer.INSTANCE,
                (KSerializer) lazys[4].getValue(),
                IntSerializer.INSTANCE,
                (KSerializer) lazys[6].getValue(),
                DoubleSerializer.INSTANCE,
                (KSerializer) lazys[8].getValue(),
                DoubleSerializer.INSTANCE,
                (KSerializer) lazys[10].getValue()
            };
        }
    }
}
