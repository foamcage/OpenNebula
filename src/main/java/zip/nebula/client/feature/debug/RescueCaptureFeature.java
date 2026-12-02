package zip.nebula.client.feature.debug;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.SoundPlayEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.debug.capture.CaptureFormatUtils;
import zip.nebula.client.feature.debug.capture.RescueCaptureInspector;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;


public final class RescueCaptureFeature implements FeatureBase {

    public static final RescueCaptureFeature INSTANCE = new RescueCaptureFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(RescueCaptureFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(
                RescueCaptureFeature.class, "mark", "getMark()Lzip/nebula/client/config/setting/Keybind;", 0)
    };
    public static final SettingCategory rescueCaptureCategory = ConfigManager.getOrCreateCategoryWithDefaults(
            DebugModule.INSTANCE.getConfigManager(), "Rescue Capture", null, 2, null);
    public static final Role role = Role.NoPermDev;
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            false,
            "Enable Rescue Capture",
            "Writes every Rescue Mission to its own file in rescue_captures, from the Rescue Recruiter to a minute after you leave The Bastion or the Cathedral: you and every mob tick by tick, name tags, chat, titles, sidebar, sounds, particles, block changes and a block snapshot of the place.",
            null,
            null,
            24,
            null);
    public static final KeybindSetting markMomentSetting = FeatureBase.keybindSettingWithDefaults(
            INSTANCE,
            InputConstants.UNKNOWN,
            "Mark Moment",
            "Writes a numbered mark into the capture, so a moment can be found later.",
            (Function1) boolVal -> RescueCaptureFeature.resolveMark(((Boolean) boolVal).booleanValue()),
            null,
            null,
            48,
            null);
    public static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    public static final DateTimeFormatter yyyyMMdd = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    public static final List<String> items = CollectionsKt.listOf(new String[]{"Bastion", "Cathedral"});
    public static final List<String> itemsPrimary = CollectionsKt.listOf(
            new String[]{"[NPC] Rescue Recruiter:", "[NPC] Undercover Agent:"});

    private static final int WRITER_BUFFER_SIZE = 8192;
    private static final long LINGER_AFTER_EXIT_TICKS = 1200L;
    private static final long SNAPSHOT_DELAY_TICKS = 60L;
    private static final double EVENT_RADIUS = 48.0;

    public static BufferedWriter bufferedWriter;
    public static String label = "";
    public static long timestamp;
    public static long timestampPrimary = -1L;
    public static long timestampSecondary = -1L;
    public static boolean enabled;
    public static int tickCounter;
    public static final HashMap<Integer, String> cacheMap = new HashMap<>();
    public static final HashMap<Integer, String> cacheMapPrimary = new HashMap<>();
    public static final HashMap<String, String> cacheMapSecondary = new HashMap<>();
    public static final LinkedHashMap<String, CaptureFormatUtils.OrderedSetHolder> orderedMap = new LinkedHashMap<>();
    public static final Function2 function = (str, str2) -> resolveDebug((String) str, (String) str2);

    private RescueCaptureFeature() {
    }

    public boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return rescueCaptureCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    private boolean isInRescueArea() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
            return false;
        }
        String areaText = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        for (String target : items) {
            if (areaText.contains(target)) {
                return true;
            }
        }
        return false;
    }

    @Subscribe(priority = 6000)
    public final void onStart(ClientTickEvent.Start start) {
        timestamp++;
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (!this.getEnabled()) {
            this.closeCaptureSession();
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        this.updateRescueZoneLifecycle();
        if (bufferedWriter == null) {
            return;
        }
        if (timestamp > timestampPrimary) {
            this.closeCaptureSession();
            return;
        }
        this.runPeriodicTickCaptures(player);
    }

    private void updateRescueZoneLifecycle() {
        if (this.isInRescueArea()) {
            if (bufferedWriter == null) {
                this.openCaptureSession("in " + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
            }
            if (timestampSecondary < 0L) {
                timestampSecondary = timestamp;
            }
            timestampPrimary = timestamp + LINGER_AFTER_EXIT_TICKS;
        } else {
            timestampSecondary = -1L;
        }
    }

    private void runPeriodicTickCaptures(LocalPlayer player) {
        this.logSelfState(player);
        RescueCaptureInspector.scanLivingMovements(player, timestamp, cacheMapPrimary, this::writeRawLine);
        this.writeDedupedLine("area", SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
        if (timestamp % 2L == 0L) {
            RescueCaptureInspector.scanEntityDiffs(player, cacheMap, cacheMapPrimary, this::writeRawLine);
        }
        if (timestamp % 20L == 0L) {
            this.logHotbarAndSidebar(player);
            this.flushParticleBuckets();
        }
        if (this.isInRescueArea() && !enabled && timestamp - timestampSecondary >= SNAPSHOT_DELAY_TICKS) {
            if (RescueCaptureInspector.tryCaptureRescueSnapshot(
                    player,
                    this.resolveRescueCapturesDir(),
                    label,
                    timestamp - timestampSecondary,
                    this::writeRawLine)) {
                enabled = true;
            }
        }
        this.flushWriter();
    }

    private void logSelfState(Player player) {
        String line = "pos=" + CaptureFormatUtils.formatVec4(player.position())
                + " yaw=" + String.format("%.1f", player.getYRot())
                + " pitch=" + String.format("%.1f", player.getXRot())
                + " ground=" + player.onGround()
                + " sprint=" + player.isSprinting()
                + " sneak=" + player.isShiftKeyDown()
                + " v=" + CaptureFormatUtils.formatVec4(player.getDeltaMovement())
                + " held=" + CaptureFormatUtils.formatItemStack(player.getMainHandItem(), false);
        this.writeDedupedLine("self", line);
    }

    private void logHotbarAndSidebar(Player player) {
        this.writeDedupedLine("hotbar", CaptureFormatUtils.formatHotbarSummary(player, false));
        this.writeDedupedLine("effects", CaptureFormatUtils.formatActiveEffects(player));
        this.writeDedupedLine("walkspeed", String.format("%.4f", player.getAttributeValue(Attributes.MOVEMENT_SPEED)));
        this.logSidebarDeduped();
    }

    private void logSidebarDeduped() {
        String summary = CaptureFormatUtils.formatSidebarSummary();
        if (summary != null) {
            this.writeDedupedLine("sidebar", summary);
        }
    }

    @Subscribe
    public final void onTitle(OverlayTitleEvent.Title title) {
        if (bufferedWriter != null) {
            this.writeRawLine("title", NebulaChatLogger.formatText(title.getText()));
        }
    }

    @Subscribe
    public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        if (bufferedWriter != null) {
            this.writeRawLine("subtitle", NebulaChatLogger.formatText(subTitle.getText()));
        }
    }

    @Subscribe
    public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
        if (bufferedWriter != null) {
            this.writeDedupedLine("actionbar", NebulaChatLogger.formatText(actionBarTitle.getText()));
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || bufferedWriter == null) {
            return;
        }
        if (WorldUtils.centerOf(changed.getPos()).distanceTo(player.position()) <= EVENT_RADIUS) {
            this.writeRawLine(
                    "block",
                    CaptureFormatUtils.formatBlockPos(changed.getPos())
                            + " " + CaptureFormatUtils.formatBlockState(changed.getOldState())
                            + " -> " + CaptureFormatUtils.formatBlockState(changed.getNewState()));
        }
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent event) {
        if (bufferedWriter != null) {
            this.logSidebarDeduped();
        }
    }

    @Subscribe(priority = 6000)
    public final void onReceive(ChatEvent.Receive receive) {
        if (!this.getEnabled()) {
            return;
        }
        String clean = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (bufferedWriter == null
                && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE
                && matchesNpcStartPrefix(clean)) {
            this.openCaptureSession("chat");
        }
        if (bufferedWriter != null) {
            this.writeRawLine("chat", NebulaChatLogger.formatText(receive.getMessage()));
        }
    }

    private static boolean matchesNpcStartPrefix(String cleanMessage) {
        for (String prefix : itemsPrimary) {
            if (cleanMessage.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        if (bufferedWriter != null) {
            this.writeRawLine("world", event.getWorld() == null ? "disconnected" : "changed");
            cacheMap.clear();
            cacheMapPrimary.clear();
        }
    }

    @Subscribe
    public final void onSoundPlayEvent(SoundPlayEvent event) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || bufferedWriter == null) {
            return;
        }
        Vec3 soundPos = new Vec3(event.getSound().getX(), event.getSound().getY(), event.getSound().getZ());
        if (soundPos.distanceTo(player.position()) > EVENT_RADIUS) {
            return;
        }
        Identifier id = event.getSound().getIdentifier();
        this.writeRawLine(
                "sound",
                id + " v=" + String.format("%.2f", event.getVolume())
                        + " p=" + String.format("%.3f", event.getPitch())
                        + " at " + CaptureFormatUtils.formatVec2(soundPos));
    }

    @Subscribe
    public final void onChatSend(ChatEvent.ChatSend chatSend) {
        if (bufferedWriter != null) {
            this.writeRawLine("command", chatSend.getMessage());
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onSend(PacketEvent.Send send) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (bufferedWriter == null || player == null) {
            return;
        }
        String formatted = RescueCaptureInspector.formatOutboundPacket(send.getPacket(), player);
        if (formatted != null) {
            this.writeRawLine("send", formatted + (send.isCancelled() ? " CANCELLED" : ""));
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened event) {
        if (bufferedWriter != null) {
            this.writeRawLine(
                    "menu",
                    "'" + event.getInventory().getText() + "' slots=" + event.getInventory().getPrimaryCount());
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (bufferedWriter == null || player == null) {
            return;
        }
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundBundlePacket bundle) {
            for (Packet<?> sub : bundle.subPackets()) {
                RescueCaptureInspector.handleInboundPacket(
                        sub, player, orderedMap, this::writeRawLine, this::writeDedupedLine);
            }
        } else {
            RescueCaptureInspector.handleInboundPacket(
                    packet, player, orderedMap, this::writeRawLine, this::writeDedupedLine);
        }
    }

    public static Unit resolveMark(boolean pressed) {
        if (pressed && bufferedWriter != null) {
            tickCounter++;
            INSTANCE.writeRawLine("mark", "#" + tickCounter);
            NebulaChatLogger.processText("Rescue Capture", "Mark #" + tickCounter);
        }
        return Unit.INSTANCE;
    }

    public static Unit resolveDebug(String source, String msg) {
        INSTANCE.writeRawLine("debug", source + ": " + msg);
        return Unit.INSTANCE;
    }

    private File resolveRescueCapturesDir() {
        File dir = FilesKt.resolveSibling(DebugLogStore.INSTANCE.getDebugLogs(), "rescue_captures");
        dir.mkdirs();
        return dir;
    }

    private void flushParticleBuckets() {
        for (Entry<String, CaptureFormatUtils.OrderedSetHolder> entry : orderedMap.entrySet()) {
            this.writeRawLine("particle", entry.getKey() + " " + entry.getValue());
        }
        orderedMap.clear();
    }

    private synchronized void openCaptureSession(String triggerReason) {
        try {
            label = "rescue-" + LocalDateTime.now().format(yyyyMMdd);
            File file = FilesKt.resolve(this.resolveRescueCapturesDir(), label + ".log");
            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(file), Charsets.UTF_8), WRITER_BUFFER_SIZE);
            bufferedWriter = writer;
            timestampPrimary = timestamp + LINGER_AFTER_EXIT_TICKS;
            enabled = false;
            tickCounter = 0;
            DebugLogStore.INSTANCE.setComposableContent(function);
            ShutdownHookManager.INSTANCE.registerShutdownHook(new CaptureFormatUtils.CloseWriterHookTask(writer, null));
            this.writeRawLine(
                    "start",
                    triggerReason
                            + " location=" + SkyBlockProfileTracker.INSTANCE.getEntry()
                            + " area=" + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT()
                            + " server=" + SkyBlockProfileTracker.INSTANCE.getTEXT()
                            + " mode=" + SkyBlockProfileTracker.INSTANCE.getFALLBACK_TEXT());
            NebulaChatLogger.processText("Rescue Capture", "Capturing to " + file.getAbsolutePath());
        } catch (IOException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to open rescue capture log", ex);
        }
    }

    private void writeDedupedLine(String category, String payload) {
        if (bufferedWriter != null && !Objects.equals(cacheMapSecondary.get(category), payload)) {
            cacheMapSecondary.put(category, payload);
            this.writeRawLine(category, payload);
        }
    }

    private synchronized void writeRawLine(String category, String payload) {
        try {
            if (bufferedWriter != null) {
                bufferedWriter.write(
                        LocalTime.now().format(dateTimeFormatter)
                                + "\t" + timestamp
                                + "\t" + category
                                + "\t" + payload.replace("\n", "\\n"));
                bufferedWriter.newLine();
            }
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private synchronized void flushWriter() {
        try {
            if (bufferedWriter != null) {
                bufferedWriter.flush();
            }
        } catch (IOException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed flushing rescue capture writer", ex);
        }
    }

    private synchronized void closeCaptureSession() {
        if (bufferedWriter == null) {
            return;
        }
        BufferedWriter writer = bufferedWriter;
        this.flushParticleBuckets();
        this.writeRawLine("end", "marks=" + tickCounter);
        bufferedWriter = null;
        if (DebugLogStore.INSTANCE.getComposableContent() == function) {
            DebugLogStore.INSTANCE.setComposableContent(null);
        }
        try {
            writer.close();
        } catch (IOException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed closing rescue capture writer", ex);
        }
        cacheMap.clear();
        cacheMapPrimary.clear();
        cacheMapSecondary.clear();
        timestampPrimary = -1L;
        NebulaChatLogger.processText("Rescue Capture", "Capture saved.");
    }
}
