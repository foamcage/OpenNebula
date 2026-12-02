package zip.nebula.client.feature.combat.crimson.reputation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.core.SuusToyHuntTask;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionQuest;
import zip.nebula.client.feature.combat.crimson.CrimsonFetchNpc;
import zip.nebula.client.feature.combat.crimson.CrimsonIsleLandmarks;
import zip.nebula.client.feature.combat.crimson.CrimsonMinibossType;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestCategory;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestDispatcher;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestPlanner;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature;
import zip.nebula.client.feature.combat.crimson.FactionBossTask;
import zip.nebula.client.feature.combat.crimson.FactionDuelTask;
import zip.nebula.client.feature.combat.crimson.FactionNpcQuestTask;
import zip.nebula.client.feature.combat.crimson.FactionNpcVisitTask;
import zip.nebula.client.feature.combat.crimson.FactionQuestStatus;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
import zip.nebula.client.feature.combat.crimson.FactionTrophyFishTask;
import zip.nebula.client.feature.combat.crimson.TrophyFisherTask;
import zip.nebula.client.feature.combat.crimson.VolcanoStateTracker;
import zip.nebula.client.feature.combat.crimson.rescue.FactionRescueTask;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.dojo.FactionDojoTask;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class CrimsonReputationStateRunner {
    private CrimsonReputationStateRunner() {
    }

    public static boolean canVisitFetchNpc(CrimsonFetchNpc npc) {
        if (npc.isEnabled()) {
            return true;
        }
        String itemLabel = npc.getLabelPrimary();
        return SkyBlockMenuHelper.INSTANCE.findCountAlt(itemLabel != null ? itemLabel : "") > 0;
    }

    public static List<CrimsonFetchNpc> collectDueFetchNpcs(CrimsonReputationMacroFeature macro, CrimsonFaction faction) {
        List<CrimsonFetchNpc> due = new ArrayList<>();
        for (CrimsonFetchNpc npc : CrimsonFetchNpc.values()) {
            boolean modeEnabled = npc.isEnabledPrimary() ? macro.isDuelsEnabled() : macro.isNpcGiftsEnabled();
            if (npc.getCrimsonFaction() == faction
                && !CrimsonReputationMacroFeature.currentCacheMap.containsKey(npc.getLabel())
                && modeEnabled
                && CrimsonFactionProgressStore.INSTANCE.isAVORIUSEnum(npc)) {
                due.add(npc);
            }
        }
        return due;
    }

    public static Set<CrimsonMinibossType> collectAwayBosses() {
        LinkedHashMap<CrimsonMinibossType, LobbyCooldownTimers> activeTimers = new LinkedHashMap<>();
        for (Map.Entry<CrimsonMinibossType, LobbyCooldownTimers> entry : CrimsonReputationMacroFeature.cacheMap.entrySet()) {
            if (!CooldownTimer.hasElapsedWithDefaults(entry.getValue().getCooldownTimer(), false, 1, null)) {
                activeTimers.put(entry.getKey(), entry.getValue());
            }
        }
        return activeTimers.keySet();
    }

    public static List<CrimsonMinibossType> collectAvailableDailyBosses(CrimsonReputationMacroFeature macro) {
        if (!macro.isDailyBossesEnabled()) {
            return CollectionsKt.emptyList();
        }
        Set<CrimsonMinibossType> awayBosses = collectAwayBosses();
        List<CrimsonMinibossType> candidates = new ArrayList<>();
        for (CrimsonMinibossType boss : CrimsonMinibossType.values()) {
            if (boss.getBlockPos() != null
                && !CrimsonReputationMacroFeature.currentCacheMap.containsKey(boss.getLabel())
                && !awayBosses.contains(boss)
                && !FactionQuestTracker.INSTANCE.hasCrimsonMinibossType(boss)) {
                candidates.add(boss);
            }
        }
        Comparator<CrimsonMinibossType> byDistance = (left, right) -> ComparisonsKt.compareValues(
            MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(left.getBlockPos())),
            MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(right.getBlockPos()))
        );
        return CollectionsKt.sortedWith(candidates, byDistance);
    }

    public static void selectAndDispatch(CrimsonReputationMacroFeature macro) {
        if (!FactionQuestTracker.INSTANCE.shouldFactionQuest() || !VolcanoStateTracker.INSTANCE.hasVolcanoState()) {
            CrimsonReputationMacroFeature.factionStatus.log(
                "Waiting for tab: the quests settled " + FactionQuestTracker.INSTANCE.shouldFactionQuest()
                    + ", the volcano settled " + VolcanoStateTracker.INSTANCE.hasVolcanoState()
            );
            return;
        }
        CrimsonFaction faction = resolveFaction();
        if (faction == null) {
            macro.stopWithError("Your faction isn't known yet. Enable the Reputation widget in /tab.");
            return;
        }
        if (CrimsonFactionProgressStore.INSTANCE.getStatePrimary() == null) {
            checkFishingRodAvailability(macro);
        }
        boolean tabActive = FactionQuestTracker.INSTANCE.isActive();
        List<CrimsonFetchNpc> dueNpcs = collectDueFetchNpcs(macro, faction);
        CrimsonFactionQuest rescueQuest = validateRescueQuest(macro, faction);
        CrimsonQuestDispatcher.Input input = buildDispatcherInput(macro, faction, dueNpcs, rescueQuest, tabActive);
        CrimsonQuestPlanner plan = CrimsonQuestDispatcher.INSTANCE.resolveCrimsonQuestPlanner(input);
        logPlannerDecision(plan, input, tabActive, dueNpcs);
        dispatchPlannerAction(macro, faction, plan, tabActive);
    }

    private static CrimsonFaction resolveFaction() {
        CrimsonFaction faction = FactionQuestTracker.INSTANCE.getCrimsonFaction();
        return faction != null ? faction : CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum();
    }

    private static CrimsonFactionQuest validateRescueQuest(CrimsonReputationMacroFeature macro, CrimsonFaction faction) {
        CrimsonFactionQuest raw = (CrimsonFactionQuest) FactionQuestTracker.INSTANCE.getCacheMap().get(CrimsonQuestCategory.RESCUE);
        if (raw == null || !macro.canRunRescueForFaction(faction)) {
            return null;
        }
        if (raw.getStage() != FactionQuestStatus.ACTIVE || CrimsonReputationMacroFeature.currentCacheMap.containsKey(raw.getText())) {
            return null;
        }
        if (CrimsonReputationMacroFeature.active && !CrimsonIsleLandmarks.INSTANCE.getENTRIES_BY_KEY().containsKey(raw.getTier())) {
            String reason = raw.getTier() == null
                ? "The Town Board didn't tell its tier"
                : "The macro doesn't know where tier " + raw.getTier() + "'s hostage is";
            macro.skipForToday(raw.getText(), reason);
        }
        return raw;
    }

    private static CrimsonQuestDispatcher.Input buildDispatcherInput(
        CrimsonReputationMacroFeature macro,
        CrimsonFaction faction,
        List<CrimsonFetchNpc> dueNpcs,
        CrimsonFactionQuest rescueQuest,
        boolean tabActive
    ) {
        boolean needsBoardRead = !CrimsonReputationMacroFeature.active
            && (!tabActive || FactionQuestTracker.INSTANCE.isCurrentActive() || (rescueQuest != null && rescueQuest.getTier() == null));
        CrimsonMinibossType retryBoss = CrimsonReputationMacroFeature.activeCrimsonBoss;
        if (retryBoss != null && CrimsonReputationMacroFeature.currentCacheMap.containsKey(retryBoss.getLabel())) {
            retryBoss = null;
        }
        Set<String> awayLabels = new HashSet<>();
        for (CrimsonMinibossType away : collectAwayBosses()) {
            awayLabels.add(away.getLabel());
        }
        List<CrimsonFetchNpc> readyNpcs = filterAndSortReadyNpcs(dueNpcs);
        boolean shouldHuntToy = macro.isToyHuntEnabled() && hasUnreadyNpc(dueNpcs);
        boolean nearBoard = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(faction.getBlockPos())) <= 16.0;
        return new CrimsonQuestDispatcher.Input(
            needsBoardRead,
            FactionQuestTracker.INSTANCE.getCacheMap().values(),
            CrimsonReputationMacroFeature.currentCacheMap,
            macro.isFetchQuestsEnabled(),
            macro.isDojoQuestsEnabled(),
            macro.canRunRescueForFaction(faction),
            retryBoss,
            macro.isBossQuestsEnabled(),
            collectAvailableDailyBosses(macro),
            awayLabels,
            macro.isFishingQuestsEnabled(),
            readyNpcs,
            shouldHuntToy,
            macro.getFishingLoadoutValue().intValue(),
            macro.getFightLoadoutValue().intValue(),
            CrimsonReputationMacroFeature.counter,
            nearBoard,
            CrimsonFactionProgressStore.INSTANCE.getStatePrimary() != null,
            macro.isVolcanoErupting()
        );
    }

    private static List<CrimsonFetchNpc> filterAndSortReadyNpcs(List<CrimsonFetchNpc> dueNpcs) {
        List<CrimsonFetchNpc> ready = new ArrayList<>();
        for (CrimsonFetchNpc npc : dueNpcs) {
            if (canVisitFetchNpc(npc)) {
                ready.add(npc);
            }
        }
        Comparator<CrimsonFetchNpc> byDistance = (left, right) -> ComparisonsKt.compareValues(
            MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(left.getBlockPosPrimary())),
            MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(right.getBlockPosPrimary()))
        );
        return CollectionsKt.sortedWith(ready, byDistance);
    }

    private static boolean hasUnreadyNpc(List<CrimsonFetchNpc> dueNpcs) {
        for (CrimsonFetchNpc npc : dueNpcs) {
            if (!canVisitFetchNpc(npc)) {
                return true;
            }
        }
        return false;
    }

    private static void logPlannerDecision(
        CrimsonQuestPlanner plan,
        CrimsonQuestDispatcher.Input input,
        boolean tabActive,
        List<CrimsonFetchNpc> dueNpcs
    ) {
        CrimsonReputationMacroFeature.factionStatus.log(
            "Plan " + plan + " from " + input
                + ", tab lists the quests " + tabActive
                + ", board read " + CrimsonReputationMacroFeature.active
                + ", due NPCs " + dueNpcs
                + ", retry boss " + CrimsonReputationMacroFeature.activeCrimsonBoss
                + ", away bosses " + CrimsonReputationMacroFeature.cacheMap.keySet()
                + ", boss deaths " + CrimsonReputationMacroFeature.activeCacheMap
                + ", claim tries " + CrimsonReputationMacroFeature.primaryCacheMap
                + ", volcano swaps " + CrimsonReputationMacroFeature.currentCounter
        );
    }

    private static void dispatchPlannerAction(
        CrimsonReputationMacroFeature macro,
        CrimsonFaction faction,
        CrimsonQuestPlanner plan,
        boolean tabActive
    ) {
        if (Objects.equals(plan, CrimsonQuestPlanner.ReadBoard.INSTANCE)) {
            String tabDetail = tabActive ? "has a quest it can't tell" : "doesn't list them";
            NebulaChatLogger.logText(macro.getMacroName(), "Reading the quests from the Town Board, tab " + tabDetail);
            if (!tabActive) {
                FactionQuestTracker.INSTANCE.updateFactionQuestsNow();
            }
            macro.startQuestTask(new FactionTownBoardStep(faction, true));
            return;
        }
        if (plan instanceof CrimsonQuestPlanner.Fetch fetch) {
            macro.startQuestTask(new FactionFetchTask(fetch.getQuest(), macro.getMaxFetchCostValue().doubleValue()));
            return;
        }
        if (Objects.equals(plan, CrimsonQuestPlanner.Claim.INSTANCE)) {
            CrimsonReputationMacroFeature.items = collectClaimableQuests();
            NebulaChatLogger.logText(macro.getMacroName(), "Claiming " + CrimsonReputationMacroFeature.items);
            macro.startQuestTask(new FactionTownBoardStep(faction, false));
            return;
        }
        if (plan instanceof CrimsonQuestPlanner.Visit visit) {
            CrimsonFetchNpc npc = visit.getNpc();
            CrimsonQuestTask visitTask = npc.isEnabledPrimary()
                ? new FactionDuelTask(npc, resolveCombatNavigator(macro.getFightCombatTypeValue()), macro.getFightWeaponSlotValue().intValue() - 1)
                : new FactionNpcVisitTask(npc, macro.getMaxGiftCostValue().doubleValue());
            macro.startQuestTask(visitTask);
            return;
        }
        dispatchSecondaryPlan(macro, plan);
    }

    private static void dispatchSecondaryPlan(CrimsonReputationMacroFeature macro, CrimsonQuestPlanner plan) {
        int weaponIndex = macro.getFightWeaponSlotValue().intValue() - 1;
        if (Objects.equals(plan, CrimsonQuestPlanner.Hunt.INSTANCE)) {
            long timeout = DurationKt.toDuration(macro.getToyHuntTimeoutValue().intValue(), DurationUnit.MINUTES);
            macro.startQuestTask(new SuusToyHuntTask(
                resolveCombatNavigator(macro.getFightCombatTypeValue()),
                weaponIndex,
                CrimsonReputationMacroFeature.factionTravelHelper,
                timeout,
                null
            ));
        } else if (plan instanceof CrimsonQuestPlanner.Dojo dojo) {
            macro.startQuestTask(new FactionDojoTask(dojo.getQuest(), dojo.getTest()));
        } else if (plan instanceof CrimsonQuestPlanner.Rescue rescue) {
            macro.startQuestTask(new FactionRescueTask(rescue.getQuest(), rescue.getTier(), CrimsonReputationMacroFeature.factionTravelHelper));
        } else if (Objects.equals(plan, CrimsonQuestPlanner.RestoreKit.INSTANCE)) {
            macro.startQuestTask(new DojoKitRestoreTask());
        } else if (plan instanceof CrimsonQuestPlanner.Boss boss) {
            macro.startQuestTask(new FactionBossTask(boss.getBoss(), resolveCombatNavigator(macro.getFightCombatTypeValue()), weaponIndex));
        } else if (plan instanceof CrimsonQuestPlanner.WearLoadout wear) {
            macro.startQuestTask(new FactionLoadoutSwapStep(wear.getLoadout(), wear.getSpot(), wear.getBlocks()));
        } else if (plan instanceof CrimsonQuestPlanner.Fish fish) {
            long timeout = DurationKt.toDuration(macro.getFishingTimeoutValue().intValue(), DurationUnit.MINUTES);
            macro.startQuestTask(new FactionTrophyFishTask(fish.getQuest(), fish.getFish(), timeout, null));
        } else if (Objects.equals(plan, CrimsonQuestPlanner.SwapLobby.INSTANCE)) {
            swapLobbyForVolcano(macro);
        } else if (Objects.equals(plan, CrimsonQuestPlanner.Done.INSTANCE)) {
            finishDailyRun(macro);
        } else if (!Objects.equals(plan, CrimsonQuestPlanner.Wait.INSTANCE)) {
            throw new NoWhenBranchMatchedException();
        }
    }

    private static List<CrimsonFactionQuest> collectClaimableQuests() {
        List<CrimsonFactionQuest> claimable = new ArrayList<>();
        for (Object item : FactionQuestTracker.INSTANCE.getCacheMap().values()) {
            CrimsonFactionQuest quest = (CrimsonFactionQuest) item;
            if (quest.getStage().isEnabled() && !CrimsonReputationMacroFeature.currentCacheMap.containsKey(quest.getText())) {
                claimable.add(quest);
            }
        }
        return claimable;
    }

    public static CombatStrategy resolveCombatNavigator(int fightCombatType) {
        return switch (fightCombatType) {
            case 1 -> new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(
                0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null
            ));
            case 2 -> new StraightLineWeaponHandler(new StraightLineWeaponHandler.StraightLineWeaponSettings(
                0.0, 0.0, false, false, null, false, 0.0, null, false, 511, null
            ));
            case 3 -> new StrafeCombatStrategy(null, 1, null);
            case 4 -> new WitherImpactController(null, 0, 3, null);
            default -> new MeleeCombatStrategy(null, 1, null);
        };
    }

    public static void checkFishingRodAvailability(CrimsonReputationMacroFeature macro) {
        CrimsonFactionQuest quest = (CrimsonFactionQuest) FactionQuestTracker.INSTANCE.getCacheMap().get(CrimsonQuestCategory.FISHING);
        if (quest == null || !macro.isFishingQuestsEnabled()) {
            return;
        }
        if (quest.getStage() != FactionQuestStatus.ACTIVE || CrimsonReputationMacroFeature.currentCacheMap.containsKey(quest.getText())) {
            return;
        }
        TrophyFishType fishType = TrophyFishType.Companion.saveData(quest.getName());
        if (fishType != null && fishType.getContext() != null && TrophyFisherTask.INSTANCE.getTrophyFisher() == null) {
            macro.skipForToday(quest.getText(), "No Lava Rod in your hotbar");
        }
    }

    public static List<String> collectSkippedItems(CrimsonReputationMacroFeature macro) {
        CrimsonFaction faction = resolveFaction();
        Collection<String> skippedQuests = CrimsonQuestDispatcher.INSTANCE.collectItems(
            FactionQuestTracker.INSTANCE.getCacheMap().values(),
            CrimsonReputationMacroFeature.currentCacheMap,
            macro.canRunRescueForFaction(faction)
        );
        List<String> unreadyLabels = new ArrayList<>();
        for (CrimsonFetchNpc npc : collectDueFetchNpcs(macro, faction)) {
            if (!canVisitFetchNpc(npc)) {
                unreadyLabels.add(npc.getLabel() + " (no " + npc.getLabelPrimary() + " yet)");
            }
        }
        return CollectionsKt.plus(skippedQuests, unreadyLabels);
    }

    public static void swapLobbyForVolcano(CrimsonReputationMacroFeature macro) {
        macro.dropCurrentTask("the volcano");
        if (CrimsonReputationMacroFeature.currentCounter >= 5) {
            macro.skipForToday(CrimsonQuestCategory.FISHING.getLabel(), "The Blazing Volcano was erupting in 5 lobbies in a row");
            return;
        }
        CrimsonReputationMacroFeature.currentCounter++;
        String volcanoReason = VolcanoStateTracker.INSTANCE.hasVolcanoStateNow()
            ? "The Blazing Volcano is erupting (" + VolcanoStateTracker.INSTANCE.getLabel() + ")"
            : "Burned to death in the Blazing Volcano";
        NebulaChatLogger.logText(macro.getMacroName(), volcanoReason + ", lobby swap " + CrimsonReputationMacroFeature.currentCounter + " of 5");
        NebulaChatLogger.processText(macro.getMacroName(), volcanoReason + ", swapping lobbies");
        CrimsonReputationMacroFeature.secondaryActive = false;
        SkyblockMacroBase.swapLobbyWithDefaults(macro, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
    }

    public static void finishDailyRun(CrimsonReputationMacroFeature macro) {
        List<String> remaining = macro.getItems();
        String message = remaining.isEmpty()
            ? "Every quest is done for today."
            : KotlinStdlib.joinToString(remaining, ", ", "Left for you: ", null, 0, null, null, 60);
        if (message == null) {
            message = "Every quest is done for today.";
        }
        NebulaChatLogger.logText(macro.getMacroName(), "Finished: " + message);
        NebulaChatLogger.processTextAlternate(macro.getMacroName(), message);
        DesktopNotificationService.INSTANCE.processText(macro.getMacroName(), message);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.AUTOMATION);
    }

    public static void verifyClaimedQuests(CrimsonReputationMacroFeature macro) {
        for (CrimsonFactionQuest quest : CrimsonReputationMacroFeature.items) {
            CrimsonFactionQuest current = (CrimsonFactionQuest) FactionQuestTracker.INSTANCE.getCacheMap().get(quest.getCategory());
            if (current != null && current.getStage() == FactionQuestStatus.COLLECTED) {
                NebulaChatLogger.logText(macro.getMacroName(), "The Town Board paid " + quest.getText() + ": " + quest.getName());
                continue;
            }
            Integer prevTries = CrimsonReputationMacroFeature.primaryCacheMap.get(quest.getText());
            int tries = (prevTries != null ? prevTries : 0) + 1;
            CrimsonReputationMacroFeature.primaryCacheMap.put(quest.getText(), tries);
            NebulaChatLogger.logText(
                macro.getMacroName(),
                "The Town Board didn't pay " + quest.getText() + ", try " + tries + " of 2: it was " + quest + " and is " + current
            );
            if (tries >= 2) {
                macro.skipForToday(quest.getText(), "The Town Board wouldn't take it");
            }
        }
        CrimsonReputationMacroFeature.items = CollectionsKt.emptyList();
    }

    public static void handleAwayMiniboss(CrimsonReputationMacroFeature macro, CrimsonMinibossType boss) {
        LobbyCooldownTimers timers = CrimsonReputationMacroFeature.cacheMap.get(boss);
        int maxWaitMinutes = macro.getMaxBossWaitValue().intValue();
        if (timers == null) {
            timers = new LobbyCooldownTimers(
                CrimsonReputationMacroFeature.ACTIVE_SESSION_DURATION,
                DurationKt.toDuration(maxWaitMinutes, DurationUnit.MINUTES)
            );
            timers.getActiveCooldownTimer().reset();
            CrimsonReputationMacroFeature.cacheMap.put(boss, timers);
        }
        if (CooldownTimer.hasElapsedWithDefaults(timers.getActiveCooldownTimer(), false, 1, null)) {
            CrimsonReputationMacroFeature.cacheMap.remove(boss);
            macro.skipForToday(boss.getLabel(), "It wasn't there for " + maxWaitMinutes + " minutes");
            return;
        }
        timers.getCooldownTimer().reset();
        String retryIn = KotlinStdlib.durationToString(CrimsonReputationMacroFeature.ACTIVE_SESSION_DURATION);
        String elapsed = KotlinStdlib.durationToString(timers.getActiveCooldownTimer().getElapsedDuration());
        NebulaChatLogger.logText(
            macro.getMacroName(),
            boss.getLabel() + " is away, looking again in " + retryIn + ", away for " + elapsed + " of " + maxWaitMinutes + " minutes"
        );
    }

    public static void onQuestCompleted(CrimsonReputationMacroFeature macro, CrimsonQuestTask task) {
        NebulaChatLogger.logText(macro.getMacroName(), "Done: " + task.getStatusText() + ", at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
        if (task instanceof FactionTownBoardStep) {
            CrimsonReputationMacroFeature.active = true;
            verifyClaimedQuests(macro);
        } else if (task instanceof FactionBossTask bossTask) {
            CrimsonReputationMacroFeature.activeCrimsonBoss = null;
            CrimsonReputationMacroFeature.crimsonBoss = null;
            CrimsonMinibossType boss = bossTask.getCrimsonBoss();
            String stateDesc = bossTask.isCurrentActive() ? "away" : "there, taken as paid for today";
            NebulaChatLogger.logText(macro.getMacroName(), boss.getLabel() + " was " + stateDesc);
            if (bossTask.isCurrentActive()) {
                handleAwayMiniboss(macro, boss);
            } else {
                CrimsonReputationMacroFeature.cacheMap.remove(boss);
                FactionQuestTracker.INSTANCE.setCrimsonMinibossType(boss);
            }
        } else if (task instanceof FactionLoadoutSwapStep swapStep) {
            CrimsonReputationMacroFeature.counter = swapStep.getCounter();
        } else if (task instanceof FactionNpcQuestTask npcTask) {
            String cooldownText = KotlinStdlib.durationToString(npcTask.getCooldownDuration());
            NebulaChatLogger.logText(macro.getMacroName(), "Leaving " + npcTask.getQuestNpc().getLabel() + " alone for " + cooldownText);
            CrimsonFactionProgressStore.INSTANCE.processAVORIUSEnum(npcTask.getQuestNpc(), npcTask.getCooldownDuration());
        }
        CrimsonReputationMacroFeature.factionTask = null;
        macro.transitionTo(CrimsonReputationMacroFeature.MacroState.SELECT);
    }

    public static void onQuestFailed(CrimsonReputationMacroFeature macro, CrimsonQuestTask task, String reason) {
        String location = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Failed: " + task.getStatusText() + ": " + reason + ", at " + location + ", it blocks " + task.getSubStatus()
        );
        if (task instanceof FactionBossTask bossTask && bossTask.isPendingActive()) {
            cleanupAndReturnToSelect(macro, bossTask);
            return;
        }
        String subStatus = task.getSubStatus();
        if (subStatus == null) {
            macro.stopWithError(task.getStatusText() + " failed: " + reason);
            return;
        }
        macro.skipForToday(subStatus, reason);
        cleanupAndReturnToSelect(macro, task);
    }

    private static void cleanupAndReturnToSelect(CrimsonReputationMacroFeature macro, CrimsonQuestTask task) {
        task.cleanup();
        CrimsonReputationMacroFeature.factionTask = null;
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        macro.transitionTo(CrimsonReputationMacroFeature.MacroState.SELECT);
    }

    public static void onPlayerDeathInChat(CrimsonReputationMacroFeature macro) {
        String taskDesc = currentTaskLabel();
        CrimsonMinibossType boss = CrimsonReputationMacroFeature.crimsonBoss;
        if (boss == null) {
            NebulaChatLogger.logText(
                macro.getMacroName(),
                "Died with no boss fight under way, " + taskDesc + " in " + CrimsonReputationMacroFeature.macroState
            );
            return;
        }
        Integer prevDeaths = CrimsonReputationMacroFeature.activeCacheMap.get(boss);
        int deaths = (prevDeaths != null ? prevDeaths : 0) + 1;
        CrimsonReputationMacroFeature.activeCacheMap.put(boss, deaths);
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Died to " + boss.getLabel() + ", death " + deaths + ", " + taskDesc + " in " + CrimsonReputationMacroFeature.macroState
        );
        String countText = deaths == 1 ? "once" : deaths + " times";
        NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Died to " + boss.getLabel() + " " + countText + ", going back for it");
        CrimsonReputationMacroFeature.activeCrimsonBoss = boss;
    }

    public static String currentTaskLabel() {
        CrimsonQuestTask task = CrimsonReputationMacroFeature.factionTask;
        if (task != null && task.getStatusText() != null) {
            return task.getStatusText();
        }
        return "no objective";
    }

    public static void logPeriodicHeartbeat(CrimsonReputationMacroFeature macro, LocalPlayer player) {
        int selectedSlot = player.getInventory().getSelectedSlot() + 1;
        String heldItem = NebulaRuntime.parseTextSecondary(player.getMainHandItem().getHoverName().getString());
        int health = (int) player.getHealth();
        int maxHealth = (int) player.getMaxHealth();
        NebulaChatLogger.logText(
            macro.getMacroName(),
            CrimsonReputationMacroFeature.macroState + ", " + currentTaskLabel()
                + ", at " + PlayerLocationFormatter.INSTANCE.getNoPlayer()
                + ", on ground " + player.onGround()
                + ", slot " + selectedSlot + " " + heldItem
                + ", menu " + SkyBlockMenuHelper.INSTANCE.getTextAlt()
                + ", path " + PathfindingEngine.INSTANCE.hasPathfindingEngine()
                + ", combat " + FireVeilController.INSTANCE.isRunning()
                + ", bazaar " + BazaarAutomationManager.INSTANCE.isRunning()
                + ", health " + health + "/" + maxHealth
                + ", pause " + macro.getPauseReason()
        );
    }

    public static void logStartupDiagnostics(CrimsonReputationMacroFeature macro) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        String name = macro.getMacroName();
        NebulaChatLogger.logText(
            name,
            "Started at " + PlayerLocationFormatter.INSTANCE.getNoPlayer()
                + ": faction " + FactionQuestTracker.INSTANCE.getCrimsonFaction()
                + " (saved " + CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum() + ")"
                + ", reputation " + FactionQuestTracker.INSTANCE.getCount()
                + ", day " + CrimsonReputationMacroFeature.activeCounter
                + ", tab lists the quests " + FactionQuestTracker.INSTANCE.isActive()
                + " (unknown one " + FactionQuestTracker.INSTANCE.isCurrentActive() + ")"
                + ", volcano " + VolcanoStateTracker.INSTANCE.getLabel()
        );
        NebulaChatLogger.logText(name, "Quests: " + FactionQuestTracker.INSTANCE.getCacheMap().values());
        logStartupSettings(macro);
        logStartupSavedAndGear(name, player);
    }

    private static void logStartupSettings(CrimsonReputationMacroFeature macro) {
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Settings: fetch " + macro.isFetchQuestsEnabled() + " (max " + macro.getMaxFetchCostValue() + ")"
                + ", dojo " + macro.isDojoQuestsEnabled()
                + ", rescue " + macro.isRescueMissionsEnabled()
                + ", fishing " + macro.isFishingQuestsEnabled()
                + " (loadout " + macro.getFishingLoadoutValue() + ", timeout " + macro.getFishingTimeoutValue() + ")"
                + ", fight loadout " + macro.getFightLoadoutValue()
                + ", weapon slot " + macro.getFightWeaponSlotValue()
                + ", combat type " + macro.getFightCombatTypeValue()
                + ", boss quests " + macro.isBossQuestsEnabled()
                + ", daily bosses " + macro.isDailyBossesEnabled() + " (max wait " + macro.getMaxBossWaitValue() + ")"
                + ", gifts " + macro.isNpcGiftsEnabled() + " (max " + macro.getMaxGiftCostValue() + ")"
                + ", toy hunt " + macro.isToyHuntEnabled() + " (timeout " + macro.getToyHuntTimeoutValue() + ")"
                + ", duels " + macro.isDuelsEnabled()
        );
    }

    private static void logStartupSavedAndGear(String macroName, LocalPlayer player) {
        StashedKit savedKit = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
        String toyMob = CrimsonFactionProgressStore.INSTANCE.getText();
        String npcWaits = KotlinStdlib.joinToString(
            CrimsonFetchNpc.getEntries(),
            null,
            null,
            null,
            0,
            null,
            (Function1) npc -> CrimsonReputationMacroFeature.formatCharSequence((CrimsonFetchNpc) npc),
            31
        );
        List<String> paidBosses = new ArrayList<>();
        for (CrimsonMinibossType boss : CrimsonMinibossType.values()) {
            if (FactionQuestTracker.INSTANCE.hasCrimsonMinibossType(boss)) {
                paidBosses.add(boss.getLabel());
            }
        }
        NebulaChatLogger.logText(
            macroName,
            "Saved: kit " + savedKit + ", toy mob " + toyMob + ", NPC waits " + npcWaits + ", bosses paid today " + paidBosses
        );
        String hotbarText = KotlinStdlib.joinToString(
            new IntRange(0, 8),
            null,
            null,
            null,
            0,
            null,
            (Function1) idx -> CrimsonReputationMacroFeature.formatCharSequence(player, KotlinReflectBridge.unboxInt(idx)),
            31
        );
        String armorText = KotlinStdlib.joinToString(
            CrimsonReputationMacroFeature.ACTIVE_ITEMS,
            null,
            null,
            null,
            0,
            null,
            (Function1) slot -> CrimsonReputationMacroFeature.formatCharSequenceAlt(player, (EquipmentSlot) slot),
            31
        );
        NebulaChatLogger.logText(macroName, "Hotbar: " + hotbarText);
        NebulaChatLogger.logText(macroName, "Armor: " + armorText);
    }
}
