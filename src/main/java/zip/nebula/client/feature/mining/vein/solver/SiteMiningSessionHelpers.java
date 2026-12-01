package zip.nebula.client.feature.mining.vein.solver;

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
final class SiteMiningSessionHelpers {
    private SiteMiningSessionHelpers() {}

    static void updateStatePrimary(SiteMiningSession self) {
        VeinBreakSample veinBreakSample2 = (VeinBreakSample) CollectionsKt.firstOrNull(self.items);
        if (self.veinBreakSample != null) {
            VeinBreakSample veinBreakSample3 = self.veinBreakSample;
            if (veinBreakSample3 != veinBreakSample2 && veinBreakSample3 != (self.veinBreakSampleHolder != null ? self.veinBreakSampleHolder.getVeinBreakSample() : null)) {
                self.resetStatePrimary();
            }
        }
        if (self.veinBreakSamplePrimary != veinBreakSample2) {
            self.veinBreakSamplePrimary = null;
        }
        if (veinBreakSample2 != null) {
            if (self.veinBreakSampleHolder != null) {
                if (self.veinBreakSamplePrimary == null && self.getQueuedTargets().isEmpty()) {
                    self.applyVeinBreakSample(veinBreakSample2);
                }
            } else {
                if (self.getQueuedTargets().isEmpty() && (self.veinBreakSamplePrimary == null || !self.canHandleVeinBreakSample(veinBreakSample2))) {
                    SiteMiningSession.processSiteMiningSession(self, veinBreakSample2, null, 2, null);
                }
            }
        }
    }

    static boolean canHandleDataHolderFallback(SiteMiningSession self, SiteMiningSession.DataHolderFallback dataHolderFallback2) {
        VeinAnchorPlanner.Contract.DataHolderHolderPrimary context2 = dataHolderFallback2.getContext();
        MiningSite context3 = context2.getDataHolder().getContext();
        if (!self.canHandleContext(context3) && self.resolveItemsForContext(context3, context2.getLabelHolder().isEnabled()).size() >= context2.getLabelHolder().getCount()) {
            if (context2.getLabelHolder().getLabel() == null && self.dataHolderPrimary == null && self.canHandleContext(context3, ((Number) self.functionNext.invoke()).doubleValue())) {
                return false;
            } else {
                Iterable items2 = dataHolderFallback2.getItems();
                Collection list = new ArrayList();
                for (Object item : items2) {
                    VeinBreakSample veinBreakSample2 = (VeinBreakSample) item;
                    if (self.canHandleBlockPos(veinBreakSample2.getBlockPos())) {
                        list.add(item);
                    }
                }
                dataHolderFallback2.setItems((List) list);
                return !dataHolderFallback2.getItems().isEmpty();
            }
        } else {
            return false;
        }
    }

    static HashSet getSeenSet(SiteMiningSession self) {
        BlockPos pos;
        label30: {
            if (self.veinBreakSampleHolder != null) {
                VeinBreakSample veinBreakSample2 = self.veinBreakSampleHolder.getVeinBreakSample();
                if (veinBreakSample2 != null) {
                    pos = veinBreakSample2.getBlockPos();
                    break label30;
                }
            }
            pos = null;
        }
        Iterable iterable = SetsKt.plus(self.itemSet, CollectionsKt.listOfNotNull(pos));
        Collection set = new HashSet();
        for (Object item : iterable) {
            BlockPos pos2 = (BlockPos) item;
            if (!MiningVeinSiteEvaluator.INSTANCE.isStandableOre(WorldUtils.getBlockStateOrCached(pos2))) {
                set.add(item);
            }
        }
        return (HashSet) set;
    }

