package zip.nebula.client.feature.farming;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.macro.SqueakyMousematController;
import zip.nebula.client.feature.farming.pest.PestSwapSettings;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

final class FarmingMacroRouteSupport {
    private FarmingMacroRouteSupport() {
    }

    static Vec3 findClosestLaneEndpoint(FarmingRouteSnapshot snapshot) {
        List<Vec3> endpoints = new ArrayList<>();
        for (Object item : snapshot.getLanes()) {
            FarmingRouteLane lane = (FarmingRouteLane) item;
            endpoints.add(lane.getStart());
            endpoints.add(lane.getEnd());
        }
        if (endpoints.isEmpty()) {
            throw new NoSuchElementException();
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Vec3 best = endpoints.get(0);
        double bestDist = best.distanceTo(playerPos);
        for (int i = 1; i < endpoints.size(); i++) {
            Vec3 candidate = endpoints.get(i);
            double dist = candidate.distanceTo(playerPos);
            if (Double.compare(bestDist, dist) > 0) {
                best = candidate;
                bestDist = dist;
            }
        }
        return best;
    }

    static void updateStateSecondary(FarmingMacroFeature self) {
        if (FarmingMacroFeature.farmingRouteLane == null) {
            self.updateStateInitial();
            return;
        }
        FarmingRouteLane lane = FarmingMacroFeature.farmingRouteLane;
        if (RotationController.INSTANCE.isStateSecondary() || RotationController.INSTANCE.isRunning()) {
            self.applyEnabled(false, false, false);
            return;
        }
        if (FarmingRouteStore.INSTANCE.isReadyPrimary()) {
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Starting rewarp from " + self.computeLabelPrimary(lane)
                    + " pos=" + NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position())
            );
            self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
            return;
        }
        SkyblockCropType cropType = resolveActiveCropType();
        if (cropType == null) {
            self.applyLabelPrimary("Selected farm has no farm type.");
            return;
        }
        if (!FarmingToolCatalog.INSTANCE.canHandleWheat(cropType)) {
            if (!FarmingToolCatalog.INSTANCE.canHandleWheatSecondary(cropType)) {
                self.applyLabelPrimary("You don't have a " + cropType.getLabel() + " farming tool in your inventory.");
                return;
            }
            FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
            self.applySkyblockCropType(cropType);
            return;
        }
        if (HotbarSwapManager.INSTANCE.isState()) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
            return;
        }
        tickActiveLaneMovement(self, lane);
    }

    private static SkyblockCropType resolveActiveCropType() {
        if (FarmingMacroFeature.farmingRouteSnapshot == null) {
            return null;
        }
        FarmSetup setup = FarmingMacroFeature.farmingRouteSnapshot.getSetup();
        return setup != null ? setup.getFarmType() : null;
    }

    private static void tickActiveLaneMovement(FarmingMacroFeature self, FarmingRouteLane lane) {
        self.applyFarmingInput(lane.getFrom().getInput(), true);
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (KotlinStdlib.durationCompare(
            FarmingMacroFeature.contextFallback.getElapsedDuration(),
            self.computeTimestamp(lane)
        ) > 0) {
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Lane timeout on " + self.computeLabelPrimary(lane)
                    + " progress=" + NebulaRuntime.formatText(lane.resolveDistanceForVec(playerPos))
                    + " laneDistance=" + NebulaRuntime.formatText(lane.resolveDistanceForVecSecondary(playerPos))
                    + " stoppedTicks=" + FarmingMacroFeature.tickCounter
                    + " pos=" + NebulaRuntime.resolveTextEntry(playerPos)
                    + " end=" + NebulaRuntime.resolveTextEntry(lane.getEnd())
                    + ", rewarping"
            );
            self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
            return;
        }
        String completion = self.computeLabel(lane);
        if (completion != null) {
            FarmingMacroFeature.INSTANCE.applyLabel(completion);
            return;
        }
        if (FarmingMacroFeature.tickCounter >= 100) {
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Stuck on " + self.computeLabelPrimary(lane)
                    + " for " + FarmingMacroFeature.tickCounter
                    + " ticks pos=" + NebulaRuntime.resolveTextEntry(playerPos)
                    + " end=" + NebulaRuntime.resolveTextEntry(lane.getEnd())
                    + ", rewarping"
            );
            self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
        }
    }

    static FarmSetup resolveFarmSetupForVec(FarmingMacroFeature self, Vec3 pos) {
        List<FarmingRouteSnapshot> validSnapshots = new ArrayList<>();
        for (Object item : FarmingRouteStore.INSTANCE.getItems()) {
            FarmSetup setup = (FarmSetup) item;
            FarmingRouteSnapshot snapshot = FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(setup);
            SkyblockCropType cropType = snapshot.getSetup().getFarmType();
            if (snapshot.isState() && cropType != null && FarmingToolCatalog.INSTANCE.canHandleWheatSecondary(cropType)) {
                validSnapshots.add(snapshot);
            }
        }
        FarmingRouteSnapshot closest = null;
        double bestDist = Double.POSITIVE_INFINITY;
        for (FarmingRouteSnapshot snapshot : validSnapshots) {
            double dist = FarmRouteValidator.INSTANCE.computeDistance(snapshot, pos);
            if (closest == null || Double.compare(bestDist, dist) > 0) {
                closest = snapshot;
                bestDist = dist;
            }
        }
        if (closest != null && FarmRouteValidator.INSTANCE.canHandleFarmingRouteSnapshot(closest, pos, 10.0)) {
            return closest.getSetup();
        }
        return null;
    }

    static Vec3 computeVec(FarmingMacroFeature self, FarmingRouteSnapshot snapshot) {
        Iterator<?> it = snapshot.getSetup().getNodes().iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int maxY = ((FarmingNode) it.next()).getPos().getY();
        while (it.hasNext()) {
            int y = ((FarmingNode) it.next()).getPos().getY();
            if (y > maxY) {
                maxY = y;
            }
        }
        List<Vec3> topCenters = new ArrayList<>();
        for (Object item : snapshot.getSetup().getNodes()) {
            FarmingNode node = (FarmingNode) item;
            if (node.getPos().getY() == maxY) {
                topCenters.add(WorldUtils.topCenterOf(node.getPos().getBlockPos()));
            }
        }
        if (topCenters.isEmpty()) {
            throw new NoSuchElementException();
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Vec3 best = topCenters.get(0);
        double bestDist = best.distanceTo(playerPos);
        for (int i = 1; i < topCenters.size(); i++) {
            Vec3 candidate = topCenters.get(i);
            double dist = candidate.distanceTo(playerPos);
            if (Double.compare(bestDist, dist) > 0) {
                best = candidate;
                bestDist = dist;
            }
        }
        return best;
    }

    static void updateStatePrimary(FarmingMacroFeature self) {
        FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
        FarmingPosition routePos = FarmingRouteStore.INSTANCE.getFarmingPosition();
        BlockPos expectedPos = routePos != null ? routePos.getBlockPos() : null;
        if (expectedPos == null) {
            expectedPos = FarmingRouteStore.INSTANCE.getBlockPos();
        }
        if (expectedPos == null) {
            self.applyLabelPrimary("Selected setup spawn is missing.");
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextAlt, false, 1, null)) {
            self.applyLabelPrimary("Timed out waiting for /warp garden.");
            return;
        }
        boolean screenClear = MinecraftAccessor.getInstance().gui.screen() == null
            || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen;
        if (!screenClear || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (self.isReadyPrimary()
            || !player.onGround()
            || WorldUtils.horizontalDistance(player.getDeltaMovement(), Vec3.ZERO) > 0.03) {
            return;
        }
        if (WorldUtils.blockDistance(MobHeadTextureUtil.resolveBlockPosForEntity(player), expectedPos) > 2.0) {
            if (FarmingMacroFeature.vec != null && player.position().distanceTo(FarmingMacroFeature.vec) > 2.0) {
                self.applyBlockPos(expectedPos);
            }
            return;
        }
        self.applyNoneOption(FarmingMacroFeature.NoneOption.RESTORING_SETUP);
        PestSwapSettings.INSTANCE.applyFunctionPrimary(
            (Function0) () -> {
                FarmingMacroFeature.processFarmingMacroFeature(self);
                return Unit.INSTANCE;
            },
            (Function1) reason -> {
                FarmingMacroFeature.processFarmingMacroFeature(self, (String) reason);
                return Unit.INSTANCE;
            }
        );
    }

    static void updateStateActive(FarmingMacroFeature self) {
        if (FarmingMacroFeature.farmingRouteSnapshot == null) {
            return;
        }
        FarmSetup setup = FarmingMacroFeature.farmingRouteSnapshot.getSetup();
        FarmingPosition startPos = setup != null ? setup.getFarmingPosition() : null;
        if (startPos == null) {
            return;
        }
        FarmingPosition playerRoutePos = FarmRouteUtils.toRoutePos(
            MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer())
        );
        if (!Objects.equals(playerRoutePos, startPos)) {
            return;
        }
        Float savedYaw = FarmingRouteStore.INSTANCE.getFactor();
        boolean yawAligned = savedYaw != null
            && Math.abs(Rotation.COMPANION.resolveFactorAlt(savedYaw.floatValue() - MinecraftAccessor.getPlayer().getYRot())) <= 20.0F;
        if (Objects.equals(FarmingRouteStore.INSTANCE.getFarmingPosition(), startPos) && yawAligned) {
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextActive, false, 1, null)) {
            return;
        }
        FarmingMacroFeature.contextActive.reset();
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Garden spawn is at " + FarmingRouteStore.INSTANCE.getFarmingPosition()
                + " facing " + savedYaw
                + ", moving it to this farm's start " + startPos
                + " facing " + MinecraftAccessor.getPlayer().getYRot()
        );
        NebulaChatLogger.valueWithDefaults("/setspawn", false, 2, null);
    }

    static void updateStateFallback(FarmingMacroFeature self) {
        if (FarmingMacroFeature.farmingRouteLane == null) {
            self.updateStateInitial();
            return;
        }
        FarmingRouteLane lane = FarmingMacroFeature.farmingRouteLane;
        Rotation targetRot = lane.getFrom().getRotation().getRotation();
        self.applyEnabled(false, false, false);
        if (RotationController.INSTANCE.isStateSecondary() || RotationController.INSTANCE.isRunning()) {
            return;
        }
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        if (currentRot.computeDistance(targetRot) > 0.1F
            && SqueakyMousematController.INSTANCE.isState(targetRot, self.getMacroName())) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            return;
        }
        if (Math.abs(currentRot.resolveRotationSecondary(targetRot).getYaw()) > 1.0F
            || currentRot.computeDistance(targetRot) > 3.0F) {
            RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new ViewAim(targetRot, 1.0F),
                new AimSettings(false),
                false,
                4,
                null
            );
            return;
        }
        if (!SqueakyMousematController.INSTANCE.isSQUEAKYMOUSEMAT()) {
            self.updateStateActive();
            FarmingMacroFeature.tickCounter = 0;
            FarmingMacroFeature.contextFallback.reset();
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Starting " + self.computeLabelPrimary(lane)
                    + " keys=" + lane.getFrom().getInput().getText()
                    + " timeout=" + KotlinStdlib.durationInWholeSeconds(self.computeTimestamp(lane))
                    + "s pos=" + NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position())
            );
            self.applyNoneOption(
                lane.getKind() == FarmSegmentType.DROPDOWN
                    ? FarmingMacroFeature.NoneOption.DROPDOWN
                    : FarmingMacroFeature.NoneOption.MOVING
            );
        }
    }

    static void applyLabel(FarmingMacroFeature self, String completionReason) {
        self.applyEnabled(false, false, false);
        if (FarmingMacroFeature.farmingRouteSnapshot == null) {
            self.applyLabelPrimary("No validated route snapshot.");
            return;
        }
        if (FarmingMacroFeature.farmingRouteLane == null) {
            self.updateStateInitial();
            return;
        }
        FarmingRouteSnapshot snapshot = FarmingMacroFeature.farmingRouteSnapshot;
        FarmingRouteLane previousLane = FarmingMacroFeature.farmingRouteLane;
        int nextIdx = previousLane.getIndex() % snapshot.getLanes().size();
        FarmingRouteLane nextLane = (FarmingRouteLane) snapshot.getLanes().get(nextIdx);
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Completing " + self.computeLabelPrimary(previousLane)
                + " completion=" + completionReason
                + " pos=" + NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position())
                + " nextLane=" + nextLane.getIndex()
        );
        FarmingMacroFeature.farmingRouteLane = nextLane;
        FarmingMacroFeature.tickCounter = 0;
        self.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
        if (!Objects.equals(nextLane.getFrom().getInput(), previousLane.getFrom().getInput())) {
            self.applyTimestamp(self.getTimestamp());
        } else {
            self.updateStateFallback();
            if (self.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING) {
                self.updateStateSecondary();
            }
        }
    }

    static Vec3 computeVecPrimary(FarmingMacroFeature self, FarmingRouteSnapshot snapshot) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Iterator<?> it = snapshot.getLanes().iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        FarmingRouteLane bestLane = (FarmingRouteLane) it.next();
        double bestDist = bestLane.resolveDistanceForVecSecondary(playerPos);
        while (it.hasNext()) {
            FarmingRouteLane candidate = (FarmingRouteLane) it.next();
            double dist = candidate.resolveDistanceForVecSecondary(playerPos);
            if (Double.compare(bestDist, dist) > 0) {
                bestLane = candidate;
                bestDist = dist;
            }
        }
        return bestLane.getStart().lerp(
            bestLane.getEnd(),
            RangesKt.coerceIn(bestLane.resolveDistanceForVec(playerPos), 0.0, 1.0)
        );
    }

    static void applyFarmSetupPrimary(FarmingMacroFeature self, FarmSetup targetSetup) {
        if (!self.isReadyPending()) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Farming Macro must be farming to switch farms.");
            return;
        }
        String currentName = null;
        if (FarmingMacroFeature.farmingRouteSnapshot != null
            && FarmingMacroFeature.farmingRouteSnapshot.getSetup() != null) {
            currentName = FarmingMacroFeature.farmingRouteSnapshot.getSetup().getName();
        }
        if (Objects.equals(targetSetup.getName(), currentName)) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Already farming '" + targetSetup.getName() + "'.");
        } else if (!FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(targetSetup).isState()) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Farm '" + targetSetup.getName() + "' isn't finished.");
        } else {
            self.applyNoneOption(new JacobSContestFeature.FarmSwitch(targetSetup, false), "by command");
        }
    }

    static void updateStateAlt(FarmingMacroFeature self) {
        if (FarmingMacroFeature.farmingRouteLane == null) {
            self.updateStateInitial();
            return;
        }
        FarmingRouteLane lane = FarmingMacroFeature.farmingRouteLane;
        if (RotationController.INSTANCE.isStateSecondary() || RotationController.INSTANCE.isRunning()) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
            return;
        }
        FarmingMacroFeature.processFarmingMacroFeature(self, lane.getFrom().getInput(), false, 2, null);
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (MinecraftAccessor.getPlayer().onGround() && playerPos.distanceTo(lane.getEnd()) <= 1.3) {
            self.applyLabel("dropdown landed");
        } else if (KotlinStdlib.durationCompare(
            FarmingMacroFeature.contextFallback.getElapsedDuration(),
            DurationKt.toDuration(8, DurationUnit.SECONDS)
        ) > 0) {
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Dropdown timeout on " + self.computeLabelPrimary(lane)
                    + " pos=" + NebulaRuntime.resolveTextEntry(playerPos)
                    + " end=" + NebulaRuntime.resolveTextEntry(lane.getEnd())
            );
            self.applyLabelPrimary("Dropdown landing timed out.");
        }
    }

    static String computeLabel(FarmingMacroFeature self, FarmingRouteLane lane) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean nearEnd = player.position().distanceTo(lane.getEnd()) <= 0.9;
        if (player.onGround() && WorldUtils.horizontalDistance(player.getDeltaMovement(), Vec3.ZERO) < 0.01) {
            FarmingMacroFeature.tickCounter++;
        } else {
            FarmingMacroFeature.tickCounter = 0;
        }
        return switch (lane.getKind()) {
            case LANE -> {
                if (nearEnd && self.canHandleFarmingRouteLane(lane, player.position())) {
                    yield "target plane crossed";
                }
                yield nearEnd && FarmingMacroFeature.tickCounter >= 3 ? "stopped at target" : null;
            }
            case DROPDOWN -> player.onGround() && nearEnd ? "dropdown landed" : null;
            case REWARP -> FarmingRouteStore.INSTANCE.isReadyPrimary() ? "standing on rewarp" : null;
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    static void updateStateInitial(FarmingMacroFeature self) {
        if (FarmingMacroFeature.farmingRouteSnapshot == null) {
            self.applyLabelPrimary("No validated route snapshot.");
            return;
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        FarmingRouteLane lane = FarmRouteValidator.INSTANCE.computeFarmingRouteLane(
            FarmingMacroFeature.farmingRouteSnapshot,
            playerPos
        );
        if (lane == null) {
            self.applyLabelPrimary("Unable to reacquire route lane.");
            return;
        }
        FarmingMacroFeature.farmingRouteLane = lane;
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Found lane " + self.computeLabelPrimary(lane)
                + " laneDistance=" + NebulaRuntime.formatText(lane.resolveDistanceForVecSecondary(playerPos))
                + " pos=" + NebulaRuntime.resolveTextEntry(playerPos)
        );
        self.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
    }

    static String computeLabelPrimary(FarmingRouteLane lane) {
        FarmingPosition fromPos = lane.getFrom().getPos();
        FarmingPosition toPos = lane.getTo().getPos();
        return "lane #" + lane.getIndex() + " "
            + fromPos.getX() + "," + fromPos.getY() + "," + fromPos.getZ()
            + "->" + toPos.getX() + "," + toPos.getY() + "," + toPos.getZ()
            + " kind=" + lane.getKind();
    }

    static Unit onIndex(Integer plotIndex, FarmSetup setup, String reason) {
        if (FarmingMacroFeature.INSTANCE.getNoneOption() != FarmingMacroFeature.NoneOption.SWITCHING_FARM) {
            return Unit.INSTANCE;
        }
        if (plotIndex != null && plotIndex == 0) {
            FarmingMacroFeature.INSTANCE.applyLabelPrimary(
                "Couldn't reach '" + setup.getName() + "' after retrying through the Barn."
            );
        } else if (plotIndex != null) {
            FarmingMacroFeature.INSTANCE.handleTeleportingTo(plotIndex);
        } else {
            NebulaChatLogger.processTextPrimary(
                FarmingMacroFeature.INSTANCE.getMacroName(),
                "Couldn't get to '" + setup.getName() + "', teleporting to the Barn and retrying."
            );
            FarmingMacroFeature.INSTANCE.handleTeleportingTo(0);
        }
        return Unit.INSTANCE;
    }

    static void applyBlockPos(FarmingMacroFeature self, BlockPos expectedPos) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        BlockPos actualPos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Warp landed at " + actualPos + " instead of the saved spawn " + expectedPos
        );
        if (FarmingRouteStore.INSTANCE.getFarmingPosition() != null) {
            Pair<?, ?>[] pairs = new Pair<?, ?>[] {
                TuplesKt.to("position", NebulaRuntime.resolveTextEntry(player.position())),
                TuplesKt.to("expectedSpawn", expectedPos.getX() + "," + expectedPos.getY() + "," + expectedPos.getZ())
            };
            FarmingMacroFeature.InvalidSpawnFailsafe.INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
        }
        FarmingRouteStore.INSTANCE.applyFarmingPosition(FarmRouteUtils.toRoutePos(actualPos), player.getYRot());
        FarmingMacroFeature.farmingRouteLane = null;
        self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
    }
}
