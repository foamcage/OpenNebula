package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.NpcDialogueWaiter;
import zip.nebula.client.feature.combat.crimson.reputation.CrimsonReputationStateRunner;
import zip.nebula.client.feature.combat.crimson.reputation.CrimsonReputationTaskLifecycle;
import zip.nebula.client.feature.combat.crimson.reputation.LobbyCooldownTimers;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.CrimsonIsleModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;

public final class CrimsonReputationMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final CrimsonReputationMacroFeature INSTANCE = new CrimsonReputationMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fetchQuests", "getFetchQuests()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "maxFetchCost", "getMaxFetchCost()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "dojoQuests", "getDojoQuests()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "rescueMissions", "getRescueMissions()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fishingQuests", "getFishingQuests()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fishingLoadout", "getFishingLoadout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fishingTimeout", "getFishingTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fightLoadout", "getFightLoadout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fightWeaponSlot", "getFightWeaponSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fightCombatType", "getFightCombatType()I", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "bossQuests", "getBossQuests()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "dailyBosses", "getDailyBosses()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "maxBossWait", "getMaxBossWait()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "npcGifts", "getNpcGifts()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "maxGiftCost", "getMaxGiftCost()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "toyHunt", "getToyHunt()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "toyHuntTimeout", "getToyHuntTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "duels", "getDuels()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "hudAlways", "getHudAlways()Z", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final SettingCategory fishingQuestsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Fishing Quests", null, 2, null
    );
    public static final SettingCategory fightsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Fights", null, 2, null
    );
    public static final SettingCategory npcDailiesCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "NPC Dailies", null, 2, null
    );

    public static final Role role = Role.Alpha;

    public static final KeybindSetting toggleCrimsonReputationMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Crimson Reputation Macro", null,
        (Function1) boolVal -> handleReputationMacro(((Boolean) boolVal).booleanValue()), null, null, 52, null
    );
    public static final ToggleSetting fetchQuestsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Fetch Quests", "Buys the items on the Bazaar and hands them in.", null, null, 24, null
    );
    public static final SliderSetting maxFetchCostSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 500000.0, "Max Fetch Cost",
        "The most coins to spend on the Bazaar for one Fetch quest. A dearer quest is skipped for the day and listed on the HUD.",
        0.0, 1.0E7, -3, null, (Function0) CrimsonReputationMacroFeature::shouldReputationMacroNext, null, 320, null
    );
    public static final ToggleSetting dojoQuestsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Dojo Quests",
        "Takes the quest's test with the Dojo Module's solvers, and walks to the zombies in Force. Control, Swiftness, Stamina and Tenacity end once the quest's rank is reached.",
        null, null, 24, null
    );
    public static final ToggleSetting rescueMissionsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Rescue Missions",
        "Sneaks past the guards of The Bastion to the hostage, on foot. Mages only, tiers D to A, and still being tuned: a quest that doesn't work out is skipped for the day.",
        null, null, 24, null
    );
    public static final ToggleSetting fishingQuestsSetting = SettingCategory.invokeWithDefaults(
        fishingQuestsCategory, true, "Fishing Quests",
        "Catches the quest's trophy fish. Needs a Lava Rod in your hotbar and at least 2 trophy armor pieces on, which keep sea creatures away. The Steaming-Hot Flounder and Sulphur Skitter also need an Aspect of the Void with Etherwarp, and the Golden Fish is left for you.",
        null, null, 24, null
    );
    public static final SliderSetting fishingLoadoutSetting = SettingCategory.invokeWithDefaults(
        fishingQuestsCategory, 0, "Fishing Loadout",
        "The loadout to fish in, swapped to at the fishing spot. It needs at least 2 trophy armor pieces. At 0 it fishes in what you're wearing.",
        0, 27, 0, null, (Function0) CrimsonReputationMacroFeature::shouldReputationMacroActive, null, 320, null
    );
    public static final SliderSetting fishingTimeoutSetting = SettingCategory.invokeWithDefaults(
        fishingQuestsCategory, 20.0, "Fishing Timeout", "How long to fish for one quest before skipping it for the day.",
        5.0, 60.0, 0, DurationUnit.MINUTES, (Function0) CrimsonReputationMacroFeature::shouldReputationMacroInternal, null, 256, null
    );
    public static final SliderSetting fightLoadoutSetting = SettingCategory.invokeWithDefaults(
        fightsCategory, 0, "Fight Loadout",
        "The loadout for duels, the Toy Hunt and mini-bosses. At 0 it fights in what you're wearing.",
        0, 27, 0, null, null, null, 448, null
    );
    public static final SliderSetting fightWeaponSlotSetting = SettingCategory.invokeWithDefaults(
        fightsCategory, 1, "Fight Weapon Slot", "The hotbar slot of the weapon for every fight.", 1, 8, 0, null, null, null, 448, null
    );
    public static final DropdownSetting fightCombatTypeDelegate;
    public static final ToggleSetting bossQuestsSetting = SettingCategory.invokeWithDefaults(
        fightsCategory, true, "Mini-Boss Quests",
        "Fights the quest's mini-boss: Bladesoul, Barbarian Duke X or Mage Outlaw. Ashfang and the Magma Boss are left for you.",
        null, null, 24, null
    );
    public static final ToggleSetting dailyBossesSetting = SettingCategory.invokeWithDefaults(
        fightsCategory, true, "Daily Mini-Bosses",
        "Also fights the mini-bosses it knows once a day for their reputation, after the quests.",
        null, null, 24, null
    );
    public static final SliderSetting maxBossWaitSetting = SettingCategory.invokeWithDefaults(
        fightsCategory, 10.0, "Max Boss Wait",
        "How long to keep coming back for a mini-boss that isn't there before skipping it for the day.",
        1.0, 30.0, 0, DurationUnit.MINUTES, null, null, 384, null
    );
    public static final HealingSettings healingSettings = new HealingSettings(
        fightsCategory, true, (Function0) CrimsonReputationMacroFeature::shouldReputationMacroSafe
    );
    public static final ToggleSetting npcGiftsSetting = SettingCategory.invokeWithDefaults(
        npcDailiesCategory, true, "NPC Gifts",
        "Buys your faction's NPCs what they ask for on the Bazaar: Pomtair and Sirih, or Pablo and Avorius. Suus gets the Toy, from your inventory or the Toy Hunt.",
        null, null, 24, null
    );
    public static final SliderSetting maxGiftCostSetting = SettingCategory.invokeWithDefaults(
        npcDailiesCategory, 100000.0, "Max Gift Cost",
        "The most coins to spend on the Bazaar for one gift. A dearer one is skipped for the day and listed on the HUD.",
        0.0, 5000000.0, -3, null, (Function0) CrimsonReputationMacroFeature::shouldReputationMacroDirect, null, 320, null
    );
    public static final ToggleSetting toyHuntSetting = SettingCategory.invokeWithDefaults(
        npcDailiesCategory, true, "Toy Hunt",
        "Asks Suus which mob ate the Toy and hunts it in your Fight Loadout until one drops, about 1 kill in 10, then hands it in.",
        (Function0) CrimsonReputationMacroFeature::shouldReputationMacroFast, null, 16, null
    );
    public static final SliderSetting toyHuntTimeoutSetting = SettingCategory.invokeWithDefaults(
        npcDailiesCategory, 30.0, "Toy Hunt Timeout", "How long to hunt for one Toy before skipping Suus for the day.",
        5.0, 120.0, 0, DurationUnit.MINUTES, (Function0) CrimsonReputationMacroFeature::shouldReputationMacroFallback, null, 256, null
    );
    public static final ToggleSetting duelsSetting = SettingCategory.invokeWithDefaults(
        npcDailiesCategory, true, "Duels", "Trains Kaus or Rollim once a day, with the Fight Loadout, Weapon Slot and Combat Type.", null, null, 24, null
    );
    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Reputation HUD", "Shows your reputation and today's quests while the macro runs.", null, null, 24, null
    );
    public static final ToggleSetting hudAlwaysSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Always Show HUD", "Also shows the HUD while the macro is off, the whole time you're on the Crimson Isle.",
        (Function0) CrimsonReputationMacroFeature::shouldReputationMacroCached, null, 16, null
    );

    public static final List<HudPanelEntry> FACTION_REPUTATION = CollectionsKt.listOf(
        new HudPanelEntry(
            "Faction Reputation",
            (Function0) CrimsonReputationMacroFeature::shouldReputationMacro,
            (Function0) CrimsonReputationMacroFeature::isReputationMacro,
            CrimsonHudSingletons.INSTANCE.getComposableContent()
        )
    );

    public static final MacroStatsTracker.NamedEntry reputationStat = INSTANCE.getSessionStats().getText("Reputation");
    public static final List<String> ITEMS;
    public static final List<EquipmentSlot> ACTIVE_ITEMS;
    public static final long SESSION_DURATION = DurationKt.toDuration(3, DurationUnit.MINUTES);
    public static final long ACTIVE_SESSION_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.CRIMSON_ISLE);
    public static final NamedSettingOption targetDefault = new IslandRoute(
        "Default", SkyBlockProfileTracker.Stage.CRIMSON_ISLE, CollectionsKt.emptyList()
    );

    public static MacroState macroState = MacroState.SELECT;
    public static final FactionTravelHelper factionTravelHelper = new FactionTravelHelper(INSTANCE.getTravelConfig());
    public static final HashMap<CrimsonMinibossType, LobbyCooldownTimers> cacheMap = new HashMap<>();
    public static CrimsonMinibossType crimsonBoss;
    public static CrimsonMinibossType activeCrimsonBoss;
    public static final HashMap<CrimsonMinibossType, Integer> activeCacheMap = new HashMap<>();
    public static CrimsonQuestTask factionTask;
    public static boolean active;
    public static int counter;
    public static int activeCounter;
    public static Integer count;
    public static final HashMap<String, String> currentCacheMap = new HashMap<>();
    public static List<CrimsonFactionQuest> items = CollectionsKt.emptyList();
    public static final HashMap<String, Integer> primaryCacheMap = new HashMap<>();
    public static boolean currentActive;
    public static String label;
    public static final CooldownTimer cooldownTimer = new CooldownTimer(SESSION_DURATION);
    public static boolean primaryActive;
    public static boolean secondaryActive;
    public static int currentCounter;
    public static final StateLogger factionStatus = new StateLogger(INSTANCE.getMacroName());
    public static int primaryCounter;

    static {
        String[] combatTypes = new String[] { "Melee", "Bow", "Straight Ability", "Flay", "Wither Impact" };
        fightCombatTypeDelegate = SettingCategory.invokeWithDefaultsExtra(
            fightsCategory, 0, "Fight Combat Type",
            "How that weapon is used. Wither Impact teleports to the target and then spams the ground.",
            combatTypes, null, null, 48, null
        );
        ITEMS = CollectionsKt.listOf("\u2620 You were killed by", "\u2620 You died");
        ACTIVE_ITEMS = CollectionsKt.listOf(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    }

    public CrimsonReputationMacroFeature() {
        super("Crimson Reputation Macro", CrimsonIsleModule.INSTANCE, null, 0L, 12, null);
    }

    public boolean isFetchQuestsEnabled() {
        return (Boolean) fetchQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public Number getMaxFetchCostValue() {
        return (Number) maxFetchCostSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public boolean isDojoQuestsEnabled() {
        return (Boolean) dojoQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public boolean isRescueMissionsEnabled() {
        return (Boolean) rescueMissionsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public boolean isFishingQuestsEnabled() {
        return (Boolean) fishingQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public Number getFishingLoadoutValue() {
        return (Number) fishingLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public Number getFishingTimeoutValue() {
        return (Number) fishingTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public Number getFightLoadoutValue() {
        return (Number) fightLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public Number getFightWeaponSlotValue() {
        return (Number) fightWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public int getFightCombatTypeValue() {
        return ((Number) fightCombatTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
    }

    public boolean isBossQuestsEnabled() {
        return (Boolean) bossQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public boolean isDailyBossesEnabled() {
        return (Boolean) dailyBossesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public Number getMaxBossWaitValue() {
        return (Number) maxBossWaitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public boolean isNpcGiftsEnabled() {
        return (Boolean) npcGiftsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public Number getMaxGiftCostValue() {
        return (Number) maxGiftCostSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public boolean isToyHuntEnabled() {
        return (Boolean) toyHuntSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    public Number getToyHuntTimeoutValue() {
        return (Number) toyHuntTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public boolean isDuelsEnabled() {
        return (Boolean) duelsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    private boolean getHudAlways() {
        return (Boolean) hudAlwaysSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public boolean canRunRescueForFaction(CrimsonFaction faction) {
        return this.isRescueMissionsEnabled() && faction == CrimsonFaction.MAGE;
    }

    public boolean isVolcanoErupting() {
        return VolcanoStateTracker.INSTANCE.hasVolcanoStateNow() || secondaryActive;
    }

    public final List<String> getItems() {
        return CrimsonReputationStateRunner.collectSkippedItems(this);
    }

    public final String getText() {
        if (factionTask != null && factionTask.getStatusText() != null) {
            return factionTask.getStatusText();
        }
        CrimsonMinibossType waitingBoss = CollectionsKt.firstOrNull(cacheMap.keySet());
        return waitingBoss != null ? "Waiting to look for " + waitingBoss.getLabel() + " again" : "Choosing what to do";
    }

    public final MacroStatsTracker.NamedEntry getReputationStat() {
        return reputationStat;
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
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public List<HudPanelEntry> getFeatureSettings() {
        return FACTION_REPUTATION;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleCrimsonReputationMacroSetting;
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
        return (factionTask != null && factionTask.requiresWeaponSwap()) ? healingSettings.getHealingPolicy() : null;
    }

    @Override
    public boolean shouldReturnBack() {
        return macroState != MacroState.WORKING || (factionTask != null && factionTask.isCombatActive());
    }

    @Override
    public boolean onEnable() {
        if ((this.isFetchQuestsEnabled() || this.isNpcGiftsEnabled()) && !SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No Booster Cookie, which the Bazaar needs for Fetch quests and NPC gifts.");
            return false;
        }
        this.dropCurrentTask("starting");
        CrimsonReputationTaskLifecycle.resetSessionState();
        activeCounter = FactionQuestTracker.INSTANCE.getCounter();
        count = FactionQuestTracker.INSTANCE.getCount();
        CrimsonReputationStateRunner.logStartupDiagnostics(this);
        return true;
    }

    @Override
    public void onDisable() {
        NebulaChatLogger.logText(this.getMacroName(), "Stopped at " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ", blocked " + currentCacheMap);
        this.dropCurrentTask("stopping");
        StashedKit stashedKit = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
        if (stashedKit != null) {
            Integer backpack = stashedKit.getBackpack();
            String backpackSuffix = backpack != null ? ", the items in backpack " + backpack : "";
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Your Dojo kit is still put away" + backpackSuffix + ". The next start puts it back.");
        }
    }

    @Override
    public void onFullPause() {
        this.dropCurrentTask("paused for " + this.getPauseReason());
    }

    @Override
    public boolean onFailsafeResume() {
        this.dropCurrentTask("travelling back");
        return true;
    }

    @Override
    public boolean onWarp() {
        NebulaChatLogger.logText(this.getMacroName(), "Warped away, now at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        return true;
    }

    @Override
    public boolean onDisconnect() {
        NebulaChatLogger.logText(this.getMacroName(), "Disconnected");
        return true;
    }

    @Override
    public boolean onDeath() {
        NebulaChatLogger.logText(this.getMacroName(), "Died, now at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        return true;
    }

    @Override
    public void onReturned() {
        NebulaChatLogger.logText(this.getMacroName(), "Travelled back, at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
    }

    @Override
    public void onSchedulerBreakStart() {
        this.dropCurrentTask("a scheduler break");
    }

    @Override
    public void onSchedulerBreakEnd() {
        NebulaChatLogger.logText(this.getMacroName(), "The scheduler break is over, at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (!message.isEmpty()) {
            NebulaChatLogger.logText("Faction Chat", message);
        }
        NpcDialogueWaiter.INSTANCE.setText(message);
        for (String prefix : ITEMS) {
            if (message.startsWith(prefix)) {
                CrimsonReputationStateRunner.onPlayerDeathInChat(this);
                break;
            }
        }
        if (Objects.equals(message, "\u2620 You burned to death.") && primaryActive) {
            NebulaChatLogger.logText(this.getMacroName(), "Burned to death fishing in the Blazing Volcano, taking it for an eruption");
            secondaryActive = true;
        }
        if (factionTask != null) {
            factionTask.onChatReceived(message, receive.getMessage());
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        primaryCounter++;
        if (primaryCounter % 40 == 0) {
            CrimsonReputationStateRunner.logPeriodicHeartbeat(this, player);
        }
        CrimsonReputationTaskLifecycle.trackReputationGain(this);
        if (FactionQuestTracker.INSTANCE.getCounter() != activeCounter) {
            CrimsonReputationTaskLifecycle.resetForNewDay(this);
        }
        switch (macroState) {
            case SELECT -> CrimsonReputationStateRunner.selectAndDispatch(this);
            case GOING -> CrimsonReputationTaskLifecycle.tickTravelState(this);
            case WORKING -> CrimsonReputationTaskLifecycle.tickWorkingState(this);
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        if (factionTask != null) {
            factionTask.onBlockChanged(changed);
        }
    }

    public void startQuestTask(CrimsonQuestTask task) {
        CrimsonReputationTaskLifecycle.startQuestTask(this, task);
    }

    public void dropCurrentTask(String reason) {
        CrimsonReputationTaskLifecycle.dropCurrentTask(this, reason);
    }

    public void skipForToday(String key, String reason) {
        CrimsonReputationTaskLifecycle.skipForToday(this, key, reason);
    }

    public void stopWithError(String reason) {
        CrimsonReputationTaskLifecycle.stopWithError(this, reason);
    }

    public void transitionTo(MacroState nextState) {
        CrimsonReputationTaskLifecycle.transitionTo(this, nextState);
    }

    public static final void handleTheTrip(BlockPos pos) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "The trip to " + pos.toShortString() + " ended at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        currentActive = true;
    }

    public static final Unit handleBlockPos(BlockPos pos, String error) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "The trip to " + pos.toShortString() + " failed at " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ": " + error);
        label = error;
        return Unit.INSTANCE;
    }

    public static final Unit handleReputationMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final CharSequence formatCharSequence(LocalPlayer player, int idx) {
        return (idx + 1) + " " + NebulaRuntime.parseTextSecondary(player.getInventory().getItem(idx).getHoverName().getString());
    }

    public static final CharSequence formatCharSequenceAlt(LocalPlayer player, EquipmentSlot slot) {
        return NebulaRuntime.parseTextSecondary(player.getItemBySlot(slot).getHoverName().getString());
    }

    public static final CharSequence formatCharSequence(CrimsonFetchNpc npc) {
        return npc.getLabel() + " " + (CrimsonFactionProgressStore.INSTANCE.getTimestamp(npc) / 1000L) + " s";
    }

    public static final boolean shouldReputationMacro() {
        return INSTANCE.getShowHud();
    }

    public static final boolean shouldReputationMacroSafe() {
        return false;
    }

    public static final boolean shouldReputationMacroDirect() {
        return !INSTANCE.isNpcGiftsEnabled();
    }

    public static final boolean shouldReputationMacroFast() {
        return !INSTANCE.isNpcGiftsEnabled();
    }

    public static final boolean shouldReputationMacroCached() {
        return !INSTANCE.getShowHud();
    }

    public static final boolean shouldReputationMacroActive() {
        return !INSTANCE.isFishingQuestsEnabled();
    }

    public static final boolean shouldReputationMacroNext() {
        return !INSTANCE.isFetchQuestsEnabled();
    }

    public static final boolean shouldReputationMacroFallback() {
        return !INSTANCE.isNpcGiftsEnabled() || !INSTANCE.isToyHuntEnabled();
    }

    public static final boolean shouldReputationMacroInternal() {
        return !INSTANCE.isFishingQuestsEnabled();
    }

    public static final boolean isReputationMacro() {
        boolean hudPassive = INSTANCE.getHudAlways()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE
            && FactionQuestTracker.INSTANCE.getCrimsonFaction() != null;
        return MacroLifecycleManager.INSTANCE.getActiveMacro() == INSTANCE || hudPassive;
    }

    public enum MacroState {
        SELECT,
        GOING,
        WORKING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class CrimsonHudSingletons {
        public static final CrimsonHudSingletons INSTANCE = new CrimsonHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1623125780,
            false,
            (Function2) (composer, number) -> renderCrimsonHud((Composer) composer, ((Number) number).intValue())
        );

        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderCrimsonHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                CrimsonReputationHudOverlay.renderCrimsonReputation(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
