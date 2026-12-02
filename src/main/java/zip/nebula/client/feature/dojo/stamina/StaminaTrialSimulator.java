package zip.nebula.client.feature.dojo.stamina;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zip.nebula.client.feature.dojo.DataHolderFallback;
import zip.nebula.client.feature.dojo.StaminaChallengeFeature;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.BlockedOption;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolder;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Launch;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Opening;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Pass;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.TimestampHolder;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Trial;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class StaminaTrialSimulator {
    private StaminaTrialSimulator() {
    }

    public static Trial simulateJumpTrial(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening,
        int jumpTick,
        boolean crouchAfterJump,
        double speedMultiplier,
        double tickShift
    ) {
        DataHolderFallback wall = pass.getWall();
        int dir = self.computeCount(wall);
        Double score = wall.getScore();
        double ticksPerBlock = score != null ? score : StaminaChallengeFeature.distance;
        double pingTicks = self.getDistance();
        double jitterTicks = self.getDistancePrimary();
        double baseSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED) / (player.isSprinting() ? 1.3 : 1.0);
        double yawRad = Math.toRadians((double) player.getYRot());
        boolean isXWall = wall.getOption() == StaminaChallengeFeature.Option.X;
        double forwardDir = (double) (-dir) * (isXWall ? -Math.sin(yawRad) : Math.cos(yawRad));
        double lateralDir = isXWall ? Math.cos(yawRad) : -Math.sin(yawRad);
        double minColPos = (double) pass.getHole().getColumns().getFirst() + 0.3;
        double maxColPos = (double) (pass.getHole().getColumns().getLast() + 1) - 0.3;
        SimState state = initSimState(self, player, wall, dir, isXWall);
        for (int tick = 0; tick < 40; tick++) {
            Trial outcome = stepSimulationTick(
                self, pass, opening, wall, dir, ticksPerBlock, pingTicks, jitterTicks,
                baseSpeed, forwardDir, lateralDir, minColPos, maxColPos,
                jumpTick, crouchAfterJump, speedMultiplier, tickShift, tick, state
            );
            if (outcome != null) {
                return outcome;
            }
        }
        return new Trial(40, BlockedOption.NOT_PAST);
    }

    private static SimState initSimState(
        StaminaChallengeFeature self,
        LocalPlayer player,
        DataHolderFallback wall,
        int dir,
        boolean isXWall
    ) {
        SimState state = new SimState();
        state.along = (double) (-dir) * self.resolveDistanceForPlayerSecondary(player, wall.getOption());
        state.across = self.resolveDistanceForPlayer(player, wall.getOption());
        double rawVelAlong = isXWall ? player.getDeltaMovement().x : player.getDeltaMovement().z;
        state.velAlong = (double) (-dir) * rawVelAlong;
        state.velAcross = self.resolveDistanceForPlayerPrimary(player, wall.getOption());
        state.relY = player.getY() - (double) StaminaChallengeFeature.count;
        state.velY = player.getDeltaMovement().y;
        state.onGround = player.onGround();
        state.insideWall = false;
        return state;
    }

    private static Trial stepSimulationTick(
        StaminaChallengeFeature self,
        Pass pass,
        Opening opening,
        DataHolderFallback wall,
        int dir,
        double ticksPerBlock,
        double pingTicks,
        double jitterTicks,
        double baseSpeed,
        double forwardDir,
        double lateralDir,
        double minColPos,
        double maxColPos,
        int jumpTick,
        boolean crouchAfterJump,
        double speedMultiplier,
        double tickShift,
        int tick,
        SimState state
    ) {
        double evalTick = (double) (StaminaChallengeFeature.timestamp + (long) tick) - tickShift;
        boolean crouching = crouchAfterJump && tick > jumpTick;
        boolean sprinting = !crouching;
        if (tick == jumpTick && state.onGround) {
            state.velY = StaminaChallengeFeature.distancePrimary;
            state.velAlong += 0.2 * speedMultiplier * forwardDir;
            state.velAcross += 0.2 * speedMultiplier * lateralDir;
        }
        boolean wasOnGround = state.onGround;
        double accel = computeHorizontalAcceleration(state.onGround, sprinting, crouching, baseSpeed, speedMultiplier);
        state.velAlong += accel * forwardDir;
        state.velAcross += accel * lateralDir;
        state.along += state.velAlong;
        state.across += state.velAcross;
        state.relY += state.velY;
        double wallFront = self.computeDistance(wall, dir, evalTick, ticksPerBlock);
        if (!resolveWallBoxCollision(opening, minColPos, maxColPos, crouching, wallFront, state)) {
            return new Trial(tick, BlockedOption.BLOCKED);
        }
        if (touchesWallWithJitter(self, pass, opening, wall, dir, ticksPerBlock, evalTick, pingTicks, jitterTicks, state)) {
            return new Trial(tick, BlockedOption.TOUCHED);
        }
        double friction = wasOnGround ? 0.546 : 0.91;
        state.velAlong *= friction;
        state.velAcross *= friction;
        state.velY = (state.velY - 0.08) * 0.98;
        double clearBack = Math.max(wallFront, self.computeDistance(wall, dir, evalTick + pingTicks - jitterTicks, ticksPerBlock)) + 1.0;
        if (state.along - 0.3 > clearBack) {
            BlockedOption landingMiss = self.canHandleOption(wall.getOption(), dir, state.along, state.across)
                ? null
                : BlockedOption.OFF_PLATFORM;
            return new Trial(tick + 1, landingMiss);
        }
        return null;
    }

    private static double computeHorizontalAcceleration(
        boolean onGround,
        boolean sprinting,
        boolean crouching,
        double baseSpeed,
        double speedMultiplier
    ) {
        double accel;
        if (onGround) {
            double sprintFactor = sprinting ? 1.3 : 1.0;
            accel = baseSpeed * sprintFactor;
        } else {
            accel = sprinting ? 0.026 : 0.02;
        }
        double crouchFactor = crouching ? 0.3 : 1.0;
        return accel * crouchFactor * speedMultiplier;
    }

    private static boolean resolveWallBoxCollision(
        Opening opening,
        double minColPos,
        double maxColPos,
        boolean crouching,
        double wallFront,
        SimState state
    ) {
        if (state.along + 0.3 > wallFront && state.along - 0.3 < wallFront + 1.0) {
            double maxFeetY = (double) (opening.getTop() + 1) - (crouching ? 1.5 : 1.8);
            boolean outAcross = state.across < minColPos - 1.0E-6 || state.across > maxColPos + 1.0E-6;
            boolean outVertical = state.relY < (double) opening.getBottom() - 1.0E-6 || state.relY > maxFeetY + 1.0E-6;
            if (!state.insideWall && (outVertical || outAcross)) {
                return false;
            }
            state.insideWall = true;
            if (outAcross) {
                state.across = RangesKt.coerceIn(state.across, minColPos, maxColPos);
                state.velAcross = 0.0;
            }
            state.onGround = state.relY <= (double) opening.getBottom();
            if (state.onGround) {
                state.relY = (double) opening.getBottom();
                state.velY = 0.0;
            }
            if (state.relY > maxFeetY) {
                state.relY = maxFeetY;
                state.velY = 0.0;
            }
            return true;
        }
        state.insideWall = false;
        state.onGround = state.relY <= 0.0;
        if (state.onGround) {
            state.relY = 0.0;
            state.velY = 0.0;
        }
        return true;
    }

    private static boolean touchesWallWithJitter(
        StaminaChallengeFeature self,
        Pass pass,
        Opening opening,
        DataHolderFallback wall,
        int dir,
        double ticksPerBlock,
        double evalTick,
        double pingTicks,
        double jitterTicks,
        SimState state
    ) {
        double[] offsets = new double[]{pingTicks - jitterTicks, pingTicks + jitterTicks};
        IntRange columns = pass.getHole().getColumns();
        for (double offset : offsets) {
            double shiftedFront = self.computeDistance(wall, dir, evalTick + offset, ticksPerBlock);
            if (state.along < shiftedFront || state.along >= shiftedFront + 1.0) {
                continue;
            }
            int feetRow = (int) Math.floor(state.relY);
            if (feetRow < opening.getBottom() || feetRow + 1 > opening.getTop()) {
                return true;
            }
            int col = Mth.floor(state.across);
            if (col < columns.getFirst() || col > columns.getLast()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isLaunchRobust(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening,
        int jumpTick,
        boolean crouchAfterJump
    ) {
        for (Object factorObj : StaminaChallengeFeature.items) {
            double speedFactor = ((Number) factorObj).doubleValue();
            Trial speedTrial = StaminaChallengeFeature.computeTrial(
                StaminaChallengeFeature.INSTANCE, player, pass, opening, jumpTick, crouchAfterJump, speedFactor, 0.0, 64, null
            );
            if (speedTrial.getMiss() != null) {
                return false;
            }
        }
        Double score = pass.getWall().getScore();
        double wallStepTicks = score != null ? score : StaminaChallengeFeature.distance;
        double[] shifts = new double[]{wallStepTicks, -2.0};
        for (double shift : shifts) {
            if (self.resolveTrialForPlayer(player, pass, opening, jumpTick, crouchAfterJump, 1.0, shift).getMiss() != null) {
                return false;
            }
        }
        return true;
    }

    public static DataHolder findBestLaunch(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening
    ) {
        int startTick = player.isSprinting() ? 0 : 1;
        Launch safeLaunch = null;
        Launch fallbackLaunch = null;
        int validCount = 0;
        Map<BlockedOption, Integer> misses = new HashMap<>();
        for (int optionIdx = startTick * 2; optionIdx < 18; optionIdx++) {
            int runUp = optionIdx / 2;
            boolean crouch = (optionIdx & 1) != 0;
            Trial trial = StaminaChallengeFeature.computeTrial(self, player, pass, opening, runUp, crouch, 1.0, 0.0, 64, null);
            BlockedOption miss = trial.getMiss();
            if (miss != null) {
                misses.merge(miss, 1, Integer::sum);
                continue;
            }
            validCount++;
            Launch candidate = new Launch(runUp, crouch, trial.getTicks());
            if (fallbackLaunch == null) {
                fallbackLaunch = candidate;
            }
            if (safeLaunch == null && self.canHandlePlayer(player, pass, opening, runUp, crouch)) {
                safeLaunch = candidate;
            }
        }
        return new DataHolder(safeLaunch, fallbackLaunch, validCount, misses);
    }

    public static void refreshJumpTrajectory(StaminaChallengeFeature self, LocalPlayer player) {
        double jumpPower = player.getAttributeValue(Attributes.JUMP_STRENGTH) + (double) player.getJumpBoostPower();
        if (!StaminaChallengeFeature.itemsSecondary.isEmpty()
            && Math.abs(jumpPower - StaminaChallengeFeature.distancePrimary) < 1.0E-4) {
            return;
        }
        StaminaChallengeFeature.distancePrimary = jumpPower;
        List<Double> builder = CollectionsKt.createListBuilder();
        double height = 0.0;
        double velY = jumpPower;
        while (builder.size() < 60) {
            height += velY;
            velY = (velY - 0.08) * 0.98;
            if (height <= 0.0) {
                break;
            }
            builder.add(height);
        }
        StaminaChallengeFeature.itemsSecondary = CollectionsKt.build(builder);
        Comparable maxObj = CollectionsKt.maxOrNull((Iterable<Comparable>) StaminaChallengeFeature.itemsSecondary);
        double maxHeight = maxObj != null ? (Double) maxObj : 0.0;
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Jump power " + self.resolveLabelForDistance(jumpPower) + " on tick " + StaminaChallengeFeature.timestamp
                + ": the feet reach " + self.resolveLabelForDistance(maxHeight)
                + " up, " + StaminaChallengeFeature.itemsSecondary.size() + " ticks off the floor"
        );
    }

    public static double clampTargetByBlockingWalls(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option,
        double desiredCoord
    ) {
        int moveDir = (int) Math.signum(desiredCoord - self.resolveDistanceForPlayerSecondary(player, option));
        if (moveDir == 0) {
            logBlockingWallIfChanged(self, player, option, desiredCoord, desiredCoord, null);
            return desiredCoord;
        }
        double clamped = desiredCoord;
        DataHolderFallback blockingWall = null;
        double horizonTick = (double) StaminaChallengeFeature.timestamp + self.getDistance() + self.getDistancePrimary();
        for (Object obj : StaminaChallengeFeature.entries) {
            DataHolderFallback wall = (DataHolderFallback) obj;
            if (wall.getOption() != option
                || wall.isEnabledPrimary()
                || self.computeCount(wall) == 0
                || !self.canHandlePlayer(player, wall, desiredCoord)) {
                continue;
            }
            double stopCoord = computeWallStopCoord(self, wall, moveDir, horizonTick);
            if ((moveDir > 0 && stopCoord < clamped) || (moveDir < 0 && stopCoord > clamped)) {
                clamped = stopCoord;
                blockingWall = wall;
            }
        }
        logBlockingWallIfChanged(self, player, option, desiredCoord, clamped, blockingWall);
        return clamped;
    }

    private static double computeWallStopCoord(
        StaminaChallengeFeature self,
        DataHolderFallback wall,
        int moveDir,
        double horizonTick
    ) {
        int wallDir = self.computeCount(wall);
        int wallBlock;
        if (wallDir == moveDir) {
            wallBlock = wall.getCountPrimary();
        } else {
            Double score = wall.getScore();
            double speed = score != null ? score : StaminaChallengeFeature.distance;
            wallBlock = wall.getCountPrimary() + wallDir * self.computeCount(wall, horizonTick, speed);
        }
        return moveDir > 0 ? (double) wallBlock - 0.3 - 0.5 : (double) (wallBlock + 1) + 0.3 + 0.5;
    }

    private static void logBlockingWallIfChanged(
        StaminaChallengeFeature self,
        LocalPlayer player,
        StaminaChallengeFeature.Option option,
        double desiredCoord,
        double clamped,
        DataHolderFallback blockingWall
    ) {
        Integer wallId = blockingWall != null ? blockingWall.getCount() : null;
        if (Objects.equals(StaminaChallengeFeature.cacheMapSecondary.get(option), wallId)) {
            return;
        }
        if (blockingWall == null) {
            StaminaChallengeFeature.cacheMapSecondary.remove(option);
            return;
        }
        StaminaChallengeFeature.cacheMapSecondary.put(option, blockingWall.getCount());
        TimestampHolder clearInfo = self.computeTimestampHolder(player, option, desiredCoord);
        Long clearTick = clearInfo != null ? clearInfo.getTimestamp() : null;
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Way to " + option.getLabel() + " " + self.resolveLabelForDistance(desiredCoord)
                + " held up by wall " + blockingWall.getCount() + " on tick " + StaminaChallengeFeature.timestamp
                + ", waiting at " + self.resolveLabelForDistance(clamped) + ", clear on tick " + clearTick
        );
    }

    public static Pair<Double, Double> computeStagingPosition(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        int dir
    ) {
        DataHolderFallback wall = pass.getWall();
        BlockPos center = StaminaChallengeFeature.blockPos;
        double horizonTick = (double) StaminaChallengeFeature.timestamp + self.getDistance() + self.getDistancePrimary();
        double playerOriented = (double) (-dir) * self.resolveDistanceForPlayerSecondary(player, wall.getOption());
        boolean isXWall = wall.getOption() == StaminaChallengeFeature.Option.X;
        double centerCoord = (double) (isXWall ? center.getX() : center.getZ()) + 0.5;
        double centerOriented = (double) (-dir) * centerCoord;
        Double score = wall.getScore();
        double ticksPerBlock = score != null ? score : StaminaChallengeFeature.distance;
        double acrossGap = Math.abs(pass.getDistance() - self.resolveDistanceForPlayer(player, wall.getOption()));
        double extraTicks = 0.0;
        if (acrossGap > 0.15) {
            double farPenalty = acrossGap > 1.2 ? 20.0 : 0.0;
            extraTicks = self.resolveDistanceForPlayer(player, wall.getOption().getOption(), pass.getDistance(), 0.28) + farPenalty;
        }
        double safeFront = self.computeDistance(wall, dir, horizonTick, ticksPerBlock) - 0.3 - 5.0 - extraTicks / ticksPerBlock;
        double targetOriented = Math.min(playerOriented, Math.min(centerOriented, safeFront));
        for (Object obj : StaminaChallengeFeature.entries) {
            DataHolderFallback other = (DataHolderFallback) obj;
            if (other.getOption() == wall.getOption()
                && !other.isEnabledPrimary()
                && self.computeCount(other) == -dir
                && self.resolveWindowForPlayer(player, other) != null) {
                Double otherScore = other.getScore();
                double otherSpeed = otherScore != null ? otherScore : ticksPerBlock;
                double behindClearance = -self.computeDistance(other, -dir, horizonTick, otherSpeed) + 0.3 + 2.0;
                targetOriented = Math.max(targetOriented, behindClearance);
            }
        }
        IntRange bounds = isXWall ? StaminaChallengeFeature.intRange : StaminaChallengeFeature.intRangePrimary;
        double clampedAlong = RangesKt.coerceIn((double) (-dir) * targetOriented, (double) bounds.getFirst() + 1.5, (double) (bounds.getLast() + 1) - 1.5);
        return isXWall ? TuplesKt.to(clampedAlong, pass.getDistance()) : TuplesKt.to(pass.getDistance(), clampedAlong);
    }

    private static final class SimState {
        double along;
        double across;
        double velAlong;
        double velAcross;
        double relY;
        double velY;
        boolean onGround;
        boolean insideWall;
    }
}
