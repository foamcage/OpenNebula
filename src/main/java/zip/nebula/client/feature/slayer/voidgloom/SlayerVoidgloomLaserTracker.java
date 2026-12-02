package zip.nebula.client.feature.slayer.voidgloom;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserHopEvaluator.AltStateSnapshot;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserHopEvaluator.BossHiddenState;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserHopEvaluator.FallbackStateSnapshot;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserHopEvaluator.Key;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserHopEvaluator.SecondaryStateSnapshot;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.WorldUtils;

public final class SlayerVoidgloomLaserTracker {
    public static final SlayerVoidgloomLaserTracker INSTANCE = new SlayerVoidgloomLaserTracker();
    public static final List<Integer> items = CollectionsKt.listOf(new Integer[]{6, 12});
    public static final WalkPathExecutor.Controls entry = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
    public static final List<VoidgloomLandingPlanner.Candidate> secondaryItems;
    public static final List<VoidgloomLandingPlanner.Candidate> altItems;
    public static boolean active;
    public static int count;
    public static Stage secondaryEntry = Stage.FAR;
    public static VoidgloomLandingPlanner.Candidate altEntry;
    public static long timestamp;
    public static VoidgloomLandingPlanner.Candidate fallbackEntry;
    public static VoidgloomLandingPlanner.StateSnapshot extraEntry;
    public static long secondaryTimestamp;
    public static Key auxEntry;
    public static List<AltStateSnapshot> fallbackItems = CollectionsKt.emptyList();
    public static VoidgloomLandingPlanner.Candidate extendedEntry;
    public static String text;

    static {
        secondaryItems = buildCandidateTable(false);
        altItems = buildCandidateTable(true);
    }

    @SuppressWarnings("unchecked")
    private static List<VoidgloomLandingPlanner.Candidate> buildCandidateTable(boolean includeJumps) {
        List<VoidgloomLandingPlanner.Candidate> result = new ArrayList<>();
        result.add(new VoidgloomLandingPlanner.Candidate(0, 0, false, 0));
        int maxPulse = CollectionsKt.last(items);
        for (Pair<Integer, Integer> dir : (Iterable<Pair<Integer, Integer>>) VoidgloomLandingPlanner.INSTANCE.getItems()) {
            int fwd = dir.component1();
            int strafe = dir.component2();
            for (int pulse : items) {
                result.add(new VoidgloomLandingPlanner.Candidate(fwd, strafe, false, pulse));
            }
            if (includeJumps) {
                result.add(new VoidgloomLandingPlanner.Candidate(fwd, strafe, false, maxPulse, true));
            }
        }
        if (includeJumps) {
            result.add(new VoidgloomLandingPlanner.Candidate(0, 0, false, 0, true));
        }
        return result;
    }

    public boolean isActive() {
        return active;
    }

    public int getCount() {
        return count;
    }

    private Stage resolvePreferredStage() {
        return VoidgloomSlayerMacroFeature.INSTANCE.getKeepCloserDistance() ? Stage.NEAR : Stage.FAR;
    }

    public void setActive(boolean flag) {
        if (flag == active) {
            return;
        }
        if (flag) {
            VoidgloomLaserTracker.PrimaryStateData expected = VoidgloomLaserTracker.INSTANCE.getPrimaryNestedState();
            String status = expected != null
                ? "own laser expected in " + NebulaRuntime.computeDistance(expected.getCachedDistance() - (double) ServerTickClock.INSTANCE.getTimestampAlt(), 0) + "t"
                : "own laser up";
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Laser planner on (" + status + ")");
            active = true;
        } else {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Laser planner off");
            this.resetPlannerState();
        }
    }

