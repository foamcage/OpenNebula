package zip.nebula.client.feature.qol.action;

import java.awt.Color;
import java.util.LinkedList;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.RestrictedDungeonRooms;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.ServerPositionTracker;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class ZeroPingEtherwarpFeature implements FeatureBase {
    private static final String[] ETHERWARP_ITEM_IDS = new String[] {"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
    private static final int MODE_CAMERA = 0;
    private static final int MODE_MOVE_PLAYER = 1;
    private static final int MAX_UNANSWERED_WARPS = 5;
    private static final int RIGHT_CLICK_DELAY_TICKS = 4;
    private static final int M7_RESTRICTED_FLOOR = 7;
    private static final int SERVER_MARKER_FILL_ALPHA = 50;
    private static final double MIN_SERVER_MARKER_DIST_SQR = 0.25;
    private static final double SERVER_MARKER_LINE_WIDTH = 2.0;
    private static final double ETHERWARP_LANDING_Y_OFFSET = 1.05;
    private static final double PREDICTION_MATCH_EPSILON = 1.0E-4;
    private static final float ETHERWARP_RAY_MARGIN = 0.04F;

    public static final ZeroPingEtherwarpFeature INSTANCE = new ZeroPingEtherwarpFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "timeout", "getTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "showServerPosition", "getShowServerPosition()Z", 0),
        new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "serverPositionColor", "getServerPositionColor()Ljava/awt/Color;", 0)
    };

    public static final SettingCategory zeroPingEtherwarpCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        QolModule.INSTANCE.getConfigManager(),
        "Zero Ping Etherwarp",
        null,
        2,
        null
    );

    public static final LinkedList<Pair<Vec3, Instant>> pendingQueue = new LinkedList<>();

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Zero Ping Etherwarp",
        "Takes you to where an etherwarp lands before the server answers it.",
        null,
        null,
        24,
        null
    );

    public static final DropdownSetting modeDelegate;

    public static final SliderSetting timeoutSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        1000,
        "Timeout",
        "How long to wait for the server to answer an etherwarp before giving up on it.",
        250,
        3000,
        0,
        DurationUnit.MILLISECONDS,
        (Function0) ZeroPingEtherwarpFeature::shouldEtherwarpReady,
        null,
        288,
        null
    );

    public static final ToggleSetting showServerPositionSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Server Position",
        "Draws a box where the server still has you. A failed etherwarp puts you back there.",
        (Function0) ZeroPingEtherwarpFeature::shouldEtherwarpReadyAlt,
        null,
        16,
        null
    );

    public static final ColorSetting serverPositionColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE,
        new Color(255, 170, 0),
        "Server Position Color",
        null,
        (Function0) ZeroPingEtherwarpFeature::shouldEtherwarpReadySecondary,
        null,
        20,
        null
    );

    public static boolean active;
    public static ClickInteractionEvent entry;

    static {
        String[] modes = new String[] {"Camera", "Move Player"};
        modeDelegate = INSTANCE.selectorSetting(
            MODE_CAMERA,
            "Mode",
            "Camera only moves your view and blocks movement until the server answers, which is 100% safe. Move Player puts you on the landing right away and lets you keep moving and clicking. Less legit.",
            modes,
            ZeroPingEtherwarpFeature::shouldEtherwarpReadyFallback,
            number -> ZeroPingEtherwarpFeature.resolvePendingQueue(KotlinReflectBridge.unboxInt(number))
        );
    }

    private void logSkippedPrediction(String reason) {
        NebulaChatLogger.logText("Zero Ping Etherwarp", "Not predicted: " + reason);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!this.getEnabled()
            || this.getMode() != MODE_MOVE_PLAYER
            || !this.getShowServerPosition()
            || !ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Vec3 serverPosition = ServerPositionTracker.INSTANCE.getServerPosition(player);
        if (serverPosition.distanceToSqr(player.position()) < MIN_SERVER_MARKER_DIST_SQR) {
            return;
        }
        Color outlineColor = this.getServerPositionColor();
        Color fillColor = new Color(
            outlineColor.getRed(),
            outlineColor.getGreen(),
            outlineColor.getBlue(),
            SERVER_MARKER_FILL_ALPHA
        );
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            player.getDimensions(player.getPose()).makeBoundingBox(serverPosition),
            fillColor,
            outlineColor,
            SERVER_MARKER_LINE_WIDTH,
            false,
            false,
            48,
            null
        );
    }

    @Subscribe
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (startUseItem.isCancelled()
            || !this.getEnabled()
            || FreeCamFeature.INSTANCE.isENABLED()
            || MacroLifecycleManager.INSTANCE.hasState()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack selectedItem = player.getInventory().getSelectedItem();
        if (selectedItem.isEmpty()) {
            return;
        }
        String skyblockId = SkyBlockItemUtils.resolveText(selectedItem);
        if (!NebulaRuntime.isPayloadAlt(skyblockId, ETHERWARP_ITEM_IDS)) {
            return;
        }
        if (!this.validateEtherwarpPreconditions(startUseItem, player, selectedItem)) {
            return;
        }
        boolean movePlayerMode = this.getMode() == MODE_MOVE_PLAYER;
        if (movePlayerMode && !this.canPredictMovePlayer(player)) {
            return;
        }

        Vec3 landingPos = this.computeEtherwarpLanding(player, selectedItem, movePlayerMode);
        if (landingPos == null) {
            return;
        }
        if (!movePlayerMode) {
            pendingQueue.addLast(TuplesKt.to(landingPos, System.INSTANCE.now()));
            return;
        }
        this.dispatchMovePlayerPrediction(startUseItem, player, landingPos);
    }

    private boolean validateEtherwarpPreconditions(
        ClickInteractionEvent.StartUseItem startUseItem,
        LocalPlayer player,
        ItemStack selectedItem
    ) {
        if (!MovementController.INSTANCE.isMovementLocked()) {
            if (MinecraftAccessor.getInstance().options.keyShift.isDown()) {
                this.logSkippedPrediction("sneak not sent yet");
            }
            return false;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            this.logSkippedPrediction("not on SkyBlock");
            return false;
        }
        return !this.isInteractableBlockHit(startUseItem, player, selectedItem);
    }

    private boolean isInteractableBlockHit(
        ClickInteractionEvent.StartUseItem startUseItem,
        LocalPlayer player,
        ItemStack selectedItem
    ) {
        if (startUseItem.getHitResult().getType() != Type.BLOCK) {
            return false;
        }
        BlockHitResult blockHit = (BlockHitResult) startUseItem.getHitResult();
        BlockState blockState = WorldUtils.getLoadedBlockState(blockHit.getBlockPos());
        return blockState.useItemOn(selectedItem, MinecraftAccessor.getLevel(), player, InteractionHand.MAIN_HAND, blockHit).consumesAction()
            || blockState.useWithoutItem(MinecraftAccessor.getLevel(), player, blockHit).consumesAction();
    }

    private boolean canPredictMovePlayer(LocalPlayer player) {
        if (player.isPassenger()
            || EtherwarpExecutorTask.INSTANCE.isRunning()
            || ZeroPingEtherwarpExecutor.INSTANCE.isRunning()) {
            return false;
        }
        if (ZeroPingEtherwarpController.INSTANCE.checkTimestamp()) {
            this.logSkippedPrediction("a prediction just failed");
            return false;
        }
        return true;
    }

    private Vec3 computeEtherwarpLanding(LocalPlayer player, ItemStack selectedItem, boolean movePlayerMode) {
        int queuedWarps = movePlayerMode
            ? ZeroPingEtherwarpController.INSTANCE.getPendingQueueSecondary()
            : pendingQueue.size();
        Integer manaCost = SkyBlockItemUtils.applyWithDefaults(selectedItem, false, 1, null);
        if (manaCost == null) {
            NebulaChatLogger.processTextPrimary("&cFailed to parse mana cost of Etherwarp!");
            return null;
        }
        int currentMana = ActionBarStatsParser.INSTANCE.getCountPrimary();
        if (currentMana < manaCost * (queuedWarps + 1)) {
            this.logSkippedPrediction(currentMana + " mana for " + (queuedWarps + 1) + " warps of " + manaCost);
            return null;
        }
        Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
        if (etherwarpRange == null) {
            this.logSkippedPrediction("no etherwarp range");
            return null;
        }
        Vec3 rayOrigin = this.resolveRayOrigin(player, movePlayerMode)
            .add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player), 0.0);
        BlockPos landingBlock = RaycastUtil.getEtherwarpTargetDefault(
            RaycastUtil.INSTANCE,
            null,
            etherwarpRange,
            rayOrigin,
            ETHERWARP_RAY_MARGIN,
            1,
            null
        );
        if (landingBlock == null) {
            this.logSkippedPrediction("no sure landing in view");
            return null;
        }
        if (!this.isRoomAllowedForEtherwarp(player.blockPosition(), landingBlock)) {
            this.logSkippedPrediction("not allowed here");
            return null;
        }
        return new Vec3(
            landingBlock.getX() + 0.5,
            landingBlock.getY() + ETHERWARP_LANDING_Y_OFFSET,
            landingBlock.getZ() + 0.5
        );
    }

    private Vec3 resolveRayOrigin(LocalPlayer player, boolean movePlayerMode) {
        if (movePlayerMode) {
            return player.position();
        }
        Pair<Vec3, Instant> lastQueued = pendingQueue.peekLast();
        if (lastQueued != null && lastQueued.getFirst() != null) {
            return lastQueued.getFirst();
        }
        return player.position();
    }

    private void dispatchMovePlayerPrediction(
        ClickInteractionEvent.StartUseItem startUseItem,
        LocalPlayer player,
        Vec3 landingPos
    ) {
        startUseItem.cancel();
        ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance())
            .nebulaClient$setRightClickDelay(RIGHT_CLICK_DELAY_TICKS);
        if (ZeroPingEtherwarpController.INSTANCE.isSecondaryEntrySecondary()) {
            this.logSkippedPrediction("second click of the tick, dropped");
            return;
        }
        if (ZeroPingEtherwarpController.INSTANCE.getPendingQueueSecondary() >= MAX_UNANSWERED_WARPS) {
            this.logSkippedPrediction("5 warps unanswered, dropped");
            return;
        }
        entry = startUseItem;
        ZeroPingEtherwarpController.invokeWithDefaults(
            ZeroPingEtherwarpController.INSTANCE,
            landingPos,
            new Rotation(player.getYRot(), player.getXRot()),
            this.getTimeout().longValue(),
            null,
            8,
            null
        );
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        pendingQueue.clear();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        entry = null;
        Instant now = System.INSTANCE.now();
        long timeoutDuration = DurationKt.toDuration(this.getTimeout().longValue(), DurationUnit.MILLISECONDS);
        Function1 expiredFilter = pair -> ZeroPingEtherwarpFeature.canHandleInstant(now, timeoutDuration, (Pair) pair);
        pendingQueue.removeIf(arg -> ZeroPingEtherwarpFeature.canHandleHandler(expiredFilter, arg));

        if (this.isEtherwarpReady()) {
            active = true;
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            return;
        }
        if (active) {
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            active = false;
        }
    }

    private boolean isRoomAllowedForEtherwarp(BlockPos fromPos, BlockPos toPos) {
        if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            return true;
        }
        Integer floorNumber = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
        if (floorNumber != null && floorNumber == M7_RESTRICTED_FLOOR && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
            return false;
        }
        return !RestrictedDungeonRooms.INSTANCE.isInRestrictedRoom(fromPos)
            && !RestrictedDungeonRooms.INSTANCE.isInRestrictedRoom(toPos);
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (pre.isCancelled()) {
            return;
        }
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundPlayerPositionPacket positionPacket) {
            this.onClientboundPlayerPositionPacket(positionPacket);
        } else if (packet instanceof ClientboundSystemChatPacket chatPacket) {
            String text = chatPacket.content().getString();
            if (text.contains("There are blocks in the way!") || text.contains("NOT ENOUGH MANA")) {
                pendingQueue.clear();
            }
        }
    }

    private void onClientboundPlayerPositionPacket(ClientboundPlayerPositionPacket positionPacket) {
        if (!this.getEnabled() || pendingQueue.isEmpty()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Vec3 serverLanding = PositionMoveRotation.calculateAbsolute(
            PositionMoveRotation.of(player),
            positionPacket.change(),
            positionPacket.relatives()
        ).position();

        while (true) {
            Pair<Vec3, Instant> polled = pendingQueue.pollFirst();
            Vec3 expectedLanding = polled != null ? polled.getFirst() : null;
            if (expectedLanding == null) {
                NebulaChatLogger.processTextPrimary("Etherwarp prediction failed");
                pendingQueue.clear();
                return;
            }
            if (expectedLanding.distanceTo(serverLanding) <= PREDICTION_MATCH_EPSILON) {
                return;
            }
            NebulaChatLogger.logText("Expected " + expectedLanding + ", got " + serverLanding);
        }
    }

    public static final Unit resolvePendingQueue(int modeIndex) {
        pendingQueue.clear();
        return Unit.INSTANCE;
    }

    public static final boolean canHandleInstant(Instant now, long maxAgeDuration, Pair pair) {
        return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(now, (Instant) pair.getSecond()), maxAgeDuration) > 0;
    }

    public static final boolean canHandleHandler(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final boolean shouldEntry(ClickInteractionEvent clickInteractionEvent) {
        return clickInteractionEvent == entry;
    }

    public final boolean isEtherwarpReady() {
        return this.getEnabled()
            && this.getMode() == MODE_CAMERA
            && !FreeCamFeature.INSTANCE.isENABLED()
            && !MacroLifecycleManager.INSTANCE.hasState()
            && !pendingQueue.isEmpty();
    }

    public final Vec3 getPendingQueue() {
        Pair<Vec3, Instant> lastQueued = pendingQueue.peekLast();
        if (lastQueued == null || lastQueued.getFirst() == null) {
            return null;
        }
        return lastQueued.getFirst().add(0.0, MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
    }

    public final Vec3 getPendingQueueSecondary() {
        if (!this.getEnabled() || this.getMode() != MODE_CAMERA) {
            return null;
        }
        Pair<Vec3, Instant> lastQueued = pendingQueue.peekLast();
        return lastQueued != null ? lastQueued.getFirst() : null;
    }

    public final Vec3 getPosition() {
        if (!this.getEnabled() || FreeCamFeature.INSTANCE.isENABLED() || MacroLifecycleManager.INSTANCE.hasState()) {
            return null;
        }
        if (this.getMode() == MODE_MOVE_PLAYER) {
            return ZeroPingEtherwarpController.INSTANCE.getPendingQueue();
        }
        Pair<Vec3, Instant> lastQueued = pendingQueue.peekLast();
        return lastQueued != null ? lastQueued.getFirst() : null;
    }

    public static final boolean shouldEtherwarpReady() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldEtherwarpReadyFallback() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldEtherwarpReadyAlt() {
        return !INSTANCE.getEnabled() || INSTANCE.getMode() != MODE_MOVE_PLAYER;
    }

    public static final boolean shouldEtherwarpReadySecondary() {
        return !INSTANCE.getEnabled() || INSTANCE.getMode() != MODE_MOVE_PLAYER || !INSTANCE.getShowServerPosition();
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private int getMode() {
        return ((Number) modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    private Number getTimeout() {
        return (Number) timeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getShowServerPosition() {
        return (Boolean) showServerPositionSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Color getServerPositionColor() {
        return (Color) serverPositionColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return zeroPingEtherwarpCategory;
    }
}
