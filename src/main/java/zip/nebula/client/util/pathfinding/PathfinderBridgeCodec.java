package zip.nebula.client.util.pathfinding;

import java.util.ArrayList;
import java.util.List;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.io.LittleEndianByteWriter;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathBinaryReader;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.ReplanContext;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.search.PlanMix;
import zip.nebula.client.util.pathfinding.search.PlanRequest;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;

final class PathfinderBridgeCodec {
    private PathfinderBridgeCodec() {
    }

    static void serializePlanRequest(LittleEndianByteWriter writer, PlanRequest planRequest) {
        writer.resolvePosition(planRequest.getStart());
        writer.resolveEnabled(planRequest.isStartFlying());
        writer.resolvePosition(planRequest.getGoal());
        writer.resolveFactor(planRequest.getRadius());
        writer.resolveCountPrimary(planRequest.getModes().getBitmask());
        writeTimingProfile(writer, planRequest.getTiming());
        planRequest.getWalk().writeCostsToBuffer(writer);
        writer.resolveDistance(planRequest.getEtherwarpRange());
        writer.resolveDistance(planRequest.getEtherwarpEyeHeight());
        writer.resolveEnabled(planRequest.isZpew());
        writer.resolveCountSecondary(planRequest.getEtherwarpSuccessors());
        writer.resolveCountAlternate(planRequest.getAotvDistance());
        writer.resolveDistance(planRequest.getAotvEyeHeight());
        applyLookTarget(writer, planRequest.getGrid());
        writer.resolveEnabled(planRequest.isSmooth());
        planRequest.getRules().writeTo(writer);
        writer.resolveDistance(planRequest.getFlyMargin());
        writer.resolveCount(planRequest.getMaxAnchors());
        writePlanCollections(writer, planRequest);
        writer.resolveFactor(planRequest.getTakeoffRise());
        writeModeWeights(writer, planRequest.getWeights());
    }

    private static void writeTimingProfile(LittleEndianByteWriter writer, PathTimingProfile timing) {
        writer.resolveFactor(timing.getWalkSpeed())
            .resolveFactor(timing.getFlySpeed())
            .resolveFactor(timing.getTakeoff())
            .resolveFactor(timing.getLanding())
            .resolveFactor(timing.getEtherwarp())
            .resolveFactor(timing.getAotv())
            .resolveFactor(timing.getPerDegree())
            .resolveFactor(timing.getAim())
            .resolveFactor(timing.getEwAim())
            .resolveFactor(timing.getEwPerDegree());
    }

    private static void writePlanCollections(LittleEndianByteWriter writer, PlanRequest planRequest) {
        writer.resolveCollection(
            planRequest.getAvoid(),
            ((Function2) (w, pos) -> NativePathfinderBridge.writeWalkTargetBlockPos((LittleEndianByteWriter) w, (BlockPos) pos))
        );
        writer.resolveCollection(
            planRequest.getStages(),
            ((Function2) (w, target) -> NativePathfinderBridge.writeWarpNode((LittleEndianByteWriter) w, (EtherwarpTarget) target))
        );
        writer.resolveCollection(
            planRequest.getNoTeleport(),
            ((Function2) (w, bounds) -> NativePathfinderBridge.writeExclusionAabb((LittleEndianByteWriter) w, (AABB) bounds))
        );
        writer.resolveCollection(
            planRequest.getBlacklisted(),
            ((Function2) (w, region) -> NativePathfinderBridge.writeWalkExclusionRegion((LittleEndianByteWriter) w, (SpatialRegion) region))
        );
    }

    private static void writeModeWeights(LittleEndianByteWriter writer, ModeWeights weights) {
        writer.resolveFactor(weights.getWalk())
            .resolveFactor(weights.getFly())
            .resolveFactor(weights.getEtherwarp())
            .resolveFactor(weights.getAotv())
            .resolveFactor(weights.getWarpAtEnd());
    }

    static void serializeWalkRequest(
        LittleEndianByteWriter writer,
        Vec3 start,
        List goals,
        WalkCosts walkCosts,
        float radius,
        boolean smooth,
        SmoothRules smoothRules,
        List avoid
    ) {
        writer.resolvePosition(start);
        writer.resolveCollection(
            goals,
            ((Function2) (w, vec) -> NativePathfinderBridge.writeGoalVec3((LittleEndianByteWriter) w, (Vec3) vec))
        );
        writer.resolveFactor(radius);
        walkCosts.writeCostsToBuffer(writer);
        writer.resolveEnabled(smooth);
        smoothRules.writeTo(writer);
        writer.resolveCollection(
            avoid,
            ((Function2) (w, region) -> NativePathfinderBridge.writePlanExclusionRegion((LittleEndianByteWriter) w, (SpatialRegion) region))
        );
    }

