package zip.nebula.client.feature.slayer.inferno;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.slayer.BlazeSlayerInfernoSkipper;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.world.WorldUtils;

public final class InfernoSkipTrajectoryEvaluator {

    private InfernoSkipTrajectoryEvaluator() {
    }

    public record SkipSpots(Vec3 killPoint, Vec3 standSpot) {
    }

    public static final class SkipMutableState {

        public Vec3 vec;
        public Vec3 vecPrimary;
        public Vec3 vecSecondary;
        public Blaze blaze;
        public Blaze blazePrimary;
        public long timestamp = -1L;
        public EntityAim entityAim;
        public long timestampPrimary = -1L;
        public long timestampSecondary = -1L;
        public long timestampFallback = -1L;
        public long timestampExtra = -1L;
        public long timestampAux = -1L;
        public boolean enabled;
        public long timestampNext = -1L;
        public int count;
        public boolean enabledPrimary;

        public SkipMutableState(Vec3 vec, Vec3 vecPrimary, Vec3 vecSecondary) {
            this.vec = vec;
            this.vecPrimary = vecPrimary;
            this.vecSecondary = vecSecondary;
        }
    }

    public record VecHolder(
        double distance,
        Set<Blaze> itemSet,
        Set<Integer> itemSetPrimary,
        SkipMutableState state
    ) {

        public VecHolder(Vec3 vec, double distance, Vec3 vecPrimary, Vec3 vecSecondary) {
            this(distance, new LinkedHashSet<>(), new LinkedHashSet<>(), new SkipMutableState(vec, vecPrimary, vecSecondary));
        }

        public Vec3 getVec() {
            return this.state.vec;
        }

        public void setVec(Vec3 vec) {
            this.state.vec = vec;
        }

        public double getDistance() {
            return this.distance;
        }

        public Vec3 getVecPrimary() {
            return this.state.vecPrimary;
        }

        public void setVecPrimary(Vec3 vecPrimary) {
            this.state.vecPrimary = vecPrimary;
        }

        public Vec3 getVecSecondary() {
            return this.state.vecSecondary;
        }

        public void setVecSecondary(Vec3 vecSecondary) {
            this.state.vecSecondary = vecSecondary;
        }

        public Set<Blaze> getItemSet() {
            return this.itemSet;
        }

        public Blaze getBlaze() {
            return this.state.blaze;
        }

        public void setBlaze(Blaze blaze) {
            this.state.blaze = blaze;
        }

        public Blaze getBlazePrimary() {
            return this.state.blazePrimary;
        }

        public void setBlazePrimary(Blaze blazePrimary) {
            this.state.blazePrimary = blazePrimary;
        }

        public long getTimestamp() {
            return this.state.timestamp;
        }

        public void setTimestamp(long timestamp) {
            this.state.timestamp = timestamp;
        }

        public EntityAim getEntityAim() {
            return this.state.entityAim;
        }

        public void setEntityAim(EntityAim entityAim) {
            this.state.entityAim = entityAim;
        }

        public Set<Integer> getItemSetPrimary() {
            return this.itemSetPrimary;
        }

        public long getTimestampPrimary() {
            return this.state.timestampPrimary;
        }

        public void setTimestampPrimary(long timestampPrimary) {
            this.state.timestampPrimary = timestampPrimary;
        }

        public long getTimestampSecondary() {
            return this.state.timestampSecondary;
        }

        public void setTimestampSecondary(long timestampSecondary) {
            this.state.timestampSecondary = timestampSecondary;
        }

        public long getTimestampFallback() {
            return this.state.timestampFallback;
        }

        public void setTimestampFallback(long timestampFallback) {
            this.state.timestampFallback = timestampFallback;
        }

        public long getTimestampExtra() {
            return this.state.timestampExtra;
        }

        public void setTimestampExtra(long timestampExtra) {
            this.state.timestampExtra = timestampExtra;
        }

        public long getTimestampAux() {
            return this.state.timestampAux;
        }

        public void setTimestampAux(long timestampAux) {
            this.state.timestampAux = timestampAux;
        }

        public boolean isEnabled() {
            return this.state.enabled;
        }

        public void setEnabled(boolean enabled) {
            this.state.enabled = enabled;
        }

        public long getTimestampNext() {
            return this.state.timestampNext;
        }

        public void setTimestampNext(long timestampNext) {
            this.state.timestampNext = timestampNext;
        }

        public int getCount() {
            return this.state.count;
        }

        public void setCount(int count) {
            this.state.count = count;
        }

        public boolean isEnabledPrimary() {
            return this.state.enabledPrimary;
        }

        public void setEnabledPrimary(boolean enabledPrimary) {
            this.state.enabledPrimary = enabledPrimary;
        }
    }

