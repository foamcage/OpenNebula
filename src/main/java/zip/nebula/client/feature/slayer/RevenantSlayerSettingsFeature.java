package zip.nebula.client.feature.slayer;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.EntityHitResult;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.WolfSlayerCaveZones;
import zip.nebula.client.feature.slayer.core.WolfSlayerNavigation;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

public final class RevenantSlayerSettingsFeature extends AbstractSlayerMacro implements FeatureBase {
    public static final RevenantSlayerSettingsFeature INSTANCE = new RevenantSlayerSettingsFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(RevenantSlayerSettingsFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0),
        new PropertyReference1Impl(RevenantSlayerSettingsFeature.class, "dodgeTnt", "getDodgeTnt()Z", 0),
        new PropertyReference1Impl(RevenantSlayerSettingsFeature.class, "useSwordOfTheShredded", "getUseSwordOfTheShredded()Z", 0)
    };
    public static final SettingCategory revenantSlayerSettingsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        SlayerModule.INSTANCE.getConfigManager(),
        "Revenant Slayer Settings",
        null,
        2,
        null
    );
    public static final boolean enabled = true;
    public static final SlayerFootworkController footworkTookThe = new SlayerFootworkController(INSTANCE.getMacroName());
    public static final List items;
    public static final String[] stateTokens;
    public static final DropdownSetting returnRouteSelectorDelegate;
    public static final ToggleSetting dodgeTntSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Dodge TNT",
        "Walks out of the Atoned Horror's TNT circles before the TNT lands, and keeps hitting it on the way (Tier V).",
        RevenantSlayerSettingsFeature::shouldSettingsReadySecondary,
        null,
        16,
        null
    );
    public static final ToggleSetting useSwordOfTheShreddedSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Use Sword of the Shredded",
        "Automatically uses right click of the Sword of the Shredded during boss fight.",
        RevenantSlayerSettingsFeature::shouldSettingsReadyAlt,
        null,
        16,
        null
    );
    public static boolean active;
    public static final InputController.CpsClicker entry = new InputController.CpsClicker(4, 7);
    public static final MeleeCombatStrategy jump = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(
            2.0,
            RevenantSlayerSettingsFeature::shouldSettingsReady,
            RevenantSlayerSettingsFeature::isDisabled
        )
    );
    public static final BowWeaponHandler secondaryEntry = new BowWeaponHandler(
        new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
    );
    public static WitherImpactController witherImpactController = new WitherImpactController(null, 0, 3, null);
    public static final List ITEMS = CollectionsKt.listOf(
        SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-187, 66, -105), 10.0)
    );

    static {
        Collection baseSubscribers = INSTANCE.getBaseEventSubscribers();
        items = CollectionsKt.plus(baseSubscribers, CollectionsKt.listOf(new Object[]{WolfSlayerCaveZones.INSTANCE, footworkTookThe}));
        stateTokens = new String[]{"Automatic", "Zombie (Graveyard)", "Zombie (Crypts)"};
        returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(
            INSTANCE.getSettingCategory(),
            0,
            "Return Route",
            "Select the return route for the macro",
            stateTokens,
            RevenantSlayerSettingsFeature::shouldSettingsReadyExtra,
            null,
            32,
            null
        );
    }

    public RevenantSlayerSettingsFeature() {
        super(Zombie.class);
    }

    public static void updateFailedKill() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to kill boss, retrying...");
    }

    public static void updateKilledBoss() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Killed boss?");
    }

    public static boolean shouldSettingsReady() {
        return INSTANCE.isBossInAttackRange();
    }

    public static boolean shouldSettingsReadySecondary() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSettingsReadyAlt() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSettingsReadyExtra() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean isDisabled() {
        return false;
    }

    private boolean isHiddenForActiveQuest() {
        SlayerBossType activeBoss = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        return activeBoss != null && activeBoss != SlayerBossType.RevenantHorror;
    }

    private int getReturnRouteSelector() {
        return ((Number) returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    public final boolean getDodgeTnt() {
        return (Boolean) dodgeTntSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final boolean getUseSwordOfTheShredded() {
        return (Boolean) useSwordOfTheShreddedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final SlayerFootworkController getFootworkTookThe() {
        return footworkTookThe;
    }

    public final boolean isSettingsReady() {
        return this.getDodgeTnt()
            && SlayerQuestTracker.INSTANCE.getCount() == 5
            && this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return revenantSlayerSettingsCategory;
    }

    @Override
    public List getEventSubscribers() {
        return items;
    }

    @Override
    public List getSecondarySpawnPoints() {
        return ITEMS;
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
        String label = active ? "Zombie (Crypts)" : "Zombie (Graveyard)";
        return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(label);
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (!(receive.getPacket() instanceof ClientboundLevelParticlesPacket particlePacket)) {
            return;
        }
        ParticleType type = particlePacket.getParticle().getType();
        if (Objects.equals(type, ParticleTypes.EXPLOSION) || Objects.equals(type, ParticleTypes.EXPLOSION_EMITTER)) {
            receive.cancel();
        }
    }

    @Override
    public void onFullPause() {
        super.onFullPause();
        WolfSlayerNavigation.INSTANCE.updatePosition();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        WolfSlayerNavigation.INSTANCE.updatePosition();
    }

    @Override
    public void resetSlayerBossState() {
        WolfSlayerNavigation.INSTANCE.updatePosition();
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
        active = StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Crypts", false);
        NebulaChatLogger.logText(this.getMacroName(), "Starting in crypt: " + active);
        return true;
    }

    @Override
    public boolean isBossInAttackRange() {
        Zombie boss = (Zombie) this.getCurrentBossEntity();
        if (boss == null) {
            return false;
        }
        float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, boss.position(), null, 2, null).getYaw();
        return !INSTANCE.shouldUseSupportItem(boss)
            && INSTANCE.isWithinSlayerArena(boss)
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.3, false, 0, 0.0, 0, null, 124, null);
    }

    @Override
    public boolean isBossDirectlyAttackable() {
        return !this.isSettingsReady()
            || WolfSlayerCaveZones.INSTANCE.resolveSecondaryItems(
                MinecraftAccessor.getPlayer().getBoundingBox().inflate(2.0, 0.0, 2.0)
            ) == null;
    }

    @Override
    public void tickSlayerBossCombat() {
        Zombie boss = (Zombie) this.getCurrentBossEntity();
        if (boss == null || MobHeadTextureUtil.matchesEntityPrimaryAlt(boss)) {
            return;
        }

        boolean dodgingTnt = this.isSettingsReady() && WolfSlayerNavigation.INSTANCE.canHandleLivingEntity(boss);
        tryUseSwordOfTheShredded(boss);

        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(boss);
        CombatStrategy strategy = selectBossCombatStrategy();
        RotationSettings rotationSettings = new RotationSettings(
            SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(),
            true
        );
        FireVeilController.INSTANCE.updateFB(
            combatTarget,
            new FireVeilController.CombatSettings(
                strategy,
                false,
                SlayerMainFeature.INSTANCE.getFireVeilUsage(),
                dodgingTnt,
                this.isBossInAttackRange(),
                rotationSettings,
                this.getSecondarySpawnPoints(),
                RevenantSlayerSettingsFeature::updateKilledBoss,
                RevenantSlayerSettingsFeature::updateFailedKill
            )
        );
    }

    private void tryUseSwordOfTheShredded(Zombie boss) {
        if (!this.getUseSwordOfTheShredded() || ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            return;
        }
        String heldItemId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem());
        if (!heldItemId.contains("OF_THE_SHREDDED") || MinecraftAccessor.getPlayer().isUsingItem()) {
            return;
        }

        EntityHitResult hitResult = RaycastUtil.raycastEntityByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.COMPANION.getRotationSecondary(),
            5.0,
            null,
            8,
            null
        );
        if (hitResult != null && Objects.equals(hitResult.getEntity(), boss) && entry.tickRightClick()) {
            NebulaChatLogger.logText(this.getMacroName(), "Using Sword of the Shredded on boss");
        }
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
        return this.resolveAmount((Zombie) livingEntity, list);
    }

    public double resolveAmount(Zombie zombie, List list) {
        return 0.0;
    }

    @Override
    public boolean isValidSlayerMob(LivingEntity livingEntity) {
        return this.shouldActive((Zombie) livingEntity);
    }

    public boolean shouldActive(Zombie zombie) {
        int routeSelector = this.getReturnRouteSelector();
        boolean inCryptMode = (routeSelector == 0 && active) || routeSelector == 2;
        double maxHealth = MobHeadTextureUtil.resolveDistanceForEntityPrimary(zombie);
        if (inCryptMode) {
            return maxHealth >= 2000.0 && zombie.getY() <= 62.0;
        }
        return maxHealth >= 50.0 && maxHealth <= 500.0;
    }
}
