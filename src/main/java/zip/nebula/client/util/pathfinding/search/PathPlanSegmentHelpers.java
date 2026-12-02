package zip.nebula.client.util.pathfinding.search;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.GroupingKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.aotv.AotvChainExecutor;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PlayerPostureState;
import zip.nebula.client.util.pathfinding.engine.ReplanContext;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

/** Package-private segment inspection, mana validation, replanning, and formatting helpers for {@link PathPlanExecutorTasks}. */
final class PathPlanSegmentHelpers {
    private static final String[] TELEPORT_WEAPONS = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};

    private PathPlanSegmentHelpers() {
    }

    static boolean isPlan(PathPlanExecutor self, PathPlan pathPlan, Function1 callback) {
        PathPlanner.Target target = PathPlanExecutor.travelModeGrouping;
        if (target == null || !supportsWalkFallbackOnNoMana(target)) {
            return false;
        }

        int aotvCount = countAotvTeleports(pathPlan);
        int etherwarpCount = countEtherwarpTeleports(pathPlan);
        if (aotvCount == 0 && etherwarpCount == 0) {
            return false;
        }

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }

        Integer hotbarSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(TELEPORT_WEAPONS);
        if (hotbarSlot == null) {
            return false;
        }

        etherwarpCount = hotbarSlot.intValue();
        ItemStack weaponStack = player.getInventory().getItem(etherwarpCount);
        Integer requiredMana = computeRequiredTeleportMana(weaponStack, aotvCount, etherwarpCount);
        if (requiredMana == null || !ActionBarStatsParser.INSTANCE.isCount(requiredMana.intValue())) {
            return false;
        }

        int remainingMana = ActionBarStatsParser.INSTANCE.getCountPrimary();
        PathfinderSessionLogger.INSTANCE.applyText(
            "Plan needs " + requiredMana + " mana for " + aotvCount + " Instant Transmissions and "
                + etherwarpCount + " etherwarps, " + remainingMana + " left"
        );
        PathPlanExecutor.TravelMode[] disabledModes = new PathPlanExecutor.TravelMode[]{
            PathPlanExecutor.TravelMode.ETHERWARP,
            PathPlanExecutor.TravelMode.AOTV
        };
        self.handleItems(CollectionsKt.listOf(disabledModes), "Not enough mana for the plan's teleports", callback);
        return true;
    }

    private static boolean supportsWalkFallbackOnNoMana(PathPlanner.Target target) {
        PathfindingEngine.FallbackAction noManaAction = PathPlanExecutor.activePlanSession != null
            ? PathPlanExecutor.activePlanSession.getNoMana()
            : null;
        if (noManaAction != PathfindingEngine.FallbackAction.WALK || !target.getStages().isEmpty()) {
            return false;
        }
        PathTravelModes modes = target.getModes();
        return modes.isWalk() || modes.isWalkAtEnd() || modes.isFly();
    }

    private static int countAotvTeleports(PathPlan pathPlan) {
        int total = 0;
        for (Object item : pathPlan.getSegments()) {
            if (item instanceof PathSegment.Aotv aotv && aotv.getTeleports() != null) {
                total += aotv.getTeleports().size();
            }
        }
        return total;
    }

    private static int countEtherwarpTeleports(PathPlan pathPlan) {
        int total = 0;
        for (Object item : pathPlan.getSegments()) {
            if (item instanceof PathSegment.Etherwarp etherwarp && etherwarp.getTeleports() != null) {
                total += etherwarp.getTeleports().size();
            }
        }
        return total;
    }

    private static Integer computeRequiredTeleportMana(ItemStack weaponStack, int aotvCount, int etherwarpCount) {
        int aotvCost = 0;
        if (aotvCount > 0) {
            Integer resolved = SkyBlockItemUtils.resolveCount(weaponStack, true);
            if (resolved == null) {
                return null;
            }
            aotvCost = resolved.intValue();
        }

        int etherwarpCost = 0;
        if (etherwarpCount > 0) {
            Integer resolved = SkyBlockItemUtils.applyWithDefaults(weaponStack, false, 1, null);
            if (resolved == null) {
                return null;
            }
            etherwarpCost = resolved.intValue();
        }

        return Integer.valueOf(aotvCount * aotvCost + etherwarpCount * etherwarpCost);
    }

    static AotvChainExecutor.Settings resolveTravelModeGrouping(
        PathPlanExecutor self,
        PathSegment.Aotv aotv,
        PathfindingEngine.Settings settings,
        int idx,
        int offset
    ) {
        List segments = PathPlanExecutor.plan != null && PathPlanExecutor.plan.getSegments() != null
            ? PathPlanExecutor.plan.getSegments()
            : CollectionsKt.emptyList();
        boolean isLastSegment = idx == CollectionsKt.getLastIndex(segments);
        int teleportDistance = PathPlanner.INSTANCE.getTeleportDistance();
        boolean allowFly = isFlyEnabledOnCurrentTarget();
        Vec3 goalPosition = resolveAotvGoalPosition(aotv);
        boolean endsIntoWalkOrGoal = isLastSegment || CollectionsKt.getOrNull(segments, idx + 1) instanceof PathSegment.Walk;
        BlockPos nextEtherwarpTarget = resolveNextEtherwarpTarget(segments, idx);
        List blacklistedRegions = CollectionsKt.plus(
            settings.getBlacklistedAreas(),
            SpatialRegion.FACTORY.getIslandExclusionRegions()
        );

        Function2 onComplete = (number, boolVal) -> PathPlanExecutor.handlePlanExecutor(
            offset, KotlinReflectBridge.unboxInt(number), ((Boolean) boolVal).booleanValue()
        );
        Function1 onFail = str -> PathPlanExecutor.handleText(offset, (String) str);
        Function1 onStep = vec -> PathPlanExecutor.handlePosition(offset, (Vec3) vec);
        Function3 onReplan = (vec, str, boolVal) -> PathPlanExecutor.collectItems(
            offset, (Vec3) vec, (String) str, ((Boolean) boolVal).booleanValue()
        );

        return new AotvChainExecutor.Settings(
            teleportDistance,
            isLastSegment,
            goalPosition,
            endsIntoWalkOrGoal,
            nextEtherwarpTarget,
            settings.getAotv().getRotationDurationModifier(),
            settings.getAotv().getDelayMillis(),
            blacklistedRegions,
            allowFly,
            onComplete,
            onFail,
            onStep,
            onReplan
        );
    }

    private static boolean isFlyEnabledOnCurrentTarget() {
        if (PathPlanExecutor.travelModeGrouping == null) {
            return false;
        }
        PathTravelModes modes = PathPlanExecutor.travelModeGrouping.getModes();
        return modes != null && modes.isFly();
    }

    private static Vec3 resolveAotvGoalPosition(PathSegment.Aotv aotv) {
        if (PathPlanExecutor.travelModeGrouping != null && PathPlanExecutor.travelModeGrouping.getGoal() != null) {
            return PathPlanExecutor.travelModeGrouping.getGoal();
        }
        return ((AotvTeleport) CollectionsKt.last(aotv.getTeleports())).getFeet();
    }

    private static BlockPos resolveNextEtherwarpTarget(List segments, int idx) {
        Object nextSegment = CollectionsKt.getOrNull(segments, idx + 1);
        if (!(nextSegment instanceof PathSegment.Etherwarp etherwarp) || etherwarp.getTeleports() == null) {
            return null;
        }
        EtherwarpTeleport firstTeleport = (EtherwarpTeleport) CollectionsKt.firstOrNull(etherwarp.getTeleports());
        return firstTeleport != null ? firstTeleport.getTarget() : null;
    }

    static boolean hasPlanExecutorNow(PathPlanExecutor self) {
        List segments = PathPlanExecutor.plan != null ? PathPlanExecutor.plan.getSegments() : null;
        if (segments == null) {
            return false;
        }

        Object currentObj = CollectionsKt.getOrNull(segments, PathPlanExecutor.counter);
        Object nextObj = CollectionsKt.getOrNull(segments, PathPlanExecutor.counter + 1);
        if (!(currentObj instanceof PathSegment.Walk walk) || !(nextObj instanceof PathSegment.Aotv aotv)) {
            return false;
        }

        List teleports = aotv.getTeleports();
        AotvTeleport firstTeleport = teleports != null ? (AotvTeleport) CollectionsKt.firstOrNull(teleports) : null;
        PathPoint lastWalkPoint = (PathPoint) CollectionsKt.lastOrNull(walk.getPoints());
        Vec3 endFeet = lastWalkPoint != null ? lastWalkPoint.getFeet() : null;
        if (firstTeleport == null || endFeet == null) {
            return false;
        }

        Vec3 approachFeet = findWalkApproachOrigin(walk.getPoints(), endFeet);
        Vec3 walkHeading = new Vec3(endFeet.x - approachFeet.x, 0.0, endFeet.z - approachFeet.z);
        Vec3 lookVec = firstTeleport.getRotation().getPosition();
        Vec3 horizLook = new Vec3(lookVec.x, 0.0, lookVec.z);
        if (horizLook.length() < 0.3) {
            return true;
        }
        return walkHeading.length() > 0.001
            && walkHeading.dot(horizLook) >= walkHeading.length() * horizLook.length() * PathPlanExecutor.THRESHOLD;
    }

    private static Vec3 findWalkApproachOrigin(List points, Vec3 endFeet) {
        ListIterator iterator = points.listIterator(points.size());
        while (iterator.hasPrevious()) {
            PathPoint candidate = (PathPoint) iterator.previous();
            if (Math.hypot(candidate.getFeet().x - endFeet.x, candidate.getFeet().z - endFeet.z) < 3.0) {
                continue;
            }
            Vec3 candidateFeet = candidate.getFeet();
            return candidateFeet != null ? candidateFeet : ((PathPoint) CollectionsKt.first(points)).getFeet();
        }
        return ((PathPoint) CollectionsKt.first(points)).getFeet();
    }

    static String formatTextSecondary(PathPlanExecutor self, PathSegment pathSegment) {
        return switch ((Object) pathSegment) {
            case PathSegment.Walk walk -> formatWalkSegment(self, walk);
            case PathSegment.Fly fly -> formatFlySegment(self, fly);
            case PathSegment.Etherwarp etherwarp -> "etherwarp "
                + etherwarp.getTeleports().size()
                + " teleports: "
                + KotlinStringUtils.joinToString(
                    etherwarp.getTeleports(),
                    ", ",
                    teleport -> PathPlanExecutor.formatCharSequence((EtherwarpTeleport) teleport)
                );
            case PathSegment.Aotv aotv -> "aotv "
                + aotv.getTeleports().size()
                + ": "
                + KotlinStringUtils.joinToString(
                    aotv.getTeleports(),
                    ", ",
                    teleport -> PathPlanExecutor.formatCharSequenceAlt((AotvTeleport) teleport)
                );
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    private static String formatWalkSegment(PathPlanExecutor self, PathSegment.Walk walk) {
        List rawPoints = walk.getRaw();
        ArrayList<Vec3> rawFeet = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawPoints, 10));
        for (Object item : rawPoints) {
            rawFeet.add(((PathPoint) item).getFeet());
        }

        String blocksText = String.format("%.1f", self.resolveItems(rawFeet));
        String startText = formatEndpointFeet(self, (PathPoint) CollectionsKt.firstOrNull(walk.getPoints()));
        String endText = formatEndpointFeet(self, (PathPoint) CollectionsKt.lastOrNull(walk.getPoints()));
        return "walk " + rawPoints.size() + " surfaces, " + blocksText + " blocks, " + startText + " to " + endText;
    }

    private static String formatEndpointFeet(PathPlanExecutor self, PathPoint point) {
        if (point == null || point.getFeet() == null) {
            return null;
        }
        return self.formatTextAlt(point.getFeet());
    }

    private static String formatFlySegment(PathPlanExecutor self, PathSegment.Fly fly) {
        List points = fly.getPoints();
        String blocksText = String.format("%.1f", self.resolveItems(points));
        Vec3 endPoint = (Vec3) CollectionsKt.lastOrNull(points);
        String endText = endPoint != null ? self.formatTextAlt(endPoint) : null;
        String takeoffSuffix = fly.isTakeoff() ? ", takes off" : "";
        String landSuffix = fly.isLand() ? ", lands" : "";
        return "fly " + points.size() + " points, " + blocksText + " blocks to " + endText + takeoffSuffix + landSuffix;
    }

    static List collectItems(PathPlanExecutor self, Vec3 vec, String reason, boolean onGround) {
        PathPlanner.Target target = PathPlanExecutor.travelModeGrouping;
        PathfindingEngine.Settings settings = PathPlanExecutor.activePlanSession;
        if (target == null || settings == null) {
            return null;
        }

        if (self.hasPlanExecutor()) {
            logGoalReachedOnOffspotTeleport(self);
            self.updatePlanExecutorFallback();
            return null;
        }

        if (PathPlanExecutor.pathReplanCoordinator == null) {
            return null;
        }

        PlayerPostureState posture = resolvePlayerPosture(isPlayerFlying(), onGround);
        ReplanContext context = new ReplanContext(
            vec,
            posture,
            PathPlanExecutor.counter,
            Rotation.COMPANION.getRotationSecondary()
        );
        PathPlan replan = PathPlanExecutor.pathReplanCoordinator.resolvePlan(target, settings, "teleports " + reason, context);
        if (replan == null || !replan.isFound()) {
            return null;
        }

        Object firstSegment = CollectionsKt.firstOrNull(replan.getSegments());
        if (!(firstSegment instanceof PathSegment.Aotv aotv)) {
            return null;
        }

        PathPlanExecutor.plan = replan;
        PathPlanExecutor.counter = 0;
        PathPlanExecutor.activeCounter = 0;
        return aotv.getTeleports();
    }

    private static void logGoalReachedOnOffspotTeleport(PathPlanExecutor self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 pos = player != null ? player.position() : null;
        String posText = pos != null ? self.formatTextAlt(pos) : null;
        PathfinderSessionLogger.INSTANCE.applyText(
            "On the goal at " + posText + " as the teleports went off their spots: done"
        );
    }

    static boolean isPlayerFlying() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        Abilities abilities = player.getAbilities();
        return abilities != null && abilities.flying;
    }

    private static PlayerPostureState resolvePlayerPosture(boolean flying, boolean onGround) {
        if (flying) {
            return PlayerPostureState.FLYING;
        }
        return onGround ? PlayerPostureState.STANDING : PlayerPostureState.FALLING;
    }

    static Vec3 resolvePosition(PathPlanExecutor self) {
        List segments = PathPlanExecutor.plan != null ? PathPlanExecutor.plan.getSegments() : null;
        if (segments == null) {
            return null;
        }

        Object currentSegment = CollectionsKt.getOrNull(segments, PathPlanExecutor.counter);
        if (!(currentSegment instanceof PathSegment.Walk walk)) {
            return null;
        }

        PathSegment nextSegment = (PathSegment) CollectionsKt.getOrNull(segments, PathPlanExecutor.counter + 1);
        return switch ((Object) nextSegment) {
            case PathSegment.Etherwarp etherwarp -> resolveEtherwarpLookVector(etherwarp);
            case PathSegment.Aotv aotv -> resolveAotvLookVector(walk, aotv);
            case null, default -> null;
        };
    }

    private static Vec3 resolveEtherwarpLookVector(PathSegment.Etherwarp etherwarp) {
        EtherwarpTeleport firstTeleport = (EtherwarpTeleport) CollectionsKt.firstOrNull(etherwarp.getTeleports());
        if (firstTeleport == null) {
            return null;
        }
        double dist = firstTeleport.getEye().distanceTo(WorldUtils.centerOf(firstTeleport.getTarget()));
        return firstTeleport.getEye().add(firstTeleport.getRotation().getPosition().scale(dist));
    }

    private static Vec3 resolveAotvLookVector(PathSegment.Walk walk, PathSegment.Aotv aotv) {
        AotvTeleport firstTeleport = (AotvTeleport) CollectionsKt.firstOrNull(aotv.getTeleports());
        PathPoint lastPoint = (PathPoint) CollectionsKt.lastOrNull(walk.getPoints());
        Vec3 feet = lastPoint != null ? lastPoint.getFeet() : null;
        if (firstTeleport == null || feet == null) {
            return null;
        }
        Vec3 eyePos = feet.add(0.0, 1.62, 0.0);
        return eyePos.add(firstTeleport.getRotation().getPosition().scale((double) PathPlanner.INSTANCE.getTeleportDistance()));
    }

    static String formatText(PathPlanExecutor self, PathPlan pathPlan) {
        Map countsByMode = GroupingKt.eachCount(new PathPlanExecutor.TravelModeGrouping(pathPlan.getSegments()));
        PlanMix mix = pathPlan.getMix();
        Pair[] allEntries = new Pair[]{
            TuplesKt.to("walk", mix.getWalk()),
            TuplesKt.to("fly", mix.getFly()),
            TuplesKt.to("etherwarp", mix.getEtherwarp()),
            TuplesKt.to("aotv", mix.getAotv())
        };

        ArrayList<Pair> activeEntries = new ArrayList<>();
        for (Pair entry : allEntries) {
            String key = (String) entry.component1();
            float share = ((Number) entry.component2()).floatValue();
            if (share > 0.0F || countsByMode.containsKey(key)) {
                activeEntries.add(entry);
            }
        }

        String summary = KotlinStringUtils.joinToString(
            activeEntries,
            ", ",
            pair -> PathPlanExecutor.formatCharSequence(countsByMode, (Pair) pair)
        );
        String prefix = summary.isEmpty() ? "nothing" : summary;
        ModeWeights weights = resolveActiveModeWeights();
        return prefix
            + ", weights walk " + weights.getWalk()
            + ", aotv " + weights.getAotv()
            + ", etherwarp " + weights.getEtherwarp()
            + ", shortcut " + weights.getWarpAtEnd()
            + ", fly " + weights.getFly();
    }

    private static ModeWeights resolveActiveModeWeights() {
        if (PathPlanExecutor.activePlanSession != null && PathPlanExecutor.activePlanSession.getWeights() != null) {
            return PathPlanExecutor.activePlanSession.getWeights();
        }
        return ModeWeights.COMPANION.getDefault();
    }
}
