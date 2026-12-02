package zip.nebula.client.feature.dojo;

import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.math.MathKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolder;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolderPrimary;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolderSecondary;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Launch;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Opening;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Pass;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.TimestampHolder;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Trial;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Window;
import zip.nebula.client.feature.dojo.stamina.StaminaTrialSimulator;
import zip.nebula.client.feature.dojo.stamina.StaminaWallSolver;
import zip.nebula.client.feature.dojo.stamina.StaminaWallTracker;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

final class StaminaChallengeTasks {
    private StaminaChallengeTasks() {
    }

    static void applyPlayer(StaminaChallengeFeature self, LocalPlayer player, Pass pass, Pair pair) {
        Opening opening = pass.getOpening();
        if (opening == null) {
            return;
        }
        DataHolderFallback wall = pass.getWall();
        int dir = self.computeCount(wall);
        double playerAcross = self.resolveDistanceForPlayer(player, wall.getOption());
        Pair clampedStaging = self.resolvePairForPlayer(player, pair);
        double stageX = ((Number) clampedStaging.getFirst()).doubleValue();
        double stageZ = ((Number) clampedStaging.getSecond()).doubleValue();
        if (StaminaChallengeFeature.enabledExtra && StaminaChallengeFeature.countPrimary != wall.getCount()) {
            StaminaChallengeFeature.enabledExtra = false;
            StaminaChallengeFeature.launch = null;
        }
        if (!StaminaChallengeFeature.enabledExtra
            && Math.abs(pass.getDistance() - playerAcross) > 1.2
            && self.canHandlePlayerExtra(player, stageX, stageZ)) {
            return;
        }
        if (!self.canHandlePlayer(player, self.resolveRotationForPlayer(player, pass, dir, opening))) {
            return;
        }
        executeJumpOrStage(self, player, pass, opening, wall, dir, playerAcross, stageX, stageZ);
    }

    private static void executeJumpOrStage(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening,
        DataHolderFallback wall,
        int dir,
        double playerAcross,
        double stageX,
        double stageZ
    ) {
        boolean settled = Math.abs(pass.getDistance() - playerAcross) <= 0.15
            && Math.abs(self.resolveDistanceForPlayerPrimary(player, wall.getOption())) <= 0.03
            && !player.isCrouching();
        DataHolder searchResult = (settled || StaminaChallengeFeature.enabledExtra) && player.onGround()
            ? self.resolveDataHolderForPlayer(player, pass, opening)
            : null;
        if (StaminaChallengeFeature.countFallback != wall.getCount()) {
            StaminaChallengeFeature.countFallback = wall.getCount();
            StaminaChallengeFeature.countSecondary = 0;
        }
        boolean squeezed = hasOpposingWallSoon(self, player, pass, wall, dir);
        Launch chosenLaunch = selectLaunchCandidate(searchResult, squeezed);
        StaminaChallengeFeature.countSecondary = searchResult != null ? searchResult.getCount() : 0;
        if (chosenLaunch == null && !wall.isEnabledSecondary() && pass.getWindow().getEnter() - StaminaChallengeFeature.timestamp <= 15L) {
            logNoLaunchWarning(self, player, pass, wall, playerAcross, searchResult);
        }
        if (chosenLaunch != null) {
            commitChosenLaunch(self, wall, dir, opening, searchResult, chosenLaunch, squeezed);
            return;
        }
        if (StaminaChallengeFeature.enabledExtra) {
            continuePlannedRunUp(self, wall, dir);
            return;
        }
        self.applyPlayer(
            player,
            stageX,
            stageZ,
            wall.getOption() == StaminaChallengeFeature.Option.Z,
            wall.getOption() == StaminaChallengeFeature.Option.X
        );
    }

    private static boolean hasOpposingWallSoon(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        DataHolderFallback wall,
        int dir
    ) {
        for (Object obj : StaminaChallengeFeature.entries) {
            DataHolderFallback other = (DataHolderFallback) obj;
            if (other.getOption() != wall.getOption() || other.isEnabledPrimary() || self.computeCount(other) != -dir) {
                continue;
            }
            Window otherWindow = self.resolveWindowForPlayer(player, other);
            if (otherWindow != null && otherWindow.getEnter() <= pass.getWindow().getLeave() + 20L) {
                return true;
            }
        }
        return false;
    }

