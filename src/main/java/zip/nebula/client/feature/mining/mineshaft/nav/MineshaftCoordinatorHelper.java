package zip.nebula.client.feature.mining.mineshaft.nav;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.core.InterruptActivity;
import zip.nebula.client.feature.mining.core.StepActivity;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftColdEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEmergencyReason;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftController;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCrystalType;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftExitReason;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseCount;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseKeyStorageScanner;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftKeyInventorySnapshot;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftStorageKeyPlan;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanDecision;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanScheduler;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPlan;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionTracker;
import zip.nebula.client.feature.mining.mineshaft.step.AbstractMineshaftStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepContext;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepOutcome;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
final class MineshaftCoordinatorHelper {

    private MineshaftCoordinatorHelper() {
    }

    static void startNewMineshaftRun(
            MineshaftCoordinatorFeature feature,
            String hostMacroName,
            Function2 completionCallback) {
        MineshaftCoordinatorFeature.applyWithDefaults(feature, null, 1, null);
        MineshaftFailsafeGuard.INSTANCE.reset();
        ShaftFacts shaftFacts = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        MineshaftController controller = new MineshaftController(EnterMineshaftsFeature.INSTANCE.getItems());
        controller.getMineshaftTracker().setPreferredMineSlot(feature.resolveCount());
        MineshaftCoordinatorFeature.secondaryEntry = new StateSnapshot(
                controller,
                hostMacroName,
                completionCallback,
                shaftFacts.getTick(),
                shaftFacts);
        Object shaftDisplay = shaftFacts.getCode() != null ? shaftFacts.getCode() : "a shaft";
        String hostSuffix = hostMacroName != null ? ", hosted by the " + hostMacroName : "";
        NebulaChatLogger.logText(
                "Mineshaft",
                "Run started in " + shaftDisplay + " at Cold " + shaftFacts.getCold() + hostSuffix);
    }

    static void handleStoppedDecision(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            MineshaftPlanDecision decision,
            ShaftFacts shaftFacts,
            String stopLabel) {
        int stepCounter = feature.resolveCount(MineshaftCoordinatorFeature.altEntry);
        feature.updateSecondaryEntry();
        if (decision instanceof InterruptActivity interruptActivity) {
            stateSnapshot.setInterruptActivity(null);
            MineshaftCoordinatorFeature.SecondaryRunningState last =
                    (MineshaftCoordinatorFeature.SecondaryRunningState) CollectionsKt.lastOrNull(stateSnapshot.getItems());
            if (last == null || last.getSecondaryTimestamp() == null) {
                feature.updateEntry(
                        stateSnapshot,
                        "stopped",
                        StringsKt.removePrefix(stopLabel, "stopped "),
                        stepCounter,
                        shaftFacts);
                NebulaChatLogger.logText(
                        "Mineshaft",
                        feature.resolveTextExtra(interruptActivity.getKind()) + " " + stopLabel);
            }
        } else if (decision instanceof StepActivity stepActivity) {
            MineshaftCoordinatorFeature.RunningState runningState =
                    (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(stepActivity.getIndex());
            if (runningState != null && runningState.getSecondaryTimestamp() == null) {
                runningState.setText("stopped");
                runningState.setSecondaryTimestamp(shaftFacts.getTick());
                NebulaChatLogger.logText("Mineshaft", "Step " + stepActivity.getStep().getActionLabel() + " " + stopLabel);
            }
        }
    }

    static void showLeaveAlertTitle(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            ShaftFacts shaftFacts) {
        Long lastAlertTick = stateSnapshot.getSecondaryTimestamp();
        if (lastAlertTick != null && shaftFacts.getTick() - lastAlertTick < 100L) {
            return;
        }
        stateSnapshot.setSecondaryTimestamp(shaftFacts.getTick());
        String title = stateSnapshot.getEntry().getMineshaftTracker().getExitReason()
                == MineshaftEmergencyReason.LOW_HEALTH
                ? "Leave now, low health"
                : "Leave now, Cold " + shaftFacts.getCold();
        ScreenTitleManager.showTitleDefault(
                ScreenTitleManager.INSTANCE,
                feature,
                title,
                ScreenTitleManager.TitlePosition.ABOVE,
                100,
                0.0F,
                new Color(255, 90, 90).getRGB(),
                true,
                null,
                144,
                null);
    }

    static void handOffVanguardShaftToPlayer(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            StepActivity stepActivity,
            ShaftFacts shaftFacts) {
        stateSnapshot.setEnabled(true);
        stateSnapshot.setRunning(null);
        MineshaftCoordinatorFeature.RunningState runningState =
                (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(stepActivity.getIndex());
        if (runningState != null) {
            runningState.setText("your call");
            runningState.setSecondaryTimestamp(shaftFacts.getTick());
        }
        feature.updateMineshaft(
                "Vanguard Mineshaft: the macro stopped and the shaft is yours. "
                        + "Turn on Run Vanguard Shafts to have it run them.");
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MineshaftCoordinatorFeature.active = true;
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.AUTOMATION);
            MineshaftCoordinatorFeature.active = false;
        }
    }

