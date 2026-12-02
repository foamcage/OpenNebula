package zip.nebula.client.network.telemetry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.network.chat.Component;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.model.HypixelRank;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyProtocol;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.NebulaChatLogger;

final class PlaytimeSessionStore {
    static AccountStatistics accountStats = new AccountStatistics(null);
    static final Map<String, ProfileStatistics> profileMap = new LinkedHashMap<>();
    static String pendingPlaytimeProfileId;
    static int tickCount;
    static long lastTickNanos = System.nanoTime();
    static List<Component> lastTabComponents;
    static String lastTabProfileId;

    private PlaytimeSessionStore() {
    }

    static void logStatUpdate(String message) {
        NebulaChatLogger.logText("Statistics", message);
    }

    static ProfileStatistics getOrCreateProfile(String profileId) {
        return profileMap.computeIfAbsent(profileId, ignored -> new ProfileStatistics());
    }

    static void updateNetworkLevel(int level) {
        accountStats.setNetworkLevel(level);
        logStatUpdate("network level = " + level);
    }

    static void updateRankIfChanged(NoneKind rank) {
        if (accountStats.getRank() != rank) {
            accountStats.setRank(rank);
            logStatUpdate("rank = " + rank);
        }
    }

    static void updateGameModeIfChanged(String profileId, IronmanKind mode) {
        ProfileStatistics profile = getOrCreateProfile(profileId);
        if (profile.getGameMode() != mode) {
            profile.setGameMode(mode);
            logStatUpdate("game mode[" + profileId + "] = " + mode);
        }
    }

    static void updateSkyblockLevelIfChanged(String profileId, int level) {
        ProfileStatistics profile = getOrCreateProfile(profileId);
        Integer current = profile.getSkyblockLevel();
        if (current != null && current == level) {
            return;
        }
        profile.setSkyblockLevel(level);
        logStatUpdate("skyblock level[" + profileId + "] = " + level);
    }

    static void recordCollectionGain(String profileId, String collectionName, int delta, String sourceLabel) {
        Map<String, Long> collections = getOrCreateProfile(profileId).getCollections();
        Long existing = collections.get(collectionName);
        long updated = (existing != null ? existing : 0L) + delta;
        collections.put(collectionName, updated);
        logStatUpdate(
            "collection[" + profileId + "][" + collectionName + "] += " + delta
                + " (" + sourceLabel + ", total=" + updated + ")"
        );
    }

    @SuppressWarnings("unchecked")
    static void syncSkillSnapshots(String profileId) {
        Map snapshotStateMap = SkillXpTracker.INSTANCE.getSnapshotStateMap();
        if (snapshotStateMap.isEmpty()) {
            return;
        }
        Map<SkillXpTracker.CombatOption, SkillStatistics> skills = getOrCreateProfile(profileId).getSkills();
        for (Entry<Object, Object> rawEntry : ((Map<Object, Object>) snapshotStateMap).entrySet()) {
            SkillXpTracker.CombatOption key = (SkillXpTracker.CombatOption) rawEntry.getKey();
            SkillXpTracker.DataHolder value = (SkillXpTracker.DataHolder) rawEntry.getValue();
            SkillStatistics stat = new SkillStatistics(value.getCountPrimary(), value.getUiStatePrimary());
            if (!Objects.equals(skills.get(key), stat)) {
                skills.put(key, stat);
                logStatUpdate("skill[" + profileId + "][" + key + "] = " + stat);
            }
        }
    }

    static void recordTickPlaytime() {
        long nowNanos = System.nanoTime();
        long elapsedNanos = RangesKt.coerceIn(nowNanos - lastTickNanos, 0L, 1_000_000_000L);
        lastTickNanos = nowNanos;

        String profileId = resolveActiveSyncedProfileId();
        if (profileId == null) {
            return;
        }
        SkyBlockProfileTracker.Stage rawStage = SkyBlockProfileTracker.INSTANCE.getEntry();
        if (rawStage == SkyBlockProfileTracker.Stage.UNKNOWN) {
            return;
        }

        String locationLabel = resolveAreaDisplayName(rawStage);
        long durationValue = DurationKt.toDuration(elapsedNanos, DurationUnit.NANOSECONDS);
        ProfileStatistics profile = getOrCreateProfile(profileId);
        Map<String, Duration> playtime = profile.getPlaytime();
        if (playtime != null) {
            addDurationEntry(playtime, locationLabel, durationValue);
        }
        addDurationEntry(profile.getTrackedPlaytime(), locationLabel, durationValue);
        recordActiveMacroDuration(profile, locationLabel, durationValue);
    }

