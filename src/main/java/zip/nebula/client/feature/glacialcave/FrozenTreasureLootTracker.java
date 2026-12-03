package zip.nebula.client.feature.glacialcave;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;

public final class FrozenTreasureLootTracker {
    public static final FrozenTreasureLootTracker INSTANCE = new FrozenTreasureLootTracker();

    public enum LootRarity {
        RARE(3, "Rare"),
        UNCOMMON(2, "Uncommon"),
        COMMON(1, "Common");

        public final int sortWeight;
        public final String label;

        LootRarity(int sortWeight, String label) {
            this.sortWeight = sortWeight;
            this.label = label;
        }
    }

    private record ParsedDrop(String itemName, int quantity) {
    }

    private static final Pattern TREASURE_FOUND_PATTERN = Pattern.compile(
        "(?i).*FROZEN\\s+TREASURE!\\s*You\\s+found\\s+(.+?)!?\\s*$"
    );
    private static final Pattern SUFFIX_QTY_PATTERN = Pattern.compile("^(.*?)\\s*[xX\u00d7]\\s*(\\d+)$");
    private static final Pattern PREFIX_QTY_PATTERN = Pattern.compile("^(\\d+)\\s*[xX\u00d7]?\\s+(.+)$");

    private static final Map<String, LootRarity> LOOT_CATALOG = new LinkedHashMap<>();
    private static final Map<String, String> CANONICAL_NAMES = new LinkedHashMap<>();

    static {
        registerCatalogItem("Glacial Talisman", LootRarity.RARE);
        registerCatalogItem("Glacial Fragment", LootRarity.RARE);
        registerCatalogItem("Enchanted Packed Ice", LootRarity.RARE);
        registerCatalogItem("Red Gift", LootRarity.RARE);
        registerCatalogItem("Einary's Red Hoodie", LootRarity.RARE);
        registerCatalogItem("Frozen Bait", LootRarity.RARE);
        registerCatalogItem("Glowy Chum Bait", LootRarity.RARE);

        registerCatalogItem("Green Gift", LootRarity.UNCOMMON);
        registerCatalogItem("Enchanted Ice", LootRarity.UNCOMMON);
        registerCatalogItem("Packed Ice", LootRarity.UNCOMMON);
        registerCatalogItem("Hunk of Blue Ice", LootRarity.UNCOMMON);
        registerCatalogItem("Hunk of Ice", LootRarity.UNCOMMON);
        registerCatalogItem("Volcanic Rock", LootRarity.UNCOMMON);
        registerCatalogItem("Party Gift", LootRarity.UNCOMMON);

        registerCatalogItem("White Gift", LootRarity.COMMON);
        registerCatalogItem("Ice Bait", LootRarity.COMMON);
        registerCatalogItem("Snow", LootRarity.COMMON);
        registerCatalogItem("Ice", LootRarity.COMMON);
        registerCatalogItem("Enchanted Snow Block", LootRarity.COMMON);
    }

    private static void registerCatalogItem(String name, LootRarity rarity) {
        String key = name.toLowerCase(Locale.ROOT);
        LOOT_CATALOG.put(key, rarity);
        CANONICAL_NAMES.put(key, name);
    }

    private final ConcurrentHashMap<String, Integer> lootCounts = new ConcurrentHashMap<>();
    private final AtomicInteger totalFound = new AtomicInteger(0);
    private final AtomicInteger rareFound = new AtomicInteger(0);
    private final AtomicInteger resurfaceEvents = new AtomicInteger(0);
    private final AtomicLong sessionStartMs = new AtomicLong(0L);
    private volatile String lastLootName = "";

    private FrozenTreasureLootTracker() {
    }

    @Subscribe
    public final void onChatReceive(ChatEvent.Receive event) {
        if (event == null || event.getMessage() == null) {
            return;
        }
        this.parseChatLine(event.getMessage().getString());
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent event) {
        // Keep cumulative loot counts across lobby swaps; macro resets transient caches separately.
    }

    public boolean parseChatLine(String rawMessage) {
        if (rawMessage == null || rawMessage.isEmpty()) {
            return false;
        }
        String clean = FrozenTreasureScanner.stripFormatting(rawMessage);
        if (clean.isEmpty()) {
            return false;
        }

        String lower = clean.toLowerCase(Locale.ROOT);
        if (lower.contains("speed boost") && lower.contains("expired")) {
            FrozenTreasureMacroFeature.INSTANCE.onRogueSwordExpiredChat();
        } else if (lower.contains("not enough mana") || lower.contains("don't have enough mana")) {
            FrozenTreasureMacroFeature.INSTANCE.onRogueSwordLowManaChat();
        }
        if (lower.contains("explosion from mount jerry") && lower.contains("glacial cave")) {
            this.resurfaceEvents.incrementAndGet();
            FrozenTreasureMacroFeature.INSTANCE.onMountJerryCrack();
            return true;
        }

        Matcher matcher = TREASURE_FOUND_PATTERN.matcher(clean);
        if (!matcher.matches()) {
            return false;
        }

        ParsedDrop drop = extractDroppedItem(matcher.group(1));
        if (drop == null) {
            return false;
        }
        this.recordDrop(drop);
        FrozenTreasureMacroFeature.INSTANCE.onTreasureFoundChat(drop.itemName());
        return true;
    }