    static Integer findPreferredMineSlot() {
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        List<Integer> matchingSlots = new ArrayList<>();
        for (Object item : new IntRange(0, 8)) {
            int idx = ((Number) item).intValue();
            String parsedName = NebulaRuntime.parseTextSecondary(inventory.getItem(idx).getHoverName().getString());
            if (NebulaRuntime.isCharSequenceAlt(parsedName, MiningMacroFeature.INSTANCE.getItemsSecondary(), true)) {
                matchingSlots.add(idx);
            }
        }
        List<Integer> candidates = filterGauntletIfConfigured(inventory, matchingSlots);
        int selected = inventory.getSelectedSlot();
        for (Integer slot : candidates) {
            if (slot == selected) {
                return slot;
            }
        }
        return (Integer) CollectionsKt.firstOrNull(candidates);
    }

    private static List<Integer> filterGauntletIfConfigured(Inventory inventory, List<Integer> matchingSlots) {
        if (!EnterMineshaftsFeature.INSTANCE.getGauntletKills()) {
            return matchingSlots;
        }
        List<Integer> nonGauntlet = new ArrayList<>();
        for (Integer slot : matchingSlots) {
            if (!Objects.equals(SkyBlockItemUtils.resolveText(inventory.getItem(slot)), "GEMSTONE_GAUNTLET")) {
                nonGauntlet.add(slot);
            }
        }
        return nonGauntlet.isEmpty() ? matchingSlots : nonGauntlet;
    }

    static Map collectPositiveLowercaseTierCounts(Map rawMap) {
        Map positive = new LinkedHashMap();
        for (Entry entry : (Iterable<Entry>) rawMap.entrySet()) {
            if (((Number) entry.getValue()).intValue() > 0) {
                positive.put(entry.getKey(), entry.getValue());
            }
        }
        Map result = new LinkedHashMap(MapsKt.mapCapacity(positive.size()));
        for (Entry entry : (Iterable<Entry>) positive.entrySet()) {
            String key = ((FrozenCorpseTier) entry.getKey()).getLabel().toLowerCase(Locale.ROOT);
            result.put(key, entry.getValue());
        }
        return result;
    }

