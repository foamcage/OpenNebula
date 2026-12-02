package zip.nebula.client.feature.inventoryqol.search;

import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.event.InventoryEvents.ItemTooltipEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class ItemPricesFeature implements FeatureBase {

    public static final ItemPricesFeature INSTANCE = new ItemPricesFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
            new PropertyReference1Impl(ItemPricesFeature.class, "enabled", "getEnabled()Z", 0)
    };
    public static final SettingCategory itemPricesCategory = ConfigManager.getOrCreateCategoryWithDefaults(
            InventoryQolModule.INSTANCE.getConfigManager(), "Item Prices", null, 2, null
    );
    public static final int COUNT = Util.getPlatform() == OS.OSX ? 8 : 2;
    public static final String LABEL = COUNT == 8 ? "Command+Shift" : "Ctrl+Shift";
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            false,
            "Item Prices",
            "Shows bazaar, lowest BIN and NPC sell prices in item tooltips. Press Shift over an item for market details, or "
                    + LABEL + " to view its lowest comparable BIN auction.",
            null,
            null,
            24,
            null
    );
    public static final ItemPricesFeature.Holder holder = new ItemPricesFeature.Holder();
    public static final LinkedHashMap orderedMap = new LinkedHashMap();
    public static Job activeJob;
    public static long timestamp;
    public static int tickCounter;
    public static ItemPricesFeature.ScreenHolder screenHolder;
    public static final Regex MATCH_PATTERN = new Regex(
            "[0-9a-fA-F]{32}|[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
    );

    public static final void processItemPricesFeature(ItemPricesFeature itemPricesFeature) {
        itemPricesFeature.resetState();
    }

    private void resetState() {
        if (!orderedMap.isEmpty()) {
            Map pending = MapsKt.toMap(orderedMap);
            orderedMap.clear();
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new ItemPricesFeature.ItemValueTask(pending, null));
        }
    }

    private MutableComponent computeMutableComponent(String label, long priceValue, Boolean isExact) {
        String formatted = this.resolveLabelForDistance((double) priceValue);
        MutableComponent valuePart = Objects.equals(isExact, true)
                ? Component.literal(formatted).withStyle(ChatFormatting.GOLD)
                : Component.literal("~" + formatted).withStyle(ChatFormatting.GRAY);
        return this.computeMutableComponent(label).append(valuePart);
    }

    private Component resolveComponentForLabel(String label, double amount, int multiplier) {
        MutableComponent component = this.computeMutableComponent(label)
                .append(Component.literal(this.resolveLabelForDistance(amount)).withStyle(ChatFormatting.GOLD));
        if (multiplier > 1) {
            component.append(Component.literal(" (x" + multiplier + ")").withStyle(ChatFormatting.DARK_GRAY));
        }
        return component;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final ItemPricesFeature.Holder getHolder() {
        return holder;
    }

    private String resolveLabelForDistance(double value) {
        if (value >= 1000.0) {
            return NebulaRuntime.computeText(value);
        }
        return NebulaRuntime.formatTextExtra(Math.rint(value * 10.0) / 10.0);
    }

    private void applyLabel(String itemKey, ItemPricesFeature.Contract contract) {
        ItemPricesFeature.ScreenHolder pendingScreen = screenHolder;
        if (pendingScreen == null || !Objects.equals(pendingScreen.getLabel(), itemKey)) {
            return;
        }
        screenHolder = null;
        if (!this.getEnabled()
                || !SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
                || MinecraftAccessor.getInstance().gui.screen() != pendingScreen.getScreen()) {
            return;
        }
        if (!Objects.equals(SkyBlockItemUtils.resolveTextSecondary(HoveredSlotTracker.INSTANCE.getItemStack()), itemKey)) {
            return;
        }
        dispatchAuctionAction(contract);
    }

    private static void dispatchAuctionAction(ItemPricesFeature.Contract contract) {
        if (Objects.equals(contract, ItemPricesFeature.Contract.Holder.INSTANCE)) {
            NebulaChatLogger.processTextSecondary("Item Prices", "Could not look up the comparable BIN auction.");
        } else if (Objects.equals(contract, ItemPricesFeature.Contract.HolderPrimary.INSTANCE)) {
            NebulaChatLogger.processTextPrimary("Item Prices", "Price lookups are rate limited. Try again shortly.");
        } else if (contract instanceof ItemPricesFeature.Contract.DataHolder dataContract) {
            BazaarPriceService.SecondaryStateSnapshot snapshot = dataContract.getDataHolder();
            String auctionId = snapshot != null ? snapshot.getSecondaryText() : null;
            if (auctionId == null || !MATCH_PATTERN.matches(auctionId)) {
                NebulaChatLogger.processTextPrimary("Item Prices", "No comparable BIN auction is available for this item.");
                return;
            }
            NebulaChatLogger.valueWithDefaults("/viewauction " + auctionId, false, 2, null);
        } else if (!Objects.equals(contract, ItemPricesFeature.Contract.HolderSecondary.INSTANCE)) {
            throw new NoWhenBranchMatchedException();
        }
    }

    private List<Component> resolveItemsForItemStack(ItemStack stack) {
        String itemKey = SkyBlockItemUtils.resolveTextSecondary(stack);
        if (itemKey.isEmpty()) {
            return CollectionsKt.emptyList();
        }
        ItemPricesFeature.Contract contract = (ItemPricesFeature.Contract) holder.get(itemKey);
        if (contract == null) {
            return CollectionsKt.listOf(Component.literal("Press Shift for more info").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (Objects.equals(contract, ItemPricesFeature.Contract.HolderSecondary.INSTANCE)) {
            return CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("fetching...").withStyle(ChatFormatting.DARK_GRAY)));
        }
        if (Objects.equals(contract, ItemPricesFeature.Contract.HolderPrimary.INSTANCE)) {
            return CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("rate limited").withStyle(ChatFormatting.RED)));
        }
        if (Objects.equals(contract, ItemPricesFeature.Contract.Holder.INSTANCE)) {
            return CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("lookup failed").withStyle(ChatFormatting.RED)));
        }
        if (!(contract instanceof ItemPricesFeature.Contract.DataHolder dataContract)) {
            throw new NoWhenBranchMatchedException();
        }
        return this.formatSnapshotLines(dataContract);
    }

    private List<Component> formatSnapshotLines(ItemPricesFeature.Contract.DataHolder dataContract) {
        BazaarPriceService.SecondaryStateSnapshot snapshot = dataContract.getDataHolder();
        if (snapshot == null) {
            return CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("unknown").withStyle(ChatFormatting.DARK_GRAY)));
        }
        List<Component> lines = CollectionsKt.createListBuilder();
        Long estimatedVal = snapshot.getTimestamp();
        if (estimatedVal != null) {
            MutableComponent valueLine = INSTANCE.computeMutableComponent("Value", estimatedVal.longValue(), snapshot.isFlag());
            String ageLabel = INSTANCE.resolveLabelForTimestamp(dataContract.getTimestamp());
            if (ageLabel != null) {
                valueLine.append(Component.literal(" (" + ageLabel + " ago)").withStyle(ChatFormatting.DARK_GRAY));
            }
            lines.add(valueLine);
        }
        Long suggestedVal = snapshot.getSecondaryTimestamp();
        if (suggestedVal != null) {
            lines.add(INSTANCE.computeMutableComponent("Suggested Listing", suggestedVal.longValue(), snapshot.isFlag()));
        }
        Double dailySales = snapshot.getAmount();
        if (dailySales != null) {
            lines.add(INSTANCE.computeMutableComponent("Average Daily Sales")
                    .append(Component.literal(NebulaRuntime.formatTextExtra(dailySales.doubleValue())).withStyle(ChatFormatting.GOLD)));
        }
        if (snapshot.getSecondaryText() != null) {
            lines.add(Component.literal(LABEL + " to view comparable BIN").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (lines.isEmpty()) {
            lines.add(INSTANCE.computeMutableComponent("Market Info").append(Component.literal("unknown").withStyle(ChatFormatting.DARK_GRAY)));
        }
        return CollectionsKt.build(lines);
    }

    @Subscribe
    public final void onItemTooltipEvent(ItemTooltipEvent event) {
        if (!this.getEnabled() || !SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            return;
        }
        ItemStack stack = event.getStack();
        String itemId = SkyblockItemIdResolver.INSTANCE.resolveItemId(stack);
        if (itemId == null) {
            return;
        }
        int multiplier = (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0 ? stack.getCount() : 1;
        List<Component> extraLines = new ArrayList<>();
        BazaarPriceService.Helper bazaarEntry = BazaarPriceService.INSTANCE.resolveEntry(itemId);
        if (bazaarEntry != null) {
            appendBazaarLines(bazaarEntry, multiplier, extraLines);
        } else {
            this.appendAuctionLines(stack, itemId, multiplier, extraLines);
        }
        Double npcPrice = BazaarPriceService.INSTANCE.resolveAmount(itemId);
        if (npcPrice != null) {
            extraLines.add(INSTANCE.resolveComponentForLabel("NPC Sell", npcPrice.doubleValue() * (double) multiplier, multiplier));
        }
        if (!extraLines.isEmpty()) {
            event.getLines().add(Component.empty());
            CollectionsKt.addAll(event.getLines(), extraLines);
        }
    }

    private static void appendBazaarLines(BazaarPriceService.Helper bazaarEntry, int multiplier, List<Component> extraLines) {
        double buyPrice = bazaarEntry.getBuyPrice();
        if (buyPrice > 0.0) {
            extraLines.add(INSTANCE.resolveComponentForLabel("Bazaar Insta-Buy", buyPrice * (double) multiplier, multiplier));
        }
        double sellPrice = bazaarEntry.getSellPrice();
        if (sellPrice > 0.0) {
            extraLines.add(INSTANCE.resolveComponentForLabel("Bazaar Insta-Sell", sellPrice * (double) multiplier, multiplier));
        }
    }

    private void appendAuctionLines(ItemStack stack, String itemId, int multiplier, List<Component> extraLines) {
        Long rawLbin = BazaarPriceService.INSTANCE.resolveSecondaryEntry(itemId);
        if (rawLbin != null) {
            extraLines.add(INSTANCE.resolveComponentForLabel("Raw LBIN", (double) rawLbin.longValue() * (double) multiplier, multiplier));
        }
        Long preciseLbin = resolvePreciseLbin(stack);
        if (preciseLbin != null) {
            extraLines.add(INSTANCE.resolveComponentForLabel("Precise LBIN", (double) preciseLbin.longValue() * (double) multiplier, multiplier));
        }
        CollectionsKt.addAll(extraLines, this.resolveItemsForItemStack(stack));
    }

    private static Long resolvePreciseLbin(ItemStack stack) {
        Object cached = holder.get(SkyBlockItemUtils.resolveTextSecondary(stack));
        if (cached instanceof ItemPricesFeature.Contract.DataHolder dataContract) {
            BazaarPriceService.SecondaryStateSnapshot snapshot = dataContract.getDataHolder();
            if (snapshot != null) {
                return snapshot.getAltTimestamp();
            }
        }
        return null;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return itemPricesCategory;
    }

    private String resolveLabelForTimestamp(long fetchedAtMs) {
        long minutes = (System.currentTimeMillis() - fetchedAtMs) / 60000L;
        if (minutes < 1L) {
            return null;
        }
        if (minutes < 60L) {
            return minutes + "m";
        }
        return (minutes / 60L) + "h";
    }

    private MutableComponent computeMutableComponent(String label) {
        return Component.literal(label + ": ").withStyle(ChatFormatting.GRAY);
    }

    @Subscribe
    public final void onRawKeyEvent(RawKeyEvent event) {
        if (!this.getEnabled() || !SkyBlockProfileTracker.INSTANCE.isSecondaryActive() || event.getAction() != 1) {
            return;
        }
        if (event.getKey().getType() != Type.KEYSYM) {
            return;
        }
        int pressedMask = KeybindDisplayFormatter.INSTANCE.resolveCountAlt(event.getKey().getValue());
        int activeModifiers = KeybindDisplayFormatter.INSTANCE.getCount() | pressedMask;
        int viewAuctionCombo = COUNT | 1;
        boolean openComparableAuction = (activeModifiers & 15) == viewAuctionCombo && (pressedMask == 1 || pressedMask == COUNT);
        if (!openComparableAuction && pressedMask != 1) {
            return;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (screen == null) {
            return;
        }
        ItemStack hoveredStack = HoveredSlotTracker.INSTANCE.getItemStack();
        String itemKey = SkyBlockItemUtils.resolveTextSecondary(hoveredStack);
        if (itemKey.isEmpty()) {
            return;
        }
        this.requestOrReusePriceLookup(screen, hoveredStack, itemKey, openComparableAuction);
    }

    private void requestOrReusePriceLookup(Screen screen, ItemStack hoveredStack, String itemKey, boolean openComparableAuction) {
        if (openComparableAuction) {
            screenHolder = new ItemPricesFeature.ScreenHolder(screen, itemKey);
        }
        ItemPricesFeature.Contract existing = (ItemPricesFeature.Contract) holder.get(itemKey);
        if (Objects.equals(existing, ItemPricesFeature.Contract.HolderSecondary.INSTANCE)) {
            return;
        }
        long nowMs = System.currentTimeMillis();
        if (existing instanceof ItemPricesFeature.Contract.DataHolder dataContract && nowMs - dataContract.getTimestamp() < 60000L) {
            if (openComparableAuction) {
                this.applyLabel(itemKey, existing);
            }
            return;
        }
        if (nowMs - timestamp >= 60000L) {
            timestamp = nowMs;
            tickCounter = 0;
        }
        if (tickCounter >= 60) {
            holder.put(itemKey, ItemPricesFeature.Contract.HolderPrimary.INSTANCE);
            this.applyLabel(itemKey, ItemPricesFeature.Contract.HolderPrimary.INSTANCE);
            return;
        }
        tickCounter++;
        holder.put(itemKey, ItemPricesFeature.Contract.HolderSecondary.INSTANCE);
        orderedMap.put(itemKey, hoveredStack.copy());
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new ItemPricesFeature.AsyncTask(null));
    }

    public static final void processItemPricesFeature(ItemPricesFeature feature, String itemKey, ItemPricesFeature.Contract contract) {
        feature.applyLabel(itemKey, contract);
    }

    public static final class Holder extends LinkedHashMap {

        public int getCount() {
            return super.size();
        }

        public Set getItemSet() {
            return super.entrySet();
        }

        public boolean canHandleContract(ItemPricesFeature.Contract contract) {
            return super.containsValue(contract);
        }

        public boolean canHandleLabel(String key) {
            return super.containsKey(key);
        }

        public Collection getCollection() {
            return super.values();
        }

        public ItemPricesFeature.Contract resolveContractForLabel(String key) {
            return (ItemPricesFeature.Contract) super.get(key);
        }

        public Set getItemSetPrimary() {
            return super.keySet();
        }

        public boolean canHandleLabel(String key, ItemPricesFeature.Contract contract) {
            return super.remove(key, contract);
        }

        public ItemPricesFeature.Contract resolveContractForLabelPrimary(String key) {
            return (ItemPricesFeature.Contract) super.remove(key);
        }

        @Override
        public final Object remove(Object key) {
            return key instanceof String str ? this.resolveContractForLabelPrimary(str) : null;
        }

        @Override
        public final boolean remove(Object key, Object value) {
            return key instanceof String str
                    && value instanceof ItemPricesFeature.Contract contract
                    && this.canHandleLabel(str, contract);
        }

        @Override
        public final int size() {
            return this.getCount();
        }

        @Override
        public final Object get(Object key) {
            return key instanceof String str ? this.resolveContractForLabel(str) : null;
        }

        @Override
        public final Collection values() {
            return this.getCollection();
        }

        @Override
        public final Set entrySet() {
            return this.getItemSet();
        }

        @Override
        public final Set keySet() {
            return this.getItemSetPrimary();
        }

        @Override
        public final boolean containsValue(Object value) {
            return value instanceof ItemPricesFeature.Contract contract && this.canHandleContract(contract);
        }

        @Override
        public final boolean containsKey(Object key) {
            return key instanceof String str && this.canHandleLabel(str);
        }

        @Override
        public final Object getOrDefault(Object key, Object defaultValue) {
            return key instanceof String str ? this.resolveContractForLabel(str, (ItemPricesFeature.Contract) defaultValue) : defaultValue;
        }

        @Override
        public boolean removeEldestEntry(Entry eldest) {
            return this.size() > 1000;
        }

        public ItemPricesFeature.Contract resolveContractForLabel(String key, ItemPricesFeature.Contract defaultContract) {
            return (ItemPricesFeature.Contract) super.getOrDefault(key, defaultContract);
        }
    }

    public record ScreenHolder(Screen screen, String label) {
        public Screen getScreen() {
            return this.screen;
        }

        public String getLabel() {
            return this.label;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    long delayDuration = DurationKt.toDuration(300L, DurationUnit.MILLISECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(delayDuration, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            NebulaRuntime.processCompletionCallbackSecondary(ItemPricesFeature.AsyncTask::updateState);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemPricesFeature.AsyncTask(continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ItemPricesFeature.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void updateState() {
            ItemPricesFeature.processItemPricesFeature(ItemPricesFeature.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public interface Contract {

        final class Holder implements ItemPricesFeature.Contract {
            public static final ItemPricesFeature.Contract.Holder INSTANCE = new ItemPricesFeature.Contract.Holder();
        }

        final class HolderPrimary implements ItemPricesFeature.Contract {
            public static final ItemPricesFeature.Contract.HolderPrimary INSTANCE = new ItemPricesFeature.Contract.HolderPrimary();
        }

        final class HolderSecondary implements ItemPricesFeature.Contract {
            public static final ItemPricesFeature.Contract.HolderSecondary INSTANCE = new ItemPricesFeature.Contract.HolderSecondary();
        }

        final class DataHolder implements ItemPricesFeature.Contract {

            @JvmField
            public static final int COUNT = BazaarPriceService.SecondaryStateSnapshot.COMPOSE_STABILITY;

            public final BazaarPriceService.SecondaryStateSnapshot dataHolder;
            public final long timestamp;

            public DataHolder(BazaarPriceService.SecondaryStateSnapshot dataHolder, long timestamp) {
                this.dataHolder = dataHolder;
                this.timestamp = timestamp;
            }

            public final BazaarPriceService.SecondaryStateSnapshot getDataHolder() {
                return this.dataHolder;
            }

            public final long getTimestamp() {
                return this.timestamp;
            }
        }
    }

    public static final class ItemValueTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Map lookupMap;

        public ItemValueTask(Map lookupMap, Continuation continuation) {
            super(2, continuation);
            this.lookupMap = lookupMap;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            List resolvedSnapshots;
            try {
                Object rawResult;
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        List stacks = CollectionsKt.toList(this.lookupMap.values());
                        this.label = 1;
                        rawResult = BazaarPriceService.INSTANCE.executeAsync(stacks, this);
                        if (rawResult == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        rawResult = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                resolvedSnapshots = (List) rawResult;
            } catch (CancellationException cancelEx) {
                throw cancelEx;
            } catch (Exception ex) {
                NebulaClient.INSTANCE.getLOGGER().warn("Item value lookup failed: " + ex.getMessage(), ex);
                resolvedSnapshots = null;
            }
            final List capturedSnapshots = resolvedSnapshots;
            NebulaRuntime.processCompletionCallbackSecondary(() -> ItemPricesFeature.ItemValueTask.processLookupMap(this.lookupMap, capturedSnapshots));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemPricesFeature.ItemValueTask(this.lookupMap, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ItemPricesFeature.ItemValueTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processLookupMap(Map map, List snapshots) {
            long nowMs = System.currentTimeMillis();
            int idx = 0;
            for (Object keyObj : map.keySet()) {
                int currentIdx = idx++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String itemKey = (String) keyObj;
                ItemPricesFeature.Contract contract = snapshots != null
                        ? new ItemPricesFeature.Contract.DataHolder((BazaarPriceService.SecondaryStateSnapshot) snapshots.get(currentIdx), nowMs)
                        : ItemPricesFeature.Contract.Holder.INSTANCE;
                ItemPricesFeature.getHolder().put(itemKey, contract);
                ItemPricesFeature.processItemPricesFeature(
                        ItemPricesFeature.INSTANCE,
                        itemKey,
                        (ItemPricesFeature.Contract) MapsKt.getValue(ItemPricesFeature.getHolder(), itemKey)
                );
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