    static void serializeReplanFull(
        LittleEndianByteWriter writer,
        int planId,
        ReplanContext replanContext,
        SearchBudget searchBudget
    ) {
        searchBudget.writeTo(writer);
        writer.resolveCount(planId);
        writer.resolvePosition(replanContext.getFrom());
        writer.resolveCountPrimary(replanContext.getMotion().getCount());
        Integer segment = replanContext.getSegment();
        writer.resolveCountSecondary(segment != null ? segment : '\uffff');
        writer.resolveTarget(replanContext.getView());
        writer.resolveCollection(
            replanContext.getAvoid(),
            ((Function2) (w, pos) -> NativePathfinderBridge.writePlanBlockPos((LittleEndianByteWriter) w, (BlockPos) pos))
        );
        writer.resolveCollection(
            replanContext.getRefused(),
            ((Function2) (w, pair) -> NativePathfinderBridge.writeBlockPosPair((LittleEndianByteWriter) w, (Pair) pair))
        );
        writer.resolveEnabled(replanContext.isFresh());
    }

    static PathPlan readPlanResult(PathBinaryReader reader) {
        if (reader.isBinaryReader()) {
            return new PathPlan(PathSearchStatus.NOT_READY, -1.0F, 0, CollectionsKt.emptyList());
        }
        PathSearchStatus status = PathSearchStatus.Companion.computePathSearchStatus(reader.getBinaryReaderSafe());
        if (status.isEnabled()) {
            return new PathPlan(status, -1.0F, 0, CollectionsKt.emptyList());
        }

        float cost = reader.getBinaryReader();
        int nodes = reader.getBinaryReaderNow();
        int segmentCount = reader.getBinaryReaderFast();
        List<PathSegment> segments = new ArrayList<>(segmentCount);
        for (int i = 0; i < segmentCount; i++) {
            segments.add(readPlanSegment(reader));
        }
        PlanMix mix = new PlanMix(
            reader.getBinaryReader(),
            reader.getBinaryReader(),
            reader.getBinaryReader(),
            reader.getBinaryReader()
        );
        return new PathPlan(status, cost, nodes, segments, mix);
    }

    private static PathSegment readPlanSegment(PathBinaryReader reader) {
        return switch (reader.getBinaryReaderSafe()) {
            case 0 -> new PathSegment.Walk(
                PathPoint.COMPANION.resolveItems(reader),
                PathPoint.COMPANION.resolveItems(reader),
                ParkourJump.COMPANION.readList(reader),
                readFloatList(reader)
            );
            case 1 -> readFlySegment(reader);
            case 2 -> new PathSegment.Etherwarp(EtherwarpTeleport.COMPANION.collectItems(reader));
            default -> readAotvSegment(reader);
        };
    }

    private static PathSegment.Fly readFlySegment(PathBinaryReader reader) {
        boolean takeoff = reader.shouldBinaryReader();
        boolean landing = reader.shouldBinaryReader();
        int pointCount = reader.getBinaryReaderNow();
        List<Vec3> points = new ArrayList<>(pointCount);
        for (int j = 0; j < pointCount; j++) {
            points.add(reader.getPosition());
        }
        return new PathSegment.Fly(points, takeoff, landing);
    }

    private static PathSegment.Aotv readAotvSegment(PathBinaryReader reader) {
        int count = reader.getBinaryReaderFast();
        List<AotvTeleport> teleports = new ArrayList<>(count);
        for (int j = 0; j < count; j++) {
            teleports.add(new AotvTeleport(reader.getRotation(), reader.getPosition()));
        }
        return new PathSegment.Aotv(teleports);
    }

    static WalkPath readWalkPathResult(PathBinaryReader reader) {
        if (reader.isBinaryReader()) {
            return new WalkPath(PathSearchStatus.NOT_READY, -1.0F, 0, CollectionsKt.emptyList(), CollectionsKt.emptyList());
        }
        PathSearchStatus status = PathSearchStatus.Companion.computePathSearchStatus(reader.getBinaryReaderSafe());
        if (status.isEnabled()) {
            return new WalkPath(status, -1.0F, 0, CollectionsKt.emptyList(), CollectionsKt.emptyList());
        }
        return new WalkPath(
            status,
            reader.getBinaryReader(),
            reader.getBinaryReaderNow(),
            PathPoint.COMPANION.resolveItems(reader),
            PathPoint.COMPANION.resolveItems(reader),
            ParkourJump.COMPANION.readList(reader),
            readFloatList(reader)
        );
    }

    static List<Float> readFloatList(PathBinaryReader reader) {
        int count = reader.getBinaryReaderNow();
        List<Float> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(reader.getBinaryReader());
        }
        return list;
    }

    static void applyLookTarget(LittleEndianByteWriter writer, MouseGcdGrid grid) {
        Rotation rotation = grid != null ? grid.getOriginRotation() : null;
        if (rotation == null) {
            rotation = new Rotation(0.0F, 0.0F);
        }
        writer.resolveTarget(rotation);
        writer.resolveDistance(grid != null ? grid.getDegreesPerStep() : 0.0);
    }
}
