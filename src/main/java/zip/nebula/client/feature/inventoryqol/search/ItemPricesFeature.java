package zip.nebula.client.feature.inventoryqol.search;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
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
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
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
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InventoryEvents.ItemTooltipEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ItemPricesFeature implements FeatureBase {

    public static final ItemPricesFeature INSTANCE = new ItemPricesFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory itemPricesCategory = ConfigManager.getOrCreateCategoryWithDefaults(InventoryQolModule.INSTANCE.getConfigManager(), "Item Prices", null, 2, null);

    public static final int COUNT = Util.getPlatform() == OS.OSX ? 8 : 2;

    public static final String LABEL = COUNT == 8 ? "Command+Shift" : "Ctrl+Shift";

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Item Prices", "Shows bazaar, lowest BIN and NPC sell prices in item tooltips. Press Shift over an item for market details, or " + LABEL + " to view its lowest comparable BIN auction.", null, null, 24, null);

    public static final ItemPricesFeature.Holder holder = new ItemPricesFeature.Holder();

    public static final LinkedHashMap orderedMap = new LinkedHashMap();

    public static Job activeJob;

    public static long timestamp;

    public static int tickCounter;

    public static ItemPricesFeature.ScreenHolder screenHolder;

    public static final Regex MATCH_PATTERN = new Regex("[0-9a-fA-F]{32}|[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    public static final void processItemPricesFeature(ItemPricesFeature itemPricesFeature) {
        itemPricesFeature.resetState();
    }

    private void resetState() {
        if (!orderedMap.isEmpty()) {
            Map map = MapsKt.toMap(orderedMap);
            orderedMap.clear();
            CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new ItemPricesFeature.ItemValueTask(map, null));
        }
    }

    private MutableComponent computeMutableComponent(String str, long longVal, Boolean boolVal) {
        String text = this.resolveLabelForDistance((double) longVal);
        MutableComponent mutableComponent = Objects.equals(boolVal, true) ? Component.literal(text).withStyle(ChatFormatting.GOLD) : Component.literal("~" + text).withStyle(ChatFormatting.GRAY);
        return this.computeMutableComponent(str).append(mutableComponent);
    }

    private Component resolveComponentForLabel(String str, double doubleVal, int idx) {
        MutableComponent mutableComponent = this.computeMutableComponent(str).append(Component.literal(this.resolveLabelForDistance(doubleVal)).withStyle(ChatFormatting.GOLD));
        if (idx > 1) {
            mutableComponent.append(Component.literal(" (x" + idx + ")").withStyle(ChatFormatting.DARK_GRAY));
        }
        return mutableComponent;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final ItemPricesFeature.Holder getHolder() {
        return holder;
    }

    private String resolveLabelForDistance(double doubleVal) {
        return doubleVal >= 1000.0 ? NebulaRuntime.computeText(doubleVal) : NebulaRuntime.formatTextExtra(Math.rint(doubleVal * (double) 10) / (double) 10);
    }

    private void applyLabel(String str, ItemPricesFeature.Contract contract) {
        if (screenHolder != null) {
            ItemPricesFeature.ScreenHolder screenHolder2 = screenHolder;
            ItemPricesFeature.ScreenHolder screenHolder3 = Objects.equals(screenHolder2.getLabel(), str) ? screenHolder2 : null;
            if (screenHolder3 != null) {
                ItemPricesFeature.ScreenHolder screenHolder4 = screenHolder3;
                screenHolder = null;
                if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && MinecraftAccessor.getInstance().gui.screen() == screenHolder4.getScreen()) {
                    if (!Objects.equals(SkyBlockItemUtils.resolveTextSecondary(HoveredSlotTracker.INSTANCE.getItemStack()), str)) {
                        return;
                    }
                    if (Objects.equals(contract, ItemPricesFeature.Contract.Holder.INSTANCE)) {
                        NebulaChatLogger.processTextSecondary("Item Prices", "Could not look up the comparable BIN auction.");
                    } else if (Objects.equals(contract, ItemPricesFeature.Contract.HolderPrimary.INSTANCE)) {
                        NebulaChatLogger.processTextPrimary("Item Prices", "Price lookups are rate limited. Try again shortly.");
                    } else if (contract instanceof ItemPricesFeature.Contract.DataHolder) {
                        BazaarPriceService.SecondaryStateSnapshot dataHolder = ((ItemPricesFeature.Contract.DataHolder) contract).getDataHolder();
                        String text = dataHolder != null ? dataHolder.getSecondaryText() : null;
                        if (text == null || !MATCH_PATTERN.matches(text)) {
                            NebulaChatLogger.processTextPrimary("Item Prices", "No comparable BIN auction is available for this item.");
                            return;
                        }
                        NebulaChatLogger.valueWithDefaults("/viewauction " + text, false, 2, null);
                    } else if (!Objects.equals(contract, ItemPricesFeature.Contract.HolderSecondary.INSTANCE)) {
                        throw new NoWhenBranchMatchedException();
                    }
                    return;
                }
                return;
            }
        }
    }





    private List resolveItemsForItemStack(ItemStack stack) {
        CharSequence str = SkyBlockItemUtils.resolveTextSecondary(stack);
        if (str.length() == 0) {
            return CollectionsKt.emptyList();
        } else {
            String text = (String) str;
            ItemPricesFeature.Contract contract = (ItemPricesFeature.Contract) holder.get(text);
            List list;
            if (contract == null) {
                list = CollectionsKt.listOf(Component.literal("Press Shift for more info").withStyle(ChatFormatting.DARK_GRAY));
            } else if (Objects.equals(contract, ItemPricesFeature.Contract.HolderSecondary.INSTANCE)) {
                list = CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("fetching...").withStyle(ChatFormatting.DARK_GRAY)));
            } else if (Objects.equals(contract, ItemPricesFeature.Contract.HolderPrimary.INSTANCE)) {
                list = CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("rate limited").withStyle(ChatFormatting.RED)));
            } else if (Objects.equals(contract, ItemPricesFeature.Contract.Holder.INSTANCE)) {
                list = CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("lookup failed").withStyle(ChatFormatting.RED)));
            } else {
                if (!(contract instanceof ItemPricesFeature.Contract.DataHolder)) {
                    throw new NoWhenBranchMatchedException();
                }
                BazaarPriceService.SecondaryStateSnapshot dataHolder = ((ItemPricesFeature.Contract.DataHolder) contract).getDataHolder();
                if (dataHolder == null) {
                    return CollectionsKt.listOf(this.computeMutableComponent("Market Info").append(Component.literal("unknown").withStyle(ChatFormatting.DARK_GRAY)));
                }
                BazaarPriceService.SecondaryStateSnapshot secondaryStateSnapshot = dataHolder;
                List listBuilder = CollectionsKt.createListBuilder();
                Long timestamp2 = secondaryStateSnapshot.getTimestamp();
                if (timestamp2 != null) {
                    long val = timestamp2.longValue();
                    MutableComponent mutableComponent = INSTANCE.computeMutableComponent("Value", val, secondaryStateSnapshot.isFlag());
                    String text2 = INSTANCE.resolveLabelForTimestamp(((ItemPricesFeature.Contract.DataHolder) contract).getTimestamp());
                    if (text2 != null) {
                        String text3 = text2;
                        mutableComponent.append(Component.literal(" (" + text3 + " ago)").withStyle(ChatFormatting.DARK_GRAY));
                    }
                    listBuilder.add(mutableComponent);
                }
                Long secondaryTimestamp = secondaryStateSnapshot.getSecondaryTimestamp();
                if (secondaryTimestamp != null) {
                    long val2 = secondaryTimestamp.longValue();
                    listBuilder.add(INSTANCE.computeMutableComponent("Suggested Listing", val2, secondaryStateSnapshot.isFlag()));
                }
                Double amount = secondaryStateSnapshot.getAmount();
                if (amount != null) {
                    double value = amount.doubleValue();
                    listBuilder.add(INSTANCE.computeMutableComponent("Average Daily Sales").append(Component.literal(NebulaRuntime.formatTextExtra(value)).withStyle(ChatFormatting.GOLD)));
                }
                if (secondaryStateSnapshot.getSecondaryText() != null) {
                    listBuilder.add(Component.literal(LABEL + " to view comparable BIN").withStyle(ChatFormatting.DARK_GRAY));
                }
                if (listBuilder.isEmpty()) {
                    listBuilder.add(INSTANCE.computeMutableComponent("Market Info").append(Component.literal("unknown").withStyle(ChatFormatting.DARK_GRAY)));
                }
                list = CollectionsKt.build(listBuilder);
            }
            return list;
        }
    }


    @Subscribe
    private void onItemTooltipEvent(ItemTooltipEvent itemTooltipEvent) {
        Long val = null;
        if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            ItemStack stack = itemTooltipEvent.getStack();
            String str = SkyblockItemIdResolver.INSTANCE.resolveItemId(stack);
            if (str != null) {
                String text = str;
                int idx = (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0 ? stack.getCount() : 1;
                List list = new ArrayList();
                BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(text);
                if (helper != null) {
                    Double buyPrice = helper.getBuyPrice();
                    double value = buyPrice.doubleValue();
                    Double value2 = value > 0.0 ? buyPrice : null;
                    if ((value > 0.0 ? buyPrice : null) != null) {
                        value = value2.doubleValue();
                        list.add(INSTANCE.resolveComponentForLabel("Bazaar Insta-Buy", value * (double) idx, idx));
                    }
                    buyPrice = helper.getSellPrice();
                    value = buyPrice.doubleValue();
                    Double value3 = value > 0.0 ? buyPrice : null;
                    if ((value > 0.0 ? buyPrice : null) != null) {
                        value = value3.doubleValue();
                        list.add(INSTANCE.resolveComponentForLabel("Bazaar Insta-Sell", value * (double) idx, idx));
                    }
                } else {
                    Long val2 = BazaarPriceService.INSTANCE.resolveSecondaryEntry(text);
                    if (val2 != null) {
                        long val3 = val2.longValue();
                        list.add(INSTANCE.resolveComponentForLabel("Raw LBIN", (double) val3 * (double) idx, idx));
                    }
                    label94: {
                        Object obj = holder.get(SkyBlockItemUtils.resolveTextSecondary(stack));
                        ItemPricesFeature.Contract.DataHolder dataHolder = obj instanceof ItemPricesFeature.Contract.DataHolder ? (ItemPricesFeature.Contract.DataHolder) obj : null;
                        if (obj instanceof ItemPricesFeature.Contract.DataHolder) {
                            BazaarPriceService.SecondaryStateSnapshot dataHolder2 = dataHolder.getDataHolder();
                            if (dataHolder2 != null) {
                                val = dataHolder2.getAltTimestamp();
                                break label94;
                            }
                        }
                        val = null;
                    }
                    Long val4 = val;
                    if (val4 != null) {
                        long val5 = val4.longValue();
                        list.add(INSTANCE.resolveComponentForLabel("Precise LBIN", (double) val5 * (double) idx, idx));
                    }
                    CollectionsKt.addAll(list, this.resolveItemsForItemStack(stack));
                }
                Double value4 = BazaarPriceService.INSTANCE.resolveAmount(text);
                if (value4 != null) {
                    double value5 = value4.doubleValue();
                    list.add(INSTANCE.resolveComponentForLabel("NPC Sell", value5 * (double) idx, idx));
                }
                if (!list.isEmpty()) {
                    itemTooltipEvent.getLines().add(Component.empty());
                    CollectionsKt.addAll(itemTooltipEvent.getLines(), list);
                }
            }
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return itemPricesCategory;
    }











    private String resolveLabelForTimestamp(long longVal) {
        long val = (System.currentTimeMillis() - longVal) / (long) '\uea60';
        return val < 1L ? null : (val < 60L ? val + "m" : val / (long) 60 + "h");
    }

    private MutableComponent computeMutableComponent(String str) {
        return Component.literal(str + ": ").withStyle(ChatFormatting.GRAY);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(ItemPricesFeature.class, "enabled", "getEnabled()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    @Subscribe
    private void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
        if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && rawKeyEvent.getAction() == 1) {
            if (rawKeyEvent.getKey().getType() == Type.KEYSYM) {
                int idx = KeybindDisplayFormatter.INSTANCE.resolveCountAlt(rawKeyEvent.getKey().getValue());
                int index = KeybindDisplayFormatter.INSTANCE.getCount() | idx;
                int index2 = COUNT | 1;
                boolean flag = (index & 15) == index2 && (idx == 1 || idx == COUNT);
                if (flag || idx == 1) {
                    Screen screen = MinecraftAccessor.getInstance().gui.screen();
                    if (screen != null) {
                        Screen screen2 = screen;
                        ItemStack itemStack = HoveredSlotTracker.INSTANCE.getItemStack();
                        CharSequence str = SkyBlockItemUtils.resolveTextSecondary(itemStack);
                        if (str.length() == 0) {
                        } else {
                            String text = (String) str;
                            if (flag) {
                                screenHolder = new ItemPricesFeature.ScreenHolder(screen2, text);
                            }
                            ItemPricesFeature.Contract contract = (ItemPricesFeature.Contract) holder.get(text);
                            if (!Objects.equals(contract, ItemPricesFeature.Contract.HolderSecondary.INSTANCE)) {
                                long nowMs = System.currentTimeMillis();
                                if (contract instanceof ItemPricesFeature.Contract.DataHolder && nowMs - ((ItemPricesFeature.Contract.DataHolder) contract).getTimestamp() < 60000L) {
                                    if (flag) {
                                        this.applyLabel(text, contract);
                                    }
                                } else {
                                    if (nowMs - timestamp >= 60000L) {
                                        timestamp = nowMs;
                                        tickCounter = 0;
                                    }
                                    if (tickCounter >= 60) {
                                        holder.put(text, ItemPricesFeature.Contract.HolderPrimary.INSTANCE);
                                        this.applyLabel(text, ItemPricesFeature.Contract.HolderPrimary.INSTANCE);
                                    } else {
                                        int index3 = tickCounter++;
                                        holder.put(text, ItemPricesFeature.Contract.HolderSecondary.INSTANCE);
                                        orderedMap.put(text, itemStack.copy());
                                        if (activeJob != null) {
                                            KotlinStdlib.cancelJob(activeJob, null, 1);
                                        }
                                        activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new ItemPricesFeature.AsyncTask(null));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    public static final void processItemPricesFeature(ItemPricesFeature itemPricesFeature, String str, ItemPricesFeature.Contract contract) {
        itemPricesFeature.applyLabel(str, contract);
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

        public boolean canHandleLabel(String str) {
            return super.containsKey(str);
        }

        public Collection getCollection() {
            return super.values();
        }

        public ItemPricesFeature.Contract resolveContractForLabel(String str) {
            return (ItemPricesFeature.Contract) super.get(str);
        }

        public Set getItemSetPrimary() {
            return super.keySet();
        }

        public boolean canHandleLabel(String str, ItemPricesFeature.Contract contract) {
            return super.remove(str, contract);
        }

        public ItemPricesFeature.Contract resolveContractForLabelPrimary(String str) {
            return (ItemPricesFeature.Contract) super.remove(str);
        }

        @Override
        public final Object remove(Object obj) {
            return !(obj instanceof String) ? null : this.resolveContractForLabelPrimary((String) obj);
        }

        @Override
        public final boolean remove(Object obj, Object obj2) {
            if (!(obj instanceof String)) {
                return false;
            } else {
                return ((obj2 instanceof ItemPricesFeature.Contract)) && (this.canHandleLabel((String) obj, (ItemPricesFeature.Contract) obj2));
            }
        }

        @Override
        public final int size() {
            return this.getCount();
        }

        @Override
        public final Object get(Object obj) {
            return !(obj instanceof String) ? null : this.resolveContractForLabel((String) obj);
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
        public final boolean containsValue(Object obj) {
            return ((obj instanceof ItemPricesFeature.Contract)) && (this.canHandleContract((ItemPricesFeature.Contract) obj));
        }

        @Override
        public final boolean containsKey(Object obj) {
            return ((obj instanceof String)) && (this.canHandleLabel((String) obj));
        }

        @Override
        public final Object getOrDefault(Object obj, Object obj2) {
            return !(obj instanceof String) ? obj2 : this.resolveContractForLabel((String) obj, (ItemPricesFeature.Contract) obj2);
        }

        @Override
        public boolean removeEldestEntry(Entry entry) {
            return this.size() > 1000;
        }

        public ItemPricesFeature.Contract resolveContractForLabel(String str, ItemPricesFeature.Contract contract) {
            return (ItemPricesFeature.Contract) super.getOrDefault(str, contract);
        }
    }

    public static final class ScreenHolder {

        public final Screen screen;

        public final String label;

        public ScreenHolder(Screen screen2, String label2) {
            this.screen = screen2;
            this.label = label2;
        }

        public final Screen getScreen() {
            return this.screen;
        }

        public final String getLabel() {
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
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    long val = DurationKt.toDuration(300L, DurationUnit.MILLISECONDS);
                    Continuation continuation = this;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) ItemPricesFeature.AsyncTask::updateState));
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

        public static final class Holder implements ItemPricesFeature.Contract {

            public static final ItemPricesFeature.Contract.Holder INSTANCE = new ItemPricesFeature.Contract.Holder();
        }

        public static final class HolderPrimary implements ItemPricesFeature.Contract {

            public static final ItemPricesFeature.Contract.HolderPrimary INSTANCE = new ItemPricesFeature.Contract.HolderPrimary();
        }

        public static final class HolderSecondary implements ItemPricesFeature.Contract {

            public static final ItemPricesFeature.Contract.HolderSecondary INSTANCE = new ItemPricesFeature.Contract.HolderSecondary();
        }

        public static final class DataHolder implements ItemPricesFeature.Contract {

            public final BazaarPriceService.SecondaryStateSnapshot dataHolder;

            public final long timestamp;

            @JvmField
            public static final int COUNT = BazaarPriceService.SecondaryStateSnapshot.COMPOSE_STABILITY;

            public DataHolder(BazaarPriceService.SecondaryStateSnapshot dataHolder2, long timestamp2) {
                this.dataHolder = dataHolder2;
                this.timestamp = timestamp2;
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

        public ItemValueTask(Map lookupMap2, Continuation continuation) {
            super(2, continuation);
            this.lookupMap = lookupMap2;
        }

        // $VF: Handled exception range with multiple entry points by splitting it
        // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
        @Override
        public final Object invokeSuspend(Object obj) {
            List list;
            label45: {
                Object cancellationException;
                label44: {
                    label43: {
                        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                        switch(this.label) {
                            case 0:
                                ResultKt.throwOnFailure(obj);
                                try {
                                    List list2 = CollectionsKt.toList(this.lookupMap.values());
                                    Continuation continuation = this;
                                    this.label = 1;
                                    cancellationException = BazaarPriceService.INSTANCE.executeAsync(list2, continuation);
                                } catch (CancellationException ex) {
                                    cancellationException = ex;
                                    break label44;
                                } catch (Exception ex2) {
                                    cancellationException = ((ex2));
                                    break label43;
                                }
                                if (cancellationException == coroutineSuspended) {
                                    return coroutineSuspended;
                                }
                                break;
                            case 1:
                                try {
                                    ResultKt.throwOnFailure(obj);
                                    cancellationException = obj;
                                    break;
                                } catch (CancellationException ex3) {
                                    cancellationException = ex3;
                                    break label44;
                                } catch (Exception ex4) {
                                    cancellationException = ((ex4));
                                    break label43;
                                }
                            default:
                                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        try {
                            list = (List) cancellationException;
                            break label45;
                        } catch (CancellationException ex5) {
                            cancellationException = ex5;
                            break label44;
                        } catch (Exception ex6) {
                            cancellationException = ((ex6));
                        }
                    }
                    Exception ex7 = ((CancellationException) cancellationException);
                    NebulaClient.INSTANCE.getLOGGER().warn("Item value lookup failed: " + ex7.getMessage());
                    list = null;
                    break label45;
                }
                CancellationException cancellationException2 = ((CancellationException) cancellationException);
                throw cancellationException2;
            }
            final java.util.List captured1 = list;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> ItemPricesFeature.ItemValueTask.processLookupMap(this.lookupMap, captured1)));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemPricesFeature.ItemValueTask(this.lookupMap, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ItemPricesFeature.ItemValueTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processLookupMap(Map map, List list) {
            long nowMs = System.currentTimeMillis();
            Iterable keys = map.keySet();
            int idx = 0;
            for (Object item : keys) {
                int index = idx++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String str = (String) item;
                Map holder2 = ItemPricesFeature.getHolder();
                ItemPricesFeature.Contract contract;
                if (list != null) {
                    contract = new ItemPricesFeature.Contract.DataHolder((BazaarPriceService.SecondaryStateSnapshot) list.get(index), nowMs);
                } else {
                    contract = ItemPricesFeature.Contract.Holder.INSTANCE;
                }
                ItemPricesFeature.Contract contract2 = contract;
                holder2.put(str, contract2);
                ItemPricesFeature.processItemPricesFeature(ItemPricesFeature.INSTANCE, str, (ItemPricesFeature.Contract) MapsKt.getValue(ItemPricesFeature.getHolder(), str));
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
