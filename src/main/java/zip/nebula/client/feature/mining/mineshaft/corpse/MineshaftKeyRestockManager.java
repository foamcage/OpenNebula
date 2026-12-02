package zip.nebula.client.feature.mining.mineshaft.corpse;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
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
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;
import zip.nebula.client.network.http.HypixelApiClient;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
public final class MineshaftKeyRestockManager {

    public static final MineshaftKeyRestockManager.Companion COMPANION;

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

    @JvmField
    public static final int cachedCount;


    public MineshaftKeyRestockManager(MineshaftKeyInventorySnapshot mineshaftKeyInventory2, Map map, Function2 biHandler2) {
        this.mineshaftKeyInventory = mineshaftKeyInventory2;
        this.biHandler = biHandler2;
        this.entry = MineshaftKeyRestockManager.Stage.ARRIVE;
        this.deque = new ArrayDeque();
        this.lookupMap = new HashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            FrozenCorpseTier key = (FrozenCorpseTier) entry2.getKey();
            int idx = ((Number) entry2.getValue()).intValue();
            for (int i = 0; i < idx; i++) {
                if (this.deque.size() < 4) {
                    this.deque.addLast(key);
                }
            }
        }
    }

    public final boolean isEntry() {
        return this.entry != MineshaftKeyRestockManager.Stage.ARRIVE;
    }

    public final boolean isEntrySecondary() {
        if (this.entry == MineshaftKeyRestockManager.Stage.ENDED) {
            return false;
        } else {
            int idx = this.count++;
            idx = this.secondaryCount++;
            if (this.count > 1800) {
                this.setEntrySecondary("it took over 90 s");
                return false;
            } else {
                switch(this.entry) {
                    case ARRIVE:
                        this.updateKeyRestock();
                        break;
                    case PRICE:
                        this.updateDeque();
                        break;
                    case BUYING:
                        this.updateNothingBeing();
                        break;
                    case STASH:
                        this.updateMineshaftKey();
                        break;
                    case STASHING:
                        this.updateSecondaryText();
                    case ENDED:
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
                return this.entry != MineshaftKeyRestockManager.Stage.ENDED;
            }
        }
    }

    public final void setEntry(String str) {
        if (this.entry != MineshaftKeyRestockManager.Stage.ENDED) {
            if (MineshaftStateTracker.INSTANCE.canHandleLabelAux(str)) {
                if (this.lapis != null && this.extraCount == null) {
                    this.extraCount = this.secondaryCount;
                }
            } else {
                Object triple = MineshaftStateTracker.INSTANCE.parseTextExtra(str);
                if (triple != null) {
                    Triple triple2 = ((Triple) triple);
                    int idx = ((Number) triple2.component1()).intValue();
                    String text2 = (String) triple2.component2();
                    long val = ((Number) triple2.component3()).longValue();
                    Iterable itemSet = MineshaftCorpseKeySelector.INSTANCE.getItemSet();
                    Iterator it = itemSet.iterator();
                    triple = null;
                    while (it.hasNext()) {
                            Object obj = it.next();
                            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) obj;
                            if (!Objects.equals(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(frozenCorpseTier), text2)) {
                                continue;
                            }
                            triple = obj;
                            break;
                        }
                    Object frozenCorpseTier2 = (triple);
                    if ((FrozenCorpseTier)(triple) != null) {
                        FrozenCorpseTier frozenCorpseTier3 = ((FrozenCorpseTier) frozenCorpseTier2);
                        long val2 = val / (long) Math.max(1, idx);
                        if (frozenCorpseTier3 == this.lapis) {
                            this.timestamp = val2;
                        } else if (frozenCorpseTier3 == this.secondaryLapis) {
                            this.secondaryLapis = null;
                            this.updateAmount(val2);
                        } else {
                            this.lookupMap.merge(frozenCorpseTier3, idx, ((java.util.function.BiFunction) (arg, obj2) -> MineshaftKeyRestockManager.resolveCount(((kotlin.jvm.functions.Function2) (objVal, obj2Val) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2Val))), arg, obj2)));
                            this.extendedCount += idx;
                            this.updateAmount(val2);
                            String text3 = NebulaRuntime.computeText((double) val2);
                            NebulaChatLogger.processTextPrimary("Mineshaft", "Key restock: " + idx + " " + text2 + " came in after its Bazaar session ended, " + text3 + " each");
                        }
                    }
                }
            }
        }
    }

    public final void setEntrySecondary(String str) {
        if (this.entry != MineshaftKeyRestockManager.Stage.ENDED) {
            if (this.activeJob != null) {
                KotlinStdlib.cancelJob(this.activeJob, null, 1);
            }
            this.updateAltEntry();
            this.updateSecondaryEnabled();
            this.fallbackText = str;
            this.updateEntry();
        }
    }

    private void updateKeyRestock() {
        boolean matched = SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES && MinecraftAccessor.getPlayer() != null;
        this.altCount = matched && MinecraftAccessor.getInstance().gui.screen() == null ? this.altCount + 1 : 0;
        if (this.altCount >= 20 && MineshaftCorpseDetector.INSTANCE.isReadyPrimary()) {
            this.updateSecondaryCount();
        } else {
            if (this.secondaryCount >= 200) {
                this.fallbackText = "not back in the Dwarven Mines with no screen open after 10 s";
                this.updateEntry();
            }
        }
    }

    private void updateSecondaryCount() {
        this.secondaryCount = 0;
        this.secondaryEntry = null;
        this.activeJob = null;
        this.entry = this.text == null && !this.deque.isEmpty() ? MineshaftKeyRestockManager.Stage.PRICE : MineshaftKeyRestockManager.Stage.STASH;
    }

    private void updateDeque() {
        FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) this.deque.first();
        String value = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), frozenCorpseTier);
        String value2 = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), frozenCorpseTier);
        double value3 = this.resolveAmount();
        String str = this.resolveRebuyingTurned(value2, value, value3);
        if (str != null) {
            this.clearState(str);
        } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
            if (this.secondaryCount >= 20) {
                this.clearState("a screen stayed open");
            }
        } else if (this.activeJob == null) {
            this.activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new MineshaftKeyRestockManager.AsyncTask(this, value2, null));
        } else {
            MineshaftKeyRestockManager.StateSnapshot secondaryEntry2 = this.secondaryEntry;
            if (secondaryEntry2 == null) {
                if (this.secondaryCount >= 200) {
                    this.clearState("no Bazaar price in 10 s");
                }
            } else {
                String text2 = secondaryEntry2.getText();
                if (text2 != null) {
                    this.clearState("the Bazaar price couldn't be read (" + text2 + ")");
                } else {
                    Long timestamp2 = secondaryEntry2.getTimestamp();
                    if (timestamp2 != null) {
                        long val = timestamp2;
                        if (val > 30000L) {
                            this.clearState("the price is " + val / (long) 1000 + " s old, not buying");
                        } else {
                            Double amount2 = secondaryEntry2.getAmount();
                            if (amount2 != null) {
                                double value4 = amount2;
                                if (value4 > value3) {
                                    String text3 = NebulaRuntime.computeText(value4);
                                    String text4 = NebulaRuntime.computeText(value3);
                                    String text5 = text3;
                                    this.clearState("the " + value + " costs " + text5 + ", over the " + text4 + " cap");
                                } else {
                                    String text6 = this.resolveRebuyingTurned(value2, value, value3);
                                    if (text6 != null) {
                                        this.clearState(text6);
                                    } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
                                        this.clearState("a screen opened");
                                    } else {
                                        this.updateDeque(frozenCorpseTier, value3, value4, val);
                                    }
                                }
                            } else {
                                this.clearState("no " + value + " is offered on the Bazaar");
                            }
                        }
                    } else {
                        this.clearState("the Bazaar price has no time");
                    }
                }
            }
        }
    }

    private String resolveRebuyingTurned(String str, String str2, double doubleVal) {
        return !EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses() || doubleVal <= 0.0 ? "rebuying was turned off" : (!SkyBlockProfileTracker.INSTANCE.isExtendedActive() ? "no Booster Cookie" : (BazaarAutomationManager.INSTANCE.isRunning() ? "the Bazaar is busy with another feature" : (SkyBlockMenuHelper.invokeWithDefaultsAlt(SkyBlockMenuHelper.INSTANCE, str, str2, 0, 4, null) < 1 ? "no room for one more " + str2 : null)));
    }

    private void updateDeque(FrozenCorpseTier lapis2, double amount2, double doubleVal, long longVal) {
        this.deque.removeFirst();
        String value = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), lapis2);
        BazaarTarget bazaarTarget = new BazaarTarget(value, BazaarOrderSide.BUY, 1);
        this.altEntry = bazaarTarget;
        this.lapis = lapis2;
        this.amount = amount2;
        this.fallbackCount = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), lapis2), false, 2, null);
        this.extraCount = null;
        this.auxCount = null;
        this.timestamp = null;
        this.flag = null;
        this.insufficientcoins = null;
        this.entry = MineshaftKeyRestockManager.Stage.BUYING;
        this.secondaryCount = 0;
        String str = NebulaRuntime.computeText(doubleVal);
        long val = longVal / (long) 1000;
        String text2 = NebulaRuntime.computeText(amount2);
        long val2 = val;
        String text3 = str;
        NebulaChatLogger.logText("Mineshaft", "Restock: buying one " + value + ", " + text3 + " on the book (price " + val2 + " s old), cap " + text2);
        BazaarAutomationManager.INSTANCE.start(bazaarTarget, new BazaarSettings(((Runnable) () -> MineshaftKeyRestockManager.updateAltEntry(this, bazaarTarget)), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> MineshaftKeyRestockManager.resolveAltEntry(this, bazaarTarget, (BazaarFailureReason) bazaarFailureReason))));
    }

    private void updateNothingBeing() {
        if (this.lapis == null) {
            this.clearState("nothing was being bought");
        } else {
            FrozenCorpseTier lapis2 = this.lapis;
            String value = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), lapis2);
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (this.extraCount == null && (Objects.equals(textAlt, value + " \u279c Instant Buy") || Objects.equals(textAlt, "Confirm Instant Buy"))) {
                this.extraCount = this.secondaryCount;
            }
            boolean matched = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), lapis2), false, 2, null) > this.fallbackCount;
            if (!matched && this.timestamp == null && !Objects.equals(this.flag, true)) {
                if (!Objects.equals(this.flag, false)) {
                    Integer extraCount2 = this.extraCount;
                    if (extraCount2 != null && this.secondaryCount - extraCount2 >= 60) {
                        this.updateAltEntry();
                        this.clearState("the purchase wasn't confirmed in 3 s");
                    } else if (!this.shouldAltEntry() && this.secondaryCount > 2) {
                        this.updateAltEntry();
                        this.clearState("the Bazaar stopped without an answer");
                    } else if (this.secondaryCount >= 300) {
                        this.updateAltEntry();
                        this.clearState("no answer from the Bazaar in 15 s");
                    }
                } else {
                    String str;
                    label87: {
                        this.updateAltEntry();
                        if (this.insufficientcoins != null) {
                            str = this.insufficientcoins.name();
                            if (str != null) {
                                str = str.toLowerCase(Locale.ROOT);
                                if (str != null) {
                                    break label87;
                                }
                            }
                        }
                        str = "no reason";
                    }
                    this.clearState("the Bazaar failed (" + str + ")");
                }
            } else {
                int idx;
                if (this.auxCount != null) {
                    idx = this.auxCount;
                } else {
                    int secondaryCount2 = this.secondaryCount;
                    this.auxCount = secondaryCount2;
                    this.updateAltEntry();
                    idx = secondaryCount2;
                }
                int index = idx;
                if (this.timestamp != null || this.secondaryCount - index >= 20) {
                    this.updateLookupMap(lapis2);
                }
            }
        }
    }

    private void updateLookupMap(FrozenCorpseTier frozenCorpseTier) {
        String value = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), frozenCorpseTier);
        this.lookupMap.merge(frozenCorpseTier, 1, ((java.util.function.BiFunction) (arg, obj) -> MineshaftKeyRestockManager.resolveCountSecondary(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
        this.lapis = null;
        this.altEntry = null;
        Long timestamp2 = this.timestamp;
        if (timestamp2 == null) {
            this.secondaryLapis = frozenCorpseTier;
            this.clearState("no Bought line for the " + value + ", the price paid is unknown");
        } else {
            this.updateAmount(timestamp2);
            if ((double) timestamp2.longValue() > this.amount) {
                String str = NebulaRuntime.computeText((double) timestamp2.longValue());
                String text2 = NebulaRuntime.computeText(this.amount);
                String text3 = str;
                this.clearState("the " + value + " cost " + text3 + ", over the " + text2 + " cap");
            } else {
                NebulaChatLogger.logText("Mineshaft", "Restock: bought one " + value + " for " + NebulaRuntime.computeText((double) timestamp2.longValue()));
                this.updateSecondaryCount();
            }
        }
    }

    private void updateAmount(long longVal) {
        if (this.amount > 0.0 && (double) longVal > this.amount) {
            this.enabled = true;
        }
    }

    private void clearState(String text2) {
        this.lapis = null;
        this.altEntry = null;
        this.deque.clear();
        this.text = text2;
        this.updateSecondaryCount();
    }

    private void updateAltEntry() {
        if (this.altEntry != null) {
            BazaarTarget altEntry2 = this.altEntry;
            if (!BazaarAutomationManager.INSTANCE.isRunning() || BazaarAutomationManager.INSTANCE.getActiveTarget() == altEntry2) {
                if (BazaarAutomationManager.INSTANCE.isRunning()) {
                    BazaarAutomationManager.INSTANCE.stopIfRunning();
                }
                String itemName = altEntry2.getItemName();
                String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                if (textAlt != null) {
                    String text2 = textAlt;
                    if ((COMPANION.shouldStateVar(itemName, text2) ? text2 : null) != null) {
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                    }
                }
                this.biHandler.invoke("the " + itemName + " Bazaar page", ((kotlin.jvm.functions.Function1) str -> MineshaftKeyRestockManager.matchesText(itemName, (java.lang.String) str)));
            }
        }
    }

    private void updateMineshaftKey() {
        int idx = this.resolveMineshaftKey();
        if (!this.mineshaftKeyInventory.getFallbackEntries().isEmpty() && idx != 0) {
            if (!CorpseKeyStorageScanner.INSTANCE.isState()) {
                this.altText = "storage isn't fully read, open your Storage once";
                this.updateEntry();
            } else if (BackpackStorageTask.INSTANCE.isRunning()) {
                this.altText = "the backpack stash is busy with another feature";
                this.updateEntry();
            } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
                if (this.secondaryCount >= 20) {
                    this.altText = "a screen stayed open";
                    this.updateEntry();
                }
            } else {
                this.deferredCount = idx;
                this.secondaryEnabled = true;
                this.entry = MineshaftKeyRestockManager.Stage.STASHING;
                this.secondaryCount = 0;
                Map fallbackEntries = this.mineshaftKeyInventory.getFallbackEntries();
                Collection list = new ArrayList(fallbackEntries.size());
                for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(fallbackEntries.entrySet()))) {
                    int index = ((Number) entry2.getKey()).intValue();
                    Set value = (Set) entry2.getValue();
                    Iterable iterable = value;
                    Collection list2 = new ArrayList();
                    for (Object item : iterable) {
                        FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
                        String text2 = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMap().get(frozenCorpseTier);
                        if (text2 != null) {
                            String text3 = text2;
                            list2.add(text3);
                        }
                    }
                    Set set = CollectionsKt.toSet((List) list2);
                    list.add(new BackpackStorageTask.SecondaryActionEntry("corpse keys", CollectionsKt.listOf(Integer.valueOf(index)), ((kotlin.jvm.functions.Function1) stack -> MineshaftKeyRestockManager.matchesEntries(set, (ItemStack) stack))));
                }
                List list3 = (List) list;
                BackpackStorageTask.INSTANCE.processItems(list3, new BackpackStorageTask.PrimaryActionEntry(((kotlin.jvm.functions.Function0) () -> MineshaftKeyRestockManager.resolveSecondaryText(this)), ((kotlin.jvm.functions.Function1) str -> MineshaftKeyRestockManager.resolveSecondaryText(this, (java.lang.String) str))));
            }
        } else {
            this.updateEntry();
        }
    }

    private int resolveMineshaftKey() {
        Iterable iterable = CollectionsKt.flatten(this.mineshaftKeyInventory.getFallbackEntries().values());
        int idx = 0;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
            String str = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMap().get(frozenCorpseTier);
            if (str != null) {
                String text2 = str;
                list.add(text2);
            }
        }
        iterable = (List) list;
        idx = 0;
        for (Object item2 : iterable) {
            String text3 = (String) item2;
            int index = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, text3, false, 2, null);
            idx += index;
        }
        return idx;
    }

    private void updateSecondaryText() {
        String secondaryText2 = this.secondaryText;
        if (secondaryText2 == null) {
            if (!BackpackStorageTask.INSTANCE.isRunning() && this.secondaryCount > 2) {
                this.altText = "the stash stopped without an answer";
                this.updateEntry();
            } else if (this.secondaryCount >= 200) {
                this.updateSecondaryEnabled();
                this.altText = "the stash took over 10 s";
                this.updateEntry();
            }
        } else {
            this.pendingCount = this.deferredCount - this.resolveMineshaftKey();
            if (secondaryText2.length() > 0) {
                this.altText = secondaryText2;
            }
            this.updateEntry();
        }
    }

    private void updateSecondaryEnabled() {
        if (this.secondaryEnabled && BackpackStorageTask.INSTANCE.isRunning()) {
            BackpackStorageTask.INSTANCE.stopIfRunning();
            Iterator it = this.mineshaftKeyInventory.getFallbackEntries().keySet().iterator();
            while (it.hasNext()) {
                int idx = ((Number) it.next()).intValue();
                this.biHandler.invoke("Backpack " + idx, ((kotlin.jvm.functions.Function1) str -> MineshaftKeyRestockManager.canHandleCount(idx, (java.lang.String) str)));
            }
        }
    }

    private void updateEntry() {
        this.entry = MineshaftKeyRestockManager.Stage.ENDED;
        Iterable secondaryEntries = this.mineshaftKeyInventory.getSecondaryEntries();
        int idx = 0;
        Collection list = new ArrayList();
        for (Object item : secondaryEntries) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
            String str = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMap().get(frozenCorpseTier);
            if (str != null) {
                String text4 = str;
                list.add(text4);
            }
        }
        secondaryEntries = (List) list;
        idx = 0;
        for (Object item2 : secondaryEntries) {
            String text5 = (String) item2;
            int index = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, text5, false, 2, null);
            idx += index;
        }
        String[] strs = new String[4];
        Object strs2 = strs;
        byte sizeDp = 0;
        String text6;
        if (this.fallbackText != null) {
            String fallbackText2 = this.fallbackText;
            byte sizeDp2 = 0;
            String text7 = "ended: " + fallbackText2;
            strs2 = strs;
            sizeDp = sizeDp2;
            text6 = text7;
        } else {
            text6 = null;
        }
        ((String[]) strs2)[sizeDp] = text6;
        strs2 = strs;
        sizeDp = 1;
        if (this.text != null) {
            String text2 = this.text;
            byte sizeDp3 = 1;
            String text8 = "buying stopped: " + text2;
            strs2 = strs;
            sizeDp = sizeDp3;
            text6 = text8;
        } else {
            text6 = null;
        }
        ((String[]) strs2)[sizeDp] = text6;
        strs2 = strs;
        sizeDp = 2;
        if (this.altText != null) {
            String altText2 = this.altText;
            byte sizeDp4 = 2;
            String text9 = "nothing put back: " + altText2;
            strs2 = strs;
            sizeDp = sizeDp4;
            text6 = text9;
        } else {
            text6 = null;
        }
        ((String[]) strs2)[sizeDp] = text6;
        String text10 = "a key cost more than the cap";
        byte sizeDp5 = 3;
        boolean enabled2 = this.enabled;
        strs[sizeDp5] = enabled2 ? text10 : null;
        List list2 = CollectionsKt.listOfNotNull(strs);
        Object formatted = KotlinStdlib.joinToString(this.collectEntries(this.lookupMap).entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> MineshaftKeyRestockManager.resolveText((java.util.Map.Entry) entry)), 31);
        if (((CharSequence) formatted).length() == 0) {
            strs2 = (("none"));
        } else {
            strs2 = ((formatted));
        }
        String text11 = this.extendedCount > 0 ? " (" + this.extendedCount + " late)" : "";
        int pendingCount2 = this.pendingCount;
        String text12 = text11;
        Object obj = strs2;
        String text13 = "bought " + obj + text12 + ", put back " + pendingCount2;
        String text14;
        if (idx > 0 && this.pendingCount == 0) {
            String text3 = this.mineshaftKeyInventory.getText();
            if (text3 == null) {
                text3 = "storage";
            }
            text14 = " The keys taken from " + text3 + " stay in your inventory (" + idx + ").";
        } else {
            text14 = "";
        }
        text10 = text14;
        if (list2.isEmpty()) {
            NebulaChatLogger.logText("Mineshaft", "Restock: done, " + text13);
        } else {
            String formatted2 = KotlinStdlib.joinToString(list2, null, null, null, 0, null, null, 63);
            NebulaChatLogger.processTextPrimary("Mineshaft", "Key restock: " + formatted2 + " (" + text13 + ")." + text10);
        }
    }

    private double resolveAmount() {
        return EnterMineshaftsFeature.INSTANCE.getRebuyKeysUpTo().doubleValue() * 1000000.0;
    }

    private boolean shouldAltEntry() {
        return BazaarAutomationManager.INSTANCE.isRunning() && BazaarAutomationManager.INSTANCE.getActiveTarget() == this.altEntry;
    }

    private Map collectEntries(Map map) {
        LinkedHashMap map2 = new LinkedHashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            int idx = ((Number) entry2.getValue()).intValue();
            if (idx > 0) {
                map2.put(entry2.getKey(), entry2.getValue());
            }
        }
        Map map3 = map2;
        Map map4 = new LinkedHashMap(MapsKt.mapCapacity(map3.size()));
        Iterable entries = map3.entrySet();
        Map map5 = map4;
        for (Object item : entries) {
            Entry entry3 = (Entry) item;
            String str = ((FrozenCorpseTier) entry3.getKey()).getLabel().toLowerCase(Locale.ROOT);
            Entry entry4 = (Entry) item;
            String text2 = str;
            entry3 = (Entry) entry4.getValue();
            map5.put(text2, entry3);
        }
        return map5;
    }

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final void updateAltEntry(MineshaftKeyRestockManager mineshaftKeyRestockManager, BazaarTarget bazaarTarget) {
        if (mineshaftKeyRestockManager.altEntry == bazaarTarget) {
            mineshaftKeyRestockManager.flag = true;
        }
    }

    public static final Unit resolveAltEntry(MineshaftKeyRestockManager mineshaftKeyRestockManager, BazaarTarget bazaarTarget, BazaarFailureReason bazaarFailureReason) {
        if (mineshaftKeyRestockManager.altEntry == bazaarTarget) {
            mineshaftKeyRestockManager.insufficientcoins = bazaarFailureReason;
            mineshaftKeyRestockManager.flag = false;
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

    public static final Unit resolveSecondaryText(MineshaftKeyRestockManager mineshaftKeyRestockManager) {
        mineshaftKeyRestockManager.secondaryText = "";
        return Unit.INSTANCE;
    }

    public static final Unit resolveSecondaryText(MineshaftKeyRestockManager mineshaftKeyRestockManager, String str) {
        mineshaftKeyRestockManager.secondaryText = str;
        return Unit.INSTANCE;
    }

    public static final boolean canHandleCount(int idx, String str) {
        return Objects.equals(StorageIndexSerializer.INSTANCE.resolveContextForLabel(str), new StoragePageKey(StorageContainerKind.BACKPACK, idx));
    }

    public static final CharSequence resolveText(Entry entry2) {
        return entry2.getValue() + " " + entry2.getKey();
    }

    public static final void updateSecondaryEntry(MineshaftKeyRestockManager mineshaftKeyRestockManager, MineshaftKeyRestockManager.StateSnapshot stateSnapshot) {
        mineshaftKeyRestockManager.secondaryEntry = stateSnapshot;
    }

    public MineshaftKeyRestockManager(MineshaftKeyInventorySnapshot mineshaftKeyInventorySnapshot, Map map, Function2 block, DefaultConstructorMarker defaultMarker) {
        this(mineshaftKeyInventorySnapshot, map, block);
    }

    static {
        COMPANION = new MineshaftKeyRestockManager.Companion(null);
        cachedCount = 8;
    }



    


    public static final class Companion {

        public Companion() {
        }

        public final MineshaftKeyRestockManager resolveMineshaftKey(MineshaftKeyInventorySnapshot mineshaftKeyInventorySnapshot, Function2 block) {
            Map map;
            if (EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses() && EnterMineshaftsFeature.INSTANCE.getRebuyKeysUpTo().doubleValue() > 0.0) {
                Map entries = mineshaftKeyInventorySnapshot.getEntries();
                LinkedHashMap map2 = new LinkedHashMap();
                for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(entries.entrySet()))) {
                    int idx = ((Number) entry2.getValue()).intValue();
                    if (idx > 0) {
                        map2.put(entry2.getKey(), entry2.getValue());
                    }
                }
                map = map2;
            } else {
                map = MapsKt.emptyMap();
            }
            Map map3 = map;
            return map3.isEmpty() && mineshaftKeyInventorySnapshot.getFallbackEntries().isEmpty() ? null : new MineshaftKeyRestockManager(mineshaftKeyInventorySnapshot, map3, block, null);
        }

        public final boolean shouldStateVar(String str, String str2) {
            return Objects.equals(str2, "Bazaar \u279c \"" + str + "\"") || str2.endsWith(" \u279c " + str) || Objects.equals(str2, str + " \u279c Instant Buy") || Objects.equals(str2, "Confirm Instant Buy");
        }

        // $VF: Handled exception range with multiple entry points by splitting it
        // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
        private Object executeAsync(String str, Continuation continuation) {
            Long val = null;
            JsonArray jsonArr = null;
            Double value = null;
            MineshaftKeyRestockManager.Companion.AsyncContinuation asyncContinuation;
            label140: {
                if (continuation instanceof MineshaftKeyRestockManager.Companion.AsyncContinuation) {
                    asyncContinuation = (MineshaftKeyRestockManager.Companion.AsyncContinuation) continuation;
                    if ((asyncContinuation.count & -2147483648) != 0) {
                        asyncContinuation.count -= Integer.MIN_VALUE;
                        break label140;
                    }
                }
                asyncContinuation = new MineshaftKeyRestockManager.Companion.AsyncContinuation(this, continuation);
            }
            Object cancellationException;
            label155: {
                label132: {
                    Object result = asyncContinuation.result;
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(asyncContinuation.count) {
                        case 0:
                            ResultKt.throwOnFailure(result);
                            try {
                                String text2 = "https://api.hypixel.net/v2/skyblock/bazaar?t=" + System.currentTimeMillis();
                                asyncContinuation.state = str;
                                asyncContinuation.count = 1;
                                cancellationException = HypixelApiClient.INSTANCE.executeAsync(text2, asyncContinuation);
                            } catch (CancellationException ex) {
                                cancellationException = ex;
                                break label155;
                            } catch (Exception ex2) {
                                cancellationException = ((ex2));
                                break label132;
                            }
                            if (cancellationException == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            str = (String) asyncContinuation.state;
                            try {
                                ResultKt.throwOnFailure(result);
                                cancellationException = result;
                                break;
                            } catch (CancellationException ex3) {
                                cancellationException = ex3;
                                break label155;
                            } catch (Exception ex4) {
                                cancellationException = ((ex4));
                                break label132;
                            }
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    try {
                        JsonObject jsonObj;
                        long val2;
                        label118: {
                            Object text3 = (cancellationException);
                            val2 = System.currentTimeMillis();
                            jsonObj = JsonElementKt.getJsonObject(NebulaRuntime.getJSON().parseToJsonElement(((String) text3)));
                            JsonElement jsonElem = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj, "lastUpdated");
                            if (jsonElem != null) {
                                JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(jsonElem);
                                if (jsonPrimitive != null) {
                                    val = JsonElementKt.getLongOrNull(jsonPrimitive);
                                    break label118;
                                }
                            }
                            val = null;
                        }
                        Long val3;
                        label113: {
                            val3 = val;
                            JsonElement jsonElem2 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj, "products");
                            if (jsonElem2 != null) {
                                JsonObject jsonObject = JsonElementKt.getJsonObject(jsonElem2);
                                if (jsonObject != null) {
                                    JsonElement jsonElem3 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObject, str);
                                    if (jsonElem3 != null) {
                                        JsonObject jsonObject2 = JsonElementKt.getJsonObject(jsonElem3);
                                        if (jsonObject2 != null) {
                                            JsonElement jsonElem4 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObject2, "buy_summary");
                                            if (jsonElem4 != null) {
                                                jsonArr = JsonElementKt.getJsonArray(jsonElem4);
                                                break label113;
                                            }
                                        }
                                    }
                                }
                            }
                            jsonArr = null;
                        }
                        label105: {
                            JsonArray jsonArr2 = jsonArr;
                            if (jsonArr2 != null) {
                                JsonElement jsonElem5 = (JsonElement) CollectionsKt.firstOrNull(jsonArr2);
                                if (jsonElem5 != null) {
                                    JsonObject jsonObject3 = JsonElementKt.getJsonObject(jsonElem5);
                                    if (jsonObject3 != null) {
                                        JsonElement jsonElem6 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObject3, "pricePerUnit");
                                        if (jsonElem6 != null) {
                                            JsonPrimitive jsonPrimitive2 = JsonElementKt.getJsonPrimitive(jsonElem6);
                                            if (jsonPrimitive2 != null) {
                                                value = JsonElementKt.getDoubleOrNull(jsonPrimitive2);
                                                break label105;
                                            }
                                        }
                                    }
                                }
                            }
                            value = null;
                        }
                        Double value2 = value;
                        JsonElement jsonElem7 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj, "success");
                        if (jsonElem7 != null) {
                            JsonPrimitive jsonPrimitive3 = JsonElementKt.getJsonPrimitive(jsonElem7);
                            if (jsonPrimitive3 != null) {
                                return Objects.equals(JsonElementKt.getBooleanOrNull(jsonPrimitive3), Boolean.valueOf(false)) ? new MineshaftKeyRestockManager.StateSnapshot(null, null, "the answer says no success") : (val3 == null ? new MineshaftKeyRestockManager.StateSnapshot(null, null, "no lastUpdated in the answer") : new MineshaftKeyRestockManager.StateSnapshot(value2, Long.valueOf(val2 - val3), null));
                            }
                        }
                        return false ? new MineshaftKeyRestockManager.StateSnapshot(null, null, "the answer says no success") : (val3 == null ? new MineshaftKeyRestockManager.StateSnapshot(null, null, "no lastUpdated in the answer") : new MineshaftKeyRestockManager.StateSnapshot(value2, Long.valueOf(val2 - val3), null));
                    } catch (CancellationException ex5) {
                        cancellationException = ex5;
                        break label155;
                    } catch (Exception ex6) {
                        cancellationException = ((ex6));
                    }
                }
                Exception ex7 = ((CancellationException) cancellationException);
                MineshaftKeyRestockManager.StateSnapshot stateSnapshot = null;
                String message = ex7.getMessage();
                if (message == null) {
                    message = ex7.getClass().getSimpleName();
                }
                String text4 = message;
                stateSnapshot = new MineshaftKeyRestockManager.StateSnapshot(null, null, StringsKt.take(text4, 120));
                return stateSnapshot;
            }
            CancellationException cancellationException2 = ((CancellationException) cancellationException);
            throw cancellationException2;
        }

        public static final Object executeAsync(MineshaftKeyRestockManager.Companion companion, String str, Continuation continuation) {
            return companion.executeAsync(str, continuation);
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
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

    public static enum Stage {

        ARRIVE,
        PRICE,
        BUYING,
        STASH,
        STASHING,
        ENDED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class StateSnapshot {

        public final Double amount;

        public final Long timestamp;

        public final String text;

        public StateSnapshot(Double amount2, Long timestamp2, String text2) {
            this.amount = amount2;
            this.timestamp = timestamp2;
            this.text = text2;
        }

        public final Double getAmount() {
            return this.amount;
        }

        public final Long getTimestamp() {
            return this.timestamp;
        }

        public final String getText() {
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
            MineshaftKeyRestockManager mineshaftKeyRestockManager;
            Object item;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    mineshaftKeyRestockManager = this.this$0;
                    item = MineshaftKeyRestockManager.COMPANION;
                    String text2 = this.text;
                    Continuation continuation = this;
                    this.state = mineshaftKeyRestockManager;
                    this.label = 1;
                    item = MineshaftKeyRestockManager.Companion.executeAsync((MineshaftKeyRestockManager.Companion) item, text2, continuation);
                    if (item == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    mineshaftKeyRestockManager = (MineshaftKeyRestockManager) this.state;
                    ResultKt.throwOnFailure(obj);
                    item = obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            MineshaftKeyRestockManager.updateSecondaryEntry(mineshaftKeyRestockManager, (MineshaftKeyRestockManager.StateSnapshot) item);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MineshaftKeyRestockManager.AsyncTask(this.this$0, this.text, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MineshaftKeyRestockManager.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

}
