package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.hunting.shard.HideonShardHelper;
import zip.nebula.client.feature.hunting.shard.HideonShardStateController;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class HideonShardFeature extends SkyblockMacroBase implements FeatureBase {

    public static final HideonShardFeature INSTANCE = new HideonShardFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(HideonShardFeature.class, "shardType", "getShardType()I", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "fixShulkerHeight", "getFixShulkerHeight()Z", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "waitAction", "getWaitAction()I", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "waitAttempt1", "getWaitAttempt1()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "waitAttempt2", "getWaitAttempt2()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "waitAttempt3", "getWaitAttempt3()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "aimPosition", "getAimPosition()I", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "minBulletDistFromShulker", "getMinBulletDistFromShulker()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(HideonShardFeature.class, "swapLobbyOnOutOfMana", "getSwapLobbyOnOutOfMana()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null,
        (Function1) boolVal -> handleHideonShardNow(((Boolean) boolVal).booleanValue()), null, null, 52, null
    );
    public static final DropdownSetting shardTypeDelegate;
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Stats HUD", null, null, null, 28, null
    );
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Hideonleaf Stats", null, (Function0) HideonShardFeature::shouldHideonShardSafe,
            null, HideonHudSingletons.INSTANCE.getComposableContent(), 10, null
        )
    );
    public static final ToggleSetting fixShulkerHeightSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Fix Shulker Height",
        "Keeps the current shulkerbox at closed block height client-side to reduce server movement corrections.",
        null, null, 24, null
    );
    public static final DropdownSetting waitActionDelegate;
    public static final SliderSetting waitAttempt1Setting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 200.0, "Attempt #1 Wait Time", "Milliseconds to wait before retreating.",
        50, 2000, 0, null, (Function0) HideonShardFeature::shouldHideonShardDirect, null, 320, null
    );
    public static final SliderSetting waitAttempt2Setting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 250.0, "Attempt #2 Wait Time", "Milliseconds to wait before retreating.",
        50, 2000, 0, null, (Function0) HideonShardFeature::shouldHideonShardNow, null, 320, null
    );
    public static final SliderSetting waitAttempt3Setting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 300.0, "Attempt #3 Wait Time", "Milliseconds to wait before retreating.",
        50, 2000, 0, null, (Function0) HideonShardFeature::shouldHideonShardFast, null, 320, null
    );
    public static final DropdownSetting aimPositionDelegate;
    public static final SliderSetting minBulletDistFromShulkerSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Minimum Bullet Distance from Shulker",
        "Minimum distance the bullet must travel from the shulker before attempting to reflect it.",
        0.0, 3.0, 1, null, null, null, 448, null
    );
    public static final MacroTravelSettings travelController = new MacroTravelSettings(
        INSTANCE, INSTANCE.getSettingCategory()
    );
    public static final ToggleSetting swapLobbyOnOutOfManaSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Swap Lobby When Out of Mana", null, null, null, 28, null
    );
    public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");
    public static MacroState macroState = MacroState.SEARCHING;
    public static Shulker shulker;
    public static ShulkerBullet shulkerBullet;
    public static RotationHandle rotationHandle;
    public static Entry<BlockPos, BlockPos> entry;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(160, DurationUnit.MILLISECONDS)
    );
    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(2, DurationUnit.SECONDS)
    );
    public static final InputController.CpsClicker activeComponent = new InputController.CpsClicker(5, 7);
    public static final Set<BlockPos> TRACKED_SET = new LinkedHashSet<>();
    public static final Map<BlockPos, Integer> ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static BlockPos targetPos;
    public static int selectedIndex = -1;
    public static int counter;
    public static BlockPos activeTargetPos;
    public static String label;
    public static Map<BlockPos, BlockPos> entriesByKey = MapsKt.emptyMap();
    public static List<BlockPos> items = CollectionsKt.emptyList();

    private static final long HUD_ACCENT_COLOR = ColorKt.Color(0xFF5CC98AL);

    static {
        shardTypeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Shard Type", null,
            new String[] { "Hideonleaf (Galatea)", "Hideonsun (Torrhus Canyon)" }, null, null, 52, null
        );
        waitActionDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Wait Action", null,
            new String[] { "Wait Specific Time", "Wait Until Shulker Is Open" }, null, null, 52, null
        );
        aimPositionDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Aim Position", null,
            new String[] { "Aim at bullets", "Aim at shulkerbox", "Aim above shulkerbox" }, null, null, 52, null
        );
    }

    public HideonShardFeature() {
        super("Hideon Shard", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final Unit handleText(String reason) {
        if (!HuntingAntiStuck.INSTANCE.isNotEnough(reason, INSTANCE)) {
            handleHideonShardFeature(INSTANCE, false, 1, null);
            HuntingAntiStuck.INSTANCE.updateState();
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleTextNow(String reason) {
        INSTANCE.transitionToState(MacroState.SEARCHING);
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    public static final Unit handleTextSafe(String jsonPayload) {
        HideonShardHelper.loadDecodedRoute(jsonPayload);
        if (label == null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        }
        return Unit.INSTANCE;
    }

    public static final boolean computePosition(Vec3 playerEye, Vec3 shulkerEye, ShulkerBullet bullet) {
        return playerEye.distanceTo(shulkerEye) >= playerEye.distanceTo(bullet.position());
    }

    public static final boolean computeLocalPlayer(LocalPlayer player, ShulkerBullet bullet) {
        return !bullet.isRemoved() && (double) player.distanceTo(bullet) < 5.0;
    }

    public static final boolean canShulker(Shulker candidate) { return candidate.isAlive(); }
    public static final boolean shouldHideonShardNow() { return INSTANCE.getWaitAction() != 0; }
    public static final boolean shouldHideonShardDirect() { return INSTANCE.getWaitAction() != 0; }
    public static final boolean shouldHideonShardFast() { return INSTANCE.getWaitAction() != 0; }
    public static final boolean shouldHideonShardSafe() { return INSTANCE.getShowHud(); }

    public static final Unit handleHideonShardNow(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static void handleHideonShardFeature(HideonShardFeature feature, boolean countCycle, int mask, Object obj) {
        feature.advanceRoamWaypoint((mask & 1) != 0 || countCycle);
    }

    public static void handleHideonShardFeature(
        HideonShardFeature feature, Entry<BlockPos, BlockPos> spotEntry, boolean walkOnly, int mask, Object obj
    ) {
        boolean flag = (mask & 2) != 0 ? HideonShardHelper.isSpotWithinFiveBlocks(spotEntry) : walkOnly;
        HideonShardHelper.approachSpot(feature, spotEntry, flag);
    }

    public static final void updateHideonShardNow() { INSTANCE.transitionToState(MacroState.SEARCHING); }

    public static final void updateHideonShardSafe() {
        timeoutTimer.setBaseDuration(DurationKt.toDuration(2, DurationUnit.SECONDS));
        timeoutTimer.reset();
        INSTANCE.transitionToState(MacroState.COMBAT);
    }

    public static final void updateHideonShardCached() { handleHideonShardFeature(INSTANCE, false, 1, null); }

    public static final Integer dispatchComposeContent(Function2 block, Object obj1, Object obj2) {
        return (Integer) block.invoke(obj1, obj2);
    }

    public static final Unit collectEntry(Entry<BlockPos, BlockPos> spotEntry, String reason) {
        TRACKED_SET.add(spotEntry.getKey());
        entry = null;
        INSTANCE.transitionToState(MacroState.SEARCHING);
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        HideonShardHelper.handleChatReceive(this, receive);
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        HideonShardHelper.clampActiveShulkerBoxHeight(this.getFixShulkerHeight());
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        HideonShardStateController.renderSpotAndBulletHighlights(render3DEvent, entry, shulkerBullet);
    }

    @Subscribe(priority = -25)
    public final void onStart(ClientTickEvent.Start start) {
        HideonShardHelper.tickClientStart(
            this,
            this.resolveTargetIsland(),
            this.resolveRouteId(),
            this.getFixShulkerHeight()
        );
    }

    public final void advanceRoamWaypoint(boolean countFullCycle) {
        HideonShardHelper.advanceRoamWaypoint(this, countFullCycle);
    }

    public final void transitionToState(MacroState nextState) {
        NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        macroState = nextState;
    }

    public final void releaseRotationHandle() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
            rotationHandle = null;
        }
    }

    public final boolean equipFishingNetIfPresent() {
        return HideonShardHelper.equipFishingNetIfPresent();
    }

    public final long resolveWaitDurationForAttempt(int attemptIndex) {
        if (this.getWaitAction() == 1) {
            return DurationKt.toDuration(0, DurationUnit.MILLISECONDS);
        }
        Number millis = switch (attemptIndex) {
            case 0 -> this.getWaitAttempt1();
            case 1 -> this.getWaitAttempt2();
            default -> this.getWaitAttempt3();
        };
        return DurationKt.toDuration(millis.doubleValue(), DurationUnit.MILLISECONDS);
    }

    public final int getWaitActionMode() { return this.getWaitAction(); }
    public final int getAimPositionMode() { return this.getAimPosition(); }
    public final double getMinBulletDistance() { return this.getMinBulletDistFromShulker().doubleValue(); }
    public final boolean isSwapLobbyOnOutOfMana() { return this.getSwapLobbyOnOutOfMana(); }

    private SkyBlockProfileTracker.Stage resolveTargetIsland() {
        return this.getShardType() == 0
            ? SkyBlockProfileTracker.Stage.GALATEA
            : SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
    }

    private long resolveRouteId() {
        return this.getShardType() == 0 ? 8308119989716223524L : 1083837568800460742L;
    }

    public final String getHideonleaf() { return this.getShardType() == 0 ? "Hideonleaf" : "Hideonsun"; }

    public final String getText() {
        return switch (macroState) {
            case SEARCHING -> "Searching";
            case APPROACHING -> "Approaching";
            case WAITING -> "Waiting";
            case RETREATING -> "Retreating";
            case COMBAT -> "Combat";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public final MacroStatsTracker.NamedEntry getShardsStat() { return shardsStat; }

    private int getShardType() { return ((Number) shardTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue(); }
    private boolean getShowHud() { return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    private boolean getFixShulkerHeight() { return (Boolean) fixShulkerHeightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    private int getWaitAction() { return ((Number) waitActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue(); }
    private Number getWaitAttempt1() { return (Number) waitAttempt1Setting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    private Number getWaitAttempt2() { return (Number) waitAttempt2Setting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    private Number getWaitAttempt3() { return (Number) waitAttempt3Setting.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    private int getAimPosition() { return ((Number) aimPositionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue(); }
    private Number getMinBulletDistFromShulker() { return (Number) minBulletDistFromShulkerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
    private boolean getSwapLobbyOnOutOfMana() { return (Boolean) swapLobbyOnOutOfManaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }

    @Override
    public boolean onEnable() { return HideonShardHelper.handleEnable(this, this.resolveRouteId()); }

    @Override
    public void resetTransientState() { HideonShardHelper.resetTransientState(this); }

    @Override
    public void onDisable() { HideonShardHelper.handleDisable(this, this.resolveRouteId()); }

    @Override
    public void clearRuntimeState() {
        shulker = null;
        entry = null;
    }

    @Override
    public void onReturned() { this.resetTransientState(); }

    @Override
    public void onSchedulerBreakStart() { this.resetTransientState(); }

    @Override
    public AreaRequirement getOverlayHud() { return AreaRequirement.COMPANION.ofIsland(this.resolveTargetIsland()); }

    @Override
    public KeybindSetting getToggleKeybind() { return component; }

    @Override
    public NamedSettingOption getTargetLocation() {
        return HideonShardHelper.resolveReturnLocation(this.getShardType(), this.resolveTargetIsland());
    }

    @Override
    public SettingCategory getSettingCategory() { return mainCategory; }

    @Override
    public List getFeatureSettings() { return ITEMS; }

    @Override
    public MacroTravelSettings getTravelConfig() { return travelController; }

    @Serializable
    public static final class SerializedAnchorList {

        public static final HideonShardFeature.SerializedAnchorList.Companion COMPANION =
            new HideonShardFeature.SerializedAnchorList.Companion(null);
        public final List spots;
        public final List search;
        @JvmField
        public static final Lazy[] CHILD_SERIALIZERS;

        static {
            Lazy[] lazys = new Lazy[] {
                LazyKt.lazy(
                    LazyThreadSafetyMode.PUBLICATION,
                    (Function0) HideonShardFeature.SerializedAnchorList::resolveSerializer
                ),
                LazyKt.lazy(
                    LazyThreadSafetyMode.PUBLICATION,
                    (Function0) HideonShardFeature.SerializedAnchorList::resolveSerializerNow
                )
            };
            CHILD_SERIALIZERS = lazys;
        }

        public SerializedAnchorList(
            int idx,
            List spots2,
            List search2,
            SerializationConstructorMarker serializationMarker
        ) {
            if (3 != (3 & idx)) {
                PluginExceptionsKt.throwMissingFieldException(
                    idx,
                    3,
                    HideonShardFeature.SerializedAnchorList.Serializer.INSTANCE.getDescriptor()
                );
            }
            super();
            this.spots = spots2;
            this.search = search2;
        }

        public final List getSpots() {
            return this.spots;
        }

        public final List getSearch() {
            return this.search;
        }

        @JvmStatic
        public static final void writeSelf(
            HideonShardFeature.SerializedAnchorList serializedAnchorList,
            CompositeEncoder compositeEncoder,
            SerialDescriptor serialDescriptor
        ) {
            Lazy[] lazys = CHILD_SERIALIZERS;
            compositeEncoder.encodeSerializableElement(
                serialDescriptor,
                0,
                (SerializationStrategy) lazys[0].getValue(),
                serializedAnchorList.spots
            );
            compositeEncoder.encodeSerializableElement(
                serialDescriptor,
                1,
                (SerializationStrategy) lazys[1].getValue(),
                serializedAnchorList.search
            );
        }

        public static final KSerializer resolveSerializer() {
            return new ArrayListSerializer(new ArrayListSerializer(IntSerializer.INSTANCE));
        }

        public static final KSerializer resolveSerializerNow() {
            return new ArrayListSerializer(new ArrayListSerializer(IntSerializer.INSTANCE));
        }

        public static final Lazy[] getCHILD_SERIALIZERS() {
            return CHILD_SERIALIZERS;
        }

        public static final class Companion {

            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final KSerializer getSerializer() {
                return HideonShardFeature.SerializedAnchorList.Serializer.INSTANCE;
            }
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {

            public static final HideonShardFeature.SerializedAnchorList.Serializer INSTANCE =
                new HideonShardFeature.SerializedAnchorList.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            static {
                PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor =
                    new PluginGeneratedSerialDescriptor(
                        "zip.nebula.client.modules.impl.hunting.macros.HideonShardMacro.Table",
                        INSTANCE,
                        2
                    );
                pluginGeneratedSerialDescriptor.addElement("spots", false);
                pluginGeneratedSerialDescriptor.addElement("search", false);
                DESCRIPTOR = pluginGeneratedSerialDescriptor;
            }

            public final void serializeTyped(
                Encoder encoder,
                HideonShardFeature.SerializedAnchorList serializedAnchorList
            ) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                HideonShardFeature.SerializedAnchorList.writeSelf(
                    serializedAnchorList,
                    compositeEncoder,
                    serialDescriptor
                );
                compositeEncoder.endStructure(serialDescriptor);
            }

            public final HideonShardFeature.SerializedAnchorList deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                boolean flag = true;
                int idx = 0;
                List list = null;
                List list2 = null;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                Lazy[] childSerializers = HideonShardFeature.SerializedAnchorList.getCHILD_SERIALIZERS();
                if (compositeDecoder.decodeSequentially()) {
                    list = (List) compositeDecoder.decodeSerializableElement(
                        serialDescriptor,
                        0,
                        (DeserializationStrategy) childSerializers[0].getValue(),
                        list
                    );
                    idx |= 1;
                    list2 = (List) compositeDecoder.decodeSerializableElement(
                        serialDescriptor,
                        1,
                        (DeserializationStrategy) childSerializers[1].getValue(),
                        list2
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
                                list = (List) compositeDecoder.decodeSerializableElement(
                                    serialDescriptor,
                                    0,
                                    (DeserializationStrategy) childSerializers[0].getValue(),
                                    list
                                );
                                idx |= 1;
                                break;
                            case 1:
                                list2 = (List) compositeDecoder.decodeSerializableElement(
                                    serialDescriptor,
                                    1,
                                    (DeserializationStrategy) childSerializers[1].getValue(),
                                    list2
                                );
                                idx |= 2;
                                break;
                            default:
                                throw new UnknownFieldException(index);
                        }
                    }
                }
                compositeDecoder.endStructure(serialDescriptor);
                return new HideonShardFeature.SerializedAnchorList(idx, list, list2, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] childSerializers = HideonShardFeature.SerializedAnchorList.getCHILD_SERIALIZERS();
                return new KSerializer[] {
                    (KSerializer) childSerializers[0].getValue(),
                    (KSerializer) childSerializers[1].getValue()
                };
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (HideonShardFeature.SerializedAnchorList) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }
        }
    }

    public enum MacroState {
        SEARCHING,
        APPROACHING,
        WAITING,
        RETREATING,
        COMBAT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class ShulkerFilter implements Function1 {

        public static final ShulkerFilter INSTANCE = new ShulkerFilter();

        public final Boolean canShulkerFilter(Object obj) {
            return obj instanceof Shulker;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canShulkerFilter(obj);
        }
    }

    public static final class ShulkerBulletFilter implements Function1 {

        public static final ShulkerBulletFilter INSTANCE = new ShulkerBulletFilter();

        public final Boolean canBulletFilter(Object obj) {
            return obj instanceof ShulkerBullet;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canBulletFilter(obj);
        }
    }

    public static final class HideonHudSingletons {

        public static final HideonHudSingletons INSTANCE = new HideonHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -126441948,
            false,
            (Function2) (composer, number) -> renderHideonHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public static final Unit renderHideonHud(Composer composer, int idx) {
            return HideonShardHelper.renderHideonHud(composer, idx, HUD_ACCENT_COLOR);
        }

        public final Function2 getComposableContent() {
            return composableContent;
        }
    }
}
