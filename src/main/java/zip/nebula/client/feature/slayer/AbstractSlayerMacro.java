package zip.nebula.client.feature.slayer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.MutableState;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.AutoHealPolicy;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.healing.HealingItemParser;
import zip.nebula.client.feature.combat.healing.HealingItemType;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.network.http.HypixelElectionService;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.Team;
import zip.nebula.client.feature.slayer.core.HotbarHeal;
import zip.nebula.client.feature.slayer.core.MaddoxSettings;
import zip.nebula.client.feature.slayer.core.MaddoxTarget;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerCleaveHelper;
import zip.nebula.client.feature.slayer.core.SlayerConsumableRestocker;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.core.SlayerShurikenHandler;
import zip.nebula.client.feature.slayer.core.SlayerShurikenSwapper;
import zip.nebula.client.feature.slayer.core.SlayerTapHandler;
import zip.nebula.client.feature.slayer.core.TwilightArrowPoisonManager;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;
public abstract class AbstractSlayerMacro extends SkyblockMacroBase implements FeatureBase {

    public final Class classValue;

    public final SkyblockRealm skyblockRealm;

    public final KeybindSetting context;

    public boolean enabled;

    public final String label;

    public final List items;

    public final List itemsPrimary;

    public final Map lookupMap;

    public final Map lookupMapPrimary;

    public boolean enabledPrimary;

    public int tickCounter;

    public AbstractSlayerMacro.Phase phase;

    public AbstractSlayerMacro.Mode mode;

    public AbstractSlayerMacro.NoneOption noneOption;

    public LivingEntity entity;

    public LivingEntity entityPrimary;

    public final CooldownTimer contextPrimary;

    public Villager villager;

    public int count;

    public final MeleeCombatStrategy jump;

    public final BowWeaponHandler contextSecondary;

    public WitherImpactController witherImpact;

    public final MeleeCombatStrategy jumpPrimary;

    public final BowWeaponHandler contextFallback;

    public WitherImpactController witherImpactPrimary;

    public List itemsSecondary;

    public final List itemsFallback;

    public final List itemsExtra;

    public boolean enabledSecondary;

    public Vec3 vec;

    public Vec3 vecPrimary;

    public final MacroStatsTracker.NamedEntry bosses;

    public final MacroStatsTracker.NamedEntry slayerXP;

    public final MacroStatsTracker.NamedEntry xPLeft;

    public final MacroStatsTracker.NamedEntry deaths;

    public long lastTimestampMs;

    public long timestamp;

    public long timestampPrimary;

    public long timestampSecondary;

    public long timestampFallback;

    public long timestampExtra;

    public final MutableState uiState;

    public final MutableState uiStatePrimary;

    public final Regex pattern;

    public final com.github.benmanes.caffeine.cache.Cache cache;

    public final com.github.benmanes.caffeine.cache.Cache cachePrimary;

    public final com.github.benmanes.caffeine.cache.Cache cacheSecondary;

    public Vec3 vecSecondary;

    public LivingEntity entitySecondary;

    public int countPrimary;

    public boolean enabledFallback;

    public boolean enabledExtra;

    public boolean enabledAux;

    public boolean enabledNext;

    public Vec3 vecFallback;

    public RotationHandle contextExtra;

    public final Set itemSet;

    public final Set itemSetPrimary;

    public LivingEntity entityFallback;

    public List itemsAux;

    public boolean enabledAlt;

    public final boolean enabledActive;

    public final boolean enabledCached;

    public final boolean enabledPending;

    public final boolean enabledCurrent;

    public final double distance;

    public final double distancePrimary;

    public final boolean enabledInitial;

    public static final int COUNT = 8;