    static void applyContext(SiteMiningSession self, VeinAnchorPlanner.Contract.DataHolderHolderPrimary dataHolderHolderPrimary, int idx) {
        VeinStandSpot veinStandSpot;
        Vec3 vec2;
        label23: {
            veinStandSpot = dataHolderHolderPrimary.getVeinStandSpot();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 vec3 = veinStandSpot.getVec().add(0.0, self.getDistanceSecondary(), 0.0);
            Vec3 vec4 = vec3.subtract(player.getEyePosition());
            vec2 = vec4.lengthSqr() > 1.0E-6 ? vec4 : null;
            if (vec2 != null) {
                vec2 = vec2.normalize();
                if (vec2 != null) {
                    break label23;
                }
            }
            vec2 = Rotation.COMPANION.getRotationSecondary().getPosition();
        }
        Vec3 vec5 = vec2;
        List list = self.resolveItemsForContext(dataHolderHolderPrimary.getDataHolder().getContext(), dataHolderHolderPrimary.getLabelHolder().isEnabled());
        self.countAux = self.tickCounter;
        self.activeJobSecondary = self.resolveActiveJobForVec(veinStandSpot.getVec(), list, vec5, null, null, false, null, false, true, ((kotlin.jvm.functions.Function1) dataHolder -> SiteMiningSession.onCount(idx, self, dataHolderHolderPrimary, (SiteMiningSession.DataHolder) dataHolder)));
    }

    static void updateStateCached(SiteMiningSession self) {
        int idx = self.tickCounterPrimary++;
        if (self.activeJob != null) {
            KotlinStdlib.cancelJob(self.activeJob, null, 1);
        }
        self.activeJob = null;
        if (self.activeJobPrimary != null) {
            KotlinStdlib.cancelJob(self.activeJobPrimary, null, 1);
        }
        self.activeJobPrimary = null;
        self.dataHolderSecondary = null;
        self.items = CollectionsKt.emptyList();
        self.resetStatePrimary();
        self.veinBreakSamplePrimary = null;
        self.vecPrimary = null;
        self.contextPrimary = null;
        self.vec = null;
        self.blockPos = null;
        self.countPrimary = Integer.MIN_VALUE;
        self.enabled = false;
        self.veinLineOfSightCache.resetState();
    }

    static void applyCollection(SiteMiningSession self, Collection collection) {
        ClientLevel level2 = MinecraftAccessor.getLevel();
        int idx = 0;
        for (BlockPos pos : ((Iterable<BlockPos>)(collection))) {
            if (level2.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                OreNode block = self.context.getBlock(pos);
                OreKind oreKind = self.resolveOreKindForBlockState(level2.getBlockState(pos));
                if (oreKind == null || (block != null ? block.getState() : null) == VeinBlockState.LIVE && Objects.equals(block.getOreKind(), oreKind)) {
                    if (oreKind == null && block != null && block.getState() != VeinBlockState.GONE) {
                        self.context.markBlockGone(PackedMiningPos.INSTANCE.packBlockPos(pos));
                        idx++;
                    }
                } else {
                    self.context.upsertLiveBlock(PackedMiningPos.INSTANCE.packBlockPos(pos), oreKind);
                    idx++;
                }
            }
        }
        if (idx > 0) {
            NebulaChatLogger.logText(self.label, "The vein map differed from the world at " + idx + " blocks, corrected");
        }
    }

    static List computeItems(SiteMiningSession self, VeinBreakSample veinBreakSample2) {
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        if (VeinMiningPlanner.INSTANCE.packGridCell(vec2) == veinBreakSample2.getTimestampPrimary()) {
            Collection items2 = veinBreakSample2.getItems();
            Object obj;
            if (items2.isEmpty()) {
                obj = CollectionsKt.listOf(veinBreakSample2.getVecPrimary());
            } else {
                obj = items2;
            }
            return (List) obj;
        } else {
            List list;
            if (self.contextPrimary != null) {
                MiningNavigationGrid contextPrimary2 = self.contextPrimary;
                list = VeinMiningPlanner.INSTANCE.findPathFromPosition(contextPrimary2, vec2, veinBreakSample2.getTimestamp());
            } else {
                list = null;
            }
            return list;
        }
    }

    static boolean hasClearLineOfSight(SiteMiningSession self, Vec3 vec2, Vec3 vec3) {
        if (self.contextPrimary != null) {
            MiningNavigationGrid contextPrimary2 = self.contextPrimary;
            List list = VeinMiningPlanner.INSTANCE.findPathFromPosition(contextPrimary2, MinecraftAccessor.getPlayer().position(), VeinMiningPlanner.INSTANCE.packGridCell(vec2));
            if (list != null) {
                List list2 = list;
                self.resetStatePrimary();
                self.veinBreakSamplePrimary = null;
                self.cancelActiveRotation();
                self.pairSecondary = null;
                self.vecPrimary = vec3;
                self.itemsPrimary = list2;
                self.enabledFallback = self.isReady() && self.resolveDistanceForVec(MinecraftAccessor.getPlayer().position(), list2) > 4.0;
                self.countSecondary = self.tickCounter;
                self.distancePrimary = Double.MAX_VALUE;
                return true;
            }
        }
        return false;
    }

