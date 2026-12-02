package zip.nebula.client.feature.mining.mineshaft.corpse;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.function.BiFunction;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;
import zip.nebula.client.network.http.HypixelApiClient;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class MineshaftKeyRestockManager {

    public static final MineshaftKeyRestockManager.Companion COMPANION = new MineshaftKeyRestockManager.Companion(null);

    @JvmField
    public static final int cachedCount = 8;

    public final MineshaftKeyInventorySnapshot mineshaftKeyInventory;
    public final Function2 biHandler;
    public MineshaftKeyRestockManager.Stage entry;
    public int count;
    public int secondaryCount;
    public int altCount;
    public final ArrayDeque deque;
    public volatile MineshaftKeyRestockManager.StateSnapshot secondaryEntry;
    public Job activeJob;
    public BazaarTarget altEntry;
    public FrozenCorpseTier lapis;
    public double amount;
    public int fallbackCount;
    public Integer extraCount;
    public Integer auxCount;
    public Long timestamp;
    public Boolean flag;
    public BazaarFailureReason insufficientcoins;
    public FrozenCorpseTier secondaryLapis;
    public final HashMap lookupMap;
    public boolean enabled;
    public int extendedCount;
    public String text;
    public int deferredCount;
    public int pendingCount;
    public String secondaryText;
    public boolean secondaryEnabled;
    public String altText;
    public String fallbackText;

    public MineshaftKeyRestockManager(
            MineshaftKeyInventorySnapshot mineshaftKeyInventory2,
            Map map,
            Function2 biHandler2) {
        this.mineshaftKeyInventory = mineshaftKeyInventory2;
        this.biHandler = biHandler2;
        this.entry = MineshaftKeyRestockManager.Stage.ARRIVE;
        this.deque = new ArrayDeque();
        this.lookupMap = new HashMap();
        for (Entry entry2 : (Iterable<Entry>) map.entrySet()) {
            FrozenCorpseTier key = (FrozenCorpseTier) entry2.getKey();
            int needed = ((Number) entry2.getValue()).intValue();
            for (int i = 0; i < needed && this.deque.size() < 4; i++) {
                this.deque.addLast(key);
            }
        }
    }

    public MineshaftKeyRestockManager(
            MineshaftKeyInventorySnapshot mineshaftKeyInventorySnapshot,
            Map map,
            Function2 block,
            DefaultConstructorMarker defaultMarker) {
        this(mineshaftKeyInventorySnapshot, map, block);
    }

    public final boolean isEntry() {
        return this.entry != MineshaftKeyRestockManager.Stage.ARRIVE;
    }

    public final boolean isEntrySecondary() {
        if (this.entry == MineshaftKeyRestockManager.Stage.ENDED) {
            return false;
        }
        this.count++;
        this.secondaryCount++;
        if (this.count > 1800) {
            this.setEntrySecondary("it took over 90 s");
            return false;
        }
        switch (this.entry) {
            case ARRIVE -> this.updateKeyRestock();
            case PRICE -> MineshaftKeyRestockHelper.tickPriceStage(this);
            case BUYING -> MineshaftKeyRestockHelper.tickBuyingStage(this);
            case STASH -> MineshaftKeyRestockHelper.handleStashPhase(this);
            case STASHING -> this.updateSecondaryText();
            case ENDED -> {
            }
        }
        return this.entry != MineshaftKeyRestockManager.Stage.ENDED;
    }

    public final void setEntry(String chatMessage) {
        if (this.entry == MineshaftKeyRestockManager.Stage.ENDED) {
            return;
        }
        if (MineshaftStateTracker.INSTANCE.canHandleLabelAux(chatMessage)) {
            if (this.lapis != null && this.extraCount == null) {
                this.extraCount = this.secondaryCount;
            }
            return;
        }
        Triple parsedBought = MineshaftStateTracker.INSTANCE.parseTextExtra(chatMessage);
        if (parsedBought != null) {
            this.handleParsedBazaarPurchase(parsedBought);
        }
    }

    private void handleParsedBazaarPurchase(Triple parsedBought) {
        int qty = ((Number) parsedBought.component1()).intValue();
        String itemName = (String) parsedBought.component2();
        long totalCost = ((Number) parsedBought.component3()).longValue();
        FrozenCorpseTier matchedTier = this.findTierByPrimaryName(itemName);
        if (matchedTier == null) {
            return;
        }
        long unitCost = totalCost / (long) Math.max(1, qty);
        if (matchedTier == this.lapis) {
            this.timestamp = unitCost;
        } else if (matchedTier == this.secondaryLapis) {
            this.secondaryLapis = null;
            this.recordPaidUnitCost(unitCost);
        } else {
            BiFunction sumFn = (arg, obj2) -> MineshaftKeyRestockManager.resolveCount(
                    (objVal, obj2Val) -> KotlinReflectBridge.unboxInt(objVal) + KotlinReflectBridge.unboxInt(obj2Val),
                    arg,
                    obj2);
            this.lookupMap.merge(matchedTier, qty, sumFn);
            this.extendedCount += qty;
            this.recordPaidUnitCost(unitCost);
            String formattedUnitCost = NebulaRuntime.computeText((double) unitCost);
            NebulaChatLogger.processTextPrimary(
                    "Mineshaft",
                    "Key restock: " + qty + " " + itemName
                            + " came in after its Bazaar session ended, " + formattedUnitCost + " each");
        }
    }

    private FrozenCorpseTier findTierByPrimaryName(String itemName) {
        for (Object obj : MineshaftCorpseKeySelector.INSTANCE.getItemSet()) {
            FrozenCorpseTier tier = (FrozenCorpseTier) obj;
            if (Objects.equals(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(tier), itemName)) {
                return tier;
            }
        }
        return null;
    }

    public final void setEntrySecondary(String stopReason) {
        if (this.entry == MineshaftKeyRestockManager.Stage.ENDED) {
            return;
        }
        if (this.activeJob != null) {
            KotlinStdlib.cancelJob(this.activeJob, null, 1);
        }
        this.stopActiveBazaarTarget();
        this.stopActiveBackpackStash();
        this.fallbackText = stopReason;
        MineshaftKeyRestockHelper.finishAndLogRestock(this);
    }

    private void updateKeyRestock() {
        boolean inDwarven = SkyBlockProfileTracker.INSTANCE.isAltActive()
                && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES
                && MinecraftAccessor.getPlayer() != null;
        this.altCount = inDwarven && MinecraftAccessor.getInstance().gui.screen() == null ? this.altCount + 1 : 0;
        if (this.altCount >= 20 && MineshaftCorpseDetector.INSTANCE.isReadyPrimary()) {
            this.advanceToNextQueueOrStashStage();
        } else if (this.secondaryCount >= 200) {
            this.fallbackText = "not back in the Dwarven Mines with no screen open after 10 s";
            MineshaftKeyRestockHelper.finishAndLogRestock(this);
        }
    }

    void advanceToNextQueueOrStashStage() {
        this.secondaryCount = 0;
        this.secondaryEntry = null;
        this.activeJob = null;
        this.entry = this.text == null && !this.deque.isEmpty()
                ? MineshaftKeyRestockManager.Stage.PRICE
                : MineshaftKeyRestockManager.Stage.STASH;
    }

    void recordPaidUnitCost(long unitCost) {
        if (this.amount > 0.0 && (double) unitCost > this.amount) {
            this.enabled = true;
        }
    }

    void abortRestockBuying(String stopReason) {
        this.lapis = null;
        this.altEntry = null;
        this.deque.clear();
        this.text = stopReason;
        this.advanceToNextQueueOrStashStage();
    }

    void stopActiveBazaarTarget() {
        BazaarTarget target = this.altEntry;
        if (target == null) {
            return;
        }
        if (BazaarAutomationManager.INSTANCE.isRunning()
                && BazaarAutomationManager.INSTANCE.getActiveTarget() != target) {
            return;
        }
        if (BazaarAutomationManager.INSTANCE.isRunning()) {
            BazaarAutomationManager.INSTANCE.stopIfRunning();
        }
        String itemName = target.getItemName();
        String screenTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (screenTitle != null && COMPANION.shouldStateVar(itemName, screenTitle)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        Function1 screenMatcher = str -> MineshaftKeyRestockManager.matchesText(itemName, (String) str);
        this.biHandler.invoke("the " + itemName + " Bazaar page", screenMatcher);
    }

    private void updateSecondaryText() {
        String stashResult = this.secondaryText;
        if (stashResult == null) {
            if (!BackpackStorageTask.INSTANCE.isRunning() && this.secondaryCount > 2) {
                this.altText = "the stash stopped without an answer";
                MineshaftKeyRestockHelper.finishAndLogRestock(this);
            } else if (this.secondaryCount >= 200) {
                this.stopActiveBackpackStash();
                this.altText = "the stash took over 10 s";
                MineshaftKeyRestockHelper.finishAndLogRestock(this);
            }
            return;
        }
        int remaining = MineshaftKeyRestockHelper.countFallbackInventoryKeys(this.mineshaftKeyInventory);
        this.pendingCount = this.deferredCount - remaining;
        if (!stashResult.isEmpty()) {
            this.altText = stashResult;
        }
        MineshaftKeyRestockHelper.finishAndLogRestock(this);
    }

    private void stopActiveBackpackStash() {
        if (!this.secondaryEnabled || !BackpackStorageTask.INSTANCE.isRunning()) {
            return;
        }
        BackpackStorageTask.INSTANCE.stopIfRunning();
        Iterator it = this.mineshaftKeyInventory.getFallbackEntries().keySet().iterator();
        while (it.hasNext()) {
            int backpackIdx = ((Number) it.next()).intValue();
            Function1 matcher = str -> MineshaftKeyRestockManager.canHandleCount(backpackIdx, (String) str);
            this.biHandler.invoke("Backpack " + backpackIdx, matcher);
        }
    }

    double resolvePriceCap() {
        return EnterMineshaftsFeature.INSTANCE.getRebuyKeysUpTo().doubleValue() * 1000000.0;
    }

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final void updateAltEntry(MineshaftKeyRestockManager manager, BazaarTarget bazaarTarget) {
        if (manager.altEntry == bazaarTarget) {
            manager.flag = true;
        }
    }

    public static final Unit resolveAltEntry(
            MineshaftKeyRestockManager manager,
            BazaarTarget bazaarTarget,
            BazaarFailureReason reason) {
        if (manager.altEntry == bazaarTarget) {
            manager.insufficientcoins = reason;
            manager.flag = false;
        }
        return Unit.INSTANCE;
    }

    public static final Integer resolveCountSecondary(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final boolean matchesText(String str, String str2) {
        return COMPANION.shouldStateVar(str, str2);
    }

    public static final boolean matchesEntries(Set set, ItemStack stack) {
        return set.contains(SkyBlockItemUtils.resolveText(stack));
    }

    public static final Unit resolveSecondaryText(MineshaftKeyRestockManager manager) {
        manager.secondaryText = "";
        return Unit.INSTANCE;
    }

    public static final Unit resolveSecondaryText(MineshaftKeyRestockManager manager, String str) {
        manager.secondaryText = str;
        return Unit.INSTANCE;
    }

    public static final boolean canHandleCount(int idx, String str) {
        return Objects.equals(
                StorageIndexSerializer.INSTANCE.resolveContextForLabel(str),
                new StoragePageKey(StorageContainerKind.BACKPACK, idx));
    }

    public static final CharSequence resolveText(Entry entry2) {
        return entry2.getValue() + " " + entry2.getKey();
    }

    public static final void updateSecondaryEntry(
            MineshaftKeyRestockManager manager,
            MineshaftKeyRestockManager.StateSnapshot stateSnapshot) {
        manager.secondaryEntry = stateSnapshot;
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final MineshaftKeyRestockManager resolveMineshaftKey(
                MineshaftKeyInventorySnapshot snapshot,
                Function2 block) {
            Map positiveEntries;
            if (EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses()
                    && EnterMineshaftsFeature.INSTANCE.getRebuyKeysUpTo().doubleValue() > 0.0) {
                Map filtered = new LinkedHashMap();
                for (Entry entry2 : (Iterable<Entry>) snapshot.getEntries().entrySet()) {
                    if (((Number) entry2.getValue()).intValue() > 0) {
                        filtered.put(entry2.getKey(), entry2.getValue());
                    }
                }
                positiveEntries = filtered;
            } else {
                positiveEntries = MapsKt.emptyMap();
            }
            return positiveEntries.isEmpty() && snapshot.getFallbackEntries().isEmpty()
                    ? null
                    : new MineshaftKeyRestockManager(snapshot, positiveEntries, block, null);
        }

        public final boolean shouldStateVar(String str, String str2) {
            return Objects.equals(str2, "Bazaar \u279c \"" + str + "\"")
                    || str2.endsWith(" \u279c " + str)
                    || Objects.equals(str2, str + " \u279c Instant Buy")
                    || Objects.equals(str2, "Confirm Instant Buy");
        }

        private Object executeAsync(String str, Continuation continuation) {
            MineshaftKeyRestockManager.Companion.AsyncContinuation asyncContinuation;
            if (continuation instanceof MineshaftKeyRestockManager.Companion.AsyncContinuation existing
                    && (existing.count & Integer.MIN_VALUE) != 0) {
                existing.count -= Integer.MIN_VALUE;
                asyncContinuation = existing;
            } else {
                asyncContinuation = new MineshaftKeyRestockManager.Companion.AsyncContinuation(this, continuation);
            }
            Object result = asyncContinuation.result;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                Object responseObj;
                switch (asyncContinuation.count) {
                    case 0 -> {
                        ResultKt.throwOnFailure(result);
                        String url = "https://api.hypixel.net/v2/skyblock/bazaar?t=" + System.currentTimeMillis();
                        asyncContinuation.state = str;
                        asyncContinuation.count = 1;
                        responseObj = HypixelApiClient.INSTANCE.executeAsync(url, asyncContinuation);
                        if (responseObj == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> {
                        str = (String) asyncContinuation.state;
                        ResultKt.throwOnFailure(result);
                        responseObj = result;
                    }
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return MineshaftKeyRestockHelper.parseBazaarPriceSnapshot(
                        (String) responseObj,
                        str,
                        System.currentTimeMillis());
            } catch (CancellationException cancelEx) {
                throw cancelEx;
            } catch (Exception fetchEx) {
                String message = fetchEx.getMessage();
                if (message == null) {
                    message = fetchEx.getClass().getSimpleName();
                }
                return new MineshaftKeyRestockManager.StateSnapshot(null, null, StringsKt.take(message, 120));
            }
        }

        public static final Object executeAsync(
                MineshaftKeyRestockManager.Companion companion,
                String str,
                Continuation continuation) {
            return companion.executeAsync(str, continuation);
        }

        public static final class AsyncContinuation extends ContinuationImpl {

            public Object state;
            public Object result;
            public final MineshaftKeyRestockManager.Companion this$0;
            public int count;

            public AsyncContinuation(MineshaftKeyRestockManager.Companion this0, Continuation continuation) {
                super(continuation);
                this.this$0 = this0;
            }

            @Override
            public final Object invokeSuspend(Object result2) {
                this.result = result2;
                this.count |= Integer.MIN_VALUE;
                return MineshaftKeyRestockManager.Companion.executeAsync(this.this$0, null, this);
            }
        }
    }

    public enum Stage {
        ARRIVE,
        PRICE,
        BUYING,
        STASH,
        STASHING,
        ENDED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record StateSnapshot(Double amount, Long timestamp, String text) {

        public Double getAmount() {
            return this.amount;
        }

        public Long getTimestamp() {
            return this.timestamp;
        }

        public String getText() {
            return this.text;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object state;
        public int label;
        public final MineshaftKeyRestockManager this$0;
        public final String text;

        public AsyncTask(MineshaftKeyRestockManager this0, String text2, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
            this.text = text2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            MineshaftKeyRestockManager manager;
            Object snapshotObj;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    manager = this.this$0;
                    this.state = manager;
                    this.label = 1;
                    snapshotObj = MineshaftKeyRestockManager.Companion.executeAsync(
                            MineshaftKeyRestockManager.COMPANION,
                            this.text,
                            this);
                    if (snapshotObj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> {
                    manager = (MineshaftKeyRestockManager) this.state;
                    ResultKt.throwOnFailure(obj);
                    snapshotObj = obj;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            MineshaftKeyRestockManager.updateSecondaryEntry(
                    manager,
                    (MineshaftKeyRestockManager.StateSnapshot) snapshotObj);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MineshaftKeyRestockManager.AsyncTask(this.this$0, this.text, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MineshaftKeyRestockManager.AsyncTask) this.create(scope, continuation))
                    .invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
