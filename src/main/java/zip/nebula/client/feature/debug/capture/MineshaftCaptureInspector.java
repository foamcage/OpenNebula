package zip.nebula.client.feature.debug.capture;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;


public final class MineshaftCaptureInspector {

    public static final Regex SHAFT_CODE_REGEX = new Regex("([A-Z]{4}_[A-Z0-9])\\s*$");
    private static final double ENTITY_TRACK_RADIUS = 96.0;
    private static final double BLOCK_TRACK_RADIUS = 48.0;
    private static final double PARTICLE_TRACK_RADIUS = 32.0;
    private static final double PORTAL_STAND_RADIUS = 32.0;
    private static final long SNAPSHOT_CHUNK_TIMEOUT_TICKS = 400L;

    private MineshaftCaptureInspector() {
    }

    public static String formatEntityFull(Entity entity, boolean inMineshaft) {
        StringBuilder sb = new StringBuilder();
        sb.append('#')
                .append(entity.getId())
                .append(' ')
                .append(formatEntitySignature(entity, inMineshaft))
                .append(" pos=")
                .append(CaptureFormatUtils.formatVec2(entity.position()))
                .append(" age=")
                .append(entity.tickCount);

        if (entity instanceof ArmorStand stand) {
            sb.append(" marker=").append(stand.isMarker()).append(" small=").append(stand.isSmall());
            String rawTexture = MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null);
            String skullHash = CaptureFormatUtils.decodeTextureHash(rawTexture);
            if (skullHash != null) {
                sb.append(" skull=").append(skullHash);
            }
        } else if (entity instanceof LivingEntity living) {
            if (!inMineshaft) {
                sb.append(" hp=").append(String.format("%.0f", living.getHealth()));
            }
            sb.append(" size=")
                    .append(String.format("%.2f", living.getBbWidth()))
                    .append('x')
                    .append(String.format("%.2f", living.getBbHeight()));
        }

