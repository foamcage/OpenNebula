package zip.nebula.client.feature.mining.hotm;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.feature.mining.hotm.ui.HotmPlannerConfigHelper;

@Serializable
public final class HotmPlannerConfig {
    public static final HotmPlannerConfig.Companion COMPANION = new HotmPlannerConfig.Companion(null);
    public final int version;
    public final HotmPresetPlanType preset;
    public final HotmPlan customPlan;
    public final Map presetOverrides;
    public final List customPlans;
    public final String selectedCustomPlanId;
    public static final int COMPOSE_STABILITY = 0;
    public static final Lazy[] childSerializers;

    static {
        childSerializers = new Lazy[]{
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) HotmPlannerConfig::createSerializerAlt),
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) HotmPlannerConfig::createSerializer),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) HotmPlannerConfig::createSerializerSecondary),
            null
        };
    }

    public HotmPlannerConfig() {
        this(0, null, null, null, null, null, 63, null);
    }

    public HotmPlannerConfig(
        int seenMask,
        int version,
        HotmPresetPlanType preset,
        HotmPlan customPlan,
        Map presetOverrides,
        List customPlans,
        String selectedCustomPlanId,
        SerializationConstructorMarker serializationMarker
    ) {
        if ((0 & seenMask) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seenMask, 0, HotmPlannerConfig.Serializer.INSTANCE.getDescriptor());
        }
        super();
        this.version = (seenMask & 1) == 0 ? 2 : version;
        this.preset = (seenMask & 2) == 0 ? HotmPresetPlanType.DWARVEN_COMMISSIONS : preset;
        this.customPlan = (seenMask & 4) == 0 ? HotmTreePresets.INSTANCE.getDWARVEN_COMMISSIONS() : customPlan;
        this.presetOverrides = (seenMask & 8) == 0 ? MapsKt.emptyMap() : presetOverrides;
        this.customPlans = (seenMask & 16) == 0 ? CollectionsKt.emptyList() : customPlans;
        this.selectedCustomPlanId = (seenMask & 32) == 0 ? null : selectedCustomPlanId;
    }

    public HotmPlannerConfig(
        int version,
        HotmPresetPlanType preset,
        HotmPlan customPlan,
        Map presetOverrides,
        List customPlans,
        String selectedCustomPlanId,
        int defaultMask,
        DefaultConstructorMarker defaultMarker
    ) {
        if ((defaultMask & 1) != 0) {
            version = 2;
        }
        if ((defaultMask & 2) != 0) {
            preset = HotmPresetPlanType.DWARVEN_COMMISSIONS;
        }
        if ((defaultMask & 4) != 0) {
            customPlan = HotmTreePresets.INSTANCE.getDWARVEN_COMMISSIONS();
        }
        if ((defaultMask & 8) != 0) {
            presetOverrides = MapsKt.emptyMap();
        }
        if ((defaultMask & 16) != 0) {
            customPlans = CollectionsKt.emptyList();
        }
        if ((defaultMask & 32) != 0) {
            selectedCustomPlanId = null;
        }
        this(version, preset, customPlan, presetOverrides, customPlans, selectedCustomPlanId);
    }

    public HotmPlannerConfig(
        int version,
        HotmPresetPlanType preset,
        HotmPlan customPlan,
        Map presetOverrides,
        List customPlans,
        String selectedCustomPlanId
    ) {
        super();
        this.version = version;
        this.preset = preset;
        this.customPlan = customPlan;
        this.presetOverrides = presetOverrides;
        this.customPlans = customPlans;
        this.selectedCustomPlanId = selectedCustomPlanId;
    }

    public final HotmPlannerConfig getHotmPlanner() {
        return HotmPlannerConfigHelper.resetActivePresetOverride(this);
    }

    public static final KSerializer createSerializer() {
        return new LinkedHashMapSerializer(HotmPresetPlanType.Companion.getKSerializer(), HotmPlan.Serializer.INSTANCE);
    }

    public static final String resolveCustomPlan(int idx) {
        return "Custom Plan " + idx;
    }

    public final HotmPlannerConfig getHotmPlannerSecondary() {
        return HotmPlannerConfigHelper.deleteSelectedCustomPlan(this);
    }

    public final boolean isConfigReady() {
        return this.preset != HotmPresetPlanType.CUSTOM && this.presetOverrides.containsKey(this.preset);
    }

    public static final String resolveCustom(int idx) {
        return "custom-" + idx;
    }

    public static final Integer resolveCount(int idx) {
        return idx + 1;
    }

    public final String getText() {
        return HotmPlannerConfigHelper.resolveDisplayName(this);
    }

    public final HotmPlan getHotmPlan() {
        return HotmPlannerConfigHelper.resolveActivePlan(this);
    }

    public static HotmPlannerConfig copyWithDefaults(
        HotmPlannerConfig config,
        int version,
        HotmPresetPlanType preset,
        HotmPlan customPlan,
        Map presetOverrides,
        List customPlans,
        String selectedCustomPlanId,
        int mask,
        Object handler
    ) {
        int resolvedVersion = (mask & 1) != 0 ? config.version : version;
        HotmPresetPlanType resolvedPreset = (mask & 2) != 0 ? config.preset : preset;
        HotmPlan resolvedPlan = (mask & 4) != 0 ? config.customPlan : customPlan;
        Map resolvedOverrides = (mask & 8) != 0 ? config.presetOverrides : presetOverrides;
        List resolvedCustomPlans = (mask & 16) != 0 ? config.customPlans : customPlans;
        String resolvedSelectedId = (mask & 32) != 0 ? config.selectedCustomPlanId : selectedCustomPlanId;
        return config.copy(resolvedVersion, resolvedPreset, resolvedPlan, resolvedOverrides, resolvedCustomPlans, resolvedSelectedId);
    }

    public static final String resolveCustomSecondary(int idx) {
        return "custom-" + idx;
    }

    public final HotmPlannerConfig copy(
        int version,
        HotmPresetPlanType preset,
        HotmPlan customPlan,
        Map presetOverrides,
        List customPlans,
        String selectedCustomPlanId
    ) {
        return new HotmPlannerConfig(version, preset, customPlan, presetOverrides, customPlans, selectedCustomPlanId);
    }

    public final Map getPresetOverrides() {
        return this.presetOverrides;
    }

    public final String getSelectedCustomPlanId() {
        return this.selectedCustomPlanId;
    }

    public final HotmPresetPlanType getPreset() {
        return this.preset;
    }

    public static final Lazy[] getChildSerializers() {
        return childSerializers;
    }

    public static HotmPlannerConfig copyWithDefaults(
        HotmPlannerConfig config,
        String name,
        HotmPlan plan,
        int mask,
        Object handler
    ) {
        String resolvedName = (mask & 1) != 0 ? null : name;
        HotmPlan resolvedPlan = (mask & 2) != 0 ? new HotmPlan(0, null, null, null, null, null, 63, null) : plan;
        return config.resolveHotmPlanner(resolvedName, resolvedPlan);
    }

    public final HotmPlannerConfig resolveHotmPlanner(String name) {
        return HotmPlannerConfigHelper.renameSelectedCustomPlan(this, name);
    }

    public final HotmPlannerConfig getHotmPlannerAlt() {
        return HotmPlannerConfigHelper.normalize(this);
    }

    public final List getCustomPlans() {
        return this.customPlans;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof HotmPlannerConfig that)) {
            return false;
        }
        return this.version == that.version
            && this.preset == that.preset
            && Objects.equals(this.customPlan, that.customPlan)
            && Objects.equals(this.presetOverrides, that.presetOverrides)
            && Objects.equals(this.customPlans, that.customPlans)
            && Objects.equals(this.selectedCustomPlanId, that.selectedCustomPlanId);
    }

    @Override
    public String toString() {
        return "HotmPlannerConfig(version="
            + this.version
            + ", preset="
            + this.preset
            + ", customPlan="
            + this.customPlan
            + ", presetOverrides="
            + this.presetOverrides
            + ", customPlans="
            + this.customPlans
            + ", selectedCustomPlanId="
            + this.selectedCustomPlanId
            + ")";
    }

    @Override
    public int hashCode() {
        int result = Integer.hashCode(this.version);
        result = result * 31 + this.preset.hashCode();
        result = result * 31 + this.customPlan.hashCode();
        result = result * 31 + this.presetOverrides.hashCode();
        result = result * 31 + this.customPlans.hashCode();
        return result * 31 + (this.selectedCustomPlanId == null ? 0 : this.selectedCustomPlanId.hashCode());
    }

    public static final Integer resolveCountSecondary(int idx) {
        return idx + 1;
    }

    public static final KSerializer createSerializerSecondary() {
        return new ArrayListSerializer(HotmSavedPlan.Serializer.INSTANCE);
    }

    public final HotmPlannerConfig resolveHotmPlanner(String name, HotmPlan plan) {
        return HotmPlannerConfigHelper.createCustomPlan(this, name, plan);
    }

    public final HotmSavedPlan getHotmSaved() {
        return HotmPlannerConfigHelper.findSelectedCustomPlan(this);
    }

    @JvmStatic
    public static final void writeSelf(
        HotmPlannerConfig self,
        CompositeEncoder output,
        SerialDescriptor serialDesc
    ) {
        Lazy[] serializers = childSerializers;
        if (output.shouldEncodeElementDefault(serialDesc, 0) || self.version != 2) {
            output.encodeIntElement(serialDesc, 0, self.version);
        }
        if (output.shouldEncodeElementDefault(serialDesc, 1) || self.preset != HotmPresetPlanType.DWARVEN_COMMISSIONS) {
            output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy) serializers[1].getValue(), self.preset);
        }
        if (output.shouldEncodeElementDefault(serialDesc, 2) || !Objects.equals(self.customPlan, HotmTreePresets.INSTANCE.getDWARVEN_COMMISSIONS())) {
            output.encodeSerializableElement(serialDesc, 2, HotmPlan.Serializer.INSTANCE, self.customPlan);
        }
        if (output.shouldEncodeElementDefault(serialDesc, 3) || !Objects.equals(self.presetOverrides, MapsKt.emptyMap())) {
            output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy) serializers[3].getValue(), self.presetOverrides);
        }
        if (output.shouldEncodeElementDefault(serialDesc, 4) || !Objects.equals(self.customPlans, CollectionsKt.emptyList())) {
            output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy) serializers[4].getValue(), self.customPlans);
        }
        if (output.shouldEncodeElementDefault(serialDesc, 5) || self.selectedCustomPlanId != null) {
            output.encodeNullableSerializableElement(serialDesc, 5, StringSerializer.INSTANCE, self.selectedCustomPlanId);
        }
    }

    public static final KSerializer createSerializerAlt() {
        return HotmPresetPlanType.Companion.getKSerializer();
    }

    public static final Integer resolveCountAlt(int idx) {
        return idx + 1;
    }

    public final HotmPlannerConfig resolveHotmPlannerAlt(HotmPlan plan) {
        return HotmPlannerConfigHelper.updateActivePlan(this, plan);
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final KSerializer createSerializer() {
            return HotmPlannerConfig.Serializer.INSTANCE;
        }
    }

    @Deprecated(
        message = "This synthesized declaration should not be used directly",
        level = DeprecationLevel.HIDDEN
    )
    public static final class Serializer implements GeneratedSerializer {
        public static final HotmPlannerConfig.Serializer INSTANCE = new HotmPlannerConfig.Serializer();
        public static final SerialDescriptor DESCRIPTOR;

        static {
            PluginGeneratedSerialDescriptor descriptor = new PluginGeneratedSerialDescriptor(
                "zip.nebula.client.feature.mining.HotmPlannerConfig",
                INSTANCE,
                6
            );
            descriptor.addElement("version", true);
            descriptor.addElement("preset", true);
            descriptor.addElement("customPlan", true);
            descriptor.addElement("presetOverrides", true);
            descriptor.addElement("customPlans", true);
            descriptor.addElement("selectedCustomPlanId", true);
            DESCRIPTOR = descriptor;
        }

        public final HotmPlannerConfig deserializeTyped(Decoder decoder) {
            SerialDescriptor descriptor = DESCRIPTOR;
            CompositeDecoder input = decoder.beginStructure(descriptor);
            Lazy[] serializers = HotmPlannerConfig.getChildSerializers();
            int seenMask = 0;
            int version = 0;
            HotmPresetPlanType preset = null;
            HotmPlan customPlan = null;
            Map presetOverrides = null;
            List customPlans = null;
            String selectedCustomPlanId = null;
            if (input.decodeSequentially()) {
                version = input.decodeIntElement(descriptor, 0);
                seenMask |= 1;
                preset = (HotmPresetPlanType) input.decodeSerializableElement(descriptor, 1, (DeserializationStrategy) serializers[1].getValue(), preset);
                seenMask |= 2;
                customPlan = (HotmPlan) input.decodeSerializableElement(descriptor, 2, HotmPlan.Serializer.INSTANCE, customPlan);
                seenMask |= 4;
                presetOverrides = (Map) input.decodeSerializableElement(descriptor, 3, (DeserializationStrategy) serializers[3].getValue(), presetOverrides);
                seenMask |= 8;
                customPlans = (List) input.decodeSerializableElement(descriptor, 4, (DeserializationStrategy) serializers[4].getValue(), customPlans);
                seenMask |= 16;
                selectedCustomPlanId = (String) input.decodeNullableSerializableElement(descriptor, 5, StringSerializer.INSTANCE, selectedCustomPlanId);
                seenMask |= 32;
            } else {
                boolean decoding = true;
                while (decoding) {
                    int elementIndex = input.decodeElementIndex(descriptor);
                    switch (elementIndex) {
                        case -1 -> decoding = false;
                        case 0 -> {
                            version = input.decodeIntElement(descriptor, 0);
                            seenMask |= 1;
                        }
                        case 1 -> {
                            preset = (HotmPresetPlanType) input.decodeSerializableElement(descriptor, 1, (DeserializationStrategy) serializers[1].getValue(), preset);
                            seenMask |= 2;
                        }
                        case 2 -> {
                            customPlan = (HotmPlan) input.decodeSerializableElement(descriptor, 2, HotmPlan.Serializer.INSTANCE, customPlan);
                            seenMask |= 4;
                        }
                        case 3 -> {
                            presetOverrides = (Map) input.decodeSerializableElement(descriptor, 3, (DeserializationStrategy) serializers[3].getValue(), presetOverrides);
                            seenMask |= 8;
                        }
                        case 4 -> {
                            customPlans = (List) input.decodeSerializableElement(descriptor, 4, (DeserializationStrategy) serializers[4].getValue(), customPlans);
                            seenMask |= 16;
                        }
                        case 5 -> {
                            selectedCustomPlanId = (String) input.decodeNullableSerializableElement(descriptor, 5, StringSerializer.INSTANCE, selectedCustomPlanId);
                            seenMask |= 32;
                        }
                        default -> throw new UnknownFieldException(elementIndex);
                    }
                }
            }
            input.endStructure(descriptor);
            return new HotmPlannerConfig(seenMask, version, preset, customPlan, presetOverrides, customPlans, selectedCustomPlanId, null);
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
            this.serializeTyped(encoder, (HotmPlannerConfig) obj);
        }

        public final void serializeTyped(Encoder encoder, HotmPlannerConfig value) {
            SerialDescriptor descriptor = DESCRIPTOR;
            CompositeEncoder output = encoder.beginStructure(descriptor);
            HotmPlannerConfig.writeSelf(value, output, descriptor);
            output.endStructure(descriptor);
        }

        @Override
        public final KSerializer[] childSerializers() {
            Lazy[] serializers = HotmPlannerConfig.getChildSerializers();
            return new KSerializer[]{
                IntSerializer.INSTANCE,
                (KSerializer) serializers[1].getValue(),
                HotmPlan.Serializer.INSTANCE,
                (KSerializer) serializers[3].getValue(),
                (KSerializer) serializers[4].getValue(),
                BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE)
            };
        }
    }
}
