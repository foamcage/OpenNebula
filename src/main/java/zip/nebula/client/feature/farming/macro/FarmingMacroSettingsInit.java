package zip.nebula.client.feature.farming.macro;

import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.detector.LowBpsFailsafe;
import zip.nebula.client.feature.farming.FarmingHudComposables;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.VisitorServiceTask;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoPestTrapsFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.pest.LassoPestsFeature;
import zip.nebula.client.feature.farming.pest.PestExchangeTask;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.visitor.GuestVisitFailsafeFeature;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;

public final class FarmingMacroSettingsInit {
    private FarmingMacroSettingsInit() {
    }

    @SuppressWarnings("rawtypes")
    public static KProperty[] createDelegatedProperties() {
        return new KProperty[]{
            new PropertyReference1Impl(
                FarmingMacroFeature.class,
                "switchDelay",
                "getSwitchDelay()Lzip/nebula/client/config/setting/MinMaxValue;",
                0
            ),
            new PropertyReference1Impl(FarmingMacroFeature.class, "handleVisitors", "getHandleVisitors()Z", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "visitorsDuringContest", "getVisitorsDuringContest()Z", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "handlePests", "getHandlePests()Z", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "cleanPestsOnPath", "getCleanPestsOnPath()Z", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "pathPestFov", "getPathPestFov()Ljava/lang/Number;", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "pestCleanupTiming", "getPestCleanupTiming()I", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "contestPestCleanupTiming", "getContestPestCleanupTiming()I", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "pestThreshold", "getPestThreshold()Ljava/lang/Number;", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "pestSpawns", "getPestSpawns()I", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "showHud", "getShowHud()Z", 0),
            new PropertyReference1Impl(FarmingMacroFeature.class, "renderFarmingNodes", "getRenderFarmingNodes()Z", 0)
        };
    }

    @SuppressWarnings("rawtypes")
    public static KeybindSetting createToggleKeybind(SettingCategory generalCategory, String macroName) {
        return SettingCategory.invokeWithDefaultsItem(
            generalCategory,
            InputController.INSTANCE.getKeyFromCode(-1),
            "Toggle " + macroName,
            null,
            (Function1) boolVal -> onToggleKeybind(((Boolean) boolVal).booleanValue()),
            null,
            null,
            52,
            null
        );
    }

    public static RangeSliderSetting createSwitchDelaySetting(SettingCategory generalCategory) {
        return SettingCategory.invokeWithDefaultsAlt(
            generalCategory, 50.0, 150.0, "Switch Delay", "Delay between lane switches (ms)", 0.0, 1000.0, 0, null, null, 448, null
        );
    }

    @SuppressWarnings("rawtypes")
    public static ToggleSetting createVisitorsDuringContestSetting(SettingCategory visitorsCategory) {
        return SettingCategory.invokeWithDefaults(
            visitorsCategory,
            false,
            "Serve Visitors During Jacob's Contest",
            "Serves visitors while farming a contest crop",
            (Function0) () -> !FarmingMacroFeature.INSTANCE.getHandleVisitors(),
            null,
            16,
            null
        );
    }

    @SuppressWarnings("rawtypes")
    public static ToggleSetting createCleanPestsOnPathSetting(SettingCategory pestsCategory) {
        return SettingCategory.invokeWithDefaults(
            pestsCategory,
            true,
            "Clean Pests On The Path",
            null,
            (Function0) LassoPestsFeature.INSTANCE::getEnabled,
            null,
            20,
            null
        );
    }

    @SuppressWarnings("rawtypes")
    public static SliderSetting createPathPestFovSetting(SettingCategory pestsCategory) {
        return SettingCategory.invokeWithDefaults(
            pestsCategory,
            90,
            "Path Pest FOV",
            null,
            10,
            360,
            0,
            null,
            (Function0) () -> !FarmingMacroFeature.INSTANCE.getCleanPestsOnPath() || LassoPestsFeature.INSTANCE.getEnabled(),
            null,
            324,
            null
        );
    }

    @SuppressWarnings("rawtypes")
    public static SliderSetting createPestThresholdSetting(SettingCategory pestsCategory) {
        return SettingCategory.invokeWithDefaults(
            pestsCategory,
            4,
            "Pest Threshold",
            "Minimum alive Pests before farming pauses to clean them",
            1,
            8,
            0,
            null,
            (Function0) () -> !FarmingMacroFeature.INSTANCE.getHandlePests(),
            null,
            320,
            null
        );
    }

