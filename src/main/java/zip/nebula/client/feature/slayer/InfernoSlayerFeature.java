package zip.nebula.client.feature.slayer;

import java.util.List;
import java.util.function.Predicate;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.healing.AutoHealPolicy;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.core.SlayerHazardDistanceMap;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoDodgeController;
import zip.nebula.client.feature.slayer.inferno.InfernoRagnarockHandler;
import zip.nebula.client.feature.slayer.inferno.InfernoTombAreaHelper;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;
import zip.nebula.client.feature.slayer.inferno.InfernoWaitController;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class InfernoSlayerFeature extends AbstractSlayerMacro implements FeatureBase {

    public static final InfernoSlayerFeature INSTANCE = new InfernoSlayerFeature();
    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(InfernoSlayerFeature.class, "tombWarpUnlocked", "getTombWarpUnlocked()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "spawnAreas", "getSpawnAreas()[I", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "useRagnarock", "getUseRagnarock()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "demonSkip", "getDemonSkip()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "skipFirstSplitOnly", "getSkipFirstSplitOnly()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "grappleWhileSpawning", "getGrappleWhileSpawning()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "grappleMiniBosses", "getGrappleMiniBosses()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "dodgeBeam", "getDodgeBeam()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "breakPillars", "getBreakPillars()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "autoGummyBear", "getAutoGummyBear()Z", 0),
        new PropertyReference1Impl(InfernoSlayerFeature.class, "gummyMaxPrice", "getGummyMaxPrice()Ljava/lang/Number;", 0)
    };
    public static final SettingCategory settingGroup = SlayerModule.INSTANCE.getConfigManager()
        .getOrCreateCategory("Inferno Slayer Macro", InfernoSlayerFeature::shouldSlayerReadyCached);
    public static final boolean enabled = true;
    public static final SlayerFootworkController footworkTookThe = new SlayerFootworkController(INSTANCE.getMacroName());
    public static final MoodyGrappleshotController moodygrappleshot = new MoodyGrappleshotController(
        "slayer-inferno-grappleshot",
        6.0,
        InfernoSlayerFeature::resolveAmount,
        InfernoSlayerFeature::shouldSlayerKillingmobsweapon,
        entity -> BlazeDemonTracker.INSTANCE.isBossEntity((LivingEntity) entity)
    );
    public static final List<?> ITEMS = CollectionsKt.plus(
        INSTANCE.getBaseEventSubscribers(), CollectionsKt.listOf(footworkTookThe)
    );
    public static final ToggleSetting tombWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Smoldering Tomb Warp Unlocked",
        null,
        InfernoSlayerFeature::shouldSlayerReadyAuxiliary,
        null,
        20,
        null
    );
    public static final List<InfernoTombAreaHelper.SpawnAreaPreset> items = InfernoTombAreaHelper.SPAWN_AREAS;
    public static final OrderableMultiSelectSetting spawnAreasDelegate = SettingCategory.invokeWithDefaultsAlt(
        INSTANCE.getSettingCategory(),
        new int[]{0},
        "Spawn Areas",
        "Fights only in these parts of the tomb. Select none to fight anywhere.",
        InfernoTombAreaHelper.getSpawnAreaNames(),
        null,
        InfernoSlayerFeature::shouldSlayerReadyPrevious,
        null,
        80,
        null
    );
    public static final ToggleSetting useRagnarockDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Use Ragnarock",
        "Casts it when the demons spawn.",
        InfernoSlayerFeature::shouldSlayerReadyFallback,
        null,
        16,
        null
    );
    public static final ToggleSetting demonSkipDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Demon Skip",
        "Kills the demons with a frozen Blaze's splash. Needs the Moody Grappleshot and the Ice Spray Wand.",
        InfernoSlayerFeature::shouldSlayerReadyExtended,
        null,
        16,
        null
    );
    public static final ToggleSetting skipFirstSplitOnlyDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "First Split Only",
        null,
        InfernoSlayerFeature::shouldSlayerReadyLatest,
        null,
        20,
        null
    );
    public static final ToggleSetting grappleWhileSpawningDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        true,
        "Grapple While Spawning",
        "Pulls far-off Blazes in with the Moody Grappleshot.",
        InfernoSlayerFeature::shouldSlayerReadyPending,
        null,
        16,
        null
    );
    public static final ToggleSetting grappleMiniBossesDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Grapple Mini-Bosses",
        null,
        InfernoSlayerFeature::shouldSlayerReadyPrimary,
        null,
        20,
        null
    );
    public static final ToggleSetting dodgeBeamDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        true,
        "Dodge Quazii's Beam",
        null,
        InfernoSlayerFeature::shouldSlayerReadyAlt,
        null,
        20,
        null
    );
    public static final ToggleSetting breakPillarsDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        true,
        "Break Fire Pillars",
        null,
        InfernoSlayerFeature::shouldSlayerReadyExtra,
        null,
        20,
        null
    );
    public static final ToggleSetting autoGummyBearDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        true,
        "Auto Gummy Bear",
        "Buys and eats Re-heated Gummy Polar Bears to keep the buff up. Needs a Booster Cookie.",
        InfernoSlayerFeature::shouldSlayerReadyDeferred,
        null,
        16,
        null
    );
    public static final SliderSetting gummyMaxPriceDelegate = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        1000000,
        "Gummy Bear Max Price",
        null,
        100000,
        10000000,
        -5,
        null,
        InfernoSlayerFeature::shouldSlayerReadySecondary,
        null,
        324,
        null
    );
    public static final SlayerHazardDistanceMap slayerHazardDistance = new SlayerHazardDistanceMap(6);
    public static final MutableBlockPos mutablePos = new MutableBlockPos();
    public static boolean active;
    public static final List<BlockPos> secondaryItems = InfernoTombAreaHelper.ALL_TOMB_WAYPOINTS;
    public static final CombatPreset entry = null;
    public static final boolean secondaryEnabled = false;

    public InfernoSlayerFeature() {
        super(LivingEntity.class);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return settingGroup;
    }

    @Override
    public List<?> getEventSubscribers() {
        return ITEMS;
    }

    public final SlayerFootworkController getFootworkTookThe() {
        return footworkTookThe;
    }

    public final MoodyGrappleshotController getMoodygrappleshot() {
        return moodygrappleshot;
    }

    public final InfernoPillarTracker.EntitySnapshot getEntry() {
        InfernoPillarTracker.EntitySnapshot pillar = InfernoPillarTracker.INSTANCE.getEntriesMap();
        return (pillar != null && this.getBreakPillars()) ? pillar : null;
    }

    public final boolean getUseRagnarock() {
        return (Boolean) useRagnarockDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final boolean getDemonSkip() {
        return (Boolean) demonSkipDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final boolean getSkipFirstSplitOnly() {
        return (Boolean) skipFirstSplitOnlyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final boolean getGrappleWhileSpawning() {
        return (Boolean) grappleWhileSpawningDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final boolean getDodgeBeam() {
        return (Boolean) dodgeBeamDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private boolean getTombWarpUnlocked() {
        return (Boolean) tombWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private int[] getSpawnAreas() {
        return (int[]) spawnAreasDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getGrappleMiniBosses() {
        return (Boolean) grappleMiniBossesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private boolean getBreakPillars() {
        return (Boolean) breakPillarsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private boolean getAutoGummyBear() {
        return (Boolean) autoGummyBearDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private Number getGummyMaxPrice() {
        return (Number) gummyMaxPriceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    @Override
    public boolean allowsEarlyAbilityUse() {
        return false;
    }

    @Override
    public boolean isBossInAttackRange() {
        return secondaryEnabled;
    }

    @Override
    public boolean prefersMeleeCombat() {
        return enabled;
    }

    @Override
    public CombatPreset getConfiguredReturnRoute() {
        return entry;
    }

    @Override
    public CombatPreset getDefaultSlayerRoute() {
        return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Blaze (Smoldering Tomb)");
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        if (!this.getTombWarpUnlocked()) {
            return super.getTargetLocation();
        }
        return new WarpRoute(
            "Blaze_SmolderingTomb",
            "smold",
            SkyBlockProfileTracker.Stage.CRIMSON_ISLE,
            CollectionsKt.listOf(
                new WaitForPositionWaypoint(new BlockPos(-291, 122, -997), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS))
            )
        );
    }

    @Override
    public HealingPolicy getActiveRoute() {
        HealingPolicy base = super.getActiveRoute();
        if (base == null) {
            return null;
        }
        HealingPolicy bossAdjusted = InfernoBossController.INSTANCE.getLivingEntity() != null
            ? HealingPolicy.copyWithDefaults(base, base.getEmergencyBelow(), 0.0, 0, null, 14, null)
            : base;
        if (BlazeSlayerInfernoSkipper.INSTANCE.isReady()) {
            return HealingPolicy.copyWithDefaults(bossAdjusted, 0.0, 0.0, 0, AutoHealPolicy.OFF, 7, null);
        }
        return bossAdjusted;
    }

    @Override
    public List<BlockPos> getHazardAvoidanceZones() {
        return InfernoTombAreaHelper.resolveHazardAvoidanceZones(this.isAtSmolderingTomb(), this.getSpawnAreas());
    }

    @Override
    public boolean canEngageSlayerCombat() {
        return InfernoBossController.INSTANCE.getLivingEntity() == null && super.canEngageSlayerCombat();
    }

    @Override
    public boolean isBossDirectlyAttackable() {
        InfernoBossController.NoneKind phase = InfernoBossController.INSTANCE.getEntryAlt();
        if (phase != InfernoBossController.NoneKind.NONE && phase != InfernoBossController.NoneKind.BOSS) {
            return false;
        }
        HellionShieldManager.Tag tag = InfernoBossController.INSTANCE.getSecondaryEntry();
        return (tag == null || !tag.isImmune()) && this.getEntry() == null && !InfernoMover.INSTANCE.hasUrgentHazard();
    }

    @Override
    public boolean shouldTriggerSlayerFailsafe() {
        active = SlayerMainFeature.INSTANCE.getChangeSetup() == 0 && SlayerQuestTracker.INSTANCE.getCount() > 0;
        if (active && this.verifyCombatSetup()) {
            return false;
        }
        moodygrappleshot.resetState();
        slayerHazardDistance.clearState();
        return true;
    }

    @Override
    public void tickSlayerBossCombat() {
        if (!active) {
            active = true;
            if (!this.verifyCombatSetup()) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
                return;
            }
        }
        InfernoDodgeController.INSTANCE.updateInfernoDodge();
    }

    @Override
    public void performSlayerAttack() {
        LivingEntity current = this.getCurrentBossEntity();
        Blaze grappleTarget = null;
        if (current instanceof Blaze blaze
            && (this.getGrappleWhileSpawning() || (this.getGrappleMiniBosses() && this.isTargetBossEntity(blaze)))) {
            grappleTarget = blaze;
        }
        if (!moodygrappleshot.hasBlaze(grappleTarget)) {
            super.performSlayerAttack();
        }
    }

    @Override
    public boolean isBossHazardActive() {
        boolean grappleConfigured = this.getGrappleWhileSpawning() || this.getGrappleMiniBosses() || this.getDemonSkip();
        if (grappleConfigured && moodygrappleshot.isActionCallback(InfernoSlayerFeature::resolveInfernoSlayerSecondary)) {
            this.pause(MacroInterruptType.GRAPPLESHOT);
            return true;
        }
        if (this.getAutoGummyBear() && InfernoGummyBearTask.INSTANCE.isItemStack()) {
            this.pause(MacroInterruptType.GUMMY_BEAR);
            InfernoGummyBearTask.INSTANCE.executeGummyBearStep(
                Unit.INSTANCE,
                new InfernoGummyBearTask.StateSnapshot(
                    this.getGummyMaxPrice().doubleValue(),
                    InfernoSlayerFeature::updateInfernoSlayer,
                    InfernoSlayerFeature::resolveText
                )
            );
            return true;
        }
        return false;
    }

    @Override
    public double scoreSlayerCandidate(LivingEntity candidate, List list) {
        boolean highPriorityBoss = this.isTargetBossEntity(candidate) || InfernoVanquisherWatcher.INSTANCE.shouldVanquisher(candidate);
        Blaze hookedBlaze = moodygrappleshot.getBlaze();
        if (hookedBlaze != null) {
            return (hookedBlaze != candidate && !highPriorityBoss) ? 1000.0 : 0.0;
        }
        Vec3 floorPos = InfernoTombAreaHelper.findFloorBelowEntity(candidate, mutablePos);
        double millenniaPenalty = this.isMillenniaAgedBlaze(candidate) ? 200.0 : 0.0;
        double floatingPenalty = (floorPos == null && !highPriorityBoss) ? 1000.0 : 0.0;
        double baseScore = millenniaPenalty + floatingPenalty;
        if (SlayerQuestTracker.INSTANCE.getCountSecondary() < 80) {
            return baseScore;
        }
        Vec3 checkPos = floorPos != null ? floorPos : candidate.position();
        return baseScore + slayerHazardDistance.resolveAmount(checkPos);
    }

    @Override
    public boolean isValidSlayerMob(LivingEntity entity) {
        if (!(entity instanceof Blaze)) {
            return false;
        }
        CombatPreset route = this.resolveActiveSlayerRoute();
        Predicate<LivingEntity> routeFilter = route != null ? route.getAdditionalFilter() : null;
        boolean matchesRoute = routeFilter != null && routeFilter.test(entity);
        if (!matchesRoute && !this.isMillenniaAgedBlaze(entity)) {
            return false;
        }
        return !this.isOutsideSelectedSpawnAreas(entity);
    }

    @Override
    public boolean canTargetSlayerEntity(LivingEntity entity) {
        return entity instanceof Blaze && !this.isOutsideSelectedSpawnAreas(entity);
    }

    @Override
    public boolean shouldUseSupportItem(LivingEntity entity) {
        return super.shouldUseSupportItem(entity) && !this.isMillenniaAgedBlaze(entity);
    }

    @Override
    public void onFullPause() {
        super.onFullPause();
        InfernoDodgeController.INSTANCE.resetState();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        InfernoDodgeController.INSTANCE.resetState();
    }

    @Override
    public void resetSlayerBossState() {
        InfernoDodgeController.INSTANCE.resetState();
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        slayerHazardDistance.clearState();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String raw = receive.getMessage().getString();
        InfernoRagnarockHandler.INSTANCE.extractSecondaryTimestamp(StringsKt.trim(raw).toString());
        InfernoHazardTracker.INSTANCE.applyDamageQuazii(NebulaRuntime.parseTextSecondary(raw));
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        InfernoHazardTracker.INSTANCE.processBlockPos(changed.getPos(), changed.getOldState(), changed.getNewState());
        slayerHazardDistance.updateBlockPos(changed.getPos(), changed.getOldState(), changed.getNewState());
    }

    @Subscribe
    public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
        String clean = StringsKt.trim(NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString())).toString();
        InfernoRagnarockHandler.INSTANCE.setSecondaryTimestamp(clean);
    }

    @Subscribe
    public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getMacro() == this && pauseChanged.getPreviousReason() == MacroInterruptType.GRAPPLESHOT) {
            InventoryTaskManager.INSTANCE.stopIfRunning();
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        InfernoHazardTracker.INSTANCE.applyWorldRenderer(render3DEvent);
        InfernoWaitController.INSTANCE.setItems(render3DEvent);
    }

    private boolean isMillenniaAgedBlaze(LivingEntity entity) {
        String label = BlazeDemonTracker.INSTANCE.resolveTextAlt(entity);
        return label != null && label.contains("Millennia-Aged Blaze");
    }

    private boolean isOutsideSelectedSpawnAreas(LivingEntity entity) {
        return InfernoTombAreaHelper.isEntityOutsideSelectedAreas(
            entity, this.isAtSmolderingTomb(), this.getSpawnAreas(), mutablePos
        );
    }

    private boolean isAtSmolderingTomb() {
        CombatPreset preset = this.getDefaultSlayerRoute();
        return preset != null
            && SkyBlockProfileTracker.INSTANCE.getEntry() == preset.getLocation()
            && Boolean.TRUE.equals(preset.getIsAtLocation().invoke());
    }

    private boolean verifyCombatSetup() {
        return InfernoTombAreaHelper.verifyCombatEquipment(
            this.getMacroName(), this.getUseRagnarock(), this.getDemonSkip(), moodygrappleshot
        );
    }

    private boolean isOtherBossSelected() {
        SlayerBossType selected = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        return selected != null && selected != SlayerBossType.InfernoDemonlord;
    }

    public static final boolean shouldSlayerKillingmobsweapon() {
        return HotbarSlotStack.INSTANCE.isTextPrimary("slayer-killingmobsweapon");
    }

    public static final double resolveAmount() {
        return SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue();
    }

    public static final Unit resolveInfernoSlayer() {
        INSTANCE.unpause(MacroInterruptType.GUMMY_BEAR);
        return Unit.INSTANCE;
    }

    public static final void updateInfernoSlayer() {
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, InfernoSlayerFeature::resolveInfernoSlayer);
    }

    public static final Unit resolveInfernoSlayerAlt() {
        INSTANCE.unpause(MacroInterruptType.GRAPPLESHOT);
        return Unit.INSTANCE;
    }

    public static final Unit resolveInfernoSlayerSecondary() {
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, InfernoSlayerFeature::resolveInfernoSlayerAlt);
        return Unit.INSTANCE;
    }

    public static final Unit resolveText(String errorMsg) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), errorMsg);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
        return Unit.INSTANCE;
    }

    public static final boolean shouldSlayerReadyCached() {
        return INSTANCE.hasRequiredRole();
    }

    public static final boolean shouldSlayerReadyAuxiliary() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyPrevious() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyFallback() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyExtended() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyLatest() {
        return INSTANCE.isOtherBossSelected() || !INSTANCE.getDemonSkip();
    }

    public static final boolean shouldSlayerReadyPending() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyPrimary() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyAlt() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyExtra() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadyDeferred() {
        return INSTANCE.isOtherBossSelected();
    }

    public static final boolean shouldSlayerReadySecondary() {
        return INSTANCE.isOtherBossSelected() || !INSTANCE.getAutoGummyBear();
    }
}
