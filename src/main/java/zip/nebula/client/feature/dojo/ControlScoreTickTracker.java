package zip.nebula.client.feature.dojo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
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
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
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

    static {
        if (getCountFallback() == 0) {
            setCountFallback(8);
        }
        INSTANCE = new ControlScoreTickTracker();
        PATTERN = new Regex("Points: \\d+ \\(\\+?(\\d+)\\)");
        distanceArray = new double[]{3.0, 6.0, 9.0};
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

    public static int getCountFallback() {
        return countFallback;
    }

    public static void setCountFallback(int idx) {
        countFallback = idx;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void setEnabled(boolean flag) {
        enabled = flag;
    }

    public final double getDistance() {
        return (double) count - distance + distancePrimary;
    }

    public final Integer getIndex() {
        if (countPrimary < 0) {
            return null;
        }
        long val = (long) countPrimary - ServerTickTracker.INSTANCE.getTotalServerTicks() - (long) count;
        long modulus = 20L;
        long rem = val % modulus;
        return (int) (rem + (modulus & ((rem ^ modulus) & (rem | -rem)) >> 63));
    }

    public final void resetState() {
        queue.clear();
        queuePrimary.clear();
        queueSecondary.clear();
        KotlinReflectBridge.ArraysKt_fill$default_5(distanceArrayPrimary, 0.0, 0, 0, 6, null);
        countPrimary = -1;
        countSecondary = -1;
        int pingTicks = MathKt.roundToInt(
            ServerPingTracker.INSTANCE.getDistancePrimary() / 1000.0 * (double) ServerTickTracker.INSTANCE.getAverageTps()
        );
        count = RangesKt.coerceIn(pingTicks, 1, 11) + 1;
        distance = 1.0;
        distancePrimary = 0.0;
        enabled = false;
        timestamp = Long.MIN_VALUE;
    }

    public final void applyTimestamp(long longVal, int idx) {
        if (idx <= 0) {
            return;
        }
        queuePrimary.addLast(new TimestampHolder(longVal, idx));
        if (queuePrimary.size() > 600) {
            queuePrimary.removeFirst();
        }
        Iterable recent = CollectionsKt.takeLast(queuePrimary, 12);
        countSecondary = findMostFrequentRemainder(recent);
        if (timestamp == Long.MIN_VALUE) {
            timestamp = longVal - 5L;
        }
    }

    private static int findMostFrequentRemainder(Iterable iterable) {
        Iterator it = GroupingKt.eachCount(new IterableHolder(iterable)).entrySet().iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        Entry bestEntry = (Entry) it.next();
        int bestCount = ((Number) bestEntry.getValue()).intValue();
        while (it.hasNext()) {
            Entry candidate = (Entry) it.next();
            int candidateCount = ((Number) candidate.getValue()).intValue();
            if (bestCount < candidateCount) {
                bestEntry = candidate;
                bestCount = candidateCount;
            }
        }
        return ((Number) bestEntry.getKey()).intValue();
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
        if (!ControlSkeletonTracker.INSTANCE.isEnabled()) {
            return;
        }
        MatchResult match = findPointsMatch(scoreboardUpdateEvent.getItems());
        if (match == null) {
            return;
        }
        int tier = mapPointsToTier(Integer.parseInt((String) match.getGroupValues().get(1)));
        if (tier < 0) {
            return;
        }
        long minTick = ServerTickTracker.INSTANCE.getTotalServerTicks() - 20L;
        List<TimestampHolder> recentGrades = collectGradesAfter(minTick);
        if (!hasMixedTierMatch(recentGrades, tier)) {
            return;
        }
        updateScoringTickHistogram(recentGrades, tier);
        evaluateScoringTickCandidate();
    }

    private static MatchResult findPointsMatch(List items) {
        for (Object item : items) {
            String text = NebulaRuntime.parseTextPrimary((String) item);
            MatchResult match = KotlinStringUtils.regexFind(PATTERN, text);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private static int mapPointsToTier(int points) {
        return switch (points) {
            case 0 -> 1;
            case 3 -> 2;
            case 6 -> 3;
            case 10 -> 4;
            default -> -1;
        };
    }

    private static List<TimestampHolder> collectGradesAfter(long minTick) {
        List<TimestampHolder> recent = new ArrayList<>();
        for (Object item : queueSecondary) {
            TimestampHolder holder = (TimestampHolder) item;
            if (holder.getTimestamp() > minTick) {
                recent.add(holder);
            }
        }
        return recent;
    }

    private static boolean hasMixedTierMatch(List<TimestampHolder> grades, int tier) {
        boolean hasMatching = false;
        boolean hasDifferent = false;
        for (TimestampHolder grade : grades) {
            if (grade.getCount() == tier) {
                hasMatching = true;
            } else {
                hasDifferent = true;
            }
            if (hasMatching && hasDifferent) {
                return true;
            }
        }
        return false;
    }

    private static void updateScoringTickHistogram(List<TimestampHolder> recentGrades, int tier) {
        for (int i = 0; i < distanceArrayPrimary.length; i++) {
            distanceArrayPrimary[i] *= 0.85;
        }
        for (TimestampHolder grade : recentGrades) {
            if (grade.getCount() == tier) {
                int tickSlot = (int) (grade.getTimestamp() % 20L);
                distanceArrayPrimary[tickSlot]++;
            }
        }
    }

    private static void evaluateScoringTickCandidate() {
        int bestTick = 0;
        double bestScore = distanceArrayPrimary[0];
        for (int i = 1; i < distanceArrayPrimary.length; i++) {
            if (Double.compare(bestScore, distanceArrayPrimary[i]) < 0) {
                bestTick = i;
                bestScore = distanceArrayPrimary[i];
            }
        }
        double secondBest = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < distanceArrayPrimary.length; i++) {
            if (i != bestTick) {
                secondBest = Math.max(secondBest, distanceArrayPrimary[i]);
            }
        }
        if (!(bestScore < 2.5) && !(bestScore <= secondBest + 1.0) && bestTick != countPrimary) {
            NebulaChatLogger.logText("Control", "Scoring grade is at server tick " + bestTick + " of every 20");
            countPrimary = bestTick;
        }
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (!ControlSkeletonTracker.INSTANCE.isEnabled() || ControlSkeletonTracker.INSTANCE.getWitherSkeleton() == null) {
            return;
        }
        double currentDist = ControlSkeletonTracker.INSTANCE.getDistance();
        queue.addLast(new DistanceHolder(
            currentDist,
            MinecraftAccessor.getPlayer().getYRot(),
            MinecraftAccessor.getPlayer().getXRot(),
            MinecraftAccessor.getPlayer().getEyePosition()
        ));
        if (queue.size() > 600) {
            queue.removeFirst();
        }
        if (this.canHandleTimestamp(ServerTickTracker.INSTANCE.getTotalServerTicks())) {
            this.runNativeAction();
        }
        if (enabled) {
            this.applyDistance(currentDist);
        }
    }

    private void runNativeAction() {
        DistanceHolder oldestAim = (DistanceHolder) queue.firstOrNull();
        if (oldestAim == null) {
            return;
        }
        ControlAimPredictor.TimestampHolder oldestSkeleton = (ControlAimPredictor.TimestampHolder) CollectionsKt.firstOrNull(
            ControlSkeletonTracker.INSTANCE.getQueue()
        );
        if (oldestSkeleton == null) {
            return;
        }
        List<TimestampHolder> validGrades = collectValidGrades(oldestAim, oldestSkeleton);
        if (validGrades.size() < 5) {
            return;
        }
        int bestLead = this.findBestLead(validGrades);
        if (bestLead != count) {
            NebulaChatLogger.logText("Control", "Lead " + count + " -> " + bestLead + " (" + validGrades.size() + " grades)");
            count = bestLead;
        }
    }

    private static List<TimestampHolder> collectValidGrades(
        DistanceHolder oldestAim,
        ControlAimPredictor.TimestampHolder oldestSkeleton
    ) {
        List recentGrades = CollectionsKt.takeLast(queueSecondary, 80);
        List<TimestampHolder> validGrades = new ArrayList<>();
        for (Object obj : recentGrades) {
            TimestampHolder grade = (TimestampHolder) obj;
            double gradeTick = (double) grade.getTimestamp();
            if (gradeTick >= oldestAim.getDistance() && gradeTick >= (double) oldestSkeleton.getTimestamp()) {
                validGrades.add(grade);
            }
        }
        return validGrades;
    }

    private int findBestLead(List<TimestampHolder> validGrades) {
        double bestErr = Double.MAX_VALUE;
        int bestLead = count;
        for (int lead = 1; lead <= 12; lead++) {
            double totalErr = this.evaluateLeadError(validGrades, lead);
            if (totalErr < bestErr) {
                bestErr = totalErr;
                bestLead = lead;
            }
        }
        return bestLead;
    }

    private double evaluateLeadError(List<TimestampHolder> validGrades, int lead) {
        double totalErr = 0.0;
        for (TimestampHolder grade : validGrades) {
            double evalTime = (double) grade.getTimestamp() - (double) lead;
            DistanceHolder aim = (DistanceHolder) this.resolvePayloadForItems(
                queue,
                evalTime,
                holder -> ((DistanceHolder) holder).getDistance()
            );
            ControlAimPredictor.TimestampHolder skel = (ControlAimPredictor.TimestampHolder) this.resolvePayloadForItems(
                ControlSkeletonTracker.INSTANCE.getQueue(),
                evalTime,
                holder -> (double) ((ControlAimPredictor.TimestampHolder) holder).getTimestamp()
            );
            if (aim != null && skel != null) {
                double angle = this.computeDistance(aim, skel.getVec());
                int expected = resolveExpectedGrade(angle);
                totalErr += Math.abs(expected - grade.getCount());
            }
        }
        return totalErr;
    }

    private static int resolveExpectedGrade(double angle) {
        if (angle <= distanceArray[0]) {
            return 3;
        }
        if (angle <= distanceArray[1]) {
            return 2;
        }
        if (angle <= distanceArray[2]) {
            return 1;
        }
        return 0;
    }

    private Object resolvePayloadForItems(List list, double doubleVal, Function1 callback) {
        int idx = CollectionsKt.binarySearch(list, 0, list.size(), new ConsumerCallback(callback, doubleVal));
        return CollectionsKt.getOrNull(list, idx >= 0 ? idx : -idx - 2);
    }

    private int resolveCountForItems(List list, int idx, double doubleVal) {
        int total = 0;
        for (Object item : list) {
            TimestampHolder holder = (TimestampHolder) item;
            DistanceHolder aim = (DistanceHolder) INSTANCE.resolvePayloadForItems(
                queue,
                (double) (holder.getTimestamp() - (long) idx),
                distanceHolder -> computeDistance((DistanceHolder) distanceHolder)
            );
            Vec3 skelVec = aim != null
                ? ControlSkeletonTracker.INSTANCE.resolveVecForDistance((double) holder.getTimestamp() - doubleVal)
                : null;
            if (aim == null || skelVec == null) {
                total += 4;
            } else {
                total += Math.abs(INSTANCE.resolveCountForDistance(INSTANCE.computeDistance(aim, skelVec)) - holder.getCount());
            }
        }
        return total;
    }

    private double computeDistance(DistanceHolder distanceHolder, Vec3 vec) {
        Vec3 delta = vec.subtract(distanceHolder.getVec());
        double length = delta.length();
        if (length <= 0.0) {
            return 0.0;
        }
        Vec3 lookVec = new Rotation(distanceHolder.getRatio(), distanceHolder.getRatioPrimary()).getPosition();
        return Math.toDegrees(Math.acos(RangesKt.coerceIn(lookVec.dot(delta) / length, -1.0, 1.0)));
    }

    private void applyDistance(double doubleVal) {
        Long elapsedMs = ControlSkeletonTracker.INSTANCE.getElapsedMs();
        if (elapsedMs != null && doubleVal - (double) elapsedMs.longValue() < (double) (count + 8)) {
            return;
        }
        DistanceHolder latestAim = (DistanceHolder) queue.last();
        double targetTick = doubleVal + (double) count - distance;
        Vec3 currentPos = ControlSkeletonTracker.INSTANCE.resolveVecForDistancePrimary(targetTick);
        if (currentPos == null) {
            return;
        }
        Rotation currentRot = Rotation.COMPANION.resolveRotationSecondary(currentPos, latestAim.getVec());
        if (currentRot == null) {
            return;
        }
        Vec3 nextPos = ControlSkeletonTracker.INSTANCE.resolveVecForDistancePrimary(targetTick + 1.0);
        if (nextPos == null) {
            return;
        }
        Rotation nextRot = Rotation.COMPANION.resolveRotationSecondary(nextPos, latestAim.getVec());
        if (nextRot == null) {
            return;
        }
        double stepYaw = (double) Rotation.COMPANION.resolveFactorAlt(nextRot.getYaw() - currentRot.getYaw());
        double stepPitch = (double) (nextRot.getPitch() - currentRot.getPitch());
        double stepNorm = Math.hypot(stepYaw, stepPitch);
        if (stepNorm < 0.3) {
            return;
        }
        double errYaw = (double) Rotation.COMPANION.resolveFactorAlt(latestAim.getRatio() - currentRot.getYaw());
        double errPitch = (double) (latestAim.getRatioPrimary() - currentRot.getPitch());
        if (Math.hypot(errYaw, errPitch) > 8.0) {
            return;
        }
        double projection = -(errYaw * stepYaw + errPitch * stepPitch) / (stepNorm * stepNorm);
        distancePrimary = RangesKt.coerceIn(distancePrimary + 0.05 * RangesKt.coerceIn(projection, -3.0, 3.0), -2.0, 6.0);
    }

    public static final double computeDistance(DistanceHolder distanceHolder) {
        return distanceHolder.getDistance();
    }

    public static final double computeDistanceAlt(TimestampHolder timestampHolder) {
        return (double) timestampHolder.getTimestamp();
    }

    private int resolveCountForDistance(double doubleVal) {
        if (doubleVal < distanceArray[0]) {
            return 4;
        }
        if (doubleVal < distanceArray[1]) {
            return 3;
        }
        if (doubleVal < distanceArray[2]) {
            return 2;
        }
        return 1;
    }

    private boolean canHandleTimestamp(long longVal) {
        if (countSecondary < 0) {
            return false;
        }
        long val = timestamp + 5L;
        long diff = (long) countSecondary - val;
        long modulus = 5L;
        long rem = diff % modulus;
        val += rem + (modulus & ((rem ^ modulus) & (rem | -rem)) >> 63);
        boolean added = false;
        for (; val <= longVal - 2L; val += 5L) {
            TimestampHolder matched = (TimestampHolder) this.resolvePayloadForItems(
                queuePrimary,
                (double) val,
                timestampHolder -> computeDistanceAlt((TimestampHolder) timestampHolder)
            );
            if (matched != null) {
                queueSecondary.addLast(new TimestampHolder(val, matched.getCount()));
                added = true;
            }
            timestamp = val;
        }
        while (queueSecondary.size() > 600) {
            queueSecondary.removeFirst();
        }
        return added;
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
            TimestampHolder timestampHolder = (TimestampHolder) obj;
            return (int) (timestampHolder.getTimestamp() % 5L);
        }
    }

    public record DistanceHolder(double distance, float ratio, float ratioPrimary, Vec3 vec) {
        public double getDistance() {
            return this.distance;
        }

        public float getRatio() {
            return this.ratio;
        }

        public float getRatioPrimary() {
            return this.ratioPrimary;
        }

        public Vec3 getVec() {
            return this.vec;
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

    public record TimestampHolder(long timestamp, int count) {
        public int getCount() {
            return this.count;
        }

        public long getTimestamp() {
            return this.timestamp;
        }
    }
}
