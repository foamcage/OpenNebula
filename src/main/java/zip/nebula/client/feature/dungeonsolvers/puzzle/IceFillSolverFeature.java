package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.awt.Color;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.IceFillSolverSupport;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class IceFillSolverFeature implements FeatureBase {
    public static final IceFillSolverFeature INSTANCE = new IceFillSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(IceFillSolverFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "aotvMode", "getAotvMode()I", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "waitForConfirmation", "getWaitForConfirmation()Z", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "aotvTickDelay", "getAotvTickDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "forbidSprinting", "getForbidSprinting()Z", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "maxTickDistance", "getMaxTickDistance()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "pathColor", "getPathColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "startColor", "getStartColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "endColor", "getEndColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(IceFillSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0)
    };

    public static final SettingCategory iceFillSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Ice Fill Solver", null, 2, null
    );

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Enable Ice Fill Solver", null, null, boolVal -> handleEnabledToggled((Boolean) boolVal), 12, null
    );
    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Auto Ice Fill", null, IceFillSolverFeature::shouldHideWhenDisabled, boolVal -> handleAutoConfigChanged(), 4, null
    );
    public static final DropdownSetting modeDelegate;
    public static final DropdownSetting aotvModeDelegate;
    public static final ToggleSetting waitForConfirmationSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Wait for server confirmation", null, IceFillSolverFeature::shouldHideAotvSettings, boolVal -> handleAutoConfigChanged(), 4, null
    );
    public static final SliderSetting aotvTickDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 3, "AOTV Tick Delay", null, 1, 20, 0, null, IceFillSolverFeature::shouldHideAotvTickDelay, null, 324, null
    );
    public static final ToggleSetting forbidSprintingSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Forbid Sprinting", null, IceFillSolverFeature::shouldHideWalkingSettings, null, 20, null
    );
    public static final SliderSetting maxTickDistanceSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0.95, "Max Distance per Tick", null, 0.1, 0.95, 2, null, IceFillSolverFeature::shouldHideWalkingSettings, null, 324, null
    );
    public static final ColorSetting pathColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.GREEN, "Path Color", null, IceFillSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final ColorSetting startColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.BLUE, "Start Color", null, IceFillSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final ColorSetting endColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.RED, "End Color", null, IceFillSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 3.0, "Line Width", null, 0.5, 5.0, 1, null, IceFillSolverFeature::shouldHideWhenDisabled, null, 324, null
    );
    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Render Through Walls", null, IceFillSolverFeature::shouldHideWhenDisabled, null, 20, null
    );

    public static final List<IceGridCoord> ITEMS;
    public static DungeonRoom aimState;
    public static RoomTransform roomTransform;
    public static IceFillMovementController iceFillMovementController;
    public static BlockPos targetPos;
    public static Pair<BlockPos, Integer> pairValue;

    static {
        modeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Mode",
            null,
            new String[]{"Walking", "AOTV"},
            IceFillSolverFeature::shouldHideAutoSettings,
            number -> {
                KotlinReflectBridge.unboxInt(number);
                return handleAutoConfigChanged();
            },
            4,
            null
        );
        aotvModeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "AOTV Mode",
            null,
            new String[]{"Legit", "Silent"},
            IceFillSolverFeature::shouldHideAotvSettings,
            number -> {
                KotlinReflectBridge.unboxInt(number);
                return handleAutoConfigChanged();
            },
            4,
            null
        );
        ITEMS = CollectionsKt.listOf(new IceGridCoord[]{
            new IceGridCoord(69, 14, 16, 7, 9),
            new IceGridCoord(70, 13, 17, 12, 16),
            new IceGridCoord(71, 12, 18, 19, 25)
        });
    }

    private IceFillSolverFeature() {
    }

    @Override
    public SettingCategory getSettingCategory() {
        return iceFillSolverCategory;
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

    private int getAotvMode() {
        return ((Number) aotvModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    private boolean getWaitForConfirmation() {
        return (Boolean) waitForConfirmationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Number getAotvTickDelay() {
        return (Number) aotvTickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private boolean getForbidSprinting() {
        return (Boolean) forbidSprintingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private Number getMaxTickDistance() {
        return (Number) maxTickDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private Color getPathColor() {
        return (Color) pathColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private Color getStartColor() {
        return (Color) startColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private Color getEndColor() {
        return (Color) endColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    private Number getLineWidth() {
        return (Number) lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public static final boolean shouldHideWhenDisabled() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldHideAutoSettings() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldHideWalkingSettings() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 0;
    }

    public static final boolean shouldHideAotvSettings() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 1;
    }

    public static final boolean shouldHideAotvTickDelay() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 1 || INSTANCE.getWaitForConfirmation();
    }

    public static final Unit handleEnabledToggled(boolean enabled) {
        if (!enabled) {
            INSTANCE.resetRoomState();
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleAutoConfigChanged() {
        handleIceFillSolverFeature(INSTANCE, false, 1, null);
        targetPos = null;
        return Unit.INSTANCE;
    }

    public static void handleIceFillSolverFeature(IceFillSolverFeature feature, boolean restoreSlot, int mask, Object marker) {
        if ((mask & 1) != 0) {
            restoreSlot = true;
        }
        feature.stopMovementController(restoreSlot);
    }

    public static final void handleIceFillSolverFeature(IceFillSolverFeature feature, String message) {
        feature.failAutoFill(message);
    }

    public static final boolean canIceFillSolverFeature(IceFillSolverFeature feature) {
        return feature.getForbidSprinting();
    }

    public static final boolean canIceFillSolverFeatureNow(IceFillSolverFeature feature) {
        return feature.getWaitForConfirmation();
    }

    public static final int resolveIceFillSolverFeature(IceFillSolverFeature feature) {
        return feature.getAotvMode();
    }

    public static final int resolveIceFillSolverFeatureNow(IceFillSolverFeature feature) {
        return feature.getMode();
    }

    public static final Number resolveAmount(IceFillSolverFeature feature) {
        return feature.getMaxTickDistance();
    }

    public static final Number resolveAmountNow(IceFillSolverFeature feature) {
        return feature.getAotvTickDelay();
    }

    public static final PlayerPhysicsSimulator resolveSimPlayerState(IceFillSolverFeature feature) {
        PlayerPhysicsSimulator simulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
        simulator.applyPlayer(MinecraftAccessor.getPlayer());
        return simulator;
    }

    public static final DungeonRoom resolveAimState(IceFillSolverFeature feature) {
        return feature.resolveActiveIceFillRoom();
    }

    public static final List getITEMS() {
        return ITEMS;
    }

    public static final IceFillMovementController getIceFillMovementController() {
        return iceFillMovementController;
    }

    public static final RoomTransform getRoomTransform() {
        return roomTransform;
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post event) {
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
            pairValue = null;
            if (iceFillMovementController != null) {
                iceFillMovementController.updateFillMovementDirect();
            }
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        DungeonRoom room = aimState;
        if (room == null || this.resolveActiveIceFillRoom() != room) {
            return;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        if (!Objects.equals(nameInfo != null ? nameInfo.getRoomTransform() : null, roomTransform)
            || !IceFillSolverSupport.areRoomChunksLoaded(room)) {
            return;
        }
        IceFillSolverSupport.renderBoards(
            event,
            ITEMS,
            this.getPathColor(),
            this.getStartColor(),
            this.getEndColor(),
            this.getLineWidth().doubleValue(),
            this.getThroughWalls()
        );
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start event) {
        DungeonRoom room = this.resolveActiveIceFillRoom();
        if (room == null) {
            if (aimState != null) {
                this.resetRoomState();
            }
            return;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        RoomTransform transform = nameInfo != null ? nameInfo.getRoomTransform() : null;
        if (transform == null) {
            this.resetRoomState();
            return;
        }
        if (aimState != room || !Objects.equals(roomTransform, transform)) {
            this.resetRoomState();
            aimState = room;
            roomTransform = transform;
        }
        if (!IceFillSolverSupport.areRoomChunksLoaded(room)) {
            pairValue = null;
            if (iceFillMovementController != null) {
                this.failAutoFill("The board is no longer loaded");
            }
            for (IceGridCoord grid : ITEMS) {
                grid.updateGridCoord();
            }
            return;
        }
        for (IceGridCoord grid : ITEMS) {
            Board board = IceFillSolverSupport.scanBoard(grid, transform);
            if (board == null) {
                grid.updateGridCoord();
            } else {
                IceFillSolverSupport.syncGridBoard(grid, board, aimState, roomTransform);
            }
        }
        this.tickAutoIceFill();
    }

    private void tickAutoIceFill() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (!this.getAuto() || player == null) {
            return;
        }
        BlockPos standingBelow = player.blockPosition().below();
        if (targetPos != null) {
            if (Objects.equals(standingBelow, targetPos)) {
                return;
            }
            targetPos = null;
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.overlay() != null) {
            pairValue = null;
            if (iceFillMovementController != null) {
                this.failAutoFill("A screen was opened");
            }
            return;
        }
        if (iceFillMovementController == null && !this.tryStartMovementController(player, standingBelow)) {
            return;
        }
        if (iceFillMovementController != null) {
            iceFillMovementController.updateFillMovementCached();
        }
    }

    private boolean tryStartMovementController(LocalPlayer player, BlockPos standingBelow) {
        if (!player.onGround() || player.getAbilities().flying) {
            pairValue = null;
            return false;
        }
        int boardIndex = IceFillSolverSupport.findStandingStartBoardIndex(ITEMS, standingBelow);
        if (boardIndex < 0) {
            pairValue = null;
            return false;
        }
        Pair<BlockPos, Integer> readySince = pairValue;
        if (readySince == null || !Objects.equals(readySince.getFirst(), standingBelow)) {
            pairValue = TuplesKt.to(standingBelow, player.tickCount);
            return false;
        }
        if (player.tickCount - readySince.getSecond() < 3) {
            return false;
        }
        pairValue = null;
        iceFillMovementController = new IceFillMovementController(boardIndex);
        return true;
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre event) {
        if (this.getAuto()
            && this.getEnabled()
            && MinecraftAccessor.getInstance().gui.screen() == null
            && MinecraftAccessor.getInstance().gui.overlay() == null
            && iceFillMovementController != null) {
            iceFillMovementController.updateFillMovementActive();
        }
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End event) {
        if (iceFillMovementController != null) {
            iceFillMovementController.updateFillMovementNext();
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        this.stopMovementController(false);
        this.resetRoomState();
    }

    private DungeonRoom resolveActiveIceFillRoom() {
        if (!this.getEnabled()
            || !DungeonBossPhaseTracker.INSTANCE.isActive()
            || DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
            || MinecraftAccessor.getLevel() == null) {
            return null;
        }
        if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.ICE_FILL), true)) {
            return null;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        BlockPos playerPos = player != null ? player.blockPosition() : null;
        if (playerPos == null) {
            return null;
        }
        DungeonRoom room = DungeonRoomCatalog.INSTANCE.resolveEntry(playerPos);
        if (room == null || !Objects.equals(room.getData().getName(), DungeonPuzzleType.ICE_FILL.getLabel())) {
            return null;
        }
        if (room.getCheckmark() == DungeonRoomCheckmark.GREEN
            || room.getCheckmark() == DungeonRoomCheckmark.CLEARED
            || room.getCheckmark() == DungeonRoomCheckmark.FAILED) {
            return null;
        }
        return room;
    }

    private void failAutoFill(String reason) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        BlockPos playerPos = player != null ? player.blockPosition() : null;
        targetPos = playerPos != null ? playerPos.below() : null;
        handleIceFillSolverFeature(this, false, 1, null);
        NebulaChatLogger.processTextSecondary(
            "Auto Ice Fill", reason + ". Step off and back onto the first ice block to restart."
        );
    }

    private void stopMovementController(boolean restoreSlot) {
        pairValue = null;
        IceFillMovementController controller = iceFillMovementController;
        if (controller != null) {
            iceFillMovementController = null;
            controller.setFillMovement(restoreSlot);
        }
    }

    private void resetRoomState() {
        handleIceFillSolverFeature(this, false, 1, null);
        targetPos = null;
        for (IceGridCoord grid : ITEMS) {
            grid.updateGridCoord();
        }
        aimState = null;
        roomTransform = null;
    }

    public static final class IceGridCoord {
        public final int counter;
        public final int activeCounter;
        public final int currentCounter;
        public final int primaryCounter;
        public final int secondaryCounter;
        public Board board;
        public BlockPos targetPos;
        public List items;
        public Job job;
        public long lastTimestamp;

        public IceGridCoord(int counter, int activeCounter, int currentCounter, int primaryCounter, int secondaryCounter) {
            this.counter = counter;
            this.activeCounter = activeCounter;
            this.currentCounter = currentCounter;
            this.primaryCounter = primaryCounter;
            this.secondaryCounter = secondaryCounter;
            this.items = CollectionsKt.emptyList();
        }

        public int getCounter() {
            return this.counter;
        }

        public int getActiveCounter() {
            return this.activeCounter;
        }

        public int getCurrentCounter() {
            return this.currentCounter;
        }

        public int getPrimaryCounter() {
            return this.primaryCounter;
        }

        public int getSecondaryCounter() {
            return this.secondaryCounter;
        }

        public Board getBoard() {
            return this.board;
        }

        public void setBoard(Board board) {
            this.board = board;
        }

        public BlockPos getTargetPos() {
            return this.targetPos;
        }

        public void setTargetPos(BlockPos targetPos) {
            this.targetPos = targetPos;
        }

        public List getItems() {
            return this.items;
        }

        public void setItems(List items) {
            this.items = items;
        }

        public void setJob(Job job) {
            this.job = job;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public void updateGridCoord() {
            this.lastTimestamp++;
            if (this.job != null) {
                KotlinStdlib.cancelJob(this.job, null, 1);
            }
            this.job = null;
            this.board = null;
            this.targetPos = null;
            this.items = CollectionsKt.emptyList();
        }
    }

    public record Board(Set spaces, Set filled, BlockPos start, BlockPos end) {
        public Set getSpaces() {
            return this.spaces;
        }

        public Set getFilled() {
            return this.filled;
        }

        public BlockPos getStart() {
            return this.start;
        }

        public BlockPos getEnd() {
            return this.end;
        }
    }

    public enum MovementGait {
        SPRINT(1.0F, true, false, 4, null),
        WALK(1.0F, false, false, 6, null),
        COAST(0.0F, false, false, 6, null),
        BACK(-1.0F, false, false, 6, null),
        SNEAK_WALK(1.0F, false, true, 2, null),
        SNEAK_COAST(0.0F, false, true, 2, null),
        SNEAK_BACK(-1.0F, false, true, 2, null);

        public static final EnumEntries<MovementGait> ENTRIES = EnumEntriesKt.enumEntries(values());

        public final float threshold;
        public final boolean active;
        public final boolean currentActive;

        MovementGait(float threshold, boolean active, boolean currentActive) {
            this.threshold = threshold;
            this.active = active;
            this.currentActive = currentActive;
        }

        MovementGait(float threshold, boolean active, boolean currentActive, int mask, DefaultConstructorMarker marker) {
            this(threshold, (mask & 2) == 0 && active, (mask & 4) == 0 && currentActive);
        }

        public float getThreshold() {
            return this.threshold;
        }

        public boolean isActive() {
            return this.active;
        }

        public boolean isCurrentActive() {
            return this.currentActive;
        }

        public MovementGait getMovementGait() {
            if (this.threshold > 0.0F) {
                return SNEAK_WALK;
            }
            if (this.threshold < 0.0F) {
                return SNEAK_BACK;
            }
            return SNEAK_COAST;
        }

        public void setPlayerPhysicsSimulator(PlayerPhysicsSimulator simulator) {
            simulator.setSecondaryFactor(this.threshold);
            simulator.setAlternateFactor(0.0F);
            simulator.setInternalEnabled(this.active);
            simulator.setDirectEnabled(this.currentActive);
            simulator.setExtendedEnabled(false);
            simulator.processTargetExtended();
        }

        public void updateMovementGait() {
            boolean forward = this.threshold > 0.0F;
            boolean backward = this.threshold < 0.0F;
            MovementController.OverrideClientInput.setExclusiveInputsDefault(
                MovementController.OverrideClientInput.INSTANCE,
                forward,
                backward,
                false,
                false,
                false,
                this.currentActive,
                this.active,
                28,
                null
            );
            if (!this.active) {
                MinecraftAccessor.getPlayer().setSprinting(false);
            }
        }

        public static EnumEntries<MovementGait> getEntries() {
            return ENTRIES;
        }
    }
}
