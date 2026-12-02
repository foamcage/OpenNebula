package zip.nebula.client.feature.fishing.mechanics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.time.Clock.System;
import kotlin.time.Instant;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.SeaCreatureCombatManager;
import zip.nebula.client.feature.fishing.mechanics.FishingSpawnModels.PendingCocoon;
import zip.nebula.client.feature.fishing.mechanics.FishingSpawnModels.PendingSpawn;
import zip.nebula.client.feature.fishing.mechanics.FishingSpawnModels.SplitParent;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class FishingSpawnEvaluator {

    public static final String COCOON_SKULL_TEXTURE =
        "eyJ0aW1lc3RhbXAiOjE1ODMxMjMyODkwNTMsInByb2ZpbGVJZCI6IjkxZjA0ZmU5MGYzNjQzYjU4ZjIwZTMzNzVmODZkMzllIiwicHJvZmlsZU5hbWUiOiJTdG9ybVN0b3JteSIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNlYjBlZDhmYzIyNzJiM2QzZDgyMDY3NmQ1MmEzOGU3YjJlOGRhOGM2ODdhMjMzZTBkYWJhYTE2YzBlOTZkZiJ9fX0=";

    private FishingSpawnEvaluator() {}

    public static boolean isCocoonArmorStandNear(Vec3 target, ArmorStand stand) {
        return MobHeadTextureUtil.matchesEntityAlt(stand)
            && Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null), COCOON_SKULL_TEXTURE)
            && Math.abs(stand.getX() - target.x) <= 2.0
            && Math.abs(stand.getY() - target.y) <= 5.0
            && Math.abs(stand.getZ() - target.z) <= 2.0;
    }

    public static void matchUnpositionedCocoons(Map<Integer, PendingSpawn> pendingSpawns, List<PendingCocoon> cocoons) {
        for (PendingCocoon cocoon : cocoons) {
            if (cocoon.getPosition() != null) {
                continue;
            }
            List<ArmorStand> matchedStands = findCocoonStandTriplet(pendingSpawns, cocoon.getTargetPositions());
            if (matchedStands == null) {
                continue;
            }
            double sumX = 0.0;
            double sumY = 0.0;
            double sumZ = 0.0;
            for (ArmorStand stand : matchedStands) {
                sumX += stand.getX();
                sumY += stand.getY();
                sumZ += stand.getZ();
                pendingSpawns.remove(stand.getId());
            }
            cocoon.setPosition(new Vec3(sumX / 3.0, sumY / 3.0, sumZ / 3.0));
            FishingMacroFeature.INSTANCE.setText("Matched cocoon for " + cocoon.getMobName() + " at " + cocoon.getPosition());
        }
    }

    private static List<ArmorStand> findCocoonStandTriplet(Map<Integer, PendingSpawn> pendingSpawns, List<Vec3> targets) {
        for (Vec3 vec : targets) {
            List<ArmorStand> candidates = new ArrayList<>();
            for (PendingSpawn spawn : pendingSpawns.values()) {
                if (spawn.getEntity() instanceof ArmorStand stand && isCocoonArmorStandNear(vec, stand)) {
                    candidates.add(stand);
                }
            }
            if (candidates.size() >= 3) {
                candidates.sort((a, b) -> ComparisonsKt.compareValues(a.position().distanceTo(vec), b.position().distanceTo(vec)));
                return candidates.subList(0, 3);
            }
        }
        return null;
    }

    public static void resolveCocoonRespawns(Map<Integer, PendingSpawn> pendingSpawns, List<PendingCocoon> cocoons) {
        List<PendingCocoon> positioned = new ArrayList<>();
        for (PendingCocoon cocoon : cocoons) {
            if (cocoon.getPosition() != null) {
                positioned.add(cocoon);
            }
        }
        for (PendingCocoon cocoon : positioned) {
            Vec3 pos = cocoon.getPosition();
            List<PendingSpawn> pool = CollectionsKt.toList(pendingSpawns.values());
            PendingSpawn matched = findMatchingCocoonSpawn(pool, pos, cocoon.getMobName());
            if (matched == null) {
                continue;
            }
            pendingSpawns.remove(matched.getEntity().getId());
            cocoons.remove(cocoon);
            if (SeaCreatureCombatManager.INSTANCE.isLivingEntity(matched.getEntity(), "cocoon respawn", cocoon.getMobName())) {
                triggerAttackAfterCocoonRespawn();
            }
        }
    }

    private static PendingSpawn findMatchingCocoonSpawn(List<PendingSpawn> pool, Vec3 pos, String mobName) {
        for (PendingSpawn spawn : pool) {
            LivingEntity entity = spawn.getEntity();
            if (WorldUtils.horizontalDistance(entity.position(), pos) <= 2.0
                && Math.abs(entity.getY() - pos.y) <= 3.0
                && Objects.equals(SeaCreatureNameParser.matchesText(entity), mobName)
                && isValidReelOrCocoonSpawn(spawn, pool, mobName)) {
                return spawn;
            }
        }
        return null;
    }

    private static void triggerAttackAfterCocoonRespawn() {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        boolean normalOrHotspot = macro.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
            || macro.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
        if (normalOrHotspot
            && macro.getMacroState() != FishingMacroFeature.MacroState.ATTACKING
            && macro.getMacroState() != FishingMacroFeature.MacroState.CHANGING_ARMOR) {
            FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
        }
    }

    public static Integer findSplitParentId(PendingSpawn pendingSpawn, Map<Integer, SplitParent> splitParents) {
        if (!(pendingSpawn.getEntity() instanceof AbstractCubeMob cube)
            || pendingSpawn.isFromLocalReel()
            || pendingSpawn.getAttributePackets() < 2) {
            return null;
        }
        for (Map.Entry<Integer, SplitParent> entry : splitParents.entrySet()) {
            if (entry.getValue().computeClass(cube.getClass(), cube.getSize(), pendingSpawn.getPosition(), pendingSpawn.getCreatedAt())) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static void processSplitSpawns(Map<Integer, PendingSpawn> pendingSpawns, Map<Integer, SplitParent> splitParents) {
        List<Pair<PendingSpawn, String>> matchedSplits = new ArrayList<>();
        for (PendingSpawn spawn : pendingSpawns.values()) {
            if (!(spawn.getEntity() instanceof AbstractCubeMob cube) || spawn.isFromLocalReel()) {
                continue;
            }
            Integer parentId = findSplitParentId(spawn, splitParents);
            boolean invisible = SeaCreatureCombatManager.INSTANCE.isLivingEntity(cube);
            String mobName = SeaCreatureNameParser.matchesText(cube);
            boolean valid = SeaCreatureCombatManager.canSeaCreatureCombatManager(
                SeaCreatureCombatManager.INSTANCE, cube, mobName, false, 4, null
            );
            boolean exists = MobHeadTextureUtil.matchesEntityAlt(cube);
            FishingMacroFeature.INSTANCE.setText(
                "split " + cube.getId() + " split=" + (parentId != null) + " parent=" + parentId
                    + " attrs=" + spawn.getAttributePackets() + " exists=" + exists + " invisible=" + invisible + " valid=" + valid
            );
            if (parentId != null && spawn.getAttributePackets() >= 2 && exists && !invisible && valid) {
                matchedSplits.add(TuplesKt.to(spawn, mobName));
            }
        }
        for (Pair<PendingSpawn, String> pair : matchedSplits) {
            PendingSpawn spawn = pair.component1();
            pendingSpawns.remove(spawn.getEntity().getId());
            if (SeaCreatureCombatManager.INSTANCE.isLivingEntity(spawn.getEntity(), "direct split spawn", pair.component2())) {
                transitionIdleFishingToAttack(false);
            }
        }
    }

    public static void processLocalReelSpawns(Map<Integer, PendingSpawn> pendingSpawns) {
        List<PendingSpawn> localReelPool = new ArrayList<>();
        for (PendingSpawn spawn : pendingSpawns.values()) {
            if (spawn.isFromLocalReel()) {
                localReelPool.add(spawn);
            }
        }
        List<Pair<PendingSpawn, String>> validated = new ArrayList<>();
        for (PendingSpawn spawn : localReelPool) {
            String mobName = SeaCreatureNameParser.matchesText(spawn.getEntity());
            if (isValidReelOrCocoonSpawn(spawn, localReelPool, mobName)) {
                validated.add(TuplesKt.to(spawn, mobName));
            }
        }
        for (Pair<PendingSpawn, String> pair : validated) {
            pendingSpawns.remove(pair.component1().getEntity().getId());
        }
        if (validated.isEmpty()) {
            return;
        }
        handleValidatedLocalReelSpawns(validated);
    }

    private static void handleValidatedLocalReelSpawns(List<Pair<PendingSpawn, String>> validated) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        SeaCreatureCombatManager combat = SeaCreatureCombatManager.INSTANCE;
        if (macro.getDontAttackAfterReelingIn()) {
            for (Pair<PendingSpawn, String> pair : validated) {
                combat.isLivingEntity(pair.component1().getEntity(), "tracked after fishing up", pair.component2());
            }
            return;
        }
        int addedCount = 0;
        boolean hasSilverfish = false;
        for (Pair<PendingSpawn, String> pair : validated) {
            LivingEntity entity = pair.component1().getEntity();
            if (entity instanceof Silverfish) {
                hasSilverfish = true;
            }
            if (combat.isLivingEntity(entity, "direct fishing spawn", pair.component2())) {
                combat.recordLivingEntity(entity);
                addedCount++;
            }
        }
        if (addedCount == 0) {
            return;
        }
        applyPostReelStateTransition(macro, combat, hasSilverfish);
    }

    private static void applyPostReelStateTransition(
        FishingMacroFeature macro,
        SeaCreatureCombatManager combat,
        boolean hasSilverfish
    ) {
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
            || macro.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            if (macro.getMacroState() != FishingMacroFeature.MacroState.ATTACKING && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            macro.setLastTriggeredAt(System.INSTANCE.now());
            if (macro.getMacroState() != FishingMacroFeature.MacroState.CHANGING_ARMOR) {
                FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.WAITING_FOR_ENTITY, null, 2, null);
            }
            return;
        }
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.WORM) && hasSilverfish) {
            macro.setCurrentLastTriggeredAt(Instant.Companion.getDISTANT_PAST());
            if (combat.shouldCreatureCombatDirect() && macro.getMacroState() != FishingMacroFeature.MacroState.ATTACKING) {
                FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            }
        }
    }

    public static void processAmbientSpawns(Map<Integer, PendingSpawn> pendingSpawns, Map<Integer, SplitParent> splitParents) {
        for (PendingSpawn spawn : CollectionsKt.toList(pendingSpawns.values())) {
            LivingEntity entity = spawn.getEntity();
            boolean enoughAttrs = SeaCreatureNameParser.canLivingEntity(entity)
                ? spawn.getAttributePackets() > 0
                : spawn.getAttributePackets() >= 2;
            if (spawn.isFromLocalReel()
                || !MobHeadTextureUtil.matchesEntityAlt(entity)
                || findSplitParentId(spawn, splitParents) != null
                || !enoughAttrs) {
                continue;
            }
            String name = SeaCreatureNameParser.matchesText(entity);
            if (name == null) {
                name = HypixelMobTracker.INSTANCE.getMobName(entity);
            }
            if (name == null) {
                continue;
            }
            handleAmbientNamedSpawn(entity, name);
            pendingSpawns.remove(entity.getId());
        }
    }

    private static void handleAmbientNamedSpawn(LivingEntity entity, String name) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        SeaCreatureCombatManager combat = SeaCreatureCombatManager.INSTANCE;
        int forceIdx = ArraysKt.indexOf(macro.getTEXT_ARRAY(), name);
        if (Objects.equals(name, "Vanquisher")
            && entity instanceof WitherBoss
            && !CooldownTimer.hasElapsedWithDefaults(combat.getCooldownTimer(), false, 1, null)
            && SeaCreatureCombatManager.canSeaCreatureCombatManager(combat, entity, name, false, 4, null)
            && combat.isLivingEntity(entity, "Vanquisher spawned", name)) {
            combat.getCooldownTimer().rewindByDuration(KotlinStdlib.durationZero());
            macro.matchesText("Vanquisher", macro.getWardrobeSlotVanquisher().intValue());
            if (!FishingFlarePlacerTask.INSTANCE.isRunning()) {
                transitionIdleFishingToAttack(true);
            }
            return;
        }
        if (entity instanceof Villager
            && MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity) <= 6.0
            && name.endsWith(" Jerry")
            && SeaCreatureCombatManager.canSeaCreatureCombatManager(combat, entity, name, false, 4, null)
            && combat.isLivingEntity(entity, "Jerry spawned", name)) {
            transitionIdleFishingToAttack(true);
            return;
        }
        if (forceIdx != -1
            && ArraysKt.contains(macro.getForceAttackSeaCreatures(), forceIdx)
            && SeaCreatureCombatManager.canSeaCreatureCombatManager(combat, entity, name, false, 4, null)) {
            combat.isLivingEntity(entity, "force attack sea creature", name);
            if (macro.getMacroState() != FishingMacroFeature.MacroState.ATTACKING) {
                FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            }
            return;
        }
        if (Objects.equals(name, "Jawbus Follower")
            && SeaCreatureCombatManager.canSeaCreatureCombatManager(combat, entity, name, false, 4, null)
            && combat.isCreatureCombat()) {
            combat.isLivingEntity(entity, "Jawbus Follower spawned", name);
            combat.recordLivingEntity(entity);
        }
    }

    private static void transitionIdleFishingToAttack(boolean includeWaitingForEntity) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        FishingMacroFeature.MacroState state = macro.getMacroState();
        if (state == FishingMacroFeature.MacroState.POSITION_CENTER
            || state == FishingMacroFeature.MacroState.STARTING
            || state == FishingMacroFeature.MacroState.AWAITING
            || (includeWaitingForEntity && state == FishingMacroFeature.MacroState.WAITING_FOR_ENTITY)) {
            FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
        }
    }

    public static boolean isValidReelOrCocoonSpawn(PendingSpawn pendingSpawn, List<PendingSpawn> pool, String mobName) {
        LivingEntity entity = pendingSpawn.getEntity();
        if (!MobHeadTextureUtil.matchesEntity(entity)) {
            return false;
        }
        double minHp = FishingMacroFeature.INSTANCE.getDontAttackMobsWithLowerHP().doubleValue();
        List<PendingSpawn> readyCompanions = resolveReadyCompanionSpawns(pendingSpawn, pool, minHp);
        if (readyCompanions == null) {
            return false;
        }
        double effectiveHp = computeMaxHpAcross(entity, readyCompanions);
        if (MinecraftAccessor.getPlayer().getY() - entity.getY() > 7.0 || effectiveHp < minHp) {
            return false;
        }
        if (mobName == null && BlackHoleTracker.INSTANCE.hasActiveBlackHoleNear(entity.position(), 5.0)) {
            return false;
        }
        if (SeaCreatureCombatManager.INSTANCE.isLivingEntity(entity) && !isValidInvisibleMagmaSpawn(entity)) {
            return false;
        }
        boolean hasNametagStand = hasPairedNametagStand(pendingSpawn, pool);
        return SeaCreatureCombatManager.INSTANCE.canLivingEntity(entity, mobName, hasNametagStand);
    }

    private static List<PendingSpawn> resolveReadyCompanionSpawns(
        PendingSpawn pendingSpawn,
        List<PendingSpawn> pool,
        double minHp
    ) {
        LivingEntity entity = pendingSpawn.getEntity();
        if (!SeaCreatureNameParser.canLivingEntity(entity)) {
            if (entity instanceof ArmorStand
                || pendingSpawn.getAttributePackets() < 2
                || MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity) > Float.MAX_VALUE) {
                return null;
            }
            return Collections.emptyList();
        }
        if (pendingSpawn.getAttributePackets() == 0) {
            return null;
        }
        List<PendingSpawn> nearbyNonStands = new ArrayList<>();
        List<PendingSpawn> ready = new ArrayList<>();
        for (PendingSpawn p : pool) {
            if (!(p.getEntity() instanceof ArmorStand)
                && MobHeadTextureUtil.resolveDistanceForEntityPrimary(p.getEntity()) < Float.MAX_VALUE
                && WorldUtils.horizontalDistance(p.getPosition(), pendingSpawn.getPosition()) <= 0.1) {
                nearbyNonStands.add(p);
                if (p.getAttributePackets() >= 2) {
                    ready.add(p);
                }
            }
        }
        if (minHp > MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity)) {
            if (ready.isEmpty() || ready.size() < nearbyNonStands.size()) {
                return null;
            }
        }
        return ready;
    }

    private static double computeMaxHpAcross(LivingEntity entity, List<PendingSpawn> readyCompanions) {
        if (readyCompanions.isEmpty()) {
            return MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity);
        }
        Iterator<PendingSpawn> it = readyCompanions.iterator();
        double maxHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(it.next().getEntity());
        while (it.hasNext()) {
            maxHp = Math.max(maxHp, MobHeadTextureUtil.resolveDistanceForEntityPrimary(it.next().getEntity()));
        }
        return maxHp;
    }

    private static boolean hasPairedNametagStand(PendingSpawn pendingSpawn, List<PendingSpawn> pool) {
        LivingEntity entity = pendingSpawn.getEntity();
        for (PendingSpawn p : pool) {
            if (p.getEntity() instanceof ArmorStand stand
                && stand.getId() - 1 == entity.getId()
                && WorldUtils.horizontalDistance(p.getPosition(), pendingSpawn.getPosition()) <= 0.01
                && Math.abs(pendingSpawn.getPosition().y - p.getPosition().y - 1.0) <= 0.01) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidInvisibleMagmaSpawn(LivingEntity entity) {
        return entity instanceof MagmaCube magma
            && magma.isInvisible()
            && !magma.isBaby()
            && MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity) <= 3500.0;
    }
}
