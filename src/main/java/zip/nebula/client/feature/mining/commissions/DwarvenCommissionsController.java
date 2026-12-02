package zip.nebula.client.feature.mining.commissions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.mining.AutoDrillRefuelTask;
import zip.nebula.client.feature.mining.AutoHotmUpgrader;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.MithrilGourmandHandler;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DwarvenCommissionsController {

    private static final List<String> SLAYER_AREAS = CollectionsKt.listOf(
        new String[] { "Glacite Walkers", "Goblins", "Treasure Hoarders" }
    );

    private DwarvenCommissionsController() {
    }

    public static Map<String, BlockPos> createEmissaryBlockPositions() {
        Pair[] pairs = new Pair[] {
            TuplesKt.to("King", new BlockPos(129, 195, 196)),
            TuplesKt.to("Emissary Ceanna", new BlockPos(42, 134, 22)),
            TuplesKt.to("Emissary Carlton", new BlockPos(-73, 152, -11)),
            TuplesKt.to("Emissary Wilson", new BlockPos(171, 149, 31)),
            TuplesKt.to("Emissary Lilith", new BlockPos(58, 197, -9)),
            TuplesKt.to("Emissary Fraiser", new BlockPos(-133, 173, -51)),
            TuplesKt.to("Emissary Eliza", new BlockPos(-38, 199, -132))
        };
        return MapsKt.mapOf(pairs);
    }

    public static Map<String, BlockPos> createEmissaryStandPositions() {
        Pair[] pairs = new Pair[] {
            TuplesKt.to("King", new BlockPos(129, 194, 194)),
            TuplesKt.to("Emissary Ceanna", new BlockPos(43, 134, 22)),
            TuplesKt.to("Emissary Carlton", new BlockPos(-74, 152, -11)),
            TuplesKt.to("Emissary Wilson", new BlockPos(170, 149, 32)),
            TuplesKt.to("Emissary Lilith", new BlockPos(58, 197, -10)),
            TuplesKt.to("Emissary Fraiser", new BlockPos(-132, 173, -51)),
            TuplesKt.to("Emissary Eliza", new BlockPos(-38, 199, -131))
        };
        return MapsKt.mapOf(pairs);
    }

    public static List<Regex> createCommissionRegexes() {
        Regex[] regexes = new Regex[] {
            new Regex("([\\w\\s']+) Mithril"),
            new Regex("([\\w\\s']+) Titanium"),
            new Regex("Glacite Walker Slayer"),
            new Regex("Goblin Slayer"),
            new Regex("Treasure Hoarder Puncher"),
            new Regex("Mines Slayer"),
            new Regex("Mithril Miner"),
            new Regex("Titanium Miner"),
            new Regex("Goblin Raid"),
            new Regex("Goblin Raid Slayer"),
            new Regex("Golden Goblin Slayer"),
            new Regex("Raffle"),
            new Regex("Lucky Raffle"),
            new Regex("Star Sentry Puncher"),
            new Regex("2x Mithril Powder Collector"),
            new Regex("First Event")
        };
        return CollectionsKt.listOf(regexes);
    }

    public static List<BlockPos> createDefaultSpotAnchors() {
        BlockPos[] anchors = new BlockPos[] {
            new BlockPos(0, 127, 160),
            new BlockPos(-80, 138, 151),
            new BlockPos(-110, 205, -56)
        };
        return CollectionsKt.listOf(anchors);
    }

    public static Map<String, Pair> createCustomAreaSpots(SettingCategory category) {
        Iterable<String> areaKeys = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(areaKeys, 10)), 16);
        Map<String, Pair> result = new LinkedHashMap<>(capacity);
        for (String areaName : areaKeys) {
            ToggleSetting toggleSetting = SettingCategory.invokeWithDefaults(
                category,
                false,
                "Custom " + areaName + " Spots",
                "Mine at your own spots instead of the built-in ones",
                (Function0) DwarvenCommissionsMacroFeature::isRoutesModeEnabled,
                null,
                16,
                null
            );
            Pair spotPair = TuplesKt.to(
                toggleSetting,
                SettingCategory.invokeWithDefaults(
                    category,
                    CollectionsKt.emptyList(),
                    areaName + " Spots",
                    "One spot per entry: X, Y, Z. Spots are tried in order, the next one is used when players are nearby.",
                    32,
                    48,
                    (Function0) () -> DwarvenCommissionsMacroFeature.isState(toggleSetting),
                    null,
                    64,
                    null
                )
            );
            result.put(areaName, spotPair);
        }
        return result;
    }

    public static Map<String, RouteOptionSetting> createAreaRouteSettings(SettingCategory category) {
        Iterable<String> areaKeys = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(areaKeys, 10)), 16);
        Map<String, RouteOptionSetting> result = new LinkedHashMap<>(capacity);
        for (String areaName : areaKeys) {
            RouteOptionSetting routeOption = SettingCategory.invokeWithDefaultsSecondary(
                category,
                null,
                areaName + " Area Route",
                "Use Multi Route for multiple spots",
                Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
                (Function0) DwarvenCommissionsMacroFeature::isHiddenInRoutesModeExtra,
                null,
                32,
                null
            );
            result.put(areaName, routeOption);
        }
        return result;
    }

    public static List<RouteOptionSetting> createSlayerAreaRoutes(SettingCategory category) {
        List<RouteOptionSetting> routes = new ArrayList<>(SLAYER_AREAS.size());
        for (String slayerArea : SLAYER_AREAS) {
            routes.add(SettingCategory.invokeWithDefaultsSecondary(
                category,
                null,
                slayerArea + " Area Route",
                null,
                Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
                (Function0) DwarvenCommissionsMacroFeature::isHiddenInRoutesModeAlt,
                null,
                36,
                null
            ));
        }
        return routes;
    }

    public static Map<String, Pair> createAreaEmissaryRoutes(SettingCategory category, String[] emissaryNames) {
        Iterable<String> areaKeys = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(areaKeys, 10)), 16);
        Map<String, Pair> result = new LinkedHashMap<>(capacity);
        for (String areaName : areaKeys) {
            Pair emissaryPair = TuplesKt.to(
                SettingCategory.invokeWithDefaultsExtra(
                    category, 0, areaName + " Area Emissary Name", null, emissaryNames,
                    (Function0) DwarvenCommissionsMacroFeature::isHiddenForGlobalEmissaryRoute, null, 36, null
                ),
                SettingCategory.invokeWithDefaultsSecondary(
                    category, null, areaName + " Area Emissary Route", null,
                    Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
                    (Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessRoutesGlobalEmissary, null, 36, null
                )
            );
            result.put(areaName, emissaryPair);
        }
        return result;
    }

    public static List<Pair> createSlayerEmissaryRoutes(SettingCategory category, String[] emissaryNames) {
        List<Pair> result = new ArrayList<>(SLAYER_AREAS.size());
        for (String slayerArea : SLAYER_AREAS) {
            result.add(TuplesKt.to(
                SettingCategory.invokeWithDefaultsExtra(
                    category, 0, slayerArea + " Area Emissary Name", null, emissaryNames,
                    (Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessRoutesEmissaryFinal, null, 36, null
                ),
                SettingCategory.invokeWithDefaultsSecondary(
                    category, null, slayerArea + " Area Emissary Route", null,
                    Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
                    (Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessRoutesEmissaryNext, null, 36, null
                )
            ));
        }
        return result;
    }

    public static boolean tryInterruptForHotmUpgrade(DwarvenCommissionsMacroFeature self) {
        MiningTargetController targetController = DwarvenCommissionsMacroFeature.goblinTarget;
        if (!self.getAutoHotmUpgrader()
            || (targetController != null && targetController.getCurrentTarget() != null)
            || BlockMiningController.INSTANCE.isRunning()
            || BlockMiningController.INSTANCE.isReadyPrimary()
            || PickaxeAbilityManager.INSTANCE.isStateSecondary()
            || MinecraftAccessor.getInstance().gui.screen() != null) {
            return false;
        }
        HotmPlannerConfig config = (HotmPlannerConfig) DwarvenCommissionsMacroFeature.hotmPlannerSetting.getValue();
        if (!AutoHotmUpgrader.INSTANCE.isUnknown(config.getHotmPlan(), self.getHotmMinUpgrades().intValue())) {
            return false;
        }
        self.updateState(DwarvenCommissionsMacroFeature.Mode.UpgradeHotm);
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        InputController.INSTANCE.releaseAllInputs();
        AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(config.getHotmPlan(), DwarvenCommissionsMacroFeature::resolveTargetNormalized);
        return true;
    }

    public static void startMithrilGourmand(DwarvenCommissionsMacroFeature self) {
        self.clearRuntimeState();
        HotbarSlotStack.INSTANCE.processCount(self.getWeaponSlot().intValue() - 1, "dwarvencommissions-weapon");
        DwarvenCommissionsMacroFeature.alternateCount = -1;
        self.updateState(DwarvenCommissionsMacroFeature.Mode.Start);

        MithrilGourmandHandler.Ability abilityConfig = null;
        if (self.getUsePickaxeAbility()) {
            abilityConfig = new MithrilGourmandHandler.Ability(
                self.getBlueCheeseSwap(), self.getMinPickobulusBlocks().intValue(), 0.0, 4, null
            );
        }

        MithrilGourmandHandler.Refuel refuelConfig = null;
        if (self.getAutoRefuel()) {
            refuelConfig = new MithrilGourmandHandler.Refuel(
                self.getFuelThreshold().intValue(), DwarvenCommissionsMacroFeature.invokeWithDefaults(self, null, 1, null)
            );
        }

        MithrilGourmandHandler.Settings settings = new MithrilGourmandHandler.Settings(
            DwarvenCommissionsMacroFeature.nestedState,
            DwarvenCommissionsMacroFeature.count,
            DwarvenCommissionsMacroFeature.alternateNestedState,
            self.getTravelConfig(),
            abilityConfig,
            refuelConfig,
            (Function1) area -> DwarvenCommissionsMacroFeature.resolveItems(self, (String) area)
        );
        MithrilGourmandHandler.INSTANCE.executeNativeUnit(Unit.INSTANCE, settings);
    }

    public static boolean validateAreaWaypoints(DwarvenCommissionsMacroFeature self) {
        for (Object areaKey : DwarvenMineLocations.getAREA_WAYPOINTS().keySet()) {
            String error = self.getText((String) areaKey);
            if (error != null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), error);
                return false;
            }
        }
        return true;
    }

    public static void aimAtEntity(LivingEntity entity) {
        EntityAim aim = new EntityAim(entity, 0.85, MinecraftAccessor.getPlayer().entityInteractionRange());
        DwarvenCommissionsMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE, aim, null, false, 6, null
        );
    }

    public static void tickKillSentry(DwarvenCommissionsMacroFeature self) {
        LivingEntity sentry = DwarvenCommissionsMacroFeature.primaryTargetEntity;
        if (sentry == null || !sentry.isAlive() || Math.abs(sentry.getY() - MinecraftAccessor.getPlayer().getY()) > 2.5) {
            self.clearRuntimeState();
            if (!self.hasActiveMiningCommission()) {
                self.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
                return;
            }
        }
        RotationSettings rotSettings = new RotationSettings(
            self.getCombatRotationDurationMultiplier().doubleValue(), true, false, null, null, null, null, 124, null
        );
        FireVeilController.CombatSettings combatSettings = new FireVeilController.CombatSettings(
            DwarvenCommissionsMacroFeature.gbERSb,
            rotSettings,
            DwarvenCommissionsMacroFeature::processFailedTo
        );
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(DwarvenCommissionsMacroFeature.primaryTargetEntity), combatSettings
        );
    }

    public static void onCommissionComplete(DwarvenCommissionsMacroFeature self) {
        NebulaChatLogger.processTextInternal("Commission complete!");
        self.clearRuntimeState();
        DwarvenCommissionsMacroFeature.cooldownTimer.reset();
        DwarvenCommissionsMacroFeature.alternateCount = -1;
        int typeIndex = DwarvenCommissionsMacroFeature.primaryCount;
        if (typeIndex >= 3 && typeIndex < 5) {
            HotbarSlotStack.INSTANCE.processCount(self.getWeaponSlot().intValue() - 1, "dwarvencommissions-weapon");
        }
        self.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
    }

    public static void openCommissionsWithPigeon(DwarvenCommissionsMacroFeature self) {
        self.updateState(DwarvenCommissionsMacroFeature.Mode.Idle);
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult != null && hitResult.getType() == Type.ENTITY) {
            ViewAim viewAim = new ViewAim(new Rotation(Rotation.COMPANION.getRotationSecondary().getYaw(), 88.0F), 2.0F);
            AimSettings aimSettings = new AimSettings(
                false,
                DwarvenCommissionsMacroFeature::openTarget,
                DwarvenCommissionsMacroFeature::interactWithCommissionEmissary
            );
            RotationController.invokeWithDefaults(RotationController.INSTANCE, viewAim, aimSettings, false, 4, null);
        } else {
            self.processActionCallbackPrimary(DwarvenCommissionsMacroFeature::resolveDwarvencommissionsPigeonPrimary);
        }
    }

    public static void interactWithEmissary() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if ((hitResult != null ? hitResult.getType() : null) != Type.ENTITY) {
            DwarvenCommissionsMacroFeature.INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
            return;
        }
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, true, null, null, null, null, null, null, 126, null
        );
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(
            5, DwarvenCommissionsMacroFeature::resolveTargetAlternate
        );
    }

    public static Unit onPigeonEquippedInteract() {
        InputController.INSTANCE.rightClick();
        if (DwarvenCommissionsMacroFeature.primaryIndex != null) {
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(
                1, DwarvenCommissionsMacroFeature::resolveDwarvencommissionsPigeonSecondary
            );
            DwarvenCommissionsMacroFeature.invokeWithDefaultsAlt(DwarvenCommissionsMacroFeature.INSTANCE, null, 1, null);
        } else {
            DwarvenCommissionsMacroFeature.INSTANCE.processActionCallback(
                DwarvenCommissionsMacroFeature::resolveDwarvencommissionsPigeon
            );
        }
        return Unit.INSTANCE;
    }

    public static void waitScreenOpen(Function0 onSuccess) {
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            DwarvenCommissionsMacroFeature::hasStatePrimary,
            DurationKt.toDuration(1, DurationUnit.SECONDS),
            DwarvenCommissionsMacroFeature::resolveTargetChecked,
            () -> DwarvenCommissionsMacroFeature.resolveActionCallbackPrimary(onSuccess)
        );
    }

    public static List collectAllAreaWaypoints(DwarvenCommissionsMacroFeature self) {
        Collection allWaypoints = new ArrayList();
        for (Object areaEntry : DwarvenMineLocations.getAREA_WAYPOINTS().keySet()) {
            List areaWaypoints = self.getItems((String) areaEntry);
            if (areaWaypoints == null) {
                return null;
            }
            CollectionsKt.addAll(allWaypoints, areaWaypoints);
        }
        return (List) allWaypoints;
    }

    public static boolean isCommissionsContainerScreen(Screen screen) {
        return screen instanceof ContainerScreen containerScreen
            && Objects.equals(NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString()), "Commissions");
    }

    public static AutoDrillRefuelTask.Settings createRefuelSettings(DwarvenCommissionsMacroFeature self, Runnable onComplete) {
        int fuelType = self.getFuelType();
        String fuelLabel = fuelType == 0 ? "" : AutoDrillRefuelTask.INSTANCE.getLabelArray()[fuelType - 1];
        return new AutoDrillRefuelTask.Settings(fuelLabel, self.getAutoBuyFuel(), DwarvenCommissionsMacroFeature.count, onComplete);
    }

    public static void checkVeinContested(DwarvenCommissionsMacroFeature self, BlockPos pos) {
        int commissionType = DwarvenCommissionsMacroFeature.primaryCount;
        if (commissionType >= 2 && commissionType < 6) {
            return;
        }
        VeinContestTracker.VeinClaim claim = VeinClaimCache.getEarliestClaimNearBlockDefault(
            DwarvenCommissionsMacroFeature.secondaryClientClass, pos, 0.0, 2, null
        );
        if (claim != null) {
            NebulaChatLogger.processTextPrimary(
                self.getMacroName(),
                claim.getPlayerName() + " is mining at this spot, going to a different one..."
            );
            DwarvenCommissionsMacroFeature.alternateCount++;
        }
    }

    public static void stepGoToCommission(DwarvenCommissionsMacroFeature self) {
        if (self.isParentScreen(MinecraftAccessor.getInstance().gui.screen())) {
            MinecraftAccessor.getPlayer().closeContainer();
        } else if (!self.getRoutesMode()) {
            self.processTargetPrevious();
        } else {
            self.processTarget();
        }
    }

    public static boolean checkGoblinCombat(DwarvenCommissionsMacroFeature self) {
        if (self.getKillGoblins()
            && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == DwarvenCommissionsMacroFeature.count) {
            return DwarvenCommissionsMacroFeature.itBelongsToAnotherPlayer.hasGoblinTarget(
                DwarvenCommissionsMacroFeature.goblinTarget,
                self.getMovement(),
                self.getSneak(),
                self.getMinerRotationDurationMultiplier().doubleValue()
            );
        }
        DwarvenCommissionsMacroFeature.itBelongsToAnotherPlayer.processTarget();
        return false;
    }

    public static void tryStartInitialHotmUpgrade(DwarvenCommissionsMacroFeature self) {
        HotmPlannerConfig config = (HotmPlannerConfig) DwarvenCommissionsMacroFeature.hotmPlannerSetting.getValue();
        if (self.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(config.getHotmPlan(), self.getHotmMinUpgrades().intValue())) {
            self.updateState(DwarvenCommissionsMacroFeature.Mode.UpgradeHotm);
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(config.getHotmPlan(), DwarvenCommissionsMacroFeature::resolveTargetInternal);
        } else {
            DwarvenCommissionsMacroFeature.fallbackEnabled = false;
            self.updateState(DwarvenCommissionsMacroFeature.Mode.Start);
        }
    }

    public static void checkHotmUpgradeBeforeGoTo(DwarvenCommissionsMacroFeature self) {
        HotmPlannerConfig config = (HotmPlannerConfig) DwarvenCommissionsMacroFeature.hotmPlannerSetting.getValue();
        if (self.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(config.getHotmPlan(), self.getHotmMinUpgrades().intValue())) {
            self.updateState(DwarvenCommissionsMacroFeature.Mode.UpgradeHotm);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, DwarvenCommissionsMacroFeature::resolveTargetPrimary);
        } else {
            self.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
        }
    }

    public static boolean needsEmissaryNpcTravel(DwarvenCommissionsMacroFeature self) {
        if (self.getUseGlobalEmissary()) {
            return false;
        }
        int idx = DwarvenCommissionsMacroFeature.primaryCount;
        return (idx < 2 || idx >= 6) && DwarvenCommissionsMacroFeature.currentMiningArea.isEmpty();
    }

    public static void performRodSwapIfConfigured(DwarvenCommissionsMacroFeature self, Function0 action) {
        if (DwarvenCommissionsMacroFeature.index != null) {
            int rodSlot = DwarvenCommissionsMacroFeature.index;
            HotbarSwapManager.invokeWithDefaults(
                HotbarSwapManager.INSTANCE,
                rodSlot,
                false,
                (Function0) () -> DwarvenCommissionsMacroFeature.resolveActionCallback(action),
                2,
                null
            );
        } else {
            action.invoke();
        }
    }

    public static BlockPos parseCustomSpotCoords(String str) {
        MatchResult match = DwarvenCommissionsMacroFeature.MATCH_PATTERN.matchEntire(str);
        if (match == null) {
            return null;
        }
        Destructured destructured = match.getDestructured();
        if (destructured == null) {
            return null;
        }
        List groupValues = destructured.getMatch().getGroupValues();
        return new BlockPos(
            Integer.parseInt((String) groupValues.get(1)),
            Integer.parseInt((String) groupValues.get(2)),
            Integer.parseInt((String) groupValues.get(3))
        );
    }

    public static boolean isMineableCandidateReachable(DwarvenCommissionsMacroFeature self, BlockPos pos) {
        if (DwarvenCommissionsMacroFeature.entryCache.getIfPresent(pos) != null) {
            return false;
        }
        double verticalDelta = (double) pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
        if (verticalDelta < -4.0 || verticalDelta > 3.0) {
            return false;
        }
        double reach = self.getReach().doubleValue();
        if (Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null
        ) == null) {
            return false;
        }
        return !self.getMovement() || MiningBlockScorer.isBlockReachableCached(pos, reach, DwarvenCommissionsMacroFeature.primaryEntryCache);
    }

    public static boolean isExpiredEntityCooldown(Entry entry) {
        LivingEntity key = (LivingEntity) entry.getKey();
        CooldownTimer timer = (CooldownTimer) entry.getValue();
        return !MobHeadTextureUtil.matchesEntityAlt(key) || CooldownTimer.hasElapsedWithDefaults(timer, false, 1, null);
    }

    public static boolean isMovedEntityPosition(Entry entry) {
        LivingEntity key = (LivingEntity) entry.getKey();
        Vec3 pos = (Vec3) entry.getValue();
        return !MobHeadTextureUtil.matchesEntityAlt(key) || key.position().distanceTo(pos) > 5.0;
    }

    public static boolean matchesEligibleMob(Function1 callback, LivingEntity entity) {
        return !DwarvenCommissionsMacroFeature.entryMap.containsKey(entity)
            && !DwarvenCommissionsMacroFeature.primaryEntryMap.containsKey(entity)
            && (Boolean) callback.invoke(entity)
            && !Objects.equals(entity.getItemBySlot(EquipmentSlot.CHEST).getItem(), Items.GOLDEN_CHESTPLATE);
    }

    public static int computeEntryPriority(Integer count) {
        if (count == null) {
            return 0;
        }
        return count > 0 ? -count : 1;
    }
}
