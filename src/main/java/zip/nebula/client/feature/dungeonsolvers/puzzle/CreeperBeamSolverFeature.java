package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.CreeperBeamAutoShooter;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.CreeperBeamSupport;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.CreeperBeamSupport.BeamPair;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class CreeperBeamSolverFeature implements FeatureBase {
    public static final CreeperBeamSolverFeature INSTANCE = new CreeperBeamSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "autoMode", "getAutoMode()I", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "shotDelay", "getShotDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "retryDelay", "getRetryDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "connectingLines", "getConnectingLines()Z", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CreeperBeamSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0)
    };

    public static final SettingCategory creeperBeamSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Creeper Beam Solver", null, 2, null
    );

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Enable Creeper Beam Solver", null, null, boolVal -> handleEnabledToggled((Boolean) boolVal), 12, null
    );
    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Auto Creeper Beam", null, CreeperBeamSolverFeature::shouldHideWhenDisabled, boolVal -> handleAutoToggled((Boolean) boolVal), 4, null
    );
    public static final DropdownSetting autoModeDelegate;
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, CreeperBeamSolverFeature::shouldHideRotationMultiplier, null, 324, null
    );
    public static final SliderSetting shotDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 500, "Shot Delay", null, 150, 1000, 0, null, CreeperBeamSolverFeature::shouldHideAutoSettings, null, 356, null
    );
    public static final SliderSetting retryDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1000, "Retry Delay", null, 500, 3000, 0, null, CreeperBeamSolverFeature::shouldHideAutoSettings, null, 356, null
    );
    public static final ToggleSetting connectingLinesSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Connecting Lines", null, CreeperBeamSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 2.0, "Line Width", null, 0.5, 5.0, 1, null, CreeperBeamSolverFeature::shouldHideLineWidth, null, 324, null
    );
    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Render Through Walls", null, CreeperBeamSolverFeature::shouldHideWhenDisabled, null, 20, null
    );

    private static final Lazy<List<BeamPair>> localSolutionsLazy = LazyKt.lazy(CreeperBeamSupport::loadBeamSolutions);

    private static DungeonRoom currentRoom;
    private static RoomTransform roomTransform;
    private static List<BeamPair> roomBeamPairs = CollectionsKt.emptyList();
    private static List<BeamPair> activeBeamPairs = CollectionsKt.emptyList();
    private static final Set<BeamPair> completedPairs = new LinkedHashSet<>();
    private static CreeperBeamAutoShooter beamAutoShooter;
    private static boolean autoPausedByError;

    static {
        autoModeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Auto Mode",
            null,
            new String[]{"Legit", "Silent"},
            CreeperBeamSolverFeature::shouldHideAutoSettings,
            number -> handleAutoModeChanged(KotlinReflectBridge.unboxInt(number)),
            4,
            null
        );
    }

    private CreeperBeamSolverFeature() {
    }

    @Override
    public SettingCategory getSettingCategory() {
        return creeperBeamSolverCategory;
    }

    public static List<BeamPair> getActiveItems() {
        return activeBeamPairs;
    }

    public static Set<BeamPair> getCompletedPairs() {
        return completedPairs;
    }

    public Set<BlockPos> collectSeaLanternSet() {
        return CreeperBeamSupport.collectRemainingSeaLanterns(activeBeamPairs);
    }

    public int getAutoModeValue() {
        return ((Number) autoModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    public double getRotationMultiplierValue() {
        return ((Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3])).doubleValue();
    }

    public int getShotDelayMs() {
        return ((Number) shotDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
    }

    public int getRetryDelayMs() {
        return ((Number) retryDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
    }

    public void onAutoBeamAborted(String reason) {
        autoPausedByError = true;
        this.stopAutoShooter(true);
        NebulaChatLogger.processTextSecondary("Auto Creeper Beam", reason + ". Toggle Auto Creeper Beam to retry.");
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getConnectingLines() {
        return (Boolean) connectingLinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private Number getLineWidth() {
        return (Number) lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public static final boolean shouldHideWhenDisabled() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldHideAutoSettings() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldHideRotationMultiplier() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getAutoModeValue() != 0;
    }

    public static final boolean shouldHideLineWidth() {
        return !INSTANCE.getEnabled() || !INSTANCE.getConnectingLines();
    }

    public static final Unit handleEnabledToggled(boolean enabled) {
        if (!enabled) {
            INSTANCE.resetRoomState();
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleAutoToggled(boolean enabled) {
        INSTANCE.resetAutoShooterAndFlags();
        return Unit.INSTANCE;
    }

    public static final Unit handleAutoModeChanged(int mode) {
        INSTANCE.resetAutoShooterAndFlags();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start event) {
        DungeonRoom room = this.resolveActiveCreeperRoom();
        if (room == null) {
            this.resetRoomState();
            return;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        RoomTransform transform = nameInfo != null ? nameInfo.getRoomTransform() : null;
        if (transform == null) {
            this.resetRoomState();
            return;
        }
        if (currentRoom != room || !Objects.equals(roomTransform, transform)) {
            this.resetRoomState();
            currentRoom = room;
            roomTransform = transform;
            List<BeamPair> localPairs = localSolutionsLazy.getValue();
            List<BeamPair> transformed = new ArrayList<>(localPairs.size());
            for (BeamPair localPair : localPairs) {
                transformed.add(localPair.toWorld(transform));
            }
            roomBeamPairs = transformed;
        }
        if (!CreeperBeamSupport.areRoomChunksLoaded(room)) {
            activeBeamPairs = CollectionsKt.emptyList();
            this.stopAutoShooter(true);
            return;
        }
        activeBeamPairs = CreeperBeamSupport.filterActiveBeamPairs(roomBeamPairs);
        if (beamAutoShooter != null) {
            beamAutoShooter.clearExpiredTarget();
        }
        if (beamAutoShooter != null) {
            beamAutoShooter.updateAutoShooter();
        }
        if (!this.getAuto() || autoPausedByError || activeBeamPairs.isEmpty()) {
            this.stopAutoShooter(true);
        }
        if ((MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null)
            && beamAutoShooter != null) {
            ShortbowEtherwarpSolver.releaseControlsDefault(beamAutoShooter, false, 1, null);
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        this.stopAutoShooter(false);
        this.resetRoomState();
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre event) {
        DungeonRoom room = currentRoom;
        if (room == null || !this.canRunAutoBeam(room)) {
            return;
        }
        if (beamAutoShooter == null) {
            if (MinecraftAccessor.getPlayer().getY() != 75.0 || !MinecraftAccessor.getPlayer().onGround()) {
                return;
            }
            beamAutoShooter = new CreeperBeamAutoShooter(room, roomTransform);
        }
        beamAutoShooter.saveOriginalHotbarSlot();
    }

    private boolean canRunAutoBeam(DungeonRoom room) {
        if (!this.getAuto() || autoPausedByError || activeBeamPairs.isEmpty() || this.resolveActiveCreeperRoom() != room) {
            return false;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        if (!Objects.equals(nameInfo != null ? nameInfo.getRoomTransform() : null, roomTransform)
            || !CreeperBeamSupport.areRoomChunksLoaded(room)) {
            return false;
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.overlay() != null) {
            return false;
        }
        return !DungeonSwapQueue.INSTANCE.isEntry()
            && !HotbarSwapManager.INSTANCE.isState()
            && !MinecraftAccessor.getInstance().gameMode.isDestroying()
            && !MinecraftAccessor.getPlayer().isHandsBusy();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        DungeonRoom room = currentRoom;
        if (room == null || this.resolveActiveCreeperRoom() != room) {
            return;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        if (!Objects.equals(nameInfo != null ? nameInfo.getRoomTransform() : null, roomTransform)
            || !CreeperBeamSupport.areRoomChunksLoaded(room)) {
            return;
        }
        boolean depthTest = !this.getThroughWalls();
        for (BeamPair pair : activeBeamPairs) {
            Color color = pair.getColor();
            Color fillColor = ColorUtil.withAlpha(color, 80);
            for (BlockPos pos : List.of(pair.getFirst(), pair.getSecond())) {
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE, event, new AABB(pos), fillColor, color, 0.0, depthTest, depthTest, 8, null
                );
            }
            if (this.getConnectingLines()) {
                WorldRender3D.INSTANCE.handleRenderDEventExtra(
                    event,
                    WorldUtils.centerOf(pair.getFirst()),
                    WorldUtils.centerOf(pair.getSecond()),
                    color,
                    this.getLineWidth().doubleValue(),
                    depthTest
                );
            }
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post event) {
        if (currentRoom == null || this.resolveActiveCreeperRoom() != currentRoom) {
            return;
        }
        DungeonRoomNameUtil nameInfo = currentRoom.getUnknown();
        if (!Objects.equals(nameInfo != null ? nameInfo.getRoomTransform() : null, roomTransform)) {
            return;
        }
        CreeperBeamAutoShooter shooter = beamAutoShooter;
        if (shooter == null) {
            return;
        }
        switch (event.getPacket()) {
            case ClientboundSoundPacket soundPacket -> shooter.handleSoundPacket(soundPacket);
            case ClientboundPlayerPositionPacket _ -> shooter.validateCurrentAim();
            case null, default -> {
            }
        }
    }

    private DungeonRoom resolveActiveCreeperRoom() {
        if (!this.getEnabled()
            || !DungeonBossPhaseTracker.INSTANCE.isActive()
            || DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
            || MinecraftAccessor.getLevel() == null
            || MinecraftAccessor.getPlayer() == null) {
            return null;
        }
        if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.CREEPER_BEAMS), true)) {
            return null;
        }
        DungeonRoom room = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
        if (room == null || !Objects.equals(room.getData().getName(), DungeonPuzzleType.CREEPER_BEAMS.getLabel())) {
            return null;
        }
        if (room.getCheckmark() == DungeonRoomCheckmark.GREEN
            || room.getCheckmark() == DungeonRoomCheckmark.CLEARED
            || room.getCheckmark() == DungeonRoomCheckmark.FAILED) {
            return null;
        }
        return room;
    }

    private void resetRoomState() {
        this.resetAutoShooterAndFlags();
        currentRoom = null;
        roomTransform = null;
        roomBeamPairs = CollectionsKt.emptyList();
        activeBeamPairs = CollectionsKt.emptyList();
        completedPairs.clear();
    }

    private void resetAutoShooterAndFlags() {
        this.stopAutoShooter(true);
        autoPausedByError = false;
    }

    private void stopAutoShooter(boolean restoreSlot) {
        CreeperBeamAutoShooter activeShooter = beamAutoShooter;
        if (activeShooter != null) {
            beamAutoShooter = null;
            activeShooter.resetSolver(restoreSlot);
        }
    }
}