    static void updateStateSecondary(SiteMiningSession self) {
        ClientLevel level2 = MinecraftAccessor.getLevel();
        Level level3 = self.level;
        self.level = level2;
        if (level3 != null && level3 != level2) {
            int idx = self.tickCounterSecondary++;
            if (self.activeJobSecondary != null) {
                KotlinStdlib.cancelJob(self.activeJobSecondary, null, 1);
            }
            self.activeJobSecondary = null;
            self.blockPosHolder = null;
            self.dataHolderFallback = null;
            self.blockPosPrimary = null;
            self.updateStateShared();
            self.updateStateCached();
            self.dataHolderPrimary = null;
            self.vecSecondary = null;
            self.index = self.tickCounter;
            NebulaChatLogger.logText(self.label, "The world changed, waiting up to 2 s for its chunks before choosing a site");
        }
    }

    static Vec3 transformVec(SiteMiningSession self, Vec3 vec2) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        double value = eyePosition.y - MinecraftAccessor.getPlayer().getY();
        Vec3 vec3 = eyePosition;
        double value2 = 4.0;
        Iterable queuedTargets = self.getQueuedTargets();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(queuedTargets, 10));
        for (Object item : queuedTargets) {
            Vec3 vec4 = (Vec3) item;
            list.add(vec4.add(0.0, value, 0.0));
        }
        for (Vec3 vec5 : ((Iterable<Vec3>)(CollectionsKt.plus((List) list, vec2)))) {
            double distance = vec3.distanceTo(vec5);
            if (distance >= value2) {
                return vec3.add(vec5.subtract(vec3).scale(value2 / distance));
            }
            value2 -= distance;
            vec3 = vec5;
        }
        return vec3;
    }

    static void applyDataHolderSecondary(SiteMiningSession self, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, int idx) {
        String label2 = self.label;
        String str = dataHolderSecondary2.getBlockPos().toShortString();
        double value = NebulaRuntime.computeDistance((double) (self.tickCounter - dataHolderSecondary2.getCount()) / 20.0, 1);
        int countPrimary2 = dataHolderSecondary2.getCountPrimary();
        double value2 = value;
        String text = str;
        NebulaChatLogger.logText(label2, "Moving on at the site at " + text + " after " + value2 + " s: " + countPrimary2 + " digs, " + idx + " blocks left out of reach from here");
        self.dataHolderPrimary = new SiteMiningSession.DataHolderPrimary(dataHolderSecondary2.getContext(), dataHolderSecondary2.getItemSetHolder(), new HashSet(dataHolderSecondary2.getSeenSet()));
        final kotlin.jvm.functions.Function1 captured1 = itemSetHolderHolder -> SiteMiningSession.matchesSiteMiningSession(self, dataHolderSecondary2, (SiteMiningSession.ItemSetHolderHolder) itemSetHolderHolder);
        self.cacheMap.values().removeIf(((java.util.function.Predicate) arg -> SiteMiningSession.matchesFunction(captured1, arg)));
        self.dataHolderFallback = null;
        int index = self.tickCounterSecondary++;
        if (self.activeJobSecondary != null) {
            KotlinStdlib.cancelJob(self.activeJobSecondary, null, 1);
        }
        self.activeJobSecondary = null;
        self.updateStateCached();
    }

    static Unit onCount(int idx, SiteMiningSession siteMiningSession, VeinAnchorPlanner.Contract.DataHolderHolderPrimary dataHolderHolderPrimary, SiteMiningSession.DataHolder dataHolder) {
        if (idx != siteMiningSession.tickCounterSecondary) {
            return Unit.INSTANCE;
        } else {
            siteMiningSession.activeJobSecondary = null;
            if (dataHolder != null && !dataHolder.getVeinTargetPlan().getItems().isEmpty()) {
                siteMiningSession.dataHolderFallback = new SiteMiningSession.DataHolderFallback(dataHolderHolderPrimary, dataHolder, (double) (System.nanoTime() - dataHolderHolderPrimary.getTimestamp()) / 1.0E9);
                return Unit.INSTANCE;
            } else {
                SiteMiningSession.DataHolderPrimary dataHolderPrimary2 = siteMiningSession.dataHolderPrimary;
                if (dataHolderPrimary2 != null) {
                    siteMiningSession.applyDataHolderPrimary(dataHolderPrimary2, "the plan at its next stand was empty");
                } else {
                    siteMiningSession.applyContext(dataHolderHolderPrimary.getDataHolder().getContext(), "its first plan was empty", false);
                }
                return Unit.INSTANCE;
            }
        }
    }

    static void applyBlockPosPrimary(SiteMiningSession self, BlockPos pos) {
        BlockPos pos2;
        label19: {
            NebulaChatLogger.logText(self.label, pos.toShortString() + " failed, skipping it for " + KotlinStdlib.durationInWholeSeconds(self.timestamp) + " s");
            self.cache.put(pos, Unit.INSTANCE);
            if (self.veinBreakSampleHolder != null) {
                VeinBreakSample veinBreakSample2 = self.veinBreakSampleHolder.getVeinBreakSample();
                if (veinBreakSample2 != null) {
                    pos2 = veinBreakSample2.getBlockPos();
                    break label19;
                }
            }
            pos2 = null;
        }
        if (Objects.equals(pos2, pos)) {
            self.veinBreakSampleHolder = null;
        }
        self.enabled = true;
    }

    static List resolveItemsForContextPrimary(SiteMiningSession self, MiningSite miningSite, boolean flag2) {
        long tickCounter2 = (long) self.tickCounter;
        Set keys = self.cache.asMap().keySet();
        List list;
        if (flag2) {
            Iterable blockPositions = miningSite.getBlockPositions();
            Collection list2 = new ArrayList();
            for (Object item : blockPositions) {
                BlockPos pos = (BlockPos) item;
                if (self.context.isBlockActiveAt(pos, tickCounter2) && !keys.contains(pos) && (Boolean) self.function.invoke(pos, WorldUtils.getBlockStateOrCached(pos))) {
                    list2.add(item);
                }
            }
            list = (List) list2;
        } else {
            list = miningSite.findMineableBlocks(self.context, tickCounter2, self.function, self.getDistance(), keys, self.resolveItemSetForContext(miningSite));
        }
        return list;
    }

    static boolean canHandleVec(SiteMiningSession self, Vec3 vec2) {
        if (self.contextPrimary == null) {
            return true;
        } else {
            MiningNavigationGrid contextPrimary2 = self.contextPrimary;
            for (int i = -2; i < 3; i++) {
                for (int j = -2; j < 3; j++) {
                    Vec3 vec3 = (Vec3) contextPrimary2.getStandPositions().get(VeinMiningPlanner.INSTANCE.packGridCell(vec2.add((double) i * 0.5, 0.0, (double) j * 0.5)));
                    if (vec3 != null) {
                        Vec3 vec4 = vec3;
                        if (Math.abs(vec4.y - vec2.y) <= 1.0) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }

    static List resolveItemsForContext(SiteMiningSession self, MiningSite miningSite, boolean flag2) {
        List list;
        if (self.dataHolderPrimary != null) {
            SiteMiningSession.DataHolderPrimary dataHolderPrimary2 = self.dataHolderPrimary;
            Iterable iterable = self.resolveItemsForContextPrimary(miningSite, flag2);
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                BlockPos pos = (BlockPos) item;
                if (!dataHolderPrimary2.getItemSet().contains(pos)) {
                    list2.add(item);
                }
            }
            list = (List) list2;
        } else {
            list = self.resolveItemsForContextPrimary(miningSite, flag2);
        }
        return list;
    }

    static boolean isAimedAtTarget(SiteMiningSession self, Rotation rotation) {
        Vec3 vec2 = MinecraftAccessor.getPlayer().getEyePosition().add(new Rotation(rotation.getYaw(), 0.0F).getPosition());
        Iterable iterable = CollectionsKt.take(self.items, 4);
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            for (Object item : iterable) {
                VeinBreakSample veinBreakSample2 = (VeinBreakSample) item;
                if (self.resolveDistanceForVec(vec2, veinBreakSample2.getVecSecondary(), veinBreakSample2.getVec()) <= 1.0) {
                    return true;
                }
            }
            matched = false;
        }
        return matched;
    }
}