    public static MacroTravelSettings createTravelSettings(FarmingMacroFeature self) {
        MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{
            MacroTravelSettings.Mode.WALK,
            MacroTravelSettings.Mode.FLY
        };
        return new MacroTravelSettings(self, SetsKt.setOf(modes), SetsKt.emptySet());
    }

    @SuppressWarnings("rawtypes")
    public static DropdownSetting createContestPestCleanupTiming(SettingCategory pestsCategory) {
        return SettingCategory.invokeWithDefaultsExtra(
            pestsCategory,
            0,
            "Pest Cleanup During Jacob's Contest",
            "Overrides nearby and full cleanup timing while farming a contest crop",
            new String[]{"Wait Until Rewarp", "Immediately", "Disabled"},
            (Function0) () -> !FarmingMacroFeature.INSTANCE.getHandlePests(),
            null,
            32,
            null
        );
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static GridIntArraySetting createPlotBlacklistSetting(SettingCategory pestsCategory) {
        Iterable plotItems = PestVacuumController.INSTANCE.getItems();
        List<String> labels = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(plotItems, 10));
        for (Object item : plotItems) {
            labels.add(String.valueOf(((Number) item).intValue()));
        }
        return SettingCategory.invokeWithDefaultsAlt(
            pestsCategory,
            new int[25],
            "Plot Teleport Blacklist",
            "Green = Allow\nRed = Deny\nGray = Auto Detect (default)",
            labels.toArray(new String[0]),
            5,
            5,
            SetsKt.setOf(Integer.valueOf(12)),
            2,
            (Function0) () -> !FarmingMacroFeature.INSTANCE.getHandlePests(),
            null,
            512,
            null
        );
    }

    @SuppressWarnings("rawtypes")
    public static List createHudPanelEntries(FarmingMacroFeature self) {
        HudPanelEntry[] entries = new HudPanelEntry[]{
            HudComposeLocals.createFeatureHudElementDefault(
                self,
                "Farming Stats",
                null,
                (Function0) FarmingMacroFeature.INSTANCE::getShowHud,
                (Function0) () -> !PestVacuumController.INSTANCE.isRunning() && !VisitorServiceTask.INSTANCE.isRunning(),
                FarmingHudComposables.INSTANCE.getFunction(),
                2,
                null
            ),
            new HudPanelEntry(
                "Pest Macro Stats",
                (Function0) FarmingMacroFeature.INSTANCE::getShowHud,
                (Function0) PestVacuumController.INSTANCE::isRunning,
                FarmingHudComposables.INSTANCE.getFunctionPrimary()
            )
        };
        return CollectionsKt.listOf(entries);
    }

    @SuppressWarnings("rawtypes")
    public static AreaRequirement createOverlayRequirement() {
        return new AreaRequirement(
            SkyBlockProfileTracker.Stage.GARDEN.getSecondaryText(),
            (Function0) FarmingRouteStore.INSTANCE::isReadySecondary
        );
    }

    @SuppressWarnings("rawtypes")
    public static List createCustomFailsafes() {
        return CollectionsKt.listOf(new FailsafeDetector[]{
            FarmingMacroFeature.CobwebFailsafe.INSTANCE,
            FarmingMacroFeature.InvalidSpawnFailsafe.INSTANCE,
            LowBpsFailsafe.INSTANCE,
            GuestVisitFailsafeFeature.INSTANCE,
            FarmingMacroFeature.DirtBlockFailsafe.INSTANCE
        });
    }

    public static CooldownTimer createCompactorTimer() {
        CooldownTimer timer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.MINUTES));
        timer.rewindByDuration(KotlinStdlib.durationZero());
        return timer;
    }

    @SuppressWarnings("rawtypes")
    public static List createSubTasks() {
        return CollectionsKt.listOf(new SubTaskBase[]{
            PestVacuumController.INSTANCE,
            PestExchangeTask.INSTANCE,
            AutoSprayonatorFeature.INSTANCE,
            AutoPestRepellentFeature.INSTANCE,
            AutoPestTrapsFeature.INSTANCE,
            PersonalCompactorManager.INSTANCE,
            VisitorServiceTask.INSTANCE
        });
    }

    @SuppressWarnings("rawtypes")
    public static List createRebootMessages() {
        return CollectionsKt.listOf(new String[]{
            "[Important] This server will restart soon: Game Update",
            "[Important] This server will restart soon: Scheduled Reboot",
            "Evacuating to Hub...",
            "SERVER REBOOT!"
        });
    }

    private static Unit onToggleKeybind(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, FarmingMacroFeature.INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }
}
