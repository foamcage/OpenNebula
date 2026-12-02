package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.world.BlockQueryUtil;

public final class LeversDeviceFeature implements FeatureBase {
    public static final LeversDeviceFeature INSTANCE = new LeversDeviceFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(LeversDeviceFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(LeversDeviceFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(LeversDeviceFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(LeversDeviceFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(LeversDeviceFeature.class, "delay", "getDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(LeversDeviceFeature.class, "color", "getColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(LeversDeviceFeature.class, "throughWalls", "getThroughWalls()Z", 0)
    };
    public static final SettingCategory leversDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(),
        "Levers Device",
        null,
        2,
        null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Enable Levers Solver",
        null,
        null,
        (Function1) boolVal -> LeversDeviceFeature.handleLeversDeviceNow((Boolean) boolVal),
        12,
        null
    );
    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Auto Levers",
        null,
        (Function0) LeversDeviceFeature::shouldLeversDeviceActive,
        (Function1) boolVal -> LeversDeviceFeature.handleLeversDevice((Boolean) boolVal),
        4,
        null
    );
    public static final DropdownSetting modeDelegate;
    public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        4.5,
        "Reach",
        null,
        2.0,
        6.0,
        1,
        null,
        (Function0) LeversDeviceFeature::shouldLeversDeviceNow,
        null,
        324,
        null
    );
    public static final SliderSetting delaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        150,
        "Click Delay",
        null,
        50,
        1000,
        0,
        null,
        (Function0) LeversDeviceFeature::shouldLeversDeviceSafe,
        null,
        356,
        null
    );
    public static final ColorSetting colorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE,
        Color.GREEN,
        "Lever Color",
        null,
        (Function0) LeversDeviceFeature::shouldLeversDeviceCached,
        null,
        20,
        null
    );
    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Render Through Walls",
        null,
        (Function0) LeversDeviceFeature::shouldLeversDevice,
        null,
        20,
        null
    );
    public static final List<BlockPos> ITEMS;
    public static final Set<BlockPos> TRACKED_SET = SequencesKt.toSet(
        BlockQueryUtil.boxPositions(new BlockPos(62, 136, 142), new BlockPos(58, 133, 142))
    );
    public static final Vec3 TARGET_POSITION = new Vec3(60.5, 134.5, 142.5);
    public static final Map<BlockPos, Boolean> ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final Map<BlockPos, PendingClick> ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
    public static boolean active;

    static {
        modeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Auto Mode",
            null,
            new String[]{"Aura", "Triggerbot"},
            (Function0) LeversDeviceFeature::shouldLeversDeviceDirect,
            (Function1) number -> LeversDeviceFeature.handleLeversDeviceAlt(KotlinReflectBridge.unboxInt(number)),
            4,
            null
        );
        ITEMS = CollectionsKt.listOf(
            new BlockPos[]{
                new BlockPos(58, 133, 142),
                new BlockPos(58, 136, 142),
                new BlockPos(62, 136, 142),
                new BlockPos(60, 135, 142),
                new BlockPos(60, 134, 142),
                new BlockPos(62, 133, 142)
            }
        );
    }

    public static final Unit handleLeversDevice(boolean flag) {
        INSTANCE.resetLeversDevice();
        return Unit.INSTANCE;
    }

    public static final Unit handleLeversDeviceNow(boolean flag) {
        INSTANCE.resetLeversDevice();
        return Unit.INSTANCE;
    }

    public static final Unit handleLeversDeviceAlt(int idx) {
        INSTANCE.resetLeversDevice();
        return Unit.INSTANCE;
    }

    public static final boolean shouldLeversDevice() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldLeversDeviceNow() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldLeversDeviceSafe() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldLeversDeviceDirect() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldLeversDeviceCached() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldLeversDeviceActive() {
        return !INSTANCE.getEnabled();
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onSend(PacketEvent.Send send) {
        if (send.isCancelled() || !MinecraftAccessor.getInstance().isSameThread() || !this.shouldLeversDeviceFast() || active) {
            return;
        }
        if (!(send.getPacket() instanceof ServerboundUseItemOnPacket usePacket)) {
            return;
        }
        BlockHitResult hitResult = usePacket.getHitResult();
        if (hitResult == null || hitResult.getBlockPos() == null) {
            return;
        }

        BlockPos pos = hitResult.getBlockPos();
        if (!TRACKED_SET.contains(pos)) {
            return;
        }
        BlockState blockState = MinecraftAccessor.getLevel().getBlockState(pos);
        if (!Objects.equals(blockState.getBlock(), Blocks.LEVER)) {
            return;
        }

        Boolean predictedPowered = this.canBlockPos(pos);
        boolean powered = predictedPowered != null ? predictedPowered : blockState.getValue(LeverBlock.POWERED);
        ACTIVE_ENTRIES_BY_KEY.put(pos.immutable(), new PendingClick(!powered));
        timeoutTimer.reset();
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        if (!this.shouldLeversDeviceFast()) {
            return;
        }
        Packet<?> packet = post.getPacket();
        if (packet instanceof ClientboundBlockUpdatePacket blockUpdate) {
            this.matchesBlockPos(blockUpdate.getPos(), blockUpdate.getBlockState());
        } else if (packet instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
            sectionUpdate.runUpdates((BiConsumer<BlockPos, BlockState>) this::matchesBlockPos);
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!this.shouldLeversDeviceFast() || active) {
            return;
        }
        boolean depthTest = !INSTANCE.getThroughWalls();
        for (BlockPos pos : this.collectItems()) {
            DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos, INSTANCE.getColor(), depthTest);
        }
        for (BlockPos pos : TRACKED_SET) {
            if (Objects.equals(INSTANCE.canBlockPos(pos), true) && !ITEMS.contains(pos)) {
                DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos, Color.RED, depthTest);
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetLeversDevice();
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (!this.shouldLeversDeviceFast()
            || !this.getAuto()
            || active
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()) {
            return;
        }
        timeoutTimer.setBaseDuration(DurationKt.toDuration(this.getDelay().longValue(), DurationUnit.MILLISECONDS));
        if (!CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            return;
        }

        List<BlockPos> unpoweredLevers = this.collectItems();
        if (!DungeonDeviceDetector.INSTANCE.shouldDeviceDetector() && unpoweredLevers.size() <= 1) {
            return;
        }

        for (BlockPos pos : unpoweredLevers) {
            if (ACTIVE_ENTRIES_BY_KEY.containsKey(pos)) {
                continue;
            }
            BlockHitResult hitResult = DungeonDeviceDetector.INSTANCE.computeBlockHitResult(
                pos,
                this.getMode(),
                this.getReach().doubleValue()
            );
            if (hitResult != null) {
                if (PlayerInteractionUtil.interactBlockDefault(hitResult, null, 2, null) instanceof Success) {
                    timeoutTimer.reset();
                }
                return;
            }
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldLeversDeviceFast()) {
            this.resetLeversDevice();
            return;
        }
        BlockPos firstPos = ITEMS.get(0);
        if (!MinecraftAccessor.getLevel().getChunkSource().hasChunk(firstPos.getX() >> 4, firstPos.getZ() >> 4)) {
            return;
        }

        if (DungeonDeviceDetector.canDungeonDeviceDetector(DungeonDeviceDetector.INSTANCE, TARGET_POSITION, null, 2, null)) {
            active = true;
        }
        ACTIVE_ENTRIES_BY_KEY.entrySet().removeIf(LeversDeviceFeature::canEntry);

        for (BlockPos pos : TRACKED_SET) {
            if (!ENTRIES_BY_KEY.containsKey(pos)) {
                this.matchesBlockPos(pos, MinecraftAccessor.getLevel().getBlockState(pos));
            }
        }
    }

    public static final boolean canEntry(Map.Entry<BlockPos, PendingClick> entry) {
        return CooldownTimer.hasElapsedWithDefaults(entry.getValue().getTimer(), false, 1, null);
    }

    public static final void handleLeversDeviceFeature(
        LeversDeviceFeature leversDeviceFeature,
        BlockPos pos,
        BlockState blockState
    ) {
        leversDeviceFeature.matchesBlockPos(pos, blockState);
    }

    private void matchesBlockPos(BlockPos pos, BlockState blockState) {
        if (!TRACKED_SET.contains(pos)) {
            return;
        }
        if (!Objects.equals(blockState.getBlock(), Blocks.LEVER)) {
            ENTRIES_BY_KEY.remove(pos);
            ACTIVE_ENTRIES_BY_KEY.remove(pos);
            return;
        }

        boolean powered = blockState.getValue(LeverBlock.POWERED);
        ENTRIES_BY_KEY.put(pos.immutable(), powered);
        PendingClick pending = ACTIVE_ENTRIES_BY_KEY.get(pos);
        if (pending != null && pending.isPowered() == powered) {
            ACTIVE_ENTRIES_BY_KEY.remove(pos);
        }
    }

    private Boolean canBlockPos(BlockPos pos) {
        PendingClick pending = ACTIVE_ENTRIES_BY_KEY.get(pos);
        return pending != null ? pending.isPowered() : ENTRIES_BY_KEY.get(pos);
    }

    private List<BlockPos> collectItems() {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos pos : ITEMS) {
            if (Objects.equals(INSTANCE.canBlockPos(pos), false)) {
                result.add(pos);
            }
        }
        return result;
    }

    private boolean shouldLeversDeviceFast() {
        return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
    }

    public final void resetLeversDevice() {
        ENTRIES_BY_KEY.clear();
        ACTIVE_ENTRIES_BY_KEY.clear();
        active = false;
        timeoutTimer.reset();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return leversDeviceCategory;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private int getMode() {
        return ((Number) modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private Number getReach() {
        return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getDelay() {
        return (Number) delaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Color getColor() {
        return (Color) colorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public record PendingClick(boolean powered, CooldownTimer timer) {
        public PendingClick(boolean powered) {
            this(powered, new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS)));
        }

        public PendingClick(boolean powered, CooldownTimer timer, int mask, DefaultConstructorMarker marker) {
            this(powered, (mask & 2) != 0 ? new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS)) : timer);
        }

        public boolean isPowered() {
            return this.powered;
        }

        public CooldownTimer getTimer() {
            return this.timer;
        }
    }
}
