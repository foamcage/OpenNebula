package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.core.OreNode;
public final class VeinAnchorPlanner {

    public static final VeinAnchorPlanner.Companion COMPANION = new VeinAnchorPlanner.Companion(null);

    public final MiningVeinGraph context;

    public final VeinMapIndex veinMapIndex;

    public static final int COUNT = VeinMapIndex.COUNT | MiningVeinGraph.COMPOSE_STABILITY;

    private double resolveDistanceForVec(Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3) {
        return Math.hypot(doubleVal - vec.x, doubleVal3 - vec.z) * 1.3 + 4.0 * Math.abs(doubleVal2 - vec.y);
    }

    public static final VeinAnchorPlanner.ItemsHolderPrimary computeItemsHolderPrimary(VeinAnchorPlanner veinAnchorPlanner, VeinAnchorPlanner.VecHolder vecHolder) {
        return veinAnchorPlanner.computeItemsHolderPrimary(vecHolder);
    }

    private double resolveDistanceForVec(Vec3 vec, Vec3 vec2) {
        return this.resolveDistanceForVec(vec, vec2.x, vec2.y, vec2.z);
    }

    private VeinAnchorPlanner.ItemsHolderPrimary computeItemsHolderPrimary(VeinAnchorPlanner.VecHolder vecHolder) {
        if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
            Iterable veinCollection = this.context.getVeinCollection();
            Collection list = new ArrayList();
            for (Object item : veinCollection) {
                VeinCluster veinCluster = (VeinCluster) item;
                if (veinCluster.hasNoUnknownNodes()) {
                    list.add(item);
                }
            }
            veinCollection = (List) list;
            veinCollection = CollectionsKt.take(CollectionsKt.sortedWith(veinCollection, ((java.util.Comparator) (first, second) -> VeinAnchorPlanner.compareEntryComparatorPrimaryEntries(this, vecHolder, first, second))), 32);
            list = new ArrayList();
            for (Object item2 : veinCollection) {
                VeinCluster veinCluster2 = (VeinCluster) item2;
                Iterable nodes = veinCluster2.getNodes();
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodes, 10));
                for (Object item3 : nodes) {
                    OreNode oreNode = (OreNode) item3;
                    list2.add(oreNode.getBlockPos());
                }
                Iterable iterable = (List) list2;
                CollectionsKt.addAll(list, iterable);
            }
            List list3 = (List) list;
            vecHolder.getFunctionAlt().invoke(list3);
            Iterable veinCollection2 = this.context.getVeinCollection();
            Collection list4 = new ArrayList();
            for (Object item4 : veinCollection2) {
                boolean matched;
                label100: {
                    VeinCluster veinCluster3 = (VeinCluster) item4;
                    if (veinCluster3.hasNoUnknownNodes()) {
                        Iterable nodes2 = veinCluster3.getNodes();
                        if (nodes2 instanceof Collection && ((Collection) nodes2).isEmpty()) {
                            matched = false;
                        } else {
                            Iterator it = nodes2.iterator();
                            matched = false;
                            while (it.hasNext()) {
                                Object obj = it.next();
                                OreNode oreNode2 = (OreNode) obj;
                                if (oreNode2.getState() == VeinBlockState.LIVE && (Boolean) vecHolder.getFunction().invoke(oreNode2.getBlockPos(), WorldUtils.getBlockStateOrCached(oreNode2.getBlockPos()))) {
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            matched = true;
                            break label100;
                        }
                    }
                    matched = false;
                }
                if (matched) {
                    list4.add(item4);
                }
            }
            Iterable iterable2 = (List) list4;
            List list5 = CollectionsKt.take(CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (first, second) -> VeinAnchorPlanner.compareEntryEntries(this, vecHolder, first, second))), 16);
            ArrayList list6 = new ArrayList();
            ArrayList list7 = new ArrayList();
            for (VeinCluster veinCluster4 : ((Iterable<VeinCluster>)(list5))) {
                List list8 = this.veinMapIndex.resolveItemsForContext(veinCluster4, vecHolder.getDistance(), vecHolder.getDistancePrimary());
                if (list8 != null) {
                    CollectionsKt.addAll(list6, list8);
                } else {
                    list7.add(this.veinMapIndex.computeVeinAnchorCluster(veinCluster4, vecHolder.getDistance(), vecHolder.getDistancePrimary(), vecHolder.getFunction(), vecHolder.getFunctionPrimary()));
                }
            }
            List list9 = list6;
            List list10 = list7;
            Iterable iterable3 = list5;
            List list11 = list10;
            List list12 = list9;
            Collection list13 = new ArrayList();
            for (Object item5 : iterable3) {
                VeinCluster veinCluster5 = (VeinCluster) item5;
                Iterable nodes3 = veinCluster5.getNodes();
                Collection list14 = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodes3, 10));
                for (Object item6 : nodes3) {
                    OreNode oreNode3 = (OreNode) item6;
                    list14.add(oreNode3.getBlockPos());
                }
                Iterable iterable4 = (List) list14;
                CollectionsKt.addAll(list13, iterable4);
            }
            List list15 = (List) list13;
            return new VeinAnchorPlanner.ItemsHolderPrimary(list12, list11, list15);
        } else {
            return null;
        }
    }

    public static final Object executeAsync(VeinAnchorPlanner veinAnchorPlanner, VeinAnchorPlanner.VecHolder vecHolder, Continuation continuation) {
        return veinAnchorPlanner.executeAsync(vecHolder, continuation);
    }

    private Pair resolvePairForVecHolder(VeinAnchorPlanner.VecHolder vecHolder, VeinAnchorPlanner.ItemsHolderPrimary itemsHolderPrimary, List list) {
        if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
            for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
                VeinAnchorCluster veinAnchorCluster = (VeinAnchorCluster) pair.component1();
                List list2 = (List) pair.component2();
                this.veinMapIndex.canHandleVeinAnchorCluster(veinAnchorCluster, list2);
            }
            vecHolder.getFunctionAlt().invoke(itemsHolderPrimary.getItemsSecondary());
            Object items = itemsHolderPrimary.getItems();
            Iterable iterable = list;
            Collection collection = ((Collection) items);
            boolean flag = false;
            Collection list3 = new ArrayList();
            int idx = 0;
            for (Object item : iterable) {
                Pair pair2 = (Pair) item;
                Iterable second = (Iterable) pair2.getSecond();
                CollectionsKt.addAll(list3, second);
            }
            iterable = CollectionsKt.plus(collection, (List) list3);
            flag = false;
            list3 = new ArrayList();
            idx = 0;
            for (Object item2 : iterable) {
                MiningSite miningSite = (MiningSite) item2;
                if (miningSite.getAnchors().size() >= 3 && !(Boolean) vecHolder.getFunctionFallback().invoke(miningSite)) {
                    list3.add(item2);
                }
            }
            List list4 = (List) list3;
            Integer index = vecHolder.getIndex();
            if (index != null) {
                int index2 = index.intValue();
                BlockPos pos = BlockPos.containing(vecHolder.getVec().x, vecHolder.getVec().y - 0.01, vecHolder.getVec().z);
                Iterable iterable2 = list4;
                Iterator it = iterable2.iterator();
                items = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    MiningSite miningSite2 = (MiningSite) obj;
                    Iterable anchors = miningSite2.getAnchors();
                    boolean matched;
                    if (anchors instanceof Collection && ((Collection) anchors).isEmpty()) {
                        matched = false;
                    } else {
                        Iterator it2 = anchors.iterator();
                        matched = false;
                        while (it2.hasNext()) {
                            Object item4 = it2.next();
                            VeinStandSpot veinStandSpot = (VeinStandSpot) item4;
                            if (Objects.equals(veinStandSpot.getBlockPos(), pos)) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    if (matched) {
                        items = obj;
                        break;
                    }
                }
                Object miningSite3 = (items);
                if (miningSite3 != null) {
                    List list5 = (List) vecHolder.getFunctionSecondary().invoke(((MiningSite) miningSite3), false);
                    if (list5.size() >= index2) {
                        return TuplesKt.to(new VeinAnchorPlanner.Contract.DataHolderHolder(new VeinAnchorPlanner.DataHolder(((MiningSite) miningSite3), list5, ((MiningSite) miningSite3).selectTopAnchors(list5), 0.0)), null);
                    }
                }
            }
            VeinAnchorPlanner.LabelHolder[] labelHolders = new VeinAnchorPlanner.LabelHolder[] { new VeinAnchorPlanner.LabelHolder(COMPANION.resolveCountForDistance(vecHolder.getDistanceSecondary()), false, null), new VeinAnchorPlanner.LabelHolder(1, false, "one anchor"), new VeinAnchorPlanner.LabelHolder(1, true, "leftovers") };
            List list6 = CollectionsKt.listOf(labelHolders);
            for (VeinAnchorPlanner.LabelHolder labelHolder : ((Iterable<VeinAnchorPlanner.LabelHolder>)(list6))) {
                int index3 = 0;
                idx = 0;
                Iterable iterable3 = list4;
                Collection list7 = new ArrayList();
                for (Object item3 : iterable3) {
                    MiningSite miningSite4 = (MiningSite) item3;
                    List list8 = (List) vecHolder.getFunctionSecondary().invoke(miningSite4, labelHolder.isEnabled());
                    List list9 = miningSite4.selectTopAnchors(list8);
                    VeinAnchorPlanner.DataHolder dataHolder;
                    if (list9.isEmpty()) {
                        dataHolder = null;
                    } else if (list8.size() < labelHolder.getCount()) {
                        Object item5 = null;
                        index3++;
                        dataHolder = (VeinAnchorPlanner.DataHolder) item5;
                    } else if (labelHolder == CollectionsKt.first(list6) && (Boolean) vecHolder.getFunctionExtra().invoke(miningSite4)) {
                        Object item6 = null;
                        idx++;
                        dataHolder = (VeinAnchorPlanner.DataHolder) item6;
                    } else {
                        dataHolder = new VeinAnchorPlanner.DataHolder(miningSite4, list8, list9, this.resolveDistanceForVec(vecHolder.getVec(), ((VeinStandSpot) CollectionsKt.first(list9)).getVec()));
                    }
                    if (dataHolder != null) {
                        VeinAnchorPlanner.DataHolder dataHolder2 = dataHolder;
                        list7.add(dataHolder2);
                    }
                }
                iterable3 = (List) list7;
                List list10 = CollectionsKt.take(CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         VeinAnchorPlanner.DataHolder cmpDataHolder = (VeinAnchorPlanner.DataHolder)_cmpA1;
         Comparable cmpDistance = cmpDataHolder.getDistance();
         cmpDataHolder = (VeinAnchorPlanner.DataHolder)_cmpB1;
         Comparable cmpComparable = cmpDistance;
         return ComparisonsKt.compareValues(cmpComparable, cmpDataHolder.getDistance());
      })), 10);
                if (!list10.isEmpty()) {
                    return TuplesKt.to(null, new VeinAnchorPlanner.ItemsHolder(list10, labelHolder, index3, idx));
                }
            }
            BlockPos pos2 = (BlockPos) vecHolder.getFunctionNext().invoke();
            if (pos2 != null) {
                return TuplesKt.to(new VeinAnchorPlanner.Contract.BlockPosHolder(pos2), null);
            } else {
                Iterable veinCollection = this.context.getVeinCollection();
                boolean matched2;
                if (veinCollection instanceof Collection && ((Collection) veinCollection).isEmpty()) {
                    matched2 = true;
                } else {
                    Iterator it3 = veinCollection.iterator();
                    matched2 = true;
                    while (it3.hasNext()) {
                        Object item7 = it3.next();
                        VeinCluster veinCluster = (VeinCluster) item7;
                        Iterable nodes = veinCluster.getNodes();
                        boolean matched3;
                        if (nodes instanceof Collection && ((Collection) nodes).isEmpty()) {
                            matched3 = false;
                        } else {
                            Iterator it4 = nodes.iterator();
                            matched3 = false;
                            while (it4.hasNext()) {
                                Object item8 = it4.next();
                                OreNode oreNode = (OreNode) item8;
                                if (oreNode.getState() == VeinBlockState.LIVE && (Boolean) vecHolder.getFunction().invoke(oreNode.getBlockPos(), WorldUtils.getBlockStateOrCached(oreNode.getBlockPos()))) {
                                    matched3 = true;
                                    break;
                                }
                            }
                        }
                        if (matched3) {
                            matched2 = false;
                            break;
                        }
                    }
                }
                flag = matched2;
                return TuplesKt.to(new VeinAnchorPlanner.Contract.EnabledHolder(flag), null);
            }
        } else {
            return TuplesKt.to(new VeinAnchorPlanner.Contract.EnabledHolder(false), null);
        }
    }

    public static final double computeDistance(VeinAnchorPlanner veinAnchorPlanner, Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3) {
        return veinAnchorPlanner.resolveDistanceForVec(vec, doubleVal, doubleVal2, doubleVal3);
    }

    public VeinAnchorPlanner(MiningVeinGraph context2, VeinMapIndex veinMapIndex2) {
        this.context = context2;
        this.veinMapIndex = veinMapIndex2;
    }

    public final Job resolveActiveJobForVecHolder(VeinAnchorPlanner.VecHolder vecHolder, Function1 callback) {
        return CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new VeinAnchorPlanner.VecHolderTask(this, vecHolder, callback, null));
    }

    private Object executeAsync(VeinAnchorPlanner.VecHolder vecHolder, Continuation continuation) {
        VeinAnchorPlanner.AsyncTask asyncTask;
        label165: {
            if (continuation instanceof VeinAnchorPlanner.AsyncTask) {
                asyncTask = (VeinAnchorPlanner.AsyncTask) continuation;
                if ((asyncTask.coroutineLabelPrimary & -2147483648) != 0) {
                    asyncTask.coroutineLabelPrimary -= Integer.MIN_VALUE;
                    break label165;
                }
            }
            asyncTask = new VeinAnchorPlanner.AsyncTask(this, continuation);
        }
        Object obj;
        long val;
        VeinAnchorPlanner.ItemsHolderPrimary itemsHolderPrimary;
        List list;
        Object item5;
        label169: {
            Object result = asyncTask.result;
            obj = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(asyncTask.coroutineLabelPrimary) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    val = System.nanoTime();
                    boolean flag = false;
                    CompletableDeferred completableDeferred = KotlinReflectBridge.CompletableDeferredKt_CompletableDeferred$default(null, 1, null);
                    NebulaRuntime.processCompletionCallbackPrimary(new VeinAnchorPlanner.CompletableDeferredHolderSecondary(completableDeferred, this, vecHolder));
                    asyncTask.coroutineSlot = vecHolder;
                    asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(completableDeferred);
                    asyncTask.timestamp = val;
                    asyncTask.coroutineLabelPrimary = 1;
                    item5 = completableDeferred.await(asyncTask);
                    if (item5 == obj) {
                        return obj;
                    }
                    break;
                case 1:
                    boolean matched = false;
                    val = asyncTask.timestamp;
                    CompletableDeferred coroutineSlotPrimary = (CompletableDeferred) asyncTask.coroutineSlotPrimary;
                    vecHolder = (VeinAnchorPlanner.VecHolder) asyncTask.coroutineSlot;
                    ResultKt.throwOnFailure(result);
                    item5 = result;
                    break;
                case 2:
                    boolean matched2 = false;
                    val = asyncTask.timestamp;
                    CompletableDeferred coroutineSlotFallback = (CompletableDeferred) asyncTask.coroutineSlotFallback;
                    list = (List) asyncTask.coroutineSlotSecondary;
                    itemsHolderPrimary = (VeinAnchorPlanner.ItemsHolderPrimary) asyncTask.coroutineSlotPrimary;
                    vecHolder = (VeinAnchorPlanner.VecHolder) asyncTask.coroutineSlot;
                    ResultKt.throwOnFailure(result);
                    item5 = (PathPoint) result;
                    break label169;
                case 3:
                    boolean matched3 = false;
                    boolean matched4 = false;
                    int coroutineLabel = asyncTask.coroutineLabel;
                    val = asyncTask.timestamp;
                    List coroutineSlotPending = (List) asyncTask.coroutineSlotPending;
                    CompletableDeferred coroutineSlotCached = (CompletableDeferred) asyncTask.coroutineSlotCached;
                    VeinAnchorPlanner.AsyncTask coroutineSlotActive = (VeinAnchorPlanner.AsyncTask) asyncTask.coroutineSlotActive;
                    List coroutineSlotAlt = (List) asyncTask.coroutineSlotAlt;
                    WalkPath coroutineSlotNext = (WalkPath) asyncTask.coroutineSlotNext;
                    ObjectRef coroutineSlotAux = (ObjectRef) asyncTask.coroutineSlotAux;
                    VeinAnchorPlanner.ItemsHolder coroutineSlotExtra = (VeinAnchorPlanner.ItemsHolder) asyncTask.coroutineSlotExtra;
                    VeinAnchorPlanner.Contract coroutineSlotFallback2 = (VeinAnchorPlanner.Contract) asyncTask.coroutineSlotFallback;
                    list = (List) asyncTask.coroutineSlotSecondary;
                    itemsHolderPrimary = (VeinAnchorPlanner.ItemsHolderPrimary) asyncTask.coroutineSlotPrimary;
                    vecHolder = (VeinAnchorPlanner.VecHolder) asyncTask.coroutineSlot;
                    ResultKt.throwOnFailure(result);
                    return VeinAnchorPlanner.Contract.AgainEntry.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            item5 = (VeinAnchorPlanner.ItemsHolderPrimary) item5;
            if ((VeinAnchorPlanner.ItemsHolderPrimary) item5 == null) {
                return new VeinAnchorPlanner.Contract.EnabledHolder(false);
            }
            itemsHolderPrimary = (VeinAnchorPlanner.ItemsHolderPrimary) item5;
            Iterable itemsPrimary = itemsHolderPrimary.getItemsPrimary();
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(itemsPrimary, 10));
            for (Object item : itemsPrimary) {
                VeinAnchorCluster veinAnchorCluster = (VeinAnchorCluster) item;
                list2.add(TuplesKt.to(veinAnchorCluster, veinAnchorCluster.getItems()));
            }
            list = (List) list2;
            CompletableDeferred completableDeferred2 = KotlinReflectBridge.CompletableDeferredKt_CompletableDeferred$default(null, 1, null);
            NebulaRuntime.processCompletionCallbackPrimary(new VeinAnchorPlanner.CompletableDeferredHolderPrimary(completableDeferred2, this, vecHolder, itemsHolderPrimary, list));
            asyncTask.coroutineSlot = vecHolder;
            asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(itemsHolderPrimary);
            asyncTask.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(list);
            asyncTask.coroutineSlotFallback = SpillingKt.nullOutSpilledVariable(completableDeferred2);
            asyncTask.timestamp = val;
            asyncTask.coroutineLabelPrimary = 2;
            item5 = (PathPoint) completableDeferred2.await(asyncTask);
            if (item5 == obj) {
                return obj;
            }
        }
        Pair pair = (Pair) item5;
        VeinAnchorPlanner.Contract contract = (VeinAnchorPlanner.Contract) pair.component1();
        VeinAnchorPlanner.ItemsHolder itemsHolder = (VeinAnchorPlanner.ItemsHolder) pair.component2();
        if (contract != null) {
            return contract;
        } else {
            ObjectRef objectRef = new ObjectRef();
            objectRef.element = itemsHolder.getItems();
            byte sizeDp = 2;
            for (int i = 0; i < sizeDp; i++) {
                Iterable element = (Iterable) objectRef.element;
                Collection list3 = new ArrayList();
                for (Object item2 : element) {
                    VeinAnchorPlanner.DataHolder dataHolder = (VeinAnchorPlanner.DataHolder) item2;
                    Iterable itemsPrimary2 = dataHolder.getItemsPrimary();
                    Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(itemsPrimary2, 10));
                    for (Object item3 : itemsPrimary2) {
                        VeinStandSpot veinStandSpot = (VeinStandSpot) item3;
                        list4.add(TuplesKt.to(dataHolder, veinStandSpot));
                    }
                    Iterable iterable = (List) list4;
                    CollectionsKt.addAll(list3, iterable);
                }
                List list5 = (List) list3;
                item5 = PathfindingEngine.INSTANCE;
                Vec3 vecPrimary = vecHolder.getVecPrimary();
                Iterable iterable2 = list5;
                Vec3 vec = vecPrimary;
                PathfindingEngine pathfindingEngine = (PathfindingEngine) item5;
                Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item4 : iterable2) {
                    Pair pair2 = (Pair) item4;
                    list6.add(((VeinStandSpot) pair2.getSecond()).getVec());
                }
                List list7 = (List) list6;
                WalkPath walkPath = PathfindingEngine.resolveWalkPath(pathfindingEngine, vec, list7, vecHolder.getRatio(), 200000, vecHolder.isEnabled(), false, 32, null);
                if (walkPath.getStop() == PathSearchStatus.NOT_READY) {
                    return VeinAnchorPlanner.Contract.WaitEntry.INSTANCE;
                }
                if (walkPath.isEnabled()) {
                    label112: {
                        item5 = (PathPoint) CollectionsKt.lastOrNull(walkPath.getNodes());
                        if (item5 != null) {
                            item5 = ((PathPoint)(item5)).getFeet();
                            if (item5 != null) {
                                break label112;
                            }
                        }
                        item5 = (PathPoint) CollectionsKt.lastOrNull(walkPath.getRaw());
                        item5 = item5 != null ? ((PathPoint)(item5)).getFeet() : vecHolder.getVecPrimary();
                    }
                    Vec3 vec2 = (Vec3) item5;
                    Iterable iterable3 = list5;
                    Iterator it = iterable3.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object item6 = it.next();
                    if (!it.hasNext()) {
                        item5 = (PathPoint) item6;
                    } else {
                        Pair pair3 = (Pair) item6;
                        double distSq = ((VeinStandSpot) pair3.getSecond()).getVec().distanceToSqr(vec2);
                        do {
                            Object item7 = it.next();
                            Pair pair4 = (Pair) item7;
                            double distSq2 = ((VeinStandSpot) pair4.getSecond()).getVec().distanceToSqr(vec2);
                            if (Double.compare(distSq, distSq2) > 0) {
                                item6 = item7;
                                distSq = distSq2;
                            }
                        } while (it.hasNext());
                        item5 = (PathPoint) item6;
                    }
                    Pair pair5 = (Pair) item5;
                    VeinAnchorPlanner.DataHolder dataHolder2 = (VeinAnchorPlanner.DataHolder) pair5.component1();
                    VeinStandSpot veinStandSpot2 = (VeinStandSpot) pair5.component2();
                    Float amount = (Float) CollectionsKt.lastOrNull(walkPath.getTimes());
                    return new VeinAnchorPlanner.Contract.DataHolderHolderPrimary(dataHolder2, veinStandSpot2, (double) (amount != null ? amount : walkPath.getCost()), (List) objectRef.element, itemsHolder.getCount(), itemsHolder.getCountPrimary(), itemsHolder.getLabelHolder(), val);
                }
                if (walkPath.getStop() != PathSearchStatus.BUDGET || i > 0) {
                    List element2 = (List) objectRef.element;
                    CompletableDeferred completableDeferred3 = KotlinReflectBridge.CompletableDeferredKt_CompletableDeferred$default(null, 1, null);
                    NebulaRuntime.processCompletionCallbackPrimary(new VeinAnchorPlanner.CompletableDeferredHolder(completableDeferred3, vecHolder, element2));
                    asyncTask.coroutineSlot = SpillingKt.nullOutSpilledVariable(vecHolder);
                    asyncTask.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(itemsHolderPrimary);
                    asyncTask.coroutineSlotSecondary = SpillingKt.nullOutSpilledVariable(list);
                    asyncTask.coroutineSlotFallback = SpillingKt.nullOutSpilledVariable(contract);
                    asyncTask.coroutineSlotExtra = SpillingKt.nullOutSpilledVariable(itemsHolder);
                    asyncTask.coroutineSlotAux = SpillingKt.nullOutSpilledVariable(objectRef);
                    asyncTask.coroutineSlotNext = SpillingKt.nullOutSpilledVariable(walkPath);
                    asyncTask.coroutineSlotAlt = SpillingKt.nullOutSpilledVariable(element2);
                    asyncTask.coroutineSlotActive = SpillingKt.nullOutSpilledVariable(asyncTask);
                    asyncTask.coroutineSlotCached = SpillingKt.nullOutSpilledVariable(completableDeferred3);
                    asyncTask.coroutineSlotPending = SpillingKt.nullOutSpilledVariable(list5);
                    asyncTask.timestamp = val;
                    asyncTask.coroutineLabel = i;
                    asyncTask.coroutineLabelPrimary = 3;
                    if (completableDeferred3.await(asyncTask) == obj) {
                        return obj;
                    }
                    return VeinAnchorPlanner.Contract.AgainEntry.INSTANCE;
                }
                objectRef.element = CollectionsKt.take((Iterable) objectRef.element, 5);
            }
            return VeinAnchorPlanner.Contract.AgainEntry.INSTANCE;
        }
    }

    public static final Pair computePair(VeinAnchorPlanner veinAnchorPlanner, VeinAnchorPlanner.VecHolder vecHolder, VeinAnchorPlanner.ItemsHolderPrimary itemsHolderPrimary, List list) {
        return veinAnchorPlanner.resolvePairForVecHolder(vecHolder, itemsHolderPrimary, list);
    }

    public static final class VecHolder {

        public final Vec3 vec;

        public final Vec3 vecPrimary;

        public final double distance;

        public final double distancePrimary;

        public final float ratio;

        public final boolean enabled;

        public final Function2 function;

        public final Function2 functionPrimary;

        public final Integer index;

        public final double distanceSecondary;

        public final Function2 functionSecondary;

        public final Function1 functionFallback;

        public final Function1 functionExtra;

        public final Function1 functionAux;

        public final Function0 functionNext;

        public final Function1 functionAlt;


        public VecHolder(Vec3 vec2, Vec3 vecPrimary2, double distance2, double distancePrimary2, float ratio2, boolean enabled2, Function2 function2, Function2 functionPrimary2, Integer index2, double distanceSecondary2, Function2 functionSecondary2, Function1 functionFallback2, Function1 functionExtra2, Function1 functionAux2, Function0 functionNext2, Function1 functionAlt2) {
            this.vec = vec2;
            this.vecPrimary = vecPrimary2;
            this.distance = distance2;
            this.distancePrimary = distancePrimary2;
            this.ratio = ratio2;
            this.enabled = enabled2;
            this.function = function2;
            this.functionPrimary = functionPrimary2;
            this.index = index2;
            this.distanceSecondary = distanceSecondary2;
            this.functionSecondary = functionSecondary2;
            this.functionFallback = functionFallback2;
            this.functionExtra = functionExtra2;
            this.functionAux = functionAux2;
            this.functionNext = functionNext2;
            this.functionAlt = functionAlt2;
        }

        public final Vec3 getVec() {
            return this.vec;
        }

        public final Vec3 getVecPrimary() {
            return this.vecPrimary;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final double getDistancePrimary() {
            return this.distancePrimary;
        }

        public final float getRatio() {
            return this.ratio;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final Function2 getFunction() {
            return this.function;
        }

        public final Function2 getFunctionPrimary() {
            return this.functionPrimary;
        }

        public final Integer getIndex() {
            return this.index;
        }

        public final double getDistanceSecondary() {
            return this.distanceSecondary;
        }

        public final Function2 getFunctionSecondary() {
            return this.functionSecondary;
        }

        public final Function1 getFunctionFallback() {
            return this.functionFallback;
        }

        public final Function1 getFunctionExtra() {
            return this.functionExtra;
        }

        public final Function1 getFunctionAux() {
            return this.functionAux;
        }

        public final Function0 getFunctionNext() {
            return this.functionNext;
        }

        public final Function1 getFunctionAlt() {
            return this.functionAlt;
        }
    }

    public static final class ItemsHolder {

        public final List items;

        public final VeinAnchorPlanner.LabelHolder labelHolder;

        public final int count;

        public final int countPrimary;

        public ItemsHolder(List items2, VeinAnchorPlanner.LabelHolder labelHolder2, int count2, int countPrimary2) {
            this.items = items2;
            this.labelHolder = labelHolder2;
            this.count = count2;
            this.countPrimary = countPrimary2;
        }

        public final List getItems() {
            return this.items;
        }

        public final VeinAnchorPlanner.LabelHolder getLabelHolder() {
            return this.labelHolder;
        }

        public final int getCount() {
            return this.count;
        }

        public final int getCountPrimary() {
            return this.countPrimary;
        }
    }

    public static final class CompletableDeferredHolder implements Runnable {

        public final CompletableDeferred completableDeferred;

        public final VeinAnchorPlanner.VecHolder vecHolder;

        public final List items;

        public CompletableDeferredHolder(CompletableDeferred completableDeferred2, VeinAnchorPlanner.VecHolder vecHolder2, List items2) {
            this.completableDeferred = completableDeferred2;
            this.vecHolder = vecHolder2;
            this.items = items2;
        }

        @Override
        public final void run() {
            CompletableDeferred completableDeferred2 = this.completableDeferred;
            Function1 functionAux = this.vecHolder.getFunctionAux();
            Iterable items2 = this.items;
            Function1 callback = functionAux;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
            for (Object item : items2) {
                VeinAnchorPlanner.DataHolder dataHolder = (VeinAnchorPlanner.DataHolder) item;
                list.add(dataHolder.getContext());
            }
            callback.invoke((List) list);
            completableDeferred2.complete(Unit.INSTANCE);
        }
    }

    public interface Contract {

        public static final class AgainEntry implements VeinAnchorPlanner.Contract {

            public static final VeinAnchorPlanner.Contract.AgainEntry INSTANCE = new VeinAnchorPlanner.Contract.AgainEntry();

            @Override
            public String toString() {
                return "Again";
            }

            @Override
            public int hashCode() {
                return -224123579;
            }

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof VeinAnchorPlanner.Contract.AgainEntry);
            }
        }

        public static final class DataHolderHolder implements VeinAnchorPlanner.Contract {

            public final VeinAnchorPlanner.DataHolder dataHolder;

            @JvmField
            public static final int COUNT = MiningSite.STABLE_MASK;

            public DataHolderHolder(VeinAnchorPlanner.DataHolder dataHolder2) {
                this.dataHolder = dataHolder2;
            }

            public final VeinAnchorPlanner.DataHolder getDataHolder() {
                return this.dataHolder;
            }
        }

        public static final class EnabledHolder implements VeinAnchorPlanner.Contract {

            public final boolean enabled;

            public EnabledHolder(boolean enabled2) {
                this.enabled = enabled2;
            }

            public final boolean isEnabled() {
                return this.enabled;
            }
        }

        public static final class BlockPosHolder implements VeinAnchorPlanner.Contract {

            public final BlockPos blockPos;


            public BlockPosHolder(BlockPos blockPos2) {
                this.blockPos = blockPos2;
            }

            public final BlockPos getBlockPos() {
                return this.blockPos;
            }
        }

        public static final class WaitEntry implements VeinAnchorPlanner.Contract {

            public static final VeinAnchorPlanner.Contract.WaitEntry INSTANCE = new VeinAnchorPlanner.Contract.WaitEntry();

            @Override
            public String toString() {
                return "Wait";
            }

            @Override
            public int hashCode() {
                return 1517440752;
            }

            @Override
            public boolean equals(Object other) {
                return (this == other) || (other instanceof VeinAnchorPlanner.Contract.WaitEntry);
            }
        }

        public static final class DataHolderHolderPrimary implements VeinAnchorPlanner.Contract {

            public final VeinAnchorPlanner.DataHolder dataHolder;

            public final VeinStandSpot veinStandSpot;

            public final double distance;

            public final List items;

            public final int count;

            public final int countPrimary;

            public final VeinAnchorPlanner.LabelHolder labelHolder;

            public final long timestamp;

            @JvmField
            public static final int COUNT = VeinStandSpot.COMPOSE_STABILITY | MiningSite.STABLE_MASK;

            public DataHolderHolderPrimary(VeinAnchorPlanner.DataHolder dataHolder2, VeinStandSpot veinStandSpot2, double distance2, List items2, int count2, int countPrimary2, VeinAnchorPlanner.LabelHolder labelHolder2, long timestamp2) {
                this.dataHolder = dataHolder2;
                this.veinStandSpot = veinStandSpot2;
                this.distance = distance2;
                this.items = items2;
                this.count = count2;
                this.countPrimary = countPrimary2;
                this.labelHolder = labelHolder2;
                this.timestamp = timestamp2;
            }

            public final VeinAnchorPlanner.DataHolder getDataHolder() {
                return this.dataHolder;
            }

            public final VeinStandSpot getVeinStandSpot() {
                return this.veinStandSpot;
            }

            public final double getDistance() {
                return this.distance;
            }

            public final List getItems() {
                return this.items;
            }

            public final int getCount() {
                return this.count;
            }

            public final int getCountPrimary() {
                return this.countPrimary;
            }

            public final VeinAnchorPlanner.LabelHolder getLabelHolder() {
                return this.labelHolder;
            }

            public final long getTimestamp() {
                return this.timestamp;
            }
        }
    }

    public static final class DataHolder {

        public final MiningSite context;

        public final List items;

        public final List itemsPrimary;

        public final double distance;

        @JvmField
        public static final int COUNT = MiningSite.STABLE_MASK;

        public DataHolder(MiningSite context2, List items2, List itemsPrimary2, double distance2) {
            this.context = context2;
            this.items = items2;
            this.itemsPrimary = itemsPrimary2;
            this.distance = distance2;
        }

        public final MiningSite getContext() {
            return this.context;
        }

        public final List getItems() {
            return this.items;
        }

        public final List getItemsPrimary() {
            return this.itemsPrimary;
        }

        public final double getDistance() {
            return this.distance;
        }
    }

    public static final class LabelHolder {

        public final int count;

        public final boolean enabled;

        public final String label;

        public LabelHolder(int count2, boolean enabled2, String label2) {
            this.count = count2;
            this.enabled = enabled2;
            this.label = label2;
        }

        public final int getCount() {
            return this.count;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final String getLabel() {
            return this.label;
        }
    }

    public static final class ItemsHolderPrimary {

        public final List items;

        public final List itemsPrimary;

        public final List itemsSecondary;

        public ItemsHolderPrimary(List items2, List itemsPrimary2, List itemsSecondary2) {
            this.items = items2;
            this.itemsPrimary = itemsPrimary2;
            this.itemsSecondary = itemsSecondary2;
        }

        public final List getItems() {
            return this.items;
        }

        public final List getItemsPrimary() {
            return this.itemsPrimary;
        }

        public final List getItemsSecondary() {
            return this.itemsSecondary;
        }
    }

   public static int compareEntryEntries(VeinAnchorPlanner capTarget, VeinAnchorPlanner.VecHolder capExtra, Object obj, Object obj2) {
      VeinCluster veinCluster = (VeinCluster) obj;
            Comparable comparable = VeinAnchorPlanner.computeDistance(capTarget, capExtra.getVec(), veinCluster.getCenterX(), veinCluster.getCenterY(), veinCluster.getCenterZ());
            veinCluster = (VeinCluster) obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, VeinAnchorPlanner.computeDistance(capTarget, capExtra.getVec(), veinCluster.getCenterX(), veinCluster.getCenterY(), veinCluster.getCenterZ()));
   }

    public static final class CompletableDeferredHolderPrimary implements Runnable {

        public final CompletableDeferred completableDeferred;

        public final VeinAnchorPlanner this$0;

        public final VeinAnchorPlanner.VecHolder vecHolder;

        public final VeinAnchorPlanner.ItemsHolderPrimary itemsHolderPrimary;

        public final List items;

        public CompletableDeferredHolderPrimary(CompletableDeferred completableDeferred2, VeinAnchorPlanner this0, VeinAnchorPlanner.VecHolder vecHolder2, VeinAnchorPlanner.ItemsHolderPrimary itemsHolderPrimary2, List items2) {
            this.completableDeferred = completableDeferred2;
            this.this$0 = this0;
            this.vecHolder = vecHolder2;
            this.itemsHolderPrimary = itemsHolderPrimary2;
            this.items = items2;
        }

        @Override
        public final void run() {
            CompletableDeferred completableDeferred2 = this.completableDeferred;
            completableDeferred2.complete(VeinAnchorPlanner.computePair(this.this$0, this.vecHolder, this.itemsHolderPrimary, this.items));
        }
    }

   public static int compareEntryComparatorPrimaryEntries(VeinAnchorPlanner capTarget, VeinAnchorPlanner.VecHolder capExtra, Object obj, Object obj2) {
      VeinCluster veinCluster = (VeinCluster) obj;
            Comparable comparable = VeinAnchorPlanner.computeDistance(capTarget, capExtra.getVec(), veinCluster.getCenterX(), veinCluster.getCenterY(), veinCluster.getCenterZ());
            veinCluster = (VeinCluster) obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, VeinAnchorPlanner.computeDistance(capTarget, capExtra.getVec(), veinCluster.getCenterX(), veinCluster.getCenterY(), veinCluster.getCenterZ()));
   }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final int resolveCountForDistance(double doubleVal) {
            return (int) Math.ceil((double) 3 * ((double) 1 + doubleVal));
        }
    }

    public static final class AsyncTask extends ContinuationImpl {

        public Object coroutineSlot;

        public Object coroutineSlotPrimary;

        public Object coroutineSlotSecondary;

        public Object coroutineSlotFallback;

        public Object coroutineSlotExtra;

        public Object coroutineSlotAux;

        public Object coroutineSlotNext;

        public Object coroutineSlotAlt;

        public Object coroutineSlotActive;

        public Object coroutineSlotCached;

        public Object coroutineSlotPending;

        public long timestamp;

        public int coroutineLabel;

        public Object result;

        public final VeinAnchorPlanner this$0;

        public int coroutineLabelPrimary;

        public AsyncTask(VeinAnchorPlanner this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.coroutineLabelPrimary |= Integer.MIN_VALUE;
            return VeinAnchorPlanner.executeAsync(this.this$0, null, this);
        }
    }

    public static final class CompletableDeferredHolderSecondary implements Runnable {

        public final CompletableDeferred completableDeferred;

        public final VeinAnchorPlanner this$0;

        public final VeinAnchorPlanner.VecHolder vecHolder;

        public CompletableDeferredHolderSecondary(CompletableDeferred completableDeferred2, VeinAnchorPlanner this0, VeinAnchorPlanner.VecHolder vecHolder2) {
            this.completableDeferred = completableDeferred2;
            this.this$0 = this0;
            this.vecHolder = vecHolder2;
        }

        @Override
        public final void run() {
            CompletableDeferred completableDeferred2 = this.completableDeferred;
            completableDeferred2.complete(VeinAnchorPlanner.computeItemsHolderPrimary(this.this$0, this.vecHolder));
        }
    }

    public static final class VecHolderTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object coroutineSlot;

        public int label;

        public Object receiver;

        public final VeinAnchorPlanner this$0;

        public final VeinAnchorPlanner.VecHolder vecHolder;

        public final Function1 function;

        public VecHolderTask(VeinAnchorPlanner this0, VeinAnchorPlanner.VecHolder vecHolder2, Function1 function2, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
            this.vecHolder = vecHolder2;
            this.function = function2;
        }

        // $VF: Handled exception range with multiple entry points by splitting it
        // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
        @Override
        public final Object invokeSuspend(Object obj) {
            Object item;
            label56: {
                Object ex;
                label55: {
                    CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            CoroutineScope scope = receiver2;
                            VeinAnchorPlanner this0 = this.this$0;
                            VeinAnchorPlanner.VecHolder vecHolder2 = this.vecHolder;
                            try {
                                this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                                this.coroutineSlot = SpillingKt.nullOutSpilledVariable(scope);
                                this.label = 1;
                                ex = VeinAnchorPlanner.executeAsync(this0, vecHolder2, this);
                            } catch (Throwable throwable) {
                                ex = throwable;
                                break label55;
                            }
                            if (ex == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            boolean flag = false;
                            item = (CoroutineScope) this.coroutineSlot;
                            try {
                                ResultKt.throwOnFailure(obj);
                                ex = obj;
                                break;
                            } catch (Throwable throwable2) {
                                ex = throwable2;
                                break label55;
                            }
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    try {
                        item = KotlinResultUtils.of((VeinAnchorPlanner.Contract)(ex));
                        break label56;
                    } catch (Throwable throwable3) {
                        ex = throwable3;
                    }
                }
                Throwable ex2 = ((Throwable) ex);
                item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
            }
            Throwable ex3 = KotlinResultUtils.exceptionOrNull(item);
            if (ex3 != null) {
                Throwable ex4 = ex3;
                if (!(ex4 instanceof CancellationException)) {
                    ex4.printStackTrace();
                }
            }
            VeinAnchorPlanner.Contract contract = (VeinAnchorPlanner.Contract) (KotlinResultUtils.isFailure(item) ? null : item);
            if (contract == null) {
                contract = new VeinAnchorPlanner.Contract.EnabledHolder(false);
            }
            VeinAnchorPlanner.Contract contract2 = contract;
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> VeinAnchorPlanner.VecHolderTask.processFunction(this.function, contract2)));
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            VeinAnchorPlanner.VecHolderTask vecHolderTask = new VeinAnchorPlanner.VecHolderTask(this.this$0, this.vecHolder, this.function, continuation);
            vecHolderTask.receiver = obj;
            return vecHolderTask;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((VeinAnchorPlanner.VecHolderTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processFunction(Function1 callback, VeinAnchorPlanner.Contract contract) {
            callback.invoke(contract);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

}
