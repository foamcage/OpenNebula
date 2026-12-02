package zip.nebula.client.feature.dojo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class ControlScoreTickTracker {

    public static final ControlScoreTickTracker INSTANCE;

    public static final Regex PATTERN;

    public static final double[] distanceArray;

    public static int count;

    public static double distance;

    public static double distancePrimary;

    public static boolean enabled;

    public static final ArrayDeque queue;

    public static final ArrayDeque queuePrimary;

    public static final ArrayDeque queueSecondary;

    public static final double[] distanceArrayPrimary;

    public static int countPrimary;

    public static int countSecondary;

    public static long timestamp;

    public static int countFallback;

    private Object resolvePayloadForItems(List list, double doubleVal, Function1 callback) {
        Comparable comparable = doubleVal;
        byte sizeDp = 0;
        int count2 = list.size();
        int idx = CollectionsKt.binarySearch(list, sizeDp, count2, new ControlScoreTickTracker.ConsumerCallback(callback, comparable));
        return CollectionsKt.getOrNull(list, idx >= 0 ? idx : -idx - 2);
    }

    public static void setCountFallback(int idx) {
        countFallback = idx;
    }

    public final void applyTimestamp(long longVal, int idx) {
        if (idx > 0) {
            queuePrimary.addLast(new ControlScoreTickTracker.TimestampHolder(longVal, idx));
            if (queuePrimary.size() > 600) {
                queuePrimary.removeFirst();
            }
            Iterable iterable = CollectionsKt.takeLast(queuePrimary, 12);
            Iterable entries = GroupingKt.eachCount(new ControlScoreTickTracker.IterableHolder(iterable)).entrySet();
            Iterator it = entries.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Object obj = it.next();
                Object item;
                if (!it.hasNext()) {
                    item = obj;
                } else {
                    Entry entry = (Entry) obj;
                    int index = ((Number) entry.getValue()).intValue();
                    do {
                        Object item2 = it.next();
                        Entry entry2 = (Entry) item2;
                        int index2 = ((Number) entry2.getValue()).intValue();
                        if (index < index2) {
                            obj = item2;
                            index = index2;
                        }
                    } while (it.hasNext());
                    item = obj;
                }
                countSecondary = ((Number) ((Entry) item).getKey()).intValue();
                if (timestamp == Long.MIN_VALUE) {
                    timestamp = longVal - (long) 5;
                }
            }
        }
    }

    private int resolveCountForItems(List list, int idx, double doubleVal) {
        Iterable iterable = list;
        int index = 0;
        for (Object item : iterable) {
            ControlScoreTickTracker.TimestampHolder timestampHolder = (ControlScoreTickTracker.TimestampHolder) item;
            ControlScoreTickTracker.DistanceHolder distanceHolder2 = (ControlScoreTickTracker.DistanceHolder) INSTANCE.resolvePayloadForItems(queue, (double) (timestampHolder.getTimestamp() - (long) idx), ((kotlin.jvm.functions.Function1) distanceHolder -> ControlScoreTickTracker.computeDistance((ControlScoreTickTracker.DistanceHolder) distanceHolder)));
            int index2;
            if (distanceHolder2 == null) {
                index2 = 4;
            } else {
                ControlScoreTickTracker.DistanceHolder distanceHolder3 = distanceHolder2;
                Vec3 vec = ControlSkeletonTracker.INSTANCE.resolveVecForDistance((double) timestampHolder.getTimestamp() - doubleVal);
                if (vec == null) {
                    index2 = 4;
                } else {
                    Vec3 vec2 = vec;
                    index2 = Math.abs(INSTANCE.resolveCountForDistance(INSTANCE.computeDistance(distanceHolder3, vec2)) - timestampHolder.getCount());
                }
            }
            int index3 = index2;
            index += index3;
        }
        return index;
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
        if (ControlSkeletonTracker.INSTANCE.isEnabled()) {
            Iterator it = scoreboardUpdateEvent.getItems().iterator();
            MatchResult match;
            match = null;
            while (it.hasNext()) {
                    String str = (String) it.next();
                    MatchResult match2 = KotlinStringUtils.regexFind(PATTERN, NebulaRuntime.parseTextPrimary(str));
                    if (match2 == null) {
                        continue;
                    }
                    match = match2;
                    break;
                }
            if (match != null) {
                MatchResult match3 = match;
                byte sizeDp;
                switch(Integer.parseInt((String) match3.getGroupValues().get(1))) {
                    case 0:
                        sizeDp = 1;
                        break;
                    case 3:
                        sizeDp = 2;
                        break;
                    case 6:
                        sizeDp = 3;
                        break;
                    case 10:
                        sizeDp = 4;
                        break;
                    default:
                        return;
                }
                byte sizeDp2 = sizeDp;
                long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
                Iterable iterable = queueSecondary;
                Collection list = new ArrayList();
                int idx = 0;
                for (Object item : iterable) {
                    ControlScoreTickTracker.TimestampHolder timestampHolder = (ControlScoreTickTracker.TimestampHolder) item;
                    if (timestampHolder.getTimestamp() > totalServerTicks - (long) 20) {
                        list.add(item);
                    }
                }
                List list2 = (List) list;
                iterable = list2;
                boolean matched;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched = true;
                } else {
                    label236: {
                        for (Object item2 : iterable) {
                            ControlScoreTickTracker.TimestampHolder timestampHolder2 = (ControlScoreTickTracker.TimestampHolder) item2;
                            if (timestampHolder2.getCount() == sizeDp2) {
                                matched = false;
                                break label236;
                            }
                        }
                        matched = true;
                    }
                }
                if (!matched) {
                    iterable = list2;
                    boolean matched2;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched2 = true;
                    } else {
                        label237: {
                            for (Object item3 : iterable) {
                                ControlScoreTickTracker.TimestampHolder timestampHolder3 = (ControlScoreTickTracker.TimestampHolder) item3;
                                if (timestampHolder3.getCount() != sizeDp2) {
                                    matched2 = false;
                                    break label237;
                                }
                            }
                            matched2 = true;
                        }
                    }
                    if (!matched2) {
                        int index = 0;
                        for (int i = distanceArrayPrimary.length; index < i; index++) {
                            double[] doubleVals = distanceArrayPrimary;
                            doubleVals[index] *= 0.85;
                        }
                        iterable = list2;
                        list = new ArrayList();
                        idx = 0;
                        for (Object item4 : iterable) {
                            ControlScoreTickTracker.TimestampHolder timestampHolder4 = (ControlScoreTickTracker.TimestampHolder) item4;
                            if (timestampHolder4.getCount() == sizeDp2) {
                                list.add(item4);
                            }
                        }
                        iterable = (List) list;
                        for (Object item5 : iterable) {
                            ControlScoreTickTracker.TimestampHolder timestampHolder5 = (ControlScoreTickTracker.TimestampHolder) item5;
                            double[] doubleVals2 = distanceArrayPrimary;
                            int index2 = (int) (timestampHolder5.getTimestamp() % (long) 20);
                            doubleVals2[index2]++;
                        }
                        Iterable indices = ArraysKt.getIndices(distanceArrayPrimary);
                        Iterator it2 = indices.iterator();
                        if (!it2.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        idx = ((IntIterator) it2).nextInt();
                        int index3;
                        if (!it2.hasNext()) {
                            index3 = idx;
                        } else {
                            int index4 = 0;
                            double value = distanceArrayPrimary[idx];
                            do {
                                index4 = ((IntIterator) it2).nextInt();
                                double value2 = distanceArrayPrimary[index4];
                                if (Double.compare(value, value2) < 0) {
                                    idx = index4;
                                    value = value2;
                                }
                            } while (it2.hasNext());
                            index3 = idx;
                        }
                        int index5 = index3;
                        Iterable indices2 = ArraysKt.getIndices(distanceArrayPrimary);
                        Collection list3 = new ArrayList();
                        for (Object item6 : indices2) {
                            int index6 = ((Number) item6).intValue();
                            if (index6 != index5) {
                                list3.add(item6);
                            }
                        }
                        Iterator it3 = ((List) list3).iterator();
                        if (!it3.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        int index7 = ((Number) it3.next()).intValue();
                        double value3 = distanceArrayPrimary[index7];
                        while (it3.hasNext()) {
                            int index8 = ((Number) it3.next()).intValue();
                            double value4 = distanceArrayPrimary[index8];
                            value3 = Math.max(value3, value4);
                        }
                        if (!(distanceArrayPrimary[index5] < 2.5) && !(distanceArrayPrimary[index5] <= value3 + 1.0) && index5 != countPrimary) {
                            NebulaChatLogger.logText("Control", "Scoring grade is at server tick " + index5 + " of every 20");
                            countPrimary = index5;
                            return;
                        }
                        return;
                    }
                }
            }
        }
    }

    private final void runNativeAction() {
        ControlScoreTickTracker.DistanceHolder oldestAim = (ControlScoreTickTracker.DistanceHolder) queue.firstOrNull();
        if (oldestAim == null) {
            return;
        }
        ControlAimPredictor.TimestampHolder oldestSkeleton = (ControlAimPredictor.TimestampHolder) CollectionsKt.firstOrNull(ControlSkeletonTracker.INSTANCE.getQueue());
        if (oldestSkeleton == null) {
            return;
        }
        List recentGrades = CollectionsKt.takeLast(queueSecondary, 80);
        List validGrades = new ArrayList();
        for (Object obj : recentGrades) {
            ControlScoreTickTracker.TimestampHolder grade = (ControlScoreTickTracker.TimestampHolder) obj;
            if ((double) grade.getTimestamp() >= oldestAim.getDistance() && (double) grade.getTimestamp() >= (double) oldestSkeleton.getTimestamp()) {
                validGrades.add(grade);
            }
        }
        if (validGrades.size() < 5) {
            return;
        }
        double bestErr = Double.MAX_VALUE;
        int bestLead = count;
        for (int lead = 1; lead <= 12; lead++) {
            double totalErr = 0.0;
            for (Object obj : validGrades) {
                ControlScoreTickTracker.TimestampHolder grade = (ControlScoreTickTracker.TimestampHolder) obj;
                double evalTime = (double) grade.getTimestamp() - (double) lead;
                ControlScoreTickTracker.DistanceHolder aim = (ControlScoreTickTracker.DistanceHolder) this.resolvePayloadForItems(
                    queue, evalTime, holder -> ((ControlScoreTickTracker.DistanceHolder) holder).getDistance()
                );
                ControlAimPredictor.TimestampHolder skel = (ControlAimPredictor.TimestampHolder) this.resolvePayloadForItems(
                    ControlSkeletonTracker.INSTANCE.getQueue(), evalTime, holder -> (double) ((ControlAimPredictor.TimestampHolder) holder).getTimestamp()
                );
                if (aim != null && skel != null) {
                    double angle = this.computeDistance(aim, skel.getVec());
                    int expected = angle <= distanceArray[0] ? 3 : (angle <= distanceArray[1] ? 2 : (angle <= distanceArray[2] ? 1 : 0));
                    totalErr += Math.abs(expected - grade.getCount());
                }
            }
            if (totalErr < bestErr) {
                bestErr = totalErr;
                bestLead = lead;
            }
        }
        if (bestLead != count) {
            NebulaChatLogger.logText("Control", "Lead " + count + " -> " + bestLead + " (" + validGrades.size() + " grades)");
            count = bestLead;
        }
    }

    public final void setEnabled(boolean flag) {
        enabled = flag;
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (ControlSkeletonTracker.INSTANCE.isEnabled() && ControlSkeletonTracker.INSTANCE.getWitherSkeleton() != null) {
            double distance2 = ControlSkeletonTracker.INSTANCE.getDistance();
            queue.addLast(new ControlScoreTickTracker.DistanceHolder(distance2, MinecraftAccessor.getPlayer().getYRot(), MinecraftAccessor.getPlayer().getXRot(), MinecraftAccessor.getPlayer().getEyePosition()));
            if (queue.size() > 600) {
                queue.removeFirst();
            }
            if (this.canHandleTimestamp(ServerTickTracker.INSTANCE.getTotalServerTicks())) {
                this.runNativeAction();
            }
            if (enabled) {
                this.applyDistance(distance2);
            }
        }
    }

    private double computeDistance(ControlScoreTickTracker.DistanceHolder distanceHolder, Vec3 vec) {
        Vec3 vec2 = vec.subtract(distanceHolder.getVec());
        double count2 = vec2.length();
        if (count2 <= 0.0) {
            return 0.0;
        } else {
            Vec3 position = new Rotation(distanceHolder.getRatio(), distanceHolder.getRatioPrimary()).getPosition();
            return Math.toDegrees(Math.acos(RangesKt.coerceIn(position.dot(vec2) / count2, -1.0, 1.0)));
        }
    }


    public final void resetState() {
        queue.clear();
        queuePrimary.clear();
        queueSecondary.clear();
        KotlinReflectBridge.ArraysKt_fill$default_5(distanceArrayPrimary, 0.0, 0, 0, 6, null);
        countPrimary = -1;
        countSecondary = -1;
        count = RangesKt.coerceIn(MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistancePrimary() / 1000.0 * (double) ServerTickTracker.INSTANCE.getAverageTps()), 1, 11) + 1;
        distance = 1.0;
        distancePrimary = 0.0;
        enabled = false;
        timestamp = Long.MIN_VALUE;
    }

    public final Integer getIndex() {
        if (countPrimary < 0) {
            return null;
        } else {
            long val = (long) countPrimary - ServerTickTracker.INSTANCE.getTotalServerTicks() - (long) count;
            long val2 = 20L;
            long val3 = val % val2;
            return (int) (val3 + (val2 & ((val3 ^ val2) & (val3 | -val3)) >> 63));
        }
    }

    static {
        if (getCountFallback() == 0) {
            setCountFallback(8);
        }
        INSTANCE = new ControlScoreTickTracker();
        PATTERN = new Regex("Points: \\d+ \\(\\+?(\\d+)\\)");
        double[] doubleVals = new double[] { 3.0, 6.0, 9.0 };
        distanceArray = doubleVals;
        count = 1;
        distance = 1.0;
        queue = new ArrayDeque();
        queuePrimary = new ArrayDeque();
        queueSecondary = new ArrayDeque();
        distanceArrayPrimary = new double[20];
        countPrimary = -1;
        countSecondary = -1;
        timestamp = Long.MIN_VALUE;
    }

