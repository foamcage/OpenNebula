package zip.nebula.client.feature.rift.bacte.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.GroupingKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.rift.BacteMacroFeature;
import zip.nebula.client.feature.rift.bacte.BacteArenaOrbitController;
import zip.nebula.client.feature.rift.bacte.BacteEntityPositionUtil;
import zip.nebula.client.feature.rift.bacte.BacteFightTracker;
import zip.nebula.client.feature.rift.bacte.BacteGlobowlStriker;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteSlimeAvoidance;
import zip.nebula.client.feature.rift.bacte.BacteTuningConfig;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.ServerPositionTracker;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BacteGlobowlScorer {

    private BacteGlobowlScorer() {
    }

    public static BacteFightTracker.MinionSlime findMinionByEntity(Slime slime) {
        for (Object item : BacteFightTracker.INSTANCE.getMinionSlimes()) {
            BacteFightTracker.MinionSlime minion = (BacteFightTracker.MinionSlime) item;
            if (minion.getEntity() == slime) {
                return minion;
            }
        }
        return null;
    }

    public static BacteFightTracker.MinionSlime findMinionById(int entityId) {
        for (Object item : BacteFightTracker.INSTANCE.getMinionSlimes()) {
            BacteFightTracker.MinionSlime minion = (BacteFightTracker.MinionSlime) item;
            if (minion.getEntity().getId() == entityId) {
                return minion;
            }
        }
        return null;
    }

    public static boolean isAssignmentValid(BacteGlobowlStriker.ActiveStrikeAssignment assignment) {
        if (!assignment.getSlime().isAlive() || !assignment.getTentacleTarget().getEntity().isAlive()) {
            return false;
        }
        BacteFightTracker.MinionSlime minion = findMinionByEntity(assignment.getSlime());
        return minion != null && !minion.isLaunched();
    }

    public static boolean isSlimeDamaged(Slime slime) {
        BacteFightTracker.MinionSlime minion = findMinionByEntity(slime);
        return minion != null && minion.isDamaged();
    }

    public static boolean isNearbyMinionCountLow(Entity player) {
        int nearbyCount = 0;
        for (Object item : BacteFightTracker.INSTANCE.getMinionSlimes()) {
            BacteFightTracker.MinionSlime minion = (BacteFightTracker.MinionSlime) item;
            if (!minion.isLaunched() && (double) minion.getEntity().distanceTo(player) < 6.0) {
                nearbyCount++;
            }
        }
        return nearbyCount <= 2;
    }

    public static boolean canOneHitKillOrLaunch(int health) {
        Integer damagePerHit = BacteGlobowlStriker.count;
        return damagePerHit == null || health <= damagePerHit.intValue();
    }

    public static double getEffectiveStrikeReach() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double baseReach = player != null ? player.entityInteractionRange() : 3.0;
        return baseReach - BacteTuningConfig.INSTANCE.getInternalNestedState().getAlternateDistance();
    }

    public static Vec3 computeTargetDirection(Slime slime, BacteGlobowlStriker.TentacleTarget target) {
        Vec3 slimePos = BacteEntityPositionUtil.resolvePosition(slime);
        Vec3 targetPos = target.getPosition();
        Vec3 delta = new Vec3(targetPos.x - slimePos.x, 0.0, targetPos.z - slimePos.z);
        return delta.lengthSqr() > 1.0E-6 ? delta.normalize() : null;
    }

    public static float computeAllowedYawTolerance(Slime slime, BacteGlobowlStriker.TentacleTarget target) {
        Vec3 slimePos = BacteEntityPositionUtil.resolvePosition(slime);
        Vec3 targetPos = target.getPosition();
        double distance = Math.hypot(targetPos.x - slimePos.x, targetPos.z - slimePos.z);
        double combinedHalfWidth = target.getTentacleTarget() + (double) slime.getBbWidth() / 2.0;
        double cappedWidth = target.getEntity() == BacteFightTracker.INSTANCE.getBossEntity()
            ? Math.min(combinedHalfWidth, 2.0)
            : combinedHalfWidth;
        return RangesKt.coerceIn((float) Math.toDegrees(Math.atan((cappedWidth * 0.7) / distance)), 1.0F, 6.0F);
    }

    public static Vec3 resolveCueStandPosition(Slime slime, BacteGlobowlStriker.TentacleTarget target) {
        Vec3 direction = computeTargetDirection(slime, target);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (direction == null || player == null) {
            return null;
        }
        Vec3 slimePos = BacteEntityPositionUtil.resolvePosition(slime);
        double minStandDist = BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(slime) + 0.5;
        double maxStandDist = Math.max(
            minStandDist,
            Math.min(minStandDist + 0.6, (double) slime.getBbWidth() / 2.0 + getEffectiveStrikeReach() - 0.2)
        );
        double projected = (slimePos.x - player.getX()) * direction.x + (slimePos.z - player.getZ()) * direction.z;
        double standDist = RangesKt.coerceIn(projected, minStandDist, maxStandDist);
        Vec3 directCue = new Vec3(slimePos.x - direction.x * standDist, 68.0, slimePos.z - direction.z * standDist);
        return selectBestOffsetCuePosition(slime, target, slimePos, direction, minStandDist, directCue);
    }

    private static Vec3 selectBestOffsetCuePosition(
        Slime slime,
        BacteGlobowlStriker.TentacleTarget target,
        Vec3 slimePos,
        Vec3 direction,
        double minStandDist,
        Vec3 directCue
    ) {
        double reverseAngle = Math.atan2(-direction.z, -direction.x);
        double maxAngleOffset = (double) computeAllowedYawTolerance(slime, target) + 12.0;
        Slime activeSlime = BacteGlobowlStriker.activeStrikeAssignment != null
            ? BacteGlobowlStriker.activeStrikeAssignment.getSlime()
            : null;
        Double previousOffset = slime == activeSlime ? BacteGlobowlStriker.factor : null;
        Vec3 bestCue = null;
        double bestOffset = 0.0;
        double bestCost = Double.MAX_VALUE;
        for (Object rawOffset : CollectionsKt.plus(CollectionsKt.listOf(Double.valueOf(0.0)), BacteGlobowlStriker.ITEMS)) {
            double offsetDeg = ((Number) rawOffset).doubleValue();
            if (Math.abs(offsetDeg) > maxAngleOffset) {
                continue;
            }
            Vec3 candidate = offsetDeg == 0.0
                ? directCue
                : new Vec3(
                    slimePos.x + Math.cos(reverseAngle + Math.toRadians(offsetDeg)) * minStandDist,
                    68.0,
                    slimePos.z + Math.sin(reverseAngle + Math.toRadians(offsetDeg)) * minStandDist
                );
            if (!BacteArenaOrbitController.INSTANCE.canPosition(candidate)) {
                continue;
            }
            double hysteresisBonus = Intrinsics.areEqual(offsetDeg, previousOffset) ? 0.5 : 0.0;
            double cost = BacteSlimeAvoidance.INSTANCE.resolvePositionNow(candidate) + Math.abs(offsetDeg) * 0.1 - hysteresisBonus;
            if (cost < bestCost) {
                bestCue = candidate;
                bestOffset = offsetDeg;
                bestCost = cost;
            }
        }
        if (slime == activeSlime && bestCue != null) {
            BacteGlobowlStriker.factor = bestOffset;
        }
        return bestCue != null ? bestCue : directCue;
    }

    public static Double scoreSlimeStrike(Slime slime, BacteGlobowlStriker.TentacleTarget target) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        Vec3 slimePos = BacteEntityPositionUtil.resolvePosition(slime);
        Vec3 targetPos = target.getPosition();
        double targetDistance = Math.hypot(targetPos.x - slimePos.x, targetPos.z - slimePos.z);
        if (targetDistance < 1.5 || targetDistance > 32.0) {
            return null;
        }
        Vec3 cuePos = resolveCueStandPosition(slime, target);
        if (cuePos == null || !BacteArenaOrbitController.INSTANCE.canPosition(cuePos)) {
            return null;
        }
        double playerDist = Math.hypot(player.getX() - slimePos.x, player.getZ() - slimePos.z);
        if (isCloserToAnotherPlayer(slimePos, playerDist)) {
            return null;
        }
        double walkCost = BacteSlimeAvoidance.INSTANCE.resolvePositionNow(cuePos);
        double rawCost = walkCost + 0.3 * targetDistance + countCrowdingMinions(slime, cuePos);
        return isSlimeDamaged(slime) ? rawCost * 0.6 : rawCost;
    }

    private static boolean isCloserToAnotherPlayer(Vec3 slimePos, double selfDist) {
        for (Object item : BacteFightTracker.INSTANCE.getNearbyPlayers()) {
            RemotePlayer other = (RemotePlayer) item;
            if (Math.hypot(other.getX() - slimePos.x, other.getZ() - slimePos.z) < selfDist - 1.5) {
                return true;
            }
        }
        return false;
    }

    private static double countCrowdingMinions(Slime ignoredSlime, Vec3 cuePos) {
        int count = 0;
        for (Object item : BacteFightTracker.INSTANCE.getMinionSlimes()) {
            BacteFightTracker.MinionSlime minion = (BacteFightTracker.MinionSlime) item;
            if (minion.getEntity() == ignoredSlime || minion.isLaunched()) {
                continue;
            }
            double dist = Math.hypot(minion.getEntity().getX() - cuePos.x, minion.getEntity().getZ() - cuePos.z);
            if (dist < BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(minion.getEntity())) {
                count++;
            }
        }
        return (double) count;
    }

    public static Float findClearStrikeYaw(
        Vec3 eyePos,
        float idealYaw,
        float pitch,
        float maxOffset,
        AABB slimeBox,
        double reach,
        Slime slime
    ) {
        Function1 canHitAtYaw = number -> BacteGlobowlStriker.canPosition(
            idealYaw, maxOffset, eyePos, pitch, slimeBox, reach, slime, KotlinReflectBridge.unboxFloat(number)
        );
        Float fallbackYaw = null;
        for (float offset = 0.0F; offset <= maxOffset; offset += 0.25F) {
            List testYaws = offset == 0.0F
                ? CollectionsKt.listOf(Float.valueOf(idealYaw))
                : CollectionsKt.listOf(new Float[] { idealYaw + offset, idealYaw - offset });
            for (Object rawYaw : testYaws) {
                float yaw = ((Number) rawYaw).floatValue();
                if ((Boolean) canHitAtYaw.invoke(yaw)) {
                    if ((Boolean) canHitAtYaw.invoke(yaw - 1.0F) && (Boolean) canHitAtYaw.invoke(yaw + 1.0F)) {
                        return yaw;
                    }
                    if (fallbackYaw == null) {
                        fallbackYaw = yaw;
                    }
                }
            }
        }
        return fallbackYaw;
    }

    public static boolean clipsUnobstructed(Vec3 eyePos, Rotation rotation, AABB bounds, double reach, Entity targetEntity) {
        Vec3 hitVec = (Vec3) bounds.clip(eyePos, eyePos.add(rotation.getPosition().scale(reach))).orElse(null);
        if (hitVec == null) {
            return false;
        }
        return targetEntity == null || AimPointSampler.findObstructingEntityDefault(eyePos, hitVec, targetEntity, null, 8, null) == null;
    }

    public static boolean isCrosshairReadyToHit(
        BacteGlobowlStriker striker,
        LocalPlayer player,
        Slime slime,
        AABB bounds,
        double reach,
        Function1 yawPredicate
    ) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof EntityHitResult entityHit) || entityHit.getEntity() != slime) {
            return false;
        }
        Rotation serverRotation = Rotation.COMPANION.resolveRotation(player);
        if (!(Boolean) yawPredicate.invoke(serverRotation.getYaw())) {
            return false;
        }
        Vec3 serverEye = ServerPositionTracker.INSTANCE.getEffectivePosition(player).add(0.0, (double) player.getEyeHeight(), 0.0);
        return BacteGlobowlStriker.canBacteGlobowlStriker(striker, serverEye, serverRotation, bounds, reach, null, 16, null);
    }

    public static void verifyPendingStrikeOutcome(long tick) {
        BacteGlobowlStriker.GlobowlStrikeRecord record = BacteGlobowlStriker.globowlStrikeRecord;
        if (record == null) {
            return;
        }
        BacteFightTracker.MinionSlime minion = findMinionById(record.getCounter());
        double movedDist = minion != null
            ? BacteEntityPositionUtil.resolvePosition(minion.getEntity()).distanceTo(record.getTargetPosition())
            : 0.0;
        if (minion == null || !MobHeadTextureUtil.matchesEntityAlt(minion.getEntity()) || minion.isLaunched() || movedDist > 4.0) {
            BacteGlobowlStriker.globowlStrikeRecord = null;
            BacteTuningConfig.INSTANCE.processGlobowlStrikePrimary();
            String suffix = record.isActive() ? "" : ", from a hit that wasn't lined up";
            NebulaChatLogger.logText(
                BacteMacroFeature.INSTANCE.getMacroName(),
                "Globowl #" + record.getCounter() + " launched toward " + record.getLabel() + suffix
            );
            return;
        }
        Long lastHitTick = BacteFightTracker.INSTANCE.getLastHitTick(record.getCounter());
        if (lastHitTick != null && lastHitTick >= record.getLastTimestamp() && minion.getHealth() < record.getActiveCounter()) {
            handleLandedDamageHit(record, minion, tick);
        } else if (tick - record.getLastTimestamp() >= 12L) {
            BacteGlobowlStriker.globowlStrikeRecord = null;
            BacteTuningConfig.INSTANCE.processGlobowlStrike();
            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Strike on #" + record.getCounter() + " didn't land");
        }
    }

    private static void handleLandedDamageHit(
        BacteGlobowlStriker.GlobowlStrikeRecord record,
        BacteFightTracker.MinionSlime minion,
        long tick
    ) {
        BacteGlobowlStriker.globowlStrikeRecord = null;
        BacteTuningConfig.INSTANCE.processGlobowlStrikePrimary();
        BacteGlobowlStriker.ActiveStrikeAssignment active = BacteGlobowlStriker.activeStrikeAssignment;
        if (active != null && active.getSlime() != null && record.getCounter() == active.getSlime().getId()) {
            BacteGlobowlStriker.primaryLastTimestamp = tick;
            BacteGlobowlStriker.timestamp = null;
        }
        int dealt = record.getActiveCounter() - minion.getHealth();
        if (BacteGlobowlStriker.count == null || BacteGlobowlStriker.count != dealt) {
            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "A hit deals " + dealt + " to a Globowl");
        }
        BacteGlobowlStriker.count = dealt;
    }

    public static boolean shouldGiveUpOnAssignment(BacteGlobowlStriker.ActiveStrikeAssignment assignment, long tick) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        double checkRange = getEffectiveStrikeReach() + 1.0;
        boolean inReach = assignment.getSlime().getBoundingBox().distanceToSqr(player.getEyePosition()) <= checkRange * checkRange;
        if (!inReach) {
            BacteGlobowlStriker.timestamp = null;
        } else if (BacteGlobowlStriker.timestamp == null) {
            BacteGlobowlStriker.timestamp = tick;
        }
        long ticksInReach = BacteGlobowlStriker.timestamp != null ? tick - BacteGlobowlStriker.timestamp : 0L;
        long ticksSincePick = tick - BacteGlobowlStriker.primaryLastTimestamp;
        if (ticksInReach < 40L && ticksSincePick < 160L) {
            return false;
        }
        BacteGlobowlStriker.cacheMap.put(assignment.getSlime().getId(), tick + 100L);
        String reason = ticksInReach >= 40L
            ? "no hit landed in " + ticksInReach + "t within reach"
            : "no hit in " + ticksSincePick + "t since it was picked";
        NebulaChatLogger.logText(
            BacteMacroFeature.INSTANCE.getMacroName(),
            "Giving up on Globowl #" + assignment.getSlime().getId() + ": " + reason + ", picking another"
        );
        return true;
    }

    public static BacteGlobowlStriker.ActiveStrikeAssignment findCheapestAssignment(List targets, long tick) {
        Sequence candidateSeq = SequencesKt.flatMap(
            SequencesKt.filter(
                CollectionsKt.asSequence(BacteFightTracker.INSTANCE.getMinionSlimes()),
                minion -> BacteGlobowlStriker.canBacteFightState((BacteFightTracker.MinionSlime) minion)
            ),
            minion -> BacteGlobowlStriker.collectSequence(targets, tick, (BacteFightTracker.MinionSlime) minion)
        );
        Iterator it = candidateSeq.iterator();
        BacteGlobowlStriker.ActiveStrikeAssignment best = null;
        while (it.hasNext()) {
            BacteGlobowlStriker.ActiveStrikeAssignment candidate = (BacteGlobowlStriker.ActiveStrikeAssignment) it.next();
            if (best == null || candidate.getThreshold() < best.getThreshold()) {
                best = candidate;
            }
        }
        return best;
    }

    public static String formatDropReason(
        BacteGlobowlStriker.ActiveStrikeAssignment previous,
        BacteGlobowlStriker.ActiveStrikeAssignment stillValid,
        Double refreshedScore,
        BacteGlobowlStriker.ActiveStrikeAssignment retained,
        BacteGlobowlStriker.ActiveStrikeAssignment chosen
    ) {
        BacteFightTracker.MinionSlime minion = findMinionByEntity(previous.getSlime());
        if (minion == null || !previous.getSlime().isAlive()) {
            return "gone";
        }
        if (minion.isLaunched()) {
            return "flying";
        }
        if (BacteGlobowlStriker.cacheMap.containsKey(previous.getSlime().getId())) {
            return "given up on";
        }
        if (stillValid == null) {
            return previous.getTentacleTarget().getLabel() + " gone";
        }
        if (refreshedScore == null) {
            return describeRejectionReason(previous.getSlime(), previous.getTentacleTarget()) + " for 20 ticks";
        }
        if (chosen != null && retained != null) {
            double chosenCost = NebulaRuntime.computeDistance(chosen.getThreshold(), 1);
            double prevCost = NebulaRuntime.computeDistance(retained.getThreshold(), 1);
            return "#" + chosen.getSlime().getId() + " costs " + chosenCost + ", it " + prevCost;
        }
        return "no longer worth it";
    }

    public static String describeRejectionReason(Slime slime, BacteGlobowlStriker.TentacleTarget target) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return "no player";
        }
        Vec3 slimePos = BacteEntityPositionUtil.resolvePosition(slime);
        Vec3 targetPos = target.getPosition();
        double distance = Math.hypot(targetPos.x - slimePos.x, targetPos.z - slimePos.z);
        if (distance < 1.5) {
            return "too close to " + target.getLabel();
        }
        if (distance > 32.0) {
            return "too far from " + target.getLabel();
        }
        Vec3 cuePos = resolveCueStandPosition(slime, target);
        if (cuePos == null) {
            return "no line";
        }
        if (!BacteArenaOrbitController.INSTANCE.canPosition(cuePos)) {
            return "cue not allowed";
        }
        double playerDist = Math.hypot(player.getX() - slimePos.x, player.getZ() - slimePos.z);
        return isCloserToAnotherPlayer(slimePos, playerDist) ? "another player's" : "costs too much";
    }

    public static void logNoGlobowlSummary(List targets, long tick) {
        if (tick - BacteGlobowlStriker.activeLastTimestamp < 40L) {
            return;
        }
        Iterable minions = BacteFightTracker.INSTANCE.getMinionSlimes();
        Collection reasons = new ArrayList(CollectionsKt.collectionSizeOrDefault(minions, 10));
        for (Object item : minions) {
            BacteFightTracker.MinionSlime minion = (BacteFightTracker.MinionSlime) item;
            reasons.add(classifyMinionReason(minion, targets));
        }
        List reasonList = (List) reasons;
        String summary = reasonList.isEmpty()
            ? "no Globowls"
            : KotlinStringUtils.joinToString(
                GroupingKt.eachCount(new BacteGlobowlStriker.GlobowlClusterGrouping(reasonList)).entrySet(),
                ", ",
                entry -> BacteGlobowlStriker.formatCharSequence((Entry) entry)
            );
        if (!Objects.equals(summary, BacteGlobowlStriker.label)) {
            BacteGlobowlStriker.label = summary;
            BacteGlobowlStriker.activeLastTimestamp = tick;
            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "No Globowl to strike: " + summary);
        }
    }

    private static String classifyMinionReason(BacteFightTracker.MinionSlime minion, List targets) {
        if (minion.isLaunched()) {
            return "flying";
        }
        if (BacteGlobowlStriker.cacheMap.containsKey(minion.getEntity().getId())) {
            return "given up on";
        }
        Iterator it = targets.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        String shortest = describeRejectionReason(minion.getEntity(), (BacteGlobowlStriker.TentacleTarget) it.next());
        while (it.hasNext()) {
            String candidate = describeRejectionReason(minion.getEntity(), (BacteGlobowlStriker.TentacleTarget) it.next());
            if (candidate.length() < shortest.length()) {
                shortest = candidate;
            }
        }
        return shortest;
    }
}
