package zip.nebula.client.feature.rift.crux;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.CruxMacroFeature;
public final class ScribeCruxHandler implements CruxMobBehavior {

    public static final ScribeCruxHandler INSTANCE = new ScribeCruxHandler();

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);

    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);

    public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final HashMap cacheMap = new HashMap();

    public static final HashMap activeCacheMap = new HashMap();

    public static final HashMap currentCacheMap = new HashMap();

    public static final HashMap primaryCacheMap = new HashMap();

    public static BlockPos targetPos;

    public static BlockPos activeTargetPos;

    public static RotationHandle rotationHandle;

    public static boolean active;

    public static TimeMark lastMarkedAt;

    public static int counter;

    public static Integer count;

    public static float threshold;

    public static int activeCounter;

    public static Integer activeCount;

    @Override
    public String getStatusLabel() {
        return active ? "Turning coal to gold" : null;
    }

    @Override
    public void onPostTick() {
        if (!cacheMap.isEmpty()) {
            final kotlin.jvm.functions.Function1 captured1 = entry -> ScribeCruxHandler.canEntry((java.util.Map.Entry) entry);
            cacheMap.entrySet().removeIf(((java.util.function.Predicate) arg -> ScribeCruxHandler.dispatchHandlerCallback(captured1, arg)));
        }
    }

    @Override
    public boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext) {
        Object pos = null;
        Set set = this.collectTrackedSet(cruxBehaviorContext);
        boolean isInWall = cruxBehaviorContext.getTargetEntity().isInWall();
        if (!set.isEmpty()) {
            counter = 0;
        } else if (active) {
            int idx = counter++;
        }
        if (!active) {
            if (set.isEmpty() && !isInWall && !this.isComponent(cruxBehaviorContext)) {
                return false;
            }
            NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), !set.isEmpty() ? "Scribe placed " + set.size() + " coal" : (isInWall ? "Scribe's body sank, waiting for its coal" : "Scribe took 3 hits, waiting for its coal"));
            active = true;
            lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
        if (isInWall && counter >= 600) {
            NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "No coal around the Scribe at " + cruxBehaviorContext.getTargetEntity().blockPosition() + ", leaving it until its body is back up");
            activeCount = cruxBehaviorContext.getTargetEntity().getId();
            this.updateScribeCrux();
            return false;
        } else {
            if (!isInWall && counter >= 10) {
                boolean flag;
                if (lastMarkedAt != null) {
                    TimeMark timeMark = lastMarkedAt;
                    flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) > 0;
                } else {
                    flag = false;
                }
                if (flag) {
                    NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Scribe's coal is gone");
                    this.updateScribeCrux();
                    return false;
                }
            }
            Object player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return true;
            } else {
                LocalPlayer player2 = ((LocalPlayer) player);
                Vec3 eyePosition = player2.getEyePosition();
                final kotlin.jvm.functions.Function1 captured2 = entry -> ScribeCruxHandler.canTrackedSet(set, (java.util.Map.Entry) entry);
                activeCacheMap.entrySet().removeIf(((java.util.function.Predicate) arg -> ScribeCruxHandler.dispatchHandlerCallbackNow(captured2, arg)));
                final kotlin.jvm.functions.Function1 captured3 = entry -> ScribeCruxHandler.canEntryNow((java.util.Map.Entry) entry);
                primaryCacheMap.entrySet().removeIf(((java.util.function.Predicate) arg -> ScribeCruxHandler.dispatchHandlerCallbackSafe(captured3, arg)));
                BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, eyePosition, Rotation.COMPANION.getRotationSecondary(), 48.0, false, false, true, false, null, 216, null);
                if (blockHitResult.getType() == HitResult.Type.BLOCK && set.contains(blockHitResult.getBlockPos())) {
                    activeCacheMap.put(blockHitResult.getBlockPos().immutable(), KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
                }
                boolean matched;
                if (targetPos != null) {
                    BlockPos pos2 = targetPos;
                    matched = !set.contains(pos2) || activeCacheMap.containsKey(pos2) || INSTANCE.hasBlockPos(pos2);
                } else {
                    matched = false;
                }
                if (matched) {
                    targetPos = null;
                }
                BlockPos pos3 = targetPos;
                if (targetPos == null) {
                    BlockPos pos4 = this.resolveBlockPos(set, eyePosition);
                    if (pos4 != null) {
                        BlockPos pos5 = pos4;
                        targetPos = pos5;
                        pos3 = pos5;
                    } else {
                        pos3 = null;
                    }
                }
                BlockPos pos6 = pos3;
                if (pos6 != null) {
                    this.updateScribeCruxNow();
                    rotationHandle = this.resolveRotationHandle(pos6);
                    return true;
                } else {
                    label238: {
                        if (activeTargetPos != null) {
                            BlockPos pos7 = activeTargetPos;
                            pos = set.contains(pos7) && !primaryCacheMap.containsKey(pos7) ? pos7 : null;
                            if (pos != null) {
                                break label238;
                            }
                        }
                        Iterable iterable = set;
                        Collection list = new ArrayList();
                        for (Object item : iterable) {
                            BlockPos pos8 = (BlockPos) item;
                            if (!primaryCacheMap.containsKey(pos8)) {
                                list.add(item);
                            }
                        }
                        iterable = (List) list;
                        Iterator it = iterable.iterator();
                        if (!it.hasNext()) {
                            player = null;
                        } else {
                            Object obj = it.next();
                            if (!it.hasNext()) {
                                player = obj;
                            } else {
                                BlockPos pos9 = (BlockPos) obj;
                                double distance = WorldUtils.centerOf(pos9).distanceTo(player2.position());
                                do {
                                    Object item2 = it.next();
                                    BlockPos pos10 = (BlockPos) item2;
                                    double distance2 = WorldUtils.centerOf(pos10).distanceTo(player2.position());
                                    if (Double.compare(distance, distance2) > 0) {
                                        obj = item2;
                                        distance = distance2;
                                    }
                                } while (it.hasNext());
                                player = obj;
                            }
                        }
                        pos = (player);
                    }
                    BlockPos pos11 = ((BlockPos) pos);
                    if (pos11 == null) {
                        this.updateScribeCruxNow();
                        rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(this.resolvePosition(cruxBehaviorContext).add(0.0, 1.0, 0.0), 0.5), CruxMacroFeature.resolveRotationOptions(CruxMacroFeature.INSTANCE, 0.0, 1, null), false, 4, null);
                        return true;
                    } else {
                        if (!Objects.equals(activeTargetPos, pos11)) {
                            NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Walking to the coal at " + pos11 + ", looking at it on the way");
                        }
                        activeTargetPos = pos11;
                        rotationHandle = this.resolveRotationHandle(pos11);
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos11);
                        Runnable task = () -> ScribeCruxHandler.handleBlockPos(pos11);
                        WalkSettings walkSettings = new WalkSettings(true);
                        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> ScribeCruxHandler.handleBlockPos(pos11, (java.lang.String) str)), walkSettings, false), null, 10, null);
                        return true;
                    }
                }
            }
        }
    }

    private boolean isComponent(CruxBehaviorContext cruxBehaviorContext) {
        float health = cruxBehaviorContext.getTargetEntity().getHealth();
        if (count == null || cruxBehaviorContext.getTargetEntity().getId() != count) {
            count = cruxBehaviorContext.getTargetEntity().getId();
            activeCounter = 0;
        } else if (health < threshold) {
            int idx = activeCounter++;
        }
        threshold = health;
        return activeCounter >= 3;
    }

    private void updateScribeCrux() {
        activeCounter = 0;
        this.updateScribeCruxSafe();
    }

    private RotationHandle resolveRotationHandle(BlockPos pos) {
        AimSettings aimSettings = AimSettings.copyWithDefaults(CruxMacroFeature.INSTANCE.resolveRotationOptions(0.6), 0.0, false, false, null, ((Runnable) () -> ScribeCruxHandler.recordBlockPosNow(pos)), null, 47, null);
        return RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos, null, 48.0, null, true, false, 42, null), aimSettings, false, 4, null);
    }

    private boolean hasBlockPos(BlockPos pos) {
        Integer intVal = (Integer) currentCacheMap.get(pos);
        return (intVal != null ? intVal : 0) >= 2;
    }

    private void recordBlockPos(BlockPos pos) {
        primaryCacheMap.put(pos, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
        currentCacheMap.remove(pos);
        if (Objects.equals(activeTargetPos, pos)) {
            activeTargetPos = null;
        }
    }

    private Vec3 resolvePosition(CruxBehaviorContext cruxBehaviorContext) {
        return new Vec3(cruxBehaviorContext.getLastKnownPos().x, cruxBehaviorContext.getInitialDistance(), cruxBehaviorContext.getLastKnownPos().z);
    }

    private Set collectTrackedSet(CruxBehaviorContext cruxBehaviorContext) {
        BlockPos pos = BlockPos.containing(this.resolvePosition(cruxBehaviorContext));
        Iterable keys = cacheMap.keySet();
        Collection set = new HashSet();
        for (Object item : keys) {
            BlockPos pos2 = (BlockPos) item;
            if (Math.abs(pos2.getX() - pos.getX()) <= 10 && Math.abs(pos2.getZ() - pos.getZ()) <= 10 && Math.abs(pos2.getY() - pos.getY()) <= 30) {
                set.add(item);
            }
        }
        return (Set) set;
    }

    private BlockPos resolveBlockPos(Set set, Vec3 vec) {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            Sequence sequence = SequencesKt.mapNotNull(SequencesKt.filter(CollectionsKt.asSequence(set), ((kotlin.jvm.functions.Function1) pos -> ScribeCruxHandler.canLocalPlayer(player2, (BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> ScribeCruxHandler.resolvePairValue(vec, (BlockPos) pos)));
            Iterator it = sequence.iterator();
            if (!it.hasNext()) {
                player = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    player = obj;
                } else {
                    Pair pair = (Pair) obj;
                    float amount = ((Rotation) pair.getSecond()).computeDistance(Rotation.COMPANION.getRotationSecondary());
                    do {
                        Object item = it.next();
                        Pair pair2 = (Pair) item;
                        float amount2 = ((Rotation) pair2.getSecond()).computeDistance(Rotation.COMPANION.getRotationSecondary());
                        if (Float.compare(amount, amount2) > 0) {
                            obj = item;
                            amount = amount2;
                        }
                    } while (it.hasNext());
                    player = obj;
                }
            }
            Object pair3 = (player);
            return pair3 != null ? (BlockPos) ((Pair) pair3).getFirst() : null;
        }
    }

    @Override
    public boolean isValidTarget(CruxMobCandidate cruxMobCandidate) {
        return activeCount != null && cruxMobCandidate.getEntity().getId() == activeCount && cruxMobCandidate.getEntity().isInWall();
    }

    @Override
    public void onBlockChanged(BlockUpdateEvent.Changed changed) {
        BlockPos pos = changed.getPos();
        if (Objects.equals(changed.getNewState().getBlock(), Blocks.COAL_BLOCK)) {
            cacheMap.put(pos.immutable(), KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
        } else if (Objects.equals(changed.getOldState().getBlock(), Blocks.COAL_BLOCK)) {
            cacheMap.remove(pos);
        }
    }

    private void updateScribeCruxNow() {
        if (activeTargetPos != null) {
            activeTargetPos = null;
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
        }
    }

    private void updateScribeCruxSafe() {
        this.updateScribeCruxNow();
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        targetPos = null;
        active = false;
        lastMarkedAt = null;
        counter = 0;
        activeCacheMap.clear();
        currentCacheMap.clear();
        primaryCacheMap.clear();
    }

    @Override
    public void resetBehavior() {
        this.updateScribeCruxSafe();
    }










    public static final boolean canEntry(Entry entry) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow((TimeMark) entry.getValue()), ACTIVE_TIMEOUT_DURATION) > 0 || !Objects.equals(WorldUtils.getBlockStateOrCached((BlockPos) entry.getKey()).getBlock(), Blocks.COAL_BLOCK);
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean canTrackedSet(Set set, Entry entry) {
        BlockPos key = (BlockPos) entry.getKey();
        TimeMark value = (TimeMark) entry.getValue();
        boolean flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(value), CURRENT_TIMEOUT_DURATION) > 0;
        if (flag && set.contains(key)) {
            Map map = currentCacheMap;
            Integer intVal = (Integer) currentCacheMap.get(key);
            Integer intVal2 = (intVal != null ? intVal : 0) + 1;
            map.put(key, intVal2);
        }
        return flag;
    }

    public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean canEntryNow(Entry entry) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow((TimeMark) entry.getValue()), PRIMARY_TIMEOUT_DURATION) > 0;
    }

    public static final boolean dispatchHandlerCallbackSafe(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final void handleBlockPos(BlockPos pos) {
        INSTANCE.recordBlockPos(pos);
    }

    public static final Unit handleBlockPos(BlockPos pos, String str) {
        INSTANCE.recordBlockPos(pos);
        return Unit.INSTANCE;
    }

    public static final void recordBlockPosNow(BlockPos pos) {
        currentCacheMap.put(pos, 2);
    }

    public static final boolean canLocalPlayer(LocalPlayer player, BlockPos pos) {
        return !activeCacheMap.containsKey(pos) && !INSTANCE.hasBlockPos(pos) && WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), player.position()) <= 20.0;
    }

    public static final Pair resolvePairValue(Vec3 vec, BlockPos pos) {
        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 48.0, vec, false, false, false, false, false, true, true, null, 1272, null);
        Pair pair;
        if (rotation != null) {
            Rotation rotation2 = rotation;
            pair = TuplesKt.to(pos, rotation2);
        } else {
            pair = null;
        }
        return pair;
    }
}
