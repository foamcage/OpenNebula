package zip.nebula.client.feature.slayer.inferno;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.BeamAngleSample;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.BeamSectorSnapshot;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardModels.UnownedBeamSnapshot;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class InfernoBeamScanner {

    private InfernoBeamScanner() {
    }

    public static void updateOwnedBeam() {
        LivingEntity currentQuazii = (LivingEntity) InfernoBossController.INSTANCE.getEntries()
            .get(InfernoBossController.QuaziiKind.QUAZII);
        if (currentQuazii != null && !Objects.equals(currentQuazii, InfernoHazardTracker.targetEntity)) {
            InfernoHazardTracker.INSTANCE.resetBeamTracking();
            InfernoHazardTracker.targetEntity = currentQuazii;
            InfernoHazardTracker.timestamp = InfernoHazardTracker.secondaryTimestamp;
        }
        LivingEntity quazii = InfernoHazardTracker.targetEntity;
        if (quazii == null) {
            return;
        }
        if (!MobHeadTextureUtil.matchesEntityAlt(quazii)) {
            NebulaChatLogger.logText("Inferno Hazards", "Beam ended (Quazii #" + quazii.getId() + " removed)");
            InfernoHazardTracker.INSTANCE.resetBeamTracking();
            return;
        }
        if (InfernoHazardTracker.fallbackTimestamp < 0L && quazii.isDeadOrDying()) {
            InfernoHazardTracker.fallbackTimestamp = InfernoHazardTracker.secondaryTimestamp;
            NebulaChatLogger.logText("Inferno Hazards", "Quazii #" + quazii.getId() + " died, its beam sweeps on for about 24t");
        }
        if (InfernoHazardTracker.primaryTimestamp < 0L) {
            if (quazii.getVehicle() != null) {
                return;
            }
            InfernoHazardTracker.secondaryNestedState = InfernoHazardTracker.secondaryTimestamp == InfernoHazardTracker.timestamp
                ? InfernoHazardTracker.primaryNestedState
                : InfernoHazardTracker.nestedState;
            InfernoHazardTracker.primaryTimestamp = InfernoHazardTracker.secondaryTimestamp;
        }
        Double floorY = InfernoMovementSimulator.INSTANCE.findStandableFloorY(quazii.getX(), quazii.getZ(), quazii.getY(), 3.5);
        InfernoHazardTracker.distance = floorY != null ? floorY : quazii.getY();
        InfernoHazardTracker.primaryDistance = InfernoHazardTracker.distance + 0.425;
        InfernoHazardTracker.secondaryDistance = InfernoHazardTracker.distance + 2.3;
        scanQuaziiGuardians(quazii);
        InfernoHazardTracker.value = computePredictedBeamAngle();
        if (InfernoHazardTracker.alternateNestedState == null) {
            predictInitialBeamDirection(quazii);
        }
    }

    private static void scanQuaziiGuardians(LivingEntity quazii) {
        List<Guardian> guardians = collectActiveGuardians(quazii.getBoundingBox().inflate(1.5), null);
        List<LivingEntity> stands = new ArrayList<>();
        for (Guardian guardian : guardians) {
            LivingEntity target = guardian.getActiveAttackTarget();
            if (target != null) {
                stands.add(target);
            }
        }
        BeamAngleSample lastSample = InfernoHazardTracker.pendingQueue.lastOrNull();
        if (stands.isEmpty()) {
            if (lastSample != null && InfernoHazardTracker.secondaryTimestamp - lastSample.getTimestamp() == 5L) {
                NebulaChatLogger.logText("Inferno Hazards", "Beam lost, predicting");
            }
            return;
        }
        recordQuaziiBeamSample(quazii, guardians, stands, lastSample);
    }

    private static void recordQuaziiBeamSample(
        LivingEntity quazii,
        List<Guardian> guardians,
        List<LivingEntity> stands,
        BeamAngleSample lastSample
    ) {
        List<Double> beamYs = collectBeamEndpointYs(guardians);
        InfernoHazardTracker.primaryDistance = CollectionsKt.minOrThrow(beamYs);
        InfernoHazardTracker.secondaryDistance = CollectionsKt.maxOrThrow(beamYs);

        double avgX = averageEntityCoord(stands, true) - quazii.getX();
        double avgZ = averageEntityCoord(stands, false) - quazii.getZ();
        double rawAngle = Math.toDegrees(Math.atan2(avgZ, avgX));
        Double predicted = computePredictedBeamAngle();
        double refAngle = predicted != null ? predicted : rawAngle;
        BeamAngleSample sample = new BeamAngleSample(
            InfernoHazardTracker.secondaryTimestamp,
            refAngle + Mth.wrapDegrees(rawAngle - refAngle)
        );
        if (lastSample != null && InfernoHazardTracker.secondaryTimestamp - lastSample.getTimestamp() > 5L) {
            long gap = InfernoHazardTracker.secondaryTimestamp - lastSample.getTimestamp();
            double diff = NebulaRuntime.computeDistance(sample.getDistance() - refAngle, 1);
            NebulaChatLogger.logText("Inferno Hazards", "Beam back after " + gap + "t, " + diff + " degrees off the prediction");
        }
        InfernoHazardTracker.pendingQueue.addLast(sample);
        if (InfernoHazardTracker.pendingQueue.size() > 6) {
            InfernoHazardTracker.pendingQueue.removeFirst();
        }
        updateBeamSpeedCalibration(guardians, stands, sample);
    }

    private static void updateBeamSpeedCalibration(
        List<Guardian> guardians,
        List<LivingEntity> stands,
        BeamAngleSample sample
    ) {
        BeamAngleSample firstSeen = InfernoHazardTracker.alternateNestedState;
        if (firstSeen == null) {
            InfernoHazardTracker.alternateNestedState = sample;
            logFirstBeamSighting(guardians, stands, sample);
            firstSeen = sample;
        }
        if (InfernoHazardTracker.fallbackNestedState == null
            && Math.abs(sample.getDistance() - firstSeen.getDistance()) > 1.0) {
            InfernoHazardTracker.fallbackNestedState = sample;
        }
        BeamAngleSample speedAnchor = InfernoHazardTracker.fallbackNestedState;
        if (speedAnchor != null && InfernoHazardTracker.secondaryTimestamp - speedAnchor.getTimestamp() >= 10L) {
            double rawSpeed = (sample.getDistance() - speedAnchor.getDistance())
                / (double) (InfernoHazardTracker.secondaryTimestamp - speedAnchor.getTimestamp());
            InfernoHazardTracker.fallbackDistance = RangesKt.coerceIn(rawSpeed, 2.5, 3.3);
            InfernoHazardTracker.enabled = true;
        }
    }

    private static void logFirstBeamSighting(
        List<Guardian> guardians,
        List<LivingEntity> stands,
        BeamAngleSample sample
    ) {
        double deg = NebulaRuntime.computeDistance(sample.getDistance(), 1);
        long sinceSpawn = InfernoHazardTracker.secondaryTimestamp - InfernoHazardTracker.timestamp;
        List<Double> guardianHeights = distinctRelativeHeights(guardians);
        List<Double> standHeights = distinctRelativeHeights(stands);
        double minRel = NebulaRuntime.computeDistance(InfernoHazardTracker.primaryDistance - InfernoHazardTracker.distance, 2);
        double maxRel = NebulaRuntime.computeDistance(InfernoHazardTracker.secondaryDistance - InfernoHazardTracker.distance, 2);
        NebulaChatLogger.logText(
            "Inferno Hazards",
            "Beam seen at " + deg + " degrees, " + sinceSpawn + "t after the spawn, guardians "
                + guardianHeights + ", stands " + standHeights + ", beams " + minRel + " to " + maxRel + " over its floor"
        );
    }

    private static double averageEntityCoord(List<LivingEntity> entities, boolean isX) {
        double sum = 0.0;
        for (LivingEntity entity : entities) {
            sum += isX ? entity.getX() : entity.getZ();
        }
        return sum / (double) entities.size();
    }

    private static List<Double> distinctRelativeHeights(List<? extends LivingEntity> entities) {
        List<Double> heights = new ArrayList<>(entities.size());
        for (LivingEntity entity : entities) {
            heights.add(NebulaRuntime.computeDistance(entity.getY() - InfernoHazardTracker.distance, 2));
        }
        return CollectionsKt.sorted(CollectionsKt.distinct(heights));
    }

    public static List<Double> collectBeamEndpointYs(List<Guardian> guardians) {
        List<Double> ys = new ArrayList<>(guardians.size() * 2);
        for (Guardian guardian : guardians) {
            ys.add(guardian.getEyeY());
            LivingEntity target = guardian.getActiveAttackTarget();
            if (target != null) {
                ys.add(target.getY() + (double) (target.getBbHeight() / 2.0F));
            }
        }
        return ys;
    }

    public static Double computePredictedBeamAngle() {
        if (InfernoHazardTracker.pendingQueue.isEmpty()) {
            return null;
        }
        double sum = 0.0;
        for (BeamAngleSample sample : InfernoHazardTracker.pendingQueue) {
            sum += sample.getDistance()
                + InfernoHazardTracker.fallbackDistance * (double) (InfernoHazardTracker.secondaryTimestamp - sample.getTimestamp());
        }
        return sum / (double) InfernoHazardTracker.pendingQueue.size();
    }

    private static void predictInitialBeamDirection(LivingEntity quazii) {
        double dx = MinecraftAccessor.getPlayer().getX() - quazii.getX();
        if (Math.abs(dx) < 0.3) {
            InfernoHazardTracker.fallbackItems = CollectionsKt.listOf(-90.0, 90.0);
        } else if (dx < 0.0) {
            InfernoHazardTracker.fallbackItems = CollectionsKt.listOf(-90.0);
        } else {
            InfernoHazardTracker.fallbackItems = CollectionsKt.listOf(90.0);
        }
        if (!InfernoHazardTracker.primaryEnabled
            && InfernoHazardTracker.secondaryTimestamp >= InfernoHazardTracker.primaryTimestamp
                + (long) InfernoHazardTracker.secondaryNestedState.getCount()) {
            InfernoHazardTracker.primaryEnabled = true;
            String dirLabel = describePredictedDirection(InfernoHazardTracker.fallbackItems);
            String stateLabel = InfernoHazardTracker.secondaryNestedState == InfernoHazardTracker.primaryNestedState
                ? "spawned unmounted"
                : "dismounted";
            NebulaChatLogger.logText(
                "Inferno Hazards",
                "Beam start predicted " + dirLabel + " of Quazii #" + quazii.getId() + " (" + stateLabel + ")"
            );
        }
    }

    private static String describePredictedDirection(List<Double> angles) {
        if (angles.size() == 2) {
            return "north or south";
        }
        return angles.get(0) == -90.0 ? "north" : "south";
    }

    public static void updateUnownedBeams() {
        LivingEntity ownedQuazii = InfernoHazardTracker.targetEntity;
        List<Guardian> nearby = collectActiveGuardians(
            MinecraftAccessor.getPlayer().getBoundingBox().inflate(12.0),
            ownedQuazii
        );
        Map<Long, List<Guardian>> grouped = new LinkedHashMap<>();
        for (Guardian guardian : nearby) {
            long key = InfernoHazardTracker.packCellKey(
                (int) Math.floor(guardian.getX() * 2.0),
                (int) Math.floor(guardian.getZ() * 2.0)
            );
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(guardian);
        }
        List<UnownedBeamSnapshot> snapshots = new ArrayList<>();
        for (List<Guardian> cluster : grouped.values()) {
            UnownedBeamSnapshot snapshot = buildUnownedBeamSnapshot(cluster);
            if (snapshot != null) {
                snapshots.add(snapshot);
            }
        }
        if (snapshots.size() > InfernoHazardTracker.alternateItems.size()) {
            NebulaChatLogger.logText("Inferno Hazards", "Unowned beam seen (" + snapshots.size() + " near)");
        }
        InfernoHazardTracker.alternateItems = snapshots;
    }

    private static List<Guardian> collectActiveGuardians(AABB searchBounds, LivingEntity excludeQuazii) {
        Sequence<?> entities = MobHeadTextureUtil.resolveSequenceForBounds(searchBounds);
        List<Guardian> result = new ArrayList<>();
        for (Object obj : KotlinResultUtils.iterable(entities)) {
            if (!(obj instanceof Guardian guardian) || guardian.getActiveAttackTarget() == null) {
                continue;
            }
            if (excludeQuazii != null && Math.hypot(guardian.getX() - excludeQuazii.getX(), guardian.getZ() - excludeQuazii.getZ()) <= 2.5) {
                continue;
            }
            result.add(guardian);
        }
        return result;
    }

    private static UnownedBeamSnapshot buildUnownedBeamSnapshot(List<Guardian> cluster) {
        Guardian lowest = cluster.get(0);
        for (int i = 1; i < cluster.size(); i++) {
            Guardian candidate = cluster.get(i);
            if (Double.compare(lowest.getY(), candidate.getY()) > 0) {
                lowest = candidate;
            }
        }
        LivingEntity stand = lowest.getActiveAttackTarget();
        if (stand == null) {
            return null;
        }
        double dist = Math.hypot(stand.getX() - lowest.getX(), stand.getZ() - lowest.getZ());
        if (dist <= 0.0) {
            return null;
        }
        double dirX = (stand.getX() - lowest.getX()) / dist;
        double dirZ = (stand.getZ() - lowest.getZ()) / dist;
        List<Double> ys = collectBeamEndpointYs(cluster);
        return new UnownedBeamSnapshot(
            lowest.getX() - dirX,
            lowest.getZ() - dirZ,
            lowest.getY(),
            CollectionsKt.minOrThrow(ys),
            CollectionsKt.maxOrThrow(ys),
            Math.toDegrees(Math.atan2(dirZ, dirX))
        );
    }

    public static List<BeamSectorSnapshot> resolveOwnedBeamSectors(double horizonTicks) {
        LivingEntity quazii = InfernoHazardTracker.targetEntity;
        if (quazii == null || InfernoHazardTracker.primaryTimestamp < 0L) {
            return CollectionsKt.emptyList();
        }
        double ageAtHorizon = (double) InfernoHazardTracker.secondaryTimestamp + horizonTicks - (double) InfernoHazardTracker.primaryTimestamp;
        if (ageAtHorizon < (double) InfernoHazardTracker.secondaryNestedState.getCount()) {
            return CollectionsKt.emptyList();
        }
        if (InfernoHazardTracker.fallbackTimestamp >= 0L
            && (double) InfernoHazardTracker.secondaryTimestamp + horizonTicks > (double) (InfernoHazardTracker.fallbackTimestamp + 24L)) {
            return CollectionsKt.emptyList();
        }
        List<Pair<Double, Double>> angleBands = computeOwnedAngleBands(horizonTicks, ageAtHorizon);
        List<BeamSectorSnapshot> sectors = new ArrayList<>(angleBands.size() * 2);
        for (Pair<Double, Double> band : angleBands) {
            sectors.addAll(buildBeamPair(
                quazii.getX(),
                quazii.getZ(),
                InfernoHazardTracker.distance,
                InfernoHazardTracker.primaryDistance,
                InfernoHazardTracker.secondaryDistance,
                band.component1(),
                band.component2()
            ));
        }
        return sectors;
    }

    private static List<Pair<Double, Double>> computeOwnedAngleBands(double horizonTicks, double ageAtHorizon) {
        Double currentAngle = InfernoHazardTracker.value;
        if (currentAngle != null) {
            double minSpeed = InfernoHazardTracker.enabled ? RangesKt.coerceAtLeast(InfernoHazardTracker.fallbackDistance - 0.2, 2.5) : 2.5;
            double maxSpeed = InfernoHazardTracker.enabled ? RangesKt.coerceAtMost(InfernoHazardTracker.fallbackDistance + 0.2, 3.3) : 3.3;
            return CollectionsKt.listOf(
                TuplesKt.to(currentAngle + minSpeed * horizonTicks - 3.0, currentAngle + maxSpeed * horizonTicks + 3.0)
            );
        }
        if (ageAtHorizon < (double) InfernoHazardTracker.secondaryNestedState.getPrimaryCount()) {
            return CollectionsKt.emptyList();
        }
        List<Pair<Double, Double>> bands = new ArrayList<>(InfernoHazardTracker.fallbackItems.size());
        double altLag = (double) InfernoHazardTracker.secondaryNestedState.getAlternateCount();
        double secLag = (double) InfernoHazardTracker.secondaryNestedState.getSecondaryCount();
        for (Double startAngle : InfernoHazardTracker.fallbackItems) {
            bands.add(TuplesKt.to(
                startAngle - 3.0 + 2.5 * Math.max(0.0, ageAtHorizon - altLag),
                startAngle + 3.0 + 3.3 * Math.max(0.0, ageAtHorizon - secLag)
            ));
        }
        return bands;
    }

    public static List<BeamSectorSnapshot> resolveUnownedBeamSectors(double horizonTicks) {
        List<BeamSectorSnapshot> sectors = new ArrayList<>(InfernoHazardTracker.alternateItems.size() * 2);
        for (UnownedBeamSnapshot beam : InfernoHazardTracker.alternateItems) {
            sectors.addAll(buildBeamPair(
                beam.getDistance(),
                beam.getPrimaryDistance(),
                beam.getSecondaryDistance(),
                beam.getAlternateDistance(),
                beam.getFallbackDistance(),
                beam.getExtendedDistance() + 2.5 * horizonTicks - 3.0,
                beam.getExtendedDistance() + 3.3 * horizonTicks + 3.0
            ));
        }
        return sectors;
    }

    private static List<BeamSectorSnapshot> buildBeamPair(
        double x,
        double z,
        double floorY,
        double minY,
        double maxY,
        double startDeg,
        double endDeg
    ) {
        return CollectionsKt.listOf(
            new BeamSectorSnapshot(x, z, floorY, minY, maxY, startDeg, endDeg, false),
            new BeamSectorSnapshot(x, z, floorY, minY, maxY, startDeg + 180.0, endDeg + 180.0, true)
        );
    }

    public static double computeSectorClearance(AABB bounds, BeamSectorSnapshot sector, double marginRadius) {
        double originX = sector.getDistance();
        double originZ = sector.getPrimaryDistance();
        double radialDist = Math.hypot(
            Math.max(0.0, Math.max(bounds.minX - originX, originX - bounds.maxX)),
            Math.max(0.0, Math.max(bounds.minZ - originZ, originZ - bounds.maxZ))
        );
        if (radialDist == 0.0) {
            return -0.4;
        }
        double centerAngle = Math.toDegrees(Math.atan2(bounds.getCenter().z - originZ, bounds.getCenter().x - originX));
        double[] minMax = computeCornerAngleOffsets(bounds, originX, originZ, centerAngle);
        double angularPadding = Math.toDegrees(Math.asin(Math.min(1.0, marginRadius / radialDist)));
        double boxMidAngle = centerAngle + (minMax[0] + minMax[1]) / 2.0;
        double sectorMid = (sector.getExtendedDistance() + sector.getInternalDistance()) / 2.0;
        double sectorHalfSpan = (sector.getInternalDistance() - sector.getExtendedDistance()) / 2.0;
        double angularGap = Math.abs(Mth.wrapDegrees(boxMidAngle - sectorMid))
            - sectorHalfSpan
            - angularPadding
            - (minMax[1] - minMax[0]) / 2.0;
        return Math.max(radialDist - sector.getDirectDistance(), Math.toRadians(angularGap) * radialDist);
    }

    private static double[] computeCornerAngleOffsets(AABB bounds, double originX, double originZ, double centerAngle) {
        double[] range = new double[]{Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        accumulateCornerAngle(originX, originZ, centerAngle, bounds.minX, bounds.minZ, range);
        accumulateCornerAngle(originX, originZ, centerAngle, bounds.minX, bounds.maxZ, range);
        accumulateCornerAngle(originX, originZ, centerAngle, bounds.maxX, bounds.minZ, range);
        accumulateCornerAngle(originX, originZ, centerAngle, bounds.maxX, bounds.maxZ, range);
        return range;
    }

    private static void accumulateCornerAngle(
        double originX,
        double originZ,
        double centerAngle,
        double cornerX,
        double cornerZ,
        double[] range
    ) {
        double rel = Mth.wrapDegrees(Math.toDegrees(Math.atan2(cornerZ - originZ, cornerX - originX)) - centerAngle);
        range[0] = Math.min(range[0], rel);
        range[1] = Math.max(range[1], rel);
    }

    public static void renderBeams(Render3DEvent event) {
        if (InfernoBossController.INSTANCE.getTimestamp() - InfernoHazardTracker.secondaryTimestamp > 2L) {
            return;
        }
        double leadTicks = InfernoHazardTracker.alternateDistance + (double) event.getTickDelta();
        Color ownedColor = InfernoHazardTracker.value != null
            ? InfernoHazardTracker.accentColor
            : InfernoHazardTracker.primaryAccentColor;
        for (BeamSectorSnapshot sector : resolveOwnedBeamSectors(leadTicks)) {
            renderSingleBeamSector(event, sector, ownedColor);
        }
        for (BeamSectorSnapshot sector : resolveUnownedBeamSectors(leadTicks)) {
            renderSingleBeamSector(event, sector, InfernoHazardTracker.secondaryAccentColor);
        }
    }

    private static void renderSingleBeamSector(Render3DEvent event, BeamSectorSnapshot sector, Color color) {
        if (sector.isEnabled()) {
            return;
        }
        double midRad = Math.toRadians((sector.getExtendedDistance() + sector.getInternalDistance()) / 2.0);
        double endX = sector.getDistance() + Math.cos(midRad) * sector.getDirectDistance();
        double endZ = sector.getPrimaryDistance() + Math.sin(midRad) * sector.getDirectDistance();
        List<Vec3> outline = CollectionsKt.listOf(
            new Vec3(sector.getDistance(), sector.getAlternateDistance(), sector.getPrimaryDistance()),
            new Vec3(endX, sector.getAlternateDistance(), endZ),
            new Vec3(endX, sector.getFallbackDistance(), endZ),
            new Vec3(sector.getDistance(), sector.getFallbackDistance(), sector.getPrimaryDistance()),
            new Vec3(sector.getDistance(), sector.getAlternateDistance(), sector.getPrimaryDistance())
        );
        WorldRender3D.INSTANCE.handleRenderDEventAlt(event, outline, color, 2.0, false);
    }
}
