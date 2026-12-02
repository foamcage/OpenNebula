package zip.nebula.client.feature.dojo.tenacity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dojo.DojoArenaState;
import zip.nebula.client.feature.dojo.TenacityChallengeFeature;
import zip.nebula.client.feature.dojo.TenacityChallengeFeature.TimestampHolder;
import zip.nebula.client.feature.dojo.TenacityChallengeFeature.VecHolder;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TenacityArenaTracker {
    private TenacityArenaTracker() {
    }

    public static List<Pair<Double, Double>> buildGaussianWeights(List<Double> offsets, double mean, double sigma) {
        List<Double> rawWeights = new ArrayList<>(offsets.size());
        double twoSigmaSq = 2.0 * sigma * sigma;
        double sum = 0.0;
        for (double offset : offsets) {
            double diff = offset - mean;
            double weight = Math.exp(-(diff * diff) / twoSigmaSq);
            rawWeights.add(weight);
            sum += weight;
        }
        List<Double> normalized = new ArrayList<>(rawWeights.size());
        for (double weight : rawWeights) {
            normalized.add(weight / sum);
        }
        return CollectionsKt.zip(offsets, normalized);
    }

    public static boolean detectArenaPlatform(TenacityChallengeFeature self, LocalPlayer player) {
        if (!player.onGround()) {
            return false;
        }
        BlockPos pos = player.blockPosition();
        int floorY = pos.getY() - 1;
        int startX = pos.getX();
        int startZ = pos.getZ();
        if (!self.canHandleCount(startX, floorY, startZ)) {
            return false;
        }
        Set<Long> visited = floodFillPlatformBlocks(self, startX, floorY, startZ);
        if (visited.size() < 25) {
            NebulaChatLogger.logText("Dojo Tenacity", "Only " + visited.size() + " blocks under the player at " + pos + ", not an arena");
            self.applyLabelPrimary("no platform under the player");
            return false;
        }
        registerArenaBounds(self, visited, startX, floorY, startZ);
        return true;
    }

    private static Set<Long> floodFillPlatformBlocks(TenacityChallengeFeature self, int startX, int floorY, int startZ) {
        Set<Long> visited = new HashSet<>();
        ArrayDeque<Long> frontier = new ArrayDeque<>();
        long startKey = self.resolveTimestampForCount(startX, startZ);
        visited.add(startKey);
        frontier.add(startKey);
        while (!frontier.isEmpty() && visited.size() < 400) {
            long cur = frontier.removeFirst();
            int cx = self.resolveCountForTimestampPrimary(cur);
            int cz = self.resolveCountForTimestamp(cur);
            enqueuePlatformNeighbors(self, floorY, cx, cz, visited, frontier);
        }
        return visited;
    }

    private static void enqueuePlatformNeighbors(
        TenacityChallengeFeature self,
        int floorY,
        int cx,
        int cz,
        Set<Long> visited,
        ArrayDeque<Long> frontier
    ) {
        for (Object offsetObj : TenacityChallengeFeature.itemsExtra) {
            Pair offset = (Pair) offsetObj;
            int nx = cx + ((Number) offset.component1()).intValue();
            int nz = cz + ((Number) offset.component2()).intValue();
            long nKey = self.resolveTimestampForCount(nx, nz);
            if (!visited.contains(nKey) && self.canHandleCount(nx, floorY, nz)) {
                visited.add(nKey);
                frontier.add(nKey);
            }
        }
    }

    private static void registerArenaBounds(
        TenacityChallengeFeature self,
        Set<Long> visited,
        int startX,
        int floorY,
        int startZ
    ) {
        TenacityChallengeFeature.count = floorY;
        CollectionsKt.addAll(TenacityChallengeFeature.seenSet, visited);
        CollectionsKt.addAll(TenacityChallengeFeature.seenSetPrimary, visited);
        List<Integer> xs = new ArrayList<>(visited.size());
        List<Integer> zs = new ArrayList<>(visited.size());
        for (long key : visited) {
            xs.add(self.resolveCountForTimestampPrimary(key));
            zs.add(self.resolveCountForTimestamp(key));
        }
        int minX = CollectionsKt.minOrThrow(xs);
        int maxX = CollectionsKt.maxOrThrow(xs);
        int minZ = CollectionsKt.minOrThrow(zs);
        int maxZ = CollectionsKt.maxOrThrow(zs);
        TenacityChallengeFeature.blockPos = new BlockPos((minX + maxX) / 2, floorY + 1, (minZ + maxZ) / 2);
        String blockName = BuiltInRegistries.BLOCK.getKey(
            MinecraftAccessor.getLevel().getBlockState(TenacityChallengeFeature.mutableBlockPos.set(startX, floorY, startZ)).getBlock()
        ).getPath();
        NebulaChatLogger.logText(
            "Dojo Tenacity",
            "Platform of " + visited.size() + " " + blockName + " blocks at y " + floorY
                + ", x " + minX + ".." + maxX + ", z " + minZ + ".." + maxZ
                + ", middle " + TenacityChallengeFeature.blockPos
        );
    }

    public static void updateGhastTracking(TenacityChallengeFeature self) {
        Vec3 center = self.getVec();
        double range = 64.0;
        AABB bounds = new AABB(
            center.x - range - 1.0,
            center.y - range - 1.0,
            center.z - range - 1.0,
            center.x + range + 1.0,
            center.y + range + 1.0,
            center.z + range + 1.0
        );
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        List<Ghast> ghasts = collectNearbyGhasts(sequence, center, range);
        List<Vec3> positions = new ArrayList<>(ghasts.size());
        Set<Integer> activeIds = new HashSet<>(ghasts.size());
        for (Ghast ghast : ghasts) {
            positions.add(ghast.position());
            activeIds.add(ghast.getId());
        }
        TenacityChallengeFeature.itemsSecondary = positions;
        TenacityChallengeFeature.cacheMapPrimary.keySet().retainAll(activeIds);
        for (Ghast ghast : ghasts) {
            VecHolder holder = (VecHolder) TenacityChallengeFeature.cacheMapPrimary.computeIfAbsent(
                ghast.getId(), id -> new VecHolder(ghast.getId(), ghast.position())
            );
            holder.setVec(ghast.position());
        }
        if (ghasts.size() != TenacityChallengeFeature.countPrimary) {
            TenacityChallengeFeature.countPrimary = ghasts.size();
            String desc = KotlinStringUtils.joinToString(ghasts, " | ", g -> TenacityChallengeFeature.resolveTextForGhast((Ghast) g));
            NebulaChatLogger.logText(
                "Dojo Tenacity",
                TenacityChallengeFeature.countPrimary + " ghasts on tick " + TenacityChallengeFeature.timestamp + ": " + desc
            );
        }
    }

    private static List<Ghast> collectNearbyGhasts(Sequence sequence, Vec3 center, double range) {
        Sequence ghastSeq = SequencesKt.filter(
            SequencesKt.filter(sequence, obj -> obj instanceof Ghast),
            new TenacityChallengeFeature.ConsumerCallbackSecondary(center, range)
        );
        return SequencesKt.toList(ghastSeq);
    }

    public static void recordGhastShot(TenacityChallengeFeature self, VecHolder ghastHolder) {
        Long lastShot = ghastHolder.getElapsedMs();
        Long deltaTicks = lastShot != null ? TenacityChallengeFeature.timestamp - lastShot : null;
        if (deltaTicks != null && 55L <= deltaTicks && deltaTicks < 96L) {
            ghastHolder.setElapsedMsPrimary(deltaTicks);
        }
        ghastHolder.setElapsedMs(TenacityChallengeFeature.timestamp);
        String intervalDesc = deltaTicks != null ? deltaTicks + "t after its last" : "its first";
        Long nextTick = self.resolveElapsedMsForVecHolder(ghastHolder);
        NebulaChatLogger.logText(
            "Dojo Tenacity",
            "Ghast " + ghastHolder.getCount() + " fired on tick " + TenacityChallengeFeature.timestamp
                + ", " + intervalDesc + ", next on tick " + nextTick
        );
    }

    public static Long predictNextGhastShotTick(VecHolder ghastHolder) {
        Long lastShot = ghastHolder.getElapsedMs();
        if (lastShot == null) {
            return null;
        }
        Long observedInterval = ghastHolder.getElapsedMsPrimary();
        int fallbackIdx = RangesKt.coerceIn(
            TenacityChallengeFeature.cacheMapPrimary.size() - 1,
            0,
            TenacityChallengeFeature.countArray.length - 1
        );
        long interval = observedInterval != null ? observedInterval : (long) TenacityChallengeFeature.countArray[fallbackIdx];
        long nextShot = lastShot + interval;
        while (nextShot < TenacityChallengeFeature.timestamp - 5L) {
            nextShot += interval;
        }
        return nextShot;
    }

    public static void associateFlameParticle(Vec3 particlePos) {
        TimestampHolder closest = null;
        double closestDist = Double.MAX_VALUE;
        for (Object item : TenacityChallengeFeature.cacheMap.values()) {
            TimestampHolder holder = (TimestampHolder) item;
            if (holder.getQueue().isEmpty()) {
                continue;
            }
            double dist = ((Vec3) holder.getQueue().last()).distanceTo(particlePos);
            if (closest == null || Double.compare(closestDist, dist) > 0) {
                closest = holder;
                closestDist = dist;
            }
        }
        if (closest != null) {
            Vec3 offset = particlePos.subtract((Vec3) closest.getQueue().last());
            if (offset.length() <= 3.5) {
                closest.setVecSecondary(offset);
            }
        }
    }

    public static void updateScoreFromTabList() {
        MatchResult match = findTabPointsMatch();
        if (match == null) {
            return;
        }
        List<String> groups = match.getGroupValues();
        if (groups == null || groups.size() < 2 || groups.get(1) == null) {
            return;
        }
        Integer pointsObj = StringsKt.toIntOrNull(groups.get(1));
        if (pointsObj == null) {
            return;
        }
        int points = pointsObj;
        if (points == TenacityChallengeFeature.countSecondary) {
            return;
        }
        if (points / 100 != TenacityChallengeFeature.countSecondary / 100) {
            NebulaChatLogger.logText("Dojo Tenacity", points + " points on tick " + TenacityChallengeFeature.timestamp);
        }
        TenacityChallengeFeature.countSecondary = points;
        Integer targetScore = DojoArenaState.INSTANCE.getIndex();
        if (targetScore != null && !TenacityChallengeFeature.enabledSecondary && points >= targetScore) {
            TenacityChallengeFeature.enabledSecondary = true;
            NebulaChatLogger.logText(
                "Dojo Tenacity",
                points + " points reach " + targetScore + ", stepping into the lava to end the test"
            );
        }
    }

    private static MatchResult findTabPointsMatch() {
        for (Object item : TabListStateTracker.INSTANCE.getSecondaryItems()) {
            MatchResult match = KotlinStringUtils.regexFind(TenacityChallengeFeature.PATTERN, (String) item);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    public static void logPlayerHit(TenacityChallengeFeature self, LocalPlayer player, String damageDesc) {
        List<TimestampHolder> tracked = new ArrayList<>();
        for (Object item : TenacityChallengeFeature.cacheMap.values()) {
            TimestampHolder holder = (TimestampHolder) item;
            if (holder.hasVecHolderPrimary()) {
                tracked.add(holder);
            }
        }
        tracked.sort((a, b) -> ComparisonsKt.compareValues(
            a.getVec().distanceTo(player.position()),
            b.getVec().distanceTo(player.position())
        ));
        List<TimestampHolder> nearestTwo = CollectionsKt.take(tracked, 2);
        String headingDesc = TenacityChallengeFeature.elapsedMs != null
            ? self.resolveCountForTimestampPrimary(TenacityChallengeFeature.elapsedMs)
                + "," + self.resolveCountForTimestamp(TenacityChallengeFeature.elapsedMs)
            : null;
        String nearestFormatted = KotlinStdlib.joinToString(
            nearestTwo,
            null,
            null,
            null,
            0,
            null,
            holder -> TenacityChallengeFeature.resolveTextForPlayer(player, (TimestampHolder) holder),
            31
        );
        NebulaChatLogger.logText(
            "Dojo Tenacity",
            "Hit for " + damageDesc + " on tick " + TenacityChallengeFeature.timestamp
                + " at " + self.resolveLabelForDistance(player.getX())
                + "," + self.resolveLabelForDistance(player.getZ())
                + ", heading for " + headingDesc + ", nearest " + nearestFormatted
        );
    }

    public static void trackPlayerKnockback(TenacityChallengeFeature self, LocalPlayer player) {
        double horizontalSpeed = Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z);
        if (horizontalSpeed - TenacityChallengeFeature.distance > 0.3) {
            TenacityChallengeFeature.tickCounterPrimary++;
            Vec3 vel = player.getDeltaMovement();
            NebulaChatLogger.logText(
                "Dojo Tenacity",
                "Pushed on tick " + TenacityChallengeFeature.timestamp
                    + " at " + self.resolveLabelForDistance(player.getX())
                    + "," + self.resolveLabelForDistance(player.getZ())
                    + ": " + self.resolveLabelForDistance(vel.x)
                    + "," + self.resolveLabelForDistance(vel.y)
                    + "," + self.resolveLabelForDistance(vel.z)
            );
        }
        TenacityChallengeFeature.distance = horizontalSpeed;
    }
}
