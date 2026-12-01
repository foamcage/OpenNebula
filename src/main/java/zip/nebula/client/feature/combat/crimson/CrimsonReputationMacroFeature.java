package zip.nebula.client.feature.combat.crimson;


import zip.nebula.client.feature.combat.crimson.rescue.FactionRescueTask;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dojo.DojoArenaState;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.CrimsonIsleModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.NpcDialogueWaiter;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.core.SuusToyHuntTask;
import zip.nebula.client.feature.combat.core.TownBoardMenuTask;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.dojo.DojoKitManager;
import zip.nebula.client.feature.dojo.FactionDojoTask;
public final class CrimsonReputationMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final CrimsonReputationMacroFeature INSTANCE = new CrimsonReputationMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final SettingCategory fishingQuestsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Fishing Quests", null, 2, null);

    public static final SettingCategory fightsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Fights", null, 2, null);

    public static final SettingCategory npcDailiesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "NPC Dailies", null, 2, null);

    public static final Role role = Role.Alpha;

    public static final KeybindSetting toggleCrimsonReputationMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Crimson Reputation Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> CrimsonReputationMacroFeature.handleReputationMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final ToggleSetting fetchQuestsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Fetch Quests", "Buys the items on the Bazaar and hands them in.", null, null, 24, null);

    public static final SliderSetting maxFetchCostSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 500000.0, "Max Fetch Cost", "The most coins to spend on the Bazaar for one Fetch quest. A dearer quest is skipped for the day and listed on the HUD.", 0.0, 1.0E7, -3, null, ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroNext), null, 320, null);

    public static final ToggleSetting dojoQuestsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Dojo Quests", "Takes the quest's test with the Dojo Module's solvers, and walks to the zombies in Force. Control, Swiftness, Stamina and Tenacity end once the quest's rank is reached.", null, null, 24, null);

    public static final ToggleSetting rescueMissionsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Rescue Missions", "Sneaks past the guards of The Bastion to the hostage, on foot. Mages only, tiers D to A, and still being tuned: a quest that doesn't work out is skipped for the day.", null, null, 24, null);

    public static final ToggleSetting fishingQuestsSetting = SettingCategory.invokeWithDefaults(fishingQuestsCategory, true, "Fishing Quests", "Catches the quest's trophy fish. Needs a Lava Rod in your hotbar and at least 2 trophy armor pieces on, which keep sea creatures away. The Steaming-Hot Flounder and Sulphur Skitter also need an Aspect of the Void with Etherwarp, and the Golden Fish is left for you.", null, null, 24, null);

    public static final SliderSetting fishingLoadoutSetting = SettingCategory.invokeWithDefaults(fishingQuestsCategory, 0, "Fishing Loadout", "The loadout to fish in, swapped to at the fishing spot. It needs at least 2 trophy armor pieces. At 0 it fishes in what you're wearing.", 0, 27, 0, null, ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroActive), null, 320, null);

    public static final SliderSetting fishingTimeoutSetting = SettingCategory.invokeWithDefaults(fishingQuestsCategory, 20.0, "Fishing Timeout", "How long to fish for one quest before skipping it for the day.", 5.0, 60.0, 0, DurationUnit.MINUTES, ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroInternal), null, 256, null);

    public static final SliderSetting fightLoadoutSetting = SettingCategory.invokeWithDefaults(fightsCategory, 0, "Fight Loadout", "The loadout for duels, the Toy Hunt and mini-bosses. At 0 it fights in what you're wearing.", 0, 27, 0, null, null, null, 448, null);

    public static final SliderSetting fightWeaponSlotSetting = SettingCategory.invokeWithDefaults(fightsCategory, 1, "Fight Weapon Slot", "The hotbar slot of the weapon for every fight.", 1, 8, 0, null, null, null, 448, null);

    public static final DropdownSetting fightCombatTypeDelegate;

    public static final ToggleSetting bossQuestsSetting = SettingCategory.invokeWithDefaults(fightsCategory, true, "Mini-Boss Quests", "Fights the quest's mini-boss: Bladesoul, Barbarian Duke X or Mage Outlaw. Ashfang and the Magma Boss are left for you.", null, null, 24, null);

    public static final ToggleSetting dailyBossesSetting = SettingCategory.invokeWithDefaults(fightsCategory, true, "Daily Mini-Bosses", "Also fights the mini-bosses it knows once a day for their reputation, after the quests.", null, null, 24, null);

    public static final SliderSetting maxBossWaitSetting = SettingCategory.invokeWithDefaults(fightsCategory, 10.0, "Max Boss Wait", "How long to keep coming back for a mini-boss that isn't there before skipping it for the day.", 1.0, 30.0, 0, DurationUnit.MINUTES, null, null, 384, null);

    public static final HealingSettings healingSettings = new HealingSettings(fightsCategory, true, ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroSafe));

    public static final ToggleSetting npcGiftsSetting = SettingCategory.invokeWithDefaults(npcDailiesCategory, true, "NPC Gifts", "Buys your faction's NPCs what they ask for on the Bazaar: Pomtair and Sirih, or Pablo and Avorius. Suus gets the Toy, from your inventory or the Toy Hunt.", null, null, 24, null);

    public static final SliderSetting maxGiftCostSetting = SettingCategory.invokeWithDefaults(npcDailiesCategory, 100000.0, "Max Gift Cost", "The most coins to spend on the Bazaar for one gift. A dearer one is skipped for the day and listed on the HUD.", 0.0, 5000000.0, -3, null, ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroDirect), null, 320, null);

    public static final ToggleSetting toyHuntSetting = SettingCategory.invokeWithDefaults(npcDailiesCategory, true, "Toy Hunt", "Asks Suus which mob ate the Toy and hunts it in your Fight Loadout until one drops, about 1 kill in 10, then hands it in.", ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroFast), null, 16, null);

    public static final SliderSetting toyHuntTimeoutSetting = SettingCategory.invokeWithDefaults(npcDailiesCategory, 30.0, "Toy Hunt Timeout", "How long to hunt for one Toy before skipping Suus for the day.", 5.0, 120.0, 0, DurationUnit.MINUTES, ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroFallback), null, 256, null);

    public static final ToggleSetting duelsSetting = SettingCategory.invokeWithDefaults(npcDailiesCategory, true, "Duels", "Trains Kaus or Rollim once a day, with the Fight Loadout, Weapon Slot and Combat Type.", null, null, 24, null);

    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Reputation HUD", "Shows your reputation and today's quests while the macro runs.", null, null, 24, null);

    public static final ToggleSetting hudAlwaysSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Always Show HUD", "Also shows the HUD while the macro is off, the whole time you're on the Crimson Isle.", ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacroCached), null, 16, null);

    public static final List FACTION_REPUTATION = CollectionsKt.listOf(new HudPanelEntry("Faction Reputation", ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::shouldReputationMacro), ((kotlin.jvm.functions.Function0) CrimsonReputationMacroFeature::isReputationMacro), CrimsonReputationMacroFeature.CrimsonHudSingletons.INSTANCE.getComposableContent()));

    public static final MacroStatsTracker.NamedEntry reputationStat = INSTANCE.getSessionStats().getText("Reputation");

    public static final List ITEMS;

    public static final List ACTIVE_ITEMS;

    public static final long SESSION_DURATION = DurationKt.toDuration(3, DurationUnit.MINUTES);

    public static final long ACTIVE_SESSION_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);

    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.CRIMSON_ISLE);

    public static final NamedSettingOption targetDefault = new IslandRoute("Default", SkyBlockProfileTracker.Stage.CRIMSON_ISLE, CollectionsKt.emptyList());

    public static CrimsonReputationMacroFeature.MacroState macroState = CrimsonReputationMacroFeature.MacroState.SELECT;

    public static final FactionTravelHelper factionTravelHelper = new FactionTravelHelper(INSTANCE.getTravelConfig());

    public static final HashMap cacheMap = new HashMap();

    public static CrimsonMinibossType crimsonBoss;

    public static CrimsonMinibossType activeCrimsonBoss;

    public static final HashMap activeCacheMap = new HashMap();

    public static CrimsonQuestTask factionTask;

    public static boolean active;

    public static int counter;

    public static int activeCounter;

    public static Integer count;

    public static final HashMap currentCacheMap = new HashMap();

    public static List items = CollectionsKt.emptyList();

    public static final HashMap primaryCacheMap = new HashMap();

    public static boolean currentActive;

    public static String label;

    public static final CooldownTimer cooldownTimer = new CooldownTimer(SESSION_DURATION);

    public static boolean primaryActive;

    public static boolean secondaryActive;

    public static int currentCounter;

    public static final StateLogger factionStatus = new StateLogger(INSTANCE.getMacroName());

    public static int primaryCounter;

    private boolean canCrimsonFetchNpc(CrimsonFetchNpc crimsonFetchNpc) {
        if (!crimsonFetchNpc.isEnabled()) {
            String labelPrimary = crimsonFetchNpc.getLabelPrimary();
            if (labelPrimary == null) {
                labelPrimary = "";
            }
            if (SkyBlockMenuHelper.INSTANCE.findCountAlt(labelPrimary) <= 0) {
                return false;
            }
        }
        return true;
    }

    private boolean getBossQuests() {
        return (Boolean) bossQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    private boolean getDailyBosses() {
        return (Boolean) dailyBossesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    private int getFightCombatType() {
        return ((Number) fightCombatTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
    }

    private void updateReputationMacro() {
        boolean flag = false;
        if (FactionQuestTracker.INSTANCE.shouldFactionQuest() && VolcanoStateTracker.INSTANCE.hasVolcanoState()) {
            boolean isActive = FactionQuestTracker.INSTANCE.isActive();
            CrimsonFaction crimsonFaction = FactionQuestTracker.INSTANCE.getCrimsonFaction();
            if (crimsonFaction == null) {
                crimsonFaction = CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum();
                if (crimsonFaction == null) {
                    this.handleTextNow("Your faction isn't known yet. Enable the Reputation widget in /tab.");
                    return;
                }
            }
            CrimsonFaction crimsonFaction2 = crimsonFaction;
            if (CrimsonFactionProgressStore.INSTANCE.getStatePrimary() == null) {
                this.updateReputationMacroSafe();
            }
            List list = this.collectItems(crimsonFaction2);
            CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) FactionQuestTracker.INSTANCE.getCacheMap().get(CrimsonQuestCategory.RESCUE);
            CrimsonFactionQuest crimsonFactionQuest2;
            if (crimsonFactionQuest != null) {
                CrimsonFactionQuest crimsonFactionQuest3 = crimsonFactionQuest;
                crimsonFactionQuest2 = INSTANCE.isCrimsonFaction(crimsonFaction2) && crimsonFactionQuest3.getStage() == FactionQuestStatus.ACTIVE && !currentCacheMap.containsKey(crimsonFactionQuest3.getText()) ? crimsonFactionQuest3 : null;
            } else {
                crimsonFactionQuest2 = null;
            }
            CrimsonFactionQuest crimsonFactionQuest4 = crimsonFactionQuest2;
            if (crimsonFactionQuest4 != null && active && !CrimsonIsleLandmarks.INSTANCE.getENTRIES_BY_KEY().containsKey(crimsonFactionQuest4.getTier())) {
                this.handleSkipping(crimsonFactionQuest4.getText(), crimsonFactionQuest4.getTier() == null ? "The Town Board didn't tell its tier" : "The macro doesn't know where tier " + crimsonFactionQuest4.getTier() + "'s hostage is");
            }
            boolean matched = !active && (!isActive || FactionQuestTracker.INSTANCE.isCurrentActive() || crimsonFactionQuest4 != null && crimsonFactionQuest4.getTier() == null);
            Collection values = FactionQuestTracker.INSTANCE.getCacheMap().values();
            Map map = currentCacheMap;
            boolean fetchQuests = this.getFetchQuests();
            boolean dojoQuests = this.getDojoQuests();
            boolean isCrimsonFaction = this.isCrimsonFaction(crimsonFaction2);
            CrimsonMinibossType crimsonMinibossType;
            if (activeCrimsonBoss != null) {
                CrimsonMinibossType crimsonMinibossType2 = activeCrimsonBoss;
                boolean matched2 = isCrimsonFaction;
                boolean matched3 = dojoQuests;
                boolean matched4 = fetchQuests;
                Map map2 = map;
                Collection collection = values;
                boolean matched5 = matched;
                boolean matched6 = !currentCacheMap.containsKey(crimsonMinibossType2.getLabel());
                matched = matched5;
                values = collection;
                map = map2;
                fetchQuests = matched4;
                dojoQuests = matched3;
                isCrimsonFaction = matched2;
                crimsonMinibossType = matched6 ? crimsonMinibossType2 : null;
            } else {
                crimsonMinibossType = null;
            }
            boolean bossQuests = this.getBossQuests();
            List list2 = this.collectItems();
            Iterable iterable = this.collectTrackedSet();
            Collection set = new HashSet();
            List list3 = list2;
            boolean matched7 = bossQuests;
            CrimsonMinibossType crimsonMinibossType3 = crimsonMinibossType;
            boolean matched8 = isCrimsonFaction;
            boolean matched9 = dojoQuests;
            boolean matched10 = fetchQuests;
            Map map3 = map;
            Collection collection2 = values;
            boolean matched11 = matched;
            for (Object item : iterable) {
                CrimsonMinibossType crimsonMinibossType4 = (CrimsonMinibossType) item;
                set.add(crimsonMinibossType4.getLabel());
            }
            Set set2 = (Set) set;
            boolean fishingQuests = this.getFishingQuests();
            iterable = list;
            boolean matched12 = fishingQuests;
            Set set3 = set2;
            Collection list4 = new ArrayList();
            for (Object item2 : iterable) {
                CrimsonFetchNpc crimsonFetchNpc = (CrimsonFetchNpc) item2;
                if (this.canCrimsonFetchNpc(crimsonFetchNpc)) {
                    list4.add(item2);
                }
            }
            List list5;
            boolean matched13;
            label253: {
                List list6 = (List) list4;
                flag = matched11;
                values = collection2;
                map = map3;
                fetchQuests = matched10;
                dojoQuests = matched9;
                isCrimsonFaction = matched8;
                crimsonMinibossType = crimsonMinibossType3;
                bossQuests = matched7;
                list2 = list3;
                set2 = set3;
                fishingQuests = matched12;
                iterable = list6;
                list5 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         CrimsonFetchNpc cmpCrimsonFetchNpc = (CrimsonFetchNpc)_cmpA1;
         Comparable cmpComparable = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(cmpCrimsonFetchNpc.getBlockPosPrimary()));
         cmpCrimsonFetchNpc = (CrimsonFetchNpc)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2, MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(cmpCrimsonFetchNpc.getBlockPosPrimary()))
         );
      }));
                if (this.getToyHunt()) {
                    iterable = list;
                    list6 = list5;
                    boolean matched14;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched14 = false;
                    } else {
                        label308: {
                            for (Object item3 : iterable) {
                                CrimsonFetchNpc crimsonFetchNpc2 = (CrimsonFetchNpc) item3;
                                if (!INSTANCE.canCrimsonFetchNpc(crimsonFetchNpc2)) {
                                    matched14 = true;
                                    break label308;
                                }
                            }
                            matched14 = false;
                        }
                    }
                    boolean matched15 = matched14;
                    flag = matched11;
                    values = collection2;
                    map = map3;
                    fetchQuests = matched10;
                    dojoQuests = matched9;
                    isCrimsonFaction = matched8;
                    crimsonMinibossType = crimsonMinibossType3;
                    bossQuests = matched7;
                    list2 = list3;
                    set2 = set3;
                    fishingQuests = matched12;
                    list5 = list6;
                    if (matched15) {
                        matched13 = true;
                        break label253;
                    }
                }
                matched13 = false;
            }
            int idx = this.getFishingLoadout().intValue();
            int index = this.getFightLoadout().intValue();
            int index2 = counter;
            boolean matched16 = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(crimsonFaction2.getBlockPos())) <= 16.0;
            boolean matched17 = CrimsonFactionProgressStore.INSTANCE.getStatePrimary() != null;
            boolean matched18 = this.shouldReputationMacroNow();
            boolean matched19 = matched17;
            boolean matched20 = matched16;
            int index3 = index2;
            int index4 = index;
            int index5 = idx;
            boolean matched21 = matched13;
            List list7 = list5;
            boolean matched22 = fishingQuests;
            Set set4 = set2;
            List list8 = list2;
            boolean matched23 = bossQuests;
            CrimsonMinibossType crimsonMinibossType5 = crimsonMinibossType;
            boolean matched24 = isCrimsonFaction;
            boolean matched25 = dojoQuests;
            boolean matched26 = fetchQuests;
            Map map4 = map;
            Collection collection3 = values;
            boolean matched27 = flag;
            CrimsonQuestDispatcher.Input input = new CrimsonQuestDispatcher.Input(matched27, collection3, map4, matched26, matched25, matched24, crimsonMinibossType5, matched23, list8, set4, matched22, list7, matched21, index5, index4, index3, matched20, matched19, matched18);
            CrimsonQuestPlanner crimsonQuestPlanner = CrimsonQuestDispatcher.INSTANCE.resolveCrimsonQuestPlanner(input);
            StateLogger stateLogger = factionStatus;
            dojoQuests = active;
            crimsonMinibossType = activeCrimsonBoss;
            Set keys = cacheMap.keySet();
            int index6 = currentCounter;
            HashMap map5 = primaryCacheMap;
            HashMap map6 = activeCacheMap;
            Set set5 = keys;
            CrimsonMinibossType crimsonMinibossType6 = crimsonMinibossType;
            boolean matched28 = dojoQuests;
            stateLogger.log("Plan " + crimsonQuestPlanner + " from " + input + ", tab lists the quests " + isActive + ", board read " + matched28 + ", due NPCs " + list + ", retry boss " + crimsonMinibossType6 + ", away bosses " + set5 + ", boss deaths " + map6 + ", claim tries " + map5 + ", volcano swaps " + index6);
            if (Objects.equals(crimsonQuestPlanner, CrimsonQuestPlanner.ReadBoard.INSTANCE)) {
                NebulaChatLogger.logText(this.getMacroName(), "Reading the quests from the Town Board, tab " + (isActive ? "has a quest it can't tell" : "doesn't list them"));
                if (!isActive) {
                    FactionQuestTracker.INSTANCE.updateFactionQuestsNow();
                }
                this.handleFactionTask(new CrimsonReputationMacroFeature.FactionTownBoardStep(crimsonFaction2, true));
            } else if (crimsonQuestPlanner instanceof CrimsonQuestPlanner.Fetch) {
                this.handleFactionTask(new CrimsonReputationMacroFeature.FactionFetchTask(((CrimsonQuestPlanner.Fetch) crimsonQuestPlanner).getQuest(), this.getMaxFetchCost().doubleValue()));
            } else if (Objects.equals(crimsonQuestPlanner, CrimsonQuestPlanner.Claim.INSTANCE)) {
                Iterable values2 = FactionQuestTracker.INSTANCE.getCacheMap().values();
                Collection list9 = new ArrayList();
                for (Object item4 : values2) {
                    CrimsonFactionQuest crimsonFactionQuest5 = (CrimsonFactionQuest) item4;
                    if (crimsonFactionQuest5.getStage().isEnabled() && !currentCacheMap.containsKey(crimsonFactionQuest5.getText())) {
                        list9.add(item4);
                    }
                }
                items = (List) list9;
                NebulaChatLogger.logText(this.getMacroName(), "Claiming " + items);
                this.handleFactionTask(new CrimsonReputationMacroFeature.FactionTownBoardStep(crimsonFaction2, false));
            } else if (crimsonQuestPlanner instanceof CrimsonQuestPlanner.Visit) {
                this.handleFactionTask(((CrimsonQuestPlanner.Visit) crimsonQuestPlanner).getNpc().isEnabledPrimary() ? new FactionDuelTask(((CrimsonQuestPlanner.Visit) crimsonQuestPlanner).getNpc(), this.resolveCombatNavigator(), this.getFightWeaponSlot().intValue() - 1) : new FactionNpcVisitTask(((CrimsonQuestPlanner.Visit) crimsonQuestPlanner).getNpc(), this.getMaxGiftCost().doubleValue()));
            } else if (Objects.equals(crimsonQuestPlanner, CrimsonQuestPlanner.Hunt.INSTANCE)) {
                this.handleFactionTask(new SuusToyHuntTask(this.resolveCombatNavigator(), this.getFightWeaponSlot().intValue() - 1, factionTravelHelper, DurationKt.toDuration(this.getToyHuntTimeout().intValue(), DurationUnit.MINUTES), null));
            } else if (crimsonQuestPlanner instanceof CrimsonQuestPlanner.Dojo) {
                this.handleFactionTask(new FactionDojoTask(((CrimsonQuestPlanner.Dojo) crimsonQuestPlanner).getQuest(), ((CrimsonQuestPlanner.Dojo) crimsonQuestPlanner).getTest()));
            } else if (crimsonQuestPlanner instanceof CrimsonQuestPlanner.Rescue) {
                this.handleFactionTask(new FactionRescueTask(((CrimsonQuestPlanner.Rescue) crimsonQuestPlanner).getQuest(), ((CrimsonQuestPlanner.Rescue) crimsonQuestPlanner).getTier(), factionTravelHelper));
            } else if (Objects.equals(crimsonQuestPlanner, CrimsonQuestPlanner.RestoreKit.INSTANCE)) {
                this.handleFactionTask(new CrimsonReputationMacroFeature.DojoKitRestoreTask());
            } else if (crimsonQuestPlanner instanceof CrimsonQuestPlanner.Boss) {
                this.handleFactionTask(new FactionBossTask(((CrimsonQuestPlanner.Boss) crimsonQuestPlanner).getBoss(), this.resolveCombatNavigator(), this.getFightWeaponSlot().intValue() - 1));
            } else if (crimsonQuestPlanner instanceof CrimsonQuestPlanner.WearLoadout) {
                this.handleFactionTask(new CrimsonReputationMacroFeature.FactionLoadoutSwapStep(((CrimsonQuestPlanner.WearLoadout) crimsonQuestPlanner).getLoadout(), ((CrimsonQuestPlanner.WearLoadout) crimsonQuestPlanner).getSpot(), ((CrimsonQuestPlanner.WearLoadout) crimsonQuestPlanner).getBlocks()));
            } else if (crimsonQuestPlanner instanceof CrimsonQuestPlanner.Fish) {
                this.handleFactionTask(new FactionTrophyFishTask(((CrimsonQuestPlanner.Fish) crimsonQuestPlanner).getQuest(), ((CrimsonQuestPlanner.Fish) crimsonQuestPlanner).getFish(), DurationKt.toDuration(this.getFishingTimeout().intValue(), DurationUnit.MINUTES), null));
            } else if (Objects.equals(crimsonQuestPlanner, CrimsonQuestPlanner.SwapLobby.INSTANCE)) {
                this.updateTheVolcano();
            } else if (!Objects.equals(crimsonQuestPlanner, CrimsonQuestPlanner.Wait.INSTANCE)) {
                if (!Objects.equals(crimsonQuestPlanner, CrimsonQuestPlanner.Done.INSTANCE)) {
                    throw new NoWhenBranchMatchedException();
                }
                this.updateReputationMacroFallback();
            }
        } else {
            factionStatus.log("Waiting for tab: the quests settled " + FactionQuestTracker.INSTANCE.shouldFactionQuest() + ", the volcano settled " + VolcanoStateTracker.INSTANCE.hasVolcanoState());
        }
    }

    private boolean isCrimsonFaction(CrimsonFaction crimsonFaction) {
        return this.getRescueMissions() && crimsonFaction == CrimsonFaction.MAGE;
    }

    private boolean getFetchQuests() {
        return (Boolean) fetchQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final List getItems() {
        Collection values = FactionQuestTracker.INSTANCE.getCacheMap().values();
        Map map = currentCacheMap;
        CrimsonFaction crimsonFaction = FactionQuestTracker.INSTANCE.getCrimsonFaction();
        if (crimsonFaction == null) {
            crimsonFaction = CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum();
        }
        Collection collection = CrimsonQuestDispatcher.INSTANCE.collectItems(values, map, this.isCrimsonFaction(crimsonFaction));
        CrimsonFaction crimsonFaction2 = FactionQuestTracker.INSTANCE.getCrimsonFaction();
        if (crimsonFaction2 == null) {
            crimsonFaction2 = CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum();
        }
        Iterable iterable = this.collectItems(crimsonFaction2);
        Collection collection2 = collection;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            CrimsonFetchNpc crimsonFetchNpc = (CrimsonFetchNpc) item;
            if (!this.canCrimsonFetchNpc(crimsonFetchNpc)) {
                list.add(item);
            }
        }
        iterable = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item2 : iterable) {
            CrimsonFetchNpc crimsonFetchNpc2 = (CrimsonFetchNpc) item2;
            list.add(crimsonFetchNpc2.getLabel() + " (no " + crimsonFetchNpc2.getLabelPrimary() + " yet)");
        }
        return CollectionsKt.plus(collection2, (List) list);
    }

    public static final void handleTheTrip(BlockPos pos) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "The trip to " + pos.toShortString() + " ended at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        currentActive = true;
    }

    @Override
    public void onFullPause() {
        this.handleText("paused for " + this.getPauseReason());
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (str.length() > 0) {
            NebulaChatLogger.logText("Faction Chat", str);
        }
        NpcDialogueWaiter.INSTANCE.setText(str);
        Iterable iterable = ITEMS;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                String text = (String) obj;
                if (str.startsWith(text)) {
                    flag = true;
                    break;
                }
            }
        }
        if (flag) {
            this.updateReputationMacroInternal();
        }
        if (Objects.equals(str, "\u2620 You burned to death.") && primaryActive) {
            NebulaChatLogger.logText(this.getMacroName(), "Burned to death fishing in the Blazing Volcano, taking it for an eruption");
            secondaryActive = true;
        }
        if (factionTask != null) {
            factionTask.onChatReceived(str, receive.getMessage());
        }
    }

    @Override
    public boolean onFailsafeResume() {
        this.handleText("travelling back");
        return true;
    }

    private void updateReputationMacroNow() {
        if (factionTask == null) {
            this.handleMacroState(CrimsonReputationMacroFeature.MacroState.SELECT);
        } else {
            CrimsonQuestTask crimsonQuestTask = factionTask;
            if (this.canFactionTask(crimsonQuestTask) && this.shouldReputationMacroNow()) {
                NebulaChatLogger.logText(this.getMacroName(), "The volcano erupts while fishing: tab says " + VolcanoStateTracker.INSTANCE.getLabel() + ", burned " + secondaryActive);
                this.updateTheVolcano();
            } else {
                TaskStepResult taskStepResult = crimsonQuestTask.tickQuest();
                if (!Objects.equals(taskStepResult, TaskStepResult.Running.INSTANCE)) {
                    if (Objects.equals(taskStepResult, TaskStepResult.Done.INSTANCE)) {
                        this.handleFactionTaskNow(crimsonQuestTask);
                    } else {
                        if (!(taskStepResult instanceof TaskStepResult.Failed)) {
                            throw new NoWhenBranchMatchedException();
                        }
                        this.handleFactionTask(crimsonQuestTask, ((TaskStepResult.Failed) taskStepResult).getReason());
                    }
                }
            }
        }
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    public static final CharSequence formatCharSequence(LocalPlayer player, int idx) {
        return idx + 1 + " " + NebulaRuntime.parseTextSecondary(player.getInventory().getItem(idx).getHoverName().getString());
    }

    @Override
    public boolean onWarp() {
        NebulaChatLogger.logText(this.getMacroName(), "Warped away, now at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        return true;
    }

    private void updateReputationMacroSafe() {
        CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) FactionQuestTracker.INSTANCE.getCacheMap().get(CrimsonQuestCategory.FISHING);
        if (crimsonFactionQuest != null) {
            CrimsonFactionQuest crimsonFactionQuest2 = crimsonFactionQuest;
            if (this.getFishingQuests() && crimsonFactionQuest2.getStage() == FactionQuestStatus.ACTIVE && !currentCacheMap.containsKey(crimsonFactionQuest2.getText())) {
                TrophyFishType trophyFishType = TrophyFishType.Companion.saveData(crimsonFactionQuest2.getName());
                if ((trophyFishType != null ? trophyFishType.getContext() : null) != null && TrophyFisherTask.INSTANCE.getTrophyFisher() == null) {
                    this.handleSkipping(crimsonFactionQuest2.getText(), "No Lava Rod in your hotbar");
                }
            }
        }
    }

    public static final boolean shouldReputationMacro() {
        return INSTANCE.getShowHud();
    }

    private Number getFightLoadout() {
        return (Number) fightLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private boolean shouldReputationMacroNow() {
        return VolcanoStateTracker.INSTANCE.hasVolcanoStateNow() || secondaryActive;
    }


    public static final boolean shouldReputationMacroSafe() {
        return false;
    }

    public final String getText() {
        if (factionTask != null) {
            String statusText = factionTask.getStatusText();
            if (statusText != null) {
                return statusText;
            }
        }
        CrimsonMinibossType crimsonMinibossType = (CrimsonMinibossType) CollectionsKt.firstOrNull(cacheMap.keySet());
        String str;
        if (crimsonMinibossType != null) {
            CrimsonMinibossType crimsonMinibossType2 = crimsonMinibossType;
            str = "Waiting to look for " + crimsonMinibossType2.getLabel() + " again";
        } else {
            str = "Choosing what to do";
        }
        return str;
    }


    @Override
    public void onDisable() {
        NebulaChatLogger.logText(this.getMacroName(), "Stopped at " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ", blocked " + currentCacheMap);
        this.handleText("stopping");
        StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
        if (statePrimary != null) {
            StashedKit stashedKit = statePrimary;
            String macroName2 = INSTANCE.getMacroName();
            Integer backpack = stashedKit.getBackpack();
            String str;
            if (backpack != null) {
                int idx = backpack.intValue();
                String text = macroName2;
                str = ", the items in backpack " + idx;
                macroName2 = text;
            } else {
                str = null;
            }
            if (str == null) {
                str = "";
            }
            NebulaChatLogger.processTextPrimary(macroName2, "Your Dojo kit is still put away" + str + ". The next start puts it back.");
        }
    }

    private boolean getDojoQuests() {
        return (Boolean) dojoQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }



    private boolean getNpcGifts() {
        return (Boolean) npcGiftsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    public static final boolean shouldReputationMacroDirect() {
        return !INSTANCE.getNpcGifts();
    }

    private void handleCrimsonMinibossType(CrimsonMinibossType crimsonMinibossType) {
        Map map = cacheMap;
        Object obj = map.get(crimsonMinibossType);
        Object item;
        if (obj == null) {
            CrimsonReputationMacroFeature.LobbyCooldownTimers lobbyCooldownTimers = new CrimsonReputationMacroFeature.LobbyCooldownTimers(ACTIVE_SESSION_DURATION, DurationKt.toDuration(INSTANCE.getMaxBossWait().intValue(), DurationUnit.MINUTES), null);
            lobbyCooldownTimers.getActiveCooldownTimer().reset();
            map.put(crimsonMinibossType, lobbyCooldownTimers);
            item = lobbyCooldownTimers;
        } else {
            item = obj;
        }
        CrimsonReputationMacroFeature.LobbyCooldownTimers lobbyCooldownTimers2 = (CrimsonReputationMacroFeature.LobbyCooldownTimers) item;
        if (CooldownTimer.hasElapsedWithDefaults(lobbyCooldownTimers2.getActiveCooldownTimer(), false, 1, null)) {
            cacheMap.remove(crimsonMinibossType);
            this.handleSkipping(crimsonMinibossType.getLabel(), "It wasn't there for " + this.getMaxBossWait().intValue() + " minutes");
        } else {
            lobbyCooldownTimers2.getCooldownTimer().reset();
            item = this.getMacroName();
            String label2 = crimsonMinibossType.getLabel();
            String str = KotlinStdlib.durationToString(ACTIVE_SESSION_DURATION);
            String text = KotlinStdlib.durationToString(lobbyCooldownTimers2.getActiveCooldownTimer().getElapsedDuration());
            int idx = this.getMaxBossWait().intValue();
            String text2 = text;
            String text3 = str;
            NebulaChatLogger.logText((String) item, label2 + " is away, looking again in " + text3 + ", away for " + text2 + " of " + idx + " minutes");
        }
    }

    public static final boolean shouldReputationMacroFast() {
        return !INSTANCE.getNpcGifts();
    }

    public static final Unit handleBlockPos(BlockPos pos, String str) {
        String macroName2 = INSTANCE.getMacroName();
        String text = pos.toShortString();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        String text2 = text;
        NebulaChatLogger.logText(macroName2, "The trip to " + text2 + " failed at " + noPlayer + ": " + str);
        label = str;
        return Unit.INSTANCE;
    }

    public static final boolean isReputationMacro() {
        return MacroLifecycleManager.INSTANCE.getActiveMacro() == INSTANCE || INSTANCE.getHudAlways() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE && FactionQuestTracker.INSTANCE.getCrimsonFaction() != null;
    }

    private void updateReputationMacroDirect() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        String macroName2 = this.getMacroName();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        CrimsonFaction crimsonFaction = FactionQuestTracker.INSTANCE.getCrimsonFaction();
        CrimsonFaction barbarianEnum = CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum();
        Integer count2 = FactionQuestTracker.INSTANCE.getCount();
        int idx = activeCounter;
        boolean isActive = FactionQuestTracker.INSTANCE.isActive();
        boolean isCurrentActive = FactionQuestTracker.INSTANCE.isCurrentActive();
        String label2 = VolcanoStateTracker.INSTANCE.getLabel();
        boolean flag = isCurrentActive;
        boolean matched = isActive;
        int index = idx;
        Integer intVal = count2;
        CrimsonFaction crimsonFaction2 = barbarianEnum;
        CrimsonFaction crimsonFaction3 = crimsonFaction;
        String str = noPlayer;
        NebulaChatLogger.logText(macroName2, "Started at " + str + ": faction " + crimsonFaction3 + " (saved " + crimsonFaction2 + "), reputation " + intVal + ", day " + index + ", tab lists the quests " + matched + " (unknown one " + flag + "), volcano " + label2);
        NebulaChatLogger.logText(this.getMacroName(), "Quests: " + FactionQuestTracker.INSTANCE.getCacheMap().values());
        macroName2 = this.getMacroName();
        boolean fetchQuests = this.getFetchQuests();
        Number maxFetchCost = this.getMaxFetchCost();
        boolean dojoQuests = this.getDojoQuests();
        boolean rescueMissions = this.getRescueMissions();
        boolean fishingQuests = this.getFishingQuests();
        Number fishingLoadout = this.getFishingLoadout();
        Number fishingTimeout = this.getFishingTimeout();
        Number fightLoadout = this.getFightLoadout();
        Number fightWeaponSlot = this.getFightWeaponSlot();
        int fightCombatType = this.getFightCombatType();
        boolean bossQuests = this.getBossQuests();
        boolean dailyBosses = this.getDailyBosses();
        Number maxBossWait = this.getMaxBossWait();
        boolean npcGifts = this.getNpcGifts();
        Number maxGiftCost = this.getMaxGiftCost();
        boolean toyHunt = this.getToyHunt();
        boolean duels = this.getDuels();
        Number toyHuntTimeout = this.getToyHuntTimeout();
        boolean matched2 = toyHunt;
        Number number2 = maxGiftCost;
        boolean matched3 = npcGifts;
        Number number3 = maxBossWait;
        boolean matched4 = dailyBosses;
        boolean matched5 = bossQuests;
        int index2 = fightCombatType;
        Number number4 = fightWeaponSlot;
        Number number5 = fightLoadout;
        Number number6 = fishingTimeout;
        Number number7 = fishingLoadout;
        boolean matched6 = fishingQuests;
        boolean matched7 = rescueMissions;
        boolean matched8 = dojoQuests;
        Number number8 = maxFetchCost;
        boolean matched9 = fetchQuests;
        NebulaChatLogger.logText(macroName2, "Settings: fetch " + matched9 + " (max " + number8 + "), dojo " + matched8 + ", rescue " + matched7 + ", fishing " + matched6 + " (loadout " + number7 + ", timeout " + number6 + "), fight loadout " + number5 + ", weapon slot " + number4 + ", combat type " + index2 + ", boss quests " + matched5 + ", daily bosses " + matched4 + " (max wait " + number3 + "), gifts " + matched3 + " (max " + number2 + "), toy hunt " + matched2 + " (timeout " + toyHuntTimeout + "), duels " + duels);
        macroName2 = this.getMacroName();
        StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
        String text = CrimsonFactionProgressStore.INSTANCE.getText();
        String formatted = KotlinStdlib.joinToString(CrimsonFetchNpc.getEntries(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) crimsonFetchNpc -> CrimsonReputationMacroFeature.formatCharSequence((CrimsonFetchNpc) crimsonFetchNpc)), 31);
        Iterable entries = CrimsonMinibossType.getEntries();
        String text2 = formatted;
        String text3 = text;
        StashedKit stashedKit = statePrimary;
        String text4 = macroName2;
        Collection list = new ArrayList();
        for (Object item : entries) {
            CrimsonMinibossType crimsonMinibossType = (CrimsonMinibossType) item;
            if (FactionQuestTracker.INSTANCE.hasCrimsonMinibossType(crimsonMinibossType)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        entries = list2;
        Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item2 : entries) {
            CrimsonMinibossType crimsonMinibossType2 = (CrimsonMinibossType) item2;
            list3.add(crimsonMinibossType2.getLabel());
        }
        list2 = (List) list3;
        NebulaChatLogger.logText(text4, "Saved: kit " + stashedKit + ", toy mob " + text3 + ", NPC waits " + text2 + ", bosses paid today " + list2);
        NebulaChatLogger.logText(this.getMacroName(), "Hotbar: " + KotlinStdlib.joinToString(new IntRange(0, 8), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> CrimsonReputationMacroFeature.formatCharSequence(player, ((java.lang.Number) number).intValue())), 31));
        NebulaChatLogger.logText(this.getMacroName(), "Armor: " + KotlinStdlib.joinToString(ACTIVE_ITEMS, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) equipmentSlot -> CrimsonReputationMacroFeature.formatCharSequenceAlt(player, (EquipmentSlot) equipmentSlot)), 31));
    }

    private boolean canFactionTask(CrimsonQuestTask crimsonQuestTask) {
        if (crimsonQuestTask instanceof FactionTrophyFishTask) {
            TrophyFishType trophyFishType = (crimsonQuestTask instanceof FactionTrophyFishTask ? (FactionTrophyFishTask) crimsonQuestTask : null).getTrophyFishType();
            if (trophyFishType != null) {
                return trophyFishType.isEnabled();
            }
        }
        return false;
    }

    private void updateReputationMacroFast() {
        Object obj = null;
        Integer count2 = FactionQuestTracker.INSTANCE.getCount();
        if (count2 != null) {
            int idx = count2;
            if (count != null) {
                int index = count.intValue();
                if (idx != index) {
                    String str;
                    label38: {
                        obj = INSTANCE.getMacroName();
                        if (factionTask != null) {
                            str = factionTask.getStatusText();
                            if (str != null) {
                                break label38;
                            }
                        }
                        str = "no objective";
                    }
                    CrimsonReputationMacroFeature.MacroState macroState2 = macroState;
                    String text = str;
                    NebulaChatLogger.logText(((java.lang.String)(obj)), "Reputation " + index + " -> " + idx + ", " + text + " in " + macroState2);
                }
            }
            if (count != null) {
                int index2 = count.intValue();
                if (idx > index2) {
                    reputationStat.applyDistance((double) (idx - index2));
                }
            }
            count = idx;
        }
    }

    private List collectItems(CrimsonFaction crimsonFaction) {
        Iterable entries = CrimsonFetchNpc.getEntries();
        Collection list = new ArrayList();
        for (Object item : entries) {
            CrimsonFetchNpc crimsonFetchNpc = (CrimsonFetchNpc) item;
            if (crimsonFetchNpc.getCrimsonFaction() == crimsonFaction && !currentCacheMap.containsKey(crimsonFetchNpc.getLabel()) && (crimsonFetchNpc.isEnabledPrimary() ? INSTANCE.getDuels() : INSTANCE.getNpcGifts()) && CrimsonFactionProgressStore.INSTANCE.isAVORIUSEnum(crimsonFetchNpc)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    private Number getMaxGiftCost() {
        return (Number) maxGiftCostSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    private void updateReputationMacroCached() {
        if (factionTask == null) {
            this.handleMacroState(CrimsonReputationMacroFeature.MacroState.SELECT);
        } else {
            CrimsonQuestTask crimsonQuestTask = factionTask;
            factionTravelHelper.updateFactionTravelNow();
            String label2 = factionTravelHelper.getLabel();
            if (label2 != null) {
                INSTANCE.handleTextNow("Couldn't get out of the Blazing Volcano's crater: " + label2);
            } else {
                label2 = label;
                if (label2 != null) {
                    INSTANCE.handleFactionTask(crimsonQuestTask, "Couldn't walk there: " + label2);
                } else if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
                    this.handleFactionTask(crimsonQuestTask, "The walk took too long");
                } else {
                    if (currentActive && MinecraftAccessor.getPlayer().onGround()) {
                        this.handleBeginning(crimsonQuestTask);
                    }
                }
            }
        }
    }

    @Override
    public void onSchedulerBreakEnd() {
        NebulaChatLogger.logText(this.getMacroName(), "The scheduler break is over, at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
    }

    private CombatStrategy resolveCombatNavigator() {
        return switch(this.getFightCombatType()) {
            case 1 ->
                (CombatStrategy) (new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)));
            case 2 ->
                (CombatStrategy) (new StraightLineWeaponHandler(new StraightLineWeaponHandler.StraightLineWeaponSettings(0.0, 0.0, false, false, null, false, 0.0, null, false, 511, null)));
            case 3 ->
                (CombatStrategy) (new StrafeCombatStrategy(null, 1, null));
            case 4 ->
                (CombatStrategy) (new WitherImpactController(null, 0, 3, null));
            default ->
                (CombatStrategy) (new MeleeCombatStrategy(null, 1, null));
        };
    }

    private boolean computeBlockPos(BlockPos pos) {
        return MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(pos)) <= 0.8;
    }

    @Override
    public boolean shouldReturnBack() {
        return macroState != CrimsonReputationMacroFeature.MacroState.WORKING || ((factionTask != null) && (factionTask.isCombatActive()));
    }

    public static final Unit handleReputationMacro(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Override
    public boolean onDisconnect() {
        NebulaChatLogger.logText(this.getMacroName(), "Disconnected");
        return true;
    }

    @Override
    public void onReturned() {
        NebulaChatLogger.logText(this.getMacroName(), "Travelled back, at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleCrimsonReputationMacroSetting;
    }

    @Override
    public boolean onEnable() {
        if ((this.getFetchQuests() || this.getNpcGifts()) && !SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No Booster Cookie, which the Bazaar needs for Fetch quests and NPC gifts.");
            return false;
        } else {
            this.handleText("starting");
            active = false;
            counter = 0;
            currentCacheMap.clear();
            primaryCacheMap.clear();
            cacheMap.clear();
            crimsonBoss = null;
            activeCrimsonBoss = null;
            activeCacheMap.clear();
            this.updateReputationMacroNext();
            activeCounter = FactionQuestTracker.INSTANCE.getCounter();
            count = FactionQuestTracker.INSTANCE.getCount();
            this.updateReputationMacroDirect();
            return true;
        }
    }

    private Number getFishingLoadout() {
        return (Number) fishingLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private Number getFightWeaponSlot() {
        return (Number) fightWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private void handleText(String str) {
        String text;
        String text2;
        label27: {
            text = this.getMacroName();
            if (factionTask != null) {
                text2 = factionTask.getStatusText();
                if (text2 != null) {
                    break label27;
                }
            }
            text2 = "no objective";
        }
        CrimsonReputationMacroFeature.MacroState macroState2 = macroState;
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        CrimsonReputationMacroFeature.MacroState macroState3 = macroState2;
        String text3 = text2;
        NebulaChatLogger.logText(text, "Dropping " + text3 + " in " + macroState3 + " (" + str + ") at " + noPlayer);
        factionStatus.reset();
        if (factionTask != null) {
            factionTask.cleanup();
        }
        factionTask = null;
        factionTravelHelper.updateFactionTravel();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        this.handleMacroState(CrimsonReputationMacroFeature.MacroState.SELECT);
    }

    private void updateReputationMacroActive() {
        for (CrimsonFactionQuest crimsonFactionQuest : ((Iterable<CrimsonFactionQuest>)(items))) {
            CrimsonFactionQuest crimsonFactionQuest2 = (CrimsonFactionQuest) FactionQuestTracker.INSTANCE.getCacheMap().get(crimsonFactionQuest.getCategory());
            if ((crimsonFactionQuest2 != null ? crimsonFactionQuest2.getStage() : null) == FactionQuestStatus.COLLECTED) {
                NebulaChatLogger.logText(this.getMacroName(), "The Town Board paid " + crimsonFactionQuest.getText() + ": " + crimsonFactionQuest.getName());
            } else {
                Integer intVal = (Integer) primaryCacheMap.get(crimsonFactionQuest.getText());
                int idx = (intVal != null ? intVal : 0) + 1;
                primaryCacheMap.put(crimsonFactionQuest.getText(), idx);
                String macroName2 = this.getMacroName();
                String text = crimsonFactionQuest.getText();
                NebulaChatLogger.logText(macroName2, "The Town Board didn't pay " + text + ", try " + idx + " of 2: it was " + crimsonFactionQuest + " and is " + crimsonFactionQuest2);
                if (idx >= 2) {
                    this.handleSkipping(crimsonFactionQuest.getText(), "The Town Board wouldn't take it");
                }
            }
        }
        items = CollectionsKt.emptyList();
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return targetDefault;
    }

    private void handleSkipping(String str, String str2) {
        NebulaChatLogger.logText(this.getMacroName(), "Skipping " + str + " for today: " + str2);
        NebulaChatLogger.processTextPrimary(this.getMacroName(), "Skipping " + str + " for today: " + str2);
        currentCacheMap.put(str, str2);
    }

    private boolean getToyHunt() {
        return (Boolean) toyHuntSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }


    private void handleFactionTask(CrimsonQuestTask crimsonQuestTask) {
        BlockPos pos;
        String str;
        label39: {
            factionStatus.reset();
            factionTask = crimsonQuestTask;
            crimsonBoss = crimsonQuestTask instanceof FactionBossTask ? (crimsonQuestTask instanceof FactionBossTask ? (FactionBossTask) crimsonQuestTask : null).getCrimsonBoss() : null;
            primaryActive = this.canFactionTask(crimsonQuestTask);
            pos = crimsonQuestTask.getTargetPos();
            if (pos != null) {
                String text = "%.1f from its spot %s";
                Object[] objs = new Object[] { MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(pos)), pos.toShortString() };
                str = String.format(text, objs);
                if (str != null) {
                    break label39;
                }
            }
            str = "it has no spot";
        }
        String text2 = str;
        str = this.getMacroName();
        String statusText = crimsonQuestTask.getStatusText();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        String subStatus = crimsonQuestTask.getSubStatus();
        String text3 = noPlayer;
        NebulaChatLogger.logText(str, statusText + ": " + text2 + ", at " + text3 + ", it blocks " + subStatus);
        if (pos != null && !this.computeBlockPos(pos)) {
            this.handleBlockPos(pos);
        } else {
            this.handleBeginning(crimsonQuestTask);
        }
    }

    @Override
    public void onSchedulerBreakStart() {
        this.handleText("a scheduler break");
    }

    private Set collectTrackedSet() {
        Map map = cacheMap;
        LinkedHashMap map2 = new LinkedHashMap();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            CrimsonReputationMacroFeature.LobbyCooldownTimers value = (CrimsonReputationMacroFeature.LobbyCooldownTimers) entry.getValue();
            if (!CooldownTimer.hasElapsedWithDefaults(value.getCooldownTimer(), false, 1, null)) {
                map2.put(entry.getKey(), entry.getValue());
            }
        }
        return map2.keySet();
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        Object obj = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            primaryCounter++;
            if (primaryCounter % 40 == 0) {
                CrimsonReputationMacroFeature.MacroState macroState2;
                String str;
                label35: {
                    obj = this.getMacroName();
                    macroState2 = macroState;
                    if (factionTask != null) {
                        str = factionTask.getStatusText();
                        if (str != null) {
                            break label35;
                        }
                    }
                    str = "no objective";
                }
                String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
                boolean flag = player2.onGround();
                int idx = player2.getInventory().getSelectedSlot() + 1;
                String text = NebulaRuntime.parseTextSecondary(player2.getMainHandItem().getHoverName().getString());
                String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                boolean hasPathfindingEngine = PathfindingEngine.INSTANCE.hasPathfindingEngine();
                boolean isRunning = FireVeilController.INSTANCE.isRunning();
                boolean isRunning2 = BazaarAutomationManager.INSTANCE.isRunning();
                int health = (int) player2.getHealth();
                int maxHealth = (int) player2.getMaxHealth();
                MacroInterruptType pauseReason2 = this.getPauseReason();
                int index = maxHealth;
                int index2 = health;
                boolean matched = isRunning2;
                boolean matched2 = isRunning;
                boolean matched3 = hasPathfindingEngine;
                String text2 = textAlt;
                String text3 = text;
                int index3 = idx;
                boolean matched4 = flag;
                String text4 = noPlayer;
                String text5 = str;
                NebulaChatLogger.logText(((java.lang.String)(obj)), macroState2 + ", " + text5 + ", at " + text4 + ", on ground " + matched4 + ", slot " + index3 + " " + text3 + ", menu " + text2 + ", path " + matched3 + ", combat " + matched2 + ", bazaar " + matched + ", health " + index2 + "/" + index + ", pause " + pauseReason2);
            }
            this.updateReputationMacroFast();
            if (FactionQuestTracker.INSTANCE.getCounter() != activeCounter) {
                this.updateReputationMacroLocal();
            }
            switch(macroState) {
                case SELECT:
                    this.updateReputationMacro();
                    break;
                case GOING:
                    this.updateReputationMacroCached();
                    break;
                case WORKING:
                    this.updateReputationMacroNow();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    private void updateReputationMacroNext() {
        primaryActive = false;
        secondaryActive = false;
        currentCounter = 0;
    }

    private boolean getDuels() {
        return (Boolean) duelsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }


    private boolean getRescueMissions() {
        return (Boolean) rescueMissionsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }




    @Override
    public Role getRequiredRole() {
        return role;
    }






    @Override
    public List getFeatureSettings() {
        return FACTION_REPUTATION;
    }

    private void updateTheVolcano() {
        this.handleText("the volcano");
        if (currentCounter >= 5) {
            this.handleSkipping(CrimsonQuestCategory.FISHING.getLabel(), "The Blazing Volcano was erupting in 5 lobbies in a row");
        } else {
            int idx = currentCounter++;
            String str = VolcanoStateTracker.INSTANCE.hasVolcanoStateNow() ? "The Blazing Volcano is erupting (" + VolcanoStateTracker.INSTANCE.getLabel() + ")" : "Burned to death in the Blazing Volcano";
            NebulaChatLogger.logText(this.getMacroName(), str + ", lobby swap " + currentCounter + " of 5");
            NebulaChatLogger.processText(this.getMacroName(), str + ", swapping lobbies");
            secondaryActive = false;
            SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
        }
    }

    public static final boolean shouldReputationMacroCached() {
        return !INSTANCE.getShowHud();
    }

    public static final boolean shouldReputationMacroActive() {
        return !INSTANCE.getFishingQuests();
    }

    public CrimsonReputationMacroFeature() {
        super("Crimson Reputation Macro", CrimsonIsleModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fetchQuests", "getFetchQuests()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "maxFetchCost", "getMaxFetchCost()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "dojoQuests", "getDojoQuests()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "rescueMissions", "getRescueMissions()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fishingQuests", "getFishingQuests()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fishingLoadout", "getFishingLoadout()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fishingTimeout", "getFishingTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fightLoadout", "getFightLoadout()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fightWeaponSlot", "getFightWeaponSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "fightCombatType", "getFightCombatType()I", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "bossQuests", "getBossQuests()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "dailyBosses", "getDailyBosses()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "maxBossWait", "getMaxBossWait()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "npcGifts", "getNpcGifts()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "maxGiftCost", "getMaxGiftCost()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "toyHunt", "getToyHunt()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "toyHuntTimeout", "getToyHuntTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "duels", "getDuels()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(CrimsonReputationMacroFeature.class, "hudAlways", "getHudAlways()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        SettingCategory settingCategory = fightsCategory;
        String[] strs = new String[] { "Melee", "Bow", "Straight Ability", "Flay", "Wither Impact" };
        fightCombatTypeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Fight Combat Type", "How that weapon is used. Wither Impact teleports to the target and then spams the ground.", strs, null, null, 48, null);
        String[] strs2 = new String[] { "\u2620 You were killed by", "\u2620 You died" };
        ITEMS = CollectionsKt.listOf(strs2);
        EquipmentSlot[] equipmentSlots = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
        ACTIVE_ITEMS = CollectionsKt.listOf(equipmentSlots);
    }

    private void handleFactionTask(CrimsonQuestTask crimsonQuestTask, String str) {
        String macroName2 = this.getMacroName();
        String statusText = crimsonQuestTask.getStatusText();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        String subStatus = crimsonQuestTask.getSubStatus();
        String text = noPlayer;
        String text2 = statusText;
        NebulaChatLogger.logText(macroName2, "Failed: " + text2 + ": " + str + ", at " + text + ", it blocks " + subStatus);
        if (crimsonQuestTask instanceof FactionBossTask && ((FactionBossTask) crimsonQuestTask).isPendingActive()) {
            ((FactionBossTask) crimsonQuestTask).cleanup();
            factionTask = null;
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            this.handleMacroState(CrimsonReputationMacroFeature.MacroState.SELECT);
        } else {
            String subStatus2 = crimsonQuestTask.getSubStatus();
            if (subStatus2 == null) {
                this.handleTextNow(crimsonQuestTask.getStatusText() + " failed: " + str);
            } else {
                String text3 = subStatus2;
                this.handleSkipping(text3, str);
                crimsonQuestTask.cleanup();
                factionTask = null;
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                }
                this.handleMacroState(CrimsonReputationMacroFeature.MacroState.SELECT);
            }
        }
    }

    public static final boolean shouldReputationMacroNext() {
        return !INSTANCE.getFetchQuests();
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    @Override
    public HealingPolicy getActiveRoute() {
        HealingPolicy healingPolicy = healingSettings.getHealingPolicy();
        return ((factionTask != null) && (factionTask.requiresWeaponSwap())) ? healingPolicy : null;
    }

    @Override
    public boolean onDeath() {
        NebulaChatLogger.logText(this.getMacroName(), "Died, now at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        return true;
    }

    private boolean getFishingQuests() {
        return (Boolean) fishingQuestsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final boolean shouldReputationMacroFallback() {
        return !INSTANCE.getNpcGifts() || !INSTANCE.getToyHunt();
    }

    private void updateReputationMacroFallback() {
        String str;
        label22: {
            List items2 = this.getItems();
            List list = !items2.isEmpty() ? items2 : null;
            if (list != null) {
                str = KotlinStdlib.joinToString(list, ", ", "Left for you: ", null, 0, null, null, 60);
                if (str != null) {
                    break label22;
                }
            }
            str = "Every quest is done for today.";
        }
        String text = str;
        NebulaChatLogger.logText(this.getMacroName(), "Finished: " + text);
        NebulaChatLogger.processTextAlternate(this.getMacroName(), text);
        DesktopNotificationService.INSTANCE.processText(this.getMacroName(), text);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
    }

    @Subscribe
    private void onChanged(BlockUpdateEvent.Changed changed) {
        if (factionTask != null) {
            factionTask.onBlockChanged(changed);
        }
    }

    public static final boolean shouldReputationMacroInternal() {
        return !INSTANCE.getFishingQuests();
    }

    private void handleBeginning(CrimsonQuestTask crimsonQuestTask) {
        NebulaChatLogger.logText(this.getMacroName(), "Beginning " + crimsonQuestTask.getStatusText() + " at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        factionTravelHelper.updateFactionTravel();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        this.handleMacroState(CrimsonReputationMacroFeature.MacroState.WORKING);
        if (this.canFactionTask(crimsonQuestTask)) {
            currentCounter = 0;
        }
        crimsonQuestTask.startQuest();
    }

    private Number getToyHuntTimeout() {
        return (Number) toyHuntTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    private Number getMaxFetchCost() {
        return (Number) maxFetchCostSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private List collectItems() {
        List list;
        if (this.getDailyBosses()) {
            Iterable entries = CrimsonMinibossType.getEntries();
            Collection list2 = new ArrayList();
            for (Object item : entries) {
                CrimsonMinibossType crimsonMinibossType = (CrimsonMinibossType) item;
                if (crimsonMinibossType.getBlockPos() != null && !currentCacheMap.containsKey(crimsonMinibossType.getLabel()) && !INSTANCE.collectTrackedSet().contains(crimsonMinibossType) && !FactionQuestTracker.INSTANCE.hasCrimsonMinibossType(crimsonMinibossType)) {
                    list2.add(item);
                }
            }
            entries = (List) list2;
            list = CollectionsKt.sortedWith(entries, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         CrimsonMinibossType cmpCrimsonMinibossType = (CrimsonMinibossType)_cmpA2;
         Comparable cmpComparable = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(cmpCrimsonMinibossType.getBlockPos()));
         cmpCrimsonMinibossType = (CrimsonMinibossType)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2, MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(cmpCrimsonMinibossType.getBlockPos()))
         );
      }));
        } else {
            list = CollectionsKt.emptyList();
        }
        return list;
    }

    private void handleTextNow(String str) {
        NebulaChatLogger.logText(this.getMacroName(), "Stopping: " + str);
        NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
    }

    private boolean getHudAlways() {
        return (Boolean) hudAlwaysSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    private void handleFactionTaskNow(CrimsonQuestTask crimsonQuestTask) {
        NebulaChatLogger.logText(this.getMacroName(), "Done: " + crimsonQuestTask.getStatusText() + ", at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        switch ((Object) (crimsonQuestTask)) {
           case zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature.FactionTownBoardStep _ -> {
      active = true;
      this.updateReputationMacroActive();
           }
           case zip.nebula.client.feature.combat.crimson.FactionBossTask _ -> {
      activeCrimsonBoss = null;
      crimsonBoss = null;
      NebulaChatLogger.logText(this.getMacroName(), ((FactionBossTask) crimsonQuestTask).getCrimsonBoss().getLabel() + " was " + (((FactionBossTask) crimsonQuestTask).isCurrentActive() ? "away" : "there, taken as paid for today"));
      if (((FactionBossTask) crimsonQuestTask).isCurrentActive()) {
                    this.handleCrimsonMinibossType(((FactionBossTask) crimsonQuestTask).getCrimsonBoss());
                } else {
                    cacheMap.remove(((FactionBossTask) crimsonQuestTask).getCrimsonBoss());
                    FactionQuestTracker.INSTANCE.setCrimsonMinibossType(((FactionBossTask) crimsonQuestTask).getCrimsonBoss());
                }
           }
           case zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature.FactionLoadoutSwapStep _ -> {
      counter = ((CrimsonReputationMacroFeature.FactionLoadoutSwapStep) crimsonQuestTask).getCounter();
           }
           case zip.nebula.client.feature.combat.crimson.FactionNpcQuestTask _ -> {
      NebulaChatLogger.logText(this.getMacroName(), "Leaving " + ((FactionNpcQuestTask) crimsonQuestTask).getQuestNpc().getLabel() + " alone for " + KotlinStdlib.durationToString(((FactionNpcQuestTask) crimsonQuestTask).getCooldownDuration()));
      CrimsonFactionProgressStore.INSTANCE.processAVORIUSEnum(((FactionNpcQuestTask) crimsonQuestTask).getQuestNpc(), ((FactionNpcQuestTask) crimsonQuestTask).getCooldownDuration());
           }
           case null, default -> {}
        }
        factionTask = null;
        this.handleMacroState(CrimsonReputationMacroFeature.MacroState.SELECT);
    }

    private void updateReputationMacroInternal() {
        if (crimsonBoss == null) {
            String str;
            String text;
            label36: {
                str = this.getMacroName();
                if (factionTask != null) {
                    text = factionTask.getStatusText();
                    if (text != null) {
                        break label36;
                    }
                }
                text = "no objective";
            }
            NebulaChatLogger.logText(str, "Died with no boss fight under way, " + text + " in " + macroState);
        } else {
            CrimsonMinibossType crimsonMinibossType;
            int idx;
            String text2;
            String text3;
            String text4;
            label41: {
                crimsonMinibossType = crimsonBoss;
                Integer intVal = (Integer) activeCacheMap.get(crimsonMinibossType);
                idx = (intVal != null ? intVal : 0) + 1;
                activeCacheMap.put(crimsonMinibossType, idx);
                text2 = this.getMacroName();
                text3 = crimsonMinibossType.getLabel();
                if (factionTask != null) {
                    text4 = factionTask.getStatusText();
                    if (text4 != null) {
                        break label41;
                    }
                }
                text4 = "no objective";
            }
            CrimsonReputationMacroFeature.MacroState macroState2 = macroState;
            String text5 = text4;
            String text6 = text3;
            NebulaChatLogger.logText(text2, "Died to " + text6 + ", death " + idx + ", " + text5 + " in " + macroState2);
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Died to " + crimsonMinibossType.getLabel() + " " + (idx == 1 ? "once" : idx + " times") + ", going back for it");
            activeCrimsonBoss = crimsonMinibossType;
        }
    }

    private Number getMaxBossWait() {
        return (Number) maxBossWaitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    private void handleBlockPos(BlockPos pos) {
        this.handleMacroState(CrimsonReputationMacroFeature.MacroState.GOING);
        currentActive = false;
        label = null;
        cooldownTimer.reset();
        factionTravelHelper.handleBlockPos(pos, new PathfindingEngine.Settings(((Runnable) () -> CrimsonReputationMacroFeature.handleTheTrip(pos)), ((kotlin.jvm.functions.Function1) str -> CrimsonReputationMacroFeature.handleBlockPos(pos, (java.lang.String) str)), TIMEOUT_DURATION));
    }

    private Number getFishingTimeout() {
        return (Number) fishingTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final CharSequence formatCharSequenceAlt(LocalPlayer player, EquipmentSlot equipmentSlot) {
        return NebulaRuntime.parseTextSecondary(player.getItemBySlot(equipmentSlot).getHoverName().getString());
    }

    public final MacroStatsTracker.NamedEntry getReputationStat() {
        return reputationStat;
    }

    private void handleMacroState(CrimsonReputationMacroFeature.MacroState macroState2) {
        if (macroState != macroState2) {
            NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
        }
        macroState = macroState2;
    }

    private void updateReputationMacroLocal() {
        activeCounter = FactionQuestTracker.INSTANCE.getCounter();
        NebulaChatLogger.logText(this.getMacroName(), "New day, starting over");
        this.handleText("a new day");
        active = false;
        counter = 0;
        currentCacheMap.clear();
        primaryCacheMap.clear();
        cacheMap.clear();
        crimsonBoss = null;
        activeCrimsonBoss = null;
        activeCacheMap.clear();
        this.updateReputationMacroNext();
    }


    public static final CharSequence formatCharSequence(CrimsonFetchNpc crimsonFetchNpc) {
        return crimsonFetchNpc.getLabel() + " " + CrimsonFactionProgressStore.INSTANCE.getTimestamp(crimsonFetchNpc) / (long) 1000 + " s";
    }

    public static enum MacroState {

        SELECT, GOING, WORKING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    

    public static final class LobbyCooldownTimers {

        public final CooldownTimer cooldownTimer;

        public final CooldownTimer activeCooldownTimer;

        public LobbyCooldownTimers(long longVal, long longVal2) {
            this.cooldownTimer = new CooldownTimer(longVal);
            this.activeCooldownTimer = new CooldownTimer(longVal2);
        }

        public final CooldownTimer getCooldownTimer() {
            return this.cooldownTimer;
        }

        public final CooldownTimer getActiveCooldownTimer() {
            return this.activeCooldownTimer;
        }

        public LobbyCooldownTimers(long longVal, long longVal2, DefaultConstructorMarker defaultMarker) {
            this(longVal, longVal2);
        }
    }



   public final static class DojoKitRestoreTask implements CrimsonQuestTask {
      public final String puttingTheKit = "Putting the kit back on after the Dojo";
      public Void result;
      public DojoKitManager dojoKitManager;
      public final CooldownTimer cooldownTimer;
      public final StateLogger factionDojoKit;
      public static final long SESSION_DURATION = DurationKt.toDuration(7, DurationUnit.MINUTES);

      public DojoKitRestoreTask() {
         this.cooldownTimer = new CooldownTimer(SESSION_DURATION);
         this.factionDojoKit = new StateLogger("Faction Dojo Kit");
      }

      @Override
      public String getStatusText() {
         return this.puttingTheKit;
      }

      public Void getResult() {
         return this.result;
      }

      @Override
      public void startQuest() {
         StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
         boolean isEnabled = DojoArenaState.INSTANCE.isEnabled();
         String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
         boolean flag = isEnabled;
         StashedKit stashedKit = statePrimary;
         NebulaChatLogger.logText("Faction Dojo Kit", "Putting back " + stashedKit + ", in the arena " + flag + ", at " + noPlayer);
         this.cooldownTimer.reset();
      }

      @Override
      public TaskStepResult tickQuest() {
         this.factionDojoKit.log("In the arena " + DojoArenaState.INSTANCE.isEnabled());
         if (DojoArenaState.INSTANCE.isEnabled()) {
            CrimsonReputationMacroFeature.INSTANCE.pause(MacroInterruptType.ARENA);
            return CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
               ? new TaskStepResult.Failed("Still in the Dojo arena")
               : TaskStepResult.Running.INSTANCE;
         } else {
            CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
            DojoKitManager dojoKitManager2 = this.dojoKitManager;
            if (this.dojoKitManager == null) {
               DojoKitManager dojoKitManagerNow = DojoKitManager.COMPANION.getDojoKitManagerNow();
               this.dojoKitManager = dojoKitManagerNow;
               dojoKitManager2 = dojoKitManagerNow;
            }

            DojoKitManager dojoKitManager3 = dojoKitManager2;
            TaskStepResult stepResult = dojoKitManager3.getStepResult();
            if (Objects.equals(stepResult, TaskStepResult.Done.INSTANCE)) {
               NebulaChatLogger.logText("Faction Dojo Kit", "Done putting the kit back, still saved as away: " + CrimsonFactionProgressStore.INSTANCE.getStatePrimary());
            }

            return Objects.equals(stepResult, TaskStepResult.Done.INSTANCE) && CrimsonFactionProgressStore.INSTANCE.getStatePrimary() != null
               ? new TaskStepResult.Failed("Part of the kit is still away: " + CrimsonFactionProgressStore.INSTANCE.getStatePrimary())
               : stepResult;
         }
      }

      @Override
      public void cleanup() {
         if (this.dojoKitManager != null) {
            this.dojoKitManager.updateDojoKit();
         }

         CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
      }






      @Override
      public BlockPos getTargetPos() {
         this.getResult();
         return null;
      }

   }

   public final static class CrimsonHudSingletons {
      public static final CrimsonReputationMacroFeature.CrimsonHudSingletons INSTANCE = new CrimsonReputationMacroFeature.CrimsonHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1623125780, false, ((kotlin.jvm.functions.Function2) (composer, number) -> CrimsonReputationMacroFeature.CrimsonHudSingletons.renderCrimsonHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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

   public final static class FactionFetchTask implements CrimsonQuestTask {
      public final CrimsonFactionQuest questEntry;
      public final double threshold;
      public final String getting;
      public Void result;
      public final String label;
      public final FactionItemBuyer factionItemBuyer;

      public FactionFetchTask(CrimsonFactionQuest questEntry2, double threshold2) {
         this.questEntry = questEntry2;
         this.threshold = threshold2;
         this.getting = "Getting " + this.questEntry.getAmount() + "x " + this.questEntry.getName();
         this.label = this.questEntry.getText();
         this.factionItemBuyer = new FactionItemBuyer(this.questEntry.getName(), this.questEntry.getAmount(), this.threshold);
      }

      @Override
      public String getStatusText() {
         return this.getting;
      }

      public Void getResult() {
         return this.result;
      }

      @Override
      public String getSubStatus() {
         return this.label;
      }

      @Override
      public void startQuest() {
         double threshold2 = this.threshold;
         CrimsonFactionQuest questEntry2 = this.questEntry;
         NebulaChatLogger.logText("Faction Fetch", "Getting the items of " + questEntry2 + ", at most " + threshold2 + " coins");
      }

      @Override
      public TaskStepResult tickQuest() {
         TaskStepResult stepResult = this.factionItemBuyer.getStepResult();
         if (Objects.equals(stepResult, TaskStepResult.Done.INSTANCE)) {
            NebulaChatLogger.logText("Faction Fetch", "The items of " + this.questEntry.getName() + " are in the inventory, the quest is deliverable");
            FactionQuestTracker.INSTANCE.handleCrimsonQuestCategory(this.questEntry.getCategory(), FactionQuestStatus.DELIVERABLE);
         }

         return stepResult;
      }

      @Override
      public void cleanup() {
         this.factionItemBuyer.updateItemBuyer();
      }





      @Override
      public BlockPos getTargetPos() {
         this.getResult();
         return null;
      }

   }

   public final static class FactionTownBoardStep implements CrimsonQuestTask {
      public final CrimsonFaction crimsonFaction;
      public final boolean active;
      public final String readingTheTownBoard;
      public final BlockPos targetPos;
      public TaskStepResult stepResult;

      public FactionTownBoardStep(CrimsonFaction crimsonFaction2, boolean active2) {
         this.crimsonFaction = crimsonFaction2;
         this.active = active2;
         this.readingTheTownBoard = this.active ? "Reading the Town Board" : "Claiming at the Town Board";
         this.targetPos = this.crimsonFaction.getBlockPos();
         this.stepResult = TaskStepResult.Running.INSTANCE;
      }

      @Override
      public String getStatusText() {
         return this.readingTheTownBoard;
      }

      @Override
      public BlockPos getTargetPos() {
         return this.targetPos;
      }

      @Override
      public void startQuest() {
         String statusText = this.getStatusText();
         String label2 = this.crimsonFaction.getLabel();
         String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
         Collection values = FactionQuestTracker.INSTANCE.getCacheMap().values();
         String text = noPlayer;
         String text2 = label2;
         NebulaChatLogger.logText("Faction Board", statusText + " of the " + text2 + "s from " + text + ", the quests are " + values);
         TownBoardMenuTask.INSTANCE
            .handleCrimsonFaction(
               this.crimsonFaction,
               new TownBoardMenuTask.BoardActionCallbacks(
                  this.active, ((kotlin.jvm.functions.Function1) crimsonFactionQuest -> CrimsonReputationMacroFeature.FactionTownBoardStep.canCrimsonFactionQuest((CrimsonFactionQuest) crimsonFactionQuest)), ((Runnable) () -> CrimsonReputationMacroFeature.FactionTownBoardStep.handleFactionBoard(this)), ((kotlin.jvm.functions.Function1) str -> CrimsonReputationMacroFeature.FactionTownBoardStep.handleFactionBoard(this, (java.lang.String) str))
               )
            );
      }

      @Override
      public TaskStepResult tickQuest() {
         return this.stepResult;
      }

      @Override
      public void cleanup() {
         TownBoardMenuTask.INSTANCE.stopIfRunning();
      }






      public static final boolean canCrimsonFactionQuest(CrimsonFactionQuest crimsonFactionQuest) {
         return crimsonFactionQuest.getStage().isEnabled();
      }

      public static final void handleFactionBoard(CrimsonReputationMacroFeature.FactionTownBoardStep factionTownBoardStep) {
         NebulaChatLogger.logText("Faction Board", "The Town Board is done, the quests are " + FactionQuestTracker.INSTANCE.getCacheMap().values());
         factionTownBoardStep.stepResult = TaskStepResult.Done.INSTANCE;
      }

      public static final Unit handleFactionBoard(CrimsonReputationMacroFeature.FactionTownBoardStep factionTownBoardStep, String str) {
         NebulaChatLogger.logText("Faction Board", "The Town Board failed: " + str + ", the quests are " + FactionQuestTracker.INSTANCE.getCacheMap().values());
         factionTownBoardStep.stepResult = new TaskStepResult.Failed(str);
         return Unit.INSTANCE;
      }

   }

   public final static class FactionLoadoutSwapStep implements CrimsonQuestTask {
      public final int counter;
      public final BlockPos targetPos;
      public final String label;
      public final String swappingToLoadout;
      public TaskStepResult couldnTSwapToLoadout;
      public final CooldownTimer cooldownTimer;
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);

      public FactionLoadoutSwapStep(int counter2, BlockPos targetPos2, String label2) {
         this.counter = counter2;
         this.targetPos = targetPos2;
         this.label = label2;
         this.swappingToLoadout = "Swapping to loadout " + this.counter;
         this.couldnTSwapToLoadout = TaskStepResult.Running.INSTANCE;
         this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      }

      public final int getCounter() {
         return this.counter;
      }

      @Override
      public BlockPos getTargetPos() {
         return this.targetPos;
      }

      @Override
      public String getSubStatus() {
         return this.label;
      }

      @Override
      public String getStatusText() {
         return this.swappingToLoadout;
      }

      @Override
      public void startQuest() {
         int counter2 = this.counter;
         String subStatus = this.getSubStatus();
         String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
         String str = subStatus;
         int idx = counter2;
         NebulaChatLogger.logText("Faction Loadout", "Swapping to loadout " + idx + " for " + str + " at " + noPlayer);
         this.cooldownTimer.reset();
         LoadoutSwapperTask.INSTANCE
            .applyCountPrimary(this.counter, new LoadoutSwapperTask.LoadoutSettings(((kotlin.jvm.functions.Function0) () -> CrimsonReputationMacroFeature.FactionLoadoutSwapStep.handleFactionLoadout(this)), ((kotlin.jvm.functions.Function0) () -> CrimsonReputationMacroFeature.FactionLoadoutSwapStep.handleFactionLoadoutNow(this))));
      }

      @Override
      public TaskStepResult tickQuest() {
         return Objects.equals(this.couldnTSwapToLoadout, TaskStepResult.Running.INSTANCE) && CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("Loadout " + this.counter + " took too long to swap to")
            : this.couldnTSwapToLoadout;
      }

      @Override
      public void cleanup() {
         LoadoutSwapperTask.INSTANCE.stopIfRunning();
      }





      public static final Unit handleFactionLoadout(CrimsonReputationMacroFeature.FactionLoadoutSwapStep factionLoadoutSwapStep) {
         NebulaChatLogger.logText(
            "Faction Loadout", "Loadout " + factionLoadoutSwapStep.counter + " is on after " + KotlinStdlib.durationToString(factionLoadoutSwapStep.cooldownTimer.getElapsedDuration())
         );
         factionLoadoutSwapStep.couldnTSwapToLoadout = TaskStepResult.Done.INSTANCE;
         return Unit.INSTANCE;
      }

      public static final Unit handleFactionLoadoutNow(CrimsonReputationMacroFeature.FactionLoadoutSwapStep factionLoadoutSwapStep) {
         NebulaChatLogger.logText(
            "Faction Loadout", "The swap to loadout " + factionLoadoutSwapStep.counter + " failed after " + KotlinStdlib.durationToString(factionLoadoutSwapStep.cooldownTimer.getElapsedDuration())
         );
         factionLoadoutSwapStep.couldnTSwapToLoadout = new TaskStepResult.Failed("Couldn't swap to loadout " + factionLoadoutSwapStep.counter);
         return Unit.INSTANCE;
      }

   }
}
