package zip.nebula.client.feature.failsafes;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.MatchGroup;
import kotlin.text.MatchGroupCollection;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.ServerPositionTracker;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.world.item.Item;
import zip.nebula.client.feature.failsafes.detector.FailedEtherwarpFailsafeFeature;
public final class FailsafeTeleportDetector {

    public static final FailsafeTeleportDetector INSTANCE = new FailsafeTeleportDetector();

    public static final Regex TELEPORTS_BLOCKS_PATTERN = new Regex("Teleports? (\\d+) blocks");

    public static final Regex BLOCKS_AWAY_PATTERN = new Regex("to (\\d+) blocks away");

    public static final ConcurrentLinkedDeque concurrentLinkedDeque = new ConcurrentLinkedDeque();

    public static Vec3 position = Vec3.ZERO;

    public static long timestamp;

    public static long secondaryTimestamp;

    public static volatile Instant instant = Instant.Companion.getDISTANT_PAST();

    public static Vec3 secondaryPosition;

    public static long altTimestamp;

    public static final ConcurrentLinkedDeque secondaryConcurrentLinkedDeque = new ConcurrentLinkedDeque();

    public static String text;

    public final boolean isConcurrentLinked() {
        Iterable iterable = concurrentLinkedDeque;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            for (Object item : iterable) {
                FailsafeTeleportDetector.TeleportData teleportData = (FailsafeTeleportDetector.TeleportData) item;
                if (!teleportData.shouldServerTick(System.currentTimeMillis())) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        Packet packet = send.getPacket();
        if (packet instanceof ServerboundMovePlayerPacket) {
            ServerboundMovePlayerPacket serverboundMovePlayerPacket = (packet instanceof ServerboundMovePlayerPacket ? (ServerboundMovePlayerPacket) packet : null);
            if (serverboundMovePlayerPacket.hasRotation() && MinecraftAccessor.getPlayer() != null) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                long nowMs = System.currentTimeMillis();
                secondaryConcurrentLinkedDeque.addLast(TuplesKt.to(nowMs, new Rotation(serverboundMovePlayerPacket.getYRot(player.getYRot()), serverboundMovePlayerPacket.getXRot(player.getXRot())).getRotation()));
                final kotlin.jvm.functions.Function1 captured1 = pair -> FailsafeTeleportDetector.canHandleTimestampAlt(nowMs, (kotlin.Pair) pair);
                secondaryConcurrentLinkedDeque.removeIf(((java.util.function.Predicate) arg -> FailsafeTeleportDetector.canHandleHandlerAlt(captured1, arg)));
            }
        }
    }

    public final boolean isUnexpectedTeleportPacket(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }

        Set<Relative> relatives = clientboundPlayerPositionPacket.relatives();
        double x = relatives.contains(Relative.X)
            ? player.getX() + clientboundPlayerPositionPacket.change().position().x
            : clientboundPlayerPositionPacket.change().position().x;
        double y = relatives.contains(Relative.Y)
            ? player.getY() + clientboundPlayerPositionPacket.change().position().y
            : clientboundPlayerPositionPacket.change().position().y;
        double z = relatives.contains(Relative.Z)
            ? player.getZ() + clientboundPlayerPositionPacket.change().position().z
            : clientboundPlayerPositionPacket.change().position().z;
        Vec3 targetPos = new Vec3(x, y, z);

        if (Math.abs(targetPos.x % 0.5) > 0.01 || Math.abs(targetPos.z % 0.5) > 0.01) {
            return false;
        }

        long nowMs = System.currentTimeMillis();
        final kotlin.jvm.functions.Function1 expiredPred = teleportData -> FailsafeTeleportDetector.canHandleTimestampSecondary(
            nowMs, (FailsafeTeleportDetector.TeleportData) teleportData
        );
        concurrentLinkedDeque.removeIf(arg -> FailsafeTeleportDetector.canHandleHandlerSecondary(expiredPred, arg));
        if (concurrentLinkedDeque.isEmpty()) {
            return false;
        }