    @SuppressWarnings("unchecked")
    public WalkPathExecutor.Controls getEntry() {
        long nowTick = ServerTickClock.INSTANCE.getTimestampAlt();
        count = 45;
        secondaryEntry = VoidgloomSoulcryPlanner.INSTANCE.getCurrentPhase() == VoidgloomSoulcryPlanner.Phase.LASERS_CLOSE
            ? Stage.CLOSE
            : this.resolvePreferredStage();

        if (altEntry != null) {
            int hopTick = (int) (nowTick - timestamp);
            if (this.isHopStillAirborne(altEntry, hopTick)) {
                count = 0;
                return altEntry.resolveJump(hopTick);
            }
            altEntry = null;
        }

        Vec3 gazeTarget = VoidgloomSoulcryPlanner.INSTANCE.getVecSecondary();
        if (gazeTarget == null) {
            gazeTarget = VoidgloomBossTracker.INSTANCE.getEnderMan().getBoundingBox().getCenter();
        }
        VoidgloomLaserTracker.PrimaryStateData activeOwnLaser = VoidgloomLaserTracker.INSTANCE.getNestedState();
        VoidgloomLaserTracker.PrimaryStateData centerLaser = activeOwnLaser != null
            ? activeOwnLaser
            : VoidgloomLaserTracker.INSTANCE.getPrimaryNestedState();
        List<VoidgloomLaserTracker.PrimaryStateData> lasers = VoidgloomLaserTracker.INSTANCE.getItems();
        PlayerPhysicsSimulator sim = VoidgloomLandingPlanner.INSTANCE.getPosition();

        if (fallbackEntry != null) {
            int moveTick = (int) (nowTick - secondaryTimestamp);
            if (moveTick < fallbackEntry.getPulse() && this.isFallbackMoveStillClear(sim, gazeTarget, lasers, fallbackEntry, moveTick)) {
                return fallbackEntry.resolveJump(moveTick);
            }
            fallbackEntry = null;
        }

        if (activeOwnLaser == null) {
            return this.executeFallbackStage(sim, gazeTarget, lasers, centerLaser, SecondaryStage.PRESTART);
        }
        if (centerLaser.computeDistance(sim.getDistanceSecondary(), sim.getDistanceInternal()) < secondaryEntry.getSecondaryAmount()) {
            return this.executeFallbackStage(sim, gazeTarget, lasers, centerLaser, SecondaryStage.EXIT);
        }
        return this.planStationOrHop(sim, gazeTarget, lasers, centerLaser, nowTick);
    }

    private WalkPathExecutor.Controls planStationOrHop(
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLaserTracker.PrimaryStateData centerLaser,
        long nowTick
    ) {
        VoidgloomLandingPlanner.StateSnapshot settleSnapshot = this.simulateSettleToStop(sim, gazeTarget);
        if (settleSnapshot == null) {
            return this.executeFallbackStage(sim, gazeTarget, lasers, centerLaser, SecondaryStage.DODGE);
        }
        FallbackStateSnapshot stationChoice = this.selectLowestCostFallback(sim, gazeTarget, lasers, centerLaser, SecondaryStage.STATION);
        if (stationChoice != null && stationChoice.getEntry().isEnabled()) {
            return this.commitFallbackMove(stationChoice, SecondaryStage.STATION);
        }

        PlayerPhysicsSimulator settledPos = settleSnapshot.getPosition();
        long settledTick = nowTick + (long) settleSnapshot.getItems().size();
        VoidgloomLaserTracker.PrimaryStateData dueLaser = findNextDueLaser(lasers, settledPos, settledTick);
        double timeToWall = dueLaser.resolveDistance(
            settledPos.getDistanceSecondary(),
            settledPos.getDistanceInternal(),
            settledPos.getDistanceAlternate(),
            settledTick
        );
        if (timeToWall > 45.0) {
            return this.commitIdleControls();
        }

        List<AltStateSnapshot> candidateHops = this.getOrComputeCandidateHops(settledPos, gazeTarget, dueLaser, centerLaser);
        SecondaryStateSnapshot bestHop = VoidgloomLaserHopEvaluator.findBestHopOverWall(
            settleSnapshot, candidateHops, lasers, dueLaser, timeToWall, secondaryEntry, extendedEntry
        );
        if (bestHop != null && bestHop.getSecondaryCount() >= 2) {
            return this.commitOrWaitForHop(bestHop, settleSnapshot);
        }
        FallbackStateSnapshot dodgeChoice = this.selectLowestCostFallback(sim, gazeTarget, lasers, centerLaser, SecondaryStage.DODGE);
        if (bestHop == null || (dodgeChoice != null && dodgeChoice.getCount() <= 0)) {
            return this.commitFallbackMove(dodgeChoice, SecondaryStage.DODGE);
        }
        return this.commitOrWaitForHop(bestHop, settleSnapshot);
    }

    private static VoidgloomLaserTracker.PrimaryStateData findNextDueLaser(
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        PlayerPhysicsSimulator settledPos,
        long settledTick
    ) {
        if (lasers.isEmpty()) {
            throw new NoSuchElementException();
        }
        VoidgloomLaserTracker.PrimaryStateData best = lasers.get(0);
        double bestEta = best.resolveDistance(
            settledPos.getDistanceSecondary(), settledPos.getDistanceInternal(), settledPos.getDistanceAlternate(), settledTick
        );
        for (int i = 1; i < lasers.size(); i++) {
            VoidgloomLaserTracker.PrimaryStateData candidate = lasers.get(i);
            double eta = candidate.resolveDistance(
                settledPos.getDistanceSecondary(), settledPos.getDistanceInternal(), settledPos.getDistanceAlternate(), settledTick
            );
            if (eta < bestEta) {
                best = candidate;
                bestEta = eta;
            }
        }
        return best;
    }