private void applyDistance(double doubleVal) {
        Long elapsedMs = ControlSkeletonTracker.INSTANCE.getElapsedMs();
        if (elapsedMs != null) {
            long val = elapsedMs.longValue();
            if (doubleVal - (double) val < (double) (count + 8)) {
                return;
            }
        }
        ControlScoreTickTracker.DistanceHolder distanceHolder = (ControlScoreTickTracker.DistanceHolder) queue.last();
        double value = doubleVal + (double) count - distance;
        Vec3 vec = ControlSkeletonTracker.INSTANCE.resolveVecForDistancePrimary(value);
        if (vec != null) {
            Vec3 vec2 = vec;
            Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec2, distanceHolder.getVec());
            if (rotation != null) {
                Rotation rotation2 = rotation;
                Vec3 vec3 = ControlSkeletonTracker.INSTANCE.resolveVecForDistancePrimary(value + (double) 1);
                if (vec3 != null) {
                    Vec3 vec4 = vec3;
                    Rotation rotation3 = Rotation.COMPANION.resolveRotationSecondary(vec4, distanceHolder.getVec());
                    if (rotation3 != null) {
                        Rotation rotation4 = rotation3;
                        double value2 = (double) Rotation.COMPANION.resolveFactorAlt(rotation4.getYaw() - rotation2.getYaw());
                        double value3 = (double) (rotation4.getPitch() - rotation2.getPitch());
                        double value4 = Math.hypot(value2, value3);
                        if (value4 < 0.3) {
                            return;
                        }
                        double value5 = (double) Rotation.COMPANION.resolveFactorAlt(distanceHolder.getRatio() - rotation2.getYaw());
                        double value6 = (double) (distanceHolder.getRatioPrimary() - rotation2.getPitch());
                        if (Math.hypot(value5, value6) > 8.0) {
                            return;
                        }
                        double value7 = -(value5 * value2 + value6 * value3) / (value4 * value4);
                        distancePrimary = RangesKt.coerceIn(distancePrimary + 0.05 * RangesKt.coerceIn(value7, -3.0, 3.0), -2.0, 6.0);
                        return;
                    }
                }
                return;
            }
        }
    }

    public static final double computeDistance(ControlScoreTickTracker.DistanceHolder distanceHolder) {
        return distanceHolder.getDistance();
    }

    public static int getCountFallback() {
        return countFallback;
    }

    public static final double computeDistanceAlt(ControlScoreTickTracker.TimestampHolder timestampHolder) {
        return (double) timestampHolder.getTimestamp();
    }

    private int resolveCountForDistance(double doubleVal) {
        return doubleVal < distanceArray[0] ? 4 : (doubleVal < distanceArray[1] ? 3 : (doubleVal < distanceArray[2] ? 2 : 1));
    }

    public final double getDistance() {
        return (double) count - distance + distancePrimary;
    }

    private boolean canHandleTimestamp(long longVal) {
        boolean flag = false;
        if (countSecondary < 0) {
            return false;
        } else {
            long val = 0L;
            val = timestamp + (long) 5;
            long val2 = (long) countSecondary - val;
            long val3 = 5L;
            long val4 = val2 % val3;
            val += val4 + (val3 & ((val4 ^ val3) & (val4 | -val4)) >> 63);
            for (flag = false; val <= longVal - (long) 2; val += (long) 5) {
                ControlScoreTickTracker.TimestampHolder timestampHolder2 = (ControlScoreTickTracker.TimestampHolder) this.resolvePayloadForItems(queuePrimary, (double) val, ((kotlin.jvm.functions.Function1) timestampHolder -> ControlScoreTickTracker.computeDistanceAlt((ControlScoreTickTracker.TimestampHolder) timestampHolder)));
                if (timestampHolder2 != null) {
                    ControlScoreTickTracker.TimestampHolder timestampHolder3 = timestampHolder2;
                    queueSecondary.addLast(new ControlScoreTickTracker.TimestampHolder(val, timestampHolder3.getCount()));
                    flag = true;
                }
                timestamp = val;
            }
            while (queueSecondary.size() > 600) {
                queueSecondary.removeFirst();
            }
            return flag;
        }
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public static final class IterableHolder implements Grouping {

        public final Iterable iterable;

        public IterableHolder(Iterable iterable2) {
            this.iterable = iterable2;
        }

        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            ControlScoreTickTracker.TimestampHolder timestampHolder = (ControlScoreTickTracker.TimestampHolder) obj;
            return (int) (timestampHolder.getTimestamp() % (long) 5);
        }
    }

    public static final class DistanceHolder {

        public final double distance;

        public final float ratio;

        public final float ratioPrimary;

        public final Vec3 vec;

        public final float getRatio() {
            return this.ratio;
        }

        public final float getRatioPrimary() {
            return this.ratioPrimary;
        }

        public final Vec3 getVec() {
            return this.vec;
        }

        public DistanceHolder(double distance2, float ratio2, float ratioPrimary2, Vec3 vec2) {
            this.distance = distance2;
            this.ratio = ratio2;
            this.ratioPrimary = ratioPrimary2;
            this.vec = vec2;
        }

        public final double getDistance() {
            return this.distance;
        }
    }

    public static final class ConsumerCallback implements Function1 {

        public final Function1 function;

        public final Comparable comparable;

        public ConsumerCallback(Function1 function2, Comparable comparable2) {
            this.function = function2;
            this.comparable = comparable2;
        }

        public final Integer resolveIndexForPayload(Object obj) {
            return ComparisonsKt.compareValues((Comparable) this.function.invoke(obj), this.comparable);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveIndexForPayload(obj);
        }
    }

    public static final class TimestampHolder {

        public final long timestamp;

        public final int count;

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public TimestampHolder(long timestamp2, int count2) {
            this.timestamp = timestamp2;
            this.count = count2;
        }
    }
}
