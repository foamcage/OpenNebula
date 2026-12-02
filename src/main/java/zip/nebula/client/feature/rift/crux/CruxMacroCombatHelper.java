package zip.nebula.client.feature.rift.crux;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.TimeMark;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.CruxMacroFeature;
import zip.nebula.client.feature.rift.CruxTalismanParser;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

public final class CruxMacroCombatHelper {

    private CruxMacroCombatHelper() {
    }

    public static void onFightHit() {
        if (CruxMacroFeature.component != null) {
            CruxMacroFeature.component.recordHit();
        }
        CruxMacroFeature.currentCounter = 0;
    }

    public static void onFightTargetEnded() {
        if (CruxMacroFeature.component != null) {
            finishFight(CruxMacroFeature.INSTANCE, CruxMacroFeature.component);
        }
    }

    public static void clearVampireRetaliation(CruxMacroFeature feature, String message) {
        NebulaChatLogger.logText(feature.getMacroName(), message);
        CruxMacroFeature.livingEntity = null;
        CruxMacroFeature.lastMarkedAt = null;
        FireVeilController.INSTANCE.stopIfRunning();
    }

    public static Set<RiftCruxMobType> resolveSelectedMobs(CruxMacroFeature feature) {
        List<RiftCruxMobType> selected = new ArrayList<>();
        for (Object item : ArraysKt.asList(feature.getMobSelection())) {
            int idx = ((Number) item).intValue();
            RiftCruxMobType mobType = (RiftCruxMobType) CollectionsKt.getOrNull(RiftCruxMobType.getEntries(), idx);
            if (mobType != null) {
                selected.add(mobType);
            }
        }
        return CollectionsKt.toSet(selected);
    }

