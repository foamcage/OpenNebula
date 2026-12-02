package zip.nebula.client.feature.slayer.inferno;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
import zip.nebula.client.feature.slayer.InfernoMover;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
public final class InfernoWaitController {

    public static final InfernoWaitController INSTANCE = new InfernoWaitController();

    public static final WalkPathExecutor.Controls entry = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);

    public static final Color color = ColorUtil.withAlpha(Color.GREEN, 60);

    public static final Color secondaryColor = ColorUtil.withAlpha(Color.GREEN, 200);

    public static InfernoWaitController.Hop secondaryEntry;

    public static long timestamp;

    public static InfernoWaitController.Hop altEntry;

    public static InfernoWaitController.MarginState fallbackEntry;

    public static long TIMESTAMP = -1L;

    public static List items;

    public static String text;

    public final WalkPathExecutor.Controls getEntry() {
        return entry;
    }

    public final boolean isSecondaryEntry() {
        return secondaryEntry != null;
    }

    public final InfernoWaitController.MarginState resolveTimestamp(Vec3 vec) {
        if (TIMESTAMP != InfernoBossController.INSTANCE.getTimestamp()) {
            TIMESTAMP = InfernoBossController.INSTANCE.getTimestamp();
            fallbackEntry = this.resolveEntry(vec);
        }
        return fallbackEntry;
    }

    public final WalkPathExecutor.Controls resolveSecondaryEntry(Vec3 vec) {
        InfernoWaitController.Hop hop = secondaryEntry;
        if (hop != null) {
            int idx = (int) (InfernoBossController.INSTANCE.getTimestamp() - timestamp);
            if (INSTANCE.canHandleEntry(hop, idx)) {
                return hop.resolveRun(idx);
            } else {
                secondaryEntry = null;
                return null;
            }
        } else {
            InfernoWaitController.MarginState marginState = this.resolveTimestamp(vec);
            if (marginState == null) {
                return null;
            } else {
                InfernoWaitController.MarginState marginState2 = marginState;
                altEntry = marginState2.getEntry();
                items = marginState2.getItems();
                if (marginState2.getCount() > 0) {
                    String str = "wait " + marginState2.getEntry();
                    int count = marginState2.getCount();
                    String text2 = marginState2.getText();
                    InfernoWaitController.Hop entry2 = marginState2.getEntry();
                    int index = count;
                    this.updateText(str, "waiting " + index + "t to " + entry2 + " (" + text2 + ")");
                    return entry;
                } else {
                    secondaryEntry = marginState2.getEntry();
                    timestamp = InfernoBossController.INSTANCE.getTimestamp();
                    this.updateText("hop " + timestamp, marginState2.getEntry() + " (" + marginState2.getText() + ")");
                    return marginState2.getEntry().resolveRun(0);
                }
            }
        }
    }

    public final void setItems(Render3DEvent render3DEvent) {
        if (items != null) {
            List list = items;
            WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list, secondaryColor, 2.0, false);
            WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, WorldUtils.boxAround((Vec3) CollectionsKt.last(list), 0.3, 0.0, 0.3), color, secondaryColor, 1.5, false, false);
        }
    }

    public final void updateSecondaryEntry() {
        secondaryEntry = null;
        altEntry = null;
        fallbackEntry = null;
        TIMESTAMP = -1L;
        items = null;
        text = null;
    }

    private boolean canHandleEntry(InfernoWaitController.Hop hop, int idx) {
        boolean flag = MinecraftAccessor.getPlayer().onGround();
        if (idx == hop.getRun() + 1 && flag) {
            NebulaChatLogger.logText("Inferno Hop", hop + " didn't leave the ground");
            return false;
        } else {
            return idx <= hop.getRun() || idx <= 30 && !flag;
        }
    }

    private InfernoWaitController.MarginState resolveEntry(Vec3 vec) {
        if (InfernoHazardTracker.INSTANCE.getValue() == null) {
            return null;
        } else {
            Object customTraceResult = this.resolveEntry(SlayerFootworkController.COMPANION.getPosition(), vec);
            if (customTraceResult == null) {
                return null;
            } else {
                InfernoMovementSimulator.CustomTraceResult customTraceResult2 = ((InfernoMovementSimulator.CustomTraceResult) customTraceResult);
                int count = customTraceResult2.getPathPoints().size();
                AABB boundingBox = customTraceResult2.getFinalState().getBoundingBox();
                Iterable intRange = new IntRange(count, 16);
                Iterator it = intRange.iterator();
                customTraceResult = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        int idx = ((Number) obj).intValue();
                        if (!InfernoHazardTracker.INSTANCE.isBoundingBox(boundingBox, boundingBox, idx + 1)) {
                            continue;
                        }
                        customTraceResult = obj;
                        break;
                    }
                Object intVal = (customTraceResult);
                if ((java.lang.Integer)(customTraceResult) == null) {
                    return null;
                } else {
                    int index = ((Integer) intVal);
                    Iterable intRange2 = new IntRange(index + 1, index + 30);
                    Iterator it2 = intRange2.iterator();
                    customTraceResult = null;
                    while (it2.hasNext()) {
                            Object item5 = it2.next();
                            int index2 = ((Number) item5).intValue();
                            if (InfernoHazardTracker.INSTANCE.isBoundingBox(boundingBox, boundingBox, index2 + 1)) {
                                continue;
                            }
                            customTraceResult = item5;
                            break;
                        }
                    int index3 = (java.lang.Integer)(customTraceResult) != null ? (java.lang.Integer)(customTraceResult) : index + 30;
                    List list = this.resolveItems(customTraceResult2.getFinalState());
                    Iterable iterable = list;
                    Collection list2 = new ArrayList();
                    for (Object item : iterable) {
                        InfernoWaitController.Hop hop = (InfernoWaitController.Hop) item;
                        InfernoWaitController.MarginState marginState = INSTANCE.resolveEntry(hop, INSTANCE.resolveEntry(customTraceResult2.getFinalState(), vec, hop), customTraceResult2, index, index3);
                        if (marginState != null) {
                            InfernoWaitController.MarginState marginState2 = marginState;
                            list2.add(marginState2);
                        }
                    }
                    List list3 = (List) list2;
                    Iterable iterable2 = list3;
                    Collection list4 = new ArrayList();
                    for (Object item2 : iterable2) {
                        InfernoWaitController.MarginState marginState3 = (InfernoWaitController.MarginState) item2;
                        if (marginState3.isSecondaryEnabled()) {
                            list4.add(item2);
                        }
                    }
                    List list5 = (List) list4;
                    Iterable iterable3 = list5;
                    Collection list6 = new ArrayList();
                    for (Object item3 : iterable3) {
                        InfernoWaitController.MarginState marginState4 = (InfernoWaitController.MarginState) item3;
                        if (marginState4.getSecondaryCount() >= 2) {
                            list6.add(item3);
                        }
                    }
                    List list7 = (List) list6;
                    Iterable iterable4 = list7;
                    Collection list8 = new ArrayList();
                    int index4 = 0;
                    for (Object item4 : iterable4) {
                        InfernoWaitController.MarginState marginState5 = (InfernoWaitController.MarginState) item4;
                        if (marginState5.isEnabled()) {
                            list8.add(item4);
                        }
                    }
                    Iterable iterable5 = (List) list8;
                    Iterator it3 = iterable5.iterator();
                    if (!it3.hasNext()) {
                        customTraceResult = null;
                    } else {
                        Object item6 = it3.next();
                        if (!it3.hasNext()) {
                            customTraceResult = item6;
                        } else {
                            InfernoWaitController.MarginState marginState6 = (InfernoWaitController.MarginState) item6;
                            index4 = this.resolveAltEntry(marginState6);
                            do {
                                Object item7 = it3.next();
                                InfernoWaitController.MarginState marginState7 = (InfernoWaitController.MarginState) item7;
                                int index5 = this.resolveAltEntry(marginState7);
                                if (index4 < index5) {
                                    item6 = item7;
                                    index4 = index5;
                                }
                            } while (it3.hasNext());
                            customTraceResult = item6;
                        }
                    }
                    Object marginState8 = (customTraceResult);
                    if ((InfernoWaitController.MarginState)(customTraceResult) == null) {
                        Iterable iterable6 = list7;
                        Iterator it4 = iterable6.iterator();
                        if (!it4.hasNext()) {
                            customTraceResult = null;
                        } else {
                            Object item8 = it4.next();
                            if (!it4.hasNext()) {
                                customTraceResult = item8;
                            } else {
                                InfernoWaitController.MarginState marginState9 = (InfernoWaitController.MarginState) item8;
                                int index6 = this.resolveAltEntry(marginState9);
                                do {
                                    Object item9 = it4.next();
                                    InfernoWaitController.MarginState marginState10 = (InfernoWaitController.MarginState) item9;
                                    int index7 = this.resolveAltEntry(marginState10);
                                    if (index6 < index7) {
                                        item8 = item9;
                                        index6 = index7;
                                    }
                                } while (it4.hasNext());
                                customTraceResult = item8;
                            }
                        }
                        marginState8 = (customTraceResult);
                        if ((InfernoWaitController.MarginState)(customTraceResult) == null) {
                            Iterable iterable7 = list5;
                            Iterator it5 = iterable7.iterator();
                            if (!it5.hasNext()) {
                                customTraceResult = null;
                            } else {
                                Object item10 = it5.next();
                                if (!it5.hasNext()) {
                                    customTraceResult = item10;
                                } else {
                                    InfernoWaitController.MarginState marginState11 = (InfernoWaitController.MarginState) item10;
                                    int index8 = this.resolveAltEntry(marginState11);
                                    do {
                                        Object item11 = it5.next();
                                        InfernoWaitController.MarginState marginState12 = (InfernoWaitController.MarginState) item11;
                                        int index9 = this.resolveAltEntry(marginState12);
                                        if (index8 < index9) {
                                            item10 = item11;
                                            index8 = index9;
                                        }
                                    } while (it5.hasNext());
                                    customTraceResult = item10;
                                }
                            }
                            marginState8 = (customTraceResult);
                            if ((InfernoWaitController.MarginState)(customTraceResult) == null) {
                                Iterable iterable8 = list3;
                                Iterator it6 = iterable8.iterator();
                                if (!it6.hasNext()) {
                                    customTraceResult = null;
                                } else {
                                    Object item12 = it6.next();
                                    if (!it6.hasNext()) {
                                        customTraceResult = item12;
                                    } else {
                                        InfernoWaitController.MarginState marginState13 = (InfernoWaitController.MarginState) item12;
                                        int altCount = marginState13.getAltCount();
                                        do {
                                            Object item13 = it6.next();
                                            InfernoWaitController.MarginState marginState14 = (InfernoWaitController.MarginState) item13;
                                            int altCount2 = marginState14.getAltCount();
                                            if (altCount > altCount2) {
                                                item12 = item13;
                                                altCount = altCount2;
                                            }
                                        } while (it6.hasNext());
                                        customTraceResult = item12;
                                    }
                                }
                                marginState8 = (customTraceResult);
                            }
                        }
                    }
                    InfernoWaitController.MarginState marginState15 = ((InfernoWaitController.MarginState) marginState8);
                    if (marginState15 == null) {
                        this.updateText("none", "no hop of " + list.size() + " for the beam in " + index + "t");
                    }
                    InfernoWaitController.MarginState marginState16;
                    if (marginState15 != null) {
                        marginState16 = new InfernoWaitController.MarginState(marginState15.getEntry(), marginState15.getItems(), count + marginState15.getCount(), marginState15.getSecondaryCount(), marginState15.getAltCount(), marginState15.isEnabled());
                    } else {
                        marginState16 = null;
                    }
                    return marginState16;
                }
            }
        }
    }

    private int resolveAltEntry(InfernoWaitController.MarginState marginState) {
        return marginState.getSecondaryCount() + (Objects.equals(marginState.getEntry(), altEntry) ? 1 : 0);
    }

    private InfernoMovementSimulator.CustomTraceResult resolveEntry(PlayerPhysicsSimulator playerPhysicsSimulator2, Vec3 vec) {
        if (this.canHandlePosition(playerPhysicsSimulator2)) {
            return new InfernoMovementSimulator.CustomTraceResult(CollectionsKt.emptyList(), playerPhysicsSimulator2, null);
        } else {
            InfernoMovementSimulator.CustomTraceResult customTraceResult = InfernoMovementSimulator.INSTANCE.simulateCustomPath(playerPhysicsSimulator2, vec, 12, ((kotlin.jvm.functions.Function1) number -> InfernoWaitController.resolveEntryAlt(KotlinReflectBridge.unboxInt(number))), ((kotlin.jvm.functions.Function2) (playerPhysicsSimulator, number) -> InfernoWaitController.canHandlePosition((PlayerPhysicsSimulator) playerPhysicsSimulator, KotlinReflectBridge.unboxInt(number))));
            return customTraceResult.getFailureReason() == null && INSTANCE.canHandlePosition(customTraceResult.getFinalState()) ? customTraceResult : null;
        }
    }

    private boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
        return playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() < 0.01;
    }

    private InfernoMovementSimulator.CustomTraceResult resolveEntry(PlayerPhysicsSimulator playerPhysicsSimulator2, Vec3 vec, InfernoWaitController.Hop hop) {
        return InfernoMovementSimulator.INSTANCE.simulateCustomPath(playerPhysicsSimulator2, vec, 30, ((kotlin.jvm.functions.Function1) (_a0) -> ((InfernoWaitController.Hop) (hop)).resolveRun(KotlinReflectBridge.unboxInt(_a0))), ((kotlin.jvm.functions.Function2) (playerPhysicsSimulator, number) -> InfernoWaitController.canHandleEntry(hop, (PlayerPhysicsSimulator) playerPhysicsSimulator, KotlinReflectBridge.unboxInt(number))));
    }

    private List resolveItems(PlayerPhysicsSimulator playerPhysicsSimulator) {
        InfernoWaitController.Hop hop = new InfernoWaitController.Hop(0, 0, 0, 0);
        Vec3 vec = InfernoHazardTracker.INSTANCE.resolvePosition(playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceInternal());
        if (vec == null) {
            return CollectionsKt.listOf(hop);
        } else {
            Vec3 vec2 = vec;
            double value = Math.toDegrees(Math.atan2(vec2.z, vec2.x));
            Pair pair = this.resolveEntryAlt(playerPhysicsSimulator, value);
            int idx = ((Number) pair.component1()).intValue();
            int index = ((Number) pair.component2()).intValue();
            Pair pair2 = this.resolveEntryAlt(playerPhysicsSimulator, value + 45.0);
            int index2 = ((Number) pair2.component1()).intValue();
            int index3 = ((Number) pair2.component2()).intValue();
            Pair pair3 = this.resolveEntryAlt(playerPhysicsSimulator, value - 45.0);
            int index4 = ((Number) pair3.component1()).intValue();
            int index5 = ((Number) pair3.component2()).intValue();
            InfernoWaitController.Hop[] hops = new InfernoWaitController.Hop[] { new InfernoWaitController.Hop(idx, index, 0, 8), new InfernoWaitController.Hop(idx, index, 0, 14), new InfernoWaitController.Hop(idx, index, 3, 14), new InfernoWaitController.Hop(index2, index3, 0, 10), new InfernoWaitController.Hop(index2, index3, 3, 10), new InfernoWaitController.Hop(index4, index5, 0, 10), new InfernoWaitController.Hop(index4, index5, 3, 10), hop };
            return CollectionsKt.listOf(hops);
        }
    }

    private Pair resolveEntryAlt(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal) {
        double value = Math.toRadians(doubleVal);
        return SlayerFootworkController.COMPANION.resolvePair(playerPhysicsSimulator.getFactorAlt(), Math.cos(value), Math.sin(value), entry);
    }

    private InfernoWaitController.MarginState resolveEntry(InfernoWaitController.Hop hop, InfernoMovementSimulator.CustomTraceResult customTraceResult, InfernoMovementSimulator.CustomTraceResult customTraceResult2, int idx, int offset) {
        int count = customTraceResult2.getPathPoints().size();
        int index = idx - count;
        Vec3 position = customTraceResult2.getFinalState().getPosition();
        Vec3 orNull = (Vec3) CollectionsKt.getOrNull(customTraceResult.getPathPoints(), hop.getRun());
        int index2 = 0;
        boolean flag = orNull != null && orNull.y > position.y + 0.1;
        if (customTraceResult.getFailureReason() == null && flag && customTraceResult.getFinalState().isEnabled() && index >= 0) {
            Collection collection = CollectionsKt.listOf(customTraceResult2.getFinalState().getBoundingBox());
            Iterable pathPoints = customTraceResult.getPathPoints();
            Collection collection2 = collection;
            index2 = 0;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(pathPoints, 10));
            for (Object item : pathPoints) {
                Vec3 vec = (Vec3) item;
                list.add(customTraceResult2.getFinalState().getBoundingBox().move(vec.subtract(position)));
            }
            List list2 = CollectionsKt.plus(collection2, (List) list);
            AABB bounds = (AABB) CollectionsKt.last(list2);
            index2 = customTraceResult.getPathPoints().size();
            int index3 = count - 10 + index2 + 1;
            int index4 = offset + 1 + 2;
            int index5 = 0;
            int index6 = Math.max(index4 - index3 + 1, 0);
            boolean[] flags;
            for (flags = new boolean[index6]; index5 < index6; index5++) {
                flags[index5] = InfernoHazardTracker.INSTANCE.isBoundingBox(bounds, bounds, index3 + index5);
            }
            boolean[] flags2 = flags;
            index6 = 0;
            int index7 = index + 10 + 1;
            int[] idxs;
            for (idxs = new int[index7]; index6 < index7; index6++) {
                int index8 = count + index6 - 10;
                Iterable iterable = RangesKt.until(0, index2);
                int index9;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    index9 = 0;
                } else {
                    int index10 = 0;
                    Iterator it = iterable.iterator();
                    while (it.hasNext()) {
                        int index11 = ((IntIterator) it).nextInt();
                        if (InfernoHazardTracker.INSTANCE.isBoundingBox((AABB) list2.get(index11), (AABB) list2.get(index11 + 1), index8 + index11 + 1)) {
                            if (++index10 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    index9 = index10;
                }
                int index12 = index9;
                iterable = RangesKt.until(index6, flags2.length);
                int index13;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    index13 = 0;
                } else {
                    int index14 = 0;
                    Iterator it2 = iterable.iterator();
                    while (it2.hasNext()) {
                        int index15 = ((IntIterator) it2).nextInt();
                        if (flags2[index15]) {
                            if (++index14 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    index13 = index14;
                }
                int index16 = index13;
                idxs[index6] = index12 + index16;
            }
            IntRange intRange = this.resolveIntRange(idxs, 0);
            int index17 = ((Number) CollectionsKt.minOrThrow(ArraysKt.drop(idxs, 10))).intValue();
            IntRange intRange2 = intRange;
            if (intRange == null) {
                intRange2 = this.resolveIntRange(idxs, index17);
                if (intRange2 == null) {
                    return null;
                }
            }
            IntRange intRange3 = intRange2;
            int index18 = Math.max((intRange3.getFirst() + intRange3.getLast() + 1) / 2, 0);
            int index19 = intRange != null ? Math.min(index18 - intRange3.getFirst(), intRange3.getLast() - index18) : 0;
            return !this.canHandleItems(list2, count + index18) ? null : new InfernoWaitController.MarginState(hop, customTraceResult.getPathPoints(), index18, index19, intRange != null ? 0 : index17, InfernoMover.INSTANCE.isWithinMeleeRange((Vec3) CollectionsKt.last(customTraceResult.getPathPoints())));
        } else {
            return null;
        }
    }

    private IntRange resolveIntRange(int[] idxs, int idx) {
        Iterable intRange = new IntRange(10, ArraysKt.getLastIndex(idxs));
        Iterator it = intRange.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int index = ((Number) item).intValue();
                if (idxs[index] != idx) {
                    continue;
                }
                obj = (Integer) item;
                break;
            }
        if (obj == null) {
            return null;
        } else {
            int index2 = ((Number)(obj)).intValue();
            int index3 = index2;
            int index4 = index2;
            while (index3 > 0 && idxs[index3 - 1] == idx) {
                index3--;
            }
            while (index4 < ArraysKt.getLastIndex(idxs) && idxs[index4 + 1] == idx) {
                index4++;
            }
            return new IntRange(index3 - 10, index4 - 10);
        }
    }

    private boolean canHandleItems(List list, int idx) {
        long val = InfernoBossController.INSTANCE.getTimestamp() + (long) idx;
        AABB bounds = (AABB) CollectionsKt.first(list);
        Iterable iterable = RangesKt.until(0, list.size() - 1);
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            Iterator it = iterable.iterator();
            flag = true;
            while (it.hasNext()) {
                int index = ((IntIterator) it).nextInt();
                double value = (double) (val + (long) index + 1L);
                if (InfernoHazardTracker.INSTANCE.isBoundingBox((AABB) list.get(index), (AABB) list.get(index + 1), value, value + (double) 1, bounds)) {
                    flag = false;
                    break;
                }
            }
        }
        boolean matched = flag;
        AABB bounds2 = (AABB) CollectionsKt.last(list);
        double value2 = (double) (val + (long) list.size());
        return matched && !InfernoMovementSimulator.INSTANCE.isOverFluidEdge(bounds2) && !InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds2, bounds2, value2, value2 + (double) 40, null, 16, null);
    }

    private void updateText(String str, String str2) {
        if (!Objects.equals(str, text)) {
            text = str;
            NebulaChatLogger.logText("Inferno Hop", str2);
        }
    }

    public static final WalkPathExecutor.Controls resolveEntryAlt(int idx) {
        return entry;
    }

    public static final boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
        return INSTANCE.canHandlePosition(playerPhysicsSimulator);
    }

    public static final boolean canHandleEntry(InfernoWaitController.Hop hop, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
        return idx > hop.getRun() && playerPhysicsSimulator.isEnabled();
    }


    public static final class Hop {

        public final int forward;

        public final int strafe;

        public final int run;

        public final int pulse;

        public final boolean enabled;

        public Hop(int forward2, int strafe2, int run2, int pulse2) {
            this.forward = forward2;
            this.strafe = strafe2;
            this.run = run2;
            this.pulse = pulse2;
            this.enabled = this.forward != 0 || this.strafe != 0;
        }

        public final int getRun() {
            return this.run;
        }

        public final WalkPathExecutor.Controls resolveRun(int idx) {
            boolean flag = idx == this.run;
            return this.enabled && idx < this.run + this.pulse ? new WalkPathExecutor.Controls(this.forward, this.strafe, flag, false, false, false, 56, null) : new WalkPathExecutor.Controls(0, 0, flag, false, false, false, 59, null);
        }

        @Override
        public String toString() {
            int pulse2 = this.pulse;
            int run2 = this.run;
            int strafe2 = this.strafe;
            int forward2 = this.forward;
            return "Hop(forward=" + forward2 + ", strafe=" + strafe2 + ", run=" + run2 + ", pulse=" + pulse2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.forward);
            idx = idx * 31 + Integer.hashCode(this.strafe);
            idx = idx * 31 + Integer.hashCode(this.run);
            return idx * 31 + Integer.hashCode(this.pulse);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof InfernoWaitController.Hop)) {
                return false;
            } else {
                InfernoWaitController.Hop hop = (InfernoWaitController.Hop) other;
                if (this.forward != hop.forward) {
                    return false;
                } else if (this.strafe != hop.strafe) {
                    return false;
                } else {
                    return !(this.run != hop.run) && (this.pulse == hop.pulse);
                }
            }
        }
    }

    public static final class MarginState {

        public final InfernoWaitController.Hop entry;

        public final List items;

        public final int count;

        public final int secondaryCount;

        public final int altCount;

        public final boolean enabled;

        public final Vec3 position;

        public final boolean secondaryEnabled;

        public final String text;


        public MarginState(InfernoWaitController.Hop entry2, List items2, int count2, int secondaryCount2, int altCount2, boolean enabled2) {
            this.entry = entry2;
            this.items = items2;
            this.count = count2;
            this.secondaryCount = secondaryCount2;
            this.altCount = altCount2;
            this.enabled = enabled2;
            this.position = (Vec3) CollectionsKt.last(this.items);
            this.secondaryEnabled = this.altCount == 0;
            this.text = (this.secondaryEnabled ? "margin " + this.secondaryCount + "t" : "best, touching " + this.altCount + "t") + ", " + (this.enabled ? "lands in reach" : "lands out of reach");
        }

        public final InfernoWaitController.Hop getEntry() {
            return this.entry;
        }

        public final List getItems() {
            return this.items;
        }

        public final int getCount() {
            return this.count;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }

        public final int getAltCount() {
            return this.altCount;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }

        public final String getText() {
            return this.text;
        }
    }
}
