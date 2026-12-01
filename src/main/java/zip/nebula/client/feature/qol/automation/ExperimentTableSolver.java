package zip.nebula.client.feature.qol.automation;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.text.StringsKt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.qol.AutoExperimentFeature;
import zip.nebula.client.feature.qol.misc.TileKey;
public final class ExperimentTableSolver {

    public final int count;

    public final ExperimentDifficulty beginnerEnum;

    public final Function1 function;

    public final Map lookupMap;

    public final Set itemSet;

    public final Set itemSetPrimary;

    public Set itemSetSecondary;

    public int countPrimary;

    public ExperimentTableSolver.FirstOption firstOption;

    public int countSecondary;

    public int countFallback;

    @JvmField
    public static final int COUNT;

    public static String LABEL;

    public ExperimentTableSolver(int count2, ExperimentDifficulty beginnerEnum2, Function1 function2) {
        this.count = count2;
        this.beginnerEnum = beginnerEnum2;
        this.function = function2;
        this.lookupMap = new LinkedHashMap();
        this.itemSet = new LinkedHashSet();
        this.itemSetPrimary = new LinkedHashSet();
        this.itemSetSecondary = SetsKt.emptySet();
        this.firstOption = ExperimentTableSolver.FirstOption.UNSTABLE;
    }

    public final int getCount() {
        return this.count;
    }

    public final ExperimentTableSolver.FirstOption getFirstOption() {
        return this.firstOption;
    }

    public final int getCountSecondary() {
        return this.countSecondary;
    }

    public final int getCountFallback() {
        return this.countFallback;
    }

