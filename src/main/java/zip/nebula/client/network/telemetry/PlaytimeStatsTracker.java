package zip.nebula.client.network.telemetry;

import java.util.Map;
import java.util.Optional;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.text.Regex;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.HelloPacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.network.dto.telemetry.AccountStatistics;
import zip.nebula.client.network.dto.telemetry.ProfileStatistics;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyStore;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class PlaytimeStatsTracker {
    public static final PlaytimeStatsTracker INSTANCE = new PlaytimeStatsTracker();
    public static final Regex PATTERN = PlaytimeChatParser.PLAYTIME_LINE_PATTERN;
    public static final Regex ALT_PATTERN = PlaytimeChatParser.SKYBLOCK_LEVEL_PATTERN;

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        if (!(packet instanceof ClientboundSetExperiencePacket expPacket)) {
            return;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isActive()
            || SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            || PlaytimeSessionStore.accountStats.getNetworkLevel() != null) {
            return;
        }
        if (expPacket.getExperienceLevel() > 0 || PlaytimeSessionStore.tickCount >= 20) {
            PlaytimeSessionStore.updateNetworkLevel(expPacket.getExperienceLevel());
        }
    }

    public final boolean shouldText(Screen screen) {
        return PlaytimeChatParser.shouldSuppressPlaytimeScreen(screen, PlaytimeSessionStore.pendingPlaytimeProfileId);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        PlaytimeSessionStore.recordTickPlaytime();
        if (!SkyBlockProfileTracker.INSTANCE.isActive()) {
            return;
        }

        PlaytimeSessionStore.tickCount++;
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            && PlaytimeSessionStore.accountStats.getNetworkLevel() == null
            && PlaytimeSessionStore.tickCount >= 20) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                PlaytimeSessionStore.updateNetworkLevel(player.experienceLevel);
            }
        }

        if (PlaytimeSessionStore.tickCount % 20 == 0) {
            String activeProfileId = resolveSecondaryActiveProfileId();
            PlaytimeChatParser.syncTabListMetadata(activeProfileId);
            if (activeProfileId != null) {
                PlaytimeSessionStore.syncSkillSnapshots(activeProfileId);
                PlaytimeChatParser.syncTabListGameMode(activeProfileId);
            }
        }
    }

    public final AccountStatistics getEntry() {
        return PlaytimeSessionStore.toAccountStatisticsDto();
    }

    public static final Optional extractOptional(String str, ObjectRef objectRef, Style style, String str2) {
        return PlaytimeChatParser.extractMatchingColor(str, objectRef, style, str2);
    }

    public final void updateText(String profileId, String collectionName, int amount, String sourceLabel) {
        PlaytimeSessionStore.recordCollectionGain(profileId, collectionName, amount, sourceLabel);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.isActive()) {
            PlaytimeChatParser.handleChatMessage(receive.getMessage().getString());
        }
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (SkyBlockProfileTracker.INSTANCE.isActive() && tabListUpdateEvent.isState()) {
            PlaytimeChatParser.syncTabListMetadata(resolveSecondaryActiveProfileId());
        }
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        if (PlaytimeChatParser.isDetailedPlaytimeInventory(inventoryClosed.getOldInventory().getText())) {
            PlaytimeSessionStore.pendingPlaytimeProfileId = null;
        }
    }

    @Subscribe
    public final void onHelloPacketEvent(HelloPacketEvent helloPacketEvent) {
        ProxyEntry proxyEntry = ProxyStore.INSTANCE.getProxyEntry();
        String remoteAddress = PlaytimeChatParser.resolveRemoteSocketAddress();
        String serverAddress = HypixelServerDetector.INSTANCE.getText();
        PlaytimeSessionStore.resetForNewConnection(serverAddress, remoteAddress, proxyEntry);
    }

    public final Map<String, ProfileStatistics> getEntries() {
        return PlaytimeSessionStore.toProfileStatisticsDtoMap();
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        PlaytimeChatParser.handlePlaytimeInventoryOpened(inventoryOpened);
    }

    private static String resolveSecondaryActiveProfileId() {
        String extended = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && !extended.isEmpty()) {
            return extended;
        }
        return null;
    }
}
