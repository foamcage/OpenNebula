package zip.nebula.client.feature.slayer;

import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.TarantulaBoss;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
import zip.nebula.client.feature.slayer.tarantula.TarantulaCombatNavigator;
import zip.nebula.client.feature.slayer.tarantula.TarantulaEggScanner;
import zip.nebula.client.feature.slayer.tarantula.TarantulaMobScanner;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class TarantulaSlayerFeature extends AbstractSlayerMacro implements FeatureBase {
    public static final TarantulaSlayerFeature INSTANCE = new TarantulaSlayerFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "useFlamingFlay", "getUseFlamingFlay()Z", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "flayWholeFirstPhase", "getFlayWholeFirstPhase()Z", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "leftClickBow", "getLeftClickBow()Z", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "useGiantsSwordOnBats", "getUseGiantsSwordOnBats()Z", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "killBats", "getKillBats()Z", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "killNearbySpiders", "getKillNearbySpiders()Z", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "killMagmaCubes", "getKillMagmaCubes()Z", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "magmaCubeMaxDistance", "getMagmaCubeMaxDistance()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TarantulaSlayerFeature.class, "nearbyMobWeaponSlot", "getNearbyMobWeaponSlot()Ljava/lang/Number;", 0)
    };
    public static final boolean enabled = true;
    public static final SettingCategory tarantulaSlayerSettingsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        SlayerModule.INSTANCE.getConfigManager(),
        "Tarantula Slayer Settings",
        null,
        2,
        null
    );
    public static final String[] stateTokens;
    public static final DropdownSetting returnRouteSelectorDelegate;
    public static final ToggleSetting useFlamingFlaySetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Use Flaming Flay",
        "Use Flaming Flay / Soul Whip on the boss for Venomous stacking",
        TarantulaSlayerFeature::shouldSlayerReadyNext,
        null,
        16,
        null
    );
    public static final ToggleSetting flayWholeFirstPhaseSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Flay Whole First Phase",
        "Keep using Flay on the boss throughout the entire first phase once hatchlings have appeared, instead of only between hatchling waves",
        TarantulaSlayerFeature::shouldSlayerReadySecondary,
        null,
        16,
        null
    );
    public static final ToggleSetting leftClickBowSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Left Click Bow",
        "Also left-click when shooting hatchlings with the bow",
        TarantulaSlayerFeature::shouldSlayerReadyAlt,
        null,
        16,
        null
    );
    public static final ToggleSetting useGiantsSwordOnBatsSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Use Giant's Sword on Bats",
        "Use Giant's Sword ability on nearby bats during hatchlings",
        TarantulaSlayerFeature::shouldSlayerReadyBackup,
        null,
        16,
        null
    );
    public static final ToggleSetting killBatsSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Kill Bats",
        "Shoot bats near the boss during the hatchling phase",
        TarantulaSlayerFeature::shouldSlayerReady,
        null,
        16,
        null
    );
    public static final ToggleSetting killNearbySpidersSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Kill Nearby Spiders",
        "Kill nearby spiders between hatchling shots",
        TarantulaSlayerFeature::shouldSlayerReadyCustom,
        null,
        16,
        null
    );
    public static final ToggleSetting killMagmaCubesSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Kill Magma Cubes",
        "Swipe magma cubes that get too close during the fight",
        TarantulaSlayerFeature::shouldSlayerReadyFallback,
        null,
        16,
        null
    );
    public static final SliderSetting magmaCubeMaxDistanceSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        3,
        "Magma Cube Max Distance",
        "How close a magma cube has to be before targeting it",
        2,
        5,
        0,
        null,
        TarantulaSlayerFeature::shouldSlayerReadyPrevious,
        null,
        320,
        null
    );
    public static final SliderSetting nearbyMobWeaponSlotSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        0,
        "Mob Weapon Slot",
        "Hotbar slot for killing nearby mobs (0 = default mob weapon)",
        0,
        8,
        0,
        null,
        TarantulaSlayerFeature::shouldSlayerReadyExtra,
        null,
        320,
        null
    );

    public static final SpatialRegion extraEntry = SpatialRegion.FACTORY.boxBetweenBlocks(
        new BlockPos(-316, 47, -205),
        new BlockPos(-254, 84, -150)
    );
    public static final List items;
    public static final List secondaryEntriesList = CollectionsKt.emptyList();
    public static final List ITEMS = CollectionsKt.listOf(extraEntry);
    public static final long STATIONARY_BOSS_THRESHOLD = DurationKt.toDuration(1.75, DurationUnit.SECONDS);

    private static final TarantulaEggScanner eggScanner = new TarantulaEggScanner();
    private static final TarantulaCombatNavigator combatNavigator = new TarantulaCombatNavigator(() -> INSTANCE.getLeftClickBow());
    public static NoneKind secondaryEntry = NoneKind.None;
    private static LivingEntity trackedMagmaCube;
    private static Integer firstStageBossId;
    private static Vec3 lastBossMovedPos;
    private static ValueTimeMark bossStationarySince;
    private static boolean startedInCrimsonIsle;

    static {
        stateTokens = new String[]{
            "Automatic",
            "Spider (Spider Mound)",
            "Spider (Arachne's Burrow)",
            "Spider (Burning Desert)"
        };
        returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(
            INSTANCE.getSettingCategory(),
            0,
            "Return Route",
            "Select the return route for the macro",
            stateTokens,
            TarantulaSlayerFeature::shouldSlayerReadyExtended,
            null,
            32,
            null
        );
        SpatialRegion[] regions = new SpatialRegion[]{
            extraEntry,
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-217, 58, -304), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-183, 68, -283), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-384, 89, -225), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-178, 136, -297), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-188, 80, -346), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-147, 83, -335), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-303, 71, -318), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-300, 51, -254), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-275, 64, -272), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-272, 48, -291), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-348, 65, -202), 14.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-284, 49, -234), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-328, 50, -237), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-274, 100, -178), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-311, 69, -251), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-354, 73, -285), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-236, 51, -239), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-296, 37, -270), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-317, 69, -273), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-183, 51, -252), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-254, 57, -279), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-342, 122, -253), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-300, 50, -218), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-313, 58, -250), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-372, 89, -242), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-225, 70, -316), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-342, 89, -221), 5.0),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-355, 86, -21), 5.0)
        };
        items = CollectionsKt.listOf(regions);
    }

    public TarantulaSlayerFeature() {
        super(LivingEntity.class);
    }

    public static boolean shouldSlayerReady() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSlayerReadySecondary() {
        return INSTANCE.isHiddenForActiveQuest() || !INSTANCE.getUseFlamingFlay();
    }

    public static boolean shouldSlayerReadyAlt() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSlayerReadyBackup() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSlayerReadyCustom() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSlayerReadyFallback() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSlayerReadyPrevious() {
        return INSTANCE.isHiddenForActiveQuest() || !INSTANCE.getKillMagmaCubes();
    }

    public static boolean shouldSlayerReadyExtra() {
        return INSTANCE.isHiddenForActiveQuest() || (!INSTANCE.getKillNearbySpiders() && !INSTANCE.getKillMagmaCubes());
    }

    public static boolean shouldSlayerReadyNext() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static boolean shouldSlayerReadyExtended() {
        return INSTANCE.isHiddenForActiveQuest();
    }

    public static void updateKilledBoss() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Killed boss?");
    }

    public static void updateFailedKill() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to kill boss, retrying...");
    }

    private boolean isHiddenForActiveQuest() {
        SlayerBossType activeBoss = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        return activeBoss != null && activeBoss != SlayerBossType.TarantulaBroodfather;
    }

    private int getReturnRouteSelector() {
        return ((Number) returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private boolean getUseFlamingFlay() {
        return (Boolean) useFlamingFlaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getFlayWholeFirstPhase() {
        return (Boolean) flayWholeFirstPhaseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getLeftClickBow() {
        return (Boolean) leftClickBowSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean getUseGiantsSwordOnBats() {
        return (Boolean) useGiantsSwordOnBatsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean getKillBats() {
        return (Boolean) killBatsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private boolean getKillNearbySpiders() {
        return (Boolean) killNearbySpidersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private boolean getKillMagmaCubes() {
        return (Boolean) killMagmaCubesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private Number getMagmaCubeMaxDistance() {
        return (Number) magmaCubeMaxDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private Number getNearbyMobWeaponSlot() {
        return (Number) nearbyMobWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private int resolveEffectiveMobWeaponSlot() {
        int configured = this.getNearbyMobWeaponSlot().intValue();
        return configured > 0 ? configured - 1 : SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return tarantulaSlayerSettingsCategory;
    }

    @Override
    public boolean prefersMeleeCombat() {
        return enabled;
    }

    @Override
    public List getSecondarySpawnPoints() {
        return isInSpidersDen() ? ITEMS : CollectionsKt.emptyList();
    }

    @Override
    public List getPrimarySpawnPoints() {
        return isInSpidersDen() ? items : secondaryEntriesList;
    }

    private boolean isInSpidersDen() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.SPIDERS_DEN;
    }

    @Override
    public CombatPreset getConfiguredReturnRoute() {
        int selected = this.getReturnRouteSelector();
        return selected == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(stateTokens[selected]);
    }

    @Override
    public CombatPreset getDefaultSlayerRoute() {
        String label = startedInCrimsonIsle ? "Spider (Burning Desert)" : "Spider (Arachne's Burrow)";
        return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(label);
    }

    @Override
    public Integer getActiveWeaponSlot() {
        return TarantulaMobScanner.findShortbowSlot();
    }

    @Override
    public boolean supportsBossRecall() {
        return SlayerQuestTracker.INSTANCE.getCount() != 5 || isTierFiveFirstForm();
    }

    @Override
    public boolean usesDynamicReturnRoute() {
        return !isTierFiveFirstForm();
    }

    @Override
    public boolean allowsEarlyAbilityUse() {
        return !(SlayerQuestTracker.INSTANCE.getCount() == 5 && !isBossSecondStageEntity()) && super.allowsEarlyAbilityUse();
    }

    @Override
    public boolean canEngageSlayerCombat() {
        return !(SlayerQuestTracker.INSTANCE.getCount() == 5 && !isBossSecondStageEntity()) && super.canEngageSlayerCombat();
    }

    @Override
    public boolean shouldHoldSlayerPosition() {
        return SlayerQuestTracker.INSTANCE.getCount() != 5 || secondaryEntry == NoneKind.SecondStage;
    }

    @Override
    public boolean isBossDirectlyAttackable() {
        return secondaryEntry != NoneKind.Hatchlings;
    }

    private boolean isBossSecondStageEntity() {
        LivingEntity boss = this.getCurrentBossEntity();
        return boss != null && TarantulaBoss.INSTANCE.canHandleLivingEntity(boss);
    }

    private boolean isTierFiveFirstForm() {
        if (SlayerQuestTracker.INSTANCE.getCount() != 5) {
            return false;
        }
        LivingEntity boss = this.getCurrentBossEntity();
        return boss != null && !TarantulaBoss.INSTANCE.canHandleLivingEntity(boss);
    }

    @Override
    public boolean shouldTriggerSlayerFailsafe() {
        if (SlayerQuestTracker.INSTANCE.getCount() >= 3 && TarantulaMobScanner.findBowSlot() == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a bow in your hotbar for T3+ Tarantula!");
            return false;
        }
        if (this.getUseFlamingFlay() && TarantulaMobScanner.findFlaySlot() == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a Flaming Flay or Soul Whip in your hotbar for Use Flaming Flay!");
            return false;
        }

        combatNavigator.refreshWitherImpactController();
        startedInCrimsonIsle = SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE;
        secondaryEntry = NoneKind.None;
        firstStageBossId = null;
        eggScanner.resetForNewQuest();
        this.resetSlayerBossState();
        return true;
    }

    @Override
    public void resetSlayerBossState() {
        secondaryEntry = NoneKind.None;
        trackedMagmaCube = null;
        lastBossMovedPos = null;
        bossStationarySince = null;
        eggScanner.resetBossState();
        combatNavigator.resetBossState();
    }

    @Override
    public boolean isBossInAttackRange() {
        LivingEntity boss = this.getCurrentBossEntity();
        if (boss == null) {
            return false;
        }
        float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, boss.position(), null, 2, null).getYaw();
        return this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss
            && MinecraftAccessor.getPlayer().onGround()
            && this.isWithinSlayerArena(boss)
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.3, false, 0, 0.0, 0, null, 124, null);
    }

    @Override
    public double scoreSlayerCandidate(LivingEntity candidate, List list) {
        boolean isMiniboss = SlayerMinibossTracker.INSTANCE.getEntriesList().contains(candidate)
            || TarantulaBoss.INSTANCE.isMinibossEntity(candidate);
        if (!isMiniboss) {
            return 0.0;
        }
        boolean avoidMiniboss = SlayerQuestTracker.INSTANCE.getCountSecondary() < 80
            || SlayerQuestTracker.INSTANCE.getCount() == 5;
        return avoidMiniboss ? -30.0 : 30.0;
    }

    @Override
    public boolean isValidSlayerMob(LivingEntity candidate) {
        return TarantulaMobScanner.isValidSlayerMob(candidate, extraEntry, SlayerQuestTracker.INSTANCE.getCount());
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.getCurrentSlayerPhase() != AbstractSlayerMacro.Phase.FightBoss) {
            return;
        }
        String text = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!text.contains(":")
            && text.contains("You need to kill the Broodfather's hatchlings before it can be damaged again!")
            && secondaryEntry != NoneKind.Hatchlings) {
            triggerHatchlingPhase("chat");
        }
    }

    @Subscribe
    public final void onSecondaryEntityAttack(PlayerInteractionEvent.SecondaryEntityAttack event) {
        if (SlayerQuestTracker.INSTANCE.getCount() != 5) {
            return;
        }
        LivingEntity target = event.getTargetEntity();
        if (target == null || TarantulaBoss.INSTANCE.canHandleLivingEntity(target)) {
            return;
        }
        if (firstStageBossId != null && firstStageBossId.intValue() == target.getId()) {
            return;
        }
        NebulaChatLogger.logText(this.getMacroName(), "T5 boss first form killed, entering second stage");
        event.cancel();
        SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
        firstStageBossId = target.getId();
        secondaryEntry = NoneKind.SecondStage;
    }

    @Subscribe
    public final void onExtendedVariant(PlayerInteractionEvent.ExtendedVariant event) {
        firstStageBossId = null;
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        if (this.getCurrentSlayerPhase() != AbstractSlayerMacro.Phase.FightBoss
            || !Objects.equals(changed.getNewState().getBlock(), Blocks.COBWEB)) {
            return;
        }
        LivingEntity boss = this.getCurrentBossEntity();
        if (boss == null || !eggScanner.isWebNearBoss(boss, changed.getPos())) {
            return;
        }

        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        if (eggScanner.getLastWebPlacedTick() != gameTime) {
            NebulaChatLogger.logText(this.getMacroName(), "Webs placed near boss at " + changed.getPos());
        }
        eggScanner.setLastWebPlacedTick(gameTime);
        if (secondaryEntry != NoneKind.Hatchlings && isBossStationaryLongEnough()) {
            triggerHatchlingPhase("boss stationary + cobweb");
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        eggScanner.renderTrackedEggs(event);
    }

    private void triggerHatchlingPhase(String reason) {
        secondaryEntry = NoneKind.Hatchlings;
        eggScanner.enterHatchlingPhase(this.getMacroName(), reason);
    }

    @Override
    public void tickSlayerBossCombat() {
        updateBossStationaryTimer();
        checkCobwebHatchlingTrigger();
        TarantulaSlayerContract contract = selectCombatContract();
        if (contract instanceof TarantulaSlayerContract.FinishHatchlingSpec) {
            secondaryEntry = NoneKind.None;
        }
        combatNavigator.updateContractTransitionAndWeaponSlot(contract, resolveContractWeaponSlot(contract), this.getMacroName());
        combatNavigator.executeContract(
            contract,
            eggScanner,
            this.isBossInAttackRange(),
            this.getSecondarySpawnPoints(),
            resolveEffectiveMobWeaponSlot(),
            this.getMacroName(),
            TarantulaSlayerFeature::updateKilledBoss,
            TarantulaSlayerFeature::updateFailedKill
        );
    }

    private void updateBossStationaryTimer() {
        LivingEntity boss = this.getCurrentBossEntity();
        if (boss == null) {
            return;
        }
        Vec3 currentPos = boss.position();
        if (lastBossMovedPos == null
            || currentPos.y != lastBossMovedPos.y
            || WorldUtils.horizontalDistance(currentPos, lastBossMovedPos) > 0.75) {
            lastBossMovedPos = currentPos;
            bossStationarySince = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
    }

    private boolean isBossStationaryLongEnough() {
        if (bossStationarySince == null) {
            return false;
        }
        long unboxed = KotlinStdlib.valueTimeMarkUnbox(bossStationarySince);
        return KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(unboxed), STATIONARY_BOSS_THRESHOLD) >= 0;
    }

    private void checkCobwebHatchlingTrigger() {
        if (secondaryEntry == NoneKind.Hatchlings || eggScanner.getLastWebPlacedTick() < 0L) {
            return;
        }
        LivingEntity boss = this.getCurrentBossEntity();
        if (boss != null && isBossStationaryLongEnough() && eggScanner.hasNearbyCobweb(boss)) {
            eggScanner.setLastWebPlacedTick(MinecraftAccessor.getLevel().getGameTime());
            triggerHatchlingPhase("boss stationary + cobweb nearby");
        }
    }

    private TarantulaSlayerContract selectCombatContract() {
        LivingEntity boss = this.getCurrentBossEntity();
        if (boss == null || MobHeadTextureUtil.matchesEntityPrimaryAlt(boss)) {
            return TarantulaSlayerContract.DoNothingSpec.INSTANCE;
        }

        LivingEntity magmaCube = selectNearbyMagmaCube(boss);
        if (magmaCube != null) {
            return new TarantulaSlayerContract.ClearNearbyMob(magmaCube);
        }
        if (secondaryEntry == NoneKind.Hatchlings) {
            return selectHatchlingContract(boss);
        }
        if (this.getUseFlamingFlay()
            && this.getFlayWholeFirstPhase()
            && eggScanner.hasEnteredHatchlingsOnce()
            && !isBossSecondStageEntity()) {
            return new TarantulaSlayerContract.FlamingFlayBoss(boss);
        }
        return new TarantulaSlayerContract.PressureBoss(boss);
    }

    private LivingEntity selectNearbyMagmaCube(LivingEntity boss) {
        if (!this.getKillMagmaCubes()) {
            return null;
        }
        LivingEntity current = trackedMagmaCube;
        if (current != null
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(current)
            && current.distanceTo(MinecraftAccessor.getPlayer()) <= 6.0) {
            return current;
        }
        trackedMagmaCube = TarantulaMobScanner.findClosestMagmaCube(this.getMagmaCubeMaxDistance().doubleValue(), boss);
        return trackedMagmaCube;
    }

    private TarantulaSlayerContract selectHatchlingContract(LivingEntity boss) {
        eggScanner.scanEggsAboveBoss(boss);
        eggScanner.updateEggDamageTracking(TarantulaMobScanner.findBowSlot());
        List<?> aliveEggs = eggScanner.getAliveTrackedEggs();
        Bat nearbyBat = (this.getUseGiantsSwordOnBats() || this.getKillBats())
            ? TarantulaMobScanner.findClosestBatByAim(boss)
            : null;
        boolean canSlamBats = nearbyBat != null
            && this.getUseGiantsSwordOnBats()
            && combatNavigator.isGiantsSwordOffCooldown()
            && TarantulaMobScanner.findGiantsSwordSlot() != null;

        if (!aliveEggs.isEmpty()) {
            if (aliveEggs.size() >= 2 && canSlamBats) {
                return new TarantulaSlayerContract.GiantsSwordBats(boss);
            }
            return new TarantulaSlayerContract.ShootHatchlings(aliveEggs);
        }
        if (eggScanner.hasTrackedEggs()) {
            return TarantulaSlayerContract.FinishHatchlingSpec.INSTANCE;
        }

        long elapsedTicks = MinecraftAccessor.getLevel().getGameTime() - eggScanner.getHatchlingPhaseStartTick();
        if (elapsedTicks > 120L) {
            NebulaChatLogger.logText(this.getMacroName(), "No eggs " + elapsedTicks + " ticks into the hatchling phase, leaving it");
            return TarantulaSlayerContract.FinishHatchlingSpec.INSTANCE;
        }
        if (elapsedTicks >= 40L) {
            return new TarantulaSlayerContract.WaitForEggSpin(boss);
        }
        if (canSlamBats) {
            return new TarantulaSlayerContract.GiantsSwordBats(boss);
        }
        if (this.getKillNearbySpiders()) {
            LivingEntity spider = TarantulaMobScanner.findClosestSpider(boss);
            if (spider != null) {
                return new TarantulaSlayerContract.ClearNearbyMob(spider);
            }
        }
        if (nearbyBat != null && this.getKillBats() && !this.getUseFlamingFlay()) {
            return new TarantulaSlayerContract.KillBat(nearbyBat);
        }
        return this.getUseFlamingFlay()
            ? new TarantulaSlayerContract.FlamingFlayBoss(boss)
            : new TarantulaSlayerContract.WaitForEggSpin(boss);
    }

    private Integer resolveContractWeaponSlot(TarantulaSlayerContract contract) {
        return switch (contract) {
            case TarantulaSlayerContract.PressureBoss _, TarantulaSlayerContract.FinishHatchlingSpec _ ->
                SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
            case TarantulaSlayerContract.ClearNearbyMob _ -> resolveEffectiveMobWeaponSlot();
            case TarantulaSlayerContract.KillBat _,
                TarantulaSlayerContract.ShootHatchlings _,
                TarantulaSlayerContract.WaitForEggSpin _ -> TarantulaMobScanner.findBowSlot();
            case TarantulaSlayerContract.FlamingFlayBoss _ -> TarantulaMobScanner.findFlaySlot();
            case TarantulaSlayerContract.GiantsSwordBats _ -> TarantulaMobScanner.findGiantsSwordSlot();
            case null, default -> null;
        };
    }

    public enum NoneKind {
        None,
        Hatchlings,
        SecondStage;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
