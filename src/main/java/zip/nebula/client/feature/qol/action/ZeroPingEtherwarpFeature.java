package zip.nebula.client.feature.qol.action;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.LinkedList;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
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
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.RestrictedDungeonRooms;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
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

import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ZeroPingEtherwarpFeature implements FeatureBase {

    public static final ZeroPingEtherwarpFeature INSTANCE = new ZeroPingEtherwarpFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory zeroPingEtherwarpCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Zero Ping Etherwarp", null, 2, null);

    public static final LinkedList pendingQueue = new LinkedList();

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Zero Ping Etherwarp", "Takes you to where an etherwarp lands before the server answers it.", null, null, 24, null);

    public static final DropdownSetting modeDelegate;

    public static final SliderSetting timeoutSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1000, "Timeout", "How long to wait for the server to answer an etherwarp before giving up on it.", 250, 3000, 0, DurationUnit.MILLISECONDS, ((kotlin.jvm.functions.Function0) ZeroPingEtherwarpFeature::shouldEtherwarpReady), null, 288, null);

    public static final ToggleSetting showServerPositionSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Server Position", "Draws a box where the server still has you. A failed etherwarp puts you back there.", ((kotlin.jvm.functions.Function0) ZeroPingEtherwarpFeature::shouldEtherwarpReadyAlt), null, 16, null);

    public static final ColorSetting serverPositionColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(255, 170, 0), "Server Position Color", null, ((kotlin.jvm.functions.Function0) ZeroPingEtherwarpFeature::shouldEtherwarpReadySecondary), null, 20, null);

    public static boolean active;

    public static ClickInteractionEvent entry;

    private void updateZeroPing(String str) {
        NebulaChatLogger.logText("Zero Ping Etherwarp", "Not predicted: " + str);
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.getEnabled() && this.getMode() == 1 && this.getShowServerPosition() && ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                Vec3 serverPosition = ServerPositionTracker.INSTANCE.getServerPosition(player2);
                if (!(serverPosition.distanceToSqr(player2.position()) < 0.25)) {
                    Color serverPositionColor = this.getServerPositionColor();
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, player2.getDimensions(player2.getPose()).makeBoundingBox(serverPosition), new Color(serverPositionColor.getRed(), serverPositionColor.getGreen(), serverPositionColor.getBlue(), 50), serverPositionColor, 2.0, false, false, 48, null);
                }
            }
        }
    }

    public static final boolean shouldEtherwarpReady() {
        return !INSTANCE.getEnabled();
    }

    private boolean getShowServerPosition() {
        return (Boolean) showServerPositionSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private int getMode() {
        return ((Number) modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    public final boolean shouldEntry(ClickInteractionEvent clickInteractionEvent) {
        return clickInteractionEvent == entry;
    }

    private Number getTimeout() {
        return (Number) timeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Subscribe
    private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (!startUseItem.isCancelled()) {
            if (this.getEnabled() && !FreeCamFeature.INSTANCE.isENABLED() && !MacroLifecycleManager.INSTANCE.hasState()) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                ItemStack selectedItem = player.getInventory().getSelectedItem();
                if (!selectedItem.isEmpty()) {
                    String str = SkyBlockItemUtils.resolveText(selectedItem);
                    String[] strs = new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" };
                    if (NebulaRuntime.isPayloadAlt(str, strs)) {
                        if (!MovementController.INSTANCE.isMovementLocked()) {
                            if (MinecraftAccessor.getInstance().options.keyShift.isDown()) {
                                this.updateZeroPing("sneak not sent yet");
                            }
                            return;
                        }
                        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
                            this.updateZeroPing("not on SkyBlock");
                            return;
                        }
                        if (startUseItem.getHitResult().getType() == Type.BLOCK) {
                            BlockPos blockPos = ((BlockHitResult) startUseItem.getHitResult()).getBlockPos();
                            BlockState loadedBlockState = WorldUtils.getLoadedBlockState(blockPos);
                            if (loadedBlockState.useItemOn(selectedItem, MinecraftAccessor.getLevel(), player, InteractionHand.MAIN_HAND, (BlockHitResult) startUseItem.getHitResult()).consumesAction() || loadedBlockState.useWithoutItem(MinecraftAccessor.getLevel(), player, (BlockHitResult) startUseItem.getHitResult()).consumesAction()) {
                                return;
                            }
                        }
                        boolean flag = this.getMode() == 1;
                        if (!flag || !player.isPassenger() && !EtherwarpExecutorTask.INSTANCE.isRunning() && !ZeroPingEtherwarpExecutor.INSTANCE.isRunning()) {
                            if (flag && ZeroPingEtherwarpController.INSTANCE.checkTimestamp()) {
                                this.updateZeroPing("a prediction just failed");
                                return;
                            }
                            int idx = flag ? ZeroPingEtherwarpController.INSTANCE.getPendingQueueSecondary() : pendingQueue.size();
                            Integer intVal = SkyBlockItemUtils.applyWithDefaults(selectedItem, false, 1, null);
                            if (intVal == null) {
                                NebulaChatLogger.processTextPrimary("&cFailed to parse mana cost of Etherwarp!");
                                return;
                            }
                            int index = intVal;
                            if (ActionBarStatsParser.INSTANCE.getCountPrimary() < index * (idx + 1)) {
                                this.updateZeroPing(ActionBarStatsParser.INSTANCE.getCountPrimary() + " mana for " + (idx + 1) + " warps of " + index);
                                return;
                            }
                            Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
                            if (etherwarpRange == null) {
                                this.updateZeroPing("no etherwarp range");
                                return;
                            }
                            double value = etherwarpRange;
                            Vec3 vec;
                            if (flag) {
                                vec = player.position();
                            } else {
                                label127: {
                                    Pair pair = (Pair) pendingQueue.peekLast();
                                    if (pair != null) {
                                        vec = (Vec3) pair.getFirst();
                                        if (vec != null) {
                                            break label127;
                                        }
                                    }
                                    vec = player.position();
                                }
                            }
                            Vec3 vec2 = vec;
                            BlockPos etherwarpTargetDefault = RaycastUtil.getEtherwarpTargetDefault(RaycastUtil.INSTANCE, null, value, vec2.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player), 0.0), 0.04F, 1, null);
                            if (etherwarpTargetDefault == null) {
                                this.updateZeroPing("no sure landing in view");
                                return;
                            }
                            BlockPos pos = etherwarpTargetDefault;
                            if (!this.matchesBlockPos(player.blockPosition(), pos)) {
                                this.updateZeroPing("not allowed here");
                                return;
                            }
                            Vec3 vec3 = new Vec3((double) pos.getX() + 0.5, (double) pos.getY() + 1.05, (double) pos.getZ() + 0.5);
                            if (!flag) {
                                pendingQueue.addLast(TuplesKt.to(vec3, System.INSTANCE.now()));
                                return;
                            }
                            startUseItem.cancel();
                            ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).nebulaClient$setRightClickDelay(4);
                            if (ZeroPingEtherwarpController.INSTANCE.isSecondaryEntrySecondary()) {
                                this.updateZeroPing("second click of the tick, dropped");
                                return;
                            }
                            if (ZeroPingEtherwarpController.INSTANCE.getPendingQueueSecondary() >= 5) {
                                this.updateZeroPing("5 warps unanswered, dropped");
                                return;
                            }
                            entry = startUseItem;
                            ZeroPingEtherwarpController.invokeWithDefaults(ZeroPingEtherwarpController.INSTANCE, vec3, new Rotation(player.getYRot(), player.getXRot()), this.getTimeout().longValue(), null, 8, null);
                            return;
                        }
                        return;
                    }
                }
            }
        }
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        pendingQueue.clear();
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        entry = null;
        Instant instant = System.INSTANCE.now();
        long val = DurationKt.toDuration(this.getTimeout().longValue(), DurationUnit.MILLISECONDS);
        final kotlin.jvm.functions.Function1 captured1 = pair -> ZeroPingEtherwarpFeature.canHandleInstant(instant, val, (kotlin.Pair) pair);
        pendingQueue.removeIf(((java.util.function.Predicate) arg -> ZeroPingEtherwarpFeature.canHandleHandler(captured1, arg)));
        if (this.isEtherwarpReady()) {
            active = true;
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
        } else if (active) {
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            active = false;
        }
    }

    private boolean matchesBlockPos(BlockPos pos, BlockPos pos2) {
        if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            return true;
        } else {
            Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            byte sizeDp = 7;
            return !(secondaryUi != null && secondaryUi == sizeDp && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) && (!RestrictedDungeonRooms.INSTANCE.isInRestrictedRoom(pos) && !RestrictedDungeonRooms.INSTANCE.isInRestrictedRoom(pos2));
        }
    }

    @Subscribe
    private void onPre(PacketProcessEvent.Pre pre) {
        if (!pre.isCancelled()) {
            Packet packet = pre.getPacket();
            switch ((Object) (packet)) {
               case ClientboundPlayerPositionPacket _ -> {
      this.onClientboundPlayerPositionPacket((ClientboundPlayerPositionPacket) packet);
               }
               case ClientboundSystemChatPacket _ -> {
      String text = ((ClientboundSystemChatPacket) packet).content().getString();
      if (text.contains("There are blocks in the way!") || text.contains("NOT ENOUGH MANA")) {
                        pendingQueue.clear();
                    }
               }
               case null, default -> {}
            }
        }
    }

    public static final Unit resolvePendingQueue(int idx) {
        pendingQueue.clear();
        return Unit.INSTANCE;
    }

    public static final boolean canHandleInstant(Instant instant, long longVal, Pair pair) {
        return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, (Instant) pair.getSecond()), longVal) > 0;
    }


    public final boolean isEtherwarpReady() {
        return this.getEnabled() && this.getMode() == 0 && !FreeCamFeature.INSTANCE.isENABLED() && !MacroLifecycleManager.INSTANCE.hasState() && !pendingQueue.isEmpty();
    }

    public final Vec3 getPendingQueue() {
        Pair pair = (Pair) pendingQueue.peekLast();
        if (pair != null) {
            Vec3 first = (Vec3) pair.getFirst();
            if (first != null) {
                return first.add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
            }
        }
        return null;
    }




    public final Vec3 getPendingQueueSecondary() {
        Vec3 vec;
        if (this.getEnabled() && this.getMode() == 0) {
            Pair pair = (Pair) pendingQueue.peekLast();
            vec = pair != null ? (Vec3) pair.getFirst() : null;
        } else {
            vec = null;
        }
        return vec;
    }

    private void onClientboundPlayerPositionPacket(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket) {
        Vec3 vec = null;
        if (this.getEnabled() && !pendingQueue.isEmpty()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                Vec3 vec2 = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(player2), clientboundPlayerPositionPacket.change(), clientboundPlayerPositionPacket.relatives()).position();
                Vec3 vec3 = null;
                while (true) {
                    label33: {
                        Pair pair = (Pair) pendingQueue.pollFirst();
                        if (pair != null) {
                            Vec3 first = (Vec3) pair.getFirst();
                            if (first != null) {
                                Vec3 vec4 = first;
                                vec3 = vec4;
                                vec = vec4;
                                break label33;
                            }
                        }
                        vec = null;
                    }
                    if (vec == null) {
                        NebulaChatLogger.processTextPrimary("Etherwarp prediction failed");
                        pendingQueue.clear();
                        return;
                    }
                    if (vec3.distanceTo(vec2) <= 1.0E-4) {
                        return;
                    }
                    NebulaChatLogger.logText("Expected " + vec3 + ", got " + vec2);
                }
            }
        }
    }

    public static final boolean canHandleHandler(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean shouldEtherwarpReadySecondary() {
        return !INSTANCE.getEnabled() || INSTANCE.getMode() != 1 || !INSTANCE.getShowServerPosition();
    }


    public static final boolean shouldEtherwarpReadyAlt() {
        return !INSTANCE.getEnabled() || INSTANCE.getMode() != 1;
    }

    private Color getServerPositionColor() {
        return (Color) serverPositionColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return zeroPingEtherwarpCategory;
    }











    public final Vec3 getPosition() {
        Vec3 vec;
        if (this.getEnabled() && !FreeCamFeature.INSTANCE.isENABLED() && !MacroLifecycleManager.INSTANCE.hasState()) {
            if (this.getMode() == 1) {
                vec = ZeroPingEtherwarpController.INSTANCE.getPendingQueue();
            } else {
                Pair pair = (Pair) pendingQueue.peekLast();
                vec = pair != null ? (Vec3) pair.getFirst() : null;
            }
        } else {
            vec = null;
        }
        return vec;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "mode", "getMode()I", 0), new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "timeout", "getTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "showServerPosition", "getShowServerPosition()Z", 0), new PropertyReference1Impl(ZeroPingEtherwarpFeature.class, "serverPositionColor", "getServerPositionColor()Ljava/awt/Color;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        String[] strs = new String[] { "Camera", "Move Player" };
        modeDelegate = INSTANCE.selectorSetting(0, "Mode", "Camera only moves your view and blocks movement until the server answers, which is 100% safe. Move Player puts you on the landing right away and lets you keep moving and clicking. Less legit.", strs, ((kotlin.jvm.functions.Function0) ZeroPingEtherwarpFeature::shouldEtherwarpReadyFallback), ((kotlin.jvm.functions.Function1) number -> ZeroPingEtherwarpFeature.resolvePendingQueue(((java.lang.Number) number).intValue())));
    }

    public static final boolean shouldEtherwarpReadyFallback() {
        return !INSTANCE.getEnabled();
    }

}
