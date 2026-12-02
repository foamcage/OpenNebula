package zip.nebula.client.feature.slayer.roam;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.healing.HealingItemParser;
import zip.nebula.client.feature.combat.healing.HealingItemType;
import zip.nebula.client.feature.slayer.AbstractSlayerMacro;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.core.HotbarHeal;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class SlayerRoamScanner {
    private static final double MAX_SCAN_DISTANCE_SQR = 65536.0;
    private static final double ROAM_ARRIVAL_DISTANCE = 3.0;
    private static final double PRESET_NEARBY_MOB_DISTANCE = 32.0;

    private SlayerRoamScanner() {
    }

    public static boolean isPriorityMiniOrTargetBoss(AbstractSlayerMacro macro, LivingEntity entity) {
        return entity != null
            && (SlayerMinibossTracker.INSTANCE.getEntriesList().contains(entity) || macro.isTargetBossEntity(entity));
    }

    public static double scoreEntityDistance(AbstractSlayerMacro macro, LivingEntity candidate, List<LivingEntity> allMobs) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 playerPos = player.position();
        Vec3 playerEye = player.getEyePosition();
        Vec3 targetEye = candidate.getEyePosition();
        double dist3d = candidate.position().distanceTo(playerPos);
        double horizDist = WorldUtils.horizontalDistance(candidate.position(), playerPos);
        double dy = Math.abs(candidate.getY() - playerPos.y);
        double score = horizDist + dy * dy * 0.5;

        float yawDelta = Math.abs(
            Rotation.COMPANION.getRotationSecondary()
                .resolveRotationSecondary(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, targetEye, null, 2, null))
                .getYaw()
        );
        score += (double) yawDelta / 6.0;

        double rayLen = playerEye.distanceTo(targetEye) + 0.25;
        boolean occluded = RaycastUtil.raycastCombinedDefault(
            RaycastUtil.INSTANCE,
            playerEye,
            targetEye,
            rayLen,
            rayLen,
            entity -> AbstractSlayerMacro.matchesEntity(candidate, (Entity) entity),
            false,
            false,
            null,
            224,
            null
        ).getType() != HitResult.Type.ENTITY;

        score += computeVisibilityAndRangePenalty(occluded, dist3d);
        if (isPriorityMiniOrTargetBoss(macro, candidate) && dist3d < 30.0) {
            score -= computeMiniBossPriorityBonus();
        }
        if (InfernoVanquisherWatcher.INSTANCE.canHandleLivingEntity(candidate)) {
            score -= 100.0;
        }
        score += Random.Default.nextDouble(-5.0, 5.0);
        return score + macro.scoreSlayerCandidate(candidate, allMobs);
    }

    private static double computeVisibilityAndRangePenalty(boolean occluded, double dist3d) {
        if (occluded) {
            return 30.0 + dist3d * 2.0;
        }
        if (dist3d > 16.0) {
            return 10.0 + (dist3d - 16.0) * 1.5;
        }
        return -((16.0 - dist3d) * 0.5);
    }

    private static double computeMiniBossPriorityBonus() {
        if (SlayerMainFeature.INSTANCE.getTargetInstantlyMiniBosses()) {
            return 120.0;
        }
        int progressPct = RangesKt.coerceIn(SlayerQuestTracker.INSTANCE.getCountSecondary(), 0, 100);
        return 80.0 * (1.0 - RangesKt.coerceAtMost((double) progressPct / 80.0, 1.0));
    }

    public static double cachedScore(
        Map<LivingEntity, Double> scoreCache,
        AbstractSlayerMacro macro,
        List<LivingEntity> mobs,
        LivingEntity entity
    ) {
        Double existing = scoreCache.get(entity);
        if (existing != null) {
            return existing;
        }
        double computed = scoreEntityDistance(macro, entity, mobs);
        scoreCache.put(entity, computed);
        return computed;
    }

    public static boolean refreshSlayerTargets(AbstractSlayerMacro macro) {
        List<LivingEntity> mobs = findValidSlayerMobs(macro);
        macro.itemsAux = mobs;
        Map<LivingEntity, Double> scoreCache = new HashMap<>(mobs.size() + 1);
        LivingEntity current = macro.entity;
        LivingEntity bestCandidate = findBestCandidate(macro, mobs, current, scoreCache);
        macro.entityFallback = bestCandidate;

        maybeSwitchToBetterTarget(macro, current, bestCandidate, mobs, scoreCache);
        if (shouldRetainCurrentTarget(macro)) {
            return !MobHeadTextureUtil.matchesEntityPrimaryAlt(macro.entity);
        }
        if (macro.entity != null) {
            macro.cache.put(macro.entity, Unit.INSTANCE);
        }
        NebulaChatLogger.logText(macro.getMacroName(), "Current target is dead or found better target...");
        if (bestCandidate == null) {
            NebulaChatLogger.logText(macro.getMacroName(), "No mobs found, waiting...");
            macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.LookingForMobs);
            return false;
        }
        macro.entity = bestCandidate;
        logTargetSelection(macro.getMacroName(), "New target: ", bestCandidate);
        return !MobHeadTextureUtil.matchesEntityPrimaryAlt(macro.entity);
    }

    private static LivingEntity findBestCandidate(
        AbstractSlayerMacro macro,
        List<LivingEntity> mobs,
        LivingEntity current,
        Map<LivingEntity, Double> scoreCache
    ) {
        LivingEntity best = null;
        for (LivingEntity candidate : mobs) {
            if (Objects.equals(candidate, current)) {
                continue;
            }
            if (best == null || cachedScore(scoreCache, macro, mobs, candidate) < cachedScore(scoreCache, macro, mobs, best)) {
                best = candidate;
            }
        }
        return best;
    }

    private static void maybeSwitchToBetterTarget(
        AbstractSlayerMacro macro,
        LivingEntity current,
        LivingEntity bestCandidate,
        List<LivingEntity> mobs,
        Map<LivingEntity, Double> scoreCache
    ) {
        boolean eligibleForSwitch = bestCandidate != null
            && current != null
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(current)
            && (double) MinecraftAccessor.getPlayer().distanceTo(current) > 4.0
            && cachedScore(scoreCache, macro, mobs, bestCandidate) + 20.0 < cachedScore(scoreCache, macro, mobs, current);
        if (!eligibleForSwitch) {
            macro.entityPrimary = null;
            return;
        }
        if (!Objects.equals(macro.entityPrimary, bestCandidate)) {
            macro.entityPrimary = bestCandidate;
            macro.contextPrimary.reset();
        }
        boolean priorityUpgrade = isPriorityMiniOrTargetBoss(macro, bestCandidate) && !isPriorityMiniOrTargetBoss(macro, current);
        if (CooldownTimer.hasElapsedWithDefaults(macro.contextPrimary, false, 1, null) || priorityUpgrade) {
            logTargetSelection(macro.getMacroName(), "Found better target ", bestCandidate);
            macro.entity = bestCandidate;
            macro.entityPrimary = null;
        }
    }

    private static boolean shouldRetainCurrentTarget(AbstractSlayerMacro macro) {
        if (MobHeadTextureUtil.matchesEntityPrimaryAlt(macro.entity)) {
            return false;
        }
        if (macro.entity == null) {
            return true;
        }
        boolean invalidNonPriority = !isPriorityMiniOrTargetBoss(macro, macro.entity) && macro.slayerBridgeCanHandleEntity(macro.entity);
        return !invalidNonPriority;
    }

    private static void logTargetSelection(String macroName, String prefix, LivingEntity target) {
        String distText = String.format("%.1f", target.position().distanceTo(MinecraftAccessor.getPlayer().position()));
        double health = MobHeadTextureUtil.resolveDistanceForEntityPrimary(target);
        NebulaChatLogger.logText(macroName, prefix + target.getName().getString() + " at " + distText + " blocks away, with health: " + health + ".");
    }

    public static void scanSlayerEntities(AbstractSlayerMacro macro) {
        if (!findValidSlayerMobs(macro).isEmpty()) {
            macro.vecSecondary = null;
            macro.entitySecondary = null;
            macro.countPrimary = -1;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.SpawnBoss);
            return;
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (macro.vecSecondary == null || WorldUtils.horizontalDistance(playerPos, macro.vecSecondary) < ROAM_ARRIVAL_DISTANCE) {
            if (!updateNextRoamWaypoint(macro, playerPos)) {
                return;
            }
        }
        walkToRoamPoint(macro, macro.vecSecondary);
    }

    private static boolean updateNextRoamWaypoint(AbstractSlayerMacro macro, Vec3 playerPos) {
        if (macro.entitySecondary != null) {
            macro.cache.put(macro.entitySecondary, Unit.INSTANCE);
        }
        macro.entitySecondary = macro.slayerBridgeGetUnlabeledEntity();
        Vec3 recentKillSpot = pollNearestKillSpot(macro, playerPos);
        Vec3 targetSpot = resolveRoamDestination(macro, playerPos, recentKillSpot);
        if (targetSpot == null) {
            macro.vecSecondary = null;
            macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.SpawnBoss);
            return false;
        }
        String description = describeRoamDestination(macro.entitySecondary, recentKillSpot);
        double dist = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(targetSpot, playerPos), 1);
        NebulaChatLogger.logText(macro.getMacroName(), "Wandering to " + description + " " + dist + " away");
        macro.vecSecondary = targetSpot;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        return true;
    }

    private static Vec3 pollNearestKillSpot(AbstractSlayerMacro macro, Vec3 playerPos) {
        List<Vec3> cachedSpots;
        try {
            cachedSpots = CollectionsKt.toList(macro.cacheSecondary.asMap().keySet());
        } catch (NoSuchElementException ex) {
            cachedSpots = CollectionsKt.emptyList();
        }
        List<Vec3> reached = new ArrayList<>();
        List<Vec3> remaining = new ArrayList<>();
        for (Vec3 spot : cachedSpots) {
            if (WorldUtils.horizontalDistance(spot, playerPos) < ROAM_ARRIVAL_DISTANCE) {
                reached.add(spot);
            } else {
                remaining.add(spot);
            }
        }
        macro.cacheSecondary.invalidateAll(reached);
        Vec3 closest = null;
        double closestDist = Double.MAX_VALUE;
        for (Vec3 candidate : remaining) {
            double dist = WorldUtils.horizontalDistance(candidate, playerPos);
            if (dist < closestDist) {
                closest = candidate;
                closestDist = dist;
            }
        }
        return closest;
    }

    private static Vec3 resolveRoamDestination(AbstractSlayerMacro macro, Vec3 playerPos, Vec3 recentKillSpot) {
        if (macro.entitySecondary != null && macro.entitySecondary.position() != null) {
            return macro.entitySecondary.position();
        }
        if (recentKillSpot != null) {
            return recentKillSpot;
        }
        return macro.slayerBridgeTransformRoamVec(playerPos);
    }

    private static String describeRoamDestination(LivingEntity unlabeledMob, Vec3 recentKillSpot) {
        if (unlabeledMob != null) {
            return "a mob without a name tag";
        }
        if (recentKillSpot != null) {
            return "a recent kill spot";
        }
        return "a wander point";
    }

    private static void walkToRoamPoint(AbstractSlayerMacro macro, Vec3 rawTarget) {
        Vec3 snapped = MobHeadTextureUtil.transformVec(rawTarget);
        SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(snapped);
        MacroTravelSettings travelConfig = macro.getTravelConfig();
        PathRotationSettings rotationSettings = new PathRotationSettings(
            0.0,
            0.0,
            0.0,
            0.0,
            SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(),
            0.0,
            false,
            111,
            null
        );
        WalkSettings walkSettings = new WalkSettings(rotationSettings, true);
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            new PathfindingEngine.Settings(str -> AbstractSlayerMacro.onAbstractSlayerMacroPrimary(macro, (String) str), 2.0, walkSettings),
            null,
            8,
            null
        );
    }

    @SuppressWarnings("unchecked")
    public static List<LivingEntity> findValidSlayerMobs(AbstractSlayerMacro macro) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null) {
            return CollectionsKt.emptyList();
        }
        LevelEntityGetter<Entity> entityGetter = MobHeadTextureUtil.computeLevelEntityGetter(level);
        if (entityGetter == null) {
            return CollectionsKt.emptyList();
        }
        Vec3 playerPos = player.position();
        double playerY = player.getY();
        List<LivingEntity> validMobs = new ArrayList<>();
        SlayerBossMatcher bossMatcher = SlayerQuestTracker.INSTANCE.getEntry();
        for (Entity rawEntity : entityGetter.getAll()) {
            if (!macro.classValue.isInstance(rawEntity)) {
                continue;
            }
            LivingEntity living = (LivingEntity) macro.classValue.cast(rawEntity);
            if (!isEligibleMobCandidate(macro, living, playerPos, playerY, bossMatcher)) {
                continue;
            }
            validMobs.add(living);
        }
        return validMobs;
    }

    private static boolean isEligibleMobCandidate(
        AbstractSlayerMacro macro,
        LivingEntity living,
        Vec3 playerPos,
        double playerY,
        SlayerBossMatcher bossMatcher
    ) {
        Vec3 entityPos = living.position();
        if (MobHeadTextureUtil.matchesEntityPrimaryAlt(living) || living.tickCount < 10 || living.isInvisible()) {
            return false;
        }
        if (entityPos.distanceToSqr(playerPos) > MAX_SCAN_DISTANCE_SQR) {
            return false;
        }
        if (Math.abs(living.getY() - playerY) >= 4.0 && WorldUtils.horizontalDistance(entityPos, playerPos) < 2.0) {
            return false;
        }
        if (living instanceof ArmorStand || living instanceof LocalPlayer) {
            return false;
        }
        if (living instanceof RemotePlayer) {
            PlayerTeam team = living.getTeam();
            if ((team != null ? team.getNameTagVisibility() : null) != Visibility.NEVER) {
                return false;
            }
        }
        if (macro.cache.getIfPresent(living) != null || isInsideZone(macro.getPrimarySpawnPoints(), entityPos)) {
            return false;
        }
        if (bossMatcher != null && bossMatcher.isBossEntity(living)) {
            return false;
        }
        if (macro.slayerBridgeCanHandleEntity(living)) {
            return false;
        }
        return isPriorityMiniOrTargetBoss(macro, living)
            || InfernoVanquisherWatcher.INSTANCE.canHandleLivingEntity(living)
            || macro.isValidSlayerMob(living);
    }

    private static boolean isInsideZone(Iterable<?> zones, Vec3 pos) {
        if (zones instanceof Collection<?> collection && collection.isEmpty()) {
            return false;
        }
        for (Object obj : zones) {
            if (((SpatialRegion) obj).containsPoint(pos)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasNearbyMobsInPreset(AbstractSlayerMacro macro, CombatPreset preset) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != preset.getLocation()) {
            return false;
        }
        if (!preset.getAreas().contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT())) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        Vec3 playerPos = player.position();
        for (LivingEntity mob : findValidSlayerMobs(macro)) {
            if (mob.position().distanceTo(playerPos) < PRESET_NEARBY_MOB_DISTANCE) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public static boolean restoreHotbarItems(AbstractSlayerMacro macro) {
        if (macro.tickCounter > 0) {
            return true;
        }
        if (macro.lookupMapPrimary.isEmpty()) {
            return false;
        }
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        macro.lookupMapPrimary.keySet().removeIf(slotObj -> AbstractSlayerMacro.matchesInventory(inventory, (Integer) slotObj));
        if (macro.lookupMapPrimary.isEmpty()) {
            return false;
        }
        if (ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            return true;
        }
        Map<Integer, String> toRestore = MapsKt.toMap(macro.lookupMapPrimary);
        for (Entry<Integer, String> entry : toRestore.entrySet()) {
            int slot = entry.getKey();
            String itemId = entry.getValue();
            NebulaChatLogger.logText(macro.getMacroName(), "Swapping " + itemId + " back into hotbar slot " + (slot + 1));
            macro.slayerBridgeSwapInventoryItem(
                itemId,
                slot,
                success -> AbstractSlayerMacro.onAbstractSlayerMacroSecondary(macro, slot, (Boolean) success)
            );
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    public static boolean swapInventoryHealsOut(AbstractSlayerMacro macro) {
        if (!SlayerMainFeature.INSTANCE.getHealsFromInventory() || macro.enabledPrimary) {
            return false;
        }
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        Set<String> hotbarIds = collectSlotIds(inventory, new IntRange(0, 8));
        List<String> availableHeals = findDistinctInventoryHeals(inventory, hotbarIds);
        Map<String, Integer> activeSupportSlots = new LinkedHashMap<>();
        for (Entry<String, Integer> entry : ((Map<String, Integer>) macro.lookupMap).entrySet()) {
            int slot = entry.getValue();
            if (slot != -1 && Objects.equals(SkyBlockItemUtils.resolveText(inventory.getItem(slot)), entry.getKey())) {
                activeSupportSlots.put(entry.getKey(), slot);
            }
        }
        List<Pair<Entry<String, Integer>, String>> swapPairs = CollectionsKt.zip(activeSupportSlots.entrySet(), availableHeals);
        if (!swapPairs.isEmpty() && ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            return true;
        }
        macro.enabledPrimary = true;
        for (Pair<Entry<String, Integer>, String> pair : swapPairs) {
            Entry<String, Integer> slotEntry = pair.component1();
            String healId = pair.component2();
            int slotIndex = KotlinReflectBridge.unboxInt(slotEntry.getValue());
            NebulaChatLogger.logText(
                macro.getMacroName(),
                "Swapping " + slotEntry.getKey() + " in hotbar slot " + (slotIndex + 1) + " for " + healId + " from the inventory"
            );
            macro.slayerBridgeSwapInventoryItem(
                healId,
                slotIndex,
                success -> AbstractSlayerMacro.onAbstractSlayerMacroExtra(macro, slotEntry, (Boolean) success)
            );
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public static boolean swapSupportItemsIn(AbstractSlayerMacro macro) {
        if (!SlayerMainFeature.INSTANCE.getHealsFromInventory()) {
            return false;
        }
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        List<String> pendingSupportIds = findPendingSupportItems(macro, inventory);
        if (pendingSupportIds.isEmpty()) {
            return false;
        }
        if (ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            return true;
        }
        List<Integer> healSlots = collectDistinctHotbarHealSlots();
        for (int i = 0; i < pendingSupportIds.size(); i++) {
            String itemId = pendingSupportIds.get(i);
            Integer targetSlot = CollectionsKt.getOrNull(healSlots, i);
            if (targetSlot == null) {
                macro.lookupMap.put(itemId, -1);
            } else {
                NebulaChatLogger.logText(macro.getMacroName(), "Swapping " + itemId + " from the inventory into hotbar slot " + (targetSlot + 1) + " to use it");
                macro.slayerBridgeSwapInventoryItem(
                    itemId,
                    targetSlot,
                    success -> AbstractSlayerMacro.onAbstractSlayerMacroEntry(macro, itemId, (Boolean) success)
                );
            }
        }
        return macro.tickCounter > 0;
    }

    private static Set<String> collectSlotIds(Inventory inventory, IntRange range) {
        List<String> ids = new ArrayList<>();
        IntIterator iterator = range.iterator();
        while (iterator.hasNext()) {
            ids.add(SkyBlockItemUtils.resolveText(inventory.getItem(iterator.nextInt())));
        }
        return CollectionsKt.toSet(ids);
    }

    private static List<String> findDistinctInventoryHeals(Inventory inventory, Set<String> hotbarIds) {
        List<String> matches = new ArrayList<>();
        IntIterator iterator = AbstractSlayerMacro.SlayerMacroHelpers.getINVENTORY_SLOT_RANGE().iterator();
        while (iterator.hasNext()) {
            String id = SkyBlockItemUtils.resolveText(inventory.getItem(iterator.nextInt()));
            if (HealingItemType.Companion.computeHealingItemType(id) != null && !hotbarIds.contains(id)) {
                matches.add(id);
            }
        }
        return CollectionsKt.distinct(matches);
    }

    private static List<String> findPendingSupportItems(AbstractSlayerMacro macro, Inventory inventory) {
        List<String> matches = new ArrayList<>();
        IntIterator iterator = AbstractSlayerMacro.SlayerMacroHelpers.getINVENTORY_SLOT_RANGE().iterator();
        while (iterator.hasNext()) {
            String id = SkyBlockItemUtils.resolveText(inventory.getItem(iterator.nextInt()));
            if (macro.itemsPrimary.contains(id) && !macro.lookupMap.containsKey(id)) {
                matches.add(id);
            }
        }
        return CollectionsKt.distinct(matches);
    }

    private static List<Integer> collectDistinctHotbarHealSlots() {
        List<Integer> slots = new ArrayList<>();
        for (Object item : HealingItemParser.resolveItems()) {
            HotbarHeal hotbarHeal = (HotbarHeal) item;
            slots.add(hotbarHeal.getPriority());
        }
        return CollectionsKt.distinct(slots);
    }
}
