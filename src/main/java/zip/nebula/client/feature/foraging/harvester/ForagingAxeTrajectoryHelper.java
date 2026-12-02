package zip.nebula.client.feature.foraging.harvester;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.foraging.ForagingAxeManager;
import zip.nebula.client.feature.foraging.ForagingAxeManager.ForagingIslandData;
import zip.nebula.client.feature.foraging.ForagingAxeManager.HitPlan;
import zip.nebula.client.feature.foraging.ForagingAxeManager.Mode;
import zip.nebula.client.feature.foraging.ForagingAxeManager.TrajectoryPoint;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class ForagingAxeTrajectoryHelper {
    private static final String[] AXE_ID_FILTERS = new String[]{"_AXE"};
    private static final String[] SPACE_DELIMITERS = new String[]{" "};
    private static final List<Pair<String, ForagingIslandData>> PARK_ISLANDS = CollectionsKt.listOf(
        TuplesKt.to("Birch Park", new ForagingIslandData(new BlockPos(-315, 80, -10), null, new BlockPos(-349, 90, -5), null)),
        TuplesKt.to("Spruce Woods", new ForagingIslandData(new BlockPos(-365, 89, -19), new BlockPos(-343, 89, -5), new BlockPos(-381, 98, -39), new BlockPos(-308, 81, -6))),
        TuplesKt.to("Dark Thicket", new ForagingIslandData(new BlockPos(-401, 97, -34), new BlockPos(-377, 96, -33), new BlockPos(-419, 110, -13), new BlockPos(-361, 90, -14))),
        TuplesKt.to("Savanna Woodland", new ForagingIslandData(new BlockPos(-440, 110, -18), new BlockPos(-416, 108, -17), new BlockPos(-463, 121, -33), new BlockPos(-398, 98, -38))),
        TuplesKt.to("Jungle Island", new ForagingIslandData(null, new BlockPos(-462, 120, -29), null, new BlockPos(-436, 110, -14)))
    );

    private ForagingAxeTrajectoryHelper() {
    }

    public static BlockPos findBestStandBlock(
        BlockPos targetPos,
        double maxReach,
        Set<?> excludedBlocks,
        Set<?> passthroughBlocks,
        Function1<?, ?> extraCostCallback
    ) {
        Vec3 targetCenter = WorldUtils.centerOf(targetPos);
        int radius = (int) maxReach + 1;
        int cx = (int) targetCenter.x;
        int cy = (int) targetCenter.y;
        int cz = (int) targetCenter.z;
        double maxReachSq = maxReach * maxReach;
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        double[] bestScore = new double[]{Double.MAX_VALUE};
        BlockPos[] bestPos = new BlockPos[]{null};
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            cx - radius, cy - radius, cz - radius,
            cx + radius, cy + radius, cz + radius,
            entry -> {
                if (!isValidStandCandidate(entry.pos, entry.state, targetPos, targetCenter, maxReach, maxReachSq, excludedBlocks, passthroughBlocks)) {
                    return;
                }
                BlockPos pos = entry.pos;
                int hazards = countNearbyHazards(pos);
                double cost = WorldUtils.distanceFromCorner(pos, MinecraftAccessor.getPlayer().position())
                    + (double) (hazards * 10)
                    + ((Number) ((Function1) extraCostCallback).invoke(pos)).doubleValue();
                if (cost < bestScore[0]) {
                    bestScore[0] = cost;
                    bestPos[0] = entry.toImmutablePos();
                }
            }
        );
        return bestPos[0];
    }

    private static boolean isValidStandCandidate(
        BlockPos candidatePos,
        BlockState state,
        BlockPos targetPos,
        Vec3 targetCenter,
        double maxReach,
        double maxReachSq,
        Set<?> excludedBlocks,
        Set<?> passthroughBlocks
    ) {
        double dx = (double) candidatePos.getX() + 0.5 - targetCenter.x;
        double dy = (double) candidatePos.getY() + 0.5 - targetCenter.y;
        double dz = (double) candidatePos.getZ() + 0.5 - targetCenter.z;
        if (dx * dx + dy * dy + dz * dz > maxReachSq) {
            return false;
        }
        if (state.getCollisionShape(MinecraftAccessor.getLevel(), candidatePos).isEmpty()
            || excludedBlocks.contains(candidatePos)
            || state.isAir()
            || state.getBlock() instanceof LeavesBlock
            || state.getBlock() instanceof RotatedPillarBlock) {
            return false;
        }
        if (!hasSafeFooting(candidatePos)) {
            return false;
        }
        Vec3 baseStand = state.getBlock() instanceof SlabBlock
            ? WorldUtils.centerOf(candidatePos)
            : WorldUtils.topCenterOf(candidatePos);
        double eyeOffset = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y
            - MinecraftAccessor.getPlayer().getY();
        Vec3 eyeFromCandidate = baseStand.add(0.0, eyeOffset, 0.0);
        BlockHitResult hit = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            eyeFromCandidate,
            targetCenter,
            false, false, false, false,
            (Function2) (pos, blockState) -> ForagingAxeManager.matchesItemSet(passthroughBlocks, (BlockPos) pos, (BlockState) blockState),
            48,
            null
        );
        return hit.getLocation().distanceTo(eyeFromCandidate) <= maxReach
            && Objects.equals(hit.getBlockPos(), targetPos);
    }

    private static boolean hasSafeFooting(BlockPos candidatePos) {
        if (!PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.topCenterOf(candidatePos))
            && !PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.centerOf(candidatePos))) {
            return false;
        }
        if (!PathGeometryHelper.INSTANCE.isDirectlyOverSurface(WorldUtils.topCenterOf(candidatePos))) {
            return false;
        }
        if (!PathGeometryHelper.INSTANCE.findAdjacentDropOffs(candidatePos).isEmpty()) {
            return false;
        }
        return !Objects.equals(WorldUtils.getLoadedBlockState(candidatePos).getBlock(), Blocks.SLIME_BLOCK);
    }

    private static int countNearbyHazards(BlockPos standPos) {
        Vec3 center = WorldUtils.centerOf(standPos);
        int cx = (int) center.x;
        int cy = (int) center.y;
        int cz = (int) center.z;
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        int[] count = new int[]{0};
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            cx - 3, cy - 3, cz - 3,
            cx + 3, cy + 3, cz + 3,
            entry -> {
                double dx = (double) entry.pos.getX() + 0.5 - center.x;
                double dy = (double) entry.pos.getY() + 0.5 - center.y;
                double dz = (double) entry.pos.getZ() + 0.5 - center.z;
                if (dx * dx + dy * dy + dz * dz <= 4.0
                    && (Objects.equals(entry.state.getBlock(), Blocks.WATER)
                        || Objects.equals(entry.state.getBlock(), Blocks.SLIME_BLOCK))) {
                    count[0]++;
                }
            }
        );
        return count[0];
    }

    public static Integer findBestAxeHotbarSlot() {
        int bestSlot = -1;
        double bestSweep = -1.0;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = MinecraftAccessor.getPlayer().getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof AxeItem) {
                double sweep = parseSweepStat(stack);
                if (sweep > bestSweep) {
                    bestSweep = sweep;
                    bestSlot = slot;
                }
            }
        }
        return bestSlot != -1 ? bestSlot : SkyBlockMenuHelper.INSTANCE.resolveCount(AXE_ID_FILTERS);
    }

    public static double parseSweepStat(ItemStack stack) {
        for (Object item : SkyBlockItemUtils.resolveItems(stack)) {
            String plain = StringsKt.trim(NebulaRuntime.parseTextSecondary((String) item)).toString();
            if (plain.startsWith("Sweep:")) {
                String rest = StringsKt.trim(StringsKt.removePrefix(plain, "Sweep:")).toString();
                String token = KotlinStdlib.splitStrings(rest, SPACE_DELIMITERS, false, 0, 6).get(0);
                Double parsed = StringsKt.toDoubleOrNull(token);
                return parsed != null ? parsed : -1.0;
            }
        }
        return -1.0;
    }

    public static List<TrajectoryPoint> simulateJumpTrajectory(Vec3 startPos, boolean jumpFromGround) {
        PlayerPhysicsSimulator sim = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
        sim.applyPlayer(MinecraftAccessor.getPlayer());
        sim.applyPosition(startPos);
        if (jumpFromGround) {
            sim.setSecondaryPosition(Vec3.ZERO);
            sim.setEnabled(true);
        }
        sim.setSecondaryFactor(0.0F);
        sim.setAlternateFactor(0.0F);
        sim.setInternalEnabled(false);
        double eyeHeight = MobHeadTextureUtil.resolveDistanceForPlayerPrimary(MinecraftAccessor.getPlayer());
        List<TrajectoryPoint> points = new ArrayList<>();
        points.add(new TrajectoryPoint(0, sim.getPosition(), sim.getPosition().add(0.0, eyeHeight, 0.0), true));
        boolean leftGround = false;
        for (int tick = 1; tick < 61; tick++) {
            sim.setExtendedEnabled(true);
            sim.processTargetExtended();
            points.add(new TrajectoryPoint(tick, sim.getPosition(), sim.getPosition().add(0.0, eyeHeight, 0.0), sim.isEnabled()));
            if (!sim.isEnabled()) {
                leftGround = true;
            } else if (leftGround) {
                break;
            }
        }
        return points;
    }

    public static List<HitPlan> computeAirborneHitPlans(List<?> trajectory, List<?> targetBlocks, double reach) {
        List<TrajectoryPoint> airborne = new ArrayList<>();
        for (Object item : trajectory) {
            TrajectoryPoint pt = (TrajectoryPoint) item;
            if (pt.getTick() > 0 && !pt.isOnGround()) {
                airborne.add(pt);
            }
        }
        if (airborne.isEmpty() || targetBlocks.isEmpty()) {
            return CollectionsKt.emptyList();
        }
        int apexIdx = findApexIndex(airborne);
        List<HitPlan> plans = new ArrayList<>();
        for (Object item : targetBlocks) {
            HitPlan plan = buildHitPlanForBlock(airborne, apexIdx, (BlockPos) item, reach);
            if (plan != null) {
                plans.add(plan);
            }
        }
        return plans;
    }

    private static int findApexIndex(List<TrajectoryPoint> airborne) {
        int bestIdx = 0;
        double bestY = airborne.get(0).getEyePos().y;
        for (int i = 1; i < airborne.size(); i++) {
            double y = airborne.get(i).getEyePos().y;
            if (y > bestY) {
                bestY = y;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static HitPlan buildHitPlanForBlock(
        List<TrajectoryPoint> airborne,
        int apexIdx,
        BlockPos targetBlock,
        double reach
    ) {
        int[] sampleOffsets = new int[]{apexIdx, apexIdx - 2, apexIdx + 2};
        Vec3 bestAimPoint = null;
        IntRange bestWindow = null;
        int bestWindowCount = -1;
        for (int sampleIdx : sampleOffsets) {
            if (sampleIdx < 0 || sampleIdx >= airborne.size()) {
                continue;
            }
            Vec3 aimPoint = ForagingAxeManager.INSTANCE.resolvePosition(
                targetBlock, airborne.get(sampleIdx).getEyePos(), reach, null
            );
            if (aimPoint == null) {
                continue;
            }
            IntRange window = computeVisibleWindow(airborne, apexIdx, targetBlock, aimPoint, reach);
            if (window == null) {
                continue;
            }
            int count = CollectionsKt.count(window);
            if (count > bestWindowCount) {
                bestWindowCount = count;
                bestWindow = window;
                bestAimPoint = aimPoint;
            }
        }
        if (bestWindow == null || bestWindowCount < 3) {
            return null;
        }
        return new HitPlan(targetBlock, bestAimPoint, bestWindowCount, airborne.get(bestWindow.getFirst()).getTick());
    }

    private static IntRange computeVisibleWindow(
        List<TrajectoryPoint> airborne,
        int seedIdx,
        BlockPos targetBlock,
        Vec3 aimPoint,
        double reach
    ) {
        if (!canSeePointOnBlock(airborne.get(seedIdx).getEyePos(), aimPoint, targetBlock, reach)) {
            return null;
        }
        int start = seedIdx;
        while (start > 0 && canSeePointOnBlock(airborne.get(start - 1).getEyePos(), aimPoint, targetBlock, reach)) {
            start--;
        }
        int end = seedIdx;
        while (end < airborne.size() - 1 && canSeePointOnBlock(airborne.get(end + 1).getEyePos(), aimPoint, targetBlock, reach)) {
            end++;
        }
        return new IntRange(start, end);
    }

    public static boolean canSeePointOnBlock(Vec3 eyePos, Vec3 aimPoint, BlockPos targetBlock, double reach) {
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            eyePos,
            Rotation.COMPANION.resolveRotationSecondary(aimPoint, eyePos),
            reach,
            false, false, false, false, null, 240, null
        );
        return hit.getType() == HitResult.Type.BLOCK && Objects.equals(hit.getBlockPos(), targetBlock);
    }

    public static Vec3 resolveAimPointOnBlock(BlockPos pos, Vec3 eyePos, double reach, Vec3 preferredPoint) {
        if (preferredPoint != null && canSeePointOnBlock(eyePos, preferredPoint, pos, reach)) {
            return preferredPoint;
        }
        Rotation rot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, pos, reach, eyePos,
            false, false, false, false, false, true, false, null, 1784, null
        );
        if (rot == null) {
            return null;
        }
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, rot, reach,
            false, false, false, false, null, 240, null
        );
        return hit.getType() == HitResult.Type.BLOCK && Objects.equals(hit.getBlockPos(), pos) ? hit.getLocation() : null;
    }

    public static NamedSettingOption resolveTravelRoute(SkyBlockProfileTracker.Stage targetStage, String targetSubArea) {
        SkyBlockProfileTracker.Stage currentStage = SkyBlockProfileTracker.INSTANCE.getEntry();
        String currentSubArea = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        if (currentStage != targetStage) {
            ForagingMacroFeature.INSTANCE.applyLabel(
                "Foraging: Warping from " + currentStage.getSecondaryText() + " to " + targetStage.getSecondaryText()
            );
            return createIslandWarpRoute(targetStage);
        }
        if (currentStage == SkyBlockProfileTracker.Stage.THE_PARK && targetSubArea != null) {
            NamedSettingOption parkRoute = buildParkJumpPadRoute(currentSubArea, targetSubArea);
            if (parkRoute != null) {
                ForagingMacroFeature.INSTANCE.applyLabel("Foraging: Walking from " + currentSubArea + " to " + targetSubArea + " in The Park");
            }
            return parkRoute;
        }
        if (currentStage == SkyBlockProfileTracker.Stage.HUB && targetSubArea != null) {
            return new SimpleRoute("Foraging_To_Hub", CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-145, 72, -24))));
        }
        if (currentStage == SkyBlockProfileTracker.Stage.GALATEA || currentStage == SkyBlockProfileTracker.Stage.TORRHUS_CANYON) {
            return createIslandWarpRoute(currentStage);
        }
        return null;
    }

    private static NamedSettingOption createIslandWarpRoute(SkyBlockProfileTracker.Stage stage) {
        return switch (stage) {
            case HUB -> new WarpRoute("Foraging_To_Hub", "hub", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList());
            case THE_PARK -> new WarpRoute("Foraging_To_Park", "park", SkyBlockProfileTracker.Stage.THE_PARK, CollectionsKt.emptyList());
            case GALATEA -> new WarpRoute("Foraging_To_Galatea", "galatea", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.emptyList());
            case TORRHUS_CANYON -> new WarpRoute("Foraging_To_Torrhus", "torrhus", SkyBlockProfileTracker.Stage.TORRHUS_CANYON, CollectionsKt.emptyList());
            default -> null;
        };
    }

    private static NamedSettingOption buildParkJumpPadRoute(String fromArea, String toArea) {
        if (Objects.equals(toArea, "Jungle Island") && ForagingMacroFeature.INSTANCE.getJungleWarpUnlocked()) {
            WaitForPositionWaypoint arrival = new WaitForPositionWaypoint(
                new BlockPos(-467, 121, -34), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS), null, false, 24, null
            );
            return new WarpRoute("Foraging_To_Jungle_Island", "jungle", SkyBlockProfileTracker.Stage.THE_PARK, CollectionsKt.listOf(arrival));
        }
        int fromIdx = findParkIslandIndex(fromArea);
        int toIdx = findParkIslandIndex(toArea);
        if (fromIdx == -1 || toIdx == -1 || fromIdx == toIdx) {
            return null;
        }
        List<RouteWaypoint> waypoints = new ArrayList<>();
        int step = fromIdx < toIdx ? 1 : -1;
        for (int i = fromIdx; i != toIdx; i += step) {
            ForagingIslandData data = PARK_ISLANDS.get(i).getSecond();
            BlockPos pad = step > 0 ? data.getForwardPad() : data.getBackwardPad();
            BlockPos dest = step > 0 ? data.getForwardDestination() : data.getBackwardDestination();
            if (pad == null || dest == null) {
                return null;
            }
            waypoints.add(new WalkWaypoint(pad, null, null, null, 0.0, 30, null));
            waypoints.add(new WaitForPositionWaypoint(dest, 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS), null, false, 24, null));
        }
        return new SimpleRoute("Foraging_Park_" + fromArea + "_to_" + toArea, waypoints);
    }

    private static int findParkIslandIndex(String area) {
        if (area == null) {
            return -1;
        }
        for (int i = 0; i < PARK_ISLANDS.size(); i++) {
            if (StringsKt.contains(area, PARK_ISLANDS.get(i).getFirst(), true)) {
                return i;
            }
        }
        return -1;
    }

    public static Mode executeRightClickThrow(
        ForagingAxeManager manager,
        BlockPos targetPos,
        CooldownTimer cooldownTimer,
        Cache<Object, Object> attemptCache,
        int maxAttempts,
        boolean clickWhenObstructed
    ) {
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        Vec3 adjustedAim = manager.resolvePosition(targetPos);
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Rotation desiredRot = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, adjustedAim, null, 2, null).getRotationAlt();
        float tolerance = RangesKt.coerceAtMost((float) Math.toDegrees(Math.atan2(0.25, eyePos.distanceTo(adjustedAim))), 2.0F);
        float delta = desiredRot.computeDistance(Rotation.COMPANION.getRotationSecondary());
        logThrowStatus(targetPos, adjustedAim, eyePos, delta, tolerance, cooldownTimer);
        if (delta > tolerance && !RotationController.INSTANCE.isRunning()) {
            requestThrowRotation(targetPos, desiredRot, delta, tolerance);
        }
        if (RotationController.INSTANCE.isRunning()) {
            ForagingMacroFeature.INSTANCE.applyLabel("RightClickAttack: still rotating target=" + targetPos + " currentDelta=" + NebulaRuntime.formatTextAlt(delta));
            return Mode.ROTATING;
        }
        if (!cooldownTimer.hasElapsed(false)) {
            return Mode.WAITING;
        }
        return fireThrowOrHandleObstruction(targetPos, eyePos, delta, cooldownTimer, attemptCache, maxAttempts, clickWhenObstructed);
    }

    private static void logThrowStatus(
        BlockPos targetPos,
        Vec3 adjustedAim,
        Vec3 eyePos,
        float delta,
        float tolerance,
        CooldownTimer cooldownTimer
    ) {
        ForagingMacroFeature.INSTANCE.applyLabel(
            "RightClickAttack: target=" + targetPos
                + " adjusted=" + NebulaRuntime.resolveTextEntry(adjustedAim)
                + " eye=" + NebulaRuntime.resolveTextEntry(eyePos)
                + " currentDelta=" + NebulaRuntime.formatTextAlt(delta)
                + " tolerance=" + NebulaRuntime.formatTextAlt(tolerance)
                + " rotating=" + RotationController.INSTANCE.isRunning()
                + " cooldownReady=" + cooldownTimer.hasElapsed(false)
                + " usePressed=" + MinecraftAccessor.getInstance().options.keyUse.isDown()
                + " useTimes=" + InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyUse)
        );
    }

    private static void requestThrowRotation(BlockPos targetPos, Rotation desiredRot, float delta, float tolerance) {
        Number mult = ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier();
        ForagingMacroFeature.INSTANCE.applyLabel(
            "RightClickAttack: requesting rotation target=" + targetPos
                + " currentDelta=" + NebulaRuntime.formatTextAlt(delta) + " durationMod=" + mult
        );
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ViewAim(desiredRot, tolerance, tolerance * 2.0F),
            new AimSettings(mult.doubleValue(), true, false),
            false, 4, null
        );
    }

    private static Mode fireThrowOrHandleObstruction(
        BlockPos targetPos,
        Vec3 eyePos,
        float delta,
        CooldownTimer cooldownTimer,
        Cache<Object, Object> attemptCache,
        int maxAttempts,
        boolean clickWhenObstructed
    ) {
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            eyePos,
            Rotation.COMPANION.getRotationSecondary(),
            eyePos.distanceTo(WorldUtils.centerOf(targetPos)) + 2.0,
            false, false, false, false, null, 224, null
        );
        if (hit.getType() == HitResult.Type.BLOCK && !Objects.equals(hit.getBlockPos(), targetPos)) {
            String prefix = clickWhenObstructed
                ? "RightClickAttack: ray obstructed but clicking anyway target="
                : "RightClickAttack: ray obstructed, not clicking target=";
            ForagingMacroFeature.INSTANCE.applyLabel(
                prefix + targetPos
                    + " hitType=" + hit.getType()
                    + " hitBlock=" + hit.getBlockPos()
                    + " hitSide=" + hit.getDirection()
                    + " hitPos=" + NebulaRuntime.resolveTextEntry(hit.getLocation())
                    + " eye=" + NebulaRuntime.resolveTextEntry(eyePos)
                    + " currentDelta=" + NebulaRuntime.formatTextAlt(delta)
            );
            if (!clickWhenObstructed) {
                return Mode.OBSTRUCTED;
            }
        }
        cooldownTimer.reset();
        InputController.INSTANCE.rightClick();
        Integer prev = (Integer) attemptCache.getIfPresent(targetPos);
        int attempts = (prev != null ? prev : 0) + 1;
        attemptCache.put(targetPos, attempts);
        ForagingMacroFeature.INSTANCE.applyLabel(
            "RightClickAttack: clicked target=" + targetPos + " attempts=" + attempts + "/" + maxAttempts
                + " hitType=" + hit.getType() + " hitBlock=" + hit.getBlockPos()
                + " hitSide=" + hit.getDirection() + " hitPos=" + NebulaRuntime.resolveTextEntry(hit.getLocation())
                + " usePressed=" + MinecraftAccessor.getInstance().options.keyUse.isDown()
                + " useTimes=" + InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyUse)
        );
        if (attempts >= maxAttempts) {
            attemptCache.invalidate(targetPos);
            ForagingMacroFeature.INSTANCE.applyLabel("RightClickAttack: max attempts reached target=" + targetPos + " attempts=" + attempts + "/" + maxAttempts);
            return Mode.MAX_ATTEMPTS;
        }
        return Mode.CLICKED;
    }
}
