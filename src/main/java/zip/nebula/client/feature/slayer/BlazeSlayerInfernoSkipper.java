package zip.nebula.client.feature.slayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.text.Regex;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.inferno.InfernoRagnarockHandler;
import zip.nebula.client.feature.slayer.inferno.InfernoSkipTrajectoryEvaluator.SkipSpots;
import zip.nebula.client.feature.slayer.inferno.InfernoSkipTrajectoryEvaluator.VecHolder;
import zip.nebula.client.feature.slayer.inferno.InfernoSkipTrajectoryEvaluator;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapGuard;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class BlazeSlayerInfernoSkipper {

    public static final BlazeSlayerInfernoSkipper INSTANCE = new BlazeSlayerInfernoSkipper();
    public static final List<Double> items = CollectionsKt.listOf(0.6, 1.0, 1.3, 1.6);
    public static final List<Double> itemsPrimary = CollectionsKt.listOf(0.5, 1.0, 1.5, 2.0);
    public static final Regex MATCH_PATTERN = new Regex("Smoldering Blaze ([\\d,.]+[kMB]?)/([\\d,.]+[kMB]?)\u2764");
    public static final MoodyGrappleshotController mOODYGRAPPLESHOT = new MoodyGrappleshotController(
        "slayer-inferno-skip-grapple", 4.0, BlazeSlayerInfernoSkipper::getDistance, 15.0, true
    );
    public static final HotbarSwapGuard slayerinfernoskip = new HotbarSwapGuard("slayer-inferno-skip-wand");
    public static final Function1<Entity, Boolean> function = BlazeSlayerInfernoSkipper::matchesEntity;

    public static long timestamp = -1L;
    public static boolean enabled;
    public static VecHolder vecHolder;
    public static RotationHandle context;
    public static long timestampPrimary = -1L;
    public static LivingEntity entity;
    public static LivingEntity entityPrimary;
    public static LivingEntity entitySecondary;
    public static boolean enabledPrimary;

    public final LivingEntity getEntitySecondary() {
        return entitySecondary;
    }

    public final boolean isEnabledPrimary() {
        return enabledPrimary;
    }

    public final boolean canHandleEntity(LivingEntity candidate) {
        return candidate == entitySecondary && !enabledPrimary;
    }

    public final boolean hasVecHolder() {
        return vecHolder != null;
    }

    public final Vec3 getVec() {
        VecHolder holder = vecHolder;
        if (holder == null) {
            return null;
        }
        Blaze hooked = holder.getBlazePrimary();
        if (hooked != null && !MobHeadTextureUtil.matchesEntityPrimaryAlt(hooked)) {
            AABB box = hooked.getBoundingBox();
            if (box != null && box.getCenter() != null) {
                return box.getCenter();
            }
        }
        return holder.getVecPrimary().add(0.0, 1.62, 0.0);
    }

    public final EntityAim getEntityAim() {
        return vecHolder != null ? vecHolder.getEntityAim() : null;
    }

    public final Vec3 getVecPrimary() {
        VecHolder holder = vecHolder;
        return (holder != null && holder.getTimestampFallback() < 0L) ? holder.getVecSecondary() : null;
    }

    public final boolean isReady() {
        return vecHolder != null && vecHolder.getBlazePrimary() != null;
    }

    public final LivingEntity getEntity() {
        VecHolder holder = vecHolder;
        return (holder != null && holder.getTimestampFallback() >= 0L) ? holder.getBlazePrimary() : null;
    }

    public final boolean isReadyPrimary() {
        if (slayerinfernoskip.getActiveSlot() != null) {
            return true;
        }
        VecHolder holder = vecHolder;
        if (holder == null) {
            return false;
        }
        return holder.getItemSet().isEmpty()
            && mOODYGRAPPLESHOT.getMOODYGRAPPLESHOT() != null
            && !InfernoSkipTrajectoryEvaluator.findEligibleBlazes(this, holder).isEmpty();
    }

    public final LivingEntity transformEntity(LivingEntity candidate) {
        if (candidate != entitySecondary) {
            return candidate;
        }
        LivingEntity primaryDemon = (LivingEntity) InfernoBossController.INSTANCE.getEntries()
            .get(InfernoBossController.INSTANCE.getSecondaryCount());
        return primaryDemon != null ? primaryDemon : candidate;
    }

    public final boolean isReadySecondary() {
        if (InfernoBossController.INSTANCE.getSECONDARY_TIMESTAMP() != timestamp) {
            this.updateState();
            timestamp = InfernoBossController.INSTANCE.getSECONDARY_TIMESTAMP();
            enabled = false;
        }
        if (!enabled && vecHolder == null && InfernoSlayerFeature.INSTANCE.getDemonSkip() && InfernoBossController.INSTANCE.isEntry()) {
            vecHolder = this.createInitialSkipPlan();
        }
        if (timestampPrimary >= 0L && InfernoBossController.INSTANCE.getTimestamp() - timestampPrimary >= 4L) {
            this.logPostKillSummaryAndReset();
        }
        VecHolder holder = vecHolder;
        if (holder == null) {
            return false;
        }
        return this.stepActiveSkipSession(holder);
    }

    private boolean stepActiveSkipSession(VecHolder holder) {
        if (!InfernoBossController.INSTANCE.isEntry()) {
            return this.giveUp("the boss reformed");
        }
        if (holder.getTimestampFallback() < 0L
            && holder.getTimestampSecondary() < 0L
            && InfernoBossController.INSTANCE.getTimestampAlt() > 105L
            && !InfernoRagnarockHandler.INSTANCE.isSlayerInferno()) {
            return this.giveUp("the blaze wasn't frozen by S+105, fighting the demons normally");
        }
        if (holder.getTimestampFallback() < 0L) {
            this.trackMovingDemons(holder);
            boolean spotsSafe = InfernoSkipTrajectoryEvaluator.isSpotSafe(holder.getVecPrimary())
                && InfernoSkipTrajectoryEvaluator.isSpotSafe(holder.getVecSecondary());
            if (!spotsSafe && !this.relocateOffBurningGround(holder)) {
                return false;
            }
        }
        Blaze hooked = holder.getBlazePrimary();
        EntityAim aim = holder.getEntityAim();
        if (hooked == null || aim == null) {
            return this.stepGrapplePhase(holder);
        }
        if (holder.getTimestampFallback() < 0L) {
            return this.stepIceSprayPhase(holder, hooked, aim);
        }
        return this.stepFrozenSplashPhase(holder, hooked);
    }

    public final void updateState() {
        mOODYGRAPPLESHOT.resetStatePrimary();
        this.releaseWandAndRotation();
        slayerinfernoskip.forceClear();
        vecHolder = null;
        entitySecondary = null;
        enabledPrimary = false;
        timestampPrimary = -1L;
        entity = null;
        entityPrimary = null;
    }

    private VecHolder createInitialSkipPlan() {
        if (!InfernoSkipTrajectoryEvaluator.isFirstSplit() && InfernoSlayerFeature.INSTANCE.getSkipFirstSplitOnly()) {
            return this.abortThisSplit("First Split Only is on");
        }
        if (InfernoBossController.INSTANCE.getTimestampAlt() > 50L) {
            return this.abortThisSplit("no split spot by S+50");
        }
        Vec3 splitPos = InfernoBossController.INSTANCE.getSecondaryPosition();
        if (splitPos == null) {
            return null;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"ICE_SPRAY_WAND"}) == null) {
            return this.abortThisSplit("no Ice Spray Wand in the hotbar");
        }
        if (mOODYGRAPPLESHOT.getMOODYGRAPPLESHOT() == null) {
            return this.abortThisSplit("no Moody Grappleshot in the hotbar");
        }
        Vec3 killPoint = InfernoSkipTrajectoryEvaluator.resolveKillTargetPoint(
            kind -> InfernoBossController.INSTANCE.getSecondaryEntries().get(kind)
        );
        if (killPoint == null) {
            return null;
        }
        SkipSpots spots = InfernoSkipTrajectoryEvaluator.findSafeKillAndStandSpots(killPoint, splitPos.y);
        if (spots == null) {
            return this.abortThisSplit(
                "no safe ground around the kill point " + InfernoSkipTrajectoryEvaluator.formatPointXZ(killPoint)
            );
        }
        double standDist = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(spots.standSpot(), spots.killPoint()), 2);
        this.logSkip(
            "plan at " + this.splitTag()
                + ": kill point " + InfernoSkipTrajectoryEvaluator.formatPointXZ(spots.killPoint())
                + InfernoSkipTrajectoryEvaluator.formatMovedNote(killPoint, spots.killPoint())
                + ", stand spot " + InfernoSkipTrajectoryEvaluator.formatPointXZ(spots.standSpot())
                + ", " + standDist + " from it"
        );
        enabled = true;
        return new VecHolder(killPoint, splitPos.y, spots.killPoint(), spots.standSpot());
    }

    private boolean relocateOffBurningGround(VecHolder holder) {
        SkipSpots spots = InfernoSkipTrajectoryEvaluator.findSafeKillAndStandSpots(holder.getVec(), holder.getDistance());
        if (spots == null) {
            return this.giveUp("the ground around the kill point burns");
        }
        holder.setVecPrimary(spots.killPoint());
        holder.setVecSecondary(spots.standSpot());
        this.logSkip(
            "moved off burning ground at " + this.splitTag()
                + ": kill point " + InfernoSkipTrajectoryEvaluator.formatPointXZ(spots.killPoint())
                + InfernoSkipTrajectoryEvaluator.formatMovedNote(holder.getVec(), spots.killPoint())
                + ", stand spot " + InfernoSkipTrajectoryEvaluator.formatPointXZ(spots.standSpot())
        );
        return true;
    }

    private void trackMovingDemons(VecHolder holder) {
        if (holder.isEnabledPrimary()) {
            return;
        }
        Vec3 liveTarget = InfernoSkipTrajectoryEvaluator.resolveKillTargetPoint(kind -> {
            LivingEntity demon = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(kind);
            return demon != null ? demon.position() : null;
        });
        if (liveTarget == null) {
            return;
        }
        holder.setEnabledPrimary(InfernoSkipTrajectoryEvaluator.areRequiredDemonsUnmounted());
        if (!holder.isEnabledPrimary() && WorldUtils.horizontalDistance(liveTarget, holder.getVec()) < 0.5) {
            return;
        }
        holder.setVec(liveTarget);
        SkipSpots spots = InfernoSkipTrajectoryEvaluator.findSafeKillAndStandSpots(liveTarget, holder.getDistance());
        if (spots == null) {
            return;
        }
        holder.setVecPrimary(spots.killPoint());
        holder.setVecSecondary(spots.standSpot());
        String action = holder.isEnabledPrimary() ? "locked the kill point at the dismount" : "following the demons";
        this.logSkip(
            action + " at " + this.splitTag()
                + ": kill point " + InfernoSkipTrajectoryEvaluator.formatPointXZ(spots.killPoint())
                + InfernoSkipTrajectoryEvaluator.formatMovedNote(liveTarget, spots.killPoint())
                + ", stand spot " + InfernoSkipTrajectoryEvaluator.formatPointXZ(spots.standSpot())
                + ", " + InfernoSkipTrajectoryEvaluator.formatDemonDistances(spots.killPoint())
        );
    }

    private boolean stepGrapplePhase(VecHolder holder) {
        Blaze hooked = holder.getBlazePrimary();
        if (hooked != null) {
            if (this.checkHookedBlazeArrival(holder, hooked)) {
                return false;
            }
        }
        if (InfernoBossController.INSTANCE.getTimestampAlt() > 50L) {
            String reason = holder.getItemSet().isEmpty()
                ? "no throw by S+50, " + InfernoSkipTrajectoryEvaluator.findEligibleBlazes(this, holder).size()
                    + " Smoldering Blazes above " + NebulaRuntime.computeText(1000000.0) + " HP in reach"
                : "no blaze came in by S+50";
            return this.giveUp(reason);
        }
        return this.aimAndThrowGrapple(holder);
    }

    private boolean checkHookedBlazeArrival(VecHolder holder, Blaze hooked) {
        mOODYGRAPPLESHOT.hasBlaze(null);
        boolean dead = MobHeadTextureUtil.matchesEntityPrimaryAlt(hooked);
        long elapsed = InfernoBossController.INSTANCE.getTimestamp() - holder.getTimestamp();
        if (!dead && elapsed >= 30L && InfernoSkipTrajectoryEvaluator.distancePlayerToBlaze(hooked) <= 4.0) {
            holder.setEntityAim(new EntityAim(hooked, function));
            mOODYGRAPPLESHOT.resetStatePrimary();
            double dist = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(hooked.position(), holder.getVecPrimary()), 2);
            this.logSkip("the blaze #" + hooked.getId() + " came in at " + this.splitTag() + ", " + dist + " from the kill point");
            return true;
        }
        if (!dead && mOODYGRAPPLESHOT.getBlazePrimary() == hooked) {
            return true;
        }
        String status = dead
            ? "dead"
            : NebulaRuntime.computeDistance(InfernoSkipTrajectoryEvaluator.distancePlayerToBlaze(hooked), 1) + " away";
        this.logSkip("missed at " + this.splitTag() + ", the blaze is " + status + " " + elapsed + "t after the throw");
        holder.setBlazePrimary(null);
        mOODYGRAPPLESHOT.resetStatePrimary();
        return false;
    }

    private boolean aimAndThrowGrapple(VecHolder holder) {
        Blaze current = holder.getBlaze();
        if (current == null || !InfernoSkipTrajectoryEvaluator.isEligibleBlaze(this, holder, current)) {
            current = InfernoSkipTrajectoryEvaluator.selectBestBlaze(
                InfernoSkipTrajectoryEvaluator.findEligibleBlazes(this, holder)
            );
        }
        holder.setBlaze(current);
        boolean busy = mOODYGRAPPLESHOT.hasBlaze(current);
        Blaze thrownAt = mOODYGRAPPLESHOT.getBlaze();
        if (thrownAt == null) {
            return busy;
        }
        holder.getItemSet().add(thrownAt);
        holder.setBlaze(null);
        holder.setBlazePrimary(thrownAt);
        holder.setTimestamp(InfernoBossController.INSTANCE.getTimestamp());
        double dist = NebulaRuntime.computeDistance(InfernoSkipTrajectoryEvaluator.distancePlayerToBlaze(thrownAt), 1);
        Double hp = InfernoSkipTrajectoryEvaluator.parseBlazeHp(thrownAt);
        String hpText = hp != null ? NebulaRuntime.computeText(hp) : null;
        this.logSkip("threw at " + this.splitTag() + " at Smoldering Blaze #" + thrownAt.getId() + " " + dist + " away with " + hpText + " HP");
        return false;
    }

    private boolean stepIceSprayPhase(VecHolder holder, Blaze blaze, EntityAim aim) {
        if (holder.getTimestampSecondary() >= 0L) {
            return this.verifyIceSprayFreeze(holder, blaze);
        }
        if (MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze)) {
            return this.giveUp("the grabbed blaze died before the spray");
        }
        if (slayerinfernoskip.getActiveSlot() == null && !this.tryEquipIceSprayWand(holder, blaze)) {
            return false;
        }
        if (InfernoBossController.INSTANCE.getTimestamp() - holder.getTimestampPrimary() > 20L) {
            return this.giveUp("no spray within 20t of taking the wand");
        }
        return this.aimAndUseIceSprayWand(holder, blaze, aim);
    }

    private boolean tryEquipIceSprayWand(VecHolder holder, Blaze blaze) {
        double speed = new Vec3(blaze.getX() - blaze.xo, 0.0, blaze.getZ() - blaze.zo).length();
        holder.setCount(speed < 0.03 ? holder.getCount() + 1 : 0);
        if (InfernoSkipTrajectoryEvaluator.distancePlayerToBlaze(blaze) > 4.0
            || !InfernoSkipTrajectoryEvaluator.hasLineOfSightToBlaze(blaze)
            || InfernoRagnarockHandler.INSTANCE.isSlayerInferno()
            || !slayerinfernoskip.canAcquireSlot()) {
            return false;
        }
        boolean settled = WorldUtils.horizontalDistance(blaze.position(), holder.getVecPrimary()) <= 0.6 || holder.getCount() >= 5;
        if (!settled && InfernoBossController.INSTANCE.getTimestampAlt() < 90L) {
            return false;
        }
        Double hp = InfernoSkipTrajectoryEvaluator.parseBlazeHp(blaze);
        if (hp == null) {
            return false;
        }
        if (hp < 600000.0) {
            this.giveUp("the grabbed blaze dropped under " + NebulaRuntime.computeText(600000.0) + " HP before the spray, the spray would kill it");
            return false;
        }
        Integer slot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"ICE_SPRAY_WAND"});
        if (slot == null) {
            this.giveUp("the Ice Spray Wand left the hotbar");
            return false;
        }
        FireVeilController.INSTANCE.stopIfRunning();
        slayerinfernoskip.pushSlot(slot);
        holder.setTimestampPrimary(InfernoBossController.INSTANCE.getTimestamp());
        return true;
    }

    private boolean aimAndUseIceSprayWand(VecHolder holder, Blaze blaze, EntityAim aim) {
        context = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            aim,
            new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
            false,
            4,
            null
        );
        Vec3 playerEye = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
        if (!slayerinfernoskip.isSlotSelected()
            || !HotbarSlotStack.INSTANCE.isState()
            || context == null
            || !context.isStatePrimary()
            || blaze.getBoundingBox().contains(playerEye)) {
            return true;
        }
        if (Objects.equals(PlayerInteractionUtil.useItemDefault(null, 1, null), InteractionResult.FAIL)) {
            return true;
        }
        holder.setTimestampSecondary(InfernoBossController.INSTANCE.getTimestamp());
        slayerinfernoskip.releaseSlot();
        double dist = NebulaRuntime.computeDistance(InfernoSkipTrajectoryEvaluator.distancePlayerToBlaze(blaze), 1);
        int offView = MathKt.roundToInt(InfernoSkipTrajectoryEvaluator.computeViewAngleDiff(blaze));
        double fromKill = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(blaze.position(), holder.getVecPrimary()), 2);
        this.logSkip(
            "sprayed at " + this.splitTag() + ", the blaze #" + blaze.getId() + " " + dist
                + " away, " + offView + " degrees off the view and " + fromKill + " from the kill point"
        );
        return true;
    }

    private boolean verifyIceSprayFreeze(VecHolder holder, Blaze blaze) {
        List<ArmorStand> iceStands = InfernoSkipTrajectoryEvaluator.findFreezeIceStands(holder, blaze);
        if (iceStands.isEmpty()) {
            double timeoutTicks = ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0 + 6.0;
            if ((double) (InfernoBossController.INSTANCE.getTimestamp() - holder.getTimestampSecondary()) > timeoutTicks) {
                return this.giveUp("the spray froze nothing");
            }
            return slayerinfernoskip.isAwaitingRelease();
        }
        for (ArmorStand stand : iceStands) {
            holder.getItemSetPrimary().add(stand.getId());
        }
        holder.setTimestampFallback(InfernoBossController.INSTANCE.getTimestamp());
        double fromKill = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(blaze.position(), holder.getVecPrimary()), 2);
        this.logSkip("froze the blaze #" + blaze.getId() + " at " + this.splitTag() + ", " + fromKill + " from the kill point");
        return slayerinfernoskip.isAwaitingRelease();
    }

    private boolean stepFrozenSplashPhase(VecHolder holder, Blaze blaze) {
        InfernoBossController.QuaziiKind primaryKind = InfernoBossController.INSTANCE.getSecondaryCount();
        String demonName = InfernoSkipTrajectoryEvaluator.formatDemonName(primaryKind);
        if (MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze)) {
            entitySecondary = null;
            enabledPrimary = false;
            if (!holder.isEnabled()) {
                return this.giveUp("the frozen blaze died before " + demonName + " was next to it");
            }
            timestampPrimary = InfernoBossController.INSTANCE.getTimestamp();
            this.logSkip(
                "killed the frozen blaze at " + this.splitTag() + ", " + InfernoSkipTrajectoryEvaluator.formatDemonDistances(blaze.position())
            );
            vecHolder = null;
            return false;
        }
        if (InfernoSkipTrajectoryEvaluator.haveAllIceStandsExpired(holder.getItemSetPrimary())) {
            return this.giveUp("the freeze ended before " + demonName + " was next to it");
        }
        if (slayerinfernoskip.isAwaitingRelease()) {
            return true;
        }
        return this.evaluateFrozenStrikeWindow(holder, blaze, primaryKind, demonName);
    }

    private boolean evaluateFrozenStrikeWindow(
        VecHolder holder,
        Blaze blaze,
        InfernoBossController.QuaziiKind primaryKind,
        String demonName
    ) {
        long now = InfernoBossController.INSTANCE.getTimestamp();
        LivingEntity demon = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(primaryKind);
        boolean dismounted = demon != null && demon.getVehicle() == null;
        boolean inSplashRange = isDemonVulnerableInSplash(demon, dismounted, blaze);

        updateSplashTimers(holder, now, dismounted, inSplashRange);
        if (holder.getTimestampAux() >= 0L && now - holder.getTimestampAux() > 10L) {
            return this.giveUp(demonName + " is off its mount but out of the splash for 10t, fighting the demons normally");
        }
        if (holder.getTimestampNext() >= 0L && now - holder.getTimestampNext() > 20L) {
            return this.giveUp("the strike didn't land in 20t, fighting the demons normally");
        }
        if (inSplashRange && !holder.isEnabled()) {
            String triggerReason = this.resolveSplashTriggerReason(holder, blaze, primaryKind, demonName);
            if (triggerReason != null) {
                holder.setEnabled(true);
                holder.setTimestampNext(now);
                entity = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII);
                entityPrimary = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.TYPHOEUS);
                this.logSkip(
                    "hitting the frozen blaze at " + this.splitTag() + " (" + triggerReason + "), "
                        + InfernoSkipTrajectoryEvaluator.formatDemonDistances(blaze.position())
                );
            }
        }
        entitySecondary = blaze;
        enabledPrimary = inSplashRange && holder.isEnabled();
        return false;
    }

    private static boolean isDemonVulnerableInSplash(LivingEntity demon, boolean dismounted, Blaze blaze) {
        if (!dismounted) {
            return false;
        }
        HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntityPrimary(demon);
        return tag != null
            && !tag.isImmune()
            && InfernoSkipTrajectoryEvaluator.horizontalDistance(demon, blaze) <= 3.7;
    }

    private static void updateSplashTimers(VecHolder holder, long now, boolean dismounted, boolean inSplashRange) {
        if (!inSplashRange) {
            holder.setTimestampExtra(-1L);
        } else if (holder.getTimestampExtra() < 0L) {
            holder.setTimestampExtra(now);
        }
        if (dismounted && !inSplashRange) {
            if (holder.getTimestampAux() < 0L) {
                holder.setTimestampAux(now);
            }
        } else {
            holder.setTimestampAux(-1L);
        }
    }

    private String resolveSplashTriggerReason(
        VecHolder holder,
        Blaze blaze,
        InfernoBossController.QuaziiKind primaryKind,
        String primaryName
    ) {
        if (!InfernoSkipTrajectoryEvaluator.isFirstSplit()) {
            return "only " + primaryName + " can take the splash on this split";
        }
        InfernoBossController.QuaziiKind otherKind = InfernoSkipTrajectoryEvaluator.oppositeKind(primaryKind);
        LivingEntity otherDemon = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(otherKind);
        if (otherDemon != null
            && otherDemon.getVehicle() == null
            && InfernoSkipTrajectoryEvaluator.horizontalDistance(otherDemon, blaze) <= 3.7) {
            return "both demons in range";
        }
        long now = InfernoBossController.INSTANCE.getTimestamp();
        if (now - holder.getTimestampFallback() >= 85L) {
            return "the freeze is ending, only " + primaryName + " in range";
        }
        if (now - holder.getTimestampExtra() >= 6L) {
            return primaryName + " in range for 6t without " + InfernoSkipTrajectoryEvaluator.formatDemonName(otherKind);
        }
        return null;
    }

    private void logPostKillSummaryAndReset() {
        List<Pair<InfernoBossController.QuaziiKind, LivingEntity>> tracked = new ArrayList<>(2);
        tracked.add(TuplesKt.to(InfernoBossController.QuaziiKind.QUAZII, entity));
        tracked.add(TuplesKt.to(InfernoBossController.QuaziiKind.TYPHOEUS, entityPrimary));
        this.logSkip("4 ticks after the kill: " + InfernoSkipTrajectoryEvaluator.formatPostKillStatus(tracked));
        this.updateState();
    }

    public final boolean hasMinimumBlazeHp(Blaze blaze, double minHp) {
        Double hp = InfernoSkipTrajectoryEvaluator.parseBlazeHp(blaze);
        return hp != null && hp >= minHp;
    }

    public static boolean matchesBlazeSlayerInfernoSkipper(
        BlazeSlayerInfernoSkipper skipper,
        Blaze blaze,
        double minHp,
        int mask,
        Object marker
    ) {
        double resolvedMin = (mask & 2) != 0 ? 1000000.0 : minHp;
        return skipper.hasMinimumBlazeHp(blaze, resolvedMin);
    }

    private String splitTag() {
        return "S+" + InfernoBossController.INSTANCE.getTimestampAlt();
    }

    private VecHolder abortThisSplit(String reason) {
        enabled = true;
        this.logSkip("skipping this split at " + this.splitTag() + ", " + reason);
        return null;
    }

    private boolean giveUp(String reason) {
        this.logSkip("gave up at " + this.splitTag() + ", " + reason);
        this.updateState();
        return false;
    }

    private void releaseWandAndRotation() {
        slayerinfernoskip.releaseSlot();
        if (context != null) {
            context.processTarget();
        }
        context = null;
    }

    private void logSkip(String message) {
        NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Skip: " + message);
    }

    public static final double getDistance() {
        return SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue();
    }

    public static final boolean matchesEntity(Entity candidate) {
        return false;
    }
}
