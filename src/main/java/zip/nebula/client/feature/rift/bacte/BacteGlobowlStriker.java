package zip.nebula.client.feature.rift.bacte;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.rift.BacteMacroFeature;
import zip.nebula.client.feature.rift.bacte.model.BacteGlobowlScorer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BacteGlobowlStriker {

    public static final BacteGlobowlStriker INSTANCE = new BacteGlobowlStriker();

    public static final Color CYAN_COLOR = ColorUtil.withAlpha(Color.CYAN, 220);

    public static final Color YELLOW_COLOR = ColorUtil.withAlpha(Color.YELLOW, 220);

    public static final List ITEMS;

    public static BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment;

    public static RotationHandle rotationHandle;

    public static BacteGlobowlStriker.GlobowlStrikeRecord globowlStrikeRecord;

    public static long lastTimestamp = -100L;

    public static int selectedIndex = -1;

    public static String label;

    public static long activeLastTimestamp = -100L;

    public static Double factor;

    public static long currentLastTimestamp;

    public static long primaryLastTimestamp;

    public static Long timestamp;

    public static long secondaryLastTimestamp;

    public static final HashMap cacheMap = new HashMap();

    public static Vec3 targetPosition;

    public static final Function1 handlerCallback = entity -> BacteGlobowlStriker.canEntityNow((Entity) entity);

    public static Integer count;

    static {
        ITEMS = CollectionsKt.listOf(new Double[] { 10.0, -10.0, 20.0, -20.0, 30.0, -30.0 });
    }

    public static boolean canBacteGlobowlStriker(
        BacteGlobowlStriker striker,
        Vec3 eyePos,
        Rotation rotation,
        AABB bounds,
        double reach,
        Entity targetEntity,
        int mask,
        Object marker
    ) {
        if ((mask & 16) != 0) {
            targetEntity = null;
        }
        return BacteGlobowlScorer.clipsUnobstructed(eyePos, rotation, bounds, reach, targetEntity);
    }

    public static final boolean canEntityNow(Entity entity) {
        return false;
    }

    public static final boolean canTimestamp(long currentTick, Long expiryTick) {
        return expiryTick <= currentTick;
    }

    public static final boolean canBacteFightState(BacteFightTracker.MinionSlime minionSlime) {
        return !minionSlime.isLaunched() && !cacheMap.containsKey(minionSlime.getEntity().getId());
    }

    public static final BacteGlobowlStriker.ActiveStrikeAssignment resolveActiveStrikeAssignment(
        BacteFightTracker.MinionSlime minionSlime,
        long tick,
        BacteGlobowlStriker.TentacleTarget tentacleTarget
    ) {
        Double cost = BacteGlobowlScorer.scoreSlimeStrike(minionSlime.getEntity(), tentacleTarget);
        return cost != null
            ? new BacteGlobowlStriker.ActiveStrikeAssignment(minionSlime.getEntity(), tentacleTarget, cost, tick)
            : null;
    }

    public static final Sequence collectSequence(List targets, long tick, BacteFightTracker.MinionSlime minionSlime) {
        return SequencesKt.mapNotNull(
            CollectionsKt.asSequence(targets),
            target -> BacteGlobowlStriker.resolveActiveStrikeAssignment(minionSlime, tick, (BacteGlobowlStriker.TentacleTarget) target)
        );
    }

    public static final boolean canScale(float idealYaw, float yawTolerance, Float chosenYaw, float currentYaw) {
        return Math.abs(Rotation.COMPANION.resolveFactorAlt(currentYaw - idealYaw)) <= yawTolerance
            && Math.abs(Rotation.COMPANION.resolveFactorAlt(currentYaw - chosenYaw)) <= 2.0F;
    }

    public static final boolean canGlobowlStriker(float idealYaw, float currentYaw) {
        return Math.abs(Rotation.COMPANION.resolveFactorAlt(currentYaw - idealYaw)) <= 35.0F;
    }

    public static final CharSequence formatCharSequence(Entry entry) {
        return entry.getValue() + " " + entry.getKey();
    }

    public static final boolean canPosition(
        float idealYaw,
        float maxOffset,
        Vec3 eyePos,
        float pitch,
        AABB bounds,
        double reach,
        Slime slime,
        float candidateYaw
    ) {
        return Math.abs(candidateYaw - idealYaw) <= maxOffset
            && BacteGlobowlScorer.clipsUnobstructed(eyePos, new Rotation(candidateYaw, pitch), bounds, reach, slime);
    }

    public final boolean hasGlobowlStriker() {
        return activeStrikeAssignment != null;
    }

    public final Slime getSlime() {
        return activeStrikeAssignment != null ? activeStrikeAssignment.getSlime() : null;
    }

    public final String getText() {
        if (activeStrikeAssignment == null || activeStrikeAssignment.getTentacleTarget() == null) {
            return null;
        }
        return activeStrikeAssignment.getTentacleTarget().getLabel();
    }

    public final Vec3 getPosition() {
        BacteGlobowlStriker.ActiveStrikeAssignment current = activeStrikeAssignment;
        if (current == null || !BacteGlobowlScorer.isAssignmentValid(current)) {
            return null;
        }
        return BacteGlobowlScorer.resolveCueStandPosition(current.getSlime(), current.getTentacleTarget());
    }

    public final Vec3 resolvePosition(List targets, long tick) {
        BacteGlobowlScorer.verifyPendingStrikeOutcome(tick);
        long skippedTicks = tick - secondaryLastTimestamp - 1L;
        secondaryLastTimestamp = tick;
        if (skippedTicks > 0L) {
            primaryLastTimestamp += skippedTicks;
            timestamp = null;
        }
        BacteGlobowlStriker.ActiveStrikeAssignment previous = activeStrikeAssignment;
        BacteGlobowlStriker.ActiveStrikeAssignment stillValid = this.validateExistingAssignment(previous, targets);
        Double refreshedScore = stillValid != null
            ? BacteGlobowlScorer.scoreSlimeStrike(stillValid.getSlime(), stillValid.getTentacleTarget())
            : null;
        if (refreshedScore != null) {
            currentLastTimestamp = tick;
        }
        BacteGlobowlStriker.ActiveStrikeAssignment retained = this.retainCurrentAssignment(stillValid, refreshedScore, tick);
        CollectionsKt.removeAll(cacheMap.values(), val -> BacteGlobowlStriker.canTimestamp(tick, (Long) val));
        BacteGlobowlStriker.ActiveStrikeAssignment cheapest = BacteGlobowlScorer.findCheapestAssignment(targets, tick);
        BacteGlobowlStriker.ActiveStrikeAssignment chosen = this.selectAssignment(retained, cheapest, tick);
        this.handleAssignmentTransition(previous, stillValid, refreshedScore, retained, chosen, tick);
        if (chosen == null) {
            BacteGlobowlScorer.logNoGlobowlSummary(targets, tick);
        }
        activeStrikeAssignment = chosen;
        return chosen != null
            ? BacteGlobowlScorer.resolveCueStandPosition(chosen.getSlime(), chosen.getTentacleTarget())
            : null;
    }

    public final Vec3 resolvePositionAlt(Vec3 cueVec, Vec3 nextWalkVec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        BacteGlobowlStriker.ActiveStrikeAssignment current = activeStrikeAssignment;
        if (player == null || current == null || current.getSlime() == null) {
            return null;
        }
        Slime slime = current.getSlime();
        double cueDist = Math.hypot(cueVec.x - player.getX(), cueVec.z - player.getZ());
        double dx = nextWalkVec.x - player.getX();
        double dz = nextWalkVec.z - player.getZ();
        double stepDist = Math.hypot(dx, dz);
        double snapThreshold = targetPosition != null ? 3.0 : 4.0;
        if (cueDist > snapThreshold && stepDist >= 0.001) {
            double scale = Math.max(stepDist, 4.0) / stepDist;
            Vec3 lookAhead = new Vec3(player.getX() + dx * scale, player.getEyeY(), player.getZ() + dz * scale);
            targetPosition = lookAhead;
            return lookAhead;
        }
        targetPosition = null;
        return slime.getBoundingBox().getCenter();
    }

    public final boolean isGlobowlStriker(long tick) {
        BacteGlobowlStriker.ActiveStrikeAssignment current = activeStrikeAssignment;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (current == null || player == null) {
            return false;
        }
        Slime slime = current.getSlime();
        BacteFightTracker.MinionSlime minion = BacteGlobowlScorer.findMinionByEntity(slime);
        if (minion == null || minion.isLaunched() || !BacteGlobowlScorer.canOneHitKillOrLaunch(minion.getHealth()) || tick - lastTimestamp < 9L) {
            return false;
        }
        Vec3 direction = BacteGlobowlScorer.computeTargetDirection(slime, current.getTentacleTarget());
        if (direction == null) {
            return false;
        }
        Vec3 eyePos = player.getEyePosition();
        Vec3 center = slime.getBoundingBox().getCenter();
        float idealYaw = Rotation.COMPANION.resolveRotationSecondary(center.add(direction), center).getYaw();
        float pitch = Rotation.COMPANION.resolveRotationSecondary(center, eyePos).getPitch();
        Float clearYaw = BacteGlobowlScorer.findClearStrikeYaw(
            eyePos,
            idealYaw,
            pitch,
            BacteGlobowlScorer.computeAllowedYawTolerance(slime, current.getTentacleTarget()),
            slime.getBoundingBox(),
            BacteGlobowlScorer.getEffectiveStrikeReach(),
            slime
        );
        return clearYaw != null && Math.abs(Rotation.COMPANION.resolveFactorAlt(player.getYRot() - clearYaw)) <= 15.0F;
    }

    public final void handleAimSettings(long tick, AimSettings aimSettings) {
        BacteGlobowlStriker.ActiveStrikeAssignment current = activeStrikeAssignment;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (current == null || player == null) {
            return;
        }
        Slime slime = current.getSlime();
        BacteFightTracker.MinionSlime minion = BacteGlobowlScorer.findMinionByEntity(slime);
        if (minion == null || minion.isLaunched()) {
            return;
        }
        Vec3 direction = BacteGlobowlScorer.computeTargetDirection(slime, current.getTentacleTarget());
        if (direction == null) {
            return;
        }
        this.aimAndStrikeMinion(player, current, slime, minion, direction, tick, aimSettings);
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, Vec3 cueVec, List pathPoints) {
        BacteGlobowlStriker.ActiveStrikeAssignment current = activeStrikeAssignment;
        if (current == null || !BacteGlobowlScorer.isAssignmentValid(current)) {
            return;
        }
        if (pathPoints.size() >= 2) {
            Collection elevated = new ArrayList(CollectionsKt.collectionSizeOrDefault(pathPoints, 10));
            for (Object item : pathPoints) {
                elevated.add(((Vec3) item).add(0.0, 0.1, 0.0));
            }
            WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, (List) elevated, CYAN_COLOR, 2.0, false);
        }
        WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, cueVec, 0.3, 0.05, CYAN_COLOR, false, 24);
        Vec3 slimeCenter = current.getSlime()
            .getPosition(render3DEvent.getTickDelta())
            .add(0.0, (double) current.getSlime().getBbHeight() / 2.0, 0.0);
        Vec3 targetPos = current.getTentacleTarget().getPosition();
        WorldRender3D.INSTANCE.handleRenderDEventExtra(
            render3DEvent,
            slimeCenter,
            new Vec3(targetPos.x, slimeCenter.y, targetPos.z),
            YELLOW_COLOR,
            2.0,
            false
        );
    }

    public final void updateGlobowlStriker() {
        this.updateGlobowlStrikerNow();
        activeStrikeAssignment = null;
        globowlStrikeRecord = null;
        targetPosition = null;
        factor = null;
        timestamp = null;
        cacheMap.clear();
    }

    public final void updateGlobowlStrikerNow() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    private void aimAndStrikeMinion(
        LocalPlayer player,
        BacteGlobowlStriker.ActiveStrikeAssignment current,
        Slime slime,
        BacteFightTracker.MinionSlime minion,
        Vec3 direction,
        long tick,
        AimSettings aimSettings
    ) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 center = slime.getBoundingBox().getCenter();
        float idealYaw = Rotation.COMPANION.resolveRotationSecondary(center.add(direction), center).getYaw();
        float pitch = Rotation.COMPANION.resolveRotationSecondary(center, eyePos).getPitch();
        double reach = BacteGlobowlScorer.getEffectiveStrikeReach();
        AABB box = slime.getBoundingBox();
        float tolerance = BacteGlobowlScorer.computeAllowedYawTolerance(slime, current.getTentacleTarget());
        boolean launchReady = BacteGlobowlScorer.canOneHitKillOrLaunch(minion.getHealth()) || BacteGlobowlScorer.isNearbyMinionCountLow(player);
        Float launchYaw = launchReady ? BacteGlobowlScorer.findClearStrikeYaw(eyePos, idealYaw, pitch, tolerance, box, reach, slime) : null;
        boolean softenReady = !launchReady
            && box.distanceToSqr(eyePos) <= reach * reach
            && Math.abs(Rotation.COMPANION.resolveFactorAlt(Rotation.COMPANION.resolveRotationSecondary(center, eyePos).getYaw() - idealYaw)) <= 35.0F;
        rotationHandle = this.dispatchStrikeRotation(slime, center, pitch, tolerance, launchYaw, softenReady, reach, aimSettings);
        if (this.canTriggerStrikeClick(player, slime, box, reach, idealYaw, tolerance, launchYaw, softenReady)) {
            this.executeStrikeClick(current, slime, minion, launchReady, tick);
        }
    }

    private RotationHandle dispatchStrikeRotation(
        Slime slime,
        Vec3 center,
        float pitch,
        float tolerance,
        Float launchYaw,
        boolean softenReady,
        double reach,
        AimSettings aimSettings
    ) {
        if (launchYaw != null) {
            return RotationController.invokeWithDefaults(
                RotationController.INSTANCE, new ViewAim(new Rotation(launchYaw, pitch), Math.min(tolerance, 1.0F), 3.0F), aimSettings, false, 4, null
            );
        }
        if (softenReady) {
            return RotationController.invokeWithDefaults(
                RotationController.INSTANCE, new EntityAim(slime, reach, handlerCallback), aimSettings, false, 4, null
            );
        }
        Vec3 lookAhead = targetPosition;
        PositionAim fallbackAim = lookAhead != null ? new PositionAim(lookAhead, 0.5) : new PositionAim(center, 0.3);
        return RotationController.invokeWithDefaults(RotationController.INSTANCE, fallbackAim, aimSettings, false, 4, null);
    }

    private boolean canTriggerStrikeClick(
        LocalPlayer player,
        Slime slime,
        AABB box,
        double reach,
        float idealYaw,
        float tolerance,
        Float launchYaw,
        boolean softenReady
    ) {
        if (launchYaw != null) {
            return BacteGlobowlScorer.isCrosshairReadyToHit(
                this,
                player,
                slime,
                box,
                reach,
                yaw -> BacteGlobowlStriker.canScale(idealYaw, tolerance, launchYaw, KotlinReflectBridge.unboxFloat(yaw))
            );
        }
        return softenReady && BacteGlobowlScorer.isCrosshairReadyToHit(
            this,
            player,
            slime,
            box,
            reach,
            yaw -> BacteGlobowlStriker.canGlobowlStriker(idealYaw, KotlinReflectBridge.unboxFloat(yaw))
        );
    }

    private void executeStrikeClick(
        BacteGlobowlStriker.ActiveStrikeAssignment current,
        Slime slime,
        BacteFightTracker.MinionSlime minion,
        boolean launchReady,
        long tick
    ) {
        if (tick - lastTimestamp < 11L) {
            return;
        }
        Long lastHit = BacteFightTracker.INSTANCE.getLastHitTick(slime.getId());
        boolean hitOnCooldown = lastHit != null
            && (slime.getId() != selectedIndex || lastHit < lastTimestamp)
            && tick - lastHit < 11L;
        if (hitOnCooldown) {
            return;
        }
        lastTimestamp = tick;
        selectedIndex = slime.getId();
        globowlStrikeRecord = new BacteGlobowlStriker.GlobowlStrikeRecord(
            slime.getId(),
            minion.getHealth(),
            tick,
            launchReady,
            current.getTentacleTarget().getLabel(),
            BacteEntityPositionUtil.resolvePosition(slime)
        );
        InputController.INSTANCE.leftClick();
    }

    private BacteGlobowlStriker.ActiveStrikeAssignment validateExistingAssignment(
        BacteGlobowlStriker.ActiveStrikeAssignment current,
        List targets
    ) {
        if (current == null || !BacteGlobowlScorer.isAssignmentValid(current)) {
            return null;
        }
        for (Object item : targets) {
            BacteGlobowlStriker.TentacleTarget target = (BacteGlobowlStriker.TentacleTarget) item;
            if (target.getEntity() == current.getTentacleTarget().getEntity()) {
                return current;
            }
        }
        return null;
    }

    private BacteGlobowlStriker.ActiveStrikeAssignment retainCurrentAssignment(
        BacteGlobowlStriker.ActiveStrikeAssignment stillValid,
        Double refreshedScore,
        long tick
    ) {
        if (stillValid == null) {
            return null;
        }
        BacteGlobowlStriker.ActiveStrikeAssignment updated;
        if (refreshedScore != null) {
            double smoothed = refreshedScore < stillValid.getThreshold()
                ? refreshedScore
                : stillValid.getThreshold() + (refreshedScore - stillValid.getThreshold()) * 0.1;
            updated = new BacteGlobowlStriker.ActiveStrikeAssignment(
                stillValid.getSlime(), stillValid.getTentacleTarget(), smoothed, stillValid.getLastTimestamp()
            );
        } else {
            updated = tick - currentLastTimestamp <= 20L ? stillValid : null;
        }
        if (updated == null || BacteGlobowlScorer.shouldGiveUpOnAssignment(updated, tick)) {
            return null;
        }
        return updated;
    }

    private BacteGlobowlStriker.ActiveStrikeAssignment selectAssignment(
        BacteGlobowlStriker.ActiveStrikeAssignment retained,
        BacteGlobowlStriker.ActiveStrikeAssignment cheapest,
        long tick
    ) {
        if (retained == null) {
            return cheapest;
        }
        boolean sticky = tick - retained.getLastTimestamp() < 20L || BacteGlobowlScorer.isSlimeDamaged(retained.getSlime());
        if (!sticky && cheapest != null && cheapest.getThreshold() <= retained.getThreshold() * 0.5) {
            return cheapest;
        }
        return retained;
    }

    private void handleAssignmentTransition(
        BacteGlobowlStriker.ActiveStrikeAssignment previous,
        BacteGlobowlStriker.ActiveStrikeAssignment stillValid,
        Double refreshedScore,
        BacteGlobowlStriker.ActiveStrikeAssignment retained,
        BacteGlobowlStriker.ActiveStrikeAssignment chosen,
        long tick
    ) {
        if (isSameAssignmentEntities(activeStrikeAssignment, chosen)) {
            return;
        }
        targetPosition = null;
        factor = null;
        currentLastTimestamp = tick;
        primaryLastTimestamp = tick;
        timestamp = null;
        if (previous != null) {
            String reason = BacteGlobowlScorer.formatDropReason(previous, stillValid, refreshedScore, retained, chosen);
            NebulaChatLogger.logText(
                BacteMacroFeature.INSTANCE.getMacroName(),
                "Dropped Globowl #" + previous.getSlime().getId() + ": " + reason
            );
        }
        if (chosen != null) {
            double roundedCost = NebulaRuntime.computeDistance(chosen.getThreshold(), 1);
            NebulaChatLogger.logText(
                BacteMacroFeature.INSTANCE.getMacroName(),
                "Striking Globowl #" + chosen.getSlime().getId() + " into " + chosen.getTentacleTarget().getLabel() + " (cost " + roundedCost + ")"
            );
        }
    }

    private static boolean isSameAssignmentEntities(
        BacteGlobowlStriker.ActiveStrikeAssignment first,
        BacteGlobowlStriker.ActiveStrikeAssignment second
    ) {
        Integer firstSlime = first != null && first.getSlime() != null ? first.getSlime().getId() : null;
        Integer secondSlime = second != null && second.getSlime() != null ? second.getSlime().getId() : null;
        if (!Objects.equals(firstSlime, secondSlime)) {
            return false;
        }
        Integer firstTarget = first != null && first.getTentacleTarget() != null && first.getTentacleTarget().getEntity() != null
            ? first.getTentacleTarget().getEntity().getId()
            : null;
        Integer secondTarget = second != null && second.getTentacleTarget() != null && second.getTentacleTarget().getEntity() != null
            ? second.getTentacleTarget().getEntity().getId()
            : null;
        return Objects.equals(firstTarget, secondTarget);
    }

    public record GlobowlStrikeRecord(
        int counter,
        int activeCounter,
        long lastTimestamp,
        boolean active,
        String label,
        Vec3 targetPosition
    ) {
        public int getCounter() {
            return this.counter;
        }

        public int getActiveCounter() {
            return this.activeCounter;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public boolean isActive() {
            return this.active;
        }

        public String getLabel() {
            return this.label;
        }

        public Vec3 getTargetPosition() {
            return this.targetPosition;
        }
    }

    public record GlobowlClusterGrouping(Iterable iterable) implements Grouping {
        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            return (String) obj;
        }
    }

    public record TentacleTarget(Entity entity, String label) {
        public Entity getEntity() {
            return this.entity;
        }

        public String getLabel() {
            return this.label;
        }

        public Vec3 getPosition() {
            return BacteEntityPositionUtil.resolvePosition(this.entity);
        }

        public double getTentacleTarget() {
            return (double) this.entity.getBbWidth() / 2.0;
        }
    }

    public record ActiveStrikeAssignment(
        Slime slime,
        BacteGlobowlStriker.TentacleTarget tentacleTarget,
        double threshold,
        long lastTimestamp
    ) {
        public Slime getSlime() {
            return this.slime;
        }

        public BacteGlobowlStriker.TentacleTarget getTentacleTarget() {
            return this.tentacleTarget;
        }

        public double getThreshold() {
            return this.threshold;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }
}
