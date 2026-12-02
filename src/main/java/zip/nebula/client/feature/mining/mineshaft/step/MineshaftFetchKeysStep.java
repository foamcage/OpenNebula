package zip.nebula.client.feature.mining.mineshaft.step;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.NamedStorageEntry;
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftStasherClient;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseKeyStorageScanner;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftKeySlotRef;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftStorageKeyPlan;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionTracker;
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
        if (this.mineshaftStasherClient != null) {
            MineshaftStasherClient mineshaftStasherClient2 = this.mineshaftStasherClient;
            this.mineshaftStasherClient = null;
            this.updateMineshaftSession(mineshaftStasherClient2, "stopped");
            String took = mineshaftStasherClient2.getTook();
            if (took != null) {
                String str = took;
                this.updateSecondaryOrdered(str);
            }
        }
    }

    @Override
    public MineshaftStepOutcome tickTask() {
        MineshaftStepOutcome mineshaftStepOutcome = this.resolveEnabled();
        if (mineshaftStepOutcome == MineshaftStepOutcome.RUNNING) {
            return mineshaftStepOutcome;
        } else {
            MineshaftCorpseDetector.INSTANCE.updateStateFallback();
            String text2 = this.mineshaftSessionTracker.getText();
            if (text2 == null) {
                text2 = "";
            }
            this.setStatusReason(text2);
            this.resetTask();
            return mineshaftStepOutcome;
        }
    }

    private MineshaftStepOutcome resolveEnabled() {
        if (!this.enabled) {
            return this.resolveEnabledSecondary();
        } else {
            MineshaftStasherClient mineshaftStasherClient2 = this.mineshaftStasherClient;
            if (mineshaftStasherClient2 != null) {
                return this.resolveRunning(mineshaftStasherClient2);
            } else {
                return this.resolveRunning();
            }
        }
    }

    private MineshaftStepOutcome resolveEnabledSecondary() {
        this.enabled = true;
        ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        Iterable entries2 = this.entries;
        Collection list = new ArrayList();
        for (Object item : entries2) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
            if (shaftFactsAlt.countCorpsesOfType(frozenCorpseTier) > 0) {
                list.add(item);
            }
        }
        this.secondaryEntries = CollectionsKt.toSet((List) list);
        for (FrozenCorpseTier frozenCorpseTier2 : ((Iterable<FrozenCorpseTier>)(this.secondaryEntries))) {
            int idx = shaftFactsAlt.countCorpsesOfType(frozenCorpseTier2);
            if (!this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(frozenCorpseTier2) && idx > this.resolveCount(frozenCorpseTier2)) {
                this.orderedMap.put(frozenCorpseTier2, idx);
            }
        }
        if (this.orderedMap.isEmpty()) {
            return this.findOrderedMap(null, false);
        } else {
            MineshaftStorageKeyPlan state = CorpseKeyStorageScanner.INSTANCE.getState();
            if (state == null) {
                Iterable keys = this.orderedMap.keySet();
                for (Object item2 : keys) {
                    FrozenCorpseTier frozenCorpseTier3 = (FrozenCorpseTier) item2;
                    this.recordMineshaftSession(frozenCorpseTier3, "the Storage overlay is off, so storage shows none");
                }
            } else if (!state.isEnabled()) {
                Iterable keys2 = this.orderedMap.keySet();
                for (Object item3 : keys2) {
                    FrozenCorpseTier frozenCorpseTier4 = (FrozenCorpseTier) item3;
                    this.recordMineshaftSession(frozenCorpseTier4, "storage isn't fully read, open your Storage once");
                }
            } else {
                this.processMineshaftStorage(state);
            }
            return this.items.isEmpty() ? this.findOrderedMap(null, false) : MineshaftStepOutcome.RUNNING;
        }
    }

    private void processMineshaftStorage(MineshaftStorageKeyPlan mineshaftStorageKeyPlan) {
        ArrayList list = new ArrayList();
        for (FrozenCorpseTier frozenCorpseTier : ((Iterable<FrozenCorpseTier>)(this.orderedMap.keySet()))) {
            Iterable items2 = mineshaftStorageKeyPlan.getItems();
            Collection list2 = new ArrayList();
            int idx = 0;
            for (Object item : items2) {
                MineshaftKeySlotRef mineshaftKeySlotRef = (MineshaftKeySlotRef) item;
                if (mineshaftKeySlotRef.getLapis() == frozenCorpseTier) {
                    list2.add(item);
                }
            }
            items2 = (List) list2;
            Map map = new LinkedHashMap();
            idx = 0;
            for (Object item2 : items2) {
                MineshaftKeySlotRef mineshaftKeySlotRef2 = (MineshaftKeySlotRef) item2;
                StoragePageKey entry = mineshaftKeySlotRef2.getEntry();
                Object obj = map.get(entry);
                Object item5;
                if (obj == null) {
                    List list3 = new ArrayList();
                    map.put(entry, list3);
                    item5 = list3;
                } else {
                    item5 = obj;
                }
                List list4 = (List) item5;
                list4.add(item2);
            }
            Iterable entries2 = map.entrySet();
            Iterator it = entries2.iterator();
            Object item6;
            if (!it.hasNext()) {
                item6 = null;
            } else {
                Object item7 = it.next();
                if (!it.hasNext()) {
                    item6 = item7;
                } else {
                    Entry entry2 = (Entry) item7;
                    List value = (List) entry2.getValue();
                    Iterable iterable = value;
                    int index = 0;
                    for (Object item3 : iterable) {
                        MineshaftKeySlotRef mineshaftKeySlotRef3 = (MineshaftKeySlotRef) item3;
                        int count2 = mineshaftKeySlotRef3.getCount();
                        index += count2;
                    }
                    idx = index;
                    do {
                        Object item8 = it.next();
                        Entry entry3 = (Entry) item8;
                        List value2 = (List) entry3.getValue();
                        Iterable iterable2 = value2;
                        int index2 = 0;
                        for (Object item4 : iterable2) {
                            MineshaftKeySlotRef mineshaftKeySlotRef4 = (MineshaftKeySlotRef) item4;
                            int count3 = mineshaftKeySlotRef4.getCount();
                            index2 += count3;
                        }
                        if (idx < index2) {
                            item7 = item8;
                            idx = index2;
                        }
                    } while (it.hasNext());
                    item6 = item7;
                }
            }
            Entry entry4 = (Entry) item6;
            if (entry4 == null) {
                this.recordMineshaftSession(frozenCorpseTier, "storage shows none (" + mineshaftStorageKeyPlan.getCount() + " of " + mineshaftStorageKeyPlan.getSecondaryCount() + " pages read)");
            } else {
                StoragePageKey key = (StoragePageKey) entry4.getKey();
                List value3 = (List) entry4.getValue();
                this.secondaryOrderedMap.put(frozenCorpseTier, key);
                String value4 = (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), frozenCorpseTier);
                idx = ((Number) MapsKt.getValue(this.orderedMap, frozenCorpseTier)).intValue() - this.resolveCount(frozenCorpseTier);
                for (MineshaftKeySlotRef mineshaftKeySlotRef5 : ((Iterable<MineshaftKeySlotRef>)(value3))) {
                    if (idx <= 0) {
                        break;
                    }
                    list.add(new BackpackStorageTask.ActionEntry((String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), frozenCorpseTier), key, ((kotlin.jvm.functions.Function1) stack -> MineshaftFetchKeysStep.matchesText(value4, (ItemStack) stack))));
                    idx -= mineshaftKeySlotRef5.getCount();
                }
            }
        }
        this.items = list;
    }

    private MineshaftStepOutcome resolveRunning() {
        if (!MineshaftCorpseDetector.INSTANCE.isReadyPrimary()) {
            return MineshaftStepOutcome.RUNNING;
        } else {
            String str = MineshaftCorpseKeySelector.INSTANCE.resolveLabelForShaftFacts(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt(), this.getMineshaftContext());
            if (str == null) {
                if (MinecraftAccessor.getInstance().gui.screen() != null) {
                    str = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                    if (str == null) {
                        str = "not a menu";
                    }
                    str = "a screen is open (" + str + ")";
                } else {
                    str = BackpackStorageTask.INSTANCE.isRunning() ? "the backpack stash is busy with another feature" : null;
                }
            }
            String text2 = str;
            if (text2 != null) {
                this.count++;
                return this.count >= 60 ? this.resolveMineshaftSession("no quiet moment in 3 s (" + text2 + ")") : MineshaftStepOutcome.RUNNING;
            } else if (this.mineshaftSessionTracker.getSecondaryCount() >= 6) {
                this.processText("6 storage pages were opened in this shaft");
                return this.findOrderedMap(null, false);
            } else {
                MineshaftSessionTracker mineshaftSessionTracker2 = this.mineshaftSessionTracker;
                mineshaftSessionTracker2.setSecondaryCount(mineshaftSessionTracker2.getSecondaryCount() + CollectionsKt.distinct(this.secondaryOrderedMap.values()).size());
                this.mineshaftSessionTracker.getAltTrackedSet().clear();
                Iterable keys = this.orderedMap.keySet();
                LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(keys, 10)), 16));
                Map map2 = map;
                for (Object item : keys) {
                    FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
                    Integer intVal = this.resolveCount(frozenCorpseTier);
                    map2.put(item, intVal);
                }
                this.altEntries = map2;
                MineshaftStasherClient mineshaftStasherClient2 = new MineshaftStasherClient(this.items);
                this.mineshaftStasherClient = mineshaftStasherClient2;
                return this.resolveRunning(mineshaftStasherClient2);
            }
        }
    }

    private MineshaftStepOutcome resolveRunning(MineshaftStasherClient mineshaftStasherClient2) {
        String str = MineshaftCorpseKeySelector.INSTANCE.resolveLabelForShaftFacts(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt(), this.getMineshaftContext());
        if (str != null) {
            String text2 = str;
            str = mineshaftStasherClient2.isEnabled() ? text2 : null;
        } else {
            str = null;
        }
        String text3 = str;
        if (text3 != null) {
            this.updateMineshaftSession(mineshaftStasherClient2, text3);
        }
        str = mineshaftStasherClient2.getTook();
        if (str == null) {
            return MineshaftStepOutcome.RUNNING;
        } else {
            String text4 = str;
            this.mineshaftStasherClient = null;
            this.updateSecondaryOrdered(text4);
            return text3 != null ? this.resolveMineshaftSession(text3) : this.resolveRunningAlt(text4);
        }
    }

    private void updateMineshaftSession(MineshaftStasherClient mineshaftStasherClient2, String str) {
        if (mineshaftStasherClient2.isEnabled()) {
            Collection altTrackedSet = this.mineshaftSessionTracker.getAltTrackedSet();
            Iterable values = this.secondaryOrderedMap.values();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));
            for (Object item : values) {
                StoragePageKey storagePageKey = (StoragePageKey) item;
                list.add(storagePageKey.getShortCode());
            }
            values = (List) list;
            CollectionsKt.addAll(altTrackedSet, values);
            this.mineshaftSessionTracker.setTimestamp(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick() + 80L);
        }
        mineshaftStasherClient2.setText(str);
    }

    private void updateSecondaryOrdered(String str) {
        Iterable keys = this.secondaryOrderedMap.keySet();
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(keys, 10)), 16));
        Map map2 = map;
        int idx = 0;
        for (Object item : keys) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
            Integer intVal = this.resolveCount(frozenCorpseTier) - ((Number) MapsKt.getValue(this.altEntries, frozenCorpseTier)).intValue();
            map2.put(item, intVal);
        }
        map = new LinkedHashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
            idx = ((Number) entry2.getValue()).intValue();
            if (idx > 0) {
                map.put(entry2.getKey(), entry2.getValue());
            }
        }
        Map map3 = map;
        for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
            FrozenCorpseTier key = (FrozenCorpseTier) entry3.getKey();
            int index = ((Number) entry3.getValue()).intValue();
            StoragePageKey value = (StoragePageKey) MapsKt.getValue(this.secondaryOrderedMap, key);
            this.mineshaftSessionTracker.getEntriesMap().merge(key, index, ((java.util.function.BiFunction) (arg, obj) -> MineshaftFetchKeysStep.resolveCount(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
            this.mineshaftSessionTracker.getSecondaryTrackedSet().add(value.getDisplayName());
            if (value.getType() == StorageContainerKind.BACKPACK) {
                this.mineshaftSessionTracker.getAltEntriesMap().put(key, value.getNumber());
            }
        }
        String formatted = KotlinStdlib.joinToString(this.secondaryOrderedMap.entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> MineshaftFetchKeysStep.resolveText(this, (java.util.Map.Entry) entry)), 31);
        CharSequence formatted2 = KotlinStdlib.joinToString(map3.entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> MineshaftFetchKeysStep.resolveText((java.util.Map.Entry) entry)), 31);
        Object item2;
        if (formatted2.length() == 0) {
            item2 = "none";
        } else {
            item2 = formatted2;
        }
        String text3 = (String) item2;
        item2 = "Mineshaft";
        String text2 = this.text;
        String text4 = formatted;
        String text5 = text3;
        CharSequence text6 = str;
        Object item3;
        if (text6.length() == 0) {
            String text7 = text2;
            String text8 = "Mineshaft";
            String text9 = "the stash finished";
            item2 = text8;
            text2 = text7;
            text4 = formatted;
            text5 = text3;
            item3 = text9;
        } else {
            item3 = text6;
        }
        Object item4 = item3;
        String text10 = text5;
        String text11 = text4;
        String text12 = text2;
        NebulaChatLogger.logText((String) item2, "Keys (" + text12 + "): asked for " + text11 + ", came " + text10 + ", " + item4);
    }

    private MineshaftStepOutcome resolveRunningAlt(String str) {
        MineshaftStorageKeyPlan state = CorpseKeyStorageScanner.INSTANCE.getState();
        boolean flag = false;
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(this.secondaryOrderedMap.entrySet()))) {
            FrozenCorpseTier key = (FrozenCorpseTier) entry.getKey();
            StoragePageKey value = (StoragePageKey) entry.getValue();
            if (!this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(key) && this.resolveCount(key) <= ((Number) MapsKt.getValue(this.altEntries, key)).intValue() && this.resolveCount(key) < ((Number) MapsKt.getValue(this.orderedMap, key)).intValue()) {
                if (SkyBlockMenuHelper.invokeWithDefaultsAlt(SkyBlockMenuHelper.INSTANCE, (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMap(), key), (String) MapsKt.getValue(MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary(), key), 0, 4, null) < 1) {
                    this.recordMineshaftSession(key, "no room in the inventory");
                } else {
                    boolean matched;
                    label99: {
                        if (state != null) {
                            List items2 = state.getItems();
                            if (items2 != null) {
                                Iterable iterable = items2;
                                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                    matched = false;
                                } else {
                                    Iterator it = iterable.iterator();
                                    matched = false;
                                    while (it.hasNext()) {
                                        Object obj = it.next();
                                        MineshaftKeySlotRef mineshaftKeySlotRef = (MineshaftKeySlotRef) obj;
                                        if (Objects.equals(mineshaftKeySlotRef.getEntry(), value) && mineshaftKeySlotRef.getLapis() == key) {
                                            matched = true;
                                            break;
                                        }
                                    }
                                }
                                break label99;
                            }
                        }
                        matched = false;
                    }
                    if (matched) {
                        flag = true;
                    } else {
                        this.recordMineshaftSession(key, "storage shows none now");
                    }
                }
            }
        }
        if (flag) {
            MineshaftFetchKeysStep mineshaftFetchKeysStep = this;
            CharSequence text2 = str;
            Object item;
            if (text2.length() == 0) {
                item = "a key didn't come out";
                mineshaftFetchKeysStep = this;
            } else {
                item = text2;
            }
            return mineshaftFetchKeysStep.resolveMineshaftSession((String) item);
        } else {
            return this.findOrderedMap(null, false);
        }
    }

    private MineshaftStepOutcome resolveMineshaftSession(String str) {
        MineshaftSessionTracker mineshaftSessionTracker2 = this.mineshaftSessionTracker;
        int count2 = mineshaftSessionTracker2.getCount();
        mineshaftSessionTracker2.setCount(count2 + 1);
        if (this.mineshaftSessionTracker.getCount() >= 3) {
            this.processText(str + ", " + this.mineshaftSessionTracker.getCount() + " tries ended so");
        }
        return this.findOrderedMap(str, true);
    }

    private MineshaftStepOutcome findOrderedMap(String str, boolean flag) {
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(this.orderedMap.entrySet()))) {
            FrozenCorpseTier key = (FrozenCorpseTier) entry.getKey();
            int idx = ((Number) entry.getValue()).intValue();
            if (this.resolveCount(key) >= idx) {
                this.mineshaftSessionTracker.getFallbackEntriesMap().remove(key);
            }
        }
        Iterable secondaryEntries2 = this.secondaryEntries;
        Collection list = new ArrayList();
        for (Object item : secondaryEntries2) {
            FrozenCorpseTier frozenCorpseTier2 = (FrozenCorpseTier) item;
            if (this.resolveCount(frozenCorpseTier2) == 0) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        if (!flag) {
            secondaryEntries2 = list2;
            list = new ArrayList();
            for (Object item2 : secondaryEntries2) {
                FrozenCorpseTier frozenCorpseTier3 = (FrozenCorpseTier) item2;
                if (!this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(frozenCorpseTier3)) {
                    list.add(item2);
                }
            }
            secondaryEntries2 = (List) list;
            for (Object item3 : secondaryEntries2) {
                FrozenCorpseTier frozenCorpseTier4 = (FrozenCorpseTier) item3;
                String text3 = str;
                if (str == null) {
                    text3 = "none taken";
                }
                this.recordMineshaftSession(frozenCorpseTier4, text3);
            }
        }
        String text4;
        if (this.secondaryEntries.isEmpty()) {
            text4 = "no key corpse left to open";
        } else if (list2.isEmpty()) {
            text4 = "at hand: " + KotlinStdlib.joinToString(this.secondaryEntries, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) frozenCorpseTier -> MineshaftFetchKeysStep.resolveTextAlt(this, (FrozenCorpseTier) frozenCorpseTier)), 31);
        } else {
            text4 = KotlinStdlib.joinToString(list2, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) frozenCorpseTier -> MineshaftFetchKeysStep.resolveMineshaftSession(this, str, (FrozenCorpseTier) frozenCorpseTier)), 31);
            Iterable iterable = list2;
            String text5 = text4;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = false;
            } else {
                label144: {
                    for (Object item4 : iterable) {
                        FrozenCorpseTier frozenCorpseTier5 = (FrozenCorpseTier) item4;
                        if (!this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(frozenCorpseTier5)) {
                            matched = true;
                            break label144;
                        }
                    }
                    matched = false;
                }
            }
            boolean matched2 = matched;
            text4 = text5 + (matched2 ? ", Loot tries again" : "");
        }
        String text6 = text4;
        this.mineshaftSessionTracker.setText(text6);
        this.mineshaftSessionTracker.getEntriesList().add(this.text + ": " + text6);
        if (!Objects.equals(this.text, "triage")) {
            String text2 = this.text;
            String text7 = list2.isEmpty() ? "done" : "skipped";
            String text8 = text2;
            NebulaChatLogger.logText("Mineshaft", "Keys (" + text8 + "): " + text7 + ", " + text6);
        }
        return list2.isEmpty() ? MineshaftStepOutcome.DONE : MineshaftStepOutcome.SKIPPED;
    }

    private void recordMineshaftSession(FrozenCorpseTier frozenCorpseTier, String str) {
        if (!this.mineshaftSessionTracker.getFallbackEntriesMap().containsKey(frozenCorpseTier)) {
            this.mineshaftSessionTracker.getFallbackEntriesMap().put(frozenCorpseTier, str);
            String text2 = this.text;
            String text3 = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(frozenCorpseTier);
            if (text3 == null) {
                text3 = frozenCorpseTier.getLabel();
            }
            String text4 = text3;
            String text5 = text2;
            NebulaChatLogger.logText("Mineshaft", "Keys (" + text5 + "): " + text4 + " given up for this shaft, " + str);
        }
    }

    private void processText(String str) {
        for (FrozenCorpseTier frozenCorpseTier : ((Iterable<FrozenCorpseTier>)(this.orderedMap.keySet()))) {
            int idx = this.resolveCount(frozenCorpseTier);
            Integer intVal = (Integer) this.orderedMap.get(frozenCorpseTier);
            if (idx < (intVal != null ? intVal : 0)) {
                this.recordMineshaftSession(frozenCorpseTier, str);
            }
        }
    }

    private int resolveCount(FrozenCorpseTier frozenCorpseTier) {
        String str = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMap().get(frozenCorpseTier);
        int idx;
        if (str != null) {
            String text2 = str;
            idx = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, text2, false, 2, null);
        } else {
            idx = 0;
        }
        return idx;
    }

    public static final boolean matchesText(String str, ItemStack stack) {
        return Objects.equals(SkyBlockItemUtils.resolveText(stack), str);
    }

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final CharSequence resolveText(MineshaftFetchKeysStep mineshaftFetchKeysStep, Entry entry) {
        FrozenCorpseTier key = (FrozenCorpseTier) entry.getKey();
        StoragePageKey value = (StoragePageKey) entry.getValue();
        return ((Number) MapsKt.getValue(mineshaftFetchKeysStep.orderedMap, key)).intValue() - ((Number) MapsKt.getValue(mineshaftFetchKeysStep.altEntries, key)).intValue() + " " + MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(key) + " from " + value.getDisplayName();
    }

    public static final CharSequence resolveText(Entry entry) {
        return entry.getValue() + " " + MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(entry.getKey());
    }

    public static final CharSequence resolveTextAlt(MineshaftFetchKeysStep mineshaftFetchKeysStep, FrozenCorpseTier frozenCorpseTier) {
        return frozenCorpseTier.getLabel() + " " + mineshaftFetchKeysStep.resolveCount(frozenCorpseTier);
    }

    public static final CharSequence resolveMineshaftSession(MineshaftFetchKeysStep mineshaftFetchKeysStep, String str, FrozenCorpseTier frozenCorpseTier) {
        Object obj = MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(frozenCorpseTier);
        String text2 = (String) mineshaftFetchKeysStep.mineshaftSessionTracker.getFallbackEntriesMap().get(frozenCorpseTier);
        if (text2 == null) {
            text2 = str;
        }
        return "no " + obj + ", " + text2;
    }


    public static final class Companion {

        public Companion() {
        }

        public final void updateMineshaftSession(MineshaftSessionTracker mineshaftSessionTracker2, long longVal) {
            if (!mineshaftSessionTracker2.getAltTrackedSet().isEmpty() && !BackpackStorageTask.INSTANCE.isRunning()) {
                if (longVal > mineshaftSessionTracker2.getTimestamp()) {
                    mineshaftSessionTracker2.getAltTrackedSet().clear();
                } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
                    String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                    NamedStorageEntry namedStorageEntry;
                    if (textAlt != null) {
                        String str = textAlt;
                        namedStorageEntry = StorageIndexSerializer.INSTANCE.resolveContextForLabel(str);
                    } else {
                        namedStorageEntry = null;
                    }
                    NamedStorageEntry namedStorageEntry2 = namedStorageEntry;
                    String text2 = namedStorageEntry2 instanceof StoragePageKey ? (namedStorageEntry2 instanceof StoragePageKey ? (StoragePageKey) namedStorageEntry2 : null).getShortCode() : null;
                    if (!CollectionsKt.contains(mineshaftSessionTracker2.getAltTrackedSet(), text2)) {
                        mineshaftSessionTracker2.getAltTrackedSet().clear();
                    } else if (MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
                        mineshaftSessionTracker2.getAltTrackedSet().clear();
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                    }
                }
            }
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }
    }
}