    public final void applyItems(List list) {
        this.firstOption = this.resolveFirstOptionForItems(list);
        if (this.firstOption != ExperimentTableSolver.FirstOption.UNSTABLE) {
            Iterable items = this.beginnerEnum.getItems();
            Collection list2 = new ArrayList();
            for (Object item : items) {
                int idx = ((Number) item).intValue();
                if (!this.isCyanStained((ItemStack) list.get(idx))) {
                    list2.add(item);
                }
            }
            List list3 = (List) list2;
            Object[] objs = new Object[] { this.firstOption, this.countFallback, null };
            Iterable iterable = list3;
            byte sizeDp = 2;
            int index = 0;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item2 : iterable) {
                int index2 = ((Number) item2).intValue();
                list4.add(TileKey.COMPANION.resolveTileKey((ItemStack) list.get(index2)));
            }
            List list5 = (List) list4;
            objs[sizeDp] = list5;
            this.countSecondary = CollectionsKt.listOf(objs).hashCode();
            boolean flag = this.countSecondary == this.countPrimary;
            this.countPrimary = this.countSecondary;
            if (!flag) {
                this.firstOption = ExperimentTableSolver.FirstOption.UNSTABLE;
            } else if (this.firstOption != ExperimentTableSolver.FirstOption.PROCEED) {
                Iterator it = list3.iterator();
                while (it.hasNext()) {
                    index = ((Number) it.next()).intValue();
                    TileKey tileKey = TileKey.COMPANION.resolveTileKey((ItemStack) list.get(index));
                    if (ExperimentItemValuer.INSTANCE.canHandleTileKey(tileKey)) {
                        this.itemSet.add(index);
                    } else if (!Objects.equals(this.lookupMap.put(index, tileKey), tileKey)) {
                        NebulaChatLogger.logText(AutoExperimentFeature.INSTANCE.getMacroName(), "Slot " + index + " is " + this.resolveContextForCount(index));
                        if (Objects.equals(tileKey.getName(), "Enchanted Book") && this.itemSetPrimary.add(tileKey)) {
                            this.applyContext(this.resolveContextForCount(index));
                        }
                    }
                }
                if (this.firstOption == ExperimentTableSolver.FirstOption.FIRST || this.firstOption == ExperimentTableSolver.FirstOption.INSTANT) {
                    this.itemSetSecondary = SetsKt.minus(CollectionsKt.toSet(list3), this.itemSet);
                }
            }
        }
    }

    public final ExperimentTableSolver.LabelHolder resolveLabelHolderForItems(List list) {
        boolean flag = false;
        Iterable items = this.beginnerEnum.getItems();
        Collection list2 = new ArrayList();
        for (Object item : items) {
            int idx = ((Number) item).intValue();
            if (this.isCyanStained((ItemStack) list.get(idx))) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        Iterable iterable = list3;
        Collection list4 = new ArrayList();
        for (Object item2 : iterable) {
            int index = ((Number) item2).intValue();
            if (!this.lookupMap.containsKey(index)) {
                list4.add(item2);
            }
        }
        List list5 = (List) list4;
        List itemsPrimary = this.getItemsPrimary();
        Iterable iterable2 = itemsPrimary;
        Collection list6 = new ArrayList();
        int index2 = 0;
        for (Object item3 : iterable2) {
            List list7 = (List) item3;
            if (this.resolveContextForCount(((Number) CollectionsKt.first(list7)).intValue()).isEnabled()) {
                list6.add(item3);
            }
        }
        List list8 = (List) list6;
        Iterable items2 = this.getItems();
        Map map = new LinkedHashMap();
        for (Object item4 : items2) {
            int index3 = ((Number) item4).intValue();
            TileKey value = (TileKey) MapsKt.getValue(this.lookupMap, Integer.valueOf(index3));
            Object obj = map.get(value);
            Object item10;
            if (obj == null) {
                List list9 = new ArrayList();
                map.put(value, list9);
                item10 = list9;
            } else {
                item10 = obj;
            }
            List list10 = (List) item10;
            list10.add(item4);
        }
        Iterable values = map.values();
        Collection list11 = new ArrayList();
        for (Object item5 : values) {
            List list12 = (List) item5;
            if (list12.size() == 1) {
                list11.add(item5);
            }
        }
        List list13 = CollectionsKt.flatten((List) list11);
        Iterable iterable3 = list13;
        index2 = 0;
        Iterator it = iterable3.iterator();
        Object item11;
        if (!it.hasNext()) {
            item11 = null;
        } else {
            Object item12 = it.next();
            if (!it.hasNext()) {
                item11 = item12;
            } else {
                int index4 = ((Number) item12).intValue();
                Comparable comparable = this.resolveContextForCount(index4);
                do {
                    Object item13 = it.next();
                    int index5 = ((Number) item13).intValue();
                    Comparable comparable2 = this.resolveContextForCount(index5);
                    if (comparable.compareTo(comparable2) < 0) {
                        item12 = item13;
                        comparable = comparable2;
                    }
                } while (it.hasNext());
                item11 = item12;
            }
        }
        Integer intVal = (Integer) item11;
        if (intVal != null) {
            label325: {
                index2 = intVal.intValue();
                if (this.resolveContextForCount(index2).isSecondaryEnabled() && !list5.isEmpty()) {
                    Iterable iterable4 = itemsPrimary;
                    boolean matched;
                    if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                        matched = true;
                    } else {
                        label398: {
                            for (Object item6 : iterable4) {
                                List list14 = (List) item6;
                                if (this.resolveContextForCount(((Number) CollectionsKt.first(list14)).intValue()).resolveCount(this.resolveContextForCount(index2)) >= 0) {
                                    matched = false;
                                    break label398;
                                }
                            }
                            matched = true;
                        }
                    }
                    if (matched) {
                        flag = true;
                        break label325;
                    }
                }
                flag = false;
            }
            item11 = flag ? intVal : null;
        } else {
            item11 = null;
        }
        Integer intVal2 = (Integer) item11;
        return switch(this.firstOption) {
            case FIRST ->
                {
                    if (list5.isEmpty()) {
                        item11 = (List) CollectionsKt.firstOrNull(itemsPrimary);
                        if (item11 != null) {
                            List list15 = (List) item11;
                            yield new ExperimentTableSolver.LabelHolder(((Number) CollectionsKt.first(list15)).intValue(), "claim leftover " + this.resolveContextForCount(((Number) CollectionsKt.first(list15)).intValue()));
                        } else {
                            item11 = (Integer) CollectionsKt.firstOrNull(list3);
                            if (item11 != null) {
                                int index6 = ((Number) item11).intValue();
                                yield new ExperimentTableSolver.LabelHolder(index6, "nothing left to pair");
                            } else {
                                yield null;
                            }
                        }
                    } else {
                        yield intVal2 != null ? new ExperimentTableSolver.LabelHolder(((Number) CollectionsKt.random(list5, Random.Default)).intValue(), "hunt the partner of " + this.resolveContextForCount(intVal2)) : (!list8.isEmpty() && this.countFallback <= 2 * list8.size() + 1 ? new ExperimentTableSolver.LabelHolder(((Number) CollectionsKt.first((List) CollectionsKt.first(list8))).intValue(), "claim " + this.resolveContextForCount(((Number) CollectionsKt.first((List) CollectionsKt.first(list8))).intValue())) : new ExperimentTableSolver.LabelHolder(((Number) CollectionsKt.random(list5, Random.Default)).intValue(), "explore"));
                    }
                }
            case SECOND ->
                {
                    Iterable items3 = this.beginnerEnum.getItems();
                    Iterator it2 = items3.iterator();
                    item11 = null;
                    while (it2.hasNext()) {
                        Object item14 = it2.next();
                        int index7 = ((Number) item14).intValue();
                        if (!this.isCyanStained((ItemStack) list.get(index7)) && !this.itemSetSecondary.contains(index7) && !this.itemSet.contains(index7)) {
                            item11 = item14;
                            break;
                        }
                    }
                    label282: {
                        Integer intVal3 = (Integer) item11;
                        if (intVal3 != null) {
                            int index8 = intVal3.intValue();
                            item11 = (TileKey) this.lookupMap.get(index8);
                            if (item11 != null) {
                                TileKey tileKey = (TileKey) item11;
                                Iterable iterable5 = list3;
                                Iterator it3 = iterable5.iterator();
                                item11 = null;
                                while (it3.hasNext()) {
                                        Object item15 = it3.next();
                                        int index9 = ((Number) item15).intValue();
                                        if (!Objects.equals(this.lookupMap.get(index9), tileKey)) {
                                            continue;
                                        }
                                        item11 = item15;
                                        break;
                                    }
                                item11 = (Integer) item11;
                                break label282;
                            }
                        }
                        item11 = null;
                    }
                    Integer intVal4 = (Integer) item11;
                    if (intVal4 == null || !this.resolveContextForCount(intVal4).isEnabled() && !list5.isEmpty() || intVal2 != null && this.resolveContextForCount(intVal4).resolveCount(this.resolveContextForCount(intVal2)) < 0) {
                        if (!list5.isEmpty()) {
                            yield new ExperimentTableSolver.LabelHolder(((Number) CollectionsKt.random(list5, Random.Default)).intValue(), "explore second");
                        } else {
                            item11 = (Integer) CollectionsKt.firstOrNull(list3);
                            if (item11 != null) {
                                int index10 = ((Number) item11).intValue();
                                yield new ExperimentTableSolver.LabelHolder(index10, "nothing left to pair");
                            } else {
                                yield null;
                            }
                        }
                    } else {
                        yield new ExperimentTableSolver.LabelHolder(intVal4, "match " + this.resolveContextForCount(intVal4));
                    }
                }
            case INSTANT ->
                {
                    Iterable items4 = this.getItems();
                    Collection list16 = new ArrayList();
                    int index11 = 0;
                    for (Object item7 : items4) {
                        int index12 = ((Number) item7).intValue();
                        if (this.resolveContextForCount(index12).isEnabled()) {
                            list16.add(item7);
                        }
                    }
                    List list17 = (List) list16;
                    if (this.countFallback <= 2 * list8.size()) {
                        item11 = list17;
                    } else {
                        Iterable iterable6 = list13;
                        Collection list18 = new ArrayList();
                        for (Object item8 : iterable6) {
                            int index13 = ((Number) item8).intValue();
                            if (this.resolveContextForCount(index13).isEnabled()) {
                                list18.add(item8);
                            }
                        }
                        Collection collection = (List) list18;
                        if (collection.isEmpty()) {
                            Iterable iterable7 = list8;
                            index11 = 0;
                            Collection list19 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable7, 10));
                            for (Object item9 : iterable7) {
                                List list20 = (List) item9;
                                list19.add(((Number) CollectionsKt.first(list20)).intValue());
                            }
                            item11 = (List) list19;
                        } else {
                            item11 = collection;
                        }
                        item11 = (List) item11;
                    }
                    List list21 = (List) item11;
                    Iterable iterable8 = list21;
                    Iterator it4 = iterable8.iterator();
                    if (!it4.hasNext()) {
                        item11 = null;
                    } else {
                        Object item16 = it4.next();
                        if (!it4.hasNext()) {
                            item11 = item16;
                        } else {
                            int index14 = ((Number) item16).intValue();
                            Comparable comparable3 = this.resolveContextForCount(index14);
                            do {
                                Object item17 = it4.next();
                                int index15 = ((Number) item17).intValue();
                                Comparable comparable4 = this.resolveContextForCount(index15);
                                if (comparable3.compareTo(comparable4) < 0) {
                                    item16 = item17;
                                    comparable3 = comparable4;
                                }
                            } while (it4.hasNext());
                            item11 = item16;
                        }
                    }
                    item11 = (Integer) item11;
                    if ((Integer) item11 != null) {
                        index11 = ((Number) item11).intValue();
                        yield new ExperimentTableSolver.LabelHolder(index11, "instant find " + this.resolveContextForCount(index11));
                    } else {
                        item11 = (Integer) CollectionsKt.randomOrNull(list5, Random.Default);
                        if (item11 != null) {
                            int index16 = ((Number) item11).intValue();
                            yield new ExperimentTableSolver.LabelHolder(index16, "instant find unknown");
                        } else {
                            item11 = (Integer) CollectionsKt.firstOrNull(list3);
                            if (item11 != null) {
                                int index17 = ((Number) item11).intValue();
                                yield new ExperimentTableSolver.LabelHolder(index17, "instant find leftover");
                            } else {
                                yield null;
                            }
                        }
                    }
                }
            default ->
                null;
        };
    }

    private ExperimentTableSolver.FirstOption resolveFirstOptionForItems(List list) {
        Iterable items = this.beginnerEnum.getItems();
        boolean matched;
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            matched = false;
        } else {
            Iterator it = items.iterator();
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                int idx = ((Number) obj).intValue();
                if (((ItemStack) list.get(idx)).isEmpty()) {
                    matched = true;
                    break;
                }
            }
        }
        if (matched) {
            return ExperimentTableSolver.FirstOption.UNSTABLE;
        } else {
            Integer parsedInt = StringsKt.toIntOrNull(StringsKt.trim(StringsKt.substringAfter(NebulaRuntime.parseTextSecondary(((ItemStack) list.get(4)).getHoverName().getString()), "Remaining Clicks: ", "")).toString());
            if (parsedInt == null) {
                return ExperimentTableSolver.FirstOption.UNSTABLE;
            } else {
                this.countFallback = parsedInt;
                items = this.beginnerEnum.getItems();
                if (items instanceof Collection && ((Collection) items).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it2 = items.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            matched = false;
                            break;
                        }
                        Object item3 = it2.next();
                        int index = ((Number) item3).intValue();
                        Iterable iterable = SkyBlockItemUtils.resolveItems((ItemStack) list.get(index));
                        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                            matched = false;
                        } else {
                            Iterator it3 = iterable.iterator();
                            matched = false;
                            while (it3.hasNext()) {
                                Object item4 = it3.next();
                                String str = (String) item4;
                                if (str.contains("Click any to proceed!")) {
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    return ExperimentTableSolver.FirstOption.PROCEED;
                } else {
                    Iterable items2 = this.beginnerEnum.getItems();
                    Collection list2 = new ArrayList();
                    for (Object item : items2) {
                        int index2 = ((Number) item).intValue();
                        if (this.isCyanStained((ItemStack) list.get(index2))) {
                            list2.add(item);
                        }
                    }
                    Iterable iterable2 = (List) list2;
                    list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                    for (Object item2 : iterable2) {
                        int index3 = ((Number) item2).intValue();
                        list2.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(((ItemStack) list.get(index3)).getHoverName().getString())).toString());
                    }
                    Set set = CollectionsKt.toSet((List) list2);
                    String text = (String) CollectionsKt.singleOrNull(set);
                    ExperimentTableSolver.FirstOption firstOption2;
                    if (text != null) {
                        switch(text.hashCode()) {
                            case -1580085693:
                                if (text.equals("Click any button!")) {
                                    return ExperimentTableSolver.FirstOption.FIRST;
                                }
                                break;
                            case -491278388:
                                if (text.equals("Next button is instantly rewarded!")) {
                                    return ExperimentTableSolver.FirstOption.INSTANT;
                                }
                                break;
                            case 63:
                                if (text.equals("?")) {
                                    return ExperimentTableSolver.FirstOption.MISMATCH;
                                }
                                break;
                            case 129346778:
                                if (text.equals("Click a second button!")) {
                                    return ExperimentTableSolver.FirstOption.SECOND;
                                }
                        }
                        firstOption2 = ExperimentTableSolver.FirstOption.UNSTABLE;
                    } else {
                        firstOption2 = set.isEmpty() ? ExperimentTableSolver.FirstOption.PROCEED : ExperimentTableSolver.FirstOption.UNSTABLE;
                    }
                    return firstOption2;
                }
            }
        }
    }

    private List getItems() {
        Iterable keys = this.lookupMap.keySet();
        Collection list = new ArrayList();
        for (Object item : keys) {
            int idx = ((Number) item).intValue();
            if (!this.itemSetSecondary.contains(idx)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    private List getItemsPrimary() {
        Iterable items = this.getItems();
        Map map = new LinkedHashMap();
        for (Object item : items) {
            int idx = ((Number) item).intValue();
            TileKey value = (TileKey) MapsKt.getValue(this.lookupMap, Integer.valueOf(idx));
            Object obj = map.get(value);
            Object item3;
            if (obj == null) {
                List list = new ArrayList();
                map.put(value, list);
                item3 = list;
            } else {
                item3 = obj;
            }
            List list2 = (List) item3;
            list2.add(item);
        }
        items = map.values();
        Collection list3 = new ArrayList();
        for (Object item2 : items) {
            List list4 = (List) item2;
            if (list4.size() >= 2) {
                list3.add(item2);
            }
        }
        items = (List) list3;
        return CollectionsKt.sortedWith(items, ((java.util.Comparator) (first, second) -> ExperimentTableSolver.compareEntryEntries(this, first, second)));
    }

    private void applyContext(ExperimentTileReward experimentTileReward) {
        String str;
        if (experimentTileReward.getAmount() > 0.0) {
            String text = "%,.0f coins";
            Object[] objs = new Object[] { experimentTileReward.getAmount() };
            str = String.format(text, objs);
        } else {
            str = "no Bazaar price";
        }
        String text2 = str;
        NebulaChatLogger.processText(AutoExperimentFeature.INSTANCE.getMacroName(), "Book " + experimentTileReward.getText() + " found, costs " + text2);
    }

    private ExperimentTileReward resolveContextForCount(int idx) {
        return (ExperimentTileReward) this.function.invoke(MapsKt.getValue(this.lookupMap, Integer.valueOf(idx)));
    }

    private boolean isCyanStained(ItemStack stack) {
        return Objects.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), "cyan_stained_glass");
    }

    public static final ExperimentTileReward computeContext(ExperimentTableSolver experimentTableSolver, int idx) {
        return experimentTableSolver.resolveContextForCount(idx);
    }

    static {
        if (getLABEL() == null) {
            setLABEL("W2Rlfc");
        }
        COUNT = 8;
    }

    public static void setLABEL(String str) {
        LABEL = str;
    }

    public static String getLABEL() {
        return LABEL;
    }

    public static enum FirstOption {

        FIRST,
        SECOND,
        INSTANT,
        MISMATCH,
        PROCEED,
        UNSTABLE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class LabelHolder {

        public final int count;

        public final String label;

        public LabelHolder(int count2, String label2) {
            this.count = count2;
            this.label = label2;
        }

        public final int getCount() {
            return this.count;
        }

        public final String getLabel() {
            return this.label;
        }
    }

   public static int compareEntryEntries(ExperimentTableSolver capTarget, Object obj, Object obj2) {
      List list = (List) obj2;
            Comparable comparable = ExperimentTableSolver.computeContext(capTarget, ((Number) CollectionsKt.first(list)).intValue());
            list = (List) obj;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, ExperimentTableSolver.computeContext(capTarget, ((Number) CollectionsKt.first(list)).intValue()));
   }

    
}