        CaptureFormatUtils.appendVehicleAndDisplayDetails(sb, entity, true);
        return sb.toString();
    }

    public static String formatEntitySignature(Entity entity, boolean inMineshaft) {
        StringBuilder sb = new StringBuilder();
        sb.append(EntityType.getKey(entity.getType()).getPath())
                .append(" inv=")
                .append(entity.isInvisible())
                .append(" name='")
                .append(CaptureFormatUtils.extractEntityDisplayName(entity))
                .append('\'');

        if (entity instanceof LivingEntity living) {
            CaptureFormatUtils.appendEquipmentSlots(sb, living, true);
            if (!(entity instanceof ArmorStand)) {
                sb.append(" max=").append(String.format("%.0f", living.getMaxHealth()));
                if (inMineshaft) {
                    sb.append(" hp=").append(String.format("%.0f", living.getHealth()));
                }
            }
        }
        if (entity instanceof ItemEntity itemEntity) {
            sb.append(" item=").append(CaptureFormatUtils.formatItemStack(itemEntity.getItem(), true));
        }
        return sb.toString();
    }

    public static void logInventoryOpened(
            ScreenSyncTracker.NamedEntry inventory,
            BiConsumer<String, String> logLine) {
        int rawCount = inventory.getPrimaryCount();
        int containerLimit = rawCount - 36 > 0 ? rawCount - 36 : rawCount;
        logLine.accept("menu", "'" + inventory.getText() + "' slots=" + rawCount);

        Map<Integer, ItemStack> sorted = kotlin.collections.MapsKt.toSortedMap(inventory.getLookupMap());
        for (Entry<Integer, ItemStack> entry : sorted.entrySet()) {
            int slot = entry.getKey();
            ItemStack stack = entry.getValue();
            if (slot < containerLimit && !stack.isEmpty()) {
                String stackStr = CaptureFormatUtils.formatItemStack(stack, true);
                String hoverName = NebulaChatLogger.formatText(stack.getHoverName());
                String lore = KotlinStringUtils.joinToString(
                        CollectionsKt.take(CaptureFormatUtils.extractFormattedLore(stack), 8), " / ");
                logLine.accept("menu", slot + " " + stackStr + " '" + hoverName + "' lore=" + lore);
            }
        }
    }

    public static void handleInboundPacket(
            Packet<?> packet,
            Player player,
            boolean inMineshaft,
            Map<String, CaptureFormatUtils.OrderedSetHolder> particleBuckets,
            BiConsumer<String, String> logLine,
            BiConsumer<String, String> logDeduped) {
        switch (packet) {
            case ClientboundSetEntityMotionPacket motion when motion.id() == player.getId() ->
                logLine.accept("velocity", CaptureFormatUtils.formatVec4(motion.movement()));
            case ClientboundPlayerPositionPacket tp ->
                logLine.accept(
                        "teleport",
                        "from=" + CaptureFormatUtils.formatVec2(player.position())
                                + " to=" + CaptureFormatUtils.formatVec2(tp.change().position())
                                + " relatives=" + tp.relatives());
            case ClientboundCooldownPacket cd ->
                logLine.accept("cooldown", cd.cooldownGroup() + " " + cd.duration() + "t");
            case ClientboundSetHeldSlotPacket held ->
                logLine.accept("held", "server set slot " + held.slot());
            case ClientboundHurtAnimationPacket hurt when hurt.id() == player.getId() ->
                logLine.accept(
                        "hurt",
                        "yaw=" + String.format("%.1f", hurt.yaw())
                                + " health=" + String.format("%.1f", player.getHealth()));
            case ClientboundAddEntityPacket add -> logProjectileSpawn(add, player, logLine);
            case ClientboundBlockDestructionPacket crack -> {
                if (inMineshaft && WorldUtils.centerOf(crack.getPos()).distanceTo(player.position()) <= BLOCK_TRACK_RADIUS) {
                    logLine.accept(
                            "crack",
                            CaptureFormatUtils.formatEntityById(crack.getId())
                                    + " " + CaptureFormatUtils.formatBlockPos(crack.getPos())
                                    + " progress=" + crack.getProgress());
                }
            }
            case ClientboundSetHealthPacket hp ->
                logDeduped.accept("health", String.format("%.1f", hp.getHealth()));
            case ClientboundEntityEventPacket evt -> logLivingEntityEvent(evt, player, logLine);
            case ClientboundUpdateAttributesPacket attrs when attrs.getEntityId() == player.getId() ->
                logSpeedAttribute(attrs, logDeduped);
            case ClientboundLevelParticlesPacket particles ->
                recordParticleSample(particles, player, particleBuckets);
            case null, default -> {
            }
        }
    }

    private static void logProjectileSpawn(
            ClientboundAddEntityPacket add,
            Player player,
            BiConsumer<String, String> logLine) {
        if (!Objects.equals(add.getType(), EntityTypes.ARROW)
                && !Objects.equals(add.getType(), EntityTypes.WITHER_SKULL)) {
            return;
        }
        Vec3 spawnPos = new Vec3(add.getX(), add.getY(), add.getZ());
        double dist = spawnPos.distanceTo(player.position());
        if (dist <= ENTITY_TRACK_RADIUS) {
            String typePath = EntityType.getKey(add.getType()).getPath();
            String owner = CaptureFormatUtils.formatEntityById(add.getData());
            logLine.accept(
                    "shot",
                    "#" + add.getId() + " " + typePath + " owner=" + owner
                            + " at " + CaptureFormatUtils.formatVec2(spawnPos)
                            + " " + String.format("%.1f", dist));
        }
    }

    private static void logLivingEntityEvent(
            ClientboundEntityEventPacket evt,
            Player player,
            BiConsumer<String, String> logLine) {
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
        logLine.accept("event", CaptureFormatUtils.formatEntityById(living.getId()) + " id=" + evt.getEventId());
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
                        + " held=" + CaptureFormatUtils.formatItemStack(player.getMainHandItem(), true);
            case ServerboundInteractPacket interact -> formatInteractPacket(interact, player);
            case ServerboundUseItemPacket use -> formatUseItemPacket(use, player);
            case ServerboundUseItemOnPacket useOn ->
                "useOn " + CaptureFormatUtils.formatBlockPos(useOn.getHitResult().getBlockPos())
                        + " face=" + useOn.getHitResult().getDirection()
                        + " held=" + CaptureFormatUtils.formatItemStack(player.getItemInHand(useOn.getHand()), true);
            case ServerboundSetCarriedItemPacket slot ->
                "slot " + slot.getSlot()
                        + " item=" + CaptureFormatUtils.formatItemStack(player.getInventory().getItem(slot.getSlot()), true);
            case ServerboundPlayerActionPacket action ->
                "action " + action.getAction()
                        + " pos=" + CaptureFormatUtils.formatBlockPos(action.getPos())
                        + " face=" + action.getDirection();
            case ServerboundContainerClickPacket click -> formatContainerClick(click, player);
            case ServerboundContainerClosePacket close -> "close container " + close.getContainerId();
            case ServerboundChatCommandPacket cmd -> "command /" + cmd.command();
            case null, default -> null;
        };
    }

    private static String formatInteractPacket(ServerboundInteractPacket interact, LocalPlayer player) {
        InteractionHand hand = interact.hand();
        return "interact " + CaptureFormatUtils.formatEntityById(interact.entityId())
                + " hand=" + hand
                + " held=" + CaptureFormatUtils.formatItemStack(player.getMainHandItem(), true)
                + " yaw=" + String.format("%.1f", player.getYRot())
                + " pitch=" + String.format("%.1f", player.getXRot())
                + " ground=" + player.onGround()
                + " sneak=" + player.isShiftKeyDown()
                + " pos=" + CaptureFormatUtils.formatVec2(player.position());
    }

    private static String formatUseItemPacket(ServerboundUseItemPacket use, LocalPlayer player) {
        InteractionHand hand = use.getHand();
        return "use " + hand
                + " held=" + CaptureFormatUtils.formatItemStack(player.getItemInHand(hand), true)
                + " yaw=" + String.format("%.1f", player.getYRot())
                + " pitch=" + String.format("%.1f", player.getXRot())
                + " ground=" + player.onGround()
                + " pos=" + CaptureFormatUtils.formatVec2(player.position());
    }

    private static String formatContainerClick(ServerboundContainerClickPacket click, LocalPlayer player) {
        Slot slot = (Slot) CollectionsKt.getOrNull(player.containerMenu.slots, click.slotNum());
        ItemStack slotStack = slot != null && slot.getItem() != null ? slot.getItem() : ItemStack.EMPTY;
        String after = CaptureFormatUtils.formatItemStack(slotStack, true);
        String carried = CaptureFormatUtils.formatItemStack(player.containerMenu.getCarried(), true);
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        Component title = screen != null ? screen.getTitle() : null;
        String titleText = title != null && title.getString() != null ? title.getString() : "";
        return "click container " + click.containerId()
                + " slot " + click.slotNum()
                + " button " + click.buttonNum()
                + " " + click.containerInput()
                + " after=" + after
                + " carried=" + carried
                + " title='" + titleText + "'";
    }

    public static ArmorStand findNearbyPortalStand(Player player) {
        for (Object item : KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())) {
            if (item instanceof ArmorStand stand && stand.distanceTo(player) < PORTAL_STAND_RADIUS) {
                String cleanName = NebulaRuntime.parseTextSecondary(CaptureFormatUtils.extractEntityDisplayName(stand));
                if (cleanName.contains("Mineshaft Portal") && cleanName.contains(player.getName().getString())) {
                    return stand;
                }
            }
        }
        return null;
    }

    public static void scanEntityDiffs(
            Player player,
            boolean inMineshaft,
            Map<Integer, String> entityCache,
            BiConsumer<String, String> logLine) {
        Set<Integer> seenIds = new HashSet<>();
        for (Object item : KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())) {
            Entity entity = (Entity) item;
            if (entity == player || entity.distanceTo(player) >= ENTITY_TRACK_RADIUS) {
                continue;
            }
            seenIds.add(entity.getId());
            String signature = formatEntitySignature(entity, inMineshaft);
            String previous = entityCache.get(entity.getId());
            if (previous == null) {
                logLine.accept("appear", formatEntityFull(entity, inMineshaft));
            } else if (!Objects.equals(previous, signature)) {
                logLine.accept("update", formatEntityFull(entity, inMineshaft));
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
            logLine.accept("gone", "#" + id + " " + entityCache.remove(id));
        }
    }

    public static List<String> scanTabDiffs(List<String> previousTabLines, BiConsumer<String, String> logLine) {
        List<String> currentLines = new ArrayList<>();
        for (Object item : TabListManager.INSTANCE.getCurrentDisplayComponents()) {
            String formatted = NebulaChatLogger.formatText((Component) item);
            if (!StringsKt.isBlank(NebulaRuntime.parseTextSecondary(formatted))) {
                currentLines.add(formatted);
            }
        }
        if (Objects.equals(currentLines, previousTabLines)) {
            return previousTabLines;
        }
        Set<String> prevSet = CollectionsKt.toSet(previousTabLines);
        Set<String> currSet = CollectionsKt.toSet(currentLines);
        for (String oldLine : previousTabLines) {
            if (!currSet.contains(oldLine)) {
                logLine.accept("tab-", oldLine);
            }
        }
        for (String newLine : currentLines) {
            if (!prevSet.contains(newLine)) {
                logLine.accept("tab+", newLine);
            }
        }
        return currentLines;
    }

    public static void logNearbyLivingPositions(Player player, BiConsumer<String, String> logLine) {
        Sequence filtered = SequencesKt.filter(
                MobHeadTextureUtil.getSequence(),
                (Function1) e -> e instanceof LivingEntity living
                        && living != player
                        && !(living instanceof ArmorStand)
                        && living.distanceTo(player) < ENTITY_TRACK_RADIUS);
        String summary = KotlinReflectBridge.SequencesKt_joinToString$default(
                filtered,
                " | ",
                null,
                null,
                0,
                null,
                (Function1) e -> {
                    LivingEntity l = (LivingEntity) e;
                    return "#" + l.getId()
                            + " " + CaptureFormatUtils.formatVec2(l.position())
                            + " hp=" + String.format("%.0f", l.getHealth());
                },
                30,
                null);
        if (!summary.isEmpty()) {
            logLine.accept("mobs", summary);
        }
    }

    public static boolean tryCaptureShaftSnapshot(
            Player player,
            File capturesDir,
            String sessionLabel,
            long elapsedShaftTicks,
            BiConsumer<String, String> logLine) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        BlockPos pos = player.blockPosition();
        boolean inFixedShaftBounds = pos.getX() >= -220 && pos.getX() < -84 && pos.getZ() >= -220 && pos.getZ() < -134;
        int minX = inFixedShaftBounds ? -220 : pos.getX() - 70;
        int maxX = inFixedShaftBounds ? -85 : pos.getX() + 70;
        int minZ = inFixedShaftBounds ? -220 : pos.getZ() - 70;
        int maxZ = inFixedShaftBounds ? -135 : pos.getZ() + 70;
        int minY = inFixedShaftBounds ? -10 : pos.getY() - 30;
        int maxY = inFixedShaftBounds ? 50 : pos.getY() + 30;

        int[] chunkStats = CaptureFormatUtils.countLoadedChunksInBox(level, minX, maxX, minZ, maxZ);
        if (chunkStats[0] < chunkStats[1] && elapsedShaftTicks < SNAPSHOT_CHUNK_TIMEOUT_TICKS) {
            return false;
        }

        recordAndWriteShaftVolume(
                level, pos, capturesDir, sessionLabel, minX, minY, minZ, maxX, maxY, maxZ, chunkStats, logLine);
        return true;
    }

    private static void recordAndWriteShaftVolume(
            ClientLevel level,
            BlockPos entryPos,
            File capturesDir,
            String sessionLabel,
            int minX,
            int minY,
            int minZ,
            int maxX,
            int maxY,
            int maxZ,
            int[] chunkStats,
            BiConsumer<String, String> logLine) {
        Map<BlockState, Integer> statePalette = new LinkedHashMap<>();
        Map<String, Integer> blockCounts = new HashMap<>();
        short[] indices = new short[(maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1)];
        MutableBlockPos cursor = new MutableBlockPos();
        int idx = 0;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockState state = level.getBlockState(cursor.set(x, y, z));
                    int paletteId = statePalette.computeIfAbsent(state, k -> statePalette.size());
                    indices[idx++] = (short) paletteId;
                    blockCounts.merge(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath(), 1, Integer::sum);
                }
            }
        }

        String shaftCode = resolveShaftRoomCode();
        File outFile = FilesKt.resolve(capturesDir, sessionLabel + "-" + shaftCode + ".blocks.gz");
        List<String> paletteStrings = new ArrayList<>(statePalette.size());
        for (BlockState state : statePalette.keySet()) {
            paletteStrings.add(state.toString());
        }

        logLine.accept(
                "snapshot",
                "file=" + outFile.getName()
                        + " code=" + shaftCode
                        + " entry=" + CaptureFormatUtils.formatBlockPos(entryPos)
                        + " box=" + minX + "," + minY + "," + minZ + ".." + maxX + "," + maxY + "," + maxZ
                        + " chunks=" + chunkStats[0] + "/" + chunkStats[1]
                        + " palette=" + paletteStrings.size());

        List<Entry<String, Integer>> sortedCounts = new ArrayList<>(blockCounts.entrySet());
        sortedCounts.sort(Comparator.comparingInt((Entry<String, Integer> e) -> e.getValue()).reversed());
        for (Entry<String, Integer> entry : sortedCounts) {
            logLine.accept("blocks", entry.getValue() + " " + entry.getKey());
        }

        int[] bounds = new int[]{minX, minY, minZ, maxX, maxY, maxZ};
        KotlinReflectBridge.ThreadsKt_thread$default(
                false,
                true,
                null,
                "MineshaftCapture",
                0,
                (Function0) () -> {
                    Throwable err = CaptureFormatUtils.writeBlockSnapshotGzip(
                            outFile, "NBSHAFT1", bounds, paletteStrings, indices);
                    if (err != null) {
                        logLine.accept("snapshot", "write failed " + err);
                    }
                    return Unit.INSTANCE;
                },
                21,
                null);
    }

    private static String resolveShaftRoomCode() {
        String firstLine = (String) CollectionsKt.firstOrNull(TabListStateTracker.INSTANCE.getSecondaryItems());
        if (firstLine == null) {
            return "unknown";
        }
        MatchResult match = KotlinStringUtils.regexFind(SHAFT_CODE_REGEX, firstLine);
        if (match == null || match.getGroupValues() == null) {
            return "unknown";
        }
        String code = (String) match.getGroupValues().get(1);
        return code != null ? code : "unknown";
    }
}
