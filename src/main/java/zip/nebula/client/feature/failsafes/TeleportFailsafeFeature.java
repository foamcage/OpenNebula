package zip.nebula.client.feature.failsafes;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.DungeonAndMacroEvents.RouteCompleteEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class TeleportFailsafeFeature implements FailsafeDetector, FeatureBase {
    public static final TeleportFailsafeFeature INSTANCE = new TeleportFailsafeFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{new PropertyReference1Impl(TeleportFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
    public static final String FAILSAFE_NAME = "Teleport";
    public static final SettingCategory SETTING_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
        FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
    public static final Cache RECENT_TELEPORTS_CACHE = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final Cache EXPECTED_WARPS_CACHE = Caffeine.newBuilder().expireAfterWrite(3L, TimeUnit.SECONDS).build();
    public static final Cache RECENT_CORRECTIONS_CACHE = Caffeine.newBuilder().expireAfterWrite(400L, TimeUnit.MILLISECONDS).build();
    public static final Cache IGNORED_POSITIONS_CACHE = Caffeine.newBuilder().expireAfterWrite(15L, TimeUnit.SECONDS).build();
    public static volatile Vec3 lastKnownPosition;
    public static final ConcurrentLinkedDeque CORRECTION_HISTORY = new ConcurrentLinkedDeque();
    public static final FailsafeTriggerDelay DETECTION_TRACKER = new FailsafeTriggerDelay(((kotlin.jvm.functions.Function0) TeleportFailsafeFeature::clearExpectedRotationState));
    public static Rotation lastExpectedRotation;
    public static Pair pendingTeleportCheck;
    public static Pair lastAcceptedTeleport = TuplesKt.to(-1, Instant.Companion.getDISTANT_PAST());
    public static final ArrayDeque MOVEMENT_HISTORY = new ArrayDeque();

    @Override
    public String getFailsafeName() {
        return FAILSAFE_NAME;
    }

    private static final boolean testPredicate(Function1 callback, Object obj) {
        return (Boolean)callback.invoke(obj);
    }

    public static void markExpectedTeleportWithDefaults(TeleportFailsafeFeature teleportFailsafeFeature, Vec3 vec, int idx, Object obj) {
        if ((idx & 1) != 0) {
            vec = null;
        }

        teleportFailsafeFeature.markExpectedTeleport(vec);
    }




    @Override
    public void triggerFailsafe(Object obj) {
    }



    @Override
    public void resetDetector() {
        DETECTION_TRACKER.cancel();
        this.clearPendingChecks();
        MassTeleportFailsafeFeature.INSTANCE.resetDetector();
    }

    private void handleSuspiciousTeleport(int idx, Map map, Set set, long longVal) {
        if (!set.isEmpty() && PathfindingEngine.INSTANCE.hasPathfindingEngine() && !FailsafeWarpDetector.INSTANCE.isCooldownTimer()) {
            PathfindingEngine.INSTANCE.setPathfindingEngine(DurationKt.toDuration(RangesKt.random(new IntRange(600, 900), Random.Default), DurationUnit.MILLISECONDS));
        }

        DETECTION_TRACKER.schedule(idx, longVal, ((kotlin.jvm.functions.Function0) () -> TeleportFailsafeFeature.triggerTeleportFailsafe(set, idx, map)));
    }

    public final void clearPendingChecks() {
        lastExpectedRotation = null;
        pendingTeleportCheck = null;
        RECENT_TELEPORTS_CACHE.invalidateAll();
    }

    public final void markExpectedTeleport(Vec3 vec) {
        synchronized (MacroLifecycleManager.INSTANCE) {
            if (vec == null || isMatchingPendingOrigin(vec)) {
                DETECTION_TRACKER.cancelIfWithinGraceWindow();
            }
        }
    }

    private static boolean isMatchingPendingOrigin(Vec3 vec) {
        if (pendingTeleportCheck == null) {
            return false;
        }
        Vec3 second = (Vec3) pendingTeleportCheck.getSecond();
        return second != null && second.distanceTo(vec) < 0.01;
    }

    public static void handleSuspiciousTeleportWithDefaults(TeleportFailsafeFeature teleportFailsafeFeature, int idx, Map map, Set set, long longVal, int index, Object obj) {
        if ((index & 8) != 0) {
            longVal = KotlinStdlib.durationZero();
        }

        teleportFailsafeFeature.handleSuspiciousTeleport(idx, map, set, longVal);
    }

    @Override
    public boolean getEnabled() {
        return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final boolean evaluateTeleportPacket(Rotation rotation, Vec3 vec, String packetType, Set flags) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null || activeMacro.isPausedOrTravelling() || !INSTANCE.getEnabled()) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return true;
        }
        Instant now = System.INSTANCE.now();
        if (this.updateOrShortCircuitPendingCheck(now, player, vec)) {
            return true;
        }
        Vec3 checkOrigin = (Vec3) pendingTeleportCheck.getSecond();
        double distance = vec.distanceTo(checkOrigin);
        if (isWhitelistedServerTeleport(now, player, vec)) {
            return true;
        }
        this.pruneAndRecordTeleportHistory(now, vec);
        if (distance < 0.25) {
            return false;
        }
        if (this.matchesExpectedClientMovement(vec, distance)) {
            return true;
        }
        MassTeleportFailsafeFeature.INSTANCE.recordNearbyTeleport(now, vec, distance);
        if (MassTeleportFailsafeFeature.INSTANCE.evaluateMassTeleport(60, rotation, pendingTeleportCheck, flags)) {
            return true;
        }
        this.scheduleSuspiciousTeleportAlert(rotation, vec, checkOrigin, distance, packetType, flags);
        return true;
    }

    private boolean updateOrShortCircuitPendingCheck(Instant now, LocalPlayer player, Vec3 vec) {
        if (pendingTeleportCheck != null) {
            Instant prevTime = (Instant) pendingTeleportCheck.getFirst();
            Vec3 prevOrigin = (Vec3) pendingTeleportCheck.getSecond();
            long window = DurationKt.toDuration(40, DurationUnit.MILLISECONDS);
            if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(now, prevTime), window) <= 0
                && vec.distanceTo(prevOrigin) < 0.01) {
                return true;
            }
            if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(now, prevTime), window) > 0) {
                pendingTeleportCheck = new Pair(now, player.position());
            }
        } else {
            pendingTeleportCheck = new Pair(now, player.position());
        }
        return vec.distanceTo(Vec3.ZERO) < 1.0 && player.position().distanceTo(Vec3.ZERO) > 4.0;
    }

    private static boolean isWhitelistedServerTeleport(Instant now, LocalPlayer player, Vec3 vec) {
        if (((Number) lastAcceptedTeleport.getFirst()).intValue() == player.getId()
            && KotlinStdlib.durationCompare(
                    KotlinStdlib.instantMinus(now, (Instant) lastAcceptedTeleport.getSecond()),
                    DurationKt.toDuration(2, DurationUnit.SECONDS)) < 0) {
            return true;
        }
        if (ServerTickTracker.INSTANCE.getAverageTps() < 5.0F) {
            return true;
        }
        return java.lang.System.currentTimeMillis() - FailsafeTeleportDetector.INSTANCE.getTimestamp() <= 500L
            && vec.distanceTo(FailsafeTeleportDetector.INSTANCE.getPosition()) < 2.0;
    }

    private void pruneAndRecordTeleportHistory(Instant now, Vec3 vec) {
        CORRECTION_HISTORY.removeIf(arg -> TeleportFailsafeFeature.testPredicate(
            entry -> TeleportFailsafeFeature.isCorrectionExpired(now, (TeleportFailsafeFeature.CorrectionEntry) entry), arg
        ));
        CORRECTION_HISTORY.addLast(new TeleportFailsafeFeature.CorrectionEntry(now, vec));
        RECENT_TELEPORTS_CACHE.asMap().keySet().removeIf(arg -> TeleportFailsafeFeature.testPredicate(
            ts -> TeleportFailsafeFeature.isTimestampExpired(now, (Instant) ts), arg
        ));
    }

    private boolean matchesExpectedClientMovement(Vec3 vec, double distance) {
        boolean matchedRecentSentPos = false;
        double maxRecentSpeed = 0.0;
        for (Object item : RECENT_TELEPORTS_CACHE.asMap().values()) {
            TeleportFailsafeFeature.MovementData data = (TeleportFailsafeFeature.MovementData) item;
            maxRecentSpeed = Math.max(maxRecentSpeed, data.getMotionVec().length());
            if (data.getPosition().distanceTo(vec) < 0.75) {
                matchedRecentSentPos = true;
            }
        }
        return (matchedRecentSentPos || IGNORED_POSITIONS_CACHE.getIfPresent(vec) != null)
            && distance < 4.0
            && !this.exceedsMovementRatio(distance, Math.max(maxRecentSpeed * 4.0, 1.5))
            && this.isTeleportPositionExpected(vec);
    }

    private void scheduleSuspiciousTeleportAlert(
            Rotation rotation,
            Vec3 vec,
            Vec3 checkOrigin,
            double distance,
            String packetType,
            Set flags) {
        lastExpectedRotation = rotation;
        int heat = distance >= 4.0 ? 100 : 50;
        Rotation initialRotation = Rotation.COMPANION.getRotationSecondary();
        Pair[] pairs = new Pair[]{
            TuplesKt.to("distance", Double.valueOf(distance)),
            TuplesKt.to("initialRotation", initialRotation),
            TuplesKt.to("from", checkOrigin.toString()),
            TuplesKt.to("to", vec.toString()),
            TuplesKt.to("packetRotation", rotation.toString()),
            TuplesKt.to("packetType", packetType),
            TuplesKt.to("flags", flags.toString())
        };
        handleSuspiciousTeleportWithDefaults(this, heat, MapsKt.mapOf(pairs), flags, 0L, 8, null);
    }

    private AABB createPlayerBoundingBox(Vec3 vec) {
        return new AABB(vec.x - 0.3, vec.y, vec.z - 0.3, vec.x + 0.3, vec.y + 1.8, vec.z + 0.3);
    }

    private final boolean isTeleportPositionExpected(Vec3 vec) {
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() instanceof GlaciteCommissionsMacroFeature) {
            return false;
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        AABB playerBox = this.createPlayerBoundingBox(vec);
        if (intersectsNearbyExpectedBlock(level, BlockPos.containing(vec), playerBox)) {
            return true;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        TeleportFailsafeFeature.NearbyVehiclePredicate radiusPred = new TeleportFailsafeFeature.NearbyVehiclePredicate(vec, 2.0);
        List<Entity> nearby = level.getEntities(
            player,
            playerBox.inflate(1.5),
            entity -> TeleportFailsafeFeature.testPredicate(radiusPred, entity)
                && TeleportFailsafeFeature.BoatEntityPredicate.INSTANCE.isRemotePlayer(entity)
        );
        return !nearby.isEmpty();
    }

    private static boolean intersectsNearbyExpectedBlock(ClientLevel level, BlockPos centerPos, AABB playerBox) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (isExpectedCollisionAt(level, centerPos.offset(dx, dy, dz), playerBox)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isExpectedCollisionAt(ClientLevel level, BlockPos checkPos, AABB playerBox) {
        if (EXPECTED_WARPS_CACHE.getIfPresent(checkPos) != null || RECENT_CORRECTIONS_CACHE.getIfPresent(checkPos) != null) {
            return new AABB(checkPos).inflate(0.25).intersects(playerBox);
        }
        BlockState blockState = WorldUtils.getBlockStateOrCached(checkPos);
        if (isEdgeCollisionBlock(blockState.getBlock()) && new AABB(checkPos).inflate(0.1).intersects(playerBox)) {
            return true;
        }
        if (blockState.isAir() || blockState.getCollisionShape(level, checkPos).isEmpty()) {
            return false;
        }
        return blockState.getCollisionShape(level, checkPos).bounds().move(checkPos).intersects(playerBox.deflate(0.01));
    }

    private static boolean isEdgeCollisionBlock(Block block) {
        return block instanceof IronBarsBlock
            || block instanceof FenceBlock
            || block instanceof WallBlock
            || block instanceof CarpetBlock
            || block instanceof SlabBlock
            || block instanceof StairBlock
            || block instanceof ChestBlock
            || block instanceof DoorBlock
            || block instanceof TrapDoorBlock;
    }


    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            Packet packet = send.getPacket();
            if (packet instanceof ServerboundPlayerActionPacket && ((ServerboundPlayerActionPacket)packet).getAction() == Action.START_DESTROY_BLOCK) {
                EXPECTED_WARPS_CACHE.put(((ServerboundPlayerActionPacket)packet).getPos(), true);
            }

            if (packet instanceof ServerboundMovePlayerPacket && ((ServerboundMovePlayerPacket)packet).hasPosition()) {
                Instant instant = System.INSTANCE.now();
                TeleportFailsafeFeature.MovementData movementData = new TeleportFailsafeFeature.MovementData(
                    new Vec3(
                        ((ServerboundMovePlayerPacket)packet).getX(player2.getX()),
                        ((ServerboundMovePlayerPacket)packet).getY(player2.getY()),
                        ((ServerboundMovePlayerPacket)packet).getZ(player2.getZ())
                    ),
                    ((ServerboundMovePlayerPacket)packet).hasRotation()
                        ? new Rotation(
                            ((ServerboundMovePlayerPacket)packet).getYRot(player2.getYRot()), ((ServerboundMovePlayerPacket)packet).getXRot(player2.getXRot())
                        )
                        : Rotation.COMPANION.getRotationSecondary().getRotationSecondary(),
                    player2.getDeltaMovement()
                );
                RECENT_TELEPORTS_CACHE.put(instant, movementData);
                if (!Objects.equals(movementData.getPosition(), lastKnownPosition)) {
                    IGNORED_POSITIONS_CACHE.put(movementData.getPosition(), true);
                }
            }
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return SETTING_CATEGORY;
    }

    public final boolean checkTeleportAnomaly(Vec3 vec, Rotation rotation, Set set) {
        if (!set.contains(Relative.Y_ROT) || !set.contains(Relative.X_ROT)) {
            return false;
        }

        if (set.contains(Relative.X) || set.contains(Relative.Y) || set.contains(Relative.Z)) {
            return false;
        }

        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        if (currentRot.computeDistance(rotation) >= 7.0F) {
            return false;
        }

        Instant now = System.INSTANCE.now();
        CollectionsKt.removeAll(
            MOVEMENT_HISTORY,
            entry -> TeleportFailsafeFeature.isCorrectionExpired(now, (TeleportFailsafeFeature.CorrectionEntry)entry)
        );
        if (MOVEMENT_HISTORY.size() >= 2) {
            TeleportFailsafeFeature.CorrectionEntry lastEntry = (TeleportFailsafeFeature.CorrectionEntry)MOVEMENT_HISTORY.lastOrNull();
            if (lastEntry != null && vec.distanceTo(lastEntry.getPosition()) < 2.0) {
                MOVEMENT_HISTORY.addLast(new TeleportFailsafeFeature.CorrectionEntry(now, vec));
                RECENT_TELEPORTS_CACHE.put(now, new TeleportFailsafeFeature.MovementData(vec, rotation, Vec3.ZERO));
                DETECTION_TRACKER.cancel();
                pendingTeleportCheck = null;
                lastExpectedRotation = null;
                MassTeleportFailsafeFeature.INSTANCE.resetDetector();
                return true;
            }
        }

        MOVEMENT_HISTORY.addLast(new TeleportFailsafeFeature.CorrectionEntry(now, vec));
        return false;
    }











    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundBlockUpdatePacket && ((ClientboundBlockUpdatePacket)packet).getBlockState().isAir()) {
            if (EXPECTED_WARPS_CACHE.getIfPresent(((ClientboundBlockUpdatePacket)packet).getPos()) != null) {
                RECENT_CORRECTIONS_CACHE.put(((ClientboundBlockUpdatePacket)packet).getPos(), true);
            }

            EXPECTED_WARPS_CACHE.put(((ClientboundBlockUpdatePacket)packet).getPos(), true);
        }

        if (packet instanceof ClientboundRemoveMobEffectPacket && Objects.equals(((ClientboundRemoveMobEffectPacket)packet).effect(), MobEffects.LEVITATION)) {
            lastAcceptedTeleport = TuplesKt.to(((ClientboundRemoveMobEffectPacket)packet).entityId(), System.INSTANCE.now());
        }

        if (packet instanceof ClientboundPlayerPositionPacket) {
            lastKnownPosition = ((ClientboundPlayerPositionPacket)packet).change().position();
        }
    }

    public static final Unit clearExpectedRotationState() {
        pendingTeleportCheck = null;
        lastExpectedRotation = null;
        return Unit.INSTANCE;
    }


    public static final Unit triggerTeleportFailsafe(Set set, int idx, Map map) {
        new RouteCompleteEvent().postEvent();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && set.isEmpty()) {
            PathfindingEngine.INSTANCE.setPathfindingEngineNow(DurationKt.toDuration(RangesKt.random(new IntRange(800, 1300), Random.Default), DurationUnit.MILLISECONDS));
        }

        FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(INSTANCE, idx, map);
        INSTANCE.clearPendingChecks();
        return Unit.INSTANCE;
    }

