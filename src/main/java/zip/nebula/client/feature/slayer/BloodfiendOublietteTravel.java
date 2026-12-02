package zip.nebula.client.feature.slayer;

import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class BloodfiendOublietteTravel implements MacroTravelTask {
    public static final AABB bounds = new AABB(201.0, 80.0, 108.0, 234.0, 85.0, 133.0);
    public static final BlockPos blockPos = new BlockPos(233, 82, 120);
    public static final VecPathTarget altEntry = SpatialTargetFactory.fromVec3(new Vec3(230.5, 92.0, 116.5));
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public final Function0 callback;
    public final RiftReturnAction riftReturnEnded;
    public final MeleeCombatStrategy jump;
    public final FireVeilController.CombatSettings entry;
    public final PathfindingEngine.Settings secondaryEntry;
    public final CooldownTimer cooldownTimer;
    public Function0 secondaryCallback;
    public Function1 handler;

    public BloodfiendOublietteTravel(Function0 areaReadyCallback) {
        this.callback = areaReadyCallback;
        this.riftReturnEnded = new RiftReturnAction(
            RiftWarpDestination.THE_PRINCE,
            "Stillgore Ch\u00e2teau mainland",
            this.callback
        );
        this.jump = new MeleeCombatStrategy(
            new MeleeCombatStrategy.MeleeWeaponSettings(
                2.0,
                BloodfiendOublietteTravel::isDisabledSecondary,
                BloodfiendOublietteTravel::isDisabled
            )
        );
        this.entry = createCombatSettings(this.jump);
        WalkSettings exitWalk = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2031, null);
        this.secondaryEntry = new PathfindingEngine.Settings(
            str -> BloodfiendOublietteTravel.resolveBloodfiendOubliette(this, (String) str),
            1.0,
            exitWalk,
            false
        );
        CooldownTimer timer = new CooldownTimer(TIMEOUT_DURATION);
        timer.rewindByDuration(KotlinStdlib.durationZero());
        this.cooldownTimer = timer;
    }

    private FireVeilController.CombatSettings createCombatSettings(CombatStrategy strategy) {
        WalkSettings combatWalk = new WalkSettings(
            null,
            false,
            PathfindingEngine.SneakPolicy.NEVER,
            false,
            false,
            false,
            null,
            null,
            false,
            0.0,
            null,
            2027,
            null
        );
        PathfindingEngine.Settings combatPathSettings = new PathfindingEngine.Settings(
            null,
            str -> BloodfiendOublietteTravel.resolveBloodfiendOublietteSecondary(this, (String) str),
            null,
            0.0,
            null,
            null,
            0.0,
            false,
            0L,
            combatWalk,
            null,
            null,
            null,
            null,
            null,
            null,
            false,
            65021,
            null
        );
        return new FireVeilController.CombatSettings(
            strategy,
            combatPathSettings,
            () -> BloodfiendOublietteTravel.updateBloodfiendOublietteSecondary(this)
        );
    }

    public static Unit resolveBloodfiendOubliette(BloodfiendOublietteTravel travel, String reason) {
        travel.updateOublietteTravel();
        return Unit.INSTANCE;
    }

    public static Unit resolveBloodfiendOublietteSecondary(BloodfiendOublietteTravel travel, String reason) {
        travel.updateOublietteTravel();
        return Unit.INSTANCE;
    }

    public static void updateBloodfiendOubliette(BloodfiendOublietteTravel travel) {
        travel.completeSuccess();
    }

    public static void updateBloodfiendOubliette(BloodfiendOublietteTravel travel, String error) {
        travel.failWithError(error);
    }

    public static void updateBloodfiendOublietteSecondary(BloodfiendOublietteTravel travel) {
        travel.updateOublietteTravel();
    }

    public static boolean isDisabled() {
        return false;
    }

    public static boolean isDisabledSecondary() {
        return false;
    }

    public final void updateCooldownTimer() {
        this.cooldownTimer.reset();
    }

    @Override
    public void start(Function0 onComplete, Function1 onError) {
        this.updateOublietteTravel();
        this.riftReturnEnded.cancel();
        ClientEventBus.processPayload(this);
        this.secondaryCallback = onComplete;
        this.handler = onError;
        ClientEventBus.processPayloadPrimary(this);
        this.tickTravel();
    }

    @Override
    public void cancel() {
        this.secondaryCallback = null;
        this.handler = null;
        this.cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        ClientEventBus.processPayload(this);
        this.riftReturnEnded.cancel();
        this.updateOublietteTravel();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        this.tickTravel();
    }

    private void tickTravel() {
        if (this.secondaryCallback == null || this.handler == null) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null || !SkyBlockProfileTracker.INSTANCE.isAltActive()) {
            return;
        }

        boolean inRift = SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
        boolean inOubliette = Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Oubliette");
        if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
            if (!inRift) {
                this.cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
                this.startRiftReturn();
                return;
            }
            if (!inOubliette) {
                this.updateOublietteTravel();
                return;
            }
            this.cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        }

        if (inRift && inOubliette) {
            handleOublietteEscape(player, level);
            return;
        }
        if ((Boolean) this.callback.invoke()) {
            this.completeSuccess();
        } else {
            this.startRiftReturn();
        }
    }

    private void handleOublietteEscape(LocalPlayer player, ClientLevel level) {
        if (MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null) {
            this.updateOublietteTravel();
            return;
        }
        if (!PathfindingMapCache.INSTANCE.isActive()) {
            return;
        }

        Zombie targetZombie = findOublietteZombie(player, level);
        if (targetZombie != null) {
            engageOublietteZombie(targetZombie);
            return;
        }

        FireVeilController.INSTANCE.stopIfRunning();
        HotbarSlotStack.INSTANCE.applyText("slayer-bloodfiend-travel");
        if (level.isLoaded(blockPos) && level.getBlockState(blockPos).isAir()) {
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, altEntry, null, this.secondaryEntry, null, 10, null);
        } else {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    private Zombie findOublietteZombie(LocalPlayer player, ClientLevel level) {
        CombatTarget currentTarget = FireVeilController.INSTANCE.getFB();
        LivingEntity entity = currentTarget != null ? currentTarget.getTargetEntity() : null;
        if (entity instanceof Zombie currentZombie && FireVeilController.INSTANCE.isRunning() && canHandleZombie(currentZombie)) {
            return currentZombie;
        }

        Zombie closest = null;
        double closestDistSq = Double.POSITIVE_INFINITY;
        for (Zombie candidate : level.getEntitiesOfClass(Zombie.class, bounds)) {
            if (!canHandleZombie(candidate)) {
                continue;
            }
            double distSq = player.distanceToSqr(candidate);
            if (distSq < closestDistSq) {
                closest = candidate;
                closestDistSq = distSq;
            }
        }
        return closest;
    }

    private void engageOublietteZombie(Zombie target) {
        int weaponSlot = SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
        if (weaponSlot < 0 || weaponSlot >= 9) {
            this.failWithError("The Slayer mob weapon slot is not configured");
            return;
        }
        if (!HotbarSlotStack.INSTANCE.isCount(weaponSlot, "slayer-bloodfiend-travel")) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, weaponSlot, "slayer-bloodfiend-travel", null, 4, null);
        }
        FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(target), this.entry);
    }

    private void updateOublietteTravel() {
        FireVeilController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        HotbarSlotStack.INSTANCE.applyText("slayer-bloodfiend-travel");
    }

    private boolean canHandleZombie(Zombie zombie) {
        return zombie.isAlive() && !zombie.isRemoved() && !zombie.isInvisible();
    }

    private void startRiftReturn() {
        ClientEventBus.processPayload(this);
        this.updateOublietteTravel();
        this.riftReturnEnded.start(
            () -> {
                BloodfiendOublietteTravel.updateBloodfiendOubliette(this);
                return Unit.INSTANCE;
            },
            error -> {
                BloodfiendOublietteTravel.updateBloodfiendOubliette(this, (String) error);
                return Unit.INSTANCE;
            }
        );
    }

    private void completeSuccess() {
        Function0 completion = this.secondaryCallback;
        if (completion != null) {
            this.cancel();
            completion.invoke();
        }
    }

    private void failWithError(String error) {
        Function1 errorHandler = this.handler;
        if (errorHandler != null) {
            this.cancel();
            errorHandler.invoke(error);
        }
    }
}
