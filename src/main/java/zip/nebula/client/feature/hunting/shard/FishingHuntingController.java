package zip.nebula.client.feature.hunting.shard;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.fishing.mechanics.WaterSubmergeRecoveryTask;
import zip.nebula.client.feature.hunting.FishingHuntingFeature;
import zip.nebula.client.feature.hunting.MoongladeMarshTracersFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class FishingHuntingController {

    public static final Regex PERCENT_REGEX = new Regex("^(\\d+(?:\\.\\d+)?)%$");
    private static final Regex PULL_STAT_REGEX = new Regex("Pull: \\+(\\d+)");

    private FishingHuntingController() {
    }

    public record NetSpecs(double rangeThreshold, double pullStrength) {
    }

    public static NetSpecs validateAndReadNet(
        String macroName,
        String[] targetOptions,
        int[] selectedTargets
    ) {
        Integer netSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "FISHING_NET" });
        if (netSlot == null) {
            NebulaChatLogger.processTextSecondary(macroName, "You don't have a Fishing Net in your hotbar!");
            return null;
        }
        ItemStack netStack = MinecraftAccessor.getPlayer().getInventory().getItem(netSlot.intValue());
        List<String> loreLines = SkyBlockItemUtils.resolveItems(netStack);
        if (loreLines.contains("Part of a Toolkit")) {
            NebulaChatLogger.processTextSecondary(
                macroName,
                "You must take your Fishing Net out of the Hunting Toolkit! Skyblock Menu -> Storage -> Toolkits"
            );
            return null;
        }
        String netName = NebulaRuntime.parseTextSecondary(netStack.getHoverName().getString());
        double range = resolveNetRange(netName);
        int spikeIndex = ArraysKt.indexOf(targetOptions, "Spike");
        if (ArraysKt.contains(selectedTargets, spikeIndex) && range < 16.0) {
            NebulaChatLogger.processTextSecondary(
                macroName,
                "Catching Spikes needs a Turbo or Gigantic Fishing Net!"
            );
            return null;
        }
        return new NetSpecs(range, parsePullStrength(loreLines));
    }

    private static double resolveNetRange(String netName) {
        if (StringsKt.contains(netName, "Gigantic", false)) {
            return 20.0;
        }
        if (StringsKt.contains(netName, "Turbo", false)) {
            return 16.0;
        }
        if (StringsKt.contains(netName, "Medium", false)) {
            return 12.0;
        }
        return 8.0;
    }

    private static double parsePullStrength(List<String> loreLines) {
        for (String line : loreLines) {
            MatchResult match = KotlinStringUtils.regexFind(
                PULL_STAT_REGEX,
                NebulaRuntime.parseTextSecondary(line)
            );
            if (match != null) {
                return Double.parseDouble(match.getGroupValues().get(1));
            }
        }
        return 26.0;
    }

    public static boolean isInsideValidLakeRegion(
        Vec3 pos,
        AABB lakeBounds,
        List<SpatialRegion> excludedRegions
    ) {
        if (!lakeBounds.contains(pos)) {
            return false;
        }
        for (SpatialRegion excluded : excludedRegions) {
            if (excluded.containsPoint(pos)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasLineOfSightToFish(LivingEntity entity) {
        return RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            entity.getEyePosition(),
            true,
            false,
            false,
            false,
            null,
            120,
            null
        ).getType() == Type.MISS;
    }

    public static boolean canEngageImmediately(LivingEntity entity, double rangeThreshold) {
        double distance = MinecraftAccessor.getPlayer().position().distanceTo(entity.position());
        boolean withinRange = distance <= rangeThreshold - 1.0;
        boolean safePufferDistance = !(entity instanceof Pufferfish) || distance >= 12.5;
        return withinRange && safePufferDistance && hasLineOfSightToFish(entity);
    }

    public static LivingEntity findBestFishTarget(
        String[] targetNames,
        int[] selectedIndices,
        double minY,
        double rangeThreshold,
        AABB lakeBounds,
        List<SpatialRegion> excludedRegions,
        Cache<Integer, Unit> skippedEntities,
        boolean requireImmediateRange
    ) {
        HashSet<String> allowedNames = new HashSet<>();
        for (int index : selectedIndices) {
            allowedNames.add(targetNames[index]);
        }
        List<RemotePlayer> remotePlayers = collectRealRemotePlayers();
        List<LivingEntity> candidates = collectMatchingFish(
            allowedNames,
            remotePlayers,
            minY,
            rangeThreshold,
            lakeBounds,
            excludedRegions,
            skippedEntities,
            requireImmediateRange
        );
        return selectLowestScoreFish(candidates);
    }

    private static List<RemotePlayer> collectRealRemotePlayers() {
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), FishingHuntingFeature.RemotePlayerFilter.INSTANCE),
            entity -> MobHeadTextureUtil.matchesPlayerPrimary((RemotePlayer) entity)
        );
        return SequencesKt.toList(filtered);
    }

    private static List<LivingEntity> collectMatchingFish(
        HashSet<String> allowedNames,
        List<RemotePlayer> remotePlayers,
        double minY,
        double rangeThreshold,
        AABB lakeBounds,
        List<SpatialRegion> excludedRegions,
        Cache<Integer, Unit> skippedEntities,
        boolean requireImmediateRange
    ) {
        List<LivingEntity> result = new ArrayList<>();
        Iterator iterator = SequencesKt.filter(
            MobHeadTextureUtil.getSequence(),
            FishingHuntingFeature.LivingEntityFilter.INSTANCE
        ).iterator();
        while (iterator.hasNext()) {
            LivingEntity entity = (LivingEntity) iterator.next();
            if (isEligibleFish(
                entity,
                allowedNames,
                remotePlayers,
                minY,
                rangeThreshold,
                lakeBounds,
                excludedRegions,
                skippedEntities,
                requireImmediateRange
            )) {
                result.add(entity);
            }
        }
        return result;
    }

    private static boolean isEligibleFish(
        LivingEntity entity,
        HashSet<String> allowedNames,
        List<RemotePlayer> remotePlayers,
        double minY,
        double rangeThreshold,
        AABB lakeBounds,
        List<SpatialRegion> excludedRegions,
        Cache<Integer, Unit> skippedEntities,
        boolean requireImmediateRange
    ) {
        String name = MoongladeMarshTracersFeature.INSTANCE.formatText(entity);
        if (!allowedNames.contains(name) || entity.getY() < minY) {
            return false;
        }
        if (!isInsideValidLakeRegion(entity.position(), lakeBounds, excludedRegions)) {
            return false;
        }
        if (skippedEntities.getIfPresent(entity.getId()) != null) {
            return false;
        }
        for (RemotePlayer otherPlayer : remotePlayers) {
            if (otherPlayer.distanceToSqr(entity) < 25.0) {
                return false;
            }
        }
        return !requireImmediateRange || canEngageImmediately(entity, rangeThreshold);
    }

    private static LivingEntity selectLowestScoreFish(List<LivingEntity> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        LivingEntity best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        for (LivingEntity candidate : candidates) {
            double penalty = hasLineOfSightToFish(candidate) ? 0.0 : 15.0;
            double score = penalty
                + eyePos.distanceTo(candidate.getEyePosition())
                + Math.abs(88.0 - candidate.getY()) * 0.5;
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    public static Pair<ArmorStand, Double> parsePercentStand(ArmorStand armorStand) {
        String label = NebulaRuntime.parseTextSecondary(armorStand.getName().getString());
        MatchResult match = KotlinStringUtils.regexFind(PERCENT_REGEX, label);
        if (match == null) {
            return null;
        }
        return TuplesKt.to(armorStand, Double.parseDouble(match.getGroupValues().get(1)));
    }

    public static Double readCodCapturePercent(LivingEntity entity) {
        if (!(entity instanceof Cod)) {
            return null;
        }
        Iterator iterator = SequencesKt.mapNotNull(
            MobHeadTextureUtil.resolveSequenceForEntity(entity),
            stand -> parsePercentStand((ArmorStand) stand)
        ).iterator();
        Pair<ArmorStand, Double> closest = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        while (iterator.hasNext()) {
            Pair<ArmorStand, Double> pair = (Pair<ArmorStand, Double>) iterator.next();
            double distSq = pair.getFirst().distanceToSqr(entity);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                closest = pair;
            }
        }
        return closest != null ? closest.getSecond() : null;
    }

    public static boolean canThrowAnotherNet(
        LivingEntity entity,
        Double lastPercent,
        double pullStrength,
        CooldownTimer throwTimer
    ) {
        Double currentPercent = readCodCapturePercent(entity);
        if (currentPercent == null) {
            return true;
        }
        double pct = currentPercent.doubleValue();
        boolean waitingForPreviousHit = lastPercent != null
            && pct < lastPercent.doubleValue() + pullStrength / 2.0
            && KotlinStdlib.durationCompare(
                throwTimer.getElapsedDuration(),
                DurationKt.toDuration(1, DurationUnit.SECONDS)
            ) < 0;
        return !waitingForPreviousHit && pct + pullStrength < 100.0;
    }

    public static boolean isClearOverhead() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        AABB box = player.getBoundingBox();
        int eyeBlockY = BlockPos.containing(player.getEyePosition()).getY();
        Iterable<BlockPos> overheadBlocks = BlockPos.betweenClosed(
            Mth.floor(box.minX),
            eyeBlockY,
            Mth.floor(box.minZ),
            Mth.floor(box.maxX),
            eyeBlockY,
            Mth.floor(box.maxZ)
        );
        for (BlockPos pos : overheadBlocks) {
            if (!WaterSubmergeRecoveryTask.INSTANCE.isBlockPos(pos)) {
                return false;
            }
        }
        return true;
    }

    public static BlockPos findClosestSurfaceOpening(
        AABB lakeBounds,
        List<SpatialRegion> excludedRegions
    ) {
        Iterable<BlockPos> surfaceSlice = BlockPos.betweenClosed(
            (int) lakeBounds.minX,
            87,
            (int) lakeBounds.minZ,
            (int) lakeBounds.maxX - 1,
            87,
            (int) lakeBounds.maxZ - 1
        );
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos bestOpening = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (BlockPos pos : surfaceSlice) {
            if (isInsideValidLakeRegion(Vec3.atCenterOf(pos), lakeBounds, excludedRegions)
                && WorldUtils.getLoadedBlockState(pos).getFluidState().is(FluidTags.WATER)
                && WaterSubmergeRecoveryTask.INSTANCE.isBlockPos(pos)) {
                double distSq = pos.distToCenterSqr(playerPos);
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestOpening = pos.immutable();
                }
            }
        }
        return bestOpening;
    }

    public static BlockPos sampleRandomSwimTarget(
        AABB lakeBounds,
        int minY,
        List<SpatialRegion> excludedRegions
    ) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        for (int attempt = 0; attempt < 50; attempt++) {
            BlockPos candidate = new BlockPos(
                RangesKt.random(new IntRange((int) lakeBounds.minX, (int) lakeBounds.maxX), Random.Default),
                RangesKt.random(new IntRange(minY, 86), Random.Default),
                RangesKt.random(new IntRange((int) lakeBounds.minZ, (int) lakeBounds.maxZ), Random.Default)
            );
            if (isInsideValidLakeRegion(Vec3.atCenterOf(candidate), lakeBounds, excludedRegions)
                && candidate.distToCenterSqr(playerPos) > 100.0
                && WorldUtils.getLoadedBlockState(candidate).getFluidState().is(FluidTags.WATER)
                && WorldUtils.getLoadedBlockState(candidate.above()).getFluidState().is(FluidTags.WATER)) {
                return candidate;
            }
        }
        return null;
    }

    public static BlockPos findClosestEntryPoint(List<BlockPos> entryPoints) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos best = entryPoints.getFirst();
        double bestDistSq = best.distToCenterSqr(playerPos);
        for (int index = 1; index < entryPoints.size(); index++) {
            BlockPos candidate = entryPoints.get(index);
            double distSq = candidate.distToCenterSqr(playerPos);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = candidate;
            }
        }
        return best;
    }

    public static boolean isActivityExemptFromIdleCheck(boolean isSurfacing) {
        if (isSurfacing) {
            return !MinecraftAccessor.getPlayer().isEyeInFluid(FluidTags.WATER);
        }
        if (!FireVeilController.INSTANCE.isRunning() && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return true;
        }
        CombatTarget activeCombatTarget = FireVeilController.INSTANCE.getFB();
        LivingEntity targetEntity = activeCombatTarget != null ? activeCombatTarget.getTargetEntity() : null;
        Double codPercent = targetEntity != null ? readCodCapturePercent(targetEntity) : null;
        return codPercent != null;
    }

    public static Vec3 computeLeadOffset(Vec3 smoothedVelocity, LivingEntity entity) {
        double eyeDist = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(entity.getEyePosition());
        int leadTicks = 5 + MathKt.roundToInt(eyeDist * 0.25) + (entity instanceof Turtle ? 3 : 0);
        return smoothedVelocity.scale((double) leadTicks);
    }

    public static String resolveHudStatus(boolean isSurfacing) {
        if (isSurfacing) {
            return "Surfacing";
        }
        if (FireVeilController.INSTANCE.isRunning()) {
            CombatTarget activeTarget = FireVeilController.INSTANCE.getFB();
            LivingEntity entity = activeTarget != null ? activeTarget.getTargetEntity() : null;
            String fishName = entity != null ? MoongladeMarshTracersFeature.INSTANCE.formatText(entity) : null;
            return fishName != null ? "Catching " + fishName : "Catching";
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player != null && player.isInWater() ? "Searching" : "Entering Lake";
    }
}