    private List<AltStateSnapshot> getOrComputeCandidateHops(
        PlayerPhysicsSimulator settledPos,
        Vec3 gazeTarget,
        VoidgloomLaserTracker.PrimaryStateData dueLaser,
        VoidgloomLaserTracker.PrimaryStateData centerLaser
    ) {
        Key key = VoidgloomLaserHopEvaluator.buildCacheKey(settledPos, gazeTarget, dueLaser, centerLaser);
        if (!Objects.equals(key, auxEntry)) {
            auxEntry = key;
            fallbackItems = VoidgloomLaserHopEvaluator.buildEvaluatedHops(settledPos, gazeTarget, dueLaser, centerLaser);
        }
        return fallbackItems;
    }

    @SuppressWarnings("unchecked")
    public void setExtraEntry(Render3DEvent render3DEvent) {
        if (extraEntry == null || extraEntry.getItems() == null) {
            return;
        }
        List<Vec3> path = extraEntry.getItems();
        WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, path, ColorUtil.withAlpha(Color.GREEN, 200), 2.0, false);
        WorldRender3D.INSTANCE.handleRenderDEvent(
            render3DEvent,
            WorldUtils.boxAround(CollectionsKt.last(path), 0.3, 0.0, 0.3),
            ColorUtil.withAlpha(Color.GREEN, 60),
            ColorUtil.withAlpha(Color.GREEN, 200),
            1.5,
            false,
            false
        );
    }

    public double resolveAmount(VoidgloomLaserTracker.PrimaryStateData primaryStateData) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double deficit = this.resolvePreferredStage().getSecondaryAmount() - primaryStateData.computeDistance(player.getX(), player.getZ());
        return Math.max(0.0, deficit) / 0.45;
    }

    private boolean isHopStillAirborne(VoidgloomLandingPlanner.Candidate candidate, int hopTick) {
        boolean onGround = MinecraftAccessor.getPlayer().onGround();
        if (hopTick == 1 && onGround) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Lasers: hop " + candidate.getText() + " didn't leave the ground");
            return false;
        }
        return hopTick <= 44 && (hopTick <= candidate.getPulse() || !onGround);
    }

    private VoidgloomLandingPlanner.StateSnapshot simulateSettleToStop(PlayerPhysicsSimulator sim, Vec3 gazeTarget) {
        if (this.isStandingStill(sim)) {
            return new VoidgloomLandingPlanner.StateSnapshot(CollectionsKt.emptyList(), CollectionsKt.emptyList(), sim, null);
        }
        VoidgloomLandingPlanner.StateSnapshot snapshot = VoidgloomLandingPlanner.INSTANCE.resolveEntry(
            sim,
            gazeTarget,
            12,
            number -> resolveEntry(KotlinReflectBridge.unboxInt(number)),
            phys -> canHandleVoidgloomLaser(this, (PlayerPhysicsSimulator) phys)
        );
        return snapshot.getText() == null ? snapshot : null;
    }

    private boolean isStandingStill(PlayerPhysicsSimulator sim) {
        return sim.isEnabled() && sim.getSecondaryPosition().horizontalDistance() < 0.01;
    }

    private void resetPlannerState() {
        active = false;
        count = 0;
        altEntry = null;
        fallbackEntry = null;
        extraEntry = null;
        auxEntry = null;
        fallbackItems = CollectionsKt.emptyList();
        extendedEntry = null;
        text = null;
    }

    private WalkPathExecutor.Controls commitOrWaitForHop(
        SecondaryStateSnapshot hopChoice,
        VoidgloomLandingPlanner.StateSnapshot settleSnapshot
    ) {
        if (hopChoice.getCount() <= 0 && settleSnapshot.getItems().isEmpty()) {
            return this.startImmediateHop(hopChoice);
        }
        return this.waitBeforeHop(hopChoice);
    }

    private WalkPathExecutor.Controls startImmediateHop(SecondaryStateSnapshot hopChoice) {
        VoidgloomLandingPlanner.Candidate candidate = hopChoice.getEntry().getEntry();
        extraEntry = hopChoice.getEntry().getSecondaryEntry();
        count = 0;
        altEntry = candidate;
        timestamp = ServerTickClock.INSTANCE.getTimestampAlt();
        extendedEntry = candidate;
        BossHiddenState landingInfo = hopChoice.getSecondaryEntry();
        this.logUniqueStatus(
            "hop " + timestamp,
            "hop " + candidate.getText() + " (margin " + hopChoice.getSecondaryCount() + "t, lands at " + landingInfo + ")"
        );
        return candidate.resolveJump(0);
    }

    private WalkPathExecutor.Controls waitBeforeHop(SecondaryStateSnapshot hopChoice) {
        VoidgloomLandingPlanner.Candidate candidate = hopChoice.getEntry().getEntry();
        count = hopChoice.getCount();
        extendedEntry = candidate;
        extraEntry = hopChoice.getEntry().getSecondaryEntry();
        this.logUniqueStatus(
            "wait " + candidate.getText(),
            "waiting " + count + "t to hop " + candidate.getText() + " (margin " + hopChoice.getSecondaryCount() + "t)"
        );
        return entry;
    }

    private WalkPathExecutor.Controls commitIdleControls() {
        extendedEntry = null;
        extraEntry = null;
        this.logUniqueStatus("idle", "standing, no wall due");
        return entry;
    }

    private WalkPathExecutor.Controls executeFallbackStage(
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLaserTracker.PrimaryStateData centerLaser,
        SecondaryStage stage
    ) {
        FallbackStateSnapshot best = this.selectLowestCostFallback(sim, gazeTarget, lasers, centerLaser, stage);
        return this.commitFallbackMove(best, stage);
    }

    private FallbackStateSnapshot selectLowestCostFallback(
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLaserTracker.PrimaryStateData centerLaser,
        SecondaryStage stage
    ) {
        List<VoidgloomLandingPlanner.Candidate> pool = stage == SecondaryStage.DODGE ? altItems : secondaryItems;
        FallbackStateSnapshot best = null;
        for (VoidgloomLandingPlanner.Candidate candidate : pool) {
            FallbackStateSnapshot evaluated = VoidgloomLaserHopEvaluator.evaluateFallbackMove(
                this, sim, gazeTarget, lasers, centerLaser, candidate, stage, secondaryEntry, extendedEntry
            );
            if (evaluated != null && (best == null || evaluated.getAmount() < best.getAmount())) {
                best = evaluated;
            }
        }
        return best;
    }

    private WalkPathExecutor.Controls commitFallbackMove(FallbackStateSnapshot choice, SecondaryStage stage) {
        extraEntry = null;
        if (choice == null) {
            return entry;
        }
        VoidgloomLandingPlanner.Candidate candidate = choice.getEntry();
        extendedEntry = candidate;
        fallbackEntry = candidate;
        secondaryTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
        String stageKey = stage.name() + " " + candidate.getText();
        String stageLower = stage.name().toLowerCase(Locale.ROOT);
        this.logUniqueStatus(
            stageKey,
            stageLower + " " + candidate.getText() + " (" + choice.getCount() + " touch ticks, ends at " + choice.getSecondaryEntry() + ")"
        );
        return candidate.resolveJump(0);
    }

    private boolean isFallbackMoveStillClear(
        PlayerPhysicsSimulator sim,
        Vec3 gazeTarget,
        List<VoidgloomLaserTracker.PrimaryStateData> lasers,
        VoidgloomLandingPlanner.Candidate candidate,
        int elapsedTicks
    ) {
        int remainingHorizon = VoidgloomLaserHopEvaluator.computeCandidateHorizon(candidate) - elapsedTicks;
        VoidgloomLandingPlanner.StateSnapshot snapshot = VoidgloomLandingPlanner.INSTANCE.resolveEntry(
            sim,
            gazeTarget,
            remainingHorizon,
            number -> resolveEntry(candidate, elapsedTicks, KotlinReflectBridge.unboxInt(number)),
            phys -> canHandleVoidgloomLaser(this, (PlayerPhysicsSimulator) phys)
        );
        return snapshot.getText() == null && VoidgloomLaserHopEvaluator.countTouchingTicks(lasers, snapshot, remainingHorizon) == 0;
    }

    private void logUniqueStatus(String key, String message) {
        if (!Objects.equals(key, text)) {
            text = key;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Lasers: " + message);
        }
    }

    public static WalkPathExecutor.Controls resolveEntry(int idx) {
        return entry;
    }

    public static WalkPathExecutor.Controls resolveEntry(VoidgloomLandingPlanner.Candidate candidate, int offset, int tick) {
        return candidate.resolveJump(tick + offset);
    }

    public static boolean canHandleVoidgloomLaser(SlayerVoidgloomLaserTracker tracker, PlayerPhysicsSimulator sim) {
        return tracker.isStandingStill(sim);
    }

    public enum Stage {
        FAR(9.0, 4.5),
        NEAR(6.0, 3.5),
        CLOSE(3.0, 0.0);

        public final double amount;
        public final double secondaryAmount;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        Stage(double amount, double secondaryAmount) {
            this.amount = amount;
            this.secondaryAmount = secondaryAmount;
        }

        public double getAmount() { return this.amount; }
        public double getSecondaryAmount() { return this.secondaryAmount; }
    }

    public enum SecondaryStage {
        PRESTART(30.0),
        EXIT(20.0),
        STATION(0.0),
        DODGE(20.0);

        public final double amount;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        SecondaryStage(double amount) {
            this.amount = amount;
        }

        public double getAmount() { return this.amount; }
    }
}
