package zip.nebula.client.feature.mining.mineshaft.nav;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftColdEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftLeapGeometry;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftMovementCommand;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.step.AbstractMineshaftStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepMetrics;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.LeapArcLeg;
import zip.nebula.client.util.pathfinding.engine.NavDistanceField;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.LeapPlan;
import zip.nebula.client.util.pathfinding.search.LeapRoutePlanner;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class MineshaftLeapPlanner {

    public static final MineshaftLeapPlanner.Companion COMPANION = new MineshaftLeapPlanner.Companion(null);
    private static final String[] SILK_EDGE_IDS = new String[]{"SILK_EDGE_SWORD"};

    public static final List itemsPrimary;
    public static final List itemsSecondary;
    public static final Set itemSet;
    public static final Set itemSetPrimary;
    public static final Set itemSetSecondary;

    public final AbstractMineshaftStep context;
    public final String label;
    public final Function0 function;
    public final MineshaftRunState contextPrimary;
    public MineshaftLeapPlanner.Phase phase;
    public MineshaftLeapPlanner.ShortcutOption shortcutOption;
    public Vec3 vec;
    public double distance;
    public long timestamp;
    MineshaftLeapSimulationHelper.RouteTravelTimeTable contextSecondary;
    public NavDistanceField contextFallback;
    public LeapRoutePlanner contextExtra;
    public long timestampPrimary;
    public long timestampSecondary;
    public LeapPlan contextAux;
    public int tickCounter;
    public long timestampFallback;
    public long timestampExtra;
    public long timestampAux;
    public double distancePrimary;
    public RotationHandle contextNext;
    public List items;
    public int tickCounterPrimary;
    public Long elapsedMs;
    public ShaftPoint contextAlt;
    public MineshaftPathScore contextActive;
    public ShaftPoint contextCached;
    public long timestampNext;
    public Double score;
    public Long elapsedMsPrimary;
    public Boolean flag;
    public int tickCounterSecondary;
    public String labelPrimary;
    public boolean enabled;

    static {
        itemsPrimary = CollectionsKt.listOf(new Double[]{0.0, 30.0, 60.0, 89.0, -20.0});
        itemsSecondary = CollectionsKt.listOf(new Double[]{-2.5, 2.5, -5.0, 5.0});
        itemSet = SetsKt.setOf(new MineshaftLeapPlanner.Phase[]{
            MineshaftLeapPlanner.Phase.PLAN,
            MineshaftLeapPlanner.Phase.TO_LAUNCH,
            MineshaftLeapPlanner.Phase.SETTLE,
            MineshaftLeapPlanner.Phase.HAND,
            MineshaftLeapPlanner.Phase.AIM,
            MineshaftLeapPlanner.Phase.JUMP,
            MineshaftLeapPlanner.Phase.PACKET,
            MineshaftLeapPlanner.Phase.FLIGHT
        });
        itemSetPrimary = SetsKt.setOf(new MineshaftLeapPlanner.Phase[]{
            MineshaftLeapPlanner.Phase.PACKET,
            MineshaftLeapPlanner.Phase.FLIGHT
        });
        itemSetSecondary = SetsKt.setOf(new MineshaftLeapPlanner.Phase[]{
            MineshaftLeapPlanner.Phase.SETTLE,
            MineshaftLeapPlanner.Phase.HAND,
            MineshaftLeapPlanner.Phase.AIM,
            MineshaftLeapPlanner.Phase.JUMP,
            MineshaftLeapPlanner.Phase.PACKET,
            MineshaftLeapPlanner.Phase.FLIGHT
        });
    }

    public MineshaftLeapPlanner(AbstractMineshaftStep context2, String label2, Function0 function2) {
        this.context = context2;
        this.label = label2;
        this.function = function2;
        this.contextPrimary = this.context.getMineshaftContext();
        this.phase = MineshaftLeapPlanner.Phase.IDLE;
        this.shortcutOption = MineshaftLeapPlanner.ShortcutOption.SHORTCUT;
        this.items = CollectionsKt.emptyList();
        this.labelPrimary = "";
    }

    public MineshaftLeapPlanner(
            AbstractMineshaftStep abstractMineshaftStep,
            String str,
            Function0 action,
            int idx,
            DefaultConstructorMarker defaultMarker) {
        this(abstractMineshaftStep, str, (idx & 4) != 0 ? MineshaftLeapPlanner::getIndex : action);
    }

    public MineshaftLeapPlanner(AbstractMineshaftStep abstractMineshaftStep, String str) {
        this(abstractMineshaftStep, str, null, 4, null);
    }

    public final void setFlag(Boolean flag2) {
        this.flag = flag2;
    }

    public final String getLabelPrimary() {
        return this.labelPrimary;
    }

    public final boolean isReady() {
        return EnterMineshaftsFeature.INSTANCE.getUseLeaps()
                && SkyBlockMenuHelper.INSTANCE.resolveCount(SILK_EDGE_IDS) != null;
    }

    public final String getLabel() {
        ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        return this.resolveBlockerReason(shaftFactsAlt, shaftFactsAlt.getTick());
    }

    public final boolean isReadyPrimary() {
        return itemSet.contains(this.phase);
    }

    public final boolean isReadySecondary() {
        return itemSetSecondary.contains(this.phase);
    }

    public final boolean canHandleVec(Vec3 vec2) {
        return this.vec != null && this.vec.distanceTo(vec2) <= 4.0;
    }

    public final void applyVec(
            Vec3 vec2,
            double distance2,
            MineshaftLeapPlanner.ShortcutOption shortcutOption2,
            long timestamp2) {
        this.resetState();
        this.vec = vec2;
        this.distance = distance2;
        this.shortcutOption = shortcutOption2;
        this.phase = MineshaftLeapPlanner.Phase.IDLE;
        this.timestamp = timestamp2;
        this.tickCounterSecondary = 0;
        this.contextSecondary = null;
        this.score = null;
        this.labelPrimary = "";
        this.enabled = false;
    }

    public final void applyItems(List pathPoints) {
        List waypoints = new ArrayList(CollectionsKt.collectionSizeOrDefault(pathPoints, 10));
        List climbFlags = new ArrayList(CollectionsKt.collectionSizeOrDefault(pathPoints, 10));
        for (Object item : pathPoints) {
            PathPoint pathPoint = (PathPoint) item;
            waypoints.add(MineshaftVectorUtil.toPointDto(pathPoint.getFeet()));
            climbFlags.add(pathPoint.isStateSecondary());
        }
        this.contextSecondary = new MineshaftLeapSimulationHelper.RouteTravelTimeTable(waypoints, climbFlags);
        this.score = null;
    }

    public final void applyTimestamp(long currentTick) {
        Double currentDist = null;
        if (this.contextSecondary != null && !MinecraftAccessor.getPlayer().onClimbable()) {
            currentDist = this.contextSecondary.getCumulativeWalkDistanceAt(this.currentPlayerSpot());
        }
        if (currentDist != null && this.score != null) {
            boolean consecutiveTick = this.elapsedMsPrimary != null && currentTick == this.elapsedMsPrimary + 1L;
            double delta = currentDist - this.score;
            if (consecutiveTick && Math.abs(delta) <= 3.0) {
                this.contextPrimary.setAccumulatedSpeedDistance(
                        this.contextPrimary.getAccumulatedSpeedDistance() + delta);
                this.contextPrimary.setSpeedSampleTicks(this.contextPrimary.getSpeedSampleTicks() + 1L);
            }
        }
        this.score = currentDist;
        this.elapsedMsPrimary = currentTick;
    }

    public final MineshaftMovementCommand resolveContextForTimestamp(long tick) {
        ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        return switch (this.phase) {
            case IDLE -> MineshaftLeapExecutionHelper.tickIdlePhase(this, shaftFactsAlt, tick);
            case PLAN -> MineshaftLeapExecutionHelper.tickPlanPhase(this, shaftFactsAlt, tick);
            case TO_LAUNCH -> MineshaftLeapExecutionHelper.tickToLaunchPhase(this, shaftFactsAlt, tick);
            case SETTLE -> MineshaftLeapExecutionHelper.tickSettlePhase(this, shaftFactsAlt, tick);
            case HAND -> MineshaftLeapExecutionHelper.tickHandPhase(this, shaftFactsAlt, tick);
            case AIM -> MineshaftLeapExecutionHelper.tickAimPhase(this, shaftFactsAlt, tick);
            case JUMP -> MineshaftLeapExecutionHelper.tickJumpPhase(this, shaftFactsAlt, tick);
            case PACKET -> MineshaftLeapExecutionHelper.tickPacketPhase(this, tick);
            case FLIGHT -> MineshaftLeapExecutionHelper.tickFlightPhase(this, tick);
            case DONE -> {
                this.phase = MineshaftLeapPlanner.Phase.SPENT;
                yield MineshaftMovementCommand.Done.INSTANCE;
            }
            case SPENT -> this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY
                    ? new MineshaftMovementCommand.Failed(this.labelPrimary, this.enabled)
                    : MineshaftMovementCommand.Off.INSTANCE;
        };
    }

    public final void resetState() {
        this.releaseActiveLeapResources();
        this.contextExtra = null;
        this.contextFallback = null;
        this.contextAux = null;
        this.vec = null;
        this.phase = MineshaftLeapPlanner.Phase.SPENT;
    }

    boolean canWalkFromSpotToGoal(ShaftPoint shaftPoint) {
        WalkPath walkPath = MineshaftCombatHelper.Companion.resolveWalkPathForContext(
                MineshaftCombatHelper.COMPANION,
                (Vec3) PathGeometryHelper.INSTANCE.snapToWalkableSurface(MineshaftVectorUtil.toVec3(shaftPoint)).getFirst(),
                CollectionsKt.listOf(PathGeometryHelper.INSTANCE.snapToWalkableSurface(this.vec).getFirst()),
                (float) this.distance,
                0,
                8,
                null);
        return walkPath != null && walkPath.isEnabled();
    }

    boolean isAscendingInJump() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return !player.onGround() && player.getDeltaMovement().y > 0.0;
    }

    void armLeapClickWaitCondition(long tick) {
        this.elapsedMs = null;
        boolean jumpBeforeLeap = this.currentHopLeg().isJumpBeforeLeap();
        this.context.scheduleWaitCondition(
                false,
                hitResult -> MineshaftLeapPlanner.matchesMineshaftLeapPlanner(
                        this,
                        tick,
                        jumpBeforeLeap,
                        (HitResult) hitResult),
                () -> MineshaftLeapPlanner.resolveMineshaft(tick, this));
    }

    boolean isFinalHop() {
        int nextIdx = this.tickCounter + 1;
        if (this.contextAux != null && this.contextAux.getHops() != null) {
            return nextIdx >= this.contextAux.getHops().size();
        }
        return nextIdx >= 0;
    }

    boolean isFinalHopReachable() {
        return this.isFinalHop() && this.contextActive != null && this.contextActive.isReachable();
    }

    void recordHopMetrics(ShaftPoint landedSpot, String outcomeReason) {
        LeapArcLeg hop = this.currentHopLeg();
        if (hop == null) {
            return;
        }
        double pitchUsed = (this.tickCounterPrimary >= 0 && this.tickCounterPrimary < this.items.size())
                ? ((Number) this.items.get(this.tickCounterPrimary)).doubleValue()
                : hop.getLaunchPitch();
        long clickOrTeleport = this.elapsedMs != null ? this.elapsedMs : this.timestampNext;
        Long packetTicks = this.contextCached != null ? this.timestampNext - clickOrTeleport : null;
        Double cachedY = this.contextCached != null ? this.contextCached.getY() : null;
        Double landingError = landedSpot != null && this.contextAlt != null
                ? this.contextAlt.distanceTo(landedSpot)
                : null;
        Double secondsSaved = this.tickCounter == 0 && this.contextAux != null
                ? this.contextAux.getSecondsSaved()
                : null;
        this.contextPrimary.recordNavigationEvent(new MineshaftStepMetrics(
                this.label,
                hop.getLaunchPos(),
                this.distancePrimary,
                pitchUsed,
                hop.isJumpBeforeLeap(),
                packetTicks,
                cachedY,
                this.contextAlt,
                landedSpot,
                landingError,
                secondsSaved,
                outcomeReason));
        this.contextCached = null;
    }

    MineshaftMovementCommand transitionToPhase(MineshaftLeapPlanner.Phase nextPhase, long tick) {
        if (nextPhase == MineshaftLeapPlanner.Phase.SETTLE) {
            this.timestampExtra = tick;
        }
        this.phase = nextPhase;
        this.timestampFallback = tick;
        return MineshaftMovementCommand.Hold.INSTANCE;
    }

    MineshaftMovementCommand completeLeapSequence(String reason) {
        this.releaseActiveLeapResources();
        this.labelPrimary = reason;
        this.phase = MineshaftLeapPlanner.Phase.DONE;
        return MineshaftMovementCommand.Hold.INSTANCE;
    }

    MineshaftMovementCommand abortLeap(String reason) {
        NebulaChatLogger.logText("Mineshaft", "Leap: " + reason + ", walking on");
        boolean alreadyRecordedInFlight = this.elapsedMs != null && itemSetPrimary.contains(this.phase);
        if (!alreadyRecordedInFlight && this.contextAux != null) {
            this.recordHopMetrics(null, reason);
        }
        this.releaseActiveLeapResources();
        this.labelPrimary = reason;
        this.phase = MineshaftLeapPlanner.Phase.SPENT;
        return this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY && this.tickCounterSecondary == 0
                ? new MineshaftMovementCommand.Failed(reason)
                : MineshaftMovementCommand.Done.INSTANCE;
    }

    MineshaftMovementCommand spendWithReason(String reason, boolean temporary) {
        this.labelPrimary = reason;
        this.enabled = temporary;
        this.phase = MineshaftLeapPlanner.Phase.SPENT;
        this.contextExtra = null;
        if (this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY) {
            String nonEmpty = reason.isEmpty() ? "no leap" : reason;
            return new MineshaftMovementCommand.Failed(nonEmpty, temporary);
        }
        return MineshaftMovementCommand.Off.INSTANCE;
    }

    public static MineshaftMovementCommand computeContext(
            MineshaftLeapPlanner planner,
            String str,
            boolean flag2,
            int idx,
            Object obj) {
        return planner.spendWithReason(str, (idx & 2) == 0 && flag2);
    }

    MineshaftMovementCommand idleOrHoldCommand() {
        return this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY
                ? MineshaftMovementCommand.Hold.INSTANCE
                : MineshaftMovementCommand.Off.INSTANCE;
    }

    private void releaseActiveLeapResources() {
        if (this.contextNext != null) {
            this.contextNext.processTarget();
        }
        this.contextNext = null;
        if (itemSetSecondary.contains(this.phase)) {
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
        }
        if (HotbarSlotStack.INSTANCE.isText("MineshaftLeap")) {
            HotbarSlotStack.INSTANCE.applyText("MineshaftLeap");
        }
        this.elapsedMs = null;
    }

    String resolveBlockerReason(ShaftFacts shaftFacts, long tick) {
        if (!EnterMineshaftsFeature.INSTANCE.getUseLeaps()) {
            return "leaps are off";
        }
        if (!shaftFacts.isInShaft()) {
            return "not in a shaft";
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount(SILK_EDGE_IDS) == null) {
            return "no Silk-Edge Sword on the hotbar";
        }
        boolean lowMana = !ActionBarStatsParser.INSTANCE.isCount(50)
                && System.currentTimeMillis() - ActionBarStatsParser.INSTANCE.getSecondaryTimestamp() < 5000L;
        if (lowMana) {
            return "short of mana";
        }
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null && activeMacro.isPaused()) {
            return "paused";
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            return "a screen is open";
        }
        return this.resolveEnvironmentOrThreatBlocker(shaftFacts, tick);
    }

    private String resolveEnvironmentOrThreatBlocker(ShaftFacts shaftFacts, long tick) {
        boolean connectionLagging = ServerPingTracker.INSTANCE.getDistancePrimary() > 250.0
                || ServerPingTracker.INSTANCE.getDistance() > 100.0
                || ServerTickTracker.INSTANCE.isLaggingOverMs(250L);
        if (connectionLagging) {
            this.logLagOnce();
            return "the connection lags";
        }
        if (MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(tick)) {
            return "a leap is in the air";
        }
        boolean leavingShaft = this.contextPrimary.isAscensionRopeInFlight(tick, shaftFacts)
                || this.contextPrimary.getLeaveStartTick() != null
                || this.contextPrimary.isLeaveFailed()
                || this.contextPrimary.getExitReason() != null;
        if (leavingShaft) {
            return "leaving";
        }
        double leaveThreshold = (double) (EnterMineshaftsFeature.INSTANCE.getCount() - 1);
        if (MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts) >= leaveThreshold) {
            return "Cold is near Leave At";
        }
        MineshaftMobFact closeHostile = this.findCloseHostileMob(shaftFacts);
        if (closeHostile != null) {
            double dist = NebulaRuntime.computeDistance(closeHostile.getReach(), 1);
            return closeHostile.getText() + " is " + dist + " blocks away";
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return !player.onClimbable() && !player.isInWater() && !player.isInLava() ? null : "on a ladder or in fluid";
    }

    private void logLagOnce() {
        if (this.contextPrimary.isSilkEdgeSwapLogged()) {
            return;
        }
        this.contextPrimary.setSilkEdgeSwapLogged(true);
        int ping = (int) ServerPingTracker.INSTANCE.getDistancePrimary();
        int spread = (int) ServerPingTracker.INSTANCE.getDistance();
        NebulaChatLogger.logText(
                "Mineshaft",
                "Leap: the connection lags (ping " + ping + " ms, spread " + spread + " ms), no leaps while it does");
    }

    private MineshaftMobFact findCloseHostileMob(ShaftFacts shaftFacts) {
        for (Object item : shaftFacts.getMobs()) {
            MineshaftMobFact mob = (MineshaftMobFact) item;
            if (this.isOtherHostileMob(mob) && mob.getReach() <= 6.0) {
                return mob;
            }
        }
        return null;
    }

    private boolean isOtherHostileMob(MineshaftMobFact mob) {
        if (!mob.isEnabled() || !mob.isTracked() || !mob.isHostile()) {
            return false;
        }
        Integer allowedId = (Integer) this.function.invoke();
        return allowedId == null || mob.getId() != allowedId;
    }

    Function1 createMobSafePointPredicate(ShaftFacts shaftFacts) {
        List hostileMobs = new ArrayList();
        for (Object item : shaftFacts.getMobs()) {
            MineshaftMobFact mob = (MineshaftMobFact) item;
            if (this.isOtherHostileMob(mob)) {
                hostileMobs.add(mob);
            }
        }
        return shaftPoint -> MineshaftLeapPlanner.matchesItems(hostileMobs, (ShaftPoint) shaftPoint);
    }

    double resolveWalkSpeedBps(ShaftFacts shaftFacts) {
        return this.contextPrimary.getAverageBlocksPerSecond(
                MineshaftLeapGeometry.INSTANCE.resolveAmount(shaftFacts.getSpeed()));
    }

    LeapArcLeg currentHopLeg() {
        if (this.contextAux != null && this.contextAux.getHops() != null) {
            return (LeapArcLeg) CollectionsKt.getOrNull(this.contextAux.getHops(), this.tickCounter);
        }
        return null;
    }

    ShaftPoint currentPlayerSpot() {
        return MineshaftVectorUtil.toPointDto(MinecraftAccessor.getPlayer().position());
    }

    public static final Integer getIndex() {
        return null;
    }

    public static final CharSequence computeText(MineshaftLeapPlanner planner, LeapArcLeg leapArcLeg) {
        return MineshaftLeapExecutionHelper.formatHopDescription(leapArcLeg);
    }

    public static final boolean matchesMineshaftLeapPlanner(
            MineshaftLeapPlanner planner,
            long longVal,
            boolean requireJumping,
            HitResult hitResult) {
        return planner.phase == MineshaftLeapPlanner.Phase.PACKET
                && planner.timestampFallback == longVal
                && Objects.equals(
                        SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()),
                        "SILK_EDGE_SWORD")
                && MinecraftAccessor.getInstance().gui.screen() == null
                && (!requireJumping || planner.isAscendingInJump())
                && InteractionChecks.plainRightClick(hitResult);
    }

    public static final Unit resolveMineshaft(long longVal, MineshaftLeapPlanner planner) {
        NebulaChatLogger.logText(
                "Mineshaft",
                "Leap: click " + (longVal - planner.timestampExtra) + " ticks after the walk ended");
        planner.elapsedMs = longVal;
        planner.contextPrimary.setLastLeapStartTick(longVal);
        MineshaftFailsafeGuard.INSTANCE.markLeapInitiated(longVal);
        return Unit.INSTANCE;
    }

    public static final boolean matchesItems(List mobs, ShaftPoint shaftPoint) {
        if (mobs instanceof Collection col && col.isEmpty()) {
            return true;
        }
        for (Object item : mobs) {
            MineshaftMobFact mob = (MineshaftMobFact) item;
            if (shaftPoint.distanceTo(mob.getSpot()) < 4.0) {
                return false;
            }
        }
        return true;
    }

    public static final boolean matchesMineshaftLeapPlanner(MineshaftLeapPlanner planner, ShaftPoint shaftPoint) {
        return planner.canWalkFromSpotToGoal(shaftPoint);
    }

    public enum Phase {
        IDLE,
        PLAN,
        TO_LAUNCH,
        SETTLE,
        HAND,
        AIM,
        JUMP,
        PACKET,
        FLIGHT,
        DONE,
        SPENT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum ShortcutOption {
        SHORTCUT,
        ONLY;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        private void applyPosition(PlayerPhysicsSimulator sim) {
            sim.setSecondaryFactor(0.0F);
            sim.setAlternateFactor(0.0F);
            sim.setFallbackEnabled(false);
            sim.setExtendedEnabled(false);
            sim.setInternalEnabled(false);
            sim.setDirectEnabled(false);
        }

        public static final void processContext(
                MineshaftLeapPlanner.Companion companion,
                PlayerPhysicsSimulator sim) {
            companion.applyPosition(sim);
        }
    }
}
