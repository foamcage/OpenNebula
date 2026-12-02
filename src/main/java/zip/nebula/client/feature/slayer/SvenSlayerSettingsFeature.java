package zip.nebula.client.feature.slayer;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.slayer.core.RevenantBoss;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;

public final class SvenSlayerSettingsFeature extends AbstractSlayerMacro implements FeatureBase {
    public static final SvenSlayerSettingsFeature INSTANCE = new SvenSlayerSettingsFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(SvenSlayerSettingsFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0),
        new PropertyReference1Impl(SvenSlayerSettingsFeature.class, "killPuppies", "getKillPuppies()Z", 0)
    };
    public static final SettingCategory svenSlayerSettingsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        SlayerModule.INSTANCE.getConfigManager(),
        "Sven Slayer Settings",
        null,
        2,
        null
    );
    public static final boolean enabled = true;
    public static final String[] stateTokens;
    public static final DropdownSetting returnRouteSelectorDelegate;
    public static final ToggleSetting killPuppiesSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Kill Puppies",
        "Whether to kill the puppies in the boss fight. Not recommended as it slows down killing boss.",
        SvenSlayerSettingsFeature::shouldSettingsReadySecondary,
        null,
        16,
        null
    );
    public static CombatPreset entry;
    public static Wolf wolf;
    public static final List items;
    public static List entriesList = CollectionsKt.emptyList();
    public static final List secondaryItems;
    public static final MeleeCombatStrategy jump = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(2.0, SvenSlayerSettingsFeature::isDisabled)
    );
    public static final BowWeaponHandler secondaryEntry = new BowWeaponHandler(
        new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
    );
    public static WitherImpactController witherImpactController = new WitherImpactController(null, 0, 3, null);

    static {
        stateTokens = new String[]{"Automatic", "Wolf (Ruins)", "Wolf (Dark Oak)", "Wolf (Savanna)", "Wolf (Jungle)"};
        returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(
            INSTANCE.getSettingCategory(),
            0,
            "Return Route",
            "Select the return route for the macro",
            stateTokens,
            SvenSlayerSettingsFeature::shouldSettingsReadyAlt,
            null,
            32,
            null
        );
        SpatialRegion[] primaryRegions = new SpatialRegion[]{
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-205, 90, 43), 15.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-227, 88, 28), 15.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-242, 88, 37), 15.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-275, 89, 73), 15.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-259, 89, 43), 10.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-270, 89, 50), 10.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-253, 88, 125), 15.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-234, 91, 125), 15.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-245, 93, 114), 4.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-206, 89, 114), 20.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-180, 81, 119), 40.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-171, 80, 64), 40.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-204, 89, 81), 4.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-245, 99, 85), 2.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-251, 97, 86), 2.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-247, 108, 85), 2.0),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-266, 110, 125), new BlockPos(-200, 56, 154))
        };
        items = CollectionsKt.listOf(primaryRegions);
        SpatialRegion[] secondaryRegions = new SpatialRegion[]{
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-244, 99, 84), 4.0),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-266, 110, 125), new BlockPos(-200, 56, 154))
        };
        secondaryItems = CollectionsKt.listOf(secondaryRegions);
    }

    public SvenSlayerSettingsFeature() {
        super(Wolf.class);
    }

    public static boolean isDisabled() {
        return false;
    }

    public static void updateSlayerSettings() {
        FireVeilController.INSTANCE.stopTask();
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to kill boss, retrying...");
    }

    public static void updateWolf(Wolf target) {
        if (!target.isBaby() && wolf == null) {
            FireVeilController.INSTANCE.stopTask();
            NebulaChatLogger.logText(INSTANCE.getMacroName(), "Killed boss?");
        } else {
            wolf = null;
        }
    }

    public static boolean canHandleWolf(Wolf boss, Wolf candidate) {
        return !Objects.equals(candidate, boss) && candidate.isBaby() && !MobHeadTextureUtil.matchesEntityPrimaryAlt(candidate);
    }

    public static boolean canHandleWolf(Wolf candidate) {
        EntityHitResult hitResult = RaycastUtil.raycastEntityDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            candidate.getEyePosition(),
            null,
            4,
            null
        );
        return hitResult != null && Objects.equals(hitResult.getEntity(), candidate);
    }

    public static boolean shouldSettingsReadySecondary() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSettingsReadyAlt() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    private boolean isHiddenForActiveQuest() {
        SlayerBossType activeBoss = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        return activeBoss != null && activeBoss != SlayerBossType.SvenPackmaster;
    }

    private int getReturnRouteSelector() {
        return ((Number) returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private boolean getKillPuppies() {
        return (Boolean) killPuppiesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return svenSlayerSettingsCategory;
    }

    @Override
    public List getSecondarySpawnPoints() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB
            ? secondaryItems
            : CollectionsKt.emptyList();
    }

    @Override
    public List getPrimarySpawnPoints() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB
            ? items
            : CollectionsKt.emptyList();
    }

    @Override
    public boolean prefersMeleeCombat() {
        return enabled;
    }

    @Override
    public CombatPreset getConfiguredReturnRoute() {
        int selected = this.getReturnRouteSelector();
        return selected == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(stateTokens[selected]);
    }

    @Override
    public CombatPreset getDefaultSlayerRoute() {
        return entry;
    }

    @Override
    public void resetSlayerBossState() {
        wolf = null;
    }

    @Override
    public boolean shouldTriggerSlayerFailsafe() {
        this.resetSlayerBossState();
        witherImpactController = new WitherImpactController(
            null,
            SlayerMainFeature.INSTANCE.getKillingBossOutOfManaWeaponSlot().intValue() - 1,
            1,
            null
        );
        SkyBlockProfileTracker.Stage stage = SkyBlockProfileTracker.INSTANCE.getEntry();
        if (stage == SkyBlockProfileTracker.Stage.HUB) {
            entry = SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Wolf (Ruins)");
        } else if (stage == SkyBlockProfileTracker.Stage.THE_PARK) {
            resolveParkDefaultRoute(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
        }
        return true;
    }

    private void resolveParkDefaultRoute(String area) {
        if (Objects.equals(area, "Howling Cave") || Objects.equals(area, "Dark Thicket")) {
            entry = SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Wolf (Dark Oak)");
        } else if (Objects.equals(area, "Savanna Woodland")) {
            entry = SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Wolf (Savanna)");
        } else if (Objects.equals(area, "Jungle Island")) {
            entry = SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Wolf (Jungle)");
        }
    }

    @Override
    public boolean isBossInAttackRange() {
        Wolf boss = (Wolf) this.getCurrentBossEntity();
        if (boss == null) {
            return false;
        }
        float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, boss.position(), null, 2, null).getYaw();
        return (this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss || RevenantBoss.INSTANCE.isMinibossEntity(boss))
            && this.isWithinSlayerArena(boss)
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.3, false, 0, 0.0, 0, null, 124, null);
    }

    @Override
    public boolean isBossDirectlyAttackable() {
        ArmorStand stand = SlayerBossEntityTracker.INSTANCE.getSecondaryArmorStand();
        if (stand == null) {
            return true;
        }
        Component customName = stand.getCustomName();
        if (customName == null) {
            return true;
        }
        String text = customName.getString();
        return text == null || (!text.contains("Calling the pups!") && !text.contains("Protected"));
    }

    @Override
    public void tickSlayerBossCombat() {
        Wolf boss = (Wolf) this.getCurrentBossEntity();
        if (boss == null || MobHeadTextureUtil.matchesEntityPrimaryAlt(boss)) {
            return;
        }

        Wolf target = selectCombatTarget(boss);
        if (target == null) {
            return;
        }

        boolean inAttackRange = this.isBossInAttackRange();
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(target);
        CombatStrategy strategy = selectBossCombatStrategy();
        RotationSettings rotationSettings = new RotationSettings(
            SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(),
            true
        );
        PathfindingEngine.SneakPolicy sneakPolicy = inAttackRange
            ? PathfindingEngine.SneakPolicy.ALWAYS
            : PathfindingEngine.SneakPolicy.DYNAMIC;
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            new WalkSettings(null, false, sneakPolicy, false, false, false, null, null, false, 0.0, null, 2043, null)
        );

        FireVeilController.INSTANCE.updateFB(
            combatTarget,
            new FireVeilController.CombatSettings(
                strategy,
                false,
                SlayerMainFeature.INSTANCE.getFireVeilUsage(),
                inAttackRange,
                rotationSettings,
                pathSettings,
                this.getSecondarySpawnPoints(),
                () -> SvenSlayerSettingsFeature.updateWolf(target),
                SvenSlayerSettingsFeature::updateSlayerSettings
            )
        );
    }

    private Wolf selectCombatTarget(Wolf boss) {
        if (!this.getKillPuppies()) {
            wolf = null;
            return boss;
        }

        Wolf currentPuppy = wolf;
        if (currentPuppy != null && !MobHeadTextureUtil.matchesEntityPrimaryAlt(currentPuppy)) {
            if (!JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, currentPuppy, false, false, false, null, 30, null)) {
                wolf = null;
                return null;
            }
            return currentPuppy;
        }

        Wolf nextPuppy = findNextPuppyTarget(boss);
        wolf = nextPuppy;
        return nextPuppy != null ? nextPuppy : boss;
    }

    private Wolf findNextPuppyTarget(Wolf boss) {
        AABB searchBox = boss.getBoundingBox().inflate(4.0);
        Sequence candidates = SequencesKt.filter(
            SequencesKt.filter(
                SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(searchBox), ActionCallback.INSTANCE),
                candidate -> SvenSlayerSettingsFeature.canHandleWolf(boss, (Wolf) candidate)
            ),
            candidate -> SvenSlayerSettingsFeature.canHandleWolf((Wolf) candidate)
        );

        Iterator iterator = candidates.iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        Wolf selected = (Wolf) iterator.next();
        float bestDistance = computeAimDistance(selected);
        while (iterator.hasNext()) {
            Wolf candidate = (Wolf) iterator.next();
            float distance = computeAimDistance(candidate);
            if (Float.compare(bestDistance, distance) < 0) {
                selected = candidate;
                bestDistance = distance;
            }
        }
        return selected;
    }

    private float computeAimDistance(Wolf target) {
        return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, target.getEyePosition(), null, 2, null)
            .computeDistance(Rotation.COMPANION.getRotationSecondary());
    }

    private CombatStrategy selectBossCombatStrategy() {
        return switch (SlayerMainFeature.INSTANCE.getKillingBossWeaponType()) {
            case 0 -> jump;
            case 1 -> secondaryEntry;
            case 2 -> witherImpactController;
            default -> throw new IllegalStateException("Invalid weapon type selected");
        };
    }

    @Override
    public double scoreSlayerCandidate(LivingEntity livingEntity, List list) {
        return this.resolveAmount((Wolf) livingEntity, list);
    }

    public double resolveAmount(Wolf wolfEntity, List list) {
        return -MobHeadTextureUtil.resolveDistanceForEntity(wolfEntity) / 5000.0;
    }

    @Override
    public boolean isValidSlayerMob(LivingEntity livingEntity) {
        return this.canHandleWolfSecondary((Wolf) livingEntity);
    }

    private boolean isAboveDeepDrop(Vec3 pos) {
        return RaycastUtil.raycastCombinedDefault(
            RaycastUtil.INSTANCE,
            pos,
            pos.add(0.0, -8.0, 0.0),
            0.0,
            0.0,
            null,
            false,
            false,
            null,
            252,
            null
        ).getType() == Type.MISS;
    }

    private boolean hasGroundSupport(Vec3 pos) {
        return !isAboveDeepDrop(pos)
            && !isAboveDeepDrop(PlayerSpatialUtil.offsetLeftDefault(pos, 0.0, 1, null))
            && !isAboveDeepDrop(PlayerSpatialUtil.offsetForwardDefault(pos, 0.0, 1, null))
            && !isAboveDeepDrop(PlayerSpatialUtil.offsetRightDefault(pos, 0.0, 1, null))
            && !isAboveDeepDrop(PlayerSpatialUtil.offsetBackwardDefault(pos, 0.0, 1, null));
    }

    private boolean failsRouteFilter(Wolf candidate) {
        CombatPreset route = this.resolveActiveSlayerRoute();
        if (route == null) {
            return false;
        }
        Predicate additionalFilter = route.getAdditionalFilter();
        return additionalFilter != null && !additionalFilter.test(candidate);
    }

    public boolean canHandleWolfSecondary(Wolf candidate) {
        if (candidate.isBaby() || candidate.getY() > 110.0 || !hasGroundSupport(candidate.position())) {
            return false;
        }
        if (failsRouteFilter(candidate)) {
            return false;
        }
        if (Math.abs(candidate.getY() - MinecraftAccessor.getPlayer().getY()) < 16.0) {
            return true;
        }
        return canHandleWolf(candidate);
    }

    public static final class ActionCallback implements Function1 {
        public static final ActionCallback INSTANCE = new ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof Wolf;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }
}
