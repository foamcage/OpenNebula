package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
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
import zip.nebula.client.feature.dungeonsolvers.terminal.solver.SimonSaysButtonTracker;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;

public final class SimonSaysDeviceFeature implements FeatureBase {
    public static final SimonSaysDeviceFeature INSTANCE = new SimonSaysDeviceFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "autoStart", "getAutoStart()Z", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "startClicks", "getStartClicks()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "startDelay", "getStartDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "clickDelay", "getClickDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "firstColor", "getFirstColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "secondColor", "getSecondColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "otherColor", "getOtherColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "numbers", "getNumbers()Z", 0),
        new PropertyReference1Impl(SimonSaysDeviceFeature.class, "throughWalls", "getThroughWalls()Z", 0)
    };
    public static final SettingCategory simonSaysDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Simon Says Device", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Enable Simon Says Solver", null, null, resetOnChange(), 12, null
    );
    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Auto Simon Says", null, () -> !INSTANCE.getEnabled(), resetOnChange(), 4, null
    );
    public static final DropdownSetting modeDelegate;
    public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null,
        () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 0, null, 324, null
    );
    public static final ToggleSetting autoStartSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Auto Start", "Starts on P3.", () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto(), null, 16, null
    );
    public static final SliderSetting startClicksSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 3, "Start Clicks", null, 1, 10, 0, null,
        () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto() || !INSTANCE.getAutoStart(), null, 356, null
    );
    public static final SliderSetting startDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 150, "Start Click Delay", null, 50, 1000, 0, null,
        () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto() || !INSTANCE.getAutoStart(), null, 356, null
    );
    public static final SliderSetting clickDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 200, "Click Delay", null, 50, 1000, 0, null,
        () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto(), null, 356, null
    );
    public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 4.5, "Reach", null, 2.0, 6.0, 1, null,
        () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto(), null, 324, null
    );
    public static final ColorSetting firstColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.GREEN, "First Button Color", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final ColorSetting secondColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.YELLOW, "Second Button Color", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final ColorSetting otherColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.RED, "Other Button Color", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final ToggleSetting numbersSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Button Numbers", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Render Through Walls", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final BlockPos ANCHOR_POS = new BlockPos(110, 121, 91);
    public static final Vec3 TARGET_POSITION = new Vec3(110.5, 121.5, 93.5);
    public static final List<BlockPos> ITEMS;
    public static final Set<BlockPos> TRACKED_SET;
    public static final List<BlockPos> ACTIVE_ITEMS;
    public static final SimonSaysButtonTracker simonSaysButtonTracker;
    public static boolean active;
    public static boolean currentActive;
    public static boolean primaryActive;
    public static boolean secondaryActive;
    public static int counter;
    public static final CooldownTimer cooldownTimer;
    public static final CooldownTimer activeCooldownTimer;
    public static final CooldownTimer currentCooldownTimer;
    public static final CooldownTimer primaryCooldownTimer;
    public static BlockPos targetPos;
    public static boolean cachedActive;
    public static boolean nextActive;
    public static int activeCounter;

    static {
        modeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Auto Mode", null, new String[]{"Legit", "Silent"},
            () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto(), resetOnChange(), 4, null
        );
        ITEMS = SimonSaysButtonTracker.buildButtonGrid();
        TRACKED_SET = new LinkedHashSet<>();
        ACTIVE_ITEMS = new ArrayList<>();
        simonSaysButtonTracker = new SimonSaysButtonTracker();
        active = true;
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
        activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
        currentCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
        primaryCooldownTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    }

    private static Function1 resetOnChange() {
        return ignored -> {
            INSTANCE.updateSaysDevice();
            return Unit.INSTANCE;
        };
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldSaysDeviceFast()) {
            this.updateSaysDevice();
            return;
        }
        if (!MinecraftAccessor.getLevel().getChunkSource().hasChunk(ANCHOR_POS.getX() >> 4, ANCHOR_POS.getZ() >> 4)) {
            return;
        }
        if (DungeonDeviceDetector.canDungeonDeviceDetector(DungeonDeviceDetector.INSTANCE, TARGET_POSITION, null, 2, null)) {
            this.resetAimState();
            secondaryActive = true;
            counter = 0;
            simonSaysButtonTracker.resetSaysButton();
            return;
        }

        if (counter > 0
            && (!this.getAuto() || !this.getAutoStart()
                || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow() || !this.canReachBlock(ANCHOR_POS))) {
            counter = 0;
        }
        if (!this.getAuto()
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetector()
            || secondaryActive
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()) {
            this.resetAimState();
        }

        boolean allButtonsPresent = areAllStoneButtonsPresent();
        this.tryBeginClickPhase();
        if (currentActive
            && simonSaysButtonTracker.getCounter() > simonSaysButtonTracker.getActiveCounter()
            && CooldownTimer.hasElapsedWithDefaults(currentCooldownTimer, false, 1, null)) {
            simonSaysButtonTracker.updateSaysButton();
        }
        if (primaryActive
            && counter == 0
            && !allButtonsPresent
            && TRACKED_SET.isEmpty()
            && CooldownTimer.hasElapsedWithDefaults(primaryCooldownTimer, false, 1, null)) {
            this.resetRoundState();
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!this.shouldSaysDeviceFast() || secondaryActive) {
            return;
        }
        List<BlockPos> remaining = currentActive
            ? simonSaysButtonTracker.getItems()
            : SimonSaysButtonTracker.collectSequenceItems(ACTIVE_ITEMS, active);
        int baseOffset = currentActive ? simonSaysButtonTracker.getCounter() : 0;
        SimonSaysButtonTracker.renderButtons(
            render3DEvent, remaining, baseOffset,
            INSTANCE.getFirstColor(), INSTANCE.getSecondColor(), INSTANCE.getOtherColor(),
            INSTANCE.getNumbers(), !INSTANCE.getThroughWalls()
        );
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onSend(PacketEvent.Send send) {
        if (send.isCancelled() || !MinecraftAccessor.getInstance().isSameThread() || !this.shouldSaysDeviceFast() || secondaryActive) {
            return;
        }
        BlockPos clickedPos = extractClickedPos(send.getPacket());
        if (clickedPos == null || !ITEMS.contains(clickedPos)) {
            return;
        }
        if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(clickedPos).getBlock(), Blocks.STONE_BUTTON)) {
            return;
        }
        this.tryBeginClickPhase();
        if (currentActive && simonSaysButtonTracker.canSaysButton(clickedPos)) {
            currentCooldownTimer.reset();
            cooldownTimer.reset();
        }
    }

    private static BlockPos extractClickedPos(Packet<?> packet) {
        if (packet instanceof ServerboundUseItemOnPacket usePacket) {
            return usePacket.getHitResult().getBlockPos();
        }
        if (packet instanceof ServerboundPlayerActionPacket actionPacket) {
            return actionPacket.getAction() == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK ? actionPacket.getPos() : null;
        }
        return null;
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (!this.shouldSaysDeviceFast()
            || !this.getAuto()
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetector()
            || secondaryActive
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()) {
            return;
        }
        if (counter > 0 || (!primaryActive && this.getAutoStart())) {
            this.handleStartButtonClicks();
        } else if (currentActive) {
            this.handleSequenceButtonClick();
        }
    }

    private void handleStartButtonClicks() {
        if (!this.canReachBlock(ANCHOR_POS)) {
            counter = 0;
            this.resetAimState();
            return;
        }
        if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(ANCHOR_POS).getBlock(), Blocks.STONE_BUTTON)) {
            return;
        }
        BlockHitResult hitResult = this.resolveBlockHitResult(ANCHOR_POS);
        if (hitResult == null) {
            return;
        }
        activeCooldownTimer.setBaseDuration(DurationKt.toDuration(this.getStartDelay().longValue(), DurationUnit.MILLISECONDS));
        if (counter > 0 && !CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
            return;
        }
        if (counter == 0) {
            this.resetRoundState();
            primaryActive = true;
            counter = this.getStartClicks().intValue();
        }
        if (PlayerInteractionUtil.interactBlockDefault(hitResult, null, 2, null) instanceof Success) {
            counter--;
            activeCooldownTimer.reset();
            primaryCooldownTimer.reset();
        }
    }

    private void handleSequenceButtonClick() {
        BlockPos nextButton = simonSaysButtonTracker.getSaysButton();
        if (nextButton == null) {
            return;
        }
        BlockState state = MinecraftAccessor.getLevel().getBlockState(nextButton);
        if (!Objects.equals(state.getBlock(), Blocks.STONE_BUTTON) || state.getValue(ButtonBlock.POWERED)) {
            return;
        }
        BlockHitResult hitResult = this.resolveBlockHitResult(nextButton);
        if (hitResult == null) {
            return;
        }
        cooldownTimer.setBaseDuration(DurationKt.toDuration(this.getClickDelay().longValue(), DurationUnit.MILLISECONDS));
        if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)
            && PlayerInteractionUtil.interactBlockDefault(hitResult, null, 2, null) instanceof Success) {
            cooldownTimer.reset();
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateSaysDevice();
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        if (!this.shouldSaysDeviceFast()) {
            return;
        }
        Packet<?> packet = post.getPacket();
        if (packet instanceof ClientboundBlockUpdatePacket blockUpdate) {
            this.handleBlockPos(blockUpdate.getPos(), blockUpdate.getBlockState());
        } else if (packet instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
            sectionUpdate.runUpdates((BiConsumer<BlockPos, BlockState>) this::handleBlockPos);
        }
        this.tryBeginClickPhase();
    }

    private void handleBlockPos(BlockPos pos, BlockState blockState) {
        if (Objects.equals(pos, ANCHOR_POS)) {
            if (Objects.equals(blockState.getBlock(), Blocks.STONE_BUTTON) && blockState.getValue(ButtonBlock.POWERED)) {
                if (counter == 0 && (!primaryActive || currentActive || secondaryActive)) {
                    this.resetRoundState();
                }
                primaryActive = true;
                primaryCooldownTimer.reset();
            }
            return;
        }
        int y = pos.getY();
        int z = pos.getZ();
        if (y < 120 || y >= 124 || z < 92 || z >= 96) {
            return;
        }
        if (pos.getX() == 111) {
            this.handleLanternUpdate(pos, blockState);
        } else if (pos.getX() == 110) {
            this.handleButtonUpdate(pos, blockState);
        }
    }

    private void handleLanternUpdate(BlockPos pos, BlockState blockState) {
        if (!Objects.equals(blockState.getBlock(), Blocks.SEA_LANTERN)) {
            TRACKED_SET.remove(pos);
            return;
        }
        if (TRACKED_SET.add(pos.immutable())) {
            if (currentActive) {
                this.resetSequencePhase();
            }
            ACTIVE_ITEMS.add(pos.west());
            primaryActive = true;
            primaryCooldownTimer.reset();
        }
    }

    private void handleButtonUpdate(BlockPos pos, BlockState blockState) {
        if (blockState.isAir() && currentActive) {
            this.resetSequencePhase();
        }
        boolean powered = Objects.equals(blockState.getBlock(), Blocks.STONE_BUTTON) && blockState.getValue(ButtonBlock.POWERED);
        int prevConfirmed = simonSaysButtonTracker.getActiveCounter();
        simonSaysButtonTracker.recordSaysButton(pos.immutable(), powered);
        if (simonSaysButtonTracker.getActiveCounter() > prevConfirmed) {
            currentCooldownTimer.reset();
            cooldownTimer.reset();
        }
    }

    private void tryBeginClickPhase() {
        if (currentActive || counter > 0 || ACTIVE_ITEMS.isEmpty() || !TRACKED_SET.isEmpty() || secondaryActive) {
            return;
        }
        if (areAllStoneButtonsPresent()) {
            simonSaysButtonTracker.setItems(SimonSaysButtonTracker.collectSequenceItems(ACTIVE_ITEMS, active));
            currentActive = true;
            currentCooldownTimer.reset();
        }
    }

    private static boolean areAllStoneButtonsPresent() {
        for (BlockPos pos : ITEMS) {
            if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.STONE_BUTTON)) {
                return false;
            }
        }
        return true;
    }

    private BlockHitResult resolveBlockHitResult(BlockPos pos) {
        if (this.getMode() != 0) {
            return DungeonDeviceDetector.INSTANCE.computeBlockHitResult(pos, 0, this.getReach().doubleValue());
        }
        Rotation aimRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, pos, this.getReach().doubleValue(),
            null, false, false, false, false, false, true, false, null, 1788, null
        );
        if (aimRot == null) {
            this.resetAimState();
            return null;
        }
        if (!this.ensureAimAtBlock(pos, aimRot)) {
            return null;
        }
        BlockHitResult hitResult = DungeonDeviceDetector.INSTANCE.computeBlockHitResult(pos, 1, this.getReach().doubleValue());
        if (hitResult == null) {
            this.resetAimState();
        }
        return hitResult;
    }

    private boolean ensureAimAtBlock(BlockPos pos, Rotation rotation) {
        if (!Objects.equals(targetPos, pos)) {
            this.resetAimState();
            targetPos = pos;
        }
        if (cachedActive) {
            return true;
        }
        if (RotationController.INSTANCE.isRunning() && !nextActive) {
            return false;
        }
        int generation = activeCounter;
        nextActive = true;
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(rotation),
            new AimSettings(this.getRotationSpeed().doubleValue() * 0.3, false,
                () -> onAimCancelled(generation), () -> onAimFinished(generation)),
            false, 4, null
        );
        return false;
    }

    private static void onAimCancelled(int generation) {
        if (generation == activeCounter) {
            nextActive = false;
            INSTANCE.resetAimState();
        }
    }

    private static void onAimFinished(int generation) {
        if (generation == activeCounter) {
            cachedActive = true;
            nextActive = false;
        }
    }

    private boolean canReachBlock(BlockPos pos) {
        return DungeonDeviceDetector.INSTANCE.computeBlockHitResult(pos, 0, this.getReach().doubleValue()) != null;
    }

    private boolean shouldSaysDeviceFast() {
        return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
    }

    private void resetSequencePhase() {
        ACTIVE_ITEMS.clear();
        simonSaysButtonTracker.resetSaysButton();
        active = false;
        currentActive = false;
        primaryCooldownTimer.reset();
    }

    private void resetAimState() {
        if (nextActive) {
            RotationController.INSTANCE.stopTask();
        }
        nextActive = false;
        cachedActive = false;
        targetPos = null;
        activeCounter++;
    }

    private void resetRoundState() {
        this.resetSequencePhase();
        active = true;
        primaryActive = false;
        secondaryActive = false;
        counter = 0;
        TRACKED_SET.clear();
        cooldownTimer.reset();
        activeCooldownTimer.reset();
        currentCooldownTimer.reset();
    }

    public final void updateSaysDevice() {
        this.resetAimState();
        this.resetRoundState();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return simonSaysDeviceCategory;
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

    private Number getRotationSpeed() {
        return (Number) rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean getAutoStart() {
        return (Boolean) autoStartSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Number getStartClicks() {
        return (Number) startClicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private Number getStartDelay() {
        return (Number) startDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private Number getClickDelay() {
        return (Number) clickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private Number getReach() {
        return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private Color getFirstColor() {
        return (Color) firstColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private Color getSecondColor() {
        return (Color) secondColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    private Color getOtherColor() {
        return (Color) otherColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    private boolean getNumbers() {
        return (Boolean) numbersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }
}
