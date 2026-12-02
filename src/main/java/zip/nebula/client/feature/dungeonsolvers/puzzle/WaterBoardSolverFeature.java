package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.Action;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.LeverColor;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.WaterBoardPlan;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.WaterBoardRunner;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardSolverSupport;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardSolverSupport.ScannedBoard;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class WaterBoardSolverFeature implements FeatureBase {
    public static final WaterBoardSolverFeature INSTANCE = new WaterBoardSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "solutionDataset", "getSolutionDataset()I", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "autoMode", "getAutoMode()I", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "nextColor", "getNextColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "remainingColor", "getRemainingColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "showLines", "getShowLines()Z", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(WaterBoardSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0)
    };

    public static final SettingCategory waterBoardSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Water Board Solver", null, 2, null
    );

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Enable Water Board Solver", null, null, boolVal -> handleBoardSolver((Boolean) boolVal), 12, null
    );
    public static final DropdownSetting solutionDatasetDelegate;
    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Auto Water", null, WaterBoardSolverFeature::shouldHideWhenDisabled, boolVal -> handleAutoToggled((Boolean) boolVal), 4, null
    );
    public static final DropdownSetting autoModeDelegate;
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, WaterBoardSolverFeature::shouldHideRotationMultiplier, null, 324, null
    );
    public static final ColorSetting nextColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.GREEN, "Next Lever Color", null, WaterBoardSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final ColorSetting remainingColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.ORANGE, "Remaining Levers Color", null, WaterBoardSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final ToggleSetting showLinesSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Connecting Lines", null, WaterBoardSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 2.0, "Line Width", null, 0.5, 5.0, 1, null, WaterBoardSolverFeature::shouldHideWhenDisabled, null, 324, null
    );
    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Render Through Walls", null, WaterBoardSolverFeature::shouldHideWhenDisabled, null, 20, null
    );

    private static final BlockPos[] ROOM_CORNER_CHECKS = new BlockPos[]{
        new BlockPos(10, 0, 5),
        new BlockPos(20, 0, 5),
        new BlockPos(10, 0, 27),
        new BlockPos(20, 0, 27)
    };

    private static final Lazy<Map<String, Map<String, List<Action>>>> defaultSolutionsLazy = LazyKt.lazy(
        () -> WaterBoardSolverSupport.loadSolutions("water-board-solutions.json")
    );
    private static final Lazy<Map<String, Map<String, List<Action>>>> efficientSolutionsLazy = LazyKt.lazy(
        () -> WaterBoardSolverSupport.loadSolutions("water-board-efficient-solutions.json")
    );

    static final WaterBoardRunner waterBoardRunner = new WaterBoardRunner();
    static DungeonRoom currentRoom;
    static RoomTransform roomTransform;
    static WaterBoardPlan waterBoardPlan;
    static Map<BlockPos, LeverColor> leverPosMap = MapsKt.emptyMap();
    static final Map<LeverColor, Boolean> poweredLevers = new LinkedHashMap<>();
    static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    static Action pendingAction;
    static BlockPos pendingWarpPos;
    static Integer savedHotbarSlot;
    static boolean controlsLocked;
    static Integer readySinceTick;
    static BlockPos activeRotationPos;
    static boolean activeRotationIsWarp;
    static boolean rotationCompleted;
    static boolean rotationInFlight;
    static int rotationEpoch;
    static String errorMessage;

    static {
        solutionDatasetDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Solution Dataset", null, new String[]{"Desco1", "Efficient"}, WaterBoardSolverFeature::shouldHideWhenDisabled, null, 36, null
        );
        autoModeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Auto Mode",
            null,
            new String[]{"Legit", "Silent"},
            WaterBoardSolverFeature::shouldHideAutoMode,
            number -> handleAutoModeChanged(KotlinReflectBridge.unboxInt(number)),
            4,
            null
        );
    }

    private WaterBoardSolverFeature() {
    }

    @Override
    public SettingCategory getSettingCategory() {
        return waterBoardSolverCategory;
    }

    boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    int getSolutionDataset() {
        return ((Number) solutionDatasetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    int getAutoMode() {
        return ((Number) autoModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Color getNextColor() {
        return (Color) nextColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private Color getRemainingColor() {
        return (Color) remainingColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private boolean getShowLines() {
        return (Boolean) showLinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private Number getLineWidth() {
        return (Number) lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public static final boolean shouldHideWhenDisabled() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldHideAutoMode() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldHideRotationMultiplier() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getAutoMode() != 0;
    }

    public static final Unit handleBoardSolver(boolean enabled) {
        if (!enabled) {
            WaterBoardAutoHelper.resetRoomState();
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleAutoToggled(boolean enabled) {
        WaterBoardAutoHelper.abortAutoRun();
        return Unit.INSTANCE;
    }

    public static final Unit handleAutoModeChanged(int mode) {
        WaterBoardAutoHelper.abortAutoRun();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre event) {
        WaterBoardAutoHelper.runPreKeybinds(this);
    }

    public static final Packet createUseItemPacket(Rotation rotation, int sequence) {
        return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, sequence, rotation.getYaw(), rotation.getPitch());
    }

    @Subscribe
    public final void onUnload(ChunkEvent.Unload event) {
        this.markOutOfSyncIfChunkMatches(event.getChunk().getPos());
    }

    @Subscribe
    public final void onLoad(ChunkEvent.Load event) {
        this.markOutOfSyncIfChunkMatches(event.getChunk().getPos());
    }

    private void markOutOfSyncIfChunkMatches(ChunkPos chunkPos) {
        if (waterBoardPlan == null) {
            return;
        }
        for (BlockPos pos : leverPosMap.keySet()) {
            if (pos.getX() >> 4 == chunkPos.x() && pos.getZ() >> 4 == chunkPos.z()) {
                waterBoardPlan.markOutOfSync();
                return;
            }
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        DungeonRoom room = currentRoom;
        RoomTransform transform = roomTransform;
        WaterBoardPlan plan = waterBoardPlan;
        if (room == null || transform == null || plan == null || this.resolveActiveWaterBoardRoom() != room) {
            return;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        if (!Objects.equals(nameInfo != null ? nameInfo.getRoomTransform() : null, transform)
            || !this.areRoomChunksLoaded(transform)) {
            return;
        }
        WaterBoardSolverSupport.renderOverlay(
            event,
            transform,
            plan,
            this.getAuto(),
            errorMessage,
            this.getThroughWalls(),
            this.getNextColor(),
            this.getRemainingColor(),
            this.getLineWidth().doubleValue(),
            this.getShowLines()
        );
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        WaterBoardAutoHelper.releaseControls(false);
        WaterBoardAutoHelper.resetRoomState();
        waterBoardRunner.reset();
        errorMessage = null;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start event) {
        if ((pendingAction != null || pendingWarpPos != null)
            && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            WaterBoardAutoHelper.failAutoWater("No server confirmation within two seconds");
        }
        if (!WaterBoardAutoHelper.isAutoReady(this)
            || MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.overlay() != null) {
            WaterBoardAutoHelper.releaseControls(true);
            return;
        }
        if (!controlsLocked) {
            if (!WaterBoardAutoHelper.isAtStartingSpot(this)) {
                readySinceTick = null;
            } else if (readySinceTick == null) {
                readySinceTick = MinecraftAccessor.getPlayer().tickCount;
            }
        }
    }

    @Subscribe
    public final void onStartAlt(ClientTickEvent.Start event) {
        if (!this.isFeatureActiveInDungeon() || (currentRoom != null && this.isRoomCompleted(currentRoom))) {
            WaterBoardAutoHelper.resetRoomState();
            return;
        }
        DungeonRoom room = this.resolveActiveWaterBoardRoom();
        if (room == null) {
            room = currentRoom;
            if (room == null) {
                return;
            }
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        RoomTransform transform = nameInfo != null ? nameInfo.getRoomTransform() : null;
        if (transform == null) {
            return;
        }
        if (currentRoom != room || !Objects.equals(roomTransform, transform)) {
            WaterBoardAutoHelper.resetRoomState();
            currentRoom = room;
            roomTransform = transform;
        }
        if (waterBoardPlan == null && this.areRoomChunksLoaded(transform)) {
            this.initializeBoardPlan(transform);
        }
    }

    private void initializeBoardPlan(RoomTransform transform) {
        if (waterBoardRunner.isActive()) {
            WaterBoardPlan outOfSync = new WaterBoardPlan(CollectionsKt.emptyList());
            outOfSync.markOutOfSync();
            waterBoardPlan = outOfSync;
            return;
        }
        Map<String, Map<String, List<Action>>> dataset = this.getSolutionDataset() == 1
            ? efficientSolutionsLazy.getValue()
            : defaultSolutionsLazy.getValue();
        ScannedBoard scanned = WaterBoardSolverSupport.scanRoomBoard(
            transform, dataset, ServerTickTracker.INSTANCE.getTotalServerTicks()
        );
        if (scanned == null) {
            return;
        }
        waterBoardPlan = scanned.plan();
        leverPosMap = scanned.worldPosToLever();
        poweredLevers.clear();
        poweredLevers.putAll(scanned.poweredStates());
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post event) {
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
            this.handlePlayerTeleportPacket();
        }
        if (!this.isFeatureActiveInDungeon()
            || currentRoom == null
            || this.isRoomCompleted(currentRoom)
            || waterBoardPlan == null) {
            return;
        }
        switch (event.getPacket()) {
            case ClientboundBlockUpdatePacket blockPacket ->
                this.handleBlockStateUpdate(blockPacket.getPos(), blockPacket.getBlockState());
            case ClientboundSectionBlocksUpdatePacket sectionPacket ->
                sectionPacket.runUpdates(this::handleBlockStateUpdate);
            case null, default -> {
            }
        }
    }

    private void handlePlayerTeleportPacket() {
        if (!controlsLocked) {
            readySinceTick = null;
        }
        if (pendingWarpPos == null) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (Objects.equals(player != null ? player.blockPosition() : null, pendingWarpPos.above())) {
            pendingWarpPos = null;
            WaterBoardAutoHelper.cancelRotation();
        } else {
            WaterBoardAutoHelper.failAutoWater("Etherwarp landed at an unexpected position");
        }
    }

    private void handleBlockStateUpdate(BlockPos pos, BlockState state) {
        LeverColor leverColor = leverPosMap.get(pos);
        WaterBoardPlan plan = waterBoardPlan;
        if (leverColor == null || plan == null) {
            return;
        }
        if (!Objects.equals(state.getBlock(), Blocks.LEVER)) {
            plan.markOutOfSync();
            WaterBoardAutoHelper.releaseControls(true);
            return;
        }
        boolean isPowered = state.getValue(LeverBlock.POWERED);
        Boolean previousPowered = poweredLevers.put(leverColor, isPowered);
        if (previousPowered == null || previousPowered == isPowered) {
            return;
        }
        plan.handleLeverColor(leverColor, ServerTickTracker.INSTANCE.getTotalServerTicks());
        if (pendingAction != null && pendingAction.getLever() == leverColor) {
            pendingAction = null;
            WaterBoardAutoHelper.cancelRotation();
        }
        if (plan.isActive() || plan.getItems().isEmpty()) {
            WaterBoardAutoHelper.releaseControls(true);
        }
    }

    DungeonRoom resolveActiveWaterBoardRoom() {
        if (!this.isFeatureActiveInDungeon()) {
            return null;
        }
        DungeonRoom room = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
        if (room == null) {
            return null;
        }
        if (Objects.equals(room.getData().getName(), DungeonPuzzleType.WATER_BOARD.getLabel()) && !this.isRoomCompleted(room)) {
            return room;
        }
        return null;
    }

    private boolean isFeatureActiveInDungeon() {
        return this.getEnabled()
            && MinecraftAccessor.getLevel() != null
            && MinecraftAccessor.getPlayer() != null
            && DungeonBossPhaseTracker.INSTANCE.isActive()
            && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
            && !Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.WATER_BOARD), true);
    }

    private boolean isRoomCompleted(DungeonRoom room) {
        return room.getCheckmark() == DungeonRoomCheckmark.GREEN
            || room.getCheckmark() == DungeonRoomCheckmark.CLEARED
            || room.getCheckmark() == DungeonRoomCheckmark.FAILED;
    }

    boolean areRoomChunksLoaded(RoomTransform transform) {
        for (BlockPos localCorner : ROOM_CORNER_CHECKS) {
            BlockPos worldCorner = transform.localToWorldPos(localCorner);
            if (!DungeonRoomCatalog.INSTANCE.canHandleCount(worldCorner.getX(), worldCorner.getZ())) {
                return false;
            }
        }
        return true;
    }

    public static final void onRotationCancelled(int epoch) {
        if (epoch == rotationEpoch) {
            rotationInFlight = false;
            WaterBoardAutoHelper.cancelRotation();
        }
    }

    public static final void onRotationCompleted(int epoch) {
        if (epoch == rotationEpoch) {
            rotationCompleted = true;
            rotationInFlight = false;
        }
    }
}
