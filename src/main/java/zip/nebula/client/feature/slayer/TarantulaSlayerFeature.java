package zip.nebula.client.feature.slayer;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.TarantulaBoss;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
public final class TarantulaSlayerFeature extends AbstractSlayerMacro implements FeatureBase {

    public static final TarantulaSlayerFeature INSTANCE = new TarantulaSlayerFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(TarantulaSlayerFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "useFlamingFlay", "getUseFlamingFlay()Z", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "flayWholeFirstPhase", "getFlayWholeFirstPhase()Z", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "leftClickBow", "getLeftClickBow()Z", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "useGiantsSwordOnBats", "getUseGiantsSwordOnBats()Z", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "killBats", "getKillBats()Z", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "killNearbySpiders", "getKillNearbySpiders()Z", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "killMagmaCubes", "getKillMagmaCubes()Z", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "magmaCubeMaxDistance", "getMagmaCubeMaxDistance()Ljava/lang/Number;", 0), new PropertyReference1Impl(TarantulaSlayerFeature.class, "nearbyMobWeaponSlot", "getNearbyMobWeaponSlot()Ljava/lang/Number;", 0) };

    public static final boolean enabled = true;

    public static final KeyMovementController entry = new KeyMovementController();

    public static final Color color = new Color(255, 255, 255);

    public static final Regex MATCH_PATTERN = new Regex("(\\d+)s (\\d+)/(\\d+)");

    public static final float[] factorArray;

    public static final Set entries;

    public static final SettingCategory tarantulaSlayerSettingsCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Tarantula Slayer Settings", null, 2, null);

    public static final String[] stateTokens;

    public static final DropdownSetting returnRouteSelectorDelegate;

    public static final ToggleSetting useFlamingFlaySetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Use Flaming Flay", "Use Flaming Flay / Soul Whip on the boss for Venomous stacking", ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyNext), null, 16, null);

    public static final ToggleSetting flayWholeFirstPhaseSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Flay Whole First Phase", "Keep using Flay on the boss throughout the entire first phase once hatchlings have appeared, instead of only between hatchling waves", ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadySecondary), null, 16, null);

    public static final ToggleSetting leftClickBowSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Left Click Bow", "Also left-click when shooting hatchlings with the bow", ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyAlt), null, 16, null);

    public static final ToggleSetting useGiantsSwordOnBatsSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Use Giant's Sword on Bats", "Use Giant's Sword ability on nearby bats during hatchlings", ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyBackup), null, 16, null);

    public static final ToggleSetting killBatsSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Kill Bats", "Shoot bats near the boss during the hatchling phase", ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReady), null, 16, null);

    public static final ToggleSetting killNearbySpidersSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Kill Nearby Spiders", "Kill nearby spiders between hatchling shots", ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyCustom), null, 16, null);

    public static final ToggleSetting killMagmaCubesSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Kill Magma Cubes", "Swipe magma cubes that get too close during the fight", ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyFallback), null, 16, null);

    public static final SliderSetting magmaCubeMaxDistanceSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), 3, "Magma Cube Max Distance", "How close a magma cube has to be before targeting it", 2, 5, 0, null, ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyPrevious), null, 320, null);

    public static final SliderSetting nearbyMobWeaponSlotSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), 0, "Mob Weapon Slot", "Hotbar slot for killing nearby mobs (0 = default mob weapon)", 0, 8, 0, null, ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyExtra), null, 320, null);

    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));

    public static TarantulaSlayerFeature.NoneKind secondaryEntry = TarantulaSlayerFeature.NoneKind.None;

    public static final Set trackedSet = new LinkedHashSet();

    public static KClass kClass;

    public static Integer count;

    public static LivingEntity livingEntity;

    public static long TIMESTAMP = -1L;

    public static boolean active;

    public static long timestamp;

    public static Integer secondaryCount;

    public static Vec3 position;

    public static ValueTimeMark valueTimeMark;

    public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(1.75, DurationUnit.SECONDS);

    public static ArmorStand armorStand;

    public static final ArrayList entriesList = new ArrayList();

    public static final HashMap entriesMap = new HashMap();

    public static final HashMap secondaryEntriesMap = new HashMap();

    public static int COMPOSE_STABILITY = 1;

    public static Integer altCount;

    public static boolean secondaryActive;

    public static RotationHandle altEntry;

    public static RotationHandle fallbackEntry;

    public static CooldownTimer SECONDARY_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(0.5, DurationUnit.SECONDS));

    public static boolean secondaryEnabled = true;

    public static final SpatialRegion extraEntry = SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-316, 47, -205), new BlockPos(-254, 84, -150));

    public static final List items;

    public static final List secondaryEntriesList = CollectionsKt.emptyList();

    public static final List ITEMS = CollectionsKt.listOf(extraEntry);

    public static List altEntriesList = CollectionsKt.emptyList();

    public static boolean altActive;

    public static final StrafeCombatStrategy auxEntry = new StrafeCombatStrategy(new StrafeCombatStrategy.FlayWeaponSettings(2.0, ((kotlin.jvm.functions.Function1) livingEntity -> TarantulaSlayerFeature.canHandleLivingEntity((LivingEntity) livingEntity))));

    public static final BowWeaponHandler extendedEntry;

    public static final MeleeCombatStrategy jump = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::isDisabled)));

    public static final BowWeaponHandler deferredEntry = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null));

    public static WitherImpactController witherImpactController = new WitherImpactController(null, 0, 3, null);

    public static final BowWeaponHandler pendingEntry = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null));

    public static final MeleeCombatStrategy secondaryJump = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::isDisabledSecondary)));

    public static final Set secondaryEntries;

    public static final Set altEntries;

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final boolean shouldSlayerReady() {
        return INSTANCE.shouldSlayerReadyDeferred();
    }

    private void updateEntry(TarantulaSlayerContract contract) {
        if (!(contract instanceof TarantulaSlayerContract.WaitForEggSpin)) {
            this.updateAltEntry();
        }
        if (!(contract instanceof TarantulaSlayerContract.GiantsSwordBats)) {
            this.updateFallbackEntry();
        }
        switch ((Object) (contract)) {
           case TarantulaSlayerContract.PressureBoss _ -> {
      this.updateLivingEntity(((TarantulaSlayerContract.PressureBoss) contract).getBoss());
           }
           case TarantulaSlayerContract.ShootHatchlings _ -> {
      this.updateItems(((TarantulaSlayerContract.ShootHatchlings) contract).getHatchlings());
           }
           case TarantulaSlayerContract.KillBat _ -> {
      this.updateBat(((TarantulaSlayerContract.KillBat) contract).getBat());
           }
           case TarantulaSlayerContract.ClearNearbyMob _ -> {
      this.updateLivingEntityExtra(((TarantulaSlayerContract.ClearNearbyMob) contract).getMob());
           }
           case TarantulaSlayerContract.WaitForEggSpin _ -> {
      this.updateLivingEntityAlt(((TarantulaSlayerContract.WaitForEggSpin) contract).getBoss());
           }
           case TarantulaSlayerContract.FlamingFlayBoss _ -> {
      this.updateLivingEntitySecondary(((TarantulaSlayerContract.FlamingFlayBoss) contract).getBoss());
           }
           case TarantulaSlayerContract.GiantsSwordBats _ -> {
      this.updateLivingEntityFallback(((TarantulaSlayerContract.GiantsSwordBats) contract).getBoss());
           }
           case TarantulaSlayerContract.FinishHatchlingSpec _ -> {
      this.clearStateSecondary();
           }
           case TarantulaSlayerContract.DoNothingSpec _ -> {

           }
           case null, default -> {
      throw new NoWhenBranchMatchedException();
           }
        }
    }

    @Override
    public boolean supportsBossRecall() {
        return SlayerQuestTracker.INSTANCE.getCount() != 5 || this.shouldSlayerReadyCached();
    }

    public static final boolean shouldSlayerReadySecondary() {
        return INSTANCE.shouldSlayerReadyDeferred() || !INSTANCE.getUseFlamingFlay();
    }

    @Override
    public boolean allowsEarlyAbilityUse() {
        return !(SlayerQuestTracker.INSTANCE.getCount() == 5 && !this.shouldSlayerReadyPending()) && (super.allowsEarlyAbilityUse());
    }

    @Override
    public boolean canEngageSlayerCombat() {
        return !(SlayerQuestTracker.INSTANCE.getCount() == 5 && !this.shouldSlayerReadyPending()) && (super.canEngageSlayerCombat());
    }

    @Override
    public List getSecondarySpawnPoints() {
        return this.shouldSlayerReadyLatest() ? ITEMS : CollectionsKt.emptyList();
    }

    private boolean getKillBats() {
        return (Boolean) killBatsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    @Override
    public List getPrimarySpawnPoints() {
        return this.shouldSlayerReadyLatest() ? items : secondaryEntriesList;
    }

    private Integer resolveCount(ArmorStand armorStand2) {
        MatchResult match = this.resolveMatchResult(armorStand2);
        if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
                String str = (String) groups.get(2);
                if (str != null) {
                    return StringsKt.toIntOrNull(str);
                }
            }
        }
        return null;
    }

    @Override
    public boolean isBossInAttackRange() {
        LivingEntity currentBossEntity = this.getCurrentBossEntity();
        if (currentBossEntity == null) {
            return false;
        } else {
            LivingEntity livingEntity2 = currentBossEntity;
            return (this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss && MinecraftAccessor.getPlayer().onGround() && this.isWithinSlayerArena(livingEntity2)) && (JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity2.position(), null, 2, null).getYaw(), 0.3, false, 0, 0.0, 0, null, 124, null));
        }
    }

    public static final void recordSecondaryTimeout(ArmorStand armorStand2) {
        if (SECONDARY_TIMEOUT_DURATION.hasElapsed(true)) {
            entriesList.add(new TarantulaSlayerFeature.EntitySnapshot(armorStand2, MinecraftAccessor.getLevel().getGameTime()));
        }
    }

    private boolean getKillMagmaCubes() {
        return (Boolean) killMagmaCubesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (!str.contains(":")) {
                if (str.contains("You need to kill the Broodfather's hatchlings before it can be damaged again!") && secondaryEntry != TarantulaSlayerFeature.NoneKind.Hatchlings) {
                    this.updateHatchlingPhase("chat");
                }
            }
        }
    }

    @Override
    public boolean prefersMeleeCombat() {
        return enabled;
    }

    public static final boolean shouldSlayerReadyAlt() {
        return INSTANCE.shouldSlayerReadyDeferred();
    }

    public static final boolean shouldSlayerReadyFallback() {
        return INSTANCE.shouldSlayerReadyDeferred();
    }

    private TarantulaSlayerContract resolveEntry() {
        LivingEntity currentBossEntity = this.getCurrentBossEntity();
        if (currentBossEntity == null) {
            return TarantulaSlayerContract.DoNothingSpec.INSTANCE;
        } else {
            LivingEntity livingEntity2 = currentBossEntity;
            if (MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity2)) {
                return TarantulaSlayerContract.DoNothingSpec.INSTANCE;
            } else {
                if (this.getKillMagmaCubes()) {
                    LivingEntity livingEntity3 = livingEntity;
                    if (livingEntity3 != null && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity3) && (double) livingEntity3.distanceTo(MinecraftAccessor.getPlayer()) <= 6.0) {
                        return new TarantulaSlayerContract.ClearNearbyMob(livingEntity3);
                    }
                    livingEntity = null;
                    LivingEntity livingEntity4 = this.resolveLivingEntity();
                    if (livingEntity4 != null) {
                        livingEntity = livingEntity4;
                        return new TarantulaSlayerContract.ClearNearbyMob(livingEntity4);
                    }
                }
                if (secondaryEntry == TarantulaSlayerFeature.NoneKind.Hatchlings) {
                    return this.resolveEntry(livingEntity2);
                } else {
                    return this.getUseFlamingFlay() && this.getFlayWholeFirstPhase() && active && !this.shouldSlayerReadyPending() ? new TarantulaSlayerContract.FlamingFlayBoss(livingEntity2) : new TarantulaSlayerContract.PressureBoss(livingEntity2);
                }
            }
        }
    }

    public static final boolean isSupported() {
        return true;
    }

    private int resolveCountAlt(String str) {
        return Objects.equals(str, "MOSQUITO_BOW") ? 3 : (Objects.equals(str, "SCORPION_BOW") ? 2 : 1);
    }

    @Override
    public Integer getActiveWeaponSlot() {
        Integer intVal = this.findCount();
        if (intVal == null) {
            return null;
        } else {
            int idx = intVal;
            Integer intVal2 = idx;
            int index = intVal2.intValue();
            Iterable iterable = SkyBlockItemUtils.resolveItems(MinecraftAccessor.getPlayer().getInventory().getItem(index));
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String str = (String) obj;
                    if (NebulaRuntime.parseTextSecondary(str).contains("Shortbow")) {
                        flag = true;
                        break;
                    }
                }
            }
            return flag ? intVal2 : null;
        }
    }

    private void updateAltEntry() {
        if (altEntry != null) {
            altEntry.processTarget();
        }
        altEntry = null;
    }

    private void updateTarantulaSlayer() {
        LivingEntity currentBossEntity = this.getCurrentBossEntity();
        if (currentBossEntity != null) {
            LivingEntity livingEntity2 = currentBossEntity;
            Vec3 vec2 = position;
            Vec3 vec3 = livingEntity2.position();
            if (vec2 == null || vec3.y != vec2.y || WorldUtils.horizontalDistance(vec3, vec2) > 0.75) {
                position = vec3;
                valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            }
        }
    }

    public static final void updateKilledBoss() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Killed boss?");
    }

    private void updateLivingEntity(LivingEntity livingEntity2) {
        boolean isBossInAttackRange = this.isBossInAttackRange();
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(livingEntity2);
        CombatStrategy combatStrategy = switch(SlayerMainFeature.INSTANCE.getKillingBossWeaponType()) {
            case 0 ->
                (CombatStrategy) jump;
            case 1 ->
                (CombatStrategy) deferredEntry;
            case 2 ->
                (CombatStrategy) witherImpactController;
            default ->
                throw new IllegalStateException("Invalid weapon type selected");
        };
        boolean fireVeilUsage = SlayerMainFeature.INSTANCE.getFireVeilUsage();
        List secondarySpawnPoints = this.getSecondarySpawnPoints();
        RotationSettings rotationSettings = new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new WalkSettings(null, false, isBossInAttackRange ? PathfindingEngine.SneakPolicy.ALWAYS : PathfindingEngine.SneakPolicy.DYNAMIC, false, false, false, null, null, false, 0.0, null, 2043, null));
        Runnable task = TarantulaSlayerFeature::updateKilledBoss;
        Runnable task2 = TarantulaSlayerFeature::updateFailedKill;
        FireVeilController.INSTANCE.updateFB(combatTarget, new FireVeilController.CombatSettings(combatStrategy, false, fireVeilUsage, isBossInAttackRange, rotationSettings, settings, secondarySpawnPoints, task, task2));
    }

    @Override
    public CombatPreset getConfiguredReturnRoute() {
        return this.getReturnRouteSelector() == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(stateTokens[this.getReturnRouteSelector()]);
    }

    @Override
    public double scoreSlayerCandidate(LivingEntity livingEntity2, List list) {
        boolean flag = SlayerMinibossTracker.INSTANCE.getEntriesList().contains(livingEntity2) || TarantulaBoss.INSTANCE.isMinibossEntity(livingEntity2);
        if (!flag) {
            return 0.0;
        } else {
            boolean matched = SlayerQuestTracker.INSTANCE.getCountSecondary() < 80 || SlayerQuestTracker.INSTANCE.getCount() == 5;
            return matched ? -30.0 : 30.0;
        }
    }

    private Integer resolveSecondaryEntries(String str) {
        if (str == null) {
            return null;
        } else {
            HashMap map = (HashMap) secondaryEntriesMap.get(str);
            if (map == null) {
                return null;
            } else {
                HashMap map2 = map;
                if (CollectionsKt.sumOfInt(map2.values()) < 3) {
                    return null;
                } else {
                    Iterable entries2 = map2.entrySet();
                    Iterator it = entries2.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        Object obj = it.next();
                        if (!it.hasNext()) {
                            map = (HashMap) obj;
                        } else {
                            Entry entry2 = (Entry) obj;
                            int idx = ((Number) entry2.getValue()).intValue();
                            do {
                                Object item = it.next();
                                Entry entry3 = (Entry) item;
                                int index = ((Number) entry3.getValue()).intValue();
                                if (idx < index) {
                                    obj = item;
                                    idx = index;
                                }
                            } while (it.hasNext());
                            map = (HashMap) obj;
                        }
                        return (Integer) ((Entry) map).getKey();
                    }
                }
            }
        }
    }

    public static final boolean canHandleLivingEntity(LivingEntity livingEntity2) {
        if (livingEntity2 instanceof RemotePlayer) {
            boolean flag;
            label34: {
                PropertyMap propertyMap = ((RemotePlayer) livingEntity2).getGameProfile().properties();
                if (propertyMap != null) {
                    Collection collection = propertyMap.get("textures");
                    if (collection != null) {
                        Property property = (Property) CollectionsKt.firstOrNull(collection);
                        if (property != null) {
                            String str = property.value();
                            if (str != null) {
                                flag = str.contains("ewogICJ0aW1lc3RhbXAiIDogMTY0MzA0NDQzOTE0MywKICAicHJvZmlsZUlkIiA6ICJmMTYwZTMxMzJjYWM0YjRiOWM5OTk2NDQ1OGIxOWM0ZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJUb255S3VuIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzM3Y2NhNjk2MzI3NjgzZTIzMDllMjBhNWMxNzFlOWFlMDFiYmUzMzA3MDMwOTliNjIxOGJhYjRlMDEyNzdmYjQiCiAgICB9CiAgfQp9");
                                break label34;
                            }
                        }
                    }
                }
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    private boolean getKillNearbySpiders() {
        return (Boolean) killNearbySpidersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final void updateFailedKill() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to kill boss, retrying...");
    }

    public static final boolean shouldSlayerReadyExtra() {
        return INSTANCE.shouldSlayerReadyDeferred() || !INSTANCE.getKillNearbySpiders() && !INSTANCE.getKillMagmaCubes();
    }

    @Override
    public boolean shouldTriggerSlayerFailsafe() {
       if (SlayerQuestTracker.INSTANCE.getCount() >= 3 && this.findCount() == null) {
          NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a bow in your hotbar for T3+ Tarantula!");
          return false;
       }
       if (this.getUseFlamingFlay() && this.findCountSecondary() == null) {
          NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a Flaming Flay or Soul Whip in your hotbar for Use Flaming Flay!");
          return false;
       }
       witherImpactController = new WitherImpactController(
          null, SlayerMainFeature.INSTANCE.getKillingBossOutOfManaWeaponSlot().intValue() - 1, 1, null
       );
       altActive = this.shouldSlayerReadyAuxiliary();
       secondaryEntry = TarantulaSlayerFeature.NoneKind.None;
       secondaryCount = null;
       altCount = null;
       this.resetSlayerBossState();
       return true;
    }

    @Subscribe
    public final void onSecondaryEntityAttack(PlayerInteractionEvent.SecondaryEntityAttack secondaryEntityAttack) {
       if (SlayerQuestTracker.INSTANCE.getCount() != 5) {
          return;
       }
       LivingEntity target = secondaryEntityAttack.getTargetEntity();
       if (target == null || TarantulaBoss.INSTANCE.canHandleLivingEntity(target)) {
          return;
       }
       if (secondaryCount != null && secondaryCount.intValue() == target.getId()) {
          return;
       }
       NebulaChatLogger.logText(this.getMacroName(), "T5 boss first form killed, entering second stage");
       secondaryEntityAttack.cancel();
       SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
       secondaryCount = target.getId();
       secondaryEntry = TarantulaSlayerFeature.NoneKind.SecondStage;
    }

    private boolean shouldSlayerReadyAuxiliary() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE;
    }

    private void updateBat(Bat bat) {
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(bat);
        BowWeaponHandler bowWeaponHandler = pendingEntry;
        RotationSettings rotationSettings = new RotationSettings(true);
        FireVeilController.INSTANCE.updateFB(combatTarget, new FireVeilController.CombatSettings(bowWeaponHandler, true, rotationSettings));
    }

    @Subscribe
    public final void onExtendedVariant(PlayerInteractionEvent.ExtendedVariant extendedVariant) {
        secondaryCount = null;
    }

    private boolean canHandlePosition(Vec3 vec2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double horizDist = WorldUtils.horizontalDistance(player.position(), vec2);
        float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null).getYaw();
        Float amount2 = horizDist < 6.0 ? yaw + 180.0F : (horizDist > 8.0 ? yaw : null);
        Float amount3;
        if (amount2 != null) {
            float amount4 = amount2.floatValue();
            float[] floatVals = factorArray;
            float[] floatVals2 = floatVals;
            Collection list = new ArrayList(floatVals.length);
            int idx = 0;
            for (int i = floatVals.length; idx < i; idx++) {
                float amount5 = floatVals2[idx];
                list.add(amount4 + amount5);
            }
            Iterable iterable = (List) list;
            Iterator it = iterable.iterator();
            amount3 = null;
            while (it.hasNext()) {
                Object obj = it.next();
                float amount6 = ((Number) obj).floatValue();
                if (INSTANCE.canHandleFactor(amount6)) {
                    amount3 = (Float) obj;
                    break;
                }
            }
        } else {
            amount3 = null;
        }
        Float amount7 = amount3;
        if (amount7 == null) {
            entry.releaseMovementKeys(true);
            return false;
        } else {
            KeyMovementController.moveAlongYawDefault(entry, amount7, player.getYRot(), false, false, false, 12, null);
            return true;
        }
    }

    private void updateTarantulaSlayerSecondary() {
        Object obj = null;
        Integer intVal = this.findCount();
        String str;
        if (intVal != null) {
            int idx = intVal.intValue();
            str = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
        } else {
            str = null;
        }
        String text = str;
        intVal = this.resolveSecondaryEntries(text);
        COMPOSE_STABILITY = intVal != null ? intVal : this.resolveCountAlt(text);
        for (ArmorStand armorStand2 : ((Iterable<ArmorStand>)(trackedSet))) {
            MatchResult match = this.resolveMatchResult(armorStand2);
            if (match != null) {
                MatchResult match2 = match;
                intVal = StringsKt.toIntOrNull((String) match2.getGroupValues().get(3));
                if (intVal != null) {
                    int index = intVal.intValue();
                    altCount = index;
                }
                intVal = StringsKt.toIntOrNull((String) match2.getGroupValues().get(2));
                if (intVal != null) {
                    int index2 = intVal;
                    intVal = (Integer) entriesMap.put(armorStand2, index2);
                    if (intVal != null) {
                        int index3 = intVal;
                        int index4 = index3 - index2;
                        if (index4 > 0) {
                            Iterable iterable = entriesList;
                            int index5;
                            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                index5 = 0;
                            } else {
                                int index6 = 0;
                                for (Object item : iterable) {
                                    TarantulaSlayerFeature.EntitySnapshot entitySnapshot2 = (TarantulaSlayerFeature.EntitySnapshot) item;
                                    if (entitySnapshot2.getArmorStand() == armorStand2) {
                                        if (++index6 < 0) {
                                            CollectionsKt.throwCountOverflow();
                                        }
                                    }
                                }
                                index5 = index6;
                            }
                            int index7 = index5;
                            if (index7 != 0) {
                                if (text != null) {
                                    Map map = secondaryEntriesMap;
                                    Object item3 = map.get(text);
                                    Object item4;
                                    if (item3 == null) {
                                        HashMap map2 = new HashMap();
                                        map.put(text, map2);
                                        item4 = map2;
                                    } else {
                                        item4 = item3;
                                    }
                                    ((HashMap) item4).merge(index4, 1, ((java.util.function.BiFunction) (arg, obj4) -> TarantulaSlayerFeature.resolveCount(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj4)));
                                }
                                int index8 = RangesKt.coerceIn(index4 / COMPOSE_STABILITY, 1, index7);
                                for (int i = 0; i < index8; i++) {
                                    Iterable iterable2 = entriesList;
                                    label101: {
                                        for (Object item2 : iterable2) {
                                            TarantulaSlayerFeature.EntitySnapshot entitySnapshot3 = (TarantulaSlayerFeature.EntitySnapshot) item2;
                                            if (entitySnapshot3.getArmorStand() == armorStand2) {
                                                obj = item2;
                                                break label101;
                                            }
                                        }
                                        obj = null;
                                    }
                                    TarantulaSlayerFeature.EntitySnapshot entitySnapshot4 = (TarantulaSlayerFeature.EntitySnapshot) obj;
                                    if ((TarantulaSlayerFeature.EntitySnapshot) obj != null) {
                                        TarantulaSlayerFeature.EntitySnapshot entitySnapshot5 = entitySnapshot4;
                                        ArrayList list = entriesList;
                                        list.remove(entitySnapshot5);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        CollectionsKt.removeAll(entriesList, ((kotlin.jvm.functions.Function1) entitySnapshot -> TarantulaSlayerFeature.canHandleTimestamp(gameTime, (TarantulaSlayerFeature.EntitySnapshot) entitySnapshot)));
    }

    @Override
    public boolean usesDynamicReturnRoute() {
        return !this.shouldSlayerReadyCached();
    }

    public static final boolean shouldSlayerReadyExtended() {
        return INSTANCE.shouldSlayerReadyDeferred();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        for (ArmorStand armorStand2 : ((Iterable<ArmorStand>)(trackedSet))) {
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand2)) {
                Vec3 eyePosition = armorStand2.getEyePosition(render3DEvent.getTickDelta());
                AABB bounds = new AABB(eyePosition.x - 0.25, eyePosition.y - 0.25, eyePosition.z - 0.25, eyePosition.x + 0.25, eyePosition.y + 0.25, eyePosition.z + 0.25);
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds, ColorUtil.withAlpha(color, 160), color, 0.0, false, false, 56, null);
            }
        }
    }

    public static final boolean canHandleSpider(Spider spider) {
        return !MobHeadTextureUtil.matchesEntityPrimaryAlt(spider) && !Objects.equals(spider, INSTANCE.getCurrentBossEntity()) && !TarantulaBoss.INSTANCE.isBossEntity(spider);
    }

    private boolean canHandleFactor(float floatVal) {
        Pair pair = JumpTrajectorySimulator.invokeWithDefaultsPrimary(JumpTrajectorySimulator.INSTANCE, floatVal, 0.0, false, 0, 0.0, 0, null, 122, null);
        boolean flag = (Boolean) pair.component1();
        Vec3 vec2 = (Vec3) pair.component2();
        if (flag) {
            Iterable secondarySpawnPoints = this.getSecondarySpawnPoints();
            boolean matched;
            if (secondarySpawnPoints instanceof Collection && ((Collection) secondarySpawnPoints).isEmpty()) {
                matched = true;
            } else {
                Iterator it = secondarySpawnPoints.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    SpatialRegion spatialRegion = (SpatialRegion) obj;
                    if (spatialRegion.containsPoint(vec2)) {
                        matched = false;
                        break;
                    }
                }
            }
            if (matched) {
                return true;
            }
        }
        return false;
    }

    private boolean shouldSlayerReadyDeferred() {
        return SlayerQuestTracker.INSTANCE.getRevenantHorror() != null && SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.TarantulaBroodfather;
    }

    private LivingEntity resolveLivingEntity() {
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        double value = this.getMagmaCubeMaxDistance().doubleValue();
        AABB bounds = new AABB(vec2.x - value - (double) 1, vec2.y - value - (double) 1, vec2.z - value - (double) 1, vec2.x + value + (double) 1, vec2.y + value + (double) 1, vec2.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, TarantulaSlayerFeature.AltActionCallback.INSTANCE), new TarantulaSlayerFeature.SecondaryActionCallback(vec2, value)), ((kotlin.jvm.functions.Function1) magmaCube -> TarantulaSlayerFeature.canHandleMagmaCube((MagmaCube) magmaCube)));
        Iterator it = sequence2.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                MagmaCube magmaCube2 = (MagmaCube) item;
                float distance = magmaCube2.distanceTo(MinecraftAccessor.getPlayer());
                do {
                    Object item2 = it.next();
                    MagmaCube magmaCube3 = (MagmaCube) item2;
                    float distance2 = magmaCube3.distanceTo(MinecraftAccessor.getPlayer());
                    if (Float.compare(distance, distance2) > 0) {
                        item = item2;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (LivingEntity) obj;
    }

    private MatchResult resolveMatchResult(ArmorStand armorStand2) {
        Component customName = armorStand2.getCustomName();
        if (customName != null) {
            String text = customName.getString();
            if (text != null) {
                String str = NebulaRuntime.parseTextSecondary(text);
                if (str != null) {
                    String text2 = str;
                    return KotlinStringUtils.regexFind(MATCH_PATTERN, text2);
                }
            }
        }
        return null;
    }

    private boolean shouldSlayerReadyPending() {
        LivingEntity currentBossEntity = this.getCurrentBossEntity();
        boolean flag;
        if (currentBossEntity != null) {
            LivingEntity livingEntity2 = currentBossEntity;
            flag = TarantulaBoss.INSTANCE.canHandleLivingEntity(livingEntity2);
        } else {
            flag = false;
        }
        return flag;
    }

    private long resolveTimestamp() {
        Object obj = null;
        double value = 0.0;
        Integer intVal = this.findCount();
        if (intVal == null) {
            return DurationKt.toDuration(0.5, DurationUnit.SECONDS);
        } else {
            int idx = intVal;
            ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
            Iterable iterable = SkyBlockItemUtils.resolveItems(itemStack);
            Iterator it = iterable.iterator();
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    String str = (String) item;
                    if (!NebulaRuntime.parseTextSecondary(str).contains("Shot Cooldown:")) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            label37: {
                String text = (String) obj;
                if (text != null) {
                    String text2 = NebulaRuntime.parseTextSecondary(text);
                    if (text2 != null) {
                        String text3 = KotlinStdlib.substringAfter(text2, "Shot Cooldown: ", null, 2);
                        if (text3 != null) {
                            String text4 = StringsKt.removeSuffix(text3, "s");
                            if (text4 != null) {
                                Double parsedDouble = StringsKt.toDoubleOrNull(text4);
                                if (parsedDouble != null) {
                                    value = parsedDouble;
                                    break label37;
                                }
                            }
                        }
                    }
                }
                value = 0.5;
            }
            double value2 = value;
            return DurationKt.toDuration(value2, DurationUnit.SECONDS);
        }
    }

    public static final boolean isDisabled() {
        return false;
    }

    public static final boolean isDisabledSecondary() {
        return false;
    }

    private int getReturnRouteSelector() {
        return ((Number) returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return tarantulaSlayerSettingsCategory;
    }

    private boolean getFlayWholeFirstPhase() {
        return (Boolean) flayWholeFirstPhaseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private void updateFallbackEntry() {
        if (fallbackEntry != null) {
            fallbackEntry.processTarget();
        }
        fallbackEntry = null;
    }

    @Override
    public void resetSlayerBossState() {
        secondaryEntry = TarantulaSlayerFeature.NoneKind.None;
        trackedSet.clear();
        kClass = null;
        count = null;
        livingEntity = null;
        TIMESTAMP = -1L;
        active = false;
        timestamp = 0L;
        position = null;
        valueTimeMark = null;
        this.clearState();
        secondaryEnabled = true;
        this.updateAltEntry();
        this.updateFallbackEntry();
    }

    @Override
    public boolean isBossDirectlyAttackable() {
        return secondaryEntry != TarantulaSlayerFeature.NoneKind.Hatchlings;
    }

    private boolean shouldSlayerReadyCached() {
        if (SlayerQuestTracker.INSTANCE.getCount() == 5) {
            LivingEntity currentBossEntity = this.getCurrentBossEntity();
            boolean flag;
            if (currentBossEntity != null) {
                LivingEntity livingEntity2 = currentBossEntity;
                flag = !TarantulaBoss.INSTANCE.canHandleLivingEntity(livingEntity2);
            } else {
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    private void clearState() {
        armorStand = null;
        entriesList.clear();
        entriesMap.clear();
    }

    @Override
    public void tickSlayerBossCombat() {
        this.updateTarantulaSlayer();
        this.updateSecondaryEntry();
        TarantulaSlayerContract contract = this.resolveEntry();
        this.updateEntrySecondary(contract);
        this.updateEntry(contract);
    }

    private void updateLivingEntitySecondary(LivingEntity livingEntity2) {
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(livingEntity2);
        StrafeCombatStrategy strafeCombatStrategy = auxEntry;
        List secondarySpawnPoints = this.getSecondarySpawnPoints();
        RotationSettings rotationSettings = new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.8, true);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.8, 0.0, false, 111, null), false, null, false, false, false, null, null, false, 0.0, null, 2046, null));
        FireVeilController.INSTANCE.updateFB(combatTarget, new FireVeilController.CombatSettings(strafeCombatStrategy, rotationSettings, settings, secondarySpawnPoints));
    }

    public TarantulaSlayerFeature() {
        super(LivingEntity.class);
    }

    static {
float[] floatVals = new float[] { 0.0F, 45.0F, -45.0F, 90.0F, -90.0F };
        factorArray = floatVals;
        String[] strs = new String[] { "FLAMING_FLAY", "SOUL_WHIP" };
        entries = SetsKt.setOf(strs);
        String[] strs2 = new String[] { "Automatic", "Spider (Spider Mound)", "Spider (Arachne's Burrow)", "Spider (Burning Desert)" };
        stateTokens = strs2;
        returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(INSTANCE.getSettingCategory(), 0, "Return Route", "Select the return route for the macro", stateTokens, ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyExtended), null, 32, null);
        SpatialRegion[] spatialRegions = new SpatialRegion[] { extraEntry, SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-217, 58, -304), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-183, 68, -283), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-384, 89, -225), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-178, 136, -297), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-188, 80, -346), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-147, 83, -335), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-303, 71, -318), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-300, 51, -254), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-275, 64, -272), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-272, 48, -291), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-348, 65, -202), 14.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-284, 49, -234), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-328, 50, -237), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-274, 100, -178), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-311, 69, -251), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-354, 73, -285), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-236, 51, -239), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-296, 37, -270), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-317, 69, -273), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-183, 51, -252), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-254, 57, -279), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-342, 122, -253), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-300, 50, -218), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-313, 58, -250), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-372, 89, -242), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-225, 70, -316), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-342, 89, -221), 5.0), SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-355, 86, -21), 5.0) };
        items = CollectionsKt.listOf(spatialRegions);
        BowWeaponHandler.AimBodyPart HEAD = BowWeaponHandler.AimBodyPart.HEAD;
        extendedEntry = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(3.0, ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::isSupported), ((kotlin.jvm.functions.Function0) TarantulaSlayerFeature::shouldSlayerReadyPrimary), HEAD, false, true));
        KClass[] kClassArr = new KClass[] { Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.PressureBoss.class), Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.ClearNearbyMob.class), Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.KillBat.class), Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.FlamingFlayBoss.class), Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.ShootHatchlings.class) };
        secondaryEntries = SetsKt.setOf(kClassArr);
        KClass[] kClassArr2 = new KClass[] { Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.WaitForEggSpin.class), Reflection.getOrCreateKotlinClass(TarantulaSlayerContract.ShootHatchlings.class) };
        altEntries = SetsKt.setOf(kClassArr2);
    }