        float yaw = relatives.contains(Relative.Y_ROT)
            ? player.getYRot() + clientboundPlayerPositionPacket.change().yRot()
            : clientboundPlayerPositionPacket.change().yRot();
        float pitch = relatives.contains(Relative.X_ROT)
            ? player.getXRot() + clientboundPlayerPositionPacket.change().xRot()
            : clientboundPlayerPositionPacket.change().xRot();
        Rotation targetRot = new Rotation(yaw, pitch);
        boolean relativeZeroRot = relatives.contains(Relative.Y_ROT)
            && relatives.contains(Relative.X_ROT)
            && clientboundPlayerPositionPacket.change().yRot() == 0.0F
            && clientboundPlayerPositionPacket.change().xRot() == 0.0F;

        Iterator it = concurrentLinkedDeque.iterator();
        while (it.hasNext()) {
            FailsafeTeleportDetector.TeleportData data = (FailsafeTeleportDetector.TeleportData) it.next();
            double maxDist = (double) data.getDistance() + 5.0;
            boolean distOk = data.getPos().distanceTo(targetPos) <= maxDist || data.getSentPos().distanceTo(targetPos) <= maxDist;
            boolean rotOk = relativeZeroRot || data.getRotation().computeDistance(targetRot) <= 15.0F;
            if (distOk && rotOk) {
                it.remove();
                position = targetPos;
                timestamp = nowMs;
                return true;
            }
        }

