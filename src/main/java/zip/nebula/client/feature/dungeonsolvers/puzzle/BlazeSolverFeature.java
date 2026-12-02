package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.BlazeAutoShooter;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.BlazeSolverSupport;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.BlazeSolverSupport.ShootableBlaze;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BlazeSolverFeature implements FeatureBase {
    public static final BlazeSolverFeature INSTANCE = new BlazeSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(BlazeSolverFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "autoMode", "getAutoMode()I", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "shotDelay", "getShotDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "retryDelay", "getRetryDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "renderType", "getRenderType()I", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "firstBlazeColor", "getFirstBlazeColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "secondBlazeColor", "getSecondBlazeColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "thirdBlazeColor", "getThirdBlazeColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "outlineThickness", "getOutlineThickness()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "outlineInnerThickness", "getOutlineInnerThickness()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "glowRadius", "getGlowRadius()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "glowIntensity", "getGlowIntensity()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "glowFalloff", "getGlowFalloff()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "connectingLines", "getConnectingLines()Z", 0),
        new PropertyReference1Impl(BlazeSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0)
    };

    public static final SettingCategory blazeSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Blaze Solver", null, 2, null
    );

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Enable Blaze Solver", null, null, boolVal -> handleEnabledToggled((Boolean) boolVal), 12, null
    );
    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Auto Blaze", null, BlazeSolverFeature::shouldHideWhenDisabled, boolVal -> handleAutoToggled((Boolean) boolVal), 4, null
    );
    public static final DropdownSetting autoModeDelegate;
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, BlazeSolverFeature::shouldHideRotationMultiplier, null, 324, null
    );
    public static final SliderSetting shotDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 500, "Shot Delay", null, 150, 1000, 0, null, BlazeSolverFeature::shouldHideAutoSettings, null, 356, null
    );
    public static final SliderSetting retryDelaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1000, "Retry Delay", null, 500, 3000, 0, null, BlazeSolverFeature::shouldHideAutoSettings, null, 356, null
    );
    public static final DropdownSetting renderTypeDelegate;
    public static final ColorSetting firstBlazeColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.GREEN, "First Blaze Color", null, BlazeSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final ColorSetting secondBlazeColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, new Color(255, 165, 0), "Second Blaze Color", null, BlazeSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final ColorSetting thirdBlazeColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.RED, "Third Blaze Color", null, BlazeSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Render Through Walls", null, BlazeSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Edges Width", null, 0.5, 5.0, 1, null, BlazeSolverFeature::shouldHideBoxSettings, null, 324, null
    );
    public static final SliderSetting outlineThicknessSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 2.0, "Outline Thickness", null, 0.5, 5.0, 1, null, BlazeSolverFeature::shouldHideOutlineSettings, null, 324, null
    );
    public static final SliderSetting outlineInnerThicknessSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Outline Inner Thickness", null, 0.0, 5.0, 1, null, BlazeSolverFeature::shouldHideOutlineSettings, null, 324, null
    );
    public static final SliderSetting glowRadiusSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 16, "Glow Radius", null, 1, 16, 0, null, BlazeSolverFeature::shouldHideGlowSettings, null, 356, null
    );
    public static final SliderSetting glowIntensitySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Glow Intensity", null, 0.1, 4.0, 1, null, BlazeSolverFeature::shouldHideGlowSettings, null, 324, null
    );
    public static final SliderSetting glowFalloffSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 2.0, "Glow Falloff", null, 0.1, 8.0, 1, null, BlazeSolverFeature::shouldHideGlowSettings, null, 324, null
    );
    public static final ToggleSetting connectingLinesSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Connecting Lines", null, BlazeSolverFeature::shouldHideWhenDisabled, null, 20, null
    );
    public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Line Width", null, 0.5, 5.0, 1, null, BlazeSolverFeature::shouldHideLineWidth, null, 324, null
    );

    private static List<ShootableBlaze> trackedBlazes = CollectionsKt.emptyList();
    private static DungeonRoom currentRoom;
    private static RoomTransform roomTransform;
    private static boolean duplicateHealthWarned;
    private static boolean duplicateHealthDetected;
    private static BlazeAutoShooter blazeAutoShooter;
    private static boolean autoPausedByError;

    static {
        autoModeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Auto Mode",
            null,
            new String[]{"Legit", "Silent"},
            BlazeSolverFeature::shouldHideAutoSettings,
            number -> handleAutoModeChanged(KotlinReflectBridge.unboxInt(number)),
            4,
            null
        );
        renderTypeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            1,
            "Render Type",
            null,
            new String[]{"Bounding Box", "Outline", "Glow"},
            BlazeSolverFeature::shouldHideWhenDisabled,
            null,
            36,
            null
        );
    }

    private BlazeSolverFeature() {
    }

    @Override
    public SettingCategory getSettingCategory() {
        return blazeSolverCategory;
    }

    public static List<ShootableBlaze> getItems() {
        return trackedBlazes;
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

    public void onAutoBlazeAborted(String reason) {
        autoPausedByError = true;
        this.stopAutoShooter(true);
        NebulaChatLogger.processTextSecondary("Auto Blaze", reason + ". Toggle Auto Blaze to retry.");
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private int getRenderType() {
        return ((Number) renderTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
    }

    private Color getFirstBlazeColor() {
        return (Color) firstBlazeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private Color getSecondBlazeColor() {
        return (Color) secondBlazeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private Color getThirdBlazeColor() {
        return (Color) thirdBlazeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    private Number getEdgesWidth() {
        return (Number) edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    private Number getOutlineThickness() {
        return (Number) outlineThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    private Number getOutlineInnerThickness() {
        return (Number) outlineInnerThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    private Number getGlowRadius() {
        return (Number) glowRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    private Number getGlowIntensity() {
        return (Number) glowIntensitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    private Number getGlowFalloff() {
        return (Number) glowFalloffSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    private boolean getConnectingLines() {
        return (Boolean) connectingLinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    private Number getLineWidth() {
        return (Number) lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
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

    public static final boolean shouldHideBoxSettings() {
        return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 0;
    }

    public static final boolean shouldHideOutlineSettings() {
        return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
    }

    public static final boolean shouldHideGlowSettings() {
        return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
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
    public final void onPost(PacketProcessEvent.Post event) {
        if (!(event.getPacket() instanceof ClientboundPlayerPositionPacket)) {
            return;
        }
        if (currentRoom == null || this.resolveActiveBlazeRoom() != currentRoom) {
            return;
        }
        DungeonRoomNameUtil nameInfo = currentRoom.getUnknown();
        RoomTransform currentTransform = nameInfo != null ? nameInfo.getRoomTransform() : null;
        if (Objects.equals(currentTransform, roomTransform) && blazeAutoShooter != null) {
            blazeAutoShooter.validateCurrentAim();
        }
    }

    @Subscribe
    public final void onEntityRenderStateEvent(EntityRenderStateEvent event) {
        if (this.getRenderType() == 0 || !(event.getEntity() instanceof Blaze)) {
            return;
        }
        List<ShootableBlaze> topBlazes = this.collectTopVisibleBlazes();
        int rankIndex = -1;
        for (int i = 0; i < topBlazes.size(); i++) {
            if (topBlazes.get(i).getEntity() == event.getEntity()) {
                rankIndex = i;
                break;
            }
        }
        if (rankIndex == -1) {
            return;
        }
        EntityOutlineEffect effect = switch (this.getRenderType()) {
            case 1 -> new EntityOutlineEffect.Stroke(
                this.getOutlineThickness().floatValue(),
                this.getOutlineInnerThickness().floatValue()
            );
            case 2 -> new EntityOutlineEffect.Glow(
                this.getGlowRadius().floatValue(),
                this.getGlowIntensity().floatValue(),
                this.getGlowFalloff().floatValue()
            );
            default -> null;
        };
        if (effect != null) {
            EntityOutlineRenderer.processEntityRenderState(
                event.getRenderState(),
                new EntityOutlineStyle(this.resolveRankColor(rankIndex).getRGB(), effect, this.getThroughWalls())
            );
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start event) {
        DungeonRoom room = this.resolveActiveBlazeRoom();
        if (room == null) {
            this.resetRoomState();
            return;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        RoomTransform transform = nameInfo != null ? nameInfo.getRoomTransform() : null;
        if (currentRoom != room || !Objects.equals(roomTransform, transform)) {
            this.resetRoomState();
            currentRoom = room;
            roomTransform = transform;
        }
        if (!BlazeSolverSupport.areRoomChunksLoaded(room)) {
            trackedBlazes = CollectionsKt.emptyList();
            this.stopAutoShooter(true);
            return;
        }
        trackedBlazes = BlazeSolverSupport.scanRoomBlazes(room);
        duplicateHealthDetected = BlazeSolverSupport.hasDuplicateMaxHealth(trackedBlazes);
        if (!duplicateHealthWarned && duplicateHealthDetected) {
            duplicateHealthWarned = true;
            NebulaChatLogger.processText("Two blazes show the same HP, so the shooting order is unclear. Auto Blaze is paused.");
        }
        if (blazeAutoShooter != null) {
            blazeAutoShooter.clearExpiredTarget();
        }
        if (!this.getAuto() || autoPausedByError || duplicateHealthDetected || trackedBlazes.isEmpty()) {
            this.stopAutoShooter(true);
        }
        if ((MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null)
            && blazeAutoShooter != null) {
            ShortbowEtherwarpSolver.releaseControlsDefault(blazeAutoShooter, false, 1, null);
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
        RoomTransform transform = roomTransform;
        if (room == null || transform == null || !this.canRunAutoBlaze(room, transform)) {
            return;
        }
        if (blazeAutoShooter == null) {
            if (!this.hasAnyVisiblePlatformSpot(room, transform)) {
                return;
            }
            blazeAutoShooter = new BlazeAutoShooter(room, transform);
        }
        blazeAutoShooter.saveOriginalHotbarSlot();
    }

    private boolean canRunAutoBlaze(DungeonRoom room, RoomTransform transform) {
        if (!this.getAuto() || autoPausedByError || duplicateHealthDetected || trackedBlazes.isEmpty()) {
            return false;
        }
        if (this.resolveActiveBlazeRoom() != room) {
            return false;
        }
        DungeonRoomNameUtil nameInfo = room.getUnknown();
        if (!Objects.equals(nameInfo != null ? nameInfo.getRoomTransform() : null, transform)
            || !BlazeSolverSupport.areRoomChunksLoaded(room)) {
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

    private boolean hasAnyVisiblePlatformSpot(DungeonRoom room, RoomTransform transform) {
        Vec3 eyePos = MinecraftAccessor.getPlayer()
            .position()
            .add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), null, 1, null), 0.0);
        for (BlockPos localSpot : BlazeSolverSupport.getPlatformSpots(room)) {
            BlockPos worldSpot = transform.localToWorldPos(localSpot);
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, worldSpot, eyePos, false, 0.0, 0.0F, 28, null) != null) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        List<ShootableBlaze> visibleBlazes = this.collectTopVisibleBlazes();
        if (visibleBlazes.isEmpty()) {
            return;
        }
        boolean depthTest = !this.getThroughWalls();
        List<AABB> boxes = new ArrayList<>(visibleBlazes.size());
        for (ShootableBlaze blaze : visibleBlazes) {
            boxes.add(MobHeadTextureUtil.resolveBoundsForEntity(blaze.getEntity(), event.getTickDelta()));
        }
        if (this.getRenderType() == 0) {
            for (int i = 0; i < boxes.size(); i++) {
                Color color = this.resolveRankColor(i);
                WorldRender3D.INSTANCE.handleRenderDEvent(
                    event,
                    boxes.get(i),
                    ColorUtil.withAlpha(color, color.getAlpha() / 4),
                    color,
                    this.getEdgesWidth().doubleValue(),
                    depthTest,
                    depthTest
                );
            }
        }
        if (this.getConnectingLines()) {
            List<Vec3> centers = new ArrayList<>(boxes.size());
            List<Color> colors = new ArrayList<>(boxes.size());
            for (int i = 0; i < boxes.size(); i++) {
                centers.add(boxes.get(i).getCenter());
                colors.add(this.resolveRankColor(i));
            }
            WorldRender3D.INSTANCE.handleRenderDEventExtra(
                event, centers, colors, this.getLineWidth().doubleValue(), depthTest
            );
        }
    }

    private List<ShootableBlaze> collectTopVisibleBlazes() {
        if (currentRoom == null || this.resolveActiveBlazeRoom() != currentRoom) {
            return CollectionsKt.emptyList();
        }
        List<ShootableBlaze> alive = new ArrayList<>();
        for (ShootableBlaze blaze : trackedBlazes) {
            if (blaze.getEntity().isAlive() && !blaze.getEntity().isRemoved()) {
                alive.add(blaze);
                if (alive.size() == 3) {
                    break;
                }
            }
        }
        return alive;
    }

    private DungeonRoom resolveActiveBlazeRoom() {
        if (!this.getEnabled()
            || !DungeonBossPhaseTracker.INSTANCE.isActive()
            || DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
            || MinecraftAccessor.getLevel() == null
            || MinecraftAccessor.getPlayer() == null) {
            return null;
        }
        if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.HIGHER_BLAZE), true)
            || Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.LOWER_BLAZE), true)) {
            return null;
        }
        DungeonRoom room = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
        if (room == null) {
            return null;
        }
        String roomName = room.getData().getName();
        if (!Objects.equals(roomName, DungeonPuzzleType.HIGHER_BLAZE.getLabel())
            && !Objects.equals(roomName, DungeonPuzzleType.LOWER_BLAZE.getLabel())) {
            return null;
        }
        if (room.getCheckmark() == DungeonRoomCheckmark.GREEN
            || room.getCheckmark() == DungeonRoomCheckmark.CLEARED
            || room.getCheckmark() == DungeonRoomCheckmark.FAILED) {
            return null;
        }
        return room;
    }

    private Color resolveRankColor(int rank) {
        return switch (rank) {
            case 0 -> this.getFirstBlazeColor();
            case 1 -> this.getSecondBlazeColor();
            default -> this.getThirdBlazeColor();
        };
    }

    private void resetRoomState() {
        this.resetAutoShooterAndFlags();
        trackedBlazes = CollectionsKt.emptyList();
        currentRoom = null;
        roomTransform = null;
        duplicateHealthWarned = false;
        duplicateHealthDetected = false;
    }

    private void resetAutoShooterAndFlags() {
        this.stopAutoShooter(true);
        autoPausedByError = false;
    }

    private void stopAutoShooter(boolean restoreSlot) {
        BlazeAutoShooter activeShooter = blazeAutoShooter;
        if (activeShooter != null) {
            blazeAutoShooter = null;
            activeShooter.resetSolver(restoreSlot);
        }
    }
}
