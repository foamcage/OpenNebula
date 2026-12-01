package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.config.SettingsOwner;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.debug.MineshaftCaptureFeature;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MineshaftModule;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.core.InterruptActivity;
import zip.nebula.client.feature.mining.core.StepActivity;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootFightRecord;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootFightTracker;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootHitRecord;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootHitSample;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootRecord;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootTrackingState;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftColdEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatRole;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEmergencyReason;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobSnapshot;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftSafetyMonitor;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftController;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCrystalType;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftExitReason;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHotbarHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHudRenderer;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftRecord;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseCount;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseKeyStorageScanner;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftKeyInventorySnapshot;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftLootCounter;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftStorageKeyPlan;
import zip.nebula.client.feature.mining.mineshaft.corpse.SeenCorpse;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanDecision;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanScheduler;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunCounters;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPhase;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPlan;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionTracker;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTourContext;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTriageSnapshot;
import zip.nebula.client.feature.mining.mineshaft.step.AbstractMineshaftStep;
import zip.nebula.client.feature.mining.mineshaft.step.AscensionRopeExitStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftBuffConsumeStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftCrystalCollectStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftDefendStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftDrillStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftFetchKeysStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftKillStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftLittlefootStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftLootStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepContext;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepMetrics;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepOutcome;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftSweepDefendStep;
import zip.nebula.client.feature.mining.vein.route.FightRecord;
import zip.nebula.client.feature.mining.vein.route.InterruptRecord;
import zip.nebula.client.feature.mining.vein.route.KeysRecord;
import zip.nebula.client.feature.mining.vein.route.LeapRecord;
import zip.nebula.client.feature.mining.vein.route.MineRecord;
import zip.nebula.client.feature.mining.vein.route.StepRecord;
public final class MineshaftCoordinatorFeature implements FeatureBase, SettingsOwner {

    public static final MineshaftCoordinatorFeature INSTANCE = new MineshaftCoordinatorFeature();

    public static final HealingPolicy healingPolicy = new HealingPolicy(0.9, 0.5);

    public static final WorldCachingHudFeature.ChunkBounds entry = new WorldCachingHudFeature.ChunkBounds(-14, -14, -6, -9);

    public static final SettingCategory settingGroup = EnterMineshaftsFeature.INSTANCE.getSettingCategory();

    public static final Role requiredRole = Role.Beta;

    public static final List ITEMS = CollectionsKt.listOf(new HudPanelEntry("mineshaft", "Mineshaft", ((kotlin.jvm.functions.Function0) MineshaftCoordinatorFeature::shouldCoordinatorReady), ((kotlin.jvm.functions.Function0) MineshaftCoordinatorFeature::shouldCoordinatorReadySecondary), MineshaftCoordinatorFeature.HudContentHolder.INSTANCE.getComposableContent()));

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

    Map resolveEntries(StateSnapshot stateSnapshot) {
        return MineshaftCoordinatorTasks.resolveEntries(this, stateSnapshot);
    }

