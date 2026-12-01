package zip.nebula.client.feature.autonucleus.setup;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Duration;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.powder.PowderChestGeometry;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NucleusInteractionHelper {

    public static boolean isInteractionActive;

    public static final boolean isInteractionActive() {
        return isInteractionActive;
    }

    public static final void setIsInteractionActive(boolean flag) {
        isInteractionActive = flag;
    }

    private static final CooldownTimer createCooldownTimer(long longVal, long longVal2) {
        CooldownTimer cooldownTimer = new CooldownTimer(longVal, KotlinStdlib.durationZero(), longVal2, null);
        cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        return cooldownTimer;
    }

    public static CooldownTimer createCooldownTimerDefault(long longVal, long longVal2, int idx, Object obj) {
        if ((idx & 2) != 0) {
            longVal2 = KotlinStdlib.durationZero();
        }
        return createCooldownTimer(longVal, longVal2);
    }

    private static final void pushNucleusHandSlot() {
        Integer count = NucleusItemHelper.INSTANCE.getCount();
        if (count != null) {
            int idx = count.intValue();
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "Auto Nucleus Hand", null, 4, null);
        }
    }

    private static final void popNucleusHandSlot() {
        HotbarSlotStack.INSTANCE.applyText("Auto Nucleus Hand");
    }

    private static final double distanceToPlayer(Vec3 vec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Vec3 vec2 = player.position();
            if (vec2 != null) {
                return vec2.distanceTo(vec);
            }
        }
        return Double.MAX_VALUE;
    }

    private static final Pair findBestInteractionSpot(AABB bounds, double doubleVal, Function1 callback, Set set, boolean flag, boolean flag2) {
        boolean matched = false;
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            double eyeHeight = (double) player2.getEyeHeight();
            int idx = (int) Math.ceil(doubleVal);
            BlockPos pos2 = player2.blockPosition();
            Function1 callback2 = pos -> NucleusInteractionHelper.eyePosFromStandPos(eyeHeight, (BlockPos) pos);
            Vec3 center = bounds.getCenter();
            Function1 callback3 = pos -> NucleusInteractionHelper.scoreCandidateSpot(pos2, flag, center, (BlockPos) pos);
            Sequence sequence = SequencesKt.filter(SequencesKt.map(SequencesKt.filter(CollectionsKt.asSequence(BlockPos.betweenClosed(BlockPos.containing(bounds.minX - (double) idx, bounds.minY - (double) idx - eyeHeight, bounds.minZ - (double) idx), BlockPos.containing(bounds.maxX + (double) idx, bounds.maxY + (double) idx, bounds.maxZ + (double) idx))), ((kotlin.jvm.functions.Function1) pos -> NucleusInteractionHelper.isWithinReachOutsideBox(bounds, callback2, doubleVal, (BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> NucleusInteractionHelper.toImmutableBlockPos((BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> NucleusInteractionHelper.isUnblockedStandSpot(set, (BlockPos) pos)));
            sequence = SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            Function1 cmpScoreSelector2 = (callback3);
            return ComparisonsKt.compareValues((Comparable) cmpScoreSelector2.invoke(_cmpA1), (Comparable) cmpScoreSelector2.invoke(_cmpB1));
        }));
            ArrayList list2 = new ArrayList();
            ArrayList list3 = new ArrayList();
            for (Object item : KotlinResultUtils.iterable(sequence)) {
                label126: {
                    BlockPos pos3 = (BlockPos) item;
                    double minX = bounds.minX;
                    double maxX = bounds.maxX;
                    double value = (double) pos3.getX() + 0.5;
                    if ((minX <= value) && (value <= maxX)) {
                        minX = bounds.minZ;
                        maxX = bounds.maxZ;
                        value = (double) pos3.getZ() + 0.5;
                        if ((minX <= value) && (value <= maxX)) {
                            matched = false;
                            break label126;
                        }
                    }
                    matched = true;
                }
                if (matched) {
                    list2.add(item);
                } else {
                    list3.add(item);
                }
            }
            Pair pair = new Pair(list2, list3);
            List list4 = (List) pair.component1();
            List list5 = (List) pair.component2();
            Function1 callback4 = pos -> NucleusInteractionHelper.hasClearTargetSightline(callback2, callback, doubleVal, bounds, (BlockPos) pos);
            Function1 callback5 = list -> NucleusInteractionHelper.pickPathfindableSpot(callback4, player2, (java.util.List) list);
            BlockPos pos4 = (BlockPos) callback5.invoke(list4);
            if (pos4 == null) {
                pos4 = (BlockPos) callback5.invoke(list5);
            }
            BlockPos pos5 = pos4;
            if (pos5 != null) {
                return TuplesKt.to(pos5, true);
            } else {
                Object pos6;
                if (!flag2) {
                    Iterable iterable = list4;
                    Iterator it = iterable.iterator();
                    player = null;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        if ((Boolean) callback4.invoke(obj)) {
                            player = obj;
                            break;
                        }
                    }
                    pos6 = (player);
                    if ((BlockPos)(player) == null) {
                        iterable = list5;
                        it = iterable.iterator();
                        player = null;
                        while (it.hasNext()) {
                            Object item2 = it.next();
                            if ((Boolean) callback4.invoke(item2)) {
                                player = item2;
                                break;
                            }
                        }
                        pos6 = (player);
                    }
                } else {
                    Iterable iterable2 = list5;
                    Iterator it2 = iterable2.iterator();
                    player = null;
                    while (it2.hasNext()) {
                        Object item3 = it2.next();
                        if ((Boolean) callback4.invoke(item3)) {
                            player = item3;
                            break;
                        }
                    }
                    pos6 = (player);
                    if ((BlockPos)(player) == null) {
                        iterable2 = list4;
                        it2 = iterable2.iterator();
                        player = null;
                        while (it2.hasNext()) {
                            Object item4 = it2.next();
                            if ((Boolean) callback4.invoke(item4)) {
                                player = item4;
                                break;
                            }
                        }
                        pos6 = (player);
                    }
                }
                pos5 = ((BlockPos) pos6);
                Pair pair2;
                if (pos5 != null) {
                    pair2 = TuplesKt.to(pos5, false);
                } else {
                    pair2 = null;
                }
                return pair2;
            }
        }
    }

    private static final Vec3 clampPointInsideBlock(BlockPos pos, Vec3 vec) {
        return new Vec3(RangesKt.coerceIn(vec.x, (double) pos.getX() + 0.2, (double) (pos.getX() + 1) - 0.2), RangesKt.coerceIn(vec.y, (double) pos.getY() + 0.2, (double) (pos.getY() + 1) - 0.2), RangesKt.coerceIn(vec.z, (double) pos.getZ() + 0.2, (double) (pos.getZ() + 1) - 0.2));
    }

    public static final Vec3 eyePosFromStandPos(double doubleVal, BlockPos pos) {
        return new Vec3((double) pos.getX() + 0.5, (double) pos.getY() + doubleVal, (double) pos.getZ() + 0.5);
    }

    public static final double scoreCandidateSpot(BlockPos pos, boolean flag, Vec3 vec, BlockPos pos2) {
        double value = Math.sqrt(pos2.distSqr(pos));
        return flag ? Math.hypot((double) pos2.getX() + 0.5 - vec.x, (double) pos2.getZ() + 0.5 - vec.z) + value * 0.25 : value;
    }

    public static final boolean isWithinReachOutsideBox(AABB bounds, Function1 callback, double doubleVal, BlockPos pos) {
        return !bounds.contains(Vec3.atCenterOf(pos)) && bounds.distanceToSqr((Vec3) callback.invoke(pos)) <= doubleVal * doubleVal;
    }

    public static final BlockPos toImmutableBlockPos(BlockPos pos) {
        return pos.immutable();
    }

    public static final boolean isUnblockedStandSpot(Set set, BlockPos pos) {
        return !set.contains(pos) && PowderChestGeometry.INSTANCE.isStandableSpot(pos);
    }

    public static final boolean hasClearTargetSightline(Function1 callback, Function1 callback2, double doubleVal, AABB bounds, BlockPos pos) {
        Vec3 vec = (Vec3) callback.invoke(pos);
        BlockPos pos2 = (BlockPos) callback2.invoke(vec);
        Vec3 vec2 = clampPointInsideBlock(pos2, vec);
        if (new AABB(pos2).distanceToSqr(vec) <= doubleVal * doubleVal) {
            BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, Rotation.COMPANION.resolveRotationSecondary(vec2, vec), vec.distanceTo(vec2) + 1.0, false, false, false, false, null, 248, null);
            if (blockHitResult.getType() == HitResult.Type.BLOCK && (Objects.equals(blockHitResult.getBlockPos(), pos2) || bounds.contains(Vec3.atCenterOf(blockHitResult.getBlockPos())))) {
                return true;
            }
        }
        return false;
    }

    public static final BlockPos pickPathfindableSpot(Function1 callback, LocalPlayer player, List list) {
        Vec3 vec = null;
        List list2 = SequencesKt.toList(SequencesKt.take(SequencesKt.filter(CollectionsKt.asSequence(list), callback), 12));
        Object walkPath;
        if (list2.isEmpty()) {
            walkPath = null;
        } else {
            Vec3 vec2 = player.position();
            Iterable iterable = list2;
            Vec3 vec3 = vec2;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                Vec3i vec3i = (Vec3i) item;
                list3.add(Vec3.atBottomCenterOf(vec3i));
            }
            List list4 = (List) list3;
            walkPath = PathfindingEngine.resolveWalkPath(PathfindingEngine.INSTANCE, vec3, list4, 0.0F, 8000, false, false, 36, null);
        }
        label62: {
            WalkPath walkPath2 = ((WalkPath) walkPath);
            if (walkPath2 != null) {
                walkPath = walkPath2.isEnabled() ? walkPath2 : null;
                if (walkPath != null) {
                    List raw = ((WalkPath) walkPath).getRaw();
                    if (raw != null) {
                        PathPoint pathPoint = (PathPoint) CollectionsKt.lastOrNull(raw);
                        if (pathPoint != null) {
                            vec = pathPoint.getFeet();
                            break label62;
                        }
                    }
                }
            }
            vec = null;
        }
        Vec3 vec4 = vec;
        Object pos;
        if (vec4 != null) {
            Vec3 vec5 = vec4;
            Iterable iterable2 = list2;
            Iterator it = iterable2.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            Object obj = it.next();
            if (!it.hasNext()) {
                walkPath = obj;
            } else {
                BlockPos pos2 = (BlockPos) obj;
                double distSq = Vec3.atBottomCenterOf(pos2).distanceToSqr(vec4);
                do {
                    Object item2 = it.next();
                    BlockPos pos3 = (BlockPos) item2;
                    double distSq2 = Vec3.atBottomCenterOf(pos3).distanceToSqr(vec5);
                    if (Double.compare(distSq, distSq2) > 0) {
                        obj = item2;
                        distSq = distSq2;
                    }
                } while (it.hasNext());
                walkPath = obj;
            }
            pos = (walkPath);
        } else {
            pos = null;
        }
        return ((BlockPos) pos);
    }

    public static final double distanceToPlayerBridge(Vec3 vec) {
        return distanceToPlayer(vec);
    }

    public static final void popNucleusHandSlotBridge() {
        popNucleusHandSlot();
    }

    public static final CooldownTimer createCooldownTimerBridge(long longVal, long longVal2) {
        return createCooldownTimer(longVal, longVal2);
    }

    public static final Vec3 clampPointInsideBlockBridge(BlockPos pos, Vec3 vec) {
        return clampPointInsideBlock(pos, vec);
    }

    public static final Pair findBestInteractionSpotBridge(AABB bounds, double doubleVal, Function1 callback, Set set, boolean flag, boolean flag2) {
        return findBestInteractionSpot(bounds, doubleVal, callback, set, flag, flag2);
    }

    public static final void pushNucleusHandSlotBridge() {
        pushNucleusHandSlot();
    }

}
