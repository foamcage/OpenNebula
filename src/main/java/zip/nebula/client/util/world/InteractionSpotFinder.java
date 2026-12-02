package zip.nebula.client.util.world;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class InteractionSpotFinder {
    public static final InteractionSpotFinder INSTANCE = new InteractionSpotFinder();
    public static final List SEARCH_RADII;
    public static final List SEARCH_YAW_OFFSETS;

    static {
        Double[] radii = new Double[]{2.0, 1.5, 2.5, 3.0};
        SEARCH_RADII = CollectionsKt.listOf(radii);
        Float[] yawOffsets = new Float[]{0.0F, 30.0F, -30.0F, 60.0F, -60.0F, 90.0F, -90.0F, 135.0F, -135.0F, 180.0F};
        SEARCH_YAW_OFFSETS = CollectionsKt.listOf(yawOffsets);
    }

    public final Vec3 findFirstSpot(Vec3 center, Vec3 targetEyeTarget, float baseYaw) {
        return (Vec3) SequencesKt.firstOrNull(this.findCandidateSpots(center, targetEyeTarget, baseYaw));
    }

    public static Vec3 findFirstSpotDefault(
            InteractionSpotFinder finder,
            Vec3 center,
            Vec3 targetEyeTarget,
            float baseYaw,
            int mask,
            Object marker
    ) {
        float resolvedYaw = (mask & 4) != 0 ? 0.0F : baseYaw;
        return finder.findFirstSpot(center, targetEyeTarget, resolvedYaw);
    }

    public final Sequence findCandidateSpots(Vec3 center, Vec3 targetPos, float baseYaw) {
        Sequence ringPoints = SequencesKt.flatMap(
                CollectionsKt.asSequence(SEARCH_RADII),
                (Function1) radius -> generateRingCandidates(center, baseYaw, KotlinReflectBridge.unboxDouble(radius))
        );
        Sequence snappedPoints = SequencesKt.mapNotNull(
                ringPoints,
                (Function1) point -> snapToStandableFloor((Vec3) point)
        );
        return SequencesKt.filter(
                snappedPoints,
                (Function1) candidate -> hasEyeLineOfSight(targetPos, (Vec3) candidate)
        );
    }

    public static Sequence findCandidateSpotsDefault(
            InteractionSpotFinder finder,
            Vec3 center,
            Vec3 targetPos,
            float baseYaw,
            int mask,
            Object marker
    ) {
        float resolvedYaw = (mask & 4) != 0 ? 0.0F : baseYaw;
        return finder.findCandidateSpots(center, targetPos, resolvedYaw);
    }

    public static final Vec3 offsetPointByAngle(Vec3 origin, float baseYaw, double radius, float yawOffset) {
        return origin.add(Vec3.directionFromRotation(0.0F, baseYaw + yawOffset).scale(radius));
    }

    public static final Sequence generateRingCandidates(Vec3 origin, float baseYaw, double radius) {
        return SequencesKt.map(
                CollectionsKt.asSequence(SEARCH_YAW_OFFSETS),
                (Function1) offset -> offsetPointByAngle(origin, baseYaw, radius, KotlinReflectBridge.unboxFloat(offset))
        );
    }

    public static final Vec3 snapToStandableFloor(Vec3 point) {
        return PathGeometryHelper.findGroundBelowDefault(
                PathGeometryHelper.INSTANCE,
                point.add(0.0, 1.0, 0.0),
                0,
                2,
                null
        );
    }

    public static final boolean hasEyeLineOfSight(Vec3 targetPos, Vec3 standPos) {
        Vec3 eyeOrigin = standPos.add(0.0, MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        HitResult hitResult = RaycastUtil.raycastBlockDefault(
                RaycastUtil.INSTANCE,
                eyeOrigin,
                targetPos,
                false,
                false,
                false,
                false,
                null,
                124,
                null
        );
        return hitResult.getType() == HitResult.Type.MISS;
    }
}