    void updateAltEntry(StateSnapshot stateSnapshot, MineshaftPlanDecision mineshaftPlanDecision, ShaftFacts shaftFacts, String str) {
        int idx = this.resolveCount(altEntry);
        this.updateSecondaryEntry();
        if (mineshaftPlanDecision instanceof InterruptActivity) {
            stateSnapshot.setInterruptActivity(null);
            MineshaftCoordinatorFeature.SecondaryRunningState secondaryRunningState = (MineshaftCoordinatorFeature.SecondaryRunningState) CollectionsKt.lastOrNull(stateSnapshot.getItems());
            if ((secondaryRunningState != null ? secondaryRunningState.getSecondaryTimestamp() : null) == null) {
                this.updateEntry(stateSnapshot, "stopped", StringsKt.removePrefix(str, "stopped "), idx, shaftFacts);
                NebulaChatLogger.logText("Mineshaft", this.resolveTextExtra(((InterruptActivity) mineshaftPlanDecision).getKind()) + " " + str);
            }
        } else {
            if (mineshaftPlanDecision instanceof StepActivity) {
                StepActivity stepActivity = (mineshaftPlanDecision instanceof StepActivity ? (StepActivity) mineshaftPlanDecision : null);
                MineshaftCoordinatorFeature.RunningState runningState = (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(stepActivity.getIndex());
                if (runningState != null) {
                    MineshaftCoordinatorFeature.RunningState runningState2 = runningState;
                    if (runningState2.getSecondaryTimestamp() == null) {
                        runningState2.setText("stopped");
                        runningState2.setSecondaryTimestamp(shaftFacts.getTick());
                        NebulaChatLogger.logText("Mineshaft", "Step " + stepActivity.getStep().getActionLabel() + " " + str);
                    }
                }
            }
        }
    }

    public final int getSecondaryCount() {
        return secondaryCount;
    }

    void updateAltEntry(StateSnapshot stateSnapshot, boolean flag) {
        if (flag != stateSnapshot.isSecondaryEnabled()) {
            stateSnapshot.setSecondaryEnabled(flag);
            if (altEntry != null) {
                AbstractMineshaftStep abstractMineshaftStep = altEntry;
                if (flag) {
                    abstractMineshaftStep.stopTask();
                } else if (stateSnapshot.getRunning() == MineshaftStepOutcome.RUNNING) {
                    abstractMineshaftStep.resetTask();
                }
            }
        }
    }

    boolean canHandleEntry(StateSnapshot stateSnapshot, Map map) {
        MineshaftSessionTracker corpseInventoryTracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        if (stateSnapshot.getEntry().getMineshaftRoom().getKeyCorpseFamilies().isEmpty() && corpseInventoryTracker.getEntriesMap().isEmpty()) {
            Iterable values = map.values();
            boolean flag;
            if (values instanceof Collection && ((Collection) values).isEmpty()) {
                flag = false;
            } else {
                label73: {
                    for (Object item : values) {
                        int idx = ((Number) item).intValue();
                        if (idx != 0) {
                            flag = true;
                            break label73;
                        }
                    }
                    flag = false;
                }
            }
            if (!flag && corpseInventoryTracker.getSecondaryEntriesMap().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static final boolean shouldCoordinatorReady() {
        return EnterMineshaftsFeature.INSTANCE.getShowHud();
    }

    public final MineshaftKeyInventorySnapshot getMineshaftKeyInventory() {
        return mineshaftKeyInventory;
    }

    Integer resolveCount() {
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        Iterable intRange = new IntRange(0, 8);
        Collection list = new ArrayList();
        for (Object item : intRange) {
            int idx = ((Number) item).intValue();
            if (NebulaRuntime.isCharSequenceAlt(NebulaRuntime.parseTextSecondary(inventory.getItem(idx).getHoverName().getString()), MiningMacroFeature.INSTANCE.getItemsSecondary(), true)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        Object list3;
        if (EnterMineshaftsFeature.INSTANCE.getGauntletKills()) {
            Iterable iterable = list2;
            Collection list4 = new ArrayList();
            for (Object item2 : iterable) {
                int index = ((Number) item2).intValue();
                if (!Objects.equals(SkyBlockItemUtils.resolveText(inventory.getItem(index)), "GEMSTONE_GAUNTLET")) {
                    list4.add(item2);
                }
            }
            Object collection = (List) list4;
            if (((Collection) collection).isEmpty()) {
                list3 = list2;
            } else {
                list3 = ((collection));
            }
            list3 = ((List) list3);
        } else {
            list3 = list2;
        }
        List list5 = ((List) list3);
        Iterable iterable2 = list5;
        Iterator it = iterable2.iterator();
        list3 = null;
        while (it.hasNext()) {
                Object obj = it.next();
                int index2 = ((Number) obj).intValue();
                if (index2 != inventory.getSelectedSlot()) {
                    continue;
                }
                list3 = obj;
                break;
            }
        Object intVal = (list3);
        if ((java.lang.Integer)(list3) == null) {
            intVal = CollectionsKt.firstOrNull(list5);
        }
        return ((Integer) intVal);
    }

    public static final CharSequence resolveText(FrozenCorpseTier frozenCorpseTier) {
        return frozenCorpseTier.getLabel();
    }

    Map collectEntries(Map map) {
        LinkedHashMap map2 = new LinkedHashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            int idx = ((Number) entry2.getValue()).intValue();
            if (idx > 0) {
                map2.put(entry2.getKey(), entry2.getValue());
            }
        }
        Map map3 = map2;
        Map map4 = new LinkedHashMap(MapsKt.mapCapacity(map3.size()));
        Iterable entries = map3.entrySet();
        Map map5 = map4;
        for (Object item : entries) {
            Entry entry3 = (Entry) item;
            String str = ((FrozenCorpseTier) entry3.getKey()).getLabel().toLowerCase(Locale.ROOT);
            Entry entry4 = (Entry) item;
            String text2 = str;
            entry3 = (Entry) entry4.getValue();
            map5.put(text2, entry3);
        }
        return map5;
    }

    public static final CharSequence resolveText(StateSnapshot stateSnapshot, FrozenCorpseTier frozenCorpseTier) {
        Integer intVal = (Integer) stateSnapshot.getSecondaryEntry().getKeys().get(frozenCorpseTier);
        return (intVal != null ? intVal : 0) + " " + frozenCorpseTier.getLabel().toLowerCase(Locale.ROOT);
    }

    Map resolveEntriesSecondary(StateSnapshot stateSnapshot) {
        MineshaftSessionTracker corpseInventoryTracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        Iterable keys = MineshaftCorpseKeySelector.INSTANCE.getLookupMap().keySet();
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(keys, 10)), 16));
        Map map2 = map;
        for (Object item : keys) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
            byte sizeDp = 0;
            Integer intVal = (Integer) corpseInventoryTracker.getEntries().get(frozenCorpseTier);
            int idx = intVal != null ? intVal : 0;
            Integer intVal2 = (Integer) corpseInventoryTracker.getEntriesMap().get(frozenCorpseTier);
            idx += intVal2 != null ? intVal2 : 0;
            intVal2 = (Integer) stateSnapshot.getSecondaryEntry().getKeys().get(frozenCorpseTier);
            int index = idx - (intVal2 != null ? intVal2 : 0);
            Integer intVal3 = Math.max(sizeDp, index);
            map2.put(item, intVal3);
        }
        return map2;
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (secondaryEntry != null) {
            StateSnapshot stateSnapshot = secondaryEntry;
            if (!stateSnapshot.isEnabled() && !active) {
                this.setSecondaryEntry(MineshaftCorpseDetector.INSTANCE.isEnabled() ? MineshaftExitReason.DEATH : MineshaftExitReason.STOPPED);
            }
        }
    }

    int resolveCount(AbstractMineshaftStep abstractMineshaftStep) {
        return abstractMineshaftStep instanceof MineshaftDefendStep ? (abstractMineshaftStep instanceof MineshaftDefendStep ? (MineshaftDefendStep) abstractMineshaftStep : null).getAltCount() : (abstractMineshaftStep instanceof MineshaftLittlefootStep ? (abstractMineshaftStep instanceof MineshaftLittlefootStep ? (MineshaftLittlefootStep) abstractMineshaftStep : null).getDeferredCount() : 0);
    }


    public final String resolveSecondaryEntry(int idx) {
        if (secondaryEntry == null) {
            return "";
        } else {
            StateSnapshot stateSnapshot = secondaryEntry;
            MineshaftCoordinatorFeature.RunningState runningState = (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(idx);
            if (runningState == null) {
                return "";
            } else {
                MineshaftCoordinatorFeature.RunningState runningState2 = runningState;
                if (stateSnapshot.getInterruptActivity() != null) {
                    StepActivity stepActivity = stateSnapshot.getStepActivity();
                    if ((stepActivity != null) && (idx == stepActivity.getIndex())) {
                        return "running";
                    }
                }
                String secondaryText = runningState2.getSecondaryText();
                if (secondaryText != null) {
                    String str = secondaryText;
                    String text2 = runningState2.getText() + ": " + str;
                    if (text2 != null) {
                        return text2;
                    }
                }
                return runningState2.getText();
            }
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        MineshaftController secondaryEntry2 = this.getSecondaryEntry();
        if (secondaryEntry2 != null) {
            MineshaftRunState mineshaftTracker = secondaryEntry2.getMineshaftTracker();
            if (mineshaftTracker != null) {
                MineshaftRunState mineshaftRunState = mineshaftTracker;
                MineshaftCoordinatorFeature.DefendStopResolver.INSTANCE.updateBlockPos(changed.getPos(), mineshaftRunState);
                MineshaftSessionState clientClass = mineshaftRunState.getFossilTracker().getClientClass();
                if (clientClass != null) {
                    clientClass.processCount(changed.getPos().getX(), changed.getPos().getY(), changed.getPos().getZ(), changed.getNewState());
                }
                return;
            }
        }
    }


    void updateEntry(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        Long secondaryTimestamp = stateSnapshot.getSecondaryTimestamp();
        boolean flag;
        if (secondaryTimestamp != null) {
            long val = secondaryTimestamp.longValue();
            flag = shaftFacts.getTick() - val < 100L;
        } else {
            flag = false;
        }
        if (!flag) {
            stateSnapshot.setSecondaryTimestamp(shaftFacts.getTick());
            String str = stateSnapshot.getEntry().getMineshaftTracker().getExitReason() == MineshaftEmergencyReason.LOW_HEALTH ? "Leave now, low health" : "Leave now, Cold " + shaftFacts.getCold();
            ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, this, str, ScreenTitleManager.TitlePosition.ABOVE, 100, 0.0F, new Color(255, 90, 90).getRGB(), true, null, 144, null);
        }
    }



    void updateEntry(StateSnapshot stateSnapshot, MineshaftStepContext mineshaftStepContext, ShaftFacts shaftFacts) {
        if (!Objects.equals(mineshaftStepContext, MineshaftStepContext.IdleSpec.INSTANCE)) {
            if (Objects.equals(mineshaftStepContext, MineshaftStepContext.ContinueSpec.INSTANCE)) {
                this.updateAltEntryAlt(stateSnapshot, shaftFacts);
            } else if (mineshaftStepContext instanceof MineshaftStepContext.Start) {
                this.updateEntryAlt(stateSnapshot, ((MineshaftStepContext.Start) mineshaftStepContext).getActivity(), shaftFacts);
            } else if (mineshaftStepContext instanceof MineshaftStepContext.StopThenStart) {
                String str;
                if (!(((MineshaftStepContext.StopThenStart) mineshaftStepContext).getStop() instanceof InterruptActivity)) {
                    str = "stopped";
                } else if (MineshaftPlanScheduler.INSTANCE.canHandleEntry(((MineshaftStepContext.StopThenStart) mineshaftStepContext).getStart())) {
                    str = "stopped for the Leave";
                } else {
                    long tick = shaftFacts.getTick();
                    MineshaftCoordinatorFeature.SecondaryRunningState secondaryRunningState = (MineshaftCoordinatorFeature.SecondaryRunningState) CollectionsKt.lastOrNull(stateSnapshot.getItems());
                    str = "capped after " + NebulaRuntime.computeDistance(this.resolveAmount(tick - (secondaryRunningState != null ? secondaryRunningState.getTimestamp() : shaftFacts.getTick())), 1) + " s";
                }
                String text2 = str;
                this.updateAltEntry(stateSnapshot, ((MineshaftStepContext.StopThenStart) mineshaftStepContext).getStop(), shaftFacts, text2);
                this.updateEntryAlt(stateSnapshot, ((MineshaftStepContext.StopThenStart) mineshaftStepContext).getStart(), shaftFacts);
            } else if (mineshaftStepContext instanceof MineshaftStepContext.Stop) {
                this.updateAltEntry(stateSnapshot, ((MineshaftStepContext.Stop) mineshaftStepContext).getActivity(), shaftFacts, "stopped for the emergency warp");
            } else if (Objects.equals(mineshaftStepContext, MineshaftStepContext.WarpSpec.INSTANCE)) {
                this.updateEntrySecondary(stateSnapshot, shaftFacts);
            } else if (Objects.equals(mineshaftStepContext, MineshaftStepContext.AlertSpec.INSTANCE)) {
                this.updateEntry(stateSnapshot, shaftFacts);
            } else {
                if (!(mineshaftStepContext instanceof MineshaftStepContext.End)) {
                    throw new NoWhenBranchMatchedException();
                }
                this.updateAltEntryAlt(stateSnapshot, ((MineshaftStepContext.End) mineshaftStepContext).getOutcome(), shaftFacts, true);
            }
        }
    }

    String resolveText(StateSnapshot stateSnapshot, MineshaftExitReason mineshaftExitReason, ShaftFacts shaftFacts, String str, Map map, Map map2) {
        MineshaftSessionTracker corpseInventoryTracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        String text2 = switch(MineshaftCoordinatorFeature.SecondaryStateSnapshot.altStateIndices[mineshaftExitReason.ordinal()]) {
            case 1 ->
                {
                    String text3 = "left by rope, +%,d Glacite Powder";
                    Locale ROOT = Locale.ROOT;
                    Object[] objs = new Object[] { shaftFacts.getBonusPowder() };
                    yield String.format(ROOT, text3, objs);
                }
            case 2 ->
                stateSnapshot.getCount() > 0 && stateSnapshot.getEntry().getMineshaftTracker().getExitReason() == MineshaftEmergencyReason.NO_ROPE ? "warped out (no Ascension Rope), no exit bonus" : "warped out, no exit bonus";
            case 3 ->
                "died";
            case 4 ->
                "kicked while leaving";
            case 5 ->
                "stopped inside";
            default ->
                throw new NoWhenBranchMatchedException();
        };
        Iterable values = map.values();
        int idx = 0;
        for (Object item : values) {
            CorpseCount corpseCount = (CorpseCount) item;
            int looted = corpseCount.getLooted();
            idx += looted;
        }
        Iterable values2 = map.values();
        int index = 0;
        for (Object item2 : values2) {
            CorpseCount corpseCount2 = (CorpseCount) item2;
            int tab = corpseCount2.getTab();
            index += tab;
        }
        Map entriesMap = corpseInventoryTracker.getEntriesMap();
        LinkedHashMap map3 = new LinkedHashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(entriesMap.entrySet()))) {
            int index2 = ((Number) entry2.getValue()).intValue();
            if (index2 > 0) {
                map3.put(entry2.getKey(), entry2.getValue());
            }
        }
        Set keys = map3.keySet();
        boolean flag = stateSnapshot.getText() == null || stateSnapshot.isEnabled() || corpseInventoryTracker.getAltEntriesMap().isEmpty();
        String text4 = flag && !keys.isEmpty() ? ", the keys taken from " + KotlinStdlib.joinToString(corpseInventoryTracker.getSecondaryTrackedSet(), null, null, null, 0, null, null, 63) + " stay in your inventory (" + KotlinStdlib.joinToString(keys, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) frozenCorpseTier -> MineshaftCoordinatorFeature.resolveText(stateSnapshot, (FrozenCorpseTier) frozenCorpseTier)), 31) + ")" : "";
        String text5 = "%.1f";
        Locale ROOT2 = Locale.ROOT;
        Object[] objs2 = new Object[] { this.resolveAmount(shaftFacts.getTick() - stateSnapshot.getTimestamp()) };
        String formatted = String.format(ROOT2, text5, objs2);
        String text6 = this.findText(stateSnapshot, this.resolveEntries(stateSnapshot, map2));
        String text7 = formatted;
        return str + ": " + text2 + ", " + idx + "/" + index + " corpses looted, " + text7 + " s" + text4 + text6;
    }

    @Subscribe(priority = 2147483646)
    public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        this.updateAltEntry(startAttack);
    }

    void updateAltEntryAlt(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        if (altEntry != null) {
            AbstractMineshaftStep abstractMineshaftStep = altEntry;
            MineshaftStepOutcome mineshaftStepOutcome = abstractMineshaftStep.tickTask();
            stateSnapshot.setRunning(mineshaftStepOutcome);
            if (mineshaftStepOutcome != MineshaftStepOutcome.RUNNING) {
                abstractMineshaftStep.stopTask();
                CharSequence statusReason = abstractMineshaftStep.getStatusReason();
                Object str;
                if (statusReason.length() == 0) {
                    str = null;
                } else {
                    str = statusReason;
                }
                String text2 = (String) str;
                InterruptActivity interruptActivity = stateSnapshot.getInterruptActivity();
                if (interruptActivity == null) {
                    StepActivity stepActivity = stateSnapshot.getStepActivity();
                    if (stepActivity != null) {
                        StepActivity stepActivity2 = stepActivity;
                        INSTANCE.updateEntryAlt(stateSnapshot, stepActivity2, mineshaftStepOutcome, text2, shaftFacts);
                    }
                } else {
                    String text3;
                    String text4;
                    String text5;
                    label43: {
                        this.updateEntry(stateSnapshot, mineshaftStepOutcome.name().toLowerCase(Locale.ROOT), text2, this.resolveCount(abstractMineshaftStep), shaftFacts);
                        str = "Mineshaft";
                        text3 = this.resolveTextExtra(interruptActivity.getKind());
                        text4 = mineshaftStepOutcome.name().toLowerCase(Locale.ROOT);
                        if (text2 != null) {
                            String text6 = text4;
                            String text7 = text3;
                            String text8 = "Mineshaft";
                            String text9 = ": " + text2;
                            str = text8;
                            text3 = text7;
                            text4 = text6;
                            text5 = text9;
                            if (text9 != null) {
                                break label43;
                            }
                        }
                        text5 = "";
                    }
                    NebulaChatLogger.logText(((java.lang.String)(str)), text3 + " " + text4 + text5);
                }
            }
        }
    }

    public final HealingPolicy getHealingPolicy() {
        HealingPolicy healingPolicy2 = healingPolicy;
        if (!(altEntry instanceof MineshaftLittlefootStep)) {
            boolean flag;
            label34: {
                if (secondaryEntry != null) {
                    MineshaftController entry2 = secondaryEntry.getEntry();
                    if (entry2 != null) {
                        MineshaftRunState mineshaftTracker = entry2.getMineshaftTracker();
                        if (mineshaftTracker != null) {
                            flag = mineshaftTracker.isLittlefootEscapeTriggered();
                            break label34;
                        }
                    }
                }
                flag = false;
            }
            if (!flag) {
                return false ? healingPolicy2 : null;
            }
        }
        return true ? healingPolicy2 : null;
    }

    void updateEntryAlt(StateSnapshot stateSnapshot, MineshaftPlanDecision mineshaftPlanDecision, ShaftFacts shaftFacts) {
        MineshaftCoordinatorTasks.updateEntryAlt(this, stateSnapshot, mineshaftPlanDecision, shaftFacts);
    }

    void updateEntry(StateSnapshot stateSnapshot, String str, String str2, int idx, ShaftFacts shaftFacts) {
        MineshaftCoordinatorFeature.SecondaryRunningState secondaryRunningState = (MineshaftCoordinatorFeature.SecondaryRunningState) CollectionsKt.lastOrNull(stateSnapshot.getItems());
        if (secondaryRunningState != null) {
            MineshaftCoordinatorFeature.SecondaryRunningState secondaryRunningState2 = secondaryRunningState;
            secondaryRunningState = secondaryRunningState2.getSecondaryTimestamp() == null ? secondaryRunningState2 : null;
            if (secondaryRunningState != null) {
                MineshaftCoordinatorFeature.SecondaryRunningState secondaryRunningState3 = secondaryRunningState;
                secondaryRunningState3.setText(str);
                secondaryRunningState3.setSecondaryText(str2);
                secondaryRunningState3.setCount(idx);
                secondaryRunningState3.setSecondaryTimestamp(shaftFacts.getTick());
                stateSnapshot.setDefend(secondaryRunningState3.getDefend());
                return;
            }
        }
    }

    @Subscribe(priority = -1)
    public final void onStart(ClientTickEvent.Start start) {
        MineshaftCoordinatorTasks.onStart(this, start);
    }

    public final String getTEXT() {
        return TEXT;
    }

    public final void setSecondaryEntry(MineshaftExitReason mineshaftExitReason) {
        if (secondaryEntry != null) {
            StateSnapshot stateSnapshot = secondaryEntry;
            MineshaftPlanScheduler.INSTANCE.resolveEntry(stateSnapshot.getEntry(), mineshaftExitReason);
            this.updateAltEntryAlt(stateSnapshot, mineshaftExitReason, MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt(), false);
        }
    }


    public final int getCount() {
        return count;
    }

    ShaftRecord resolveShaftRecord(StateSnapshot stateSnapshot, MineshaftExitReason mineshaftExitReason, ShaftFacts shaftFacts, String str, Map map, Map map2) {
        return MineshaftCoordinatorTasks.resolveShaftRecord(this, stateSnapshot, mineshaftExitReason, shaftFacts, str, map, map2);
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (!(activeMacro != null) || (!activeMacro.isPaused())) {
            if (altEntry != null) {
                altEntry.clearPendingWait();
            }
        }
    }

    void updateEntryExtra(StateSnapshot stateSnapshot, StepActivity stepActivity, ShaftFacts shaftFacts) {
        stateSnapshot.setEnabled(true);
        stateSnapshot.setRunning(null);
        MineshaftCoordinatorFeature.RunningState runningState = (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(stepActivity.getIndex());
        if (runningState != null) {
            MineshaftCoordinatorFeature.RunningState runningState2 = runningState;
            runningState2.setText("your call");
            runningState2.setSecondaryTimestamp(shaftFacts.getTick());
        }
        this.updateMineshaft("Vanguard Mineshaft: the macro stopped and the shaft is yours. Turn on Run Vanguard Shafts to have it run them.");
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            active = true;
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.AUTOMATION);
            active = false;
        }
    }

    public static final CharSequence resolveTextSecondary(FrozenCorpseTier frozenCorpseTier) {
        String str = (String) MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(frozenCorpseTier);
        return str != null ? str : frozenCorpseTier.getLabel();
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

    public static void invokeWithDefaults(MineshaftCoordinatorFeature mineshaftCoordinatorFeature, String str, Function2 block, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = null;
        }
        mineshaftCoordinatorFeature.updateText(str, block);
    }

    public static void applyWithDefaults(MineshaftCoordinatorFeature mineshaftCoordinatorFeature, MineshaftExitReason mineshaftExitReason, int idx, Object obj) {
        if ((idx & 1) != 0) {
            mineshaftExitReason = MineshaftExitReason.STOPPED;
        }
        mineshaftCoordinatorFeature.setSecondaryEntry(mineshaftExitReason);
    }

    void updateAltEntry(ClickInteractionEvent clickInteractionEvent) {
        if (altEntry != null) {
            AbstractMineshaftStep abstractMineshaftStep = altEntry;
            if (!clickInteractionEvent.isCancelled() && Objects.equals(abstractMineshaftStep.canClickHitResult(clickInteractionEvent.getHitResult()), false)) {
                clickInteractionEvent.cancel();
                if (clickInteractionEvent instanceof ClickInteractionEvent.ContinueAttack) {
                    BlockMiningController.INSTANCE.applyHitResult(clickInteractionEvent.getHitResult());
                }
            }
        }
    }

    public final boolean isSecondaryEntry() {
        return secondaryEntry != null;
    }

    boolean canHandleEntry(ShaftFacts shaftFacts) {
        return shaftFacts.getAgeTicks() >= 200L || PathfindingMapCache.INSTANCE.isActive() && PathfindingMapCache.INSTANCE.resolveLongOpenHashSet(entry).size() >= entry.getCounter();
    }

    public final void updateText(String str, Function2 block) {
        applyWithDefaults(this, null, 1, null);
        MineshaftFailsafeGuard.INSTANCE.reset();
        ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        MineshaftController mineshaftController = new MineshaftController(EnterMineshaftsFeature.INSTANCE.getItems());
        mineshaftController.getMineshaftTracker().setPreferredMineSlot(this.resolveCount());
        secondaryEntry = new StateSnapshot(mineshaftController, str, block, shaftFactsAlt.getTick(), shaftFactsAlt);
        String text2 = "Mineshaft";
        Object code = shaftFactsAlt.getCode();
        if (code == null) {
            code = "a shaft";
        }
        int idx;
        String text3;
        label19: {
            idx = shaftFactsAlt.getCold();
            if (str != null) {
                int index = idx;
                Object obj = code;
                String text4 = "Mineshaft";
                String text5 = ", hosted by the " + str;
                text2 = text4;
                code = obj;
                idx = index;
                text3 = text5;
                if (text5 != null) {
                    break label19;
                }
            }
            text3 = "";
        }
        String text6 = text3;
        int index2 = idx;
        Object item = code;
        NebulaChatLogger.logText(text2, "Run started in " + item + " at Cold " + index2 + text6);
    }

    MineRecord resolveMineRecord(StateSnapshot stateSnapshot) {
        return MineshaftCoordinatorTasks.resolveMineRecord(this, stateSnapshot);
    }

    public static final CharSequence resolveKey(Entry entry2) {
        return entry2.getValue() + " " + ((FrozenCorpseTier) entry2.getKey()).getLabel() + " Key" + (((Number) entry2.getValue()).intValue() == 1 ? "" : "s");
    }

    void updateEntryAlt(StateSnapshot stateSnapshot, StepActivity stepActivity, MineshaftStepOutcome mineshaftStepOutcome, String str, ShaftFacts shaftFacts) {
        String text2 = null;
        MineshaftCoordinatorFeature.RunningState runningState = (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(stepActivity.getIndex());
        if (runningState != null) {
            String text3;
            String text4;
            String text5;
            label19: {
                MineshaftCoordinatorFeature.RunningState runningState2 = runningState;
                runningState2.setText(mineshaftStepOutcome.name().toLowerCase(Locale.ROOT));
                runningState2.setSecondaryText(str);
                runningState2.setSecondaryTimestamp(shaftFacts.getTick());
                text2 = "Mineshaft";
                text3 = stepActivity.getStep().getActionLabel();
                text4 = runningState2.getText();
                if (str != null) {
                    String text6 = text4;
                    String text7 = text3;
                    String text8 = "Mineshaft";
                    String text9 = ": " + str;
                    text2 = text8;
                    text3 = text7;
                    text4 = text6;
                    text5 = text9;
                    if (text9 != null) {
                        break label19;
                    }
                }
                text5 = "";
            }
            String text10 = text5;
            String text11 = text4;
            String text12 = text3;
            NebulaChatLogger.logText(text2, "Step " + text12 + " " + text11 + text10);
        }
    }

    String findText(StateSnapshot stateSnapshot, Map map) {
        LinkedHashMap map2 = new LinkedHashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            int idx = ((Number) entry2.getValue()).intValue();
            if (idx > 0) {
                map2.put(entry2.getKey(), entry2.getValue());
            }
        }
        Map map3 = map2;
        if (map3.isEmpty()) {
            return "";
        } else {
            boolean flag = stateSnapshot.getText() != null && !stateSnapshot.isEnabled();
            if (flag && EnterMineshaftsFeature.INSTANCE.getRebuyKeysUpTo().doubleValue() > 0.0) {
                return "";
            } else {
                String str = KotlinStringUtils.joinToString(map3.entrySet(), " and ", ((kotlin.jvm.functions.Function1) entry -> MineshaftCoordinatorFeature.resolveKey((java.util.Map.Entry) entry)));
                String text2 = flag ? "Rebuy Used Keys Up To is 0" : "only a Mining Macro run rebuys";
                return ", used " + str + ", not rebought (" + text2 + ")";
            }
        }
    }

    public final int getAltCount() {
        return altCount;
    }

    void recordEntry(StateSnapshot stateSnapshot, InterruptActivity interruptActivity, ShaftFacts shaftFacts) {
        MineshaftCoordinatorTasks.recordEntry(this, stateSnapshot, interruptActivity, shaftFacts);
    }

    public final boolean isSecondaryEntrySecondary() {
        return (secondaryEntry != null) && (secondaryEntry.isEnabled());
    }

    MineshaftKeyInventorySnapshot resolveMineshaftKey(StateSnapshot stateSnapshot, Map map) {
        MineshaftSessionTracker corpseInventoryTracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        Map map2 = this.resolveEntries(stateSnapshot, map);
        Set set = CollectionsKt.toSet(corpseInventoryTracker.getEntriesMap().keySet());
        Map map3 = new HashMap(corpseInventoryTracker.getAltEntriesMap());
        CharSequence str = KotlinStdlib.joinToString(corpseInventoryTracker.getSecondaryTrackedSet(), null, null, null, 0, null, null, 63);
        CharSequence text2;
        if (str.length() == 0) {
            Map map4 = map3;
            Set set2 = set;
            Map map5 = map2;
            Object obj = null;
            map2 = map5;
            set = set2;
            map3 = map4;
            text2 = (CharSequence) obj;
        } else {
            text2 = str;
        }
        String text3 = (String) text2;
        Map map6 = map3;
        Set set3 = set;
        Map map7 = map2;
        return new MineshaftKeyInventorySnapshot(map7, set3, map6, text3);
    }

    public static final boolean shouldCoordinatorReadySecondary() {
        return INSTANCE.isSecondaryEntry();
    }

    double resolveAmount(long longVal) {
        return (double) longVal / 20.0;
    }

    void updateEntry(StateSnapshot stateSnapshot, MineshaftRunPlan mineshaftRunPlan, boolean flag, ShaftFacts shaftFacts) {
        Object mineshaftPlan = stateSnapshot.getEntry().getMineshaftPlan();
        if (mineshaftPlan != null) {
            MineshaftRunPlan mineshaftRunPlan2 = ((MineshaftRunPlan) mineshaftPlan);
            if (mineshaftRunPlan2 != stateSnapshot.getAltEntry()) {
                stateSnapshot.setAltEntry(mineshaftRunPlan2);
                if (!stateSnapshot.isFallbackEnabled()) {
                    MineshaftCode code = shaftFacts.getCode();
                    if ((code != null ? code.getShaftType() : null) == MineshaftCrystalType.VANGUARD && !Objects.equals(mineshaftRunPlan2.getName(), "Alert")) {
                        stateSnapshot.setFallbackEnabled(true);
                        this.updateMineshaft("Vanguard Mineshaft: running it like any other shaft.");
                    }
                }
                if (!Objects.equals(mineshaftRunPlan2.getName(), mineshaftRunPlan != null ? mineshaftRunPlan.getName() : null) || mineshaftRunPlan2.getSteps().size() == mineshaftRunPlan.getSteps().size()) {
                    Object str = KotlinStdlib.joinToString(shaftFacts.getTabCorpses(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) tabCorpse -> MineshaftCoordinatorFeature.resolveTextAlt((TabCorpse) tabCorpse)), 31);
                    if (((CharSequence) str).length() == 0) {
                        mineshaftPlan = (("none"));
                    } else {
                        mineshaftPlan = ((str));
                    }
                    Object text2 = (mineshaftPlan);
                    String text3 = !flag && stateSnapshot.getEntry().getMineshaftTracker().isPlanReevaluated() ? "Re-evaluated" : "Plan";
                    Object code2 = shaftFacts.getCode();
                    if (code2 == null) {
                        code2 = "an unknown shaft";
                    }
                    String name = mineshaftRunPlan2.getName();
                    String formatted = KotlinStringUtils.joinToString(mineshaftRunPlan2.getSteps(), " > ", ((kotlin.jvm.functions.Function1) mineshaftStepAction -> MineshaftCoordinatorFeature.resolveTextEntry((MineshaftStepAction) mineshaftStepAction)));
                    String rule = mineshaftRunPlan2.getRule();
                    String text4 = name;
                    Object obj = code2;
                    NebulaChatLogger.logText("Mineshaft", text3 + " for " + obj + ": " + text4 + " (" + rule + "), tab corpses " + text2 + ", steps " + formatted);
                    this.updateEntrySecondary(stateSnapshot, mineshaftRunPlan2, shaftFacts);
                }
            }
        }
    }

    String resolveTextExtra(MineshaftCombatRole mineshaftCombatRole) {
        String str = mineshaftCombatRole.name().toLowerCase(Locale.ROOT);
        String text2;
        if (str.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = str.charAt(0);
            StringBuilder stringBuilder = sb;
            byte sizeDp = 0;
            StringBuilder stringBuilder2 = stringBuilder.append(String.valueOf(ch).toUpperCase(Locale.ROOT));
            sizeDp = 1;
            text2 = stringBuilder2.append(str.substring(sizeDp)).toString();
        } else {
            text2 = str;
        }
        return text2;
    }

    void updateSecondaryEntry() {
        if ((secondaryEntry != null ? secondaryEntry.getRunning() : null) == MineshaftStepOutcome.RUNNING) {
            if (altEntry != null) {
                altEntry.stopTask();
            }
        }
        altEntry = null;
    }

    public static final CharSequence resolveTextEntry(MineshaftStepAction mineshaftStepAction) {
        return mineshaftStepAction.getActionLabel();
    }

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    void updateEntrySecondary(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        int count2 = stateSnapshot.getCount();
        stateSnapshot.setCount(count2 + 1);
        NebulaChatLogger.valueWithDefaults("/warp camp", false, 2, null);
        MineshaftEmergencyReason exitReason = stateSnapshot.getEntry().getMineshaftTracker().getExitReason();
        String str = switch(exitReason == null ? -1 : MineshaftCoordinatorFeature.SecondaryStateSnapshot.secondaryStateIndices[exitReason.ordinal()]) {
            case 5 ->
                ", the rope failed";
            case 6 ->
                ", no Ascension Rope";
            default ->
                "";
        };
        int count3 = stateSnapshot.getCount();
        int cold = shaftFacts.getCold();
        int idx = count3;
        NebulaChatLogger.logText("Mineshaft", "Emergency warp " + idx + " at Cold " + cold + str);
    }

    LittlefootRecord resolveLittlefootRecord(StateSnapshot stateSnapshot) {
        return MineshaftCoordinatorTasks.resolveLittlefootRecord(this, stateSnapshot);
    }

    Map resolveEntries(StateSnapshot stateSnapshot, Map map) {
        HashMap secondaryEntriesMap = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker().getSecondaryEntriesMap();
        Iterable itemSet = MineshaftCorpseKeySelector.INSTANCE.getItemSet();
        LinkedHashMap map2 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(itemSet, 10)), 16));
        Map map3 = map2;
        for (Object item : itemSet) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item;
            Integer intVal = (Integer) map.get(frozenCorpseTier);
            int idx = intVal != null ? intVal : 0;
            int index = 0;
            intVal = (Integer) secondaryEntriesMap.get(frozenCorpseTier);
            int index2 = intVal != null ? intVal : 0;
            Integer intVal2 = (Integer) stateSnapshot.getSecondaryEntry().getKeySaves().get(frozenCorpseTier);
            int index3 = index2 - (intVal2 != null ? intVal2 : 0);
            index = Math.max(index, index3);
            Integer intVal3 = Math.min(idx, index);
            map3.put(item, intVal3);
        }
        return map3;
    }

    String resolveTextAlt(MineshaftController mineshaftController, ShaftFacts shaftFacts) {
        MineshaftEmergencyReason exitReason = mineshaftController.getMineshaftTracker().getExitReason();
        return switch(exitReason == null ? -1 : MineshaftCoordinatorFeature.SecondaryStateSnapshot.secondaryStateIndices[exitReason.ordinal()]) {
            case 1 ->
                {
                    double projected = NebulaRuntime.computeDistance(MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts), 1);
                    int leaveAtCold = mineshaftController.getMineshaftRoom().getLeaveAtCold();
                    double value = projected;
                    yield "projected " + value + ", Leave At " + leaveAtCold;
                }
            case 2 ->
                {
                    Iterable exposedThreats = mineshaftController.getMineshaftTracker().getExposedThreats();
                    int idx = 0;
                    for (Object item : exposedThreats) {
                        MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
                        int index = MineshaftMobThreatEvaluator.INSTANCE.estimateColdDamageOverWindow(mineshaftMobFact.getKind());
                        idx += index;
                    }
                    double value2 = NebulaRuntime.computeDistance(MineshaftColdEvaluator.INSTANCE.projectColdWithMobExposure(shaftFacts, idx), 1);
                    yield "exposed " + value2 + " with threat " + idx;
                }
            case 3 ->
                "low health";
            case 4 ->
                "the Littlefoot fight was given up next to an angered Littlefoot";
            default ->
                mineshaftController.getMineshaftTracker().getLeaveAttempts() > 1 ? "trying the rope again" : "the plan is done, projected " + NebulaRuntime.computeDistance(MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts), 1);
        };
    }

    boolean canHandleEntryAlt(StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        return MineshaftCoordinatorTasks.canHandleEntryAlt(this, stateSnapshot, shaftFacts);
    }

    void updateAltEntryAlt(StateSnapshot stateSnapshot, MineshaftExitReason mineshaftExitReason, ShaftFacts shaftFacts, boolean flag) {
        MineshaftCoordinatorTasks.updateAltEntryAlt(this, stateSnapshot, mineshaftExitReason, shaftFacts, flag);
    }

    public final MineshaftController getSecondaryEntry() {
        return secondaryEntry != null ? secondaryEntry.getEntry() : null;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (secondaryEntry != null) {
            if (altEntry != null) {
                altEntry.onChatMessage(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString());
            }
        }
    }

    public final String getAltEntry() {
        AbstractMineshaftStep abstractMineshaftStep = altEntry;
        return switch ((Object) (abstractMineshaftStep)) {
         case zip.nebula.client.feature.mining.mineshaft.step.MineshaftDefendStep _ -> ((MineshaftDefendStep) abstractMineshaftStep).getSecondaryText().length() == 0 ? "Defend" : "Defend: " + ((MineshaftDefendStep) abstractMineshaftStep).getSecondaryText();
         case zip.nebula.client.feature.mining.mineshaft.step.MineshaftSweepDefendStep _ -> {
                    CharSequence defend = ((MineshaftSweepDefendStep) abstractMineshaftStep).getDefend();
                    CharSequence str;
                    if (defend.length() == 0) {
                        str = null;
                    } else {
                        str = defend;
                    }
                    String text2 = (String) str;
                    if ((String) str != null) {
                        String text3 = text2;
                        yield "Sweep: " + text3;
                    } else {
                        yield null;
                    }
                }
         case zip.nebula.client.feature.mining.mineshaft.step.MineshaftLittlefootStep _ -> "Littlefoot: " + ((MineshaftLittlefootStep) abstractMineshaftStep).getLookingLabel();
         case null, default -> null;
      };
    }

    void updateEntrySecondary(StateSnapshot stateSnapshot, MineshaftRunPlan mineshaftRunPlan, ShaftFacts shaftFacts) {
        Iterable iterable = null;
        MineshaftCode code = shaftFacts.getCode();
        MineshaftCrystalType mineshaftCrystalType = code != null ? code.getShaftType() : null;
        if (!stateSnapshot.isAltEnabled() && EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses() && mineshaftCrystalType != null && stateSnapshot.getEntry().getMineshaftRoom().getKeyCorpseFamilies().contains(mineshaftCrystalType)) {
            MineshaftStorageKeyPlan state = CorpseKeyStorageScanner.INSTANCE.getState();
            if ((state != null) && (state.isEnabled())) {
                Iterable steps = mineshaftRunPlan.getSteps();
                Collection list = new ArrayList();
                for (Object item : steps) {
                    label119: {
                        MineshaftStepAction mineshaftStepAction = (MineshaftStepAction) item;
                        MineshaftStepAction.Loot loot = mineshaftStepAction instanceof MineshaftStepAction.Loot ? (MineshaftStepAction.Loot) mineshaftStepAction : null;
                        if (mineshaftStepAction instanceof MineshaftStepAction.Loot) {
                            iterable = loot.getTypes();
                            if (iterable != null) {
                                break label119;
                            }
                        }
                        iterable = mineshaftStepAction instanceof MineshaftStepAction.Sweep ? (mineshaftStepAction instanceof MineshaftStepAction.Sweep ? (MineshaftStepAction.Sweep) mineshaftStepAction : null).getTypes() : SetsKt.emptySet();
                    }
                    Iterable iterable2 = iterable;
                    CollectionsKt.addAll(list, iterable2);
                }
                Set set = CollectionsKt.toSet((List) list);
                Iterable tabCorpses = shaftFacts.getTabCorpses();
                Collection list2 = new ArrayList();
                for (Object item2 : tabCorpses) {
                    TabCorpse tabCorpse = (TabCorpse) item2;
                    if (!tabCorpse.isLooted() && MineshaftCorpseKeySelector.INSTANCE.getLookupMap().containsKey(tabCorpse.getType()) && !set.contains(tabCorpse.getType())) {
                        list2.add(item2);
                    }
                }
                Iterable iterable3 = (List) list2;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
                for (Object item3 : iterable3) {
                    TabCorpse tabCorpse2 = (TabCorpse) item3;
                    list3.add(tabCorpse2.getType());
                }
                List list4 = CollectionsKt.distinct((List) list3);
                if (list4.isEmpty()) {
                    return;
                }
                stateSnapshot.setAltEnabled(true);
                NebulaChatLogger.processTextPrimary("Mineshaft", "No " + KotlinStringUtils.joinToString(list4, " or ", ((kotlin.jvm.functions.Function1) frozenCorpseTier -> MineshaftCoordinatorFeature.resolveTextSecondary((FrozenCorpseTier) frozenCorpseTier))) + " left in storage, the " + KotlinStringUtils.joinToString(list4, " and ", ((kotlin.jvm.functions.Function1) frozenCorpseTier -> MineshaftCoordinatorFeature.resolveText((FrozenCorpseTier) frozenCorpseTier))) + " corpses stay.");
                return;
            }
        }
    }


    void updateMineshaft(String str) {
        NebulaChatLogger.processTextPrimary("Mineshaft", str);
        if (EnterMineshaftsFeature.INSTANCE.getVanguardAlert()) {
            ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, this, "Vanguard Mineshaft!", ScreenTitleManager.TitlePosition.ABOVE, 100, 0.0F, new Color(80, 120, 255).getRGB(), true, null, 144, null);
            DesktopNotificationService.INSTANCE.processText("Mineshaft", str);
            JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
            String text2 = "MINESHAFT_VANGUARD";
            NebulaTelemetryClient.INSTANCE.sendTelemetryPayload(text2, jsonObjectBuilder.build());
        }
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

        public static final int[] stateIndices;

        public static final int[] secondaryStateIndices;

        public static final int[] altStateIndices;

        static {
            int[] idxs = new int[MineshaftCombatRole.values().length];
            try {
                idxs[MineshaftCombatRole.DEFEND.ordinal()] = 1;
            } catch (NoSuchFieldError ex) {
            }
            try {
                idxs[MineshaftCombatRole.LITTLEFOOT.ordinal()] = 2;
            } catch (NoSuchFieldError ex2) {
            }
            stateIndices = idxs;
            idxs = new int[MineshaftEmergencyReason.values().length];
            try {
                idxs[MineshaftEmergencyReason.LEAVE_AT.ordinal()] = 1;
            } catch (NoSuchFieldError ex3) {
            }
            try {
                idxs[MineshaftEmergencyReason.EXPOSED.ordinal()] = 2;
            } catch (NoSuchFieldError ex4) {
            }
            try {
                idxs[MineshaftEmergencyReason.LOW_HEALTH.ordinal()] = 3;
            } catch (NoSuchFieldError ex5) {
            }
            try {
                idxs[MineshaftEmergencyReason.LITTLEFOOT.ordinal()] = 4;
            } catch (NoSuchFieldError ex6) {
            }
            try {
                idxs[MineshaftEmergencyReason.LEAVE_FAILED.ordinal()] = 5;
            } catch (NoSuchFieldError ex7) {
            }
            try {
                idxs[MineshaftEmergencyReason.NO_ROPE.ordinal()] = 6;
            } catch (NoSuchFieldError ex8) {
            }
            secondaryStateIndices = idxs;
            idxs = new int[MineshaftExitReason.values().length];
            try {
                idxs[MineshaftExitReason.ROPE.ordinal()] = 1;
            } catch (NoSuchFieldError ex9) {
            }
            try {
                idxs[MineshaftExitReason.WARP.ordinal()] = 2;
            } catch (NoSuchFieldError ex10) {
            }
            try {
                idxs[MineshaftExitReason.DEATH.ordinal()] = 3;
            } catch (NoSuchFieldError ex11) {
            }
            try {
                idxs[MineshaftExitReason.KICKED.ordinal()] = 4;
            } catch (NoSuchFieldError ex12) {
            }
            try {
                idxs[MineshaftExitReason.STOPPED.ordinal()] = 5;
            } catch (NoSuchFieldError ex13) {
            }
            altStateIndices = idxs;
        }
    }

   public final static class AscensionRopeEquipStep extends AbstractMineshaftStep {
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
         ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
         long tick = shaftFactsAlt.getTick();
         if (shaftFactsAlt.getRopesHotbar() > 0) {
            return MineshaftStepOutcome.DONE;
         } else {
            Boolean matched = this.flag;
            if (Objects.equals(matched, true)) {
               this.enabled = false;
               long val;
               if (this.secondaryTimestamp != null) {
                  val = this.secondaryTimestamp;
               } else {
                  this.secondaryTimestamp = tick;
                  val = tick;
               }

               long val2 = val;
               return tick - val2 >= 40L ? this.failWithReason("couldn't move the rope") : MineshaftStepOutcome.RUNNING;
            } else {
               if (Objects.equals(matched, false)) {
                  this.enabled = false;
                  if (InteractionChecks.isNoScreenOpen()) {
                     return this.failWithReason("couldn't move the rope");
                  }

                  this.flag = null;
               }

               if (this.enabled) {
                  return tick - this.timestamp < 200L ? MineshaftStepOutcome.RUNNING : this.failWithReason("couldn't move the rope");
               } else if (!InteractionChecks.isNoScreenOpen()) {
                  this.secondaryCount++;
                  return this.secondaryCount >= 200 ? this.failWithReason("a screen stayed open") : MineshaftStepOutcome.RUNNING;
               } else if (shaftFactsAlt.getRopesInventory() <= 0) {
                  return this.failWithReason("no Ascension Rope");
               } else {
                  int idx = MineshaftHotbarHelper.resolveCount();
                  this.count++;
                  int count2 = this.count;
                  this.enabled = true;
                  this.timestamp = tick;
                  String[] strs = new String[]{"ASCENSION_ROPE"};
                  InventoryTaskManager.invokeWithDefaults(
                     InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ById(strs), idx, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> MineshaftCoordinatorFeature.AscensionRopeEquipStep.resolveCount(count2, this, ((java.lang.Boolean) boolVal).booleanValue())), 12, null
                  );
                  return MineshaftStepOutcome.RUNNING;
               }
            }
         }
      }

      @Override
      public void stopTask() {
         if (this.enabled) {
            int idx = this.count++;
            this.enabled = false;
            InventoryTaskManager.INSTANCE.stopTask();
         }
      }

      public static final Unit resolveCount(int idx, MineshaftCoordinatorFeature.AscensionRopeEquipStep ascensionRopeEquipStep, boolean flag2) {
         if (idx == ascensionRopeEquipStep.count) {
            ascensionRopeEquipStep.flag = flag2;
         }

         return Unit.INSTANCE;
      }

   }

   public final static class HudContentHolder {
      public static final MineshaftCoordinatorFeature.HudContentHolder INSTANCE = new MineshaftCoordinatorFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(483856376, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MineshaftCoordinatorFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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

   public final static class RunLogWriter {
      public static final MineshaftCoordinatorFeature.RunLogWriter INSTANCE = new MineshaftCoordinatorFeature.RunLogWriter();

      public final void setMineshaftRuns(ShaftRecord shaftRecord) {
         String str = "mineshaft_runs.jsonl";
         ShaftRecord shaftRecord2 = shaftRecord;
         if (MineshaftCaptureFeature.INSTANCE.getEnabled() && !MineshaftCaptureFeature.INSTANCE.hasRequiredRole()) {

            Object obj;
            try {
               obj = this;
               Json json = NebulaRuntime.getJSON();
               json.getSerializersModule();
               obj = KotlinResultUtils.of(json.encodeToJsonElement(ShaftRecord.COMPANION.createSerializer(), shaftRecord2).toString());
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
            if (ex == null) {
               String text2 = (String)obj;
               this.updateText(str, text2 + "\n", true);
            } else {
               obj = ex;
               NebulaChatLogger.logText("Mineshaft", "Couldn't encode the record for " + str + ": " + obj);
            }
         }
      }

      private void updateText(String str, String str2, boolean flag) {
         File file = FilesKt.resolve(MineshaftModule.INSTANCE.getConfigManager().getBaseDir(), str);
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new MineshaftCoordinatorFeature.RunLogWriter.MineshaftTask(file, flag, str2, null));
      }

      public static final class MineshaftTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public Object receiver;
         public final File file;
         public final boolean enabled;
         public final String text;

         public MineshaftTask(File file2, boolean enabled2, String text2, Continuation continuation) {
            super(2, continuation);
            this.file = file2;
            this.enabled = enabled2;
            this.text = text2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope)this.receiver;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  File file2 = this.file;
                  boolean enabled2 = this.enabled;
                  String text2 = this.text;

                  Object item;
                  try {
                     file2.getParentFile().mkdirs();
                     if (enabled2) {
                        KotlinReflectBridge.FilesKt_appendText$default(file2, text2, null, 2, null);
                     } else {
                        KotlinStdlib.writeText(file2, text2, null, 2);
                     }

                     item = KotlinResultUtils.of(Unit.INSTANCE);
                  } catch (Throwable throwable) {
                     item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                  }

                  file2 = this.file;
                  Throwable ex = KotlinResultUtils.exceptionOrNull(item);
                  if (ex != null) {
                     Throwable ex2 = ex;
                     final java.io.File captured1 = file2;
                     MinecraftAccessor.getInstance().execute(((Runnable) () -> MineshaftCoordinatorFeature.RunLogWriter.MineshaftTask.updateMineshaft(captured1, ex2)));
                  }

                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            MineshaftCoordinatorFeature.RunLogWriter.MineshaftTask mineshaftTask = new MineshaftCoordinatorFeature.RunLogWriter.MineshaftTask(this.file, this.enabled, this.text, continuation);
            mineshaftTask.receiver = obj;
            return mineshaftTask;
         }

         public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MineshaftCoordinatorFeature.RunLogWriter.MineshaftTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         public static final void updateMineshaft(File file2, Throwable ex) {
            NebulaChatLogger.logText("Mineshaft", "Couldn't write " + file2.getName() + ": " + ex);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }

   public final static class DefendStopResolver {
      public static final MineshaftCoordinatorFeature.DefendStopResolver INSTANCE = new MineshaftCoordinatorFeature.DefendStopResolver();

      public final void processEntry(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
         int idx = 0;

         for (MineshaftMobFact mineshaftMobFact : ((Iterable<MineshaftMobFact>)(shaftFacts.getMobs()))) {
            if (mineshaftMobFact.isTracked()
               && MineshaftMobThreatEvaluator.INSTANCE.isDefendableMobType(mineshaftMobFact.getKind())
               && !(mineshaftMobFact.getReach() > 11.0)
               && MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact, shaftFacts.getTick())
               && MineshaftMobThreatEvaluator.INSTANCE.isEligibleToEngage(mineshaftMobFact, mineshaftRunState, shaftFacts.getTick())) {
               MineshaftTourContext orCreateMobState = mineshaftRunState.getOrCreateMobState(mineshaftMobFact.getId());
               if ((!(mineshaftMobFact.getReach() <= 3.0) || !mineshaftMobFact.isClearLine()) && !MineshaftMobThreatEvaluator.INSTANCE.hasRecentHitOrRecordedAggro(mineshaftMobFact, mineshaftRunState, shaftFacts.getTick())) {
                  ShaftPoint waypointSpot = orCreateMobState.getWaypointSpot();
                  ShaftPoint primaryWaypointSpot = orCreateMobState.getPrimaryWaypointSpot();
                  if ((waypointSpot == null || primaryWaypointSpot == null || !(waypointSpot.distanceTo(shaftFacts.getPlayer()) < 3.0) || !(primaryWaypointSpot.distanceTo(mineshaftMobFact.getSpot()) < 3.0))
                     && idx < 1) {
                     LivingEntity livingEntity = MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact.getId());
                     if (livingEntity != null) {
                        LivingEntity livingEntity2 = livingEntity;
                        idx++;
                        Pair pair = MineshaftCombatHelper.COMPANION.resolveNoCell(livingEntity2.getBoundingBox(), 8.0, new HashSet(), 4000);
                        Pair pair2 = (Pair)pair.component1();
                        String str = (String)pair.component2();
                        orCreateMobState.setWaypointSpot(shaftFacts.getPlayer());
                        orCreateMobState.setPrimaryWaypointSpot(mineshaftMobFact.getSpot());
                        orCreateMobState.setEnabled(pair2 == null);
                        if (pair2 == null) {
                           double value = NebulaRuntime.computeDistance(mineshaftMobFact.getReach(), 1);
                           String text = mineshaftMobFact.getText();
                           NebulaChatLogger.logText("Mineshaft", "Defend: no stop for " + text + " at " + value + ", " + str + " from here");
                        }
                     }
                  }
               } else {
                  orCreateMobState.setEnabled(false);
               }
            }
         }
      }

      public final void updateBlockPos(BlockPos pos, MineshaftRunState mineshaftRunState) {
         ShaftPoint shaftPoint = new ShaftPoint((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);

         for (MineshaftTourContext mineshaftTourContext : ((Iterable<MineshaftTourContext>)(mineshaftRunState.getMobInteractionMap().values()))) {
            ShaftPoint waypointSpot = mineshaftTourContext.getWaypointSpot();
            if (waypointSpot != null) {
               ShaftPoint shaftPoint2 = waypointSpot;
               waypointSpot = mineshaftTourContext.getPrimaryWaypointSpot();
               if (waypointSpot != null) {
                  ShaftPoint shaftPoint3 = waypointSpot;
                  if (!(shaftPoint2.distanceTo(shaftPoint) > 10.0) || !(shaftPoint3.distanceTo(shaftPoint) > 10.0)) {
                     mineshaftTourContext.setWaypointSpot(null);
                     mineshaftTourContext.setPrimaryWaypointSpot(null);
                  }
               }
            }
         }
      }
   }
}