    static Map computeSpentInventoryKeysByTier(StateSnapshot stateSnapshot) {
        MineshaftSessionTracker tracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        Set keys = MineshaftCorpseKeySelector.INSTANCE.getLookupMap().keySet();
        int cap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(keys, 10)), 16);
        Map result = new LinkedHashMap(cap);
        for (Object item : keys) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            int initial = intOrZero((Integer) tracker.getEntries().get(tier));
            int fetched = intOrZero((Integer) tracker.getEntriesMap().get(tier));
            int remaining = intOrZero((Integer) stateSnapshot.getSecondaryEntry().getKeys().get(tier));
            result.put(tier, Math.max(0, initial + fetched - remaining));
        }
        return result;
    }

    static Map computeRebuyableUsedKeysByTier(StateSnapshot stateSnapshot, Map spentMap) {
        HashMap lootedKeyMap = stateSnapshot.getEntry().getMineshaftTracker()
                .getCorpseInventoryTracker().getSecondaryEntriesMap();
        Set tiers = MineshaftCorpseKeySelector.INSTANCE.getItemSet();
        int cap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(tiers, 10)), 16);
        Map result = new LinkedHashMap(cap);
        for (Object item : tiers) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            int spent = intOrZero((Integer) spentMap.get(tier));
            int looted = intOrZero((Integer) lootedKeyMap.get(tier));
            int saved = intOrZero((Integer) stateSnapshot.getSecondaryEntry().getKeySaves().get(tier));
            result.put(tier, Math.min(spent, Math.max(0, looted - saved)));
        }
        return result;
    }

    private static int intOrZero(Integer value) {
        return value != null ? value : 0;
    }

    static void dispatchSchedulerContext(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            MineshaftStepContext stepContext,
            ShaftFacts shaftFacts) {
        if (Objects.equals(stepContext, MineshaftStepContext.IdleSpec.INSTANCE)) {
            return;
        }
        if (Objects.equals(stepContext, MineshaftStepContext.ContinueSpec.INSTANCE)) {
            feature.updateAltEntryAlt(stateSnapshot, shaftFacts);
        } else if (stepContext instanceof MineshaftStepContext.Start startCtx) {
            feature.updateEntryAlt(stateSnapshot, startCtx.getActivity(), shaftFacts);
        } else if (stepContext instanceof MineshaftStepContext.StopThenStart swapCtx) {
            String stopLabel = resolveStopThenStartLabel(feature, stateSnapshot, swapCtx, shaftFacts);
            feature.updateAltEntry(stateSnapshot, swapCtx.getStop(), shaftFacts, stopLabel);
            feature.updateEntryAlt(stateSnapshot, swapCtx.getStart(), shaftFacts);
        } else if (stepContext instanceof MineshaftStepContext.Stop stopCtx) {
            feature.updateAltEntry(stateSnapshot, stopCtx.getActivity(), shaftFacts, "stopped for the emergency warp");
        } else if (Objects.equals(stepContext, MineshaftStepContext.WarpSpec.INSTANCE)) {
            feature.updateEntrySecondary(stateSnapshot, shaftFacts);
        } else if (Objects.equals(stepContext, MineshaftStepContext.AlertSpec.INSTANCE)) {
            feature.updateEntry(stateSnapshot, shaftFacts);
        } else if (stepContext instanceof MineshaftStepContext.End endCtx) {
            feature.updateAltEntryAlt(stateSnapshot, endCtx.getOutcome(), shaftFacts, true);
        } else {
            throw new NoWhenBranchMatchedException();
        }
    }

    private static String resolveStopThenStartLabel(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            MineshaftStepContext.StopThenStart swapCtx,
            ShaftFacts shaftFacts) {
        if (!(swapCtx.getStop() instanceof InterruptActivity)) {
            return "stopped";
        }
        if (MineshaftPlanScheduler.INSTANCE.canHandleEntry(swapCtx.getStart())) {
            return "stopped for the Leave";
        }
        MineshaftCoordinatorFeature.SecondaryRunningState lastInterrupt =
                (MineshaftCoordinatorFeature.SecondaryRunningState) CollectionsKt.lastOrNull(stateSnapshot.getItems());
        long startTick = lastInterrupt != null ? lastInterrupt.getTimestamp() : shaftFacts.getTick();
        double elapsedSec = NebulaRuntime.computeDistance(feature.resolveAmount(shaftFacts.getTick() - startTick), 1);
        return "capped after " + elapsedSec + " s";
    }

    static String formatExitRunSummary(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            MineshaftExitReason exitReason,
            ShaftFacts shaftFacts,
            String shaftLabel,
            Map corpseCountsByTier,
            Map spentKeysByTier) {
        String exitPhrase = formatExitReasonPhrase(stateSnapshot, exitReason, shaftFacts);
        int totalLooted = 0;
        int totalTab = 0;
        for (Object item : corpseCountsByTier.values()) {
            CorpseCount cc = (CorpseCount) item;
            totalLooted += cc.getLooted();
            totalTab += cc.getTab();
        }
        String inventoryKeysNote = formatFetchedKeysRemainingNote(stateSnapshot);
        double elapsedSeconds = feature.resolveAmount(shaftFacts.getTick() - stateSnapshot.getTimestamp());
        String durationFormatted = String.format(Locale.ROOT, "%.1f", elapsedSeconds);
        String unreboughtNote = feature.findText(
                stateSnapshot,
                feature.resolveEntries(stateSnapshot, spentKeysByTier));
        return shaftLabel + ": " + exitPhrase + ", " + totalLooted + "/" + totalTab
                + " corpses looted, " + durationFormatted + " s" + inventoryKeysNote + unreboughtNote;
    }

    private static String formatExitReasonPhrase(
            StateSnapshot stateSnapshot,
            MineshaftExitReason exitReason,
            ShaftFacts shaftFacts) {
        return switch (exitReason) {
            case ROPE -> String.format(
                    Locale.ROOT,
                    "left by rope, +%,d Glacite Powder",
                    shaftFacts.getBonusPowder());
            case WARP -> stateSnapshot.getCount() > 0
                    && stateSnapshot.getEntry().getMineshaftTracker().getExitReason()
                            == MineshaftEmergencyReason.NO_ROPE
                    ? "warped out (no Ascension Rope), no exit bonus"
                    : "warped out, no exit bonus";
            case DEATH -> "died";
            case KICKED -> "kicked while leaving";
            case STOPPED -> "stopped inside";
        };
    }

    private static String formatFetchedKeysRemainingNote(StateSnapshot stateSnapshot) {
        MineshaftSessionTracker tracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        Map positiveFetched = new LinkedHashMap();
        for (Entry entry : (Iterable<Entry>) tracker.getEntriesMap().entrySet()) {
            if (((Number) entry.getValue()).intValue() > 0) {
                positiveFetched.put(entry.getKey(), entry.getValue());
            }
        }
        Set keys = positiveFetched.keySet();
        boolean stayInInventory = stateSnapshot.getText() == null
                || stateSnapshot.isEnabled()
                || tracker.getAltEntriesMap().isEmpty();
        if (!stayInInventory || keys.isEmpty()) {
            return "";
        }
        String sources = KotlinStdlib.joinToString(
                tracker.getSecondaryTrackedSet(),
                null,
                null,
                null,
                0,
                null,
                null,
                63);
        String counts = KotlinStdlib.joinToString(
                keys,
                null,
                null,
                null,
                0,
                null,
                (Function1) tier -> MineshaftCoordinatorFeature.resolveText(stateSnapshot, (FrozenCorpseTier) tier),
                31);
        return ", the keys taken from " + sources + " stay in your inventory (" + counts + ")";
    }

    static void tickActiveStepAndHandleOutcome(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            ShaftFacts shaftFacts) {
        AbstractMineshaftStep activeStep = MineshaftCoordinatorFeature.altEntry;
        if (activeStep == null) {
            return;
        }
        MineshaftStepOutcome outcome = activeStep.tickTask();
        stateSnapshot.setRunning(outcome);
        if (outcome == MineshaftStepOutcome.RUNNING) {
            return;
        }
        activeStep.stopTask();
        String rawReason = activeStep.getStatusReason();
        String reasonOrNull = rawReason.isEmpty() ? null : rawReason;
        InterruptActivity interrupt = stateSnapshot.getInterruptActivity();
        if (interrupt == null) {
            StepActivity stepActivity = stateSnapshot.getStepActivity();
            if (stepActivity != null) {
                MineshaftCoordinatorFeature.INSTANCE.updateEntryAlt(
                        stateSnapshot,
                        stepActivity,
                        outcome,
                        reasonOrNull,
                        shaftFacts);
            }
            return;
        }
        String lowerOutcome = outcome.name().toLowerCase(Locale.ROOT);
        feature.updateEntry(stateSnapshot, lowerOutcome, reasonOrNull, feature.resolveCount(activeStep), shaftFacts);
        String roleTitle = feature.resolveTextExtra(interrupt.getKind());
        String suffix = reasonOrNull != null ? ": " + reasonOrNull : "";
        NebulaChatLogger.logText("Mineshaft", roleTitle + " " + lowerOutcome + suffix);
    }

    static String formatUnreboughtKeysSuffix(StateSnapshot stateSnapshot, Map usedMap) {
        Map positive = new LinkedHashMap();
        for (Entry entry : (Iterable<Entry>) usedMap.entrySet()) {
            if (((Number) entry.getValue()).intValue() > 0) {
                positive.put(entry.getKey(), entry.getValue());
            }
        }
        if (positive.isEmpty()) {
            return "";
        }
        boolean hostedRun = stateSnapshot.getText() != null && !stateSnapshot.isEnabled();
        if (hostedRun && EnterMineshaftsFeature.INSTANCE.getRebuyKeysUpTo().doubleValue() > 0.0) {
            return "";
        }
        String joined = KotlinStringUtils.joinToString(
                positive.entrySet(),
                " and ",
                (Function1) entry -> MineshaftCoordinatorFeature.resolveKey((Entry) entry));
        String why = hostedRun ? "Rebuy Used Keys Up To is 0" : "only a Mining Macro run rebuys";
        return ", used " + joined + ", not rebought (" + why + ")";
    }

    static MineshaftKeyInventorySnapshot buildKeyInventorySnapshot(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            Map spentMap) {
        MineshaftSessionTracker tracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        Map rebuyable = feature.resolveEntries(stateSnapshot, spentMap);
        Set fetchedTiers = CollectionsKt.toSet(tracker.getEntriesMap().keySet());
        Map backpackMap = new HashMap(tracker.getAltEntriesMap());
        String joinedSources = KotlinStdlib.joinToString(
                tracker.getSecondaryTrackedSet(),
                null,
                null,
                null,
                0,
                null,
                null,
                63);
        String sourcesOrNull = joinedSources.isEmpty() ? null : joinedSources;
        return new MineshaftKeyInventorySnapshot(rebuyable, fetchedTiers, backpackMap, sourcesOrNull);
    }

    static void handlePlanChange(
            MineshaftCoordinatorFeature feature,
            StateSnapshot stateSnapshot,
            MineshaftRunPlan previousPlan,
            boolean initialPlan,
            ShaftFacts shaftFacts) {
        MineshaftRunPlan currentPlan = stateSnapshot.getEntry().getMineshaftPlan();
        if (currentPlan == null || currentPlan == stateSnapshot.getAltEntry()) {
            return;
        }
        stateSnapshot.setAltEntry(currentPlan);
        if (!stateSnapshot.isFallbackEnabled()) {
            MineshaftCode code = shaftFacts.getCode();
            MineshaftCrystalType shaftType = code != null ? code.getShaftType() : null;
            if (shaftType == MineshaftCrystalType.VANGUARD && !Objects.equals(currentPlan.getName(), "Alert")) {
                stateSnapshot.setFallbackEnabled(true);
                feature.updateMineshaft("Vanguard Mineshaft: running it like any other shaft.");
            }
        }
        String prevName = previousPlan != null ? previousPlan.getName() : null;
        if (Objects.equals(currentPlan.getName(), prevName)
                && currentPlan.getSteps().size() != previousPlan.getSteps().size()) {
            return;
        }
        logSelectedPlan(stateSnapshot, currentPlan, initialPlan, shaftFacts);
        feature.updateEntrySecondary(stateSnapshot, currentPlan, shaftFacts);
    }

    private static void logSelectedPlan(
            StateSnapshot stateSnapshot,
            MineshaftRunPlan plan,
            boolean initialPlan,
            ShaftFacts shaftFacts) {
        String tabCorpsesJoined = KotlinStdlib.joinToString(
                shaftFacts.getTabCorpses(),
                null,
                null,
                null,
                0,
                null,
                (Function1) tab -> MineshaftCoordinatorFeature.resolveTextAlt((TabCorpse) tab),
                31);
        String tabDisplay = tabCorpsesJoined.isEmpty() ? "none" : tabCorpsesJoined;
        String prefix = !initialPlan && stateSnapshot.getEntry().getMineshaftTracker().isPlanReevaluated()
                ? "Re-evaluated"
                : "Plan";
        Object shaftCode = shaftFacts.getCode() != null ? shaftFacts.getCode() : "an unknown shaft";
        String stepsJoined = KotlinStringUtils.joinToString(
                plan.getSteps(),
                " > ",
                (Function1) action -> MineshaftCoordinatorFeature.resolveTextEntry((MineshaftStepAction) action));
        NebulaChatLogger.logText(
                "Mineshaft",
                prefix + " for " + shaftCode + ": " + plan.getName()
                        + " (" + plan.getRule() + "), tab corpses " + tabDisplay + ", steps " + stepsJoined);
    }

    static void triggerEmergencyWarp(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        stateSnapshot.setCount(stateSnapshot.getCount() + 1);
        NebulaChatLogger.valueWithDefaults("/warp camp", false, 2, null);
        MineshaftEmergencyReason exitReason = stateSnapshot.getEntry().getMineshaftTracker().getExitReason();
        String suffix = "";
        if (exitReason == MineshaftEmergencyReason.LEAVE_FAILED) {
            suffix = ", the rope failed";
        } else if (exitReason == MineshaftEmergencyReason.NO_ROPE) {
            suffix = ", no Ascension Rope";
        }
        NebulaChatLogger.logText(
                "Mineshaft",
                "Emergency warp " + stateSnapshot.getCount() + " at Cold " + shaftFacts.getCold() + suffix);
    }

    static String formatLeaveReasonDescription(MineshaftController controller, ShaftFacts shaftFacts) {
        MineshaftEmergencyReason exitReason = controller.getMineshaftTracker().getExitReason();
        if (exitReason == null) {
            return formatDefaultLeaveDescription(controller, shaftFacts);
        }
        return switch (exitReason) {
            case LEAVE_AT -> {
                double projected = NebulaRuntime.computeDistance(
                        MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts),
                        1);
                yield "projected " + projected + ", Leave At " + controller.getMineshaftRoom().getLeaveAtCold();
            }
            case EXPOSED -> {
                int threatCold = 0;
                for (Object item : controller.getMineshaftTracker().getExposedThreats()) {
                    MineshaftMobFact mob = (MineshaftMobFact) item;
                    threatCold += MineshaftMobThreatEvaluator.INSTANCE.estimateColdDamageOverWindow(mob.getKind());
                }
                double projected = NebulaRuntime.computeDistance(
                        MineshaftColdEvaluator.INSTANCE.projectColdWithMobExposure(shaftFacts, threatCold),
                        1);
                yield "exposed " + projected + " with threat " + threatCold;
            }
            case LOW_HEALTH -> "low health";
            case LITTLEFOOT -> "the Littlefoot fight was given up next to an angered Littlefoot";
            default -> formatDefaultLeaveDescription(controller, shaftFacts);
        };
    }

    private static String formatDefaultLeaveDescription(MineshaftController controller, ShaftFacts shaftFacts) {
        if (controller.getMineshaftTracker().getLeaveAttempts() > 1) {
            return "trying the rope again";
        }
        double projected = NebulaRuntime.computeDistance(
                MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts),
                1);
        return "the plan is done, projected " + projected;
    }

    static void notifyMissingStorageKeysForPlan(
            StateSnapshot stateSnapshot,
            MineshaftRunPlan plan,
            ShaftFacts shaftFacts) {
        MineshaftCode code = shaftFacts.getCode();
        MineshaftCrystalType shaftType = code != null ? code.getShaftType() : null;
        boolean eligible = !stateSnapshot.isAltEnabled()
                && EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses()
                && shaftType != null
                && stateSnapshot.getEntry().getMineshaftRoom().getKeyCorpseFamilies().contains(shaftType);
        if (!eligible) {
            return;
        }
        MineshaftStorageKeyPlan storageState = CorpseKeyStorageScanner.INSTANCE.getState();
        if (storageState == null || !storageState.isEnabled()) {
            return;
        }
        Set<FrozenCorpseTier> plannedTiers = collectPlannedLootTiers(plan.getSteps());
        List<FrozenCorpseTier> skippedTiers = collectUnplannedKeyCorpseTiers(shaftFacts.getTabCorpses(), plannedTiers);
        if (skippedTiers.isEmpty()) {
            return;
        }
        stateSnapshot.setAltEnabled(true);
        String keyNames = KotlinStringUtils.joinToString(
                skippedTiers,
                " or ",
                (Function1) tier -> MineshaftCoordinatorFeature.resolveTextSecondary((FrozenCorpseTier) tier));
        String corpseLabels = KotlinStringUtils.joinToString(
                skippedTiers,
                " and ",
                (Function1) tier -> MineshaftCoordinatorFeature.resolveText((FrozenCorpseTier) tier));
        NebulaChatLogger.processTextPrimary(
                "Mineshaft",
                "No " + keyNames + " left in storage, the " + corpseLabels + " corpses stay.");
    }

    private static Set<FrozenCorpseTier> collectPlannedLootTiers(List steps) {
        List collected = new ArrayList();
        for (Object item : steps) {
            CollectionsKt.addAll(collected, extractStepLootTypes((MineshaftStepAction) item));
        }
        return CollectionsKt.toSet(collected);
    }

    private static Iterable extractStepLootTypes(MineshaftStepAction action) {
        if (action instanceof MineshaftStepAction.Loot lootAction && lootAction.getTypes() != null) {
            return lootAction.getTypes();
        }
        if (action instanceof MineshaftStepAction.Sweep sweepAction) {
            return sweepAction.getTypes();
        }
        return SetsKt.emptySet();
    }

    private static List<FrozenCorpseTier> collectUnplannedKeyCorpseTiers(
            Iterable tabCorpses,
            Set<FrozenCorpseTier> plannedTiers) {
        List<FrozenCorpseTier> tiers = new ArrayList<>();
        for (Object item : tabCorpses) {
            TabCorpse corpse = (TabCorpse) item;
            FrozenCorpseTier type = corpse.getType();
            if (!corpse.isLooted()
                    && MineshaftCorpseKeySelector.INSTANCE.getLookupMap().containsKey(type)
                    && !plannedTiers.contains(type)) {
                tiers.add(type);
            }
        }
        return CollectionsKt.distinct(tiers);
    }

    static boolean hasNonZeroValue(Collection values) {
        for (Object item : values) {
            if (((Number) item).intValue() != 0) {
                return true;
            }
        }
        return false;
    }
}
