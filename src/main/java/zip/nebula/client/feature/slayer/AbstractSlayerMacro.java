package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.healing.HealingItemType;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.slayer.core.SlayerConsumableRestocker;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;
import zip.nebula.client.feature.slayer.roam.SlayerPhaseTickController;
import zip.nebula.client.feature.slayer.roam.SlayerRoamScanner;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.network.http.HypixelElectionService;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public abstract class AbstractSlayerMacro extends SkyblockMacroBase implements FeatureBase {
    public static final int COUNT = 8;
    private static final String[] POWER_ORB_IDS = {"RADIANT_POWER_ORB", "MANA_FLUX_POWER_ORB", "OVERFLUX_POWER_ORB", "PLASMAFLUX_POWER_ORB"};
    private static final String[] EXTRA_SUPPORT_IDS = {"WARNING_FLARE", "ALERT_FLARE", "SOS_FLARE", "WEIRD_TUBA", "WEIRDER_TUBA"};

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
    public Phase phase;
    public Mode mode;
    public NoneOption noneOption;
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
    public final Cache cache;
    public final Cache cachePrimary;
    public final Cache cacheSecondary;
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

    @SuppressWarnings("unchecked")
    public AbstractSlayerMacro(Class classValue) {
        super("Slayer Macro", SlayerModule.INSTANCE, null, 0L, 12, null);
        this.classValue = classValue;
        this.skyblockRealm = SkyblockRealm.OVERWORLD;
        this.context = SlayerMainFeature.INSTANCE.getToggleSlayerMacro();
        this.label = "Select a Return Route in the " + this.getMacroName() + " settings.";
        this.items = CollectionsKt.listOf(POWER_ORB_IDS);
        this.itemsPrimary = CollectionsKt.plus((Collection) this.items, CollectionsKt.listOf(EXTRA_SUPPORT_IDS));
        this.lookupMap = new LinkedHashMap();
        this.lookupMapPrimary = new LinkedHashMap();
        this.phase = Phase.None;
        this.mode = Mode.None;
        this.noneOption = NoneOption.None;
        this.contextPrimary = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
        this.jump = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(
            2.0, () -> matchesAbstractSlayerMacroPrimary(this), () -> matchesAbstractSlayerMacroFallback(this)
        ));
        this.contextSecondary = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(() -> matchesAbstractSlayerMacroSecondary(this)));
        this.witherImpact = new WitherImpactController(null, 0, 3, null);
        this.jumpPrimary = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(
            2.0, () -> matchesAbstractSlayerMacroExtra(this), () -> matchesAbstractSlayerMacro(this)
        ));
        this.contextFallback = new BowWeaponHandler(
            new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
        );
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
        this.itemSet = SetsKt.setOf(new Phase[]{Phase.None, Phase.LookingForMobs, Phase.SpawnBoss});
        this.itemSetPrimary = SetsKt.setOf(new Phase[]{Phase.WaitingForBossSpawn, Phase.PreKill, Phase.FightBoss});
        this.itemsAux = CollectionsKt.emptyList();
        this.enabledActive = true;
        this.enabledCached = true;
        this.enabledPending = true;
        this.enabledCurrent = true;
        this.distance = 2.0;
        this.distancePrimary = 5.5;
        this.enabledInitial = true;
    }

    public abstract boolean isBossInAttackRange();
    public abstract boolean prefersMeleeCombat();
    public abstract CombatPreset getConfiguredReturnRoute();
    public abstract double scoreSlayerCandidate(LivingEntity livingEntity, List list);
    public abstract boolean shouldTriggerSlayerFailsafe();
    @Override
    public abstract SettingCategory getSettingCategory();
    public abstract void resetSlayerBossState();
    public abstract void tickSlayerBossCombat();
    public abstract CombatPreset getDefaultSlayerRoute();
    public abstract boolean isValidSlayerMob(LivingEntity livingEntity);

    @Override
    public boolean onEnable() { return SlayerPhaseTickController.onEnable(this); }
    @Override
    public void onReturned() { SlayerPhaseTickController.onReturned(this); }
    @Override
    public void resetTransientState() { SlayerPhaseTickController.resetTransientState(this); }
    @Override
    public boolean isBusy() { return SlayerPhaseTickController.isBusy(this); }
    @Override
    public void onFullPause() { this.updateStateSecondary(); }
    @Override
    public boolean shouldRegisterFailsafes() { return this.enabled; }
    @Override
    public AreaRequirement getOverlayHud() { return AbstractSlayerMacroHelpers.getOverlayHud(this); }
    @Override
    public String getNoReturnReason() { return this.label; }
    @Override
    public void clearRuntimeState() { AbstractSlayerMacroHelpers.clearRuntimeState(this); }
    @Override
    public KeybindSetting getToggleKeybind() { return this.context; }
    @Override
    public MacroTravelSettings getTravelConfig() { return SlayerMainFeature.INSTANCE.getTravelMode(); }
    @Override
    public HealingPolicy getActiveRoute() { return AbstractSlayerMacroHelpers.getActiveRoute(this); }

    @Override
    public void onDisable() {
        this.updateStateSecondary();
        PowerOrbAreaTracker.INSTANCE.resetState();
        this.phase = Phase.None;
    }

    @Override
    public boolean onDeath() {
        this.enabledExtra = this.getContext().isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0;
        this.resetTransientState();
        return true;
    }

    @Override
    public boolean onFailsafeResume() {
        if (SlayerQuestTracker.INSTANCE.getRevenantHorror() == null || SlayerQuestTracker.INSTANCE.getCount() <= 0) {
            SlayerQuestTracker.INSTANCE.updateEnabled();
            return false;
        }
        this.clearRuntimeState();
        SlayerQuestTracker.INSTANCE.updateExtraActive();
        this.transitionSlayerPhase(Phase.None);
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
        this.resetSlayerBossState();
    }

    @Override
    public boolean shouldReturnBack() {
        return this.itemSet.contains(this.phase) && SlayerQuestTracker.INSTANCE.getCountSecondary() < 80 && !SlayerMaddoxNavigator.INSTANCE.isRunning();
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        CombatPreset combatPreset = this.resolveActiveSlayerRoute();
        return combatPreset != null ? combatPreset.getRoute() : null;
    }

    public final void transitionSlayerPhase(Phase nextPhase) { SlayerPhaseTickController.transitionSlayerPhase(this, nextPhase); }
    public final boolean refreshSlayerTargets() { return SlayerRoamScanner.refreshSlayerTargets(this); }
    public void scanSlayerEntities() { SlayerRoamScanner.scanSlayerEntities(this); }
    public void performSlayerAttack() { AbstractSlayerMacroHelpers.performSlayerAttack(this); }
    public final CombatStrategy selectCombatStance(LivingEntity livingEntity) { return AbstractSlayerMacroTasks.selectCombatStance(this, livingEntity); }
    public final boolean shouldDeployPowerOrb() { return AbstractSlayerMacroHelpers.shouldDeployPowerOrb(this); }
    public final boolean isTargetBossEntity(LivingEntity livingEntity) { return AbstractSlayerMacroHelpers.isTargetBossEntity(this, livingEntity); }
    public final CombatPreset resolveActiveSlayerRoute() { return AbstractSlayerMacroHelpers.resolveActiveSlayerRoute(this); }
    public final void moveAwayFromPosition(Vec3 vec2, boolean flag, Vec3 vec3) { AbstractSlayerMacroHelpers.moveAwayFromPosition(this, vec2, flag, vec3); }
    public boolean supportsBossRecall() { return this.enabledCurrent; }
    public double getBossEngagementDistance() { return this.distance; }
    public double getBossRetreatDistance() { return this.distancePrimary; }
    public boolean allowsEarlyAbilityUse() { return AbstractSlayerMacroHelpers.allowsEarlyAbilityUse(this); }
    public boolean canEngageSlayerCombat() { return AbstractSlayerMacroHelpers.canEngageSlayerCombat(this); }
    public List getPrimarySpawnPoints() { return this.itemsSecondary; }
    public List getSecondarySpawnPoints() { return this.itemsFallback; }
    public List getHazardAvoidanceZones() { return this.itemsExtra; }
    public SkyblockRealm getSlayerDimension() { return this.skyblockRealm; }
    public Integer getActiveWeaponSlot() { return null; }
    public final boolean isPreKillItemStep() { return this.phase == Phase.PreKill && this.mode == Mode.UseItems; }
    public final Cache getEntityScoreCache() { return this.cache; }
    public final boolean isAutoHealEnabled() { return SlayerMainFeature.INSTANCE.getKillingMiniBossWeaponSlot().intValue() > 0; }
    public void onSlayerPhaseCleanup() {}
    public void onSlayerBossTickEnd() {}
    public boolean usesDynamicReturnRoute() { return this.enabledPending; }
    public int getSoulflowSlotIndex() { return SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1; }
    public boolean requiresSpecialBossPrep() { return this.enabledInitial; }
    public boolean isBossDirectlyAttackable() { return this.enabledCached; }
    public final Phase getCurrentSlayerPhase() { return this.phase; }
    public final void setCurrentBossEntity(LivingEntity entity2) { this.entity = entity2; }
    public final LivingEntity getCurrentBossEntity() { return this.entity; }
    public boolean isBossHazardActive() { return false; }
    public boolean shouldHoldSlayerPosition() { return this.enabledActive; }
    public boolean canTargetSlayerEntity(LivingEntity livingEntity) { return true; }
    public boolean shouldUseSupportItem(LivingEntity livingEntity) { return AbstractSlayerMacroHelpers.shouldUseSupportItem(this, livingEntity); }
    public boolean isReadyForBossSwap() { return this.enabledAlt; }

    public final boolean isWithinSlayerArena(LivingEntity livingEntity) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double reach = player.entityInteractionRange();
        return livingEntity.getBoundingBox().distanceToSqr(player.getEyePosition()) <= reach * reach && !JumpTrajectorySimulator.INSTANCE.isState();
    }

    public int getSlayerHealSlot(LivingEntity livingEntity) {
        if (this.isAutoHealEnabled() && this.isTargetBossEntity(livingEntity)) {
            return SlayerMainFeature.INSTANCE.getKillingMiniBossWeaponSlot().intValue() - 1;
        }
        return SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
    }

    public final long getLastBossKillTime() {
        State state = this.uiState;
        return ((Number) state.getValue()).longValue();
    }

    public final long getLastQuestStartTime() {
        State state = this.uiStatePrimary;
        return ((Number) state.getValue()).longValue();
    }

    @Subscribe
    public final void onSlayerBaseEntityAttack(PlayerInteractionEvent.EntityAttack entityAttack) {
        SlayerPhaseTickController.onEntityAttack(this);
    }

    @Subscribe
    public final void onVariant(PlayerInteractionEvent.Variant variant) {
        SlayerPhaseTickController.onMiniBossSpawning(this, variant);
    }

    @Subscribe
    public final void onAlternateEntityAttack(PlayerInteractionEvent.AlternateEntityAttack alternateEntityAttack) {
        SlayerPhaseTickController.onBossEntitySpawned(this, alternateEntityAttack);
    }

    @Subscribe
    public final void onSlayerBaseSecondaryVariant(PlayerInteractionEvent.SecondaryVariant secondaryVariant) {
        SlayerPhaseTickController.onSecondaryVariant(this);
    }

    @Subscribe
    public final void onFallbackVariant(PlayerInteractionEvent.FallbackVariant fallbackVariant) {
        AbstractSlayerMacroHelpers.onFallbackVariant(this, fallbackVariant);
    }

    @Subscribe
    public final void onSlayerBaseWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTransientState();
        PowerOrbAreaTracker.INSTANCE.resetState();
    }

    @Subscribe
    public final void onDirectVariant(PlayerInteractionEvent.DirectVariant directVariant) {
        SlayerPhaseTickController.onDirectBossSpawning(this, directVariant);
    }

    @Subscribe
    public final void onSlayerBaseTickStart(ClientTickEvent.Start start) {
        SlayerPhaseTickController.onTickStart(this);
    }

    @Subscribe
    public final void onAlternateVariant(PlayerInteractionEvent.AlternateVariant alternateVariant) {
        this.enabledAux = true;
    }

    @Subscribe
    public final void onPrimaryVariant(PlayerInteractionEvent.PrimaryVariant primaryVariant) {
        this.clearRuntimeState();
        this.transitionSlayerPhase(Phase.SpawnBoss);
    }

    @Subscribe
    public final void onSlayerBaseChatReceive(ChatEvent.Receive receive) {
        AbstractSlayerMacroTasks.onReceive(this, receive);
    }

    @Subscribe
    public final void onSlayerBaseExtendedVariant(PlayerInteractionEvent.ExtendedVariant extendedVariant) {
        AbstractSlayerMacroHelpers.onExtendedVariant(this, extendedVariant);
    }

    @Subscribe
    public final void onSlayerBasePauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        AbstractSlayerMacroHelpers.onPauseChanged(this, pauseChanged);
    }

    @Subscribe
    public final void onPrimaryEntityAttack(PlayerInteractionEvent.PrimaryEntityAttack primaryEntityAttack) {
        SlayerPhaseTickController.onMiniBossSpawned(this, primaryEntityAttack);
    }

    Vec3 getVec() { return AbstractSlayerMacroHelpers.getVec(this); }
    void updateState() { AbstractSlayerMacroHelpers.updateState(this); }
    void applyTimestamp(long longVal) { AbstractSlayerMacroHelpers.applyTimestamp(this, longVal); }
    void setUiStatePrimary(long longVal) { this.uiStatePrimary.setValue(longVal); }
    void setUiState(long longVal) { this.uiState.setValue(longVal); }
    void updateStatePrimary() { AbstractSlayerMacroHelpers.updateStatePrimary(this); }
    void applyNoneOption(NoneOption noneOption2) { AbstractSlayerMacroHelpers.applyNoneOption(this, noneOption2); }
    Integer getIndex() { return AbstractSlayerMacroTasks.getIndex(this); }
    void updateStateSecondary() { AbstractSlayerMacroHelpers.updateStateSecondary(this); }
    void updateStateFallback() { AbstractSlayerMacroHelpers.updateStateFallback(this); }
    void applyTimestampPrimary(long longVal) { AbstractSlayerMacroHelpers.applyTimestampPrimary(this, longVal); }
    boolean isReadyPrimary() { return SlayerRoamScanner.restoreHotbarItems(this); }
    void updateStateExtra() { AbstractSlayerMacroHelpers.updateStateExtra(this); }
    void updateStateAux() { AbstractSlayerMacroHelpers.updateStateAux(this); }
    void updateStateNext() { this.lastTimestampMs = 0L; this.timestamp = 0L; }
    boolean canHandleVillager(Villager villager2) { return AbstractSlayerMacroHelpers.canHandleVillager(this, villager2); }
    SlayerCombatProfile getContext() { return AbstractSlayerMacroHelpers.getContext(this); }
    boolean canHandleCombatPreset(CombatPreset combatPreset) { return SlayerRoamScanner.hasNearbyMobsInPreset(this, combatPreset); }
    void updateStateAlt() { AbstractSlayerMacroHelpers.updateStateAlt(this); }
    void updateStateActive() { AbstractSlayerMacroHelpers.updateStateActive(this); }
    boolean canHandleEntity(LivingEntity livingEntity) { return AbstractSlayerMacroHelpers.canHandleEntity(this, livingEntity); }
    void updateStateCached() { AbstractSlayerMacroTasks.updateStateCached(this); }
    boolean isReadySecondary() { return AbstractSlayerMacroHelpers.isReadySecondary(this); }
    void applyMode(Mode mode2) { AbstractSlayerMacroHelpers.applyMode(this, mode2); }
    Villager getVillager() { return AbstractSlayerMacroHelpers.getVillager(this); }
    boolean isReadyFallback() { return SlayerRoamScanner.swapInventoryHealsOut(this); }
    boolean isReadyExtra() { return SlayerRoamScanner.swapSupportItemsIn(this); }
    void updateStateInitial() { AbstractSlayerMacroHelpers.updateStateInitial(this); }

    double resolveSlayerXp(int tier) {
        double buffMultiplier = 1.0;
        if (HypixelElectionService.INSTANCE.matchesEntriesList("Slayer XP Buff")) {
            buffMultiplier = 1.25;
        } else if (HypixelElectionService.INSTANCE.matchesEntriesList("Work Harder")) {
            buffMultiplier = 1.5;
        }
        return this.getContext().evaluateNativeThreshold(tier, buffMultiplier);
    }

    boolean isReady() {
        return this.itemSetPrimary.contains(this.phase)
            || SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null
            || SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.BossSpawning
            || SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.BossSpawned;
    }

    void applyMinutes(SlayerConsumableRestocker restocker, double maxPrice) {
        MacroInterruptType restockReason = restocker.getRestockReason();
        this.pause(restockReason);
        restocker.beginRestock(Unit.INSTANCE, new SlayerConsumableRestocker.StateData(maxPrice, () -> processAbstractSlayerMacroAlt(this, restockReason)));
    }

    Integer resolveIndexForEntity(LivingEntity livingEntity) {
        CombatStrategy combatStrategy = this.selectCombatStance(livingEntity);
        return combatStrategy instanceof WitherImpactController wic ? wic.getCount() : null;
    }

    void updateStatePending() {
        this.witherImpact = new WitherImpactController(SlayerMainFeature.INSTANCE.getKillingMobsOutOfManaWeaponSlot().intValue() - 1);
        this.witherImpactPrimary = new WitherImpactController(SlayerMainFeature.INSTANCE.getKillingMiniBossOutOfManaWeaponSlot().intValue() - 1);
    }

    void updateStateCurrent() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        this.count = player != null && player.isShiftKeyDown() ? RangesKt.random(new IntRange(4, 14), Random.Default) : 0;
    }

    void applyCount(int idx) {
        String str = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
        NebulaChatLogger.logText(this.getMacroName(), "Using " + str + " before the boss fight");
        HotbarSlotStack.INSTANCE.processCount(idx, "slayer-orb", () -> onLabel(str, this, idx));
    }

    private void applyLabel(String itemId, int slotIdx, Function1 callback) {
        this.tickCounter++;
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry(stack -> matchesLabel(itemId, (ItemStack) stack)),
            slotIdx, 0, true, boolVal -> onAbstractSlayerMacroAlt(this, callback, (Boolean) boolVal), 4, null
        );
    }

    public final boolean slayerBridgeCanHandleEntity(LivingEntity livingEntity) { return this.canHandleEntity(livingEntity); }
    public final LivingEntity slayerBridgeGetUnlabeledEntity() { return AbstractSlayerMacroHelpers.getEntity(this); }
    public final Vec3 slayerBridgeTransformRoamVec(Vec3 origin) { return AbstractSlayerMacroTasks.transformVec(this, origin); }
    public final void slayerBridgeSwapInventoryItem(String itemId, int slotIdx, Function1 callback) { this.applyLabel(itemId, slotIdx, callback); }
    public final SlayerCombatProfile slayerBridgeGetProfile() { return this.getContext(); }
    public final void slayerBridgeInitWitherImpact() { this.updateStatePending(); }
    public final void slayerBridgeSwapSetup() { this.updateState(); }
    public final void slayerBridgeCompleteTravel() { this.completeTravel(); }
    public final boolean slayerBridgeIsBossActive() { return this.isReady(); }
    public final void slayerBridgeBeginRestock(SlayerConsumableRestocker restocker, double maxPrice) { this.applyMinutes(restocker, maxPrice); }
    public final void slayerBridgeHandleVanquisher() { this.updateStateAlt(); }
    public final void slayerBridgeTickSupportHealth() { this.updateStateFallback(); }
    public final void slayerBridgeTickMiniBossWait() { this.updateStateCached(); }
    public final void slayerBridgeTickPreKill() { AbstractSlayerMacroHelpers.resetState(this); }
    public final void slayerBridgeUpdateBossAux() { this.updateStateAux(); }
    public final void slayerBridgeTickPostKill() { this.updateStateInitial(); }
    public final void slayerBridgeApplyMode(Mode mode2) { this.applyMode(mode2); }
    public final void slayerBridgeApplyNoneOption(NoneOption noneOption2) { this.applyNoneOption(noneOption2); }
    public final void slayerBridgeFinishPhaseTransition(Phase prev, Phase next) { processAbstractSlayerMacro(this, prev, next); }
    public final void slayerBridgeRecordKillTime(long nanos) { this.applyTimestampPrimary(nanos); }
    public final double slayerBridgeResolveSlayerXp(int tier) { return this.resolveSlayerXp(tier); }
    public final void slayerBridgeStopCombatControllers() { this.updateStateSecondary(); }
    public final void slayerBridgeRollSneakReleaseDelay() { this.updateStateCurrent(); }
    public final void slayerBridgeRecordSpawnDuration(long nanos) { this.applyTimestamp(nanos); }
    public static void slayerBridgeOnInitialMaddoxDone(AbstractSlayerMacro macro) { processAbstractSlayerMacroPrimary(macro); }
    public static Unit slayerBridgeOnInitialMaddoxFailed(AbstractSlayerMacro macro, String reason) { return onAbstractSlayerMacro(macro, reason); }
    public static void slayerBridgeOnReturnMaddoxDone(AbstractSlayerMacro macro) { processAbstractSlayerMacroAlt(macro); }
    public static Unit slayerBridgeOnReturnMaddoxFailed(AbstractSlayerMacro macro, String reason) { return onAbstractSlayerMacroFallback(macro, reason); }

    public static final void processAbstractSlayerMacro(AbstractSlayerMacro macro) { AbstractSlayerMacroTasks.processAbstractSlayerMacro(macro); }
    public static void processAbstractSlayerMacro(AbstractSlayerMacro macro, Vec3 vec2, boolean flag, Vec3 vec3, int idx, Object obj) { AbstractSlayerMacroTasks.processAbstractSlayerMacro(macro, vec2, flag, vec3, idx, obj); }
    static final void processAbstractSlayerMacro(AbstractSlayerMacro macro, Phase prev, Phase next) { AbstractSlayerMacroHelpers.processAbstractSlayerMacro(macro, prev, next); }
    static final void processAbstractSlayerMacroPrimary(AbstractSlayerMacro macro) { AbstractSlayerMacroHelpers.processAbstractSlayerMacroPrimary(macro); }
    public static final void processAbstractSlayerMacroSecondary(AbstractSlayerMacro macro) { AbstractSlayerMacroHelpers.processAbstractSlayerMacroSecondary(macro); }
    public static final void processAbstractSlayerMacroAlt(AbstractSlayerMacro macro, MacroInterruptType interruptType) { TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, () -> onAbstractSlayerMacroAlt(macro, interruptType)); }
    public static final void processAbstractSlayerMacroAlt(AbstractSlayerMacro macro, int idx, Villager villager2) { AbstractSlayerMacroHelpers.processAbstractSlayerMacroAlt(macro, idx, villager2); }
    public static final void processAbstractSlayerMacroExtra(AbstractSlayerMacro macro) { NebulaChatLogger.processTextAlternate(macro.getMacroName(), "Successfully returned!"); }
    public static final void processAbstractSlayerMacroAux(AbstractSlayerMacro macro) { TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, () -> onAbstractSlayerMacroAlt(macro)); }
    public static final void processAbstractSlayerMacroActive(AbstractSlayerMacro macro) { AbstractSlayerMacroTasks.processAbstractSlayerMacroActive(macro); }
    public static final void processAbstractSlayerMacroCached(AbstractSlayerMacro macro) { AbstractSlayerMacroTasks.processAbstractSlayerMacroCached(macro); }
    public static final void processVillager(Villager villager2, AbstractSlayerMacro macro) { AbstractSlayerMacroTasks.processVillager(villager2, macro); }
    public static final void processVillager(Villager villager2) { new PlayerInteractionEvent.FallbackEntityAttack(villager2).postEvent(); }

    static final void processAbstractSlayerMacroAlt(AbstractSlayerMacro macro) {
        macro.applyNoneOption(NoneOption.None);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, () -> onAbstractSlayerMacroNext(macro));
    }

    public static final void processAbstractSlayerMacroFallback(AbstractSlayerMacro macro) {
        macro.applyNoneOption(NoneOption.None);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, () -> onAbstractSlayerMacroAux(macro));
    }

    public static final void processAbstractSlayerMacroNext(AbstractSlayerMacro macro) {
        NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Failed to return!");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
    }

    public static final void processAbstractSlayerMacro(AbstractSlayerMacro macro, Villager villager2) {
        macro.cache.put(villager2, Unit.INSTANCE);
        macro.clearRuntimeState();
    }

    public static final void processBooleanRef(BooleanRef booleanRef, LivingEntity livingEntity, Entity entity2) {
        if (!booleanRef.element && entity2 != livingEntity && SlayerBossEntityTracker.INSTANCE.canHandleEntitySecondary(entity2)) {
            booleanRef.element = true;
        }
    }

    @SuppressWarnings("unchecked")
    static final double resolveDistanceForCacheMap(HashMap map, AbstractSlayerMacro macro, List list, LivingEntity livingEntity) {
        return SlayerRoamScanner.cachedScore(map, macro, list, livingEntity);
    }

    public static final boolean matchesLabel(String str, ItemStack stack) { return Objects.equals(SkyBlockItemUtils.resolveText(stack), str); }
    public static final boolean matchesCombatPreset(CombatPreset preset) { return SkyBlockProfileTracker.INSTANCE.getEntry() == preset.getLocation() && (Boolean) preset.getIsAtLocation().invoke(); }
    public static final boolean matchesAbstractSlayerMacro(AbstractSlayerMacro macro) { return !(macro.entity instanceof EnderMan); }
    public static final boolean matchesAbstractSlayerMacroPrimary(AbstractSlayerMacro macro) { return macro.requiresSpecialBossPrep(); }
    public static final boolean matchesAbstractSlayerMacroSecondary(AbstractSlayerMacro macro) { return macro.isBossInAttackRange(); }
    public static final boolean matchesAbstractSlayerMacroFallback(AbstractSlayerMacro macro) { return !(macro.entity instanceof EnderMan); }
    public static final boolean matchesAbstractSlayerMacroExtra(AbstractSlayerMacro macro) { return macro.requiresSpecialBossPrep(); }
    public static final boolean matchesFunction(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    public static final boolean matchesEntity(LivingEntity livingEntity, Entity entity2) { return Objects.equals(entity2, livingEntity); }
    public static final boolean matchesInventory(Inventory inventory, Integer slotIdx) { return HealingItemType.Companion.computeHealingItemType(SkyBlockItemUtils.resolveText(inventory.getItem(slotIdx))) == null; }
    public static final List computeItems(AbstractSlayerMacro macro) { return macro.itemsAux; }
    public static final LivingEntity computeEntity(AbstractSlayerMacro macro) { return AbstractSlayerMacroHelpers.computeEntity(macro); }
    public static final Unit onLabel(String str, AbstractSlayerMacro macro, int idx) { return AbstractSlayerMacroHelpers.onLabel(str, macro, idx); }
    public static final Unit onAbstractSlayerMacro(AbstractSlayerMacro macro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacro(macro); }
    public static final Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro macro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroPrimary(macro); }
    public static final Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro macro, String str) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroPrimary(macro, str); }
    public static final Unit onAbstractSlayerMacroSecondary(AbstractSlayerMacro macro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroSecondary(macro); }
    public static final Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro macro, Entry entry, boolean flag) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroExtra(macro, entry, flag); }
    public static final Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro macro, String str) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroExtra(macro, str); }
    public static final Unit onAbstractSlayerMacroActive(AbstractSlayerMacro macro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroActive(macro); }
    public static final Unit onAbstractSlayerMacroPending(AbstractSlayerMacro macro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroPending(macro); }
    public static final Unit onAbstractSlayerMacroFinal(AbstractSlayerMacro macro) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroFinal(macro); }
    public static final Unit onAbstractSlayerMacroEntry(AbstractSlayerMacro macro, String str, boolean flag) { return AbstractSlayerMacroHelpers.onAbstractSlayerMacroEntry(macro, str, flag); }

    public static final boolean matchesEntity(Entity entity2) {
        return entity2 instanceof LivingEntity living
            && !Objects.equals(entity2, MinecraftAccessor.getPlayer())
            && !(entity2 instanceof ArmorStand)
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(living)
            && !living.isInvisible();
    }

    public static final Unit runCallback() {
        NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Failed to change setup.");
        return Unit.INSTANCE;
    }

    public static final Unit runCallbackPrimary() {
        NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Failed to change wardrobe.");
        return Unit.INSTANCE;
    }

    public static final Unit onLabel(String str) {
        InfernoVanquisherWatcher.INSTANCE.setPosition("can't walk to its spot");
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractSlayerMacro(AbstractSlayerMacro macro, Vec3 vec2, String str) { macro.vec = vec2; return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro macro, Vec3 vec2, String str) { macro.vec = vec2; return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroSecondary(AbstractSlayerMacro macro, int idx, boolean flag) { macro.lookupMapPrimary.remove(idx); return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroAlt(AbstractSlayerMacro macro) { macro.unpause(MacroInterruptType.ARROW_REFILL); return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroAlt(AbstractSlayerMacro macro, MacroInterruptType interruptType) { macro.unpause(interruptType); return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroFallback(AbstractSlayerMacro macro) { macro.enabledFallback = true; return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro macro) { macro.enabledFallback = true; return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroAux(AbstractSlayerMacro macro) { macro.applyNoneOption(NoneOption.WardrobeChange); return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroNext(AbstractSlayerMacro macro) { macro.onReturned(); return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroCached(AbstractSlayerMacro macro) { macro.updateStatePrimary(); return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroInitial(AbstractSlayerMacro macro) { macro.updateStatePrimary(); return Unit.INSTANCE; }
    public static final Unit onAbstractSlayerMacroCurrent(AbstractSlayerMacro macro) { macro.transitionSlayerPhase(Phase.LookingForMobs); return Unit.INSTANCE; }

    public static final Unit onAbstractSlayerMacroAlt(AbstractSlayerMacro macro, Function1 callback, boolean flag) {
        macro.tickCounter = RangesKt.coerceAtLeast(macro.tickCounter - 1, 0);
        callback.invoke(flag);
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractSlayerMacroSecondary(AbstractSlayerMacro macro, String str) {
        NebulaChatLogger.processTextSecondary(macro.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    static final Unit onAbstractSlayerMacro(AbstractSlayerMacro macro, String str) {
        NebulaChatLogger.processTextPrimary("Failed to call Maddox.");
        ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, macro.getMacroName(), "Failed to call Maddox.", null, 0L, null, 28, null);
        return Unit.INSTANCE;
    }

    static final Unit onAbstractSlayerMacroFallback(AbstractSlayerMacro macro, String str) {
        NebulaChatLogger.processTextPrimary("Failed to call Maddox.");
        ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, macro.getMacroName(), "Failed to call Maddox.", null, 0L, null, 28, null);
        return Unit.INSTANCE;
    }

    public enum Mode {
        None, UseItems, WardrobeChange;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum NoneOption {
        None, Maddox, WardrobeChange;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum Phase {
        None, LookingForMobs, SpawnBoss, WaitForMiniBossSpawn, WaitingForBossSpawn, PreKill, FightBoss, PostKill;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
        public static boolean enabled;

        public static boolean isEnabled() { return enabled; }
        public static void setEnabled(boolean flag) { enabled = flag; }

        static {
            if (!isEnabled()) {
                setEnabled(true);
            }
        }
    }

    public static final class SlayerMacroHelpers {
        public static final KeyMovementController MOVEMENT_CONTROLLER = new KeyMovementController();
        public static final IntRange INVENTORY_SLOT_RANGE = new IntRange(9, 35);

        public static KeyMovementController getMOVEMENT_CONTROLLER() { return MOVEMENT_CONTROLLER; }
        public static IntRange getINVENTORY_SLOT_RANGE() { return INVENTORY_SLOT_RANGE; }
    }
}
