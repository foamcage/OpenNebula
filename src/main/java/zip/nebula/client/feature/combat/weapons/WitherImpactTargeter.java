package zip.nebula.client.feature.combat.weapons;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class WitherImpactTargeter {

    public static final int secondaryCount = 8;
    public static final List items = CollectionsKt.listOf(
        new Pair[] { TuplesKt.to("BODY", 0.55), TuplesKt.to("HIGH", 0.85), TuplesKt.to("LOW", 0.25) }
    );
    public static final List secondaryItems = CollectionsKt.listOf(new Double[] { 0.55, 0.0, 0.85 });
    public static final float[] factorArray = new float[] { 0.0F, -5.0F, -10.0F };
    public static final float[] secondaryFactorArray = new float[] { 0.0F, -10.0F, 10.0F };

    public final WitherImpactController.WitherImpactWeaponSettings entry;
    public final Function2 biHandler;
    public WitherImpactTargeter.PositionState secondaryEntry;
    public WitherImpactTargeter.SecondaryPositionState altEntry;
    public final HashMap<String, Integer> lookupMap;
    public int count;
    public boolean enabled;

    public WitherImpactTargeter(WitherImpactController.WitherImpactWeaponSettings entry2, Function2 biHandler2) {
        this.entry = entry2;
        this.biHandler = biHandler2;
        this.lookupMap = new HashMap<>();
    }

    public static Vec3 invokeWithDefaults(
        WitherImpactTargeter witherImpactTargeter,
        Vec3 origin,
        Rotation rotation,
        WitherImpactTargeter.PositionState positionState,
        int maxDistance,
        boolean recordRejection,
        int mask,
        Object defaultMarker
    ) {
        boolean resolvedRecord = (mask & 16) == 0 && recordRejection;
        return witherImpactTargeter.resolvePosition(origin, rotation, positionState, maxDistance, resolvedRecord);
    }

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final Integer resolveCountSecondary(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final CharSequence resolveText(Entry entry2) {
        return entry2.getKey() + " " + entry2.getValue();
    }

    public final void updateSecondaryEntry() {
        this.secondaryEntry = null;
        this.altEntry = null;
        this.enabled = false;
    }

    public final boolean shouldSecondaryEntry(Rotation rotation, WitherImpactTargeter.ImpactKind impactKind, Vec3 origin) {
        WitherImpactTargeter.PositionState state = this.secondaryEntry;
        if (state == null) {
            return false;
        }
        return switch (impactKind) {
            case IMPACT -> this.computeDistance(
                origin,
                this.resolveSecondaryEntry(rotation, impactKind, origin),
                state.getSecondaryPosition(),
                state.isEnabled(),
                true
            ) == null;
            case HOP -> {
                Integer hopRange = state.getCount();
                if (hopRange == null) {
                    yield false;
                }
                yield invokeWithDefaults(this, origin, rotation, state, hopRange, false, 16, null) != null;
            }
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public final Vec3 resolveSecondaryEntry(Rotation rotation, WitherImpactTargeter.ImpactKind impactKind, Vec3 origin) {
        int maxDist;
        if (impactKind == WitherImpactTargeter.ImpactKind.HOP) {
            if (this.secondaryEntry == null || this.secondaryEntry.getCount() == null) {
                return origin;
            }
            maxDist = this.secondaryEntry.getCount();
        } else {
            maxDist = (int) this.entry.getTeleportDistance();
        }

        Vec3 hitPoint = NativePathfinderBridge.INSTANCE.raycastTeleportPoint(origin, 1.62, rotation, maxDist);
        return hitPoint != null ? hitPoint : origin;
    }

    public final boolean computeDistance(Vec3 origin, LivingEntity livingEntity, Vec3 targetPos) {
        double closeRadius = this.entry.getCloseRangeThreshold();
        if (origin.distanceToSqr(targetPos) <= closeRadius * closeRadius) {
            return true;
        }
        Vec3 eyeOrigin = origin.add(0.0, 1.62, 0.0);
        for (Object item : secondaryItems) {
            double heightFraction = ((Number) item).doubleValue();
            Vec3 aimPoint = targetPos.add(0.0, (double) livingEntity.getBbHeight() * heightFraction, 0.0);
            Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(aimPoint, eyeOrigin);
            Vec3 landing = this.resolveSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.IMPACT, origin);
            if (this.computeDistance(origin, landing, targetPos, false, false) == null) {
                return true;
            }
        }
        return false;
    }

    public final WitherImpactTargeter.SecondaryPositionState computeSecondaryEntry(WitherImpactTargeter.PositionState state) {
        long startNanos = System.nanoTime();
        this.secondaryEntry = state;
        this.lookupMap.clear();
        this.count = 0;

        WitherImpactTargeter.SecondaryPositionState previousPlan = this.altEntry;
        Rotation currentRotation = Rotation.COMPANION.getRotationSecondary();
        Integer hopRange = state.getCount() != null && !state.isEnabled() ? state.getCount() : null;

        List<WitherImpactTargeter.SecondaryPositionState> candidates = this.resolveItemsAlt(state, previousPlan, currentRotation);
        if (candidates.isEmpty()) {
            candidates = hopRange != null ? this.resolveItems(state, hopRange, currentRotation) : CollectionsKt.emptyList();
        }

        WitherImpactTargeter.SecondaryPositionState bestPlan = selectLowestScoreCandidate(candidates);
        WitherImpactTargeter.SecondaryPositionState retainedPrevious = findMatchingCandidate(candidates, previousPlan);
        WitherImpactTargeter.SecondaryPositionState chosenPlan = shouldRetainPrevious(retainedPrevious, bestPlan)
            ? retainedPrevious
            : bestPlan;

        this.updateEntry(state, previousPlan, chosenPlan, currentRotation, startNanos);
        this.altEntry = chosenPlan;
        return chosenPlan;
    }

    private boolean shouldRetainPrevious(
        WitherImpactTargeter.SecondaryPositionState retainedPrevious,
        WitherImpactTargeter.SecondaryPositionState bestPlan
    ) {
        return retainedPrevious != null
            && bestPlan != null
            && bestPlan.getAmount() >= retainedPrevious.getAmount() - 1.5;
    }

    private WitherImpactTargeter.SecondaryPositionState selectLowestScoreCandidate(
        List<WitherImpactTargeter.SecondaryPositionState> candidates
    ) {
        WitherImpactTargeter.SecondaryPositionState best = null;
        for (WitherImpactTargeter.SecondaryPositionState candidate : candidates) {
            if (best == null || Double.compare(best.getAmount(), candidate.getAmount()) > 0) {
                best = candidate;
            }
        }
        return best;
    }

    private WitherImpactTargeter.SecondaryPositionState findMatchingCandidate(
        List<WitherImpactTargeter.SecondaryPositionState> candidates,
        WitherImpactTargeter.SecondaryPositionState previousPlan
    ) {
        if (previousPlan == null) {
            return null;
        }
        for (WitherImpactTargeter.SecondaryPositionState candidate : candidates) {
            if (candidate.getEntry() == previousPlan.getEntry() && candidate.getCount() == previousPlan.getCount()) {
                return candidate;
            }
        }
        return null;
    }

    private List<WitherImpactTargeter.SecondaryPositionState> resolveItemsAlt(
        WitherImpactTargeter.PositionState state,
        WitherImpactTargeter.SecondaryPositionState previousPlan,
        Rotation currentRotation
    ) {
        Vec3 origin = state.getPosition();
        Vec3 targetPos = state.getSecondaryPosition();
        ArrayList<WitherImpactTargeter.SecondaryPositionState> candidates = new ArrayList<>();
        double maxReach = this.entry.getTeleportDistance() + this.entry.getExplosionRadius() + 1.0;
        if (origin.distanceToSqr(targetPos) > maxReach * maxReach) {
            return candidates;
        }

        LivingEntity entity = state.getEntry().getEntity();
        Vec3 eyeOrigin = origin.add(0.0, 1.62, 0.0);

        Rotation downRot = new Rotation(currentRotation.getYaw(), this.entry.getDownPitch() + 1.5F);
        float pitchDelta = Math.abs(downRot.getPitch() - currentRotation.getPitch());
        evaluateImpactCandidate(previousPlan, origin, targetPos, state, candidates, 0, "DOWN", downRot, pitchDelta);
        evaluateImpactPoint(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates, 1, "FEET", targetPos);

        int idx = 0;
        for (Object item : items) {
            Pair pair = (Pair) item;
            String label = (String) pair.component1();
            double fraction = ((Number) pair.component2()).doubleValue();
            Vec3 bodyPoint = targetPos.add(0.0, (double) entity.getBbHeight() * fraction, 0.0);
            evaluateImpactPoint(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates, 10 + idx, label, bodyPoint);
            idx++;
        }

        Vec3 targetEye = targetPos.add(0.0, entity.getEyeHeight(), 0.0);
        evaluateImpactPoint(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates, 2, "EYES", targetEye);
        addNearbyMobAndClusterPoints(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates);
        return candidates;
    }

    private void addNearbyMobAndClusterPoints(
        Vec3 eyeOrigin,
        Rotation currentRotation,
        WitherImpactTargeter.SecondaryPositionState previousPlan,
        Vec3 origin,
        Vec3 targetPos,
        WitherImpactTargeter.PositionState state,
        ArrayList<WitherImpactTargeter.SecondaryPositionState> candidates
    ) {
        for (LivingEntity mob : (Iterable<LivingEntity>) CollectionsKt.take(state.getItems(), 8)) {
            int baseId = 100 + mob.getId() * 2;
            evaluateImpactPoint(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates, baseId, "MOB", mob.position());
            Vec3 midPoint = targetPos.lerp(mob.position(), 0.5);
            evaluateImpactPoint(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates, baseId + 1, "BETWEEN", midPoint);
        }

        Pair closeCluster = this.resolvePair(state, this.entry.getExplosionRadius());
        Pair wideCluster = this.resolvePair(state, this.entry.getExplosionRadius() + this.entry.getCloseRangeThreshold());
        if (closeCluster != null) {
            evaluateImpactPoint(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates, 20, "CLUSTER", (Vec3) closeCluster.getFirst());
        }
        if (wideCluster != null && (closeCluster == null || !Objects.equals(wideCluster.getSecond(), closeCluster.getSecond()))) {
            evaluateImpactPoint(eyeOrigin, currentRotation, previousPlan, origin, targetPos, state, candidates, 21, "GROUP", (Vec3) wideCluster.getFirst());
        }
    }

    private List<WitherImpactTargeter.SecondaryPositionState> resolveItems(
        WitherImpactTargeter.PositionState state,
        int hopDistance,
        Rotation currentRotation
    ) {
        Vec3 origin = state.getPosition();
        Vec3 targetPos = state.getSecondaryPosition();
        LivingEntity entity = state.getEntry().getEntity();
        Vec3 eyeOrigin = origin.add(0.0, 1.62, 0.0);
        Rotation towardTarget = Rotation.COMPANION.resolveRotationSecondary(targetPos.add(0.0, entity.getEyeHeight(), 0.0), eyeOrigin);

        ArrayList<WitherImpactTargeter.SecondaryPositionState> hops = new ArrayList<>();
        int hopIndex = 0;
        for (float pitchOffset : factorArray) {
            for (float yawOffset : secondaryFactorArray) {
                int candidateId = hopIndex++;
                this.count++;
                Rotation hopRot = new Rotation(
                    towardTarget.getYaw() + yawOffset,
                    RangesKt.coerceIn(towardTarget.getPitch() + pitchOffset, -90.0F, 90.0F)
                );
                Vec3 landing = this.resolvePosition(origin, hopRot, state, hopDistance, true);
                if (landing != null) {
                    boolean canCastFromLanding = this.computeDistance(landing, entity, targetPos);
                    double score = (double) (currentRotation.computeDistance(hopRot) / 20.0F)
                        + landing.distanceTo(targetPos) * 2.0
                        + (canCastFromLanding ? 0.0 : 5.0);
                    hops.add(new WitherImpactTargeter.SecondaryPositionState(
                        WitherImpactTargeter.ImpactKind.HOP,
                        candidateId,
                        "HOP",
                        hopRot,
                        landing,
                        true,
                        0,
                        score
                    ));
                }
            }
        }
        return hops;
    }

    private void evaluateImpactPoint(
        Vec3 eyeOrigin,
        Rotation currentRotation,
        WitherImpactTargeter.SecondaryPositionState previousPlan,
        Vec3 origin,
        Vec3 targetPos,
        WitherImpactTargeter.PositionState state,
        ArrayList<WitherImpactTargeter.SecondaryPositionState> candidates,
        int id,
        String label,
        Vec3 aimTarget
    ) {
        if (aimTarget.distanceToSqr(eyeOrigin) < 0.01) {
            return;
        }
        Rotation candidateRot = Rotation.COMPANION.resolveRotationSecondary(aimTarget, eyeOrigin);
        float turnDist = currentRotation.computeDistance(candidateRot);
        evaluateImpactCandidate(previousPlan, origin, targetPos, state, candidates, id, label, candidateRot, turnDist);
    }

    private void evaluateImpactCandidate(
        WitherImpactTargeter.SecondaryPositionState previousPlan,
        Vec3 origin,
        Vec3 targetPos,
        WitherImpactTargeter.PositionState state,
        ArrayList<WitherImpactTargeter.SecondaryPositionState> candidates,
        int id,
        String label,
        Rotation rotation,
        float turnDist
    ) {
        this.count++;
        boolean matchesPrevious = previousPlan != null
            && previousPlan.getEntry() == WitherImpactTargeter.ImpactKind.IMPACT
            && previousPlan.getCount() == id;
        Vec3 landing = this.resolveSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.IMPACT, origin);
        String rejection = this.computeDistance(origin, landing, targetPos, state.isEnabled(), matchesPrevious);
        if (rejection != null) {
            this.lookupMap.merge(rejection, 1, Integer::sum);
            return;
        }

        boolean movedBlock = this.canHandlePosition(origin, landing);
        int hitMobs = 1 + countMobsWithinExplosion(state.getItems(), landing);
        double rangeNorm = movedBlock ? this.entry.getCloseRangeThreshold() : this.entry.getExplosionRadius();
        double moveCost = movedBlock ? (double) RotationTimingCalculator.INSTANCE.getFactor() + 2.0 : 0.0;
        double score = (double) (turnDist / 20.0F)
            + moveCost
            - 3.0 * (double) (hitMobs - 1)
            + landing.distanceTo(targetPos) / rangeNorm;
        candidates.add(new WitherImpactTargeter.SecondaryPositionState(
            WitherImpactTargeter.ImpactKind.IMPACT,
            id,
            label,
            rotation,
            landing,
            movedBlock,
            hitMobs,
            score
        ));
    }

    private int countMobsWithinExplosion(List mobs, Vec3 landing) {
        if (mobs instanceof Collection && ((Collection) mobs).isEmpty()) {
            return 0;
        }
        double radiusSq = this.entry.getExplosionRadius() * this.entry.getExplosionRadius();
        int hitCount = 0;
        for (Object item : mobs) {
            LivingEntity mob = (LivingEntity) item;
            if (mob.position().distanceToSqr(landing) <= radiusSq) {
                if (++hitCount < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return hitCount;
    }

    private Pair resolvePair(WitherImpactTargeter.PositionState state, double radius) {
        double radiusSq = radius * radius;
        List<LivingEntity> nearby = new ArrayList<>();
        for (Object item : state.getItems()) {
            LivingEntity mob = (LivingEntity) item;
            if (mob.position().distanceToSqr(state.getSecondaryPosition()) <= radiusSq) {
                nearby.add(mob);
            }
        }
        if (nearby.isEmpty()) {
            return null;
        }

        Vec3 sum = state.getSecondaryPosition();
        for (LivingEntity mob : nearby) {
            sum = sum.add(mob.position());
        }
        return TuplesKt.to(sum.scale(1.0 / (double) (nearby.size() + 1)), nearby.size());
    }

    private String computeDistance(Vec3 origin, Vec3 landing, Vec3 targetPos, boolean noWalking, boolean wasActive) {
        double threshold = wasActive && landing.distanceTo(origin) <= 1.5
            ? this.entry.getExplosionRadius()
            : this.entry.getCloseRangeThreshold();
        if (landing.distanceToSqr(targetPos) > threshold * threshold) {
            return "far";
        }
        if (!this.canHandlePosition(origin, landing)) {
            return null;
        }
        return noWalking ? "moves" : (String) this.biHandler.invoke(origin, landing);
    }

    private Vec3 resolvePosition(
        Vec3 origin,
        Rotation rotation,
        WitherImpactTargeter.PositionState state,
        int hopDistance,
        boolean recordRejection
    ) {
        Vec3 landing = NativePathfinderBridge.INSTANCE.raycastTeleportPoint(origin, 1.62, rotation, hopDistance);
        if (landing == null) {
            return recordRejectionAndNull(recordRejection, "refused");
        }
        if (landing.distanceTo(origin) <= 1.5) {
            return recordRejectionAndNull(recordRejection, "short");
        }
        String customRejection = (String) this.biHandler.invoke(origin, landing);
        if (customRejection != null) {
            return recordRejectionAndNull(recordRejection, customRejection);
        }
        double distanceGain = origin.distanceTo(state.getSecondaryPosition()) - landing.distanceTo(state.getSecondaryPosition());
        if (distanceGain < 0.6 * (double) hopDistance && !this.computeDistance(landing, state.getEntry().getEntity(), state.getSecondaryPosition())) {
            return recordRejectionAndNull(recordRejection, "no gain");
        }
        return landing;
    }

    private Vec3 recordRejectionAndNull(boolean recordRejection, String reason) {
        if (recordRejection) {
            this.lookupMap.merge(reason, 1, Integer::sum);
        }
        return null;
    }

    private void updateEntry(
        WitherImpactTargeter.PositionState state,
        WitherImpactTargeter.SecondaryPositionState previousPlan,
        WitherImpactTargeter.SecondaryPositionState chosenPlan,
        Rotation currentRotation,
        long startNanos
    ) {
        double currentDist = NebulaRuntime.computeDistance(state.getPosition().distanceTo(state.getSecondaryPosition()), 1);
        String statsSummary = formatAttemptStats(startNanos);
        if (chosenPlan == null) {
            if (!this.enabled) {
                NebulaChatLogger.logText("Wither Impact", "No cast from here (d=" + currentDist + "), " + statsSummary);
            }
            this.enabled = true;
            return;
        }

        this.enabled = false;
        boolean samePlan = previousPlan != null
            && previousPlan.getEntry() == chosenPlan.getEntry()
            && previousPlan.getCount() == chosenPlan.getCount();
        if (!samePlan) {
            logChosenPlan(state, previousPlan, chosenPlan, currentRotation, currentDist, statsSummary);
        }
    }

    private String formatAttemptStats(long startNanos) {
        int rejectedTotal = CollectionsKt.sumOfInt(this.lookupMap.values());
        String rejectionBreakdown = this.lookupMap.isEmpty()
            ? ""
            : " (" + KotlinStdlib.joinToString(
                this.lookupMap.entrySet(),
                null,
                null,
                null,
                0,
                null,
                entryItem -> WitherImpactTargeter.resolveText((Entry) entryItem),
                31
            ) + ")";
        double elapsedMs = NebulaRuntime.computeDistance((double) (System.nanoTime() - startNanos) / 1_000_000.0, 2);
        return this.count + " tried, " + rejectedTotal + " rejected" + rejectionBreakdown + ", " + elapsedMs + " ms";
    }

    private void logChosenPlan(
        WitherImpactTargeter.PositionState state,
        WitherImpactTargeter.SecondaryPositionState previousPlan,
        WitherImpactTargeter.SecondaryPositionState chosenPlan,
        Rotation currentRotation,
        double currentDist,
        String statsSummary
    ) {
        String previousSuffix = previousPlan != null
            ? " (was " + previousPlan.getText() + " " + NebulaRuntime.computeDistance(previousPlan.getAmount(), 1) + ")"
            : "";
        double landingDist = NebulaRuntime.computeDistance(chosenPlan.getPosition().distanceTo(state.getSecondaryPosition()), 1);
        String actionSummary = chosenPlan.getEntry() == WitherImpactTargeter.ImpactKind.HOP
            ? "Hop " + currentDist + " -> " + landingDist + " from the target"
            : "Plan " + chosenPlan.getText() + " lands " + landingDist + " from the target, " + chosenPlan.getSecondaryCount() + " mobs";
        int turnDegrees = (int) currentRotation.computeDistance(chosenPlan.getRotation());
        double roundedScore = NebulaRuntime.computeDistance(chosenPlan.getAmount(), 1);
        NebulaChatLogger.logText(
            "Wither Impact",
            actionSummary + ", turn " + turnDegrees + ", score " + roundedScore + previousSuffix + ", " + statsSummary
        );
    }

    private boolean canHandlePosition(Vec3 origin, Vec3 landing) {
        return !Objects.equals(BlockPos.containing(landing), BlockPos.containing(origin));
    }

    public static final class PositionState {

        public final MobMotionTracker entry;
        public final Vec3 position;
        public final Vec3 secondaryPosition;
        public final boolean enabled;
        public final Integer count;
        public final List items;

        public PositionState(
            MobMotionTracker entry2,
            Vec3 position2,
            Vec3 secondaryPosition2,
            boolean enabled2,
            Integer count2,
            List items2
        ) {
            this.entry = entry2;
            this.position = position2;
            this.secondaryPosition = secondaryPosition2;
            this.enabled = enabled2;
            this.count = count2;
            this.items = items2;
        }

        public final MobMotionTracker getEntry() {
            return this.entry;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final Vec3 getSecondaryPosition() {
            return this.secondaryPosition;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final Integer getCount() {
            return this.count;
        }

        public final List getItems() {
            return this.items;
        }
    }

    public enum ImpactKind {
        IMPACT,
        HOP;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class SecondaryPositionState {

        public final WitherImpactTargeter.ImpactKind entry;
        public final int count;
        public final String text;
        public final Rotation rotation;
        public final Vec3 position;
        public final boolean enabled;
        public final int secondaryCount;
        public final double amount;
        public final boolean secondaryEnabled;

        public SecondaryPositionState(
            WitherImpactTargeter.ImpactKind entry2,
            int count2,
            String text2,
            Rotation rotation2,
            Vec3 position2,
            boolean enabled2,
            int secondaryCount2,
            double amount2
        ) {
            super();
            this.entry = entry2;
            this.count = count2;
            this.text = text2;
            this.rotation = rotation2;
            this.position = position2;
            this.enabled = enabled2;
            this.secondaryCount = secondaryCount2;
            this.amount = amount2;
            this.secondaryEnabled = this.entry == WitherImpactTargeter.ImpactKind.IMPACT && this.count == 0;
        }

        public final WitherImpactTargeter.ImpactKind getEntry() {
            return this.entry;
        }

        public final int getCount() {
            return this.count;
        }

        public final String getText() {
            return this.text;
        }

        public final Rotation getRotation() {
            return this.rotation;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }
    }
}
