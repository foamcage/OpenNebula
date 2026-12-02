package zip.nebula.client.feature.combat;

import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FireVeilController extends SubTaskBase {
    public static final FireVeilController INSTANCE = new FireVeilController();
    public static CombatTarget fB;
    public static int count = Integer.MAX_VALUE;
    public static CombatSettings entry;
    public static final CooldownTimer cooldownTimer = new CooldownTimer(
        DurationKt.toDuration(350, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        null
    );
    public static boolean active;
    public static final CooldownTimer secondaryCooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
    public static final CooldownTimer altCooldownTimer = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
    public static Float factor;
    public static int secondaryCount;
    public static boolean secondaryActive;
    public static RotationHandle secondaryEntry;
    public static boolean altActive;
    public static final Runnable task = FireVeilController::updateFireVeil;

    public final int getCount() {
        return count;
    }

    public final void updateAltActive() {
        altActive = true;
    }

    public final CombatTarget getFB() {
        return fB;
    }

    public final CombatSettings getEntry() {
        return entry;
    }

    public final CooldownTimer getCooldownTimer() {
        return cooldownTimer;
    }

    public final boolean isActive() {
        return active && !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null);
    }

    public final void setCount(CombatSettings combatSettings) {
        count = 0;
        FireVeilAuraHelper.recordHitHealthCheck(this);
        Runnable onHitCallback = combatSettings.getOnHitCallback();
        if (onHitCallback != null) {
            onHitCallback.run();
        }
        if (this.isRunning()) {
            FireVeilAuraHelper.checkStalledHealthCallback(combatSettings);
        }
    }

    public void resetHealthTracking(Float healthVal) {
        factor = healthVal;
        secondaryCount = 0;
        secondaryActive = false;
        altCooldownTimer.reset();
    }

    public final void updateSecondaryEntry() {
        if (secondaryEntry != null) {
            secondaryEntry.processTarget();
        }
        secondaryEntry = null;
    }

    public final RotationHandle resolveAltActive(RotationTarget rotationTarget, AimSettings aimSettings, boolean flag) {
        altActive = true;
        if (ActionLockRegistry.INSTANCE.isRotationBlocked()) {
            return new RotationHandle(rotationTarget, aimSettings);
        }
        AimSettings resolvedSettings = aimSettings.getOnFailed() == null
            ? AimSettings.copyWithDefaults(aimSettings, 0.0, false, false, null, task, null, 47, null)
            : aimSettings;
        RotationHandle handle = RotationController.INSTANCE.computeRotationHandle(rotationTarget, resolvedSettings, flag);
        if (handle.isStateSecondary()) {
            secondaryEntry = handle;
        }
        return handle;
    }

    public void updateFB(CombatTarget combatTarget, CombatSettings combatSettings) {
        if (this.isRunning() && Objects.equals(combatTarget, fB)) {
            entry = FireVeilAuraHelper.mergeBlacklistedAreas(combatSettings);
        } else {
            this.executeFireVeilCycle(combatTarget, combatSettings);
        }
    }

    public void executeFireVeilCycle(CombatTarget combatTarget, CombatSettings combatSettings) {
        this.stopTask();
        invokeWithDefaults(this, null, 1, null);
        fB = combatTarget;
        entry = FireVeilAuraHelper.mergeBlacklistedAreas(combatSettings);
        this.setRunning(true);
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.executeFireVeilCycle((CombatTarget) obj, (CombatSettings) obj2);
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        this.setRunning(false);
        this.updateSecondaryEntry();
        if (entry != null && entry.getWeapon() != null) {
            entry.getWeapon().resetStrategy();
        }
        entry = null;
        invokeWithDefaults(this, null, 1, null);
        super.stopTask();
    }

    private void onAimFailedWhileNoWalking() {
        CombatSettings current = entry;
        if (current == null || !this.isRunning() || !current.isNoWalking() || PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        NebulaChatLogger.logText("CombatModule", "Can't aim at the target from here, skipping");
        Runnable failCallback = current.getFailCallback();
        if (failCallback != null) {
            failCallback.run();
        }
        this.stopTask();
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (fB == null || !this.isRunning()) {
            return;
        }
        LivingEntity target = fB.getTargetEntity();
        if (target == null) {
            return;
        }
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundHurtAnimationPacket hurtPacket
            && hurtPacket.id() == target.getId()
            && !MobHeadTextureUtil.matchesEntity(target)) {
            double reach = MinecraftAccessor.getPlayer().entityInteractionRange();
            if (target.getBoundingBox().distanceToSqr(MinecraftAccessor.getPlayer().getEyePosition()) <= reach * reach) {
                this.resetHealthTracking(target.getHealth());
            }
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        if (!(post.getPacket() instanceof ClientboundSetEntityDataPacket dataPacket) || fB == null || !this.isRunning()) {
            return;
        }
        LivingEntity target = fB.getTargetEntity();
        if (target != null && FireVeilAuraHelper.matchesHitsArmorStand(target, dataPacket)) {
            this.resetHealthTracking(target.getHealth());
        }
    }

    @Subscribe
    public final void onPreAlt(PacketProcessEvent.Pre pre) {
        if (pre.getPacket() instanceof ClientboundPlayerPositionPacket && active && this.isRunning()) {
            NebulaChatLogger.logText("Tp with aotv");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            active = false;
        }
    }

    @Subscribe
    public final void onPreExtra(HandleKeybindsEvent.Pre pre) {
        if (!this.isRunning() || ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            return;
        }
        if (entry.getWeapon().tickEngagement(fB, entry)) {
            return;
        }
        if (entry.isUseAotvAbility() && !entry.getWeapon().isEngagementActive() && FireVeilAuraHelper.tryActivateAotvTeleport()) {
            return;
        }
        if (entry.isUseFireVeil()) {
            FireVeilAuraHelper.tryActivateFireVeilWand();
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        if (this.isRunning()) {
            FireVeilAuraHelper.renderDebugOverlays(event);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!this.isRunning()) {
            return;
        }
        String text = receive.getMessage().getString();
        if (!text.contains(":") && text.contains("is currently Hunting this monster")) {
            NebulaChatLogger.logText("CombatModule", "Target is being hunted by another player, skipping");
            if (entry != null && entry.getFailCallback() != null) {
                entry.getFailCallback().run();
            }
            this.stopTask();
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (count < Integer.MAX_VALUE) {
            count++;
        }
        if (!this.isRunning()) {
            return;
        }
        CombatSettings current = entry;
        if (current == null) {
            this.stopTask();
            return;
        }
        if (!fB.getTargetEntity().isAlive()) {
            if (current.getOnKillCallback() != null) {
                current.getOnKillCallback().run();
            }
            this.stopTask();
            return;
        }
        if (JumpTrajectorySimulator.INSTANCE.isTargetEntity(fB.getTargetEntity())) {
            NebulaChatLogger.logText("CombatModule", "Target is falling into the void, skipping");
            if (current.getFailCallback() != null) {
                current.getFailCallback().run();
            }
            this.stopTask();
            return;
        }
        if (current.getOnHealthUnchangedCallback() != null) {
            FireVeilAuraHelper.pollHealthChange(this);
            FireVeilAuraHelper.checkStalledHealthCallback(current);
        }
        if (this.isRunning()
            && !PathfindingEngine.INSTANCE.shouldPathfindingEngineActive()
            && !RotationController.INSTANCE.isStateSecondary()) {
            altActive = false;
            current.getWeapon().beginEngagement(fB, current);
            if (!altActive) {
                this.updateSecondaryEntry();
            }
        }
    }

    public static final void updateFireVeil() {
        INSTANCE.onAimFailedWhileNoWalking();
    }

    public static void invokeWithDefaults(FireVeilController controller, Float healthVal, int mask, Object marker) {
        controller.resetHealthTracking((mask & 1) != 0 ? null : healthVal);
    }

    public static RotationHandle invokeWithDefaults(
        FireVeilController controller,
        RotationTarget target,
        AimSettings settings,
        boolean flag,
        int mask,
        Object marker
    ) {
        return controller.resolveAltActive(target, settings, (mask & 4) == 0 && flag);
    }

    public static final Unit resolveActive(int idx) {
        return FireVeilAuraHelper.useAotvSlot(idx);
    }

    public static final Unit resolveCombatFireveil(int idx) {
        return FireVeilAuraHelper.useFireVeilSlot(idx);
    }

    public static final boolean canHandleEntity(Entity entity) {
        return entity instanceof ArmorStand stand && JumpTrajectorySimulator.INSTANCE.hasArmorStand(stand);
    }

    public record CombatSettings(
        CombatStrategy weapon,
        boolean oneTap,
        boolean useAotvAbility,
        boolean useFireVeil,
        boolean fireVeilOnlyNear,
        boolean noWalking,
        boolean forceSneaking,
        RotationSettings rotationSettings,
        PathfindingEngine.Settings pathfindingSettings,
        List blacklistedAreas,
        Runnable onHitCallback,
        Runnable onKillCallback,
        Runnable failCallback,
        Runnable pathFailCallback,
        Runnable onHealthUnchangedCallback,
        Function0 nextTarget,
        Function0 alsoFought
    ) {
        public CombatSettings(
            CombatStrategy weapon,
            boolean oneTap,
            boolean useAotvAbility,
            boolean useFireVeil,
            boolean fireVeilOnlyNear,
            boolean noWalking,
            boolean forceSneaking,
            RotationSettings rotationSettings,
            PathfindingEngine.Settings pathfindingSettings,
            List blacklistedAreas,
            Runnable onHitCallback,
            Runnable onKillCallback,
            Runnable failCallback,
            Runnable pathFailCallback,
            Runnable onHealthUnchangedCallback,
            Function0 nextTarget,
            Function0 alsoFought,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(
                weapon,
                (mask & 2) == 0 && oneTap,
                (mask & 4) == 0 && useAotvAbility,
                (mask & 8) == 0 && useFireVeil,
                (mask & 16) == 0 && fireVeilOnlyNear,
                (mask & 32) == 0 && noWalking,
                (mask & 64) == 0 && forceSneaking,
                (mask & 128) != 0 ? new RotationSettings(0.0, false, false, null, null, null, null, 127, null) : rotationSettings,
                (mask & 256) != 0
                    ? new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null)
                    : pathfindingSettings,
                (mask & 512) != 0 ? CollectionsKt.emptyList() : blacklistedAreas,
                (mask & 1024) != 0 ? null : onHitCallback,
                (mask & 2048) != 0 ? null : onKillCallback,
                (mask & 4096) != 0 ? null : failCallback,
                (mask & 8192) != 0 ? null : pathFailCallback,
                (mask & 16384) != 0 ? null : onHealthUnchangedCallback,
                (mask & 32768) != 0 ? null : nextTarget,
                (mask & 65536) != 0 ? null : alsoFought
            );
        }

        public static AimSettings invokeWithDefaults(CombatSettings combatSettings, double multiplier, int mask, Object marker) {
            return combatSettings.resolveRotationSettings((mask & 1) != 0 ? 1.0 : multiplier);
        }

        public static CombatSettings copyWithDefaults(
            CombatSettings base,
            CombatStrategy weapon,
            boolean oneTap,
            boolean useAotvAbility,
            boolean useFireVeil,
            boolean fireVeilOnlyNear,
            boolean noWalking,
            boolean forceSneaking,
            RotationSettings rotationSettings,
            PathfindingEngine.Settings pathfindingSettings,
            List blacklistedAreas,
            Runnable onHitCallback,
            Runnable onKillCallback,
            Runnable failCallback,
            Runnable pathFailCallback,
            Runnable onHealthUnchangedCallback,
            Function0 nextTarget,
            Function0 alsoFought,
            int mask,
            Object marker
        ) {
            return base.resolveEntry(
                (mask & 1) != 0 ? base.weapon : weapon,
                (mask & 2) != 0 ? base.oneTap : oneTap,
                (mask & 4) != 0 ? base.useAotvAbility : useAotvAbility,
                (mask & 8) != 0 ? base.useFireVeil : useFireVeil,
                (mask & 16) != 0 ? base.fireVeilOnlyNear : fireVeilOnlyNear,
                (mask & 32) != 0 ? base.noWalking : noWalking,
                (mask & 64) != 0 ? base.forceSneaking : forceSneaking,
                (mask & 128) != 0 ? base.rotationSettings : rotationSettings,
                (mask & 256) != 0 ? base.pathfindingSettings : pathfindingSettings,
                (mask & 512) != 0 ? base.blacklistedAreas : blacklistedAreas,
                (mask & 1024) != 0 ? base.onHitCallback : onHitCallback,
                (mask & 2048) != 0 ? base.onKillCallback : onKillCallback,
                (mask & 4096) != 0 ? base.failCallback : failCallback,
                (mask & 8192) != 0 ? base.pathFailCallback : pathFailCallback,
                (mask & 16384) != 0 ? base.onHealthUnchangedCallback : onHealthUnchangedCallback,
                (mask & 32768) != 0 ? base.nextTarget : nextTarget,
                (mask & 65536) != 0 ? base.alsoFought : alsoFought
            );
        }

        public final CombatSettings resolveEntry(
            CombatStrategy weapon,
            boolean oneTap,
            boolean useAotvAbility,
            boolean useFireVeil,
            boolean fireVeilOnlyNear,
            boolean noWalking,
            boolean forceSneaking,
            RotationSettings rotationSettings,
            PathfindingEngine.Settings pathfindingSettings,
            List blacklistedAreas,
            Runnable onHitCallback,
            Runnable onKillCallback,
            Runnable failCallback,
            Runnable pathFailCallback,
            Runnable onHealthUnchangedCallback,
            Function0 nextTarget,
            Function0 alsoFought
        ) {
            return new CombatSettings(
                weapon, oneTap, useAotvAbility, useFireVeil, fireVeilOnlyNear, noWalking, forceSneaking,
                rotationSettings, pathfindingSettings, blacklistedAreas,
                onHitCallback, onKillCallback, failCallback, pathFailCallback, onHealthUnchangedCallback,
                nextTarget, alsoFought
            );
        }

        public final AimSettings resolveRotationSettings(double multiplier) {
            return new AimSettings(this.rotationSettings.getDurationModifier() * multiplier);
        }

        public final CombatStrategy getWeapon() {
            return this.weapon;
        }

        public final boolean isOneTap() {
            return this.oneTap;
        }

        public final boolean isUseAotvAbility() {
            return this.useAotvAbility;
        }

        public final boolean isUseFireVeil() {
            return this.useFireVeil;
        }

        public final boolean isFireVeilOnlyNear() {
            return this.fireVeilOnlyNear;
        }

        public final boolean isNoWalking() {
            return this.noWalking;
        }

        public final boolean isForceSneaking() {
            return this.forceSneaking;
        }

        public final RotationSettings getRotationSettings() {
            return this.rotationSettings;
        }

        public final PathfindingEngine.Settings getPathfindingSettings() {
            return this.pathfindingSettings;
        }

        public final List getBlacklistedAreas() {
            return this.blacklistedAreas;
        }

        public final Runnable getOnHitCallback() {
            return this.onHitCallback;
        }

        public final Runnable getOnKillCallback() {
            return this.onKillCallback;
        }

        public final Runnable getFailCallback() {
            return this.failCallback;
        }

        public final Runnable getPathFailCallback() {
            return this.pathFailCallback;
        }

        public final Runnable getOnHealthUnchangedCallback() {
            return this.onHealthUnchangedCallback;
        }

        public final Function0 getNextTarget() {
            return this.nextTarget;
        }

        public final Function0 getAlsoFought() {
            return this.alsoFought;
        }

        public CombatSettings(CombatStrategy weapon, boolean noWalking, RotationSettings rotationSettings, List blacklistedAreas, Runnable failCallback) {
            this(weapon, false, false, false, false, noWalking, false, rotationSettings, null, blacklistedAreas, null, null, failCallback, null, null, null, null, 126302, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, List blacklistedAreas, Runnable onHit, Runnable fail, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, rotationSettings, pathSettings, blacklistedAreas, onHit, null, fail, pathFail, null, null, null, 116862, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean noWalking, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, List blacklistedAreas, Runnable onHit, Runnable onKill, Runnable fail, Runnable pathFail) {
            this(weapon, false, false, false, false, noWalking, false, rotationSettings, pathSettings, blacklistedAreas, onHit, onKill, fail, pathFail, null, null, null, 114782, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean noWalking, RotationSettings rotationSettings, List blacklistedAreas, Runnable onKill, Runnable onUnchanged) {
            this(weapon, false, false, false, false, noWalking, false, rotationSettings, null, blacklistedAreas, null, onKill, null, null, onUnchanged, null, null, 111966, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, boolean useAotv, RotationSettings rotationSettings) {
            this(weapon, oneTap, useAotv, false, false, false, false, rotationSettings, null, null, null, null, null, null, null, null, null, 130936, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, Runnable failCallback) {
            this(weapon, false, false, false, false, false, false, rotationSettings, null, null, null, null, failCallback, null, null, null, null, 126846, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean noWalking, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, List blacklistedAreas, Runnable onHit, Runnable fail, Runnable onUnchanged) {
            this(weapon, false, false, false, false, noWalking, false, rotationSettings, pathSettings, blacklistedAreas, onHit, null, fail, null, onUnchanged, null, null, 108638, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, Runnable onKill, Runnable fail, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, rotationSettings, null, null, null, onKill, fail, pathFail, null, null, null, 116606, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean forceSneaking, RotationSettings rotationSettings, Runnable onKill, Runnable fail, Runnable pathFail, Runnable onUnchanged) {
            this(weapon, false, false, false, false, false, forceSneaking, rotationSettings, null, null, null, onKill, fail, pathFail, onUnchanged, null, null, 100158, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, List blacklistedAreas, Runnable onHit, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, rotationSettings, null, blacklistedAreas, onHit, null, null, pathFail, null, null, null, 121214, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, List blacklistedAreas, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, rotationSettings, null, blacklistedAreas, null, null, null, pathFail, null, null, null, 122238, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, Runnable onKill, Runnable fail, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, rotationSettings, pathSettings, null, null, onKill, fail, pathFail, null, null, null, 116350, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean noWalking, Runnable onHit, Runnable onKill) {
            this(weapon, false, false, false, false, noWalking, false, null, null, null, onHit, onKill, null, null, null, null, null, 127966, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, boolean useAotv, boolean useFireVeil, boolean fireVeilOnlyNear, RotationSettings rotationSettings, List blacklistedAreas, Runnable onHit, Runnable onKill, Runnable fail, Runnable pathFail) {
            this(weapon, oneTap, useAotv, useFireVeil, fireVeilOnlyNear, false, false, rotationSettings, null, blacklistedAreas, onHit, onKill, fail, pathFail, null, null, null, 115040, null);
        }

        public CombatSettings(CombatStrategy weapon, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, null, null, null, null, null, null, pathFail, null, null, null, 122878, null);
        }

        public CombatSettings(CombatStrategy weapon, Runnable onKill, Runnable fail, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, null, null, null, null, onKill, fail, pathFail, null, null, null, 116734, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean noWalking, RotationSettings rotationSettings, Runnable fail) {
            this(weapon, false, false, false, false, noWalking, false, rotationSettings, null, null, null, null, fail, null, null, null, null, 126814, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, Runnable fail, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, rotationSettings, null, null, null, null, fail, pathFail, null, null, null, 118654, null);
        }

        public CombatSettings(CombatStrategy weapon, PathfindingEngine.Settings pathSettings, Runnable fail, Runnable pathFail) {
            this(weapon, false, false, false, false, false, false, null, pathSettings, null, null, null, fail, pathFail, null, null, null, 118526, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, boolean useAotv, boolean useFireVeil, boolean fireVeilOnlyNear, boolean forceSneaking, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, List blacklistedAreas, Runnable onHit, Runnable onKill, Runnable fail, Runnable pathFail, Function0 nextTarget, Function0 alsoFought) {
            this(weapon, oneTap, useAotv, useFireVeil, fireVeilOnlyNear, false, forceSneaking, rotationSettings, pathSettings, blacklistedAreas, onHit, onKill, fail, pathFail, null, nextTarget, alsoFought, 16416, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, boolean useAotv, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, List blacklistedAreas, Runnable onHit, Runnable onKill, Runnable fail, Runnable pathFail) {
            this(weapon, oneTap, useAotv, false, false, false, false, rotationSettings, pathSettings, blacklistedAreas, onHit, onKill, fail, pathFail, null, null, null, 114808, null);
        }

        public CombatSettings(CombatStrategy weapon, PathfindingEngine.Settings pathSettings, Runnable fail) {
            this(weapon, false, false, false, false, false, false, null, pathSettings, null, null, null, fail, null, null, null, null, 126718, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean useFireVeil, boolean fireVeilOnlyNear, boolean noWalking, RotationSettings rotationSettings, Runnable fail) {
            this(weapon, false, false, useFireVeil, fireVeilOnlyNear, noWalking, false, rotationSettings, null, null, null, null, fail, null, null, null, null, 126790, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, boolean useFireVeil, boolean noWalking, boolean forceSneaking, RotationSettings rotationSettings, List blacklistedAreas, Runnable onKill, Runnable fail) {
            this(weapon, oneTap, false, useFireVeil, false, noWalking, forceSneaking, rotationSettings, null, blacklistedAreas, null, onKill, fail, null, null, null, null, 124180, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, boolean useFireVeil, boolean forceSneaking, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, List blacklistedAreas, Runnable onKill, Runnable fail) {
            this(weapon, oneTap, false, useFireVeil, false, false, forceSneaking, rotationSettings, pathSettings, blacklistedAreas, null, onKill, fail, null, null, null, null, 123956, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, RotationSettings rotationSettings) {
            this(weapon, oneTap, false, false, false, false, false, rotationSettings, null, null, null, null, null, null, null, null, null, 130940, null);
        }

        public CombatSettings(CombatStrategy weapon, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, List blacklistedAreas) {
            this(weapon, false, false, false, false, false, false, rotationSettings, pathSettings, blacklistedAreas, null, null, null, null, null, null, null, 130174, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean oneTap, boolean useFireVeil, boolean fireVeilOnlyNear, boolean noWalking, RotationSettings rotationSettings) {
            this(weapon, oneTap, false, useFireVeil, fireVeilOnlyNear, noWalking, false, rotationSettings, null, null, null, null, null, null, null, null, null, 130884, null);
        }

        public CombatSettings(CombatStrategy weapon, boolean useFireVeil, boolean fireVeilOnlyNear, boolean noWalking, boolean forceSneaking, RotationSettings rotationSettings, PathfindingEngine.Settings pathSettings, Runnable fail) {
            this(weapon, false, false, useFireVeil, fireVeilOnlyNear, noWalking, forceSneaking, rotationSettings, pathSettings, null, null, null, fail, null, null, null, null, 126470, null);
        }
    }
}