    public static final void processAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro) { AbstractSlayerMacroTasks.processAbstractSlayerMacro(abstractSlayerMacro); }
    public static final boolean matchesLabel(String str, ItemStack stack) { return Objects.equals(SkyBlockItemUtils.resolveText(stack), str); }
    Vec3 getVec() { return AbstractSlayerMacroHelpers.getVec(this); }
    public static void processAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro, Vec3 vec2, boolean flag, Vec3 vec3, int idx, Object obj) { AbstractSlayerMacroTasks.processAbstractSlayerMacro(abstractSlayerMacro, vec2, flag, vec3, idx, obj); }

    @Subscribe
    public final void onSlayerBaseEntityAttack(PlayerInteractionEvent.EntityAttack entityAttack) {
        this.applyTimestampPrimary(System.nanoTime());
        this.updateStateNext();
        this.bosses.applyDistance(1.0);
        double xp = this.resolveSlayerXp(SlayerQuestTracker.INSTANCE.getCount());
        this.slayerXP.applyDistance(xp);
        if (this.xPLeft.getDistance() > 0.0) {
            this.xPLeft.applyDistancePrimary(RangesKt.coerceAtLeast(this.xPLeft.getDistance() - xp, 0.0));
        }
        this.clearRuntimeState();
        this.updateStateSecondary();
        PowerOrbAreaTracker.INSTANCE.resetState();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        this.applyNoneOption(AbstractSlayerMacro.NoneOption.Maddox);
        this.transitionSlayerPhase(AbstractSlayerMacro.Phase.PostKill);
    }

    public static final boolean matchesCombatPreset(CombatPreset combatPreset) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == combatPreset.getLocation() && (Boolean) combatPreset.getIsAtLocation().invoke();
    }

    public static final Unit onAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacro(abstractSlayerMacro); }
    public boolean supportsBossRecall() {
        return this.enabledCurrent;
    }

    static final void processAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro) { AbstractSlayerMacroHelpers.processAbstractSlayerMacroPrimary(abstractSlayerMacro); }
    public static final Unit onAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro, Vec3 vec2, String str) {
        abstractSlayerMacro.vec = vec2;
        return Unit.INSTANCE;
    }

    public double getBossEngagementDistance() {
        return this.distance;
    }

    public static final Unit onLabel(String str, AbstractSlayerMacro abstractSlayerMacro, int idx) { return AbstractSlayerMacroHelpers.onLabel(str, abstractSlayerMacro, idx); }
    public boolean allowsEarlyAbilityUse() { return AbstractSlayerMacroHelpers.allowsEarlyAbilityUse(this); }

    @Subscribe
    public final void onVariant(PlayerInteractionEvent.Variant variant) {
        if (!SlayerMainFeature.INSTANCE.getTargetInstantlyMiniBosses() || this.phase != AbstractSlayerMacro.Phase.SpawnBoss) {
            return;
        }
        NebulaChatLogger.logText(this.getMacroName(), "Mini boss spawning detected, transitioning to WaitForMiniBossSpawn at " + variant.getPosition());
        this.vecFallback = variant.getPosition();
        this.updateStateCurrent();
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseMovementKeys();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(this.count == 0);
        this.transitionSlayerPhase(AbstractSlayerMacro.Phase.WaitForMiniBossSpawn);
    }

    public boolean canEngageSlayerCombat() { return AbstractSlayerMacroHelpers.canEngageSlayerCombat(this); }
    public List getSecondarySpawnPoints() {
        return this.itemsFallback;
    }

    public static final void processAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro, Villager villager2) {
        abstractSlayerMacro.cache.put(villager2, Unit.INSTANCE);
        abstractSlayerMacro.clearRuntimeState();
    }

    public static final void processAbstractSlayerMacroSecondary(AbstractSlayerMacro abstractSlayerMacro) { AbstractSlayerMacroHelpers.processAbstractSlayerMacroSecondary(abstractSlayerMacro); }

    static final Unit onAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro, String str) {
        NebulaChatLogger.processTextPrimary("Failed to call Maddox.");
        ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, abstractSlayerMacro.getMacroName(), "Failed to call Maddox.", null, 0L, null, 28, null);
        return Unit.INSTANCE;
    }

    public final void transitionSlayerPhase(AbstractSlayerMacro.Phase phase2) {
        AbstractSlayerMacro.Phase prev = this.phase;
        if (prev != AbstractSlayerMacro.Phase.FightBoss && phase2 == AbstractSlayerMacro.Phase.FightBoss) {
            HotbarSlotStack.INSTANCE.applyText("slayer-");
            int bossSlot = this.getSoulflowSlotIndex();
            NebulaChatLogger.logText(this.getMacroName(), "Equipping boss weapon in slot " + bossSlot);
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, bossSlot, "slayer-killingbossweapon", null, 4, null);
        }
        if (prev != AbstractSlayerMacro.Phase.SpawnBoss && phase2 == AbstractSlayerMacro.Phase.SpawnBoss) {
            HotbarSlotStack.INSTANCE.applyText("slayer-");
            int mobSlot = SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
            NebulaChatLogger.logText(this.getMacroName(), "Equipping mob weapon in slot " + mobSlot);
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, mobSlot, "slayer-killingmobsweapon", null, 4, null);
        }
        NebulaRuntime.processCompletionCallbackSecondary(() -> AbstractSlayerMacro.processAbstractSlayerMacro(this, prev, phase2));
    }

    @Subscribe
    public final void onAlternateEntityAttack(PlayerInteractionEvent.AlternateEntityAttack alternateEntityAttack) {
        long now = System.nanoTime();
        if (this.timestamp > 0L) {
            this.applyTimestamp(now - this.timestamp);
        }
        this.timestamp = now;
        this.clearRuntimeState();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        InputController.INSTANCE.releaseMovementKeys();
        Entity spawned = alternateEntityAttack.getEntity();
        this.entity = spawned instanceof LivingEntity ? (LivingEntity) spawned : null;
        if (this.phase == AbstractSlayerMacro.Phase.FightBoss
            || this.phase == AbstractSlayerMacro.Phase.PreKill
            || (this.enabledAux && this.phase == AbstractSlayerMacro.Phase.PostKill)) {
            return;
        }
        this.applyMode(AbstractSlayerMacro.Mode.UseItems);
        this.transitionSlayerPhase(AbstractSlayerMacro.Phase.PreKill);
    }

    public static final boolean matchesAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro) {
        return !(abstractSlayerMacro.entity instanceof EnderMan);
    }

    public List getPrimarySpawnPoints() {
        return this.itemsSecondary;
    }

    void updateState() { AbstractSlayerMacroHelpers.updateState(this); }
    public static final void processAbstractSlayerMacroAlt(AbstractSlayerMacro abstractSlayerMacro, MacroInterruptType macroInterruptType) {
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroAlt(abstractSlayerMacro, macroInterruptType)));
    }

    private double resolveDistanceForEntity(LivingEntity livingEntity, List list) {
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        Vec3 eyePosition2 = livingEntity.getEyePosition();
        double distance2 = livingEntity.position().distanceTo(vec2);
        double horizDist = WorldUtils.horizontalDistance(livingEntity.position(), vec2);
        double value = Math.abs(livingEntity.getY() - vec2.y);
        double value2 = horizDist + value * value * 0.5;
        float amount = Math.abs(Rotation.COMPANION.getRotationSecondary().resolveRotationSecondary(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null)).getYaw());
        value2 += (double) amount / 6.0;
        double value3 = eyePosition.distanceTo(eyePosition2) + 0.25;
        boolean flag = RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, eyePosition, eyePosition2, value3, value3, ((java.util.function.Predicate) entity -> AbstractSlayerMacro.matchesEntity(livingEntity, (Entity) entity)), false, false, null, 224, null).getType() != HitResult.Type.ENTITY;
        if (flag) {
            value2 += 30.0 + distance2 * 2.0;
        } else if (distance2 > 16.0) {
            value2 += 10.0 + (distance2 - (double) 16) * 1.5;
        } else {
            value2 -= ((double) 16 - distance2) * 0.5;
        }
        boolean matched = this.canHandleEntityPrimary(livingEntity);
        if (matched && distance2 < 30.0) {
            double value4;
            if (SlayerMainFeature.INSTANCE.getTargetInstantlyMiniBosses()) {
                value4 = 120.0;
            } else {
                int idx = RangesKt.coerceIn(SlayerQuestTracker.INSTANCE.getCountSecondary(), 0, 100);
                value4 = 80.0 * (1.0 - RangesKt.coerceAtMost((double) idx / 80.0, 1.0));
            }
            double value5 = value4;
            value2 -= value5;
        }
        if (InfernoVanquisherWatcher.INSTANCE.canHandleLivingEntity(livingEntity)) {
            value2 += -100.0;
        }
        value2 += Random.Default.nextDouble(-5.0, 5.0);
        return value2 + this.scoreSlayerCandidate(livingEntity, list);
    }

    @Override
    public boolean shouldRegisterFailsafes() {
        return this.enabled;
    }

    @Override
    public void onFullPause() { this.updateStateSecondary(); }

    @Override
    public boolean onFailsafeResume() {
        if (SlayerQuestTracker.INSTANCE.getRevenantHorror() == null || SlayerQuestTracker.INSTANCE.getCount() <= 0) {
            SlayerQuestTracker.INSTANCE.updateEnabled();
            return false;
        }
        this.clearRuntimeState();
        SlayerQuestTracker.INSTANCE.updateExtraActive();
        this.transitionSlayerPhase(AbstractSlayerMacro.Phase.None);
        return true;
    }

    @Override
    public void resetTransientState() {
        this.transitionSlayerPhase(AbstractSlayerMacro.Phase.None);
        this.applyMode(AbstractSlayerMacro.Mode.None);
        this.lookupMap.clear();
        this.enabledPrimary = false;
        this.lookupMapPrimary.clear();
        this.tickCounter = 0;
        this.applyNoneOption(AbstractSlayerMacro.NoneOption.None);
        this.enabledFallback = false;
        this.enabledAux = false;
        this.enabledNext = false;
        this.vecFallback = null;
        this.vecSecondary = null;
        this.entitySecondary = null;
        this.countPrimary = -1;
        this.count = 0;
        this.updateStateNext();
        this.cache.invalidateAll();
        this.cachePrimary.invalidateAll();
        WardrobeSwapperTask.INSTANCE.stopTask();
        LoadoutSwapperTask.INSTANCE.stopTask();
        this.clearRuntimeState();
    }

    static final double resolveDistanceForCacheMap(HashMap map, AbstractSlayerMacro abstractSlayerMacro, List list, LivingEntity livingEntity) {
        Map map2 = map;
        Object obj = map2.get(livingEntity);
        Object item;
        if (obj == null) {
            Double value = abstractSlayerMacro.resolveDistanceForEntity(livingEntity, list);
            map2.put(livingEntity, value);
            item = value;
        } else {
            item = obj;
        }
        return ((Number) item).doubleValue();
    }

    @Override
    public AreaRequirement getOverlayHud() { return AbstractSlayerMacroHelpers.getOverlayHud(this); }

    @Override
    public boolean isBusy() {
        if (!this.prefersMeleeCombat()) {
            NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "This macro is not yet accessible. It's still in testing.");
            return false;
        }
        if (this.getContext().isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0) {
            int spawnSlot = SlayerMainFeature.INSTANCE.getSetupSlotForSpawning().intValue();
            int bossSlot = SlayerMainFeature.INSTANCE.getSetupSlotForKillingBoss().intValue();
            int hpThreshold = SlayerMainFeature.INSTANCE.getSwapSetupIfHealthUnder().intValue();
            int hpSlot = SlayerMainFeature.INSTANCE.getSetupSlotIfHealthUnder().intValue();
            if (spawnSlot <= 0 || bossSlot <= 0 || (hpThreshold > 0 && hpSlot <= 0)) {
                NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Setup swapping is enabled, but one or more setup slots are invalid.");
                return false;
            }
        }
        return true;
    }

    public final boolean refreshSlayerTargets() {
        List items2 = this.getItems();
        this.itemsAux = items2;
        HashMap map = new HashMap(items2.size() + 1);
        LivingEntity entity2 = this.entity;
        LivingEntity livingEntity = null;
        for (LivingEntity livingEntity2 : ((Iterable<LivingEntity>)(items2))) {
            if (!Objects.equals(livingEntity2, entity2) && (livingEntity == null || resolveDistanceForCacheMap(map, this, items2, livingEntity2) < resolveDistanceForCacheMap(map, this, items2, livingEntity))) {
                livingEntity = livingEntity2;
            }
        }
        this.entityFallback = livingEntity;
        if (livingEntity != null && entity2 != null && !MobHeadTextureUtil.matchesEntityPrimaryAlt(entity2) && (double) MinecraftAccessor.getPlayer().distanceTo(entity2) > 4.0 && resolveDistanceForCacheMap(map, this, items2, livingEntity) + (double) 20 < resolveDistanceForCacheMap(map, this, items2, entity2)) {
            if (!Objects.equals(this.entityPrimary, livingEntity)) {
                this.entityPrimary = livingEntity;
                this.contextPrimary.reset();
            }
            if (CooldownTimer.hasElapsedWithDefaults(this.contextPrimary, false, 1, null) || this.canHandleEntityPrimary(livingEntity) && !this.canHandleEntityPrimary(entity2)) {
                String macroName2 = this.getMacroName();
                String text = livingEntity.getName().getString();
                String str = "%.1f";
                Object[] objs = new Object[] { livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) };
                String formatted = String.format(str, objs);
                double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
                String text3 = formatted;
                String text4 = text;
                NebulaChatLogger.logText(macroName2, "Found better target " + text4 + " at " + text3 + " blocks away, with health: " + value + ".");
                this.entity = livingEntity;
                this.entityPrimary = null;
            }
        } else {
            this.entityPrimary = null;
        }
        if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(this.entity)) {
            boolean flag;
            if (this.entity == null) {
                flag = false;
            } else {
                LivingEntity entity3 = this.entity;
                flag = !this.canHandleEntityPrimary(entity3) && this.canHandleEntity(entity3);
            }
            if (!flag) {
                return !MobHeadTextureUtil.matchesEntityPrimaryAlt(this.entity);
            }
        }
        if (this.entity != null) {
            LivingEntity entity4 = this.entity;
            this.cache.put(entity4, Unit.INSTANCE);
        }
        NebulaChatLogger.logText(this.getMacroName(), "Current target is dead or found better target...");
        if (livingEntity == null) {
            NebulaChatLogger.logText(this.getMacroName(), "No mobs found, waiting...");
            this.transitionSlayerPhase(AbstractSlayerMacro.Phase.LookingForMobs);
            return false;
        } else {
            this.entity = livingEntity;
            String macroName3 = this.getMacroName();
            String text2 = livingEntity.getName().getString();
            String text5 = "%.1f";
            Object[] objs2 = new Object[] { livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) };
            String formatted2 = String.format(text5, objs2);
            double value2 = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
            String text6 = formatted2;
            String text7 = text2;
            NebulaChatLogger.logText(macroName3, "New target: " + text7 + " at " + text6 + " blocks away, with health: " + value2 + ".");
            return !MobHeadTextureUtil.matchesEntityPrimaryAlt(this.entity);
        }
    }

    public abstract boolean isBossInAttackRange();

    public static final Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroPrimary(abstractSlayerMacro); }
    public static final List computeItems(AbstractSlayerMacro abstractSlayerMacro) {
        return abstractSlayerMacro.itemsAux;
    }

    public static final Unit runCallback() {
        NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Failed to change setup.");
        return Unit.INSTANCE;
    }

    void applyTimestamp(long longVal) { AbstractSlayerMacroHelpers.applyTimestamp(this, longVal); }

    @Subscribe
    public final void onSlayerBaseSecondaryVariant(PlayerInteractionEvent.SecondaryVariant secondaryVariant) {
        if (this.isTravelling() && !this.getContext().isAllowHealing()) {
            return;
        }
        this.enabledExtra = this.getContext().isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0;
        this.resetTransientState();
        if (this.isTravelling()) {
            if (SlayerMaddoxNavigator.applyWithDefaults(SlayerMaddoxNavigator.INSTANCE, null, 1, null)) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                this.completeTravel();
            }
            return;
        }
        if (RouteExecutor.INSTANCE.isRunning()) {
            if (SlayerMaddoxNavigator.applyWithDefaults(SlayerMaddoxNavigator.INSTANCE, null, 1, null)) {
                RouteExecutor.INSTANCE.stopTask();
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                this.onReturned();
            }
            return;
        }
        this.onReturned();
    }

    public void scanSlayerEntities() {
        Object obj = null;
        if (!this.getItems().isEmpty()) {
            this.vecSecondary = null;
            this.entitySecondary = null;
            this.countPrimary = -1;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.transitionSlayerPhase(AbstractSlayerMacro.Phase.SpawnBoss);
        } else {
            Vec3 vec2 = MinecraftAccessor.getPlayer().position();
            if (this.vecSecondary == null || WorldUtils.horizontalDistance(vec2, this.vecSecondary) < 3.0) {
                if (this.entitySecondary != null) {
                    LivingEntity entitySecondary2 = this.entitySecondary;
                    this.cache.put(entitySecondary2, Unit.INSTANCE);
                }
                this.entitySecondary = this.getEntity();
                List list;
                try {
                    list = CollectionsKt.toList(this.cacheSecondary.asMap().keySet());
                } catch (NoSuchElementException ex) {
                    list = CollectionsKt.emptyList();
                }
                Iterable iterable = list;
                ArrayList list2 = new ArrayList();
                ArrayList list3 = new ArrayList();
                for (Object item : iterable) {
                    Vec3 vec3 = (Vec3) item;
                    if (WorldUtils.horizontalDistance(vec3, vec2) < 3.0) { list2.add(item); } else { list3.add(item); }
                }
                Pair pair = new Pair(list2, list3);
                List list4 = (List) pair.component1();
                List list5 = (List) pair.component2();
                this.cacheSecondary.invalidateAll(list4);
                Iterable iterable2 = list5;
                Iterator it = iterable2.iterator();
                Object item2;
                if (!it.hasNext()) {
                    item2 = null;
                } else {
                    Object item3 = it.next();
                    if (!it.hasNext()) {
                        item2 = item3;
                    } else {
                        Vec3 vec4 = (Vec3) item3;
                        double horizDist = WorldUtils.horizontalDistance(vec4, vec2);
                        do {
                            Object item4 = it.next();
                            Vec3 vec5 = (Vec3) item4;
                            double horizDist2 = WorldUtils.horizontalDistance(vec5, vec2);
                            if (Double.compare(horizDist, horizDist2) > 0) {
                                item3 = item4;
                                horizDist = horizDist2;
                            }
                        } while (it.hasNext());
                        item2 = item3;
                    }
                }
                label87: {
                    obj = item2;
                    if (this.entitySecondary != null) {
                        item2 = this.entitySecondary.position();
                        if (item2 != null) {
                            break label87;
                        }
                    }
                    item2 = obj;
                    if (obj == null) {
                        item2 = this.transformVec(vec2);
                    }
                }
                Vec3 vec6 = (Vec3) item2;
                if (vec6 == null) {
                    this.vecSecondary = null;
                    this.transitionSlayerPhase(AbstractSlayerMacro.Phase.SpawnBoss);
                    return;
                }
                String text = this.entitySecondary != null ? "a mob without a name tag" : (obj != null ? "a recent kill spot" : "a wander point");
                item2 = this.getMacroName();
                double value = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(vec6, vec2), 1);
                NebulaChatLogger.logText((String) item2, "Wandering to " + text + " " + value + " away");
                this.vecSecondary = vec6;
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            Vec3 vec7 = MobHeadTextureUtil.transformVec(this.vecSecondary);
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec7);
            MacroTravelSettings travelConfig2 = this.getTravelConfig();
            PathRotationSettings rotationSettings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), 0.0, false, 111, null);
            WalkSettings walkSettings = new WalkSettings(rotationSettings, true);
            PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, spatialTarget, travelConfig2, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> AbstractSlayerMacro.onAbstractSlayerMacroPrimary(this, (java.lang.String) str)), 2.0, walkSettings), null, 8, null);
        }
    }

    public final boolean isPreKillItemStep() {
        return this.phase == AbstractSlayerMacro.Phase.PreKill && this.mode == AbstractSlayerMacro.Mode.UseItems;
    }

    public static final Unit onAbstractSlayerMacroSecondary(AbstractSlayerMacro abstractSlayerMacro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroSecondary(abstractSlayerMacro); }
    public final com.github.benmanes.caffeine.cache.Cache getEntityScoreCache() {
        return this.cache;
    }

    private void applyLabel(String str, int idx, Function1 callback) {
        int index = this.tickCounter++;
        InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) stack -> AbstractSlayerMacro.matchesLabel(str, (ItemStack) stack))), idx, 0, true, ((kotlin.jvm.functions.Function1) boolVal -> AbstractSlayerMacro.onAbstractSlayerMacroAlt(this, callback, ((java.lang.Boolean) boolVal).booleanValue())), 4, null);
    }

    public final boolean isAutoHealEnabled() {
        return SlayerMainFeature.INSTANCE.getKillingMiniBossWeaponSlot().intValue() > 0;
    }

    public abstract boolean prefersMeleeCombat();

    public static final Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro, String str) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroPrimary(abstractSlayerMacro, str); }
    public void onSlayerPhaseCleanup() {
    }


    public static final void processAbstractSlayerMacroFallback(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.applyNoneOption(AbstractSlayerMacro.NoneOption.None);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroAux(abstractSlayerMacro)));
    }

    double resolveSlayerXp(int idx) {
        double value = HypixelElectionService.INSTANCE.matchesEntriesList("Slayer XP Buff") ? 1.25 : (HypixelElectionService.INSTANCE.matchesEntriesList("Work Harder") ? 1.5 : 1.0);
        return this.getContext().evaluateNativeThreshold(idx, value);
    }

    private List getItems() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) { return CollectionsKt.emptyList(); } else {
            LocalPlayer player2 = player;
            Vec3 vec2 = player2.position();
            double y = player2.getY();
            ArrayList list = new ArrayList();
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
                LevelEntityGetter levelEntityGetter = MobHeadTextureUtil.computeLevelEntityGetter(level);
                if (levelEntityGetter != null) {
                    LevelEntityGetter levelEntityGetter2 = levelEntityGetter;
                    Iterator it = levelEntityGetter2.getAll().iterator();
                    while (true) {
                        LivingEntity livingEntity;
                        Vec3 vec3;
                        while (true) {
                            if (!it.hasNext()) {
                                return list;
                            }
                            Entity entity2 = (Entity) it.next();
                            if (this.classValue.isInstance(entity2)) {
                                livingEntity = (LivingEntity) this.classValue.cast(entity2);
                                vec3 = livingEntity.position();
                                if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) && livingEntity.tickCount >= 10 && !livingEntity.isInvisible() && !(vec3.distanceToSqr(vec2) > 65536.0) && (!(Math.abs(livingEntity.getY() - y) >= 4.0) || !(WorldUtils.horizontalDistance(vec3, vec2) < 2.0)) && !(livingEntity instanceof ArmorStand) && !(livingEntity instanceof LocalPlayer)) {
                                    if (!(livingEntity instanceof RemotePlayer)) {
                                        break;
                                    }
                                    PlayerTeam team = livingEntity.getTeam();
                                    if ((team != null ? team.getNameTagVisibility() : null) == Visibility.NEVER) {
                                        break;
                                    }
                                }
                            }
                        }
                        if (this.cache.getIfPresent(livingEntity) == null) {
                            Iterable primarySpawnPoints = this.getPrimarySpawnPoints();
                            boolean flag;
                            if (primarySpawnPoints instanceof Collection && ((Collection) primarySpawnPoints).isEmpty()) {
                                flag = false;
                            } else {
                                Iterator it2 = primarySpawnPoints.iterator();
                                flag = false;
                                while (it2.hasNext()) {
                                    Object obj = it2.next();
                                    SpatialRegion spatialRegion = (SpatialRegion) obj;
                                    if (spatialRegion.containsPoint(vec3)) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                            if (!flag) {
                                SlayerBossMatcher entry = SlayerQuestTracker.INSTANCE.getEntry();
                                if ((!(entry != null) || (!entry.isBossEntity(livingEntity))) && !this.canHandleEntity(livingEntity) && (this.canHandleEntityPrimary(livingEntity) || InfernoVanquisherWatcher.INSTANCE.canHandleLivingEntity(livingEntity) || this.isValidSlayerMob(livingEntity))) { list.add(livingEntity); }
                            }
                        }
                    }
                }
            }
            return CollectionsKt.emptyList();
        }
    }

    public static final Unit onAbstractSlayerMacroFallback(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.enabledFallback = true;
        return Unit.INSTANCE;
    }

    public double getBossRetreatDistance() {
        return this.distancePrimary;
    }

    boolean isReady() {
        return this.itemSetPrimary.contains(this.phase) || SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null || SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.BossSpawning || SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.BossSpawned;
    }

    public Integer getActiveWeaponSlot() {
        return null;
    }

    public static final Unit onAbstractSlayerMacroSecondary(AbstractSlayerMacro abstractSlayerMacro, String str) {
        NebulaChatLogger.processTextSecondary(abstractSlayerMacro.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(abstractSlayerMacro, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }


    public abstract CombatPreset getConfiguredReturnRoute();

    void setUiStatePrimary(long longVal) {
        MutableState uiStatePrimary2 = this.uiStatePrimary;
        Long val = longVal;
        uiStatePrimary2.setValue(val);
    }

    public abstract double scoreSlayerCandidate(LivingEntity livingEntity, List list);

    @Override
    public void onDisable() {
        this.updateStateSecondary();
        PowerOrbAreaTracker.INSTANCE.resetState();
        this.phase = AbstractSlayerMacro.Phase.None;
    }



    @Override
    public String getNoReturnReason() {
        return this.label;
    }

    public final boolean isWithinSlayerArena(LivingEntity livingEntity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double value = player.entityInteractionRange();
        return livingEntity.getBoundingBox().distanceToSqr(player.getEyePosition()) <= value * value && !JumpTrajectorySimulator.INSTANCE.isState();
    }

    @Override
    public void clearRuntimeState() { AbstractSlayerMacroHelpers.clearRuntimeState(this); }
    public static final Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.enabledFallback = true;
        return Unit.INSTANCE;
    }

    void updateStatePrimary() { AbstractSlayerMacroHelpers.updateStatePrimary(this); }
    public abstract boolean shouldTriggerSlayerFailsafe();

    public static final boolean matchesFunction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public List getHazardAvoidanceZones() {
        return this.itemsExtra;
    }

    public SkyblockRealm getSlayerDimension() {
        return this.skyblockRealm;
    }

    static final Unit onAbstractSlayerMacroFallback(AbstractSlayerMacro abstractSlayerMacro, String str) {
        NebulaChatLogger.processTextPrimary("Failed to call Maddox.");
        ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, abstractSlayerMacro.getMacroName(), "Failed to call Maddox.", null, 0L, null, 28, null);
        return Unit.INSTANCE;
    }

    void applyNoneOption(AbstractSlayerMacro.NoneOption noneOption2) { AbstractSlayerMacroHelpers.applyNoneOption(this, noneOption2); }
    void applyMinutes(SlayerConsumableRestocker slayerConsumableRestocker, double doubleVal) {
        MacroInterruptType restockReason = slayerConsumableRestocker.getRestockReason();
        this.pause(restockReason);
        slayerConsumableRestocker.beginRestock(Unit.INSTANCE, new SlayerConsumableRestocker.StateData(doubleVal, ((Runnable) () -> AbstractSlayerMacro.processAbstractSlayerMacroAlt(this, restockReason))));
    }

    public static final Unit onAbstractSlayerMacroAlt(AbstractSlayerMacro abstractSlayerMacro, Function1 callback, boolean flag) {
        abstractSlayerMacro.tickCounter = RangesKt.coerceAtLeast(abstractSlayerMacro.tickCounter - 1, 0);
        callback.invoke(flag);
        return Unit.INSTANCE;
    }

    public boolean usesDynamicReturnRoute() {
        return this.enabledPending;
    }

    public static final Unit onAbstractSlayerMacroAux(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.applyNoneOption(AbstractSlayerMacro.NoneOption.WardrobeChange);
        return Unit.INSTANCE;
    }

    public final void moveAwayFromPosition(Vec3 vec2, boolean flag, Vec3 vec3) { AbstractSlayerMacroHelpers.moveAwayFromPosition(this, vec2, flag, vec3); }
    Integer getIndex() { return AbstractSlayerMacroTasks.getIndex(this); }

    @Override
    public boolean shouldReturnBack() {
        return this.itemSet.contains(this.phase) && SlayerQuestTracker.INSTANCE.getCountSecondary() < 80 && !SlayerMaddoxNavigator.INSTANCE.isRunning();
    }

    void updateStateSecondary() { AbstractSlayerMacroHelpers.updateStateSecondary(this); }
    public static final void processVillager(Villager villager2, AbstractSlayerMacro abstractSlayerMacro) { AbstractSlayerMacroTasks.processVillager(villager2, abstractSlayerMacro); }
    Integer resolveIndexForEntity(LivingEntity livingEntity) {
        CombatStrategy combatStrategy = this.selectCombatStance(livingEntity);
        return combatStrategy instanceof WitherImpactController ? (combatStrategy instanceof WitherImpactController ? (WitherImpactController) combatStrategy : null).getCount() : null;
    }

    public static final void processAbstractSlayerMacroExtra(AbstractSlayerMacro abstractSlayerMacro) { NebulaChatLogger.processTextAlternate(abstractSlayerMacro.getMacroName(), "Successfully returned!"); }
    void updateStateFallback() { AbstractSlayerMacroHelpers.updateStateFallback(this); }

    @Override
    public void onReturned() {
        if (this.enabledExtra) {
            this.updateState();
            return;
        }
        if (SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.None) {
            this.transitionSlayerPhase(AbstractSlayerMacro.Phase.LookingForMobs);
            return;
        }
        SlayerBossType bossType = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        int tier = SlayerQuestTracker.INSTANCE.getCount();
        if (bossType == null || tier <= 0) {
            String msg = "Couldn't fetch previous Slayer Boss information. Can't call Maddox.";
            NebulaChatLogger.processTextSecondary(this.getMacroName(), msg);
            ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, this.getMacroName(), msg, null, 0L, null, 28, null);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        SlayerMaddoxNavigator.INSTANCE.updateMaddoxTarget(
            new MaddoxTarget(bossType, tier),
            new MaddoxSettings(() -> AbstractSlayerMacro.processAbstractSlayerMacroAlt(this), str -> AbstractSlayerMacro.onAbstractSlayerMacroFallback(this, (String) str), false, 4, null)
        );
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return this.context;
    }

    public int getSoulflowSlotIndex() {
        return SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
    }

    @Override
    public boolean onEnable() {
        SkyblockRealm realm = this.getSlayerDimension();
        SlayerQuestStage stage = SlayerQuestTracker.INSTANCE.resolveNone(realm);
        SlayerBossType bossType = SlayerQuestTracker.INSTANCE.resolveSnapshotStateSecondary(realm);
        int tier = SlayerQuestTracker.INSTANCE.resolveSnapshotState(realm);
        boolean needsQuest = stage == SlayerQuestStage.None || stage == SlayerQuestStage.BossSlain;
        if (needsQuest && (bossType == null || tier <= 0)) {
            NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "You don't have an active Slayer quest. Please start a Slayer quest to use the macro.");
            return false;
        }
        this.enabledExtra = false;
        this.resetTransientState();
        this.updateStatePending();
        if (!this.shouldTriggerSlayerFailsafe()) {
            return false;
        }
        String bossLabel = bossType != null ? bossType.getLabel() : null;
        if (SlayerMainFeature.INSTANCE.getUseShuriken()) {
            SlayerShurikenHandler.INSTANCE.applyLabel(this.getMacroName(), this.getContext().isAllowWaterAvoidance(), bossLabel);
        }
        if (SlayerMainFeature.INSTANCE.getAutoTap()) {
            SlayerTapHandler.INSTANCE.applyLabel(this.getMacroName(), this.getContext().isAllowKiting(), bossLabel);
        }
        this.transitionSlayerPhase(SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null ? AbstractSlayerMacro.Phase.FightBoss : AbstractSlayerMacro.Phase.LookingForMobs);
        if (needsQuest) {
            this.transitionSlayerPhase(AbstractSlayerMacro.Phase.None);
            SlayerMaddoxNavigator.INSTANCE.updateMaddoxTarget(
                new MaddoxTarget(bossType, tier),
                new MaddoxSettings(() -> AbstractSlayerMacro.processAbstractSlayerMacroPrimary(this), str -> AbstractSlayerMacro.onAbstractSlayerMacro(this, (String) str), false, 4, null)
            );
        }
        return true;
    }

    void applyTimestampPrimary(long longVal) { AbstractSlayerMacroHelpers.applyTimestampPrimary(this, longVal); }
    void setUiState(long longVal) {
        MutableState uiState2 = this.uiState;
        Long val = longVal;
        uiState2.setValue(val);
    }

    @Subscribe
    public final void onFallbackVariant(PlayerInteractionEvent.FallbackVariant fallbackVariant) { AbstractSlayerMacroHelpers.onFallbackVariant(this, fallbackVariant); }
    public void onSlayerBossTickEnd() {
    }

    public static final void processAbstractSlayerMacroAux(AbstractSlayerMacro abstractSlayerMacro) {
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroAlt(abstractSlayerMacro)));
    }

    boolean isReadyPrimary() {
        if (this.tickCounter > 0) {
            return true;
        } else if (this.lookupMapPrimary.isEmpty()) {
            return false;
        } else {
            Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
            final kotlin.jvm.functions.Function1 captured1 = intVal -> AbstractSlayerMacro.matchesInventory(inventory, (java.lang.Integer) intVal);
            this.lookupMapPrimary.keySet().removeIf(((java.util.function.Predicate) arg -> AbstractSlayerMacro.matchesFunction(captured1, arg)));
            if (this.lookupMapPrimary.isEmpty()) {
                return false;
            } else if (ActionLockRegistry.INSTANCE.isAnyLockActive()) {
                return true;
            } else {
                Map map = MapsKt.toMap(this.lookupMapPrimary);
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                    int idx = ((Number) entry.getKey()).intValue();
                    String value = (String) entry.getValue();
                    NebulaChatLogger.logText(this.getMacroName(), "Swapping " + value + " back into hotbar slot " + (idx + 1));
                    this.applyLabel(value, idx, ((kotlin.jvm.functions.Function1) boolVal -> AbstractSlayerMacro.onAbstractSlayerMacroSecondary(this, idx, ((java.lang.Boolean) boolVal).booleanValue())));
                }
                return true;
            }
        }
    }

    static final void processAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro, AbstractSlayerMacro.Phase phase2, AbstractSlayerMacro.Phase phase3) { AbstractSlayerMacroHelpers.processAbstractSlayerMacro(abstractSlayerMacro, phase2, phase3); }

    @Subscribe
    public final void onSlayerBaseWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTransientState();
        PowerOrbAreaTracker.INSTANCE.resetState();
    }

    @Subscribe
    public final void onDirectVariant(PlayerInteractionEvent.DirectVariant directVariant) {
        this.updateStateCurrent();
        this.clearRuntimeState();
        NebulaChatLogger.logText("Boss spawning on event");
        if (this.enabledAux) {
            return;
        }
        if (directVariant.isEnabled() || directVariant.isPrimaryEnabled()) {
            this.applyMode(AbstractSlayerMacro.Mode.UseItems);
            this.transitionSlayerPhase(AbstractSlayerMacro.Phase.PreKill);
        } else {
            this.transitionSlayerPhase(AbstractSlayerMacro.Phase.WaitingForBossSpawn);
        }
    }

    @Subscribe
    public final void onSlayerBaseTickStart(ClientTickEvent.Start start) {
        if (this.count > 0) {
            int count2 = this.count;
            this.count = count2 + -1;
        }
        PowerOrbAreaTracker.INSTANCE.processTarget();
        if (this.isPaused()) {
            if (this.isTravelling() && this.getPauseReason() == MacroInterruptType.TRAVEL) {
                CombatPreset combatPreset = this.resolveActiveSlayerRoute();
                boolean flag;
                if (combatPreset != null) {
                    CombatPreset combatPreset2 = combatPreset;
                    flag = this.canHandleCombatPreset(combatPreset2);
                } else {
                    flag = false;
                }
                if (flag) {
                    NebulaChatLogger.logText(this.getMacroName(), "Mobs to kill in " + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT() + ", ending the return early");
                    this.completeTravel();
                    return;
                }
            }
            if (this.itemSetPrimary.contains(this.phase) && this.getPauseReason() == MacroInterruptType.AUTO_SELL) {
                AutoSellFeature.INSTANCE.updateAutoSellNow();
                this.unpause(MacroInterruptType.AUTO_SELL);
            }
            if (!this.itemSet.contains(this.phase) && this.getPauseReason() == MacroInterruptType.PRIMAL_FEAR) {
                PrimalFearHandlerFeature.INSTANCE.updateFearHandlerNext();
            }
        } else if (!this.enabledExtra || !WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
            if (PathfindingMapCache.INSTANCE.isActive()) {
                if (RouteExecutor.INSTANCE.isRunning()) {
                    if (!this.isReady()) {
                        CombatPreset combatPreset3 = this.resolveActiveSlayerRoute();
                        if (combatPreset3 != null) {
                            CombatPreset combatPreset4 = combatPreset3;
                            if ((Boolean) combatPreset4.getIsAtLocation().invoke() || this.canHandleCombatPreset(combatPreset4)) {
                                RouteExecutor.INSTANCE.stopIfRunning();
                                this.onReturned();
                            }
                        }
                        return;
                    }
                    NebulaChatLogger.logText(this.getMacroName(), "Boss fight started, stopping the return route");
                    RouteExecutor.INSTANCE.stopTask();
                }
                CombatPreset combatPreset5 = this.resolveActiveSlayerRoute();
                if (combatPreset5 != null) {
                    CombatPreset combatPreset6 = combatPreset5;
                    if (!this.isReady() && !(Boolean) combatPreset6.getIsAtLocation().invoke() && !RouteExecutor.INSTANCE.isRunning() && !SlayerMaddoxNavigator.INSTANCE.isRunning() && this.entity == null && this.itemSet.contains(this.phase) && !this.canHandleCombatPreset(combatPreset6)) {
                        this.clearRuntimeState();
                        NamedSettingOption targetLocation2 = this.getTargetLocation();
                        if (targetLocation2 != null) {
                            Runnable task = () -> AbstractSlayerMacro.processAbstractSlayerMacroExtra(this);
                            Runnable task2 = () -> AbstractSlayerMacro.processAbstractSlayerMacroNext(this);
                            RouteExecutor.INSTANCE.processTargetPrimary(targetLocation2, new RouteExecutor.RouteExecutorSettings(false, false, true, true, true, true, null, null, null, null, null, 0.0, task, task2, 4034, null));
                            return;
                        }
                    }
                }
                if (this.getContext().isAllowMovement() && this.shouldReturnBack() && SlayerMainFeature.INSTANCE.getAutoRefillArrows() && ArrowQuiverRefillTask.INSTANCE.canHandleSettings(new ArrowQuiverRefillTask.Settings(ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(SlayerMainFeature.INSTANCE.getArrowType()), ((Runnable) () -> AbstractSlayerMacro.processAbstractSlayerMacroAux(this)), ((kotlin.jvm.functions.Function1) str -> AbstractSlayerMacro.onAbstractSlayerMacroSecondary(this, (java.lang.String) str)), this.getActiveWeaponSlot(), SlayerMainFeature.INSTANCE.getArrowMaterialsFromSacks()))) { this.pause(MacroInterruptType.ARROW_REFILL); } else if (this.getContext().isAllowWaterAvoidance() && this.shouldReturnBack() && this.entity == null && SlayerMainFeature.INSTANCE.getUseShuriken() && SlayerShurikenSwapper.INSTANCE.canHandleEnabled(SlayerMainFeature.INSTANCE.getAutoBuyShurikens())) { this.applyMinutes(SlayerShurikenSwapper.INSTANCE, SlayerMainFeature.INSTANCE.getShurikenMaxPrice().doubleValue()); } else if (this.getContext().isAllowKiting() && this.shouldReturnBack() && this.entity == null && SlayerMainFeature.INSTANCE.getAutoTap() && SlayerMainFeature.INSTANCE.getAutoBuyTap() && TwilightArrowPoisonManager.INSTANCE.needsRestockPurchase()) { this.applyMinutes(TwilightArrowPoisonManager.INSTANCE, SlayerMainFeature.INSTANCE.getTapMaxPrice().doubleValue()); } else if (!this.shouldReturnBack() || !this.isBossHazardActive()) {
                    if (this.shouldReturnBack() && this.entity == null && PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                        PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                    } else if ((this.phase == AbstractSlayerMacro.Phase.LookingForMobs || this.phase == AbstractSlayerMacro.Phase.SpawnBoss) && InfernoVanquisherWatcher.INSTANCE.isPosition()) { this.updateStateAlt(); } else {
                        this.updateStateFallback();
                        switch(this.phase) {
                            case None:
                                if (this.enabledExtra && !SlayerMaddoxNavigator.INSTANCE.isRunning()) { this.onReturned(); }
                                break;
                            case LookingForMobs:
                                this.scanSlayerEntities();
                                break;
                            case SpawnBoss:
                                if (this.shouldDeployPowerOrb()) {
                                    return;
                                }
                                this.performSlayerAttack();
                                break;
                            case WaitForMiniBossSpawn:
                                this.updateStateCached();
                                break;
                            case WaitingForBossSpawn:
                                processAbstractSlayerMacro(this, null, false, null, 7, null);
                                this.onSlayerPhaseCleanup();
                                break;
                            case PreKill:
                                this.resetState();
                                this.onSlayerBossTickEnd();
                                if (SlayerMainFeature.INSTANCE.getAutoTap() && this.getContext().isAllowKiting()) {
                                    SlayerTapHandler.INSTANCE.updateState();
                                }
                                break;
                            case FightBoss:
                                LivingEntity livingEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
                                this.entity = livingEntity instanceof LivingEntity ? livingEntity : null;
                                if (SlayerBossEntityTracker.INSTANCE.getLivingEntity() == null) {
                                    Vec3 position = SlayerBossEntityTracker.INSTANCE.getPosition();
                                    if (position == null) {
                                        position = SlayerBossEntityTracker.INSTANCE.getSecondaryPosition();
                                    }
                                    processAbstractSlayerMacro(this, position, false, null, 6, null);
                                } else { this.updateStateAux(); }
                                if (this.canEngageSlayerCombat()) {
                                    FireVeilController.INSTANCE.stopTask();
                                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                    RotationController.INSTANCE.stopTask();
                                    return;
                                }
                                if (this.allowsEarlyAbilityUse()) {
                                    return;
                                }
                                livingEntity = this.entity;
                                boolean matched = SlayerMainFeature.INSTANCE.getUseShuriken() && this.getContext().isAllowWaterAvoidance();
                                boolean matched2 = SlayerMainFeature.INSTANCE.getAutoTap() && this.getContext().isAllowKiting();
                                if (livingEntity == null) {
                                    if (matched && this.shouldHoldSlayerPosition()) {
                                        SlayerShurikenHandler.INSTANCE.updateState();
                                    }
                                    if (matched2) {
                                        SlayerTapHandler.INSTANCE.updateStatePrimary();
                                    } else {
                                        SlayerTapHandler.INSTANCE.updateStateSecondary();
                                    }
                                } else {
                                    boolean matched3 = (matched || matched2) && this.isBossDirectlyAttackable();
                                    if (matched && SlayerShurikenHandler.INSTANCE.canHandleEntity(livingEntity, matched3 && this.usesDynamicReturnRoute())) {
                                        FireVeilController.INSTANCE.stopIfRunning();
                                        return;
                                    }
                                    if (!matched2) {
                                        SlayerTapHandler.INSTANCE.updateStateSecondary();
                                    } else {
                                        SlayerTapHandler.INSTANCE.applyEntity(livingEntity, matched3 && this.supportsBossRecall());
                                    }
                                }
                                this.tickSlayerBossCombat();
                                break;
                            case PostKill:
                                this.updateStateInitial();
                                break;
                            default:
                                throw new NoWhenBranchMatchedException();
                        }
                    }
                }
            }
        }
    }

    public static final void processAbstractSlayerMacroNext(AbstractSlayerMacro abstractSlayerMacro) {
        NebulaChatLogger.processTextSecondary(abstractSlayerMacro.getMacroName(), "Failed to return!");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(abstractSlayerMacro, MacroLifecycleManager.Mode.ERROR);
    }

    public int getSlayerHealSlot(LivingEntity livingEntity) {
        return this.isAutoHealEnabled() && this.isTargetBossEntity(livingEntity) ? SlayerMainFeature.INSTANCE.getKillingMiniBossWeaponSlot().intValue() - 1 : SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        CombatPreset combatPreset = this.resolveActiveSlayerRoute();
        return combatPreset != null ? combatPreset.getRoute() : null;
    }


    public static final Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro abstractSlayerMacro, Entry entry, boolean flag) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroExtra(abstractSlayerMacro, entry, flag); }
    public static final boolean matchesAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro) { return abstractSlayerMacro.requiresSpecialBossPrep(); }
    public static final Unit onAbstractSlayerMacroNext(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.onReturned();
        return Unit.INSTANCE;
    }

    void updateStateExtra() { AbstractSlayerMacroHelpers.updateStateExtra(this); }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
        this.resetSlayerBossState();
    }

    public boolean requiresSpecialBossPrep() {
        return this.enabledInitial;
    }

    public static final Unit onAbstractSlayerMacroAlt(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.unpause(MacroInterruptType.ARROW_REFILL);
        return Unit.INSTANCE;
    }

    void updateStateAux() { AbstractSlayerMacroHelpers.updateStateAux(this); }

    @Override
    public abstract SettingCategory getSettingCategory();


    void updateStateNext() {
        this.lastTimestampMs = 0L;
        this.timestamp = 0L;
    }










    public abstract void resetSlayerBossState();

    @Subscribe
    public final void onAlternateVariant(PlayerInteractionEvent.AlternateVariant alternateVariant) {
        this.enabledAux = true;
    }

    boolean canHandleVillager(Villager villager2) { return AbstractSlayerMacroHelpers.canHandleVillager(this, villager2); }
    public boolean isBossDirectlyAttackable() {
        return this.enabledCached;
    }

    public final long getLastBossKillTime() {
        androidx.compose.runtime.State uiState2 = this.uiState;
        return ((Number) uiState2.getValue()).longValue();
    }

    public abstract void tickSlayerBossCombat();

    SlayerCombatProfile getContext() { return AbstractSlayerMacroHelpers.getContext(this); }

    @Subscribe
    public final void onPrimaryVariant(PlayerInteractionEvent.PrimaryVariant primaryVariant) {
        this.clearRuntimeState();
        this.transitionSlayerPhase(AbstractSlayerMacro.Phase.SpawnBoss);
    }

    public AbstractSlayerMacro(Class classValue2) {
        super("Slayer Macro", SlayerModule.INSTANCE, null, 0L, 12, null);
        this.classValue = classValue2;
        this.skyblockRealm = SkyblockRealm.OVERWORLD;
        this.context = SlayerMainFeature.INSTANCE.getToggleSlayerMacro();
        this.label = "Select a Return Route in the " + this.getMacroName() + " settings.";
        String[] strs = new String[] { "RADIANT_POWER_ORB", "MANA_FLUX_POWER_ORB", "OVERFLUX_POWER_ORB", "PLASMAFLUX_POWER_ORB" };
        this.items = CollectionsKt.listOf(strs);
        Collection items2 = this.items;
        strs = new String[] { "WARNING_FLARE", "ALERT_FLARE", "SOS_FLARE", "WEIRD_TUBA", "WEIRDER_TUBA" };
        this.itemsPrimary = CollectionsKt.plus(items2, CollectionsKt.listOf(strs));
        this.lookupMap = new LinkedHashMap();
        this.lookupMapPrimary = new LinkedHashMap();
        this.phase = AbstractSlayerMacro.Phase.None;
        this.mode = AbstractSlayerMacro.Mode.None;
        this.noneOption = AbstractSlayerMacro.NoneOption.None;
        this.contextPrimary = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
        this.jump = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.matchesAbstractSlayerMacroPrimary(this)), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.matchesAbstractSlayerMacroFallback(this))));
        this.contextSecondary = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.matchesAbstractSlayerMacroSecondary(this))));
        this.witherImpact = new WitherImpactController(null, 0, 3, null);
        this.jumpPrimary = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.matchesAbstractSlayerMacroExtra(this)), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.matchesAbstractSlayerMacro(this))));
        this.contextFallback = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null));
        this.witherImpactPrimary = new WitherImpactController(null, 0, 3, null);
        this.itemsSecondary = CollectionsKt.emptyList();
        this.itemsFallback = CollectionsKt.emptyList();
        this.itemsExtra = CollectionsKt.emptyList();
        this.bosses = this.getSessionStats().getText("Bosses");
        this.slayerXP = this.getSessionStats().getText("Slayer XP");
        this.xPLeft = this.getSessionStats().getText("XP Left");
        this.deaths = this.getSessionStats().getText("Deaths");
        this.uiState = ComposeStateUtils.mutableStateOf(0L);
        this.uiStatePrimary = ComposeStateUtils.mutableStateOf(0L);
        this.pattern = new Regex("Next LVL in ([\\d,]+) XP!");
        this.cache = Caffeine.newBuilder().expireAfterWrite(Duration.ofSeconds(5L)).build();
        this.cachePrimary = Caffeine.newBuilder().expireAfterWrite(Duration.ofSeconds(10L)).build();
        this.cacheSecondary = Caffeine.newBuilder().expireAfterWrite(Duration.ofSeconds(20L)).build();
        this.countPrimary = -1;
        AbstractSlayerMacro.Phase[] phases = new AbstractSlayerMacro.Phase[] { AbstractSlayerMacro.Phase.None, AbstractSlayerMacro.Phase.LookingForMobs, AbstractSlayerMacro.Phase.SpawnBoss };
        this.itemSet = SetsKt.setOf(phases);
        AbstractSlayerMacro.Phase[] phases2 = new AbstractSlayerMacro.Phase[] { AbstractSlayerMacro.Phase.WaitingForBossSpawn, AbstractSlayerMacro.Phase.PreKill, AbstractSlayerMacro.Phase.FightBoss };
        this.itemSetPrimary = SetsKt.setOf(phases2);
        this.itemsAux = CollectionsKt.emptyList();
        this.enabledActive = true;
        this.enabledCached = true;
        this.enabledPending = true;
        this.enabledCurrent = true;
        this.distance = 2.0;
        this.distancePrimary = 5.5;
        this.enabledInitial = true;
    }