    private static String resolveActiveSyncedProfileId() {
        String extended = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            && SkyBlockProfileTracker.INSTANCE.isAltActive()
            && !extended.isEmpty()) {
            return extended;
        }
        return null;
    }

    private static void recordActiveMacroDuration(ProfileStatistics profile, String locationLabel, long durationValue) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return;
        }
        String macroName = activeMacro.getMacroName();
        if (macroName == null) {
            return;
        }
        for (MacroPlaytime item : profile.getMacroPlaytime()) {
            if (Objects.equals(item.getLocation(), locationLabel) && Objects.equals(item.getMacro(), macroName)) {
                item.setDuration(KotlinStdlib.durationPlus(item.getDuration(), durationValue));
                return;
            }
        }
        profile.getMacroPlaytime().add(new MacroPlaytime(locationLabel, macroName, durationValue));
    }

    private static void addDurationEntry(Map<String, Duration> map, String location, long deltaDuration) {
        Duration current = map.getOrDefault(location, KotlinStdlib.durationBox(KotlinStdlib.durationZero()));
        long updated = KotlinStdlib.durationPlus(KotlinStdlib.durationUnbox(current), deltaDuration);
        map.put(location, KotlinStdlib.durationBox(updated));
    }

    private static String resolveAreaDisplayName(SkyBlockProfileTracker.Stage stage) {
        return switch (stage) {
            case THE_FARMING_ISLAND -> "The Farming Islands";
            case GALATEA -> "Moonglade Marsh";
            case DUNGEON -> "Dungeon";
            case KUUDRAS_HOLLOW -> "Kuudra";
            case GLACITE_MINESHAFT -> "Mineshaft";
            default -> stage.getSecondaryText();
        };
    }

    static void resetForNewConnection(String serverAddress, String remoteAddress, ProxyEntry proxyEntry) {
        ProxyStatistics proxyStats = proxyEntry != null
            ? new ProxyStatistics(proxyEntry.getName(), proxyEntry.getHost(), proxyEntry.getPort(), proxyEntry.getType())
            : null;
        ConnectionStatistics connStats = new ConnectionStatistics(serverAddress, remoteAddress, proxyStats);
        accountStats = new AccountStatistics(connStats);

        ConnectionStatistics savedConn = accountStats.getConnection();
        logStatUpdate("server address = " + (savedConn != null ? savedConn.serverAddress() : null));
        logStatUpdate("remote address = " + (savedConn != null ? savedConn.remoteAddress() : null));
        logStatUpdate("Nebula proxy = " + (savedConn != null ? savedConn.nebulaProxy() : null));

        pendingPlaytimeProfileId = null;
        tickCount = 0;
        lastTabComponents = null;
        lastTabProfileId = null;
        SkillXpTracker.INSTANCE.resetState();
    }

    static zip.nebula.client.network.dto.telemetry.AccountStatistics toAccountStatisticsDto() {
        Integer networkLevel = accountStats.getNetworkLevel();
        NoneKind rank = accountStats.getRank();
        HypixelRank hypixelRank = rank != null ? HypixelRank.valueOf(rank.name()) : null;

        ConnectionStatistics conn = accountStats.getConnection();
        zip.nebula.client.network.dto.telemetry.ConnectionStatistics connDto = null;
        if (conn != null) {
            ProxyStatistics proxy = conn.nebulaProxy();
            zip.nebula.client.network.dto.telemetry.ProxyStatistics proxyDto = proxy != null
                ? new zip.nebula.client.network.dto.telemetry.ProxyStatistics(
                    proxy.name(),
                    proxy.host(),
                    proxy.port(),
                    proxy.type().name()
                )
                : null;
            connDto = new zip.nebula.client.network.dto.telemetry.ConnectionStatistics(
                conn.serverAddress(),
                conn.remoteAddress(),
                proxyDto
            );
        }
        return new zip.nebula.client.network.dto.telemetry.AccountStatistics(networkLevel, hypixelRank, connDto);
    }

    static Map<String, zip.nebula.client.network.dto.telemetry.ProfileStatistics> toProfileStatisticsDtoMap() {
        Map<String, zip.nebula.client.network.dto.telemetry.ProfileStatistics> result = new LinkedHashMap<>();
        for (Entry<String, ProfileStatistics> mapEntry : profileMap.entrySet()) {
            result.put(mapEntry.getKey(), convertProfileDto(mapEntry.getValue()));
        }
        return result;
    }

    private static zip.nebula.client.network.dto.telemetry.ProfileStatistics convertProfileDto(
        ProfileStatistics profile
    ) {
        IronmanKind mode = profile.getGameMode();
        String modeName = mode != null ? mode.name().toLowerCase(Locale.ROOT) : null;
        Map<String, Long> playtimeMillis = convertDurationMapToMillis(profile.getPlaytime());
        Map<String, Long> trackedMillis = convertDurationMapToMillis(profile.getTrackedPlaytime());

        List<zip.nebula.client.network.dto.telemetry.MacroPlaytime> macroList = new ArrayList<>(
            profile.getMacroPlaytime().size()
        );
        for (MacroPlaytime mp : profile.getMacroPlaytime()) {
            macroList.add(new zip.nebula.client.network.dto.telemetry.MacroPlaytime(
                mp.getLocation(),
                mp.getMacro(),
                KotlinStdlib.durationInWholeMillis(mp.getDuration())
            ));
        }

        Map<String, zip.nebula.client.network.dto.telemetry.SkillStatistics> skillDtos = new LinkedHashMap<>();
        for (Entry<SkillXpTracker.CombatOption, SkillStatistics> se : profile.getSkills().entrySet()) {
            SkillStatistics val = se.getValue();
            skillDtos.put(
                se.getKey().name(),
                new zip.nebula.client.network.dto.telemetry.SkillStatistics(val.level(), val.currentLevelXp())
            );
        }

        Map<String, Long> collectionCopy = new LinkedHashMap<>(profile.getCollections());
        return new zip.nebula.client.network.dto.telemetry.ProfileStatistics(
            profile.getProfileName(),
            modeName,
            profile.getSkyblockLevel(),
            playtimeMillis,
            profile.getPlaytimeReadAt(),
            trackedMillis,
            macroList,
            skillDtos,
            collectionCopy
        );
    }

    private static Map<String, Long> convertDurationMapToMillis(Map<String, Duration> durations) {
        Map<String, Long> millis = new LinkedHashMap<>();
        if (durations == null) {
            return millis;
        }
        for (Entry<String, Duration> entry : durations.entrySet()) {
            long rawDuration = KotlinStdlib.durationUnbox(entry.getValue());
            millis.put(entry.getKey(), KotlinStdlib.durationInWholeMillis(rawDuration));
        }
        return millis;
    }

    static final class ProfileStatistics {
        private String profileName;
        private IronmanKind gameMode;
        private Integer skyblockLevel;
        private Map<String, Duration> playtime;
        private Long playtimeReadAt;
        private final Map<String, Duration> trackedPlaytime = new LinkedHashMap<>();
        private final Set<MacroPlaytime> macroPlaytime = new LinkedHashSet<>();
        private final Map<SkillXpTracker.CombatOption, SkillStatistics> skills = new LinkedHashMap<>();
        private final Map<String, Long> collections = new LinkedHashMap<>();

        String getProfileName() {
            return this.profileName;
        }

        void setProfileName(String profileName) {
            this.profileName = profileName;
        }

        IronmanKind getGameMode() {
            return this.gameMode;
        }

        void setGameMode(IronmanKind gameMode) {
            this.gameMode = gameMode;
        }

        Integer getSkyblockLevel() {
            return this.skyblockLevel;
        }

        void setSkyblockLevel(Integer skyblockLevel) {
            this.skyblockLevel = skyblockLevel;
        }

        Map<String, Duration> getPlaytime() {
            return this.playtime;
        }

        void setPlaytime(Map<String, Duration> playtime) {
            this.playtime = playtime;
        }

        Long getPlaytimeReadAt() {
            return this.playtimeReadAt;
        }

        void setPlaytimeReadAt(Long playtimeReadAt) {
            this.playtimeReadAt = playtimeReadAt;
        }

        Map<String, Duration> getTrackedPlaytime() {
            return this.trackedPlaytime;
        }

        Set<MacroPlaytime> getMacroPlaytime() {
            return this.macroPlaytime;
        }

        Map<SkillXpTracker.CombatOption, SkillStatistics> getSkills() {
            return this.skills;
        }

        Map<String, Long> getCollections() {
            return this.collections;
        }
    }

    static final class MacroPlaytime {
        private final String location;
        private final String macro;
        private long duration;

        MacroPlaytime(String location, String macro, long duration) {
            this.location = location;
            this.macro = macro;
            this.duration = duration;
        }

        String getLocation() {
            return this.location;
        }

        String getMacro() {
            return this.macro;
        }

        long getDuration() {
            return this.duration;
        }

        void setDuration(long duration) {
            this.duration = duration;
        }

        @Override
        public String toString() {
            return "MacroPlaytime(location=" + this.location
                + ", macro=" + this.macro
                + ", duration=" + KotlinStdlib.durationToString(this.duration)
                + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.location.hashCode();
            idx = idx * 31 + this.macro.hashCode();
            return idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.duration);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MacroPlaytime that)) {
                return false;
            }
            return Objects.equals(this.location, that.location)
                && Objects.equals(this.macro, that.macro)
                && KotlinStdlib.durationEquals(this.duration, that.duration);
        }
    }

    record ConnectionStatistics(String serverAddress, String remoteAddress, ProxyStatistics nebulaProxy) {
        @Override
        public String toString() {
            return "ConnectionStatistics(serverAddress=" + this.serverAddress
                + ", remoteAddress=" + this.remoteAddress
                + ", nebulaProxy=" + this.nebulaProxy
                + ")";
        }
    }

    record SkillStatistics(int level, double currentLevelXp) {
        @Override
        public String toString() {
            return "SkillStatistics(level=" + this.level + ", currentLevelXp=" + this.currentLevelXp + ")";
        }
    }

    enum IronmanKind {
        IRONMAN("\u2672", "Ironman"),
        STRANDED("\u2600", "Stranded"),
        BINGO("\u24b7", "Bingo");

        private final String text;
        private final String secondaryText;
        private static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        IronmanKind(String text, String secondaryText) {
            this.text = text;
            this.secondaryText = secondaryText;
        }

        String getText() {
            return this.text;
        }

        String getSecondaryText() {
            return this.secondaryText;
        }

        static EnumEntries getEntries() {
            return ENTRIES;
        }
    }

    static final class AccountStatistics {
        private Integer networkLevel;
        private NoneKind rank;
        private final ConnectionStatistics connection;

        AccountStatistics(ConnectionStatistics connection) {
            this.connection = connection;
        }

        Integer getNetworkLevel() {
            return this.networkLevel;
        }

        void setNetworkLevel(Integer networkLevel) {
            this.networkLevel = networkLevel;
        }

        NoneKind getRank() {
            return this.rank;
        }

        void setRank(NoneKind rank) {
            this.rank = rank;
        }

        ConnectionStatistics getConnection() {
            return this.connection;
        }
    }

    enum NoneKind {
        NONE,
        VIP,
        MVP,
        MVP_PLUS_PLUS
    }

    record ProxyStatistics(String name, String host, int port, ProxyProtocol type) {
        @Override
        public String toString() {
            return "ProxyStatistics(name=" + this.name
                + ", host=" + this.host
                + ", port=" + this.port
                + ", type=" + this.type
                + ")";
        }
    }
}
