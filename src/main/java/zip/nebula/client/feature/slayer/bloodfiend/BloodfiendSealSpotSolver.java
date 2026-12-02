package zip.nebula.client.feature.slayer.bloodfiend;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class BloodfiendSealSpotSolver {
    public static final Color SAFE_ZONE_COLOR = new Color(255, 220, 60, 180);
    public static final Color STONEWRATH_COLOR = new Color(255, 70, 70, 180);

    private static final Comparator<Vec3> SEAL_ORDER_COMPARATOR = ComparisonsKt.compareBy(
        new Function1[]{
            vec -> ((Vec3) vec).x,
            vec -> ((Vec3) vec).y,
            vec -> ((Vec3) vec).z
        }
    );

    private final ArrayList<Vec3> activeSeals = new ArrayList<>(3);
    private final ArrayList<Vec3> subsetCentroids = new ArrayList<>(8);
    private final ArrayList<CandidateSpot> standableCandidates = new ArrayList<>();

    private Vec3 currentSafeSpot;
    private Vec3 stonewrathCenter;

    public void clearSeals() {
        this.activeSeals.clear();
    }

    public void resetBossState() {
        this.currentSafeSpot = null;
        this.stonewrathCenter = null;
    }

    public Vec3 getStonewrathCenter() {
        return this.stonewrathCenter;
    }

    public void clearStonewrathIfEnded(BloodfiendArenaPositioner positioner) {
        if (this.currentSafeSpot != null) {
            positioner.stopMechanicWalk();
        }
        this.currentSafeSpot = null;
        this.stonewrathCenter = null;
    }

    public void clearIdleSafeSpotIfNoStonewrath() {
        if (this.stonewrathCenter == null) {
            this.currentSafeSpot = null;
        }
    }

    public void renderActiveCircle(Render3DEvent event, BloodfiendArenaPositioner positioner) {
        Vec3 circleCenter = this.stonewrathCenter != null ? this.stonewrathCenter : this.currentSafeSpot;
        if (circleCenter == null) {
            return;
        }
        Color renderColor = this.stonewrathCenter == null ? SAFE_ZONE_COLOR : STONEWRATH_COLOR;
        WorldRender3D.handleWorldRenderAlt(
            WorldRender3D.INSTANCE,
            event,
            circleCenter,
            positioner.expandSafeRadius(6.0),
            0.1,
            renderColor,
            false,
            0,
            32,
            null
        );
    }

    public void updateSafePosition(
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        BloodfiendArenaPositioner positioner,
        Vec3 ichorOrigin,
        String macroName
    ) {
        Vec3 stonewrathArea = snapshot.getStonewrathLandingArea();
        if (stonewrathArea == null) {
            boolean periodicCheck = this.currentSafeSpot == null || MinecraftAccessor.getPlayer().tickCount % 5 == 0;
            if (periodicCheck && (refreshNearbySeals() || this.currentSafeSpot == null)) {
                this.currentSafeSpot = solveBestSealPosition(positioner);
            }
        } else if (this.stonewrathCenter == null) {
            this.stonewrathCenter = stonewrathArea;
            positioner.stopMechanicWalk();
            Vec3 playerPos = MinecraftAccessor.getPlayer().position();
            if (positioner.isOutsideSafeRadius(playerPos.x, playerPos.z, stonewrathArea, 6.0)) {
                this.currentSafeSpot = playerPos;
            } else {
                this.currentSafeSpot = positioner.findSafeStandableVec(stonewrathArea, 6.0, ichorOrigin);
            }
            if (this.currentSafeSpot == null) {
                NebulaChatLogger.processTextSecondary(macroName, "No safe path out of Stonewrath.");
            }
        }

        if (this.currentSafeSpot != null) {
            double tolerance = stonewrathArea == null ? 0.1 : 0.2;
            positioner.walkToSpot(this.currentSafeSpot, tolerance, macroName);
        }
    }

    private boolean refreshNearbySeals() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 playerPos = player.position();
        int prevSize = this.activeSeals.size();
        Vec3 prevFirst = CollectionsKt.getOrNull(this.activeSeals, 0);
        Vec3 prevSecond = CollectionsKt.getOrNull(this.activeSeals, 1);
        Vec3 prevThird = CollectionsKt.getOrNull(this.activeSeals, 2);
        this.activeSeals.clear();

        for (ArmorStand stand : MinecraftAccessor.getLevel().getEntitiesOfClass(ArmorStand.class, player.getBoundingBox().inflate(12.0))) {
            if (!SkullTextureResolver.INSTANCE.canHandleEntitySecondary(stand)) {
                continue;
            }
            double eyeOffset = stand.isSmall() ? 0.9875 : stand.getType().getDimensions().eyeHeight();
            Vec3 sealPos = stand.position().add(0.0, eyeOffset, 0.0);
            double distSq = sealPos.distanceToSqr(playerPos);
            if (distSq <= 144.0) {
                insertClosestSeal(sealPos, distSq, playerPos);
            }
        }

        CollectionsKt.sortWith(this.activeSeals, SEAL_ORDER_COMPARATOR);
        return prevSize != this.activeSeals.size()
            || !Objects.equals(prevFirst, CollectionsKt.getOrNull(this.activeSeals, 0))
            || !Objects.equals(prevSecond, CollectionsKt.getOrNull(this.activeSeals, 1))
            || !Objects.equals(prevThird, CollectionsKt.getOrNull(this.activeSeals, 2));
    }

    private void insertClosestSeal(Vec3 sealPos, double distSq, Vec3 playerPos) {
        int insertIndex = 0;
        while (insertIndex < this.activeSeals.size() && this.activeSeals.get(insertIndex).distanceToSqr(playerPos) <= distSq) {
            insertIndex++;
        }
        if (insertIndex < 3) {
            if (this.activeSeals.size() == 3) {
                this.activeSeals.remove(2);
            }
            this.activeSeals.add(insertIndex, sealPos);
        }
    }

    private Vec3 solveBestSealPosition(BloodfiendArenaPositioner positioner) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (this.activeSeals.isEmpty()) {
            return playerPos;
        }

        Vec3 centroidCandidate = findReachableCentroidSpot(playerPos, positioner);
        if (centroidCandidate != null
            && countSealsWithinRange(centroidCandidate.x, centroidCandidate.y, centroidCandidate.z) == this.activeSeals.size()) {
            return centroidCandidate;
        }

        Vec3 baseline = centroidCandidate != null ? centroidCandidate : playerPos;
        return searchGridImprovementAroundSeals(playerPos, baseline, positioner);
    }

    private Vec3 findReachableCentroidSpot(Vec3 playerPos, BloodfiendArenaPositioner positioner) {
        populateSubsetCentroidsAndCircumcenter();
        collectStandableProjections(playerPos, positioner);
        CollectionsKt.sortWith(this.standableCandidates, CandidateSpot.COMPARATOR);

        Vec3 snappedStart = PathGeometryHelper.INSTANCE.getSnappedStartPos();
        for (CandidateSpot candidate : this.standableCandidates) {
            if (playerPos.distanceToSqr(candidate.pos()) <= 0.01
                || BloodfiendArenaPositioner.hasShortWalkRoute(snappedStart, candidate.pos())) {
                return candidate.pos();
            }
        }
        return null;
    }

    private void populateSubsetCentroidsAndCircumcenter() {
        this.subsetCentroids.clear();
        int maskLimit = 1 << this.activeSeals.size();
        for (int mask = 1; mask < maskLimit; mask++) {
            double sumX = 0.0;
            double sumY = 0.0;
            double sumZ = 0.0;
            int count = 0;
            for (int bit = 0; bit < this.activeSeals.size(); bit++) {
                if ((mask & (1 << bit)) != 0) {
                    Vec3 seal = this.activeSeals.get(bit);
                    sumX += seal.x;
                    sumY += seal.y;
                    sumZ += seal.z;
                    count++;
                }
            }
            this.subsetCentroids.add(new Vec3(sumX / count, sumY / count, sumZ / count));
        }

        if (this.activeSeals.size() == 3) {
            addCircumcenterIfNonCollinear(this.activeSeals.get(0), this.activeSeals.get(1), this.activeSeals.get(2));
        }
    }

    private void addCircumcenterIfNonCollinear(Vec3 a, Vec3 b, Vec3 c) {
        double bx = b.x - a.x;
        double bz = b.z - a.z;
        double cx = c.x - a.x;
        double cz = c.z - a.z;
        double determinant = 2.0 * (bx * cz - bz * cx);
        if (Math.abs(determinant) <= 1.0E-6) {
            return;
        }
        double bLenSq = bx * bx + bz * bz;
        double cLenSq = cx * cx + cz * cz;
        this.subsetCentroids.add(
            new Vec3(
                a.x + (cz * bLenSq - bz * cLenSq) / determinant,
                (a.y + b.y + c.y) / 3.0,
                a.z + (bx * cLenSq - cx * bLenSq) / determinant
            )
        );
    }

    private void collectStandableProjections(Vec3 playerPos, BloodfiendArenaPositioner positioner) {
        this.standableCandidates.clear();
        MutableBlockPos cursor = new MutableBlockPos();
        ClientLevel level = MinecraftAccessor.getLevel();

        for (Vec3 centroid : this.subsetCentroids) {
            if (countSealsWithinRange(centroid.x, centroid.y, centroid.z) == 0) {
                continue;
            }
            int topY = (int) Math.floor(centroid.y + 0.5);
            int minY = (int) Math.floor(centroid.y - 2.0);
            for (int y = topY; y >= minY; y--) {
                cursor.set((int) Math.floor(centroid.x), y, (int) Math.floor(centroid.z));
                VoxelShape shape = level.getBlockState(cursor).getCollisionShape(level, cursor);
                if (shape.isEmpty()) {
                    continue;
                }
                double surfaceY = (double) y + shape.max(Axis.Y);
                int coveredCount = countSealsWithinRange(centroid.x, surfaceY, centroid.z);
                if (coveredCount > 0 && isClearProjectionSpot(level, cursor, centroid.x, surfaceY, centroid.z, positioner)) {
                    Vec3 spot = new Vec3(centroid.x, surfaceY, centroid.z);
                    this.standableCandidates.add(
                        new CandidateSpot(
                            spot,
                            coveredCount,
                            maxSealDistSqWithinRange(spot.x, spot.y, spot.z),
                            playerPos.distanceToSqr(spot)
                        )
                    );
                }
            }
        }
    }

    private boolean isClearProjectionSpot(
        ClientLevel level,
        MutableBlockPos blockPos,
        double x,
        double surfaceY,
        double z,
        BloodfiendArenaPositioner positioner
    ) {
        AABB playerBox = new AABB(x - 0.3, surfaceY + 0.07, z - 0.3, x + 0.3, surfaceY + 1.8, z + 0.3);
        return !positioner.isNearVoid(blockPos, 1) && level.noCollision(MinecraftAccessor.getPlayer(), playerBox);
    }

    private Vec3 searchGridImprovementAroundSeals(Vec3 playerPos, Vec3 baseline, BloodfiendArenaPositioner positioner) {
        CandidateSpot best = new CandidateSpot(
            baseline,
            countSealsWithinRange(baseline.x, baseline.y, baseline.z),
            maxSealDistSqWithinRange(baseline.x, baseline.y, baseline.z),
            playerPos.distanceToSqr(baseline)
        );
        MutableBlockPos cursor = new MutableBlockPos();
        ClientLevel level = MinecraftAccessor.getLevel();

        for (Vec3 seal : this.activeSeals) {
            best = scanSealNeighborhood(seal, playerPos, level, cursor, positioner, best);
        }

        Vec3 improved = best.pos();
        if (!Objects.equals(improved, baseline)
            && !BloodfiendArenaPositioner.hasShortWalkRoute(PathGeometryHelper.INSTANCE.getSnappedStartPos(), improved)) {
            return baseline;
        }
        return improved;
    }

    private CandidateSpot scanSealNeighborhood(
        Vec3 seal,
        Vec3 playerPos,
        ClientLevel level,
        MutableBlockPos cursor,
        BloodfiendArenaPositioner positioner,
        CandidateSpot currentBest
    ) {
        CandidateSpot best = currentBest;
        int centerX = (int) Math.floor(seal.x);
        int centerY = (int) Math.floor(seal.y) - 1;
        int centerZ = (int) Math.floor(seal.z);
        for (int dx = -4; dx < 5; dx++) {
            for (int dz = -4; dz < 5; dz++) {
                best = scanSealColumn(centerX + dx, centerY, centerZ + dz, playerPos, level, cursor, positioner, best);
            }
        }
        return best;
    }

    private CandidateSpot scanSealColumn(
        int x,
        int centerY,
        int z,
        Vec3 playerPos,
        ClientLevel level,
        MutableBlockPos cursor,
        BloodfiendArenaPositioner positioner,
        CandidateSpot currentBest
    ) {
        CandidateSpot best = currentBest;
        for (int dy = -2; dy < 3; dy++) {
            cursor.set(x, centerY + dy, z);
            BlockState state = WorldUtils.getBlockStateOrCached(cursor);
            VoxelShape shape = state.getCollisionShape(level, cursor);
            if (shape.isEmpty()) {
                continue;
            }
            Vec3 candPos = new Vec3((double) x + 0.5, (double) cursor.getY() + shape.max(Axis.Y), (double) z + 0.5);
            CandidateSpot candidate = new CandidateSpot(
                candPos,
                countSealsWithinRange(candPos.x, candPos.y, candPos.z),
                maxSealDistSqWithinRange(candPos.x, candPos.y, candPos.z),
                playerPos.distanceToSqr(candPos)
            );
            if (CandidateSpot.COMPARATOR.compare(candidate, best) < 0
                && PlayerSpatialUtil.isStandableBlockState(cursor, state)
                && !positioner.isNearVoid(cursor, 1)) {
                best = candidate;
            }
        }
        return best;
    }

    public int countSealsWithinRange(double x, double y, double z) {
        int count = 0;
        for (Vec3 seal : this.activeSeals) {
            if (seal.distanceToSqr(x, y, z) <= 16.0) {
                count++;
            }
        }
        return count;
    }

    public double maxSealDistSqWithinRange(double x, double y, double z) {
        double maxDistSq = 0.0;
        for (Vec3 seal : this.activeSeals) {
            double distSq = seal.distanceToSqr(x, y, z);
            if (distSq <= 16.0) {
                maxDistSq = Math.max(maxDistSq, distSq);
            }
        }
        return maxDistSq;
    }

    public record CandidateSpot(Vec3 pos, int sealCount, double maxSealDistSq, double playerDistSq) {
        public static final Comparator<CandidateSpot> COMPARATOR = (first, second) -> {
            int countCmp = Integer.compare(second.sealCount, first.sealCount);
            if (countCmp != 0) {
                return countCmp;
            }
            int sealDistCmp = Double.compare(first.maxSealDistSq, second.maxSealDistSq);
            if (sealDistCmp != 0) {
                return sealDistCmp;
            }
            return Double.compare(first.playerDistSq, second.playerDistSq);
        };
    }
}
