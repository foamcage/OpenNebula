package zip.nebula.client.feature.rift.sungecko;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.rift.SunGeckoMacroFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class SunGeckoCombatHelper {

    private SunGeckoCombatHelper() {
    }

    public static SunGeckoHelperFeature.ArenaBuffOrb selectComboOrb(
        SunGeckoArenaMap arenaMap,
        RemotePlayer remotePlayer,
        boolean inMeleeRange
    ) {
        double maxOrbDistance = computeMaxComboOrbDistance(remotePlayer, inMeleeRange);
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List candidateOrbs = new ArrayList();
        for (Object item : SunGeckoHelperFeature.INSTANCE.getItems()) {
            SunGeckoHelperFeature.ArenaBuffOrb orb = (SunGeckoHelperFeature.ArenaBuffOrb) item;
            if (orb.getArenaBuffType() == SunGeckoHelperFeature.ArenaBuffType.COMBO
                && WorldUtils.horizontalDistance(orb.getArmorStand().position(), playerPos) <= maxOrbDistance) {
                candidateOrbs.add(orb);
            }
        }
        if (candidateOrbs.isEmpty()) {
            return null;
        }
        Map reachableCosts = SunGeckoArenaNavigator.getReachableCostsDefault(SunGeckoArenaNavigator.INSTANCE, null, 1, null);
        Map orbCosts = mapOrbCosts(arenaMap, candidateOrbs, reachableCosts, true);
        return findCheapestWithinBudget(candidateOrbs, orbCosts, maxOrbDistance);
    }

    private static double computeMaxComboOrbDistance(RemotePlayer remotePlayer, boolean inMeleeRange) {
        Integer comboTicks = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
        if (remotePlayer == null) {
            return comboTicks != null ? (double) (comboTicks.intValue() - 10) * 0.22 : 0.0;
        }
        double urgentComboBonus = !inMeleeRange && comboTicks != null && comboTicks <= 40
            ? (double) comboTicks.intValue() * 0.22
            : 0.0;
        double healthFactor = 20.0 * (double) remotePlayer.getHealth() / MobHeadTextureUtil.resolveDistanceForEntityPrimary(remotePlayer);
        return Math.max(6.0, Math.max(healthFactor, urgentComboBonus));
    }

    public static SunGeckoHelperFeature.ArenaBuffOrb selectEscapeZoneOrb(SunGeckoArenaMap arenaMap, BlockPos pos) {
        Long earliestTicksLeft = findEarliestHazardTicksRemaining(pos);
        if (earliestTicksLeft == null) {
            return null;
        }
        double costBudget = (double) earliestTicksLeft.longValue() * 0.22 / 2.0;
        Map clearCosts = SunGeckoArenaNavigator.INSTANCE.getReachableCosts(SunGeckoArenaNavigator.RouteMode.CLEAR);
        List allOrbs = SunGeckoHelperFeature.INSTANCE.getItems();
        Map orbCosts = mapOrbCosts(arenaMap, allOrbs, clearCosts, false);
        List affordableOrbs = new ArrayList();
        for (Object item : allOrbs) {
            SunGeckoHelperFeature.ArenaBuffOrb orb = (SunGeckoHelperFeature.ArenaBuffOrb) item;
            if (((Number) MapsKt.getValue(orbCosts, orb)).doubleValue() <= costBudget) {
                affordableOrbs.add(orb);
            }
        }
        for (Object rawType : SunGeckoCombatController.ACTIVE_ITEMS) {
            SunGeckoHelperFeature.ArenaBuffType desiredType = (SunGeckoHelperFeature.ArenaBuffType) rawType;
            SunGeckoHelperFeature.ArenaBuffOrb chosen = findCheapestByType(affordableOrbs, orbCosts, desiredType);
            if (chosen != null) {
                return chosen;
            }
        }
        return null;
    }

    private static Long findEarliestHazardTicksRemaining(BlockPos pos) {
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        Iterator it = SunGeckoHelperFeature.INSTANCE.collectItems(pos).iterator();
        if (!it.hasNext()) {
            return null;
        }
        long minRemaining = ((SunGeckoHelperFeature.HazardZoneBox) it.next()).getLastTimestamp() - gameTime;
        while (it.hasNext()) {
            long remaining = ((SunGeckoHelperFeature.HazardZoneBox) it.next()).getLastTimestamp() - gameTime;
            if (remaining < minRemaining) {
                minRemaining = remaining;
            }
        }
        return minRemaining;
    }

    private static Map mapOrbCosts(SunGeckoArenaMap arenaMap, Iterable orbs, Map reachableCosts, boolean requireSafeMargin) {
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(orbs, 10)), 16);
        Map costMap = new LinkedHashMap(capacity);
        for (Object item : orbs) {
            SunGeckoHelperFeature.ArenaBuffOrb orb = (SunGeckoHelperFeature.ArenaBuffOrb) item;
            BlockPos orbNode = arenaMap.resolveBlockPosNow(orb.getArmorStand().position());
            double cost = Double.MAX_VALUE;
            if (orbNode != null && (!requireSafeMargin || SunGeckoArenaNavigator.INSTANCE.isTileSafeWithMargin(orbNode))) {
                Double found = (Double) reachableCosts.get(orbNode);
                if (found != null) {
                    cost = found;
                }
            }
            costMap.put(orb, cost);
        }
        return costMap;
    }

    private static SunGeckoHelperFeature.ArenaBuffOrb findCheapestWithinBudget(List orbs, Map orbCosts, double maxCost) {
        SunGeckoHelperFeature.ArenaBuffOrb bestOrb = null;
        double bestCost = Double.MAX_VALUE;
        for (Object item : orbs) {
            SunGeckoHelperFeature.ArenaBuffOrb orb = (SunGeckoHelperFeature.ArenaBuffOrb) item;
            double cost = ((Number) MapsKt.getValue(orbCosts, orb)).doubleValue();
            if (cost <= maxCost && cost < bestCost) {
                bestCost = cost;
                bestOrb = orb;
            }
        }
        return bestOrb;
    }

    private static SunGeckoHelperFeature.ArenaBuffOrb findCheapestByType(
        List orbs,
        Map orbCosts,
        SunGeckoHelperFeature.ArenaBuffType type
    ) {
        SunGeckoHelperFeature.ArenaBuffOrb bestOrb = null;
        double bestCost = Double.MAX_VALUE;
        for (Object item : orbs) {
            SunGeckoHelperFeature.ArenaBuffOrb orb = (SunGeckoHelperFeature.ArenaBuffOrb) item;
            if (orb.getArenaBuffType() != type) {
                continue;
            }
            double cost = ((Number) MapsKt.getValue(orbCosts, orb)).doubleValue();
            if (cost < bestCost) {
                bestCost = cost;
                bestOrb = orb;
            }
        }
        return bestOrb;
    }

    public static void aimAtGecko(RemotePlayer remotePlayer) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        double idealHeight = findClosestAimHeight(eyePos, remotePlayer);
        if (Math.abs(SunGeckoCombatController.threshold - idealHeight) > 0.4
            || !hasClearAimLine(eyePos, remotePlayer, SunGeckoCombatController.threshold)) {
            Double visibleHeight = findVisibleAimHeight(eyePos, remotePlayer, idealHeight);
            SunGeckoCombatController.threshold = visibleHeight != null ? visibleHeight : idealHeight;
        }
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new EntityAim(remotePlayer, SunGeckoCombatController.threshold, MinecraftAccessor.getPlayer().entityInteractionRange()),
            SunGeckoMacroFeature.INSTANCE.getRotationOptions(),
            false,
            4,
            null
        );
        SunGeckoCombatController.moveTrigger = null;
    }

    private static double findClosestAimHeight(Vec3 eyePos, RemotePlayer remotePlayer) {
        Iterator it = SunGeckoCombatController.ITEMS.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        double targetRatio = (eyePos.y - remotePlayer.getY()) / (double) remotePlayer.getBbHeight();
        double bestHeight = ((Number) it.next()).doubleValue();
        double bestDiff = Math.abs(bestHeight - targetRatio);
        while (it.hasNext()) {
            double candidate = ((Number) it.next()).doubleValue();
            double diff = Math.abs(candidate - targetRatio);
            if (diff < bestDiff) {
                bestHeight = candidate;
                bestDiff = diff;
            }
        }
        return bestHeight;
    }

    private static Double findVisibleAimHeight(Vec3 eyePos, RemotePlayer remotePlayer, double idealHeight) {
        List sortedHeights = CollectionsKt.sortedWith(
            SunGeckoCombatController.ITEMS,
            (Comparator) (left, right) -> ComparisonsKt.compareValues(
                Math.abs(((Number) left).doubleValue() - idealHeight),
                Math.abs(((Number) right).doubleValue() - idealHeight)
            )
        );
        for (Object item : sortedHeights) {
            double candidate = ((Number) item).doubleValue();
            if (hasClearAimLine(eyePos, remotePlayer, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    public static boolean hasClearAimLine(Vec3 eyePos, RemotePlayer remotePlayer, double heightFraction) {
        Vec3 targetPoint = remotePlayer.position().add(0.0, (double) remotePlayer.getBbHeight() * heightFraction, 0.0);
        return RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE, eyePos, targetPoint, false, false, false, false, null, 124, null
        ).getType() == HitResult.Type.MISS;
    }

    public static boolean hasTileAimLine(SunGeckoArenaMap arenaMap, BlockPos pos, RemotePlayer remotePlayer) {
        Vec3 tileEyePos = arenaMap.resolvePosition(pos).add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        for (Object item : SunGeckoCombatController.ITEMS) {
            if (hasClearAimLine(tileEyePos, remotePlayer, ((Number) item).doubleValue())) {
                return true;
            }
        }
        return false;
    }

    public static void refreshHolyIceSchedule() {
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        if (SunGeckoCombatController.timestamp != null && gameTime > SunGeckoCombatController.timestamp + 5L) {
            SunGeckoCombatController.timestamp = null;
        }
        if (SunGeckoCombatController.timestamp != null) {
            return;
        }
        Long earliestExpiry = findEarliestGlobalHazardExpiry();
        if (earliestExpiry != null && earliestExpiry > gameTime && canScheduleHolyIce(earliestExpiry - 20L - gameTime)) {
            SunGeckoCombatController.timestamp = earliestExpiry;
        }
    }

    private static Long findEarliestGlobalHazardExpiry() {
        Iterator it = SunGeckoHelperFeature.INSTANCE.getActiveItems().iterator();
        if (!it.hasNext()) {
            return null;
        }
        long minTimestamp = ((SunGeckoHelperFeature.HazardZoneBox) it.next()).getLastTimestamp();
        while (it.hasNext()) {
            long candidate = ((SunGeckoHelperFeature.HazardZoneBox) it.next()).getLastTimestamp();
            if (candidate < minTimestamp) {
                minTimestamp = candidate;
            }
        }
        return minTimestamp;
    }

    private static boolean canScheduleHolyIce(long ticksUntilWindow) {
        if (!SunGeckoMacroFeature.INSTANCE.getUseHolyIce()) {
            return false;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "HOLY_ICE" }) == null) {
            return false;
        }
        if (ActionBarStatsParser.INSTANCE.getFallbackCount() < 20 || MinecraftAccessor.getPlayer().getHealth() <= 14.0F) {
            return false;
        }
        long scaledDuration = KotlinReflectBridge.Duration_times_UwyO8pc_2(
            SunGeckoCombatController.ACTIVE_TIMEOUT_DURATION,
            (int) ticksUntilWindow
        );
        return KotlinStdlib.durationCompare(SunGeckoCombatController.timeoutTimer.getRemainingDuration(), scaledDuration) < 0;
    }

    public static boolean shouldCastHolyIce(boolean activelyHittingGecko) {
        if (!SunGeckoMacroFeature.INSTANCE.getUseHolyIce()
            || ActionBarStatsParser.INSTANCE.getFallbackCount() < 20
            || !CooldownTimer.hasElapsedWithDefaults(SunGeckoCombatController.timeoutTimer, false, 1, null)) {
            return false;
        }
        boolean imminentHazard = hasImminentTileHazard();
        if (SunGeckoCombatController.timestamp != null) {
            return imminentHazard;
        }
        return isComboManicUrgent(activelyHittingGecko) || imminentHazard || hasNearbyTrapOrb();
    }

    private static boolean hasImminentTileHazard() {
        BlockPos playerNode = SunGeckoArenaNavigator.INSTANCE.getPlayerArenaNode();
        if (playerNode == null) {
            return false;
        }
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        for (Object item : SunGeckoHelperFeature.INSTANCE.collectItems(playerNode)) {
            SunGeckoHelperFeature.HazardZoneBox box = (SunGeckoHelperFeature.HazardZoneBox) item;
            long remaining = box.getLastTimestamp() - gameTime;
            if (remaining >= 0L && remaining < 21L) {
                return true;
            }
        }
        return false;
    }

    private static boolean isComboManicUrgent(boolean activelyHittingGecko) {
        if (activelyHittingGecko) {
            return false;
        }
        if (!SunGeckoHelperFeature.INSTANCE.getACTIVE_TRACKED_SET().contains(SunGeckoHelperFeature.GeckoModifier.COMBO_MANIC)) {
            return false;
        }
        Integer comboTicks = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
        return comboTicks != null && new IntRange(0, 25).contains(comboTicks.intValue());
    }

    private static boolean hasNearbyTrapOrb() {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        for (Object item : SunGeckoHelperFeature.INSTANCE.getItems()) {
            SunGeckoHelperFeature.ArenaBuffOrb orb = (SunGeckoHelperFeature.ArenaBuffOrb) item;
            if (orb.getArenaBuffType() == SunGeckoHelperFeature.ArenaBuffType.TRAP
                && WorldUtils.horizontalDistance(orb.getArmorStand().position(), playerPos) < 2.3) {
                return true;
            }
        }
        return false;
    }

    public static void castHolyIce() {
        Integer slot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "HOLY_ICE" });
        if (slot != null) {
            int iceSlot = slot;
            SunGeckoCombatController.timeoutTimer.reset();
            HotbarSlotStack.INSTANCE.processCount(
                iceSlot,
                "sungecko-ice",
                (Function0) () -> SunGeckoCombatController.handleGeckoCombat(iceSlot)
            );
        }
    }

    public static boolean canReachByJumping(RemotePlayer remotePlayer) {
        double reach = MinecraftAccessor.getPlayer().entityInteractionRange() - 0.2;
        PlayerPhysicsSimulator sim = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
        sim.applyPlayer(MinecraftAccessor.getPlayer());
        sim.setSecondaryFactor(0.0F);
        sim.setAlternateFactor(0.0F);
        sim.setExtendedEnabled(true);
        for (int i = 0; i < 12; i++) {
            sim.processTargetExtended();
            sim.setExtendedEnabled(false);
            Vec3 simEye = sim.getPosition().add(0.0, (double) sim.getFactor(), 0.0);
            if (remotePlayer.getBoundingBox().distanceToSqr(simEye) <= reach * reach) {
                return true;
            }
            if (sim.isEnabled()) {
                return false;
            }
        }
        return false;
    }

    public static Vec3 resolveTankLeechDirection(RemotePlayer remotePlayer) {
        if (!SunGeckoArenaNavigator.INSTANCE.canUseAspectOfTheLeech()) {
            return null;
        }
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Vec3 viewVector = MinecraftAccessor.getPlayer().getViewVector(1.0F);
        Vec3 toGecko = remotePlayer.position()
            .add(0.0, (double) remotePlayer.getBbHeight() * SunGeckoCombatController.threshold, 0.0)
            .subtract(eyePos)
            .normalize();
        if (viewVector.dot(toGecko) < SunGeckoCombatController.THRESHOLD) {
            return null;
        }
        HitResult blockHit = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE, eyePos, eyePos.add(viewVector.scale(5.0)), false, false, false, false, null, 124, null
        );
        return blockHit.getType() == HitResult.Type.MISS ? viewVector : null;
    }
}
