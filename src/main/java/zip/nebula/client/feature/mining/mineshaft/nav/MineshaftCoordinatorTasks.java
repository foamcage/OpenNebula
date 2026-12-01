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

/** Extracted helper routines for {@link MineshaftCoordinatorFeature}. */
final class MineshaftCoordinatorTasks {
    private MineshaftCoordinatorTasks() {}

    static ShaftRecord resolveShaftRecord(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot, MineshaftExitReason mineshaftExitReason, ShaftFacts shaftFacts, String str, Map map, Map map2) {
        MineshaftRunState mineshaftRunState;
        MineshaftRunPlan mineshaftRunPlan;
        MineshaftSessionTracker mineshaftSessionTracker2;
        String text2;
        String text3;
        label170: {
            mineshaftRunState = stateSnapshot.getEntry().getMineshaftTracker();
            mineshaftRunPlan = stateSnapshot.getEntry().getMineshaftPlan();
            mineshaftSessionTracker2 = mineshaftRunState.getCorpseInventoryTracker();
            text2 = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            if (mineshaftRunPlan != null) {
                text3 = mineshaftRunPlan.getName();
                if (text3 != null) {
                    break label170;
                }
            }
            text3 = "none";
        }
        String text4;
        label165: {
            if (mineshaftRunPlan != null) {
                text4 = mineshaftRunPlan.getRule();
                if (text4 != null) {
                    break label165;
                }
            }
            text4 = "";
        }
        double value = self.resolveAmount(shaftFacts.getTick() - stateSnapshot.getTimestamp());
        List list = mineshaftRunPlan != null ? mineshaftRunPlan.getSteps() : null;
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        Iterable iterable = list;
        double value2 = value;
        String text5 = text4;
        String text6 = text3;
        String text7 = text2;
        Collection list2 = new ArrayList();
        int idx = 0;
        for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            MineshaftStepAction mineshaftStepAction = (MineshaftStepAction) item;
            MineshaftCoordinatorFeature.RunningState runningState = (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(index);
            StepRecord stepRecord;
            if (runningState == null) {
                stepRecord = null;
            } else {
                MineshaftCoordinatorFeature.RunningState runningState2 = runningState;
                text3 = mineshaftStepAction.getActionLabel();
                text4 = runningState2.getText();
                String secondaryText = runningState2.getSecondaryText();
                Long secondaryTimestamp = runningState2.getSecondaryTimestamp();
                stepRecord = new StepRecord(text3, text4, secondaryText, MineshaftCoordinatorFeature.INSTANCE.resolveAmount((secondaryTimestamp != null ? secondaryTimestamp : shaftFacts.getTick()) - runningState2.getTimestamp()));
            }
            if (stepRecord != null) {
                StepRecord stepRecord2 = stepRecord;
                list2.add(stepRecord2);
            }
        }
        List list3 = (List) list2;
        iterable = stateSnapshot.getItems();
        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item2 : iterable) {
            MineshaftCoordinatorFeature.SecondaryRunningState secondaryRunningState = (MineshaftCoordinatorFeature.SecondaryRunningState) item2;
            text3 = MineshaftCoordinatorFeature.INSTANCE.resolveTextExtra(secondaryRunningState.getDefend());
            double value3 = MineshaftCoordinatorFeature.INSTANCE.resolveAmount(secondaryRunningState.getTimestamp() - stateSnapshot.getTimestamp());
            Long secondaryTimestamp2 = secondaryRunningState.getSecondaryTimestamp();
            list2.add(new InterruptRecord(text3, value3, MineshaftCoordinatorFeature.INSTANCE.resolveAmount((secondaryTimestamp2 != null ? secondaryTimestamp2 : shaftFacts.getTick()) - secondaryRunningState.getTimestamp()), secondaryRunningState.getText(), secondaryRunningState.getSecondaryText(), secondaryRunningState.getCount()));
        }
        List list4;
        String text8;
        String text9;
        Map map3;
        int index2;
        int index3;
        String text10;
        label148: {
            List list5 = (List) list2;
            text2 = text7;
            text9 = str;
            text3 = text6;
            text4 = text5;
            value = value2;
            list = list3;
            list4 = list5;
            map3 = map;
            index2 = CollectionsKt.sumOfInt(map2.values());
            index3 = stateSnapshot.getSecondaryEntry().getCold();
            text10 = mineshaftExitReason.name().toLowerCase(Locale.ROOT);
            MineshaftEmergencyReason exitReason = mineshaftRunState.getExitReason();
            if (exitReason != null) {
                MineshaftEmergencyReason mineshaftEmergencyReason = exitReason;
                String text11 = text10;
                int index4 = index3;
                int index5 = index2;
                boolean matched = stateSnapshot.getCount() > 0;
                text2 = text7;
                text9 = str;
                text3 = text6;
                text4 = text5;
                value = value2;
                list = list3;
                list4 = list5;
                map3 = map;
                index2 = index5;
                index3 = index4;
                text10 = text11;
                MineshaftEmergencyReason mineshaftEmergencyReason2 = matched ? mineshaftEmergencyReason : null;
                if ((matched ? mineshaftEmergencyReason : null) != null) {
                    text8 = mineshaftEmergencyReason2.name();
                    if (text8 != null) {
                        text8 = text8.toLowerCase(Locale.ROOT);
                        break label148;
                    }
                }
            }
            text8 = null;
        }
        int bonusPowder = shaftFacts.getBonusPowder();
        String text = stateSnapshot.getText();
        int hurts = stateSnapshot.getSecondaryEntry().getHurts();
        Double amount = stateSnapshot.getAmount();
        int sweepDefendCount = mineshaftRunState.getSweepDefendCount();
        MineRecord mineRecord = self.resolveMineRecord(stateSnapshot);
        iterable = mineshaftRunState.getMobEngagementHistory();
        MineRecord mineRecord2 = mineRecord;
        int index6 = sweepDefendCount;
        Double value4 = amount;
        int index7 = hurts;
        String text12 = text;
        int index8 = bonusPowder;
        String text13 = text8;
        String text14 = text10;
        int index9 = index3;
        int index10 = index2;
        Map map4 = map3;
        List list6 = list4;
        list3 = list;
        value2 = value;
        text5 = text4;
        text6 = text3;
        String text15 = text9;
        text7 = text2;
        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item3 : iterable) {
            MineshaftMobSnapshot mineshaftMobSnapshot = (MineshaftMobSnapshot) item3;
            text3 = mineshaftMobSnapshot.getText();
            text4 = mineshaftMobSnapshot.getBowman().name().toLowerCase(Locale.ROOT);
            Double amount2 = mineshaftMobSnapshot.getAmount();
            list2.add(new FightRecord(text3, text4, mineshaftMobSnapshot.getSecondaryText(), mineshaftMobSnapshot.getTimestamp(), amount2 != null ? NebulaRuntime.computeDistance(amount2, 1) : null, mineshaftMobSnapshot.getAltText(), mineshaftMobSnapshot.getSecondaryTimestamp()));
        }
        List list7 = (List) list2;
        LittlefootRecord littlefootRecord = self.resolveLittlefootRecord(stateSnapshot);
        String secondaryText2 = stateSnapshot.getSecondaryText();
        iterable = mineshaftRunState.getNavigationEventHistory();
        String text16 = secondaryText2;
        LittlefootRecord littlefootRecord2 = littlefootRecord;
        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item4 : iterable) {
            MineshaftStepMetrics mineshaftStepMetrics = (MineshaftStepMetrics) item4;
            text3 = mineshaftStepMetrics.getText();
            text4 = mineshaftStepMetrics.getEntry().toString();
            value = NebulaRuntime.computeDistance(mineshaftStepMetrics.getAmount(), 2);
            double value5 = NebulaRuntime.computeDistance(mineshaftStepMetrics.getSecondaryAmount(), 2);
            boolean isEnabled = mineshaftStepMetrics.isEnabled();
            Long timestamp = mineshaftStepMetrics.getTimestamp();
            Double altAmount = mineshaftStepMetrics.getAltAmount();
            Double value6 = altAmount != null ? NebulaRuntime.computeDistance(altAmount, 2) : null;
            ShaftPoint secondaryEntry2 = mineshaftStepMetrics.getSecondaryEntry();
            String text17 = secondaryEntry2 != null ? secondaryEntry2.toString() : null;
            ShaftPoint altEntry2 = mineshaftStepMetrics.getAltEntry();
            text10 = altEntry2 != null ? altEntry2.toString() : null;
            Double fallbackAmount = mineshaftStepMetrics.getFallbackAmount();
            Double value7 = fallbackAmount != null ? NebulaRuntime.computeDistance(fallbackAmount, 2) : null;
            Double extraAmount = mineshaftStepMetrics.getExtraAmount();
            list2.add(new LeapRecord(text3, text4, value, value5, isEnabled, timestamp, value6, text17, text10, value7, extraAmount != null ? NebulaRuntime.computeDistance(extraAmount, 2) : null, mineshaftStepMetrics.getSecondaryText()));
        }
        List list8 = (List) list2;
        Double averageBlocksPerSecond = mineshaftRunState.getAverageBlocksPerSecond(Double.NaN);
        double value8 = averageBlocksPerSecond.doubleValue();
        boolean matched2 = !Double.isNaN(value8);
        Double value9 = (matched2 ? averageBlocksPerSecond : null) != null ? NebulaRuntime.computeDistance(matched2 ? averageBlocksPerSecond : null, 2) : null;
        KeysRecord keysRecord = self.canHandleEntry(stateSnapshot, map2) ? new KeysRecord(self.collectEntries(mineshaftSessionTracker2.getEntries()), self.collectEntries(mineshaftSessionTracker2.getSecondaryEntries()), self.collectEntries(mineshaftSessionTracker2.getEntriesMap()), self.collectEntries(map2), CollectionsKt.toList(mineshaftSessionTracker2.getEntriesList())) : null;
        Double value10 = value9;
        return new ShaftRecord(text7, text15, text6, text5, value2, list3, list6, map4, index10, index9, text14, text13, index8, text12, index7, value4, index6, mineRecord2, list7, littlefootRecord2, text16, list8, value10, keysRecord);
    }

    static Map resolveEntries(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot) {
        boolean flag = false;
        ShaftFacts secondaryEntry2 = stateSnapshot.getSecondaryEntry();
        HashMap corpseAttemptMap = stateSnapshot.getEntry().getMineshaftTracker().getCorpseAttemptMap();
        Iterable tabCorpses = secondaryEntry2.getTabCorpses();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(tabCorpses, 10));
        for (Object item : tabCorpses) {
            TabCorpse tabCorpse = (TabCorpse) item;
            list.add(tabCorpse.getType());
        }
        Collection collection = (List) list;
        tabCorpses = secondaryEntry2.getCorpses();
        Collection collection2 = collection;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(tabCorpses, 10));
        for (Object item2 : tabCorpses) {
            SeenCorpse seenCorpse = (SeenCorpse) item2;
            list.add(seenCorpse.getType());
        }
        tabCorpses = CollectionsKt.toSortedSet(CollectionsKt.plus(collection2, (List) list));
        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(tabCorpses, 10)), 16);
        Map map = new LinkedHashMap(idx);
        for (Object item3 : tabCorpses) {
            FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier) item3;
            String str = frozenCorpseTier.getLabel().toLowerCase(Locale.ROOT);
            Iterable tabCorpses2 = secondaryEntry2.getTabCorpses();
            String text = str;
            int index;
            if (tabCorpses2 instanceof Collection && ((Collection) tabCorpses2).isEmpty()) {
                index = 0;
            } else {
                int index2 = 0;
                for (Object item4 : tabCorpses2) {
                    TabCorpse tabCorpse2 = (TabCorpse) item4;
                    if (tabCorpse2.getType() == frozenCorpseTier) {
                        if (++index2 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index = index2;
            }
            int index3 = index;
            tabCorpses2 = secondaryEntry2.getTabCorpses();
            int index4;
            if (tabCorpses2 instanceof Collection && ((Collection) tabCorpses2).isEmpty()) {
                index4 = 0;
            } else {
                int index5 = 0;
                for (Object item5 : tabCorpses2) {
                    TabCorpse tabCorpse3 = (TabCorpse) item5;
                    if (tabCorpse3.getType() == frozenCorpseTier && tabCorpse3.isLooted()) {
                        if (++index5 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index4 = index5;
            }
            int index6 = index4;
            Iterable corpses = secondaryEntry2.getCorpses();
            int index7 = 0;
            int index8;
            if (corpses instanceof Collection && ((Collection) corpses).isEmpty()) {
                index8 = 0;
            } else {
                int index9 = 0;
                for (Object item6 : corpses) {
                    SeenCorpse seenCorpse2 = (SeenCorpse) item6;
                    if (seenCorpse2.getType() == frozenCorpseTier && seenCorpse2.isLooted()) {
                        if (++index9 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index8 = index9;
            }
            int index10 = index8;
            int index11 = Math.max(index6, index10);
            tabCorpses2 = secondaryEntry2.getCorpses();
            index6 = index11;
            int index12;
            if (tabCorpses2 instanceof Collection && ((Collection) tabCorpses2).isEmpty()) {
                index12 = 0;
            } else {
                index7 = 0;
                for (Object item7 : tabCorpses2) {
                    label159: {
                        SeenCorpse seenCorpse3 = (SeenCorpse) item7;
                        if (seenCorpse3.getType() == frozenCorpseTier) {
                            MineshaftRunCounters mineshaftRunCounters = (MineshaftRunCounters) corpseAttemptMap.get(seenCorpse3.getSpot());
                            if ((mineshaftRunCounters != null) && (mineshaftRunCounters.isEnabled())) {
                                flag = true;
                                break label159;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        if (++index7 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index12 = index7;
            }
            int index13 = index12;
            Pair pair = TuplesKt.to(text, new CorpseCount(index3, index6, index13));
            map.put(pair.getFirst(), pair.getSecond());
        }
        return map;
    }

    static void updateEntryAlt(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot, MineshaftPlanDecision mineshaftPlanDecision, ShaftFacts shaftFacts) {
        self.updateSecondaryEntry();
        if (mineshaftPlanDecision instanceof InterruptActivity) {
            self.recordEntry(stateSnapshot, (InterruptActivity) mineshaftPlanDecision, shaftFacts);
        } else {
            if (mineshaftPlanDecision instanceof StepActivity) {
                StepActivity stepActivity = (mineshaftPlanDecision instanceof StepActivity ? (StepActivity) mineshaftPlanDecision : null);
                MineshaftStepAction step = stepActivity.getStep();
                stateSnapshot.setStepActivity(stepActivity);
                stateSnapshot.setInterruptActivity(null);
                MineshaftCombatRole defend = stateSnapshot.getDefend();
                stateSnapshot.setDefend(null);
                MineshaftCoordinatorFeature.RunningState runningState = (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(stepActivity.getIndex());
                boolean flag = defend != null && Objects.equals(runningState != null ? runningState.getText() : null, "stopped");
                if (flag) {
                    runningState.setText("running");
                    runningState.setSecondaryText(null);
                    runningState.setSecondaryTimestamp(null);
                } else {
                    stateSnapshot.getLookupMap().put(stepActivity.getIndex(), new MineshaftCoordinatorFeature.RunningState(shaftFacts.getTick()));
                }
                MineshaftRunState mineshaftTracker = stateSnapshot.getEntry().getMineshaftTracker();
                AbstractMineshaftStep abstractMineshaftStep;
                if (Objects.equals(step, MineshaftStepAction.Prepare.INSTANCE)) {
                    abstractMineshaftStep = new MineshaftCoordinatorFeature.AscensionRopeEquipStep(mineshaftTracker);
                } else if (step instanceof MineshaftStepAction.Keys) {
                    abstractMineshaftStep = new MineshaftFetchKeysStep(mineshaftTracker, ((MineshaftStepAction.Keys) step).getTypes(), "triage");
                } else if (step instanceof MineshaftStepAction.Loot) {
                    abstractMineshaftStep = new MineshaftLootStep(mineshaftTracker, ((MineshaftStepAction.Loot) step).getTypes(), ((MineshaftStepAction.Loot) step).isFossils());
                } else if (step instanceof MineshaftStepAction.Buff) {
                    abstractMineshaftStep = new MineshaftBuffConsumeStep(mineshaftTracker, ((MineshaftStepAction.Buff) step).getItem());
                } else if (Objects.equals(step, MineshaftStepAction.Crystal.INSTANCE)) {
                    abstractMineshaftStep = new MineshaftCrystalCollectStep(mineshaftTracker);
                } else if (Objects.equals(step, MineshaftStepAction.Littlefoot.INSTANCE)) {
                    abstractMineshaftStep = new MineshaftLittlefootStep(mineshaftTracker);
                } else if (step instanceof MineshaftStepAction.Kill) {
                    abstractMineshaftStep = new MineshaftKillStep(mineshaftTracker, ((MineshaftStepAction.Kill) step).getCount());
                } else if (step instanceof MineshaftStepAction.Sweep) {
                    abstractMineshaftStep = new MineshaftSweepDefendStep(mineshaftTracker, ((MineshaftStepAction.Sweep) step).getTypes(), ((MineshaftStepAction.Sweep) step).getCount(), ((MineshaftStepAction.Sweep) step).isFossils());
                } else if (Objects.equals(step, MineshaftStepAction.Mine.INSTANCE)) {
                    abstractMineshaftStep = new MineshaftDrillStep(mineshaftTracker);
                } else {
                    if (!Objects.equals(step, MineshaftStepAction.Leave.INSTANCE)) {
                        if (Objects.equals(step, MineshaftStepAction.Stop.INSTANCE)) {
                            self.updateEntryExtra(stateSnapshot, stepActivity, shaftFacts);
                            return;
                        }
                        throw new NoWhenBranchMatchedException();
                    }
                    abstractMineshaftStep = new AscensionRopeExitStep(mineshaftTracker);
                }
                AbstractMineshaftStep abstractMineshaftStep2 = abstractMineshaftStep;
                MineshaftCoordinatorFeature.altEntry = abstractMineshaftStep2;
                stateSnapshot.setRunning(MineshaftStepOutcome.RUNNING);
                abstractMineshaftStep2.resetTask();
                if (flag) {
                    NebulaChatLogger.logText("Mineshaft", "Step " + step.getActionLabel() + " resumed after " + self.resolveTextExtra(defend));
                } else if (!(step instanceof MineshaftStepAction.Leave)) {
                    NebulaChatLogger.logText("Mineshaft", "Step " + step.getActionLabel() + " started");
                } else {
                    if (stateSnapshot.getSecondaryText() == null) {
                        String str;
                        label102: {
                            MineshaftEmergencyReason exitReason = mineshaftTracker.getExitReason();
                            if (exitReason != null) {
                                str = exitReason.name();
                                if (str != null) {
                                    str = str.toLowerCase(Locale.ROOT);
                                    if (str != null) {
                                        break label102;
                                    }
                                }
                            }
                            str = "plan done";
                        }
                        stateSnapshot.setSecondaryText(str);
                    }
                    NebulaChatLogger.logText("Mineshaft", "Leaving at Cold " + shaftFacts.getCold() + ", " + self.resolveTextAlt(stateSnapshot.getEntry(), shaftFacts));
                }
            }
        }
    }

    static void onStart(MineshaftCoordinatorFeature self, ClientTickEvent.Start start) {
        MineshaftFailsafeGuard.INSTANCE.tickLeapTimeout(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick());
        if (MineshaftCoordinatorFeature.mineshaftSessionTracker != null) {
            MineshaftSessionTracker mineshaftSessionTracker2 = MineshaftCoordinatorFeature.mineshaftSessionTracker;
            MineshaftFetchKeysStep.COMPANION.updateMineshaftSession(mineshaftSessionTracker2, MineshaftCorpseDetector.INSTANCE.getTimestamp());
        }
        if (MineshaftCoordinatorFeature.secondaryEntry != null) {
            MineshaftController entry2 = MineshaftCoordinatorFeature.secondaryEntry.getEntry();
            if (entry2 != null) {
                MineshaftRunState mineshaftTracker = entry2.getMineshaftTracker();
                if (mineshaftTracker != null) {
                    MineshaftSessionTracker corpseInventoryTracker = mineshaftTracker.getCorpseInventoryTracker();
                    if (corpseInventoryTracker != null) {
                        MineshaftSessionTracker mineshaftSessionTracker3 = corpseInventoryTracker;
                        MineshaftSessionTracker mineshaftSessionTracker4 = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().isInShaft() ? mineshaftSessionTracker3 : null;
                        if (mineshaftSessionTracker4 != null) {
                            MineshaftSessionTracker mineshaftSessionTracker5 = mineshaftSessionTracker4;
                            MineshaftFetchKeysStep.COMPANION.updateMineshaftSession(mineshaftSessionTracker5, MineshaftCorpseDetector.INSTANCE.getTimestamp());
                        }
                    }
                }
            }
        }
        boolean matched;
        label133: {
            if (MineshaftCoordinatorFeature.mineshaftSessionTracker != null) {
                HashSet altTrackedSet = MineshaftCoordinatorFeature.mineshaftSessionTracker.getAltTrackedSet();
                if (altTrackedSet != null) {
                    matched = !altTrackedSet.isEmpty();
                    break label133;
                }
            }
            matched = false;
        }
        if (!matched) {
            MineshaftCoordinatorFeature.mineshaftSessionTracker = null;
        }
        if (MineshaftCoordinatorFeature.secondaryEntry != null) {
            StateSnapshot stateSnapshot = MineshaftCoordinatorFeature.secondaryEntry;
            MineshaftController entry3 = stateSnapshot.getEntry();
            ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
            if (shaftFactsAlt.isInShaft()) {
                stateSnapshot.setSecondaryEntry(shaftFactsAlt);
                Double amount = stateSnapshot.getAmount();
                double value = amount != null ? amount : shaftFactsAlt.getHealthFraction();
                double healthFraction = shaftFactsAlt.getHealthFraction();
                stateSnapshot.setAmount(Math.min(value, healthFraction));
                if (MineshaftSafetyMonitor.INSTANCE.resolveEntry(shaftFactsAlt) != null) {
                    entry3.getMineshaftTracker().getFossilSearchState().setEnabled(true);
                }
            }
            entry3.setMineshaftRoom(EnterMineshaftsFeature.INSTANCE.getItems());
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            self.updateAltEntry(stateSnapshot, ((activeMacro != null) && (activeMacro.isPaused())));
            MineshaftRunPlan mineshaftPlan = entry3.getMineshaftPlan();
            boolean isPlanReevaluated = entry3.getMineshaftTracker().isPlanReevaluated();
            boolean matched2 = entry3.getTRIAGE() != MineshaftRunPhase.TRIAGE || self.canHandleEntry(shaftFactsAlt);
            if (entry3.getTRIAGE() == MineshaftRunPhase.RUNNING) {
                MineshaftTargetPlanner.COMPANION.setEntry(entry3.getMineshaftTracker());
            }
            if (entry3.getTRIAGE() == MineshaftRunPhase.RUNNING && !stateSnapshot.isSecondaryEnabled()) {
                MineshaftCoordinatorFeature.DefendStopResolver.INSTANCE.processEntry(shaftFactsAlt, entry3.getMineshaftTracker());
            }
            Set set = self.canHandleEntryAlt(stateSnapshot, shaftFactsAlt) ? SetsKt.setOf(MineshaftCombatRole.LITTLEFOOT) : SetsKt.emptySet();
            MineshaftTriageSnapshot mineshaftTriageSnapshot = new MineshaftTriageSnapshot(shaftFactsAlt, entry3.getClientInterface() == null ? null : stateSnapshot.getRunning(), ((MineshaftCoordinatorFeature.altEntry != null) && (MineshaftCoordinatorFeature.altEntry.isInteractionActive())), stateSnapshot.isSecondaryEnabled(), set, matched2);
            MineshaftStepContext mineshaftStepContext = MineshaftPlanScheduler.INSTANCE.resolveMineshaftStep(entry3, mineshaftTriageSnapshot);
            if (mineshaftPlan == null && entry3.getMineshaftPlan() != null) {
                entry3.getMineshaftTracker().getCorpseInventoryTracker().setEntries(shaftFactsAlt.getKeys());
                entry3.getMineshaftTracker().getCorpseInventoryTracker().setSecondaryEntries(shaftFactsAlt.getStoredKeys());
            }
            self.updateEntry(stateSnapshot, mineshaftPlan, isPlanReevaluated, shaftFactsAlt);
            self.updateEntry(stateSnapshot, mineshaftStepContext, shaftFactsAlt);
            if (MineshaftCoordinatorFeature.secondaryEntry == stateSnapshot && entry3.getClientInterface() == null && MineshaftCoordinatorFeature.altEntry != null) {
                self.updateSecondaryEntry();
            }
        }
    }

    static void recordEntry(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot, InterruptActivity interruptActivity, ShaftFacts shaftFacts) {
        stateSnapshot.setInterruptActivity(interruptActivity);
        stateSnapshot.getItems().add(new MineshaftCoordinatorFeature.SecondaryRunningState(interruptActivity.getKind(), shaftFacts.getTick()));
        MineshaftRunState mineshaftTracker = stateSnapshot.getEntry().getMineshaftTracker();
        AbstractMineshaftStep abstractMineshaftStep = switch(MineshaftCoordinatorFeature.SecondaryStateSnapshot.stateIndices[interruptActivity.getKind().ordinal()]) {
            case 1 ->
                (AbstractMineshaftStep) (new MineshaftDefendStep(mineshaftTracker));
            case 2 ->
                (AbstractMineshaftStep) (new MineshaftLittlefootStep(mineshaftTracker));
            default ->
                throw new NoWhenBranchMatchedException();
        };
        MineshaftCoordinatorFeature.altEntry = abstractMineshaftStep;
        stateSnapshot.setRunning(MineshaftStepOutcome.RUNNING);
        abstractMineshaftStep.resetTask();
        String str;
        String text;
        String text2;
        label48: {
            MineshaftMobFact mineshaftMobFact = switch(MineshaftCoordinatorFeature.SecondaryStateSnapshot.stateIndices[interruptActivity.getKind().ordinal()]) {
                case 1 ->
                    {
                        Iterable mobs = shaftFacts.getMobs();
                        Collection list = new ArrayList();
                        for (Object item : mobs) {
                            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) item;
                            if (MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact2, shaftFacts.getTick()) && MineshaftMobThreatEvaluator.INSTANCE.isEligibleToEngage(mineshaftMobFact2, mineshaftTracker, shaftFacts.getTick())) {
                                list.add(item);
                            }
                        }
                        mobs = (List) list;
                        Iterator it = mobs.iterator();
                        Object obj;
                        if (!it.hasNext()) {
                            obj = null;
                        } else {
                            Object item2 = it.next();
                            if (!it.hasNext()) {
                                obj = item2;
                            } else {
                                MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact) item2;
                                double reach = mineshaftMobFact3.getReach();
                                do {
                                    Object item3 = it.next();
                                    MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact) item3;
                                    double reach2 = mineshaftMobFact4.getReach();
                                    if (Double.compare(reach, reach2) > 0) {
                                        item2 = item3;
                                        reach = reach2;
                                    }
                                } while (it.hasNext());
                                obj = item2;
                            }
                        }
                        yield (MineshaftMobFact) obj;
                    }
                case 2 ->
                    MineshaftSafetyMonitor.INSTANCE.resolveEntry(shaftFacts);
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            str = "Mineshaft";
            text = self.resolveTextExtra(interruptActivity.getKind());
            if (mineshaftMobFact != null) {
                String text3 = text;
                String text4 = "Mineshaft";
                String text5 = mineshaftMobFact.getText() + " at " + NebulaRuntime.computeDistance(mineshaftMobFact.getReach(), 1);
                str = text4;
                text = text3;
                text2 = text5;
                if (text5 != null) {
                    break label48;
                }
            }
            text2 = "no engaged mob";
        }
        NebulaChatLogger.logText(str, text + " started: " + text2);
    }

    static LittlefootRecord resolveLittlefootRecord(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot) {
        LittlefootTrackingState fossilSearchState = stateSnapshot.getEntry().getMineshaftTracker().getFossilSearchState();
        boolean isKillLittlefoot = stateSnapshot.getEntry().getMineshaftRoom().isKillLittlefoot();
        if (!fossilSearchState.isEnabled() && !isKillLittlefoot) {
            return null;
        } else {
            String text = fossilSearchState.getText();
            if (text == null) {
                text = !isKillLittlefoot ? "Kill Littlefoot is off" : (!fossilSearchState.isEnabled() ? "none seen" : (fossilSearchState.getTimestamp() == 0L ? "not fought" : "stopped"));
            }
            String str = text;
            Integer fallbackCount = fossilSearchState.getFallbackCount();
            Integer intVal;
            if (fallbackCount != null) {
                int idx = fallbackCount.intValue();
                Integer extraCount = fossilSearchState.getExtraCount();
                intVal = (extraCount != null ? extraCount : stateSnapshot.getSecondaryEntry().getCold()) - idx;
            } else {
                intVal = null;
            }
            Integer intVal2 = intVal;
            Iterable entriesList = fossilSearchState.getEntriesList();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entriesList, 10));
            for (Object item : entriesList) {
                LittlefootFightTracker littlefootFightTracker = (LittlefootFightTracker) item;
                Long secondaryTimestamp = littlefootFightTracker.getSecondaryTimestamp();
                Double value;
                if (secondaryTimestamp != null) {
                    long val = secondaryTimestamp.longValue();
                    Double amount = littlefootFightTracker.getAmount();
                    Double secondaryAmount = littlefootFightTracker.getSecondaryAmount();
                    Long altTimestamp = littlefootFightTracker.getAltTimestamp();
                    value = amount != null && secondaryAmount != null && altTimestamp != null && altTimestamp > val ? NebulaRuntime.computeDistance((amount - secondaryAmount) / 1000000.0 / ((double) (altTimestamp - val) / 20.0), 2) : null;
                } else {
                    value = null;
                }
                Double value2 = value;
                Long secondaryTimestamp2 = littlefootFightTracker.getSecondaryTimestamp();
                Long val2;
                if (secondaryTimestamp2 != null) {
                    long val3 = secondaryTimestamp2.longValue();
                    Long timestamp = littlefootFightTracker.getTimestamp();
                    if (timestamp != null) {
                        long val4 = timestamp.longValue();
                        val2 = val3 - val4;
                    } else {
                        val2 = null;
                    }
                } else {
                    val2 = null;
                }
                Iterable entriesList2 = littlefootFightTracker.getEntriesList();
                Long val5 = val2;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(entriesList2, 10));
                for (Object item2 : entriesList2) {
                    LittlefootHitSample littlefootHitSample = (LittlefootHitSample) item2;
                    list2.add(new LittlefootHitRecord(littlefootHitSample.getText(), NebulaRuntime.computeDistance(littlefootHitSample.getAmount(), 2), NebulaRuntime.computeDistance(littlefootHitSample.getSecondaryAmount(), 2), NebulaRuntime.computeDistance(littlefootHitSample.getAltAmount(), 2)));
                }
                List list3 = (List) list2;
                double value3 = NebulaRuntime.computeDistance(littlefootFightTracker.getAltAmount(), 2);
                String text2 = littlefootFightTracker.getText();
                double value4 = value3;
                list.add(new LittlefootFightRecord(val5, value2, list3, value4, text2));
            }
            List list4 = (List) list;
            return new LittlefootRecord(fossilSearchState.isEnabled(), fossilSearchState.getCount(), fossilSearchState.getSecondaryCount(), fossilSearchState.getAltCount(), self.resolveAmount(fossilSearchState.getTimestamp()), intVal2, str, list4);
        }
    }

    static boolean canHandleEntryAlt(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot, ShaftFacts shaftFacts) {
        MineshaftController entry2 = stateSnapshot.getEntry();
        if (!stateSnapshot.isSecondaryEnabled() && entry2.getMineshaftRoom().isKillLittlefoot() && !entry2.getMineshaftTracker().getFossilSearchState().isSecondaryEnabled() && entry2.getTRIAGE() == MineshaftRunPhase.RUNNING) {
            MineshaftPlanDecision clientInterface = entry2.getClientInterface();
            MineshaftStepAction mineshaftStepAction = clientInterface instanceof StepActivity ? (clientInterface instanceof StepActivity ? (StepActivity) clientInterface : null).getStep() : null;
            if (!(mineshaftStepAction instanceof MineshaftStepAction.Kill)) {
                if (Objects.equals(mineshaftStepAction, MineshaftStepAction.Mine.INSTANCE)) {
                }
                return false;
            } else {
                MineshaftMobFact mineshaftMobFact = MineshaftSafetyMonitor.INSTANCE.resolveEntry(shaftFacts);
                if (mineshaftMobFact != null) {
                    MineshaftMobFact mineshaftMobFact2 = mineshaftMobFact;
                    mineshaftMobFact = mineshaftMobFact2.isTracked() ? mineshaftMobFact2 : null;
                    if (mineshaftMobFact != null) {
                        MineshaftMobFact mineshaftMobFact3 = mineshaftMobFact;
                        if (MineshaftSafetyMonitor.INSTANCE.resolveText(shaftFacts, entry2.getMineshaftRoom().getLeaveAtCold()) == null && !(shaftFacts.getHealthFraction() < 0.9)) {
                            Long altTimestamp = stateSnapshot.getAltTimestamp();
                            boolean matched;
                            if (altTimestamp != null) {
                                long val = altTimestamp.longValue();
                                matched = shaftFacts.getTick() - val < 20L;
                            } else {
                                matched = false;
                            }
                            if (!matched) {
                                stateSnapshot.setAltTimestamp(shaftFacts.getTick());
                                WalkPath walkPath = MineshaftCombatHelper.Companion.resolveWalkPathForContext(MineshaftCombatHelper.COMPANION, CollectionsKt.listOf(MineshaftVectorUtil.toVec3(mineshaftMobFact3.getSpot())), 3.0F, 0, 4, null);
                                WalkPath walkPath2;
                                if (walkPath != null) {
                                    WalkPath walkPath3 = walkPath;
                                    walkPath2 = walkPath3.isEnabled() ? walkPath3 : null;
                                } else {
                                    walkPath2 = null;
                                }
                                WalkPath walkPath4 = walkPath2;
                                StateSnapshot stateSnapshot2 = stateSnapshot;
                                Double value;
                                if (walkPath4 != null) {
                                    value = MineshaftCombatHelper.COMPANION.resolveDistanceForItems(walkPath4.getNodes());
                                    stateSnapshot2 = stateSnapshot;
                                } else {
                                    value = null;
                                }
                                stateSnapshot2.setSecondaryAmount(value);
                            }
                            Double secondaryAmount = stateSnapshot.getSecondaryAmount();
                            boolean matched2;
                            if (secondaryAmount != null) {
                                double value2 = secondaryAmount.doubleValue();
                                matched2 = value2 <= 60.0;
                            } else {
                                matched2 = false;
                            }
                            return matched2;
                        }
                        return false;
                    }
                }
                return false;
            }
        } else {
            return false;
        }
    }

    static MineRecord resolveMineRecord(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot) {
        MineshaftLootCounter mineshaftLootCounter;
        MineshaftCoordinatorFeature.RunningState runningState;
        label61: {
            mineshaftLootCounter = stateSnapshot.getEntry().getMineshaftTracker().getFossilTracker();
            MineshaftRunPlan mineshaftPlan = stateSnapshot.getEntry().getMineshaftPlan();
            if (mineshaftPlan != null) {
                List steps = mineshaftPlan.getSteps();
                if (steps != null) {
                    int idx = steps.indexOf(MineshaftStepAction.Mine.INSTANCE);
                    runningState = (MineshaftCoordinatorFeature.RunningState) stateSnapshot.getLookupMap().get(idx);
                    break label61;
                }
            }
            runningState = null;
        }
        MineshaftCoordinatorFeature.RunningState runningState2 = runningState;
        if (runningState2 == null && mineshaftLootCounter.getPrimaryCount() == 0) {
            return null;
        } else {
            int count2 = mineshaftLootCounter.getCount();
            int primaryCount = mineshaftLootCounter.getPrimaryCount();
            double value = self.resolveAmount(mineshaftLootCounter.getTimestamp());
            int countAlt = mineshaftLootCounter.getCountAlt();
            Iterable values = mineshaftLootCounter.getEntryMap().values();
            int index = 0;
            for (Object item : values) {
                HashSet set = (HashSet) item;
                int count3 = set.size();
                index += count3;
            }
            String text = mineshaftLootCounter.getText();
            if (text == null) {
                label47: if (runningState2 != null) {
                    String secondaryText = runningState2.getSecondaryText();
                    if (secondaryText != null) {
                        String str = secondaryText;
                        text = runningState2.getText() + ": " + str;
                        if (text != null) {
                            break label47;
                        }
                    }
                    text = Objects.equals(runningState2.getText(), "stopped") ? "stopped for the Leave or an emergency warp" : runningState2.getText();
                } else {
                    text = null;
                }
                if (text == null) {
                    text = "fossils on the route";
                }
            }
            String text2 = text;
            Integer intVal = mineshaftLootCounter.resolveIndex(mineshaftLootCounter.getEntries(), 0.5);
            return new MineRecord(count2, value, countAlt, index, text2, intVal, primaryCount);
        }
    }

    static void updateAltEntryAlt(MineshaftCoordinatorFeature self, StateSnapshot stateSnapshot, MineshaftExitReason mineshaftExitReason, ShaftFacts shaftFacts, boolean flag) {
        Object obj = null;
        int idx = self.resolveCount(MineshaftCoordinatorFeature.altEntry);
        self.updateSecondaryEntry();
        MineshaftTargetPlanner.COMPANION.pruneEntry(stateSnapshot.getEntry().getMineshaftTracker());
        self.updateEntry(stateSnapshot, "ended", mineshaftExitReason.name().toLowerCase(Locale.ROOT), idx, shaftFacts);
        Iterable values = stateSnapshot.getLookupMap().values();
        Collection list = new ArrayList();
        for (Object item : values) {
            MineshaftCoordinatorFeature.RunningState runningState = (MineshaftCoordinatorFeature.RunningState) item;
            if (runningState.getSecondaryTimestamp() == null) {
                list.add(item);
            }
        }
        values = (List) list;
        for (Object item2 : values) {
            MineshaftCoordinatorFeature.RunningState runningState2 = (MineshaftCoordinatorFeature.RunningState) item2;
            runningState2.setText("ended");
            runningState2.setSecondaryText(mineshaftExitReason.name().toLowerCase(Locale.ROOT));
            runningState2.setSecondaryTimestamp(shaftFacts.getTick());
        }
        String str;
        label57: {
            obj = self.resolveEntriesSecondary(stateSnapshot);
            MineshaftCode code = stateSnapshot.getSecondaryEntry().getCode();
            if (code != null) {
                str = code.toString();
                if (str != null) {
                    break label57;
                }
            }
            str = "unknown";
        }
        String text = str;
        Map map = self.resolveEntries(stateSnapshot);
        MineshaftCoordinatorFeature.RunLogWriter.INSTANCE.setMineshaftRuns(self.resolveShaftRecord(stateSnapshot, mineshaftExitReason, shaftFacts, text, map, ((java.util.Map)(obj))));
        MineshaftCoordinatorFeature.mineshaftKeyInventory = self.canHandleEntry(stateSnapshot, ((java.util.Map)(obj))) ? self.resolveMineshaftKey(stateSnapshot, ((java.util.Map)(obj))) : null;
        MineshaftCoordinatorFeature.altCount = stateSnapshot.getEntry().getMineshaftTracker().getLastObservedFossilCount();
        MineshaftSessionTracker corpseInventoryTracker = stateSnapshot.getEntry().getMineshaftTracker().getCorpseInventoryTracker();
        MineshaftCoordinatorFeature.mineshaftSessionTracker = !corpseInventoryTracker.getAltTrackedSet().isEmpty() ? corpseInventoryTracker : null;
        int index = MineshaftCoordinatorFeature.count++;
        if (mineshaftExitReason == MineshaftExitReason.ROPE) {
            MineshaftCoordinatorFeature.secondaryCount = MineshaftCoordinatorFeature.secondaryCount + shaftFacts.getBonusPowder();
        }
        String text2 = self.resolveText(stateSnapshot, mineshaftExitReason, shaftFacts, text, map, ((java.util.Map)(obj)));
        MineshaftCoordinatorFeature.TEXT = text2;
        NebulaChatLogger.logText("Mineshaft", "Run ended: " + text2);
        MineshaftFailsafeGuard.INSTANCE.reset();
        MineshaftCoordinatorFeature.secondaryEntry = null;
        if (flag) {
            MineshaftCoordinatorFeature.active = true;
            stateSnapshot.getBiHandler().invoke(mineshaftExitReason, text2);
            MineshaftCoordinatorFeature.active = false;
        }
    }
}
