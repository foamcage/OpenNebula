package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;

public final class ShortbowBallisticsSolver {
    public static final ShortbowBallisticsSolver INSTANCE = new ShortbowBallisticsSolver();
    private static final int DEFAULT_SIDE_ARROW_MAX_TICKS = 100;
    private static final int SCATTER_RAY_COUNT = 8;
    private static final double SCATTER_MULTIPLIER = 1.5;
    private static final double ACTIVE_BOUNDS_INFLATE = 0.1;

    private ShortbowBallisticsSolver() {
    }

    public final boolean canPosition(Vec3 eyePos, Rotation rotation, BowStats bowStats, BallisticsQuery ballisticsQuery) {
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyePos);
        Vec3 primaryVelocity = BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed());
        if (!this.canPosition(spawnOrigin, primaryVelocity, ballisticsQuery)) {
            return false;
        }
        if (this.hasBlockedScatterRay(spawnOrigin, primaryVelocity, bowStats.getScatter() * SCATTER_MULTIPLIER, ballisticsQuery)) {
            return false;
        }
        if (this.hasUnexpectedSideArrowHit(eyePos, rotation, bowStats, ballisticsQuery)) {
            return false;
        }
        return this.canPositionNow(eyePos, rotation, bowStats, ballisticsQuery);
    }

    private boolean hasBlockedScatterRay(Vec3 spawnOrigin, Vec3 primaryVelocity, double scatterDegrees, BallisticsQuery query) {
        for (Vec3 rayVelocity : this.buildScatterVelocities(primaryVelocity, scatterDegrees)) {
            if (!this.canPosition(spawnOrigin, rayVelocity, query)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasUnexpectedSideArrowHit(Vec3 eyePos, Rotation rotation, BowStats bowStats, BallisticsQuery query) {
        List<BowTrajectorySolver.MultiTargetHit> sideHits = collectItems(
            this, eyePos, rotation, bowStats, query.getItems(), 0, query.getHandlerCallback(), 16, null
        );
        for (BowTrajectorySolver.MultiTargetHit hit : sideHits) {
            if (hit != null
                && !(Boolean) query.getActiveHandlerCallback().invoke(hit)
                && (Boolean) query.getCurrentHandlerCallback().invoke(hit)) {
                return true;
            }
        }
        return false;
    }

    private boolean canPositionNow(Vec3 eyePos, Rotation rotation, BowStats bowStats, BallisticsQuery ballisticsQuery) {
        if (ballisticsQuery.getActiveItems().isEmpty()) {
            return true;
        }
        List<AABB> inflatedActiveBounds = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(ballisticsQuery.getActiveItems(), 10));
        for (Object item : ballisticsQuery.getActiveItems()) {
            inflatedActiveBounds.add(((AABB) item).inflate(ACTIVE_BOUNDS_INFLATE));
        }
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyePos);
        Vec3 primaryVelocity = BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed());
        List<Vec3> candidateVelocities = CollectionsKt.plus(
            CollectionsKt.listOf(primaryVelocity),
            this.buildScatterVelocities(primaryVelocity, bowStats.getScatter() * SCATTER_MULTIPLIER)
        );
        for (Vec3 velocity : candidateVelocities) {
            BowTrajectorySolver.MultiTargetHit hit = BowTrajectorySolver.traceMultipleTargetsDefault(
                BowTrajectorySolver.INSTANCE, spawnOrigin, velocity, inflatedActiveBounds, 0, ballisticsQuery.getHandlerCallback(), null, 40, null
            );
            if (this.hasProjectileTrace(hit)) {
                return false;
            }
        }
        List<BowTrajectorySolver.MultiTargetHit> sideHits = collectItems(
            this, eyePos, rotation, bowStats, inflatedActiveBounds, 0, ballisticsQuery.getHandlerCallback(), 16, null
        );
        for (BowTrajectorySolver.MultiTargetHit sideHit : sideHits) {
            if (this.hasProjectileTrace(sideHit)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasProjectileTrace(BowTrajectorySolver.MultiTargetHit multiTargetHit) {
        return multiTargetHit != null && multiTargetHit.getTargetIndex() >= 0;
    }

    public final List collectItems(Vec3 eyePos, Rotation rotation, BowStats bowStats, List targets, int maxTicks, Function1 blockPredicate) {
        BowStats.SideArrows sideArrows = bowStats.getSideArrows();
        if (sideArrows == null) {
            return CollectionsKt.emptyList();
        }
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyePos);
        Vec3 delayedPos = BowTrajectorySolver.INSTANCE.simulateUnobstructedPosition(
            spawnOrigin,
            BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed()),
            sideArrows.getDelay()
        );
        if (delayedPos == null) {
            return CollectionsKt.emptyList();
        }
        Vec3 droppedOrigin = delayedPos.subtract(0.0, sideArrows.getDrop(), 0.0);
        if (droppedOrigin == null) {
            return CollectionsKt.emptyList();
        }
        List<Float> yaws = sideArrows.getYaws();
        List<BowTrajectorySolver.MultiTargetHit> results = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(yaws, 10));
        Function1 marginProvider = tick -> resolveSideArrows(sideArrows, KotlinReflectBridge.unboxInt(tick));
        for (Object item : yaws) {
            float yawOffset = ((Number) item).floatValue();
            Vec3 sideVelocity = BowTrajectorySolver.INSTANCE.initialVelocity(
                new Rotation(rotation.getYaw() + yawOffset, rotation.getPitch()),
                bowStats.getSpeed()
            );
            results.add(BowTrajectorySolver.INSTANCE.traceMultipleTargets(
                droppedOrigin, sideVelocity, targets, maxTicks, blockPredicate, marginProvider
            ));
        }
        return results;
    }

    public static List collectItems(
        ShortbowBallisticsSolver solver,
        Vec3 eyePos,
        Rotation rotation,
        BowStats bowStats,
        List targets,
        int maxTicks,
        Function1 blockPredicate,
        int mask,
        Object marker
    ) {
        if ((mask & 16) != 0) {
            maxTicks = DEFAULT_SIDE_ARROW_MAX_TICKS;
        }
        return solver.collectItems(eyePos, rotation, bowStats, targets, maxTicks, blockPredicate);
    }

    public final Rotation resolveRotation(Vec3 eyePos, List candidatePoints, BowStats bowStats, BallisticsQuery ballisticsQuery) {
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyePos);
        MouseGcdGrid gcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
        for (Object item : candidatePoints) {
            Vec3 targetPoint = (Vec3) item;
            BowTrajectorySolver.AimSolution aimSolution = BowTrajectorySolver.INSTANCE.solveLeadingAim(
                spawnOrigin,
                bowStats.getSpeed(),
                tick -> resolvePosition(targetPoint, KotlinReflectBridge.unboxDouble(tick))
            );
            if (aimSolution == null || aimSolution.getRotation() == null) {
                continue;
            }
            Rotation candidateRotation = aimSolution.getRotation();
            Rotation validated = this.validateCandidateRotation(gcdGrid, eyePos, candidateRotation, bowStats, ballisticsQuery);
            if (validated != null) {
                return validated;
            }
        }
        return null;
    }

    private Rotation validateCandidateRotation(
        MouseGcdGrid gcdGrid,
        Vec3 eyePos,
        Rotation candidate,
        BowStats bowStats,
        BallisticsQuery query
    ) {
        if (gcdGrid != null) {
            return gcdGrid.findNearestValidStep(
                candidate,
                1,
                rotation -> canPositionAlt(eyePos, bowStats, query, (Rotation) rotation)
            );
        }
        return this.canPosition(eyePos, candidate, bowStats, query) ? candidate : null;
    }

    public final BowTrajectorySolver.MultiTargetHit resolveBallisticsQuery(
        Vec3 eyePos,
        Rotation rotation,
        BowStats bowStats,
        List targets,
        int maxTicks,
        Function1 blockPredicate
    ) {
        return BowTrajectorySolver.traceMultipleTargetsDefault(
            BowTrajectorySolver.INSTANCE,
            BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyePos),
            BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed()),
            targets,
            maxTicks,
            blockPredicate,
            null,
            32,
            null
        );
    }

    private boolean canPosition(Vec3 spawnOrigin, Vec3 velocity, BallisticsQuery query) {
        BowTrajectorySolver.MultiTargetHit hit = BowTrajectorySolver.traceMultipleTargetsDefault(
            BowTrajectorySolver.INSTANCE, spawnOrigin, velocity, query.getItems(), 0, query.getHandlerCallback(), null, 40, null
        );
        if (hit == null) {
            return false;
        }
        return (Boolean) query.getActiveHandlerCallback().invoke(hit);
    }

    private List<Vec3> buildScatterVelocities(Vec3 velocity, double scatterDegrees) {
        double speed = velocity.length();
        Vec3 forward = velocity.normalize();
        Vec3 rawRight = forward.cross(new Vec3(0.0, 1.0, 0.0));
        Vec3 right = rawRight.lengthSqr() < 1.0E-9 ? new Vec3(1.0, 0.0, 0.0) : rawRight.normalize();
        Vec3 up = right.cross(forward);
        double coneRadians = Math.toRadians(scatterDegrees);
        double sinCone = Math.sin(coneRadians);
        double cosCone = Math.cos(coneRadians);
        List<Vec3> rays = new ArrayList<>(SCATTER_RAY_COUNT);
        for (int idx = 0; idx < SCATTER_RAY_COUNT; idx++) {
            double angle = (Math.PI * 2.0) * (double) idx / (double) SCATTER_RAY_COUNT;
            Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle))).scale(sinCone);
            rays.add(forward.scale(cosCone).add(radial).scale(speed));
        }
        return rays;
    }

    public static final double resolveSideArrows(BowStats.SideArrows sideArrows, int tick) {
        return sideArrows.getMargin();
    }

    public static final Vec3 resolvePosition(Vec3 targetPos, double tick) {
        return targetPos;
    }

    public static final boolean canPositionAlt(Vec3 eyePos, BowStats bowStats, BallisticsQuery query, Rotation rotation) {
        return INSTANCE.canPosition(eyePos, rotation, bowStats, query);
    }

    public record BallisticsQuery(
        List items,
        Function1 handlerCallback,
        Function1 activeHandlerCallback,
        Function1 currentHandlerCallback,
        List activeItems
    ) {
        public BallisticsQuery(
            List items,
            Function1 handlerCallback,
            Function1 activeHandlerCallback,
            Function1 currentHandlerCallback,
            List activeItems,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(
                items,
                handlerCallback,
                activeHandlerCallback,
                currentHandlerCallback,
                (mask & 16) != 0 ? CollectionsKt.emptyList() : activeItems
            );
        }

        public BallisticsQuery(
            List items,
            Function1 handlerCallback,
            Function1 activeHandlerCallback,
            Function1 currentHandlerCallback
        ) {
            this(items, handlerCallback, activeHandlerCallback, currentHandlerCallback, null, 16, null);
        }

        public List getItems() {
            return this.items;
        }

        public Function1 getHandlerCallback() {
            return this.handlerCallback;
        }

        public Function1 getActiveHandlerCallback() {
            return this.activeHandlerCallback;
        }

        public Function1 getCurrentHandlerCallback() {
            return this.currentHandlerCallback;
        }

        public List getActiveItems() {
            return this.activeItems;
        }
    }
}
