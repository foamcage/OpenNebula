package zip.nebula.client.feature.pelthunter;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.combat.PeltHunterModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class PeltHunterFeature extends SkyblockMacroBase implements FeatureBase {
    public static final PeltHunterFeature INSTANCE = new PeltHunterFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(PeltHunterFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "rangeWeaponsinfo", "getRangeWeaponsinfo()Lkotlin/Unit;", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "weaponType", "getWeaponType()I", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "aimLeadDistance", "getAimLeadDistance()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "etherwarpInfo", "getEtherwarpInfo()Lkotlin/Unit;", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "maxHuntingAttempts", "getMaxHuntingAttempts()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "targetFailureAction", "getTargetFailureAction()I", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "sendFailureNotifications", "getSendFailureNotifications()Z", 0),
        new MutablePropertyReference1Impl(PeltHunterFeature.class, "trapperInteraction", "getTrapperInteraction()I", 0),
        new MutablePropertyReference1Impl(PeltHunterFeature.class, "trapperWarpUnlocked", "getTrapperWarpUnlocked()Z", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "desertWarpUnlocked", "getDesertWarpUnlocked()Z", 0),
        new MutablePropertyReference1Impl(PeltHunterFeature.class, "glowingMushroomCaveWarpUnlocked", "getGlowingMushroomCaveWarpUnlocked()Z", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "swapLobbyOnTimeout", "getSwapLobbyOnTimeout()Z", 0),
        new PropertyReference1Impl(PeltHunterFeature.class, "swapLobbyTimeout", "getSwapLobbyTimeout()Ljava/lang/Number;", 0)
    };
    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND);
    public static final String LABEL = "No Farming Island warp unlocked! Adjust the settings once you unlock it.";
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final SettingCategory warpsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        "Warps",
        null,
        2,
        null
    );
    public static final MacroStatsTracker.NamedEntry killedStat = INSTANCE.getSessionStats().getText("Killed");
    public static final MacroStatsTracker.NamedEntry peltsStat = INSTANCE.getSessionStats().getText("Pelts");
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Stats HUD",
        null,
        null,
        null,
        28,
        null
    );
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Pelt Hunter",
            null,
            PeltHunterFeature::shouldPeltHunterDirect,
            null,
            PeltHunterHudOverlay.COMPOSABLE_CONTENT,
            10,
            null
        )
    );
    public static final KeybindSetting peltHunterMacroKeySetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Pelt Hunter Macro Key",
        null,
        boolVal -> PeltHunterFeature.handlePeltHunter((Boolean) boolVal),
        null,
        null,
        52,
        null
    );
    public static final BannerSetting activeComponent = FeatureBase.decoratorSettingWithDefaults(
        INSTANCE,
        "Use Glacial Scythe",
        "Range weapons such as Frozen or Glacial Scythe is recommended as animals knockback you, making melee weapons less effective.",
        null,
        null,
        PeltHunterFeature::shouldPeltHunterCached,
        null,
        44,
        null
    );
    public static final DropdownSetting weaponTypeDelegate;
    public static final SliderSetting weaponSlotSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        1,
        "Weapon Slot",
        null,
        1,
        8,
        0,
        null,
        null,
        null,
        452,
        null
    );
    public static final SliderSetting aimLeadDistanceSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0.5,
        "Aim Lead Distance",
        null,
        0.0,
        5.0,
        1,
        null,
        PeltHunterFeature::shouldPeltHunterNow,
        null,
        324,
        null
    );
    public static final MacroTravelSettings travelController;
    public static final BannerSetting currentComponent = FeatureBase.decoratorSettingWithDefaults(
        INSTANCE,
        "AOTV with Etherwarp",
        "Etherwarp in Travel Modes is highly recommended so the macro can pathfind to found animals in hard-to-reach areas.",
        null,
        null,
        PeltHunterFeature::shouldPeltHunterFast,
        null,
        44,
        null
    );
    public static final SliderSetting maxHuntingAttemptsSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        7,
        "Max Hunting Attempts",
        "The maximum number of knockbacks before giving up.",
        3,
        15,
        0,
        null,
        null,
        null,
        448,
        null
    );
    public static final DropdownSetting targetFailureActionDelegate;
    public static final ToggleSetting sendFailureNotificationsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Send Failure Notifications",
        null,
        null,
        null,
        28,
        null
    );
    public static final DropdownSetting trapperInteractionDelegate;
    public static final ToggleSetting trapperWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
        warpsCategory,
        true,
        "Trapper Warp Unlocked",
        null,
        null,
        null,
        28,
        null
    );
    public static final ToggleSetting desertWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
        warpsCategory,
        true,
        "Desert Warp Unlocked",
        null,
        null,
        null,
        28,
        null
    );
    public static final ToggleSetting glowingMushroomCaveWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
        warpsCategory,
        false,
        "Glowing Mushroom Cave Warp Unlocked",
        null,
        null,
        null,
        28,
        null
    );
    public static final ToggleSetting swapLobbyOnTimeoutSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Swap Lobby on Timeout",
        "Swaps lobby if the animal isn't killed within the set time. Requires /warp trapper, /warp glowing, or /warp desert unlocked.",
        null,
        null,
        24,
        null
    );
    public static final SliderSetting swapLobbyTimeoutSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        5,
        "Lobby Swap Timeout",
        null,
        1,
        8,
        0,
        DurationUnit.MINUTES,
        PeltHunterFeature::shouldPeltHunterSafe,
        null,
        260,
        null
    );

    public static final BlockPos ANCHOR_POS = new BlockPos(281, 103, -545);
    public static final Vec3 TARGET_POSITION = new Vec3(281.5, 105.62, -542.5);
    public static MacroState macroState = MacroState.IDLE;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
    public static long lastTimestamp;
    public static boolean primaryActive;

    private static final PeltRegionTracker regionTracker = new PeltRegionTracker();
    private static final PeltCombatController combatController = new PeltCombatController();
    private static final PeltStateCoordinator stateCoordinator = new PeltStateCoordinator(
        INSTANCE,
        regionTracker,
        combatController
    );

    static {
        weaponTypeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Weapon Type",
            null,
            new String[]{"Melee", "Bow", "Straight Ability", "Flay"},
            null,
            null,
            52,
            null
        );
        travelController = new MacroTravelSettings(
            INSTANCE,
            SetsKt.setOf(new MacroTravelSettings.Mode[]{MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.ETHERWARP})
        );
        targetFailureActionDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Target Failure Action",
            null,
            new String[]{"Stop Macro", "Swap Lobby"},
            null,
            null,
            52,
            null
        );
        trapperInteractionDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            1,
            "Trapper Interaction",
            null,
            new String[]{"Walk to NPC", "Warp to Trapper", "Call Trapper"},
            null,
            null,
            52,
            null
        );
    }

    public PeltHunterFeature() {
        super("Pelt Hunter", PeltHunterModule.INSTANCE, null, 0L, 12, null);
    }

    public static boolean shouldPeltHunterDirect() {
        return INSTANCE.getShowHud();
    }

    public static boolean shouldPeltHunterCached() {
        int weaponType = INSTANCE.getWeaponType();
        return weaponType >= 1 && weaponType < 3;
    }

    public static boolean shouldPeltHunterNow() {
        return INSTANCE.getWeaponType() != 2;
    }

    public static boolean shouldPeltHunterFast() {
        return INSTANCE.getTravelConfig().isState();
    }

    public static boolean shouldPeltHunterSafe() {
        return !INSTANCE.getSwapLobbyOnTimeout();
    }

    public static Unit handlePeltHunter(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private int getWeaponType() {
        return ((Number) weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private Number getWeaponSlot() {
        return (Number) weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    int getWeaponSlotIndex() {
        return this.getWeaponSlot().intValue() - 1;
    }

    private Number getAimLeadDistance() {
        return (Number) aimLeadDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Number getMaxHuntingAttempts() {
        return (Number) maxHuntingAttemptsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    int getMaxHuntingAttemptsCount() {
        return this.getMaxHuntingAttempts().intValue();
    }

    private int getTargetFailureAction() {
        return ((Number) targetFailureActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
    }

    int getTargetFailureActionMode() {
        return this.getTargetFailureAction();
    }

    private boolean getSendFailureNotifications() {
        return (Boolean) sendFailureNotificationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    boolean shouldSendFailureNotifications() {
        return this.getSendFailureNotifications();
    }

    private int getTrapperInteraction() {
        return ((Number) trapperInteractionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
    }

    int getTrapperInteractionMode() {
        return this.getTrapperInteraction();
    }

    void setTrapperInteractionMode(int mode) {
        trapperInteractionDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[9], Integer.valueOf(mode));
    }

    public final boolean getTrapperWarpUnlocked() {
        return (Boolean) trapperWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final void setTrapperWarpUnlocked(boolean unlocked) {
        trapperWarpUnlockedSetting.setValueDelegate(this, DELEGATED_PROPERTIES[10], Boolean.valueOf(unlocked));
    }

    public final boolean getDesertWarpUnlocked() {
        return (Boolean) desertWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public final boolean getGlowingMushroomCaveWarpUnlocked() {
        return (Boolean) glowingMushroomCaveWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public final void setGlowingMushroomCaveWarpUnlocked(boolean unlocked) {
        glowingMushroomCaveWarpUnlockedSetting.setValueDelegate(this, DELEGATED_PROPERTIES[12], Boolean.valueOf(unlocked));
    }

    private boolean getSwapLobbyOnTimeout() {
        return (Boolean) swapLobbyOnTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    boolean isSwapLobbyOnTimeoutEnabled() {
        return this.getSwapLobbyOnTimeout();
    }

    private Number getSwapLobbyTimeout() {
        return (Number) swapLobbyTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    long getSwapLobbyTimeoutMinutes() {
        return this.getSwapLobbyTimeout().longValue();
    }

    public final MacroStatsTracker.NamedEntry getKilledStat() {
        return killedStat;
    }

    public final MacroStatsTracker.NamedEntry getPeltsStat() {
        return peltsStat;
    }

    public final void setPrimaryActive(boolean active) {
        primaryActive = active;
    }

    public final void setLastTimestamp(long timestamp) {
        lastTimestamp = timestamp;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    @Override
    public String getNoReturnReason() {
        return LABEL;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return peltHunterMacroKeySetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    public WarpRoute getPeltHunter() {
        if (this.getTrapperWarpUnlocked()) {
            return new WarpRoute("Pelt Hunter Return Back", "trapper", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, CollectionsKt.emptyList());
        }
        if (this.getGlowingMushroomCaveWarpUnlocked()) {
            return new WarpRoute("Pelt Hunter Return Back", "glowing", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, CollectionsKt.emptyList());
        }
        if (this.getDesertWarpUnlocked()) {
            return new WarpRoute("Pelt Hunter Return Back", "desert", SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, CollectionsKt.emptyList());
        }
        return null;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getPeltHunter();
    }

    public final String getIdle() {
        return switch (macroState) {
            case IDLE -> "Idle";
            case WARP_TO_DESERT -> "Warping to desert";
            case WARP_TO_GLOWING_MUSHROOM_CAVE -> "Warping to Glowing Mushroom Cave";
            case TRAVEL_TO_TARGET -> "Traveling to target";
            case TRAVEL_TO_LOCATION -> "Traveling to location";
            case ATTACKING -> "Attacking";
            case GOING_BACK -> "Going back";
            case GO_TO_TRAPPER -> "Going to trapper";
            case CALL_TRAPPER -> "Calling trapper";
            case GET_QUEST -> "Getting quest";
        };
    }

    @Override
    public boolean onEnable() {
        this.executePeltHunterNativeSafe();
        HotbarSlotStack.invokeWithDefaults(
            HotbarSlotStack.INSTANCE,
            this.getWeaponSlotIndex(),
            "pelthunter-weapon",
            null,
            4,
            null
        );
        combatController.configureWeaponStrategy(this.getWeaponType(), () -> this.getAimLeadDistance().doubleValue());
        if (!MinecraftAccessor.getPlayer().hasEffect(MobEffects.JUMP_BOOST)) {
            NebulaChatLogger.processTextPrimary(
                this.getMacroName(),
                "You don't have Jump Boost effect! The macro may struggle with reaching some pelts."
            );
        }
        return true;
    }

    @Override
    public void onDisable() {
        this.executePeltHunterNativeSafe();
        HotbarSlotStack.INSTANCE.resetState();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.executePeltHunterNativeSafe();
    }

    @Override
    public void resetTransientState() {
        this.executePeltHunterNativeSafe();
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTransientState();
    }

    @Subscribe(priority = 169)
    public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (primaryActive) {
            warpOutFailsafeEvent.cancel();
        }
    }

    @Subscribe(priority = 200)
    public final void onStart(ClientTickEvent.Start start) {
        stateCoordinator.tickMacro();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        stateCoordinator.handleChatReceive(receive);
    }

    public final void executePeltHunterNativeSafe() {
        regionTracker.resetQuestTracking(macroState == MacroState.TRAVEL_TO_LOCATION);
        combatController.resetCountersAndGoal();
        stateCoordinator.resetQuestAttemptCount();
        lastTimestamp = 0L;
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        PeltEspFeature.INSTANCE.updatePeltEsp();
        if (!isTrapperReturnState(macroState)) {
            macroState = MacroState.GOING_BACK;
        }
    }

    private boolean isTrapperReturnState(MacroState state) {
        return state == MacroState.GO_TO_TRAPPER
            || state == MacroState.GET_QUEST
            || state == MacroState.GOING_BACK
            || state == MacroState.CALL_TRAPPER;
    }

    public enum MacroState {
        IDLE,
        WARP_TO_DESERT,
        WARP_TO_GLOWING_MUSHROOM_CAVE,
        TRAVEL_TO_TARGET,
        TRAVEL_TO_LOCATION,
        ATTACKING,
        GOING_BACK,
        GO_TO_TRAPPER,
        CALL_TRAPPER,
        GET_QUEST;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
