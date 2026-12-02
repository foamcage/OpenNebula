package zip.nebula.client.feature.carnival;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class CatchAFishTrajectoryHelper {
    private CatchAFishTrajectoryHelper() {
    }

    public static CatchAFishGame.ArcImpact simulateHookArc(double pitchDeg, double targetHorizontalDist, List<Vec3> pathPoints) {
        double pitchRad = Math.toRadians(pitchDeg);
        double horizVel = 1.5 * Math.cos(pitchRad);
        double vertVel = -1.5 * Math.sin(pitchRad);
        double horizPos = 0.0;
        double vertPos = 0.0;

        for (int tick = 0; tick < 60; tick++) {
            if (horizPos + horizVel >= targetHorizontalDist) {
                double fraction = (targetHorizontalDist - horizPos) / horizVel;
                double finalY = vertPos + vertVel * fraction;
                if (pathPoints != null) {
                    pathPoints.add(new Vec3(targetHorizontalDist, finalY, 0.0));
                }
                return new CatchAFishGame.ArcImpact(finalY, tick + fraction);
            }
            horizPos += horizVel;
            vertPos += vertVel;
            if (pathPoints != null) {
                pathPoints.add(new Vec3(horizPos, vertPos, 0.0));
            }
            vertVel = (vertVel - 0.04) * 0.92;
            horizVel *= 0.92;
        }
        return null;
    }

    public static boolean hasClearArcPath(CatchAFishGame.CastTrajectory trajectory, Vec3 targetPos) {
        List<Vec3> arcPoints = new ArrayList<>();
        if (simulateHookArc(trajectory.getAimRotation().getPitch(), trajectory.getHorizontalDistance(), arcPoints) == null) {
            return false;
        }
        Vec3 origin = trajectory.getLaunchOrigin();
        double dirX = (targetPos.x - origin.x) / trajectory.getHorizontalDistance();
        double dirZ = (targetPos.z - origin.z) / trajectory.getHorizontalDistance();
        Vec3 segmentStart = origin;

        for (Vec3 point : arcPoints) {
            Vec3 segmentEnd = new Vec3(origin.x + dirX * point.x, origin.y + point.y, origin.z + dirZ * point.x);
            ClipContext clip = new ClipContext(segmentStart, segmentEnd, Block.COLLIDER, Fluid.NONE, MinecraftAccessor.getPlayer());
            if (MinecraftAccessor.getLevel().clip(clip).getType() != HitResult.Type.MISS) {
                return false;
            }
            segmentStart = segmentEnd;
        }
        return true;
    }

    public static CatchAFishGame.CastTrajectory solveCastTrajectory(Vec3 eyePos, Vec3 targetPos) {
        float yaw = Rotation.COMPANION.resolveRotationSecondary(targetPos, eyePos).getYaw();
        Vec3 launchOrigin = eyePos;
        for (int i = 0; i < 2; i++) {
            double yawRad = Math.toRadians(yaw);
            launchOrigin = new Vec3(eyePos.x - Math.cos(yawRad) * 0.16, eyePos.y - 0.1, eyePos.z - Math.sin(yawRad) * 0.16);
            yaw = Rotation.COMPANION.resolveRotationSecondary(targetPos, launchOrigin).getYaw();
        }

        double horizDist = Math.hypot(targetPos.x - launchOrigin.x, targetPos.z - launchOrigin.z);
        double deltaY = targetPos.y - launchOrigin.y;
        double lowPitch = 89.0;
        double highPitch = -45.0;

        CatchAFishGame.ArcImpact maxArc = simulateHookArc(highPitch, horizDist, null);
        if (maxArc == null || maxArc.getEndHeight() < deltaY) {
            return null;
        }

        for (int step = 0; step < 24; step++) {
            double midPitch = (lowPitch + highPitch) / 2.0;
            CatchAFishGame.ArcImpact midArc = simulateHookArc(midPitch, horizDist, null);
            if (midArc != null && midArc.getEndHeight() >= deltaY) {
                highPitch = midPitch;
            } else {
                lowPitch = midPitch;
            }
        }

        CatchAFishGame.ArcImpact solvedArc = simulateHookArc(highPitch, horizDist, null);
        if (solvedArc == null) {
            return null;
        }
        return new CatchAFishGame.CastTrajectory(
            new Rotation(yaw, (float) highPitch), solvedArc.getFlightTicks(), launchOrigin, horizDist
        );
    }

    public static CatchAFishGame.FishAimSolution evaluateFishTarget(
        ArmorStand armorStand,
        CatchAFishGame.FishTier fishTier,
        CatchAFishGame.FishMotionTracker tracker
    ) {
        if (tracker == null || !tracker.hasEnoughSamples()) {
            return null;
        }

        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        long elapsedMs = KotlinStdlib.durationInWholeMillis(KotlinStdlib.valueTimeMarkElapsedNow(tracker.getLastSampleMark()));
        double leadTicks = (elapsedMs + ServerPingTracker.INSTANCE.getDistancePrimary()) / 50.0;
        Vec3 interceptPos = tracker.predictPosition(leadTicks).add(0.0, 1.5, 0.0);
        CatchAFishGame.CastTrajectory trajectory = solveCastTrajectory(eyePos, interceptPos);
        if (trajectory == null) {
            return null;
        }

        for (int iter = 0; iter < 3; iter++) {
            interceptPos = tracker.predictPosition(leadTicks + trajectory.getFlightTicks()).add(0.0, 1.5, 0.0);
            trajectory = solveCastTrajectory(eyePos, interceptPos);
            if (trajectory == null) {
                return null;
            }
        }

        BlockPos waterPos = BlockPos.containing(interceptPos.x, armorStand.getY(), interceptPos.z);
        if (MinecraftAccessor.getLevel().getFluidState(waterPos).isEmpty() || !hasClearArcPath(trajectory, interceptPos)) {
            return null;
        }

        double totalTicks = leadTicks + trajectory.getFlightTicks();
        double distanceDecay = RangesKt.coerceIn(1.08 - 0.02 * totalTicks, 0.2, 0.97);
        double cycleSeconds = (totalTicks * 50.0 + fishTier.getReelDurationMs()) / 1000.0;
        double score = fishTier.getPoints() * distanceDecay / cycleSeconds;
        return new CatchAFishGame.FishAimSolution(
            armorStand,
            trajectory.getAimRotation(),
            trajectory.getFlightTicks(),
            interceptPos,
            trajectory.getHorizontalDistance(),
            score
        );
    }

    public static Map<ArmorStand, CatchAFishGame.FishTier> scanFishEntities() {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double radius = 20.0;
        AABB bounds = new AABB(
            playerPos.x - radius - 1.0, playerPos.y - radius - 1.0, playerPos.z - radius - 1.0,
            playerPos.x + radius + 1.0, playerPos.y + radius + 1.0, playerPos.z + radius + 1.0
        );
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(
                SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), CatchAFishGame.ArmorStandFilter.INSTANCE),
                new CatchAFishGame.WithinRadiusPredicate(playerPos, radius)
            ),
            (Function1) stand -> CatchAFishGame.isValidFishStand((ArmorStand) stand)
        );

        Map<ArmorStand, CatchAFishGame.FishTier> result = new LinkedHashMap<>();
        for (Object item : KotlinResultUtils.iterable(filtered)) {
            ArmorStand stand = (ArmorStand) item;
            String label = MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null);
            result.put(stand, resolveFishTier(label));
        }
        return result;
    }

    private static CatchAFishGame.FishTier resolveFishTier(String textureLabel) {
        for (Object entry : CatchAFishGame.FishTier.getEntries()) {
            CatchAFishGame.FishTier tier = (CatchAFishGame.FishTier) entry;
            if (textureLabel.startsWith(tier.getTexturePrefix())) {
                return tier;
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    public static ArmorStand findHookedFishStand(FishingHook fishingHook) {
        if (fishingHook.getHookedIn() instanceof ArmorStand directStand) {
            return directStand;
        }
        AABB bounds = fishingHook.getBoundingBox().inflate(0.5, 2.5, 0.5);
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), CatchAFishGame.HookedStandFilter.INSTANCE),
            (Function1) stand -> CatchAFishGame.hasReelBarName((ArmorStand) stand)
        );
        Iterator iterator = filtered.iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        Vec3 hookPos = fishingHook.position();
        ArmorStand closest = (ArmorStand) iterator.next();
        double closestDist = WorldUtils.horizontalDistance(closest.position(), hookPos);
        while (iterator.hasNext()) {
            ArmorStand candidate = (ArmorStand) iterator.next();
            double dist = WorldUtils.horizontalDistance(candidate.position(), hookPos);
            if (Double.compare(closestDist, dist) > 0) {
                closest = candidate;
                closestDist = dist;
            }
        }
        return closest;
    }
}
