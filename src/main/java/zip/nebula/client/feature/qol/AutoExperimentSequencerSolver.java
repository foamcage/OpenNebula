package zip.nebula.client.feature.qol;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;
import kotlin.collections.ArrayDeque;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class AutoExperimentSequencerSolver {
    private static final Regex DIGITS_ONLY_PATTERN = new Regex("\\d+");
    private static final Regex ADDON_REWARD_PATTERN = new Regex("(?:Chain|Series) of (\\d+): \\+(\\d+) Clicks?");
    private static final Regex XP_LEVELS_PATTERN = new Regex("(\\d[\\d,]*) XP Levels");
    private static final Regex LEVEL_APPLIED_PATTERN = new Regex("Level When Applied: (\\d[\\d,]*)");

    private final int containerId;
    private final ExperimentMinigameType minigameType;
    private final int targetSequenceLength;
    private final boolean chronomatronMode;
    private final ArrayDeque<Integer> clickQueue;
    private String activeLitNoteName;
    private boolean targetReached;
    private boolean playbackPhase;

    public AutoExperimentSequencerSolver(
        int containerId,
        ExperimentMinigameType minigameType,
        int targetSequenceLength
    ) {
        this.containerId = containerId;
        this.minigameType = minigameType;
        this.targetSequenceLength = targetSequenceLength;
        this.chronomatronMode = minigameType == ExperimentMinigameType.Chronomatron;
        this.clickQueue = new ArrayDeque<>();
        this.activeLitNoteName = "";
    }

    public int getContainerId() {
        return this.containerId;
    }

    public ExperimentMinigameType getMinigameType() {
        return this.minigameType;
    }

    public boolean isPlaybackPhase() {
        return this.playbackPhase;
    }

    public boolean onSlotPacket(int slotIndex, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String cleanName = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
        if (StringsKt.equals(cleanName, "Remember the pattern!", true) && this.playbackPhase) {
            this.clickQueue.clear();
            this.activeLitNoteName = "";
            this.playbackPhase = false;
            return this.targetReached;
        }
        if (cleanName.startsWith("Timer: ") && !this.playbackPhase) {
            this.targetReached = this.clickQueue.size() >= this.targetSequenceLength;
            this.playbackPhase = true;
            this.activeLitNoteName = "";
            return false;
        }
        if (this.chronomatronMode && !this.playbackPhase) {
            if (Objects.equals(cleanName, this.activeLitNoteName) && !stack.hasFoil()) {
                this.activeLitNoteName = "";
            } else if (this.activeLitNoteName.isEmpty() && stack.hasFoil()) {
                this.activeLitNoteName = cleanName;
                this.clickQueue.addLast(slotIndex);
            }
        }
        return false;
    }

    public Integer pollNextClickSlot(List<ItemStack> slots) {
        if (!this.chronomatronMode && !this.playbackPhase && this.clickQueue.isEmpty()) {
            TreeMap<Integer, Integer> orderedSlots = new TreeMap<>();
            for (int index = 0; index < slots.size(); index++) {
                ItemStack stack = slots.get(index);
                if (stack.isEmpty()) {
                    continue;
                }
                String cleanName = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
                if (DIGITS_ONLY_PATTERN.matches(cleanName)) {
                    orderedSlots.put(Integer.parseInt(cleanName), index);
                }
            }
            this.clickQueue.addAll(orderedSlots.values());
        }
        return this.playbackPhase ? this.clickQueue.removeFirstOrNull() : null;
    }

    public static List<BottleCandidate> parseBottleCandidates(List<ItemStack> slots) {
        List<BottleCandidate> candidates = new ArrayList<>();
        for (int slotIndex = 0; slotIndex < slots.size(); slotIndex++) {
            List<String> loreLines = SkyBlockItemUtils.resolveItems(slots.get(slotIndex));
            BottleCandidate candidate = parseSingleBottleCandidate(slotIndex, loreLines);
            if (candidate != null) {
                candidates.add(candidate);
            }
        }
        return candidates;
    }

    private static BottleCandidate parseSingleBottleCandidate(int slotIndex, List<String> loreLines) {
        Integer appliedLevel = findRegexInt(loreLines, LEVEL_APPLIED_PATTERN);
        if (appliedLevel == null) {
            return null;
        }
        int costHeaderIdx = loreLines.indexOf("Cost");
        boolean alreadyOwned = costHeaderIdx >= 0
            && costHeaderIdx + 1 < loreLines.size()
            && loreLines.get(costHeaderIdx + 1).contains("\u2714");
        double effectiveCost = resolveEffectiveBottleCost(loreLines, alreadyOwned);
        return new BottleCandidate(slotIndex, appliedLevel, effectiveCost);
    }

    private static double resolveEffectiveBottleCost(List<String> loreLines, boolean alreadyOwned) {
        if (alreadyOwned) {
            return 0.0;
        }
        int bazaarHeaderIdx = loreLines.indexOf("Bazaar Price");
        if (bazaarHeaderIdx < 0 || bazaarHeaderIdx + 1 >= loreLines.size()) {
            return Double.MAX_VALUE;
        }
        String pricePrefix = KotlinStringUtils.substringBefore(loreLines.get(bazaarHeaderIdx + 1), " Coins");
        Double parsedPrice = StringsKt.toDoubleOrNull(pricePrefix.replace(",", ""));
        return parsedPrice != null ? parsedPrice : Double.MAX_VALUE;
    }

    public static BottleCandidate selectBestBottleToBuy(
        List<BottleCandidate> candidates,
        int requiredLevel,
        int currentLevel
    ) {
        BottleCandidate cheapestQualifying = null;
        for (BottleCandidate candidate : candidates) {
            if (candidate.targetLevel() >= requiredLevel
                && (cheapestQualifying == null || Double.compare(candidate.bazaarCost(), cheapestQualifying.bazaarCost()) < 0)) {
                cheapestQualifying = candidate;
            }
        }
        if (cheapestQualifying != null) {
            return cheapestQualifying;
        }

        BottleCandidate bestEfficiency = null;
        double bestLevelsPerCoin = -1.0;
        for (BottleCandidate candidate : candidates) {
            if (candidate.targetLevel() <= currentLevel) {
                continue;
            }
            double efficiency = (double) (candidate.targetLevel() - currentLevel)
                / RangesKt.coerceAtLeast(candidate.bazaarCost(), 1.0);
            if (bestEfficiency == null || Double.compare(efficiency, bestLevelsPerCoin) > 0) {
                bestEfficiency = candidate;
                bestLevelsPerCoin = efficiency;
            }
        }
        return bestEfficiency;
    }

    public static Integer parseAddonTargetClicks(
        ExperimentMinigameType minigameType,
        List<String> loreLines,
        boolean maximizeXp
    ) {
        MatchResult bestMatch = null;
        int bestBonusClicks = Integer.MIN_VALUE;
        for (String line : loreLines) {
            MatchResult match = KotlinStringUtils.regexFind(ADDON_REWARD_PATTERN, line);
            if (match == null) {
                continue;
            }
            int bonusClicks = Integer.parseInt(match.getGroupValues().get(2));
            if (bestMatch == null || bonusClicks > bestBonusClicks) {
                bestMatch = match;
                bestBonusClicks = bonusClicks;
            }
        }
        if (bestMatch == null) {
            return null;
        }
        int chainLength = Integer.parseInt(bestMatch.getGroupValues().get(1));
        return maximizeXp ? minigameType.getMaxXpTargetLength() : chainLength;
    }

    public static Integer parseRequiredXpLevels(List<String> loreLines) {
        return findRegexInt(loreLines, XP_LEVELS_PATTERN);
    }

    private static Integer findRegexInt(List<String> lines, Regex pattern) {
        for (String line : lines) {
            MatchResult match = KotlinStringUtils.regexFind(pattern, line);
            if (match != null && match.getGroupValues().size() > 1) {
                return Integer.parseInt(match.getGroupValues().get(1).replace(",", ""));
            }
        }
        return null;
    }

    public static String cleanHoverName(ItemStack stack) {
        return StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
    }

    public static Integer findSlotByHoverName(List<ItemStack> slots, String expectedName) {
        for (int i = 0; i < slots.size(); i++) {
            if (Objects.equals(cleanHoverName(slots.get(i)), expectedName)) {
                return i;
            }
        }
        return null;
    }

    public static boolean loreContains(List<String> loreLines, String needle) {
        for (String line : loreLines) {
            if (line.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    public record BottleCandidate(int slotIndex, int targetLevel, double bazaarCost) {
        public int getCount() {
            return this.slotIndex;
        }

        public int getSecondaryCount() {
            return this.targetLevel;
        }

        public double getAmount() {
            return this.bazaarCost;
        }
    }

    public enum ExperimentMinigameType {
        Chronomatron(15),
        Ultrasequencer(20);

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
        private final int maxXpTargetLength;

        ExperimentMinigameType(int maxXpTargetLength) {
            this.maxXpTargetLength = maxXpTargetLength;
        }

        public int getMaxXpTargetLength() {
            return this.maxXpTargetLength;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

        public static ExperimentMinigameType resolveFromMenuTitle(String title) {
            for (ExperimentMinigameType type : values()) {
                if (title.startsWith(type.name() + " (")) {
                    return type;
                }
            }
            return null;
        }

        public static ExperimentMinigameType findByExactName(String name) {
            for (ExperimentMinigameType type : values()) {
                if (Objects.equals(type.name(), name)) {
                    return type;
                }
            }
            return null;
        }
    }
}
