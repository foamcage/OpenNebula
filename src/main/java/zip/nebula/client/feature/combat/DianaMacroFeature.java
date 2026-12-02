package zip.nebula.client.feature.combat;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.SkyBlockEvents.HypixelMobSpawnEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.MinosHunterCaptureHandler;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.diana.DianaBurrowDigController;
import zip.nebula.client.feature.combat.diana.DianaLifecycleHelper;
import zip.nebula.client.feature.combat.diana.DianaMobSpawnController;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.module.combat.DianaModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.human.RotationHandle;

public final class DianaMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final DianaMacroFeature INSTANCE = new DianaMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(DianaMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "followBurrowChain", "getFollowBurrowChain()Z", 0),
        new MutablePropertyReference1Impl(DianaMacroFeature.class, "weaponType", "getWeaponType()I", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "secondaryWeaponType", "getSecondaryWeaponType()I", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "secondaryWeaponSlot", "getSecondaryWeaponSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "secondaryWeaponMobs", "getSecondaryWeaponMobs()[I", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "kingMinosSecondaryMode", "getKingMinosSecondaryMode()I", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "prefire", "getPrefire()I", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "blackHoleOnMinos", "getBlackHoleOnMinos()Z", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "dodgeIronBlocks", "getDodgeIronBlocks()Z", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "aotvToAirborneMobs", "getAotvToAirborneMobs()Z", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "notifyOnMobSpawn", "getNotifyOnMobSpawn()[I", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "loadoutSwaps", "getLoadoutSwaps()[I", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "attackWardrobeSlot", "getAttackWardrobeSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "restoreWardrobeSlot", "getRestoreWardrobeSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "swapWardrobeDuringFight", "getSwapWardrobeDuringFight()Z", 0),
        new PropertyReference1Impl(DianaMacroFeature.class, "wardrobeSwapMobs", "getWardrobeSwapMobs()[I", 0),
        new MutablePropertyReference1Impl(DianaMacroFeature.class, "unlockedWarps", "getUnlockedWarps()[I", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final SettingCategory combatCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Combat", null, 2, null);
    public static final SettingCategory healingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Healing", null, 2, null);
    public static final SettingCategory travelCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Travel", null, 2, null);
    public static final SettingCategory setupSwapperCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Setup Swapper", null, 2, null);
    public static final SettingCategory warpsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Warps", null, 2, null);

    public static final MacroStatsTracker.NamedEntry burrowsStat = INSTANCE.getSessionStats().getText("Burrows");
    public static final MacroStatsTracker.NamedEntry killedMobsStat = INSTANCE.getSessionStats().getText("Killed Mobs");
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
    public static final List<?> DIANA_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Diana Stats", null, (Function0) DianaMacroCallbacks::shouldDianaMacroDirect, null,
            DianaMacroCallbacks.DianaHudSingletons.INSTANCE.getComposableContent(), 10, null
        )
    );
    public static final ToggleSetting followBurrowChainSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Follow Burrow Chain", "Only dig burrows predicted by the current chain.", null, null, 24, null
    );
    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(0.0F);
    public static final NamedSettingOption targetDefault = new IslandRoute("Default", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList());
    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.HUB);
    public static final KeybindSetting toggle = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null,
        (Function1) boolVal -> DianaMacroCallbacks.handleDianaMacroAlt(((Boolean) boolVal).booleanValue()), null, null, 52, null
    );

    public static final String[] TEXT_ARRAY;
    public static final DropdownSetting weaponTypeDelegate;
    public static final SliderSetting weaponSlotSetting = SettingCategory.invokeWithDefaults(combatCategory, 1, "Main Weapon Slot", null, 1, 8, 0, null, null, null, 484, null);
    public static final DropdownSetting secondaryWeaponTypeDelegate;
    public static final SliderSetting secondaryWeaponSlotSetting = SettingCategory.invokeWithDefaults(
        combatCategory, 1, "Secondary Weapon Slot", null, 1, 8, 0, null, (Function0) DianaMacroCallbacks::isDianaMacroNow, null, 356, null
    );
    public static final OrderableMultiSelectSetting secondaryWeaponMobsDelegate;
    public static final DropdownSetting kingMinosSecondaryModeDelegate;
    public static final DropdownSetting prefireDelegate;
    public static final ToggleSetting blackHoleOnMinosSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "Use Black Hole on Minos", null, null, null, 28, null);
    public static final ToggleSetting dodgeIronBlocksSetting = SettingCategory.invokeWithDefaults(combatCategory, true, "Dodge Iron Blocks", null, null, null, 28, null);
    public static final ToggleSetting aotvToAirborneMobsSetting = SettingCategory.invokeWithDefaults(
        combatCategory, true, "AOTV to Mobs in the Air",
        "With a melee weapon, teleports up to a mob out of reach in the air (a Harpy) instead of waiting for it to come down.",
        null, null, 24, null
    );
    public static final HealingSettings healingSettings = new HealingSettings(healingCategory, true, (Function0) DianaMacroCallbacks::shouldDianaMacroCached);
    public static final OrderableMultiSelectSetting notifyOnMobSpawnDelegate;
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0.7, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null
    );
    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE, travelCategory);
    public static final OrderableMultiSelectSetting loadoutSwapsDelegate;
    public static final SliderSetting attackWardrobeSlotSetting = SettingCategory.invokeWithDefaults(
        setupSwapperCategory, 0, "Attack Wardrobe Slot", "Wardrobe or loadout slot to equip for mobs. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null
    );
    public static final SliderSetting restoreWardrobeSlotSetting = SettingCategory.invokeWithDefaults(
        setupSwapperCategory, 0, "Restore Wardrobe Slot", "Wardrobe or loadout slot to restore after combat. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null
    );
    public static final ToggleSetting swapWardrobeDuringFightSetting = SettingCategory.invokeWithDefaults(
        setupSwapperCategory, false, "Swap Wardrobe During Fight", "Swap after selected Diana mobs spawn instead of before digging mob burrows.", null, null, 24, null
    );
    public static final OrderableMultiSelectSetting wardrobeSwapMobsDelegate;
    public static final List<Warp> ITEMS;
    public static final OrderableMultiSelectSetting unlockedWarpsDelegate;
    public static final Set<EntityType<?>> TRACKED_SET;
    public static final List<String> ACTIVE_ITEMS;

    public static MacroState macroState;
    public static final MeleeCombatStrategy combatHelper;
    public static final BowWeaponHandler activeComponent;
    public static final StraightLineWeaponHandler activeCombatHelper;
    public static final StrafeCombatStrategy strafeCombatStrategy;
    public static final WitherImpactController witherImpactController;
    public static BlockPos targetPos;
    public static BlockPos activeTargetPos;
    public static BlockPos currentTargetPos;
    public static RotationHandle rotationHandle;
    public static IdleLookHandle currentComponent;
    public static BlockPos primaryTargetPos;
    public static boolean active;
    public static Instant lastTriggeredAt;
    public static LivingEntity livingEntity;
    public static final CopyOnWriteArrayList entries;
    public static boolean currentActive;
    public static final Cache lookupCache;
    public static final Cache activeLookupCache;
    public static final Cache currentLookupCache;
    public static final Cache primaryLookupCache;
    public static final Cache secondaryLookupCache;
    public static int counter;
    public static final CooldownTimer cooldownTimer;
    public static final CooldownTimer activeCooldownTimer;
    public static final CooldownTimer currentCooldownTimer;
    public static long lastTimestamp;
    public static Instant activeLastTriggeredAt;
    public static Instant currentLastTriggeredAt;
    public static Instant primaryLastTriggeredAt;
    public static Warp warp;
    public static boolean primaryActive;

    static {
        TEXT_ARRAY = new String[] {
            "Minos Hunter", "Siamese Lynxes", "Stranded Nymph", "Cretan Bull", "Harpy", "Gaia Construct",
            "Minotaur", "Minos Champion", "Sphinx", "Minos Inquisitor", "Manticore", "King Minos"
        };
        weaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(
            combatCategory, 0, "Main Weapon Type", null, new String[] { "Melee", "Bow", "Ability", "Flay", "Wither Impact" }, null, null, 52, null
        );
        secondaryWeaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(
            combatCategory, 0, "Secondary Weapon Type", null, new String[] { "Disabled", "Melee", "Bow", "Ability", "Flay", "Wither Impact" }, null, null, 52, null
        );
        secondaryWeaponMobsDelegate = SettingCategory.invokeWithDefaultsAlt(
            combatCategory, new int[0], "Secondary Weapon Mobs", null, TEXT_ARRAY, CollectionsKt.listOf(new IconSource("diana")),
            (Function0) DianaMacroCallbacks::isDianaMacro, null, 68, null
        );
        kingMinosSecondaryModeDelegate = SettingCategory.invokeWithDefaultsExtra(
            combatCategory, 0, "King Minos Secondary Mode", null, new String[] { "Hit Phase", "Always" },
            (Function0) DianaMacroCallbacks::shouldDianaMacroFast, null, 36, null
        );
        prefireDelegate = SettingCategory.invokeWithDefaultsExtra(
            combatCategory, 0, "Prefire", "After digging a mob burrow, holds the main weapon and looks at the burrow before the mob spawns.",
            new String[] { "Disabled", "Look at Burrow", "Look Above Burrow" }, null, null, 48, null
        );
        notifyOnMobSpawnDelegate = FeatureBase.multiSelectorSettingWithDefaults(
            INSTANCE, new int[0], "Notify on Mob Spawn", null, TEXT_ARRAY, CollectionsKt.listOf(new IconSource("diana")), null, null, 100, null
        );
        loadoutSwapsDelegate = SettingCategory.invokeWithDefaultsAlt(
            setupSwapperCategory, new int[0], "Use Loadout For", "Select which actions should swap loadout instead of wardrobe.",
            new String[] { "Attack", "Restore" }, null, null, null, 112, null
        );
        wardrobeSwapMobsDelegate = SettingCategory.invokeWithDefaultsAlt(
            setupSwapperCategory, new int[0], "Wardrobe Swap Mobs", null, TEXT_ARRAY, CollectionsKt.listOf(new IconSource("diana")),
            (Function0) DianaMacroCallbacks::shouldDianaMacroSafe, null, 68, null
        );
        ITEMS = CollectionsKt.listOf(
            new Warp("Hub", "hub", new BlockPos(0, 77, 0)),
            new Warp("Crypt", "crypt", new BlockPos(-160, 62, -106)),
            new Warp("Castle", "castle", new BlockPos(-250, 130, 45)),
            new Warp("Museum", "museum", new BlockPos(29, 72, 1)),
            new Warp("Wizard", "wizard", new BlockPos(44, 119, 93)),
            new Warp("Stonks", "stonks", new BlockPos(-36, 70, -81)),
            new Warp("Dark Auction", "da", new BlockPos(91, 75, 173)),
            new Warp("Taylor", "taylor", new BlockPos(29, 73, -42))
        );
        int[] warpIndices = CollectionsKt.toIntArray(CollectionsKt.toList(CollectionsKt.getIndices(ITEMS)));
        List<String> warpNames = new ArrayList<>(ITEMS.size());
        for (Warp warpItem : ITEMS) {
            warpNames.add(warpItem.getName());
        }
        unlockedWarpsDelegate = SettingCategory.invokeWithDefaultsAlt(
            warpsCategory, warpIndices, "Warps", "Uses these warps to speed up travelling.", warpNames.toArray(new String[0]), null, null, null, 112, null
        );
        TRACKED_SET = SetsKt.setOf(EntityTypes.ZOMBIE, EntityTypes.CAT, EntityTypes.IRON_GOLEM, EntityTypes.COW, EntityTypes.PLAYER);
        ACTIVE_ITEMS = CollectionsKt.listOf("ARCHAIC_SPADE", "DEIFIC_SPADE", "ANCESTRAL_SPADE");
        macroState = MacroState.START_PREDICTION;
        combatHelper = new MeleeCombatStrategy(null, 1, null);
        activeComponent = new BowWeaponHandler(null, 1, null);
        activeCombatHelper = new StraightLineWeaponHandler(null, 1, null);
        strafeCombatStrategy = new StrafeCombatStrategy(null, 1, null);
        witherImpactController = new WitherImpactController(null, 0, 3, null);
        lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        entries = new CopyOnWriteArrayList();
        lookupCache = Caffeine.newBuilder().expireAfterWrite(2500L, TimeUnit.MILLISECONDS).build();
        activeLookupCache = Caffeine.newBuilder().expireAfterWrite(15L, TimeUnit.SECONDS).build();
        currentLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
        primaryLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build();
        secondaryLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
        activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(3100, DurationUnit.MILLISECONDS));
        currentCooldownTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS), DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
        activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        primaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    }

    public DianaMacroFeature() {
        super("Diana Macro", DianaModule.INSTANCE, null, 0L, 12, null);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public boolean getFollowBurrowChain() {
        return (Boolean) followBurrowChainSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public int getWeaponType() {
        return ((Number) weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    public Number getWeaponSlot() {
        return (Number) weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public int getSecondaryWeaponType() {
        return ((Number) secondaryWeaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
    }

    public Number getSecondaryWeaponSlot() {
        return (Number) secondaryWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public int[] getSecondaryWeaponMobs() {
        return (int[]) secondaryWeaponMobsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public int getKingMinosSecondaryMode() {
        return ((Number) kingMinosSecondaryModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
    }

    public int getPrefire() {
        return ((Number) prefireDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue();
    }

    public boolean getBlackHoleOnMinos() {
        return (Boolean) blackHoleOnMinosSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public boolean getDodgeIronBlocks() {
        return (Boolean) dodgeIronBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public boolean getAotvToAirborneMobs() {
        return (Boolean) aotvToAirborneMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public int[] getNotifyOnMobSpawn() {
        return (int[]) notifyOnMobSpawnDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public int[] getLoadoutSwaps() {
        return (int[]) loadoutSwapsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public Number getAttackWardrobeSlot() {
        return (Number) attackWardrobeSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    public Number getRestoreWardrobeSlot() {
        return (Number) restoreWardrobeSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public boolean getSwapWardrobeDuringFight() {
        return (Boolean) swapWardrobeDuringFightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    public int[] getWardrobeSwapMobs() {
        return (int[]) wardrobeSwapMobsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    public int[] getUnlockedWarps() {
        return (int[]) unlockedWarpsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public void setUnlockedWarps(int[] idxs) {
        unlockedWarpsDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[19], idxs);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List<?> getFeatureSettings() {
        return DIANA_STATS;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggle;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return targetDefault;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    @Override
    public HealingPolicy getActiveRoute() {
        Set<MacroState> utilityStates = SetsKt.setOf(MacroState.PLACING_POWER_ORB, MacroState.PLACING_FLARE, MacroState.PLACING_BLACK_HOLE, MacroState.USING_STUN_ITEMS);
        return !utilityStates.contains(macroState) ? healingSettings.getHealingPolicy() : null;
    }

    @Override
    public boolean isInCriticalAction() {
        return macroState == MacroState.DIG_BURROW;
    }

    @Override
    public boolean shouldReturnBack() {
        return SetsKt.setOf(MacroState.START_PREDICTION, MacroState.WAIT_PREDICTION).contains(macroState);
    }

    @Override
    public boolean isBusy() {
        return DianaLifecycleHelper.checkWardrobeBusy(this);
    }

    @Override
    public boolean onEnable() {
        return DianaLifecycleHelper.checkEnablePreconditions(this);
    }

    @Override
    public void onDisable() {
        this.clearRuntimeState();
        MinosHunterCaptureHandler.INSTANCE.resetHunterCapture();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public void onReturned() {
        HotbarSlotStack.INSTANCE.resetState();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.clearRuntimeState();
        MinosHunterCaptureHandler.INSTANCE.resetHunterCapture();
    }

    @Override
    public void resetTransientState() {
        DianaMacroTasks.resetTransientState(this);
    }

    @Override
    public void clearRuntimeState() {
        DianaLifecycleHelper.clearRuntimeState(this);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        DianaMacroTasks.onStart(this, start);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        DianaLifecycleHelper.resetWorldState();
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        DianaLifecycleHelper.dispatchIncomingPacket(receive.getPacket());
    }

    @Subscribe
    public final void onHypixelMobSpawnEvent(HypixelMobSpawnEvent event) {
        DianaMobSpawnController.onHypixelMobSpawn(this, event);
    }

    @Subscribe(priority = 100)
    public final void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent event) {
        event.cancel();
        this.updateDianaMacroFallback();
        this.resetTransientState();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        DianaMobSpawnController.render3DOverlays(event);
    }

    public final void updateDianaMacro() {
        DianaLifecycleHelper.removeCurrentDugMob(this);
    }

    public final void updateDianaMacroSafe() {
        DianaLifecycleHelper.markCurrentBurrowFinished();
    }

    public final void updateDianaMacroFast() {
        if (macroState == MacroState.DIG_BURROW) {
            this.updateDianaMacroStep();
            cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        }
    }

    public final void updateDianaMacroPass() {
        if (warp != null) {
            this.setUnlockedWarps(CollectionsKt.toIntArray(CollectionsKt.minus(ArraysKt.toList(this.getUnlockedWarps()), ITEMS.indexOf(warp))));
        }
        this.setMacroState(MacroState.WALK_TO_BURROW);
    }

    public final void updateDianaMacroHelper() {
        targetPos = activeTargetPos != null ? activeTargetPos : targetPos;
    }

    public void updateDianaMacroStep() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    public void updateDianaMacroPrimary() {
        if (currentComponent != null) {
            currentComponent.stop();
        }
        currentComponent = null;
    }

    public void updateDianaMacroFallback() {
        DianaLifecycleHelper.restoreSetupIfNeeded(this);
    }

    public void updateDianaMacroDetail() {
        this.resetTransientState();
        SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
    }

    public void updateDianaMacroAlt() {
        DianaBurrowDigController.tickWarping(this);
    }

    public void updateDianaMacroRelaxed() {
        DianaBurrowDigController.tickWaitPrediction(this);
    }

    public void updateDianaMacroFull() {
        DianaBurrowDigController.tickDigBurrow(this);
    }

    public void updateDianaMacroNext() {
        DianaMacroTasks.updateDianaMacroNext(this);
    }

    public void updateDianaMacroInternal() {
        DianaMacroTasks.updateDianaMacroInternal(this);
    }

    public void updateDianaMacroStrict() {
        DianaMacroTasks.updateDianaMacroStrict(this);
    }

    public boolean shouldDianaMacro() {
        return DianaMacroTasks.shouldDianaMacro(this);
    }

    public final boolean shouldDianaMacroNow() {
        return DianaLifecycleHelper.isActionUnlocked();
    }

    public boolean isLivingEntity(LivingEntity entity) {
        return DianaMacroTasks.isLivingEntity(this, entity);
    }

    public boolean canLivingEntity(LivingEntity entity) {
        return DianaLifecycleHelper.isValidDianaEntity(entity);
    }

    public final boolean canBlockPos(BlockPos pos) {
        return DianaLifecycleHelper.isRecentlyDugBurrow(pos);
    }

    public boolean canBlockPosNow(BlockPos pos) {
        return DianaMacroTasks.canBlockPosNow(this, pos);
    }

    public BlockPos collectBlockPos(BlockPos pos) {
        return DianaMacroTasks.collectBlockPos(this, pos);
    }

    public BlockPos resolveBlockPos() {
        return DianaMacroTasks.resolveBlockPos(this);
    }

    public BlockPos resolveBlockPosNow() {
        return DianaMacroTasks.resolveBlockPosNow(this);
    }

    public BlockPos resolveBlockPos(ClientboundLevelParticlesPacket packet) {
        return BlockPos.containing(packet.getX(), packet.getY() - 1.0, packet.getZ());
    }

    public BlockPos resolveBlockPosNow(ClientboundLevelParticlesPacket packet) {
        return DianaBurrowDigController.resolveSmokeBurrowPos(this, packet);
    }

    public BurrowType resolveBurrowType(ClientboundLevelParticlesPacket packet) {
        return DianaBurrowDigController.resolveBurrowType(packet);
    }

    public void handleClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket packet) {
        DianaMacroTasks.handleClientboundLevelParticlesPacket(this, packet);
    }

    public void handleBlockPos(BlockPos pos) {
        DianaBurrowDigController.prefireAtBurrow(this, pos);
    }

    public final void executeDianaMacroNative(BlockPos pos) {
        currentLookupCache.put(pos, Unit.INSTANCE);
        DianaBurrowParticleTracker.INSTANCE.resetBlockPos(pos);
        if (this.getPrefire() != 0) {
            this.handleBlockPos(pos);
        }
    }

    public void handleActionCallback(int slot, int actionIndex, Function0 onSuccess, Function0 onFailure) {
        DianaMobSpawnController.swapSetupSlot(this, slot, actionIndex, onSuccess, onFailure);
    }

    public final void setDianaMacro(float value) {
        mutableState.setValue(value);
    }

    public final float getDianaMacro() {
        State state = mutableState;
        return ((Number) state.getValue()).floatValue();
    }

    public final long getDianaMacroNow() {
        return activeCooldownTimer.getBaseDuration();
    }

    public final CopyOnWriteArrayList getEntries() {
        return entries;
    }

    public final MacroState getMacroState() {
        return macroState;
    }

    public final void setMacroState(MacroState nextState) {
        DianaLifecycleHelper.transitionState(this, nextState);
    }

    public final void setTargetPos(BlockPos pos) {
        targetPos = pos;
    }

    public final String getText() {
        return DianaMacroTasks.getText(this);
    }

    public final String[] getTEXT_ARRAY() {
        return TEXT_ARRAY;
    }

    public final List getItems() {
        return DianaMacroTasks.getItems(this);
    }

    public final List<String> getACTIVE_ITEMS() {
        return ACTIVE_ITEMS;
    }

    public final CooldownTimer getCooldownTimer() {
        return cooldownTimer;
    }

    public final MacroStatsTracker.NamedEntry getBurrowsStat() {
        return burrowsStat;
    }

    public static final void setLivingEntity(LivingEntity entity) {
        livingEntity = entity;
    }

    public record Warp(String name, String command, BlockPos pos) {
        public String getName() {
            return this.name;
        }

        public String getCommand() {
            return this.command;
        }

        public BlockPos getPos() {
            return this.pos;
        }
    }

    public enum BurrowType {
        START,
        MOB,
        TREASURE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum MacroState {
        START_PREDICTION,
        WAIT_PREDICTION,
        WARPING,
        WALK_TO_BURROW,
        DIG_BURROW,
        PLACING_POWER_ORB,
        PLACING_FLARE,
        PLACING_BLACK_HOLE,
        USING_STUN_ITEMS,
        COMBAT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