    public static boolean isFirstSplit() {
        return InfernoBossController.INSTANCE.getSecondaryCount() == InfernoBossController.QuaziiKind.QUAZII;
    }

    public static InfernoBossController.QuaziiKind oppositeKind(InfernoBossController.QuaziiKind kind) {
        return kind == InfernoBossController.QuaziiKind.QUAZII
            ? InfernoBossController.QuaziiKind.TYPHOEUS
            : InfernoBossController.QuaziiKind.QUAZII;
    }

    public static Vec3 resolveKillTargetPoint(Function1<InfernoBossController.QuaziiKind, Vec3> posLookup) {
        InfernoBossController.QuaziiKind primaryKind = InfernoBossController.INSTANCE.getSecondaryCount();
        Vec3 primaryPos = posLookup.invoke(primaryKind);
        if (primaryPos == null) {
            return null;
        }
        if (!isFirstSplit()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 towardPlayer = new Vec3(player.getX() - primaryPos.x, 0.0, player.getZ() - primaryPos.z).normalize();
            return new Vec3(primaryPos.x, 0.0, primaryPos.z).add(towardPlayer.scale(1.0));
        }
        Vec3 otherPos = posLookup.invoke(oppositeKind(primaryKind));
        if (otherPos == null) {
            return null;
        }
        return new Vec3((primaryPos.x + otherPos.x) / 2.0, 0.0, (primaryPos.z + otherPos.z) / 2.0);
    }

    public static boolean areRequiredDemonsUnmounted() {
        List<InfernoBossController.QuaziiKind> required = isFirstSplit()
            ? InfernoBossController.QuaziiKind.getEntries()
            : CollectionsKt.listOf(InfernoBossController.INSTANCE.getSecondaryCount());
        for (InfernoBossController.QuaziiKind kind : required) {
            LivingEntity demon = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(kind);
            if (demon == null || demon.getVehicle() != null) {
                return false;
            }
        }
        return true;
    }

    public static SkipSpots findSafeKillAndStandSpots(Vec3 idealKill, double splitY) {
        double searchY = resolveBaseSearchY(splitY) + 1.0;
        List<Vec3> candidates = new ArrayList<>();
        candidates.add(idealKill);
        for (Double radius : BlazeSlayerInfernoSkipper.itemsPrimary) {
            appendRingPoints(candidates, idealKill, radius);
        }
        for (Vec3 raw : candidates) {
            Vec3 projected = projectToFloor(raw, searchY);
            if (projected == null || !isSpotSafe(projected)) {
                continue;
            }
            Vec3 standSpot = findSafeStandSpot(projected, splitY);
            if (standSpot != null) {
                return new SkipSpots(projected, standSpot);
            }
        }
        return null;
    }

    public static Vec3 findSafeStandSpot(Vec3 killSpot, double splitY) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 rawDir = new Vec3(player.getX() - killSpot.x, 0.0, player.getZ() - killSpot.z).normalize();
        Vec3 dir = rawDir.lengthSqr() > 0.0 ? rawDir : new Vec3(1.0, 0.0, 0.0);
        Vec3 preferred = killSpot.add(dir.scale(1.0));
        double searchY = resolveBaseSearchY(splitY) + 1.0;

        List<Vec3> ringPoints = new ArrayList<>();
        for (Double radius : BlazeSlayerInfernoSkipper.items) {
            appendRingPoints(ringPoints, killSpot, radius);
        }
        ringPoints.sort(Comparator.comparingDouble(pt -> WorldUtils.horizontalDistance(pt, preferred)));

