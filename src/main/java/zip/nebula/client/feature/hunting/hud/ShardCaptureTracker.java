package zip.nebula.client.feature.hunting.hud;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class ShardCaptureTracker {

    public static final Regex ANY_SHARD_REGEX = new Regex("You caught (?:an?|x(\\d+)) .+ Shards?!");
    private static final Map<String, Regex> NAMED_PATTERNS = new ConcurrentHashMap<>();

    private final SkyblockMacroBase macro;
    private final MacroStatsTracker.NamedEntry shardsStat;

    public ShardCaptureTracker(SkyblockMacroBase macro, MacroStatsTracker.NamedEntry shardsStat) {
        this.macro = macro;
        this.shardsStat = shardsStat;
    }

    public static Regex namedShardRegex(String shardName) {
        return NAMED_PATTERNS.computeIfAbsent(
            shardName,
            name -> new Regex("You caught (?:an?|x(\\d+)) " + name + " Shards?!")
        );
    }

    public static boolean checkAntiStuck(String message, SkyblockMacroBase macro) {
        return HuntingAntiStuck.INSTANCE.canHandleLabel(message, macro);
    }

    public static int parseCapturedCount(Regex pattern, String message) {
        MatchResult match = KotlinStringUtils.regexFind(pattern, message);
        if (match == null) {
            return 0;
        }
        Integer parsed = StringsKt.toIntOrNull(match.getGroupValues().get(1));
        return parsed != null ? parsed.intValue() : 1;
    }

    public static boolean recordIfMatched(
        String message,
        Regex pattern,
        MacroStatsTracker.NamedEntry shardsStat
    ) {
        int count = parseCapturedCount(pattern, message);
        if (count <= 0) {
            return false;
        }
        shardsStat.applyDistance((double) count);
        return true;
    }

    public static boolean recordNamedIfMatched(
        String message,
        String shardName,
        MacroStatsTracker.NamedEntry shardsStat
    ) {
        return recordIfMatched(message, namedShardRegex(shardName), shardsStat);
    }

    public static boolean recordAnyIfMatched(String message, MacroStatsTracker.NamedEntry shardsStat) {
        return recordIfMatched(message, ANY_SHARD_REGEX, shardsStat);
    }

    public static boolean handleNamedCaptureChat(
        String message,
        SkyblockMacroBase macro,
        String shardName,
        MacroStatsTracker.NamedEntry shardsStat
    ) {
        if (checkAntiStuck(message, macro)) {
            return false;
        }
        return recordNamedIfMatched(message, shardName, shardsStat);
    }

    public boolean handleNamedChat(String message, String shardName) {
        return handleNamedCaptureChat(message, this.macro, shardName, this.shardsStat);
    }

    public boolean handleAnyChat(String message) {
        if (checkAntiStuck(message, this.macro)) {
            return false;
        }
        return recordAnyIfMatched(message, this.shardsStat);
    }
}
