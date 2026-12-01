package zip.nebula.client.feature.rift.crux;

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
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.CruxMacroFeature;
public final class FrozilleCruxBehavior implements CruxMobBehavior {

    public static final FrozilleCruxBehavior INSTANCE = new FrozilleCruxBehavior();

    public static final Set ICE_BLOCKS;

    public static final long ICE_BREAK_TIMEOUT = DurationKt.toDuration(15, DurationUnit.SECONDS);

    public static final long ICE_TRACK_EXPIRY = DurationKt.toDuration(12, DurationUnit.SECONDS);

    public static final long MOB_COOLDOWN_EXPIRY = DurationKt.toDuration(60, DurationUnit.SECONDS);

    public static final long RETRY_BLOCK_EXPIRY = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);

    public static final long RETARGET_INTERVAL = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);

    public static final List FACE_OFFSETS;

    public static final CruxStrafeController BLOCK_BREAKER;

    public static final HashMap TRACKED_ICE_MARKS;

    public static final HashMap FAILED_ICE_MARKS;

    public static final HashMap BROKEN_ICE_MARKS;

    public static Set currentIceBlocks;

    public static boolean isBreakingIce;

    public static TimeMark breakSessionStartMark;

    public static Float preferredBreakYaw;

    public static final CooldownTimer RETARGET_COOLDOWN;

    public static RotationHandle activeRotation;

    @Override
    public String getStatusLabel() {
        return isBreakingIce ? "Breaking ice" : null;
    }

    @Override
    public boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext) {
        currentIceBlocks = this.scanSurroundingIce(cruxBehaviorContext);
        if (!isBreakingIce && !currentIceBlocks.isEmpty()) {
            NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Frozille is in " + currentIceBlocks.size() + " ice blocks");
            isBreakingIce = true;
            breakSessionStartMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
        if (!isBreakingIce) {
            return false;
        } else {
            boolean flag;
            if (breakSessionStartMark != null) {
                TimeMark timeMark = breakSessionStartMark;
                flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), ICE_TRACK_EXPIRY) > 0;
            } else {
                flag = false;
            }
            boolean matched = flag;
            if (!currentIceBlocks.isEmpty() && !matched) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player == null) {
                    return true;
                } else {
                    LocalPlayer player2 = player;
                    CruxMacroFeature.INSTANCE.setCruxMacro(CruxMacroFeature.INSTANCE.getCounter());
                    final kotlin.jvm.functions.Function1 captured1 = entry -> FrozilleCruxBehavior.isTrackedIceExpired((java.util.Map.Entry) entry);
                    BROKEN_ICE_MARKS.entrySet().removeIf(((java.util.function.Predicate) arg -> FrozilleCruxBehavior.testTrackedPredicate(captured1, arg)));
                    Vec3 eyePosition = player2.getEyePosition();
                    double value5 = player2.blockInteractionRange();
                    Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
                    Iterable iterable = currentIceBlocks;
                    Collection list = new ArrayList();
                    for (Object item : iterable) {
                        BlockPos pos = (BlockPos) item;
                        if (!BROKEN_ICE_MARKS.containsKey(pos)) {
                            list.add(item);
                        }
                    }
                    List list2 = (List) list;
                    Iterable iterable2 = list2;
                    LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16));
                    Map map2 = map;
                    int idx = 0;
                    for (Object item2 : iterable2) {
                        BlockPos pos2 = (BlockPos) item2;
                        List list3 = INSTANCE.findVisibleIceFaces(pos2, eyePosition, value5, 6);
                        map2.put(item2, list3);
                    }
                    LinkedHashMap map3 = new LinkedHashMap();
                    for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                        List value = (List) entry2.getValue();
                        if (!value.isEmpty()) {
                            map3.put(entry2.getKey(), entry2.getValue());
                        }
                    }
                    Map map4 = map3;
                    this.steerTowardIce((double) player2.getEyeHeight(), value5, map4.isEmpty() && !list2.isEmpty());
                    Entry entry3;
                    if (!map4.isEmpty()) {
                        Iterable entries = map4.entrySet();
                        Iterator it = entries.iterator();
                        if (!it.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        Object obj = it.next();
                        Object item6;
                        if (!it.hasNext()) {
                            item6 = obj;
                        } else {
                            Entry entry4 = (Entry) obj;
                            List value2 = (List) entry4.getValue();
                            float amount = Rotation.COMPANION.resolveRotationSecondary(INSTANCE.averageFaceCenters(value2), eyePosition).computeDistance(rotationSecondary);
                            do {
                                Object item7 = it.next();
                                Entry entry5 = (Entry) item7;
                                List value3 = (List) entry5.getValue();
                                float amount2 = Rotation.COMPANION.resolveRotationSecondary(INSTANCE.averageFaceCenters(value3), eyePosition).computeDistance(rotationSecondary);
                                if (Float.compare(amount, amount2) > 0) {
                                    obj = item7;
                                    amount = amount2;
                                }
                            } while (it.hasNext());
                            item6 = obj;
                        }
                        entry3 = (Entry) item6;
                    } else {
                        Iterable iterable3 = list2;
                        LinkedHashMap map5 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable3, 10)), 16));
                        Map map6 = map5;
                        for (Object item3 : iterable3) {
                            BlockPos pos3 = (BlockPos) item3;
                            List list4 = findVisibleIceFacesWithDefaults(INSTANCE, pos3, eyePosition, value5, 0, 8, null);
                            map6.put(item3, list4);
                        }
                        Iterable entries2 = map6.entrySet();
                        Collection list5 = new ArrayList();
                        idx = 0;
                        for (Object item4 : entries2) {
                            Entry entry6 = (Entry) item4;
                            if (!((Collection) entry6.getValue()).isEmpty()) {
                                list5.add(item4);
                            }
                        }
                        Iterable iterable4 = (List) list5;
                        Iterator it2 = iterable4.iterator();
                        Object item8;
                        if (!it2.hasNext()) {
                            item8 = null;
                        } else {
                            Object item9 = it2.next();
                            if (!it2.hasNext()) {
                                item8 = item9;
                            } else {
                                Entry entry7 = (Entry) item9;
                                idx = ((List) entry7.getValue()).size();
                                do {
                                    Object item10 = it2.next();
                                    Entry entry8 = (Entry) item10;
                                    int count = ((List) entry8.getValue()).size();
                                    if (idx < count) {
                                        item9 = item10;
                                        idx = count;
                                    }
                                } while (it2.hasNext());
                                item8 = item9;
                            }
                        }
                        entry3 = (Entry) item8;
                    }
                    Entry entry9 = entry3;
                    if (entry9 == null) {
                        if (activeRotation != null) {
                            activeRotation.processTarget();
                        }
                        activeRotation = null;
                        return true;
                    } else {
                        BlockPos key = (BlockPos) entry9.getKey();
                        List value4 = (List) entry9.getValue();
                        AimSettings aimSettings = AimSettings.copyWithDefaults(CruxMacroFeature.INSTANCE.resolveRotationOptions(0.35), 0.0, false, false, null, ((Runnable) () -> FrozilleCruxBehavior.markIceBroken(key)), null, 47, null);
                        activeRotation = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(key, this.selectBestAimPoint(value4, key, eyePosition, value5), value5, true), aimSettings, false, 4, null);
                        return true;
                    }
                }
            } else {
                NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), matched ? "Frozille ice wasn't broken in time, " + currentIceBlocks.size() + " left" : "Frozille ice broken");
                if (matched) {
                    Iterable iterable5 = currentIceBlocks;
                    for (Object item5 : iterable5) {
                        BlockPos pos4 = (BlockPos) item5;
                        FAILED_ICE_MARKS.put(pos4, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
                    }
                }
                this.stopBreakingIce();
                return false;
            }
        }
    }

    @Override
    public void onRenderOverlay(CruxBehaviorContext cruxBehaviorContext) {
        if (isBreakingIce) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                if (hitResult instanceof BlockHitResult) {
                    BlockHitResult blockHitResult2 = blockHitResult;
                    if (blockHitResult2.getType() == HitResult.Type.BLOCK && currentIceBlocks.contains(blockHitResult2.getBlockPos()) && !BROKEN_ICE_MARKS.containsKey(blockHitResult2.getBlockPos())) {
                        if (player2.getInventory().getSelectedSlot() == CruxMacroFeature.INSTANCE.getCounter()) {
                            InputController.INSTANCE.leftClick();
                            BROKEN_ICE_MARKS.put(blockHitResult2.getBlockPos().immutable(), KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
                        }
                    }
                }
            }
        }
    }

    private void steerTowardIce(double doubleVal, double doubleVal2, boolean flag) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            Iterator it = currentIceBlocks.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                BlockPos pos = (BlockPos) it.next();
                int idx = 0;
                int x = pos.getX();
                while (it.hasNext()) {
                    BlockPos pos2 = (BlockPos) it.next();
                    idx = pos2.getX();
                    if (x > idx) {
                        x = idx;
                    }
                }
                Iterator it2 = currentIceBlocks.iterator();
                if (!it2.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    BlockPos pos3 = (BlockPos) it2.next();
                    int index = 0;
                    idx = pos3.getX();
                    while (it2.hasNext()) {
                        BlockPos pos4 = (BlockPos) it2.next();
                        index = pos4.getX();
                        if (idx < index) {
                            idx = index;
                        }
                    }
                    int index2 = idx + 1;
                    Iterator it3 = currentIceBlocks.iterator();
                    if (!it3.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        BlockPos pos5 = (BlockPos) it3.next();
                        int index3 = 0;
                        index = pos5.getZ();
                        while (it3.hasNext()) {
                            BlockPos pos6 = (BlockPos) it3.next();
                            index3 = pos6.getZ();
                            if (index > index3) {
                                index = index3;
                            }
                        }
                        Iterator it4 = currentIceBlocks.iterator();
                        if (!it4.hasNext()) {
                            throw new NoSuchElementException();
                        } else {
                            BlockPos pos7 = (BlockPos) it4.next();
                            int index4 = 0;
                            index3 = pos7.getZ();
                            while (it4.hasNext()) {
                                BlockPos pos8 = (BlockPos) it4.next();
                                index4 = pos8.getZ();
                                if (index3 < index4) {
                                    index3 = index4;
                                }
                            }
                            int index5 = index3 + 1;
                            Vec3 vec = new Vec3((double) (x + index2) / 2.0, player2.getY(), (double) (index + index5) / 2.0);
                            double value = (double) (index2 - x);
                            double value2 = (double) (index5 - index);
                            double value3 = Math.sqrt(value * value + value2 * value2) / 2.0;
                            ClosedFloatingPointRange closedFloatingPointRange = RangesKt.rangeTo(value3 + 0.35, value3 + 0.9);
                            if (flag && RETARGET_COOLDOWN.hasElapsed(true)) {
                                Float amount = this.computeBestBreakYaw(vec, (((Number) closedFloatingPointRange.getStart()).doubleValue() + ((Number) closedFloatingPointRange.getEndInclusive()).doubleValue()) / 2.0, doubleVal, doubleVal2);
                                if (amount == null) {
                                    amount = preferredBreakYaw;
                                }
                                preferredBreakYaw = amount;
                            }
                            float amount2 = preferredBreakYaw != null ? preferredBreakYaw : Rotation.COMPANION.resolveRotationSecondary(player2.position(), vec).getYaw();
                            if (CruxStrafeController.canCruxStrafeController(BLOCK_BREAKER, vec, closedFloatingPointRange, amount2, 0.0F, 8, null) && !flag) {
                                preferredBreakYaw = null;
                            }
                        }
                    }
                }
            }
        }
    }

    private Float computeBestBreakYaw(Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            float yaw = Rotation.COMPANION.resolveRotationSecondary(player2.position(), vec).getYaw();
            Iterable iterable = currentIceBlocks;
            Collection list = new ArrayList();
            for (Object item : iterable) {
                BlockPos pos = (BlockPos) item;
                if (!BROKEN_ICE_MARKS.containsKey(pos)) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            Iterable iterable2 = RangesKt.until(0, 8);
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            Iterator it = iterable2.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                list3.add(yaw + (float) idx * 360.0F / (float) 8);
            }
            Iterable iterable3 = (List) list3;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
            for (Object item2 : iterable3) {
                float amount = ((Number) item2).floatValue();
                double value = Math.toRadians((double) amount);
                Vec3 vec2 = vec.add(-Math.sin(value) * doubleVal, doubleVal2, Math.cos(value) * doubleVal);
                Float amount2 = amount;
                Iterable iterable4 = list2;
                Float amount3 = amount2;
                int index;
                if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                    index = 0;
                } else {
                    int index2 = 0;
                    for (Object item3 : iterable4) {
                        BlockPos pos2 = (BlockPos) item3;
                        if (!INSTANCE.findVisibleIceFaces(pos2, vec2, doubleVal3, 6).isEmpty()) {
                            if (++index2 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    index = index2;
                }
                int index3 = index;
                list4.add(TuplesKt.to(amount3, index3));
            }
            Iterable iterable5 = (List) list4;
            Collection list5 = new ArrayList();
            for (Object item4 : iterable5) {
                Pair pair = (Pair) item4;
                if (((Number) pair.getSecond()).intValue() > 0) {
                    list5.add(item4);
                }
            }
            Iterable iterable6 = (List) list5;
            Comparator pairScoreComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpSecond = (Comparable)cmpPair.getSecond();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getSecond());
      });
            Pair pair2 = (Pair) CollectionsKt.maxWithOrNull(iterable6, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            int cmpIdx = (pairScoreComparator).compare(_cmpA2, _cmpB2);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                Pair cmpPair2 = (Pair) _cmpB2;
                Comparable cmpComparable2 = Math.abs(Rotation.COMPANION.resolveFactorAlt(((Number) cmpPair2.getFirst()).floatValue() - (yaw)));
                cmpPair2 = (Pair) _cmpA2;
                Comparable cmpComparable22 = cmpComparable2;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, Math.abs(Rotation.COMPANION.resolveFactorAlt(((Number) cmpPair2.getFirst()).floatValue() - (yaw))));
            }
            return cmpIdx2;
        }));
            return pair2 != null ? (Float) pair2.getFirst() : null;
        }
    }

    private List findVisibleIceFaces(BlockPos pos, Vec3 vec, double doubleVal, int idx) {
        Vec3 vec2 = WorldUtils.centerOf(pos);
        if (vec.distanceTo(vec2) > doubleVal + 1.0) {
            return CollectionsKt.emptyList();
        } else {
            List list = CollectionsKt.emptyList();
            for (Pair pair : ((Iterable<kotlin.Pair>)(FACE_OFFSETS))) {
                Vec3 vec3 = (Vec3) pair.component1();
                List list2 = (List) pair.component2();
                if (!(vec3.dot(vec.subtract(vec2.add(vec3.scale(0.5)))) <= 0.0)) {
                    int index = Math.max(idx, list.size() + 1);
                    ArrayList list3 = new ArrayList(list2.size());
                    Iterator it = list2.iterator();
                    int index2 = 0;
                    while (it.hasNext()) {
                        int index3 = index2++;
                        Vec3 vec4 = (Vec3) it.next();
                        Vec3 vec5 = vec2.add(vec4);
                        if (vec.distanceTo(vec5) <= doubleVal && this.canRaycastHitBlock(vec, vec5, pos, doubleVal)) {
                            list3.add(vec5);
                        }
                        if (list3.size() + list2.size() - 1 - index3 < index) {
                            break;
                        }
                    }
                    if (list3.size() >= index) {
                        list = list3;
                        if (((ArrayList) list).size() == list2.size()) {
                            break;
                        }
                    }
                }
            }
            return list;
        }
    }

    public static List findVisibleIceFacesWithDefaults(FrozilleCruxBehavior frozilleCruxBehavior, BlockPos pos, Vec3 vec, double doubleVal, int idx, int index, Object obj) {
        if ((index & 8) != 0) {
            idx = 1;
        }
        return frozilleCruxBehavior.findVisibleIceFaces(pos, vec, doubleVal, idx);
    }

    private Vec3 averageFaceCenters(List list) {
        Iterable iterable = list;
        Vec3 ZERO = Vec3.ZERO;
        Vec3 vec = ZERO;
        for (Object item : iterable) {
            Vec3 vec2 = (Vec3) item;
            vec = vec.add(vec2);
        }
        return vec.scale(1.0 / (double) list.size());
    }

    private Vec3 selectBestAimPoint(List list, BlockPos pos, Vec3 vec, double doubleVal) {
        Vec3 vec2 = this.averageFaceCenters(list);
        if (this.canRaycastHitBlock(vec, vec2, pos, doubleVal)) {
            return vec2;
        } else {
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Object obj = it.next();
                Object item;
                if (!it.hasNext()) {
                    item = obj;
                } else {
                    Vec3 vec3 = (Vec3) obj;
                    double distSq = vec3.distanceToSqr(vec2);
                    do {
                        Object item2 = it.next();
                        Vec3 vec4 = (Vec3) item2;
                        double distSq2 = vec4.distanceToSqr(vec2);
                        if (Double.compare(distSq, distSq2) > 0) {
                            obj = item2;
                            distSq = distSq2;
                        }
                    } while (it.hasNext());
                    item = obj;
                }
                return (Vec3) item;
            }
        }
    }

    private boolean canRaycastHitBlock(Vec3 vec, Vec3 vec2, BlockPos pos, double doubleVal) {
        Vec3 vec3 = vec.add(vec2.subtract(vec).normalize().scale(doubleVal));
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec3, false, false, false, false, null, 124, null);
        return (blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos)) && (RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, vec, blockHitResult.getLocation(), null, 4, null) == null);
    }

    private Set scanSurroundingIce(CruxBehaviorContext cruxBehaviorContext) {
        final kotlin.jvm.functions.Function1 captured2 = entry -> FrozilleCruxBehavior.isFailedIceExpired((java.util.Map.Entry) entry);
        TRACKED_ICE_MARKS.entrySet().removeIf(((java.util.function.Predicate) arg -> FrozilleCruxBehavior.testFailedPredicate(captured2, arg)));
        final kotlin.jvm.functions.Function1 captured3 = entry -> FrozilleCruxBehavior.isBrokenIceExpired((java.util.Map.Entry) entry);
        FAILED_ICE_MARKS.entrySet().removeIf(((java.util.function.Predicate) arg -> FrozilleCruxBehavior.testBrokenPredicate(captured3, arg)));
        if (!this.isFrozilleFrozen(cruxBehaviorContext)) {
            return SetsKt.emptySet();
        } else {
            BlockPos pos = cruxBehaviorContext.getTargetEntity().blockPosition();
            Iterable keys = TRACKED_ICE_MARKS.keySet();
            Collection set = new HashSet();
            for (Object item : keys) {
                BlockPos pos2 = (BlockPos) item;
                if (INSTANCE.isWithinIceCube(pos2, pos) && INSTANCE.isBreakableIceBlock(pos2)) {
                    set.add(item);
                }
            }
            return (Set) set;
        }
    }

    private boolean isFrozilleFrozen(CruxBehaviorContext cruxBehaviorContext) {
        if (Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(cruxBehaviorContext.getNametagEntity(), null, 1, null), "eyJ0aW1lc3RhbXAiOjE1Mzg5Mzg4MTY2ODksInByb2ZpbGVJZCI6ImVmYWY1NzU3NzgxZTQ3YWViYzE0Y2Q4MmM5MWM3ZjgyIiwicHJvZmlsZU5hbWUiOiJNaW5lU2tpbiIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTRmMDYwNzI1NDYzZjhiMGVjOWE2YzAwOTMwZThkNzJmYTBhYTdjM2RlY2FjODNjMWJlNzU1MzExMjIzNGNkMyJ9fX0=")) {
            return true;
        } else {
            LivingEntity targetEntity = cruxBehaviorContext.getTargetEntity();
            AABB bounds = new AABB(targetEntity.getX() - 1.0, Math.min(targetEntity.getY(), cruxBehaviorContext.getNametagEntity().getY()) - 0.5, targetEntity.getZ() - 1.0, targetEntity.getX() + 1.0, targetEntity.getY() + (double) targetEntity.getBbHeight() + 3.0, targetEntity.getZ() + 1.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(sequence, FrozilleCruxBehavior.ArmorStandEntityPredicate.INSTANCE);
            Iterator it = sequence2.iterator();
            boolean matched;
            while (true) {
                if (!it.hasNext()) {
                    matched = false;
                    break;
                }
                label37: {
                    Object obj = it.next();
                    ArmorStand armorStand = (ArmorStand) obj;
                    Component customName = armorStand.getCustomName();
                    if (customName != null) {
                        String text = customName.getString();
                        if (text != null) {
                            String str = NebulaRuntime.parseTextSecondary(text);
                            if (str != null) {
                                matched = StringsKt.contains(str, "BOOM", true);
                                break label37;
                            }
                        }
                    }
                    matched = false;
                }
                if (matched) {
                    matched = true;
                    break;
                }
            }
            return matched;
        }
    }

    private boolean isWithinIceCube(BlockPos pos, BlockPos pos2) {
        return Math.abs(pos.getX() - pos2.getX()) <= 3 && Math.abs(pos.getY() - pos2.getY()) <= 3 && Math.abs(pos.getZ() - pos2.getZ()) <= 3;
    }

    private boolean isBreakableIceBlock(BlockPos pos) {
        return !FAILED_ICE_MARKS.containsKey(pos) && ICE_BLOCKS.contains(WorldUtils.getBlockStateOrCached(pos).getBlock());
    }

    @Override
    public void onBlockChanged(BlockUpdateEvent.Changed changed) {
        if (ICE_BLOCKS.contains(changed.getNewState().getBlock()) && !ICE_BLOCKS.contains(changed.getOldState().getBlock())) {
            TRACKED_ICE_MARKS.put(changed.getPos().immutable(), KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
        }
    }

    private void stopBreakingIce() {
        BLOCK_BREAKER.updateCruxStrafe();
        if (activeRotation != null) {
            activeRotation.processTarget();
        }
        activeRotation = null;
        isBreakingIce = false;
        breakSessionStartMark = null;
        preferredBreakYaw = null;
        currentIceBlocks = SetsKt.emptySet();
        BROKEN_ICE_MARKS.clear();
    }

    @Override
    public void resetBehavior() {
        this.stopBreakingIce();
        TRACKED_ICE_MARKS.clear();
        FAILED_ICE_MARKS.clear();
    }











    public static final boolean isTrackedIceExpired(Entry entry) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow((TimeMark) entry.getValue()), RETRY_BLOCK_EXPIRY) > 0 || !currentIceBlocks.contains(entry.getKey());
    }

    public static final boolean testTrackedPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final void markIceBroken(BlockPos pos) {
        BROKEN_ICE_MARKS.put(pos, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
    }

    public static final boolean isFailedIceExpired(Entry entry) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow((TimeMark) entry.getValue()), ICE_BREAK_TIMEOUT) > 0;
    }

    public static final boolean testFailedPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean isBrokenIceExpired(Entry entry) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow((TimeMark) entry.getValue()), MOB_COOLDOWN_EXPIRY) > 0;
    }

    public static final boolean testBrokenPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    static {
        Block[] blocks = new Block[] { Blocks.ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.FROSTED_ICE };
        ICE_BLOCKS = SetsKt.setOf(blocks);
        Iterable DIRECTION_ENTRIES = java.util.Arrays.asList(Direction.values());
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(DIRECTION_ENTRIES, 10));
        for (Object item : DIRECTION_ENTRIES) {
            Direction direction = (Direction) item;
            Vec3 vec = new Vec3((double) direction.getStepX(), (double) direction.getStepY(), (double) direction.getStepZ());
            Vec3 vec2 = vec.scale(0.45);
            Iterable sample_steps = FrozilleCruxBehavior.FaceSampleOffsets.getSAMPLE_STEPS();
            Collection list2 = new ArrayList();
            for (Object item2 : sample_steps) {
                double doubleVal = ((Number) item2).doubleValue();
                Iterable sample_steps2 = FrozilleCruxBehavior.FaceSampleOffsets.getSAMPLE_STEPS();
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(sample_steps2, 10));
                for (Object item3 : sample_steps2) {
                    double doubleVal2 = ((Number) item3).doubleValue();
                    list3.add(vec2.add(FrozilleCruxBehavior.FaceSampleOffsets.tangentOffset(direction, doubleVal, doubleVal2)));
                }
                Iterable iterable = (List) list3;
                CollectionsKt.addAll(list2, iterable);
            }
            list.add(TuplesKt.to(vec, (List) list2));
        }
        FACE_OFFSETS = (List) list;
        BLOCK_BREAKER = new CruxStrafeController();
        TRACKED_ICE_MARKS = new HashMap();
        FAILED_ICE_MARKS = new HashMap();
        BROKEN_ICE_MARKS = new HashMap();
        currentIceBlocks = SetsKt.emptySet();
        RETARGET_COOLDOWN = new CooldownTimer(RETARGET_INTERVAL);
    }

    public static final class ArmorStandEntityPredicate implements Function1 {

        public static final FrozilleCruxBehavior.ArmorStandEntityPredicate INSTANCE = new FrozilleCruxBehavior.ArmorStandEntityPredicate();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }



   public final static class FaceSampleOffsets {
      public static final List SAMPLE_STEPS;

      private static final Vec3 computeTangentOffset(Direction direction, double doubleVal, double doubleVal2) {
         return switch (direction.getAxis()) {
            case X -> new Vec3(0.0, doubleVal, doubleVal2);
            case Y -> new Vec3(doubleVal, 0.0, doubleVal2);
            case Z -> new Vec3(doubleVal, doubleVal2, 0.0);
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      public static final List getSAMPLE_STEPS() {
         return SAMPLE_STEPS;
      }

      public static final Vec3 tangentOffset(Direction direction, double doubleVal, double doubleVal2) {
         return computeTangentOffset(direction, doubleVal, doubleVal2);
      }

      static {
         Double[] doubleVals = new Double[]{-0.3, 0.0, 0.3};
         SAMPLE_STEPS = CollectionsKt.listOf(doubleVals);
      }

      
   }
}
