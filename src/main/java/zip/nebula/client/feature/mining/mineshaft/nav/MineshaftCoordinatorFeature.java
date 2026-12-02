package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.core.InterruptActivity;
import zip.nebula.client.feature.mining.core.StepActivity;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootRecord;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatRole;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftController;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftExitReason;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHudRenderer;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftRecord;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftKeyInventorySnapshot;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanDecision;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanScheduler;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPlan;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionTracker;
import zip.nebula.client.feature.mining.mineshaft.step.AbstractMineshaftStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftDefendStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftLittlefootStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepContext;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepOutcome;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftSweepDefendStep;
import zip.nebula.client.feature.mining.vein.route.MineRecord;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class MineshaftCoordinatorFeature implements FeatureBase, SettingsOwner {

    public static final MineshaftCoordinatorFeature INSTANCE = new MineshaftCoordinatorFeature();
    public static final HealingPolicy healingPolicy = new HealingPolicy(0.9, 0.5);
    public static final WorldCachingHudFeature.ChunkBounds entry =
            new WorldCachingHudFeature.ChunkBounds(-14, -14, -6, -9);
    public static final SettingCategory settingGroup = EnterMineshaftsFeature.INSTANCE.getSettingCategory();
    public static final Role requiredRole = Role.Beta;
    public static final List ITEMS = CollectionsKt.listOf(new HudPanelEntry(
            "mineshaft",
            "Mineshaft",
            MineshaftCoordinatorFeature::shouldCoordinatorReady,
            MineshaftCoordinatorFeature::shouldCoordinatorReadySecondary,
            MineshaftCoordinatorFeature.HudContentHolder.INSTANCE.getComposableContent()));

    public static StateSnapshot secondaryEntry;
    public static AbstractMineshaftStep altEntry;
    public static boolean active;
    public static MineshaftSessionTracker mineshaftSessionTracker;
    public static int count;
    public static int secondaryCount;
    public static String TEXT = "";
    public static MineshaftKeyInventorySnapshot mineshaftKeyInventory;
    public static int altCount;

    @Subscribe(priority = 2147483646)
    public final void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
        this.updateAltEntry(continueAttack);
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (secondaryEntry != null && !secondaryEntry.isEnabled() && !active) {
            this.setSecondaryEntry(
                    MineshaftCorpseDetector.INSTANCE.isEnabled()
                            ? MineshaftExitReason.DEATH
                            : MineshaftExitReason.STOPPED);
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        MineshaftController controller = this.getSecondaryEntry();
        MineshaftRunState tracker = controller != null ? controller.getMineshaftTracker() : null;
        if (tracker == null) {
            return;
        }
        MineshaftCoordinatorFeature.DefendStopResolver.INSTANCE.updateBlockPos(changed.getPos(), tracker);
        MineshaftSessionState voxelState = tracker.getFossilTracker().getClientClass();
        if (voxelState != null) {
            BlockPos pos = changed.getPos();
            voxelState.processCount(pos.getX(), pos.getY(), pos.getZ(), changed.getNewState());
        }
    }

    @Subscribe(priority = -1)
    public final void onStart(ClientTickEvent.Start start) {
        MineshaftCoordinatorTasks.onStart(this, start);
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if ((activeMacro == null || !activeMacro.isPaused()) && altEntry != null) {
            altEntry.clearPendingWait();
        }
    }

    @Subscribe(priority = 2147483646)
    public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        this.updateAltEntry(startAttack);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (secondaryEntry != null && altEntry != null) {
            String raw = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            altEntry.onChatMessage(StringsKt.trim(raw).toString());
        }
    }

    Map resolveEntries(StateSnapshot stateSnapshot) {
        return MineshaftCoordinatorTasks.resolveEntries(this, stateSnapshot);
    }

    void updateAltEntry(
            StateSnapshot stateSnapshot,
            MineshaftPlanDecision decision,
            ShaftFacts shaftFacts,
            String stopLabel) {
        MineshaftCoordinatorHelper.handleStoppedDecision(this, stateSnapshot, decision, shaftFacts, stopLabel);
    }

    public final int getSecondaryCount() {
        return secondaryCount;
    }

    void updateAltEntry(StateSnapshot stateSnapshot, boolean paused) {
        if (paused == stateSnapshot.isSecondaryEnabled()) {
            return;
        }
        stateSnapshot.setSecondaryEnabled(paused);
        AbstractMineshaftStep step = altEntry;
        if (step == null) {
            return;
        }
        if (paused) {
            step.stopTask();
        } else if (stateSnapshot.getRunning() == MineshaftStepOutcome.RUNNING) {
            step.resetTask();
        }
    }

    boolean canHandleEntry(StateSnapshot stateSnapshot, Map spentMap) {
        MineshaftSessionTracker tracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        if (!stateSnapshot.getEntry().getMineshaftRoom().getKeyCorpseFamilies().isEmpty()
                || !tracker.getEntriesMap().isEmpty()) {
            return true;
        }
        return MineshaftCoordinatorHelper.hasNonZeroValue(spentMap.values())
                || !tracker.getSecondaryEntriesMap().isEmpty();
    }

    public static final boolean shouldCoordinatorReady() {
        return EnterMineshaftsFeature.INSTANCE.getShowHud();
    }

    public final MineshaftKeyInventorySnapshot getMineshaftKeyInventory() {
        return mineshaftKeyInventory;
    }

    Integer resolveCount() {
        return MineshaftCoordinatorHelper.findPreferredMineSlot();
    }

    public static final CharSequence resolveText(FrozenCorpseTier frozenCorpseTier) {
        return frozenCorpseTier.getLabel();
    }

    Map collectEntries(Map map) {
        return MineshaftCoordinatorHelper.collectPositiveLowercaseTierCounts(map);
    }

    public static final CharSequence resolveText(StateSnapshot stateSnapshot, FrozenCorpseTier frozenCorpseTier) {
        Integer intVal = (Integer) stateSnapshot.getSecondaryEntry().getKeys().get(frozenCorpseTier);
        return (intVal != null ? intVal : 0) + " " + frozenCorpseTier.getLabel().toLowerCase(Locale.ROOT);
    }

    Map resolveEntriesSecondary(StateSnapshot stateSnapshot) {
        return MineshaftCoordinatorHelper.computeSpentInventoryKeysByTier(stateSnapshot);
    }

    int resolveCount(AbstractMineshaftStep step) {
        if (step instanceof MineshaftDefendStep defendStep) {
            return defendStep.getAltCount();
        }
        if (step instanceof MineshaftLittlefootStep littlefootStep) {
            return littlefootStep.getDeferredCount();
        }
        return 0;
    }

    public final String resolveSecondaryEntry(int idx) {
        if (secondaryEntry == null) {
            return "";
        }
        MineshaftCoordinatorFeature.RunningState runningState =
                (MineshaftCoordinatorFeature.RunningState) secondaryEntry.getLookupMap().get(idx);
        if (runningState == null) {
            return "";
        }
        if (secondaryEntry.getInterruptActivity() != null) {
            StepActivity stepActivity = secondaryEntry.getStepActivity();
            if (stepActivity != null && idx == stepActivity.getIndex()) {
                return "running";
            }
        }
        String secondaryText = runningState.getSecondaryText();
        return secondaryText != null ? runningState.getText() + ": " + secondaryText : runningState.getText();
    }

    void updateEntry(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        MineshaftCoordinatorHelper.showLeaveAlertTitle(this, stateSnapshot, shaftFacts);
    }

    void updateEntry(StateSnapshot stateSnapshot, MineshaftStepContext stepContext, ShaftFacts shaftFacts) {
        MineshaftCoordinatorHelper.dispatchSchedulerContext(this, stateSnapshot, stepContext, shaftFacts);
    }

    String resolveText(
            StateSnapshot stateSnapshot,
            MineshaftExitReason exitReason,
            ShaftFacts shaftFacts,
            String shaftLabel,
            Map corpseCounts,
            Map spentKeys) {
        return MineshaftCoordinatorHelper.formatExitRunSummary(
                this,
                stateSnapshot,
                exitReason,
                shaftFacts,
                shaftLabel,
                corpseCounts,
                spentKeys);
    }

    void updateAltEntryAlt(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        MineshaftCoordinatorHelper.tickActiveStepAndHandleOutcome(this, stateSnapshot, shaftFacts);
    }

    public final HealingPolicy getHealingPolicy() {
        if (altEntry instanceof MineshaftLittlefootStep) {
            return healingPolicy;
        }
        MineshaftController controller = secondaryEntry != null ? secondaryEntry.getEntry() : null;
        MineshaftRunState tracker = controller != null ? controller.getMineshaftTracker() : null;
        return tracker != null && tracker.isLittlefootEscapeTriggered() ? healingPolicy : null;
    }

    void updateEntryAlt(StateSnapshot stateSnapshot, MineshaftPlanDecision decision, ShaftFacts shaftFacts) {
        MineshaftCoordinatorTasks.updateEntryAlt(this, stateSnapshot, decision, shaftFacts);
    }

    void updateEntry(StateSnapshot stateSnapshot, String status, String reason, int countVal, ShaftFacts shaftFacts) {
        MineshaftCoordinatorFeature.SecondaryRunningState last =
                (MineshaftCoordinatorFeature.SecondaryRunningState) CollectionsKt.lastOrNull(stateSnapshot.getItems());
        if (last == null || last.getSecondaryTimestamp() != null) {
            return;
        }
        last.setText(status);
        last.setSecondaryText(reason);
        last.setCount(countVal);
        last.setSecondaryTimestamp(shaftFacts.getTick());
        stateSnapshot.setDefend(last.getDefend());
    }

    public final String getTEXT() {
        return TEXT;
    }

    public final void setSecondaryEntry(MineshaftExitReason exitReason) {
        if (secondaryEntry != null) {
            StateSnapshot snapshot = secondaryEntry;
            MineshaftPlanScheduler.INSTANCE.resolveEntry(snapshot.getEntry(), exitReason);
            this.updateAltEntryAlt(snapshot, exitReason, MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt(), false);
        }
    }

    public final int getCount() {
        return count;
    }

    ShaftRecord resolveShaftRecord(
            StateSnapshot stateSnapshot,
            MineshaftExitReason exitReason,
            ShaftFacts shaftFacts,
            String str,
            Map map,
            Map map2) {
        return MineshaftCoordinatorTasks.resolveShaftRecord(
                this,
                stateSnapshot,
                exitReason,
                shaftFacts,
                str,
                map,
                map2);
    }

    void updateEntryExtra(StateSnapshot stateSnapshot, StepActivity stepActivity, ShaftFacts shaftFacts) {
        MineshaftCoordinatorHelper.handOffVanguardShaftToPlayer(this, stateSnapshot, stepActivity, shaftFacts);
    }

    public static final CharSequence resolveTextSecondary(FrozenCorpseTier tier) {
        String keyName = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(tier);
        return keyName != null ? keyName : tier.getLabel();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return settingGroup;
    }

    @Override
    public Role getRequiredRole() {
        return requiredRole;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    public static final CharSequence resolveTextAlt(TabCorpse tabCorpse) {
        return tabCorpse.getType().getLabel();
    }

    public static void invokeWithDefaults(
            MineshaftCoordinatorFeature feature,
            String str,
            Function2 block,
            int idx,
            Object obj) {
        feature.updateText((idx & 1) != 0 ? null : str, block);
    }

    public static void applyWithDefaults(
            MineshaftCoordinatorFeature feature,
            MineshaftExitReason exitReason,
            int idx,
            Object obj) {
        feature.setSecondaryEntry((idx & 1) != 0 ? MineshaftExitReason.STOPPED : exitReason);
    }

    void updateAltEntry(ClickInteractionEvent clickEvent) {
        AbstractMineshaftStep step = altEntry;
        if (step == null || clickEvent.isCancelled()) {
            return;
        }
        if (Objects.equals(step.canClickHitResult(clickEvent.getHitResult()), Boolean.FALSE)) {
            clickEvent.cancel();
            if (clickEvent instanceof ClickInteractionEvent.ContinueAttack) {
                BlockMiningController.INSTANCE.applyHitResult(clickEvent.getHitResult());
            }
        }
    }

    public final boolean isSecondaryEntry() {
        return secondaryEntry != null;
    }

    boolean canHandleEntry(ShaftFacts shaftFacts) {
        return shaftFacts.getAgeTicks() >= 200L
                || (PathfindingMapCache.INSTANCE.isActive()
                        && PathfindingMapCache.INSTANCE.resolveLongOpenHashSet(entry).size() >= entry.getCounter());
    }

    public final void updateText(String hostMacroName, Function2 completionCallback) {
        MineshaftCoordinatorHelper.startNewMineshaftRun(this, hostMacroName, completionCallback);
    }

    MineRecord resolveMineRecord(StateSnapshot stateSnapshot) {
        return MineshaftCoordinatorTasks.resolveMineRecord(this, stateSnapshot);
    }

    public static final CharSequence resolveKey(Entry entry2) {
        int qty = ((Number) entry2.getValue()).intValue();
        String label = ((FrozenCorpseTier) entry2.getKey()).getLabel();
        return qty + " " + label + " Key" + (qty == 1 ? "" : "s");
    }

    void updateEntryAlt(
            StateSnapshot stateSnapshot,
            StepActivity stepActivity,
            MineshaftStepOutcome outcome,
            String reason,
            ShaftFacts shaftFacts) {
        MineshaftCoordinatorFeature.RunningState runningState =
                (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(stepActivity.getIndex());
        if (runningState == null) {
            return;
        }
        String lowerOutcome = outcome.name().toLowerCase(Locale.ROOT);
        runningState.setText(lowerOutcome);
        runningState.setSecondaryText(reason);
        runningState.setSecondaryTimestamp(shaftFacts.getTick());
        String suffix = reason != null ? ": " + reason : "";
        NebulaChatLogger.logText(
                "Mineshaft",
                "Step " + stepActivity.getStep().getActionLabel() + " " + lowerOutcome + suffix);
    }

    String findText(StateSnapshot stateSnapshot, Map map) {
        return MineshaftCoordinatorHelper.formatUnreboughtKeysSuffix(stateSnapshot, map);
    }

    public final int getAltCount() {
        return altCount;
    }

    void recordEntry(StateSnapshot stateSnapshot, InterruptActivity interruptActivity, ShaftFacts shaftFacts) {
        MineshaftCoordinatorTasks.recordEntry(this, stateSnapshot, interruptActivity, shaftFacts);
    }

    public final boolean isSecondaryEntrySecondary() {
        return secondaryEntry != null && secondaryEntry.isEnabled();
    }

    MineshaftKeyInventorySnapshot resolveMineshaftKey(StateSnapshot stateSnapshot, Map map) {
        return MineshaftCoordinatorHelper.buildKeyInventorySnapshot(this, stateSnapshot, map);
    }

    public static final boolean shouldCoordinatorReadySecondary() {
        return INSTANCE.isSecondaryEntry();
    }

    double resolveAmount(long ticks) {
        return (double) ticks / 20.0;
    }

    void updateEntry(
            StateSnapshot stateSnapshot,
            MineshaftRunPlan previousPlan,
            boolean initialPlan,
            ShaftFacts shaftFacts) {
        MineshaftCoordinatorHelper.handlePlanChange(this, stateSnapshot, previousPlan, initialPlan, shaftFacts);
    }

    String resolveTextExtra(MineshaftCombatRole role) {
        String lower = role.name().toLowerCase(Locale.ROOT);
        return lower.isEmpty()
                ? lower
                : String.valueOf(lower.charAt(0)).toUpperCase(Locale.ROOT) + lower.substring(1);
    }

    void updateSecondaryEntry() {
        if (secondaryEntry != null && secondaryEntry.getRunning() == MineshaftStepOutcome.RUNNING && altEntry != null) {
            altEntry.stopTask();
        }
        altEntry = null;
    }

    public static final CharSequence resolveTextEntry(MineshaftStepAction action) {
        return action.getActionLabel();
    }

    void updateEntrySecondary(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        MineshaftCoordinatorHelper.triggerEmergencyWarp(stateSnapshot, shaftFacts);
    }

    LittlefootRecord resolveLittlefootRecord(StateSnapshot stateSnapshot) {
        return MineshaftCoordinatorTasks.resolveLittlefootRecord(this, stateSnapshot);
    }

    Map resolveEntries(StateSnapshot stateSnapshot, Map map) {
        return MineshaftCoordinatorHelper.computeRebuyableUsedKeysByTier(stateSnapshot, map);
    }

    String resolveTextAlt(MineshaftController controller, ShaftFacts shaftFacts) {
        return MineshaftCoordinatorHelper.formatLeaveReasonDescription(controller, shaftFacts);
    }

    boolean canHandleEntryAlt(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        return MineshaftCoordinatorTasks.canHandleEntryAlt(this, stateSnapshot, shaftFacts);
    }

    void updateAltEntryAlt(
            StateSnapshot stateSnapshot,
            MineshaftExitReason exitReason,
            ShaftFacts shaftFacts,
            boolean flag) {
        MineshaftCoordinatorTasks.updateAltEntryAlt(this, stateSnapshot, exitReason, shaftFacts, flag);
    }

    public final MineshaftController getSecondaryEntry() {
        return secondaryEntry != null ? secondaryEntry.getEntry() : null;
    }

    public final String getAltEntry() {
        return switch (altEntry) {
            case MineshaftDefendStep defendStep -> defendStep.getSecondaryText().isEmpty()
                    ? "Defend"
                    : "Defend: " + defendStep.getSecondaryText();
            case MineshaftSweepDefendStep sweepStep -> {
                String defendText = sweepStep.getDefend();
                yield defendText.isEmpty() ? null : "Sweep: " + defendText;
            }
            case MineshaftLittlefootStep littlefootStep -> "Littlefoot: " + littlefootStep.getLookingLabel();
            case null, default -> null;
        };
    }

    void updateEntrySecondary(StateSnapshot stateSnapshot, MineshaftRunPlan plan, ShaftFacts shaftFacts) {
        MineshaftCoordinatorHelper.notifyMissingStorageKeysForPlan(stateSnapshot, plan, shaftFacts);
    }

    void updateMineshaft(String message) {
        MineshaftCoordinatorSupportHelper.notifyVanguardAlert(this, message);
    }

    public static final class RunningState {

        public final long timestamp;
        public String text;
        public String secondaryText;
        public Long secondaryTimestamp;

        public RunningState(long timestamp2) {
            this.timestamp = timestamp2;
            this.text = "running";
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final String getText() {
            return this.text;
        }

        public final void setText(String text2) {
            this.text = text2;
        }

        public final String getSecondaryText() {
            return this.secondaryText;
        }

        public final void setSecondaryText(String secondaryText2) {
            this.secondaryText = secondaryText2;
        }

        public final Long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final void setSecondaryTimestamp(Long secondaryTimestamp2) {
            this.secondaryTimestamp = secondaryTimestamp2;
        }
    }

    public static final class SecondaryRunningState {

        public final MineshaftCombatRole defend;
        public final long timestamp;
        public String text;
        public String secondaryText;
        public Long secondaryTimestamp;
        public int count;

        public SecondaryRunningState(MineshaftCombatRole defend2, long timestamp2) {
            this.defend = defend2;
            this.timestamp = timestamp2;
            this.text = "running";
        }

        public final MineshaftCombatRole getDefend() {
            return this.defend;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final String getText() {
            return this.text;
        }

        public final void setText(String text2) {
            this.text = text2;
        }

        public final String getSecondaryText() {
            return this.secondaryText;
        }

        public final void setSecondaryText(String secondaryText2) {
            this.secondaryText = secondaryText2;
        }

        public final Long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final void setSecondaryTimestamp(Long secondaryTimestamp2) {
            this.secondaryTimestamp = secondaryTimestamp2;
        }

        public final int getCount() {
            return this.count;
        }

        public final void setCount(int count2) {
            this.count = count2;
        }
    }

    public static final class SecondaryStateSnapshot {

        public static final int[] stateIndices = createCombatRoleIndices();

        private static int[] createCombatRoleIndices() {
            int[] idxs = new int[MineshaftCombatRole.values().length];
            idxs[MineshaftCombatRole.DEFEND.ordinal()] = 1;
            idxs[MineshaftCombatRole.LITTLEFOOT.ordinal()] = 2;
            return idxs;
        }
    }

    public static final class AscensionRopeEquipStep extends AbstractMineshaftStep {

        public boolean enabled;
        public int count;
        public Boolean flag;
        public long timestamp;
        public Long secondaryTimestamp;
        public int secondaryCount;

        public AscensionRopeEquipStep(MineshaftRunState mineshaftRunState) {
            super(mineshaftRunState);
        }

        @Override
        public boolean isInteractionActive() {
            return this.enabled;
        }

        @Override
        public void resetTask() {
            this.enabled = false;
            this.flag = null;
            this.secondaryTimestamp = null;
            this.secondaryCount = 0;
        }

        @Override
        public MineshaftStepOutcome tickTask() {
            return MineshaftCoordinatorSupportHelper.tickAscensionRopeEquip(this);
        }

        @Override
        public void stopTask() {
            if (this.enabled) {
                this.count++;
                this.enabled = false;
                InventoryTaskManager.INSTANCE.stopTask();
            }
        }

        MineshaftStepOutcome failEquip(String reason) {
            return this.failWithReason(reason);
        }

        public static final Unit resolveCount(
                int requestId,
                MineshaftCoordinatorFeature.AscensionRopeEquipStep step,
                boolean success) {
            if (requestId == step.count) {
                step.flag = success;
            }
            return Unit.INSTANCE;
        }
    }

    public static final class HudContentHolder {

        public static final MineshaftCoordinatorFeature.HudContentHolder INSTANCE =
                new MineshaftCoordinatorFeature.HudContentHolder();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
                483856376,
                false,
                (Function2) (composer, number) -> MineshaftCoordinatorFeature.HudContentHolder.renderContent(
                        (Composer) composer,
                        ((Number) number).intValue()));

        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                MineshaftHudRenderer.renderContent(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class RunLogWriter {

        public static final MineshaftCoordinatorFeature.RunLogWriter INSTANCE =
                new MineshaftCoordinatorFeature.RunLogWriter();

        public final void setMineshaftRuns(ShaftRecord shaftRecord) {
            MineshaftCoordinatorSupportHelper.writeRunLog(shaftRecord);
        }
    }

    public static final class DefendStopResolver {

        public static final MineshaftCoordinatorFeature.DefendStopResolver INSTANCE =
                new MineshaftCoordinatorFeature.DefendStopResolver();

        public final void processEntry(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
            MineshaftCoordinatorSupportHelper.evaluateDefendStopMobs(shaftFacts, mineshaftRunState);
        }

        public final void updateBlockPos(BlockPos pos, MineshaftRunState mineshaftRunState) {
            MineshaftCoordinatorSupportHelper.invalidateNearbyDefendWaypoints(pos, mineshaftRunState);
        }
    }
}
