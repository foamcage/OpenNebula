package zip.nebula.client.feature.economy.tracker;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.item.SkyBlockItemIconResolver;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class LootBaselineAndChatParser {
    private LootBaselineAndChatParser() {
    }

    public static final class ItemDisplayNameResolver {
        public static final ItemDisplayNameResolver INSTANCE = new ItemDisplayNameResolver();
        public static final HashMap<String, String> displayNameCache = new HashMap<>();

        public final String resolveDisplayName(String itemId) {
            String cached = displayNameCache.get(itemId);
            if (cached != null) {
                return cached;
            }

            String resolved = computeDisplayName(itemId);
            if (resolved != null) {
                displayNameCache.put(itemId, resolved);
                return resolved;
            }
            return NebulaRuntime.resolveTextAlt(itemId);
        }

        private static String computeDisplayName(String itemId) {
            if (Objects.equals(itemId, "COINS")) {
                return "Coins";
            }
            String formatted = SkyblockItemIdResolver.INSTANCE.formatEnchantmentId(itemId);
            if (formatted != null) {
                return formatted;
            }
            formatted = SkyblockItemIdResolver.INSTANCE.formatPetId(itemId);
            if (formatted != null) {
                return formatted;
            }
            formatted = SkyblockItemIdResolver.INSTANCE.formatShardId(itemId);
            if (formatted != null) {
                return formatted;
            }
            SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveEntries(itemId);
            if (apiItem == null || apiItem.getName() == null) {
                return null;
            }
            return NebulaRuntime.parseTextSecondary(apiItem.getName());
        }
    }

    public static final class InventoryBaselineTracker {
        private static final int SKYBLOCK_MENU_SLOT = 8;

        public static final InventoryBaselineTracker INSTANCE = new InventoryBaselineTracker();
        public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
        public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
        public static Map<String, Integer> lookupMap;
        public static SkyBlockProfileTracker.Stage nestedState = SkyBlockProfileTracker.Stage.UNKNOWN;
        public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

        public final Map<String, Integer> getLookupMap() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Inventory inventory = player != null ? player.getInventory() : null;
            SkyBlockProfileTracker.Stage currentStage = SkyBlockProfileTracker.INSTANCE.getEntry();
            if (currentStage != nestedState) {
                this.applyText("island changed from " + nestedState + " to " + currentStage);
                nestedState = currentStage;
                return MapsKt.emptyMap();
            }
            if (inventory == null) {
                invokeWithDefaults(this, "no player", 0L, 2, null);
                return MapsKt.emptyMap();
            }
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (screen != null) {
                invokeWithDefaults(this, "screen open (" + screen.getClass().getSimpleName() + ")", 0L, 2, null);
                return MapsKt.emptyMap();
            }
            if (!CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
                return MapsKt.emptyMap();
            }

            Map<String, Integer> currentCounts = scanInventoryItemCounts(inventory);
            Map<String, Integer> previousCounts = lookupMap;
            lookupMap = currentCounts;
            if (previousCounts == null) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "Inventory baseline taken: " + currentCounts.size() + " item types, " + CollectionsKt.sumOfInt(currentCounts.values()) + " items"
                );
                return MapsKt.emptyMap();
            }
            return computeNonZeroDiffs(previousCounts, currentCounts);
        }

        private static Map<String, Integer> scanInventoryItemCounts(Inventory inventory) {
            Map<String, Integer> counts = new HashMap<>();
            int size = inventory.getContainerSize();
            for (int slot = 0; slot < size; slot++) {
                if (slot == SKYBLOCK_MENU_SLOT) {
                    continue;
                }
                ItemStack stack = inventory.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                String itemId = SkyblockItemIdResolver.INSTANCE.resolveItemId(stack);
                if (itemId == null) {
                    continue;
                }
                SkyBlockItemIconResolver.INSTANCE.processText(itemId, stack);
                counts.merge(
                    itemId,
                    stack.getCount(),
                    (a, b) -> InventoryBaselineTracker.resolveIndex(
                        (Function2) (x, y) -> KotlinReflectBridge.unboxInt(x) + KotlinReflectBridge.unboxInt(y), a, b
                    )
                );
            }
            return counts;
        }

        private static Map<String, Integer> computeNonZeroDiffs(Map<String, Integer> previous, Map<String, Integer> current) {
            Iterable<String> allKeys = SetsKt.plus(previous.keySet(), current.keySet());
            Map<String, Integer> diffs = new LinkedHashMap<>(
                RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(allKeys, 10)), 16)
            );
            for (String key : allKeys) {
                int nowCount = current.getOrDefault(key, 0);
                int prevCount = previous.getOrDefault(key, 0);
                int delta = nowCount - prevCount;
                if (delta != 0) {
                    diffs.put(key, delta);
                }
            }
            return diffs;
        }

        public final void processText(String reason, long cooldownDuration) {
            boolean timerActive = !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null);
            if (lookupMap != null || (KotlinStdlib.durationCompare(cooldownDuration, PRIMARY_TIMEOUT_DURATION) > 0 && !timerActive)) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "Inventory baseline dropped: " + reason + ", next one in " + KotlinStdlib.durationToString(cooldownDuration)
                );
            }
            lookupMap = null;
            if (KotlinStdlib.durationCompare(cooldownDuration, cooldownTimer.getRemainingDuration()) > 0) {
                cooldownTimer.setBaseDuration(cooldownDuration);
                cooldownTimer.reset();
            }
        }

        public static final Integer resolveIndex(Function2 block, Object obj, Object obj2) {
            return (Integer) block.invoke(obj, obj2);
        }

        public static void invokeWithDefaults(InventoryBaselineTracker tracker, String reason, long duration, int mask, Object marker) {
            if ((mask & 2) != 0) {
                duration = PRIMARY_TIMEOUT_DURATION;
            }
            tracker.processText(reason, duration);
        }

        public final void applyText(String reason) {
            this.processText(reason, TIMEOUT_DURATION);
        }
    }

    public static final class RareDropChatParser {
        public static final RareDropChatParser INSTANCE = new RareDropChatParser();
        public static final Regex MATCH_PATTERN = new Regex(
            "^(?:RARE DROP!|VERY RARE DROP!|CRAZY RARE DROP!|INSANE DROP!|PRAY TO RNGESUS DROP!|RNGESUS INCARNATE!)\\s+(.+)$"
        );
        public static final Regex MATCH_PATTERN_PRIMARY = new Regex("\\s*\\(\\+[\\d,.]+%?[^)]*?Magic Find!?\\)$");
        public static final Regex MATCH_PATTERN_SECONDARY = new Regex("^(\\d[\\d,]*)x\\s+(.+)$");
        public static final Regex MATCH_PATTERN_FALLBACK = new Regex("^(.+?)\\s+x(\\d[\\d,]*)$");

        public final Drop parseText(String message) {
            MatchResult match = MATCH_PATTERN.matchEntire(StringsKt.trim(message).toString());
            if (match == null) {
                return null;
            }
            List<String> groups = match.getGroupValues();
            if (groups == null || groups.get(1) == null) {
                return null;
            }

            String cleaned = normalizeDropBody(groups.get(1));
            MatchResult prefixQtyMatch = MATCH_PATTERN_SECONDARY.matchEntire(cleaned);
            if (prefixQtyMatch != null) {
                return this.resolveDropForLabel(prefixQtyMatch.getGroupValues().get(2), prefixQtyMatch.getGroupValues().get(1));
            }

            MatchResult suffixQtyMatch = MATCH_PATTERN_FALLBACK.matchEntire(cleaned);
            if (suffixQtyMatch != null) {
                return this.resolveDropForLabel(suffixQtyMatch.getGroupValues().get(1), suffixQtyMatch.getGroupValues().get(2));
            }

            return cleaned.isEmpty() ? null : new Drop(cleaned, 1);
        }

        private static String normalizeDropBody(String rawBody) {
            String cleaned = StringsKt.trim(MATCH_PATTERN_PRIMARY.replace(rawBody, "")).toString();
            if (cleaned.startsWith("You dug out ")) {
                cleaned = StringsKt.removeSuffix(StringsKt.removePrefix(cleaned, "You dug out "), "!");
                cleaned = StringsKt.removePrefix(StringsKt.removePrefix(cleaned, "an "), "a ");
            }
            if (cleaned.startsWith("(") && cleaned.endsWith(")")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1);
            }
            return StringsKt.trim(StringsKt.removePrefix(cleaned, "\u25c6")).toString();
        }

        private Drop resolveDropForLabel(String rawName, String rawAmount) {
            String name = StringsKt.trim(rawName).toString();
            Integer parsedAmount = StringsKt.toIntOrNull(rawAmount.replace(",", ""));
            return new Drop(name, parsedAmount != null ? parsedAmount : 1);
        }

        public static final class Drop {
            public final String name;
            public final int amount;

            public Drop(String name, int amount) {
                this.name = name;
                this.amount = amount;
            }

            public final String getName() {
                return this.name;
            }

            public final int getAmount() {
                return this.amount;
            }

            @Override
            public String toString() {
                return "Drop(name=" + this.name + ", amount=" + this.amount + ")";
            }

            @Override
            public int hashCode() {
                return this.name.hashCode() * 31 + Integer.hashCode(this.amount);
            }

            @Override
            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                if (!(other instanceof Drop that)) {
                    return false;
                }
                return Objects.equals(this.name, that.name) && this.amount == that.amount;
            }
        }
    }
}