private boolean exceedsMovementRatio(double doubleVal, double doubleVal2) {
        return !(doubleVal < 0.1 && doubleVal2 < 0.2) && (doubleVal > doubleVal2 * 1.5);
    }

    private static final boolean isCorrectionExpired(Instant instant, TeleportFailsafeFeature.CorrectionEntry correctionEntry) {
        return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, correctionEntry.getTime()), DurationKt.toDuration(750, DurationUnit.MILLISECONDS))
            > 0;
    }

    private static final boolean isTimestampExpired(Instant instant, Instant instant2) {
        return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, instant2), DurationKt.toDuration(5, DurationUnit.SECONDS))
            > 0;
    }


    public static final class NearbyVehiclePredicate implements Function1 {
        public final Vec3 center;
        public final double maxDistance;

        public NearbyVehiclePredicate(Vec3 center2, double maxDistance2) {
            this.center = center2;
            this.maxDistance = maxDistance2;
        }

        public final Boolean isWithinRadius(Entity entity) {
            return entity.position().distanceTo(this.center) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isWithinRadius((Entity)obj);
        }
    }

    public static final class CorrectionEntry {
        public final Instant time;
        public final Vec3 position;

        public CorrectionEntry(Instant time2, Vec3 position2) {
            this.time = time2;
            this.position = position2;
        }

        public final Instant getTime() {
            return this.time;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        @Override
        public String toString() {
            return "CorrectionEntry(time=" + this.time + ", position=" + this.position + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.time.hashCode();
            return idx * 31 + this.position.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof TeleportFailsafeFeature.CorrectionEntry)) {
                return false;
            } else {
                TeleportFailsafeFeature.CorrectionEntry correctionEntry = (TeleportFailsafeFeature.CorrectionEntry)other;
                return (Objects.equals(this.time, correctionEntry.time)) && (Objects.equals(this.position, correctionEntry.position));
            }
        }
    }

    public static final class MovementData {
        public final Vec3 position;
        public final Rotation rotation;
        public final Vec3 motionVec;

        public MovementData(Vec3 position2, Rotation rotation2, Vec3 motionVec2) {
            this.position = position2;
            this.rotation = rotation2;
            this.motionVec = motionVec2;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final Rotation getRotation() {
            return this.rotation;
        }

        public final Vec3 getMotionVec() {
            return this.motionVec;
        }

        @Override
        public String toString() {
            Vec3 motionVec2 = this.motionVec;
            Rotation rotation2 = this.rotation;
            Vec3 position2 = this.position;
            return "MovementData(position=" + position2 + ", rotation=" + rotation2 + ", motionVec=" + motionVec2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.position.hashCode();
            idx = idx * 31 + this.rotation.hashCode();
            return idx * 31 + this.motionVec.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof TeleportFailsafeFeature.MovementData)) {
                return false;
            } else {
                TeleportFailsafeFeature.MovementData movementData = (TeleportFailsafeFeature.MovementData)other;
                if (!Objects.equals(this.position, movementData.position)) {
                    return false;
                } else {
                    return (Objects.equals(this.rotation, movementData.rotation)) && (Objects.equals(this.motionVec, movementData.motionVec));
                }
            }
        }
    }

    public static final class BoatEntityPredicate implements Function1 {
        public static final TeleportFailsafeFeature.BoatEntityPredicate INSTANCE = new TeleportFailsafeFeature.BoatEntityPredicate();

        public final Boolean isRemotePlayer(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isRemotePlayer(obj);
        }
    }
}