        return false;
    }

    public static boolean invokeWithDefaults(FailsafeTeleportDetector failsafeTeleportDetector, Rotation rotation, float floatVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            floatVal = 7.0F;
        }
        return failsafeTeleportDetector.checkSecondaryConcurrent(rotation, floatVal);
    }

    public static final boolean canHandleTimestamp(long longVal, FailsafeTeleportDetector.TeleportData teleportData) {
        return teleportData.shouldServerTick(longVal);
    }

    public static final boolean canHandleHandler(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final boolean checkSecondaryConcurrent(Rotation rotation, float floatVal) {
        long nowMs = System.currentTimeMillis();
        Iterable iterable = secondaryConcurrentLinkedDeque;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                Pair pair = (Pair) obj;
                long val = ((Number) pair.component1()).longValue();
                Rotation rotation2 = (Rotation) pair.component2();
                if (nowMs - val <= 1000L && rotation2.computeDistance(rotation) < floatVal) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public final boolean isSuppressedEtherwarpPacket(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket) {
        Vec3 sfOrigin = secondaryPosition;
        if (sfOrigin == null) {
            return false;
        }

        Vec3 targetPos = clientboundPlayerPositionPacket.change().position();
        long elapsedTicks = ServerTickTracker.INSTANCE.getTotalServerTicks() - altTimestamp;
        double maxAllowedTicks = 120.0 + this.resolveAmount() / 50.0;
        if ((double) elapsedTicks > maxAllowedTicks) {
            secondaryPosition = null;
            return false;
        }

        if (sfOrigin.distanceTo(targetPos) <= 25.0) {
            secondaryPosition = targetPos;
            position = targetPos;
            timestamp = System.currentTimeMillis();
            return true;
        }

        return false;
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public static final CharSequence resolveText(Component component) {
        return component.getString();
    }

    private static final boolean canHandleHandlerSecondary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean canHandleTimestampAlt(long longVal, Pair pair) {
        return longVal - ((Number) pair.getFirst()).longValue() > 1000L;
    }

    private double resolveAmount() {
        long timestamp2 = ServerPingTracker.INSTANCE.getTimestamp();
        return timestamp2 > 0L ? Math.max(ServerPingTracker.INSTANCE.getDistanceAlt(), (double) (System.nanoTime() - timestamp2) / 1000000.0) : ServerPingTracker.INSTANCE.getDistanceAlt();
    }


    private static final boolean canHandleTimestampSecondary(long longVal, FailsafeTeleportDetector.TeleportData teleportData) {
        return teleportData.shouldServerTick(longVal);
    }

    public final Instant getInstant() {
        return instant;
    }

    static {
        setText("FAnN0");
    }

@Subscribe
    public final void onSendAlt(PacketEvent.Send send) {
        Integer intVal = null;
        Packet packet = send.getPacket();
        if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null && (packet instanceof ServerboundUseItemPacket || packet instanceof ServerboundUseItemOnPacket)) {
            long nowMs = System.currentTimeMillis();
            InteractionHand interactionHand = packet instanceof ServerboundUseItemPacket ? ((ServerboundUseItemPacket) packet).getHand() : ((ServerboundUseItemOnPacket) packet).getHand();
            if (interactionHand == InteractionHand.MAIN_HAND && (!(packet instanceof ServerboundUseItemPacket) || nowMs - secondaryTimestamp >= 50L)) {
                ItemStack mainHandItem = MinecraftAccessor.getPlayer().getMainHandItem();
                if (!mainHandItem.isEmpty()) {
                    if (SkyBlockItemUtils.resolveText(mainHandItem).contains("SHADOW_FURY")) {
                        secondaryPosition = MinecraftAccessor.getPlayer().position();
                        altTimestamp = ServerTickTracker.INSTANCE.getTotalServerTicks();
                    } else {
                        String str = KotlinStringUtils.joinToString(mainHandItem.getTooltipLines(TooltipContext.EMPTY, MinecraftAccessor.getPlayer(), TooltipFlag.NORMAL), "\n", ((kotlin.jvm.functions.Function1) component -> FailsafeTeleportDetector.resolveText((Component) component)));
                        if (str.contains("Transmission") || str.contains("Wither Impact")) {
                            Integer intVal2;
                            label108: {
                                instant = kotlin.time.Clock.System.INSTANCE.now();
                                boolean flag = MinecraftAccessor.getPlayer().isShiftKeyDown() || MovementController.INSTANCE.isMovementLocked();
                                if (flag) {
                                    CharSequence text2 = SkyBlockItemUtils.resolveText(mainHandItem);
                                    String[] strs = new String[] { "ASPECT_OF_THE_END", "ASPECT_OF_THE_VOID" };
                                    if (NebulaRuntime.valueWithDefaults(text2, strs, false, 2, null)) {
                                        MatchResult match = KotlinStringUtils.regexFind(BLOCKS_AWAY_PATTERN, str);
                                        if (match != null) {
                                            MatchGroupCollection groups = match.getGroups();
                                            if (groups != null) {
                                                MatchGroup matchGroup = groups.get(1);
                                                if (matchGroup != null) {
                                                    String value = matchGroup.getValue();
                                                    if (value != null) {
                                                        intVal2 = StringsKt.toIntOrNull(value);
                                                        break label108;
                                                    }
                                                }
                                            }
                                        }
                                        intVal2 = null;
                                        break label108;
                                    }
                                }
                                intVal2 = null;
                            }
                            Integer intVal3 = intVal2;
                            int idx;
                            if (intVal3 != null) {
                                idx = intVal3;
                            } else {
                                label95: {
                                    MatchResult match2 = KotlinStringUtils.regexFind(TELEPORTS_BLOCKS_PATTERN, str);
                                    if (match2 != null) {
                                        MatchGroupCollection groups2 = match2.getGroups();
                                        if (groups2 != null) {
                                            MatchGroup matchGroup2 = groups2.get(1);
                                            if (matchGroup2 != null) {
                                                String value2 = matchGroup2.getValue();
                                                if (value2 != null) {
                                                    intVal = StringsKt.toIntOrNull(value2);
                                                    break label95;
                                                }
                                            }
                                        }
                                    }
                                    intVal = null;
                                }
                                if (intVal == null) {
                                    return;
                                }
                                idx = intVal;
                            }
                            int index = idx;
                            if (packet instanceof ServerboundUseItemOnPacket) {
                                secondaryTimestamp = nowMs;
                            }
                            final kotlin.jvm.functions.Function1 captured2 = teleportData -> FailsafeTeleportDetector.canHandleTimestamp(nowMs, (FailsafeTeleportDetector.TeleportData) teleportData);
                            concurrentLinkedDeque.removeIf(((java.util.function.Predicate) arg -> FailsafeTeleportDetector.canHandleHandler(captured2, arg)));
                            Rotation rotation = packet instanceof ServerboundUseItemPacket ? new Rotation(((ServerboundUseItemPacket) packet).getYRot(), ((ServerboundUseItemPacket) packet).getXRot()) : new Rotation(MinecraftAccessor.getPlayer().getYRot(), MinecraftAccessor.getPlayer().getXRot());
                            concurrentLinkedDeque.add(new FailsafeTeleportDetector.TeleportData(index, MinecraftAccessor.getPlayer().position(), ServerPositionTracker.INSTANCE.getServerPosition(MinecraftAccessor.getPlayer()), rotation.getRotationSecondary().getRotation(), nowMs, ServerTickTracker.INSTANCE.getTotalServerTicks()));
                            FailedEtherwarpFailsafeFeature.INSTANCE.updateEtherwarpFailsafe();
                            TeleportFailsafeFeature.INSTANCE.clearPendingChecks();
                        }
                    }
                }
            }
        }
    }

    public final Vec3 getPosition() {
        return position;
    }

    public static void setText(String str) {
        text = str;
    }

    public static final boolean canHandleHandlerAlt(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final double resolveAmount(FailsafeTeleportDetector failsafeTeleportDetector) {
        return failsafeTeleportDetector.resolveAmount();
    }

    public static final class TeleportData {

        public final int distance;

        public final Vec3 pos;

        public final Vec3 sentPos;

        public final Rotation rotation;

        public final long timestamp;

        public final long serverTick;

        public final Vec3 getPos() {
            return this.pos;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public TeleportData(int distance2, Vec3 pos2, Vec3 sentPos2, Rotation rotation2, long timestamp2, long serverTick2) {
            this.distance = distance2;
            this.pos = pos2;
            this.sentPos = sentPos2;
            this.rotation = rotation2;
            this.timestamp = timestamp2;
            this.serverTick = serverTick2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof FailsafeTeleportDetector.TeleportData)) {
                return false;
            } else {
                FailsafeTeleportDetector.TeleportData teleportData = (FailsafeTeleportDetector.TeleportData) other;
                if (this.distance != teleportData.distance) {
                    return false;
                } else if (!Objects.equals(this.pos, teleportData.pos)) {
                    return false;
                } else if (!Objects.equals(this.sentPos, teleportData.sentPos)) {
                    return false;
                } else if (!Objects.equals(this.rotation, teleportData.rotation)) {
                    return false;
                } else {
                    return !(this.timestamp != teleportData.timestamp) && (this.serverTick == teleportData.serverTick);
                }
            }
        }

        @Override
        public String toString() {
            long serverTick2 = this.serverTick;
            long timestamp2 = this.timestamp;
            Rotation rotation2 = this.rotation;
            Vec3 sentPos2 = this.sentPos;
            Vec3 pos2 = this.pos;
            int distance2 = this.distance;
            return "TeleportData(distance=" + distance2 + ", pos=" + pos2 + ", sentPos=" + sentPos2 + ", rotation=" + rotation2 + ", timestamp=" + timestamp2 + ", serverTick=" + serverTick2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.distance);
            idx = idx * 31 + this.pos.hashCode();
            idx = idx * 31 + this.sentPos.hashCode();
            idx = idx * 31 + this.rotation.hashCode();
            idx = idx * 31 + Long.hashCode(this.timestamp);
            return idx * 31 + Long.hashCode(this.serverTick);
        }

        public final boolean shouldServerTick(long longVal) {
            return (double) (ServerTickTracker.INSTANCE.getTotalServerTicks() - this.serverTick) > (double) 60 + FailsafeTeleportDetector.resolveAmount(FailsafeTeleportDetector.INSTANCE) / (double) 50 || longVal - this.timestamp > 10000L;
        }

        public final Vec3 getSentPos() {
            return this.sentPos;
        }

        public final Rotation getRotation() {
            return this.rotation;
        }

        public final int getDistance() {
            return this.distance;
        }
    }
}
