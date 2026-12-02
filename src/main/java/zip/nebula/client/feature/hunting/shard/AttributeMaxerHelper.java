package zip.nebula.client.feature.hunting.shard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.hunting.AttributeMaxerFeature;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AttributeMaxerHelper {

    public static final Regex SYPHON_REMAINING_REGEX = new Regex("Syphon (\\d+) (?:more|shards?) to max!");
    public static final Regex SOURCE_SHARD_REGEX = new Regex("Source: (.+? Shard)");
    public static final Regex ATTRIBUTE_MENU_REGEX = new Regex("(?:\\((\\d+)/(\\d+)\\) )?Attribute Menu");
    public static final Regex HUNTING_BOX_REGEX = new Regex("(?:\\((\\d+)/(\\d+)\\) )?Hunting Box");

    private AttributeMaxerHelper() {
    }

    public static boolean isHotbarCompletelyEmpty() {
        List<ItemStack> hotbarItems = SkyBlockMenuHelper.INSTANCE.getItemsSecondary();
        for (ItemStack item : hotbarItems) {
            if (!item.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static String selectNextAffordableTarget(AttributeMaxerFeature feature) {
        List<AttributeMaxerFeature.ShardItem> candidates = feature.getActiveItems();
        AttributeMaxerFeature.ShardItem nextItem = CollectionsKt.firstOrNull(candidates);
        if (nextItem == null) {
            return "No attributes left to max.";
        }
        double purse = SkyBlockProfileTracker.INSTANCE.getAmount();
        Integer priceBoxed = nextItem.getPrice();
        int price = priceBoxed != null ? priceBoxed.intValue() : 0;
        if (purse <= (double) price) {
            NebulaChatLogger.logText("Purse: " + purse + ", item price: " + priceBoxed);
            return "Not enough coins to buy " + nextItem.getName() + ".";
        }
        feature.setShardItem(nextItem);
        candidates.remove(nextItem);
        NebulaChatLogger.processTextAlternate(
            "Best item to max: " + nextItem.getName() + " for " + nextItem.getPrice() + " coins."
        );
        return null;
    }

    public static boolean ensureMenuFilterAndToggle(String expectedCategory) {
        List<ItemStack> menuItems = SkyBlockMenuHelper.INSTANCE.getItems();
        if (menuItems == null) {
            return false;
        }
        ItemStack categoryStack = menuItems.get(47);
        if (categoryStack.isEmpty()) {
            return false;
        }
        String selectedCategory = extractSelectedCategory(categoryStack);
        String trimmedCategory = selectedCategory != null ? StringsKt.trim(selectedCategory).toString() : null;
        if (!KotlinReflectBridge.StringsKt_equals$default(trimmedCategory, expectedCategory, false, 2, null)) {
            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, 47, 0, null, 4, null);
            return false;
        }
        ItemStack toggleStack = menuItems.get(52);
        if (toggleStack.isEmpty()) {
            return false;
        }
        if (!isUnmaxedFilterEnabled(toggleStack)) {
            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, 52, 0, null, 4, null);
            return false;
        }
        return true;
    }

    private static String extractSelectedCategory(ItemStack categoryStack) {
        for (Object item : SkyBlockItemUtils.resolveItems(categoryStack)) {
            String line = (String) item;
            if (NebulaRuntime.parseTextSecondary(line).startsWith("\u25b6")) {
                return AuctionBuyerTask.INSTANCE.parseText(line.substring(1));
            }
        }
        return null;
    }

    private static boolean isUnmaxedFilterEnabled(ItemStack toggleStack) {
        Iterable<?> loreLines = SkyBlockItemUtils.resolveItems(toggleStack);
        if (loreLines instanceof Collection<?> col && col.isEmpty()) {
            return false;
        }
        for (Object item : loreLines) {
            String line = (String) item;
            if (StringsKt.contains(NebulaRuntime.parseTextSecondary(line), "Toggled: ON", true)) {
                return true;
            }
        }
        return false;
    }

    public static void tickAttributeSweep(
        AttributeMaxerFeature feature,
        String expectedCategory,
        boolean completionOnly,
        CooldownTimer actionTimer
    ) {
        String menuTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (menuTitle == null) {
            NebulaChatLogger.valueWithDefaults("/attributemenu", false, 2, null);
            actionTimer.reset();
            return;
        }
        if (!ATTRIBUTE_MENU_REGEX.matches(menuTitle)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            actionTimer.reset();
            return;
        }
        if (!ensureMenuFilterAndToggle(expectedCategory)) {
            actionTimer.reset();
            return;
        }
        List<ItemStack> menuItems = SkyBlockMenuHelper.INSTANCE.getItems();
        if (menuItems == null) {
            return;
        }
        scanMenuPageItems(menuItems, completionOnly, feature.getItems());
        Integer nextPageSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[] { "Next Page" });
        if (nextPageSlot != null) {
            SkyBlockMenuHelper.invokeWithDefaults(
                SkyBlockMenuHelper.INSTANCE,
                nextPageSlot.intValue(),
                0,
                null,
                4,
                null
            );
            actionTimer.reset();
            return;
        }
        NebulaChatLogger.processTextSecondary("No more pages to go to! Calculating cheapest");
        actionTimer.reset();
        feature.transitionToState(AttributeMaxerFeature.MacroState.CALCULATING);
    }

    private static void scanMenuPageItems(
        List<ItemStack> menuItems,
        boolean completionOnly,
        List<AttributeMaxerFeature.ShardItem> outItems
    ) {
        List<IndexedValue<ItemStack>> innerSlots = CollectionsKt.dropLast(
            CollectionsKt.drop(CollectionsKt.withIndex(menuItems), 9),
            9
        );
        for (IndexedValue<ItemStack> indexed : innerSlots) {
            int slot = indexed.getIndex();
            ItemStack stack = indexed.getValue();
            boolean isInnerColumn = slot % 9 != 0 && (slot - 8) % 9 != 0;
            boolean matchesMode = !completionOnly || stack.getItem() instanceof DyeItem;
            if (isInnerColumn && matchesMode) {
                AttributeMaxerFeature.ShardItem parsed = parseShardSlot(stack, completionOnly);
                if (parsed != null) {
                    outItems.add(parsed);
                }
            }
        }
    }

    private static AttributeMaxerFeature.ShardItem parseShardSlot(ItemStack stack, boolean completionOnly) {
        String sourceShard = null;
        Integer neededCount = null;
        for (Object item : SkyBlockItemUtils.resolveItems(stack)) {
            String rawLine = (String) item;
            String line = StringsKt.trim(NebulaRuntime.parseTextSecondary(rawLine)).toString();
            MatchResult sourceMatch = KotlinStringUtils.regexFind(SOURCE_SHARD_REGEX, line);
            if (sourceMatch != null) {
                sourceShard = sourceMatch.getGroupValues().get(1);
            }
            MatchResult countMatch = KotlinStringUtils.regexFind(SYPHON_REMAINING_REGEX, line);
            if (countMatch != null) {
                neededCount = Integer.parseInt(countMatch.getGroupValues().get(1));
            }
        }
        if (sourceShard == null || neededCount == null) {
            return null;
        }
        return new AttributeMaxerFeature.ShardItem(sourceShard, completionOnly ? 1 : neededCount.intValue());
    }

    public static void tickSyphonMenu(
        AttributeMaxerFeature feature,
        boolean isStartup,
        Set<String> clickedScreens,
        CooldownTimer actionTimer
    ) {
        if (isStartup && checkStartupSyphonTimeout(feature, actionTimer)) {
            return;
        }
        String menuTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (menuTitle == null) {
            if (!isStartup || clickedScreens.isEmpty()) {
                NebulaChatLogger.valueWithDefaults("/hb", false, 2, null);
                actionTimer.reset();
            }
            return;
        }
        if (!HUNTING_BOX_REGEX.matches(menuTitle) && !StringsKt.equals(menuTitle, "Mass Syphon", true)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            actionTimer.reset();
            return;
        }
        Integer syphonSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[] { "Mass Syphon" });
        if (syphonSlot == null) {
            return;
        }
        String screenKey = StringsKt.equals(menuTitle, "Mass Syphon", true) ? "Mass Syphon" : "Hunting Box";
        if (!isStartup || clickedScreens.add(screenKey)) {
            SkyBlockMenuHelper.invokeWithDefaults(
                SkyBlockMenuHelper.INSTANCE,
                syphonSlot.intValue(),
                0,
                null,
                4,
                null
            );
            actionTimer.reset();
        }
    }

    private static boolean checkStartupSyphonTimeout(AttributeMaxerFeature feature, CooldownTimer actionTimer) {
        CooldownTimer startupTimer = feature.getOrCreateStartupTimer(
            DurationKt.toDuration(6, DurationUnit.SECONDS)
        );
        if (!CooldownTimer.hasElapsedWithDefaults(startupTimer, false, 1, null)) {
            return false;
        }
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "No syphon response at startup, continuing without retrying."
        );
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        feature.transitionToState(AttributeMaxerFeature.MacroState.SWEEPING);
        actionTimer.reset();
        return true;
    }

    public static void tickClaimShards(
        AttributeMaxerFeature feature,
        KeyMovementController movementController,
        CooldownTimer actionTimer,
        int batchLimit
    ) {
        AttributeMaxerFeature.ShardItem currentShard = feature.getShardItem();
        if (currentShard == null) {
            return;
        }
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            actionTimer.reset();
            return;
        }
        Integer hotbarSlot = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(
            new String[] { currentShard.getName() }
        );
        if (hotbarSlot != null) {
            KeyMovementController.applyKeyStatesDefault(
                movementController,
                null,
                null,
                null,
                null,
                null,
                true,
                null,
                95,
                null
            );
            if (MovementController.INSTANCE.isMovementLocked()) {
                HotbarSwapManager.invokeWithDefaults(
                    HotbarSwapManager.INSTANCE,
                    hotbarSlot.intValue(),
                    false,
                    (Function0) AttributeMaxerHelper::rightClickItem,
                    2,
                    null
                );
                actionTimer.reset();
            }
            return;
        }
        int claimedCount = feature.incrementClaimedCounter();
        NebulaChatLogger.logText(
            "Claimed all shards (" + claimedCount + "/" + batchLimit + " in the Hunting Box)."
        );
        movementController.releaseMovementKeys(true);
        actionTimer.reset();
        AttributeMaxerFeature.handleAttributeMaxerFeature(feature);
    }

    public static kotlin.Unit rightClickItem() {
        InputController.INSTANCE.rightClick();
        return kotlin.Unit.INSTANCE;
    }

    public static void populateAffordableTargets(AttributeMaxerFeature feature) {
        List<AttributeMaxerFeature.ShardItem> rawItems = feature.getItems();
        List<AttributeMaxerFeature.ShardItem> pricedItems = new ArrayList<>(rawItems.size());
        for (AttributeMaxerFeature.ShardItem item : rawItems) {
            pricedItems.add(computePricedShardItem(item));
        }
        Comparator<AttributeMaxerFeature.ShardItem> byPriceAsc =
            (first, second) -> ComparisonsKt.compareValues(first.getPrice(), second.getPrice());
        List<AttributeMaxerFeature.ShardItem> sorted = CollectionsKt.sortedWith(pricedItems, byPriceAsc);
        int maxAllowedPrice = AttributeMaxerFeature.resolveAmount(feature).intValue();
        List<AttributeMaxerFeature.ShardItem> activeList = feature.getActiveItems();
        activeList.clear();
        for (AttributeMaxerFeature.ShardItem item : sorted) {
            Integer price = item.getPrice();
            int priceVal = price != null ? price.intValue() : 0;
            if (priceVal > 0 && priceVal <= maxAllowedPrice) {
                activeList.add(item);
            }
        }
        NebulaClient.INSTANCE.getLOGGER().info("Found " + activeList.size() + " items.");
        NebulaClient.INSTANCE.getLOGGER().info(activeList.toString());
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        AttributeMaxerFeature.handleAttributeMaxerFeature(feature);
    }

    private static AttributeMaxerFeature.ShardItem computePricedShardItem(
        AttributeMaxerFeature.ShardItem item
    ) {
        String itemId = SkyblockItemIdResolver.INSTANCE.parseShardDisplayName(item.getName());
        int totalPrice = 0;
        if (itemId != null) {
            BazaarPriceService.Helper entry = BazaarPriceService.INSTANCE.resolveEntry(itemId);
            if (entry != null) {
                Integer amount = item.getAmount();
                int count = amount != null ? amount.intValue() : 0;
                totalPrice = (int) (entry.getBuyPrice() * (double) count);
            }
        }
        return AttributeMaxerFeature.ShardItem.copyWithDefaults(
            item,
            itemId,
            null,
            Integer.valueOf(totalPrice),
            null,
            10,
            null
        );
    }
}
