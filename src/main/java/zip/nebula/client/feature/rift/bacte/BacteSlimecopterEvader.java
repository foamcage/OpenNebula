package zip.nebula.client.feature.rift.bacte;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.rift.BacteMacroFeature;
import zip.nebula.client.feature.rift.bacte.model.BacteHopSimulator;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BacteSlimecopterEvader {

    public static final BacteSlimecopterEvader INSTANCE = new BacteSlimecopterEvader();

    public static final WalkPathExecutor.Controls component = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);

    public static final List ITEMS = BacteMove.COMPANION.getItems();

    public static final List ACTIVE_ITEMS;

    public static final Color GREEN_COLOR = ColorUtil.withAlpha(Color.GREEN, 200);

    public static boolean active;

    public static Integer count;

    public static boolean currentActive;

    public static Integer activeCount;

    public static boolean primaryActive;

    public static BacteSlimecopterEvader.HopActionSpec hopActionSpec;

    public static long lastTimestamp;

    public static List items;

    public static String label;

    static {
        ACTIVE_ITEMS = CollectionsKt.listOf(new Double[] { 0.0, 45.0, -45.0, 90.0, -90.0 });
    }

    public static WalkPathExecutor.Controls resolveComponent(
        BacteSlimecopterEvader evader,
        Vec3 lookTarget,
        Vec3 goalTarget,
        int mask,
        Object marker
    ) {
        if ((mask & 2) != 0) {
            goalTarget = null;
        }
        return evader.resolveComponent(lookTarget, goalTarget);
    }

    public static Integer resolveBacteSlimecopterEvader(
        BacteSlimecopterEvader evader,
        BacteSlimecopterEvader.TrajectoryTrace settledTrace,
        long currentTick,
        boolean exact,
        int mask,
        Object marker
    ) {
        if ((mask & 4) != 0) {
            exact = false;
        }
        return BacteHopSimulator.findFirstBladeArrivalTick(settledTrace, currentTick, exact);
    }

    public static BacteSlimecopterEvader.TrajectoryTrace resolveTrajectoryTrace(
        BacteSlimecopterEvader evader,
        PlayerPhysicsSimulator startSim,
        Vec3 lookTarget,
        int maxSteps,
        Function1 controlProvider,
        Function1 stopCondition,
        int mask,
        Object marker
    ) {
        if ((mask & 16) != 0) {
            stopCondition = sim -> BacteSlimecopterEvader.canPlayerPhysicsSimulatorNow((PlayerPhysicsSimulator) sim);
        }
        return BacteHopSimulator.simulateTrajectory(startSim, lookTarget, maxSteps, controlProvider, stopCondition);
    }

    public static final WalkPathExecutor.Controls resolveComponent(int step) {
        return component;
    }

    public static final boolean canPlayerPhysicsSimulatorNow(PlayerPhysicsSimulator sim) {
        return sim.isEnabled();
    }

    public static final boolean canBacteSlimecopterEvader(BacteSlimecopterEvader evader, PlayerPhysicsSimulator sim) {
        return BacteHopSimulator.isSettledOnGround(sim);
    }

    public final boolean isActive() {
        return active;
    }

    public final Integer getCount() {
        return count;
    }

    public final boolean isCurrentActive() {
        return currentActive;
    }

    public final boolean isPrimaryActive() {
        return primaryActive;
    }

    public final boolean hasSlimecopterEvader() {
        return hopActionSpec != null;
    }

    public final boolean hasSlimecopterEvaderNow() {
        return !active || (hopActionSpec == null && (activeCount != null ? activeCount : 4) >= 4);
    }

    public final void setSlimecopterEvader(boolean enabled) {
        if (enabled == active) {
            return;
        }
        active = enabled;
        String message;
        if (enabled) {
            String dueStr = count != null ? count.toString() : "?";
            message = "Hops on, a blade in " + dueStr + "t";
        } else {
            message = "Hops off";
        }
        NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), message);
        if (!enabled) {
            this.updateSlimecopterEvader();
        }
    }

    public final void setPosition(Vec3 lookTarget) {
        if (!BacteSlimecopterTracker.INSTANCE.hasDistanceHolder()) {
            count = null;
            return;
        }
        BacteSlimecopterEvader.TrajectoryTrace settled = BacteHopSimulator.simulateSettlingTrajectory(
            this, SlayerFootworkController.COMPANION.getPosition(), lookTarget
        );
        count = settled != null
            ? resolveBacteSlimecopterEvader(INSTANCE, settled, BacteTickClock.INSTANCE.getClientTickCount(), false, 4, null)
            : null;
    }

    public final WalkPathExecutor.Controls resolveComponent(Vec3 lookTarget, Vec3 goalTarget) {
        long tick = BacteTickClock.INSTANCE.getClientTickCount();
        currentActive = false;
        activeCount = null;
        if (hopActionSpec != null) {
            int hopStep = (int) (tick - lastTimestamp);
            if (this.isOngoingHopValid(hopActionSpec, hopStep)) {
                return hopActionSpec.resolveComponent(hopStep);
            }
            hopActionSpec = null;
        }
        BacteSlimecopterEvader.TrajectoryTrace settled = BacteHopSimulator.simulateSettlingTrajectory(
            this, SlayerFootworkController.COMPANION.getPosition(), lookTarget
        );
        if (settled == null) {
            this.logStateTransition("settling", "can't come to rest, standing");
            return component;
        }
        Integer conservativeArrival = resolveBacteSlimecopterEvader(this, settled, tick, false, 4, null);
        if (conservativeArrival == null) {
            items = null;
            this.logStateTransition("idle", "no blade due");
            return component;
        }
        Integer exactArrival = BacteHopSimulator.findFirstBladeArrivalTick(settled, tick, true);
        int arrivalOffset = exactArrival != null ? exactArrival : conservativeArrival;
        int passOffset = BacteHopSimulator.findBladePassTick(settled, tick, arrivalOffset, true);
        List evaluatedPlans = this.evaluateCandidateHops(settled, lookTarget, goalTarget, tick, arrivalOffset, passOffset);
        return this.applySelectedHopPlan(BacteHopSimulator.selectBestHopPlan(evaluatedPlans), settled, tick, arrivalOffset);
    }

    public final boolean isSlimecopterEvader() {
        return BacteHopSimulator.shouldImmediateMomentumJump(MinecraftAccessor.getPlayer());
    }

    public final Vec3 resolvePosition(double maxDist) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        Vec3 tangentDir = BacteHopSimulator.computeBladeTangentDirection(player.getX(), player.getZ());
        if (tangentDir == null) {
            return null;
        }
        double baseAngle = Math.toDegrees(Math.atan2(tangentDir.z, tangentDir.x));
        for (Object item : ACTIVE_ITEMS) {
            double rad = Math.toRadians(baseAngle + ((Number) item).doubleValue());
            Vec3 direction = new Vec3(Math.cos(rad), 0.0, Math.sin(rad));
            Vec3 landing = this.resolvePosition(player.position(), direction, maxDist);
            if (landing != null
                && this.canPosition(landing)
                && BacteArenaOverlayFeature.INSTANCE.canPosition(landing, BacteHazardEvaluator.INSTANCE.getArenaEdgeMargin())) {
                return direction;
            }
        }
        return null;
    }

    public final boolean canPosition(Vec3 pos) {
        return BacteHopSimulator.isLandingClearForTicks(pos);
    }

    public final Vec3 resolvePosition(Vec3 startPos, Vec3 direction, double maxDist) {
        return BacteHopSimulator.raycastClearLeechLanding(startPos, direction, maxDist);
    }

    public final void setRenderDEvent(Render3DEvent render3DEvent) {
        if (items != null) {
            WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, items, GREEN_COLOR, 2.0, false);
        }
    }

    public final void updateSlimecopterEvader() {
        hopActionSpec = null;
        items = null;
        label = null;
        count = null;
        currentActive = false;
        activeCount = null;
    }

    private List evaluateCandidateHops(
        BacteSlimecopterEvader.TrajectoryTrace settled,
        Vec3 lookTarget,
        Vec3 goalTarget,
        long tick,
        int arrivalOffset,
        int passOffset
    ) {
        List evaluated = new ArrayList();
        for (Object item : BacteHopSimulator.buildCandidateHopSpecs(settled.getSimPlayerState(), goalTarget)) {
            BacteSlimecopterEvader.HopActionSpec spec = (BacteSlimecopterEvader.HopActionSpec) item;
            BacteSlimecopterEvader.TrajectoryTrace hopTrace = resolveTrajectoryTrace(
                INSTANCE,
                settled.getSimPlayerState(),
                lookTarget,
                30,
                step -> spec.resolveComponent(KotlinReflectBridge.unboxInt(step)),
                null,
                16,
                null
            );
            BacteSlimecopterEvader.EvaluatedHopPlan plan = BacteHopSimulator.evaluateHopPlan(
                spec, hopTrace, settled, tick, arrivalOffset, passOffset
            );
            if (plan != null) {
                evaluated.add(plan);
            }
        }
        return evaluated;
    }

    private WalkPathExecutor.Controls applySelectedHopPlan(
        BacteSlimecopterEvader.EvaluatedHopPlan chosen,
        BacteSlimecopterEvader.TrajectoryTrace settled,
        long tick,
        int arrivalOffset
    ) {
        currentActive = chosen == null || !chosen.isActive();
        if (chosen == null) {
            items = null;
            this.logStateTransition("none", "no hop for the blade due in " + arrivalOffset + "t");
            return component;
        }
        items = chosen.getTrajectoryTrace().getItems();
        String windowDesc = chosen.isActive()
            ? "margin " + chosen.getActiveCounter() + "t"
            : "best, touching " + chosen.getCurrentCounter() + "t";
        String specLabel = chosen.getHopActionSpec().getLabel();
        if (chosen.getCounter() <= 0 && settled.getItems().isEmpty()) {
            hopActionSpec = chosen.getHopActionSpec();
            lastTimestamp = tick;
            primaryActive = chosen.isActive();
            this.logStateTransition("hop " + tick, "hop " + specLabel + " (" + windowDesc + ", blade in " + arrivalOffset + "t)");
            return chosen.getHopActionSpec().resolveComponent(0);
        }
        activeCount = settled.getItems().size() + chosen.getCounter();
        this.logStateTransition(
            "wait " + specLabel + " " + chosen.isActive(),
            "waiting " + chosen.getCounter() + "t to hop " + specLabel + " (" + windowDesc + ", blade in " + arrivalOffset + "t)"
        );
        return component;
    }

    private boolean isOngoingHopValid(BacteSlimecopterEvader.HopActionSpec spec, int step) {
        boolean onGround = MinecraftAccessor.getPlayer().onGround();
        if (step == 1 && onGround) {
            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Hop " + spec.getLabel() + " didn't leave the ground");
            return false;
        }
        return step <= 30 && !onGround;
    }

    private void logStateTransition(String stateKey, String description) {
        if (!Objects.equals(stateKey, label)) {
            label = stateKey;
            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Hops: " + description);
        }
    }

    public record HopActionSpec(
        String label,
        int counter,
        int activeCounter,
        int currentCounter,
        boolean active
    ) {
        public HopActionSpec(String label, int counter, int activeCounter, int currentCounter) {
            this(label, counter, activeCounter, currentCounter, counter != 0 || activeCounter != 0);
        }

        public String getLabel() {
            return this.label;
        }

        public int getCounter() {
            return this.counter;
        }

        public int getActiveCounter() {
            return this.activeCounter;
        }

        public int getCurrentCounter() {
            return this.currentCounter;
        }

        public boolean isActive() {
            return this.active;
        }

        public WalkPathExecutor.Controls resolveComponent(int step) {
            boolean jump = step == 0;
            if (this.active && step < this.currentCounter) {
                return new WalkPathExecutor.Controls(this.counter, this.activeCounter, jump, this.counter > 0);
            }
            return new WalkPathExecutor.Controls(0, 0, jump, false, false, false, 59, null);
        }
    }

    public record EvaluatedHopPlan(
        BacteSlimecopterEvader.HopActionSpec hopActionSpec,
        BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace,
        int counter,
        int activeCounter,
        int currentCounter,
        boolean active
    ) {
        public EvaluatedHopPlan(
            BacteSlimecopterEvader.HopActionSpec hopActionSpec,
            BacteSlimecopterEvader.TrajectoryTrace trajectoryTrace,
            int counter,
            int activeCounter,
            int currentCounter
        ) {
            this(hopActionSpec, trajectoryTrace, counter, activeCounter, currentCounter, currentCounter == 0);
        }

        public BacteSlimecopterEvader.HopActionSpec getHopActionSpec() {
            return this.hopActionSpec;
        }

        public BacteSlimecopterEvader.TrajectoryTrace getTrajectoryTrace() {
            return this.trajectoryTrace;
        }

        public int getCounter() {
            return this.counter;
        }

        public int getActiveCounter() {
            return this.activeCounter;
        }

        public int getCurrentCounter() {
            return this.currentCounter;
        }

        public boolean isActive() {
            return this.active;
        }
    }

    public record TrajectoryTrace(
        List items,
        PlayerPhysicsSimulator simPlayerState,
        String label,
        boolean active
    ) {
        public List getItems() {
            return this.items;
        }

        public PlayerPhysicsSimulator getSimPlayerState() {
            return this.simPlayerState;
        }

        public String getLabel() {
            return this.label;
        }

        public boolean isActive() {
            return this.active;
        }
    }
}