    private static Launch selectLaunchCandidate(DataHolder searchResult, boolean squeezed) {
        if (searchResult == null) {
            return null;
        }
        if (searchResult.getLaunch() != null) {
            return searchResult.getLaunch();
        }
        Launch fallback = searchResult.getLaunchPrimary();
        if (fallback == null) {
            return null;
        }
        boolean allowFallback = searchResult.getCount() < StaminaChallengeFeature.countSecondary
            || squeezed
            || StaminaChallengeFeature.enabledExtra;
        return allowFallback ? fallback : null;
    }

    private static void logNoLaunchWarning(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        DataHolderFallback wall,
        double playerAcross,
        DataHolder searchResult
    ) {
        wall.setEnabledSecondary(true);
        String detail = searchResult != null
            ? searchResult.getCount() + " passed only just, " + searchResult.getLookupMap()
            : "not settled: " + self.resolveLabelForDistance(pass.getDistance() - playerAcross)
                + " off the hole, crouching " + player.isCrouching();
        long ticksLeft = pass.getWindow().getEnter() - StaminaChallengeFeature.timestamp;
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "No launch at wall " + wall.getCount() + " on tick " + StaminaChallengeFeature.timestamp
                + ", " + ticksLeft + " ticks before it covers the player: " + detail
        );
    }

    private static void commitChosenLaunch(
        StaminaChallengeFeature self,
        DataHolderFallback wall,
        int dir,
        Opening opening,
        DataHolder searchResult,
        Launch chosenLaunch,
        boolean squeezed
    ) {
        if (StaminaChallengeFeature.countExtra != wall.getCount()) {
            StaminaChallengeFeature.countExtra = wall.getCount();
            String crouchTag = chosenLaunch.isCrouch() ? " crouched" : "";
            Launch safeLaunch = searchResult != null ? searchResult.getLaunch() : null;
            String marginTag = chosenLaunch == safeLaunch ? "" : ", only just";
            String squeezeTag = squeezed ? ", squeezed" : "";
            int pingMs = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistancePrimary());
            int jitterMs = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistance());
            NebulaChatLogger.logText(
                "Dojo Stamina",
                "Running at wall " + wall.getCount() + " on tick " + StaminaChallengeFeature.timestamp
                    + ": " + chosenLaunch.getRunUp() + " ticks on the ground, then the jump" + crouchTag
                    + ", past in " + chosenLaunch.getTicks() + marginTag + squeezeTag
                    + ", opening rows " + opening.getBottom() + ".." + opening.getTop()
                    + ", " + pingMs + " ms \u00b1 " + jitterMs
            );
        }
        StaminaChallengeFeature.launch = chosenLaunch;
        StaminaChallengeFeature.timestampSecondary = StaminaChallengeFeature.timestamp;
        StaminaChallengeFeature.countPrimary = wall.getCount();
        self.applyDataHolderFallback(wall, dir, chosenLaunch.getRunUp() == 0, chosenLaunch.isCrouch());
    }

    private static void continuePlannedRunUp(StaminaChallengeFeature self, DataHolderFallback wall, int dir) {
        Launch planned = StaminaChallengeFeature.launch;
        int remainingRunUp = (planned != null ? planned.getRunUp() : 0)
            - (int) (StaminaChallengeFeature.timestamp - StaminaChallengeFeature.timestampSecondary);
        if (remainingRunUp <= 0) {
            NebulaChatLogger.logText(
                "Dojo Stamina",
                "No launch passes at wall " + wall.getCount() + " on tick " + StaminaChallengeFeature.timestamp
                    + ", jumping as planned on tick " + StaminaChallengeFeature.timestampSecondary
            );
        }
        self.applyDataHolderFallback(wall, dir, remainingRunUp <= 0, planned != null && planned.isCrouch());
    }

    static DataHolderSecondary computeDataHolderSecondary(StaminaChallengeFeature self, LocalPlayer player) {
        Pass passX = self.resolvePassForPlayer(player, StaminaChallengeFeature.Option.X);
        Pass passZ = self.resolvePassForPlayer(player, StaminaChallengeFeature.Option.Z);
        Pass earliestAny = pickEarlierPass(passX, passZ);
        Pass jumpX = passX != null && passX.getOpening() != null ? passX : null;
        Pass jumpZ = passZ != null && passZ.getOpening() != null ? passZ : null;
        Pass earliestJump = pickEarlierPass(jumpX, jumpZ);
        Pass otherPass = earliestJump == passX ? passZ : passX;
        boolean waitOnStandingFirst = shouldWaitOnStandingPass(self, earliestJump, otherPass);
        if (earliestJump != null && !waitOnStandingFirst) {
            Pair staging = self.resolvePairForPlayer(player, earliestJump, self.computeCount(earliestJump.getWall()));
            boolean lockX = earliestJump.getWall().getOption() == StaminaChallengeFeature.Option.Z;
            boolean lockZ = earliestJump.getWall().getOption() == StaminaChallengeFeature.Option.X;
            return new DataHolderSecondary(earliestJump, staging, earliestJump, lockX, lockZ);
        }
        BlockPos center = StaminaChallengeFeature.blockPos;
        double targetX = passZ != null ? passZ.getDistance() : (double) center.getX() + 0.5;
        double targetZ = passX != null ? passX.getDistance() : (double) center.getZ() + 0.5;
        return new DataHolderSecondary(null, TuplesKt.to(targetX, targetZ), earliestAny, passZ != null, passX != null);
    }

    private static Pass pickEarlierPass(Pass first, Pass second) {
        if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }
        return first.getWindow().getEnter() <= second.getWindow().getEnter() ? first : second;
    }

    private static boolean shouldWaitOnStandingPass(StaminaChallengeFeature self, Pass jumpPass, Pass otherPass) {
        if (jumpPass == null || otherPass == null || otherPass.getOpening() != null) {
            return false;
        }
        Window jumpAtStandingPos = self.computeWindow(jumpPass.getWall(), otherPass.getDistance());
        return jumpAtStandingPos != null && jumpAtStandingPos.getEnter() > otherPass.getWindow().getLeave();
    }

    static void applyPlayer(StaminaChallengeFeature self, LocalPlayer player, DataHolderSecondary plan) {
        DataHolderPrimary jumpState = StaminaChallengeFeature.dataHolderPrimary;
        if (jumpState != null) {
            self.applyPlayerAlt(player, jumpState);
            return;
        }
        Pass activePass = plan.getPass();
        if (activePass != null) {
            self.applyPlayer(player, activePass, plan.getPair());
            return;
        }
        if (StaminaChallengeFeature.enabledExtra) {
            NebulaChatLogger.logText(
                "Dojo Stamina",
                "Dropped the run at wall " + StaminaChallengeFeature.countExtra
                    + " on tick " + StaminaChallengeFeature.timestamp + ", the plan changed"
            );
        }
        StaminaChallengeFeature.enabledExtra = false;
        Pair clamped = self.resolvePairForPlayer(player, plan.getPair());
        double targetX = ((Number) clamped.component1()).doubleValue();
        double targetZ = ((Number) clamped.component2()).doubleValue();
        if (!self.canHandlePlayerExtra(player, targetX, targetZ)) {
            float cardinalYaw = (float) MathKt.roundToInt(player.getYRot() / 90.0F) * 90.0F;
            if (self.canHandlePlayerAlt(player, cardinalYaw)) {
                self.applyPlayer(player, targetX, targetZ, plan.isEnabled(), plan.isEnabledPrimary());
            }
        }
    }

    static void applyPlayerAlt(StaminaChallengeFeature self, LocalPlayer player, DataHolderPrimary jumpState) {
        DataHolderFallback wall = jumpState.getDataHolderFallback();
        double orientedAlong = (double) (-jumpState.getCount()) * self.resolveDistanceForPlayerSecondary(player, wall.getOption());
        boolean pastWall = orientedAlong - 0.3 > self.resolveDistanceForCount(wall.getCountPrimary(), jumpState.getCount()) + 1.0;
        boolean stillActive = (!pastWall || !player.onGround())
            && StaminaChallengeFeature.timestamp - jumpState.getTimestamp() <= 40L
            && StaminaChallengeFeature.entries.contains(wall);
        if (stillActive) {
            StaminaChallengeFeature.enabledFallback = true;
            if (pastWall) {
                MovementController.OverrideClientInput.INSTANCE.setOverrides(false, false, false, false, false, false, false);
            } else {
                boolean sneakInAir = jumpState.isEnabled() && !player.onGround();
                self.applyEnabled(false, sneakInAir, !sneakInAir);
            }
            return;
        }
        StaminaChallengeFeature.dataHolderPrimary = null;
        String status = pastWall ? "past it" : "not past it";
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Jump through wall " + wall.getCount() + " over on tick " + StaminaChallengeFeature.timestamp
                + ", " + status + ", at " + self.resolveLabelForDistance(player.getX()) + ","
                + self.resolveLabelForDistance(player.getY() - (double) StaminaChallengeFeature.count) + " up,"
                + self.resolveLabelForDistance(player.getZ())
        );
        self.updateState();
    }

    static Trial resolveTrialForPlayer(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening,
        int jumpTick,
        boolean crouchAfterJump,
        double speedMultiplier,
        double tickShift
    ) {
        return StaminaTrialSimulator.simulateJumpTrial(
            self, player, pass, opening, jumpTick, crouchAfterJump, speedMultiplier, tickShift
        );
    }

    static boolean canHandlePlayer(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening,
        int jumpTick,
        boolean crouchAfterJump
    ) {
        return StaminaTrialSimulator.isLaunchRobust(self, player, pass, opening, jumpTick, crouchAfterJump);
    }

    static DataHolder resolveDataHolderForPlayer(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening
    ) {
        return StaminaTrialSimulator.findBestLaunch(self, player, pass, opening);
    }

    static void applyPlayer(StaminaChallengeFeature self, LocalPlayer player) {
        StaminaTrialSimulator.refreshJumpTrajectory(self, player);
    }

    static double resolveDistanceForPlayer(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option,
        double desiredCoord
    ) {
        return StaminaTrialSimulator.clampTargetByBlockingWalls(self, player, option, desiredCoord);
    }

    static Pair resolvePairForPlayer(StaminaChallengeFeature self, LocalPlayer player, Pass pass, int dir) {
        return StaminaTrialSimulator.computeStagingPosition(self, player, pass, dir);
    }

    static Opening computeOpening(StaminaChallengeFeature self, DataHolderFallback wall, int col) {
        return StaminaWallSolver.computeOpening(self, wall, col);
    }

    static boolean canHandleDataHolderFallback(StaminaChallengeFeature self, DataHolderFallback wall, int col) {
        return StaminaWallSolver.canPassColumn(self, wall, col);
    }

    static boolean canHandlePlayer(
        StaminaChallengeFeature self,
        LocalPlayer player,
        DataHolderFallback wall,
        double targetCoord
    ) {
        return StaminaWallSolver.blocksPlayerPath(self, player, wall, targetCoord);
    }

    static TimestampHolder computeTimestampHolder(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option,
        double targetCoord
    ) {
        return StaminaWallSolver.computeBlockingTimestamp(self, player, option, targetCoord);
    }

    static void applyPlayerSecondary(StaminaChallengeFeature self, LocalPlayer player) {
        StaminaWallTracker.scanArenaWalls(self, player);
    }

    static void applyOption(StaminaChallengeFeature self, StaminaChallengeFeature.Option option, Set set) {
        StaminaWallTracker.updateOptionWalls(self, option, set);
    }

    static void applyOption(StaminaChallengeFeature self, StaminaChallengeFeature.Option option) {
        StaminaWallTracker.mergeDuplicateWalls(option);
    }

    static Integer computeIndex(StaminaChallengeFeature self, DataHolderFallback wall, Set set) {
        return StaminaWallTracker.findNextWallPosition(wall, set);
    }

    static void applyDataHolderFallback(StaminaChallengeFeature self, DataHolderFallback wall, int newPos) {
        StaminaWallTracker.recordWallStep(self, wall, newPos);
    }

    static void applyDataHolderFallback(StaminaChallengeFeature self, DataHolderFallback wall) {
        StaminaWallTracker.removeWall(self, wall);
    }

    static void applyDataHolderFallbackSecondary(StaminaChallengeFeature self, DataHolderFallback wall) {
        StaminaWallTracker.logWallSeen(self, wall);
    }

    static void applyPlayerPrimary(StaminaChallengeFeature self, LocalPlayer player) {
        StaminaWallTracker.trackPlayerWallOverlap(self, player);
    }

    static String resolveLabelForPlayer(StaminaChallengeFeature self, LocalPlayer player, DataHolderFallback wall) {
        return StaminaWallTracker.describeTouchedFeetRow(self, player, wall);
    }

    static List resolveItemsForPlayer(StaminaChallengeFeature self, LocalPlayer player) {
        return StaminaWallTracker.buildRenderHoleList(self, player);
    }

    static void onRender3DEvent(StaminaChallengeFeature self, Render3DEvent render3DEvent) {
        StaminaWallTracker.renderPlan(self, render3DEvent);
    }

    static void applyLabel(StaminaChallengeFeature self, String reason) {
        StaminaWallTracker.resetSession(self, reason);
    }
}
