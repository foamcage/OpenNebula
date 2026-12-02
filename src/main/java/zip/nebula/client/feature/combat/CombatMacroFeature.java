package zip.nebula.client.feature.combat;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.CombatTargetFinder;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.module.combat.CombatModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CombatMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final CombatMacroFeature INSTANCE = new CombatMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(CombatMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "presetSelector", "getPresetSelector()I", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "targetsList", "getTargetsList()[I", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "targetSeers", "getTargetSeers()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "targetObsidianDefenders", "getTargetObsidianDefenders()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "targetSilverfish", "getTargetSilverfish()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "oneTapMode", "getOneTapMode()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "useAotvAbility", "getUseAotvAbility()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "fireVeilUsage", "getFireVeilUsage()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "fireVeilNearMobs", "getFireVeilNearMobs()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "weaponType", "getWeaponType()I", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "useGemstoneGauntletAbility", "getUseGemstoneGauntletAbility()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityWeaponRange", "getBowAbilityWeaponRange()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityMinRange", "getBowAbilityMinRange()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityUseRightClick", "getBowAbilityUseRightClick()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "bowAbilityUseLeftClick", "getBowAbilityUseLeftClick()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "showFlayBeam", "getShowFlayBeam()Z", 0),
        new PropertyReference1Impl(CombatMacroFeature.class, "voidSepultureWarpUnlocked", "getVoidSepultureWarpUnlocked()Z", 0),
        new PropertyReference1Impl(
            CombatMacroFeature.class,
            "configuredReturnBackRoute",
            "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;",
            0
        )
    };

    public static boolean enabled = true;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final SettingCategory weaponsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Weapons", null, 2, null
    );
    public static final SettingCategory returnBackCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Return Back", null, 2, null
    );

    public static final MacroStatsTracker.NamedEntry entry = INSTANCE.getSessionStats().getText("Killed Mobs");
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Stats HUD", null, null, null, 28, null
    );
    public static final List<?> ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Combat Stats",
            null,
            (Function0) CombatMacroFeature::shouldMacroReadyDeferred,
            null,
            HudContentHolder.INSTANCE.getBiHandler(),
            10,
            null
        )
    );
    public static final KeybindSetting toggleCombatMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Combat Macro",
        "Assign a key to toggle the Combat Macro",
        (Function1) boolVal -> CombatMacroFeature.resolveEnabled(((Boolean) boolVal).booleanValue()),
        null,
        null,
        48,
        null
    );

    public static final String[] stateTokens;
    public static final DropdownSetting presetSelectorDelegate;
    public static final String[] secondaryStateTokens;
    public static final OrderableMultiSelectSetting targetsListDelegate;
    public static final ToggleSetting targetSeersDelegate;
    public static final ToggleSetting targetObsidianDefendersDelegate;
    public static final ToggleSetting targetSilverfishDelegate;
    public static final ToggleSetting oneTapModeDelegate;
    public static final SliderSetting rotationDurationMultiplierDelegate;
    public static final MacroTravelSettings travelMode;
    public static final ToggleSetting useAotvAbilityDelegate;
    public static final ToggleSetting fireVeilUsageDelegate;
    public static final ToggleSetting fireVeilNearMobsDelegate;
    public static final HealingSettings healingSettings;
    public static final DropdownSetting weaponTypeDelegate;
    public static final ToggleSetting useGemstoneGauntletAbilityDelegate;
    public static final SliderSetting bowAbilityWeaponRangeDelegate;
    public static final SliderSetting bowAbilityMinRangeDelegate;
    public static final ToggleSetting bowAbilityUseRightClickDelegate;
    public static final ToggleSetting bowAbilityUseLeftClickDelegate;
    public static final ToggleSetting showFlayBeamDelegate;
    public static final ToggleSetting voidSepultureWarpUnlockedDelegate;
    public static final RouteOptionSetting configuredReturnBackRouteDelegate;
    public static final String text;

    public static CombatPreset secondaryEntry;
    public static CombatTargetFinder altEntry;
    public static CombatStrategy gbErSb;
    public static int count;
    public static final CooldownTimer cooldownTimer;
    public static final BlockPos blockPos;
    public static LivingEntity livingEntity;
    public static CombatTarget fB;
    public static final HashMap<LivingEntity, CooldownTimer> lookupMap;
    public static final HashMap<LivingEntity, Vec3> secondaryLookupMap;
    public static final ArrayDeque deque;
    public static int secondaryCount;

    static {
        Collection<String> slayerPresets = SlayerAreaRegistry.INSTANCE.getItems();
        stateTokens = ArraysKt.plus(new String[] { "Custom" }, slayerPresets.toArray(new String[0]));
        presetSelectorDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Preset",
            "Select a combat preset or use custom settings",
            stateTokens,
            null,
            (Function1) number -> CombatMacroFeature.resolveCount(KotlinReflectBridge.unboxInt(number)),
            16,
            null
        );
        Map<?, ?> presetsById = HypixelEntityData.COMPANION.getPresetsById();
        LinkedHashMap<Object, Object> nonStandPresets = new LinkedHashMap<>();
        for (Map.Entry<?, ?> mapEntry : presetsById.entrySet()) {
            HypixelEntityData value = (HypixelEntityData) mapEntry.getValue();
            if (!Objects.equals(value.getEntity(), ArmorStand.class)) {
                nonStandPresets.put(mapEntry.getKey(), value);
            }
        }
        secondaryStateTokens = nonStandPresets.keySet().toArray(new String[0]);
        List<IconSource> iconSources = CollectionsKt.listOf(
            new IconSource("vanilla_mobs"),
            new IconSource("hypixel_heads"),
            new IconSource("player_skins", true)
        );
        targetsListDelegate = INSTANCE.orderableMultiSelectSetting(
            new int[0],
            "Custom Targets",
            "Select mob targets for the macro",
            secondaryStateTokens,
            iconSources,
            (Function0) CombatMacroFeature::shouldMacroReady,
            (Function1) arg -> CombatMacroFeature.resolveCountArray((int[]) arg)
        );
        targetSeersDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, true, "Target Seers", null, (Function0) CombatMacroFeature::shouldSecondaryEntry, null, 20, null
        );
        targetObsidianDefendersDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, true, "Target Obsidian Defenders", null, (Function0) CombatMacroFeature::shouldSecondaryEntrySecondary, null, 20, null
        );
        targetSilverfishDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, true, "Target Silverfish", null, (Function0) CombatMacroFeature::shouldSpiderSpider, null, 20, null
        );
        oneTapModeDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            false,
            "One Tap Mode",
            "Move to the next target after a single hit, without waiting to kill the current one",
            null,
            null,
            24,
            null
        );
        rotationDurationMultiplierDelegate = FeatureBase.numberSettingWithDefaults(
            INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null
        );
        travelMode = new MacroTravelSettings(INSTANCE);
        useAotvAbilityDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            true,
            "Use Teleport Ability",
            "Teleport to targets using Aspect of the End or Aspect of the Void",
            null,
            null,
            24,
            null
        );
        fireVeilUsageDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, false, "Use Fire Veil Ability", null, null, null, 28, null
        );
        fireVeilNearMobsDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, false, "Use Fire Veil Only Near Mobs", null, (Function0) CombatMacroFeature::shouldMacroReadyPending, null, 20, null
        );
        healingSettings = new HealingSettings(
            INSTANCE.getSettingCategory(), false, false, (Function0) CombatMacroFeature::shouldMacroReadyCached
        );
        weaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(
            weaponsCategory,
            0,
            "Weapon Type",
            "Select the weapon type for combat",
            new String[] { "Melee", "Bow", "Straight Ability", "Flay", "Wither Impact" },
            null,
            null,
            48,
            null
        );
        useGemstoneGauntletAbilityDelegate = SettingCategory.invokeWithDefaults(
            weaponsCategory,
            true,
            "Use Gemstone Gauntlet Ability",
            "Use the Gemstone Gauntlet abilities",
            (Function0) CombatMacroFeature::shouldMacroReadyFallback,
            null,
            16,
            null
        );
        bowAbilityWeaponRangeDelegate = SettingCategory.invokeWithDefaults(
            weaponsCategory,
            15.0,
            "Bow/Ability Range",
            "Maximum range to attack",
            5.0,
            30.0,
            0,
            null,
            (Function0) CombatMacroFeature::shouldMacroReadyAlt,
            null,
            320,
            null
        );
        bowAbilityMinRangeDelegate = SettingCategory.invokeWithDefaults(
            weaponsCategory,
            5.0,
            "Bow/Ability Min Range",
            "Minimum distance to maintain from target",
            2.0,
            15.0,
            0,
            null,
            (Function0) CombatMacroFeature::shouldMacroReadyLatest,
            null,
            320,
            null
        );
        bowAbilityUseRightClickDelegate = SettingCategory.invokeWithDefaults(
            weaponsCategory,
            true,
            "Bow/Ability Use Right Click",
            "Use right click to attack",
            (Function0) CombatMacroFeature::shouldMacroReadyAuxiliary,
            null,
            16,
            null
        );
        bowAbilityUseLeftClickDelegate = SettingCategory.invokeWithDefaults(
            weaponsCategory,
            false,
            "Bow/Ability Use Left Click",
            "Use left click to attack",
            (Function0) CombatMacroFeature::shouldMacroReadyExtended,
            null,
            16,
            null
        );
        showFlayBeamDelegate = SettingCategory.invokeWithDefaults(
            weaponsCategory, false, "Show Flay's Beam", null, null, null, 28, null
        );
        voidSepultureWarpUnlockedDelegate = SettingCategory.invokeWithDefaults(
            returnBackCategory, false, "Void Sepulture Warp Unlocked", null, (Function0) CombatMacroFeature::shouldZealotVoid, null, 20, null
        );
        configuredReturnBackRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(
            returnBackCategory,
            null,
            "Custom Return Route",
            "Route to follow when returning back. Leave empty to use the selected preset's route.",
            Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
            null,
            null,
            48,
            null
        );
        text = "Select a Preset or a Custom Return Route in the " + INSTANCE.getMacroName() + " settings.";
        altEntry = CombatMacroTargetSelector.createEmptyTargetFilter();
        gbErSb = new MeleeCombatStrategy(null, 1, null);
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
        blockPos = new BlockPos(-597, 23, -276);
        lookupMap = new HashMap<>();
        secondaryLookupMap = new HashMap<>();
        deque = new ArrayDeque();
    }

    public CombatMacroFeature() {
        super("Combat Macro", CombatModule.INSTANCE, null, 0L, 12, null);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public int getPresetSelectorValue() {
        return ((Number) presetSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    public int[] getTargetsListValue() {
        return (int[]) targetsListDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final boolean getTargetSeers() {
        return (Boolean) targetSeersDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final boolean getTargetObsidianDefenders() {
        return (Boolean) targetObsidianDefendersDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final boolean getTargetSilverfish() {
        return (Boolean) targetSilverfishDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public boolean isOneTapModeEnabled() {
        return (Boolean) oneTapModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public Number getRotationMultiplierValue() {
        return (Number) rotationDurationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public boolean isUseAotvEnabled() {
        return (Boolean) useAotvAbilityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public boolean isFireVeilEnabled() {
        return (Boolean) fireVeilUsageDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public boolean isFireVeilNearMobsEnabled() {
        return (Boolean) fireVeilNearMobsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public int getWeaponTypeValue() {
        return ((Number) weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue();
    }

    public boolean isGemstoneGauntletAbilityEnabled() {
        return (Boolean) useGemstoneGauntletAbilityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public Number getBowRangeValue() {
        return (Number) bowAbilityWeaponRangeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public Number getBowMinRangeValue() {
        return (Number) bowAbilityMinRangeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public boolean isBowRightClickEnabled() {
        return (Boolean) bowAbilityUseRightClickDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    public boolean isBowLeftClickEnabled() {
        return (Boolean) bowAbilityUseLeftClickDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public final boolean getShowFlayBeam() {
        return (Boolean) showFlayBeamDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    private boolean getVoidSepultureWarpUnlocked() {
        return (Boolean) voidSepultureWarpUnlockedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    private NamedSettingOption getConfiguredReturnBackRoute() {
        return (NamedSettingOption) configuredReturnBackRouteDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        CombatPreset preset = this.resolveEntry();
        return preset != null ? new AreaRequirement(preset.getName(), () -> canHandleEntryAlt(preset)) : null;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List<?> getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleCombatMacroSetting;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelMode;
    }

    @Override
    public HealingPolicy getActiveRoute() {
        return healingSettings.getHealingPolicy();
    }

    @Override
    public String getNoReturnReason() {
        return text;
    }

    @Override
    public boolean shouldReturnBack() {
        return enabled;
    }

    public void setEnabled(boolean flag) {
        enabled = flag;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        if (this.getVoidSepultureWarpUnlocked()
            && Objects.equals(secondaryEntry != null ? secondaryEntry.getName() : null, "Zealot (Void Sepulture)")) {
            return new WarpRoute(
                "Zealot_VoidSepulture",
                "sepulture",
                secondaryEntry.getLocation(),
                CollectionsKt.listOf(
                    new WaitForPositionWaypoint(new BlockPos(-570, 6, -318), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS))
                )
            );
        }
        NamedSettingOption custom = this.getConfiguredReturnBackRoute();
        if (custom != null) {
            return custom;
        }
        return secondaryEntry != null ? secondaryEntry.getRoute() : null;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        NamedSettingOption target = this.getTargetLocation();
        return target != null ? new CombatPresetTravelTask(target) : null;
    }

    @Override
    public boolean onEnable() {
        this.clearRuntimeState();
        invokeWithDefaults(this, 0, null, 3, null);
        CombatStrategy strategy = CombatMacroTargetSelector.buildWeaponStrategy(this);
        if (strategy == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Unknown weapon type " + this.getWeaponTypeValue());
            return false;
        }
        gbErSb = strategy;
        count = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, count, "combat-weapon", null, 4, null);
        return true;
    }

    @Override
    public void onDisable() {
        this.clearRuntimeState();
        HotbarSlotStack.INSTANCE.resetState();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.clearRuntimeState();
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        lookupMap.clear();
        secondaryLookupMap.clear();
        deque.clear();
        secondaryCount = 0;
    }

    @Override
    public void clearRuntimeState() {
        this.setCurrentLivingTarget(null);
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RouteExecutor.INSTANCE.stopTask();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        CombatMacroTargetSelector.tickCombatMacro(this);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.isOneTapModeEnabled()) {
            return;
        }
        String presetName = secondaryEntry != null ? secondaryEntry.getName() : null;
        if (presetName == null || !presetName.startsWith("Zealot (")) {
            return;
        }
        String msg = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (msg.startsWith("You need to kill Voidgloom Seraph") && livingEntity != null) {
            NebulaChatLogger.logText(this.getMacroName(), "Ignoring Voidgloom Seraph target");
            lookupMap.put(livingEntity, new CooldownTimer(DurationKt.toDuration(200, DurationUnit.SECONDS)));
            this.clearRuntimeState();
        }
    }

    public void setCurrentLivingTarget(LivingEntity entity) {
        livingEntity = entity;
        fB = entity != null ? CombatTargetExtensions.asCombatTarget(entity) : null;
    }

    public final MacroStatsTracker.NamedEntry getEntry() {
        return entry;
    }

    public final String getSecondaryEntry() {
        if (secondaryEntry != null && secondaryEntry.getName() != null) {
            return secondaryEntry.getName();
        }
        return this.getTargetsListValue().length == 0 ? "No Target" : "Custom";
    }

    public final String getText() {
        return CombatMacroTargetSelector.resolveHudIconKey(this);
    }

    private CombatPreset resolveEntry() {
        int selector = this.getPresetSelectorValue();
        return selector == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForCount(selector - 1);
    }

    public static void invokeWithDefaults(CombatMacroFeature feature, int presetIdx, int[] targetIdxs, int mask, Object marker) {
        int resolvedPreset = (mask & 1) != 0 ? feature.getPresetSelectorValue() : presetIdx;
        int[] resolvedTargets = (mask & 2) != 0 ? feature.getTargetsListValue() : targetIdxs;
        CombatMacroTargetSelector.rebuildTargetFinder(resolvedPreset, resolvedTargets);
    }

    public static final boolean canHandleEntry(Map.Entry<?, ?> entryObj) {
        LivingEntity key = (LivingEntity) entryObj.getKey();
        CooldownTimer timer = (CooldownTimer) entryObj.getValue();
        return !MobHeadTextureUtil.matchesEntityAlt(key) || CooldownTimer.hasElapsedWithDefaults(timer, false, 1, null);
    }

    public static final boolean canHandleEntrySecondary(Map.Entry<?, ?> entryObj) {
        LivingEntity key = (LivingEntity) entryObj.getKey();
        Vec3 pos = (Vec3) entryObj.getValue();
        return !MobHeadTextureUtil.matchesEntityAlt(key) || key.position().distanceTo(pos) > 5.0;
    }

    public static final boolean canHandleEntryAlt(CombatPreset preset) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == preset.getLocation() && (Boolean) preset.getIsAtLocation().invoke();
    }

    public static final void updateSecondaryCount(LivingEntity killed) {
        CombatMacroTargetSelector.recordKilledEntity(killed);
    }

    public static final void updateSecondaryCountSecondary() {
        secondaryCount++;
        CombatMacroTargetSelector.triggerReturnRouteAfterFailures(INSTANCE);
    }

    public static final void updateSecondaryCountAlt() {
        secondaryCount = 0;
    }

    public static final void recordFailedPathfind(LivingEntity entity) {
        NebulaChatLogger.processTextPrimary("Failed to pathfind to target!");
        secondaryLookupMap.put(entity, entity.position());
        INSTANCE.clearRuntimeState();
    }

    public static final Unit resolveSecondaryLookup() {
        secondaryLookupMap.clear();
        secondaryCount = 0;
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx) {
        invokeWithDefaults(INSTANCE, idx, null, 2, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountArray(int[] idxs) {
        invokeWithDefaults(INSTANCE, 0, idxs, 1, null);
        return Unit.INSTANCE;
    }

    public static final CooldownTimer getCooldownTimer() {
        return cooldownTimer;
    }

    public static final BlockPos getBlockPos() {
        return blockPos;
    }

    public static final CombatPreset resolveEntry(CombatMacroFeature feature) {
        return feature.resolveEntry();
    }

    public static final boolean shouldMacroReady() {
        return INSTANCE.getPresetSelectorValue() != 0;
    }

    public static final boolean shouldMacroReadyFallback() {
        return INSTANCE.getWeaponTypeValue() != 0;
    }

    public static final boolean shouldMacroReadyAlt() {
        int weaponType = INSTANCE.getWeaponTypeValue();
        return weaponType < 1 || weaponType >= 3;
    }

    public static final boolean shouldMacroReadyLatest() {
        return shouldMacroReadyAlt();
    }

    public static final boolean shouldMacroReadyAuxiliary() {
        return shouldMacroReadyAlt();
    }

    public static final boolean shouldMacroReadyExtended() {
        return shouldMacroReadyAlt();
    }

    public static final boolean shouldMacroReadyPending() {
        return !INSTANCE.isFireVeilEnabled();
    }

    public static final boolean shouldMacroReadyCached() {
        return INSTANCE.hasRequiredRole();
    }

    public static final boolean shouldMacroReadyDeferred() {
        return INSTANCE.getShowHud();
    }

    public static final boolean shouldSecondaryEntry() {
        return !Objects.equals(secondaryEntry != null ? secondaryEntry.getName() : null, "Zealot (Dragon's Nest)");
    }

    public static final boolean shouldSecondaryEntrySecondary() {
        return shouldSecondaryEntry();
    }

    public static final boolean shouldSpiderSpider() {
        CombatPreset preset = INSTANCE.resolveEntry();
        String name = preset != null ? preset.getName() : null;
        return !SetsKt.setOf("Spider (Spider Mound)", "Spider (Arachne's Burrow)").contains(name);
    }

    public static final boolean shouldZealotVoid() {
        return !Objects.equals(stateTokens[INSTANCE.getPresetSelectorValue()], "Zealot (Void Sepulture)");
    }

    public static final class HudContentHolder {
        public static final HudContentHolder INSTANCE;
        public static Function2 biHandler;
        public static int count;

        static {
            if (getCount() == 0) {
                setCount(99);
            }
            INSTANCE = new HudContentHolder();
            biHandler = ComposableLambdaKt.composableLambdaInstance(
                -1502846198,
                false,
                (Function2) (composer, number) -> renderContent((Composer) composer, ((Number) number).intValue())
            );
        }

        public final Function2 getBiHandler() {
            return biHandler;
        }

        public static final Unit renderContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                CombatMacroHudRenderer.renderContent(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static void setCount(int idx) {
            count = idx;
        }

        public static int getCount() {
            return count;
        }
    }
}
