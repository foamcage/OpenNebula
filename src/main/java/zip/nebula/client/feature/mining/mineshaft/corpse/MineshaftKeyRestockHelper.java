package zip.nebula.client.feature.mining.mineshaft.corpse;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
final class MineshaftKeyRestockHelper {

    private MineshaftKeyRestockHelper() {
    }

    static void tickPriceStage(MineshaftKeyRestockManager manager) {
        FrozenCorpseTier tier = (FrozenCorpseTier) manager.deque.first();
        String displayName = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), tier);
        String itemId = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), tier);
        double priceCap = manager.resolvePriceCap();
        String blocker = resolveRebuyingBlocker(itemId, displayName, priceCap);
        if (blocker != null) {
            manager.abortRestockBuying(blocker);
            return;
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            if (manager.secondaryCount >= 20) {
                manager.abortRestockBuying("a screen stayed open");
            }
            return;
        }
        if (manager.activeJob == null) {
            manager.activeJob = CoroutineUtils.launch(
                    NebulaRuntime.getCLIENT_SCOPE(),
                    new MineshaftKeyRestockManager.AsyncTask(manager, itemId, null));
            return;
        }
        MineshaftKeyRestockManager.StateSnapshot priceSnapshot = manager.secondaryEntry;
        if (priceSnapshot == null) {
            if (manager.secondaryCount >= 200) {
                manager.abortRestockBuying("no Bazaar price in 10 s");
            }
            return;
        }
        evaluatePriceSnapshotAndStartBuy(manager, tier, itemId, displayName, priceCap, priceSnapshot);
    }

    private static void evaluatePriceSnapshotAndStartBuy(
            MineshaftKeyRestockManager manager,
            FrozenCorpseTier tier,
            String itemId,
            String displayName,
            double priceCap,
            MineshaftKeyRestockManager.StateSnapshot snapshot) {
        if (snapshot.getText() != null) {
            manager.abortRestockBuying("the Bazaar price couldn't be read (" + snapshot.getText() + ")");
            return;
        }
        Long ageMsObj = snapshot.getTimestamp();
        if (ageMsObj == null) {
            manager.abortRestockBuying("the Bazaar price has no time");
            return;
        }
        long ageMs = ageMsObj;
        if (ageMs > 30000L) {
            manager.abortRestockBuying("the price is " + ageMs / 1000L + " s old, not buying");
            return;
        }
        Double unitPriceObj = snapshot.getAmount();
        if (unitPriceObj == null) {
            manager.abortRestockBuying("no " + displayName + " is offered on the Bazaar");
            return;
        }
        double unitPrice = unitPriceObj;
        if (unitPrice > priceCap) {
            String costText = NebulaRuntime.computeText(unitPrice);
            String capText = NebulaRuntime.computeText(priceCap);
            manager.abortRestockBuying("the " + displayName + " costs " + costText + ", over the " + capText + " cap");
            return;
        }
        String postFetchBlocker = resolveRebuyingBlocker(itemId, displayName, priceCap);
        if (postFetchBlocker != null) {
            manager.abortRestockBuying(postFetchBlocker);
        } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
            manager.abortRestockBuying("a screen opened");
        } else {
            startBazaarBuy(manager, tier, priceCap, unitPrice, ageMs);
        }
    }

    private static void startBazaarBuy(
            MineshaftKeyRestockManager manager,
            FrozenCorpseTier tier,
            double priceCap,
            double bookPrice,
            long priceAgeMs) {
        manager.deque.removeFirst();
        String displayName = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), tier);
        String itemId = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), tier);
        BazaarTarget bazaarTarget = new BazaarTarget(displayName, BazaarOrderSide.BUY, 1);
        manager.altEntry = bazaarTarget;
        manager.lapis = tier;
        manager.amount = priceCap;
        manager.fallbackCount = SkyBlockMenuHelper.invokeWithDefaults(
                SkyBlockMenuHelper.INSTANCE,
                itemId,
                false,
                2,
                null);
        manager.extraCount = null;
        manager.auxCount = null;
        manager.timestamp = null;
        manager.flag = null;
        manager.insufficientcoins = null;
        manager.entry = MineshaftKeyRestockManager.Stage.BUYING;
        manager.secondaryCount = 0;
        String bookText = NebulaRuntime.computeText(bookPrice);
        String capText = NebulaRuntime.computeText(priceCap);
        NebulaChatLogger.logText(
                "Mineshaft",
                "Restock: buying one " + displayName + ", " + bookText
                        + " on the book (price " + (priceAgeMs / 1000L) + " s old), cap " + capText);
        BazaarSettings settings = new BazaarSettings(
                () -> MineshaftKeyRestockManager.updateAltEntry(manager, bazaarTarget),
                reason -> MineshaftKeyRestockManager.resolveAltEntry(
                        manager,
                        bazaarTarget,
                        (BazaarFailureReason) reason));
        BazaarAutomationManager.INSTANCE.start(bazaarTarget, settings);
    }

    static void tickBuyingStage(MineshaftKeyRestockManager manager) {
        FrozenCorpseTier currentTier = manager.lapis;
        if (currentTier == null) {
            manager.abortRestockBuying("nothing was being bought");
            return;
        }
        String displayName = (String) MapsKt.getValue(
                MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(),
                currentTier);
        String screenTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        boolean onInstantBuyScreen = Objects.equals(screenTitle, displayName + " \u279c Instant Buy")
                || Objects.equals(screenTitle, "Confirm Instant Buy");
        if (manager.extraCount == null && onInstantBuyScreen) {
            manager.extraCount = manager.secondaryCount;
        }
        String itemId = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), currentTier);
        int currentInventoryCount = SkyBlockMenuHelper.invokeWithDefaults(
                SkyBlockMenuHelper.INSTANCE,
                itemId,
                false,
                2,
                null);
        boolean receivedKey = currentInventoryCount > manager.fallbackCount;
        if (receivedKey || manager.timestamp != null || Objects.equals(manager.flag, Boolean.TRUE)) {
            handleCompletedOrConfirmedBuy(manager, currentTier);
        } else {
            checkPendingBuyFailureOrTimeout(manager);
        }
    }

    private static void handleCompletedOrConfirmedBuy(
            MineshaftKeyRestockManager manager,
            FrozenCorpseTier currentTier) {
        int confirmedTick;
        if (manager.auxCount != null) {
            confirmedTick = manager.auxCount;
        } else {
            confirmedTick = manager.secondaryCount;
            manager.auxCount = confirmedTick;
            manager.stopActiveBazaarTarget();
        }
        if (manager.timestamp != null || manager.secondaryCount - confirmedTick >= 20) {
            finalizePurchasedKey(manager, currentTier);
        }
    }

    private static void checkPendingBuyFailureOrTimeout(MineshaftKeyRestockManager manager) {
        if (Objects.equals(manager.flag, Boolean.FALSE)) {
            manager.stopActiveBazaarTarget();
            String reason = manager.insufficientcoins != null
                    ? manager.insufficientcoins.name().toLowerCase(Locale.ROOT)
                    : "no reason";
            manager.abortRestockBuying("the Bazaar failed (" + reason + ")");
            return;
        }
        boolean activeBazaar = BazaarAutomationManager.INSTANCE.isRunning()
                && BazaarAutomationManager.INSTANCE.getActiveTarget() == manager.altEntry;
        if (manager.extraCount != null && manager.secondaryCount - manager.extraCount >= 60) {
            manager.stopActiveBazaarTarget();
            manager.abortRestockBuying("the purchase wasn't confirmed in 3 s");
        } else if (!activeBazaar && manager.secondaryCount > 2) {
            manager.stopActiveBazaarTarget();
            manager.abortRestockBuying("the Bazaar stopped without an answer");
        } else if (manager.secondaryCount >= 300) {
            manager.stopActiveBazaarTarget();
            manager.abortRestockBuying("no answer from the Bazaar in 15 s");
        }
    }

    private static void finalizePurchasedKey(MineshaftKeyRestockManager manager, FrozenCorpseTier tier) {
        String displayName = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), tier);
        BiFunction sumFn = (arg, obj) -> MineshaftKeyRestockManager.resolveCountSecondary(
                (objVal, obj2) -> KotlinReflectBridge.unboxInt(objVal) + KotlinReflectBridge.unboxInt(obj2),
                arg,
                obj);
        manager.lookupMap.merge(tier, 1, sumFn);
        manager.lapis = null;
        manager.altEntry = null;
        Long paidPrice = manager.timestamp;
        if (paidPrice == null) {
            manager.secondaryLapis = tier;
            manager.abortRestockBuying("no Bought line for the " + displayName + ", the price paid is unknown");
            return;
        }
        manager.recordPaidUnitCost(paidPrice);
        double paidDouble = (double) paidPrice.longValue();
        if (paidDouble > manager.amount) {
            String paidText = NebulaRuntime.computeText(paidDouble);
            String capText = NebulaRuntime.computeText(manager.amount);
            manager.abortRestockBuying("the " + displayName + " cost " + paidText + ", over the " + capText + " cap");
            return;
        }
        NebulaChatLogger.logText(
                "Mineshaft",
                "Restock: bought one " + displayName + " for " + NebulaRuntime.computeText(paidDouble));
        manager.advanceToNextQueueOrStashStage();
    }

    static String resolveRebuyingBlocker(String itemId, String displayName, double priceCap) {
        if (!EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses() || priceCap <= 0.0) {
            return "rebuying was turned off";
        }
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            return "no Booster Cookie";
        }
        if (BazaarAutomationManager.INSTANCE.isRunning()) {
            return "the Bazaar is busy with another feature";
        }
        int freeRoom = SkyBlockMenuHelper.invokeWithDefaultsAlt(
                SkyBlockMenuHelper.INSTANCE,
                itemId,
                displayName,
                0,
                4,
                null);
        return freeRoom < 1 ? "no room for one more " + displayName : null;
    }

    static void handleStashPhase(MineshaftKeyRestockManager manager) {
        int stashableCount = countFallbackInventoryKeys(manager.mineshaftKeyInventory);
        if (manager.mineshaftKeyInventory.getFallbackEntries().isEmpty() || stashableCount == 0) {
            finishAndLogRestock(manager);
            return;
        }
        if (!CorpseKeyStorageScanner.INSTANCE.isState()) {
            manager.altText = "storage isn't fully read, open your Storage once";
            finishAndLogRestock(manager);
            return;
        }
        if (BackpackStorageTask.INSTANCE.isRunning()) {
            manager.altText = "the backpack stash is busy with another feature";
            finishAndLogRestock(manager);
            return;
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            if (manager.secondaryCount >= 20) {
                manager.altText = "a screen stayed open";
                finishAndLogRestock(manager);
            }
            return;
        }
        startBackpackStashTask(manager, stashableCount);
    }

    private static void startBackpackStashTask(MineshaftKeyRestockManager manager, int stashableCount) {
        manager.deferredCount = stashableCount;
        manager.secondaryEnabled = true;
        manager.entry = MineshaftKeyRestockManager.Stage.STASHING;
        manager.secondaryCount = 0;
        List actionEntries = buildBackpackActionEntries(manager.mineshaftKeyInventory.getFallbackEntries());
        BackpackStorageTask.PrimaryActionEntry callbacks = new BackpackStorageTask.PrimaryActionEntry(
                (Function0) () -> MineshaftKeyRestockManager.resolveSecondaryText(manager),
                (Function1) str -> MineshaftKeyRestockManager.resolveSecondaryText(manager, (String) str));
        BackpackStorageTask.INSTANCE.processItems(actionEntries, callbacks);
    }

    private static List buildBackpackActionEntries(Map fallbackEntries) {
        List actions = new ArrayList(fallbackEntries.size());
        for (Entry entry : (Iterable<Entry>) fallbackEntries.entrySet()) {
            int backpackIndex = ((Number) entry.getKey()).intValue();
            Set<String> itemIds = resolveKeyItemIds((Set) entry.getValue());
            Function1 stackMatcher = stack -> MineshaftKeyRestockManager.matchesEntries(itemIds, (ItemStack) stack);
            actions.add(new BackpackStorageTask.SecondaryActionEntry(
                    "corpse keys",
                    CollectionsKt.listOf(Integer.valueOf(backpackIndex)),
                    stackMatcher));
        }
        return actions;
    }

    private static Set<String> resolveKeyItemIds(Set tiers) {
        List<String> ids = new ArrayList<>();
        for (Object item : tiers) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            String itemId = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMap().get(tier);
            if (itemId != null) {
                ids.add(itemId);
            }
        }
        return CollectionsKt.toSet(ids);
    }

    static int countFallbackInventoryKeys(MineshaftKeyInventorySnapshot snapshot) {
        return sumInventoryKeysForTiers(CollectionsKt.flatten(snapshot.getFallbackEntries().values()));
    }

    static int sumInventoryKeysForTiers(Iterable tiers) {
        int total = 0;
        for (Object item : tiers) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            String itemId = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMap().get(tier);
            if (itemId != null) {
                total += SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, itemId, false, 2, null);
            }
        }
        return total;
    }

    static void finishAndLogRestock(MineshaftKeyRestockManager manager) {
        manager.entry = MineshaftKeyRestockManager.Stage.ENDED;
        int remainingInventoryKeys = sumInventoryKeysForTiers(manager.mineshaftKeyInventory.getSecondaryEntries());
        List<String> notes = collectCompletionNotes(manager);
        String summaryCore = formatBoughtAndPutBackSummary(manager);
        if (notes.isEmpty()) {
            NebulaChatLogger.logText("Mineshaft", "Restock: done, " + summaryCore);
            return;
        }
        String remainingSuffix = formatRemainingKeysSuffix(manager, remainingInventoryKeys);
        String formattedNotes = KotlinStdlib.joinToString(notes, null, null, null, 0, null, null, 63);
        NebulaChatLogger.processTextPrimary(
                "Mineshaft",
                "Key restock: " + formattedNotes + " (" + summaryCore + ")." + remainingSuffix);
    }

    private static List<String> collectCompletionNotes(MineshaftKeyRestockManager manager) {
        String[] rawNotes = new String[4];
        rawNotes[0] = manager.fallbackText != null ? "ended: " + manager.fallbackText : null;
        rawNotes[1] = manager.text != null ? "buying stopped: " + manager.text : null;
        rawNotes[2] = manager.altText != null ? "nothing put back: " + manager.altText : null;
        rawNotes[3] = manager.enabled ? "a key cost more than the cap" : null;
        return CollectionsKt.listOfNotNull(rawNotes);
    }

    private static String formatBoughtAndPutBackSummary(MineshaftKeyRestockManager manager) {
        Map positiveEntries = collectPositiveLabelEntries(manager.lookupMap);
        String formattedBought = KotlinStdlib.joinToString(
                positiveEntries.entrySet(),
                null,
                null,
                null,
                0,
                null,
                (Function1) entry -> MineshaftKeyRestockManager.resolveText((Entry) entry),
                31);
        String boughtDisplay = formattedBought.isEmpty() ? "none" : formattedBought;
        String lateSuffix = manager.extendedCount > 0 ? " (" + manager.extendedCount + " late)" : "";
        return "bought " + boughtDisplay + lateSuffix + ", put back " + manager.pendingCount;
    }

    private static String formatRemainingKeysSuffix(MineshaftKeyRestockManager manager, int remainingKeys) {
        if (remainingKeys <= 0 || manager.pendingCount != 0) {
            return "";
        }
        String sourceLabel = manager.mineshaftKeyInventory.getText();
        if (sourceLabel == null) {
            sourceLabel = "storage";
        }
        return " The keys taken from " + sourceLabel + " stay in your inventory (" + remainingKeys + ").";
    }

    static Map collectPositiveLabelEntries(Map rawMap) {
        Map positiveByTier = new LinkedHashMap();
        for (Entry entry : (Iterable<Entry>) rawMap.entrySet()) {
            if (((Number) entry.getValue()).intValue() > 0) {
                positiveByTier.put(entry.getKey(), entry.getValue());
            }
        }
        Map result = new LinkedHashMap(MapsKt.mapCapacity(positiveByTier.size()));
        for (Entry entry : (Iterable<Entry>) positiveByTier.entrySet()) {
            String lowerLabel = ((FrozenCorpseTier) entry.getKey()).getLabel().toLowerCase(Locale.ROOT);
            result.put(lowerLabel, entry.getValue());
        }
        return result;
    }

    static MineshaftKeyRestockManager.StateSnapshot parseBazaarPriceSnapshot(
            String rawJson,
            String productId,
            long nowMs) {
        JsonObject root = JsonElementKt.getJsonObject(NebulaRuntime.getJSON().parseToJsonElement(rawJson));
        if (isExplicitlyUnsuccessful(root)) {
            return new MineshaftKeyRestockManager.StateSnapshot(null, null, "the answer says no success");
        }
        Long lastUpdated = extractLongField(root, "lastUpdated");
        if (lastUpdated == null) {
            return new MineshaftKeyRestockManager.StateSnapshot(null, null, "no lastUpdated in the answer");
        }
        Double buyPrice = extractFirstBuySummaryPrice(root, productId);
        return new MineshaftKeyRestockManager.StateSnapshot(buyPrice, Long.valueOf(nowMs - lastUpdated), null);
    }

    private static boolean isExplicitlyUnsuccessful(JsonObject root) {
        JsonElement elem = (JsonElement) KotlinStdlib.jsonObjectGet(root, "success");
        if (elem == null) {
            return false;
        }
        JsonPrimitive primitive = JsonElementKt.getJsonPrimitive(elem);
        return primitive != null && Objects.equals(JsonElementKt.getBooleanOrNull(primitive), Boolean.FALSE);
    }

    private static Long extractLongField(JsonObject obj, String key) {
        JsonElement elem = (JsonElement) KotlinStdlib.jsonObjectGet(obj, key);
        if (elem == null) {
            return null;
        }
        JsonPrimitive primitive = JsonElementKt.getJsonPrimitive(elem);
        return primitive != null ? JsonElementKt.getLongOrNull(primitive) : null;
    }

    private static Double extractFirstBuySummaryPrice(JsonObject root, String productId) {
        JsonObject products = extractObjectField(root, "products");
        JsonObject product = products != null ? extractObjectField(products, productId) : null;
        JsonArray buySummary = product != null ? extractArrayField(product, "buy_summary") : null;
        JsonElement firstEntry = buySummary != null ? (JsonElement) CollectionsKt.firstOrNull(buySummary) : null;
        JsonObject firstObj = firstEntry != null ? JsonElementKt.getJsonObject(firstEntry) : null;
        JsonElement priceElem = firstObj != null ? (JsonElement) KotlinStdlib.jsonObjectGet(firstObj, "pricePerUnit") : null;
        JsonPrimitive pricePrim = priceElem != null ? JsonElementKt.getJsonPrimitive(priceElem) : null;
        return pricePrim != null ? JsonElementKt.getDoubleOrNull(pricePrim) : null;
    }

    private static JsonObject extractObjectField(JsonObject parent, String key) {
        JsonElement elem = (JsonElement) KotlinStdlib.jsonObjectGet(parent, key);
        return elem != null ? JsonElementKt.getJsonObject(elem) : null;
    }

    private static JsonArray extractArrayField(JsonObject parent, String key) {
        JsonElement elem = (JsonElement) KotlinStdlib.jsonObjectGet(parent, key);
        return elem != null ? JsonElementKt.getJsonArray(elem) : null;
    }
}
