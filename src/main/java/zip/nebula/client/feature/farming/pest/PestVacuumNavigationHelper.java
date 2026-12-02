package zip.nebula.client.feature.farming.pest;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.text.CharsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.PestMacroFeature;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class PestVacuumNavigationHelper {
    private static final IntRange[] PLOT_GRID_RANGES = new IntRange[]{
        new IntRange(-15, -10),
        new IntRange(-9, -4),
        new IntRange(-3, 2),
        new IntRange(3, 8),
        new IntRange(9, 14)
    };

    private PestVacuumNavigationHelper() {
    }

    public static void stopAndReset(PestVacuumController self) {
        if (self.isRunning()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            releasePositionAim();
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            HotbarSlotStack.INSTANCE.applyText("pest-macro");
        }
        clearControllerState(self);
    }

    private static void clearControllerState(PestVacuumController self) {
        self.setRunning(false);
        self.resolveMACROREOCCURRINGSTATS().processTargetAlternate();
        setMode(PestVacuumController.Mode.IDLE);
        PestVacuumController.pair = null;
        PestVacuumController.armorStand = null;
        if (PestVacuumController.secondaryPair != null) {
            RotationController.INSTANCE.applyTarget((IdleLookHandle) PestVacuumController.secondaryPair.getFirst());
        }
        PestVacuumController.secondaryPair = null;
        PestVacuumController.position = null;
        PestVacuumController.lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        PestVacuumController.index = null;
        PestVacuumController.secondaryItems.clear();
        PestVacuumController.primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        PestVacuumController.secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        PestVacuumController.alternateLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        PestVacuumController.fallbackLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        PestVacuumController.internalLastUpdateInstant = null;
        setBarnEscapeUsed(false);
        PestVacuumController.primaryCount = -1;
        PestVacuumController.distance = 0.0;
        PestVacuumController.primaryEnabled = false;
        PestVacuumController.itemSet.clear();
        PestVacuumController.secondaryCount = 0;
        PestVacuumController.lookupMap.clear();
    }

    public static void moveToPlot(PestVacuumController self, int plotIdx) {
        boolean shouldTeleport = shouldTeleportToPlot(self, plotIdx);
        PestVacuumController.index = plotIdx;
        if (shouldTeleport) {
            setMode(PestVacuumController.Mode.WAITING_FOR_TELEPORT);
            PestVacuumController.secondaryLastUpdateInstant = System.INSTANCE.now();
            NebulaChatLogger.logText("Pest Macro", "Teleporting to infested Plot " + plotIdx);
            NebulaChatLogger.valueWithDefaults("/tptoplot " + plotIdx, false, 2, null);
            return;
        }
        flyToPlotCenter(self, plotIdx);
    }

    private static boolean shouldTeleportToPlot(PestVacuumController self, int plotIdx) {
        boolean differentTarget = PestVacuumController.index == null || PestVacuumController.index != plotIdx;
        if (!differentTarget) {
            return false;
        }
        int currentPlot = self.computeCount(MinecraftAccessor.getPlayer().position());
        return currentPlot != plotIdx && !FarmingMacroFeature.INSTANCE.canHandleCount(plotIdx);
    }

    private static void flyToPlotCenter(PestVacuumController self, int plotIdx) {
        setMode(PestVacuumController.Mode.FLYING_TO_PLOT);
        NebulaChatLogger.logText("Pest Macro", "Flying to center of infested Plot " + plotIdx);
        SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(self.createPosition(plotIdx));
        MacroTravelSettings travelConfig = PestMacroFeature.INSTANCE.getTravelConfig();
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            PestVacuumController::processTargetAlternate,
            (Function1) str -> PestVacuumController.resolveInfestedPlot(plotIdx, (String) str),
            (Function1) pathPlan -> PestVacuumController.resolveCount(plotIdx, (PathPlan) pathPlan),
            PestVacuumController.nestedState
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            pathSettings,
            null,
            8,
            null
        );
    }

    public static void teleportToBarn() {
        setMode(PestVacuumController.Mode.WAITING_FOR_TELEPORT);
        PestVacuumController.secondaryLastUpdateInstant = System.INSTANCE.now();
        NebulaChatLogger.valueWithDefaults("/tptoplot barn", false, 2, null);
    }

    public static void handleUnreachableTarget(PestVacuumController self, String targetLabel, boolean immediate) {
        if (!self.isRunning()) {
            return;
        }
        blacklistCurrentPlotIfNeeded(self);
        resetTrackingTarget(self);
        Instant failureStart = PestVacuumController.internalLastUpdateInstant;
        if (failureStart == null) {
            failureStart = System.INSTANCE.now();
            PestVacuumController.internalLastUpdateInstant = failureStart;
        }
        long twoSeconds = DurationKt.toDuration(2, DurationUnit.SECONDS);
        long elapsed = KotlinStdlib.instantMinus(System.INSTANCE.now(), failureStart);
        if (!immediate && KotlinStdlib.durationCompare(elapsed, twoSeconds) < 0) {
            setMode(PestVacuumController.Mode.TRACKING);
            return;
        }
        if (PestVacuumController.enabled) {
            long retryDelay = DurationKt.toDuration(30, DurationUnit.SECONDS);
            PestVacuumController.extendedLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), retryDelay);
            abortWithError(self, "Unable to reach " + targetLabel + ". Retrying in 30 seconds.");
            return;
        }
        escapeToNearestPlotOrBarn(self, targetLabel, immediate);
    }

    private static void escapeToNearestPlotOrBarn(PestVacuumController self, String targetLabel, boolean immediate) {
        setBarnEscapeUsed(true);
        PestVacuumController.internalLastUpdateInstant = null;
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Integer nearestPlot = findNearestEligiblePlot(self, playerPos);
        String destinationName = nearestPlot != null ? "Plot " + nearestPlot.intValue() : "Barn";
        String logMessage = immediate
            ? "Unable to reach " + targetLabel + ", teleporting to " + destinationName
            : "Unable to fly for 2s, teleporting to " + destinationName;
        NebulaChatLogger.logText("Pest Macro", logMessage);
        if (!canFlyUpward(self)) {
            NebulaChatLogger.processTextPrimary(
                "Pest Macro",
                "Cannot escape beneath the farm ceiling. Teleporting to " + destinationName + " to continue pest cleanup."
            );
        }
        if (nearestPlot != null) {
            self.processCount(nearestPlot.intValue());
            return;
        }
        self.processTargetPrimary();
    }

    private static Integer findNearestEligiblePlot(PestVacuumController self, Vec3 playerPos) {
        int currentPlot = self.computeCount(playerPos);
        Integer bestPlot = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (Object item : PestVacuumController.primaryItemSet) {
            int candidate = ((Number) item).intValue();
            boolean excluded = candidate == currentPlot
                || (PestVacuumController.index != null && candidate == PestVacuumController.index.intValue())
                || FarmingMacroFeature.INSTANCE.canHandleCount(candidate);
            if (excluded) {
                continue;
            }
            double distSq = self.createPosition(candidate).distanceToSqr(playerPos);
            if (bestPlot == null || Double.compare(bestDistSq, distSq) > 0) {
                bestPlot = candidate;
                bestDistSq = distSq;
            }
        }
        return bestPlot;
    }

    public static void finishWithCallback(PestVacuumController self) {
        Runnable callback = PestVacuumController.primaryNestedState.getCallback();
        self.stopTask();
        if (callback != null) {
            callback.run();
        }
    }

    public static void abortWithError(PestVacuumController self, String message) {
        Runnable callback = PestVacuumController.primaryNestedState.getCallback();
        NebulaChatLogger.processTextSecondary("Pest Macro", message);
        self.stopTask();
        if (callback != null) {
            callback.run();
        }
    }

    public static void logStartupError(PestVacuumController.Settings settings, String message) {
        NebulaChatLogger.processTextSecondary("Pest Macro", message);
        Runnable callback = settings.getCallback();
        if (callback != null) {
            callback.run();
        }
    }

    public static void resetTrackingTarget(PestVacuumController self) {
        PestVacuumController.pair = null;
        PestVacuumController.position = null;
        PestVacuumController.secondaryItems.clear();
        PestVacuumController.primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        releasePositionAim();
    }

    public static Unit releasePositionAim() {
        RotationHandle rotationHandle = RotationController.INSTANCE.getRotationHandle();
        if (rotationHandle == null) {
            return null;
        }
        if (!(rotationHandle.getClientInterface() instanceof PositionAim)) {
            return null;
        }
        rotationHandle.processTarget();
        return Unit.INSTANCE;
    }

    public static void aimAtArmorStand(ArmorStand target, Vec3 targetPos) {
        boolean targetChanged = target != PestVacuumController.armorStand;
        PestVacuumController.armorStand = target;
        boolean pathingActive = PathfindingEngine.INSTANCE.hasPathfindingEngine();
        boolean holdingIdle = !targetChanged && isIdleLookActive();
        if (holdingIdle && !pathingActive && isWithinIdleAimThreshold(targetPos)) {
            return;
        }
        Vec3 aimPoint = resolveJitteredAimPoint(targetPos, targetChanged, holdingIdle);
        Runnable onComplete = () -> PestVacuumController.processArmorStand(target);
        Runnable completionCallback = !pathingActive ? onComplete : null;
        RotationTarget positionAim = new PositionAim(aimPoint, 0.25);
        AimSettings aimSettings = new AimSettings(0.7, false, pathingActive, null, null, completionCallback, 26, null);
        RotationHandle handle = RotationController.INSTANCE.computeRotationHandle(positionAim, aimSettings, targetChanged);
        if (!pathingActive && handle.isState()) {
            onComplete.run();
        }
    }

    private static boolean isIdleLookActive() {
        if (PestVacuumController.secondaryPair == null) {
            return false;
        }
        IdleLookHandle idleHandle = (IdleLookHandle) PestVacuumController.secondaryPair.getFirst();
        return RotationController.INSTANCE.isState(idleHandle);
    }

    private static boolean isWithinIdleAimThreshold(Vec3 targetPos) {
        Rotation idleRotation = (Rotation) PestVacuumController.secondaryPair.getSecond();
        Rotation desired = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, targetPos, null, 2, null);
        return idleRotation.computeDistance(desired) < 6.0F;
    }

    private static Vec3 resolveJitteredAimPoint(Vec3 targetPos, boolean targetChanged, boolean holdingIdle) {
        if (!targetChanged && !holdingIdle && PestVacuumController.primaryPair != null) {
            Vec3 cachedOrigin = (Vec3) PestVacuumController.primaryPair.getFirst();
            Vec3 cachedAim = (Vec3) PestVacuumController.primaryPair.getSecond();
            if (cachedOrigin.distanceTo(targetPos) <= 3.0 && cachedAim != null) {
                return cachedAim;
            }
        }
        Vec3 jittered = targetPos.add(
            Random.Default.nextDouble(-1.0, 1.0) * 0.4,
            Random.Default.nextDouble(-0.5, 1.0) * 0.4,
            Random.Default.nextDouble(-1.0, 1.0) * 0.4
        );
        PestVacuumController.primaryPair = TuplesKt.to(targetPos, jittered);
        return jittered;
    }

    public static void recordIdleLookForTarget(ArmorStand target) {
        IdleLookHandle idleHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            3.0F,
            0.5,
            0.0,
            null,
            0.0,
            28,
            null
        );
        Vec3 headPos = target.position().add(0.0, (double) target.getBbHeight() - 0.3, 0.0);
        Rotation targetRotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, headPos, null, 2, null);
        PestVacuumController.secondaryPair = TuplesKt.to(idleHandle, targetRotation);
    }

    public static void blacklistCurrentPlotIfNeeded(PestVacuumController self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        int currentPlot = self.computeCount(player.position());
        int resolvedPlot = currentPlot;
        if (PestVacuumController.index != null && PestVacuumController.index.intValue() == currentPlot) {
            resolvedPlot = PestVacuumController.index.intValue();
        }
        if (resolvedPlot <= 0 || FarmingMacroFeature.INSTANCE.canHandleCount(resolvedPlot)) {
            return;
        }
        boolean nearCenter = !(WorldUtils.horizontalDistance(player.position(), self.createPosition(resolvedPlot)) > 2.5);
        if (nearCenter || !canFlyUpward(self)) {
            FarmingMacroFeature.INSTANCE.applyCount(resolvedPlot);
            NebulaChatLogger.logText("Pest Macro", "Automatically blacklisted plot " + resolvedPlot);
        }
    }

    public static boolean hasTrapdoorAbovePlayer() {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        Sequence sequence = BlockQueryUtil.boxPositions(
            WorldUtils.toBlockPos(eyePos).offset(-1, 0, -1),
            WorldUtils.toBlockPos(eyePos).offset(1, 3, 1)
        );
        Iterator it = sequence.iterator();
        while (it.hasNext()) {
            BlockPos pos = (BlockPos) it.next();
            if (WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof TrapDoorBlock) {
                return true;
            }
        }
        return false;
    }

    public static boolean canFlyUpward(PestVacuumController self) {
        if (self.isStatePrimary()) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return MinecraftAccessor.getLevel().noCollision(player, player.getBoundingBox().expandTowards(0.0, 3.0, 0.0));
    }

    public static void evaluateBarnShortcut(PestVacuumController self, PathPlan pathPlan, Vec3 dest) {
        if (!self.isRunning() || PestVacuumController.enabled || !pathPlan.isFound()) {
            return;
        }
        if (self.computeCount(MinecraftAccessor.getPlayer().position()) == 0) {
            return;
        }
        double barnShortcutTicks = self.createPosition(0).distanceTo(dest) * 1.05 + 120.0;
        if ((double) pathPlan.getTicks() <= barnShortcutTicks) {
            return;
        }
        int plannedTicks = (int) pathPlan.getTicks();
        int estimatedBarnTicks = (int) barnShortcutTicks;
        NebulaChatLogger.logText(
            "Pest Macro",
            "Plan to " + dest + " takes " + plannedTicks + " ticks, about " + estimatedBarnTicks + " through the Barn, teleporting there"
        );
        setBarnEscapeUsed(true);
        int destPlot = self.computeCount(dest);
        if (destPlot > 0) {
            PestVacuumController.index = destPlot;
        }
        self.resetState();
        self.processTargetPrimary();
    }

    public static Vec3 plotCenterPosition(int plotId) {
        int gridIdx = PestVacuumController.items.indexOf(plotId);
        return new Vec3((double) (gridIdx % 5 - 2) * 96.0, 80.0, (double) (gridIdx / 5 - 2) * 96.0);
    }

    public static int computePlotAtPosition(Vec3 pos) {
        int chunkX = (int) Math.floor(pos.x / 16.0);
        int chunkZ = (int) Math.floor(pos.z / 16.0);
        int gridX = findPlotGridAxis(chunkX);
        int gridZ = findPlotGridAxis(chunkZ);
        if (gridX < 0 || gridZ < 0) {
            return -1;
        }
        return ((Number) PestVacuumController.items.get(gridZ * 5 + gridX)).intValue();
    }

    private static int findPlotGridAxis(int chunkCoord) {
        for (int i = 0; i < PLOT_GRID_RANGES.length; i++) {
            IntRange range = PLOT_GRID_RANGES[i];
            if (chunkCoord >= range.getFirst() && chunkCoord <= range.getLast()) {
                return i;
            }
        }
        return -1;
    }

    public static void setBarnEscapeUsed(boolean used) {
        if (PestVacuumController.enabled != used) {
            NebulaChatLogger.logText("Pest Macro", "Barn escape used: " + used);
        }
        PestVacuumController.enabled = used;
    }

    public static void setMode(PestVacuumController.Mode mode) {
        if (PestVacuumController.secondaryNestedState != mode) {
            NebulaChatLogger.logText("Pest Macro", PestVacuumController.secondaryNestedState + " -> " + mode);
        }
        PestVacuumController.secondaryNestedState = mode;
    }

    public static String formatModeText() {
        String lower = KotlinStdlib.replaceChar(
            PestVacuumController.secondaryNestedState.name().toLowerCase(Locale.ROOT),
            '_',
            ' ',
            false,
            4
        );
        if (lower.isEmpty()) {
            return lower;
        }
        return CharsKt.titlecase(lower.charAt(0)) + lower.substring(1);
    }

    public static Unit handleApproachFailure(PestVacuumController self, PestType pestType, ArmorStand stand) {
        if (!self.isStateSecondary()) {
            self.processText(pestType.getDisplayName(), true);
            return Unit.INSTANCE;
        }
        BiFunction sumInts = (left, right) -> PestVacuumController.resolveIndex(
            (Function2) (a, b) -> KotlinReflectBridge.unboxInt(a) + KotlinReflectBridge.unboxInt(b),
            left,
            right
        );
        Integer attempts = (Integer) PestVacuumController.lookupMap.merge(stand.getId(), 1, sumInts);
        NebulaChatLogger.logText(
            "Pest Macro",
            "Failed to approach " + pestType.getDisplayName() + " #" + stand.getId() + " (" + attempts + "/2)"
        );
        PestVacuumController.pair = null;
        PestVacuumController.position = null;
        return Unit.INSTANCE;
    }
}
