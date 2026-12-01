package zip.nebula.client.feature.mining.vein.solver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.core.OreNode;
public final class VeinMapIndex {


    public final MiningVeinGraph context;

    public final HashMap cacheMap;

    public final ArrayDeque queue;

    public long timestamp;

    public long timestampPrimary;

    public static final int COUNT = 8;

    public static final boolean matchesFunction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final void applyBlockPos(BlockPos pos) {
        BlockPos pos2 = pos.immutable();
        ArrayDeque queue2 = this.queue;
        this.timestamp++;
        queue2.addLast(TuplesKt.to(this.timestamp, pos2));
        if (this.queue.size() > 4096) {
            this.timestampPrimary = ((Number) ((Pair) this.queue.removeFirst()).getFirst()).longValue();
        }
        final kotlin.jvm.functions.Function1 captured1 = distanceHolder -> VeinMapIndex.matchesBlockPos(pos2, (VeinMapIndex.DistanceHolder) distanceHolder);
        this.cacheMap.values().removeIf(((java.util.function.Predicate) arg -> VeinMapIndex.matchesFunction(captured1, arg)));
    }

    public final VeinAnchorCluster computeVeinAnchorCluster(VeinCluster veinCluster, double doubleVal, double doubleVal2, Function2 block, Function2 block2) {
        int id = veinCluster.getId();
        Iterable nodes = veinCluster.getNodes();
        int nodeCount = veinCluster.getNodeCount();
        int idx = id;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodes, 10));
        for (Object item : nodes) {
            OreNode oreNode = (OreNode) item;
            list.add(oreNode.getBlockPos());
        }
        List list2 = (List) list;
        long timestamp2 = this.timestamp;
        return new VeinAnchorCluster(idx, nodeCount, list2, doubleVal, doubleVal2, block, block2, timestamp2);
    }

    public final boolean canHandleVeinAnchorCluster(VeinAnchorCluster veinAnchorCluster, List list) {
        boolean flag = false;
        Iterable veinCollection = this.context.getVeinCollection();
        Collection set = new HashSet();
        for (Object item : veinCollection) {
            VeinCluster veinCluster = (VeinCluster) item;
            set.add(veinCluster.getId());
        }
        HashSet set2 = (HashSet) set;
        this.cacheMap.keySet().retainAll(set2);
        Iterable veinCollection2 = this.context.getVeinCollection();
        Iterator it = veinCollection2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item2 = it.next();
                VeinCluster veinCluster2 = (VeinCluster) item2;
                if (veinCluster2.getId() != veinAnchorCluster.getCount()) {
                    continue;
                }
                obj = item2;
                break;
            }
        obj = (VeinCluster) obj;
        if ((VeinCluster) obj == null) {
            return false;
        } else {
            VeinCluster veinCluster3 = (VeinCluster) obj;
            if (veinCluster3.getNodeCount() == veinAnchorCluster.getCountPrimary() && veinAnchorCluster.getTimestamp() >= this.timestampPrimary) {
                Iterable queue2 = this.queue;
                boolean matched;
                if (queue2 instanceof Collection && ((Collection) queue2).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it2 = queue2.iterator();
                    matched = false;
                    while (it2.hasNext()) {
                        label73: {
                            Object item3 = it2.next();
                            Pair pair = (Pair) item3;
                            long val = ((Number) pair.component1()).longValue();
                            BlockPos pos = (BlockPos) pair.component2();
                            if (val > veinAnchorCluster.getTimestamp()) {
                                Iterable iterable = list;
                                boolean matched2;
                                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                    matched2 = false;
                                } else {
                                    Iterator it3 = iterable.iterator();
                                    matched2 = false;
                                    while (it3.hasNext()) {
                                        Object item4 = it3.next();
                                        MiningSite miningSite = (MiningSite) item4;
                                        if (miningSite.isNearSite(pos)) {
                                            matched2 = true;
                                            break;
                                        }
                                    }
                                }
                                if (matched2) {
                                    flag = true;
                                    break label73;
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    return false;
                } else {
                    this.cacheMap.put(veinAnchorCluster.getCount(), new VeinMapIndex.DistanceHolder(veinAnchorCluster.getCountPrimary(), veinAnchorCluster.getDistance(), veinAnchorCluster.getDistancePrimary(), list));
                    return true;
                }
            } else {
                return false;
            }
        }
    }

    public final List resolveItemsForContext(VeinCluster veinCluster, double doubleVal, double doubleVal2) {
        VeinMapIndex.DistanceHolder distanceHolder = (VeinMapIndex.DistanceHolder) this.cacheMap.get(veinCluster.getId());
        if (distanceHolder == null) {
            return null;
        } else {
            VeinMapIndex.DistanceHolder distanceHolder2 = distanceHolder;
            List items = distanceHolder2.getItems();
            return distanceHolder2.getCount() == veinCluster.getNodeCount() && distanceHolder2.getDistance() == doubleVal && distanceHolder2.getDistancePrimary() == doubleVal2 ? items : null;
        }
    }

    public static final boolean matchesBlockPos(BlockPos pos, VeinMapIndex.DistanceHolder distanceHolder) {
        Iterable items = distanceHolder.getItems();
        boolean flag;
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            flag = false;
        } else {
            Iterator it = items.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                MiningSite miningSite = (MiningSite) obj;
                if (miningSite.isNearSite(pos)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public final void resetState() {
        this.cacheMap.clear();
        this.queue.clear();
        this.timestampPrimary = this.timestamp;
    }

    public VeinMapIndex(MiningVeinGraph context2) {
        this.context = context2;
        this.cacheMap = new HashMap();
        this.queue = new ArrayDeque();
    }


    public static final class DistanceHolder {

        public final int count;

        public final double distance;

        public final double distancePrimary;

        public final List items;

        public DistanceHolder(int count2, double distance2, double distancePrimary2, List items2) {
            this.count = count2;
            this.distance = distance2;
            this.distancePrimary = distancePrimary2;
            this.items = items2;
        }

        public final int getCount() {
            return this.count;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final double getDistancePrimary() {
            return this.distancePrimary;
        }

        public final List getItems() {
            return this.items;
        }
    }
}
