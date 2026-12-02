package zip.nebula.client.feature.combat;

import java.awt.Color;
import java.util.Iterator;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.LookPoint;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class FireVeilAuraHelper {
    private FireVeilAuraHelper() {
    }

    public static boolean tryActivateFireVeilWand() {
        FireVeilController.CombatSettings settings = FireVeilController.entry;
        CombatTarget target = FireVeilController.fB;
        if (settings.isFireVeilOnlyNear() && MinecraftAccessor.getPlayer().distanceTo(target.getTargetEntity()) > 5.0) {
            return false;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(FireVeilController.secondaryCooldownTimer, false, 1, null)) {
            return false;
        }
        Integer wandSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "FIRE_VEIL_WAND" });
        if (wandSlot == null) {
            return false;
        }
        int slot = wandSlot;
        FireVeilController.secondaryCooldownTimer.reset();
        HotbarSlotStack.INSTANCE.processCount(slot, "combat-fireveil", () -> useFireVeilSlot(slot));
        return true;
    }

    public static Unit useFireVeilSlot(int slot) {
        InputController.INSTANCE.rightClick();
        HotbarSlotStack.INSTANCE.processCount(slot, "combat-fireveil");
        FireVeilController.secondaryCooldownTimer.reset();
        return Unit.INSTANCE;
    }

    public static boolean tryActivateAotvTeleport() {
        CombatTarget target = FireVeilController.fB;
        if (target == null) {
            return false;
        }
        LivingEntity entity = target.getTargetEntity();
        if (entity == null) {
            return false;
        }
        double eyeHeight = MinecraftAccessor.getPlayer().getEyeHeight();
        boolean highAboveTarget = entity.position().y - (MobHeadTextureUtil.resolveVecForEntity(entity).y + eyeHeight) > 1.8;
        float distance = MinecraftAccessor.getPlayer().distanceTo(entity);
        if (MinecraftAccessor.getPlayer().isShiftKeyDown()
            || highAboveTarget
            || distance <= 15.0F
            || hasLargePathYawDeviation(entity)
            || !CooldownTimer.hasElapsedWithDefaults(FireVeilController.cooldownTimer, false, 1, null)
            || !MobHeadTextureUtil.matchesEntity(MinecraftAccessor.getPlayer(), entity, 2.0, 64.0, null, 8, null)) {
            return false;
        }
        Integer aotvSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_END", "ASPECT_OF_THE_VOID" });
        if (aotvSlot == null) {
            return false;
        }
        int slot = aotvSlot;
        NebulaChatLogger.logText("Using AOTV right click");
        FireVeilController.cooldownTimer.reset();
        HotbarSlotStack.INSTANCE.processCount(slot, "combat-aotv", () -> useAotvSlot(slot));
        return true;
    }

    public static Unit useAotvSlot(int slot) {
        FireVeilController.active = true;
        InputController.INSTANCE.rightClick();
        HotbarSlotStack.INSTANCE.processCount(slot, "combat-aotv");
        FireVeilController.cooldownTimer.reset();
        return Unit.INSTANCE;
    }

    private static boolean hasLargePathYawDeviation(LivingEntity target) {
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return false;
        }
        PathResult walkRoute = PathfindingEngine.INSTANCE.getWalkRoute();
        if (walkRoute == null) {
            return false;
        }
        Vec3 routePoint = resolveCurrentRoutePoint(walkRoute);
        if (routePoint == null) {
            return false;
        }
        float routeYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, routePoint, null, 2, null).getYaw();
        float targetYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, target.position(), null, 2, null).getYaw();
        return Math.abs(Rotation.COMPANION.resolveFactorAlt(targetYaw - routeYaw)) > 60.0F;
    }

    private static Vec3 resolveCurrentRoutePoint(PathResult walkRoute) {
        LookPoint lookPoint = (LookPoint) CollectionsKt.getOrNull(
            walkRoute.getLookPoints(), PathfindingEngine.INSTANCE.getPathfindingEngine()
        );
        if (lookPoint != null && lookPoint.getX() != null) {
            return lookPoint.getX();
        }
        KeyNode keyNode = (KeyNode) CollectionsKt.getOrNull(
            walkRoute.getKeynodes(), PathfindingEngine.INSTANCE.getPathfindingEngineNow()
        );
        return keyNode != null ? keyNode.createPosition() : null;
    }

    public static boolean matchesHitsArmorStand(LivingEntity target, ClientboundSetEntityDataPacket packet) {
        Sequence<?> stands = MobHeadTextureUtil.resolveSequenceForEntity(target);
        Iterator<?> it = stands.iterator();
        while (it.hasNext()) {
            ArmorStand stand = (ArmorStand) it.next();
            if (stand.getId() != packet.id()) {
                continue;
            }
            Component customName = stand.getCustomName();
            String name = customName != null ? customName.getString() : null;
            if (name != null && name.contains(" Hits")) {
                return true;
            }
        }
        return false;
    }

    public static void recordHitHealthCheck(FireVeilController controller) {
        CombatTarget target = FireVeilController.fB;
        if (target == null) {
            return;
        }
        LivingEntity entity = target.getTargetEntity();
        if (entity == null || MobHeadTextureUtil.matchesEntityPrimaryAlt(entity)) {
            return;
        }
        float currentHealth = entity.getHealth();
        Float trackedHealth = FireVeilController.factor;
        if (trackedHealth != null && Intrinsics.areEqual(currentHealth, trackedHealth)) {
            if (FireVeilController.secondaryCount == 0) {
                FireVeilController.altCooldownTimer.reset();
            }
            FireVeilController.secondaryCount++;
            return;
        }
        controller.resetHealthTracking(currentHealth);
    }

    public static void pollHealthChange(FireVeilController controller) {
        CombatTarget target = FireVeilController.fB;
        if (target == null) {
            return;
        }
        LivingEntity entity = target.getTargetEntity();
        if (entity == null || !entity.isAlive()) {
            return;
        }
        float currentHealth = entity.getHealth();
        Float trackedHealth = FireVeilController.factor;
        if (trackedHealth == null || !Intrinsics.areEqual(currentHealth, trackedHealth)) {
            controller.resetHealthTracking(currentHealth);
        }
    }

    public static void checkStalledHealthCallback(FireVeilController.CombatSettings settings) {
        if (FireVeilController.secondaryActive || FireVeilController.secondaryCount < 3) {
            return;
        }
        Runnable callback = settings.getOnHealthUnchangedCallback();
        if (callback == null) {
            return;
        }
        if (FireVeilController.secondaryCount >= 25
            || CooldownTimer.hasElapsedWithDefaults(FireVeilController.altCooldownTimer, false, 1, null)) {
            FireVeilController.secondaryActive = true;
            callback.run();
        }
    }

    public static FireVeilController.CombatSettings mergeBlacklistedAreas(FireVeilController.CombatSettings settings) {
        if (settings.getBlacklistedAreas().isEmpty()) {
            return settings;
        }
        PathfindingEngine.Settings pathSettings = settings.getPathfindingSettings();
        PathfindingEngine.Settings mergedPathSettings = PathfindingEngine.Settings.copyWithDefaults(
            pathSettings,
            null, null, null, 0.0, null, null, 0.0, false, 0L,
            null, null, null, null, null, null,
            CollectionsKt.plus(pathSettings.getBlacklistedAreas(), settings.getBlacklistedAreas()),
            false, 98303, null
        );
        return FireVeilController.CombatSettings.copyWithDefaults(
            settings,
            null, false, false, false, false, false, false,
            null, mergedPathSettings,
            null, null, null, null, null, null, null, null,
            130815, null
        );
    }

    public static void renderDebugOverlays(Render3DEvent event) {
        FireVeilController.CombatSettings current = FireVeilController.entry;
        if (current != null) {
            CombatStrategy weapon = current.getWeapon();
            if (weapon != null) {
                weapon.renderDebugOverlay(event);
            }
        }
        Sequence<?> jumpStands = SequencesKt.filter(
            MobHeadTextureUtil.getSequence(),
            (Function1) entity -> entity instanceof ArmorStand stand && JumpTrajectorySimulator.INSTANCE.hasArmorStand(stand)
        );
        for (Object item : KotlinResultUtils.iterable(jumpStands)) {
            Entity stand = (Entity) item;
            WorldRender3D.INSTANCE.handleRenderDEvent(
                event,
                WorldUtils.cubeAround(stand.getEyePosition(event.getTickDelta()), 0.25),
                ColorUtil.withAlpha(Color.YELLOW, 60),
                ColorUtil.withAlpha(Color.YELLOW, 120),
                1.0,
                false,
                false
            );
        }
    }
}
