package zip.nebula.client.feature.miningqol.metaldetector;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.miningqol.core.TriStateAnswer;
public final class MetalDetectorTriangulator {

    public static final MetalDetectorTriangulator INSTANCE = new MetalDetectorTriangulator();

    public final MetalDetectorSolver.TriangulationEstimate resolveComponent(List list, MetalDetectorTriangulator.SearchBounds searchBounds, Collection collection, Collection collection2, Function1 callback) {
        if (list.isEmpty()) {
            return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
        } else {
            List list2 = this.collectItems(list);
            if (list2.isEmpty()) {
                return this.resolveComponent(list, collection);
            } else {
                HashSet set = new HashSet();
                Iterable iterable = list2;
                for (Object item : iterable) {
                    MetalDetectorSample metalDetectorSample = (MetalDetectorSample) item;
                    INSTANCE.handleDetectorReading(metalDetectorSample, searchBounds, set);
                }
                if (set.size() > 250000) {
                    return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
                } else {
                    Iterable iterable2 = set;
                    Collection set2 = new HashSet();
                    int idx = 0;
                    for (Object item2 : iterable2) {
                        BlockPos pos = (BlockPos) item2;
                        if (callback.invoke(pos) != TriStateAnswer.NO) {
                            set2.add(item2);
                        }
                    }
                    Object obj;
                    if (set2.isEmpty()) {
                        obj = set;
                    } else {
                        obj = set2;
                    }
                    HashSet set3 = (HashSet) obj;
                    if (set3.isEmpty()) {
                        return null;
                    } else {
                        Iterable iterable3 = list;
                        idx = 0;
                        List list3 = CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MetalDetectorSample cmpMetalDetectorSample = (MetalDetectorSample)_cmpA1;
         Comparable cmpMaxSpreadFromFirst = cmpMetalDetectorSample.getMaxSpreadFromFirst();
         cmpMetalDetectorSample = (MetalDetectorSample)_cmpB1;
         Comparable cmpComparable = cmpMaxSpreadFromFirst;
         return ComparisonsKt.compareValues(cmpComparable, cmpMetalDetectorSample.getMaxSpreadFromFirst());
      }));
                        Iterable iterable4 = set3;
                        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable4, 10)), 16));
                        Map map2 = map;
                        for (Object item3 : iterable4) {
                            BlockPos pos2 = (BlockPos) item3;
                            Integer intVal = INSTANCE.resolveItems(list3, pos2, 4);
                            map2.put(item3, intVal);
                        }
                        Map map3 = map2;
                        idx = ((Number) CollectionsKt.minOrThrow((Iterable<Integer>) map2.values())).intValue();
                        Iterable iterable5 = collection2;
                        Iterator it = iterable5.iterator();
                        while (true) {
                            if (it.hasNext()) {
                                Object item5 = it.next();
                                BlockPos pos3 = (BlockPos) item5;
                                obj = (Integer) map3.get(pos3);
                                int index = obj != null ? ((Number)(obj)).intValue() : resolveMetalDetectorTriangulator(INSTANCE, list, pos3, 0, 4, null);
                                if (index != 0 && (index != 1 || list.size() < 4)) {
                                    continue;
                                }
                                obj = item5;
                                break;
                            }
                            obj = null;
                            break;
                        }
                        BlockPos pos4 = (BlockPos) obj;
                        if (pos4 != null) {
                            return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.CONFIRMED, pos4, CollectionsKt.listOf(pos4), 1, idx);
                        } else {
                            LinkedHashMap map4 = new LinkedHashMap();
                            HashMap map5 = new HashMap();
                            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
                                BlockPos key = (BlockPos) entry.getKey();
                                int index2 = ((Number) entry.getValue()).intValue();
                                long val = (long) key.getX() << 32 | (long) key.getZ() & 4294967295L;
                                map5.merge(val, index2, ((java.util.function.BiFunction) (arg, obj3) -> MetalDetectorTriangulator.dispatchComposeContent(((kotlin.jvm.functions.Function2) (objVal, obj2) -> Math.min((KotlinReflectBridge.unboxInt(objVal)), (KotlinReflectBridge.unboxInt(obj2)))), arg, obj3)));
                                if (index2 == idx) {
                                    Map map6 = map4;
                                    Long val2 = val;
                                    Object item6 = map6.get(val2);
                                    if (item6 == null) {
                                        List list4 = new ArrayList();
                                        map6.put(val2, list4);
                                        obj = list4;
                                    } else {
                                        obj = (Integer) item6;
                                    }
                                    ((List) obj).add(key);
                                }
                            }
                            Iterable values = map4.values();
                            Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));
                            boolean matched = false;
                            for (Object item4 : values) {
                                List list6 = (List) item4;
                                list5.add(INSTANCE.resolveBlockPos(list6, collection, callback));
                            }
                            List list7 = CollectionsKt.take((List) list5, 64);
                            if (map4.size() == 1) {
                                long val3 = ((Number) CollectionsKt.first(map4.keySet())).longValue();
                                Map map7 = map5;
                                LinkedHashMap map8 = new LinkedHashMap();
                                for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map7.entrySet()))) {
                                    long val4 = ((Number) entry2.getKey()).longValue();
                                    if (val4 != val3) {
                                        map8.put(entry2.getKey(), entry2.getValue());
                                    }
                                }
                                obj = (java.lang.Integer)(CollectionsKt.minOrNull(((Iterable<Comparable>)(map8.values()))));
                                int index3 = obj != null ? ((Number)(obj)).intValue() : Integer.MAX_VALUE;
                                if (index3 >= idx + 2 && idx + 1 <= list2.size() - 1) {
                                    return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.CONFIRMED, (BlockPos) CollectionsKt.first(list7), list7, 1, idx);
                                }
                                if (idx == 0) {
                                    return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.LIKELY, (BlockPos) CollectionsKt.first(list7), list7, 1, idx);
                                }
                            }
                            Iterable iterable6 = collection;
                            Object item7 = null;
                            matched = false;
                            Iterator it2 = iterable6.iterator();
                            while (true) {
                                if (!it2.hasNext()) {
                                    obj = (Integer) (!matched ? null : item7);
                                    break;
                                }
                                Object item8 = it2.next();
                                BlockPos pos5 = (BlockPos) item8;
                                if (INSTANCE.resolveItems(list, pos5, 1) == 0) {
                                    if (matched) {
                                        obj = null;
                                        break;
                                    }
                                    item7 = item8;
                                    matched = true;
                                }
                            }
                            BlockPos pos6 = (BlockPos) obj;
                            if (pos6 != null) {
                                return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.LIKELY, pos6, list7, map4.size(), idx);
                            } else {
                                return new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.AMBIGUOUS, null, list7, map4.size(), idx);
                            }
                        }
                    }
                }
            }
        }
    }

    public final int resolveItems(List list, BlockPos pos, int idx) {
        int index = 0;
        for (MetalDetectorSample metalDetectorSample : ((Iterable<MetalDetectorSample>)(list))) {
            if (!metalDetectorSample.isConsistentWithCandidate(pos)) {
                if (++index >= idx) {
                    break;
                }
            }
        }
        return index;
    }

    public static int resolveMetalDetectorTriangulator(MetalDetectorTriangulator metalDetectorTriangulator, List list, BlockPos pos, int idx, int index, Object obj) {
        if ((index & 4) != 0) {
            idx = Integer.MAX_VALUE;
        }
        return metalDetectorTriangulator.resolveItems(list, pos, idx);
    }

    private MetalDetectorSolver.TriangulationEstimate resolveComponent(List list, Collection collection) {
        Iterable iterable = collection;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            if (INSTANCE.resolveItems(list, pos, 1) == 0) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        return list3.size() == 1 ? new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.LIKELY, (BlockPos) list3.get(0), list3, 1) : new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
    }

    private List collectItems(List list) {
        List list2 = new ArrayList();
        Iterable iterable = list;
        Collection list3 = new ArrayList();
        for (Object item : iterable) {
            MetalDetectorSample metalDetectorSample = (MetalDetectorSample) item;
            if (metalDetectorSample.getMaxSpreadFromFirst() <= 4.0) {
                list3.add(item);
            }
        }
        Iterable iterable2 = (List) list3;
        Comparator candidateRankComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         MetalDetectorSample cmpMetalDetectorSample = (MetalDetectorSample)_cmpA2;
         Comparable cmpMaxSpreadFromFirst = cmpMetalDetectorSample.getMaxSpreadFromFirst();
         cmpMetalDetectorSample = (MetalDetectorSample)_cmpB2;
         Comparable cmpComparable = cmpMaxSpreadFromFirst;
         return ComparisonsKt.compareValues(cmpComparable, cmpMetalDetectorSample.getMaxSpreadFromFirst());
      });
        iterable = CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            int cmpIdx = (candidateRankComparator).compare(_cmpA3, _cmpB3);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                MetalDetectorSample cmpMetalDetectorSample2 = (MetalDetectorSample) _cmpB3;
                Comparable cmpTimestampMs = cmpMetalDetectorSample2.getTimestampMs();
                cmpMetalDetectorSample2 = (MetalDetectorSample) _cmpA3;
                Comparable cmpComparable2 = cmpTimestampMs;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, cmpMetalDetectorSample2.getTimestampMs());
            }
            return cmpIdx2;
        }));
        for (Object item2 : iterable) {
            MetalDetectorSample metalDetectorSample2 = (MetalDetectorSample) item2;
            if (list2.size() < 3) {
                Iterable iterable3 = list2;
                boolean matched;
                if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                    matched = true;
                } else {
                    Iterator it = iterable3.iterator();
                    matched = true;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        MetalDetectorSample metalDetectorSample3 = (MetalDetectorSample) obj;
                        if (metalDetectorSample2.matchesSample(metalDetectorSample3)) {
                            matched = false;
                            break;
                        }
                    }
                }
                if (matched) {
                    list2.add(metalDetectorSample2);
                }
            }
        }
        return list2;
    }

    private void handleDetectorReading(MetalDetectorSample metalDetectorSample, MetalDetectorTriangulator.SearchBounds searchBounds, Set set) {
        Vec3 vec = (Vec3) metalDetectorSample.getSamplePositions().get(0);
        double value = metalDetectorSample.getDistance() + 0.052000000000000005 + metalDetectorSample.getMaxSpreadFromFirst();
        double value2 = RangesKt.coerceAtLeast(metalDetectorSample.getDistance() - 0.052000000000000005 - metalDetectorSample.getMaxSpreadFromFirst(), 0.0);
        int counter = searchBounds.getCounter();
        int activeCounter = searchBounds.getActiveCounter();
        for (; counter <= activeCounter; counter++) {
                double value3 = (double) counter + 1.0 - vec.y;
                double value4 = value * value - value3 * value3;
                if (!(value4 < 0.0)) {
                    int idx = Math.max(searchBounds.getCurrentCounter(), (int) Math.ceil(vec.x - Math.sqrt(value4)));
                    int index = Math.min(searchBounds.getPrimaryCounter(), (int) Math.floor(vec.x + Math.sqrt(value4)));
                    for (int index2 = idx; index2 <= index; index2++) {
                            double value5 = (double) index2 - vec.x;
                            double value6 = value4 - value5 * value5;
                            if (!(value6 < 0.0)) {
                                double value7 = Math.sqrt(value6);
                                double value8 = Math.sqrt(Math.max(0.0, value2 * value2 - value3 * value3 - value5 * value5));
                                this.handleDetectorReading(metalDetectorSample, index2, counter, vec.z - value7, vec.z - value8, searchBounds, set);
                                this.handleDetectorReading(metalDetectorSample, index2, counter, vec.z + value8, vec.z + value7, searchBounds, set);
                            }
                    }
                }
        }
    }

    private void handleDetectorReading(MetalDetectorSample metalDetectorSample, int idx, int offset, double doubleVal, double doubleVal2, MetalDetectorTriangulator.SearchBounds searchBounds, Set set) {
        int index = Math.max(searchBounds.getSecondaryCounter(), (int) Math.ceil(doubleVal));
        int index2 = Math.min(searchBounds.getCachedCounter(), (int) Math.floor(doubleVal2));
        for (; index <= index2; index++) {
                BlockPos pos = new BlockPos(idx, offset, index);
                if (metalDetectorSample.isConsistentWithCandidate(pos)) {
                    set.add(pos);
                }
        }
    }

    private BlockPos resolveBlockPos(List list, Collection collection, Function1 callback) {
        Object obj = null;
        BlockPos pos = (BlockPos) CollectionsKt.singleOrNull(list);
        if (pos == null) {
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            obj = null;
            while (it.hasNext()) {
                Object item2 = it.next();
                BlockPos pos2 = (BlockPos) item2;
                if (collection.contains(pos2)) {
                    obj = item2;
                    break;
                }
            }
            pos = (BlockPos) obj;
            if ((BlockPos) obj == null) {
                Iterable iterable2 = list;
                Collection list2 = new ArrayList();
                int idx = 0;
                for (Object item : iterable2) {
                    BlockPos pos3 = (BlockPos) item;
                    if (callback.invoke(pos3) == TriStateAnswer.YES) {
                        list2.add(item);
                    }
                }
                pos = (BlockPos) CollectionsKt.singleOrNull((List) list2);
                if (pos == null) {
                    Iterable iterable3 = list;
                    Iterator it2 = iterable3.iterator();
                    if (!it2.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object item3 = it2.next();
                    Object item4;
                    if (!it2.hasNext()) {
                        item4 = item3;
                    } else {
                        BlockPos pos4 = (BlockPos) item3;
                        idx = pos4.getY();
                        do {
                            Object item5 = it2.next();
                            BlockPos pos5 = (BlockPos) item5;
                            int y = pos5.getY();
                            if (idx < y) {
                                item3 = item5;
                                idx = y;
                            }
                        } while (it2.hasNext());
                        item4 = item3;
                    }
                    pos = (BlockPos) item4;
                }
            }
        }
        return pos;
    }

    public static final Integer dispatchComposeContent(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final class SearchBounds {

        public static final MetalDetectorTriangulator.SearchBounds.Companion COMPANION = new MetalDetectorTriangulator.SearchBounds.Companion(null);

        public final int counter;

        public final int activeCounter;

        public final int currentCounter;

        public final int primaryCounter;

        public final int secondaryCounter;

        public final int cachedCounter;

        public static final MetalDetectorTriangulator.SearchBounds INSTANCE = new MetalDetectorTriangulator.SearchBounds(40, 100, -1073741824, 1073741823, -1073741824, 1073741823);

        public SearchBounds(int counter2, int activeCounter2, int currentCounter2, int primaryCounter2, int secondaryCounter2, int cachedCounter2) {
            this.counter = counter2;
            this.activeCounter = activeCounter2;
            this.currentCounter = currentCounter2;
            this.primaryCounter = primaryCounter2;
            this.secondaryCounter = secondaryCounter2;
            this.cachedCounter = cachedCounter2;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final int getCurrentCounter() {
            return this.currentCounter;
        }

        public final int getPrimaryCounter() {
            return this.primaryCounter;
        }

        public final int getSecondaryCounter() {
            return this.secondaryCounter;
        }

        public final int getCachedCounter() {
            return this.cachedCounter;
        }

        public static final MetalDetectorTriangulator.SearchBounds getINSTANCE() {
            return INSTANCE;
        }

        public static final class Companion {

            public Companion() {
            }

            public final MetalDetectorTriangulator.SearchBounds getSearchBounds() {
                return MetalDetectorTriangulator.SearchBounds.getINSTANCE();
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }
        }
    }




}
