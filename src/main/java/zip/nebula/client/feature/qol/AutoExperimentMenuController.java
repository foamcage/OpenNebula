package zip.nebula.client.feature.qol;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.qol.AutoExperimentSequencerSolver.BottleCandidate;
import zip.nebula.client.feature.qol.AutoExperimentSequencerSolver.ExperimentMinigameType;
import zip.nebula.client.feature.qol.automation.ExperimentDifficulty;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoExperimentMenuController {
    private static final int SUPERPAIRS_SLOT = 22;
    private static final int CHRONOMATRON_SLOT = 29;
    private static final int ULTRASEQUENCER_SLOT = 33;
    private static final Regex VE_RENEWED_PATTERN = new Regex("You've renewed (\\d+)/3");

    private AutoExperimentMenuController() {
    }

    public static void tickBottleShopMenu(AutoExperimentFeature feature, List<ItemStack> slots) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        int currentLevel = player.experienceLevel;
        if (AutoExperimentFeature.count <= currentLevel) {
            AutoExperimentFeature.count = 0;
            clickGoBackOrClose(feature, slots);
            return;
        }
        List<BottleCandidate> candidates = AutoExperimentSequencerSolver.parseBottleCandidates(slots);
        if (candidates.isEmpty()) {
            return;
        }
        BottleCandidate chosen = AutoExperimentSequencerSolver.selectBestBottleToBuy(
            candidates, AutoExperimentFeature.count, currentLevel
        );
        if (chosen == null) {
            feature.failAndStop("No Experience Bottle raises your level.");
            return;
        }
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Buying the bottle in slot " + chosen.slotIndex() + ": level " + currentLevel
                + " -> " + chosen.targetLevel() + ", need " + AutoExperimentFeature.count
        );
        AutoExperimentFeature.invokeWithDefaults(feature, chosen.slotIndex(), false, 2, null);
    }

    public static void tickStakesSelectionMenu(
        AutoExperimentFeature feature,
        String menuTitle,
        List<ItemStack> slots,
        int maxTierIndex,
        int addonGoalIndex,
        Map<ExperimentMinigameType, Integer> addonTargets
    ) {
        String stakesPrefix = KotlinStringUtils.substringBefore(menuTitle, " ");
        ExperimentMinigameType addonType = ExperimentMinigameType.findByExactName(stakesPrefix);
        List<Integer> candidateSlots = collectStakeSlotIndices(addonType, slots, maxTierIndex);
        if (candidateSlots.isEmpty() || hasAnyEmptySlot(slots, candidateSlots)) {
            return;
        }
        for (int slotIndex : CollectionsKt.reversed(candidateSlots)) {
            List<String> loreLines = SkyBlockItemUtils.resolveItems(slots.get(slotIndex));
            if (AutoExperimentSequencerSolver.loreContains(loreLines, "Click to play!")) {
                if (addonType != null) {
                    Integer targetClicks = AutoExperimentSequencerSolver.parseAddonTargetClicks(
                        addonType, loreLines, addonGoalIndex == 1
                    );
                    if (targetClicks == null) {
                        feature.failAndStop("Can't read the click rewards of " + stakesPrefix + ".");
                        return;
                    }
                    addonTargets.put(addonType, targetClicks);
                }
                AutoExperimentFeature.invokeWithDefaults(feature, slotIndex, false, 2, null);
                return;
            }
            Integer requiredLevels = AutoExperimentSequencerSolver.parseRequiredXpLevels(loreLines);
            if (requiredLevels != null && !AutoExperimentSequencerSolver.loreContains(loreLines, "too low")) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                int currentLevel = player != null ? player.experienceLevel : 0;
                if (currentLevel < requiredLevels) {
                    AutoExperimentFeature.count = requiredLevels;
                    clickGoBackOrClose(feature, slots);
                    return;
                }
            }
        }
        feature.failAndStop("No " + stakesPrefix + " stakes can be played.");
    }

    private static List<Integer> collectStakeSlotIndices(
        ExperimentMinigameType addonType, List<ItemStack> slots, int maxTierIndex
    ) {
        List<Integer> indices = new ArrayList<>();
        if (addonType != null) {
            for (int i = 0; i < slots.size(); i++) {
                if (AutoExperimentSequencerSolver.cleanHoverName(slots.get(i)).endsWith(" Experiment")) {
                    indices.add(i);
                }
            }
            return indices;
        }
        for (Object diffObj : CollectionsKt.take(ExperimentDifficulty.getEntries(), maxTierIndex + 1)) {
            indices.add(((ExperimentDifficulty) diffObj).getCount());
        }
        return indices;
    }

    private static boolean hasAnyEmptySlot(List<ItemStack> slots, List<Integer> indices) {
        for (int index : indices) {
            if (slots.get(index).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static void clickGoBackOrClose(AutoExperimentFeature feature, List<ItemStack> slots) {
        Integer goBackSlot = AutoExperimentSequencerSolver.findSlotByHoverName(slots, "Go Back");
        if (goBackSlot != null) {
            AutoExperimentFeature.invokeWithDefaults(feature, goBackSlot, false, 2, null);
        } else {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
    }

    public static void tickMainExperimentTableMenu(
        AutoExperimentFeature feature, List<ItemStack> slots, int maxBonusCharges
    ) {
        ItemStack superpairsIcon = (ItemStack) CollectionsKt.getOrNull(slots, SUPERPAIRS_SLOT);
        if (superpairsIcon == null
            || !Objects.equals(AutoExperimentSequencerSolver.cleanHoverName(superpairsIcon), "Superpairs")) {
            return;
        }
        List<String> superpairsLore = SkyBlockItemUtils.resolveItems(superpairsIcon);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (superpairsLore == null || player == null) {
            return;
        }
        int currentLevel = player.experienceLevel;
        if (AutoExperimentFeature.count <= currentLevel) {
            AutoExperimentFeature.count = 0;
        }
        if (AutoExperimentFeature.count > 0) {
            Integer bottlesSlot = AutoExperimentSequencerSolver.findSlotByHoverName(slots, "Experience Bottles");
            if (bottlesSlot == null) {
                feature.failAndStop("Can't find the Experience Bottles button.");
                return;
            }
            AutoExperimentFeature.invokeWithDefaults(feature, bottlesSlot, false, 2, null);
            return;
        }
        if (AutoExperimentSequencerSolver.loreContains(
            SkyBlockItemUtils.resolveItems(slots.get(CHRONOMATRON_SLOT)), "Click to play!"
        )) {
            AutoExperimentFeature.invokeWithDefaults(feature, CHRONOMATRON_SLOT, false, 2, null);
        } else if (AutoExperimentSequencerSolver.loreContains(
            SkyBlockItemUtils.resolveItems(slots.get(ULTRASEQUENCER_SLOT)), "Click to play!"
        )) {
            AutoExperimentFeature.invokeWithDefaults(feature, ULTRASEQUENCER_SLOT, false, 2, null);
        } else if (AutoExperimentSequencerSolver.loreContains(superpairsLore, "Click to play!")) {
            AutoExperimentFeature.invokeWithDefaults(feature, SUPERPAIRS_SLOT, false, 2, null);
        } else if (AutoExperimentSequencerSolver.loreContains(superpairsLore, "Play add-ons first!")) {
            feature.failAndStop("Superpairs needs its add-ons first, but neither can be played.");
        } else {
            tickRenewExperiments(feature, slots, currentLevel, maxBonusCharges);
        }
    }

    private static void tickRenewExperiments(
        AutoExperimentFeature feature, List<ItemStack> slots, int currentLevel, int maxBonusCharges
    ) {
        Integer renewSlot = AutoExperimentSequencerSolver.findSlotByHoverName(slots, "Renew Experiments");
        if (renewSlot == null) {
            feature.completeAndStop("No charges left.");
            return;
        }
        List<String> renewLore = SkyBlockItemUtils.resolveItems(slots.get(renewSlot));
        Integer renewedCount = parseRenewedTodayCount(renewLore);
        if (renewedCount == null) {
            feature.failAndStop("Can't read how many bonus charges were bought today.");
            return;
        }
        if (renewedCount >= maxBonusCharges) {
            feature.completeAndStop("No charges left for today.");
            return;
        }
        Integer requiredLevels = AutoExperimentSequencerSolver.parseRequiredXpLevels(renewLore);
        int neededLevels = requiredLevels != null ? requiredLevels : 0;
        if (AutoExperimentSequencerSolver.loreContains(renewLore, "Click to purchase!")) {
            AutoExperimentFeature.invokeWithDefaults(feature, renewSlot, false, 2, null);
        } else if (currentLevel < neededLevels) {
            AutoExperimentFeature.count = neededLevels;
        } else {
            feature.completeAndStop("Can't afford another bonus charge.");
        }
    }

    private static Integer parseRenewedTodayCount(List<String> loreLines) {
        for (String line : loreLines) {
            MatchResult match = KotlinStringUtils.regexFind(VE_RENEWED_PATTERN, line);
            if (match != null && match.getGroupValues().size() > 1) {
                return Integer.parseInt(match.getGroupValues().get(1));
            }
        }
        return null;
    }

    public static void tickClaimRewardsMenu(AutoExperimentFeature feature, List<ItemStack> slots) {
        for (int i = 0; i < slots.size(); i++) {
            List<String> loreLines = SkyBlockItemUtils.resolveItems(slots.get(i));
            if (AutoExperimentSequencerSolver.loreContains(loreLines, "Click to claim rewards!")) {
                AutoExperimentFeature.invokeWithDefaults(feature, i, false, 2, null);
                return;
            }
        }
    }
}
