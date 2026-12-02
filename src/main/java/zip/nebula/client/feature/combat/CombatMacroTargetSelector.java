package zip.nebula.client.feature.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.feature.combat.core.CombatEntityPredicate;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTargetClassifier;
import zip.nebula.client.feature.combat.weapons.CombatTargetFinder;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CombatMacroTargetSelector {
    private CombatMacroTargetSelector() {
    }

    public static CombatEntityPredicate createEmptyTargetFilter() {
        return new CombatEntityPredicate(Creeper.class, 0.0, creeper -> false, creeper -> 0.0);
    }

    public static void rebuildTargetFinder(int presetIndex, int[] customIndices) {
        if (presetIndex != 0) {
            CombatMacroFeature.secondaryEntry = SlayerAreaRegistry.INSTANCE.resolveCombatPresetForCount(presetIndex - 1);
            CombatMacroFeature.altEntry = new CombatPresetTravelTask.UnclaimedTargetFilter(
                CombatMacroFeature.secondaryEntry,
                CombatMacroFeature.lookupMap,
                CombatMacroFeature.secondaryLookupMap
            );
            return;
        }
        CombatMacroFeature.secondaryEntry = null;
        List<HypixelEntityData> customTargets = new ArrayList<>();
        for (int idx : customIndices) {
            String key = CombatMacroFeature.secondaryStateTokens[idx];
            HypixelEntityData data = (HypixelEntityData) HypixelEntityData.COMPANION.getPresetsById().get(key);
            if (data != null) {
                customTargets.add(data);
            }
        }
        if (customTargets.isEmpty()) {
            CombatMacroFeature.altEntry = createEmptyTargetFilter();
        } else {
            CombatMacroFeature.altEntry = new CombatEntityPredicate(
                LivingEntity.class,
                64.0,
                entity -> matchesCustomTarget(customTargets, (LivingEntity) entity),
                entity -> 0.0
            );
        }
    }

    public static boolean matchesCustomTarget(List<HypixelEntityData> targets, LivingEntity entity) {
        if (CombatMacroFeature.lookupMap.containsKey(entity) || CombatMacroFeature.secondaryLookupMap.containsKey(entity)) {
            return false;
        }
        for (HypixelEntityData target : targets) {
            if (CombatTargetClassifier.isTargetEntity(entity, target)) {
                return true;
            }
        }
        return false;
    }

    public static CombatStrategy buildWeaponStrategy(CombatMacroFeature macro) {
        return switch (macro.getWeaponTypeValue()) {
            case 0 -> new MeleeCombatStrategy(
                new MeleeCombatStrategy.MeleeWeaponSettings(
                    macro.isGemstoneGauntletAbilityEnabled(), 0, null, null, null, false, false, null, false, 510, null
                )
            );
            case 1 -> new BowWeaponHandler(
                new BowWeaponHandler.BowWeaponSettings(
                    macro.getBowRangeValue().doubleValue(),
                    macro.getBowMinRangeValue().doubleValue(),
                    macro::isBowRightClickEnabled,
                    false,
                    macro::isBowLeftClickEnabled,
                    null,
                    false,
                    false,
                    false,
                    false,
                    null,
                    false,
                    4072,
                    null
                )
            );
            case 2 -> new StraightLineWeaponHandler(
                new StraightLineWeaponHandler.StraightLineWeaponSettings(
                    macro.getBowRangeValue().doubleValue(),
                    macro.getBowMinRangeValue().doubleValue(),
                    macro.isBowRightClickEnabled(),
                    macro.isBowLeftClickEnabled(),
                    null,
                    false,
                    0,
                    null,
                    false,
                    496,
                    null
                )
            );
            case 3 -> new StrafeCombatStrategy(null, 1, null);
            default -> null;
        };
    }

    public static void wanderToHistorySpot(CombatMacroFeature macro) {
        if (CombatMacroFeature.deque.isEmpty()) {
            NebulaChatLogger.logText(macro.getMacroName(), "No target found");
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Vec3 currentPos = player.position();
        List<Vec3> distantSpots = new ArrayList<>();
        for (Object item : CombatMacroFeature.deque) {
            Vec3 spot = (Vec3) item;
            if (currentPos.distanceTo(spot) > 20.0) {
                distantSpots.add(spot);
            }
        }
        Vec3 destination = CollectionsKt.randomOrNull(distantSpots, Random.Default);
        if (destination == null) {
            destination = (Vec3) CollectionsKt.random(CombatMacroFeature.deque, Random.Default);
        }
        NebulaChatLogger.logText(macro.getMacroName(), "Wandering to " + destination);
        SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(destination);
        List<?> blacklisted = CombatMacroFeature.secondaryEntry != null
            ? CombatMacroFeature.secondaryEntry.getBlacklistedAreas()
            : null;
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            2.0, blacklisted != null ? blacklisted : CollectionsKt.emptyList()
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE, spatialTarget, macro.getTravelConfig(), settings, null, 8, null
        );
    }

    public static void recordKilledEntity(LivingEntity killed) {
        CombatMacroFeature.secondaryCount = 0;
        CombatMacroFeature.entry.applyDistance(1.0);
        Vec3 pos = killed.position();
        if (!hasNearbyHistorySpot(pos)) {
            if (CombatMacroFeature.deque.size() >= 50) {
                CombatMacroFeature.deque.removeFirst();
            }
            CombatMacroFeature.deque.add(pos);
        }
        CombatMacroFeature.lookupMap.put(killed, new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS)));
        CombatMacroFeature.INSTANCE.clearRuntimeState();
    }

    private static boolean hasNearbyHistorySpot(Vec3 pos) {
        for (Object item : CombatMacroFeature.deque) {
            if (((Vec3) item).distanceTo(pos) <= 3.0) {
                return true;
            }
        }
        return false;
    }

    public static void triggerReturnRouteAfterFailures(CombatMacroFeature macro) {
        if (CombatMacroFeature.secondaryCount < 30 || !macro.canReturnBack()) {
            return;
        }
        NamedSettingOption targetLoc = macro.getTargetLocation();
        if (targetLoc == null) {
            return;
        }
        String warpName = resolveIslandAltWarp(targetLoc);
        NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Failed to pathfind to 30 targets, running return route");
        MacroBase.returnBackAndContinueWithDefaults(
            macro,
            new CombatPresetTravelTask(targetLoc, warpName, true),
            CombatMacroFeature::resolveSecondaryLookup,
            null,
            4,
            null
        );
    }

    private static String resolveIslandAltWarp(NamedSettingOption targetLoc) {
        if (!(targetLoc instanceof IslandRoute islandRoute)) {
            return null;
        }
        SkyBlockProfileTracker.Stage island = islandRoute.getIsland();
        if (island == null) {
            return null;
        }
        String altText = island.getAltText();
        return (altText != null && !altText.isEmpty()) ? altText : null;
    }

    public static String resolveHudIconKey(CombatMacroFeature macro) {
        if (macro.getPresetSelectorValue() == 0) {
            Integer firstTarget = ArraysKt.firstOrNull(macro.getTargetsListValue());
            return firstTarget != null ? CombatMacroFeature.secondaryStateTokens[firstTarget] : null;
        }
        CombatPreset preset = CombatMacroFeature.secondaryEntry;
        if (preset == null || preset.getName() == null) {
            return null;
        }
        List<String> parts = KotlinStdlib.splitStrings(preset.getName(), new String[] { " " }, false, 0, 6);
        if (parts == null || parts.isEmpty()) {
            return null;
        }
        String firstWord = CollectionsKt.first(parts);
        return firstWord != null ? firstWord.toLowerCase(Locale.ROOT) : null;
    }

    public static void tickCombatMacro(CombatMacroFeature macro) {
        CombatPreset preset = CombatMacroFeature.secondaryEntry;
        if (preset != null && !(Boolean) preset.getIsAtLocation().invoke()) {
            if (MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().isInLiquid()) {
                NebulaChatLogger.logText(macro.getMacroName(), "Returning to preset location");
                macro.returnOrStop("Left the preset location.");
            }
            return;
        }
        pruneExpiredTargetCaches();
        if (!acquireOrRefreshTarget(macro)) {
            return;
        }
        LivingEntity activeTarget = CombatMacroFeature.livingEntity;
        boolean canReturn = activeTarget.distanceTo(MinecraftAccessor.getPlayer()) > 4.0F
            || MobHeadTextureUtil.resolveDistanceForEntityPrimary(activeTarget) < 1000000.0;
        macro.setEnabled(canReturn);
        List<?> blacklisted = (preset != null && preset.getBlacklistedAreas() != null)
            ? preset.getBlacklistedAreas()
            : CollectionsKt.emptyList();
        FireVeilController.INSTANCE.updateFB(
            CombatMacroFeature.fB,
            new FireVeilController.CombatSettings(
                CombatMacroFeature.gbErSb,
                macro.isOneTapModeEnabled(),
                macro.isUseAotvEnabled(),
                macro.isFireVeilEnabled(),
                macro.isFireVeilNearMobsEnabled(),
                new RotationSettings(macro.getRotationMultiplierValue().doubleValue()),
                blacklisted,
                CombatMacroFeature::updateSecondaryCountAlt,
                () -> CombatMacroFeature.updateSecondaryCount(activeTarget),
                () -> CombatMacroFeature.recordFailedPathfind(activeTarget),
                CombatMacroFeature::updateSecondaryCountSecondary
            )
        );
    }

    private static void pruneExpiredTargetCaches() {
        CombatMacroFeature.lookupMap.entrySet().removeIf(entryObj -> {
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
            return CombatMacroFeature.canHandleEntry(entry);
        });
        CombatMacroFeature.secondaryLookupMap.entrySet().removeIf(entryObj -> {
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
            return CombatMacroFeature.canHandleEntrySecondary(entry);
        });
    }

    private static boolean acquireOrRefreshTarget(CombatMacroFeature macro) {
        CombatTargetFinder finder = CombatMacroFeature.altEntry;
        CombatStrategy strategy = CombatMacroFeature.gbErSb;
        if (CombatMacroFeature.livingEntity == null) {
            if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                return false;
            }
            if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                return false;
            }
            macro.setCurrentLivingTarget(finder.findBestEntity(strategy));
            if (CombatMacroFeature.livingEntity == null) {
                if (!FireVeilController.INSTANCE.isRunning()) {
                    wanderToHistorySpot(macro);
                }
                macro.setEnabled(true);
                return false;
            }
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            NebulaChatLogger.logText(
                macro.getMacroName(),
                "Found target " + CombatMacroFeature.livingEntity.getName().getString() + " " + CombatMacroFeature.livingEntity.position()
            );
            return true;
        }
        LivingEntity switched = finder.resolveAttackEntity(CombatMacroFeature.livingEntity, strategy);
        if (switched != null) {
            NebulaChatLogger.logText(macro.getMacroName(), "New target changed");
            macro.setCurrentLivingTarget(switched);
            FireVeilController.INSTANCE.stopTask();
        }
        return true;
    }
}
