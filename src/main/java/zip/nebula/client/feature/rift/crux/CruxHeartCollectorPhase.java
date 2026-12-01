package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.CruxMacroFeature;
public final class CruxHeartCollectorPhase implements CruxMobBehavior {

    public static final CruxHeartCollectorPhase INSTANCE = new CruxHeartCollectorPhase();

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);

    public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);

    public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);

    public static final long ALTERNATE_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);

    public static final Direction[] FACING_DIRECTION_ARRAY;

    public static final CruxStrafeController cruxPhaseTimer = new CruxStrafeController();

    public static final List items = new ArrayList();

    public static final List primaryItems = new ArrayList();

    public static Vec3 position;

    public static boolean enabled;

    public static Vec3 primaryPosition;

    public static TimeMark startTimeMark;

    public static boolean primaryEnabled;

    public static boolean secondaryEnabled;

    public static final HashMap entryMap = new HashMap();

    @Override
    public String getStatusLabel() {
        return enabled ? "Collecting hearts" : null;
    }

    @Override
    public boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext) {
        return false;
    }

    @Override
    public boolean shouldSuppressAttack() {
        return this.isState();
    }

    @Override
    public boolean shouldPrioritizeTarget(CruxMobCandidate cruxMobCandidate) {
        BlockPos pos = cruxMobCandidate.getEntity().blockPosition();
        Map map = entryMap;
        Long val = pos.asLong();
        Object obj = map.get(val);
        Object item;
        if (obj == null) {
            Boolean isBlockPos = INSTANCE.isBlockPos(pos);
            map.put(val, isBlockPos);
            item = isBlockPos;
        } else {
            item = obj;
        }
        return (Boolean) item;
    }

    private boolean isBlockPos(BlockPos pos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return true;
        } else {
            ClientLevel level2 = level;
            MutableBlockPos mutableBlockPos = new MutableBlockPos();
            Direction[] directions = FACING_DIRECTION_ARRAY;
            int idx = 0;
            for (int i = directions.length; idx < i; idx++) {
                Direction direction = directions[idx];
                for (int j = 1; j < 11; j++) {
                    int index = pos.getX() + direction.getStepX() * j;
                    int index2 = pos.getZ() + direction.getStepZ() * j;
                    Iterable iterable = RangesKt.downTo(0, -5);
                    boolean flag;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        flag = true;
                    } else {
                        Iterator it = iterable.iterator();
                        flag = true;
                        while (it.hasNext()) {
                            int index3 = ((IntIterator) it).nextInt();
                            if (!level2.getBlockState(mutableBlockPos.set(index, pos.getY() + index3, index2)).isAir()) {
                                flag = false;
                                break;
                            }
                        }
                    }
                    if (flag) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    @Override
    public void onPostTick() {
        final kotlin.jvm.functions.Function1 captured1 = positionEntry -> CruxHeartCollectorPhase.isState((CruxHeartCollectorPhase.PositionEntry) positionEntry);
        items.removeIf(((java.util.function.Predicate) arg -> CruxHeartCollectorPhase.isTransformCallback(captured1, arg)));
        final kotlin.jvm.functions.Function1 captured2 = pair -> CruxHeartCollectorPhase.hasPair((kotlin.Pair) pair);
        primaryItems.removeIf(((java.util.function.Predicate) arg -> CruxHeartCollectorPhase.isTransformCallbackPrimary(captured2, arg)));
        if (items.isEmpty()) {
            if (enabled) {
                this.logHeartsCollected();
            }
            position = null;
        }
    }

    private boolean isState() {
        Object vec = null;
        List list = this.resolveItems();
        if (list.isEmpty()) {
            if (enabled) {
                this.logHeartsCollected();
            }
            return false;
        } else {
            if (!enabled) {
                NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Collecting " + list.size() + " hearts");
            }
            enabled = true;
            Object player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return true;
            } else {
                LocalPlayer player2;
                label163: {
                    player2 = ((LocalPlayer) player);
                    if (primaryPosition != null) {
                        Vec3 vec2 = primaryPosition;
                        Iterable iterable = list;
                        label137: {
                            for (Object item : iterable) {
                                Vec3 vec3 = (Vec3) item;
                                if (vec3.distanceTo(vec2) < 0.75) {
                                    player = item;
                                    break label137;
                                }
                            }
                            player = null;
                        }
                        vec = (player);
                        if ((Vec3)(player) != null) {
                            break label163;
                        }
                    }
                    Iterable iterable2 = list;
                    Iterator it = iterable2.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        player = obj;
                    } else {
                        Vec3 vec4 = (Vec3) obj;
                        double horizDist = WorldUtils.horizontalDistance(vec4, player2.position());
                        do {
                            Object item2 = it.next();
                            Vec3 vec5 = (Vec3) item2;
                            double horizDist2 = WorldUtils.horizontalDistance(vec5, player2.position());
                            if (Double.compare(horizDist, horizDist2) > 0) {
                                obj = item2;
                                horizDist = horizDist2;
                            }
                        } while (it.hasNext());
                        player = obj;
                    }
                    vec = (player);
                }
                Vec3 vec6 = ((Vec3) vec);
                boolean flag;
                if (primaryPosition != null) {
                    Vec3 vec7 = primaryPosition;
                    flag = vec7.distanceTo(vec6) < 0.75;
                } else {
                    flag = false;
                }
                if (!flag) {
                    this.processPosition(vec6);
                }
                Vec3 vec8 = this.resolvePosition(vec6);
                if (vec8 == null) {
                    return this.isLeavingHeart(vec6, "there is no ground under it");
                } else {
                    Vec3 vec9 = vec8;
                    if (WorldUtils.horizontalDistance(player2.position(), vec9) <= 0.4 && Math.abs(player2.getY() - vec9.y) < 1.0) {
                        primaryItems.add(TuplesKt.to(vec6, KotlinStdlib.valueTimeMarkBox(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(KotlinStdlib.monotonicMarkNow(), PRIMARY_TIMEOUT_DURATION))));
                        this.resetState();
                        return true;
                    } else {
                        boolean matched;
                        if (startTimeMark != null) {
                            TimeMark timeMark = startTimeMark;
                            matched = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), ALTERNATE_TIMEOUT_DURATION) > 0;
                        } else {
                            matched = false;
                        }
                        if (matched) {
                            return this.isLeavingHeart(vec6, "it took too long to get to");
                        } else if (secondaryEnabled) {
                            return this.isLeavingHeart(vec6, "no path leads there");
                        } else if (WorldUtils.horizontalDistance(player2.position(), vec9) <= 1.5 && Math.abs(player2.getY() - vec9.y) < 1.0) {
                            this.processTarget();
                            cruxPhaseTimer.isPosition(vec9, 0.4);
                            return true;
                        } else {
                            cruxPhaseTimer.updateCruxStrafe();
                            primaryEnabled = true;
                            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec9), null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> CruxHeartCollectorPhase.resolvePosition(vec6, (java.lang.String) str)), 0.35, false), null, 10, null);
                            return true;
                        }
                    }
                }
            }
        }
    }

    private List resolveItems() {
        Iterable iterable = items;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            CruxHeartCollectorPhase.PositionEntry positionEntry = (CruxHeartCollectorPhase.PositionEntry) item;
            list.add(positionEntry.getPosition());
        }
        iterable = (List) list;
        list = new ArrayList();
        for (Object item2 : iterable) {
            Vec3 vec = (Vec3) item2;
            Iterable iterable2 = primaryItems;
            boolean matched;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                matched = true;
            } else {
                label56: {
                    for (Object item3 : iterable2) {
                        Pair pair = (Pair) item3;
                        if (((Vec3) pair.getFirst()).distanceTo(vec) < 0.75) {
                            matched = false;
                            break label56;
                        }
                    }
                    matched = true;
                }
            }
            if (matched) {
                list.add(item2);
            }
        }
        return (List) list;
    }

    private Vec3 resolvePosition(Vec3 vec) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = level;
            BlockPos pos = null;
            pos = BlockPos.containing(vec);
            byte sizeDp = 4;
            for (int i = 0; i < sizeDp; i++) {
                VoxelShape collisionShape = level2.getBlockState(pos).getCollisionShape(level2, pos);
                if (!collisionShape.isEmpty()) {
                    return new Vec3(vec.x, (double) pos.getY() + collisionShape.max(Axis.Y), vec.z);
                }
                pos = pos.below();
            }
            return null;
        }
    }

    @Override
    public void onPacketReceived(Packet packet) {
        Object clientboundLevelParticlesPacket = packet instanceof ClientboundLevelParticlesPacket ? packet : null;
        if (packet instanceof ClientboundLevelParticlesPacket) {
            ClientboundLevelParticlesPacket clientboundLevelParticlesPacket2 = ((ClientboundLevelParticlesPacket) clientboundLevelParticlesPacket);
            if (Objects.equals(clientboundLevelParticlesPacket2.getParticle().getType(), ParticleTypes.HEART) && clientboundLevelParticlesPacket2.getCount() == 3 && clientboundLevelParticlesPacket2.getMaxSpeed() == 0.0F) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    LocalPlayer player2 = player;
                    Vec3 vec = new Vec3(clientboundLevelParticlesPacket2.getX(), clientboundLevelParticlesPacket2.getY(), clientboundLevelParticlesPacket2.getZ());
                    Vec3 vec2 = position;
                    if (position == null) {
                        vec2 = player2.position();
                    }
                    Vec3 vec3 = vec2;
                    if (!(WorldUtils.horizontalDistance(vec, vec3) > 10.0)) {
                        position = vec3;
                        long val = KotlinStdlib.monotonicMarkNow();
                        Iterable iterable = items;
                        Iterator it = iterable.iterator();
                        clientboundLevelParticlesPacket = null;
                        while (it.hasNext()) {
                                Object obj = it.next();
                                CruxHeartCollectorPhase.PositionEntry positionEntry = (CruxHeartCollectorPhase.PositionEntry) obj;
                                if (!(positionEntry.getPosition().distanceTo(vec) < 0.75)) {
                                    continue;
                                }
                                clientboundLevelParticlesPacket = obj;
                                break;
                            }
                        Object positionEntry2 = (clientboundLevelParticlesPacket);
                        if (positionEntry2 != null) {
                            ((CruxHeartCollectorPhase.PositionEntry) positionEntry2).setStartTimeMark(KotlinStdlib.valueTimeMarkBox(val));
                        } else {
                            items.add(new CruxHeartCollectorPhase.PositionEntry(vec, KotlinStdlib.valueTimeMarkBox(val)));
                        }
                    }
                }
            }
        }
    }

    private void processPosition(Vec3 vec) {
        this.resetState();
        primaryPosition = vec;
        startTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
    }

    private boolean isLeavingHeart(Vec3 vec, String str) {
        NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Leaving the heart at " + BlockPos.containing(vec) + ": " + str);
        primaryItems.add(TuplesKt.to(vec, KotlinStdlib.valueTimeMarkBox(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(KotlinStdlib.monotonicMarkNow(), SECONDARY_TIMEOUT_DURATION))));
        this.resetState();
        return true;
    }

    private void processTarget() {
        if (primaryEnabled && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        primaryEnabled = false;
    }

    private void resetState() {
        this.processTarget();
        cruxPhaseTimer.updateCruxStrafe();
        primaryPosition = null;
        startTimeMark = null;
        secondaryEnabled = false;
    }

    @Override
    public void onMobKilled() {
        this.resetState();
    }

    private void logHeartsCollected() {
        NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Hearts collected");
        this.resetState();
        enabled = false;
    }

    @Override
    public void resetBehavior() {
        this.resetState();
        enabled = false;
        items.clear();
        primaryItems.clear();
        position = null;
        entryMap.clear();
    }








    public static final boolean isState(CruxHeartCollectorPhase.PositionEntry positionEntry) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(positionEntry.getStartTimeMark()), TIMEOUT_DURATION) > 0;
    }

    public static final boolean isTransformCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean hasPair(Pair pair) {
        return ((TimeMark) pair.getSecond()).hasPassedNow();
    }

    public static final boolean isTransformCallbackPrimary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final Unit resolvePosition(Vec3 vec, String str) {
        if (Objects.equals(primaryPosition, vec)) {
            secondaryEnabled = true;
        }
        return Unit.INSTANCE;
    }

    static {
        Direction[] directions = new Direction[] { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST };
        FACING_DIRECTION_ARRAY = directions;
    }

    public static final class PositionEntry {

        public final Vec3 position;

        public TimeMark startTimeMark;

        public PositionEntry(Vec3 position2, TimeMark startTimeMark2) {
            this.position = position2;
            this.startTimeMark = startTimeMark2;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final TimeMark getStartTimeMark() {
            return this.startTimeMark;
        }

        public final void setStartTimeMark(TimeMark startTimeMark2) {
            this.startTimeMark = startTimeMark2;
        }
    }
}
