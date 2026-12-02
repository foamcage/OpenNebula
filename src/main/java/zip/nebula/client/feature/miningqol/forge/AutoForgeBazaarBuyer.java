package zip.nebula.client.feature.miningqol.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class AutoForgeBazaarBuyer {

    private AutoForgeBazaarBuyer() {
    }

    static boolean hasMissingMaterialSkips() {
        for (Object item : AutoForgeFeature.ACTIVE_ITEMS) {
            Pair<?, ?> pair = (Pair<?, ?>) item;
            AutoForgeFeature.RecipeProfitEntry entry = (AutoForgeFeature.RecipeProfitEntry) pair.getSecond();
            if (Objects.equals(entry.getLabel(), "missing materials")) {
                return true;
            }
        }
        return false;
    }

    static void startMissingMaterialPurchaseFlow(AutoForgeFeature self) {
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        AutoForgeFeature.primaryActive = true;
        AutoForgeFeature.threshold = SkyBlockProfileTracker.INSTANCE.getAmount();
        AutoForgeFeature.secondaryActive = false;
        AutoForgeFeature.secondaryCounter = 0;
        AutoForgeFeature.CURRENT_ITEMS.clear();
        AutoForgeFeature.CURRENT_ENTRIES_BY_KEY.clear();
        AutoForgeFeature.queue.clear();
        Map<ForgeRecipe, List<Integer>> slotsByRecipe = groupMissingMaterialSlotsByRecipe();
        for (Map.Entry<ForgeRecipe, List<Integer>> entry : slotsByRecipe.entrySet()) {
            AutoForgeFeature.RecipeCraftPlan plan = buildRecipeCraftPlan(self, entry.getKey(), entry.getValue());
            if (plan != null) {
                AutoForgeFeature.queue.add(plan);
            }
        }
        NebulaChatLogger.logText(
            "Auto Forge",
            "Buying for " + AutoForgeFeature.queue.size() + " recipes, purse " + NebulaRuntime.computeText(AutoForgeFeature.threshold)
        );
        advanceToNextCraftPlan(self);
    }

    private static Map<ForgeRecipe, List<Integer>> groupMissingMaterialSlotsByRecipe() {
        Map<ForgeRecipe, List<Integer>> grouped = new LinkedHashMap<>();
        for (Object item : AutoForgeFeature.ACTIVE_ITEMS) {
            Pair<?, ?> pair = (Pair<?, ?>) item;
            AutoForgeFeature.RecipeProfitEntry profitEntry = (AutoForgeFeature.RecipeProfitEntry) pair.getSecond();
            if (Objects.equals(profitEntry.getLabel(), "missing materials")) {
                grouped.computeIfAbsent(profitEntry.getForgeRecipe(), ignored -> new ArrayList<>())
                    .add(((Number) pair.getFirst()).intValue());
            }
        }
        return grouped;
    }

    static AutoForgeFeature.RecipeCraftPlan buildRecipeCraftPlan(AutoForgeFeature self, ForgeRecipe recipe, List<?> slots) {
        if (!SkyBlockItemApiClient.INSTANCE.isActive() || !BazaarPriceService.INSTANCE.isEntry()) {
            recordBuyRefusal(self, recipe, slots, "loading", "the item list or the Bazaar prices haven't loaded yet");
            return null;
        }
        List<AutoForgeFeature.IngredientQuote> quotes = new ArrayList<>(recipe.getItems().size());
        for (Object rawIngredient : recipe.getItems()) {
            ForgeIngredient ingredient = (ForgeIngredient) rawIngredient;
            AutoForgeFeature.IngredientQuote quote = resolveIngredientQuote(self, recipe, slots, ingredient);
            if (quote == null) {
                return null;
            }
            quotes.add(quote);
        }
        Double unitWorth = resolveRecipeWorth(recipe);
        if (unitWorth == null) {
            recordBuyRefusal(self, recipe, slots, "no worth", "can't price " + recipe.getActiveLabel());
            return null;
        }
        String formattedQuotes = KotlinStdlib.joinToString(
            quotes,
            null,
            null,
            null,
            0,
            null,
            item -> formatQuoteSummary((AutoForgeFeature.IngredientQuote) item),
            31
        );
        NebulaChatLogger.logText(
            "Auto Forge",
            recipe.getActiveLabel() + " for " + AutoForgeReadinessChecker.formatSlotList(slots)
                + " is worth " + NebulaRuntime.computeText(unitWorth) + ", needs " + formattedQuotes + " per slot"
        );
        return new AutoForgeFeature.RecipeCraftPlan(recipe, slots, quotes, unitWorth);
    }

    private static AutoForgeFeature.IngredientQuote resolveIngredientQuote(
        AutoForgeFeature self,
        ForgeRecipe recipe,
        List<?> slots,
        ForgeIngredient ingredient
    ) {
        SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveSecondaryEntries(ingredient.getLabel());
        String itemId = apiItem != null ? apiItem.getId() : null;
        if (itemId == null) {
            recordBuyRefusal(self, recipe, slots, "unknown " + ingredient.getLabel(), ingredient.getLabel() + " isn't in the item list");
            return null;
        }
        BazaarPriceService.Helper priceEntry = BazaarPriceService.INSTANCE.resolveEntry(itemId);
        double buyPrice = priceEntry != null ? priceEntry.getBuyPrice() : 0.0;
        if (buyPrice <= 0.0) {
            recordBuyRefusal(self, recipe, slots, "no price " + ingredient.getLabel(), ingredient.getLabel() + " isn't sold on the Bazaar");
            return null;
        }
        return new AutoForgeFeature.IngredientQuote(ingredient, itemId, buyPrice);
    }

    private static Double resolveRecipeWorth(ForgeRecipe recipe) {
        BazaarPriceService.Helper bazaarPrice = BazaarPriceService.INSTANCE.resolveEntry(recipe.getLabel());
        if (bazaarPrice != null && bazaarPrice.getSellPrice() > 0.0) {
            return bazaarPrice.getSellPrice();
        }
        Long fallbackPrice = BazaarPriceService.INSTANCE.resolveSecondaryEntry(recipe.getLabel());
        return fallbackPrice != null ? (double) fallbackPrice : null;
    }

    static void advanceToNextCraftPlan(AutoForgeFeature self) {
        AutoForgeFeature.RecipeCraftPlan nextPlan = (AutoForgeFeature.RecipeCraftPlan) AutoForgeFeature.queue.removeFirstOrNull();
        if (nextPlan == null) {
            finishAllCraftPlans(self);
            return;
        }
        AutoForgeFeature.recipeCraftPlan = nextPlan;
        self.transitionState(AutoForgeFeature.ForgeState.SACKS);
    }

    private static void finishAllCraftPlans(AutoForgeFeature self) {
        AutoForgeFeature.recipeCraftPlan = null;
        CollectionsKt.removeAll(AutoForgeFeature.ACTIVE_ITEMS, pair -> AutoForgeFeature.canMissingMaterials((Pair<?, ?>) pair));
        if (AutoForgeFeature.CURRENT_ITEMS.isEmpty()) {
            AutoForgeTasks.handleTextAlt(self, AutoForgeReadinessChecker.formatSessionSummary() + ", bought nothing to start", true);
            return;
        }
        for (Object item : AutoForgeFeature.CURRENT_ITEMS) {
            AutoForgeFeature.ACTIVE_ENTRIES_BY_KEY.remove(((Number) item).intValue());
        }
        NebulaChatLogger.logText(
            "Auto Forge",
            "Buying done, calling again for " + AutoForgeReadinessChecker.formatSlotList(AutoForgeFeature.CURRENT_ITEMS)
        );
        AutoForgeFeature.counter = 0;
        self.callForgeOverAbiphone();
    }

    static void tickSacksPhase(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan plan, long elapsedDuration) {
        if (AutoForgeFeature.secondaryActive) {
            if (KotlinStdlib.durationCompare(elapsedDuration, AutoForgeFeature.PRIMARY_TIMEOUT_DURATION) > 0) {
                AutoForgeFeature.IngredientQuote currentQuote = plan.getActiveItems().get(plan.getCounter());
                NebulaChatLogger.logText(
                    "Auto Forge",
                    "/gfs for " + currentQuote.getForgeIngredient().getLabel() + " not answered after "
                        + self.formatSecondsTenths(elapsedDuration) + ", counting the inventory only"
                );
                advanceSackIngredientIndex(plan);
            }
            return;
        }
        if (MinecraftAccessor.getPlayer().containerMenu != MinecraftAccessor.getPlayer().inventoryMenu) {
            if (KotlinStdlib.durationCompare(elapsedDuration, AutoForgeFeature.TIMEOUT_DURATION) > 0) {
                AutoForgeTasks.handleTextAlt(
                    self,
                    AutoForgeReadinessChecker.formatSessionSummary() + ", " + SkyBlockMenuHelper.INSTANCE.getTextAlt()
                        + " stayed open for " + self.formatSecondsTenths(elapsedDuration) + " while buying",
                    true
                );
            }
            return;
        }
        if (KotlinStdlib.durationCompare(elapsedDuration, AutoForgeFeature.CURRENT_TIMEOUT_DURATION) < 0) {
            return;
        }
        AutoForgeFeature.IngredientQuote quote = CollectionsKt.getOrNull(plan.getActiveItems(), plan.getCounter());
        if (quote == null) {
            evaluateCraftPlanAfterSacks(self, plan);
            return;
        }
        requestFromSacksIfNeeded(self, plan, quote);
    }

    private static void requestFromSacksIfNeeded(
        AutoForgeFeature self,
        AutoForgeFeature.RecipeCraftPlan plan,
        AutoForgeFeature.IngredientQuote quote
    ) {
        int inInventory = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, quote.getLabel(), false, 2, null);
        int needed = quote.getForgeIngredient().getCounter() * plan.getItems().size()
            + self.getReservedIngredientCount(quote.getLabel()) - inInventory;
        int room = SkyBlockMenuHelper.invokeWithDefaultsAlt(
            SkyBlockMenuHelper.INSTANCE,
            quote.getLabel(),
            quote.getForgeIngredient().getLabel(),
            0,
            4,
            null
        );
        int gfsAmount = Math.min(needed, room);
        if (gfsAmount <= 0) {
            String skipReason = needed <= 0 ? "the inventory holds " + inInventory : "no inventory room";
            NebulaChatLogger.logText("Auto Forge", "No /gfs for " + quote.getForgeIngredient().getLabel() + ": " + skipReason);
            AutoForgeFeature.recipeCraftPlan = plan.withCounter(plan.getCounter() + 1);
            return;
        }
        AutoForgeFeature.secondaryActive = true;
        AutoForgeFeature.cooldownTimer.reset();
        String lowerId = quote.getLabel().toLowerCase(Locale.ROOT);
        NebulaChatLogger.valueWithDefaults("/gfs " + lowerId + " " + gfsAmount, false, 2, null);
        NebulaChatLogger.logText(
            "Auto Forge",
            "Sent /gfs " + lowerId + " " + gfsAmount + ": short " + needed + ", inventory " + inInventory + ", room " + room
        );
    }

    static void handleSacksChatMessage(AutoForgeFeature self, String strippedMessage) {
        if (!AutoForgeFeature.secondaryActive) {
            return;
        }
        boolean onCooldown = strippedMessage.startsWith("Command Failed: This command is on cooldown!");
        boolean matchedResponse = onCooldown
            || AutoForgeFeature.DURATION_SECONDS_REGEX.matches(strippedMessage)
            || AutoForgeFeature.MATCH_REGEX.matches(strippedMessage);
        if (!matchedResponse) {
            return;
        }
        String elapsed = self.formatSecondsTenths(AutoForgeFeature.cooldownTimer.getElapsedDuration());
        NebulaChatLogger.logText("Auto Forge", "/gfs answered after " + elapsed + ": \"" + strippedMessage + "\"");
        if (!onCooldown) {
            advanceSackIngredientIndex(AutoForgeFeature.recipeCraftPlan);
            return;
        }
        AutoForgeFeature.secondaryActive = false;
        AutoForgeFeature.cooldownTimer.reset();
        AutoForgeFeature.secondaryCounter++;
        if (AutoForgeFeature.secondaryCounter >= 3) {
            NebulaChatLogger.logText(
                "Auto Forge",
                "/gfs on cooldown " + AutoForgeFeature.secondaryCounter + " times, counting the inventory only"
            );
            advanceSackIngredientIndex(AutoForgeFeature.recipeCraftPlan);
        }
    }

    static void advanceSackIngredientIndex(AutoForgeFeature.RecipeCraftPlan plan) {
        AutoForgeFeature.secondaryActive = false;
        AutoForgeFeature.secondaryCounter = 0;
        AutoForgeFeature.recipeCraftPlan = plan.withCounter(plan.getCounter() + 1);
        AutoForgeFeature.cooldownTimer.reset();
    }

    static void evaluateCraftPlanAfterSacks(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan plan) {
        ForgeRecipe recipe = plan.getForgeRecipe();
        List<AutoForgeFeature.IngredientQuote> quotes = plan.getActiveItems();
        List<Integer> availableCounts = countAvailableIngredients(self, quotes);
        int freeSlots = SkyBlockMenuHelper.INSTANCE.getCountSecondary();
        String availableSummary = KotlinStdlib.joinToString(
            CollectionsKt.getIndices(quotes),
            null,
            null,
            null,
            0,
            null,
            number -> formatAvailableIngredient(self, availableCounts, quotes, KotlinReflectBridge.unboxInt(number)),
            31
        );
        NebulaChatLogger.logText(
            "Auto Forge",
            recipe.getActiveLabel() + ": have " + availableSummary + ", " + freeSlots
                + " free slots, purse " + NebulaRuntime.computeText(AutoForgeFeature.threshold)
        );
        Pair<String, String> lastRefusal = null;
        for (int slotCount = plan.getItems().size(); slotCount > 0; slotCount--) {
            List<Integer> missingCounts = computeMissingCounts(quotes, availableCounts, slotCount);
            double totalCost = computeTotalCraftCost(recipe, quotes, missingCounts, slotCount);
            double totalWorth = plan.getThreshold() * (double) slotCount;
            int requiredSlots = computeRequiredFreeSlots(quotes, missingCounts);
            Pair<String, String> refusal = evaluateSlotCountRefusal(recipe, slotCount, totalCost, totalWorth, requiredSlots, freeSlots);
            logSlotCountCandidate(recipe, quotes, missingCounts, slotCount, totalCost, totalWorth, requiredSlots, refusal);
            if (refusal == null) {
                List<AutoForgeFeature.IngredientQuote> sizedQuotes = attachMissingCounts(quotes, missingCounts);
                AutoForgeFeature.recipeCraftPlan = plan.withBazaarSelection(sizedQuotes, slotCount, lastRefusal);
                self.transitionState(AutoForgeFeature.ForgeState.BAZAAR);
                return;
            }
            lastRefusal = refusal;
        }
        if (lastRefusal != null) {
            recordBuyRefusal(self, recipe, plan.getItems(), lastRefusal.getFirst(), lastRefusal.getSecond());
        }
        advanceToNextCraftPlan(self);
    }

    private static List<Integer> countAvailableIngredients(AutoForgeFeature self, List<AutoForgeFeature.IngredientQuote> quotes) {
        List<Integer> counts = new ArrayList<>(quotes.size());
        for (AutoForgeFeature.IngredientQuote quote : quotes) {
            int inInventory = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, quote.getLabel(), false, 2, null);
            counts.add(RangesKt.coerceAtLeast(inInventory - self.getReservedIngredientCount(quote.getLabel()), 0));
        }
        return counts;
    }

    private static List<Integer> computeMissingCounts(
        List<AutoForgeFeature.IngredientQuote> quotes,
        List<Integer> availableCounts,
        int slotCount
    ) {
        List<Integer> missing = new ArrayList<>(quotes.size());
        for (int idx = 0; idx < quotes.size(); idx++) {
            int required = quotes.get(idx).getForgeIngredient().getCounter() * slotCount;
            missing.add(RangesKt.coerceAtLeast(required - availableCounts.get(idx), 0));
        }
        return missing;
    }

    private static double computeTotalCraftCost(
        ForgeRecipe recipe,
        List<AutoForgeFeature.IngredientQuote> quotes,
        List<Integer> missingCounts,
        int slotCount
    ) {
        double materialCost = 0.0;
        for (int idx = 0; idx < quotes.size(); idx++) {
            materialCost += (double) missingCounts.get(idx) * quotes.get(idx).getThreshold();
        }
        return materialCost + (double) (recipe.getActiveLastTimestamp() * (long) slotCount);
    }

    private static int computeRequiredFreeSlots(List<AutoForgeFeature.IngredientQuote> quotes, List<Integer> missingCounts) {
        int neededSlots = 0;
        for (int idx = 0; idx < quotes.size(); idx++) {
            neededSlots += computeExtraSlotsForIngredient(quotes.get(idx), missingCounts.get(idx));
        }
        return neededSlots;
    }

    static int computeExtraSlotsForIngredient(AutoForgeFeature.IngredientQuote quote, int missingAmount) {
        int stackableInExisting = SkyBlockMenuHelper.invokeWithDefaultsAlt(
            SkyBlockMenuHelper.INSTANCE,
            quote.getLabel(),
            quote.getForgeIngredient().getLabel(),
            0,
            4,
            null
        ) - 64 * SkyBlockMenuHelper.INSTANCE.getCountSecondary();
        return (RangesKt.coerceAtLeast(missingAmount - stackableInExisting, 0) + 63) / 64;
    }

    private static Pair<String, String> evaluateSlotCountRefusal(
        ForgeRecipe recipe,
        int slotCount,
        double totalCost,
        double totalWorth,
        int requiredSlots,
        int freeSlots
    ) {
        if (totalCost > totalWorth) {
            String costStr = NebulaRuntime.computeText(totalCost);
            String worthStr = NebulaRuntime.computeText(totalWorth);
            String worthSuffix = AutoForgeReadinessChecker.formatWorthSuffix(recipe, slotCount);
            return TuplesKt.to("worth", "the missing materials cost " + costStr + ", more than the " + worthStr + " " + worthSuffix);
        }
        if (totalCost > AutoForgeFeature.threshold) {
            return TuplesKt.to(
                "coins",
                "it costs " + NebulaRuntime.computeText(totalCost) + " and your purse has " + NebulaRuntime.computeText(AutoForgeFeature.threshold)
            );
        }
        if (requiredSlots > freeSlots) {
            return TuplesKt.to("room", "it needs " + requiredSlots + " free inventory slots and you have " + freeSlots);
        }
        return null;
    }

    private static void logSlotCountCandidate(
        ForgeRecipe recipe,
        List<AutoForgeFeature.IngredientQuote> quotes,
        List<Integer> missingCounts,
        int slotCount,
        double totalCost,
        double totalWorth,
        int requiredSlots,
        Pair<String, String> refusal
    ) {
        String shortSummary = KotlinStdlib.joinToString(
            CollectionsKt.getIndices(quotes),
            null,
            null,
            null,
            0,
            null,
            number -> {
                int idx = KotlinReflectBridge.unboxInt(number);
                return missingCounts.get(idx) + " " + quotes.get(idx).getForgeIngredient().getLabel();
            },
            31
        );
        String refusalSuffix = refusal != null ? ", refused: " + refusal.getSecond() : "";
        NebulaChatLogger.logText(
            "Auto Forge",
            recipe.getActiveLabel() + " for " + slotCount + " slots: short " + shortSummary
                + ", costs " + NebulaRuntime.computeText(totalCost) + " for " + NebulaRuntime.computeText(totalWorth)
                + ", needs " + requiredSlots + " free slots" + refusalSuffix
        );
    }

    private static List<AutoForgeFeature.IngredientQuote> attachMissingCounts(
        List<AutoForgeFeature.IngredientQuote> quotes,
        List<Integer> missingCounts
    ) {
        List<AutoForgeFeature.IngredientQuote> updated = new ArrayList<>(quotes.size());
        for (int idx = 0; idx < quotes.size(); idx++) {
            updated.add(quotes.get(idx).withCounter(missingCounts.get(idx)));
        }
        return updated;
    }

    static void tickBazaarPhase(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan plan, long elapsedDuration) {
        if (AutoForgeFeature.bazaarTarget != null) {
            pollActiveBazaarOrder(self, plan, elapsedDuration);
            return;
        }
        List<AutoForgeFeature.IngredientQuote> quotes = plan.getActiveItems();
        int index = plan.getCounter();
        while (index < quotes.size() && quotes.get(index).getCounter() == 0) {
            index++;
        }
        if (index != plan.getCounter()) {
            plan = plan.withCounter(index);
            AutoForgeFeature.recipeCraftPlan = plan;
        }
        AutoForgeFeature.IngredientQuote nextQuote = CollectionsKt.getOrNull(quotes, plan.getCounter());
        if (nextQuote == null) {
            completePlanPurchases(self, plan);
            return;
        }
        startNextBazaarOrder(self, plan, nextQuote);
    }

    private static void pollActiveBazaarOrder(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan plan, long elapsedDuration) {
        if (AutoForgeFeature.actionCallback != null) {
            AutoForgeFeature.actionCallback.invoke();
        } else if (!self.ownsBazaarTask()) {
            abortPlanPurchases(self, plan, "the Bazaar stopped without an answer");
        } else if (KotlinStdlib.durationCompare(elapsedDuration, AutoForgeFeature.SECONDARY_TIMEOUT_DURATION) > 0) {
            abortPlanPurchases(self, plan, "no answer from the Bazaar in " + self.formatSecondsTenths(elapsedDuration));
        }
    }

    private static void startNextBazaarOrder(
        AutoForgeFeature self,
        AutoForgeFeature.RecipeCraftPlan plan,
        AutoForgeFeature.IngredientQuote quote
    ) {
        double remainingMaterialCost = 0.0;
        for (AutoForgeFeature.IngredientQuote pending : CollectionsKt.drop(plan.getActiveItems(), plan.getCounter())) {
            remainingMaterialCost += (double) pending.getCounter() * pending.getThreshold();
        }
        double remainingTotalCost = remainingMaterialCost
            + (double) (plan.getForgeRecipe().getActiveLastTimestamp() * (long) plan.getActiveCounter());
        double totalWorth = plan.getThreshold() * (double) plan.getActiveCounter();
        if ((double) plan.getLastTimestamp() + remainingTotalCost > totalWorth) {
            String paidText = NebulaRuntime.computeText((double) plan.getLastTimestamp());
            String worthText = NebulaRuntime.computeText(totalWorth);
            String worthSuffix = AutoForgeReadinessChecker.formatWorthSuffix(plan.getForgeRecipe(), plan.getActiveCounter());
            abortPlanPurchases(
                self,
                plan,
                "the Bazaar charged " + paidText + " so far, with the rest that is more than the " + worthText + " " + worthSuffix
            );
            return;
        }
        if (remainingTotalCost > AutoForgeFeature.threshold) {
            abortPlanPurchases(self, plan, "your purse has " + NebulaRuntime.computeText(AutoForgeFeature.threshold) + " left");
            return;
        }
        if (BazaarAutomationManager.INSTANCE.isRunning()) {
            abortPlanPurchases(self, plan, "the Bazaar is busy with another feature");
            return;
        }
        BazaarTarget target = new BazaarTarget(quote.getForgeIngredient().getLabel(), BazaarOrderSide.BUY, quote.getCounter());
        AutoForgeFeature.bazaarTarget = target;
        AutoForgeFeature.actionCallback = null;
        AutoForgeFeature.timestamp = null;
        AutoForgeFeature.cooldownTimer.reset();
        String estimatedText = NebulaRuntime.computeText((double) quote.getCounter() * quote.getThreshold());
        NebulaChatLogger.logText(
            "Auto Forge",
            "Buying " + quote.getCounter() + " " + quote.getForgeIngredient().getLabel() + " for about " + estimatedText
        );
        BazaarAutomationManager.INSTANCE.start(
            target,
            new BazaarSettings(
                () -> onBazaarOrderCompleted(self, target),
                reason -> onBazaarOrderFailed(self, target, (BazaarFailureReason) reason)
            )
        );
    }

    private static void onBazaarOrderCompleted(AutoForgeFeature self, BazaarTarget target) {
        if (AutoForgeFeature.bazaarTarget == target) {
            AutoForgeFeature.actionCallback = () -> {
                recordCompletedPurchase(self, AutoForgeFeature.recipeCraftPlan);
                return Unit.INSTANCE;
            };
        }
    }

    private static Unit onBazaarOrderFailed(AutoForgeFeature self, BazaarTarget target, BazaarFailureReason reason) {
        if (AutoForgeFeature.bazaarTarget == target) {
            AutoForgeFeature.actionCallback = () -> {
                abortPlanPurchases(
                    self,
                    AutoForgeFeature.recipeCraftPlan,
                    "the Bazaar failed (" + reason.name().toLowerCase(Locale.ROOT) + ")"
                );
                return Unit.INSTANCE;
            };
        }
        return Unit.INSTANCE;
    }

    static void recordCompletedPurchase(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan plan) {
        AutoForgeFeature.IngredientQuote quote = plan.getActiveItems().get(plan.getCounter());
        long paidCoins = AutoForgeFeature.timestamp != null
            ? AutoForgeFeature.timestamp
            : (long) ((double) quote.getCounter() * quote.getThreshold());
        String elapsed = self.formatSecondsTenths(AutoForgeFeature.cooldownTimer.getElapsedDuration());
        String fallbackNote = AutoForgeFeature.timestamp == null ? ", no Bought line, counted at the listed price" : "";
        NebulaChatLogger.logText(
            "Auto Forge",
            "Bought " + quote.getCounter() + " " + quote.getForgeIngredient().getLabel()
                + " after " + elapsed + " for " + NebulaRuntime.computeText((double) paidCoins) + fallbackNote
        );
        String purchasedSummary = quote.getCounter() + " " + quote.getForgeIngredient().getLabel();
        AutoForgeFeature.recipeCraftPlan = plan.afterPurchase(paidCoins, purchasedSummary);
        AutoForgeFeature.threshold -= (double) paidCoins;
        AutoForgeFeature.bazaarTarget = null;
        AutoForgeFeature.cooldownTimer.reset();
    }

    private static void completePlanPurchases(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan plan) {
        List<Integer> targetSlots = CollectionsKt.take(plan.getItems(), plan.getActiveCounter());
        announcePurchasedMaterials(plan);
        for (AutoForgeFeature.IngredientQuote quote : plan.getActiveItems()) {
            int reservedDelta = quote.getForgeIngredient().getCounter() * plan.getActiveCounter();
            AutoForgeFeature.CURRENT_ENTRIES_BY_KEY.merge(quote.getLabel(), reservedDelta, Integer::sum);
        }
        AutoForgeFeature.threshold -= (double) (plan.getForgeRecipe().getActiveLastTimestamp() * (long) plan.getActiveCounter());
        AutoForgeFeature.CURRENT_ITEMS.addAll(targetSlots);
        NebulaChatLogger.logText(
            "Auto Forge",
            plan.getForgeRecipe().getActiveLabel() + " ready for " + AutoForgeReadinessChecker.formatSlotList(targetSlots)
                + ", paid " + NebulaRuntime.computeText((double) plan.getLastTimestamp())
        );
        Pair<String, String> partialRefusal = plan.getPairValue();
        if (partialRefusal != null) {
            List<Integer> droppedSlots = CollectionsKt.drop(plan.getItems(), plan.getActiveCounter());
            recordBuyRefusal(self, plan.getForgeRecipe(), droppedSlots, partialRefusal.getFirst(), partialRefusal.getSecond());
        }
        advanceToNextCraftPlan(self);
    }

    static void abortPlanPurchases(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan plan, String failureDetail) {
        AutoForgeFeature.IngredientQuote quote = plan.getActiveItems().get(plan.getCounter());
        String elapsed = self.formatSecondsTenths(AutoForgeFeature.cooldownTimer.getElapsedDuration());
        NebulaChatLogger.logText(
            "Auto Forge",
            "Buying " + quote.getCounter() + " " + quote.getForgeIngredient().getLabel()
                + " stopped after " + elapsed + ": " + failureDetail
        );
        self.stopActiveBazaarTask();
        announcePurchasedMaterials(plan);
        recordBuyRefusal(
            self,
            plan.getForgeRecipe(),
            plan.getItems(),
            "buy",
            "buying " + quote.getForgeIngredient().getLabel() + " failed, " + failureDetail
        );
        advanceToNextCraftPlan(self);
    }

    private static void announcePurchasedMaterials(AutoForgeFeature.RecipeCraftPlan plan) {
        if (plan.getCurrentItems().isEmpty()) {
            return;
        }
        String summary = AutoForgeReadinessChecker.formatBoughtListSummary(plan.getCurrentItems());
        String paid = NebulaRuntime.computeText((double) plan.getLastTimestamp());
        String slots = AutoForgeReadinessChecker.formatSlotList(CollectionsKt.take(plan.getItems(), plan.getActiveCounter()));
        NebulaChatLogger.processText("Auto Forge", "Bought " + summary + " for " + paid + " coins for " + slots + ".");
    }

    static void recordBuyRefusal(AutoForgeFeature self, ForgeRecipe recipe, List<?> slots, String keySuffix, String reason) {
        String slotList = AutoForgeReadinessChecker.formatSlotList(slots);
        NebulaChatLogger.logText("Auto Forge", "Not buying for " + recipe.getActiveLabel() + " in " + slotList + ": " + reason);
        String capitalizedSlots = AutoForgeReadinessChecker.capitalizeFirst(slotList);
        String verb = slots.size() == 1 ? "stays" : "stay";
        self.recordOnceNotification(
            "buy/" + recipe.getLabel() + "/" + keySuffix,
            "Can't buy the materials for " + recipe.getActiveLabel() + ", " + reason + ". " + capitalizedSlots + " " + verb + " empty."
        );
    }

    static CharSequence formatQuoteSummary(AutoForgeFeature.IngredientQuote quote) {
        return quote.getForgeIngredient().getCounter() + " " + quote.getForgeIngredient().getLabel()
            + " (" + quote.getLabel() + ") at " + NebulaRuntime.computeText(quote.getThreshold());
    }

    private static CharSequence formatAvailableIngredient(
        AutoForgeFeature self,
        List<Integer> availableCounts,
        List<AutoForgeFeature.IngredientQuote> quotes,
        int idx
    ) {
        AutoForgeFeature.IngredientQuote quote = quotes.get(idx);
        int reserved = self.getReservedIngredientCount(quote.getLabel());
        return availableCounts.get(idx) + " " + quote.getForgeIngredient().getLabel()
            + " (" + reserved + " kept for other slots)";
    }
}
