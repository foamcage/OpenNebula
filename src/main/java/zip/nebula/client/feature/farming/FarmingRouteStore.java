package zip.nebula.client.feature.farming;

import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.route.FarmEditorFeature;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.feature.farming.route.FarmingRouteStoreOps;
import zip.nebula.client.feature.farming.route.FarmingRouteStoreSyncRenderer;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.JsonUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class FarmingRouteStore {
    public static final FarmingRouteStore INSTANCE = new FarmingRouteStore();
    public static final Json json = JsonUtils.json((Function1) b -> FarmingRouteStore.onJsonBuilder((JsonBuilder) b));
    public static final long TIMESTAMP = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(1, DurationUnit.MINUTES);
    public static final long TIMESTAMP_SECONDARY = DurationKt.toDuration(30, DurationUnit.SECONDS);
    public static final long TIMESTAMP_FALLBACK = DurationKt.toDuration(2, DurationUnit.MINUTES);
    public static FarmingRouteStore.FarmingSetupsData farmingSetupsData = new FarmingRouteStore.FarmingSetupsData(null, null, null, null, null, 31, null);
    public static String label;
    public static long timestamp;
    public static boolean ENABLED;
    public static TimeMark timeMark;
    public static TimeMark timeMarkPrimary;
    public static TimeMark timeMarkSecondary;
    public static final Map lookupMap = new LinkedHashMap();
    public static final Color TINT_COLOR = new Color(16733695);
    public static final Color TINT_COLOR_PRIMARY = new Color(10980346);
    public static final Color TINT_COLOR_SECONDARY = new Color(12616956);
    public static final Color TINT_COLOR_FALLBACK = new Color(10552515);
    public static final Color TINT_COLOR_EXTRA = new Color(9133302);
    public static final Color TINT_COLOR_AUX = new Color(15050059);
    public static final Color TINT_COLOR_NEXT = new Color(15324671);
    public static final Color TINT_COLOR_ALT = new Color(16733525);

    public final Float getFactor() {
        return farmingSetupsData.getGardenSpawnYaw();
    }

    public final FarmSetup resolveFarmSetupForLabel(String str, SkyblockCropType skyblockCropType) {
        return FarmingRouteStoreOps.createFarmSetup(this, str, skyblockCropType);
    }

    public final Object resolvePayloadForLabel(String str) {
        return FarmingRouteStoreOps.selectSetupResult(this, str);
    }

    public final boolean isReady() {
        return Objects.equals(label, SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT());
    }

    public static final Comparable resolveComparableForRatio(float floatVal, Triple triple) {
        return Math.abs(Rotation.COMPANION.resolveFactorAlt(((FarmingRouteLane) triple.getSecond()).getFrom().getRotation().getYaw() - floatVal));
    }

    public final FarmSetup transformFarmSetup(FarmSetup farmSetup) {
        return FarmingRouteStoreOps.replaceSetup(this, farmSetup);
    }

    public final Object resolvePayloadForLabelPrimary(String str) {
        return FarmingRouteStoreOps.deleteSetupResult(this, str);
    }

    public final void applyCount(int idx) {
        FarmingRouteStoreOps.removePestTrap(this, idx);
    }

    public final List getItems() {
        return farmingSetupsData.getSetups();
    }

    public final Map getLookupMap() {
        return farmingSetupsData.getPestTraps();
    }

    public final Object computePayload(FarmingPosition farmingPosition) {
        return FarmingRouteStoreOps.mutateSelectedSetupResult(this, (Function1) s -> FarmingRouteStore.computeFarmSetup(farmingPosition, (FarmSetup) s));
    }

    public static final Comparable computeComparable(SkyblockCropType skyblockCropType, Triple triple) {
        return skyblockCropType == null || ((FarmSetup) triple.getFirst()).getFarmType() != skyblockCropType;
    }

    public final Color getTINT_COLOR_SECONDARY() {
        return TINT_COLOR_SECONDARY;
    }

    public final void applyCount(int idx, FarmingPosition farmingPosition) {
        FarmingRouteStoreOps.putPestTrap(this, idx, farmingPosition);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        if (!receive.getMessage().getString().startsWith("Your spawn location has been set!")) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            this.applyFarmingPosition(FarmRouteUtils.toRoutePos(MobHeadTextureUtil.resolveBlockPosForEntity(player)), player.getYRot());
        }
    }

    public final FarmingRouteSnapshot computeFarmingRouteSnapshot(FarmSetup farmSetup) {
        return FarmingRouteStoreSyncRenderer.computeSnapshot(farmSetup);
    }

    public final Object resolvePayloadForCount(int idx) {
        return FarmingRouteStoreOps.mutateSelectedSetupResult(this, (Function1) s -> FarmingRouteStore.resolveFarmSetupForCount(idx, (FarmSetup) s));
    }

    public final FarmSetup getFarmSetup() {
        return FarmingRouteStoreOps.findSpawnSetup(this);
    }

    public final boolean isReadyPrimary() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
        return pos != null && Objects.equals(pos, INSTANCE.getBlockPosPrimary());
    }

    public static final FarmSetup computeFarmSetup(FarmingNode farmingNode, Integer intVal, FarmSetup farmSetup) {
        return FarmingRouteStoreOps.insertNode(farmingNode, intVal, farmSetup);
    }

    public final Object resolvePayloadForLabel(String str, String str2) {
        return FarmingRouteStoreOps.renameSetupResult(this, str, str2);
    }

    public static final Unit onJsonBuilder(JsonBuilder jsonBuilder) {
        jsonBuilder.setIgnoreUnknownKeys(true);
        return Unit.INSTANCE;
    }

    public final FarmSetup resolveFarmSetupForVec(Vec3 vec) {
        return FarmingRouteStoreOps.resolveFarmSetupForVec(this, vec);
    }

    public static final String transformLabel(String str, int idx) {
        return idx == 1 ? str : str + "-" + idx;
    }

    public final void applyRenderDEvent(Render3DEvent render3DEvent, FarmSetup farmSetup, boolean flag, Set set) {
        FarmingRouteStoreSyncRenderer.renderFarmSetup(this, render3DEvent, farmSetup, flag, set);
    }

    public final FarmingPosition getFarmingPosition() {
        return farmingSetupsData.getGardenSpawn();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!FarmingMacroFeature.INSTANCE.getRenderFarmingNodes() && !FarmEditorFeature.INSTANCE.isUiState()) {
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN
            || SkyBlockProfileTracker.INSTANCE.isProfileReady()
            || MinecraftAccessor.getPlayer() == null) {
            return;
        }
        FarmSetup farmSetupPrimary = this.getFarmSetupPrimary();
        if (farmSetupPrimary != null) {
            processFarmingRouteStore(this, render3DEvent, farmSetupPrimary, false, null, 12, null);
        }
    }

    public final Object resolvePayloadForCount(int idx, FarmingNode farmingNode) {
        return FarmingRouteStoreOps.mutateSelectedSetupResult(this, (Function1) s -> FarmingRouteStore.resolveFarmSetupForCount(idx, farmingNode, (FarmSetup) s));
    }

    public final boolean isReadySecondary() {
        return this.isReady()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN
            && TabListStateTracker.INSTANCE.getNestedState() != null
            && !SkyBlockProfileTracker.INSTANCE.isProfileReady();
    }

    public static final FarmSetup resolveFarmSetupForCount(int idx, FarmingNode farmingNode, FarmSetup farmSetup) {
        return FarmingRouteStoreOps.updateNodeAt(idx, farmingNode, farmSetup);
    }

    public final Color getTINT_COLOR_EXTRA() {
        return TINT_COLOR_EXTRA;
    }

    public final boolean isReadyFallback() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
        return pos != null && Objects.equals(pos, INSTANCE.getBlockPos());
    }

    public final void applyFarmingPosition(FarmingPosition farmingPosition, float floatVal) {
        this.updateSetupsData(
            FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                farmingSetupsData, null, farmingPosition, FarmRouteUtils.normalizeRoundedYaw(floatVal), null, null, 25, null
            )
        );
    }

    public static final FarmSetup computeFarmSetup(FarmingPosition farmingPosition, FarmSetup farmSetup) {
        return FarmingRouteStoreOps.updateRewarp(farmingPosition, farmSetup);
    }

    public final FarmSetup getFarmSetupPrimary() {
        return FarmingRouteStoreOps.findSelectedOrFirstSetup();
    }

    public static void processFarmingRouteStore(
        FarmingRouteStore farmingRouteStore, Render3DEvent render3DEvent, FarmSetup farmSetup, boolean flag, Set set, int idx, Object obj
    ) {
        if ((idx & 4) != 0) {
            flag = false;
        }
        if ((idx & 8) != 0) {
            set = SetsKt.emptySet();
        }
        farmingRouteStore.applyRenderDEvent(render3DEvent, farmSetup, flag, set);
    }

    public final BlockPos getBlockPos() {
        FarmSetup farmSetupPrimary = this.getFarmSetupPrimary();
        if (farmSetupPrimary == null) {
            return null;
        }
        FarmingPosition farmingPosition = farmSetupPrimary.getFarmingPosition();
        return farmingPosition != null ? farmingPosition.getBlockPos() : null;
    }

    public final Object resolvePayloadForFarmingNode(FarmingNode farmingNode, Integer intVal) {
        return FarmingRouteStoreOps.mutateSelectedSetupResult(this, (Function1) s -> FarmingRouteStore.computeFarmSetup(farmingNode, intVal, (FarmSetup) s));
    }

    @Subscribe
    public final void onPre(MinecraftTickEvent.Pre pre) {
        FarmingRouteStoreSyncRenderer.handleTickPre();
    }

    public static Object computePayload(FarmingRouteStore farmingRouteStore, FarmingNode farmingNode, Integer intVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            intVal = null;
        }
        return farmingRouteStore.resolvePayloadForFarmingNode(farmingNode, intVal);
    }

    public static final Integer resolveIndexForCount(int idx) {
        return idx + 1;
    }

    public static final FarmSetup resolveFarmSetupForCount(int idx, FarmSetup farmSetup) {
        return FarmingRouteStoreOps.removeNodeAt(idx, farmSetup);
    }

    public final BlockPos getBlockPosPrimary() {
        FarmSetup farmSetupPrimary = this.getFarmSetupPrimary();
        if (farmSetupPrimary == null) {
            return null;
        }
        FarmingPosition rewarp = farmSetupPrimary.getRewarp();
        return rewarp != null ? rewarp.getBlockPos() : null;
    }

    public final String transformLabel(String str) {
        return FarmingRouteStoreOps.nextAvailableName(this, str);
    }

    public final void updateSetupsData(FarmingRouteStore.FarmingSetupsData nextData) {
        if (this.isReady() && !Objects.equals(nextData, farmingSetupsData) && !SkyBlockProfileTracker.INSTANCE.isProfileReady()) {
            farmingSetupsData = nextData;
            FarmingRouteStoreSyncRenderer.scheduleSync(TIMESTAMP);
        }
    }

    @Serializable
    public static final class FarmingSetupsData {
        public static final FarmingRouteStore.FarmingSetupsData.Companion COMPANION = new FarmingRouteStore.FarmingSetupsData.Companion(null);
        public final String selectedSetupName;
        public final FarmingPosition gardenSpawn;
        public final Float gardenSpawnYaw;
        public final List setups;
        public final Map pestTraps;
        public static final Lazy[] lazyValueArray;

        static {
            lazyValueArray = new Lazy[]{
                null,
                null,
                null,
                LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) FarmingRouteStore.FarmingSetupsData::encodePayloadPrimary),
                LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) FarmingRouteStore.FarmingSetupsData::encodePayload)
            };
        }

        public FarmingSetupsData(
            int idx, String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map, SerializationConstructorMarker serializationMarker
        ) {
            if ((0 & idx) != 0) {
                PluginExceptionsKt.throwMissingFieldException(idx, 0, FarmingRouteStore.FarmingSetupsData.Serializer.INSTANCE.getDescriptor());
            }
            super();
            this.selectedSetupName = (idx & 1) == 0 ? null : str;
            this.gardenSpawn = (idx & 2) == 0 ? null : farmingPosition;
            this.gardenSpawnYaw = (idx & 4) == 0 ? null : floatVal;
            this.setups = (idx & 8) == 0 ? CollectionsKt.emptyList() : list;
            this.pestTraps = (idx & 16) == 0 ? MapsKt.emptyMap() : map;
        }

        public FarmingSetupsData(String selectedSetupName2, FarmingPosition gardenSpawn2, Float gardenSpawnYaw2, List setups2, Map pestTraps2) {
            super();
            this.selectedSetupName = selectedSetupName2;
            this.gardenSpawn = gardenSpawn2;
            this.gardenSpawnYaw = gardenSpawnYaw2;
            this.setups = setups2;
            this.pestTraps = pestTraps2;
        }

        public FarmingSetupsData() {
            this(null, null, null, null, null, 31, null);
        }

        public FarmingSetupsData(
            String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map, int idx, DefaultConstructorMarker defaultMarker
        ) {
            if ((idx & 1) != 0) {
                str = null;
            }
            if ((idx & 2) != 0) {
                farmingPosition = null;
            }
            if ((idx & 4) != 0) {
                floatVal = null;
            }
            if ((idx & 8) != 0) {
                list = CollectionsKt.emptyList();
            }
            if ((idx & 16) != 0) {
                map = MapsKt.emptyMap();
            }
            this(str, farmingPosition, floatVal, list, map);
        }

        public final Map getPestTraps() {
            return this.pestTraps;
        }

        public static final KSerializer encodePayload() {
            return new LinkedHashMapSerializer(IntSerializer.INSTANCE, FarmingPosition.Serializer.INSTANCE);
        }

        public final FarmingPosition getGardenSpawn() {
            return this.gardenSpawn;
        }

        public static final KSerializer encodePayloadPrimary() {
            return new ArrayListSerializer(FarmSetup.Serializer.INSTANCE);
        }

        @JvmStatic
        public static final void writeSelf(
            FarmingRouteStore.FarmingSetupsData farmingSetupsData2, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor
        ) {
            Lazy[] lazys = lazyValueArray;
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0) || farmingSetupsData2.selectedSetupName != null) {
                compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, farmingSetupsData2.selectedSetupName);
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1) || farmingSetupsData2.gardenSpawn != null) {
                compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, FarmingPosition.Serializer.INSTANCE, farmingSetupsData2.gardenSpawn);
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2) || farmingSetupsData2.gardenSpawnYaw != null) {
                compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, FloatSerializer.INSTANCE, farmingSetupsData2.gardenSpawnYaw);
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3) || !Objects.equals(farmingSetupsData2.setups, CollectionsKt.emptyList())) {
                compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy) lazys[3].getValue(), farmingSetupsData2.setups);
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4) || !Objects.equals(farmingSetupsData2.pestTraps, MapsKt.emptyMap())) {
                compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy) lazys[4].getValue(), farmingSetupsData2.pestTraps);
            }
        }

        public final FarmingRouteStore.FarmingSetupsData computeFarmingSetupsData(
            String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map
        ) {
            return new FarmingRouteStore.FarmingSetupsData(str, farmingPosition, floatVal, list, map);
        }

        public static FarmingRouteStore.FarmingSetupsData copyWithDefaults(
            FarmingRouteStore.FarmingSetupsData data, String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map, int idx, Object obj
        ) {
            if ((idx & 1) != 0) {
                str = data.selectedSetupName;
            }
            if ((idx & 2) != 0) {
                farmingPosition = data.gardenSpawn;
            }
            if ((idx & 4) != 0) {
                floatVal = data.gardenSpawnYaw;
            }
            if ((idx & 8) != 0) {
                list = data.setups;
            }
            if ((idx & 16) != 0) {
                map = data.pestTraps;
            }
            return data.computeFarmingSetupsData(str, farmingPosition, floatVal, list, map);
        }

        public static final Lazy[] getLazyValueArray() {
            return lazyValueArray;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof FarmingRouteStore.FarmingSetupsData that)) {
                return false;
            }
            return Objects.equals(this.selectedSetupName, that.selectedSetupName)
                && Objects.equals(this.gardenSpawn, that.gardenSpawn)
                && Intrinsics.areEqual(this.gardenSpawnYaw, that.gardenSpawnYaw)
                && Objects.equals(this.setups, that.setups)
                && Objects.equals(this.pestTraps, that.pestTraps);
        }

        @Override
        public String toString() {
            return "FarmingSetupsData(selectedSetupName=" + this.selectedSetupName
                + ", gardenSpawn=" + this.gardenSpawn
                + ", gardenSpawnYaw=" + this.gardenSpawnYaw
                + ", setups=" + this.setups
                + ", pestTraps=" + this.pestTraps + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.selectedSetupName == null ? 0 : this.selectedSetupName.hashCode();
            idx = idx * 31 + (this.gardenSpawn == null ? 0 : this.gardenSpawn.hashCode());
            idx = idx * 31 + (this.gardenSpawnYaw == null ? 0 : this.gardenSpawnYaw.hashCode());
            idx = idx * 31 + this.setups.hashCode();
            return idx * 31 + this.pestTraps.hashCode();
        }

        public final List getSetups() {
            return this.setups;
        }

        public final String getSelectedSetupName() {
            return this.selectedSetupName;
        }

        public final Float getGardenSpawnYaw() {
            return this.gardenSpawnYaw;
        }

        @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
        public static final class Serializer implements GeneratedSerializer {
            public static final FarmingRouteStore.FarmingSetupsData.Serializer INSTANCE = new FarmingRouteStore.FarmingSetupsData.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            static {
                PluginGeneratedSerialDescriptor descriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.modules.impl.farming.utils.PositionsHandler.FarmingSetupsData", INSTANCE, 5
                );
                descriptor.addElement("selectedSetupName", true);
                descriptor.addElement("gardenSpawn", true);
                descriptor.addElement("gardenSpawnYaw", true);
                descriptor.addElement("setups", true);
                descriptor.addElement("pestTraps", true);
                DESCRIPTOR = descriptor;
            }

            public final void serializeTyped(Encoder encoder, FarmingRouteStore.FarmingSetupsData farmingSetupsData2) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                FarmingRouteStore.FarmingSetupsData.writeSelf(farmingSetupsData2, compositeEncoder, serialDescriptor);
                compositeEncoder.endStructure(serialDescriptor);
            }

            public final FarmingRouteStore.FarmingSetupsData deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                Lazy[] lazys = FarmingRouteStore.FarmingSetupsData.getLazyValueArray();
                if (compositeDecoder.decodeSequentially()) {
                    String str = (String) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, null);
                    FarmingPosition pos = (FarmingPosition) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, FarmingPosition.Serializer.INSTANCE, null);
                    Float yaw = (Float) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, FloatSerializer.INSTANCE, null);
                    List setups = (List) compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy) lazys[3].getValue(), null);
                    Map traps = (Map) compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy) lazys[4].getValue(), null);
                    compositeDecoder.endStructure(serialDescriptor);
                    return new FarmingRouteStore.FarmingSetupsData(31, str, pos, yaw, setups, traps, null);
                }
                return deserializeIndexed(compositeDecoder, serialDescriptor, lazys);
            }

            private static FarmingRouteStore.FarmingSetupsData deserializeIndexed(
                CompositeDecoder compositeDecoder, SerialDescriptor serialDescriptor, Lazy[] lazys
            ) {
                int idx = 0;
                String str = null;
                FarmingPosition pos = null;
                Float yaw = null;
                List setups = null;
                Map traps = null;
                while (true) {
                    int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                    if (index == -1) {
                        break;
                    }
                    switch (index) {
                        case 0 -> { str = (String) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str); idx |= 1; }
                        case 1 -> { pos = (FarmingPosition) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, FarmingPosition.Serializer.INSTANCE, pos); idx |= 2; }
                        case 2 -> { yaw = (Float) compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, FloatSerializer.INSTANCE, yaw); idx |= 4; }
                        case 3 -> { setups = (List) compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy) lazys[3].getValue(), setups); idx |= 8; }
                        case 4 -> { traps = (Map) compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy) lazys[4].getValue(), traps); idx |= 16; }
                        default -> throw new UnknownFieldException(index);
                    }
                }
                compositeDecoder.endStructure(serialDescriptor);
                return new FarmingRouteStore.FarmingSetupsData(idx, str, pos, yaw, setups, traps, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] lazys = FarmingRouteStore.FarmingSetupsData.getLazyValueArray();
                return new KSerializer[]{
                    BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(FarmingPosition.Serializer.INSTANCE),
                    BuiltinSerializersKt.getNullable(FloatSerializer.INSTANCE),
                    (KSerializer) lazys[3].getValue(),
                    (KSerializer) lazys[4].getValue()
                };
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (FarmingRouteStore.FarmingSetupsData) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }
        }

        public static final class Companion {
            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final KSerializer getKSerializer() {
                return FarmingRouteStore.FarmingSetupsData.Serializer.INSTANCE;
            }
        }
    }

    public static final class FarmTimestampedId {
        public static final FarmingRouteStore.FarmTimestampedId.Companion COMPANION = new FarmingRouteStore.FarmTimestampedId.Companion(null);
        public final long timestamp;
        public final String label;

        public FarmTimestampedId(long timestamp2, String label2) {
            this.timestamp = timestamp2;
            this.label = label2;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final String getLabel() {
            return this.label;
        }

        public static final class Companion {
            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final FarmingRouteStore.FarmTimestampedId computeFarmTimestampedId(byte[] byteVals) {
                ByteBuffer byteBuffer = BinaryPacketCodec.resolveByteBuffer(byteVals);
                return new FarmingRouteStore.FarmTimestampedId(BinaryCodec.readLong(byteBuffer), BinaryPacketCodec.createText(byteBuffer));
            }
        }
    }
}
