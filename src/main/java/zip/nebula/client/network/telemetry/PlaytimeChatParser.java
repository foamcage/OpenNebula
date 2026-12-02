package zip.nebula.client.network.telemetry;

import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.mixins.network.MixinClientCommonPacketListenerImpl;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class PlaytimeChatParser {
    static final String DETAILED_PLAYTIME_TITLE = "Detailed /playtime";
    static final Regex PLAYTIME_LINE_PATTERN = new Regex(
        "^([\\d,.]+) (second|minute|hour|day)s? on (.+)$",
        RegexOption.IGNORE_CASE
    );
    static final Regex SKYBLOCK_LEVEL_PATTERN = new Regex("\\[(\\d+)]");

    private PlaytimeChatParser() {
    }

    static boolean shouldSuppressPlaytimeScreen(Screen screen, String pendingProfileId) {
        if (pendingProfileId == null || screen == null) {
            return false;
        }
        Component title = screen.getTitle();
        if (title == null) {
            return false;
        }
        String rawTitle = title.getString();
        if (rawTitle == null) {
            return false;
        }
        return Objects.equals(NebulaRuntime.parseTextSecondary(rawTitle), DETAILED_PLAYTIME_TITLE);
    }

    static boolean isDetailedPlaytimeInventory(String rawInventoryTitle) {
        return Objects.equals(NebulaRuntime.parseTextSecondary(rawInventoryTitle), DETAILED_PLAYTIME_TITLE);
    }

    static void handleChatMessage(String rawMessage) {
        String clean = NebulaRuntime.parseTextSecondary(rawMessage);
        if (clean.startsWith("Switching to profile")) {
            PlaytimeSessionStore.pendingPlaytimeProfileId = null;
            SkillXpTracker.INSTANCE.resetState();
            return;
        }
        if (!clean.startsWith("Profile ID: ")) {
            return;
        }
        String profileId = StringsKt.trim(StringsKt.removePrefix(clean, "Profile ID: ")).toString();
        if (profileId.isEmpty()) {
            return;
        }

        PlaytimeSessionStore.logStatUpdate("profile ID = " + profileId);
        PlaytimeSessionStore.ProfileStatistics profile = PlaytimeSessionStore.getOrCreateProfile(profileId);
        String profileName = StringsKt.trim(
            StringsKt.removeSuffix(SkyBlockProfileTracker.INSTANCE.getAUX_TEXT(), "(Co-op)")
        ).toString();
        if (!profileName.isEmpty()) {
            profile.setProfileName(profileName);
        }

        syncTabListMetadata(profileId);
        if (profile.getPlaytime() == null
            && !Objects.equals(PlaytimeSessionStore.pendingPlaytimeProfileId, profileId)
            && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            PlaytimeSessionStore.pendingPlaytimeProfileId = profileId;
            NebulaChatLogger.valueWithDefaults("/playtimedetailed", false, 2, null);
        }
    }

    static void handlePlaytimeInventoryOpened(InventoryEvent.InventoryOpened event) {
        if (!isDetailedPlaytimeInventory(event.getInventory().getText())) {
            return;
        }
        String profileId = PlaytimeSessionStore.pendingPlaytimeProfileId;
        if (profileId == null) {
            return;
        }
        try {
            ItemStack slotStack = (ItemStack) event.getInventory().getLookupMap().get(4);
            List<String> loreLines = slotStack != null ? SkyBlockItemUtils.resolveItems(slotStack) : null;
            if (loreLines != null && containsProfilePlaytimeHeader(loreLines)) {
                Map<String, Duration> parsedMap = parsePlaytimeLoreLines(loreLines);
                PlaytimeSessionStore.ProfileStatistics profile = PlaytimeSessionStore.getOrCreateProfile(profileId);
                profile.setPlaytime(parsedMap);
                profile.setPlaytimeReadAt(System.currentTimeMillis());
                PlaytimeSessionStore.logStatUpdate("playtime[" + profileId + "] = " + parsedMap);
                return;
            }
            PlaytimeSessionStore.logStatUpdate("failed to read playtime slot: " + loreLines);
        } finally {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            PlaytimeSessionStore.pendingPlaytimeProfileId = null;
        }
    }

    private static boolean containsProfilePlaytimeHeader(List<String> loreLines) {
        for (String line : loreLines) {
            if (StringsKt.contains(NebulaRuntime.parseTextSecondary(line), "on this profile", true)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Duration> parsePlaytimeLoreLines(List<String> loreLines) {
        List<Pair<String, Duration>> pairs = new ArrayList<>();
        for (String line : loreLines) {
            Pair<String, Duration> parsed = parsePlaytimeLine(line);
            if (parsed != null) {
                pairs.add(parsed);
            }
        }
        return MapsKt.toMutableMap(MapsKt.toMap(pairs));
    }

    static Pair<String, Duration> parsePlaytimeLine(String line) {
        String normalized = StringsKt.trim(NebulaRuntime.parseTextSecondary(line)).toString();
        MatchResult match = PLAYTIME_LINE_PATTERN.matchEntire(normalized);
        if (match == null) {
            return null;
        }
        Double amount = StringsKt.toDoubleOrNull(match.getGroupValues().get(1).replace(",", ""));
        if (amount == null) {
            return null;
        }
        DurationUnit unit = parseDurationUnit(match.getGroupValues().get(2).toLowerCase(Locale.ROOT));
        if (unit == null) {
            return null;
        }
        Duration boxed = KotlinStdlib.durationBox(DurationKt.toDuration(amount, unit));
        return TuplesKt.to(match.getGroupValues().get(3), boxed);
    }

    private static DurationUnit parseDurationUnit(String unitName) {
        return switch (unitName) {
            case "second" -> DurationUnit.SECONDS;
            case "minute" -> DurationUnit.MINUTES;
            case "hour" -> DurationUnit.HOURS;
            case "day" -> DurationUnit.DAYS;
            default -> null;
        };
    }

    static void syncTabListMetadata(String activeProfileId) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        List<Component> currentComponents = TabListManager.INSTANCE.getCurrentDisplayComponents();
        if (PlaytimeSessionStore.lastTabComponents == currentComponents
            && Objects.equals(PlaytimeSessionStore.lastTabProfileId, activeProfileId)) {
            return;
        }

        PlaytimeSessionStore.lastTabComponents = currentComponents;
        PlaytimeSessionStore.lastTabProfileId = activeProfileId;
        String playerName = player.getGameProfile().name();
        Component matchedLine = findPlayerTabComponent(currentComponents, playerName);
        if (matchedLine == null) {
            return;
        }

        PlaytimeSessionStore.NoneKind rank = resolveRankFromComponent(matchedLine, playerName);
        PlaytimeSessionStore.updateRankIfChanged(rank);
        if (activeProfileId != null) {
            parseAndRecordSkyblockLevel(activeProfileId, matchedLine);
        }
    }

    private static Component findPlayerTabComponent(List<Component> components, String playerName) {
        for (Component component : components) {
            if (StringsKt.contains(component.getString(), playerName, true)) {
                return component;
            }
        }
        return null;
    }

    static PlaytimeSessionStore.NoneKind resolveRankFromComponent(Component component, String playerName) {
        ObjectRef colorRef = new ObjectRef();
        component.visit((style, text) -> {
            try {
                return extractMatchingColor(playerName, colorRef, style, text);
            } catch (Throwable t) {
                throw KotlinResultUtils.sneakyThrow(t);
            }
        }, Style.EMPTY);

        Integer rgb = (Integer) colorRef.element;
        if (rgb == null) {
            return PlaytimeSessionStore.NoneKind.NONE;
        }
        if (rgb == TextColor.GREEN.getValue()) {
            return PlaytimeSessionStore.NoneKind.VIP;
        }
        if (rgb == TextColor.AQUA.getValue() || rgb == TextColor.BLUE.getValue()) {
            return PlaytimeSessionStore.NoneKind.MVP;
        }
        if (rgb == TextColor.GOLD.getValue()) {
            return PlaytimeSessionStore.NoneKind.MVP_PLUS_PLUS;
        }
        return PlaytimeSessionStore.NoneKind.NONE;
    }

    static Optional<Unit> extractMatchingColor(String targetName, ObjectRef colorRef, Style style, String segment) {
        if (!StringsKt.contains(segment, targetName, true)) {
            return Optional.empty();
        }
        TextColor color = style.getColor();
        colorRef.element = color != null ? color.getValue() : null;
        return Optional.of(Unit.INSTANCE);
    }

    private static void parseAndRecordSkyblockLevel(String profileId, Component component) {
        String clean = NebulaRuntime.parseTextSecondary(component.getString());
        MatchResult match = KotlinStringUtils.regexFind(SKYBLOCK_LEVEL_PATTERN, clean);
        if (match == null) {
            return;
        }
        List<String> groups = match.getGroupValues();
        if (groups == null || groups.size() <= 1) {
            return;
        }
        String rawDigits = groups.get(1);
        Integer parsed = rawDigits != null ? StringsKt.toIntOrNull(rawDigits) : null;
        if (parsed != null) {
            PlaytimeSessionStore.updateSkyblockLevelIfChanged(profileId, parsed);
        }
    }

    static void syncTabListGameMode(String profileId) {
        Iterable<String> tabLines = TabListStateTracker.INSTANCE.getSecondaryItems();
        for (Object kindObj : PlaytimeSessionStore.IronmanKind.getEntries()) {
            PlaytimeSessionStore.IronmanKind kind = (PlaytimeSessionStore.IronmanKind) kindObj;
            if (matchesGameModeInTab(tabLines, kind)) {
                PlaytimeSessionStore.updateGameModeIfChanged(profileId, kind);
                return;
            }
        }
    }

    private static boolean matchesGameModeInTab(Iterable<String> tabLines, PlaytimeSessionStore.IronmanKind kind) {
        for (String line : tabLines) {
            if (line.contains(kind.getText()) && line.contains(kind.getSecondaryText())) {
                return true;
            }
        }
        return false;
    }

    static String resolveRemoteSocketAddress() {
        ClientPacketListener listener = MinecraftAccessor.getInstance().getConnection();
        if (!(listener instanceof MixinClientCommonPacketListenerImpl accessor)) {
            return null;
        }
        Connection netConnection = accessor.getConnection();
        if (netConnection == null) {
            return null;
        }
        SocketAddress remote = netConnection.getRemoteAddress();
        if (remote == null) {
            return null;
        }
        String raw = remote.toString();
        return raw != null ? StringsKt.removePrefix(raw, "/") : null;
    }
}
