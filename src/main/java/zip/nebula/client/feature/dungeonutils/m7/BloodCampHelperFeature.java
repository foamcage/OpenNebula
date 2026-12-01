package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.RenderEvents.BossBarRenderEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCategory;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
public final class BloodCampHelperFeature implements FeatureBase {

    public static final BloodCampHelperFeature INSTANCE = new BloodCampHelperFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory bloodCampHelperCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Blood Camp Helper", null, 2, null);

    public static final ToggleSetting assistSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Blood Camp Assist", "Draws where blood mobs will spawn. Mobs spawn randomly after 37 to 41 ticks, so it isn't accurate, adjust the offset to tune it.", null, null, 24, null);

    public static final ColorSetting spawnColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(255, 85, 85), "Spawn Color", "Predicted spawn position. Set alpha to 0 to disable.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyOuter), null, 16, null);

    public static final ColorSetting finalColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(0, 170, 170), "Final Color", "Replaces both boxes once the mob will spawn within your ping. Set alpha to 0 to disable.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyNext), null, 16, null);

    public static final ColorSetting positionColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(85, 255, 85), "Position Color", "Mob position offset by your ping. Set alpha to 0 to disable.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyExtra), null, 16, null);

    public static final SliderSetting boxSizeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Box Size", "Lower values may seem less accurate.", 0.1, 1.0, 1, null, ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyPrimary), null, 320, null);

