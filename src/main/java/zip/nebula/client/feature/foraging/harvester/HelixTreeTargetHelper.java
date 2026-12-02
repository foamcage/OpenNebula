package zip.nebula.client.feature.foraging.harvester;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.foraging.ForagingAxeManager;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingTreeCluster;
import zip.nebula.client.feature.foraging.ForagingTreeRegistry;
import zip.nebula.client.feature.foraging.ForagingTreeScanner;
import zip.nebula.client.feature.foraging.HelixTreeHarvester;
import zip.nebula.client.feature.foraging.TreeLogClusterScanner;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class HelixTreeTargetHelper {
    private HelixTreeTargetHelper() {
    }

    public static List<BlockPos> preferBirchLogs(HelixTreeHarvester self, List<BlockPos> candidates) {
        List<BlockPos> birchOnly = new ArrayList<>();
        for (BlockPos pos : candidates) {
            if (self.itemSet.contains(pos)) {
                birchOnly.add(pos);
            }
        }
        return birchOnly.isEmpty() ? candidates : birchOnly;
    }

    public static boolean isAboveGroundLevel(HelixTreeHarvester self) {
        int playerY = MinecraftAccessor.getPlayer().blockPosition().getY();
        int maxGroundY = findMaxY(self.getTargetCluster().getGroundPositions());
        return playerY > maxGroundY + 1;
    }

    public static int findMaxY(Iterable<?> positions) {
        Iterator<?> it = positions.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int maxY = ((BlockPos) it.next()).getY();
        while (it.hasNext()) {
            int y = ((BlockPos) it.next()).getY();
            if (y > maxY) {
                maxY = y;
            }
        }
        return maxY;
    }

    public static boolean canThrowReachLog(HelixTreeHarvester self, BlockPos pos, Vec3 eyePos) {
        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        if (targetCluster == null) {
            return false;
        }
        if (WorldUtils.horizontalDistance(eyePos, self.computeClusterCenter(targetCluster)) > 5.0) {
            return false;
        }
        Vec3 targetCenter = WorldUtils.centerOf(pos);
        if (eyePos.distanceTo(targetCenter) > 60.0) {
            return false;
        }
        double horizDist = WorldUtils.horizontalDistance(eyePos, targetCenter);
        Vec3 arcAim = targetCenter.add(0.0, 0.0025 * horizDist * horizDist, 0.0);
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            eyePos,
            Rotation.COMPANION.resolveRotationSecondary(arcAim, eyePos),
            eyePos.distanceTo(targetCenter) + 2.0,
            false, false, false, false, null, 224, null
        );
        return hit.getType() == HitResult.Type.BLOCK && Objects.equals(hit.getBlockPos(), pos);
    }

    public static BlockPos selectDirectMiningTarget(HelixTreeHarvester self, List<BlockPos> candidates) {
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        List<BlockPos> reachable = new ArrayList<>();
        for (BlockPos pos : candidates) {
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                reachable.add(pos);
            }
        }
        List<BlockPos> preferred = preferBirchLogs(self, reachable);
        if (preferred.isEmpty()) {
            return null;
        }
        int minY = TreeChopperClusterHelper.findMinY(preferred);
        BlockPos best = null;
        float bestCost = Float.MAX_VALUE;
        for (BlockPos pos : preferred) {
            float rotDelta = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null)
                .computeDistance(Rotation.COMPANION.getRotationSecondary());
            float cost = (float) (pos.getY() - minY) * 30.0F + rotDelta;
            if (best == null || cost < bestCost) {
                bestCost = cost;
                best = pos;
            }
        }
        return best;
    }

    public static List<BlockPos> collectUnvisitedStandLogs(HelixTreeHarvester self) {
        List<BlockPos> unvisited = new ArrayList<>();
        for (Object item : self.getActiveTreeLogs()) {
            BlockPos pos = (BlockPos) item;
            if (!self.secondaryItemSet.contains(pos)) {
                unvisited.add(pos);
            }
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        return CollectionsKt.sortedWith(
            unvisited,
            (a, b) -> ComparisonsKt.compareValues(
                playerPos.distanceToSqr(WorldUtils.centerOf(a)),
                playerPos.distanceToSqr(WorldUtils.centerOf(b))
            )
        );
    }

    public static Pair<BlockPos, BlockPos> findStandAndMinePair(HelixTreeHarvester self, List<BlockPos> candidates) {
        double eyeOffset = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y
            - MinecraftAccessor.getPlayer().getY();
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        List<BlockPos> stands = collectUnvisitedStandLogs(self);
        for (BlockPos logPos : (List<BlockPos>) CollectionsKt.sortedWith(candidates, self.entryComparator)) {
            for (BlockPos standPos : stands) {
                Vec3 eyeAtStand = WorldUtils.topCenterOf(standPos).add(0.0, eyeOffset, 0.0);
                if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, logPos, reach, eyeAtStand, false, false, false, false, false, false, false, null, 2040, null) != null) {
                    return TuplesKt.to(standPos, logPos);
                }
            }
        }
        return null;
    }

    public static Pair<BlockPos, BlockPos> findStandAndThrowPair(HelixTreeHarvester self, List<BlockPos> candidates) {
        double eyeOffset = MinecraftAccessor.getPlayer().getEyePosition().y - MinecraftAccessor.getPlayer().getY();
        List<BlockPos> stands = collectUnvisitedStandLogs(self);
        List<BlockPos> sortedLogs = CollectionsKt.sortedWith(candidates, createEntryThenRotationComparator(self));
        for (BlockPos logPos : sortedLogs) {
            for (BlockPos standPos : stands) {
                if (canThrowReachLog(self, logPos, WorldUtils.topCenterOf(standPos).add(0.0, eyeOffset, 0.0))) {
                    return TuplesKt.to(standPos, logPos);
                }
            }
        }
        return null;
    }

    public static Comparator<BlockPos> createEntryThenRotationComparator(HelixTreeHarvester self) {
        return (a, b) -> {
            int cmp = self.entryComparator.compare(a, b);
            if (cmp != 0) {
                return cmp;
            }
            float rotA = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(a), null, 2, null)
                .computeDistance(Rotation.COMPANION.getRotationSecondary());
            float rotB = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(b), null, 2, null)
                .computeDistance(Rotation.COMPANION.getRotationSecondary());
            return ComparisonsKt.compareValues(rotA, rotB);
        };
    }

    private static Comparator<BlockPos> createFarthestHighLogComparator(Vec3 playerPos) {
        return (a, b) -> {
            int cmp = ComparisonsKt.compareValues(
                WorldUtils.centerOf(a).distanceToSqr(playerPos),
                WorldUtils.centerOf(b).distanceToSqr(playerPos)
            );
            return cmp != 0 ? cmp : ComparisonsKt.compareValues(a.getY(), b.getY());
        };
    }

    public static Pair<BlockPos, Integer> selectOptimalRedBranch(HelixTreeHarvester self, List<BlockPos> targetLogs) {
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        Sequence<?> seq = CollectionsKt.asSequence(self.primaryItemSet);
        seq = SequencesKt.filter(seq, pos -> isViableRedBranchEtherwarp(self, targetLogs, (BlockPos) pos));
        seq = SequencesKt.map(seq, pos -> countLogsReachableFromBranch(targetLogs, reach, (BlockPos) pos));
        seq = SequencesKt.filter(seq, pair -> ((Number) ((Pair) pair).getSecond()).intValue() > 0);
        Iterator<?> it = seq.iterator();
        if (!it.hasNext()) {
            return null;
        }
        Pair<BlockPos, Integer> best = (Pair<BlockPos, Integer>) it.next();
        int bestCount = best.getSecond();
        while (it.hasNext()) {
            Pair<BlockPos, Integer> next = (Pair<BlockPos, Integer>) it.next();
            if (next.getSecond() > bestCount) {
                best = next;
                bestCount = next.getSecond();
            }
        }
        return best;
    }

    private static boolean isViableRedBranchEtherwarp(
        HelixTreeHarvester self,
        List<BlockPos> remainingLogs,
        BlockPos branchPos
    ) {
        int maxGroundY = findMaxY(self.getTargetCluster().getGroundPositions());
        if (branchPos.getY() <= maxGroundY + 4
            || self.alternateItemSet.contains(branchPos)
            || !ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE().matchesState(WorldUtils.getLoadedBlockState(branchPos))
            || !RaycastUtil.INSTANCE.isValidEtherwarpTarget(branchPos)) {
            return false;
        }
        if (!hasHorizontalStepClearance(branchPos, remainingLogs)) {
            return false;
        }
        if (isAboveGroundLevel(self)
            && WorldUtils.horizontalDistance(WorldUtils.centerOf(branchPos), MinecraftAccessor.getPlayer().position()) <= 1.5) {
            return false;
        }
        return Rotation.Companion.applyWithDefaults(Rotation.COMPANION, branchPos, null, false, 0.0, 0.0F, 30, null) != null;
    }

    private static boolean hasHorizontalStepClearance(BlockPos branchPos, List<BlockPos> remainingLogs) {
        for (Direction dir : Plane.HORIZONTAL) {
            BlockPos lower = branchPos.relative(dir).above(1);
            BlockPos upper = branchPos.relative(dir).above(2);
            boolean lowerClear = WorldUtils.getLoadedBlockState(lower).isAir() || remainingLogs.contains(lower);
            boolean upperClear = WorldUtils.getLoadedBlockState(upper).isAir() || remainingLogs.contains(upper);
            if (lowerClear && upperClear) {
                return true;
            }
        }
        return false;
    }

    private static Pair<BlockPos, Integer> countLogsReachableFromBranch(
        List<BlockPos> targetLogs,
        double reach,
        BlockPos branchPos
    ) {
        Vec3 eyePos = WorldUtils.topCenterOf(branchPos)
            .add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(MinecraftAccessor.getPlayer()), 0.0);
        int count = 0;
        for (BlockPos logPos : targetLogs) {
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, logPos, reach, eyePos, false, false, false, false, false, false, false, null, 2040, null) != null) {
                count++;
            }
        }
        return TuplesKt.to(branchPos, count);
    }

    public static boolean evaluateJumpApproach(HelixTreeHarvester self, List<BlockPos> remainingLogs, Integer maxAllowedTicks) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || !player.onGround() || player.getDeltaMovement().horizontalDistance() > 0.05) {
            return false;
        }
        BlockPos playerBlock = player.blockPosition();
        if (!Objects.equals(self.primaryBlockPos, playerBlock)) {
            self.primaryBlockPos = playerBlock;
            self.lookupMap.clear();
        }
        Vec3 playerPos = player.position();
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos pos : remainingLogs) {
            int misses = ((Number) self.lookupMap.getOrDefault(pos, 0)).intValue();
            if (misses < 2 && WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), playerPos) <= 4.0) {
                candidates.add(pos);
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }
        List<?> trajectory = ForagingAxeManager.valueWithDefaults(ForagingAxeManager.INSTANCE, null, false, 3, null);
        List<?> hitPlans = ForagingAxeManager.INSTANCE.resolveItems(trajectory, candidates, 4.4);
        List<ForagingAxeManager.HitPlan> whitePlans = new ArrayList<>();
        for (Object item : hitPlans) {
            ForagingAxeManager.HitPlan plan = (ForagingAxeManager.HitPlan) item;
            if (self.itemSet.contains(plan.getBlock())) {
                whitePlans.add(plan);
            }
        }
        List<?> preferred = whitePlans.isEmpty() ? hitPlans : whitePlans;
        ForagingAxeManager.HitPlan bestPlan = (ForagingAxeManager.HitPlan) CollectionsKt.minWithOrNull(
            preferred, ForagingAxeManager.INSTANCE.getENTRY_COMPARATOR()
        );
        if (bestPlan == null) {
            return false;
        }
        BlockPos targetPos = bestPlan.getBlock();
        int sweepSize = TreeLogClusterScanner.INSTANCE.resolveCountForForagingBlock(self.resolveBlockTypeForPos(targetPos), false);
        int jumpsNeeded = (hitPlans.size() + sweepSize - 1) / sweepSize;
        int estimatedTicks = jumpsNeeded * (trajectory.size() + 2);
        if (maxAllowedTicks != null && estimatedTicks >= maxAllowedTicks) {
            ForagingMacroFeature.INSTANCE.applyLabel(
                "Helix: " + jumpsNeeded + " jumps for " + hitPlans.size() + " logs take ~" + estimatedTicks + " ticks, the other move ~" + maxAllowedTicks
            );
            return false;
        }
        String vsPart = maxAllowedTicks != null ? " vs ~" + maxAllowedTicks : "";
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Helix: jumping at " + targetPos + " (in sight " + bestPlan.getVisibleTicks()
                + " ticks from tick " + bestPlan.getFirstTick() + "), "
                + hitPlans.size() + " logs on the arc, ~" + estimatedTicks + " ticks" + vsPart
        );
        self.startJumpPlan(bestPlan);
        return true;
    }

    public static boolean executePrimaryTargetStep(HelixTreeHarvester self, List<BlockPos> remainingLogs) {
        if (BlockMiningController.INSTANCE.isRunning() || PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return true;
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        if (!self.enabled && self.alternateEnabled && isAboveGroundLevel(self)) {
            return executeElevatedMangroveStep(self, remainingLogs, reach);
        }
        return executeGroundOrBranchStep(self, remainingLogs, reach);
    }

    private static boolean executeElevatedMangroveStep(
        HelixTreeHarvester self,
        List<BlockPos> remainingLogs,
        double reach
    ) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List<BlockPos> reachable = new ArrayList<>();
        for (BlockPos pos : remainingLogs) {
            if (!self.fallbackItemSet.contains(pos)
                && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                reachable.add(pos);
            }
        }
        BlockPos mineTarget = CollectionsKt.maxWithOrNull(preferBirchLogs(self, reachable), createFarthestHighLogComparator(playerPos));
        if (mineTarget != null) {
            self.mineLogDirect(mineTarget);
            return true;
        }
        if (!MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() > 0.05) {
            return true;
        }
        if (evaluateJumpApproach(self, remainingLogs, null)) {
            return true;
        }
        List<BlockPos> throwable = new ArrayList<>();
        for (BlockPos pos : remainingLogs) {
            if (!self.extendedItemSet.contains(pos) && HelixTreeHarvester.valueWithDefaults(self, pos, null, 2, null)) {
                throwable.add(pos);
            }
        }
        BlockPos throwTarget = CollectionsKt.maxWithOrNull(preferBirchLogs(self, throwable), createFarthestHighLogComparator(playerPos));
        if (throwTarget != null) {
            self.throwAxeAtLog(throwTarget);
        } else {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null
            );
        }
        return true;
    }

    private static boolean executeGroundOrBranchStep(
        HelixTreeHarvester self,
        List<BlockPos> remainingLogs,
        double reach
    ) {
        List<BlockPos> nonFailed = new ArrayList<>();
        for (BlockPos pos : remainingLogs) {
            if (!self.fallbackItemSet.contains(pos)) {
                nonFailed.add(pos);
            }
        }
        BlockPos directTarget = selectDirectMiningTarget(self, nonFailed);
        if (directTarget != null) {
            self.mineLogDirect(directTarget);
            return true;
        }
        Pair<BlockPos, BlockPos> walkPair = findStandAndMinePair(self, remainingLogs);
        if (self.secondaryEnabled) {
            if (walkPair == null) {
                return false;
            }
            self.secondaryEnabled = self.enabled;
            self.startWalkToPair(walkPair);
            return true;
        }
        boolean settled = (MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().isInWater())
            && MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() <= 0.05;
        if (!settled) {
            return true;
        }
        Pair<BlockPos, Integer> branchOption = self.enabled ? findBetterRedBranchOption(self, remainingLogs, walkPair, reach) : null;
        Integer alternativeTicks = resolveAlternativeMoveTicks(self, branchOption, walkPair);
        if (alternativeTicks != null && evaluateJumpApproach(self, remainingLogs, alternativeTicks)) {
            return true;
        }
        if (branchOption != null) {
            self.startEtherwarpToBranch(branchOption);
            return true;
        }
        if (walkPair != null) {
            self.startWalkToPair(walkPair);
            return true;
        }
        return false;
    }

    private static Pair<BlockPos, Integer> findBetterRedBranchOption(
        HelixTreeHarvester self,
        List<BlockPos> remainingLogs,
        Pair<BlockPos, BlockPos> walkPair,
        double reach
    ) {
        int groundReachable = walkPair != null ? countLogsReachableFromBranch(remainingLogs, reach, walkPair.getFirst()).getSecond() : 0;
        Pair<BlockPos, Integer> branch = selectOptimalRedBranch(self, remainingLogs);
        if (branch != null && branch.getSecond() > groundReachable) {
            ForagingMacroFeature.INSTANCE.applyLabel(
                "Helix birch: branch " + branch.getFirst() + " reaches " + branch.getSecond() + " white, the next ground spot " + groundReachable
            );
            return branch;
        }
        return null;
    }

    private static Integer resolveAlternativeMoveTicks(
        HelixTreeHarvester self,
        Pair<BlockPos, Integer> branchOption,
        Pair<BlockPos, BlockPos> walkPair
    ) {
        if (branchOption != null) {
            return 25;
        }
        if (walkPair != null) {
            double dist = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(walkPair.getFirst()));
            return (int) (dist / 0.25) + 5;
        }
        return null;
    }

    public static boolean tryFallbackThrowOrReposition(HelixTreeHarvester self, List<BlockPos> remainingLogs) {
        BlockPos throwTarget = resolveNextThrowableLog(self, remainingLogs);
        Pair<BlockPos, BlockPos> throwStandPair = (self.enabled && isAboveGroundLevel(self))
            ? null
            : findStandAndThrowPair(self, remainingLogs);
        if (throwTarget == null || (throwStandPair != null && self.entryComparator.compare(throwTarget, throwStandPair.getSecond()) > 0)) {
            if (throwStandPair == null) {
                return false;
            }
            self.extendedItemSet.remove(throwStandPair.getSecond());
            self.startWalkToPair(throwStandPair);
            return true;
        }
        self.throwAxeAtLog(throwTarget);
        return true;
    }

    private static BlockPos resolveNextThrowableLog(HelixTreeHarvester self, List<BlockPos> remainingLogs) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        BlockPos activePos = cluster != null ? cluster.getBlockPos() : null;
        if (activePos != null
            && remainingLogs.contains(activePos)
            && !self.extendedItemSet.contains(activePos)
            && HelixTreeHarvester.valueWithDefaults(self, activePos, null, 2, null)) {
            return activePos;
        }
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos pos : remainingLogs) {
            if (!self.extendedItemSet.contains(pos)) {
                candidates.add(pos);
            }
        }
        for (BlockPos pos : (List<BlockPos>) CollectionsKt.sortedWith(candidates, createEntryThenRotationComparator(self))) {
            if (HelixTreeHarvester.valueWithDefaults(self, pos, null, 2, null)) {
                return pos;
            }
        }
        return null;
    }

    public static boolean isBlockedByCreaking() {
        if (!BlockMiningController.INSTANCE.isRunning()) {
            return false;
        }
        Vec3 pos = MinecraftAccessor.getPlayer().position();
        AABB bounds = new AABB(pos.x - 1.5, pos.y - 1.5, pos.z - 1.5, pos.x + 1.5, pos.y + 1.5, pos.z + 1.5);
        Sequence<?> entities = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        if (SequencesKt.any(
            SequencesKt.filter(
                SequencesKt.filter(entities, HelixTreeHarvester.Holder.INSTANCE),
                new HelixTreeHarvester.PositionEntry(pos, 0.5)
            )
        )) {
            return true;
        }
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        return hit instanceof EntityHitResult ehr && ehr.getEntity() instanceof Creaking;
    }

    public static boolean areAllHelixLogsCleared(HelixTreeHarvester self) {
        for (Object item : SetsKt.plus(self.itemSet, self.primaryItemSet)) {
            BlockPos pos = (BlockPos) item;
            if (self.resolveBlockTypeForPos(pos).matchesState(WorldUtils.getLoadedBlockState(pos))
                && ForagingMacroFeature.INSTANCE.getCacheSecondary().getIfPresent(pos) == null) {
                return false;
            }
        }
        return true;
    }

    public static void updatePathLookTargetIfBroken(HelixTreeHarvester self, List<BlockPos> remainingLogs) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        BlockPos lookPos = cluster != null ? cluster.getPrimaryBlockPos() : null;
        if (lookPos == null || self.resolveBlockTypeForPos(lookPos).matchesState(WorldUtils.getLoadedBlockState(lookPos))) {
            return;
        }
        BlockPos closestNext = null;
        double bestDistSq = Double.MAX_VALUE;
        for (BlockPos candidate : remainingLogs) {
            double sq = lookPos.distSqr(candidate);
            if (closestNext == null || sq < bestDistSq) {
                bestDistSq = sq;
                closestNext = candidate;
            }
        }
        cluster.setPrimaryBlockPos(closestNext);
        PathfindingEngine.Settings settings = MovementPathExecutor.INSTANCE.getComponent();
        if (settings != null) {
            Vec3 targetVec = null;
            if (closestNext != null) {
                targetVec = WorldUtils.centerOf(closestNext);
            } else if (self.getTargetCluster() != null) {
                targetVec = self.computeClusterCenter(self.getTargetCluster());
            }
            settings.setTargetPosition(targetVec);
        }
        ForagingMacroFeature.INSTANCE.applyLabel("Helix: path look target disappeared, updated to " + closestNext);
    }

    public static void startWalkToPair(HelixTreeHarvester self, Pair pair) {
        self.onStrategyStop();
        RotationController.INSTANCE.stopIfRunning();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null
        );
        self.secondaryItemSet.add(pair.getFirst());
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster != null) {
            cluster.setPrimaryBlockPos((BlockPos) pair.getSecond());
        }
        SpatialTarget target = SpatialTargetFactory.fromBlockPos((BlockPos) pair.getFirst());
        MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
        WalkSettings walkSettings = new WalkSettings(
            new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, self.primaryEnabled ? 60.0 : 12.0, false, 95, null)
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            target,
            travelConfig,
            new PathfindingEngine.Settings(
                () -> HelixTreeHarvester.processHelixTreeHarvester(self),
                (Function1) err -> HelixTreeHarvester.resolveHelixTreeHarvester(self, pair, (String) err),
                0.8,
                WorldUtils.centerOf((BlockPos) pair.getSecond()),
                false,
                DurationKt.toDuration(4, DurationUnit.SECONDS),
                walkSettings
            ),
            null, 8, null
        );
    }

    public static void startEtherwarpToBranch(HelixTreeHarvester self, Pair pair) {
        self.onStrategyStop();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Helix birch: etherwarping to red branch " + pair.getFirst() + ", reachable white=" + pair.getSecond()
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos((BlockPos) pair.getFirst()),
            new PathTravelModes(false, true),
            new PathfindingEngine.Settings(
                () -> HelixTreeHarvester.resetHelixTreeHarvester(self, pair),
                (Function1) err -> HelixTreeHarvester.resolveHelixTreeHarvesterPrimary(self, pair, (String) err),
                new EtherwarpSettings(ForagingMacroFeature.INSTANCE.getEtherwarpRotationDurationMultiplier().doubleValue())
            ),
            null, 8, null
        );
    }

    public static void tickJumpBreak(HelixTreeHarvester self) {
        BlockPos targetPos = self.blockPos;
        if (targetPos == null) {
            return;
        }
        if (!self.isIntactHandleableLog(targetPos)) {
            ForagingMacroFeature.INSTANCE.applyLabel("Helix: jump broke " + targetPos);
            if (!self.resolveBlockTypeForPos(targetPos).matchesState(WorldUtils.getLoadedBlockState(targetPos))) {
                ForagingMacroFeature.INSTANCE.getCache().put(targetPos, Unit.INSTANCE);
                ForagingTreeCluster cluster = self.getActiveTreeTarget();
                if (cluster != null) {
                    ForagingMacroFeature.INSTANCE.applyCollection(cluster.getPrimaryItemSet());
                }
            }
            clearJumpState(self);
            return;
        }
        if (MinecraftAccessor.getPlayer().onGround()) {
            if (self.fallbackEnabled || ++self.count > 5) {
                int misses = ((Number) self.lookupMap.getOrDefault(targetPos, 0)).intValue() + 1;
                self.lookupMap.put(targetPos, misses);
                ForagingMacroFeature.INSTANCE.applyLabel("Helix: jump missed " + targetPos + " (" + misses + "/2)");
                clearJumpState(self);
                return;
            }
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
        } else {
            self.fallbackEnabled = true;
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        }
        handleAirborneHelixSwing(self);
        self.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(targetPos, self.position),
            new AimSettings(ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
            false, 4, null
        );
    }

    private static void handleAirborneHelixSwing(HelixTreeHarvester self) {
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        BlockPos looked = (!MinecraftAccessor.getPlayer().onGround()
            && hit instanceof BlockHitResult bhr
            && bhr.getBlockPos() != null
            && self.matchesActiveStageLog(bhr.getBlockPos()))
            ? bhr.getBlockPos()
            : null;
        if (looked != null) {
            ForagingTreeCluster cluster = self.getActiveTreeTarget();
            if (cluster != null) {
                cluster.processBlockPos(looked, self.resolveBlockTypeForPos(looked));
            }
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    public static void clearJumpState(HelixTreeHarvester self) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        if (self.rotationHandle != null) {
            self.rotationHandle.processTarget();
            self.rotationHandle = null;
        }
        self.blockPos = null;
        self.position = null;
        self.fallbackEnabled = false;
        self.count = 0;
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster != null) {
            cluster.setBlockPos(null);
        }
    }
}
