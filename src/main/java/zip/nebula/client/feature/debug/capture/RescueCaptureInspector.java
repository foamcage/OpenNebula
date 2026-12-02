package zip.nebula.client.feature.debug.capture;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import kotlin.Unit;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;


public final class RescueCaptureInspector {

    private static final double ENTITY_TRACK_RADIUS = 64.0;
    private static final double PARTICLE_TRACK_RADIUS = 48.0;
    private static final int SNAPSHOT_HALF_XZ = 96;
    private static final int SNAPSHOT_MIN_Y = 95;
    private static final int SNAPSHOT_MAX_Y = 180;
    private static final long SNAPSHOT_CHUNK_TIMEOUT_TICKS = 400L;

    private RescueCaptureInspector() {
    }

    public static String formatEntityFull(Entity entity) {
        StringBuilder sb = new StringBuilder();
        sb.append('#')
                .append(entity.getId())
                .append(' ')
                .append(formatEntitySignature(entity))
                .append(" pos=")
                .append(CaptureFormatUtils.formatVec2(entity.position()))
                .append(" yaw=")
                .append(String.format("%.1f", entity.getYRot()))
                .append(" age=")
                .append(entity.tickCount);

        if (entity instanceof LivingEntity living && !(entity instanceof ArmorStand)) {
            sb.append(" size=")
                    .append(String.format("%.2f", living.getBbWidth()))
                    .append('x')
                    .append(String.format("%.2f", living.getBbHeight()))
                    .append(" eye=")
                    .append(String.format("%.2f", living.getEyeHeight()));
        }
        CaptureFormatUtils.appendVehicleAndDisplayDetails(sb, entity, false);
        return sb.toString();
    }

    public static String formatEntitySignature(Entity entity) {
        StringBuilder sb = new StringBuilder();
        sb.append(EntityType.getKey(entity.getType()).getPath())
                .append(" inv=")
                .append(entity.isInvisible())
                .append(" glow=")
                .append(entity.isCurrentlyGlowing())
                .append(" name='")
                .append(CaptureFormatUtils.extractEntityDisplayName(entity))
                .append('\'');

        if (entity instanceof LivingEntity living) {
            CaptureFormatUtils.appendEquipmentSlots(sb, living, false);
        }
        if (entity instanceof Player otherPlayer) {
            sb.append(" real=")
                    .append(MobHeadTextureUtil.matchesPlayerPrimary(otherPlayer))
                    .append(" player='")
                    .append(otherPlayer.getName().getString())
                    .append('\'');
        }
        return sb.toString();
    }

    public static void handleInboundPacket(
            Packet<?> packet,
            Player player,
            Map<String, CaptureFormatUtils.OrderedSetHolder> particleBuckets,
            BiConsumer<String, String> logRaw,
            BiConsumer<String, String> logDeduped) {
        switch (packet) {
            case ClientboundSetEntityMotionPacket motion when motion.id() == player.getId() ->
                logRaw.accept("velocity", CaptureFormatUtils.formatVec4(motion.movement()));
            case ClientboundPlayerPositionPacket tp ->
                logRaw.accept(
                        "teleport",
                        "from=" + CaptureFormatUtils.formatVec2(player.position())
                                + " to=" + CaptureFormatUtils.formatVec2(tp.change().position())
                                + " relatives=" + tp.relatives());
            case ClientboundHurtAnimationPacket hurt when hurt.id() == player.getId() ->
                logRaw.accept(
                        "hurt",
                        "yaw=" + String.format("%.1f", hurt.yaw())
                                + " health=" + String.format("%.1f", player.getHealth()));
            case ClientboundEntityEventPacket evt -> logLivingEntityEvent(evt, player, logRaw);
            case ClientboundUpdateAttributesPacket attrs when attrs.getEntityId() == player.getId() ->
                logSpeedAttribute(attrs, logDeduped);
            case ClientboundLevelParticlesPacket particles ->
                recordParticleSample(particles, player, particleBuckets);
            case null, default -> {
            }
        }
    }

