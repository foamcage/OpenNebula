package zip.nebula.client.feature.slayer.inferno;

import java.util.ArrayList;
import java.util.List;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;

public final class InfernoMoveModels {

    private InfernoMoveModels() {
    }

    public enum MovePriority {
        PIT(false, true),
        BURN(true, true),
        BEAM(false, true),
        HOP(false, true),
        BACK(false, false),
        SPOT(false, false),
        REACH(false, false);

        public static final EnumEntries<MovePriority> ENTRIES = EnumEntriesKt.enumEntries(values());

        private final boolean allowEdge;
        private final boolean urgent;

        MovePriority(boolean allowEdge, boolean urgent) {
            this.allowEdge = allowEdge;
            this.urgent = urgent;
        }

        MovePriority(boolean allowEdge, boolean urgent, int mask, DefaultConstructorMarker marker) {
            this((mask & 1) == 0 && allowEdge, (mask & 2) == 0 && urgent);
        }

        public boolean isAllowEdge() {
            return this.allowEdge;
        }

        public boolean isUrgent() {
            return this.urgent;
        }

        public static EnumEntries<MovePriority> getEntries() {
            return ENTRIES;
        }
    }

    public record TimedInput(WalkPathExecutor.Controls input, int ticks) {

        public WalkPathExecutor.Controls getInput() {
            return this.input;
        }

        public int getTicks() {
            return this.ticks;
        }

        @Override
        public String toString() {
            List<String> keys = new ArrayList<>(5);
            if (this.input.getForward() > 0) {
                keys.add("W");
            }
            if (this.input.getForward() < 0) {
                keys.add("S");
            }
            if (this.input.getStrafe() > 0) {
                keys.add("A");
            }
            if (this.input.getStrafe() < 0) {
                keys.add("D");
            }
            if (this.input.isSneak()) {
                keys.add("sneak");
            }
            return KotlinStringUtils.joinToString(keys, " ") + " " + this.ticks + "t";
        }
    }

    public record TapCandidate(TimedInput timedInput, Vec3 endPosition, boolean crossedBeam) {

        public TimedInput getTimedInput() {
            return this.timedInput;
        }

        public Vec3 getEndPosition() {
            return this.endPosition;
        }

        public boolean isCrossedBeam() {
            return this.crossedBeam;
        }
    }

    public record TapBatch(List<TapCandidate> candidates, List<String> failures) {

        public List<TapCandidate> getCandidates() {
            return this.candidates;
        }

        public List<String> getFailures() {
            return this.failures;
        }
    }

    public record TapGuard(
        Function1<Vec3, Boolean> arrivedPredicate,
        Function1<Vec3, Boolean> safetyPredicate,
        Function0<Boolean> shouldHoldSupplier
    ) {

        public Function1<Vec3, Boolean> getArrivedPredicate() {
            return this.arrivedPredicate;
        }

        public Function1<Vec3, Boolean> getSafetyPredicate() {
            return this.safetyPredicate;
        }

        public Function0<Boolean> getShouldHoldSupplier() {
            return this.shouldHoldSupplier;
        }
    }

    public record SpotGoal(
        Function1<Vec3, Double> errorDistance,
        Function1<Vec3, Boolean> safetyPredicate,
        String label
    ) {

        public Function1<Vec3, Double> getErrorDistance() {
            return this.errorDistance;
        }

        public Function1<Vec3, Boolean> getSafetyPredicate() {
            return this.safetyPredicate;
        }

        public String getLabel() {
            return this.label;
        }

        public boolean holds(Vec3 vec) {
            return ((Number) this.errorDistance.invoke(vec)).doubleValue() <= 0.0
                && Boolean.TRUE.equals(this.safetyPredicate.invoke(vec));
        }
    }

    public static final class MovePlan {

        private final MovePriority priority;
        private final Vec3 walkTarget;
        private final TimedInput timedInput;
        private final TapGuard guard;
        private int elapsedTicks;
        private long releasedAtTick = -1L;

        public MovePlan(MovePriority priority, Vec3 walkTarget, TimedInput timedInput, TapGuard guard) {
            this.priority = priority;
            this.walkTarget = walkTarget;
            this.timedInput = timedInput;
            this.guard = guard;
        }

        public MovePlan(
            MovePriority priority,
            Vec3 walkTarget,
            TimedInput timedInput,
            TapGuard guard,
            int mask,
            DefaultConstructorMarker marker
        ) {
            this(
                priority,
                maskNull(walkTarget, mask, 2),
                maskNull(timedInput, mask, 4),
                maskNull(guard, mask, 8)
            );
        }

        private static <T> T maskNull(T value, int mask, int bit) {
            return (mask & bit) != 0 ? null : value;
        }

        public MovePlan(MovePriority priority, Vec3 walkTarget) {
            this(priority, walkTarget, null, null);
        }

        public MovePlan(MovePriority priority, TimedInput timedInput, TapGuard guard) {
            this(priority, null, timedInput, guard);
        }

        public MovePlan(MovePriority priority) {
            this(priority, null, null, null);
        }

        public MovePriority getPriority() {
            return this.priority;
        }

        public Vec3 getWalkTarget() {
            return this.walkTarget;
        }

        public TimedInput getTimedInput() {
            return this.timedInput;
        }

        public TapGuard getGuard() {
            return this.guard;
        }

        public int getElapsedTicks() {
            return this.elapsedTicks;
        }

        public void setElapsedTicks(int elapsedTicks) {
            this.elapsedTicks = elapsedTicks;
        }

        public long getReleasedAtTick() {
            return this.releasedAtTick;
        }

        public void setReleasedAtTick(long releasedAtTick) {
            this.releasedAtTick = releasedAtTick;
        }
    }
}