    public static boolean tickVampireRetaliation(CruxMacroFeature feature) {
        LivingEntity attacker = CruxMacroFeature.livingEntity;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (attacker == null || player == null) {
            return false;
        }
        TimeMark markedAt = CruxMacroFeature.lastMarkedAt;
        boolean timedOut = markedAt != null
            && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(markedAt), CruxMacroFeature.PRIMARY_LAST_TIMESTAMP) > 0;
        boolean validVampire = attacker.isAlive() && MobHeadTextureUtil.matchesEntityAlt(attacker);
        if (!validVampire || (double) attacker.distanceTo(player) > 8.0 || timedOut) {
            String message = validVampire
                ? "Leaving the vampire that attacked, it got away"
                : "Killed the vampire that attacked";
            clearVampireRetaliation(feature, message);
            return false;
        }
        if (CruxMacroFeature.activeCounter <= 0) {
            clearVampireRetaliation(feature, "Hit the vampire back, carrying on");
            return false;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, CruxMacroFeature.counter, "crux-macro", null, 4, null);
        if (player.getInventory().getSelectedSlot() != CruxMacroFeature.counter) {
            return true;
        }
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(attacker);
        RotationSettings rotationSettings = new RotationSettings(feature.getRotationSpeed().doubleValue(), true);
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null)
        );
        FireVeilController.INSTANCE.updateFB(
            combatTarget,
            new FireVeilController.CombatSettings(
                CruxMacroFeature.combatHelper,
                rotationSettings,
                pathSettings,
                collectAvoidanceRegions(feature),
                () -> CruxMacroFeature.activeCounter--,
                () -> clearVampireRetaliation(feature, "Can't get to the vampire that attacked, leaving it"),
                () -> clearVampireRetaliation(feature, "No path to the vampire that attacked, leaving it")
            )
        );
        return true;
    }

    public static void startFight(CruxMacroFeature feature, CruxMobCandidate candidate) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        FireVeilController.INSTANCE.stopIfRunning();
        CruxMobBehavior activeBehavior = CruxMobBehavior.REGISTRY.forCruxType(candidate.getCruxType());
        for (Object item : CruxMobBehavior.REGISTRY.getALL_BEHAVIORS()) {
            CruxMobBehavior behavior = (CruxMobBehavior) item;
            if (behavior != activeBehavior) {
                behavior.resetBehavior();
            }
        }
        CruxMacroFeature.component = new CruxBehaviorContext(candidate);
        CruxMacroFeature.currentCounter = 0;
        CruxMacroFeature.active = false;
        CruxMacroFeature.primaryCounter = 5;
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Fighting " + candidate.getCruxType().getLabel() + " at " + candidate.getEntity().blockPosition()
        );
        feature.handleMacroState(CruxMacroFeature.MacroState.FIGHT);
    }

    public static void finishFight(CruxMacroFeature feature, CruxBehaviorContext ctx) {
        if (CruxMacroFeature.component != ctx) {
            return;
        }
        CruxMacroFeature.component = null;
        FireVeilController.INSTANCE.stopIfRunning();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        TimeMark lastHit = ctx.getLastHitMark();
        boolean recentHit = lastHit != null
            && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(lastHit), CruxMacroFeature.LAST_TIMESTAMP) < 0;
        if (!recentHit || player.position().distanceTo(ctx.getLastKnownPos()) > 16.0) {
            NebulaChatLogger.logText(
                feature.getMacroName(),
                "Lost " + ctx.getCruxType().getLabel() + " at " + ctx.getLastKnownPos()
            );
            feature.handleMacroState(CruxMacroFeature.MacroState.HUNT);
            return;
        }
        CruxMacroFeature.kills.applyDistance(1.0);
        CruxMacroFeature.primaryActive = false;
        CruxMobBehavior.REGISTRY.forCruxType(ctx.getCruxType()).onUpdateContext(ctx);
        CruxMacroFeature.nextCounter = 20;
        if (!CruxMacroStateHelper.wouldDropTriggerUpgrade(feature, ctx.getCruxType())) {
            feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
            return;
        }
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Waiting for the " + ctx.getCruxType().getLabel() + "'s drop, it might be the last crux the talisman upgrade needs"
        );
        CruxMacroFeature.activeCruxMob = ctx.getCruxType();
        CruxMacroFeature.targetCounter = CruxTalismanParser.INSTANCE.resolveRiftCruxMobType(ctx.getCruxType());
        CruxMacroFeature.currentLastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        feature.handleMacroState(CruxMacroFeature.MacroState.LOOT);
    }

    public static void leaveTarget(CruxMacroFeature feature, CruxBehaviorContext ctx) {
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Leaving the " + ctx.getCruxType().getLabel() + " at " + ctx.getTargetEntity().blockPosition() + " alone for now"
        );
        CruxMacroFeature.component = null;
        FireVeilController.INSTANCE.stopIfRunning();
        feature.handleMacroState(CruxMacroFeature.MacroState.HUNT);
    }

    public static void skipTarget(CruxMacroFeature feature, CruxBehaviorContext ctx, String reason) {
        if (CruxMacroFeature.component != ctx) {
            return;
        }
        NebulaChatLogger.logText(feature.getMacroName(), "Skipping " + ctx.getCruxType().getLabel() + ": " + reason);
        CruxMacroFeature.lookupCache.put(ctx.getTargetEntity(), Unit.INSTANCE);
        CruxMacroFeature.component = null;
        FireVeilController.INSTANCE.stopIfRunning();
        CruxMobBehavior.REGISTRY.forCruxType(ctx.getCruxType()).resetBehavior();
        feature.handleMacroState(CruxMacroFeature.MacroState.HUNT);
    }

    public static void onPacketPost(CruxMacroFeature feature, PacketProcessEvent.Post post) {
        Packet<?> packet = post.getPacket();
        if (packet instanceof ClientboundHurtAnimationPacket hurtPacket) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null && hurtPacket.id() == player.getId()) {
                feature.updateCruxMacroNow();
            }
        }
        for (Object item : CruxMobBehavior.REGISTRY.getALL_BEHAVIORS()) {
            ((CruxMobBehavior) item).onPacketReceived(packet);
        }
    }

    public static void onBlockChanged(BlockUpdateEvent.Changed changed) {
        for (Object item : CruxMobBehavior.REGISTRY.getALL_BEHAVIORS()) {
            ((CruxMobBehavior) item).onBlockChanged(changed);
        }
    }

    public static void onPreKeybinds() {
        CruxBehaviorContext ctx = CruxMacroFeature.component;
        if (ctx != null && CruxMacroFeature.macroState == CruxMacroFeature.MacroState.FIGHT) {
            CruxMobBehavior.REGISTRY.forCruxType(ctx.getCruxType()).onRenderOverlay(ctx);
        }
    }

    public static boolean isCandidateReachable(CruxMobCandidate candidate) {
        if (candidate.getCruxType() == RiftCruxMobType.PUFF) {
            return hasPuffLineOfSight(candidate);
        }
        Function loader = entity -> canMeleeReach((LivingEntity) entity);
        return (Boolean) CruxMacroFeature.primaryLookupCache.get(candidate.getEntity(), loader);
    }

    public static boolean hasPuffLineOfSight(CruxMobCandidate candidate) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        Vec3 eyePos = player.getEyePosition();
        if (eyePos == null) {
            return false;
        }
        AABB box = candidate.getEntity().getBoundingBox();
        Vec3 center = box.getCenter();
        Vec3[] checkPoints = new Vec3[] {
            center,
            new Vec3(center.x, box.maxY - 0.1, center.z),
            candidate.getNametagStand().getBoundingBox().getCenter()
        };
        for (Vec3 point : checkPoints) {
            boolean unobstructed = RaycastUtil.INSTANCE.isMiss(
                RaycastUtil.raycastBlockDefault(
                    RaycastUtil.INSTANCE,
                    eyePos,
                    point,
                    true,
                    false,
                    false,
                    false,
                    CruxTeleportValidator.INSTANCE.getComposeContent(),
                    56,
                    null
                )
            );
            if (unobstructed) {
                return true;
            }
        }
        return false;
    }

    public static Boolean canMeleeReach(LivingEntity entity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        Inventory inventory = player.getInventory();
        if (inventory == null) {
            return false;
        }
        ItemStack stack = inventory.getItem(CruxMacroFeature.counter);
        if (stack == null) {
            return false;
        }
        double reach = SkyBlockItemUtils.resolveEntries(stack);
        MeleeCombatStrategy strategy = CruxMacroFeature.combatHelper;
        return strategy.resolvePosition(
            entity,
            strategy.getNestedState().getOptimalRange(),
            reach,
            CombatTargetExtensions.asCombatTarget(entity)
        ) != null;
    }

    public static List collectNearbyEndermen() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return CollectionsKt.emptyList();
        }
        Vec3 origin = player.position();
        double radius = 48.0;
        AABB bounds = new AABB(
            origin.x - radius - 1.0,
            origin.y - radius - 1.0,
            origin.z - radius - 1.0,
            origin.x + radius + 1.0,
            origin.y + radius + 1.0,
            origin.z + radius + 1.0
        );
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence endermen = SequencesKt.filter(sequence, (Function1) obj -> obj instanceof EnderMan);
        return SequencesKt.toList(
            SequencesKt.filter(endermen, (Function1) entity -> ((Entity) entity).position().distanceTo(origin) < radius)
        );
    }

    public static List collectAvoidanceRegions(CruxMacroFeature feature) {
        List<SpatialRegion> endermanZones = new ArrayList<>();
        for (Object item : collectNearbyEndermen()) {
            EnderMan enderMan = (EnderMan) item;
            endermanZones.add(new SpatialRegion.Sphere(enderMan.position(), 8.0));
        }
        Collection withEndermen = CollectionsKt.plus(CruxMacroFeature.CURRENT_ITEMS, endermanZones);
        List<SpatialRegion> behaviorZones = new ArrayList<>();
        for (Object item : CruxMobBehavior.REGISTRY.getALL_BEHAVIORS()) {
            CollectionsKt.addAll(behaviorZones, ((CruxMobBehavior) item).getAvoidanceZones());
        }
        return CollectionsKt.plus(withEndermen, behaviorZones);
    }

    public static void roamAroundMobAnchor(CruxMacroFeature feature, RiftCruxMobType mobType) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        Vec3 target = findRandomRoamPoint(mobType.getBlockPos());
        if (target == null) {
            return;
        }
        CruxMacroFeature.activeTargetPos = BlockPos.containing(target);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null),
            collectAvoidanceRegions(feature),
            false
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(target),
            null,
            settings,
            null,
            10,
            null
        );
    }

    public static Vec3 findRandomRoamPoint(BlockPos center) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null) {
            return null;
        }
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = Random.Default.nextDouble(0.0, Math.PI * 2.0);
            double dist = Random.Default.nextDouble(6.0, 16.0);
            int x = (int) Math.floor(center.getX() + 0.5 + Math.cos(angle) * dist);
            int z = (int) Math.floor(center.getZ() + 0.5 + Math.sin(angle) * dist);
            Vec3 standPos = findHighestClearStandPos(level, x, z, center.getY());
            if (standPos != null && standPos.distanceTo(player.position()) >= 6.0) {
                return standPos;
            }
        }
        return null;
    }

    private static Vec3 findHighestClearStandPos(ClientLevel level, int x, int z, int baseY) {
        for (int y = baseY + 6; y >= baseY - 6; y--) {
            BlockPos below = new BlockPos(x, y - 1, z);
            VoxelShape shape = level.getBlockState(below).getCollisionShape(level, below);
            if (shape.isEmpty()) {
                continue;
            }
            Vec3 standPos = new Vec3(x + 0.5, below.getY() + shape.max(Axis.Y), z + 0.5);
            if (PathGeometryHelper.INSTANCE.hasStandingClearance(standPos)) {
                return standPos;
            }
        }
        return null;
    }
}
