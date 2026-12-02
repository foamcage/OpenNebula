package zip.nebula.client.feature.mining;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.hotm.HotmMenuNode;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPowderCost;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class HotmMenuParser {
    public static final HotmMenuParser INSTANCE = new HotmMenuParser();
    public static final Regex MATCH_PATTERN = new Regex("(?:Current )?Level:?\\s*(\\d+)(?:/(\\d+))?", RegexOption.IGNORE_CASE);
    public static final Regex MATCH_PATTERN_PRIMARY = new Regex(
        "^(?:Available )?Tokens?(?: of the Mountain)?\\s*:\\s*([0-9,]+)$",
        RegexOption.IGNORE_CASE
    );
    public static final Regex MATCH_PATTERN_SECONDARY = new Regex(
        "Heart of the Mountain Tier:?\\s*([0-9]+|[IVX]+)",
        RegexOption.IGNORE_CASE
    );
    public static final Regex TIER_IVX_PATTERN = new Regex("^Tier:?\\s*([0-9]+|[IVX]+)$", RegexOption.IGNORE_CASE);
    public static final Regex MATCH_PATTERN_FALLBACK = new Regex(
        "^Heart of the Mountain\\s+Tier:?\\s*([0-9]+|[IVX]+)$",
        RegexOption.IGNORE_CASE
    );
    public static final Regex MATCH_PATTERN_EXTRA = new Regex(
        "^([0-9,]+) (Mithril|Gemstone|Glacite) Powder$",
        RegexOption.IGNORE_CASE
    );
    public static final Regex BLOCKED_PATTERN = new Regex("\\bLOCKED\\b", RegexOption.IGNORE_CASE);

    public final boolean canHandleLabel(String str) {
        return StringsKt.startsWith(this.transformLabel(str), "This menu has been throttled!", true);
    }

    public final HotmMenuNode computeNativeLabel(String hoverName, List loreLines) {
        HotmPerkId perk = HotmPerkId.Companion.resolveHotmPerkIdForLabel(this.transformLabel(hoverName));
        if (perk == null) {
            return null;
        }
        List<String> cleanedLines = this.cleanLines(loreLines);
        boolean unlockAvailable = containsUnlockPrompt(cleanedLines);
        boolean explicitlyLocked = containsLockedMarker(cleanedLines);
        boolean hasUpgradePrompt = containsUpgradePrompt(cleanedLines);
        boolean explicitlyUnlocked = containsUnlockedMarker(cleanedLines);
        Integer parsedLevel = parsePerkLevel(cleanedLines);

        boolean unlocked = !unlockAvailable
            && !explicitlyLocked
            && (hasUpgradePrompt || explicitlyUnlocked || (parsedLevel != null && parsedLevel > 0));
        int level = computeClampedLevel(perk, unlocked, parsedLevel);
        HotmPowderCost nextUpgrade = unlocked ? parseNextUpgradeCost(cleanedLines) : null;
        return new HotmMenuNode(perk, unlocked, unlockAvailable, level, nextUpgrade);
    }

    public final Integer resolveIndexForIterable(Iterable iterable) {
        List<Integer> matchedTiers = new ArrayList<>();
        for (Object item : iterable) {
            Integer tier = this.extractTierFromLine((String) item);
            if (tier != null) {
                matchedTiers.add(tier);
            }
        }
        return CollectionsKt.singleOrNull(CollectionsKt.distinct(matchedTiers));
    }

    public final Integer resolveIndexForIterablePrimary(Iterable iterable) {
        List<Integer> matchedTokens = new ArrayList<>();
        for (Object item : iterable) {
            Integer tokens = this.extractTokensFromLine((String) item);
            if (tokens != null) {
                matchedTokens.add(tokens);
            }
        }
        return CollectionsKt.singleOrNull(CollectionsKt.distinct(matchedTokens));
    }

    public final Integer parseText(String str) {
        MatchResult match = MATCH_PATTERN_FALLBACK.matchEntire(this.transformLabel(str));
        if (match == null) {
            return null;
        }
        return this.resolveIndexForLabel(match.getGroupValues().get(1));
    }

    public final Integer computeNativeIterable(Iterable iterable, boolean atTopOfMenu) {
        List<Pair<Integer, Boolean>> tierStates = this.collectTierUnlockStates(iterable);
        if (tierStates.isEmpty()) {
            return null;
        }
        List<Pair<Integer, Boolean>> sorted = CollectionsKt.sortedWith(
            tierStates,
            Comparator.comparingInt(pair -> pair.getFirst().intValue())
        );
        return resolveUnlockedTierFromSorted(sorted, atTopOfMenu);
    }

    private String transformLabel(String str) {
        return StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
    }

    private List<String> cleanLines(List<?> rawLines) {
        List<String> cleaned = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawLines, 10));
        for (Object item : rawLines) {
            cleaned.add(this.transformLabel((String) item));
        }
        return cleaned;
    }

    private static boolean containsUpgradePrompt(List<String> lines) {
        for (String line : lines) {
            if (StringsKt.contains(line, "[ UPGRADE ]", true) || StringsKt.contains(line, "Click to upgrade", true)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsUnlockPrompt(List<String> lines) {
        for (String line : lines) {
            if (StringsKt.equals(line, "Click to unlock!", true)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsLockedMarker(List<String> lines) {
        for (String line : lines) {
            if (BLOCKED_PATTERN.containsMatchIn(line)
                || StringsKt.startsWith(line, "Requires ", true)
                || StringsKt.equals(line, "Perk Locked!", true)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsUnlockedMarker(List<String> lines) {
        for (String line : lines) {
            if (StringsKt.equals(line, "UNLOCKED", true)
                || StringsKt.equals(line, "ENABLED", true)
                || StringsKt.equals(line, "DISABLED", true)
                || StringsKt.equals(line, "SELECTED", true)
                || StringsKt.equals(line, "MAXED!", true)
                || StringsKt.contains(line, "Click to select!", true)) {
                return true;
            }
        }
        return false;
    }

    private static Integer parsePerkLevel(List<String> lines) {
        for (String line : lines) {
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, line);
            if (match != null) {
                return StringsKt.toIntOrNull(match.getGroupValues().get(1));
            }
        }
        return null;
    }

    private static int computeClampedLevel(HotmPerkId perk, boolean unlocked, Integer parsedLevel) {
        if (!unlocked) {
            return 0;
        }
        int rawLevel = parsedLevel != null ? parsedLevel : 1;
        Integer maxLevel = perk.getIndex();
        return maxLevel != null ? Math.min(rawLevel, maxLevel) : rawLevel;
    }

    private static HotmPowderCost parseNextUpgradeCost(List<String> lines) {
        for (int index = 0; index < lines.size(); index++) {
            if (StringsKt.equals(lines.get(index), "Cost", true)) {
                String costLine = CollectionsKt.getOrNull(lines, index + 1);
                return parsePowderCostLine(costLine);
            }
        }
        return null;
    }

    private static HotmPowderCost parsePowderCostLine(String costLine) {
        if (costLine == null) {
            return null;
        }
        MatchResult costMatch = MATCH_PATTERN_EXTRA.matchEntire(costLine);
        if (costMatch == null) {
            return null;
        }
        Long amount = StringsKt.toLongOrNull(costMatch.getGroupValues().get(1).replace(",", ""));
        if (amount == null) {
            return null;
        }
        HotmPowderType powderType = findPowderTypeByLabel(costMatch.getGroupValues().get(2));
        return powderType != null ? new HotmPowderCost(powderType, amount) : null;
    }

    private static HotmPowderType findPowderTypeByLabel(String powderLabel) {
        for (HotmPowderType powderType : HotmPowderType.values()) {
            if (StringsKt.equals(powderType.getLabel(), powderLabel, true)) {
                return powderType;
            }
        }
        return null;
    }

    private Integer extractTierFromLine(String rawLine) {
        MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN_SECONDARY, this.transformLabel(rawLine));
        if (match == null) {
            return null;
        }
        return this.resolveIndexForLabel(match.getGroupValues().get(1));
    }

    private Integer extractTokensFromLine(String rawLine) {
        MatchResult match = MATCH_PATTERN_PRIMARY.matchEntire(this.transformLabel(rawLine));
        if (match == null) {
            return null;
        }
        return StringsKt.toIntOrNull(match.getGroupValues().get(1).replace(",", ""));
    }

    private Integer resolveIndexForLabel(String str) {
        Integer parsedInt = StringsKt.toIntOrNull(str);
        int value = parsedInt != null ? parsedInt : parseRomanNumeral(str);
        return (1 <= value && value < 11) ? value : null;
    }

    private static int parseRomanNumeral(String str) {
        String reversed = StringsKt.reversed(str.toUpperCase(Locale.ROOT)).toString();
        int total = 0;
        int prevValue = 0;
        for (int index = 0; index < reversed.length(); index++) {
            int digit = romanCharValue(reversed.charAt(index));
            if (digit == 0) {
                return 0;
            }
            total = digit < prevValue ? total - digit : total + digit;
            prevValue = digit;
        }
        return total;
    }

    private static int romanCharValue(char ch) {
        return switch (ch) {
            case 'I' -> 1;
            case 'V' -> 5;
            case 'X' -> 10;
            default -> 0;
        };
    }

    private List<Pair<Integer, Boolean>> collectTierUnlockStates(Iterable<?> nameLorePairs) {
        List<Pair<Integer, Boolean>> tierStates = new ArrayList<>();
        for (Object item : nameLorePairs) {
            Pair<Integer, Boolean> parsed = this.parseTierUnlockEntry((Pair) item);
            if (parsed != null) {
                tierStates.add(parsed);
            }
        }
        return tierStates;
    }

    private Pair<Integer, Boolean> parseTierUnlockEntry(Pair pair) {
        String hoverName = (String) pair.component1();
        List<?> lore = (List<?>) pair.component2();
        MatchResult match = TIER_IVX_PATTERN.matchEntire(this.transformLabel(hoverName));
        if (match == null) {
            return null;
        }
        Integer tier = this.resolveIndexForLabel(match.getGroupValues().get(1));
        if (tier == null) {
            return null;
        }
        return TuplesKt.to(tier, this.hasUnlockedLoreLine(lore));
    }

    private boolean hasUnlockedLoreLine(List<?> lore) {
        for (Object loreItem : lore) {
            if (StringsKt.contains(this.transformLabel((String) loreItem), "UNLOCKED", true)) {
                return true;
            }
        }
        return false;
    }

    private static Integer resolveUnlockedTierFromSorted(List<Pair<Integer, Boolean>> sorted, boolean atTopOfMenu) {
        Integer transitionTier = null;
        for (Pair<Pair<Integer, Boolean>, Pair<Integer, Boolean>> adjacent : CollectionsKt.zipWithNext(sorted)) {
            Pair<Integer, Boolean> lower = adjacent.component1();
            Pair<Integer, Boolean> upper = adjacent.component2();
            int lowerTier = lower.getFirst();
            boolean lowerUnlocked = lower.getSecond();
            int upperTier = upper.getFirst();
            boolean upperUnlocked = upper.getSecond();

            if (upperTier != lowerTier + 1 || (!lowerUnlocked && upperUnlocked)) {
                return null;
            }
            if (lowerUnlocked && !upperUnlocked) {
                if (transitionTier != null && transitionTier != lowerTier) {
                    return null;
                }
                transitionTier = lowerTier;
            }
        }
        if (transitionTier != null) {
            return transitionTier;
        }
        return resolveFullyUnlockedHighestTier(sorted, atTopOfMenu);
    }

    private static Integer resolveFullyUnlockedHighestTier(List<Pair<Integer, Boolean>> sorted, boolean atTopOfMenu) {
        for (Pair<Integer, Boolean> entry : sorted) {
            if (!entry.getSecond()) {
                return null;
            }
        }
        int highestTier = CollectionsKt.last(sorted).getFirst();
        return (highestTier == 10 || atTopOfMenu) ? highestTier : null;
    }
}