    public static final ToggleSetting drawLineSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Line", "Draws a line from the mob to its spawn position.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReady), null, 16, null);

    public static final ToggleSetting drawTimeSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Time Left", "Shows the time before the mob spawns. May be up to ~100ms off.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyPending), null, 16, null);

    public static final ToggleSetting advancedSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Advanced Settings", null, ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyPrevious), null, 20, null);

    public static final SliderSetting offsetSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 40, "Offset", "Offset in milliseconds to adjust between ticks.", -100, 100, 0, null, ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyDetailed), null, 352, null);

    public static final SliderSetting spawnTickSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 38, "Spawn Tick", "Tick the mob is assumed to spawn on.", 35, 41, 0, null, ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyCustom), null, 352, null);

    public static final ToggleSetting interpolationSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Interpolation", "Smooths box movement between ticks at the expense of some accuracy.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyRemote), null, 16, null);

    public static final ToggleSetting pingOffsetSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Ping Offset", "Offsets the position box by your ping.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyExtended), null, 16, null);

    public static final SliderSetting manualOffsetSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0, "Position Box Offset", "Offsets the position box by this many milliseconds.", 0, 300, 0, null, ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyLocal), null, 352, null);

    public static final ToggleSetting movePredictionSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Move Prediction", "Predicts when the Watcher will move after its initial spawns.", null, null, 24, null);

    public static final ToggleSetting moveMessageSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Move Message", "Sends a chat message with the predicted move time.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyCached), null, 16, null);

    public static final ToggleSetting partyMoveMessageSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Party Move Message", "Sends the predicted move time in party chat.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyBackup), null, 16, null);

    public static final ToggleSetting moveTimerSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Move Timer", "Shows a countdown until the Watcher moves while you are within two rooms of blood.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyDeferred), null, 16, null);

    public static final ToggleSetting killTitleSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Kill Title", "Shows a title when the initial spawns should be killed while you are within two rooms of blood.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyFallback), null, 16, null);

    public static final ToggleSetting watcherBarSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Watcher Bar", "Shows how many blood mobs are left on the Watcher boss bar.", null, null, 24, null);

    public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyLatest), null, 324, null);

    public static final Object syncLock = new Object();

    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Blood Camp", "Kills blood mobs while you're in the blood room. Clicks with your held item, so use a Terminator or play left click mage.", null, ((kotlin.jvm.functions.Function1) boolVal -> BloodCampHelperFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), 8, null);

    public static final ToggleSetting oneTapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "One Tap", "Clicks each spawned mob once and only retries if it's still alive.", ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyInner), null, 16, null);

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, ((kotlin.jvm.functions.Function0) BloodCampHelperFeature::shouldCampReadyAuxiliary), null, 324, null);

    public static final int[] stateIndices;

    public static final List items;

    public static final HashMap entriesMap = new HashMap();

    public static Zombie zombie;

    public static boolean enabled = true;

    public static boolean active;

    public static Long timestamp;

    public static boolean secondaryActive;

    public static final InputController.CpsClicker entry = new InputController.CpsClicker(10, 15);

    public static LivingEntity livingEntity;

    public static final HashMap secondaryEntriesMap = new HashMap();

    public static RotationHandle secondaryEntry;

    public static BloodCampHelperFeature.PositionState altEntry;

    public static final Set entries;

    public static final Set secondaryEntries;

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        if ((this.getAssist() || this.getAuto()) && this.shouldCampReadyAlt()) {
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
                ClientLevel level2 = level;
                Packet packet = post.getPacket();
                switch ((Object) (packet)) {
                   case ClientboundSetEquipmentPacket _ -> {
      if (zombie == null) {
                            Entity entity = level2.getEntity(((ClientboundSetEquipmentPacket) packet).getEntity());
                            Zombie zombie2 = entity instanceof Zombie ? (Zombie) entity : null;
                            if (!(entity instanceof Zombie)) {
                                return;
                            }
                            Zombie zombie3 = zombie2;
                            if (CollectionsKt.contains(entries, MobHeadTextureUtil.resolveLabelForEntity(zombie3, null, 1, null))) {
                                zombie = zombie3;
                            }
                        }
                   }
                   case ClientboundMoveEntityPacket _ -> {
      if (((ClientboundMoveEntityPacket) packet).hasPosition()) {
                            Entity entity2 = ((ClientboundMoveEntityPacket) packet).getEntity(level2);
                            if (entity2 != null) {
                                Entity entity3 = entity2;
                                this.updateEntity(entity3);
                            }
                        }
                   }
                   case ClientboundTeleportEntityPacket _ -> {
      Entity entity4 = level2.getEntity(((ClientboundTeleportEntityPacket) packet).id());
      if (entity4 != null) {
                            Entity entity5 = entity4;
                            this.updateEntity(entity5);
                        }
                   }
                   case ClientboundEntityPositionSyncPacket _ -> {
      Entity entity6 = level2.getEntity(((ClientboundEntityPositionSyncPacket) packet).id());
      if (entity6 != null) {
                            Entity entity7 = entity6;
                            this.updateEntity(entity7);
                        }
                   }
                   case null, default -> {}
                }
            }
        }
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
    }

    private double resolveAmount() {
        return this.getPingOffset() ? ServerPingTracker.INSTANCE.getDistancePrimary() : this.getManualOffset().doubleValue();
    }

    public static final boolean shouldCampReady() {
        return !INSTANCE.getAssist();
    }

    private void updateSecondaryEntry() {
        if (secondaryEntry != null) {
            secondaryEntry.processTarget();
        }
        secondaryEntry = null;
        altEntry = null;
    }

    private Number getBoxSize() {
        return (Number) boxSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean shouldCampReadySecondary() {
        Object obj = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            BlockPos pos = player.blockPosition();
            if (pos != null) {
                BlockPos pos2 = pos;
                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos2);
                if (dungeonRoom != null) {
                    DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                    if (unknown != null) {
                        DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
                        Iterable printDungeon = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon();
                        Iterator it = printDungeon.iterator();
                        obj = null;
                        while (it.hasNext()) {
                                Object item3 = it.next();
                                DungeonRoomNameUtil dungeonRoomNameUtil2 = (DungeonRoomNameUtil) item3;
                                if (dungeonRoomNameUtil2.getRoom().getData().getType() != DungeonRoomCategory.BLOOD) {
                                    continue;
                                }
                                obj = item3;
                                break;
                            }
                        DungeonRoomNameUtil dungeonRoomNameUtil3 = (DungeonRoomNameUtil) obj;
                        if ((DungeonRoomNameUtil) obj == null) {
                            return false;
                        }
                        DungeonRoomNameUtil dungeonRoomNameUtil4 = dungeonRoomNameUtil3;
                        DungeonRoomNameUtil[] dungeonRoomNameUtils = new DungeonRoomNameUtil[] { dungeonRoomNameUtil4 };
                        Set set = SetsKt.mutableSetOf(dungeonRoomNameUtils);
                        ObjectRef objectRef = new ObjectRef();
                        objectRef.element = CollectionsKt.listOf(dungeonRoomNameUtil4);
                        byte sizeDp = 2;
                        for (int i = 0; i < sizeDp; i++) {
                            Iterable element = (Iterable) objectRef.element;
                            Collection list = new ArrayList();
                            for (Object item : element) {
                                DungeonRoomNameUtil dungeonRoomNameUtil5 = (DungeonRoomNameUtil) item;
                                Iterable iterable = INSTANCE.resolveItems(dungeonRoomNameUtil5);
                                CollectionsKt.addAll(list, iterable);
                            }
                            element = (List) list;
                            Collection list2 = new ArrayList();
                            for (Object item2 : element) {
                                DungeonRoomNameUtil dungeonRoomNameUtil6 = (DungeonRoomNameUtil) item2;
                                if (set.add(dungeonRoomNameUtil6)) {
                                    list2.add(item2);
                                }
                            }
                            objectRef.element = (List) list2;
                        }
                        return set.contains(dungeonRoomNameUtil);
                    }
                }
            }
        }
        return false;
    }

    private boolean shouldCampReadyAlt() {
        return DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive();
    }

    public static final boolean shouldCampReadyFallback() {
        return !INSTANCE.getMovePrediction();
    }

    @Subscribe
    private void onBossBarRenderEvent(BossBarRenderEvent bossBarRenderEvent) {
        if (this.getWatcherBar() && this.shouldCampReadyAlt() && Objects.equals(NebulaRuntime.parseTextSecondary(bossBarRenderEvent.getComponent().getString()), "The Watcher")) {
            float progress = bossBarRenderEvent.getBossEvent().getProgress();
            if (!(progress < 0.05F)) {
                Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
                int idx = 8 + (secondaryUi != null ? secondaryUi : 0);
                MutableComponent mutableComponent = bossBarRenderEvent.getComponent().copy();
                MutableComponent mutableComponent2 = Component.literal(" " + MathKt.roundToInt((float) idx * progress) + "/" + idx);
                ChatFormatting[] chatFormattings = new ChatFormatting[] { ChatFormatting.RED, ChatFormatting.BOLD };
                bossBarRenderEvent.setComponent(mutableComponent.append(mutableComponent2.withStyle(chatFormattings)));
            }
        }
    }

    public static final boolean shouldCampReadyExtra() {
        return !INSTANCE.getAssist();
    }

    private Vec3 registerPosition(BloodCampHelperFeature.PositionState positionState) {
        return positionState.getFallbackPosition().add(0.0, 1.5, 0.0);
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateLivingEntity();
        secondaryEntriesMap.clear();
        entriesMap.clear();
        zombie = null;
        enabled = true;
        active = false;
        timestamp = null;
        secondaryActive = false;
        ScreenTitleManager.INSTANCE.removeTitle(this);
        ScreenTitleManager.INSTANCE.removeTitle(syncLock);
    }

    private Number getManualOffset() {
        return (Number) manualOffsetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public static final boolean shouldCampReadyAuxiliary() {
        return !INSTANCE.getAuto();
    }


    private boolean shouldSecondaryEntry(RotationTarget rotationTarget, boolean flag) {
        if (RotationController.INSTANCE.isRunning() && (!(secondaryEntry != null) || (!secondaryEntry.isStateSecondary()))) {
            return false;
        } else {
            secondaryEntry = RotationController.INSTANCE.computeRotationHandle(rotationTarget, new AimSettings(this.getRotationDurationMultiplier().doubleValue() * 0.3), flag);
            return true;
        }
    }

    private boolean getAssist() {
        return (Boolean) assistSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (!flag) {
            INSTANCE.updateLivingEntity();
        }
        return Unit.INSTANCE;
    }


    public static final boolean shouldCampReadyExtended() {
        return !INSTANCE.getAssist() || !INSTANCE.getAdvanced();
    }



    public static final boolean shouldCampReadyDeferred() {
        return !INSTANCE.getMovePrediction();
    }

    private Number getSpawnTick() {
        return (Number) spawnTickSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private boolean getDrawTime() {
        return (Boolean) drawTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final boolean shouldCampReadyPending() {
        return !INSTANCE.getAssist();
    }

    private boolean getMoveTimer() {
        return (Boolean) moveTimerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.getAssist() && this.shouldCampReadyAlt() && !entriesMap.isEmpty()) {
            long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
            double value2 = this.getBoxSize().doubleValue();
            double value3 = this.resolveAmount();
            Map map = entriesMap;
            for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                ArmorStand key = (ArmorStand) entry2.getKey();
                BloodCampHelperFeature.PositionState value = (BloodCampHelperFeature.PositionState) entry2.getValue();
                Vec3 extraPosition = value.getExtraPosition();
                if (extraPosition != null) {
                    Vec3 vec = extraPosition;
                    if (key.isAlive()) {
                        Vec3 vec2 = !INSTANCE.getInterpolation() ? value.getFallbackPosition() : vec.lerp(value.getFallbackPosition(), RangesKt.coerceIn((double) (System.nanoTime() - value.getAltTimestamp()) / 1.0E8, 0.0, 1.0));
                        Vec3 vec3 = INSTANCE.getInterpolation() ? key.getPosition(render3DEvent.getTickDelta()) : key.position();
                        long val = INSTANCE.resolveTimestamp(value, totalServerTicks);
                        if (value3 < (double) val) {
                            WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, INSTANCE.resolveBounds(vec3.add(value.getAltPosition().scale(value3)), value2), INSTANCE.getPositionColor(), 2.0, false, 8, null);
                            WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, INSTANCE.resolveBounds(vec2, value2), INSTANCE.getSpawnColor(), 2.0, false, 8, null);
                        } else {
                            WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, INSTANCE.resolveBounds(vec2, value2), INSTANCE.getFinalColor(), 2.0, false, 8, null);
                        }
                        if (INSTANCE.getDrawLine()) {
                            WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, vec3.add(0.0, 2.0, 0.0), vec2.add(0.0, 2.0, 0.0), new Color(255, 85, 85), 2.0, false, 16, null);
                        }
                        if (INSTANCE.getDrawTime()) {
                            double value4 = (double) (val - (long) INSTANCE.getOffset().intValue()) / 1000.0;
                            String str = value4 > 1.5 ? "\u00a7a" : (value4 >= 0.5 ? "\u00a76" : (value4 >= 0.0 ? "\u00a7c" : "\u00a7b"));
                            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec2.add(0.0, 2.0, 0.0), NebulaChatLogger.resolveLabelComponent(str + NebulaRuntime.formatText(value4) + "s"), null, false, 1.0, false, 0.0F, null, 236, null);
                        }
                    }
                }
            }
        }
    }

    private boolean getAdvanced() {
        return (Boolean) advancedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public static final boolean shouldCampReadyCached() {
        return !INSTANCE.getMovePrediction();
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (this.shouldCampReadyAlt()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (!active && str.startsWith("[BOSS] The Watcher: ")) {
                this.updateActive();
            }
            if (Objects.equals(str, "[BOSS] The Watcher: Let's see how you can handle this.")) {
                enabled = false;
            }
        }
    }

    private boolean getMovePrediction() {
        return (Boolean) movePredictionSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    private boolean getOneTap() {
        return (Boolean) oneTapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
    }

    private Number getOffset() {
        return (Number) offsetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private Vec3 registerPositionAlt(LivingEntity livingEntity2) {
        return livingEntity2 instanceof Giant ? livingEntity2.position().add(0.0, 1.62, 0.0) : livingEntity2.getEyePosition();
    }

    private void updateLivingEntity(LivingEntity livingEntity2, Vec3 vec, long longVal) {
        invokeWithDefaults(this, new EntityAim(livingEntity2, (this.registerPositionAlt(livingEntity2).y - livingEntity2.getY()) / (double) livingEntity2.getBbHeight(), 48.0), false, 2, null);
        if (!this.canHandleLivingEntityAlt(livingEntity2, vec, Rotation.COMPANION.getRotationSecondary())) {
            entry.reset();
        } else if (!this.getOneTap()) {
            entry.tickLeftClick();
        } else {
            InputController.INSTANCE.leftClick();
            secondaryEntriesMap.put(livingEntity2, longVal);
            livingEntity = null;
        }
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
    }

    public static final boolean shouldCampReadyLatest() {
        return !INSTANCE.getMovePrediction() || !INSTANCE.getMoveTimer() && !INSTANCE.getKillTitle();
    }


    private boolean getMoveMessage() {
        return (Boolean) moveMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public static final boolean shouldCampReadyPrevious() {
        return !INSTANCE.getAssist();
    }

    private AABB resolveBounds(Vec3 vec, double doubleVal) {
        return new AABB(vec.x - doubleVal / (double) 2, vec.y + 1.5, vec.z - doubleVal / (double) 2, vec.x + doubleVal / (double) 2, vec.y + 1.5 + doubleVal, vec.z + doubleVal / (double) 2);
    }

    public static final boolean canHandleArmorStand(ArmorStand armorStand) {
        return armorStand.isRemoved();
    }

    private boolean getPingOffset() {
        return (Boolean) pingOffsetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return bloodCampHelperCategory;
    }


    private void updateEntity(Entity entity) {
        Vec3 vec = null;
        if (entity instanceof ArmorStand) {
            ArmorStand armorStand = (entity instanceof ArmorStand ? (ArmorStand) entity : null);
            boolean flag;
            if (zombie != null) {
                Zombie zombie2 = zombie;
                flag = zombie2.distanceTo(armorStand) <= 20.0F;
            } else {
                flag = false;
            }
            if (flag && CollectionsKt.contains(secondaryEntries, MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null))) {
                label91: {
                    InterpolationHandler interpolation = armorStand.getInterpolation();
                    InterpolationHandler interpolationHandler = interpolation.hasActiveInterpolation() ? interpolation : null;
                    if (interpolationHandler != null) {
                        vec = interpolationHandler.position();
                        if (vec != null) {
                            break label91;
                        }
                    }
                    vec = armorStand.position();
                }
                Vec3 vec2;
                long val;
                BloodCampHelperFeature.PositionState positionState;
                Vec3 vec3;
                label86: {
                    vec2 = vec;
                    val = ServerTickTracker.INSTANCE.getTotalServerTicks();
                    positionState = (BloodCampHelperFeature.PositionState) entriesMap.get(armorStand);
                    if (positionState != null) {
                        vec3 = positionState.getSecondaryPosition();
                        if (vec3 != null) {
                            break label86;
                        }
                    }
                    vec3 = armorStand.position();
                }
                if (!Objects.equals(vec2, vec3)) {
                    BloodCampHelperFeature.PositionState positionState2;
                    if (positionState != null) {
                        positionState2 = val - positionState.getSecondaryTimestamp() <= 10L ? positionState : null;
                    } else {
                        positionState2 = null;
                    }
                    BloodCampHelperFeature.PositionState positionState3 = positionState2;
                    if (positionState3 == null) {
                        entriesMap.put(armorStand, new BloodCampHelperFeature.PositionState(vec2, val, enabled));
                    } else {
                        positionState3.setSecondaryPosition(vec2);
                        positionState3.setSecondaryTimestamp(val);
                        Vec3 vec4 = vec2.subtract(positionState3.getPosition());
                        double value = (double) (val - positionState3.getTimestamp()) * 50.0;
                        positionState3.setAltPosition(value > 0.0 ? vec4.scale((double) 1 / value) : Vec3.ZERO);
                        positionState3.setExtraPosition(positionState3.getFallbackPosition());
                        positionState3.setFallbackPosition(positionState3.getPosition().add(vec4.normalize().scale(positionState3.isEnabled() ? 16.1 : 11.9)));
                        positionState3.setAltTimestamp(System.nanoTime());
                    }
                }
            }
        }
    }








    private void updatePosition(Vec3 vec, long longVal) {
        Sequence sequence = SequencesKt.filter(SequencesKt.map(SequencesKt.filter(CollectionsKt.asSequence(entriesMap.entrySet()), ((kotlin.jvm.functions.Function1) entry -> BloodCampHelperFeature.canHandleEntry((java.util.Map.Entry) entry))), ((kotlin.jvm.functions.Function1) entry -> BloodCampHelperFeature.resolvePair(longVal, (java.util.Map.Entry) entry))), ((kotlin.jvm.functions.Function1) pair -> BloodCampHelperFeature.canHandlePosition(vec, (kotlin.Pair) pair)));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                Pair pair2 = (Pair) item;
                long val = ((Number) pair2.getSecond()).longValue();
                do {
                    Object item2 = it.next();
                    Pair pair3 = (Pair) item2;
                    long val2 = ((Number) pair3.getSecond()).longValue();
                    if (val > val2) {
                        item = item2;
                        val = val2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        obj = (Pair) obj;
        if ((Pair) obj == null) {
            this.updateSecondaryEntry();
        } else {
            Pair pair4 = (Pair) obj;
            BloodCampHelperFeature.PositionState positionState = (BloodCampHelperFeature.PositionState) pair4.component1();
            long val3 = ((Number) pair4.component2()).longValue();
            PositionAim positionAim = new PositionAim(this.registerPosition(positionState), 0.3);
            if (this.shouldSecondaryEntry(positionAim, positionState != altEntry)) {
                altEntry = positionState;
            }
            if (!((double) val3 > this.resolveAmount())) {
                if (positionAim.isAimWithinTolerance(vec, Rotation.COMPANION.getRotationSecondary())) {
                    InputController.INSTANCE.leftClick();
                    positionState.setSecondaryEnabled(true);
                }
            }
        }
    }



    public static final boolean shouldCampReadyNext() {
        return !INSTANCE.getAssist();
    }

    private List resolveItems(DungeonRoomNameUtil dungeonRoomNameUtil) {
        DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
        Iterable items2 = dungeonRoomNameUtil.getItems();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
        for (Object item : items2) {
            Pair pair = (Pair) item;
            list.add((Pair) pair.getSecond());
        }
        items2 = (List) list;
        list = new ArrayList();
        for (Object item2 : items2) {
            Pair pair2 = (Pair) item2;
            int idx = ((Number) pair2.component1()).intValue();
            int index = ((Number) pair2.component2()).intValue();
            if (idx % 2 == 0 && index % 2 == 0) {
                list.add(item2);
            }
        }
        items2 = (List) list;
        list = new ArrayList();
        for (Object item3 : items2) {
            Pair pair3 = (Pair) item3;
            int index2 = ((Number) pair3.component1()).intValue();
            int index3 = ((Number) pair3.component2()).intValue();
            Iterable iterable = items;
            Collection list2 = new ArrayList();
            for (Object item4 : iterable) {
                DungeonRoomNameUtil dungeonRoomNameUtil2;
                Pair pair4 = (Pair) item4;
                int index4 = ((Number) pair4.component1()).intValue();
                int index5 = ((Number) pair4.component2()).intValue();
                Pair pair5 = TuplesKt.to(index2 + index4 * 2, index3 + index5 * 2);
                int index6 = ((Number) pair5.component1()).intValue();
                int index7 = ((Number) pair5.component2()).intValue();
                label92: if (((0 <= index6) && (index6 < 11)) && ((0 <= index7) && (index7 < 11)) && clientInterfaceArray[index2 + index4 + (index3 + index5) * 11] instanceof DungeonDoor) {
                    DungeonGridCell dungeonGridCell = clientInterfaceArray[index6 + index7 * 11];
                    DungeonRoom dungeonRoom = dungeonGridCell instanceof DungeonRoom ? (DungeonRoom) dungeonGridCell : null;
                    if (dungeonGridCell instanceof DungeonRoom) {
                        dungeonRoomNameUtil2 = dungeonRoom.getUnknown();
                        if (dungeonRoomNameUtil2 != null) {
                            DungeonRoomNameUtil dungeonRoomNameUtil3 = dungeonRoomNameUtil2;
                            dungeonRoomNameUtil2 = dungeonRoomNameUtil3 != dungeonRoomNameUtil ? dungeonRoomNameUtil3 : null;
                            break label92;
                        }
                    }
                    dungeonRoomNameUtil2 = null;
                } else {
                    dungeonRoomNameUtil2 = null;
                }
                if (dungeonRoomNameUtil2 != null) {
                    DungeonRoomNameUtil dungeonRoomNameUtil4 = dungeonRoomNameUtil2;
                    list2.add(dungeonRoomNameUtil4);
                }
            }
            Iterable iterable2 = (List) list2;
            CollectionsKt.addAll(list, iterable2);
        }
        return (List) list;
    }

    private boolean getWatcherBar() {
        return (Boolean) watcherBarSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    private boolean getKillTitle() {
        return (Boolean) killTitleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(BloodCampHelperFeature.class, "assist", "getAssist()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "spawnColor", "getSpawnColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "finalColor", "getFinalColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "positionColor", "getPositionColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "boxSize", "getBoxSize()Ljava/lang/Number;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "drawLine", "getDrawLine()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "drawTime", "getDrawTime()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "advanced", "getAdvanced()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "offset", "getOffset()Ljava/lang/Number;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "spawnTick", "getSpawnTick()Ljava/lang/Number;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "interpolation", "getInterpolation()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "pingOffset", "getPingOffset()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "manualOffset", "getManualOffset()Ljava/lang/Number;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "movePrediction", "getMovePrediction()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "moveMessage", "getMoveMessage()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "partyMoveMessage", "getPartyMoveMessage()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "moveTimer", "getMoveTimer()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "killTitle", "getKillTitle()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "watcherBar", "getWatcherBar()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "auto", "getAuto()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "oneTap", "getOneTap()Z", 0), new PropertyReference1Impl(BloodCampHelperFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        int[] idxs = new int[] { 480, 600, 500, 500, 500, 470, 470, 420 };
        stateIndices = idxs;
        Pair[] pairs = new Pair[] { TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1) };
        items = CollectionsKt.listOf(pairs);
        String[] strs = new String[] { "ewogICJ0aW1lc3RhbXAiIDogMTY5NzMwOTQxNzI1NiwKICAicHJvZmlsZUlkIiA6ICJjYjYxY2U5ODc4ZWI0NDljODA5MzliNWYxNTkwMzE1MiIsCiAgInByb2ZpbGVOYW1lIiA6ICJWb2lkZWRUcmFzaDUxODUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTY2MmI2ZmI0YjhiNTg2ZGM0Y2RmODAzYjA0NDRkOWI0MWQyNDVjZGY2NjhkYWIzOGZhNmMwNjRhZmU4ZTQ2MSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTcxOTYwNjM1MjMyMiwKICAicHJvZmlsZUlkIiA6ICI3MmY5MTdjNWQyNDU0OTk0YjlmYzQ1YjVhM2YyMjIzMCIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGF0X0d1eV9Jc19NZSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8yNzM5ZDdmNGU2NmE3ZGIyZWE2Y2Q0MTRlNGM0YmE0MWRmN2E5MjQ1NWM5ZmM0MmNhYWIwMTQ2NjVjMzY3YWQ1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", "ewogICJ0aW1lc3RhbXAiIDogMTcxOTYwNjI5MjgzNiwKICAicHJvZmlsZUlkIiA6ICIzZDIxZTYyMTk2NzQ0Y2QwYjM3NjNkNTU3MWNlNGJlZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTcl83MUJsYWNrYmlyZCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9iZjZlMWU3ZWQzNjU4NmMyZDk4MDU3MDAyYmMxYWRjOTgxZTI4ODlmN2JkN2I1YjM4NTJiYzU1Y2M3ODAyMjA0IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", "ewogICJ0aW1lc3RhbXAiIDogMTY5NzIzODQ0NjgxMiwKICAicHJvZmlsZUlkIiA6ICJmMjc0YzRkNjI1MDQ0ZTQxOGVmYmYwNmM3NWIyMDIxMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJIeXBpZ3NlbCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS80Y2VjNDAwMDhlMWMzMWMxOTg0ZjRkNjUwYWJiMzQxMGYyMDM3MTE5ZmQ2MjRhZmM5NTM1NjNiNzM1MTVhMDc3IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", "ewogICJ0aW1lc3RhbXAiIDogMTcxOTYwNjAwOTg2NywKICAicHJvZmlsZUlkIiA6ICJiMGQ0YjI4YmMxZDc0ODg5YWYwZTg2NjFjZWU5NmFhYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNaW5lU2tpbl9vcmciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjM3ZGQxOGI1OTgzYTc2N2U1NTZkYzY0NDI0YWY0YjlhYmRiNzVkNGM5ZThiMDk3ODE4YWZiYzQzMWJmMGUwOSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTcxOTYwNTkyNDIwNSwKICAicHJvZmlsZUlkIiA6ICIzZDIxZTYyMTk2NzQ0Y2QwYjM3NjNkNTU3MWNlNGJlZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTcl83MUJsYWNrYmlyZCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mNWYwZDc4ZmUzOGQxZDdmNzVmMDhjZGNmMmExODU1ZDZkYTAzMzdlMTE0YTNjNjNlM2JmM2M2MThiYzczMmIwIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", "ewogICJ0aW1lc3RhbXAiIDogMTU4OTU1MDkyNjM2MSwKICAicHJvZmlsZUlkIiA6ICI0ZDcwNDg2ZjUwOTI0ZDMzODZiYmZjOWMxMmJhYjRhZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJzaXJGYWJpb3pzY2hlIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzUxOTY3ZGI1ZTMxOTk5MTYyNTIwMjE5MDNjZjRlOTk1MmVmN2NlYzIyMGZhYWNhMWJhNzliYWZlNTkzOGJkODAiCiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTcxOTYwNjIxMjc1NSwKICAicHJvZmlsZUlkIiA6ICI2NGRiNmMwNTliOTk0OTM2YTY0M2QwODEwODE0ZmJkMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGVTaWx2ZXJEcmVhbXMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWZkNjFlODA1NWY2ZWU5N2FiNWI2MTk2YThkN2VjOTgwNzhhYzM3ZTAwMzc2MTU3YjZiNTIwZWFhYTJmOTNhZiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTcxOTYwNjIzOTU4NiwKICAicHJvZmlsZUlkIiA6ICJhYWZmMDUwYTExOTk0NzM1YjEyNDVlNDk0MGFlZjY4NCIsCiAgInByb2ZpbGVOYW1lIiA6ICJMYXN0SW1tb3J0YWwiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTVjMWRjNDdhMDRjZTU3MDAxYThiNzI2ZjAxOGNkZWY0MGI3ZWE5ZDdiZDZkODM1Y2E0OTVhMGVmMTY5Zjg5MyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9" };
        entries = SetsKt.setOf(strs);
        String[] strs2 = new String[] { "eyJ0aW1lc3RhbXAiOjE1ODYwNDEwNjQwNTAsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzVhNzk4NjBhY2E3OTk0MDdjMGZhYTEwYjFiYmNmNDI5OThmYWQ0ZWJjZjMxZDdhMjE0MTgwODI2YjRhYzk0ZTEifX19", "eyJ0aW1lc3RhbXAiOjE1ODYwNDExODY2MzYsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzQ3NzQ4NzExOTBjODc4YzlhMmM0NDk2YzFlMTAyNTdjNmM0ZWExMzgwN2Q3MmMxNWQ3YWM2YWIzYTdhOWE4ZGMifX19", "eyJ0aW1lc3RhbXAiOjE1ODYwNDAyMDM1NzMsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2Y0NjI0YTlhOGM2OWNhMjA0NTA0YWJiMDQzZDQ3NDU2Y2Q5YjA5NzQ5YTM2MzU3NDYyMzAzZjI3NmEyMjlkNCJ9fX0=", "eyJ0aW1lc3RhbXAiOjE1ODYwNDExNDUyMjIsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2M5MTllNWI4ZDU2ZjA2MmEyMWQyMjRkZTE0YWY3NzFlMmY1NWQwOWI1OWU3YjA5OWQwOWRhYTU3NTQwYjc5Y2YiLCJtZXRhZGF0YSI6eyJtb2RlbCI6InNsaW0ifX19fQ==", "eyJ0aW1lc3RhbXAiOjE1ODYwNDA1MzgzODIsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2E4OWY2MzAzYWY4NTg3NzYxMDkxMmRjMDRiOGIxZTg5NzI0NzUyZjBhN2VlYTA1YWI2NTQ3ZTIyODE3OWMwNmYiLCJtZXRhZGF0YSI6eyJtb2RlbCI6InNsaW0ifX19fQ==", "eyJ0aW1lc3RhbXAiOjE1ODYwNDA5ODk1NTgsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzY3MjM3ZWRkYWViZGJiZGFhY2ZhOTEyODg1NTYwY2NkYzY1ZGE5M2I0YzNkNTEzNTMyODY4ZWMyM2JiNWI0NDgifX19", "eyJ0aW1lc3RhbXAiOjE1ODYwNDA0OTUwMjgsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2ZmMTg0YzE5ZTcyNTYyM2QzMjgyOGEwYTRlNzQxZTg2ZjEzNWFjNjNkYmM4MjhmZjNjODQ2ODMzOGYzNjgzYiJ9fX0=", "eyJ0aW1lc3RhbXAiOjE1ODYwNDEwMzA3NjUsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzVjY2NkNTNmNTE5MWMyOWE5ZGM4ZjAxNzBmYmRjNGU1OWU2NjQ3NmFhZTMzZGUyN2I0NjhmMWRlMWI3Y2YzYjIifX19", "eyJ0aW1lc3RhbXAiOjE1ODYwNDA5MTc4NzYsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2I1YmE3NmUwMmNhYjcyZmE3ZDhhYzU0Y2VlYzg0OTk3NmFiMGIwMGEwMTA2OGQ2OGMyNjY3NjZiZjcwYzM5OTcifX19", "eyJ0aW1lc3RhbXAiOjE1ODYwNDA3Njk2MTQsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2FhMjNjOGNkZTI5NDNjODQyNDlkZTgzNTFiYzM1NDBiZTVmOGFmYWFiYThiMmNiMDMyZmM1YWNhZDc4YTI2OWIifX19", "eyJ0aW1lc3RhbXAiOjE1ODYwNDA4MTg4MDMsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzkxNzFmMzViOGY1MDgxNDJiZDhjNjU0MTdkMGYzMjQxNTNhYjkxNDc3MzllZTRkMTBkZWE3MzNjYzgwZWFhMjAifX19", "eyJ0aW1lc3RhbXAiOjE1ODYwNDA5NTY0MjIsInByb2ZpbGVJZCI6ImRhNDk4YWM0ZTkzNzRlNWNiNjEyN2IzODA4NTU3OTgzIiwicHJvZmlsZU5hbWUiOiJOaXRyb2hvbGljXzIiLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzdkMTJiMmFkZTQxM2E2Y2Q3Y2NhM2M5NWU5NjFiYTlmMGFlNzE2NWZhNDFmYzdiNWQ1ZjA5NGEwMTI0MGM2MDkifX19", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTZjM2UzMWNmYzY2NzMzMjc1YzQyZmNmYjVkOWE0NDM0MmQ2NDNiNTVjZDE0YzljNzdkMjczYTIzNTIifX19", "ewogICJ0aW1lc3RhbXAiIDogMTU4OTkyMzE2OTIxMSwKICAicHJvZmlsZUlkIiA6ICJhMmY4MzQ1OTVjODk0YTI3YWRkMzA0OTcxNmNhOTEwYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiUHVuY2giLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODQyMWJhNWI4ZTM1NzNlZjk3YmViNWI0MGUxNWQxNWIyMGYzMDYzMWM0YzUzMzBjM2RlZGEzMDQ3ZGYwZTkyIgogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTU4OTkyMzExMjUwMCwKICAicHJvZmlsZUlkIiA6ICJhMmY4MzQ1OTVjODk0YTI3YWRkMzA0OTcxNmNhOTEwYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiUHVuY2giLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWQyMjc3MmY3NjkwNDVmZGM1YmU4MTlhZDY4YjAxYTk3YWMwNGM2MDg4NmQyY2E3YWZlZTM5YjI4MmY3YTM4MyIKICAgIH0KICB9Cn0=", "ewogICJ0aW1lc3RhbXAiIDogMTU4OTkyMzM4Njc5NCwKICAicHJvZmlsZUlkIiA6ICJhMmY4MzQ1OTVjODk0YTI3YWRkMzA0OTcxNmNhOTEwYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiUHVuY2giLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWQ2N2Y5N2Q3ZjgyMTcyOWJlYjM0YTgyYzNmMTM1OTJiNDA0MzlmZTUyNDhlNzI1NzZmZGU3YWExODBiZjc3IgogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTU4OTkyMzIxNTkwNSwKICAicHJvZmlsZUlkIiA6ICJhMmY4MzQ1OTVjODk0YTI3YWRkMzA0OTcxNmNhOTEwYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiUHVuY2giLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmIzOTczYTc1MmIyNGEyZjNhYmIwMDM0MjdmNmRiZTZjYTNhNjFkYjBhMWJjZjM1MWM2ZWFiMjdlYzI3ZTUwIgogICAgfQogIH0KfQ==", "eyJ0aW1lc3RhbXAiOjE1NzQ0MTkzMTAxNjQsInByb2ZpbGVJZCI6Ijc1MTQ0NDgxOTFlNjQ1NDY4Yzk3MzlhNmUzOTU3YmViIiwicHJvZmlsZU5hbWUiOiJUaGFua3NNb2phbmciLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzEyNzE2ZWNiZjViOGRhMDBiMDVmMzE2ZWM2YWY2MWU4YmQwMjgwNWIyMWViOGU0NDAxNTE0NjhkYzY1NjU0OWMifX19", "ewogICJ0aW1lc3RhbXAiIDogMTU4OTkyMzAyODAxNSwKICAicHJvZmlsZUlkIiA6ICJhMmY4MzQ1OTVjODk0YTI3YWRkMzA0OTcxNmNhOTEwYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiUHVuY2giLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzI2MDMyNTE3MWE3YmE4NDYwODMwYzBlZWE1MTVjNzU3YTY2NWU1YjE2YTE0MjA3YmExYTMxODI3NTJiZWU4NyIKICAgIH0KICB9Cn0=", "ewogICJ0aW1lc3RhbXAiIDogMTU5NTQyODIyMDAyMCwKICAicHJvZmlsZUlkIiA6ICJkYTQ5OGFjNGU5Mzc0ZTVjYjYxMjdiMzgwODU1Nzk4MyIsCiAgInByb2ZpbGVOYW1lIiA6ICJOaXRyb2hvbGljXzIiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjJkOGZkM2FhNTYxN2IxZGFjMGFhZTljODFmNmRkNzBhZDkzYTU5OTQyZjQ2MGQyN2U0ZDU1YTVjYjg5MThlOCIKICAgIH0KICB9Cn0=", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTZmYzg1NGJiODRjZjRiNzY5NzI5Nzk3M2UwMmI3OWJjMTA2OTg0NjBiNTFhNjM5YzYwZTVlNDE3NzM0ZTExIn19fQ==", "ewogICJ0aW1lc3RhbXAiIDogMTU4OTc5MzA2ODgzOSwKICAicHJvZmlsZUlkIiA6ICIyYzEwNjRmY2Q5MTc0MjgyODRlM2JmN2ZhYTdlM2UxYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJOYWVtZSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS83ZGU3YmJiZGYyMmJmZTE3OTgwZDRlMjA2ODdlMzg2ZjExZDU5ZWUxZGI2ZjhiNDc2MjM5MWI3OWE1YWM1MzJkIgogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTU5ODk3NzI1OTM1NywKICAicHJvZmlsZUlkIiA6ICJlNzkzYjJjYTdhMmY0MTI2YTA5ODA5MmQ3Yzk5NDE3YiIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGVfSG9zdGVyX01hbiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jMTAwN2M1YjcxMTRhYmVjNzM0MjA2ZDRmYzYxM2RhNGYzYTBlOTlmNzFmZjk0OWNlZGFkYzk5MDc5MTM1YTBiIgogICAgfQogIH0KfQ==" };
        secondaryEntries = SetsKt.setOf(strs2);
    }

    private boolean getInterpolation() {
        return (Boolean) interpolationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    private Number getTextSize() {
        return (Number) textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    private boolean canHandleLivingEntity(LivingEntity livingEntity2, Vec3 vec, long longVal) {
        if (livingEntity2.isAlive() && !livingEntity2.isRemoved() && livingEntity2.getHealth() > 0.0F && livingEntity2.onGround()) {
            DungeonRoomCategory dungeonRoomCategory;
            label53: {
                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(livingEntity2.blockPosition());
                if (dungeonRoom != null) {
                    RoomData data = dungeonRoom.getData();
                    if (data != null) {
                        dungeonRoomCategory = data.getType();
                        break label53;
                    }
                }
                dungeonRoomCategory = null;
            }
            if (dungeonRoomCategory == DungeonRoomCategory.BLOOD) {
                Long val = (Long) secondaryEntriesMap.get(livingEntity2);
                boolean flag;
                if (val != null) {
                    long val2 = val.longValue();
                    flag = longVal - val2 < 10L;
                } else {
                    flag = false;
                }
                if (!flag && this.canHandleLivingEntityAlt(livingEntity2, vec, Rotation.COMPANION.resolveRotationSecondary(this.registerPositionAlt(livingEntity2), vec))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean invokeWithDefaults(BloodCampHelperFeature bloodCampHelperFeature, RotationTarget rotationTarget, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        return bloodCampHelperFeature.shouldSecondaryEntry(rotationTarget, flag);
    }

    private DungeonRoom resolveEntry() {
        if (this.getAuto() && this.shouldCampReadyAlt() && MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return null;
            } else {
                LocalPlayer player2 = player;
                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(player2.blockPosition());
                if (dungeonRoom != null) {
                    DungeonRoom dungeonRoom2 = dungeonRoom;
                    DungeonRoom dungeonRoom3 = dungeonRoom2.getData().getType() == DungeonRoomCategory.BLOOD ? dungeonRoom2 : null;
                    if (dungeonRoom3 != null) {
                        DungeonRoom dungeonRoom4 = dungeonRoom3;
                        Vec3 vec = new Vec3((double) dungeonRoom4.getGridX() + 0.5, player2.getEyeY(), (double) dungeonRoom4.getGridZ() + 0.5);
                        return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, player2.getEyePosition(), vec, true, false, false, false, null, 120, null).getType() == Type.MISS ? dungeonRoom4 : null;
                    }
                }
                return null;
            }
        } else {
            return null;
        }
    }

    public static final boolean canHandleHandler(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean shouldCampReadyPrimary() {
        return !INSTANCE.getAssist();
    }

    public static final boolean canHandleEntry(Entry entry2) {
        ArmorStand key = (ArmorStand) entry2.getKey();
        BloodCampHelperFeature.PositionState value = (BloodCampHelperFeature.PositionState) entry2.getValue();
        return key.isAlive() && value.getExtraPosition() != null && !value.isSecondaryEnabled();
    }

    private long resolveTimestamp(BloodCampHelperFeature.PositionState positionState, long longVal) {
        return (long) ((positionState.isEnabled() ? 2000 : 0) + this.getSpawnTick().intValue() * 50) - (longVal - positionState.getTimestamp()) * (long) 50 + (long) this.getOffset().intValue();
    }

    public static final boolean shouldCampReadyBackup() {
        return !INSTANCE.getMovePrediction();
    }

    @Subscribe
    private void onPre(HandleKeybindsEvent.Pre pre) {
        LivingEntity livingEntity2 = null;
        DungeonRoom dungeonRoom = this.resolveEntry();
        if (dungeonRoom == null) {
            this.updateLivingEntity();
        } else {
            Vec3 vec;
            long val;
            label29: {
                DungeonRoom dungeonRoom2 = dungeonRoom;
                vec = MinecraftAccessor.getPlayer().getEyePosition();
                val = ServerTickTracker.INSTANCE.getTotalServerTicks();
                final kotlin.jvm.functions.Function1 captured1 = livingEntity -> BloodCampHelperFeature.canHandleLivingEntity((LivingEntity) livingEntity);
                secondaryEntriesMap.keySet().removeIf(((java.util.function.Predicate) arg -> BloodCampHelperFeature.canHandleHandler(captured1, arg)));
                if (livingEntity != null) {
                    LivingEntity livingEntity3 = livingEntity;
                    livingEntity2 = INSTANCE.canHandleLivingEntity(livingEntity3, vec, val) ? livingEntity3 : null;
                    if (livingEntity2 != null) {
                        break label29;
                    }
                }
                livingEntity2 = this.resolveLivingEntity(dungeonRoom2, vec, val);
            }
            LivingEntity livingEntity4 = livingEntity2;
            livingEntity = livingEntity4;
            if (livingEntity4 != null) {
                this.updateLivingEntity(livingEntity4, vec, val);
            } else {
                entry.reset();
                this.updatePosition(vec, val);
            }
        }
    }

    private boolean getPartyMoveMessage() {
        return (Boolean) partyMoveMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    private Color getSpawnColor() {
        return (Color) spawnColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getDrawLine() {
        return (Boolean) drawLineSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private LivingEntity resolveLivingEntity(DungeonRoom dungeonRoom, Vec3 vec, long longVal) {
        Object level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = ((ClientLevel) level);
            AABB bounds = new AABB((double) dungeonRoom.getGridX() - 15.0, (double) level2.getMinY(), (double) dungeonRoom.getGridZ() - 15.0, (double) dungeonRoom.getGridX() + 17.0, (double) level2.getMaxY() + 1.0, (double) dungeonRoom.getGridZ() + 17.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, BloodCampHelperFeature.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> BloodCampHelperFeature.canHandlePosition(vec, longVal, (LivingEntity) livingEntity)));
            Iterator it = sequence2.iterator();
            if (!it.hasNext()) {
                level = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    level = obj;
                } else {
                    LivingEntity livingEntity2 = (LivingEntity) obj;
                    float amount = Rotation.COMPANION.getRotationSecondary().computeDistance(Rotation.COMPANION.resolveRotationSecondary(INSTANCE.registerPositionAlt(livingEntity2), vec));
                    do {
                        Object item = it.next();
                        LivingEntity livingEntity3 = (LivingEntity) item;
                        float amount2 = Rotation.COMPANION.getRotationSecondary().computeDistance(Rotation.COMPANION.resolveRotationSecondary(INSTANCE.registerPositionAlt(livingEntity3), vec));
                        if (Float.compare(amount, amount2) > 0) {
                            obj = item;
                            amount = amount2;
                        }
                    } while (it.hasNext());
                    level = obj;
                }
            }
            return (LivingEntity)(level);
        }
    }

    public static final boolean canHandlePosition(Vec3 vec, Pair pair) {
        BloodCampHelperFeature.PositionState positionState = (BloodCampHelperFeature.PositionState) pair.component1();
        long val = ((Number) pair.component2()).longValue();
        Vec3 vec2 = INSTANCE.registerPosition(positionState);
        return val >= -150L && RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, true, false, false, false, null, 120, null).getType() == Type.MISS;
    }

    public static final boolean canHandleLivingEntity(LivingEntity livingEntity2) {
        return !livingEntity2.isAlive() || livingEntity2.isRemoved();
    }

    @Subscribe
    private void onPreAlt(MinecraftTickEvent.Pre pre) {
        final kotlin.jvm.functions.Function1 captured2 = armorStand -> BloodCampHelperFeature.canHandleArmorStand((ArmorStand) armorStand);
        entriesMap.keySet().removeIf(((java.util.function.Predicate) arg -> BloodCampHelperFeature.canHandleHandlerSecondary(captured2, arg)));
        if ((zombie != null) && (zombie.isRemoved())) {
            zombie = null;
        }
        if (timestamp != null) {
            long val = timestamp;
            secondaryActive = this.shouldCampReadySecondary();
            if (ServerTickTracker.INSTANCE.getTotalServerTicks() >= val) {
                timestamp = null;
                if (this.getKillTitle() && secondaryActive) {
                    ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, syncLock, "\u00a7c\u00a7lKill Mobs", ScreenTitleManager.TitlePosition.ABOVE, 40, this.getTextSize().floatValue(), 0, false, null, 224, null);
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                    }
                }
            }
        }
    }

    private Color getPositionColor() {
        return (Color) positionColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Color getFinalColor() {
        return (Color) finalColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean canHandleLivingEntityAlt(LivingEntity livingEntity2, Vec3 vec, Rotation rotation) {
        HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, vec, rotation, 48.0, 48.0, null, true, false, null, 208, null);
        return (hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) == livingEntity2;
    }

    public static final boolean shouldCampReadyCustom() {
        return !INSTANCE.getAssist() || !INSTANCE.getAdvanced();
    }

    public static final boolean shouldCampReadyLocal() {
        return !INSTANCE.getAssist() || !INSTANCE.getAdvanced() || INSTANCE.getPingOffset();
    }

    public static final boolean shouldCampReadyRemote() {
        return !INSTANCE.getAssist() || !INSTANCE.getAdvanced();
    }

    public static final boolean canHandlePosition(Vec3 vec, long longVal, LivingEntity livingEntity2) {
        if (livingEntity2 instanceof Giant) {
            Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            byte sizeDp = 7;
            if (secondaryUi != null && secondaryUi == sizeDp) {
                return INSTANCE.canHandleLivingEntity(livingEntity2, vec, longVal);
            }
        }
        return !(!(livingEntity2 instanceof Player) || livingEntity2 == MinecraftAccessor.getPlayer() || MobHeadTextureUtil.matchesPlayerPrimary((Player) livingEntity2)) && (INSTANCE.canHandleLivingEntity(livingEntity2, vec, longVal));
    }

    public static final boolean canHandleHandlerSecondary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean shouldCampReadyInner() {
        return !INSTANCE.getAuto();
    }

    public static final Pair resolvePair(long longVal, Entry entry2) {
        return TuplesKt.to(entry2.getValue(), INSTANCE.resolveTimestamp((BloodCampHelperFeature.PositionState) entry2.getValue(), longVal));
    }


    public static final boolean shouldCampReadyOuter() {
        return !INSTANCE.getAssist();
    }

    private void updateActive() {
        active = true;
        if (this.getMovePrediction()) {
            int[] idxs = stateIndices;
            Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            if (secondaryUi != null) {
                Integer orNull = ArraysKt.getOrNull(idxs, secondaryUi);
                if (orNull != null) {
                    int idx = orNull;
                    timestamp = ServerTickTracker.INSTANCE.getTotalServerTicks() + (long) idx;
                    String str = "Watcher will move in " + NebulaRuntime.formatText((double) idx / 20.0) + "s.";
                    if (this.getMoveMessage()) {
                        NebulaChatLogger.processTextAlternate(str);
                    }
                    if (this.getPartyMoveMessage()) {
                        NebulaChatLogger.valueWithDefaults("/pc " + str, false, 2, null);
                    }
                }
            }
        }
    }

    @Subscribe
    private void onRender2DEvent(Render2DEvent render2DEvent) {
        if (!this.getMovePrediction() || !this.getKillTitle() || !this.shouldCampReadyAlt()) {
            ScreenTitleManager.INSTANCE.removeTitle(syncLock);
        }
        if (!this.shouldCampReadyAlt() || !this.getMovePrediction() || !this.getMoveTimer() || !secondaryActive) {
            ScreenTitleManager.INSTANCE.removeTitle(this);
        } else if (timestamp != null) {
            long val = timestamp;
            double value = (double) RangesKt.coerceAtLeast(val - ServerTickTracker.INSTANCE.getTotalServerTicks(), 0L) / 20.0;
            ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, this, "\u00a7cWatcher moves in: \u00a7f" + NebulaRuntime.formatText(value) + "s", ScreenTitleManager.TitlePosition.BELOW, null, this.getTextSize().floatValue(), 0, false, null, 232, null);
        } else {
            ScreenTitleManager.INSTANCE.removeTitle(this);
        }
    }

    private void updateLivingEntity() {
        this.updateSecondaryEntry();
        livingEntity = null;
        entry.reset();
    }

    public static final boolean shouldCampReadyDetailed() {
        return !INSTANCE.getAssist() || !INSTANCE.getAdvanced();
    }

    public static final class PositionState {

        public final Vec3 position;

        public final long timestamp;

        public final boolean enabled;

        public Vec3 secondaryPosition;

        public long secondaryTimestamp;

        public Vec3 altPosition;

        public Vec3 fallbackPosition;

        public Vec3 extraPosition;

        public long altTimestamp;

        public boolean secondaryEnabled;

        public final Vec3 getSecondaryPosition() {
            return this.secondaryPosition;
        }

        public final void setSecondaryEnabled(boolean secondaryEnabled2) {
            this.secondaryEnabled = secondaryEnabled2;
        }

        public final boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }

        public final void setAltPosition(Vec3 altPosition2) {
            this.altPosition = altPosition2;
        }

        public final void setSecondaryPosition(Vec3 secondaryPosition2) {
            this.secondaryPosition = secondaryPosition2;
        }

        public final long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final void setFallbackPosition(Vec3 fallbackPosition2) {
            this.fallbackPosition = fallbackPosition2;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final void setAltTimestamp(long altTimestamp2) {
            this.altTimestamp = altTimestamp2;
        }

        public final Vec3 getAltPosition() {
            return this.altPosition;
        }

        public final long getAltTimestamp() {
            return this.altTimestamp;
        }

        public PositionState(Vec3 position2, long timestamp2, boolean enabled2) {
            this.position = position2;
            this.timestamp = timestamp2;
            this.enabled = enabled2;
            this.secondaryPosition = this.position;
            this.secondaryTimestamp = this.timestamp;
            this.altPosition = Vec3.ZERO;
            this.fallbackPosition = this.position;
        }

        public final void setExtraPosition(Vec3 extraPosition2) {
            this.extraPosition = extraPosition2;
        }

        public final void setSecondaryTimestamp(long secondaryTimestamp2) {
            this.secondaryTimestamp = secondaryTimestamp2;
        }

        public final Vec3 getFallbackPosition() {
            return this.fallbackPosition;
        }

        public final Vec3 getExtraPosition() {
            return this.extraPosition;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }
    }

    public static final class ActionCallback implements Function1 {

        public static final BloodCampHelperFeature.ActionCallback INSTANCE = new BloodCampHelperFeature.ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }
}
