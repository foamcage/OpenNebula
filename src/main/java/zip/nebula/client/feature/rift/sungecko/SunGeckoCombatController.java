package zip.nebula.client.feature.rift.sungecko;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.SunGeckoMacroFeature;
public final class SunGeckoCombatController {

    public static final SunGeckoCombatController INSTANCE = new SunGeckoCombatController();

    public static final InputController.CpsClicker timedPosition = new InputController.CpsClicker(7, 10);

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), DurationKt.toDuration(300, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));

    public static SunGeckoCombatController.CombatPhase combatPhase = SunGeckoCombatController.CombatPhase.WAIT;

    public static boolean active;

    public static boolean currentActive;

    public static boolean primaryActive;

    public static boolean secondaryActive;

    public static Long timestamp;

    public static double threshold = 0.9;

    public static SunGeckoCombatController.MoveTrigger moveTrigger;

    public static SunGeckoCombatController.TimedPosition activeTimedPosition;

    public static final double THRESHOLD = Math.cos(Math.toRadians(10.0));

    public static final Set TRACKED_SET;

    public static final List ITEMS;

    public static final List ACTIVE_ITEMS;

    public static final ClosedFloatingPointRange DOUBLE_RANGE = RangesKt.rangeTo(1.0, 2.4);

    public static final ClosedFloatingPointRange ACTIVE_DOUBLE_RANGE = RangesKt.rangeTo(0.0, 0.5);

    public static final ClosedFloatingPointRange CURRENT_DOUBLE_RANGE = RangesKt.rangeTo(0.0, 1.0);

    public static final ClosedFloatingPointRange PRIMARY_DOUBLE_RANGE = RangesKt.rangeTo(2.6, 3.4);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);

    public final boolean hasGeckoCombat() {
        return timestamp != null;
    }

    private SunGeckoArenaMap resolveSunGeckoArenaMap() {
        return SunGeckoHelperFeature.INSTANCE.getSunGeckoArenaMap();
    }

    public final void updateGeckoCombat() {
        if (SunGeckoHelperFeature.INSTANCE.getSunGeckoArenaMap() != null && !SunGeckoHelperFeature.INSTANCE.isActive()) {
            if (!HotbarSlotStack.INSTANCE.isText("sungecko")) {
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, SunGeckoMacroFeature.INSTANCE.getCounter(), "sungecko", null, 4, null);
            }
            RemotePlayer remotePlayer = SunGeckoHelperFeature.INSTANCE.getRemotePlayer();
            if (remotePlayer != null) {
                RemotePlayer remotePlayer2 = remotePlayer;
                remotePlayer = INSTANCE.resolveSunGeckoArenaMap().getCell().inflate(1.0).contains(remotePlayer2.position()) ? remotePlayer2 : null;
            } else {
                remotePlayer = null;
            }
            RemotePlayer remotePlayer3 = remotePlayer;
            active = remotePlayer3 != null && this.canRemotePlayer(remotePlayer3, active ? 0.2 : 0.6);
            currentActive = remotePlayer3 != null && this.computeRemotePlayer(remotePlayer3, currentActive ? 5.0 : 4.0);
            this.updateGeckoCombatCached();
            this.handleRemotePlayer(remotePlayer3);
            secondaryActive = this.shouldGeckoCombatNow();
            boolean flag = this.shouldGeckoCombat();
            if (!flag) {
                this.handleRemotePlayerSafe(remotePlayer3);
            }
            if (this.canGeckoCombatAlt(active && !flag)) {
                this.updateGeckoCombatActive();
            }
        } else {
            SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
        }
    }

    public final void updateGeckoCombatNow() {
        RemotePlayer remotePlayer = SunGeckoHelperFeature.INSTANCE.getRemotePlayer();
        if (remotePlayer != null) {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) == remotePlayer) {
                timedPosition.tickLeftClick();
                return;
            }
        }
        timedPosition.reset();
    }

    public final void updateGeckoCombatSafe() {
        combatPhase = SunGeckoCombatController.CombatPhase.WAIT;
        active = false;
        currentActive = false;
        primaryActive = false;
        secondaryActive = false;
        timestamp = null;
        threshold = 0.9;
        moveTrigger = null;
        activeTimedPosition = null;
        timedPosition.reset();
        SunGeckoArenaNavigator.INSTANCE.resetNavigationState();
        HotbarSlotStack.INSTANCE.applyText("sungecko");
        RotationController.INSTANCE.stopIfRunning();
    }

    private void handleRemotePlayer(RemotePlayer remotePlayer) {
        BlockPos playerArenaNode = SunGeckoArenaNavigator.INSTANCE.getPlayerArenaNode();
        if (playerArenaNode != null) {
            primaryActive = primaryActive ? !SunGeckoArenaNavigator.INSTANCE.isTileCompletelyClear(playerArenaNode) : SunGeckoArenaNavigator.isTileDangerousDefault(SunGeckoArenaNavigator.INSTANCE, playerArenaNode, 0, 2, null);
        }
        if (primaryActive) {
            if (playerArenaNode != null) {
                this.handleBlockPos(playerArenaNode);
            }
        } else if (remotePlayer == null) {
            this.updateGeckoCombatDirect();
        } else {
            SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = this.resolveEntryComparator(remotePlayer);
            if (arenaBuffOrb != null) {
                handleSunGeckoCombatController(INSTANCE, arenaBuffOrb, null, 2, null);
            } else if (this.hasRemotePlayer(remotePlayer)) {
                this.handleRemotePlayerFast(remotePlayer);
            } else if (currentActive) {
                this.handleRemotePlayerNow(remotePlayer);
            } else {
                this.handleRemotePlayerCached(remotePlayer);
            }
        }
    }

    private void handleRemotePlayerNow(RemotePlayer remotePlayer) {
        boolean flag = combatPhase != SunGeckoCombatController.CombatPhase.PRESS;
        combatPhase = SunGeckoCombatController.CombatPhase.PRESS;
        if (!MinecraftAccessor.getPlayer().onGround()) {
            if (flag) {
                SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
            }
        } else {
            if (this.isGeckoCombat()) {
                SunGeckoArenaNavigator.INSTANCE.holdForwardMovement(true, true);
            } else if (WorldUtils.horizontalDistance(remotePlayer.position(), MinecraftAccessor.getPlayer().position()) < 0.6) {
                SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
            } else {
                SunGeckoArenaNavigator.INSTANCE.holdForwardMovement(false, !active);
            }
        }
    }

    private boolean isGeckoCombat() {
        Vec3 activeTargetPosition = SunGeckoHelperFeature.INSTANCE.getActiveTargetPosition();
        if (activeTargetPosition == null) {
            return false;
        } else {
            Vec3 vec = activeTargetPosition;
            Long currentTimestamp = SunGeckoHelperFeature.INSTANCE.getCurrentTimestamp();
            long gameTime = MinecraftAccessor.getLevel().getGameTime();
            if (currentTimestamp != null && currentTimestamp == gameTime) {
                Vec3 vec2 = new Vec3(vec.x, 0.0, vec.z);
                if (vec2.length() < 0.2) {
                    return false;
                } else {
                    return !(vec2.normalize().dot(Vec3.directionFromRotation(0.0F, MinecraftAccessor.getPlayer().getYRot())) > -0.7) && (Random.Default.nextDouble() < 0.8);
                }
            } else {
                return false;
            }
        }
    }

    private void handleBlockPos(BlockPos pos) {
        combatPhase = SunGeckoCombatController.CombatPhase.LEAVE_ZONE;
        SunGeckoArenaNavigator.INSTANCE.escapeToClearTile(pos);
    }

    private void updateGeckoCombatDirect() {
        combatPhase = SunGeckoCombatController.CombatPhase.WAIT;
        SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = this.resolveEntryComparator(null);
        if (arenaBuffOrb != null) {
            SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb2 = arenaBuffOrb;
            INSTANCE.handleArenaBuffOrb(arenaBuffOrb2);
        } else {
            Vec3 targetPosition = SunGeckoHelperFeature.INSTANCE.getTargetPosition();
            if (targetPosition == null) {
                SunGeckoArenaNavigator.stopMovementDefault(SunGeckoArenaNavigator.INSTANCE, false, null, 3, null);
            } else {
                Vec3 vec = targetPosition;
                SunGeckoArenaNavigator.moveToTargetRangeDefault(SunGeckoArenaNavigator.INSTANCE, vec, DOUBLE_RANGE, null, false, null, 28, null);
            }
        }
    }

    private void handleArenaBuffOrb(SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb) {
        combatPhase = SunGeckoCombatController.CombatPhase.BRIDGE;
        Integer intVal = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
        boolean flag = (intVal != null ? intVal : 0) > 40;
        if (flag) {
            SunGeckoArenaNavigator.moveToTargetRangeDefault(SunGeckoArenaNavigator.INSTANCE, arenaBuffOrb.getArmorStand().position(), PRIMARY_DOUBLE_RANGE, null, false, null, 28, null);
        } else {
            handleSunGeckoCombatController(this, arenaBuffOrb, null, 2, null);
        }
    }

    private SunGeckoHelperFeature.ArenaBuffOrb resolveEntryComparator(RemotePlayer remotePlayer) {
        double value = this.resolveRemotePlayer(remotePlayer);
        Iterable items = SunGeckoHelperFeature.INSTANCE.getItems();
        Collection list = new ArrayList();
        for (Object item : items) {
            SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = (SunGeckoHelperFeature.ArenaBuffOrb) item;
            if (arenaBuffOrb.getArenaBuffType() == SunGeckoHelperFeature.ArenaBuffType.COMBO && WorldUtils.horizontalDistance(arenaBuffOrb.getArmorStand().position(), MinecraftAccessor.getPlayer().position()) <= value) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        if (list2.isEmpty()) {
            return null;
        } else {
            Map reachableCostsDefault = SunGeckoArenaNavigator.getReachableCostsDefault(SunGeckoArenaNavigator.INSTANCE, null, 1, null);
            Iterable iterable = list2;
            LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
            Map map2 = map;
            for (Object item2 : iterable) {
                double value2;
                label81: {
                    SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb2 = (SunGeckoHelperFeature.ArenaBuffOrb) item2;
                    BlockPos pos = INSTANCE.resolveSunGeckoArenaMap().resolveBlockPosNow(arenaBuffOrb2.getArmorStand().position());
                    if (pos != null) {
                        BlockPos pos2 = pos;
                        BlockPos pos3 = SunGeckoArenaNavigator.INSTANCE.isTileSafeWithMargin(pos2) ? pos2 : null;
                        if (pos3 != null) {
                            BlockPos pos4 = pos3;
                            Double value3 = (Double) reachableCostsDefault.get(pos4);
                            if (value3 != null) {
                                value2 = value3;
                                break label81;
                            }
                        }
                    }
                    value2 = Double.MAX_VALUE;
                }
                Double value4 = value2;
                map2.put(item2, value4);
            }
            Map map3 = map2;
            iterable = list2;
            Collection list3 = new ArrayList();
            for (Object item3 : iterable) {
                SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb3 = (SunGeckoHelperFeature.ArenaBuffOrb) item3;
                if (((Number) MapsKt.getValue(map3, arenaBuffOrb3)).doubleValue() <= value) {
                    list3.add(item3);
                }
            }
            iterable = (List) list3;
            Iterator it = iterable.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item4 = it.next();
                if (!it.hasNext()) {
                    obj = item4;
                } else {
                    SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb4 = (SunGeckoHelperFeature.ArenaBuffOrb) item4;
                    double value5 = ((Number) MapsKt.getValue(map3, arenaBuffOrb4)).doubleValue();
                    do {
                        Object item5 = it.next();
                        SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb5 = (SunGeckoHelperFeature.ArenaBuffOrb) item5;
                        double value6 = ((Number) MapsKt.getValue(map3, arenaBuffOrb5)).doubleValue();
                        if (Double.compare(value5, value6) > 0) {
                            item4 = item5;
                            value5 = value6;
                        }
                    } while (it.hasNext());
                    obj = item4;
                }
            }
            return (SunGeckoHelperFeature.ArenaBuffOrb) obj;
        }
    }

    private double resolveRemotePlayer(RemotePlayer remotePlayer) {
        Integer intVal = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
        if (remotePlayer == null) {
            double value;
            if (intVal != null) {
                int idx = intVal.intValue();
                value = (double) (idx - 10) * 0.22;
            } else {
                value = 0.0;
            }
            return value;
        } else {
            double value2 = !active && intVal != null && intVal <= 40 ? (double) intVal.intValue() * 0.22 : 0.0;
            return Math.max(6.0, Math.max(20.0 * (double) remotePlayer.getHealth() / MobHeadTextureUtil.resolveDistanceForEntityPrimary(remotePlayer), value2));
        }
    }

    private SunGeckoHelperFeature.ArenaBuffOrb resolveEntryComparatorAlt(BlockPos pos) {
        Double value = null;
        SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = null;
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        Iterator it = SunGeckoHelperFeature.INSTANCE.collectItems(pos).iterator();
        Object comparable;
        if (!it.hasNext()) {
            comparable = null;
        } else {
            SunGeckoHelperFeature.HazardZoneBox hazardZoneBox = (SunGeckoHelperFeature.HazardZoneBox) it.next();
            Comparable comparable2 = hazardZoneBox.getLastTimestamp() - gameTime;
            while (it.hasNext()) {
                SunGeckoHelperFeature.HazardZoneBox hazardZoneBox2 = (SunGeckoHelperFeature.HazardZoneBox) it.next();
                Comparable comparable3 = hazardZoneBox2.getLastTimestamp() - gameTime;
                if (comparable2.compareTo(comparable3) > 0) {
                    comparable2 = comparable3;
                }
            }
            comparable = comparable2;
        }
        Long val = (Long) comparable;
        if ((Long) comparable == null) {
            return null;
        } else {
            double value2 = (double) val.longValue() * 0.22 / (double) 2;
            Map reachableCosts = SunGeckoArenaNavigator.INSTANCE.getReachableCosts(SunGeckoArenaNavigator.RouteMode.CLEAR);
            Iterable items = SunGeckoHelperFeature.INSTANCE.getItems();
            LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(items, 10)), 16));
            Map map2 = map;
            for (Object item : items) {
                label102: {
                    SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb2 = (SunGeckoHelperFeature.ArenaBuffOrb) item;
                    BlockPos pos2 = INSTANCE.resolveSunGeckoArenaMap().resolveBlockPosNow(arenaBuffOrb2.getArmorStand().position());
                    if (pos2 != null) {
                        BlockPos pos3 = pos2;
                        Double value3 = (Double) reachableCosts.get(pos3);
                        if (value3 != null) {
                            value = value3;
                            break label102;
                        }
                    }
                    value = Double.MAX_VALUE;
                }
                Double value4 = value;
                map2.put(item, value4);
            }
            Map map3 = map2;
            Iterable items2 = SunGeckoHelperFeature.INSTANCE.getItems();
            Collection list = new ArrayList();
            for (Object item2 : items2) {
                SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb3 = (SunGeckoHelperFeature.ArenaBuffOrb) item2;
                if (((Number) MapsKt.getValue(map3, arenaBuffOrb3)).doubleValue() <= value2) {
                    list.add(item2);
                }
            }
            List list2 = (List) list;
            Iterator it2 = ACTIVE_ITEMS.iterator();
            arenaBuffOrb = null;
            while (it2.hasNext()) {
                SunGeckoHelperFeature.ArenaBuffType arenaBuffType = (SunGeckoHelperFeature.ArenaBuffType) it2.next();
                Iterable iterable = list2;
                Collection list3 = new ArrayList();
                for (Object item3 : iterable) {
                    SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb4 = (SunGeckoHelperFeature.ArenaBuffOrb) item3;
                    if (arenaBuffOrb4.getArenaBuffType() == arenaBuffType) {
                        list3.add(item3);
                    }
                }
                Iterable iterable2 = (List) list3;
                Iterator it3 = iterable2.iterator();
                if (!it3.hasNext()) {
                    comparable = null;
                } else {
                    Object obj = it3.next();
                    if (!it3.hasNext()) {
                        comparable = obj;
                    } else {
                        SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb5 = (SunGeckoHelperFeature.ArenaBuffOrb) obj;
                        double value5 = ((Number) MapsKt.getValue(map3, arenaBuffOrb5)).doubleValue();
                        do {
                            Object item4 = it3.next();
                            SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb6 = (SunGeckoHelperFeature.ArenaBuffOrb) item4;
                            double value6 = ((Number) MapsKt.getValue(map3, arenaBuffOrb6)).doubleValue();
                            if (Double.compare(value5, value6) > 0) {
                                obj = item4;
                                value5 = value6;
                            }
                        } while (it3.hasNext());
                        comparable = obj;
                    }
                }
                Object arenaBuffOrb7 = (comparable);
                if (arenaBuffOrb7 != null) {
                    arenaBuffOrb = ((SunGeckoHelperFeature.ArenaBuffOrb) arenaBuffOrb7);
                    break;
                }
            }
            return arenaBuffOrb;
        }
    }

    private void handleArenaBuffOrb(SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb, SunGeckoArenaNavigator.RouteMode routeMode) {
        combatPhase = routeMode == SunGeckoArenaNavigator.RouteMode.CLEAR ? SunGeckoCombatController.CombatPhase.ZONE_GRAB : SunGeckoCombatController.CombatPhase.GRAB;
        SunGeckoArenaNavigator.moveToTargetRangeDefault(SunGeckoArenaNavigator.INSTANCE, arenaBuffOrb.getArmorStand().position(), CURRENT_DOUBLE_RANGE, routeMode, false, null, 24, null);
    }

    public static void handleSunGeckoCombatController(SunGeckoCombatController sunGeckoCombatController, SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb, SunGeckoArenaNavigator.RouteMode routeMode, int idx, Object obj) {
        if ((idx & 2) != 0) {
            routeMode = SunGeckoArenaNavigator.RouteMode.SAFE;
        }
        sunGeckoCombatController.handleArenaBuffOrb(arenaBuffOrb, routeMode);
    }

    private boolean shouldGeckoCombat() {
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        if (activeTimedPosition != null) {
            SunGeckoCombatController.TimedPosition timedPosition2 = activeTimedPosition;
            Long activeTimestamp = SunGeckoHelperFeature.INSTANCE.getActiveTimestamp();
            boolean flag;
            if (activeTimestamp != null) {
                long val = activeTimestamp.longValue();
                flag = val > timedPosition2.getLastTimestamp();
            } else {
                flag = false;
            }
            boolean matched = flag;
            if (!matched && gameTime - timedPosition2.getLastTimestamp() <= 20L) {
                INSTANCE.collectRotationHandle(timedPosition2.getTargetPosition());
                return true;
            }
            activeTimedPosition = null;
        }
        Vec3 pendingLeechDirection = SunGeckoArenaNavigator.INSTANCE.getPendingLeechDirection();
        Integer intVal = SunGeckoArenaNavigator.INSTANCE.findAspectOfTheLeechSlot();
        if (pendingLeechDirection != null && intVal != null) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, intVal, "sungecko-leech", null, 4, null);
            if (KotlinStdlib.durationCompare(activeTimeoutTimer.getRemainingDuration(), TIMEOUT_DURATION) > 0) {
                return false;
            } else {
                if (this.collectRotationHandle(pendingLeechDirection).isStatePrimary() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == intVal && CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                    activeTimedPosition = new SunGeckoCombatController.TimedPosition(pendingLeechDirection, gameTime);
                    FailsafeWarpDetector.INSTANCE.setCooldownTimer(1500L);
                    InputController.INSTANCE.rightClick();
                    activeTimeoutTimer.reset();
                    SunGeckoArenaNavigator.INSTANCE.clearCommittedLeech();
                }
                return true;
            }
        } else {
            HotbarSlotStack.INSTANCE.applyText("sungecko-leech");
            return false;
        }
    }

    private boolean shouldGeckoCombatNow() {
        int remainingSteps = SunGeckoArenaNavigator.INSTANCE.getRemainingSteps();
        return TRACKED_SET.contains(combatPhase) && remainingSteps > 2 && (secondaryActive || remainingSteps >= 4);
    }

    private void handleRemotePlayerSafe(RemotePlayer remotePlayer) {
        Vec3 currentMoveTarget = SunGeckoArenaNavigator.INSTANCE.getCurrentMoveTarget();
        if (secondaryActive && currentMoveTarget != null) {
            this.resolveRotationHandle(currentMoveTarget.add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0), SunGeckoCombatController.MoveTrigger.WAYPOINT);
        } else if (remotePlayer != null) {
            this.handleRemotePlayerDirect(remotePlayer);
        } else {
            this.updateGeckoCombatFast();
        }
    }

    private RotationHandle resolveRotationHandle(Vec3 vec, SunGeckoCombatController.MoveTrigger moveTrigger2) {
        RotationHandle rotationHandle = RotationController.INSTANCE.computeRotationHandle(new PositionAim(vec, 0.5), SunGeckoMacroFeature.INSTANCE.getRotationOptions(), moveTrigger2 != moveTrigger);
        moveTrigger = moveTrigger2;
        return rotationHandle;
    }

    private RotationHandle collectRotationHandle(Vec3 vec) {
        return this.resolveRotationHandle(MinecraftAccessor.getPlayer().getEyePosition().add(vec.scale(8.0)), SunGeckoCombatController.MoveTrigger.DASH);
    }

    private void handleRemotePlayerDirect(RemotePlayer remotePlayer) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        Iterable iterable = ITEMS;
        Iterator it = iterable.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            Iterator it2 = (Iterator) it.next();
            Object obj;
            if (!it.hasNext()) {
                obj = it2;
            } else {
                double value = ((Number) it2).doubleValue();
                double value2 = Math.abs(value - (eyePosition.y - remotePlayer.getY()) / (double) remotePlayer.getBbHeight());
                do {
                    Object item = it.next();
                    double value3 = ((Number) item).doubleValue();
                    double value4 = Math.abs(value3 - (eyePosition.y - remotePlayer.getY()) / (double) remotePlayer.getBbHeight());
                    if (Double.compare(value2, value4) > 0) {
                        it2 = (Iterator) item;
                        value2 = value4;
                    }
                } while (it.hasNext());
                obj = it2;
            }
            double value5 = ((Number) obj).doubleValue();
            if (Math.abs(threshold - value5) > 0.4 || !this.collectPosition(eyePosition, remotePlayer, threshold)) {
                Iterable iterable2 = ITEMS;
                Iterable iterable3 = CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            double cmpDoubleVal = ((Number) _cmpA1).doubleValue();
            Comparable cmpComparable = Math.abs(cmpDoubleVal - (value5));
            cmpDoubleVal = ((Number) _cmpB1).doubleValue();
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, Math.abs(cmpDoubleVal - (value5)));
        }));
                it2 = iterable3.iterator();
                obj = null;
                while (it2.hasNext()) {
                    Object item2 = it2.next();
                    double value6 = ((Number) item2).doubleValue();
                    if (INSTANCE.collectPosition(eyePosition, remotePlayer, value6)) {
                        obj = item2;
                        break;
                    }
                }
                threshold = (Double) obj != null ? (Double) obj : value5;
            }
            RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(remotePlayer, threshold, MinecraftAccessor.getPlayer().entityInteractionRange()), SunGeckoMacroFeature.INSTANCE.getRotationOptions(), false, 4, null);
            moveTrigger = null;
        }
    }

    private void updateGeckoCombatFast() {
        Vec3 targetPosition = SunGeckoHelperFeature.INSTANCE.getTargetPosition();
        if (targetPosition != null) {
            Vec3 vec = targetPosition;
            this.resolveRotationHandle(vec.add(0.0, 1.6, 0.0), SunGeckoCombatController.MoveTrigger.SPAWN);
        }
    }

    private boolean collectPosition(Vec3 vec, RemotePlayer remotePlayer, double doubleVal) {
        return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, remotePlayer.position().add(0.0, (double) remotePlayer.getBbHeight() * doubleVal, 0.0), false, false, false, false, null, 124, null).getType() == HitResult.Type.MISS;
    }

    private boolean canRemotePlayer(RemotePlayer remotePlayer, double doubleVal) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        double value = MinecraftAccessor.getPlayer().entityInteractionRange() - doubleVal;
        return remotePlayer.getBoundingBox().distanceToSqr(eyePosition) <= value * value && this.collectPosition(eyePosition, remotePlayer, threshold);
    }

    private boolean computeRemotePlayer(RemotePlayer remotePlayer, double doubleVal) {
        return remotePlayer.getBoundingBox().distanceToSqr(MinecraftAccessor.getPlayer().getEyePosition()) <= doubleVal * doubleVal && SunGeckoArenaNavigator.INSTANCE.hasWalkableLineOfSight(MinecraftAccessor.getPlayer().position(), remotePlayer.position(), SunGeckoArenaNavigator.RouteMode.SAFE);
    }

    private void updateGeckoCombatCached() {
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        boolean flag;
        if (timestamp != null) {
            long val = timestamp.longValue();
            flag = gameTime > val + 5L;
        } else {
            flag = false;
        }
        if (flag) {
            timestamp = null;
        }
        if (timestamp == null) {
            Iterator it = SunGeckoHelperFeature.INSTANCE.getActiveItems().iterator();
            Comparable comparable;
            if (!it.hasNext()) {
                comparable = null;
            } else {
                SunGeckoHelperFeature.HazardZoneBox hazardZoneBox = (SunGeckoHelperFeature.HazardZoneBox) it.next();
                Comparable lastTimestamp = hazardZoneBox.getLastTimestamp();
                while (it.hasNext()) {
                    SunGeckoHelperFeature.HazardZoneBox hazardZoneBox2 = (SunGeckoHelperFeature.HazardZoneBox) it.next();
                    Comparable lastTimestamp2 = hazardZoneBox2.getLastTimestamp();
                    if (lastTimestamp.compareTo(lastTimestamp2) > 0) {
                        lastTimestamp = lastTimestamp2;
                    }
                }
                comparable = lastTimestamp;
            }
            Long val2 = (Long) comparable;
            Long val3;
            if ((Long) comparable != null) {
                Long val4 = val2;
                long val5 = val4.longValue();
                val3 = val5 > gameTime ? val4 : null;
            } else {
                val3 = null;
            }
            Long val6 = val3;
            if (val6 != null && this.canGeckoCombat(val6 - 20L - gameTime)) {
                timestamp = val6;
            }
        }
    }

    private boolean canGeckoCombat(long longVal) {
        if (SunGeckoMacroFeature.INSTANCE.getUseHolyIce()) {
            String[] strs = new String[] { "HOLY_ICE" };
            if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null && ActionBarStatsParser.INSTANCE.getFallbackCount() >= 20 && MinecraftAccessor.getPlayer().getHealth() > 14.0F && KotlinStdlib.durationCompare(timeoutTimer.getRemainingDuration(), KotlinReflectBridge.Duration_times_UwyO8pc_2(ACTIVE_TIMEOUT_DURATION, (int) longVal)) < 0) {
                return true;
            }
        }
        return false;
    }

    private boolean canGeckoCombatAlt(boolean flag) {
        boolean matched = false;
        if (SunGeckoMacroFeature.INSTANCE.getUseHolyIce() && ActionBarStatsParser.INSTANCE.getFallbackCount() >= 20 && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            long gameTime = MinecraftAccessor.getLevel().getGameTime();
            BlockPos playerArenaNode = SunGeckoArenaNavigator.INSTANCE.getPlayerArenaNode();
            boolean matched2;
            if (playerArenaNode != null) {
                BlockPos pos = playerArenaNode;
                Iterable iterable = SunGeckoHelperFeature.INSTANCE.collectItems(pos);
                boolean matched3;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched3 = false;
                } else {
                    label146: {
                        for (Object item : iterable) {
                            SunGeckoHelperFeature.HazardZoneBox hazardZoneBox = (SunGeckoHelperFeature.HazardZoneBox) item;
                            long val = hazardZoneBox.getLastTimestamp() - gameTime;
                            if ((0L <= val) && (val < 21L)) {
                                matched3 = true;
                                break label146;
                            }
                        }
                        matched3 = false;
                    }
                }
                matched2 = matched3;
            } else {
                matched2 = false;
            }
            boolean matched4 = matched2;
            if (timestamp != null) {
                return matched4;
            } else {
                label117: {
                    if (!flag && SunGeckoHelperFeature.INSTANCE.getACTIVE_TRACKED_SET().contains(SunGeckoHelperFeature.GeckoModifier.COMBO_MANIC)) {
                        IntRange intRange = new IntRange(0, 25);
                        Integer intVal = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
                        if (intVal != null && intRange.contains(intVal.intValue())) {
                            matched = true;
                            break label117;
                        }
                    }
                    matched = false;
                }
                boolean matched5 = matched;
                Iterable items = SunGeckoHelperFeature.INSTANCE.getItems();
                boolean matched6;
                if (items instanceof Collection && ((Collection) items).isEmpty()) {
                    matched6 = false;
                } else {
                    Iterator it = items.iterator();
                    matched6 = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = (SunGeckoHelperFeature.ArenaBuffOrb) obj;
                        if (arenaBuffOrb.getArenaBuffType() == SunGeckoHelperFeature.ArenaBuffType.TRAP && WorldUtils.horizontalDistance(arenaBuffOrb.getArmorStand().position(), MinecraftAccessor.getPlayer().position()) < 2.3) {
                            matched6 = true;
                            break;
                        }
                    }
                }
                boolean matched7 = matched6;
                return matched5 || matched4 || matched7;
            }
        } else {
            return false;
        }
    }

    private void updateGeckoCombatActive() {
        String[] strs = new String[] { "HOLY_ICE" };
        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
        if (intVal != null) {
            int idx = intVal;
            timeoutTimer.reset();
            HotbarSlotStack.INSTANCE.processCount(idx, "sungecko-ice", ((kotlin.jvm.functions.Function0) () -> SunGeckoCombatController.handleGeckoCombat(idx)));
        }
    }

    private boolean hasRemotePlayer(RemotePlayer remotePlayer) {
        if (SunGeckoHelperFeature.INSTANCE.getEntity() != null) {
            return true;
        } else {
            Long timestamp2 = SunGeckoHelperFeature.INSTANCE.getTimestamp();
            if (timestamp2 == null) {
                return false;
            } else {
                long val = timestamp2;
                return MinecraftAccessor.getLevel().getGameTime() - val < 140L && !remotePlayer.onGround();
            }
        }
    }

    private void handleRemotePlayerFast(RemotePlayer remotePlayer) {
        boolean flag = false;
        boolean matched = combatPhase == SunGeckoCombatController.CombatPhase.ZONE_GRAB;
        combatPhase = SunGeckoCombatController.CombatPhase.TANK;
        BlockPos pos = this.resolveSunGeckoArenaMap().resolveBlockPosAlt(remotePlayer.position());
        if (pos == null) {
            this.handleRemotePlayerCached(remotePlayer);
        } else {
            BlockPos pos2 = pos;
            boolean matched2 = MinecraftAccessor.getPlayer().onGround();
            boolean matched3 = matched2 && !active && this.canRemotePlayer(remotePlayer);
            boolean matched4 = matched2 ? !active && !matched3 && SunGeckoArenaNavigator.INSTANCE.isHazardImminent(pos2) : matched;
            if (matched4) {
                SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = this.resolveEntryComparatorAlt(pos2);
                if (arenaBuffOrb != null) {
                    INSTANCE.handleArenaBuffOrb(arenaBuffOrb, SunGeckoArenaNavigator.RouteMode.CLEAR);
                    return;
                }
            }
            boolean matched5 = Objects.equals(SunGeckoArenaNavigator.INSTANCE.getPlayerArenaNode(), pos2);
            if (!matched5) {
                SunGeckoArenaNavigator.moveToTargetRangeDefault(SunGeckoArenaNavigator.INSTANCE, this.resolveSunGeckoArenaMap().resolvePosition(pos2), ACTIVE_DOUBLE_RANGE, null, !active, null, 20, null);
                if (!SunGeckoArenaNavigator.INSTANCE.getCurrentPath().isEmpty()) {
                    return;
                }
            }
            label94: {
                if (matched5 && matched2 && !active && !matched3) {
                    IntRange intRange = new IntRange(0, 40);
                    Integer intVal = SunGeckoHelperFeature.INSTANCE.matchesGeckoMacro();
                    if (intVal != null && intRange.contains(intVal.intValue())) {
                        flag = true;
                        break label94;
                    }
                }
                flag = false;
            }
            boolean matched6 = flag;
            SunGeckoArenaNavigator.INSTANCE.stopMovement(matched3, matched6 ? this.resolvePosition(remotePlayer) : null);
        }
    }

    private boolean canRemotePlayer(RemotePlayer remotePlayer) {
        double value = MinecraftAccessor.getPlayer().entityInteractionRange() - 0.2;
        PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
        playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
        playerPhysicsSimulator.setSecondaryFactor(0.0F);
        playerPhysicsSimulator.setAlternateFactor(0.0F);
        playerPhysicsSimulator.setExtendedEnabled(true);
        byte sizeDp = 12;
        for (int i = 0; i < sizeDp; i++) {
            playerPhysicsSimulator.processTargetExtended();
            playerPhysicsSimulator.setExtendedEnabled(false);
            if (remotePlayer.getBoundingBox().distanceToSqr(playerPhysicsSimulator.getPosition().add(0.0, (double) playerPhysicsSimulator.getFactor(), 0.0)) <= value * value) {
                return true;
            }
            if (playerPhysicsSimulator.isEnabled()) {
                return false;
            }
        }
        return false;
    }

    private Vec3 resolvePosition(RemotePlayer remotePlayer) {
        if (!SunGeckoArenaNavigator.INSTANCE.canUseAspectOfTheLeech()) {
            return null;
        } else {
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            Vec3 viewVector = MinecraftAccessor.getPlayer().getViewVector(1.0F);
            Vec3 vec = remotePlayer.position().add(0.0, (double) remotePlayer.getBbHeight() * threshold, 0.0).subtract(eyePosition).normalize();
            if (viewVector.dot(vec) < THRESHOLD) {
                return null;
            } else {
                return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, eyePosition.add(viewVector.scale(5.0)), false, false, false, false, null, 124, null).getType() != HitResult.Type.MISS ? null : viewVector;
            }
        }
    }

    private void handleRemotePlayerCached(RemotePlayer remotePlayer) {
        combatPhase = SunGeckoCombatController.CombatPhase.APPROACH;
        SunGeckoArenaNavigator.moveToTargetRangeDefault(SunGeckoArenaNavigator.INSTANCE, remotePlayer.position(), DOUBLE_RANGE, null, !active, ((kotlin.jvm.functions.Function2) (pos, number) -> SunGeckoCombatController.resolveRemotePlayer(remotePlayer, (BlockPos) pos, ((java.lang.Number) number).doubleValue())), 4, null);
    }

    private boolean collectBlockPos(BlockPos pos, RemotePlayer remotePlayer) {
        Vec3 vec = this.resolveSunGeckoArenaMap().resolvePosition(pos).add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        Iterable iterable = ITEMS;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                double value = ((Number) obj).doubleValue();
                if (INSTANCE.collectPosition(vec, remotePlayer, value)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public static final Unit handleGeckoCombat(int idx) {
        if (SunGeckoHelperFeature.INSTANCE.isGeckoMacro()) {
            InputController.INSTANCE.rightClick();
        }
        HotbarSlotStack.INSTANCE.processCount(idx, "sungecko-ice");
        return Unit.INSTANCE;
    }

    public static final double resolveRemotePlayer(RemotePlayer remotePlayer, BlockPos pos, double doubleVal) {
        return doubleVal < 6.0 && !INSTANCE.collectBlockPos(pos, remotePlayer) ? doubleVal + 6.0 : doubleVal;
    }

    static {
        SunGeckoCombatController.CombatPhase[] combatPhases = new SunGeckoCombatController.CombatPhase[] { SunGeckoCombatController.CombatPhase.WAIT, SunGeckoCombatController.CombatPhase.LEAVE_ZONE, SunGeckoCombatController.CombatPhase.BRIDGE, SunGeckoCombatController.CombatPhase.GRAB, SunGeckoCombatController.CombatPhase.ZONE_GRAB };
        TRACKED_SET = SetsKt.setOf(combatPhases);
        Double[] doubleVals = new Double[] { 0.15, 0.55, 0.9 };
        ITEMS = CollectionsKt.listOf(doubleVals);
        SunGeckoHelperFeature.ArenaBuffType[] arenaBuffTypes = new SunGeckoHelperFeature.ArenaBuffType[] { SunGeckoHelperFeature.ArenaBuffType.COMBO, SunGeckoHelperFeature.ArenaBuffType.SPEED };
        ACTIVE_ITEMS = CollectionsKt.listOf(arenaBuffTypes);
    }

    public static final class TimedPosition {

        public final Vec3 targetPosition;

        public final long lastTimestamp;

        public TimedPosition(Vec3 targetPosition2, long lastTimestamp2) {
            this.targetPosition = targetPosition2;
            this.lastTimestamp = lastTimestamp2;
        }

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }


    public static enum CombatPhase {

        WAIT,
        LEAVE_ZONE,
        BRIDGE,
        GRAB,
        ZONE_GRAB,
        TANK,
        PRESS,
        APPROACH;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static enum MoveTrigger {

        WAYPOINT, DASH, SPAWN;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
