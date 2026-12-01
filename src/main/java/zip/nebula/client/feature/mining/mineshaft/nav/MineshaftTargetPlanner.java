package zip.nebula.client.feature.mining.mineshaft.nav;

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
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.miningqol.core.CorpseEntry;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockArea;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftObjectiveKind;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftTargetPlanner {

    public static final MineshaftTargetPlanner.Companion COMPANION = new MineshaftTargetPlanner.Companion(null);

    public final MineshaftStopGraphPlanner mineshaftStopGraph = new MineshaftStopGraphPlanner();

    public MineshaftTourStop entry;

    public boolean enabled;

    public MineshaftTourStop secondaryEntry;

    public List entriesList = CollectionsKt.emptyList();

    public Future future;

    public List items;

    public List secondaryEntriesList = CollectionsKt.emptyList();

    public Vec3 position;

    public final ClientLevel clientLevel = MinecraftAccessor.getLevel();

    public final ConcurrentLinkedQueue concurrentLinkedQueue = new ConcurrentLinkedQueue();

    public final HashMap entriesMap = new HashMap();

    public final HashMap secondaryEntriesMap = new HashMap();

    public int count;

    public volatile boolean secondaryEnabled;

    public volatile boolean altEnabled;


    public static final MiningBlock altEntry = MiningBlockPresets.Glacite.INSTANCE.getPureEmeraldPreset();

    public static final WeakHashMap weakHashMap = new WeakHashMap();

    public static final ExecutorService executor = Executors.newSingleThreadExecutor(((java.util.concurrent.ThreadFactory) MineshaftTargetPlanner::resolveNebulaShaft));

    public MineshaftTargetPlanner() {
    }

    public final MineshaftTourStop getEntry() {
        return this.entry;
    }

    public final void setEntry(MineshaftTourStop entry2) {
        this.entry = entry2;
    }

    public final boolean isEnabled() {
        return this.enabled;
    }

    public final MineshaftTourStop resolveCorpse(CorpseEntry corpseEntry) {
        return new MineshaftTourStop("corpse " + corpseEntry.getGridCell(), corpseEntry.getGridCell(), MineshaftObjectiveKind.CORPSE);
    }

    public final MineshaftTourStop resolveMob(MineshaftMobFact mineshaftMobFact) {
        return new MineshaftTourStop("mob " + mineshaftMobFact.getId(), mineshaftMobFact.getSpot(), MineshaftObjectiveKind.MOBS);
    }

    public final List collectItems(List list) {
        for (MineshaftMobFact mineshaftMobFact : ((Iterable<MineshaftMobFact>)(list))) {
            if (!this.secondaryEntriesMap.containsKey(mineshaftMobFact.getId())) {
                Map secondaryEntriesMap2 = this.secondaryEntriesMap;
                Integer id = mineshaftMobFact.getId();
                Iterable iterable = list;
                Iterator it = iterable.iterator();
                Object obj;
                obj = null;
                while (it.hasNext()) {
                    Object item4 = it.next();
                    MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) item4;
                    if (this.secondaryEntriesMap.containsKey(mineshaftMobFact2.getId()) && mineshaftMobFact2.getSpot().distanceTo(mineshaftMobFact.getSpot()) <= 6.0) {
                        obj = item4;
                        break;
                    }
                }
                obj = (MineshaftMobFact) obj;
                int idx;
                if ((MineshaftMobFact) obj != null) {
                    MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact) obj;
                    idx = ((Number) MapsKt.getValue(this.secondaryEntriesMap, Integer.valueOf(mineshaftMobFact3.getId()))).intValue();
                } else {
                    this.count++;
                    idx = this.count;
                }
                Integer intVal = idx;
                secondaryEntriesMap2.put(id, intVal);
            }
        }
        Iterable iterable2 = list;
        Map map = new LinkedHashMap();
        for (Object item : iterable2) {
            MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact) item;
            Integer intVal2 = ((Number) MapsKt.getValue(this.secondaryEntriesMap, Integer.valueOf(mineshaftMobFact4.getId()))).intValue();
            Object item5 = map.get(intVal2);
            Object item6;
            if (item5 == null) {
                List list2 = new ArrayList();
                map.put(intVal2, list2);
                item6 = list2;
            } else {
                item6 = item5;
            }
            List list3 = (List) item6;
            list3.add(item);
        }
        Collection list4 = new ArrayList(map.size());
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            int index = ((Number) entry2.getKey()).intValue();
            List value = (List) entry2.getValue();
            Object str = "mobs " + index;
            Iterable iterable3 = value;
            String text = ((String) str);
            Iterator it2 = iterable3.iterator();
            if (!it2.hasNext()) {
                throw new NoSuchElementException();
            }
            Object item7 = it2.next();
            if (!it2.hasNext()) {
                str = item7;
            } else {
                MineshaftMobFact mineshaftMobFact5 = (MineshaftMobFact) item7;
                Iterable iterable4 = value;
                double value2 = 0.0;
                for (Object item2 : iterable4) {
                    MineshaftMobFact mineshaftMobFact6 = (MineshaftMobFact) item2;
                    double distance = mineshaftMobFact6.getSpot().distanceTo(mineshaftMobFact5.getSpot());
                    value2 += distance;
                }
                double value3 = value2;
                do {
                    Object item8 = it2.next();
                    MineshaftMobFact mineshaftMobFact7 = (MineshaftMobFact) item8;
                    Iterable iterable5 = value;
                    double value4 = 0.0;
                    for (Object item3 : iterable5) {
                        MineshaftMobFact mineshaftMobFact8 = (MineshaftMobFact) item3;
                        double distance2 = mineshaftMobFact8.getSpot().distanceTo(mineshaftMobFact7.getSpot());
                        value4 += distance2;
                    }
                    if (Double.compare(value3, value4) > 0) {
                        item7 = item8;
                        value3 = value4;
                    }
                } while (it2.hasNext());
                str = item7;
            }
            ShaftPoint spot = ((MineshaftMobFact)(str)).getSpot();
            MineshaftObjectiveKind MOBS = MineshaftObjectiveKind.MOBS;
            ShaftPoint shaftPoint = spot;
            list4.add(new MineshaftTourStop(text, shaftPoint, MOBS));
        }
        return (List) list4;
    }

    public final boolean shouldMobs(MineshaftMobFact mineshaftMobFact, MineshaftTourStop mineshaftTourStop) {
        return Objects.equals(mineshaftTourStop.getId(), "mobs " + this.secondaryEntriesMap.get(mineshaftMobFact.getId()));
    }

    public final List getItems() {
      try {
        boolean flag = false;
        List list;
        list = this.items;
        label99: if (this.items == null) {
            if (this.future != null) {
                Future future2 = this.future;
                Future future3 = future2.isDone() ? future2 : null;
                if (future3 != null) {
                    list = (List) future3.get();
                    if (list != null) {
                        List list2 = list;
                        this.items = list2;
                        int count2 = list2.size();
                        Iterable iterable = list2;
                        int idx = count2;
                        String str = "Mineshaft";
                        int index = 0;
                        for (Object item : iterable) {
                            MineshaftTargetPlanner.SecondaryStateSnapshot secondaryStateSnapshot = (MineshaftTargetPlanner.SecondaryStateSnapshot) item;
                            int count3 = secondaryStateSnapshot.getItems().size();
                            index += count3;
                        }
                        NebulaChatLogger.logText(str, idx + " fossils in the shaft, " + index + " blocks");
                        list = list2;
                        break label99;
                    }
                }
            }
            list = null;
        }
        List list3 = list;
        if (list3 == null) {
            if (this.future == null) {
                this.future = executor.submit(((java.util.concurrent.Callable) () -> MineshaftTargetPlanner.resolveItemsExtra(this)));
            }
            return CollectionsKt.emptyList();
        } else {
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList();
            for (Object item2 : iterable2) {
                label82: {
                    MineshaftTargetPlanner.SecondaryStateSnapshot secondaryStateSnapshot2 = (MineshaftTargetPlanner.SecondaryStateSnapshot) item2;
                    if (!secondaryStateSnapshot2.isEnabled()) {
                        Iterable items2 = secondaryStateSnapshot2.getItems();
                        boolean matched;
                        if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                            matched = false;
                        } else {
                            Iterator it = items2.iterator();
                            matched = false;
                            while (it.hasNext()) {
                                Object obj = it.next();
                                BlockPos pos = (BlockPos) obj;
                                if (altEntry.matchesState(WorldUtils.getBlockStateOrCached(pos))) {
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            flag = true;
                            break label82;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    list4.add(item2);
                }
            }
            iterable2 = (List) list4;
            list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item3 : iterable2) {
                MineshaftTargetPlanner.SecondaryStateSnapshot secondaryStateSnapshot3 = (MineshaftTargetPlanner.SecondaryStateSnapshot) item3;
                list4.add(secondaryStateSnapshot3.getEntry());
            }
            return (List) list4;
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public final Set resolveItems(MineshaftTourStop mineshaftTourStop) {
        Set set = null;
        Object items2 = this.items;
        if (this.items == null) {
            items2 = CollectionsKt.emptyList();
        }
        Iterable iterable = ((List) items2);
        Iterator it = iterable.iterator();
        items2 = null;
        while (it.hasNext()) {
                Object obj = it.next();
                MineshaftTargetPlanner.SecondaryStateSnapshot secondaryStateSnapshot = (MineshaftTargetPlanner.SecondaryStateSnapshot) obj;
                if (!Objects.equals(secondaryStateSnapshot.getEntry().getId(), mineshaftTourStop.getId())) {
                    continue;
                }
                items2 = obj;
                break;
            }
        label43: {
            Object secondaryStateSnapshot2 = (items2);
            if ((MineshaftTargetPlanner.SecondaryStateSnapshot)(items2) != null) {
                items2 = ((MineshaftTargetPlanner.SecondaryStateSnapshot) secondaryStateSnapshot2).getItems();
                if (items2 != null) {
                    Iterable iterable2 = ((List) items2);
                    Collection set2 = new HashSet();
                    for (Object item : iterable2) {
                        BlockPos pos = (BlockPos) item;
                        if (altEntry.matchesState(WorldUtils.getBlockStateOrCached(pos))) {
                            set2.add(item);
                        }
                    }
                    set = (HashSet) set2;
                    break label43;
                }
            }
            set = null;
        }
        Set set3 = set;
        if (set == null) {
            set3 = SetsKt.emptySet();
        }
        return set3;
    }

    public final void setItems(MineshaftTourStop mineshaftTourStop) {
        Object items2 = this.items;
        if (this.items == null) {
            items2 = CollectionsKt.emptyList();
        }
        Iterable iterable = ((List) items2);
        Iterator it = iterable.iterator();
        items2 = null;
        while (it.hasNext()) {
                Object obj = it.next();
                MineshaftTargetPlanner.SecondaryStateSnapshot secondaryStateSnapshot = (MineshaftTargetPlanner.SecondaryStateSnapshot) obj;
                if (!Objects.equals(secondaryStateSnapshot.getEntry().getId(), mineshaftTourStop.getId())) {
                    continue;
                }
                items2 = obj;
                break;
            }
        Object secondaryStateSnapshot2 = (items2);
        if ((MineshaftTargetPlanner.SecondaryStateSnapshot)(items2) != null) {
            ((MineshaftTargetPlanner.SecondaryStateSnapshot) secondaryStateSnapshot2).setEnabled(true);
        }
    }

    private List resolveItemsAlt(List list) {
        List list2 = CollectionsKt.toMutableList(list);
        ArrayList list3 = new ArrayList();
        while (!list2.isEmpty()) {
            BlockPos[] posArr = new BlockPos[] { (BlockPos) list2.remove(CollectionsKt.getLastIndex(list2)) };
            ArrayList list4 = CollectionsKt.arrayListOf(posArr);
            int idx = 0;
            while (idx < list4.size()) {
                BlockPos pos = (BlockPos) list4.get(idx++);
                Iterable iterable = list2;
                Collection list5 = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos2 = (BlockPos) item;
                    if (pos2.distSqr(pos) <= 9.0) {
                        list5.add(item);
                    }
                }
                List list6 = (List) list5;
                list2.removeAll(CollectionsKt.toSet(list6));
                CollectionsKt.addAll(list4, list6);
            }
            Iterable iterable2 = list4;
            int index = 0;
            for (Object item2 : iterable2) {
                BlockPos pos3 = (BlockPos) item2;
                int x = pos3.getX();
                index += x;
            }
            double value = (double) index / (double) list4.size() + 0.5;
            Iterable iterable3 = list4;
            int index2 = 0;
            for (Object item3 : iterable3) {
                BlockPos pos4 = (BlockPos) item3;
                int y = pos4.getY();
                index2 += y;
            }
            double value2 = (double) index2 / (double) list4.size() + 0.5;
            Iterable iterable4 = list4;
            int index3 = 0;
            for (Object item4 : iterable4) {
                BlockPos pos5 = (BlockPos) item4;
                int z = pos5.getZ();
                index3 += z;
            }
            double value3 = (double) index3 / (double) list4.size() + 0.5;
            Iterable iterable5 = list4;
            Iterator it = iterable5.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            Object obj = it.next();
            Object item5;
            if (!it.hasNext()) {
                item5 = obj;
            } else {
                BlockPos pos6 = (BlockPos) obj;
                double value4 = pos6.distToCenterSqr(value, value2, value3);
                do {
                    Object item6 = it.next();
                    pos6 = (BlockPos) item6;
                    double value5 = pos6.distToCenterSqr(value, value2, value3);
                    if (Double.compare(value4, value5) > 0) {
                        obj = item6;
                        value4 = value5;
                    }
                } while (it.hasNext());
                item5 = obj;
            }
            BlockPos pos7 = (BlockPos) item5;
            list3.add(new MineshaftTargetPlanner.SecondaryStateSnapshot(new MineshaftTourStop("fossils " + pos7.toShortString(), new ShaftPoint((double) pos7.getX() + 0.5, (double) pos7.getY() + 0.5, (double) pos7.getZ() + 0.5), MineshaftObjectiveKind.FOSSILS), list4));
        }
        return list3;
    }

    private Map resolveEntries(List list) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            MineshaftTourStop mineshaftTourStop = (MineshaftTourStop) item;
            if (mineshaftTourStop.getKind() == MineshaftObjectiveKind.CORPSE) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        Object items2 = this.items;
        if (this.items == null) {
            items2 = CollectionsKt.emptyList();
        }
        iterable = ((List) items2);
        list2 = new ArrayList();
        for (Object item2 : iterable) {
            MineshaftTargetPlanner.SecondaryStateSnapshot secondaryStateSnapshot = (MineshaftTargetPlanner.SecondaryStateSnapshot) item2;
            if (list.contains(secondaryStateSnapshot.getEntry())) {
                list2.add(item2);
            }
        }
        iterable = (List) list2;
        list2 = new ArrayList();
        for (Object item3 : iterable) {
            MineshaftTargetPlanner.SecondaryStateSnapshot secondaryStateSnapshot2 = (MineshaftTargetPlanner.SecondaryStateSnapshot) item3;
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList();
            for (Object item4 : iterable2) {
                MineshaftTourStop mineshaftTourStop2 = (MineshaftTourStop) item4;
                Iterable items3 = secondaryStateSnapshot2.getItems();
                boolean matched;
                if (items3 instanceof Collection && ((Collection) items3).isEmpty()) {
                    matched = false;
                } else {
                    label129: {
                        for (Object item5 : items3) {
                            BlockPos pos = (BlockPos) item5;
                            if (pos.distToCenterSqr(mineshaftTourStop2.getSpot().getX(), mineshaftTourStop2.getSpot().getY(), mineshaftTourStop2.getSpot().getZ()) <= 64.0) {
                                matched = true;
                                break label129;
                            }
                        }
                        matched = false;
                    }
                }
                if (matched) {
                    list4.add(item4);
                }
            }
            iterable2 = (List) list4;
            Iterator it = iterable2.iterator();
            if (!it.hasNext()) {
                items2 = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    items2 = obj;
                } else {
                    MineshaftTourStop mineshaftTourStop3 = (MineshaftTourStop) obj;
                    double distance = mineshaftTourStop3.getSpot().distanceTo(secondaryStateSnapshot2.getEntry().getSpot());
                    do {
                        Object item6 = it.next();
                        MineshaftTourStop mineshaftTourStop4 = (MineshaftTourStop) item6;
                        double distance2 = mineshaftTourStop4.getSpot().distanceTo(secondaryStateSnapshot2.getEntry().getSpot());
                        if (Double.compare(distance, distance2) > 0) {
                            obj = item6;
                            distance = distance2;
                        }
                    } while (it.hasNext());
                    items2 = obj;
                }
            }
            Object mineshaftTourStop5 = (items2);
            Pair pair;
            if ((MineshaftTourStop)(items2) != null) {
                MineshaftTourStop mineshaftTourStop6 = ((MineshaftTourStop) mineshaftTourStop5);
                pair = TuplesKt.to(secondaryStateSnapshot2.getEntry(), mineshaftTourStop6);
            } else {
                pair = null;
            }
            if (pair != null) {
                Pair pair2 = pair;
                list2.add(pair2);
            }
        }
        return MapsKt.toMap((List) list2);
    }

    public final CorpseEntry resolveEntry(List list, MineshaftTourStop mineshaftTourStop) {
        if (mineshaftTourStop != null) {
            Object mineshaftTourStop2 = mineshaftTourStop.getKind() == MineshaftObjectiveKind.CORPSE ? mineshaftTourStop : null;
            if (mineshaftTourStop2 != null) {
                MineshaftTourStop mineshaftTourStop3 = ((MineshaftTourStop) mineshaftTourStop2);
                Iterable iterable = list;
                Iterator it = iterable.iterator();
                mineshaftTourStop2 = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    CorpseEntry corpseEntry = (CorpseEntry) obj;
                    if (Objects.equals(this.resolveCorpse(corpseEntry).getId(), mineshaftTourStop3.getId())) {
                        mineshaftTourStop2 = obj;
                        break;
                    }
                }
                return (CorpseEntry)(mineshaftTourStop2);
            }
        }
        return null;
    }

    public final MineshaftStopPlan resolveMineshaftStop(List list) {
        return this.mineshaftStopGraph.resolveMineshaftStop(list, MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getPlayer(), null);
    }

    public final MineshaftTourStop resolveSecondaryEntries(List secondaryEntriesList2, String str) {
        String text = null;
        this.secondaryEntriesList = secondaryEntriesList2;
        MineshaftTourStop mineshaftTourStop2;
        if (this.entry != null) {
            MineshaftTourStop entry2 = this.entry;
            Iterable iterable = secondaryEntriesList2;
            Iterator it = iterable.iterator();
            mineshaftTourStop2 = null;
            while (it.hasNext()) {
                Object obj = it.next();
                MineshaftTourStop mineshaftTourStop3 = (MineshaftTourStop) obj;
                if (Objects.equals(mineshaftTourStop3.getId(), entry2.getId())) {
                    mineshaftTourStop2 = (MineshaftTourStop) obj;
                    break;
                }
            }
        } else {
            mineshaftTourStop2 = null;
        }
        MineshaftTourStop mineshaftTourStop4 = mineshaftTourStop2;
        if (mineshaftTourStop4 == null || this.enabled && this.mineshaftStopGraph.shouldSecondaryEntries(mineshaftTourStop4)) {
            if (mineshaftTourStop4 == null) {
                if (this.entry != null) {
                    MineshaftTourStop entry3 = this.entry;
                    this.secondaryEntry = entry3;
                }
            }
            this.entry = null;
            if (secondaryEntriesList2.isEmpty()) {
                return null;
            } else {
                if (mineshaftTourStop4 == null) {
                    this.mineshaftStopGraph.clearState();
                    this.position = PathGeometryHelper.INSTANCE.getSnappedStartPos();
                }
                if (mineshaftTourStop4 == null) {
                    Iterable entriesList2 = this.entriesList;
                    Iterator it2 = entriesList2.iterator();
                    mineshaftTourStop2 = null;
                    while (it2.hasNext()) {
                        Object item2 = it2.next();
                        MineshaftTourStop mineshaftTourStop5 = (MineshaftTourStop) item2;
                        if (secondaryEntriesList2.contains(mineshaftTourStop5)) {
                            mineshaftTourStop2 = (MineshaftTourStop) item2;
                            break;
                        }
                    }
                } else {
                    mineshaftTourStop2 = null;
                }
                MineshaftTourStop mineshaftTourStop6 = mineshaftTourStop2;
                if (mineshaftTourStop6 != null) {
                    this.entry = mineshaftTourStop6;
                    this.enabled = true;
                    NebulaChatLogger.logText("Mineshaft", str + ": on to " + this.resolveFossils(mineshaftTourStop6) + ", next to the corpse");
                    this.processClientLevel();
                    return mineshaftTourStop6;
                } else {
                    Map map;
                    ShaftPoint shaftPoint;
                    label143: {
                        map = this.resolveEntries(secondaryEntriesList2);
                        shaftPoint = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getPlayer();
                        if (this.secondaryEntry != null) {
                            MineshaftTourStop secondaryEntry2 = this.secondaryEntry;
                            mineshaftTourStop2 = secondaryEntry2.getSpot().distanceTo(shaftPoint) <= 6.0 ? secondaryEntry2 : null;
                            if (mineshaftTourStop2 != null) {
                                text = mineshaftTourStop2.getId();
                                break label143;
                            }
                        }
                        text = null;
                    }
                    String text2 = text;
                    Iterable iterable2 = secondaryEntriesList2;
                    MineshaftStopGraphPlanner mineshaftStopGraph2 = this.mineshaftStopGraph;
                    Collection list = new ArrayList();
                    for (Object item : iterable2) {
                        MineshaftTourStop mineshaftTourStop7 = (MineshaftTourStop) item;
                        if (!map.containsKey(mineshaftTourStop7)) {
                            list.add(item);
                        }
                    }
                    MineshaftStopPlan mineshaftStopPlan = mineshaftStopGraph2.resolveMineshaftStop((List) list, shaftPoint, text2);
                    MineshaftTourStop mineshaftTourStop8 = (MineshaftTourStop) CollectionsKt.firstOrNull(mineshaftStopPlan.getItems());
                    mineshaftTourStop2 = mineshaftTourStop8;
                    if (mineshaftTourStop8 == null) {
                        Iterable altItems = mineshaftStopPlan.getAltItems();
                        Iterator it3 = altItems.iterator();
                        if (!it3.hasNext()) {
                            mineshaftTourStop2 = null;
                        } else {
                            Object item3 = it3.next();
                            if (!it3.hasNext()) {
                                mineshaftTourStop2 = (MineshaftTourStop) item3;
                            } else {
                                MineshaftTourStop mineshaftTourStop9 = (MineshaftTourStop) item3;
                                double distance = mineshaftTourStop9.getSpot().distanceTo(shaftPoint);
                                do {
                                    Object item4 = it3.next();
                                    MineshaftTourStop mineshaftTourStop10 = (MineshaftTourStop) item4;
                                    double distance2 = mineshaftTourStop10.getSpot().distanceTo(shaftPoint);
                                    if (Double.compare(distance, distance2) > 0) {
                                        item3 = item4;
                                        distance = distance2;
                                    }
                                } while (it3.hasNext());
                                mineshaftTourStop2 = (MineshaftTourStop) item3;
                            }
                        }
                        if (mineshaftTourStop2 == null) {
                            return null;
                        }
                    }
                    MineshaftTourStop mineshaftTourStop11 = mineshaftTourStop2;
                    this.enabled = mineshaftTourStop8 != null;
                    LinkedHashMap map2 = new LinkedHashMap();
                    for (Entry entry4 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                        MineshaftTourStop value = (MineshaftTourStop) entry4.getValue();
                        if (Objects.equals(value, mineshaftTourStop11)) {
                            map2.put(entry4.getKey(), entry4.getValue());
                        }
                    }
                    Iterable keys = map2.keySet();
                    this.entriesList = CollectionsKt.sortedWith(keys, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            MineshaftTourStop cmpMineshaftTourStop = (MineshaftTourStop) _cmpA1;
            Comparable cmpComparable = cmpMineshaftTourStop.getSpot().distanceTo((mineshaftTourStop11).getSpot());
            cmpMineshaftTourStop = (MineshaftTourStop) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, cmpMineshaftTourStop.getSpot().distanceTo((mineshaftTourStop11).getSpot()));
        }));
                    String text3;
                    if (mineshaftTourStop8 == null) {
                        text3 = "no walk reaches a stop from here, the nearest in a line is " + this.resolveFossils(mineshaftTourStop11);
                    } else {
                        final java.util.Map captured1 = map;
                        String formatted = KotlinStringUtils.joinToString(mineshaftStopPlan.getItems(), " > ", ((kotlin.jvm.functions.Function1) mineshaftTourStop -> MineshaftTargetPlanner.extractFossils(this, captured1, (MineshaftTourStop) mineshaftTourStop)));
                        double value2 = NebulaRuntime.computeDistance(mineshaftStopPlan.getAmount(), 1);
                        String text4 = formatted;
                        text3 = "route " + text4 + ", " + value2 + " blocks";
                    }
                    String text5 = text3;
                    String text6 = mineshaftStopPlan.getAltItems().isEmpty() ? "" : ", " + mineshaftStopPlan.getAltItems().size() + " out of walking reach";
                    NebulaChatLogger.logText("Mineshaft", str + ": " + text5 + text6);
                    this.entry = mineshaftTourStop11;
                    this.processClientLevel();
                    return mineshaftTourStop11;
                }
            }
        } else {
            return mineshaftTourStop4;
        }
    }

    public final void updateEntry() {
        this.entry = null;
        this.secondaryEntry = null;
        this.entriesList = CollectionsKt.emptyList();
    }

    public final String resolveFossils(MineshaftTourStop mineshaftTourStop) {
        if (mineshaftTourStop.getKind() == MineshaftObjectiveKind.FOSSILS) {
            return "the fossils at " + StringsKt.removePrefix(mineshaftTourStop.getId(), "fossils ");
        } else if (mineshaftTourStop.getKind() != MineshaftObjectiveKind.CORPSE) {
            Iterable mobs = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getMobs();
            Collection list = new ArrayList();
            for (Object item : mobs) {
                MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) item;
                if (this.shouldMobs(mineshaftMobFact2, mineshaftTourStop)) {
                    list.add(item);
                }
            }
            CharSequence str = KotlinStringUtils.joinToString((List) list, " and ", ((kotlin.jvm.functions.Function1) mineshaftMobFact -> MineshaftTargetPlanner.resolveText((MineshaftMobFact) mineshaftMobFact)));
            Object obj;
            if (str.length() == 0) {
                obj = mineshaftTourStop.getId();
            } else {
                obj = str;
            }
            return (String) obj;
        } else {
            Iterable items2 = MineshaftCorpseDetector.INSTANCE.getItems();
            Iterator it = items2.iterator();
            Object item2;
            item2 = null;
            while (it.hasNext()) {
                    Object item3 = it.next();
                    CorpseEntry corpseEntry = (CorpseEntry) item3;
                    if (!Objects.equals(corpseEntry.getGridCell(), mineshaftTourStop.getSpot())) {
                        continue;
                    }
                    item2 = (CorpseEntry) item3;
                    break;
                }
            label54: {
                if (item2 != null) {
                    FrozenCorpseTier corpseType = ((CorpseEntry)(item2)).getCorpseType();
                    if (corpseType != null) {
                        String label = corpseType.getLabel();
                        if (label != null) {
                            item2 = label + " ";
                            if (label + " " != null) {
                                break label54;
                            }
                        }
                    }
                }
                item2 = "";
            }
            String text = (String) item2;
            return "the " + text + "corpse at " + BlockPos.containing(mineshaftTourStop.getSpot().getX(), mineshaftTourStop.getSpot().getY(), mineshaftTourStop.getSpot().getZ()).toShortString();
        }
    }

    private void processClientLevel() {
        if (MinecraftAccessor.getLevel() == this.clientLevel) {
            boolean altEnabled2 = this.altEnabled;
            while (true) {
                Pair pair = (Pair) this.concurrentLinkedQueue.poll();
                if (pair == null) {
                    if (altEnabled2) {
                        return;
                    } else {
                        MineshaftStopGraphPlanner mineshaftStopGraph2 = this.mineshaftStopGraph;
                        List secondaryEntriesList2 = this.secondaryEntriesList;
                        MineshaftTourStop mineshaftTourStop;
                        if (this.entry != null) {
                            MineshaftTourStop entry2 = this.entry;
                            List secondaryEntriesList3 = this.secondaryEntriesList;
                            MineshaftStopGraphPlanner mineshaftStopGraph3 = this.mineshaftStopGraph;
                            boolean enabled2 = this.enabled;
                            mineshaftStopGraph2 = mineshaftStopGraph3;
                            secondaryEntriesList2 = secondaryEntriesList3;
                            mineshaftTourStop = enabled2 ? entry2 : null;
                        } else {
                            mineshaftTourStop = null;
                        }
                        Iterable iterable = mineshaftStopGraph2.resolveSecondaryEntries(secondaryEntriesList2, mineshaftTourStop);
                        boolean flag = false;
                        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                        for (Object item : iterable) {
                            Pair pair2 = (Pair) item;
                            MineshaftTourStop mineshaftTourStop2 = (MineshaftTourStop) pair2.component1();
                            MineshaftTourStop mineshaftTourStop3 = (MineshaftTourStop) pair2.component2();
                            list.add(new MineshaftTargetPlanner.StateSnapshot(mineshaftTourStop2, mineshaftTourStop3, mineshaftTourStop2 == null ? this.mineshaftStopGraph.getCount() : 0));
                        }
                        List list2 = (List) list;
                        if (list2.isEmpty()) {
                            return;
                        } else {
                            this.altEnabled = true;
                            Vec3 position2 = this.position;
                            flag = PathfindingSettingsFeature.INSTANCE.getParkour();
                            final boolean captured2 = flag;
                            executor.execute(((Runnable) () -> MineshaftTargetPlanner.updateItems(list2, this, position2, captured2)));
                            return;
                        }
                    }
                }
                Pair pair3 = pair;
                MineshaftTargetPlanner.StateSnapshot stateSnapshot = (MineshaftTargetPlanner.StateSnapshot) pair3.component1();
                Double value = (Double) pair3.component2();
                this.mineshaftStopGraph.updateEntriesMap(stateSnapshot.getEntry(), stateSnapshot.getSecondaryEntry(), stateSnapshot.getCount(), value);
            }
        }
    }

    private Pair resolvePair(MineshaftTargetPlanner.StateSnapshot stateSnapshot, Vec3 vec, boolean flag) {
        PathGeometryHelper pathGeometryHelper = null;
        Object obj;
        try {
            obj = this;
            MineshaftTourStop entry2 = stateSnapshot.getEntry();
            Vec3 vec2;
            if (entry2 == null) {
                vec2 = vec;
            } else {
                Vec3 vec3;
                label67: {
                    pathGeometryHelper = PathGeometryHelper.INSTANCE;
                    Pair pair = (Pair) ((MineshaftTargetPlanner) obj).entriesMap.get(entry2.getId());
                    if (pair != null) {
                        Pair pair2 = pair;
                        PathGeometryHelper pathGeometryHelper2 = pathGeometryHelper;
                        Boolean boolVal = Objects.equals(pair2.getFirst(), entry2.getSpot());
                        pathGeometryHelper = pathGeometryHelper2;
                        Pair pair3 = boolVal ? pair2 : null;
                        if (pair3 != null) {
                            vec3 = (Vec3) pair3.getSecond();
                            if (vec3 != null) {
                                break label67;
                            }
                        }
                    }
                    vec3 = MineshaftVectorUtil.toVec3(entry2.getSpot());
                }
                vec2 = (Vec3) pathGeometryHelper.snapToWalkableSurface(vec3).getFirst();
            }
            Vec3 vec4 = vec2;
            WalkPath walkPath = PathfindingEngine.resolveWalkPath(PathfindingEngine.INSTANCE, vec4, CollectionsKt.listOf(MineshaftVectorUtil.toVec3(stateSnapshot.getSecondaryEntry().getSpot())), 3.0F, 64000, flag, false, 32, null);
            Double value;
            if (walkPath.getStop() == PathSearchStatus.NOT_READY) {
                value = null;
            } else {
                WalkPath walkPath2 = walkPath.isEnabled() ? walkPath : null;
                if (walkPath2 == null) {
                    value = 1.0E9;
                } else {
                    WalkPath walkPath3 = walkPath2;
                    Pair pair4 = (Pair) ((MineshaftTargetPlanner) obj).entriesMap.get(stateSnapshot.getSecondaryEntry().getId());
                    if (!Objects.equals(pair4 != null ? (ShaftPoint) pair4.getFirst() : null, stateSnapshot.getSecondaryEntry().getSpot())) {
                        PathPoint pathPoint = (PathPoint) CollectionsKt.lastOrNull(walkPath3.getRaw());
                        if (pathPoint != null) {
                            PathPoint pathPoint2 = pathPoint;
                            ((MineshaftTargetPlanner) obj).entriesMap.put(stateSnapshot.getSecondaryEntry().getId(), TuplesKt.to(stateSnapshot.getSecondaryEntry().getSpot(), pathPoint2.getFeet()));
                        }
                    }
                    value = MineshaftCombatHelper.COMPANION.resolveDistanceForItems(walkPath3.getNodes());
                }
            }
            obj = KotlinResultUtils.of(value);
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        return TuplesKt.to(stateSnapshot, KotlinResultUtils.isFailure(obj) ? null : obj);
    }

    public static final List resolveItemsExtra(MineshaftTargetPlanner mineshaftTargetPlanner) {
        BlockArea padded_area = MineshaftBounds.INSTANCE.getPADDED_AREA();
        MineshaftTargetPlanner mineshaftTargetPlanner2 = mineshaftTargetPlanner;
        Object obj;
        try {
            int minX = padded_area.getMinX();
            int maxX = padded_area.getMaxX();
            int minY = padded_area.getMinY();
            int maxY = padded_area.getMaxY();
            int minZ = padded_area.getMinZ();
            int maxZ = padded_area.getMaxZ();
            List list = new ArrayList();
            int idx = minX;
            int index = minY;
            int index2 = minZ;
            int index3 = maxX;
            int index4 = maxY;
            int index5 = maxZ;
            CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, idx, index, index2, index3, index4, index5, mutableBlockEntry -> {
                BlockState blockState = mutableBlockEntry.state;
                if (altEntry.matchesState(blockState)) {
                    list.add(mutableBlockEntry.toImmutablePos());
                }
            });
            obj = KotlinResultUtils.of(mineshaftTargetPlanner2.resolveItemsAlt(list));
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        List list2 = CollectionsKt.emptyList();
        return (List) (KotlinResultUtils.isFailure(obj) ? list2 : obj);
    }

    public static final CharSequence extractFossils(MineshaftTargetPlanner mineshaftTargetPlanner, Map map, MineshaftTourStop mineshaftTourStop) {
        return mineshaftTargetPlanner.resolveFossils(mineshaftTourStop) + (map.values().contains(mineshaftTourStop) ? " and its fossils" : "");
    }

    public static final CharSequence resolveText(MineshaftMobFact mineshaftMobFact) {
        return mineshaftMobFact.getText();
    }

    public static final void updateItems(List list, MineshaftTargetPlanner mineshaftTargetPlanner, Vec3 vec, boolean flag) {
        long nowNanos = System.nanoTime();
        for (MineshaftTargetPlanner.StateSnapshot stateSnapshot : ((Iterable<MineshaftTargetPlanner.StateSnapshot>)(list))) {
            if (mineshaftTargetPlanner.secondaryEnabled || System.nanoTime() - nowNanos > 50000000L) {
                break;
            }
            mineshaftTargetPlanner.concurrentLinkedQueue.add(mineshaftTargetPlanner.resolvePair(stateSnapshot, vec, flag));
        }
        mineshaftTargetPlanner.altEnabled = false;
    }

    public static final Thread resolveNebulaShaft(Runnable task) {
        Thread thread = new Thread(task, "Nebula shaft tour");
        thread.setDaemon(true);
        return thread;
    }

    public static final WeakHashMap getWeakHashMap() {
        return weakHashMap;
    }

    public MineshaftTargetPlanner(DefaultConstructorMarker defaultMarker) {
        this();
    }

    public static final void updateMineshaftTarget(MineshaftTargetPlanner mineshaftTargetPlanner) {
        mineshaftTargetPlanner.processClientLevel();
    }

    public static final void updateSecondaryEnabled(MineshaftTargetPlanner mineshaftTargetPlanner, boolean flag) {
        mineshaftTargetPlanner.secondaryEnabled = flag;
    }

    public static final class StateSnapshot {

        public final MineshaftTourStop entry;

        public final MineshaftTourStop secondaryEntry;

        public final int count;

        public StateSnapshot(MineshaftTourStop entry2, MineshaftTourStop secondaryEntry2, int count2) {
            this.entry = entry2;
            this.secondaryEntry = secondaryEntry2;
            this.count = count2;
        }

        public final MineshaftTourStop getEntry() {
            return this.entry;
        }

        public final MineshaftTourStop getSecondaryEntry() {
            return this.secondaryEntry;
        }

        public final int getCount() {
            return this.count;
        }
    }

    public static final class SecondaryStateSnapshot {

        public final MineshaftTourStop entry;

        public final List items;

        public boolean enabled;

        public SecondaryStateSnapshot(MineshaftTourStop entry2, List items2) {
            this.entry = entry2;
            this.items = items2;
        }

        public final MineshaftTourStop getEntry() {
            return this.entry;
        }

        public final List getItems() {
            return this.items;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final void setEnabled(boolean enabled2) {
            this.enabled = enabled2;
        }
    }

    public static final class Companion {

        public Companion() {
        }

        public final MineshaftTargetPlanner resolveMineshaftTarget(MineshaftRunState mineshaftRunState) {
            Map weakHashMap2 = MineshaftTargetPlanner.getWeakHashMap();
            Object obj = weakHashMap2.get(mineshaftRunState);
            Object item;
            if (obj == null) {
                MineshaftTargetPlanner mineshaftTargetPlanner = new MineshaftTargetPlanner(null);
                weakHashMap2.put(mineshaftRunState, mineshaftTargetPlanner);
                item = mineshaftTargetPlanner;
            } else {
                item = obj;
            }
            return (MineshaftTargetPlanner) item;
        }

        public final void setEntry(MineshaftRunState mineshaftRunState) {
            MineshaftTargetPlanner.updateMineshaftTarget(this.resolveMineshaftTarget(mineshaftRunState));
        }

        public final void pruneEntry(MineshaftRunState mineshaftRunState) {
            MineshaftTargetPlanner mineshaftTargetPlanner = (MineshaftTargetPlanner) MineshaftTargetPlanner.getWeakHashMap().remove(mineshaftRunState);
            if (mineshaftTargetPlanner != null) {
                MineshaftTargetPlanner.updateSecondaryEnabled(mineshaftTargetPlanner, true);
            }
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }
    }

}
