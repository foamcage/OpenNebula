package zip.nebula.client.feature.economy.tracker;

import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.SkyBlockEvents.PurseUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.auction.AuctionMacroFeature;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.CompactionPriceResolver;
import zip.nebula.client.feature.economy.bazaar.PriceBasisMode;
import zip.nebula.client.feature.economy.bazaar.RecipeCompressionGraph;
import zip.nebula.client.feature.economy.tracker.LootBaselineAndChatParser.InventoryBaselineTracker;
import zip.nebula.client.feature.economy.tracker.LootBaselineAndChatParser.ItemDisplayNameResolver;
import zip.nebula.client.feature.economy.tracker.LootBaselineAndChatParser.RareDropChatParser;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SacksChatTracker;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class LootValueTracker {
    private static final double LARGE_GAIN_LOG_THRESHOLD = 5.0E7;
    private static final int GEMSTONE_MINING_TARGET = 6;
    private static final Comparator<TrackedItem> VALUE_DESCENDING = (a, b) -> ComparisonsKt.compareValues(b.getValue(), a.getValue());

    public static final LootValueTracker INSTANCE = new LootValueTracker();
    public static final long TIMESTAMP = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final Regex MATCH_PATTERN = new Regex("You caught (?:x(\\d[\\d,]*)|an?) (.+?) Shards?!");
    public static final ItemDropLedger expectingRNGDrop = new ItemDropLedger(
        (Function1) str -> LootValueTracker.resolveContextForLabel((String) str)
    );
    public static final PurseTransactionLedger expired = new PurseTransactionLedger();
    public static final HashMap cacheMap = new HashMap();
    public static final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
    public static double distance;
    public static boolean enabled;
    public static boolean enabledPrimary;
    public static boolean enabledSecondary;

    static {
        CompactionPriceResolver.INSTANCE.fetchRecipesAsync();
    }

    @SuppressWarnings("unchecked")
    public static final Unit onItems(List list, String source, MacroBase macroBase) {
        for (ItemDropLedger.Gain gain : (Iterable<ItemDropLedger.Gain>) list) {
            RecipeCompressionGraph.Family family = CompactionPriceResolver.INSTANCE.getRecipeGraph().resolveFamily(gain.getKey());
            double unitPrice = CompactionPriceResolver.INSTANCE.resolveEffectivePrice(gain.getKey());
            double totalValue = (double) gain.getRootUnits() * unitPrice;
            String unitText = ProfitTrackerLogger.INSTANCE.formatTextPrimary(unitPrice);
            PriceBasisMode basisMode = ProfitTrackerFeature.INSTANCE.getPriceBasisMode();
            String totalText = ProfitTrackerLogger.INSTANCE.formatText(totalValue);
            String chainText = CompactionPriceResolver.INSTANCE.describePricingChain(gain.getKey());

            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                "Valued " + gain.getRootUnits() + " " + family.getRoot() + " as " + gain.getKey()
                    + " (x" + family.getFactor() + "): " + unitText + "/root by " + basisMode
                    + " = " + totalText + ". Tiers: " + chainText
            );
            if (unitPrice <= 0.0) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary("No price for any tier of " + gain.getKey() + ", gain counts 0");
            }
            INSTANCE.applyLabel(gain.getKey(), (double) gain.getRootUnits() / (double) family.getFactor(), totalValue, source, macroBase);
        }
        return Unit.INSTANCE;
    }

    private void handleDropped(List list, String source, MacroBase macroBase) {
        if (list.isEmpty()) {
            return;
        }
        if (macroBase == null) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Dropped " + list.size() + " gain(s) from " + source + ", no macro running");
        } else {
            CompactionPriceResolver.INSTANCE.ensurePricesLoaded((Function0) () -> LootValueTracker.onItems(list, source, macroBase));
        }
    }

    public final void resetState() {
        snapshotStateMap.clear();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        long nowMs = System.currentTimeMillis();
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        expired.processText(message, nowMs);
        SacksChatTracker.Update sackUpdate = SacksChatTracker.INSTANCE.resolveDisplayComponent(receive.getMessage());

        if (!this.isReadyPrimary()) {
            if (sackUpdate != null) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "Ignored sack message, not tracking (macro " + activeMacroNameOr("none")
                        + ", on SkyBlock " + SkyBlockProfileTracker.INSTANCE.isSecondaryActive() + "): \"" + message + "\""
                );
            }
            return;
        }

        if (sackUpdate != null) {
            this.handleSackUpdateMessage(sackUpdate, message, nowMs);
        } else {
            this.handleNonSackChatMessage(message, nowMs);
        }
    }

    private void handleNonSackChatMessage(String message, long nowMs) {
        MatchResult shardMatch = KotlinStringUtils.regexFind(MATCH_PATTERN, message);
        if (shardMatch != null) {
            String shardId = SkyblockItemIdResolver.INSTANCE.parseShardDisplayName(shardMatch.getGroupValues().get(2) + " Shard");
            if (shardId != null) {
                Long parsedQty = StringsKt.toLongOrNull(shardMatch.getGroupValues().get(1).replace(",", ""));
                long quantity = parsedQty != null ? parsedQty : 1L;
                ProfitTrackerLogger.INSTANCE.logProfitPrimary("Hunting box shard " + quantity + "x " + shardId + " from \"" + message + "\"");
                long rootUnits = quantity * CompactionPriceResolver.INSTANCE.getRecipeGraph().resolveFamily(shardId).getFactor();
                processLootValueTracker(this, CollectionsKt.listOf(new ItemDropLedger.Gain(shardId, rootUnits)), "hunting box", null, 4, null);
            }
            return;
        }

        RareDropChatParser.Drop rareDrop = RareDropChatParser.INSTANCE.parseText(message);
        if (rareDrop != null) {
            this.applyLabel(rareDrop.getName(), rareDrop.getAmount(), "RNG drop from \"" + message + "\"", nowMs);
        }
    }

    private void handleSackUpdateMessage(SacksChatTracker.Update update, String message, long nowMs) {
        CharSequence formatted = KotlinStdlib.joinToString(
            update.getItems(), null, null, null, 0, null,
            (Function1) delta -> LootValueTracker.resolveTextForTrackedItem((SacksChatTracker.ItemDelta) delta), 31
        );
        CharSequence itemSummary = formatted.length() == 0 ? "none, hover text missing?" : formatted;
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Sack message \"" + message + "\" parsed " + update.getItems().size() + " item(s): " + itemSummary
        );

        List<String> itemNames = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(update.getItems(), 10));
        for (Object elem : update.getItems()) {
            SacksChatTracker.ItemDelta delta = (SacksChatTracker.ItemDelta) elem;
            itemNames.add(delta.getName());
        }
        this.applyItemSet(CollectionsKt.toSet(itemNames), (Function1) map -> LootValueTracker.onContext(update, nowMs, (Map) map));
    }

    private String resolveNone() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return "none";
        }
        MacroStatsTracker.NamedEntry profitStat = activeMacro.getSessionStats().getText("Profit");
        return ProfitTrackerLogger.INSTANCE.formatText(profitStat.getDistance())
            + " (" + ProfitTrackerLogger.INSTANCE.formatText(profitStat.getDistancePrimary()) + "/h)";
    }

    private static String activeMacroNameOr(String fallback) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return fallback;
        }
        String macroName = activeMacro.getMacroName();
        return macroName != null ? macroName : fallback;
    }

    public static final CharSequence resolveTextForTrackedItem(SacksChatTracker.ItemDelta itemDelta) {
        return itemDelta.getName() + " " + itemDelta.getAmount();
    }

    public static final Unit resolveExpectedDrop(String displayName, int amount, String source, long nowMs, Map map) {
        String itemId = (String) MapsKt.getValue(map, displayName);
        ProfitTrackerLogger.INSTANCE.logProfitPrimary("Expected drop " + amount + "x " + displayName + " (" + itemId + "), " + source);
        if (!INSTANCE.canHandleLabel(itemId)) {
            expectingRNGDrop.registerText(itemId, amount, nowMs);
        }
        return Unit.INSTANCE;
    }

    private boolean canHandleLabel(String itemId) {
        return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), MiningMacroFeature.INSTANCE)
            && MiningMacroFeature.INSTANCE.getMiningTarget() == GEMSTONE_MINING_TARGET
            && itemId.endsWith("_GEM");
    }

    public static void processLootValueTracker(
        LootValueTracker tracker, String key, double amount, double value, String source, MacroBase macroBase, int mask, Object marker
    ) {
        if ((mask & 16) != 0) {
            macroBase = MacroLifecycleManager.INSTANCE.getActiveMacro();
        }
        tracker.applyLabel(key, amount, value, source, macroBase);
    }

    public static final Unit onContext(SacksChatTracker.Update update, long nowMs, Map map) {
        Map<String, Integer> sackCounts = new HashMap<>();
        for (Object elem : update.getItems()) {
            SacksChatTracker.ItemDelta delta = (SacksChatTracker.ItemDelta) elem;
            String itemId = (String) MapsKt.getValue(map, delta.getName());
            if (INSTANCE.canHandleLabel(itemId)) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "Skipped sack " + delta.getName() + " " + delta.getAmount() + " (" + itemId + "), counted by the gemstone tracker"
                );
            } else {
                sackCounts.merge(
                    itemId,
                    delta.getAmount(),
                    (a, b) -> LootValueTracker.resolveIndexForFunction(
                        (Function2) (x, y) -> KotlinReflectBridge.unboxInt(x) + KotlinReflectBridge.unboxInt(y), a, b
                    )
                );
            }
        }
        processLootValueTracker(INSTANCE, expectingRNGDrop.resolveItemsAlt(sackCounts, nowMs), "sacks", null, 4, null);
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        long nowMs = System.currentTimeMillis();
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        boolean containerOpen = screen instanceof AbstractContainerScreen;
        if (containerOpen) {
            expired.applyTimestamp(nowMs + 1000L);
        }

        Component screenTitle = screen != null ? screen.getTitle() : null;
        this.applyEnabled(containerOpen, screenTitle != null ? screenTitle.getString() : null);

        double purseGain = expired.resolveDistance(nowMs);
        if (purseGain > 0.0) {
            processLootValueTracker(this, "COINS", purseGain, purseGain, "purse", null, 16, null);
        }

        if (!this.isReadyPrimary()) {
            InventoryBaselineTracker.invokeWithDefaults(InventoryBaselineTracker.INSTANCE, "not tracking", 0L, 2, null);
            return;
        }

        this.pollInventoryDiffs(nowMs);
        processLootValueTracker(this, expectingRNGDrop.resolveItemsPrimary(nowMs), "inventory or RNG", null, 4, null);
    }

    private void pollInventoryDiffs(long nowMs) {
        boolean tradingActive = BazaarAutomationManager.INSTANCE.isRunning()
            || AuctionBuyerTask.INSTANCE.isRunning()
            || AuctionMacroFeature.INSTANCE.getCurrentState() == AuctionMacroFeature.AuctionMacroState.Buying;
        if (tradingActive) {
            InventoryBaselineTracker.INSTANCE.processText("bazaar or auction purchase", TIMESTAMP);
            return;
        }
        if (!this.isReady()) {
            InventoryBaselineTracker.invokeWithDefaults(InventoryBaselineTracker.INSTANCE, "macro paused", 0L, 2, null);
            return;
        }
        for (Entry<String, Integer> entry : InventoryBaselineTracker.INSTANCE.getLookupMap().entrySet()) {
            String key = entry.getKey();
            int delta = entry.getValue();
            if (this.canHandleLabel(key)) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary("Skipped inventory " + key + " " + delta + ", counted by the gemstone tracker");
            } else {
                expectingRNGDrop.registerTextPrimary(key, delta, nowMs);
            }
        }
    }

    public final boolean isReady() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        return activeMacro != null && !activeMacro.isPaused() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
    }

    private boolean isReadyPrimary() {
        return MacroLifecycleManager.INSTANCE.getActiveMacro() != null && SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        ProfitTrackerLogger.INSTANCE.logProfitPrimary("World changed, purse increases blocked for 5000ms");
        InventoryBaselineTracker.INSTANCE.applyText("world changed");
        expired.applyTimestamp(System.currentTimeMillis() + 5000L);
    }

    private void applyEnabled(boolean containerOpen, String rawTitle) {
        boolean readyPrimary = this.isReadyPrimary();
        if (readyPrimary != enabled) {
            String stateLabel = readyPrimary ? "started" : "stopped";
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                "Tracking " + stateLabel + " (macro " + activeMacroNameOr("none")
                    + ", on SkyBlock " + SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
                    + ", location " + SkyBlockProfileTracker.INSTANCE.getEntry() + ")"
            );
        }

        boolean readyNow = this.isReady();
        if (readyNow != enabledPrimary) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            Boolean paused = activeMacro != null ? activeMacro.isPaused() : null;
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Active " + (readyNow ? "on" : "off") + " (paused " + paused + ")");
        }

        if (containerOpen != enabledSecondary) {
            if (containerOpen) {
                String cleanTitle = rawTitle != null ? NebulaRuntime.parseTextSecondary(rawTitle) : null;
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "Container \"" + cleanTitle + "\" opened, purse increases blocked while open"
                );
            } else {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary("Container closed, purse increases blocked for 1000ms more");
            }
        }

        enabled = readyPrimary;
        enabledPrimary = readyNow;
        enabledSecondary = containerOpen;
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Macro stopped, session profit " + this.resolveNone() + ", unsent analytics " + ProfitTrackerLogger.INSTANCE.formatText(distance)
        );
        this.handleDropped(expectingRNGDrop.resolveItems(System.currentTimeMillis()), "macro stop", stopped.getMacro());
        expired.processTarget();
        InventoryBaselineTracker.invokeWithDefaults(InventoryBaselineTracker.INSTANCE, "macro stopped", 0L, 2, null);
    }

    public final double getDistance() {
        double unsent = distance;
        distance = 0.0;
        String formatted = ProfitTrackerLogger.INSTANCE.formatText(unsent);
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Sending " + formatted + " profit to the backend (" + activeMacroNameOr("no macro") + ", session total " + this.resolveNone() + ")"
        );
        return unsent;
    }

    public static final HashMap getCacheMap() {
        return cacheMap;
    }

    public final void handleExternalTracker(double value) {
        processLootValueTracker(this, null, 0.0, value, "external tracker", null, 16, null);
    }

    public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public final void applyLabel(String itemId, int quantity, String source) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            CompactionPriceResolver.INSTANCE.ensurePricesLoaded((Function0) () -> LootValueTracker.onLabel(itemId, quantity, source, activeMacro));
        }
    }

    public static final CharSequence resolveTextForTrackedItemAlt(LootValueTracker.TrackedItem trackedItem) {
        return trackedItem.getLabel() + " " + ProfitTrackerLogger.INSTANCE.formatText(trackedItem.getValue());
    }

    public static void processLootValueTracker(
        LootValueTracker tracker, List list, String source, MacroBase macroBase, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            macroBase = MacroLifecycleManager.INSTANCE.getActiveMacro();
        }
        tracker.handleDropped(list, source, macroBase);
    }

    @SuppressWarnings("unchecked")
    private void applyItemSet(Set set, Function1 callback) {
        if (!cacheMap.keySet().containsAll(set)) {
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new LootValueTracker.ResolvedItemTask(set, callback, null));
            return;
        }
        Map<Object, String> resolved = new LinkedHashMap<>(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(set, 10)), 16)
        );
        for (Object item : set) {
            resolved.put(item, (String) MapsKt.getValue(cacheMap, (String) item));
        }
        callback.invoke(resolved);
    }

    @SuppressWarnings("unchecked")
    private void applyLabel(String key, double amount, double value, String source, MacroBase macroBase) {
        if (macroBase == null) {
            String origin = key != null ? key : source;
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                "Dropped " + ProfitTrackerLogger.INSTANCE.formatText(value) + " from " + origin + ", no macro running"
            );
            return;
        }

        boolean onSkyBlock = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
        boolean finite = Math.abs(value) <= Double.MAX_VALUE;
        if (!onSkyBlock || !finite || value <= 0.0) {
            if (value != 0.0) {
                String origin = key != null ? key : source;
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "Dropped " + ProfitTrackerLogger.INSTANCE.formatText(value) + " from " + origin
                        + " (on SkyBlock " + onSkyBlock + ", finite " + finite + ")"
                );
            }
            return;
        }

        this.recordPositiveGain(key, amount, value, source, macroBase);
    }

    @SuppressWarnings("unchecked")
    private void recordPositiveGain(String key, double amount, double value, String source, MacroBase macroBase) {
        macroBase.getSessionStats().getText("Profit").applyDistance(value);
        boolean analyticsEligible = macroBase.getParentModule().getRequiredRole().compareTo(Role.Premium) <= 0;
        if (analyticsEligible) {
            distance += value;
        }

        if (key != null) {
            LootValueTracker.TrackedItem existing = (LootValueTracker.TrackedItem) snapshotStateMap.get(key);
            LootValueTracker.TrackedItem updated = existing != null
                ? LootValueTracker.TrackedItem.copyWithDefaults(existing, null, existing.getAmount() + amount, existing.getValue() + value, 1, null)
                : new LootValueTracker.TrackedItem(key, amount, value);
            snapshotStateMap.put(key, updated);
        }

        String formattedValue = ProfitTrackerLogger.INSTANCE.formatText(value);
        String itemLabel = key != null ? key : "external";
        String formattedAmount = ProfitTrackerLogger.INSTANCE.formatTextPrimary(amount);
        String unsentLabel = analyticsEligible ? ProfitTrackerLogger.INSTANCE.formatText(distance) : "n/a";
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Counted +" + formattedValue + " from " + itemLabel + " via " + source
                + " (" + formattedAmount + " items) for " + macroBase.getMacroName()
                + ", session total " + this.resolveNone() + ", unsent analytics " + unsentLabel
        );

        if (value >= LARGE_GAIN_LOG_THRESHOLD) {
            String origin = key != null ? key : source;
            ProfitTrackerLogger.INSTANCE.logProfit(
                "Large count of " + formattedValue + " from " + origin + " via " + source
                    + ". Tracker state: " + this.getLabel().replace("\n", " | ")
            );
        }
    }

    @SuppressWarnings("unchecked")
    public final List resolveItemsForCount(int limit) {
        return CollectionsKt.take(CollectionsKt.sortedWith(snapshotStateMap.values(), VALUE_DESCENDING), limit);
    }

    private void applyLabel(String displayName, int amount, String source, long nowMs) {
        this.applyItemSet(SetsKt.setOf(displayName), (Function1) map -> LootValueTracker.resolveExpectedDrop(displayName, amount, source, nowMs, (Map) map));
    }

    public static final RecipeCompressionGraph.Family resolveContextForLabel(String itemId) {
        return CompactionPriceResolver.INSTANCE.getRecipeGraph().resolveFamily(itemId);
    }

    public final void applyLabelPrimary(String displayName, int amount, String source) {
        if (this.isReadyPrimary()) {
            this.applyLabel(displayName, amount, source, System.currentTimeMillis());
        }
    }

    @Subscribe
    public final void onPurseUpdateEvent(PurseUpdateEvent event) {
        double delta = event.getNewPurse() - event.getOldPurse();
        String oldStr = ProfitTrackerLogger.INSTANCE.formatText(event.getOldPurse());
        String newStr = ProfitTrackerLogger.INSTANCE.formatText(event.getNewPurse());
        String deltaStr = ProfitTrackerLogger.INSTANCE.resolveText(delta);
        boolean active = this.isReady();
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Purse " + oldStr + " -> " + newStr + " (" + deltaStr + "), macro " + activeMacroNameOr("none") + ", active " + active
        );
        expired.resolveDistance(delta, active, System.currentTimeMillis());
    }

    @SuppressWarnings("unchecked")
    public final String getLabel() {
        StringBuilder sb = new StringBuilder();
        long nowMs = System.currentTimeMillis();
        String purseStr = ProfitTrackerLogger.INSTANCE.formatText(SkyBlockProfileTracker.INSTANCE.getAmount());
        sb.append("Macro: ").append(activeMacroNameOr("none"))
            .append(", tracking: ").append(INSTANCE.isReadyPrimary())
            .append(", active: ").append(INSTANCE.isReady())
            .append(", on SkyBlock: ").append(SkyBlockProfileTracker.INSTANCE.isSecondaryActive())
            .append(", purse: ").append(purseStr).append('\n');

        sb.append("Session profit: ").append(INSTANCE.resolveNone())
            .append(", unsent analytics profit: ").append(ProfitTrackerLogger.INSTANCE.formatText(distance)).append('\n');

        sb.append("Price basis: ").append(ProfitTrackerFeature.INSTANCE.getPriceBasisMode())
            .append(", sell offer prices: ").append(ProfitTrackerFeature.INSTANCE.isBasisIndex())
            .append(", recipes: ").append(CompactionPriceResolver.INSTANCE.getRecipeGraph().getRecipeCount()).append('\n');

        CharSequence itemsFormatted = KotlinStdlib.joinToString(
            CollectionsKt.sortedWith(snapshotStateMap.values(), VALUE_DESCENDING),
            null, null, null, 0, null,
            (Function1) item -> LootValueTracker.resolveTextForTrackedItemAlt((LootValueTracker.TrackedItem) item), 31
        );
        sb.append("Session items: ").append(itemsFormatted.length() == 0 ? "none" : itemsFormatted).append('\n');
        sb.append(expired.resolvePurse(nowMs)).append('\n');
        sb.append(expectingRNGDrop.formatText(nowMs));
        return sb.toString();
    }

    @Subscribe
    public final void onStarted(MacroLifecycleEvent.Started started) {
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Macro timer reset, clearing the item breakdown of " + snapshotStateMap.size() + " item(s)"
        );
        this.resetState();
    }

    public static final Unit onLabel(String itemId, int quantity, String source, MacroBase macroBase) {
        Double unitCost = lookupCostUnitPrice(itemId);
        if (unitCost == null) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                "No price for " + itemId + ", the cost of " + quantity + "x from " + source + " counts 0"
            );
            return Unit.INSTANCE;
        }
        double totalCost = unitCost * (double) quantity;
        macroBase.getSessionStats().getText("Profit").applyDistance(-totalCost);
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Counted -" + ProfitTrackerLogger.INSTANCE.formatText(totalCost)
                + " for " + quantity + "x " + itemId + " via " + source
                + " for " + macroBase.getMacroName() + ", session total " + INSTANCE.resolveNone()
        );
        return Unit.INSTANCE;
    }

    private static Double lookupCostUnitPrice(String itemId) {
        BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(itemId);
        if (helper != null) {
            double buyPrice = helper.getBuyPrice();
            if (buyPrice > 0.0) {
                return buyPrice;
            }
        }
        Long binPrice = BazaarPriceService.INSTANCE.resolveSecondaryEntry(itemId);
        return binPrice != null ? (double) binPrice.longValue() : null;
    }

    public static final class TrackedItem {
        public final String key;
        public final double amount;
        public final double value;

        public TrackedItem(String key, double amount, double value) {
            this.key = key;
            this.amount = amount;
            this.value = value;
        }

        public final String getKey() {
            return this.key;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final double getValue() {
            return this.value;
        }

        public final String getLabel() {
            return ItemDisplayNameResolver.INSTANCE.resolveDisplayName(this.key);
        }

        public final TrackedItem resolveTrackedItemForLabel(String key, double amount, double value) {
            return new TrackedItem(key, amount, value);
        }

        public static TrackedItem copyWithDefaults(TrackedItem item, String key, double amount, double value, int mask, Object marker) {
            if ((mask & 1) != 0) {
                key = item.key;
            }
            if ((mask & 2) != 0) {
                amount = item.amount;
            }
            if ((mask & 4) != 0) {
                value = item.value;
            }
            return item.resolveTrackedItemForLabel(key, amount, value);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof TrackedItem that)) {
                return false;
            }
            return Objects.equals(this.key, that.key)
                && Double.compare(this.amount, that.amount) == 0
                && Double.compare(this.value, that.value) == 0;
        }

        @Override
        public int hashCode() {
            int result = this.key.hashCode();
            result = result * 31 + Double.hashCode(this.amount);
            return result * 31 + Double.hashCode(this.value);
        }

        @Override
        public String toString() {
            return "TrackedItem(key=" + this.key + ", amount=" + this.amount + ", value=" + this.value + ")";
        }
    }

    public static final class ResolvedItemTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final Set itemSet;
        public final Function1 function;

        public ResolvedItemTask(Set itemSet, Function1 function, Continuation continuation) {
            super(2, continuation);
            this.itemSet = itemSet;
            this.function = function;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            SkyblockItemIdResolver resolver = SkyblockItemIdResolver.INSTANCE;
            Map<Object, String> resolved = new LinkedHashMap<>(
                RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(this.itemSet, 10)), 16)
            );
            for (Object item : this.itemSet) {
                resolved.put(item, resolver.resolveIdFromDisplayName((String) item));
            }
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> LootValueTracker.ResolvedItemTask.processLookupMap(resolved, this.function)
            );
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new LootValueTracker.ResolvedItemTask(this.itemSet, this.function, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((LootValueTracker.ResolvedItemTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final CharSequence resolveTextForEntry(Entry entry) {
            return "\"" + entry.getKey() + "\" -> " + entry.getValue();
        }

        @SuppressWarnings("unchecked")
        public static final void processLookupMap(Map map, Function1 callback) {
            Map<Object, Object> newMappings = new LinkedHashMap<>();
            for (Entry<Object, Object> entry : ((Map<Object, Object>) map).entrySet()) {
                if (!LootValueTracker.getCacheMap().containsKey((String) entry.getKey())) {
                    newMappings.put(entry.getKey(), entry.getValue());
                }
            }
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                "Resolved item names: " + KotlinStdlib.joinToString(
                    newMappings.entrySet(), null, null, null, 0, null,
                    (Function1) entry -> LootValueTracker.ResolvedItemTask.resolveTextForEntry((Entry) entry), 31
                )
            );
            LootValueTracker.getCacheMap().putAll(map);
            callback.invoke(map);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
