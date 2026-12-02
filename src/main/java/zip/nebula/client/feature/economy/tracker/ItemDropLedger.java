package zip.nebula.client.feature.economy.tracker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.feature.economy.bazaar.RecipeCompressionGraph;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ItemDropLedger {
    private static final long SACK_SETTLE_DELAY_MS = 2_000L;
    private static final long NO_SACK_TIMEOUT_MS = 40_000L;
    private static final long EXPECTATION_EXPIRY_MS = 60_000L;

    public final Function1 transformCallback;
    public final List items;
    public final HashMap entryMap;
    public final List primaryItems;

    public ItemDropLedger(Function1 transformCallback) {
        this.transformCallback = transformCallback;
        this.items = new ArrayList();
        this.entryMap = new HashMap();
        this.primaryItems = new ArrayList();
    }

    public static final CharSequence resolveCharSequence(long nowMs, ItemDropLedger.PrimaryNamedEntry entry) {
        long ageSeconds = (nowMs - entry.getPrimaryTimestamp()) / 1000L;
        return entry.getText() + " " + entry.getTimestamp() + " (" + ageSeconds + "s)";
    }

    public static final boolean isState(ItemDropLedger.PrimaryNamedEntry entry) {
        return entry.getTimestamp() <= 0L;
    }

    public final void processTarget() {
        if (!this.items.isEmpty() || !this.entryMap.isEmpty() || !this.primaryItems.isEmpty()) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                "Item ledger cleared. " + this.formatText(System.currentTimeMillis()).replace("\n", ", ")
            );
        }
        this.items.clear();
        this.entryMap.clear();
        this.primaryItems.clear();
    }

    public final void registerText(String itemId, int amount, long nowMs) {
        RecipeCompressionGraph.Family family = (RecipeCompressionGraph.Family) this.transformCallback.invoke(itemId);
        long rootUnits = (long) amount * family.getFactor();
        this.primaryItems.add(new ItemDropLedger.PrimaryNamedEntry(itemId, family.getRoot(), rootUnits, nowMs));
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Expecting RNG drop " + amount + "x " + itemId + " (" + rootUnits + " " + family.getRoot() + "), counts in 60000ms unless a gain covers it"
        );
    }

    public static final CharSequence resolveCharSequence(Pair pair) {
        return pair.getFirst() + " " + pair.getSecond();
    }

    public final String formatText(long nowMs) {
        StringBuilder sb = new StringBuilder();
        CharSequence pendingStr = KotlinStdlib.joinToString(
            this.items, null, null, null, 0, null,
            (Function1) entry -> ItemDropLedger.resolveCharSequenceAlt(nowMs, (ItemDropLedger.NamedEntry) entry), 31
        );
        sb.append("Pending inventory: ").append(pendingStr.length() == 0 ? "none" : pendingStr).append('\n');

        CharSequence debtsStr = KotlinStdlib.joinToString(
            this.entryMap.entrySet(), null, null, null, 0, null,
            (Function1) entry -> ItemDropLedger.getCharSequence((Entry) entry), 31
        );
        sb.append("Debts: ").append(debtsStr.length() == 0 ? "none" : debtsStr).append('\n');

        CharSequence rngStr = KotlinStdlib.joinToString(
            this.primaryItems, null, null, null, 0, null,
            (Function1) entry -> ItemDropLedger.resolveCharSequence(nowMs, (ItemDropLedger.PrimaryNamedEntry) entry), 31
        );
        sb.append("RNG expectations: ").append(rngStr.length() == 0 ? "none" : rngStr);
        return sb.toString();
    }

    public static final boolean isItems(List list) {
        return list.isEmpty();
    }

    public final List resolveItems(long nowMs) {
        List gains = CollectionsKt.toMutableList(this.resolveItems(this.resolveItemsSecondary(nowMs), nowMs));
        for (Object item : this.primaryItems) {
            ItemDropLedger.PrimaryNamedEntry entry = (ItemDropLedger.PrimaryNamedEntry) item;
            if (entry.getTimestamp() > 0L) {
                gains.add(new ItemDropLedger.Gain(entry.getText(), entry.getTimestamp()));
            }
        }
        this.processTarget();
        return gains;
    }

    private List resolveItems(List changes, long nowMs) {
        List<ItemDropLedger.Gain> gains = new ArrayList<>();
        Map<String, List<Pair>> byFamily = this.groupChangesByRootFamily(changes);

        for (Entry<String, List<Pair>> familyEntry : byFamily.entrySet()) {
            String familyKey = familyEntry.getKey();
            Map<String, Long> itemRootUnits = this.computeItemRootUnits(familyEntry.getValue());
            long netUnits = CollectionsKt.sumOfLong(itemRootUnits.values());
            String formatted = KotlinStdlib.joinToString(
                itemRootUnits.entrySet(), null, null, null, 0, null,
                (Function1) entry -> ItemDropLedger.getCharSequencePrimary((Entry) entry), 31
            );

            if (netUnits < 0L) {
                this.recordFamilyDebt(familyKey, netUnits, formatted, nowMs);
            } else if (netUnits == 0L) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary("Family " + familyKey + " net 0 (" + formatted + "), items only moved");
            } else {
                this.settlePositiveFamilyGain(familyKey, netUnits, itemRootUnits, formatted, gains);
            }
        }
        return gains;
    }

    private Map<String, List<Pair>> groupChangesByRootFamily(List changes) {
        Map<String, List<Pair>> grouped = new LinkedHashMap<>();
        for (Object item : changes) {
            Pair pair = (Pair) item;
            RecipeCompressionGraph.Family family = (RecipeCompressionGraph.Family) this.transformCallback.invoke(pair.getFirst());
            grouped.computeIfAbsent(family.getRoot(), k -> new ArrayList<>()).add(pair);
        }
        return grouped;
    }

    private Map<String, Long> computeItemRootUnits(List<Pair> familyChanges) {
        Map<String, Long> itemUnits = new HashMap<>();
        for (Pair pair : familyChanges) {
            String itemId = (String) pair.component1();
            long delta = ((Number) pair.component2()).longValue();
            long factor = ((RecipeCompressionGraph.Family) this.transformCallback.invoke(itemId)).getFactor();
            itemUnits.merge(
                itemId,
                delta * factor,
                (a, b) -> ItemDropLedger.resolveTimestamp(
                    (Function2) (x, y) -> KotlinReflectBridge.unboxLong(x) + KotlinReflectBridge.unboxLong(y), a, b
                )
            );
        }
        return itemUnits;
    }

    @SuppressWarnings("unchecked")
    private void recordFamilyDebt(String familyKey, long netUnits, String formatted, long nowMs) {
        List<ItemDropLedger.StateData> debts = (List<ItemDropLedger.StateData>) this.entryMap.computeIfAbsent(
            familyKey, k -> new ArrayList<>()
        );
        debts.add(new ItemDropLedger.StateData(-netUnits, nowMs));
        long totalDebt = sumStateDataUnits(debts);
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Family " + familyKey + " net " + netUnits + " (" + formatted + "), added as debt for 60000ms, total debt " + totalDebt
        );
    }

    @SuppressWarnings("unchecked")
    private void settlePositiveFamilyGain(
        String familyKey,
        long initialNetUnits,
        Map<String, Long> itemRootUnits,
        String formatted,
        List<ItemDropLedger.Gain> outGains
    ) {
        long remainingAfterDebt = this.absorbFamilyDebt(familyKey, initialNetUnits);
        if (remainingAfterDebt <= 0L) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                "Family " + familyKey + " net +" + initialNetUnits + " (" + formatted + "), fully absorbed by debt"
            );
            return;
        }

        long uncoveredByRng = this.absorbExpectedRngDrops(familyKey, remainingAfterDebt);
        String dominantKey = findDominantItemKey(itemRootUnits);
        ItemDropLedger.Gain gain = new ItemDropLedger.Gain(dominantKey, remainingAfterDebt);
        long debtPaid = initialNetUnits - remainingAfterDebt;
        long rngCovered = remainingAfterDebt - uncoveredByRng;

        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Family " + familyKey + " net +" + initialNetUnits + " (" + formatted + "), "
                + debtPaid + " paid debt, " + rngCovered + " covered RNG drops, gain "
                + remainingAfterDebt + " root units as " + gain.getKey()
        );
        outGains.add(gain);
    }

    @SuppressWarnings("unchecked")
    private long absorbFamilyDebt(String familyKey, long netUnits) {
        List<ItemDropLedger.StateData> debts = (List<ItemDropLedger.StateData>) this.entryMap.get(familyKey);
        if (debts == null) {
            return netUnits;
        }
        long remaining = netUnits;
        for (ItemDropLedger.StateData debt : debts) {
            long absorbed = Math.min(debt.getTimestamp(), remaining);
            debt.setTimestamp(debt.getTimestamp() - absorbed);
            remaining -= absorbed;
        }
        CollectionsKt.removeAll(debts, (Function1) stateData -> ItemDropLedger.isStateAlt((ItemDropLedger.StateData) stateData));
        return remaining;
    }

    @SuppressWarnings("unchecked")
    private long absorbExpectedRngDrops(String familyKey, long remainingUnits) {
        long uncovered = remainingUnits;
        for (ItemDropLedger.PrimaryNamedEntry entry : (Iterable<ItemDropLedger.PrimaryNamedEntry>) this.primaryItems) {
            if (Objects.equals(entry.getPrimaryText(), familyKey)) {
                long matched = Math.min(entry.getTimestamp(), uncovered);
                entry.setTimestamp(entry.getTimestamp() - matched);
                uncovered -= matched;
            }
        }
        CollectionsKt.removeAll(this.primaryItems, (Function1) entry -> ItemDropLedger.isState((ItemDropLedger.PrimaryNamedEntry) entry));
        return uncovered;
    }

    private static String findDominantItemKey(Map<String, Long> itemRootUnits) {
        Iterator<Entry<String, Long>> iterator = itemRootUnits.entrySet().iterator();
        if (!iterator.hasNext()) {
            throw new NoSuchElementException();
        }
        Entry<String, Long> best = iterator.next();
        long bestVal = best.getValue();
        while (iterator.hasNext()) {
            Entry<String, Long> candidate = iterator.next();
            long candidateVal = candidate.getValue();
            if (bestVal < candidateVal) {
                best = candidate;
                bestVal = candidateVal;
            }
        }
        return best.getKey();
    }

    private static long sumStateDataUnits(Iterable<?> entries) {
        long total = 0L;
        for (Object item : entries) {
            total += ((ItemDropLedger.StateData) item).getTimestamp();
        }
        return total;
    }

    public static final CharSequence resolveCharSequencePrimary(Pair pair) {
        return pair.getFirst() + " " + pair.getSecond();
    }

    public static final CharSequence getCharSequence(Entry entry) {
        String key = (String) entry.getKey();
        long total = sumStateDataUnits((List<?>) entry.getValue());
        return key + " " + total;
    }

    public final List resolveItemsPrimary(long nowMs) {
        List<ItemDropLedger.Gain> gains = new ArrayList<>();
        this.settleStalePendingInventory(nowMs, gains);
        this.expireStaleRngExpectations(nowMs, gains);
        this.expireStaleFamilyDebts(nowMs);
        return gains;
    }

    @SuppressWarnings("unchecked")
    private void settleStalePendingInventory(long nowMs, List<ItemDropLedger.Gain> outGains) {
        ItemDropLedger.NamedEntry oldest = (ItemDropLedger.NamedEntry) CollectionsKt.firstOrNull(this.items);
        if (oldest == null || nowMs - oldest.getPrimaryTimestamp() < NO_SACK_TIMEOUT_MS) {
            return;
        }
        List settledChanges = this.resolveItemsSecondary(nowMs - SACK_SETTLE_DELAY_MS);
        String summary = KotlinStdlib.joinToString(
            settledChanges, null, null, null, 0, null,
            (Function1) pair -> ItemDropLedger.resolveCharSequence((Pair) pair), 31
        );
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "No sack message for 40000ms, settling " + settledChanges.size() + " inventory change(s) alone: " + summary
        );
        CollectionsKt.addAll(outGains, this.resolveItems(settledChanges, nowMs));
    }

    @SuppressWarnings("unchecked")
    private void expireStaleRngExpectations(long nowMs, List<ItemDropLedger.Gain> outGains) {
        List<ItemDropLedger.PrimaryNamedEntry> expiredEntries = new ArrayList<>();
        for (Object item : this.primaryItems) {
            ItemDropLedger.PrimaryNamedEntry entry = (ItemDropLedger.PrimaryNamedEntry) item;
            if (nowMs - entry.getPrimaryTimestamp() >= EXPECTATION_EXPIRY_MS) {
                expiredEntries.add(entry);
            }
        }
        CollectionsKt.removeAll(this.primaryItems, CollectionsKt.toSet(expiredEntries));

        for (ItemDropLedger.PrimaryNamedEntry entry : expiredEntries) {
            if (entry.getTimestamp() > 0L) {
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "RNG drop " + entry.getText() + " never showed up in inventory or sacks, counting "
                        + entry.getTimestamp() + " " + entry.getPrimaryText()
                );
                outGains.add(new ItemDropLedger.Gain(entry.getText(), entry.getTimestamp()));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void expireStaleFamilyDebts(long nowMs) {
        for (Entry<String, List<ItemDropLedger.StateData>> entry : ((Map<String, List<ItemDropLedger.StateData>>) this.entryMap).entrySet()) {
            String familyKey = entry.getKey();
            List<ItemDropLedger.StateData> debts = entry.getValue();
            List<ItemDropLedger.StateData> expiredDebts = new ArrayList<>();
            for (ItemDropLedger.StateData stateData : debts) {
                if (nowMs - stateData.getPrimaryTimestamp() >= EXPECTATION_EXPIRY_MS) {
                    expiredDebts.add(stateData);
                }
            }
            if (!expiredDebts.isEmpty()) {
                long expiredTotal = sumStateDataUnits(expiredDebts);
                ProfitTrackerLogger.INSTANCE.logProfitPrimary(
                    "Debt of " + expiredTotal + " " + familyKey + " expired, later gains of it count again"
                );
            }
            CollectionsKt.removeAll(debts, CollectionsKt.toSet(expiredDebts));
        }
        CollectionsKt.removeAll(this.entryMap.values(), (Function1) list -> ItemDropLedger.isItems((List) list));
    }

    public static final CharSequence getCharSequencePrimary(Entry entry) {
        return entry.getKey() + " " + entry.getValue();
    }

    public static final CharSequence getCharSequenceSecondary(Entry entry) {
        return entry.getKey() + " " + entry.getValue();
    }

    @SuppressWarnings("unchecked")
    private List resolveItemsSecondary(long cutoffMs) {
        List<ItemDropLedger.NamedEntry> settled = new ArrayList<>();
        List<ItemDropLedger.NamedEntry> remaining = new ArrayList<>();
        for (Object item : this.items) {
            ItemDropLedger.NamedEntry namedEntry = (ItemDropLedger.NamedEntry) item;
            if (namedEntry.getPrimaryTimestamp() <= cutoffMs) {
                settled.add(namedEntry);
            } else {
                remaining.add(namedEntry);
            }
        }
        this.items.clear();
        CollectionsKt.addAll(this.items, remaining);

        List<Pair<String, Long>> pairs = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(settled, 10));
        for (ItemDropLedger.NamedEntry entry : settled) {
            pairs.add(TuplesKt.to(entry.getText(), entry.getTimestamp()));
        }
        return pairs;
    }

    @SuppressWarnings("unchecked")
    public final List resolveItemsAlt(Map map, long nowMs) {
        List inventoryChanges = this.resolveItemsSecondary(nowMs - SACK_SETTLE_DELAY_MS);
        String sackSummary = KotlinStdlib.joinToString(
            map.entrySet(), null, null, null, 0, null,
            (Function1) entry -> ItemDropLedger.getCharSequenceSecondary((Entry) entry), 31
        );
        String invSummary = KotlinStdlib.joinToString(
            inventoryChanges, null, null, null, 0, null,
            (Function1) pair -> ItemDropLedger.resolveCharSequencePrimary((Pair) pair), 31
        );
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Settling sack message " + sackSummary + " with " + inventoryChanges.size() + " inventory change(s): " + invSummary
        );

        List<Pair<String, Long>> sackPairs = new ArrayList<>(map.size());
        for (Entry<Object, Object> entry : ((Map<Object, Object>) map).entrySet()) {
            String key = (String) entry.getKey();
            long count = ((Number) entry.getValue()).intValue();
            sackPairs.add(TuplesKt.to(key, count));
        }
        List combined = CollectionsKt.plus((Collection) inventoryChanges, sackPairs);
        return this.resolveItems(combined, nowMs);
    }

    public static final boolean isStateAlt(ItemDropLedger.StateData stateData) {
        return stateData.getTimestamp() <= 0L;
    }

    @SuppressWarnings("unchecked")
    public final void registerTextPrimary(String itemId, int delta, long nowMs) {
        this.items.add(new ItemDropLedger.NamedEntry(itemId, (long) delta, nowMs));
        String sign = delta > 0 ? "+" : "";
        ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Inventory " + sign + delta + " " + itemId + " (" + this.items.size() + " pending)"
        );
    }

    public static final Long resolveTimestamp(Function2 block, Object obj, Object obj2) {
        return (Long) block.invoke(obj, obj2);
    }

    public static final CharSequence resolveCharSequenceAlt(long nowMs, ItemDropLedger.NamedEntry namedEntry) {
        long ageSeconds = (nowMs - namedEntry.getPrimaryTimestamp()) / 1000L;
        return namedEntry.getText() + " " + namedEntry.getTimestamp() + " (" + ageSeconds + "s)";
    }

    public static final class NamedEntry {
        public final String text;
        public final long timestamp;
        public final long primaryTimestamp;

        public NamedEntry(String text, long timestamp, long primaryTimestamp) {
            this.text = text;
            this.timestamp = timestamp;
            this.primaryTimestamp = primaryTimestamp;
        }

        public final String getText() {
            return this.text;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final long getPrimaryTimestamp() {
            return this.primaryTimestamp;
        }
    }

    public static final class Gain {
        public final String key;
        public final long rootUnits;

        public Gain(String key, long rootUnits) {
            this.key = key;
            this.rootUnits = rootUnits;
        }

        public final String getKey() {
            return this.key;
        }

        public final long getRootUnits() {
            return this.rootUnits;
        }

        @Override
        public String toString() {
            return "Gain(key=" + this.key + ", rootUnits=" + this.rootUnits + ")";
        }

        @Override
        public int hashCode() {
            return this.key.hashCode() * 31 + Long.hashCode(this.rootUnits);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ItemDropLedger.Gain that)) {
                return false;
            }
            return Objects.equals(this.key, that.key) && this.rootUnits == that.rootUnits;
        }
    }

    public static final class StateData {
        public long timestamp;
        public final long primaryTimestamp;

        public StateData(long timestamp, long primaryTimestamp) {
            this.timestamp = timestamp;
            this.primaryTimestamp = primaryTimestamp;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }

        public final long getPrimaryTimestamp() {
            return this.primaryTimestamp;
        }
    }

    public static final class PrimaryNamedEntry {
        public final String text;
        public final String primaryText;
        public long timestamp;
        public final long primaryTimestamp;

        public PrimaryNamedEntry(String text, String primaryText, long timestamp, long primaryTimestamp) {
            this.text = text;
            this.primaryText = primaryText;
            this.timestamp = timestamp;
            this.primaryTimestamp = primaryTimestamp;
        }

        public final String getText() {
            return this.text;
        }

        public final String getPrimaryText() {
            return this.primaryText;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }

        public final long getPrimaryTimestamp() {
            return this.primaryTimestamp;
        }
    }
}