    private static void logLivingEntityEvent(
            ClientboundEntityEventPacket evt,
            Player player,
            BiConsumer<String, String> logRaw) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return;
        }
        Entity entity = evt.getEntity(level);
        if (!(entity instanceof LivingEntity living)
                || living instanceof ArmorStand
                || living.distanceTo(player) > ENTITY_TRACK_RADIUS) {
            return;
        }
        logRaw.accept("event", CaptureFormatUtils.formatEntityById(living.getId()) + " id=" + evt.getEventId());
    }

    private static void logSpeedAttribute(
            ClientboundUpdateAttributesPacket attrs,
            BiConsumer<String, String> logDeduped) {
        for (AttributeSnapshot snap : attrs.getValues()) {
            if (Objects.equals(snap.attribute(), Attributes.MOVEMENT_SPEED)) {
                String mods = CaptureFormatUtils.formatAttributeModifiers(snap.modifiers());
                logDeduped.accept("speed", "base=" + snap.base() + " modifiers=" + mods);
                return;
            }
        }
    }

    private static void recordParticleSample(
            ClientboundLevelParticlesPacket packet,
            Player player,
            Map<String, CaptureFormatUtils.OrderedSetHolder> particleBuckets) {
        Vec3 pos = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        if (pos.distanceTo(player.position()) > PARTICLE_TRACK_RADIUS) {
            return;
        }
        String key = BuiltInRegistries.PARTICLE_TYPE.getKey(packet.getParticle().getType())
                + " n=" + packet.getCount();
        particleBuckets.computeIfAbsent(key, k -> new CaptureFormatUtils.OrderedSetHolder()).applyVec(pos);
    }

    public static String formatOutboundPacket(Packet<?> packet, LocalPlayer player) {
        return switch (packet) {
            case ServerboundAttackPacket attack ->
                "attack " + CaptureFormatUtils.formatEntityById(attack.entityId())
                        + " held=" + CaptureFormatUtils.formatItemStack(player.getMainHandItem(), false);
            case ServerboundInteractPacket interact ->
                "interact " + CaptureFormatUtils.formatEntityById(interact.entityId())
                        + " hand=" + interact.hand()
                        + " held=" + CaptureFormatUtils.formatItemStack(player.getMainHandItem(), false);
            case ServerboundUseItemPacket use ->
                "use " + use.getHand()
                        + " held=" + CaptureFormatUtils.formatItemStack(player.getItemInHand(use.getHand()), false);
            case ServerboundUseItemOnPacket useOn ->
                "useOn " + CaptureFormatUtils.formatBlockPos(useOn.getHitResult().getBlockPos())
                        + " face=" + useOn.getHitResult().getDirection()
                        + " held=" + CaptureFormatUtils.formatItemStack(player.getItemInHand(useOn.getHand()), false);
            case null, default -> null;
        };
    }

    public static void scanLivingMovements(
            Player player,
            long currentTick,
            Map<Integer, String> moveCache,
            BiConsumer<String, String> logRaw) {
        for (Object item : KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())) {
            if (!(item instanceof LivingEntity living)
                    || living == player
                    || living instanceof ArmorStand
                    || living.distanceTo(player) >= ENTITY_TRACK_RADIUS) {
                continue;
            }
            if (living instanceof Player other && MobHeadTextureUtil.matchesPlayerPrimary(other) && currentTick % 10L != 0L) {
                continue;
            }
            String state = "pos=" + CaptureFormatUtils.formatVec2(living.position())
                    + " yaw=" + String.format("%.1f", living.getYRot())
                    + " head=" + String.format("%.1f", living.yHeadRot)
                    + " pitch=" + String.format("%.1f", living.getXRot());
            if (!Objects.equals(moveCache.put(living.getId(), state), state)) {
                logRaw.accept("move", "#" + living.getId() + " " + state);
            }
        }
    }

    public static void scanEntityDiffs(
            Player player,
            Map<Integer, String> entityCache,
            Map<Integer, String> moveCache,
            BiConsumer<String, String> logRaw) {
        Set<Integer> seenIds = new HashSet<>();
        for (Object item : KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())) {
            Entity entity = (Entity) item;
            if (entity == player || entity.distanceTo(player) >= ENTITY_TRACK_RADIUS) {
                continue;
            }
            seenIds.add(entity.getId());
            String signature = formatEntitySignature(entity);
            String prev = entityCache.get(entity.getId());
            if (prev == null) {
                logRaw.accept("appear", formatEntityFull(entity));
            } else if (!Objects.equals(prev, signature)) {
                logRaw.accept("update", formatEntityFull(entity));
            }
            entityCache.put(entity.getId(), signature);
        }

        List<Integer> goneIds = new ArrayList<>();
        for (Integer id : entityCache.keySet()) {
            if (!seenIds.contains(id)) {
                goneIds.add(id);
            }
        }
        for (Integer id : goneIds) {
            logRaw.accept("gone", "#" + id + " " + entityCache.remove(id));
            moveCache.remove(id);
        }
    }

    public static boolean tryCaptureRescueSnapshot(
            Player player,
            File capturesDir,
            String sessionLabel,
            long elapsedTicks,
            BiConsumer<String, String> logRaw) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        BlockPos pos = player.blockPosition();
        int minX = pos.getX() - SNAPSHOT_HALF_XZ;
        int maxX = pos.getX() + SNAPSHOT_HALF_XZ;
        int minZ = pos.getZ() - SNAPSHOT_HALF_XZ;
        int maxZ = pos.getZ() + SNAPSHOT_HALF_XZ;

        int[] chunkStats = CaptureFormatUtils.countLoadedChunksInBox(level, minX, maxX, minZ, maxZ);
        if (chunkStats[0] < chunkStats[1] && elapsedTicks < SNAPSHOT_CHUNK_TIMEOUT_TICKS) {
            return false;
        }

        int heightSpan = SNAPSHOT_MAX_Y - SNAPSHOT_MIN_Y + 1;
        Map<BlockState, Integer> paletteMap = new LinkedHashMap<>();
        short[] indices = new short[(maxX - minX + 1) * heightSpan * (maxZ - minZ + 1)];
        MutableBlockPos cursor = new MutableBlockPos();
        int idx = 0;

        for (int x = minX; x <= maxX; x++) {
            for (int y = SNAPSHOT_MIN_Y; y <= SNAPSHOT_MAX_Y; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockState state = level.getBlockState(cursor.set(x, y, z));
                    int paletteId = paletteMap.computeIfAbsent(state, k -> paletteMap.size());
                    indices[idx++] = (short) paletteId;
                }
            }
        }

        File outFile = FilesKt.resolve(capturesDir, sessionLabel + ".blocks.gz");
        List<String> paletteStrings = new ArrayList<>(paletteMap.size());
        for (BlockState state : paletteMap.keySet()) {
            paletteStrings.add(state.toString());
        }

        logRaw.accept(
                "snapshot",
                "file=" + outFile.getName()
                        + " entry=" + CaptureFormatUtils.formatBlockPos(pos)
                        + " box=" + minX + "," + SNAPSHOT_MIN_Y + "," + minZ + ".." + maxX + "," + SNAPSHOT_MAX_Y + "," + maxZ
                        + " chunks=" + chunkStats[0] + "/" + chunkStats[1]
                        + " palette=" + paletteStrings.size());

        int[] bounds = new int[]{minX, SNAPSHOT_MIN_Y, minZ, maxX, SNAPSHOT_MAX_Y, maxZ};
        KotlinReflectBridge.ThreadsKt_thread$default(
                false,
                true,
                null,
                "RescueCapture",
                0,
                (Function0) () -> {
                    Throwable err = CaptureFormatUtils.writeBlockSnapshotGzip(
                            outFile, "NBRESCUE1", bounds, paletteStrings, indices);
                    if (err != null) {
                        logRaw.accept("snapshot", "write failed " + err);
                    }
                    return Unit.INSTANCE;
                },
                21,
                null);
        return true;
    }
}
