package zip.nebula.client.feature.mining.mineshaft.step;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.NamedStorageEntry;
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftStasherClient;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseKeyStorageScanner;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftKeySlotRef;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftStorageKeyPlan;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionTracker;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class MineshaftFetchKeysStep extends AbstractMineshaftStep {

    public static final MineshaftFetchKeysStep.Companion COMPANION = new MineshaftFetchKeysStep.Companion(null);

    public final Set entries;
    public final String text;
    public final MineshaftSessionTracker mineshaftSessionTracker;
    public boolean enabled;
    public final LinkedHashMap orderedMap;
    public final LinkedHashMap secondaryOrderedMap;
    public Set secondaryEntries;
    public List items;
    public MineshaftStasherClient mineshaftStasherClient;
    public Map altEntries;
    public int count;

    public MineshaftFetchKeysStep(MineshaftRunState mineshaftRunState, Set entries2, String text2) {
        super(mineshaftRunState);
        this.entries = entries2;
        this.text = text2;
        this.mineshaftSessionTracker = mineshaftRunState.getCorpseInventoryTracker();
        this.orderedMap = new LinkedHashMap();
        this.secondaryOrderedMap = new LinkedHashMap();
        this.secondaryEntries = SetsKt.emptySet();
        this.items = CollectionsKt.emptyList();
        this.altEntries = MapsKt.emptyMap();
    }

    @Override
    public void resetTask() {
        this.enabled = false;
        this.orderedMap.clear();
        this.secondaryOrderedMap.clear();
        this.secondaryEntries = SetsKt.emptySet();
        this.items = CollectionsKt.emptyList();
        this.mineshaftStasherClient = null;
        this.count = 0;
    }

    @Override
    public void stopTask() {
        MineshaftStasherClient activeClient = this.mineshaftStasherClient;
        if (activeClient == null) {
            return;
        }
        this.mineshaftStasherClient = null;
        this.updateMineshaftSession(activeClient, "stopped");
        String took = activeClient.getTook();
        if (took != null) {
            this.updateSecondaryOrdered(took);
        }
    }

    @Override
    public MineshaftStepOutcome tickTask() {
        MineshaftStepOutcome outcome = this.resolveEnabled();
        if (outcome == MineshaftStepOutcome.RUNNING) {
            return outcome;
        }
        MineshaftCorpseDetector.INSTANCE.updateStateFallback();
        String statusText = this.mineshaftSessionTracker.getText();
        this.setStatusReason(statusText != null ? statusText : "");
        this.resetTask();
        return outcome;
    }

    private MineshaftStepOutcome resolveEnabled() {
        if (!this.enabled) {
            return this.resolveEnabledSecondary();
        }
        MineshaftStasherClient activeClient = this.mineshaftStasherClient;
        return activeClient != null ? this.resolveRunning(activeClient) : this.resolveRunning();
    }

    private MineshaftStepOutcome resolveEnabledSecondary() {
        this.enabled = true;
        ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        this.populateTargetCorpseMap(shaftFactsAlt);
        if (this.orderedMap.isEmpty()) {
            return this.findOrderedMap(null, false);
        }
        MineshaftStorageKeyPlan state = CorpseKeyStorageScanner.INSTANCE.getState();
        if (state == null) {
            this.recordMissingForAllOrdered("the Storage overlay is off, so storage shows none");
        } else if (!state.isEnabled()) {
            this.recordMissingForAllOrdered("storage isn't fully read, open your Storage once");
        } else {
            this.processMineshaftStorage(state);
        }
        return this.items.isEmpty() ? this.findOrderedMap(null, false) : MineshaftStepOutcome.RUNNING;
    }

    private void populateTargetCorpseMap(ShaftFacts shaftFactsAlt) {
        List presentTiers = new ArrayList();
        for (Object item : this.entries) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            if (shaftFactsAlt.countCorpsesOfType(tier) > 0) {
                presentTiers.add(tier);
            }
        }
        this.secondaryEntries = CollectionsKt.toSet(presentTiers);
        for (FrozenCorpseTier tier : (Iterable<FrozenCorpseTier>) this.secondaryEntries) {
            int corpseCount = shaftFactsAlt.countCorpsesOfType(tier);
            boolean alreadyGivenUp = this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(tier);
            if (!alreadyGivenUp && corpseCount > this.resolveCount(tier)) {
                this.orderedMap.put(tier, corpseCount);
            }
        }
    }

    private void recordMissingForAllOrdered(String reason) {
        for (Object item : this.orderedMap.keySet()) {
            this.recordMineshaftSession((FrozenCorpseTier) item, reason);
        }
    }

    private void processMineshaftStorage(MineshaftStorageKeyPlan storagePlan) {
        ArrayList actionItems = new ArrayList();
        for (FrozenCorpseTier tier : (Iterable<FrozenCorpseTier>) this.orderedMap.keySet()) {
            Map<StoragePageKey, List<MineshaftKeySlotRef>> slotsByPage = this.groupSlotsByPage(storagePlan, tier);
            Entry<StoragePageKey, List<MineshaftKeySlotRef>> bestPage = this.findBestPageEntry(slotsByPage);
            if (bestPage == null) {
                String msg = "storage shows none (" + storagePlan.getCount()
                        + " of " + storagePlan.getSecondaryCount() + " pages read)";
                this.recordMineshaftSession(tier, msg);
            } else {
                this.appendActionsForTierPage(actionItems, tier, bestPage.getKey(), bestPage.getValue());
            }
        }
        this.items = actionItems;
    }

    private Map<StoragePageKey, List<MineshaftKeySlotRef>> groupSlotsByPage(
            MineshaftStorageKeyPlan storagePlan,
            FrozenCorpseTier tier) {
        Map<StoragePageKey, List<MineshaftKeySlotRef>> slotsByPage = new LinkedHashMap<>();
        for (Object item : storagePlan.getItems()) {
            MineshaftKeySlotRef slotRef = (MineshaftKeySlotRef) item;
            if (slotRef.getLapis() == tier) {
                slotsByPage.computeIfAbsent(slotRef.getEntry(), k -> new ArrayList<>()).add(slotRef);
            }
        }
        return slotsByPage;
    }

    private Entry<StoragePageKey, List<MineshaftKeySlotRef>> findBestPageEntry(
            Map<StoragePageKey, List<MineshaftKeySlotRef>> slotsByPage) {
        Entry<StoragePageKey, List<MineshaftKeySlotRef>> bestEntry = null;
        int bestCount = -1;
        for (Entry<StoragePageKey, List<MineshaftKeySlotRef>> entry : slotsByPage.entrySet()) {
            int pageTotal = this.sumSlotCounts(entry.getValue());
            if (bestEntry == null || bestCount < pageTotal) {
                bestEntry = entry;
                bestCount = pageTotal;
            }
        }
        return bestEntry;
    }

    private int sumSlotCounts(List<MineshaftKeySlotRef> slots) {
        int total = 0;
        for (MineshaftKeySlotRef slot : slots) {
            total += slot.getCount();
        }
        return total;
    }

    private void appendActionsForTierPage(
            List actionItems,
            FrozenCorpseTier tier,
            StoragePageKey pageKey,
            List<MineshaftKeySlotRef> slots) {
        this.secondaryOrderedMap.put(tier, pageKey);
        String itemId = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), tier);
        String displayName = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), tier);
        int remainingNeeded = ((Number) MapsKt.getValue(this.orderedMap, tier)).intValue() - this.resolveCount(tier);
        for (MineshaftKeySlotRef slotRef : slots) {
            if (remainingNeeded <= 0) {
                break;
            }
            Function1 matcher = stack -> MineshaftFetchKeysStep.matchesText(itemId, (ItemStack) stack);
            actionItems.add(new BackpackStorageTask.ActionEntry(displayName, pageKey, matcher));
            remainingNeeded -= slotRef.getCount();
        }
    }

    private MineshaftStepOutcome resolveRunning() {
        if (!MineshaftCorpseDetector.INSTANCE.isReadyPrimary()) {
            return MineshaftStepOutcome.RUNNING;
        }
        String busyReason = this.resolveBusyBlockerReason();
        if (busyReason != null) {
            this.count++;
            return this.count >= 60
                    ? this.resolveMineshaftSession("no quiet moment in 3 s (" + busyReason + ")")
                    : MineshaftStepOutcome.RUNNING;
        }
        if (this.mineshaftSessionTracker.getSecondaryCount() >= 6) {
            this.processText("6 storage pages were opened in this shaft");
            return this.findOrderedMap(null, false);
        }
        int distinctPages = CollectionsKt.distinct(this.secondaryOrderedMap.values()).size();
        this.mineshaftSessionTracker.setSecondaryCount(
                this.mineshaftSessionTracker.getSecondaryCount() + distinctPages);
        this.mineshaftSessionTracker.getAltTrackedSet().clear();
        this.altEntries = this.captureInitialKeyCounts();
        MineshaftStasherClient client = new MineshaftStasherClient(this.items);
        this.mineshaftStasherClient = client;
        return this.resolveRunning(client);
    }

    private String resolveBusyBlockerReason() {
        String label = MineshaftCorpseKeySelector.INSTANCE.resolveLabelForShaftFacts(
                MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt(),
                this.getMineshaftContext());
        if (label != null) {
            return label;
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            String screenTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            return "a screen is open (" + (screenTitle != null ? screenTitle : "not a menu") + ")";
        }
        return BackpackStorageTask.INSTANCE.isRunning() ? "the backpack stash is busy with another feature" : null;
    }

    private Map captureInitialKeyCounts() {
        Collection keys = this.orderedMap.keySet();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(keys, 10)), 16);
        Map snapshot = new LinkedHashMap(capacity);
        for (Object item : keys) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            snapshot.put(tier, this.resolveCount(tier));
        }
        return snapshot;
    }

    private MineshaftStepOutcome resolveRunning(MineshaftStasherClient stasherClient) {
        String interruptLabel = MineshaftCorpseKeySelector.INSTANCE.resolveLabelForShaftFacts(
                MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt(),
                this.getMineshaftContext());
        String activeInterrupt = interruptLabel != null && stasherClient.isEnabled() ? interruptLabel : null;
        if (activeInterrupt != null) {
            this.updateMineshaftSession(stasherClient, activeInterrupt);
        }
        String took = stasherClient.getTook();
        if (took == null) {
            return MineshaftStepOutcome.RUNNING;
        }
        this.mineshaftStasherClient = null;
        this.updateSecondaryOrdered(took);
        return activeInterrupt != null ? this.resolveMineshaftSession(activeInterrupt) : this.resolveRunningAlt(took);
    }

    private void updateMineshaftSession(MineshaftStasherClient stasherClient, String statusText) {
        if (stasherClient.isEnabled()) {
            Collection altTrackedSet = this.mineshaftSessionTracker.getAltTrackedSet();
            Collection values = this.secondaryOrderedMap.values();
            List shortCodes = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));
            for (Object item : values) {
                shortCodes.add(((StoragePageKey) item).getShortCode());
            }
            CollectionsKt.addAll(altTrackedSet, shortCodes);
            long expiryTick = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick() + 80L;
            this.mineshaftSessionTracker.setTimestamp(expiryTick);
        }
        stasherClient.setText(statusText);
    }

    private void updateSecondaryOrdered(String tookReason) {
        Map positiveFetched = this.computePositiveFetchedCounts();
        this.recordFetchedCountsInTracker(positiveFetched);
        String requestedSummary = KotlinStdlib.joinToString(
                this.secondaryOrderedMap.entrySet(),
                null,
                null,
                null,
                0,
                null,
                (Function1) entry -> MineshaftFetchKeysStep.resolveText(this, (Entry) entry),
                31);
        String fetchedSummary = KotlinStdlib.joinToString(
                positiveFetched.entrySet(),
                null,
                null,
                null,
                0,
                null,
                (Function1) entry -> MineshaftFetchKeysStep.resolveText((Entry) entry),
                31);
        String cameText = fetchedSummary.isEmpty() ? "none" : fetchedSummary;
        String outcomeText = tookReason.isEmpty() ? "the stash finished" : tookReason;
        NebulaChatLogger.logText(
                "Mineshaft",
                "Keys (" + this.text + "): asked for " + requestedSummary + ", came " + cameText + ", " + outcomeText);
    }

    private Map computePositiveFetchedCounts() {
        Map positiveFetched = new LinkedHashMap();
        for (Object item : this.secondaryOrderedMap.keySet()) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            int beforeCount = ((Number) MapsKt.getValue(this.altEntries, tier)).intValue();
            int delta = this.resolveCount(tier) - beforeCount;
            if (delta > 0) {
                positiveFetched.put(tier, delta);
            }
        }
        return positiveFetched;
    }

    private void recordFetchedCountsInTracker(Map positiveFetched) {
        for (Entry entry : (Iterable<Entry>) positiveFetched.entrySet()) {
            FrozenCorpseTier tier = (FrozenCorpseTier) entry.getKey();
            int countDelta = ((Number) entry.getValue()).intValue();
            StoragePageKey pageKey = (StoragePageKey) MapsKt.getValue(this.secondaryOrderedMap, tier);
            BiFunction sumFn = (arg, obj) -> MineshaftFetchKeysStep.resolveCount(
                    (objVal, obj2) -> KotlinReflectBridge.unboxInt(objVal) + KotlinReflectBridge.unboxInt(obj2),
                    arg,
                    obj);
            this.mineshaftSessionTracker.getEntriesMap().merge(tier, countDelta, sumFn);
            this.mineshaftSessionTracker.getSecondaryTrackedSet().add(pageKey.getDisplayName());
            if (pageKey.getType() == StorageContainerKind.BACKPACK) {
                this.mineshaftSessionTracker.getAltEntriesMap().put(tier, pageKey.getNumber());
            }
        }
    }

    private MineshaftStepOutcome resolveRunningAlt(String tookReason) {
        MineshaftStorageKeyPlan state = CorpseKeyStorageScanner.INSTANCE.getState();
        boolean retryableFailure = false;
        for (Entry entry : (Iterable<Entry>) this.secondaryOrderedMap.entrySet()) {
            FrozenCorpseTier tier = (FrozenCorpseTier) entry.getKey();
            StoragePageKey pageKey = (StoragePageKey) entry.getValue();
            if (this.checkTierStillAvailableAfterMiss(tier, pageKey, state)) {
                retryableFailure = true;
            }
        }
        if (!retryableFailure) {
            return this.findOrderedMap(null, false);
        }
        String failureReason = tookReason.isEmpty() ? "a key didn't come out" : tookReason;
        return this.resolveMineshaftSession(failureReason);
    }

    private boolean checkTierStillAvailableAfterMiss(
            FrozenCorpseTier tier,
            StoragePageKey pageKey,
            MineshaftStorageKeyPlan state) {
        if (this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(tier)) {
            return false;
        }
        int currentCount = this.resolveCount(tier);
        int initialCount = ((Number) MapsKt.getValue(this.altEntries, tier)).intValue();
        int targetCount = ((Number) MapsKt.getValue(this.orderedMap, tier)).intValue();
        if (currentCount > initialCount || currentCount >= targetCount) {
            return false;
        }
        String itemId = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), tier);
        String displayName = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), tier);
        int freeRoom = SkyBlockMenuHelper.invokeWithDefaultsAlt(
                SkyBlockMenuHelper.INSTANCE,
                itemId,
                displayName,
                0,
                4,
                null);
        if (freeRoom < 1) {
            this.recordMineshaftSession(tier, "no room in the inventory");
            return false;
        }
        if (this.hasMatchingSlotInPlan(state, pageKey, tier)) {
            return true;
        }
        this.recordMineshaftSession(tier, "storage shows none now");
        return false;
    }

    private boolean hasMatchingSlotInPlan(
            MineshaftStorageKeyPlan state,
            StoragePageKey pageKey,
            FrozenCorpseTier tier) {
        if (state == null || state.getItems() == null) {
            return false;
        }
        for (Object item : state.getItems()) {
            MineshaftKeySlotRef slotRef = (MineshaftKeySlotRef) item;
            if (Objects.equals(slotRef.getEntry(), pageKey) && slotRef.getLapis() == tier) {
                return true;
            }
        }
        return false;
    }

    private MineshaftStepOutcome resolveMineshaftSession(String reason) {
        int nextCount = this.mineshaftSessionTracker.getCount() + 1;
        this.mineshaftSessionTracker.setCount(nextCount);
        if (this.mineshaftSessionTracker.getCount() >= 3) {
            this.processText(reason + ", " + this.mineshaftSessionTracker.getCount() + " tries ended so");
        }
        return this.findOrderedMap(reason, true);
    }

    private MineshaftStepOutcome findOrderedMap(String reason, boolean failedAttempt) {
        this.clearSatisfiedFallbacks();
        List<FrozenCorpseTier> missingTiers = this.collectZeroKeyTiers();
        if (!failedAttempt) {
            this.recordUnflaggedMissingTiers(missingTiers, reason != null ? reason : "none taken");
        }
        String summary = this.buildStepSummaryText(missingTiers, reason);
        this.mineshaftSessionTracker.setText(summary);
        this.mineshaftSessionTracker.getEntriesList().add(this.text + ": " + summary);
        if (!Objects.equals(this.text, "triage")) {
            String outcomeWord = missingTiers.isEmpty() ? "done" : "skipped";
            NebulaChatLogger.logText("Mineshaft", "Keys (" + this.text + "): " + outcomeWord + ", " + summary);
        }
        return missingTiers.isEmpty() ? MineshaftStepOutcome.DONE : MineshaftStepOutcome.SKIPPED;
    }

    private void clearSatisfiedFallbacks() {
        for (Entry entry : (Iterable<Entry>) this.orderedMap.entrySet()) {
            FrozenCorpseTier tier = (FrozenCorpseTier) entry.getKey();
            int required = ((Number) entry.getValue()).intValue();
            if (this.resolveCount(tier) >= required) {
                this.mineshaftSessionTracker.getFallbackEntriesMap().remove(tier);
            }
        }
    }

    private List<FrozenCorpseTier> collectZeroKeyTiers() {
        List<FrozenCorpseTier> missing = new ArrayList<>();
        for (Object item : this.secondaryEntries) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            if (this.resolveCount(tier) == 0) {
                missing.add(tier);
            }
        }
        return missing;
    }

    private void recordUnflaggedMissingTiers(List<FrozenCorpseTier> missingTiers, String fallbackReason) {
        for (FrozenCorpseTier tier : missingTiers) {
            if (!this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(tier)) {
                this.recordMineshaftSession(tier, fallbackReason);
            }
        }
    }

    private String buildStepSummaryText(List<FrozenCorpseTier> missingTiers, String reason) {
        if (this.secondaryEntries.isEmpty()) {
            return "no key corpse left to open";
        }
        if (missingTiers.isEmpty()) {
            return "at hand: " + KotlinStdlib.joinToString(
                    this.secondaryEntries,
                    null,
                    null,
                    null,
                    0,
                    null,
                    (Function1) tier -> MineshaftFetchKeysStep.resolveTextAlt(this, (FrozenCorpseTier) tier),
                    31);
        }
        String missingSummary = KotlinStdlib.joinToString(
                missingTiers,
                null,
                null,
                null,
                0,
                null,
                (Function1) tier -> MineshaftFetchKeysStep.resolveMineshaftSession(this, reason, (FrozenCorpseTier) tier),
                31);
        return this.hasAnyRetryableMissingTier(missingTiers) ? missingSummary + ", Loot tries again" : missingSummary;
    }

    private boolean hasAnyRetryableMissingTier(List<FrozenCorpseTier> missingTiers) {
        for (FrozenCorpseTier tier : missingTiers) {
            if (!this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(tier)) {
                return true;
            }
        }
        return false;
    }

    private void recordMineshaftSession(FrozenCorpseTier tier, String reason) {
        if (this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(tier)) {
            return;
        }
        this.mineshaftSessionTracker.getFallbackEntriesMap().put(tier, reason);
        String keyLabel = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(tier);
        if (keyLabel == null) {
            keyLabel = tier.getLabel();
        }
        NebulaChatLogger.logText(
                "Mineshaft",
                "Keys (" + this.text + "): " + keyLabel + " given up for this shaft, " + reason);
    }

    private void processText(String reason) {
        for (FrozenCorpseTier tier : (Iterable<FrozenCorpseTier>) this.orderedMap.keySet()) {
            Integer required = (Integer) this.orderedMap.get(tier);
            if (this.resolveCount(tier) < (required != null ? required : 0)) {
                this.recordMineshaftSession(tier, reason);
            }
        }
    }

    private int resolveCount(FrozenCorpseTier tier) {
        String itemId = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMap().get(tier);
        return itemId != null
                ? SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, itemId, false, 2, null)
                : 0;
    }

    public static final boolean matchesText(String str, ItemStack stack) {
        return Objects.equals(SkyBlockItemUtils.resolveText(stack), str);
    }

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final CharSequence resolveText(MineshaftFetchKeysStep step, Entry entry) {
        FrozenCorpseTier key = (FrozenCorpseTier) entry.getKey();
        StoragePageKey pageKey = (StoragePageKey) entry.getValue();
        int needed = ((Number) MapsKt.getValue(step.orderedMap, key)).intValue()
                - ((Number) MapsKt.getValue(step.altEntries, key)).intValue();
        Object keyName = MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(key);
        return needed + " " + keyName + " from " + pageKey.getDisplayName();
    }

    public static final CharSequence resolveText(Entry entry) {
        return entry.getValue() + " " + MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(entry.getKey());
    }

    public static final CharSequence resolveTextAlt(MineshaftFetchKeysStep step, FrozenCorpseTier tier) {
        return tier.getLabel() + " " + step.resolveCount(tier);
    }

    public static final CharSequence resolveMineshaftSession(
            MineshaftFetchKeysStep step,
            String fallbackReason,
            FrozenCorpseTier tier) {
        Object keyName = MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(tier);
        String recordedReason = (String) step.mineshaftSessionTracker.getFallbackEntriesMap().get(tier);
        return "no " + keyName + ", " + (recordedReason != null ? recordedReason : fallbackReason);
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final void updateMineshaftSession(MineshaftSessionTracker sessionTracker, long currentTick) {
            if (sessionTracker.getAltTrackedSet().isEmpty() || BackpackStorageTask.INSTANCE.isRunning()) {
                return;
            }
            if (currentTick > sessionTracker.getTimestamp()) {
                sessionTracker.getAltTrackedSet().clear();
                return;
            }
            if (MinecraftAccessor.getInstance().gui.screen() == null) {
                return;
            }
            String screenTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            NamedStorageEntry storageEntry = screenTitle != null
                    ? StorageIndexSerializer.INSTANCE.resolveContextForLabel(screenTitle)
                    : null;
            String shortCode = storageEntry instanceof StoragePageKey pageKey ? pageKey.getShortCode() : null;
            if (!CollectionsKt.contains(sessionTracker.getAltTrackedSet(), shortCode)) {
                sessionTracker.getAltTrackedSet().clear();
            } else if (MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
                sessionTracker.getAltTrackedSet().clear();
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }
        }
    }
}
