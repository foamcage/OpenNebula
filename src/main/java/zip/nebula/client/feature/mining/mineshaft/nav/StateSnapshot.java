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

public final class StateSnapshot {

        public final MineshaftController entry;

        public final String text;

        public final Function2 biHandler;

        public final long timestamp;

        public ShaftFacts secondaryEntry;

        public final HashMap lookupMap;

        public final ArrayList items;

        public StepActivity stepActivity;

        public InterruptActivity interruptActivity;

        public MineshaftCombatRole defend;

        public MineshaftStepOutcome running;

        public boolean enabled;

        public boolean secondaryEnabled;

        public int count;

        public MineshaftRunPlan altEntry;

        public boolean altEnabled;

        public Double amount;

        public String secondaryText;

        public Long secondaryTimestamp;

        public boolean fallbackEnabled;

        public Long altTimestamp;

        public Double secondaryAmount;

        public StateSnapshot(MineshaftController entry2, String text2, Function2 biHandler2, long timestamp2, ShaftFacts secondaryEntry2) {
            this.entry = entry2;
            this.text = text2;
            this.biHandler = biHandler2;
            this.timestamp = timestamp2;
            this.secondaryEntry = secondaryEntry2;
            this.lookupMap = new HashMap();
            this.items = new ArrayList();
        }

        public final MineshaftController getEntry() {
            return this.entry;
        }

        public final String getText() {
            return this.text;
        }

        public final Function2 getBiHandler() {
            return this.biHandler;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final ShaftFacts getSecondaryEntry() {
            return this.secondaryEntry;
        }

        public final void setSecondaryEntry(ShaftFacts secondaryEntry2) {
            this.secondaryEntry = secondaryEntry2;
        }

        public final HashMap getLookupMap() {
            return this.lookupMap;
        }

        public final ArrayList getItems() {
            return this.items;
        }

        public final StepActivity getStepActivity() {
            return this.stepActivity;
        }

        public final void setStepActivity(StepActivity stepActivity2) {
            this.stepActivity = stepActivity2;
        }

        public final InterruptActivity getInterruptActivity() {
            return this.interruptActivity;
        }

        public final void setInterruptActivity(InterruptActivity interruptActivity2) {
            this.interruptActivity = interruptActivity2;
        }

        public final MineshaftCombatRole getDefend() {
            return this.defend;
        }

        public final void setDefend(MineshaftCombatRole defend2) {
            this.defend = defend2;
        }

        public final MineshaftStepOutcome getRunning() {
            return this.running;
        }

        public final void setRunning(MineshaftStepOutcome running2) {
            this.running = running2;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final void setEnabled(boolean enabled2) {
            this.enabled = enabled2;
        }

        public final boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }

        public final void setSecondaryEnabled(boolean secondaryEnabled2) {
            this.secondaryEnabled = secondaryEnabled2;
        }

        public final int getCount() {
            return this.count;
        }

        public final void setCount(int count2) {
            this.count = count2;
        }

        public final MineshaftRunPlan getAltEntry() {
            return this.altEntry;
        }

        public final void setAltEntry(MineshaftRunPlan altEntry2) {
            this.altEntry = altEntry2;
        }

        public final boolean isAltEnabled() {
            return this.altEnabled;
        }

        public final void setAltEnabled(boolean altEnabled2) {
            this.altEnabled = altEnabled2;
        }

        public final Double getAmount() {
            return this.amount;
        }

        public final void setAmount(Double amount2) {
            this.amount = amount2;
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

        public final boolean isFallbackEnabled() {
            return this.fallbackEnabled;
        }

        public final void setFallbackEnabled(boolean fallbackEnabled2) {
            this.fallbackEnabled = fallbackEnabled2;
        }

        public final Long getAltTimestamp() {
            return this.altTimestamp;
        }

        public final void setAltTimestamp(Long altTimestamp2) {
            this.altTimestamp = altTimestamp2;
        }

        public final Double getSecondaryAmount() {
            return this.secondaryAmount;
        }

        public final void setSecondaryAmount(Double secondaryAmount2) {
            this.secondaryAmount = secondaryAmount2;
        }
    }