    private static ParsedDrop extractDroppedItem(String rawPayload) {
        String payload = rawPayload.trim();
        while (payload.endsWith("!") || payload.endsWith(".")) {
            payload = payload.substring(0, payload.length() - 1).trim();
        }
        if (payload.isEmpty()) {
            return null;
        }

        int quantity = 1;
        String itemName = payload;
        Matcher suffixMatcher = SUFFIX_QTY_PATTERN.matcher(payload);
        if (suffixMatcher.matches()) {
            itemName = suffixMatcher.group(1).trim();
            quantity = parsePositiveInt(suffixMatcher.group(2), 1);
        } else {
            Matcher prefixMatcher = PREFIX_QTY_PATTERN.matcher(payload);
            if (prefixMatcher.matches()) {
                quantity = parsePositiveInt(prefixMatcher.group(1), 1);
                itemName = prefixMatcher.group(2).trim();
            }
        }

        String normalized = itemName.replaceAll("(?i)^an?\\s+", "").replaceAll("\\s+", " ").trim();
        return normalized.isEmpty() ? null : new ParsedDrop(normalized, quantity);
    }

    private void recordDrop(ParsedDrop drop) {
        String normalizedKey = drop.itemName().toLowerCase(Locale.ROOT);
        String canonical = CANONICAL_NAMES.getOrDefault(normalizedKey, drop.itemName());
        LootRarity rarity = LOOT_CATALOG.getOrDefault(normalizedKey, LootRarity.COMMON);

        this.sessionStartMs.compareAndSet(0L, System.currentTimeMillis());
        this.totalFound.incrementAndGet();
        if (rarity == LootRarity.RARE) {
            this.rareFound.addAndGet(drop.quantity());
        }
        this.lootCounts.merge(canonical, drop.quantity(), Integer::sum);
        this.lastLootName = drop.quantity() > 1 ? canonical + " x" + drop.quantity() : canonical;
    }

    private static int parsePositiveInt(String text, int fallback) {
        try {
            int parsed = Integer.parseInt(text);
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public void markSessionActive() {
        this.sessionStartMs.compareAndSet(0L, System.currentTimeMillis());
    }

    public void resetSession() {
        this.lootCounts.clear();
        this.totalFound.set(0);
        this.rareFound.set(0);
        this.resurfaceEvents.set(0);
        this.sessionStartMs.set(0L);
        this.lastLootName = "";
    }

    public int getTotalFound() {
        return this.totalFound.get();
    }

    public int getRareFound() {
        return this.rareFound.get();
    }

    public int getResurfaceEvents() {
        return this.resurfaceEvents.get();
    }

    public String getLastLootName() {
        return this.lastLootName;
    }

    public long getSessionDurationMs() {
        long start = this.sessionStartMs.get();
        if (start <= 0L) {
            return 0L;
        }
        return Math.max(0L, System.currentTimeMillis() - start);
    }

    public double getTreasuresPerHour() {
        int total = this.totalFound.get();
        if (total <= 0) {
            return 0.0;
        }
        long elapsedMs = Math.max(1000L, this.getSessionDurationMs());
        return (double) total * 3_600_000.0 / (double) elapsedMs;
    }

    public LootRarity getRarity(String itemName) {
        if (itemName == null) {
            return LootRarity.COMMON;
        }
        return LOOT_CATALOG.getOrDefault(itemName.toLowerCase(Locale.ROOT), LootRarity.COMMON);
    }

    public Map<String, Integer> getLootCountsSnapshot() {
        return new LinkedHashMap<>(this.lootCounts);
    }

    public List<Map.Entry<String, Integer>> getTopLootEntries(int limit) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(this.lootCounts.entrySet());
        entries.sort(
            Comparator.<Map.Entry<String, Integer>>comparingInt(e -> this.getRarity(e.getKey()).sortWeight)
                .reversed()
                .thenComparing(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue).reversed())
                .thenComparing(Map.Entry::getKey)
        );
        if (entries.size() > limit) {
            return new ArrayList<>(entries.subList(0, limit));
        }
        return entries;
    }

    public String formatTopLootSummary(int limit) {
        List<Map.Entry<String, Integer>> top = this.getTopLootEntries(limit);
        if (top.isEmpty()) {
            return "None yet";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < top.size(); i++) {
            Map.Entry<String, Integer> entry = top.get(i);
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append(" x").append(entry.getValue());
        }
        return sb.toString();
    }

    public static Map<String, LootRarity> getLootCatalog() {
        return new LinkedHashMap<>(LOOT_CATALOG);
    }
}