        List<Vec3> ordered = new ArrayList<>(ringPoints.size() + 1);
        ordered.add(preferred);
        ordered.addAll(ringPoints);
        for (Vec3 candidate : ordered) {
            Vec3 projected = projectToFloor(candidate, searchY);
            if (projected != null && isSpotSafe(projected)) {
                return projected;
            }
        }
        return null;
    }

    private static double resolveBaseSearchY(double splitY) {
        return Math.abs(splitY) <= Double.MAX_VALUE ? splitY : MinecraftAccessor.getPlayer().getY();
    }

    private static void appendRingPoints(List<Vec3> target, Vec3 center, double radius) {
        for (int i = 0; i < 16; i++) {
            double rad = Math.toRadians((double) i * 360.0 / 16.0);
            target.add(center.add(Math.cos(rad) * radius, 0.0, Math.sin(rad) * radius));
        }
    }

    private static Vec3 projectToFloor(Vec3 point, double searchY) {
        Double floorY = InfernoMovementSimulator.INSTANCE.findStandableFloorY(point.x, point.z, searchY, 2.5);
        return floorY != null ? new Vec3(point.x, floorY, point.z) : null;
    }

    public static boolean isSpotSafe(Vec3 vec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        AABB bounds = player.getBoundingBox().move(vec.subtract(player.position()));
        double timestamp = (double) InfernoBossController.INSTANCE.getTimestamp();
        return !InfernoMovementSimulator.INSTANCE.isOverFluidEdge(bounds)
            && !InfernoHazardTracker.invokeWithDefaults(
                InfernoHazardTracker.INSTANCE, bounds, bounds, timestamp, timestamp + 100.0, null, 16, null
            );
    }

    public static List<Blaze> findEligibleBlazes(BlazeSlayerInfernoSkipper skipper, VecHolder holder) {
        AABB bounds = MinecraftAccessor.getPlayer().getBoundingBox().inflate(15.0);
        Sequence<?> entities = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        List<Blaze> result = new ArrayList<>();
        for (Object obj : KotlinResultUtils.iterable(entities)) {
            if (obj instanceof Blaze blaze && isEligibleBlaze(skipper, holder, blaze)) {
                result.add(blaze);
            }
        }
        return result;
    }

    public static boolean isEligibleBlaze(BlazeSlayerInfernoSkipper skipper, VecHolder holder, Blaze blaze) {
        if (holder.getItemSet().contains(blaze) || blaze.isInvisible() || MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze)) {
            return false;
        }
        double dist = distancePlayerToBlaze(blaze);
        return dist >= 4.0 && dist <= 15.0 && skipper.hasMinimumBlazeHp(blaze, 1000000.0);
    }

    public static Blaze selectBestBlaze(List<Blaze> candidates) {
        Blaze best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        for (Blaze blaze : candidates) {
            double score = scoreBlazeCandidate(blaze);
            if (best == null || Double.compare(bestScore, score) > 0) {
                best = blaze;
                bestScore = score;
            }
        }
        return best;
    }

    public static double scoreBlazeCandidate(Blaze blaze) {
        double dist = distancePlayerToBlaze(blaze);
        double motionPenalty = 10.0 * blaze.position().distanceTo(new Vec3(blaze.xo, blaze.yo, blaze.zo));
        double anglePenalty = (double) computeViewAngleDiff(blaze) / 30.0;
        double mobBlockPenalty = isPathObstructedByMob(blaze) ? 20.0 : 0.0;
        return dist + motionPenalty + anglePenalty + mobBlockPenalty;
    }

    public static boolean isPathObstructedByMob(Blaze blaze) {
        Vec3 eyePos = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
        Vec3 center = blaze.getBoundingBox().getCenter();
        AABB rayBounds = blaze.getBoundingBox().minmax(new AABB(eyePos, eyePos)).inflate(1.5);
        for (Object obj : KotlinResultUtils.iterable(MobHeadTextureUtil.resolveSequenceForBounds(rayBounds))) {
            if (!(obj instanceof Mob mob) || mob == blaze || MobHeadTextureUtil.matchesEntityPrimaryAlt(mob)) {
                continue;
            }
            AABB padded = mob.getBoundingBox().inflate(1.5);
            if (padded.intersects(blaze.getBoundingBox()) || padded.contains(eyePos) || padded.clip(eyePos, center).isPresent()) {
                return true;
            }
        }
        return false;
    }

    public static float computeViewAngleDiff(Blaze blaze) {
        Rotation playerRot = Rotation.COMPANION.resolveRotationAlt(MinecraftAccessor.getPlayer());
        Rotation targetRot = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION, blaze.getBoundingBox().getCenter(), null, 2, null
        );
        return playerRot.computeDistance(targetRot);
    }

    public static Double parseBlazeHp(Blaze blaze) {
        String nametag = BlazeDemonTracker.INSTANCE.resolveTextAlt(blaze);
        if (nametag == null) {
            return null;
        }
        MatchResult match = KotlinStringUtils.regexFind(BlazeSlayerInfernoSkipper.MATCH_PATTERN, nametag);
        if (match == null) {
            return null;
        }
        return parseCompactNumber(match.getGroupValues().get(1));
    }

    private static Double parseCompactNumber(String raw) {
        double scale = switch (StringsKt.last(raw)) {
            case 'B' -> 1.0E9;
            case 'M' -> 1000000.0;
            case 'k' -> 1000.0;
            default -> 1.0;
        };
        String numeric = StringsKt.trimEnd(raw, new char[]{'k', 'M', 'B'}).replace(",", "");
        Double parsed = StringsKt.toDoubleOrNull(numeric);
        return parsed != null ? parsed * scale : null;
    }

    public static List<ArmorStand> findFreezeIceStands(VecHolder holder, Blaze blaze) {
        AABB bounds = blaze.getBoundingBox().inflate(1.0);
        long maxStandAge = InfernoBossController.INSTANCE.getTimestamp() - holder.getTimestampSecondary();
        List<ArmorStand> stands = new ArrayList<>();
        for (Object obj : KotlinResultUtils.iterable(MobHeadTextureUtil.resolveSequenceForBounds(bounds))) {
            if (obj instanceof ArmorStand stand
                && (long) stand.tickCount <= maxStandAge
                && Objects.equals(stand.getItemBySlot(EquipmentSlot.MAINHAND).getItem(), Items.PACKED_ICE)) {
                stands.add(stand);
            }
        }
        return stands;
    }

    public static boolean haveAllIceStandsExpired(Set<Integer> standIds) {
        for (Integer id : standIds) {
            if (MinecraftAccessor.getLevel().getEntity(id) != null) {
                return false;
            }
        }
        return true;
    }

    public static double distancePlayerToBlaze(Blaze blaze) {
        Vec3 eyePos = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
        return Math.sqrt(blaze.getBoundingBox().distanceToSqr(eyePos));
    }

    public static boolean hasLineOfSightToBlaze(Blaze blaze) {
        Vec3 eyePos = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
        AABB box = blaze.getBoundingBox();
        Vec3 dir = box.getCenter().subtract(eyePos).normalize();
        return AimPointSampler.findBestVisiblePointDefault(box, eyePos, 15.0, dir, null, null, 48, null) != null;
    }

    public static String formatDemonName(InfernoBossController.QuaziiKind kind) {
        String lower = kind.name().toLowerCase(Locale.ROOT);
        if (lower.isEmpty()) {
            return lower;
        }
        return CharsKt.titlecase(lower.charAt(0)) + lower.substring(1);
    }

    public static String formatPointXZ(Vec3 vec) {
        return NebulaRuntime.computeDistance(vec.x, 1) + ", " + NebulaRuntime.computeDistance(vec.z, 1);
    }

    public static String formatMovedNote(Vec3 ideal, Vec3 actual) {
        double dist = WorldUtils.horizontalDistance(actual, ideal);
        return dist > 0.0 ? ", moved " + NebulaRuntime.computeDistance(dist, 1) + " off burning ground" : "";
    }

    public static String formatDemonDistances(Vec3 refPos) {
        List<InfernoBossController.QuaziiKind> kinds = CollectionsKt.listOf(
            InfernoBossController.QuaziiKind.QUAZII,
            InfernoBossController.QuaziiKind.TYPHOEUS
        );
        return KotlinStdlib.joinToString(
            kinds,
            null,
            null,
            null,
            0,
            null,
            kind -> formatSingleDemonDistance(refPos, kind),
            31
        );
    }

    private static String formatSingleDemonDistance(Vec3 refPos, InfernoBossController.QuaziiKind kind) {
        String name = formatDemonName(kind);
        LivingEntity demon = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(kind);
        if (demon != null && demon.position() != null) {
            return name + " " + NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(demon.position(), refPos), 2) + " from it";
        }
        return name + " unknown from it";
    }

    public static String formatPostKillStatus(List<Pair<InfernoBossController.QuaziiKind, LivingEntity>> demons) {
        return KotlinStdlib.joinToString(
            demons,
            null,
            null,
            null,
            0,
            null,
            pair -> formatSingleDemonHealth(pair.component1(), pair.component2()),
            31
        );
    }

    private static String formatSingleDemonHealth(InfernoBossController.QuaziiKind kind, LivingEntity demon) {
        String name = formatDemonName(kind);
        if (demon != null && MobHeadTextureUtil.matchesEntityPrimaryAlt(demon)) {
            return name + " died";
        }
        String hpSuffix = demon != null ? " at " + NebulaRuntime.computeText((double) demon.getHealth()) + " HP" : "";
        return name + " alive" + hpSuffix;
    }

    public static double horizontalDistance(Entity first, Entity second) {
        return WorldUtils.horizontalDistance(first.position(), second.position());
    }
}