public static final Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro abstractSlayerMacro, String str) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroExtra(abstractSlayerMacro, str); }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return SlayerMainFeature.INSTANCE.getTravelMode();
    }

    @Override
    public HealingPolicy getActiveRoute() { return AbstractSlayerMacroHelpers.getActiveRoute(this); }
    public static final boolean matchesEntity(Entity entity2) {
        return entity2 instanceof LivingEntity && !Objects.equals(entity2, MinecraftAccessor.getPlayer()) && !(entity2 instanceof ArmorStand) && !MobHeadTextureUtil.matchesEntityPrimaryAlt((LivingEntity) entity2) && !((LivingEntity) entity2).isInvisible();
    }

    public abstract CombatPreset getDefaultSlayerRoute();

    static final void processAbstractSlayerMacroAlt(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.applyNoneOption(AbstractSlayerMacro.NoneOption.None);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroNext(abstractSlayerMacro)));
    }

    @Override
    public boolean onDeath() {
        this.enabledExtra = this.getContext().isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0;
        this.resetTransientState();
        return true;
    }

    boolean canHandleCombatPreset(CombatPreset combatPreset) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == combatPreset.getLocation() && combatPreset.getAreas().contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT())) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                Vec3 vec2 = player.position();
                if (vec2 != null) {
                    Vec3 vec3 = vec2;
                    Iterable items2 = this.getItems();
                    boolean flag;
                    if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                        flag = false;
                    } else {
                        for (Object item : items2) {
                            LivingEntity livingEntity = (LivingEntity) item;
                            if (livingEntity.position().distanceTo(vec3) < 32.0) {
                                return true;
                            }
                        }
                        flag = false;
                    }
                    return flag;
                }
            }
            return false;
        } else {
            return false;
        }
    }

    public final boolean isTargetBossEntity(LivingEntity livingEntity) { return AbstractSlayerMacroHelpers.isTargetBossEntity(this, livingEntity); }
    public static final boolean matchesAbstractSlayerMacroSecondary(AbstractSlayerMacro abstractSlayerMacro) { return abstractSlayerMacro.isBossInAttackRange(); }
    public static final void processVillager(Villager villager2) {
        new PlayerInteractionEvent.FallbackEntityAttack(villager2).postEvent();
    }

    public abstract boolean isValidSlayerMob(LivingEntity livingEntity);

    @Subscribe
    public final void onSlayerBaseChatReceive(ChatEvent.Receive receive) { AbstractSlayerMacroTasks.onReceive(this, receive); }
    public final AbstractSlayerMacro.Phase getCurrentSlayerPhase() {
        return this.phase;
    }

    void updateStateAlt() { AbstractSlayerMacroHelpers.updateStateAlt(this); }
    public void performSlayerAttack() { AbstractSlayerMacroHelpers.performSlayerAttack(this); }
    public final void setCurrentBossEntity(LivingEntity entity2) {
        this.entity = entity2;
    }

    public static final Unit onAbstractSlayerMacroAlt(AbstractSlayerMacro abstractSlayerMacro, MacroInterruptType macroInterruptType) {
        abstractSlayerMacro.unpause(macroInterruptType);
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractSlayerMacroActive(AbstractSlayerMacro abstractSlayerMacro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroActive(abstractSlayerMacro); }
    public static final void processAbstractSlayerMacroActive(AbstractSlayerMacro abstractSlayerMacro) { AbstractSlayerMacroTasks.processAbstractSlayerMacroActive(abstractSlayerMacro); }
    public boolean isBossHazardActive() {
        return false;
    }

    void updateStateActive() { AbstractSlayerMacroHelpers.updateStateActive(this); }
    boolean canHandleEntity(LivingEntity livingEntity) { return AbstractSlayerMacroHelpers.canHandleEntity(this, livingEntity); }
    public boolean shouldHoldSlayerPosition() {
        return this.enabledActive;
    }

    public static final Unit onAbstractSlayerMacroCached(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.updateStatePrimary();
        return Unit.INSTANCE;
    }

    public static final void processAbstractSlayerMacroCached(AbstractSlayerMacro abstractSlayerMacro) { AbstractSlayerMacroTasks.processAbstractSlayerMacroCached(abstractSlayerMacro); }
    public static final LivingEntity computeEntity(AbstractSlayerMacro abstractSlayerMacro) { return AbstractSlayerMacroHelpers.computeEntity(abstractSlayerMacro); }
    public static final Unit onAbstractSlayerMacroPending(AbstractSlayerMacro abstractSlayerMacro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroPending(abstractSlayerMacro); }
    public static final Unit onLabel(String str) {
        InfernoVanquisherWatcher.INSTANCE.setPosition("can't walk to its spot");
        return Unit.INSTANCE;
    }

    public boolean canTargetSlayerEntity(LivingEntity livingEntity) {
        return true;
    }

    public static final boolean matchesAbstractSlayerMacroFallback(AbstractSlayerMacro abstractSlayerMacro) {
        return !(abstractSlayerMacro.entity instanceof EnderMan);
    }

    @Subscribe
    public final void onSlayerBaseExtendedVariant(PlayerInteractionEvent.ExtendedVariant extendedVariant) { AbstractSlayerMacroHelpers.onExtendedVariant(this, extendedVariant); }
    void updateStateCached() { AbstractSlayerMacroTasks.updateStateCached(this); }
    void updateStatePending() {
        this.witherImpact = new WitherImpactController(SlayerMainFeature.INSTANCE.getKillingMobsOutOfManaWeaponSlot().intValue() - 1);
        this.witherImpactPrimary = new WitherImpactController(SlayerMainFeature.INSTANCE.getKillingMiniBossOutOfManaWeaponSlot().intValue() - 1);
    }

    boolean isReadySecondary() { return AbstractSlayerMacroHelpers.isReadySecondary(this); }
    public static final boolean matchesAbstractSlayerMacroExtra(AbstractSlayerMacro abstractSlayerMacro) { return abstractSlayerMacro.requiresSpecialBossPrep(); }

    @Subscribe
    public final void onSlayerBasePauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) { AbstractSlayerMacroHelpers.onPauseChanged(this, pauseChanged); }
    public final CombatStrategy selectCombatStance(LivingEntity livingEntity) { return AbstractSlayerMacroTasks.selectCombatStance(this, livingEntity); }
    public final boolean shouldDeployPowerOrb() { return AbstractSlayerMacroHelpers.shouldDeployPowerOrb(this); }

    @Subscribe
    public final void onPrimaryEntityAttack(PlayerInteractionEvent.PrimaryEntityAttack primaryEntityAttack) {
        if (!SlayerMainFeature.INSTANCE.getTargetInstantlyMiniBosses()) {
            return;
        }
        if (this.phase != AbstractSlayerMacro.Phase.SpawnBoss && this.phase != AbstractSlayerMacro.Phase.WaitForMiniBossSpawn) {
            return;
        }
        LivingEntity target = primaryEntityAttack.getTargetEntity();
        NebulaChatLogger.logText(this.getMacroName(), "Mini boss spawned, switching target to " + target.getName().getString());
        this.vecFallback = null;
        this.clearRuntimeState();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseMovementKeys();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        this.entity = target;
    }

    void applyMode(AbstractSlayerMacro.Mode mode2) { AbstractSlayerMacroHelpers.applyMode(this, mode2); }
    public boolean shouldUseSupportItem(LivingEntity livingEntity) { return AbstractSlayerMacroHelpers.shouldUseSupportItem(this, livingEntity); }
    Villager getVillager() { return AbstractSlayerMacroHelpers.getVillager(this); }
    public static final Unit onAbstractSlayerMacroCurrent(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.transitionSlayerPhase(AbstractSlayerMacro.Phase.LookingForMobs);
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractSlayerMacroSecondary(AbstractSlayerMacro abstractSlayerMacro, int idx, boolean flag) {
        abstractSlayerMacro.lookupMapPrimary.remove(idx);
        return Unit.INSTANCE;
    }

    boolean isReadyFallback() {
        if (SlayerMainFeature.INSTANCE.getHealsFromInventory() && !this.enabledPrimary) {
            Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
            Iterable intRange = new IntRange(0, 8);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
            Iterator it = intRange.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                list.add(SkyBlockItemUtils.resolveText(inventory.getItem(idx)));
            }
            Set set = CollectionsKt.toSet((List) list);
            Iterable inventory_slot_range = AbstractSlayerMacro.SlayerMacroHelpers.getINVENTORY_SLOT_RANGE();
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(inventory_slot_range, 10));
            Iterator it2 = inventory_slot_range.iterator();
            while (it2.hasNext()) {
                int index = ((IntIterator) it2).nextInt();
                list2.add(SkyBlockItemUtils.resolveText(inventory.getItem(index)));
            }
            Iterable iterable = (List) list2;
            Collection list3 = new ArrayList();
            for (Object item : iterable) {
                String str = (String) item;
                if (HealingItemType.Companion.computeHealingItemType(str) != null && !set.contains(str)) { list3.add(item); }
            }
            List list4 = CollectionsKt.distinct((List) list3);
            Map lookupMap2 = this.lookupMap;
            Map map = new LinkedHashMap();
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMap2.entrySet()))) {
                String key = (String) entry.getKey();
                int index2 = ((Number) entry.getValue()).intValue();
                if (index2 != -1 && Objects.equals(SkyBlockItemUtils.resolveText(inventory.getItem(index2)), key)) { map.put(entry.getKey(), entry.getValue()); }
            }
            List list5 = CollectionsKt.zip(map.entrySet(), list4);
            if (!list5.isEmpty() && ActionLockRegistry.INSTANCE.isAnyLockActive()) {
                return true;
            } else {
                this.enabledPrimary = true;
                Iterable iterable2 = list5;
                for (Object item2 : iterable2) {
                    Pair pair = (Pair) item2;
                    Entry entry2 = (Entry) pair.component1();
                    String text = (String) pair.component2();
                    String macroName2 = this.getMacroName();
                    int index3 = ((Number) entry2.getValue()).intValue() + 1;
                    Object key2 = entry2.getKey();
                    NebulaChatLogger.logText(macroName2, "Swapping " + key2 + " in hotbar slot " + index3 + " for " + text + " from the inventory");
                    this.applyLabel(text, KotlinReflectBridge.unboxInt(entry2.getValue()), ((kotlin.jvm.functions.Function1) boolVal -> AbstractSlayerMacro.onAbstractSlayerMacroExtra(this, entry2, ((java.lang.Boolean) boolVal).booleanValue())));
                }
                return false;
            }
        } else {
            return false;
        }
    }

    boolean isReadyExtra() {
        if (!SlayerMainFeature.INSTANCE.getHealsFromInventory()) {
            return false;
        } else {
            Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
            Iterable inventory_slot_range = AbstractSlayerMacro.SlayerMacroHelpers.getINVENTORY_SLOT_RANGE();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(inventory_slot_range, 10));
            Iterator it = inventory_slot_range.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                list.add(SkyBlockItemUtils.resolveText(inventory.getItem(idx)));
            }
            inventory_slot_range = (List) list;
            list = new ArrayList();
            for (Object item : inventory_slot_range) {
                String str = (String) item;
                if (this.itemsPrimary.contains(str) && !this.lookupMap.containsKey(str)) { list.add(item); }
            }
            List list2 = CollectionsKt.distinct((List) list);
            if (list2.isEmpty()) {
                return false;
            } else if (ActionLockRegistry.INSTANCE.isAnyLockActive()) {
                return true;
            } else {
                Iterable iterable = HealingItemParser.resolveItems();
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item2 : iterable) {
                    HotbarHeal hotbarHeal = (HotbarHeal) item2;
                    list3.add(hotbarHeal.getPriority());
                }
                List list4 = CollectionsKt.distinct((List) list3);
                Iterable iterable2 = list2;
                int index = 0;
                for (Object item3 : iterable2) {
                    int index2 = index++;
                    if (index2 < 0) { CollectionsKt.throwIndexOverflow(); }
                    String text = (String) item3;
                    Integer orNull = (Integer) CollectionsKt.getOrNull(list4, index2);
                    if (orNull == null) {
                        this.lookupMap.put(text, -1);
                    } else {
                        NebulaChatLogger.logText(this.getMacroName(), "Swapping " + text + " from the inventory into hotbar slot " + (orNull + 1) + " to use it");
                        this.applyLabel(text, orNull, ((kotlin.jvm.functions.Function1) boolVal -> AbstractSlayerMacro.onAbstractSlayerMacroEntry(this, text, ((java.lang.Boolean) boolVal).booleanValue())));
                    }
                }
                return this.tickCounter > 0;
            }
        }
    }

    public static final Unit onAbstractSlayerMacroInitial(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.updateStatePrimary();
        return Unit.INSTANCE;
    }

    public static final Unit runCallbackPrimary() {
        NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Failed to change wardrobe.");
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro, Vec3 vec2, String str) {
        abstractSlayerMacro.vec = vec2;
        return Unit.INSTANCE;
    }

    void updateStateCurrent() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        this.count = ((player != null) && (player.isShiftKeyDown())) ? RangesKt.random(new IntRange(4, 14), Random.Default) : 0;
    }

    public static final void processAbstractSlayerMacroAlt(AbstractSlayerMacro abstractSlayerMacro, int idx, Villager villager2) { AbstractSlayerMacroHelpers.processAbstractSlayerMacroAlt(abstractSlayerMacro, idx, villager2); }
    public final CombatPreset resolveActiveSlayerRoute() { return AbstractSlayerMacroHelpers.resolveActiveSlayerRoute(this); }
    public final long getLastQuestStartTime() {
        androidx.compose.runtime.State uiStatePrimary2 = this.uiStatePrimary;
        return ((Number) uiStatePrimary2.getValue()).longValue();
    }

    void applyCount(int idx) {
        String str = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
        NebulaChatLogger.logText(this.getMacroName(), "Using " + str + " before the boss fight");
        HotbarSlotStack.INSTANCE.processCount(idx, "slayer-orb", ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onLabel(str, this, idx)));
    }

    public static final Unit onAbstractSlayerMacroFinal(AbstractSlayerMacro abstractSlayerMacro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroFinal(abstractSlayerMacro); }
    void updateStateInitial() { AbstractSlayerMacroHelpers.updateStateInitial(this); }
    public boolean isReadyForBossSwap() {
        return this.enabledAlt;
    }

    private Vec3 transformVec(Vec3 vec2) { return AbstractSlayerMacroTasks.transformVec(this, vec2); }


    private boolean canHandleEntityPrimary(LivingEntity livingEntity) {
        return !(livingEntity == null) && (SlayerMinibossTracker.INSTANCE.getEntriesList().contains(livingEntity) || this.isTargetBossEntity(livingEntity));
    }

    public final LivingEntity getCurrentBossEntity() {
        return this.entity;
    }

    public static final boolean matchesEntity(LivingEntity livingEntity, Entity entity2) { return Objects.equals(entity2, livingEntity); }

    private void resetState() { AbstractSlayerMacroHelpers.resetState(this); }
    public static final Unit onAbstractSlayerMacroEntry(AbstractSlayerMacro abstractSlayerMacro, String str, boolean flag) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroEntry(abstractSlayerMacro, str, flag); }
    public static final void processBooleanRef(BooleanRef booleanRef, LivingEntity livingEntity, Entity entity2) {
        if (!booleanRef.element && entity2 != livingEntity && SlayerBossEntityTracker.INSTANCE.canHandleEntitySecondary(entity2)) {
            booleanRef.element = true;
        }
    }

    public static final boolean matchesInventory(Inventory inventory, Integer intVal) {
        return HealingItemType.Companion.computeHealingItemType(SkyBlockItemUtils.resolveText(inventory.getItem(intVal))) == null;
    }

    private LivingEntity getEntity() { return AbstractSlayerMacroHelpers.getEntity(this); }


    public static enum Mode {

        None, UseItems, WardrobeChange;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static enum NoneOption {

        None, Maddox, WardrobeChange;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static enum Phase {

        None,
        LookingForMobs,
        SpawnBoss,
        WaitForMiniBossSpawn,
        WaitingForBossSpawn,
        PreKill,
        FightBoss,
        PostKill;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public static boolean enabled;


        public static boolean isEnabled() {
            return enabled;
        }


        public static void setEnabled(boolean flag) {
            enabled = flag;
        }

        static {
            if (!isEnabled()) {
                setEnabled(true);
            }
        }
    }

   public final static class SlayerMacroHelpers {
      public static final KeyMovementController MOVEMENT_CONTROLLER = new KeyMovementController();
      public static final IntRange INVENTORY_SLOT_RANGE = new IntRange(9, 35);

      public static final KeyMovementController getMOVEMENT_CONTROLLER() {
         return MOVEMENT_CONTROLLER;
      }

      public static final IntRange getINVENTORY_SLOT_RANGE() {
         return INVENTORY_SLOT_RANGE;
      }
   }
}