public static final boolean canHandleBat(Bat bat) {
        return bat.isAlive() && !bat.isInvisible();
    }

    private void updateSecondaryEntry() {
        if (secondaryEntry != TarantulaSlayerFeature.NoneKind.Hatchlings && TIMESTAMP >= 0L) {
            LivingEntity currentBossEntity = this.getCurrentBossEntity();
            if (currentBossEntity != null) {
                LivingEntity livingEntity2 = currentBossEntity;
                if (this.shouldValueTime()) {
                    if (this.canHandleLivingEntitySecondary(livingEntity2)) {
                        TIMESTAMP = MinecraftAccessor.getLevel().getGameTime();
                        this.updateHatchlingPhase("boss stationary + cobweb nearby");
                    }
                }
            }
        }
    }

    public static final boolean canHandleBatSecondary(Bat bat) {
        return bat.isAlive() && !bat.isInvisible();
    }

    @Override
    public CombatPreset getDefaultSlayerRoute() {
        return altActive ? SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Spider (Burning Desert)") : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Spider (Arachne's Burrow)");
    }

    private int resolveAltCount(ArmorStand armorStand2) {
        Integer intVal = this.resolveCount(armorStand2);
        if (intVal == null) {
            intVal = altCount;
        }
        int idx;
        if (intVal != null) {
            int index = intVal.intValue();
            idx = (int) Math.ceil((double) index / (double) COMPOSE_STABILITY);
        } else {
            idx = 1;
        }
        int index2 = idx;
        Iterable iterable = entriesList;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index3 = 0;
            for (Object item : iterable) {
                TarantulaSlayerFeature.EntitySnapshot entitySnapshot = (TarantulaSlayerFeature.EntitySnapshot) item;
                if (entitySnapshot.getArmorStand() == armorStand2) {
                    if (++index3 < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index3;
        }
        int index4 = idx;
        return index2 - index4;
    }

    private boolean shouldSlayerReadyLatest() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.SPIDERS_DEN;
    }

    private void updateLivingEntityAlt(LivingEntity livingEntity2) {
        double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity2.position());
        double value = Math.abs(MinecraftAccessor.getPlayer().getY() - livingEntity2.getY());
        if (!(horizDist > 12.0) && (!(value >= 1.5) || !livingEntity2.onGround())) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.canHandlePosition(livingEntity2.position());
            Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity2.position().add(0.0, 9.7, 0.0), null, 2, null);
            altEntry = RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(rotation), new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()), false, 4, null);
        } else {
            this.updateAltEntry();
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromEntity(livingEntity2), null, new PathfindingEngine.Settings(this.getSecondarySpawnPoints()), null, 10, null);
        }
    }

    private boolean canHandleLivingEntitySecondary(LivingEntity livingEntity2) {
        BlockPos pos = livingEntity2.blockPosition();
        MutableBlockPos mutableBlockPos = new MutableBlockPos();
        for (int i = -3; i < 4; i++) {
            for (int j = -1; j < 2; j++) {
                for (int k = -3; k < 4; k++) {
                    mutableBlockPos.set(pos.getX() + i, pos.getY() + j, pos.getZ() + k);
                    if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(mutableBlockPos).getBlock(), Blocks.COBWEB)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void updateTimestamp(LivingEntity livingEntity2) {
        int idx = TIMESTAMP >= 0L ? (int) (MinecraftAccessor.getLevel().getGameTime() - TIMESTAMP) + 30 : -1;
        AABB bounds = livingEntity2.getBoundingBox().move(0.0, 9.0, 0.0).inflate(4.0, 2.0, 4.0);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, TarantulaSlayerFeature.ExtraActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> TarantulaSlayerFeature.canHandleCount(idx, (ArmorStand) armorStand)));
        Map map = new LinkedHashMap();
        for (Object item : KotlinResultUtils.iterable(sequence2)) {
            ArmorStand armorStand2 = (ArmorStand) item;
            Pair pair = TuplesKt.to(armorStand2.getX(), armorStand2.getZ());
            Object obj = map.get(pair);
            Object item2;
            if (obj == null) {
                List list = new ArrayList();
                map.put(pair, list);
                item2 = list;
            } else {
                item2 = obj;
            }
            List list2 = (List) item2;
            list2.add(item);
        }
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            List value = (List) entry2.getValue();
            Iterable iterable = value;
            Set set = trackedSet;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            Object item3 = it.next();
            Object item4;
            if (!it.hasNext()) {
                item4 = item3;
            } else {
                ArmorStand armorStand3 = (ArmorStand) item3;
                double y = armorStand3.getY();
                do {
                    Object item5 = it.next();
                    ArmorStand armorStand4 = (ArmorStand) item5;
                    double y2 = armorStand4.getY();
                    if (Double.compare(y, y2) < 0) {
                        item3 = item5;
                        y = y2;
                    }
                } while (it.hasNext());
                item4 = item3;
            }
            set.add(item4);
        }
    }

    private int resolveCount() {
        return this.getNearbyMobWeaponSlot().intValue() > 0 ? this.getNearbyMobWeaponSlot().intValue() - 1 : SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
    }

    private void updateItems(List list) {
        ArmorStand armorStand2 = null;
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                LivingEntity livingEntity2 = (LivingEntity) obj;
                if (this.canHandleLivingEntityAlt(livingEntity2)) {
                    flag = true;
                    break;
                }
            }
        }
        boolean matched = flag;
        if (matched) {
            Iterable iterable2 = list;
            Vec3 ZERO = Vec3.ZERO;
            Vec3 vec2 = ZERO;
            for (Object item : iterable2) {
                ArmorStand armorStand3 = (ArmorStand) item;
                vec2 = vec2.add(armorStand3.position());
            }
            Vec3 vec3 = vec2.scale(1.0 / (double) list.size());
            secondaryActive = this.canHandlePosition(vec3);
        } else if (secondaryActive) {
            entry.releaseMovementKeys(true);
            secondaryActive = false;
        }
        label146: {
            if (armorStand != null) {
                ArmorStand armorStand4 = armorStand;
                armorStand2 = list.contains(armorStand4) && INSTANCE.resolveAltCount(armorStand4) > 0 ? armorStand4 : null;
                if (armorStand2 != null) {
                    break label146;
                }
            }
            Iterable iterable3 = list;
            Collection list2 = new ArrayList();
            for (Object item2 : iterable3) {
                ArmorStand armorStand5 = (ArmorStand) item2;
                if (INSTANCE.resolveAltCount(armorStand5) > 0) {
                    list2.add(item2);
                }
            }
            iterable3 = (List) list2;
            Iterator it2 = iterable3.iterator();
            Object item3;
            if (!it2.hasNext()) {
                item3 = null;
            } else {
                Object item4 = it2.next();
                if (!it2.hasNext()) {
                    item3 = item4;
                } else {
                    ArmorStand armorStand6 = (ArmorStand) item4;
                    float amount2 = Rotation.COMPANION.getRotationSecondary().computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, armorStand6.getEyePosition(), null, 2, null));
                    do {
                        Object item5 = it2.next();
                        ArmorStand armorStand7 = (ArmorStand) item5;
                        float amount3 = Rotation.COMPANION.getRotationSecondary().computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, armorStand7.getEyePosition(), null, 2, null));
                        if (Float.compare(amount2, amount3) > 0) {
                            item4 = item5;
                            amount2 = amount3;
                        }
                    } while (it2.hasNext());
                    item3 = item4;
                }
            }
            armorStand2 = (ArmorStand) item3;
        }
        ArmorStand armorStand8 = armorStand2;
        if (armorStand8 == null) {
            armorStand = null;
            FireVeilController.INSTANCE.stopIfRunning();
        } else {
            if (!Objects.equals(armorStand8, armorStand)) {
                armorStand = armorStand8;
                String macroName2 = this.getMacroName();
                Object item6 = this.resolveCount(armorStand8);
                if (item6 == null) {
                    item6 = "?";
                }
                int idx = this.resolveAltCount(armorStand8);
                int index = COMPOSE_STABILITY;
                int count2 = entriesList.size();
                int index2 = index;
                int index3 = idx;
                Object item7 = item6;
                NebulaChatLogger.logText(macroName2, "Egg at " + item7 + " HP: " + index3 + " shots of " + index2 + ", " + count2 + " on the way");
            }
            if (secondaryEnabled) {
                SECONDARY_TIMEOUT_DURATION.setBaseDuration(this.resolveTimestamp());
                SECONDARY_TIMEOUT_DURATION.shiftMarkForward(KotlinReflectBridge.Duration_unaryMinus_UwyO8pc(SECONDARY_TIMEOUT_DURATION.getBaseDuration()));
                secondaryEnabled = false;
            }
            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(armorStand8), new FireVeilController.CombatSettings(extendedEntry, false, false, false, false, matched, false, new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true), null, null, ((Runnable) () -> TarantulaSlayerFeature.recordSecondaryTimeout(armorStand8)), null, null, null, null, null, null, 129886, null));
        }
    }

    private List resolveTrackedSet() {
        Iterable iterable = trackedSet;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            ArmorStand armorStand2 = (ArmorStand) item;
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand2)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    private void updateEntrySecondary(TarantulaSlayerContract contract) {
        KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(contract.getClass());
        if (!Objects.equals(orCreateKotlinClass, kClass)) {
            NebulaChatLogger.logText(this.getMacroName(), contract.toString());
            if (CollectionsKt.contains(secondaryEntries, kClass)) {
                FireVeilController.INSTANCE.stopTask();
            }
            if (CollectionsKt.contains(altEntries, kClass)) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                entry.releaseMovementKeys(true);
                InputController.INSTANCE.releaseMovementKeys();
                secondaryActive = false;
            }
            kClass = orCreateKotlinClass;
            count = null;
        }
        Integer intVal = this.resolveCountExtra(contract);
        if (!Objects.equals(intVal, count) && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            if (intVal != null && !HotbarSlotStack.INSTANCE.isCount(intVal, "slayer-killingbossweapon")) {
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, intVal, "slayer-killingbossweapon", null, 4, null);
            }
            count = intVal;
        }
    }

    @Override
    public boolean isValidSlayerMob(LivingEntity livingEntity2) {
        switch ((Object) (livingEntity2)) {
           case Spider _ -> {
      if (extraEntry.containsPoint(livingEntity2.position())) {
                    return false;
                } else {
                    return !(((Spider) livingEntity2).isPassenger()) && (Math.abs(((Spider) livingEntity2).getY() - MinecraftAccessor.getPlayer().getY()) < 7.0 || this.canHandleLivingEntityAlt(livingEntity2));
                }
           }
           case Skeleton _ -> {
      return SlayerQuestTracker.INSTANCE.getCount() == 5 && TarantulaBoss.INSTANCE.isMinibossEntity(livingEntity2);
           }
           case null, default -> {
      return false;
           }
        }
    }

    private Integer findCount() {
        for (int i = 0; i < 9; i++) {
            if (MinecraftAccessor.getPlayer().getInventory().getItem(i).getItem() instanceof BowItem) {
                return i;
            }
        }
        return null;
    }

    private void updateLivingEntityFallback(LivingEntity livingEntity2) {
        Integer intVal = this.findCountAlt();
        if (intVal != null) {
            int idx = intVal;
            AABB bounds = livingEntity2.getBoundingBox().inflate(10.0, 10.0, 10.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, TarantulaSlayerFeature.FallbackActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) bat -> TarantulaSlayerFeature.canHandleBatSecondary((Bat) bat))));
            if (!list.isEmpty()) {
                if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx) {
                    Iterable iterable = list;
                    Vec3 ZERO = Vec3.ZERO;
                    Vec3 vec2 = ZERO;
                    for (Object item : iterable) {
                        Bat bat2 = (Bat) item;
                        vec2 = vec2.add(bat2.position());
                    }
                    Vec3 vec3 = vec2.scale(1.0 / (double) list.size());
                    float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec3, null, 2, null).getYaw();
                    Rotation rotation = new Rotation(yaw, MinecraftAccessor.getPlayer().getXRot());
                    RotationHandle rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(rotation, 5.0F), new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                    fallbackEntry = rotationHandle;
                    if (rotationHandle.isStatePrimary() && HotbarSlotStack.INSTANCE.isState()) {
                        this.updateFallbackEntry();
                        InputController.INSTANCE.rightClick();
                        TIMEOUT_DURATION.reset();
                        NebulaChatLogger.logText(this.getMacroName(), "Used Giant's Sword ability on bats (" + list.size() + " nearby)");
                    }
                }
            }
        }
    }

    public static final boolean shouldSlayerReadyPrevious() {
        return INSTANCE.shouldSlayerReadyDeferred() || !INSTANCE.getKillMagmaCubes();
    }

    private boolean getLeftClickBow() {
        return (Boolean) leftClickBowSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private LivingEntity resolveLivingEntitySecondary() {
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        double value = 10.0;
        AABB bounds = new AABB(vec2.x - value - (double) 1, vec2.y - value - (double) 1, vec2.z - value - (double) 1, vec2.x + value + (double) 1, vec2.y + value + (double) 1, vec2.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, TarantulaSlayerFeature.ActionCallback.INSTANCE), new TarantulaSlayerFeature.ExtendedActionCallback(vec2, value)), ((kotlin.jvm.functions.Function1) spider -> TarantulaSlayerFeature.canHandleSpider((Spider) spider)));
        Iterator it = sequence2.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                Spider spider2 = (Spider) item;
                float distance = spider2.distanceTo(MinecraftAccessor.getPlayer());
                do {
                    Object item2 = it.next();
                    Spider spider3 = (Spider) item2;
                    float distance2 = spider3.distanceTo(MinecraftAccessor.getPlayer());
                    if (Float.compare(distance, distance2) > 0) {
                        item = item2;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (LivingEntity) obj;
    }

    public static final boolean canHandleTimestamp(long longVal, TarantulaSlayerFeature.EntitySnapshot entitySnapshot) {
        return longVal - entitySnapshot.getTimestamp() > 12L;
    }

    @Override
    public boolean shouldHoldSlayerPosition() {
        return SlayerQuestTracker.INSTANCE.getCount() != 5 || secondaryEntry == TarantulaSlayerFeature.NoneKind.SecondStage;
    }

    private Integer findCountSecondary() {
        for (int i = 0; i < 9; i++) {
            if (entries.contains(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(i)))) {
                return i;
            }
        }
        return null;
    }

    private Integer findCountAlt() {
        for (int i = 0; i < 9; i++) {
            if (Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(i)), "GIANTS_SWORD")) {
                return i;
            }
        }
        return null;
    }

    private boolean shouldValueTime() {
        if (valueTimeMark != null) {
            long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
            return KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(val), ALT_TIMEOUT_DURATION) >= 0;
        } else {
            return false;
        }
    }

    private boolean getUseFlamingFlay() {
        return (Boolean) useFlamingFlaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Number getMagmaCubeMaxDistance() {
        return (Number) magmaCubeMaxDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private void updateHatchlingPhase(String str) {
        NebulaChatLogger.logText(this.getMacroName(), "Hatchling phase triggered (" + str + ")");
        secondaryEntry = TarantulaSlayerFeature.NoneKind.Hatchlings;
        active = true;
        timestamp = MinecraftAccessor.getLevel().getGameTime();
        secondaryEnabled = true;
    }

    private Bat resolveBat(LivingEntity livingEntity2) {
        AABB bounds = livingEntity2.getBoundingBox().inflate(10.0, 10.0, 10.0);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, TarantulaSlayerFeature.AuxiliaryActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) bat -> TarantulaSlayerFeature.canHandleBat((Bat) bat)));
        Iterator it = sequence2.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                Bat bat2 = (Bat) item;
                float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, bat2.position(), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                do {
                    Object item2 = it.next();
                    Bat bat3 = (Bat) item2;
                    float amount3 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, bat3.position(), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                    if (Float.compare(amount2, amount3) > 0) {
                        item = item2;
                        amount2 = amount3;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (Bat) obj;
    }

    private Number getNearbyMobWeaponSlot() {
        return (Number) nearbyMobWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public static final boolean canHandleCount(int idx, ArmorStand armorStand2) {
        return Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(armorStand2, null, 1, null), "eyJ0aW1lc3RhbXAiOjE1ODMxMjMyODkwNTMsInByb2ZpbGVJZCI6IjkxZjA0ZmU5MGYzNjQzYjU4ZjIwZTMzNzVmODZkMzllIiwicHJvZmlsZU5hbWUiOiJTdG9ybVN0b3JteSIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNlYjBlZDhmYzIyNzJiM2QzZDgyMDY3NmQ1MmEzOGU3YjJlOGRhOGM2ODdhMjMzZTBkYWJhYTE2YzBlOTZkZiJ9fX0=") && !MobHeadTextureUtil.matchesEntityPrimaryAlt(armorStand2) && (idx < 0 || armorStand2.tickCount <= idx);
    }

    public static final boolean shouldSlayerReadyNext() {
        return INSTANCE.shouldSlayerReadyDeferred();
    }

    private Integer resolveCountExtra(TarantulaSlayerContract contract) {
        return switch ((Object) (contract)) {
         case TarantulaSlayerContract.PressureBoss _ -> SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
         case TarantulaSlayerContract.ClearNearbyMob _ -> this.resolveCount();
         case TarantulaSlayerContract.KillBat _ -> this.findCount();
         case TarantulaSlayerContract.ShootHatchlings _ -> this.findCount();
         case TarantulaSlayerContract.WaitForEggSpin _ -> this.findCount();
         case TarantulaSlayerContract.FlamingFlayBoss _ -> this.findCountSecondary();
         case TarantulaSlayerContract.GiantsSwordBats _ -> this.findCountAlt();
         case TarantulaSlayerContract.FinishHatchlingSpec _ -> SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
         case null, default -> null;
      };
    }

    private void updateLivingEntityExtra(LivingEntity livingEntity2) {
        CombatStrategy combatStrategy = MinecraftAccessor.getPlayer().getInventory().getItem(this.resolveCount()).getItem() instanceof FishingRodItem ? auxEntry : secondaryJump;
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(livingEntity2);
        boolean fireVeilUsage = SlayerMainFeature.INSTANCE.getFireVeilUsage();
        boolean fireVeilNearMobs = SlayerMainFeature.INSTANCE.getFireVeilNearMobs();
        RotationSettings rotationSettings = new RotationSettings(true);
        FireVeilController.INSTANCE.updateFB(combatTarget, new FireVeilController.CombatSettings(combatStrategy, true, fireVeilUsage, fireVeilNearMobs, true, rotationSettings));
    }

    private boolean getUseGiantsSwordOnBats() {
        return (Boolean) useGiantsSwordOnBatsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final boolean shouldSlayerReadyPrimary() {
        return INSTANCE.getLeftClickBow();
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        if (this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss && Objects.equals(changed.getNewState().getBlock(), Blocks.COBWEB)) {
            LivingEntity currentBossEntity = this.getCurrentBossEntity();
            if (currentBossEntity != null) {
                LivingEntity livingEntity2 = currentBossEntity;
                BlockPos pos = livingEntity2.blockPosition();
                int idx = Math.abs(changed.getPos().getX() - pos.getX());
                int index = Math.abs(changed.getPos().getZ() - pos.getZ());
                int index2 = Math.abs(changed.getPos().getY() - pos.getY());
                if (idx <= 3 && index <= 3 && index2 <= 1) {
                    long gameTime = MinecraftAccessor.getLevel().getGameTime();
                    if (TIMESTAMP != gameTime) {
                        NebulaChatLogger.logText(this.getMacroName(), "Webs placed near boss at " + changed.getPos());
                    }
                    TIMESTAMP = gameTime;
                    if (secondaryEntry != TarantulaSlayerFeature.NoneKind.Hatchlings && this.shouldValueTime()) {
                        this.updateHatchlingPhase("boss stationary + cobweb");
                    }
                }
            }
        }
    }

    private TarantulaSlayerContract resolveEntry(LivingEntity livingEntity2) {
        this.updateTimestamp(livingEntity2);
        this.updateTarantulaSlayerSecondary();
        List list = this.resolveTrackedSet();
        Bat bat = !this.getUseGiantsSwordOnBats() && !this.getKillBats() ? null : this.resolveBat(livingEntity2);
        boolean flag = bat != null && this.getUseGiantsSwordOnBats() && CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null) && this.findCountAlt() != null;
        if (!list.isEmpty()) {
            return list.size() >= 2 && flag ? new TarantulaSlayerContract.GiantsSwordBats(livingEntity2) : new TarantulaSlayerContract.ShootHatchlings(list);
        } else if (!trackedSet.isEmpty()) {
            return TarantulaSlayerContract.FinishHatchlingSpec.INSTANCE;
        } else {
            long val = MinecraftAccessor.getLevel().getGameTime() - timestamp;
            if (val > 120L) {
                NebulaChatLogger.logText(this.getMacroName(), "No eggs " + val + " ticks into the hatchling phase, leaving it");
                return TarantulaSlayerContract.FinishHatchlingSpec.INSTANCE;
            } else if (val >= 40L) {
                return new TarantulaSlayerContract.WaitForEggSpin(livingEntity2);
            } else if (flag) {
                return new TarantulaSlayerContract.GiantsSwordBats(livingEntity2);
            } else {
                if (this.getKillNearbySpiders()) {
                    LivingEntity livingEntity3 = this.resolveLivingEntitySecondary();
                    if (livingEntity3 != null) {
                        return new TarantulaSlayerContract.ClearNearbyMob(livingEntity3);
                    }
                }
                if (bat != null && this.getKillBats() && !this.getUseFlamingFlay()) {
                    return new TarantulaSlayerContract.KillBat(bat);
                } else {
                    return this.getUseFlamingFlay() ? new TarantulaSlayerContract.FlamingFlayBoss(livingEntity2) : new TarantulaSlayerContract.WaitForEggSpin(livingEntity2);
                }
            }
        }
    }

    private boolean canHandleLivingEntityAlt(LivingEntity livingEntity2) {
        return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), livingEntity2.getEyePosition(), false, false, false, false, null, 124, null).getType() == Type.MISS;
    }

    public static final boolean canHandleMagmaCube(MagmaCube magmaCube) {
        return !MobHeadTextureUtil.matchesEntityPrimaryAlt(magmaCube) && !Objects.equals(magmaCube, INSTANCE.getCurrentBossEntity());
    }

    public static final boolean shouldSlayerReadyBackup() {
        return INSTANCE.shouldSlayerReadyDeferred();
    }

    public static final boolean shouldSlayerReadyCustom() {
        return INSTANCE.shouldSlayerReadyDeferred();
    }

    private void clearStateSecondary() {
        NebulaChatLogger.logText(this.getMacroName(), "Hatchling phase complete");
        trackedSet.clear();
        this.clearState();
        TIMESTAMP = -1L;
        secondaryEntry = TarantulaSlayerFeature.NoneKind.None;
    }

    public static final class ActionCallback implements Function1 {

        public static final TarantulaSlayerFeature.ActionCallback INSTANCE = new TarantulaSlayerFeature.ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof Spider;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static enum NoneKind {

        None, Hatchlings, SecondStage;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class SecondaryActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public SecondaryActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity2) {
            return entity2.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }

    public static final class AltActionCallback implements Function1 {

        public static final TarantulaSlayerFeature.AltActionCallback INSTANCE = new TarantulaSlayerFeature.AltActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof MagmaCube;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class FallbackActionCallback implements Function1 {

        public static final TarantulaSlayerFeature.FallbackActionCallback INSTANCE = new TarantulaSlayerFeature.FallbackActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof Bat;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class ExtraActionCallback implements Function1 {

        public static final TarantulaSlayerFeature.ExtraActionCallback INSTANCE = new TarantulaSlayerFeature.ExtraActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class EntitySnapshot {

        public final ArmorStand armorStand;

        public final long timestamp;

        public EntitySnapshot(ArmorStand armorStand2, long timestamp2) {
            this.armorStand = armorStand2;
            this.timestamp = timestamp2;
        }

        public final ArmorStand getArmorStand() {
            return this.armorStand;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }
    }

    public static final class AuxiliaryActionCallback implements Function1 {

        public static final TarantulaSlayerFeature.AuxiliaryActionCallback INSTANCE = new TarantulaSlayerFeature.AuxiliaryActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof Bat;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }



    public static final class ExtendedActionCallback implements Function1 {

        public final Vec3 position;

        public final double amount;

        public ExtendedActionCallback(Vec3 position2, double amount2) {
            this.position = position2;
            this.amount = amount2;
        }

        public final Boolean computeDistance(Entity entity2) {
            return entity2.position().distanceTo(this.position) < this.amount;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeDistance((Entity) obj);
        }
    }
}
