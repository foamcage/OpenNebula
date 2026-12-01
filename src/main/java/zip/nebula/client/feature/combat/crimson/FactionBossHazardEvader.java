package zip.nebula.client.feature.combat.crimson;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class FactionBossHazardEvader {


    public final String label;

    public TimeMark lastMarkedAt;

    public Vec3 targetPosition;

    public final Map entriesByKey;

    public FactionBossHazardEvader.HazardKind hazardKind;

    public BlockPos targetPos;

    public final Set trackedSet;

    public final Map activeEntriesByKey;

    public int counter;

    public boolean active;

    public RotationHandle rotationHandle;


    public static final List ITEMS;

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);

    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);

    public static final Vec3 TARGET_POSITION = new Vec3(-180.5, 105.0, -859.5);

    public static final List ACTIVE_ITEMS;

    public FactionBossHazardEvader(String label2) {
        this.label = label2;
        this.entriesByKey = new LinkedHashMap();
        this.trackedSet = new LinkedHashSet();
        this.activeEntriesByKey = new LinkedHashMap();
    }

    private boolean hasHazardEvader() {
        boolean flag;
        if (this.lastMarkedAt != null) {
            TimeMark lastMarkedAt2 = this.lastMarkedAt;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(lastMarkedAt2), TIMEOUT_DURATION) < 0;
        } else {
            flag = false;
        }
        return flag;
    }

    public final boolean shouldHazardEvader() {
        if (!this.hasHazardEvader()) {
            Iterable values = this.entriesByKey.values();
            boolean flag;
            if (values instanceof Collection && ((Collection) values).isEmpty()) {
                flag = false;
            } else {
                label46: {
                    for (Object item : values) {
                        TimeMark timeMark = (TimeMark) item;
                        if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), ACTIVE_TIMEOUT_DURATION) < 0) {
                            flag = true;
                            break label46;
                        }
                    }
                    flag = false;
                }
            }
            if (!flag) {
                return false;
            }
        }
        return true;
    }

    public final void handleBlockPos(BlockPos pos, BlockState blockState, BlockState blockState2) {
        if (pos.getY() == 104 && !(WorldUtils.horizontalDistance(Vec3.atBottomCenterOf(pos), TARGET_POSITION) > 24.0)) {
            if (Objects.equals(blockState2.getBlock(), Blocks.REDSTONE_BLOCK) || Objects.equals(blockState.getBlock(), Blocks.REDSTONE_BLOCK)) {
                if (!this.hasHazardEvader()) {
                    NebulaChatLogger.logText(this.label, "Boom: redstone came up through the floor at " + pos.toShortString());
                    this.targetPosition = null;
                }
                this.lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            }
            BlockPos pos2 = pos.immutable();
            if (!this.canBlockStateSerializer(blockState2)) {
                if (this.canBlockStateSerializer(blockState)) {
                    this.entriesByKey.remove(pos2);
                }
            } else {
                Map entriesByKey2 = this.entriesByKey;
                boolean flag;
                if (entriesByKey2.isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = entriesByKey2.entrySet().iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Entry entry = (Entry) it.next();
                        BlockPos key = (BlockPos) entry.getKey();
                        TimeMark value = (TimeMark) entry.getValue();
                        if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(value), ACTIVE_TIMEOUT_DURATION) < 0 && Math.abs(key.getX() - pos2.getX()) <= 2 && Math.abs(key.getZ() - pos2.getZ()) <= 2) {
                            flag = true;
                            break;
                        }
                    }
                }
                boolean matched = flag;
                if (!matched) {
                    String label2 = this.label;
                    int x = pos2.getX();
                    int z = pos2.getZ();
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    String str;
                    if (player != null) {
                        LocalPlayer player2 = player;
                        int idx = z;
                        int index = x;
                        String text = label2;
                        String text2 = "%.1f";
                        Object[] objs = new Object[] { WorldUtils.horizontalDistance(Vec3.atBottomCenterOf(pos2), player2.position()) };
                        String text3 = ", " + String.format(text2, objs) + " from the player";
                        label2 = text;
                        x = index;
                        z = idx;
                        str = text3;
                    } else {
                        str = null;
                    }
                    if (str == null) {
                        str = "";
                    }
                    String text4 = str;
                    int index2 = z;
                    int index3 = x;
                    NebulaChatLogger.logText(label2, "Lasers: a patch came up at " + index3 + ", " + index2 + text4);
                }
                this.entriesByKey.put(pos2, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
            }
        }
    }

    public final void setLivingEntity(LivingEntity livingEntity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            final kotlin.jvm.functions.Function1 captured1 = timeMark -> FactionBossHazardEvader.canTimeMark((kotlin.time.TimeMark) timeMark);
            this.entriesByKey.values().removeIf(((java.util.function.Predicate) arg -> FactionBossHazardEvader.dispatchHandlerCallback(captured1, arg)));
            Vec3 vec = player2.position();
            if (!this.active) {
                this.active = true;
                String label2 = this.label;
                String str = "%.2f";
                Object[] objs = new Object[] { livingEntity.getY() };
                String formatted = String.format(str, objs);
                str = "%.1f";
                objs = new Object[] { WorldUtils.horizontalDistance(vec, livingEntity.position()) };
                NebulaChatLogger.logText(label2, "Dodging with the boss at y " + formatted + ", " + String.format(str, objs) + " from the player");
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                }
            }
            this.handleLivingEntity(livingEntity);
            if (this.hasHazardEvader() && this.targetPosition == null) {
                this.targetPosition = new Vec3(livingEntity.getX(), TARGET_POSITION.y, livingEntity.getZ());
            }
            Vec3 targetPosition2 = this.targetPosition;
            Vec3 vec2 = this.hasHazardEvader() ? targetPosition2 : null;
            if (this.hazardKind != null && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                this.hazardKind = null;
            }
            if (this.hazardKind == FactionBossHazardEvader.HazardKind.LASER) {
                boolean flag;
                if (this.targetPos != null) {
                    BlockPos targetPos2 = this.targetPos;
                    flag = this.canPosition(WorldUtils.topCenterOf(targetPos2), 0.8);
                } else {
                    flag = false;
                }
                if (flag) {
                    NebulaChatLogger.logText(this.label, "A patch came up where the step was going, choosing again");
                    this.updateHazardEvader();
                }
            }
            if (vec2 != null && this.hazardKind != FactionBossHazardEvader.HazardKind.BOOM && WorldUtils.horizontalDistance(vec, vec2) < 11.0 && !this.hasHazardKind(FactionBossHazardEvader.HazardKind.BOOM)) {
                this.updateHazardEvader();
                this.handlePosition(vec, vec2);
            } else {
                if (this.hazardKind == null && this.canPosition(vec, 0.8) && !this.hasHazardKind(FactionBossHazardEvader.HazardKind.LASER)) {
                    this.handlePosition(vec, livingEntity, vec2);
                }
            }
        }
    }

    private void handleLivingEntity(LivingEntity livingEntity) {
        if (!ActionLockRegistry.INSTANCE.isRotationBlocked() && (!(this.rotationHandle != null) || (!this.rotationHandle.isStateSecondary()))) {
            this.rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(livingEntity, 0.85, 64.0), new AimSettings(0.0, false, false, null, null, null, 63, null), false, 4, null);
        }
    }

    private void handlePosition(Vec3 vec, Vec3 vec2) {
        Iterable iterable = ACTIVE_ITEMS;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            if (!this.trackedSet.contains(pos) && !this.canPosition(WorldUtils.topCenterOf(pos), 1.3)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        Iterable iterable2 = list2;
        Collection list3 = new ArrayList();
        for (Object item2 : iterable2) {
            BlockPos pos2 = (BlockPos) item2;
            if (WorldUtils.horizontalDistance(WorldUtils.topCenterOf(pos2), vec2) >= 11.5) {
                list3.add(item2);
            }
        }
        iterable2 = (List) list3;
        Iterator it = iterable2.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
                obj = item3;
            } else {
                BlockPos pos3 = (BlockPos) item3;
                double distance = WorldUtils.topCenterOf(pos3).distanceTo(vec);
                do {
                    Object item4 = it.next();
                    BlockPos pos4 = (BlockPos) item4;
                    double distance2 = WorldUtils.topCenterOf(pos4).distanceTo(vec);
                    if (Double.compare(distance, distance2) > 0) {
                        item3 = item4;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = item3;
            }
        }
        obj = (BlockPos) obj;
        if ((BlockPos) obj == null) {
            Iterable iterable3 = list2;
            Iterator it2 = iterable3.iterator();
            if (!it2.hasNext()) {
                obj = null;
            } else {
                Object item5 = it2.next();
                if (!it2.hasNext()) {
                    obj = item5;
                } else {
                    BlockPos pos5 = (BlockPos) item5;
                    double horizDist = WorldUtils.horizontalDistance(WorldUtils.topCenterOf(pos5), vec2);
                    do {
                        Object item6 = it2.next();
                        BlockPos pos6 = (BlockPos) item6;
                        double horizDist2 = WorldUtils.horizontalDistance(WorldUtils.topCenterOf(pos6), vec2);
                        if (Double.compare(horizDist, horizDist2) < 0) {
                            item5 = item6;
                            horizDist = horizDist2;
                        }
                    } while (it2.hasNext());
                    obj = item5;
                }
            }
            obj = (BlockPos) obj;
            if ((BlockPos) obj == null) {
                this.recordHazardKind(FactionBossHazardEvader.HazardKind.BOOM, "No spot out of the boom left to walk to");
                return;
            }
        }
        BlockPos pos7 = (BlockPos) obj;
        String str = "%.1f";
        Object[] objs = new Object[] { WorldUtils.horizontalDistance(WorldUtils.topCenterOf(pos7), vec2) };
        String formatted = String.format(str, objs);
        FactionBossHazardEvader.HazardKind BOOM = FactionBossHazardEvader.HazardKind.BOOM;
        String text = "%.1f";
        Object[] objs2 = new Object[] { WorldUtils.horizontalDistance(vec, vec2) };
        String formatted2 = String.format(text, objs2);
        String text2 = pos7.toShortString();
        String text3 = formatted2;
        this.handleBlockPosAlt(pos7, BOOM, "Walking out of the boom, " + text3 + " from its middle, to " + text2 + " (" + formatted + " out)");
    }

    private void handlePosition(Vec3 vec, LivingEntity livingEntity, Vec3 vec2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 vec3 = new Vec3(livingEntity.getX() - vec.x, 0.0, livingEntity.getZ() - vec.z);
        Vec3 vec4 = vec3.horizontalDistance() > 0.5 ? vec3.normalize() : Vec3.directionFromRotation(0.0F, player.getYRot());
        vec4 = new Vec3(vec4.z, 0.0, -vec4.x);
        Object list;
        if (this.counter == 0) {
            Integer[] intVals = new Integer[] { 1, -1 };
            list = CollectionsKt.listOf(intVals);
        } else {
            Integer[] intVals2 = new Integer[] { -this.counter, this.counter };
            list = CollectionsKt.listOf(intVals2);
        }
        List list2 = ((List) list);
        Iterable iterable = ITEMS;
        Collection list3 = new ArrayList();
        for (Object item : iterable) {
            int idx = ((Number) item).intValue();
            Iterable iterable2 = list2;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item2 : iterable2) {
                int index = ((Number) item2).intValue();
                list4.add(TuplesKt.to(index, vec.add(vec4.scale((double) index * (double) idx))));
            }
            Iterable iterable3 = (List) list4;
            CollectionsKt.addAll(list3, iterable3);
        }
        List list5 = (List) list3;
        Iterable iterable4 = ITEMS;
        int index2 = 0;
        Collection list6 = new ArrayList();
        int index3 = 0;
        for (Object item3 : iterable4) {
            int index4 = ((Number) item3).intValue();
            Iterable iterable5 = RangesKt.until(0, 16);
            Collection list7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));
            Iterator it = iterable5.iterator();
            while (it.hasNext()) {
                int index5 = ((IntIterator) it).nextInt();
                double value = (Math.PI * 2) * (double) index5 / (double) 16;
                list7.add(TuplesKt.to(0, vec.add(Math.cos(value) * (double) index4, 0.0, Math.sin(value) * (double) index4)));
            }
            Iterable iterable6 = (List) list7;
            CollectionsKt.addAll(list6, iterable6);
        }
        Iterable iterable7 = (List) list6;
        index2 = 0;
        List list8 = CollectionsKt.sortedWith(iterable7, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            Pair cmpPair = (Pair) _cmpA1;
            Vec3 cmpVec = (Vec3) cmpPair.component2();
            Comparable cmpComparable = cmpVec.distanceTo((vec));
            cmpPair = (Pair) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            cmpVec = (Vec3) cmpPair.component2();
            return ComparisonsKt.compareValues(cmpComparable2, cmpVec.distanceTo((vec)));
        }));
        Iterable iterable8 = CollectionsKt.plus(list5, list8);
        Collection list9 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable8, 10));
        for (Object item4 : iterable8) {
            Pair pair = (Pair) item4;
            int index6 = ((Number) pair.component1()).intValue();
            Vec3 vec5 = (Vec3) pair.component2();
            list9.add(TuplesKt.to(index6, BlockPos.containing(vec5.x, 104.0, vec5.z)));
        }
        Iterable iterable9 = (List) list9;
        Iterator it2 = iterable9.iterator();
        list = null;
        while (it2.hasNext()) {
            Object obj = it2.next();
            Pair pair2 = (Pair) obj;
            BlockPos pos = (BlockPos) pair2.component2();
            if (!this.trackedSet.contains(pos) && this.canBlockPos(pos) && this.isPosition(WorldUtils.topCenterOf(pos), vec2)) {
                list = obj;
                break;
            }
        }
        Object pair3 = (list);
        if ((kotlin.Pair)(list) == null) {
            FactionBossHazardEvader.HazardKind LASER = FactionBossHazardEvader.HazardKind.LASER;
            String str = "%.1f, %.1f";
            Object[] objs = new Object[] { vec.x, vec.z };
            this.recordHazardKind(LASER, "Lasers: no clear spot around " + String.format(str, objs) + ", staying");
        } else {
            Pair pair4 = ((Pair) pair3);
            index2 = ((Number) pair4.component1()).intValue();
            BlockPos pos2 = (BlockPos) pair4.component2();
            if (index2 != 0) {
                this.counter = index2;
            }
            String text = index2 > 0 ? "left" : (index2 < 0 ? "right" : "away");
            index3 = MathKt.roundToInt(WorldUtils.horizontalDistance(WorldUtils.topCenterOf(pos2), vec));
            FactionBossHazardEvader.HazardKind LASER2 = FactionBossHazardEvader.HazardKind.LASER;
            String text2 = "%.1f, %.1f";
            Object[] objs2 = new Object[] { vec.x, vec.z };
            String formatted = String.format(text2, objs2);
            int z = pos2.getZ();
            int x = pos2.getX();
            String text3 = formatted;
            this.handleBlockPosAlt(pos2, LASER2, "Lasers: a patch is under the player at " + text3 + ", stepping " + index3 + " blocks " + text + " to " + x + ", " + z);
        }
    }

    private boolean isPosition(Vec3 vec, Vec3 vec2) {
        return !this.canPosition(vec, 1.3) && (vec2 == null || WorldUtils.horizontalDistance(vec, vec2) >= 11.5);
    }

    private boolean canBlockPos(BlockPos pos) {
        return !WorldUtils.getBlockStateOrCached(pos).getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty() && PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.topCenterOf(pos));
    }

    private boolean canPosition(Vec3 vec, double doubleVal) {
        Iterable keys = this.entriesByKey.keySet();
        boolean flag;
        if (keys instanceof Collection && ((Collection) keys).isEmpty()) {
            flag = false;
        } else {
            Iterator it = keys.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                if (Math.abs(vec.x - (double) pos.getX() - 0.5) < 0.5 + doubleVal && Math.abs(vec.z - (double) pos.getZ() - 0.5) < 0.5 + doubleVal) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    private void handleBlockPosAlt(BlockPos targetPos2, FactionBossHazardEvader.HazardKind hazardKind2, String str2) {
        NebulaChatLogger.logText(this.label, str2);
        this.hazardKind = hazardKind2;
        this.targetPos = targetPos2;
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(targetPos2);
        WalkSettings walkSettings = new WalkSettings(true);
        List list = this.collectItems();
        Runnable task = () -> FactionBossHazardEvader.handleFactionBossHazardEvader(this, targetPos2);
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FactionBossHazardEvader.handleFactionBossHazardEvader(this, targetPos2, hazardKind2, (java.lang.String) str)), 0.4, walkSettings, list, false), null, 10, null);
    }

    private List collectItems() {
        Set set = CollectionsKt.toMutableSet(this.entriesByKey.keySet());
        List list = new ArrayList();
        while (!set.isEmpty()) {
            BlockPos pos = (BlockPos) CollectionsKt.first(set);
            set.remove(pos);
            BlockPos[] posArr = new BlockPos[] { pos };
            List list2 = CollectionsKt.mutableListOf(posArr);
            int idx = 0;
            while (idx < list2.size()) {
                BlockPos pos2 = (BlockPos) list2.get(idx++);
                for (int i = -1; i < 2; i++) {
                    for (int j = -1; j < 2; j++) {
                        BlockPos pos3 = pos2.offset(i, 0, j);
                        if (set.remove(pos3)) {
                            list2.add(pos3);
                        }
                    }
                }
            }
            double value = 0.8;
            Collection collection = list;
            Iterator it = list2.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            BlockPos pos4 = (BlockPos) it.next();
            int index = 0;
            int x = pos4.getX();
            while (it.hasNext()) {
                BlockPos pos5 = (BlockPos) it.next();
                index = pos5.getX();
                if (x > index) {
                    x = index;
                }
            }
            double value2 = (double) x - value;
            Iterable iterable = list2;
            double value3 = 104.5;
            double value4 = value2;
            it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            pos4 = (BlockPos) it.next();
            int index2 = 0;
            int z = pos4.getZ();
            while (it.hasNext()) {
                BlockPos pos6 = (BlockPos) it.next();
                index2 = pos6.getZ();
                if (z > index2) {
                    z = index2;
                }
            }
            double value5 = (double) z - value;
            iterable = list2;
            double value6 = value5;
            it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            pos4 = (BlockPos) it.next();
            int index3 = 0;
            int x2 = pos4.getX();
            while (it.hasNext()) {
                BlockPos pos7 = (BlockPos) it.next();
                index3 = pos7.getX();
                if (x2 < index3) {
                    x2 = index3;
                }
            }
            double value7 = (double) (x2 + 1) + value;
            iterable = list2;
            double value8 = 107.0;
            double value9 = value7;
            it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            pos4 = (BlockPos) it.next();
            int index4 = 0;
            int z2 = pos4.getZ();
            while (it.hasNext()) {
                BlockPos pos8 = (BlockPos) it.next();
                index4 = pos8.getZ();
                if (z2 < index4) {
                    z2 = index4;
                }
            }
            double value10 = (double) (z2 + 1) + value;
            AABB bounds = new AABB(value4, value3, value6, value9, value8, value10);
            collection.add(new SpatialRegion.Box(bounds));
        }
        return list;
    }

    private void recordHazardKind(FactionBossHazardEvader.HazardKind hazardKind2, String str) {
        NebulaChatLogger.logText(this.label, str);
        this.activeEntriesByKey.put(hazardKind2, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
    }

    private boolean hasHazardKind(FactionBossHazardEvader.HazardKind hazardKind2) {
        TimeMark timeMark = (TimeMark) this.activeEntriesByKey.get(hazardKind2);
        boolean flag;
        if (timeMark != null) {
            TimeMark timeMark2 = timeMark;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), CURRENT_TIMEOUT_DURATION) < 0;
        } else {
            flag = false;
        }
        return flag;
    }

    private boolean canBlockStateSerializer(BlockState blockState) {
        return Objects.equals(blockState.getBlock(), Blocks.NETHER_BRICKS) || Objects.equals(blockState.getBlock(), Blocks.SEA_LANTERN);
    }

    private void updateHazardEvader() {
        if (this.hazardKind != null && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        this.hazardKind = null;
        this.targetPos = null;
    }

    public final void updateHazardEvaderNow() {
        if (this.active) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                String label2 = this.label;
                String str = "%.1f, %.1f";
                Object[] objs = new Object[] { player2.getX(), player2.getZ() };
                NebulaChatLogger.logText(label2, "Out of the attacks at " + String.format(str, objs) + ", back to the fight");
            }
            this.updateHazardEvaderSafe();
        }
    }

    private void updateHazardEvaderSafe() {
        this.updateHazardEvader();
        if (this.rotationHandle != null) {
            this.rotationHandle.processTarget();
        }
        this.rotationHandle = null;
        this.active = false;
        this.counter = 0;
        this.trackedSet.clear();
        this.activeEntriesByKey.clear();
    }

    public final void resetHazardEvader() {
        this.updateHazardEvaderSafe();
        this.lastMarkedAt = null;
        this.targetPosition = null;
        this.entriesByKey.clear();
    }

    public static final boolean canTimeMark(TimeMark timeMark) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), ACTIVE_TIMEOUT_DURATION) >= 0;
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final void handleFactionBossHazardEvader(FactionBossHazardEvader factionBossHazardEvader, BlockPos pos) {
        if (Objects.equals(factionBossHazardEvader.targetPos, pos)) {
            factionBossHazardEvader.hazardKind = null;
        }
    }

    public static final Unit handleFactionBossHazardEvader(FactionBossHazardEvader factionBossHazardEvader, BlockPos pos, FactionBossHazardEvader.HazardKind hazardKind2, String str) {
        if (Objects.equals(factionBossHazardEvader.targetPos, pos)) {
            String label2 = factionBossHazardEvader.label;
            String text = hazardKind2.name().toLowerCase(Locale.ROOT);
            String text2 = pos.toShortString();
            String text3 = text;
            NebulaChatLogger.logText(label2, "The " + text3 + " walk to " + text2 + " failed: " + str);
            factionBossHazardEvader.trackedSet.add(pos);
            factionBossHazardEvader.hazardKind = null;
        }
        return Unit.INSTANCE;
    }

    static {
        Integer[] intVals = new Integer[] { 3, 4, 5, 6 };
        ITEMS = CollectionsKt.listOf(intVals);
        BlockPos[] posArr = new BlockPos[] { new BlockPos(-167, 104, -860), new BlockPos(-171, 104, -852), new BlockPos(-181, 104, -846), new BlockPos(-190, 104, -850), new BlockPos(-193, 104, -863), new BlockPos(-190, 104, -869), new BlockPos(-183, 104, -872), new BlockPos(-171, 104, -868) };
        ACTIVE_ITEMS = CollectionsKt.listOf(posArr);
    }



    public static enum HazardKind {

        BOOM, LASER;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
