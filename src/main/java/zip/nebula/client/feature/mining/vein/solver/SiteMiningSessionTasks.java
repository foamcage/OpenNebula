package zip.nebula.client.feature.mining.vein.solver;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.ActiveBlockAimTarget;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.PlannedBlockBreak;
import zip.nebula.client.feature.mining.core.MiningAimEvaluator;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.core.MiningSessionController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.OreKind;
import zip.nebula.client.feature.mining.core.OreNode;
import zip.nebula.client.feature.mining.core.PackedMiningPos;
import zip.nebula.client.feature.mining.vein.route.VeinPlanStopReason;

/** Extracted helper routines for {@link SiteMiningSession}. */
final class SiteMiningSessionTasks {
    private SiteMiningSessionTasks() {}

    static void applyDataHolderSecondaryAlt(SiteMiningSession self, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, SiteMiningSession.DataHolder dataHolder) {
        Object obj = null;
        boolean matched = false;
        if (self.dataHolderSecondary == dataHolderSecondary2) {
            VeinTargetPlan veinTargetPlan = dataHolder.getVeinTargetPlan();
            self.contextPrimary = dataHolder.getContext();
            self.vec = veinTargetPlan.getVec();
            if (dataHolder.isEnabled()) {
                self.pairSecondary = dataHolder.getPair();
                self.enabledNext = true;
            }
            Iterable itemsPrimary2 = veinTargetPlan.getItemsPrimary();
            Collection list = new ArrayList();
            boolean matched2 = false;
            for (Object item : itemsPrimary2) {
                VeinBlockCandidate veinBlockCandidate = (VeinBlockCandidate) item;
                if (!veinBlockCandidate.isEnabled() && !veinBlockCandidate.isEnabledPrimary()) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            if (!list2.isEmpty()) {
                for (VeinBlockCandidate veinBlockCandidate2 : ((Iterable<VeinBlockCandidate>)(list2))) {
                    self.cacheMap.put(veinBlockCandidate2.getBlockPos(), new SiteMiningSession.ItemSetHolderHolder(dataHolderSecondary2.getItemSetHolder(), self.tickCounter + 6000));
                }
                NebulaChatLogger.logText(self.label, list2.size() + " blocks have no view from the site at " + dataHolderSecondary2.getBlockPos().toShortString() + ", left out for 5 min");
            }
            VeinBreakSample veinBreakSample2;
            if (self.veinBreakSamplePrimary != null) {
                VeinBreakSample veinBreakSamplePrimary2 = self.veinBreakSamplePrimary;
                matched2 = false;
                veinBreakSample2 = veinBreakSamplePrimary2 == CollectionsKt.firstOrNull(self.items) && self.canHandleDataHolderSecondary(dataHolderSecondary2, veinBreakSamplePrimary2.getBlockPos()) ? veinBreakSamplePrimary2 : null;
            } else {
                veinBreakSample2 = null;
            }
            VeinBreakSample veinBreakSample3 = veinBreakSample2;
            Iterable items2 = veinTargetPlan.getItems();
            Collection list3 = new ArrayList();
            for (Object item2 : items2) {
                label234: {
                    VeinBreakSample veinBreakSample4 = (VeinBreakSample) item2;
                    if (self.canHandleDataHolderSecondary(dataHolderSecondary2, veinBreakSample4.getBlockPos())) {
                        BlockPos pos;
                        label231: {
                            obj = veinBreakSample4.getBlockPos();
                            if (self.veinBreakSampleHolder != null) {
                                VeinBreakSample veinBreakSample5 = self.veinBreakSampleHolder.getVeinBreakSample();
                                if (veinBreakSample5 != null) {
                                    pos = veinBreakSample5.getBlockPos();
                                    break label231;
                                }
                            }
                            pos = null;
                        }
                        if (!Objects.equals(obj, pos) && !Objects.equals(veinBreakSample4.getBlockPos(), veinBreakSample3 != null ? veinBreakSample3.getBlockPos() : null)) {
                            matched = true;
                            break label234;
                        }
                    }
                    matched = false;
                }
                if (matched) {
                    list3.add(item2);
                }
            }
            List list4 = (List) list3;
            List list5 = CollectionsKt.plus(CollectionsKt.listOfNotNull(veinBreakSample3), list4);
            Iterable iterable = list5;
            matched2 = false;
            Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item3 : iterable) {
                VeinBreakSample veinBreakSample6 = (VeinBreakSample) item3;
                list6.add(veinBreakSample6.getBlockPos());
            }
            List list7 = (List) list6;
            Iterable items3 = self.items;
            List list8 = list7;
            matched2 = false;
            Collection list9 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items3, 10));
            for (Object item4 : items3) {
                VeinBreakSample veinBreakSample7 = (VeinBreakSample) item4;
                list9.add(veinBreakSample7.getBlockPos());
            }
            if (!Objects.equals(list8, (List) list9)) {
                String label2 = self.label;
                int count2 = list4.size();
                long val = veinTargetPlan.getTimestamp() / (long) 1000000;
                VeinPlanStopReason veinPlanStopReason = veinTargetPlan.getVeinPlanStopReason();
                int idx = count2;
                NebulaChatLogger.logText(label2, "Plan: " + idx + " picks, " + veinPlanStopReason + ", " + val + " ms");
            }
            self.items = list5;
            boolean matched3 = !dataHolderSecondary2.isEnabledPrimary();
            dataHolderSecondary2.setEnabledPrimary(true);
            dataHolderSecondary2.setCountFallback(0);
            matched2 = veinTargetPlan.getItems().isEmpty() && (veinTargetPlan.getVeinPlanStopReason() == VeinPlanStopReason.PICK_CAP || veinTargetPlan.getVeinPlanStopReason() == VeinPlanStopReason.CHECK_CAP);
            dataHolderSecondary2.setCountSecondary(matched2 ? dataHolderSecondary2.getCountSecondary() + 1 : 0);
            if (list5.isEmpty() && self.veinBreakSampleHolder == null) {
                if (matched3) {
                    self.applyDataHolderSecondary(dataHolderSecondary2, "set aside (its first plan was empty)", SiteMiningSession.AsideOption.ASIDE);
                } else if (matched2) {
                    if (dataHolderSecondary2.getCountSecondary() >= 3) {
                        self.applyDataHolderSecondary(dataHolderSecondary2, "set aside (3 plans in a row ended on a cap with no pick)", SiteMiningSession.AsideOption.TIMED);
                    } else {
                        self.enabled = true;
                    }
                } else if (dataHolder.getCount() > self.countPrimary && !self.canHandleDataHolderSecondary(dataHolderSecondary2)) {
                    if (dataHolderSecondary2.isEnabledSecondary()) {
                        self.applyDataHolderSecondary(dataHolderSecondary2, "another player's vein", SiteMiningSession.AsideOption.ASIDE);
                    } else {
                        Iterable iterable2 = self.resolveItemsForContextPrimary(dataHolderSecondary2.getContext(), dataHolderSecondary2.isEnabled());
                        int index;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            index = 0;
                        } else {
                            int index2 = 0;
                            for (Object item5 : iterable2) {
                                BlockPos pos2 = (BlockPos) item5;
                                if (!dataHolderSecondary2.getSeenSet().contains(pos2)) {
                                    if (++index2 < 0) {
                                        CollectionsKt.throwCountOverflow();
                                    }
                                }
                            }
                            index = index2;
                        }
                        int index3 = index;
                        if (index3 >= VeinAnchorPlanner.COMPANION.resolveCountForDistance(self.getDistance())) {
                            self.applyDataHolderSecondary(dataHolderSecondary2, index3);
                        } else if (veinTargetPlan.getVeinPlanStopReason() == VeinPlanStopReason.TAIL) {
                            Double score = dataHolder.getScore();
                            self.applyDataHolderSecondary(dataHolderSecondary2, "the rest needs a walk over " + (score != null ? NebulaRuntime.computeDistance(score, 1) : null) + " blocks", SiteMiningSession.AsideOption.KEEP);
                        } else {
                            self.applyDataHolderSecondary(dataHolderSecondary2, "no pick left", SiteMiningSession.AsideOption.ASIDE);
                        }
                    }
                }
            }
        }
    }

    static void updateStateInitial(SiteMiningSession self) {
        Object obj = null;
        if (!self.getQueuedTargets().isEmpty()) {
            Vec3 vec2 = MinecraftAccessor.getPlayer().position();
            Iterable indices = CollectionsKt.getIndices(CollectionsKt.take(self.getQueuedTargets(), 8));
            Iterable queuedTargets = self.getQueuedTargets();
            Iterator it = indices.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                int idx = ((IntIterator) it).nextInt();
                int index;
                if (!it.hasNext()) {
                    index = idx;
                } else {
                    int index2 = 0;
                    double horizDist = vec2.subtract((Vec3) self.getQueuedTargets().get(idx)).horizontalDistance();
                    do {
                        index2 = ((IntIterator) it).nextInt();
                        double horizDist2 = vec2.subtract((Vec3) self.getQueuedTargets().get(index2)).horizontalDistance();
                        if (Double.compare(horizDist, horizDist2) > 0) {
                            idx = index2;
                            horizDist = horizDist2;
                        }
                    } while (it.hasNext());
                    index = idx;
                }
                int index3 = index;
                self.itemsPrimary = CollectionsKt.drop(queuedTargets, index3);
                while (self.getQueuedTargets().size() > 1 && (vec2.subtract((Vec3) self.getQueuedTargets().get(0)).horizontalDistance() < 0.45 || vec2.subtract((Vec3) self.getQueuedTargets().get(1)).horizontalDistance() < ((Vec3) self.getQueuedTargets().get(0)).subtract((Vec3) self.getQueuedTargets().get(1)).horizontalDistance())) {
                    self.itemsPrimary = CollectionsKt.drop(self.getQueuedTargets(), 1);
                }
                double value = self.resolveDistanceForVec(vec2, self.getQueuedTargets());
                if (value < self.distancePrimary - 0.05) {
                    self.distancePrimary = value;
                    self.countSecondary = self.tickCounter;
                }
                if (self.tickCounter - self.countSecondary > 12) {
                    self.applyDistance(value);
                } else {
                    if (self.enabledFallback && value * VeinBlockSelector.INSTANCE.transformDistancePrimary(MinecraftAccessor.getPlayer().getAttributeValue(Attributes.MOVEMENT_SPEED)) <= 10.0) {
                        self.enabledFallback = false;
                    }
                    PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
                    Vec3 position2 = MiningAimEvaluator.INSTANCE.transformPosition(position, self.isReadyPrimary(), false, 4, 0.7).getPosition();
                    if (self.veinBreakSample != null) {
                        VeinBreakSample veinBreakSample2 = self.veinBreakSample;
                        if (vec2.subtract(veinBreakSample2.getVecPrimary()).horizontalDistance() <= 0.3 && position2.subtract(veinBreakSample2.getVecPrimary()).horizontalDistance() <= 0.3) {
                            self.resetStatePrimary();
                            return;
                        }
                    }
                    Vec3 vec3 = self.transformVec(vec2, self.getQueuedTargets());
                    Function0 action = () -> SiteMiningSession.computeVecTask(self, position, vec3);
                    Function1 callback = vecHolder -> SiteMiningSession.computePair(self, position, (MiningAimEvaluator.VecHolder) vecHolder);
                    MiningAimEvaluator.VecHolder vecHolder2 = (MiningAimEvaluator.VecHolder) action.invoke();
                    Pair pair2 = (Pair) callback.invoke(vecHolder2);
                    if (self.enabledFallback) {
                        WalkPathExecutor.Controls controls;
                        label119: {
                            if (pair2 != null) {
                                controls = (WalkPathExecutor.Controls) pair2.getFirst();
                                if (controls != null) {
                                    break label119;
                                }
                            }
                            controls = new WalkPathExecutor.Controls(self.isReadyPrimary());
                        }
                        if (!self.canHandlePosition(position, controls)) {
                            self.enabledFallback = false;
                            vecHolder2 = (MiningAimEvaluator.VecHolder) action.invoke();
                            pair2 = (Pair) callback.invoke(vecHolder2);
                        }
                    }
                    self.vecTask = vecHolder2;
                    if (pair2 != null) {
                        self.distance = ((Number) pair2.getSecond()).doubleValue();
                    }
                    WalkPathExecutor.Controls controls2;
                    label113: {
                        obj = self.getMovementState();
                        if (pair2 != null) {
                            controls2 = (WalkPathExecutor.Controls) pair2.getFirst();
                            if (controls2 != null) {
                                break label113;
                            }
                        }
                        controls2 = new WalkPathExecutor.Controls(self.isReadyPrimary());
                    }
                    ((SlayerFootworkController)(obj)).setStateValue(controls2);
                    Vec3 vec4 = (Vec3) CollectionsKt.last(self.getQueuedTargets());
                    if (vecHolder2 != null || Objects.equals(vec3, vec4)) {
                        if (vecHolder2 == null || Objects.equals(vecHolder2.getVec(), vec4) && self.tickCounter >= vecHolder2.getCount()) {
                            if (self.veinBreakSampleHolder != null || self.veinBreakSample == null) {
                                self.resetStatePrimary();
                            }
                        }
                    }
                }
            }
        }
    }

    static void applyDataHolderSecondaryExtra(SiteMiningSession self, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, List list) {
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        BlockPos pos = self.resolveBlockPosForVec(vec2);
        Iterable iterable = list;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item = it.next();
            MiningSite miningSite = (MiningSite) item;
            Iterable anchors = miningSite.getAnchors();
            boolean matched;
            if (anchors instanceof Collection && ((Collection) anchors).isEmpty()) {
                matched = false;
            } else {
                Iterator it2 = anchors.iterator();
                matched = false;
                while (it2.hasNext()) {
                    Object item2 = it2.next();
                    VeinStandSpot veinStandSpot = (VeinStandSpot) item2;
                    if (Objects.equals(veinStandSpot.getBlockPos(), pos)) {
                        matched = true;
                        break;
                    }
                }
            }
            if (matched) {
                obj = item;
                break;
            }
        }
        obj = (MiningSite) obj;
        if ((MiningSite) obj == null) {
            Iterable iterable2 = list;
            Iterator it3 = iterable2.iterator();
            if (!it3.hasNext()) {
                obj = null;
            } else {
                Object item3 = it3.next();
                if (!it3.hasNext()) {
                    obj = item3;
                } else {
                    MiningSite miningSite2 = (MiningSite) item3;
                    Iterator it4 = miningSite2.getAnchors().iterator();
                    if (!it4.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    VeinStandSpot veinStandSpot2 = (VeinStandSpot) it4.next();
                    double distSq = veinStandSpot2.getVec().distanceToSqr(vec2);
                    while (it4.hasNext()) {
                        VeinStandSpot veinStandSpot3 = (VeinStandSpot) it4.next();
                        double distSq2 = veinStandSpot3.getVec().distanceToSqr(vec2);
                        distSq = Math.min(distSq, distSq2);
                    }
                    double value = distSq;
                    do {
                        Object item4 = it3.next();
                        MiningSite miningSite3 = (MiningSite) item4;
                        Iterator it5 = miningSite3.getAnchors().iterator();
                        if (!it5.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        VeinStandSpot veinStandSpot4 = (VeinStandSpot) it5.next();
                        double distSq3 = veinStandSpot4.getVec().distanceToSqr(vec2);
                        while (it5.hasNext()) {
                            VeinStandSpot veinStandSpot5 = (VeinStandSpot) it5.next();
                            double distSq4 = veinStandSpot5.getVec().distanceToSqr(vec2);
                            distSq3 = Math.min(distSq3, distSq4);
                        }
                        if (Double.compare(value, distSq3) > 0) {
                            item3 = item4;
                            value = distSq3;
                        }
                    } while (it3.hasNext());
                    obj = item3;
                }
            }
            obj = (MiningSite) obj;
            if ((MiningSite) obj == null) {
                return;
            }
        }
        MiningSite miningSite4 = (MiningSite) obj;
        dataHolderSecondary2.setContext(miningSite4);
        dataHolderSecondary2.setItemSetHolder(self.computeItemSetHolder(miningSite4));
    }

    static void applyDataHolderSecondary(SiteMiningSession self, SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        Vec3 vec2 = null;
        List list = null;
        Object obj = null;
        Object item2 = null;
        self.enabled = false;
        VeinBreakSample veinBreakSamplePrimary2 = self.veinBreakSamplePrimary;
        if (self.veinBreakSamplePrimary == null) {
            veinBreakSamplePrimary2 = self.veinBreakSampleHolder != null ? self.veinBreakSampleHolder.getVeinBreakSample() : null;
        }
        VeinBreakSample veinBreakSample2;
        label98: {
            veinBreakSample2 = veinBreakSamplePrimary2;
            if (veinBreakSample2 != null) {
                Vec3 vecPrimary2 = veinBreakSample2.getVecPrimary();
                if (vecPrimary2 != null) {
                    Vec3 vec3 = vecPrimary2;
                    vec2 = !self.enabledExtra ? vec3 : null;
                    if ((!self.enabledExtra ? vec3 : null) != null) {
                        break label98;
                    }
                }
            }
            vec2 = MinecraftAccessor.getPlayer().position();
        }
        Vec3 vec4;
        BlockPos[] posArr;
        BlockPos pos;
        label91: {
            vec4 = vec2;
            self.enabledExtra = false;
            posArr = new BlockPos[2];
            if (self.veinBreakSampleHolder != null) {
                VeinBreakSample veinBreakSample3 = self.veinBreakSampleHolder.getVeinBreakSample();
                if (veinBreakSample3 != null) {
                    pos = veinBreakSample3.getBlockPos();
                    break label91;
                }
            }
            pos = null;
        }
        posArr[0] = pos;
        posArr[1] = self.veinBreakSamplePrimary != null ? self.veinBreakSamplePrimary.getBlockPos() : null;
        Set set = SetsKt.setOfNotNull(posArr);
        self.applyCollection(dataHolderSecondary2.getContext().getBlockPositions());
        Iterable iterable = self.resolveItemsForContextPrimary(dataHolderSecondary2.getContext(), dataHolderSecondary2.isEnabled());
        int idx = 0;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos2 = (BlockPos) item;
            if (!set.contains(pos2) && !dataHolderSecondary2.getSeenSet().contains(pos2)) {
                list2.add(item);
            }
        }
        label76: {
            list = (List) list2;
            if (veinBreakSample2 != null) {
                obj = veinBreakSample2.getVec().subtract(veinBreakSample2.getVecSecondary()).normalize();
                if (obj != null) {
                    break label76;
                }
            }
            obj = Rotation.COMPANION.getRotationSecondary().getPosition();
        }
        BlockPos pos3;
        BlockPos pos4;
        label70: {
            item2 = obj;
            self.tickCounterPrimary++;
            idx = self.tickCounterPrimary;
            self.countExtra = self.tickCounter;
            pos3 = veinBreakSample2 != null ? veinBreakSample2.getBlockPos() : null;
            if (veinBreakSample2 != null) {
                pos4 = veinBreakSample2.getBlockPos();
                if (pos4 != null) {
                    break label70;
                }
            }
            pos4 = self.blockPos;
        }
        final int captured7 = idx;
        self.activeJob = self.resolveActiveJobForVec(vec4, list, ((Vec3)(item2)), pos3, pos4, dataHolderSecondary2.isEnabledPrimary(), self.vec, self.enabledAux, false, ((kotlin.jvm.functions.Function1) dataHolder -> SiteMiningSession.onCountExtra(captured7, self, dataHolderSecondary2, (SiteMiningSession.DataHolder) dataHolder)));
    }

    static void applyVeinBreakSample(SiteMiningSession self, VeinBreakSample veinBreakSample2) {
        List list = null;
        Vec3 vec2 = null;
        SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder2 = self.veinBreakSampleHolder;
        Integer index2 = veinBreakSampleHolder2.getIndex();
        if (index2 != null) {
            int idx = index2.intValue();
            Double value = (Double) self.cacheMapPrimary.get(idx);
            if (value != null) {
                double value2 = value;
                double value3 = value2 - (double) (self.tickCounter - veinBreakSampleHolder2.getCount());
                if (value3 > 15.0) {
                    return;
                }
                if (self.canHandleVeinBreakSample(veinBreakSample2)) {
                    self.veinBreakSamplePrimary = veinBreakSample2;
                    return;
                }
                label105: {
                    if (self.pairPrimary != null) {
                        Pair pairPrimary2 = self.pairPrimary;
                        Pair pair2 = pairPrimary2.getFirst() == veinBreakSample2 ? pairPrimary2 : null;
                        if (pair2 != null) {
                            list = (List) pair2.getSecond();
                            if (list != null) {
                                break label105;
                            }
                        }
                    }
                    List list2 = self.computeItems(veinBreakSample2);
                    if (list2 == null) {
                        return;
                    }
                    List list3 = list2;
                    self.pairPrimary = TuplesKt.to(veinBreakSample2, list3);
                    list = list3;
                }
                List list4 = list;
                Vec3 vec3 = MinecraftAccessor.getPlayer().position();
                PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
                MiningAimEvaluator.VecHolder vecHolder = self.resolveVecTaskForPosition(position, self.transformVec(vec3, list4), list4);
                if (vecHolder == null) {
                    return;
                }
                MiningAimEvaluator.VecHolder vecHolder2 = vecHolder;
                if (value3 > (double) (vecHolder2.getCountPrimary() + 2)) {
                    return;
                }
                BlockPos pos;
                label85: {
                    pos = veinBreakSampleHolder2.getVeinBreakSample().getBlockPos();
                    HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                    BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                    if (hitResult instanceof BlockHitResult) {
                        BlockHitResult blockHitResult2 = blockHitResult;
                        BlockHitResult blockHitResult3 = blockHitResult2.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult2.getBlockPos(), pos) ? blockHitResult2 : null;
                        if (blockHitResult3 != null) {
                            vec2 = blockHitResult3.getLocation();
                            if (vec2 != null) {
                                break label85;
                            }
                        }
                    }
                    vec2 = veinBreakSampleHolder2.getVeinBreakSample().getVec();
                }
                Vec3 vec4 = vec2;
                HashSet seenSet2 = self.getSeenSet();
                seenSet2.remove(pos);
                if (self.canHandleBlockPos(pos, vec4, list4, seenSet2)) {
                    self.applyVeinBreakSample(veinBreakSample2, list4);
                }
                return;
            }
        }
    }

    static void applyDistance(SiteMiningSession self, double doubleVal) {
        VeinBreakSample veinBreakSample2;
        String str;
        String text;
        label53: {
            veinBreakSample2 = self.veinBreakSample;
            text = self.label;
            if (veinBreakSample2 != null) {
                BlockPos blockPosPrimary2 = veinBreakSample2.getBlockPosPrimary();
                if (blockPosPrimary2 != null) {
                    str = blockPosPrimary2.toShortString();
                    if (str != null) {
                        break label53;
                    }
                }
            }
            str = "the throw spot";
        }
        double value;
        String text2;
        String text3;
        label46: {
            value = NebulaRuntime.computeDistance(doubleVal, 1);
            text2 = self.vecTask == null ? "no stride" : "a stride that made no progress";
            if (veinBreakSample2 != null) {
                String text4 = text2;
                double value2 = value;
                String text5 = str;
                String text6 = text;
                text = veinBreakSample2.getBlockPos().toShortString();
                long val = KotlinStdlib.durationInWholeSeconds(self.timestamp);
                String text7 = text;
                String text8 = " and " + text7 + " for " + val + " s";
                text = text6;
                str = text5;
                value = value2;
                text2 = text4;
                text3 = text8;
                if (text8 != null) {
                    break label46;
                }
            }
            text3 = "";
        }
        String text9 = text3;
        String text10 = text2;
        double value3 = value;
        String text11 = str;
        NebulaChatLogger.logText(text, "The walk to " + text11 + " stalled " + value3 + " away (" + text10 + "), leaving that spot out for 15 s" + text9);
        if (veinBreakSample2 != null) {
            new BrokenBlockTracker().markBroken(veinBreakSample2.getBlockPosPrimary());
            self.cache.put(veinBreakSample2.getBlockPos(), Unit.INSTANCE);
            Iterable items2 = self.items;
            Collection list = new ArrayList();
            for (Object item : items2) {
                VeinBreakSample veinBreakSample3 = (VeinBreakSample) item;
                if (veinBreakSample3 != veinBreakSample2) {
                    list.add(item);
                }
            }
            self.items = (List) list;
        }
        self.resetStatePrimary();
        self.veinBreakSamplePrimary = null;
        self.vecPrimary = null;
        self.enabled = true;
    }

    static void updateStateActive(SiteMiningSession self) {
        self.updateStateScoped();
        self.updateState();
        if (!self.veinMapPersistence.isEnabledPrimary()) {
            self.resetState();
        }
        self.updateStateSecondary();
        self.updateStateAlt();
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        Double value = self.vecSecondary != null ? self.vecSecondary.distanceTo(vec2) : null;
        if (self.blockPosHolder == null && value != null && value > 8.0) {
            self.applyVec(vec2);
        } else if (self.blockPosHolder == null && self.dataHolderSecondary != null && (value != null && value > 1.0 && !self.enabledFallback || !self.canHandleVec(vec2))) {
            self.handleMoved(value);
        }
        boolean matched = self.blockPosHolder == null;
        self.vecSecondary = matched ? vec2 : null;
        SiteMiningSession.BlockPosHolder blockPosHolder2 = self.blockPosHolder;
        if (blockPosHolder2 != null) {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                NebulaChatLogger.logText(self.label, "The trip to " + blockPosHolder2.getBlockPos().toShortString() + " ended without arriving");
                self.applyBlockPosAlt(blockPosHolder2.getBlockPos(), "the pathfinder stopped");
            }
        } else {
            self.getMovementState().setStateValue(new WalkPathExecutor.Controls(self.isReadyPrimary()));
            if (self.dataHolderSecondary != null) {
                SiteMiningSession.DataHolderSecondary dataHolderSecondary2 = self.dataHolderSecondary;
                for (BlockPos pos : ((Iterable<BlockPos>)(dataHolderSecondary2.getContext().getBlockPositions()))) {
                    OreNode block = self.context.getBlock(pos);
                    if ((block != null ? block.getState() : null) == VeinBlockState.GONE) {
                        dataHolderSecondary2.getSeenSet().add(pos);
                    }
                }
            }
            self.updateStateLocal();
            self.updateStateAux();
            Vec3 vecPrimary2 = self.vecPrimary;
            if (vecPrimary2 != null) {
                self.applyVecPrimary(vecPrimary2);
            } else if (self.dataHolderSecondary == null) {
                self.updateStateExtra();
            } else {
                SiteMiningSession.DataHolderSecondary dataHolderSecondary3 = self.dataHolderSecondary;
                self.applyDataHolderSecondarySecondary(dataHolderSecondary3);
                self.applyDataHolderSecondaryPrimary(dataHolderSecondary3);
                self.updateStatePrimary();
                self.updateStateNext();
                self.getMovementState().setStateValue(new WalkPathExecutor.Controls(self.isReadyPrimary()));
                self.updateStateInitial();
                self.updateStateDerived();
                if (self.items.isEmpty() && self.veinBreakSampleHolder == null && self.activeJob == null && !self.canHandleDataHolderSecondary(dataHolderSecondary3)) {
                    self.enabled = true;
                }
                if (self.enabled && self.activeJob == null) {
                    self.applyDataHolderSecondary(dataHolderSecondary3);
                }
                self.applyDataHolderSecondaryFallback(dataHolderSecondary3);
            }
        }
    }

    static void applyBlockPosSecondary(SiteMiningSession self, BlockPos pos) {
        if (self.blockPosHolder != null) {
            SiteMiningSession.BlockPosHolder blockPosHolder2 = self.blockPosHolder;
            SiteMiningSession.BlockPosHolder blockPosHolder3 = Objects.equals(blockPosHolder2.getBlockPos(), pos) ? blockPosHolder2 : null;
            if (blockPosHolder3 != null) {
                SiteMiningSession.BlockPosHolder blockPosHolder4 = blockPosHolder3;
                self.blockPosHolder = null;
                self.vecSecondary = null;
                SiteMiningSession.DataHolderFallback dataHolderFallback2 = blockPosHolder4.getDataHolderFallback();
                if (dataHolderFallback2 == null) {
                    self.enabledPrimary = blockPosHolder4.isEnabled();
                    return;
                }
                VeinBreakSample veinBreakSample2 = (VeinBreakSample) CollectionsKt.first(dataHolderFallback2.getItems());
                if (MinecraftAccessor.getPlayer().position().distanceTo(veinBreakSample2.getVecPrimary()) > 10.0) {
                    NebulaChatLogger.logText(self.label, "Landed away from the site at " + veinBreakSample2.getBlockPosPrimary().toShortString() + ", travelling again");
                    self.dataHolderFallback = dataHolderFallback2;
                    return;
                }
                VeinTargetPlan veinTargetPlan = dataHolderFallback2.getDataHolder().getVeinTargetPlan();
                SiteMiningSession.DataHolderSecondary dataHolderSecondary2 = new SiteMiningSession.DataHolderSecondary(dataHolderFallback2.getContext().getDataHolder().getContext(), self.computeItemSetHolder(dataHolderFallback2.getContext().getDataHolder().getContext()), veinBreakSample2.getBlockPosPrimary(), self.tickCounter, dataHolderFallback2.getContext().getLabelHolder().isEnabled(), true);
                if (self.dataHolderPrimary != null) {
                    SiteMiningSession.DataHolderPrimary dataHolderPrimary2 = self.dataHolderPrimary;
                    CollectionsKt.addAll(dataHolderSecondary2.getSeenSet(), dataHolderPrimary2.getItemSet());
                }
                self.dataHolderPrimary = null;
                self.dataHolderSecondary = dataHolderSecondary2;
                self.contextPrimary = dataHolderFallback2.getDataHolder().getContext();
                self.vec = veinTargetPlan.getVec();
                Iterable items2 = dataHolderFallback2.getItems();
                Collection list = new ArrayList();
                for (Object item : items2) {
                    VeinBreakSample veinBreakSample3 = (VeinBreakSample) item;
                    if (self.canHandleBlockPos(veinBreakSample3.getBlockPos())) {
                        list.add(item);
                    }
                }
                self.items = (List) list;
                self.enabled = true;
                self.enabledSecondary = true;
                self.getMovementState().setStateValue(new WalkPathExecutor.Controls(self.isReady()));
                if (self.countFallback < self.tickCounter - 1) {
                    self.updateStateNext();
                }
                String label2 = self.label;
                String str = veinBreakSample2.getBlockPosPrimary().toShortString();
                int count2 = dataHolderFallback2.getContext().getDataHolder().getItems().size();
                int count3 = veinTargetPlan.getItems().size();
                long val = veinTargetPlan.getTimestamp() / (long) 1000000;
                int countSecondary2 = veinTargetPlan.getCountSecondary();
                int count4 = veinTargetPlan.getCount();
                long val2 = val;
                int idx = count3;
                int index = count2;
                String text = str;
                NebulaChatLogger.logText(label2, "At the site at " + text + ": " + index + " anchors, " + idx + " picks planned in " + val2 + " ms (" + count4 + " checks, " + countSecondary2 + " rays)");
                return;
            }
        }
    }

    static void applyDataHolderSecondarySecondary(SiteMiningSession self, SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        if (self.activeJobPrimary == null) {
            Iterator it = dataHolderSecondary2.getContext().getBlockPositions().iterator();
            VeinCluster veinCluster;
            veinCluster = null;
            while (it.hasNext()) {
                    BlockPos pos = (BlockPos) it.next();
                    OreNode block = self.context.getBlock(pos);
                    VeinCluster veinCluster2 = block != null ? block.getCluster() : null;
                    if (veinCluster2 == null) {
                        continue;
                    }
                    veinCluster = veinCluster2;
                    break;
                }
            if (veinCluster != null) {
                VeinCluster veinCluster3 = veinCluster;
                if (veinCluster3.hasNoUnknownNodes()) {
                    double distanceSecondary = self.getDistanceSecondary();
                    double distancePrimary2 = self.getDistancePrimary();
                    List list = self.veinMapIndex.resolveItemsForContext(veinCluster3, distanceSecondary, distancePrimary2);
                    if (list == null) {
                        VeinAnchorCluster veinAnchorCluster = self.veinMapIndex.computeVeinAnchorCluster(veinCluster3, distanceSecondary, distancePrimary2, self.function, self.functionPrimary);
                        self.activeJobPrimary = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new SiteMiningSession.VeinAnchorClusterTask(veinAnchorCluster, self, dataHolderSecondary2, null));
                    } else {
                        Iterable iterable = list;
                        boolean matched;
                        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                            matched = true;
                        } else {
                            label84: {
                                for (Object item : iterable) {
                                    MiningSite miningSite = (MiningSite) item;
                                    if (miningSite == dataHolderSecondary2.getContext()) {
                                        matched = false;
                                        break label84;
                                    }
                                }
                                matched = true;
                            }
                        }
                        if (matched) {
                            self.applyDataHolderSecondaryExtra(dataHolderSecondary2, list);
                        }
                    }
                }
            }
        }
    }

    static void applyDataHolderFallback(SiteMiningSession self, SiteMiningSession.DataHolderFallback dataHolderFallback2) {
        VeinAnchorPlanner.Contract.DataHolderHolderPrimary dataHolderHolderPrimary;
        VeinBreakSample veinBreakSample2;
        String text;
        label19: {
            dataHolderHolderPrimary = dataHolderFallback2.getContext();
            veinBreakSample2 = (VeinBreakSample) CollectionsKt.first(dataHolderFallback2.getItems());
            text = dataHolderHolderPrimary.getLabelHolder().getLabel();
            if (text != null) {
                String text2 = text;
                text = ", fallback: " + text2;
                if (", fallback: " + text2 != null) {
                    break label19;
                }
            }
            text = "";
        }
        String text3 = text;
        text = self.label;
        String text4 = dataHolderHolderPrimary.getVeinStandSpot().getBlockPos().toShortString();
        int count2 = dataHolderHolderPrimary.getDataHolder().getItems().size();
        double value = NebulaRuntime.computeDistance(dataHolderHolderPrimary.getDistance(), 0);
        int count3 = dataHolderHolderPrimary.getItems().size();
        String formatted = KotlinStdlib.joinToString(dataHolderHolderPrimary.getItems(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) dataHolder -> SiteMiningSession.resolveTextForDataHolder((VeinAnchorPlanner.DataHolder) dataHolder)), 31);
        int count4 = dataHolderHolderPrimary.getCount();
        int countPrimary2 = dataHolderHolderPrimary.getCountPrimary();
        double value2 = NebulaRuntime.computeDistance(dataHolderFallback2.getDistance(), 2);
        int idx = countPrimary2;
        int index = count4;
        String text5 = formatted;
        int index2 = count3;
        double value3 = value;
        int index3 = count2;
        String text6 = text4;
        NebulaChatLogger.logText(text, "Next site at " + text6 + ": " + index3 + " anchors, a walk of about " + value3 + " ticks, nearest on foot of " + index2 + " sites (" + text5 + "), " + index + " smaller and " + idx + " mined left out, chosen in " + value2 + " s" + text3);
        self.tickCounterFallback = 0;
        self.enabledAlt = false;
        self.updateStateDeferred();
        self.blockPosHolder = new SiteMiningSession.BlockPosHolder(veinBreakSample2.getBlockPosPrimary(), veinBreakSample2.getVecPrimary(), dataHolderFallback2, false);
        BlockPos blockPosPrimary2 = veinBreakSample2.getBlockPosPrimary();
        Vec3 vec2 = veinBreakSample2.getVec().add(WorldUtils.centerOf(veinBreakSample2.getBlockPos()).subtract(veinBreakSample2.getVec()).normalize().scale(0.05));
        PathfindingEngine.SneakPolicy sneakPolicy = self.isReady() ? PathfindingEngine.SneakPolicy.NEAR_END : PathfindingEngine.SneakPolicy.NEVER;
        boolean isReady = self.isReady();
        Boolean matched = self.flag;
        PathRotationSettings rotationSettings = new PathRotationSettings(6.0, 0.0, 0.0, 0.0, 1.8, 0.0, true, 46, null);
        WalkSettings walkSettings = new WalkSettings(rotationSettings, sneakPolicy, isReady, 2.5, matched);
        final VeinBreakSample captured9 = veinBreakSample2;
        Runnable task = () -> SiteMiningSession.processSiteMiningSessionAlt(self, captured9);
        final VeinBreakSample captured10 = veinBreakSample2;
        self.applyBlockPos(blockPosPrimary2, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> SiteMiningSession.onSiteMiningSessionAlt(self, captured10, (java.lang.String) str)), 0.5, vec2, false, walkSettings));
    }

    static void updateStateDerived(SiteMiningSession self) {
        if (self.veinBreakSampleHolder == null && self.vecPrimary == null) {
            VeinBreakSample veinBreakSample2 = (VeinBreakSample) CollectionsKt.firstOrNull(self.items);
            if (veinBreakSample2 != null) {
                VeinBreakSample veinBreakSample3 = veinBreakSample2;
                if (self.veinBreakSamplePrimary == veinBreakSample3) {
                    double distancePrimary2 = self.getDistancePrimary();
                    if (!self.canHandleVeinBreakSample(veinBreakSample3)) {
                        if (self.enabledFallback || !Objects.equals(self.pair, TuplesKt.to(veinBreakSample3.getBlockPos(), 0)) || !BlockMiningController.INSTANCE.canHandleBlockPos(veinBreakSample3.getBlockPos(), veinBreakSample3.getVec(), distancePrimary2)) {
                            return;
                        }
                        if (!self.canHandleBlockPos(veinBreakSample3.getBlockPos(), veinBreakSample3.getVec(), self.getQueuedTargets(), self.getSeenSet())) {
                            return;
                        }
                    }
                    BlockPos pos;
                    Integer intVal;
                    SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder2;
                    BlockState blockState;
                    label40: {
                        pos = veinBreakSample3.getBlockPos();
                        blockState = WorldUtils.getBlockStateOrCached(pos);
                        OreNode block = self.context.getBlock(pos);
                        if (block != null) {
                            OreKind oreKind = block.getOreKind();
                            if (oreKind != null) {
                                intVal = oreKind.getFamily();
                                break label40;
                            }
                        }
                        intVal = null;
                    }
                    veinBreakSampleHolder2 = new SiteMiningSession.VeinBreakSampleHolder(veinBreakSample3, blockState, intVal, self.tickCounter);
                    self.veinBreakSampleHolder = veinBreakSampleHolder2;
                    self.items = CollectionsKt.drop(self.items, 1);
                    self.veinBreakSamplePrimary = null;
                    self.pairPrimary = null;
                    self.contextSecondary = null;
                    self.pair = null;
                    BlockMiningController.MiningSettings miningSettings = (BlockMiningController.MiningSettings) self.functionFallback.invoke();
                    boolean isReady = self.isReady();
                    Vec3 vec2 = veinBreakSample3.getVec();
                    final BlockPos captured11 = pos;
                    Runnable task = () -> SiteMiningSession.processSiteMiningSession(self, captured11);
                    final BlockPos captured12 = pos;
                    Runnable task2 = () -> SiteMiningSession.processSiteMiningSessionSecondaryAlt(self, captured12);
                    BlockMiningController.INSTANCE.applyBlockPos(pos, BlockMiningController.MiningSettings.copyWithDefaults(miningSettings, false, distancePrimary2, false, isReady, false, 0.0F, false, false, 0.0, task, task2, false, vec2, 0.2, 2549, null));
                }
            }
        }
    }

    static void updateStateAux(SiteMiningSession self) {
        if (self.veinBreakSampleHolder != null) {
            SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder2 = self.veinBreakSampleHolder;
            BlockPos blockPos2 = veinBreakSampleHolder2.getVeinBreakSample().getBlockPos();
            BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(blockPos2);
            if (BlockMiningController.INSTANCE.isRunning() && Objects.equals(BlockMiningController.INSTANCE.getBlockPos(), blockPos2)) {
                if (Objects.equals(blockStateOrCached, veinBreakSampleHolder2.getBlockState()) && !(Boolean) self.function.invoke(blockPos2, blockStateOrCached)) {
                    NebulaChatLogger.logText(self.label, blockPos2.toShortString() + " is in another player's vein now, next block");
                    BlockMiningController.INSTANCE.updateState();
                    BlockMiningController.INSTANCE.stopTask();
                    self.veinBreakSampleHolder = null;
                    if (self.dataHolderSecondary != null) {
                        self.dataHolderSecondary.setEnabledSecondary(true);
                    }
                    self.enabled = true;
                }
            } else {
                self.veinBreakSampleHolder = null;
                self.enabled = true;
                boolean matched;
                if (self.dataHolderSecondary != null) {
                    SiteMiningSession.DataHolderSecondary dataHolderSecondary2 = self.dataHolderSecondary;
                    matched = self.canHandleDataHolderSecondary(dataHolderSecondary2, blockPos2);
                } else {
                    matched = false;
                }
                if (matched) {
                    Collection collection = CollectionsKt.listOf(veinBreakSampleHolder2.getVeinBreakSample());
                    Iterable items2 = self.items;
                    Collection collection2 = collection;
                    Collection list = new ArrayList();
                    for (Object item : items2) {
                        VeinBreakSample veinBreakSample2 = (VeinBreakSample) item;
                        if (!Objects.equals(veinBreakSample2.getBlockPos(), blockPos2)) {
                            list.add(item);
                        }
                    }
                    List list2 = (List) list;
                    self.items = CollectionsKt.plus(collection2, list2);
                }
            }
        }
    }

    static void applyVeinBreakSample(SiteMiningSession self, VeinBreakSample veinBreakSample2, List list) {
        if (self.canHandleVeinBreakSample(veinBreakSample2)) {
            self.veinBreakSamplePrimary = veinBreakSample2;
        } else {
            List list2 = list;
            if (list == null) {
                list2 = self.computeItems(veinBreakSample2);
            }
            List list3 = list2;
            if (list3 == null) {
                if (self.contextPrimary != null && self.canHandleVec(MinecraftAccessor.getPlayer().position())) {
                    String label2 = self.label;
                    String str = veinBreakSample2.getBlockPosPrimary().toShortString();
                    String text = veinBreakSample2.getBlockPos().toShortString();
                    long val = KotlinStdlib.durationInWholeSeconds(self.timestamp);
                    String text2 = text;
                    String text3 = str;
                    NebulaChatLogger.logText(label2, "No sneak path to the spot at " + text3 + ", skipping " + text2 + " for " + val + " s and planning again from here");
                    self.cache.put(veinBreakSample2.getBlockPos(), Unit.INSTANCE);
                    Iterable items2 = self.items;
                    Collection list4 = new ArrayList();
                    for (Object item : items2) {
                        VeinBreakSample veinBreakSample3 = (VeinBreakSample) item;
                        if (veinBreakSample3 != veinBreakSample2) {
                            list4.add(item);
                        }
                    }
                    self.items = (List) list4;
                    self.enabled = true;
                }
            } else {
                self.veinBreakSamplePrimary = veinBreakSample2;
                self.itemsPrimary = list3;
                self.enabledFallback = self.isReady() && self.resolveDistanceForVec(MinecraftAccessor.getPlayer().position(), list3) > 4.0;
                self.veinBreakSample = veinBreakSample2;
                self.vecTask = null;
                self.distance = 0.0;
                self.countSecondary = self.tickCounter;
                self.distancePrimary = Double.MAX_VALUE;
            }
        }
    }

    static boolean canHandleContextAlt(SiteMiningSession self, MiningSite miningSite, SiteMiningSession.ItemSetHolder itemSetHolder2) {
        Iterable blockPositions = miningSite.getBlockPositions();
        boolean matched;
        if (blockPositions instanceof Collection && ((Collection) blockPositions).isEmpty()) {
            matched = ((1) != 0);
        } else {
            Iterator it = blockPositions.iterator();
            matched = ((1) != 0);
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                if (itemSetHolder2.getItemSetPrimary().contains(pos)) {
                    matched = ((0) != 0);
                    break;
                }
            }
        }
        if (matched) {
            return false;
        } else {
            blockPositions = miningSite.getAnchors();
            if (blockPositions instanceof Collection && ((Collection) blockPositions).isEmpty()) {
                matched = ((0) != 0);
            } else {
                int idx = 0;
                for (Object item : blockPositions) {
                    VeinStandSpot veinStandSpot = (VeinStandSpot) item;
                    if (itemSetHolder2.getItemSet().contains(veinStandSpot.getBlockPos())) {
                        if (++idx < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                matched = ((idx) != 0);
            }
            return ((matched) ? 1 : 0) * 2 > Math.min(miningSite.getAnchors().size(), itemSetHolder2.getItemSet().size());
        }
    }

    static void applyBlockPosFallback(SiteMiningSession self, BlockPos pos) {
        if (self.veinBreakSampleHolder != null) {
            SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder2 = self.veinBreakSampleHolder;
            int idx = 0;
            SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder3 = Objects.equals(veinBreakSampleHolder2.getVeinBreakSample().getBlockPos(), pos) ? veinBreakSampleHolder2 : null;
            if (veinBreakSampleHolder3 != null) {
                SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder4 = veinBreakSampleHolder3;
                self.veinBreakSampleHolder = null;
                self.blockPos = pos;
                self.countPrimary = self.tickCounter;
                if (self.dataHolderSecondary != null) {
                    SiteMiningSession.DataHolderSecondary dataHolderSecondary2 = self.dataHolderSecondary;
                    idx = dataHolderSecondary2.getCountPrimary();
                    dataHolderSecondary2.setCountPrimary(idx + 1);
                }
                int index = self.tickCounter - veinBreakSampleHolder4.getCount();
                if (index >= 4) {
                    Integer index2 = veinBreakSampleHolder4.getIndex();
                    if (index2 != null) {
                        int index3 = index2.intValue();
                        Map cacheMapPrimary2 = self.cacheMapPrimary;
                        Integer intVal = index3;
                        Double value = (Double) self.cacheMapPrimary.get(index3);
                        double value2;
                        if (value != null) {
                            double value3 = value.doubleValue();
                            value2 = value3 + 0.3 * ((double) index - value3);
                        } else {
                            value2 = (double) index;
                        }
                        Double value4 = value2;
                        cacheMapPrimary2.put(intVal, value4);
                    }
                }
                self.enabled = true;
                return;
            }
        }
    }

    static void applyAsideOption(SiteMiningSession self, VeinAnchorPlanner.Contract contract, int idx) {
        self.activeJobSecondary = null;
        boolean matched = self.dataHolderSecondary != null;
        SiteMiningSession.DataHolderPrimary dataHolderPrimary2 = self.dataHolderPrimary;
        if (dataHolderPrimary2 == null || !(contract instanceof VeinAnchorPlanner.Contract.EnabledHolder) && !(contract instanceof VeinAnchorPlanner.Contract.BlockPosHolder)) {
            if (contract instanceof zip.nebula.client.feature.mining.vein.solver.VeinAnchorPlanner.Contract.WaitEntry || contract instanceof zip.nebula.client.feature.mining.vein.solver.VeinAnchorPlanner.Contract.AgainEntry) {
      self.countNext = self.tickCounter + 5;
            } else if (contract instanceof zip.nebula.client.feature.mining.vein.solver.VeinAnchorPlanner.Contract.EnabledHolder) {
      if (matched) {
                        return;
                    }
      int index = self.tickCounterFallback++;
      self.enabledAlt = ((VeinAnchorPlanner.Contract.EnabledHolder) contract).isEnabled();
      self.countNext = self.tickCounter + 30;
      NebulaChatLogger.logText(self.label, ((VeinAnchorPlanner.Contract.EnabledHolder) contract).isEnabled() ? "Nothing to mine in the vein map" : "No site to go to, choosing again in 1.5 s");
            } else if (contract instanceof zip.nebula.client.feature.mining.vein.solver.VeinAnchorPlanner.Contract.BlockPosHolder) {
      if (!matched) {
                        self.blockPosPrimary = ((VeinAnchorPlanner.Contract.BlockPosHolder) contract).getBlockPos();
                    }
            } else if (contract instanceof zip.nebula.client.feature.mining.vein.solver.VeinAnchorPlanner.Contract.DataHolderHolder) {
      if (matched) {
                        return;
                    }
      self.tickCounterFallback = 0;
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      self.dataHolderSecondary = new SiteMiningSession.DataHolderSecondary(((VeinAnchorPlanner.Contract.DataHolderHolder) contract).getDataHolder().getContext(), self.computeItemSetHolder(((VeinAnchorPlanner.Contract.DataHolderHolder) contract).getDataHolder().getContext()), self.resolveBlockPosForVec(vec2), self.tickCounter, false, false);
      self.enabled = true;
      self.enabledSecondary = false;
      NebulaChatLogger.logText(self.label, "Staying at the site at " + self.resolveBlockPosForVec(vec2).toShortString() + ": " + ((VeinAnchorPlanner.Contract.DataHolderHolder) contract).getDataHolder().getItems().size() + " anchors, no trip needed");
            } else if (contract instanceof zip.nebula.client.feature.mining.vein.solver.VeinAnchorPlanner.Contract.DataHolderHolderPrimary) {
      self.applyContext((VeinAnchorPlanner.Contract.DataHolderHolderPrimary) contract, idx);
            } else {
      throw new NoWhenBranchMatchedException();
            }
        } else {
            self.applyDataHolderPrimary(dataHolderPrimary2, "no stand of the site reaches what is left");
        }
    }

    static void applyDataHolderSecondaryPrimary(SiteMiningSession self, SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        Iterable items2 = self.items;
        Collection list = new ArrayList();
        for (Object item : items2) {
            VeinBreakSample veinBreakSample2 = (VeinBreakSample) item;
            if (self.canHandleDataHolderSecondary(dataHolderSecondary2, veinBreakSample2.getBlockPos())) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        if (list2.size() != self.items.size()) {
            items2 = self.items;
            boolean matched;
            if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                matched = false;
            } else {
                Iterator it = items2.iterator();
                matched = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    VeinBreakSample veinBreakSample3 = (VeinBreakSample) obj;
                    if (self.context.isBlockActiveAt(veinBreakSample3.getBlockPos(), (long) self.tickCounter) && !(Boolean) self.function.invoke(veinBreakSample3.getBlockPos(), WorldUtils.getBlockStateOrCached(veinBreakSample3.getBlockPos()))) {
                        matched = true;
                        break;
                    }
                }
            }
            if (matched) {
                dataHolderSecondary2.setEnabledSecondary(true);
            }
            self.items = list2;
            self.enabled = true;
        }
    }

    static boolean canHandleContext(SiteMiningSession self, MiningSite miningSite) {
        Iterable entries2 = self.entries;
        Iterator it = entries2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                SiteMiningSession.ItemSetHolderHolderPrimary itemSetHolderHolderPrimary = (SiteMiningSession.ItemSetHolderHolderPrimary) item;
                if (!self.canHandleContextAlt(miningSite, itemSetHolderHolderPrimary.getItemSetHolder())) {
                    continue;
                }
                obj = (Integer) item;
                break;
            }
        obj = (SiteMiningSession.ItemSetHolderHolderPrimary) obj;
        if ((SiteMiningSession.ItemSetHolderHolderPrimary) obj == null) {
            return false;
        } else {
            SiteMiningSession.ItemSetHolderHolderPrimary itemSetHolderHolderPrimary2 = (SiteMiningSession.ItemSetHolderHolderPrimary) obj;
            obj = itemSetHolderHolderPrimary2.getIndex();
            if (obj != null) {
                int idx = ((Number)(obj)).intValue();
                if (self.tickCounter - itemSetHolderHolderPrimary2.getCount() >= 400 && self.resolveItemsForContextPrimary(miningSite, false).size() > idx) {
                    self.entries.remove(itemSetHolderHolderPrimary2);
                    return false;
                } else {
                    return true;
                }
            } else {
                return self.tickCounter - itemSetHolderHolderPrimary2.getCount() < 1200;
            }
        }
    }

    static void onBlockBrokenTick(SiteMiningSession self) {
        int tickCounterSecondary2 = self.tickCounterSecondary;
        self.tickCounterSecondary = tickCounterSecondary2 + 1;
        if (self.activeJobSecondary != null) {
            KotlinStdlib.cancelJob(self.activeJobSecondary, null, 1);
        }
        self.activeJobSecondary = null;
        self.getMovementState().processTarget();
        self.cancelActiveRotation();
        self.blockPosHolder = null;
        self.updateStateCached();
        self.veinBreakSampleHolder = null;
        self.dataHolderFallback = null;
        self.enabledPrimary = false;
        self.enabledSecondary = false;
        self.itemSetHolder = null;
        self.dataHolderPrimary = null;
        self.enabledExtra = false;
        self.blockPosPrimary = null;
        self.pairPrimary = null;
        self.entries.clear();
        self.cache.invalidateAll();
        self.cacheMap.clear();
        self.context.flushFlaggedBlocks();
        self.itemSet = SetsKt.emptySet();
        self.countAlt = Integer.MIN_VALUE;
        self.enabledAux = false;
        self.pairSecondary = null;
        self.enabledNext = false;
        self.tickCounterFallback = 0;
        self.enabledAlt = false;
        self.countNext = 0;
        self.vecSecondary = null;
    }

    static MiningAimEvaluator.VecHolder resolveVecTaskForPosition(SiteMiningSession self, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec2, List list) {
        if (!Objects.equals(vec2, CollectionsKt.last(list))) {
            return MiningAimEvaluator.INSTANCE.resolveVecHolderForPosition(playerPhysicsSimulator, vec2, false, self.isReadyPrimary(), null, self.tickCounter, self.distance, 0.45, 0.3, 0.7, 4);
        } else {
            MiningAimEvaluator.VecHolder vecHolder;
            label62: {
                if (self.vecTask != null) {
                    MiningAimEvaluator.VecHolder vecTask2 = self.vecTask;
                    vecHolder = Objects.equals(vecTask2.getVec(), vec2) && vecTask2.isEnabled() == self.isReadyPrimary() ? vecTask2 : null;
                    if (vecHolder != null) {
                        MiningAimEvaluator.VecHolder vecHolder2 = vecHolder;
                        vecHolder = MiningAimEvaluator.INSTANCE.resolveVecHolderForPosition(playerPhysicsSimulator, vec2, true, vecHolder2.isEnabled(), vecHolder2.getCount(), self.tickCounter, self.distance, 0.45, 0.3, 0.7, 4);
                        break label62;
                    }
                }
                vecHolder = null;
            }
            MiningAimEvaluator.VecHolder vecHolder3 = vecHolder;
            if (vecHolder3 != null && vecHolder3.getDistance() <= 0.3) {
                return vecHolder3;
            } else {
                vecHolder = MiningAimEvaluator.INSTANCE.resolveVecHolderForPosition(playerPhysicsSimulator, vec2, true, self.isReadyPrimary(), null, self.tickCounter, self.distance, 0.45, 0.3, 0.7, 4);
                if (vecHolder != null) {
                    MiningAimEvaluator.VecHolder vecHolder4 = vecHolder;
                    vecHolder = vecHolder4.getCount() > self.tickCounter || vecHolder4.getDistance() <= 0.3 ? vecHolder4 : null;
                } else {
                    vecHolder = null;
                }
                return vecHolder;
            }
        }
    }

    static void updateStateExtra(SiteMiningSession self) {
        if (self.activeJobSecondary == null && self.tickCounter >= self.countNext) {
            if (self.index != null) {
                int idx = self.index.intValue();
                LocalPlayer player = MinecraftAccessor.getPlayer();
                boolean matched = self.veinMapPersistence.isInactive() && MinecraftAccessor.getLevel().getChunkSource().hasChunk(player.getBlockX() >> 4, player.getBlockZ() >> 4);
                if (self.tickCounter - idx < 20 || !matched && self.tickCounter - idx < 40) {
                    return;
                }
                NebulaChatLogger.logText(self.label, "Waited " + (self.tickCounter - idx) + " ticks for the chunks" + (matched ? "" : ", going on with what is known"));
                self.index = null;
            }
            if (self.dataHolderFallback != null) {
                SiteMiningSession.DataHolderFallback dataHolderFallback2 = self.dataHolderFallback;
                self.dataHolderFallback = null;
                if (self.canHandleDataHolderFallback(dataHolderFallback2)) {
                    self.applyDataHolderFallback(dataHolderFallback2);
                    return;
                }
            }
            BlockPos blockPosPrimary2 = self.blockPosPrimary;
            if (blockPosPrimary2 != null) {
                self.blockPosPrimary = null;
                NebulaChatLogger.logText(self.label, "No known site, walking toward " + blockPosPrimary2.toShortString() + ", whose chunk is not loaded");
                self.applyBlockPos(blockPosPrimary2);
            } else {
                self.updateStatePending();
            }
        }
    }

    static BlockPos getBlockPos(SiteMiningSession self) {
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        BrokenBlockTracker brokenBlockTracker = new BrokenBlockTracker();
        Sequence sequence = SequencesKt.filter(SequencesKt.flatMap(CollectionsKt.asSequence(self.context.getVeinCollection()), ((kotlin.jvm.functions.Function1) veinCluster -> SiteMiningSession.resolveSequenceForContext((VeinCluster) veinCluster))), ((kotlin.jvm.functions.Function1) oreNode -> SiteMiningSession.matchesSiteMiningSessionAlt(self, brokenBlockTracker, (OreNode) oreNode)));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                OreNode oreNode2 = (OreNode) item;
                double value = oreNode2.getBlockPos().distToCenterSqr(vec2);
                do {
                    Object item2 = it.next();
                    OreNode oreNode3 = (OreNode) item2;
                    double value2 = oreNode3.getBlockPos().distToCenterSqr(vec2);
                    if (Double.compare(value, value2) > 0) {
                        item = item2;
                        value = value2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        OreNode oreNode4 = (OreNode) obj;
        return oreNode4 != null ? oreNode4.getBlockPos() : null;
    }

    static void updateStatePending(SiteMiningSession self) {
        LocalPlayer player;
        ClientLevel level2;
        int idx;
        SiteMiningSession.ItemSetHolder itemSetHolder2;
        label33: {
            player = MinecraftAccessor.getPlayer();
            level2 = MinecraftAccessor.getLevel();
            self.tickCounterSecondary++;
            idx = self.tickCounterSecondary;
            if (self.dataHolderSecondary != null) {
                itemSetHolder2 = self.dataHolderSecondary.getItemSetHolder();
                if (itemSetHolder2 != null) {
                    break label33;
                }
            }
            itemSetHolder2 = self.itemSetHolder;
        }
        SiteMiningSession.ItemSetHolder itemSetHolder3 = itemSetHolder2;
        SiteMiningSession.DataHolderPrimary dataHolderPrimary2 = self.dataHolderPrimary;
        Integer intVal = self.dataHolderSecondary == null && dataHolderPrimary2 == null ? (self.enabledPrimary ? 1 : 3) : null;
        double value = ((Number) self.functionNext.invoke()).doubleValue();
        self.enabledPrimary = false;
        self.itemSetHolder = null;
        VeinAnchorPlanner.VecHolder vecHolder = new VeinAnchorPlanner.VecHolder(player.position(), PathGeometryHelper.INSTANCE.getSnappedStartPos(), self.getDistanceSecondary(), self.getDistancePrimary(), 0.5F, self.flag != null ? self.flag : PathfindingSettingsFeature.INSTANCE.getParkour(), self.function, self.functionPrimary, intVal, self.getDistance(), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> SiteMiningSession.computeItems((SiteMiningSession) (self), ((zip.nebula.client.feature.mining.vein.solver.MiningSite) _a0), ((Boolean) _a1).booleanValue())), ((kotlin.jvm.functions.Function1) miningSite -> SiteMiningSession.matchesDataHolderPrimaryAlt(dataHolderPrimary2, self, itemSetHolder3, (MiningSite) miningSite)), ((kotlin.jvm.functions.Function1) miningSite -> SiteMiningSession.matchesDataHolderPrimary(dataHolderPrimary2, self, value, (MiningSite) miningSite)), ((kotlin.jvm.functions.Function1) list -> SiteMiningSession.onSiteMiningSession(self, (java.util.List) list)), ((kotlin.jvm.functions.Function0) () -> SiteMiningSession.computeBlockPos((SiteMiningSession) (self))), ((kotlin.jvm.functions.Function1) (_a0) -> { SiteMiningSession.processSiteMiningSessionExtra((SiteMiningSession) (self), ((java.util.Collection) _a0)); return kotlin.Unit.INSTANCE; }));
        self.countAux = self.tickCounter;
        final int captured5 = idx;
        final ClientLevel captured6 = level2;
        self.activeJobSecondary = self.veinAnchorPlanner.resolveActiveJobForVecHolder(vecHolder, ((kotlin.jvm.functions.Function1) contract -> SiteMiningSession.onCountAlt(captured5, self, captured6, (VeinAnchorPlanner.Contract) contract)));
    }

    static void applyVec(SiteMiningSession self, Vec3 vec2) {
        int tickCounterPrimary2 = self.tickCounterPrimary;
        self.tickCounterPrimary = tickCounterPrimary2 + 1;
        if (self.activeJob != null) {
            KotlinStdlib.cancelJob(self.activeJob, null, 1);
        }
        self.activeJob = null;
        tickCounterPrimary2 = self.tickCounterSecondary++;
        if (self.activeJobSecondary != null) {
            KotlinStdlib.cancelJob(self.activeJobSecondary, null, 1);
        }
        self.activeJobSecondary = null;
        self.contextPrimary = null;
        self.resetStatePrimary();
        self.veinBreakSamplePrimary = null;
        self.vecPrimary = null;
        self.pairPrimary = null;
        self.updateStateShared();
        if (self.dataHolderSecondary != null) {
            SiteMiningSession.DataHolderSecondary dataHolderSecondary2 = self.dataHolderSecondary;
            Double value = self.vecSecondary != null ? NebulaRuntime.computeDistance(self.vecSecondary.distanceTo(vec2), 1) : null;
            if (dataHolderSecondary2.getItemSetHolder().getItemSet().contains(self.resolveBlockPosForVec(vec2))) {
                NebulaChatLogger.logText(self.label, "Moved " + value + " blocks, planning again from here");
                self.enabled = true;
            } else {
                NebulaChatLogger.logText(self.label, "Moved " + value + " blocks off the site at " + dataHolderSecondary2.getBlockPos().toShortString() + ", choosing the next site");
                self.updateStateCached();
            }
        }
    }

    static Job resolveActiveJobForVec(SiteMiningSession self, Vec3 vec2, List list, Vec3 vec3, BlockPos pos2, BlockPos pos3, boolean flag2, Vec3 vec4, boolean flag3, boolean flag4, Function1 callback) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level2 = MinecraftAccessor.getLevel();
        double distanceSecondary = self.getDistanceSecondary();
        double distancePrimary2 = self.getDistancePrimary();
        double distance2 = self.getDistance();
        MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
        HashSet seenSet2 = self.getSeenSet();
        List list2 = self.resolveItemsForVec(vec2.add(0.0, distanceSecondary, 0.0), 10.0 + distancePrimary2 + 1.0);
        double attributeValue = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        Double value = flag2 ? VeinBlockSelector.INSTANCE.transformDistance(attributeValue) : null;
        BrokenBlockTracker brokenBlockTracker = new BrokenBlockTracker();
        Function2 block = (pos, blockState) -> SiteMiningSession.matchesContext(brokenBlockTracker, self, (BlockPos) pos, (BlockState) blockState);
        HashSet set = CollectionsKt.toHashSet(self.cache.asMap().keySet());
        HashSet set2 = new HashSet(self.itemSet);
        if (self.veinBreakSampleHolder != null) {
            VeinBreakSample veinBreakSample2 = self.veinBreakSampleHolder.getVeinBreakSample();
            if (veinBreakSample2 != null) {
                BlockPos blockPos2 = veinBreakSample2.getBlockPos();
                if (blockPos2 != null) {
                    BlockPos pos4 = blockPos2;
                    set2.add(pos4);
                }
            }
        }
        Function2 block2 = (pos, blockState) -> SiteMiningSession.matchesSeenSet(set2, pos2, self, set, (BlockPos) pos, (BlockState) blockState);
        int tickCounter2 = self.tickCounter;
        return CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new SiteMiningSessionVecTask(vec2, self, block, list, distanceSecondary, distancePrimary2, distance2, vec3, pos2, list2, seenSet2, attributeValue, mouseGcdGrid, value, pos3, vec4, flag4, flag3, block2, tickCounter2, level2, callback, null));
    }

    static void updateStateNext(SiteMiningSession self) {
        if (self.veinBreakSampleHolder == null && self.vecPrimary == null) {
            VeinBreakSample veinBreakSample2 = (VeinBreakSample) CollectionsKt.firstOrNull(self.items);
            if (veinBreakSample2 != null) {
                VeinBreakSample veinBreakSample3 = veinBreakSample2;
                boolean matched = (self.contextSecondary != null) && (self.contextSecondary.isStateSecondary());
                if (!matched || !Objects.equals(self.pair, TuplesKt.to(veinBreakSample3.getBlockPos(), 0))) {
                    double distancePrimary2 = self.getDistancePrimary();
                    AimSettings aimSettings = new AimSettings(((BlockMiningController.MiningSettings) self.functionFallback.invoke()).getRotationDurationModifier());
                    boolean matched2 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, veinBreakSample3.getBlockPos(), 10.0, null, false, false, false, false, false, false, false, null, 2044, null) != null;
                    if (matched2 && MinecraftAccessor.getPlayer().getEyePosition().distanceTo(veinBreakSample3.getVec()) <= distancePrimary2) {
                        self.contextSecondary = RotationController.invokeWithDefaults(RotationController.INSTANCE, BlockMiningController.computeBlockAim(BlockMiningController.INSTANCE, veinBreakSample3.getBlockPos(), veinBreakSample3.getVec(), distancePrimary2, null, 8, null), aimSettings, false, 4, null);
                        self.pair = TuplesKt.to(veinBreakSample3.getBlockPos(), 0);
                        self.enabledSecondary = true;
                    } else if (matched2) {
                        if (!matched || !Objects.equals(self.pair, TuplesKt.to(veinBreakSample3.getBlockPos(), 1))) {
                            self.contextSecondary = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(veinBreakSample3.getVec()), aimSettings, false, 4, null);
                        }
                        self.pair = TuplesKt.to(veinBreakSample3.getBlockPos(), 1);
                        self.enabledSecondary = true;
                    } else {
                        self.contextSecondary = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(self.transformVec(veinBreakSample3.getVec())), aimSettings, false, 4, null);
                        self.pair = TuplesKt.to(veinBreakSample3.getBlockPos(), 2);
                        self.enabledSecondary = true;
                    }
                }
            }
        }
    }

    static double resolveDistanceForVec(SiteMiningSession self, Vec3 vec2, List list) {
        double value;
        if (list.isEmpty()) {
            value = 0.0;
        } else {
            value = vec2.subtract((Vec3) CollectionsKt.first(list)).horizontalDistance();
            Iterable iterable = list;
            double value2 = value;
            Iterator it = iterable.iterator();
            List list2;
            if (!it.hasNext()) {
                list2 = CollectionsKt.emptyList();
            } else {
                List list3 = new ArrayList();
                Object obj = it.next();
                while (it.hasNext()) {
                    Object item = it.next();
                    Vec3 vec3 = (Vec3) item;
                    Vec3 vec4 = (Vec3) obj;
                    list3.add(vec4.distanceTo(vec3));
                    obj = item;
                }
                list2 = list3;
            }
            List list4 = list2;
            value = value2 + CollectionsKt.sumOfDouble(list4);
        }
        return value;
    }

    static boolean canHandleBlockPos(SiteMiningSession self, BlockPos pos, Vec3 vec2, List list, Set set) {
        double distanceSecondary = self.getDistanceSecondary();
        double distancePrimary2 = self.getDistancePrimary();
        List list2 = self.resolveItemsForVec(MinecraftAccessor.getPlayer().getEyePosition(), 10.0 + distancePrimary2);
        Iterable iterable = list;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = true;
        } else {
            Iterator it = iterable.iterator();
            matched = true;
            while (it.hasNext()) {
                Object obj = it.next();
                Vec3 vec3 = (Vec3) obj;
                Vec3 vec4 = vec3.add(0.0, distanceSecondary, 0.0);
                Vec3 vec5 = VeinMiningPlanner.INSTANCE.verifyAimPoint(pos, vec4, Rotation.COMPANION.resolveRotationSecondary(vec2, vec4), distancePrimary2, list2, set);
                if (vec5 == null || !(VeinBlockSelector.INSTANCE.resolveDistanceForBlockPos(pos, vec5, vec4) <= 70.0)) {
                    matched = false;
                    break;
                }
            }
        }
        return matched;
    }

    static Vec3 transformVec(SiteMiningSession self, Vec3 vec2, List list) {
        int idx = 0;
        int index = 1;
        for (int i = list.size(); index < i; idx = index++) {
            Iterable iterable = RangesKt.until(0, index);
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = false;
            } else {
                label52: {
                    Iterator it = iterable.iterator();
                    while (it.hasNext()) {
                        int index2 = ((IntIterator) it).nextInt();
                        if (MiningAimEvaluator.INSTANCE.resolveDistanceForVec(vec2, (Vec3) list.get(index), (Vec3) list.get(index2)) > 0.45) {
                            matched = true;
                            break label52;
                        }
                    }
                    matched = false;
                }
            }
            if (matched) {
                break;
            }
        }
        return (Vec3) list.get(idx);
    }

    static void updateStateLocal(SiteMiningSession self) {
        if (self.activeJob != null && self.tickCounter - self.countExtra > 40) {
            NebulaChatLogger.logText(self.label, "Planning this site took over 2 s, planning again");
            int idx = self.tickCounterPrimary++;
            if (self.activeJob != null) {
                KotlinStdlib.cancelJob(self.activeJob, null, 1);
            }
            self.activeJob = null;
            self.enabled = true;
            if (self.dataHolderSecondary != null) {
                SiteMiningSession.DataHolderSecondary dataHolderSecondary2 = self.dataHolderSecondary;
                dataHolderSecondary2.setCountFallback(dataHolderSecondary2.getCountFallback() + 1);
                if (dataHolderSecondary2.getCountFallback() >= 3) {
                    self.applyDataHolderSecondary(dataHolderSecondary2, "set aside (3 plans in a row took over 2 s)", SiteMiningSession.AsideOption.TIMED);
                }
            }
        }
        if (self.activeJobSecondary != null && self.tickCounter - self.countAux > 240) {
            NebulaChatLogger.logText(self.label, "Choosing the next site took over 12 s, choosing again");
            int index = self.tickCounterSecondary++;
            if (self.activeJobSecondary != null) {
                KotlinStdlib.cancelJob(self.activeJobSecondary, null, 1);
            }
            self.activeJobSecondary = null;
        }
    }

    static void applyDataHolderSecondary(SiteMiningSession self, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, String str, SiteMiningSession.AsideOption asideOption) {
        if (self.dataHolderSecondary == dataHolderSecondary2) {
            String label2 = self.label;
            String text = dataHolderSecondary2.getBlockPos().toShortString();
            double value = NebulaRuntime.computeDistance((double) (self.tickCounter - dataHolderSecondary2.getCount()) / 20.0, 1);
            int countPrimary2 = dataHolderSecondary2.getCountPrimary();
            double value2 = value;
            String text2 = text;
            NebulaChatLogger.logText(label2, "Left the site at " + text2 + " after " + value2 + " s: " + countPrimary2 + " digs, " + str);
            switch(asideOption) {
                case ASIDE:
                    self.applyContext(dataHolderSecondary2.getContext(), str, false);
                    break;
                case TIMED:
                    self.applyContext(dataHolderSecondary2.getContext(), str, true);
                    break;
                case KEEP:
                    self.itemSetHolder = dataHolderSecondary2.getItemSetHolder();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
            self.updateStateCached();
        }
    }

    static void updateState(SiteMiningSession self) {
        Iterable iterable = MinecraftAccessor.getLevel().entitiesForRendering();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            Entity entity = (Entity) item;
            if (entity instanceof ArmorStand && ((ArmorStand) entity).isPickable()) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        Set keys = self.cacheMapSecondary.keySet();
        iterable = list2;
        Collection set = new HashSet();
        Set set2 = keys;
        for (Object item2 : iterable) {
            Entity entity2 = (Entity) item2;
            set.add(entity2.getId());
        }
        set2.retainAll(set);
        for (Entity entity3 : ((Iterable<Entity>)(list2))) {
            final kotlin.jvm.functions.Function2 captured2 = (bounds, bounds2) -> SiteMiningSession.transformBounds((AABB) bounds, (AABB) bounds2);
            self.cacheMapSecondary.merge(entity3.getId(), entity3.getBoundingBox(), ((java.util.function.BiFunction) (arg, obj) -> SiteMiningSession.resolveBoundsForFunction(captured2, arg, obj)));
        }
    }

    static void applyBlockPosAlt(SiteMiningSession self, BlockPos pos, String str) {
        if (self.blockPosHolder != null) {
            SiteMiningSession.BlockPosHolder blockPosHolder2 = self.blockPosHolder;
            SiteMiningSession.BlockPosHolder blockPosHolder3 = Objects.equals(blockPosHolder2.getBlockPos(), pos) ? blockPosHolder2 : null;
            if (blockPosHolder3 != null) {
                SiteMiningSession.BlockPosHolder blockPosHolder4 = blockPosHolder3;
                self.blockPosHolder = null;
                self.vecSecondary = null;
                self.dataHolderPrimary = null;
                NebulaChatLogger.logText(self.label, "The trip to " + pos.toShortString() + " failed (" + str + "), choosing again");
                if (blockPosHolder4.isEnabled()) {
                    return;
                }
                new BrokenBlockTracker().markBroken(pos);
                SiteMiningSession.DataHolderFallback dataHolderFallback2 = blockPosHolder4.getDataHolderFallback();
                if (dataHolderFallback2 == null) {
                    self.countNext = self.tickCounter + 30;
                } else {
                    self.applyContext(dataHolderFallback2.getContext().getDataHolder().getContext(), "the trip there failed", true);
                }
                return;
            }
        }
    }
}
