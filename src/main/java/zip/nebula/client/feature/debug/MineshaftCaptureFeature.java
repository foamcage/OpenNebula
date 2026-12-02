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
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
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
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.LocationPacketEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.SoundPlayEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.debug.capture.CaptureFormatUtils;
import zip.nebula.client.feature.debug.capture.MineshaftCaptureInspector;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;


public final class MineshaftCaptureFeature implements FeatureBase {

    public static final MineshaftCaptureFeature INSTANCE = new MineshaftCaptureFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(MineshaftCaptureFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(
                MineshaftCaptureFeature.class, "mark", "getMark()Lzip/nebula/client/config/setting/Keybind;", 0)
    };
    public static final SettingCategory mineshaftCaptureCategory = ConfigManager.getOrCreateCategoryWithDefaults(
            DebugModule.INSTANCE.getConfigManager(), "Mineshaft Capture", null, 2, null);
    public static final Role role = Role.NoPermDev;
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            false,
            "Enable Mineshaft Capture",
            "Writes every Glacite Mineshaft visit to its own file in mineshaft_captures, from the portal spawn to a minute after you leave: chat, titles, sidebar and tab with colors, corpses, mobs and every armor stand, menus, effects, your clicks and packets, sounds, block changes and a block snapshot of the whole shaft.",
            null,
            null,
            24,
            null);
    public static final KeybindSetting markMomentSetting = FeatureBase.keybindSettingWithDefaults(
            INSTANCE,
            InputConstants.UNKNOWN,
            "Mark Moment",
            "Writes a numbered mark into the capture, so a moment can be found later.",
            (Function1) boolVal -> MineshaftCaptureFeature.resolveMark(((Boolean) boolVal).booleanValue()),
            null,
            null,
            48,
            null);
    public static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    public static final DateTimeFormatter yyyyMMdd = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private static final int WRITER_BUFFER_SIZE = 8192;
    private static final long LINGER_AFTER_EXIT_TICKS = 1200L;
    private static final long SNAPSHOT_DELAY_TICKS = 60L;
    private static final double BLOCK_EVENT_RADIUS = 48.0;
    private static final double SOUND_EVENT_RADIUS = 32.0;

    public static BufferedWriter bufferedWriter;
    public static String label = "";
    public static long timestamp;
    public static long timestampPrimary = -1L;
    public static long timestampSecondary = -1L;
    public static boolean enabled;
    public static int tickCounter;
    public static List<String> items = CollectionsKt.emptyList();
    public static final HashMap<Integer, String> cacheMap = new HashMap<>();
    public static final HashMap<String, String> cacheMapPrimary = new HashMap<>();
    public static final LinkedHashMap<String, CaptureFormatUtils.OrderedSetHolder> orderedMap = new LinkedHashMap<>();
    public static final LinkedHashMap<String, CaptureFormatUtils.OrderedSetHolder> orderedMapPrimary =
            new LinkedHashMap<>();
    public static final Function2 function = (str, str2) -> resolveDebug((String) str, (String) str2);

    private MineshaftCaptureFeature() {
    }

    public boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mineshaftCaptureCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    private boolean isInMineshaft() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT;
    }

    private boolean isInDwarvenMines() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES;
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
        this.updatePortalOrShaftLifecycle(player);
        if (bufferedWriter == null) {
            return;
        }
        if (timestamp > timestampPrimary) {
            this.closeCaptureSession();
            return;
        }
        this.runPeriodicTickCaptures(player);
    }

    private void updatePortalOrShaftLifecycle(LocalPlayer player) {
        if (this.isInMineshaft()) {
            if (bufferedWriter == null) {
                this.openCaptureSession("in shaft");
            }
            if (timestampSecondary < 0L) {
                timestampSecondary = timestamp;
            }
            timestampPrimary = timestamp + LINGER_AFTER_EXIT_TICKS;
            return;
        }
        timestampSecondary = -1L;
        if (this.isInDwarvenMines() && bufferedWriter == null && timestamp % 10L == 0L) {
            ArmorStand portalStand = MineshaftCaptureInspector.findNearbyPortalStand(player);
            if (portalStand != null) {
                this.openCaptureSession(
                        "portal stand " + MineshaftCaptureInspector.formatEntityFull(portalStand, false));
            }
        }
    }

    private void runPeriodicTickCaptures(LocalPlayer player) {
        boolean inShaft = this.isInMineshaft();
        if (timestamp % (inShaft ? 10L : 40L) == 0L) {
            this.logSelfState(player);
        }
        if (timestamp % 5L == 0L) {
            MineshaftCaptureInspector.scanEntityDiffs(player, inShaft, cacheMap, this::writeRawLine);
        }
        if (timestamp % 10L == 0L) {
            items = MineshaftCaptureInspector.scanTabDiffs(items, this::writeRawLine);
        }
        if (timestamp % 20L == 0L) {
            this.logHotbarAndFooter(player);
        }
        if (timestamp % 40L == 0L) {
            MineshaftCaptureInspector.logNearbyLivingPositions(player, this::writeRawLine);
        }
        if (timestamp % 100L == 0L) {
            this.flushSoundAndParticleBuckets();
        }
        if (inShaft && !enabled && timestamp - timestampSecondary >= SNAPSHOT_DELAY_TICKS) {
            if (MineshaftCaptureInspector.tryCaptureShaftSnapshot(
                    player,
                    this.resolveMineshaftCapturesDir(),
                    label,
                    timestamp - timestampSecondary,
                    this::writeRawLine)) {
                enabled = true;
            }
        }
        this.flushWriter();
    }

    private void logSelfState(Player player) {
        String line = "pos=" + CaptureFormatUtils.formatVec2(player.position())
                + " yaw=" + String.format("%.1f", player.getYRot())
                + " pitch=" + String.format("%.1f", player.getXRot())
                + " ground=" + player.onGround()
                + " sprint=" + player.isSprinting()
                + " sneak=" + player.isShiftKeyDown()
                + " speed=" + String.format("%.4f", player.getAttributeValue(Attributes.MOVEMENT_SPEED))
                + " v=" + CaptureFormatUtils.formatVec2(player.getDeltaMovement())
                + " held=" + CaptureFormatUtils.formatItemStack(player.getMainHandItem(), true);
        this.writeRawLine("self", line);
    }

    private void logHotbarAndFooter(Player player) {
        this.writeDedupedLine("hotbar", CaptureFormatUtils.formatHotbarSummary(player, true));
        this.writeDedupedLine("armor", CaptureFormatUtils.formatArmorSummary(player, true));
        this.writeDedupedLine("effects", CaptureFormatUtils.formatActiveEffects(player));
        Component footer = TabListManager.INSTANCE.getCurrentFooter();
        String footerStr = footer != null ? NebulaChatLogger.formatText(footer) : null;
        this.writeDedupedLine("footer", footerStr != null ? footerStr.replace("\n", " | ") : "-");
        this.writeDedupedLine("date", SkyBlockProfileTracker.INSTANCE.getPENDING_TEXT());
        this.logSidebarDeduped();
    }

    private void logSidebarDeduped() {
        String summary = CaptureFormatUtils.formatSidebarSummary();
        if (summary != null) {
            this.writeDedupedLine("sidebar", summary);
        }
    }

    @Subscribe
    public final void onLocationPacketEvent(LocationPacketEvent event) {
        if (bufferedWriter != null) {
            this.writeRawLine("location", event.getPacket().toString());
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || bufferedWriter == null) {
            return;
        }
        if (WorldUtils.centerOf(changed.getPos()).distanceTo(player.position()) <= BLOCK_EVENT_RADIUS) {
            this.writeRawLine(
                    "block",
                    CaptureFormatUtils.formatBlockPos(changed.getPos())
                            + " " + CaptureFormatUtils.formatBlockState(changed.getOldState())
                            + " -> " + CaptureFormatUtils.formatBlockState(changed.getNewState()));
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened event) {
        if (bufferedWriter != null) {
            MineshaftCaptureInspector.logInventoryOpened(event.getInventory(), this::writeRawLine);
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
    public final void onResumed(MacroLifecycleEvent.Resumed resumed) {
        if (bufferedWriter != null) {
            this.writeRawLine("macro", "started " + resumed.getMacro().getMacroName());
        }
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (bufferedWriter != null) {
            this.writeRawLine(
                    "macro",
                    "stopped " + stopped.getMacro().getMacroName() + " reason=" + stopped.getStopReason());
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (bufferedWriter == null || player == null) {
            return;
        }
        boolean inShaft = this.isInMineshaft();
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundBundlePacket bundle) {
            for (Packet<?> sub : bundle.subPackets()) {
                MineshaftCaptureInspector.handleInboundPacket(
                        sub, player, inShaft, orderedMapPrimary, this::writeRawLine, this::writeDedupedLine);
            }
        } else {
            MineshaftCaptureInspector.handleInboundPacket(
                    packet, player, inShaft, orderedMapPrimary, this::writeRawLine, this::writeDedupedLine);
        }
    }

    @Subscribe(priority = 6000)
    public final void onReceive(ChatEvent.Receive receive) {
        if (!this.getEnabled()) {
            return;
        }
        if (bufferedWriter == null
                && this.isInDwarvenMines()
                && NebulaRuntime.parseTextSecondary(receive.getMessage().getString())
                        .startsWith("WOW! You found a Glacite Mineshaft portal!")) {
            this.openCaptureSession("chat");
        }
        if (bufferedWriter != null) {
            this.writeRawLine("chat", NebulaChatLogger.formatText(receive.getMessage()));
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem event) {
        if (bufferedWriter != null) {
            String suffix = event.isCancelled() ? " CANCELLED" : "";
            this.writeRawLine("click", "right " + CaptureFormatUtils.formatHitResult(event.getHitResult(), true) + suffix);
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onStartAttack(ClickInteractionEvent.StartAttack event) {
        if (bufferedWriter != null) {
            String suffix = event.isCancelled() ? " CANCELLED" : "";
            this.writeRawLine("click", "left " + CaptureFormatUtils.formatHitResult(event.getHitResult(), true) + suffix);
        }
    }

    @Subscribe
    public final void onChatSend(ChatEvent.ChatSend chatSend) {
        if (bufferedWriter != null) {
            this.writeRawLine("command", chatSend.getMessage());
        }
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent event) {
        if (bufferedWriter != null) {
            this.logSidebarDeduped();
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onSend(PacketEvent.Send send) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (bufferedWriter == null || player == null) {
            return;
        }
        String formatted = MineshaftCaptureInspector.formatOutboundPacket(send.getPacket(), player);
        if (formatted != null) {
            this.writeRawLine("send", formatted + (send.isCancelled() ? " CANCELLED" : ""));
        }
    }

    @Subscribe
    public final void onSoundPlayEvent(SoundPlayEvent event) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || bufferedWriter == null) {
            return;
        }
        Vec3 soundPos = new Vec3(event.getSound().getX(), event.getSound().getY(), event.getSound().getZ());
        if (soundPos.distanceTo(player.position()) > SOUND_EVENT_RADIUS) {
            return;
        }
        Identifier id = event.getSound().getIdentifier();
        String key = id + " v=" + String.format("%.2f", event.getVolume())
                + " p=" + String.format("%.3f", event.getPitch());
        orderedMap.computeIfAbsent(key, k -> new CaptureFormatUtils.OrderedSetHolder()).applyVec(soundPos);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        if (bufferedWriter != null) {
            this.writeRawLine("world", event.getWorld() == null ? "disconnected" : "changed");
            timestampPrimary = Math.max(timestampPrimary, timestamp + LINGER_AFTER_EXIT_TICKS);
            cacheMap.clear();
            items = CollectionsKt.emptyList();
            this.flushSoundAndParticleBuckets();
            this.flushWriter();
        }
    }

    public static Unit resolveMark(boolean pressed) {
        if (pressed && bufferedWriter != null) {
            tickCounter++;
            INSTANCE.writeRawLine("mark", "#" + tickCounter);
            NebulaChatLogger.processText("Mineshaft Capture", "Mark #" + tickCounter);
        }
        return Unit.INSTANCE;
    }

    public static Unit resolveDebug(String source, String msg) {
        INSTANCE.writeRawLine("debug", source + ": " + msg);
        return Unit.INSTANCE;
    }

    private File resolveMineshaftCapturesDir() {
        File dir = FilesKt.resolveSibling(DebugLogStore.INSTANCE.getDebugLogs(), "mineshaft_captures");
        dir.mkdirs();
        return dir;
    }

    private void flushSoundAndParticleBuckets() {
        for (Entry<String, CaptureFormatUtils.OrderedSetHolder> entry : orderedMap.entrySet()) {
            this.writeRawLine("sound", entry.getKey() + " " + entry.getValue());
        }
        for (Entry<String, CaptureFormatUtils.OrderedSetHolder> entry : orderedMapPrimary.entrySet()) {
            this.writeRawLine("particle", entry.getKey() + " " + entry.getValue());
        }
        orderedMap.clear();
        orderedMapPrimary.clear();
    }

    private synchronized void openCaptureSession(String triggerReason) {
        try {
            label = "shaft-" + LocalDateTime.now().format(yyyyMMdd);
            File file = FilesKt.resolve(this.resolveMineshaftCapturesDir(), label + ".log");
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
                            + " server=" + SkyBlockProfileTracker.INSTANCE.getTEXT()
                            + " mode=" + SkyBlockProfileTracker.INSTANCE.getFALLBACK_TEXT());
            NebulaChatLogger.processText("Mineshaft Capture", "Capturing to " + file.getAbsolutePath());
        } catch (IOException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to open mineshaft capture log", ex);
        }
    }

    private void writeDedupedLine(String category, String payload) {
        if (bufferedWriter != null && !Objects.equals(cacheMapPrimary.get(category), payload)) {
            cacheMapPrimary.put(category, payload);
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
            NebulaClient.INSTANCE.getLOGGER().debug("Failed flushing mineshaft capture writer", ex);
        }
    }

    private synchronized void closeCaptureSession() {
        if (bufferedWriter == null) {
            return;
        }
        BufferedWriter writer = bufferedWriter;
        this.flushSoundAndParticleBuckets();
        this.writeRawLine("end", "marks=" + tickCounter);
        bufferedWriter = null;
        if (DebugLogStore.INSTANCE.getComposableContent() == function) {
            DebugLogStore.INSTANCE.setComposableContent(null);
        }
        try {
            writer.close();
        } catch (IOException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed closing mineshaft capture writer", ex);
        }
        cacheMap.clear();
        cacheMapPrimary.clear();
        items = CollectionsKt.emptyList();
        timestampPrimary = -1L;
        NebulaChatLogger.processText("Mineshaft Capture", "Capture saved.");
    }
}
